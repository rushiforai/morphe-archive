/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode

/**
 * Hides an `AppCard` once it has been bound with its data. [bindFingerprint] is the card's `g(AppCardData)`.
 *
 * The bind has several exits and shows the card again on each run, so the hide goes before every one, last exit
 * first so the earlier indexes stay right. A hidden view still takes its measured height in a list, so the container
 * of the card's content is hidden as well as the card. A card that is an item of a RecyclerView passes [collapse] to
 * also get a height of 0, because the list measures a hidden item all the same.
 */
fun hideAppCardOnBind(bindFingerprint: Fingerprint, collapse: Boolean = false) {
    val method = bindFingerprint.method
    method.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.reversed()
        .forEach { exit ->
            method.addInstructions(
                exit,
                """
                    move-object/from16 v1, p0
                    const/16 v0, 0x8
                    invoke-virtual { v1, v0 }, Landroid/view/View;->setVisibility(I)V
                    invoke-virtual { v1 }, Lcom/apkpure/aegon/app/newcard/AppCard;->getCardContainer()Landroid/widget/LinearLayout;
                    move-result-object v1
                    invoke-virtual { v1, v0 }, Landroid/view/View;->setVisibility(I)V
                """ + if (collapse) collapseInList() else "",
            )
        }
}

/** Smali that gives the card (p0) a RecyclerView item height of 0; RecyclerView converts the params for its layout manager. */
private fun collapseInList(): String = """
    new-instance v0, Landroidx/recyclerview/widget/RecyclerView${'$'}LayoutParams;
    const/4 v1, -0x1
    invoke-direct { v0, v1, v1 }, Landroidx/recyclerview/widget/RecyclerView${'$'}LayoutParams;-><init>(II)V
    const/4 v1, 0x0
    iput v1, v0, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
    move-object/from16 v1, p0
    invoke-virtual { v1, v0 }, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
"""
