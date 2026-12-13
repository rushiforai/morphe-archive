/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/feed/PhotosCleanAndAiPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Clean Feed, AI, Bottom Nav & Telemetry patches

package app.zaxor.patches.photos.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.GuardOutcome
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_CLEAN_AI
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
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
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val ANCHOR_ASK_AVAILABILITY = "Could not get availability of Ask Photos"
private const val ANCHOR_ASK_SETTINGS = "AskPhotosFeatureSettings(isReadyToQueryAskPhotos="
private const val ANCHOR_REMIX_ENUM = "LAUNCH_PHOTO_REMIX"
private const val ANCHOR_UDON_FLAG = "debug.photos.disable_udon"
private const val ANCHOR_FALLBACK_SECTION_TOOLS = "fallback_section_tools"
private const val DESC_BOOL_SUPPLIER = "Ljava/util/function/BooleanSupplier;"

private val UDON_HIDDEN_ENABLE_FLAGS = listOf(
    "debug.photos.udon_enable_reimagine_add",
    "debug.photos.udon_enable_recomposer_preset",
    "debug.photos.udon_enable_background_replacement_preset",
    "debug.photos.udon_enable_showing_experimental_presets",
    "debug.photos.udon_enable_showing_unclip_preset",
    "debug.photos.udon_enable_reimagine_all_languages",
    "debug.photos.udon_expansion_unlimited",
    "debug.photos.udon_prompt_based_features",
    "debug.photos.bluejay_enable_all_photos_in_picker",
    "debug.photos.enable_nanastand_and_remix_on_ai_pro",
    "debug.photos.enable_magic_eraser_v3_models",
    "debug.photos.magic_eraser_on_3gb_devices",
    "debug.photos.enable_remix_creations_in_mfy_carousel",
    "debug.photos.enable_memories_content_provider",
)

private val ASK_EXT_ENABLE_FLAGS = listOf(
    "debug.photos.enable_agentic_automations",
    "debug.photos.enable_agentic_album",
    "debug.photos.enable_ask_in_1up",
    "debug.photos.enable_ask_in_stories",
    "debug.photos.enable_ask_album_creation_flows",
    "debug.photos.enable_ask_photos_search_album_creation",
    "debug.photos.enable_ask_photos_tts_output",
    "debug.photos.enable_ask_experimental_client_tools",
)

private val ASK_PROMO_HIDE_FLAGS = listOf(
    "debug.photos.hide_ask_photos_promos",
    "debug.photos.hide_ask_photos_tab_takeover",
    "debug.photos.disable_video_prompt_suggestions",
)

private val STORAGE_PROMO_DISABLE_FLAGS = listOf(
    "debug.photos.disable_server_promo_fetch",
    "debug.photos.disable_server_promo_read",
    "debug.photos.ab_promo_g1_check_disable",
    "debug.photos.hide_audio_eraser_oob_promo",
    "debug.photos.hide_kepler_ftue",
    "debug.photos.disable_eligibility_precomputation_for_promos",
)

private val MEMORY_PROMO_DISABLE_FLAGS = listOf(
    "debug.photos.disable_memory_promos",
    "debug.photos.disable_non_native_memory_promos",
)

internal fun wirePhotosOptionalBooleanSupplier(flagKey: String, supplierField: String): Boolean {
    val hit = photosMethodsUsing(setOf(flagKey))[flagKey]?.singleOrNull() ?: return false
    val mut = photosMutable(hit)
    val insns = mut.implementation?.instructions?.toList() ?: return false
    val keyIdx = insns.indexOfFirst { it.photosStringRef() == flagKey }
    if (keyIdx < 0) return false
    val bindIdx = (keyIdx + 1 until insns.size).firstOrNull { idx ->
        val ref = insns[idx].photosMethodRef()
        insns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
            ref?.parameterTypes?.map(CharSequence::toString) == listOf(DESC_BOOL_SUPPLIER)
    }?.takeIf { it - keyIdx < 12 } ?: return false
    val supplierReg = (insns[bindIdx] as? FiveRegisterInstruction)?.registerD ?: return false
    mut.addInstruction(
        bindIdx,
        "sget-object v$supplierReg, $HOOKS_CLASS->$supplierField:$DESC_BOOL_SUPPLIER",
    )
    return true
}

