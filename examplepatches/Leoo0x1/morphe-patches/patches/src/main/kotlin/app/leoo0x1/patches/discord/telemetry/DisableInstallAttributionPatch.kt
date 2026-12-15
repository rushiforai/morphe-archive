package app.leoo0x1.patches.discord.telemetry

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.leoo0x1.patches.discord.shared.mutableMethod
import app.leoo0x1.patches.discord.shared.stubVoid
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * AppsFlyer is initialised with a hard-coded dev key, collects the install referrer,
 * the advertising ID and the FCM token, and reports installs, opens and uninstalls.
 *
 * `DeepLinks.init` is the only place AppsFlyer is started. OS deep links keep working,
 * because they are delivered by `MainActivity` intent filters, not by AppsFlyer.
 *
 * The Play Install Referrer is collected next to it and is resolved with an empty
 * string instead.
 */
@Suppress("unused")
val disableInstallAttributionPatch = patch(
    name = "Disable install attribution",
    description = "Stops Discord from initialising AppsFlyer and from collecting the Google " +
        "Play install referrer, so installs are no longer attributed and no advertising " +
        "or FCM identifiers leave the device. Regular discord.com and discord:// links " +
        "still open the app."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        // AppsFlyer init()/start(): both happen in DeepLinks.init().
        mutableMethod(
            "Lcom/discord/deep_link/DeepLinks;",
            "init",
            "Landroid/content/Context;"
        ).stubVoid()

        // InstallReferrerModule.get(Promise): resolve with an empty string immediately.
        val get = mutableMethod(
            "Lcom/discord/analytics/InstallReferrerModule;",
            "get",
            "Lcom/facebook/react/bridge/Promise;"
        )

        get.addInstructions(
            0,
            """
                const-string v0, ""
                invoke-interface {p1, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """
        )
    }
}
