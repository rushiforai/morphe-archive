package dev.jason.gboardpatches.tools.bindings

import com.google.gson.*

data class VerifiedProjection(
    val targetVersion: String, val profileVersion: String, val projectionSha256: String?,
    val profileSha256: String?, val portBundleSha256: String?, val sourceSha256: String, val kotlinSource: String,
)

class TargetBindingRequirements private constructor(val keys: Set<String>, val bindingKinds: Map<String, String>) {
    companion object {
        fun fromProductCatalog(catalogText: String): TargetBindingRequirements {
            val catalog = parseJsonObj(catalogText) { throw IllegalArgumentException("Product catalog must be a JSON object", it) }
            require(catalog.get("format")?.asString == "gboard-port-product-catalog.v1") { "catalog.format must be gboard-port-product-catalog.v1" }
            val contractsEl = catalog.get("binding_contracts")
            require(contractsEl != null && contractsEl.isJsonObject) { "catalog.binding_contracts must be an object" }
            val bindingKinds = contractsEl.asJsonObject.entrySet().associate { (k, v) ->
                require(BINDING_NAME.matches(k)) { "Catalog binding contract $k must use snake_case" }
                require(v.isJsonPrimitive && v.asJsonPrimitive.isString) { "Catalog binding contract $k must declare a string kind" }
                v.asString.also { require(it in BINDING_KINDS) { "Catalog binding contract $k must be method, field, or type" } }.let { k to it }
            }.toSortedMap()
            val features = catalog.get("features")
            require(features != null && features.isJsonArray && features.asJsonArray.size() > 0) { "catalog.features must be a non-empty array" }
            val requiredKeys = linkedSetOf<String>()
            features.asJsonArray.forEachIndexed { fIdx, fVal ->
                require(fVal.isJsonObject) { "catalog.features[$fIdx] must be an object" }
                val contribs = fVal.asJsonObject.get("contributions")
                require(contribs != null && contribs.isJsonArray) { "catalog.features[$fIdx].contributions must be an array" }
                contribs.asJsonArray.forEachIndexed { cIdx, cVal ->
                    require(cVal.isJsonObject) { "catalog.features[$fIdx].contributions[$cIdx] must be an object" }
                    val reqs = cVal.asJsonObject.get("required_bindings")
                    require(reqs != null && reqs.isJsonArray) { "catalog.features[$fIdx].contributions[$cIdx].required_bindings must be an array" }
                    reqs.asJsonArray.forEachIndexed { bIdx, bVal ->
                        require(bVal.isJsonPrimitive && bVal.asJsonPrimitive.isString) { "catalog.features[$fIdx].contributions[$cIdx].required_bindings[$bIdx] must be a string" }
                        bVal.asString.also { require(BINDING_NAME.matches(it)) { "Catalog required binding $it must use snake_case" } }.let(requiredKeys::add)
                    }
                }
            }
            require(requiredKeys.isNotEmpty()) { "Catalog required binding union must not be empty" }
            require(bindingKinds.keys == requiredKeys) { "Catalog binding contracts must exactly match the complete required binding union" }
            return TargetBindingRequirements(requiredKeys.toSortedSet(), bindingKinds)
        }

        fun fromAdmission(requiredKeys: Set<String>, bindingKinds: Map<String, String>) =
            TargetBindingRequirements(requiredKeys.toSortedSet(), bindingKinds.toSortedMap())
    }
}

