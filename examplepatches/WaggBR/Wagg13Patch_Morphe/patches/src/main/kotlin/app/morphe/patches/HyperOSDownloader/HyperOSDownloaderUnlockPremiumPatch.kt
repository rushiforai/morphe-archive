package app.morphe.patches.hyperosdownloader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.hyperosdownloader.HyperOSDownloaderCompatibility.HYPEROS_DOWNLOADER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

// ============================================================================
// Desbloqueia o Premium (via SDK nativo do RevenueCat)
// ============================================================================
//
// O app é Flutter: toda a lógica de "é Pro?"/paywall é compilada em Dart (libapp.so),
// fora do alcance de patch em smali. Só sobra em Java/Kotlin o SDK nativo do RevenueCat
// (purchases-android, embutido e minificado pelo R8 junto com o resto do app), que o Dart
// usa só para transporte: ele monta o objeto "CustomerInfo" com os dados vindos do
// servidor da RevenueCat e entrega pro lado Dart via platform channel. O código Dart NÃO
// recalcula nada — ele confia no que esse SDK nativo mandou.
//
// Ltc0 é a classe equivalente a "EntitlementInfos" (RevenueCat): guarda o mapa "all"
// (campo a, todos os entitlements já vistos) e deriva "active" (campo c) filtrando por
// Lsc0;->b (o isActive de cada entitlement). Reescrevemos o construtor de Ltc0 para, antes
// de montar "active": se as chaves comuns de entitlement "pro"/"premium" não existirem no
// mapa recebido do servidor, injetar uma entrada sintética com isActive=true,
// willRenew=true, loja Play Store, dono "purchased" e sem data de expiração (vitalício).
// Isso cobre tanto o padrão mais comum do RevenueCat (checar um id de entitlement
// específico) quanto checar `entitlements.active.isNotEmpty`, sem precisar reverter o
// Dart AOT para descobrir o id exato configurado no dashboard do app.
//
// AVISO: a leitura final (get:isPro, mobx) está no Dart ofuscado, então a confirmação vem do
// aparelho: em 6.1.0 (196) o app mostra "MemeOS Enhancer Pro | Ativo" em Configurações, e
// continua ativo depois de fechar e reabrir (o entitlement é injetado a cada construção de
// EntitlementInfos, inclusive com CustomerInfo vindo do cache).
// ============================================================================

private const val ENTITLEMENT_INFOS_CLASS = "Ltc0;"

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

// Constrói um Lsc0; (EntitlementInfo) sintético, vitalício e ativo, usando sempre a mesma
// chave (vX = string do identifier) como productIdentifier também, e guarda o par
// identifier->Sc0 no mapa (v0) se a chave ainda não existir.
// Bloco contíguo v10..v26 (17 registradores) exigido pelo construtor de Lsc0; via
// invoke-direct/range (16 parâmetros + receiver).
private fun syntheticEntitlementBlock(key: String, skipLabel: String) = """
    const-string v1, "$key"
    invoke-interface {v0, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z
    move-result v2
    if-nez v2, :$skipLabel

    move-object/from16 v11, v1
    const/16 v12, 0x1
    const/16 v13, 0x1
    sget-object v14, Lc92;->NORMAL:Lc92;
    new-instance v15, Ljava/util/Date;
    invoke-direct {v15}, Ljava/util/Date;-><init>()V
    move-object/from16 v16, v15
    const/16 v17, 0x0
    sget-object v18, Ls53;->PLAY_STORE:Ls53;
    move-object/from16 v19, v1
    const/16 v20, 0x0
    const/16 v21, 0x0
    const/16 v22, 0x0
    const/16 v23, 0x0
    sget-object v24, Lh32;->PURCHASED:Lh32;
    const/16 v25, 0x0
    sget-object v26, Lyn3;->NOT_REQUESTED:Lyn3;
    new-instance v10, Lsc0;
    invoke-direct/range {v10 .. v26}, Lsc0;-><init>(Ljava/lang/String;ZZLc92;Ljava/util/Date;Ljava/util/Date;Ljava/util/Date;Ls53;Ljava/lang/String;Ljava/lang/String;ZLjava/util/Date;Ljava/util/Date;Lh32;Lorg/json/JSONObject;Lyn3;)V
    invoke-interface {v0, v1, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :$skipLabel
"""

@Suppress("unused")
val hyperOSDownloaderUnlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all Pro features, including ad-free use.",
    default = true,
) {
    compatibleWith(HYPEROS_DOWNLOADER)
    dependsOn(hyperOSDownloaderDisableProtectionPatch)

    execute {
        val entitlementInfos = mutableClassDefBy(classDefBy(ENTITLEMENT_INFOS_CLASS))

        entitlementInfos.methods.rebuildInit(
            params = listOf("Ljava/util/Map;", "Lyn3;"),
            registerCount = 30, // locals v0..v26 (27) + this/p1/p2 (3)
            smali = """
                move-object/from16 v7, p0
                move-object/from16 v8, p1
                move-object/from16 v9, p2
                invoke-direct {v7}, Ljava/lang/Object;-><init>()V

                new-instance v0, Ljava/util/LinkedHashMap;
                invoke-direct {v0, v8}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V

                ${syntheticEntitlementBlock("pro", "morphe_hod_skip_pro")}
                ${syntheticEntitlementBlock("premium", "morphe_hod_skip_premium")}

                iput-object v0, v7, $ENTITLEMENT_INFOS_CLASS->a:Ljava/util/Map;
                iput-object v9, v7, $ENTITLEMENT_INFOS_CLASS->b:Lyn3;

                new-instance v3, Ljava/util/LinkedHashMap;
                invoke-direct {v3}, Ljava/util/LinkedHashMap;-><init>()V
                invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;
                move-result-object v4
                invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;
                move-result-object v4

                :morphe_hod_active_loop
                invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z
                move-result v5
                if-eqz v5, :morphe_hod_active_done
                invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v5
                check-cast v5, Ljava/util/Map${'$'}Entry;
                invoke-interface {v5}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
                move-result-object v6
                check-cast v6, Lsc0;
                iget-boolean v6, v6, Lsc0;->b:Z
                if-eqz v6, :morphe_hod_active_continue
                invoke-interface {v5}, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;
                move-result-object v6
                invoke-interface {v5}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
                move-result-object v7
                invoke-interface {v3, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                :morphe_hod_active_continue
                goto :morphe_hod_active_loop
                :morphe_hod_active_done

                move-object/from16 v7, p0
                iput-object v3, v7, $ENTITLEMENT_INFOS_CLASS->c:Ljava/util/LinkedHashMap;
                return-void
            """,
        )
    }
}
