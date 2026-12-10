package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * Shows Waze's built-in frames-per-second counter (opt-in, default off).
 *
 * `CONFIG_VALUE_MAP_SHOW_FPS_ENABLED` drives the map engine's own frame-rate readout on the map
 * canvas. Its purpose here is measurement: see what the phone or car screen actually renders
 * before and after tuning, instead of guessing. The key exists in every confirmed target, but the
 * map engine of 5.29 no longer draws that readout, so there the extension counts the frames itself
 * (`FpsMeter`, fed by `WazeMapRenderer`'s frame method) and shows them on the phone screen.
 */
private const val RENDERER = "Lcom/waze/map/opengl/WazeMapRenderer;"
private const val FPS_METER = "Lio/github/forsigh/waze/extension/audioapps/settings/FpsMeter;"

@Suppress("unused")
val showFpsPatch = bytecodePatch(
    name = "Show FPS counter",
    description = "Shows the map's frame rate, phone and Android Auto map, in a small box at the top " +
        "middle of the phone screen. Switch in Settings > Forsigh Patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Experimental")

    dependsOn(configOverridesPatch)
    // The 5.29 counter and the switch it follows ship with the settings extension.
    dependsOn(forsighSettingsPatch)

    execute {
    markPresent("show-fps-counter")
        recordBoolean("fps", true, "CONFIG_VALUE_MAP_SHOW_FPS_ENABLED")
        println("showFpsPatch: built-in FPS counter forced on")

        // 5.29's map engine ignores that flag: count the frames where Java hands each one over.
        val renderer = classDefByOrNull(RENDERER) ?: run {
            println("showFpsPatch: no $RENDERER, the built-in counter is the only one")
            return@execute
        }
        val render = mutableClassDefBy(renderer).methods.singleOrNull { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() && m.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "nativeRender"
            } == true
        } ?: throw PatchException("showFpsPatch: no frame method calling nativeRender in $RENDERER")
        val instructions = render.implementation!!.instructions.toList()
        if (render.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.STATIC.value != 0) {
            throw PatchException("showFpsPatch: ${render.name}() is static - the renderer instance hook would be wrong")
        }
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN }
        if (returns.isEmpty()) throw PatchException("showFpsPatch: the frame method has no return")
        for (index in returns.reversed()) {
            val register = (instructions[index] as OneRegisterInstruction).registerA
            // 35c encodes v0-v15 only; a wider result register needs the range form or assembly fails.
            if (register > 15) {
                render.addInstructions(index, "invoke-static/range {v$register .. v$register}, $FPS_METER->end(Z)V")
            } else {
                render.addInstructions(index, "invoke-static {v$register}, $FPS_METER->end(Z)V")
            }
        }
        render.addInstructions(0, "invoke-static {p0}, $FPS_METER->begin(Ljava/lang/Object;)V")
        println("showFpsPatch: map frames counted in ${render.name}() (${returns.size} return(s))")
    }
}
