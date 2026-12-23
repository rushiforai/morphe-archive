/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.calldebug

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origSuperclass
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val CALL_VIDEO = "$EXTENSION_PACKAGE/misc/CallVideo;"
internal const val VOIP_SERVICE = "Lorg/telegram/messenger/voip/VoIPService;"
private const val PROXY_SINK = "Lorg/telegram/messenger/voip/VoIPService\$ProxyVideoSink;"
private const val VIDEO_CAPTURER = "Lorg/telegram/messenger/voip/VideoCapturerDevice;"
private const val VIDEO_PARTICIPANT = "Lorg/telegram/messenger/ChatObject\$VideoParticipant;"
private const val GROUP_PARTICIPANT = "Lorg/telegram/tgnet/TLRPC\$GroupCallParticipant;"
private const val WEBRTC = "Lorg/webrtc/"
private const val SINK = "${WEBRTC}VideoSink;"
private const val FRAME = "${WEBRTC}VideoFrame;"
private const val EGL_14 = "${WEBRTC}EglBase14Impl;"
private const val FRAME_DRAWER = "${WEBRTC}VideoFrameDrawer;"
private const val RECT_DRAWER = "${WEBRTC}GlRectDrawer;"

/**
 * Everything CallVideoHost and CallVideoGl reach by name to have a call's video sent to the
 * recording and to draw it: the call and its videos, and WebRTC's receivers, frames and drawing.
 */
internal val CALL_VIDEO_MEMBERS = listOf(
    "$VOIP_SERVICE->getSharedInstance()$VOIP_SERVICE",
    "$VOIP_SERVICE->getAccount()I",
    "$VOIP_SERVICE->getRemoteVideoState()I",
    "$VOIP_SERVICE->addExtraRemoteSink(${GROUP_PARTICIPANT}Z$SINK)Z",
    "$VOIP_SERVICE->removeExtraRemoteSink(${GROUP_PARTICIPANT}Z$SINK)V",
    "$VOIP_SERVICE->groupCall:$CHAT_CALL",
    "$VOIP_SERVICE->privateCall:$PHONE_CALL",
    "$VOIP_SERVICE->isRtmpStream:Z",
    "$VOIP_SERVICE->remoteSink:[$PROXY_SINK",
    "$PROXY_SINK->addExtra($SINK)V",
    "$PROXY_SINK->removeExtra($SINK)V",
    "$CHAT_CALL->visibleVideoParticipants:Ljava/util/ArrayList;",
    "$CHAT_CALL->rtmpStreamParticipant:$VIDEO_PARTICIPANT",
    "$CHAT_CALL->videoNotAvailableParticipant:$VIDEO_PARTICIPANT",
    "$VIDEO_PARTICIPANT->participant:$GROUP_PARTICIPANT",
    "$VIDEO_PARTICIPANT->presentation:Z",
    "$GROUP_PARTICIPANT->peer:Lorg/telegram/tgnet/TLRPC\$Peer;",
    "$GROUP_PARTICIPANT->self:Z",
    "$GROUP_PARTICIPANT->videoEndpoint:Ljava/lang/String;",
    "$GROUP_PARTICIPANT->presentationEndpoint:Ljava/lang/String;",
    "$VIDEO_CAPTURER->getEglBase()${WEBRTC}EglBase;",
    "${WEBRTC}EglBase;->getEglBaseContext()${WEBRTC}EglBase\$Context;",
    "${WEBRTC}EglBase;->CONFIG_RECORDABLE:[I",
    "${WEBRTC}EglBase14\$Context;->getRawContext()Landroid/opengl/EGLContext;",
    "$EGL_14-><init>(Landroid/opengl/EGLContext;[I)V",
    "$EGL_14->createSurface(Landroid/view/Surface;)V",
    "$EGL_14->makeCurrent()V",
    "$EGL_14->swapBuffers(J)V",
    "$EGL_14->release()V",
    "$FRAME_DRAWER-><init>()V",
    "$FRAME_DRAWER->drawFrame($FRAME${WEBRTC}RendererCommon\$GlDrawer;Landroid/graphics/Matrix;IIII)V",
    "$FRAME_DRAWER->release()V",
    "$RECT_DRAWER-><init>()V",
    "$RECT_DRAWER->release()V",
    "$SINK->onFrame($FRAME)V",
    "$FRAME->retain()V",
    "$FRAME->release()V",
    "$FRAME->getRotatedWidth()I",
    "$FRAME->getRotatedHeight()I",
)

/**
 * Where Telegram asks for a participant's video in full or in part, which is how it says whose
 * camera or shared screen is on stage: `VoIPService.requestFullScreen(participant, full, screencast)`.
 */
internal class CallVideoStageHook(val method: MutableMethod) {
    val code get() = STAGE
}

/** The hook, or why a call's video can't be recorded. Nothing is edited here. */
internal class CallVideoPlan(val hook: CallVideoStageHook?, val missing: String?)

internal fun BytecodePatchContext.resolveCallVideo(): CallVideoPlan = try {
    CallVideoPlan(callVideoStageHook(), null)
} catch (why: CallAudioMissing) {
    CallVideoPlan(null, why.message.orEmpty())
}

/** Tells the extension who's on stage. The hook was already assembled on a copy. */
internal fun applyCallVideo(hook: CallVideoStageHook) = hook.method.addInstructions(0, hook.code)

private const val STAGE = "invoke-static/range {p1 .. p3}, $CALL_VIDEO->stage(Ljava/lang/Object;II)V"

private fun BytecodePatchContext.callVideoStageHook(): CallVideoStageHook {
    for (member in CALL_VIDEO_MEMBERS) if (!has(member)) {
        val (owner, rest) = member.split("->")
        missingCallAudio("${owner.substringAfterLast('/').removeSuffix(";")}.${rest.substringBefore('(').substringBefore(':')} is gone")
    }
    val ask = tgMutableClassDefBy(VOIP_SERVICE).methods.singleOrNull { it.origName == "requestFullScreen" && it.origReturnType == "V" &&
        it.origParameterTypes == listOf(GROUP_PARTICIPANT, "Z", "Z") && !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null }
        ?: missingCallAudio("Telegram no longer says whose video is on stage")
    if (ask.jumpedOnto(0)) missingCallAudio("something jumps back to the start of asking for a video in full")
    try {
        MutableMethod(ImmutableMethod.of(ask)).addInstructions(0, STAGE)
    } catch (refused: Exception) {
        missingCallAudio("whose video is on stage doesn't assemble: ${refused.message}")
    }
    return CallVideoStageHook(ask)
}

/** Whether [member], a method or a field by Telegram's own names, is on its class or one it extends. */
private fun BytecodePatchContext.has(member: String): Boolean {
    val (owner, rest) = member.split("->")
    val field = '(' !in rest
    var type: String? = owner
    while (type != null && type.startsWith("Lorg/")) {
        val found = tgClassDefByOrNull(type) ?: return false
        if (if (field) found.fields.any { "${it.origName}:${it.origType}" == rest }
            else found.methods.any { "${it.origName}(${it.origParameterTypes.joinToString("")})${it.origReturnType}" == rest }) return true
        type = found.origSuperclass
    }
    return false
}
