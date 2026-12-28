package app.schweizerle.patches.beeper.bubbles

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.schweizerle.patches.beeper.settings.EXTENSION_PACKAGE
import app.schweizerle.patches.beeper.settings.settingsPatch
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.schweizerle.patches.shared.wrapModifier

private const val BUBBLES_CLASS = "${EXTENSION_PACKAGE}Bubbles;"
private const val GLASS_CLASS = "${EXTENSION_PACKAGE}BubbleGlass;"

@Suppress("unused")
val glassBubblesPatch = patch(
    name = "Glass bubbles",
    description = "Bubbles of glass that bend the chat background at their rim, with a choice of tint and opacity. " +
        "Explicit bubble colors in Beeper take precedence.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // p0 variant, p1/p2 default background, p3/p4 default text color. Both defaults are
        // replaced before the method reads them. The text color call uses the variant of the
        // background call right before it.
        BubbleStyleFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p2 }, $BUBBLES_CLASS->background(Ljava/lang/Object;J)J
                move-result-wide p1
                invoke-static/range { p3 .. p4 }, $BUBBLES_CLASS->text(J)J
                move-result-wide p3
            """,
        )

        // Glass has to know where it lies to bend what is behind it. Later index first.
        BubbleSurfaceFingerprint.instructionMatches.map { it.index }.sortedDescending().forEach { background ->
            BubbleSurfaceFingerprint.method.wrapModifier(background, "$GLASS_CLASS->follow")
        }
    }
}
