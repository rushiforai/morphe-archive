/*
 * Esconde as mensagens de "atualização de fontes" da tela inicial do Morphe Manager.
 *
 * Toda vez que o app abre, ele atualiza as fontes de patches e mostra um card de progresso e outro
 * de resultado ("Atualização de fontes concluída"). Esses cards são do tipo "passing": só informam
 * que algo está acontecendo e não pedem nenhuma ação.
 *
 * Em vez de apagar o card do código visual (o que quebra o layout do Compose), o patch faz a lista
 * de avisos tratar esse tipo de alerta como "já adiado". Assim ele some por inteiro: não ocupa
 * espaço, não conta no "+N" e não aparece no sino. Os demais avisos continuam como estão.
 */

package app.morphe.patches.morphemanager

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

private const val HOME_ALERT = "Lapp/morphe/manager/ui/screen/home/HomeAlert;"

/**
 * `HomeAlerts.isSnoozed(HomeAlert)`: diz se um aviso foi adiado pelo usuário. Achado pelo que faz:
 * recebe um HomeAlert, devolve boolean e consulta `getSnoozable` (o nome do método tem um sufixo
 * do módulo que o compilador acrescenta).
 */
internal object HomeAlertIsSnoozedFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/manager/ui/screen/home/HomeAlerts;",
    returnType = "Z",
    parameters = listOf(HOME_ALERT),
    custom = { method, _ -> method.callsMethod("getSnoozable") },
)

@Suppress("unused")
val hideSourcesUpdateNoticePatch = bytecodePatch(
    name = "Hide sources update notice",
    description = "Hides the \"updating sources\" and \"sources updated\" messages shown on the home screen.",
    default = true,
) {
    compatibleWith(MORPHE_MANAGER_COMPATIBILITY)

    execute {
        val method = HomeAlertIsSnoozedFingerprint.method
        // O trecho usa v0: o método precisa ter exatamente 1 registrador local livre.
        method.requireRegisterCount(3)

        // Se o aviso for do tipo "passing" (progresso/resultado), responde "adiado" (true) e sai.
        // Qualquer outro aviso segue para a lógica original, que continua intacta.
        method.addInstructionsWithLabels(
            0,
            """
            invoke-virtual { p1 }, $HOME_ALERT->getPassing()Z
            move-result v0
            if-eqz v0, :hide_notice_original
            const/4 v0, 0x1
            return v0
            """.trimIndent(),
            ExternalLabel("hide_notice_original", method.getInstruction(0)),
        )
    }
}
