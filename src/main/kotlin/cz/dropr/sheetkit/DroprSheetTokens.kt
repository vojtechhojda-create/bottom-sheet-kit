package cz.dropr.sheetkit

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object DroprSheetTokens {
    val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val HandleWidth = 36.dp
    val HandleHeight = 4.dp
    val HorizontalPadding = 20.dp
    val BottomPadding = 24.dp
    val ScrimAlpha = 0.55f
    val HandleAlpha = 0.42f

    val FocusTransitionSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val RadarPulseDurationMs = 1800
}
