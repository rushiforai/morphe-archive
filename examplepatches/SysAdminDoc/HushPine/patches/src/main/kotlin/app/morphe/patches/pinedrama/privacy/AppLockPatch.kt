/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.privacy

import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.interaction.blockauthor.sessionPlaybackBridgePatch
import app.morphe.patches.pinedrama.misc.extension.HostApplicationAttachBaseContextFingerprint
import app.morphe.patches.pinedrama.misc.extension.afterHostAttach
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.util.addInstruction
import com.android.tools.smali.dexlib2.iface.Method

private const val APP_LOCK = "Lapp/morphe/extension/pinedrama/privacy/AppLock;"

/**
 * Where the lock starts following PineDrama's screens: just past the host application's call to
 * the framework's attachBaseContext, before any activity exists. The shared extension hook
 * anchors on the same call, so a build that moved it fails there too. The method has to be the
 * application's own, so p0 is the application the callbacks are registered on.
 */
internal fun appLockInstallIndex(method: Method): Int = method.afterHostAttach("App lock")

@Suppress("unused")
val appLockPatch = bytecodePatch(
    name = "App lock",
    description = "Asks for your fingerprint, face or PIN before PineDrama opens, and again when " +
        "you come back after a time you pick, so nobody else can open it on your phone. Starts " +
        "off. Turn it on in HushPine settings > Privacy.",
) {
    category("Privacy")
    // The bridge lets the lock stop the video on screen, which plays on under the prompt.
    dependsOn(settingsPatch, sharedExtensionPatch, sessionPlaybackBridgePatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableAppLock()V",
        )
        // A range invoke, so the parameter register's number never has to fit a 4-bit operand.
        HostApplicationAttachBaseContextFingerprint.method.apply {
            addInstruction(
                appLockInstallIndex(this),
                "invoke-static/range { p0 .. p0 }, $APP_LOCK->install(Landroid/content/Context;)V",
            )
        }
    }
}
