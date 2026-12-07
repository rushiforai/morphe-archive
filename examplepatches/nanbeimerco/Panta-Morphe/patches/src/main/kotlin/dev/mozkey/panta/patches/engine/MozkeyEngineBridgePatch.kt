package dev.mozkey.panta.patches.engine

import com.akshaykadam.pixelboard.patches.gboard.shared.isMethodReference
import com.akshaykadam.pixelboard.patches.gboard.shared.mutableClass
import com.akshaykadam.pixelboard.patches.shared.BytecodePatchContext
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.MutableMethod
import com.akshaykadam.pixelboard.patches.shared.addInstruction
import com.akshaykadam.pixelboard.patches.shared.bytecodePatch
import dev.mozkey.panta.patches.extension.pantaExtensionCarrierPatch

internal const val MOZC_JNI_CLASS = "Lcom/google/android/apps/inputmethod/libs/mozc/session/MozcJni;"
internal const val MOZKEY_BRIDGE_CLASS = "Ldev/mozkey/bridge/MozkeyBridge;"
private const val MOZKEY_BIND_REF = "$MOZKEY_BRIDGE_CLASS->bind()V"

internal val mozkeyEngineBridgePatch = bytecodePatch(
    description = "Bind Mozkey native engine before Gboard's MozcJni initializes.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(pantaExtensionCarrierPatch)

    execute {
        val mozcJni = mutableClass(MOZC_JNI_CLASS)
        val loader = findMozcJniLoaderMethod(mozcJni.methods)
            ?: error("Could not locate MozcJni native loader method in $MOZC_JNI_CLASS")
        val instructions = loader.implementation?.instructions
            ?: error("MozcJni loader method has no implementation")
        if (instructions.any { it.isMethodReference(MOZKEY_BIND_REF) }) {
            return@execute
        }
        loader.addInstruction(0, "invoke-static {}, $MOZKEY_BIND_REF")
    }
}

internal fun findMozcJniLoaderMethod(methods: Iterable<MutableMethod>): MutableMethod? {
    val twoStringBoolean = methods.filter { method ->
        method.returnType == "Z" &&
            method.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
            method.implementation != null
    }
    if (twoStringBoolean.size == 1) return twoStringBoolean.single()
    return twoStringBoolean.firstOrNull { it.name == "a" }
        ?: methods.firstOrNull { method ->
            method.name == "a" &&
                method.returnType == "Z" &&
                method.parameterTypes.size == 2 &&
                method.implementation != null
        }
}

internal fun BytecodePatchContext.findMethodInHierarchy(
    startClassType: String,
    methodName: String,
    parameterTypes: List<String>,
    returnType: String,
): MutableMethod {
    var currentType: String? = startClassType
    val visited = mutableSetOf<String>()
    while (currentType != null && visited.add(currentType)) {
        if (currentType == "Ljava/lang/Object;" ||
            currentType == "Landroid/inputmethodservice/InputMethodService;"
        ) {
            break
        }
        val cls = mutableClassDefByOrNull(currentType) ?: break
        val match = cls.methods.firstOrNull { method ->
            method.name == methodName &&
                method.parameterTypes.toList() == parameterTypes &&
                method.returnType == returnType &&
                method.implementation != null
        }
        if (match != null) {
            return match
        }
        currentType = cls.superclass
    }
    error(
        "Could not locate $methodName(${parameterTypes.joinToString("")})$returnType " +
            "in superclass hierarchy of $startClassType"
    )
}