object TargetBindingCompiler {
    fun compile(
        profileText: String, requirements: TargetBindingRequirements,
        requireProjectionSha256: Boolean = false, requireExternalLinkage: Boolean = false,
    ): VerifiedProjection {
        val profile = parseJsonObj(profileText) { throw IllegalArgumentException("Target binding profile must be a JSON object", it) }
        val projectionSha = profile.optSha256("projection_sha256")
        require(!requireProjectionSha256 || projectionSha != null) { "External binding export must declare profile.projection_sha256" }
        val profileSha = profile.optSha256("profile_sha256"); val portBundleSha = profile.optSha256("port_bundle_sha256")
        require((profileSha == null) == (portBundleSha == null)) { "profile.profile_sha256 and profile.port_bundle_sha256 must be declared together" }
        require(!requireExternalLinkage || profileSha != null) { "External binding export must declare profile.profile_sha256 and profile.port_bundle_sha256" }
        profile.requireKeys("profile", PROFILE_KEYS + buildSet { if (projectionSha != null) add("projection_sha256"); if (profileSha != null) addAll(EXTERNAL_LINKAGE_KEYS) })
        require(profile.str("format") == "gboard-version-bindings.v1") { "profile.format must be gboard-version-bindings.v1" }
        val targetVersion = profile.str("target_version").also { require(VERSION.matches(it)) { "profile.target_version must be a dotted version" } }
        val profileVersion = profile.str("profile_version").also { require(VERSION.matches(it)) { "profile.profile_version must be semantic version" } }
        val bindingObj = profile.obj("bindings", "profile")
        val missing = requirements.keys - bindingObj.keySet(); val unexpected = bindingObj.keySet() - requirements.keys
        require(missing.isEmpty() && unexpected.isEmpty()) { "profile.bindings must exactly match the product catalog; missing=${missing.sorted()}, unexpected=${unexpected.sorted()}" }
        val bindings = bindingObj.entrySet().sortedBy { it.key }; val seenNames = mutableSetOf<String>()
        bindings.forEach { (name, value) ->
            require(BINDING_NAME.matches(name)) { "bindings.$name must use snake_case" }
            require(seenNames.add(name.toCamelCase())) { "bindings.$name collides after Kotlin name mapping" }
            val b = try { value.asJsonObject } catch (e: RuntimeException) { throw IllegalArgumentException("bindings.$name must be a JSON object", e) }
            validateBinding(name, b)
            require(requirements.bindingKinds[name] == b.str("kind")) { "bindings.$name kind must match catalog binding contract ${requirements.bindingKinds[name]}" }
        }
        val resolvedTypes = resolveTypeBindings(bindings)
        val canonicalSource = buildString {
            append(profile.str("format")).append('\n').append(targetVersion).append('\n').append(profileVersion)
            listOfNotNull(projectionSha, profileSha, portBundleSha).forEach { append('\n').append(it) }
            bindings.forEach { (name, value) ->
                val b = value.asJsonObject; val kind = b.str("kind")
                append('\n').append(name).append('|').append(kind)
                if (kind != "type") append('|').append(b.str("class_type"))
                when (kind) {
                    "method" -> append('|').append(b.str("method_name")).append('|').append(b.getAsJsonArray("parameter_types").joinToString(",") { it.asString }).append('|').append(b.str("return_type"))
                    "field" -> append('|').append(b.str("field_name")).append('|').append(b.str("field_type"))
                    "type" -> b.getAsJsonObject("source").let { s ->
                        append('|').append(s.str("binding")).append('|').append(s.str("component")); if (s.has("index")) append('|').append(s.get("index").asInt)
                    }
                }
                append('|').append(b.get("confidence").asBigDecimal.stripTrailingZeros().toPlainString())
            }
            append('\n')
        }
        val sourceSha256 = canonicalSource.sha256Hex()
        val kotlinSource = renderProjection(targetVersion, profileVersion, projectionSha, sourceSha256, bindings.map { (k, v) -> k to v.asJsonObject }, requirements.bindingKinds, resolvedTypes)
        return VerifiedProjection(targetVersion, profileVersion, projectionSha, profileSha, portBundleSha, sourceSha256, kotlinSource)
    }