private val CREATE_SHORTCUT_KEYS = setOf("outfit_try_on", "image_to_video", "poptart")
private val CREATE_AI_TITLE_RESOURCES = listOf(
    "photos_editor_bluejay_phototovideo_soba_create_title",
    "photos_editor_bluejay_looks_section_title",
    "photos_auratab_impl_shortcuts_outfit_try_on_title",
    "photos_auratab_impl_shortcuts_poptart_title",
    "photos_auratab_impl_shortcuts_remix_title",
    "photos_auratab_impl_shortcuts_remix_title_with_soba",
    "photos_auratab_impl_shortcuts_photo_to_video_title",
)

private val KNOWN_BOTTOM_NAV_TAB_RESOURCES = listOf(
    "ask" to "tab_ask",
    "ask" to "photos_home_tab_ask",
    "create" to "tab_aura",
    "create" to "tab_creations",
    "create" to "tab_create",
    "create" to "photos_home_tab_create",
    "updates" to "tab_updates_hub",
    "updates" to "tab_updates",
    "updates" to "tab_sharing",
    "collections" to "tab_collections",
    "collections" to "tab_library",
    "search" to "search_destination",
    "search" to "search_fab",
    "search" to "tab_search",
)

private val TELEMETRY_PRIVACY_RULE = PhotosPatchKernel.ManifestPrivacyRule(
    stripPermissions = setOf("com.google.android.gms.permission.AD_ID"),
    stripReceivers = setOf(
        "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
        "com.google.android.apps.photos.analytics.install.InstallReceiver",
    ),
    stripPhenotypePackages = setOf(
        "com.google.android.gms.clearcut_client",
        "com.google.android.libraries.performance.primes",
        "com.google.android.libraries.surveys",
    ),
    setMetaDataValues = mapOf("android.net.http.EnableTelemetry" to "false"),
    upsertAppMetaData = mapOf(
        "firebase_analytics_collection_deactivated" to "true",
        "google_analytics_adid_collection_enabled" to "false",
    ),
)

private const val ANCHOR_FA_CORE_ENGAGEMENT = "core_engagement"
private const val HOST_HATS_SCONE = "scone-pa.googleapis.com"
private const val HOST_HATS_FEEDBACK = "feedback-pa.googleapis.com"
private const val ANCHOR_GROWTHKIT_ERR = "GrowthKit failed to start."
private const val ANCHOR_IMMEDIATE_FUTURE = "com.google.common.util.concurrent.ImmediateFuture"

