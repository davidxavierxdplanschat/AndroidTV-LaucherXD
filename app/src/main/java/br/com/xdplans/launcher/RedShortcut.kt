package br.com.xdplans.launcher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.SharedPreferences
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class RedShortcut : AccessibilityService(), SharedPreferences.OnSharedPreferenceChangeListener {
    companion object {
        const val OPEN = "br.com.xdplans.launcher.RED"
        var connected by mutableStateOf(false)
            private set
    }

    private val prefs by lazy { getSharedPreferences("home", MODE_PRIVATE) }
    private var lastHome = -3000L

    override fun onServiceConnected() {
        connected = true
        prefs.registerOnSharedPreferenceChangeListener(this)
        configure()
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences, key: String?) {
        if (key == "autoHome" || key == "red") configure()
    }

    private fun configure() {
        val info = serviceInfo ?: return
        info.eventTypes = if (prefs.getBoolean("autoHome", false))
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED else 0
        info.flags = if (prefs.getBoolean("red", false))
            AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS else 0
        serviceInfo = info
    }

    override fun onUnbind(intent: Intent?): Boolean {
        prefs.unregisterOnSharedPreferenceChangeListener(this)
        connected = false
        return super.onUnbind(intent)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean =
        prefs.getBoolean("red", false) && handleRed(event.keyCode, event.action, event.repeatCount) {
            startActivity(Intent(this, MainActivity::class.java)
                .setAction(OPEN).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }

    // Somente a atividade de início. Nunca redirecionar ajustes, diálogos ou outros apps.
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            !prefs.getBoolean("autoHome", false) ||
            !isGoogleHome(event.packageName?.toString(), event.className?.toString())) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastHome < 1500) return
        lastHome = now
        runCatching {
            startActivity(Intent(this, MainActivity::class.java)
                .setAction(OPEN).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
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

internal fun isGoogleHome(pkg: String?, activity: String?) =
    pkg == "com.google.android.apps.tv.launcherx" &&
        (activity == "$pkg.home.HomeActivity" || activity == "$pkg.home.VanillaModeHomeActivity")
