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

data class Artwork(val bitmap: Bitmap, val wide: Boolean)

class Catalog(context: Context) {
    private val pm = context.packageManager
    private val self = context.packageName
    private val artwork = LruCache<ComponentName, Artwork>(24)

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

    // Banners horizontais da própria TV, com limite de resolução para o cache.
    fun art(app: Entry): Artwork? {
        artwork.get(app.component)?.let { return it }
        val banner = runCatching {
            pm.getActivityBanner(app.component) ?: pm.getApplicationBanner(app.id)
        }.getOrNull()
        val result = runCatching {
            banner?.takeIf { it.intrinsicWidth > it.intrinsicHeight }?.let {
                Artwork(it.toBitmap(320, 180), true)
            }
        }.getOrNull() ?: runCatching {
            Artwork(pm.getActivityIcon(app.component).toBitmap(128, 128), false)
        }.getOrNull()
        return result?.also { artwork.put(app.component, it) }
    }
}

fun nextRecent(previous: List<String>, id: String) =
    (listOf(id) + previous.filterNot { it == id }).take(5)
