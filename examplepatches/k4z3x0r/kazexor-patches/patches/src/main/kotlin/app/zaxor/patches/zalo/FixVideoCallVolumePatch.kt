/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PEER_JNI = "Lcom/vng/zing/vn/zrtc/PeerJNI;"

// Call-audio helper singleton (26.11.01: ts2). e()V is the only method in the app holding both log
// strings; its class is the helper the in-call "speaker" menu entry calls.
private object CallAudioHelperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("requestAudioFocus result "), string("CallAudioManagerRouter")),
)

// helper.f(route)V: forwards to the active router with isManual = true (the speaker menu entry's call).
private object RouteToFingerprint : Fingerprint(
    classFingerprint = CallAudioHelperFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(opcode(Opcode.INVOKE_INTERFACE)),
)

// helper.b(route)Z: current route type == route.
private object IsCurrentRouteFingerprint : Fingerprint(
    classFingerprint = CallAudioHelperFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Lkotlinx/coroutines/flow/StateFlow;", name = "getValue"),
        opcode(Opcode.IF_NE),
    ),
)

// helper.d(route)Z: route is among the available routes.
private object HasRouteFingerprint : Fingerprint(
    classFingerprint = CallAudioHelperFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(newInstance("Ljava/util/ArrayList;"), methodCall(name = "contains")),
)

// VoipSession establish (26.11.01: wos.j(Z)V). The group session has the same log string but no
// parameter and no zrtc_peer_set_call_state call.
private object EstablishCallFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        string("Change to CONFIRMED to establish call"),
        methodCall(definingClass = PEER_JNI, name = "zrtc_peer_set_call_state"),
    ),
)

// Zalo's own audio handling for the 1-1 switch to video (26.11.01: qms.D2()V): earpiece -> speaker,
// then stat 40010. The only other method with 40010 (the speaker toggle) is not static.
private object SwitchToVideoAudioFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "EARPIECE"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "SPEAKER"),
        literal(40010),
        methodCall(definingClass = "Ljava/lang/Integer;", name = "toString"),
    ),
)

private object VideoCallServiceDestroyFingerprint : Fingerprint(
    definingClass = "Lzm/voip/service/CallService;",
    name = "onDestroy",
    returnType = "V",
    parameters = listOf(),
)

private fun Method.reference() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

