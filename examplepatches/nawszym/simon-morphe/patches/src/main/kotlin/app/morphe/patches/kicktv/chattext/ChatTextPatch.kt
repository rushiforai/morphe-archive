package app.morphe.patches.kicktv.chattext

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patches.kicktv.KICK_TV
import app.morphe.patches.kicktv.settings.settingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val EXTENSION_CLASS = "Lapp/morphe/extension/kicktv/chattext/"

/**
 * `vi4.<clinit>` builds the chat message TextStyle `vi4.m` as
 * `TextStyle(fontSize = sp(11), lineHeight = sp(16))`.
 *
 * The two `dh7.m(int)` calls right before the `vi4.m` write are the font size
 * and the line height. They are matched backwards from the field write, so
 * earlier styles in the same initializer (there are many `sp()` calls) are
 * never touched.
 */
private object ChatTextStyleFingerprint : Fingerprint(
    definingClass = "Lvi4;",
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = "Lvi4;", name = "m", type = "Lfv8;"),
        methodCall(
            definingClass = "Ldh7;",
            name = "m",
            parameters = listOf("I"),
            returnType = "J",
            location = InstructionLocation.MatchBeforeWithin(10),
        ),
        methodCall(
            definingClass = "Ldh7;",
            name = "m",
            parameters = listOf("I"),
            returnType = "J",
            location = InstructionLocation.MatchBeforeWithin(10),
        ),
    ),
)

/**
 * `a79.b(...)` builds the chat message `LazyColumn`. Its vertical arrangement
 * is `Arrangement.spacedBy(2.dp)`; the only `2.0f` literal in the method is
 * that spacing. Replacing it with the preference helper lets CHAT TEXT SIZE
 * widen the gap between messages to the Twitch-like value.
 */
private object ChatMessageListFingerprint : Fingerprint(
    definingClass = "La79;",
    name = "b",
    parameters = listOf(
        "Lss4;",
        "Lrr0;",
        "Ljava/util/List;",
        "Z",
        "Lp73;",
        "I",
    ),
    returnType = "V",
    filters = listOf(
        literal(2.0f),
    ),
)

/**
 * `hp1.I(Lhn, ...)` draws one complete chat line. The username is a SpanStyle
 * inside that CharSequence with no explicit font weight, so the extension sets
 * it to semi-bold before the line is drawn when Twitch-like is selected.
 */
private object ChatTextRenderFingerprint : Fingerprint(
    definingClass = "Lhp1;",
    name = "I",
    parameters = listOf(
        "Lhn;", "Lei5;", "Ljava/util/Map;", "J", "Lfv8;", "I",
        "Lkotlin/jvm/functions/Function1;", "Lp73;", "I",
    ),
    returnType = "V",
)

/**
 * `KickApplication.onCreate()` runs before Compose builds any TextStyle, so
 * the extension can capture the context and read the saved preference in time.
 */
private object KickApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/kick/tv/KickApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

/**
 * CHAT TEXT SIZE tweak. Replaces the chat message font size, line height,
 * message gap and font weight with Twitch-like values; Native keeps KICK's
 * stock typography. The Settings menu is provided by the Simon's Patch Settings base patch
 * this patch depends on.
 */
@Suppress("unused")
val chatTextPatch = patch(
    name = "CHAT TEXT SIZE",
    description = "Two options: Native (stock KICK text and spacing) or " +
        "Twitch-like (larger 15 sp text, a tighter 6 dp gap, lighter message text " +
        "and bolder usernames). Toggle in Simon's Patch Settings. Requires the Simon's Patch Settings patch.",
    default = true,
) {
    compatibleWith(KICK_TV)

    dependsOn(settingsPatch)

    extendWith("extensions/KickChatText.mpe")

    execute {
        KickApplicationOnCreateFingerprint.apply {
            val applicationOnCreate = method
            val p0 = applicationOnCreate.implementation!!.registerCount - 1
            applicationOnCreate.addInstruction(
                0,
                BuilderInstruction3rc(
                    Opcode.INVOKE_STATIC_RANGE,
                    p0,
                    1,
                    ImmutableMethodReference(
                        "${EXTENSION_CLASS}ChatTextPrefs;",
                        "init",
                        listOf("Landroid/content/Context;"),
                        "V",
                    ),
                ),
            )
        }

        ChatTextStyleFingerprint.apply {
            // instructionMatches: [vi4.m write, line height sp(), font size sp()]
            val lineHeightIndex = instructionMatches[1].index
            val fontSizeIndex = instructionMatches[2].index

            method.replaceSpCall(fontSizeIndex, "fontSizeSp")
            method.replaceSpCall(lineHeightIndex, "lineHeightSp")

            // The fv8 (TextStyle) constructor is the instruction right before
            // the `sput-object vi4.m` write. Its 4th argument register
            // (start + 5) holds y23.G = 600, KICK's chat font weight.
            // Redirect only this constructor: the same y23.G register is reused
            // by a dozen other styles in <clinit>, which must stay untouched.
            val constructorIndex = instructionMatches[0].index - 1
            val constructor = method.getInstruction<RegisterRangeInstruction>(constructorIndex)
            require(constructor.registerCount == 13) {
                "Unexpected chat TextStyle constructor register count: ${constructor.registerCount}"
            }
            val weightRegister = constructor.startRegister + 5
            method.addInstructions(
                constructorIndex,
                """
                    invoke-static {v$weightRegister}, ${EXTENSION_CLASS}ChatTextPrefs;->messageFontWeight(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$weightRegister
                    check-cast v$weightRegister, Ly23;
                """,
            )
        }

        ChatTextRenderFingerprint.apply {
            method.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, ${EXTENSION_CLASS}ChatTextPrefs;->boldUsernames(Ljava/lang/Object;)V",
            )
        }

        // Widen the gap between chat messages when the tweak is active.
        ChatMessageListFingerprint.apply {
            val index = instructionMatches[0].index
            val register = method.getInstruction<OneRegisterInstruction>(index).registerA
            method.replaceInstruction(
                index,
                "invoke-static {}, ${EXTENSION_CLASS}ChatTextPrefs;->messageSpacingDp()F",
            )
            method.addInstruction(index + 1, "move-result v$register")
        }
    }
}

/**
 * Points a `dh7.m(int)` call at the extension while keeping the exact same
 * registers and call format (`invoke-static` or `invoke-static/range`).
 */
private fun MutableMethod.replaceSpCall(index: Int, targetName: String) {
    val instruction = getInstruction(index)
    val target = "$EXTENSION_CLASS" + "ChatTextPrefs;->$targetName(I)J"

    when (instruction) {
        is RegisterRangeInstruction -> {
            val start = instruction.startRegister
            val end = start + instruction.registerCount - 1
            replaceInstruction(index, "invoke-static/range {v$start .. v$end}, $target")
        }

        is FiveRegisterInstruction -> {
            require(instruction.registerCount == 1) {
                "Unexpected chat TextStyle register count: ${instruction.registerCount}"
            }
            replaceInstruction(index, "invoke-static {v${instruction.registerC}}, $target")
        }

        else -> error("Unexpected chat TextStyle instruction: $instruction")
    }
}
