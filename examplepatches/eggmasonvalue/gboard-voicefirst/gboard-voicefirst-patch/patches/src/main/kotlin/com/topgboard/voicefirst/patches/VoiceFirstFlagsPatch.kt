package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

val voiceFirstFlagsPatch = bytecodePatch(
    name = "Voice-First Phenotype & Flags",
    description = "Restores stock Gboard baseline Phenotype flags on renamed packages and enables Rambler + Voice Toolbar Action button flags.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(voiceFirstExtensionCarrierPatch)

    execute {
        val flagClass = findClassByString("Invalid flag: ")
        val nameFields = flagClass.instanceFields.filter { it.type == "Ljava/lang/String;" }
        check(nameFields.size == 1) {
            "Expected single instance String flag-name field in ${flagClass.type}, found: ${nameFields.map { it.name }}"
        }
        val nameField = nameFields.single()

        val getterMethod = flagClass.findMethod("Flag.get()Ljava/lang/Object;") { m ->
            m.returnType == "Ljava/lang/Object;" &&
                m.parameterTypes.isEmpty() &&
                m.containsString("Invalid flag: ")
        }

        val instructions = getterMethod.implementation!!.instructions
        val returnIdx = instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        check(returnIdx >= 1) { "RETURN_OBJECT not found in ${flagClass.type}->${getterMethod.name}" }
        val prevInst = instructions[returnIdx - 1]
        check(prevInst.opcode == Opcode.IGET_OBJECT) {
            "Unexpected instruction before RETURN_OBJECT in ${flagClass.type}->${getterMethod.name}: ${prevInst.opcode}"
        }
        val iget = prevInst as TwoRegisterInstruction
        val returnReg = (instructions[returnIdx] as OneRegisterInstruction).registerA
        val holderReg = iget.registerB
        val valueFieldRef = prevInst.fieldRefOrNull()
            ?: error("Missing value field ref in ${flagClass.type}->${getterMethod.name}")

        // In adft.g() (regs=3): v0=adgg holder, v1=free, v2=p0 (this).
        // Original:
        //   iget-object v2, v0, Ladgg;->a:Ljava/lang/Object;
        //   return-object v2
        // Patched (reuses v0 for raw value, v1 for flagName, keeps v2 as this):
        val scratchReg = if (holderReg != returnReg) {
            (0 until getterMethod.implementation!!.registerCount).first { it != holderReg && it != returnReg }
        } else {
            error("Unexpected register aliasing in flag getter")
        }
        check(scratchReg in 0..15) { "Flag getter scratchReg v$scratchReg is not a low register" }
        check(returnReg in 0..15) { "Flag getter returnReg v$returnReg is not a low register" }
        check(holderReg in 0..15) { "Flag getter holderReg v$holderReg is not a low register" }

        getterMethod.replaceInstruction(
            returnIdx - 1,
            "iget-object v$holderReg, v$holderReg, $valueFieldRef",
        )
        getterMethod.addInstructions(
            returnIdx,
            """
            iget-object v$scratchReg, v$returnReg, ${flagClass.type}->${nameField.name}:Ljava/lang/String;
            invoke-static {v$returnReg, v$scratchReg, v$holderReg}, ${Constants.RUNTIME_CLASS}->applyFlagValue(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$returnReg
            """.trimIndent(),
        )

        val priorityMethod = flagClass.findMethod("Flag.getPriority()I") { m ->
            m.returnType == "I" &&
                m.parameterTypes.isEmpty() &&
                m.containsString("Invalid flag: ")
        }
        val runtimeClass = mutableClassDefBy(Constants.RUNTIME_CLASS)
        val readPriorityHost = runtimeClass.findMethod("readFlagPriorityHost") {
            it.name == "readFlagPriorityHost" && it.parameterTypes.size == 1
        }
        replaceMethodBody(
            runtimeClass,
            readPriorityHost,
            registerCount = 2,
            smali = """
                check-cast p0, ${flagClass.type}
                invoke-virtual {p0}, ${flagClass.type}->${priorityMethod.name}()I
                move-result v0
                return v0
            """.trimIndent(),
        )
    }
}
