package io.github.jordanwoodson.patches.kick.navigation

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.player.MainActivityCreateFingerprint
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section

@Suppress("unused")
val defaultStartupTabPatch = bytecodePatch(
    name = "Startup tab",
    description = "Opens Kick on Home, Browse or Following.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickSettingsPatch)

    execute {
        // Before the activity reads its intent. Kick's router opens an incoming kick.com/browse or
        // kick.com/following link on that tab, so the launch becomes such a link.
        MainActivityCreateFingerprint.kickMatch("MainActivity.onCreate").method.addInstructions(0,
            "invoke-static/range { p0 .. p1 }, Lio/github/jordanwoodson/extension/shared/kick/KickStartup;" +
                "->rewriteLaunch(Landroid/app/Activity;Landroid/os/Bundle;)V")
        kickSettings.add(
            ChoiceSetting(
                "default_tab",
                "Startup tab",
                "The screen Kick opens on. Following needs an account.",
                Section.INTERFACE,
                "0",
                listOf("Home" to "0", "Browse" to "1", "Following" to "2"),
            ),
        )
    }
}
