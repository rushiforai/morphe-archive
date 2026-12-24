package dev.vortexnode.sbrowserx.patches.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import dev.vortexnode.sbrowserx.patches.core.sbrowserXCorePatch
import app.morphe.patcher.patch.bytecodePatch
import dev.vortexnode.sbrowserx.shared.Constants.COMPATIBILITY_SBROWSER
import dev.vortexnode.sbrowserx.shared.findMethodOrThrow
import dev.vortexnode.sbrowserx.shared.returnConstantBoolean
import dev.vortexnode.sbrowserx.shared.returnVoidEarly

private const val SA_LOGGING_CLASS =
    "Lcom/sec/android/app/sbrowser/SALoggingInitializer;"
private const val SI_LOG_CLASS =
    "Lcom/sec/android/app/sbrowser/si_log/SILog;"
private const val SMP_CONTROLLER_CLASS =
    "Lcom/sec/android/app/sbrowser/smp/SmpController;"
private const val PROMOTION_CONTROLLER_CLASS =
    "Lcom/sec/android/app/sbrowser/promotion/PromotionController;"
private const val KINDRED_FACTORY_CLASS =
    "Lcom/sec/android/app/sbrowser/kindred/KindredControllerFactory;"
private const val UPDATE_MANAGER_CLASS =
    "Lcom/sec/android/app/sbrowser/stub/UpdateManager;"
private const val BIXBY_DELEGATE_CLASS =
    "Lcom/sec/android/app/sbrowser/BixbyDelegate;"
private const val SAMSUNG_PASS_CLASS =
    "Lcom/samsung/android/authfw/pass/sdk/receiver/SamsungPassStateManager;"
private const val SEARCH_ENGINE_HELPER_CLASS =
    "Lcom/sec/android/app/sbrowser/searchengine/SettingSearchEngineHelper;"
private const val QUICKACCESS_PROMO_ADAPTER_CLASS =
    "Lcom/sec/android/app/sbrowser/quickaccess/ui/page/PromotionAdapter;"

