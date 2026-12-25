package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE_529

private const val MAP_ICONS = "Lio/github/forsigh/waze/extension/audioapps/radars/MapIcons;"
private const val MAP_CONTROLLER = "Lcom/waze/map/b/eg;"
private const val MAP_CONTENT = "Lcom/waze/map/b/be;"

/**
 * The common 5.29 map overlay hooks: the map content funnel, the map controller factory and the
 * visible-area callback. They hand everything to MapIcons, which draws whichever markers are
 * enabled (Radarbot camera icons, OpenStreetMap stop signs, or both). Shared by the Speed cameras
 * and Stop signs rows so selecting either one applies exactly one copy of each hook.
 */
internal val mapOverlayPatch = bytecodePatch(
    name = null,
    description = "Shared map marker hooks for speed cameras and stop signs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE_529)
    dependsOn(forsighSettingsPatch)

    execute {
        val funnel = mutableClassDefBy(MAP_CONTROLLER).methods.singleOrNull { m ->
            m.name == "A" && m.parameterTypes.singleOrNull() == MAP_CONTENT && m.implementation != null
        } ?: throw PatchException("mapOverlayPatch: no map content funnel eg.A(be)")
        // eg.A is a wide method (its parameters sit above v15): range call, then v0 (free at entry) for
        // the check-cast, which the verifier needs before the body calls be's methods on p1.
        funnel.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $MAP_ICONS->enhance(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $MAP_CONTENT
                move-object/from16 p1, v0
            """.trimIndent(),
        )

        val factory = mutableClassDefBy("Lcom/waze/map/b/ec;").methods.singleOrNull { m ->
            m.name == "a" && m.returnType == "Lcom/waze/map/b/dy;" && m.parameterTypes.size == 2 && m.implementation != null
        } ?: throw PatchException("mapOverlayPatch: no map factory ec.a")
        val instructions = factory.implementation!!.instructions.toList()
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        for (index in returns.reversed()) {
            val register = (instructions[index] as OneRegisterInstruction).registerA
            factory.addInstructions(index, "invoke-static {v$register}, $MAP_ICONS->onController(Ljava/lang/Object;)V")
        }

        // The map engine reports each move and zoom of a map: the icons follow the visible area.
        val visibleArea = mutableClassDefBy("Lcom/waze/map/WazeMapNativeManager;").methods.singleOrNull { m ->
            m.parameterTypes.singleOrNull() == "Lcom/waze/jni/protos/map/MapVisibleAreaChanged;" && m.implementation != null
        } ?: throw PatchException("mapOverlayPatch: no visible area callback")
        visibleArea.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $MAP_ICONS->onVisibleArea(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        println("mapOverlayPatch: map icons hooked (${returns.size} factory returns)")
    }
}
