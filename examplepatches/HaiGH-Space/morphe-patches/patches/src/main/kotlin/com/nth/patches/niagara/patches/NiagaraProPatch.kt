package com.nth.patches.niagara.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.niagara.fingerprints.NiagaraProClaimsConstructorFingerprint
import com.nth.patches.niagara.shared.NiagaraConstants.COMPATIBILITY_NIAGARA

@Suppress("unused")
val niagaraProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Niagara Launcher Pro features and premium options by forcing JWT session Pro claims to active.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    execute {
        // Root-cause JWT/Session claims patch: Force UxoQ34H8j2wS7703mnh constructor boolean parameters to true
        NiagaraProClaimsConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x1
                const/4 p3, 0x1
            """.trimIndent()
        )
    }
}
