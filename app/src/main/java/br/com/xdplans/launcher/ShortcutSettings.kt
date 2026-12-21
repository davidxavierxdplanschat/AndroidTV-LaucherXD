package br.com.xdplans.launcher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import br.com.xdplans.launcher.ui.Action

// A mesma configuração fica disponível no serviço do Android e dentro do launcher.
class ShortcutSettings : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ShortcutPanel { finish() } }
    }
}

@Composable
fun ShortcutPanel(done: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("home", 0) }
    val first = remember { FocusRequester() }
    val home = remember { DefaultHome(context) }
    var auto by remember { mutableStateOf(prefs.getBoolean("autoHome", false)) }
    var red by remember { mutableStateOf(prefs.getBoolean("red", false)) }
    val active = RedShortcut.connected
    val white = Color.White
    val muted = Color(0xFFCCCCD4)
    BackHandler { done() }
    MaterialTheme {
        Column(Modifier.fillMaxSize().background(Color.Black).padding(48.dp, 22.dp)
            .verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("XD PLANS    /    INÍCIO E ATALHOS", color = Color(0xFFFF3349), fontWeight = FontWeight.Bold)
            Text("Sua tela inicial", fontSize = 29.sp, color = white, fontWeight = FontWeight.Bold)
            Text(when {
                home.routesToXd() -> "O Android encaminha o botão HOME ao Launcher XD."
                home.isDefault() -> "Você escolheu o XD, mas a TV ainda encaminha HOME para outra tela."
                else -> "O Android ainda encaminha HOME para outra tela."
            }, color = white, fontSize = 17.sp)
            Text("Se o Google TV Home aparecer, inclusive ao ligar a TV, o XD pode abrir em seguida. Isso também vale ao abrir o Google TV Home manualmente.", color = muted)
            Action("Abrir XD após o Google TV Home · " + if (auto) "Sim" else "Não",
                Modifier.focusRequester(first)) {
                auto = !auto
                prefs.edit().putBoolean("autoHome", auto).apply()
            }
            Action("Atalho extra no botão vermelho · " + if (red) "Sim" else "Não") {
                red = !red
                prefs.edit().putBoolean("red", red).apply()
            }
            Text("Acessibilidade " + (if (active) "ativa" else "desativada") +
                "  ·  O serviço recebe mudanças de janela do Google TV ou teclas conforme a escolha. Só trata o vermelho, substituindo sua função. Não lê a tela, grava ou envia dados.",
                color = muted, fontSize = 15.sp, lineHeight = 19.sp)
            if (!active && (auto || red)) {
                Text("Ative “Launcher XD · Início e atalhos” em Serviços e volte aqui.", color = white)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                if (active || auto || red) {
                    Action(if (active) "Gerenciar acesso" else "Abrir Acessibilidade") {
                        runCatching { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                            .onFailure { Toast.makeText(context, "Abra Acessibilidade nas configurações da TV.", Toast.LENGTH_LONG).show() }
                    }
                }
                Action(if (!active && (auto || red)) "Continuar sem ativar" else "Concluir", click = done)
            }
        }
        LaunchedEffect(Unit) { first.requestFocus() }
    }
}
