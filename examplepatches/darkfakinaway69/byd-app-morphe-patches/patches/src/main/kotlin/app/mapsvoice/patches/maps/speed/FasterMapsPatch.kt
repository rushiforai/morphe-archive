package app.mapsvoice.patches.maps.speed

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.mapsvoice.patches.settings.addToBydSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// Faster Maps (owner, 2026-12-29). Two things, the runtime side is FasterMaps in the extension:
//
// 1. Lighter map drawing. Maps has two views to draw its map in, and one yes/no answer picks ("GLViewFactory.createGLView"):
//
//     surface = options.useSurfaceView.get()
//     view = if (hardwareAccelerated && !surface) GLTextureView(...) else GLSurfaceView(...)
//
// On cars it takes the TextureView, whose every frame Android's own drawing copies once more. The answer now passes
// through FasterMaps.surface, which says yes unless it is turned off in BYD Settings → Performance.
//
// 2. FasterMaps then also has Android compile Maps, once for each install (no hook of its own: it starts from there).
//
// Not found: the patch does nothing and says why in the log; Maps must still patch.

private const val FASTER_MAPS = "Lapp/mapsvoice/extension/maps/speed/FasterMaps;"
private const val CREATE = "GLViewFactory.createGLView"
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.speed.FasterMapsPatch")

@Suppress("unused")
val fasterMapsPatch = patch(
    name = "Faster Maps",
    description = "Draws the map in a way that needs less of the processor (Settings → BYD Settings → Performance), and " +
        "has Android compile Maps once after each install, so it opens faster. The first starts after an install are slow.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        try {
            hook()
            addToBydSettings(FASTER_MAPS)
        } catch (e: PatchException) {
            logger.warning("Faster Maps left out, Maps draws as before: ${e.message}")
        }
    }
}

private fun hook() {
    val (classDef, found) = mapsMethodsWhere { it.stringRef() == CREATE }.singleOrNull()
        ?: throw PatchException("Expected one method with '$CREATE'")
    val method = mutable(classDef, found)
    val code = method.implementation!!.instructions.toList()
    val text = code.indexOfFirst { it.stringRef() == CREATE }

    // The first view made after the text is the TextureView, right after "if (surface) skip it".
    val made = (text until code.size).firstOrNull { code[it].opcode == Opcode.NEW_INSTANCE && isA(code[it], "Landroid/view/TextureView;") }
        ?: throw PatchException("No TextureView after '$CREATE'")
    val skip = code[made - 1].takeIf { it.opcode == Opcode.IF_NEZ } as? OneRegisterInstruction
        ?: throw PatchException("The TextureView isn't behind a yes/no answer")
    // That answer: the last Boolean unboxed before the text, in the same register.
    val asked = (text downTo 0).firstOrNull { code[it].methodRef()?.let { m -> m.definingClass == "Ljava/lang/Boolean;" && m.name == "booleanValue" } == true }
        ?: throw PatchException("No yes/no answer before '$CREATE'")
    val answer = code[asked + 1].takeIf { it.opcode == Opcode.MOVE_RESULT } as? OneRegisterInstruction
    if (answer == null || answer.registerA != skip.registerA) throw PatchException("Another answer picks the TextureView")

    val v = answer.registerA
    method.addInstructions(
        asked + 2,
        """
            invoke-static/range { v$v .. v$v }, $FASTER_MAPS->surface(Z)Z
            move-result v$v
        """.trimIndent(),
    )
    logger.info("Faster Maps: ${classDef.type}->${found.name}")
}

private fun isA(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction, wanted: String): Boolean {
    val type = ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type ?: return false
    return classDefByOrNull(type)?.superclass == wanted
}
