/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/widget/CleanMinimalWidgetPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Minimalist Home-Screen Widget customizer patch

package app.zaxor.patches.locket.widget

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_CLEAN_WIDGET_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.smaliRegisterName
import app.zaxor.patches.locket.shared.LocketPolicyKernel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val REMOTE_VIEWS_TYPE = "Landroid/widget/RemoteViews;"
private const val APP_WIDGET_MANAGER_TYPE = "Landroid/appwidget/AppWidgetManager;"
private const val BITMAP_TYPE = "Landroid/graphics/Bitmap;"

private val widgetUpdateApplyFingerprint = Fingerprint(
    returnType = BITMAP_TYPE,
    filters = listOf(
        methodCall(
            definingClass = REMOTE_VIEWS_TYPE,
            name = "setOnClickPendingIntent",
        ),
        methodCall(
            definingClass = APP_WIDGET_MANAGER_TYPE,
            name = "updateAppWidget",
        ),
    ),
)

// Native 2.2.3+ leaf RemoteViews renderer (runs BEFORE API 31+ wraps leaves in RemoteViews(Map<SizeF, RemoteViews>),
// avoiding UnsupportedOperationException when mutating widget RemoteViews on Android 12–17).
private val widgetLeafRenderFingerprint = Fingerprint(
    returnType = REMOTE_VIEWS_TYPE,
    filters = listOf(
        methodCall(
            definingClass = REMOTE_VIEWS_TYPE,
            name = "setImageViewBitmap",
        ),
        methodCall(
            definingClass = REMOTE_VIEWS_TYPE,
            name = "setOnClickPendingIntent",
        ),
    ),
)

/**
 * Attachment: Dynamically locates Locket's widget update method that invokes
 * its renderer (`->(?, RemoteViews, I, I)V`) immediately before `AppWidgetManager.updateAppWidget(I, RemoteViews)V`.
 * Mechanism: Reads the renderer's `Context` field into dead local `v1` and calls
 * `LocketCleanWidget.apply(Context, RemoteViews)` right before `updateAppWidget`, selectively hiding
 * captions, sender avatar, unread/streak badges, or frame overlays by resource name.
 * Constraint: Zero hardcoded R8 names or resource IDs; live toggleable with instant widget refresh.
 */
