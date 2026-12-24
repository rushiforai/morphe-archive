package io.github.xxlc.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

private object PostPromptFacetFingerprint : Fingerprint(
    definingClass = GrokNames.POST_MENU,
    name = GrokNames.POST_PROMPT_FACET_METHOD,
    isStatic = true,
    returnType = GrokNames.POST_PROMPT_FACET_BASE,
    parameters = listOf(GrokNames.POST_STATE),
    filters = listOf(
        methodCall(definingClass = GrokNames.POST_MENU, name = "H"),
        methodCall(definingClass = GrokNames.COMBINED_PROMPT_FACET, name = "<init>"),
    ),
)

private object PostAttachmentQuotaFingerprint : Fingerprint(
    definingClass = GrokNames.POST_MENU,
    name = GrokNames.POST_ATTACHMENT_QUOTA_METHOD,
    isStatic = true,
    returnType = GrokNames.ATTACHMENT_QUOTA,
    parameters = listOf(GrokNames.POST_STATE),
    filters = listOf(
        methodCall(definingClass = GrokNames.POST_MENU, name = "H"),
        methodCall(definingClass = GrokNames.POST_MENU, name = "v0"),
    ),
)

private object PostAttachmentStripFingerprint : Fingerprint(
    definingClass = GrokNames.POST_MENU,
    name = GrokNames.POST_BUILD_ATTACHMENT_STRIP_METHOD,
    isStatic = true,
    returnType = GrokNames.POST_ATTACHMENT_STRIP,
    parameters = listOf(
        GrokNames.POST_STATE,
        GrokNames.MEDIA_TYPE_ENUM,
        "Ljava/util/List;",
        "Z",
    ),
    filters = listOf(
        fieldAccess(
            definingClass = GrokNames.ATTACHMENT_ORIGIN,
            name = "c",
            type = GrokNames.ATTACHMENT_ORIGIN,
            opcode = Opcode.SGET_OBJECT,
        ),
        methodCall(definingClass = GrokNames.POST_SEED_MAPPER, name = GrokNames.POST_SEED_MAP_METHOD),
    ),
)

