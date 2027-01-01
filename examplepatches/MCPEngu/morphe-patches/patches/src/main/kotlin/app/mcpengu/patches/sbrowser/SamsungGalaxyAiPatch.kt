package app.mcpengu.patches.sbrowser

import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21s
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil
import org.w3c.dom.Element
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

private const val SAMSUNG_AI_BRIDGE =
    "Lapp/mcpengu/extension/sbraccount/SamsungAiExternalBridge;"
private const val SAMSUNG_AI_BINDER_BRIDGE =
    "Lapp/mcpengu/extension/sbraccount/SamsungAiBinderBridge;"
private const val SAMSUNG_LANG_PACK_DOWNLOADER =
    "Lapp/mcpengu/extension/sbraccount/SamsungLangPackDownloader;"
private const val AI_SEARCH_VIEW =
    "Lcom/sec/android/app/sbrowser/artificial_intelligence/ai_search/view/"
private const val AI_SPLIT_MANAGER = "${AI_SEARCH_VIEW}AiSearchSplitViewManager;"

private val aiQueriesPackages = listOf(
    "com.samsung.android.app.sketchbook",
    "com.samsung.SMT",
    "com.samsung.android.scs",
    "com.samsung.android.visual.cloudcore",
    "com.android.settings",
    "com.samsung.android.intellivoiceservice",
    "com.samsung.android.offline.languagemodel",
)

private val aiQueriesIntentActions = listOf(
    "com.samsung.android.settings.action.LANGUAGE_PACK_SETTINGS",
    "com.samsung.android.settings.action.REQUEST_LANGUAGE_PACK_DOWNLOAD",
    "androidx.profileinstaller.action.INSTALL_PROFILE",
)

private val externalAiPermissions = listOf(
    "com.samsung.android.intellivoiceservice.permission.BIND_SUMMARIZATION_SERVICE_FOR_EXTERNAL",
    "com.samsung.android.intellivoiceservice.aitranslator.permission.BIND_TRANSLATION_FOR_EXTERNAL",
    "com.samsung.android.intellivoiceservice.ai.tts.permission.BIND_TEXT_TO_SPEECH_FOR_EXTERNAL",
    "com.samsung.android.intellivoiceservice.permission.BIND_WRITING_COMPOSER_SERVICE_FOR_EXTERNAL",
    "com.samsung.android.intellivoiceservice.permission.BIND_CORRECTION_SERVICE_FOR_EXTERNAL",
    "com.samsung.android.intellivoiceservice.permission.BIND_TONECONVERT_SERVICE_FOR_EXTERNAL",
    "com.samsung.android.intellivoiceservice.permission.BIND_SMART_REPLY_SERVICE_FOR_EXTERNAL",
    "com.samsung.sr.nmt.core.t2t.languagepack.permission.USE_LANGUAGE_PACK",
    "com.samsung.sr.nmt.core.t2t.languagepack.permission.USE_NMT_SERVICE",
)

