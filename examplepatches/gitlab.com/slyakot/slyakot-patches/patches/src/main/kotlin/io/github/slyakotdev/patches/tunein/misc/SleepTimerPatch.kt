package io.github.slyakotdev.patches.tunein.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.slyakotdev.patches.tunein.pro.SleepTimerDialogFingerprint
import io.github.slyakotdev.patches.tunein.pro.SleepTimerDialogFingerprint43
import io.github.slyakotdev.patches.tunein.pro.SleepTimerDisableFingerprint
import io.github.slyakotdev.patches.tunein.pro.SleepTimerDisableFingerprint43
import io.github.slyakotdev.patches.tunein.pro.SleepTimerEnableFingerprint
import io.github.slyakotdev.patches.tunein.pro.SleepTimerEnableFingerprint43
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

private const val CUSTOM_TIMER = "Lio/github/slyakotdev/extension/tunein/CustomSleepTimer;"
private const val FADE = "Lio/github/slyakotdev/extension/tunein/SleepTimerFade;"

@Suppress("unused")
val sleepTimerPatch = patch(
    name = "Sleep timer options",
    description = "Adds a \"Custom…\" length to the sleep timer list, and a \"Sleep timer fade-out\" " +
        "switch (off by default) to Settings → Patch settings that lowers the volume gradually " +
        "over the timer's last minute.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    dependsOn(patchSettingsPatch)

    execute {
        // The dialog is fully built and shown by its last instruction before the return.
        (SleepTimerDialogFingerprint43.matchOrNull() ?: SleepTimerDialogFingerprint.match()).method.apply {
            val instructions = implementation!!.instructions.toList()
            val showIndex = instructions.indexOfLast { it.opcode == Opcode.INVOKE_VIRTUAL }
            check(instructions[showIndex + 1].opcode == Opcode.RETURN_VOID) {
                "Could not locate the end of the sleep timer dialog"
            }
            val dialog = (instructions[showIndex] as FiveRegisterInstruction).registerC
            addInstructions(
                showIndex + 1,
                "invoke-static { p0, v$dialog }, $CUSTOM_TIMER->addRow(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        val disableMatch = SleepTimerDisableFingerprint43.matchOrNull()
        val is43 = disableMatch != null
        val disable = (disableMatch ?: SleepTimerDisableFingerprint.match()).method
        disable.addInstructions(0, "invoke-static { }, $FADE->onTimerCancelled()V")

        // enable() starts by calling disable(), so the new timer is reported right after that.
        (if (is43) SleepTimerEnableFingerprint43 else SleepTimerEnableFingerprint).match().method.apply {
            val disableIndex = implementation!!.instructions.toList().indexOfFirst {
                val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                reference?.name == disable.name && reference.definingClass == disable.definingClass
            }
            check(disableIndex >= 0) { "Could not locate the disable() call in SleepTimerManager.enable" }
            val duration = if (is43) "p1, p2" else "p2, p3"
            addInstructions(
                disableIndex + 1,
                "invoke-static { $duration }, $FADE->onTimerSet(J)V",
            )
        }

        mutableClassDefBy("Ltunein/alarm/AlarmReceiver;").methods.single { it.name == "onReceive" }
            .addInstructions(
                0,
                "invoke-static { p2 }, $FADE->onAlarm(Landroid/content/Intent;)V",
            )

        // ExoPlayerImpl: note every player, and scale whatever volume the app asks for.
        val player = checkNotNull(
            mutableClassDefByOrNull("Lf14;")
                ?.takeIf { "Landroidx/media3/exoplayer/ExoPlayer;" in it.interfaces }
                ?: mutableClassDefByOrNull("Landroidx/media3/exoplayer/h;"),
        ) { "Could not locate ExoPlayerImpl" }
        player.methods.single { it.name == "<init>" }.apply {
            val instructions = implementation!!.instructions.toList()
            val superIndex = instructions.indexOfFirst {
                val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                it.opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" &&
                    reference.definingClass == player.superclass
            }
            check(superIndex >= 0) { "Could not locate the super call in ExoPlayerImpl" }
            val self = (instructions[superIndex] as FiveRegisterInstruction).registerC
            addInstructions(
                superIndex + 1,
                "invoke-static { v$self }, $FADE->addPlayer(Ljava/lang/Object;)V",
            )
        }
        player.methods.single {
            it.name == (if (is43) "e0" else "setVolume") && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("F")
        }.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $FADE->scaleVolume(Ljava/lang/Object;F)F
                move-result p1
            """,
        )

        addPatchSwitch(
            setting = PatchSetting.SLEEP_TIMER_FADE,
            title = "Sleep timer fade-out",
            summary = "Lower the volume gradually during the last minute of the sleep timer",
            defaultValue = false,
        )
    }
}
