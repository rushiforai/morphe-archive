package app.glassworks.patches.tidal.artwork

import app.glassworks.patches.shared.argumentRegister
import app.glassworks.patches.shared.insertBeforeKeepingLabels
import app.glassworks.patches.shared.returnEarly
import app.glassworks.patches.tidal.settings.settingsPatch
import app.glassworks.patches.tidal.shared.Constants.COMPATIBILITY_TIDAL
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val HOOK = "Lapp/glassworks/extension/tidal/artist/RoundedArtwork;"
private const val SHAPE_KT = "Landroidx/compose/foundation/shape/RoundedCornerShapeKt;"
private const val SIZE_KT = "Landroidx/compose/foundation/layout/SizeKt;"

/**
 * Compose trace names of TIDAL's artwork composables (track, album, playlist and video covers in
 * lists, grids and cards). The mini player's artwork has its own setting in the navigation bar
 * patch, and circular artwork (artists, avatars) does not use a corner radius.
 */
private val ARTWORK_TRACE = Regex(
    """^com\.(tidal|aspiro)\.[\w.]*?\.(\w*(Artwork|Cover|Image|Thumbnail)\w*)(\.<anonymous>)* \(""",
)
private val EXCLUDED = listOf("appscaffold", "Avatar", "Circle", "Crop", "Initials", "Profile", "Edit", "tv.")

/** Marks the rounded artwork feature as present for the settings page. */
internal object RoundedArtworkFeatureFingerprint : Fingerprint(
    definingClass = "Lapp/glassworks/extension/tidal/settings/Features;",
    name = "roundedArtwork",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val roundedArtworkPatch = bytecodePatch(
    name = "Rounded artwork",
    description = "Gives track, album and playlist covers rounder corners that grow with their size. " +
        "Turn it off in Settings > Glassworks > General.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIDAL)

    dependsOn(settingsPatch)

    extendWith("extensions/tidal.mpe")

    execute {
        RoundedArtworkFeatureFingerprint.method.returnEarly(true)

        // Find the artwork composables: methods with an artwork trace name that create a
        // RoundedCornerShape(radius.dp).
        val targets = mutableListOf<Pair<ClassDef, String>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val implementation = method.implementation ?: return@forEach
                var isArtwork = false
                var hasShape = false
                for (instruction in implementation.instructions) {
                    val reference = (instruction as? ReferenceInstruction)?.reference
                    if (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) {
                        val text = (reference as StringReference).string
                        if (ARTWORK_TRACE.containsMatchIn(text) && EXCLUDED.none { text.contains(it) }) {
                            isArtwork = true
                        }
                    } else if (reference is MethodReference && reference.definingClass == SHAPE_KT &&
                        reference.name == "RoundedCornerShape-0680j_4"
                    ) {
                        hasShape = true
                    }
                }
                if (isArtwork && hasShape) {
                    targets += classDef to method.name + method.parameterTypes.joinToString("", "(", ")") + method.returnType
                }
            }
        }
        if (targets.isEmpty()) throw PatchException("No artwork composables found")

        targets.forEach { (classDef, signature) ->
            val mutableClass = mutableClassDefBy(classDef)
            val method = mutableClass.methods.first {
                it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType == signature
            }
            // Radii first (later in the method than the sizes they follow), then sizes; each
            // insertion goes before its call, so later indices are handled first.
            method.hookFloatCalls({ it.definingClass == SHAPE_KT && it.name == "RoundedCornerShape-0680j_4" }, "radius", 0)
            method.hookFloatCalls({ it.definingClass == SIZE_KT && it.name == "size-3ABfNKs" }, "size", 1)
        }
    }
}

/** Passes the float argument at [argumentIndex] of each call matching [predicate] through [hook]. */
private fun MutableMethod.hookFloatCalls(predicate: (MethodReference) -> Boolean, hook: String, argumentIndex: Int) {
    instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode.name.startsWith("invoke-") &&
            ((instruction as ReferenceInstruction).reference as? MethodReference)?.let(predicate) == true
    }.map { (index, _) -> index }.reversed().forEach { index ->
        val register = argumentRegister(index, argumentIndex)
        insertBeforeKeepingLabels(
            index,
            """
                invoke-static/range { v$register .. v$register }, $HOOK->$hook(F)F
                move-result v$register
            """,
        )
    }
}
