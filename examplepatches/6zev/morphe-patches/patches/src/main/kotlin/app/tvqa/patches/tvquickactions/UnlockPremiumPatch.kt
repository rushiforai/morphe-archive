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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Store the bundled Google LVL policy reads its state from.
 *
 * `r3/i` in 3.7.0, `J3/i` in 3.8.0 - the name outlives the obfuscation and identifies the policy
 * class in any build.
 */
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

    val policy = classDefByStrings(POLICY_PREFERENCES, StringComparisonType.EQUALS)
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

        val instructions = implementation.instructions.map { instruction ->
            if (instruction.opcode != Opcode.INVOKE_INTERFACE || instruction !is Instruction35c) {
                return@map instruction
            }

            val reference = instruction.reference as? MethodReference ?: return@map instruction
            val isDeny = reference.parameterTypes.size == 1 &&
                    reference.returnType.toString() == "V" &&
                    reference.name == "d"

            if (!isDeny) return@map instruction

            val allow = app.morphe.patcher.util.MethodReference(
                reference.definingClass,
                "c",
                reference.returnType.toString(),
                reference.parameterTypes.map { it.toString() },
            )

            changed = true
            rewritten++
            BuilderInstruction35c(
                Opcode.INVOKE_INTERFACE,
                instruction.registerCount,
                instruction.registerC,
                instruction.registerD,
                instruction.registerE,
                instruction.registerF,
                instruction.registerG,
                allow,
            )
        }

        if (changed) {
            method.implementation = app.morphe.patcher.util.ImmutableMethodImplementation(
                implementation.registerCount,
                instructions,
                implementation.tryBlocks,
                implementation.debugItems,
            )
        }
    }

    if (rewritten > 0) {
        println("[unlock] $rewritten licence refusals now answer licensed")
    }
}
