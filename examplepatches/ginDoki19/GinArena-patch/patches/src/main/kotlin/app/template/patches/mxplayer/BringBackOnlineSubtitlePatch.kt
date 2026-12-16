package app.template.patches.mxplayer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_MX_PLAYER_AD
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ACTIVITY_SCREEN_CLASS = "Lcom/mxtech/videoplayer/ActivityScreen;"
private const val PANEL_CLASS = "Ludf;"

/**
 * Stock 3.7.1 hides the online-subtitle entry by force:
 *
 *  ActivityScreen.onPrepareOptionsMenu:
 *    v3 = 0 (line 154, never reassigned)          <- unconditional false
 *    :cond_203  const vX, <id/subtitle_search>
 *               findItem -> vX / vY / vZ          (Search, Rate, Upload)
 *               if-eqz vX -> skip
 *               setVisible(vX, v3)                <- THE gate: always false
 *
 * Everything else is intact: the item lives in res/menu/screen.xml, j3 has the
 * click case -> I7() -> com.mxtech.subtitle.service.n (OpenSubtitles), and the
 * search panel (udf / menu_subtitle.xml) is fully wired. The server flag
 * ConfigBean.subtitleSearchOnline is parsed but its consumer was R8-stripped
 * (dead read in the ad-ActivityScreen c5() override), so nothing else gates it.
 *
 * Second gate — the Subtitle panel's "Online subtitles" header link (this is
 * the entry the mod exposes; the overflow item alone was not enough):
 *
 *  udf.onViewCreated (panel = menu_subtitle.xml):
 *    findViewById(id/tv_online_subtitles) -> field O
 *    ActivityScreen.c5()                 (dead, no-op)
 *    O.setVisibility(v1)  with v1 == 8   <- THE gate: GONE, inherited from the
 *                                           earlier translate-bar hide at
 *                                           const/16 v1, 0x8
 *    O.setOnClickListener(tdf, B=2)      (already wired; -> I7() -> service.n)
 *
 * v1 is reused later (AdjustPanelViews at GONE=8, wfe ctor selector), so the
 * fix wraps only the one call: const/16 v1, 0x0 before it, const/16 v1, 0x8
 * right after — the link becomes VISIBLE and every later reader of v1 still
 * sees the stock value.
 *
 * Fixes, in order: (1) force the Search overflow item true for its setVisible
 * only (Rate/Upload untouched), (2) force the panel link visible for its
 * setVisibility only (all other v1 readers untouched). Anchors are read off
 * matched instructions — never pinned IDs or registers — and each edit
 * throws unless it matches exactly once.
 */
