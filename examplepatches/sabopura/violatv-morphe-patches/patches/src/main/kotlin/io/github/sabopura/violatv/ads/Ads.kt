package io.github.sabopura.violatv.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.sabopura.violatv.TWITCH
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.hooks.Result
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.adBar
import io.github.sabopura.violatv.targets.adNotice
import io.github.sabopura.violatv.targets.adPlaying
import io.github.sabopura.violatv.targets.adRequestSite
import io.github.sabopura.violatv.targets.clientAdCheck
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.fieldAfter
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.firstCall
import io.github.sabopura.violatv.targets.inTwitch
import io.github.sabopura.violatv.targets.mutableMethod
import io.github.sabopura.violatv.targets.playerCues
import io.github.sabopura.violatv.targets.reactNativeRequest
import io.github.sabopura.violatv.targets.retrofitCreateCall

private const val PLAYLIST_PROXY = "Lio/github/sabopura/violatv/ads/PlaylistProxy;"
private const val IVS_CLIENT = "Lcom/amazonaws/ivs/net/OkHttpClient;"
private const val IVS_CALLBACK = "Lcom/amazonaws/ivs/net/ResponseCallback;"
private const val AD_SERVER = "Lio/github/sabopura/violatv/ads/AdServer;"
private const val CLIENT_ADS = "Lio/github/sabopura/violatv/ads/ClientAds;"
private const val STITCHED_ADS = "Lio/github/sabopura/violatv/ads/StitchedAds;"
private const val IVS_NET = "Lcom/amazonaws/ivs/net/"
private const val IVS_REQUEST = "${IVS_NET}Request;"
private const val AD_NOTICE = "Lio/github/sabopura/violatv/ads/AdNotice;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val SUPPORT = "Lio/github/sabopura/violatv/ads/Support;"
private const val CHANNEL_MODEL = "Ltv/twitch/android/models/channel/ChannelModel;"
private const val STREAM_ADS = "Lio/github/sabopura/violatv/ads/StreamAds;"
private const val GET_BOOLEAN = "Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z"
private const val MEDIA_PLAYER = "Lcom/amazonaws/ivs/player/MediaPlayer;"
private const val IVS_PLAYER = "Lcom/amazonaws/ivs/player/Player;"
private const val RN_SLOT = "Lcom/twitchrn/player/PlaybackSlot;"
private const val RN_CUSTODY = "Lcom/twitchrn/player/PlayerCustody;"
private const val RN_HELD_CUES = "Lcom/twitchrn/player/HeldAdCueReplay;"
private const val BASE_VIEW_DELEGATE = "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"
private const val OBJECT = "Ljava/lang/Object;"

/**
 * The field of the ad check's class that holds the ad request it checks. The check (a lambda R8 merged with others)
 * keeps its objects in Object fields, reads them into registers, and casts them by case; the request is the one cast,
 * in the case that reads the [staff] check, to a class whose only method takes nothing (the request's info). A register
 * counts as holding a field only where every way to the cast read that field into it and nothing wrote it since, so a
 * register another case reuses, or a field read inside the case, is told right (Q11b-8).
 */
