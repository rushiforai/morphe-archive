package io.github.segfawlt.zalo.patches.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.segfawlt.zalo.patches.shared.Constants.COMPATIBILITY_ZALO
import io.github.segfawlt.zalo.patches.tweaks.tweaksUiPatch

private const val TWEAKS_CLASS = "Lcom/zing/zalo/patch/ZaloTweaks;"
private const val UI_CLASS = "Lcom/zing/zalo/patch/ZaloTweaksUI;"
private const val SUGGEST_OA_CLASS =
    "Lcom/zing/zalo/social/presentation/timeline/components/suggest/FeedItemSuggestOA;"
private const val SUGGEST_MULTI_CLASS =
    "Lcom/zing/zalo/social/presentation/timeline/components/suggest/FeedItemSuggestMultiItems;"
private const val ZVIDEO_CONTAINER_CLASS =
    "Lcom/zing/zalo/social/presentation/common_components/link_zalo_video/FeedItemZaloVideoContainerView;"
private const val ZVIDEO_CHANNEL_CLASS =
    "Lcom/zing/zalo/social/presentation/timeline/components/section_zalo_video/FeedItemVideoChannel;"
private const val TIMELINE_VIEW_CLASS =
    "Lcom/zing/zalo/social/presentation/timeline/view/TimelineView;"

private val zaloVideoTabGateFingerprint = Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("RESTRICT_ZVIDEO_TIMELINE_TAB_")),
)

private val timelineAdapterCreateViewHolderFingerprint = Fingerprint(
    parameters = listOf("Landroid/view/ViewGroup;", "I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "feed_item_suggest_multi_items"),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
    ),
)

