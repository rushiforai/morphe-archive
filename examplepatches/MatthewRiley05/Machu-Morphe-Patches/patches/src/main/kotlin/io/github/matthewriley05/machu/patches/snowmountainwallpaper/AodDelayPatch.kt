package io.github.matthewriley05.machu.patches.snowmountainwallpaper

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intSliderOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import io.github.matthewriley05.machu.patches.snowmountainwallpaper.Constants.COMPATIBILITY_SNOW_MOUNTAIN_SUPER_WALLPAPER

/**
 * Delays the AOD zoom-out when the screen turns off. Some devices, including
 * Pixel phones, run a closing animation; without the delay the wallpaper starts
 * its zoom-out while the animation is still playing.
 */
@Suppress("unused")
val snowmountainSuperWallpaperAodDelayPatch = bytecodePatch(
    name = "Delay screen-off zoom-out (Snow Mountain)",
    description = "Delays the AOD zoom-out on screen-off so the device's closing " +
        "animation can finish first. The delay is configurable (default 500 ms).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SNOW_MOUNTAIN_SUPER_WALLPAPER)

    val delayMs = intSliderOption(
        key = "delay_ms",
        title = "Zoom-out delay (ms)",
        description = "How long to wait before the AOD zoom-out starts when the screen turns off.",
        default = 500,
        min = 100,
        max = 1000,
        step = 50,
    )

    // DelayedAodTransition is merged by the main patch.
    dependsOn(snowmountainSuperWallpaperPatch)

    execute {
        val engineClass = mutableClassDefByOrNull(BASE_SUPER_ENGINE)
            ?: throw PatchException("Missing $BASE_SUPER_ENGINE")

        if (DELAYED_AOD_TARGET !in engineClass.interfaces) {
            engineClass.interfaces.add(DELAYED_AOD_TARGET)
        }

        // Add Engine.runDelayedAodTransition() implementing DelayedAodTransition$Target.
        val impl = MutableMethodImplementation(6)
        impl.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        val helperMethod = ImmutableMethod(
            BASE_SUPER_ENGINE,
            "runDelayedAodTransition",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            impl,
        ).toMutable()

        helperMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $BASE_SUPER_ENGINE->f:$BASE_SUPER_WALLPAPER
                iget-boolean v1, v0, $BASE_SUPER_WALLPAPER->j:Z
                if-eqz v1, :not_preview
                return-void

                :not_preview
                iget-object v1, v0, $BASE_SUPER_WALLPAPER->F:Landroid/os/Handler;
                const/4 v2, 0x1
                invoke-virtual { v1, v2 }, Landroid/os/Handler;->removeMessages(I)V
                const-wide/16 v3, 0x1388
                invoke-virtual { v1, v2, v3, v4 }, Landroid/os/Handler;->sendEmptyMessageDelayed(IJ)Z
                invoke-virtual { v0 }, $BASE_SUPER_WALLPAPER->i()V

                iget-object v1, p0, $BASE_SUPER_ENGINE->b:Landroid/content/Context;
                invoke-virtual { v0, v1 }, $BASE_SUPER_WALLPAPER->p(Landroid/content/Context;)Z
                move-result v1
                if-eqz v1, :keep_pos
                iget v1, v0, $BASE_SUPER_WALLPAPER->z:I
                add-int/lit8 v1, v1, 0x1
                rem-int/lit8 v1, v1, 0x3
                iput v1, v0, $BASE_SUPER_WALLPAPER->z:I

                :keep_pos
                new-instance v1, Ljava/lang/StringBuilder;
                invoke-direct { v1 }, Ljava/lang/StringBuilder;-><init>()V
                const-string v2, "AOD_"
                invoke-virtual { v1, v2 }, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                iget v2, v0, $BASE_SUPER_WALLPAPER->z:I
                invoke-virtual { v1, v2 }, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
                invoke-virtual { v1 }, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v1
                invoke-virtual { v0, v1 }, $BASE_SUPER_WALLPAPER->r(Ljava/lang/String;)V
                invoke-static { v0 }, $BASE_SUPER_WALLPAPER->e($BASE_SUPER_WALLPAPER)V
                const-string v1, "show_aod"
                iput-object v1, p0, $BASE_SUPER_ENGINE->e:Ljava/lang/String;
            """,
        )
        engineClass.virtualMethods.add(helperMethod)

        // Defer the inlined goingtosleep AOD transition in onCommand().
        val sleepMatch = GoingToSleepCommandFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $GoingToSleepCommandFingerprint")
        val commandMethod = sleepMatch.method
        val instructions = commandMethod.implementation!!.instructions
        val logMarkerIndex = sleepMatch.instructionMatches.first().index

        val startIndex = (logMarkerIndex until instructions.size).firstOrNull { index ->
            val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            field != null && field.definingClass == BASE_SUPER_ENGINE && field.name == "f"
        } ?: throw PatchException("Could not find AOD Handler start in goingtosleep branch")

        val showAodIndex = (startIndex until instructions.size).firstOrNull { index ->
            val str = (instructions[index] as? ReferenceInstruction)?.reference as? StringReference
            str?.string == "show_aod"
        } ?: throw PatchException("Could not find show_aod marker in goingtosleep branch")

        var endIndex = showAodIndex
        while (endIndex + 1 < instructions.size) {
            val field =
                (instructions[endIndex + 1] as? ReferenceInstruction)?.reference as? FieldReference
            if (field != null && field.definingClass == BASE_SUPER_ENGINE && field.name == "e") {
                endIndex++
            } else {
                break
            }
        }
        if (endIndex == showAodIndex) {
            throw PatchException("Could not find state field write after show_aod")
        }

        val configuredDelay = (delayMs.value ?: 500).coerceAtLeast(0)
        // Keep v0 untouched because goingtosleep finishes by returning v0 (null).
        commandMethod.replaceInstruction(
            startIndex,
            "iget-object v1, p0, $BASE_SUPER_ENGINE->f:$BASE_SUPER_WALLPAPER",
        )
        for (index in endIndex downTo startIndex + 1) {
            commandMethod.removeInstruction(index)
        }
        commandMethod.addInstructions(
            startIndex + 1,
            """
                iget-object v1, v1, $BASE_SUPER_WALLPAPER->F:Landroid/os/Handler;
                const-wide/32 v2, 0x${configuredDelay.toString(16)}
                invoke-static { v1, p0, v2, v3 }, $DELAYED_AOD_TRANSITION->post(Landroid/os/Handler;${DELAYED_AOD_TARGET}J)V
            """,
        )

        // Cancel pending AOD transition on wakingup and engine destroy.
        val wakeMatch = WakingUpCommandFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $WakingUpCommandFingerprint")
        wakeMatch.method.addInstruction(
            wakeMatch.instructionMatches.last().index + 1,
            "invoke-static {}, $DELAYED_AOD_TRANSITION->cancel()V",
        )

        val destroyMatch = EngineOnDestroyFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $EngineOnDestroyFingerprint")
        destroyMatch.method.addInstruction(
            0,
            "invoke-static {}, $DELAYED_AOD_TRANSITION->cancel()V",
        )
    }
}
