package com.pedro.tvhome

import android.view.KeyEvent as AndroidKeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---- Look of mockup A. Change these to restyle. ----
val Bg = Color(0xFF0D0E11)
val Surface = Color(0xFF1B1D24)
val Ink = Color(0xFFF2F2F2)
val Muted = Color(0xFFA0A3AD)
val Accent = Color(0xFFFF8A3D)

@Composable
fun HomeScreen(
    apps: List<TvApp>,
    favourites: List<String>,
    onLaunch: (TvApp) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onSettings: () -> Unit,
    onWifi: () -> Unit,
    onInputs: () -> Unit,
) {
    var tab by remember { mutableStateOf(0) } // 0 = Home, 1 = Apps
    var focused by remember { mutableStateOf<TvApp?>(null) }
    val favApps = favourites.mapNotNull { p -> apps.firstOrNull { it.pkg == p } }

    // Back on Home never leaves the launcher; on Apps it returns to Home.
    BackHandler { if (tab != 0) tab = 0 }

    Box(Modifier.fillMaxSize().background(Bg)) {
        // Backdrop: the focused app's banner, top-right, fading into the background.
        val heroBanner = if (tab == 0) focused?.banner else null
        if (heroBanner != null) {
            Box(Modifier.align(Alignment.TopEnd).fillMaxWidth(0.6f).fillMaxHeight(0.62f)) {
                Image(
                    bitmap = heroBanner,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.55f },
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.horizontalGradient(listOf(Bg, Color.Transparent, Color.Transparent))
                    )
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Bg))
                    )
                )
            }
        }

        Column(Modifier.fillMaxSize()) {
            TopBar(tab = tab, onTab = { tab = it }, onInputs = onInputs, onWifi = onWifi, onSettings = onSettings)
            if (tab == 0) {
                HomeTab(favApps, focused, onFocus = { focused = it }, onLaunch, onToggleFavourite)
            } else {
                AppsTab(apps, favourites, onLaunch, onToggleFavourite)
            }
        }
    }
}

@Composable
private fun TopBar(tab: Int, onTab: (Int) -> Unit, onInputs: () -> Unit, onWifi: () -> Unit, onSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 48.dp, end = 48.dp, top = 28.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TabLabel("Home", tab == 0) { onTab(0) }
        Spacer(Modifier.width(12.dp))
        TabLabel("Apps", tab == 1) { onTab(1) }
        Spacer(Modifier.width(12.dp))
        TabLabel("Inputs", false, onInputs)
        Spacer(Modifier.weight(1f))
        RoundButton(onWifi) { WifiIcon(Muted) }
        Spacer(Modifier.width(8.dp))
        RoundButton(onSettings) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Muted, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(20.dp))
        Clock()
    }
}

@Composable
private fun TabLabel(text: String, selected: Boolean, onClick: () -> Unit) {
    var hasFocus by remember { mutableStateOf(false) }
    Column(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (hasFocus) Surface else Color.Transparent)
            .onFocusChanged { hasFocus = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text, color = if (selected || hasFocus) Ink else Muted, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(28.dp).height(3.dp).background(if (selected) Accent else Color.Transparent))
    }
}

@Composable
private fun RoundButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    var hasFocus by remember { mutableStateOf(false) }
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (hasFocus) Surface else Color.Transparent)
            .onFocusChanged { hasFocus = it.isFocused }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun WifiIcon(color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val s = size.minDimension
        val stroke = Stroke(width = s * 0.09f)
        for (i in 1..3) {
            val r = s * 0.16f * i + s * 0.06f
            drawArc(
                color = color, startAngle = 225f, sweepAngle = 90f, useCenter = false,
                topLeft = Offset(s / 2 - r, s * 0.86f - r), size = Size(r * 2, r * 2), style = stroke,
            )
        }
        drawCircle(color, radius = s * 0.06f, center = Offset(s / 2, s * 0.84f))
    }
}

