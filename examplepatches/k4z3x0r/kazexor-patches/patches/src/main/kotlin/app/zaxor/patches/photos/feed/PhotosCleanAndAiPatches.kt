/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/feed/PhotosCleanAndAiPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 5 Clean Feed, AI & Telemetry patches (adapted from bearinmindcat GPL-3.0 + live runtime toggles)
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.photos.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_CLEAN_AI
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.ensurePhotosPromoRenderHooked
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosContainsIntLiteral
import app.zaxor.patches.photos.shared.photosContainsString
import app.zaxor.patches.photos.shared.photosFieldRef
import app.zaxor.patches.photos.shared.photosLocalRegisterCount
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosMutable
import app.zaxor.patches.photos.shared.photosStringRef
import app.zaxor.patches.photos.shared.resolvePhotosPublicResourceId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val ASK_PHOTOS_AVAILABILITY = "Could not get availability of Ask Photos"
private const val ASK_PHOTOS_SETTINGS = "AskPhotosFeatureSettings(isReadyToQueryAskPhotos="
private const val PHOTO_REMIX = "LAUNCH_PHOTO_REMIX"
private const val MAGIC_EDITOR_OFF = "debug.photos.disable_udon"
private const val BOOLEAN_SUPPLIER = "Ljava/util/function/BooleanSupplier;"
private val TOOL_KEYS = setOf("outfit_try_on", "image_to_video", "poptart")
private val AI_TOOL_TITLE_RES_NAMES = listOf(
    "photos_editor_bluejay_phototovideo_soba_create_title",
    "photos_editor_bluejay_looks_section_title",
    "photos_auratab_impl_shortcuts_outfit_try_on_title",
    "photos_auratab_impl_shortcuts_poptart_title",
    "photos_auratab_impl_shortcuts_remix_title",
    "photos_auratab_impl_shortcuts_remix_title_with_soba",
    "photos_auratab_impl_shortcuts_photo_to_video_title",
)

private val PHENOTYPE_TELEMETRY_PACKAGES = setOf(
    "com.google.android.gms.clearcut_client",
    "com.google.android.libraries.performance.primes",
    "com.google.android.libraries.surveys",
)
private val PHENOTYPE_KEY_RE = Regex(
    """com\.google\.android\.gms\.phenotype\.(?:heterodyne_info\.binarypb|registration\.binarypb|registration\.xml):(.+)""",
)
private val TELEMETRY_RECEIVERS = setOf(
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
    "com.google.android.apps.photos.analytics.install.InstallReceiver",
)
private const val CRONET_TELEMETRY = "android.net.http.EnableTelemetry"
private const val AD_ID_PERM = "com.google.android.gms.permission.AD_ID"
private const val CORE_ENGAGEMENT = "core_engagement"
private const val SURVEY_HOST = "scone-pa.googleapis.com"
private const val SURVEY_FEEDBACK_HOST = "feedback-pa.googleapis.com"
private const val GROWTHKIT_FAILED = "GrowthKit failed to start."
private const val IMMEDIATE_FUTURE = "com.google.common.util.concurrent.ImmediateFuture"