internal fun requestHeldBy(check: Method, staff: String, classOf: (String) -> ClassDef?): String {
    val code = check.implementation!!.instructions.toList()
    val offsets = code.runningFold(0) { at, instruction -> at + instruction.codeUnits }
    val indexAt = offsets.withIndex().associate { it.value to it.index }
    val next = code.indices.map { at -> successors(code, at, offsets, indexAt) }
    val calls = code.indices.filter { ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == staff }
    if (calls.isEmpty()) throw PatchException("the ad check reads no staff check")
    val region = caseOf(code, next, calls)
    // What each register surely holds at each instruction (a field of the check's own), over every way to it.
    val held = arrayOfNulls<Map<Int, FieldReference>>(code.size)
    held[0] = emptyMap()
    val work = ArrayDeque(listOf(0))
    while (work.isNotEmpty()) {
        val at = work.removeFirst()
        val out = afterwards(code[at], held[at]!!, check.definingClass)
        for (to in next[at]) {
            val before = held[to]
            val merged = before?.filter { (register, field) -> out[register] == field } ?: out
            if (merged != before) {
                held[to] = merged
                work += to
            }
        }
    }
    val requests = region.filter { code[it].opcode == Opcode.CHECK_CAST && held[it] != null }.mapNotNull { at ->
        val field = held[at]!![(code[at] as OneRegisterInstruction).registerA] ?: return@mapNotNull null
        val type = ((code[at] as ReferenceInstruction).reference as TypeReference).type
        val methods = classOf(type)?.methods?.filter { it.name != "<init>" && it.name != "<clinit>" }
        field.takeIf { inTwitch(type) && methods?.singleOrNull()?.parameterTypes?.isEmpty() == true }
    }.distinctBy { it.name }
    val request = requests.singleOrNull() ?: throw PatchException("the ad check holds ${requests.size} ad requests")
    return "${request.definingClass}->${request.name}:$OBJECT"
}

/** The instructions [at] can go on to: a jump's target, a switch's cases, the next one unless it returns or throws. */
private fun successors(code: List<Instruction>, at: Int, offsets: List<Int>, indexAt: Map<Int, Int>): List<Int> {
    val instruction = code[at]
    val opcode = instruction.opcode
    if (instruction is SwitchPayload || instruction is ArrayPayload) return emptyList()
    if (opcode == Opcode.RETURN_VOID || opcode == Opcode.RETURN || opcode == Opcode.RETURN_WIDE || opcode == Opcode.RETURN_OBJECT || opcode == Opcode.THROW) {
        return emptyList()
    }
    val target = { offset: Int -> indexAt[offsets[at] + offset] ?: throw PatchException("the ad check jumps into an instruction") }
    if (opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) {
        val payload = code[target((instruction as OffsetInstruction).codeOffset)] as SwitchPayload
        return payload.switchElements.map { target(it.offset) } + (at + 1)
    }
    if (opcode == Opcode.GOTO || opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) return listOf(target((instruction as OffsetInstruction).codeOffset))
    if (instruction is OffsetInstruction && opcode != Opcode.FILL_ARRAY_DATA) return listOf(target(instruction.codeOffset), at + 1)
    return listOf(at + 1)
}

/**
 * The instructions of the case that makes the [calls]: each case of the method's first switch from which a call can be
 * reached, and all it reaches; the whole method when it has no switch.
 */
private fun caseOf(code: List<Instruction>, next: List<List<Int>>, calls: List<Int>): Set<Int> {
    fun reach(from: Int): Set<Int> {
        val seen = linkedSetOf(from)
        val work = ArrayDeque(listOf(from))
        while (work.isNotEmpty()) for (to in next[work.removeFirst()]) if (seen.add(to)) work += to
        return seen
    }
    val switch = code.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }
    if (switch < 0) return code.indices.toSet()
    return next[switch].map(::reach).filter { reached -> calls.any { it in reached } }.flatten().toSet()
}

/** What the registers surely hold after [instruction], from what they held before it ([held]). */
private fun afterwards(instruction: Instruction, held: Map<Int, FieldReference>, owner: String): Map<Int, FieldReference> {
    val opcode = instruction.opcode
    // A cast checks the value and leaves it as it was.
    if (opcode == Opcode.CHECK_CAST || !opcode.setsRegister()) return held
    val written = (instruction as OneRegisterInstruction).registerA
    val out = held - written - (if (opcode.setsWideRegister()) listOf(written + 1) else emptyList())
    val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
    return when {
        opcode == Opcode.IGET_OBJECT && field != null && field.definingClass == owner && field.type == OBJECT -> out + (written to field)
        opcode == Opcode.MOVE_OBJECT || opcode == Opcode.MOVE_OBJECT_FROM16 || opcode == Opcode.MOVE_OBJECT_16 ->
            held[(instruction as TwoRegisterInstruction).registerB]?.let { out + (written to it) } ?: out
        else -> out
    }
}

