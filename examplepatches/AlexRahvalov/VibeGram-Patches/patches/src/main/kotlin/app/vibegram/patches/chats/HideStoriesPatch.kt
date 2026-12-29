package app.vibegram.patches.chats

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.vibegram.patches.settings.vibeGramSettingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Hides the Stories shelf in Chats and story rings on avatars, controlled by
 * a live toggle under "Настройки VibeGram -> Контент -> Лента" (default off).
 *
 * Verified against Telegram Android org.telegram.messenger 13.4.6 (build 74211):
 * - Lp1b;->H()Z (StoriesController.hasStories)
 * - Lp1b;->I()Z (StoriesController.hasSelfStories)
 * - Lp1b;->J(J)Z (StoriesController.hasStories(long dialogId))
 * - Lp1b;->K(J)Z (StoriesController.hasUnreadStories(long dialogId))
 * - Lp1b;->G(J)Z (StoriesController.hasLiveStories(long dialogId))
 * - Lp1b;->L(J)Z (StoriesController.hasUploadingStories(long dialogId))
 * - Lp1b;->P(J)Z (StoriesController.hasFailedStories(long dialogId))
 * - Lp1b;->D(IJ)I (StoriesController.getStoryState — called directly by Lg2b.i/m)
 * - Lg2b;->r(Lp1b;J)I (StoriesUtilities.hasStories — reads stories_max_id directly)
 * - Lg2b;->j/k/m (StoriesUtilities ring/badge/segments draw methods)
 * - Lgf3;->E5(Z)V (DialogsActivity.updateStoriesVisibility — reads Lp1b.h/g directly)
 */
@Suppress("unused")
val hideStoriesPatch = patch(
    name = "Hide Stories",
    description = "Optionally hide the Stories shelf and story rings on avatars via VibeGram Settings.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Telegram Android",
            packageName = "org.telegram.messenger",
            targets = listOf(AppTarget(version = "13.4.6"))
        )
    )

    dependsOn(vibeGramSettingsPatch)

    execute {
        val appCreateMatch = storiesAppOnCreateFingerprint.matchAll(1..1).single()
        val initIndex = appCreateMatch.instructionMatches.first().index + 1
        appCreateMatch.method.addInstructions(
            initIndex,
            """
                invoke-static {p0}, LVibeGramHideStories;->init(Landroid/content/Context;)V
            """
        )

        val hasStoriesMatch = hasStoriesFingerprint.matchAll(1..1).single()
        hasStoriesMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramHideStories;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_stories_has_default
                const/4 v0, 0x0
                return v0
                :vg_stories_has_default
            """
        )

        val hasSelfStoriesMatch = hasSelfStoriesFingerprint.matchAll(1..1).single()
        hasSelfStoriesMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramHideStories;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_stories_self_default
                const/4 v0, 0x0
                return v0
                :vg_stories_self_default
            """
        )

        val hasPeerStoriesMatch = hasPeerStoriesFingerprint.matchAll(1..1).single()
        hasPeerStoriesMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramHideStories;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_stories_peer_default
                const/4 v0, 0x0
                return v0
                :vg_stories_peer_default
            """
        )

        val hasUnreadStoriesMatch = hasUnreadStoriesFingerprint.matchAll(1..1).single()
        hasUnreadStoriesMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramHideStories;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_stories_unread_default
                const/4 v0, 0x0
                return v0
                :vg_stories_unread_default
            """
        )

        val hasLiveStoriesMatch = hasLiveStoriesFingerprint.matchAll(1..1).single()
        hasLiveStoriesMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramHideStories;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_stories_live_default
                const/4 v0, 0x0
                return v0
                :vg_stories_live_default
            """
        )

        val hasUploadingStoriesMatch = hasUploadingStoriesFingerprint.matchAll(1..1).single()
        hasUploadingStoriesMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramHideStories;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_stories_uploading_default
                const/4 v0, 0x0
                return v0
                :vg_stories_uploading_default
            """
        )

        // Lp1b;->P(J)Z has regs=3, ins=3 (no free local register), so filter at each return.
        val hasFailedStoriesMatch = hasFailedStoriesFingerprint.matchAll(1..1).single()
        val pInsns = hasFailedStoriesMatch.method.implementation!!.instructions
        val pReturns = pInsns.indices.filter { pInsns[it].opcode == Opcode.RETURN }
        require(pReturns.isNotEmpty()) { "Expected return in Lp1b.P(J)Z" }
        for (idx in pReturns.asReversed()) {
            val reg = (pInsns[idx] as OneRegisterInstruction).registerA
            hasFailedStoriesMatch.method.addInstructions(
                idx,
                """
                    invoke-static {v$reg}, LVibeGramHideStories;->filterBool(Z)Z
                    move-result v$reg
                """
            )
        }

        // StoriesUtilities.hasStories(StoriesController, long) reads stories_max_id directly
        // on TLRPC$User / TLRPC$Chat, bypassing Lp1b.J/K. Return 0 when Hide Stories is on.
        val utilitiesHasStoriesMatch = utilitiesHasStoriesFingerprint.matchAll(1..1).single()
        utilitiesHasStoriesMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramHideStories;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_stories_util_default
                const/4 v0, 0x0
                return v0
                :vg_stories_util_default
            """
        )

        // StoriesController.getStoryState(int, long) is called directly by StoriesUtilities.
        val storyStateMatch = storyStateFingerprint.matchAll(1..1).single()
        storyStateMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramHideStories;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_stories_state_default
                const/4 v0, 0x0
                return v0
                :vg_stories_state_default
            """
        )

        // Skip drawing story rings, live badges, and story arc segments on avatars.
        listOf(
            drawStoryRingFingerprint to "vg_stories_ring_default",
            drawLiveBadgeFingerprint to "vg_stories_badge_default",
            drawStorySegmentsFingerprint to "vg_stories_segments_default"
        ).forEach { (fp, label) ->
            val match = fp.matchAll(1..1).single()
            match.method.addInstructions(
                0,
                """
                    invoke-static {}, LVibeGramHideStories;->isEnabled()Z
                    move-result v0
                    if-eqz v0, :$label
                    return-void
                    :$label
                """
            )
        }

        // DialogsActivity.updateStoriesVisibility(boolean) reads Lp1b.h/g directly and
        // stores the shelf visibility flags in Lgf3;->M and Lgf3;->H0.
        val dialogsUpdateMatch = dialogsUpdateStoriesFingerprint.matchAll(1..1).single()
        val e5Insns = dialogsUpdateMatch.method.implementation!!.instructions
        val shelfPutIndices = e5Insns.indices.filter { idx ->
            val insn = e5Insns[idx]
            if (insn.opcode == Opcode.IPUT_BOOLEAN && insn is ReferenceInstruction && insn is OneRegisterInstruction) {
                val ref = insn.reference as? FieldReference
                ref != null && ref.definingClass == "Lgf3;" && (ref.name == "M" || ref.name == "H0")
            } else {
                false
            }
        }
        require(shelfPutIndices.size >= 2) { "Expected Lgf3;->M and Lgf3;->H0 writes in Lgf3.E5" }
        for (idx in shelfPutIndices.asReversed()) {
            val reg = (e5Insns[idx] as OneRegisterInstruction).registerA
            dialogsUpdateMatch.method.addInstructions(
                idx,
                """
                    invoke-static/range {v$reg .. v$reg}, LVibeGramHideStories;->filterBool(Z)Z
                    move-result v$reg
                """
            )
        }
    }
}

