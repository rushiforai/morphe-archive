package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private object ChatModeFlagsFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, definingClass = "Landroid/os/Build\$VERSION;", name = "SDK_INT"),
        literal(29),
        literal(30),
        literal(26),
        literal(33),
    ),
)

private object MiniChatReceiverFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/IntentFilter;", name = "addAction"),
        methodCall(definingClass = "Landroid/content/Context;", name = "registerReceiver", parameters = listOf("Landroid/content/BroadcastReceiver;", "Landroid/content/IntentFilter;")),
    ),
)

private object ChatPostureFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroidx/lifecycle/l0;", "Lkb1/a;"),
    filters = listOf(
        methodCall(definingClass = "Lw6/h;", name = "a", parameters = listOf("Landroid/content/Context;")),
        methodCall(definingClass = "Lw6/k;", name = "<init>", parameters = listOf("Lw6/m;", "Landroid/content/Context;", "Lkotlin/coroutines/Continuation;")),
    ),
)

private object CurrentChatPostureFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("ZPF-DevicePostureInfo"),
        methodCall(definingClass = "Landroid/app/UiModeManager;", name = "getCurrentModeType"),
    ),
)

private const val MINI_CHAT_SERVICE = "com.zing.zalo.comm.chathead.minichat.ui.service.MiniChatService"

/** Lets the mini chat service hold the camera and microphone types it needs for the overlay's camera, video and voice. */
private val miniChatServiceTypesPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val services = document.getElementsByTagName("service")
            val service = (0 until services.length).map { services.item(it) as Element }
                .single { it.getAttribute("android:name") == MINI_CHAT_SERVICE }
            service.setAttribute("android:foregroundServiceType", "location|camera|microphone")
        }
    }
}

/**
 * Zalo starts the mini chat service with the untyped startForeground, which runs it as location only, so
 * Android revokes the overlay's camera and microphone once Zalo leaves the screen. The extension passes
 * every type the service holds the permission for.
 */
private fun hookMiniChatForeground(): MutableMethod {
    val calls = mutableClassDefBy("L${MINI_CHAT_SERVICE.replace('.', '/')};").methods.flatMap { method ->
        method.implementation?.instructions?.withIndex()?.filter { (_, ins) ->
            ins.opcode == Opcode.INVOKE_VIRTUAL &&
                ((ins as ReferenceInstruction).reference as MethodReference).let {
                    it.name == "startForeground" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/app/Notification;")
                }
        }?.map { method to it } ?: emptyList()
    }
    check(calls.size == 1) { "MiniChatService: expected one startForeground call, found ${calls.size}" }
    val (method, call) = calls.single()
    val ins = call.value as FiveRegisterInstruction
    method.addInstruction(call.index,
        "invoke-static {v${ins.registerC}, v${ins.registerD}, v${ins.registerE}}, " +
            "$CHAT_HEAD_ACTION->startMiniChatForeground(Landroid/app/Service;ILandroid/app/Notification;)V")
    method.removeInstruction(call.index + 1)
    return method
}

/**
 * The service starts before a fresh install has granted camera or microphone, so it keeps types without
 * them and Android cuts the camera a few seconds after the grant. The extension re-promotes the service at
 * the start of the permission result, while the translucent activity is in the foreground (which is what
 * lets Android grant the new types) and before Zalo dispatches the result to the camera view.
 */
