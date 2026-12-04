package app.morphe.patches.music.layout.miniplayer.m3navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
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

private const val FORMAT_STREAM_MODEL_TYPE =
    "Lcom/google/android/libraries/youtube/innertube/model/media/FormatStreamModel;"

private const val MEDIA_CODEC_TYPE = "Landroid/media/MediaCodec;"
private const val MEDIA_FORMAT_TYPE = "Landroid/media/MediaFormat;"
private const val AUDIO_TRACK_TYPE = "Landroid/media/AudioTrack;"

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

// 4. ExoPlayer software Opus / DecoderAudioRenderer classes
private object LibopusRendererMarkerFingerprint : Fingerprint(
    filters = listOf(
        string("LibopusAudioRenderer")
    )
)

private object DecoderAudioRendererMarkerFingerprint : Fingerprint(
    filters = listOf(
        string("DecoderAudioRenderer")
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

    finalize {
        // Attach player UI controller
        MusicPlayerAttachFingerprint.let {
            it.clearMatch()
            it.method.apply {
                val findViewByIdIndex = it.instructionMatches[1].index
                val parentViewRegister = getInstruction<FiveRegisterInstruction>(findViewByIdIndex).registerC

                addInstruction(
                    findViewByIdIndex,
                    "invoke-static/range { v$parentViewRegister .. v$parentViewRegister }, " +
                        "$AUDIO_STREAM_INFO_CLASS->onAttach(Landroid/view/View;)V"
                )
            }
        }

        val hookedMethods = HashSet<String>()
        var streamHooksInstalled = 0

        // Hook 1: Active FormatStreamModel inside QoE / Stats-for-Nerds "afmt" methods
        streamHooksInstalled += hookActiveFormatStreamModels(hookedMethods)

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

private fun hookActiveFormatStreamModels(hookedMethods: MutableSet<String>): Int {
    var count = 0
    ActiveAudioFormatAfmtFingerprint.clearMatch()
    val matches = runCatching { ActiveAudioFormatAfmtFingerprint.matchAll() }.getOrElse { emptyList() }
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
        val paramIndex = method.parameterTypes.indexOfFirst { it.toString() == FORMAT_STREAM_MODEL_TYPE }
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
                if (ref.returnType != FORMAT_STREAM_MODEL_TYPE) continue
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
    val formatClassMatches = runCatching { ExoFormatToStringFingerprint.matchAll() }.getOrElse { emptyList() }
    val exoFormatTypes = formatClassMatches
        .map { it.originalClassDef.type }
        .filterNot(::isOwnExtension)
        .distinct()
    if (exoFormatTypes.isEmpty()) return 0

    var count = 0

    // Site 2A: MediaCodecAudioRenderer.getMediaFormat(Format, ...) -> MediaFormat
    AudioMediaFormatBuilderFingerprint.clearMatch()
    val builderMatches = runCatching { AudioMediaFormatBuilderFingerprint.matchAll() }.getOrElse { emptyList() }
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

    // Site 2B: LibopusAudioRenderer / DecoderAudioRenderer decoder creation taking (Format, ...) -> Decoder
    val rendererClasses = LinkedHashSet<String>()
    for (markerFp in listOf(LibopusRendererMarkerFingerprint, DecoderAudioRendererMarkerFingerprint)) {
        markerFp.clearMatch()
        runCatching { markerFp.matchAll() }.getOrElse { emptyList() }.forEach { m ->
            if (!isOwnExtension(m.originalClassDef.type)) {
                rendererClasses.add(m.originalClassDef.type)
            }
        }
    }

    for (rendererType in rendererClasses) {
        val candidateFp = Fingerprint(
            definingClass = rendererType,
            custom = { method, _ ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    !AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
                    !AccessFlags.NATIVE.isSet(method.accessFlags) &&
                    method.name != "<init>" &&
                    method.returnType.startsWith("L") &&
                    method.parameterTypes.size in 1..2 &&
                    method.parameterTypes.firstOrNull()?.toString() in exoFormatTypes
            }
        )
        val matches = runCatching { candidateFp.matchAll() }.getOrElse { emptyList() }
        for (match in matches) {
            val method = match.method
            if (method.implementation == null) continue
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
    val matches = runCatching { MediaCodecConfigureCallFingerprint.matchAll() }.getOrElse { emptyList() }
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
    val matches = runCatching { AudioTrackPlayCallFingerprint.matchAll() }.getOrElse { emptyList() }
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
