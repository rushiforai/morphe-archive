package app.template.patches.fctv33

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FCTV33
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PLAYER = "Lcom/rblive/common/widget/HLSVideoPlayer;"
private const val CONTROL = "Lcom/shuyu/gsyvideoplayer/video/base/GSYVideoControlView;"
private const val TYPE = "Lcom/shuyu/gsyvideoplayer/utils/GSYVideoType;"
private const val RENDER = "Lcom/shuyu/gsyvideoplayer/video/base/GSYTextureRenderView;"

private object GestureMethod : Fingerprint(
    definingClass = PLAYER, name = "touchSurfaceMoveFullLogic", returnType = "V", parameters = listOf("F", "F"),
)
private object BrightnessDialogMethod : Fingerprint(
    definingClass = "Lcom/shuyu/gsyvideoplayer/video/StandardGSYVideoPlayer;",
    name = "showBrightnessDialog", returnType = "V", parameters = listOf("F"),
)
private object AspectMethod : Fingerprint(
    definingClass = PLAYER, name = "checkScreenDimension\$lambda\$2", returnType = "V",
    parameters = listOf(PLAYER, "Landroid/view/View;"),
)

private fun methodRef(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
    (i as? ReferenceInstruction)?.reference as? MethodReference
private fun fieldRef(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
    (i as? ReferenceInstruction)?.reference as? FieldReference
private fun methodIs(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction, owner: String, name: String, ret: String, params: List<String>) =
    methodRef(i)?.let { it.definingClass == owner && it.name == name && it.returnType == ret && it.parameterTypes.map { p -> p.toString() } == params } == true
private fun fieldIs(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction, name: String) =
    fieldRef(i)?.let { it.definingClass == CONTROL && it.name == name && it.type == "Z" } == true &&
        (i as? TwoRegisterInstruction)?.let { it.registerA == 1 && it.registerB == 0 } == true

@Suppress("unused")
val fctv33SwipeControlsPatch = bytecodePatch(
    name = "Enable player swipe controls",
    description = "Swipe vertically on the left for brightness or the right for volume. Live-stream seeking remains disabled.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FCTV33)
    dependsOn(fctv33BrightnessInsetPatch)
    execute {
        check(packageMetadata.packageName == "com.fctv77.app" && packageMetadata.versionName == "3.0.324" && packageMetadata.versionCode == "324") { "Unsupported FCTV33 version." }
        // Brightness uses END gravity with an absolute screen X offset. Match the working
        // volume dialog's START gravity so both dialogs use the same origin.
        val brightness = BrightnessDialogMethod.method
        val bi = brightness.instructions.toList()
        val hits = bi.indices.filter { i ->
            val insn = bi[i]
            val value = (insn as? NarrowLiteralInstruction)?.narrowLiteral
            val next = bi.getOrNull(i + 1)
            val field = next?.let { fieldRef(it) }
            insn.opcode == Opcode.CONST && (value == 0x800035 || value == 0x800033) &&
                (insn as? OneRegisterInstruction)?.registerA == 2 && next?.opcode == Opcode.IPUT &&
                (next as? TwoRegisterInstruction)?.let { it.registerA == 2 && it.registerB == 0 } == true &&
                field?.definingClass == "Landroid/view/WindowManager\$LayoutParams;" && field.name == "gravity" && field.type == "I"
        }
        check(brightness.implementation?.registerCount == 6 && hits.size == 1) { "Unexpected brightness dialog position; refusing to patch." }
        val idx = hits.single()
        if ((bi[idx] as NarrowLiteralInstruction).narrowLiteral == 0x800035) brightness.replaceInstruction(idx, "const v2, 0x800033")
        val method = GestureMethod.method
        val ins = method.instructions.toList()
        check(method.implementation?.registerCount == 3 && method.implementation?.tryBlocks?.isEmpty() == true) { "Unexpected gesture method frame." }
        val common = ins.size in listOf(4, 6) && ins[0].opcode == Opcode.INVOKE_SUPER &&
            methodIs(ins[0], CONTROL, "touchSurfaceMoveFullLogic", "V", listOf("F", "F")) &&
            (ins[0] as? FiveRegisterInstruction)?.let { it.registerCount == 3 && it.registerC == 0 && it.registerD == 1 && it.registerE == 2 } == true &&
            ins[1].opcode == Opcode.CONST_4 && (ins[1] as? OneRegisterInstruction)?.registerA == 1 &&
            (ins[1] as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
            ins[2].opcode == Opcode.IPUT_BOOLEAN && fieldIs(ins[2], "mChangePosition") && ins.last().opcode == Opcode.RETURN_VOID
        check(common) { "Unexpected FCTV33 gesture method; refusing to patch." }
        if (ins.size == 4) return@execute
        check(ins[3].opcode == Opcode.IPUT_BOOLEAN && fieldIs(ins[3], "mChangeVolume") &&
            ins[4].opcode == Opcode.IPUT_BOOLEAN && fieldIs(ins[4], "mBrightness")) { "Unexpected gesture flags; refusing to patch." }
        val owner = mutableClassDefBy(PLAYER)
        val target = owner.methods.single { it.name == "touchSurfaceMoveFullLogic" && it.parameterTypes.map { p -> p.toString() } == listOf("F", "F") && it.returnType == "V" }
        target.replaceWithCleanBody(owner, 3, smaliBody = """
            invoke-super {p0, p1, p2}, $CONTROL->touchSurfaceMoveFullLogic(FF)V
            const/4 p1, 0x0
            iput-boolean p1, p0, $CONTROL->mChangePosition:Z
            return-void
        """)
    }
}

@Suppress("unused")
val fctv33FitVideoPatch = bytecodePatch(
    name = "Fit or stretch video in fullscreen",
    description = "The expansion button switches between fit and stretch without cropping. Stretch may distort the picture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FCTV33)
    execute {
        check(packageMetadata.packageName == "com.fctv77.app" && packageMetadata.versionName == "3.0.324" && packageMetadata.versionCode == "324") { "Unsupported FCTV33 version." }
        val method = AspectMethod.method
        val ins = method.instructions.toList()
        check(method.implementation?.registerCount == 2 && method.implementation?.tryBlocks?.isEmpty() == true) { "Unexpected aspect method frame." }
        val oldFit = ins.size == 4 && ins[0].opcode == Opcode.CONST_4 &&
            (ins[0] as? OneRegisterInstruction)?.registerA == 1 && (ins[0] as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
            ins[1].opcode == Opcode.INVOKE_STATIC && methodIs(ins[1], TYPE, "setShowType", "V", listOf("I")) &&
            (ins[1] as? FiveRegisterInstruction)?.let { it.registerCount == 1 && it.registerC == 1 } == true &&
            ins[2].opcode == Opcode.INVOKE_VIRTUAL && methodIs(ins[2], RENDER, "changeTextureViewShowType", "V", emptyList()) &&
            (ins[2] as? FiveRegisterInstruction)?.let { it.registerCount == 1 && it.registerC == 0 } == true && ins[3].opcode == Opcode.RETURN_VOID
        val toggle = ins.size == 10 && ins.map { it.opcode } == listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.CONST_4, Opcode.INVOKE_STATIC, Opcode.GOTO, Opcode.CONST_4, Opcode.INVOKE_STATIC, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) &&
            methodIs(ins[0], TYPE, "getShowType", "I", emptyList()) &&
            methodIs(ins[4], TYPE, "setShowType", "V", listOf("I")) && methodIs(ins[7], TYPE, "setShowType", "V", listOf("I")) &&
            methodIs(ins[8], RENDER, "changeTextureViewShowType", "V", emptyList()) &&
            (ins[6] as? NarrowLiteralInstruction)?.narrowLiteral == 0
        val newToggle = ins.size == 9 && ins.map { it.opcode } == listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.CONST_4, Opcode.GOTO, Opcode.CONST_4, Opcode.INVOKE_STATIC, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) &&
            methodIs(ins[0], TYPE, "getShowType", "I", emptyList()) && (ins[3] as? NarrowLiteralInstruction)?.narrowLiteral == -4 &&
            (ins[5] as? NarrowLiteralInstruction)?.narrowLiteral == 0 && methodIs(ins[6], TYPE, "setShowType", "V", listOf("I")) &&
            methodIs(ins[7], RENDER, "changeTextureViewShowType", "V", emptyList())
        if (newToggle) return@execute
        check(oldFit || toggle) { "Unexpected aspect toggle; refusing to patch." }
        if (toggle && (ins[3] as? NarrowLiteralInstruction)?.narrowLiteral == -4) return@execute
        check(oldFit || (ins[3] as? NarrowLiteralInstruction)?.narrowLiteral == 4) { "Unexpected aspect mode; refusing to patch." }
        val owner = mutableClassDefBy(PLAYER)
        val target = owner.methods.single { it.name == "checkScreenDimension\$lambda\$2" && it.parameterTypes.map { p -> p.toString() } == listOf(PLAYER, "Landroid/view/View;") && it.returnType == "V" }
        target.replaceWithCleanBody(owner, 2, smaliBody = """
            invoke-static {}, $TYPE->getShowType()I
            move-result p1
            if-nez p1, :fit
            const/4 p1, -0x4
            goto :apply
            :fit
            const/4 p1, 0x0
            :apply
            invoke-static {p1}, $TYPE->setShowType(I)V
            invoke-virtual {p0}, $RENDER->changeTextureViewShowType()V
            return-void
        """)
    }
}
