package cz.dropr.sheetkit

/**
 * Dominantni obsah uvnitr panelu (Single-Focus pravidlo).
 * V jeden okamzik se zobrazuje vzdy jen jedna hlavni vec.
 */
sealed interface DroprSheetFocus {
    data object Searching : DroprSheetFocus
    data class Devices(val items: List<DroprPeerDevice>) : DroprSheetFocus
    data class QrOnly(val payload: String) : DroprSheetFocus
    data class Completed(val summary: String) : DroprSheetFocus
}

data class DroprPeerDevice(
    val id: String,
    val name: String,
    val subtitle: String? = null
)
