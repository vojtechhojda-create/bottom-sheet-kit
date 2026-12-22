package cz.dropr.sheetkit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DroprSheet(
    focusState: DroprSheetFocus,
    onDismiss: () -> Unit,
    onSelectDevice: (DroprPeerDevice) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    autoDismissAfterCompletedMs: Long = 1200L,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    qrContent: (@Composable (String) -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(focusState) {
        if (focusState is DroprSheetFocus.Completed) {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            delay(autoDismissAfterCompletedMs)
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onDismiss()
        },
        sheetState = sheetState,
        modifier = modifier,
        shape = DroprSheetTokens.SheetShape,
        containerColor = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        scrimColor = colors.scrim.copy(alpha = DroprSheetTokens.ScrimAlpha),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(DroprSheetTokens.HandleWidth)
                    .height(DroprSheetTokens.HandleHeight)
                    .clip(CircleShape)
                    .background(colors.onSurfaceVariant.copy(alpha = DroprSheetTokens.HandleAlpha))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = DroprSheetTokens.HorizontalPadding)
                .padding(bottom = DroprSheetTokens.BottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (title != null && focusState !is DroprSheetFocus.QrOnly) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )
            }

            AnimatedContent(
                targetState = focusState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                },
                label = "dropr_sheet_focus"
            ) { state ->
                when (state) {
                    is DroprSheetFocus.Searching -> SearchingRadarAnimation()
                    is DroprSheetFocus.Devices -> DeviceListContent(
                        devices = state.items,
                        onSelectDevice = { device ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSelectDevice(device)
                        }
                    )
                    is DroprSheetFocus.QrOnly -> {
                        if (qrContent != null) {
                            qrContent(state.payload)
                        } else {
                            QrPayloadFallback(payload = state.payload)
                        }
                    }
                    is DroprSheetFocus.Completed -> CompletedContent(summary = state.summary)
                }
            }
        }
    }
}

@Composable
private fun DeviceListContent(
    devices: List<DroprPeerDevice>,
    onSelectDevice: (DroprPeerDevice) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(devices, key = { it.id }) { device ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectDevice(device) },
                color = colors.surfaceContainerHigh,
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface
                    )
                    if (device.subtitle != null) {
                        Text(
                            text = device.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QrPayloadFallback(payload: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = payload,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CompletedContent(summary: String) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✓",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onPrimaryContainer
            )
        }
        Text(
            text = summary,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
            textAlign = TextAlign.Center
        )
    }
}
