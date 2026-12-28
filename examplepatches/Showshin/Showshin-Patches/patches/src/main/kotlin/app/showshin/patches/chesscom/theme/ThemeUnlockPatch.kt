/*
 * Adapted from hyzor-morphe-patches (GPL-3.0)
 * https://github.com/hyzor/hyzor-morphe-patches
 */

package app.showshin.patches.chesscom.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.showshin.patches.chesscom.misc.settings.settingsPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.markFeaturePatched

private const val THEME_UNLOCK = "${Constants.EXTENSION_PACKAGE}/theme/ThemeUnlock;"

/** toString() of the selectable theme item every board, piece set and sound set is shown through. */
internal object ThemeItemToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Item(asset="),
)

@Suppress("unused")
val themeUnlockPatch = bytecodePatch(
    name = "Unlock all themes",
    description = "Every board theme, piece set and sound set in More → Theme can be selected, " +
        "including the ones chess.com locks behind awards, events and memberships.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("themeUnlockPatched")

        val item = ThemeItemToStringFingerprint.originalClassDef
        mutableClassDefBy(item).methods.single {
            it.name == "<init>" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "Z")
        }.apply {
            addInstructions(
                0,
                """
                    invoke-static { p2 }, $THEME_UNLOCK->unlocked(Z)Z
                    move-result p2
                """,
            )
        }
    }
}
