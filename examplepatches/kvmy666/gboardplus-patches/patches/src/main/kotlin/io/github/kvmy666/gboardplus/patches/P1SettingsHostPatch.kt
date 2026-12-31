package io.github.kvmy666.gboardplus.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.kvmy666.gboardplus.patches.shared.Constants
import io.github.kvmy666.gboardplus.patches.shared.GboardTarget
import io.github.kvmy666.gboardplus.patches.shared.P1SettingsHost
import io.github.kvmy666.gboardplus.patches.shared.P1Targets

/**
 * P1 mount-safe settings host.
 *
 * Gboard's original `SettingsActivity.onCreate` is patched so that, right after its `super`, it
 * offers [P1SettingsHost.HOOK_SIGNATURE]. The extension only grows the overlay when the launch
 * intent carries the Gboard+ action, so a normal settings open is byte-for-byte unchanged. The
 * hook is `invoke-static {p0}` with the receiver still live, and the super signature is derived
 * from the class's measured superclass instead of a hardcoded obfuscated name.
 *
 * Every step fails closed: a missing class/method/super, a pre-existing hook, or a second hook
 * after insertion aborts the patch instead of shipping a half-attached host.
 */
val p1SettingsHostPatch: Patch = patch(
    name = null,
    description = "Inserts a guarded Gboard+ settings overlay hook after the existing " +
        "SettingsActivity.onCreate super call, so mount-mode installs can host the Gboard+ screen " +
        "in an Activity that is actually present in the original manifest.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(p0ExtensionPatch, p0SignatureBypassPatch)

    execute {
        val original = classDefBy(P1SettingsHost.ACTIVITY)
        val superType = original.superclass
            ?: throw PatchException("${P1SettingsHost.ACTIVITY} has no superclass")
        val superSignature = P1SettingsHost.superCall(superType)

        val clazz = mutableClassDefBy(original)
        val method = clazz.methods.firstOrNull { candidate ->
            candidate.name == P1SettingsHost.ON_CREATE &&
                candidate.parameterTypes.map { it.toString() } == P1SettingsHost.ON_CREATE_PARAMETERS &&
                candidate.returnType == P1SettingsHost.ON_CREATE_RETURN &&
                !AccessFlags.STATIC.isSet(candidate.accessFlags)
        } ?: throw PatchException(
            "${clazz.type} declares no ${P1SettingsHost.ON_CREATE}" +
                "(${P1SettingsHost.ON_CREATE_PARAMETERS.joinToString("")})" +
                P1SettingsHost.ON_CREATE_RETURN
        )

        if (hookSites(method).isNotEmpty()) {
            throw PatchException(
                "${clazz.type}->${P1SettingsHost.ON_CREATE} already contains " +
                    P1SettingsHost.HOOK_SIGNATURE
            )
        }

        val superIndex = P1Targets.superCallIndex(method, superSignature)
        val insertAt = P1Targets.afterResultIndex(method, superIndex)
        method.addInstructions(insertAt, P1SettingsHost.INSERTION)

        verify(method, insertAt)
    }
}

/** The 0-based indices of every call to the host hook in [method]. */
private fun hookSites(method: MutableMethod): List<Int> {
    val instructions = method.implementation?.instructions ?: return emptyList()
    val sites = mutableListOf<Int>()
    var index = 0
    for (instruction in instructions) {
        val reference = (instruction as? ReferenceInstruction)?.reference
        if (reference is MethodReference &&
            GboardTarget.methodSignature(reference) == P1SettingsHost.HOOK_SIGNATURE
        ) {
            sites += index
        }
        index++
    }
    return sites
}

/**
 * Prove exactly one hook call, at [insertAt], shaped `invoke-static {p0}` with the live Activity
 * receiver. A register count of 1 is required; a second hook or a re-shaped call fails closed.
 */
private fun verify(method: MutableMethod, insertAt: Int) {
    val instructions = method.implementation?.instructions?.toList() ?: emptyList()
    val sites = hookSites(method)
    if (sites.size != 1) {
        throw PatchException(
            "${P1SettingsHost.HOOK_SIGNATURE} count ${sites.size}, expected exactly 1"
        )
    }
    if (sites.single() != insertAt) {
        throw PatchException(
            "${P1SettingsHost.HOOK_SIGNATURE} at instruction ${sites.single()}, expected $insertAt"
        )
    }

    val instruction = instructions[insertAt]
    val fiveRegister = instruction as? FiveRegisterInstruction
    if (instruction.opcode != Opcode.INVOKE_STATIC ||
        fiveRegister == null ||
        fiveRegister.registerCount != 1
    ) {
        throw PatchException(
            "${P1SettingsHost.INSERTION} is not an invoke-static over one register at $insertAt"
        )
    }

    val parameterTypeCount = method.parameterTypes.size
    val p0Register = method.implementation!!.registerCount - parameterTypeCount - 1
    if (fiveRegister.registerC != p0Register) {
        throw PatchException(
            "${P1SettingsHost.HOOK_SIGNATURE} names register ${fiveRegister.registerC}, " +
                "expected p0 (v$p0Register)"
        )
    }
}
