package io.github.sabopura.violatv.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.sabopura.violatv.TWITCH
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.Result
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.adBar
import io.github.sabopura.violatv.targets.adPlaying
import io.github.sabopura.violatv.targets.clientAdCheck
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.fieldAfter
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.firstCall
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
private const val STREAM_ADS = "Lio/github/sabopura/violatv/ads/StreamAds;"
private const val GET_BOOLEAN = "Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z"
private const val MEDIA_PLAYER = "Lcom/amazonaws/ivs/player/MediaPlayer;"
private const val IVS_PLAYER = "Lcom/amazonaws/ivs/player/Player;"
private const val RN_SLOT = "Lcom/twitchrn/player/PlaybackSlot;"
private const val RN_CUSTODY = "Lcom/twitchrn/player/PlayerCustody;"
private const val BASE_VIEW_DELEGATE = "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"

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
            hook(check, Hook.ReplaceCalls(staff.descriptor(), Ext(CLIENT_ADS, "staff")))
            hook(check, Hook.ReplaceCalls(GET_BOOLEAN, Ext(CLIENT_ADS, "preference")))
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
            fun slotMethod(name: String, parameters: List<String>) = slot.methods.singleOrNull {
                it.name == name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == parameters
            } ?: throw PatchException("the React Native player has no $name")
            bridge(Ext(STREAM_ADS, "playerOf"), "$RN_CUSTODY->getPlayer()$MEDIA_PLAYER")
            hook(slotMethod("routeAdCue", listOf("Ljava/lang/String;")), Hook.SkipIf(Ext(STREAM_ADS, "rnCue"), listOf(Arg.This, Arg.Param(0)), Result.Void))
            hook(slotMethod("setStreamUrl", listOf("Ljava/lang/String;")), Hook.SkipIf(Ext(STREAM_ADS, "loading"), listOf(Arg.This), Result.Void))
            hook(slotMethod("release", listOf()), Hook.SkipIf(Ext(STREAM_ADS, "loading"), listOf(Arg.This), Result.Void))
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
            // Every player's playlist fetch (Android, React Native, preloads) goes through IVS's network client,
            // which reads the request's address once.
            val execute = mutableClassDefBy(IVS_CLIENT).methods.singleOrNull {
                it.name == "execute" && it.parameterTypes.map(CharSequence::toString) == listOf(IVS_REQUEST, IVS_CALLBACK)
            } ?: throw PatchException("$IVS_CLIENT has no execute(Request, ResponseCallback)")
            bridge(Ext(PLAYLIST_PROXY, "urlOf"), "$IVS_REQUEST->getUrl()Ljava/lang/String;")
            hook(execute, Hook.ReplaceCalls("$IVS_REQUEST->getUrl()Ljava/lang/String;", Ext(PLAYLIST_PROXY, "url")))
        }
    }
}
