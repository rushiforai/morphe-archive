package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val STATE_FLOW = "Lkotlinx/coroutines/flow/StateFlow;"
private const val FILTER_STATUS = "Lorg/webrtc/videofilter/ZVideoFilter\$StatusCode;"

// 1-1 call engine's skin filter switch (26.11.01: qms.l1(Z)V), what the in-call "Mịn da" switch calls.
private object SetSkinFilterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(string("setSkinFilter ")),
)

// Engine: is the skin filter offered on this call (26.11.01: qms.l0()Z), i.e. is the in-call row shown.
private object SkinFilterSupportedFingerprint : Fingerprint(
    classFingerprint = SetSkinFilterFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("filterV2 ")),
)

private fun Method.reads(predicate: (FieldReference) -> Boolean) = implementation!!.instructions.any {
    it.opcode == Opcode.SGET_OBJECT && predicate((it as ReferenceInstruction).reference as FieldReference)
}

@Suppress("unused")
val autoSkinFilterPatch = patch(
    name = "Auto skin smoothing in video calls",
    description = "Turns on Zalo's skin smoothing (\"Mịn da\") automatically when a 1-1 video call starts, " +
        "so you don't have to switch it on from the call menu every time. Can be turned off in Nezumi's Settings.",
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.11.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.AUTO_SKIN_SMOOTHING_IN_VIDEO_CALLS)
        check(SetSkinFilterFingerprint.matchAll(1..1).size == 1)
        check(EstablishCallFingerprint.matchAll(1..1).size == 1)
        check(SwitchToVideoAudioFingerprint.matchAll(1..1).size == 1)
        check(VideoCallServiceDestroyFingerprint.matchAll(1..1).size == 1)

        // --- Resolve the obfuscated engine (26.11.01: ens) and its skin filter members. ---
        val setSkinFilter = SetSkinFilterFingerprint.originalMethod
        val oneToOne = SetSkinFilterFingerprint.originalClassDef
        val engine = oneToOne.superclass!!
        val engineClass = classDefBy(engine)
        check(AccessFlags.ABSTRACT.isSet(engineClass.accessFlags)) { "Auto skin filter: $engine is not the abstract engine" }
        val supported = SkinFilterSupportedFingerprint.originalMethod

        // filter on/off (26.11.01: m0()Z): the other no-arg boolean of the 1-1 engine reading StatusCode.ON.
        val isOn = oneToOne.methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.name != supported.name &&
                it.reads { field -> field.type == FILTER_STATUS && field.name == "ON" }
        }
        // Current engine (26.11.01: ens.z()): static, no args, returns the engine.
        val current = engineClass.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == engine
        }
        // Newer filter's load state (26.11.01: ens.y()): the engine's only no-arg StateFlow getter.
        val state = engineClass.methods.single { it.returnType == STATE_FLOW && it.parameterTypes.isEmpty() }
        // The extension reads the state by enum constant name.
        val stateEnum = supported.implementation!!.instructions.firstNotNullOf {
            if (it.opcode != Opcode.SGET_OBJECT) return@firstNotNullOf null
            ((it as ReferenceInstruction).reference as FieldReference).takeIf { field -> field.name == "NotReady" }
        }.type
        val stateEnumClass = classDefBy(stateEnum)
        check(stateEnumClass.superclass == "Ljava/lang/Enum;" &&
            stateEnumClass.fields.map { it.name }.containsAll(listOf("Unavailable", "NotReady", "Ready", "Error"))) {
            "Auto skin filter: filter state enum $stateEnum changed"
        }
        // Called through the engine type so a group engine (no filter) is handled by its own defaults.
        listOf(setSkinFilter, supported, isOn).forEach { member ->
            check(engineClass.methods.any {
                it.name == member.name && it.returnType == member.returnType &&
                    it.parameterTypes.map { type -> type.toString() } == member.parameterTypes.map { type -> type.toString() }
            }) { "Auto skin filter: ${member.name} is not declared on $engine" }
        }

        // --- Fill the extension bridge stubs. ---
        fillStub(AUTO_SKIN_FILTER, "peerHandle", 3, peerHandleStubBody())
        fillStub(AUTO_SKIN_FILTER, "engine", 0, """
            invoke-static {}, $engine->${current.name}()$engine
            move-result-object v0
            return-object v0
        """)
        fillStub(AUTO_SKIN_FILTER, "isSupported", 1, """
            check-cast p0, $engine
            invoke-virtual {p0}, $engine->${supported.name}()Z
            move-result p0
            return p0
        """)
        fillStub(AUTO_SKIN_FILTER, "isOn", 1, """
            check-cast p0, $engine
            invoke-virtual {p0}, $engine->${isOn.name}()Z
            move-result p0
            return p0
        """)
        fillStub(AUTO_SKIN_FILTER, "filterState", 1, """
            check-cast p0, $engine
            invoke-virtual {p0}, $engine->${state.name}()$STATE_FLOW
            move-result-object p0
            invoke-interface {p0}, $STATE_FLOW->getValue()Ljava/lang/Object;
            move-result-object p0
            invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;
            move-result-object p0
            return-object p0
        """)
        fillStub(AUTO_SKIN_FILTER, "turnOn", 2, """
            check-cast p0, $engine
            const/4 p1, 0x1
            invoke-virtual {p0, p1}, $engine->${setSkinFilter.name}(Z)V
            return-void
        """)

        // --- Hooks (shared with Fix video call volume; each patch adds its own call). ---
        val establish = EstablishCallFingerprint.method
        val setCallStateIndex = EstablishCallFingerprint.instructionMatches[1].index
        establish.addInstructions(setCallStateIndex + 1, "invoke-static {}, $AUTO_SKIN_FILTER->onCallEstablished()V")
        val switchToVideo = SwitchToVideoAudioFingerprint.method
        switchToVideo.addInstructions(0, "invoke-static {}, $AUTO_SKIN_FILTER->onSwitchedToVideo()V")
        val serviceDestroy = VideoCallServiceDestroyFingerprint.method
        serviceDestroy.addInstructions(0, "invoke-static {}, $AUTO_SKIN_FILTER->onCallEnded()V")

        registerHooks(PatchId.AUTO_SKIN_SMOOTHING_IN_VIDEO_CALLS, establish, switchToVideo, serviceDestroy)
        attachNezumiSettings("attachAutoSkinFilter")
    }
}
