package app.morphe.patches.music.aidj

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val APPLICATION_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/music/application/YouTubeMusicTikTokRoot_Application;"
private const val MUSIC_ACTIVITY_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/music/activities/MusicActivity;"
private const val SETTINGS_ACTIVITY_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/music/settings/SettingsCompatActivity;"
private const val AV_TOGGLE_VIEW_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/music/player/audiovideoswitcher/ui/AudioVideoSwitcherToggleView;"
private const val PREFERENCE_DESCRIPTOR = "Landroidx/preference/Preference;"
private const val SETTINGS_HEADERS_XML = "res/xml/settings_headers.xml"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val APP_NS = "http://schemas.android.com/apk/res-auto"

internal object AiDjMusicActivityOnCreateFingerprint : Fingerprint(
    definingClass = MUSIC_ACTIVITY_DESCRIPTOR,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object AiDjSettingsActivityOnCreateFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY_DESCRIPTOR,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object AiDjMediaSessionMetadataFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/support/v4/media/MediaMetadataCompat;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setMetadata",
        ),
    ),
)

internal object AiDjMediaSessionPlaybackStateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/support/v4/media/session/PlaybackStateCompat;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setPlaybackState",
        ),
    ),
)

internal object AiDjMediaSessionQueueFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setQueue",
        ),
    ),
)

internal object AiDjPrimaryAudioTrackSetVolumeFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/AudioTrack;",
            name = "setVolume",
        ),
    ),
)

internal object AiDjSecondaryAudioTrackSetVolumeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("F"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/AudioTrack;",
            name = "setVolume",
        ),
    ),
)

internal object AiDjMediaPlayerSetVolumeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("F", "F"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/MediaPlayer;",
            name = "setVolume",
        ),
    ),
)

internal object AiDjAvToggleOnFinishInflateFingerprint : Fingerprint(
    definingClass = AV_TOGGLE_VIEW_DESCRIPTOR,
    name = "onFinishInflate",
    returnType = "V",
    parameters = emptyList(),
)

internal object AiDjPreferenceKeyFieldFingerprint : Fingerprint(
    definingClass = PREFERENCE_DESCRIPTOR,
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("Dependency \"", "\" not found for preference \""),
)

internal object AiDjPreferenceTreeClickFingerprint : Fingerprint(
    name = "onPreferenceTreeClick",
    returnType = "Z",
    parameters = listOf(PREFERENCE_DESCRIPTOR),
    filters = listOf(string("onPreferenceStartFragment is not implemented", StringComparisonType.CONTAINS)),
)

