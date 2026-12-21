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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.*

private val muted = Color(0xFFBCBCC4)
internal val LocalAccent = staticCompositionLocalOf { Color.Red }

internal fun String.foldName() = Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
    .filter { it.category != CharCategory.NON_SPACING_MARK }

@Composable
fun Home(
    apps: List<Entry>?, catalog: Catalog, favorites: Set<String>, recent: List<String>,
    history: Boolean, blue: Boolean, open: (Entry) -> Unit, favorite: (String) -> Unit,
    isHome: Boolean, prompt: Boolean, dismiss: () -> Unit, define: () -> Unit,
    shortcutReady: Boolean, redPress: Int, shortcutStatus: String, accessibility: () -> Unit,
    toggleHistory: () -> Unit, toggleColor: () -> Unit, settings: () -> Unit
) {
    var config by remember(redPress) { mutableStateOf(false) }
    var search by remember(redPress) { mutableStateOf(false) }
    var query by remember(redPress) { mutableStateOf("") }
    var all by remember(redPress) { mutableStateOf(false) }
    val first = remember { FocusRequester() }
    val initial = remember { FocusRequester() }
    val results = remember(apps, favorites, query) {
        val term = query.foldName()
        apps.orEmpty().filter { term in it.name.foldName() }.sortedByDescending { it.id in favorites }
    }
    val last = if (history && query.isEmpty()) recent.mapNotNull { id ->
        apps?.find { it.id == id }
    } else emptyList()
    val library = all || query.isNotEmpty()
    val pinned = results.filter { it.id in favorites }
    val featured = if (pinned.isEmpty()) results.take(5) else pinned
    // Voltar nunca encerra a tela inicial.
    BackHandler {
        when {
            config -> config = false
            query.isNotEmpty() -> query = ""
            all -> all = false
            else -> first.requestFocus()
        }
    }
    CompositionLocalProvider(LocalAccent provides if (blue) Color(0xFF47BAFF) else Color(0xFFFF233D)) {
        MaterialTheme {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                Image(painterResource(R.drawable.cinema), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                Column(Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 14.dp)) {
                    if (!config) CinemaHeader({ search = true }, { config = true }, Modifier.focusRequester(first))
                    CinemaClock()
                    if (config) {
                        Text("Configurações", fontSize = 24.sp, color = Color.White)
                        Spacer(Modifier.height(12.dp))
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            Action("Recentes · " + if (history) "visíveis" else "ocultos",
                                Modifier.focusRequester(first), toggleHistory)
                            Action("Destaque · " + if (blue) "azul" else "vermelho XD", click = toggleColor)
                            Action(
                                if (isHome) "Tela inicial padrão · XD selecionado"
                                else "Tela inicial padrão · Não é padrão · Definir",
                                click = if (isHome) settings else define
                            )
                            Action("Início e atalhos · $shortcutStatus",
                                click = accessibility)
                            Action("Configurações do Android TV", click = settings)
                            Action("Voltar", click = { config = false })
                        }
                    } else {
                        val state = key(library, query, redPress) { rememberLazyGridState() }
                        LaunchedEffect(library, query, redPress, results.isEmpty(), prompt) {
                            state.scrollToItem(0)
                            if (!prompt && results.isNotEmpty()) {
                                withFrameNanos { }
                                initial.requestFocus()
                            }
                        }
                        LazyVerticalGrid(
                            GridCells.Fixed(5), Modifier.weight(1f).fillMaxWidth(), state,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(5.dp, 9.dp)
                        ) {
                            if (results.isEmpty()) {
                                heading(if (apps == null) "Carregando aplicativos…" else "Nenhum aplicativo encontrado")
                            } else {
                                val shown = if (library) results else featured
                                heading(when {
                                    query.isNotEmpty() -> "Busca · $query   /   Voltar para limpar"
                                    library -> "Todos os apps"
                                    pinned.isEmpty() -> "Aplicativos"
                                    else -> "Favoritos"
                                }, if (!library && pinned.isNotEmpty()) "★" else "")
                                itemsIndexed(shown, key = { _, item -> item.id }) { index, item ->
                                    Tile(item, catalog, library && item.id in favorites, open, favorite,
                                        if (index == 0) Modifier.focusRequester(initial) else Modifier)
                                }
                            }
                            if (!library && results.isNotEmpty()) {
                                heading(if (last.isNotEmpty()) "Recentes" else "Biblioteca",
                                    if (last.isNotEmpty()) "↶" else "")
                                items(last.take(4), key = { "recent:" + it.id }) {
                                    Tile(it, catalog, false, open, favorite, Modifier)
                                }
                                item(key = "all") {
                                    Panel(Modifier, { all = true }) {
                                        Column(Modifier.fillMaxWidth().aspectRatio(16f/9),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally) {
                                            repeat(3) {
                                                Row {
                                                    repeat(3) {
                                                        Box(Modifier.padding(1.4.dp).size(9.dp)
                                                            .background(Color.White, RoundedCornerShape(2.dp)))
                                                    }
                                                }
                                            }
                                            Text("Todos os apps", Modifier.padding(top = 6.dp),
                                                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    CinemaFooter(shortcutReady && !config)
                }
            }
            LaunchedEffect(config, redPress, results.isEmpty()) {
                if (config || results.isEmpty()) first.requestFocus()
            }
            if (prompt && !isHome) HomePrompt(define, dismiss)
            else if (search) Search(query, { search = false }) { query = it.trim(); search = false }
        }
    }
}

private fun LazyGridScope.heading(title: String, symbol: String = "") {
    item(span = { GridItemSpan(maxLineSpan) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (symbol == "↶") {
                val tint = LocalAccent.current
                Canvas(Modifier.padding(end = 9.dp).size(22.dp)) {
                    val r = size.width / 2
                    val line = r * .16f
                    drawArc(tint, 176f, 325f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(line))
                    fun point(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(x*r, y*r)
                    drawLine(tint, point(-.26f,.7f), point(0f,1.1f), line)
                    drawLine(tint, point(0f,1.1f), point(.37f,.77f), line)
                    drawLine(tint, center, point(1f,.38f), line)
                    drawLine(tint, center, point(1.43f,1.3f), line)
                }
            } else if (symbol.isNotEmpty()) Text(symbol, Modifier.padding(end = 9.dp),
                color = LocalAccent.current, fontSize = 26.sp, lineHeight = 29.sp)
            Text(title, fontSize = 22.sp, lineHeight = 29.sp, color = Color.White,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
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
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow(LocalAccent.current.copy(alpha = .65f), 12.dp)),
        border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(3.dp, LocalAccent.current), shape = shape)),
        colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xFF171719), focusedContainerColor = Color(0xFF303035))
    ) { content() }
}

@Composable
internal fun Action(label: String, modifier: Modifier = Modifier, click: () -> Unit) {
    Panel(modifier.padding(vertical = 5.dp), click) {
        Text(label, Modifier.padding(17.dp, 9.dp), color = Color.White, fontSize = 16.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Tile(app: Entry, catalog: Catalog, starred: Boolean, open: (Entry) -> Unit,
                 favorite: (String) -> Unit, modifier: Modifier) {
    val art by produceState<Artwork?>(null, app.component) {
        value = withContext(Dispatchers.IO) { catalog.art(app) }
    }
    Panel(modifier.onPreviewKeyEvent {
        if (it.key != Key.Menu) false else {
            if (it.type == KeyEventType.KeyUp) favorite(app.id)
            true
        }
    }, { open(app) }, { favorite(app.id) }) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9).clip(RoundedCornerShape(10.dp))) {
            val image = art
            if (image != null && image.wide) {
                Image(image.bitmap.asImageBitmap(), app.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Column(Modifier.fillMaxSize().padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    image?.let { Image(it.bitmap.asImageBitmap(), null, Modifier.size(48.dp)) }
                    Text(app.name, color = Color.White, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (starred) Text("★", Modifier.align(Alignment.TopEnd).padding(5.dp),
                color = LocalAccent.current, fontSize = 19.sp)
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
                Text("Escolha o XD para abrir seus apps sem anúncios. Depois vamos conferir o destino do botão HOME.",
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