@Composable
private fun Clock() {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(60_000L - System.currentTimeMillis() % 60_000L)
        }
    }
    Text(
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
        color = Ink, fontSize = 26.sp, fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun HomeTab(
    favApps: List<TvApp>,
    focused: TvApp?,
    onFocus: (TvApp) -> Unit,
    onLaunch: (TvApp) -> Unit,
    onToggleFavourite: (String) -> Unit,
) {
    val first = remember { FocusRequester() }
    LaunchedEffect(favApps.isNotEmpty()) {
        if (favApps.isNotEmpty()) {
            delay(150)
            runCatching { first.requestFocus() }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 64.dp, top = 56.dp).width(560.dp)) {
            Text(
                if (focused != null) "FAVOURITE · ${focused.label.uppercase()}" else "WELCOME",
                color = Accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                focused?.label ?: "Your TV, your home screen",
                color = Ink, fontSize = 44.sp, fontWeight = FontWeight.Bold, lineHeight = 48.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "OK to open · hold OK to remove from Favourites",
                color = Muted, fontSize = 17.sp, lineHeight = 26.sp,
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            "Favourites", color = Muted, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 64.dp, bottom = 6.dp),
        )
        if (favApps.isEmpty()) {
            Text(
                "No favourites yet. Open Apps and hold OK on an app to add it here.",
                color = Muted, fontSize = 16.sp, modifier = Modifier.padding(start = 64.dp, bottom = 64.dp),
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(start = 64.dp, end = 64.dp, top = 12.dp, bottom = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                itemsIndexed(favApps, key = { _, a -> a.pkg }) { i, app ->
                    AppCard(
                        app = app, width = 200.dp, height = 112.dp, isFavourite = false,
                        modifier = if (i == 0) Modifier.focusRequester(first) else Modifier,
                        onFocused = { onFocus(app) },
                        onClick = { onLaunch(app) },
                        onLongPress = { onToggleFavourite(app.pkg) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppsTab(
    apps: List<TvApp>,
    favourites: List<String>,
    onLaunch: (TvApp) -> Unit,
    onToggleFavourite: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Text(
            "All apps · hold OK to add or remove a favourite",
            color = Muted, fontSize = 16.sp, modifier = Modifier.padding(start = 64.dp, top = 28.dp, bottom = 4.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            contentPadding = PaddingValues(start = 64.dp, end = 64.dp, top = 16.dp, bottom = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            items(apps, key = { it.pkg }) { app ->
                AppCard(
                    app = app, width = 200.dp, height = 112.dp, isFavourite = app.pkg in favourites,
                    onFocused = {},
                    onClick = { onLaunch(app) },
                    onLongPress = { onToggleFavourite(app.pkg) },
                )
            }
        }
    }
}

@Composable
private fun AppCard(
    app: TvApp,
    width: Dp,
    height: Dp,
    isFavourite: Boolean,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var hasFocus by remember { mutableStateOf(false) }
    var longFired by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (hasFocus) 1.08f else 1f, label = "cardScale")
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier
            .size(width, height)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(Surface)
            .then(if (hasFocus) Modifier.border(3.dp, Ink, shape) else Modifier)
            .onFocusChanged {
                hasFocus = it.isFocused
                if (it.isFocused) onFocused()
            }
            // Holding OK (centre / enter) = long press. Swallow the key-up so it doesn't also open the app.
            .onPreviewKeyEvent { e ->
                val k = e.nativeKeyEvent
                val isOk = k.keyCode == AndroidKeyEvent.KEYCODE_DPAD_CENTER ||
                    k.keyCode == AndroidKeyEvent.KEYCODE_ENTER ||
                    k.keyCode == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER
                when {
                    !isOk -> false
                    e.type == KeyEventType.KeyDown && k.repeatCount > 0 -> {
                        if (!longFired) { longFired = true; onLongPress() }
                        true
                    }
                    e.type == KeyEventType.KeyUp && longFired -> { longFired = false; true }
                    else -> false
                }
            }
            .clickable(onClick = onClick),
    ) {
        val banner = app.banner
        val icon = app.icon
        if (banner != null) {
            Image(banner, contentDescription = app.label, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Column(
                Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                if (icon != null) {
                    Image(icon, contentDescription = null, modifier = Modifier.size(44.dp))
                } else {
                    Spacer(Modifier.size(44.dp))
                }
                Text(app.label, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (isFavourite) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp).size(12.dp).clip(CircleShape).background(Accent)
            )
        }
    }
}
