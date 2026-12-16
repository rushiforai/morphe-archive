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
 * `gk2.a` in register v45) is set, the layout becomes a side-rail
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
 *   <li>the capture footer row in `mk2.f` switches from its Row policy
 *       to a Column policy, stacking gallery, shutter and flip
 *       vertically (the shutter button's own box in `cm2.a` likewise
 *       switches from Box to Column policy), and the stock
 *       flash/retake footer button (`fpg.a`) is silenced so it does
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
            // Range form: p0 is v16 in MainActivity.onCreate (.locals 16) in 2.5.1,
            // which the 4-bit {p0} invoke form cannot encode.
            addInstruction(1, "invoke-static/range {p0 .. p0}, $COMPACT_SCALE->apply(Landroid/app/Activity;)V")
            addInstruction(1, "invoke-static/range {p0 .. p0}, $COVER_RAIL->install(Landroid/app/Activity;)V")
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
        } ?: throw PatchException("Could not find the super call in Lqk2;-><init>.")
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
        } ?: throw PatchException("Could not find the super call in Lfpg;-><init>.")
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
        } ?: throw PatchException("Could not find the super call in Lrk2;-><init>.")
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
        } ?: throw PatchException("Could not find the super call in Lb17;-><init>.")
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
        } ?: throw PatchException("Could not find the super call in Lqf;-><init>.")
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
        } ?: throw PatchException("Could not find the super call in Lyi2;-><init>.")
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
            } ?: throw PatchException("Could not find the super call in a Lsm;-><init>.")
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
        val shutterInvoke = findInvoke(shutterInstructions, "Lyo1;->c(Lxh1;Z)Lxr9;")
        val shutterStart = shutterInvoke - 2
        if (shutterStart < 0 ||
            shutterInstructions.getOrNull(shutterStart + 3)?.opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected shutter row policy site shape in Lcm2;->a.")
        }
        val shutterImplementation = shutterMethod.implementation!!
        repeat(4) { shutterImplementation.removeInstruction(shutterStart) }
        // The stock block defines v12 = 0 (const/4) and that int flows to a later
        // plain `move v3, v12` in cm2.a, so both replacement branches must also
        // define v12 as int 0; leaving v12 untouched would merge a reference into
        // it and fail verification at that copy.
        shutterMethod.addInstructions(
            shutterStart,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v6
                if-eqz v6, :shutter_stock_box
                sget-object v2, Lb63;->a:Ld63;
                const/4 v12, 0x0
                goto :shutter_policy_ready
                :shutter_stock_box
                sget-object v2, Lnt;->f:Lxh1;
                const/4 v12, 0x0
                invoke-static {v2, v12}, Lyo1;->c(Lxh1;Z)Lxr9;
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
            "Lb63;->a(Llr0;Lvh1;Lyn6;I)Ld63;"
        )
        val footerAlignSget = (maxOf(0, footerPolicyInvoke - 6)..footerPolicyInvoke - 1).firstOrNull { index ->
            (footerInstructions[index] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Lnt;->A0:Lvh1;") == true
        } ?: throw PatchException("Could not find the footer alignment load in Lmk2;->f.")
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
                sget-object v$footerAlignRegister, Lnt;->C0:Lvh1;
                goto :cover_footer_align_ready
                :cover_footer_align_stock
                sget-object v$footerAlignRegister, Lnt;->A0:Lvh1;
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
            "Lund;->a(Lir0;Lwh1;Lyn6;I)Lvnd;"
        )
        if (footerRowInstructions.getOrNull(footerRowInvoke + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected footer row policy site shape in Lmk2;->f.")
        }
        // Argument registers differ per build (2.4.1: scope=v14, align=v15, composer=v12,
        // changed=v11; 2.5.1: scope=v13, align=v14, composer=v12, changed=v15, with v11
        // holding the Modifier.Companion reference). Take them from the stock invoke
        // itself instead of hard-coding, and deliver the result to the same register
        // the stock move-result-object uses in this build.
        val footerRowArgs = footerRowInstructions[footerRowInvoke]
            as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
        val footerScopeRegister = footerRowArgs.registerC
        val footerAlignRowRegister = footerRowArgs.registerD
        val footerComposerRegister = footerRowArgs.registerE
        val footerChangedRegister = footerRowArgs.registerF
        val footerRowResultRegister = (
            footerRowInstructions[footerRowInvoke + 1]
                as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
            ).registerA
        val footerRowImplementation = footerMethod.implementation!!
        footerRowImplementation.removeInstruction(footerRowInvoke + 1)
        footerRowImplementation.removeInstruction(footerRowInvoke)
        footerMethod.addInstructions(
            footerRowInvoke,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v21
                if-eqz v21, :cover_footer_row_stock
                sget-object v$footerScopeRegister, Lhs2;->d:Lgr0;
                sget-object v$footerAlignRowRegister, Lnt;->C0:Lvh1;
                invoke-static {v$footerScopeRegister, v$footerAlignRowRegister, v$footerComposerRegister, v$footerChangedRegister}, Lb63;->a(Llr0;Lvh1;Lyn6;I)Ld63;
                move-result-object v$footerRowResultRegister
                goto :cover_footer_row_ready
                :cover_footer_row_stock
                invoke-static {v$footerScopeRegister, v$footerAlignRowRegister, v$footerComposerRegister, v$footerChangedRegister}, Lund;->a(Lir0;Lwh1;Lyn6;I)Lvnd;
                move-result-object v$footerRowResultRegister
                :cover_footer_row_ready
                nop
            """.trimIndent()
        )

        // Footer top padding: 50dp -> 8dp on cover screens so the
        // vertically stacked rail fits above the bottom dock.
        val footerPadInstructions = footerMethod.instructions.toList()
        val footerPadInvoke = findInvoke(footerPadInstructions, "Lhxg;->K(Lm3a;FFI)Lm3a;")
        val footerPadConstant = (maxOf(0, footerPadInvoke - 32)..footerPadInvoke - 1).singleOrNull { index ->
            val instruction = footerPadInstructions[index]
            instruction.opcode == Opcode.CONST_HIGH16 &&
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0x42480000
        } ?: throw PatchException("Could not find the footer top padding in Lmk2;->f.")
        // The 50dp destination register differs per build (v14 in 2.4.1, v13 in 2.5.1,
        // where v13 previously held the Lm3a from the preceding hke call and v14 holds
        // the changed-int copied to p3 right after). Write the replacement float into
        // the removed const's own destination register, whatever it is in this build.
        val footerPadRegister = (
            footerPadInstructions[footerPadConstant]
                as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
            ).registerA
        footerMethod.implementation!!.removeInstruction(footerPadConstant)
        footerMethod.addInstructions(
            footerPadConstant,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v21
                if-eqz v21, :cover_footer_pad_stock
                const/high16 v$footerPadRegister, 0x41000000
                goto :cover_footer_pad_ready
                :cover_footer_pad_stock
                const/high16 v$footerPadRegister, 0x42480000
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
                        ?.contains("Lhke;->n(Lm3a;FF)Lm3a;") == true &&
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
        val paddingInvoke = findInvoke(layoutInstructions(), "Lhke;->m(Lm3a;F)Lm3a;")
        val paddingResult = layoutInstructions()[paddingInvoke + 1]
        val previewModifierRegister = (paddingResult as BuilderInstruction11x).registerA
        if (previewModifierRegister != 4) {
            throw PatchException("Unexpected preview modifier register v$previewModifierRegister in Lgk2;->a.")
        }
        // The fraction sits in v5, which is dead right after the padding
        // invoke (the next instruction overwrites it), so no parking is
        // needed for the two-register invoke.
        layoutMethod.addInstructions(
            paddingInvoke + 2,
            """
                if-eqz v45, :cover_preview_width_stock
                const v5, 0x3f400000
                invoke-static {v4, v5}, Lhke;->c(Lm3a;F)Lm3a;
                move-result-object v4
                :cover_preview_width_stock
                nop
            """.trimIndent()
        )

        // Preview alignment: centre -> start on cover screens. The
        // CentreHorizontally sget sits right before the single
        // align-element construction in fj2.a.
        val alignSget = layoutInstructions().indices.firstOrNull { index ->
            (layoutInstructions()[index] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Lnt;->B0:Lvh1;") == true
        } ?: throw PatchException("Could not find the preview alignment load in Lgk2;->a.")
        val alignRegister = (
            layoutInstructions()[alignSget] as com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
            ).registerA
        layoutMethod.implementation!!.removeInstruction(alignSget)
        layoutMethod.addInstructions(
            alignSget,
            """
                if-eqz v45, :cover_align_stock
                sget-object v$alignRegister, Lnt;->A0:Lvh1;
                goto :cover_align_ready
                :cover_align_stock
                sget-object v$alignRegister, Lnt;->B0:Lvh1;
                :cover_align_ready
                nop
            """.trimIndent()
        )

        // Layout budget shrink (see KDoc). The budget site divides the
        // remaining height by two in v4:
        //   v32 = maxHeight * 0.12f        (shutter button size)
        //   v4  = maxHeight - topPad - margin - v17 - 28f - 2*controlPad - 40f
        //   v4 /= 2                        (leftover spacing, v17 = preview side)
        val budgetInstructions = layoutInstructions()
        val sites = budgetInstructions.indices.filter { index ->
            val div = budgetInstructions[index] as? BuilderInstruction23x
            if (div?.opcode != Opcode.DIV_FLOAT ||
                div.registerA != 4 || div.registerB != 4 || div.registerC != 19
            ) {
                return@filter false
            }
            val window = (maxOf(0, index - 48)..index)
            val hasShutterFraction = window.any { windowIndex ->
                (budgetInstructions[windowIndex] as? NarrowLiteralInstruction)?.narrowLiteral == 0x3df5c28f
            }
            val hasPreviewSubtraction = window.any { windowIndex ->
                when (val instruction = budgetInstructions[windowIndex]) {
                    is BuilderInstruction12x ->
                        instruction.opcode == Opcode.SUB_FLOAT_2ADDR &&
                            instruction.registerA == 4 && instruction.registerB == 17
                    is BuilderInstruction23x ->
                        instruction.opcode == Opcode.SUB_FLOAT &&
                            instruction.registerA == 4 && instruction.registerC == 17
                    else -> false
                }
            }
            val hasShutterMultiplication = window.any { windowIndex ->
                val mul = budgetInstructions[windowIndex] as? BuilderInstruction23x
                mul?.opcode == Opcode.MUL_FLOAT &&
                    mul.registerA == 19 && mul.registerC == 4
            }
            val hasScreenFlagCopy = (maxOf(0, index - 60)..index).any { windowIndex ->
                budgetInstructions[windowIndex].opcode == Opcode.MOVE_FROM16
            }
            hasShutterFraction && hasPreviewSubtraction && hasShutterMultiplication && hasScreenFlagCopy
        }
        if (sites.size != 1) {
            throw PatchException(
                "Expected one camera layout budget site in Lgk2;->a, found ${sites.size}."
            )
        }

        layoutMethod.addInstructions(
            sites.single() + 1,
            """
                const/high16 v19, 0x0
                cmpg-float v19, v4, v19
                if-gez v19, :cover_budget_done
                add-float v17, v17, v4
                const/high16 v19, 0x42400000
                sub-float v17, v17, v19
                const/high16 v19, 0x42400000
                cmpg-float v4, v17, v19
                if-gez v4, :cover_preview_ready
                move/from16 v17, v19
                :cover_preview_ready
                const/high16 v19, 0x42700000
                cmpg-float v4, v32, v19
                if-gez v4, :cover_shutter_ready
                move/from16 v32, v19
                :cover_shutter_ready
                const/high16 v20, 0x0
                const/high16 v19, 0x41800000
                sub-float v17, v17, v19
                const/high16 v4, 0x41800000
                :cover_budget_done
            """.trimIndent()
        )

        // Stock right-controls content (`qk2.a`): the end-aligned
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
        } ?: throw PatchException("Could not find the preview corner percentage in Lxg7;->a.")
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
        } ?: throw PatchException("Could not find the 102dp reply bar offset in Lsn7;->a.")
        val replyOffsetReg = historyViewerInstructions[replyOffsetIndex].javaClass
            .getMethod("getRegisterA").invoke(historyViewerInstructions[replyOffsetIndex]) as Int
        val nl7InitIndex = historyViewerInstructions.indices.singleOrNull { index ->
            val instruction = historyViewerInstructions[index]
            instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Lwn7;-><init>(") == true
        } ?: throw PatchException("Could not find the Lwn7;-><init> call in Lsn7;->a.")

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
                invoke-virtual {v6}, Lmp1;->c()F
                move-result v5
                invoke-static {v5}, $COMPACT_SCALE->setHistoryViewportHeight(F)V
                invoke-static/range {v26 .. v29}, $COMPACT_SCALE->clampHistoryCardSize(FFFF)F
                move-result v26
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
        } ?: throw PatchException("Could not find the 158dp card bottom reserve in Lok7;->c.")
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
                    ?.contains("Ls94;->o(") == true
        }
        if (lg2KCalls.size != 2) {
            throw PatchException("Expected two Ls94;->o calls in Lrs7;->a, found ${lg2KCalls.size}.")
        }
        val galleryCallIndex = lg2KCalls[0]
        val shareAlignIndex = (galleryCallIndex + 1 until lg2KCalls[1]).singleOrNull { index ->
            val instruction = accessoriesInstructions[index]
            instruction.opcode == Opcode.SGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Lnt;->i:Lxh1;") == true
        } ?: throw PatchException("Could not find the Share button CenterEnd alignment in Lrs7;->a.")
        if (accessoriesInstructions.getOrNull(shareAlignIndex + 8)?.opcode != Opcode.INVOKE_STATIC_RANGE ||
            (accessoriesInstructions[shareAlignIndex + 8] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Lhxg;->M(Lm3a;FFFFI)Lm3a;") != true ||
            accessoriesInstructions.getOrNull(shareAlignIndex + 9)?.opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected Share button padding sequence in Lrs7;->a.")
        }
        val accessoriesImpl = historyAccessoriesMethod.implementation!!
        // Patch the higher-index Share placement site first so galleryCallIndex stays valid.
        // Register note (2.5.1): the stock alignment register is v2 here (it was v3 in
        // 2.4.1), and v3 holds a live int (copied from v29 before Gallery, compared at
        // `if-ne v3, v11` after Share) across this whole sequence. Writing the alignment
        // reference or the isCoverLayout() result into v3 therefore fails verification
        // (xh1 reference vs int at that if-ne). Use v2 for alignment and v18 (dead on
        // entry: stock overwrites it with the lp1.a result) for the boolean scratch.
        repeat(10) { accessoriesImpl.removeInstruction(shareAlignIndex) }
        historyAccessoriesMethod.addInstructions(
            shareAlignIndex,
            """
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v18
                if-eqz v18, :cover_share_stock
                sget-object v2, Lnt;->e:Lxh1;
                invoke-virtual {v1, v10, v2}, Llp1;->a(Lm3a;Lot;)Lm3a;
                move-result-object v18
                const/high16 v19, 0x42ac0000
                const/16 v20, 0x0
                const/16 v21, 0x0
                const/16 v22, 0x0
                const/16 v23, 0xe
                invoke-static/range {v18 .. v23}, Lhxg;->M(Lm3a;FFFFI)Lm3a;
                move-result-object v1
                goto :cover_share_ready
                :cover_share_stock
                sget-object v2, Lnt;->i:Lxh1;
                invoke-virtual {v1, v10, v2}, Llp1;->a(Lm3a;Lot;)Lm3a;
                move-result-object v18
                const/16 v19, 0x0
                const/16 v20, 0x0
                move/from16 v21, v4
                const/16 v22, 0x0
                const/16 v23, 0xb
                invoke-static/range {v18 .. v23}, Lhxg;->M(Lm3a;FFFFI)Lm3a;
                move-result-object v1
                :cover_share_ready
                nop
            """.trimIndent()
        )
        // Insert the Z Flip cover Move-to-top button right after Gallery (`galleryCallIndex + 2`,
        // right after `move-object/from16 v9, v21`). In 2.5.1 v3 is LIVE here (the changed-int
        // copied from v29 before Gallery, compared after Share), so this block must not write
        // v3: use v14 for the restart-group id / 4-bit invoke/const scratch, v18 for 8-bit
        // boolean/modifier scratch, and v2 for alignment (all dead at this point; v14..v23 were
        // just consumed by the Gallery call except v17, which stays live for Share's Ls94;->o
        // call and is preserved across this block in dead register v13).
        // v0/v1/v4/v5/v9/v10/v17 stay live for the stock Share sequence that follows.
        // The 2.5.1 build has no graphicsLayer helper left to rotate the icon
        // 180 degrees, so the chevron is drawn unrotated.
        historyAccessoriesMethod.addInstructions(
            galleryCallIndex + 2,
            """
                const v14, 0x5f3759df
                invoke-virtual {v9, v14}, Lyn6;->h0(I)V
                invoke-static {}, $COMPACT_SCALE->isCoverLayout()Z
                move-result v18
                if-eqz v18, :cover_top_btn_done
                sget-object v2, Lnt;->e:Lxh1;
                invoke-virtual {v1, v10, v2}, Llp1;->a(Lm3a;Lot;)Lm3a;
                move-result-object v18
                const/high16 v19, 0x43180000
                const/16 v20, 0x0
                const/16 v21, 0x0
                const/16 v22, 0x0
                const/16 v23, 0xe
                invoke-static/range {v18 .. v23}, Lhxg;->M(Lm3a;FFFFI)Lm3a;
                move-result-object v14
                invoke-interface {v14, v0}, Lm3a;->I(Lm3a;)Lm3a;
                move-result-object v16
                const v14, 0x7f070172
                const-string v15, "Move to top"
                move/from16 v13, v17
                const/16 v17, 0x0
                const/16 v18, 0x0
                const/16 v19, 0x0
                invoke-static {}, $COMPACT_SCALE->getReturnToCameraAction()Lkotlin/jvm/functions/Function0;
                move-result-object v20
                move-object/from16 v21, v9
                const/16 v22, 0x0
                const/16 v23, 0x30
                invoke-static/range {v14 .. v23}, Ls94;->o(ILjava/lang/String;Lm3a;ZZLuo7;Lkotlin/jvm/functions/Function0;Lyn6;II)V
                move/from16 v17, v13
                :cover_top_btn_done
                const/4 v14, 0x0
                invoke-virtual {v9, v14}, Lyn6;->r(Z)V
            """.trimIndent()
        )
    }
}
