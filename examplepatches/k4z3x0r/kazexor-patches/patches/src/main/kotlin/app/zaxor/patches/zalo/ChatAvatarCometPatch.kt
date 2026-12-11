/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMMON_ITEM_MODULE_VIEW = "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;"
private const val NORMAL_MSG_MODULE_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"

internal val chatAvatarCometPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CHAT_AVATAR_COMET)

        val chatRow = mutableClassDefBy(ZALO_CHAT_ROW)
        val drawRow = chatRow.methods.single {
            it.name == "onDraw" && it.parameterTypes == listOf("Landroid/graphics/Canvas;") && it.returnType == "V"
        }
        val drawRowInsns = drawRow.implementation!!.instructions.toList()
        val restoreIndex = drawRowInsns.indices.single {
            (drawRowInsns[it] as? ReferenceInstruction)?.reference?.toString() == "Landroid/graphics/Canvas;->restore()V"
        }
        val restoreInsn = drawRowInsns[restoreIndex]
        val canvasReg = when (restoreInsn) {
            is FiveRegisterInstruction -> {
                check(restoreInsn.registerCount == 1) {
                    "Unexpected Canvas.restore() arity in ChatRow.onDraw: ${restoreInsn.registerCount}"
                }
                restoreInsn.registerC
            }
            is RegisterRangeInstruction -> {
                check(restoreInsn.registerCount == 1) {
                    "Unexpected Canvas.restore()/range arity in ChatRow.onDraw: ${restoreInsn.registerCount}"
                }
                restoreInsn.startRegister
            }
            else -> error("Unsupported Canvas.restore() instruction format in ChatRow.onDraw: ${restoreInsn.opcode}")
        }
        // High-register & D8-clobber-safe hook: replace Canvas.restore() with a 1-arg range call first
        // (preserving instruction indices), then capture `this` (p0) at method entry index 0 where p0 is guaranteed live.
        drawRow.replaceInstruction(
            restoreIndex,
            "invoke-static/range {v$canvasReg .. v$canvasReg}, $CHAT_AVATAR_COMET->drawActiveRowAvatarAndRestore(Landroid/graphics/Canvas;)V",
        )
        drawRow.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $CHAT_AVATAR_COMET->beginRowDraw(Landroid/view/View;)V",
        )

        // Structurally resolve NormalMsgModuleView's row-node builder, base node type, and avatar module type
        // from the unique call to TabMsgCommonItemModuleView.setMAvatar(AvatarModule)V (zero hardcoded R8 names).
        val normalRow = mutableClassDefBy(NORMAL_MSG_MODULE_VIEW)
        val rowAndSetAvatar = normalRow.methods.mapNotNull { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val idx = insns.indexOfFirst { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
                ref.definingClass == COMMON_ITEM_MODULE_VIEW &&
                    ref.name == "setMAvatar" &&
                    ref.parameterTypes.size == 1 &&
                    ref.returnType == "V"
            }
            if (idx < 0) null else Triple(method, insns, idx)
        }.single()
        val (createRow, createInsns, setAvatarIdx) = rowAndSetAvatar
        val baseNodeType = createRow.returnType
        val setAvatarInsn = createInsns[setAvatarIdx]
        val setAvatarRef = (setAvatarInsn as ReferenceInstruction).reference as MethodReference
        val avatarType = setAvatarRef.parameterTypes.single().toString()
        val markCallSmali = when (setAvatarInsn) {
            is FiveRegisterInstruction -> {
                check(setAvatarInsn.registerCount == 2) {
                    "Unexpected setMAvatar arity in NormalMsgModuleView: ${setAvatarInsn.registerCount}"
                }
                "invoke-static {v${setAvatarInsn.registerC}, v${setAvatarInsn.registerD}}, " +
                    "$CHAT_AVATAR_COMET->markListAvatar(Landroid/view/View;Ljava/lang/Object;)V"
            }
            is RegisterRangeInstruction -> {
                check(setAvatarInsn.registerCount == 2) {
                    "Unexpected setMAvatar/range arity in NormalMsgModuleView: ${setAvatarInsn.registerCount}"
                }
                val start = setAvatarInsn.startRegister
                "invoke-static/range {v$start .. v${start + 1}}, " +
                    "$CHAT_AVATAR_COMET->markListAvatar(Landroid/view/View;Ljava/lang/Object;)V"
            }
            else -> error("Unsupported setMAvatar instruction format: ${setAvatarInsn.opcode}")
        }
        createRow.addInstructions(setAvatarIdx + 1, markCallSmali)

        // Structurally resolve the avatar module's draw(Canvas)V method by its super draw delegation
        // (walking the superclass chain because R8 may bind invoke-super directly to baseNodeType).
        val avatarModule = mutableClassDefBy(avatarType)
        val avatarSuperChain = buildSet {
            var cursor = avatarModule.superclass
            while (cursor != null && cursor != "Ljava/lang/Object;") {
                add(cursor)
                cursor = app.morphe.patcher.patch.classDefByOrNull(cursor)?.superclass
            }
        }
        check(avatarSuperChain.isNotEmpty()) { "Avatar module $avatarType has no superclass" }
        val baseNodeFields = classDefBy(baseNodeType).fields
            .filter { it.type == "I" }
            .map { it.name }
            .toSet()
        check("l" in baseNodeFields && "m" in baseNodeFields) {
            "Expected int bounds fields l/m on $baseNodeType, found $baseNodeFields"
        }
        val drawAndSuperIdx = avatarModule.methods.mapNotNull { method ->
            if (method.parameterTypes.map(CharSequence::toString) != listOf("Landroid/graphics/Canvas;") ||
                method.returnType != "V"
            ) {
                return@mapNotNull null
            }
            val insns = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val idx = insns.indexOfFirst { ins ->
                if (ins.opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER &&
                    ins.opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER_RANGE
                ) {
                    return@indexOfFirst false
                }
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
                ref.definingClass in avatarSuperChain &&
                    ref.name == method.name &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;") &&
                    ref.returnType == "V"
            }
            if (idx < 0) null else method to idx
        }.single()
        val (drawAvatar, drawChildrenIdx) = drawAndSuperIdx
        // Zero-scratch, high-register-safe hook: pass contiguous {p0 .. p1} directly when unclobbered,
        // or capture {p0 .. p1} at entry index 0 and invoke 0-arg drawActiveListAvatar() after super.draw().
        if (!app.zaxor.patches.shared.isParamRegisterClobbered(drawAvatar, 0, 1)) {
            drawAvatar.addInstructions(
                drawChildrenIdx + 1,
                "invoke-static/range {p0 .. p1}, $CHAT_AVATAR_COMET->drawListAvatar(Ljava/lang/Object;Landroid/graphics/Canvas;)V",
            )
        } else {
            drawAvatar.addInstructions(
                drawChildrenIdx + 1,
                "invoke-static {}, $CHAT_AVATAR_COMET->drawActiveListAvatar()V",
            )
            drawAvatar.addInstructions(
                0,
                "invoke-static/range {p0 .. p1}, $CHAT_AVATAR_COMET->beginListAvatarDraw(Ljava/lang/Object;Landroid/graphics/Canvas;)V",
            )
        }

        registerHooks(PatchId.CHAT_AVATAR_COMET, drawRow, createRow, drawAvatar)
        attachZaxorSettings("attachAvatarComet")
    }
}
