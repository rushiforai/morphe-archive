package app.zdrgon.patches.digitaltoprintable.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.digitaltoprintable.shared.Constants.COMPATIBILITY_DIGITAL_TO_PRINTABLE
import app.zdrgon.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Premium: unlimited note conversions and all page layouts and quick notes, with no free-use limit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DIGITAL_TO_PRINTABLE)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        IsPremiumUserFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        logger.info("Digital To Printable: isPremiumUser now always returns true.")

        IntegrityCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        logger.info("Digital To Printable: integrity check bc.b now always returns true.")

        VerifyDocOriginFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        logger.info("Digital To Printable: converter cert check verifyDocOrigin now always returns true.")

        SetPremiumStatusFingerprint.method.apply {
            val registerCount = implementation?.registerCount
                ?: throw PatchException("Digital To Printable: setPremiumStatus has no bytecode implementation.")
            val booleanRegister = registerCount - 3
            if (booleanRegister !in 0..15) {
                throw PatchException(
                    "Digital To Printable: setPremiumStatus boolean register v$booleanRegister " +
                        "does not fit a const/4."
                )
            }
            addInstructions(0, "const/4 v$booleanRegister, 0x1")
        }
        logger.info("Digital To Printable: setPremiumStatus now always writes premium.")

        CheckSubscriptionStatusFromFirebaseFingerprint.method.addInstructions(0, "return-void")
        logger.info("Digital To Printable: Firestore subscription refresh disabled (checkSubscriptionStatusFromFirebase returns immediately).")

        CheckSubscriptionExpirationFingerprint.method.addInstructions(0, "return-void")
        logger.info("Digital To Printable: subscription expiry check disabled (checkSubscriptionExpiration returns immediately).")

        RevenueCatManagerConstructorFingerprint.method.apply {
            val registerCount = implementation?.registerCount
                ?: throw PatchException("Digital To Printable: RevenueCat manager constructor has no bytecode implementation.")
            val thisRegister = registerCount - 1
            val insns = instructions.toList()
            val seedIndex = insns.indexOfFirst { insn ->
                val ref = insn.getReference<FieldReference>()
                ref != null && ref.definingClass == "Lfs2;" && ref.name == "a" && ref.type == "Z" &&
                    insn.opcode == Opcode.IPUT_BOOLEAN
            }
            if (seedIndex < 0) {
                throw PatchException("Digital To Printable: could not find the fs2.a seed write in the RevenueCat manager constructor.")
            }
            val valueRegister = (insns[seedIndex] as TwoRegisterInstruction).registerA
            addInstructions(
                seedIndex + 1,
                """
                    const/4 v$valueRegister, 0x1
                    iput-boolean v$valueRegister, v$thisRegister, Lfs2;->a:Z
                    const/4 v$valueRegister, 0x0
                """.trimIndent(),
            )
        }
        logger.info("Digital To Printable: RevenueCat entitlement flag now starts true.")

        RevenueCatCustomerInfoFingerprint.method.apply {
            val registerCount = implementation?.registerCount
                ?: throw PatchException("Digital To Printable: RevenueCat CustomerInfo handler has no bytecode implementation.")
            val thisRegister = registerCount - 2
            addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    iput-boolean v0, v$thisRegister, Lfs2;->a:Z
                    return-void
                """.trimIndent(),
            )
        }
        logger.info("Digital To Printable: RevenueCat CustomerInfo refresh can no longer clear Premium.")

        RevenueCatLogoutFingerprint.method.apply {
            val registerCount = implementation?.registerCount
                ?: throw PatchException("Digital To Printable: RevenueCat logout has no bytecode implementation.")
            val thisRegister = registerCount - 1
            val insns = instructions.toList()
            val clearIndex = insns.indexOfFirst { insn ->
                val ref = insn.getReference<FieldReference>()
                ref != null && ref.definingClass == "Lfs2;" && ref.name == "a" && ref.type == "Z" &&
                    insn.opcode == Opcode.IPUT_BOOLEAN
            }
            if (clearIndex < 0) {
                throw PatchException("Digital To Printable: could not find the fs2.a clear in RevenueCat logout.")
            }
            val valueRegister = (insns[clearIndex] as TwoRegisterInstruction).registerA
            addInstructions(
                clearIndex + 1,
                """
                    const/4 v$valueRegister, 0x1
                    iput-boolean v$valueRegister, v$thisRegister, Lfs2;->a:Z
                    const/4 v$valueRegister, 0x0
                """.trimIndent(),
            )
        }
        logger.info("Digital To Printable: RevenueCat logout can no longer clear Premium.")

        SubscriptionDataIsActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        SubscriptionDataIsCurrentlyActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        logger.info("Digital To Printable: subscription record now always reads active.")
    }
}
