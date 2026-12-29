/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.music.utils.fix.streamingdata

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.music.utils.playservice.is_9_15_or_greater
import app.morphe.patches.shared.misc.request.HTTP_REQUEST_CLASS_TYPE
import app.morphe.patches.shared.misc.request.NetFetchStartFetchTaskFingerprint
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val MEDIA = "Lcom/google/android/libraries/youtube/media/interfaces/"
private const val CALLBACKS = "${MEDIA}PlaybackControllerCallbacks;"
private const val EXO = "Landroidx/media3/exoplayer/ExoPlayer;"
private const val LOOPER = "Landroid/os/Looper;"
private const val ERROR = "${MEDIA}QoeError;"
private const val FALLBACK = "${MEDIA}FallbackConfig;"
private const val STUCK = "android.stuck.buffering"
private const val REQUEST = "Lapp/morphe/extension/shared/patches/MediaHttpRequest;"
private const val BUFFERING = "Lapp/morphe/extension/shared/spoof/MusicBuffering;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"

private fun Method.code() = implementation?.instructions?.asSequence() ?: emptySequence()
private fun Method.calls() = code().mapNotNull { it.getReference<MethodReference>() }
private fun Method.reads() = code().filter { it.opcode == Opcode.IGET_OBJECT }
    .mapNotNull { it.getReference<FieldReference>() }
private fun MethodReference.getter(result: String) = parameterTypes.isEmpty() && returnType == result
private fun MethodReference.parametersMatch(vararg types: String) =
    parameterTypes.size == types.size && types.indices.all { parameterTypes[it].toString() == types[it] }

private fun Method.parameterWords() = parameterTypes.size + parameterTypes.count {
    it.toString() == "J" || it.toString() == "D"
}

private fun MutableClass.entry(name: String) = methods.single { it.name == name }.also {
    check(it.implementation != null && !AccessFlags.STATIC.isSet(it.accessFlags)) { "Missing instance body: $it" }
}

private fun MutableClass.bridge(name: String, result: String, registers: Int, body: String): MutableMethod {
    check(methods.none { it.name == name }) { "Duplicate $name" }
    return ImmutableMethod(
        type, name, emptyList(), result, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null, null, MutableMethodImplementation(registers),
    ).toMutable().apply { addInstructionsWithLabels(0, body) }
}

private class PlayerGraph(context: BytecodePatchContext) {
    val wrapper: MutableClass
    val coordinator: ClassDef
    val implementation: ClassDef
    val prepare: MutableMethod

    init {
        val wrappers = mutableListOf<String>()
        val coordinators = mutableListOf<ClassDef>()
        val players = mutableListOf<ClassDef>()
        val workers = mutableListOf<Method>()
        context.classDefForEach { owner ->
            if (owner.superclass == CALLBACKS) wrappers.add(owner.type)
            if (EXO in owner.interfaces) players.add(owner)
            if (owner.superclass == "Landroid/os/HandlerThread;") {
                workers.addAll(owner.methods.filter { method ->
                    method.returnType == "V" && method.parameterTypes.size == 1 && method.code().any {
                        it.getReference<StringReference>()?.string == "AndroidFwPlayer: ISE preparing video"
                    }
                })
            }
            if (owner.instanceFields.any { it.type == EXO } && owner.methods.any { method ->
                    method.code().any { it.getReference<StringReference>()?.string == STUCK }
                }
            ) coordinators.add(owner)
        }

        wrapper = context.mutableClassDefBy(wrappers.single())
        val worker = workers.single()
        prepare = context.mutableClassDefBy(worker.definingClass).methods.single { it == worker }
        coordinator = coordinators.single()
        implementation = players.single { player ->
            player.methods.any { method ->
                method.name == "<init>" && method.calls().any {
                    it.parameterTypes.firstOrNull()?.toString() == "Landroid/os/Handler;" &&
                        it.returnType.startsWith("[") && it.definingClass in coordinator.interfaces
                }
            }
        }
    }
}

private class PlayerAccess(context: BytecodePatchContext, graph: PlayerGraph, fatal: Method) {
    private val coordinator = graph.coordinator
    private val player = coordinator.instanceFields.single { it.type == EXO }

