package app.voidhack.patches.applemusic

import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PROCESSOR = "Lapp/voidhack/extension/applemusic/effects/ReverbAudioProcessor;"
private const val BASE = "Lcom/google/android/exoplayer2/audio/BaseAudioProcessor;"
private const val FORMAT = "Lcom/google/android/exoplayer2/audio/AudioProcessor\$AudioFormat;"
private const val ARRAY = "[Lcom/google/android/exoplayer2/audio/AudioProcessor;"

private object ReverbSink : Fingerprint(
    definingClass = "Lcom/google/android/exoplayer2/audio/DefaultAudioSink;",
    name = "<init>",
    parameters = listOf("Lcom/google/android/exoplayer2/audio/AudioCapabilities;", ARRAY, "Z", "Z"),
    returnType = "V",
)

private object SinkBuffer : Fingerprint(
    definingClass = "Lcom/google/android/exoplayer2/audio/DefaultAudioSink;",
    name = "handleBuffer",
    parameters = listOf("Ljava/nio/ByteBuffer;", "J"),
    returnType = "Z",
)

private object TrackPosition : Fingerprint(
    definingClass = "Lcom/google/android/exoplayer2/audio/AudioTrackPositionTracker;",
    name = "getCurrentPositionUs",
    parameters = listOf("Z"),
    returnType = "J",
)