private fun hookMiniChatPermissionResult(): MutableMethod {
    val method = mutableClassDefBy("Lcom/zing/zalo/comm/chathead/minichat/ui/MiniChatRequestPermissionActivity;")
        .methods.single {
            it.name == "onRequestPermissionsResult" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I", "[Ljava/lang/String;", "[I")
        }
    method.addInstruction(0, "invoke-static {}, $CHAT_HEAD_ACTION->onMiniChatPermissionResult()V")
    return method
}

/**
 * The mini chat's overlay window is never resized for the soft keyboard, so ChatFrameLayout keeps the
 * keyboard height it last measured; the extension requests a layout when the keyboard visibility changes.
 * Hooks each constructor right after its FrameLayout super call: `this` is initialized there and still in
 * p0, which the constructor later reuses as a scratch register.
 */
private fun hookChatFrame(): List<MutableMethod> {
    val frame = mutableClassDefBy("Lcom/zing/zalo/ui/chat/ChatFrameLayout;")
    val constructors = frame.methods.filter { it.name == "<init>" && it.implementation != null }
    check(constructors.isNotEmpty()) { "ChatFrameLayout: no constructor with an implementation" }
    constructors.forEach { ctor ->
        val superCalls = ctor.implementation!!.instructions.withIndex().filter { (_, ins) ->
            ins.opcode == Opcode.INVOKE_DIRECT &&
                ((ins as ReferenceInstruction).reference as MethodReference).let {
                    it.definingClass == "Landroid/widget/FrameLayout;" && it.name == "<init>"
                }
        }
        check(superCalls.size == 1) { "ChatFrameLayout: expected one FrameLayout super call, found ${superCalls.size}" }
        ctor.addInstruction(superCalls.single().index + 1,
            "invoke-static {p0}, $MINI_CHAT_KEYBOARD->attach(Landroid/view/View;)V")
    }
    return constructors
}

/**
 * The mini chat's mixed theme gives the pinned-message banner its dark fill in light mode; the extension
 * re-resolves the background right after the constructor sets it. `setBackground` is called on the banner
 * itself (a ModulesView subclass), in a register the constructor may have moved `this` into, so the hook
 * uses that call's receiver register.
 */
private fun hookPinBanner(): MutableMethod {
    val banner = mutableClassDefBy("Lcom/zing/zalo/pinboard/PinTopicBanner;")
    val bannerHooks = banner.methods.filter { it.name == "<init>" && it.implementation != null }.flatMap { ctor ->
        ctor.implementation!!.instructions.withIndex().filter { (_, ins) ->
            ins.opcode == Opcode.INVOKE_VIRTUAL &&
                (ins as ReferenceInstruction).reference.toString() ==
                "Lcom/zing/zalo/uidrawing/ModulesView;->setBackground(Landroid/graphics/drawable/Drawable;)V"
        }.map { Triple(ctor, it.index, (it.value as FiveRegisterInstruction).registerC) }
    }
    check(bannerHooks.size == 1) { "PinTopicBanner: expected one setBackground call, found ${bannerHooks.size}" }
    val (bannerCtor, bannerIndex, bannerRegister) = bannerHooks.single()
    check(bannerRegister <= 15) { "PinTopicBanner: setBackground receiver is in v$bannerRegister, above v15" }
    bannerCtor.addInstruction(bannerIndex + 1,
        "invoke-static {v$bannerRegister}, $MINI_CHAT_THEME->pinBanner(Landroid/view/View;)V")
    return bannerCtor
}

@Suppress("unused")
val chatHeadsPatch = patch(
    name = "Chat heads instead of Android bubbles",
    description = "Uses Zalo's overlay chat heads instead of native Android bubbles on Android 11 and newer.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, miniChatServiceTypesPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES)
        check(ChatModeFlagsFingerprint.matchAll(1..1).size == 1)
        val initializer = ChatModeFlagsFingerprint.method
        val instructions = initializer.implementation!!.instructions.toList()
        check(initializer.implementation!!.registerCount >= 2)
        val legacyFlag = "${initializer.definingClass}->a:Z"
        val nativeFlag = "${initializer.definingClass}->b:Z"
        check(instructions.count { it.opcode == Opcode.SPUT_BOOLEAN && (it as ReferenceInstruction).reference.toString() == legacyFlag } == 1)
        check(instructions.count { it.opcode == Opcode.SPUT_BOOLEAN && (it as ReferenceInstruction).reference.toString() == nativeFlag } == 1)
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(returnIndex == instructions.lastIndex)
        initializer.addInstructionsWithLabels(returnIndex, """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1e
            if-lt v0, v1, :zalo_original_chat_mode
            const/4 v0, 0x1
            sput-boolean v0, $legacyFlag
            const/4 v0, 0x0
            sput-boolean v0, $nativeFlag
        """.trimIndent(), ExternalLabel("zalo_original_chat_mode", instructions[returnIndex]))

            check(MiniChatReceiverFingerprint.matchAll(1..1).size == 1)
            val service = MiniChatReceiverFingerprint.method
            check(service.implementation!!.registerCount == 3)
            val receiverIndex = service.implementation!!.instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/content/Context;->registerReceiver(Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;"
            }
            check(receiverIndex >= 0)
            service.addInstructionsWithLabels(receiverIndex,
                "invoke-static {p0, v1, v0}, $CHAT_HEAD_ACTION->registerMiniChatReceiver(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)V")
            service.removeInstruction(receiverIndex + 1)

            check(CurrentChatPostureFingerprint.matchAll(1..1).size == 1)
            val posture = CurrentChatPostureFingerprint.method
            check(posture.implementation!!.registerCount == 19)
            val postureInstructions = posture.implementation!!.instructions.toList()
            val flowIndices = postureInstructions.indices.filter { index ->
                val call = (postureInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                postureInstructions[index].opcode == Opcode.INVOKE_STATIC &&
                    call?.parameterTypes == listOf("Landroid/content/Context;") &&
                    index > 0 && (postureInstructions[index - 1] as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/lang/Object;->getClass()Ljava/lang/Class;"
            }
            check(flowIndices.size == 1)
            val flowIndex = flowIndices.single()
            check((postureInstructions[flowIndex] as FiveRegisterInstruction).registerC == 1)
            posture.addInstructionsWithLabels(flowIndex, """
                invoke-static {v1}, $CHAT_HEAD_ACTION->canObservePosture(Landroid/content/Context;)Z
                move-result v0
                if-nez v0, :zalo_observe_posture
                return-void
            """.trimIndent(), ExternalLabel("zalo_observe_posture", postureInstructions[flowIndex]))

            registerHooks(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, initializer, service, posture, hookPinBanner(), hookMiniChatForeground(), hookMiniChatPermissionResult(), *hookChatFrame().toTypedArray())
            return@execute
    }
}