    // Follow the same selected-context read as the coordinator's time getters. A queued controller
    // can share the coordinator and ExoPlayer with the current controller, but not this identity.
    private val reads = coordinator.methods.filter { it.getter("J") }.flatMap { it.reads() }.distinct()
    private val holders = reads.filter { it.definingClass == coordinator.type }
    private val contexts = reads.filter { field -> holders.any { it.type == field.definingClass } }
    private val source = fatal.reads().distinct().single { field ->
        field.definingClass == graph.wrapper.type && contexts.any { it.type == field.type }
    }
    // Music copies the load's playback-session object to both player implementations. The
    // framework request's event sink, on the other hand, can be a shared no-op listener.
    private val session = context.classDefBy(source.type).instanceFields.single {
        it.type == STRING && AccessFlags.FINAL.isSet(it.accessFlags)
    }
    private val selected = contexts.single { it.type == source.type }
    private val holder = holders.single { it.type == selected.definingClass }
    private val owner = context.classDefBy(source.type).instanceFields.let { fields ->
        fields.singleOrNull { it.type == coordinator.type } ?: fields.single { it.type in coordinator.interfaces }
    }

    init {
        for (reference in listOf(owner, holder, selected, player, session)) {
            val field = context.classDefBy(reference.definingClass).instanceFields.single {
                it.name == reference.name && it.type == reference.type
            }
            check(AccessFlags.PUBLIC.isSet(field.accessFlags)) { "Inaccessible playback field: $field" }
        }
    }

    private val methods = generateSequence(graph.implementation) { definition ->
        definition.superclass?.takeUnless { it == OBJECT }?.let { context.classDefBy(it) }
    }.flatMap { it.methods }.toList()

    private val playing = methods.single { method ->
        method.getter("Z") && method.code().any { it is NarrowLiteralInstruction && it.narrowLiteral == 3 } &&
            method.calls().count { it.getter("Z") } == 1
    }
    private val ready = playing.calls().single { it.getter("Z") }.name
    private val state = playing.calls().first { it.getter("I") }.name
    private val info = methods.first { it.name == state && it.getter("I") }
        .reads().single { it.type.startsWith("L") }.type
    private val duration = methods.single { method ->
        method.getter("J") && method.code().any { it is WideLiteralInstruction && it.wideLiteral == Long.MIN_VALUE + 1 }
    }.name
    private val position = methods.single { method ->
        method.getter("J") && method.name != duration && method.calls().any {
            it.returnType == "J" && it.parametersMatch(info)
        }
    }.name
    // The interface getter returns the internal playback thread, not the application thread
    // required by getCurrentPosition and friends. Follow ExoPlayer's own thread check.
    private val implementation = graph.implementation.type
    private val applicationLooper = graph.implementation.methods.single { method ->
        method.code().any {
            it.getReference<StringReference>()?.string?.startsWith("Player is accessed on the wrong thread.") == true
        }
    }.reads().single { it.definingClass == implementation && it.type == LOOPER }.also { field ->
        check(graph.implementation.instanceFields.any {
            it.name == field.name && it.type == LOOPER && AccessFlags.PUBLIC.isSet(it.accessFlags)
        })
    }

    private val loadOwner = """
        iget-object v0, p0, $source
        if-eqz v0, :missing
        iget-object v1, v0, $owner
        instance-of v2, v1, ${coordinator.type}
        if-eqz v2, :missing
        check-cast v1, ${coordinator.type}
    """

    fun sourceBridge(wrapper: MutableClass) = wrapper.bridge("patch_bufferingSource", OBJECT, 2, """
        iget-object v0, p0, $source
        if-eqz v0, :missing
        iget-object v0, v0, $session
        :missing
        return-object v0
    """)

    fun looperBridge(wrapper: MutableClass) = wrapper.bridge("patch_bufferingLooper", LOOPER, 4, """
        $loadOwner
        iget-object v1, v1, $player
        instance-of v2, v1, $implementation
        if-eqz v2, :missing
        check-cast v1, $implementation
        iget-object v0, v1, $applicationLooper
        return-object v0
        :missing
        const/4 v0, 0x0
        return-object v0
    """)

