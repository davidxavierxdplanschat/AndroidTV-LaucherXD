package br.com.xdplans.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.*
import br.com.xdplans.launcher.R
import br.com.xdplans.launcher.data.*
import java.text.Normalizer
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.*

private val muted = Color(0xFFBCBCC4)
private val LocalAccent = staticCompositionLocalOf { Color.Red }

internal fun String.foldName() = Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
    .filter { it.category != CharCategory.NON_SPACING_MARK }

@Composable
fun Home(
    apps: List<Entry>?, catalog: Catalog, favorites: Set<String>, recent: List<String>,
    history: Boolean, blue: Boolean, open: (Entry) -> Unit, favorite: (String) -> Unit,
    isHome: Boolean, prompt: Boolean, dismiss: () -> Unit, define: () -> Unit,
    redPress: Int, redActive: Boolean, accessibility: () -> Unit,
    toggleHistory: () -> Unit, toggleColor: () -> Unit, settings: () -> Unit
) {
    var config by remember(redPress) { mutableStateOf(false) }
    var search by remember(redPress) { mutableStateOf(false) }
    var query by remember(redPress) { mutableStateOf("") }
    val first = remember { FocusRequester() }
    val results = remember(apps, favorites, query) {
        val term = query.foldName()
        apps.orEmpty().filter { term in it.name.foldName() }.sortedByDescending { it.id in favorites }
    }
    val last = if (history && query.isEmpty()) recent.mapNotNull { id ->
        apps?.find { it.id == id }
    } else emptyList()
    // Voltar nunca encerra a tela inicial.
    BackHandler { if (config) config = false else if (query.isNotEmpty()) query = "" else first.requestFocus() }
    CompositionLocalProvider(LocalAccent provides if (blue) Color(0xFF47BAFF) else Color(0xFFFF233D)) {
        MaterialTheme {
            Column(Modifier.fillMaxSize().background(Color.Black).padding(36.dp, 20.dp)) {
                Clock()
                Spacer(Modifier.height(14.dp))
                if (config) {
                    Text("Configurações", fontSize = 24.sp, color = Color.White)
                    Spacer(Modifier.height(12.dp))
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        Action("Recentes · " + if (history) "visíveis" else "ocultos",
                            Modifier.focusRequester(first), toggleHistory)
                        Action("Destaque · " + if (blue) "azul" else "vermelho XD", click = toggleColor)
                        Action(
                            if (isHome) "Tela inicial padrão · É padrão"
                            else "Tela inicial padrão · Não é padrão · Definir",
                            click = if (isHome) settings else define
                        )
                        Action("Botão vermelho · " + if (redActive) "Ativo · Gerenciar" else "Ativar em Acessibilidade",
                            click = accessibility)
                        Action("Configurações do Android TV", click = settings)
                        Action("Voltar", click = { config = false })
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Action(query.ifEmpty { "Buscar apps" }, Modifier.focusRequester(first).widthIn(max = 280.dp)) {
                            search = true
                        }
                        if (query.isNotEmpty()) Action("Limpar") { query = "" }
                        Action("Configurações") { config = true }
                    }
                    val state = rememberLazyGridState()
                    LaunchedEffect(query, redPress) { state.scrollToItem(0) }
                    LazyVerticalGrid(
                        GridCells.Fixed(5), Modifier.weight(1f).fillMaxWidth(), state,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(6.dp, 10.dp)
                    ) {
                        if (last.isNotEmpty()) {
                            heading("Recentes")
                            items(last, key = { "recent:" + it.id }) {
                                Tile(it, catalog, it.id in favorites, open, favorite)
                            }
                        }
                        heading(when {
                            apps == null -> "Carregando aplicativos…"
                            results.isEmpty() -> "Nenhum aplicativo encontrado"
                            query.isNotEmpty() -> "Resultados · ${results.size}"
                            else -> "Todos os aplicativos · ${results.size}"
                        })
                        items(results, key = { it.id }) {
                            Tile(it, catalog, it.id in favorites, open, favorite)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("XD PLANS", color = LocalAccent.current, fontWeight = FontWeight.Bold)
                    Text(if (config) "Voltar para a tela inicial" else "OK abre   ·   Segure OK ou use Menu para favoritar", color = muted)
                }
            }
            LaunchedEffect(config, redPress) { first.requestFocus() }
            if (prompt && !isHome) HomePrompt(define, dismiss)
            else if (search) Search(query, { search = false }) { query = it.trim(); search = false }
        }
    }
}

private fun LazyGridScope.heading(title: String) {
    item(span = { GridItemSpan(maxLineSpan) }) {
        Text(title, fontSize = 17.sp, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Clock() {
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            delay(60000L - System.currentTimeMillis() % 60000L)
        }
    }
    val date = remember { DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-BR")) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.xd), null, Modifier.size(78.dp))
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(when (now.hour) {
                in 5..11 -> "Bom dia"
                in 12..17 -> "Boa tarde"
                else -> "Boa noite"
            }, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(now.format(date), color = muted, fontSize = 17.sp)
        }
        Text(now.format(DateTimeFormatter.ofPattern("HH:mm")), fontSize = 58.sp,
            fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun Panel(modifier: Modifier, click: () -> Unit, hold: (() -> Unit)? = null,
                  content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Surface(
        onClick = click, onLongClick = hold, modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(shape),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
        border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(3.dp, LocalAccent.current), shape = shape)),
        colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xFF171719), focusedContainerColor = Color(0xFF303035))
    ) { content() }
}

@Composable
private fun Action(label: String, modifier: Modifier = Modifier, click: () -> Unit) {
    Panel(modifier.padding(vertical = 5.dp), click) {
        Text(label, Modifier.padding(17.dp, 9.dp), color = Color.White, fontSize = 16.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Tile(app: Entry, catalog: Catalog, starred: Boolean, open: (Entry) -> Unit, favorite: (String) -> Unit) {
    val icon by produceState<ImageBitmap?>(null, app.component) {
        value = withContext(Dispatchers.IO) { catalog.icon(app)?.asImageBitmap() }
    }
    Panel(Modifier.onPreviewKeyEvent {
        if (it.key != Key.Menu) false else {
            if (it.type == KeyEventType.KeyUp) favorite(app.id)
            true
        }
    }, { open(app) }, { favorite(app.id) }) {
        Box(Modifier.fillMaxWidth().padding(8.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                    icon?.let { Image(it, null, Modifier.fillMaxSize()) }
                        ?: Text(app.name.take(1), color = Color.White, fontSize = 26.sp)
                }
                Text(app.name, Modifier.padding(top = 5.dp), color = Color.White, fontSize = 15.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (starred) Text("★", Modifier.align(Alignment.TopEnd), color = LocalAccent.current, fontSize = 19.sp)
        }
    }
}

@Composable
private fun Search(initial: String, dismiss: () -> Unit, apply: (String) -> Unit) {
    Dialog(onDismissRequest = dismiss) {
        var text by remember { mutableStateOf(initial) }
        val field = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        Column(Modifier.background(Color(0xFF151517), RoundedCornerShape(14.dp)).padding(22.dp)) {
            Text("Nome do aplicativo", color = Color.White)
            BasicTextField(text, { text = it }, Modifier.fillMaxWidth().padding(vertical = 12.dp)
                .focusRequester(field).border(2.dp, LocalAccent.current).padding(12.dp),
                singleLine = true, textStyle = TextStyle(color = Color.White, fontSize = 20.sp),
                cursorBrush = SolidColor(LocalAccent.current),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { apply(text) }))
            Action("Buscar") { apply(text) }
        }
        LaunchedEffect(Unit) { field.requestFocus(); keyboard?.show() }
    }
}

@Composable
private fun HomePrompt(define: () -> Unit, dismiss: () -> Unit) {
    val red = Color(0xFFFF233D)
    val confirm = remember { FocusRequester() }
    Dialog(onDismissRequest = dismiss) {
        CompositionLocalProvider(LocalAccent provides red) {
            Column(
                Modifier.width(520.dp).background(Color(0xFF09090B), RoundedCornerShape(20.dp))
                    .border(1.dp, Color(0xFF512027), RoundedCornerShape(20.dp)).padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.xd), null, Modifier.size(50.dp))
                    Text("XD PLANS", Modifier.padding(start = 10.dp), color = red,
                        fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
                Text("Você quer deixar o Launcher XD como tela inicial padrão?",
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 31.sp)
                Text("O botão de início do controle abrirá o Launcher XD. Você pode mudar isso nas configurações da TV.",
                    color = muted, fontSize = 16.sp, lineHeight = 22.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Action("Sim, deixar como padrão", Modifier.focusRequester(confirm), define)
                    Action("Agora não", click = dismiss)
                }
            }
            LaunchedEffect(Unit) { confirm.requestFocus() }
        }
    }
}