// ---------------------------------------------------------------------------
// 1. Hide AI & Gemini tools (Ask Photos, Create Remix, Magic Editor, AI promos)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHideAiToolsPatch = patch(
    name = "Hide AI & Gemini tools",
    description = "[6 Features] • Live Toggleable Hiding of Ask Photos • Gemini Integration • Help Me Edit • Magic Editor • Remix & Photo-to-Video • Generative Create Tools",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_AI_TOOLS)
        ensurePhotosPromoRenderHooked()

        val index = photosMethodsUsing(
            setOf(ANCHOR_ASK_AVAILABILITY, ANCHOR_ASK_SETTINGS, ANCHOR_UDON_FLAG, ANCHOR_FALLBACK_SECTION_TOOLS) +
                CREATE_SHORTCUT_KEYS,
        )

        // 1a. Gate Ask Photos eligibility store getters
        val availabilityGetters = index[ANCHOR_ASK_AVAILABILITY].orEmpty()
        if (availabilityGetters.size < 4 ||
            availabilityGetters.map { it.type }.toSet().size != 1 ||
            availabilityGetters.any { it.method.returnType != "Z" }
        ) {
            throw PatchException("Photos: Ask Photos availability store signature drifted (${availabilityGetters.size}).")
        }
        for (hit in availabilityGetters) {
            PhotosPatchKernel.prependFeatureGuard(
                photosMutable(hit),
                "shouldHideAiTools",
                GuardOutcome.RETURN_FALSE,
                "kazexor_photos_allow_ask",
            )
        }

        // 1b. Rewrite AskPhotosFeatureSettings constructor args dynamically
        val settingsHit = index[ANCHOR_ASK_SETTINGS]?.singleOrNull()
            ?: throw PatchException("Photos: AskPhotosFeatureSettings anchor missing.")
        if (settingsHit.classDef.methods.none { it.photosContainsString("INELIGIBLE") }) {
            throw PatchException("Photos: AskPhotosFeatureSettings missing INELIGIBLE sentinel.")
        }
        val settingsCtor = mutableClassDefBy(settingsHit.type).methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "I", "Ljava/util/List;")
        } ?: throw PatchException("Photos: AskPhotosFeatureSettings constructor changed.")
        settingsCtor.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->filterAskPhotosReady(Z)Z
                move-result p1
                invoke-static/range { p2 .. p2 }, $HOOKS_CLASS->filterAskPhotosState(I)I
                move-result p2
            """.trimIndent(),
        )

        // 1c. Filter generative Create-tab launch actions at runtime
        val actionEnumTypes = mutableSetOf<String>()
        classDefForEach { cls ->
            if (!cls.type.startsWith(EXTENSION_PREFIX) && cls.methods.any { it.photosContainsString(ANCHOR_REMIX_ENUM) }) {
                actionEnumTypes += cls.type
            }
        }
        val launchEnumType = actionEnumTypes.singleOrNull()
            ?: throw PatchException("Photos: Create launch-action enum ambiguous (${actionEnumTypes.size}).")

        val actionAdders = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" || m.parameterTypes.size != 2) continue
                if (m.parameterTypes[0].toString() != launchEnumType) continue
                val invokesEnumInt = m.implementation?.instructions?.any { insn ->
                    val r = insn.photosMethodRef()
                    r != null && r.definingClass == launchEnumType && r.returnType == "I"
                } == true
                if (invokesEnumInt) actionAdders += cls.type to m.name
            }
        }
        val (adderOwner, adderMethodName) = actionAdders.singleOrNull()
            ?: throw PatchException("Photos: Create launch-action registrar ambiguous (${actionAdders.size}).")
        val mutAdder = mutableClassDefBy(adderOwner).methods.single {
            it.name == adderMethodName && it.parameterTypes.firstOrNull()?.toString() == launchEnumType
        }
        if (mutAdder.photosLocalRegisterCount() < 1) {
            throw PatchException("Photos: Create launch-action registrar lacks local register.")
        }
        mutAdder.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->shouldBlockCreateAiAction(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :kazexor_photos_allow_create_action
                return-void
            """.trimIndent(),
            ExternalLabel("kazexor_photos_allow_create_action", mutAdder.getInstruction(0)),
        )

        // 1d. Filter built-in Create / AuraTab AI tool rows by dynamically resolved public.xml string IDs
        val resolvedTitleIds = CREATE_AI_TITLE_RESOURCES.mapNotNull { resolvePhotosPublicResourceId("string", it) }
        if (resolvedTitleIds.isEmpty()) {
            throw PatchException("Photos: Zero Create/AuraTab AI title string resources resolved from public.xml.")
        }
        applyPhotosDefault("photos_create_ai_title_ids", resolvedTitleIds.joinToString(","))

        var createToolsHooked = false
        val rowMethodSet = CREATE_SHORTCUT_KEYS.map { key ->
            index[key].orEmpty()
                .filter { it.method.returnType == "Ljava/util/List;" && it.method.parameterTypes.isEmpty() }
                .map { it.type to it.method.name }.toSet()
        }.reduce { acc, next -> acc intersect next }
        if (rowMethodSet.size == 1) {
            val (rowOwner, rowMethodName) = rowMethodSet.single()
            val mutRows = mutableClassDefBy(rowOwner).methods.single {
                it.name == rowMethodName && it.returnType == "Ljava/util/List;" && it.parameterTypes.isEmpty()
            }
            val code = mutRows.implementation!!.instructions.toList()
            for (idx in code.indices.reversed()) {
                if (code[idx].opcode != Opcode.RETURN_OBJECT) continue
                val reg = (code[idx] as OneRegisterInstruction).registerA
                mutRows.addInstructions(idx + 1, "move-result-object v$reg\nreturn-object v$reg")
                mutRows.replaceInstruction(
                    idx,
                    "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->filterCreateToolsDefault(Ljava/util/List;)Ljava/util/List;",
                )
            }
            createToolsHooked = true
        }

        // Photos 8.4+: AuraTab shortcut list is assembled inside a suspend builder emitting "fallback_section_tools"
        val fallbackHit = index[ANCHOR_FALLBACK_SECTION_TOOLS]?.singleOrNull()
        if (fallbackHit != null) {
            val mutFallback = photosMutable(fallbackHit)
            val code = mutFallback.implementation!!.instructions.toList()
            val labelIdx = code.indexOfFirst { it.photosStringRef() == ANCHOR_FALLBACK_SECTION_TOOLS }
            if (labelIdx >= 0) {
                for (j in labelIdx + 1 until minOf(code.size, labelIdx + 12)) {
                    val insn = code[j]
                    if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
                    val ref = insn.photosMethodRef() ?: continue
                    if (ref.name != "<init>") continue
                    val params = ref.parameterTypes.map(CharSequence::toString)
                    val listParamIdx = params.indexOf("Ljava/util/List;")
                    if (listParamIdx < 0) continue
                    val argRegs = when (insn) {
                        is FiveRegisterInstruction -> listOf(
                            insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG,
                        ).take(insn.registerCount)
                        is RegisterRangeInstruction ->
                            (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                        else -> continue
                    }
                    val regPos = 1 + listParamIdx // slot 0 is `this`
                    if (regPos >= argRegs.size) continue
                    val listReg = argRegs[regPos]
                    if (listReg > 255) continue
                    if (argRegs.withIndex().any { (pos, r) -> pos != regPos && r == listReg }) continue
                    mutFallback.addInstructions(
                        j,
                        """
                            invoke-static/range { v$listReg .. v$listReg }, $HOOKS_CLASS->filterCreateToolsDefault(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$listReg
                        """.trimIndent(),
                    )
                    createToolsHooked = true
                    break
                }
            }
        }
        if (!createToolsHooked) {
            throw PatchException("Photos: Create/AuraTab AI shortcut list builder not found.")
        }

        // 1e. Wire live BooleanSupplier for Magic Editor ("debug.photos.disable_udon")
        val udonHit = index[ANCHOR_UDON_FLAG]?.singleOrNull()
            ?: throw PatchException("Photos: Magic Editor flag anchor missing.")
        val mutUdon = photosMutable(udonHit)
        val udonInsns = mutUdon.implementation!!.instructions.toList()
        val keyIdx = udonInsns.indexOfFirst { it.photosStringRef() == ANCHOR_UDON_FLAG }
        val bindIdx = (keyIdx + 1 until udonInsns.size).firstOrNull { idx ->
            val ref = udonInsns[idx].photosMethodRef()
            udonInsns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.parameterTypes?.map(CharSequence::toString) == listOf(DESC_BOOL_SUPPLIER)
        }?.takeIf { it - keyIdx < 12 }
            ?: throw PatchException("Photos: Magic Editor BooleanSupplier call site drifted.")
        val supplierReg = (udonInsns[bindIdx] as FiveRegisterInstruction).registerD
        mutUdon.addInstruction(
            bindIdx,
            "sget-object v$supplierReg, $HOOKS_CLASS->MAGIC_EDITOR_OFF_SUPPLIER:$DESC_BOOL_SUPPLIER",
        )

        // 1f. Wire hidden Magic Editor (Udon) experimental & expansion flags when AI tools are enabled
        UDON_HIDDEN_ENABLE_FLAGS.forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "MAGIC_EDITOR_ON_SUPPLIER")
        }
        ASK_EXT_ENABLE_FLAGS.forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "LAB_ASK_EXT_SUPPLIER")
        }
        ASK_PROMO_HIDE_FLAGS.forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "MAGIC_EDITOR_OFF_SUPPLIER")
        }
    }
}

