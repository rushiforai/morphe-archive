package dev.jason.gboardpatches.tools.bindings

import com.google.gson.*

data class CompiledGboardTargetBuild(
    val targetVersion: String, val profileVersion: String, val bundleSha256: String?, val projectionSha256: String?,
    val admittedFeatureIds: Set<String>, val admittedContributionIdsByFeature: Map<String, Set<String>>,
    val requiredBindingKeys: Set<String>, val artifactIdentity: GboardArtifactIdentity,
    val bindingsKotlinSource: String, val admissionKotlinSource: String,
)

data class GboardArtifactIdentity(val packageName: String, val apkFileType: String, val signatures: Set<String>, val versionNames: List<String>)
class GboardTargetBuildContractException(val code: String, message: String) : IllegalArgumentException("$code: $message")

object GboardTargetBuildCompiler {
    fun compile(catalogText: String, portBundleText: String?, reviewedBindingsText: String): CompiledGboardTargetBuild {
        val fullRequirements = TargetBindingRequirements.fromProductCatalog(catalogText)
        val catalog = parseObject(catalogText, "PRODUCT_CATALOG_INVALID")
        val admission = if (portBundleText == null) fullAdmission(catalog) else compileAdmission(catalogText, catalog, portBundleText)
        val requirements = TargetBindingRequirements.fromAdmission(admission.requiredBindingKeys, fullRequirements.bindingKinds)
        val projection = try { TargetBindingCompiler.compile(reviewedBindingsText, requirements, portBundleText != null, portBundleText != null) }
        catch (e: IllegalArgumentException) { fail("REVIEWED_BINDINGS_INVALID", e.message.orEmpty()) }
        checkMatch(admission.targetVersion, projection.targetVersion, "TARGET_VERSION_MISMATCH") { "PortBundle target ${admission.targetVersion} != bindings ${projection.targetVersion}" }
        checkMatch(admission.profileVersion, projection.profileVersion, "PROFILE_VERSION_MISMATCH") { "PortBundle profile ${admission.profileVersion} != bindings ${projection.profileVersion}" }
        checkMatch(admission.projectionSha256, projection.projectionSha256, "REVIEWED_BINDINGS_PROJECTION_MISMATCH") { "PortBundle projection ${admission.projectionSha256} != bindings ${projection.projectionSha256}" }
        checkMatch(admission.profileSha256, projection.profileSha256, "REVIEWED_BINDINGS_LINKAGE_MISMATCH") { "PortBundle profile ${admission.profileSha256} != bindings ${projection.profileSha256}" }
        checkMatch(admission.bundleSha256, projection.portBundleSha256, "REVIEWED_BINDINGS_LINKAGE_MISMATCH") { "PortBundle digest ${admission.bundleSha256} != bindings ${projection.portBundleSha256}" }
        return CompiledGboardTargetBuild(
            projection.targetVersion, projection.profileVersion, admission.bundleSha256, projection.projectionSha256,
            admission.contributionsByFeature.keys, admission.contributionsByFeature, admission.requiredBindingKeys,
            admission.artifactIdentity, projection.kotlinSource,
            renderAdmission(projection.targetVersion, projection.profileVersion, admission.bundleSha256, projection.projectionSha256, admission.artifactIdentity, admission.contributionsByFeature),
        )
    }

    private fun fullAdmission(catalog: JsonObject): Admission {
        val byFeature = catalog.getAsJsonArray("features").associate { fVal ->
            val f = fVal.asJsonObject
            f.get("feature_id").asString to f.getAsJsonArray("contributions").map { it.asJsonObject.get("contribution_id").asString }.toSortedSet()
        }.filterValues { it.isNotEmpty() }.toSortedMap()
        return Admission(null, null, null, null, null, DEFAULT_ARTIFACT_IDENTITY, byFeature, requiredKeys(catalog, byFeature))
    }