    private fun renderProjection(
        targetVersion: String, profileVersion: String, projectionSha256: String?, sourceSha256: String,
        bindings: List<Pair<String, JsonObject>>, bindingKinds: Map<String, String>, resolvedTypes: Map<String, String>,
    ): String = buildString {
        append("package dev.jason.gboardpatches.patches.gboard.shared.generated\n\n")
        append("import dev.jason.gboardpatches.patches.gboard.shared.GboardFieldTarget\n")
        append("import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget\n")
        append("import dev.jason.gboardpatches.patches.gboard.shared.GboardTypeTarget\n\n")
        append("internal object GboardVersionBindings {\n")
        append("    const val targetVersion = ").append(targetVersion.kotlinLiteral()).append("\n")
        append("    const val profileVersion = ").append(profileVersion.kotlinLiteral()).append("\n")
        projectionSha256?.let { append("    const val projectionSha256 = ").append(it.kotlinLiteral()).append("\n") }
        append("    const val sourceSha256 = ").append(sourceSha256.kotlinLiteral()).append("\n")
        val byName = bindings.toMap()
        bindingKinds.forEach { (name, expectedKind) ->
            val b = byName[name]
            if (b == null) {
                val typeName = when (expectedKind) { "method" -> "GboardMethodTarget"; "field" -> "GboardFieldTarget"; "type" -> "GboardTypeTarget"; else -> error("Validated binding contract kind") }
                append("\n    val `").append(name.toCamelCase()).append("`: ").append(typeName)
                append("\n        get() = error(").append("Binding $name is unavailable for this admitted target".kotlinLiteral()).append(")\n")
                return@forEach
            }
            append("\n    val `").append(name.toCamelCase()).append("` = ")
            when (val kind = b.str("kind")) {
                "method" -> {
                    val params = b.getAsJsonArray("parameter_types").map { it.asString }
                    append("GboardMethodTarget(\n")
                    append("        classType = ").append(b.str("class_type").kotlinLiteral()).append(",\n")
                    append("        name = ").append(b.str("method_name").kotlinLiteral()).append(",\n")
                    append("        parameterTypes = ").append(if (params.isEmpty()) "emptyList()" else "listOf(${params.joinToString(", ") { it.kotlinLiteral() }})").append(",\n")
                    append("        returnType = ").append(b.str("return_type").kotlinLiteral()).append(",\n    )\n")
                }
                "field" -> {
                    append("GboardFieldTarget(\n")
                    append("        classType = ").append(b.str("class_type").kotlinLiteral()).append(",\n")
                    append("        name = ").append(b.str("field_name").kotlinLiteral()).append(",\n")
                    append("        type = ").append(b.str("field_type").kotlinLiteral()).append(",\n    )\n")
                }
                "type" -> append("GboardTypeTarget(").append(resolvedTypes.getValue(name).kotlinLiteral()).append(")\n")
                else -> error("Unexpected kind $kind")
            }
        }
        append("}\n")
    }

    private fun validateBinding(name: String, b: JsonObject) {
        val path = "bindings.$name"; val kind = b.strReq("kind", path)
        b.requireKeys(path, when (kind) {
            "method" -> METHOD_KEYS; "field" -> FIELD_KEYS; "type" -> TYPE_KEYS
            else -> throw IllegalArgumentException("$path.kind must be method, field, or type")
        })
        if (kind != "type") require(CLASS_DESCRIPTOR.matches(b.strReq("class_type", path))) { "$path.class_type must be an object descriptor" }
        val conf = b.get("confidence")
        require(conf != null && conf.isJsonPrimitive && conf.asJsonPrimitive.isNumber) { "$path.confidence must be numeric" }
        require(conf.asDouble.isFinite() && conf.asDouble in 0.0..1.0) { "$path.confidence must be in [0,1]" }
        when (kind) {
            "method" -> {
                require(MEMBER_NAME.matches(b.strReq("method_name", path))) { "$path.method_name must be a valid dex member name" }
                val params = b.get("parameter_types"); require(params != null && params.isJsonArray) { "$path.parameter_types must be an array" }
                params.asJsonArray.forEachIndexed { idx, v ->
                    require(v.isJsonPrimitive && v.asJsonPrimitive.isString) { "$path.parameter_types[$idx] must be a string" }
                    require(TYPE_DESCRIPTOR.matches(v.asString) && v.asString != "V") { "$path.parameter_types[$idx] must be a non-void type descriptor" }
                }
                require(TYPE_DESCRIPTOR.matches(b.strReq("return_type", path))) { "$path.return_type must be a type descriptor" }
            }
            "field" -> {
                require(MEMBER_NAME.matches(b.strReq("field_name", path))) { "$path.field_name must be a valid dex member name" }
                val t = b.strReq("field_type", path)
                require(TYPE_DESCRIPTOR.matches(t) && t != "V") { "$path.field_type must be a non-void type descriptor" }
            }
            "type" -> {
                val src = b.obj("source", path); val comp = src.strReq("component", "$path.source")
                src.requireKeys("$path.source", if (comp == "parameter") setOf("binding", "component", "index") else setOf("binding", "component"))
                src.strReq("binding", "$path.source")
                require(comp in TYPE_SOURCE_COMPONENTS) { "$path.source.component must be owner, parameter, return, or field_type" }
                if (comp == "parameter") {
                    val idx = src.get("index")
                    require(idx != null && idx.isJsonPrimitive && idx.asJsonPrimitive.isNumber && idx.asDouble % 1.0 == 0.0 && idx.asInt >= 0) {
                        "$path.source.index must be a non-negative integer"
                    }
                }
            }
        }
    }

