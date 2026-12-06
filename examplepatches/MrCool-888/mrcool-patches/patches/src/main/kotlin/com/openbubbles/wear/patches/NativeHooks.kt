package com.openbubbles.wear.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction32x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

private const val APPLICATION = "Lcom/localob/messaging/app/LocalObApplication;"
private const val NOTIFICATIONS = "Lcom/localob/messaging/app/notifications/ChatNotifications;"
private const val NOTIFICATION_MANAGER = "Landroidx/core/app/NotificationManagerCompat;"
private const val EMBEDDED_HOOKS = "Lcom/openbubbles/wear/patch/EmbeddedHooks;"
private const val NATIVE_SEND_RETRY = "Lcom/openbubbles/wear/patch/NativeSendRetry;"

internal fun BytecodePatchContext.addSendTimeoutRetry() {
    val rust = "Lcom/localob/messaging/backend/rust/"
    val continuation = "Lkotlin/coroutines/Continuation;"
    val localMessage = "Lcom/localob/messaging/backend/db/Message;"
    val parameters = listOf("${rust}SharedPushStateHandle;", "${rust}MessageInst;", continuation)
    val nativeSend = ImmutableMethodReference("${rust}Rust_bridge_androidKt;", "sendMessage", parameters, "Ljava/lang/Object;")
    val retry = ImmutableMethodReference(NATIVE_SEND_RETRY,
        nativeSend.name, parameters.take(2) + localMessage + continuation, nativeSend.returnType)
    if (classDefBy(retry.definingClass).methods.none { it == retry && it.accessFlags and 0x9 == 0x9 }) {
        throw PatchException("Expected the native send retry hook")
    }
    val owner = mutableClassDefBy(
        "Lcom/localob/messaging/backend/rustpush/OutgoingContentMapper\$sendOne\$handOver\$1;",
    )
    val handover = owner.methods.single { signature(it) == "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;" }
    val instructions = handover.implementation?.instructions ?: throw PatchException("Missing native outgoing send body")
    val index = instructions.indices.singleOrNull { (instructions[it] as? ReferenceInstruction)?.reference == nativeSend }
        ?: throw PatchException("Expected one native send invocation in the outgoing message coroutine")
    val message = owner.instanceFields.single { it.name == "\$message" && it.type == localMessage }
    val adapter = ImmutableMethodReference(owner.type, "morpheSendWithRetry", parameters, nativeSend.returnType)
    // Read the live message from the native continuation without changing its register layout.
    val body = MethodImplementationBuilder(4).apply {
        addInstruction(BuilderInstruction21c(Opcode.CHECK_CAST, 3, ImmutableTypeReference(owner.type)))
        addInstruction(BuilderInstruction22c(Opcode.IGET_OBJECT, 0, 3, message))
        addInstruction(BuilderInstruction35c(Opcode.INVOKE_STATIC, 4, 1, 2, 0, 3, 0, retry))
        addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0))
        addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
    }
    owner.directMethods.add(MutableMethod(ImmutableMethod(
        owner.type, adapter.name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) }, adapter.returnType,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, emptySet(), emptySet(), body.methodImplementation,
    )))
    val invoke = instructions[index]
    val replacement = when {
        invoke.opcode == Opcode.INVOKE_STATIC && invoke is Instruction35c && invoke.registerCount == parameters.size ->
            BuilderInstruction35c(invoke.opcode, invoke.registerCount, invoke.registerC, invoke.registerD,
                invoke.registerE, invoke.registerF, invoke.registerG, adapter)
        invoke.opcode == Opcode.INVOKE_STATIC_RANGE && invoke is Instruction3rc && invoke.registerCount == parameters.size ->
            BuilderInstruction3rc(invoke.opcode, invoke.startRegister, invoke.registerCount, adapter)
        else -> throw PatchException("Unexpected register usage in native send invocation")
    }
    handover.replaceInstruction(index, replacement)
}

