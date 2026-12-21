package br.com.xdplans.launcher

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import br.com.xdplans.launcher.data.*
import br.com.xdplans.launcher.ui.Home
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {
    private val catalog by lazy { Catalog(this) }
    private val prefs by lazy { getSharedPreferences("home", MODE_PRIVATE) }
    private var apps by mutableStateOf<List<Entry>?>(null)
    private var recent by mutableStateOf(emptyList<String>())
    private var refresh: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recent = prefs.getString("recent", null)?.split(",").orEmpty()
        setContent {
            var favorites by remember { mutableStateOf(prefs.getStringSet("favorites", null).orEmpty()) }
            var history by remember { mutableStateOf(prefs.getBoolean("history", true)) }
            var blue by remember { mutableStateOf(prefs.getBoolean("blue", false)) }
            Home(apps, catalog, favorites, recent, history, blue,
                open = { app ->
                    if (launchIntent(Intent.makeMainActivity(app.component))) {
                        recent = nextRecent(recent, app.id)
                        prefs.edit().putString("recent", recent.joinToString(",")).apply()
                    }
                },
                favorite = { id ->
                    favorites = if (id in favorites) favorites - id else favorites + id
                    prefs.edit().putStringSet("favorites", favorites).apply()
                },
                toggleHistory = {
                    history = !history
                    prefs.edit().putBoolean("history", history).apply()
                },
                toggleColor = {
                    blue = !blue
                    prefs.edit().putBoolean("blue", blue).apply()
                },
                settings = { launchIntent(Intent(android.provider.Settings.ACTION_SETTINGS)) }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refresh?.cancel()
        refresh = lifecycleScope.launch {
            apps = withContext(Dispatchers.IO) {
                runCatching { catalog.list() }.getOrDefault(emptyList())
            }
        }
    }

    private fun launchIntent(intent: Intent): Boolean = runCatching {
        startActivity(intent)
        true
    }.getOrElse {
        Toast.makeText(this, "Não foi possível abrir este aplicativo.", Toast.LENGTH_SHORT).show()
        false
    }
}
