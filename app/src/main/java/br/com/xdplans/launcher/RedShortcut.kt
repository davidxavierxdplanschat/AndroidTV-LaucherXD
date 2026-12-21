package br.com.xdplans.launcher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class RedShortcut : AccessibilityService() {
    companion object {
        const val OPEN = "br.com.xdplans.launcher.RED"
        var connected by mutableStateOf(false)
            private set
    }

    override fun onServiceConnected() { connected = true }

    override fun onUnbind(intent: Intent?): Boolean {
        connected = false
        return super.onUnbind(intent)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean =
        handleRed(event.keyCode, event.action, event.repeatCount) {
            startActivity(Intent(this, MainActivity::class.java)
                .setAction(OPEN).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
}

// Uma abertura por toque. A tecla solta e as repetições não chegam ao app de origem.
internal fun handleRed(code: Int, action: Int, repeats: Int, open: () -> Unit): Boolean {
    if (code != KeyEvent.KEYCODE_PROG_RED) return false
    if (action == KeyEvent.ACTION_DOWN && repeats == 0) {
        return runCatching { open() }.isSuccess
    }
    return true
}
