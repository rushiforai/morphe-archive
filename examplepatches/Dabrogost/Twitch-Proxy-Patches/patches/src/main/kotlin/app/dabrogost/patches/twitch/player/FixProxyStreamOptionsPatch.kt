package app.dabrogost.patches.twitch.player

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.findSingleClass
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val IVS_CORE_PLAYER_IMPL = "Lcom/amazonaws/ivs/player/CorePlayerImpl;"
private const val HOOKS_CLASS = "Lapp/dabrogost/extension/twitch/proxy/ProxyStreamOptionsHooks;"

@Suppress("unused")
val fixProxyStreamOptionsPatch = bytecodePatch(
    name = "Fix stream options when proxied",
    description = "Hides the false \"You're logged out!\" prompt and unplayable logged-in-only resolutions in the stream options menu when the Twitch proxy is active.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    extendWith("extensions/twitch.mpe")

    execute {
        val corePlayerClass = findSingleClass("AWS IVS CorePlayerImpl") {
            it.type == IVS_CORE_PLAYER_IMPL
        }

        val getUnavailableQualities = corePlayerClass.methods.firstOrNull {
            it.name == "getUnavailableQualities" &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "Ljava/util/Set;" &&
                it.implementation != null
        } ?: throw PatchException(
            "Could not find getUnavailableQualities()Ljava/util/Set; on $IVS_CORE_PLAYER_IMPL",
        )

        val returnIndices = getUnavailableQualities.instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index }

        if (returnIndices.isEmpty()) {
            throw PatchException(
                "RETURN_OBJECT missing in $IVS_CORE_PLAYER_IMPL->getUnavailableQualities()Ljava/util/Set;",
            )
        }

        for (retIdx in returnIndices.asReversed()) {
            val retReg = (getUnavailableQualities.instructions[retIdx] as OneRegisterInstruction).registerA
            val invokeLine = if (retReg < 16) {
                "invoke-static {v$retReg}, $HOOKS_CLASS->filterUnavailableQualities(Ljava/util/Set;)Ljava/util/Set;"
            } else {
                "invoke-static/range {v$retReg .. v$retReg}, $HOOKS_CLASS->filterUnavailableQualities(Ljava/util/Set;)Ljava/util/Set;"
            }
            getUnavailableQualities.addInstructions(
                retIdx,
                """
                    $invokeLine
                    move-result-object v$retReg
                """.trimIndent(),
            )
        }
    }
}
