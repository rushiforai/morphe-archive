# Rainbow Condo Patches

Morphe patches for **Rainbow Condo** (package: `com.rainbowcondogames.app`).

## 🎮 About the Game

Rainbow Condo is a Unity-based game by Rainbow Condo Games. The game includes a web-based ad system implemented in Java (`GameAds.java`) that loads ads from `rainbowcondogames.com` in a WebView overlay.

## 🩹 Available Patches

| Patch | Default | What it does |
|-------|---------|--------------|
| **Disable Ads Completely** | ✅ Enabled | Patches `GameAds.getsAds()` to always return `false`. The ad system initializes but the server check returns "no ads", so no ads are ever shown. |
| **Prevent Ad Loading** | ❌ Disabled | Patches `GameAds.mightShow()` to always return `false`. The ad system never initializes at all - no network requests, no WebView creation. |

## 📱 Compatibility

- **App**: Rainbow Condo
- **Package**: `com.rainbowcondogames.app`
- **Tested version**: 0.1.0 (versionCode 29)
- **Architecture**: arm64-v8a, armeabi-v7a
- **File type**: APK

> ⚠️ **Experimental**: Future versions are marked as experimental. The patches may work on newer versions but are not guaranteed.

## 🔧 How it Works

The game's ad system (`GameAds.java`) works like this:

1. `GameActivity.onCreate()` calls `GameAds.start()`
2. `GameAds.mightShow()` checks if ads should be attempted (not spectating, has session, not low memory)
3. If yes, `GameAds.getsAds()` makes an HTTP request to `/api/auth/me` with a Bearer token
4. The server responds with user account info including a `badge` field
5. If badge ∈ {"vip", "vipplus", "owner", "admin", "mod"} → no ads (AD_FREE)
6. Otherwise → loads WebView from `https://rainbowcondogames.com/app-game-ads`

**Patch 1 (Disable Ads Completely)** hooks `getsAds()` to return `false` immediately - step 5 always passes.

**Patch 2 (Prevent Ad Loading)** hooks `mightShow()` to return `false` immediately - step 2 never passes.

## 📥 Installation

### Via Morphe Manager (Recommended)

1. Open Morphe Manager
2. Go to **Patch Sources** → **Add Source**
3. Enter: `https://github.com/SharkyA7/Rainbow-Condo-Patches.git`
4. Enable the patches you want
5. Patch your Rainbow Condo APK

### Manual

1. Download `patches-1.0.0.mpp` from the [latest release](https://github.com/SharkyA7/Rainbow-Condo-Patches/releases)
2. Open in [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager
3. Select patches and apply to your Rainbow Condo APK

## ⚙️ Which Patch Should I Use?

| Use Case | Recommended Patch |
|----------|-------------------|
| Most users | **Disable Ads Completely** (default) |
| Want to minimize app modifications | **Prevent Ad Loading** |
| One doesn't work | Try the other |

Both achieve the same result (no ads) but at different points in the ad loading flow.

## 🛠️ Development

Built with [morphe-patcher](https://github.com/MorpheApp/morphe-patcher) and [morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template).

### Building locally

```bash
./gradlew buildAndroid
# Output: patches/build/libs/patches-*.mpp
```

### Patch structure

```
patches/src/main/kotlin/com/rainbowcondogames/app/patches/
├── Fingerprints.kt          # Method signatures to locate target code
├── DisableAdsPatch.kt       # Patch 1: getsAds() → false
├── PreventAdLoadingPatch.kt # Patch 2: mightShow() → false
└── shared/
    └── Constants.kt         # App compatibility configuration
```

## 📜 License

GPL-3.0 - See [LICENSE](LICENSE)

## 🙏 Credits

- [Morphe App](https://github.com/MorpheApp) - Patching framework
- Rainbow Condo Games - The game being patched