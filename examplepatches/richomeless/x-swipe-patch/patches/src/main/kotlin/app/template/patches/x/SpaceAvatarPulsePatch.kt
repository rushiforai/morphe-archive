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

// Names are obfuscated and belong to X 12.53.0-prod.01.
private const val ROOM_CLASS = "Lcom/x/spaces/ui/room/b;"
private const val PARTICIPANT = "Lcom/x/spaces/model/u;"
private const val ROLE = "Lcom/x/spaces/model/y;"
private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val SCALE_CLASS = "Landroidx/compose/ui/draw/j;"
private const val PULSE_CLASS = "Lapp/template/extension/xswipe/SpacePulse;"
private const val PULSE = "xsPulse"

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString().orEmpty()

@Suppress("unused")
val spaceAvatarPulsePatch = patch(
    name = "Speaker avatar pulse",
    description = "Experimental: in a Space, a speaker's picture grows and shrinks with how loud their voice is. Open mics are slightly bigger than muted ones.",
    default = false
) {
    category("Spaces")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        val room = mutableClassDefBy(ROOM_CLASS)

        // The participant cell.
        val cell = room.methods.first { method ->
            method.name == "L" && method.parameterTypes.firstOrNull()?.toString() == PARTICIPANT
        }
        val code = cell.implementation!!.instructions.toList()

        // The avatar size modifier: size(64.dp).
        val size = code.indexOfFirst {
            it.reference().startsWith("Landroidx/compose/foundation/layout/v3;->q($MODIFIER")
        }
        require(size >= 0) { "Speaker avatar pulse: avatar not found" }

        val before = code.subList(0, size)
        val modifierRegister = (code[size + 1] as OneRegisterInstruction).registerA
        val participantRegister = (before.last {
            it.reference().startsWith("$PARTICIPANT->c:")
        } as TwoRegisterInstruction).registerB
        val composerRegister = (before.last {
            it.reference().startsWith("Landroidx/compose/runtime/i;->I($COMPOSER")
        } as FiveRegisterInstruction).registerC

        require(maxOf(modifierRegister, participantRegister, composerRegister) < 16) {
            "Speaker avatar pulse: unexpected registers"
        }

        // Scale is added before the circle clip, so the whole circle grows.
        cell.addInstructions(
            size + 2,
            """
                invoke-static { v$modifierRegister, v$participantRegister, v$composerRegister }, $ROOM_CLASS->$PULSE($MODIFIER$PARTICIPANT$COMPOSER)$MODIFIER
                move-result-object v$modifierRegister
            """
        )

        val pulse = ImmutableMethod(
            ROOM_CLASS,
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
                invoke-static { p0, v0, v0 }, $SCALE_CLASS->j(${MODIFIER}FF)$MODIFIER
                move-result-object v0
                return-object v0
            """
        )
        room.methods.add(pulse)
    }
}
