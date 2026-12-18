/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.gbclube

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

// ============================================================================
// Estado VIP / VIP+ no lado nativo (RevenueCat), sem depender do servidor.
// ============================================================================
//
// O Dart do GB Clube decide o nível de acesso a partir dos entitlements ATIVOS que o SDK nativo
// do RevenueCat entrega (log "[RevenueCat] ======== ACCESS LEVEL ========" e
// "Retornando: FREE / VIP / VIP+"). Depois sincroniza o resultado com o Firestore
// ("Status VIP sincronizado no Firestore"). O Dart não recalcula isso: confia no mapa
// EntitlementInfos.active montado pelo SDK nativo.
//
// Em com.revenuecat.purchases.EntitlementInfos.<init>(Map, VerificationResult), o mapa
// active é derivado de all filtrando por EntitlementInfo.isActive(). Reescrevemos o construtor
// (corpo idêntico ao original, mesmas checagens de kotlin.jvm.internal.t.f) e, depois do filtro,
// injetamos entitlements sintéticos ativos para as chaves abaixo, quando ausentes.
//
// Chaves conferidas pelo Dart (unicas constantes *_ACCESS no libapp.so):
// "LIFETIME_ACCESS" (vitalicio) e "RECURRING_ACCESS" (assinatura). Provado no aparelho:
// sem elas o nivel fica FREE; com perfil vitalicio/assinatura, hasLifetime/hasRecurring
// viram true e o nivel vai a VIP/VIP+.
//
// Não apagamos nem alteramos entitlements reais: só adicionamos ausentes no mapa active.
// Ligado por padrão. Regras do repo: só usa registradores que existem no método reescrito.
// ============================================================================

private const val ENTITLEMENT_INFOS_CLASS = "Lcom/revenuecat/purchases/EntitlementInfos;"
private val SYNTHETIC_ENTITLEMENTS = listOf(
    // Unicas constantes *_ACCESS no libapp.so, conferidas por chave exata pelo Dart.
    // Provado no Poco X6 (log "[RevenueCat] hasLifetime/hasRecurring"): a entrada
    // vitalicia abaixo destravou hasLifetime e a de assinatura destravou hasRecurring
    // -> "Retornando: VIP+". Nenhum outro candidato a chave/ID mudou o nivel.
    // vitalicio: compra unica -> sem renovacao e sem expiracao
    SyntheticEntitlement("LIFETIME_ACCESS", willRenew = false, hasExpiration = false),
    // assinatura: renova e tem expiracao futura
    SyntheticEntitlement("RECURRING_ACCESS", willRenew = true, hasExpiration = true),
)

private data class SyntheticEntitlement(
    val id: String,
    val willRenew: Boolean,
    val hasExpiration: Boolean,
)

// O nivel de acesso vem das chaves de entitlement acima (LIFETIME_ACCESS/RECURRING_ACCESS),
// nao dos IDs de produtos comprados: forjar os getters de CustomerInfo (IDs, datas, mapas)
// nao mudou hasLifetime/hasRecurring em nenhuma rodada no aparelho.

// Bloco que insere, no map ativo (v2), um EntitlementInfo sintético ativo, sem expiração (vitalício),
// loja Play Store, comprado. Construtor de 15 parâmetros (+ this) em v8..v23 (invoke-direct/range).
// Regras de formato (patcher-notes §3.1): move-object/const/4/invoke-direct 35c só aceitam v0..v15,
// então v16..v23 usam formatos largos — move-object/from16 (22x), const/16 (21s), sget/new-instance
// (21c, 8 bits) e invoke-direct/range (3rc, 16 bits) para o <init> do JSONObject em v23.
// Pelo smali do construtor: identifier, periodType, latestPurchaseDate, originalPurchaseDate, store,
// productIdentifier, ownershipType e jsonObject são não-nulos (checados); os demais são nulos.
private fun syntheticEntitlementBlock(item: SyntheticEntitlement, index: Int): String {
    val skip = "gbclube_skip_entitlement_$index"
    val willRenew = if (item.willRenew) "0x1" else "0x0"
    val planId = if (item.hasExpiration) "const-string v18, \"anual\"" else "const/16 v18, 0x0"
    // Expiração ~30 dias à frente quando a entrada representa assinatura; senão null.
    val expiration = if (item.hasExpiration) {
        """
        invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
        move-result-wide v6
        const-wide v24, 2592000000L
        add-long v6, v6, v24
        new-instance v15, Ljava/util/Date;
        invoke-direct {v15, v6, v7}, Ljava/util/Date;-><init>(J)V
        """
    } else {
        "const/4 v15, 0x0"
    }
    return """
        const-string v0, "${item.id}"
        invoke-interface {v2, v0}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z
        move-result v1
        if-nez v1, :$skip

        new-instance v8, Lcom/revenuecat/purchases/EntitlementInfo;
        move-object v9, v0
        const/4 v10, 0x1
        const/4 v11, $willRenew
        sget-object v12, Lcom/revenuecat/purchases/PeriodType;->NORMAL:Lcom/revenuecat/purchases/PeriodType;
        new-instance v13, Ljava/util/Date;
        invoke-direct {v13}, Ljava/util/Date;-><init>()V
        move-object v14, v13
        $expiration
        sget-object v16, Lcom/revenuecat/purchases/Store;->PLAY_STORE:Lcom/revenuecat/purchases/Store;
        move-object/from16 v17, v0
        $planId
        const/16 v19, 0x0
        const/16 v20, 0x0
        const/16 v21, 0x0
        sget-object v22, Lcom/revenuecat/purchases/OwnershipType;->PURCHASED:Lcom/revenuecat/purchases/OwnershipType;
        new-instance v23, Lorg/json/JSONObject;
        invoke-direct/range {v23 .. v23}, Lorg/json/JSONObject;-><init>()V
        invoke-direct/range {v8 .. v23}, Lcom/revenuecat/purchases/EntitlementInfo;-><init>(Ljava/lang/String;ZZLcom/revenuecat/purchases/PeriodType;Ljava/util/Date;Ljava/util/Date;Ljava/util/Date;Lcom/revenuecat/purchases/Store;Ljava/lang/String;Ljava/lang/String;ZLjava/util/Date;Ljava/util/Date;Lcom/revenuecat/purchases/OwnershipType;Lorg/json/JSONObject;)V
        invoke-interface {v2, v0, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        invoke-interface {v4, v0, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        :$skip
    """
}

