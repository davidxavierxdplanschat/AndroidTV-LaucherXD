package br.com.xdplans.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap
import java.text.Collator
import java.util.Locale

data class Entry(val component: ComponentName, val name: String) {
    val id get() = component.packageName
}

class Catalog(context: Context) {
    private val pm = context.packageManager
    private val self = context.packageName
    private val icons = LruCache<ComponentName, Bitmap>(48)

    // A entrada de TV tem prioridade quando o pacote também oferece a versão móvel.
    @Suppress("DEPRECATION")
    fun list(): List<Entry> {
        val order = Collator.getInstance(Locale.forLanguageTag("pt-BR"))
        return listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
            .flatMap { pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(it), 0) }
            .filter { it.activityInfo.exported && it.activityInfo.packageName != self }
            .distinctBy { it.activityInfo.packageName }
            .map {
                val info = it.activityInfo
                val label = runCatching { it.loadLabel(pm).toString() }.getOrDefault(info.packageName)
                Entry(ComponentName(info.packageName, info.name), label.ifBlank { info.packageName })
            }
            .sortedWith(compareBy(order) { it.name })
    }

    fun icon(app: Entry): Bitmap? = icons.get(app.component) ?: runCatching {
        pm.getActivityIcon(app.component).toBitmap(144, 144).also { icons.put(app.component, it) }
    }.getOrNull()
}

fun nextRecent(previous: List<String>, id: String) =
    (listOf(id) + previous.filterNot { it == id }).take(5)
