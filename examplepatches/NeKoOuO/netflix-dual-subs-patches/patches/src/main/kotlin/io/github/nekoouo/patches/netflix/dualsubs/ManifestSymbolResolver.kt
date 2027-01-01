/*
 * [INPUT]: 工作階段與 hydration 指令
 * [OUTPUT]: 播放清單、Playgraph 與字幕層符號表
 * [POS]: 解析 NetflixBridge 所需的內部名稱
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.patches.netflix.dualsubs

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Resolves playback session, manifest cache, hydration client, and track-ID symbols
 * from kXQ and its collaborators with strict fail-fast structural checks.
 */
internal object ManifestSymbolResolver {

    private const val HYDRATION_CTOR_DESC =
        "(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V"
    private const val AUDIO_TRACK_NULL_LOG =
        "SPY-41339: currentTrack is null in upgradeManifestIfRequired::getAudioTrackId"

    fun resolve(context: BytecodePatchContext): Map<String, String> {
        val kXqClass = context.findUniqueClassByStrings(AUDIO_TRACK_NULL_LOG, "requiredVideoTrackId=")
        val kXqUpgradeMethod = kXqClass.methods.singleOrNull { m ->
            m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "J" &&
                m.returnType == "V" &&
                m.containsString("requiredVideoTrackId=")
        } ?: throw PatchException("Failed to locate kXQ manifest hydration method c(long)")

        val kXqGetPlayableIdMethod = kXqClass.methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType == "J" &&
                m.callsMethod { ref ->
                    ref.definingClass == "Ljava/util/concurrent/atomic/AtomicLong;" && ref.name == "get"
                } &&
                m.instructionsList().size <= 6
        } ?: throw PatchException("Failed to locate kXQ playableId getter D()J")