@Suppress("unused")
val fixVideoCallVolumePatch = patch(
    name = "Fix video call volume",
    description = "Fixes very low incoming voice volume on video calls by re-applying the speaker route " +
        "after the call connects. Only enable this if your video calls are too quiet on speaker.",
    default = false,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.FIX_VIDEO_CALL_VOLUME)
        check(CallAudioHelperFingerprint.matchAll(1..1).size == 1)
        check(EstablishCallFingerprint.matchAll(1..1).size == 1)
        check(SwitchToVideoAudioFingerprint.matchAll(1..1).size == 1)
        check(VideoCallServiceDestroyFingerprint.matchAll(1..1).size == 1)

        // --- Resolve the obfuscated call-audio helper, its companion getter and the route enum. ---
        val helperClass = CallAudioHelperFingerprint.originalClassDef
        val helper = helperClass.type
        check(helperClass.methods.count {
            it.returnType == "V" && it.parameterTypes.size == 1 && it.parameterTypes[0].startsWith("L")
        } == 1) { "Fix video call volume: call-audio helper should have exactly one (L)V method" }
        val routeTo = RouteToFingerprint.originalMethod
        val isCurrentRoute = IsCurrentRouteFingerprint.originalMethod
        val hasRoute = HasRouteFingerprint.originalMethod
        check(isCurrentRoute != hasRoute)
        val route = routeTo.parameterTypes.single().toString()
        check(isCurrentRoute.parameterTypes.single().toString() == route)
        check(hasRoute.parameterTypes.single().toString() == route)

        val routeClass = classDefBy(route)
        check(routeClass.superclass == "Ljava/lang/Enum;") { "Fix video call volume: $route is not an enum" }
        val routeConstants = routeClass.fields
            .filter { AccessFlags.ENUM.isSet(it.accessFlags) && it.type == route }
            .map { it.name }.toSet()
        check(routeConstants.containsAll(listOf("SPEAKER", "EARPIECE", "BLUETOOTH", "WIRED_HEADSET"))) {
            "Fix video call volume: route enum constants changed ($routeConstants)"
        }
        check(routeClass.methods.any {
            it.name == "valueOf" && AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == route &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/String;")
        })

        val companionField = helperClass.fields.single {
            it.name == "Companion" && AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val companion = companionField.type
        val companionGetter = classDefBy(companion).methods.single {
            it.returnType == helper && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
        }

        // --- Hooks. ---
        val establish = EstablishCallFingerprint.method
        val setCallStateIndex = EstablishCallFingerprint.instructionMatches[1].index
        val establishCode = establish.implementation!!.instructions.toList()

        // Native peer pointer, read the same way establish reads it right before zrtc_peer_set_call_state:
        // static holder getter -> object field -> long field.
        fun fieldBefore(opcode: Opcode, end: Int, predicate: (FieldReference) -> Boolean): Pair<Int, FieldReference> {
            val index = (end - 1 downTo 0).first { index ->
                val instruction = establishCode[index]
                instruction.opcode == opcode &&
                    predicate((instruction as ReferenceInstruction).reference as FieldReference)
            }
            return index to (establishCode[index] as ReferenceInstruction).reference as FieldReference
        }
        val (pointerIndex, pointerField) = fieldBefore(Opcode.IGET_WIDE, setCallStateIndex) { it.type == "J" }
        val (peerIndex, peerField) = fieldBefore(Opcode.IGET_OBJECT, pointerIndex) {
            it.type == pointerField.definingClass
        }
        val holderGetter = (peerIndex - 1 downTo 0).firstNotNullOf { index ->
            val instruction = establishCode[index]
            if (instruction.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOf null
            ((instruction as ReferenceInstruction).reference as MethodReference).takeIf {
                it.returnType == peerField.definingClass && it.parameterTypes.isEmpty()
            }
        }
        check(setCallStateIndex - pointerIndex <= 3) { "Fix video call volume: peer pointer read moved" }
        check(classDefBy(PEER_JNI).methods.any {
            it.name == "zrtc_peer_is_in_video_call" && it.returnType == "Z" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("J")
        })

        // Zalo's own switch-to-video handling must call the same route method the hook re-applies.
        val switchToVideo = SwitchToVideoAudioFingerprint.method
        check(switchToVideo.implementation!!.instructions.any {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == helper && ref.name == routeTo.name &&
                        ref.parameterTypes.map { type -> type.toString() } == listOf(route)
                }
        }) { "Fix video call volume: switch-to-video no longer routes through ${routeTo.reference()}" }

        // --- Fill the extension bridge stubs (parameters double as scratch registers). ---
        val extension = mutableClassDefBy(VIDEO_CALL_AUDIO_FIX)
        fun fillStub(name: String, parameterCount: Int, body: String) {
            val stub = extension.methods.single { it.name == name }
            check(stub.parameterTypes.size == parameterCount) { "Unexpected $name stub signature" }
            val oldSize = stub.implementation!!.instructions.size
            stub.addInstructions(0, body.trimIndent())
            stub.removeInstructions(stub.implementation!!.instructions.size - oldSize, oldSize)
        }
        fillStub("peerHandle", 3, """
            invoke-static {}, ${holderGetter.definingClass}->${holderGetter.name}()${holderGetter.returnType}
            move-result-object p2
            iget-object p2, p2, ${peerField.definingClass}->${peerField.name}:${peerField.type}
            iget-wide p0, p2, ${pointerField.definingClass}->${pointerField.name}:${pointerField.type}
            return-wide p0
        """)
        fillStub("audioHelper", 1, """
            sget-object p0, $helper->${companionField.name}:$companion
            invoke-virtual {p0}, $companion->${companionGetter.name}()$helper
            move-result-object p0
            return-object p0
        """)
        fillStub("routeType", 1, """
            invoke-static {p0}, $route->valueOf(Ljava/lang/String;)$route
            move-result-object p0
            return-object p0
        """)
        fillStub("isCurrentRoute", 2, """
            check-cast p0, $helper
            check-cast p1, $route
            invoke-virtual {p0, p1}, ${isCurrentRoute.reference()}
            move-result p0
            return p0
        """)
        fillStub("hasRoute", 2, """
            check-cast p0, $helper
            check-cast p1, $route
            invoke-virtual {p0, p1}, ${hasRoute.reference()}
            move-result p0
            return p0
        """)
        fillStub("routeTo", 2, """
            check-cast p0, $helper
            check-cast p1, $route
            invoke-virtual {p0, p1}, ${routeTo.reference()}
            return-void
        """)

        // 1. Call connected: right after zrtc_peer_set_call_state(handle, 5). No registers used.
        establish.addInstructions(setCallStateIndex + 1, "invoke-static {}, $VIDEO_CALL_AUDIO_FIX->onCallEstablished()V")
        // 2. Voice -> video upgrade (also reject/fail paths; the extension re-checks video at fire time).
        switchToVideo.addInstructions(0, "invoke-static {}, $VIDEO_CALL_AUDIO_FIX->onSwitchedToVideo()V")
        // 3. Call over: cancel pending re-applies.
        val serviceDestroy = VideoCallServiceDestroyFingerprint.method
        serviceDestroy.addInstructions(0, "invoke-static {}, $VIDEO_CALL_AUDIO_FIX->onCallEnded()V")

        registerHooks(PatchId.FIX_VIDEO_CALL_VOLUME, establish, switchToVideo, serviceDestroy)
    }
}
