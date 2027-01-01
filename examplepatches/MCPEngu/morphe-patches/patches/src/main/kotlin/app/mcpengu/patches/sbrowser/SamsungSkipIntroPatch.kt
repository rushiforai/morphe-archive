package app.mcpengu.patches.sbrowser

import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

private val launchHelpIntroIfNeededFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/help_intro/HelpIntroHelper;",
    name = "launchHelpIntroIfNeeded",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = listOf("Lcom/sec/android/app/sbrowser/common/model/main/MainActivityDelegate;")
)

private val helpIntroConfigOnFeatureConfigUpdatedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/model/global_config/HelpIntroConfig;",
    name = "onFeatureConfigUpdated",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

private val isHelpIntroNeededFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/help_intro/utils/HelpIntroUtil;",
    name = "isHelpIntroNeeded",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

private val isAgreementNeededFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/help_intro/utils/HelpIntroUtil;",
    name = "isAgreementNeeded",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

private const val SYNC_FLAG = "sbx_skip_intro_sync"

/**
 * Skips the Samsung Internet first-run intro (`HelpIntroActivity`: legal agreement page,
 * permission page and the feature walkthrough pages) so a fresh install opens straight to
 * the main view.
 *
 * On the first launch (empty `pref_private_help_intro` prefs), `launchHelpIntroIfNeeded`
 * records the completion state the intro writes at the end (latest policy versions, info
 * pages completed, permission page done, anti-tracking notice shown, upload done), sets a
 * `sbx_skip_intro_sync` marker and returns false without launching the intro activity or
 * hiding the main view. The first launch usually runs before the remote global config has
 * loaded, so the saved policy versions are the built-in fallbacks; the marker makes
 * `HelpIntroConfig.onFeatureConfigUpdated` refresh the saved versions once the real
 * `helpIntroVersionPp` / `helpIntroVersionTos` values arrive, so no "privacy notice
 * updated" dialog pops up on the fresh install. After that sync clears the marker, later
 * policy version updates still show their dialogs through the stock flow.
 */
@Suppress("unused")
val samsungSkipIntroPatch = bytecodePatch(
    name = "Skip first-run intro",
    description =
        "Skips the first-run intro (legal agreement and feature walkthrough pages) so the " +
            "browser opens directly to the main view on a fresh install. Marks the intro " +
            "preferences as completed; later legal version update prompts still work.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        // launchHelpIntroIfNeeded has 7 registers / 2 params: v0..v4 are locals, p0=this.
        launchHelpIntroIfNeededFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, Lcom/sec/android/app/sbrowser/help_intro/HelpIntroHelper;->mActivity:Landroid/app/Activity;
                invoke-static {v0}, Lcom/sec/android/app/sbrowser/common/utils/HelpIntroPrefUtil;->isTheFirstLaunch(Landroid/content/Context;)Z
                move-result v1
                if-eqz v1, :sbx_skip_intro_not_first
                invoke-static {v0}, Lcom/sec/android/app/sbrowser/help_intro/utils/HelpIntroUtil;->saveUpdatedVersions(Landroid/content/Context;)V
                invoke-static {v0}, Lcom/sec/android/app/sbrowser/help_intro/utils/HelpIntroUtil;->markInfoPagesCompleted(Landroid/content/Context;)V
                const/4 v1, 0x2
                invoke-static {v0, v1}, Lcom/sec/android/app/sbrowser/help_intro/utils/HelpIntroUtil;->setPermissionPageState(Landroid/content/Context;I)V
                invoke-static {v0}, Lcom/sec/android/app/sbrowser/help_intro/utils/HelpIntroUtil;->recordSatNoticeShown(Landroid/content/Context;)V
                invoke-static {v0}, Lcom/sec/android/app/sbrowser/common/utils/HelpIntroPrefUtil;->getPrivateEditor(Landroid/content/Context;)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v1
                const-string v2, "server_upload_done"
                const/4 v3, 0x1
                invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v1
                const-string v2, "$SYNC_FLAG"
                invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v1
                invoke-interface {v1}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                const/4 v0, 0x0
                return v0
                :sbx_skip_intro_not_first
                invoke-static {v0}, Lcom/sec/android/app/sbrowser/common/utils/HelpIntroPrefUtil;->getPrivatePreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                move-result-object v1
                const-string v2, "$SYNC_FLAG"
                invoke-interface {v1, v2}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :sbx_skip_intro_original
                const/4 v0, 0x0
                return v0
                :sbx_skip_intro_original
                nop
            """.trimIndent()
        )

        // HelpIntroConfig.onFeatureConfigUpdated has 3 registers / 2 params: v0 local,
        // v1=p0 (unused by the stock body), v2=p1 (Context). When the intro was auto-skipped
        // with fallback versions, refresh them from the loaded config and clear the marker.
        helpIntroConfigOnFeatureConfigUpdatedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, Lcom/sec/android/app/sbrowser/common/utils/HelpIntroPrefUtil;->getPrivatePreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                move-result-object v1
                const-string v0, "$SYNC_FLAG"
                invoke-interface {v1, v0}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :sbx_skip_intro_no_sync
                invoke-static {p1}, Lcom/sec/android/app/sbrowser/help_intro/utils/HelpIntroUtil;->saveUpdatedVersions(Landroid/content/Context;)V
                invoke-static {p1}, Lcom/sec/android/app/sbrowser/common/utils/HelpIntroPrefUtil;->getPrivateEditor(Landroid/content/Context;)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v1
                const-string v0, "$SYNC_FLAG"
                invoke-interface {v1, v0}, Landroid/content/SharedPreferences${'$'}Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v1
                invoke-interface {v1}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                :sbx_skip_intro_no_sync
                nop
            """.trimIndent()
        )

        // Nothing gates on the intro before launchHelpIntroIfNeeded runs on a cold start.
        isHelpIntroNeededFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        isAgreementNeededFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )
    }
}
