package dev.materialtidal.settings

import java.io.File
import java.net.URLClassLoader

fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Usage: VerifyPatchSettingsKt <extensionsTidalClassesDir>" }
    val classesDir = File(args[0])
    require(classesDir.isDirectory) { "Missing compiled extension classes dir: $classesDir" }

    val loader = URLClassLoader(arrayOf(classesDir.toURI().toURL()), object {}.javaClass.classLoader)

    testConfigDefaultsAndRuntimeOverrides(loader)
    testTrackSwipeAndLinnOverrides(loader)
    testResetAndClearAndModifiedCount(loader)

    println("ALL PATCH SETTINGS UNIT TESTS PASSED.")
}

private fun testConfigDefaultsAndRuntimeOverrides(loader: ClassLoader) {
    val prefsCls = loader.loadClass("dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs")
    val cfgCls = loader.loadClass("dev.materialtidal.extension.tidal.theme.MaterialYouConfig")

    val resetAll = prefsCls.getMethod("resetAll")
    resetAll.invoke(null)

    val setBool = prefsCls.getMethod("setBoolean", Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
    val setInt = prefsCls.getMethod("setInt", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
    val clearOpt = prefsCls.getMethod("clearOption", Int::class.javaPrimitiveType)

    // Defaults on unpatched MaterialYouConfig
    check(!(cfgCls.getMethod("isPatchSettingsInstalled").invoke(null) as Boolean))
    check(!(cfgCls.getMethod("isAmoledPureBlack").invoke(null) as Boolean))
    check((cfgCls.getMethod("getMonetPaletteStyle").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getThemeMode").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getPlayerColorStyle").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getHomeCoverCornerRadiusInt").invoke(null) as Int) == 20)
    check((cfgCls.getMethod("getHomeShortcutCornerRadiusInt").invoke(null) as Int) == 20)
    check((cfgCls.getMethod("getHomeStylePreset").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getHomeHeaderStyle").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getHomeAmbientGlow").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getHomeArtistShape").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getEffectiveHomeHeaderStyle").invoke(null) as Int) == 1)
    check((cfgCls.getMethod("getEffectiveHomeAmbientGlow").invoke(null) as Int) == 1)
    check((cfgCls.getMethod("getEffectiveHomeArtistShape").invoke(null) as Int) == 1)
    check(cfgCls.getMethod("isExpressiveCoverShapesEnabled").invoke(null) as Boolean)
    check(cfgCls.getMethod("isExpressiveCoverSpinEnabled").invoke(null) as Boolean)
    check(!(cfgCls.getMethod("isPlayerWaveformSeekbarEnabled").invoke(null) as Boolean))
    check(!(cfgCls.getMethod("isSyllableLyricsEnabled").invoke(null) as Boolean))
    check(!(cfgCls.getMethod("isAppleLikeNowPlayingPatchInstalled").invoke(null) as Boolean))
    check(!(cfgCls.getMethod("isAppleLikeNowPlayingEnabled").invoke(null) as Boolean))
    check((cfgCls.getMethod("getAppleBlurStrength").invoke(null) as Int) == 1)
    check(cfgCls.getMethod("isAppleBackdropDimEnabled").invoke(null) as Boolean)

    val optAppleBlur = prefsCls.getField("OPT_APPLE_NOW_PLAYING_BLUR_STRENGTH").getInt(null)
    val optAppleDim = prefsCls.getField("OPT_APPLE_NOW_PLAYING_CONTRAST_SCRIM").getInt(null)
    setInt.invoke(null, optAppleBlur, 2)
    setBool.invoke(null, optAppleDim, false)
    check((cfgCls.getMethod("getAppleBlurStrength").invoke(null) as Int) == 2)
    check(!(cfgCls.getMethod("isAppleBackdropDimEnabled").invoke(null) as Boolean))
    clearOpt.invoke(null, optAppleBlur)
    clearOpt.invoke(null, optAppleDim)
    check((cfgCls.getMethod("getAppleBlurStrength").invoke(null) as Int) == 1)
    check(cfgCls.getMethod("isAppleBackdropDimEnabled").invoke(null) as Boolean)

    val optCoverShapes = prefsCls.getField("OPT_EXPRESSIVE_COVER_SHAPES").getInt(null)
    val optCoverSpin = prefsCls.getField("OPT_EXPRESSIVE_COVER_SPIN").getInt(null)
    setBool.invoke(null, optCoverShapes, false)
    check(!(cfgCls.getMethod("isExpressiveCoverShapesEnabled").invoke(null) as Boolean))
    check(!(cfgCls.getMethod("isExpressiveCoverSpinEnabled").invoke(null) as Boolean)) { "Spin must disable when cover shapes disabled" }
    setBool.invoke(null, optCoverShapes, true)
    setBool.invoke(null, optCoverSpin, false)
    check(cfgCls.getMethod("isExpressiveCoverShapesEnabled").invoke(null) as Boolean)
    check(!(cfgCls.getMethod("isExpressiveCoverSpinEnabled").invoke(null) as Boolean))
    clearOpt.invoke(null, optCoverShapes)
    clearOpt.invoke(null, optCoverSpin)
    check(cfgCls.getMethod("isExpressiveCoverShapesEnabled").invoke(null) as Boolean)
    check(cfgCls.getMethod("isExpressiveCoverSpinEnabled").invoke(null) as Boolean)

    // Override AMOLED & Theme Mode & Monet Style & Home presets
    val optAmoled = prefsCls.getField("OPT_AMOLED_PURE_BLACK").getInt(null)
    val optThemeMode = prefsCls.getField("OPT_THEME_MODE").getInt(null)
    val optMonet = prefsCls.getField("OPT_MONET_PALETTE_STYLE").getInt(null)
    val optHomeRadius = prefsCls.getField("OPT_HOME_COVER_RADIUS_DP").getInt(null)
    val optHomePreset = prefsCls.getField("OPT_HOME_STYLE_PRESET").getInt(null)
    val optHomeHeader = prefsCls.getField("OPT_HOME_HEADER_STYLE").getInt(null)
    val optHomeGlow = prefsCls.getField("OPT_HOME_AMBIENT_GLOW").getInt(null)
    val optHomeArtist = prefsCls.getField("OPT_HOME_ARTIST_SHAPE").getInt(null)

    setBool.invoke(null, optAmoled, true)
    setInt.invoke(null, optThemeMode, 2)
    setInt.invoke(null, optMonet, 1)
    setInt.invoke(null, optHomeRadius, 14)
    setInt.invoke(null, optHomePreset, 1)

    check(cfgCls.getMethod("isAmoledPureBlack").invoke(null) as Boolean) { "AMOLED override not reflected" }
    check((cfgCls.getMethod("getThemeMode").invoke(null) as Int) == 2) { "Theme mode override not reflected" }
    check((cfgCls.getMethod("getMonetPaletteStyle").invoke(null) as Int) == 1) { "Monet style override not reflected" }
    check((cfgCls.getMethod("getHomeCoverCornerRadiusInt").invoke(null) as Int) == 14) { "Home cover radius override not reflected" }
    check((cfgCls.getMethod("getHomeShortcutCornerRadiusInt").invoke(null) as Int) == 14) { "Home shortcut radius override not reflected" }
    check((cfgCls.getMethod("getHomeStylePreset").invoke(null) as Int) == 1) { "Home preset override not reflected" }
    check((cfgCls.getMethod("getEffectiveHomeHeaderStyle").invoke(null) as Int) == 2) { "Clean preset should resolve AUTO header to ORIGINAL" }
    check((cfgCls.getMethod("getEffectiveHomeAmbientGlow").invoke(null) as Int) == 3) { "AMOLED pure black must force glow OFF" }
    check((cfgCls.getMethod("getEffectiveHomeArtistShape").invoke(null) as Int) == 3) { "Clean preset should resolve AUTO artist shape to CIRCLE_RING" }

    // Clear AMOLED -> Clean preset AUTO glow should resolve to SUBTLE (2); explicit overrides take precedence
    clearOpt.invoke(null, optAmoled)
    check((cfgCls.getMethod("getEffectiveHomeAmbientGlow").invoke(null) as Int) == 2) { "Clean preset should resolve AUTO glow to SUBTLE" }
    setInt.invoke(null, optHomeHeader, 3)
    setInt.invoke(null, optHomeGlow, 1)
    setInt.invoke(null, optHomeArtist, 2)
    check((cfgCls.getMethod("getEffectiveHomeHeaderStyle").invoke(null) as Int) == 3)
    check((cfgCls.getMethod("getEffectiveHomeAmbientGlow").invoke(null) as Int) == 1)
    check((cfgCls.getMethod("getEffectiveHomeArtistShape").invoke(null) as Int) == 2)

    // Clear individual option
    clearOpt.invoke(null, optHomePreset)
    check((cfgCls.getMethod("getHomeStylePreset").invoke(null) as Int) == 0) { "Cleared home preset should fall back to default" }
    check((cfgCls.getMethod("getThemeMode").invoke(null) as Int) == 2) { "Other options should remain set after clearOption" }

    resetAll.invoke(null)
}

private fun testTrackSwipeAndLinnOverrides(loader: ClassLoader) {
    val prefsCls = loader.loadClass("dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs")
    val swipeCls = loader.loadClass("dev.materialtidal.extension.tidal.gestures.TrackSwipeConfig")
    val linnCls = loader.loadClass("dev.materialtidal.extension.tidal.linn.LinnConfig")

    val resetAll = prefsCls.getMethod("resetAll")
    resetAll.invoke(null)

    val setBool = prefsCls.getMethod("setBoolean", Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
    val setInt = prefsCls.getMethod("setInt", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
    val setString = prefsCls.getMethod("setString", Int::class.javaPrimitiveType, String::class.java)

    val optRight = prefsCls.getField("OPT_SWIPE_RIGHT_ACTION").getInt(null)
    val optLeft = prefsCls.getField("OPT_SWIPE_LEFT_ACTION").getInt(null)
    val optHaptic = prefsCls.getField("OPT_SWIPE_HAPTIC").getInt(null)
    val optThresh = prefsCls.getField("OPT_SWIPE_THRESHOLD_DP").getInt(null)

    setInt.invoke(null, optRight, 2)
    setInt.invoke(null, optLeft, 4)
    setBool.invoke(null, optHaptic, false)
    setInt.invoke(null, optThresh, 112)

    check((swipeCls.getMethod("getSwipeRightAction").invoke(null) as Int) == 2)
    check((swipeCls.getMethod("getSwipeLeftAction").invoke(null) as Int) == 4)
    check(!(swipeCls.getMethod("isHapticEnabled").invoke(null) as Boolean))
    check((swipeCls.getMethod("getSwipeThresholdDp").invoke(null) as Int) == 112)

    val optLinnQ = prefsCls.getField("OPT_LINN_AUDIO_QUALITY").getInt(null)
    val optLinnMode = prefsCls.getField("OPT_LINN_STREAM_MODE").getInt(null)
    val optLinnWake = prefsCls.getField("OPT_LINN_AUTO_WAKE").getInt(null)
    val optLinnIp = prefsCls.getField("OPT_LINN_MANUAL_IP").getInt(null)

    setInt.invoke(null, optLinnQ, 1)
    setInt.invoke(null, optLinnMode, 1)
    setBool.invoke(null, optLinnWake, false)
    setString.invoke(null, optLinnIp, "192.168.1.42:55178")

    check((linnCls.getMethod("getAudioQualityMode").invoke(null) as Int) == 1)
    check((linnCls.getMethod("getStreamDeliveryMode").invoke(null) as Int) == 1)
    check(!(linnCls.getMethod("isAutoWakeAndSwitchEnabled").invoke(null) as Boolean))
    check((linnCls.getMethod("getManualDeviceIp").invoke(null) as String) == "192.168.1.42:55178")

    resetAll.invoke(null)
    check((swipeCls.getMethod("getSwipeThresholdDp").invoke(null) as Int) == 72)
    check((linnCls.getMethod("getManualDeviceIp").invoke(null) as String) == "")
}

private fun testResetAndClearAndModifiedCount(loader: ClassLoader) {
    val prefsCls = loader.loadClass("dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs")
    val resetAll = prefsCls.getMethod("resetAll")
    val getModified = prefsCls.getMethod("getModifiedCount")
    val setInt = prefsCls.getMethod("setInt", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)

    resetAll.invoke(null)
    check((getModified.invoke(null) as Int) == 0) { "Unpatched fresh prefs should have 0 modified count" }

    // Safe out-of-bounds option IDs must not throw
    val getBool = prefsCls.getMethod("getBoolean", Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
    val getInt = prefsCls.getMethod("getInt", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
    val getStr = prefsCls.getMethod("getString", Int::class.javaPrimitiveType, String::class.java)
    check(getBool.invoke(null, -1, true) as Boolean)
    check((getInt.invoke(null, 999, 42) as Int) == 42)
    check((getStr.invoke(null, 999, "fallback") as String) == "fallback")

    // Setting an option on unpatched config doesn't crash getModifiedCount
    setInt.invoke(null, 0, 1)
    check((getModified.invoke(null) as Int) == 0)
    resetAll.invoke(null)

    // Test batch clearOptions & countOverriddenIn (including out-of-bounds safety)
    val optAmoled = prefsCls.getField("OPT_AMOLED_PURE_BLACK").getInt(null)
    val optBlur = prefsCls.getField("OPT_EXPRESSIVE_GLASS_BLUR").getInt(null)
    val optThresh = prefsCls.getField("OPT_SWIPE_THRESHOLD_DP").getInt(null)
    val setBool = prefsCls.getMethod("setBoolean", Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
    val countIn = prefsCls.getMethod("countOverriddenIn", IntArray::class.java)
    val clearOpts = prefsCls.getMethod("clearOptions", IntArray::class.java)

    setBool.invoke(null, optAmoled, true)
    setBool.invoke(null, optBlur, false)
    setInt.invoke(null, optThresh, 96)

    check((countIn.invoke(null, intArrayOf(optAmoled, optBlur, -1, 999)) as Int) == 2) {
        "countOverriddenIn should count valid overridden IDs only"
    }
    check((countIn.invoke(null, intArrayOf(optThresh)) as Int) == 1)

    clearOpts.invoke(null, intArrayOf(optAmoled, optBlur, -5))
    check((countIn.invoke(null, intArrayOf(optAmoled, optBlur)) as Int) == 0) {
        "clearOptions should clear all specified theme options"
    }
    check((countIn.invoke(null, intArrayOf(optThresh)) as Int) == 1) {
        "clearOptions must preserve overrides outside the cleared category"
    }

    // DynamicCacheConfig live overrides & reset
    val cacheCfgCls = loader.loadClass("dev.materialtidal.extension.tidal.cache.DynamicCacheConfig")
    val optCacheEnabled = prefsCls.getField("OPT_CACHE_ENABLED").getInt(null)
    val optCacheProfile = prefsCls.getField("OPT_CACHE_PROFILE").getInt(null)
    val optCacheTabs = prefsCls.getField("OPT_CACHE_TAB_PRESERVATION").getInt(null)
    check(cacheCfgCls.getMethod("isDynamicCacheEnabled").invoke(null) as Boolean)
    check((cacheCfgCls.getMethod("getCacheProfile").invoke(null) as Int) == 1)
    setInt.invoke(null, optCacheProfile, 2)
    setBool.invoke(null, optCacheTabs, false)
    check((cacheCfgCls.getMethod("getCacheProfile").invoke(null) as Int) == 2)
    check(!(cacheCfgCls.getMethod("isTabPreservationEnabled").invoke(null) as Boolean))
    setBool.invoke(null, optCacheEnabled, false)
    check(!(cacheCfgCls.getMethod("isPagesAndPlaylistsCacheEnabled").invoke(null) as Boolean))

    resetAll.invoke(null)
    check(cacheCfgCls.getMethod("isDynamicCacheEnabled").invoke(null) as Boolean)
    check((cacheCfgCls.getMethod("getCacheProfile").invoke(null) as Int) == 1)

    // Custom & system font defaults, live overrides, and reset
    val cfgCls = loader.loadClass("dev.materialtidal.extension.tidal.theme.MaterialYouConfig")
    val optFontFamily = prefsCls.getField("OPT_FONT_FAMILY").getInt(null)
    val optFontPath = prefsCls.getField("OPT_CUSTOM_FONT_PATH").getInt(null)
    val optFontMono = prefsCls.getField("OPT_FONT_PRESERVE_MONOSPACE").getInt(null)
    val setString = prefsCls.getMethod("setString", Int::class.javaPrimitiveType, String::class.java)
    check(!(cfgCls.getMethod("isCustomFontPatchInstalled").invoke(null) as Boolean))
    check((cfgCls.getMethod("getFontFamily").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getCustomFontPath").invoke(null) as String) == "")
    check(cfgCls.getMethod("isFontPreserveMonospace").invoke(null) as Boolean)
    setInt.invoke(null, optFontFamily, 6)
    check((cfgCls.getMethod("getFontFamily").invoke(null) as Int) == 6)
    setInt.invoke(null, optFontFamily, 5)
    setString.invoke(null, optFontPath, "/sdcard/Download/Test.ttf")
    setBool.invoke(null, optFontMono, false)
    check((cfgCls.getMethod("getFontFamily").invoke(null) as Int) == 5)
    check((cfgCls.getMethod("getCustomFontPath").invoke(null) as String) == "/sdcard/Download/Test.ttf")
    check(!(cfgCls.getMethod("isFontPreserveMonospace").invoke(null) as Boolean))
    resetAll.invoke(null)
    check((cfgCls.getMethod("getFontFamily").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getCustomFontPath").invoke(null) as String) == "")
    check(cfgCls.getMethod("isFontPreserveMonospace").invoke(null) as Boolean)
}
