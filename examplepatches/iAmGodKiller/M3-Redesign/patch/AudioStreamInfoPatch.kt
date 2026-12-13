package app.morphe.patches.music.layout.miniplayer.m3navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addPatchInterface
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AUDIO_STREAM_INFO_CLASS =
    "Lapp/morphe/extension/music/patches/miniplayer/AudioStreamInfoFilter;"
private const val FORMAT_STREAM_BRIDGE_INTERFACE =
    "Lapp/morphe/extension/music/patches/miniplayer/AudioStreamInfoFilter\$FormatStreamBridge;"

private const val FORMAT_STREAM_MODEL_TYPE =
    "Lcom/google/android/libraries/youtube/innertube/model/media/FormatStreamModel;"

private const val MEDIA_CODEC_TYPE = "Landroid/media/MediaCodec;"
private const val MEDIA_FORMAT_TYPE = "Landroid/media/MediaFormat;"
private const val AUDIO_TRACK_TYPE = "Landroid/media/AudioTrack;"

// 0a. Exact FormatStreamModel constructor (matched via matchAll() since FormatStreamModel has multiple <init> overloads)
private object FormatStreamModelConstructorFingerprint : Fingerprint(
    definingClass = FORMAT_STREAM_MODEL_TYPE,
    name = "<init>"
)

// 0b. R8-immune fallback for FormatStreamModel via its invariant toString() label
private object FormatStreamModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("FormatStreamModel")
    )
)

// 1. Active FormatStreamModel via QoE / Stats-for-Nerds "afmt" methods
private object ActiveAudioFormatAfmtFingerprint : Fingerprint(
    filters = listOf(
        string("afmt")
    )
)

// 2. ExoPlayer / Media3 Format class discovered via invariant Format.toString() literals
private object ExoFormatToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("Format("),
        string("], [")
    )
)

// 3. ExoPlayer MediaCodecAudioRenderer.getMediaFormat(Format, ...) -> MediaFormat
private object AudioMediaFormatBuilderFingerprint : Fingerprint(
    returnType = MEDIA_FORMAT_TYPE,
    filters = listOf(
        string("sample-rate")
    )
)

// 4. ExoPlayer software Opus renderer class
private object LibopusRendererMarkerFingerprint : Fingerprint(
    filters = listOf(
        string("LibopusAudioRenderer")
    )
)

// 5. Android SDK MediaCodec.configure(MediaFormat, Surface, MediaCrypto, int)
private object MediaCodecConfigureCallFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            smali = "Landroid/media/MediaCodec;->configure(Landroid/media/MediaFormat;Landroid/view/Surface;Landroid/media/MediaCrypto;I)V"
        )
    )
)

// 6. Android SDK AudioTrack.play()
private object AudioTrackPlayCallFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            smali = "Landroid/media/AudioTrack;->play()V"
        )
    )
)

