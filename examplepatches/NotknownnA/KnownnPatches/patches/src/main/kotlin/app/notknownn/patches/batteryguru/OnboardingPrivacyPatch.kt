package app.notknownn.patches.batteryguru

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.batteryguru.Constants.COMPATIBILITY_BATTERY_GURU
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Label rendered by the consent state `toString()`; the state is a Kotlin data class, so the
 * generated toString keeps the property names even though the class itself is R8-merged.
 * Version-locked to Battery Guru 2.5.1.3 (748).
 */
private const val PRIVACY_POLICY_LABEL = ", privacyPolicyCheck="

/**
 * Compose call signatures of the two composables that make up the privacy row, as emitted by
 * this build. The descriptors are R8-renamed Compose types, so they are valid only for 2.5.1.3.
 *  - `Lnx0;->a(ZLke3;Ln45;ZLyd1;Luf3;II)V`  -> material3 Checkbox(checked, onCheckedChange, ...)
 *  - `Ljv9;->u(ILie3;Luf3;Ln45;)V`          -> the "I accept the Privacy Policy." annotated text
 */
private val PRIVACY_CHECKBOX_PARAMETERS =
    listOf("Z", "Lke3;", "Ln45;", "Z", "Lyd1;", "Luf3;", "I", "I")
private val PRIVACY_TEXT_PARAMETERS = listOf("I", "Lie3;", "Luf3;", "Ln45;")

/** Max instruction distance between the state read, the checkbox and the text call. */
private const val ROW_SEARCH_WINDOW = 200

/**
 * The consent state data class: `IntroUserConsentUiState(optInCrashReport, optInAnalytics,
 * optInBatteryMentor, privacyPolicyCheck)`. Matched by its non-obfuscated `toString` label.
 */
private object ConsentStateFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf(PRIVACY_POLICY_LABEL),
)

