package app.southstar21.patches.pinterest.misc.extension

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.southstar21.patches.pinterest.shared.BANNER_BAR
import app.southstar21.patches.pinterest.shared.BANNER_GAP
import app.southstar21.patches.pinterest.shared.BAR_CLASS
import app.southstar21.patches.pinterest.shared.BAR_DELAY_NAME
import app.southstar21.patches.pinterest.shared.BarAttachedFingerprint
import app.southstar21.patches.pinterest.shared.BarDispatchTouchFingerprint
import app.southstar21.patches.pinterest.shared.BarReservedHeightFingerprint
import app.southstar21.patches.pinterest.shared.BarSelectTabFingerprint
import app.southstar21.patches.pinterest.shared.ListPaddingFingerprint
import app.southstar21.patches.pinterest.shared.MainActivityCreateFingerprint
import app.southstar21.patches.pinterest.shared.MainActivitySetupFingerprint
import app.southstar21.patches.pinterest.shared.PageViewCreatedFingerprint
import app.southstar21.patches.pinterest.shared.SCROLL_DIRECTION_CLASS
import app.southstar21.patches.pinterest.shared.ScrollFadeFingerprint
import app.southstar21.patches.pinterest.shared.ScrollSlideFingerprint
import app.southstar21.patches.pinterest.shared.SettingsPageViewCreatedFingerprint
import app.southstar21.patches.pinterest.shared.hasString
import app.southstar21.patches.pinterest.shared.placesBoardBanner
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOOKS_CLASS = "Lapp/southstar21/extension/pinterest/PinterestHooks;"

/**
 * Bundles the Pinterest extension (extensions/pinterest) into the app and calls it from the main
 * activity's setup, the bottom bar, the room pages leave free for it, and the Settings page.
 */