@Suppress("unused")
val audioStreamInfoPatch = patch(
    name = "Audio stream info",
    description = "Shows the active audio stream's actual codec, bitrate, and sample rate as a subtle line below the song title in the YouTube Music player screen.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC_ANY)
    extendWith("extensions/m3navigation.mpe")

    execute {
        val separatorEntriesArray = "morphe_music_audio_info_separator_entries"
        val separatorValuesArray = "morphe_music_audio_info_separator_entry_values"
        registerMusicStringArrays(
            entriesName = separatorEntriesArray,
            entries = listOf(
                "Middle dot ( · )",
                "Vertical bar ( | )",
                "Bullet ( • )",
                "Slash ( / )",
                "Double space"
            ),
            valuesName = separatorValuesArray,
            values = listOf("DOT", "PIPE", "BULLET", "SLASH", "SPACE")
        )

        registerMusicAddonScreen(
            targetScreenKey = "morphe_player_screen",
            screenKey = "morphe_music_audio_stream_info_screen",
            title = "Audio stream info",
            summary = "Show live audio codec, bitrate, sample rate, and channels below the song title"
        ) {
            appendMusicCategory("morphe_music_audio_cat_general", "General") {
                appendMusicSwitch(
                    key = "morphe_music_audio_stream_info_enabled",
                    title = "Enable audio stream info",
                    summary = "Display the active audio stream details in the expanded Now Playing screen"
                )
            }

            appendMusicCategory("morphe_music_audio_cat_details", "Stream Details") {
                appendMusicSwitch(
                    key = "morphe_music_audio_info_show_codec",
                    title = "Show codec",
                    summary = "Include the active audio codec name (such as Opus or AAC)"
                )
                appendMusicSwitch(
                    key = "morphe_music_audio_info_show_bitrate",
                    title = "Show bitrate",
                    summary = "Include the active audio stream bitrate in kbps"
                )
                appendMusicSwitch(
                    key = "morphe_music_audio_info_show_sample_rate",
                    title = "Show sample rate",
                    summary = "Include the active audio sample rate in kHz"
                )
                appendMusicSwitch(
                    key = "morphe_music_audio_info_show_channels",
                    title = "Show channels",
                    summary = "Include the audio channel layout (such as 5.1 or Stereo)"
                )
                appendMusicSwitch(
                    key = "morphe_music_audio_info_show_stereo",
                    title = "Show Stereo label for 2-channel audio",
                    summary = "Explicitly display Stereo on standard 2-channel tracks"
                )
            }

            appendMusicCategory("morphe_music_audio_cat_appearance", "Formatting & Appearance") {
                appendMusicList(
                    key = "morphe_music_audio_info_separator",
                    title = "Item separator",
                    entriesArray = separatorEntriesArray,
                    entryValuesArray = separatorValuesArray
                )
                appendMusicSwitch(
                    key = "morphe_music_audio_info_uppercase",
                    title = "Uppercase text",
                    summary = "Render the audio stream info line in all uppercase letters"
                )
                appendMusicSeekBar(
                    key = "morphe_music_audio_info_text_size_sp",
                    title = "Text size",
                    summary = "Font size of the audio stream info label"
                )
                appendMusicSeekBar(
                    key = "morphe_music_audio_info_opacity_pct",
                    title = "Text opacity",
                    summary = "Opacity of the audio stream info label"
                )
                appendMusicSeekBar(
                    key = "morphe_music_audio_info_top_margin_dp",
                    title = "Top spacing",
                    summary = "Vertical spacing between the artist line and the audio stream info label"
                )
            }

            appendMusicCategory("morphe_music_audio_cat_reset", "Reset") {
                appendMusicResetPreference(
                    key = "morphe_music_audio_info_reset",
                    title = "Reset audio stream info settings",
                    summary = "Restore all Audio stream info options to their default values"
                )
            }
        }
    }

    finalize {
        hookMusicPreferenceFragmentIfNeeded()

        // Attach player UI controller
        hookMusicPlayerAttach(AUDIO_STREAM_INFO_CLASS, "onAttach")

        // Expose FormatStreamModel's wrapped protobuf bytes via a direct patch_ interface method
        val resolvedFormatStreamType = attachFormatStreamProtoBridge()

        val hookedMethods = HashSet<String>()
        var streamHooksInstalled = 0

        // Hook 1: Active FormatStreamModel inside QoE / Stats-for-Nerds "afmt" methods
        if (resolvedFormatStreamType != null) {
            streamHooksInstalled += hookActiveFormatStreamModels(hookedMethods, resolvedFormatStreamType)
        }

        // Hook 2: Active ExoPlayer / Media3 audio Format at MediaCodecAudioRenderer & LibopusAudioRenderer
        streamHooksInstalled += hookExoAudioFormatDecoders(hookedMethods)

        // Hook 3: Android SDK MediaCodec.configure(MediaFormat, ...)
        streamHooksInstalled += hookMediaCodecConfigureCalls(hookedMethods)

        // Hook 4: Android SDK AudioTrack.play()
        streamHooksInstalled += hookAudioTrackPlayCalls(hookedMethods)

        if (streamHooksInstalled == 0) {
            throw PatchException("Audio stream info: failed to hook any active audio stream source")
        }
    }
}