@Suppress("unused")
internal val galaxyAiResourcesPatch = resourcePatch(
    description =
        "Adds Galaxy AI manifest permissions/queries and backfills API 35+/36+-only AI dimens/colors " +
            "for older Android versions.",
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val existingPermissions = mutableSetOf<String>()
            val permElements = document.getElementsByTagName("uses-permission")
            for (index in 0 until permElements.length) {
                val element = permElements.item(index) as Element
                if (element.hasAttribute("android:name")) {
                    existingPermissions += element.getAttribute("android:name")
                }
            }

            externalAiPermissions.forEach { permission ->
                if (permission !in existingPermissions) {
                    manifest.appendChild(document.createElement("uses-permission").apply {
                        setAttribute("android:name", permission)
                    })
                }
            }

            // Ensure Android 11+ package visibility for Drawing Assist (SketchBook),
            // Read Aloud (Samsung TTS + LanguageProvider), and SCS services.
            val queriesNodes = manifest.getElementsByTagName("queries")
            val queriesElement = if (queriesNodes.length > 0) {
                queriesNodes.item(0) as Element
            } else {
                document.createElement("queries").also { manifest.appendChild(it) }
            }
            val existingQueriesPackages = mutableSetOf<String>()
            val packageNodes = queriesElement.getElementsByTagName("package")
            for (i in 0 until packageNodes.length) {
                val pkgEl = packageNodes.item(i) as Element
                if (pkgEl.hasAttribute("android:name")) {
                    existingQueriesPackages += pkgEl.getAttribute("android:name")
                }
            }
            aiQueriesPackages.forEach { pkg ->
                if (pkg !in existingQueriesPackages) {
                    queriesElement.appendChild(document.createElement("package").apply {
                        setAttribute("android:name", pkg)
                    })
                }
            }
            val existingQueriesIntentActions = mutableSetOf<String>()
            val intentNodes = queriesElement.getElementsByTagName("intent")
            for (i in 0 until intentNodes.length) {
                val intentEl = intentNodes.item(i) as Element
                val actionNodes = intentEl.getElementsByTagName("action")
                for (j in 0 until actionNodes.length) {
                    val actionEl = actionNodes.item(j) as Element
                    if (actionEl.hasAttribute("android:name")) {
                        existingQueriesIntentActions += actionEl.getAttribute("android:name")
                    }
                }
            }
            aiQueriesIntentActions.forEach { actionName ->
                if (actionName !in existingQueriesIntentActions) {
                    queriesElement.appendChild(document.createElement("intent").apply {
                        appendChild(document.createElement("action").apply {
                            setAttribute("android:name", actionName)
                        })
                    })
                }
            }
        }

        val xmlFactory = DocumentBuilderFactory.newInstance().apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
            isXIncludeAware = false
            isExpandEntityReferences = false
        }

        fun backfillDefaultResources(sourcePaths: List<String>, targetPath: String, tagName: String) {
            val collected = LinkedHashMap<String, String>()
            val builder = xmlFactory.newDocumentBuilder()
            for (srcPath in sourcePaths) {
                val srcFile = get(srcPath, copy = false)
                if (!srcFile.exists()) continue
                val srcDoc = builder.parse(srcFile)
                val children = srcDoc.documentElement.childNodes
                for (i in 0 until children.length) {
                    val el = children.item(i) as? Element ?: continue
                    val matches = el.tagName == tagName ||
                        (el.tagName == "item" && el.getAttribute("type") == tagName)
                    if (!matches) continue
                    val name = el.getAttribute("name")
                    if (name.isNullOrEmpty() || name in collected) continue
                    collected[name] = el.textContent.trim()
                }
            }
            if (collected.isEmpty()) return

            var added = 0
            document(targetPath).use { targetDoc ->
                val existing = HashSet<String>()
                val children = targetDoc.documentElement.childNodes
                for (i in 0 until children.length) {
                    val el = children.item(i) as? Element ?: continue
                    val matches = el.tagName == tagName ||
                        (el.tagName == "item" && el.getAttribute("type") == tagName)
                    if (!matches) continue
                    val name = el.getAttribute("name")
                    if (!name.isNullOrEmpty()) existing.add(name)
                }
                for ((name, value) in collected) {
                    if (name in existing) continue
                    val entry = targetDoc.createElement(tagName).apply {
                        setAttribute("name", name)
                        textContent = value
                    }
                    targetDoc.documentElement.appendChild(entry)
                    added++
                }
            }
            println("Enable Galaxy AI: backfilled $added $tagName fallback(s) into $targetPath")
        }

        backfillDefaultResources(
            listOf("res/values-v35/dimens.xml", "res/values-v36/dimens.xml"),
            "res/values/dimens.xml",
            "dimen",
        )
        backfillDefaultResources(
            listOf("res/values-v35/colors.xml", "res/values-v36/colors.xml"),
            "res/values/colors.xml",
            "color",
        )
    }
}

// --- Galaxy AI DEX Fingerprints ---

private val isUserConsentRequiredFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;",
    name = "isUserConsentRequired",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private val getWebAgentAiVersionFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/WebAgentFeatureUtils;",
    name = "getWebAgentAiVersion",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
)

private val getTranslationServiceIntentFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/base/utils/ConnectionHelper;",
    name = "getTranslationServiceIntent",
    returnType = "Landroid/content/Intent;",
    parameters = listOf(),
)

private val summarizationGetServiceIntentFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/ai/language/service/SummarizationServiceExecutor;",
    name = "getServiceIntent",
    returnType = "Landroid/content/Intent;",
    parameters = listOf(),
)

private val writingComposerGetServiceIntentFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/ai/language/service/WritingComposerServiceExecutor;",
    name = "getServiceIntent",
    returnType = "Landroid/content/Intent;",
    parameters = listOf(),
)

private val correctionGetServiceIntentFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/ai/language/service/CorrectionServiceExecutor;",
    name = "getServiceIntent",
    returnType = "Landroid/content/Intent;",
    parameters = listOf(),
)

private val toneConvertGetServiceIntentFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/ai/language/service/ToneConvertServiceExecutor;",
    name = "getServiceIntent",
    returnType = "Landroid/content/Intent;",
    parameters = listOf(),
)

private val smartReplyGetServiceIntentFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/ai/language/service/SmartReplyServiceExecutor;",
    name = "getServiceIntent",
    returnType = "Landroid/content/Intent;",
    parameters = listOf(),
)

private val neuralTranslationOnConnectedFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/ai/translation/NeuralTranslationServiceExecutor;",
    name = "onConnected",
    returnType = "V",
    parameters = listOf("Landroid/content/ComponentName;", "Landroid/os/IBinder;"),
)

private val summarizationOnConnectedFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/ai/language/service/SummarizationServiceExecutor;",
    name = "onConnected",
    returnType = "V",
    parameters = listOf("Landroid/content/ComponentName;", "Landroid/os/IBinder;"),
)

private val connectionManagerConnectFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/base/connection/ConnectionManager;",
    name = "connect",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/content/Intent;",
        "Lcom/samsung/android/sdk/scs/base/connection/InternalServiceConnectionListener;",
    ),
)

private val connectionManagerDisconnectFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/base/connection/ConnectionManager;",
    name = "disconnect",
    returnType = "V",
    parameters = listOf(),
)

private val scsFeatureCheckFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/scs/base/feature/Feature;",
    name = "checkFeature",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

private val textTranslateIsSupportFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/translate/TextTranslateManager;",
    name = "isSupport",
    returnType = "Z",
    parameters = listOf(),
)

private val aiUtilIsBrowsingAssistSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
    name = "isBrowsingAssistSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val aiUtilIsReadAloudSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
    name = "isReadAloudSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val aiUtilIsReadArticlesAloudSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
    name = "isReadArticlesAloudSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val aiUtilIsReadAloudTranslationSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
    name = "isReadAloudTranslationSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val aiUtilIsAiSearchSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
    name = "isAISearchSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val aiUtilIsDrawingAssistSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
    name = "isDrawingAssistSupported",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private val aiSearchGetDeviceInfoFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/ai_search/view/AISearchJavascriptDelegate;",
    name = "getDeviceInfo",
    returnType = "V",
    parameters = listOf(),
)

private val readAloudOnInitFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/read_aloud/model/ReadAloud;",
    name = "onInit",
    returnType = "V",
    parameters = listOf("I"),
)

private val webAssistStartConsentActivityFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/utils/WebAssistUtil;",
    name = "startConsentActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

private val browsingAssistUpdateLangPackPrefFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/browsing_assist/BrowsingAssistUtil;",
    name = "updateLanguagePackPreference",
    returnType = "V",
    parameters = listOf("Landroidx/preference/PreferenceScreen;", "Landroid/content/Context;"),
)

private val langPackManagerOpenSettingFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/translate/LangPackManager;",
    name = "openLangpackSetting",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

private val langPackManagerShowDownloadDialogFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/translate/LangPackManager;",
    name = "showDownloadLangpackDialog",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/sec/android/app/sbrowser/artificial_intelligence/translate/LangPackManager\$OnDownloadPopupCallback;",
    ),
)

private val downloadLanguageDialogOnClickFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/main_view/util/DownloadLanguageDialog;",
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/content/DialogInterface;", "I"),
)

private val aiVersionUtilGetConfigAiVersionFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/device/AiVersionUtil;",
    name = "getConfigAiVersion",
    returnType = "I",
    parameters = listOf(),
)

private val aiUtilIsNativeAiEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
    name = "isNativeAiEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private val aiUtilIsVideoSummarizeSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
    name = "isVideoSummarizeSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val deviceSettingsSetUserConsentFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;",
    name = "setUserConsent",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private val webAssistIsPreventOnlineProcessingFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/utils/WebAssistUtil;",
    name = "isPreventOnlineProcessingTurnedOn",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private val browsingAssistStartGlobalSettingsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/browsing_assist/BrowsingAssistFragment;",
    name = "startGlobalSettingsActivity",
    returnType = "V",
    parameters = listOf(),
)

private val sixStatusIsTransImgFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/extensions/SixStatus;",
    name = "isTransImg",
    returnType = "Z",
    parameters = listOf(),
)

private val sixStatusIsOneUi7StyleFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/extensions/SixStatus;",
    name = "isOneUi7Style",
    returnType = "Z",
    parameters = listOf(),
)

private val sixStatusIsEnabledTypeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/extensions/SixStatus;",
    name = "isEnabled",
    returnType = "Z",
    parameters = listOf("Lcom/sec/android/app/sbrowser/common/extensions/SixStatus\$SIX_ENABLE_TYPE;"),
)

private val deepskyRuneGetSupportTranslationFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/app/sdk/deepsky/textextraction/util/Rune;",
    name = "getSUPPORT_TRANSLATION",
    returnType = "Z",
    parameters = listOf(),
)

private val deepskyLangPackIsDownloadNeededFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/app/sdk/deepsky/textextraction/languagepack/LangPackManager;",
    name = "isLangPackDownloadNeeded",
    returnType = "Z",
    parameters = listOf("Ljava/util/List;"),
)

private val webAgentGetPromptGenerationGroupFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/WebAgentFeatureUtils;",
    name = "getPromptGenerationGroup",
    returnType = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/PromptGenerationGroup;",
    parameters = listOf("Landroid/content/Context;"),
)

private val assistantIsWebAutomationSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/SBrowserAssistantFeatureUtils;",
    name = "isWebAutomationSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val appInfoUtilsCreateAppInfoFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/common/AppInfoUtils;",
    name = "createAppInfo",
    returnType = "V",
    parameters = listOf(
        "Lcom/samsung/android/sdk/scs/ai/language/AppInfo\$RequestType;",
        "Lcom/sec/android/app/sbrowser/artificial_intelligence/common/AppInfoUtils\$AppInfoCreateCallback;",
    ),
)

private val webAssistPromptConsentAndLoginFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/utils/WebAssistUtil;",
    name = "promptUserConsentAndSamsungAccountLogin",
    returnType = "Z",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Z",
        "Lcom/sec/android/app/sbrowser/artificial_intelligence/utils/WebAssistUtil\$PromptScreenCallback;",
    ),
)

private val aiUtilIsBrowsingAssistEnabledModeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
    name = "isBrowsingAssistEnabledMode",
    returnType = "Z",
    parameters = listOf(),
)

private val webAssistIsSamsungAccountLoginFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/utils/WebAssistUtil;",
    name = "isSamsungAccountLogin",
    returnType = "Z",
    parameters = listOf(),
)

private val mainViewAiOnTranslateWebpageFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/main_view/MainViewArtificialIntelligence;",
    name = "onTranslateWebpage",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

private val summarizeViewModelGetDefaultTargetLanguageFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/summarize/viewmodel/SummarizeViewModel;",
    name = "getDefaultTargetLanguage",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
)

private val readAloudGetDefaultTargetLanguageFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/read_aloud/ReadAloudTranslationHandler;",
    name = "getDefaultTargetLanguage",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
)

private val ttsLanguageUtilsGetSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/common/utils/TtsLanguageUtils;",
    name = "getTtsSupportedLanguageList",
    returnType = "Ljava/util/List;",
    parameters = listOf("Landroid/content/Context;"),
)

private val noiseEffectAddOrUpdateFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/help_intro/NoiseEffectController;",
    name = "addOrUpdateView",
    returnType = "V",
)

private val noiseEffectSetIntensityFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/help_intro/NoiseEffectController;",
    name = "setNoiseIntensity",
    returnType = "V",
)

private val noiseEffectApplyInternalFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/help_intro/NoiseEffectController;",
    name = "applyInternal",
    returnType = "V",
)

private val lightEffectShowCardFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/common/utils/LightEffectUtils\$Companion;",
    name = "showCardEffectForResultView",
)

private val lightEffectShowAnimFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/common/utils/LightEffectUtils\$Companion;",
    name = "showLightEffectAnimation",
)

private val browsingAssistClickFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/main_view/menu/AppMenuHidden;",
    name = "onBrowsingAssistClicked",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Lcom/sec/android/app/sbrowser/artificial_intelligence/menu/AiOptionMenuCallback;"),
)

private val aiEntryShownFingerprint = Fingerprint(
    definingClass = AI_SPLIT_MANAGER,
    name = "onResultViewShown",
    returnType = "V",
    parameters = listOf(),
)

private val aiEntryRowsFingerprint = Fingerprint(
    definingClass = "${AI_SEARCH_VIEW}AiSearchEntryController;",
    name = "playOpenEntrance",
    returnType = "V",
    parameters = listOf(),
)

private val mainViewAiUpdateSplitSizeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/main_view/MainViewArtificialIntelligence;",
    name = "updateSplitSize",
    returnType = "V",
    parameters = listOf("I", "Z"),
)

private val mainViewAiCloseSplitViewFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/main_view/MainViewArtificialIntelligence;",
    name = "closeSplitView",
    returnType = "V",
    parameters = listOf(),
)

private val aiSearchInsetOnApplyKeyboardInsetsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/ai_search/view/AiSearchPaneInsetCoordinator;",
    name = "onApplyKeyboardInsets",
)

private val aiSearchInsetSetContentBottomMarginFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/ai_search/view/AiSearchPaneInsetCoordinator;",
    name = "setContentBottomMargin",
    returnType = "V",
    parameters = listOf("I"),
)

@Suppress("unused")
val samsungGalaxyAiPatch = bytecodePatch(
    name = "Enable Galaxy AI",
    description =
        "Enables all Galaxy AI and Browsing Assist features (Summarize, Full-page Translate, " +
            "Read highlights aloud, Ask AI, Video Summarize, and Drawing/Image Assist where supported) " +
            "on low-end Samsung and non-Samsung devices via the Cloud SCS gRPC bridge, offline " +
            "extractive Summarize/Read Highlights Aloud, disk-cached & on-device fallback Translate, " +
            "and Android <15 resource fallbacks.",
    default = true,
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(galaxyAiResourcesPatch, samsungAccountSyncPatch, sharedExtensionPatch)

    execute {
        // 1. Bypass system Settings intelligence consent.
        isUserConsentRequiredFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // 2. Ensure Ask AI / AI Search is not blocked by Integer.MAX_VALUE before GlobalConfig
        //    finishes its first background sync.
        getWebAgentAiVersionFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // 3. Route SCS / IntelliVoice AI service bindings to *ForExternal (prot=normal)
        //    endpoints when internal signature|privileged permissions are not granted.
        getTranslationServiceIntentFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->getTranslationServiceIntent()Landroid/content/Intent;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        summarizationGetServiceIntentFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->getSummarizationServiceIntent()Landroid/content/Intent;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        writingComposerGetServiceIntentFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->getWritingComposerServiceIntent()Landroid/content/Intent;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        correctionGetServiceIntentFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->getCorrectionServiceIntent()Landroid/content/Intent;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        toneConvertGetServiceIntentFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->getToneConvertServiceIntent()Landroid/content/Intent;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        smartReplyGetServiceIntentFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->getSmartReplyServiceIntent()Landroid/content/Intent;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        neuralTranslationOnConnectedFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p2}, $SAMSUNG_AI_BRIDGE->logConnected(Landroid/content/ComponentName;Landroid/os/IBinder;)V
            """.trimIndent(),
        )

        summarizationOnConnectedFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p2}, $SAMSUNG_AI_BRIDGE->logConnected(Landroid/content/ComponentName;Landroid/os/IBinder;)V
            """.trimIndent(),
        )

        // 4. Non-root In-Process SCS AI Binder Bridge, Feature Gates, Read Aloud TTS Fallback,
        //    Ask AI (Web Agent), and Consent Routing.
        connectionManagerConnectFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p3}, $SAMSUNG_AI_BINDER_BRIDGE->tryConnectLocal(Ljava/lang/Object;Landroid/content/Context;Landroid/content/Intent;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        connectionManagerDisconnectFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BINDER_BRIDGE->tryDisconnectLocal(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        scsFeatureCheckFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->checkFeatureOverride(Landroid/content/Context;Ljava/lang/String;)I
                move-result v0
                const/16 v1, -0x3e7
                if-eq v0, v1, :original
                return v0
                :original
                nop
            """.trimIndent(),
        )

        textTranslateIsSupportFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isTextTranslateSupportedOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        aiUtilIsBrowsingAssistSupportedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isBrowsingAssistSupportedOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        aiUtilIsReadAloudSupportedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isReadAloudFeatureSupportedOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        aiUtilIsReadArticlesAloudSupportedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isReadAloudFeatureSupportedOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        aiUtilIsReadAloudTranslationSupportedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isReadAloudFeatureSupportedOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        aiUtilIsAiSearchSupportedFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isAiSearchSupportedOverride()Z
                move-result v0
                return v0
            """.trimIndent(),
        )

        aiUtilIsDrawingAssistSupportedFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->isDrawingAssistSupportedOverride(Landroid/content/Context;)Z
                move-result v0
                return v0
            """.trimIndent(),
        )

        aiSearchGetDeviceInfoFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->handleAiSearchGetDeviceInfo(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        readAloudOnInitFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->handleReadAloudOnInit(Ljava/lang/Object;I)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        webAssistStartConsentActivityFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->handleStartConsentActivity(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        browsingAssistUpdateLangPackPrefFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->updateReadAloudLanguagePackPreference(Ljava/lang/Object;Landroid/content/Context;)V
            """.trimIndent(),
        )

        aiVersionUtilGetConfigAiVersionFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->getConfigAiVersionOverride()I
                move-result v0
                return v0
            """.trimIndent(),
        )

        aiUtilIsNativeAiEnabledFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isNativeAiEnabledOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        aiUtilIsVideoSummarizeSupportedFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isVideoSummarizeSupportedOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        deviceSettingsSetUserConsentFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        webAssistIsPreventOnlineProcessingFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->shouldForceAllowOnlineProcessing()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """.trimIndent(),
        )

        browsingAssistStartGlobalSettingsFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->handleStartGlobalSettingsActivity(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        sixStatusIsTransImgFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isTransImgSupportedOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        sixStatusIsOneUi7StyleFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isOneUi7StyleOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        sixStatusIsEnabledTypeFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->isSixEnabledOverride(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        deepskyRuneGetSupportTranslationFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        deepskyLangPackIsDownloadNeededFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        webAgentGetPromptGenerationGroupFingerprint.matchOrNull()?.method?.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->getPromptGenerationGroupOverride(Landroid/content/Context;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :original
                check-cast v0, Lcom/sec/android/app/sbrowser/common/artificial_intelligence/PromptGenerationGroup;
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        assistantIsWebAutomationSupportedFingerprint.matchOrNull()?.method?.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isAiSearchSupportedOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        // 5. Offline translation support: create device-level AppInfo for ONDEVICE requests
        //    without failing on Samsung Account refresh.
        appInfoUtilsCreateAppInfoFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->tryCreateOfflineAppInfo(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        webAssistPromptConsentAndLoginFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p2}, $SAMSUNG_AI_BRIDGE->handleOfflineConsentBypass(Landroid/app/Activity;ZLjava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        aiUtilIsBrowsingAssistEnabledModeFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isOfflineBrowsingAssistEnabledOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        webAssistIsSamsungAccountLoginFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SAMSUNG_AI_BRIDGE->isWebAssistAccountReadyOverride()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        mainViewAiOnTranslateWebpageFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->handleTranslateBlockedOfflineOrLoggedOut(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        summarizeViewModelGetDefaultTargetLanguageFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->resolveSummaryDefaultTargetLanguage(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :original
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        readAloudGetDefaultTargetLanguageFingerprint.matchOrNull()?.method?.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->resolveReadAloudDefaultTargetLanguage(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :original
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        langPackManagerOpenSettingFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p5}, $SAMSUNG_LANG_PACK_DOWNLOADER->handleOpenLangpackSetting(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """.trimIndent(),
        )

        langPackManagerShowDownloadDialogFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p8}, $SAMSUNG_LANG_PACK_DOWNLOADER->handleShowDownloadLangpackDialog(Landroid/content/Context;ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        downloadLanguageDialogOnClickFingerprint.matchOrNull()?.method?.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p2}, $SAMSUNG_LANG_PACK_DOWNLOADER->handleDownloadLanguageDialogClick(Ljava/lang/Object;Landroid/content/DialogInterface;I)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        // 6. Read Aloud / Read Highlights Aloud TTS language list fallback on non-Samsung devices
        //    (when com.samsung.SMT is absent).
        ttsLanguageUtilsGetSupportedFingerprint.matchOrNull()?.method?.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->getTtsSupportedLanguageListOverride(Landroid/content/Context;)Ljava/util/List;
                move-result-object v0
                if-eqz v0, :original
                return-object v0
                :original
                nop
            """.trimIndent(),
        )

        // 7. Guard RuntimeShader (API 33+) and RenderEffect / View.setRenderEffect (API 31+)
        //    so Summarize, Ask AI, Translate, and Read Aloud never crash on Android 11-12 (API 30-32).
        listOf(lightEffectShowCardFingerprint, lightEffectShowAnimFingerprint).forEach { fp ->
            fp.matchOrNull()?.method?.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $SAMSUNG_AI_BRIDGE->isRuntimeShaderSupported()Z
                    move-result v0
                    if-nez v0, :original
                    const/4 v0, 0x0
                    return-object v0
                    :original
                    nop
                """.trimIndent(),
            )
        }

        listOf(
            noiseEffectAddOrUpdateFingerprint,
            noiseEffectSetIntensityFingerprint,
            noiseEffectApplyInternalFingerprint,
        ).forEach { fp ->
            fp.matchOrNull()?.method?.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $SAMSUNG_AI_BRIDGE->isRuntimeShaderSupported()Z
                    move-result v0
                    if-nez v0, :original
                    return-void
                    :original
                    nop
                """.trimIndent(),
            )
        }

        var runtimeShaderCtorsGuarded = 0
        var runtimeShaderEffectsGuarded = 0
        var setRenderEffectGuarded = 0
        var chainEffectGuarded = 0
        var vibeRenderEffectGuarded = 0

        val singleShaderParam = listOf("Landroid/graphics/RuntimeShader;")
        val setRenderEffectParams = listOf("Landroid/view/View;", "Landroid/graphics/RenderEffect;")
        val chainEffectParams = listOf("Landroid/graphics/RenderEffect;", "Landroid/graphics/RenderEffect;")

        fun hasMethodCall(impl: com.android.tools.smali.dexlib2.iface.MethodImplementation, defClass: String, name: String): Boolean {
            for (insn in impl.instructions) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == defClass && ref.name == name) return true
            }
            return false
        }

        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/mcpengu/")) {
                return@classDefForEach
            }
            for (method in classDef.methods) {
                if (!AccessFlags.STATIC.isSet(method.accessFlags)) continue
                val ret = method.returnType
                val isCtorCandidate = ret == "Landroid/graphics/RuntimeShader;"
                val isEffectCandidate = ret == "Landroid/graphics/RenderEffect;"
                val isSetEffectCandidate = ret == "V"
                if (!isCtorCandidate && !isEffectCandidate && !isSetEffectCandidate) continue

                val params = method.parameterTypes
                val kind = when {
                    isCtorCandidate -> 1
                    isEffectCandidate && params == singleShaderParam -> 2
                    isSetEffectCandidate && params == setRenderEffectParams -> 3
                    isEffectCandidate && params == chainEffectParams -> 4
                    else -> continue
                }

                val impl = method.implementation ?: continue
                val locals = impl.registerCount - MethodUtil.getParameterRegisterCount(method)

                when (kind) {
                    1 -> if (locals >= 1 && hasMethodCall(impl, "Landroid/graphics/RuntimeShader;", "<init>")) {
                        mutableClassDefBy(classDef).methods
                            .first { it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType }
                            .addInstructionsWithLabels(
                                0,
                                """
                                    invoke-static {}, $SAMSUNG_AI_BRIDGE->isRuntimeShaderSupported()Z
                                    move-result v0
                                    if-nez v0, :original
                                    const/4 v0, 0x0
                                    return-object v0
                                    :original
                                    nop
                                """.trimIndent(),
                            )
                        runtimeShaderCtorsGuarded++
                    }

                    2 -> if (locals >= 1 && hasMethodCall(impl, "Landroid/graphics/RenderEffect;", "createRuntimeShaderEffect")) {
                        mutableClassDefBy(classDef).methods
                            .first { it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType }
                            .addInstructionsWithLabels(
                                0,
                                """
                                    if-eqz p0, :null_ret
                                    invoke-static {}, $SAMSUNG_AI_BRIDGE->isRuntimeShaderSupported()Z
                                    move-result v0
                                    if-nez v0, :original
                                    :null_ret
                                    const/4 v0, 0x0
                                    return-object v0
                                    :original
                                    nop
                                """.trimIndent(),
                            )
                        runtimeShaderEffectsGuarded++
                    }

                    3 -> if (hasMethodCall(impl, "Landroid/view/View;", "setRenderEffect")) {
                        mutableClassDefBy(classDef).methods
                            .first { it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType }
                            .addInstructions(
                                0,
                                """
                                    invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->safeSetRenderEffect(Landroid/view/View;Landroid/graphics/RenderEffect;)V
                                    return-void
                                """.trimIndent(),
                            )
                        setRenderEffectGuarded++
                    }

                    4 -> if (hasMethodCall(impl, "Landroid/graphics/RenderEffect;", "createChainEffect")) {
                        mutableClassDefBy(classDef).methods
                            .first { it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType }
                            .addInstructions(
                                0,
                                """
                                    invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->safeCreateChainEffect(Landroid/graphics/RenderEffect;Landroid/graphics/RenderEffect;)Landroid/graphics/RenderEffect;
                                    move-result-object p0
                                    return-object p0
                                """.trimIndent(),
                            )
                        chainEffectGuarded++
                    }
                }
            }
        }

        for (vibeClass in getAllClassesWithString("VibeRenderEffectBase")) {
            var hasTarget = false
            for (method in vibeClass.methods) {
                val impl = method.implementation ?: continue
                if (method.returnType != "V") continue
                val strings = impl.instructions.mapNotNull { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                }
                if ("attachFrameCallback" in strings ||
                    "start - runningState: " in strings ||
                    "stop - runningState: " in strings ||
                    (method.parameterTypes.map { it.toString() } == listOf("Z") &&
                        "setAutoUpdateEnabled" !in strings)
                ) {
                    hasTarget = true
                    break
                }
            }
            if (!hasTarget) continue

            val mutableVibe = mutableClassDefBy(vibeClass)
            for (method in mutableVibe.methods) {
                val impl = method.implementation ?: continue
                if (method.returnType != "V") continue
                val strings = impl.instructions.mapNotNull { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                }
                val isTarget = "attachFrameCallback" in strings ||
                    "start - runningState: " in strings ||
                    "stop - runningState: " in strings ||
                    (method.parameterTypes.map { it.toString() } == listOf("Z") &&
                        "setAutoUpdateEnabled" !in strings)
                if (!isTarget) continue
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $SAMSUNG_AI_BRIDGE->isRuntimeShaderSupported()Z
                        move-result v0
                        if-nez v0, :original
                        return-void
                        :original
                        nop
                    """.trimIndent(),
                )
                vibeRenderEffectGuarded++
            }
        }

        println(
            "Enable Galaxy AI: guarded $runtimeShaderCtorsGuarded RuntimeShader ctor(s), " +
                "$runtimeShaderEffectsGuarded createRuntimeShaderEffect(s), " +
                "$setRenderEffectGuarded setRenderEffect(s), " +
                "$chainEffectGuarded createChainEffect(s), " +
                "$vibeRenderEffectGuarded VibeRenderEffectBase method(s)"
        )

        // 8. Guard AiSearchPaneInsetCoordinator against null LayoutParams before contentView
        //    is attached to innerLayout when clicking Ask AI suggestions.
        aiSearchInsetOnApplyKeyboardInsetsFingerprint.matchOrNull()?.method?.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SAMSUNG_AI_BRIDGE->hasInsetMarginLayoutParams(Ljava/lang/Object;Landroid/view/View;)Z
                move-result v0
                if-nez v0, :original
                return-object p2
                :original
                nop
            """.trimIndent(),
        )

        aiSearchInsetSetContentBottomMarginFingerprint.matchOrNull()?.method?.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->hasContentViewMarginLayoutParams(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )

        // Only defer the toolbar action Samsung runs after consent. v3 is free after its constructor.
        val click = browsingAssistClickFingerprint.match().method
        val body = click.implementation!!
        val consentIndex = body.instructions.indices.single {
            val ref = (body.instructions[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "runAfterBrowsingAssistConsent"
        }
        val call = body.instructions[consentIndex] as FiveRegisterInstruction
        check(body.registerCount == 7 && call.registerC == 0 && call.registerD == 1 && call.registerE == 2)
        check(body.instructions[consentIndex + 1].opcode == Opcode.RETURN_VOID)
        click.addInstructions(
            consentIndex,
            """
                iget-object v3, p0, Lcom/sec/android/app/sbrowser/main_view/menu/AppMenuToolbar;->mActivity:Landroid/app/Activity;
                invoke-static {v3, v0, v2}, $SAMSUNG_AI_BRIDGE->queueAiReopenIfClosing(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/Runnable;)Ljava/lang/Runnable;
                move-result-object v2
            """.trimIndent(),
        )

        // Track the tab that entered split view and close only those tabs instead of walking
        // every tab (getAllTabList) on close — with 1000+ tabs that loop stalled the main thread.
        mainViewAiUpdateSplitSizeFingerprint.match().method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->noteSplitViewTab(Ljava/lang/Object;)V"
        )
        mainViewAiCloseSplitViewFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SAMSUNG_AI_BRIDGE->closeSplitView(Ljava/lang/Object;)V
                return-void
            """.trimIndent()
        )

        // The dock's unminimize fade would hide the entry rows during their own fade.
        aiEntryShownFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-direct {p0}, $AI_SPLIT_MANAGER->isEntryMode()Z
                move-result v0
                if-eqz v0, :original
                invoke-direct {p0}, $AI_SPLIT_MANAGER->skipUnMinimizeFade()V
                :original
                nop
            """.trimIndent(),
        )

        // Start the first row with the pane, keeping Samsung's inter-row stagger and easing.
        val entrance = aiEntryRowsFingerprint.match().method
        val instructions = entrance.implementation!!.instructions
        val delayIndex = instructions.indices.single {
            instructions[it].opcode == Opcode.CONST_WIDE_16 &&
                (instructions[it] as Instruction21s).narrowLiteral == 50
        }
        val delay = instructions[delayIndex] as Instruction21s
        check(instructions[delayIndex + 1].opcode == Opcode.ADD_LONG_2ADDR)
        entrance.replaceInstruction(delayIndex, "const-wide/16 v${delay.registerA}, 0")
    }
}
