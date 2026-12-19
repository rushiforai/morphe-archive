package app.jpnumbers.patches.newx

import app.jpnumbers.patches.shared.Constants.COMPATIBILITY_NEW_X
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle

private const val EXTENSION_CLASS = "Lapp/jpnumbers/extension/JapaneseNumberFormatter;"

@Suppress("unused")
val japaneseNumbersPatch = patch(
    name = "NewX: Japanese number units",
    description = "Formats abbreviated counts with Japanese units (万, 億, 兆) instead of K, M and B.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NEW_X)

    extendWith("extensions/extension.mpe")

    execute {
        // Replace the whole formatting decision at the head of the shared formatter:
        // the extension formatter covers every count, so the original body is
        // unreachable after the inserted return. matchSingle because there is no
        // version constraint: fail rather than patch an ambiguous match.
        AbbreviatedNumberFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $EXTENSION_CLASS->format(JLjava/lang/Integer;)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """,
        )
    }
}
