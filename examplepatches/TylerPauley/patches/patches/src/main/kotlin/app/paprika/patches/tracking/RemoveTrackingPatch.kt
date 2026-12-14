package app.paprika.patches.tracking

import app.morphe.patcher.patch.patch
import app.paprika.patches.shared.Constants
import app.paprika.patches.shared.IlKit

/**
 * Three separate channels leave this app:
 *
 * - Sentry: crash, ANR and session reporting. `Paprika.OnCreate` calls
 *   `SentrySdk.Init(...)` with a DSN, session tracking and ANR detection enabled, and the
 *   manifest sets `io.sentry.auto-init=false`, so neutralizing `SentrySdk.Init` is enough
 *   to keep the SDK offline; every later `CaptureException` call becomes a no-op.
 * - Paprika statistics: `Analytics.SubmitStatisticsAsync` posts the install UID, the sync
 *   e-mail, the app version and whether the account is activated to paprikaapp.com.
 * - Billing experiments: `Experiments` posts offer exposures and conversions keyed by the
 *   same install UID. `get_CountsOffers` gates the exposure and owed-offer calls, and
 *   `Flush` is the only path that sends queued reports.
 *
 * `Analytics.Log` is already an empty method in 4.0.19, so the in-app event calls are
 * dead code and nothing needs to be done for them.
 */
@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Disables Sentry reporting, the statistics upload and the billing experiment reports.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_PAPRIKA4)

    execute {
        IlKit.patchAssemblies(
            listOf(
                IlKit.replaceBody(
                    assembly = Constants.SENTRY_ASSEMBLY,
                    namespace = "Sentry",
                    type = "SentrySdk",
                    method = "Init",
                    code = IlKit.returnNull,
                ),
                IlKit.replaceBody(
                    assembly = Constants.APP_ASSEMBLY,
                    namespace = "Paprika.Shared.Utils",
                    type = "Analytics",
                    method = "SubmitStatisticsAsync",
                    code = IlKit.returnVoid,
                ),
                IlKit.replaceBody(
                    assembly = Constants.APP_ASSEMBLY,
                    namespace = "Paprika.Shared.Billing",
                    type = "Experiments",
                    method = "Flush",
                    code = IlKit.returnVoid,
                ),
                IlKit.replaceBody(
                    assembly = Constants.APP_ASSEMBLY,
                    namespace = "Paprika.Shared.Billing",
                    type = "Experiments",
                    method = "get_CountsOffers",
                    code = IlKit.returnFalse,
                ),
            ),
        )
    }
}
