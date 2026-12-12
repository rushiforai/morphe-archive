package app.morphe.patches.google.assistant

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The Gemini assistant overlay only accepts assistant invocations (assist gesture, headset or car
 * button, ACTION_VOICE_COMMAND) after TngMaStatusChecker reports it enabled. Without force-enable,
 * the checker evaluates account-scoped Phenotype flags of
 * com.google.android.apps.search.assistant.mobile.interactor.user. microG does not serve those, so
 * the clone logs "Not enabled to connect" and "No eligible invocation client for ENTRYPOINT_SESSION",
 * and nothing appears. This takes the checker's existing force-enabled branch.
 */
val assistantOverlayActivationPatch = bytecodePatch(
    name = "Enable assistant overlay",
    description = "Lets Gemini open as the device assistant overlay when the Google app clone is the default " +
        "assistant app. microG does not provide the account flags that normally enable it.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility(
        "com.google.android.googlequicksearchbox", hook = HookId.GEMINI_ASSISTANT_ACTIVATION
    ))
    execute {
        val spec = VersionHookRegistry.target(HookId.GEMINI_ASSISTANT_ACTIVATION, packageMetadata)
        val anchor = spec.anchorStrings.single()
        val checker = spec.value("checkerClass")
        val clazz = classDefBy(requireNotNull(spec.className))
        val method = mutableClassDefBy(clazz).methods.single { spec.matches(it) && it.implementation != null }
        val instructions = method.instructions.toList()
        val anchorIndex = instructions.indices.single {
            ((instructions[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == anchor
        }
        val reads = instructions.indices.filter {
            val field = (instructions[it] as? ReferenceInstruction)?.reference as? FieldReference
            instructions[it].opcode == Opcode.IGET_BOOLEAN && field != null && field.definingClass == checker &&
                field.name == spec.fieldName && field.type == spec.fieldType
        }
        check(reads.size == spec.expectedMatches) { "Expected one force-enabled read; found ${reads.size}" }
        val read = reads.single()
        val register = (instructions[read] as OneRegisterInstruction).registerA
        // Every verified APK sets a different register to 1 before branching around the log.
        val init = instructions[read + 1]
        val branchIndex = read + 2
        val branch = instructions[branchIndex]
        check(init.opcode == Opcode.CONST_4 && (init as OneRegisterInstruction).registerA != register &&
            branch.opcode == Opcode.IF_EQZ && (branch as OneRegisterInstruction).registerA == register &&
            branchIndex < anchorIndex && instructions[anchorIndex + 2].opcode in setOf(Opcode.GOTO, Opcode.RETURN_OBJECT) &&
            (branch as OffsetInstruction).codeOffset ==
                instructions.subList(branchIndex, anchorIndex + 3).sumOf { it.codeUnits }) {
            "Assistant flag must branch past the force-enabled block"
        }
        // Same width as iget-boolean, preserving all code offsets and branch targets.
        method.replaceInstruction(read, "const/16 v$register, 0x1")
        VersionHookRegistry.logHook(HookId.GEMINI_ASSISTANT_ACTIVATION, "profile", "Assistant overlay force-enabled")
    }
}
