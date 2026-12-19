package patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val VOICE = "Lorg/ungoogled/waze/WazeVoicePrompts;"
private const val PLAYBACK = "Lorg/ungoogled/waze/WazePlayback;"
private const val PLAYER = "Lcom/waze/sound/ex;"
private const val SOUND = "Lcom/waze/sound/ff;"
private const val CONTINUATION = "Lg/d/e;"
private const val OBJ = "Ljava/lang/Object;"
private const val STR = "Ljava/lang/String;"

internal val COMPATIBILITY_WAZE_SYSTEM_VOICE = Compatibility(
    name = "Waze",
    packageName = "com.waze",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x33CCFF,
    targets = listOf(AppTarget(version = "5.27.0.1", minSdk = 32)),
)

private object Chunk : Fingerprint(
    definingClass = "Lcom/waze/sound/dh;", name = "I", returnType = "V",
    parameters = listOf("Lcom/waze/sound/v;", "Lg/h/a/a;"),
)
private object Download : Fingerprint(
    definingClass = "Lcom/waze/sound/TtsNativeManager;", name = "f", returnType = "V",
    parameters = listOf(STR, "Lcom/waze/jni/protos/sound/TtsVoice;", STR),
)
private object CachedFiles : Fingerprint(
    definingClass = "Lcom/waze/sound/fs;", name = "invokeSuspend", returnType = OBJ, parameters = listOf(OBJ),
)
private object LocalPrompt : Fingerprint(
    definingClass = "Lcom/waze/sound/ch;", name = "h", returnType = "V",
    parameters = listOf(STR, STR, STR, "Lg/h/a/a;"),
)
private object Recorded : Fingerprint(
    definingClass = "Lcom/waze/sound/dy;", name = "g", returnType = "V",
    parameters = listOf(STR, STR, "Z", "Z", "Lg/h/a/a;"),
)
private object SoundQueue : Fingerprint(
    definingClass = PLAYER, name = "h", returnType = OBJ, parameters = listOf(PLAYER, CONTINUATION),
    strings = listOf("Waiting for files to arrive from channel"),
)
private object RouteRefresh : Fingerprint(
    definingClass = "Lcom/waze/sound/dh;", name = "G", returnType = "V", parameters = listOf("Z"),
)
private object RouteRemoved : Fingerprint(
    definingClass = "Lcom/waze/sound/dh;", name = "y", returnType = "V", parameters = listOf("Lcom/waze/sound/dh;"),
)
private object HardMute : Fingerprint(
    definingClass = PLAYER, name = "q", returnType = "V", parameters = emptyList(),
)
private object StopPlayer : Fingerprint(
    definingClass = PLAYER, name = "r", returnType = "V", parameters = emptyList(),
)

private fun MutableMethod.callIndex(signature: String): Int {
    val code = implementation?.instructions ?: throw PatchException("Missing sound method: $name")
    return code.indices.singleOrNull { (code[it] as? ReferenceInstruction)?.reference.toString() == signature }
        ?: throw PatchException("Expected a single $signature in $name")
}