internal fun BytecodePatchContext.addRetryLabel() {
    val message = "Lcom/localob/messaging/backend/domain/Message;"
    val label = ImmutableMethodReference(NATIVE_SEND_RETRY, "sendingLabel", listOf(message), "Ljava/lang/String;")
    if (classDefBy(NATIVE_SEND_RETRY).methods.none { it == label && it.accessFlags and 0x9 == 0x9 }) {
        throw PatchException("Expected the native retry label hook")
    }
    val parameters = listOf(message, "Z", "Landroidx/compose/runtime/Composer;", "I")
    val footer = mutableClassDefBy("Lcom/localob/messaging/app/messaging/ConversationViewScreenKt;").methods
        .single { signature(it) == "DeliveryStatusText(${parameters.joinToString("")})V" && it.accessFlags and 0x8 != 0 }
    val implementation = footer.implementation ?: throw PatchException("Missing native delivery label body")
    val instructions = implementation.instructions
    val index = instructions.indices.singleOrNull {
        val instruction = instructions[it]
        instruction.opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "Sending\u2026"
    } ?: throw PatchException("Expected one Sending label in the outgoing delivery footer")
    val result = (instructions[index] as OneRegisterInstruction).registerA
    val messageRegister = implementation.registerCount - parameters.size
    footer.replaceInstruction(index, BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, messageRegister, 1, label))
    implementation.addInstruction(index + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, result))
}

internal fun BytecodePatchContext.skipBackendInRestartProcess() {
    val restart = "Lcom/openbubbles/wear/patch/RestartOpenBubblesActivity;"
    requireExactMethods(restart, listOf("isRestartProcess()Z"), classDefBy(restart).methods.map(::signature).toSet())
    val onCreate = mutableClassDefBy(APPLICATION).methods.single { signature(it) == "onCreate()V" }
    val implementation = onCreate.implementation ?: throw PatchException("LocalObApplication.onCreate() has no bytecode")
    val instructions = implementation.instructions
    val superCall = instructions.firstOrNull() as? ReferenceInstruction
    val end = instructions.last()
    if (implementation.registerCount <= 1 || superCall?.opcode != Opcode.INVOKE_SUPER ||
        superCall.reference.toString() != "Landroid/app/Application;->onCreate()V" || end.opcode != Opcode.RETURN_VOID) {
        throw PatchException("Unexpected native application startup")
    }
    onCreate.addInstructionsWithLabels(1, """
        invoke-static {}, $restart->isRestartProcess()Z
        move-result v0
        if-nez v0, :skip_backend
    """.trimIndent(), ExternalLabel("skip_backend", end))
}

private val startHook = ImmutableMethodReference(
    EMBEDDED_HOOKS, "start", listOf("Landroid/content/Context;"), "V",
)
private val prepareNotificationHook = ImmutableMethodReference(
    EMBEDDED_HOOKS, "prepareNotification",
    listOf("Landroid/content/Context;", "Landroid/app/Notification;"), "V",
)
private val alertHook = ImmutableMethodReference(
    EMBEDDED_HOOKS,
    "onNotificationPosted",
    listOf("Landroid/content/Context;", "Landroid/app/Notification;", "Z"),
    "V",
)

