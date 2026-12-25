package app.morphe.patches.lightroom

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction

// ============================================================================
// UNLOCK PREMIUM (visível ao usuário)
// Força o estado da conta como "Premium": getAccountStatus() -> Subscription
// e os getters derivados do status REAL da conta (lidos de k0.D0().R() /
// entitlements) alinhados para a mesma semântica:
//   b() -> true  (assinatura ativa), g() -> false (nao e freemium),
//   s()/t() -> true (entitlements LR Mobile / Oz storage habilitados).
// Sem s()/t()/g(), a UI do editor mantem as ferramentas como bloqueadas e
// continua disparando o paywall mesmo com getAccountStatus forçado.
// Depende do strip do PairIP (interno) para poder rodar re-assinado.
//
// NOTE: "Recommended Presets" tab shows "Service unavailable" because
// Adobe's server detects the modified app and returns empty list.
// Morphe patches cannot strip libpairipcore.so like regular mod APKs.

@Suppress("unused")
val lightroomEnablePremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "12.0.11 ONLY (APKMirror/Play build).\nUnlocks premium features so paid tools and filters are available for free.\n\nNOTE: \"Recommended Presets\" tab shows \"Service unavailable\" & \"Generative edits (Remove tool)\" crash on save because Adobe's server detects the modified app.",
    default = true,
) {
    dependsOn(lightroomPairipStripPatch)
    dependsOn(lightroomC2paNativePatch)
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_0_11)

    execute {
        val method = this.mutableClassDefBy("Lkh/b;")?.methods?.find { it.name == "getAccountStatus" }
            ?: throw RuntimeException("Lightroom: getAccountStatus não encontrado")
        // Retornar null (estrategia antiga) quebra kh.b.j(): ele faz
        // getAccountStatus().ordinal() no switch map. O proprio mod forca
        // Subscription, que e o estado premium real do enum p2$c.
        method.replaceInstruction(
            0,
            "sget-object v0, Lcom/adobe/lrmobile/thfoundation/library/p2\$c;->Subscription:Lcom/adobe/lrmobile/thfoundation/library/p2\$c;",
        )
        method.replaceInstruction(1, "return-object v0")

        val khb = this.mutableClassDefBy("Lkh/b;")
            ?: throw RuntimeException("Lightroom: kh/b nao encontrado")

        fun forceBoolean(name: String, value: Int) {
            val m = khb.methods.firstOrNull {
                it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
            } ?: throw RuntimeException("Lightroom: kh/b->$name nao encontrado")
            m.replaceInstruction(0, "const/4 v0, 0x$value")
            m.replaceInstruction(1, "return v0")
        }

        forceBoolean("b", 1)
        forceBoolean("s", 1)
        forceBoolean("t", 1)
        forceBoolean("g", 0)

        // Desliga a assinatura CAI (Content Authenticity) na exportacao:
        // com o app reassinado, o caminho nativo de assinatura
        // (PrepareCAISigning -> adobe_context_create em libadobe_c2pa.so)
        // quebra com SIGSEGV ao salvar a foto (arquivo de 0 bytes, editor
        // fecha sem mensagem). O mod limpo usa libs nativas patcheadas para
        // declinar a assinatura; aqui forcamos shouldSign=false na fonte
        // (Lyr/d.o() le a pref CAI_SHOULD_SIGN), a exportacao sai sem
        // assinatura CAI, mesmo comportamento.
        val caiSign = this.mutableClassDefBy("Lyr/d;")
            ?.methods?.firstOrNull {
                it.name == "o" && it.returnType == "Z" && it.parameterTypes.isEmpty()
            } ?: throw RuntimeException("Lightroom: yr/d->o nao encontrado")
        caiSign.replaceInstruction(0, "const/4 v0, 0x0")
        caiSign.replaceInstruction(1, "return v0")

        // Forca auxDigest="" no construtor do CAIConfig em CRExportUtils.f
        // (JPEG): sem digest o nativo declina a assinatura CAI
        // ("leaving unsigned") e exporta normal em edicoes simples.
        // LIMITACAO: edicoes generativas (Remover) ainda disparam
        // PrepareCAISigning no nativo via ingrediente do asset e quebram
        // com SIGSEGV em libadobe_c2pa (adobe_context_create) — o mod limpo
        // usa libs nativas patcheadas/removido o libpairipcore.so, o que o
        // Morphe nao consegue substituir. Ver descricao do patch.
        val exportUtils = this.mutableClassDefBy("Lcom/adobe/lrmobile/loupe/utils/CRExportUtils;")
            ?: throw RuntimeException("Lightroom: CRExportUtils nao encontrado")
        val exportJpeg = exportUtils.methods.firstOrNull {
            it.name == "f" &&
                it.returnType == "Lcom/adobe/lrmobile/material/export/ExportResult;"
        } ?: throw RuntimeException("Lightroom: CRExportUtils->f nao encontrado")
        val impl = exportJpeg.implementation
            ?: throw RuntimeException("Lightroom: CRExportUtils->f sem implementacao")
        val initIndex = impl.instructions.indexOfFirst { insn ->
            insn is com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction &&
                insn.reference.toString().contains("CAIConfigDataClass;-><init>")
        }
        check(initIndex > 0) { "Lightroom: CAIConfig init nao encontrado em CRExportUtils->f" }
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
