package app.schweizerle.patches.beeper.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

private const val MODIFIER_TYPE = "Landroidx/compose/ui/Modifier;"
private const val MESSAGE_PACKAGE = "Lcom/beeper/conversation/ui/components/message/"
private const val VOICE_CLASS = "Lcom/beeper/conversation/ui/components/messagecomposer/voice/e;"

/** Modifier.background(color, shape). */
private const val BACKGROUND = "Lx38;->c(JLr7c;$MODIFIER_TYPE)$MODIFIER_TYPE"

/** Modifier.clip(shape). */
private const val CLIP = "Liei;->a(${MODIFIER_TYPE}Lr7c;)$MODIFIER_TYPE"

/** The rows of reactions below a message, one for each way they are laid out: a chip per emoji. */
internal class ReactionRowFingerprint(row: Char) : Fingerprint(
    definingClass = "$MESSAGE_PACKAGE$row;",
    filters = listOf(
        methodCall(smali = "Ljava/util/Map\$Entry;->getValue()Ljava/lang/Object;"),
        methodCall(smali = BACKGROUND),
        // Asks right behind the background whether one's own reaction has changed.
        methodCall(smali = "Lrg5;->f(Ljava/lang/Object;)Z"),
    ),
    custom = { method, _ -> method.name == "invoke" },
)

/** The two shadows below every chip: (modifier, shape). */
internal object ChipShadowFingerprint : Fingerprint(
    definingClass = "Lbrh;",
    returnType = MODIFIER_TYPE,
    parameters = listOf(MODIFIER_TYPE, "Lr7c;"),
    custom = { method, _ -> method.name == "f" },
)

/** The chip that opens a thread, in the row of the reactions. */
internal object ThreadChipFingerprint : Fingerprint(
    definingClass = "Lkbi;",
    returnType = "V",
    filters = listOf(methodCall(smali = BACKGROUND)),
    custom = { method, _ -> method.name == "a" },
)

/** The round button that adds a reaction. */
internal object AddReactionFingerprint : Fingerprint(
    definingClass = "Lbrh;",
    returnType = "V",
    filters = listOf(methodCall(smali = BACKGROUND)),
    custom = { method, _ -> method.name == "b" },
)

/** The bubble with three dots: a Material surface around them. */
internal object TypingBubbleFingerprint : Fingerprint(
    definingClass = "Lem0;",
    returnType = "V",
    parameters = listOf(MODIFIER_TYPE, "F", "F", "F", "F", "Lqg2;", "I"),
    filters = listOf(methodCall(definingClass = "Le5d;", name = "a")),
    custom = { method, _ -> method.name == "b" },
)

/** The pieces of the line from a quoted message to its reply: (scope, color, density, …). */
internal class ReplyLineFingerprint(piece: Char) : Fingerprint(
    definingClass = "Lgbb;",
    returnType = "V",
    custom = { method, _ ->
        method.name == piece.toString() && method.parameterTypes.take(2).map { it.toString() } == listOf("Lo44;", "J")
    },
)

/** Chooses the pieces of a row. Draws the two with a round corner itself. */
internal object ReplyLinesFingerprint : Fingerprint(
    definingClass = "${MESSAGE_PACKAGE}a;",
    returnType = "V",
    custom = { method, _ ->
        method.name == "H" && method.parameterTypes.size == 9 && method.parameterTypes[6].toString() == "J"
    },
)

/** The small bubble with the quoted message: a frame without a background. */
internal object QuoteFingerprint : Fingerprint(
    definingClass = "${MESSAGE_PACKAGE}a;",
    returnType = "V",
    parameters = listOf("Ltd5;", "Ltd5;", "Lzx8;", "Z", "Z", "Lwkc;", "Lqg2;", "I"),
    filters = listOf(methodCall(smali = "Lz7i;->c(${MODIFIER_TYPE}FLc61;Lr7c;)$MODIFIER_TYPE")),
    custom = { method, _ -> method.name == "p" },
)

/** The preview of a link: the surface color of its text, then the outline of the card. */
internal object LinkCardFingerprint : Fingerprint(
    definingClass = "Leo7;",
    returnType = "V",
    filters = listOf(
        fieldAccess(smali = "Lp82;->F:J"),
        methodCall(smali = CLIP),
    ),
    custom = { method, _ -> method.name == "a" },
)

/** Draws the bars of a voice message that have been played, on top of all bars. */
internal object PlayedBarsFingerprint : Fingerprint(
    definingClass = "Lare;",
    filters = listOf(
        methodCall(smali = "Lq72;->x0(Ljava/lang/Iterable;I)Ljava/util/List;"),
        methodCall(smali = "$VOICE_CLASS->d(Lo44;Lw2b;J)V"),
    ),
    custom = { method, _ -> method.name == "invoke" },
)

/** The screens that lay a brush over everything while a message or chat is held down. */
internal class HoldLayerFingerprint(owner: String, method: String) : Fingerprint(
    definingClass = owner,
    returnType = "V",
    filters = listOf(methodCall(smali = "Ll7i;->a(FLc61;ZZLtd5;Lqg2;II)V")),
    custom = { candidate, _ -> candidate.name == method },
)
