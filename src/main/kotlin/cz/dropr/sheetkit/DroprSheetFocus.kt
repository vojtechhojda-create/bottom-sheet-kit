package cz.dropr.sheetkit

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp

/**
 * Dominantni obsah uvnitr panelu (Single-Focus pravidlo).
 * V jeden okamzik se zobrazuje vzdy jen jedna hlavni vec.
 */
sealed interface DroprSheetFocus {
    data object Searching : DroprSheetFocus
    data class Devices(val items: List<DroprPeerDevice>) : DroprSheetFocus
    data class QrOnly(val payload: String) : DroprSheetFocus
    data class Completed(val summary: String) : DroprSheetFocus

    /** Čekání; zobrazí searchingAnimation a text. */
    data class Loading(val message: String) : DroprSheetFocus

    /** Průběh přenosu, progress 0f až 1f. */
    data class Progress(val message: String, val progress: Float) : DroprSheetFocus

    /** Chyba, potvrzení nebo informace s volitelným tlačítkem. */
    data class Message(
        val title: String,
        val text: String,
        val actionLabel: String? = null,
        val onAction: () -> Unit = {}
    ) : DroprSheetFocus

    /** Čtverečky s ikonou a popiskem. */
    data class Tiles(val items: List<DroprTile>) : DroprSheetFocus

    /** O aplikaci: velká ikona, název, verze, popis a dlaždice s odkazy. */
    data class About(
        val appName: String,
        val version: String,
        val description: String,
        @DrawableRes val iconRes: Int? = null,
        val links: List<DroprTile> = emptyList()
    ) : DroprSheetFocus

    /** Cokoliv dalšího. */
    class Custom(
        /** null = výška podle obsahu. */
        val height: Dp? = null,
        /** Vypni, pokud uvnitř máš LazyColumn nebo mřížku (a nastav height). */
        val scrollable: Boolean = true,
        /** close() zavře panel. */
        val content: @Composable ColumnScope.(close: () -> Unit) -> Unit
    ) : DroprSheetFocus
}

data class DroprPeerDevice(
    val id: String,
    val name: String,
    val subtitle: String? = null,
    @DrawableRes val iconRes: Int? = null
)

data class DroprTile(
    val label: String,
    @DrawableRes val iconRes: Int? = null,
    val onClick: () -> Unit = {}
)
