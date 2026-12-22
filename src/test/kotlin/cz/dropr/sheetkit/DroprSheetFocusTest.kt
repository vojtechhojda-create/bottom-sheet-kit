package cz.dropr.sheetkit

import org.junit.Assert.assertEquals
import org.junit.Test

class DroprSheetFocusTest {
    @Test
    fun peerDeviceHoldsExpectedFields() {
        val peer = DroprPeerDevice(id = "pc-1", name = "Workstation", subtitle = "LAN · mTLS 1.3")
        assertEquals("pc-1", peer.id)
        assertEquals("Workstation", peer.name)
        assertEquals("LAN · mTLS 1.3", peer.subtitle)
    }
}
