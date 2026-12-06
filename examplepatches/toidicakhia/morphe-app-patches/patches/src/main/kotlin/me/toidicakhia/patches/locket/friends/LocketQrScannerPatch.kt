package me.toidicakhia.patches.locket.friends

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

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

/** `androidQrCodeConfig()` in the untouched 1.247.3 bundle. */
private const val QR_CONFIG_OFFSET = 0x0058fae1
private const val QR_CONFIG_SIZE = 152

/**
 * Replaces `androidQrCodeConfig()` with an object whose two flags follow the
 * Extra switch. Locket already has a complete QR scanner in its camera screen
 * and a QR share sheet in the profile; both are gated by this object.
 */
internal val locketQrScannerCodePatch = resourcePatch(
    description = "Points Locket's QR config at the native Extra switch."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    // Runs in finalize so the Gold badge patch sees the untouched bundle.
    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val configModuleId = bytecode.hermesStringId("RNFBConfigModule")
        // The stock Remote Config key already owns a string id. The extension
        // publishes the Extra switch under the same key as a boolean, and this
        // patched getter is the only consumer of the native module map value.
        val qrScannerId = bytecode.hermesStringId("android_qr_code_config")
        val profileEnabledId = bytecode.hermesStringId("profileEnabled")
        val scanningEnabledId = bytecode.hermesStringId("scanningEnabled")
        for ((name, id) in listOf(
            "android_qr_code_config" to qrScannerId,
            "profileEnabled" to profileEnabledId,
            "scanningEnabled" to scanningEnabledId
        )) {
            if (id > 0xFFFF) {
                throw PatchException("The Hermes QR string ID for $name ($id) is too large.")
            }
        }

        val replacement = HermesBytecodeBuilder().apply {
            newObject(0)
            getGlobalObject(1)
            getById(1, 1, 0, nativeModuleProxyId)
            getById(1, 1, 1, configModuleId)
            getById(1, 1, 2, qrScannerId)
            putNewOwnById(0, 1, profileEnabledId)
            putNewOwnById(0, 1, scanningEnabledId)
            ret(0)
        }.build()

        val patched = bytecode.replaceHermesFunctionBodyWithAppendedCopyAt(
            functionOffset = QR_CONFIG_OFFSET,
            functionSize = QR_CONFIG_SIZE,
            replacement = replacement,
            highestReadCacheIndex = 2,
            label = "androidQrCodeConfig()"
        )
        bundle.writeBytes(patched)
    }
}

/**
 * Enables Locket's built-in QR scanner. The scanner lives in the Home camera:
 * point it at a Locket invite QR and Locket opens its normal invite sheet. The
 * profile QR share sheet is enabled by the same object. Applies after restart.
 */
@Suppress("unused")
val locketQrScannerPatch = bytecodePatch(
    name = "QR code scanner",
    description = "Enables Locket's built-in QR scanner and profile QR share sheet. " +
        "Scan a Locket invite QR from the camera to add that friend. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketQrScannerCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markQrScannerPatchApplied()V")
        }

        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addQrScannerConfigConstant(Ljava/util/Map;)V"
            )
        }
    }
}