// ---------------------------------------------------------------------------
// 2a. Hide Google One & storage upsell banners
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHideStoragePromosPatch = patch(
    name = "Hide Google One & storage upsell banners",
    description = "Hides Google One upgrade banners, backup nags, winback offers, and the account storage upsell card while preserving real storage-full and legal notices.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_STORAGE_PROMOS)
        ensurePhotosPromoRenderHooked()

        val cardTitleResId = resolvePhotosPublicResourceId("string", "og_bento_storage_card_title")
            ?: throw PatchException("Photos: Missing R.string.og_bento_storage_card_title in public.xml.")
        val cardBuilders = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.isEmpty() && m.returnType.startsWith("L") && m.photosContainsIntLiteral(cardTitleResId)) {
                    cardBuilders += cls.type to m.name
                }
            }
        }
        val (cardOwner, cardMethod) = cardBuilders.singleOrNull()
            ?: throw PatchException("Photos: Account storage card builder ambiguous (${cardBuilders.size}).")
        val mutCard = mutableClassDefBy(cardOwner).methods.single {
            it.name == cardMethod && it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
        }
        if (!PhotosPatchKernel.prependFeatureGuard(
                mutCard,
                "shouldHideStorageCard",
                GuardOutcome.RETURN_NULL,
                "kazexor_photos_allow_storage_card",
            )
        ) {
            throw PatchException("Photos: Account storage card builder lacks local register.")
        }
        STORAGE_PROMO_DISABLE_FLAGS.forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "HIDE_PROMOS_SUPPLIER")
        }
    }
}

