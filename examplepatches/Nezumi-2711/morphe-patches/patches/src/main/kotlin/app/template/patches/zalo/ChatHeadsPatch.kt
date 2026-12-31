package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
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

private const val HOST_FRAME_LAYOUT = "Lcom/zing/zalo/comm/chathead/minichat/ui/container/HostFrameLayout;"
private const val CONTACT_PROFILE = "Lcom/zing/zalo/control/ContactProfile;"
private val CALL_ACTIVITIES = listOf("Lzm/voip/ui/incall/ZmInCallActivity;", "Lzm/voip/ui/incall/GroupCallActivity;")

/** The single funnel for the start and stop of Zalo's screens and both call screens. */
private object ScreenTrackerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "Landroid/app/Activity;", "J"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Landroid/app/Activity;", "J"), returnType = "V"),
    ),
    custom = { _, classDef -> !classDef.isExtensionClass() },
)

private class MiniChatStartRunnableFingerprint(flag: FieldReference) : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_BOOLEAN, definingClass = flag.definingClass, name = flag.name, type = flag.type),
        methodCall(definingClass = "L${MINI_CHAT_SERVICE.replace('.', '/')};", name = "b", parameters = emptyList(), returnType = "V"),
    ),
    custom = { _, classDef -> !classDef.isExtensionClass() },
)

private class MiniChatNotifierFingerprint(flag: FieldReference) : Fingerprint(
    returnType = "Z",
    parameters = listOf(CONTACT_PROFILE, "L", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_BOOLEAN, definingClass = flag.definingClass, name = flag.name, type = flag.type),
        string("KILL_CHAT_HEAD_COUNT"),
    ),
    custom = { _, classDef -> !classDef.isExtensionClass() },
)

private fun MutableMethod.booleanReads(): List<Pair<Int, FieldReference>> =
    implementation?.instructions?.withIndex()?.filter { it.value.opcode == Opcode.SGET_BOOLEAN }
        ?.map { it.index to (it.value as ReferenceInstruction).reference as FieldReference } ?: emptyList()

/**
 * A call minimised to picture-in-picture is paused but never stopped, so Zalo stays "in the foreground"
 * and hides mini chat. The extension tracks that state and overrides what mini chat sees: its reads of
 * the background flag and the chat head show/hide call.
 */
