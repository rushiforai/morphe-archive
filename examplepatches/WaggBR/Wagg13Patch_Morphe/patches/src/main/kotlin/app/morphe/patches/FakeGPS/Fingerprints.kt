package app.morphe.patches.fakegps

import app.morphe.patcher.Fingerprint

// Como o app decide se o usuário é Pro (5.9.0):
//  - Preferência booleana "pref_key_latitude_2" (nome disfarçado) = "é Pro".
//    Lida por s5.n()Z (usado por exportar/importar marcadores, endereço por geocoder,
//    widget, serviço legacy) e direto pelo FakeGPSServiceV2.
//  - Campo estático MainActivity.I (boolean) = "é Pro" em memória. Quando false, o mapa
//    não deixa arrastar o marcador e mk0.l() mostra o diálogo "GoProDialog" a cada 4-8 usos.
//  - Google Play Billing: fb0.d() consulta as compras e fb0.e() grava as duas flags
//    acima conforme exista o produto "fake_gps_pro".

// s5.n(): getter da preferência. Único método () -> Z com essa string.
internal object ProPrefGetterFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("pref_key_latitude_2"),
)

// fb0.e(ArrayList, ArrayList): resultado da consulta de compras; procura "fake_gps_pro" e
// sobrescreve MainActivity.I e a preferência.
internal object ProSyncFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;"),
    strings = listOf("fake_gps_pro"),
)

// fb0.d(): dispara a consulta de compras "inapp" + "subs" (chamado em MainActivity.onResume).
internal object BillingQueryFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("inapp", "subs"),
)

// FakeGPSServiceV2.onCreate(): no fim lê "pref_key_latitude_2" direto das SharedPreferences
// (getBoolean) e guarda num campo booleano do serviço. É o único leitor que não passa por s5.n().
internal object ServiceV2OnCreateFingerprint : Fingerprint(
    definingClass = FAKEGPS_SERVICE_V2,
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)