    fun positionBridge(wrapper: MutableClass) = wrapper.bridge("patch_bufferingPosition", "J", 8, """
        $loadOwner
        iget-object v2, v1, $holder
        if-eqz v2, :missing
        iget-object v2, v2, $selected
        if-ne v0, v2, :missing
        iget-object v1, v1, $player
        instance-of v2, v1, $implementation
        if-eqz v2, :missing
        check-cast v1, $implementation
        iget-object v2, v1, $applicationLooper
        invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;
        move-result-object v0
        if-ne v0, v2, :missing
        invoke-interface {v1}, $EXO->$state()I
        move-result v0
        const/4 v2, 0x2
        if-ne v0, v2, :missing
        invoke-interface {v1}, $EXO->$ready()Z
        move-result v0
        if-eqz v0, :missing
        invoke-interface {v1}, $EXO->$duration()J
        move-result-wide v2
        const-wide/16 v4, 0x0
        cmp-long v0, v2, v4
        if-lez v0, :missing
        invoke-interface {v1}, $EXO->$position()J
        move-result-wide v5
        const-wide/16 v0, 0x0
        cmp-long v4, v5, v0
        if-ltz v4, :missing
        sub-long/2addr v2, v5
        const-wide/16 v0, 0x7d0
        cmp-long v4, v2, v0
        if-lez v4, :missing
        return-wide v5
        :missing
        const-wide/16 v0, -0x1
        return-wide v0
    """)
}

private fun MutableClass.errorBridge(fatal: Method) = bridge("patch_bufferingError", "V", 6, """
    new-instance v0, $ERROR
    const-string v1, "$STUCK"
    new-instance v2, Ljava/util/ArrayList;
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V
    invoke-direct {v0, v1, v2}, $ERROR-><init>(Ljava/lang/String;Ljava/util/ArrayList;)V
    new-instance v1, $FALLBACK
    const v2, 0x186a0
    const/4 v3, 0x0
    invoke-direct {v1, v2, v3, v3, v3}, $FALLBACK-><init>(IZZZ)V
    invoke-virtual {p0, v0, v1}, $fatal
    return-void
""")

private fun BytecodePatchContext.errorListener(prepare: Method): Method =
    prepare.reads().filter {
        it.definingClass == prepare.definingClass && it.type.startsWith("L") && '/' !in it.type
    }.map { it.type }.distinct().flatMap { classDefBy(it).methods.asSequence() }.single { method ->
        method.parametersMatch("I", "I") && method.returnType == "Z" && method.code().any {
            it.getReference<StringReference>()?.string?.startsWith("AndroidFwPlayer: error [prepared=") == true
        }
    }

private fun Method.fatalMarker(error: String): MethodReference =
    code().windowed(3).mapNotNull { (branch, mark, dispatch) ->
        if (branch.opcode != Opcode.IF_LT || mark.opcode != Opcode.INVOKE_VIRTUAL ||
            dispatch.opcode != Opcode.INVOKE_VIRTUAL
        ) return@mapNotNull null

        val mutation = mark.getReference<MethodReference>()!!
        val report = dispatch.getReference<MethodReference>()!!
        mutation.takeIf {
            it.definingClass == error && it.getter("V") && report.definingClass == definingClass &&
                report.parametersMatch(error, "I") && report.returnType == "V" &&
                (mark as FiveRegisterInstruction).registerC == (dispatch as FiveRegisterInstruction).registerD
        }
    }.single()

