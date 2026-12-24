package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The profile Posts tab's flair/filter row, which paints the body background color behind the pill. */
internal object FlairFilterBarFingerprint : Fingerprint(strings = listOf("filter_flair_list"))

/** The shared sort bar drawn above History, Hidden, Upvoted, Downvoted and Comments rows. */
internal object SortBarFingerprint : Fingerprint(strings = listOf("sort_bar"))

/** The Saved tab bar holding the Posts / Comments dropdown button. */
internal object SavedBarFingerprint : Fingerprint(strings = listOf("saved_content_view_switch"))

/** Gives the bars room for our buttons, and hides the view toggle on Comments. */
internal fun installBarChrome() {
    val bodyColor = resolveBodyColor()
    patchSortBar(bodyColor)
    patchSavedBar(bodyColor)
}

private data class PaletteColorCall(val opcode: Opcode, val method: MethodReference)

private fun resolveBodyColor(): PaletteColorCall {
    val insns = FlairFilterBarFingerprint.match().method.instructions.toList()
    val tagIdx = insns.indexOfFirst {
        it.opcode == Opcode.CONST_STRING && (it as ReferenceInstruction).reference.toString() == "filter_flair_list"
    }
    check(tagIdx > 0) { "Flair filter bar tag not found" }
    val bgCallIdx = (tagIdx - 1 downTo 0).first { i ->
        val insn = insns[i]
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC && ref != null &&
            ref.parameterTypes.size == 3 &&
            ref.parameterTypes[1].toString() == "J" &&
            ref.parameterTypes[0].toString() == ref.returnType
    }
    val colorIdx = (bgCallIdx - 1 downTo 0).first { i ->
        val insn = insns[i]
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_INTERFACE) && ref != null &&
            ref.parameterTypes.isEmpty() && ref.returnType == "J"
    }
    val colorInsn = insns[colorIdx]
    return PaletteColorCall(colorInsn.opcode, (colorInsn as ReferenceInstruction).reference as MethodReference)
}

private data class BarChromeSites(
    val paletteCallIdx: Int,
    val paletteReg: Int,
    val colorReg: Int,
    val heightResultIdx: Int,
    val heightReg: Int,
    val heightModIdx: Int,
    val modInReg: Int,
    val modOutReg: Int,
    val modifierType: String,
)

private fun findBarChromeSites(insns: List<Instruction>, anchorTag: String, bodyColor: MethodReference): BarChromeSites {
    val tagIdx = insns.indexOfFirst {
        it.opcode == Opcode.CONST_STRING && (it as ReferenceInstruction).reference.toString() == anchorTag
    }
    check(tagIdx > 0) { "Bar tag $anchorTag not found" }
    val bgCallIdx = (tagIdx - 1 downTo 0).first { i ->
        val insn = insns[i]
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC && ref != null &&
            ref.parameterTypes.size == 3 &&
            ref.parameterTypes[1].toString() == "J" &&
            ref.parameterTypes[0].toString() == ref.returnType
    }
    val paletteCallIdx = (bgCallIdx - 1 downTo 0).first { i ->
        val insn = insns[i]
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_INTERFACE) && ref != null &&
            ref.definingClass == bodyColor.definingClass &&
            ref.parameterTypes.isEmpty() && ref.returnType == "J"
    }
    val paletteCall = insns[paletteCallIdx] as FiveRegisterInstruction
    val paletteReg = paletteCall.registerC
    val moveWide = insns[paletteCallIdx + 1]
    check(moveWide.opcode == Opcode.MOVE_RESULT_WIDE) { "Bar background color result changed shape for $anchorTag" }
    val colorReg = (moveWide as OneRegisterInstruction).registerA

    val heightCallIdx = (bgCallIdx + 1 until tagIdx).first { i ->
        val insn = insns[i]
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC && ref != null &&
            ref.parameterTypes.size == 2 &&
            ref.parameterTypes[1].toString() == "I" &&
            ref.returnType == "F"
    }
    val heightResult = insns[heightCallIdx + 1]
    check(heightResult.opcode == Opcode.MOVE_RESULT) { "Bar height result changed shape for $anchorTag" }
    val heightReg = (heightResult as OneRegisterInstruction).registerA
    val heightModIdx = (heightCallIdx + 2 until tagIdx).first { i ->
        val insn = insns[i]
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC && ref != null &&
            ref.parameterTypes.size == 2 &&
            ref.parameterTypes[1].toString() == "F" &&
            ref.parameterTypes[0].toString() == ref.returnType
    }
    val heightModMove = insns[heightModIdx + 1]
    check(heightModMove.opcode == Opcode.MOVE_RESULT_OBJECT) { "Bar height modifier changed shape for $anchorTag" }
    val modInReg = (insns[heightModIdx] as FiveRegisterInstruction).registerC
    val modOutReg = (heightModMove as OneRegisterInstruction).registerA
    val modifierType = ((insns[heightModIdx] as ReferenceInstruction).reference as MethodReference).returnType
    check(paletteReg <= 15 && heightReg <= 15 && modInReg <= 15 && modOutReg <= 15) {
        "Bar registers unsupported for $anchorTag"
    }
    return BarChromeSites(
        paletteCallIdx, paletteReg, colorReg, heightCallIdx + 1, heightReg,
        heightModIdx, modInReg, modOutReg, modifierType,
    )
}

