package app.jc3901.patches.expedia.shared

import app.jc3901.patches.expedia.gms.gmsCoreSupportPatch
import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** The extension class with the switches and the "Patch settings" screen. */
internal const val SETTINGS = "Lapp/jc3901/extension/expedia/PatchSettings;"

private const val SETTINGS_ACTIVITY = "Lcom/expedia/profile/settings/SettingsActivity;"

/**
 * Adds the extension and the "Patch settings" button on Expedia's Settings screen (Account >
 * Settings). Every patch with a switch depends on this.
 */
internal val patchSettingsPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_EXPEDIA)
    extendWith("extensions/expedia.mpe")
    // MicroG-RE support is part of every patch, so it can't be left out.
    dependsOn(gmsCoreSupportPatch)

    execute {
        methodOf(SETTINGS_ACTIVITY, "onCreate", listOf("Landroid/os/Bundle;"))
            .addInstructions(0, "invoke-static { p0 }, $SETTINGS->onSettingsScreen(Landroid/app/Activity;)V")
    }
}

/** Lists the switch [key] on the Patch settings screen, after the switches added before it. */
internal fun BytecodePatchContext.addSetting(key: String) {
    val method = methodOf(SETTINGS, "addPatches")
    val instructions = method.implementation!!.instructions
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    // p0 is the list, p1 a spare String parameter.
    method.addInstructions(
        returnIndex,
        """
            const-string p1, "$key"
            invoke-interface { p0, p1 }, Ljava/util/List;->add(Ljava/lang/Object;)Z
        """
    )
}

/** The number of registers that hold this method's parameters (and `this`). */
private val MutableMethod.parameterRegisters: Int
    get() {
        val parameters = parameterTypes.sumOf { type -> if (type.toString() in setOf("J", "D")) 2 else 1 }
        return parameters + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    }

/** A register the code added at the start of this method may use: the first local one. */
internal fun MutableMethod.freeRegister(): Int {
    val code = implementation ?: throw PatchException("$definingClass->$name has no code")
    if (code.registerCount - parameterRegisters < 1) {
        throw PatchException("$definingClass->$name has no free register")
    }
    return 0
}

/**
 * Like [returnEarly], but only while the switch [key] is on: makes the method return at once
 * (nothing, null, false or 0) when the patch is on, and run as normal when it's off.
 */
internal fun MutableMethod.returnEarlyIfOn(key: String) {
    val r = freeRegister()
    val returnSmali = when (returnType) {
        "V" -> "return-void"
        "Z", "B", "S", "C", "I", "F" -> "const/16 v$r, 0x0\nreturn v$r"
        "J", "D" -> throw PatchException("$definingClass->$name returns a wide value")
        else -> "const/16 v$r, 0x0\nreturn-object v$r"
    }
    addInstructionsWithLabels(
        0,
        """
            ${isOnSmali(key, r)}
            if-eqz v$r, :original
            $returnSmali
        """,
        ExternalLabel("original", getInstruction(0)),
    )
}

/** Smali that leaves in register [r] whether the switch [key] is on. */
internal fun isOnSmali(key: String, r: Int) = """
    const-string v$r, "$key"
    invoke-static/range { v$r .. v$r }, $SETTINGS->on(Ljava/lang/String;)Z
    move-result v$r
"""

/**
 * Passes every boolean this method returns through the extension's [filter] (a static
 * `(Z)Z` method of the settings class) first. For methods without a spare register.
 */
internal fun MutableMethod.filterBooleanReturns(filter: String) {
    if (returnType != "Z") throw PatchException("$definingClass->$name doesn't return a boolean")
    val instructions = implementation!!.instructions
    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN }
    if (returns.isEmpty()) throw PatchException("$definingClass->$name has no return")
    returns.reversed().forEach { index ->
        val register = (instructions[index] as OneRegisterInstruction).registerA
        // The return itself becomes the call, so branches that jump to the return go through it.
        replaceInstruction(index, "invoke-static/range { v$register .. v$register }, $SETTINGS->$filter(Z)Z")
        addInstructions(
            index + 1,
            """
                move-result v$register
                return v$register
            """
        )
    }
}

/**
 * Passes every object this method returns through the extension's [filter] first, a static
 * method of the settings class taking and returning [type] (as "Ljava/util/List;").
 */
internal fun MutableMethod.filterObjectReturns(filter: String, type: String) {
    val instructions = implementation!!.instructions
    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
    if (returns.isEmpty()) throw PatchException("$definingClass->$name has no return")
    returns.reversed().forEach { index ->
        val register = (instructions[index] as OneRegisterInstruction).registerA
        // The return itself becomes the call, so branches that jump to the return go through it.
        replaceInstruction(index, "invoke-static/range { v$register .. v$register }, $SETTINGS->$filter($type)$type")
        addInstructions(
            index + 1,
            """
                move-result-object v$register
                check-cast v$register, $returnType
                return-object v$register
            """
        )
    }
}

private const val STOREFRONT_FACTORY = "Lcom/expedia/bookings/storefront/StorefrontItemFactoryImpl;"

/**
 * Lets the extension take cards out of the home screen (PatchSettings.filterHome): every card
 * of the home screen comes from this one list. Shared by the patches that hide home cards.
 */
internal val homeCardsPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_EXPEDIA)
    dependsOn(patchSettingsPatch)

    execute {
        methodOf(STOREFRONT_FACTORY, "storefrontItems").filterObjectReturns("filterHome", "Ljava/util/List;")
    }
}