// ---------------------------------------------------------------------------
// 2b. Hide Memories nags & top stories carousel
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHideMemoriesCarouselPatch = patch(
    name = "Hide Memories nags & top stories carousel",
    description = "Suppresses 'Try this' launch cards, Creations promo tips, and optionally hides the top Memories stories carousel on the main photo grid.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_MEMORIES_NAGS)
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_MEMORIES_CAROUSEL)
        ensurePhotosPromoRenderHooked()
        MEMORY_PROMO_DISABLE_FLAGS.forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "HIDE_MEMORIES_NAGS_SUPPLIER")
        }
    }
}

// ---------------------------------------------------------------------------
// 2c. Hide print & photo-book store offers
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHidePrintOffersPatch = patch(
    name = "Hide print & photo-book store offers",
    description = "Blocks photo book, canvas print, mug, and retail print store promotional cards across Google Photos.",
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
// 3. Customize Bottom Navigation Tabs (Clean-Room Debounced Bar Customizer)
// ---------------------------------------------------------------------------
private val hideAskTabOption = booleanOption(
    key = "hideAskTab",
    default = true,
    title = "Hide 'Ask' (AI) tab",
    description = "Hides the Ask Photos AI tab from the bottom navigation bar.",
    required = true,
)
private val hideCreateTabOption = booleanOption(
    key = "hideCreateTab",
    default = false,
    title = "Hide 'Create' tab",
    description = "Hides the Create tab from the bottom navigation bar.",
    required = true,
)
private val hideUpdatesTabOption = booleanOption(
    key = "hideUpdatesTab",
    default = false,
    title = "Hide 'Updates / Sharing' tab",
    description = "Hides the Updates/Sharing tab from the bottom navigation bar.",
    required = true,
)

@Suppress("unused")
val photosCustomizeBottomNavPatch = patch(
    name = "Customize bottom navigation tabs",
    description = "[5 Tabs] • Selectively Hide Ask, Create, Updates, Collections, or Search Tabs on HomeActivity with live toggling while keeping primary Photos tab intact",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    hideAskTabOption()
    hideCreateTabOption()
    hideUpdatesTabOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CUSTOMIZE_BOTTOM_NAV)

        val defaultHidden = buildList {
            if (hideAskTabOption.value != false) add("ask")
            if (hideCreateTabOption.value == true) add("create")
            if (hideUpdatesTabOption.value == true) add("updates")
        }
        applyPhotosDefault("photos_hidden_nav_tabs", defaultHidden.joinToString(","))

        val resolvedIds = KNOWN_BOTTOM_NAV_TAB_RESOURCES.mapNotNull { (key, resName) ->
            resolvePhotosPublicResourceId("id", resName)?.let { id -> "$key=$id" }
        }
        if (resolvedIds.isEmpty()) {
            throw PatchException("Photos: Could not resolve any bottom navigation tab resource IDs from public.xml.")
        }
        applyPhotosDefault("photos_bottom_nav_tab_ids", resolvedIds.joinToString(","))
    }
}

