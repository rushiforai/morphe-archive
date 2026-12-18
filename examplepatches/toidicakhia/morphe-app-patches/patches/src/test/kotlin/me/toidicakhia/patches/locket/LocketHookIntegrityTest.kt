package me.toidicakhia.patches.locket

import java.io.File
import kotlin.test.Test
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
    fun `concrete object returns in Locket camera patches emit check-cast`() {
        val camSettings = File(patchesRoot, "locket/camera/LocketCameraSettingsPatch.kt").readText()
        val recordVideo = File(patchesRoot, "locket/camera/LocketRecordVideoPatch.kt").readText()
        val filmStyle = File(patchesRoot, "locket/camera/LocketCameraFilmStylePatch.kt").readText()
        val locationSpoof = File(patchesRoot, "locket/privacy/LocketLocationSpoofPatch.kt").readText()
        assertTrue(camSettings.contains("check-cast v\$register, Lpb4;"))
        assertTrue(recordVideo.contains("check-cast v\$register, Ljava/util/LinkedHashMap;"))
        assertTrue(recordVideo.contains("check-cast v\$register, Lrr6;"))
        assertTrue(filmStyle.contains("check-cast v\$providerRegister, \$providerType"))
        assertTrue(locationSpoof.contains("check-cast p4, \$consumerType"))
    }

    @Test
    fun `microphone toggle restores reused pending-recording register`() {
        // Issue #125: the audio flag register is reused as the byte
        // selector for the pending-recording runnable, so the patch must
        // restore its false constant right after the flag write.
        val microphoneToggle = File(
            patchesRoot,
            "locket/camera/LocketMicrophoneTogglePatch.kt"
        ).readText().replace("\r\n", "\n")
        assertTrue(
            microphoneToggle.contains("addInstruction(setIndex + 1, \"const/4 v\$audioRegister, 0x0\")"),
            "Expected microphone toggle to restore the audio flag register after the write"
        )
        assertTrue(
            microphoneToggle.contains("Opcode.CONST_4"),
            "Expected microphone toggle to verify the audio flag register constant"
        )
        val restoreIndex = microphoneToggle.indexOf("addInstruction(setIndex + 1")
        val invokeIndex = microphoneToggle.indexOf("addInstructions(\n            setIndex,")
        assertTrue(
            restoreIndex >= 0 && invokeIndex > restoreIndex,
            "Expected the restore insertion to be emitted before the invoke insertion"
        )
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
            "locket/camera/LocketCompactCameraPreviewPatch.kt" to "invoke-static/range {p0 .. p0}, \$COMPACT_SCALE->apply(Landroid/app/Activity;)V",
            "locket/camera/LocketCompactCameraPreviewPatch.kt" to "invoke-static/range {p0 .. p0}, \$COVER_RAIL->install(Landroid/app/Activity;)V",
            "locket/camera/LocketCameraFilmStylePatch.kt" to "invoke-static/range {p0 .. p0}, \$FILM_STYLE->applyPreviewTint(Landroid/app/Activity;)V",
            "locket/camera/LocketRecordVideoPatch.kt" to "invoke-static/range {p0 .. p0}, \$MICROPHONE->requestIfNeeded(Landroid/app/Activity;)V",
            "locket/camera/LocketZoomPickerPatch.kt" to "invoke-static/range {p0 .. p0}, \$ZOOM_PICKER->install(Landroid/app/Activity;)V",
            "locket/camera/LocketMicrophoneTogglePatch.kt" to "invoke-static/range {p0 .. p0}, \$MICROPHONE->installButton(Landroid/app/Activity;)V",
            "locket/camera/LocketProModePatch.kt" to "invoke-static/range {p0 .. p0}, \$PRO_MODE->install(Landroid/app/Activity;)V",
            "locket/camera/LocketQuickSnapPatch.kt" to "invoke-static/range {p0 .. p0}, \$QUICK_SNAP->setHostActivity(Landroid/app/Activity;)V",
            "locket/chat/LocketChatPreviewPatch.kt" to "invoke-static/range {p0 .. p0}, \$CHAT_PREVIEW->install(Landroid/app/Activity;)V",
            "locket/friends/LocketFriendInfoPatch.kt" to "invoke-static/range {p0 .. p0}, \$FRIEND_INFO->install(Landroid/app/Activity;)V",
            "locket/ui/LocketOledBlackPatch.kt" to "invoke-static/range {p0 .. p0}, \$OLED_THEME->apply(Landroid/app/Activity;)V"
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
        val compact = File(
            patchesRoot,
            "locket/camera/LocketCompactCameraPreviewPatch.kt"
        ).readText().replace("\r\n", "\n")
        assertTrue(compact.contains("sget-object v2, Lnt;->e:Lyh1;"))
        assertTrue(compact.contains("sget-object v2, Lnt;->i:Lyh1;"))
        assertTrue(!compact.contains("sget-object v3, Lnt;->"))
        assertTrue(!compact.contains("move-result v3\n                if-eqz v3, :cover"))
        // Move-to-top preserves live v17 (consumed by Share's Lv94;->o) across its
        // own Lv94;->o call using dead register v13, and restores it before :cover_top_btn_done.
        val saveV17 = compact.indexOf("move/from16 v13, v17")
        val clobberV17 = if (saveV17 >= 0) compact.indexOf("const/16 v17, 0x0", saveV17) else -1
        val restoreV17 = if (clobberV17 >= 0) compact.indexOf("move/from16 v17, v13", clobberV17) else -1
        val doneLabel = if (restoreV17 >= 0) compact.indexOf(":cover_top_btn_done", restoreV17) else -1
        assertTrue(
            saveV17 >= 0 && clobberV17 > saveV17 && restoreV17 > clobberV17 && doneLabel > restoreV17,
            "Expected Move-to-top block to save/restore live v17 in v13 before :cover_top_btn_done"
        )
        // Shutter-row stock block defines v12 = 0 (int) which flows to a later plain
        // `move v3, v12` in dm2.a; both replacement branches must define it too.
        assertTrue(compact.contains("const/4 v12, 0x0"))
        // Right-controls skip in rk2.a must guard on merged-lambda case a == 0.
        assertTrue(compact.contains("iget-byte v0, v0, Lrk2;->a:B"))
        assertTrue(compact.contains("Lkod;->a(Lkr0;Lxh1;Lgo6;I)Lmod;"))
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
    }

    @Test
    fun `cache cleaner row is gated on its patch being applied`() {
        val dialog = File(
            "../extensions/extension/src/main/java/me/toidicakhia/extension/locket/extra/LocketExtraDialog.java"
        ).readText()
        assertTrue(
            dialog.contains("LocketSettings.isCacheCleanerPatchApplied()"),
            "Expected the cache cleaner row to be gated on isCacheCleanerPatchApplied()"
        )
    }

    @Test
    fun `locket smali 4-bit opcodes never reference v16 or higher`() {
        val locketRoot = File(patchesRoot, "locket")
        val fourBitOpcodeWithHighReg = Regex(
            """^\s*(?:const/4|invoke-(?:virtual|super|direct|static|interface)(?!/range)\b|i(?:get|put)(?:-[a-z]+)?\b|if-(?:eq|ne|lt|ge|gt|le)\b).*?\bv(?:1[6-9]|[2-9]\d+)\b"""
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
        assertTrue(
            offenders.isEmpty(),
            "Found 4-bit Smali opcode(s) referencing v16+:\n${offenders.joinToString("\n")}"
        )
    }

    @Test
    fun `mirror front window accommodates two-instruction photo quality insertion`() {
        val mirror = File(patchesRoot, "locket/camera/LocketMirrorFrontPatch.kt").readText()
        assertTrue(mirror.contains("index + 8"), "Expected widened window (index + 8) in LocketMirrorFrontPatch")
        assertTrue(mirror.contains("Lwca;->w(Lc41"), "Expected 2.5.2 MutableOptionsBundle key Lc41 in LocketMirrorFrontPatch")
    }

    @Test
    fun `Locket 2_5_2 shifted fingerprints pin renamed methods and non-colliding Lswg`() {
        val fps = File(patchesRoot, "locket/LocketFingerprints.kt").readText().replace("\r\n", "\n")
        assertTrue(
            fps.contains("definingClass = \"Llp0;\",\n    name = \"z0\","),
            "Expected LocketConfigSnapshotFingerprint to target Llp0;.z0 in 2.5.2"
        )
        assertTrue(
            fps.contains("definingClass = \"Lnr;\",\n    name = \"G\","),
            "Expected LocketPendingRecordingStartFingerprint to target Lnr;.G in 2.5.2"
        )
        assertTrue(
            fps.contains("definingClass = \"Ldfc;\"") && fps.contains("\"Lswg;\""),
            "Expected LocketReactToMomentRequestFingerprint to target Ldfc; with Lswg; in 2.5.2"
        )
    }
}
