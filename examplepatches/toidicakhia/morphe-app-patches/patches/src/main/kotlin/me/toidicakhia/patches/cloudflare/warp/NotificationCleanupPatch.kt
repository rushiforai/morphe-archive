package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

private const val PATCH = "Quiet VPN notification"
private const val HEARTBEAT_CHANNEL = "Lcom/google/firebase/heartbeatinfo/d;"

@Suppress("unused")
val notificationCleanupPatch = patch(
    name = PATCH,
    description = "Lowers the VpnService notification channel importance from high (2) to low (1) so the persistent notification stays quiet.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)

    execute {
        val channelClass = mutableClassDefBy(HEARTBEAT_CHANNEL)
        val method = channelClass.methods.firstOrNull {
            it.name == "z" &&
                it.returnType == "Landroid/app/NotificationChannel;" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0] == "Ljava/lang/String;"
        } ?: throw PatchException("$PATCH: heartbeatinfo NotificationChannel factory not found")

        val instructions = method.implementation!!.instructions
        val stringIndex = instructions.indexOfFirst { instruction ->
            instruction is com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction &&
                (instruction.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string == "VpnService"
        }
        if (stringIndex < 0) {
            throw PatchException("$PATCH: VpnService channel string not found")
        }
        val importanceIndex = instructions.subList(stringIndex, instructions.size).indexOfFirst { instruction ->
            instruction.opcode == Opcode.CONST_4 &&
                instruction is NarrowLiteralInstruction &&
                instruction.narrowLiteral == 2
        }
        if (importanceIndex < 0) {
            throw PatchException("$PATCH: channel importance constant not found")
        }
        val absoluteIndex = stringIndex + importanceIndex
        val register = (instructions[absoluteIndex] as OneRegisterInstruction).registerA
        method.replaceInstruction(absoluteIndex, "const/4 v$register, 0x1")

        // Android raises IMPORTANCE_MIN channels to LOW for foreground service notifications,
        // so also clear the sound, vibration and badge fields on the created channel.
        val constructorIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let {
                    it.definingClass == "Landroid/app/NotificationChannel;" && it.name == "<init>"
                } == true
        }
        if (constructorIndex < 0) {
            throw PatchException("$PATCH: NotificationChannel constructor not found")
        }
        method.addInstructions(
            constructorIndex + 1,
            """
                const/4 v1, 0x0
                invoke-virtual {v0, v1, v1}, Landroid/app/NotificationChannel;->setSound(Landroid/net/Uri;Landroid/media/AudioAttributes;)V
                invoke-virtual {v0, v1}, Landroid/app/NotificationChannel;->enableVibration(Z)V
                invoke-virtual {v0, v1}, Landroid/app/NotificationChannel;->setShowBadge(Z)V
            """.trimIndent(),
        )
    }
}
