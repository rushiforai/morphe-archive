package app.morphe.patches.speedtest

import app.morphe.patcher.Fingerprint

// Os nomes de classe e método do Speedtest são do R8 e mudam a cada versão. Por isso os dois
// fingerprints ancoram em uma string que o app registra em log (ela não muda com o R8) e no
// formato do método, não no nome. Sem `accessFlags`: o Morphe exige igualdade exata dos modificadores.

// AdsManager (hoje `ads.e`): calcula o estado de anúncios que toda a interface lê por `AdsManager.b()`.
// Devolve 1 ("sem anúncios") se a compra, a flag local ou a config remota dizem isso, senão 2
// ("mostrar anúncios"). Só o estado 2 chama MobileAds.initialize(). Método privado `()I`, e o
// único com a string "isCoreAdsFree:Boolean".
internal object AdsStateFingerprint : Fingerprint(
    definingClass = "Lcom/ookla/speedtest/ads/",
    returnType = "I",
    parameters = listOf(),
    strings = listOf("isCoreAdsFree:Boolean"),
)

// PurchaseManager (hoje `purchase.google.H`): `isAdFree()`. Lê o token de compra e o resultado da
// verificação ("VERIFIED"). É o que decide se a interface mostra os botões de "remover anúncios".
internal object PurchaseIsAdFreeFingerprint : Fingerprint(
    definingClass = "Lcom/ookla/speedtest/purchase/google/",
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("VERIFIED"),
)

// ---------------------------------------------------------------------------------------------
// Alvos de "Disable Trackers". Estes métodos não têm nenhuma string própria, então o único
// ancoradouro é o nome ofuscado do R8 (definingClass + name), como no patch do StickerMaker.
// Isso só vale para a 7.1.6, que é a versão em que a compatibilidade está travada.
// ---------------------------------------------------------------------------------------------

// AppvestorManager (interface q9): inicia o SDK Appvestor (estatísticas/atribuição) para
// "novos usuários elegíveis" e registra o callback de ciclo de vida da Activity.
internal object AppvestorInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/ookla/mobile4/app/s9;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(),
)

// CellRebelManager (interface aa, impl ha). `a` prepara o SDK de medição de rede em segundo plano
// (recebe SpeedTestHandler, ServerManager, BGReportManager, ...); `b` assina os eventos de
// entrada e chama CellRebelSDK.init/startMeasuring.
internal object CellRebelSetupFingerprint : Fingerprint(
    definingClass = "Lcom/ookla/mobile4/app/ha;",
    name = "a",
    returnType = "V",
)

internal object CellRebelStartFingerprint : Fingerprint(
    definingClass = "Lcom/ookla/mobile4/app/ha;",
    name = "b",
    returnType = "V",
)

// Wrapper do comScore (ia). O construtor só chama d(), que assina as mudanças de consentimento
// e é quem configura e inicia o comScore Analytics (publisher 6036202).
internal object ComScoreStartFingerprint : Fingerprint(
    definingClass = "Lcom/ookla/mobile4/app/ia;",
    name = "d",
    returnType = "V",
    parameters = listOf(),
)