private val storiesAppOnCreateFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Application;",
            name = "onCreate",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/messenger/a;" &&
            method.name == "onCreate" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val hasStoriesFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lp1b;",
            name = "I",
            parameters = emptyList(),
            returnType = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lp1b;" &&
            method.name == "H" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "Z"
    }
)

private val hasSelfStoriesFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
            name = "stories",
            type = "Ljava/util/ArrayList;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lp1b;" &&
            method.name == "I" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "Z"
    }
)

private val hasPeerStoriesFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lp1b;",
            name = "L",
            parameters = listOf("J"),
            returnType = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lp1b;" &&
            method.name == "J" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "J" &&
            method.returnType == "Z"
    }
)

private val hasUnreadStoriesFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET,
            definingClass = "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;",
            name = "max_read_id",
            type = "I"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lp1b;" &&
            method.name == "K" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "J" &&
            method.returnType == "Z"
    }
)

private val hasLiveStoriesFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lp1b;",
            name = "y",
            parameters = listOf("J"),
            returnType = "Lorg/telegram/tgnet/tl/TL_stories\$PeerStories;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lp1b;" &&
            method.name == "G" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "J" &&
            method.returnType == "Z"
    }
)

private val hasUploadingStoriesFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lp1b;",
            name = "e",
            type = "Lud6;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lp1b;" &&
            method.name == "L" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "J" &&
            method.returnType == "Z"
    }
)

private val hasFailedStoriesFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "Lo1b;",
            name = "J",
            type = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lp1b;" &&
            method.name == "P" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "J" &&
            method.returnType == "Z"
    }
)

private val utilitiesHasStoriesFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lorg/telegram/tgnet/TLRPC\$User;",
            name = "stories_max_id",
            type = "Lorg/telegram/tgnet/TLRPC\$TL_recentStory;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lg2b;" &&
            method.name == "r" &&
            method.parameterTypes.map { it.toString() } == listOf("Lp1b;", "J") &&
            method.returnType == "I"
    }
)

private val storyStateFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lp1b;",
            name = "P",
            parameters = listOf("J"),
            returnType = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lp1b;" &&
            method.name == "D" &&
            method.parameterTypes.map { it.toString() } == listOf("I", "J") &&
            method.returnType == "I"
    }
)

private val drawStoryRingFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/graphics/Canvas;",
            name = "drawRoundRect",
            parameters = listOf("Landroid/graphics/RectF;", "F", "F", "Landroid/graphics/Paint;"),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lg2b;" &&
            method.name == "j" &&
            method.parameterTypes.map { it.toString() } == listOf(
                "Landroid/graphics/Canvas;",
                "Ld2b;",
                "Landroid/graphics/Paint;",
                "Z"
            ) &&
            method.returnType == "V"
    }
)

private val drawLiveBadgeFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/graphics/Canvas;",
            name = "drawRoundRect",
            parameters = listOf("Landroid/graphics/RectF;", "F", "F", "Landroid/graphics/Paint;"),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lg2b;" &&
            method.name == "k" &&
            method.parameterTypes.map { it.toString() } == listOf(
                "F",
                "F",
                "Landroid/graphics/Canvas;",
                "Landroid/graphics/RectF;",
                "Z"
            ) &&
            method.returnType == "V"
    }
)

private val drawStorySegmentsFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lp1b;",
            name = "D",
            parameters = listOf("I", "J"),
            returnType = "I"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lg2b;" &&
            method.name == "m" &&
            method.parameterTypes.size == 9 &&
            method.returnType == "V"
    }
)

private val dialogsUpdateStoriesFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lp1b;",
            name = "H",
            parameters = emptyList(),
            returnType = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lgf3;" &&
            method.name == "E5" &&
            method.parameterTypes.map { it.toString() } == listOf("Z") &&
            method.returnType == "V"
    }
)