internal val cleanMinimalWidgetPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val hideCaptions by booleanOption(
        key = "hideCaptions",
        default = true,
        title = "Hide widget captions & overlays",
        description = "Hides text, music, weather, location, and review overlays on the home-screen widget.",
        required = false,
    )

    val hideSenderAvatar by booleanOption(
        key = "hideSenderAvatar",
        default = false,
        title = "Hide sender avatar badge",
        description = "Hides the sender's circular profile photo in the bottom-left corner of the widget.",
        required = false,
    )

    val hideBadges by booleanOption(
        key = "hideBadges",
        default = true,
        title = "Hide unread & streak badges",
        description = "Hides the top-right unread count pill and top-left streak flame badge on the widget.",
        required = false,
    )

    val hideFrame by booleanOption(
        key = "hideFrame",
        default = false,
        title = "Hide decorative widget frame",
        description = "Strips decorative seasonal/Gold borders around the home-screen widget photo.",
        required = false,
    )

    execute {
        LocketPolicyKernel.bindFeatureOptionsPolicy(
            featureId = PatchFeatureId.CLEAN_MINIMAL_WIDGET,
            PatchOptionId.WIDGET_HIDE_CAPTIONS to (hideCaptions ?: true).toString(),
            PatchOptionId.WIDGET_HIDE_SENDER_AVATAR to (hideSenderAvatar ?: false).toString(),
            PatchOptionId.WIDGET_HIDE_BADGES to (hideBadges ?: true).toString(),
            PatchOptionId.WIDGET_HIDE_FRAME to (hideFrame ?: false).toString(),
        )

        // Dynamically locate the Locket widget update helper calling renderer->render(..., RemoteViews, I, I)V
        // immediately before AppWidgetManager.updateAppWidget(I, RemoteViews)V (RN 1.247.x), or hook the
        // Native 2.2.3+ leaf RemoteViews renderer BEFORE API 31+ packs leaves into RemoteViews(Map<SizeF, RemoteViews>).
        val mutableMethod = widgetUpdateApplyFingerprint.methodOrNull
        if (mutableMethod == null) {
            val leafMethod = widgetLeafRenderFingerprint.methodOrNull
            if (leafMethod != null) {
                val leafInsns = leafMethod.instructions.toList()
                var hookedReturns = 0
                for (i in leafInsns.indices.reversed()) {
                    val insn = leafInsns[i]
                    if (insn.opcode != Opcode.RETURN_OBJECT) continue
                    val retReg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    val retName = leafMethod.smaliRegisterName(retReg)
                    val call = if (retReg < 16) {
                        "invoke-static {$retName}, $LOCKET_CLEAN_WIDGET_CLASS->applyLeafRemoteViews($REMOTE_VIEWS_TYPE)V"
                    } else {
                        "invoke-static/range {$retName .. $retName}, $LOCKET_CLEAN_WIDGET_CLASS->applyLeafRemoteViews($REMOTE_VIEWS_TYPE)V"
                    }
                    leafMethod.addInstructions(i, call)
                    hookedReturns++
                }
                if (hookedReturns > 0) {
                    return@execute
                }
            }
            val candidateTypes = mutableListOf<String>()
            classDefForEach { cls ->
                if (cls.type.startsWith("Lapp/zaxor/extension/")) return@classDefForEach
                val hasCall = cls.methods.any { m ->
                    m.implementation?.instructions?.any { isUpdateAppWidgetAny(it) } == true
                }
                if (hasCall) candidateTypes.add(cls.type)
            }
            for (type in candidateTypes) {
                val mCls = mutableClassDefBy(type)
                for (m in mCls.methods) {
                    val impl = m.implementation ?: continue
                    val list = impl.instructions.toList()
                    for (i in list.indices.reversed()) {
                        val insn = list[i]
                        if (!isUpdateAppWidgetAny(insn)) continue
                        val replacement = when (insn) {
                            is FiveRegisterInstruction -> {
                                val r0 = m.smaliRegisterName(insn.registerC)
                                val r1 = m.smaliRegisterName(insn.registerD)
                                val r2 = m.smaliRegisterName(insn.registerE)
                                "invoke-static {$r0, $r1, $r2}, $LOCKET_CLEAN_WIDGET_CLASS->updateAppWidget(${APP_WIDGET_MANAGER_TYPE}I$REMOTE_VIEWS_TYPE)V"
                            }
                            is RegisterRangeInstruction -> {
                                val first = m.smaliRegisterName(insn.startRegister)
                                val last = m.smaliRegisterName(insn.startRegister + insn.registerCount - 1)
                                "invoke-static/range {$first .. $last}, $LOCKET_CLEAN_WIDGET_CLASS->updateAppWidget(${APP_WIDGET_MANAGER_TYPE}I$REMOTE_VIEWS_TYPE)V"
                            }
                            else -> null
                        } ?: continue
                        m.replaceInstruction(i, replacement)
                    }
                }
            }
            return@execute
        }
        val insns = mutableMethod.instructions
        val updateIdx = insns.indexOfFirst { isUpdateAppWidget(it) }
        if (updateIdx <= 0) {
            throw PatchException("Could not locate AppWidgetManager.updateAppWidget call in ${mutableMethod.definingClass}->${mutableMethod.name}.")
        }
        val prevInsn = insns[updateIdx - 1]
        val prevRef = (prevInsn as? ReferenceInstruction)?.reference as? MethodReference
            ?: throw PatchException("Missing renderer call before AppWidgetManager.updateAppWidget.")
        if (prevInsn.opcode != Opcode.INVOKE_VIRTUAL || prevInsn !is FiveRegisterInstruction) {
            throw PatchException("Unexpected widget renderer instruction opcode: ${prevInsn.opcode}.")
        }
        if (prevRef.parameterTypes.size != 4 || prevRef.parameterTypes[1].toString() != REMOTE_VIEWS_TYPE) {
            throw PatchException("Unexpected widget renderer signature: $prevRef.")
        }

        val updateInsn = insns[updateIdx] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected AppWidgetManager.updateAppWidget instruction format.")
        val rvReg = updateInsn.registerE
        val rendererReg = prevInsn.registerC
        val rendererClass = mutableClassDefBy(prevRef.definingClass)
        val ctxField = rendererClass.fields.firstOrNull { it.type == CONTEXT_TYPE }
            ?: throw PatchException("Could not locate Context field on widget renderer ${prevRef.definingClass}.")

        if (rvReg > 15 || rendererReg > 15) {
            throw PatchException("Widget registers exceed 4-bit invoke limit (rv=$rvReg, renderer=$rendererReg).")
        }

        // Dynamically choose a verified-dead local register (0..15) not referenced by updateAppWidget,
        // any tail instruction, or any backward-branch target reachable from the tail.
        val liveRegs = mutableSetOf(
            updateInsn.registerC,
            updateInsn.registerD,
            updateInsn.registerE,
            rendererReg,
        )
        var scanStart = updateIdx
        var hasBackwardBranch = false
        for (i in updateIdx until insns.size) {
            val ins = insns[i]
            if (ins is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction && ins.codeOffset < 0) {
                hasBackwardBranch = true
                break
            }
        }
        if (hasBackwardBranch) {
            scanStart = 0
        }
        for (tailInsn in insns.subList(scanStart, insns.size)) {
            collectReferencedRegisters(tailInsn, liveRegs)
        }
        val maxLocal = minOf(16, mutableMethod.localRegisterCount())
        val scratchReg = (0 until maxLocal).firstOrNull { it !in liveRegs }
            ?: throw PatchException(
                "No verified-dead local register < 16 available before updateAppWidget in ${mutableMethod.definingClass}->${mutableMethod.name}.",
            )

        val scratchName = mutableMethod.smaliRegisterName(scratchReg)
        val rvName = mutableMethod.smaliRegisterName(rvReg)
        val rendererName = mutableMethod.smaliRegisterName(rendererReg)
        mutableMethod.addInstructions(
            updateIdx,
            """
                iget-object $scratchName, $rendererName, ${prevRef.definingClass}->${ctxField.name}:$CONTEXT_TYPE
                invoke-static {$scratchName, $rvName}, $LOCKET_CLEAN_WIDGET_CLASS->apply($CONTEXT_TYPE$REMOTE_VIEWS_TYPE)V
            """.trimIndent(),
        )
    }
}

