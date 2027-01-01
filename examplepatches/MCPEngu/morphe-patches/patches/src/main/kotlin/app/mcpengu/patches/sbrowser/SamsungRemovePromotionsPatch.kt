package app.mcpengu.patches.sbrowser

import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

private val promotionStatusIsVisibleFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/quickaccess/ui/viewmodel/PromotionStatusLiveData;",
    name = "isVisible",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Z", "Ljava/lang/String;", "I", "J", "I")
)

private val settingsShouldShowPromotionFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/utils/SettingsUtils;",
    name = "shouldShowPromotion",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf()
)

private val settingsIsNeededToShowSetDefaultCardFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/SettingsAppbarHelper;",
    name = "isNeededToShowSetDefaultCard",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "Z",
    parameters = listOf()
)

private val tipCardNeedToShowFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/TipCardUtils;",
    name = "needToShowTipCard",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Lcom/sec/android/app/sbrowser/settings/TipCardUtils\$TipCardType;")
)

private val selfPromotionShowDialogIfNeededFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/default_browser/SelfPromotionMananger;",
    name = "showDialogIfNeeded",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z")
)

private val defaultBrowserDialogShowIfNeededFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/default_browser/DefaultBrowserDialogManager;",
    name = "showIfNeeded",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/DialogInterface\$OnClickListener;")
)

private val cloudSyncCardSetInfoToShowFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/appbar/CloudSyncCardItem;",
    name = "setInfoToShow",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf()
)

private val settingsShouldShowSamsungCloudAppBarInfoFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/utils/SettingsUtils;",
    name = "shouldShowSamsungCloudAppBarInfo",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;")
)

private val shouldShowCloudSyncSuggestionFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/suggestion_appbar/SuggestionAppBarTurnOnSyncInfo;",
    name = "shouldShowCloudSyncSuggestion",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

/**
 * Removes Samsung Browser for PC/Windows promotional banners on Quick Access and in Settings,
 * the Samsung Cloud Sync status/suggestion banners, the Set as default browser card and
 * startup/post-intro popup prompts.
 */
@Suppress("unused")
val samsungRemovePromotionsPatch = bytecodePatch(
    name = "Remove promotions and default browser prompts",
    description =
        "Removes Samsung Browser for PC/Windows promotional banners on Quick Access and in " +
            "Settings, the Samsung Cloud Sync status and suggestion banners (such as \"All of " +
            "your data is synced\"), as well as the Set as default browser card and " +
            "startup/post-intro popup prompts.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        // PromotionStatusLiveData.isVisible has regs=7, ins=7 (0 local registers), so use p1.
        promotionStatusIsVisibleFingerprint.match().method.addInstructions(
            0,
            """
                const/16 p1, 0x0
                return p1
            """.trimIndent()
        )

        settingsShouldShowPromotionFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        settingsIsNeededToShowSetDefaultCardFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        tipCardNeedToShowFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        selfPromotionShowDialogIfNeededFingerprint.match().method.addInstructions(
            0,
            "return-void"
        )

        defaultBrowserDialogShowIfNeededFingerprint.match().method.addInstructions(
            0,
            "return-void"
        )

        cloudSyncCardSetInfoToShowFingerprint.match().method.addInstructions(
            0,
            "return-void"
        )

        settingsShouldShowSamsungCloudAppBarInfoFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        shouldShowCloudSyncSuggestionFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )
    }
}
