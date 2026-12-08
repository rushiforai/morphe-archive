package app.rimixyz.patches.lollipopscreenrecorder

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_LOLLIPOP_SCREEN_RECORDER
import app.rimixyz.patches.shared.verifyTarget

/**
 * Concede o estado Pro local do Lollipop Screen Recorder 4.22.1 (185).
 *
 * O app tem um único writer do entitlement: `MainActivity.x(Z)V` grava
 * `pref_key_main_test2=z` (+ `pref_key_main_test3`=agora) e, com z=true,
 * remove a view `O0`. O único leitor confirmado é o branch
 * `cab_action_rename` em `di3.onMenuItemClick`, que exige
 * `pref_key_main_test2=true` e `pref_key_main_test3 + 2_592_000_000 >= agora`
 * (TTL de 30 dias), senão abre o `GoProDialog`. Delete/share/trim não
 * passam por esse gate.
 *
 * Nesta versão, `x` recebe o resultado do árbitro de compras
 * (`af1.e`: qualquer compra com o SKU `adv_screen_recorder_pro`) ou
 * `true` direto no sucesso da compra (`af1.c`).
 *
 * Em vez de mexer no árbitro ou fabricar compra/recibo, o patch força o
 * parâmetro de `x` para true na entrada (`const/4 p1, 0x1`, mesmo idioma
 * do setter em recoverdeletedmessages). O corpo original continua
 * executando: persiste `true` com timestamp novo (renovando o TTL) e
 * remove `O0`. Como `af1.d()` é chamado pela própria `MainActivity`,
 * o writer roda no fluxo normal do app sem depender de compra.
 *
 * Fluxo real de compra (Play Billing) permanece intacto.
 * Sem PairIP nesta build. Evidência: análise estática dos corpos descompilados.
 * Testado em aparelho real. Risco residual: em aparelho sem Play
 * Services a query de restauração pode não disparar o callback.
 */
@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro features locally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOLLIPOP_SCREEN_RECORDER)

    execute {
        verifyTarget(COMPATIBILITY_LOLLIPOP_SCREEN_RECORDER)

        // p0 = this, p1 = z (boolean). Forçar z=true: o corpo original
        // grava pref_key_main_test2=true + timestamp e remove a view O0.
        PremiumWriterFingerprint.method.addInstructions(
            0,
            "const/4 p1, 0x1",
        )
    }
}
