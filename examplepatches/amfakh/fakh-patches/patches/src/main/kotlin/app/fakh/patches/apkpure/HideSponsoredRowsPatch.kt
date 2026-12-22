/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * The app row's `bind` method: it shows the "AD" tag when the card data flags the app as sponsored
 * (`AppCardData.shouldShowAdFlag`), and so is the one place that knows a row is an ad.
 */
private val bindAppRowFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "shouldShowAdFlag"),
        methodCall(name = "getAdTagRoot"),
    ),
)

/**
 * `AppCardData.shouldShowAdFlag`: the "AD" tag is shown for the packages the server lists, but the server marks every sponsored
 * app of a card in the `isAd` list, and some of them (TikTok, Memu Live, Tigo) are not on the tag list.
 */
private val showAdFlagFingerprint = Fingerprint(
    definingClass = "Lcom/apkpure/aegon/app/newcard/model/AppCardData;",
    name = "shouldShowAdFlag",
)

/** The ad rows of the App Management update list: two card classes with stable names, one per ad source. */
private val updateAdBarFingerprints = listOf(
    "Lcom/apkpure/aegon/ads/topon/nativead/card/AppManageUpdateAdBar;",
    "Lcom/apkpure/aegon/ads/topon/nativead/card/TopOnAppManageUpdateAdBar;",
).map { Fingerprint(definingClass = it, name = "g") }

/**
 * The Me page's "Recommended For You" section holds nothing but sponsored apps, so with those rows hidden only its
 * title would be left. Its layout is hidden, and given no height because the page shows it again in code.
 */
private val recommendedSectionPatch = resourcePatch {
    execute {
        val path = "res/layout/my_page_ads.xml"
        decode(path)
        document(path).use {
            it.documentElement.setAttribute("android:visibility", "gone")
            it.documentElement.setAttribute("android:layout_height", "0dp")
        }
    }
}

internal val hideSponsoredRowsPatch = patch {
    dependsOn(recommendedSectionPatch)

    execute {
        // A card holds one app, so its `isAd` list is [true] for a sponsored app. String.valueOf keeps a missing list from throwing.
        showAdFlagFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Lcom/apkpure/aegon/app/newcard/model/AppCardData;->getAdList()Ljava/util/List;
                move-result-object v0
                invoke-static { v0 }, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v0
                const-string v1, "true"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v0
                return v0
            """,
        )

        // The bind makes the content visible again, so the hide goes in last. A hidden view still takes its measured
        // height in the list, so the card's content is hidden as well as the card.
        updateAdBarFingerprints.forEach {
            it.method.addInstructions(
                it.method.instructions.indexOfLast { instruction -> instruction.opcode == Opcode.RETURN_VOID },
                """
                    const/16 v0, 0x8
                    invoke-virtual { p0, v0 }, Landroid/view/View;->setVisibility(I)V
                    const/4 v1, 0x0
                    invoke-virtual { p0, v1 }, ${it.classDef.type}->f(Landroidx/recyclerview/widget/RecyclerView${'$'}RecycledViewPool;)Landroid/view/View;
                    move-result-object v1
                    invoke-virtual { v1, v0 }, Landroid/view/View;->setVisibility(I)V
                """,
            )
        }

        val matches = bindAppRowFingerprint.matchAllOrNull().orEmpty()
        if (matches.isEmpty()) throw PatchException("APKPure: app row bind method not found.")
        matches.forEach { match ->
            val method = mutableClassDefBy(match.classDef).methods.single { it == match.method }
            val instructions = method.instructions.toList()
            val getTag = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL && (it as ReferenceInstruction).reference.toString().contains("->getAdTagRoot()")
            }
            if (getTag < 0) throw PatchException("APKPure: app row bind method does not read the AD tag.")
            val tag = (instructions[getTag + 1] as OneRegisterInstruction).registerA
            val setFlag = instructions.withIndex().indexOfFirst { (index, it) ->
                index > getTag &&
                    it.opcode == Opcode.INVOKE_VIRTUAL &&
                    (it as ReferenceInstruction).reference.toString().endsWith("->setVisibility(I)V") &&
                    (it as FiveRegisterInstruction).registerC == tag
            }
            if (setFlag < 0) throw PatchException("APKPure: app row bind method does not set the AD tag visibility.")
            // The register that held the tag and the one that held its visibility are free after that call.
            val flag = (instructions[setFlag] as FiveRegisterInstruction).registerD

            // Rows are recycled, so a row hidden as an ad is shown again first, then hidden again once the AD tag is set.
            method.addInstructions(
                setFlag + 1,
                """
                    invoke-virtual { v$tag }, Landroid/view/View;->getVisibility()I
                    move-result v$flag
                    rsub-int/lit8 v$flag, v$flag, 0x8
                    invoke-virtual { p0, v$flag }, Landroid/view/View;->setVisibility(I)V
                """,
            )
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    invoke-virtual { p0, v0 }, Landroid/view/View;->setVisibility(I)V
                """,
            )
        }
    }
}
