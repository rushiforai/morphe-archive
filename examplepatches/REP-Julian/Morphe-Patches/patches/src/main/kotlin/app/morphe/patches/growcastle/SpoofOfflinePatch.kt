package app.morphe.patches.growcastle

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val spoofOfflinePatch = bytecodePatch(
    name = "Offline Mode Gate",
    description = "Routes Android network checks and URL.openConnection through OfflineGate so Offline Mode cuts off Java/SDK internet.",
    default = false,
) {
    compatibleWith("com.raongames.growcastle"("1.51.11"))
    extendWith("growcastle/classes.dex")

    execute {
        val hooks = mapOf(
            Triple("Landroid/net/ConnectivityManager;", "getActiveNetworkInfo", 0) to
                "Lcom/modmenu/OfflineGate;->getActiveNetworkInfo(Landroid/net/ConnectivityManager;)Landroid/net/NetworkInfo;",
            Triple("Landroid/net/ConnectivityManager;", "getActiveNetwork", 0) to
                "Lcom/modmenu/OfflineGate;->getActiveNetwork(Landroid/net/ConnectivityManager;)Landroid/net/Network;",
            Triple("Landroid/net/NetworkInfo;", "isConnected", 0) to
                "Lcom/modmenu/OfflineGate;->isConnected(Landroid/net/NetworkInfo;)Z",
            Triple("Landroid/net/NetworkInfo;", "isConnectedOrConnecting", 0) to
                "Lcom/modmenu/OfflineGate;->isConnectedOrConnecting(Landroid/net/NetworkInfo;)Z",
            Triple("Ljava/net/URL;", "openConnection", 0) to
                "Lcom/modmenu/OfflineGate;->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;",
        )

        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcom/modmenu/") || classDef.type.startsWith("Lcom/pairip/")) {
                return@classDefForEach
            }
            classDef.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                impl.instructions.forEachIndexed { index, insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                        return@forEachIndexed
                    }
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                    val target = hooks[Triple(ref.definingClass, ref.name, ref.parameterTypes.size)] ?: return@forEachIndexed
                    val r0 = when (insn) {
                        is FiveRegisterInstruction -> insn.registerC
                        is RegisterRangeInstruction -> insn.startRegister
                        else -> return@forEachIndexed
                    }
                    mutableClassDefBy(classDef.type).methods
                        .first { it.name == method.name && it.parameterTypes == method.parameterTypes }
                        .replaceInstruction(index, "invoke-static {v$r0}, $target")
                }
            }
        }
    }
}
