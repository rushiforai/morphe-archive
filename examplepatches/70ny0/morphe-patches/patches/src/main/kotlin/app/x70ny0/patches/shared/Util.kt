package app.x70ny0.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

/** Resolves one method by its exact signature. */
internal fun method(definingClass: String, name: String, returnType: String, vararg parameters: String) =
    Fingerprint(
        definingClass = definingClass,
        name = name,
        returnType = returnType,
        parameters = parameters.toList(),
    ).method

/**
 * Resolves the first candidate that exists in the app being patched. A patch shared by apps that
 * use different obfuscated names for the same class resolves whichever one is present: only one
 * app's classes are in any single run, so the others simply do not resolve.
 */
internal fun firstMethod(vararg candidates: () -> MutableMethod): MutableMethod {
    for (candidate in candidates) {
        runCatching { candidate() }.getOrNull()?.let { return it }
    }
    throw PatchException("None of the candidate methods resolved")
}

// The replacement bodies below only use v0, which every one of these methods has (a local, or the
// first parameter register when the method has no locals).

internal fun noOp(definingClass: String, name: String, vararg parameters: String) =
    method(definingClass, name, "V", *parameters).addInstructions(0, "return-void")

internal fun returnFalse(definingClass: String, name: String, vararg parameters: String) =
    method(definingClass, name, "Z", *parameters).addInstructions(0, "const/4 v0, 0x0\nreturn v0")

internal fun returnTrue(definingClass: String, name: String, vararg parameters: String) =
    method(definingClass, name, "Z", *parameters).addInstructions(0, "const/4 v0, 0x1\nreturn v0")

internal fun returnNull(definingClass: String, name: String, returnType: String, vararg parameters: String) =
    method(definingClass, name, returnType, *parameters).addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")

internal fun returnEmptyString(definingClass: String, name: String, vararg parameters: String) =
    method(definingClass, name, "Ljava/lang/String;", *parameters)
        .addInstructions(0, "const-string v0, \"\"\nreturn-object v0")

internal fun Instruction.callsMethod(name: String, definingClass: String? = null): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.name == name && (definingClass == null || reference.definingClass == definingClass)
}

internal fun Instruction.accessesField(definingClass: String, name: String): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return reference.definingClass == definingClass && reference.name == name
}

internal fun Instruction.loadsString(value: String) =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == value

/** Index of the only instruction that matches. Fails when there is none or more than one. */
internal fun MutableMethod.indexOfOnly(what: String, predicate: (Instruction) -> Boolean): Int {
    val indices = instructions.indices.filter { predicate(instructions[it]) }
    if (indices.size != 1) {
        throw PatchException("Expected one '$what' in $definingClass->$name, found ${indices.size}")
    }
    return indices.single()
}

internal fun MutableMethod.indexOfLast(what: String, predicate: (Instruction) -> Boolean): Int {
    val index = instructions.indexOfLast(predicate)
    if (index < 0) throw PatchException("No '$what' in $definingClass->$name")
    return index
}

internal fun MutableMethod.expect(index: Int, what: String, predicate: (Instruction) -> Boolean) {
    if (!predicate(instructions[index])) {
        throw PatchException("Expected '$what' at index $index of $definingClass->$name")
    }
}

/** The instruction a branch at [index] jumps to. */
internal fun MutableMethod.branchTarget(index: Int): Instruction =
    (instructions[index] as BuilderOffsetInstruction).target.location.instruction
        ?: throw PatchException("Branch at index $index of $definingClass->$name has no target")

/**
 * Replaces a React Native bridge method with one that resolves its Promise with null. The Promise
 * is the last parameter.
 */
internal fun resolveNull(definingClass: String, name: String, vararg parameters: String) {
    val register = 1 + parameters.dropLast(1).sumOf { if (it == "D" || it == "J") 2 else 1 }
    method(definingClass, name, "V", *parameters).addInstructions(
        0,
        """
            const/4 v0, 0x0
            invoke-interface { p$register, v0 }, $PROMISE->resolve(Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )
}

internal const val PROMISE = "Lcom/facebook/react/bridge/Promise;"

private val MANIFEST_ENTRY_TAGS = listOf(
    "uses-permission", "meta-data", "property", "activity", "activity-alias", "service", "receiver", "provider",
)

/**
 * Removes every manifest entry (permission, meta-data, property or component) with one of the
 * given names, adds the given boolean meta-data to the application, and replaces the
 * application class when [applicationName] is given.
 */
internal fun manifestPatch(
    remove: Set<String>,
    addMetaData: Map<String, Boolean> = emptyMap(),
    applicationName: String? = null,
) = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val found = mutableSetOf<String>()
            MANIFEST_ENTRY_TAGS.forEach { tag ->
                val nodes = document.getElementsByTagName(tag)
                (0 until nodes.length).map { nodes.item(it) as Element }.forEach { element ->
                    val name = element.getAttribute("android:name")
                    if (name in remove) {
                        // A parent may already be gone, with this entry inside it.
                        element.parentNode?.removeChild(element)
                        found += name
                    }
                }
            }
            val missing = remove - found
            if (missing.isNotEmpty()) throw PatchException("Not in the manifest: $missing")

            val application = document.getElementsByTagName("application").item(0) as Element
            if (applicationName != null) {
                application.setAttribute("android:name", applicationName)
            }
            addMetaData.forEach { (name, value) ->
                val metaData = document.createElement("meta-data")
                metaData.setAttribute("android:name", name)
                metaData.setAttribute("android:value", value.toString())
                application.appendChild(metaData)
            }
        }
    }
}
