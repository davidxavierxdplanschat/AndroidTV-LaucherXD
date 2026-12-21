package br.com.xdplans.launcher.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.tv.material3.*
import br.com.xdplans.launcher.R
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.*

@Composable
internal fun CinemaHeader(search: () -> Unit, settings: () -> Unit, modifier: Modifier) {
    Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.wordmark), "XD", Modifier.size(78.dp, 34.dp))
        Text("LAUNCHER", Modifier.padding(start = 18.dp).weight(1f), color = Color.White,
            fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
        Tool("Buscar", modifier, search)
        Spacer(Modifier.width(14.dp))
        Tool("Configurações", Modifier, settings)
    }
}

@Composable
private fun Tool(label: String, modifier: Modifier, click: () -> Unit) {
    Surface(onClick = click, modifier = modifier,
        colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent,
            focusedContainerColor = Color(0xFF303035)),
        border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(2.dp, LocalAccent.current)))
    ) {
        Row(Modifier.padding(10.dp, 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(21.dp)) {
                val r = size.width / 2
                val line = r * .14f
                if (label == "Buscar") {
                    drawCircle(Color.White, r*.66f, center*.8f, style = Stroke(line))
                    drawLine(Color.White, center*1.28f, center*1.9f, line)
                } else {
                    drawCircle(Color.White, r*.7f, style = Stroke(line))
                    drawCircle(Color.White, r*.26f, style = Stroke(line))
                    repeat(8) {
                        val a = it * PI / 4
                        val ray = Offset(cos(a).toFloat(), sin(a).toFloat()) * r
                        drawLine(Color.White, center + ray*.69f, center + ray, line*2)
                    }
                }
            }
            Text(label, Modifier.padding(start = 9.dp), color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
internal fun CinemaClock() {
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            delay(60000L - System.currentTimeMillis() % 60000L)
        }
    }
    val date = remember { DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("pt-BR")) }
    val greeting = when (now.hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }
    Row(Modifier.fillMaxWidth().height(116.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("$greeting, David", fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = (-1).sp,
                fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(now.format(date).replaceFirstChar { it.uppercase() }, color = Color(0xFFCACACA),
                fontSize = 20.sp, lineHeight = 25.sp)
        }
        Text(now.format(DateTimeFormatter.ofPattern("HH:mm")), fontSize = 78.sp,
            lineHeight = 86.sp, letterSpacing = (-2).sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
internal fun CinemaFooter(active: Boolean) {
    Row(Modifier.fillMaxWidth().height(38.dp), verticalAlignment = Alignment.CenterVertically) {
        if (active) {
            Box(Modifier.size(16.dp).background(Color(0xFFED1024), CircleShape))
            Text("Botão vermelho abre o XD", Modifier.padding(start = 10.dp, end = 28.dp),
                color = Color.White, fontSize = 14.sp)
        }
        Text("OK", Modifier.border(1.dp, Color.White, RoundedCornerShape(5.dp)).padding(6.dp, 1.dp),
            fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
        Text("Segure para favoritar", Modifier.padding(start = 10.dp).weight(1f), color = Color.White, fontSize = 14.sp)
        Text("XD PLANS", color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
    }
}