private class FrameworkPreparation(context: BytecodePatchContext, private val prepare: MutableMethod) {
    private val worker = context.mutableClassDefBy(prepare.definingClass)
    private val request = prepare.parameterTypes.single().toString()
    private val code = prepare.implementation!!.instructions.toList()
    private val store = code.indices.single { index ->
        code[index].opcode == Opcode.IPUT_OBJECT && code[index].getReference<FieldReference>()?.type == request
    }
    private val current = code[store].getReference<FieldReference>()!!
    private val self = (code[store] as TwoRegisterInstruction).registerB
    private val ise = code.indexOfFirst {
        it.getReference<StringReference>()?.string == "AndroidFwPlayer: ISE preparing video"
    }
    private val load = (ise + 1 until code.size).first { code[it].opcode == Opcode.IGET_OBJECT }
    private val historical = code[load].getReference<FieldReference>()!!
    private val receiverType = historical.type
    private val session = context.classDefBy(request).instanceFields.single { it.type == STRING }
    private val active = worker.entry("<init>").reads().single { it.type == receiverType }
    private val owner = worker.instanceFields.single { it.type == active.definingClass }
    private val report = code[load + 3].getReference<MethodReference>()!!
    private val error = report.parameterTypes.single().toString()
    private val errorListener = context.errorListener(prepare)
    private val marker = errorListener.fatalMarker(error)
    private val data = code.indices.single { index ->
        val call = code[index].getReference<MethodReference>() ?: return@single false
        code[index].opcode == Opcode.INVOKE_INTERFACE && call.returnType == "V" &&
            call.parameterTypes.size == 4 && call.parameterTypes.take(3).map { it.toString() } ==
            listOf("Landroid/content/Context;", "Landroid/net/Uri;", "Ljava/util/Map;")
    }
    private val attach = (store + 1 until data).single { index ->
        val call = code[index].getReference<MethodReference>() ?: return@single false
        val field = code[index - 1].getReference<FieldReference>() ?: return@single false
        code[index].opcode == Opcode.INVOKE_DIRECT && call.definingClass == worker.type &&
            code[index - 1].opcode == Opcode.IGET_OBJECT && field.definingClass == request &&
            call.parametersMatch(field.type) && call.returnType == "V"
    }
    private val view = code[attach - 1].getReference<FieldReference>()!!
    private val setView = code[attach].getReference<MethodReference>()!!
    private val temp = (code[attach] as FiveRegisterInstruction).registerD
    private val wrapper = context.mutableClassDefBy(owner.type)
    private val activeView = wrapper.instanceFields.single { it.type == view.type }
    private val build = wrapper.methods.single { method ->
        method.code().any { it.opcode == Opcode.IPUT_OBJECT && it.getReference<FieldReference>() == view }
    }
    private val viewStore = build.code().indexOfFirst { it.getReference<FieldReference>() == view }
    private val viewWrite = build.getInstruction<TwoRegisterInstruction>(viewStore)
    private val viewLoad = build.getInstruction<TwoRegisterInstruction>(viewStore - 1)
    private val receiver = ImmutableField(
        request, "patch_loadReceiver", receiverType, AccessFlags.PUBLIC.value, null, emptySet(), emptySet(),
    ).toMutable()
    private val requestClass = context.mutableClassDefBy(request)
    private val listener = context.mutableClassDefBy(errorListener.definingClass)
    private val prepared = listener.methods.single { method ->
        AccessFlags.PUBLIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parametersMatch(code[data].getReference<MethodReference>()!!.definingClass) &&
            method.code().any { it.opcode == Opcode.IPUT_BOOLEAN } &&
            method.calls().any { it.definingClass == listener.type && it.parameterTypes == method.parameterTypes }
    }
    private val workerRead = prepared.getInstruction<TwoRegisterInstruction>(0)

    // Snapshot the decision once. The handoff window can expire inside setDataSource.
    private val deferred = ImmutableField(
        worker.type, "patch_deferredView", "Z", AccessFlags.PRIVATE.value, null, emptySet(), emptySet(),
    ).toMutable()
    private val begin = worker.bridge("patch_beginPreparation", "V", 2, """
        iget-object v0, p0, $current
        iget-object v0, v0, $session
        invoke-static {v0}, $BUFFERING->isRecovering($OBJECT)Z
        move-result v0
        iput-boolean v0, p0, $deferred
        return-void
    """)

    // prepareAsync connects any pre-set surface immediately. Exo can still own that surface
    // during a fallback. Attach it from onPrepared, before the native seek/start, only if the
    // original view and load are still current. A later stock setMediaView always wins.
    private val attachPrepared = worker.bridge("patch_attachPreparedView", "V", 4, """
        iget-boolean v0, p0, $deferred
        if-eqz v0, :done
        const/4 v0, 0x0
        iput-boolean v0, p0, $deferred
        iget-object v0, p0, $current
        if-eqz v0, :done
        iget-object v1, p0, $owner
        iget-object v2, v1, $active
        iget-object v1, v0, $receiver
        if-ne v1, v2, :done
        iget-object v1, p0, $owner
        iget-object v1, v1, $activeView
        iget-object v0, v0, $view
        if-eqz v0, :done
        if-ne v0, v1, :done
        invoke-direct {p0, v0}, $setView
        :done
        return-void
    """)