    private fun resolveTypeBindings(bindings: List<Map.Entry<String, JsonElement>>): Map<String, String> {
        val byName = bindings.associate { (k, v) -> k to v.asJsonObject }
        return bindings.mapNotNull { (name, value) ->
            val b = value.asJsonObject; if (b.str("kind") != "type") return@mapNotNull null
            val src = b.getAsJsonObject("source"); val srcName = src.str("binding")
            val ref = byName[srcName] ?: throw IllegalArgumentException("bindings.$name.source.binding references missing $srcName")
            val refKind = ref.str("kind")
            val descriptor = when (src.str("component")) {
                "owner" -> { require(refKind == "method" || refKind == "field") { "bindings.$name owner source must reference a method or field" }; ref.str("class_type") }
                "parameter" -> {
                    require(refKind == "method") { "bindings.$name parameter source must reference a method" }
                    val idx = src.get("index").asInt; val params = ref.getAsJsonArray("parameter_types")
                    require(idx < params.size()) { "bindings.$name source parameter index $idx is out of range" }; params[idx].asString
                }
                "return" -> { require(refKind == "method") { "bindings.$name return source must reference a method" }; ref.str("return_type") }
                "field_type" -> { require(refKind == "field") { "bindings.$name field_type source must reference a field" }; ref.str("field_type") }
                else -> error("Validated type source component")
            }
            require(descriptor != "V") { "bindings.$name resolves to void" }
            name to descriptor
        }.toMap()
    }

    private fun JsonObject.str(name: String) = get(name).asString
    private fun JsonObject.optSha256(name: String) = get(name)?.let { v ->
        require(v.isJsonPrimitive && v.asJsonPrimitive.isString) { "profile.$name must be a string" }
        v.asString.also { require(SHA256.matches(it)) { "profile.$name must be a lowercase SHA-256" } }
    }
    private fun JsonObject.requireKeys(path: String, expected: Set<String>) = require(keySet() == expected) { "$path properties must be exactly ${expected.sorted()}" }
    private fun JsonObject.strReq(name: String, path: String) = get(name).let { v -> require(v != null && v.isJsonPrimitive && v.asJsonPrimitive.isString) { "$path.$name must be a string" }; v.asString }
    private fun JsonObject.obj(name: String, path: String) = get(name).let { v -> require(v != null && v.isJsonObject) { "$path.$name must be a JSON object" }; v.asJsonObject }
    private fun String.toCamelCase() = split('_').let { w -> w.first() + w.drop(1).joinToString("") { it.replaceFirstChar(Char::uppercaseChar) } }

    private val VERSION = Regex("[0-9]+(?:\\.[0-9]+){2}")
    private val SHA256 = Regex("[0-9a-f]{64}")
    private val MEMBER_NAME = Regex("(?:<init>|<clinit>|[A-Za-z_$][A-Za-z0-9_$]*)")
    private val CLASS_DESCRIPTOR = Regex("L[^.;\\[]+(?:/[^.;\\[]+)*;")
    private val TYPE_DESCRIPTOR = Regex("(?:[VZBSCIJFD]|L[^.;\\[]+(?:/[^.;\\[]+)*;|\\[+(?:[ZBSCIJFD]|L[^.;\\[]+(?:/[^.;\\[]+)*;))")
    private val METHOD_KEYS = setOf("kind", "class_type", "method_name", "parameter_types", "return_type", "confidence")
    private val FIELD_KEYS = setOf("kind", "class_type", "field_name", "field_type", "confidence")
    private val TYPE_KEYS = setOf("kind", "source", "confidence")
    private val TYPE_SOURCE_COMPONENTS = setOf("owner", "parameter", "return", "field_type")
    private val PROFILE_KEYS = setOf("format", "target_version", "profile_version", "bindings")
    private val EXTERNAL_LINKAGE_KEYS = setOf("profile_sha256", "port_bundle_sha256")
}

private val BINDING_NAME = Regex("[a-z][a-z0-9]*(?:_[a-z0-9]+)*")
private val BINDING_KINDS = setOf("method", "field", "type")