/** Adds only the two native lifecycle hooks; all instructions are fingerprinted before mutation. */
internal fun BytecodePatchContext.addEmbeddedHooks() {
    requireHookMethod("start(Landroid/content/Context;)V")
    requireHookMethod("prepareNotification(Landroid/content/Context;Landroid/app/Notification;)V")
    requireHookMethod("onNotificationPosted(Landroid/content/Context;Landroid/app/Notification;Z)V")
    val app = classDefBy(APPLICATION)
    val onCreate = app.methods.filter { signature(it) == "onCreate()V" }
    if (onCreate.size != 1) throw PatchException("Expected one native LocalObApplication.onCreate()V")
    val mutableAppMethod = mutableClassDefBy(APPLICATION).methods.single { signature(it) == "onCreate()V" }
    val appImpl = mutableAppMethod.implementation ?: throw PatchException("LocalObApplication.onCreate() has no bytecode")
    val returns = appImpl.instructions.indices.filter { appImpl.instructions[it].opcode == Opcode.RETURN_VOID }
    if (returns.size != 1) throw PatchException("Expected one LocalObApplication.onCreate() return")
    val (backendIndex, contextRegister) = backendStartTarget(appImpl.instructions)
    if (backendIndex >= returns.single()) {
        throw PatchException("Expected one native backend start call before LocalObApplication.onCreate() returns")
    }
    // Optimized code reuses p0; use the Context operand of the verified native call.
    appImpl.addInstruction(backendIndex + 1,
        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, contextRegister, 1, startHook))

    val notificationMethods = classDefBy(NOTIFICATIONS).methods.filter {
        it.name == "post" && it.parameterTypes.map(CharSequence::toString) ==
            listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z") && it.returnType == "V"
    }
    if (notificationMethods.size != 1) throw PatchException("Expected one ChatNotifications.post(Context,String,boolean)")
    if (notificationMethods.single().accessFlags and 0x0a != 0x02) {
        throw PatchException("ChatNotifications.post must remain a private instance method")
    }
    val mutableNotifications = mutableClassDefBy(NOTIFICATIONS)
    val mutablePost = mutableNotifications.methods.single { signature(it) ==
        "post(Landroid/content/Context;Ljava/lang/String;Z)V" }
    injectConversationNotifyHook(mutableNotifications, mutablePost)
}

private fun BytecodePatchContext.requireHookMethod(required: String) {
    val methods = classDefBy(EMBEDDED_HOOKS).methods
    if (methods.count { signature(it) == required && it.accessFlags and 0x9 == 0x9 } != 1) {
        throw PatchException("Expected one public static EmbeddedHooks->$required")
    }
}

internal fun injectConversationNotifyHook(owner: MutableClass, originalMethod: MutableMethod) {
    var method = originalMethod
    val implementation = method.implementation ?: throw PatchException("ChatNotifications.post has no bytecode")
    val (index, notificationRegister) = conversationNotifyTarget(implementation.instructions)
    val registerCount = implementation.registerCount
    // Keep the actual parameters above every original register: the optimizer may reuse old p slots.
    method = allocateRegisters(owner, method, 7)
    val grownImplementation = method.implementation ?: throw PatchException("Expanded ChatNotifications.post has no bytecode")
    parameterShiftInstructions(registerCount).forEachIndexed { offset, instruction ->
        grownImplementation.addInstruction(offset, instruction)
    }
    val shiftedNotifyIndex = index + 4
    val additions = preservedAlertHookInstructions(registerCount, notificationRegister)
    additions.forEachIndexed { offset, instruction -> grownImplementation.addInstruction(shiftedNotifyIndex + 1 + offset, instruction) }
    // Android copies notification extras during notify(), so link dismissals before posting.
    val prepare = preservedAlertHookInstructions(registerCount, notificationRegister).take(2) +
        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, registerCount, 2, prepareNotificationHook)
    prepare.forEachIndexed { offset, instruction -> grownImplementation.addInstruction(shiftedNotifyIndex + offset, instruction) }
}

internal fun allocateRegisters(owner: MutableClass, method: MutableMethod, extraRegisters: Int): MutableMethod {
    if (extraRegisters <= 0) throw PatchException("Additional method registers must be positive")
    val implementation = method.implementation ?: throw PatchException("Cannot expand a method without bytecode")
    val expandedImplementation = growImplementation(implementation, extraRegisters)
    val source = ImmutableMethod(
        method.definingClass, method.name, method.parameters, method.returnType, method.accessFlags,
        method.annotations, method.hiddenApiRestrictions, expandedImplementation,
    )
    val replacement = MutableMethod(source)
    val methods = if (method.accessFlags and 0x8 != 0 || method.accessFlags and 0x2 != 0) owner.directMethods
        else owner.virtualMethods
    if (!methods.remove(method) || !methods.add(replacement)) {
        throw PatchException("Could not replace ChatNotifications.post with expanded register file")
    }
    return replacement
}

