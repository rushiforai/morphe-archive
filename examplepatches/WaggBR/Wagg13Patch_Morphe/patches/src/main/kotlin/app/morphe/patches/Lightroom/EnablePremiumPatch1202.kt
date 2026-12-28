package app.morphe.patches.lightroom

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// UNLOCK PREMIUM (visivel ao usuario) — Lightroom 12.1.02
//
// Espelho do patch da 12.0.11 para os novos anchors:
//   Lp9;->getAccountStatus()Lg1j;  -> Lg1j;->Subscription
//   Lp9;->c()/l()/m()              -> campos d/a/b de Lh9 (entitlements), forcados true
//   Lgv9;->Y()Z                    -> pref CAI_SHOULD_SIGN, forcado false
//   CRExportUtils;->f(...)         -> auxDigest do CAIConfig forcado ""
// Os gates derivados (f/g/h/k/n) leem getAccountStatus via switch de
// ordinal, entao forcar o status basta para eles.
// ============================================================================

@Suppress("unused")
val lightroomEnablePremiumPatch1202 = bytecodePatch(
    name = "Unlock premium (Samsung Store 12.1.03)",
    description = "Samsung Galaxy Store build ONLY (12.1.03, Adobe-signed, no PairIP). Unlocks premium features so paid tools and filters are available for free.\n\nTIP: log in with your Adobe account in the app for the premium features to show.",
    default = true,
) {
    dependsOn(
        lightroom1202PairipStripPatch,
        lightroom1202SamsungPrivacyManifestPatch,
        lightroom1202SamsungNativePrivacyPatch,
    )
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_1_02_SAMSUNG)

    execute {
        val lp9 = this.mutableClassDefBy("Lp9;")
            ?: throw RuntimeException("Lightroom 12.1.02: p9 nao encontrado")

        val method = lp9.methods.find { it.name == "getAccountStatus" }
            ?: throw RuntimeException("Lightroom 12.1.02: getAccountStatus nao encontrado")
        method.replaceInstruction(
            0,
            "sget-object v0, Lg1j;->Subscription:Lg1j;",
        )
        method.replaceInstruction(1, "return-object v0")

        fun forceBoolean(name: String, value: Int) {
            val m = lp9.methods.firstOrNull {
                it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
            } ?: throw RuntimeException("Lightroom 12.1.02: p9->$name nao encontrado")
            m.replaceInstruction(0, "const/4 v0, 0x$value")
            m.replaceInstruction(1, "return v0")
        }

        // Flags de entitlement (Lh9;.a/b/d) lidas via Lp9;->l()/m()/c().
        forceBoolean("l", 1)
        forceBoolean("m", 1)
        forceBoolean("c", 1)

        // Desliga a assinatura CAI (CAI_SHOULD_SIGN) — mesmo racional da 12.0.11.
        val caiSign = this.mutableClassDefBy("Lgv9;")
            ?.methods?.firstOrNull {
                it.name == "Y" && it.returnType == "Z" && it.parameterTypes.isEmpty()
            } ?: throw RuntimeException("Lightroom 12.1.02: gv9->Y nao encontrado")
        caiSign.replaceInstruction(0, "const/4 v0, 0x0")
        caiSign.replaceInstruction(1, "return v0")

        // Forca auxDigest="" no construtor do CAIConfig em CRExportUtils.f (JPEG).
        val exportUtils = this.mutableClassDefBy("Lcom/adobe/lrmobile/loupe/utils/CRExportUtils;")
            ?: throw RuntimeException("Lightroom 12.1.02: CRExportUtils nao encontrado")
        val exportJpeg = exportUtils.methods.firstOrNull {
            it.name == "f" &&
                it.returnType == "Lcom/adobe/lrmobile/material/export/ExportResult;"
        } ?: throw RuntimeException("Lightroom 12.1.02: CRExportUtils->f nao encontrado")
        val impl = exportJpeg.implementation
            ?: throw RuntimeException("Lightroom 12.1.02: CRExportUtils->f sem implementacao")
        val initIndex = impl.instructions.indexOfFirst { insn ->
            insn is com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction &&
                insn.reference.toString().contains("CAIConfigDataClass;-><init>")
        }
        check(initIndex > 0) { "Lightroom 12.1.02: CAIConfig init nao encontrado em CRExportUtils->f" }
        val initInsn = impl.instructions[initIndex]
            as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
        val auxReg = initInsn.startRegister + initInsn.registerCount - 1
        val defIndex = (initIndex - 1 downTo 0).first { idx ->
            val insn = impl.instructions[idx]
            insn is com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction &&
                insn.registerA == auxReg
        }
        exportJpeg.replaceInstruction(defIndex, "const-string v$auxReg, \"\"")
    }
}
