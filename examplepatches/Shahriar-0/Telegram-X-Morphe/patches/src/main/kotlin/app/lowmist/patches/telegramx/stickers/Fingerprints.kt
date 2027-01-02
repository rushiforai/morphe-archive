package app.lowmist.patches.telegramx.stickers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

/**
 * Calculates how large a sticker is in a chat. A forwarded one is smaller. Also used for large emoji and dice.
 */
internal object CalculateStickerSizeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        literal(120f),
        literal(190f, location = MatchAfterWithin(2)),
        // Converts it to pixels.
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            returnType = "I",
            parameters = listOf("F"),
            location = MatchAfterImmediately()
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately())
    )
)

/**
 * Draws the time on or in a message, with everything next to it, such as the icon of a sent message. The parameters are
 * the view and its canvas.
 */
internal object DrawMessageTimeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Landroid/graphics/Canvas;"),
    filters = listOf(
        // The background of the time.
        literal(21f),
        resourceLiteral(ResourceType.DRAWABLE, "deproko_baseline_clock_24"),
        resourceLiteral(ResourceType.DRAWABLE, "deproko_baseline_check_single_24")
    )
)

/**
 * Creates the class of a message. Has the message as its field.
 */
internal object MessageFieldFingerprint : Fingerprint(
    classFingerprint = DrawMessageTimeFingerprint,
    name = "<init>",
    filters = listOf(
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = $$"Lorg/drinkless/tdlib/TdApi$Message;")
    )
)
