/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5153
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02: ported to the RVX fork (fork extension and utility packages; the
 * patcher helpers that the fork lacks are replaced by its own interface bridges and method clones).
 */

package app.morphe.patches.music.misc.androidauto

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.cloneMutable
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val SETTINGS_TAB_CLASS =
    "Lapp/morphe/extension/music/patches/androidauto/AndroidAutoSettingsTab;"
private const val SETTINGS_TEMPLATE_SOURCE =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoSettingsTab$SettingsTemplateSource;"
private const val STOCK_TOGGLE =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoSettingsTab$StockToggle;"
private const val STOCK_TOGGLE_DELEGATE =
    $$"Lapp/morphe/extension/music/patches/androidauto/AndroidAutoSettingsTab$StockToggleDelegate;"
private const val CAR_APP_SERVICE_CLASS =
    "Lcom/google/android/apps/youtube/music/mediabrowser/androidautoprojected/AndroidAutoCarAppServices;"
private const val CAR_MODEL_PACKAGE = "Landroidx/car/app/model/"
private const val CONTEXT_CLASS = "Landroid/content/Context;"

/**
 * Android Auto rejects the car app service of a patched app, and YouTube Music crashes when the
 * stock Settings button opens it. Hide that button and show the same settings in a browse tab.
 */
internal fun BytecodePatchContext.patchSettingsTab() {
    AndroidAutoSettingsIntentFingerprint.let {
        // Android Auto shows the stock button only if the browser root extras contain this intent.
        it.method.removeInstruction(it.instructionMatches.last().index)
    }

    val controllerType = addSettingsTemplateSource()
    hookMusicBrowserServiceDependency(
        controllerType,
        SETTINGS_TEMPLATE_SOURCE,
        "$SETTINGS_TAB_CLASS->setSettingsSource($SETTINGS_TEMPLATE_SOURCE)V",
        // The controller type alone can match several providers.
        // Use the provider that the car app service reads in its superclass.
        providerReaderClass = classDefBy(CAR_APP_SERVICE_CLASS).superclass
            ?: throw PatchException("Could not resolve the car app service superclass"),
    )

    // Applying a choice calls the stock toggle listener, which the toggle keeps in its delegate.
    addFieldGetter("${CAR_MODEL_PACKAGE}Toggle;", STOCK_TOGGLE, "patch_getDelegate", "mOnCheckedChangeDelegate")
    addFieldGetter(
        "${CAR_MODEL_PACKAGE}OnCheckedChangeDelegateImpl;", STOCK_TOGGLE_DELEGATE, "patch_getListener", "mStub",
    )
}

private fun BytecodePatchContext.addFieldGetter(
    className: String,
    interfaceType: String,
    getterName: String,
    fieldName: String,
) {
    val carModelClass = mutableClassDefBy(className)
    val field = carModelClass.instanceFields.single { it.name == fieldName }
    carModelClass.interfaces.add(interfaceType)
    carModelClass.addInterfaceMethod(
        interfaceMethod = findInterfaceMethod(interfaceType, getterName),
        registerCount = 1,
        instructions = """
            iget-object p0, p0, ${carModelClass.type}->${field.name}:${field.type}
            return-object p0
        """
    )
}

/**
 * Copies the method that builds the stock settings screen onto the settings controller,
 * so MusicBrowserService can build the same rows without a car screen.
 * The copy takes a Context in place of the screen's CarContext.
 *
 * @return The settings controller type.
 */
private fun BytecodePatchContext.addSettingsTemplateSource(): String {
    val match = StockSettingsTemplateFingerprint
    val contextField = match.instructionMatches[0].fieldReference
    val controllerField = match.instructionMatches[2].fieldReference
    val controllerType = controllerField.type

    // One more register holds the Context. The clone's p0 is the controller and p1 is the Context.
    val templateMethod = match.originalMethod.cloneMutable(
        name = "patch_getSettingsTemplate",
        definingClass = controllerType,
        accessFlags = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        parameters = listOf(ImmutableMethodParameter(CONTEXT_CLASS, null, null)),
        returnType = "${CAR_MODEL_PACKAGE}ListTemplate;",
        additionalRegisters = 1,
    )
    templateMethod.replaceFieldReads(contextField, "p1")
    templateMethod.replaceFieldReads(controllerField, "p0")
    templateMethod.callContextMethodsOn(contextField.type)

    mutableClassDefBy(controllerType).apply {
        interfaces.add(SETTINGS_TEMPLATE_SOURCE)
        methods.add(templateMethod)
    }
    return controllerType
}

private fun MutableMethod.replaceFieldReads(field: FieldReference, sourceRegister: String) {
    findInstructionIndicesReversedOrThrow(fieldAccess(field, Opcode.IGET_OBJECT)).forEach { index ->
        val targetRegister = getInstruction<TwoRegisterInstruction>(index).registerA
        replaceInstruction(index, "move-object/from16 v$targetRegister, $sourceRegister")
    }
}

/** CarContext extends ContextWrapper, so call the methods that it inherits on Context. */
private fun MutableMethod.callContextMethodsOn(carContextType: String) {
    findInstructionIndicesReversedOrThrow(methodCall(definingClass = carContextType)).forEach { index ->
        val instruction = getInstruction(index)
        val call = instruction.getReference<MethodReference>()!!
        check(call.name == "getString" || call.name == "getResources") {
            "Unexpected CarContext call: $call"
        }
        replaceInstruction(index, contextCall(instruction, call))
    }
}

private fun contextCall(instruction: Instruction, call: MethodReference): String {
    val contextMethod = "$CONTEXT_CLASS->${call.name}(${call.parameterTypes.joinToString("")})${call.returnType}"
    return when (instruction) {
        is RegisterRangeInstruction -> {
            val lastRegister = instruction.startRegister + instruction.registerCount - 1
            "invoke-virtual/range { v${instruction.startRegister} .. v$lastRegister }, $contextMethod"
        }
        is FiveRegisterInstruction -> {
            val registers = listOf(
                instruction.registerC,
                instruction.registerD,
                instruction.registerE,
                instruction.registerF,
                instruction.registerG,
            ).take(instruction.registerCount)
            "invoke-virtual { ${registers.joinToString { "v$it" }} }, $contextMethod"
        }
        else -> throw PatchException("Unexpected CarContext call instruction: $call")
    }
}