internal fun growImplementation(
    implementation: com.android.tools.smali.dexlib2.iface.MethodImplementation,
    extraRegisters: Int,
): ImmutableMethodImplementation {
    if (extraRegisters <= 0) throw PatchException("Additional method registers must be positive")
    return ImmutableMethodImplementation(
        implementation.registerCount + extraRegisters,
        implementation.instructions,
        implementation.tryBlocks,
        implementation.debugItems,
    )
}

internal fun parameterShiftInstructions(oldRegisterCount: Int): List<BuilderInstruction> {
    if (oldRegisterCount < 4) throw PatchException("ChatNotifications.post has an invalid parameter register layout")
    val oldStart = oldRegisterCount - 4
    val newStart = oldRegisterCount + 3
    return listOf(
        moveObject(oldStart, newStart),
        moveObject(oldStart + 1, newStart + 1),
        moveObject(oldStart + 2, newStart + 2),
        move(oldStart + 3, newStart + 3),
    )
}

internal fun preservedAlertHookInstructions(oldRegisterCount: Int, notificationRegister: Int): List<BuilderInstruction> = listOf(
    moveObject(oldRegisterCount, oldRegisterCount + 4),
    moveObject(oldRegisterCount + 1, notificationRegister),
    move(oldRegisterCount + 2, oldRegisterCount + 6),
    BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, oldRegisterCount, 3, alertHook),
)

internal fun backendStartTarget(instructions: List<Instruction>): Pair<Int, Int> {
    val calls = instructions.mapIndexedNotNull { index, instruction ->
        if (instruction.calls("Lcom/localob/messaging/app/service/BackendForegroundService\$Companion;", "start",
                listOf("Landroid/content/Context;"), "V")) index to instruction else null
    }
    if (calls.size != 1) throw PatchException("Expected one native backend start invocation")
    val (index, instruction) = calls.single()
    val context = when {
        instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction is Instruction35c && instruction.registerCount == 2 -> instruction.registerD
        instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE && instruction is RegisterRangeInstruction && instruction.registerCount == 2 -> instruction.startRegister + 1
        else -> throw PatchException("Unsupported native backend start invocation")
    }
    return index to context
}

internal fun conversationNotifyTarget(instructions: List<Instruction>): Pair<Int, Int> {
    val notifyCalls = instructions.mapIndexedNotNull { index, instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        if (instruction.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
            reference?.definingClass == NOTIFICATION_MANAGER && reference.name == "notify" &&
            reference.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/app/Notification;") &&
            reference.returnType == "V") index to instruction else null
    }
    if (notifyCalls.size != 2) throw PatchException("Expected conversation and summary notification calls")
    val (index, call) = notifyCalls.first()
    val notificationRegister = when (call) {
        is Instruction35c -> if (call.registerCount == 3) call.registerE else null
        is RegisterRangeInstruction -> if (call.registerCount == 3) call.startRegister + 2 else null
        else -> null
    } ?: throw PatchException("Unsupported conversation notification call")
    return index to notificationRegister
}

private fun moveObject(destination: Int, source: Int): BuilderInstruction = when {
    destination <= 255 -> BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, destination, source)
    else -> BuilderInstruction32x(Opcode.MOVE_OBJECT_16, destination, source)
}

private fun move(destination: Int, source: Int): BuilderInstruction = when {
    destination <= 255 -> BuilderInstruction22x(Opcode.MOVE_FROM16, destination, source)
    else -> BuilderInstruction32x(Opcode.MOVE_16, destination, source)
}

private fun Instruction.calls(owner: String, name: String, parameters: List<String>, returnType: String): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.definingClass == owner && reference.name == name &&
        reference.parameterTypes.map(CharSequence::toString) == parameters && reference.returnType == returnType
}

private fun signature(method: com.android.tools.smali.dexlib2.iface.Method): String =
    "${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
