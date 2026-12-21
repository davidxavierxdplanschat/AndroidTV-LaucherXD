package br.com.xdplans.launcher

import android.view.KeyEvent.*
import org.junit.Assert.*
import org.junit.Test

class RedShortcutTest {
    @Test fun abreUmaVezPorToque() {
        var count = 0
        assertTrue(handleRed(KEYCODE_PROG_RED, ACTION_DOWN, 0) { count++ })
        assertTrue(handleRed(KEYCODE_PROG_RED, ACTION_DOWN, 1) { count++ })
        assertTrue(handleRed(KEYCODE_PROG_RED, ACTION_UP, 0) { count++ })
        assertEquals(1, count)
    }

    @Test fun preservaOutrasTeclas() {
        for (code in listOf(KEYCODE_PROG_BLUE, KEYCODE_PROG_GREEN, KEYCODE_PROG_YELLOW,
            KEYCODE_HOME, KEYCODE_BACK, KEYCODE_DPAD_CENTER)) {
            assertFalse(handleRed(code, ACTION_DOWN, 0) { fail() })
            assertFalse(handleRed(code, ACTION_UP, 0) { fail() })
        }
    }

    @Test fun trataFalhaAoAbrir() {
        assertFalse(handleRed(KEYCODE_PROG_RED, ACTION_DOWN, 0) { throw SecurityException() })
    }

    @Test fun somenteTelaInicialDoGoogle() {
        val pkg = "com.google.android.apps.tv.launcherx"
        assertTrue(isGoogleHome(pkg, "$pkg.home.HomeActivity"))
        assertTrue(isGoogleHome(pkg, "$pkg.home.VanillaModeHomeActivity"))
        assertFalse(isGoogleHome(pkg, "$pkg.settings.SettingsActivity"))
        assertFalse(isGoogleHome("outro", "$pkg.home.HomeActivity"))
        assertFalse(isGoogleHome(null, null))
    }
}