    private fun compileAdmission(catalogText: String, catalog: JsonObject, bundleText: String): Admission {
        val bundle = parseObject(bundleText, "PORT_BUNDLE_INVALID")
        try { GboardPortBundleSchema.validate(bundle) } catch (e: IllegalArgumentException) { fail("PORT_BUNDLE_INVALID", e.message.orEmpty()) }
        checkCondition(bundle.get("format")?.asString == "gboard-port-bundle.v1", "PORT_BUNDLE_INVALID") { "Unsupported PortBundle format" }
        checkCondition(bundle.get("contract_version")?.asString == "1.0.0", "PORT_BUNDLE_INVALID") { "Unsupported PortBundle contract version" }
        val declaredBundleSha = bundle.get("bundle_sha256")?.asString ?: fail("PORT_BUNDLE_INVALID", "Missing bundle_sha256")
        val actualBundleSha = GSON.toJson(bundle.deepCopy().apply { remove("bundle_sha256") }).sha256Hex()
        checkCondition(declaredBundleSha == actualBundleSha, "PORT_BUNDLE_DIGEST_MISMATCH") { "$declaredBundleSha != $actualBundleSha" }
        val productCatalog = bundle.getAsJsonObject("product_catalog") ?: fail("PORT_BUNDLE_INVALID", "Missing product_catalog")
        val expectedCatalogSha = catalogText.removePrefix("\uFEFF").replace("\r\n", "\n").replace('\r', '\n').sha256Hex()
        checkCondition(productCatalog.get("sha256")?.asString == expectedCatalogSha, "PRODUCT_CATALOG_DIGEST_MISMATCH") { "PortBundle does not pin this catalog" }
        checkCondition(productCatalog.get("catalog_version")?.asString == catalog.get("catalog_version")?.asString, "PRODUCT_CATALOG_DIGEST_MISMATCH") { "Catalog version mismatch" }
        val validation = bundle.getAsJsonObject("validation") ?: fail("PORT_BUNDLE_INVALID", "Missing validation")
        val status = validation.get("status")?.asString
        checkCondition(status in setOf("ready", "pending"), "PORT_BUNDLE_INVALID") { "PortBundle status is $status" }
        val errors = validation.getAsJsonArray("errors") ?: fail("PORT_BUNDLE_INVALID", "Missing validation.errors")
        checkCondition(errors.size() == 0, "PORT_BUNDLE_INVALID") { "PortBundle validation errors are not empty" }
        val catalogByFeature = catalog.getAsJsonArray("features").associateBy { it.asJsonObject.get("feature_id").asString }
        val bundleFeatures = bundle.getAsJsonArray("features") ?: fail("PORT_BUNDLE_INVALID", "Missing features")
        val contributionsByFeature = sortedMapOf<String, Set<String>>()
        bundleFeatures.forEach { fVal ->
            val f = fVal.asJsonObject
            val fId = f.get("feature_id")?.asString ?: fail("PORT_BUNDLE_INVALID", "Feature without feature_id")
            val cContribs = (catalogByFeature[fId]?.asJsonObject ?: fail("ADMITTED_CONTRIBUTION_UNKNOWN", "Unknown feature $fId"))
                .getAsJsonArray("contributions").associateBy { it.asJsonObject.get("contribution_id").asString }
            val admitted = f.getAsJsonArray("admitted_contributions") ?: fail("PORT_BUNDLE_INVALID", "$fId has no admitted_contributions")
            val ids = admitted.map { aVal ->
                val contrib = aVal.asJsonObject
                val cId = contrib.get("contribution_id")?.asString ?: fail("PORT_BUNDLE_INVALID", "$fId contribution has no id")
                val cContrib = cContribs[cId] ?: fail("ADMITTED_CONTRIBUTION_UNKNOWN", "$fId admits unknown $cId")
                checkCondition(canonicalContribution(cContrib.asJsonObject) == contrib, "ADMITTED_CONTRIBUTION_DRIFT") { "$fId contribution $cId differs from catalog" }
                cId
            }.toSortedSet()
            if (ids.isNotEmpty()) contributionsByFeature[fId] = ids
        }
        checkCondition(bundleFeatures.size() == catalogByFeature.size && bundleFeatures.map { it.asJsonObject.get("feature_id").asString }.toSet() == catalogByFeature.keys, "PORT_BUNDLE_INVALID") {
            "PortBundle feature inventory differs from catalog"
        }
        contributionsByFeature.keys.forEach { fId ->
            catalogByFeature.getValue(fId).asJsonObject.getAsJsonArray("depends_on_feature_ids")?.forEach { dep ->
                checkCondition(dep.asString in contributionsByFeature, "ADMITTED_PUBLIC_DEPENDENCY_MISSING") { "$fId requires admitted feature ${dep.asString}" }
            }
        }
        val target = bundle.getAsJsonObject("target_contract") ?: fail("PORT_BUNDLE_INVALID", "Missing target_contract")
        val targetApp = target.getAsJsonObject("target_app") ?: fail("TARGET_IDENTITY_MISMATCH", "Missing target_app identity")
        checkCondition(targetApp.get("id")?.asString == "gboard" && targetApp.get("package_name")?.asString == GBOARD_PACKAGE_NAME, "TARGET_IDENTITY_MISMATCH") {
            "PortBundle target_app is not stock Gboard"
        }
        val artifactIdentity = target.getAsJsonObject("artifact_identity") ?: fail("TARGET_IDENTITY_MISMATCH", "Missing artifact_identity")
        val packageNames = artifactIdentity.getAsJsonArray("package_names")?.map { it.asString }?.toSet().orEmpty()
        checkCondition(GBOARD_PACKAGE_NAME in packageNames, "TARGET_IDENTITY_MISMATCH") { "Artifact packages do not contain stock Gboard" }
        val compatibilityIdentity = GboardArtifactIdentity(
            targetApp.get("package_name").asString, artifactIdentity.get("apk_file_type").asString,
            artifactIdentity.getAsJsonArray("signatures").map { it.asString }.toSortedSet(),
            artifactIdentity.getAsJsonArray("version_names").map { it.asString }.sorted(),
        )
        val requiredBindingKeys = requiredKeys(catalog, contributionsByFeature)
        val exportedBindingKeys = target.getAsJsonArray("binding_exports")?.map { entry ->
            checkCondition(entry.isJsonObject, "PORT_BUNDLE_INVALID") { "binding_exports entries must be objects" }
            entry.asJsonObject.get("key")?.asString ?: fail("PORT_BUNDLE_INVALID", "binding export without key")
        }?.toSet() ?: fail("PORT_BUNDLE_INVALID", "Missing binding_exports")
        val missingBindingEvidence = requiredBindingKeys - exportedBindingKeys
        checkCondition(missingBindingEvidence.isEmpty(), "PORT_BUNDLE_BINDING_EXPORT_MISSING") { "PortBundle lacks binding evidence ${missingBindingEvidence.sorted()}" }
        return Admission(
            target.get("target_version")?.asString ?: fail("PORT_BUNDLE_INVALID", "Missing target_version"),
            target.get("profile_version")?.asString ?: fail("PORT_BUNDLE_INVALID", "Missing profile_version"),
            declaredBundleSha, target.get("profile_sha256").asString, target.get("projection_sha256").asString,
            compatibilityIdentity, contributionsByFeature, requiredBindingKeys,
        )
    }

