/*
 * Selectors adapted from kveld9/kveld-morphe-patches at
 * fcb1768620b8f98a6dd31e801074589ce9a63356 (GPL-3.0).
 * https://github.com/kveld9/kveld-morphe-patches/tree/fcb1768620b8f98a6dd31e801074589ce9a63356
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.misc.optimizer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal const val SPLASH_SERVICE_DESCRIPTOR =
    "Lcom/bytedance/ies/ugc/aweme/commercialize/splash/core/SplashAdServiceImpl;"
internal const val SPLASH_SETTING_DESCRIPTOR =
    "Lcom/bytedance/ies/ugc/aweme/commercialize/splash/core/SplashSettingServiceImpl;"
internal const val REALTIME_SPLASH_DESCRIPTOR =
    "Lcom/bytedance/ies/ugc/aweme/commercialize/splash/realtimesplash/RealTimeSplashManagerImpl;"
internal const val FRESCO_FRAME_CACHE_DESCRIPTOR =
    "Lcom/facebook/fresco/animation/bitmap/cache/FrescoFrameCache;"

private val publicFinal = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)

internal object SplashPreloadTaskFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/ies/ugc/aweme/commercialize/splash/SplashAdManagerPreloadTask;",
    name = "run",
    accessFlags = publicFinal,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/** Downloads the next TopView takeover ad's assets at startup. */
internal object TopViewPreloadTaskFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/ies/ugc/aweme/commercialize/splash/topview/TopViewPreloadTask;",
    name = "run",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/** Starts the real-time splash manager, which asks the ad server for a splash at launch. */
internal object RealTimeSplashTaskFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/ies/ugc/aweme/commercialize/splash/topview/RealTimeSplashTask;",
    name = "run",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object SplashPreloadEntryFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/ies/ugc/aweme/commercialize/splash/SplashAdManagerPreloadTaskEntry;",
    name = "run",
    accessFlags = publicFinal,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