private fun patchSortBar(bodyColor: PaletteColorCall) {
    val method = SortBarFingerprint.match().method
    val insns = method.instructions.toList()
    val sites = findBarChromeSites(insns, "sort_bar", bodyColor.method)
    val heightScratch = deadLowReg(insns, sites.heightModIdx + 2, setOf(sites.heightReg, sites.modInReg, sites.modOutReg))

    val viewModeCallIdx = insns.indexOfFirst { i ->
        val ref = (i as? ReferenceInstruction)?.reference as? MethodReference
        (i.opcode == Opcode.INVOKE_VIRTUAL || i.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            ref?.definingClass == VIEW_MODE_BUTTON && ref.name == "Content"
    }
    check(viewModeCallIdx >= 0) { "ListingViewModeButton.Content call not found in sort bar" }
    val viewModeCall = insns[viewModeCallIdx] as RegisterRangeInstruction
    val viewModeStart = viewModeCall.startRegister
    val composerReg = viewModeStart + 3
    val viewModeCallRegs = (viewModeStart until viewModeStart + viewModeCall.registerCount).toSet()
    val viewModeScratch = deadLowReg(insns, viewModeCallIdx + 1, viewModeCallRegs + composerReg)
    check(composerReg <= 15) { "Sort bar composer register unsupported" }

    val startGroupCall = insns.drop(viewModeCallIdx + 1).first { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_VIRTUAL && ref != null &&
            ref.parameterTypes.map(CharSequence::toString) == listOf("I") && ref.returnType == "V"
    }.let { (it as ReferenceInstruction).reference as MethodReference }
    val endGroupCall = insns.drop(viewModeCallIdx + 1).first { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_VIRTUAL && ref != null &&
            ref.definingClass == startGroupCall.definingClass &&
            ref.parameterTypes.map(CharSequence::toString) == listOf("Z") && ref.returnType == "V"
    }.let { (it as ReferenceInstruction).reference as MethodReference }

    // Apply in strictly descending instruction index order so earlier indices stay valid.
    // 1. Wrap ListingViewModeButton.Content in a balanced replace group, record its action for Filters → View,
    //    and skip the standalone button on Comments and on 3-button profile filter bars.
    method.addInstructions(
        viewModeCallIdx + 1,
        """
            const/4 v$viewModeScratch, 0x0
            invoke-virtual {v$composerReg, v$viewModeScratch}, $endGroupCall
        """.trimIndent(),
    )
    val endGroupStart = method.getInstruction(viewModeCallIdx + 1)
    method.addInstructions(
        viewModeCallIdx,
        """
            const v$viewModeScratch, 0x7462766d
            invoke-virtual {v$composerReg, v$viewModeScratch}, $startGroupCall
            invoke-static/range {v$viewModeStart .. v${viewModeStart + 1}}, $PILLS->setViewMode(Ljava/lang/Object;Ljava/lang/Object;)V
            invoke-static/range {p1 .. p1}, $PILLS->hidesViewMode(Ljava/lang/Object;)Z
            move-result v$viewModeScratch
            if-nez v$viewModeScratch, :tweakbox_skip_view_mode
        """.trimIndent(),
        ExternalLabel("tweakbox_skip_view_mode", endGroupStart),
    )

    // 2. Give the Comments tab a button: its rows carry no sort, for which Reddit draws none.
    val contentIdx = insns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && ref?.definingClass == SORT_BUTTON && ref.name == "Content"
    }
    val buttonReg = (insns[contentIdx] as RegisterRangeInstruction).startRegister
    val buttonCheck = (contentIdx downTo 0).first {
        insns[it].opcode == Opcode.IF_EQZ && (insns[it] as OneRegisterInstruction).registerA == buttonReg
    }
    val buttonScratch = deadLowReg(insns, buttonCheck + 1, setOf(buttonReg))
    check(contentIdx in 0 until viewModeCallIdx && buttonReg <= 15) { "Sort dropdown button call moved" }
    method.addInstructions(
        buttonCheck,
        """
            move-object/from16 v$buttonScratch, p1
            invoke-static {v$buttonReg, v$buttonScratch}, $PILLS->orButton(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$buttonReg
            check-cast v$buttonReg, $SORT_BUTTON
        """.trimIndent(),
    )

    // 3. Use heightIn(min = 52dp) instead of fixed 48dp height so scaled fonts never clip our pills.
    method.addInstructions(
        sites.heightModIdx,
        """
            invoke-static/range {p0 .. p1}, $PILLS->usesSortPill(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v$heightScratch
            if-eqz v$heightScratch, :tweakbox_keep_sort_height
            const/high16 v${sites.heightReg}, 0x42500000
            invoke-static {v${sites.modInReg}, v${sites.heightReg}}, $PILLS->barHeightIn(Ljava/lang/Object;F)Ljava/lang/Object;
            move-result-object v${sites.modOutReg}
            check-cast v${sites.modOutReg}, ${sites.modifierType}
            goto :tweakbox_after_sort_height
        """.trimIndent(),
        ExternalLabel("tweakbox_keep_sort_height", insns[sites.heightModIdx]),
        ExternalLabel("tweakbox_after_sort_height", insns[sites.heightModIdx + 2]),
    )
    paintBody(method, sites, bodyColor, "invoke-static/range {p0 .. p1}, $PILLS->usesSortPill(Ljava/lang/Object;Ljava/lang/Object;)Z")

    // 4. Tell our buttons what stands after them: parameters 5 and 8 show the moderator button and the overflow menu.
    check(
        method.parameterTypes.size == 13 &&
            listOf(4, 5, 7, 8).all { method.parameterTypes[it].toString() == "Z" } &&
            method.body.registerCount - 13 >= 3,
    ) { "Sort bar parameters changed" }
    method.addInstructions(
        0,
        """
            move-object/from16 v0, p1
            move/from16 v1, p4
            move/from16 v2, p7
            invoke-static {v0, v1, v2}, $PILLS->barButtons(Ljava/lang/Object;ZZ)V
        """.trimIndent(),
    )
}

