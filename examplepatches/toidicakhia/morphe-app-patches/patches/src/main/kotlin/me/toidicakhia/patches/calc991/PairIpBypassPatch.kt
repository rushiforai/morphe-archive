package me.toidicakhia.patches.calc991

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import java.util.Base64
import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY

private const val HELPER = "Lme/toidicakhia/extension/calc991/Calc991Helper;"
private const val VM_STRINGS_RESOURCE = "calc991/vm-strings.tsv"

/**
 * A static String field that PairIP's startup VM populated at runtime.
 *
 * [value] is stored base64-encoded because the original values contain tabs,
 * newlines, quotes and non-ASCII text. The resource format is one row per
 * field: `class descriptor<TAB>field name<TAB>base64(value)`.
 */
private data class VmString(
    val type: String,
    val name: String,
    val value: String
)

private fun readVmStrings(): List<VmString> {
    val stream = VmString::class.java.getResourceAsStream("/$VM_STRINGS_RESOURCE")
        ?: error("Missing patch resource $VM_STRINGS_RESOURCE")
    return stream.bufferedReader(Charsets.UTF_8).useLines { lines ->
        lines.filter { it.isNotBlank() }.map { line ->
            val parts = line.split('\t')
            require(parts.size == 3) { "Malformed VM string row: $line" }
            VmString(
                type = parts[0],
                name = parts[1],
                value = String(Base64.getDecoder().decode(parts[2]), Charsets.UTF_8)
            )
        }.toList()
    }
}

/**
 * Bakes the VM-populated strings into their dex fields as initial values.
 * This is what lets the app run without the PairIP startup VM.
 */
private fun BytecodePatchContext.bakeVmStrings() {
    readVmStrings().groupBy { it.type }.forEach { (type, entries) ->
        val mutableClass = mutableClassDefByOrNull(type)
            ?: error("VM string holder not found: $type")
        entries.forEach { vmString ->
            val field = mutableClass.fields.firstOrNull { it.name == vmString.name }
                ?: error("VM string field not found: $type->${vmString.name}")
            field.initialValue = MutableStringEncodedValue(
                ImmutableStringEncodedValue(vmString.value)
            )
        }
    }
}

@Suppress("unused")
val pairIpBypassPatch = bytecodePatch(
    name = "Bypass PairIP",
    description = "Removes the PairIP VM so the repacked app starts without its signature, installer and Play redirect checks.",
    default = true
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)

    extendWith("extensions/extension.mpe")
    // Synthesized by the PairIP VM at runtime and loaded through
    // InMemoryDexClassLoader. The app's reflective lifecycle handles point at
    // these 16 bridge classes, so they must exist in the APK.
    extendWith("calc991/vm-bridge.dex")

    execute {
        // The VM used to decrypt and populate the app's static string fields
        // during startup. Bake those values into the dex instead.
        bakeVmStrings()

        // The native interpreter aborts with SIGSEGV on a re-signed APK, so
        // the VM entry point becomes a no-op. The startup state is restored
        // by the helper calls below; the background call sites discard the
        // null result or tolerate it.
        prependInstructions(PairIpVmInvokeFingerprint, "const/4 v0, 0x0\nreturn-object v0")

        // Skip loading libpairipcore.so: executeVM() above is its only user.
        prependInstructions(PairIpVmStaticInitFingerprint, "return-void")

        prependInstructions(
            PairIpStartupLaunchFingerprint,
            "invoke-static {}, $HELPER->initVmState()V"
        )

        // initVmState() is idempotent and makes sure the reflective handles
        // exist even if StartupLauncher never ran in this process.
        prependInstructions(
            PairIpSignatureCheckFingerprint,
            "invoke-static {}, $HELPER->initVmState()V\nreturn-void"
        )
    }
}
