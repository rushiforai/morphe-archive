package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction23x
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketActivityResultFingerprint
import me.toidicakhia.patches.locket.LocketCameraLayoutFingerprint
import me.toidicakhia.patches.locket.LocketCameraModeSelectorFingerprint
import me.toidicakhia.patches.locket.LocketCaptureFooterFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketDockLg2Fingerprint
import me.toidicakhia.patches.locket.LocketDockOq7Fingerprint
import me.toidicakhia.patches.locket.LocketFlashButtonFingerprint
import me.toidicakhia.patches.locket.LocketFlipButtonInitFingerprint
import me.toidicakhia.patches.locket.LocketGmObjectInitFingerprint
import me.toidicakhia.patches.locket.LocketGmZuInitFingerprint
import me.toidicakhia.patches.locket.LocketHistoryAccessoriesFingerprint
import me.toidicakhia.patches.locket.LocketHistoryCardLayoutFingerprint
import me.toidicakhia.patches.locket.LocketHistoryViewerLayoutFingerprint
import me.toidicakhia.patches.locket.LocketLibraryPickResultFingerprint
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketPreviewControlsInitFingerprint
import me.toidicakhia.patches.locket.LocketPreviewShapeFingerprint
import me.toidicakhia.patches.locket.LocketRightControlsContentFingerprint
import me.toidicakhia.patches.locket.LocketPreparedMediaReadFingerprint
import me.toidicakhia.patches.locket.LocketSendReactorInitFingerprint
import me.toidicakhia.patches.locket.LocketVideoModeEffectInitFingerprint
import me.toidicakhia.patches.locket.LocketSendActionInitFingerprint
import me.toidicakhia.patches.locket.LocketSendFooterInitFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketShutterRowFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val COMPACT_SCALE = "Lme/toidicakhia/extension/locket/camera/LocketCompactPreviewScale;"
private const val COVER_RAIL = "Lme/toidicakhia/extension/locket/camera/LocketCoverRail;"

/**
 * Adapts the camera screen to short cover displays (e.g. Galaxy Z Flip
 * outer screen, where the stock portrait column pushes the shutter,
 * gallery and flip controls off the bottom).
 *
 * <p>On tall screens nothing changes. When the stock short-screen flag
 * (maxHeight/maxWidth below 1.8, computed by `bj2` and carried into
 * `fj2.a` in register v45) is set, the layout becomes a side-rail
 * design:
 *
 * <ul>
 *   <li>the preview aligns to the start edge and takes 75% of the
 *       width instead of the full width (upstream Split Studio
 *       cameraWidth at cover sizes);</li>
 *   <li>the stock square viewfinder clip drops from a 60% corner
 *       radius (a circle on the square cover preview) to 15%, giving
 *       the rounded-rectangle viewfinder of the Split Studio design
 *       (upstream borderRadius = cameraWidth / 6.9);</li>
 *   <li>the bottom navigation dock pill collapses to zero width and
 *       height (upstream FloatingNavBar auto-hide, 6dp reserved);</li>
 *   <li>the capture footer column aligns its content to the end edge,
 *       moving the controls under the right side of the preview;</li>
 *   <li>the capture footer row in `lj2.f` switches from its Row policy
 *       to a Column policy, stacking gallery, shutter and flip
 *       vertically (the shutter button's own box in `cl2.a` likewise
 *       switches from Box to Column policy), and the stock
 *       flash/retake footer button (`rhg.a`) is silenced so it does
 *       not peek out at the bottom-right corner (the rail overlay
 *       provides its own flash toggle);</li>
 *   <li>the layout budget shrink keeps preview + controls inside the
 *       available height: when the remaining budget goes negative the
 *       preview side loses the deficit plus a 48dp allowance (floored
 *       at 48dp), the leftover spacing becomes a fixed 16dp above and
 *       below the preview (shrinking it by the same amount so the
 *       History row sits 16dp lower instead of touching the preview),
 *       the footer horizontal padding is zeroed, and the shutter
 *       button size is clamped to at least 56dp like upstream.</li>
 * </ul>
 *
 * <p>The companion extension hook lowers the resource density to 80%
 * on short viewports so every dp-sized control (dock, Friends pill)
 * shrinks as well, and publishes the short-screen state (from the
 * window aspect) for the shutter row and footer alignment hooks.
 * Disabling the patch restores the stock layout.
 */