@Suppress("unused")
val adsPatch = bytecodePatch(name = Group.ADS.patchName, description = Group.ADS.description) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        applyFeature(Registry.adServer) {
            // React Native's fetch gives the request's URL to OkHttp's request builder; the ad server's
            // URL is swapped there for one OkHttp refuses, so the fetch fails through its own error path.
            val fetch = find(reactNativeRequest)
            val setUrl = fetch.firstCall(listOf("Ljava/lang/String;"), "V").descriptor()
            bridge(Ext(AD_SERVER, "setUrl"), setUrl)
            hook(fetch.method, Hook.ReplaceCalls(setUrl, Ext(AD_SERVER, "url")))

            // Retrofit (the Android screens and player) sends a request by queueing it (Twitch's build
            // has no blocking send): enqueue creates OkHttp's call and reports anything thrown there to
            // the request's callback as its failure. The ad server's requests fail right after that
            // creation. request(), which creates the call only to look at it and turns a failure into a
            // crash, goes through another method and is left alone.
            val create = find(retrofitCreateCall).method
            val createsCall = { r: MethodReference? ->
                r != null && r.definingClass == create.definingClass && r.name == create.name && r.parameterTypes.isEmpty()
            }
            val enqueue = classDefBy(create.definingClass).methods.filter { method ->
                method.returnType == "V" &&
                    method.implementation?.instructions?.any { createsCall((it as? ReferenceInstruction)?.reference as? MethodReference) } == true
            }.singleOrNull() ?: throw PatchException("Retrofit's call creation has no single enqueue")
            val sites = enqueue.implementation!!.instructions.withIndex()
                .filter { (_, i) -> createsCall((i as? ReferenceInstruction)?.reference as? MethodReference) }
            if (sites.size != 1) throw PatchException("Retrofit's enqueue creates the call ${sites.size} times")

            // OkHttp's request, held in one field of OkHttp's call, describes itself with its URL after ", url=".
            val describesUrl = { type: String ->
                classDefByOrNull(type)?.methods?.any { method ->
                    method.name == "toString" && method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ", url="
                    } == true
                } == true
            }
            val okHttpCall = classDefBy(create.returnType)
            val request = okHttpCall.fields.filter { describesUrl(it.type) }.singleOrNull()
                ?: throw PatchException("OkHttp's call does not hold one request")
            bridge(Ext(AD_SERVER, "requestOf"), "${okHttpCall.type}->${request.name}:${request.type}")
            hook(mutableMethod(enqueue), Hook.ReplaceResult(sites.single().index + 1, Ext(AD_SERVER, "send")))
        }

        applyFeature(Registry.clientVideoAds) {
            // Before a video ad of its own, the app asks whether the viewer should get one (an Rx emitter's case,
            // merged by R8 with other emitters'). For Twitch's staff it first reads their ad test settings, one of
            // which, "decline all ads", gives Twitch's own "no ad" answer. Both reads are only in that case.
            val check = find(clientAdCheck).method
            val calls = check.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            val staff = calls.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() }.distinctBy { it.descriptor() }.filter { call ->
                classDefByOrNull(call.definingClass)?.methods?.singleOrNull { it.name == call.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
                    ?.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "staff" } == true
            }.singleOrNull() ?: throw PatchException("the ad check reads no single staff check")
            val reads = calls.count { it.descriptor() == GET_BOOLEAN }
            if (reads != 3) throw PatchException("the ad check reads $reads test settings, not its 3")
            bridge(Ext(CLIENT_ADS, "isStaff"), staff.descriptor())
            // The check holds the ad request it checks, so a channel the viewer supports (A8) is told by the request
            // itself, whichever player asked; without it, the check declines every ad.
            part("supported_channels") { bridge(Ext(CLIENT_ADS, "requestOf"), requestHeldBy(check, staff.descriptor(), ::classDefByOrNull)) }
            hook(check, Hook.ReplaceCalls(staff.descriptor(), Ext(CLIENT_ADS, "staff"), withThis = true))
            hook(check, Hook.ReplaceCalls(GET_BOOLEAN, Ext(CLIENT_ADS, "preference"), withThis = true))
        }

        applyFeature(Registry.coverStreamAds) {
            // The native player hears the playlist's cues in one handler (its load reaches StreamAds through the
            // player's shared hooks); it plays through its IVS player, whose sound can be turned off apart from
            // Twitch's own volume.
            val cues = find(playerCues).method
            val player = classDefBy(cues.definingClass)
            val media = player.fields.singleOrNull { it.type == MEDIA_PLAYER && !AccessFlags.STATIC.isSet(it.accessFlags) }
                ?: throw PatchException("the player holds no single IVS player")
            // Twitch's ad bar shows over the video while its state says an ad plays.
            val root = classDefBy(BASE_VIEW_DELEGATE).fields.singleOrNull { it.type == "Landroid/view/View;" && !AccessFlags.STATIC.isSet(it.accessFlags) }
                ?: throw PatchException("a view delegate has no single root view")
            bridge(Ext(STREAM_ADS, "mediaOf"), "${player.type}->${media.name}:$MEDIA_PLAYER")
            bridge(Ext(STREAM_ADS, "isMuted"), "$IVS_PLAYER->isMuted()Z")
            bridge(Ext(STREAM_ADS, "setMuted"), "$IVS_PLAYER->setMuted(Z)V")
            bridge(Ext(STREAM_ADS, "rootOf"), "$BASE_VIEW_DELEGATE->${root.name}:Landroid/view/View;")
            bridge(Ext(STREAM_ADS, "countdownOf"), find(adPlaying).fieldAfter("AdPlaying(countdownText="))
            hook(cues, Hook.SkipIf(Ext(STREAM_ADS, "cue"), listOf(Arg.This, Arg.Param(0)), Result.Void))
            hook(find(adBar).method, Hook.SkipIf(Ext(STREAM_ADS, "bar"), listOf(Arg.This, Arg.Param(0)), Result.Void))
            // The React Native player (Twitch's own when the native player feature is off; names kept) routes the
            // same cues as JSON text, holds its IVS player in a custody and shows the video in its edge view. The
            // extension reads those two private fields by the names checked here.
            val slot = mutableClassDefBy(RN_SLOT)
            val slotFields = slot.fields.associate { it.name to it.type }
            if (slotFields["playerCustody"] != RN_CUSTODY || slotFields["edge"] != "Lcom/twitchrn/player/PlaybackEdge;") {
                throw PatchException("the React Native player holds no custody and edge")
            }
            fun optionalSlotMethod(name: String, parameters: List<String>) = slot.methods.singleOrNull {
                it.name == name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == parameters
            }
            fun slotMethod(name: String, parameters: List<String>) = optionalSlotMethod(name, parameters)
                ?: throw PatchException("the React Native player has no $name")
            bridge(Ext(STREAM_ADS, "playerOf"), "$RN_CUSTODY->getPlayer()$MEDIA_PLAYER")
            hook(slotMethod("routeAdCue", listOf("Ljava/lang/String;")), Hook.SkipIf(Ext(STREAM_ADS, "rnCue"), listOf(Arg.This, Arg.Param(0)), Result.Void))
            // setStreamUrl can keep an existing stream even after its token changes. startSource also sees
            // the receiving slot's player after a feed handoff, before Twitch reveals its surface.
            val source = optionalSlotMethod("startSource", listOf("Ljava/lang/String;"))
            val loader = if (source != null) Ext(STREAM_ADS, "rnStarting") else Ext(STREAM_ADS, "rnLoading")
            hook(source ?: slotMethod("setStreamUrl", listOf("Ljava/lang/String;")),
                Hook.SkipIf(loader, listOf(Arg.This, Arg.Param(0)), Result.Void))
            hook(slotMethod("release", listOf()), Hook.SkipIf(Ext(STREAM_ADS, "loading"), listOf(Arg.This), Result.Void))
            part("player_handoff") {
                val edge = "Lcom/twitchrn/player/PlaybackEdge;"
                val edgeArgs = listOf(edge, "Lcom/twitchrn/player/PlayerEventSink;")
                val connect = optionalSlotMethod("connectEdge", edgeArgs) ?: slotMethod("attach", edgeArgs)
                hook(connect, Hook.SkipIf(Ext(STREAM_ADS, "rnAttached"), listOf(Arg.This, Arg.Param(0)), Result.Void))
                optionalSlotMethod("disconnectEdge", listOf(edge))?.let {
                    hook(it, Hook.SkipIf(Ext(STREAM_ADS, "rnDetached"), listOf(Arg.This, Arg.Param(0)), Result.Void))
                }
            }
            part("warm_preload") {
                if (slotFields["ownsAdState"] != "Z" ||
                    slotFields["lastSourceFence"] != "Ljava/lang/Runnable;" ||
                    slotFields["loadedUrl"] != "Ljava/lang/String;"
                ) {
                    throw PatchException("the React Native player holds no preload ad state fields")
                }
                val adoptCall = "$RN_HELD_CUES->adopt(Ljava/util/List;Z)Z"
                val adoptWarm = slot.methods.singleOrNull {
                    it.name == "adoptWarmPlayer" && it.returnType == "V" &&
                        it.implementation?.instructions?.any { ins ->
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == adoptCall
                        } == true
                } ?: throw PatchException("the React Native player has no adoptWarmPlayer adopting held cues")
                bridge(Ext(STREAM_ADS, "adoptHeldCues"), adoptCall)
                hook(adoptWarm, Hook.ReplaceCalls(adoptCall, Ext(STREAM_ADS, "rnAdoptCues"), withThis = true))
                hook(
                    slotMethod("handleMetadata", listOf("Ljava/lang/String;", "Ljava/nio/ByteBuffer;")),
                    Hook.SkipIf(Ext(STREAM_ADS, "rnMetadata"), listOf(Arg.This, Arg.Param(0), Arg.Param(1)), Result.Void),
                )
            }
        }

        applyFeature(Registry.stitchedAds) {
            // The player (Amazon IVS, not shrunk by R8) hands every HTTP body to one consumer, which reads it from
            // its provider into the request's callback. The extension reads a stream's playlists the same way, by
            // the names checked here (the consumer's fields are private, so it reads them by reflection).
            val consumer = classDefBy("${IVS_NET}ByteBufferConsumer;")
            val provider = "${IVS_NET}ByteBufferConsumer\$Provider;"
            val callback = "${IVS_NET}ReadCallback;"
            val consume = mutableClassDefBy(consumer.type).methods.singleOrNull {
                it.name == "consume" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(callback)
            } ?: throw PatchException("IVS's body consumer has no consume(ReadCallback)")
            val fields = consumer.fields.associate { it.name to it.type }
            if (fields["request"] != IVS_REQUEST || fields["provider"] != provider) throw PatchException("IVS's body consumer holds no request and provider")
            fun has(type: String, name: String, parameters: List<String>, returns: String) =
                classDefBy(type).methods.any { it.name == name && it.returnType == returns && it.parameterTypes.map(CharSequence::toString) == parameters }
            if (!has(provider, "writeTo", listOf("Ljava/nio/ByteBuffer;"), "I") ||
                !has(callback, "onData", listOf("Ljava/nio/ByteBuffer;", "Z"), "V") ||
                !has(callback, "onError", listOf("Ljava/lang/Exception;"), "V")
            ) throw PatchException("IVS's body provider or callback changed shape")
            bridge(Ext(STITCHED_ADS, "urlOf"), "$IVS_REQUEST->getUrl()Ljava/lang/String;")
            bridge(Ext(STITCHED_ADS, "lockOf"), "$IVS_REQUEST->lock()Ljava/lang/Object;")
            bridge(Ext(STITCHED_ADS, "cancelled"), "$IVS_REQUEST->isCancelled()Z")
            hook(consume, Hook.SkipIf(Ext(STITCHED_ADS, "consume"), listOf(Arg.This, Arg.Param(0)), Result.Void))
        }

        applyFeature(Registry.playlistProxy) {
            usesSharedHooks(Registry.stitchedAds.id)
            // Every player's playlist fetch (Android, React Native, preloads) goes through IVS's network client,
            // which reads the request's address once.
            val execute = mutableClassDefBy(IVS_CLIENT).methods.singleOrNull {
                it.name == "execute" && it.parameterTypes.map(CharSequence::toString) == listOf(IVS_REQUEST, IVS_CALLBACK)
            } ?: throw PatchException("$IVS_CLIENT has no execute(Request, ResponseCallback)")
            bridge(Ext(PLAYLIST_PROXY, "urlOf"), "$IVS_REQUEST->getUrl()Ljava/lang/String;")
            hook(execute, Hook.ReplaceCalls("$IVS_REQUEST->getUrl()Ljava/lang/String;", Ext(PLAYLIST_PROXY, "url")))
        }

        applyFeature(Registry.adNotice) {
            // It hides the line while A1 avoids a break or A2 covers one: without either, it would do nothing.
            val features = listOf(Registry.stitchedAds, Registry.coverStreamAds)
            features.forEach { usesSharedHooks(it.id, optional = true) }
            if (Ledger.recorded.none { injection -> features.any { it.id == injection.feature } }) throw PatchException("neither ad feature it follows is in")
            // The notice's view writes its line in one method, the one that names the channel in it; only that line is set
            // there (the small picture of the stream beside it is the view's own business).
            val type = find(adNotice).originalMethod.definingClass
            val names = { method: Method ->
                method.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "channelName" } == true
            }
            val write = mutableClassDefBy(type).methods.filter { it.returnType == "V" && it.parameterTypes.size == 1 && names(it) }.singleOrNull()
                ?: throw PatchException("the ad notice is written in no single method")
            hook(write, Hook.ReplaceCalls("$TEXT_VIEW->setText(Ljava/lang/CharSequence;)V", Ext(AD_NOTICE, "text")))
        }

        // After the features above: it changes what their extensions do, on the channels in its list.
        applyFeature(Registry.supportChannels) {
            val features = listOf(Registry.adServer, Registry.stitchedAds, Registry.clientVideoAds, Registry.coverStreamAds, Registry.playlistProxy)
            features.forEach { usesSharedHooks(it.id, optional = true) }
            if (Ledger.recorded.none { injection -> features.any { it.id == injection.feature } }) throw PatchException("no ad feature is in")
            // A stream's channel is in its playlist's address, which the IVS player keeps as its path.
            bridge(Ext(SUPPORT, "pathOf"), "$IVS_PLAYER->getPath()Ljava/lang/String;")
            // The app's own ad requests carry their channel; the one place that makes them hands each new one to the ad
            // tracker right before the request goes on to the check whether to play it (ClientAds).
            val site = adRequestSite()
            bridge(Ext(SUPPORT, "track"), site.call.descriptor())
            bridge(Ext(SUPPORT, "infoOf"), "${site.request}->${classDefBy(site.request).methods.single { it.name != "<init>" }.name}()${site.info}")
            bridge(Ext(SUPPORT, "channelOf"), site.channel)
            bridge(Ext(SUPPORT, "snapshotOf"), site.snapshot)
            bridge(Ext(SUPPORT, "modeOf"), site.mode)
            bridge(Ext(SUPPORT, "nameOf"), "$CHANNEL_MODEL->getName()Ljava/lang/String;")
            hook(site.maker, Hook.ReplaceCalls(site.call.descriptor(), Ext(SUPPORT, "request")))
        }
    }
}