        val kXqGetPositionMsMethod = kXqClass.methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType == "J" &&
                m.instructionsList().any { insn ->
                    (insn as? ReferenceInstruction)?.reference?.let { ref ->
                        ref is MethodReference &&
                            ref.definingClass == "Lcom/netflix/mediaclient/servicemgr/api/player/playlist/PlaylistTimestamp;"
                    } == true
                }
        } ?: throw PatchException("Failed to locate kXQ positionMs getter G()J")

        val upgradeInsns = kXqUpgradeMethod.instructionsOrThrow()

        // ManifestOptions factory: a(long) -> C24570kXx ("ManifestOptions(preferNonDrm=")
        val optionsFactoryRef = upgradeInsns.firstMethodRef { ref ->
            ref.definingClass == kXqClass.type &&
                ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString() == "J" &&
                ref.returnType.startsWith("L")
        } ?: throw PatchException("Failed to locate ManifestOptions factory method a(long) in kXQ.c")

        val optionsClass = context.classDefByOrNull(optionsFactoryRef.returnType)
            ?: throw PatchException("ManifestOptions class missing: ${optionsFactoryRef.returnType}")
        if (!optionsClass.containsAnyString("ManifestOptions(preferNonDrm=")) {
            throw PatchException("ManifestOptions verification failed on ${optionsClass.type}")
        }
        val optionsMapField = optionsClass.instanceFields.singleOrNull { f ->
            f.type == "Ljava/util/LinkedHashMap;"
        } ?: throw PatchException("Failed to locate LinkedHashMap field on ${optionsClass.type}")

        // HydrationRequest class constructed with HYDRATION_CTOR_DESC inside kXQ.c(long)
        val hydrationCtorRef = upgradeInsns.firstMethodRef { ref ->
            ref.name == "<init>" && ref.descriptorSignature() == HYDRATION_CTOR_DESC
        } ?: throw PatchException("Failed to locate hydration request constructor in kXQ.c")
        val hydrationReqClassType = hydrationCtorRef.definingClass
        if (context.classDefByOrNull(hydrationReqClassType) == null) {
            throw PatchException("Hydration request class missing: $hydrationReqClassType")
        }

        // ManifestClient.e(List, callback, options, Z)V
        val clientCallIndex = upgradeInsns.indexOfFirst { insn ->
            (insn as? ReferenceInstruction)?.reference?.let { ref ->
                ref is MethodReference &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.size == 4 &&
                    ref.parameterTypes[0].toString() == "Ljava/util/List;" &&
                    ref.parameterTypes[2].toString() == optionsClass.type &&
                    ref.parameterTypes[3].toString() == "Z"
            } == true
        }
        if (clientCallIndex < 0) {
            throw PatchException("Failed to locate ManifestClient.e(List, callback, options, Z) call in kXQ.c")
        }
        val clientCallRef = (upgradeInsns[clientCallIndex] as ReferenceInstruction).reference as MethodReference
        val callbackIfaceType = clientCallRef.parameterTypes[1].toString()
        val callbackIfaceClass = context.classDefByOrNull(callbackIfaceType)
            ?: throw PatchException("ManifestClient callback interface missing: $callbackIfaceType")

        val manifestClientFieldRef = upgradeInsns.findBackwardsFieldRef(clientCallIndex, 28) { ref ->
            ref.type == clientCallRef.definingClass && context.isSameOrSuperclass(kXqClass, ref.definingClass)
        } ?: upgradeInsns.firstFieldRef { ref ->
            ref.type == clientCallRef.definingClass && context.isSameOrSuperclass(kXqClass, ref.definingClass)
        } ?: throw PatchException("Failed to locate ManifestClient field (am) in kXQ.c")

        val cbSuccessMethod = callbackIfaceClass.methods.singleOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 3 &&
                m.parameterTypes[0].toString() == "J" &&
                m.parameterTypes[1].toString().startsWith("L") &&
                m.parameterTypes[2].toString() == "Z"
        } ?: throw PatchException("Failed to locate callback success method on $callbackIfaceType")
        val manifestIfaceType = cbSuccessMethod.parameterTypes[1].toString()

        val cbErrorMethod = callbackIfaceClass.methods.singleOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == "J" &&
                m.parameterTypes[1].toString() == "Lcom/netflix/mediaclient/android/app/Status;"
        } ?: throw PatchException("Failed to locate callback error method on $callbackIfaceType")

        // ManifestCache field & get(long) -> kJN
        val cacheGetIndex = upgradeInsns.indexOfFirst { insn ->
            (insn as? ReferenceInstruction)?.reference?.let { ref ->
                ref is MethodReference &&
                    ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == "J" &&
                    ref.returnType == manifestIfaceType
            } == true
        }
        if (cacheGetIndex < 0) {
            throw PatchException("Failed to locate ManifestCache.b(long) returning $manifestIfaceType in kXQ.c")
        }
        val cacheGetRef = (upgradeInsns[cacheGetIndex] as ReferenceInstruction).reference as MethodReference
        val manifestCacheFieldRef = upgradeInsns.findBackwardsFieldRef(cacheGetIndex) { ref ->
            ref.type == cacheGetRef.definingClass && context.isSameOrSuperclass(kXqClass, ref.definingClass)
        } ?: throw PatchException("Failed to locate ManifestCache field (D) in kXQ.c")

        // Manifest interface getters verified against concrete implementation (C24258kJy)
        val manifestIfaceClass = context.classDefByOrNull(manifestIfaceType)
            ?: throw PatchException("Manifest interface class missing: $manifestIfaceType")
        val manifestImplClass = context.findUniqueManifestImpl(manifestIfaceType)
        val manifestGetTextTracks = manifestImplClass.findMethodReadingField("timedTextTracks", "Ljava/util/ArrayList;")
            ?: throw PatchException("Failed to locate timedTextTracks getter on ${manifestImplClass.type}")
        val manifestGetPbcId = manifestImplClass.findMethodReadingField("playbackContextId", "Ljava/lang/String;")
            ?: throw PatchException("Failed to locate playbackContextId getter on ${manifestImplClass.type}")
        val manifestGetVersion = manifestImplClass.findMethodReadingField("version", "Ljava/lang/String;")
            ?: throw PatchException("Failed to locate version getter on ${manifestImplClass.type}")

        listOf(manifestGetTextTracks, manifestGetPbcId, manifestGetVersion).forEach { implM ->
            if (manifestIfaceClass.methods.none { it.name == implM.name && it.returnType == implM.returnType && it.parameterTypes.isEmpty() }) {
                throw PatchException("Method ${implM.name}()${implM.returnType} not declared on interface $manifestIfaceType")
            }
        }

        // Strict fail-fast anchors for required audio/video track-ID helpers used by hydrateTrack
        val audioPair = resolveCurrentAudioTrackPairStrict(context, kXqClass, upgradeInsns)
        val v3AudioRef = resolveV3AudioTrackMethodStrict(context, kXqClass, upgradeInsns)
        val videoTrackMapFieldRef = resolveVideoTrackMapFieldStrict(context, kXqClass, upgradeInsns)

        return linkedMapOf(
            "sessionGetPlayableIdMethod" to kXqGetPlayableIdMethod.name,
            "sessionGetPositionMsMethod" to kXqGetPositionMsMethod.name,
            "sessionManifestCacheField" to manifestCacheFieldRef.name,
            "manifestCacheGetMethod" to cacheGetRef.name,
            "sessionManifestOptionsFactoryMethod" to optionsFactoryRef.name,
            "manifestOptionsMapField" to optionsMapField.name,
            "hydrationRequestClass" to descriptorToJavaName(hydrationReqClassType),
            "sessionManifestClientField" to manifestClientFieldRef.name,
            "manifestClientMethod" to clientCallRef.name,
            "manifestClientCallbackInterface" to descriptorToJavaName(callbackIfaceType),
            "callbackSuccessMethod" to cbSuccessMethod.name,
            "callbackErrorMethod" to cbErrorMethod.name,
            "manifestGetTextTracksMethod" to manifestGetTextTracks.name,
            "manifestGetPbcIdMethod" to manifestGetPbcId.name,
            "manifestGetVersionMethod" to manifestGetVersion.name,
            "sessionGetAudioTrackIdV3Method" to v3AudioRef.name,
            "sessionGetCurrentAudioTrackMethod" to audioPair.first,
            "audioTrackIdField" to audioPair.second,
            "sessionVideoTrackMapField" to videoTrackMapFieldRef.name
        ) + resolveVideoFallback(context, kXqClass, upgradeInsns) + resolvePlaygraph(context)
    }

    // Pin the second session implementation and its native options contract to build 74920.
    private fun resolvePlaygraph(context: BytecodePatchContext): Map<String, String> {
        fun owner(name: String) = context.classDefByOrNull("Lo/$name;")
            ?: throw PatchException("Missing Netflix type $name")
        fun field(type: String, name: String, descriptor: String): String =
            owner(type).instanceFields.singleOrNull { it.name == name && it.type == descriptor }?.name
                ?: throw PatchException("Missing $type.$name: $descriptor")
        fun method(type: String, name: String, signature: String): String =
            owner(type).methods.singleOrNull { it.name == name && it.descriptorSignature() == signature }?.name
                ?: throw PatchException("Missing $type.$name$signature")

        method("kXx", "<init>", "(ZZLjava/lang/String;Lo/kaC;Ljava/lang/String;ZZLjava/lang/String;" +
            "ZLjava/lang/String;Lcom/netflix/mediaclient/servicemgr/PlaybackCanvas;Ljava/lang/String;)V")
        method("kYT", "D", "()J")
        method("kYT", "G", "()J")
        field("kar", "f", "Ljava/lang/String;")
        return mapOf(
            "graphSessionClass" to descriptorToJavaName(owner("kYT").type),
            "manifestOptionsClass" to descriptorToJavaName(owner("kXx").type),
            "graphPlayer" to field("kYT", "j", "Lo/kZd;"),
            "graphStore" to field("kYT", "i", "Lo/lad;"),
            "graphCache" to field("lad", "d", "Lo/kXt;"),
            "graphReporter" to field("lad", "e", "Lo/kXy;"),
            "graphParentId" to field("kXy", "q", "Ljava/lang/String;"),
            "graphClient" to field("kZd", "g", "Lo/kXp;"),
            "graphManifest" to field("laj", "d", "Lo/kJN;"),
            "graphSelection" to field("laj", "a", "Lo/kar;"),
            "graphAudioId" to field("kar", "a", "Ljava/lang/String;"),
            "graphArgs" to field("kYT", "v", "Lo/kFj;"),
            "graphMode" to field("kFj", "g", "Lo/llk;"),
            "graphLanguage" to field("kFj", "h", "Lo/kaC;"),
            "graphPin" to field("kFj", "c", "Ljava/lang/String;"),
            "graphVertical" to field("kFj", "f", "Z"),
            "graphKind" to field("llH", "e", "Ljava/lang/String;"),
            "pvvSubtitleLayer" to field("klj", "ab", "Lo/klN;"),
            "graphCurrent" to method("kZd", "d", "()Lo/laj;"),
            "graphWindows" to method("kZd", "c", "()Ljava/util/ArrayList;"),
            "graphPlaybackId" to method("kYT", "k", "()Ljava/lang/String;"),
            "graphPreferClear" to method("llk", "j", "()Z"),
            "graphSupportsLanguages" to method("llk", "m", "()Z"),
            "graphCanvas" to method("llk", "o", "()Lcom/netflix/mediaclient/servicemgr/PlaybackCanvas;"),
            "graphPlaybackKind" to method("llk", "d", "()Lo/llH;"),
            "manifestMovieId" to method("kJN", "B", "()Ljava/lang/Long;"),
        )
    }

    // On a v3 map miss the player reads session.p.a(playableId).w.f inside the monitor.
    private fun resolveVideoFallback(
        context: BytecodePatchContext,
        session: ClassDef,
        instructions: List<Instruction>
    ): Map<String, String> {
        val references = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference }
        val lookup = references.indices.singleOrNull { index ->
            val method = references[index] as? MethodReference ?: return@singleOrNull false
            val selection = references.getOrNull(index + 1) as? FieldReference ?: return@singleOrNull false
            val id = references.getOrNull(index + 2) as? FieldReference ?: return@singleOrNull false
            method.parameterTypes.singleOrNull()?.toString() == "J" &&
                method.returnType == selection.definingClass && selection.type == id.definingClass &&
                id.type == "Ljava/lang/String;"
        } ?: throw PatchException("Missing v3 video selection lookup")
        val getter = references[lookup] as MethodReference
        val cache = references.filterIsInstance<FieldReference>().distinct().singleOrNull {
            it.type == getter.definingClass && context.isSameOrSuperclass(session, it.definingClass)
        } ?: throw PatchException("Missing v3 video selection cache")
        return mapOf(
            "sessionVideoCacheField" to cache.name,
            "videoCacheGetMethod" to getter.name,
            "videoSelectionField" to (references[lookup + 1] as FieldReference).name,
            "videoTrackIdField" to (references[lookup + 2] as FieldReference).name
        )
    }

    /**
     * Anchors session.a() -> audioTrack right before AUDIO_TRACK_NULL_LOG and its String field (.g)
     * read right after the null check (matching kXQ.java:485-500).
     */
    private fun resolveCurrentAudioTrackPairStrict(
        context: BytecodePatchContext,
        kXqClass: ClassDef,
        insns: List<Instruction>
    ): Pair<String, String> {
        val logIdx = insns.indexOfFirst { it.stringLiteralOrNull() == AUDIO_TRACK_NULL_LOG }
        if (logIdx < 0) {
            throw PatchException("Missing anchor string '$AUDIO_TRACK_NULL_LOG' in kXQ.c")
        }
        val audioGetterRef = (logIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
            val ref = (insns[idx] as? ReferenceInstruction)?.reference
            if (ref is MethodReference &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType.startsWith("L") &&
                ref.returnType != "Ljava/lang/String;" &&
                context.isSameOrSuperclass(kXqClass, ref.definingClass)
            ) {
                ref
            } else {
                null
            }
        } ?: throw PatchException("Failed to locate current audio track getter a() before $AUDIO_TRACK_NULL_LOG")

        val audioFieldRefs = insns.drop(logIdx + 1).mapNotNull { insn ->
            if (insn.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapNotNull null
            if (ref.definingClass == audioGetterRef.returnType && ref.type == "Ljava/lang/String;") ref else null
        }.distinctBy { it.name }

        if (audioFieldRefs.size != 1) {
            throw PatchException("Expected 1 String field read on ${audioGetterRef.returnType} after $AUDIO_TRACK_NULL_LOG, found ${audioFieldRefs.map { it.name }}")
        }
        return audioGetterRef.name to audioFieldRefs[0].name
    }

    /**
     * Anchors session.e()Ljava/lang/String; inside the "v3" branch immediately following
     * the first String.equals("v3") call after AUDIO_TRACK_NULL_LOG (matching kXQ.java:501-503).
     */
    private fun resolveV3AudioTrackMethodStrict(
        context: BytecodePatchContext,
        kXqClass: ClassDef,
        insns: List<Instruction>
    ): MethodReference {
        val logIdx = insns.indexOfFirst { it.stringLiteralOrNull() == AUDIO_TRACK_NULL_LOG }
        if (logIdx < 0) {
            throw PatchException("Missing anchor string '$AUDIO_TRACK_NULL_LOG' in kXQ.c")
        }
        val v3Idx = (logIdx + 1 until insns.size).firstOrNull { idx ->
            insns[idx].stringLiteralOrNull() == "v3"
        } ?: throw PatchException("Failed to locate 'v3' branch in kXQ.c")

        val candidates = (v3Idx + 1 until minOf(insns.size, v3Idx + 40)).mapNotNull { idx ->
            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
            if (ref.parameterTypes.isEmpty() &&
                ref.returnType == "Ljava/lang/String;" &&
                context.isSameOrSuperclass(kXqClass, ref.definingClass)
            ) {
                ref
            } else {
                null
            }
        }.distinctBy { it.name }

        val match = candidates.firstOrNull()
            ?: throw PatchException("Failed to locate v3 audio track getter e() after 'v3' check in kXQ.c")
        return match
    }

    /**
     * Anchors session.l (LongSparseArray) strictly via MONITOR_ENTER inside kXQ.c(long)
     * (matching synchronized (this.l) at kXQ.java:511).
     */
    private fun resolveVideoTrackMapFieldStrict(
        context: BytecodePatchContext,
        kXqClass: ClassDef,
        insns: List<Instruction>
    ): FieldReference {
        val syncedLongSparseFields = mutableListOf<FieldReference>()
        for (i in 1 until insns.size) {
            if (insns[i].opcode != Opcode.MONITOR_ENTER) continue
            val candidate = insns.findBackwardsFieldRef(i, 6) { ref ->
                ref.type == "Landroid/util/LongSparseArray;" &&
                    context.isSameOrSuperclass(kXqClass, ref.definingClass)
            }
            if (candidate != null) {
                syncedLongSparseFields.add(candidate)
            }
        }
        val distinct = syncedLongSparseFields.distinctBy { it.name }
        if (distinct.size != 1) {
            throw PatchException("Expected 1 synchronized LongSparseArray field (l) in kXQ.c, found ${distinct.map { it.name }}")
        }
        return distinct[0]
    }

    private fun BytecodePatchContext.findUniqueManifestImpl(manifestIfaceType: String): ClassDef {
        val hits = mutableListOf<ClassDef>()
        classDefForEach { cls ->
            if (manifestIfaceType in cls.interfaces &&
                cls.methods.any { m ->
                    m.parameterTypes.isEmpty() &&
                        m.returnType == "Ljava/util/ArrayList;" &&
                        m.readsFieldName("timedTextTracks")
                }
            ) {
                hits.add(cls)
            }
        }
        if (hits.size != 1) {
            throw PatchException("Expected 1 manifest impl for $manifestIfaceType, found ${hits.size}: ${hits.map { it.type }}")
        }
        return hits[0]
    }
}