    private fun requiredKeys(catalog: JsonObject, admitted: Map<String, Set<String>>): Set<String> = sortedSetOf<String>().apply {
        catalog.getAsJsonArray("features").forEach { fVal ->
            val f = fVal.asJsonObject; val admittedIds = admitted[f.get("feature_id").asString].orEmpty()
            f.getAsJsonArray("contributions").forEach { cVal ->
                val c = cVal.asJsonObject
                if (c.get("contribution_id").asString in admittedIds) c.getAsJsonArray("required_bindings").forEach { add(it.asString) }
            }
        }
    }

    private fun renderAdmission(
        targetVersion: String, profileVersion: String, bundleSha256: String?, projectionSha256: String?,
        artifactIdentity: GboardArtifactIdentity, contributionsByFeature: Map<String, Set<String>>,
    ): String = buildString {
        append("package dev.jason.gboardpatches.patches.gboard.shared.generated\n\n")
        append("import app.morphe.patcher.patch.ApkFileType\n\n")
        append("internal object GboardTargetAdmission {\n")
        append("    const val targetVersion = ").append(targetVersion.kotlinLiteral()).append("\n")
        append("    const val profileVersion = ").append(profileVersion.kotlinLiteral()).append("\n")
        bundleSha256?.let { append("    const val bundleSha256 = ").append(it.kotlinLiteral()).append("\n") }
        projectionSha256?.let { append("    const val projectionSha256 = ").append(it.kotlinLiteral()).append("\n") }
        append("    const val packageName = ").append(artifactIdentity.packageName.kotlinLiteral()).append("\n")
        append("    val apkFileType = ApkFileType.").append(artifactIdentity.apkFileType).append("\n")
        append("    val signatures = setOf(").append(artifactIdentity.signatures.joinToString(", ") { it.kotlinLiteral() }).append(")\n")
        append("    val versionNames = listOf(").append(artifactIdentity.versionNames.joinToString(", ") { it.kotlinLiteral() }).append(")\n")
        append("\n    val admittedContributionIdsByFeature: Map<String, Set<String>> = ")
        if (contributionsByFeature.isEmpty()) append("emptyMap()\n") else {
            append("mapOf(\n")
            contributionsByFeature.forEach { (featureId, contributionIds) ->
                append("        ").append(featureId.kotlinLiteral()).append(" to setOf(")
                append(contributionIds.joinToString(", ") { it.kotlinLiteral() }).append("),\n")
            }
            append("    )\n")
        }
        append("\n    fun admittedContributions(featureId: String): Set<String> =\n")
        append("        admittedContributionIdsByFeature[featureId].orEmpty()\n}\n")
    }

    private fun parseObject(text: String, code: String) = parseJsonObj(text) { fail(code, it.message.orEmpty()) }
    private fun canonicalContribution(c: JsonObject) = c.deepCopy().apply {
        listOf("required_bindings", "runtime_calls").forEach { name -> add(name, GSON.toJsonTree(getAsJsonArray(name).map { it.asString }.toSortedSet())) }
    }
    private inline fun checkMatch(expected: String?, actual: String?, code: String, msg: () -> String) { if (expected != null && actual != expected) fail(code, msg()) }
    private inline fun checkCondition(condition: Boolean, code: String, msg: () -> String) { if (!condition) fail(code, msg()) }
    private fun fail(code: String, message: String): Nothing = throw GboardTargetBuildContractException(code, message)

    private data class Admission(
        val targetVersion: String?, val profileVersion: String?, val bundleSha256: String?, val profileSha256: String?,
        val projectionSha256: String?, val artifactIdentity: GboardArtifactIdentity,
        val contributionsByFeature: Map<String, Set<String>>, val requiredBindingKeys: Set<String>,
    )

    private val GSON = GsonBuilder().disableHtmlEscaping().serializeNulls().create()
    private const val GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin"
    private val DEFAULT_ARTIFACT_IDENTITY = GboardArtifactIdentity(
        GBOARD_PACKAGE_NAME, "APK",
        sortedSetOf("7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053", "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83"),
        listOf("18.5.4.993608717-release-arm64-v8a"),
    )
}
