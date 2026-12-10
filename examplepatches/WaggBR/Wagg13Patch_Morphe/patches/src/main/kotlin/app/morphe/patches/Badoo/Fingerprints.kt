/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.badoo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.newInstance

// Todos os nomes abaixo são de 5.494.0 e servem só de documentação; a âncora é a string/assinatura.

// PlansTabRouter.b(Routing) — devolve o controller do carrossel de planos (Badoo Extra).
// A âncora é o nome de classe NÃO ofuscado (pacote com.badoo.mobile.ui.* preserva nome) mais a
// assinatura completa do override. Verificado no APK 5.494.0 (jadx, classes4.dex): o método é
// `public final k6x b(Routing<Configuration>)` — devolve a INTERFACE Lb/k6x;, e não a classe
// concreta Lb/j6x; (um returnType "Lb/j6x;" não casa com nada: j6x só aparece como new-instance
// no corpo). `b`, `k6x` e `j6x` são nomes R8 e podem mudar em outro build do Badoo; a classe
// PlansTabRouter e o descriptor Routing são estáveis.
internal object PlansTabRouterFingerprint : Fingerprint(
    definingClass = "Lcom/badoo/mobile/ui/ownprofiletabs/plans_tab/routing/PlansTabRouter;",
    name = "b",
    returnType = "Lb/k6x;",
    parameters = listOf("Lcom/badoo/ribs/routing/Routing;"),
)

// b.yo1.run() (lambda criado no construtor de b.bp1, o wrapper do AppsFlyer): chama
// AppsFlyerLib.init("<chave dev>", listener, appContext) e logo depois start/registra eventos.
internal object AppsFlyerInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("dmFL9uVULNMJ3PeBdM6duh"),
)

// b.s5z.a(Context, bc1): único ponto que chama SentryAndroid.init (opções, DSN, Session Replay).
// b.w91.a também tem "com.bumblebff.app" mas devolve l5z, por isso o returnType "V".
internal object SentryInitFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.bumblebff.app"),
)

// b.kpj.a(): lê a URL do Hotpanel (analytics próprio do Badoo), sufixa "?version=2.0" e cria o
// dispatcher HTTP. Com ela vazia o dispatcher nunca existe.
internal object HotpanelConfigureFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("?version=2.0"),
)

// b.zqj é o singleton do Hotpanel; Y() resolve nomes de tela ("Invalid srvScreenName=").
// O método h(gpj, tn30, Z)V da mesma classe é o funil de TODOS os eventos (g(), N0(), etc.).
internal object HotpanelCoreFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("Invalid srvScreenName="),
)

// b.vqg.d(Z)V: consentimento do Firebase Analytics. d(true) liga a coleta, busca analyticsId e
// appInstanceId e entrega ao servidor do Badoo (e(String,String)); d(false) desliga e apaga.
internal object FirebaseConsentFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("firebase_analytics_data:consent"),
)

// b.f3n.<init>: exceção "LiveRamp call not permitted by current consent". O caminho de
// recusa já existe em b.w2n.a(); o patch só o antecipa.
internal object LiveRampDeniedFingerprint : Fingerprint(
    strings = listOf("LiveRamp call not permitted by current consent"),
)

// b.ou.apply(Object): converte a configuração de anúncios do servidor (ClientAds) em
// com.magiclab.ads.SettingsUpdate (mapa tipo de anúncio -> configuração). Mapa vazio = sem anúncios.
internal object AdsSettingsMapperFingerprint : Fingerprint(
    name = "apply",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        // Ordem do bytecode: com.magiclab.ads.a (dentro do laço, índice 17) vem antes de
        // SettingsUpdate (índice 135). Os filtros casam em ordem.
        newInstance("Lcom/magiclab/ads/a;"),
        newInstance("Lcom/magiclab/ads/SettingsUpdate;"),
    ),
)

// b.zql.b(String, String): envia SERVER_CHAT_IS_WRITING (lif.v2). O ramo "sem permissão"
// (últimas 3 instruções) devolve o Completable vazio b.wm9.a.
internal object SendTypingFingerprint : Fingerprint(
    definingClass = "Lb/zql;",
    name = "b",
    returnType = "Lb/lm9;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

// b.bso.b(long, ConversationType, String) e b.bso.c(zq7, String, ConversationType$Private): enviam
// SERVER_CHAT_MESSAGE_READ (lif.y2, o recibo de leitura) e devolvem bn9 (Completable de um Single).
// SERVER_CHAT_MESSAGES_READ (lif.w2, em lote) não tem nenhum chamador nesta versão.
internal object SendReadReceiptByTimeFingerprint : Fingerprint(
    definingClass = "Lb/bso;",
    name = "b",
    returnType = "Lb/bn9;",
    parameters = listOf("J", "Lcom/bumble/models/common/config/chat/ConversationType;", "Ljava/lang/String;"),
)

internal object SendReadReceiptByMessageFingerprint : Fingerprint(
    definingClass = "Lb/bso;",
    name = "c",
    returnType = "Lb/bn9;",
    parameters = listOf(
        "Lb/zq7;",
        "Ljava/lang/String;",
        "Lcom/bumble/models/common/config/chat/ConversationType${'$'}Private;",
    ),
)

// com.badoo.mobile.model.ja.g() e o9.g(): devolvem List<st> (PromoBlocks). ja é a resposta de
// SERVER_GET_PROMO_BLOCKS (CLIENT_PROMO_BLOCKS), o9 a de SERVER_GET_NEXT_PROMO_BLOCKS.
// As duas guardam a lista em "public ArrayList a" e têm o mesmo corpo (lazy-init e return).
internal object PromoBlocksResponseFingerprint : Fingerprint(
    definingClass = "Lcom/badoo/mobile/model/ja;",
    name = "g",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object NextPromoBlocksResponseFingerprint : Fingerprint(
    definingClass = "Lcom/badoo/mobile/model/o9;",
    name = "g",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)


internal object UserCardImageFingerprint : Fingerprint(
    definingClass = "Lcom/badoo/mobile/component/usercard/UserCardComponent;",
    name = "o0",
    returnType = "V",
    parameters = listOf("Lb/kgk\$b;", "I", "Z", "Lb/bwa;"),
)

internal object DimmedPhotoCardFingerprint : Fingerprint(
    definingClass = "Lb/qsp;",
    name = "f0",
    returnType = "Lcom/badoo/mobile/commons/downloader/api/ImageRequest;",
    parameters = listOf("Lb/kgk\$b;", "Z"),
)
