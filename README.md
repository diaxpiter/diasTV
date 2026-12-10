# TV Home

My own Android TV home screen (launcher), based on mockup A ("Cinema"):
top bar with Home / Apps / Inputs, Wi-Fi, Settings and a clock; the focused
app's banner as a backdrop; a Favourites row at the bottom; no ads, no
recommendations. No root needed: it's a normal app that registers as the home
screen, installed over Wi-Fi with adb.

## Use it on the TV

- **OK** opens an app. **Hold OK** adds or removes it from Favourites.
- **Apps** tab shows everything installed, including sideloaded apps (an orange dot marks favourites).
- **Inputs** opens the TV's Live TV / inputs app.
- **Back** on Home does nothing, so you can't fall back to the stock launcher.

## Build (no install on the PC)

1. Create a new **private** repo on GitHub and upload this folder (drag-and-drop in the browser works).
2. Open the repo's **Actions** tab. The *Build APK* workflow runs on every push (or press *Run workflow*).
3. When it's green, open the run and download **tv-home-apk**. Unzip it: you get `app-debug.apk`.
4. Put `app-debug.apk` next to `deploy.bat`.

Or build locally with `build.bat` (needs JDK 17 and the Android SDK).

## Deploy

```
deploy.bat 192.168.1.130
```

This installs the APK, sets it as the home app and switches off the stock
launcher (Google TV ignores the home-app setting otherwise). Every package it
switches off is logged in `%USERPROFILE%\tv-tune-backup\disabled.txt`.

Undo:

```
restore-launcher.bat 192.168.1.130
restore-launcher.bat 192.168.1.130 uninstall
```

## Change the look

Colours are at the top of `app/src/main/java/com/pedro/tvhome/HomeScreen.kt`
(`Bg`, `Surface`, `Ink`, `Muted`, `Accent`). Default favourites are in
`Apps.kt` (`Favourites.DEFAULTS`). Push the change and GitHub builds a new APK;
`deploy.bat` updates the app in place.

## Files

| File | What it is |
|---|---|
| `app/src/main/java/com/pedro/tvhome/MainActivity.kt` | Loads apps, launches them, saves favourites |
| `app/src/main/java/com/pedro/tvhome/HomeScreen.kt` | The UI (Compose) |
| `app/src/main/java/com/pedro/tvhome/Apps.kt` | App list + favourites storage |
| `app/src/main/AndroidManifest.xml` | Registers the app as a HOME screen |
| `.github/workflows/build.yml` | Cloud build |
| `deploy.bat` / `restore-launcher.bat` | Install / undo over Wi-Fi |
