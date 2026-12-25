package app.morphe.patches.stickerly

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val SUBSCRIPTION_MODEL =
    "Lcom/snowcorp/stickerly/android/base/domain/payment/SubscriptionModel;"
private const val SUBSCRIPTION_RESPONSE =
    "Lcom/snowcorp/stickerly/android/base/data/serverapi/SubscriptionResponse;"

// Leitor do cache da assinatura (ee/u.a() na 3.43.1): lê o JSON "subscription_model" das
// SharedPreferences e devolve um SubscriptionModel. É a ÚNICA origem do estado Plus: o
// booleano (usado em ~40 lugares, inclusive nos intersticiais) e o objeto completo
// (usado pelas telas de paywall) leem os dois daqui.
// Âncoras sem nome ofuscado: tipo de retorno, a chave "subscription_model" e o campo
// estático SubscriptionModel.e (modelo vazio devolvido quando não há cache).
// Conferido na 3.43.1: exatamente 1 método bate (ff/o.b() só delega e não tem as duas
// âncoras; ff/o.c() e ve/h.a() não retornam SubscriptionModel).
internal object SubscriptionCacheReadFingerprint : Fingerprint(
    returnType = SUBSCRIPTION_MODEL,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        string("subscription_model"),
        fieldAccess(
            definingClass = SUBSCRIPTION_MODEL,
            type = SUBSCRIPTION_MODEL,
            opcode = Opcode.SGET_OBJECT,
        ),
    ),
)

// Conversor da resposta do servidor (ee/s.h(SubscriptionResponse) na 3.43.1): monta o
// SubscriptionModel que depois é gravado no cache. Conferido na 3.43.1: 1 método bate.
internal object SubscriptionResponseMapperFingerprint : Fingerprint(
    returnType = SUBSCRIPTION_MODEL,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(SUBSCRIPTION_RESPONSE),
    filters = listOf(
        methodCall(
            smali = "$SUBSCRIPTION_MODEL-><init>(ZLjava/lang/String;Ljava/util/Date;Ljava/util/Date;)V",
        ),
    ),
)

// Corpo do coroutine disparado por DaroAdLoader.load(): é o ÚNICO ponto que chama
// DaroAdLoader.loadAdOnceInternal(), e roda depois que load() já retornou (o launch despacha
// no Main). Entregar a falha aqui, e não dentro de load(), evita o callback perdido: quem
// espera o anúncio só se inscreve depois do clique terminar. Foi o sintoma observado — o
// download só concluía ao minimizar e voltar para o app (próximo resume reemitia o evento).
// A classe é um lambda de coroutine ofuscado; o encaixe usa a chamada a loadAdOnceInternal.
internal object DaroAdLoadOnceInternalCallFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Ldroom/daro/loader/DaroAdLoader;",
            name = "loadAdOnceInternal",
        ),
    ),
)

// "Seletor de anúncio" (Lld/l;->b na 3.43.1): o gate que TODO fluxo que exige
// anúncio atravessa antes de continuar (baixar figurinha, adicionar pacote, etc.). Ele escolhe
// recompensado ou intersticial, cria o loader e chama load(). É o único método que chama os
// dois <init> concretos, então o encaixe não depende do nome ofuscado da classe nem do método.
// Conferido na 3.43.1: único método com os dois construtores (wl/k só tem o recompensado).
internal object AdGateShowAdFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Ldroom/daro/loader/DaroRewardedAdLoader;",
            name = "<init>",
        ),
        methodCall(
            definingClass = "Ldroom/daro/loader/DaroInterstitialAdLoader;",
            name = "<init>",
        ),
    ),
)

// Callback de "anúncio concluído" do download de figurinha (Lqo/l0, caso 1 na 3.43.1):
// ele apenas marca u0.U = true, e quem dispara o download é o caso default de Lqo/r0,
// executado no onStart() — por isso, ao remover os anúncios, o download só acontece ao
// minimizar e voltar. O encaixe usa o event tracker (uf/c.y0, caso default) e a escrita em
// u0.U (iput-boolean), exclusivos desse callback. Na 3.40.1 eram iz/b.c + z70/t0.U; a
// re-ofuscação da 3.43.1 renomeou tudo (z70/j0 -> qo/l0, z70/t0 -> qo/u0, iz/b -> uf/c).
// Conferido na 3.43.1: qo/r0.invokeSuspend também escreve u0.U, mas é "invokeSuspend"
// (o fingerprint exige name = "invoke"), então só qo/l0.invoke casa.
internal object AdDownloadCallbackFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = "Luf/c;", name = "y0"),
        fieldAccess(
            definingClass = "Lqo/u0;",
            type = "Z",
            opcode = Opcode.IPUT_BOOLEAN,
        ),
    ),
)

// Salvamento da figurinha (Lvd/i;->invokeSuspend na 3.43.1): quando uma flag interna
// está ligada, o app cria um bitmap 512x512 de fundo branco, desenha a figurinha e cola por cima
// o logo "logo_watermark_sticker". É a ÚNICA marca d'água do app feita nesse fluxo.
// A classe é ofuscada e o método é um invokeSuspend genérico, então o encaixe se ancora nas
// chamadas de Bitmap/Canvas que só esse método faz juntas (conferido na 3.43.1: 1 método;
// as/d tem decodeFile/drawColor/translate mas em métodos separados, não num invokeSuspend).
// Os filtros casam em ordem de programa; a ordem real no método é drawColor -> decodeFile -> translate.
internal object StickerWatermarkSaveFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/graphics/Canvas;",
            name = "drawColor",
        ),
        methodCall(
            definingClass = "Landroid/graphics/BitmapFactory;",
            name = "decodeFile",
        ),
        methodCall(
            definingClass = "Landroid/graphics/Canvas;",
            name = "translate",
        ),
    ),
)
