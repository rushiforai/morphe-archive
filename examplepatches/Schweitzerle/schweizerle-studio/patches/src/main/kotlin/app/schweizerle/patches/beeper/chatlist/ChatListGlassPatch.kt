package app.schweizerle.patches.beeper.chatlist

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.schweizerle.patches.beeper.settings.EXTENSION_PACKAGE
import app.schweizerle.patches.beeper.settings.settingsPatch
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TINT_CLASS = "${EXTENSION_PACKAGE}RowTint;"
private const val GLASS_CLASS = "${EXTENSION_PACKAGE}RowGlass;"
private const val CHAT_ARGUMENT = 1

@Suppress("unused")
val chatListGlassPatch = patch(
    name = "Chat list glass",
    description = "Inbox materials, interactive particles, preference tiles and dropdown menus.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // Observe motion without replacing the event or the result of dispatchTouchEvent.
        InboxTouchFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, ${EXTENSION_PACKAGE}InboxFlow;->touch(Landroid/view/MotionEvent;)V",
        )
        val menus = "${EXTENSION_PACKAGE}MenuSurface;"
        fun markSurface(fingerprint: app.morphe.patcher.Fingerprint, field: String, hook: String, count: Int) {
            val method = fingerprint.method
            val code = method.implementation!!.instructions.toList()
            val end = if (fingerprint is DropdownCoverFingerprint)
                fingerprint.instructionMatches.single().index else code.size
            val start = if (fingerprint is DropdownCoverFingerprint) maxOf(0, end - 42) else 0
            val colors = (start until end).filter { at ->
                code[at].opcode == Opcode.IGET_WIDE &&
                    code[at].getReference<FieldReference>()?.toString() == "Lp82;->${field}:J"
            }
            if (colors.size != count) throw PatchException("Unexpected Beeper surfaces in $method")
            for (at in colors.asReversed()) {
                val reg = (code[at] as TwoRegisterInstruction).registerA
                method.addInstructions(at + 1, """
                    invoke-static/range { v$reg .. v${reg + 1} }, $menus->${hook}(J)J
                    move-result-wide v$reg
                """)
            }
        }
        markSurface(PreferenceSurfaceFingerprint, "D", "tile", 2)
        markSurface(BeeperPopupFingerprint, "D", "popup", 1)
        for (owner in listOf("Lgvb;", "Lmrd;", "Lnt8;")) {
            markSurface(DropdownCoverFingerprint(owner), "I", "cover", 1)
        }
        val capture = DropdownSurfaceFingerprint.instructionMatches.single()
        val background = capture.getInstruction<RegisterRangeInstruction>().startRegister + 6
        DropdownSurfaceFingerprint.method.addInstructions(capture.index, """
            invoke-static/range { v$background .. v${background + 1} }, $menus->popup(J)J
            move-result-wide v$background
        """)

        // The swipe background still fills the entire row when settled. Change only the
        // target colour in that branch. Keep Beeper's animation, actions and gesture handling.
        val swipe = InboxSwipeFingerprint.method
        val branches = InboxSwipeFingerprint.instructionMatches
        val code = swipe.implementation!!.instructions.toList()
        val idle = (branches[0].index + 1 until branches[1].index).singleOrNull { index ->
            val insn = code[index]
            insn.opcode == Opcode.IGET_WIDE &&
                insn.getReference<FieldReference>()?.let { it.name == "F" && it.type == "J" } == true
        } ?: throw PatchException("Missing unique settled inbox colour")
        val target = (code[idle] as TwoRegisterInstruction).registerA
        swipe.addInstructions(
            idle + 1,
            """
                invoke-static/range { v$target .. v${target + 1} }, $TINT_CLASS->settledColor(J)J
                move-result-wide v$target
            """,
        )

        val inbox = ActiveInboxFingerprint.method
        val index = ActiveInboxFingerprint.instructionMatches.single().index + 1
        val result = inbox.implementation!!.instructions.elementAt(index)
        if (result.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("Missing inbox list state")
        val state = (result as OneRegisterInstruction).registerA
        inbox.addInstructions(
            index + 1,
            "invoke-static/range { v$state .. v$state }, ${EXTENSION_PACKAGE}InboxFlow;->observe(Ljava/lang/Object;)V",
        )

        val method = ChatRowFingerprint.method
        val slot = ChatRowFingerprint.instructionMatches[0]
        val item = ChatRowFingerprint.instructionMatches[1]
        val itemParameters = item.instruction.getReference<MethodReference>()!!.parameterTypes
        if (itemParameters.firstOrNull()?.toString() != "J") {
            throw PatchException("The list item does not take a color first: $itemParameters")
        }

        // Later index first, so the earlier index stays valid.
        val color = item.getInstruction<RegisterRangeInstruction>().startRegister
        method.addInstructions(
            item.index,
            """
                invoke-static/range { v$color .. v${color + 1} }, $TINT_CLASS->tint(J)J
                move-result-wide v$color
            """,
        )

        // The row color carries a marker; rectangles drawn with it are replaced by the glass card.
        // The wrapper has no spare register, so the framework call itself is replaced by a call
        // with the same arguments that draws either the card or the original rectangle.
        val frameworkCall = ComposeDrawRectFingerprint.instructionMatches.last()
        val arguments = frameworkCall.getInstruction<RegisterRangeInstruction>()
        ComposeDrawRectFingerprint.method.replaceInstruction(
            frameworkCall.index,
            "invoke-static/range { v${arguments.startRegister} .. v${arguments.startRegister + 5} }, " +
                "$GLASS_CLASS->drawRect(Landroid/graphics/Canvas;FFFFLandroid/graphics/Paint;)V",
        )

        // Lines drawn on a row's canvas right after its card, such as the divider, are left out.
        val lineCall = ComposeDrawLineFingerprint.instructionMatches.last()
        val lineArguments = lineCall.getInstruction<RegisterRangeInstruction>()
        ComposeDrawLineFingerprint.method.replaceInstruction(
            lineCall.index,
            "invoke-static/range { v${lineArguments.startRegister} .. v${lineArguments.startRegister + 5} }, " +
                "$GLASS_CLASS->drawLine(Landroid/graphics/Canvas;FFFFLandroid/graphics/Paint;)V",
        )

        // The unread badge is a rounded shape drawn on the row's canvas; it is redrawn as glass.
        val roundRectCall = ComposeDrawRoundRectFingerprint.instructionMatches.last()
        val roundRectArguments = roundRectCall.getInstruction<RegisterRangeInstruction>()
        ComposeDrawRoundRectFingerprint.method.replaceInstruction(
            roundRectCall.index,
            "invoke-static/range { v${roundRectArguments.startRegister} .. v${roundRectArguments.startRegister + 7} }, " +
                "$GLASS_CLASS->drawRoundRect(Landroid/graphics/Canvas;FFFFFFLandroid/graphics/Paint;)V",
        )
        // Paths filled in a glass surface color (bubbles, say) get sheen and edge.
        val pathCall = ComposeDrawPathFingerprint.instructionMatches.last()
        val path = pathCall.getInstruction<FiveRegisterInstruction>()
        ComposeDrawPathFingerprint.method.replaceInstruction(
            pathCall.index,
            "invoke-static { v${path.registerC}, v${path.registerD}, v${path.registerE} }, " +
                "$GLASS_CLASS->drawPath(Landroid/graphics/Canvas;Landroid/graphics/Path;Landroid/graphics/Paint;)V",
        )

        val circleCall = ComposeDrawCircleFingerprint.instructionMatches.last()
        val circle = circleCall.getInstruction<FiveRegisterInstruction>()
        ComposeDrawCircleFingerprint.method.replaceInstruction(
            circleCall.index,
            "invoke-static { v${circle.registerC}, v${circle.registerD}, v${circle.registerE}, " +
                "v${circle.registerF}, v${circle.registerG} }, " +
                "$GLASS_CLASS->drawCircle(Landroid/graphics/Canvas;FFFLandroid/graphics/Paint;)V",
        )

        val url = slot.getInstruction<RegisterRangeInstruction>().startRegister + CHAT_ARGUMENT
        method.addInstructions(
            slot.index,
            "invoke-static/range { v$url .. v$url }, $TINT_CLASS->remember(Ljava/lang/Object;)V",
        )
    }
}
