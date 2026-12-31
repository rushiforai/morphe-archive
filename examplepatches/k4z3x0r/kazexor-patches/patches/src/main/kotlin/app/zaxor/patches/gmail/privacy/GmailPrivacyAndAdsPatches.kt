/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/gmail/privacy/GmailPrivacyAndAdsPatches.kt
// Kotlin / Morphe Patcher 2.7 / Gmail Ads, Telemetry, Remote Image Blocker, Link Tracker Stripper, Smart Compose & Link Guard
// Portions derived from https://github.com/bearinmindcat/morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.gmail.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.gmail.settings.gmailSettingsMenuPatch
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_PRIVACY
import app.zaxor.patches.gmail.shared.GmailConstants.COMPATIBILITY_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.DONE_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.EXTENSION_MPE
import app.zaxor.patches.gmail.shared.GmailConstants.HOOKS_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.LINKS_CLASS
import app.zaxor.patches.gmail.shared.GmailFeatureId
import app.zaxor.patches.gmail.shared.addGmailInstructionsAtLabel
import app.zaxor.patches.gmail.shared.gmailClassesLogging
import app.zaxor.patches.gmail.shared.gmailLocalRegisterCount
import app.zaxor.patches.gmail.shared.gmailMethodsUsing
import app.zaxor.patches.gmail.shared.gmailMutable
import app.zaxor.patches.gmail.shared.gmailSingle
import app.zaxor.patches.gmail.shared.gmailStringOrNull
import app.zaxor.patches.gmail.shared.hookGmailEarlyReturnBool
import app.zaxor.patches.gmail.shared.hookGmailEarlyReturnVoid
import app.zaxor.patches.gmail.shared.markGmailFeatureApplied
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val LISTENABLE_FUTURE = "Lcom/google/common/util/concurrent/ListenableFuture;"
private val AD_LOOKUPS = setOf(
    "AdItemsCoordinatorImpl.getAdEntriesForViewType",
    "AdItemsCoordinatorImpl.getAdEntriesForPromoFilterChip",
)

// 1. Hide Ads (Live-toggleable AdItemsCoordinatorImpl fetch bypass)
@Suppress("unused")
val gmailHideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Live-toggleable removal of sponsored mail from Primary, Promotions, and Social tabs (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.HIDE_ADS)
        val lookups = gmailMethodsUsing(AD_LOOKUPS)
        val found = AD_LOOKUPS.map { lookups.gmailSingle(it, "ad lookup") }
        val coordinator = found.map { it.type }.distinct().singleOrNull()
            ?: throw PatchException("Gmail Hide ads: the two ad lookups are no longer in one class")

        val fetches = found.map { lookup ->
            lookup.method.implementation!!.instructions.mapNotNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                    insn.opcode == Opcode.INVOKE_DIRECT && it.definingClass == coordinator &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                        it.returnType == LISTENABLE_FUTURE
                }?.name
            }.distinct().singleOrNull()
                ?: throw PatchException("Gmail Hide ads: lookup ${lookup.method.name} no longer calls one fetch")
        }.distinct()
        val fetchName = fetches.singleOrNull()
            ?: throw PatchException("Gmail Hide ads: lookups call different fetches: $fetches")

        mutableClassDefBy(coordinator).methods.single {
            it.name == fetchName && it.returnType == LISTENABLE_FUTURE && it.parameterTypes.size == 1
        }.apply {
            if (!AccessFlags.PRIVATE.isSet(accessFlags)) {
                throw PatchException("Gmail Hide ads: ad fetch is no longer private")
            }
            if (implementation!!.registerCount < 3 || gmailLocalRegisterCount() < 1) {
                throw PatchException("Gmail Hide ads: ad fetch has no free local register")
            }
            val orig = implementation!!.instructions.first()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->isHideAdsActive()Z
                    move-result v0
                    if-eqz v0, :zaxor_gmail_ads_orig
                    invoke-static {}, $DONE_CLASS->noAds()$LISTENABLE_FUTURE
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
                ExternalLabel("zaxor_gmail_ads_orig", orig),
            )
        }
    }
}

