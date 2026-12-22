package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.Patch
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.jason.gboardpatches.patches.gboard.features.accesspointcount.gboardAccessPointCountFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardZhuyinCustomSymbolsEntryPatch
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoiceFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.gboardBluetoothMicrophoneFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.disablegifsstickers.gboardDisableGifsStickersFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardDeviceIntelligenceFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardGrammarCheckerFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardInlineSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardKeyShapeSelectionFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.ocr.gboardOcrFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.spacebarlogo.gboardSpacebarLogoSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.liquidglass.gboardLiquidGlassSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.gboardHideLongPressAccentsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.toprownumberhints.gboardTopRowNumberHintsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips.gboardToolbarRoundChipsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardPortProductCatalogContractTest {
    private val catalogPath = repositoryRoot().resolve(CATALOG_PATH)
    private val catalog: JsonObject = JsonParser.parseString(
        Files.readString(catalogPath, StandardCharsets.UTF_8),
    ).asJsonObject

    @Test
    fun catalogIsDeterministicAndDeclaresSelectedOnlyZeroSelectionComposition() {
        assertEquals("gboard-port-product-catalog.v1", catalog["format"].asString)
        assertEquals("1.21.0", catalog["catalog_version"].asString)
        val composition = catalog.getAsJsonObject("composition")
        assertEquals(
            setOf("selected_only_call_chain", "runtime_feature_mask"),
            composition.keySet(),
        )
        assertTrue(composition["selected_only_call_chain"].asBoolean)
        assertFalse(composition["runtime_feature_mask"].asBoolean)

        val features = features()
        assertEquals(
            features.map { feature -> feature["feature_id"].asString }.sorted(),
            features.map { feature -> feature["feature_id"].asString },
        )
        assertMatchesPublishedRegistrationCount(features.size)
        assertEquals(features.size, features.map { it["feature_id"].asString }.distinct().size)
        assertEquals(features.size, features.map { it["public_patch_name"].asString }.distinct().size)

        val expectedDigest = Files.readString(
            repositoryRoot().resolve(DIGEST_PATH),
            StandardCharsets.UTF_8,
        ).trim()
        assertEquals(expectedDigest, sha256(normalizedCatalogBytes()))
    }

    @Test
    fun frostedNavigationDeclaresItsModelAndBothRuntimeDelegates() {
        val feature = features().single { it["feature_id"].asString == "frosted_glass" }
        val contribution = feature.getAsJsonArray("contributions").single().asJsonObject
        assertTrue(contribution.getAsJsonArray("required_bindings").map { it.asString }.containsAll(
            listOf("frosted_nav_apply", "frosted_nav_params_constructor", "frosted_nav_color",
                "frosted_nav_divider", "frosted_nav_body", "frosted_nav_header", "frosted_nav_light")))
        assertTrue(contribution.getAsJsonArray("runtime_calls").map { it.asString }.containsAll(
            listOf("FROSTED_GLASS_RUNTIME_ON_APPLY_NAV_BAR_ENTRY", "FROSTED_GLASS_RUNTIME_ON_APPLY_NAV_BAR_EXIT")))
    }

    @Test
    fun migrationScopeAndConsumerFilesFormAClosedDeterministicControlPlane() {
        val repositoryRoot = repositoryRoot()
        assertEquals(
            EXPECTED_MIGRATION_SCOPES,
            features().associate { feature ->
                feature["feature_id"].asString to feature["migration_scope"].asString
            },
        )

        features().forEach { feature ->
            val featureId = feature["feature_id"].asString
            val consumers = feature.getAsJsonArray("consumer_files").map { it.asString }
            assertTrue("$featureId must declare a consumer file", consumers.isNotEmpty())
            assertTrue(
                "$featureId must include the public patch registry",
                REGISTRY_PATH in consumers,
            )
            assertEquals("$featureId consumer order drift", consumers.sorted(), consumers)
            assertEquals(
                "$featureId duplicate consumer file",
                consumers.size,
                consumers.distinct().size,
            )
            consumers.forEach { consumer ->
                val path = Path.of(consumer)
                assertFalse("$featureId consumer must be relative: $consumer", path.isAbsolute)
                assertFalse("$featureId consumer must use forward slashes: $consumer", '\\' in consumer)
                assertFalse(
                    "$featureId consumer must not contain a glob: $consumer",
                    consumer.any { character -> character in "*?[]{}" },
                )
                assertFalse(
                    "$featureId consumer must not contain traversal: $consumer",
                    consumer.split('/').any { segment -> segment in setOf("", ".", "..") },
                )
                assertTrue(
                    "$featureId consumer must be production-only: $consumer",
                    consumer.startsWith("patches/src/main/kotlin/") ||
                        consumer.startsWith("patches/src/main/resources/"),
                )
                assertTrue(
                    "$featureId consumer does not exist: $consumer",
                    Files.isRegularFile(repositoryRoot.resolve(path)),
                )
            }
        }
    }

    @Test
    fun admittedBindingUnionExactlyMatchesTheAuthoritative1854Profile() {
        val bindingProfile = JsonParser.parseString(
            Files.readString(
                repositoryRoot().resolve(BINDINGS_PATH),
                StandardCharsets.UTF_8,
            ),
        ).asJsonObject
        assertEquals("18.8.3", bindingProfile["target_version"].asString)
        val authoritativeKeys = bindingProfile.getAsJsonObject("bindings").keySet()
        val authoritativeKinds = bindingProfile.getAsJsonObject("bindings").entrySet()
            .associate { (key, binding) -> key to binding.asJsonObject["kind"].asString }
        val bindingContracts = catalog.getAsJsonObject("binding_contracts").entrySet()
            .associate { (key, kind) -> key to kind.asString }
        val requiredKeys = features().flatMap { feature ->
            val featureId = feature["feature_id"].asString
            val admitted = GboardTargetAdmission.admittedContributionIdsByFeature
                .getValue(featureId)
            feature.getAsJsonArray("contributions")
                .map { contribution -> contribution.asJsonObject }
                .filter { contribution ->
                    contribution["contribution_id"].asString in admitted
                }
                .flatMap { contribution ->
                    contribution.getAsJsonArray("required_bindings")
                    .map { binding -> binding.asString }
                }
        }.toSet()

        assertEquals(221, authoritativeKeys.size)
        assertEquals(authoritativeKeys, requiredKeys)
        assertEquals(
            authoritativeKinds,
            bindingContracts.filterKeys { binding -> binding in authoritativeKeys },
        )
    }

    @Test
    fun flagFamilyDeclaresFifteenSelectedOnlyComposerCallsInCanonicalOrder() {
        val flagContributions = features().flatMap { feature ->
            feature.getAsJsonArray("contributions")
                .map { contribution -> contribution.asJsonObject }
                .filter { contribution ->
                    contribution["anchor_family_id"].asString == "flag_bool_getter"
                }
                .map { contribution -> feature["feature_id"].asString to contribution }
        }.sortedBy { (_, contribution) -> contribution["order"].asInt }

        assertEquals(16, flagContributions.size)
        assertEquals(
            listOf(
                5, 10, 20, 30, 40, 200, 300,
                500, 800, 900, 1000, 1050, 1300, 1400, 1600, 1700,
            ),
            flagContributions.map { (_, contribution) -> contribution["order"].asInt },
        )
        val runtimeCalls = flagContributions.map { (_, contribution) ->
            contribution.getAsJsonArray("runtime_calls").first().asString
        }
        assertEquals(16, runtimeCalls.distinct().size)
        assertFalse("FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE" in runtimeCalls)
        flagContributions.forEach { (featureId, contribution) ->
            assertEquals(
                setOf("flag_bool_getter", "flag_name_field") +
                    if (featureId == "language_model_versions") setOf("language_models_baked_getter") else emptySet(),
                contribution.getAsJsonArray("required_bindings").map { it.asString }.toSet(),
            )
        }
        runtimeCalls.forEach { runtimeCall ->
            assertTrue(runtimeCall in enumValues<RuntimeCallId>().map { it.name })
        }
    }

    @Test
    fun gestureFamilyDeclaresCanonicalLongPressContribution() {
        val byFeatureId = features().associateBy { feature -> feature["feature_id"].asString }
        val longPressGesture = byFeatureId.getValue("long_press_editing_shortcuts")
            .getAsJsonArray("contributions")
            .map { it.asJsonObject }
            .single { it["anchor_family_id"].asString == "gesture_dispatch" }
        assertEquals(
            listOf("LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_HANDLE_GLOBE_GESTURE"),
            longPressGesture.getAsJsonArray("runtime_calls").map { it.asString },
        )
        assertEquals(
            setOf(
                "gesture_dispatch",
                "gesture_stock_delegate_field",
                "gesture_stock_dispatch",
            ),
            longPressGesture.getAsJsonArray("required_bindings").map { it.asString }.toSet(),
        )
    }

    @Test
    fun pointerContributionsDeclareTheirExact1803AnchorBindings() {
        val pointerContributionsById = features().flatMap { feature ->
            feature.getAsJsonArray("contributions")
                .map { it.asJsonObject }
                .filter { it["anchor_family_id"].asString == "pointer_lifecycle" }
        }.associateBy { contribution -> contribution["contribution_id"].asString }
        val pointerBindingsByContribution = pointerContributionsById.mapValues { (_, contribution) ->
            contribution.getAsJsonArray("required_bindings").map { it.asString }.toSet()
        }
        val lifecycle = setOf(
            "pointer_owner",
            "pointer_cancel",
            "pointer_reset",
            "pointer_owner_type",
            "pointer_finish",
            "pointer_pre_reset",
            "soft_key_view_type",
        )
        assertEquals(
            mapOf(
                "long_press_editing_shortcuts.pointer" to lifecycle,
            ),
            pointerBindingsByContribution,
        )
        val pointerRuntimeCallsByContribution = pointerContributionsById.mapValues {
                (_, contribution) ->
            contribution.getAsJsonArray("runtime_calls").map { it.asString }
        }
        assertEquals(
            mapOf(
                "long_press_editing_shortcuts.pointer" to listOf(
                    "LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_ENSURE_LONG_PRESS_SCHEDULED",
                    "LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_FINISH",
                    "LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_CANCEL",
                ),
            ),
            pointerRuntimeCallsByContribution,
        )
    }

    @Test
    fun flagCatalogIsCongruentWithItsExactContributionMarkerAndRegistryDependency() {
        val byFeatureId = features().associateBy { feature -> feature["feature_id"].asString }
        val registrations = GboardPublishedPatchCatalog.morpheRegistrations

        FLAG_FEATURE_CONTRACTS.forEach { contract ->
            val feature = byFeatureId.getValue(contract.featureId)
            val contribution = feature.getAsJsonArray("contributions")
                .map { it.asJsonObject }
                .single { it["anchor_family_id"].asString == "flag_bool_getter" }
            assertEquals(
                "${contract.featureId} composition order drift",
                contract.composerFeature.compositionOrder,
                contribution["order"].asInt,
            )
            assertEquals(
                "${contract.featureId} runtime call drift",
                contract.composerFeature.runtimeCall.name,
                contribution.getAsJsonArray("runtime_calls").first().asString,
            )
            val contributionSource = Files.readString(
                repositoryRoot().resolve(contract.contributionSource),
                StandardCharsets.UTF_8,
            ).propertyBlock(contract.contributionProperty)
            val composerFeatureReference =
                "GboardFlagFamilyFeature.${contract.composerFeature.name}"
            assertTrue(
                "${contract.featureId} does not own $composerFeatureReference",
                contributionSource.contains(composerFeatureReference),
            )
            (GboardFlagFamilyFeature.entries - contract.composerFeature).forEach { siblingFeature ->
                assertFalse(
                    "${contract.featureId} contribution also owns sibling $siblingFeature",
                    contributionSource.contains("GboardFlagFamilyFeature.${siblingFeature.name}"),
                )
            }

            val marker = feature["feature_marker"].asString
            val markerSource = Files.readString(
                repositoryRoot().resolve(contract.markerSource),
                StandardCharsets.UTF_8,
            )
            assertTrue(
                "${contract.featureId} marker source does not own $marker",
                markerSource.contains("\"$marker\""),
            )

            val publicPatch = registrations.single {
                it.name == feature["public_patch_name"].asString
            }
            assertTrue(
                "${contract.featureId} public patch does not depend on its selected contribution",
                publicPatch.dependencies.any { dependency ->
                    dependency === contract.contributionPatch
                },
            )
        }
    }

    @Test
    fun softKeyCatalogMatchesTheCharacterizedPhaseOrderAndExactFeatureOwnership() {
        val byFeatureId = features().associateBy { feature -> feature["feature_id"].asString }
        val registrations = GboardPublishedPatchCatalog.morpheRegistrations

        assertEquals(8, SOFT_KEY_FEATURE_CONTRACTS.size)
        assertEquals(
            9,
            features().sumOf { feature ->
                feature.getAsJsonArray("contributions").count { contribution ->
                    contribution.asJsonObject["anchor_family_id"].asString == "soft_key_bind"
                }
            },
        )
        SOFT_KEY_FEATURE_CONTRACTS.forEach { contract ->
            val feature = byFeatureId.getValue(contract.featureId)
            val contributions = feature.getAsJsonArray("contributions")
                .map { it.asJsonObject }
                .filter { it["anchor_family_id"].asString == "soft_key_bind" }
                .associateBy { it["phase"].asString }
            val expected = buildMap {
                contract.composerFeature.beforeOrder?.let { order ->
                    put(
                        "before_stock",
                        order to contract.composerFeature.beforeRuntimeCalls.map { it.name },
                    )
                }
                contract.composerFeature.afterOrder?.let { order ->
                    put(
                        "after_stock",
                        order to contract.composerFeature.afterRuntimeCalls.map { it.name },
                    )
                }
            }
            assertEquals("${contract.featureId} SoftKey phase drift", expected.keys, contributions.keys)
            expected.forEach { (phase, phaseContract) ->
                val contribution = contributions.getValue(phase)
                assertEquals(
                    "${contract.featureId} $phase order drift",
                    phaseContract.first,
                    contribution["order"].asInt,
                )
                assertEquals(
                    "${contract.featureId} $phase runtime inventory drift",
                    phaseContract.second,
                    contribution.getAsJsonArray("runtime_calls").map { it.asString },
                )
            }

            val contributionSource = Files.readString(
                repositoryRoot().resolve(contract.contributionSource),
                StandardCharsets.UTF_8,
            ).propertyBlock(contract.contributionProperty)
            val featureReference = "GboardSoftKeyFamilyFeature.${contract.composerFeature.name}"
            assertTrue(
                "${contract.featureId} does not own $featureReference",
                contributionSource.contains(featureReference),
            )
            (GboardSoftKeyFamilyFeature.entries - contract.composerFeature).forEach { sibling ->
                assertFalse(
                    "${contract.featureId} contribution also owns sibling $sibling",
                    contributionSource.contains("GboardSoftKeyFamilyFeature.${sibling.name}"),
                )
            }

            val publicPatch = registrations.single {
                it.name == feature["public_patch_name"].asString
            }
            assertTrue(
                "${contract.featureId} public patch does not depend on its SoftKey contribution",
                publicPatch.dependencies.any { dependency ->
                    dependency === contract.contributionPatch
                },
            )
        }
    }

    @Test
    fun catalogCoversThePublishedRegistryAndItsPublicDependencies() {
        val features = features()
        val byPatchName = features.associateBy { feature -> feature["public_patch_name"].asString }
        val byFeatureId = features.associateBy { feature -> feature["feature_id"].asString }
        val registrations = GboardPublishedPatchCatalog.morpheRegistrations
        val publishedNames = registrations.mapNotNull { patch -> patch.name }.toSet()

        assertEquals(publishedNames, byPatchName.keys)
        registrations.forEach { patch ->
            val feature = byPatchName.getValue(patch.name!!)
            val expectedDependencies = feature.getAsJsonArray("depends_on_feature_ids")
                ?.map { dependency ->
                    byFeatureId.getValue(dependency.asString)["public_patch_name"].asString
                }
                .orEmpty()
                .sorted()
            val actualDependencies = patch.dependencies.mapNotNull { dependency -> dependency.name }
                .filter { dependencyName -> dependencyName in publishedNames }
                .sorted()
            assertEquals("Public dependency drift for ${patch.name}", expectedDependencies, actualDependencies)
        }
    }

    @Test
    fun markersBindingsAndRuntimeCallsAreLocallyVerifiable() {
        val repositoryRoot = repositoryRoot()
        val featureSource = Files.walk(
            repositoryRoot.resolve("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features"),
        ).use { paths ->
            paths.filter { path -> Files.isRegularFile(path) && path.toString().endsWith(".kt") }
                .sorted()
                .map { path -> Files.readString(path, StandardCharsets.UTF_8) }
                .toList()
                .joinToString("\n")
        }
        val knownCalls = enumValues<RuntimeCallId>().map { call -> call.name }.toSet()
        val knownFamilies = catalog.getAsJsonArray("anchor_families").map { it.asString }.toSet()

        features().forEach { feature ->
            val contributions = feature.getAsJsonArray("contributions").map { it.asJsonObject }
            val isFlagFeature = contributions.any { contribution ->
                contribution["anchor_family_id"].asString == "flag_bool_getter"
            }
            val marker = feature["feature_marker"]
            if (!marker.isJsonNull && !isFlagFeature) {
                assertTrue(
                    "Marker is not owned by feature source: ${marker.asString}",
                    featureSource.contains("\"${marker.asString}\""),
                )
            }

            assertTrue(contributions.isNotEmpty())
            assertEquals(
                contributions.size,
                contributions.map { contribution -> contribution["contribution_id"].asString }.distinct().size,
            )
            contributions.forEach { contribution ->
                assertTrue(contribution["anchor_family_id"].asString in knownFamilies)
                contribution.getAsJsonArray("runtime_calls").forEach { runtimeCall ->
                    assertTrue(
                        "Unknown RuntimeCallId ${runtimeCall.asString}",
                        runtimeCall.asString in knownCalls,
                    )
                }
                contribution.getAsJsonArray("required_bindings").forEach { binding ->
                    assertTrue(binding.asString.matches(Regex("[a-z][a-z0-9_]*")))
                }
            }
        }
    }

    @Test
    fun schemaIsCheckedInBesideTheCatalog() {
        val schemaName = catalog["\$schema"].asString
        assertEquals("gboard-port-product-catalog.schema.json", schemaName)
        val schema = JsonParser.parseString(
            Files.readString(catalogPath.resolveSibling(schemaName), StandardCharsets.UTF_8),
        ).asJsonObject
        assertNotNull(schema)
        val definitions = schema.getAsJsonObject("definitions")
        val requiredFeatureFields = definitions.getAsJsonObject("feature")
            .getAsJsonArray("required").map { it.asString }.toSet()
        assertTrue(
            requiredFeatureFields.containsAll(setOf("migration_scope", "consumer_files")),
        )
        assertEquals(
            setOf(
                "generic",
                "version-neutral-extension",
                "version-sensitive",
            ),
            definitions.getAsJsonObject("migrationScope")
                .getAsJsonArray("enum").map { it.asString }.toSet(),
        )
        val consumerPattern = definitions.getAsJsonObject("consumerFile")["pattern"]
            .asString.toRegex()
        features().flatMap { feature ->
            feature.getAsJsonArray("consumer_files").map { it.asString }
        }.forEach { consumer ->
            assertTrue("Schema rejected checked-in consumer $consumer", consumerPattern.matches(consumer))
        }
        INVALID_CONSUMER_PATHS.forEach { consumer ->
            assertFalse("Schema accepted invalid consumer $consumer", consumerPattern.matches(consumer))
        }
    }

    private fun features(): List<JsonObject> =
        catalog.getAsJsonArray("features").map { element -> element.asJsonObject }

    private fun String.propertyBlock(propertyName: String): String {
        val startToken = "internal val $propertyName"
        val start = indexOf(startToken)
        check(start >= 0) { "Missing contribution property $propertyName" }
        val next = indexOf("\ninternal val ", start + startToken.length)
        return substring(start, if (next >= 0) next else length)
    }

    private fun normalizedCatalogBytes(): ByteArray = Files.readString(
        catalogPath,
        StandardCharsets.UTF_8,
    ).removePrefix("\uFEFF").replace("\r\n", "\n").toByteArray(StandardCharsets.UTF_8)

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes)
        .joinToString("") { byte -> "%02x".format(byte) }

    private fun repositoryRoot(): Path {
        val workingDirectory = Path.of("").toAbsolutePath().normalize()
        return generateSequence(workingDirectory) { directory -> directory.parent }
            .firstOrNull { candidate -> Files.isRegularFile(candidate.resolve("settings.gradle.kts")) }
            ?: error("Could not locate repository root from $workingDirectory")
    }

    private data class FlagFeatureContract(
        val featureId: String,
        val composerFeature: GboardFlagFamilyFeature,
        val contributionPatch: Patch<*>,
        val contributionProperty: String,
        val contributionSource: String,
        val markerSource: String,
    )

    private data class SoftKeyFeatureContract(
        val featureId: String,
        val composerFeature: GboardSoftKeyFamilyFeature,
        val contributionPatch: Patch<*>,
        val contributionProperty: String,
        val contributionSource: String,
    )

    private companion object {
        const val FEATURE_ROOT =
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/"
        const val CATALOG_PATH =
            "patches/src/main/resources/gboard/gboard-port-product-catalog.json"
        const val DIGEST_PATH =
            "patches/src/main/resources/gboard/gboard-port-product-catalog.sha256"
        const val BINDINGS_PATH =
            "patches/src/main/resources/gboard/gboard-version-bindings.json"
        const val REGISTRY_PATH =
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt"
        val INVALID_CONSUMER_PATHS = listOf(
            "../patches/src/main/kotlin/Feature.kt",
            "patches/src/main/kotlin/../Feature.kt",
            "patches/src/main/kotlin/./Feature.kt",
            "patches/src/main/kotlin//Feature.kt",
            "/patches/src/main/kotlin/Feature.kt",
            "C:/patches/src/main/kotlin/Feature.kt",
            "patches/src/test/kotlin/FeatureTest.kt",
            "patches/src/main/kotlin/**/*.kt",
        )
        val EXPECTED_MIGRATION_SCOPES = mapOf(
            "language_model_versions" to "version-sensitive",
            "access_point_count" to "version-sensitive",
            "add_gboard_signature_bypass" to "version-sensitive",
            "advanced_voice_typing" to "version-sensitive",
            "ai_writing_tools" to "version-sensitive",
            "backup_restore" to "version-neutral-extension",
            "clipboard_custom_character_limit" to "version-sensitive",
            "clipboard_enhancements" to "version-sensitive",
            "close_proactive_suggestions" to "version-sensitive",
            "custom_app_icon" to "generic",
            "custom_theme" to "version-sensitive",
            "custom_symbols" to "version-sensitive",
            "developer_options" to "version-sensitive",
            "disable_gifs_stickers" to "version-sensitive",
            "disable_play_store_updates" to "generic",
            "editing_access_points" to "version-sensitive",
            "emoji_kitchen_browse" to "version-sensitive",
            "emojis_stickers_gifs_tab_order" to "version-sensitive",
            "enable_inline_autofill_suggestions" to "version-sensitive",
            "enable_ocr_scan_text" to "version-sensitive",
            "enable_split_keyboard" to "version-sensitive",
            "floating_web_search" to "version-sensitive",
            "frosted_glass" to "version-sensitive",
            "liquid_glass" to "version-sensitive",
            "g_logo_on_spacebar" to "version-sensitive",
            "grammar_checker" to "version-sensitive",
            "incognito_mode_toggle" to "version-sensitive",
            "inline_suggestions" to "version-sensitive",
            "key_shape_selection" to "version-sensitive",
            "keypress_haptics" to "version-sensitive",
            "long_press_editing_shortcuts" to "version-sensitive",
            "package_rename" to "generic",
            "rounded_keyboard_panel" to "version-sensitive",
            "samsung_spacebar_gestures" to "version-sensitive",
            "toolbar_round_chips" to "version-sensitive",
            "text_shortcuts" to "version-neutral-extension",
            "smooth_suggestions" to "version-neutral-extension",
            "key_press_effects" to "version-neutral-extension",
            "custom_key_sounds" to "version-neutral-extension",
            "typing_stats" to "version-neutral-extension",
            "autofill_toolbar_button" to "version-neutral-extension",
            "whatsapp_enter_key" to "version-neutral-extension",
            "circle_to_search_enter_key" to "version-neutral-extension",
            "hide_long_press_accents" to "version-sensitive",
            "top_row_number_hints" to "version-sensitive",
            "cursor_magnifier" to "version-neutral-extension",
            "shift_case_cycling" to "version-neutral-extension",
            "second_toolbar_row" to "version-sensitive",
            "settings_homepage_override" to "version-sensitive",
            "simple_calculator" to "version-sensitive",
            "swipe_down_to_dismiss_keyboard" to "version-sensitive",
            "use_bluetooth_microphone" to "version-sensitive",
        )
        val FLAG_FEATURE_CONTRACTS = listOf(
            FlagFeatureContract(
                "keypress_haptics",
                GboardFlagFamilyFeature.KEYPRESS_HAPTICS,
                dev.jason.gboardpatches.patches.gboard.features.keypresshaptics.gboardKeypressHapticsFlagValuePatch,
                "gboardKeypressHapticsFlagValuePatch",
                FEATURE_ROOT + "keypresshaptics/GboardKeypressHapticsFlagValuePatch.kt",
                FEATURE_ROOT + "keypresshaptics/GboardKeypressHapticsFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "language_model_versions",
                GboardFlagFamilyFeature.LANGUAGE_MODELS,
                gboardLanguageModelFlagValuePatch,
                "gboardLanguageModelFlagValuePatch",
                FEATURE_ROOT + "languagemodels/GboardLanguageModelFlagValuePatch.kt",
                FEATURE_ROOT + "languagemodels/GboardLanguageModelFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "access_point_count",
                GboardFlagFamilyFeature.ACCESS_POINT_COUNT,
                gboardAccessPointCountFlagValuePatch,
                "gboardAccessPointCountFlagValuePatch",
                FEATURE_ROOT + "accesspointcount/GboardAccessPointCountFlagValuePatch.kt",
                FEATURE_ROOT + "accesspointcount/GboardAccessPointCountFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "advanced_voice_typing",
                GboardFlagFamilyFeature.ADVANCED_VOICE_TYPING,
                gboardAdvancedVoiceFlagValuePatch,
                "gboardAdvancedVoiceFlagValuePatch",
                FEATURE_ROOT + "advancedvoice/GboardAdvancedVoiceFlagValuePatch.kt",
                FEATURE_ROOT + "advancedvoice/GboardAdvancedVoiceFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "ai_writing_tools",
                GboardFlagFamilyFeature.AI_WRITING_TOOLS,
                gboardAiWritingToolsFlagValuePatch,
                "gboardAiWritingToolsFlagValuePatch",
                FEATURE_ROOT + "writingtools/GboardAiWritingToolsFlagValuePatch.kt",
                FEATURE_ROOT + "writingtools/GboardAiWritingToolsPatchConstants.kt",
            ),
            FlagFeatureContract(
                "clipboard_custom_character_limit",
                GboardFlagFamilyFeature.CLIPBOARD_CUSTOM_CHARACTER_LIMIT,
                gboardClipboardContentLimitFlagValuePatch,
                "gboardClipboardContentLimitFlagValuePatch",
                FEATURE_ROOT + "clipboardcontentlimit/GboardClipboardContentLimitFlagValuePatch.kt",
                FEATURE_ROOT + "clipboardcontentlimit/GboardClipboardContentLimitFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "close_proactive_suggestions",
                GboardFlagFamilyFeature.CLOSE_PROACTIVE_SUGGESTIONS,
                gboardCloseProactiveSuggestionsFlagValuePatch,
                "gboardCloseProactiveSuggestionsFlagValuePatch",
                FEATURE_ROOT + "closeproactivesuggestions/" +
                    "GboardCloseProactiveSuggestionsFlagValuePatch.kt",
                FEATURE_ROOT + "closeproactivesuggestions/" +
                    "GboardCloseProactiveSuggestionsFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "emoji_kitchen_browse",
                GboardFlagFamilyFeature.EMOJI_KITCHEN_BROWSE,
                gboardEmojiKitchenBrowseFlagValuePatch,
                "gboardEmojiKitchenBrowseFlagValuePatch",
                FEATURE_ROOT + "emojikitchenbrowse/GboardEmojiKitchenBrowseFlagValuePatch.kt",
                FEATURE_ROOT + "emojikitchenbrowse/GboardEmojiKitchenBrowseFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "disable_gifs_stickers",
                GboardFlagFamilyFeature.DISABLE_GIFS_STICKERS,
                gboardDisableGifsStickersFlagValuePatch,
                "gboardDisableGifsStickersFlagValuePatch",
                FEATURE_ROOT + "disablegifsstickers/" +
                    "GboardDisableGifsStickersFlagValuePatch.kt",
                FEATURE_ROOT + "disablegifsstickers/" +
                    "GboardDisableGifsStickersFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "enable_inline_autofill_suggestions",
                GboardFlagFamilyFeature.DEVICE_INTELLIGENCE,
                gboardDeviceIntelligenceFlagValuePatch,
                "gboardDeviceIntelligenceFlagValuePatch",
                FEATURE_ROOT + "featureflags/GboardFeatureFlagsBytecodePatch.kt",
                FEATURE_ROOT + "featureflags/GboardDeviceIntelligenceFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "grammar_checker",
                GboardFlagFamilyFeature.GRAMMAR_CHECKER,
                gboardGrammarCheckerFlagValuePatch,
                "gboardGrammarCheckerFlagValuePatch",
                FEATURE_ROOT + "featureflags/GboardFeatureFlagsBytecodePatch.kt",
                FEATURE_ROOT + "featureflags/GboardGrammarCheckerFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "inline_suggestions",
                GboardFlagFamilyFeature.INLINE_SUGGESTIONS,
                gboardInlineSuggestionsFlagValuePatch,
                "gboardInlineSuggestionsFlagValuePatch",
                FEATURE_ROOT + "featureflags/GboardFeatureFlagsBytecodePatch.kt",
                FEATURE_ROOT + "featureflags/GboardInlineSuggestionsFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "key_shape_selection",
                GboardFlagFamilyFeature.KEY_SHAPE_SELECTION,
                gboardKeyShapeSelectionFlagValuePatch,
                "gboardKeyShapeSelectionFlagValuePatch",
                FEATURE_ROOT + "featureflags/GboardFeatureFlagsBytecodePatch.kt",
                FEATURE_ROOT + "featureflags/GboardKeyShapeSelectionFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "enable_ocr_scan_text",
                GboardFlagFamilyFeature.ENABLE_OCR_SCAN_TEXT,
                gboardOcrFlagValuePatch,
                "gboardOcrFlagValuePatch",
                FEATURE_ROOT + "ocr/GboardOcrFlagValuePatch.kt",
                FEATURE_ROOT + "ocr/GboardOcrFeatureMarkerPatch.kt",
            ),
            FlagFeatureContract(
                "use_bluetooth_microphone",
                GboardFlagFamilyFeature.USE_BLUETOOTH_MICROPHONE,
                gboardBluetoothMicrophoneFlagValuePatch,
                "gboardBluetoothMicrophoneFlagValuePatch",
                FEATURE_ROOT + "bluetoothmicrophone/GboardBluetoothMicrophoneFlagValuePatch.kt",
                FEATURE_ROOT + "bluetoothmicrophone/GboardBluetoothMicrophoneFeatureMarkerPatch.kt",
            ),
        )
        val SOFT_KEY_FEATURE_CONTRACTS = listOf(
            SoftKeyFeatureContract(
                "g_logo_on_spacebar",
                GboardSoftKeyFamilyFeature.SPACEBAR_LOGO,
                gboardSpacebarLogoSoftKeyPatch,
                "gboardSpacebarLogoSoftKeyPatch",
                FEATURE_ROOT + "spacebarlogo/GboardSpacebarLogoSoftKeyPatch.kt",
            ),
            SoftKeyFeatureContract(
                "custom_symbols",
                GboardSoftKeyFamilyFeature.CUSTOM_SYMBOLS,
                gboardZhuyinCustomSymbolsEntryPatch,
                "gboardZhuyinCustomSymbolsEntryPatch",
                FEATURE_ROOT + "addsymbols/GboardZhuyinCustomSymbolsEntryPatch.kt",
            ),
            SoftKeyFeatureContract(
                "long_press_editing_shortcuts",
                GboardSoftKeyFamilyFeature.LONG_PRESS_QUICK_ACTIONS,
                gboardLongPressQuickActionsSoftKeyPatch,
                "gboardLongPressQuickActionsSoftKeyPatch",
                FEATURE_ROOT +
                    "longpressquickactions/GboardLongPressQuickActionsSoftKeyPatch.kt",
            ),
            SoftKeyFeatureContract(
                "samsung_spacebar_gestures",
                GboardSoftKeyFamilyFeature.SAMSUNG_SPACEBAR_GESTURES,
                gboardSpacebarGestureSoftKeyPatch,
                "gboardSpacebarGestureSoftKeyPatch",
                FEATURE_ROOT +
                    "spacebargesture/GboardSpacebarGestureSoftKeyPatch.kt",
            ),
            SoftKeyFeatureContract(
                "liquid_glass",
                GboardSoftKeyFamilyFeature.LIQUID_GLASS,
                gboardLiquidGlassSoftKeyPatch,
                "gboardLiquidGlassSoftKeyPatch",
                FEATURE_ROOT +
                    "liquidglass/GboardLiquidGlassSoftKeyPatch.kt",
            ),
            SoftKeyFeatureContract(
                "toolbar_round_chips",
                GboardSoftKeyFamilyFeature.TOOLBAR_ROUND_CHIPS,
                gboardToolbarRoundChipsSoftKeyPatch,
                "gboardToolbarRoundChipsSoftKeyPatch",
                FEATURE_ROOT +
                    "toolbarroundchips/GboardToolbarRoundChipsSoftKeyPatch.kt",
            ),
            SoftKeyFeatureContract(
                "hide_long_press_accents",
                GboardSoftKeyFamilyFeature.HIDE_LONG_PRESS_ACCENTS,
                gboardHideLongPressAccentsSoftKeyPatch,
                "gboardHideLongPressAccentsSoftKeyPatch",
                FEATURE_ROOT +
                    "hidelongpressaccents/GboardHideLongPressAccentsSoftKeyPatch.kt",
            ),
            SoftKeyFeatureContract(
                "top_row_number_hints",
                GboardSoftKeyFamilyFeature.TOP_ROW_NUMBER_HINTS,
                gboardTopRowNumberHintsSoftKeyPatch,
                "gboardTopRowNumberHintsSoftKeyPatch",
                FEATURE_ROOT +
                    "toprownumberhints/GboardTopRowNumberHintsSoftKeyPatch.kt",
            ),
        )
    }
}

