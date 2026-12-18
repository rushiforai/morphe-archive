package app.morphe.patches.miuicamera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.miuicamera.MiuiCameraCompatibility.MIUI_CAMERA

// ============================================================================
// Liga os interruptores escondidos da câmera. Versão 6.7.000500.0.
//
// A câmera lê flags de "laboratório" por Vr.g.c(chave, padrão) (propriedade de sistema por
// reflexão; ver MiuiCameraPortToOtherPhonesPatch). Nenhuma depende de sensor/HAL da Xiaomi:
//   camera.lab.options                  -> Va.c.A  : CameraPreferenceActivity mostra a página extra
//                                          "Advanced" (CameraAdvancePreferenceFragment) e um toast.
//   camera.polaroid.mode.enabled        -> Va.c.P  : v2.S (modo Polaroid) deixa de ficar desligado.
//   camera.photo.manually.focus.enabled -> Va.c.L  : x6.q.k(): foco manual na foto.
// Como no patch "Run on any phone", só o valor PADRÃO do 2º parâmetro de Vr.g.c é trocado; uma
// propriedade real do aparelho continua mandando. Vr.g.c é static, .locals 4 (sem registrador extra).
//
// Os três mexem só em flags de interface; o que cada modo faz de fato depende das capacidades que o
// Camera2 do aparelho expõe (sem as tags xiaomi.*, parte dos modos some por conta própria).
// ============================================================================

private const val FEATURES = "Lapp/morphe/extension/miuicamera/FeatureProps;"
private const val STR = "Ljava/lang/String;"

private object UnlockPropBooleanFingerprint : Fingerprint(
    definingClass = "LVr/g;",
    name = "c",
    returnType = "Z",
    parameters = listOf(STR, "Z"),
)

@Suppress("unused")
val miuiCameraUnlockFeaturesPatch = bytecodePatch(
    name = "Unlock hidden features",
    description = "Turns on the advanced settings page and extra camera options that are hidden by default.",
    default = true,
) {
    compatibleWith(MIUI_CAMERA)
    extendWith("extensions/extension.mpe")

    execute {
        UnlockPropBooleanFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $FEATURES->bool(${STR}Z)Z
                move-result p1
            """,
        )
    }
}
