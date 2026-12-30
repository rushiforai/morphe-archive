package app.gwp.patches.google.ui

import app.gwp.patches.shared.Constants.COMPATIBILITY_GOOGLE
import app.gwp.patches.shared.Constants.GOOGLE_17_86_SA
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

private const val THINKING_LEVEL_FLAG = "45774744"
private const val GEMINI_NAMESPACE = "com.google.android.apps.search.assistant.mobile.user"
private const val MODE_SELECTOR = "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/chat/ModeSelectorViewModel;"
private val nativeThinkingLevelVersions = setOf("17.84.16.ve.arm64", "17.85.20.ve.arm64", GOOGLE_17_86_SA)

private fun verifyNativeThinkingLevels() {
    val model = classDefByStrings("ThinkingLevelUiModel(selectedLevel=", StringComparisonType.EQUALS).singleOrNull()
        ?: throw PatchException("Native thinking-level model is missing or ambiguous.")
    val option = classDefByStrings("ThinkingLevelOption(id=", StringComparisonType.EQUALS).singleOrNull()
        ?: throw PatchException("Native thinking-level option is missing or ambiguous.")
    val list = model.fields.singleOrNull { it.type == "Ljava/util/List;" }
        ?: throw PatchException("Native thinking-level option list is missing or ambiguous.")
    var constructedBySelector = false
    var renderedFromList = false
    classDefForEach { cls ->
        val selectorState = cls.fields.any { it.type == MODE_SELECTOR }
        for (method in cls.methods) {
            val instructions = method.implementation?.instructions ?: continue
            if (selectorState && instructions.any {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == model.type && ref.name == "<init>" && "Ljava/util/List;" in ref.parameterTypes
                }) constructedBySelector = true
            if (instructions.any {
                    val field = (it as? ReferenceInstruction)?.reference as? FieldReference
                    it.opcode == Opcode.IGET_OBJECT && field?.definingClass == model.type && field.name == list.name
                } && instructions.any {
                    it.opcode == Opcode.CHECK_CAST && ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == option.type
                } && instructions.any {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.name == "iterator" && ref.returnType == "Ljava/util/Iterator;"
                }) renderedFromList = true
        }
    }
    if (!constructedBySelector || !renderedFromList) throw PatchException("Could not verify native thinking-level selector.")
}

@Suppress("unused")
val restoreThinkingLevelPatch = patch(
    name = "Restore thinking-level selector",
    description = "Enables the thinking level menu on older builds and verifies the native menu on newer builds. " +
        "Uses only the thinking levels supplied by Gemini.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE)

    execute {
        // Locate the boolean flag reader, excluding the generated flag-default registry.
        val flagClasses = classDefByStrings(THINKING_LEVEL_FLAG, StringComparisonType.EQUALS).toList()
        if (flagClasses.isEmpty() && packageMetadata.versionName in nativeThinkingLevelVersions) {
            verifyNativeThinkingLevels()
            Logger.getLogger("RestoreThinkingLevelPatch").info("Verified native thinking-level menu; legacy flag is absent")
            return@execute
        }
        val target = flagClasses
            .flatMap { it.methods }
            .singleOrNull { method ->
                method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                    method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == THINKING_LEVEL_FLAG
                    } == true
            } ?: throw PatchException("Thinking-level UI flag reader is missing or ambiguous.")
        val body = target.implementation!!.instructions.toList()
        val flagRead = body.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == THINKING_LEVEL_FLAG
        }
        val flag = body[flagRead] as? OneRegisterInstruction
            ?: throw PatchException("Unexpected thinking-level flag instruction.")
        val namespace = body.getOrNull(flagRead - 1)
        val lookup = body.getOrNull(flagRead + 1)
        val lookupReference = (lookup as? ReferenceInstruction)?.reference as? MethodReference
        val arguments = lookup as? FiveRegisterInstruction
        val flagValue = body.getOrNull(flagRead + 2) as? OneRegisterInstruction
        val getter = body.getOrNull(flagRead + 3)
        val getterReference = (getter as? ReferenceInstruction)?.reference as? MethodReference
        val result = body.getOrNull(flagRead + 4) as? OneRegisterInstruction
        val returnInstruction = body.getOrNull(flagRead + 5) as? OneRegisterInstruction
        if (namespace !is OneRegisterInstruction ||
            ((namespace as? ReferenceInstruction)?.reference as? StringReference)?.string != GEMINI_NAMESPACE ||
            arguments?.registerCount != 3 || arguments.registerD != namespace.registerA ||
            arguments.registerE != flag.registerA ||
            lookupReference?.parameterTypes != listOf("Ljava/lang/String;", "Ljava/lang/String;") ||
            flagValue?.opcode != Opcode.MOVE_RESULT_OBJECT ||
            (getter as? FiveRegisterInstruction)?.registerC != flagValue.registerA ||
            getterReference?.definingClass != lookupReference.returnType ||
            getterReference.returnType != "Z" || getterReference.parameterTypes.isNotEmpty() ||
            result?.opcode != Opcode.MOVE_RESULT || returnInstruction?.opcode != Opcode.RETURN ||
            returnInstruction.registerA != result.registerA
        ) {
            throw PatchException("Unrecognized thinking-level UI flag reader.")
        }

        // The view model still hides an empty server-provided option list and honors each option's availability.
        val method = mutableClassDefBy(target.definingClass).methods.single {
            it.name == target.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val register = result.registerA
        method.replaceInstruction(
            flagRead + 4,
            if (register <= 15) BuilderInstruction11n(Opcode.CONST_4, register, 1)
            else BuilderInstruction21s(Opcode.CONST_16, register, 1),
        )
    }
}
