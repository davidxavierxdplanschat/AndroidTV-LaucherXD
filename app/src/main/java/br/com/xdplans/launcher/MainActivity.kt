package br.com.xdplans.launcher

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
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

    private var redEnabled by mutableStateOf(false)
    private var redPress by mutableIntStateOf(0)
    private var shortcutPanel by mutableStateOf(false)
    private val home by lazy { DefaultHome(this) }
    private var isHome by mutableStateOf(false)
    private var prompt by mutableStateOf(false)
    private val chooser = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        // O firmware pode devolver RESULT_CANCELED mesmo após mudar a preferência.
        isHome = home.isDefault()
    }

    private fun checkOpening() {
        isHome = home.isDefault()
        prompt = !isHome && !prefs.getBoolean("skipHomePrompt", false)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == RedShortcut.OPEN) {
            redPress++
            shortcutPanel = false
            prefs.edit().putBoolean("shortcutsSeen", true).apply()
        }
        checkOpening()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("prompt", prompt)
        super.onSaveInstanceState(outState)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkOpening()
        if (savedInstanceState != null) prompt = prompt && savedInstanceState.getBoolean("prompt")
        shortcutPanel = !prefs.getBoolean("shortcutsSeen", false)
        recent = prefs.getString("recent", null)?.split(",").orEmpty()
        setContent {
            var favorites by remember { mutableStateOf(prefs.getStringSet("favorites", null).orEmpty()) }
            var history by remember { mutableStateOf(prefs.getBoolean("history", true)) }
            var blue by remember { mutableStateOf(prefs.getBoolean("blue", false)) }
            if (!prompt && shortcutPanel) {
                ShortcutPanel {
                    shortcutPanel = false
                    prefs.edit().putBoolean("shortcutsSeen", true).apply()
                }
                return@setContent
            }
            val shortcutReady = redEnabled && RedShortcut.connected
            LaunchedEffect(shortcutReady, prompt, apps != null) {
                if (shortcutReady && !prompt && apps != null && !prefs.getBoolean("redTipShown", false)) {
                    delay(900)
                    Toast.makeText(this@MainActivity,
                        "Aperte o botão vermelho do controle para abrir o Launcher XD.",
                        Toast.LENGTH_LONG).show()
                    prefs.edit().putBoolean("redTipShown", true).apply()
                }
            }
            Home(apps, catalog, favorites, recent, history, blue,
                isHome = isHome, prompt = prompt,
                shortcutReady = shortcutReady, redPress = redPress, shortcutStatus = if (RedShortcut.connected) "Acesso ativo" else "Configurar",
                accessibility = { shortcutPanel = true },
                dismiss = {
                    prompt = false
                    prefs.edit().putBoolean("skipHomePrompt", true).apply()
                },
                define = {
                    prompt = false
                    if (!home.isDefault() && !home.request { chooser.launch(it) }) {
                        Toast.makeText(this, "A TV não abriu a seleção de tela inicial. Confira os apps padrão nas configurações da TV.", Toast.LENGTH_LONG).show()
                    }
                },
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
        redEnabled = prefs.getBoolean("red", false)
        val wasHome = isHome
        isHome = home.isDefault()
        if (isHome) prompt = false
        else if (wasHome) prompt = !prefs.getBoolean("skipHomePrompt", false)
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
