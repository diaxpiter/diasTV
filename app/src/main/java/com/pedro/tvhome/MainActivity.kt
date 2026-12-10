package com.pedro.tvhome

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {

    private var apps by mutableStateOf<List<TvApp>>(emptyList())
    private var favourites by mutableStateOf<List<String>>(emptyList())
    private var loaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HomeScreen(
                apps = apps,
                favourites = favourites,
                onLaunch = ::launch,
                onToggleFavourite = ::toggleFavourite,
                onSettings = { open(Intent(Settings.ACTION_SETTINGS)) },
                onWifi = { open(Intent(Settings.ACTION_WIFI_SETTINGS)) },
                onInputs = ::openInputs,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-read the app list every time Home comes back, so new installs show up.
        Thread {
            val list = loadApps(this)
            runOnUiThread {
                apps = list
                if (!loaded) {
                    favourites = Favourites.load(this, list.map { it.pkg }.toSet())
                    loaded = true
                } else {
                    val installed = list.map { it.pkg }.toSet()
                    favourites = favourites.filter { it in installed }
                }
            }
        }.start()
    }

    private fun toggleFavourite(pkg: String) {
        favourites = if (pkg in favourites) favourites - pkg else favourites + pkg
        Favourites.save(this, favourites)
        val name = apps.firstOrNull { it.pkg == pkg }?.label ?: pkg
        val msg = if (pkg in favourites) "Added $name to Favourites" else "Removed $name from Favourites"
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun launch(app: TvApp) {
        val intent = packageManager.getLeanbackLaunchIntentForPackage(app.pkg)
            ?: packageManager.getLaunchIntentForPackage(app.pkg)
            ?: Intent(Intent.ACTION_MAIN).setComponent(app.component)
        open(intent)
    }

    private fun openInputs() {
        val tvApp = listOf("com.google.android.tv", "com.android.tv")
            .firstNotNullOfOrNull {
                packageManager.getLeanbackLaunchIntentForPackage(it)
                    ?: packageManager.getLaunchIntentForPackage(it)
            }
        open(tvApp ?: Intent(Settings.ACTION_SETTINGS))
    }

    private fun open(intent: Intent) {
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            Toast.makeText(this, "Can't open that here", Toast.LENGTH_SHORT).show()
        }
    }
}
