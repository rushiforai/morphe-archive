package io.github.jordanwoodson.patches.kick.fold

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.jordanwoodson.patches.kick.player.MainActivityCreateFingerprint
import io.github.jordanwoodson.patches.kick.player.PlayerViewSetPlayerFingerprint
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.localCount
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.thisRegister

@Suppress("unused")
val tabletopModePatch = bytecodePatch(
    name = "Tabletop mode",
    description = "Keeps the player above the fold and chat below it on a half-open foldable.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickSettingsPatch)

    execute {
        // The extension follows the fold in MainActivity's window and looks for Kick's player view in it.
        val playerView = PlayerViewSetPlayerFingerprint.kickMatch("player view setVideoPlayer").classDef.type
        MainActivityCreateFingerprint.kickMatch("MainActivity.onCreate").method.apply {
            if (localCount() < 1) throw PatchException("Kick: MainActivity.onCreate has no local register")
            addInstructions(
                0,
                """
                    const-class v0, $playerView
                    ${invokeStatic("$KICK_FOLD->attach(Landroid/app/Activity;Ljava/lang/Class;)V", thisRegister(), 0)}
                """,
            )
        }

        // Kick lays a stream out stacked or side by side by the device's orientation. With motion sensors it reads
        // the rotation in this event (its OrientationUpdaterSensors component); in tabletop mode the extension
        // writes an upright one into the event before it goes to JavaScript.
        DeviceMotionEventFingerprint.kickMatch("device motion event").method.apply {
            val code = implementation!!.instructions.toList()
            val end = code.indices.singleOrNull { code[it].opcode == Opcode.RETURN_OBJECT }
                ?: throw PatchException("Kick: the device motion event no longer has one return")
            val rotation = code.count { (it as? ReferenceInstruction)?.reference?.toString() == "rotation" }
            if (rotation != 1) throw PatchException("Kick: the device motion event no longer carries one rotation")
            addInstructions(
                end,
                invokeStatic("$KICK_FOLD->motion(Landroid/os/Bundle;)V", (code[end] as OneRegisterInstruction).registerA),
            )
        }

        // Without motion sensors Kick asks this module instead (its FallbackOrientationUpdater component). In
        // tabletop mode it answers portrait, whichever way the half-open device is turned.
        ScreenOrientationFingerprint.kickMatch("screen orientation").method.apply {
            if (classDefBy(ORIENTATION).fields.none { it.name == "PORTRAIT_UP" && it.type == ORIENTATION }) {
                throw PatchException("Kick: the orientation enum has no PORTRAIT_UP")
            }
            if (localCount() < 1) throw PatchException("Kick: getScreenOrientation has no local register")
            val activity = argumentRegister(0, "Landroid/app/Activity;")
            addInstructionsWithLabels(
                0,
                """
                    ${invokeStatic("$KICK_FOLD->stacked(Landroid/app/Activity;)Z", activity)}
                    move-result v0
                    if-eqz v0, :lurk_real_orientation
                    sget-object v0, $ORIENTATION->PORTRAIT_UP:$ORIENTATION
                    return-object v0
                    :lurk_real_orientation
                    nop
                """,
            )
        }

        // React Native's window size, on its way to JavaScript: a copy the device info module makes for each
        // answer. The extension takes the tabletop margins off its width. React Native compares that answer with
        // its last one after every layout and tells JavaScript when it changed, which is when Kick asks for the
        // orientation again.
        DisplayMetricsMapFingerprint.kickMatch("display metrics map").method.apply {
            val code = implementation!!.instructions.toList()
            val window = "$DEVICE_INFO->getWindowDisplayMetrics\$ReactAndroid()$DISPLAY_METRICS"
            val read = code.indices.singleOrNull { i ->
                (code[i] as? ReferenceInstruction)?.reference?.toString() == window
            } ?: throw PatchException("Kick: the device info module no longer reads the window's metrics once")
            val result = code.getOrNull(read + 1)
            if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Kick: the window's metrics are no longer kept after they are read")
            }
            addInstructions(
                read + 2,
                invokeStatic("$KICK_FOLD->windowMetrics($DISPLAY_METRICS)V", (result as OneRegisterInstruction).registerA),
            )
        }

        kickSettings.add(
            SwitchSetting(
                "tabletop_mode",
                "Tabletop mode",
                "On a foldable that is half open with the fold across the screen, keeps the stream on the upright " +
                    "half and starts chat under the fold. Other phones and postures are unchanged.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
