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
 * Hermes bytecode of `androidMarkMomentAsViewed()` in Locket 1.247.3.
 *
 * Locket checks this getter before calling `markMomentAsViewed` when a Locket
 * is opened. The stock getter reads the bundled/Remote Config default; the
 * patched version reads the native Extra switch instead.
 */
private val MARK_MOMENT_AS_VIEWED_GETTER =
    "2900002e000002360100015c76005102010037010202c56d7300a9cc53000102005c00".hexToByteArray()

internal val locketGhostLocketsCodePatch = resourcePatch(
    description = "Points Locket's view-receipt getter at the native Ghost mode switch."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    // Runs in finalize so the Gold badge patch sees the untouched bundle.
    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val configModuleId = bytecode.hermesStringId("RNFBConfigModule")
        val markViewedId = bytecode.hermesStringId("android_mark_moment_as_viewed")
        if (markViewedId > 0xFFFF) {
            throw PatchException(
                "The Hermes view-receipt string ID $markViewedId does not fit in GetById."
            )
        }

        // Return NativeModules.RNFBConfigModule.android_mark_moment_as_viewed.
        // The extension publishes false while Ghost mode is on, so the stock
        // markMomentAsViewed call is skipped.
        val getter = HermesBytecodeBuilder().apply {
            getGlobalObject(0)
            getById(0, 0, 0, nativeModuleProxyId)
            getById(0, 0, 1, configModuleId)
            getById(0, 0, 2, markViewedId)
            ret(0)
        }.build()
        bytecode.replaceHermesFunctionBody(
            pattern = MARK_MOMENT_AS_VIEWED_GETTER,
            replacement = getter,
            label = "androidMarkMomentAsViewed()"
        )

        bundle.writeBytes(bytecode)
    }
}

/**
 * Suppresses Locket's "viewed" receipt. The app still shows the Locket, but
 * the sender does not get a new view. The switch defaults to off and applies
 * after an app restart because the value is read when the React Native bridge
 * starts.
 */
@Suppress("unused")
val locketPrivacyGhostLocketsPatch = bytecodePatch(
    name = "Ghost mode for Lockets",
    description = "Stops Locket from reporting that you viewed a friend's Locket. " +
        "The sender will not see a new view. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketGhostLocketsCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markGhostLocketsPatchApplied()V")
        }

        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addGhostLocketsConfigConstant(Ljava/util/Map;)V"
            )
        }
    }
}