    init {
        check(AccessFlags.PRIVATE.isSet(prepare.accessFlags) && !AccessFlags.STATIC.isSet(prepare.accessFlags))
        check(requestClass.instanceFields.none { it.name == receiver.name })
        check(viewLoad.opcode == Opcode.IGET_OBJECT && viewLoad.getReference<FieldReference>() == activeView)
        check(viewLoad.registerA == viewWrite.registerA && viewWrite.registerA != viewWrite.registerB)
        val reuse = build.getInstruction<TwoRegisterInstruction>(viewStore + 1)
        check(reuse.opcode == Opcode.IGET_OBJECT && reuse.registerA == viewWrite.registerA)
        check(workerRead.opcode == Opcode.IGET_OBJECT &&
            workerRead.getReference<FieldReference>()?.type == worker.type)
        check(AccessFlags.PUBLIC.isSet(activeView.accessFlags))
        check(worker.instanceFields.none { it.name == deferred.name })
        check(current.definingClass == worker.type && historical.definingClass == worker.type)
        check(store < attach && data + 2 < ise && code.any {
            it.getReference<StringReference>()?.string == "android.fw.ise"
        })
        val async = code[data + 1]
        check(async.opcode == Opcode.INVOKE_INTERFACE && async.getReference<MethodReference>()!!.getter("V"))
        check(async.getReference<MethodReference>()!!.definingClass == code[data].getReference<MethodReference>()!!
            .definingClass)
        check((async as FiveRegisterInstruction).registerC == (code[data] as FiveRegisterInstruction).registerC)
        check((code[attach] as FiveRegisterInstruction).registerC == self && temp != self)
        val viewRead = code[attach - 1] as TwoRegisterInstruction
        check(viewRead.registerA == temp && viewRead.registerB == temp)
        for (index in listOf(attach + 1, data + 2)) {
            check(code[index].opcode == Opcode.IGET_OBJECT)
            val read = code[index] as TwoRegisterInstruction
            check(read.registerA == temp && read.registerB == self)
        }
        check((code[load] as TwoRegisterInstruction).registerB == self)
        check(code[load + 1].opcode == Opcode.NEW_INSTANCE && code[load + 2].opcode == Opcode.INVOKE_DIRECT)
        val constructor = code[load + 2].getReference<MethodReference>()!!
        check(constructor.definingClass == error && constructor.name == "<init>" &&
            constructor.parametersMatch("Ljava/lang/String;", "J", "Ljava/lang/Throwable;"))
        check(code[load + 3].opcode == Opcode.INVOKE_INTERFACE && report.definingClass == receiverType &&
            report.returnType == "V")
        val call = code[load + 3] as FiveRegisterInstruction
        check(call.registerC == (code[load] as TwoRegisterInstruction).registerA)
        check(call.registerD == (code[load + 2] as FiveRegisterInstruction).registerC)
    }

    // Keep the retry guard until the entire nested preparation returns, including setMediaView
    // and the remaining stock calls in the same try block. Any of them can throw another ISE.
    private val failure = ImmutableMethod(
        worker.type, "patch_failedPreparation", listOf(ImmutableMethodParameter(error, null, null)),
        "V", AccessFlags.PRIVATE.value, null, null, MutableMethodImplementation(5),
    ).toMutable().apply {
        check(worker.methods.none { it.name == name })
        addInstructionsWithLabels(0, """
            iget-boolean v0, p0, $deferred
            if-eqz v0, :stock
            iget-object v0, p0, $current
            iget-object v1, v0, $session
            invoke-static {v0, v1}, $BUFFERING->retryPreparation($OBJECT$OBJECT)Z
            move-result v2
            if-eqz v2, :terminal
            invoke-direct {p0, v0}, $prepare
            invoke-static {v0}, $BUFFERING->finishPreparation($OBJECT)V
            return-void
            :terminal
            invoke-static {v0}, $BUFFERING->finishPreparation($OBJECT)V
            iget-object v1, v0, $receiver
            invoke-virtual {p1}, $marker
            invoke-interface {v1, p1}, $report
            return-void
            :stock
            iget-object v0, p0, $historical
            invoke-interface {v0, p1}, $report
            return-void
        """)
    }

    fun install() {
        worker.instanceFields.add(deferred)
        worker.methods.addAll(listOf(begin, failure, attachPrepared))
        // Snapshot the real load recipient beside its view before the worker message is queued.
        // Neither the worker's constructor snapshot nor the optional reporting sink identifies it.
        requestClass.instanceFields.add(receiver)
        build.addInstructions(viewStore + 1, """
            iget-object v${viewWrite.registerA}, v${viewLoad.registerB}, $active
            iput-object v${viewWrite.registerA}, v${viewWrite.registerB}, $receiver
        """)
        prepared.addInstructions(1, "invoke-virtual {v${workerRead.registerA}}, $attachPrepared")

        // The catch overwrites the worker register when constructing the error. Keep the worker
        // in the old callback slot instead, passing the untouched stock error to the helper.
        val call = code[load + 3] as FiveRegisterInstruction
        prepare.replaceInstruction(load + 3, "invoke-direct {v${call.registerC}, v${call.registerD}}, $failure")
        prepare.replaceInstruction(load, "move-object v${call.registerC}, v$self")

        prepare.addInstructionsWithLabels(attach - 1, """
            iget-boolean v$temp, v$self, $deferred
            if-nez v$temp, :defer
            iget-object v$temp, v$self, $current
        """, ExternalLabel("defer", prepare.getInstruction(attach + 1)))
        prepare.addInstructions(store + 1, "invoke-virtual {v$self}, $begin")
    }
}

