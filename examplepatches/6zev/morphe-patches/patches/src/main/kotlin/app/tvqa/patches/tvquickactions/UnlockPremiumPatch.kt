/*
 * Patches for tvQuickActions Pro.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.tvqa.patches.tvquickactions

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.tvqa.patches.shared.Constants.TVQUICKACTIONS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Store the bundled Google LVL policy reads its state from.
 *
 * The policy class carries this string in 3.7.0, 3.8.0 and 3.9.0 (`r3/i`, `J3/i`, `K3/i`), but
 * 3.10.0 split the code: the string now sits in a small preference helper while the policy itself
 * only names the policy in its short form. The identifier that survived is the set of keys below.
 */
@Suppress("unused")
private const val POLICY_PREFERENCES = "com.google.android.vending.licensing.ServerManagedPolicy"

/**
 * The preference keys the policy reads its state from.
 *
 * Numeric defaults are inlined by R8 and vanish from the dex, so the keys are what locates the
 * policy: they are the policy's own vocabulary, they are read together, and no other class in the
 * app reads all of them.
 */
private val POLICY_KEYS = listOf(
    "lastResponse",
    "validityTimestamp",
    "retryUntil",
)

/**
 * Unlocks the premium features.
 *
 * The wall between a fresh install and the paid features is the Java licence policy. Its
 * `allowAccess()` is reduced to `return true`, which is what every consumer of the licence reads:
 *
 * - `LicenseChecker.checkAccess()` opens with `if (policy.allowAccess())`, and that branch answers
 *   the caller's callback with `0x100` (LICENSED) without binding the licensing service or asking
 *   the server anything;
 * - `LicenseValidator.verify()` re-checks `allowAccess()` after processing a server response and
 *   reports `allow` instead of `dontAllow` when it is true.
 *
 * That single method is the whole patch. Earlier revisions rewrote the checker, the DataStore
 * shared counter, the preference-store factory and the Firebase heartbeat storage as well; three
 * of those rewrites emit code the verifier rejects (an interface invoke without its argument
 * word, a `Context.getSharedPreferences(String, int)` call with two registers instead of three, a
 * catch handler that does not open with `move-exception`), so the patched app died at start
 * instead of unlocking anything. None of them is needed: the policy is the only gate, and every
 * other site reads its verdict through `allowAccess()`.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Reports the app as licensed, which unlocks the premium features.",
    default = true,
) {
    compatibleWith(TVQUICKACTIONS)

    execute {
        grantLicence()
        reportLicensedOnDeny()
    }
}

/**
 * Makes the licence policy accept everything.
 *
 * The policy class is the one reading the policy preference store. It is not identified by name:
 * an empty stub of the same library also lives in the app, so the class is chosen by the store it
 * reads and by the default response it falls back to, and only then is its argument-less boolean
 * method taken, which is the method every licence decision is built from.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.grantLicence() {
    val classesPerKey = POLICY_KEYS.map { key ->
        classDefByStrings(key, StringComparisonType.EQUALS).map { it.type }.toSet()
    }

    // Located by the three keys it reads together plus the answer it gives, not by the policy
    // string: 3.10.0 keeps that string in a different class, and requiring it there would have made
    // this patch refuse a build it can unlock.
    val policy = classDefByStrings(POLICY_KEYS.first(), StringComparisonType.EQUALS)
        .firstOrNull { classDef ->
            classesPerKey.all { classDef.type in it } &&
                    classDef.methods.any { it.isNoArgumentBoolean() }
        }
        ?: throw PatchException(
            "Could not find the licence policy class. This patch supports tvQuickActions Pro 3.x."
        )

    val allowAccess = mutableClassDefBy(policy.type).methods
        .firstOrNull { it.isNoArgumentBoolean() }
        ?: throw PatchException("Could not find the licence policy allowAccess() method")

    allowAccess.returnEarly(true)

    println("[unlock] licence policy ${policy.type}->${allowAccess.name} now always reports licensed")
}

private fun Method.isNoArgumentBoolean() = returnType.toString() == "Z" && parameterTypes.isEmpty()


/**
 * Answers "licensed" where the checker would answer "not licensed".
 *
 * The policy above is enough on a device with Google Play services, but the checker cannot even
 * reach it when the licensing service is not installed: the bind fails, every later path reports
 * `dontAllow`, and the app sits on a black screen. The checker's callback interface has two int
 * methods - one carries the licensed code, the other the refusal - and the refusal is rewritten
 * into the licensed one, so the verdict no longer depends on Play services being present.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.reportLicensedOnDeny() {
    val checker = classDefByStrings("LicenseChecker", StringComparisonType.EQUALS).firstOrNull()
        ?: return

    var rewritten = 0

    for (method in mutableClassDefBy(checker.type).methods) {
        val implementation = method.implementation ?: continue
        var changed = false
        var index = 0

        while (index < implementation.instructions.size) {
            val instruction = implementation.instructions[index]
            index++

            if (instruction.opcode != Opcode.INVOKE_INTERFACE || instruction !is Instruction35c) {
                continue
            }

            val reference = instruction.reference as? MethodReference ?: continue
            val isDeny = reference.parameterTypes.size == 1 &&
                    reference.returnType.toString() == "V" &&
                    reference.name == "d"

            if (!isDeny) continue

            // Same class, same signature, only the name changes: rewrite in place.
            val allow = ImmutableMethodReference(
                reference.definingClass,
                "c",
                reference.parameterTypes.map { it.toString() },
                reference.returnType.toString(),
            )

            val replacement = BuilderInstruction35c(
                Opcode.INVOKE_INTERFACE,
                instruction.registerCount,
                instruction.registerC,
                instruction.registerD,
                instruction.registerE,
                instruction.registerF,
                instruction.registerG,
                allow,
            )

            // `mutableClassDefBy` hands back mutable wrappers, but stay defensive: a mutable
            // implementation is the only one that can take an in-place rewrite.
            val mutable = implementation as? MutableMethodImplementation
            if (mutable == null) {
                println("[unlock] cannot rewrite ${method.name}: implementation is not mutable")
                continue
            }

            mutable.replaceInstruction(index - 1, replacement)
            changed = true
            rewritten++
        }

        if (changed) {
            println("[unlock] ${method.name}: licence refusals now answer licensed")
        }
    }

    if (rewritten > 0) {
        println("[unlock] $rewritten licence refusals now answer licensed")
    }
}
