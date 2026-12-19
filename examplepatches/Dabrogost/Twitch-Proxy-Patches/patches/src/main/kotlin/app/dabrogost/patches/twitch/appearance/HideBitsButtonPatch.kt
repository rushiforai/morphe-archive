package app.dabrogost.patches.twitch.appearance

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.addHelperMethod
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.dabrogost.patches.twitch.common.ref
import app.dabrogost.patches.twitch.player.enableRnOverlayHideFlag
import app.dabrogost.patches.twitch.player.rnPlayerOverlayBasePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hideBitsButtonPatch = bytecodePatch(
    name = "Hide Bits button",
    description = "Hides the Bits / Cheer button from portrait and landscape chat input bars.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(rnPlayerOverlayBasePatch)

    execute {
        // 0. React Native Theatre chat composer Bits button (chat-tray-button-bits)
        enableRnOverlayHideFlag("isHideRnBitsButtonEnabled")

        // 1. Portrait chat input bar (Lvqp; + Lq8f;->c bit_picker)
        val messageInputDelegate = findSingleClass("MessageInputViewDelegate") { cls ->
            cls.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/RxViewDelegate;" &&
                cls.methods.any { m ->
                    m.name == "<init>" &&
                        m.parameters.size == 4 &&
                        m.parameters[1].type == "Landroid/widget/ImageView;" &&
                        m.parameters[3].type == "I" &&
                        m.implementation?.instructions?.any { ins ->
                            ins.opcode == Opcode.CHECK_CAST &&
                                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                                "Ltv/twitch/android/shared/ui/elements/util/InterceptableLinearLayout;"
                        } == true
                }
        }
        val mainCtor = messageInputDelegate.methods.first { m ->
            m.name == "<init>" && m.parameters.size == 4 && m.parameters[1].type == "Landroid/widget/ImageView;"
        }
        val bindingType = mainCtor.parameters[0].type

        // In Lvqp.<init>(Lq8f, ImageView, Lay40, I), the first Object field loaded from Lq8f and
        // cast to ImageView (after Lq8f->g send button at @0) is Lq8f->c (id/bit_picker).
        val firstBitPickerGetIdx = mainCtor.indexOfFirstInsn("Lq8f->c (bit_picker) read in Lvqp.<init>", startIndex = 2) { ins ->
            ins.opcode == Opcode.IGET_OBJECT && ins.fieldRef()?.definingClass == bindingType
        }
        val bitPickerFieldRef = mainCtor.instructions[firstBitPickerGetIdx].fieldRef()
            ?: throw PatchException("bit_picker field ref missing in ${messageInputDelegate.type}.<init>")
        val bitPickerCastIdx = mainCtor.indexOfFirstInsn("bit_picker check-cast", startIndex = firstBitPickerGetIdx) { ins ->
            ins.opcode == Opcode.CHECK_CAST &&
                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Landroid/widget/ImageView;"
        }
        val ctorBitPickerReg = (mainCtor.instructions[bitPickerCastIdx] as OneRegisterInstruction).registerA

        addHelperMethod(
            targetClass = messageInputDelegate,
            name = "morpheHideBitsView",
            paramTypes = listOf("Landroid/view/View;"),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            localsCount = 1,
            smaliBody = """
                if-eqz p0, :done
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                :done
                return-void
            """.trimIndent(),
        )
        mainCtor.addInstructions(
            bitPickerCastIdx + 1,
            "invoke-static/range {v$ctorBitPickerReg .. v$ctorBitPickerReg}, ${messageInputDelegate.type}->morpheHideBitsView(Landroid/view/View;)V",
        )

        // Force Lsqp;->g (showBitsButton) to false in Lvqp;->y(Lsqp;)V so bit_picker stays GONE.
        val renderStateMethod = messageInputDelegate.methods.firstOrNull { m ->
            m.parameters.size == 1 &&
                m.returnType == "V" &&
                m.parameters[0].type != "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;" &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.IGET_OBJECT &&
                        ins.fieldRef()?.let { it.definingClass == bindingType && it.name == bitPickerFieldRef.name } == true
                } == true
        } ?: throw PatchException("render(State) method not found on ${messageInputDelegate.type}")
        val stateType = renderStateMethod.parameters[0].type
        val renderBitPickerReadIdx = renderStateMethod.indexOfFirstInsn("bit_picker read in render") { ins ->
            ins.opcode == Opcode.IGET_OBJECT &&
                ins.fieldRef()?.let { it.definingClass == bindingType && it.name == bitPickerFieldRef.name } == true
        }
        val showBitsFlagIdx = renderStateMethod.indexOfFirstInsn("showBits boolean read", startIndex = renderBitPickerReadIdx + 1) { ins ->
            ins.opcode == Opcode.IGET_BOOLEAN && ins.fieldRef()?.definingClass == stateType
        }
        val showBitsReg = (renderStateMethod.instructions[showBitsFlagIdx] as TwoRegisterInstruction).registerA
        val zeroOp = if (showBitsReg < 16) "const/4 v$showBitsReg, 0x0" else "const/16 v$showBitsReg, 0x0"
        renderStateMethod.addInstructions(showBitsFlagIdx + 1, zeroOp)

        // 2. Landscape OneChat overlay (Ln5s; + Lj0s;->c bits_button)
        val landscapeBindingClass = findSingleClass("OneChat landscape view binding") { cls ->
            cls.fields.any { it.type == "Ltv/twitch/android/shared/ui/elements/draggable/DraggableConstraintLayout;" } &&
                cls.fields.any { it.type == "Ltv/twitch/android/core/ui/kit/patterns/Callout;" } &&
                cls.fields.count { it.type == "Landroid/widget/ImageButton;" } >= 3
        }
        val landscapeBindingCtor = landscapeBindingClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Constructor missing on ${landscapeBindingClass.type}")
        // First ImageButton field assigned in Lj0s.<init> is id/bits_button (Lj0s->c).
        val firstImgBtnPutIdx = landscapeBindingCtor.indexOfFirstInsn("bits_button IPUT_OBJECT") { ins ->
            ins.opcode == Opcode.IPUT_OBJECT && ins.fieldRef()?.type == "Landroid/widget/ImageButton;"
        }
        val landscapeBitsField = landscapeBindingCtor.instructions[firstImgBtnPutIdx].fieldRef()
            ?: throw PatchException("Landscape bits_button field ref missing")

        val landscapeDelegate = findSingleClass("OneChat landscape ViewDelegate") { cls ->
            cls.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/RxViewDelegate;" &&
                cls.fields.any { it.type == landscapeBindingClass.type }
        }
        val landscapeBindingField = landscapeDelegate.fields.first { it.type == landscapeBindingClass.type }

        // Resolve Ln5s->o (List<View> shown in non-split landscape mode), assigned right after NEW_ARRAY [Landroid/view/View;
        val landscapeCtor = landscapeDelegate.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Constructor missing on ${landscapeDelegate.type}")
        val viewArrayIdx = landscapeCtor.indexOfFirstInsn("NEW_ARRAY [Landroid/view/View; in Ln5s.<init>") { ins ->
            ins.opcode == Opcode.NEW_ARRAY &&
                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == "[Landroid/view/View;"
        }
        val viewListPutIdx = landscapeCtor.indexOfFirstInsn("Ln5s->o List<View> field store", startIndex = viewArrayIdx) { ins ->
            ins.opcode == Opcode.IPUT_OBJECT &&
                ins.fieldRef()?.let { it.definingClass == landscapeDelegate.type && it.type == "Ljava/util/List;" } == true
        }
        val viewListField = landscapeCtor.instructions[viewListPutIdx].fieldRef()
            ?: throw PatchException("Ln5s->o field ref missing")

        addHelperMethod(
            targetClass = landscapeDelegate,
            name = "morpheHideLandscapeBits",
            paramTypes = listOf(landscapeDelegate.type),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            localsCount = 2,
            smaliBody = """
                iget-object v0, p0, ${landscapeBindingField.ref()}
                iget-object v0, v0, ${landscapeBitsField.definingClass}->${landscapeBitsField.name}:${landscapeBitsField.type}
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                iget-object v1, p0, ${viewListField.definingClass}->${viewListField.name}:${viewListField.type}
                invoke-interface {v1, v0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z
                return-void
            """.trimIndent(),
        )
        addHelperMethod(
            targetClass = landscapeDelegate,
            name = "morpheHideView",
            paramTypes = listOf("Landroid/view/View;"),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            localsCount = 1,
            smaliBody = """
                if-eqz p0, :done
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                :done
                return-void
            """.trimIndent(),
        )

        val ctorReturnIdx = landscapeCtor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (ctorReturnIdx < 0) {
            throw PatchException("RETURN_VOID not found in ${landscapeDelegate.type}.<init>")
        }
        landscapeCtor.addInstructions(
            ctorReturnIdx,
            "invoke-static/range {p0 .. p0}, ${landscapeDelegate.type}->morpheHideLandscapeBits(${landscapeDelegate.type})V",
        )

        // Also null out Lj0s->c in the split-screen visibility array of Ln5s->x(Ll5s;)V.
        val landscapeRender = landscapeDelegate.methods.firstOrNull { m ->
            m.parameters.size == 1 &&
                m.returnType == "V" &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.IGET_OBJECT &&
                        ins.fieldRef()?.let {
                            it.definingClass == landscapeBitsField.definingClass && it.name == landscapeBitsField.name
                        } == true
                } == true
        } ?: throw PatchException("Landscape render method not found on ${landscapeDelegate.type}")

        val bitsGetIdx = landscapeRender.indexOfFirstInsn("landscape bits_button read") { ins ->
            ins.opcode == Opcode.IGET_OBJECT &&
                ins.fieldRef()?.let {
                    it.definingClass == landscapeBitsField.definingClass && it.name == landscapeBitsField.name
                } == true
        }
        val bitsReg = (landscapeRender.instructions[bitsGetIdx] as TwoRegisterInstruction).registerA
        val nullBitsOp = if (bitsReg < 16) "const/4 v$bitsReg, 0x0" else "const/16 v$bitsReg, 0x0"
        landscapeRender.addInstructions(
            bitsGetIdx + 1,
            """
            invoke-static/range {v$bitsReg .. v$bitsReg}, ${landscapeDelegate.type}->morpheHideView(Landroid/view/View;)V
            $nullBitsOp
            """.trimIndent(),
        )
    }
}