// ---------------------------------------------------------------------------
// 1. Hide AI & Gemini tools (Ask Photos, Create Remix, Magic Editor, AI promos)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHideAiToolsPatch = patch(
    name = "Hide AI & Gemini tools",
    description = "Hides Ask Photos, Gemini, Help me edit, Magic Editor, Remix, Photo-to-Video and generative Create tools (toggleable in Photos X0R; adapted from bearinmindcat GPL-3.0).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_AI_TOOLS)
        ensurePhotosPromoRenderHooked()

        val anchors = photosMethodsUsing(setOf(ASK_PHOTOS_AVAILABILITY, ASK_PHOTOS_SETTINGS, MAGIC_EDITOR_OFF) + TOOL_KEYS)

        // 1a. Ask Photos availability getters (runtime-gated via PhotosHooks.shouldHideAiTools()).
        val getters = anchors[ASK_PHOTOS_AVAILABILITY].orEmpty()
        if (getters.size < 4 || getters.map { it.type }.toSet().size != 1 || getters.any { it.method.returnType != "Z" }) {
            throw PatchException("Photos: Ask Photos availability store changed (${getters.size} getters).")
        }
        for (getter in getters) {
            val mut = photosMutable(getter)
            if (mut.photosLocalRegisterCount() < 1) continue
            val orig = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldHideAiTools()Z
                    move-result v0
                    if-eqz v0, :zaxor_photos_allow_ask
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_photos_allow_ask", orig),
            )
        }

        // 1b. AskPhotosFeatureSettings constructor -> force (ready=false, state=INELIGIBLE=1) when enabled.
        val settingsHit = anchors[ASK_PHOTOS_SETTINGS]?.singleOrNull()
            ?: throw PatchException("Photos: AskPhotosFeatureSettings not found.")
        val settingsCls = settingsHit.classDef
        if (settingsCls.methods.none { it.photosContainsString("INELIGIBLE") }) {
            throw PatchException("Photos: AskPhotosFeatureSettings missing INELIGIBLE anchor.")
        }
        val ctor = mutableClassDefBy(settingsCls.type).methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "I", "Ljava/util/List;")
        } ?: throw PatchException("Photos: AskPhotosFeatureSettings constructor changed.")
        ctor.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->filterAskPhotosReady(Z)Z
                move-result p1
                invoke-static/range { p2 .. p2 }, $HOOKS_CLASS->filterAskPhotosState(I)I
                move-result p2
            """.trimIndent(),
        )

        // 1c. Create tab launch-action adder (filters LAUNCH_PHOTO_REMIX / VIDEO_REMIX / etc. at runtime).
        val remixClasses = mutableSetOf<String>()
        classDefForEach { cls ->
            if (!cls.type.startsWith(EXTENSION_PREFIX) && cls.methods.any { it.photosContainsString(PHOTO_REMIX) }) {
                remixClasses += cls.type
            }
        }
        val actionsType = remixClasses.singleOrNull()
            ?: throw PatchException("Photos: Create tab launch-actions enum not uniquely found (${remixClasses.size}).")
        val adders = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" || m.parameterTypes.size != 2) continue
                if (m.parameterTypes[0].toString() != actionsType) continue
                val readsNum = m.implementation?.instructions?.any { insn ->
                    val r = insn.photosMethodRef()
                    r != null && r.definingClass == actionsType && r.returnType == "I"
                } == true
                if (readsNum) adders += cls.type to m.name
            }
        }
        val (adderCls, adderName) = adders.singleOrNull()
            ?: throw PatchException("Photos: Create tab launch-action adder not uniquely found (${adders.size}).")
        val mutAdder = mutableClassDefBy(adderCls).methods.single {
            it.name == adderName && it.parameterTypes.firstOrNull()?.toString() == actionsType
        }
        if (mutAdder.photosLocalRegisterCount() < 1) {
            throw PatchException("Photos: Create tab launch-action adder has no free local register.")
        }
        val adderFirst = mutAdder.getInstruction(0)
        mutAdder.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->shouldBlockCreateAiAction(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :zaxor_photos_allow_action
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_photos_allow_action", adderFirst),
        )

        // 1d. Built-in Create tool row list filter (resolved dynamically via public.xml, zero hardcoded hex IDs).
        val toolTitleIds = AI_TOOL_TITLE_RES_NAMES.mapNotNull { resolvePhotosPublicResourceId("string", it) }
        val rowCandidates = TOOL_KEYS.map { key ->
            anchors[key].orEmpty()
                .filter { it.method.returnType == "Ljava/util/List;" && it.method.parameterTypes.isEmpty() }
                .map { it.type to it.method.name }.toSet()
        }.reduce { a, b -> a intersect b }
        if (rowCandidates.size == 1 && toolTitleIds.isNotEmpty()) {
            val (rowCls, rowName) = rowCandidates.single()
            val titlesCsv = toolTitleIds.joinToString(",")
            applyPhotosDefault("photos_create_ai_title_ids", titlesCsv)
            val mutRow = mutableClassDefBy(rowCls).methods.single {
                it.name == rowName && it.returnType == "Ljava/util/List;" && it.parameterTypes.isEmpty()
            }
            val insns = mutRow.implementation!!.instructions.toList()
            val retIndices = insns.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
            for (idx in retIndices.reversed()) {
                val listReg = (insns[idx] as OneRegisterInstruction).registerA
                // Replace return-object in-place so existing branch targets hit the hook too, with 0 scratch regs!
                mutRow.addInstructions(
                    idx + 1,
                    """
                        move-result-object v$listReg
                        return-object v$listReg
                    """.trimIndent(),
                )
                mutRow.replaceInstruction(
                    idx,
                    "invoke-static/range { v$listReg .. v$listReg }, $HOOKS_CLASS->filterCreateToolsDefault(Ljava/util/List;)Ljava/util/List;",
                )
            }
        }

        // 1e. Magic Editor ("debug.photos.disable_udon") dynamic BooleanSupplier backed by PhotosSettings!
        val udonHit = anchors[MAGIC_EDITOR_OFF]?.singleOrNull()
            ?: throw PatchException("Photos: Magic Editor debug.photos.disable_udon switch not found.")
        val mutUdon = photosMutable(udonHit)
        val udonCode = mutUdon.implementation!!.instructions.toList()
        val at = udonCode.indexOfFirst { it.photosStringRef() == MAGIC_EDITOR_OFF }
        val callIdx = (at + 1 until udonCode.size).firstOrNull { i ->
            val r = udonCode[i].photosMethodRef()
            udonCode[i].opcode == Opcode.INVOKE_VIRTUAL &&
                r?.parameterTypes?.map(CharSequence::toString) == listOf(BOOLEAN_SUPPLIER)
        }?.takeIf { it - at < 12 }
            ?: throw PatchException("Photos: Magic Editor switch no longer passes BooleanSupplier.")
        val supplierReg = (udonCode[callIdx] as FiveRegisterInstruction).registerD
        mutUdon.addInstruction(
            callIdx,
            "sget-object v$supplierReg, $HOOKS_CLASS->MAGIC_EDITOR_OFF_SUPPLIER:$BOOLEAN_SUPPLIER",
        )
    }
}

// ---------------------------------------------------------------------------
// 2. Hide Google One & storage promos (+ account menu storage upsell card)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHideStoragePromosPatch = patch(
    name = "Hide Google One & storage promos",
    description = "Hides Google One upgrade offers, backup nags, winback banners, and the account menu storage upsell card (toggleable live in Photos X0R).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_STORAGE_PROMOS)
        ensurePhotosPromoRenderHooked()

        val cardTitleId = resolvePhotosPublicResourceId("string", "og_bento_storage_card_title")
            ?: throw PatchException("Photos: Could not resolve R.string.og_bento_storage_card_title.")
        val builders = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.isNotEmpty() || !m.returnType.startsWith("L")) continue
                if (m.photosContainsIntLiteral(cardTitleId)) {
                    builders += cls.type to m.name
                }
            }
        }
        val (cardCls, cardMethod) = builders.singleOrNull()
            ?: throw PatchException("Photos: Storage card builder not uniquely found (${builders.size}).")
        val mutCard = mutableClassDefBy(cardCls).methods.single {
            it.name == cardMethod && it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
        }
        if (mutCard.photosLocalRegisterCount() < 1) {
            throw PatchException("Photos: Storage card builder lacks 1 local register.")
        }
        val orig = mutCard.getInstruction(0)
        mutCard.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->shouldHideStorageCard()Z
                move-result v0
                if-eqz v0, :zaxor_photos_show_storage_card
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_photos_show_storage_card", orig),
        )
    }
}

// ---------------------------------------------------------------------------
// 3. Hide Memories & Creations nags
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHideMemoriesNagsPatch = patch(
    name = "Hide Memories & Creations nags",
    description = "Suppresses 'Try this' launch promos, Create tab stamps, and intrusive memory feature tooltips while preserving legal and storage-full alerts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_MEMORIES_NAGS)
        ensurePhotosPromoRenderHooked()
    }
}

// ---------------------------------------------------------------------------
// 4. Hide print & photo-book offers
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHidePrintShopOffersPatch = patch(
    name = "Hide print & photo-book offers",
    description = "Blocks photo-book, canvas, mug and retail print store upsell banners inside Google Photos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_PRINT_SHOP_OFFERS)
        ensurePhotosPromoRenderHooked()
    }
}

// ---------------------------------------------------------------------------
// 5. Remove telemetry & analytics (Clearcut, Primes, Surveys, Firebase, Cronet, GrowthKit)
// ---------------------------------------------------------------------------
private val photosTelemetryAssetCleanupPatch = resourcePatch {
    execute {
        for (pkg in PHENOTYPE_TELEMETRY_PACKAGES) {
            val assetPath = "assets/phenotype/${pkg.replace('.', '_')}_package_metadata.binarypb"
            if (get(assetPath).exists()) {
                delete(assetPath)
            }
        }
    }
}

@Suppress("unused")
val photosRemoveTelemetryPatch = patch(
    name = "Remove telemetry & analytics",
    description = "Deregisters Clearcut/Primes/Surveys Phenotype libraries, disables Cronet & Firebase Analytics, removes AD_ID permission, redirects HaTS survey hosts to .invalid, and blocks GrowthKit promo startup (adapted from bearinmindcat GPL-3.0).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch, photosTelemetryAssetCleanupPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.REMOVE_TELEMETRY)

        // 5a. Manifest cleanup
        var removedMeta = 0
        var removedReceivers = 0
        var removedAdId = 0
        document("AndroidManifest.xml").use { manifest ->
            fun all(tag: String) = manifest.getElementsByTagName(tag).let { nl ->
                (0 until nl.length).mapNotNull { nl.item(it) as? Element }
            }
            val doomed = all("meta-data").filter { el ->
                PHENOTYPE_KEY_RE.matchEntire(el.getAttribute("android:name"))?.groupValues?.get(1) in PHENOTYPE_TELEMETRY_PACKAGES
            } + all("receiver").filter { it.getAttribute("android:name") in TELEMETRY_RECEIVERS } +
                all("uses-permission").filter { it.getAttribute("android:name") == AD_ID_PERM }
            for (el in doomed) {
                when (el.tagName) {
                    "meta-data" -> removedMeta++
                    "receiver" -> removedReceivers++
                    else -> removedAdId++
                }
                el.parentNode?.removeChild(el)
            }
            for (el in all("meta-data").filter { it.getAttribute("android:name") == CRONET_TELEMETRY }) {
                el.setAttribute("android:value", "false")
            }
            val app = all("application").single()
            val firebaseOff = mapOf(
                "firebase_analytics_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
            )
            for ((k, v) in firebaseOff) {
                val existing = all("meta-data").firstOrNull { it.getAttribute("android:name") == k }
                if (existing != null) {
                    existing.setAttribute("android:value", v)
                } else {
                    val m = manifest.createElement("meta-data")
                    m.setAttribute("android:name", k)
                    m.setAttribute("android:value", v)
                    app.appendChild(m)
                }
            }
        }

        if (removedMeta == 0 && removedReceivers == 0) {
            throw PatchException("Photos: Remove telemetry matched 0 manifest telemetry components.")
        }

        // 5b. Bytecode: Firebase Analytics logger, HaTS Survey hosts & GrowthKit startup
        val anchors = photosMethodsUsing(setOf(CORE_ENGAGEMENT, SURVEY_HOST, GROWTHKIT_FAILED, IMMEDIATE_FUTURE))

        val faLogger = anchors[CORE_ENGAGEMENT].orEmpty().filter { hit ->
            hit.method.returnType == "V" && AccessFlags.PRIVATE.isSet(hit.method.accessFlags) &&
                hit.method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
        }.map { it.classDef }.distinctBy { it.type }.singleOrNull()
        if (faLogger != null) {
            val mutFa = mutableClassDefBy(faLogger.type)
            for (m in mutFa.methods) {
                if (m.returnType != "V" || AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                val params = m.parameterTypes.map(CharSequence::toString)
                val isRec = AccessFlags.PRIVATE.isSet(m.accessFlags) &&
                    (params == listOf("Ljava/lang/String;", "Landroid/os/Bundle;") || params == listOf("I"))
                val isConsent = !AccessFlags.PRIVATE.isSet(m.accessFlags) && params == listOf("Z")
                if ((isRec || isConsent) && m.photosLocalRegisterCount() >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $HOOKS_CLASS->shouldBlockTelemetry()Z
                            move-result v0
                            if-eqz v0, :zaxor_photos_allow_fa
                            return-void
                        """.trimIndent(),
                        ExternalLabel("zaxor_photos_allow_fa", orig),
                    )
                }
            }
        }

        val surveyHit = anchors[SURVEY_HOST]?.singleOrNull()
        if (surveyHit != null && surveyHit.method.returnType == "Ljava/lang/String;" && surveyHit.method.parameterTypes.isEmpty()) {
            val mutSurvey = photosMutable(surveyHit)
            val insns = mutSurvey.implementation!!.instructions.toList()
            for ((idx, insn) in insns.withIndex()) {
                val s = insn.photosStringRef() ?: continue
                if (s == SURVEY_HOST || s == SURVEY_FEEDBACK_HOST) {
                    val reg = (insn as OneRegisterInstruction).registerA
                    val op = if (insn.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                    mutSurvey.replaceInstruction(idx, "$op v$reg, \"scone-pa.invalid\"")
                }
            }
        }

        val failedHit = anchors[GROWTHKIT_FAILED]?.singleOrNull()
        val immediateCls = anchors[IMMEDIATE_FUTURE].orEmpty().map { it.classDef }.distinctBy { it.type }.singleOrNull()
        if (failedHit != null && immediateCls != null) {
            val code = failedHit.method.implementation!!.instructions.toList()
            val at = code.indexOfFirst { it.photosStringRef() == GROWTHKIT_FAILED }
            val starterType = if (at > 0) {
                code.subList(0, at).lastOrNull { it.opcode == Opcode.SGET_OBJECT }?.photosFieldRef()?.definingClass
            } else {
                null
            }
            if (starterType != null) {
                val mutStarter = mutableClassDefBy(starterType)
                val starts = mutStarter.methods.filter {
                    it.parameterTypes.isEmpty() && it.returnType.startsWith("L") &&
                        !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType.toString() in immediateCls.interfaces
                }
                if (starts.isNotEmpty() && starts.size <= 2) {
                    val futureType = starts.first().returnType.toString()
                    val doneField = immediateCls.fields.singleOrNull {
                        AccessFlags.STATIC.isSet(it.accessFlags) &&
                            AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                            it.type == futureType
                    }
                    if (doneField != null) {
                        for (m in starts) {
                            if (m.photosLocalRegisterCount() >= 1) {
                                val orig = m.getInstruction(0)
                                m.addInstructionsWithLabels(
                                    0,
                                    """
                                        invoke-static {}, $HOOKS_CLASS->shouldBlockTelemetry()Z
                                        move-result v0
                                        if-eqz v0, :zaxor_photos_allow_gk
                                        sget-object v0, ${immediateCls.type}->${doneField.name}:$futureType
                                        return-object v0
                                    """.trimIndent(),
                                    ExternalLabel("zaxor_photos_allow_gk", orig),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Auto-download AI models (MDD / Gemini Nano / Magic Eraser bypass)
// ---------------------------------------------------------------------------
private val photosAiModelsBypassOption = stringOption(
    key = "aiModelsBypassMode",
    default = "auto_seed",
    values = mapOf(
        "Auto-Seed AI Models" to "auto_seed",
        "Bypass MDD Wait (Manual Control)" to "bypass_mdd_wait",
        "Stock On-Demand" to "stock",
    ),
    title = "AI model download mode",
    description = "Auto-seeds Gemini Nano, Magic Eraser and MDD editing models or bypasses Play Store MDD wait.",
    required = true,
) { it in setOf("auto_seed", "bypass_mdd_wait", "stock") }

@Suppress("unused")
val photosAutoDownloadAiModelsPatch = patch(
    name = "Auto-download AI models",
    description = "Auto-seeds Gemini Nano, Magic Eraser, and MDD editing models so on-device AI tools work without Play Store MDD waits (toggleable in Photos X0R).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosAiModelsBypassOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.AUTO_DOWNLOAD_AI_MODELS)
        applyPhotosDefault("photos_ai_models_bypass_mode", photosAiModelsBypassOption.value ?: "auto_seed")

        val anchors = photosMethodsUsing(setOf("MobileDataDownload", "FileGroupStatus"))
        val mddReady = (anchors["MobileDataDownload"].orEmpty() + anchors["FileGroupStatus"].orEmpty())
            .filter { it.method.returnType == "Z" && it.method.parameterTypes.isEmpty() }
            .distinctBy { it.type to it.method.name }
        for (hit in mddReady.take(4)) {
            val mut = photosMutable(hit)
            if (mut.photosLocalRegisterCount() < 1) continue
            val orig = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBypassMddWait()Z
                    move-result v0
                    if-eqz v0, :zaxor_photos_stock_mdd
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_photos_stock_mdd", orig),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Restore Made for You & creation downloads
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosRestoreMadeForYouPatch = patch(
    name = "Restore Made for You & creation downloads",
    description = "Restores the Made for You carousel in the Create tab and enables local saving of Creations and Stories without cloud upload.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.RESTORE_MADE_FOR_YOU)

        val anchors = photosMethodsUsing(setOf("made_for_you", "story_download"))
        val getters = (anchors["made_for_you"].orEmpty() + anchors["story_download"].orEmpty())
            .filter { it.method.returnType == "Z" && it.method.parameterTypes.isEmpty() }
            .distinctBy { it.type to it.method.name }
        for (hit in getters.take(4)) {
            val mut = photosMutable(hit)
            if (mut.photosLocalRegisterCount() < 1) continue
            val orig = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldRestoreMadeForYou()Z
                    move-result v0
                    if-eqz v0, :zaxor_photos_stock_mfy
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_photos_stock_mfy", orig),
            )
        }
    }
}