@Suppress("unused")
val locketCompactCameraPreviewPatch = bytecodePatch(
    name = "Compact camera layout for cover screens",
    description = "Adapts the camera screen to short cover-screen viewports: the preview " +
        "moves to the left and the capture buttons stack in a side rail so they stay " +
        "on-screen. Tall screens are unchanged.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markCompactPreviewPatchApplied()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $COMPACT_SCALE->apply(Landroid/app/Activity;)V")
            addInstruction(1, "invoke-static {p0}, $COVER_RAIL->install(Landroid/app/Activity;)V")
        }

        fun findInvoke(
            instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
            referencePart: String
        ): Int {
            val found = instructions.indices.filter { index ->
                val instruction = instructions[index]
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    (instruction as? ReferenceInstruction)?.reference?.toString()
                        ?.contains(referencePart) == true
            }
            if (found.size != 1) {
                throw PatchException(
                    "Expected one $referencePart call, found ${found.size}."
                )
            }
            return found.single()
        }

        // Capture row: Box policy -> Column policy on cover screens so the
        // gallery/shutter/flip stack vertically in the side rail. The
        // row callbacks are also captured for the cover rail overlay,
        // whose gallery/flip buttons invoke the stock actions.
        val shutterMethod = LocketShutterRowFingerprint.matchSingle().method
        shutterMethod.addInstruction(
            0,
            "invoke-static/range {p0 .. p9}, $COVER_RAIL->captureShutterRow(FLjava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V"
        )
        // The native shutter row is silenced on cover screens; the rail
        // overlay provides gallery/shutter/flip beside the preview.
        shutterMethod.addInstructions(
            1,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v0
                if-eqz v0, :cover_native_shutter_stock
                return-void
                :cover_native_shutter_stock
                nop
            """.trimIndent()
        )
        // The stock flash/retake footer button is silenced on cover
        // screens: the footer column alignment leaves it peeking
        // at the bottom-right corner, and the rail overlay already
        // provides the flash toggle inside the preview.
        val flashButtonMethod = LocketFlashButtonFingerprint.matchSingle().method
        flashButtonMethod.addInstructions(
            0,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v0
                if-eqz v0, :cover_flash_stock
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v0
                :cover_flash_stock
                nop
            """.trimIndent()
        )

        val flipInitMethod = LocketFlipButtonInitFingerprint.matchSingle().method
        val superCall = flipInitMethod.instructions.toList().indices.firstOrNull { index ->
            val instruction = flipInitMethod.instructions.toList()[index]
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ljava/lang/Object;-><init>()V") == true
        } ?: throw PatchException("Could not find the super call in Loj2;-><init>.")
        flipInitMethod.addInstruction(
            superCall + 1,
            "invoke-static/range {p0 .. p8}, $COVER_RAIL->captureFlipRow(Ljava/lang/Object;Z" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;ZLjava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        val previewInitMethod = LocketPreviewControlsInitFingerprint.matchSingle().method
        val previewSuperCall = previewInitMethod.instructions.toList().indices.firstOrNull { index ->
            val instruction = previewInitMethod.instructions.toList()[index]
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ljava/lang/Object;-><init>()V") == true
        } ?: throw PatchException("Could not find the super call in Lrhg;-><init>.")
        previewInitMethod.addInstruction(
            previewSuperCall + 1,
            "invoke-static/range {p0 .. p9}, $COVER_RAIL->capturePreviewRow(Ljava/lang/Object;Z" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Z" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        val sendInitMethod = LocketSendFooterInitFingerprint.matchSingle().method
        val sendSuperCall = sendInitMethod.instructions.toList().indices.firstOrNull { index ->
            val instruction = sendInitMethod.instructions.toList()[index]
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ljava/lang/Object;-><init>()V") == true
        } ?: throw PatchException("Could not find the super call in Lpj2;-><init>.")
        sendInitMethod.addInstruction(
            sendSuperCall + 1,
            "invoke-static/range {p0 .. p10}, $COVER_RAIL->captureSendCandidates(Ljava/lang/Object;ZZ" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;ZLjava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        // Capture the stock send-action lambda (`sy6` kind 22) at
        // construction so the cover rail Send button can invoke the
        // exact stock send handler.
        val sendActionInitMethod = LocketSendActionInitFingerprint.matchSingle().method
        val sendActionSuperCall = sendActionInitMethod.instructions.toList().indices.firstOrNull { index ->
            val instruction = sendActionInitMethod.instructions.toList()[index]
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ljava/lang/Object;-><init>()V") == true
        } ?: throw PatchException("Could not find the super call in Lsy6;-><init>.")
        sendActionInitMethod.addInstruction(
            sendActionSuperCall + 1,
            "invoke-static/range {p0 .. p5}, $COVER_RAIL->captureSy6(Ljava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;B)V"
        )

        // Capture the stock send reactor (`jf` kind 3) at
        // construction so the cover rail Send button can invoke the
        // exact stock send sequence.
        val sendReactorInitMethod = LocketSendReactorInitFingerprint.matchSingle().method
        val sendReactorSuperCall = sendReactorInitMethod.instructions.toList().indices.firstOrNull { index ->
            val instruction = sendReactorInitMethod.instructions.toList()[index]
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ljava/lang/Object;-><init>()V") == true
        } ?: throw PatchException("Could not find the super call in Ljf;-><init>.")
        sendReactorInitMethod.addInstruction(
            sendReactorSuperCall + 1,
            "invoke-static/range {p0 .. p6}, $COVER_RAIL->captureSendReactor(Ljava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;" +
                "Ljava/lang/Object;B)V"
        )

        // Capture the video-mode sync effect (`yh2`) at construction
        // so the cover rail long-press can set its mode holder.
        val videoModeEffectInitMethod =
            LocketVideoModeEffectInitFingerprint.matchSingle().method
        val videoModeSuperCall = videoModeEffectInitMethod.instructions.toList().indices.firstOrNull { index ->
            val instruction = videoModeEffectInitMethod.instructions.toList()[index]
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ljava/lang/Object;-><init>()V") == true
        } ?: throw PatchException("Could not find the super call in Lyh2;-><init>.")
        videoModeEffectInitMethod.addInstruction(
            videoModeSuperCall + 1,
            "invoke-static/range {p0 .. p11}, $COVER_RAIL->captureVideoModeEffect(Ljava/lang/Object;ZZ" +
                "Ljava/lang/Object;Ljava/lang/Object;ZLjava/lang/Object;Ljava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        // Capture the prepared-media state holder (`oq7.i` argument)
        // so the cover rail can read the live `s79` media at send time.
        val preparedMediaReadMethod =
            LocketPreparedMediaReadFingerprint.matchSingle().method
        preparedMediaReadMethod.addInstruction(
            0,
            "invoke-static {p0}, $COVER_RAIL->captureS79Holder(Ljava/lang/Object;)V"
        )

        // Capture the mode 6 picker dispatcher at construction (the
        // stock gallery button is collapsed in the rail layout, so its
        // own picker may never run to trigger the entry hook).
        listOf(
            LocketGmObjectInitFingerprint,
            LocketGmZuInitFingerprint
        ).forEach { fingerprint ->
            val initMethod = fingerprint.matchSingle().method
            val superCall = initMethod.instructions.toList().indices.firstOrNull { index ->
                val instruction = initMethod.instructions.toList()[index]
                instruction.opcode == Opcode.INVOKE_DIRECT &&
                    (instruction as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("Ljava/lang/Object;-><init>()V") == true
            } ?: throw PatchException("Could not find the super call in a Lgm;-><init>.")
            initMethod.addInstruction(
                superCall + 1,
                "invoke-static {p0}, $COVER_RAIL->captureDispatcher(Ljava/lang/Object;)V"
            )
        }

        // Capture the stock picker result dispatcher so the cover rail
        // picker can hand its Uri to the stock cropper flow.
        LocketLibraryPickResultFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static {p0}, $COVER_RAIL->captureDispatcher(Ljava/lang/Object;)V"
        )

        // Route the cover rail picker's result (launched with the
        // deprecated startActivityForResult because the activity
        // result library classes are obfuscated) into the captured
        // stock pick callbacks.
        LocketActivityResultFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const v0, 0xc0de
                if-ne p1, v0, :cover_picker_stock
                invoke-static {p1, p2, p3}, $COVER_RAIL->handlePickerResult(IILandroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :cover_picker_stock
                return-void
                :cover_picker_stock
                nop
            """.trimIndent()
        )
        val shutterInstructions = shutterMethod.instructions.toList()
        val shutterInvoke = findInvoke(shutterInstructions, "Leo1;->c(Lch1;Z)Ljo9;")
        val shutterStart = shutterInvoke - 2
        if (shutterStart < 0 ||
            shutterInstructions.getOrNull(shutterStart + 3)?.opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected shutter row policy site shape in Lcl2;->a.")
        }
        val shutterImplementation = shutterMethod.implementation!!
        repeat(4) { shutterImplementation.removeInstruction(shutterStart) }
        shutterMethod.addInstructions(
            shutterStart,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v6
                if-eqz v6, :shutter_stock_box
                sget-object v2, Lk53;->a:Lm53;
                goto :shutter_policy_ready
                :shutter_stock_box
                sget-object v2, Lws;->f:Lch1;
                const/4 v6, 0x0
                invoke-static {v2, v6}, Leo1;->c(Lch1;Z)Ljo9;
                move-result-object v2
                :shutter_policy_ready
                nop
            """.trimIndent()
        )

        // Capture footer alignment: start -> end on cover screens. The
        // sget loading the Start alignment sits right before the footer
        // Column policy call in lj2.f.
        val footerMethod = LocketCaptureFooterFingerprint.matchSingle().method
        val footerInstructions = footerMethod.instructions.toList()
        val footerPolicyInvoke = findInvoke(
            footerInstructions,
            "Lk53;->a(Lvq0;Lah1;Ltl6;I)Lm53;"
        )
        val footerAlignSget = (maxOf(0, footerPolicyInvoke - 6)..footerPolicyInvoke - 1).firstOrNull { index ->
            (footerInstructions[index] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Lws;->A0:Lah1;") == true
        } ?: throw PatchException("Could not find the footer alignment load in Llj2;->f.")
        val footerAlignRegister = (
            footerInstructions[footerAlignSget] as com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
            ).registerA
        footerMethod.implementation!!.removeInstruction(footerAlignSget)
        footerMethod.addInstructions(
            footerAlignSget,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v$footerAlignRegister
                if-eqz v$footerAlignRegister, :cover_footer_align_stock
                sget-object v$footerAlignRegister, Lws;->C0:Lah1;
                goto :cover_footer_align_ready
                :cover_footer_align_stock
                sget-object v$footerAlignRegister, Lws;->A0:Lah1;
                :cover_footer_align_ready
                nop
            """.trimIndent()
        )

        // Capture footer row: Row policy -> Column policy on cover
        // screens so gallery, shutter and flip stack vertically. The
        // stock branch keeps the original Row factory call untouched.
        val footerRowInstructions = footerMethod.instructions.toList()
        val footerRowInvoke = findInvoke(
            footerRowInstructions,
            "Lshd;->a(Lsq0;Lbh1;Ltl6;I)Lthd;"
        )
        if (footerRowInstructions.getOrNull(footerRowInvoke + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected footer row policy site shape in Llj2;->f.")
        }
        val footerRowImplementation = footerMethod.implementation!!
        footerRowImplementation.removeInstruction(footerRowInvoke + 1)
        footerRowImplementation.removeInstruction(footerRowInvoke)
        footerMethod.addInstructions(
            footerRowInvoke,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v21
                if-eqz v21, :cover_footer_row_stock
                sget-object v14, Ley;->d:Lqq0;
                sget-object v15, Lws;->C0:Lah1;
                invoke-static {v14, v15, v12, v11}, Lk53;->a(Lvq0;Lah1;Ltl6;I)Lm53;
                move-result-object v11
                goto :cover_footer_row_ready
                :cover_footer_row_stock
                invoke-static {v14, v15, v12, v11}, Lshd;->a(Lsq0;Lbh1;Ltl6;I)Lthd;
                move-result-object v11
                :cover_footer_row_ready
                nop
            """.trimIndent()
        )

        // Footer top padding: 50dp -> 8dp on cover screens so the
        // vertically stacked rail fits above the bottom dock.
        val footerPadInstructions = footerMethod.instructions.toList()
        val footerPadInvoke = findInvoke(footerPadInstructions, "Lgla;->S(La0a;FFI)La0a;")
        val footerPadConstant = (maxOf(0, footerPadInvoke - 32)..footerPadInvoke - 1).singleOrNull { index ->
            val instruction = footerPadInstructions[index]
            instruction.opcode == Opcode.CONST_HIGH16 &&
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0x42480000
        } ?: throw PatchException("Could not find the footer top padding in Llj2;->f.")
        footerMethod.implementation!!.removeInstruction(footerPadConstant)
        footerMethod.addInstructions(
            footerPadConstant,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v21
                if-eqz v21, :cover_footer_pad_stock
                const/high16 v14, 0x41000000
                goto :cover_footer_pad_ready
                :cover_footer_pad_stock
                const/high16 v14, 0x42480000
                :cover_footer_pad_ready
                nop
            """.trimIndent()
        )

        // Hide the bottom navigation dock on cover screens (upstream
        // FloatingNavBar auto-hide): its 203dp pill width constant in
        // the inlined dock copies becomes zero.
        listOf(LocketDockOq7Fingerprint, LocketDockLg2Fingerprint).forEach { fingerprint ->
            val dockMethod = fingerprint.matchSingle().method
            val dockInstructions = dockMethod.instructions.toList()
            val dockInvoke = dockInstructions.indices.singleOrNull { index ->
                val instruction = dockInstructions[index]
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    (instruction as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("Liee;->n(La0a;FF)La0a;") == true &&
                    (maxOf(0, index - 6)..index - 1).any { windowIndex ->
                        val windowInstruction = dockInstructions[windowIndex]
                        windowInstruction.opcode == Opcode.CONST_HIGH16 &&
                            (windowInstruction as? NarrowLiteralInstruction)?.narrowLiteral == 0x434b0000
                    }
            } ?: throw PatchException("Could not find the dock width constant in a dock copy.")
            val dockConstant = (maxOf(0, dockInvoke - 6)..dockInvoke - 1).singleOrNull { index ->
                val instruction = dockInstructions[index]
                instruction.opcode == Opcode.CONST_HIGH16 &&
                    (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0x434b0000
            } ?: throw PatchException("Could not find the dock width constant in a dock copy.")
            val dockRegister = dockInstructions[dockConstant].javaClass
                .getMethod("getRegisterA").invoke(dockInstructions[dockConstant]) as Int
            val dockHeightConstant = (dockConstant + 1..dockInvoke - 1).firstOrNull { index ->
                val instruction = dockInstructions[index]
                instruction.opcode == Opcode.CONST_HIGH16 &&
                    (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0x42580000
            } ?: throw PatchException("Could not find the dock height constant in a dock copy.")
            val dockHeightRegister = dockInstructions[dockHeightConstant].javaClass
                .getMethod("getRegisterA").invoke(dockInstructions[dockHeightConstant]) as Int
            // Multiply the width by zero on cover screens instead of
            // branching between two float constants: merging two
            // const/high16 assignments confuses the verifier, while a
            // computed float merges cleanly on both paths. The height is
            // folded to zero as well (upstream reserves only 6dp for the
            // hidden nav bar): a zero-width dock still occupies its 54dp
            // row in the root column, stealing height from the preview.
            dockMethod.addInstructions(
                dockInvoke,
                """
                    invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                    move-result v$dockHeightRegister
                    if-eqz v$dockHeightRegister, :cover_dock203_stock
                    const/high16 v$dockHeightRegister, 0x0
                    mul-float v$dockRegister, v$dockRegister, v$dockHeightRegister
                    goto :cover_dock203_ready
                    :cover_dock203_stock
                    const/high16 v$dockHeightRegister, 0x42580000
                    :cover_dock203_ready
                    nop
                """.trimIndent()
            )
        }

        val layoutMethod = LocketCameraLayoutFingerprint.matchSingle().method

        fun layoutInstructions() = layoutMethod.instructions.toList()

        // Preview width: after the padding modifier, cap the preview box
        // at 72% of the width on cover screens. v45 still holds the
        // stock short-screen flag at this point (copied from the flag
        // register at the top of the lambda and never rewritten).
        val paddingInvoke = findInvoke(layoutInstructions(), "Liee;->m(La0a;F)La0a;")
        val paddingResult = layoutInstructions()[paddingInvoke + 1]
        val previewModifierRegister = (paddingResult as BuilderInstruction11x).registerA
        if (previewModifierRegister != 11) {
            throw PatchException("Unexpected preview modifier register v$previewModifierRegister in Lfj2;->a.")
        }
        // The fraction must sit in the register right after the modifier
        // for the range invoke; v12 is live across this point, so it is
        // parked in v14 (dead right after the padding invoke) and
        // restored afterwards.
        layoutMethod.addInstructions(
            paddingInvoke + 2,
            """
                if-eqz v45, :cover_preview_width_stock
                move-object v14, v12
                const v12, 0x3f400000
                invoke-static/range {v11 .. v12}, Liee;->c(La0a;F)La0a;
                move-result-object v11
                move-object v12, v14
                :cover_preview_width_stock
                nop
            """.trimIndent()
        )

        // Preview alignment: centre -> start on cover screens. The
        // CentreHorizontally sget sits right before the single
        // align-element construction in fj2.a.
        val alignSget = layoutInstructions().indices.firstOrNull { index ->
            (layoutInstructions()[index] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Lws;->B0:Lah1;") == true
        } ?: throw PatchException("Could not find the preview alignment load in Lfj2;->a.")
        val alignRegister = (
            layoutInstructions()[alignSget] as com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
            ).registerA
        layoutMethod.implementation!!.removeInstruction(alignSget)
        layoutMethod.addInstructions(
            alignSget,
            """
                if-eqz v45, :cover_align_stock
                sget-object v$alignRegister, Lws;->A0:Lah1;
                goto :cover_align_ready
                :cover_align_stock
                sget-object v$alignRegister, Lws;->B0:Lah1;
                :cover_align_ready
                nop
            """.trimIndent()
        )

        // Layout budget shrink (see KDoc). The budget site divides the
        // remaining height by two in v4:
        //   v32 = maxHeight * 0.12f        (shutter button size)
        //   v4  = maxHeight - topPad - margin - v7 - 28f - 2*controlPad - 40f
        //   v4 /= 2                        (leftover spacing, v7 = preview side)
        val budgetInstructions = layoutInstructions()
        val sites = budgetInstructions.indices.filter { index ->
            val div = budgetInstructions[index] as? BuilderInstruction23x
            if (div?.opcode != Opcode.DIV_FLOAT ||
                div.registerA != 4 || div.registerB != 4 || div.registerC != 18
            ) {
                return@filter false
            }
            val window = (maxOf(0, index - 16)..index)
            val hasShutterFraction = window.any { windowIndex ->
                (budgetInstructions[windowIndex] as? NarrowLiteralInstruction)?.narrowLiteral == 0x3df5c28f
            }
            val hasPreviewSubtraction = window.any { windowIndex ->
                when (val instruction = budgetInstructions[windowIndex]) {
                    is BuilderInstruction12x ->
                        instruction.opcode == Opcode.SUB_FLOAT_2ADDR &&
                            instruction.registerA == 4 && instruction.registerB == 7
                    is BuilderInstruction23x ->
                        instruction.opcode == Opcode.SUB_FLOAT &&
                            instruction.registerA == 4 && instruction.registerC == 7
                    else -> false
                }
            }
            val hasShutterMultiplication = window.any { windowIndex ->
                val mul = budgetInstructions[windowIndex] as? BuilderInstruction23x
                mul?.opcode == Opcode.MUL_FLOAT &&
                    mul.registerA == 32 && mul.registerB == 4
            }
            val hasScreenFlagCopy = (maxOf(0, index - 60)..index).any { windowIndex ->
                budgetInstructions[windowIndex].opcode == Opcode.MOVE_FROM16
            }
            hasShutterFraction && hasPreviewSubtraction && hasShutterMultiplication && hasScreenFlagCopy
        }
        if (sites.size != 1) {
            throw PatchException(
                "Expected one camera layout budget site in Lfj2;->a, found ${sites.size}."
            )
        }

        layoutMethod.addInstructions(
            sites.single() + 1,
            """
                const/high16 v19, 0x0
                cmpg-float v19, v4, v19
                if-gez v19, :cover_budget_done
                add-float v7, v7, v4
                const/high16 v19, 0x42400000
                sub-float v7, v7, v19
                const/high16 v19, 0x42400000
                cmpg-float v4, v7, v19
                if-gez v4, :cover_preview_ready
                move/from16 v7, v19
                :cover_preview_ready
                const/high16 v19, 0x42700000
                cmpg-float v4, v32, v19
                if-gez v4, :cover_shutter_ready
                move/from16 v32, v19
                :cover_shutter_ready
                const/high16 v20, 0x0
                const/high16 v19, 0x41800000
                sub-float v7, v7, v19
                const/high16 v4, 0x41800000
                :cover_budget_done
            """.trimIndent()
        )

        // Stock right-controls content (`oj2.a`): the end-aligned
        // column renders a duplicated flip camera button at the
        // bottom-right (beside History). The rail overlay provides the
        // flip control, so skip the stock emit on cover. Its
        // constructor still runs, keeping the rail's callbacks bound.
        LocketRightControlsContentFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v0
                if-eqz v0, :cover_stock_right_controls_visible
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v0
                :cover_stock_right_controls_visible
                nop
            """.trimIndent()
        )

        // Preview shape: stock clips the square viewfinder with a 60%
        // rounded-corner shape, which renders as a circle on cover
        // screens. Split Studio uses a rounded rectangle (upstream
        // borderRadius = cameraWidth / 6.9, about 15% of the viewfinder
        // side), so the corner percentage drops to 15% while folded.
        val previewShapeMethod = LocketPreviewShapeFingerprint.matchSingle().method
        val previewShapeInstructions = previewShapeMethod.instructions.toList()
        val previewShapeConstant = previewShapeInstructions.indices.singleOrNull { index ->
            val instruction = previewShapeInstructions[index]
            instruction.opcode == Opcode.CONST_HIGH16 &&
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0x42700000
        } ?: throw PatchException("Could not find the preview corner percentage in Lne7;->a.")
        previewShapeMethod.implementation!!.removeInstruction(previewShapeConstant)
        previewShapeMethod.addInstructions(
            previewShapeConstant,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v22
                if-eqz v22, :cover_preview_shape_stock
                const/high16 v3, 0x41700000
                goto :cover_preview_shape_ready
                :cover_preview_shape_stock
                const/high16 v3, 0x42700000
                :cover_preview_shape_ready
                nop
            """.trimIndent()
        )

        // Stock Photo/Video mode selector (`yz1.b`): skipped on cover
        // screens because LocketCoverRail renders its own ModePillView
        // synced with cover tap-to-record. Without this, two Photo/Video
        // pills stack on top of each other inside the preview.
        LocketCameraModeSelectorFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v0
                if-eqz v0, :cover_mode_selector_stock
                return-void
                :cover_mode_selector_stock
                nop
            """.trimIndent()
        )

        // History viewer (`il7.a`): on cover screens, tighten the bottom
        // offset of the reply/activity bar (102dp -> 76dp) and clamp the
        // photo card side length (`v25`) to fit the remaining vertical
        // height so the photo stays a 1:1 square and the sender byline
        // below it is never crushed to 0px.
        val historyViewerMethod = LocketHistoryViewerLayoutFingerprint.matchSingle().method
        val historyViewerInstructions = historyViewerMethod.instructions.toList()
        val replyOffsetIndex = historyViewerInstructions.indices.singleOrNull { index ->
            val instruction = historyViewerInstructions[index]
            instruction.opcode == Opcode.CONST_HIGH16 &&
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0x42cc0000
        } ?: throw PatchException("Could not find the 102dp reply bar offset in Lil7;->a.")
        val replyOffsetReg = historyViewerInstructions[replyOffsetIndex].javaClass
            .getMethod("getRegisterA").invoke(historyViewerInstructions[replyOffsetIndex]) as Int
        val nl7InitIndex = historyViewerInstructions.indices.singleOrNull { index ->
            val instruction = historyViewerInstructions[index]
            instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Lnl7;-><init>(") == true
        } ?: throw PatchException("Could not find the Lnl7;-><init> call in Lil7;->a.")

        // Patch the higher-index site first so nl7InitIndex stays valid.
        historyViewerMethod.addInstructions(
            replyOffsetIndex + 1,
            """
                invoke-static/range {v$replyOffsetReg .. v$replyOffsetReg}, $COMPACT_SCALE->historyReplyBottomOffset(F)F
                move-result v$replyOffsetReg
            """.trimIndent()
        )
        historyViewerMethod.addInstructions(
            nl7InitIndex,
            """
                invoke-virtual {v2}, Lto1;->c()F
                move-result v1
                invoke-static {v1}, $COMPACT_SCALE->setHistoryViewportHeight(F)V
                invoke-static/range {v25 .. v28}, $COMPACT_SCALE->clampHistoryCardSize(FFFF)F
                move-result v25
            """.trimIndent()
        )

        // History card (`ci7.c`): tighten the card Column's bottom reserve
        // (158dp -> 136dp) on cover screens to match the lowered reply bar.
        val historyCardMethod = LocketHistoryCardLayoutFingerprint.matchSingle().method
        val historyCardInstructions = historyCardMethod.instructions.toList()
        val cardBottomIndex = historyCardInstructions.indices.singleOrNull { index ->
            val instruction = historyCardInstructions[index]
            instruction.opcode == Opcode.CONST_HIGH16 &&
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0x431e0000
        } ?: throw PatchException("Could not find the 158dp card bottom reserve in Lci7;->c.")
        val cardBottomReg = historyCardInstructions[cardBottomIndex].javaClass
            .getMethod("getRegisterA").invoke(historyCardInstructions[cardBottomIndex]) as Int
        historyCardMethod.addInstructions(
            cardBottomIndex + 1,
            """
                invoke-static {v$cardBottomReg}, $COMPACT_SCALE->historyCardBottomOffset(F)F
                move-result v$cardBottomReg
            """.trimIndent()
        )
        // Capture the stock floating dock's Home/Camera return callback (`oq7.c`
        // arg 2) so the Z Flip cover History bar's Move-to-top button can jump
        // back to the Camera while the dock itself is collapsed.
        LocketDockOq7Fingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static/range {p2 .. p2}, $COMPACT_SCALE->captureReturnToCamera(Ljava/lang/Object;)V"
        )

        // History bottom accessories (`fq7.a`): on Z Flip cover screens ONLY,
        // place Gallery (`start = 20dp`), Share (`start = 86dp`), and a native
        // circular Move-to-top button (`start = 152dp`, `ic_history_chevron`
        // rotated 180deg) side-by-side on the bottom-left so all three stay
        // clear of the Z Flip cover camera cutout. Tall screens are untouched.
        val historyAccessoriesMethod = LocketHistoryAccessoriesFingerprint.matchSingle().method
        val accessoriesInstructions = historyAccessoriesMethod.instructions.toList()
        val lg2KCalls = accessoriesInstructions.indices.filter { index ->
            val instruction = accessoriesInstructions[index]
            instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Llg2;->k(") == true
        }
        if (lg2KCalls.size != 2) {
            throw PatchException("Expected two Llg2;->k calls in Lfq7;->a, found ${lg2KCalls.size}.")
        }
        val galleryCallIndex = lg2KCalls[0]
        val shareAlignIndex = (galleryCallIndex + 1 until lg2KCalls[1]).singleOrNull { index ->
            val instruction = accessoriesInstructions[index]
            instruction.opcode == Opcode.SGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Lws;->i:Lch1;") == true
        } ?: throw PatchException("Could not find the Share button CenterEnd alignment in Lfq7;->a.")
        if (accessoriesInstructions.getOrNull(shareAlignIndex + 8)?.opcode != Opcode.INVOKE_STATIC_RANGE ||
            (accessoriesInstructions[shareAlignIndex + 8] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Lgla;->U(La0a;FFFFI)La0a;") != true ||
            accessoriesInstructions.getOrNull(shareAlignIndex + 9)?.opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected Share button padding sequence in Lfq7;->a.")
        }
        val accessoriesImpl = historyAccessoriesMethod.implementation!!
        // Patch the higher-index Share placement site first so galleryCallIndex stays valid.
        repeat(10) { accessoriesImpl.removeInstruction(shareAlignIndex) }
        historyAccessoriesMethod.addInstructions(
            shareAlignIndex,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v3
                if-eqz v3, :cover_share_stock
                sget-object v3, Lws;->e:Lch1;
                invoke-virtual {v2, v10, v3}, Lro1;->a(La0a;Lxs;)La0a;
                move-result-object v18
                const/high16 v19, 0x42ac0000
                const/16 v20, 0x0
                const/16 v21, 0x0
                const/16 v22, 0x0
                const/16 v23, 0xe
                invoke-static/range {v18 .. v23}, Lgla;->U(La0a;FFFFI)La0a;
                move-result-object v2
                goto :cover_share_ready
                :cover_share_stock
                sget-object v3, Lws;->i:Lch1;
                invoke-virtual {v2, v10, v3}, Lro1;->a(La0a;Lxs;)La0a;
                move-result-object v18
                const/16 v19, 0x0
                const/16 v20, 0x0
                move/from16 v21, v5
                const/16 v22, 0x0
                const/16 v23, 0xb
                invoke-static/range {v18 .. v23}, Lgla;->U(La0a;FFFFI)La0a;
                move-result-object v2
                :cover_share_ready
                nop
            """.trimIndent()
        )
        // Insert the Z Flip cover Move-to-top button right after Gallery (`galleryCallIndex + 2`,
        // right after `move-object/from16 v9, v21` where v3 and v14..v23 except v17 are dead).
        historyAccessoriesMethod.addInstructions(
            galleryCallIndex + 2,
            """
                const v3, 0x5f3759df
                invoke-virtual {v9, v3}, Ltl6;->g0(I)V
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v3
                if-eqz v3, :cover_top_btn_done
                sget-object v3, Lws;->e:Lch1;
                invoke-virtual {v2, v10, v3}, Lro1;->a(La0a;Lxs;)La0a;
                move-result-object v18
                const/high16 v19, 0x43180000
                const/16 v20, 0x0
                const/16 v21, 0x0
                const/16 v22, 0x0
                const/16 v23, 0xe
                invoke-static/range {v18 .. v23}, Lgla;->U(La0a;FFFFI)La0a;
                move-result-object v3
                invoke-interface {v3, v1}, La0a;->G(La0a;)La0a;
                move-result-object v18
                const/16 v19, 0x0
                const/high16 v20, 0x43340000
                const/16 v21, 0x0
                const/16 v22, 0x1804
                invoke-static/range {v18 .. v22}, Lhs0;->K(La0a;FFLx6e;I)La0a;
                move-result-object v16
                const v14, 0x7f070172
                const-string v15, "Move to top"
                const/16 v18, 0x0
                const/16 v19, 0x0
                invoke-static {}, $COMPACT_SCALE->getReturnToCameraAction()Lkotlin/jvm/functions/Function0;
                move-result-object v20
                move-object/from16 v21, v9
                const/16 v22, 0x0
                const/16 v23, 0x30
                invoke-static/range {v14 .. v23}, Llg2;->k(ILjava/lang/String;La0a;ZZLlm7;Lkotlin/jvm/functions/Function0;Ltl6;II)V
                :cover_top_btn_done
                const/4 v3, 0x0
                invoke-virtual {v9, v3}, Ltl6;->q(Z)V
            """.trimIndent()
        )
    }
}
