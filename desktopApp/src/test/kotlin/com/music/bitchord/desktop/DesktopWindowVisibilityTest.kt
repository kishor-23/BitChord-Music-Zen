package com.music.bitchord.desktop

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesktopWindowVisibilityTest {
    @Test
    fun `close request exits when closeToTray is disabled even if tray icon is enabled`() {
        val oldKeep = DesktopWindowVisibility.keepRunningWhenClosed
        val oldTray = DesktopWindowVisibility.trayEnabled.value
        try {
            DesktopWindowVisibility.configureTray(enabled = true, closeToTray = false)
            assertTrue(DesktopWindowVisibility.onCloseRequest())

            DesktopWindowVisibility.configureTray(enabled = true, closeToTray = true)
            assertFalse(DesktopWindowVisibility.onCloseRequest())
        } finally {
            DesktopWindowVisibility.configureTray(enabled = oldTray, closeToTray = oldKeep)
            DesktopWindowVisibility.show()
        }
    }
}
