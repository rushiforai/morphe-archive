package io.github.slyakotdev.patches.codewords.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.codewords.shared.Constants.COMPATIBILITY_CODEWORDS

@Suppress("unused")
val unlockAllPuzzlesPatch = patch(
    name = "Unlock all puzzles",
    description = "Unlocks all 7,100 puzzles in Codewords 4.12 (Volumes 1-4, including " +
        "every extension pack). The first pack of each volume is free and bundled with " +
        "the app; the remaining packs are in-app purchases whose puzzle data is downloaded " +
        "from the developer's public pack server when first opened, so this makes the app " +
        "treat every pack as purchased and the downloads proceed as normal.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CODEWORDS)

    execute {
        // `Lqx;->c(Ljava/lang/String;)Z` is the single ownership check behind the
        // puzzle list, the "next pack" footer and the store. Always returning true
        // marks every pack (level_1..4 and their level_N_ext1..9 extensions) as
        // purchased; the app then downloads each extension pack's data file itself
        // the first time it is opened.
        val ownershipCheck = PackOwnershipCheckFingerprint.matchOrNull()?.method
            ?: error("Could not locate the pack ownership check (Lqx;->c) in this Codewords version")

        ownershipCheck.addInstructions(
            0,
            """
                const/4 t0, 0x1
                return t0
            """,
        )
    }
}
