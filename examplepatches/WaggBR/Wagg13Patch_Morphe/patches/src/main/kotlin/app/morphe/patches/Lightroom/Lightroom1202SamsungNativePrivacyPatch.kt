package app.morphe.patches.lightroom

import app.morphe.patcher.patch.rawResourcePatch

// ============================================================================
// PATCH INTERNO (sem nome) — Lightroom 12.1.02 SAMSUNG STORE ONLY
//
// Remove as libs nativas do Crashlytics (presentes no stock Samsung, ausentes
// no mod Galaxy Store auditado). Nenhuma lib do app tem DT_NEEDED para elas
// (conferido no stock e no mod), entao a remocao nao quebra o carregamento;
// a coleta ja esta desligada pelo manifesto (ver PrivacyManifestPatch).
// ============================================================================

private val CRASHLYTICS_LIBS = listOf(
    "libcrashlytics.so",
    "libcrashlytics-common.so",
    "libcrashlytics-handler.so",
    "libcrashlytics-trampoline.so",
)

internal val lightroom1202SamsungNativePrivacyPatch = rawResourcePatch {
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_1_02_SAMSUNG)

    execute {
        for (lib in CRASHLYTICS_LIBS) {
            val file = get("lib/arm64-v8a/$lib")
            if (file.exists() && !file.delete()) {
                throw RuntimeException("Lightroom 12.1.02 Samsung: nao foi possivel remover $lib")
            }
        }
    }
}