@Suppress("unused")
val removeTelemetryAndPromotionsPatch = bytecodePatch(
    name = "Remove telemetry, promotions & updates",
    description = "Removes built-in analytics, promotional banners, shopping ads, and background update checks while keeping website notifications working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBROWSER)
    dependsOn(sbrowserXCorePatch)

    execute {
        // 1. Samsung Analytics
        findMethodOrThrow(
            classType = SA_LOGGING_CLASS,
            methodName = "initialize",
            parameterTypes = listOf("Landroid/app/Application;"),
            returnType = "V",
        ).returnVoidEarly()

        // 2. Samsung Internet Logging (SILog)
        findMethodOrThrow(
            classType = SI_LOG_CLASS,
            methodName = "initialize",
            parameterTypes = emptyList(),
            returnType = "V",
        ).returnVoidEarly()

        findMethodOrThrow(
            classType = SI_LOG_CLASS,
            methodName = "sendInternal",
            returnType = "V",
        ).returnVoidEarly()

        mutableClassDefBy(SI_LOG_CLASS)
            .methods
            .filter { it.name == "sendStatusLogInternal" && it.returnType == "V" }
            .forEach { it.returnVoidEarly() }

        // 3. Samsung Marketing Push (SMP) — keeps WebPushNotificationManager & GCM intact
        findMethodOrThrow(
            classType = SMP_CONTROLLER_CLASS,
            methodName = "initialize",
            returnType = "V",
        ).returnVoidEarly()

        // 4. Promotion Engine
        findMethodOrThrow(
            classType = PROMOTION_CONTROLLER_CLASS,
            methodName = "isSupport",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).returnConstantBoolean(false)

        // 5. Kindred / Smart Shopping / Coupons (force enabled = false -> returns EmptyKindredController)
        findMethodOrThrow(
            classType = KINDRED_FACTORY_CLASS,
            methodName = "createKindredController",
        ).addInstruction(0, "const/4 p0, 0x0")

        // 6. Galaxy Store & Play Store update checks
        findMethodOrThrow(
            classType = UPDATE_MANAGER_CLASS,
            methodName = "checkUpdate",
            parameterTypes = emptyList(),
            returnType = "V",
        ).returnVoidEarly()

        // 7. Samsung Bixby SDK cold-start initialization
        findMethodOrThrow(
            classType = BIXBY_DELEGATE_CLASS,
            methodName = "initSbixby",
            parameterTypes = listOf("Landroid/app/Application;"),
            returnType = "V",
        ).returnVoidEarly()

        // 8. Samsung Pass SDK receiver cold-start initialization
        findMethodOrThrow(
            classType = SAMSUNG_PASS_CLASS,
            methodName = "init",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "V",
        ).returnVoidEarly()

        // 9. QuickAccess "Samsung Browser for Windows" promotion banner
        findMethodOrThrow(
            classType = QUICKACCESS_PROMO_ADAPTER_CLASS,
            methodName = "getItemCount",
            parameterTypes = emptyList(),
            returnType = "I",
        ).addInstructions(
            0,
            """
                const/4 p0, 0x0
                return p0
            """.trimIndent(),
        )

        // 10. Built-in removal of Yandex, Mail.ru, Rambler & Russian search engines (no separate patch toggle)
        findMethodOrThrow(
            classType = SEARCH_ENGINE_HELPER_CLASS,
            methodName = "removePolicyRestrictedEngines",
            parameterTypes = listOf("Ljava/util/List;"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->filterBlockedSearchEngines(Ljava/util/List;)V
            """.trimIndent(),
        )

        val availMethod = findMethodOrThrow(
            classType = SEARCH_ENGINE_HELPER_CLASS,
            methodName = "getListAvailableEngines",
            parameterTypes = emptyList(),
            returnType = "Ljava/util/ArrayList;",
        )
        val availInsns = availMethod.implementation?.instructions
            ?: error("Missing instructions in getListAvailableEngines")
        availMethod.addInstructions(
            availInsns.size - 1,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->filterBlockedSearchEngines(Ljava/util/List;)V
            """.trimIndent(),
        )

        val editMethod = findMethodOrThrow(
            classType = SEARCH_ENGINE_HELPER_CLASS,
            methodName = "getEditableSearchEngineList",
            parameterTypes = emptyList(),
            returnType = "Ljava/util/List;",
        )
        val editInsns = editMethod.implementation?.instructions
            ?: error("Missing instructions in getEditableSearchEngineList")
        editMethod.addInstructions(
            editInsns.size - 1,
            """
                invoke-static {v0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->filterBlockedSearchEngines(Ljava/util/List;)V
            """.trimIndent(),
        )

        // 10b. Inject Brave, Ecosia, Kagi, Perplexity, Mojeek, MetaGer, Wikipedia & user custom search engines
        val addSearchEnginesMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/utils/SettingsUtils;",
            methodName = "getAddSearchEngineList",
            parameterTypes = emptyList(),
            returnType = "[Ljava/lang/String;",
        )
        val addSeInsns = addSearchEnginesMethod.implementation?.instructions?.toList()
            ?: error("Missing instructions in getAddSearchEngineList")
        addSeInsns.mapIndexedNotNull { idx, insn ->
            if (insn.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT) {
                idx to (insn as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
            } else null
        }.reversed().forEach { (retIdx, reg) ->
            addSearchEnginesMethod.addInstructions(
                retIdx,
                """
                    invoke-static {v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->augmentSearchEngineList([Ljava/lang/String;)[Ljava/lang/String;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }

        // 10b2. Allow Perplexity AI search engine regardless of Samsung regional policy flag
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/utils/SettingsUtils;",
            methodName = "shouldRemoveAISearchEngineAtList",
            parameterTypes = listOf("Ljava/lang/String;"),
            returnType = "Z",
        ).returnConstantBoolean(false)

        // 10c. Inject native Chinese-style Custom Search Engine row in SearchEnginePreferenceFragment
        val seResume = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/SearchEnginePreferenceFragment;",
            methodName = "onResume",
            parameterTypes = emptyList(),
            returnType = "V",
        )
        val seResumeInsns = seResume.implementation?.instructions?.toList()
            ?: error("Missing instructions in SearchEnginePreferenceFragment.onResume")
        val seResumeRet = seResumeInsns.indexOfLast { it.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
        seResume.addInstructions(
            seResumeRet,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onSearchEngineScreenResumed(Ljava/lang/Object;)V",
        )

        // 10d. Clamp EditSearchEngineFragment.onOffsetChanged bottom padding >= navBar + 120dp
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/edit_search_engine/EditSearchEngineFragment;",
            methodName = "onOffsetChanged",
            parameterTypes = listOf("Lcom/google/android/material/appbar/AppBarLayout;", "I"),
            returnType = "V",
        ).let { m ->
            val insns = m.implementation?.instructions?.toList()
                ?: error("Missing instructions in EditSearchEngineFragment.onOffsetChanged")
            var patched = false
            for (i in insns.indices) {
                val insn = insns[i]
                val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                if (ref is com.android.tools.smali.dexlib2.iface.reference.MethodReference &&
                    ref.definingClass == "Landroid/view/View;" &&
                    ref.name == "setPadding" &&
                    insn is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
                ) {
                    val rvReg = insn.registerC
                    val bottomReg = insn.registerG
                    m.addInstructions(
                        i,
                        """
                            invoke-static {v$rvReg, v$bottomReg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->fixEditSearchEngineBottomPadding(Landroid/view/View;I)I
                            move-result v$bottomReg
                        """.trimIndent(),
                    )
                    patched = true
                    break
                }
            }
            check(patched) { "Failed to patch setPadding in EditSearchEngineFragment.onOffsetChanged" }
        }

        // 11. Disable Samsung Internet activation ping (terms.internet.apps.samsung.com/activated)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/common/tnc/SIActivatedLoggingTask;",
            methodName = "onStartTask",
            parameterTypes = listOf(
                "Ljava/lang/String;",
                "Lcom/sec/android/app/sbrowser/common/model/general/GeneralCallback;",
            ),
            returnType = "V",
        ).returnVoidEarly()

        // 12. Kill residual Samsung Marketing Push background JobService (keeps WebPush intact; removed in 31.0.2.62+)
        runCatching {
            findMethodOrThrow(
                classType = "Lcom/samsung/android/sdk/smp/SmpJobService;",
                methodName = "onStartJob",
                parameterTypes = listOf("Landroid/app/job/JobParameters;"),
                returnType = "Z",
            )
        }.getOrNull()?.returnConstantBoolean(false)

        // 12b. Kill Samsung Marketing Push WorkManager scheduler (replaces SmpJobService in 31.0.2.62+)
        runCatching {
            findMethodOrThrow(
                classType = "Lcom/samsung/android/sdk/smp/SmpWorkManager;",
                methodName = "enqueueTask",
                parameterTypes = listOf(
                    "Landroid/content/Context;",
                    "Lcom/samsung/android/sdk/smp/task/STask;",
                ),
                returnType = "V",
            )
        }.getOrNull()?.returnVoidEarly()

        // 12c. Block SMP CustomContent/Nudge marketing requests safely with CustomContentResult.fail(...)
        runCatching {
            findMethodOrThrow(
                classType = "Lcom/samsung/android/sdk/smp/marketing/CustomContentManager;",
                methodName = "requestCustomContent",
                parameterTypes = listOf(
                    "Landroid/content/Context;",
                    "Lcom/samsung/android/sdk/smp/marketing/customcontent/entity/CustomContentEntity;",
                ),
                returnType = "Lcom/samsung/android/sdk/smp/marketing/customcontent/CustomContentResult;",
            )
        }.getOrNull()?.addInstructions(
            0,
            """
                const-string v0, "disabled"
                invoke-static {v0}, Lcom/samsung/android/sdk/smp/marketing/customcontent/CustomContentResult;->fail(Ljava/lang/String;)Lcom/samsung/android/sdk/smp/marketing/customcontent/CustomContentResult;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // 13. Disable remote GlobalConfig A/B & JSON fetches (config-api.internet.apps.samsung.com)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/global_config/GlobalConfigUpdateClient;",
            methodName = "updateIfNeeded",
            parameterTypes = listOf(
                "Landroid/content/Context;",
                "Lcom/sec/android/app/sbrowser/global_config/GlobalConfigDelegate;",
                "Lcom/sec/android/app/sbrowser/global_config/GlobalConfigUpdateClient${'$'}UpdateCallback;",
            ),
            returnType = "V",
        ).returnVoidEarly()

        // 14. Disable SmartTabDelete background ML model training & job scheduling
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/sbrowser_tab/smart_tab_delete/SmartTabDeleteAIModelManager;",
            methodName = "scheduleJob",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "V",
        ).returnVoidEarly()

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/sbrowser_tab/smart_tab_delete/SmartTabDeleteAIModelManager;",
            methodName = "retrain",
            parameterTypes = emptyList(),
            returnType = "V",
        ).returnVoidEarly()

        // 15. Disable Samsung DataLake cloud top-sites/categories telemetry (data-lake-api.internet.apps.samsung.com)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/search_window/model/data_lake/DataLakeTopSites;",
            methodName = "fetchCategories",
            parameterTypes = listOf("Lcom/sec/android/app/sbrowser/search_window/model/data_lake/DataLakeTopSites${'$'}Listener;"),
            returnType = "V",
        ).returnVoidEarly()

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/search_window/model/data_lake/DataLakeTopSites;",
            methodName = "fetchTopSites",
            parameterTypes = listOf(
                "Ljava/lang/String;",
                "I",
                "I",
                "Lcom/sec/android/app/sbrowser/search_window/model/data_lake/DataLakeTopSites${'$'}Listener;",
            ),
            returnType = "V",
        ).returnVoidEarly()

        // 16. Disable QuickAccess News Feed background fetches (news-cdn.internet.apps.samsung.com)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/quickaccess/ui/viewmodel/NewsFeedVisibilityLiveData;",
            methodName = "isNewsFeedSupported",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                const/4 p0, 0x0
                return p0
            """.trimIndent(),
        )

        // 17. Silence the annoying "This page was opened by <App>" snackbar while keeping Intent Blocker intact
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_activity/BackgroundCallerHandler;",
            methodName = "showSnackBar",
            parameterTypes = emptyList(),
            returnType = "V",
        ).returnVoidEarly()

        // 18. Disable Samsung "Set Quick Access as homepage" promo card in Settings app bar
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/common/suggestion_appbar/QuickAccessPromotionInfo;",
            methodName = "shouldShowQuickAccessPromotion",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                const/4 p0, 0x0
                return p0
            """.trimIndent(),
        )

        // 18b. Disable Samsung Cloud "Store your data in the cloud" / "Sign in to Samsung account" banner in Settings app bar
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/utils/SettingsUtils;",
            methodName = "shouldShowSamsungCloudAppBarInfo",
            parameterTypes = listOf("Landroid/app/Activity;"),
            returnType = "Z",
        ).returnConstantBoolean(false)

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/common/suggestion_appbar/SuggestionAppBarTurnOnSyncInfo;",
            methodName = "shouldShowCloudSyncSuggestion",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ).returnConstantBoolean(false)

        // 19. Kill residual SILogClient network uploads (sia.internet.apps.samsung.com) & SILoggingScheduler
        val siLogClientClass = "Lcom/sec/android/app/sbrowser/si_log/model/client/SILogClient;"
        val siLogSendMethod = findMethodOrThrow(
            classType = siLogClientClass,
            methodName = "send",
            returnType = "Ljava/lang/Object;",
        )
        val siLogSendBatchMethod = findMethodOrThrow(
            classType = siLogClientClass,
            methodName = "sendBatch",
            returnType = "Ljava/lang/Object;",
        )
        // Dynamically resolve obfuscated Kotlin Unit singleton (Lnc/C; on .41, Lbc/C; on .62)
        val unitFieldRef = sequenceOf(siLogSendMethod, siLogSendBatchMethod)
            .flatMap { it.implementation?.instructions?.asSequence() ?: emptySequence() }
            .filter { it.opcode == Opcode.SGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == it.type && it.name == "a" }
            ?.toString()
            ?: error("Could not resolve Kotlin Unit singleton field in $siLogClientClass")
        val earlyReturnUnit = """
            sget-object v0, $unitFieldRef
            return-object v0
        """.trimIndent()
        siLogSendMethod.addInstructions(0, earlyReturnUnit)
        siLogSendBatchMethod.addInstructions(0, earlyReturnUnit)

        val siSchedulerClass = "Lcom/sec/android/app/sbrowser/si_log/scheduler/SILoggingScheduler;"
        findMethodOrThrow(
            classType = siSchedulerClass,
            methodName = "triggerScheduledLogging",
            parameterTypes = listOf("Lcom/sec/android/app/sbrowser/common/model/si_log/SchedulerParams;"),
            returnType = "V",
        ).returnVoidEarly()
        findMethodOrThrow(
            classType = siSchedulerClass,
            methodName = "sendStatistics",
            parameterTypes = listOf("Lcom/sec/android/app/sbrowser/common/model/si_log/SchedulerParams;"),
            returnType = "V",
        ).returnVoidEarly()
        findMethodOrThrow(
            classType = siSchedulerClass,
            methodName = "sendSmartShoppingStatusLogging",
            parameterTypes = listOf("Ljava/lang/String;", "Lcom/sec/android/app/sbrowser/si_log/SILog${'$'}ResultListener;"),
            returnType = "V",
        ).returnVoidEarly()

        // 20. Disable QuickAccess#backgroundInfoUrl background fetch
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/quickaccess/model/QuickAccessBackgroundInfoClient;",
            methodName = "fetchBackgroundInfo",
            parameterTypes = listOf(
                "Lcom/sec/android/app/sbrowser/common/model/global_config/FetchBuilder;",
                "Lcom/sec/android/app/sbrowser/quickaccess/model/QuickAccessBackgroundInfoClient${'$'}RequestBackgroundInfoCallback;",
            ),
            returnType = "V",
        ).returnVoidEarly()

        // 21. Fix stock type mismatch spam ("Incorrect type to request read_highlights_aloud")
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/ArtificialIntelligenceFeatureConfigUtils;",
            methodName = "isReadArticlesAloudSupported",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ).returnConstantBoolean(true)

        // 22. Disable PrivacyPassServiceManager background service binding (com.samsung.android.privateaccesstokens)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/privacy_pass/PrivacyPassServiceManager;",
            methodName = "initialize",
            parameterTypes = emptyList(),
            returnType = "V",
        ).returnVoidEarly()

        // 23. Disable BixbyAppStateHelper per-tab/resume IPC updates
        val bixbyHelperClass = "Lcom/sec/android/app/sbrowser/common/bixby/BixbyAppStateHelper;"
        findMethodOrThrow(
            classType = bixbyHelperClass,
            methodName = "updateAppState",
            parameterTypes = listOf("Lcom/sec/android/app/sbrowser/common/model/sbrowser_tab/SBrowserTabDelegate;"),
            returnType = "V",
        ).returnVoidEarly()
        findMethodOrThrow(
            classType = bixbyHelperClass,
            methodName = "clearAppState",
            parameterTypes = emptyList(),
            returnType = "V",
        ).returnVoidEarly()

        // 24. Disable ParentalControlDataSource ContentResolver queries (com.samsung.android.app.parentalcare.provider)
        val parentalClass = "Lcom/sec/android/app/sbrowser/common/parental_control/ParentalControlDataSource;"
        findMethodOrThrow(
            classType = parentalClass,
            methodName = "isSpcEnabled",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = parentalClass,
            methodName = "hasPermission",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = parentalClass,
            methodName = "isParentalCareInstalled",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = parentalClass,
            methodName = "isMinorAccountInternational",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ).returnConstantBoolean(false)

        // 25. Disable Samsung Continuity / HandoffUtil background checks
        val handoffClass = "Lcom/sec/android/app/sbrowser/handoff/HandoffUtil;"
        findMethodOrThrow(
            classType = handoffClass,
            methodName = "isHandoffSupported",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = handoffClass,
            methodName = "isAppDataProviderSupported",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = handoffClass,
            methodName = "isContinuitySettingEnabled",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = handoffClass,
            methodName = "isWebStateHandoffSupported",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).returnConstantBoolean(false)

        // 26. Disable background Samsung Account / AccountManager queries (prevents repeated Android "Access request" prompts)
        val saUtilClass = "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountUtil;"
        findMethodOrThrow(
            classType = saUtilClass,
            methodName = "hasAccount",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = saUtilClass,
            methodName = "isSALogin",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = saUtilClass,
            methodName = "isSALoginCheckWithProvider",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = saUtilClass,
            methodName = "checkSamsungAccountProfileSupportVersion",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = saUtilClass,
            methodName = "getSamsungAccountId",
            parameterTypes = emptyList(),
            returnType = "Ljava/lang/String;",
        ).addInstructions(
            0,
            """
                const-string v0, ""
                return-object v0
            """.trimIndent(),
        )

        val internetAccountMgrClass = "Lcom/sec/android/app/sbrowser/common/account/InternetAccountManager;"
        findMethodOrThrow(
            classType = internetAccountMgrClass,
            methodName = "getSamsungAccount",
            parameterTypes = emptyList(),
            returnType = "Landroid/accounts/Account;",
        ).addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )
        findMethodOrThrow(
            classType = internetAccountMgrClass,
            methodName = "getSamsungAccountName",
            parameterTypes = emptyList(),
            returnType = "Ljava/lang/String;",
        ).addInstructions(
            0,
            """
                const-string v0, ""
                return-object v0
            """.trimIndent(),
        )

        val scloudSaUtilsClass = "Lcom/sec/android/app/sbrowser/scloud/account/SamsungAccountUtils;"
        findMethodOrThrow(
            classType = scloudSaUtilsClass,
            methodName = "checkInternetAccountAndSave",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "V",
        ).returnVoidEarly()
        findMethodOrThrow(
            classType = scloudSaUtilsClass,
            methodName = "getSamsungAccountId",
            parameterTypes = emptyList(),
            returnType = "Ljava/lang/String;",
        ).addInstructions(
            0,
            """
                const-string v0, ""
                return-object v0
            """.trimIndent(),
        )

        val saServiceClass = "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountService;"
        val saCallbackType = "Lcom/sec/android/app/sbrowser/common/account/SamsungAccountService\$SAAccessTokenCallback;"
        findMethodOrThrow(
            classType = saServiceClass,
            methodName = "startService",
            parameterTypes = listOf(saCallbackType),
            returnType = "Z",
        ).returnConstantBoolean(false)
        findMethodOrThrow(
            classType = saServiceClass,
            methodName = "getAccessToken",
            parameterTypes = listOf(saCallbackType, "Z"),
            returnType = "V",
        ).returnVoidEarly()
        findMethodOrThrow(
            classType = saServiceClass,
            methodName = "getAccessToken",
            parameterTypes = listOf(saCallbackType, "Z", "Ljava/lang/String;"),
            returnType = "V",
        ).returnVoidEarly()

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/SimStateChangedReceiver;",
            methodName = "onReceive",
            parameterTypes = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
            returnType = "V",
        ).returnVoidEarly()

        // 27. Disable KnoxPolicy B2B AccountManager provider check (com.osp.app.signin lookup)
        val knoxPolicyClasses = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.endsWith("/KnoxPolicy;") &&
                classDef.methods.any { it.name == "isAccountManagerProviderSupportedB2B" && it.returnType == "Z" }
            ) {
                knoxPolicyClasses.add(classDef.type)
            }
        }
        knoxPolicyClasses.forEach { clsType ->
            mutableClassDefBy(clsType).methods
                .filter { it.name == "isAccountManagerProviderSupportedB2B" && it.returnType == "Z" }
                .forEach { it.returnConstantBoolean(false) }
        }
    }
}
