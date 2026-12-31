package app.yair.patches.mysudo.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.yair.patches.mysudo.shared.AppOnCreateFingerprint
import app.yair.patches.mysudo.shared.Constants.COMPATIBILITY_MYSUDO
import app.yair.patches.mysudo.shared.EXTENSION
import app.yair.patches.mysudo.shared.sharedExtensionPatch

@Suppress("unused")
val disableCrashReportsPatch = patch(
    name = "Disable crash reports",
    description = "Google's Crashlytics gets nothing from the app, and the crash report switch in Settings stays off.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYSUDO)

    dependsOn(sharedExtensionPatch)

    execute {
        SetCrashReportsFingerprint.method.addInstructions(0, "const/4 p0, 0x0")

        // Crashlytics handles this error like a phone without a connection.
        CrashlyticsRequestFingerprint.method.addInstructions(
            0,
            """
                new-instance t0, Ljava/io/IOException;
                const-string t1, "Blocked"
                invoke-direct { t0, t1 }, Ljava/io/IOException;-><init>(Ljava/lang/String;)V
                throw t0
            """,
        )

        AppOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION/CrashReports;->turnOff(Landroid/content/Context;)V",
        )
    }
}
