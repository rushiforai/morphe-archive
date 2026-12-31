package app.template.patches.x

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// Participant and role names are the same in X 12.53.0-prod.01 and
// 12.54.3-prod.01: model/u fields a (user id), c, d (role), e (muted),
// g (audio level), h; model/y enum values Host/CoHost/Speaker/Listener.
private const val PARTICIPANT = "Lcom/x/spaces/model/u;"
private const val ROLE = "Lcom/x/spaces/model/y;"
private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val PULSE_CLASS = "Lapp/template/extension/xswipe/SpacePulse;"
private const val PULSE = "xsPulse"

/**
 * Obfuscated anchors that moved between 12.53 and 12.54.3.
 *
 * The participant cell was com.x.spaces.ui.room.b.L in 12.53; R8 repackaged
 * the room composables in 12.54.3, so the cell is
 * com.google.android.gms.internal.mlkit_vision_common.o6.o (room/b still
 * exists there as an unrelated data class). The avatar size(64.dp) call
 * moved foundation/layout/v3.q -> s3.q, the composer anchor
 * runtime/i.I(Composer, Object, Function2) -> i.K (12.53 also has an i.K
 * with that signature but a different body, so the name is picked per
 * version, never searched as either), and Modifier.scale moved
 * ui/draw/j.j -> ui/draw/k.k. The animation calls below
 * (animation/core/f0.b, g.t, j.b, h.getValue) are identical in both.
 */
private class PulseAnchors(
    val roomClass: String,
    val sizeClass: String,
    val composerMethod: String,
    val scaleClass: String,
    val scaleMethod: String,
)

private val PULSE_1253 = PulseAnchors(
    roomClass = "Lcom/x/spaces/ui/room/b;",
    sizeClass = "Landroidx/compose/foundation/layout/v3;",
    composerMethod = "I",
    scaleClass = "Landroidx/compose/ui/draw/j;",
    scaleMethod = "j",
)

private val PULSE_1254 = PulseAnchors(
    roomClass = "Lcom/google/android/gms/internal/mlkit_vision_common/o6;",
    sizeClass = "Landroidx/compose/foundation/layout/s3;",
    composerMethod = "K",
    scaleClass = "Landroidx/compose/ui/draw/k;",
    scaleMethod = "k",
)

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString().orEmpty()

@Suppress("unused")
val spaceAvatarPulsePatch = patch(
    name = "Speaker avatar pulse",
    description = "In a Space, a speaker's picture grows and shrinks with how loud their voice is. Open mics are slightly bigger than muted ones.",
    default = true
) {
    category("Spaces")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        // The participant cell, matched by signature shape: identical in
        // both versions except the flow type (flow/j in 12.53, flow/k in
        // 12.54.3). Unique in each version.
        fun isCell(parameters: List<String>) =
            parameters.size == 11 && parameters[0] == PARTICIPANT &&
                parameters[1] == "Z" && parameters[2] == "Z" &&
                parameters[3] == "Ljava/lang/Long;" && parameters[4] == "Z" &&
                parameters[5] == "Lkotlin/jvm/functions/Function1;" &&
                parameters[6] == MODIFIER &&
                parameters[7].startsWith("Lkotlinx/coroutines/flow/") &&
                parameters[8] == "Ljava/lang/String;" &&
                parameters[9] == COMPOSER && parameters[10] == "I"

        val oldRoom = mutableClassDefBy(PULSE_1253.roomClass)
        val is1253 = oldRoom.methods.any { isCell(it.parameterTypes.map { type -> type.toString() }) }
        val anchors = if (is1253) PULSE_1253 else PULSE_1254
        val room = if (is1253) oldRoom else mutableClassDefBy(anchors.roomClass)

        val cell = room.methods.first { method ->
            isCell(method.parameterTypes.map { it.toString() })
        }
        val code = cell.implementation!!.instructions.toList()

        // The avatar size modifier: size(64.dp).
        val size = code.indexOfFirst {
            it.reference().startsWith("${anchors.sizeClass}->q($MODIFIER")
        }
        require(size >= 0) { "Speaker avatar pulse: avatar not found" }

        val before = code.subList(0, size)
        val modifierRegister = (code[size + 1] as OneRegisterInstruction).registerA
        val participantRegister = (before.last {
            it.reference().startsWith("$PARTICIPANT->c:")
        } as TwoRegisterInstruction).registerB
        val composerRegister = (before.last {
            it.reference().startsWith("Landroidx/compose/runtime/i;->${anchors.composerMethod}(${COMPOSER}Ljava/lang/Object;")
        } as FiveRegisterInstruction).registerC

        require(maxOf(modifierRegister, participantRegister, composerRegister) < 16) {
            "Speaker avatar pulse: unexpected registers"
        }

        // Scale is added before the circle clip, so the whole circle grows.
        cell.addInstructions(
            size + 2,
            """
                invoke-static { v$modifierRegister, v$participantRegister, v$composerRegister }, ${anchors.roomClass}->$PULSE($MODIFIER$PARTICIPANT$COMPOSER)$MODIFIER
                move-result-object v$modifierRegister
            """
        )

        val pulse = ImmutableMethod(
            anchors.roomClass,
            PULSE,
            listOf(MODIFIER, PARTICIPANT, COMPOSER).map { ImmutableMethodParameter(it, null, null) },
            MODIFIER,
            0x9, // public static
            null,
            null,
            ImmutableMethodImplementation(16, emptyList(), emptyList(), emptyList())
        ).toMutable()

        // a = user id, d = role, e = muted, g = audio level (0..1).
        // Listeners are treated as muted. A 140 ms tween glides between sizes.
        pulse.addInstructions(
            0,
            """
                iget-wide v0, p1, $PARTICIPANT->a:J
                iget-boolean v2, p1, $PARTICIPANT->e:Z
                iget v3, p1, $PARTICIPANT->g:F
                iget-object v4, p1, $PARTICIPANT->d:$ROLE
                sget-object v5, $ROLE->Listener:$ROLE
                if-ne v4, v5, :speaker
                const/4 v2, 0x1
                :speaker
                invoke-static { v0, v1, v2, v3 }, $PULSE_CLASS->scale(JZF)F
                move-result v0

                const/16 v7, 0x8c
                const/4 v8, 0x0
                sget-object v9, Landroidx/compose/animation/core/f0;->b:Landroidx/compose/animation/core/x;
                const/4 v10, 0x2
                invoke-static { v7, v8, v9, v10 }, Landroidx/compose/animation/core/g;->t(IILandroidx/compose/animation/core/d0;I)Landroidx/compose/animation/core/r2;
                move-result-object v1
                const-string v2, "xsPulse"
                const/4 v3, 0x0
                move-object v4, p2
                const/4 v5, 0x0
                const/16 v6, 0x14
                invoke-static/range { v0 .. v6 }, Landroidx/compose/animation/core/j;->b(FLandroidx/compose/animation/core/o;Ljava/lang/String;Lkotlin/jvm/functions/Function1;${COMPOSER}II)Landroidx/compose/animation/core/h;
                move-result-object v0
                invoke-virtual { v0 }, Landroidx/compose/animation/core/h;->getValue()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Ljava/lang/Float;
                invoke-virtual { v0 }, Ljava/lang/Float;->floatValue()F
                move-result v0
                invoke-static { p0, v0, v0 }, ${anchors.scaleClass}->${anchors.scaleMethod}(${MODIFIER}FF)$MODIFIER
                move-result-object v0
                return-object v0
            """
        )
        room.methods.add(pulse)
    }
}