@Suppress("unused")
val aiDjSignaturePatch = patch(
    name = "AI DJ - Signature Experience",
    description = "Integrates PatchLab AI DJ (Gemini, ElevenLabs, Deepgram Aura-2, OpenAI TTS & Android Neural voice, " +
        "1-tap LLM presets with fallback & shared key option, BYOK encrypted in Android Keystore, zero-latency prefetch, " +
        "broadcast vocal DSP with silence trimming, race-free dual-bus dB ducking & AudioFocus fallback without pausing playback, " +
        "8-mood console with custom DJ requests and instant stop-voice control). " +
        "Independent and optional; disabled at runtime until configured by the user.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    extendWith(::aiDjExtensionDex)

    execute {
        // 1a. Early process-level initialization in Application.onCreate() so background &
        // lockscreen MediaSession events work even before MusicActivity is opened.
        var appType: String? = APPLICATION_DESCRIPTOR
        var hookedApplicationOnCreate = false
        var depth = 0
        while (appType != null && appType != "Landroid/app/Application;" && depth < 12) {
            val def = classDefByOrNull(appType) ?: break
            val hasOnCreate = def.methods.any {
                it.name == "onCreate" && it.parameters.isEmpty() && it.returnType == "V"
            }
            if (hasOnCreate) {
                val mutableApp = mutableClassDefBy(appType)
                val onCreate = mutableApp.methods.first {
                    it.name == "onCreate" && it.parameters.isEmpty() && it.returnType == "V"
                }
                val superIdx = onCreate.instructions.indexOfFirst { insn ->
                    (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        insn.getReference<MethodReference>()?.name == "onCreate"
                }
                val insertAt = if (superIdx >= 0) superIdx + 1 else 0
                onCreate.addInstructions(
                    insertAt,
                    "invoke-static/range { p0 .. p0 }, $DJ_CORE_DESCRIPTOR->init(Landroid/content/Context;)V",
                )
                hookedApplicationOnCreate = true
                break
            }
            appType = def.superclass
            depth++
        }
        if (!hookedApplicationOnCreate) {
            throw PatchException("Could not locate Application.onCreate() in YouTubeMusicTikTokRoot_Application hierarchy")
        }

        // 1b. Activity initialization & floating DJ capsule attachment.
        listOf(
            AiDjMusicActivityOnCreateFingerprint,
            AiDjSettingsActivityOnCreateFingerprint,
        ).forEach { fp ->
            fp.method.apply {
                val superIdx = indexOfFirstInstructionOrThrow {
                    (opcode == Opcode.INVOKE_SUPER || opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        getReference<MethodReference>()?.name == "onCreate"
                }
                addInstructions(
                    superIdx + 1,
                    "invoke-static/range { p0 .. p0 }, $DJ_CORE_DESCRIPTOR->init(Landroid/content/Context;)V",
                )
            }
        }

        // 2. MediaSession capture + metadata, playback state, and upcoming queue hooks.
        AiDjMediaSessionMetadataFingerprint.let { match ->
            val idx = match.instructionMatches.first().index
            val call = match.method.instructions[idx] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected MediaSession.setMetadata call format")
            val sessionReg = call.registerC
            val metaReg = call.registerD
            match.method.addInstructions(
                idx + 1,
                """
                    invoke-static/range { v$sessionReg .. v$sessionReg }, $DJ_CORE_DESCRIPTOR->onMediaSessionBound(Landroid/media/session/MediaSession;)V
                    invoke-static/range { v$metaReg .. v$metaReg }, $DJ_CORE_DESCRIPTOR->onMetadataChanged(Landroid/media/MediaMetadata;)V
                """.trimIndent(),
            )
        }

        AiDjMediaSessionPlaybackStateFingerprint.let { match ->
            val idx = match.instructionMatches.first().index
            val call = match.method.instructions[idx] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected MediaSession.setPlaybackState call format")
            val sessionReg = call.registerC
            val stateReg = call.registerD
            match.method.addInstructions(
                idx + 1,
                """
                    invoke-static/range { v$sessionReg .. v$sessionReg }, $DJ_CORE_DESCRIPTOR->onMediaSessionBound(Landroid/media/session/MediaSession;)V
                    invoke-static/range { v$stateReg .. v$stateReg }, $DJ_CORE_DESCRIPTOR->onPlaybackStateChanged(Landroid/media/session/PlaybackState;)V
                """.trimIndent(),
            )
        }

        AiDjMediaSessionQueueFingerprint.method.apply {
            val callIndices = instructions.mapIndexedNotNull { i, insn ->
                val ref = insn.getReference<MethodReference>()
                if (ref != null && ref.definingClass == "Landroid/media/session/MediaSession;" && ref.name == "setQueue") {
                    i
                } else {
                    null
                }
            }
            if (callIndices.isEmpty()) throw PatchException("No MediaSession.setQueue call found")
            callIndices.sortedDescending().forEach { idx ->
                val call = instructions[idx] as? FiveRegisterInstruction
                    ?: throw PatchException("Unexpected MediaSession.setQueue call format")
                val sessionReg = call.registerC
                val listReg = call.registerD
                addInstructions(
                    idx + 1,
                    """
                        invoke-static/range { v$sessionReg .. v$sessionReg }, $DJ_CORE_DESCRIPTOR->onMediaSessionBound(Landroid/media/session/MediaSession;)V
                        invoke-static/range { v$listReg .. v$listReg }, $DJ_CORE_DESCRIPTOR->onQueueChanged(Ljava/util/List;)V
                    """.trimIndent(),
                )
            }
        }

        // 3a. Streaming AudioTrack registration + smooth ducking gain hook (DefaultAudioSink / Ltov).
        var playHookCount = 0
        listOf(
            AiDjPrimaryAudioTrackSetVolumeFingerprint,
            AiDjSecondaryAudioTrackSetVolumeFingerprint,
        ).forEach { fp ->
            fp.method.apply {
                val idx = indexOfFirstInstructionOrThrow {
                    val ref = getReference<MethodReference>()
                    ref != null && ref.definingClass == "Landroid/media/AudioTrack;" && ref.name == "setVolume"
                }
                val call = instructions[idx] as? FiveRegisterInstruction
                    ?: throw PatchException("Unexpected AudioTrack.setVolume call format")
                val trackReg = call.registerC
                val volReg = call.registerD
                addInstructions(
                    idx,
                    """
                        invoke-static { v$trackReg, v$volReg }, $DJ_CORE_DESCRIPTOR->onMusicTrackSetVolume(Landroid/media/AudioTrack;F)F
                        move-result v$volReg
                    """.trimIndent(),
                )
            }

            val sinkClass = mutableClassDefBy(fp.classDef.type)
            sinkClass.methods.forEach { m ->
                val playIdxs = m.instructions.mapIndexedNotNull { i, insn ->
                    val ref = insn.getReference<MethodReference>()
                    if (ref != null && ref.definingClass == "Landroid/media/AudioTrack;" && ref.name == "play") i else null
                }
                playIdxs.sortedDescending().forEach { idx ->
                    val call = m.instructions[idx] as? FiveRegisterInstruction ?: return@forEach
                    val trackReg = call.registerC
                    m.addInstructions(
                        idx,
                        "invoke-static/range { v$trackReg .. v$trackReg }, $DJ_CORE_DESCRIPTOR->onMusicTrackPlay(Landroid/media/AudioTrack;)V",
                    )
                    playHookCount++
                }
            }
        }
        if (playHookCount == 0) {
            throw PatchException("Failed to hook any YouTube Music AudioTrack.play() call")
        }

        // 3b. Local MediaPlayer registration + smooth ducking gain hook (Lyqu).
        AiDjMediaPlayerSetVolumeFingerprint.let { fp ->
            fp.method.apply {
                val idx = indexOfFirstInstructionOrThrow {
                    val ref = getReference<MethodReference>()
                    ref != null && ref.definingClass == "Landroid/media/MediaPlayer;" && ref.name == "setVolume"
                }
                val call = instructions[idx] as? FiveRegisterInstruction
                    ?: throw PatchException("Unexpected MediaPlayer.setVolume call format")
                val mpReg = call.registerC
                val leftReg = call.registerD
                val rightReg = call.registerE
                addInstructions(
                    idx,
                    """
                        invoke-static { v$mpReg, v$leftReg }, $DJ_CORE_DESCRIPTOR->onMediaPlayerSetVolume(Landroid/media/MediaPlayer;F)F
                        move-result v$leftReg
                        invoke-static { v$mpReg, v$rightReg }, $DJ_CORE_DESCRIPTOR->onMediaPlayerSetVolume(Landroid/media/MediaPlayer;F)F
                        move-result v$rightReg
                    """.trimIndent(),
                )
            }

            val mpClass = mutableClassDefBy(fp.classDef.type)
            mpClass.methods.forEach { m ->
                val startIdxs = m.instructions.mapIndexedNotNull { i, insn ->
                    val ref = insn.getReference<MethodReference>()
                    if (ref != null && ref.definingClass == "Landroid/media/MediaPlayer;" && ref.name == "start") i else null
                }
                startIdxs.sortedDescending().forEach { idx ->
                    val call = m.instructions[idx] as? FiveRegisterInstruction ?: return@forEach
                    val mpReg = call.registerC
                    m.addInstructions(
                        idx,
                        "invoke-static/range { v$mpReg .. v$mpReg }, $DJ_CORE_DESCRIPTOR->onMediaPlayerStart(Landroid/media/MediaPlayer;)V",
                    )
                }
            }
        }

        // 4. Native player quick-toggle button & discrete status dot next to AudioVideoSwitcherToggleView.
        AiDjAvToggleOnFinishInflateFingerprint.method.apply {
            val retIdx = indexOfFirstInstructionOrThrow { opcode == Opcode.RETURN_VOID }
            addInstructions(
                retIdx,
                "invoke-static/range { p0 .. p0 }, $DJ_UI_DESCRIPTOR->attachNearPlayerToggle(Landroid/view/View;)V",
            )
        }

        // 5. Dedicated "AI DJ — Signature Experience" entry in YouTube Music Settings.
        val prefClass = AiDjPreferenceKeyFieldFingerprint.classDef
        val prefKeyField = AiDjPreferenceKeyFieldFingerprint.method.let { m ->
            val strIdx = m.indexOfFirstStringInstructionOrThrow("\" not found for preference \"")
            m.instructions.drop(strIdx + 1).firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    insn.getReference<FieldReference>()?.takeIf {
                        it.definingClass == PREFERENCE_DESCRIPTOR && it.type == "Ljava/lang/String;"
                    }
                } else {
                    null
                }
            } ?: throw PatchException("Could not resolve Preference key field")
        }
        val prefContextField = prefClass.instanceFields.firstOrNull {
            it.type == "Landroid/content/Context;"
        } ?: throw PatchException("Could not resolve Preference Context field")

        val treeClick = AiDjPreferenceTreeClickFingerprint.method
        treeClick.requireLocalRegisters(2)
        treeClick.addInstructionsWithLabels(
            0,
            """
                if-eqz p1, :patchlab_aidj_continue
                iget-object v0, p1, $PREFERENCE_DESCRIPTOR->${prefKeyField.name}:Ljava/lang/String;
                const-string v1, "patchlab_music_settings"
                invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-nez v1, :patchlab_aidj_open
                const-string v1, "patchlab_ai_dj_settings"
                invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :patchlab_aidj_continue
                :patchlab_aidj_open
                iget-object v0, p1, $PREFERENCE_DESCRIPTOR->${prefContextField.name}:Landroid/content/Context;
                if-eqz v0, :patchlab_aidj_continue
                invoke-static/range { v0 .. v0 }, $DJ_SETTINGS_DIALOG_DESCRIPTOR->show(Landroid/content/Context;)V
                const/4 v0, 0x1
                return v0
                :patchlab_aidj_continue
                nop
            """.trimIndent(),
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            val queries = manifest.elements("queries").firstOrNull()
                ?: manifest.root.appendChild("queries")
            val serviceAction = "android.intent.action.TTS_SERVICE"
            val alreadyDeclared = queries.children("intent").any { intent ->
                intent.children("action").any { it.attribute("android:name") == serviceAction }
            }
            if (!alreadyDeclared) {
                queries.appendChild("intent") {
                    appendChild("action") { setAttribute("android:name", serviceAction) }
                }
            }
        }

        document(SETTINGS_HEADERS_XML).use { xml ->
            val root = xml.documentElement
            val children = (0 until root.childNodes.length).map { root.childNodes.item(it) }.filterIsInstance<Element>()
            val patchLabNode = children.firstOrNull {
                it.getAttributeNS(ANDROID_NS, "key") == "patchlab_music_settings" ||
                    it.getAttribute("android:key") == "patchlab_music_settings"
            }
            if (patchLabNode != null) {
                // Unified single entry: reuse the existing PatchLab header seamlessly!
                patchLabNode.setAttributeNS(ANDROID_NS, "android:title", "PatchLab")
                patchLabNode.setAttributeNS(ANDROID_NS, "android:summary", "AI DJ, sin anuncios, sin Premium y ajustes")
            } else {
                val pref = xml.createElement("Preference")
                pref.setAttributeNS(ANDROID_NS, "android:persistent", "false")
                pref.setAttributeNS(ANDROID_NS, "android:title", "PatchLab AI DJ")
                pref.setAttributeNS(ANDROID_NS, "android:summary", "AI DJ · Mezclas, cerebro y voz")
                pref.setAttributeNS(ANDROID_NS, "android:key", "patchlab_ai_dj_settings")
                pref.setAttributeNS(APP_NS, "app:allowDividerAbove", "false")
                pref.setAttributeNS(APP_NS, "app:allowDividerBelow", "true")
                if (children.isNotEmpty()) {
                    root.insertBefore(pref, children.first())
                } else {
                    root.appendChild(pref)
                }
            }
        }
    }
}
