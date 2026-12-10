package com.pedro.tvhome

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class TvApp(
    val pkg: String,
    val label: String,
    val component: ComponentName,
    val banner: ImageBitmap?,
    val icon: ImageBitmap?,
)

/** Every app with a TV (leanback) or regular launcher entry, one per package, sorted by name. */
fun loadApps(ctx: Context): List<TvApp> {
    val pm = ctx.packageManager
    val leanback = pm.queryIntentActivities(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0
    )
    val normal = pm.queryIntentActivities(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
    )
    val seen = HashSet<String>()
    val out = ArrayList<TvApp>()
    for (ri in leanback + normal) {
        val ai = ri.activityInfo ?: continue
        if (ai.packageName == ctx.packageName || !seen.add(ai.packageName)) continue
        val banner = runCatching { ai.loadBanner(pm) ?: ai.applicationInfo.loadBanner(pm) }.getOrNull()
        val icon = runCatching { ai.loadIcon(pm) }.getOrNull()
        out += TvApp(
            pkg = ai.packageName,
            label = ri.loadLabel(pm).toString(),
            component = ComponentName(ai.packageName, ai.name),
            banner = banner?.toImage(320, 180),
            icon = icon?.toImage(128, 128),
        )
    }
    return out.sortedBy { it.label.lowercase() }
}

private fun Drawable.toImage(w: Int, h: Int): ImageBitmap? =
    runCatching { toBitmap(w, h).asImageBitmap() }.getOrNull()

/** Favourites are stored as an ordered, comma-separated list of package names. */
object Favourites {
    private const val PREFS = "tvhome"
    private const val KEY = "favourites"

    // Used the first time, in this order, if those apps are installed.
    private val DEFAULTS = listOf(
        "com.google.android.youtube.tv",
        "com.netflix.ninja",
        "com.amazon.amazonvideo.livingroom",
        "com.disney.disneyplus",
        "com.spotify.tv.android",
        "com.google.android.tv",
        "com.android.tv",
    )

    fun load(ctx: Context, installed: Set<String>): List<String> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        val list = raw?.split(',')?.filter { it.isNotBlank() } ?: DEFAULTS
        return list.filter { it in installed }
    }

    fun save(ctx: Context, list: List<String>) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, list.joinToString(",")).apply()
    }
}