private fun attachFormatStreamProtoBridge(): String? {
    // Tier 1: Exact FormatStreamModel class (matchAll() handles multiple <init> overloads cleanly).
    FormatStreamModelConstructorFingerprint.clearMatch()
    var modelMatch = runCatching { FormatStreamModelConstructorFingerprint.matchAll() }
        .getOrElse { emptyList() }
        .firstOrNull { !isOwnExtension(it.originalClassDef.type) }

    // Tier 2: R8-immune FormatStreamModel.toString() containing "FormatStreamModel".
    if (modelMatch == null) {
        FormatStreamModelToStringFingerprint.clearMatch()
        modelMatch = runCatching { FormatStreamModelToStringFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .firstOrNull { cand ->
                !isOwnExtension(cand.originalClassDef.type) &&
                    findWrappedProtoFieldAndToByteArray(cand.originalClassDef) != null
            }
    }

    // Tier 3: Discover Parcelable+Proto FormatStreamModel type directly from QoE "afmt" methods.
    if (modelMatch == null) {
        val candidateType = discoverFormatStreamTypeFromAfmt()
        if (candidateType != null) {
            modelMatch = runCatching {
                Fingerprint(definingClass = candidateType, name = "<init>").matchAll()
            }.getOrElse { emptyList() }.firstOrNull()
        }
    }

    val resolvedMatch = modelMatch ?: return null
    val modelClass = resolvedMatch.classDef
    val protoAccessor = findWrappedProtoFieldAndToByteArray(modelClass) ?: return null

    if (!modelClass.interfaces.contains(FORMAT_STREAM_BRIDGE_INTERFACE)) {
        val (protoField, toByteArrayMethod) = protoAccessor
        modelClass.addPatchInterface(
            FORMAT_STREAM_BRIDGE_INTERFACE,
            "patch_audioStreamInfoGetProtoBytes",
            """
                iget-object v0, p0, $protoField
                if-eqz v0, :null_ret
                invoke-virtual { v0 }, $toByteArrayMethod
                move-result-object v0
                return-object v0
                :null_ret
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
    return modelClass.type
}

private fun discoverFormatStreamTypeFromAfmt(): String? {
    ActiveAudioFormatAfmtFingerprint.clearMatch()
    val matches = runCatching { ActiveAudioFormatAfmtFingerprint.matchAll() }
        .getOrElse { emptyList() }
    val checkedTypes = HashSet<String>()
    for (match in matches) {
        val method = match.originalMethod
        if (isOwnExtension(method.definingClass)) continue
        val candidateTypes = ArrayList<String>()
        method.parameterTypes.forEach { candidateTypes.add(it.toString()) }
        method.implementation?.instructions?.forEach { insn ->
            insn.methodRef()?.returnType?.let(candidateTypes::add)
        }
        for (type in candidateTypes) {
            if (!type.startsWith("L") || isFrameworkType(type) || isOwnExtension(type)) continue
            if (!checkedTypes.add(type)) continue
            val def = runCatching { classDefBy(type) }.getOrNull() ?: continue
            if (!def.interfaces.contains("Landroid/os/Parcelable;")) continue
            if (findWrappedProtoFieldAndToByteArray(def) != null) {
                return type
            }
        }
    }
    return null
}

private fun findWrappedProtoFieldAndToByteArray(modelClass: ClassDef): Pair<Field, Method>? {
    var current: ClassDef? = modelClass
    var hops = 0
    while (current != null && hops < 6) {
        for (field in current.instanceFields) {
            if (AccessFlags.STATIC.isSet(field.accessFlags)) continue
            if (hops > 0 && AccessFlags.PRIVATE.isSet(field.accessFlags)) continue
            val fieldType = field.type
            if (!fieldType.startsWith("L") || fieldType == "Ljava/lang/String;" || isFrameworkType(fieldType)) {
                continue
            }
            val toByteArray = findToByteArrayMethod(fieldType)
            if (toByteArray != null) {
                return field to toByteArray
            }
        }
        val sup = current.superclass ?: break
        if (isFrameworkType(sup)) break
        current = runCatching { classDefBy(sup) }.getOrNull()
        hops++
    }
    return null
}

private fun findToByteArrayMethod(type: String): Method? {
    var current: String? = type
    var hops = 0
    while (current != null && hops < 10) {
        if (isFrameworkType(current)) return null
        val def = runCatching { classDefBy(current) }.getOrNull() ?: return null
        val method = def.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                !AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                m.name == "toByteArray" &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "[B"
        }
        if (method != null) return method
        current = def.superclass
        hops++
    }
    return null
}

private fun hookActiveFormatStreamModels(
    hookedMethods: MutableSet<String>,
    formatStreamModelType: String
): Int {
    var count = 0
    ActiveAudioFormatAfmtFingerprint.clearMatch()
    val matches = runCatching { ActiveAudioFormatAfmtFingerprint.matchAll() }
        .getOrElse { emptyList() }
    for (match in matches) {
        val method = match.method
        if (isOwnExtension(method.definingClass)) continue
        val key = "afmt:${methodKey(method)}"
        if (!hookedMethods.add(key)) continue

        val impl = method.implementation ?: continue
        val code = impl.instructions.toList()
        val jumpTargets = jumpTargetsOf(code)
        var methodHooked = false

        // Case A: Method directly receives FormatStreamModel as a parameter
        val paramIndex = method.parameterTypes.indexOfFirst { it.toString() == formatStreamModelType }
        if (paramIndex >= 0 && method.name != "<init>") {
            val pReg = parameterSlot(method, paramIndex)
            method.addInstruction(
                0,
                "invoke-static/range { p$pReg .. p$pReg }, " +
                    "$AUDIO_STREAM_INFO_CLASS->onActiveFormatStreamModel(Ljava/lang/Object;)V"
            )
            methodHooked = true
        }

        // Case B: Method fetches active FormatStreamModel via an invoke returning FormatStreamModel
        if (!methodHooked) {
            val insertPoints = ArrayList<Pair<Int, Int>>()
            for (i in 0 until code.size - 1) {
                val ref = code[i].methodRef() ?: continue
                if (ref.returnType != formatStreamModelType) continue
                val moveInsn = code[i + 1]
                if (moveInsn.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                val hookAt = i + 2
                if (hookAt in jumpTargets) continue
                val resultReg = (moveInsn as OneRegisterInstruction).registerA
                insertPoints.add(hookAt to resultReg)
            }
            for ((hookAt, resultReg) in insertPoints.asReversed()) {
                method.addInstruction(
                    hookAt,
                    "invoke-static/range { v$resultReg .. v$resultReg }, " +
                        "$AUDIO_STREAM_INFO_CLASS->onActiveFormatStreamModel(Ljava/lang/Object;)V"
                )
                methodHooked = true
            }
        }

        if (methodHooked) count++
    }
    return count
}

private fun hookExoAudioFormatDecoders(hookedMethods: MutableSet<String>): Int {
    ExoFormatToStringFingerprint.clearMatch()
    val formatClassMatches = runCatching { ExoFormatToStringFingerprint.matchAll() }
        .getOrElse { emptyList() }
    val exoFormatTypes = formatClassMatches
        .map { it.originalClassDef.type }
        .filterNot(::isOwnExtension)
        .distinct()
    if (exoFormatTypes.isEmpty()) return 0

    var count = 0

    // Site 2A: MediaCodecAudioRenderer.getMediaFormat(Format, ...) -> MediaFormat
    AudioMediaFormatBuilderFingerprint.clearMatch()
    val builderMatches = runCatching { AudioMediaFormatBuilderFingerprint.matchAll() }
        .getOrElse { emptyList() }
    for (match in builderMatches) {
        val method = match.method
        if (isOwnExtension(method.definingClass) || method.implementation == null || method.name == "<init>") continue
        val paramIndex = method.parameterTypes.indexOfFirst { it.toString() in exoFormatTypes }
        if (paramIndex < 0) continue
        val key = "exo:${methodKey(method)}"
        if (!hookedMethods.add(key)) continue

        val pReg = parameterSlot(method, paramIndex)
        method.addInstruction(
            0,
            "invoke-static/range { p$pReg .. p$pReg }, " +
                "$AUDIO_STREAM_INFO_CLASS->onExoAudioFormat(Ljava/lang/Object;)V"
        )
        count++
    }

    // Site 2B: LibopusAudioRenderer decoder creation taking (Format, ...) -> Decoder
    LibopusRendererMarkerFingerprint.clearMatch()
    val rendererMatches = try {
        LibopusRendererMarkerFingerprint.matchAll()
    } catch (_: PatchException) {
        emptyList()
    }
    val visitedRendererClasses = HashSet<String>()

    for (rendererMatch in rendererMatches) {
        val rendererType = rendererMatch.originalClassDef.type
        if (isOwnExtension(rendererType) || !visitedRendererClasses.add(rendererType)) continue
        for (method in rendererMatch.classDef.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags) ||
                AccessFlags.ABSTRACT.isSet(method.accessFlags) ||
                AccessFlags.NATIVE.isSet(method.accessFlags) ||
                method.name == "<init>" ||
                method.implementation == null ||
                !method.returnType.startsWith("L") ||
                method.parameterTypes.size !in 1..2 ||
                method.parameterTypes.firstOrNull()?.toString() !in exoFormatTypes
            ) continue
            val key = "exo:${methodKey(method)}"
            if (!hookedMethods.add(key)) continue
            val pReg = parameterSlot(method, 0)
            method.addInstruction(
                0,
                "invoke-static/range { p$pReg .. p$pReg }, " +
                    "$AUDIO_STREAM_INFO_CLASS->onExoAudioFormat(Ljava/lang/Object;)V"
            )
            count++
        }
    }

    return count
}

private fun hookMediaCodecConfigureCalls(hookedMethods: MutableSet<String>): Int {
    var count = 0
    MediaCodecConfigureCallFingerprint.clearMatch()
    val matches = runCatching { MediaCodecConfigureCallFingerprint.matchAll() }
        .getOrElse { emptyList() }
    for (match in matches) {
        val method = match.method
        if (isOwnExtension(method.definingClass)) continue
        val key = "mc:${methodKey(method)}"
        if (!hookedMethods.add(key)) continue

        val code = method.implementation?.instructions?.toList() ?: continue
        val callSites = ArrayList<Pair<Int, Int>>()
        for (i in code.indices) {
            val insn = code[i]
            val ref = insn.methodRef() ?: continue
            if (ref.definingClass != MEDIA_CODEC_TYPE || ref.name != "configure") continue
            if (ref.parameterTypes.size != 4 || ref.parameterTypes[0].toString() != MEDIA_FORMAT_TYPE) continue
            val formatReg = when (insn) {
                is FiveRegisterInstruction -> insn.registerD
                is RegisterRangeInstruction -> insn.startRegister + 1
                else -> -1
            }
            if (formatReg >= 0) {
                callSites.add(i to formatReg)
            }
        }
        for ((idx, formatReg) in callSites.asReversed()) {
            method.addInstruction(
                idx,
                "invoke-static/range { v$formatReg .. v$formatReg }, " +
                    "$AUDIO_STREAM_INFO_CLASS->onMediaCodecConfigure(Landroid/media/MediaFormat;)V"
            )
        }
        if (callSites.isNotEmpty()) count++
    }
    return count
}

private fun hookAudioTrackPlayCalls(hookedMethods: MutableSet<String>): Int {
    var count = 0
    AudioTrackPlayCallFingerprint.clearMatch()
    val matches = runCatching { AudioTrackPlayCallFingerprint.matchAll() }
        .getOrElse { emptyList() }
    for (match in matches) {
        val method = match.method
        if (isOwnExtension(method.definingClass)) continue
        val key = "at:${methodKey(method)}"
        if (!hookedMethods.add(key)) continue

        val code = method.implementation?.instructions?.toList() ?: continue
        val callSites = ArrayList<Pair<Int, Int>>()
        for (i in code.indices) {
            val insn = code[i]
            val ref = insn.methodRef() ?: continue
            if (ref.definingClass != AUDIO_TRACK_TYPE || ref.name != "play") continue
            if (ref.parameterTypes.isNotEmpty() || ref.returnType != "V") continue
            val trackReg = when (insn) {
                is FiveRegisterInstruction -> insn.registerC
                is RegisterRangeInstruction -> insn.startRegister
                else -> -1
            }
            if (trackReg >= 0) {
                callSites.add(i to trackReg)
            }
        }
        for ((idx, trackReg) in callSites.asReversed()) {
            method.addInstruction(
                idx,
                "invoke-static/range { v$trackReg .. v$trackReg }, " +
                    "$AUDIO_STREAM_INFO_CLASS->onAudioTrackPlay(Landroid/media/AudioTrack;)V"
            )
        }
        if (callSites.isNotEmpty()) count++
    }
    return count
}

private fun parameterSlot(method: Method, paramIndex: Int): Int {
    var slot = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    for (i in 0 until paramIndex) {
        val type = method.parameterTypes[i].toString()
        slot += if (type == "J" || type == "D") 2 else 1
    }
    return slot
}

private fun isOwnExtension(definingClass: String): Boolean =
    definingClass.startsWith("Lapp/morphe/extension/")

private fun methodKey(method: Method): String =
    "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"

private fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun jumpTargetsOf(code: List<Instruction>): Set<Int> {
    val address = IntArray(code.size + 1)
    code.forEachIndexed { idx, insn -> address[idx + 1] = address[idx] + insn.codeUnits }
    val indexByAddr = (0 until code.size).associateBy { address[it] }
    val targets = HashSet<Int>()
    code.forEachIndexed { idx, insn ->
        if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
            val payloadIdx = indexByAddr[address[idx] + (insn as OffsetInstruction).codeOffset]
            val payload = payloadIdx?.let { code[it] } as? SwitchPayload
            payload?.switchElements?.forEach { elem ->
                indexByAddr[address[idx] + elem.offset]?.let(targets::add)
            }
        } else if (insn is OffsetInstruction) {
            indexByAddr[address[idx] + insn.codeOffset]?.let(targets::add)
        }
    }
    return targets
}
