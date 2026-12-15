package app.zdrgon.patches.floabuzz.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.floabuzz.shared.Constants.COMPATIBILITY_FLOABUZZ
import app.zdrgon.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

@Suppress("unused")
val unlockLifetimePatch = bytecodePatch(
    name = "Unlock Lifetime",
    description = "Unlocks Floabuzz Pro Lifetime with the floating HUD, all sounds and no ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLOABUZZ)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        WalletRepositoryConstructorFingerprint.method.apply {
            val insns = instructions.toList()
            val getBooleanIndex = insns.indexOfFirst { insn ->
                val ref = insn.getReference<MethodReference>()
                ref != null &&
                    ref.definingClass == "Landroid/content/SharedPreferences;" &&
                    ref.name == "getBoolean" &&
                    ref.returnType == "Z"
            }
            if (getBooleanIndex < 0) {
                throw PatchException(
                    "Floabuzz: could not find the SharedPreferences.getBoolean read " +
                        "of is_pro_subscriber in the wallet repository constructor."
                )
            }
            val moveResultIndex = getBooleanIndex + 1
            val moveResult = insns.getOrNull(moveResultIndex)
                ?: throw PatchException(
                    "Floabuzz: the is_pro_subscriber read has no following instruction."
                )
            if (moveResult.opcode != Opcode.MOVE_RESULT) {
                throw PatchException(
                    "Floabuzz: expected a move-result right after the " +
                        "is_pro_subscriber read, found ${moveResult.opcode}."
                )
            }
            val resultRegister = (moveResult as OneRegisterInstruction).registerA
            if (resultRegister !in 0..15) {
                throw PatchException(
                    "Floabuzz: is_pro_subscriber result register v$resultRegister " +
                        "does not fit a const/4."
                )
            }
            addInstructions(
                moveResultIndex + 1,
                "const/4 v$resultRegister, 0x1",
            )
        }
        logger.info("Floabuzz: Pro state now starts as Lifetime (is_pro_subscriber is forced true when the wallet is built).")

        val setLicensedAndReturn =
            """
                sget-object v0, Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;->FULL_CHECK_OK:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                return-void
            """.trimIndent()

        InitializeLicenseCheckFingerprint.method.addInstructions(0, setLicensedAndReturn)
        logger.info("Floabuzz: PairIP license check disabled (LicenseClient.initializeLicenseCheck records FULL_CHECK_OK and returns).")

        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        logger.info("Floabuzz: PairIP license verdict handler disabled (LicenseClient.processResponse returns immediately).")

        StartPaywallActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info("Floabuzz: PairIP paywall launcher disabled (LicenseClient.startPaywallActivity returns immediately).")

        StartErrorDialogActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info("Floabuzz: PairIP error-dialog launcher disabled (LicenseClient.startErrorDialogActivity returns immediately).")
    }
}