val pinterestSharedExtensionPatch = bytecodePatch {
    extendWith("extensions/pinterest.mpe")

    execute {
        // The layout is there and nothing has looked into it yet: the floating bar's place goes in now.
        MainActivitySetupFingerprint.method.apply {
            val set = instructions.indexOfFirst { it.calls("setContentView", "I") }
            if (set < 0) throw PatchException("The main activity doesn't set its layout where it did")
            addInstruction(
                set + 1,
                "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->onPageSet(Landroid/app/Activity;)V",
            )
        }

        // Right after the bar's super call, before the first frame it's in.
        BarAttachedFingerprint.method.apply {
            val superCall = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE
            }
            if (superCall < 0) throw PatchException("The bar's onAttachedToWindow doesn't call super")
            addInstruction(
                superCall + 1,
                "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->onBarAttached(Landroid/view/ViewGroup;)V",
            )
        }

        // Once the new tab is marked, which is the second of the two calls.
        BarSelectTabFingerprint.method.apply {
            val marked = instructions.indexOfLast { it.calls("setSelected") }
            addInstruction(
                marked + 1,
                "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->onTabSelected(Landroid/view/ViewGroup;)V",
            )
        }

        // Before Pinterest's own handler, which sends touches between the tabs on to the page.
        BarDispatchTouchFingerprint.method.apply {
            if (implementation!!.registerCount - 2 < 1) throw PatchException("No free register in the bar's dispatchTouchEvent")
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $HOOKS_CLASS->onBarTouch(Landroid/view/ViewGroup;Landroid/view/MotionEvent;)I
                    move-result v0
                    if-ltz v0, :pinterest
                    return v0
                """,
                ExternalLabel("pinterest", instructions.first()),
            )
        }

        // Every background in the bar's class, its scrim among them. The calls have the same
        // registers, so replacing them moves nothing.
        var backgrounds = 0
        mutableClassDefBy(BAR_CLASS).methods.forEach { method ->
            if (method.implementation == null) return@forEach
            method.instructions.withIndex()
                .filter { (_, instruction) ->
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        instruction.calls("setBackground", "Landroid/graphics/drawable/Drawable;")
                }
                .map { it.index }
                .forEach { index ->
                    val call = method.instructions[index] as FiveRegisterInstruction
                    method.replaceInstruction(
                        index,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                            "$HOOKS_CLASS->setBarBackground(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V",
                    )
                    backgrounds++
                }
        }
        if (backgrounds == 0) throw PatchException("The bar sets no background")

        BarReservedHeightFingerprint.method.apply {
            if (!classDefBy(returnType).hasString("reservedHeight=")) {
                throw PatchException("Found another method than the one that works out the bar's room")
            }
            val result = instructions.indexOfFirst { it.calls("getHeight") } + 1
            val height = (instructions[result] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("The bar's height isn't read where it was")
            addInstructions(
                result + 1,
                """
                    invoke-static/range { v$height .. v$height }, $HOOKS_CLASS->reservedHeight(I)I
                    move-result v$height
                """,
            )
        }

        // The same five registers, so nothing moves: the list, then its four paddings.
        ListPaddingFingerprint.method.apply {
            val index = instructions.indexOfFirst { it.calls("setPaddingRelative") }
            val call = instructions[index] as? FiveRegisterInstruction
                ?: throw PatchException("The list's padding is set in another way")
            replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, " +
                    "v${call.registerG} }, $HOOKS_CLASS->setListPadding(Landroid/view/View;IIII)V",
            )
        }

        PageViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->onPageCreated(Landroid/view/View;)V",
        )

        // Scrolling down a page hides Pinterest's bar, unless ours has that to do. Bringing it back stays.
        ScrollFadeFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->scrollIsOurs()Z
                    move-result v0
                    if-eqz v0, :pinterest
                    return-void
                """,
                ExternalLabel("pinterest", instructions.first()),
            )
        }
        ScrollSlideFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    sget-object v0, $SCROLL_DIRECTION_CLASS->SCROLL_DIRECTION_UP:$SCROLL_DIRECTION_CLASS
                    if-ne p2, v0, :pinterest
                    invoke-static {}, $HOOKS_CLASS->scrollIsOurs()Z
                    move-result v0
                    if-eqz v0, :pinterest
                    return-void
                """,
                ExternalLabel("pinterest", instructions.first()),
            )
        }

        // The banner on a board stands over the bar: the bar's height and the gap, each read as a dimension.
        val banner = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            classDef.methods.filter { it.placesBoardBanner() }.forEach { banner += classDef.type to it }
        }
        if (banner.size != 2) throw PatchException("A board's banner is placed in ${banner.size} methods, not two")
        banner.forEach { (type, found) ->
            mutableClassDefBy(type).methods.first {
                it.name == found.name && it.returnType == found.returnType && it.parameterTypes == found.parameterTypes
            }.apply {
                instructions.withIndex().mapNotNull { (index, instruction) ->
                    val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.name
                    val hook = when (field) {
                        BANNER_GAP -> "$HOOKS_CLASS->bannerGap(F)F"
                        BANNER_BAR -> "$HOOKS_CLASS->bannerBar(F)F"
                        else -> return@mapNotNull null
                    }
                    if (!instructions[index + 1].calls("getDimension", "I")) {
                        throw PatchException("The banner's $field isn't read where it was")
                    }
                    index + 2 to hook
                }.asReversed().forEach { (result, hook) ->
                    val px = (instructions[result] as OneRegisterInstruction).registerA
                    addInstructions(
                        result + 1,
                        """
                            invoke-static/range { v$px .. v$px }, $hook
                            move-result v$px
                        """,
                    )
                }
            }
        }

        // First thing in there: Pinterest has colored the page by now, when it made the views.
        SettingsPageViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->onSettingsPage(Landroid/view/View;)V",
        )

        // How long the bar is put off: the one long number after the timer's name, 3 s.
        MainActivityCreateFingerprint.method.apply {
            val name = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == BAR_DELAY_NAME
            }
            val delay = (name + 1..name + 8).firstOrNull {
                (instructions.getOrNull(it) as? WideLiteralInstruction)?.wideLiteral == 3000L
            }
            if (name < 0 || delay == null) throw PatchException("The bar isn't put off where it was")
            val ms = (instructions[delay] as OneRegisterInstruction).registerA
            addInstructions(
                delay + 1,
                """
                    invoke-static/range { v$ms .. v${ms + 1} }, $HOOKS_CLASS->barDelay(J)J
                    move-result-wide v$ms
                """,
            )
        }
    }
}

/** Whether this calls a method [name], with these [parameters] if any are given. */
private fun Instruction.calls(name: String, vararg parameters: String): Boolean {
    val method = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return method.name == name &&
        (parameters.isEmpty() || method.parameterTypes.map { it.toString() } == parameters.toList())
}
