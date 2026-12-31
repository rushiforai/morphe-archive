package com.anime.witcher.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Fingerprint for ApplicationClass.onCreate()V
 *
 * Matches on the hardcoded OneSignal app ID string.
 */
object ApplicationClassOnCreateFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("ddb0823e-c7f4-4aec-b10b-09867ba74f38"),
    )
)

/**
 * Fingerprint for ServersActivity.openStreamActivity(String, int)V
 *
 * Matches on the method that receives the resolved stream URL and server index.
 */
object OpenStreamActivityFingerprint : Fingerprint(
    definingClass = "Lcom/anime/witcher/activites/ServersActivity;",
    name = "openStreamActivity",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I"),
)

/**
 * Fingerprint for HomeActivity.handleVersionSettings(VersionSettings)V
 *
 * Shows the update/changelog popup dialog after the remote version settings are fetched.
 */
object HandleVersionSettingsFingerprint : Fingerprint(
    definingClass = "Lcom/anime/witcher/HomeActivity;",
    name = "handleVersionSettings",
    returnType = "V",
    parameters = listOf("Lcom/anime/witcher/utils/version_settings/VersionSettings;"),
)

/**
 * Fingerprint for HomeActivity.showWhatsNewIfPending()V
 *
 * Shows the "what's new" changelog dialog on app start after an update.
 */
object HomeShowWhatsNewFingerprint : Fingerprint(
    definingClass = "Lcom/anime/witcher/HomeActivity;",
    name = "showWhatsNewIfPending",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Fingerprint for HomeActivity.showVpnAlertDialog()V
 *
 * Shows the VPN alert dialog when settings fail to load.
 */
object HomeShowVpnAlertDialogFingerprint : Fingerprint(
    definingClass = "Lcom/anime/witcher/HomeActivity;",
    name = "showVpnAlertDialog",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Fingerprint for AnimeDetailsActivity.showVpnAlertDialog()V
 *
 * Shows the same VPN alert dialog from the anime details screen.
 */
object AnimeDetailsShowVpnAlertDialogFingerprint : Fingerprint(
    definingClass = "Lcom/anime/witcher/activites/AnimeDetailsActivity;",
    name = "showVpnAlertDialog",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Fingerprint for ServersActivity.checkDNS()V
 *
 * Detects a Private DNS configuration and blocks loading the server list until it is disabled.
 */
object CheckDnsFingerprint : Fingerprint(
    definingClass = "Lcom/anime/witcher/activites/ServersActivity;",
    name = "checkDNS",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Fingerprint for AppCompatActivity.dispatchKeyEvent(KeyEvent)Z
 *
 * The entry point through which every activity-level D-pad press flows.
 */
object AppCompatActivityDispatchKeyEventFingerprint : Fingerprint(
    definingClass = "Landroidx/appcompat/app/AppCompatActivity;",
    name = "dispatchKeyEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/KeyEvent;"),
)

/**
 * Fingerprint for HomeActivity.openAppAppearanceDialog()V
 *
 * Shows the "choose appearance / server" popup on the first app open.
 */
object HomeOpenAppAppearanceDialogFingerprint : Fingerprint(
    definingClass = "Lcom/anime/witcher/HomeActivity;",
    name = "openAppAppearanceDialog",
    returnType = "V",
)


/**
 * Fingerprint for SocialSignInActivity.onCreate(Bundle)V
 *
 * End of onCreate is where the sign-in screen is fully inflated and wired.
 */
object SocialSignInOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/anime/witcher/activites/user/SocialSignInActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
