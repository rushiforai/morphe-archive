package dev.betterclient.patches.equnlock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.betterclient.patches.Constants

val unlockEQ = patch(
    name = "Unlock EQ",
    description = "Unlock advanced EQ for CMF headphone pro",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NOTHINGX)
    extendWith("extensions/extension.mpe")

    execute {
        val isSupportAdvanceEQ = Fingerprint(
            definingClass = "Lcom/nothing/device/IOTDevice;",
            returnType = "Z",
            name = "isSupportAdvanceEQ"
        )

        isSupportAdvanceEQ.method.addInstructions(0, """
            invoke-static {p0}, Ldev/betterclient/patches/extension/Main;->spoofAdvanceEQ(Lcom/nothing/device/IOTDevice;)Z
            move-result v0
            return v0
        """.trimIndent())

        val startEqualizer = Fingerprint(
            definingClass = "Lcom/nothing/forretress/core/device/IOTForretressAction;",
            name = "startEqualizerActivity",
            parameters = listOf("Landroid/app/Activity;"),
            returnType = "V"
        )

        startEqualizer.method.addInstructions(0, """
            invoke-static {p1}, Ldev/betterclient/patches/extension/Main;->startEqualizer(Landroid/app/Activity;)V
            return-void
        """.trimIndent())

        val eQMode = Fingerprint(
            definingClass = "Lcom/nothing/core/ext/TWSDeviceExtKt;",
            name = "eQMode",
            parameters = listOf("Lcom/nothing/protocol/device/TWSDevice;", "I"),
            returnType = "Lcom/nothing/protocol/device/TWSDeviceBuilder;"
        )

        eQMode.method.addInstructions(0, """
            invoke-static {p0, p1}, Ldev/betterclient/patches/extension/Main;->eQMode(Lcom/nothing/protocol/device/TWSDevice;I)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Lcom/nothing/protocol/device/TWSDeviceBuilder;
            return-object v0
        """.trimIndent())

        val initSimpleEQItem = Fingerprint(
            definingClass = "Lcom/nothing/forretress/core/device/IOTProductDeviceForretress;",
            name = "initSimpleEQItem",
            parameters = listOf("Z", "Z"),
            returnType = "Ljava/util/List;"
        )

        val simpleEQCode = initSimpleEQItem.method.implementation!!.instructions.toList()
        val simpleEQReturnIndex = simpleEQCode.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val simpleEQRegister = (simpleEQCode[simpleEQReturnIndex] as OneRegisterInstruction).registerA

        initSimpleEQItem.method.addInstructions(
            simpleEQReturnIndex,
            """
                invoke-static {v$simpleEQRegister, p1}, Ldev/betterclient/patches/extension/Main;->forretressSimpleEQItems(Ljava/util/List;Z)Ljava/util/List;
                move-result-object v$simpleEQRegister
            """.trimIndent()
        )

        val eqEntityConstructor = Fingerprint(
            definingClass = "Lcom/nothing/core/entity/EQEntity;",
            name = "<init>",
            parameters = listOf("[B"),
            returnType = "V"
        )

        eqEntityConstructor.method.addInstructions(0, """
            invoke-static {p1}, Ldev/betterclient/patches/extension/Main;->fixEqPayload([B)[B
            move-result-object p1
        """.trimIndent())

        val protocolCommandList = Fingerprint(
            definingClass = "Lcom/nothing/elekid/core/protocol/device/ElekidProtocol;",
            name = "getCommandList",
            returnType = "Ljava/util/HashMap;"
        )

        val code = protocolCommandList.method.implementation!!.instructions.toList()
        val returnIndex = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val register = (code[returnIndex] as OneRegisterInstruction).registerA

        protocolCommandList.method.addInstructions(
            returnIndex,
            """
                invoke-static { v$register }, Ldev/betterclient/patches/extension/Main;->wrapCmdList(Ljava/util/HashMap;)Ljava/util/HashMap;
                move-result-object v$register
            """.trimIndent()
        )
    }
}