private fun BytecodePatchContext.prepareHooks(): () -> Unit {
    val graph = PlayerGraph(this)
    val wrapper = graph.wrapper
    val fatal = wrapper.entry("onFatalError")
    check(fatal.parametersMatch(ERROR, FALLBACK) && fatal.returnType == "V")
    check(classDefBy(ERROR).methods.any {
        it.name == "<init>" && it.parametersMatch("Ljava/lang/String;", "Ljava/util/ArrayList;")
    })
    check(classDefBy(FALLBACK).methods.any { it.name == "<init>" && it.parametersMatch("I", "Z", "Z", "Z") })
    val invalidators = listOf(wrapper.entry("close"), wrapper.entry("onReloadPlayerResponse"), fatal)
    val framework = FrameworkPreparation(this, graph.prepare)
    val access = PlayerAccess(this, graph, fatal)
    val bridges = listOf(
        access.sourceBridge(wrapper), access.looperBridge(wrapper), access.positionBridge(wrapper),
        wrapper.errorBridge(fatal),
    )

    val create = mutableClassDefBy("${MEDIA}MediaFetchController\$CppProxy;").entry("createPlaybackController")
    val parameters = create.parameterTypes.map { it.toString() }
    check(parameters.first() == CALLBACKS && parameters[7] == "${MEDIA}NetFetch;")
    check(parameters[12] == "${MEDIA}LiveVideoDetails;")
    check(parameters.take(13).none { it == "J" || it == "D" })
    check(create.implementation!!.registerCount >= create.parameterWords() + 3)

    val start = NetFetchStartFetchTaskFingerprint.method
    check(REQUEST in mutableClassDefBy(HTTP_REQUEST_CLASS_TYPE).interfaces)
    val callback = mutableClassDefBy("${MEDIA}NetFetchCallbacks\$CppProxy;")
    val body = callback.entry("onBodyData")
    val http = callback.entry("onHttpResponse")
    val finish = callback.entry("onDone")
    check(body.parameterTypes.first().toString() == "Ljava/nio/ByteBuffer;")
    check(finish.parametersMatch(ERROR, "Z"))
    check(http.parameterTypes.first().toString() == "${MEDIA}HttpResponse;")
    check(classDefBy("${MEDIA}HttpResponse;").methods.any { it.name == "getStatus" && it.getter("I") })
    check(http.implementation!!.registerCount in (http.parameterWords() + 2)..16)

    return {
        wrapper.interfaces.add("Lapp/morphe/extension/shared/spoof/MusicBuffering\$Player;")
        wrapper.methods.addAll(bridges)
        framework.install()
        invalidators.forEach { it.addInstructions(0, "invoke-static/range {p0 .. p0}, $BUFFERING->close($OBJECT)V") }

        // A live stream can legitimately wait for its next segment while the position is fixed.
        create.addInstructionsWithLabels(0, """
            move-object/from16 v0, p13
            if-nez v0, :stock
            move-object/from16 v0, p1
            move-object/from16 v1, p8
            invoke-static {v0, v1}, $BUFFERING->link($OBJECT$OBJECT)V
        """, ExternalLabel("stock", create.getInstruction(0)))
        start.addInstructions(0, "invoke-static/range {p0 .. p2}, $BUFFERING->start($OBJECT$REQUEST$OBJECT)V")
        http.addInstructions(0, """
            invoke-virtual {p1}, ${MEDIA}HttpResponse;->getStatus()I
            move-result v0
            invoke-static {p0, v0}, $BUFFERING->http(${OBJECT}I)V
        """)
        body.addInstructions(0, "invoke-static/range {p0 .. p1}, $BUFFERING->body(${OBJECT}Ljava/nio/ByteBuffer;)V")
        finish.addInstructions(0, "invoke-static/range {p0 .. p2}, $BUFFERING->finish($OBJECT${OBJECT}Z)V")
    }
}

internal fun BytecodePatchContext.installMusicBufferingHooks() {
    if (!is_9_15_or_greater || !packageMetadata.versionName.startsWith("9.")) {
        printWarn("Native buffering detection requires Music 9.15 or later in the 9.x series")
        return
    }

    val install = try {
        prepareHooks()
    } catch (error: Exception) {
        printWarn("Skipping native buffering detection: unsupported player layout (${error.message})")
        return
    }
    install()
}
