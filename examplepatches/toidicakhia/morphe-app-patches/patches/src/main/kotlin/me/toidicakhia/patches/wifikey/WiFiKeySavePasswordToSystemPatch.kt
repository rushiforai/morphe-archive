package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeySavePasswordToSystemPatch = patch(
    name = "Save Wi-Fi passwords to system settings",
    description = "After a successful connection, offers Android's add-network prompt (at most once per credential every 30 days) so the Wi-Fi password is stored in the system saved-network list and can be viewed or shared from Android Settings. If the connection completes while the app is in the background, the offer waits and opens the next time the app is in the foreground. Requires Android 11+ for the system prompt; WPA2/WPA3 networks only.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeyLocalPasswordSaveFingerprint.matchSingle().method.addInstructions(
            0,
            """
            invoke-static {}, Lcom/lantern/core/WkApplication${'$'}Companion;->a()Lcom/lantern/core/WkApplication;
            move-result-object v0
            invoke-virtual {p0}, Lcom/halo/wifikey/wkcon/bean/WkWifiInfo;->getSsid()Ljava/lang/String;
            move-result-object v1
            invoke-virtual {p0}, Lcom/halo/wifikey/wkcon/bean/WkWifiInfo;->getSecurity()I
            move-result v2
            invoke-virtual {p0}, Lcom/halo/wifikey/wkcon/bean/WkWifiInfo;->resolvedSecurityType()I
            move-result v3
            invoke-static {v0, v1, p1, v2, v3}, Lme/toidicakhia/extension/wifikey/WiFiKeyPasswordSaver;->offerSystemSave(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;II)V
            """.trimIndent(),
        )
    }
}
