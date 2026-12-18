package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val LOCKET_PRIVACY = "$LOCKET_EXT/privacy/LocketPrivacy;"

@Suppress("unused")
val locketAdsAndPrivacyPatch = patch(
    name = "Ad-Free & Privacy Suite",
    description = "Removes History ads and upsell clutter, blocks telemetry/Sentry screenshots, " +
        "enables Ghost mode (Lockets & Chat), EXIF scrubbing, watermark removal, " +
        "screenshot privacy, and keeping deleted Lockets (configurable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("adsPatchRegistered")
        registerLocketSetting("privacyPatchRegistered")

        // 1. Ghost mode for Lockets (block markMomentAsViewed)
        run {
            val method = LocketMarkMomentViewedFingerprint.matchSingle().method
            val body = method.instructions.toList()
            val index = body.indexOfFirst { insn ->
                (insn as? ReferenceInstruction)?.reference?.toString() == "markMomentAsViewed"
            }
            if (index < 0) {
                throw PatchException("Could not locate markMomentAsViewed callable load.")
            }
            val scratch = (body[index] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Viewed-receipt lambda has no target register.")
            method.addInstructions(
                index,
                """
                    invoke-static {}, $LOCKET_PRIVACY->shouldBlockViewedMoment()Z
                    move-result v$scratch
                    if-eqz v$scratch, :send_viewed
                    sget-object v$scratch, Lkotlin/Unit;->a:Lkotlin/Unit;
                    return-object v$scratch
                    :send_viewed
                    nop
                """.trimIndent(),
            )
        }

        // 2. Ghost mode for Chat (block markAsRead)
        run {
            val method = LocketGroupMarkAsReadFingerprint.matchSingle().method
            val body = method.instructions.toList()
            val insertions = body.indices.filter { index ->
                body[index].opcode == Opcode.NEW_INSTANCE &&
                    (body[index] as? ReferenceInstruction)?.reference?.toString() == "Lpa;"
            }
            if (insertions.isEmpty()) {
                throw PatchException("Could not locate markAsRead command sites.")
            }
            for (index in insertions.sortedDescending()) {
                val scratch = (body[index] as OneRegisterInstruction).registerA
                method.addInstructions(
                    index,
                    """
                        invoke-static {}, $LOCKET_PRIVACY->shouldBlockGroupRead()Z
                        move-result v$scratch
                        if-eqz v$scratch, :send_read
                        sget-object v$scratch, Lfz6;->a:Lfz6;
                        return-object v$scratch
                        :send_read
                        nop
                    """.trimIndent(),
                )
            }
        }

        // 3. Remove share watermarks (swap watermark bitmap with 1x1 transparent bitmap)
        run {
            val method = LocketShareComposerFingerprint.matchSingle().method
            val body = method.instructions.toList()
            val scaledIndex = body.indexOfFirst { insn ->
                (insn as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Landroid/graphics/Bitmap;->createScaledBitmap(") == true
            }
            if (scaledIndex < 0) {
                throw PatchException("Could not locate watermark scaling call.")
            }
            val scaledMoveIndex = (scaledIndex + 1..minOf(body.lastIndex, scaledIndex + 3))
                .firstOrNull { body[it].opcode == Opcode.MOVE_RESULT_OBJECT }
                ?: throw PatchException("Could not locate scaled watermark bitmap register.")
            val watermarkReg = (body[scaledMoveIndex] as OneRegisterInstruction).registerA

            val drawIndex = (scaledIndex..minOf(body.lastIndex, scaledIndex + 80)).firstOrNull { idx ->
                val insn = body[idx]
                (insn as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V") == true &&
                    (insn as? FiveRegisterInstruction)?.registerD == watermarkReg
            } ?: throw PatchException("Could not locate watermark draw call.")

            method.addInstructions(
                drawIndex,
                """
                    invoke-static/range {v$watermarkReg .. v$watermarkReg}, $LOCKET_PRIVACY->applyShareWatermarkSetting(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                    move-result-object v$watermarkReg
                """.trimIndent(),
            )
        }

        // 4. Scrub EXIF metadata before local file upload
        LocketStoragePutFileFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static {p1}, $LOCKET_EXIF_SCRUBBER->scrubBeforeUpload(Landroid/net/Uri;)V",
        )

        // 5. Block Sentry screenshot attachment when telemetry or screenshot privacy is enabled
        LocketSentryAttachScreenshotFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p1}, $LOCKET_PRIVACY->effectiveAttachScreenshot(Z)Z
                move-result p1
            """.trimIndent(),
        )

        // 6. Keep deleted Lockets in History cache
        run {
            val method = LocketDeletedMomentsQueryFingerprint.matchSingle().method
            val impl = method.implementation
                ?: throw PatchException("Deleted-moments query has no mutable implementation.")
            val body = impl.instructions.toList()
            val stringSites = body.indices.filter { idx ->
                ((body[idx] as? ReferenceInstruction)?.reference as? StringReference)
                    ?.string == "deleted_moments"
            }
            if (stringSites.size != 1) {
                throw PatchException("Expected 1 deleted_moments query, found ${stringSites.size}.")
            }
            val addIndex = (stringSites.single() + 1..body.lastIndex).firstOrNull { idx ->
                (body[idx] as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ljava/util/Collection;->add") == true
            } ?: throw PatchException("Could not locate deleted-moment id insertion.")

            val getter = body.getOrNull(addIndex - 2) as? ReferenceInstruction
                ?: throw PatchException("Unexpected deleted-moment id loop shape.")
            if (!getter.reference.toString().contains("Lzl4;->f()Ljava/lang/String;") ||
                body[addIndex - 1].opcode != Opcode.MOVE_RESULT_OBJECT
            ) {
                throw PatchException("Unexpected deleted-moment id loop shape.")
            }
            impl.removeInstruction(addIndex)
            impl.removeInstruction(addIndex - 1)
            impl.removeInstruction(addIndex - 2)
        }
    }
}
