package app.bigyank.patches.shealth

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Stub OOBE Knox/root gates and obfuscated root-file checks by scanning dex content.
 *
 * Samsung Health renames classes like `home/oobe2/util/h` per build (`idc`, `h4d`, etc.).
 * Root helpers embed the stable Kotlin string `$this$isRooted`. Matches SamsungAppsPatcher's
 * `apply_shealth_knox_bypass.py`.
 */
internal fun stubOobeKnoxGates() = stubMatches(
    classGate = { true },
    match = { classDef, method ->
        when {
            isKnoxPopupLauncher(method) -> StubReturn.VOID
            isHomeAppCloseRootCheck(classDef, method) -> StubReturn.ZERO
            isKnoxHandlerViewModelKnoxFlagGetter(classDef, method) -> StubReturn.ZERO
            isKnoxHandlerViewModelKnoxFlagSetter(classDef, method) -> StubReturn.VOID
            isRootedFileCheck(method) -> StubReturn.ZERO
            else -> null
        }
    },
)

private fun isKnoxPopupLauncher(method: Method): Boolean {
    if (method.returnType != "V") return false
    if (!method.parameterTypes.any { it == "Landroid/app/Activity;" }) return false

    val strings = method.stringConstants()
    val hasKnoxError = strings.any {
        "OOBE_ERROR_KNOX" in it || "DP_DISCONNECTED_EXCEPTION" in it
    }
    if (!hasKnoxError || "extra_error_code" !in strings) return false

    return method.referencesType("HomeAppCloseActivity")
}

private fun isHomeAppCloseRootCheck(classDef: ClassDef, method: Method): Boolean {
    if (!classDef.type.contains("HomeAppCloseActivity")) return false
    if (method.returnType != "Z" || method.parameterTypes.isNotEmpty()) return false
    if (!AccessFlags.PRIVATE.isSet(method.accessFlags)) return false
    return method.referencesMethod("KnoxControl", "checkWarrantyBit")
}

private fun isKnoxHandlerViewModelKnoxFlagGetter(classDef: ClassDef, method: Method): Boolean {
    if (!classDef.type.contains("KnoxHandlerViewModel")) return false
    if (method.returnType != "Z" || method.parameterTypes.isNotEmpty()) return false
    if (AccessFlags.STATIC.isSet(method.accessFlags)) return false
    return method.usesOpcode(Opcode.IGET_BOOLEAN)
}

private fun isKnoxHandlerViewModelKnoxFlagSetter(classDef: ClassDef, method: Method): Boolean {
    if (!classDef.type.contains("KnoxHandlerViewModel")) return false
    if (method.returnType != "V" || method.parameterTypes != listOf("Z")) return false
    if (AccessFlags.STATIC.isSet(method.accessFlags)) return false
    return method.usesOpcode(Opcode.IPUT_BOOLEAN)
}

private fun isRootedFileCheck(method: Method): Boolean {
    if (method.returnType != "Z" || method.parameterTypes != listOf("Ljava/io/File;")) return false
    if (!AccessFlags.STATIC.isSet(method.accessFlags)) return false
    return method.stringConstants().any { "${'$'}this${'$'}isRooted" in it }
}