// 2. Remove Telemetry (Manifest Phenotype/Primes/AD_ID/Cronet + live-toggleable link-click & GrowthKit)
private val PHENOTYPE_PACKAGES = listOf(
    "com.google.android.gms.clearcut_client",
    "com.google.android.libraries.performance.primes",
    "clienttracing.android",
    "com.google.android.libraries.surveys",
)
private val PHENOTYPE_KEY = Regex(
    """com\.google\.android\.gms\.phenotype\.(?:heterodyne_info\.binarypb|registration\.binarypb|registration\.xml):(.+)""",
)
private const val PRIMES_RECEIVER = "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver"
private const val CRONET_TELEMETRY = "android.net.http.EnableTelemetry"
private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)
private const val AD_SERVICES_LIBRARY = "android.ext.adservices"
private const val LINK_CLICK = "Failed to log interaction of type MESSAGE_LINK_CLICK"
private const val SURVEY_HOST = "scone-pa.googleapis.com"
private const val SURVEY_FEEDBACK_HOST = "feedback-pa.googleapis.com"
private val PROMO_HOSTS = mapOf(
    "https://appsgrowthpromo-pa.googleapis.com" to "https://appsgrowthpromo-pa.invalid",
    "appsgrowthpromo-pa.googleapis.com" to "appsgrowthpromo-pa.invalid",
)
private const val GROWTHKIT_FAILED = "GrowthKit failed to start."

private val gmailTelemetryManifestPatch = resourcePatch(
    description = "Deregisters Gmail logging, performance, tracing, and survey libraries, turns Cronet telemetry off, and removes ad ID permissions.",
) {
    execute {
        var keys = 0
        var components = 0
        var permissions = 0
        var cronet = 0
        var libraries = 0
        document("AndroidManifest.xml").use { manifest ->
            fun all(tag: String) = manifest.getElementsByTagName(tag).let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            val doomed = all("meta-data").filter { element ->
                PHENOTYPE_KEY.matchEntire(element.getAttribute("android:name"))?.groupValues?.get(1) in PHENOTYPE_PACKAGES
            } + all("receiver").filter { it.getAttribute("android:name") == PRIMES_RECEIVER } +
                all("uses-permission").filter { it.getAttribute("android:name") in AD_ID_PERMISSIONS } +
                all("uses-library").filter { it.getAttribute("android:name") == AD_SERVICES_LIBRARY }
            for (element in doomed) {
                when (element.tagName) {
                    "meta-data" -> keys++
                    "receiver" -> components++
                    "uses-library" -> libraries++
                    else -> permissions++
                }
                element.parentNode.removeChild(element)
            }
            for (element in all("meta-data").filter { it.getAttribute("android:name") == CRONET_TELEMETRY }) {
                element.setAttribute("android:value", "false")
                cronet++
            }
        }

        var assets = 0
        for (pkg in PHENOTYPE_PACKAGES) {
            val path = "assets/phenotype/${pkg.replace('.', '_')}_package_metadata.binarypb"
            val f = get(path)
            if (!f.exists()) continue
            if (f.delete()) {
                assets++
            }
        }

        if (keys < 3 * PHENOTYPE_PACKAGES.size - 1 || assets < PHENOTYPE_PACKAGES.size ||
            components < 1 || permissions < AD_ID_PERMISSIONS.size || cronet < 1 || libraries < 1
        ) {
            throw PatchException(
                "Gmail Remove telemetry manifest mismatch: keys=$keys assets=$assets components=$components " +
                    "permissions=$permissions cronet=$cronet libraries=$libraries",
            )
        }
    }
}

