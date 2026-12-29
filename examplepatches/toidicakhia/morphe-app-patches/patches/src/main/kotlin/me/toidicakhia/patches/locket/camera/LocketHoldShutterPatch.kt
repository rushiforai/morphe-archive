/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val HOLD = "Lme/toidicakhia/extension/locket/camera/LocketHoldShutter;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val FN1 = "Lkotlin/jvm/functions/Function1;"
private const val FN2 = "Lkotlin/jvm/functions/Function2;"
private const val EVENT = "Landroid/view/MotionEvent;"
private const val ACTIVITY = "Landroid/app/Activity;"

private object ShutterGestureFingerprint : Fingerprint(
    definingClass = "Lrie;", name = "invokeSuspend", parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val locketHoldShutterPatch = patch(
    name = "Hold shutter for video",
    description = "In Photo mode, tap the shutter for a photo or hold to record video and release to stop. " +
        "Toggle in Locket Extra. Requires video to be available in the camera.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, $SETTINGS->markHoldShutterVideoPatchApplied()V")
        LocketCameraModeSelectorFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 3, "camera mode selector")
            addInstructions(0, """
                move/from16 v0, p1
                move/from16 v1, p2
                move-object/from16 v2, p4
                invoke-static {v0, v1, v2}, $HOLD->bindSelector(ZZ$FN1)V
            """.trimIndent())
        }
        LocketShutterRowFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 6, "camera shutter")
            addInstructions(0, """
                move-object/from16 v5, p1
                iget-boolean v1, v5, Lwm2;->o:Z
                iget-boolean v0, v5, Lwm2;->c:Z
                if-eqz v0, :unavailable
                iget-boolean v0, v5, Lwm2;->r:Z
                if-eqz v0, :unavailable
                iget-boolean v0, v5, Lwm2;->d:Z
                if-nez v0, :unavailable
                iget-boolean v0, v5, Lwm2;->a:Z
                if-nez v0, :unavailable
                iget-boolean v0, v5, Lwm2;->m:Z
                if-nez v0, :unavailable
                iget-boolean v0, v5, Lwm2;->p:Z
                if-nez v0, :unavailable
                const/4 v0, 1
                goto :bind
                :unavailable
                const/4 v0, 0
                :bind
                move-object/from16 v2, p5
                move-object/from16 v3, p6
                sget-object v4, Lvm2;->d:Lvm2;
                invoke-static {v0, v1, v2, v3, v4}, $HOLD->bindShutter(ZZ$FN1${FN2}Ljava/lang/Object;)V
            """.trimIndent())
        }

        ShutterGestureFingerprint.matchSingle().method.apply {
            val body = instructions.toList()
            fun reference(i: Int) = (body[i] as? ReferenceInstruction)?.reference?.toString()
            val mode = body.indices.first { reference(it) == "Lwm2;->o:Z" }
            val photoAwait = body.indices.first { reference(it) == "Lpf7;->Q(Lndf;JLif1;)Ljava/lang/Object;" }
            val pair = body.indices.single { reference(it) == "Lkotlin/Pair;->b:Ljava/lang/Object;" }
            val timeout = (body[pair - 1] as BuilderOffsetInstruction).target.location.index
            val photoRelease = photoAwait + 4
            // The coroutine's immediate and resumed returns converge at the photo release guard.
            // In the timeout branch v3 holds the press interaction and v9/v4 are the cleanup flags.
            val readyCheck = timeout + 4
            if (body[mode + 1].opcode != Opcode.IF_NEZ || body[photoRelease].opcode != Opcode.IF_EQZ ||
                body[pair + 1].opcode != Opcode.CHECK_CAST || reference(readyCheck) != "Lwm2;->c:Z" ||
                body[readyCheck + 1].opcode != Opcode.IF_EQZ) {
                throw PatchException("Unrecognized Photo shutter coroutine layout.")
            }
            val cleanup = (body[readyCheck + 1] as BuilderOffsetInstruction).target.location.index
            addInstructionsWithLabels(readyCheck, """
                invoke-static {v0}, $HOLD->onHold(Ljava/lang/Object;)Z
                move-result v12
                if-nez v12, :complete
            """.trimIndent(), ExternalLabel("complete", body[cleanup]))
            addInstructionsWithLabels(pair + 2, """
                invoke-static {v0}, $HOLD->isPhotoGesture(Ljava/lang/Object;)Z
                move-result v11
                if-eqz v11, :stock_video_tap
                move-object v4, v3
                goto :photo_release
                :stock_video_tap
                nop
            """.trimIndent(), ExternalLabel("photo_release", body[photoRelease]))
            addInstructions(mode + 1, """
                if-nez v3, :stock_video_hold
                invoke-static {v0}, $HOLD->watchPhoto(Ljava/lang/Object;)Z
                move-result v3
                :stock_video_hold
                nop
            """.trimIndent())
        }

        // Keep the physical release observable while selecting Video replaces the Compose pointer handler.
        val activity = LocketMainActivityOnCreateFingerprint.matchSingle().classDef
        if (activity.methods.any { it.name == "dispatchTouchEvent" }) {
            throw PatchException("Expected MainActivity to inherit dispatchTouchEvent.")
        }
        activity.methods.add(ImmutableMethod(activity.type, "dispatchTouchEvent",
            listOf(ImmutableMethodParameter(EVENT, null, null)), "Z", AccessFlags.PUBLIC.value,
            null, null, MutableMethodImplementation(3)).toMutable().apply {
            addInstructions(0, """
                invoke-static {p0, p1}, $HOLD->onTouch($ACTIVITY$EVENT)V
                invoke-super {p0, p1}, ${activity.superclass}->dispatchTouchEvent($EVENT)Z
                move-result v0
                return v0
            """.trimIndent())
        })
        activity.methods.single { it.name == "onWindowFocusChanged" }.addInstruction(0,
            "invoke-static/range {p0 .. p1}, $HOLD->onFocus(${ACTIVITY}Z)V")
        activity.methods.single { it.name == "onDestroy" }.addInstruction(0,
            "invoke-static/range {p0 .. p0}, $HOLD->onDestroy($ACTIVITY)V")
    }
}
