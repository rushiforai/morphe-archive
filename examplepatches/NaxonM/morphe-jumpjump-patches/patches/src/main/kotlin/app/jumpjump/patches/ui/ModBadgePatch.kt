package app.jumpjump.patches.ui

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.jumpjump.patches.shared.methodRef
import app.jumpjump.patches.shared.stringRefValue
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val STATE_BRIDGE = "$EXTENSION_PACKAGE/VpnStateBridge;"

@Suppress("unused")
val modBadgePatch = patch(
    name = "MOD version label",
    description = "Show the MOD suffix in the app version label (e.g. 3.6.6 MOD).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    execute {
        var patched = false
        val candidates = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.interfaces.contains("Lkg/j\$c;")) {
                candidates.add(classDef.type)
            }
        }

        for (type in candidates) {
            val mut = mutableClassDefBy(type)
            val onMethodCall = mut.methods.firstOrNull {
                it.name == "onMethodCall" &&
                    it.parameterTypes == listOf("Lkg/i;", "Lkg/j\$d;")
            } ?: continue
            val impl = onMethodCall.implementation ?: continue
            val insns = impl.instructions.toList()
            val strs = insns.mapNotNull { it.stringRefValue() }.toSet()
            if ("getAll" !in strs || "version" !in strs || "buildNumber" !in strs) continue

            val verIdx = insns.indexOfFirst { it.stringRefValue() == "version" }
            val putIdx = (verIdx + 1..minOf(verIdx + 12, insns.lastIndex)).firstOrNull {
                val mr = insns[it].methodRef()
                mr?.definingClass == "Ljava/util/HashMap;" && mr.name == "put"
            } ?: continue

            val putInsn = insns[putIdx] as? FiveRegisterInstruction ?: continue
            val valReg = putInsn.registerE
            onMethodCall.addInstructions(
                putIdx,
                """
                    invoke-static {v$valReg}, $STATE_BRIDGE->formatModVersion(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$valReg
                """
            )
            patched = true
            break
        }

        check(patched) { "Failed to locate PackageInfoPlugin version map entry" }
        recordFeature("label")
    }
}