@Suppress("unused")
val wazeSystemVoicePatch = bytecodePatch(
    name = "Use the system voice for navigation",
    description = "Adds System text-to-speech and Voice & Announcements to Voice & sound. " +
        "Preview and randomize custom phrases or MP3/WAV files. Waze's own audio is the fallback.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE_SYSTEM_VOICE)
    dependsOn(wazeCustomizationPatch)
    extendWith { voiceEditorRowDex() }

    execute {
        declareWazeToggle("systemVoice")
        WazeApplicationCreateFingerprint.method.addInstruction(
            0, "invoke-static/range {p0 .. p0}, $VOICE->init(Landroid/content/Context;)V",
        )
        // Capture identity only. Both local and downloaded prompts must still enter Waze's queue.
        Chunk.method.addInstructions(0, """
            invoke-virtual {p1}, Lcom/waze/sound/v;->a()$STR
            move-result-object v0
            invoke-virtual {p1}, Lcom/waze/sound/v;->b()$STR
            move-result-object v1
            invoke-static {v0, v1}, $VOICE->rememberText($STR$STR)V
        """.trimIndent())
        Download.method.addInstruction(0, "invoke-static {p3, p1}, $VOICE->rememberDownload($STR$STR)V")
        CachedFiles.method.apply {
            addInstructions(callIndex("Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;"), """
                iget-object v1, p0, Lcom/waze/sound/fs;->c:$STR
                invoke-static {v1, p1}, $VOICE->rememberFiles(${STR}Ljava/lang/Iterable;)V
            """.trimIndent())
        }
        for (method in listOf(LocalPrompt.method, Recorded.method)) {
            method.addInstruction(0, "invoke-static/range {p1 .. p2}, $VOICE->rememberRecording($STR$STR)V")
        }

        // At this suspension point Waze has acquired focus and applied guidance/call mute rules.
        // Its existing continuation invokes the completion callback, advances the queue and releases focus.
        SoundQueue.method.apply {
            val at = callIndex("$PLAYER->z($SOUND$CONTINUATION)$OBJ")
            val call = getInstruction<FiveRegisterInstruction>(at)
            if (implementation!!.registerCount != 14 || call.registerC != 12 || call.registerD != 2 || call.registerE != 0)
                throw PatchException("Unexpected Waze sound queue registers")
            addInstructionsWithLabels(at, """
                instance-of v8, v2, Lcom/waze/sound/fd;
                if-eqz v8, :url
                move-object v8, v2
                check-cast v8, Lcom/waze/sound/fd;
                invoke-virtual {v8}, Lcom/waze/sound/fd;->a()$STR
                move-result-object v8
                goto :volume
                :url
                instance-of v8, v2, Lcom/waze/sound/fe;
                if-eqz v8, :original
                move-object v8, v2
                check-cast v8, Lcom/waze/sound/fe;
                invoke-virtual {v8}, Lcom/waze/sound/fe;->a()$STR
                move-result-object v8
                :volume
                invoke-direct {p0, v2}, $PLAYER->A($SOUND)Z
                move-result v9
                if-nez v9, :original
                iget-object v9, p0, $PLAYER->j:Lkotlinx/coroutines/b/bj;
                invoke-interface {v9}, Lkotlinx/coroutines/b/bj;->d()$OBJ
                move-result-object v9
                check-cast v9, Lcom/waze/sound/ek;
                invoke-virtual {v9}, Lcom/waze/sound/ek;->a()I
                move-result v9
                invoke-static {p0, v2, v0, v8, v9}, $VOICE->play($OBJ$OBJ$OBJ${STR}I)Z
                move-result v8
                if-eqz v8, :original
                return-object v1
            """.trimIndent(), ExternalLabel("original", getInstruction(at)))
        }
        // Enter z directly on an asynchronous failure, bypassing the replacement hook.
        mutableClassDefBy(PLAYER).methods.add(MutableMethod(ImmutableMethod(
            PLAYER, "wazeOriginal", listOf(SOUND, CONTINUATION).map { ImmutableMethodParameter(it, null, null) },
            OBJ, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(4),
        )).apply {
            addInstructions(0, """
                invoke-direct {p0, p1, p2}, $PLAYER->z($SOUND$CONTINUATION)$OBJ
                move-result-object v0
                return-object v0
            """.trimIndent())
        })
        val playback = mutableClassDefBy(PLAYBACK)
        playback.bind("playOriginal", 4, """
            check-cast p0, $PLAYER
            check-cast p1, $SOUND
            check-cast p2, $CONTINUATION
            invoke-virtual {p0, p1, p2}, $PLAYER->wazeOriginal($SOUND$CONTINUATION)$OBJ
            move-result-object v0
            sget-object p0, Lg/d/a/a;->a:Lg/d/a/a;
            if-ne v0, p0, :finished
            const/4 v0, 0x1
            return v0
            :finished
            const/4 v0, 0x0
            return v0
        """)
        playback.bind("resume", 2, """
            check-cast p0, Lg/d/b/a/c;
            invoke-virtual {p0}, Lg/d/b/a/c;->intercepted()Lg/d/e;
            move-result-object p0
            sget-object v0, Lg/ab;->a:Lg/ab;
            invoke-interface {p0, v0}, Lg/d/e;->resumeWith(Ljava/lang/Object;)V
            return-void
        """)
        // G(true) is used by both local and downloaded route updates. They invalidate old turns,
        // but a rerouting message or road alert already playing still belongs to this trip.
        RouteRefresh.method.apply {
            val at = callIndex("Lcom/waze/sound/d/c;->j()V")
            addInstruction(at + 1, "invoke-static {}, $PLAYBACK->endRefresh()V")
            addInstruction(at, "invoke-static {}, $PLAYBACK->beginRefresh()V")
        }
        StopPlayer.method.addInstruction(0, "invoke-static {}, $PLAYBACK->stopPlayer()V")
        for (method in listOf(HardMute.method, RouteRemoved.method)) {
            method.addInstruction(0, "invoke-static {}, $PLAYBACK->stop()V")
        }
        addVoiceSettingsRow()
    }
}
