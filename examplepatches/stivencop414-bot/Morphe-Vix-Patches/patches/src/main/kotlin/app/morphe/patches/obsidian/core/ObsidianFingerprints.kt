package app.morphe.patches.obsidian.core

import app.morphe.patcher.Fingerprint
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val OBSIDIAN_MAIN_ACTIVITY = "Lmd/obsidian/MainActivity;"
internal const val PATCHLAB_OBSIDIAN_RUNTIME = "Lapp/patchlab/obsidian/PatchLabRuntime;"

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = OBSIDIAN_MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MainActivityInterceptRequestFingerprint : Fingerprint(
    name = "shouldInterceptRequest",
    returnType = "Landroid/webkit/WebResourceResponse;",
    parameters = listOf("Landroid/webkit/WebView;", "Landroid/webkit/WebResourceRequest;"),
    strings = listOf("Content-Security-Policy", "sandbox"),
    custom = { _, classDef ->
        // Matches both Obsidian 1.15.1 (Lmd/obsidian/MainActivity$a;, where "/_capacitor_file_" lives in a helper method)
        // and R8-repackaged 1.16.2+ (e.g. Lwe/b; extending Lcom/getcapacitor/p;, where it is inlined into shouldInterceptRequest).
        (classDef.superclass?.startsWith("Lcom/getcapacitor/") == true ||
            classDef.type.startsWith("Lmd/obsidian/MainActivity")) &&
            classDef.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.CONST_STRING &&
                        (insn as? ReferenceInstruction)?.getReference<StringReference>()?.string == "/_capacitor_file_"
                } == true
            }
    },
)