@Suppress("unused")
val hideZaloVideoAndFeedCardsPatch = patch(
    name = "Hide Zalo Video and Newsfeed cards",
    description = "Allows hiding Zalo Video tab/auto-open and Newsfeed video/OA suggestion cards.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(tweaksUiPatch)

    execute {
        // 1. Zalo Video tab & auto-open gating methods.
        val tabGateMatches = zaloVideoTabGateFingerprint.matchAll(2..2)
        if (tabGateMatches.size != 2 ||
            tabGateMatches.map { it.classDef.type }.distinct().size != 1 ||
            tabGateMatches.any { (it.method.accessFlags and AccessFlags.STATIC.value) == 0 }
        ) {
            throw PatchException("Expected 2 static ZaloVideoTabGate matches on 1 class, found ${tabGateMatches.size}")
        }
        for (match in tabGateMatches) {
            val method = match.method
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $TWEAKS_CLASS->hideZaloVideo()Z
                    move-result v0
                    if-eqz v0, :zvideo_cfg_off
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zvideo_cfg_off", method.getInstruction(0)),
            )
        }

        // 2. Suggested-OA feed cards (FeedItemSuggestOA & FeedItemSuggestMultiItems).
        for (clsType in listOf(SUGGEST_OA_CLASS, SUGGEST_MULTI_CLASS)) {
            val cls = mutableClassDefBy(clsType)
            val bMethod = cls.methods.singleOrNull { m ->
                !m.name.startsWith("<") &&
                    (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    m.returnType == "V" &&
                    m.parameters.size == 1 &&
                    !m.name.startsWith("set") &&
                    m.parameters[0].type != "Landroid/view/View\$OnClickListener;"
            } ?: throw PatchException("Missing bind method on $clsType")
            bMethod.addInstructions(
                0,
                """
                    invoke-static {}, $TWEAKS_CLASS->hideFeedCards()Z
                    move-result v0
                    if-eqz v0, :zvideo_suggest_restore
                    const/4 v0, 0x0
                    invoke-static {p0, v0}, $UI_CLASS->collapseFeedCard(Landroid/view/View;Z)V
                    return-void
                    :zvideo_suggest_restore
                    invoke-static {p0}, $UI_CLASS->restoreFeedCard(Landroid/view/View;)V
                """.trimIndent(),
            )
        }

        // 3. FeedItemZaloVideoContainerView bind(Context, int) — collapse/restore without breaking pool reuse.
        val containerMethod = mutableClassDefBy(ZVIDEO_CONTAINER_CLASS).methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameters.map { it.type } == listOf("Landroid/content/Context;", "I")
        } ?: throw PatchException("Missing $ZVIDEO_CONTAINER_CLASS->bind(Landroid/content/Context;I)V")
        containerMethod.addInstructions(
            0,
            """
                invoke-static {}, $TWEAKS_CLASS->hideFeedCards()Z
                move-result v0
                if-eqz v0, :zvideo_b_restore
                const/4 v0, 0x0
                invoke-static {p0, v0}, $UI_CLASS->collapseFeedCard(Landroid/view/View;Z)V
                return-void
                :zvideo_b_restore
                invoke-static {p0}, $UI_CLASS->restoreFeedCard(Landroid/view/View;)V
            """.trimIndent(),
        )

        // 4. FeedItemVideoChannel bind(feedItem, state) — collapse/restore view type 78 cleanly.
        val channelMethod = mutableClassDefBy(ZVIDEO_CHANNEL_CLASS).methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameters.size == 2 &&
                m.parameters.all { it.type.startsWith("L") }
        } ?: throw PatchException("Missing $ZVIDEO_CHANNEL_CLASS bind(L, L)V")
        channelMethod.addInstructions(
            0,
            """
                invoke-static {}, $TWEAKS_CLASS->hideFeedCards()Z
                move-result v0
                if-eqz v0, :zvideo_channel_restore
                const/4 v0, 0x1
                invoke-static {p0, v0}, $UI_CLASS->collapseFeedCard(Landroid/view/View;Z)V
                return-void
                :zvideo_channel_restore
                invoke-static {p0}, $UI_CLASS->restoreFeedCard(Landroid/view/View;)V
            """.trimIndent(),
        )

        // 5. Timeline RecyclerView adapter onCreateViewHolder & onViewRecycled.
        if (timelineAdapterCreateViewHolderFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique TimelineAdapterCreateViewHolder fingerprint match")
        }
        val ziqClass = mutableClassDefBy(timelineAdapterCreateViewHolderFingerprint.classDef.type)
        val fMethod = timelineAdapterCreateViewHolderFingerprint.method

        val fInsns = fMethod.instructions
        val suggestMatches = fInsns.indices.filter { idx ->
            if (idx + 2 >= fInsns.size) return@filter false
            val sget = fInsns[idx]
            if (sget.opcode != Opcode.SGET || sget !is ReferenceInstruction) return@filter false
            val fRef = sget.reference as? FieldReference ?: return@filter false
            if (fRef.name != "feed_item_suggest_multi_items") return@filter false

            val inflate = fInsns[idx + 1] as? ReferenceInstruction ?: return@filter false
            val mRef = inflate.reference as? MethodReference ?: return@filter false
            mRef.definingClass == "Landroid/view/LayoutInflater;" &&
                mRef.name == "inflate" &&
                fInsns[idx + 2].opcode == Opcode.MOVE_RESULT_OBJECT
        }
        if (suggestMatches.size != 1) {
            throw PatchException(
                "Expected 1 feed_item_suggest_multi_items inflate in ${ziqClass.type}->${fMethod.name}, found ${suggestMatches.size}"
            )
        }
        val sgetSuggestIdx = suggestMatches.single()
        val tmpReg = "v${(fMethod.getInstruction(sgetSuggestIdx) as OneRegisterInstruction).registerA}"
        val viewReg = "v${(fMethod.getInstruction(sgetSuggestIdx + 2) as OneRegisterInstruction).registerA}"

        fMethod.addInstructionsWithLabels(
            sgetSuggestIdx + 3,
            """
                invoke-static {}, $TWEAKS_CLASS->hideFeedCards()Z
                move-result $tmpReg
                if-eqz $tmpReg, :zvideo_suggest_create_visible
                const/4 $tmpReg, 0x0
                invoke-static {$viewReg, $tmpReg}, $UI_CLASS->collapseFeedCard(Landroid/view/View;Z)V
            """.trimIndent(),
            ExternalLabel("zvideo_suggest_create_visible", fMethod.getInstruction(sgetSuggestIdx + 3)),
        )

        val sOriginal = ziqClass.methods.singleOrNull { m ->
            !m.name.startsWith("<") &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameters.size == 1 &&
                m.implementation?.instructions?.let { insns ->
                    val hasTimelineCast = insns.any { insn ->
                        insn.opcode == Opcode.CHECK_CAST &&
                            ((insn as ReferenceInstruction).reference as? TypeReference)?.type == TIMELINE_VIEW_CLASS
                    }
                    val hasParentProvider = insns.any { insn ->
                        insn.opcode == Opcode.INVOKE_INTERFACE &&
                            ((insn as ReferenceInstruction).reference as? MethodReference)?.name ==
                            "setParentStateInfoProvider"
                    }
                    hasTimelineCast && hasParentProvider
                } == true
        } ?: throw PatchException("Missing TimelineAdapter->onViewRecycled method on ${ziqClass.type}")
        val firstFree = sOriginal.implementation!!.registerCount
        val (sMethod, added) = sOriginal.addFreeRegisters(2)
        val argReg = "v${firstFree - 1}"
        val r0 = "v$firstFree"
        val r1 = "v${firstFree + 1}"

        sMethod.addInstructionsWithLabels(
            added,
            """
                instance-of $r0, $argReg, $ZVIDEO_CONTAINER_CLASS
                if-nez $r0, :zvideo_s_match
                instance-of $r0, $argReg, $ZVIDEO_CHANNEL_CLASS
                if-eqz $r0, :zvideo_feed_visible
                :zvideo_s_match
                move-object $r1, $argReg
                check-cast $r1, Landroid/view/View;
                invoke-static {}, $TWEAKS_CLASS->hideFeedCards()Z
                move-result $r0
                if-eqz $r0, :zvideo_s_restore
                const/4 $r0, 0x0
                invoke-static {$r1, $r0}, $UI_CLASS->collapseFeedCard(Landroid/view/View;Z)V
                return-void
                :zvideo_s_restore
                invoke-static {$r1}, $UI_CLASS->restoreFeedCard(Landroid/view/View;)V
            """.trimIndent(),
            ExternalLabel("zvideo_feed_visible", sMethod.getInstruction(added)),
        )
    }
}
