package app.template.patches.structured.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_STRUCTURED
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_STRUCTURED)

    execute {
        // 1. Firebase Analytics (and the ad ID) read as off in the bytecode, as the manifest
        //    switches would set them (no resource re-encode, rule 12). This build has no
        //    Crashlytics, Sessions or Performance; Messaging (push) is not touched.
        forceFirebaseManifestSwitches(
            app = "Structured",
            analytics = true,
            crashlytics = false,
            sessions = false,
            performance = false,
        )

        // 2. PostHog event upload: both upload methods of the HTTP client (the /batch events and
        //    the session-replay snapshots) return as if the server had accepted them, so the queue
        //    empties and nothing is sent. The flags / remote-config requests are left alone: they
        //    only read the app's feature flags and keep returning their server values.
        val batch = PostHogBatchUploadFingerprint.match()
        val uploads = mutableClassDefBy(batch.classDef.type).methods.filter {
            it.returnType == "V" && it.implementation != null &&
                it.parameterTypes.map(CharSequence::toString) == listOf(ARRAY_LIST)
        }
        if (uploads.none { it.name == batch.method.name }) {
            throw PatchException("Disable telemetry (Structured): PostHog batch upload not found in ${batch.classDef.type}")
        }
        uploads.forEach { it.returnEarly() }

        // 3. Sentry: SentryAndroid.init is the one entry both the init provider and the Application
        //    use, so the SDK stays uninitialised (static Sentry calls then hit the no-op hub; the
        //    app keeps its own crash handler). RevenueCat and the rest of the app are untouched.
        SentryAndroidInitFingerprint.method.returnEarly()
    }
}