/** Our strip replaces Saved's bar, so the bar gives up its room. */
private fun patchSavedBar(bodyColor: PaletteColorCall) {
    val method = SavedBarFingerprint.match().method
    val sites = findBarChromeSites(method.instructions.toList(), "saved_content_view_switch", bodyColor.method)
    method.addInstructions(
        sites.heightModIdx,
        """
            invoke-static/range {v${sites.heightReg} .. v${sites.heightReg}}, $PILLS->savedBarHeight(F)F
            move-result v${sites.heightReg}
        """.trimIndent(),
    )
}

/** Puts Reddit's page background behind a bar of ours in place of the grey one. */
private fun paintBody(method: MutableMethod, sites: BarChromeSites, bodyColor: PaletteColorCall, ours: String) {
    val color = sites.colorReg
    val scratch = deadLowReg(
        method.instructions.toList(), sites.paletteCallIdx + 2, setOf(sites.paletteReg, color, color + 1),
    )
    val native = method.getInstruction(sites.paletteCallIdx)
    val painted = method.getInstruction(sites.paletteCallIdx + 2)
    method.addInstructions(
        sites.paletteCallIdx,
        """
            $ours
            move-result v$scratch
            if-eqz v$scratch, :tweakbox_native_colour
            ${bodyColor.opcode.name} {v${sites.paletteReg}}, ${bodyColor.method}
            move-result-wide v$color
            goto :tweakbox_painted
        """.trimIndent(),
        ExternalLabel("tweakbox_native_colour", native),
        ExternalLabel("tweakbox_painted", painted),
    )
}

