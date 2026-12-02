/*
 * Adapted from kveld9/kveld-morphe-patches at
 * fcb1768620b8f98a6dd31e801074589ce9a63356 (GPL-3.0).
 * https://github.com/kveld9/kveld-morphe-patches/tree/fcb1768620b8f98a6dd31e801074589ce9a63356
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.misc.optimizer

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.czyeru.patches.tiktok.misc.settings.settingsPatch
import app.czyeru.patches.tiktok.shared.returnBooleanWhenOn
import app.czyeru.patches.tiktok.shared.returnVoidWhenOn
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.czyeru.util.addInstruction
import app.czyeru.util.addInstructions
import app.czyeru.util.getReference
import app.czyeru.util.implementationOrPatchException
import app.czyeru.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Where the four Performance patches ask whether their switch is on. */
internal const val PERFORMANCE_SWITCHES = "Lapp/czyeru/extension/tiktok/misc/PerformanceSwitches;"
private const val SETTINGS_STATUS = "Lapp/czyeru/extension/tiktok/settings/SettingsStatus;"

internal const val SPLASH_AD_SWITCH = "$PERFORMANCE_SWITCHES->skipSplashAd()Z"
internal const val BACKGROUND_TRAFFIC_SWITCH = "$PERFORMANCE_SWITCHES->limitBackgroundTraffic()Z"
internal const val UPDATE_CHECKS_SWITCH = "$PERFORMANCE_SWITCHES->skipUpdateChecks()Z"

private const val SPLASH = "Skip the splash ad"

@Suppress("unused")
val instantLaunchSplashBlockerPatch = bytecodePatch(
    name = "Skip the splash ad",
    description = "Lets you stop the full-screen ad TikTok can show while it starts up. Starts " +
        "off. Turn it on in Erudite settings > Hushfeed features.",
) {
    category("Performance")
    dependsOn(sharedExtensionPatch, settingsPatch)
    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        installSplashAdSwitch()
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, $SETTINGS_STATUS->enableSkipSplashAd()V",
        )
    }
}

/**
 * Skip the splash ad's hooks, without its settings row, so a test can put them on a build that
 * carries no extension. The four preload tasks return at once and every reviewed splash gate
 * answers no, all of them only while the switch is on.
 */
internal fun BytecodePatchContext.installSplashAdSwitch() {
    // DeferredSplashAdManagerPreloadTask (47.1.x) only calls SplashAdManagerPreloadTask.run.
    val voidMethods = listOf(
        SplashPreloadTaskFingerprint.method,
        SplashPreloadEntryFingerprint.method,
        TopViewPreloadTaskFingerprint.method,
        RealTimeSplashTaskFingerprint.method,
    )
    fun reviewedBooleanMethods(classDescriptor: String, reviewedCounts: Set<List<Int>>, boundary: String) =
        mutableClassDefBy(classDescriptor).methods.filter { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.FINAL.isSet(method.accessFlags)
        }.also { methods ->
            val counts = methods.map {
                it.implementationOrPatchException("Instant Launch & Splash Blocker").instructions.count()
            }.sorted()
            if (reviewedCounts.none { it.sorted() == counts }) {
                throw PatchException(
                    "Instant Launch & Splash Blocker: $boundary has unreviewed Boolean method shapes: $counts.",
                )
            }
        }

    // SplashSettingServiceImpl's two gates on 47.9.3: LIZIZ() (9) reads the AB key
    // cold_start_upload_topview_cid_enabled, and LIZ() (11) reads the setting
    // enable_force_skip_topview, answering true if that read throws. Some builds' catch handler
    // calls TryCatchGuardChecker.doCheck before the logger (12): 47.7.3 and 47.9.3 drop that call,
    // 47.9.1 and 47.9.2 have it.
    val fixedBooleanMethods = reviewedBooleanMethods(
        SPLASH_SETTING_DESCRIPTOR,
        setOf(listOf(9, 11), listOf(9, 12)),
        "SplashSettingServiceImpl",
    ) + reviewedBooleanMethods(
        REALTIME_SPLASH_DESCRIPTOR,
        setOf(listOf(3)),
        "RealTimeSplashManagerImpl",
    )
    val splashService = mutableClassDefBy(SPLASH_SERVICE_DESCRIPTOR)
    val serviceGates = splashService.methods.filter { method ->
        method.returnType == "Z" && method.parameterTypes.isEmpty() &&
            AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.FINAL.isSet(method.accessFlags)
    }
    val serviceGateInstructionCounts = serviceGates.map {
        it.implementationOrPatchException("Instant Launch & Splash Blocker").instructions.count()
    }
    if (!isReviewedSplashGateShape(serviceGateInstructionCounts)) {
        throw PatchException(
            "Instant Launch & Splash Blocker: SplashAdServiceImpl has unreviewed Boolean method shapes: " +
                serviceGateInstructionCounts.sorted().joinToString(),
        )
    }

    voidMethods.forEach { it.returnVoidWhenOn(SPLASH, SPLASH_AD_SWITCH) }
    (fixedBooleanMethods + serviceGates).forEach { it.returnBooleanWhenOn(SPLASH, SPLASH_AD_SWITCH, false) }
}
