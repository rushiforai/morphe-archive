package dev.jason.gboardpatches.patches.gboard.registry

import com.google.gson.JsonParser
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

internal object GboardCapabilityWiringVerifier {
    @JvmStatic
    fun main(args: Array<String>) {
        require(args.size == 1) { "Expected product catalog path" }
        val catalog = JsonParser.parseString(
            Files.readString(Path.of(args[0]), StandardCharsets.UTF_8),
        ).asJsonObject
        val features = catalog.getAsJsonArray("features").associateBy { feature ->
            feature.asJsonObject.get("feature_id").asString
        }
        val admitted = GboardTargetAdmission.admittedContributionIdsByFeature
        val expectedPatchNames = admitted.keys.map { featureId ->
            features[featureId]?.asJsonObject?.get("public_patch_name")?.asString
                ?: error("Admitted feature $featureId is missing from the product catalog")
        }.toSet()
        val actualPatchNames = GboardPublishedPatchCatalog.morpheRegistrations
            .mapNotNull { patch -> patch.name }
            .toSet()
        // The product catalog is the ported upstream catalog, not this fork's registry. It is
        // also older than the admission table, which still lists features this 18.8.1 fork does
        // not offer, so admitted features need not all be published. The wiring contract is the
        // other direction: every published patch that names a catalog feature must have an
        // admission row (fork-only patches have no catalog feature and are out of scope).
        val catalogPatchNames = features.values.mapNotNull { feature ->
            feature.asJsonObject.get("public_patch_name")?.takeUnless { it.isJsonNull }?.asString
        }.toSet()
        val publishedCatalogFeatures = actualPatchNames.intersect(catalogPatchNames)
        check(expectedPatchNames.containsAll(publishedCatalogFeatures)) {
            "Published catalog features without admission: " +
                "unwired=${(publishedCatalogFeatures - expectedPatchNames).sorted()}"
        }

        val multiContributionFeatures = features.mapValues { (_, feature) ->
            feature.asJsonObject
                .getAsJsonArray("contributions")
                .map { contribution ->
                    contribution.asJsonObject.get("contribution_id").asString
                }
                .toSet()
        }.filterValues { contributionIds -> contributionIds.size > 1 }
        // Only features this fork actually publishes can be checked against its wiring. The
        // catalog still carries upstream features the 18.8.1 suite does not offer (their registry
        // entry publishes nothing, or the fork ships a differently named patch instead), and
        // those have no wiring contract here.
        val publishedFeatureIds = features.filterValues { feature ->
            feature.asJsonObject.get("public_patch_name")
                ?.takeUnless { it.isJsonNull }
                ?.asString in actualPatchNames
        }.keys
        val admittedMultiContributionFeatures = multiContributionFeatures.keys
            .filter { featureId -> featureId in publishedFeatureIds }
            .associateWith { featureId -> admitted[featureId].orEmpty() }
            .filterValues(Set<String>::isNotEmpty)
        // Fork-only multi-contribution features (e.g. second_toolbar_row) have no catalog entry
        // and no admission row, but are legitimately wired, so registered may be a superset.
        check(
            GboardContributionWiring.registeredContributionIdsByFeature.keys.containsAll(
                admittedMultiContributionFeatures.keys,
            ),
        ) {
            "Multi-contribution feature wiring inventory mismatch: " +
                "missing=${(admittedMultiContributionFeatures.keys - GboardContributionWiring.registeredContributionIdsByFeature.keys).sorted()}, " +
                "registered=${GboardContributionWiring.registeredContributionIdsByFeature.keys}"
        }
        admittedMultiContributionFeatures.forEach { (featureId, admittedIds) ->
            val registeredIds =
                GboardContributionWiring.registeredContributionIdsByFeature.getValue(featureId)
            check(registeredIds == admittedIds) {
                "$featureId contribution wiring mismatch: admitted=$admittedIds, " +
                    "registered=$registeredIds"
            }
            val activeIds = GboardContributionWiring.activeContributionIds(featureId, admittedIds)
            check(activeIds == admittedIds) {
                "$featureId active contribution wiring mismatch: admitted=$admittedIds, " +
                    "active=$activeIds"
            }
        }
    }
}
