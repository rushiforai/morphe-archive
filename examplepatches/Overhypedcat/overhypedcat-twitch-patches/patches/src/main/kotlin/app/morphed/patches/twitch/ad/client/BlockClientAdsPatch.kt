package app.morphed.patches.twitch.ad.client

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphed.patches.twitch.settings.patchSettingsPatch
import app.morphed.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.morphed.patches.twitch.shared.markIncluded
import app.morphed.patches.twitch.shared.addInstructionsBeforeReturn
import app.morphed.patches.twitch.shared.indicesOf
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphed.patches.twitch.settings.addresses
import app.morphed.patches.twitch.settings.checkRegistersFree
import app.morphed.patches.twitch.settings.reads

private const val CLIENT_ADS_CLASS = "Lapp/morphed/extension/twitch/patches/ClientAdsPatch;"
/** The reason the extension adds (ClientAdsPatch.TURBO). */
private const val TURBO_REASON = "VAST_AD_INELIGIBLE_TURBO"

/**
 * The index where the ad trigger's decline path starts: right after the last check between the "received" and
 * "declined" strings that jumps past the declined log call (to the request path). Checks inside the decline path
 * itself (32.x builds the declined reasons' JSON in a loop there) jump within it and are skipped: a jump into
 * that loop would crash the app. Null if there is no such check.
 */
internal fun declinePathStart(instructions: List<Instruction>, received: Int, declined: Int): Int? {
    val address = addresses(instructions)
    val declinedLog = (declined + 1 until instructions.size).firstOrNull {
        instructions[it].opcode.name.startsWith("invoke", ignoreCase = true)
    } ?: return null
    return (declined downTo received).firstOrNull { index ->
        val check = instructions[index]
        check.opcode.name.startsWith("if-", ignoreCase = true) && check is OffsetInstruction &&
            address[index] + check.codeOffset > address[declinedLog]
    }?.plus(1)
}

@Suppress("unused")
val blockClientAdsPatch = bytecodePatch(
    name = "Block client-side ads",
    description = "Makes the app treat every ad eligibility check like a Turbo viewer, so it never starts " +
        "the ads it plays itself (a black screen while their ad server is blocked).",
    default = true
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    dependsOn(patchSettingsPatch)
    extendWith("extensions/twitch.mpe")

    execute {
        markIncluded("adBlock")

        // Ad triggers (the display ads beside the stream in full screen, LeftThird and Banner, and video ads):
        // while the ad blocker is on, every one goes down the app's own decline path.
        AdTriggerFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            fun stringIndex(text: String) = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING && (it.getReference<StringReference>()?.string == text)
            }
            val received = stringIndex("ad_request_client_trigger_received")
            val declined = stringIndex("ad_request_client_trigger_declined")
            check(received in 0 until declined) { "Ad trigger messages not in order in $definingClass->$name" }
            val declineStart = declinePathStart(instructions, received, declined)
                ?: error("No decline path found in $definingClass->$name")
            // Right after the "received" event is logged; the next instruction writes the register used here.
            val logged = (received until declineStart).firstOrNull { instructions[it].opcode == Opcode.INVOKE_STATIC }
                ?: error("No ad trigger log call in $definingClass->$name")
            val next = instructions[logged + 1]
            check(next is OneRegisterInstruction && next.opcode.setsRegister() && next.registerA <= 255 &&
                !next.opcode.name.startsWith("move-result", ignoreCase = true) &&
                next.registerA !in reads(next)) {
                "Unexpected code after the ad trigger log in $definingClass->$name; the patch needs an update"
            }
            val free = next.registerA
            // Overwritten by the check's result: the decline path must not read what it held before.
            checkRegistersFree(this, declineStart - 1, setOf(free), "the ad trigger check")
            addInstructionsWithLabels(
                logged + 1,
                """
                    invoke-static {}, $CLIENT_ADS_CLASS->declineAdTrigger()Z
                    move-result v$free
                    if-nez v$free, :decline
                """,
                ExternalLabel("decline", getInstruction(declineStart)), // (looked up before the insert: the same instruction after it)
            )
        }

        val reasonsMethod = AdIneligibilityReasonsFingerprint.method
        reasonsMethod.apply {
            // The reasons enum's class name is obfuscated. It is an enum whose own constants the method reads
            // (a static field of its own type); the extension finds the Turbo reason in it by the constant's
            // name, which the enum keeps.
            val enums = implementation!!.instructions.mapNotNull { instruction ->
                if (instruction.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
                instruction.getReference<FieldReference>()
                    ?.takeIf { it.type == it.definingClass }
                    ?.definingClass
                    // A Kotlin object's INSTANCE field (a logger, say) has its own type too: only an enum will do.
                    ?.let { classDefByOrNull(it) }
                    ?.takeIf { it.superclass == "Ljava/lang/Enum;" }
            }.distinctBy { it.type }
            // 32.x also reads another enum here (the picture-in-picture mode): the reasons enum is the one with
            // the Turbo constant, while its field names say so; the first enum read otherwise.
            val reasonClass = (enums.firstOrNull { reasons -> reasons.fields.any { it.name == TURBO_REASON } }
                ?: enums.firstOrNull())?.type
                ?: error("Ad ineligibility reasons enum not found in $definingClass->$name")

            indicesOf(Opcode.RETURN_OBJECT).forEach { returnIndex ->
                val set = getInstruction<OneRegisterInstruction>(returnIndex).registerA
                // The method ends here, so any other low register is free to hold the class.
                val type = if (set == 0) 1 else 0
                check(set <= 15 && implementation!!.registerCount > 1) { "Unexpected registers in $name" }
                // Before every path's return, including the branches that jump straight to it.
                addInstructionsBeforeReturn(
                    returnIndex,
                    """
                        const-class v$type, $reasonClass
                        invoke-static { v$set, v$type }, $CLIENT_ADS_CLASS->markIneligible(Ljava/util/Set;Ljava/lang/Class;)V
                    """
                )
            }
        }

        // Optional: the full check's result tells whether an ad was really due (only our reason in
        // it), which decides the "Ad blocked" message. If a Twitch update moves it, blocking still
        // works and the message falls back to the reasons above.
        AdEligibilityCheckFingerprint.methodOrNull?.apply {
            val instructions = implementation!!.instructions.toList()
            val call = instructions.indexOfFirst { instruction ->
                val reference = instruction.getReference<MethodReference>()
                reference?.definingClass == reasonsMethod.definingClass && reference.name == reasonsMethod.name &&
                    reference.returnType == reasonsMethod.returnType
            }
            if (call < 0) return@apply
            val returnIndex = (call until instructions.size).firstOrNull { instructions[it].opcode == Opcode.RETURN_OBJECT }
                ?: return@apply
            val result = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            // Taken as Object: big switch methods often share one return among all their cases, so
            // the register can hold other types on other paths. The extension checks the type.
            addInstructionsBeforeReturn(
                returnIndex,
                "invoke-static/range { v$result .. v$result }, $CLIENT_ADS_CLASS->onEligibilityDecided(Ljava/lang/Object;)V"
            )
        }
    }
}