private fun MutableClass.addReverbMethod(
    name: String, parameters: List<String>, returnType: String, registers: Int, body: String,
    accessFlags: Int = AccessFlags.PUBLIC.value,
) {
    val method = ImmutableMethod(
        type, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returnType,
        accessFlags, null, null, MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructionsWithLabels(0, body)
    methods.add(method)
}

// Shown on the in-app licence page.
private val musicEffectLicense = resourcePatch {
    execute {
        val name = "effects/LICENSE-apple-music-rust.txt"
        checkNotNull(SinkBuffer::class.java.getResourceAsStream("/applemusic/$name")).use { input ->
            val target = get("assets/voidhack/$name", false)
            target.parentFile.mkdirs()
            target.outputStream().use { input.copyTo(it) }
        }
    }
}

@Suppress("unused")
val reverbPatch = bytecodePatch(
    name = "Music effect",
    description = "Adds speed and reverb controls to the player. Reverb needs stereo PCM output; neither works with passthrough. Reverb from apple-music-rust.",
    default = false,
) {
    dependsOn(recordApplied("Music effect"))
    category("Audio & Playback")

    compatibleWith(
        Compatibility(
            name = checkNotNull(appleMusicCompatibility.name),
            packageName = checkNotNull(appleMusicCompatibility.packageName),
            apkFileType = appleMusicCompatibility.apkFileType,
            appIconColor = appleMusicCompatibility.appIconColor,
            targets = listOf(
                AppTarget(version = APPLE_MUSIC_710, versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1635)),
            ),
        ),
    )
    dependsOn(thirdPartyLicensesPatch, musicEffectLicense)

    extendWith("extensions/extension.mpe")

    execute {
        mutableClassDefBy(PROCESSOR).apply {
            setSuperClass(BASE)
            methods.single { it.name == "<init>" }.replaceInstruction(0, "invoke-direct {p0}, $BASE-><init>()V")
            addReverbMethod("onConfigure", listOf(FORMAT), FORMAT, 2, "return-object p1")
            addReverbMethod("onFlush", emptyList(), "V", 1, """
                invoke-static {p0}, Lapp/voidhack/extension/applemusic/effects/ReverbPlayback;->flush(Ljava/lang/Object;)V
                return-void
            """)
            addReverbMethod("queueInput", listOf("Ljava/nio/ByteBuffer;"), "V", 6, """
                iget-object v0, p0, $BASE->inputAudioFormat:$FORMAT
                iget v1, v0, $FORMAT->sampleRate:I
                iget v2, v0, $FORMAT->channelCount:I
                iget v3, v0, $FORMAT->encoding:I
                invoke-static {p0, p1, v1, v2, v3}, Lapp/voidhack/extension/applemusic/effects/ReverbPlayback;->process(Ljava/lang/Object;Ljava/nio/ByteBuffer;III)Ljava/nio/ByteBuffer;
                move-result-object v0
                invoke-virtual {v0}, Ljava/nio/Buffer;->remaining()I
                move-result v1
                if-eqz v1, :done
                invoke-virtual {p0, v1}, $BASE->replaceOutputBuffer(I)Ljava/nio/ByteBuffer;
                move-result-object v1
                invoke-virtual {v1, v0}, Ljava/nio/ByteBuffer;->put(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;
                invoke-virtual {v1}, Ljava/nio/Buffer;->flip()Ljava/nio/Buffer;
                :done
                return-void
            """)
        }

        // Prepended, so the vocal separation processor stays last as its patch expects.
        // Only v0 is free here (6 registers, 5 parameters), so the array is built in Java.
        ReverbSink.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p2}, Lapp/voidhack/extension/applemusic/effects/ReverbPlayback;->prepend([Ljava/lang/Object;)[Ljava/lang/Object;
                move-result-object p2
                check-cast p2, $ARRAY
            """,
        )

        // Before the final return, after the sink has built its float chain.
        ReverbSink.method.addInstruction(
            ReverbSink.method.implementation!!.instructions.toList().lastIndex,
            "invoke-static/range {p0 .. p0}, Lapp/voidhack/extension/applemusic/effects/ReverbPlayback;->appendFloat(Ljava/lang/Object;)V",
        )

        val context = "Landroid/content/Context;"
        val session = "Landroid/media/session/MediaSession;"
        val parameters = listOf(context, "Ljava/lang/String;")
        for (signature in listOf(parameters, parameters + "Landroid/os/Bundle;")) {
            val factories = PlaybackSessionFactory(signature).matchAll()
            check(factories.isNotEmpty()) { "Missing platform MediaSession factory for $signature" }
            for (factory in factories) {
                val method = factory.method
                val index = factory.instructionMatches.first().index
                val call = method.instructions[index] as FiveRegisterInstruction
                method.addInstruction(
                    index + 1,
                    "invoke-static {v${call.registerD}, v${call.registerC}}, Lapp/voidhack/extension/applemusic/effects/FxSettings;->observe($context$session)V",
                )
            }
        }

        SinkBuffer.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, Lapp/voidhack/extension/applemusic/effects/FxSpeed;->apply(Ljava/lang/Object;)V",
        )

        // The tracker carries its last timestamp forward in real time; make that song time.
        TrackPosition.method.apply {
            val code = implementation!!.instructions.toList()
            val since = code.indices.single {
                code[it].opcode == Opcode.SUB_LONG_2ADDR &&
                    code.getOrNull(it + 1)?.opcode == Opcode.ADD_LONG_2ADDR
            }
            val register = (code[since] as TwoRegisterInstruction).registerA
            addInstructions(
                since + 1,
                """
                    invoke-static/range {v$register .. v${register + 1}}, Lapp/voidhack/extension/applemusic/effects/FxSpeed;->elapsed(J)J
                    move-result-wide v$register
                """,
            )
        }

        val onCreate = mutableClassDefBy("Lcom/apple/android/music/AppleMusicApplication;")
            .methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
        onCreate.addInstruction(0, "invoke-static/range {p0 .. p0}, Lapp/voidhack/extension/applemusic/effects/ReverbUi;->install(Landroid/app/Application;)V")

        // While the FX panel is open the player sheet takes no touch, so it cannot be dragged down.
        val coordinator = "Landroidx/coordinatorlayout/widget/CoordinatorLayout;"
        val view = "Landroid/view/View;"
        val touch = listOf(coordinator, view, "Landroid/view/MotionEvent;")
        listOf(
            "Lcom/google/android/material/bottomsheet/BottomSheetBehavior;",
            "Lcom/apple/android/music/player/PlayerBottomSheetBehavior;",
        ).forEach { type ->
            val handlers = mutableClassDefBy(type).methods.filter { method ->
                val parameters = method.parameterTypes.map { it.toString() }
                method.returnType == "Z" && method.implementation != null && parameters == touch
            }
            check(handlers.isNotEmpty()) { "No sheet touch handlers in $type" }
            handlers.forEach { method ->
                check(method.implementation!!.registerCount > method.parameterTypes.size + 1) {
                    "No free register in $type->${method.name}"
                }
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range {p2 .. p3}, Lapp/voidhack/extension/applemusic/effects/ReverbUi;->blocksTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
                        move-result v0
                        if-eqz v0, :pass
                        const/4 v0, 0x0
                        return v0
                    """,
                    ExternalLabel("pass", method.getInstruction(0)),
                )
            }
        }
    }
}
