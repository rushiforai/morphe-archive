package io.github.sabopura.violatv.targets

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CHANNEL_MODEL = "Ltv/twitch/android/models/channel/ChannelModel;"
private const val CONTENT_MODE = "Ltv/twitch/android/models/ContentMode;"

/**
 * Where the app makes an ad request of its own: the one method that makes the request's info, and in it the
 * one call that hands the new request (a class whose one method gives that info) to the ad tracker, right
 * before the request goes on to be checked. [info] is the info's type, [request] the request's, [channel] the
 * info's field that holds the channel, [snapshot] its field that holds the tracking snapshot, and [mode] the
 * snapshot's field that holds the content mode (live, a video, a clip).
 */
class AdRequestSite(
    val maker: MutableMethod, val call: MethodReference, val info: String, val request: String, val channel: String,
    val snapshot: String, val mode: String,
)

/** The ad request site of [adRequestInfo], or a PatchException when the app is shaped differently. */
fun BytecodePatchContext.adRequestSite(): AdRequestSite {
    val info = find(adRequestInfo).originalMethod.definingClass
    val channel = classDefBy(info).fields.singleOrNull { it.type == CHANNEL_MODEL }
        ?: throw PatchException("an ad request's info holds no single channel")
    val modeOf = { type: String -> classDefByOrNull(type)?.fields?.filter { it.type == CONTENT_MODE }?.singleOrNull() }
    val snapshot = classDefBy(info).fields.filter { modeOf(it.type) != null }.singleOrNull()
        ?: throw PatchException("an ad request's info holds no single snapshot with a content mode")
    val mode = modeOf(snapshot.type)!!
    val giving = { type: String ->
        classDefByOrNull(type)?.methods?.filter { it.name != "<init>" }?.singleOrNull()
            ?.let { it.parameterTypes.isEmpty() && it.returnType == info } == true
    }
    val maker = makerOf(info)
    val calls = maker.implementation!!.instructions.filter {
        it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_INTERFACE
    }.mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }.filter {
        it.returnType == "V" && it.parameterTypes.size == 1 && giving(it.parameterTypes.single().toString())
    }
    val call = calls.singleOrNull() ?: throw PatchException("the ad request's maker hands it on ${calls.size} times")
    return AdRequestSite(
        maker, call, info, call.parameterTypes.single().toString(), "$info->${channel.name}:$CHANNEL_MODEL",
        "$info->${snapshot.name}:${snapshot.type}", "${snapshot.type}->${mode.name}:$CONTENT_MODE",
    )
}

val adRequestSearch = Search("ads.ad_request_site") { adRequestSite(); 1 }
