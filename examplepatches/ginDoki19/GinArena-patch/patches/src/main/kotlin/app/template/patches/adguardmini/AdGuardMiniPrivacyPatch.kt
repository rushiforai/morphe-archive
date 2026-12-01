package app.template.patches.adguardmini

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants

/**
 * AdGuard Mini — analytics / crash-reporting opt-out.
 *
 * The mod applies this uniformly ("Analytics disabled", "Native Sentry code
 * removed"); here it is a separate opt-in patch. Three layers, mirroring the
 * audited mod exactly:
 *
 *   1. settings storage: CrashReportingSettingsStorage / TelemetrySettingsStorage
 *      getters always read FALSE, setters can never write TRUE
 *      (interfaces L/v and L/v0 are asserted as a guard);
 *   2. Sentry client: isEnabled() always false;
 *   3. Sentry entry points: SentryInitProvider.attachInfo and the three
 *      SentryNdk entry points become no-ops.
 *
 * Sentry class names are library names, so they survive R8 untouched. The
 * settings storages are pinned names with interface-shape guards.
 */
@Suppress("unused")
val adGuardMiniPrivacyPatch = bytecodePatch(
    name = "Disable AdGuard Mini analytics",
    description = "Forces the crash-reporting and telemetry settings off at the storage " +
        "layer and neuters the Sentry client, init provider and NDK entry points. " +
        "Optional — the unlock patch works fine without it.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_ADGUARD_MINI)

    execute {
        val falseRef = "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"

        // Guard: the settings storages must implement their settings interfaces.
        if ("LL/v;" !in CrashReportingGetter.classDef.interfaces) {
            throw PatchException("LL/w; no longer implements LL/v; (CrashReportingSettingsStorage)")
        }
        if ("LL/v0;" !in TelemetryGetter.classDef.interfaces) {
            throw PatchException("LL/w0; no longer implements LL/v0; (TelemetrySettingsStorage)")
        }

        // 1. settings storage: getter reads FALSE, setter cannot write TRUE.
        forge(CrashReportingGetter.method, ForgeEdit.ReturnNow(ForgeValue.StaticField(falseRef)))
        forge(CrashReportingSetter.method, ForgeEdit.OverwriteParam(1, ForgeValue.StaticField(falseRef)))
        forge(TelemetryGetter.method, ForgeEdit.ReturnNow(ForgeValue.StaticField(falseRef)))
        forge(TelemetrySetter.method, ForgeEdit.OverwriteParam(1, ForgeValue.StaticField(falseRef)))

        // 2. Sentry client always reports disabled.
        forge(SentryClientEnabled.method, ForgeEdit.ReturnNow(ForgeValue.Num(0)))

        // 3. Sentry entry points become no-ops.
        forge(SentryProviderAttach.method, ForgeEdit.ReturnVoid)
        forge(SentryNdkInit.method, ForgeEdit.ReturnVoid)
        forge(SentryNdkClinit.method, ForgeEdit.ReturnVoid)
        forge(SentryNdkLambda.method, ForgeEdit.ReturnVoid)
    }
}
