package app.rimixyz.patches.xrecorder

import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_XRECORDER
import app.rimixyz.patches.shared.noOpVoid
import app.rimixyz.patches.shared.verifyTarget

/**
 * Congela o Firebase Remote Config do XRecorder 2.5.6.1:
 *  - `n12.k`: não agenda fetch (rcgap=3600) nem dispara o listener;
 *  - `n12.p`: não aplica o `ServerDomain` remoto em `yc`.
 *
 * Sem o fetch, `n12.o()` cai no ramo `!c` e mantém `AdCfg25` como JSONObject vazio.
 * `n12.e()` passa a devolver false para todas as flags remotas, incluindo
 * `ShowLimitedOfferAction` e `EnableShowLimitedTimeDialog`.
 *
 * Risco: experimentos A/B de paywall e a configuração de ads deixam de variar.
 */
@Suppress("unused")
val disableRemoteConfigInXRecorderPatch = patch(
    name = "Disable remote config",
    description = "Blocks Firebase Remote Config overrides for ads and the server address.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_XRECORDER)

    execute {
        verifyTarget(COMPATIBILITY_XRECORDER)

        RemoteConfigFetchFingerprint.noOpVoid()
        RemoteConfigDomainFingerprint.noOpVoid()
    }
}