@Suppress("unused")
val bringBackOnlineSubtitlePatch = bytecodePatch(
    name = "Bring back online subtitle",
    description = "Brings back both stock online-subtitle entries that MX hides at runtime: the player-menu \"Search\" item and the Subtitle panel's \"Online subtitles\" header link. Both open the built-in OpenSubtitles search for the video being played.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MX_PLAYER_AD)
    dependsOn(mxIntegrityCorePatch)

    execute {
        mxSelections.add("subtitle")
        if (mxAlreadyPatched) return@execute

        val activityScreen = mutableClassDefBy(ACTIVITY_SCREEN_CLASS)
        val prepare = activityScreen.requireMethod(
            "onPrepareOptionsMenu",
            "Z",
            listOf("Landroid/view/Menu;"),
        )
        val insns = prepare.instructions

        // Scan for the distinctive block: three back-to-back
        // const -> findItem -> move-result-object triples, then
        // if-eqz firstItem -> setVisible(firstItem, boolReg).
        data class Match(val setVisibleIdx: Int, val itemReg: Int, val boolReg: Int, val ids: List<Int>)

        val matches = mutableListOf<Match>()
        for (i in insns.indices) {
            val inv = insns[i]
            if (inv.opcode != Opcode.INVOKE_INTERFACE) continue
            val findRef = (inv as ReferenceInstruction).reference as? MethodReference ?: continue
            if (findRef.definingClass != "Landroid/view/Menu;" || findRef.name != "findItem") continue
            val itemReg = (inv as FiveRegisterInstruction).registerD

            // const loading the first item id into the same register
            val firstConst = insns.getOrNull(i - 1)
            if (firstConst == null || firstConst.opcode != Opcode.CONST ||
                (firstConst as OneRegisterInstruction).registerA != itemReg
            ) continue
            if (insns.getOrNull(i + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) continue

            // two more const -> findItem -> move-result triples
            val ids = mutableListOf((firstConst as NarrowLiteralInstruction).narrowLiteral)
            var cursor = i + 2
            var shapeOk = true
            for (t in 0 until 2) {
                val c = insns.getOrNull(cursor)
                val f = insns.getOrNull(cursor + 1)
                val m = insns.getOrNull(cursor + 2)
                if (c == null || f == null || m == null ||
                    c.opcode != Opcode.CONST || f.opcode != Opcode.INVOKE_INTERFACE ||
                    m.opcode != Opcode.MOVE_RESULT_OBJECT
                ) {
                    shapeOk = false
                    break
                }
                val fRef = (f as ReferenceInstruction).reference as? MethodReference
                if (fRef == null || fRef.definingClass != "Landroid/view/Menu;" || fRef.name != "findItem") {
                    shapeOk = false
                    break
                }
                val reg = (f as FiveRegisterInstruction).registerD
                if ((c as OneRegisterInstruction).registerA != reg ||
                    (m as OneRegisterInstruction).registerA != reg
                ) {
                    shapeOk = false
                    break
                }
                ids += (c as NarrowLiteralInstruction).narrowLiteral
                cursor += 3
            }
            if (!shapeOk) continue

            // if-eqz on the FIRST item, then setVisible(firstItem, bool)
            val ifz = insns.getOrNull(cursor)
            if (ifz == null || ifz.opcode != Opcode.IF_EQZ ||
                (ifz as OneRegisterInstruction).registerA != itemReg
            ) continue
            val vis = insns.getOrNull(cursor + 1)
            if (vis == null || vis.opcode != Opcode.INVOKE_INTERFACE) continue
            val visRef = (vis as ReferenceInstruction).reference as? MethodReference ?: continue
            if (visRef.definingClass != "Landroid/view/MenuItem;" || visRef.name != "setVisible") continue
            val visOps = vis as FiveRegisterInstruction
            if (visOps.registerC != itemReg) continue

            matches += Match(cursor + 1, itemReg, visOps.registerD, ids)
        }

        if (matches.size != 1) {
            throw PatchException(
                "Online subtitle: expected exactly one hidden Search block in onPrepareOptionsMenu, found ${matches.size}",
            )
        }
        val m = matches[0]
        // All three ids must be app resource ids (0x7f......) and distinct —
        // guards against matching an unrelated findItem triple.
        if (m.ids.size != 3 || m.ids.any { (it ushr 24) != 0x7f } || m.ids.toSet().size != 3) {
            throw PatchException("Online subtitle: block ids look wrong: ${m.ids.map { Integer.toHexString(it) }}")
        }

        // Force the boolean true for the Search item only, then restore stock
        // false so Rate/Upload (and everything after this block) behave as before.
        prepare.addInstructions(m.setVisibleIdx, "const v${m.boolReg}, 0x1")
        prepare.addInstructions(m.setVisibleIdx + 2, "const v${m.boolReg}, 0x0")

        // --- Entry 2: unhide the Subtitle panel's "Online subtitles" link ---
        // udf.onViewCreated: iget field O (TextView) immediately followed by
        // View.setVisibility(O, v1) — the single place the link is hidden.
        // v1 must be restored to 0x8 right after: later readers (AdjustPanelViews,
        // wfe selector) rely on the GONE value set earlier in the method.
        val panel = mutableClassDefBy(PANEL_CLASS)
        val onViewCreated = panel.requireMethod(
            "onViewCreated",
            "V",
            listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
        )
        val pins = onViewCreated.instructions
        data class PanelHit(val invokeIdx: Int, val visArgReg: Int)
        val hits = mutableListOf<PanelHit>()
        for (i in 0 until pins.size - 1) {
            val iget = pins[i]
            if (iget.opcode != Opcode.IGET_OBJECT) continue
            val igRef = (iget as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (igRef.definingClass != PANEL_CLASS || igRef.name != "O" ||
                igRef.type != "Landroid/widget/TextView;"
            ) continue
            val setVis = pins[i + 1]
            if (setVis.opcode != Opcode.INVOKE_VIRTUAL) continue
            val svRef = (setVis as ReferenceInstruction).reference as? MethodReference ?: continue
            if (svRef.definingClass != "Landroid/view/View;" || svRef.name != "setVisibility" ||
                svRef.parameterTypes.size != 1 || svRef.parameterTypes[0] != "I"
            ) continue
            val ops = setVis as FiveRegisterInstruction
            // invoke {viewReg, visArgReg}: viewReg must be the register the iget filled.
            if (ops.registerC != (iget as OneRegisterInstruction).registerA) continue
            hits += PanelHit(i + 1, ops.registerD)
        }
        if (hits.size != 1) {
            throw PatchException(
                "Online subtitle: expected exactly one panel link setVisibility in $PANEL_CLASS.onViewCreated, found ${hits.size}",
            )
        }
        val hit = hits[0]
        onViewCreated.addInstructions(hit.invokeIdx, "const/16 v${hit.visArgReg}, 0x0")
        onViewCreated.addInstructions(hit.invokeIdx + 2, "const/16 v${hit.visArgReg}, 0x8")
    }
}