// Unnamed shared dependency allowing every finished, non-moderated Ll8/f image post (including
// uploaded/library AssetView photos) to build a combined Image/Video prompt facet in the expanded
// media viewer editor without altering Lb80/g1;->H (the passive one-tap Video button check).
internal val allowImagePostVideoModePatch = bytecodePatch {
    compatibleWith(grokCompatibility)

    execute {
        // 1. Build Ld8/gb (ImageEdit + VideoPrompt) in Lb80/g1;->s for any finished non-moderated
        //    Ll8/f image when Imagine is not disabled by Team/Org policy (!Lb80/g1;->i0).
        PostPromptFacetFingerprint.method.apply {
            requireRegisterCount(21)
            val instructions = implementation!!.instructions
            val canVideoIndex = indexOfReference(
                Opcode.INVOKE_STATIC,
                "${GrokNames.POST_MENU}->H(${GrokNames.POST_STATE})Z",
            )
            val returnImageEditIndex = canVideoIndex + 40
            check(
                instructions[canVideoIndex + 1].opcode == Opcode.MOVE_RESULT &&
                    instructions[canVideoIndex + 2].opcode == Opcode.IF_EQZ &&
                    instructions[returnImageEditIndex].opcode == Opcode.RETURN_OBJECT,
            ) {
                "Combined prompt facet gate in Lb80/g1;->s does not match original smali: $this"
            }
            requireRegisters(canVideoIndex, 0)
            requireRegisters(canVideoIndex + 1, 1)
            requireRegisters(canVideoIndex + 2, 1)
            requireRegisters(returnImageEditIndex, 8)

            val returnImageEditTarget = getInstruction(returnImageEditIndex)
            replaceInstruction(
                canVideoIndex,
                "invoke-static {v0}, ${GrokNames.POST_MENU}->${GrokNames.POST_IMAGINE_DISABLED_METHOD}(${GrokNames.POST_STATE})Z",
            )
            removeInstructions(canVideoIndex + 2, 1)
            addInstructionsWithLabels(
                canVideoIndex + 2,
                "if-nez v1, :return_image_edit",
                ExternalLabel("return_image_edit", returnImageEditTarget),
            )
        }

        // 2. Use nb.r (selected Image/Video mode) for attachment quota resolution in Lb80/g1;->B
        //    on any finished non-moderated Ll8/f image when Imagine is enabled (!Lb80/g1;->i0).
        PostAttachmentQuotaFingerprint.method.apply {
            requireRegisterCount(3)
            val instructions = implementation!!.instructions
            val canVideoIndex = indexOfReference(
                Opcode.INVOKE_STATIC,
                "${GrokNames.POST_MENU}->H(${GrokNames.POST_STATE})Z",
            )
            val fallbackIndex = canVideoIndex + 5
            check(
                instructions[canVideoIndex + 1].opcode == Opcode.MOVE_RESULT &&
                    instructions[canVideoIndex + 2].opcode == Opcode.IF_EQZ &&
                    instructions[fallbackIndex].opcode == Opcode.SGET_OBJECT,
            ) {
                "Attachment quota mode gate in Lb80/g1;->B does not match original smali: $this"
            }
            requireRegisters(canVideoIndex, 2)
            requireRegisters(canVideoIndex + 1, 0)
            requireRegisters(canVideoIndex + 2, 0)
            requireRegisters(fallbackIndex, 1)

            // Replace in place at canVideoIndex so the earlier if-eqz branch targeting index 12 stays attached.
            val fallbackTarget = getInstruction(fallbackIndex)
            replaceInstruction(
                canVideoIndex,
                "invoke-static {p0}, ${GrokNames.POST_MENU}->${GrokNames.POST_IMAGE_MEDIA_METHOD}(${GrokNames.POST_STATE})${GrokNames.IMAGE_POST}",
            )
            replaceInstruction(canVideoIndex + 1, "move-result-object v0")
            removeInstructions(canVideoIndex + 2, 1)
            addInstructionsWithLabels(
                canVideoIndex + 2,
                """
                    if-eqz v0, :fallback_image_mode
                    invoke-static {p0}, ${GrokNames.POST_MENU}->${GrokNames.POST_IMAGINE_DISABLED_METHOD}(${GrokNames.POST_STATE})Z
                    move-result v0
                    if-nez v0, :fallback_image_mode
                """,
                ExternalLabel("fallback_image_mode", fallbackTarget),
            )
        }

        // 3. Do not add Lb80/ch;->d(nb).size() a second time in Lb80/g1;->i when nb.y already
        //    contains a PreSeed item (Lb8/i;->a) seeded for Media Viewer Video mode.
        PostAttachmentStripFingerprint.method.apply {
            requireRegisterCount(17)
            val instructions = implementation!!.instructions
            val userOriginIndex = indexOfReference(
                Opcode.SGET_OBJECT,
                "${GrokNames.ATTACHMENT_ORIGIN}->c:${GrokNames.ATTACHMENT_ORIGIN}",
            )
            val zeroSeedCountIndex = userOriginIndex + 2
            check(
                instructions[userOriginIndex + 1].opcode == Opcode.IF_NE &&
                    instructions[zeroSeedCountIndex].opcode == Opcode.MOVE,
            ) {
                "Attachment quota deduction loop in Lb80/g1;->i does not match original smali: $this"
            }
            requireRegisters(userOriginIndex, 5)
            requireRegisters(userOriginIndex + 1, 3, 5)
            requireRegisters(zeroSeedCountIndex, 0, 4)

            val zeroSeedCountTarget = getInstruction(zeroSeedCountIndex)
            addInstructionsWithLabels(
                userOriginIndex,
                """
                    sget-object v5, ${GrokNames.ATTACHMENT_ORIGIN}->${GrokNames.ATTACHMENT_ORIGIN_PRESEED_FIELD}:${GrokNames.ATTACHMENT_ORIGIN}
                    if-eq v3, v5, :already_seeded
                """,
                ExternalLabel("already_seeded", zeroSeedCountTarget),
            )
        }
    }
}