@Suppress("unused")
val gmailRemoveTelemetryPatch = bytecodePatch(
    name = "Remove telemetry",
    description = "Stops Clearcut/Primes/Cronet telemetry, surveys, promo fetches, GrowthKit, and live-toggleable link-click tracking (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch, gmailTelemetryManifestPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.REMOVE_TELEMETRY)
        val anchors = gmailMethodsUsing(setOf(LINK_CLICK, SURVEY_HOST, GROWTHKIT_FAILED) + PROMO_HOSTS.keys)

        // 1. Link taps in a message: live-toggleable early return
        val linkClick = anchors.gmailSingle(LINK_CLICK, "link-click logging")
        gmailMutable(linkClick).apply {
            if (returnType != "V" || parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")) {
                throw PatchException("Gmail: link-click logging is no longer (String)V")
            }
            if (!hookGmailEarlyReturnVoid(this, "isRemoveTelemetryActive")) {
                addInstructions(0, "return-void")
            }
        }

        // 2. Surveys: route to RFC 2606 .invalid
        val surveyHost = anchors.gmailSingle(SURVEY_HOST, "survey host")
        gmailMutable(surveyHost).apply {
            if (returnType != "Ljava/lang/String;" || parameterTypes.isNotEmpty()) {
                throw PatchException("Gmail: survey host is no longer ()String")
            }
            val instructions = implementation!!.instructions.toList()
            var hosts = 0
            for ((index, insn) in instructions.withIndex()) {
                val string = insn.gmailStringOrNull() ?: continue
                if (string != SURVEY_HOST && string != SURVEY_FEEDBACK_HOST) continue
                replaceInstruction(index, "const-string v${(insn as OneRegisterInstruction).registerA}, \"scone-pa.invalid\"")
                hosts++
            }
            if (hosts != 2) throw PatchException("Gmail: survey host getter expected 2 hosts, found $hosts")
        }

        // 3. Promotions server: route to RFC 2606 .invalid
        var promos = 0
        for ((host, invalid) in PROMO_HOSTS) {
            for (found in anchors[host].orEmpty()) {
                gmailMutable(found).apply {
                    val instructions = implementation!!.instructions.toList()
                    for ((index, insn) in instructions.withIndex()) {
                        if (insn.gmailStringOrNull() != host) continue
                        val opcode = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                        replaceInstruction(index, "$opcode v${(insn as OneRegisterInstruction).registerA}, \"$invalid\"")
                        promos++
                    }
                }
            }
        }
        if (promos < 2 || PROMO_HOSTS.keys.any { anchors[it].isNullOrEmpty() }) {
            throw PatchException("Gmail: expected promotion servers in Chat config, found $promos")
        }

        // 4. GrowthKit start-up: live-toggleable immediate Done.nothing()
        val failed = anchors.gmailSingle(GROWTHKIT_FAILED, "GrowthKit start-up")
        val code = failed.method.implementation!!.instructions.toList()
        val at = code.indexOfFirst { it.gmailStringOrNull() == GROWTHKIT_FAILED }
        val starter = code.subList(0, at).lastOrNull { it.opcode == Opcode.SGET_OBJECT }
            ?.let { ((it as ReferenceInstruction).reference as FieldReference).definingClass }
            ?: throw PatchException("Gmail: GrowthKit start-up logger not found")
        val starts = classDefBy(starter).methods.filter {
            it.returnType == LISTENABLE_FUTURE && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val start = starts.singleOrNull()
            ?: throw PatchException("Gmail: GrowthKit start-up expected 1 start method in $starter, found ${starts.size}")
        mutableClassDefBy(starter).methods.single {
            it.name == start.name && it.returnType == LISTENABLE_FUTURE && it.parameterTypes.isEmpty()
        }.apply {
            if (implementation!!.registerCount < 2 || gmailLocalRegisterCount() < 1) {
                throw PatchException("Gmail: GrowthKit start has no free local register")
            }
            val orig = implementation!!.instructions.first()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->isRemoveTelemetryActive()Z
                    move-result v0
                    if-eqz v0, :zaxor_gmail_gk_orig
                    invoke-static {}, $DONE_CLASS->nothing()$LISTENABLE_FUTURE
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
                ExternalLabel("zaxor_gmail_gk_orig", orig),
            )
        }
    }
}

// 3. Block Remote Images (Live-toggleable straight-line filterShowImagesSetting at RETURN_VOID)
private const val MAIL_SETTINGS = "Lcom/android/mail/providers/Settings;"
private const val SHOW_IMAGES = "show_images"

@Suppress("unused")
val gmailBlockRemoteImagesPatch = bytecodePatch(
    name = "Block remote images",
    description = "Live-toggleably sets account external images to Ask before displaying so tracking pixels do not load automatically (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.BLOCK_REMOTE_IMAGES)
        val settings = mutableClassDefBy(MAIL_SETTINGS)
        val field = settings.methods.first {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/database/Cursor;")
        }.implementation!!.instructions.toList().let { code ->
            val at = code.indexOfFirst { it.gmailStringOrNull() == SHOW_IMAGES }
            if (at < 0) throw PatchException("Gmail: account settings no longer read \"$SHOW_IMAGES\"")
            code.drop(at).firstNotNullOfOrNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                    insn.opcode == Opcode.IPUT && it.definingClass == MAIL_SETTINGS && it.type == "I"
                }
            } ?: throw PatchException("Gmail: account settings no longer store \"$SHOW_IMAGES\" in an int")
        }

        var constructors = 0
        for (method in settings.methods.filter { it.name == "<init>" }) {
            val code = method.implementation!!.instructions.toList()
            val writes = code.any { insn ->
                insn.opcode == Opcode.IPUT && ((insn as ReferenceInstruction).reference as FieldReference).name == field.name
            }
            if (!writes) continue
            val parameterRegisters = 1 + method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
            if (method.implementation!!.registerCount <= parameterRegisters) {
                throw PatchException("Gmail: settings constructor has no free register")
            }
            if (method.implementation!!.registerCount - parameterRegisters > 15) {
                throw PatchException("Gmail: settings constructor this is past v15")
            }
            if (isParamRegisterClobbered(method, 0)) {
                throw PatchException("Gmail: settings constructor clobbered p0 before return-void")
            }
            val returns = code.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
            for (index in returns.reversed()) {
                method.addGmailInstructionsAtLabel(
                    index,
                    """
                        iget v0, p0, $MAIL_SETTINGS->${field.name}:I
                        invoke-static { v0 }, $HOOKS_CLASS->filterShowImagesSetting(I)I
                        move-result v0
                        iput v0, p0, $MAIL_SETTINGS->${field.name}:I
                    """.trimIndent(),
                )
            }
            constructors++
        }
        if (constructors != 5) {
            throw PatchException("Gmail: expected 5 account settings constructors, found $constructors")
        }
    }
}