/** Finds a low register (v0..v15) unconditionally overwritten before any read in straight-line code. */
internal fun deadLowReg(insns: List<Instruction>, startIdx: Int, excluded: Set<Int>): Int {
    val read = mutableSetOf<Int>()
    for (i in startIdx until insns.size) {
        val insn = insns[i]
        when (insn.opcode) {
            Opcode.CONST, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST_HIGH16,
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS,
            Opcode.SGET, Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE, Opcode.SGET_CHAR,
            Opcode.SGET_OBJECT, Opcode.SGET_SHORT, Opcode.NEW_INSTANCE,
            Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT,
            -> {
                val dest = (insn as OneRegisterInstruction).registerA
                if (dest in 0..15 && dest !in excluded && dest !in read) return dest
            }
            Opcode.CONST_WIDE, Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE_HIGH16,
            Opcode.SGET_WIDE, Opcode.MOVE_RESULT_WIDE,
            -> {
                val dest = (insn as OneRegisterInstruction).registerA
                if (dest in 0..15 && dest !in excluded && dest !in read) return dest
                if (dest + 1 in 0..15 && dest + 1 !in excluded && dest + 1 !in read) return dest + 1
            }
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
            Opcode.IGET, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR,
            Opcode.IGET_OBJECT, Opcode.IGET_SHORT, Opcode.IGET_WIDE,
            -> {
                val two = insn as TwoRegisterInstruction
                read += two.registerB
                val dest = two.registerA
                if (dest in 0..15 && dest !in excluded && dest !in read) return dest
                if (insn.opcode == Opcode.IGET_WIDE && dest + 1 in 0..15 && dest + 1 !in excluded && dest + 1 !in read) {
                    return dest + 1
                }
            }
            Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16 -> {
                val two = insn as TwoRegisterInstruction
                read += two.registerB
                read += two.registerB + 1
                val dest = two.registerA
                if (dest in 0..15 && dest !in excluded && dest !in read) return dest
                if (dest + 1 in 0..15 && dest + 1 !in excluded && dest + 1 !in read) return dest + 1
            }
            Opcode.INVOKE_STATIC, Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_DIRECT, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_SUPER -> {
                val five = insn as FiveRegisterInstruction
                val regs = intArrayOf(five.registerC, five.registerD, five.registerE, five.registerF, five.registerG)
                for (r in 0 until minOf(five.registerCount, regs.size)) read += regs[r]
            }
            Opcode.INVOKE_STATIC_RANGE, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_DIRECT_RANGE,
            Opcode.INVOKE_INTERFACE_RANGE, Opcode.INVOKE_SUPER_RANGE,
            -> {
                val range = insn as RegisterRangeInstruction
                for (r in range.startRegister until range.startRegister + range.registerCount) read += r
            }
            else -> {
                if (insn is ThreeRegisterInstruction) {
                    read += insn.registerB
                    read += insn.registerC
                } else {
                    break
                }
            }
        }
    }
    error("No dead low register found starting at instruction $startIdx")
}
