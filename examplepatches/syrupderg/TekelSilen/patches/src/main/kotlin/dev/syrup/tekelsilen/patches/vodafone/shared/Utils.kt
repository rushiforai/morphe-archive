package dev.syrup.tekelsilen.patches.vodafone.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** Finds a method of a class whose name is not obfuscated. */
internal fun methodOf(classType: String, name: String): MutableMethod =
    mutableClassDefBy(classType).methods.singleOrNull { it.name == name }
        ?: throw PatchException("Expected exactly one method $classType->$name")

/** Makes a nullable getter report that the server sent nothing, while the switch is on. */
internal fun returnNull(classType: String, getter: String, switch: String) =
    methodOf(classType, getter).addFirstIfOn(
        switch,
        """
            const/4 v0, 0x0
            return-object v0
        """,
    )

/** Makes a void method do nothing while the switch is on. */
internal fun MutableMethod.disable(switch: String) = addFirstIfOn(switch, "return-void")

/** Adds a switch to the settings page. */
internal fun offerSwitch(switch: String) =
    methodOf(SETTINGS, "offerAll").addInstructions(
        0,
        """
            const-string v0, "$switch"
            invoke-static { v0 }, $SETTINGS->offer(Ljava/lang/String;)V
        """,
    )

/** Instructions that only run while the switch is on. They overwrite v0. */
internal fun ifOn(switch: String, smali: String) =
    """
        const-string v0, "$switch"
        invoke-static { v0 }, $SETTINGS->isOn(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :off
        $smali
        :off
        nop
    """

/** Runs the instructions at the start of a method while the switch is on. They can use v0. */
internal fun MutableMethod.addFirstIfOn(switch: String, smali: String) {
    val parameters =
        parameterTypes.sumOf { (if (it.toString() == "J" || it.toString() == "D") 2 else 1).toInt() } +
            if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    if (implementation!!.registerCount <= parameters) throw PatchException("No free register in $definingClass->$name")
    addInstructions(0, ifOn(switch, smali))
}

/** Runs the instructions right before a method with a single exit returns. */
internal fun MutableMethod.addInstructionsBeforeReturn(smali: String) {
    val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
    val index = returns.singleOrNull()?.index ?: throw PatchException("Expected one return in $definingClass->$name")
    addInstructions(index, smali)
}

/** Runs the instructions on the result of a method with a single exit, given the register that holds it. */
internal fun MutableMethod.addInstructionsBeforeReturnObject(smali: (String) -> String) {
    val (index, instruction) = implementation!!.instructions.withIndex()
        .singleOrNull { it.value.opcode == Opcode.RETURN_OBJECT }
        ?: throw PatchException("Expected one return in $definingClass->$name")
    addInstructions(index, smali("v${(instruction as OneRegisterInstruction).registerA}"))
}

/** The only field of this class that has the given type. */
internal fun MutableClass.fieldOfType(fieldType: String): FieldReference =
    fields.singleOrNull { it.type == fieldType }
        ?: throw PatchException("Expected exactly one field of type $fieldType in $type")

/** Adds a public method that returns nothing to this class. */
internal fun MutableClass.addMethod(name: String, parameters: List<String>, locals: Int, smali: String) {
    if (methods.any { it.name == name && it.parameterTypes == parameters }) {
        throw PatchException("$type already has a method $name")
    }
    methods.add(
        ImmutableMethod(
            type,
            name,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(locals + parameters.size + 1, emptyList(), null, null),
        ).toMutable().apply { addInstructions(0, smali) },
    )
}

/** Overrides View.setVisibility so a view stays gone no matter what the app asks for, while the switch is on. */
internal fun keepGone(viewType: String, switch: String) {
    val view = mutableClassDefBy(viewType)
    view.addMethod(
        name = "setVisibility",
        parameters = listOf("I"),
        locals = 1,
        smali = """
            ${ifOn(switch, "const/16 p1, 0x8")}
            invoke-super { p0, p1 }, ${view.superclass}->setVisibility(I)V
            return-void
        """,
    )
}
