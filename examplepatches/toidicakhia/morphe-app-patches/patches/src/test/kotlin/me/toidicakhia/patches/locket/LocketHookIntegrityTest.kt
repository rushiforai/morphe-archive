package me.toidicakhia.patches.locket

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocketHookIntegrityTest {
    private val patchesRoot = File("src/main/kotlin/me/toidicakhia/patches")

    @Test
    fun `no patch passes multi-line smali to singular addInstruction`() {
        val multiLineSingleAdd = Regex("""\baddInstruction\(\s*[^)]*(\"\"\"|\\n)""", RegexOption.DOT_MATCHES_ALL)
        val offenders = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { multiLineSingleAdd.containsMatchIn(it.readText()) }
            .map { it.relativeTo(patchesRoot).path }
            .toList()
        assertTrue(offenders.isEmpty(), "Multi-line smali passed to singular addInstruction in: $offenders")
    }

    @Test
    fun `spoof time leaves the upload engine clock real`() {
        val timeSpoof = File(patchesRoot, "locket/privacy/LocketTimeSpoofPatch.kt").readText()
        assertTrue(
            timeSpoof.contains("UNSPOOFED_CLOCK_CLASSES = setOf(\"Lwxa;\")"),
            "Expected Spoof time to keep the upload engine clock (Lwxa;) on real time",
        )
    }

    @Test
    fun `upload stage recovery hook keeps range invokes`() {
        val uploadStage = File(patchesRoot, "locket/camera/LocketUploadStagePatch.kt").readText()
        assertTrue(
            uploadStage.contains("invoke-static/range {v\$register .. v\$register}, ") &&
                uploadStage.contains("invoke-static/range {v\$resultRegister .. v\$resultRegister}, "),
            "Expected upload recovery hooks to use range invokes",
        )
    }

    @Test
    fun `concrete object returns in Locket camera patches emit check-cast`() {
        val camSettings = File(patchesRoot, "locket/camera/LocketCameraSettingsPatch.kt").readText()
        val recordVideo = File(patchesRoot, "locket/camera/LocketRecordVideoPatch.kt").readText()
        val filmStyle = File(patchesRoot, "locket/camera/LocketCameraFilmStylePatch.kt").readText()
        assertTrue(camSettings.contains("check-cast v\$register, Ldc4;"))
        assertTrue(recordVideo.contains("check-cast v\$register, Ljava/util/LinkedHashMap;"))
        assertTrue(recordVideo.contains("check-cast v\$register, Lds6;"))
        assertTrue(filmStyle.contains("check-cast v\$providerRegister, \$providerType"))
    }

    @Test
    fun `microphone toggle restores reused pending-recording register`() {
        // Issue #125: the audio flag register is reused as the byte
        // selector for the pending-recording runnable, so the patch must
        // restore its false constant right after the flag write.
        val microphoneToggle = File(patchesRoot,
            "locket/camera/LocketMicrophoneTogglePatch.kt").readText().replace("\r\n", "\n")
        assertTrue(microphoneToggle.contains("addInstruction(setIndex + 1, \"const/4 v\$audioRegister, 0x0\")"),
            "Expected microphone toggle to restore the audio flag register after the write")
        assertTrue(microphoneToggle.contains("Opcode.CONST_4"),
            "Expected microphone toggle to verify the audio flag register constant")
        val restoreIndex = microphoneToggle.indexOf("addInstruction(setIndex + 1")
        val invokeIndex = microphoneToggle.indexOf("addInstructions(\n            setIndex,")
        assertTrue(
            restoreIndex >= 0 && invokeIndex > restoreIndex,
            "Expected the restore insertion to be emitted before the invoke insertion",
        )
    }

    @Test
    fun `microphone toggle hooks audio capture around recording lifecycle`() {
        val microphoneToggle = File(patchesRoot,
            "locket/camera/LocketMicrophoneTogglePatch.kt").readText().replace("\r\n", "\n")
        assertTrue(
            microphoneToggle.contains("\"Lflc;->s:Ll61;\"") &&
                microphoneToggle.contains("invoke-static {}, \$AUDIO_RECORDER->onRecordingStart()V"),
            "Expected microphone toggle to start audio capture after the active recording assignment",
        )
        assertTrue(
            microphoneToggle.contains("\"Ll61;->l(Lej3;Landroid/net/Uri;)V\"") &&
                microphoneToggle.contains("invoke-static {p1}, \$AUDIO_RECORDER->onRecordingFinalized(Landroid/net/Uri;)V"),
            "Expected microphone toggle to finalize audio before the recording URI is dispatched",
        )
        val fps = File(patchesRoot, "locket/LocketFingerprints.kt").readText().replace("\r\n", "\n")
        assertTrue(fps.contains("definingClass = \"Lflc;\",\n    name = \"L\",") &&
            fps.contains("parameters = listOf(\"Ll61;\", \"Z\")"),
            "Expected recorder start fingerprint to target Lflc;.L(Ll61;Z)V")
        assertTrue(fps.contains("definingClass = \"Ll61;\",\n    name = \"f\",") &&
            fps.contains("parameters = listOf(\"Landroid/net/Uri;\")"),
            "Expected recording finalize fingerprint to target Ll61;.f(Landroid/net/Uri;)V")
    }

    @Test
    fun `MainActivity onCreate hooks use range invokes for p0`() {
        // MainActivity.onCreate has .locals 16 in Locket 2.5.2, so p0 is v16 and
        // cannot be encoded in the 4-bit invoke-static {p0} form. Strict smali
        // (patcher >= 2.9, e.g. Morphe Manager) rejects that form outright
        // ("Invalid register: v16" / "Collection is empty" in InlineSmaliCompiler),
        // so every onCreate helper hook must use invoke-static/range {p0 .. p0}.
        val onCreateHooks = listOf(
            "locket/LocketPatchFactories.kt" to "invoke-static/range {p0 .. p0}, \$helperClass->apply(Landroid/app/Activity;)V",
            "locket/camera/LocketCameraTimerPatch.kt" to "invoke-static/range {p0 .. p0}, \$TIMER->apply(Landroid/app/Activity;)V",
            "locket/camera/LocketAlwaysOnFlashPatch.kt" to "invoke-static/range {p0 .. p0}, \$ALWAYS_ON_FLASH->install(Landroid/app/Activity;)V",
            "locket/camera/LocketViewfinderDrawerPatch.kt" to "invoke-static/range {p0 .. p0}, \$VIEWFINDER_DRAWER->install(Landroid/app/Activity;)V",
            "locket/camera/LocketCompactCameraPreviewPatch.kt" to "invoke-static/range {p0 .. p0}, \$COMPACT_SCALE->apply(Landroid/app/Activity;)V",
            "locket/camera/LocketCompactCameraPreviewPatch.kt" to "invoke-static/range {p0 .. p0}, \$COVER_RAIL->install(Landroid/app/Activity;)V",
            "locket/camera/LocketCameraFilmStylePatch.kt" to "invoke-static/range {p0 .. p0}, \$FILM_STYLE->applyPreviewTint(Landroid/app/Activity;)V",
            "locket/camera/LocketRecordVideoPatch.kt" to "invoke-static/range {p0 .. p0}, \$MICROPHONE->requestIfNeeded(Landroid/app/Activity;)V",
            "locket/camera/LocketQuickSnapPatch.kt" to "invoke-static/range {p0 .. p0}, \$QUICK_SNAP->setHostActivity(Landroid/app/Activity;)V",
            "locket/history/LocketHistoryBridgePatch.kt" to "invoke-static/range {p0 .. p0}, \$QUICK_ACTION_PILL->install(Landroid/app/Activity;)V",
            "locket/extra/LocketExtraMenuPatch.kt" to "invoke-static/range {p0 .. p0}, \$LOCKET_LOCALE->applyToActivity(Landroid/app/Activity;)V",
            "locket/privacy/LocketPrivacyGhostChatPatch.kt" to "invoke-static/range {p0 .. p0}, \$GHOST_MODE->install(Landroid/app/Activity;)V",
            "locket/ui/LocketOledBlackPatch.kt" to
                "invoke-static/range {p0 .. p0}, \$OLED_THEME->apply(Landroid/app/Activity;)V",
        )
        for ((path, expected) in onCreateHooks) {
            val text = File(patchesRoot, path).readText()
            assertTrue(text.contains(expected), "Expected range-form onCreate hook in $path: $expected")
            val fourBit = expected.replace("invoke-static/range {p0 .. p0}", "invoke-static {p0}")
            assertTrue(!text.contains(fourBit), "4-bit {p0} onCreate hook must not remain in $path: $fourBit")
        }
    }

    @Test
    fun `compact history accessories blocks do not clobber live v3`() {
        // In Locket 2.5.2 at7.a, the Share alignment register is v2 (v3 in 2.4.1) and
        // v3 holds a live int (copied from v29 before Gallery, compared at
        // `if-ne v3, v11` after Share). Writing a yh1 reference into v3 in the
        // inserted Move-to-top/Share blocks fails ART verification of at7.a.
        val compact = File(patchesRoot,
            "locket/camera/LocketCompactCameraPreviewPatch.kt").readText().replace("\r\n", "\n")
        assertTrue(compact.contains("sget-object v2, Ldu;->e:Lpi1;"))
        assertTrue(compact.contains("sget-object v2, Ldu;->i:Lpi1;"))
        assertTrue(!compact.contains("sget-object v3, Ldu;->"))
        assertTrue(!compact.contains("move-result v3\n                if-eqz v3, :cover"))
        // Move-to-top preserves live v17 (consumed by Share's Lla4;->i) across its
        // own Lla4;->i call using dead register v13, and restores it before :cover_top_btn_done.
        val saveV17 = compact.indexOf("move/from16 v13, v17")
        val clobberV17 = if (saveV17 >= 0) compact.indexOf("const/16 v17, 0x0", saveV17) else -1
        val restoreV17 = if (clobberV17 >= 0) compact.indexOf("move/from16 v17, v13", clobberV17) else -1
        val doneLabel = if (restoreV17 >= 0) compact.indexOf(":cover_top_btn_done", restoreV17) else -1
        assertTrue(
            saveV17 >= 0 && clobberV17 > saveV17 && restoreV17 > clobberV17 && doneLabel > restoreV17,
            "Expected Move-to-top block to save/restore live v17 in v13 before :cover_top_btn_done",
        )
        // Shutter row returns early on cover layouts (dead policy-swap block removed).
        assertTrue(compact.contains(":cover_native_shutter_stock"))
        assertTrue(!compact.contains("const/4 v12, 0x0"))
        // Right-controls skip in rk2.a must guard on merged-lambda case a == 0.
        assertTrue(compact.contains("iget-byte v0, v0, Lhl2;->a:B"))
        assertTrue(compact.contains("Lxpd;->a(Lcs0;Loi1;Lso6;I)Lzpd;"))
        // Footer row/padding argument registers moved in 2.5.1+ (row changed-int is
        // v15 not v11; padding float destination is v13 not v14), so both blocks must
        // take their registers from the stock instructions they replace.
        assertTrue(compact.contains("v\$footerScopeRegister"))
        assertTrue(compact.contains("const/high16 v\$footerPadRegister"))
        // Preview corner radius register moved from v3 (2.5.1) to v12 (2.5.2), where
        // v3 holds a live Function2 and v12 holds a prior Boolean. Take the destination
        // register from the replaced stock `const/high16 ..., 0x42700000` instruction.
        assertTrue(compact.contains("const/high16 v\$previewShapeReg, 0x41700000"))
        assertTrue(compact.contains("const/high16 v\$previewShapeReg, 0x42700000"))
        assertTrue(!compact.contains("move-result v22"))
        // In Locket 2.5.2, Lzs2;->d is Lbs0; (horizontal) and Lzs2;->e is Las0; (Arrangement.Top).
        // Referencing Lzs2;->d:Las0; in Ldl2;->f throws NoSuchFieldError on cover layouts.
        assertTrue(compact.contains("sget-object v\$footerScopeRegister, Lzs2;->e:Las0;"),
            "Expected cover footer Column policy in Ldl2;->f to load 2.5.2 Arrangement.Top (Lzs2;->e:Las0;)")
        assertTrue(!compact.contains("Lzs2;->d:Las0;"),
            "Stale 2.5.1 field Lzs2;->d:Las0; must not remain (Lzs2;->d is Lbs0; in 2.5.2)")
    }

    @Test
    fun `cache cleaner row is gated on its patch being applied`() {
        val dialog = File("../extensions/extension/src/main/java/me/toidicakhia/extension/locket/extra")
            .listFiles { f -> f.name.startsWith("LocketExtra") && f.name.endsWith(".java") }!!
            .sortedBy { it.name }
            .joinToString("\n") { it.readText() }
        assertTrue(dialog.contains("LocketSettings.isCacheCleanerPatchApplied()"),
            "Expected the cache cleaner row to be gated on isCacheCleanerPatchApplied()")
    }

    @Test
    fun `locket smali 4-bit opcodes never reference v16 or higher`() {
        val locketRoot = File(patchesRoot, "locket")
        val fourBitOpcodeWithHighReg = Regex(
            """(?<![/\w-])(?:const/4|move(?:-object|-wide)?|invoke-(?:virtual|super|direct|static|interface)|i(?:get|put)(?:-[a-z]+)?|if-(?:eq|ne|lt|ge|gt|le)|instance-of|array-length|a(?:get|put)(?:-[a-z]+)?|(?:neg|not)-(?:int|long|float|double)|(?:int|long|float|double)-to-(?:int|long|float|double|byte|char|short)|[a-z]+-(?:int|long|float|double)/2addr)\s+.*?\bv(?:1[6-9]|[2-9]\d|[1-9]\d{2,})\b""",
        )
        // Verify guard catches single-line Kotlin string calls, 3-digit v100..v199 registers, and newly added opcodes.
        assertTrue(
            fourBitOpcodeWithHighReg.containsMatchIn("""addInstruction(0, "invoke-static {v16}, Lfoo;->bar()V")"""),
        )
        assertTrue(fourBitOpcodeWithHighReg.containsMatchIn("""addInstruction(0, "move-object v100, v1")"""))
        assertTrue(fourBitOpcodeWithHighReg.containsMatchIn("""addInstruction(0, "add-int/2addr v16, v0")"""))
        assertTrue(fourBitOpcodeWithHighReg.containsMatchIn("""addInstruction(0, "instance-of v16, v0, Lfoo;")"""))
        assertTrue(fourBitOpcodeWithHighReg.containsMatchIn("""addInstruction(0, "aget-object v0, v16, v1")"""))
        assertTrue(fourBitOpcodeWithHighReg.containsMatchIn("""addInstruction(0, "aput-byte v16, v0, v1")"""))
        assertTrue(fourBitOpcodeWithHighReg.containsMatchIn("""addInstruction(0, "int-to-long v16, v0")"""))
        assertTrue(!fourBitOpcodeWithHighReg.containsMatchIn("""addInstruction(0, "move-object/from16 v0, v16")"""))
        assertTrue(
            !fourBitOpcodeWithHighReg.containsMatchIn(
                """addInstruction(0, "invoke-static/range {v16 .. v16}, Lfoo;->bar()V")""",
            ),
        )
        val offenders = mutableListOf<String>()
        locketRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                file.readText().replace("\r\n", "\n").lineSequence().forEachIndexed { idx, rawLine ->
                    val trimmed = rawLine.trim()
                    if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                        return@forEachIndexed
                    }
                    if (fourBitOpcodeWithHighReg.containsMatchIn(trimmed)) {
                        offenders.add("${file.relativeTo(patchesRoot).path}:${idx + 1}: $trimmed")
                    }
                }
            }
        assertTrue(offenders.isEmpty(),
            "Found 4-bit Smali opcode(s) referencing v16+:\n${offenders.joinToString("\n")}")
    }

    @Test
    fun `locket smali 4-bit opcodes never reference high params or single interpolated registers`() {
        val locketRoot = File(patchesRoot, "locket")
        val fourBitInvokeHighParamOrSingleDynamic = Regex(
            """(?<![/\w-])invoke-(?:virtual|super|direct|static|interface)\s+\{(?:[^}]*\bp(?:[4-9]|[1-9]\d+)\b|\s*v\$\{?\w+\}?\s*)\}""",
        )
        val fourBitMoveHighParam = Regex(
            """(?<![/\w-])move(?:-object|-wide)?\s+[^/\r\n]*\bp(?:[4-9]|[1-9]\d+)\b""",
        )
        // Verify guards catch single-line Kotlin string calls and braced Kotlin templates.
        assertTrue(fourBitMoveHighParam.containsMatchIn("""addInstruction(0, "move-object p5, v1")"""))
        assertTrue(!fourBitMoveHighParam.containsMatchIn("""addInstruction(0, "move-object/from16 v0, p5")"""))
        assertTrue(
            fourBitInvokeHighParamOrSingleDynamic.containsMatchIn(
                """addInstruction(0, "invoke-static {v${'$'}{reg}}, Lfoo;->bar()V")""",
            ),
        )
        assertTrue(
            fourBitInvokeHighParamOrSingleDynamic.containsMatchIn(
                """addInstruction(0, "invoke-static {v${'$'}reg}, Lfoo;->bar()V")""",
            ),
        )
        val offenders = mutableListOf<String>()
        locketRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                file.readText().replace("\r\n", "\n").lineSequence().forEachIndexed { idx, rawLine ->
                    val trimmed = rawLine.trim()
                    if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                        return@forEachIndexed
                    }
                    if (fourBitInvokeHighParamOrSingleDynamic.containsMatchIn(trimmed) ||
                        fourBitMoveHighParam.containsMatchIn(trimmed)
                    ) {
                        offenders.add("${file.relativeTo(patchesRoot).path}:${idx + 1}: $trimmed")
                    }
                }
            }
        assertTrue(offenders.isEmpty(),
            "Found 4-bit Smali opcode(s) referencing p4+ or single dynamic register:\n${offenders.joinToString("\n")}")
    }

    @Test
    fun `mirror front patch scopes preview and image capture configs without EXIF edits`() {
        val mirror = File(patchesRoot, "locket/camera/LocketMirrorFrontPatch.kt").readText()
        assertTrue(mirror.contains("listOf(\"Lbvb;\", \"Lj18;\")"),
            "Expected mirror front patch to target Preview (Lbvb;) and ImageCapture (Lj18;) configs")
        assertTrue(mirror.contains("->applyToConfig(Ljava/lang/Object;)V"),
            "Expected mirror front patch to apply the mirror option through applyToConfig")
        assertFalse(mirror.contains("LocketCaptureFinalizeFingerprint"),
            "Expected mirror front patch not to hook captured JPEG finalization")
        assertFalse(mirror.contains("CapturedImage("),
            "Expected mirror front patch not to edit captured JPEG EXIF orientation")
        assertFalse(mirror.contains("LocketCameraJpegQualityFingerprint"),
            "Expected mirror front patch not to inject the mirror option into capture configs")
        assertFalse(mirror.contains("Lcea;->x(Ls41"),
            "Expected mirror front patch not to rewrite capture-config mirrorMode options")
    }

    @Test
    fun `Locket 2_6_2 shifted fingerprints pin renamed methods and non-colliding Lhzg`() {
        val fps = File(patchesRoot, "locket/LocketFingerprints.kt").readText().replace("\r\n", "\n")
        assertTrue(fps.contains("definingClass = \"Ldq0;\", name = \"z0\","),
            "Expected LocketConfigSnapshotFingerprint to target Ldq0;.z0 in 2.6.2")
        assertTrue(fps.contains("definingClass = \"Lds;\",\n    name = \"G\","),
            "Expected LocketPendingRecordingStartFingerprint to target Lds;.G in 2.6.2")
        assertTrue(fps.contains("definingClass = \"Lkgc;\"") && fps.contains("\"Lhzg;\""),
            "Expected LocketReactToMomentRequestFingerprint to target Lkgc; with Lhzg; in 2.6.2")
    }

    @Test
    fun `restored 2_5_2 feature patches preserve register safety and feature gates`() {
        val captionShortcuts = File(patchesRoot, "locket/captions/LocketCaptionSheetShortcutsPatch.kt").readText()
        assertTrue(captionShortcuts.contains("move-object/from16 v0, p1"))
        assertTrue(captionShortcuts.contains("invoke-static {v0}, \$BRIDGE->prependShortcutsSection(Ljava/util/List;)Ljava/util/List;"))
        assertTrue(captionShortcuts.contains("move-object/16 p1, v0"))
        assertTrue(captionShortcuts.contains("move-object/from16 v0, p3"))
        assertTrue(captionShortcuts.contains("move-object/from16 v1, p4"))
        assertTrue(captionShortcuts.contains("check-cast v0, Lkotlin/jvm/functions/Function1;"))
        assertTrue(captionShortcuts.contains("move-object/16 p3, v0"))
        for (depPath in listOf("locket/captions/LocketCustomCaptionsPatch.kt",
            "locket/privacy/LocketLocationSpoofPatch.kt",
            "locket/privacy/LocketStreakSpoofPatch.kt", "locket/privacy/LocketTimeSpoofPatch.kt")) {
            assertTrue(File(patchesRoot, depPath).readText().contains("dependsOn(locketCaptionSheetShortcutsPatch)"),
                "Expected $depPath to depend on locketCaptionSheetShortcutsPatch")
        }

        val historyBridge = File(patchesRoot, "locket/history/LocketHistoryBridgePatch.kt").readText()
        assertTrue(historyBridge.contains("markHistoryBridgePatchApplied()V"))
        assertTrue(historyBridge.contains("invoke-static/range {p1 .. p1}, \$HISTORY_BRIDGE->interceptFeedItems(Ljava/util/List;)Ljava/util/List;"))
        assertTrue(historyBridge.contains("invoke-static/range {v\$gridListReg .. v\$gridListReg}, \$HISTORY_BRIDGE->interceptGridPhotos(Ljava/util/List;)Ljava/util/List;"))
        assertTrue(historyBridge.contains("invoke-static/range {v\$momentReg .. v\$momentReg}, \$HISTORY_BRIDGE->onActiveMomentComposed(Ljava/lang/Object;)V"))

        val vipPatch = File(patchesRoot, "locket/history/LocketVipAutoSavePatch.kt").readText()
        assertTrue(vipPatch.contains("locketHistoryBridgePatch"))
        assertTrue(vipPatch.contains("markVipAutoSavePatchApplied"))

        val searchPatch = File(patchesRoot, "locket/history/LocketHistorySearchBookmarksPatch.kt").readText()
        assertTrue(searchPatch.contains("locketHistoryBridgePatch"))
        assertTrue(searchPatch.contains("markHistorySearchBookmarksPatchApplied"))

        val zoomPicker = File(patchesRoot, "locket/camera/LocketZoomPickerPatch.kt").readText()
        assertTrue(zoomPicker.contains("invoke-static {v1}, \$CAMERA_CONTROLS->captureZoomToggleCallback(Ljava/lang/Object;)V"))
        assertTrue(zoomPicker.contains("invoke-static {v0}, \$CAMERA_CONTROLS->captureZoomFallback(Ljava/lang/Object;)V"))
        assertTrue(zoomPicker.contains("invoke-static/range {p10 .. p11}, \$CAMERA_CONTROLS->captureUltrawideState(Ljava/lang/Boolean;Z)V"))
        assertTrue(zoomPicker.contains("invoke-static/range {p9 .. p9}, \$CAMERA_CONTROLS->captureZoomFallback(Ljava/lang/Object;)V"))

        val customFont = File(patchesRoot, "locket/ui/LocketCustomFontPatch.kt").readText()
        assertTrue(customFont.contains("default = false"))
        assertTrue(customFont.contains("LocketActivityResultFingerprint"))
        assertTrue(customFont.contains("const v0, 0x4c46"))
        assertTrue(customFont.contains(":custom_font_picker_stock"))

        val extRoot = File("../extensions/extension/src/main/java/me/toidicakhia/extension/locket")
        for (rel in listOf("history/LocketBookmarksDialog.java", "history/LocketVipDialog.java",
            "history/LocketQuickActionPill.java",
            "history/LocketHistoryEmptyState.java", "extra/LocketExtraDialog.java",
            "extra/LocketExtraToolsSections.java", "extra/LocketExtraMediaSections.java",
            "extra/LocketExtraSystemSections.java", "extra/LocketExtraPickers.java",
            "extra/LocketExtraSearch.java", "extra/LocketExtraSubtitles.java",
            "extra/LocketExtraFormat.java")) {
            val text = File(extRoot, rel).readText()
            assertTrue(!text.contains("\"com.locket.Locket\""),
                "Hardcoded com.locket.Locket package literal found in $rel")
        }
        for (rel in listOf("LocketFonts.java", "ui/LocketTheme.java", "camera/LocketAlwaysOnFlash.java")) {
            val text = File(extRoot, rel).readText()
            assertTrue(text.contains("context.getPackageName()") && text.contains("\"com.locket.Locket\""),
                "$rel should resolve via context.getPackageName() first and fall back to com.locket.Locket")
        }
    }

    @Test
    fun `wave 1 to 3 parity hooks and patch invariants are pinned`() {
        val fps = File(patchesRoot, "locket/LocketFingerprints.kt").readText().replace("\r\n", "\n")
        assertTrue(
            fps.contains("object LocketCaptionPickerSheetFingerprint") && fps.contains("string(\"caption-picker\")"),
            "Expected LocketCaptionPickerSheetFingerprint to anchor on string(\"caption-picker\")",
        )
        assertTrue(
            fps.contains("object LocketSendViewModelInitFingerprint") &&
                fps.contains("definingClass = \"Lr2e;\",\n    name = \"<init>\","),
            "Expected LocketSendViewModelInitFingerprint to target Lr2e;.<init>",
        )

        val captionShortcuts = File(patchesRoot, "locket/captions/LocketCaptionSheetShortcutsPatch.kt").readText()
        assertTrue(
            captionShortcuts.contains("LocketCaptionPickerSheetFingerprint") &&
                captionShortcuts.contains("move-object/from16 v0, p1") &&
                captionShortcuts.contains("invoke-static {v0}, \$BRIDGE->prependShortcutsSection(Ljava/util/List;)Ljava/util/List;") &&
                captionShortcuts.contains("move-object/16 p1, v0"),
            "Expected LocketCaptionSheetShortcutsPatch to prepend shortcuts onto Lst2.h p1",
        )

        val customCaptions = File(patchesRoot, "locket/captions/LocketCustomCaptionsPatch.kt").readText()
        assertTrue(
            customCaptions.contains("LocketSendViewModelInitFingerprint") &&
                customCaptions.contains("invoke-static/range {p0 .. p0}, \$CAPTION_PRESETS->captureSendViewModel(Ljava/lang/Object;)V"),
            "Expected LocketCustomCaptionsPatch to capture SendViewModel from Ld1e.<init>",
        )
        assertTrue(
            customCaptions.contains("LocketSendCaptionSectionsCollectorFingerprint") &&
                customCaptions.contains("\$CAPTION_PRESETS->mergeCustomSection(Ljava/util/List;)Ljava/util/List;"),
            "Expected LocketCustomCaptionsPatch to merge saved cards into every emitted section list",
        )

        val alwaysOnFlash = File(patchesRoot, "locket/camera/LocketAlwaysOnFlashPatch.kt").readText().replace("\r\n", "\n")
        assertTrue(alwaysOnFlash.contains("definingClass = \"Lza2;\", name = \"h1\","),
            "Expected LocketAlwaysOnFlashPatch to target Lza2;.h1")
        assertTrue(alwaysOnFlash.contains("invoke-static {}, \$ALWAYS_ON_FLASH->shouldKeepTorchOnRebind()Z"),
            "Expected LocketAlwaysOnFlashPatch to guard Lja2.h1 with shouldKeepTorchOnRebind()")
        assertTrue(
            alwaysOnFlash.contains("invoke-static/range {p0 .. p0}, \$ALWAYS_ON_FLASH->install(Landroid/app/Activity;)V"),
            "Expected LocketAlwaysOnFlashPatch to install LocketAlwaysOnFlash on MainActivity.onCreate",
        )

        val viewfinderDrawer = File(patchesRoot, "locket/camera/LocketViewfinderDrawerPatch.kt").readText()
        assertTrue(
            viewfinderDrawer.contains("markViewfinderDrawerPatchApplied()V") &&
                viewfinderDrawer.contains("invoke-static/range {p0 .. p0}, \$VIEWFINDER_DRAWER->install(Landroid/app/Activity;)V"),
            "Expected LocketViewfinderDrawerPatch to mark applied and install LocketViewfinderDrawer on MainActivity.onCreate",
        )

        val ghostLockets = File(patchesRoot, "locket/privacy/LocketPrivacyGhostLocketsPatch.kt").readText()
        assertTrue(
            ghostLockets.contains("invoke-static/range {p0 .. p0}, \$GHOST_MODE->captureHistoryViewModel(Ljava/lang/Object;)V"),
            "Expected LocketPrivacyGhostLocketsPatch to capture HistoryViewModel",
        )
        assertTrue(
            ghostLockets.contains("invoke-static/range {p1 .. p1}, \$GHOST_MODE->shouldSkipAutoMarkMomentViewed(Ljava/lang/String;)Z"),
            "Expected LocketPrivacyGhostLocketsPatch to guard auto-view entry with shouldSkipAutoMarkMomentViewed",
        )
        assertTrue(
            ghostLockets.contains("invoke-static/range {v\$scratch .. v\$scratch}, \$GHOST_MODE->shouldBlockMarkMomentViewed(Ljava/lang/String;)Z"),
            "Expected LocketPrivacyGhostLocketsPatch to guard markMomentAsViewed with shouldBlockMarkMomentViewed",
        )

        val ghostChat = File(patchesRoot, "locket/privacy/LocketPrivacyGhostChatPatch.kt").readText()
        assertTrue(ghostChat.contains("invoke-static/range {p0 .. p0}, \$GHOST_MODE->install(Landroid/app/Activity;)V"),
            "Expected LocketPrivacyGhostChatPatch to install LocketGhostMode on MainActivity.onCreate")
        assertTrue(
            ghostChat.contains("invoke-static/range {p0 .. p0}, \$GHOST_MODE->captureActiveChat(Ljava/lang/Object;)V"),
            "Expected LocketPrivacyGhostChatPatch to capture active ChatViewModel on init")
        assertTrue(
            ghostChat.contains("invoke-static/range {v\$vmReg .. v\$tsHiReg}, \$GHOST_MODE->captureActiveChat(Ljava/lang/Object;J)V"),
            "Expected LocketPrivacyGhostChatPatch to capture active chat and timestamp",
        )
        assertTrue(
            ghostChat.contains("invoke-static/range {v\$convIdReg .. v\$convIdReg}, \$GHOST_MODE->shouldBlockMarkChatRead(Ljava/lang/String;)Z"),
            "Expected LocketPrivacyGhostChatPatch to guard markAsRead with shouldBlockMarkChatRead",
        )

        val proModeFiles = patchesRoot.walkTopDown()
            .filter { it.isFile && it.name == "LocketProModePatch.kt" }
            .toList()
        assertTrue(
            proModeFiles.isEmpty(),
            "LocketProModePatch.kt must not exist, found: ${proModeFiles.map { it.relativeTo(patchesRoot).path }}",
        )

        val customFont = File(patchesRoot, "locket/ui/LocketCustomFontPatch.kt").readText()
        assertTrue(customFont.contains("default = false"), "Expected LocketCustomFontPatch.kt to keep default = false")
    }

    @Test
    fun `native Compose pill and drawer hooks are pinned with zero polling timers`() {
        val historyBridge = File(patchesRoot, "locket/history/LocketHistoryBridgePatch.kt").readText()
            .replace("\r\n", "\n")
        assertTrue(
            historyBridge.contains("LocketCameraLayoutFingerprint") &&
                historyBridge.contains(
                    "invoke-static {v\$cameraComposerReg, v\$captureUiReg}, \$QUICK_ACTION_PILL->composeViewfinderPill(Ljava/lang/Object;Ljava/lang/Object;)V",
                ),
            "Expected LocketHistoryBridgePatch to hook LocketCameraLayoutFingerprint -> composeViewfinderPill",
        )
        assertTrue(
            historyBridge.contains("LocketHistoryViewerLayoutFingerprint") &&
                historyBridge.contains(
                    "invoke-static {v\$historyComposerReg, v\$boxScopeReg, v\$ao7Reg}, \$QUICK_ACTION_PILL->composeHistoryPill(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
                ),
            "Expected LocketHistoryBridgePatch to hook LocketHistoryViewerLayoutFingerprint -> composeHistoryPill",
        )
        assertTrue(
            historyBridge.contains("LocketHistoryScreenFingerprint") &&
                historyBridge.contains("invoke-static {}, \$COMPOSE_BRIDGE->observeHistoryTick()I") &&
                historyBridge.contains("invoke-virtual {v\$feedComposerReg, v\$feedScratchReg}, Lso6;->e(I)Z") &&
                historyBridge.contains("or-int/2addr v\$feedChangedReg, v\$feedScratchReg"),
            "Expected Hook 6 in Lza8.k to observeHistoryTick() via Lgo6.e(I)Z into remember(eq7.a, eq7.c)",
        )
        assertTrue(
            historyBridge.contains("LocketHistoryGridHostFingerprint") &&
                historyBridge.contains("invoke-virtual {v\$gridComposerReg, v\$gridScratchReg}, Lso6;->e(I)Z") &&
                historyBridge.contains("or-int/2addr v\$gridChangedReg, v\$gridScratchReg"),
            "Expected Hook 7 in Lun6.a to observeHistoryTick() via Lgo6.e(I)Z into Lvn6 remember",
        )
        assertTrue(
            historyBridge.contains("invoke-static {}, \$HISTORY_BRIDGE->isHistoryFilterActive()Z") &&
                historyBridge.contains("const v\$emptyScratchReg, 0x\${HISTORY_EMPTY_STATE_GROUP_KEY.toString(16)}") &&
                historyBridge.contains("invoke-virtual {v\$emptyComposerReg, v\$emptyScratchReg}, Lso6;->h0(I)V") &&
                historyBridge.contains(
                    "invoke-static {v\$emptyComposerReg, v\$emptyBoxScopeReg}, \$QUICK_ACTION_PILL->composeHistoryEmptyState(Ljava/lang/Object;Ljava/lang/Object;)V",
                ) &&
                historyBridge.contains("invoke-virtual {v\$emptyComposerReg, v\$emptyFalseReg}, Lso6;->r(Z)V") &&
                historyBridge.contains("goto/16 :post_empty_merge") &&
                historyBridge.contains("notLoadingEmptyIdx") &&
                historyBridge.contains("notLoadingGroupConstIdx") &&
                historyBridge.contains("STOCK_EMPTY_STATE_GROUP_KEY = 0x37aa1aa7") &&
                historyBridge.contains("Opcode.MOVE_FROM16") &&
                historyBridge.contains("viewerMethod.getInstruction(notLoadingGroupConstIdx)") &&
                historyBridge.contains("viewerMethod.addInstructions(\n            notLoadingGroupConstIdx,") &&
                !historyBridge.contains("viewerMethod.addInstructions(\n            notLoadingEmptyIdx,") &&
                historyBridge.contains("scratchReadInMergePreamble"),
            "Expected Hook 8 in Lno7.a to insert at notLoadingGroupConstIdx (not branch-target notLoadingEmptyIdx), verify move/from16 preamble + zero incoming branches + 0x37aa1aa7 group const, and preserve balanced Lso6 h0/r",
        )
        assertTrue(
            historyBridge.contains("LocketHomePagerSettledCollectorFingerprint") &&
                historyBridge.contains("invoke-static {v\$hPageReg, v\$vPageReg}, \$HISTORY_BRIDGE->onHomePagerSettled(II)V") &&
                historyBridge.contains("LocketHomePageContentFingerprint") &&
                historyBridge.contains("invoke-static {}, \$HISTORY_BRIDGE->onCameraViewfinderVisible()V") &&
                historyBridge.contains("cameraBoxedResultReg == cameraFocusedReg") &&
                historyBridge.contains("cameraFocusLocalIncoming") &&
                historyBridge.contains("homePageMethod.getInstruction(cameraFocusLocalIdx)") &&
                historyBridge.contains("homePageMethod.addInstructions(\n            cameraFocusLocalIdx,") &&
                !historyBridge.contains("homePageMethod.addInstructions(\n            cameraFocusBoxIdx,"),
            "Expected Hook 9 in Luu7.a and Hook 10 in Lyu7.d (inserted at cameraFocusLocalIdx after move-result-object, not branch-target cameraFocusBoxIdx) to clear historyVisibleFlag on real navigation transitions",
        )

        val fps = File(patchesRoot, "locket/LocketFingerprints.kt").readText().replace("\r\n", "\n")
        assertTrue(
            fps.contains("object LocketHistoryScreenFingerprint") &&
                fps.contains("definingClass = \"Lpaa;\",\n    name = \"d\","),
            "Expected LocketHistoryScreenFingerprint to target Lpaa;.d",
        )
        assertTrue(
            fps.contains("object LocketHistoryGridHostFingerprint") && fps.contains("string(\"history-grid\")"),
            "Expected LocketHistoryGridHostFingerprint to anchor on string(\"history-grid\")",
        )
        assertTrue(
            fps.contains("object LocketHomePagerSettledCollectorFingerprint") &&
                fps.contains("definingClass = \"Luu7;\", name = \"a\","),
            "Expected LocketHomePagerSettledCollectorFingerprint to target Luu7;.a",
        )
        assertTrue(
            fps.contains("object LocketHomePageContentFingerprint") &&
                fps.contains("definingClass = \"Lyu7;\",\n    name = \"d\","),
            "Expected LocketHomePageContentFingerprint to target Lyu7;.d",
        )

        val viewfinderDrawer = File(patchesRoot, "locket/camera/LocketViewfinderDrawerPatch.kt").readText()
        assertTrue(
            viewfinderDrawer.contains("LocketCameraLayoutFingerprint") &&
                viewfinderDrawer.contains(
                    "invoke-static {v\$composerReg, v\$captureUiReg}, \$VIEWFINDER_DRAWER->composeDrawer(Ljava/lang/Object;Ljava/lang/Object;)V",
                ),
            "Expected LocketViewfinderDrawerPatch to hook LocketCameraLayoutFingerprint -> composeDrawer",
        )

        val extRoot = File("../extensions/extension/src/main/java/me/toidicakhia/extension/locket")
        for (rel in listOf("history/LocketQuickActionPill.java",
            "history/LocketHistoryEmptyState.java", "camera/LocketViewfinderDrawer.java")) {
            val text = File(extRoot, rel).readText()
            assertTrue(!text.contains("postDelayed"), "Polling timer postDelayed must not remain in $rel")
            assertTrue(!text.contains("POLL_RUNNABLE"), "Polling timer POLL_RUNNABLE must not remain in $rel")
        }
    }

    @Test
    fun `history swipe stall fix patch and fingerprints are pinned`() {
        val fps = File(patchesRoot, "locket/LocketFingerprints.kt").readText().replace("\r\n", "\n")
        assertTrue(
            fps.contains("object LocketVerticalPagerHelperFingerprint") &&
                fps.contains("definingClass = \"Lav7;\",\n    name = \"f\","),
            "Expected LocketVerticalPagerHelperFingerprint to target Lav7;.f",
        )
        assertTrue(
            fps.contains("object LocketHomePagerContainerFingerprint") &&
                fps.contains("definingClass = \"Lyu7;\",\n    name = \"c\","),
            "Expected LocketHomePagerContainerFingerprint to target Lyu7;.c",
        )
        assertTrue(
            fps.contains("object LocketHomePagerNestedScrollPreFlingFingerprint") &&
                fps.contains("definingClass = \"Lxu7;\", name = \"S\","),
            "Expected LocketHomePagerNestedScrollPreFlingFingerprint to target Lxu7;.S",
        )
        assertTrue(
            fps.contains("object LocketScrollableStartDragImmediatelyFingerprint") &&
                fps.contains("definingClass = \"Lsxd;\", name = \"F1\","),
            "Expected LocketScrollableStartDragImmediatelyFingerprint to target Lsxd;.F1",
        )

        val swipeStall = File(patchesRoot,
            "locket/history/LocketFixHistorySwipeStallPatch.kt").readText().replace("\r\n", "\n")
        assertTrue(swipeStall.contains("name = \"Fix history swipe stall\""),
            "Expected LocketFixHistorySwipeStallPatch to register name 'Fix history swipe stall'")
        assertTrue(swipeStall.contains("default = true"),
            "Expected LocketFixHistorySwipeStallPatch to be enabled by default (default = true)")
        assertTrue(swipeStall.contains("LocketVerticalPagerHelperFingerprint.matchSingle()"),
            "Expected LocketFixHistorySwipeStallPatch to hook LocketVerticalPagerHelperFingerprint")
        assertTrue(swipeStall.contains("LocketHomePagerContainerFingerprint.matchSingle()"),
            "Expected LocketFixHistorySwipeStallPatch to hook LocketHomePagerContainerFingerprint")
        assertTrue(swipeStall.contains("LocketHomePagerNestedScrollPreFlingFingerprint.matchSingle()"),
            "Expected LocketFixHistorySwipeStallPatch to hook LocketHomePagerNestedScrollPreFlingFingerprint")
        assertTrue(swipeStall.contains("LocketScrollableStartDragImmediatelyFingerprint.matchSingle()"),
            "Expected LocketFixHistorySwipeStallPatch to hook LocketScrollableStartDragImmediatelyFingerprint")
        assertTrue(
            swipeStall.contains("instance-of v\$defaultMaskReg, v\$connReg, \$HOME_PAGER_NESTED_SCROLL_TYPE") &&
                swipeStall.contains("const/4 v\$overscrollReg, 0x0"),
            "Expected Hook 1 to null overscroll effect only for outer home pager Lgu7",
        )
        assertTrue(
            swipeStall.contains("invoke-static {}, \$SNAPPY_SPRING_FACTORY_REF") &&
                swipeStall.contains("HISTORY_SPRING_STIFFNESS_BITS = 0x44bb8000") &&
                swipeStall.contains("Liue;-><init>(FFLjava/lang/Object;)V") &&
                swipeStall.contains("new-instance v\$pagerSpringArgReg, \$SPRING_SPEC_TYPE") &&
                swipeStall.contains("invoke-direct {v\$pagerSpringArgReg, v\$flingScratchReg, v\$pagerSnapDistArgReg, v\$pagerDefaultArgReg}, \$SPRING_SPEC_INIT_REF") &&
                swipeStall.contains("const/4 v\$pagerSnapDistArgReg, 0x0") &&
                swipeStall.contains(":history_pager_spring") &&
                swipeStall.contains("PATCHED_PRE_FLING_DEADZONE_BITS = 0x3ca3d70a"),
            "Expected Hook 2A/2B snappy spring (815.67f home + 1500f Liue history) and Hook 3 raised pre-fling deadzone (0.02f)",
        )
        assertTrue(
            swipeStall.contains("iget-object v\$scratchReg, v\$qwdReg, \$OVERSCROLL_EFFECT_FIELD_REF") &&
                swipeStall.contains("OVERSCROLL_IS_IN_PROGRESS_REF = \"Ls1b;->c()Z\"") &&
                swipeStall.contains("invoke-interface/range {v\$scratchReg .. v\$scratchReg}, \$OVERSCROLL_IS_IN_PROGRESS_REF") &&
                swipeStall.contains("iget-object v\$scratchReg, v\$qwdReg, \$ORIENTATION_FIELD_REF") &&
                swipeStall.contains("instance-of v\$scratchReg, v\$qwdReg, \$PAGER_STATE_SUBCLASS_TYPE") &&
                swipeStall.contains("iget-object v\$qwdReg, v\$qwdReg, \$TARGET_PAGE_FIELD_REF") &&
                swipeStall.contains("invoke-virtual/range {v\$qwdReg .. v\$qwdReg}, \$INT_STATE_GET_REF") &&
                swipeStall.contains("if-gtz v\$scratchReg, :return_false") &&
                swipeStall.contains(":stock_not_scrolling"),
            "Expected Hook 4 in Lsxd.F1 to gate startDragImmediately on vertical Lf44 pagers without active overscroll (Ls1b.c()) settling to page > 0 (if-gtz)",
        )
        assertTrue(
            swipeStall.contains("iget-object v\$offsetScratchReg, v\$pagerStateReg, \$TARGET_PAGE_FIELD_REF") &&
                swipeStall.contains("invoke-static {v\$availableLoReg, v\$availableHiReg}, \$VELOCITY_GET_Y_REF") &&
                swipeStall.contains("cmpg-float v\$offsetScratchReg, v\$offsetScratchReg, v\$deadzoneReg") &&
                swipeStall.contains("invoke-static {v\$thisReg, v\$availableLoReg}, \$VELOCITY_BOX_REF") &&
                swipeStall.contains(":check_deadzone"),
            "Expected Hook 5 in Lxu7.S to pass upward fling velocity through during Page 1 settle",
        )
        val hook3ReplaceIdx = swipeStall.indexOf("preFlingMethod.replaceInstruction(")
        val hook5InsertIdx = swipeStall.indexOf("preFlingMethod.addInstructions(")
        assertTrue(
            hook3ReplaceIdx >= 0 && hook5InsertIdx > hook3ReplaceIdx,
            "Expected Hook 3 replaceInstruction to run before Hook 5 addInstructions in Lxu7.S (bottom-to-top)",
        )
    }

    @Test
    fun `streak spoof display hooks cover widget journal and streak ring`() {
        val patch = File(patchesRoot, "locket/privacy/LocketStreakSpoofPatch.kt").readText()
            .replace("\r\n", "\n")
        assertTrue(
            patch.contains("definingClass = \"Lyk8;\"") && patch.contains("name = \"a\""),
            "Expected streak spoof to target Lyk8;.a(LocalDate) for profile/journal and streak ring",
        )
        assertTrue(
            patch.contains("definingClass = \"Lf8;\"") && patch.contains("name = \"invokeSuspend\""),
            "Expected streak spoof to target Lf8;.invokeSuspend for boxed streak display",
        )
        assertTrue(
            patch.contains("definingClass = \"Lzug;\"") && patch.contains("name = \"g\""),
            "Expected streak spoof to target Lzug;.g for the widget view",
        )
        assertTrue(
            patch.contains("invoke-static {v0, v1}, \$SPOOFS->spoofStreakCount(J)J") &&
                patch.contains("if-lez v4, :stock_streak_query") &&
                patch.contains("return-wide v0"),
            "Expected Lyk8;.a to return spoofed days from entry and fall through to stock when inactive",
        )
        assertTrue(
            patch.contains("invoke-static {v1, v2}, \$SPOOFS->spoofStreakCount(J)J") &&
                patch.contains("move-result-wide v1"),
            "Expected Lf8;.invokeSuspend to spoof the boxed Long streak",
        )
        assertTrue(
            patch.contains("move/from16 v5, v18") &&
                patch.contains("int-to-long v5, v5") &&
                patch.contains("invoke-static {v5, v6}, \$SPOOFS->spoofStreakCount(J)J") &&
                patch.contains("long-to-int v5, v5") &&
                patch.contains("move/from16 v18, v5"),
            "Expected Lzug;.g to spoof widget streak count register v18",
        )
    }

    @Test
    fun `hide birthday prompt patch pins fingerprint anchors and hook contract`() {
        val fps = File(patchesRoot, "locket/LocketFingerprints.kt").readText().replace("\r\n", "\n")
        val bdayFpStart = fps.indexOf("object LocketBirthdayPromptPresentFingerprint")
        assertTrue(bdayFpStart >= 0, "Expected LocketBirthdayPromptPresentFingerprint in LocketFingerprints.kt")
        val bdayFpEnd = fps.indexOf("\ninternal object ", bdayFpStart + 1).let { if (it >= 0) it else fps.length }
        val bdayFpBody = fps.substring(bdayFpStart, bdayFpEnd)
        val presSourceIdx = bdayFpBody.indexOf("string(\"presentation_source\")")
        val promptedBdayIdx = bdayFpBody.indexOf("string(\"prompted_birthday\")")
        assertTrue(
            presSourceIdx >= 0 && promptedBdayIdx > presSourceIdx,
            "Expected LocketBirthdayPromptPresentFingerprint to list string(\"presentation_source\") before string(\"prompted_birthday\") to match Lqk1.f bytecode order",
        )

        val patch = File(patchesRoot,
            "locket/privacy/LocketHideBirthdayPromptPatch.kt").readText().replace("\r\n", "\n")
        assertTrue(patch.contains("LocketBirthdayPromptPresentFingerprint"),
            "Expected LocketHideBirthdayPromptPatch to use LocketBirthdayPromptPresentFingerprint")
        assertTrue(patch.contains("shouldBlockBirthdayPrompt(Ljava/lang/Object;)Z"),
            "Expected LocketHideBirthdayPromptPatch to invoke shouldBlockBirthdayPrompt(Ljava/lang/Object;)Z")
        assertTrue(patch.contains("markHideBirthdayPromptPatchApplied()V"),
            "Expected LocketHideBirthdayPromptPatch to invoke markHideBirthdayPromptPatchApplied()V")
    }

    @Test
    fun `camera timer patch hooks shutter row with 16-bit moves and check-cast`() {
        val timerPatch = File(patchesRoot, "locket/camera/LocketCameraTimerPatch.kt").readText()
        assertTrue(timerPatch.contains("LocketShutterRowFingerprint"),
            "Expected LocketCameraTimerPatch to hook LocketShutterRowFingerprint")
        assertTrue(
            timerPatch.contains("move-object/from16 v0, p1") &&
                timerPatch.contains("move-object/from16 v1, p2") &&
                timerPatch.contains("wrapPhotoShutter(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;") &&
                timerPatch.contains("check-cast v1, Lkotlin/jvm/functions/Function1;") &&
                timerPatch.contains("move-object/16 p2, v1") &&
                timerPatch.contains("move-object/from16 v1, p5") &&
                timerPatch.contains("wrapVideoShutter(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;") &&
                timerPatch.contains("move-object/16 p5, v1"),
            "Expected LocketCameraTimerPatch to wrap p2 and p5 with 16-bit moves and check-cast",
        )
    }

    @Test
    fun `hide account details patch hooks settings row with 16-bit moves`() {
        val fps = File(patchesRoot, "locket/LocketFingerprints.kt").readText().replace("\r\n", "\n")
        assertTrue(
            fps.contains("object LocketSettingsRowFingerprint") &&
                fps.contains("definingClass = \"Liag;\",\n    name = \"c\",") &&
                fps.contains("\"Lc9g;\""),
            "Expected LocketSettingsRowFingerprint to target Liag;.c with Lc9g; in 2.6.2",
        )

        val hidePatch = File(patchesRoot, "locket/privacy/LocketHideAccountDetailsPatch.kt").readText()
        assertTrue(
            hidePatch.contains("LocketSettingsRowFingerprint") &&
                hidePatch.contains("LocketSettingsProfileHeaderFingerprint") &&
                hidePatch.contains("maskProfileHeaderName(Ljava/lang/String;)Ljava/lang/String;"),
            "Expected LocketHideAccountDetailsPatch to hook LocketSettingsRowFingerprint and LocketSettingsProfileHeaderFingerprint",
        )
        assertTrue(
            hidePatch.contains("move-object/from16 v0, p0") &&
                hidePatch.contains("move-object/from16 v1, p5") &&
                hidePatch.contains("maskSettingsRowValue(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;") &&
                hidePatch.contains("move-result-object v0") &&
                hidePatch.contains("move-object/16 p5, v0"),
            "Expected LocketHideAccountDetailsPatch to use 16-bit moves (move-object/from16 + move-object/16) for Liag;.c's 37-register frame",
        )
        assertTrue(!hidePatch.contains("locketActivityHookPatch"),
            "Expected LocketHideAccountDetailsPatch not to use locketActivityHookPatch")
    }

    @Test
    fun `zoom picker drives native Compose Lhb2 without DecorView overlay or polling`() {
        val fps = File(patchesRoot, "locket/LocketFingerprints.kt").readText().replace("\r\n", "\n")
        assertTrue(
            fps.contains("object LocketZoomLabelRowFingerprint") &&
                fps.contains("definingClass = \"Leb2;\", name = \"a\","),
            "Expected LocketZoomLabelRowFingerprint to target Leb2;.a in 2.6.2",
        )

        val zoomPatch = File(patchesRoot, "locket/camera/LocketZoomPickerPatch.kt").readText()
        assertTrue(
            zoomPatch.contains("LocketCameraLayoutFingerprint") &&
                zoomPatch.contains("shouldShowNativeZoomButton(ZLjava/lang/Object;)Z") &&
                zoomPatch.contains("Ldu;->d:Lpi1;") &&
                zoomPatch.contains("LocketZoomLabelRowFingerprint") &&
                zoomPatch.contains("Ldu;->Y:Loi1;") &&
                zoomPatch.contains("Ldu;->Z:Loi1;") &&
                zoomPatch.contains("LocketZoomButtonFingerprint") &&
                zoomPatch.contains("resolveNativeZoomState(Ljava/lang/Object;)Ljava/lang/Object;") &&
                zoomPatch.contains("check-cast v2, Lcb2;") &&
                zoomPatch.contains("resolveNativeIconMode(Z)Z") &&
                zoomPatch.contains("wrapNativeZoomClick(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;") &&
                zoomPatch.contains("check-cast v1, Lkotlin/jvm/functions/Function0;"),
            "Expected LocketZoomPickerPatch to drive stock Lxk2;.a, Leb2;.a, and Lhb2;.a natively with RTL alignment and check-casts",
        )
        assertTrue(!zoomPatch.contains("return-void"),
            "LocketZoomPickerPatch must not suppress stock Lhb2;.a with return-void")

        val zoomPickerExt = File(
            "../extensions/extension/src/main/java/me/toidicakhia/extension/locket/camera/LocketZoomPicker.java",
        ).readText()
        assertTrue(
            !zoomPickerExt.contains("POLL_RUNNABLE") &&
                !zoomPickerExt.contains("POSITION_POLL_MS") &&
                !zoomPickerExt.contains("findPreviewHost") &&
                !zoomPickerExt.contains("FrameLayout") &&
                !zoomPickerExt.contains("LinearLayout"),
            "LocketZoomPicker.java must not construct DecorView Android Views or run a polling loop",
        )
    }

    @Test
    fun `gold badge patch hooks own profile badge result`() {
        val badgePatch = File(patchesRoot, "locket/gold/LocketGoldBadgePatch.kt").readText()
        assertTrue(
            badgePatch.contains("LocketOwnProfileGoldBadgeFingerprint") &&
                badgePatch.contains("LocketHistoryPersonBadgeFingerprint") &&
                badgePatch.contains("goldBadgeServerValue") &&
                badgePatch.contains("goldBadgeVisible(Z)Z"),
            "Expected LocketGoldBadgePatch to override local toggle state and own-profile badge visibility",
        )
    }
}
