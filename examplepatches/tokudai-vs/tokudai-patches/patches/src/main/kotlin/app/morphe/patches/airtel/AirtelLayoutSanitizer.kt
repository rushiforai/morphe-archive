/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.airtel

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.smali.LexerErrorInterface
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.TokenSource
import org.antlr.runtime.tree.CommonTreeNodeStream
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.util.Locale
import java.util.function.Supplier

internal val layoutSanitizerPatch = patch {
    extendWith(Supplier<InputStream> { ByteArrayInputStream(AirtelLayoutSanitizer.compileRuntimeSanitizerDex()) })

    execute {
        AirtelLayoutSanitizer.reset()
    }

    finalize {
        AirtelLayoutSanitizer.apply()
    }
}

/**
 * Coordinates JSON layout sanitization across bundled assets (`assets/json/oneAirtelLayout/`),
 * live server-pushed layouts cached through `z2.c(key, json)`, and live OkHttp JSON responses.
 */
internal object AirtelLayoutSanitizer {
    var cleanBottomNav: Boolean = false
    var hideQrScanner: Boolean = false
    var debloatHome: Boolean = false
    var debloatSideMenu: Boolean = false

    private const val RUNTIME_CLASS = "Lapp/morphe/airtel/LayoutSanitizer;"
    private const val INTERCEPTOR_CLASS = "Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;"

    private val BUNDLED_ASSETS = listOf(
        "bottom_nav.json",
        "BOTTOM_NAV_HOME.json",
        "manage.json",
        "journey_ManageLanding.json",
        "journey_ManageCore.json",
        "journey_ManageCoreServe.json",
        "service_landing_thanks.json",
        "clp_prepaid_serve.json",
        "clp_postpaid_serve.json",
        "clp_wifi_serve.json",
        "prepaid_detail.json",
        "menu_v2.json",
    )

    private val HOME_SECTION_NAMES = setOf(
        "nba sell vmax",
        "curated for you",
        "engagement rail",
        "you might like",
        "featuring fresh",
        "claim your benefits",
        "bank bottom sheet",
        "footer section",
        "top rail",
    )

    private val HOME_SECTION_SUBSTRINGS = listOf(
        "recommended add on",
        "recommended for you",
        "recommended product",
        "curated for you",
        "offers for you",
        "trustmarker",
        "coupon for you",
        "reward and benifit",
        "reward and benefit",
        "airtel safe",
        "safety report",
        "postpaid advantage",
        "upgrade to postpaid",
        "airtel insider",
        "offer section",
        "pre-qualified loan",
        "1% unlimited cashback",
        "set hellotune",
    )

    private val HOME_WIDGET_PREFIXES = listOf(
        "airgrowthinventory",
        "moneyairgrowthinventory",
        "airillustrativegridwidget",
        "airengagementrailwidget",
        "airfamilyupsellinventorywidget",
        "airfloatinggrowthcardwidget",
        "managenbasell",
        "managerewards",
        "managetoprail",
        "autoscrollwidget",
        "airingresscardv2widget",
        "airoffer",
        "offercardwidget",
        "airimagebannerwidget",
        "airnba",
        "airloan",
        "aircreditcardslistwidget",
        "airscratchcardwidget",
        "bannerswidget",
        "thanksbenefitsbannerwidget",
        "rechargestopadds",
        "prepurchaseplayvideoadwidget",
    )

    private val HOME_WIDGET_TOKENS = listOf(
        "adspot",
        "wynkad",
        "bannerad",
        "vmax",
        "adbanner",
        "adview",
    )

    private val HOME_SUBSTRINGS = listOf(
        "curated for you",
        "recommended for you",
        "recommended product",
        "buy airtel products",
        "all airtel products",
        "airtel finance",
        "new connections",
        "rewards & otts",
        "refer & get",
        "claim otts",
        "upgrade to postpaid",
        "postpaid advantage",
        "expense calculator",
        "adobe express",
        "duolingo",
        "data loan",
        "airtel safe",
        "safety report",
        "trustmarker",
        "1% unlimited cashback",
        "set hellotune",
    )

    private val SIDE_MENU_SUBSTRINGS = listOf(
        "new connections",
        "airtel financial services",
        "bank and upi",
        "rewards & otts",
        "set hellotunes",
        "refer and earn",
        "safety report",
        "airtel safe",
        "airtel insider",
    )

    private val MENU_CHANNEL_TOKENS = listOf(
        "new connections",
        "airtel_finance",
        "rewards",
        "refer",
        "bank",
        "upi",
        "hellotune",
        "safety",
        "insider",
        "transaction_history",
    )

    private val QR_MARKERS = listOf(
        "scan_qr",
        "scanqr",
        "scan_pay",
        "scan any qr",
    )

    private val BOTTOM_NAV_TARGETS = setOf(
        "paytab",
        "shoptab",
        "money",
        "shop",
        "money_tab",
    )

    private val NON_LAYOUT_KEYS = setOf(
        "api",
        "apiList",
        "analyticsEvents",
        "disabledAttributes",
    )

    private val SKIPPED_CONTAINER_KEYS = NON_LAYOUT_KEYS + setOf(
        "widgetContainers",
        "sections",
        "pages",
        "layouts",
        "listData",
        "tiles",
        "items",
        "children",
        "subItems",
        "rightIcons",
    )

    private val URL_KEYS = setOf(
        "url",
        "iuri",
        "uri",
        "ctaurl",
        "actionimageurl",
        "imageurl",
        "backgroundimage",
    )

    private val DISPLAY_TEXT_KEYS = setOf(
        "title",
        "heading",
        "text",
        "label",
        "sectionname",
        "widgetcontainername",
        "analyticssubsection",
    )

    fun reset() {
        cleanBottomNav = false
        hideQrScanner = false
        debloatHome = false
        debloatSideMenu = false
    }

    fun apply() {
        if (!cleanBottomNav && !hideQrScanner && !debloatHome && !debloatSideMenu) return

        configureRuntimeSanitizer()
        hookPreferenceStorage()
        if (debloatHome || debloatSideMenu) {
            hookOkHttpClientBuilder()
        }
        if (debloatHome) {
            hookNativeBannerAdView()
        }
        sanitizeBundledAssets()
    }

    fun compileRuntimeSanitizerDex(): ByteArray {
        val dexBuilder = DexBuilder(Opcodes.getDefault())
        compileSmaliIntoDex(
            LAYOUT_SANITIZER_SMALI_PART_1 + "\n" + LAYOUT_SANITIZER_SMALI_PART_2,
            dexBuilder,
            "LayoutSanitizer",
        )
        compileSmaliIntoDex(
            API_RESPONSE_SANITIZER_INTERCEPTOR_SMALI,
            dexBuilder,
            "ApiResponseSanitizerInterceptor",
        )
        return MemoryDataStore().also { dexBuilder.writeTo(it) }.data
    }

    private fun compileSmaliIntoDex(
        smali: String,
        dexBuilder: DexBuilder,
        label: String,
    ) {
        val reader = InputStreamReader(smali.byteInputStream(Charsets.UTF_8), Charsets.UTF_8)
        val lexer: LexerErrorInterface = smaliFlexLexer(reader, 15)
        val tokens = CommonTokenStream(lexer as TokenSource)
        val parser = smaliParser(tokens)
        val result = parser.smali_file()
        if (parser.numberOfSyntaxErrors > 0 || lexer.numberOfSyntaxErrors > 0) {
            throw PatchException(
                "Failed to compile $label smali: " +
                    "${parser.numberOfSyntaxErrors} parser errors, ${lexer.numberOfSyntaxErrors} lexer errors",
            )
        }
        val treeStream = CommonTreeNodeStream(result.tree)
        treeStream.tokenStream = tokens
        val dexGen = smaliTreeWalker(treeStream)
        dexGen.setDexBuilder(dexBuilder)
        dexGen.smali_file()
    }

    private fun configureRuntimeSanitizer() {
        val sanitizerClass = mutableClassDefBy(RUNTIME_CLASS)
        val initFlagsMethod = sanitizerClass.methods.firstOrNull {
            it.name == "initFlags" && it.returnType == "V" && it.parameters.isEmpty()
        } ?: throw PatchException("Could not find method: $RUNTIME_CLASS->initFlags()V")

        fun flagLiteral(enabled: Boolean) = if (enabled) "0x1" else "0x0"

        initFlagsMethod.addInstructions(
            0,
            """
                const/4 v0, ${flagLiteral(cleanBottomNav)}
                sput-boolean v0, $RUNTIME_CLASS->cleanBottomNav:Z
                const/4 v0, ${flagLiteral(hideQrScanner)}
                sput-boolean v0, $RUNTIME_CLASS->hideQrScanner:Z
                const/4 v0, ${flagLiteral(debloatHome)}
                sput-boolean v0, $RUNTIME_CLASS->debloatHome:Z
                const/4 v0, ${flagLiteral(debloatSideMenu)}
                sput-boolean v0, $RUNTIME_CLASS->debloatSideMenu:Z
                return-void
            """.trimIndent(),
        )
    }

    private fun hookPreferenceStorage() {
        val prefClass = mutableClassDefByOrNull("Lcom/myairtelapp/utils/z2;")
            ?: mutableClassDefByOrNull("Lcom/myairtelapp/utils/AbstractC1283z2;")
            ?: throw PatchException(
                "Could not find preference storage class: Lcom/myairtelapp/utils/z2; or AbstractC1283z2",
            )

        val saveMethod = prefClass.methods.firstOrNull {
            it.name == "c" &&
                it.returnType == "V" &&
                it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;")
        } ?: throw PatchException(
            "Could not find method: ${prefClass.type}->c(Ljava/lang/String;Ljava/lang/String;)V",
        )

        val (keyReg, valueReg) = if (AccessFlags.STATIC.isSet(saveMethod.accessFlags)) {
            "p0" to "p1"
        } else {
            "p1" to "p2"
        }

        saveMethod.addInstructions(
            0,
            """
                invoke-static {$keyReg, $valueReg}, $RUNTIME_CLASS->sanitize(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object $valueReg
            """.trimIndent(),
        )
    }

    private fun hookOkHttpClientBuilder() {
        val builderClass = mutableClassDefBy("Lokhttp3/OkHttpClient\$Builder;")
        val buildMethod = builderClass.methods.firstOrNull {
            it.name == "build" &&
                it.returnType == "Lokhttp3/OkHttpClient;" &&
                it.parameters.isEmpty()
        } ?: throw PatchException(
            "Could not find method: Lokhttp3/OkHttpClient\$Builder;->build()Lokhttp3/OkHttpClient;",
        )

        buildMethod.addInstructions(
            0,
            "invoke-static {p0}, $INTERCEPTOR_CLASS->install(Lokhttp3/OkHttpClient\$Builder;)V",
        )
    }

    private data class AdViewHookSpec(
        val classType: String,
        val createViewReturnType: String,
        val voidMethods: List<Pair<String, List<String>>>,
    )

