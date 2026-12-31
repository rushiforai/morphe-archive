package io.github.kvmy666.gboardplus.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import io.github.kvmy666.gboardplus.patches.shared.Constants
import io.github.kvmy666.gboardplus.patches.shared.GboardTarget
import io.github.kvmy666.gboardplus.patches.shared.imeOnFinishInputViewFingerprint
import io.github.kvmy666.gboardplus.patches.shared.imeOnStartInputFingerprint
import io.github.kvmy666.gboardplus.patches.shared.imeOnStartInputViewFingerprint
import io.github.kvmy666.gboardplus.patches.shared.imeOnUpdateSelectionFingerprint
import io.github.kvmy666.gboardplus.patches.shared.signatureGateFingerprint

/**
 * Fails the patch if the shapes the other P0 patches rely on do not resolve exactly as measured.
 * It changes no behaviour.
 */
val p0ShapeValidationPatch: Patch = patch(
    name = null,
    description = "Validates the measured Gboard IME class, its lifecycle anchors and the signature gate " +
        "shape. It changes no behaviour.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        val ime = GboardTarget.resolveImeClass()

        val onStartInputView = imeOnStartInputViewFingerprint(ime).match()
        if (onStartInputView.originalClassDef.type != ime.type) {
            throw PatchException(
                "onStartInputView fingerprint matched ${onStartInputView.originalClassDef.type}, " +
                    "expected ${ime.type}"
            )
        }

        val lifecycleFingerprints = mapOf(
            "onStartInput" to imeOnStartInputFingerprint(ime),
            "onUpdateSelection" to imeOnUpdateSelectionFingerprint(ime),
            "onFinishInputView" to imeOnFinishInputViewFingerprint(ime),
        )
        lifecycleFingerprints.forEach { (name, fingerprint) ->
            // Validate mode makes match() reject more than one match.
            val match = fingerprint.match(ime)
            if (match.originalClassDef.type != ime.type) {
                throw PatchException(
                    "$name fingerprint matched ${match.originalClassDef.type}, expected ${ime.type}"
                )
            }
        }

        val gate = GboardTarget.resolveSignatureGate()
        val gateMatch = signatureGateFingerprint().match()
        if (gateMatch.originalClassDef.type != gate.classDef.type) {
            throw PatchException(
                "Signature gate fingerprint matched ${gateMatch.originalClassDef.type}, " +
                    "expected ${gate.classDef.type}"
            )
        }
        if (GboardTarget.methodSignature(gateMatch.originalMethod) != GboardTarget.methodSignature(gate.method)) {
            throw PatchException(
                "Signature gate fingerprint matched " +
                    "${GboardTarget.methodSignature(gateMatch.originalMethod)}, expected " +
                    GboardTarget.methodSignature(gate.method)
            )
        }

        if (classDefByStrings(GboardTarget.CONSUMER_STRING).isEmpty()) {
            throw PatchException(
                "No class contains the expected signature gate consumer string: " +
                    "\"${GboardTarget.CONSUMER_STRING}\""
            )
        }
    }
}
