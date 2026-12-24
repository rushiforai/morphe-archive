package dev.rea.morphe.patches.common

internal enum class ValidationPhase {
    ADMISSION, TRUST, SELECTION, GRAPH_OWNERSHIP, STRUCTURAL_DECODING, RESOLUTION,
    CONFLICTS, ALLOCATION, OUTPUT_VALIDATION,
}

internal enum class DiagnosticCode {
    UNSUPPORTED_SCHEMA, UNKNOWN_FIELD, INVALID_VALUE, UNSUPPORTED_FORM, INVALID_ARTIFACT,
    UNSUPPORTED_FORMAT, METHOD_NOT_FOUND, METHOD_AMBIGUOUS, TEMPLATE_NOT_FOUND, TEMPLATE_MISMATCH,
    SITE_AMBIGUOUS, ORIGINAL_MISMATCH, OVERLAP_CONFLICT, SHARED_CODE_ITEM, ADMISSION_EXCEEDED, TRUST_REQUIRED,
    TRUST_CONFLICT, SIGNER_UNLISTED, SELECTION_DUPLICATE, SELECTION_NONE, SELECTION_UNVERIFIED,
    JOB_DUPLICATE, UNSUPPORTED_PLATFORM, ARTIFACT_NOT_FOUND, SYMBOL_NOT_FOUND, SYMBOL_AMBIGUOUS,
    SYMBOL_UNSUPPORTED, SYMBOL_NOT_EXECUTABLE,
}

internal data class PatchDiagnostic(
    val phase: ValidationPhase,
    val code: DiagnosticCode,
    val node: String? = null,
    val targetId: String? = null,
    val siteId: String? = null,
    val detail: String? = null,
) {
    fun render(): String = buildString {
        append("$phase/$code")
        for ((label, value) in listOf("node" to node, "targetId" to targetId, "siteId" to siteId)) {
            if (value != null) {
                append(" $label=")
                append(diagnosticId(value))
            }
        }
        if (detail in fixedDetails) append(" $detail")
    }

    private companion object {
        val fixedDetails = setOf(
            "portable target requires decoder", "pin-only fields under portable mode",
            "portable site under pinned mode", "portable native under pinned mode",
            "schemaVersion", "packageName", "signerPolicyId", "mode", "knownVersions", "dex",
            "native",
            "entry", "targets", "id", "key", "owner", "name", "prototype", "classDescriptor",
            "methodName", "codeUnits", "registers", "instructionsSize", "registersSize", "sites",
            "site", "relativeOffset", "originalHex", "replacementHex", "certificateSha1ByteOffset",
            "form", "symbol", "original", "replacement", "encoding",
            "invalid DEX header", "data", "link", "map_list", "string_ids", "type_ids", "proto_ids",
            "field_ids", "method_ids", "class_defs", "superclass", "source file", "class field count",
            "class method count", "class_data", "field_id", "field owner", "field type", "field name",
            "method_id", "method owner", "code_item", "instructions", "type_id", "proto_id", "proto shorty",
            "type_list", "type_list entries", "type_list entry", "string_id", "string_data", "MUTF-8",
            "MUTF-8 continuation", "MUTF-8 overlong sequence", "MUTF-8 lead byte", "MUTF-8 terminator",
            "uleb128", "uleb128 overflow", "code item has multiple method owners",
            "method header mismatch", "certificateSha1", "certificate reference",
            "signer policy", "verified snapshot required", "conflicting signer evidence",
            "unexpected signer set", "spec registration", "spec ownership", "selected spec mismatch",
            "no matching spec", "unverified version", "admission budget", "input bytes",
            "staged bytes", "work bytes", "elf plan failed", "output length mismatch",
            "invalid ELF header", "invalid ELF layout", "ELF site offset",
            "ELF original bytes mismatch", "overlapping ELF writes",
            "ELF write intersects reserved bytes", "no eligible CRC slot",
            "ELF CRC restoration failed", "ELF output validation failed",
            "ELF symbol not executable",
            "dynamic symbol table", "dynamic string table", "return immediate form",
            "patch plan failed", "output validation failed", "bounded read", "expanded payload",
            "entry read failed", "entry size mismatch",
        )
    }
}

private val canonicalId = Regex("(?:[A-Za-z0-9_][A-Za-z0-9_./:-]{0,127}|@[0-9a-f]+:[0-9]+)")
private val hexMaterial = Regex("[0-9A-Fa-f]{32,}")

internal fun diagnosticId(value: String): String =
    value.takeIf {
        canonicalId.matches(it) && !hexMaterial.containsMatchIn(it) &&
            !hexMaterial.matches(it.filterNot { char -> char in ":- _" })
    } ?: "[redacted]"

internal class PatchDiagnosticException(diagnostic: PatchDiagnostic) :
    IllegalArgumentException(diagnostic.render()) {
    val diagnostic: PatchDiagnostic = diagnostic.copy(
        node = diagnostic.node?.let(::diagnosticId),
        targetId = diagnostic.targetId?.let(::diagnosticId),
        siteId = diagnostic.siteId?.let(::diagnosticId),
    )
}

internal fun failDiagnostic(
    phase: ValidationPhase,
    code: DiagnosticCode,
    node: String? = null,
    targetId: String? = null,
    siteId: String? = null,
    detail: String? = null,
): Nothing = throw PatchDiagnosticException(PatchDiagnostic(phase, code, node, targetId, siteId, detail))