    private fun hookNativeBannerAdView() {
        val viewSpecs = listOf(
            AdViewHookSpec(
                classType = "Lcom/reactnative/viewmanager/bannerview/RNBannerAdView;",
                createViewReturnType = "Landroid/view/View;",
                voidMethods = listOf(
                    "setId" to listOf("Landroid/widget/FrameLayout;", "Ljava/lang/String;"),
                    "setSlotId" to listOf("Landroid/widget/FrameLayout;", "Ljava/lang/String;"),
                    "setAnalyticsData" to listOf("Landroid/widget/FrameLayout;", "Lcom/facebook/react/bridge/ReadableMap;"),
                ),
            ),
            AdViewHookSpec(
                classType = "Lcom/reactnative/viewmanager/bannerview/RNAdViewContainer;",
                createViewReturnType = "Landroid/widget/FrameLayout;",
                voidMethods = listOf(
                    "bindSlotToContainer" to listOf("Landroid/widget/FrameLayout;"),
                    "setSlotId" to listOf("Landroid/widget/FrameLayout;", "Ljava/lang/String;"),
                    "setSlotType" to listOf("Landroid/widget/FrameLayout;", "Ljava/lang/String;"),
                ),
            ),
            AdViewHookSpec(
                classType = "Lcom/reactnative/viewmanager/bannerview/AdViewContainer;",
                createViewReturnType = "Landroid/widget/FrameLayout;",
                voidMethods = listOf(
                    "processAdViewIfReady" to listOf("Landroid/widget/FrameLayout;"),
                    "setConfig" to listOf("Landroid/widget/FrameLayout;", "Lcom/facebook/react/bridge/ReadableMap;"),
                ),
            ),
        )

        val reactContextParams = listOf("Lcom/facebook/react/uimanager/ThemedReactContext;")
        viewSpecs.forEach { spec ->
            val targetClass = mutableClassDefBy(spec.classType)
            val createViewMethod = targetClass.methods.firstOrNull {
                it.name == "createViewInstance" &&
                    it.returnType == spec.createViewReturnType &&
                    it.parameterTypes == reactContextParams
            } ?: throw PatchException(
                "Could not find method: ${spec.classType}->createViewInstance(ThemedReactContext)${spec.createViewReturnType}",
            )

            createViewMethod.addInstructions(
                0,
                """
                    invoke-static {p1}, $RUNTIME_CLASS->createCollapsedAdView(Landroid/content/Context;)Landroid/widget/FrameLayout;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )

            spec.voidMethods.forEach { (methodName, params) ->
                val method = targetClass.methods.firstOrNull {
                    it.name == methodName && it.returnType == "V" && it.parameterTypes == params
                } ?: throw PatchException("Could not find method: ${spec.classType}->$methodName")
                method.addInstructions(0, "return-void")
            }
        }

        val rnBridgeClass = mutableClassDefBy("Lcom/reactnative/bridge/RnBridge;")
        val rnBridgeHooks = listOf(
            Triple(
                "createAdsRail",
                listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Callback;"),
                "invoke-static {p1}, $RUNTIME_CLASS->emitEmptyAdRail(Ljava/lang/String;)V\nreturn-void",
            ),
            Triple(
                "createWidgetAdsRail",
                listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Callback;"),
                "invoke-static {p1}, $RUNTIME_CLASS->emitWidgetAdError(Ljava/lang/String;)V\nreturn-void",
            ),
            Triple(
                "createBuyRailView",
                listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z", "D", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;"),
                "invoke-static {p1}, $RUNTIME_CLASS->emitWidgetAdError(Ljava/lang/String;)V\nreturn-void",
            ),
            Triple(
                "createScratchCard",
                listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z", "D", "Lcom/facebook/react/bridge/ReadableMap;", "Ljava/lang/String;"),
                "invoke-static {p1}, $RUNTIME_CLASS->emitWidgetAdError(Ljava/lang/String;)V\nreturn-void",
            ),
            Triple(
                "prefetchAdsRail",
                listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
                "return-void",
            ),
            Triple(
                "prefetchWidgetAdsRail",
                listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
                "return-void",
            ),
        )

        rnBridgeHooks.forEach { (methodName, params, insns) ->
            val method = rnBridgeClass.methods.firstOrNull {
                it.name == methodName && it.returnType == "V" && it.parameterTypes == params
            } ?: throw PatchException("Could not find method: Lcom/reactnative/bridge/RnBridge;->$methodName")
            method.addInstructions(0, insns)
        }
    }

    private fun sanitizeBundledAssets() {
        BUNDLED_ASSETS.forEach { fileName ->
            val assetPath = "assets/json/oneAirtelLayout/$fileName"
            val file = resourceFile(assetPath)
            if (!file.exists()) {
                throw PatchException("Could not find Airtel layout asset: $assetPath")
            }

            val raw = file.readText(Charsets.UTF_8)
            val isSideMenuAsset = fileName == "menu_v2.json"
            val applyHome = debloatHome && !isSideMenuAsset
            val applySideMenu = debloatSideMenu && isSideMenuAsset
            if (!cleanBottomNav && !hideQrScanner && !applyHome && !applySideMenu) {
                return@forEach
            }

            val root = JsonCodec.parse(raw)
            val changed = when (root) {
                is MutableMap<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    sanitizeObject(root as MutableMap<String, Any?>, applyHome, applySideMenu)
                }
                is MutableList<*> -> {
                    @Suppress("UNCHECKED_CAST")
                    sanitizeArray(root as MutableList<Any?>, applyHome, applySideMenu)
                }
                else -> false
            }

            if (changed) {
                file.writeText(JsonCodec.stringify(root), Charsets.UTF_8)
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun sanitizeObject(
        obj: MutableMap<String, Any?>,
        home: Boolean,
        sideMenu: Boolean,
    ): Boolean {
        var changed = false

        if (hideQrScanner && stripHeaderQrFields(obj)) {
            changed = true
        }
        if (home && filterSearchTextsField(obj)) {
            changed = true
        }
        if (home && upgradeServicesSectionTemplate(obj)) {
            changed = true
        }
        if (sideMenu && sanitizeApiQueryChannels(obj)) {
            changed = true
        }

        for ((key, value) in obj) {
            if (key in NON_LAYOUT_KEYS) continue
            when (value) {
                is MutableMap<*, *> -> {
                    if (sanitizeObject(value as MutableMap<String, Any?>, home, sideMenu)) {
                        changed = true
                    }
                }
                is MutableList<*> -> {
                    if (sanitizeArray(value as MutableList<Any?>, home, sideMenu)) {
                        changed = true
                    }
                }
            }
        }

        return changed
    }

    @Suppress("UNCHECKED_CAST")
    private fun upgradeServicesSectionTemplate(obj: MutableMap<String, Any?>): Boolean {
        val wcs = obj["widgetContainers"] as? MutableList<Any?> ?: return false
        val hasActiveServiceWidget = wcs.any { entry ->
            val w = entry as? Map<*, *> ?: return@any false
            val wn = w["widgetName"] as? String ?: ""
            val wcName = w["widgetContainerName"] as? String ?: ""
            wn.equals("AirActiveServiceWidget", ignoreCase = true) ||
                wcName.lowercase(Locale.ROOT).contains("services nugget")
        }
        if (!hasActiveServiceWidget) return false

        var changed = false
        for (i in wcs.size - 1 downTo 0) {
            val w = wcs[i] as? Map<*, *> ?: continue
            if (isBankCardWidget(w)) {
                wcs.removeAt(i)
                changed = true
            }
        }

        val template = obj["sectionTemplate"] as? String ?: ""
        if (template != "AirGenericSection") {
            obj["sectionTemplate"] = "AirGenericSection"
            changed = true
        }
        return changed
    }

    private fun isBankCardWidget(widget: Map<*, *>): Boolean {
        val wcName = widget["widgetContainerName"] as? String ?: ""
        if (wcName.equals("bank card", ignoreCase = true) ||
            wcName.equals("BANKWIDGET", ignoreCase = true)
        ) {
            return true
        }
        val ui = widget["uiAttributes"] as? Map<*, *> ?: return false
        val jsonToParse = ui["jsonToParse"] as? String ?: return false
        return jsonToParse.lowercase(Locale.ROOT).contains("apb.png")
    }

    @Suppress("UNCHECKED_CAST")
    private fun sanitizeApiQueryChannels(obj: MutableMap<String, Any?>): Boolean {
        var changed = false
        (obj["queryParams"] as? MutableMap<String, Any?>)?.let { qp ->
            if (filterQueryParamsChannels(qp)) changed = true
        }
        (obj["api"] as? MutableMap<String, Any?>)?.get("queryParams")?.let { qp ->
            if (qp is MutableMap<*, *> && filterQueryParamsChannels(qp as MutableMap<String, Any?>)) {
                changed = true
            }
        }
        (obj["apiList"] as? List<*>)?.forEach { entry ->
            val qp = (entry as? MutableMap<*, *>)?.get("queryParams")
            if (qp is MutableMap<*, *> && filterQueryParamsChannels(qp as MutableMap<String, Any?>)) {
                changed = true
            }
        }
        return changed
    }

    private fun filterQueryParamsChannels(queryParams: MutableMap<String, Any?>): Boolean {
        val channels = queryParams["channels"] as? String ?: return false
        val parts = channels.split(",")
        val kept = parts.filterNot { containsAny(it, MENU_CHANNEL_TOKENS) }
        if (kept.size == parts.size) return false
        queryParams["channels"] = kept.joinToString(",")
        return true
    }

    @Suppress("UNCHECKED_CAST")
    private fun sanitizeArray(
        arr: MutableList<Any?>,
        home: Boolean,
        sideMenu: Boolean,
    ): Boolean {
        var changed = false
        for (i in arr.size - 1 downTo 0) {
            val item = arr[i]
            when (item) {
                is MutableMap<*, *> -> {
                    val itemObj = item as MutableMap<String, Any?>
                    if (sanitizeObject(itemObj, home, sideMenu)) {
                        changed = true
                    }
                    if (shouldRemoveObject(itemObj, home, sideMenu)) {
                        arr.removeAt(i)
                        changed = true
                    }
                }
                is MutableList<*> -> {
                    if (sanitizeArray(item as MutableList<Any?>, home, sideMenu)) {
                        changed = true
                    }
                }
                is String -> {
                    if (home && isSearchPlaceholderToStrip(item)) {
                        arr.removeAt(i)
                        changed = true
                    }
                }
            }
        }
        return changed
    }

    private fun stripHeaderQrFields(obj: MutableMap<String, Any?>): Boolean {
        val checkKeys = listOf("rightCtaUri", "rightCtaIUri", "rightLightIconUrl", "rightDarkIconUrl")
        val hasQr = checkKeys.any { key ->
            val value = obj[key] as? String ?: return@any false
            value.isNotEmpty() && containsAny(value, QR_MARKERS)
        }
        if (!hasQr) return false

        val clearKeys = listOf("rightCtaUri", "rightCtaIUri", "rightNavBtn", "rightLightIconUrl", "rightDarkIconUrl")
        clearKeys.forEach { key ->
            if (obj.containsKey(key)) {
                obj[key] = ""
            }
        }
        return true
    }

    private fun filterSearchTextsField(obj: MutableMap<String, Any?>): Boolean {
        val texts = obj["texts"] as? String ?: return false
        if (!texts.lowercase(Locale.ROOT).contains("search")) return false

        val parts = texts.split(",")
        val kept = parts.filterNot { isSearchPlaceholderToStrip(it) }
        if (kept.size == parts.size) return false

        obj["texts"] = kept.joinToString(",")
        return true
    }

    private fun isSearchPlaceholderToStrip(raw: String): Boolean {
        val lower = raw.lowercase(Locale.ROOT)
        if (!lower.contains("search")) return false
        return lower.contains("loan") ||
            lower.contains("credit card") ||
            lower.contains("emi card") ||
            lower.contains("fixed deposit") ||
            lower.contains("claim free ai tool") ||
            lower.contains("\"fd\"") ||
            lower.contains(" fd ")
    }

    private fun shouldRemoveObject(
        obj: Map<String, Any?>,
        home: Boolean,
        sideMenu: Boolean,
    ): Boolean {
        if (obj.containsKey("pages") || obj.containsKey("layouts") || obj.containsKey("sections")) {
            return false
        }

        val wcName = obj["widgetContainerName"] as? String ?: ""
        val secName = obj["sectionName"] as? String ?: ""
        val secTemplate = obj["sectionTemplate"] as? String ?: ""
        if (wcName.equals("SearchHeader", ignoreCase = true) ||
            wcName.equals("Header", ignoreCase = true) ||
            secTemplate.equals("HeaderSection", ignoreCase = true) ||
            secName.equals("SearchHeaderSection", ignoreCase = true) ||
            secName.equals("Header Section", ignoreCase = true)
        ) {
            return false
        }

        if (cleanBottomNav && matchesBottomNav(obj, secName, wcName)) return true
        if (hideQrScanner && metadataMatchesQr(obj, 0)) return true
        if (home && matchesHomeTarget(obj, secName)) return true
        if (sideMenu && metadataMatchesSideMenu(obj, 0)) return true

        if (obj.containsKey("sectionName")) {
            val wcs = obj["widgetContainers"] as? List<*>
            if (wcs != null && wcs.isEmpty()) return true
        }

        return false
    }

    private fun matchesHomeTarget(
        obj: Map<String, Any?>,
        secName: String,
    ): Boolean {
        if (isBankCardWidget(obj)) return true

        val wn = obj["widgetName"] as? String ?: ""
        if (wn.isNotEmpty()) {
            val lowerWn = wn.lowercase(Locale.ROOT)
            if (HOME_WIDGET_PREFIXES.any { lowerWn.startsWith(it) } ||
                HOME_WIDGET_TOKENS.any { lowerWn.contains(it) }
            ) {
                return true
            }
        }

        if (secName.isNotEmpty()) {
            val lowerSec = secName.lowercase(Locale.ROOT)
            if (lowerSec in HOME_SECTION_NAMES ||
                HOME_SECTION_SUBSTRINGS.any { lowerSec.contains(it) }
            ) {
                return true
            }
        }
        return metadataMatchesHome(obj, 0)
    }

    private fun matchesBottomNav(
        obj: Map<String, Any?>,
        secName: String,
        wcName: String,
    ): Boolean {
        if (isBottomNavTargetName(secName) || isBottomNavTargetName(wcName)) return true

        val tpl = (obj["templateKey"] as? String ?: "").lowercase(Locale.ROOT)
        val wn = (obj["widgetName"] as? String ?: "").lowercase(Locale.ROOT)
        if (tpl.startsWith("bottomtab") || wn.startsWith("bottomtab")) {
            val da = obj["dataAttributes"] as? Map<*, *> ?: return false
            val page = da["page"] as? String ?: ""
            if (isBottomNavTargetName(page)) return true
        }
        return false
    }

    private fun isBottomNavTargetName(name: String): Boolean =
        name.isNotEmpty() && name.lowercase(Locale.ROOT) in BOTTOM_NAV_TARGETS

    private fun metadataMatchesQr(obj: Map<*, *>, depth: Int): Boolean {
        if (depth > 5) return false
        for ((k, v) in obj) {
            val key = k as? String ?: continue
            if (key in SKIPPED_CONTAINER_KEYS) continue
            when (v) {
                is String -> if (containsAny(v, QR_MARKERS)) return true
                is Map<*, *> -> if (metadataMatchesQr(v, depth + 1)) return true
            }
        }
        return false
    }

    private fun metadataMatchesHome(obj: Map<*, *>, depth: Int): Boolean {
        if (depth > 5) return false
        val wn = obj["widgetName"] as? String ?: ""
        val tpl = obj["templateKey"] as? String ?: ""
        if (wn.equals("MoneyCard", ignoreCase = true) || tpl.equals("MoneyCard", ignoreCase = true)) {
            return true
        }

        for ((k, v) in obj) {
            val key = k as? String ?: continue
            val lowerKey = key.lowercase(Locale.ROOT)
            if (key in SKIPPED_CONTAINER_KEYS || lowerKey in URL_KEYS) continue
            when (v) {
                is String -> {
                    if (isUrlLikeValue(v)) continue
                    if (containsAny(v, HOME_SUBSTRINGS)) return true
                    if (v.trim().equals("money", ignoreCase = true) && lowerKey in DISPLAY_TEXT_KEYS) {
                        return true
                    }
                }
                is Map<*, *> -> if (metadataMatchesHome(v, depth + 1)) return true
                is List<*> -> {
                    if (lowerKey == "title") {
                        for (item in v) {
                            if (item is Map<*, *> && metadataMatchesHome(item, depth + 1)) return true
                        }
                    }
                }
            }
        }
        return false
    }

    private fun metadataMatchesSideMenu(obj: Map<*, *>, depth: Int): Boolean {
        if (depth > 5) return false
        for ((k, v) in obj) {
            val key = k as? String ?: continue
            val lowerKey = key.lowercase(Locale.ROOT)
            if (key in SKIPPED_CONTAINER_KEYS || lowerKey in URL_KEYS) continue
            when (v) {
                is String -> {
                    if (isUrlLikeValue(v)) continue
                    if (containsAny(v, SIDE_MENU_SUBSTRINGS)) return true
                }
                is Map<*, *> -> if (metadataMatchesSideMenu(v, depth + 1)) return true
            }
        }
        return false
    }

    private fun isUrlLikeValue(value: String): Boolean {
        val lower = value.lowercase(Locale.ROOT)
        return lower.startsWith("http://") ||
            lower.startsWith("https://") ||
            lower.startsWith("app/") ||
            lower.startsWith("myairtel://")
    }

    private fun containsAny(value: String, needles: List<String>): Boolean {
        val lower = value.lowercase(Locale.ROOT)
        return needles.any { lower.contains(it) }
    }

    /** Minimal dependency-free JSON parser/serializer preserving numeric literals verbatim. */
    private object JsonCodec {
        private class JsonNumber(val raw: String)

        fun parse(input: String): Any? = Parser(input).parseRoot()

        fun stringify(value: Any?): String = StringBuilder(4096).also { writeValue(it, value) }.toString()

        private fun writeValue(sb: StringBuilder, value: Any?) {
            when (value) {
                null -> sb.append("null")
                is Boolean -> sb.append(if (value) "true" else "false")
                is JsonNumber -> sb.append(value.raw)
                is String -> writeString(sb, value)
                is Map<*, *> -> {
                    sb.append('{')
                    var first = true
                    for ((k, v) in value) {
                        if (!first) sb.append(',')
                        first = false
                        writeString(sb, k.toString())
                        sb.append(':')
                        writeValue(sb, v)
                    }
                    sb.append('}')
                }
                is List<*> -> {
                    sb.append('[')
                    for (i in value.indices) {
                        if (i > 0) sb.append(',')
                        writeValue(sb, value[i])
                    }
                    sb.append(']')
                }
                else -> throw PatchException("Unsupported JSON value type: ${value::class.java}")
            }
        }

        private fun writeString(sb: StringBuilder, s: String) {
            sb.append('"')
            for (i in s.indices) {
                when (val c = s[i]) {
                    '"' -> sb.append("\\\"")
                    '\\' -> sb.append("\\\\")
                    '\b' -> sb.append("\\b")
                    '\u000C' -> sb.append("\\f")
                    '\n' -> sb.append("\\n")
                    '\r' -> sb.append("\\r")
                    '\t' -> sb.append("\\t")
                    else -> {
                        if (c.code < 0x20) {
                            sb.append("\\u")
                            val hex = c.code.toString(16)
                            for (p in 0 until 4 - hex.length) sb.append('0')
                            sb.append(hex)
                        } else {
                            sb.append(c)
                        }
                    }
                }
            }
            sb.append('"')
        }

        private class Parser(private val s: String) {
            private var pos = 0

            fun parseRoot(): Any? {
                skipWs()
                val v = parseValue()
                skipWs()
                if (pos != s.length) throw PatchException("Trailing JSON content at index $pos")
                return v
            }

            private fun parseValue(): Any? {
                skipWs()
                if (pos >= s.length) throw PatchException("Unexpected end of JSON")
                return when (s[pos]) {
                    '{' -> parseObject()
                    '[' -> parseArray()
                    '"' -> parseString()
                    't' -> expect("true", true)
                    'f' -> expect("false", false)
                    'n' -> expect("null", null)
                    '-', in '0'..'9' -> parseNumber()
                    else -> throw PatchException("Unexpected JSON char '${s[pos]}' at index $pos")
                }
            }

            private fun parseObject(): MutableMap<String, Any?> {
                pos++ // '{'
                val map = LinkedHashMap<String, Any?>()
                skipWs()
                if (pos < s.length && s[pos] == '}') {
                    pos++
                    return map
                }
                while (true) {
                    skipWs()
                    if (pos >= s.length || s[pos] != '"') {
                        throw PatchException("Expected JSON object key at index $pos")
                    }
                    val key = parseString()
                    skipWs()
                    if (pos >= s.length || s[pos] != ':') {
                        throw PatchException("Expected ':' after key at index $pos")
                    }
                    pos++
                    map[key] = parseValue()
                    skipWs()
                    if (pos >= s.length) throw PatchException("Unterminated JSON object")
                    when (s[pos]) {
                        ',' -> pos++
                        '}' -> {
                            pos++
                            return map
                        }
                        else -> throw PatchException("Expected ',' or '}' at index $pos")
                    }
                }
            }

            private fun parseArray(): MutableList<Any?> {
                pos++ // '['
                val list = ArrayList<Any?>()
                skipWs()
                if (pos < s.length && s[pos] == ']') {
                    pos++
                    return list
                }
                while (true) {
                    list.add(parseValue())
                    skipWs()
                    if (pos >= s.length) throw PatchException("Unterminated JSON array")
                    when (s[pos]) {
                        ',' -> pos++
                        ']' -> {
                            pos++
                            return list
                        }
                        else -> throw PatchException("Expected ',' or ']' at index $pos")
                    }
                }
            }

            private fun parseString(): String {
                pos++ // '"'
                val sb = StringBuilder()
                while (pos < s.length) {
                    val c = s[pos++]
                    when (c) {
                        '"' -> return sb.toString()
                        '\\' -> {
                            if (pos >= s.length) throw PatchException("Unterminated JSON escape")
                            when (val esc = s[pos++]) {
                                '"', '\\', '/' -> sb.append(esc)
                                'b' -> sb.append('\b')
                                'f' -> sb.append('\u000C')
                                'n' -> sb.append('\n')
                                'r' -> sb.append('\r')
                                't' -> sb.append('\t')
                                'u' -> {
                                    if (pos + 4 > s.length) throw PatchException("Invalid unicode escape at $pos")
                                    val code = s.substring(pos, pos + 4).toInt(16)
                                    sb.append(code.toChar())
                                    pos += 4
                                }
                                else -> throw PatchException("Invalid JSON escape '\\$esc' at index ${pos - 1}")
                            }
                        }
                        else -> sb.append(c)
                    }
                }
                throw PatchException("Unterminated JSON string")
            }

            private fun parseNumber(): JsonNumber {
                val start = pos
                if (s[pos] == '-') pos++
                while (pos < s.length && s[pos] in '0'..'9') pos++
                if (pos < s.length && s[pos] == '.') {
                    pos++
                    while (pos < s.length && s[pos] in '0'..'9') pos++
                }
                if (pos < s.length && (s[pos] == 'e' || s[pos] == 'E')) {
                    pos++
                    if (pos < s.length && (s[pos] == '+' || s[pos] == '-')) pos++
                    while (pos < s.length && s[pos] in '0'..'9') pos++
                }
                return JsonNumber(s.substring(start, pos))
            }

            private fun expect(literal: String, result: Any?): Any? {
                if (!s.startsWith(literal, pos)) throw PatchException("Expected '$literal' at index $pos")
                pos += literal.length
                return result
            }

            private fun skipWs() {
                while (pos < s.length) {
                    when (s[pos]) {
                        ' ', '\t', '\n', '\r' -> pos++
                        else -> return
                    }
                }
            }
        }
    }

    private const val LAYOUT_SANITIZER_SMALI_PART_1 = """
.class public final Lapp/morphe/airtel/LayoutSanitizer;
.super Ljava/lang/Object;
.field private static final AD_PAYLOAD_OBJECT_KEYS:[Ljava/lang/String;
.field private static final API_ADOBE_TERMS:[Ljava/lang/String;
.field private static final API_LIVE_BANNER_TERMS:[Ljava/lang/String;
.field private static final API_NOTIFICATION_AD_TERMS:[Ljava/lang/String;
.field private static final API_SETTINGS_TERMS:[Ljava/lang/String;
.field private static final API_SIDE_MENU_TERMS:[Ljava/lang/String;
.field private static final DEDICATED_AD_ENDPOINTS:[Ljava/lang/String;
.field private static final HOME_SECTION_NAMES:[Ljava/lang/String;
.field private static final HOME_SECTION_SUBSTRINGS:[Ljava/lang/String;
.field private static final HOME_SUBSTRINGS:[Ljava/lang/String;
.field private static final HOME_WIDGET_PREFIXES:[Ljava/lang/String;
.field private static final HOME_WIDGET_TOKENS:[Ljava/lang/String;
.field private static final MENU_CHANNEL_TOKENS:[Ljava/lang/String;
.field private static final PROTECTED_ENDPOINT_SUBSTRINGS:[Ljava/lang/String;
.field private static final QR_MARKERS:[Ljava/lang/String;
.field private static final SIDE_MENU_SUBSTRINGS:[Ljava/lang/String;
.field private static final STRUCTURAL_LIST_KEYS:[Ljava/lang/String;
.field public static cleanBottomNav:Z
.field public static debloatHome:Z
.field public static debloatSideMenu:Z
.field public static hideQrScanner:Z
.method static constructor <clinit>()V
.locals 24
invoke-static {}, Lapp/morphe/airtel/LayoutSanitizer;->initFlags()V
const/16 v0, 0x9
new-array v1, v0, [Ljava/lang/String;
const-string v2, "nba sell vmax"
const/4 v3, 0x0
aput-object v2, v1, v3
const/4 v2, 0x1
const-string v4, "curated for you"
aput-object v4, v1, v2
const-string v5, "engagement rail"
const/4 v6, 0x2
aput-object v5, v1, v6
const-string v5, "you might like"
const/4 v7, 0x3
aput-object v5, v1, v7
const-string v5, "featuring fresh"
const/4 v8, 0x4
aput-object v5, v1, v8
const-string v5, "claim your benefits"
const/4 v9, 0x5
aput-object v5, v1, v9
const-string v5, "bank bottom sheet"
const/4 v10, 0x6
aput-object v5, v1, v10
const-string v5, "footer section"
const/4 v11, 0x7
aput-object v5, v1, v11
const-string v5, "top rail"
const/16 v12, 0x8
aput-object v5, v1, v12
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->HOME_SECTION_NAMES:[Ljava/lang/String;
const/16 v1, 0x12
new-array v5, v1, [Ljava/lang/String;
const-string v13, "recommended add on"
aput-object v13, v5, v3
const-string v13, "recommended for you"
aput-object v13, v5, v2
const-string v13, "recommended product"
aput-object v13, v5, v6
aput-object v4, v5, v7
const-string v14, "offers for you"
aput-object v14, v5, v8
const-string v14, "trustmarker"
aput-object v14, v5, v9
const-string v14, "coupon for you"
aput-object v14, v5, v10
const-string v14, "reward and benifit"
aput-object v14, v5, v11
const-string v14, "reward and benefit"
aput-object v14, v5, v12
const-string v14, "airtel safe"
aput-object v14, v5, v0
const/16 v15, 0xa
const-string v16, "safety report"
aput-object v16, v5, v15
move/from16 v17, v2
const/16 v2, 0xb
const-string v18, "postpaid advantage"
aput-object v18, v5, v2
const-string v19, "upgrade to postpaid"
move/from16 v20, v3
const/16 v3, 0xc
aput-object v19, v5, v3
move/from16 v19, v7
const/16 v7, 0xd
const-string v21, "airtel insider"
aput-object v21, v5, v7
const/16 v22, 0xe
const-string v23, "offer section"
aput-object v23, v5, v22
const/16 v22, 0xf
const-string v23, "pre-qualified loan"
aput-object v23, v5, v22
const/16 v22, 0x10
const-string v23, "1% unlimited cashback"
aput-object v23, v5, v22
const/16 v22, 0x11
const-string v23, "set hellotune"
aput-object v23, v5, v22
sput-object v5, Lapp/morphe/airtel/LayoutSanitizer;->HOME_SECTION_SUBSTRINGS:[Ljava/lang/String;
const/16 v5, 0x15
new-array v5, v5, [Ljava/lang/String;
aput-object v4, v5, v20
const-string v4, "recommended for you"
aput-object v4, v5, v17
aput-object v13, v5, v6
const-string v4, "buy airtel products"
aput-object v4, v5, v19
const-string v4, "all airtel products"
aput-object v4, v5, v8
const-string v4, "airtel finance"
aput-object v4, v5, v9
const-string v4, "new connections"
aput-object v4, v5, v10
const-string v22, "rewards & otts"
aput-object v22, v5, v11
const-string v22, "refer & get"
aput-object v22, v5, v12
const-string v22, "claim otts"
aput-object v22, v5, v0
const-string v22, "upgrade to postpaid"
aput-object v22, v5, v15
aput-object v18, v5, v2
const-string v22, "expense calculator"
aput-object v22, v5, v3
const-string v22, "adobe express"
aput-object v22, v5, v7
const/16 v22, 0xe
const-string v23, "duolingo"
aput-object v23, v5, v22
const/16 v22, 0xf
const-string v23, "data loan"
aput-object v23, v5, v22
const/16 v22, 0x10
aput-object v14, v5, v22
const/16 v22, 0x11
aput-object v16, v5, v22
const-string v22, "trustmarker"
aput-object v22, v5, v1
const/16 v22, 0x13
const-string v23, "1% unlimited cashback"
aput-object v23, v5, v22
const/16 v22, 0x14
const-string v23, "set hellotune"
aput-object v23, v5, v22
sput-object v5, Lapp/morphe/airtel/LayoutSanitizer;->HOME_SUBSTRINGS:[Ljava/lang/String;
new-array v5, v0, [Ljava/lang/String;
aput-object v4, v5, v20
const-string v22, "airtel financial services"
aput-object v22, v5, v17
const-string v22, "bank and upi"
aput-object v22, v5, v6
const-string v22, "rewards & otts"
aput-object v22, v5, v19
const-string v22, "set hellotunes"
aput-object v22, v5, v8
const-string v22, "refer and earn"
aput-object v22, v5, v9
aput-object v16, v5, v10
aput-object v14, v5, v11
aput-object v21, v5, v12
sput-object v5, Lapp/morphe/airtel/LayoutSanitizer;->SIDE_MENU_SUBSTRINGS:[Ljava/lang/String;
new-array v5, v15, [Ljava/lang/String;
aput-object v4, v5, v20
const-string v22, "airtel_finance"
aput-object v22, v5, v17
const-string v22, "rewards"
aput-object v22, v5, v6
const-string v22, "refer"
aput-object v22, v5, v19
const-string v22, "bank"
aput-object v22, v5, v8
const-string v22, "upi"
aput-object v22, v5, v9
const-string v22, "hellotune"
aput-object v22, v5, v10
const-string v22, "safety"
aput-object v22, v5, v11
const-string v22, "insider"
aput-object v22, v5, v12
const-string v22, "transaction_history"
aput-object v22, v5, v0
sput-object v5, Lapp/morphe/airtel/LayoutSanitizer;->MENU_CHANNEL_TOKENS:[Ljava/lang/String;
new-array v5, v8, [Ljava/lang/String;
const-string v22, "scan_qr"
aput-object v22, v5, v20
const-string v22, "scanqr"
aput-object v22, v5, v17
const-string v22, "scan_pay"
aput-object v22, v5, v6
const-string v22, "scan any qr"
aput-object v22, v5, v19
sput-object v5, Lapp/morphe/airtel/LayoutSanitizer;->QR_MARKERS:[Ljava/lang/String;
new-array v5, v10, [Ljava/lang/String;
const-string v22, "serviceslanding/v1/list"
aput-object v22, v5, v20
const-string v22, "widgets/serviceslanding"
aput-object v22, v5, v17
const-string v22, "widgets/subscriptions"
aput-object v22, v5, v6
const-string v22, "prepaid/v1/detail"
aput-object v22, v5, v19
const-string v22, "irpackcarddetail"
aput-object v22, v5, v8
const-string v22, "prepaidaddonwidget"
aput-object v22, v5, v9
sput-object v5, Lapp/morphe/airtel/LayoutSanitizer;->PROTECTED_ENDPOINT_SUBSTRINGS:[Ljava/lang/String;
new-array v1, v1, [Ljava/lang/String;
const-string v5, "adtech.wynk.in"
aput-object v5, v1, v20
const-string v5, "/airtel/adspot/"
aput-object v5, v1, v17
const-string v5, "services/widgets/recommendedaddons"
aput-object v5, v1, v6
const-string v5, "multiads"
aput-object v5, v1, v19
const-string v5, "manage/v1/ads"
aput-object v5, v1, v8
const-string v5, "manage/v2/ads"
aput-object v5, v1, v9
const-string v5, "manage/v3/ads"
aput-object v5, v1, v10
const-string v5, "growthinventory"
aput-object v5, v1, v11
const-string v5, "servicelanding/v1/offers"
aput-object v5, v1, v12
const-string v5, "servicelanding/offers/v1"
aput-object v5, v1, v0
const-string v5, "manage/v1/offers"
aput-object v5, v1, v15
const-string v5, "manage/v2/offers"
aput-object v5, v1, v2
const-string v5, "manage/v3/offers"
aput-object v5, v1, v3
const-string v5, "commonrechargehomeoffers"
aput-object v5, v1, v7
const/16 v5, 0xe
const-string v22, "clp/serve/recommendedaddons"
aput-object v22, v1, v5
const/16 v5, 0xf
const-string v22, "clp/serve/upsellclp"
aput-object v22, v1, v5
const/16 v5, 0x10
const-string v22, "pay/v1/getcuratedsection"
aput-object v22, v1, v5
const/16 v5, 0x11
const-string v22, "pay/v1/getoffers"
aput-object v22, v1, v5
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->DEDICATED_AD_ENDPOINTS:[Ljava/lang/String;
new-array v1, v0, [Ljava/lang/String;
const-string v5, "ad"
aput-object v5, v1, v20
const-string v5, "ads"
aput-object v5, v1, v17
const-string v5, "adspot"
aput-object v5, v1, v6
const-string v5, "creative"
aput-object v5, v1, v19
const-string v5, "creatives"
aput-object v5, v1, v8
const-string v5, "banner"
aput-object v5, v1, v9
const-string v5, "banners"
aput-object v5, v1, v10
const-string v5, "campaign"
aput-object v5, v1, v11
const-string v5, "campaigns"
aput-object v5, v1, v12
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->AD_PAYLOAD_OBJECT_KEYS:[Ljava/lang/String;
new-array v1, v15, [Ljava/lang/String;
aput-object v16, v1, v20
const-string v5, "about airtel"
aput-object v5, v1, v17
const-string v5, "transaction history"
aput-object v5, v1, v6
const-string v5, "bank and upi"
aput-object v5, v1, v19
const-string v5, "airtel financial"
aput-object v5, v1, v8
aput-object v21, v1, v9
const-string v5, "refer and earn"
aput-object v5, v1, v10
const-string v5, "set hellotunes"
aput-object v5, v1, v11
const-string v5, "rewards & otts"
aput-object v5, v1, v12
aput-object v4, v1, v0
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->API_SIDE_MENU_TERMS:[Ljava/lang/String;
new-array v1, v6, [Ljava/lang/String;
const-string v4, "adobe express"
aput-object v4, v1, v20
const-string v4, "claim free adobe"
aput-object v4, v1, v17
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->API_ADOBE_TERMS:[Ljava/lang/String;
new-array v1, v2, [Ljava/lang/String;
const-string v4, "pages"
aput-object v4, v1, v20
const-string v4, "layouts"
aput-object v4, v1, v17
const-string v4, "sections"
aput-object v4, v1, v6
const-string v4, "widgets"
aput-object v4, v1, v19
const-string v4, "widgetContainers"
aput-object v4, v1, v8
const-string v4, "items"
aput-object v4, v1, v9
const-string v4, "quickActions"
aput-object v4, v1, v10
const-string v4, "actions"
aput-object v4, v1, v11
const-string v4, "buttons"
aput-object v4, v1, v12
const-string v4, "data"
aput-object v4, v1, v0
const-string v4, "response"
aput-object v4, v1, v15
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->STRUCTURAL_LIST_KEYS:[Ljava/lang/String;
new-array v1, v8, [Ljava/lang/String;
const-string v4, "payments & bank"
aput-object v4, v1, v20
const-string v4, "payments and bank"
aput-object v4, v1, v17
const-string v4, "airtel privacy center"
aput-object v4, v1, v6
const-string v4, "privacy center"
aput-object v4, v1, v19
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->API_SETTINGS_TERMS:[Ljava/lang/String;
new-array v1, v3, [Ljava/lang/String;
const-string v4, "pre-qualified"
aput-object v4, v1, v20
const-string v4, "in 30 mins"
aput-object v4, v1, v17
const-string v4, "1000000"
aput-object v4, v1, v6
const-string v4, "loan"
aput-object v4, v1, v19
const-string v4, "refer to claim"
aput-object v4, v1, v8
const-string v4, "monthly savings"
aput-object v4, v1, v9
const-string v4, "credit card"
aput-object v4, v1, v10
const-string v4, "cashback"
aput-object v4, v1, v11
const-string v4, "adobe express"
aput-object v4, v1, v12
const-string v4, "airtel finance"
aput-object v4, v1, v0
const-string v4, "axis bank"
aput-object v4, v1, v15
const-string v4, "personal loan"
aput-object v4, v1, v2
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->API_NOTIFICATION_AD_TERMS:[Ljava/lang/String;
new-array v1, v7, [Ljava/lang/String;
aput-object v14, v1, v20
aput-object v16, v1, v17
const-string v4, "unlock the postpaid"
aput-object v4, v1, v6
aput-object v18, v1, v19
aput-object v21, v1, v8
const-string v4, "airtel finance"
aput-object v4, v1, v9
const-string v4, "axis bank credit card"
aput-object v4, v1, v10
aput-object v13, v1, v11
const-string v4, "1% unlimited cashback"
aput-object v4, v1, v12
const-string v4, "upgrade to postpaid"
aput-object v4, v1, v0
const-string v0, "set hellotune"
aput-object v0, v1, v15
const-string v0, "refer & earn"
aput-object v0, v1, v2
const-string v0, "refer and earn"
aput-object v0, v1, v3
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->API_LIVE_BANNER_TERMS:[Ljava/lang/String;
const/16 v0, 0x16
new-array v1, v0, [Ljava/lang/String;
const/4 v0, 0x0
const-string v2, "airgrowthinventory"
aput-object v2, v1, v0
const/4 v0, 0x1
const-string v2, "moneyairgrowthinventory"
aput-object v2, v1, v0
const/4 v0, 0x2
const-string v2, "airillustrativegridwidget"
aput-object v2, v1, v0
const/4 v0, 0x3
const-string v2, "airengagementrailwidget"
aput-object v2, v1, v0
const/4 v0, 0x4
const-string v2, "airfamilyupsellinventorywidget"
aput-object v2, v1, v0
const/4 v0, 0x5
const-string v2, "airfloatinggrowthcardwidget"
aput-object v2, v1, v0
const/4 v0, 0x6
const-string v2, "managenbasell"
aput-object v2, v1, v0
const/4 v0, 0x7
const-string v2, "managerewards"
aput-object v2, v1, v0
const/16 v0, 0x8
const-string v2, "managetoprail"
aput-object v2, v1, v0
const/16 v0, 0x9
const-string v2, "autoscrollwidget"
aput-object v2, v1, v0
const/16 v0, 0xa
const-string v2, "airingresscardv2widget"
aput-object v2, v1, v0
const/16 v0, 0xb
const-string v2, "airoffer"
aput-object v2, v1, v0
const/16 v0, 0xc
const-string v2, "offercardwidget"
aput-object v2, v1, v0
const/16 v0, 0xd
const-string v2, "airimagebannerwidget"
aput-object v2, v1, v0
const/16 v0, 0xe
const-string v2, "airnba"
aput-object v2, v1, v0
const/16 v0, 0xf
const-string v2, "airloan"
aput-object v2, v1, v0
const/16 v0, 0x10
const-string v2, "aircreditcardslistwidget"
aput-object v2, v1, v0
const/16 v0, 0x11
const-string v2, "airscratchcardwidget"
aput-object v2, v1, v0
const/16 v0, 0x12
const-string v2, "bannerswidget"
aput-object v2, v1, v0
const/16 v0, 0x13
const-string v2, "thanksbenefitsbannerwidget"
aput-object v2, v1, v0
const/16 v0, 0x14
const-string v2, "rechargestopadds"
aput-object v2, v1, v0
const/16 v0, 0x15
const-string v2, "prepurchaseplayvideoadwidget"
aput-object v2, v1, v0
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->HOME_WIDGET_PREFIXES:[Ljava/lang/String;
const/4 v0, 0x6
new-array v1, v0, [Ljava/lang/String;
const/4 v0, 0x0
const-string v2, "adspot"
aput-object v2, v1, v0
const/4 v0, 0x1
const-string v2, "wynkad"
aput-object v2, v1, v0
const/4 v0, 0x2
const-string v2, "bannerad"
aput-object v2, v1, v0
const/4 v0, 0x3
const-string v2, "vmax"
aput-object v2, v1, v0
const/4 v0, 0x4
const-string v2, "adbanner"
aput-object v2, v1, v0
const/4 v0, 0x5
const-string v2, "adview"
aput-object v2, v1, v0
sput-object v1, Lapp/morphe/airtel/LayoutSanitizer;->HOME_WIDGET_TOKENS:[Ljava/lang/String;
return-void
.end method
.method private constructor <init>()V
.locals 0
invoke-direct {p0}, Ljava/lang/Object;-><init>()V
return-void
.end method
.method private static bannerItemMatches(Lorg/json/JSONObject;I)Z
.locals 7
const/4 v0, 0x0
const/4 v1, 0x4
if-le p1, v1, :cond_0
return v0
:cond_0
const/16 v2, 0xa
new-array v3, v2, [Ljava/lang/String;
const-string v4, "text"
aput-object v4, v3, v0
const-string v4, "title"
const/4 v5, 0x1
aput-object v4, v3, v5
const/4 v4, 0x2
const-string v6, "heading"
aput-object v6, v3, v4
const/4 v4, 0x3
const-string v6, "subTitle"
aput-object v6, v3, v4
const-string v4, "subtitle"
aput-object v4, v3, v1
const/4 v1, 0x5
const-string v4, "imageUrl"
aput-object v4, v3, v1
const/4 v1, 0x6
const-string v4, "label"
aput-object v4, v3, v1
const/4 v1, 0x7
const-string v4, "name"
aput-object v4, v3, v1
const/16 v1, 0x8
const-string v4, "sectionName"
aput-object v4, v3, v1
const/16 v1, 0x9
const-string v4, "widgetContainerName"
aput-object v4, v3, v1
move v1, v0
:goto_0
if-ge v1, v2, :cond_2
aget-object v4, v3, v1
invoke-virtual {p0, v4}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v4
instance-of v6, v4, Ljava/lang/String;
if-eqz v6, :cond_1
check-cast v4, Ljava/lang/String;
sget-object v6, Lapp/morphe/airtel/LayoutSanitizer;->API_LIVE_BANNER_TERMS:[Ljava/lang/String;
invoke-static {v4, v6}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_1
return v5
:cond_1
add-int/lit8 v1, v1, 0x1
goto :goto_0
:cond_2
invoke-virtual {p0}, Lorg/json/JSONObject;->names()Lorg/json/JSONArray;
move-result-object v1
if-nez v1, :cond_3
return v0
:cond_3
move v2, v0
:goto_1
invoke-virtual {v1}, Lorg/json/JSONArray;->length()I
move-result v3
if-ge v2, v3, :cond_6
const/4 v3, 0x0
invoke-virtual {v1, v2, v3}, Lorg/json/JSONArray;->optString(ILjava/lang/String;)Ljava/lang/String;
move-result-object v3
if-eqz v3, :cond_5
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isSkippedContainerKey(Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_4
goto :goto_2
:cond_4
invoke-virtual {p0, v3}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v3
instance-of v4, v3, Lorg/json/JSONObject;
if-eqz v4, :cond_5
check-cast v3, Lorg/json/JSONObject;
add-int/lit8 v4, p1, 0x1
invoke-static {v3, v4}, Lapp/morphe/airtel/LayoutSanitizer;->bannerItemMatches(Lorg/json/JSONObject;I)Z
move-result v3
if-eqz v3, :cond_5
return v5
:cond_5
:goto_2
add-int/lit8 v2, v2, 0x1
goto :goto_1
:cond_6
return v0
.end method
.method private static clearAllArraysInObject(Lorg/json/JSONObject;)Z
.locals 8
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
nop
invoke-virtual {p0}, Lorg/json/JSONObject;->names()Lorg/json/JSONArray;
move-result-object v0
const/4 v1, 0x0
if-nez v0, :cond_0
return v1
:cond_0
move v2, v1
:goto_0
invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
move-result v3
if-ge v1, v3, :cond_6
const/4 v3, 0x0
invoke-virtual {v0, v1, v3}, Lorg/json/JSONArray;->optString(ILjava/lang/String;)Ljava/lang/String;
move-result-object v3
if-nez v3, :cond_1
goto :goto_1
:cond_1
invoke-virtual {p0, v3}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v4
instance-of v5, v4, Lorg/json/JSONObject;
const/4 v6, 0x1
if-eqz v5, :cond_2
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isAdPayloadObjectKey(Ljava/lang/String;)Z
move-result v7
if-eqz v7, :cond_2
invoke-virtual {p0, v3}, Lorg/json/JSONObject;->remove(Ljava/lang/String;)Ljava/lang/Object;
move v2, v6
goto :goto_1
:cond_2
instance-of v7, v4, Lorg/json/JSONArray;
if-eqz v7, :cond_4
check-cast v4, Lorg/json/JSONArray;
invoke-virtual {v4}, Lorg/json/JSONArray;->length()I
move-result v4
if-lez v4, :cond_3
new-instance v2, Lorg/json/JSONArray;
invoke-direct {v2}, Lorg/json/JSONArray;-><init>()V
invoke-virtual {p0, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
move v2, v6
:cond_3
goto :goto_1
:cond_4
if-eqz v5, :cond_3
check-cast v4, Lorg/json/JSONObject;
invoke-static {v4}, Lapp/morphe/airtel/LayoutSanitizer;->clearAllArraysInObject(Lorg/json/JSONObject;)Z
move-result v3
if-eqz v3, :cond_5
move v2, v6
:cond_5
:goto_1
add-int/lit8 v1, v1, 0x1
goto :goto_0
:cond_6
return v2
.end method
.method private static containsAdobeRecursive(Ljava/lang/Object;I)Z
.locals 6
const/16 v0, 0x8
const/4 v1, 0x0
if-gt p1, v0, :cond_a
if-nez p0, :cond_0
goto :goto_3
:cond_0
instance-of v0, p0, Ljava/lang/String;
if-eqz v0, :cond_1
check-cast p0, Ljava/lang/String;
sget-object p1, Lapp/morphe/airtel/LayoutSanitizer;->API_ADOBE_TERMS:[Ljava/lang/String;
invoke-static {p0, p1}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result p0
return p0
:cond_1
instance-of v0, p0, Lorg/json/JSONObject;
const/4 v2, 0x1
if-eqz v0, :cond_6
check-cast p0, Lorg/json/JSONObject;
invoke-virtual {p0}, Lorg/json/JSONObject;->names()Lorg/json/JSONArray;
move-result-object v0
if-nez v0, :cond_2
return v1
:cond_2
move v3, v1
:goto_0
invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
move-result v4
if-ge v3, v4, :cond_5
const/4 v4, 0x0
invoke-virtual {v0, v3, v4}, Lorg/json/JSONArray;->optString(ILjava/lang/String;)Ljava/lang/String;
move-result-object v4
if-nez v4, :cond_3
goto :goto_1
:cond_3
invoke-virtual {p0, v4}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v4
add-int/lit8 v5, p1, 0x1
invoke-static {v4, v5}, Lapp/morphe/airtel/LayoutSanitizer;->containsAdobeRecursive(Ljava/lang/Object;I)Z
move-result v4
if-eqz v4, :cond_4
return v2
:cond_4
:goto_1
add-int/lit8 v3, v3, 0x1
goto :goto_0
:cond_5
return v1
:cond_6
instance-of v0, p0, Lorg/json/JSONArray;
if-eqz v0, :cond_9
check-cast p0, Lorg/json/JSONArray;
move v0, v1
:goto_2
invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
move-result v3
if-ge v0, v3, :cond_8
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->opt(I)Ljava/lang/Object;
move-result-object v3
add-int/lit8 v4, p1, 0x1
invoke-static {v3, v4}, Lapp/morphe/airtel/LayoutSanitizer;->containsAdobeRecursive(Ljava/lang/Object;I)Z
move-result v3
if-eqz v3, :cond_7
return v2
:cond_7
add-int/lit8 v0, v0, 0x1
goto :goto_2
:cond_8
return v1
:cond_9
return v1
:cond_a
:goto_3
return v1
.end method
.method private static containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
.locals 4
sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p0
array-length v0, p1
const/4 v1, 0x0
move v2, v1
:goto_0
if-ge v2, v0, :cond_1
aget-object v3, p1, v2
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-eqz v3, :cond_0
const/4 p0, 0x1
return p0
:cond_0
add-int/lit8 v2, v2, 0x1
goto :goto_0
:cond_1
return v1
.end method
.method private static containsAnyInLower(Ljava/lang/String;[Ljava/lang/String;)Z
.locals 4
array-length v0, p1
const/4 v1, 0x0
move v2, v1
:goto_0
if-ge v2, v0, :cond_1
aget-object v3, p1, v2
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-eqz v3, :cond_0
const/4 p0, 0x1
return p0
:cond_0
add-int/lit8 v2, v2, 0x1
goto :goto_0
:cond_1
return v1
.end method
.method public static filterBottomNavDetails([Lcom/myairtelapp/data/dto/newHome/Details;)[Lcom/myairtelapp/data/dto/newHome/Details;
.locals 7
if-nez p0, :cond_0
const/4 p0, 0x0
return-object p0
:cond_0
new-instance v0, Ljava/util/ArrayList;
invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
array-length v1, p0
const/4 v2, 0x0
move v3, v2
:goto_0
if-ge v3, v1, :cond_4
aget-object v4, p0, v3
if-nez v4, :cond_1
goto :goto_1
:cond_1
invoke-virtual {v4}, Lcom/myairtelapp/data/dto/newHome/Details;->getTabName()Ljava/lang/String;
move-result-object v5
if-eqz v5, :cond_3
const-string v6, "manage"
invoke-virtual {v6, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v6
if-nez v6, :cond_2
const-string v6, "help"
invoke-virtual {v6, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v5
if-eqz v5, :cond_3
:cond_2
invoke-virtual {v0, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
:cond_3
:goto_1
add-int/lit8 v3, v3, 0x1
goto :goto_0
:cond_4
new-array p0, v2, [Lcom/myairtelapp/data/dto/newHome/Details;
invoke-virtual {v0, p0}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;
move-result-object p0
check-cast p0, [Lcom/myairtelapp/data/dto/newHome/Details;
return-object p0
.end method
.method private static filterQueryParamsChannels(Lorg/json/JSONObject;)Z
.locals 10
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
const-string v0, "channels"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v1
instance-of v2, v1, Ljava/lang/String;
const/4 v3, 0x0
if-nez v2, :cond_0
return v3
:cond_0
check-cast v1, Ljava/lang/String;
const-string v2, ","
invoke-virtual {v1, v2}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
move-result-object v1
new-instance v2, Ljava/lang/StringBuilder;
invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V
nop
array-length v4, v1
move v5, v3
move v6, v5
:goto_0
const/4 v7, 0x1
if-ge v5, v4, :cond_3
aget-object v8, v1, v5
sget-object v9, Lapp/morphe/airtel/LayoutSanitizer;->MENU_CHANNEL_TOKENS:[Ljava/lang/String;
invoke-static {v8, v9}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v9
if-eqz v9, :cond_1
nop
move v6, v7
goto :goto_1
:cond_1
invoke-virtual {v2}, Ljava/lang/StringBuilder;->length()I
move-result v7
if-lez v7, :cond_2
const/16 v7, 0x2c
invoke-virtual {v2, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;
:cond_2
invoke-virtual {v2, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
:goto_1
add-int/lit8 v5, v5, 0x1
goto :goto_0
:cond_3
if-nez v6, :cond_4
return v3
:cond_4
invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
move-result-object v1
invoke-virtual {p0, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
return v7
.end method
.method private static filterSearchTextsField(Lorg/json/JSONObject;)Z
.locals 10
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
const-string v0, "texts"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v1
instance-of v2, v1, Ljava/lang/String;
const/4 v3, 0x0
if-nez v2, :cond_0
return v3
:cond_0
check-cast v1, Ljava/lang/String;
sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {v1, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object v2
const-string v4, "search"
invoke-virtual {v2, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v2
if-nez v2, :cond_1
return v3
:cond_1
const-string v2, ","
invoke-virtual {v1, v2}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
move-result-object v1
new-instance v2, Ljava/lang/StringBuilder;
invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V
nop
array-length v4, v1
move v5, v3
move v6, v5
:goto_0
const/4 v7, 0x1
if-ge v5, v4, :cond_4
aget-object v8, v1, v5
invoke-static {v8}, Lapp/morphe/airtel/LayoutSanitizer;->isSearchPlaceholderToStrip(Ljava/lang/String;)Z
move-result v9
if-eqz v9, :cond_2
nop
move v6, v7
goto :goto_1
:cond_2
invoke-virtual {v2}, Ljava/lang/StringBuilder;->length()I
move-result v7
if-lez v7, :cond_3
const/16 v7, 0x2c
invoke-virtual {v2, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;
:cond_3
invoke-virtual {v2, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
:goto_1
add-int/lit8 v5, v5, 0x1
goto :goto_0
:cond_4
if-nez v6, :cond_5
return v3
:cond_5
invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
move-result-object v1
invoke-virtual {p0, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
return v7
.end method
.method private static hasStructuralListKeys(Lorg/json/JSONObject;)Z
.locals 5
sget-object v0, Lapp/morphe/airtel/LayoutSanitizer;->STRUCTURAL_LIST_KEYS:[Ljava/lang/String;
array-length v1, v0
const/4 v2, 0x0
move v3, v2
:goto_0
if-ge v3, v1, :cond_1
aget-object v4, v0, v3
invoke-virtual {p0, v4}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_0
const/4 p0, 0x1
return p0
:cond_0
add-int/lit8 v3, v3, 0x1
goto :goto_0
:cond_1
return v2
.end method
.method private static initFlags()V
.locals 1
const/4 v0, 0x0
sput-boolean v0, Lapp/morphe/airtel/LayoutSanitizer;->cleanBottomNav:Z
sput-boolean v0, Lapp/morphe/airtel/LayoutSanitizer;->hideQrScanner:Z
sput-boolean v0, Lapp/morphe/airtel/LayoutSanitizer;->debloatHome:Z
sput-boolean v0, Lapp/morphe/airtel/LayoutSanitizer;->debloatSideMenu:Z
return-void
.end method
.method private static isAdPayloadObjectKey(Ljava/lang/String;)Z
.locals 5
sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p0
sget-object v0, Lapp/morphe/airtel/LayoutSanitizer;->AD_PAYLOAD_OBJECT_KEYS:[Ljava/lang/String;
array-length v1, v0
const/4 v2, 0x0
move v3, v2
:goto_0
if-ge v3, v1, :cond_1
aget-object v4, v0, v3
invoke-virtual {v4, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v4
if-eqz v4, :cond_0
const/4 p0, 0x1
return p0
:cond_0
add-int/lit8 v3, v3, 0x1
goto :goto_0
:cond_1
return v2
.end method
.method private static isBankCardWidget(Lorg/json/JSONObject;)Z
.locals 4
const-string v0, "widgetContainerName"
const-string v1, ""
invoke-virtual {p0, v0, v1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v0
const-string v2, "bank card"
invoke-virtual {v2, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v2
const/4 v3, 0x1
if-nez v2, :cond_2
const-string v2, "BANKWIDGET"
invoke-virtual {v2, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-eqz v0, :cond_0
goto :goto_0
:cond_0
const-string v0, "uiAttributes"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
move-result-object p0
if-eqz p0, :cond_1
const-string v0, "jsonToParse"
invoke-virtual {p0, v0, v1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object p0
sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p0
const-string v0, "apb.png"
invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p0
if-eqz p0, :cond_1
return v3
:cond_1
const/4 p0, 0x0
return p0
:cond_2
:goto_0
return v3
.end method
.method private static isBottomNavTargetName(Ljava/lang/String;)Z
.locals 2
const/4 v0, 0x0
if-eqz p0, :cond_3
invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z
move-result v1
if-eqz v1, :cond_0
goto :goto_0
:cond_0
sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p0
const-string v1, "paytab"
invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v1
if-nez v1, :cond_1
const-string v1, "shoptab"
invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v1
if-nez v1, :cond_1
const-string v1, "money"
invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v1
if-nez v1, :cond_1
const-string v1, "shop"
invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v1
if-nez v1, :cond_1
const-string v1, "money_tab"
invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result p0
if-eqz p0, :cond_2
:cond_1
const/4 v0, 0x1
:cond_2
return v0
:cond_3
:goto_0
return v0
.end method
.method private static isDedicatedAdEndpoint(Ljava/lang/String;)Z
.locals 5
sget-object v0, Lapp/morphe/airtel/LayoutSanitizer;->DEDICATED_AD_ENDPOINTS:[Ljava/lang/String;
array-length v1, v0
const/4 v2, 0x0
move v3, v2
:goto_0
if-ge v3, v1, :cond_1
aget-object v4, v0, v3
invoke-virtual {p0, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v4
if-eqz v4, :cond_0
const/4 p0, 0x1
return p0
:cond_0
add-int/lit8 v3, v3, 0x1
goto :goto_0
:cond_1
return v2
.end method
.method private static isDirectAdobeCard(Lorg/json/JSONObject;)Z
.locals 7
const/4 v0, 0x7
new-array v1, v0, [Ljava/lang/String;
const-string v2, "title"
const/4 v3, 0x0
aput-object v2, v1, v3
const-string v2, "label"
const/4 v4, 0x1
aput-object v2, v1, v4
const/4 v2, 0x2
const-string v5, "heading"
aput-object v5, v1, v2
const/4 v2, 0x3
const-string v5, "name"
aput-object v5, v1, v2
const/4 v2, 0x4
const-string v5, "text"
aput-object v5, v1, v2
const/4 v2, 0x5
const-string v5, "subTitle"
aput-object v5, v1, v2
const/4 v2, 0x6
const-string v5, "subtitle"
aput-object v5, v1, v2
move v2, v3
:goto_0
if-ge v2, v0, :cond_1
aget-object v5, v1, v2
invoke-virtual {p0, v5}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v5
instance-of v6, v5, Ljava/lang/String;
if-eqz v6, :cond_0
check-cast v5, Ljava/lang/String;
sget-object v6, Lapp/morphe/airtel/LayoutSanitizer;->API_ADOBE_TERMS:[Ljava/lang/String;
invoke-static {v5, v6}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v5
if-eqz v5, :cond_0
return v4
:cond_0
add-int/lit8 v2, v2, 0x1
goto :goto_0
:cond_1
return v3
.end method
.method private static isDisplayTextKey(Ljava/lang/String;)Z
.locals 1
const-string v0, "title"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "heading"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "text"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "label"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "sectionName"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "widgetContainerName"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "analyticsSubsection"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result p0
if-eqz p0, :cond_0
goto :goto_0
:cond_0
const/4 p0, 0x0
goto :goto_1
:cond_1
:goto_0
const/4 p0, 0x1
:goto_1
return p0
.end method
.method private static isNonLayoutKey(Ljava/lang/String;)Z
.locals 1
const-string v0, "api"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "apiList"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "analyticsEvents"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "disabledAttributes"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result p0
if-eqz p0, :cond_0
goto :goto_0
:cond_0
const/4 p0, 0x0
goto :goto_1
:cond_1
:goto_0
const/4 p0, 0x1
:goto_1
return p0
.end method
.method private static isProtectedEndpoint(Ljava/lang/String;)Z
.locals 5
sget-object v0, Lapp/morphe/airtel/LayoutSanitizer;->PROTECTED_ENDPOINT_SUBSTRINGS:[Ljava/lang/String;
array-length v1, v0
const/4 v2, 0x0
move v3, v2
:goto_0
if-ge v3, v1, :cond_1
aget-object v4, v0, v3
invoke-virtual {p0, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v4
if-eqz v4, :cond_0
const/4 p0, 0x1
return p0
:cond_0
add-int/lit8 v3, v3, 0x1
goto :goto_0
:cond_1
return v2
.end method
.method private static isSearchPlaceholderToStrip(Ljava/lang/String;)Z
.locals 2
const/4 v0, 0x0
if-nez p0, :cond_0
return v0
:cond_0
sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p0
const-string v1, "search"
invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v1
if-nez v1, :cond_1
return v0
:cond_1
const-string v1, "loan"
invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v1
if-nez v1, :cond_2
const-string v1, "credit card"
invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v1
if-nez v1, :cond_2
const-string v1, "emi card"
invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v1
if-nez v1, :cond_2
const-string v1, "fixed deposit"
invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v1
if-nez v1, :cond_2
const-string v1, "claim free ai tool"
invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v1
if-nez v1, :cond_2
const-string v1, "\"fd\""
invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v1
if-nez v1, :cond_2
const-string v1, " fd "
invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p0
if-eqz p0, :cond_3
:cond_2
const/4 v0, 0x1
:cond_3
return v0
.end method
.method private static isSideMenuPayload(Ljava/lang/String;Ljava/lang/String;)Z
.locals 2
const/4 v0, 0x1
if-eqz p0, :cond_0
sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p0
const-string v1, "menu"
invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p0
if-eqz p0, :cond_0
return v0
:cond_0
sget-object p0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p1, p0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p0
const-string p1, "menu_v2"
invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p1
if-nez p1, :cond_2
const-string p1, "accordionwidget"
invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p1
if-nez p1, :cond_2
const-string p1, "profilecardsection"
invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p1
if-nez p1, :cond_2
const-string p1, "my active services"
invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p1
if-nez p1, :cond_2
const-string p1, "about airtel"
invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p1
if-nez p1, :cond_2
const-string p1, "orders & requests"
invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p1
if-nez p1, :cond_2
const-string p1, "airtel financial services"
invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p1
if-nez p1, :cond_2
const-string p1, "airtel insider"
invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p0
if-eqz p0, :cond_1
goto :goto_0
:cond_1
const/4 v0, 0x0
goto :goto_1
:cond_2
:goto_0
nop
:goto_1
return v0
.end method
.method private static isSkippedContainerKey(Ljava/lang/String;)Z
.locals 1
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->isNonLayoutKey(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "widgetContainers"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "sections"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "pages"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "layouts"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "listData"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "tiles"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "items"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "children"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "subItems"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "rightIcons"
invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result p0
if-eqz p0, :cond_0
goto :goto_0
:cond_0
const/4 p0, 0x0
goto :goto_1
:cond_1
:goto_0
const/4 p0, 0x1
:goto_1
return p0
.end method
.method private static isUrlLikeKey(Ljava/lang/String;)Z
.locals 1
const-string v0, "url"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "iuri"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "uri"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "ctaUrl"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "actionImageUrl"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "imageUrl"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "backgroundImage"
invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result p0
if-eqz p0, :cond_0
goto :goto_0
:cond_0
const/4 p0, 0x0
goto :goto_1
:cond_1
:goto_0
const/4 p0, 0x1
:goto_1
return p0
.end method
.method private static isUrlLikeValue(Ljava/lang/String;)Z
.locals 1
sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p0
const-string v0, "http://"
invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "https://"
invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "app/"
invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_1
const-string v0, "myairtel://"
invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result p0
if-eqz p0, :cond_0
goto :goto_0
:cond_0
const/4 p0, 0x0
goto :goto_1
:cond_1
:goto_0
const/4 p0, 0x1
:goto_1
return p0
.end method
.method private static matchesBottomNav(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)Z
.locals 3
invoke-static {p1}, Lapp/morphe/airtel/LayoutSanitizer;->isBottomNavTargetName(Ljava/lang/String;)Z
move-result p1
const/4 v0, 0x1
if-nez p1, :cond_3
invoke-static {p2}, Lapp/morphe/airtel/LayoutSanitizer;->isBottomNavTargetName(Ljava/lang/String;)Z
move-result p1
if-eqz p1, :cond_0
goto :goto_0
:cond_0
const-string p1, "templateKey"
const-string p2, ""
invoke-virtual {p0, p1, p2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object p1
sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p1, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p1
const-string v1, "widgetName"
invoke-virtual {p0, v1, p2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v1
sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {v1, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object v1
const-string v2, "bottomtab"
invoke-virtual {p1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result p1
if-nez p1, :cond_1
invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result p1
if-eqz p1, :cond_2
:cond_1
const-string p1, "dataAttributes"
invoke-virtual {p0, p1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
move-result-object p0
if-eqz p0, :cond_2
const-string p1, "page"
invoke-virtual {p0, p1, p2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object p0
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->isBottomNavTargetName(Ljava/lang/String;)Z
move-result p0
if-eqz p0, :cond_2
return v0
:cond_2
const/4 p0, 0x0
return p0
:cond_3
:goto_0
return v0
.end method
.method private static matchesHomeTarget(Lorg/json/JSONObject;Ljava/lang/String;)Z
.locals 7
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->isBankCardWidget(Lorg/json/JSONObject;)Z
move-result v0
const/4 v1, 0x1
if-eqz v0, :cond_0
return v1
:cond_0
const-string v0, "widgetName"
const-string v2, ""
invoke-virtual {p0, v0, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v0
invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
move-result v2
const/4 v3, 0x0
if-nez v2, :cond_2
sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {v0, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object v0
sget-object v2, Lapp/morphe/airtel/LayoutSanitizer;->HOME_WIDGET_PREFIXES:[Ljava/lang/String;
array-length v4, v2
move v5, v3
:goto_0
if-ge v5, v4, :cond_token_init
aget-object v6, v2, v5
invoke-virtual {v0, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result v6
if-eqz v6, :cond_1
return v1
:cond_1
add-int/lit8 v5, v5, 0x1
goto :goto_0
:cond_token_init
sget-object v2, Lapp/morphe/airtel/LayoutSanitizer;->HOME_WIDGET_TOKENS:[Ljava/lang/String;
array-length v4, v2
move v5, v3
:goto_token
if-ge v5, v4, :cond_2
aget-object v6, v2, v5
invoke-virtual {v0, v6}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v6
if-eqz v6, :cond_token_next
return v1
:cond_token_next
add-int/lit8 v5, v5, 0x1
goto :goto_token
:cond_2
invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z
move-result v0
if-nez v0, :cond_6
sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p1, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p1
sget-object v0, Lapp/morphe/airtel/LayoutSanitizer;->HOME_SECTION_NAMES:[Ljava/lang/String;
array-length v2, v0
move v4, v3
:goto_1
if-ge v4, v2, :cond_4
aget-object v5, v0, v4
invoke-virtual {v5, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v5
if-eqz v5, :cond_3
return v1
:cond_3
add-int/lit8 v4, v4, 0x1
goto :goto_1
:cond_4
sget-object v0, Lapp/morphe/airtel/LayoutSanitizer;->HOME_SECTION_SUBSTRINGS:[Ljava/lang/String;
array-length v2, v0
move v4, v3
:goto_2
if-ge v4, v2, :cond_6
aget-object v5, v0, v4
invoke-virtual {p1, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v5
if-eqz v5, :cond_5
return v1
:cond_5
add-int/lit8 v4, v4, 0x1
goto :goto_2
:cond_6
invoke-static {p0, v3}, Lapp/morphe/airtel/LayoutSanitizer;->metadataMatchesHome(Lorg/json/JSONObject;I)Z
move-result p0
return p0
.end method
"""

    private const val LAYOUT_SANITIZER_SMALI_PART_2 = """
.method private static metadataMatchesHome(Lorg/json/JSONObject;I)Z
.locals 8
const/4 v0, 0x5
const/4 v1, 0x0
if-le p1, v0, :cond_0
return v1
:cond_0
const-string v0, "widgetName"
const-string v2, ""
invoke-virtual {p0, v0, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v0
const-string v3, "templateKey"
invoke-virtual {p0, v3, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v2
const-string v3, "MoneyCard"
invoke-virtual {v3, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
const/4 v4, 0x1
if-nez v0, :cond_c
invoke-virtual {v3, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-eqz v0, :cond_1
goto/16 :goto_3
:cond_1
invoke-virtual {p0}, Lorg/json/JSONObject;->names()Lorg/json/JSONArray;
move-result-object v0
if-nez v0, :cond_2
return v1
:cond_2
move v2, v1
:goto_0
invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
move-result v3
if-ge v2, v3, :cond_b
const/4 v3, 0x0
invoke-virtual {v0, v2, v3}, Lorg/json/JSONArray;->optString(ILjava/lang/String;)Ljava/lang/String;
move-result-object v3
if-eqz v3, :cond_a
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isSkippedContainerKey(Ljava/lang/String;)Z
move-result v5
if-nez v5, :cond_a
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isUrlLikeKey(Ljava/lang/String;)Z
move-result v5
if-eqz v5, :cond_3
goto :goto_2
:cond_3
invoke-virtual {p0, v3}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v5
instance-of v6, v5, Ljava/lang/String;
if-eqz v6, :cond_7
check-cast v5, Ljava/lang/String;
invoke-static {v5}, Lapp/morphe/airtel/LayoutSanitizer;->isUrlLikeValue(Ljava/lang/String;)Z
move-result v6
if-eqz v6, :cond_4
goto :goto_2
:cond_4
sget-object v6, Lapp/morphe/airtel/LayoutSanitizer;->HOME_SUBSTRINGS:[Ljava/lang/String;
invoke-static {v5, v6}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v6
if-eqz v6, :cond_5
return v4
:cond_5
const-string v6, "money"
invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;
move-result-object v5
invoke-virtual {v6, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v5
if-eqz v5, :cond_6
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isDisplayTextKey(Ljava/lang/String;)Z
move-result v3
if-eqz v3, :cond_6
return v4
:cond_6
goto :goto_2
:cond_7
instance-of v6, v5, Lorg/json/JSONObject;
if-eqz v6, :cond_8
check-cast v5, Lorg/json/JSONObject;
add-int/lit8 v3, p1, 0x1
invoke-static {v5, v3}, Lapp/morphe/airtel/LayoutSanitizer;->metadataMatchesHome(Lorg/json/JSONObject;I)Z
move-result v3
if-eqz v3, :cond_a
return v4
:cond_8
instance-of v6, v5, Lorg/json/JSONArray;
if-eqz v6, :cond_a
const-string v6, "title"
invoke-virtual {v6, v3}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v3
if-eqz v3, :cond_a
check-cast v5, Lorg/json/JSONArray;
move v3, v1
:goto_1
invoke-virtual {v5}, Lorg/json/JSONArray;->length()I
move-result v6
if-ge v3, v6, :cond_a
invoke-virtual {v5, v3}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
move-result-object v6
if-eqz v6, :cond_9
add-int/lit8 v7, p1, 0x1
invoke-static {v6, v7}, Lapp/morphe/airtel/LayoutSanitizer;->metadataMatchesHome(Lorg/json/JSONObject;I)Z
move-result v6
if-eqz v6, :cond_9
return v4
:cond_9
add-int/lit8 v3, v3, 0x1
goto :goto_1
:cond_a
:goto_2
add-int/lit8 v2, v2, 0x1
goto/16 :goto_0
:cond_b
return v1
:cond_c
:goto_3
return v4
.end method
.method private static metadataMatchesQr(Lorg/json/JSONObject;I)Z
.locals 6
const/4 v0, 0x5
const/4 v1, 0x0
if-le p1, v0, :cond_0
return v1
:cond_0
invoke-virtual {p0}, Lorg/json/JSONObject;->names()Lorg/json/JSONArray;
move-result-object v0
if-nez v0, :cond_1
return v1
:cond_1
move v2, v1
:goto_0
invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
move-result v3
if-ge v2, v3, :cond_5
const/4 v3, 0x0
invoke-virtual {v0, v2, v3}, Lorg/json/JSONArray;->optString(ILjava/lang/String;)Ljava/lang/String;
move-result-object v3
if-eqz v3, :cond_4
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isSkippedContainerKey(Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_2
goto :goto_1
:cond_2
invoke-virtual {p0, v3}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v3
instance-of v4, v3, Ljava/lang/String;
const/4 v5, 0x1
if-eqz v4, :cond_3
check-cast v3, Ljava/lang/String;
sget-object v4, Lapp/morphe/airtel/LayoutSanitizer;->QR_MARKERS:[Ljava/lang/String;
invoke-static {v3, v4}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v3
if-eqz v3, :cond_4
return v5
:cond_3
instance-of v4, v3, Lorg/json/JSONObject;
if-eqz v4, :cond_4
check-cast v3, Lorg/json/JSONObject;
add-int/lit8 v4, p1, 0x1
invoke-static {v3, v4}, Lapp/morphe/airtel/LayoutSanitizer;->metadataMatchesQr(Lorg/json/JSONObject;I)Z
move-result v3
if-eqz v3, :cond_4
return v5
:cond_4
:goto_1
add-int/lit8 v2, v2, 0x1
goto :goto_0
:cond_5
return v1
.end method
.method private static metadataMatchesSideMenu(Lorg/json/JSONObject;I)Z
.locals 6
const/4 v0, 0x5
const/4 v1, 0x0
if-le p1, v0, :cond_0
return v1
:cond_0
invoke-virtual {p0}, Lorg/json/JSONObject;->names()Lorg/json/JSONArray;
move-result-object v0
if-nez v0, :cond_1
return v1
:cond_1
move v2, v1
:goto_0
invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
move-result v3
if-ge v2, v3, :cond_7
const/4 v3, 0x0
invoke-virtual {v0, v2, v3}, Lorg/json/JSONArray;->optString(ILjava/lang/String;)Ljava/lang/String;
move-result-object v3
if-eqz v3, :cond_6
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isSkippedContainerKey(Ljava/lang/String;)Z
move-result v4
if-nez v4, :cond_6
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isUrlLikeKey(Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_2
goto :goto_1
:cond_2
invoke-virtual {p0, v3}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v3
instance-of v4, v3, Ljava/lang/String;
const/4 v5, 0x1
if-eqz v4, :cond_4
check-cast v3, Ljava/lang/String;
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isUrlLikeValue(Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_3
goto :goto_1
:cond_3
sget-object v4, Lapp/morphe/airtel/LayoutSanitizer;->SIDE_MENU_SUBSTRINGS:[Ljava/lang/String;
invoke-static {v3, v4}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v3
if-eqz v3, :cond_5
return v5
:cond_4
instance-of v4, v3, Lorg/json/JSONObject;
if-eqz v4, :cond_5
check-cast v3, Lorg/json/JSONObject;
add-int/lit8 v4, p1, 0x1
invoke-static {v3, v4}, Lapp/morphe/airtel/LayoutSanitizer;->metadataMatchesSideMenu(Lorg/json/JSONObject;I)Z
move-result v3
if-eqz v3, :cond_6
return v5
:cond_5
nop
:cond_6
:goto_1
add-int/lit8 v2, v2, 0x1
goto :goto_0
:cond_7
return v1
.end method
.method private static notificationMatchesAd(Lorg/json/JSONObject;)Z
.locals 7
const/16 v0, 0xb
new-array v1, v0, [Ljava/lang/String;
const-string v2, "title"
const/4 v3, 0x0
aput-object v2, v1, v3
const-string v2, "body"
const/4 v4, 0x1
aput-object v2, v1, v4
const/4 v2, 0x2
const-string v5, "message"
aput-object v5, v1, v2
const/4 v2, 0x3
const-string v5, "text"
aput-object v5, v1, v2
const/4 v2, 0x4
const-string v5, "subTitle"
aput-object v5, v1, v2
const/4 v2, 0x5
const-string v5, "subtitle"
aput-object v5, v1, v2
const/4 v2, 0x6
const-string v5, "description"
aput-object v5, v1, v2
const/4 v2, 0x7
const-string v5, "summary"
aput-object v5, v1, v2
const/16 v2, 0x8
const-string v5, "heading"
aput-object v5, v1, v2
const/16 v2, 0x9
const-string v5, "label"
aput-object v5, v1, v2
const/16 v2, 0xa
const-string v5, "name"
aput-object v5, v1, v2
move v2, v3
:goto_0
if-ge v2, v0, :cond_1
aget-object v5, v1, v2
invoke-virtual {p0, v5}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v5
instance-of v6, v5, Ljava/lang/String;
if-eqz v6, :cond_0
check-cast v5, Ljava/lang/String;
sget-object v6, Lapp/morphe/airtel/LayoutSanitizer;->API_NOTIFICATION_AD_TERMS:[Ljava/lang/String;
invoke-static {v5, v6}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v5
if-eqz v5, :cond_0
return v4
:cond_0
add-int/lit8 v2, v2, 0x1
goto :goto_0
:cond_1
return v3
.end method
.method private static objectTextMatches(Lorg/json/JSONObject;[Ljava/lang/String;ZI)Z
.locals 6
const/4 v0, 0x4
const/4 v1, 0x0
if-le p3, v0, :cond_0
return v1
:cond_0
invoke-virtual {p0}, Lorg/json/JSONObject;->names()Lorg/json/JSONArray;
move-result-object v0
if-nez v0, :cond_1
return v1
:cond_1
move v2, v1
:goto_0
invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
move-result v3
if-ge v2, v3, :cond_8
const/4 v3, 0x0
invoke-virtual {v0, v2, v3}, Lorg/json/JSONArray;->optString(ILjava/lang/String;)Ljava/lang/String;
move-result-object v3
if-eqz v3, :cond_7
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isSkippedContainerKey(Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_2
goto :goto_1
:cond_2
if-nez p2, :cond_3
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isUrlLikeKey(Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_3
goto :goto_1
:cond_3
invoke-virtual {p0, v3}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v3
instance-of v4, v3, Ljava/lang/String;
const/4 v5, 0x1
if-eqz v4, :cond_5
check-cast v3, Ljava/lang/String;
if-nez p2, :cond_4
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isUrlLikeValue(Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_4
goto :goto_1
:cond_4
invoke-static {v3, p1}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v3
if-eqz v3, :cond_6
return v5
:cond_5
instance-of v4, v3, Lorg/json/JSONObject;
if-eqz v4, :cond_6
check-cast v3, Lorg/json/JSONObject;
add-int/lit8 v4, p3, 0x1
invoke-static {v3, p1, p2, v4}, Lapp/morphe/airtel/LayoutSanitizer;->objectTextMatches(Lorg/json/JSONObject;[Ljava/lang/String;ZI)Z
move-result v3
if-eqz v3, :cond_7
return v5
:cond_6
nop
:cond_7
:goto_1
add-int/lit8 v2, v2, 0x1
goto :goto_0
:cond_8
return v1
.end method
.method public static sanitize(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
.locals 5
if-nez p1, :cond_0
const/4 p0, 0x0
return-object p0
:cond_0
invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;
move-result-object v0
const-string v1, "{"
invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result v2
if-nez v2, :cond_1
const-string v2, "["
invoke-virtual {v0, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result v2
if-nez v2, :cond_1
return-object p1
:cond_1
sget-boolean v2, Lapp/morphe/airtel/LayoutSanitizer;->debloatSideMenu:Z
const/4 v3, 0x1
const/4 v4, 0x0
if-eqz v2, :cond_2
invoke-static {p0, v0}, Lapp/morphe/airtel/LayoutSanitizer;->isSideMenuPayload(Ljava/lang/String;Ljava/lang/String;)Z
move-result p0
if-eqz p0, :cond_2
move p0, v3
goto :goto_0
:cond_2
move p0, v4
:goto_0
sget-boolean v2, Lapp/morphe/airtel/LayoutSanitizer;->debloatHome:Z
if-eqz v2, :cond_3
if-nez p0, :cond_3
goto :goto_1
:cond_3
move v3, v4
:goto_1
sget-boolean v2, Lapp/morphe/airtel/LayoutSanitizer;->cleanBottomNav:Z
if-nez v2, :cond_4
sget-boolean v2, Lapp/morphe/airtel/LayoutSanitizer;->hideQrScanner:Z
if-nez v2, :cond_4
if-nez v3, :cond_4
if-nez p0, :cond_4
return-object p1
:cond_4
:try_start_0
invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result v1
if-eqz v1, :cond_6
new-instance v1, Lorg/json/JSONObject;
invoke-direct {v1, v0}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
invoke-static {v1, v3, p0}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeObject(Lorg/json/JSONObject;ZZ)Z
move-result p0
if-eqz p0, :cond_5
invoke-virtual {v1}, Lorg/json/JSONObject;->toString()Ljava/lang/String;
move-result-object p1
:cond_5
return-object p1
:cond_6
new-instance v1, Lorg/json/JSONArray;
invoke-direct {v1, v0}, Lorg/json/JSONArray;-><init>(Ljava/lang/String;)V
invoke-static {v1, v3, p0}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeArray(Lorg/json/JSONArray;ZZ)Z
move-result p0
if-eqz p0, :cond_7
invoke-virtual {v1}, Lorg/json/JSONArray;->toString()Ljava/lang/String;
move-result-object p1
:try_end_0
.catchall {:try_start_0 .. :try_end_0} :catchall_0
:cond_7
return-object p1
:catchall_0
move-exception p0
return-object p1
.end method
.method private static sanitizeApiArray(Lorg/json/JSONArray;ZZZZZ)Z
.locals 13
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
nop
invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
move-result v0
const/4 v1, 0x1
sub-int/2addr v0, v1
const/4 v2, 0x0
move v3, v2
:goto_0
if-ltz v0, :cond_8
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->opt(I)Ljava/lang/Object;
move-result-object v4
instance-of v5, v4, Lorg/json/JSONObject;
if-eqz v5, :cond_4
move-object v6, v4
check-cast v6, Lorg/json/JSONObject;
if-eqz p2, :cond_0
invoke-static {v6}, Lapp/morphe/airtel/LayoutSanitizer;->hasStructuralListKeys(Lorg/json/JSONObject;)Z
move-result v4
if-nez v4, :cond_0
invoke-static {v6, v2}, Lapp/morphe/airtel/LayoutSanitizer;->containsAdobeRecursive(Ljava/lang/Object;I)Z
move-result v4
if-eqz v4, :cond_0
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;
nop
move v3, v1
goto/16 :goto_1
:cond_0
if-eqz p2, :cond_1
invoke-static {v6}, Lapp/morphe/airtel/LayoutSanitizer;->isDirectAdobeCard(Lorg/json/JSONObject;)Z
move-result v4
if-eqz v4, :cond_1
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;
nop
move v3, v1
goto/16 :goto_1
:cond_1
move v7, p1
move v8, p2
move/from16 v9, p3
move/from16 v10, p4
move/from16 v11, p5
invoke-static/range {v6 .. v11}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeApiObject(Lorg/json/JSONObject;ZZZZZ)Z
move-result v4
if-eqz v4, :cond_2
move v3, v1
:cond_2
move/from16 v10, p3
move/from16 v11, p4
move/from16 v12, p5
invoke-static {v6, p1, v10, v11, v12}, Lapp/morphe/airtel/LayoutSanitizer;->shouldRemoveApiObject(Lorg/json/JSONObject;ZZZZ)Z
move-result v4
if-eqz v4, :cond_3
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;
move v3, v1
:cond_3
goto :goto_1
:cond_4
move/from16 v10, p3
move/from16 v11, p4
move/from16 v12, p5
instance-of v5, v4, Lorg/json/JSONArray;
if-eqz v5, :cond_6
if-eqz p2, :cond_5
invoke-static {v4, v2}, Lapp/morphe/airtel/LayoutSanitizer;->containsAdobeRecursive(Ljava/lang/Object;I)Z
move-result v5
if-eqz v5, :cond_5
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;
move v3, v1
goto :goto_1
:cond_5
check-cast v4, Lorg/json/JSONArray;
move v8, p1
move v9, p2
move-object v7, v4
invoke-static/range {v7 .. v12}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeApiArray(Lorg/json/JSONArray;ZZZZZ)Z
move-result v4
if-eqz v4, :cond_7
move v3, v1
goto :goto_1
:cond_6
instance-of v5, v4, Ljava/lang/String;
if-eqz v5, :cond_7
if-eqz p2, :cond_7
check-cast v4, Ljava/lang/String;
sget-object v5, Lapp/morphe/airtel/LayoutSanitizer;->API_ADOBE_TERMS:[Ljava/lang/String;
invoke-static {v4, v5}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v4
if-eqz v4, :cond_7
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;
move v3, v1
:cond_7
:goto_1
add-int/lit8 v0, v0, -0x1
goto/16 :goto_0
:cond_8
return v3
.end method
.method private static sanitizeApiObject(Lorg/json/JSONObject;ZZZZZ)Z
.locals 13
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
nop
invoke-virtual {p0}, Lorg/json/JSONObject;->names()Lorg/json/JSONArray;
move-result-object v0
const/4 v1, 0x0
if-eqz v0, :cond_6
move v2, v1
move v3, v2
:goto_0
invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
move-result v4
if-ge v2, v4, :cond_5
const/4 v4, 0x0
invoke-virtual {v0, v2, v4}, Lorg/json/JSONArray;->optString(ILjava/lang/String;)Ljava/lang/String;
move-result-object v4
if-nez v4, :cond_0
goto/16 :goto_1
:cond_0
invoke-virtual {p0, v4}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v5
const/4 v6, 0x1
if-eqz p2, :cond_2
instance-of v7, v5, Ljava/lang/String;
if-eqz v7, :cond_1
move-object v7, v5
check-cast v7, Ljava/lang/String;
sget-object v8, Lapp/morphe/airtel/LayoutSanitizer;->API_ADOBE_TERMS:[Ljava/lang/String;
invoke-static {v7, v8}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v7
if-eqz v7, :cond_2
invoke-virtual {p0, v4}, Lorg/json/JSONObject;->remove(Ljava/lang/String;)Ljava/lang/Object;
nop
move v3, v6
goto :goto_1
:cond_1
instance-of v7, v5, Lorg/json/JSONObject;
if-eqz v7, :cond_2
move-object v7, v5
check-cast v7, Lorg/json/JSONObject;
invoke-static {v7}, Lapp/morphe/airtel/LayoutSanitizer;->hasStructuralListKeys(Lorg/json/JSONObject;)Z
move-result v8
if-nez v8, :cond_2
invoke-static {v7, v1}, Lapp/morphe/airtel/LayoutSanitizer;->containsAdobeRecursive(Ljava/lang/Object;I)Z
move-result v7
if-eqz v7, :cond_2
invoke-virtual {p0, v4}, Lorg/json/JSONObject;->remove(Ljava/lang/String;)Ljava/lang/Object;
nop
move v3, v6
goto :goto_1
:cond_2
instance-of v4, v5, Lorg/json/JSONObject;
if-eqz v4, :cond_3
move-object v7, v5
check-cast v7, Lorg/json/JSONObject;
move v8, p1
move v9, p2
move/from16 v10, p3
move/from16 v11, p4
move/from16 v12, p5
invoke-static/range {v7 .. v12}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeApiObject(Lorg/json/JSONObject;ZZZZZ)Z
move-result v4
if-eqz v4, :cond_4
move v3, v6
goto :goto_1
:cond_3
instance-of v4, v5, Lorg/json/JSONArray;
if-eqz v4, :cond_4
move-object v7, v5
check-cast v7, Lorg/json/JSONArray;
move v8, p1
move v9, p2
move/from16 v10, p3
move/from16 v11, p4
move/from16 v12, p5
invoke-static/range {v7 .. v12}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeApiArray(Lorg/json/JSONArray;ZZZZZ)Z
move-result v4
if-eqz v4, :cond_4
move v3, v6
:cond_4
:goto_1
add-int/lit8 v2, v2, 0x1
goto :goto_0
:cond_5
move v1, v3
:cond_6
return v1
.end method
.method private static sanitizeApiQueryChannels(Lorg/json/JSONObject;)Z
.locals 5
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
nop
const-string v0, "queryParams"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
move-result-object v1
const/4 v2, 0x1
const/4 v3, 0x0
if-eqz v1, :cond_0
invoke-static {v1}, Lapp/morphe/airtel/LayoutSanitizer;->filterQueryParamsChannels(Lorg/json/JSONObject;)Z
move-result v1
if-eqz v1, :cond_0
move v1, v2
goto :goto_0
:cond_0
move v1, v3
:goto_0
const-string v4, "api"
invoke-virtual {p0, v4}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
move-result-object v4
if-eqz v4, :cond_1
invoke-virtual {v4, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
move-result-object v4
if-eqz v4, :cond_1
invoke-static {v4}, Lapp/morphe/airtel/LayoutSanitizer;->filterQueryParamsChannels(Lorg/json/JSONObject;)Z
move-result v4
if-eqz v4, :cond_1
move v1, v2
:cond_1
const-string v4, "apiList"
invoke-virtual {p0, v4}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;
move-result-object p0
if-eqz p0, :cond_4
nop
:goto_1
invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
move-result v4
if-ge v3, v4, :cond_4
invoke-virtual {p0, v3}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
move-result-object v4
if-nez v4, :cond_2
goto :goto_2
:cond_2
invoke-virtual {v4, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
move-result-object v4
if-eqz v4, :cond_3
invoke-static {v4}, Lapp/morphe/airtel/LayoutSanitizer;->filterQueryParamsChannels(Lorg/json/JSONObject;)Z
move-result v4
if-eqz v4, :cond_3
move v1, v2
:cond_3
:goto_2
add-int/lit8 v3, v3, 0x1
goto :goto_1
:cond_4
return v1
.end method
.method public static sanitizeApiResponse(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
.locals 12
if-nez p1, :cond_0
const/4 p0, 0x0
return-object p0
:cond_0
invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;
move-result-object v0
const-string v1, "{"
invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result v2
if-nez v2, :cond_1
const-string v2, "["
invoke-virtual {v0, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result v2
if-nez v2, :cond_1
return-object p1
:cond_1
if-eqz p0, :cond_2
sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {p0, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object p0
goto :goto_0
:cond_2
const-string p0, ""
:goto_0
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->isProtectedEndpoint(Ljava/lang/String;)Z
move-result v2
if-eqz v2, :cond_3
return-object p1
:cond_3
sget-boolean v2, Lapp/morphe/airtel/LayoutSanitizer;->debloatHome:Z
if-eqz v2, :cond_7
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->isDedicatedAdEndpoint(Ljava/lang/String;)Z
move-result v2
if-eqz v2, :cond_7
:try_start_0
invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result p0
if-eqz p0, :cond_5
new-instance p0, Lorg/json/JSONObject;
invoke-direct {p0, v0}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->clearAllArraysInObject(Lorg/json/JSONObject;)Z
move-result v0
if-eqz v0, :cond_4
invoke-virtual {p0}, Lorg/json/JSONObject;->toString()Ljava/lang/String;
move-result-object p1
:cond_4
return-object p1
:cond_5
new-instance p0, Lorg/json/JSONArray;
invoke-direct {p0, v0}, Lorg/json/JSONArray;-><init>(Ljava/lang/String;)V
invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
move-result p0
if-nez p0, :cond_6
goto :goto_1
:cond_6
const-string p1, "[]"
:try_end_0
.catchall {:try_start_0 .. :try_end_0} :catchall_0
:goto_1
return-object p1
:catchall_0
move-exception v0
return-object p1
:cond_7
sget-boolean v2, Lapp/morphe/airtel/LayoutSanitizer;->debloatHome:Z
if-eqz v2, :cond_getpages_done
const-string v2, "getpages"
invoke-virtual {p0, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v2
if-eqz v2, :cond_getpages_done
invoke-static {p0, p1}, Lapp/morphe/airtel/LayoutSanitizer;->sanitize(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v2
if-eqz v2, :cond_getpages_done
move-object p1, v2
invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;
move-result-object v0
:cond_getpages_done
sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {v0, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object v2
sget-boolean v3, Lapp/morphe/airtel/LayoutSanitizer;->debloatSideMenu:Z
const/4 v4, 0x1
const/4 v5, 0x0
if-eqz v3, :cond_9
const-string v3, "menu/v1/accordion"
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_8
const-string v3, "guardian/api/menu"
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-eqz v3, :cond_9
:cond_8
move v7, v4
goto :goto_2
:cond_9
move v7, v5
:goto_2
sget-boolean v3, Lapp/morphe/airtel/LayoutSanitizer;->debloatHome:Z
if-eqz v3, :cond_b
const-string v3, "adobe express"
invoke-virtual {v2, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_a
const-string v3, "claim free adobe"
invoke-virtual {v2, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-eqz v3, :cond_b
:cond_a
move v8, v4
goto :goto_3
:cond_b
move v8, v5
:goto_3
sget-boolean v3, Lapp/morphe/airtel/LayoutSanitizer;->debloatHome:Z
if-nez v3, :cond_c
sget-boolean v3, Lapp/morphe/airtel/LayoutSanitizer;->debloatSideMenu:Z
if-eqz v3, :cond_d
:cond_c
const-string v3, "setting"
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_e
const-string v3, "privacy"
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_e
const-string v3, "profile"
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_e
const-string v3, "payments & bank"
invoke-virtual {v2, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_e
const-string v3, "airtel privacy center"
invoke-virtual {v2, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-eqz v3, :cond_d
goto :goto_4
:cond_d
move v9, v5
goto :goto_5
:cond_e
:goto_4
move v9, v4
:goto_5
sget-boolean v3, Lapp/morphe/airtel/LayoutSanitizer;->debloatHome:Z
if-eqz v3, :cond_10
const-string v3, "notif"
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_f
const-string v3, "inbox"
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_f
const-string v3, "alert"
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_f
const-string v3, "campaign"
invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result p0
if-eqz p0, :cond_10
:cond_f
move v10, v4
goto :goto_6
:cond_10
move v10, v5
:goto_6
sget-boolean p0, Lapp/morphe/airtel/LayoutSanitizer;->debloatHome:Z
if-eqz p0, :cond_11
sget-object p0, Lapp/morphe/airtel/LayoutSanitizer;->API_LIVE_BANNER_TERMS:[Ljava/lang/String;
invoke-static {v2, p0}, Lapp/morphe/airtel/LayoutSanitizer;->containsAnyInLower(Ljava/lang/String;[Ljava/lang/String;)Z
move-result p0
if-eqz p0, :cond_11
move v11, v4
goto :goto_7
:cond_11
move v11, v5
:goto_7
if-nez v7, :cond_12
if-nez v8, :cond_12
if-nez v9, :cond_12
if-nez v10, :cond_12
if-nez v11, :cond_12
return-object p1
:cond_12
:try_start_1
invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
move-result p0
if-eqz p0, :cond_14
new-instance v6, Lorg/json/JSONObject;
invoke-direct {v6, v0}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
invoke-static/range {v6 .. v11}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeApiObject(Lorg/json/JSONObject;ZZZZZ)Z
move-result p0
if-eqz p0, :cond_13
invoke-virtual {v6}, Lorg/json/JSONObject;->toString()Ljava/lang/String;
move-result-object p1
:cond_13
nop
return-object p1
:cond_14
new-instance v6, Lorg/json/JSONArray;
invoke-direct {v6, v0}, Lorg/json/JSONArray;-><init>(Ljava/lang/String;)V
invoke-static/range {v6 .. v11}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeApiArray(Lorg/json/JSONArray;ZZZZZ)Z
move-result p0
if-eqz p0, :cond_15
invoke-virtual {v6}, Lorg/json/JSONArray;->toString()Ljava/lang/String;
move-result-object p1
:try_end_1
.catchall {:try_start_1 .. :try_end_1} :catchall_1
:cond_15
nop
return-object p1
:catchall_1
move-exception v0
return-object p1
.end method
.method private static sanitizeArray(Lorg/json/JSONArray;ZZ)Z
.locals 5
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
nop
invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
move-result v0
const/4 v1, 0x1
sub-int/2addr v0, v1
const/4 v2, 0x0
:goto_0
if-ltz v0, :cond_5
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->opt(I)Ljava/lang/Object;
move-result-object v3
instance-of v4, v3, Lorg/json/JSONObject;
if-eqz v4, :cond_2
check-cast v3, Lorg/json/JSONObject;
invoke-static {v3, p1, p2}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeObject(Lorg/json/JSONObject;ZZ)Z
move-result v4
if-eqz v4, :cond_0
move v2, v1
:cond_0
invoke-static {v3, p1, p2}, Lapp/morphe/airtel/LayoutSanitizer;->shouldRemoveObject(Lorg/json/JSONObject;ZZ)Z
move-result v3
if-eqz v3, :cond_1
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;
move v2, v1
:cond_1
goto :goto_1
:cond_2
instance-of v4, v3, Lorg/json/JSONArray;
if-eqz v4, :cond_3
check-cast v3, Lorg/json/JSONArray;
invoke-static {v3, p1, p2}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeArray(Lorg/json/JSONArray;ZZ)Z
move-result v3
if-eqz v3, :cond_4
move v2, v1
goto :goto_1
:cond_3
instance-of v4, v3, Ljava/lang/String;
if-eqz v4, :cond_4
if-eqz p1, :cond_4
check-cast v3, Ljava/lang/String;
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isSearchPlaceholderToStrip(Ljava/lang/String;)Z
move-result v3
if-eqz v3, :cond_4
invoke-virtual {p0, v0}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;
move v2, v1
:cond_4
:goto_1
add-int/lit8 v0, v0, -0x1
goto :goto_0
:cond_5
return v2
.end method
.method private static sanitizeObject(Lorg/json/JSONObject;ZZ)Z
.locals 6
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
nop
sget-boolean v0, Lapp/morphe/airtel/LayoutSanitizer;->hideQrScanner:Z
const/4 v1, 0x1
const/4 v2, 0x0
if-eqz v0, :cond_0
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->stripHeaderQrFields(Lorg/json/JSONObject;)Z
move-result v0
if-eqz v0, :cond_0
move v0, v1
goto :goto_0
:cond_0
move v0, v2
:goto_0
if-eqz p1, :cond_1
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->filterSearchTextsField(Lorg/json/JSONObject;)Z
move-result v3
if-eqz v3, :cond_1
move v0, v1
:cond_1
if-eqz p1, :cond_2
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->upgradeServicesSectionTemplate(Lorg/json/JSONObject;)Z
move-result v3
if-eqz v3, :cond_2
move v0, v1
:cond_2
if-eqz p2, :cond_3
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeApiQueryChannels(Lorg/json/JSONObject;)Z
move-result v3
if-eqz v3, :cond_3
move v0, v1
:cond_3
invoke-virtual {p0}, Lorg/json/JSONObject;->names()Lorg/json/JSONArray;
move-result-object v3
if-eqz v3, :cond_7
nop
:goto_1
invoke-virtual {v3}, Lorg/json/JSONArray;->length()I
move-result v4
if-ge v2, v4, :cond_7
const/4 v4, 0x0
invoke-virtual {v3, v2, v4}, Lorg/json/JSONArray;->optString(ILjava/lang/String;)Ljava/lang/String;
move-result-object v4
if-eqz v4, :cond_6
invoke-static {v4}, Lapp/morphe/airtel/LayoutSanitizer;->isNonLayoutKey(Ljava/lang/String;)Z
move-result v5
if-eqz v5, :cond_4
goto :goto_2
:cond_4
invoke-virtual {p0, v4}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
move-result-object v4
instance-of v5, v4, Lorg/json/JSONObject;
if-eqz v5, :cond_5
check-cast v4, Lorg/json/JSONObject;
invoke-static {v4, p1, p2}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeObject(Lorg/json/JSONObject;ZZ)Z
move-result v4
if-eqz v4, :cond_6
move v0, v1
goto :goto_2
:cond_5
instance-of v5, v4, Lorg/json/JSONArray;
if-eqz v5, :cond_6
check-cast v4, Lorg/json/JSONArray;
invoke-static {v4, p1, p2}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeArray(Lorg/json/JSONArray;ZZ)Z
move-result v4
if-eqz v4, :cond_6
move v0, v1
:cond_6
:goto_2
add-int/lit8 v2, v2, 0x1
goto :goto_1
:cond_7
return v0
.end method
.method private static shouldRemoveApiObject(Lorg/json/JSONObject;ZZZZ)Z
.locals 6
const-string v0, "pages"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result v0
const/4 v1, 0x0
if-nez v0, :cond_8
const-string v0, "layouts"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_8
const-string v0, "sections"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result v0
if-eqz v0, :cond_0
goto/16 :goto_1
:cond_0
const-string v0, "widgetContainerName"
const-string v2, ""
invoke-virtual {p0, v0, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v0
const-string v3, "sectionName"
invoke-virtual {p0, v3, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v4
const-string v5, "sectionTemplate"
invoke-virtual {p0, v5, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v2
const-string v5, "SearchHeader"
invoke-virtual {v5, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v5
if-nez v5, :cond_7
const-string v5, "Header"
invoke-virtual {v5, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_7
const-string v0, "HeaderSection"
invoke-virtual {v0, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_7
const-string v0, "SearchHeaderSection"
invoke-virtual {v0, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_7
const-string v0, "Header Section"
invoke-virtual {v0, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v0
if-eqz v0, :cond_1
goto :goto_0
:cond_1
const/4 v0, 0x1
if-eqz p1, :cond_2
sget-object p1, Lapp/morphe/airtel/LayoutSanitizer;->API_SIDE_MENU_TERMS:[Ljava/lang/String;
invoke-static {p0, p1, v1, v1}, Lapp/morphe/airtel/LayoutSanitizer;->objectTextMatches(Lorg/json/JSONObject;[Ljava/lang/String;ZI)Z
move-result p1
if-eqz p1, :cond_2
return v0
:cond_2
if-eqz p2, :cond_3
sget-object p1, Lapp/morphe/airtel/LayoutSanitizer;->API_SETTINGS_TERMS:[Ljava/lang/String;
invoke-static {p0, p1, v1, v1}, Lapp/morphe/airtel/LayoutSanitizer;->objectTextMatches(Lorg/json/JSONObject;[Ljava/lang/String;ZI)Z
move-result p1
if-eqz p1, :cond_3
return v0
:cond_3
if-eqz p3, :cond_4
invoke-static {p0}, Lapp/morphe/airtel/LayoutSanitizer;->notificationMatchesAd(Lorg/json/JSONObject;)Z
move-result p1
if-eqz p1, :cond_4
return v0
:cond_4
if-eqz p4, :cond_5
invoke-static {p0, v1}, Lapp/morphe/airtel/LayoutSanitizer;->bannerItemMatches(Lorg/json/JSONObject;I)Z
move-result p1
if-eqz p1, :cond_5
return v0
:cond_5
invoke-virtual {p0, v3}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result p1
if-eqz p1, :cond_6
const-string p1, "widgetContainers"
invoke-virtual {p0, p1}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;
move-result-object p0
if-eqz p0, :cond_6
invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
move-result p0
if-nez p0, :cond_6
return v0
:cond_6
return v1
:cond_7
:goto_0
return v1
:cond_8
:goto_1
return v1
.end method
.method private static shouldRemoveObject(Lorg/json/JSONObject;ZZ)Z
.locals 6
const-string v0, "pages"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result v0
const/4 v1, 0x0
if-nez v0, :cond_8
const-string v0, "layouts"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result v0
if-nez v0, :cond_8
const-string v0, "sections"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result v0
if-eqz v0, :cond_0
goto/16 :goto_1
:cond_0
const-string v0, "widgetContainerName"
const-string v2, ""
invoke-virtual {p0, v0, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v0
const-string v3, "sectionName"
invoke-virtual {p0, v3, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v4
const-string v5, "sectionTemplate"
invoke-virtual {p0, v5, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v2
const-string v5, "SearchHeader"
invoke-virtual {v5, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v5
if-nez v5, :cond_7
const-string v5, "Header"
invoke-virtual {v5, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v5
if-nez v5, :cond_7
const-string v5, "HeaderSection"
invoke-virtual {v5, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v2
if-nez v2, :cond_7
const-string v2, "SearchHeaderSection"
invoke-virtual {v2, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v2
if-nez v2, :cond_7
const-string v2, "Header Section"
invoke-virtual {v2, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v2
if-eqz v2, :cond_1
goto :goto_0
:cond_1
sget-boolean v2, Lapp/morphe/airtel/LayoutSanitizer;->cleanBottomNav:Z
const/4 v5, 0x1
if-eqz v2, :cond_2
invoke-static {p0, v4, v0}, Lapp/morphe/airtel/LayoutSanitizer;->matchesBottomNav(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)Z
move-result v0
if-eqz v0, :cond_2
return v5
:cond_2
sget-boolean v0, Lapp/morphe/airtel/LayoutSanitizer;->hideQrScanner:Z
if-eqz v0, :cond_3
invoke-static {p0, v1}, Lapp/morphe/airtel/LayoutSanitizer;->metadataMatchesQr(Lorg/json/JSONObject;I)Z
move-result v0
if-eqz v0, :cond_3
return v5
:cond_3
if-eqz p1, :cond_4
invoke-static {p0, v4}, Lapp/morphe/airtel/LayoutSanitizer;->matchesHomeTarget(Lorg/json/JSONObject;Ljava/lang/String;)Z
move-result p1
if-eqz p1, :cond_4
return v5
:cond_4
if-eqz p2, :cond_5
invoke-static {p0, v1}, Lapp/morphe/airtel/LayoutSanitizer;->metadataMatchesSideMenu(Lorg/json/JSONObject;I)Z
move-result p1
if-eqz p1, :cond_5
return v5
:cond_5
invoke-virtual {p0, v3}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result p1
if-eqz p1, :cond_6
const-string p1, "widgetContainers"
invoke-virtual {p0, p1}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;
move-result-object p0
if-eqz p0, :cond_6
invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
move-result p0
if-nez p0, :cond_6
return v5
:cond_6
return v1
:cond_7
:goto_0
return v1
:cond_8
:goto_1
return v1
.end method
.method private static stripHeaderQrFields(Lorg/json/JSONObject;)Z
.locals 14
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
const/4 v0, 0x4
new-array v1, v0, [Ljava/lang/String;
const/4 v2, 0x0
const-string v3, "rightCtaUri"
aput-object v3, v1, v2
const/4 v4, 0x1
const-string v5, "rightCtaIUri"
aput-object v5, v1, v4
const/4 v6, 0x2
const-string v7, "rightLightIconUrl"
aput-object v7, v1, v6
const/4 v8, 0x3
const-string v9, "rightDarkIconUrl"
aput-object v9, v1, v8
nop
move v10, v2
:goto_0
const-string v11, ""
if-ge v10, v0, :cond_1
aget-object v12, v1, v10
invoke-virtual {p0, v12, v11}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v12
invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z
move-result v13
if-nez v13, :cond_0
sget-object v13, Lapp/morphe/airtel/LayoutSanitizer;->QR_MARKERS:[Ljava/lang/String;
invoke-static {v12, v13}, Lapp/morphe/airtel/LayoutSanitizer;->containsAny(Ljava/lang/String;[Ljava/lang/String;)Z
move-result v12
if-eqz v12, :cond_0
nop
move v1, v4
goto :goto_1
:cond_0
add-int/lit8 v10, v10, 0x1
goto :goto_0
:cond_1
move v1, v2
:goto_1
if-nez v1, :cond_2
return v2
:cond_2
const/4 v1, 0x5
new-array v10, v1, [Ljava/lang/String;
aput-object v3, v10, v2
aput-object v5, v10, v4
const-string v3, "rightNavBtn"
aput-object v3, v10, v6
aput-object v7, v10, v8
aput-object v9, v10, v0
nop
:goto_2
if-ge v2, v1, :cond_4
aget-object v0, v10, v2
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
move-result v3
if-eqz v3, :cond_3
invoke-virtual {p0, v0, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
:cond_3
add-int/lit8 v2, v2, 0x1
goto :goto_2
:cond_4
return v4
.end method
.method private static upgradeServicesSectionTemplate(Lorg/json/JSONObject;)Z
.locals 8
.annotation system Ldalvik/annotation/Throws;
value = {
Lorg/json/JSONException;
}
.end annotation
const-string v0, "widgetContainers"
invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;
move-result-object v0
const/4 v1, 0x0
if-nez v0, :cond_0
return v1
:cond_0
nop
move v2, v1
:goto_0
invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
move-result v3
const-string v4, ""
const/4 v5, 0x1
if-ge v2, v3, :cond_4
invoke-virtual {v0, v2}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
move-result-object v3
if-nez v3, :cond_1
goto :goto_1
:cond_1
const-string v6, "widgetName"
invoke-virtual {v3, v6, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v6
const-string v7, "widgetContainerName"
invoke-virtual {v3, v7, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v3
const-string v7, "AirActiveServiceWidget"
invoke-virtual {v7, v6}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
move-result v6
if-nez v6, :cond_3
sget-object v6, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {v3, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object v3
const-string v6, "services nugget"
invoke-virtual {v3, v6}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-eqz v3, :cond_2
goto :goto_2
:cond_2
:goto_1
add-int/lit8 v2, v2, 0x1
goto :goto_0
:cond_3
:goto_2
nop
move v2, v5
goto :goto_3
:cond_4
move v2, v1
:goto_3
if-nez v2, :cond_5
return v1
:cond_5
nop
invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
move-result v2
sub-int/2addr v2, v5
:goto_4
if-ltz v2, :cond_7
invoke-virtual {v0, v2}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
move-result-object v3
if-eqz v3, :cond_6
invoke-static {v3}, Lapp/morphe/airtel/LayoutSanitizer;->isBankCardWidget(Lorg/json/JSONObject;)Z
move-result v3
if-eqz v3, :cond_6
invoke-virtual {v0, v2}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;
move v1, v5
:cond_6
add-int/lit8 v2, v2, -0x1
goto :goto_4
:cond_7
const-string v0, "sectionTemplate"
invoke-virtual {p0, v0, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v2
const-string v3, "AirGenericSection"
invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v2
if-nez v2, :cond_8
invoke-virtual {p0, v0, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
goto :goto_5
:cond_8
move v5, v1
:goto_5
return v5
.end method
.method public static createCollapsedAdView(Landroid/content/Context;)Landroid/widget/FrameLayout;
.locals 2
new-instance v0, Landroid/widget/FrameLayout;
invoke-direct {v0, p0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V
const/16 p0, 0x8
invoke-virtual {v0, p0}, Landroid/widget/FrameLayout;->setVisibility(I)V
new-instance p0, Landroid/widget/FrameLayout${'$'}LayoutParams;
const/4 v1, 0x0
invoke-direct {p0, v1, v1}, Landroid/widget/FrameLayout${'$'}LayoutParams;-><init>(II)V
invoke-virtual {v0, p0}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
return-object v0
.end method
.method public static emitEmptyAdRail(Ljava/lang/String;)V
.locals 1
if-nez p0, :cond_0
return-void
:cond_0
:try_start_0
invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createArray()Lcom/facebook/react/bridge/WritableArray;
move-result-object v0
invoke-static {p0, v0}, Lcom/reactnative/bridge/RnBridge;->sendEventArray(Ljava/lang/String;Lcom/facebook/react/bridge/WritableArray;)V
:try_end_0
.catchall {:try_start_0 .. :try_end_0} :catchall_0
goto :goto_0
:catchall_0
move-exception p0
:goto_0
return-void
.end method
.method public static emitWidgetAdError(Ljava/lang/String;)V
.locals 5
if-nez p0, :cond_0
return-void
:cond_0
:try_start_0
invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createArray()Lcom/facebook/react/bridge/WritableArray;
move-result-object v0
invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createArray()Lcom/facebook/react/bridge/WritableArray;
move-result-object v1
new-instance v2, Ljava/util/HashMap;
invoke-direct {v2}, Ljava/util/HashMap;-><init>()V
const-string v3, "error"
sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
invoke-virtual {v2, v3, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
const-string v3, "keys"
invoke-virtual {v2, v3, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
invoke-virtual {v2}, Ljava/util/HashMap;->toString()Ljava/lang/String;
move-result-object v0
invoke-interface {v1, v0}, Lcom/facebook/react/bridge/WritableArray;->pushString(Ljava/lang/String;)V
invoke-static {p0, v1}, Lcom/reactnative/bridge/RnBridge;->sendEventArray(Ljava/lang/String;Lcom/facebook/react/bridge/WritableArray;)V
:try_end_0
.catchall {:try_start_0 .. :try_end_0} :catchall_0
goto :goto_0
:catchall_0
move-exception p0
:goto_0
return-void
.end method
"""

    private val API_RESPONSE_SANITIZER_INTERCEPTOR_SMALI = """
.class public final Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;
.super Ljava/lang/Object;
.implements Lokhttp3/Interceptor;
.field public static final INSTANCE:Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;
.field private static final MAX_PEEK_BYTES:J = 0x1000000L
.method static constructor <clinit>()V
.locals 1
new-instance v0, Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;
invoke-direct {v0}, Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;-><init>()V
sput-object v0, Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;->INSTANCE:Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;
return-void
.end method
.method private constructor <init>()V
.locals 0
invoke-direct {p0}, Ljava/lang/Object;-><init>()V
return-void
.end method
.method public static install(Lokhttp3/OkHttpClient${'$'}Builder;)V
.locals 3
if-nez p0, :cond_0
return-void
:cond_0
invoke-virtual {p0}, Lokhttp3/OkHttpClient${'$'}Builder;->interceptors()Ljava/util/List;
move-result-object v0
if-nez v0, :cond_1
return-void
:cond_1
const/4 v1, 0x0
:goto_0
invoke-interface {v0}, Ljava/util/List;->size()I
move-result v2
if-ge v1, v2, :cond_3
invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;
move-result-object v2
instance-of v2, v2, Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;
if-eqz v2, :cond_2
return-void
:cond_2
add-int/lit8 v1, v1, 0x1
goto :goto_0
:cond_3
sget-object v0, Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;->INSTANCE:Lapp/morphe/airtel/ApiResponseSanitizerInterceptor;
invoke-virtual {p0, v0}, Lokhttp3/OkHttpClient${'$'}Builder;->addInterceptor(Lokhttp3/Interceptor;)Lokhttp3/OkHttpClient${'$'}Builder;
return-void
.end method
.method public intercept(Lokhttp3/Interceptor${'$'}Chain;)Lokhttp3/Response;
.locals 5
.annotation system Ldalvik/annotation/Throws;
value = {
Ljava/io/IOException;
}
.end annotation
invoke-interface {p1}, Lokhttp3/Interceptor${'$'}Chain;->request()Lokhttp3/Request;
move-result-object v0
invoke-interface {p1, v0}, Lokhttp3/Interceptor${'$'}Chain;->proceed(Lokhttp3/Request;)Lokhttp3/Response;
move-result-object p1
sget-boolean v1, Lapp/morphe/airtel/LayoutSanitizer;->debloatHome:Z
if-nez v1, :cond_0
sget-boolean v1, Lapp/morphe/airtel/LayoutSanitizer;->debloatSideMenu:Z
if-nez v1, :cond_0
return-object p1
:cond_0
invoke-virtual {p1}, Lokhttp3/Response;->code()I
move-result v1
const/16 v2, 0xc8
if-eq v1, v2, :cond_1
return-object p1
:cond_1
invoke-virtual {p1}, Lokhttp3/Response;->body()Lokhttp3/ResponseBody;
move-result-object v1
if-nez v1, :cond_2
return-object p1
:cond_2
invoke-virtual {v1}, Lokhttp3/ResponseBody;->contentType()Lokhttp3/MediaType;
move-result-object v2
if-eqz v2, :cond_6
invoke-virtual {v2}, Lokhttp3/MediaType;->toString()Ljava/lang/String;
move-result-object v3
sget-object v4, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
invoke-virtual {v3, v4}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
move-result-object v3
const-string v4, "json"
invoke-virtual {v3, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
move-result v3
if-nez v3, :cond_3
goto :goto_1
:cond_3
const-wide/32 v3, 0x1000000
:try_start_0
invoke-virtual {p1, v3, v4}, Lokhttp3/Response;->peekBody(J)Lokhttp3/ResponseBody;
move-result-object v3
invoke-virtual {v3}, Lokhttp3/ResponseBody;->string()Ljava/lang/String;
move-result-object v3
invoke-virtual {v0}, Lokhttp3/Request;->url()Lokhttp3/HttpUrl;
move-result-object v0
invoke-virtual {v0}, Lokhttp3/HttpUrl;->toString()Ljava/lang/String;
move-result-object v0
invoke-static {v0, v3}, Lapp/morphe/airtel/LayoutSanitizer;->sanitizeApiResponse(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
move-result-object v4
:try_end_0
.catchall {:try_start_0 .. :try_end_0} :catchall_1
if-eqz v4, :cond_4
invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
move-result v0
if-eqz v0, :cond_5
:cond_4
return-object p1
:cond_5
:try_start_1
invoke-virtual {v1}, Lokhttp3/ResponseBody;->close()V
:try_end_1
.catchall {:try_start_1 .. :try_end_1} :catchall_0
goto :goto_0
:catchall_0
move-exception v0
:goto_0
:try_start_2
invoke-static {v4, v2}, Lokhttp3/ResponseBody;->create(Ljava/lang/String;Lokhttp3/MediaType;)Lokhttp3/ResponseBody;
move-result-object v0
invoke-virtual {p1}, Lokhttp3/Response;->newBuilder()Lokhttp3/Response${'$'}Builder;
move-result-object v1
invoke-virtual {v1, v0}, Lokhttp3/Response${'$'}Builder;->body(Lokhttp3/ResponseBody;)Lokhttp3/Response${'$'}Builder;
move-result-object v0
invoke-virtual {v0}, Lokhttp3/Response${'$'}Builder;->build()Lokhttp3/Response;
move-result-object p1
:try_end_2
.catchall {:try_start_2 .. :try_end_2} :catchall_1
return-object p1
:catchall_1
move-exception v0
return-object p1
:cond_6
:goto_1
return-object p1
.end method
"""
}
