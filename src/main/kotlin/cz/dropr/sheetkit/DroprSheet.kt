package cz.dropr.sheetkit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    qrContent: (@Composable (String) -> Unit)? = null,
    settings: DroprSheetSettings = DroprSheetSettings()
) {
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch {
            sheetState.hide()
            onDismiss()
        }
    }

    // Časovač musí zavolat aktuální callback, ne ten z první kompozice.
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(focusState) {
        if (focusState is DroprSheetFocus.Completed) {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            delay(autoDismissAfterCompletedMs)
            sheetState.hide() // nejdřív animace zavření, až pak odebrání panelu
            currentOnDismiss()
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

            // Jedna výška pro všechny stavy, panel při změně neposkakuje.
            val searchingLabel = stringResource(R.string.dropr_searching)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        when {
                            focusState !is DroprSheetFocus.Custom ->
                                Modifier.height(DroprSheetTokens.ContentHeight)
                            focusState.height != null -> Modifier.height(focusState.height)
                            else -> Modifier.wrapContentHeight()
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                val showSearching = focusState is DroprSheetFocus.Searching ||
                    (focusState is DroprSheetFocus.Devices && focusState.items.isEmpty())
                if (showSearching) {
                    Box(Modifier.semantics { contentDescription = searchingLabel }) {
                        settings.searching()
                    }
                } else when (focusState) {
                    is DroprSheetFocus.Devices -> DeviceListContent(
                        devices = focusState.items,
                        onSelectDevice = { device ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSelectDevice(device)
                        }
                    )
                    is DroprSheetFocus.QrOnly ->
                        if (qrContent != null) qrContent(focusState.payload)
                        else QrPayloadFallback(payload = focusState.payload)
                    is DroprSheetFocus.Completed -> settings.completed?.let { animation ->
                        StatusContent(focusState.summary) { animation() }
                    } ?: CompletedContent(summary = focusState.summary)
                    is DroprSheetFocus.Tiles -> TileGrid(focusState.items)
                    is DroprSheetFocus.About -> AboutContent(focusState)
                    DroprSheetFocus.Searching -> Unit
                    is DroprSheetFocus.Loading -> StatusContent(focusState.message) {
                        settings.loading()
                    }
                    is DroprSheetFocus.Progress -> StatusContent(focusState.message) {
                        LinearProgressIndicator(
                            progress = { focusState.progress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is DroprSheetFocus.Message -> StatusContent(focusState.title) {
                        Text(focusState.text, textAlign = TextAlign.Center)
                        if (focusState.actionLabel != null) {
                            Button(onClick = focusState.onAction) { Text(focusState.actionLabel) }
                        }
                    }
                    is DroprSheetFocus.Custom -> Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (focusState.scrollable) {
                                    Modifier.verticalScroll(rememberScrollState())
                                } else Modifier
                            )
                    ) {
                        focusState.content(this, close)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusContent(heading: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(heading, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        content()
    }
}

@Composable
private fun DeviceListContent(
    devices: List<DroprPeerDevice>,
    onSelectDevice: (DroprPeerDevice) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    // Discovery může stejné zařízení nahlásit dvakrát; duplicitní klíč shodí LazyColumn.
    val uniqueDevices = devices.distinctBy { it.id }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(uniqueDevices, key = { it.id }) { device ->
            Surface(
                onClick = { onSelectDevice(device) },
                modifier = Modifier.fillMaxWidth(),
                color = colors.surfaceContainerHigh,
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (device.iconRes != null) {
                        Icon(
                            painter = painterResource(device.iconRes),
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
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
}

@Composable
private fun QrPayloadFallback(payload: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxSize(),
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
            .padding(vertical = 28.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .clearAndSetSemantics {} // TalkBack nemá číst znak ✓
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
