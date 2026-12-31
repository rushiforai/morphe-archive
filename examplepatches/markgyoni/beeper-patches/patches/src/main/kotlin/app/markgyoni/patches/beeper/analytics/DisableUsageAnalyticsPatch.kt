package app.markgyoni.patches.beeper.analytics

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.returnEarlyIfEnabled
import app.morphe.patcher.patch.bytecodePatch

private const val SETTING_KEY = "disable_usage_analytics"

@Suppress("unused")
val disableUsageAnalyticsPatch = bytecodePatch(
    name = "Disable usage analytics",
    description = "Turn off the RudderStack usage analytics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.PRIVACY,
            key = SETTING_KEY,
            title = "Disable usage analytics",
            summary = "Do not send usage data to Beeper. Crash reports are still sent. Restart Beeper after a change.",
        )

        // The app keeps a null client while the user is opted out, so it handles null.
        AnalyticsClientBuilderFingerprint.method.returnEarlyIfEnabled(
            SETTING_KEY,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // Also drop the events, in case the app gets a client in another way.
        AnalyticsSendEventFingerprint.method.returnEarlyIfEnabled(SETTING_KEY)
    }
}