@Suppress("unused")
val onboardingPrivacyPatch = patch(
    name = "Remove privacy policy checkbox",
    description = "Skips the onboarding privacy-policy acceptance row and keeps Next enabled.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTERY_GURU)

    execute {
        // --- 1. Resolve the onboarding consent state -------------------------------------
        val stateMatches = ConsentStateFingerprint.matchAllOrNull()
            ?: throw PatchException(
                "Could not find the Battery Guru onboarding consent UI state " +
                    "(no toString containing \"$PRIVACY_POLICY_LABEL\")."
            )
        if (stateMatches.size != 1) {
            throw PatchException(
                "Expected exactly one onboarding consent UI state, found ${stateMatches.size}: " +
                    stateMatches.joinToString { it.originalClassDef.type }
            )
        }
        val stateMatch = stateMatches.single()
        val stateType = stateMatch.originalClassDef.type
        val stateClass = stateMatch.classDef

        // --- 2. Derive the privacyPolicyCheck field from toString() order -----------------
        // The label string is appended, then the matching boolean field is read.
        val toStringInstructions = stateMatch.method.implementation?.instructions?.toList()
            ?: throw PatchException("The onboarding consent UI state toString has no body.")
        val labelIndex = toStringInstructions.indexOfFirst { instruction ->
            (instruction.opcode == Opcode.CONST_STRING ||
                instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                    ?.string == PRIVACY_POLICY_LABEL
        }
        if (labelIndex < 0) {
            throw PatchException(
                "Could not find \"$PRIVACY_POLICY_LABEL\" inside ${stateType}->toString(); " +
                    "the consent state layout changed."
            )
        }
        val privacyField = toStringInstructions.drop(labelIndex + 1)
            .asSequence()
            .mapNotNull { instruction ->
                if (instruction.opcode != Opcode.IGET_BOOLEAN) return@mapNotNull null
                val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    ?: return@mapNotNull null
                reference.takeIf { it.definingClass == stateType }
            }
            .firstOrNull()
            ?: throw PatchException(
                "Could not resolve the privacyPolicyCheck field of $stateType from its toString()."
            )

        // --- 3. Force the acceptance flag at construction --------------------------------
        // Every write of the state goes through <init>(ZZZZ)V (directly or via the copy()
        // helper), so seeding the constructor makes "accepted" permanent. The fourth
        // parameter (p4) is the privacyPolicyCheck argument: verified against the iput that
        // writes the field resolved above.
        val stateConstructor = stateClass.methods.firstOrNull { method ->
            method.name == "<init>" &&
                method.parameterTypes.map { it.toString() } == listOf("Z", "Z", "Z", "Z")
        } ?: throw PatchException("$stateType has no <init>(ZZZZ)V constructor.")

        val constructorBody = stateConstructor.implementation
            ?: throw PatchException("$stateType-><init>(ZZZZ)V has no body.")
        if (constructorBody.registerCount != 5) {
            throw PatchException(
                "Unexpected register count ${constructorBody.registerCount} in " +
                    "$stateType-><init>(ZZZZ)V; expected 5 (.locals 0, p4 = register 4)."
            )
        }

        val privacyWrite = constructorBody.instructions.firstOrNull { instruction ->
            if (instruction.opcode != Opcode.IPUT_BOOLEAN) return@firstOrNull false
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@firstOrNull false
            reference.definingClass == stateType && reference.name == privacyField.name
        } ?: throw PatchException(
            "$stateType-><init>(ZZZZ)V does not write the privacyPolicyCheck field " +
                "(${privacyField.name})."
        )

        val writeSourceRegister = (privacyWrite as? TwoRegisterInstruction)?.registerA
            ?: throw PatchException("The privacyPolicyCheck write is not a two-register iput.")
        if (writeSourceRegister != constructorBody.registerCount - 1) {
            throw PatchException(
                "The privacyPolicyCheck field is written from register v$writeSourceRegister, " +
                    "not p4; the constructor argument order changed."
            )
        }

        // One label-free instruction, no register/.locals change: p4 already exists as a parameter.
        stateConstructor.addInstructions(0, "const/4 p4, 0x1")

        // --- 4. Resolve the onboarding consent screen ------------------------------------
        // The screen is the only composable lambda that reads the privacyPolicyCheck field
        // twice and renders exactly two Checkbox calls and two privacy-text calls.
        fun isPrivacyRead(instruction: Instruction): Boolean {
            if (instruction.opcode != Opcode.IGET_BOOLEAN) return false
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                ?: return false
            return reference.definingClass == stateType && reference.name == privacyField.name
        }

        fun isStaticCall(instruction: Instruction, parameters: List<String>): Boolean {
            if (instruction.opcode != Opcode.INVOKE_STATIC &&
                instruction.opcode != Opcode.INVOKE_STATIC_RANGE
            ) {
                return false
            }
            val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return false
            return target.returnType.toString() == "V" &&
                target.parameterTypes.map { it.toString() } == parameters
        }

        val screenFingerprint = Fingerprint(
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
            custom = { method, _ ->
                val instructions = method.implementation?.instructions
                instructions != null &&
                    instructions.count { isPrivacyRead(it) } == 2 &&
                    instructions.count { isStaticCall(it, PRIVACY_CHECKBOX_PARAMETERS) } == 2 &&
                    instructions.count { isStaticCall(it, PRIVACY_TEXT_PARAMETERS) } == 2
            },
        )

        val screenMatches = screenFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru onboarding consent screen.")
        if (screenMatches.size != 1) {
            throw PatchException(
                "Expected exactly one onboarding consent screen composable, " +
                    "found ${screenMatches.size}: " +
                    screenMatches.joinToString { it.originalClassDef.type }
            )
        }
        val screen = screenMatches.single().method
        val screenInstructions = screen.implementation?.instructions?.toList()
            ?: throw PatchException("The onboarding consent screen composable has no body.")

        // --- 5. Pair each privacy state read with its checkbox and text -------------------
        val privacyReadIndices = screenInstructions.indices.filter { isPrivacyRead(screenInstructions[it]) }
        if (privacyReadIndices.size != 2) {
            throw PatchException(
                "Expected two privacyPolicyCheck reads on the consent screen, " +
                    "found ${privacyReadIndices.size}."
            )
        }

        val skippedIndices = mutableSetOf<Int>()
        for (readIndex in privacyReadIndices) {
            val checkboxIndex = (readIndex + 1 until
                minOf(screenInstructions.size, readIndex + 1 + ROW_SEARCH_WINDOW))
                .firstOrNull { isStaticCall(screenInstructions[it], PRIVACY_CHECKBOX_PARAMETERS) }
                ?: throw PatchException(
                    "Could not find the privacy checkbox call after the state read at index $readIndex."
                )
            val textIndex = (checkboxIndex + 1 until
                minOf(screenInstructions.size, checkboxIndex + 1 + ROW_SEARCH_WINDOW))
                .firstOrNull { isStaticCall(screenInstructions[it], PRIVACY_TEXT_PARAMETERS) }
                ?: throw PatchException(
                    "Could not find the privacy policy text call after the checkbox at index $checkboxIndex."
                )
            skippedIndices += checkboxIndex
            skippedIndices += textIndex
        }
        if (skippedIndices.size != 4) {
            throw PatchException(
                "Expected four privacy row composable calls (2 checkboxes, 2 labels), " +
                    "resolved to ${skippedIndices.size} distinct indices: ${skippedIndices.sorted()}."
            )
        }

        // --- 6. Skip the row ------------------------------------------------------------
        // Both calls are self-contained composables, so removing the invocations only drops
        // their groups; the composer bookkeeping in the parent stays balanced. Label-free
        // replacements, applied high-to-low.
        skippedIndices.sortedDescending().forEach { index ->
            screen.replaceInstruction(index, "nop")
        }
    }
}