// ---------------------------------------------------------------------------
// 4. Remove telemetry & analytics (Clearcut, Primes, Surveys, Firebase, Cronet, GrowthKit)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosRemoveTelemetryPatch = patch(
    name = "Photos zero-telemetry privacy shield",
    description = "[5 Features] • Deregister Clearcut/Primes/Surveys Phenotype • Disable Cronet & Firebase Analytics • Remove AD_ID Permission • Null-Route HaTS Survey Hosts • Neutralize GrowthKit Startup",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.REMOVE_TELEMETRY)

        for (pkg in TELEMETRY_PRIVACY_RULE.stripPhenotypePackages) {
            val assetRel = "assets/phenotype/${pkg.replace('.', '_')}_package_metadata.binarypb"
            if (resourceFile(assetRel).exists()) {
                deleteResource(assetRel)
            }
        }

        val manifestReport = document("AndroidManifest.xml").use { manifest ->
            PhotosPatchKernel.applyManifestPrivacy(manifest, TELEMETRY_PRIVACY_RULE)
        }
        if (manifestReport.removedMeta == 0 && manifestReport.removedReceivers == 0) {
            throw PatchException("Photos: Telemetry manifest engine matched zero telemetry declarations.")
        }

        val index = photosMethodsUsing(
            setOf(ANCHOR_FA_CORE_ENGAGEMENT, HOST_HATS_SCONE, ANCHOR_GROWTHKIT_ERR, ANCHOR_IMMEDIATE_FUTURE),
        )

        // 4a. Guard Firebase Analytics event/consent sinks
        val faClass = index[ANCHOR_FA_CORE_ENGAGEMENT].orEmpty()
            .filter { hit ->
                hit.method.returnType == "V" &&
                    AccessFlags.PRIVATE.isSet(hit.method.accessFlags) &&
                    hit.method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
            }
            .map { it.classDef }
            .distinctBy { it.type }
            .singleOrNull()
        if (faClass != null) {
            val mutFa = mutableClassDefBy(faClass.type)
            for (m in mutFa.methods) {
                if (m.returnType != "V" || AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                val sig = m.parameterTypes.map(CharSequence::toString)
                val isEventSink = AccessFlags.PRIVATE.isSet(m.accessFlags) &&
                    (sig == listOf("Ljava/lang/String;", "Landroid/os/Bundle;") || sig == listOf("I"))
                val isConsentSetter = !AccessFlags.PRIVATE.isSet(m.accessFlags) && sig == listOf("Z")
                if (isEventSink || isConsentSetter) {
                    PhotosPatchKernel.prependFeatureGuard(
                        m,
                        "shouldBlockTelemetry",
                        GuardOutcome.RETURN_VOID,
                        "kazexor_photos_allow_fa",
                    )
                }
            }
        }

        // 4b. Null-route HaTS survey endpoints to RFC 2606 .invalid
        val surveyEndpointHit = index[HOST_HATS_SCONE]?.singleOrNull()
        if (surveyEndpointHit != null &&
            surveyEndpointHit.method.returnType == "Ljava/lang/String;" &&
            surveyEndpointHit.method.parameterTypes.isEmpty()
        ) {
            val mutSurvey = photosMutable(surveyEndpointHit)
            val code = mutSurvey.implementation!!.instructions.toList()
            for (idx in code.indices) {
                val lit = code[idx].photosStringRef() ?: continue
                if (lit == HOST_HATS_SCONE || lit == HOST_HATS_FEEDBACK) {
                    val reg = (code[idx] as OneRegisterInstruction).registerA
                    val op = if (code[idx].opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                    mutSurvey.replaceInstruction(idx, "$op v$reg, \"scone-pa.invalid\"")
                }
            }
        }

        // 4c. Short-circuit GrowthKit startup futures when telemetry blocking is active
        val gkErrHit = index[ANCHOR_GROWTHKIT_ERR]?.singleOrNull()
        val immediateCls = index[ANCHOR_IMMEDIATE_FUTURE].orEmpty().map { it.classDef }.distinctBy { it.type }.singleOrNull()
        if (gkErrHit != null && immediateCls != null) {
            val code = gkErrHit.method.implementation!!.instructions.toList()
            val errIdx = code.indexOfFirst { it.photosStringRef() == ANCHOR_GROWTHKIT_ERR }
            val starterOwner = if (errIdx > 0) {
                code.subList(0, errIdx).lastOrNull { it.opcode == Opcode.SGET_OBJECT }?.photosFieldRef()?.definingClass
            } else {
                null
            }
            if (starterOwner != null) {
                val mutStarter = mutableClassDefBy(starterOwner)
                val startMethods = mutStarter.methods.filter {
                    it.parameterTypes.isEmpty() &&
                        it.returnType.startsWith("L") &&
                        !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.returnType in immediateCls.interfaces
                }
                if (startMethods.size in 1..2) {
                    val futureType = startMethods.first().returnType
                    val voidFutureField = immediateCls.fields.singleOrNull {
                        AccessFlags.STATIC.isSet(it.accessFlags) &&
                            AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                            it.type == futureType
                    }
                    if (voidFutureField != null) {
                        for (m in startMethods) {
                            PhotosPatchKernel.prependStaticFieldGuard(
                                m,
                                "shouldBlockTelemetry",
                                immediateCls.type,
                                voidFutureField.name,
                                futureType,
                                "kazexor_photos_allow_growthkit",
                            )
                        }
                    }
                }
            }
        }
    }
}