// Corpo completo do construtor (p0 = this, p1 = all, p2 = verification). O método antigo é
// substituído, por isso o smali precisa conter o corpo inteiro.
private fun constructorSmali(): String {
    val injections = SYNTHETIC_ENTITLEMENTS
        .mapIndexed { i, item -> syntheticEntitlementBlock(item, i) }
        .joinToString("\n")
    return """
        move-object/from16 v0, p1
        move-object/from16 v1, p2
        move-object/from16 v2, p0
        const-string v3, "all"
        invoke-static {v0, v3}, Lkotlin/jvm/internal/t;->f(Ljava/lang/Object;Ljava/lang/String;)V
        const-string v3, "verification"
        invoke-static {v1, v3}, Lkotlin/jvm/internal/t;->f(Ljava/lang/Object;Ljava/lang/String;)V
        invoke-direct {v2}, Ljava/lang/Object;-><init>()V
        iput-object v0, v2, Lcom/revenuecat/purchases/EntitlementInfos;->all:Ljava/util/Map;
        iput-object v1, v2, Lcom/revenuecat/purchases/EntitlementInfos;->verification:Lcom/revenuecat/purchases/VerificationResult;

        new-instance v2, Ljava/util/LinkedHashMap;
        invoke-direct {v2}, Ljava/util/LinkedHashMap;-><init>()V
        invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;
        move-result-object v3
        invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;
        move-result-object v3
        :gbclube_loop
        invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z
        move-result v0
        if-eqz v0, :gbclube_done
        invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;
        move-result-object v0
        check-cast v0, Ljava/util/Map${'$'}Entry;
        invoke-interface {v0}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
        move-result-object v1
        check-cast v1, Lcom/revenuecat/purchases/EntitlementInfo;
        invoke-virtual {v1}, Lcom/revenuecat/purchases/EntitlementInfo;->isActive()Z
        move-result v1
        if-eqz v1, :gbclube_loop
        invoke-interface {v0}, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;
        move-result-object v1
        invoke-interface {v0}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
        move-result-object v0
        invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        goto :gbclube_loop
        :gbclube_done

        move-object/from16 v5, p1
        new-instance v4, Ljava/util/LinkedHashMap;
        invoke-direct {v4, v5}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V

        $injections

        move-object/from16 v3, p0
        iput-object v2, v3, Lcom/revenuecat/purchases/EntitlementInfos;->active:Ljava/util/Map;
        iput-object v4, v3, Lcom/revenuecat/purchases/EntitlementInfos;->all:Ljava/util/Map;
        return-void
    """
}

// Mesmo helper usado pelo HyperOSDownloader: troca o construtor por um de corpo novo e
// registerCount explícito. Os parâmetros (p0..p2) ficam nos últimos registradores.
private fun MutableSet<MutableMethod>.rebuildInit(
    params: List<String>,
    registerCount: Int,
    smali: String,
) {
    val old = first { m -> m.name == "<init>" && m.parameterTypes.map { it.toString() } == params }

    val rebuilt = MutableMethod(
        ImmutableMethod(
            old.definingClass,
            old.name,
            old.parameters,
            old.returnType,
            old.accessFlags and AccessFlags.NATIVE.value.inv(),
            old.annotations,
            old.hiddenApiRestrictions,
            MutableMethodImplementation(registerCount),
        ),
    ).apply {
        addInstructionsWithLabels(0, smali)
    }

    remove(old)
    add(rebuilt)
}

@Suppress("unused")
val gbClubeUnlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks VIP/VIP+ in the app through the native RevenueCat layer (no server check, no Play Billing purchase).",
    default = true,
) {
    compatibleWith(GBCLUBE_COMPATIBILITY)

    dependsOn(gbClubeIntegrityFixPatch)

    execute {
        val entitlementInfos = mutableClassDefBy(classDefBy(ENTITLEMENT_INFOS_CLASS))

        // registerCount = 32: v0..v28 locais + p0..p2 em v29..v31. Os blocos sintéticos usam
        // v8..v23 (invoke-direct/range), dentro do limite. p0..p2 (v29..v31) não cabem em
        // instruções de 4 bits — nem em move-object (12x), só em /from16 (22x) — então o
        // corpo copia p1/p2/p0 para v0/v1/v2 com move-object/from16 logo no início.
        entitlementInfos.methods.rebuildInit(
            params = listOf("Ljava/util/Map;", "Lcom/revenuecat/purchases/VerificationResult;"),
            registerCount = 32,
            smali = constructorSmali(),
        )

        // Sem forja de CustomerInfo: VIP/VIP+ vem so das entitlements sinteticas acima.
    }
}
