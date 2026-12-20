package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.Patch
import com.google.gson.JsonObject
import dev.jason.gboardpatches.patches.gboard.features.accessibilitylayout.gboardAccessibilityLayoutFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointcount.gboardAccessPointCountFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.gboardAccessPointsMenuFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardZhuyinCustomSymbolsEntryPatch
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoiceFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.gboardBluetoothMicrophoneFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.emojisize.gboardEmojiSizeFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.gboardEnglishQwertySoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardDeviceIntelligenceFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardGrammarCheckerFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardInlineSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardKeyShapeSelectionFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.gboardHideLongPressAccentsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.keypresshaptics.gboardKeypressHapticsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.ocr.gboardOcrFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.quickinsert.gboardQuickInsertFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebarlogo.gboardSpacebarLogoSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowSwipeSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyinbottomrow.gboardZhuyinBottomRowWeightSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyinslide.gboardZhuyinSlideSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyintraditionalsimplifiedtoggle.gboardZhuyinTraditionalSimplifiedToggleSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardPortProductCatalogContractTest {
    private val catalog: JsonObject = repoJson(CATALOG_PATH)

    @Test
    fun catalogIsDeterministicAndDeclaresSelectedOnlyZeroSelectionComposition() {
        assertEquals("gboard-port-product-catalog.v1", catalog["format"].asString)
        assertEquals("1.27.0", catalog["catalog_version"].asString)
        val composition = catalog.getAsJsonObject("composition")
        assertEquals(setOf("selected_only_call_chain", "runtime_feature_mask"), composition.keySet())
        assertTrue(composition["selected_only_call_chain"].asBoolean)
        assertFalse(composition["runtime_feature_mask"].asBoolean)
        val features = features()
        assertEquals(features.map { it["feature_id"].asString }.sorted(), features.map { it["feature_id"].asString })
        assertMatchesPublishedRegistrationCount(features.size)
        assertEquals(features.size, features.map { it["feature_id"].asString }.distinct().size)
        assertEquals(features.size, features.map { it["public_patch_name"].asString }.distinct().size)
        val bytes = Files.readString(repoPath(CATALOG_PATH), StandardCharsets.UTF_8).removePrefix("\uFEFF").replace("\r\n", "\n").toByteArray(StandardCharsets.UTF_8)
        assertEquals(repoText(DIGEST_PATH, normalizeCrlf = false).trim(), sha256Hex(bytes))
    }

    @Test
    fun frostedNavigationDeclaresItsModelAndBothRuntimeDelegates() {
        val c = features().single { it["feature_id"].asString == "frosted_glass" }.getAsJsonArray("contributions").single().asJsonObject
        assertTrue(c.getAsJsonArray("required_bindings").map { it.asString }.containsAll(
            listOf("frosted_nav_apply", "frosted_nav_params_constructor", "frosted_nav_color", "frosted_nav_divider", "frosted_nav_body", "frosted_nav_header", "frosted_nav_light"),
        ))
        assertTrue(c.getAsJsonArray("runtime_calls").map { it.asString }.containsAll(
            listOf("FROSTED_GLASS_RUNTIME_ON_APPLY_NAV_BAR_ENTRY", "FROSTED_GLASS_RUNTIME_ON_APPLY_NAV_BAR_EXIT"),
        ))
    }

    @Test
    fun migrationScopeAndConsumerFilesFormAClosedDeterministicControlPlane() {
        assertEquals(EXPECTED_MIGRATION_SCOPES, features().associate { it["feature_id"].asString to it["migration_scope"].asString })
        features().forEach { f ->
            val id = f["feature_id"].asString
            val consumers = f.getAsJsonArray("consumer_files").map { it.asString }
            assertTrue("$id must declare a consumer file", consumers.isNotEmpty())
            assertTrue("$id must include the public patch registry", REGISTRY_PATH in consumers)
            assertEquals("$id consumer order drift", consumers.sorted(), consumers)
            assertEquals("$id duplicate consumer file", consumers.size, consumers.distinct().size)
            consumers.forEach { c ->
                assertFalse("$id consumer must be relative: $c", Path.of(c).isAbsolute)
                assertFalse("$id consumer must use forward slashes: $c", '\\' in c)
                assertFalse("$id consumer must not contain a glob: $c", c.any { it in "*?[]{}" })
                assertFalse("$id consumer must not contain traversal: $c", c.split('/').any { it in setOf("", ".", "..") })
                assertTrue("$id consumer must be production-only: $c", c.startsWith("patches/src/main/kotlin/") || c.startsWith("patches/src/main/resources/"))
                assertTrue("$id consumer does not exist: $c", Files.isRegularFile(repoPath(c)))
            }
        }
    }

    @Test
    fun webClipboardConsumerInventoryExactlyCoversItsPackagedResources() {
        val declared = features().single { it["feature_id"].asString == "web_clipboard" }.getAsJsonArray("consumer_files").map { it.asString }.filter { it.startsWith("patches/src/main/resources/") }
        val packaged = listOf("patches/src/main/resources/web-clipboard-assets", "patches/src/main/resources/web-clipboard-res").flatMap { root ->
            Files.walk(repoPath(root)).use { p -> p.filter(Files::isRegularFile).map { testRepoRoot.relativize(it).toString().replace('\\', '/') }.toList() }
        }.sorted()
        assertEquals(packaged, declared)
    }

    @Test
    fun admittedBindingUnionExactlyMatchesTheAuthoritative1854Profile() {
        val profile = repoJson(BINDINGS_PATH)
        assertEquals("18.5.4", profile["target_version"].asString)
        val keys = profile.getAsJsonObject("bindings").keySet()
        val kinds = profile.getAsJsonObject("bindings").entrySet().associate { (k, v) -> k to v.asJsonObject["kind"].asString }
        val contracts = catalog.getAsJsonObject("binding_contracts").entrySet().associate { (k, v) -> k to v.asString }
        val required = features().flatMap { f ->
            val admitted = GboardTargetAdmission.admittedContributionIdsByFeature.getValue(f["feature_id"].asString)
            f.getAsJsonArray("contributions").map { it.asJsonObject }.filter { it["contribution_id"].asString in admitted }.flatMap { it.getAsJsonArray("required_bindings").map { b -> b.asString } }
        }.toSet()
        assertEquals(243, keys.size)
        assertEquals(keys, required)
        assertEquals(kinds, contracts.filterKeys { it in keys })
    }

    @Test
    fun zhuyinBottomRowDeclaresOnlyAfterBindResolvedByTheComposer() {
        val rows = features().single { it["feature_id"].asString == "zhuyin_bottom_row_key_sizes" }.getAsJsonArray("contributions").map { it.asJsonObject }
        assertEquals(1, rows.size)
        val after = rows.single { it["phase"].asString == "after_stock" }
        assertEquals(300, after["order"].asInt)
        assertEquals(listOf("ZHUYIN_BOTTOM_ROW_WEIGHT_RUNTIME_AFTER_SOFT_KEY_BOUND"), after.getAsJsonArray("runtime_calls").map { it.asString })
        assertEquals(listOf("soft_key_bind", "soft_key_metadata_type"), after.getAsJsonArray("required_bindings").map { it.asString })
    }

    @Test
    fun flagFamilyDeclaresNineteenSelectedOnlyComposerCallsInCanonicalOrder() {
        val flagContributions = features().flatMap { f ->
            f.getAsJsonArray("contributions").map { it.asJsonObject }.filter { it["anchor_family_id"].asString == "flag_bool_getter" }.map { f["feature_id"].asString to it }
        }.sortedBy { (_, c) -> c["order"].asInt }
        assertEquals(19, flagContributions.size)
        assertEquals(listOf(5, 10, 20, 30, 40, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000, 1200, 1300, 1400, 1500), flagContributions.map { (_, c) -> c["order"].asInt })
        val runtimeCalls = flagContributions.map { (_, c) -> c.getAsJsonArray("runtime_calls").first().asString }
        assertEquals(19, runtimeCalls.distinct().size)
        assertFalse("FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE" in runtimeCalls)
        flagContributions.forEach { (id, c) ->
            assertEquals(setOf("flag_bool_getter", "flag_name_field") + if (id == "language_model_versions") setOf("language_models_baked_getter") else emptySet(), c.getAsJsonArray("required_bindings").map { it.asString }.toSet())
        }
        val known = enumValues<RuntimeCallId>().map { it.name }
        runtimeCalls.forEach { assertTrue(it in known) }
    }

    @Test
    fun gestureFamilyAndTogglePopupDeclareSeparateCanonicalContributions() {
        val byId = features().associateBy { it["feature_id"].asString }
        assertEquals(
            setOf("long_press_editing_shortcuts", "swipeable_custom_top_row", "zhuyin_quick_traditional_simplified_toggle"),
            features().filter { f -> f.getAsJsonArray("contributions").any { it.asJsonObject["anchor_family_id"].asString == "gesture_dispatch" } }.map { it["feature_id"].asString }.toSet(),
        )
        val toggle = byId.getValue("zhuyin_quick_traditional_simplified_toggle").getAsJsonArray("contributions").map { it.asJsonObject }
        toggle.single { it["anchor_family_id"].asString == "gesture_dispatch" }.let { g ->
            assertEquals(listOf("ZHUYIN_TRADITIONAL_SIMPLIFIED_TOGGLE_RUNTIME_MAYBE_TOGGLE"), g.getAsJsonArray("runtime_calls").map { it.asString })
            assertEquals(setOf("gesture_dispatch", "gesture_dispatcher_type", "gesture_stock_delegate_field", "gesture_stock_dispatch"), g.getAsJsonArray("required_bindings").map { it.asString }.toSet())
        }
        toggle.single { it["contribution_id"].asString == "zhuyin_quick_traditional_simplified_toggle.popup" }.let { p ->
            assertEquals("dedicated_bytecode", p["anchor_family_id"].asString)
            assertEquals(listOf("zhuyin_toggle_popup_action", "zhuyin_toggle_popup_target", "zhuyin_toggle_preference_factory", "zhuyin_toggle_preference_write", "zhuyin_toggle_reset"), p.getAsJsonArray("required_bindings").map { it.asString })
            assertEquals(listOf("ZHUYIN_TRADITIONAL_SIMPLIFIED_TOGGLE_RUNTIME_PATCH_POPUP_ACTION"), p.getAsJsonArray("runtime_calls").map { it.asString })
        }
    }

    @Test
    fun pointerContributionsDeclareTheirExact1803AnchorBindings() {
        val byId = features().flatMap { f -> f.getAsJsonArray("contributions").map { it.asJsonObject }.filter { it["anchor_family_id"].asString == "pointer_lifecycle" } }.associateBy { it["contribution_id"].asString }
        val lifecycle = setOf("pointer_owner", "pointer_cancel", "pointer_reset", "pointer_owner_type", "pointer_finish", "pointer_pre_reset", "soft_key_view_type")
        assertEquals(
            listOf("english_qwerty_up_flick_uppercase.pointer", "long_press_editing_shortcuts.pointer", "swipeable_custom_top_row.pointer", "zhuyin_slide_input.pointer").associateWith { lifecycle },
            byId.mapValues { (_, c) -> c.getAsJsonArray("required_bindings").map { it.asString }.toSet() },
        )
        assertEquals(
            mapOf(
                "english_qwerty_up_flick_uppercase.pointer" to listOf("ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_ENABLED", "ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_PATCHED_METADATA"),
                "long_press_editing_shortcuts.pointer" to listOf("LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_ENSURE_LONG_PRESS_SCHEDULED", "LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_FINISH", "LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_CANCEL"),
                "swipeable_custom_top_row.pointer" to listOf("TOP_ROW_SWIPE_RUNTIME_MAYBE_ARM_AND_RESOLVE_TOP_ROW_OWNER", "TOP_ROW_SWIPE_RUNTIME_FINISH_SWIPE_SESSION", "TOP_ROW_SWIPE_RUNTIME_CLEAR_SWIPE_SESSION"),
                "zhuyin_slide_input.pointer" to listOf("ZHUYIN_SLIDE_RUNTIME_MAYBE_CAPTURE_AND_SHOULD_SUPPRESS_RETARGET", "ZHUYIN_SLIDE_RUNTIME_CLEAR_POINTER_STATE"),
            ),
            byId.mapValues { (_, c) -> c.getAsJsonArray("runtime_calls").map { it.asString } },
        )
    }

    @Test
    fun flagCatalogIsCongruentWithItsExactContributionMarkerAndRegistryDependency() {
        val byId = features().associateBy { it["feature_id"].asString }
        val regs = GboardPublishedPatchCatalog.morpheRegistrations
        FLAG_FEATURE_CONTRACTS.forEach { c ->
            val f = byId.getValue(c.featureId)
            val contrib = f.getAsJsonArray("contributions").map { it.asJsonObject }.single { it["anchor_family_id"].asString == "flag_bool_getter" }
            assertEquals("${c.featureId} composition order drift", c.composerFeature.compositionOrder, contrib["order"].asInt)
            assertEquals("${c.featureId} runtime call drift", c.composerFeature.runtimeCall.name, contrib.getAsJsonArray("runtime_calls").first().asString)
            val src = repoText(FEATURE_ROOT + c.src, false).propertyBlock(c.prop)
            assertTrue("${c.featureId} does not own GboardFlagFamilyFeature.${c.composerFeature.name}", src.contains("GboardFlagFamilyFeature.${c.composerFeature.name}"))
            (GboardFlagFamilyFeature.entries - c.composerFeature).forEach { sib -> assertFalse("${c.featureId} contribution also owns sibling $sib", src.contains("GboardFlagFamilyFeature.${sib.name}")) }
            val marker = f["feature_marker"].asString
            assertTrue("${c.featureId} marker source does not own $marker", repoText(FEATURE_ROOT + c.markerSrc, false).contains("\"$marker\""))
            assertTrue("${c.featureId} public patch does not depend on its selected contribution", regs.single { it.name == f["public_patch_name"].asString }.dependencies.any { it === c.patch })
        }
    }

    @Test
    fun softKeyCatalogMatchesTheCharacterizedPhaseOrderAndExactFeatureOwnership() {
        val byId = features().associateBy { it["feature_id"].asString }
        val regs = GboardPublishedPatchCatalog.morpheRegistrations
        assertEquals(9, SOFT_KEY_FEATURE_CONTRACTS.size)
        assertEquals(12, features().sumOf { f -> f.getAsJsonArray("contributions").count { it.asJsonObject["anchor_family_id"].asString == "soft_key_bind" } })
        SOFT_KEY_FEATURE_CONTRACTS.forEach { c ->
            val f = byId.getValue(c.featureId)
            val contribs = f.getAsJsonArray("contributions").map { it.asJsonObject }.filter { it["anchor_family_id"].asString == "soft_key_bind" }.associateBy { it["phase"].asString }
            val expected = buildMap {
                c.composerFeature.beforeOrder?.let { put("before_stock", it to c.composerFeature.beforeRuntimeCalls.map { r -> r.name }) }
                c.composerFeature.afterOrder?.let { put("after_stock", it to c.composerFeature.afterRuntimeCalls.map { r -> r.name }) }
            }
            assertEquals("${c.featureId} SoftKey phase drift", expected.keys, contribs.keys)
            expected.forEach { (phase, pc) ->
                val actual = contribs.getValue(phase)
                assertEquals("${c.featureId} $phase order drift", pc.first, actual["order"].asInt)
                assertEquals("${c.featureId} $phase runtime inventory drift", pc.second, actual.getAsJsonArray("runtime_calls").map { it.asString })
            }
            val src = repoText(FEATURE_ROOT + c.src, false).propertyBlock(c.prop)
            assertTrue("${c.featureId} does not own GboardSoftKeyFamilyFeature.${c.composerFeature.name}", src.contains("GboardSoftKeyFamilyFeature.${c.composerFeature.name}"))
            (GboardSoftKeyFamilyFeature.entries - c.composerFeature).forEach { sib -> assertFalse("${c.featureId} contribution also owns sibling $sib", src.contains("GboardSoftKeyFamilyFeature.${sib.name}")) }
            assertTrue("${c.featureId} public patch does not depend on its SoftKey contribution", regs.single { it.name == f["public_patch_name"].asString }.dependencies.any { it === c.patch })
        }
    }

    @Test
    fun catalogCoversThePublishedRegistryAndItsPublicDependencies() {
        val features = features()
        val byName = features.associateBy { it["public_patch_name"].asString }
        val byId = features.associateBy { it["feature_id"].asString }
        val regs = GboardPublishedPatchCatalog.morpheRegistrations
        val publishedNames = regs.mapNotNull { it.name }.toSet()
        assertEquals(publishedNames, byName.keys)
        regs.forEach { patch ->
            val expected = byName.getValue(patch.name!!).getAsJsonArray("depends_on_feature_ids")?.map { byId.getValue(it.asString)["public_patch_name"].asString }.orEmpty().sorted()
            assertEquals("Public dependency drift for ${patch.name}", expected, patch.dependencies.mapNotNull { it.name }.filter { it in publishedNames }.sorted())
        }
    }

    @Test
    fun markersBindingsAndRuntimeCallsAreLocallyVerifiable() {
        val src = collectRepoSources("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features", extensions = setOf("kt"))
        val knownCalls = enumValues<RuntimeCallId>().map { it.name }.toSet()
        val knownFamilies = catalog.getAsJsonArray("anchor_families").map { it.asString }.toSet()
        features().forEach { f ->
            val contribs = f.getAsJsonArray("contributions").map { it.asJsonObject }
            val marker = f["feature_marker"]
            if (!marker.isJsonNull && contribs.none { it["anchor_family_id"].asString == "flag_bool_getter" }) {
                assertTrue("Marker is not owned by feature source: ${marker.asString}", src.contains("\"${marker.asString}\""))
            }
            assertTrue(contribs.isNotEmpty())
            assertEquals(contribs.size, contribs.map { it["contribution_id"].asString }.distinct().size)
            contribs.forEach { c ->
                assertTrue(c["anchor_family_id"].asString in knownFamilies)
                c.getAsJsonArray("runtime_calls").forEach { assertTrue("Unknown RuntimeCallId ${it.asString}", it.asString in knownCalls) }
                c.getAsJsonArray("required_bindings").forEach { assertTrue(it.asString.matches(Regex("[a-z][a-z0-9_]*"))) }
            }
        }
    }

    @Test
    fun schemaIsCheckedInBesideTheCatalog() {
        val schemaName = catalog["\$schema"].asString
        assertEquals("gboard-port-product-catalog.schema.json", schemaName)
        val defs = repoJson(CATALOG_PATH.substringBeforeLast('/') + "/$schemaName").also { assertNotNull(it) }.getAsJsonObject("definitions")
        assertTrue(defs.getAsJsonObject("feature").getAsJsonArray("required").map { it.asString }.toSet().containsAll(setOf("migration_scope", "consumer_files")))
        assertEquals(setOf("generic", "version-neutral-extension", "version-sensitive"), defs.getAsJsonObject("migrationScope").getAsJsonArray("enum").map { it.asString }.toSet())
        val pattern = defs.getAsJsonObject("consumerFile")["pattern"].asString.toRegex()
        features().flatMap { it.getAsJsonArray("consumer_files").map { c -> c.asString } }.forEach { assertTrue("Schema rejected checked-in consumer $it", pattern.matches(it)) }
        INVALID_CONSUMER_PATHS.forEach { assertFalse("Schema accepted invalid consumer $it", pattern.matches(it)) }
    }

    private fun features(): List<JsonObject> = catalog.getAsJsonArray("features").map { it.asJsonObject }

    private fun String.propertyBlock(prop: String): String {
        val startToken = "internal val $prop"
        val start = indexOf(startToken).also { check(it >= 0) { "Missing contribution property $prop" } }
        return substring(start, indexOf("\ninternal val ", start + startToken.length).let { if (it >= 0) it else length })
    }

    private data class FlagFeatureContract(val featureId: String, val composerFeature: GboardFlagFamilyFeature, val patch: Patch, val prop: String, val src: String, val markerSrc: String)
    private data class SoftKeyFeatureContract(val featureId: String, val composerFeature: GboardSoftKeyFamilyFeature, val patch: Patch, val prop: String, val src: String)

    private companion object {
        const val FEATURE_ROOT = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/"
        const val CATALOG_PATH = "patches/src/main/resources/gboard/gboard-port-product-catalog.json"
        const val DIGEST_PATH = "patches/src/main/resources/gboard/gboard-port-product-catalog.sha256"
        const val BINDINGS_PATH = "patches/src/main/resources/gboard/gboard-version-bindings.json"
        const val REGISTRY_PATH = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt"
        val INVALID_CONSUMER_PATHS = listOf(
            "../patches/src/main/kotlin/Feature.kt", "patches/src/main/kotlin/../Feature.kt", "patches/src/main/kotlin/./Feature.kt", "patches/src/main/kotlin//Feature.kt",
            "/patches/src/main/kotlin/Feature.kt", "C:/patches/src/main/kotlin/Feature.kt", "patches/src/test/kotlin/FeatureTest.kt", "patches/src/main/kotlin/**/*.kt",
        )
        val EXPECTED_MIGRATION_SCOPES = listOf(
            "language_model_versions", "access_point_count", "access_points_menu_style", "add_gboard_signature_bypass", "advanced_voice_typing", "ai_writing_tools", "backup_restore",
            "change_emoji_size", "clipboard_custom_character_limit", "clipboard_enhancements", "close_proactive_suggestions", "custom_theme", "custom_symbols", "developer_options",
            "editing_access_points", "emoji_fast_access_row_stability", "emojis_stickers_gifs_tab_order", "enable_accessibility_layout", "enable_cursor_trackpad_mode",
            "enable_inline_autofill_suggestions", "enable_ocr_scan_text", "enable_split_keyboard", "english_qwerty_up_flick_uppercase", "floating_web_search", "frosted_glass",
            "g_logo_on_spacebar", "grammar_checker", "hide_long_press_accents", "incognito_mode_toggle", "inline_suggestions", "key_shape_selection", "keypress_haptics",
            "latin_globe_key_ignore_interval", "long_press_editing_shortcuts", "quick_insert", "rounded_keyboard_panel", "settings_homepage_override", "shift_backspace_forward_delete",
            "second_toolbar_row", "simple_calculator", "swipe_down_to_dismiss_keyboard", "swipeable_custom_top_row", "use_bluetooth_microphone", "web_clipboard",
            "zhuyin_bottom_row_key_sizes", "zhuyin_quick_traditional_simplified_toggle", "zhuyin_slide_input",
        ).associateWith { "version-sensitive" } + mapOf("lan_ftp_server" to "version-neutral-extension", "package_rename" to "generic")

        val FLAG_FEATURE_CONTRACTS = listOf(
            FlagFeatureContract("keypress_haptics", GboardFlagFamilyFeature.KEYPRESS_HAPTICS, gboardKeypressHapticsFlagValuePatch, "gboardKeypressHapticsFlagValuePatch", "keypresshaptics/GboardKeypressHapticsFlagValuePatch.kt", "keypresshaptics/GboardKeypressHapticsFeatureMarkerPatch.kt"),
            FlagFeatureContract("language_model_versions", GboardFlagFamilyFeature.LANGUAGE_MODELS, gboardLanguageModelFlagValuePatch, "gboardLanguageModelFlagValuePatch", "languagemodels/GboardLanguageModelFlagValuePatch.kt", "languagemodels/GboardLanguageModelFeatureMarkerPatch.kt"),
            FlagFeatureContract("access_point_count", GboardFlagFamilyFeature.ACCESS_POINT_COUNT, gboardAccessPointCountFlagValuePatch, "gboardAccessPointCountFlagValuePatch", "accesspointcount/GboardAccessPointCountFlagValuePatch.kt", "accesspointcount/GboardAccessPointCountFeatureMarkerPatch.kt"),
            FlagFeatureContract("access_points_menu_style", GboardFlagFamilyFeature.ACCESS_POINTS_MENU_STYLE, gboardAccessPointsMenuFlagValuePatch, "gboardAccessPointsMenuFlagValuePatch", "accesspointsmenu/GboardAccessPointsMenuFlagValuePatch.kt", "accesspointsmenu/GboardAccessPointsMenuFeatureMarkerPatch.kt"),
            FlagFeatureContract("advanced_voice_typing", GboardFlagFamilyFeature.ADVANCED_VOICE_TYPING, gboardAdvancedVoiceFlagValuePatch, "gboardAdvancedVoiceFlagValuePatch", "advancedvoice/GboardAdvancedVoiceFlagValuePatch.kt", "advancedvoice/GboardAdvancedVoiceFeatureMarkerPatch.kt"),
            FlagFeatureContract("ai_writing_tools", GboardFlagFamilyFeature.AI_WRITING_TOOLS, gboardAiWritingToolsFlagValuePatch, "gboardAiWritingToolsFlagValuePatch", "writingtools/GboardAiWritingToolsFlagValuePatch.kt", "writingtools/GboardAiWritingToolsPatchConstants.kt"),
            FlagFeatureContract("change_emoji_size", GboardFlagFamilyFeature.CHANGE_EMOJI_SIZE, gboardEmojiSizeFlagValuePatch, "gboardEmojiSizeFlagValuePatch", "emojisize/GboardEmojiSizeFlagValuePatch.kt", "emojisize/GboardEmojiSizeFeatureMarkerPatch.kt"),
            FlagFeatureContract("clipboard_custom_character_limit", GboardFlagFamilyFeature.CLIPBOARD_CUSTOM_CHARACTER_LIMIT, gboardClipboardContentLimitFlagValuePatch, "gboardClipboardContentLimitFlagValuePatch", "clipboardcontentlimit/GboardClipboardContentLimitFlagValuePatch.kt", "clipboardcontentlimit/GboardClipboardContentLimitFeatureMarkerPatch.kt"),
            FlagFeatureContract("close_proactive_suggestions", GboardFlagFamilyFeature.CLOSE_PROACTIVE_SUGGESTIONS, gboardCloseProactiveSuggestionsFlagValuePatch, "gboardCloseProactiveSuggestionsFlagValuePatch", "closeproactivesuggestions/GboardCloseProactiveSuggestionsFlagValuePatch.kt", "closeproactivesuggestions/GboardCloseProactiveSuggestionsFeatureMarkerPatch.kt"),
            FlagFeatureContract("enable_accessibility_layout", GboardFlagFamilyFeature.ENABLE_ACCESSIBILITY_LAYOUT, gboardAccessibilityLayoutFlagValuePatch, "gboardAccessibilityLayoutFlagValuePatch", "accessibilitylayout/GboardAccessibilityLayoutFlagValuePatch.kt", "accessibilitylayout/GboardAccessibilityLayoutFeatureMarkerPatch.kt"),
            FlagFeatureContract("enable_cursor_trackpad_mode", GboardFlagFamilyFeature.ENABLE_CURSOR_TRACKPAD_MODE, gboardCursorTrackpadFlagValuePatch, "gboardCursorTrackpadFlagValuePatch", "cursortrackpad/GboardCursorTrackpadFlagValuePatch.kt", "cursortrackpad/GboardCursorTrackpadFeatureMarkerPatch.kt"),
            FlagFeatureContract("enable_inline_autofill_suggestions", GboardFlagFamilyFeature.DEVICE_INTELLIGENCE, gboardDeviceIntelligenceFlagValuePatch, "gboardDeviceIntelligenceFlagValuePatch", "featureflags/GboardFeatureFlagsBytecodePatch.kt", "featureflags/GboardDeviceIntelligenceFeatureMarkerPatch.kt"),
            FlagFeatureContract("enable_ocr_scan_text", GboardFlagFamilyFeature.ENABLE_OCR_SCAN_TEXT, gboardOcrFlagValuePatch, "gboardOcrFlagValuePatch", "ocr/GboardOcrFlagValuePatch.kt", "ocr/GboardOcrFeatureMarkerPatch.kt"),
            FlagFeatureContract("grammar_checker", GboardFlagFamilyFeature.GRAMMAR_CHECKER, gboardGrammarCheckerFlagValuePatch, "gboardGrammarCheckerFlagValuePatch", "featureflags/GboardFeatureFlagsBytecodePatch.kt", "featureflags/GboardGrammarCheckerFeatureMarkerPatch.kt"),
            FlagFeatureContract("inline_suggestions", GboardFlagFamilyFeature.INLINE_SUGGESTIONS, gboardInlineSuggestionsFlagValuePatch, "gboardInlineSuggestionsFlagValuePatch", "featureflags/GboardFeatureFlagsBytecodePatch.kt", "featureflags/GboardInlineSuggestionsFeatureMarkerPatch.kt"),
            FlagFeatureContract("key_shape_selection", GboardFlagFamilyFeature.KEY_SHAPE_SELECTION, gboardKeyShapeSelectionFlagValuePatch, "gboardKeyShapeSelectionFlagValuePatch", "featureflags/GboardFeatureFlagsBytecodePatch.kt", "featureflags/GboardKeyShapeSelectionFeatureMarkerPatch.kt"),
            FlagFeatureContract("quick_insert", GboardFlagFamilyFeature.QUICK_INSERT, gboardQuickInsertFlagValuePatch, "gboardQuickInsertFlagValuePatch", "quickinsert/GboardQuickInsertFlagValuePatch.kt", "quickinsert/GboardQuickInsertFeatureMarkerPatch.kt"),
            FlagFeatureContract("use_bluetooth_microphone", GboardFlagFamilyFeature.USE_BLUETOOTH_MICROPHONE, gboardBluetoothMicrophoneFlagValuePatch, "gboardBluetoothMicrophoneFlagValuePatch", "bluetoothmicrophone/GboardBluetoothMicrophoneFlagValuePatch.kt", "bluetoothmicrophone/GboardBluetoothMicrophoneFeatureMarkerPatch.kt"),
        )
        val SOFT_KEY_FEATURE_CONTRACTS = listOf(
            SoftKeyFeatureContract("custom_symbols", GboardSoftKeyFamilyFeature.CUSTOM_SYMBOLS, gboardZhuyinCustomSymbolsEntryPatch, "gboardZhuyinCustomSymbolsEntryPatch", "addsymbols/GboardZhuyinCustomSymbolsEntryPatch.kt"),
            SoftKeyFeatureContract("english_qwerty_up_flick_uppercase", GboardSoftKeyFamilyFeature.ENGLISH_QWERTY, gboardEnglishQwertySoftKeyPatch, "gboardEnglishQwertySoftKeyPatch", "englishqwerty/GboardEnglishQwertySoftKeyPatch.kt"),
            SoftKeyFeatureContract("g_logo_on_spacebar", GboardSoftKeyFamilyFeature.SPACEBAR_LOGO, gboardSpacebarLogoSoftKeyPatch, "gboardSpacebarLogoSoftKeyPatch", "spacebarlogo/GboardSpacebarLogoSoftKeyPatch.kt"),
            SoftKeyFeatureContract("hide_long_press_accents", GboardSoftKeyFamilyFeature.HIDE_LONG_PRESS_ACCENTS, gboardHideLongPressAccentsSoftKeyPatch, "gboardHideLongPressAccentsSoftKeyPatch", "hidelongpressaccents/GboardHideLongPressAccentsSoftKeyPatch.kt"),
            SoftKeyFeatureContract("long_press_editing_shortcuts", GboardSoftKeyFamilyFeature.LONG_PRESS_QUICK_ACTIONS, gboardLongPressQuickActionsSoftKeyPatch, "gboardLongPressQuickActionsSoftKeyPatch", "longpressquickactions/GboardLongPressQuickActionsSoftKeyPatch.kt"),
            SoftKeyFeatureContract("swipeable_custom_top_row", GboardSoftKeyFamilyFeature.TOP_ROW_SWIPE, gboardTopRowSwipeSoftKeyPatch, "gboardTopRowSwipeSoftKeyPatch", "toprowswipe/GboardTopRowSwipeSoftKeyPatch.kt"),
            SoftKeyFeatureContract("zhuyin_bottom_row_key_sizes", GboardSoftKeyFamilyFeature.ZHUYIN_BOTTOM_ROW, gboardZhuyinBottomRowWeightSoftKeyPatch, "gboardZhuyinBottomRowWeightSoftKeyPatch", "zhuyinbottomrow/GboardZhuyinBottomRowWeightSoftKeyPatch.kt"),
            SoftKeyFeatureContract("zhuyin_quick_traditional_simplified_toggle", GboardSoftKeyFamilyFeature.ZHUYIN_TOGGLE, gboardZhuyinTraditionalSimplifiedToggleSoftKeyPatch, "gboardZhuyinTraditionalSimplifiedToggleSoftKeyPatch", "zhuyintraditionalsimplifiedtoggle/GboardZhuyinTraditionalSimplifiedToggleSoftKeyPatch.kt"),
            SoftKeyFeatureContract("zhuyin_slide_input", GboardSoftKeyFamilyFeature.ZHUYIN_SLIDE, gboardZhuyinSlideSoftKeyPatch, "gboardZhuyinSlideSoftKeyPatch", "zhuyinslide/GboardZhuyinSlideSoftKeyPatch.kt"),
        )
    }
}