private fun hookMiniChatInCall(): List<MutableMethod> {
    val hostReads = mutableClassDefBy(HOST_FRAME_LAYOUT).methods
        .filter { it.parameterTypes.isEmpty() && it.returnType == "V" && it.booleanReads().isNotEmpty() }
    check(hostReads.size == 1 && hostReads.single().booleanReads().size == 1) {
        "HostFrameLayout: expected one method with one boolean read, found ${hostReads.size}"
    }
    val host = hostReads.single()
    val flag = host.booleanReads().single().second

    val serviceDestroy = mutableClassDefBy("L${MINI_CHAT_SERVICE.replace('.', '/')};").methods
        .single { it.name == "onDestroy" && it.parameterTypes.isEmpty() }
    val destroyCode = serviceDestroy.implementation!!.instructions.toList()
    val controllers = destroyCode.zipWithNext().mapNotNull { (get, call) ->
        if (get.opcode != Opcode.SGET_OBJECT || call.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
        val field = (get as ReferenceInstruction).reference as FieldReference
        field.takeIf { ((call as ReferenceInstruction).reference as MethodReference).definingClass == it.type }
    }
    check(controllers.size == 1) { "MiniChatService.onDestroy: expected one controller field, found ${controllers.size}" }
    val controller = controllers.single()

    val controllerClass = mutableClassDefBy(controller.type)
    val shows = controllerClass.methods.filter {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
    }
    check(shows.size == 1) { "${controller.type}: expected one (Z)V method, found ${shows.size}" }
    val show = shows.single()
    check(controllerClass.methods.count { it.name == "i" && it.returnType == "V" && it.parameterTypes.isEmpty() } == 1) {
        "${controller.type}: collapse method i()V not found"
    }

    check(ScreenTrackerFingerprint.matchAll(1..1).size == 1)
    val tracker = ScreenTrackerFingerprint.method

    val runnableFingerprint = MiniChatStartRunnableFingerprint(flag)
    check(runnableFingerprint.matchAll(1..1).size == 1)
    val notifierFingerprint = MiniChatNotifierFingerprint(flag)
    check(notifierFingerprint.matchAll(1..1).size == 1)
    val notifiers = mutableClassDefBy(notifierFingerprint.method.definingClass).methods.filter { method ->
        method.booleanReads().any { it.second.toString() == flag.toString() }
    }
    check(notifiers.size == 2 && notifiers.all { it.parameterTypes.firstOrNull()?.toString() == CONTACT_PROFILE }) {
        "Mini chat notifier: expected two methods reading $flag, found ${notifiers.size}"
    }

    val flagReaders = listOf(host, runnableFingerprint.method) + notifiers
    flagReaders.forEach { method ->
        val reads = method.booleanReads().filter { it.second.toString() == flag.toString() }
        check(reads.size == 1) { "${method.definingClass}->${method.name}: expected one $flag read, found ${reads.size}" }
        val index = reads.single().first
        val register = (method.implementation!!.instructions[index] as OneRegisterInstruction).registerA
        method.addInstructions(index + 1, """
            invoke-static/range {v$register .. v$register}, $MINI_CHAT_CALL->isAppInBackground(Z)Z
            move-result v$register
        """.trimIndent())
    }

    show.addInstructions(0, """
        invoke-static {p1}, $MINI_CHAT_CALL->isVisible(Z)Z
        move-result p1
    """.trimIndent())

    val pipChanges = CALL_ACTIVITIES.map { activity ->
        val method = mutableClassDefBy(activity).methods.single {
            it.name == "onPictureInPictureModeChanged" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Landroid/content/res/Configuration;")
        }
        method.addInstruction(0,
            "invoke-static/range {p0 .. p1}, $MINI_CHAT_CALL->onPictureInPictureChanged(Landroid/app/Activity;Z)V")
        method
    }
    tracker.addInstruction(0,
        "invoke-static/range {p0 .. p1}, $MINI_CHAT_CALL->onScreenTracked(ILandroid/app/Activity;)V")

    val controllerGet = "sget-object p0, ${controller.definingClass}->${controller.name}:${controller.type}"
    fillStub(MINI_CHAT_CALL, "setVisible", 2, """
        $controllerGet
        invoke-virtual {p0, p1}, ${controller.type}->${show.name}(Z)V
        return-void
    """)
    fillStub(MINI_CHAT_CALL, "collapse", 1, """
        $controllerGet
        invoke-virtual {p0}, ${controller.type}->i()V
        return-void
    """)

    return flagReaders + show + pipChanges + tracker
}

/** Zalo's light/dark switch: sets the theme of the application, its themed context and the current screen. */
private object ThemeSwitchFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I", "Ljava/util/ArrayList;", "Z"),
    filters = listOf(
        string("onFirstSetupThemeChanged %d->%d"),
        string("onThemeChanged to theme %d"),
    ),
)

/** Zalo's setTheme calls stay in place, because Custom accent color matches them. */
private fun hookThemeSwitch(): MutableMethod {
    check(ThemeSwitchFingerprint.matchAll(1..1).size == 1)
    val method = ThemeSwitchFingerprint.method
    val calls = method.implementation!!.instructions.withIndex().filter { (_, ins) ->
        ins.opcode == Opcode.INVOKE_VIRTUAL &&
            (ins as ReferenceInstruction).reference.toString() == "Landroid/content/Context;->setTheme(I)V"
    }.map { it.index to it.value as FiveRegisterInstruction }
    check(calls.size == 2) { "Theme switch: expected 2 setTheme calls, found ${calls.size}" }
    calls.asReversed().forEach { (index, ins) ->
        method.addInstruction(index + 1, "invoke-static {v${ins.registerC}, v${ins.registerD}}, " +
            "$MINI_CHAT_THEME->onThemeSet(Landroid/content/Context;I)V")
    }
    return method
}

private const val MINI_CHAT_FRAME = "Lcom/zing/zalo/comm/chathead/minichat/ui/UpArrowLayout;"
private val WINDOW_SIZED_SCREENS = listOf("FixUsableHeightFrameLayout", "FixUsableHeightRelativeLayout")
    .map { "Lcom/zing/zalo/ui/widget/layout/$it;" }

/** Replaces every `View.[name]` call on the frame's children with the extension's [hook]; same registers. */
private fun MutableMethod.replaceChildCalls(name: String, hook: String, count: Int) {
    val calls = implementation!!.instructions.withIndex().filter { (_, ins) ->
        ins.opcode == Opcode.INVOKE_VIRTUAL &&
            ((ins as ReferenceInstruction).reference as MethodReference).let {
                it.definingClass == "Landroid/view/View;" && it.name == name
            }
    }.map { it.index to it.value as FiveRegisterInstruction }
    check(calls.size == count) { "UpArrowLayout: expected $count View.$name calls, found ${calls.size}" }
    calls.forEach { (index, ins) ->
        val registers = listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG)
            .take(ins.registerCount).joinToString { "v$it" }
        val ints = "I".repeat(ins.registerCount - 1)
        replaceInstruction(index, "invoke-static {$registers}, $COMPACT_MINI_CHAT->$hook(Landroid/view/View;$ints)V")
    }
}

