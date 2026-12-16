package app.template.patches.mxplayer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.template.patches.shared.Constants.COMPATIBILITY_MX_PLAYER_AD
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val ACTIVITY_SCREEN_CLASS = "Lcom/mxtech/videoplayer/ActivityScreen;"
private const val TOP_LAYOUT_TYPE = "Lcom/mxtech/videoplayer/ActivityScreen\$TopLayout;"
private const val SCREEN_TOOLBAR_CLASS = "Lcom/mxtech/videoplayer/widget/ScreenToolbar;"
private const val ITEM_CLICK_CLASS = "Lcom/mxtech/videoplayer/widget/b;"
private const val TOOLS_ADAPTER_CLASS = "Leol;"
private const val CHEVRON_HOLDER_CLASS = "Lznl;"

private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"
private const val RECYCLER_LM = "Landroidx/recyclerview/widget/RecyclerView\$g;"
private const val GRID_LM = "Landroidx/recyclerview/widget/GridLayoutManager;"
private const val LINEAR_LM = "Landroidx/recyclerview/widget/LinearLayoutManager;"
private const val REL_PARAMS = "Landroid/widget/RelativeLayout\$LayoutParams;"
private const val VIEW_CLASS = "Landroid/view/View;"

private const val YNL_TYPE_B = "Lynl;->b:B"

/**
 * Playback-screen polish — the original immersive behaviour (phone-confirmed v1),
 * no options.
 *
 * Issue 1 — bars on tap. ActivityScreen.i9(Z)V is the only system-UI writer in
 * the player, but stock can skip its setSystemUiVisibility call entirely (a
 * -1 sentinel guard and early jumps past the whole flag block), so OR-ing the
 * hide flags at the call site is not enough: the second tap let the bars back
 * in. Instead the edit forces the flags on the way OUT — every path of i9
 * converges on its single return-void, and at both entry edges to that return
 * p0 is still `this`: the early goto/16, and the flag tail before getWindow
 * overwrites p0. Each site ORs the current flags with 0xE06 (FULLSCREEN |
 * HIDE_NAVIGATION | IMMERSIVE | LAYOUT_FULLSCREEN | LAYOUT_HIDE_NAVIGATION):
 * a tap shows only the playback controls, the notification and navigation
 * bars stay hidden, and IMMERSIVE stops touch-reveals. Anchors are
 * pattern-based (branch-then-goto/16; if-eqz p1 followed by the H(TopLayout)
 * iget), v3/v4 are dead at both sites, and each insert throws unless its
 * pattern matches exactly once.
 *
 * Issue 2 — compact marquee title. Prologue at the head of
 * ScreenToolbar.x(View, Tuk), which every layout pass runs on the toolbar
 * itself (p1 == p0) before recursing into children: single line + marquee
 * (forever) + selected + includeFontPadding=false + padding normalised,
 * matching mpvRx. InlineSmaliCompiler emits only v0..v15, so both params must
 * land in 7..14 (p0 = rc-3, p1 = rc-2); any other layout fails closed.
 * Locals v0..v6 only — the p-refs are never rewritten.
 *
 * Removed at the user's request (2026-12): the mpvRx tools overlay (chevron
 * handle, grid drawer, back-to-close) and the white-space strip switch. The
 * patch ships with no options at all.
 */
