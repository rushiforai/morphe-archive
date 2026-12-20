package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_FEATURES
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EVENT_DISPATCHER = "Ltv/twitch/android/core/mvp/viewdelegate/EventDispatcher;"
private const val SPANNED = "Landroid/text/SpannedString;"
private const val BUILDER = "Landroid/text/SpannableStringBuilder;"

internal object ChatLineFormatterFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(string("H:mm")),
)

internal object DeletedMessageSpansFingerprint : Fingerprint(
    classFingerprint = ChatLineFormatterFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    filters = listOf(resourceLiteral(ResourceType.STRING, "chat_message_deleted"), string("<"), string(">")),
)

internal object DeletedMessageLineFingerprint : Fingerprint(
    returnType = "Landroid/text/Spanned;",
    parameters = listOf("Ljava/lang/String;", "Landroid/text/SpannedString;", "Landroid/content/Context;", EVENT_DISPATCHER, "Z"),
    filters = listOf(resourceLiteral(ResourceType.STRING, "chat_message_deleted")),
)

internal object IrcEventParserFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("L", "L", "L", "L", "Z"),
    strings = listOf("target-user-id", "target-msg-id", " but no target-msg-id in tags found"),
)

@Suppress("unused")
val showDeletedMessagesPatch = bytecodePatch(
    name = "Show deleted messages",
    description = "Keeps moderated chat messages struck through instead of hiding them.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // 1. Keep messages deleted before shown
        run {
            val method = DeletedMessageSpansFingerprint.method
            val instructions = method.implementation!!.instructions.toList()
            val placeholderText = resourceId(ResourceType.STRING, "chat_message_deleted")
            val text = instructions.indices.single {
                (instructions[it] as? WideLiteralInstruction)?.wideLiteral == placeholderText
            }
            val start = (text downTo 1).firstOrNull {
                instructions[it].opcode == Opcode.NEW_INSTANCE &&
                    ((instructions[it] as ReferenceInstruction).reference as TypeReference).type == BUILDER
            } ?: throw PatchException("Twitch: no deleted message placeholder")
            val test = instructions[start - 1]
            if (test.opcode != Opcode.IF_EQZ) {
                throw PatchException("Twitch: unexpected deleted message branch")
            }
            val targetOffset = (test as com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction).codeOffset
            var targetCodeUnit = 0
            for (i in 0 until start - 1) targetCodeUnit += instructions[i].codeUnits
            val destUnit = targetCodeUnit + targetOffset
            var cur = 0
            val shown = instructions.firstOrNull { ins ->
                val hit = cur == destUnit
                cur += ins.codeUnits
                hit
            } ?: throw PatchException("Twitch: could not resolve deleted message branch target")

            val reveal = (text until instructions.size).firstOrNull {
                instructions[it].opcode == Opcode.INVOKE_DIRECT &&
                    ((instructions[it] as ReferenceInstruction).reference as? MethodReference)?.let { init ->
                        init.name == "<init>" && init.parameterTypes.size == 4 && init.parameterTypes[1].toString() == SPANNED
                    } == true
            } ?: throw PatchException("Twitch: no deleted message reveal span")
            val body = (instructions[reveal] as FiveRegisterInstruction).registerE
            val scratch = (instructions[start] as OneRegisterInstruction).registerA
            if (body > 15 || scratch > 15 || body == scratch) {
                throw PatchException("Twitch: unexpected placeholder registers")
            }
            method.addInstructionsWithLabels(
                start,
                """
                    invoke-static { v$body }, $TWITCH_FEATURES->deletedBody($SPANNED)$SPANNED
                    move-result-object v$scratch
                    if-eqz v$scratch, :ayufa_placeholder
                    move-object v$body, v$scratch
                    goto :ayufa_shown
                """,
                ExternalLabel("ayufa_placeholder", instructions[start]),
                ExternalLabel("ayufa_shown", shown),
            )
        }

        // 2. Keep messages deleted after shown
        run {
            val method = DeletedMessageLineFingerprint.method
            val instructions = method.implementation!!.instructions.toList()
            val copy = instructions.indices.singleOrNull {
                instructions[it].opcode == Opcode.INVOKE_DIRECT &&
                    ((instructions[it] as ReferenceInstruction).reference as? MethodReference)?.let { init ->
                        init.definingClass == BUILDER && init.name == "<init>" &&
                            init.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/CharSequence;", "I", "I")
                    } == true
            } ?: throw PatchException("Twitch: no deleted line prefix")
            val call = instructions[copy] as FiveRegisterInstruction
            val line = call.registerD
            val bodyStart = call.registerF
            val next = instructions[copy + 1]
            if (next.opcode != Opcode.CONST_STRING || (next as OneRegisterInstruction).registerA != line || line > 15 || bodyStart > 15) {
                throw PatchException("Twitch: unexpected deleted line registers")
            }
            method.addInstructionsWithLabels(
                copy + 1,
                """
                    invoke-static { v$line, v$bodyStart }, $TWITCH_FEATURES->deletedLine(${SPANNED}I)Landroid/text/Spanned;
                    move-result-object v$line
                    if-eqz v$line, :ayufa_off
                    return-object v$line
                """,
                ExternalLabel("ayufa_off", next),
            )
        }
    }
}

@Suppress("unused")
val ignoreChatClearsPatch = bytecodePatch(
    name = "Ignore chat clears",
    description = "Ignores whole-chat CLEARCHAT clear events so the visible chat history is kept instead of being wiped.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // Ignore whole-chat CLEARCHAT events
        run {
            val method = IrcEventParserFingerprint.method
            val instructions = method.implementation!!.instructions.toList()
            val ignored = instructions.firstOrNull { it.opcode == Opcode.SGET_OBJECT }
                ?.let { (it as ReferenceInstruction).reference as FieldReference }
                ?.takeIf { it.type == it.definingClass && classDefBy(it.type).superclass == method.returnType }
                ?: throw PatchException("Twitch: IRC parser has no unhandled result")
            val targetUser = instructions.indices.single {
                ((instructions[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == "target-user-id"
            }
            val clear = (targetUser until instructions.size).firstOrNull {
                instructions[it].opcode == Opcode.SGET_OBJECT &&
                    ((instructions[it] as ReferenceInstruction).reference as FieldReference).let { f -> f.type == f.definingClass }
            } ?: throw PatchException("Twitch: no chat clear event")
            val eventReg = (instructions[clear] as OneRegisterInstruction).registerA
            val next = clear + 1
            val scratch = method.getFreeRegisterProvider(next, 1, eventReg).getFreeRegister()
            method.addInstructionsWithLabels(
                next,
                """
                    invoke-static {}, $TWITCH_FEATURES->ignoreChatClears()Z
                    move-result v$scratch
                    if-eqz v$scratch, :ayufa_keep_clear
                    sget-object v$scratch, $ignored
                    return-object v$scratch
                """,
                ExternalLabel("ayufa_keep_clear", instructions[next]),
            )
        }
    }
}
