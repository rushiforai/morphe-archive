package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.hexToByteArray

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

/**
 * Hermes bytecode of `androidHistoryAdsEnabled()` in the Locket 1.247.3
 * bundle:
 *
 *   GetEnvironment r0
 *   LoadFromEnvironment r0, r0, 2
 *   GetByIdShort r1, r0, 1, "default"
 *   LoadConstUndefined r0
 *   Call1 r2, r1, r0
 *   GetById r1, r2, 2, "getBoolean"
 *   LoadConstString r0, "android_history_ads_enabled"
 *   Call2 r0, r1, r2, r0
 *   Ret r0
 *
 * The bundled default is false, but the value comes from Remote Config, so
 * Locket can turn History feed ads on after install. The getter is rewritten
 * to read the native `android_history_ads_enabled` module constant, which the
 * Locket Extra switch controls.
 */
private val HISTORY_ADS_ENABLED_GETTER =
    "2900002e000002360100015c76005102010037010202c56d7300d77253000102005c00".hexToByteArray()

/**
 * Replaces `androidHistoryAdsEnabled()` with a lookup of the RNFB config
 * module constant injected by [locketDisableHistoryAdsPatch]. The key is the
 * stock Remote Config key, so the native module map and the JavaScript cache
 * do not need a new string.
 */
internal val locketDisableHistoryAdsCodePatch = resourcePatch(
    description = "Points Locket's History-ad getter at the native Extra switch value."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    // Runs in finalize so the Gold badge patch still sees the untouched
    // bundle SHA-1 in its execute block.
    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        // Return NativeModules.RNFBConfigModule.android_history_ads_enabled.
        // A missing constant makes GetById return undefined, which is falsy and
        // therefore keeps ads blocked.
        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val configModuleId = bytecode.hermesStringId("RNFBConfigModule")
        val historyAdsId = bytecode.hermesStringId("android_history_ads_enabled")
        if (historyAdsId > 0xFFFF) {
            throw PatchException(
                "The Hermes History-ads string ID $historyAdsId does not fit in GetById."
            )
        }

        val getter = HermesBytecodeBuilder().apply {
            getGlobalObject(0)
            getById(0, 0, 0, nativeModuleProxyId)
            getById(0, 0, 1, configModuleId)
            getById(0, 0, 2, historyAdsId)
            ret(0)
        }.build()
        bytecode.replaceHermesFunctionBody(
            pattern = HISTORY_ADS_ENABLED_GETTER,
            replacement = getter,
            label = "androidHistoryAdsEnabled()"
        )

        bundle.writeBytes(bytecode)
    }
}

/**
 * Adds a "Disable History ads" switch to Locket Extra. The switch defaults to
 * blocking ads; turning it off publishes true to the patched getter. The value
 * is read when the React Native bridge starts, so a change applies after an app
 * restart.
 */
@Suppress("unused")
val locketDisableHistoryAdsPatch = bytecodePatch(
    name = "Disable History ads",
    description = "Forces Locket's History feed ads off. A Locket Extra switch can allow them again.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketDisableHistoryAdsCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Initialize settings before the React Native bridge reads constants,
        // and mark the History-ad hooks as available to the Extra menu.
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markHistoryAdsPatchApplied()V")
        }

        // Publish the switch value as an RNFB config module constant. The
        // patched getter reads it when the History screen builds its ad slots.
        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addHistoryAdsConfigConstant(Ljava/util/Map;)V"
            )
        }
    }
}
