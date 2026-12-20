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
        val catalog = JsonParser.parseString(Files.readString(Path.of(args[0]), StandardCharsets.UTF_8)).asJsonObject
        val features = catalog.getAsJsonArray("features").associateBy { it.asJsonObject.get("feature_id").asString }
        val admitted = GboardTargetAdmission.admittedContributionIdsByFeature
        val expectedPatchNames = admitted.keys.map { fId ->
            features[fId]?.asJsonObject?.get("public_patch_name")?.asString
                ?: error("Admitted feature $fId is missing from the product catalog")
        }.toSet()
        val actualPatchNames = GboardPublishedPatchCatalog.morpheRegistrations.mapNotNull { it.name }.toSet()
        check(actualPatchNames == expectedPatchNames) {
            "Published capability wiring mismatch: expected=$expectedPatchNames, actual=$actualPatchNames"
        }
        val admittedMulti = features.mapValues { (_, f) ->
            f.asJsonObject.getAsJsonArray("contributions").map { it.asJsonObject.get("contribution_id").asString }.toSet()
        }.filterValues { it.size > 1 }.keys.associateWith { admitted[it].orEmpty() }.filterValues(Set<String>::isNotEmpty)
        check(GboardContributionWiring.registeredContributionIdsByFeature.keys == admittedMulti.keys) {
            "Multi-contribution feature wiring inventory mismatch: admitted=${admittedMulti.keys}, registered=${GboardContributionWiring.registeredContributionIdsByFeature.keys}"
        }
        admittedMulti.forEach { (fId, admittedIds) ->
            val registeredIds = GboardContributionWiring.registeredContributionIdsByFeature.getValue(fId)
            check(registeredIds == admittedIds) { "$fId contribution wiring mismatch: admitted=$admittedIds, registered=$registeredIds" }
            val activeIds = GboardContributionWiring.activeContributionIds(fId, admittedIds)
            check(activeIds == admittedIds) { "$fId active contribution wiring mismatch: admitted=$admittedIds, active=$activeIds" }
        }
    }
}