private fun collectReferencedRegisters(insn: Instruction, out: MutableSet<Int>) {
    val opName = insn.opcode.name
    val isWide = opName.contains("_WIDE") || opName.contains("_LONG") || opName.contains("_DOUBLE") ||
        opName.contains("LONG_") || opName.contains("DOUBLE_")
    fun mark(reg: Int) {
        out.add(reg)
        if (isWide) out.add(reg + 1)
    }
    when (insn) {
        is FiveRegisterInstruction -> {
            val count = insn.registerCount
            if (count >= 1) out.add(insn.registerC)
            if (count >= 2) out.add(insn.registerD)
            if (count >= 3) out.add(insn.registerE)
            if (count >= 4) out.add(insn.registerF)
            if (count >= 5) out.add(insn.registerG)
        }
        is RegisterRangeInstruction -> {
            for (r in insn.startRegister until insn.startRegister + insn.registerCount) {
                out.add(r)
            }
        }
        is ThreeRegisterInstruction -> {
            mark(insn.registerA)
            mark(insn.registerB)
            mark(insn.registerC)
        }
        is TwoRegisterInstruction -> {
            mark(insn.registerA)
            mark(insn.registerB)
        }
        is OneRegisterInstruction -> {
            mark(insn.registerA)
        }
    }
}

private fun isUpdateAppWidget(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean {
    if (insn.opcode != Opcode.INVOKE_VIRTUAL) return false
    return isUpdateAppWidgetRef(insn)
}

private fun isUpdateAppWidgetAny(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean {
    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    return isUpdateAppWidgetRef(insn)
}

private fun isUpdateAppWidgetRef(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean {
    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == APP_WIDGET_MANAGER_TYPE &&
        ref.name == "updateAppWidget" &&
        ref.parameterTypes.size == 2 &&
        ref.parameterTypes[0].toString() == "I" &&
        ref.parameterTypes[1].toString() == REMOTE_VIEWS_TYPE
}
