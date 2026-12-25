package app.template.patches.shared.patching

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/** Fail closed when irreversible options on an existing patch cannot be established. */
internal fun BytecodePatchContext.checkOptionMarker(
    owner: String,
    prefix: String,
    options: List<Boolean?>,
    pristine: Boolean,
    textOption: String? = null,
): String? {
    val textHash = textOption?.let { text ->
        java.security.MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }.orEmpty()
    val expected = prefix + options.joinToString("") { if (it == true) "1" else "0" } + textHash
    val original = classDefByOrNull(owner) ?: error("Option guard anchor missing; patch the verified stock APK instead.")
    val markers = original.methods.filter { it.name.startsWith(prefix) }.map { it.name }.toList()
    if (markers.isNotEmpty()) {
        check(!pristine && markers == listOf(expected)) {
            "Existing ads patch has different or incomplete options; patch the verified stock APK instead."
        }
        return null
    }
    check(pristine) {
        "Existing ads patch has unknown options (older or incomplete patch); patch the verified stock APK instead."
    }
    return expected
}

/** Add only after the bytecode patch has completed successfully. */
internal fun BytecodePatchContext.addOptionMarker(owner: String, expected: String?) {
    if (expected == null) return
    @Suppress("UNCHECKED_CAST")
    val methods = (mutableClassDefBy(owner) as ClassDef).methods as MutableSet<MutableMethod>
    val marker = ImmutableMethod(owner, expected, emptyList(), "V", 0x9, emptySet(), emptySet(), MutableMethodImplementation(0)).toMutable()
    marker.addInstructions(0, "return-void")
    check(methods.add(marker)) { "Could not add the ads option marker." }
}
