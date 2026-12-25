package app.template.patches.daylio

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_DAYLIO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x

/**
 * Grants Daylio 1.74.0's local premium state without fabricating a purchase,
 * token, or receipt. The real Play Billing flow remains intact.
 *
 * The supplied 1.74.0 build preserves the 1.72.0 preference and callback
 * behavior but R8-renames the target classes and methods (see Fingerprints.kt).
 * The patch:
 * 1. Replaces Lny6;->y()Z, the main IS_PRO_VERSION_PURCHASED getter, with a
 *    body that writes true through Lx88;->j(Lw88;Ljava/lang/Object;)V before
 *    returning true. The target has one register; the replacement uses two
 *    (v0 = preference key, v1 = Boolean.TRUE). Prefixing is insufficient
 *    because addInstructions does not expand the register count here.
 * 2. Forces the static copy Lbz6;->n()Z to return true.
 * 3. Makes Lny6;->D(Lu64;)V (onPremiumLost) a no-op so server validation
 *    cannot revoke the local flag.
 * 4. Forces Lu47;->B()Z, the IS_PREMIUM_EXPIRED getter, to return false.
 * 5. Makes Ly02;->b()V, the premium-expired handler, a no-op.
 *
 * The additional expiration-state writes in the restore flow remain untouched;
 * the forced getter keeps that stored value from surfacing as an expired dialog.
 * Static inspection confirmed these anchors in the supplied 1.74.0 base DEX.
 * The standalone MPP passed Morphe Desktop apply and byte-identical repatch
 * checks; no on-device runtime verification has been performed.
 */
@Suppress("unused")
val unlockPremiumInDaylioPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks all premium features locally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DAYLIO)

    execute {
        check(packageMetadata.packageName == "net.daylio" &&
            packageMetadata.versionName == "1.74.0" && packageMetadata.versionCode == "297") {
            "Unsupported Daylio target: ${packageMetadata.packageName} ${packageMetadata.versionName} (${packageMetadata.versionCode}); expected net.daylio 1.74.0 (297)."
        }

        // 1. Persist the local premium flag before returning true.
        // Replace the body rather than prefixing it: the target has one
        // register, while the setter call needs two live registers. This
        // patcher does not expand registerCount when inserting instructions.
        // With registerCount=2, v0 holds the preference key and v1 (the
        // instance receiver's register) is overwritten with Boolean.TRUE.
        PremiumStatusFingerprint.method.replaceBody(
            registerCount = 2,
            smali = """
                sget-object v0, Lx88;->E:Lw88;
                sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-static {v0, v1}, Lx88;->j(Lw88;Ljava/lang/Object;)V
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // Replace each remaining body instead of prefixing an early return:
        // doing so makes repatching byte-for-byte stable rather than stacking
        // unreachable return instructions on every run.
        PremiumStatusStaticFingerprint.method.replaceBody(
            registerCount = 1,
            smali = """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        PreventPremiumRevokeFingerprint.method.replaceBody(
            registerCount = 2,
            smali = "return-void",
        )
        PremiumExpiredGetterFingerprint.method.replaceBody(
            registerCount = 1,
            smali = """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        PremiumExpiredSetterFingerprint.method.replaceBody(
            registerCount = 1,
            smali = "return-void",
        )
    }
}

/**
 * Replaces the entire method body with [smali] and the supplied [registerCount].
 * The temporary NOP initializes an immutable implementation and is removed
 * after the Smali body has been inserted.
 */
private fun MutableMethod.replaceBody(registerCount: Int, smali: String) {
    val clazz = mutableClassDefBy(definingClass)
    val replacement = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            listOf(ImmutableInstruction10x(Opcode.NOP)),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    replacement.addInstructions(0, smali)
    replacement.removeInstruction(replacement.instructions.lastIndex)
    check(clazz.methods.remove(this)) {
        "Daylio: failed to replace body of $definingClass->$name"
    }
    clazz.methods.add(replacement)
}
