package cz.dropr.sheetkit

import androidx.compose.runtime.Composable

/** Sem jen dosaď vlastní animace. Co nevyplníš, zůstane výchozí. */
class DroprSheetSettings(
    val searching: @Composable () -> Unit = {},
    val loading: @Composable () -> Unit = searching,
    val completed: (@Composable () -> Unit)? = null
)
