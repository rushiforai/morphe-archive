package app.morphe.patches.miuicamera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.miuicamera.MiuiCameraCompatibility.MIUI_CAMERA

// ============================================================================
// Para o envio de dados de uso (OneTrack, o SDK de telemetria da Xiaomi). 6.7.000500.0.
//
// ANÚNCIOS: este app NÃO tem SDK de anúncios (sem AdMob/MSA/mimo no dex nem no manifest). O que
// existe é telemetria: com.xiaomi.onetrack (+ Crashlytics, MiPush e a permissão AD_ID do
// play-services-ads-identifier). Por isso o patch se chama "Disable analytics".
//
// OneTrack é biblioteca embarcada e NÃO está ofuscada (com.xiaomi.onetrack.OneTrack mantém o nome),
// então os fingerprints não dependem de nomes do R8.
//  - isDisable() é o interruptor global lido por 5 pontos internos do SDK (util.s, api.c, api.ax,
//    api.ba, api.au): devolver true já corta rede e fila.
//  - Os métodos de entrada track*/trackException/trackPluginEvent/trackServiceQualityEvent são todos
//    void de instância; return-void no índice 0 não precisa de registrador.
// NÃO remover do manifest o SettingUploadJobService nem o XMPushService: o app agenda/usa esses
// componentes por ComponentName e a ausência levanta exceção em tempo de execução.
// ============================================================================

private const val ONETRACK = "Lcom/xiaomi/onetrack/OneTrack;"
private const val STR = "Ljava/lang/String;"

private object OneTrackIsDisableFingerprint : Fingerprint(
    definingClass = ONETRACK,
    name = "isDisable",
    returnType = "Z",
    parameters = listOf(),
)

private object OneTrackTrackListFingerprint : Fingerprint(
    definingClass = ONETRACK,
    name = "track",
    returnType = "V",
    parameters = listOf(STR, "Ljava/util/List;", "Ljava/util/Map;"),
)

private object OneTrackTrackMapFingerprint : Fingerprint(
    definingClass = ONETRACK,
    name = "track",
    returnType = "V",
    parameters = listOf(STR, "Ljava/util/Map;"),
)

private object OneTrackTrackExceptionFingerprint : Fingerprint(
    definingClass = ONETRACK,
    name = "trackException",
    returnType = "V",
    parameters = listOf(STR, STR, STR, STR, STR, "J"),
)

private object OneTrackTrackPluginFingerprint : Fingerprint(
    definingClass = ONETRACK,
    name = "trackPluginEvent",
    returnType = "V",
    parameters = listOf(STR, STR, "Ljava/util/Map;"),
)

private object OneTrackTrackQualityFingerprint : Fingerprint(
    definingClass = ONETRACK,
    name = "trackServiceQualityEvent",
    returnType = "V",
    parameters = listOf("Lcom/xiaomi/onetrack/ServiceQualityEvent;"),
)

@Suppress("unused")
val miuiCameraDisableAnalyticsPatch = bytecodePatch(
    name = "Disable analytics",
    description = "Stops the app from sending usage data to Xiaomi.",
    default = true,
) {
    compatibleWith(MIUI_CAMERA)

    execute {
        OneTrackIsDisableFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
        listOf(
            OneTrackTrackListFingerprint,
            OneTrackTrackMapFingerprint,
            OneTrackTrackExceptionFingerprint,
            OneTrackTrackPluginFingerprint,
            OneTrackTrackQualityFingerprint,
        ).forEach { it.method.addInstructions(0, "return-void") }
    }
}
