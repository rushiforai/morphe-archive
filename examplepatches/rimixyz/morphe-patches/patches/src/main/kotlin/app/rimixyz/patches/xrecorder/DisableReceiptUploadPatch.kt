package app.rimixyz.patches.xrecorder

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_XRECORDER_EXPERIMENTAL
import app.rimixyz.patches.shared.verifyTarget

/**
 * EXPERIMENTAL — não testado em aparelho real.
 *
 * Redireciona o envio de token de assinatura do XRecorder 2.5.6.1 para loopback.
 * O endpoint original, lido em `s13.j()`, é:
 *   https://cast.inshot.cc/v2/subscription/token/
 *
 * Só troca a URL; não mexe no fluxo do Google Play Billing nem no estado premium
 * local (quem decide o consumo diário é `w45.b("kmgJSgyY", false)`).
 *
 * ATENÇÃO: só usar se testes provarem que o servidor remoto revoga o benefício.
 * Sem isso, este patch apenas mata telemetria de compra e pode gerar erros de rede.
 */
@Suppress("unused")
val disableReceiptUploadInXRecorderPatch = patch(
    name = "Disable receipt upload",
    description = "Experimental: blocks subscription token uploads. Server-side entitlements remain unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_XRECORDER_EXPERIMENTAL)

    execute {
        verifyTarget(COMPATIBILITY_XRECORDER_EXPERIMENTAL)

        ReceiptEndpointFingerprint.method.returnEarly("http://127.0.0.1:9/subscription/token/")
    }
}
