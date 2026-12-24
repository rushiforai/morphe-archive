package app.sanket.patches.muse.region

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sanket.patches.shared.Constants.COMPATIBILITY_META_AI
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Muse reports the country it thinks you are in, using TelephonyManager.getSimCountryIso() with a
 * fallback to getNetworkCountryIso(). Network country is the mobile network, not the exit IP, so a
 * VPN cannot change it and the app keeps claiming IN.
 *
 * This patch replaces that resolver with the constant "us".
 *
 * The class is obfuscated (LX/6Gh on 1062601612), so it is located structurally: the static method
 * taking a Context and returning a String, whose instructions call getSimCountryIso.
 */
@Suppress("unused")
val forceUsCountryPatch = patch(
    name = "Force country as US",
    description = "Replaces the SIM/network country resolver with \"us\" so region-gated " +
        "features do not see an unsupported country.",
) {
    compatibleWith(COMPATIBILITY_META_AI)

    execute {
        // Morphe has no `classes` list like ReVanced; classDefForEach iterates every class.
        var target: Pair<ClassDef, Method>? = null
        classDefForEach { classDef: ClassDef ->
            if (target == null) {
                val method = classDef.methods.firstOrNull { method: Method ->
                    method.returnType == "Ljava/lang/String;" &&
                        method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;") &&
                        method.implementation?.instructions?.any { instruction ->
                            (instruction as? ReferenceInstruction)
                                ?.reference
                                ?.toString()
                                ?.contains("getSimCountryIso") == true
                        } == true
                }
                if (method != null) {
                    target = Pair(classDef, method)
                }
            }
        }
        val resolvedTarget = target
            ?: throw PatchException("Could not find the country resolver")

        val originalMethod = resolvedTarget.second
        val method = mutableClassDefBy(resolvedTarget.first).methods
            .first { it.name == originalMethod.name && it.parameterTypes == originalMethod.parameterTypes }

        val instructionCount = method.implementation!!.instructions.size
        method.removeInstructions(0, instructionCount)
        method.addInstructions(
            0,
            """
                const-string v0, "us"
                return-object v0
            """,
        )
    }
}
