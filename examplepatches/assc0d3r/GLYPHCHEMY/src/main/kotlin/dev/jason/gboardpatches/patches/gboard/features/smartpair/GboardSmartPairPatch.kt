package dev.jason.gboardpatches.patches.gboard.features.smartpair

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.custom.gboardpatches.patches.shared.commitFunnel
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.features.toolbar.gboardImeServiceCapturePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.isPatchOwned
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_1

private const val INPUT_CONNECTION = "Landroid/view/inputmethod/InputConnection;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val HELPER_CLASS =
    "Ldev/jason/gboardpatches/extension/smartpair/GboardSmartPairRuntime;"

internal const val SMART_PAIR_FEATURE_MARKER = "dev.jason.gboardpatches.feature.smart_pair"

/**
 * Smart Pair Auto-Close & Wrap Selection.
 *
 * <p>The hooks sit on the two wrappers every routed edit already goes through: the commit funnel
 * `InputConnectionUtil.f(InputConnection, CharSequence, int)` and its delete sibling
 * `g(InputConnection, int, int)`. Both are resolved by body, not by a hardcoded obfuscated name:
 * the commit funnel comes from the shared `commitFunnel` helper, and the delete funnel is the one
 * method with that signature whose body invokes `InputConnection.deleteSurroundingText(int, int)`.
 * On 18.8.1 those are `Laerl;->f` and `Laerl;->g`.</p>
 *
 * <p>Hooking the InputConnection wrappers rather than Gboard's soft-key definitions keeps the
 * feature alive across key-event refactors. The runtime does the edit itself and answers whether
 * the stock body should be skipped, so the stock commit/delete still runs for every other key.</p>
 */
internal val gboardSmartPairFeatureMarkerPatch = resourcePatch(
    description = "Mark the independently selected Smart Pair feature.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { applyFeatureMarker(SMART_PAIR_FEATURE_MARKER) }
}

internal val gboardSmartPairBytecodePatch = bytecodePatch(
    description = "Observe Gboard's commit and delete funnels for Smart Pair.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        val commit = commitFunnel { mutableClassDefByOrNull(it) }
        if (!commit.callsRuntime("beforeCommit")) {
            commit.requireSpareLocal()
            val registers = commit.hookRegisters()
            commit.addInstructions(
                0,
                """
                    invoke-static {${registers[0]}, ${registers[1]}, ${registers[2]}}, $HELPER_CLASS->beforeCommit($INPUT_CONNECTION${CHAR_SEQUENCE}I)Z
                    move-result v0
                    if-eqz v0, :smartpair_commit_continue
                    return-void
                    :smartpair_commit_continue
                """.trimIndent(),
            )
        }
        check(commit.callsRuntime("beforeCommit")) {
            "Gboard Smart Pair commit hook was not installed."
        }

        val delete = resolveDeleteFunnel()
        if (!delete.callsRuntime("beforeDelete")) {
            delete.requireSpareLocal()
            val registers = delete.hookRegisters()
            delete.addInstructions(
                0,
                """
                    invoke-static {${registers[0]}, ${registers[1]}, ${registers[2]}}, $HELPER_CLASS->beforeDelete(${INPUT_CONNECTION}II)Z
                    move-result v0
                    if-eqz v0, :smartpair_delete_continue
                    return-void
                    :smartpair_delete_continue
                """.trimIndent(),
            )
        }
        check(delete.callsRuntime("beforeDelete")) {
            "Gboard Smart Pair delete hook was not installed."
        }
    }
}

@Suppress("unused")
val gboardSmartPairPatch = bytecodePatch(
    name = "Smart Pair Auto-Close & Wrap Selection",
    description = "Typing (, [, {, \", or ` wraps the selected text or inserts the matching pair " +
        "and places the cursor between them; backspacing between an empty pair deletes both " +
        "characters.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_1())
    // The runtime reads the live editor's EditorInfo through ImeService to leave password fields
    // alone; without the capture patch the service is null and that check would be skipped, so the
    // dependency is declared rather than assumed. It is its own call so the ImeService gate can
    // see it.
    dependsOn(gboardImeServiceCapturePatch)
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSmartPairFeatureMarkerPatch,
        gboardSmartPairBytecodePatch,
    )
}

/**
 * The one method that forwards a two-length surrounding delete to the editor. Matching on the
 * body keeps this working if 18.8.1 renames the class; a build with no such wrapper aborts the
 * patch instead of installing a hook that never runs.
 */
private fun BytecodePatchContext.resolveDeleteFunnel(): MutableMethod {
    val candidates = mutableListOf<String>()
    classDefForEach { classDef ->
        if (isPatchOwned(classDef.type)) {
            return@classDefForEach
        }
        if (classDef.methods.any { method -> method.isDeleteFunnel() }) {
            candidates += classDef.type
        }
    }
    check(candidates.size == 1) {
        "Expected exactly one Gboard delete funnel, found $candidates."
    }
    return mutableClass(candidates.single()).methods.single { method -> method.isDeleteFunnel() }
}

private fun Method.isDeleteFunnel(): Boolean {
    if (returnType != "V") {
        return false
    }
    if (parameterTypes.map { it.toString() } != listOf(INPUT_CONNECTION, "I", "I")) {
        return false
    }
    return implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null &&
            reference.definingClass == INPUT_CONNECTION &&
            reference.name == "deleteSurroundingText" &&
            reference.parameterTypes.map { it.toString() } == listOf("I", "I")
    } == true
}

/**
 * The registers the funnel's own signature assigns to its parameters. A static method starts at
 * `p0`; an instance method spends `p0` on the receiver first.
 */
private fun MutableMethod.hookRegisters(): List<String> {
    val isStatic = accessFlags and AccessFlags.STATIC.value != 0
    val base = if (isStatic) 0 else 1
    return parameterTypes.indices.map { index -> "p" + (index + base) }
}

/**
 * `v0` is a local only when the method has more registers than parameters. Parameters occupy the
 * highest registers, so a method with no spare local would have `v0` aliasing one of them; refuse
 * loudly instead of clobbering the InputConnection the stock body still needs.
 */
private fun MutableMethod.requireSpareLocal() {
    val implementation = implementation
        ?: error("Gboard Smart Pair hook target $definingClass->$name has no body.")
    val isStatic = accessFlags and AccessFlags.STATIC.value != 0
    val parameterCount = parameterTypes.size + if (isStatic) 0 else 1
    check(implementation.registerCount > parameterCount) {
        "Gboard Smart Pair hook target $definingClass->$name keeps no local register " +
            "(registers=${implementation.registerCount}, parameters=$parameterCount)."
    }
}

private fun MutableMethod.callsRuntime(name: String): Boolean =
    instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == HELPER_CLASS && reference.name == name
    }

