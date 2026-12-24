package com.nth.patches.muvizedge.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.muvizedge.shared.MuvizEdgeConstants.COMPATIBILITY_MUVIZ_EDGE
import com.nth.patches.shared.misc.pairip.licensecheck.removePairipProtectionPatch

@Suppress("unused")
val muvizEdgeProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks premium features, all lighting & AOD packs, and removes PairIP protection in Muviz Edge.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MUVIZ_EDGE)
    dependsOn(removePairipProtectionPatch)

    execute {
        // 1. Force lh.c(String) to always return true for all_access_pass and all feature pack checks
        MuvizEdgeIsProFingerprint.method.returnEarly(true)

        // 2. Pre-populate purchased packs list (lh.f) with "all_access_pass" during class initialization
        val targetClass = MuvizEdgeInitPacksFingerprint.classDef
        val classType = targetClass.type
        val listField = targetClass.staticFields.firstOrNull { it.type == "Ljava/util/ArrayList;" }?.name
            ?: "f"

        MuvizEdgeInitPacksFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, $classType->$listField:Ljava/util/ArrayList;
                if-eqz v0, :skip
                const-string v1, "all_access_pass"
                invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                :skip
            """
        )
    }
}