/**
 * Compact mini chat (issue 131): the extension insets, rounds and handles taps around the children of the mini
 * chat's frame, and fits the screens that otherwise size themselves from the window. Everything stays as Zalo has
 * it while the switch is off.
 */
private fun hookCompactMiniChat(): List<MutableMethod> {
    val frame = mutableClassDefBy(MINI_CHAT_FRAME)
    fun frameMethod(name: String) = frame.methods.single { it.name == name && it.implementation != null }

    val measure = frameMethod("onMeasure").apply { replaceChildCalls("measure", "measureChild", 1) }
    val layout = frameMethod("onLayout").apply { replaceChildCalls("layout", "layoutChild", 2) }

    val draw = frameMethod("drawChild")
    draw.addInstruction(0, "invoke-static {p0, p1, p2}, " +
        "$COMPACT_MINI_CHAT->clip(Landroid/view/View;Landroid/graphics/Canvas;Landroid/view/View;)V")

    val touch = frameMethod("onTouchEvent")
    val superTouch = touch.implementation!!.instructions.single { it.opcode == Opcode.INVOKE_SUPER }
    touch.addInstructionsWithLabels(0, """
        invoke-static {p0, p1}, $COMPACT_MINI_CHAT->isOutsideTap(Landroid/view/ViewGroup;Landroid/view/MotionEvent;)Z
        move-result v0
        if-nez v0, :zalo_frame_click
    """.trimIndent(), ExternalLabel("zalo_frame_click", superTouch))

    // Its only register holds `this` until the field is read over it, so the body is rewritten with one more.
    val pointTo = frameMethod("getPointTo")
    val pointBody = pointTo.implementation!!
    val pointInstructions = pointBody.instructions.toList()
    check(pointInstructions.map { it.opcode } == listOf(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT)) {
        "UpArrowLayout: unexpected getPointTo body"
    }
    val pointField = (pointInstructions.first() as ReferenceInstruction).reference
    MutableMethodImplementation::class.java.getDeclaredField("registerCount")
        .apply { isAccessible = true }.setInt(pointBody, 2)
    repeat(2) { pointTo.removeInstruction(0) }
    pointTo.addInstructions(0, """
        iget-object v0, p0, $pointField
        invoke-static {p0, v0}, $COMPACT_MINI_CHAT->pointTo(Landroid/view/View;Landroid/graphics/Point;)Landroid/graphics/Point;
        move-result-object v0
        return-object v0
    """.trimIndent())

    // The keyboard changes the frame's height, whichever screen it belongs to.
    val constructor = frameMethod("<init>")
    constructor.addInstruction(constructor.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID },
        "invoke-static {p0}, $MINI_CHAT_KEYBOARD->attach(Landroid/view/View;)V")

    val screens = WINDOW_SIZED_SCREENS.map { type ->
        val screen = mutableClassDefBy(type).methods.single { it.name == "onMeasure" }
        val superMeasure = screen.implementation!!.instructions.filter { it.opcode == Opcode.INVOKE_SUPER }
            .map { (it as ReferenceInstruction).reference.toString() }.distinct().single()
        screen.addInstructionsWithLabels(0, """
            invoke-static {p0, p1, p2}, $COMPACT_MINI_CHAT->fitHeight(Landroid/view/View;II)I
            move-result v0
            if-eqz v0, :zalo_window_size
            invoke-super {p0, p1, v0}, $superMeasure
            return-void
        """.trimIndent(), ExternalLabel("zalo_window_size", screen.implementation!!.instructions.first()))
        screen
    }

    return listOf(measure, layout, draw, touch, pointTo, constructor) + screens
}

@Suppress("unused")
val chatHeadsPatch = patch(
    name = "Chat heads instead of Android bubbles",
    description = "Uses Zalo's overlay chat heads instead of native Android bubbles on Android 11 and newer. " +
        "Nezumi's Settings has a switch for a smaller, rounded chat window.",
    default = true,
) {
    category("Notifications")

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

            registerHooks(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, initializer, service, posture, hookPinBanner(), hookMiniChatForeground(), hookMiniChatPermissionResult(), *hookChatFrame().toTypedArray(), *hookMiniChatInCall().toTypedArray())
            hookCompactMiniChat().forEach { registerTouched(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, it) }
            registerTouched(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, hookThemeSwitch())
            attachNezumiSettings("attachCompactMiniChat")
            return@execute
    }
}