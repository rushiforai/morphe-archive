package app.schweizerle.patches.beeper.bubbles

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Builds the style of a message bubble: (variant, default background, default text color, composer).
 * The variant says whether the message is one's own. Colors the user picked in Appearance replace
 * the defaults inside this method.
 */
internal object BubbleStyleFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("L", "J", "J", "L"),
    filters = listOf(
        methodCall(definingClass = "/MessageBubbleShapeType;", name = "valueOf"),
        methodCall(definingClass = "/MessageBubbleStrokeType;", name = "valueOf"),
    ),
)

/**
 * The surface every message bubble shares: (modifier, shape, …, brush, …, stroke, …, content, composer, flags).
 * It paints either a single color or a brush.
 */
internal object BubbleSurfaceFingerprint : Fingerprint(
    definingClass = "Lgag;",
    returnType = "V",
    filters = listOf(
        methodCall(smali = "Lx38;->c(JLr7c;Landroidx/compose/ui/Modifier;)Landroidx/compose/ui/Modifier;"),
        methodCall(smali = "Lx38;->b(Landroidx/compose/ui/Modifier;Lc61;Lr7c;I)Landroidx/compose/ui/Modifier;"),
    ),
    custom = { method, _ -> method.name == "a" },
)
