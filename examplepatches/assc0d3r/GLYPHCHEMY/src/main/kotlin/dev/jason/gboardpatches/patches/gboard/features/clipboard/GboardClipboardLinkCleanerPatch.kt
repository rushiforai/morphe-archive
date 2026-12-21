package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.GboardManualIncognitoTargets
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release

private const val LINK_CLEANER_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.clipboard_link_cleaner"

internal val gboardClipboardLinkCleanerFeatureMarkerPatch = resourcePatch(
    description = "Mark clipboard link cleaning as available in the Gboard settings app.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    finalize {
        applyFeatureMarker(LINK_CLEANER_FEATURE_MARKER)
    }
}

internal val gboardClipboardLinkCleanerBytecodePatch = bytecodePatch(
    description = "Clean tracking parameters before Gboard processes copied links.",
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val listener = findMutableMethodOrThrow(
            GboardManualIncognitoTargets.clipboardListener,
        )
        val runtimeCall = RuntimeAbiCatalog.abi(
            RuntimeCallId.CLIPBOARD_LINK_CLEANER_ON_PRIMARY_CLIP_CHANGED,
        ).reference
        val existingCalls = listener.implementation?.instructions.orEmpty().count { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.toString() == runtimeCall
        }
        check(existingCalls <= 1) { "Duplicate copied-link cleaner hook" }
        if (existingCalls == 0) {
            listener.addInstructions(0, "invoke-static {}, $runtimeCall")
        }
    }
}
