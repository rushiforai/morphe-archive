package app.template.patches.infranote

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.INFRANOTE_COMPATIBILITY

// ── Patch strategy ───────────────────────────────────────────────────────────
//
// INFRANOTE is a B4A app. All premium features are five static String flags on
// com.infranote.main:
//
//   _var_remove_anuncios    INFRANOTE_REMOVE_ANUNCIOS
//   _var_ctb_penalidade     INFRANOTE_CTB_PENALIDADE
//   _var_etilometro         INFRANOTE_ETILOMETRO
//   _var_fichas_mbft        INFRANOTE_FICHAS_MBFT
//   _var_assinatura_mensal  INFRANOTE_ASSINATURA_MENSAL
//
// They are reloaded from the encrypted settings map at every Activity_Resume /
// Activity_Create of the screens that use them, and from packbilling on app
// start. "true" unlocks a single package; "Assinatura_Mensal" also unlocks every
// individual package because the gates are OR-ed (codigo_infracao, buscar_placas,
// comprepacote, controle, config, etilometro, codigo_municipios).
//
// Three layers:
//   1. PackBilling._initialize() → return "" immediately: no BillingClient
//      connection and no RestorePurchases resumable sub at all (main._activity_resume,
//      comprepacote Activity_Create, etilometro / incluir / codigo_infracao resumes).
//   2. The ResumableSub_RestorePurchases.resume() body is emptied defensively so
//      any other entry point that constructs the sub class directly (e.g. a
//      restored task stack) does nothing instead of clobbering the premium flags
//      with "false".
//   3. The statemanager readers — _vvvvvvvvvvvvvvvvvv1 (19 v, encrypted file) and
//      _vvvvvvvvvvvvvvvvv0 (18 v, map read used by _vvvvvvvvvvvvvvvvv7) — answer
//      "true" for the five premium keys, so every screen that re-reads them from
//      settings keeps them on without touching any other setting.
//   4. The persisted writer (_vvvvvvvvvvvvvvvvvvv3) forces p2 = "true" for the
//      five premium keys, so a purchase-sync write of "false" can never persist
//      a downgrade; every other setting keeps the incoming value.
//
// B4A keeps two near-identical method names (18 v vs 19 v); the fingerprints pin
// each exact name. All anchors were verified against INFRANOTE 3.17
// (versionCode 3170).
//
// Register budget: every patched method gets a smali prelude with two pinned
// registers: `v0` (String result) and `v1` (temp). All of the original methods
// write v0/v1 at the very top before reading them, so reusing the two slots for
// the prelude is safe. None of those methods has try blocks around index 0.
//
// No register-count manipulation, no clearBody(), no reflection — only
// addInstructions.

private val PREMIUM_KEYS = listOf(
    "VAR_REMOVE_ANUNCIOS",
    "VAR_CTB_PENALIDADE",
    "VAR_ETILOMETRO",
    "VAR_FICHAS_MBFT",
    "VAR_ASSINATURA_MENSAL",
)

// Build one prelude: for the five premium keys, answer "true" immediately.
// `_vvvvvvvvvvvvvvvvvv1(BA,key,default)` returns `default` (p2) only in its
// cold-start path, and the stored value (p0) at the end; both are bypassed by
// returning v0 from our prelude before the original body runs.
//
// Register plan (.registers 9: v0..v6 locals, p0=BA, p1=key, p2=default):
//   v1 = key literal, v0 = equals result / "true" result, v2.. untouched.
// Original code only writes v0/v1 after our block, so no live value is lost.
private fun statemanagerPremiumPrelude(): String = buildString {
    PREMIUM_KEYS.forEachIndexed { index, name ->
        val hit = "infra_premium_${index + 1}_label"
        appendLine("const-string v1, \"$name\"")
        appendLine("invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
        appendLine("move-result v0")
        appendLine("if-nez v0, :$hit")
        appendLine("const-string v0, \"true\"")
        appendLine("return-object v0")
        appendLine(":$hit")
    }
}

// Write-side prelude: when p1 is one of the five premium keys, overwrite p2
// (the value to persist) with "true" and keep going through the original write
// path (which encrypts and stores it). Every other setting keeps its value.
private fun statemanagerPremiumWritePrelude(): String = buildString {
    PREMIUM_KEYS.forEachIndexed { index, key ->
        val hit = "infra_write_hit_${index + 1}_label"
        appendLine("const-string v1, \"$key\"")
        appendLine("invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
        appendLine("move-result v0")
        appendLine("if-nez v0, :$hit")
    }
    appendLine("goto :infra_write_original_label")
    PREMIUM_KEYS.forEachIndexed { index, key ->
        appendLine(":infra_write_hit_${index + 1}_label")
    }
    appendLine("const-string p2, \"true\"")
    appendLine(":infra_write_original_label")
}

@Suppress("unused")
val infranoteUnlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all INFRANOTE premium features (remove ads, CTB/Penalidade, " +
        "Etilômetro, Fichas MBFT and the monthly subscription) without a Play Store purchase.",
    default = true,
) {
    compatibleWith(INFRANOTE_COMPATIBILITY)

    execute {
        // ── Layer 1: billing entry point ─────────────────────────────────────
        // _initialize(BA)String: return "" before the BillingClient wrapper is
        // created and before the RestorePurchases sub is entered.
        PackBillingInitializeFingerprint.method.addInstructions(
            0,
            """
                const-string v0, ""
                return-object v0
            """.trimIndent(),
        )

        // ── Layer 2: empty RestorePurchases.resume() ─────────────────────────
        // resume(BA;[Ljava/lang/Object;)V has no try table; an early return-void
        // is enough and keeps the switch(state) machinery unreachable.
        RestorePurchasesFingerprint.method.addInstructions(0, "return-void")

        // ── Layer 3: persisted encrypted-settings reader ─────────────────────
        // `if (key equals "VAR_...") return "true"` for the five premium keys,
        // otherwise continue with the original body. Both readers are patched:
        //   - _vvvvvvvvvvvvvvvvvv1 (19 v, 3 args) — encrypted reader used by
        //     comprepacote / menuprincipal / controle Activity_Create;
        //   - _vvvvvvvvvvvvvvvvv0 (18 v, 3 args) — map reader called by
        //     _vvvvvvvvvvvvvvvvv7, used by codigo_infracao, buscar_placas,
        //     codigo_municipios, controle, incluir, painelaviso, placasveiculos,
        //     restricoescnh, velocidade, menuprincipal, main.
        StatemanagerGetFingerprint.method.addInstructions(0, statemanagerPremiumPrelude())
        StatemanagerMapReadFingerprint.method.addInstructions(0, statemanagerPremiumPrelude())

        // ── Layer 4: persisted encrypted-settings writer ────────────────────
        // Force the premium values to "true" on write too, so a later process
        // start reads premium from settings_propertiesEncrypted even if the
        // billing flow it replaced would have written "false". Every other
        // setting keeps the incoming value.
        StatemanagerWriteFingerprint.method.addInstructions(0, statemanagerPremiumWritePrelude())
    }
}