// 4. Strip Link Trackers (Live-toggleable redirect unwrapper & utm/click-id stripper)
private const val CONVERSATION_WEB_VIEW_CLIENT = "com/android/mail/browse/cv/AbstractConversationWebViewClient"

@Suppress("unused")
val gmailStripLinkTrackersPatch = bytecodePatch(
    name = "Strip link trackers",
    description = "Live-toggleably opens links without Google's redirect and without utm/click-tracking parameters while preserving phishing warnings (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.STRIP_LINK_TRACKERS)
        val client = gmailClassesLogging(CONVERSATION_WEB_VIEW_CLIENT).singleOrNull()
            ?: throw PatchException("Gmail: message view link handler ($CONVERSATION_WEB_VIEW_CLIENT) not found")
        val method = mutableClassDefBy(client.type).methods.singleOrNull {
            it.name == "shouldOverrideUrlLoading" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/webkit/WebView;", "Ljava/lang/String;")
        } ?: throw PatchException("Gmail: link handler no longer has shouldOverrideUrlLoading(WebView, String)")
        method.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $LINKS_CLASS->clean(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """.trimIndent(),
        )
    }
}

// 5. Turn Off Smart Compose & Smart Reply (Live-toggleable getters)
private val SMART_COMPOSE_PREFS = setOf("sc_enabled", "sr-enabled")

@Suppress("unused")
val gmailTurnOffSmartComposePatch = bytecodePatch(
    name = "Turn off Smart Compose",
    description = "Live-toggleably turns off Smart Compose and Smart Reply so typed drafts are not sent to Google for suggestions (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.TURN_OFF_SMART_COMPOSE)
        val users = gmailMethodsUsing(SMART_COMPOSE_PREFS)
        for (key in SMART_COMPOSE_PREFS) {
            val getters = users[key].orEmpty().filter { found ->
                found.method.returnType == "Z" && found.method.parameterTypes.isEmpty() &&
                    found.method.implementation!!.instructions.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroid/content/SharedPreferences;" && it.name == "getBoolean"
                        } == true
                    }
            }
            val getter = getters.singleOrNull()
                ?: throw PatchException("Gmail: expected one getter of \"$key\", found ${getters.size}")
            gmailMutable(getter).apply {
                if (implementation!!.registerCount < 2) {
                    throw PatchException("Gmail: \"$key\" getter has no free register")
                }
                if (!hookGmailEarlyReturnBool(this, "isTurnOffSmartComposeActive", false)) {
                    addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                }
            }
        }
    }
}

// 6. Original X0R Patch: External Link Safety Guard (Opt-in clean destination preview confirmation)
@Suppress("unused")
val gmailExternalLinkGuardPatch = bytecodePatch(
    name = "External link safety guard",
    description = "Original X0R opt-in link preview dialog displaying the cleaned destination host before opening external http(s) links from email messages.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.EXTERNAL_LINK_GUARD)
        val client = gmailClassesLogging(CONVERSATION_WEB_VIEW_CLIENT).singleOrNull()
            ?: throw PatchException("Gmail External link guard: link handler ($CONVERSATION_WEB_VIEW_CLIENT) not found")
        val method = mutableClassDefBy(client.type).methods.singleOrNull {
            it.name == "shouldOverrideUrlLoading" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/webkit/WebView;", "Ljava/lang/String;")
        } ?: throw PatchException("Gmail External link guard: shouldOverrideUrlLoading(WebView, String) not found")
        if (method.gmailLocalRegisterCount() < 1) {
            throw PatchException("Gmail External link guard: shouldOverrideUrlLoading has no free local register")
        }
        val orig = method.implementation!!.instructions.first()
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p2 }, $HOOKS_CLASS->onExternalLinkIntercepted(Landroid/webkit/WebView;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :zaxor_gmail_link_guard_pass
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_gmail_link_guard_pass", orig),
        )
    }
}
