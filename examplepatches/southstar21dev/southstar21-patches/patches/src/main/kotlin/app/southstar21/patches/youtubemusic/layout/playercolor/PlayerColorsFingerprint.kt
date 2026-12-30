package app.southstar21.patches.youtubemusic.layout.playercolor

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The player page controller's method that colors the full player: `(top, bottom, durationMs)`.
 * It animates the page's gradient to the two colors, tints an icon, sets the color that fades in
 * while swiping between songs, and, behind an experiment flag, the scrims. Its class's only
 * private (int, int, long) method; the flag and the tint call pin it down.
 */
internal object PlayerColorsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "I", "J"),
    filters = listOf(
        methodCall(definingClass = "Landroid/widget/ImageView;", name = "setImageTintList"),
        methodCall(definingClass = "Landroid/view/View;", name = "setBackground"),
        literal(45762151L),
    ),
)

/**
 * Colors the Up next sheet (the queue, pulled up over the player) with the song's color: a
 * small color animator's step, the one call to PlayerBottomSheet.setBackgroundColor.
 */
internal object QueueSheetColorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/apps/youtube/music/watchpage/ui/PlayerBottomSheet;",
            name = "setBackgroundColor",
        ),
    ),
)

/**
 * Paints the shade over a cover as wide as the player, a look YouTube Music gives some accounts:
 * `(colors, duration)`. Its class holds the shade's steps, a static float array, and the three
 * views it paints and measures.
 */
internal object CoverShadeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, classDef ->
        method.parameterTypes.size == 2 && method.parameterTypes[0].startsWith("L") &&
            method.parameterTypes[1].endsWith("/time/Duration;") &&
            classDef.staticFields.any { it.type == "[F" } &&
            classDef.instanceFields.count { it.type == "Landroid/view/View;" } == 3
    },
)

/** The call reading a panel's name from its data: the one static ()String call on one object followed by the comments' name. */
internal fun isPanelName(instruction: Instruction): Boolean {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return instruction.opcode == Opcode.INVOKE_STATIC && reference.returnType == "Ljava/lang/String;" &&
        reference.parameterTypes.size == 1 && reference.parameterTypes[0].startsWith("L")
}

/**
 * Shows an engagement panel (lyrics, comments, a description...) over the player: it reads the
 * panel's name and compares it with the comments', then with "samples".
 */
internal object PanelShownFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("music-comment-panel", "samples"),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val name = instructions.indexOfFirst(::isPanelName)
        val comments = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "music-comment-panel"
        }
        name >= 0 && instructions[name + 1].opcode == Opcode.MOVE_RESULT_OBJECT && comments in name + 2..name + 8
    },
)
