package app.template.patches.fotmob.models

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val FOTMOB_MODELS = "Lapp/template/extension/fotmob/FotMobModels;"

/** FotMobModels' stubs: each returns "key=name;key=name" once a patch rewrote it, else "". */
internal const val SPOILER_NAMES_STUB = "spoilerNames"
internal const val FILTER_NAMES_STUB = "filterNames"
internal const val COPY_NAMES_STUB = "copyNames"
internal const val STATISTICS_NAMES_STUB = "statisticsNames"

internal fun BytecodePatchContext.modelSource() = ModelSource(
    classOrNull = { classDefByOrNull(it) },
    eachClass = { action -> classDefForEach { action(it) } },
)

/**
 * Rewrites FotMobModels.[stub] to return [names] (the extension reads them with FotMobModels.name).
 * Run before the patch edits anything it resolved from, and only with a complete map.
 */
internal fun BytecodePatchContext.writeModelNames(stub: String, names: ResolvedNames) {
    if (names.isEmpty()) throw PatchException("$stub: no model field resolved")
    val encoded = names.entries.joinToString(";") { "${it.key}=${it.value}" }
    if (!encoded.all { it.isLetterOrDigit() || it in "._=;$" }) throw PatchException("$stub: unexpected characters in $encoded")
    val method = mutableClassDefBy(FOTMOB_MODELS).methods.singleOrNull {
        it.name == stub && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("$FOTMOB_MODELS->$stub() is gone")
    method.addInstructionsChecked(0, "const-string v0, \"$encoded\"\nreturn-object v0")
}

/** Rewrites the static one-argument reader [stub] of [extension] to run [smali] on its argument (p0, the only register it may use). */
internal fun BytecodePatchContext.writeReader(extension: String, stub: String, smali: String) {
    val method = mutableClassDefBy(extension).methods.singleOrNull {
        it.name == stub && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
    } ?: throw PatchException("$extension->$stub(Object) is gone")
    method.addInstructionsChecked(0, smali)
}

/** [writeReader] that answers [field] of its argument. */
internal fun BytecodePatchContext.writeFieldReader(extension: String, stub: String, field: FieldReference) {
    val kind = when (field.type.first()) {
        'I' -> ""
        'L' -> "-object"
        else -> throw PatchException("$extension->$stub: no reader for a field of type ${field.type}")
    }
    writeReader(
        extension, stub,
        """
            check-cast p0, ${field.definingClass}
            iget$kind p0, p0, ${field.definingClass}->${field.name}:${field.type}
            return$kind p0
        """.trimIndent(),
    )
}