@Suppress("unused")
val polishPlaybackScreenPatch = bytecodePatch(
    name = "Immersive playback",
    description = "Keeps the notification and navigation bars hidden during playback — a tap only shows the playback controls — with a compact single-line scrolling (marquee) title.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MX_PLAYER_AD)
    dependsOn(mxIntegrityCorePatch)
    extendWith("extensions/mxplayer.mpe")

    execute {
        mxSelections.add("playback")
        if (mxAlreadyPatched) return@execute

        // --- Edit 1: system bars. i9 is the player's only system-UI writer,
        // but stock can skip its setSystemUiVisibility call (the -1 sentinel
        // guard) or jump straight past the flag block, so an OR at the call
        // site is not enough — the second tap let the bars back in. Force the
        // hide flags on the way OUT instead: every path converges on i9's
        // single return-void, and at both entry edges p0 is still `this`.
        // v3/v4 are dead at both sites; p0 is not overwritten before them.
        val activityScreen = mutableClassDefBy(ACTIVITY_SCREEN_CLASS)
        val i9 = activityScreen.requireMethod("i9", "V", listOf("Z"))
        val insns = i9.instructions

        val retIdx = insns.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
        if (retIdx <= 0 || retIdx != insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }) {
            throw PatchException(
                "Playback polish: ActivityScreen.i9 must have exactly one return-void",
            )
        }
        val p1Reg = (i9.implementation?.registerCount ?: 0) - 1
        val branchOps = setOf(
            Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE,
            Opcode.IF_GT, Opcode.IF_LE, Opcode.IF_EQZ, Opcode.IF_NEZ,
        )
        // Site A: the early goto/16 that jumps straight to the return; the
        // only goto/16 preceded by a branch (the other two follow moves).
        val gotoIdx = (1 until retIdx).firstOrNull { i ->
            insns[i].opcode == Opcode.GOTO_16 &&
                insns.take(i).lastOrNull()?.opcode in branchOps
        } ?: throw PatchException(
            "Playback polish: early return goto/16 not found in ActivityScreen.i9",
        )
        // Site B: if-eqz p1 whose next instruction reads H(TopLayout) — the
        // flag tail right before getWindow overwrites p0.
        val branchIdx = (0 until retIdx - 1).firstOrNull { i ->
            insns[i].opcode == Opcode.IF_EQZ &&
                (insns[i] as? OneRegisterInstruction)?.registerA == p1Reg &&
                run {
                    val next = insns[i + 1]
                    next.opcode == Opcode.IGET_OBJECT &&
                        (next as? ReferenceInstruction)?.reference?.let {
                            it is FieldReference &&
                                it.definingClass == ACTIVITY_SCREEN_CLASS &&
                                it.name == "H" && it.type == TOP_LAYOUT_TYPE
                        } == true
                }
        } ?: throw PatchException(
            "Playback polish: system-UI tail anchor not found in ActivityScreen.i9",
        )

        fun forceHide(label: String) = """
            iget-object v3, p0, $ACTIVITY_SCREEN_CLASS->H:$TOP_LAYOUT_TYPE
            if-eqz v3, :$label
            invoke-virtual {v3}, $VIEW_CLASS->getSystemUiVisibility()I
            move-result v4
            or-int/lit16 v4, v4, 0xe06
            invoke-virtual {v3, v4}, $VIEW_CLASS->setSystemUiVisibility(I)V
            :$label
        """.trimIndent()

        // Higher index first so the earlier anchor keeps its position.
        i9.addInstructions(branchIdx, forceHide("mpp_sysui_tail"))
        i9.addInstructions(gotoIdx, forceHide("mpp_sysui_early"))

        // --- Issue 2: compact marquee title. Prologue at the head of
        // ScreenToolbar.x(View, Tuk), which every layout pass runs on the
        // toolbar itself (p1 == p0) before recursing into children.
        val toolbar = mutableClassDefBy(SCREEN_TOOLBAR_CLASS)
        val x = toolbar.requireMethod("x", "V", listOf("Landroid/view/View;", "Ltuk;"))
        val regCount = x.implementation?.registerCount
            ?: throw PatchException("Playback polish: ScreenToolbar.x has no implementation")
        // Params: this + View + Tuk, all one-word references -> p0 = rc-3, p1 = rc-2.
        val rThis = regCount - 3
        val rView = regCount - 2
        // InlineSmaliCompiler emits only v0..v15: both params must land in
        // 7..14 so rView = rThis+1 stays ≤ 15, or the p-refs are dropped
        // silently (rc0 survives). Fail closed on any other layout.
        if (rThis !in 7..14 || rView != rThis + 1) {
            throw PatchException(
                "Playback polish: ScreenToolbar.x has unexpected register layout (count=$regCount)",
            )
        }

        val block = """
            if-ne v$rView, v$rThis, :cfg_done
            invoke-virtual {v$rThis}, $SCREEN_TOOLBAR_CLASS->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
            move-result-object v0
            if-eqz v0, :cfg_done
            invoke-virtual {v$rThis}, $SCREEN_TOOLBAR_CLASS->getResources()Landroid/content/res/Resources;
            move-result-object v1
            invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
            move-result-object v1
            iget v1, v1, Landroid/util/DisplayMetrics;->density:F
            const v2, 0x42400000
            mul-float v1, v1, v2
            float-to-int v1, v1
            iget v2, v0, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
            if-eq v2, v1, :cfg_title
            iput v1, v0, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
            invoke-virtual {v$rThis, v0}, $SCREEN_TOOLBAR_CLASS->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
            :cfg_title
            invoke-virtual {v$rThis}, $SCREEN_TOOLBAR_CLASS->getChildCount()I
            move-result v0
            const/4 v1, 0x0
            :cfg_loop
            if-ge v1, v0, :cfg_done
            invoke-virtual {v$rThis, v1}, $SCREEN_TOOLBAR_CLASS->getChildAt(I)Landroid/view/View;
            move-result-object v2
            instance-of v3, v2, Landroid/widget/TextView;
            if-eqz v3, :cfg_next
            check-cast v2, Landroid/widget/TextView;
            invoke-virtual {v2}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;
            move-result-object v3
            invoke-virtual {v$rThis}, $SCREEN_TOOLBAR_CLASS->getTitle()Ljava/lang/CharSequence;
            move-result-object v4
            if-eqz v4, :cfg_next
            if-eqz v3, :cfg_next
            invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
            move-result v5
            if-eqz v5, :cfg_next
            const/4 v3, 0x1
            invoke-virtual {v2, v3}, Landroid/widget/TextView;->setSingleLine(Z)V
            sget-object v4, Landroid/text/TextUtils${'$'}TruncateAt;->MARQUEE:Landroid/text/TextUtils${'$'}TruncateAt;
            invoke-virtual {v2, v4}, Landroid/widget/TextView;->setEllipsize(Landroid/text/TextUtils${'$'}TruncateAt;)V
            const/4 v4, -0x1
            invoke-virtual {v2, v4}, Landroid/widget/TextView;->setMarqueeRepeatLimit(I)V
            invoke-virtual {v2, v3}, Landroid/widget/TextView;->setMaxLines(I)V
            invoke-virtual {v2, v3}, Landroid/widget/TextView;->setSelected(Z)V
            const/4 v4, 0x0
            invoke-virtual {v2, v4}, Landroid/widget/TextView;->setIncludeFontPadding(Z)V
            invoke-virtual {v2}, Landroid/widget/TextView;->getPaddingLeft()I
            move-result v5
            invoke-virtual {v2}, Landroid/widget/TextView;->getPaddingRight()I
            move-result v6
            invoke-virtual {v2, v5, v4, v6, v4}, Landroid/widget/TextView;->setPadding(IIII)V
            goto :cfg_done
            :cfg_next
            add-int/lit8 v1, v1, 0x1
            goto :cfg_loop
            :cfg_done
        """.trimIndent()
        x.addInstructions(0, block)

    }
}
