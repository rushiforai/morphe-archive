/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-16.
 */
package app.morphe.patches.music.interaction.downloads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.Utils.printInfo
import app.morphe.util.Utils.printWarn
import app.morphe.util.addFreeRegisters
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val BOUNDARY = "Lapp/morphe/extension/music/patches/downloads/StreamShuffleBoundary;"
private const val MODEL = $$"Lapp/morphe/extension/music/patches/downloads/StreamShuffleBoundary$Model;"
private const val RESTRICT = "$BOUNDARY->restrictRadio(Ljava/lang/Object;)Z"
private const val OPTIONAL = "Lj\$/util/Optional;"
private const val EMPTY = "$OPTIONAL->empty()$OPTIONAL"
private const val RESTORED = $$"Lapp/morphe/extension/music/patches/downloads/StreamShuffleBoundary$RestoredPlaylist;"
private const val OBJECT = "Ljava/lang/Object;"
private const val LIST = "Ljava/util/List;"
private const val REGISTRY = "Lcom/google/protobuf/ExtensionRegistryLite;"
internal const val COMMIT_SHUFFLE_PLAYLIST = "rvxCommitShufflePlaylist"

private data class BoundaryAbi(
    val selector: String, val modeOwner: String, val restoreOwner: String, val explicitRadio: String,
)

private val boundaryAbis = mapOf(
    "9.50.51" to BoundaryAbi("Liaz;", "Ljsf;", "Lidg;", "M"),
    "9.45.51" to BoundaryAbi("Lhzm;", "Ljor;", "Libp;", "L"),
    "9.40.51" to BoundaryAbi("Liag;", "Liyp;", "Lich;", "L"),
    "9.15.51" to BoundaryAbi("Lnxf;", "Loar;", "Lofq;", "F"),
    "8.30.54" to BoundaryAbi("Lnjc;", "Lnmn;", "Lnrs;", "C"),
    "8.28.54" to BoundaryAbi("Lnhv;", "Lnlg;", "Lnqk;", "B"),
    "8.12.54" to BoundaryAbi("Lnaz;", "Lnei;", "Lnix;", "A"),
)

private fun Method.body() = implementation!!.instructions.toList()
private fun Instruction.text() = getReference<StringReference>()?.string
private fun Instruction.field() = getReference<FieldReference>()
private fun Instruction.call() = getReference<MethodReference>()

private fun MutableClass.addBoundaryField(name: String, fieldType: String) =
    ImmutableField(type, name, fieldType, AccessFlags.PRIVATE.value or AccessFlags.VOLATILE.value,
        null, emptySet(), emptySet()).also { instanceFields.add(it.toMutable()) }

private fun List<Instruction>.enumConstant(label: String, type: String): FieldReference {
    val name = indices.single { this[it].text() == label }
    return checkNotNull(drop(name + 1).first { it.opcode == Opcode.SPUT_OBJECT }.field()).also {
        check(it.definingClass == type && it.type == type) { "unrecognized enum constant $label" }
    }
}

private fun Method.readsAutoplay() = implementation?.instructions?.any { it.text() == "autoplay_enabled" } == true

/** Prepare every stock hook before changing any method, so an unfamiliar ABI keeps stock behavior. */
internal fun BytecodePatchContext.prepareStreamShuffleBoundary(
    queue: MutableClass,
    apply: Method,
    panelId: FieldReference,
    cursor: MethodReference,
    primarySize: MethodReference,
    row: MethodReference,
    stockShuffle: MutableMethod,
): (() -> Unit)? = try {
    val abi = checkNotNull(boundaryAbis[packageMetadata.versionName]) { "unknown local queue ABI" }
    val selector = mutableClassDefBy(abi.selector)
    val installSelector = prepareRadioAdmission(selector, queue, row)
    val installMode = prepareShuffleMode(queue, apply, abi.modeOwner)
    val shuffle = stockShuffle.body()
    val baseline = checkNotNull(shuffle[(shuffle[1] as BuilderOffsetInstruction).target.location.index + 5].field())
    val retireIdentity = prepareShuffleIdentityRetirement(queue, baseline, abi.explicitRadio, panelId.definingClass)
    val installLocalShuffle = prepareCompleteLocalShuffle(queue, stockShuffle, baseline)

    val install: () -> Unit = {
        queue.interfaces.add(MODEL)
        val playlist = queue.addBoundaryField("rvxShufflePlaylist", panelId.type)
        val localOverride = installLocalShuffle?.invoke()
        val retireBaseline = localOverride?.let {
            """
            iget-boolean v1, p0, $it
            if-eqz v1, :cleared
            iput-boolean v0, p0, $it
            iput-object v0, p0, $baseline
            :cleared
            """
        }.orEmpty()
        val resetLocalShuffle = localOverride?.let { "const/4 v0, 0x0\niput-boolean v0, p0, $it" }.orEmpty()
        val clear = "rvxClearShufflePlaylist"
        queue.addDownloadsBridge(clear, emptyList(), "V", 3, """
            const/4 v0, 0x0
            iput-object v0, p0, $playlist
            $retireBaseline
            return-void
        """)
        retireIdentity("${queue.type}->$clear()V")
        queue.addDownloadsBridge(COMMIT_SHUFFLE_PLAYLIST, listOf(panelId.definingClass), "V", 3, """
            const/4 v0, 0x0
            if-eqz p1, :record
            iget-object v0, p1, $panelId
            :record
            iput-object v0, p0, $playlist
            $resetLocalShuffle
            return-void
        """)
        queue.addDownloadsBridge("rvxShuffleCommittedPlaylistId", emptyList(), panelId.type, 2, """
            iget-object v0, p0, $playlist
            return-object v0
        """)
        queue.addDownloadsBridge("rvxShufflePlaylistId", emptyList(), panelId.type, 4, """
            iget-object v0, p0, $playlist
            if-eqz v0, :not_primary
            invoke-virtual {p0}, $cursor
            move-result v1
            if-ltz v1, :not_primary
            const/4 v2, 0x0
            invoke-virtual {p0, v2}, $primarySize
            move-result v2
            if-lt v1, v2, :in_playlist
            :not_primary
            const/4 v0, 0x0
            :in_playlist
            return-object v0
        """)
        installMode()
        installSelector()
    }
    install
} catch (failure: Exception) {
    printWarn("Downloads: automatic shuffle boundary not hooked on Music ${packageMetadata.versionName}: " +
        failure.message)
    null
}

private fun prepareShuffleIdentityRetirement(
    queue: MutableClass, baseline: FieldReference, radioName: String, panelType: String,
): (String) -> Unit {
    check(baseline.definingClass == queue.type && baseline.type == LIST)
    // The small native baseline reset is also called during panel updates. Hook only the full queue reset.
    val clearBaseline = queue.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" && method.implementation?.let {
            val steps = it.instructions
            steps.size > 2 && steps[0].opcode == Opcode.MONITOR_ENTER && steps[1].isConstant(0, 0) &&
                steps[2].opcode == Opcode.IPUT_OBJECT && steps[2].field() == baseline
        } == true
    }
    val reset = queue.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" && method.implementation?.let {
            val steps = it.instructions
            steps.first().opcode == Opcode.MONITOR_ENTER &&
                steps.any { step -> step.call() == clearBaseline } &&
                steps.any { step ->
                    step.opcode == Opcode.INVOKE_SUPER && step.call()?.let { call ->
                        call.definingClass == queue.superclass && call.name == method.name &&
                            call.parameterTypes.isEmpty() && call.returnType == "V"
                    } == true
                }
        } == true
    }
    val radio = queue.methods.single {
        it.name == radioName && it.returnType == "V" && it.parameterTypes.size == 2 &&
            it.parameterTypes.first() == panelType
    }
    val steps = radio.body()
    val remove = steps.indices.single { index ->
        steps[index].call()?.let {
            it.definingClass == queue.superclass && it.parameterTypes == listOf("I", "I", "I") && it.returnType == "V"
        } == true
    }
    val removeCall = steps[remove] as FiveRegisterInstruction
    val receiver = radio.implementation!!.registerCount - radio.parameterTypes.size - 1
    val insertsRadio = steps.drop(remove + 2).any { step ->
        step.call()?.let {
            it.returnType == "V" && (it.definingClass == queue.type && it.parameterTypes == listOf("I", "I", LIST) ||
                it.definingClass == queue.superclass &&
                    it.parameterTypes == listOf("I", "I", "Ljava/util/Collection;"))
        } == true
    }
    check(steps[remove].opcode == Opcode.INVOKE_VIRTUAL && removeCall.registerC == receiver &&
        steps[remove + 1].opcode == Opcode.IGET_OBJECT && insertsRadio &&
        steps.take(remove).count { it.opcode == Opcode.IF_LEZ } == 2 &&
        reset.implementation!!.registerCount <= 16 && receiver < 16) { "unrecognized explicit radio replacement" }

    return { clear ->
        reset.addInstructionsAtControlFlowLabel(1, "invoke-virtual {p0}, $clear")
        radio.addInstruction(remove, "invoke-virtual {p0}, $clear")
        printInfo("Downloads: native shuffle identity retirement $reset / $radio")
    }
}

/** A fully loaded saved playlist can use the stock whole-lane permutation and its paired local undo. */
private fun prepareCompleteLocalShuffle(
    queue: MutableClass, shuffle: MutableMethod, baseline: FieldReference,
): (() -> FieldReference)? = try {
    val code = shuffle.body()
    val receiver = shuffle.implementation!!.registerCount - 2
    val forced = code[1] as BuilderOffsetInstruction
    val local = forced.target.location.index
    val typeLoad = code[local] as TwoRegisterInstruction
    val stockType = checkNotNull(code[local + 1].field())
    check(code.first().opcode == Opcode.MONITOR_ENTER &&
        (code.first() as OneRegisterInstruction).registerA == receiver &&
        forced.opcode == Opcode.IF_NEZ && (forced as OneRegisterInstruction).registerA == receiver + 1 &&
        code[2].opcode == Opcode.IGET_OBJECT && (code[2] as TwoRegisterInstruction).registerA == receiver + 1 &&
        typeLoad.opcode == Opcode.IGET_OBJECT && typeLoad.registerB == receiver &&
        code[local + 1].opcode == Opcode.SGET_OBJECT && stockType.type == stockType.definingClass &&
        code[local + 3].opcode == Opcode.NEW_INSTANCE && code[local + 5].opcode == Opcode.IPUT_OBJECT &&
        baseline.definingClass == queue.type && baseline.type == LIST && receiver + 1 < 16
    ) { "unrecognized stock local Shuffle On branch" }

    val undo = queue.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.implementation?.instructions?.any { it.text() == "requestServerUnshuffle" } == true
    }
    val undoCode = undo.body()
    val owner = undo.implementation!!.registerCount - 1
    val stockChoice = undoCode[5] as BuilderOffsetInstruction
    val restore = stockChoice.target.location.index
    val clearIndex = (restore + 1 until restore + 5).single {
        undoCode[it].opcode == Opcode.IPUT_OBJECT && undoCode[it].field() == baseline
    }
    val clearBaseline = undoCode[clearIndex] as TwoRegisterInstruction
    val contains = (restore + 1 until undoCode.size).first {
        undoCode[it].call()?.toString() == "$LIST->contains($OBJECT)Z"
    }
    val containsCall = undoCode[contains] as FiveRegisterInstruction
    val match = (contains + 1 until undoCode.size).first {
        val compare = undoCode[it] as? TwoRegisterInstruction
        compare?.opcode == Opcode.IF_EQ && compare.registerA == 4 && compare.registerB == 6
    }
    check(undoCode[0].opcode == Opcode.MONITOR_ENTER &&
        (undoCode[0] as OneRegisterInstruction).registerA == owner &&
        stockChoice.opcode == Opcode.IF_NEZ && (stockChoice as OneRegisterInstruction).registerA == 0 &&
        undoCode[4].isConstant(1, 0) && undoCode[restore].opcode == Opcode.IGET_OBJECT &&
        undoCode[restore].field() == baseline && (undoCode[restore] as TwoRegisterInstruction).registerA == 0 &&
        clearBaseline.registerA == 1 && clearBaseline.registerB == owner &&
        owner in 8..15 && containsCall.registerC == 0 && containsCall.registerD == 3 &&
        undoCode.subList(restore, contains).none { it.writes(7) } &&
        undoCode.subList(contains + 1, match).any { it.isConstant(6, -1) }
    ) { "unrecognized stock local Shuffle Off branch" }

    val install: () -> FieldReference = {
        val localOverride = queue.addBoundaryField("rvxCompleteLocalShuffle", "Z")
        // The original force flag still wins. On the ordinary branch p1 is dead, and stock reuses it.
        shuffle.addInstructionsAtControlFlowLabel(2, """
            invoke-static {p0}, $BOUNDARY->shouldShuffleLocally($OBJECT)Z
            move-result p1
            iput-boolean p1, p0, $localOverride
            if-nez p1, :local_shuffle
        """, ExternalLabel("local_shuffle", shuffle.getInstruction(local)))

        // The native baseline stores the original row objects. Prefer identity so equal duplicates stay distinct.
        // If a native edit has replaced the row object, retain the stock equality fallback.
        undo.addInstructionsWithLabels(contains, """
            if-eqz v7, :stock_match
            const/4 v4, 0x0
            invoke-interface {v0}, $LIST->size()I
            move-result v5
            :scan
            if-ge v4, v5, :stock_match
            invoke-interface {v0, v4}, $LIST->get(I)$OBJECT
            move-result-object v6
            if-eq v3, v6, :found
            add-int/lit8 v4, v4, 0x1
            goto :scan
            :found
            const/4 v6, -0x1
            goto :restore_occurrence
        """, ExternalLabel("stock_match", undo.getInstruction(contains)),
            ExternalLabel("restore_occurrence", undo.getInstruction(match)))

        // Native inserts update the baseline, but removes do not. Reconcile the detached list before Undo
        // makes any structural changes, without touching the live queue or other shuffle paths.
        undo.addInstructionsWithLabels(clearIndex + 1, """
            if-eqz v7, :stock_cursor
            invoke-static {p0, v0}, $BOUNDARY->reconcileLocalShuffleUndo($OBJECT$LIST)V
        """, ExternalLabel("stock_cursor", undo.getInstruction(clearIndex + 1)))

        // v0 contains the stock capability and v1 is the stock null. v7 reaches the local row lookup unchanged.
        undo.addInstructionsWithLabels(5, """
            iget-boolean v7, p0, $localOverride
            if-eqz v7, :stock_undo
            iput-boolean v1, p0, $localOverride
            iget-object v2, p0, $baseline
            if-eqz v2, :stock_undo
            goto/16 :local_undo
        """, ExternalLabel("stock_undo", undo.getInstruction(5)),
            ExternalLabel("local_undo", undo.getInstruction(restore)))

        printInfo("Downloads: native complete stream Shuffle and Undo $shuffle / $undo")
        localOverride
    }
    install
} catch (failure: Exception) {
    printWarn("Downloads: complete stream Shuffle and Undo not hooked for ${queue.type}: ${failure.message}")
    null
}

private fun BytecodePatchContext.prepareShuffleMode(queue: MutableClass, apply: Method, owner: String): () -> Unit {
    val getter = classDefBy(owner).methods.single {
        it.name == "b" && it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
    }
    val enumType = classDefBy(getter.returnType)
    val shuffleAll = enumType.methods.single { it.name == "<clinit>" }.body().enumConstant("SHUFFLE_ALL", enumType.type)
    val code = apply.body()
    val cast = code.indices.single { index ->
        index >= 3 && code[index].opcode == Opcode.CHECK_CAST &&
            code[index].getReference<TypeReference>()?.type == owner &&
            code[index - 3].opcode == Opcode.IGET_OBJECT && code[index - 3].field()?.definingClass == queue.type &&
            code[index - 2].opcode == Opcode.INVOKE_INTERFACE && code[index - 1].opcode == Opcode.MOVE_RESULT_OBJECT
    }
    val load = code[cast - 3] as TwoRegisterInstruction
    val call = code[cast - 2] as FiveRegisterInstruction
    val provider = checkNotNull(code[cast - 3].field())
    val get = checkNotNull(code[cast - 2].call())
    val receiver = apply.implementation!!.registerCount - apply.parameterTypes.size - 1
    check(load.registerB == receiver && call.registerCount == 1 && call.registerC == load.registerA &&
        get.definingClass == provider.type && get.returnType == OBJECT &&
        (code[cast - 1] as OneRegisterInstruction).registerA == (code[cast] as OneRegisterInstruction).registerA &&
        code.drop(cast).any { it.opcode == Opcode.SGET_OBJECT && it.field() == shuffleAll }
    ) { "unrecognized live shuffle-state provider" }

    return {
        queue.addDownloadsBridge("rvxShuffleEnabled", emptyList(), "Z", 3, """
            iget-object v0, p0, $provider
            invoke-interface {v0}, $get
            move-result-object v0
            check-cast v0, $owner
            if-eqz v0, :not_shuffled
            invoke-virtual {v0}, $getter
            move-result-object v0
            sget-object v1, $shuffleAll
            if-ne v0, v1, :not_shuffled
            const/4 v0, 0x1
            return v0
            :not_shuffled
            const/4 v0, 0x0
            return v0
        """)
    }
}

private fun BytecodePatchContext.prepareRadioAdmission(
    selector: MutableClass, queue: MutableClass, row: MethodReference,
): () -> Unit {
    val resolver = selector.methods.single { it.returnType == OPTIONAL && it.readsAutoplay() }
    val command = mutableClassDefBy(resolver.parameterTypes.single().toString())
    val code = resolver.body()
    val registers = resolver.implementation!!.registerCount
    val entryKind = code.take(2).withIndex().single { (_, step) ->
        step.opcode == Opcode.IGET_OBJECT && step.field()?.definingClass == command.type
    }
    val kindRead = entryKind.value as TwoRegisterInstruction
    val kind = classDefBy(checkNotNull(entryKind.value.field()).type)
    val enumCode = kind.methods.single { it.name == "<clinit>" }.body()
    val autoplay = enumCode.enumConstant("AUTOPLAY", kind.type)
    val autonav = enumCode.enumConstant("AUTONAV", kind.type)
    val commandCode = command.methods.single { it.name == "<clinit>" }.body()
    val autoLoad = commandCode.indices.single { commandCode[it].field() == autonav }
    val autoCtor = commandCode[autoLoad + 1] as FiveRegisterInstruction
    val autoStore = commandCode[autoLoad + 2] as OneRegisterInstruction
    val autoCommand = checkNotNull(commandCode[autoLoad + 2].field())
    check(kindRead.registerB == registers - 1 && registers + 1 < 16 &&
        autoCtor.opcode == Opcode.INVOKE_DIRECT && commandCode[autoLoad + 1].call()?.let {
            it.definingClass == command.type && it.name == "<init>" && it.parameterTypes.first() == kind.type
        } == true && (commandCode[autoLoad] as OneRegisterInstruction).registerA == autoCtor.registerD &&
        autoStore.opcode == Opcode.SPUT_OBJECT && autoStore.registerA == autoCtor.registerC &&
        autoCommand.definingClass == command.type && autoCommand.type == command.type
    ) { "unrecognized native automatic navigation command" }

    val modelLoad = code.take(14).single { it.opcode == Opcode.IGET_OBJECT && it.field()?.type == queue.type }
    val modelRegister = (modelLoad as TwoRegisterInstruction).registerA
    val modelField = checkNotNull(modelLoad.field())
    val preferenceRead = code.indices.single { code[it].text() == "autoplay_enabled" }
    val radio = (preferenceRead + 1 until code.size).single { index ->
        val call = code[index] as? FiveRegisterInstruction
        code[index].call() == row && call != null && call.registerC == modelRegister &&
            code.take(8).any { it.isConstant(call.registerD, 1) } &&
            code.take(8).any { it.isConstant(call.registerE, 0) }
    }
    val sizeGate = code[radio - 2] as BuilderOffsetInstruction
    val autoplayGate = code[radio - 1] as BuilderOffsetInstruction
    val empty = autoplayGate.target.location.index
    val secondaryRow = code[radio] as FiveRegisterInstruction
    check(sizeGate.opcode == Opcode.IF_LEZ && autoplayGate.opcode == Opcode.IF_EQZ &&
        sizeGate.target.location.index == empty && empty > radio && code[empty].call()?.toString() == EMPTY &&
        code.subList(preferenceRead, radio).none { it.writes(secondaryRow.registerD) || it.writes(secondaryRow.registerE) }
    ) { "unrecognized native secondary lane admission" }

    val constructor = selector.methods.single { it.name == "<init>" && it.parameterTypes.first() == queue.type }
    val bind = constructor.body().indices.single { constructor.getInstruction(it).opcode == Opcode.RETURN_VOID }
    val selectorReceiver = constructor.implementation!!.registerCount - constructor.parameterTypes.size - 1
    val modelWrite = constructor.body().single { it.opcode == Opcode.IPUT_OBJECT && it.field() == modelField }
        as TwoRegisterInstruction
    check(modelWrite.registerB == selectorReceiver && modelWrite.registerA == selectorReceiver + 1 &&
        constructor.body().none { it.writes(modelWrite.registerA) } && modelWrite.registerA < 16
    ) { "unrecognized native local selector binding" }

    return {
        val activeSelector = queue.addBoundaryField("rvxShuffleSelector", selector.type)
        queue.addDownloadsBridge("rvxSetShuffleSelector", listOf(selector.type), "V", 2, """
            iput-object p1, p0, $activeSelector
            return-void
        """)
        constructor.addInstruction(bind,
            "invoke-virtual {p1, p0}, ${queue.type}->rvxSetShuffleSelector(${selector.type})V")
        queue.addDownloadsBridge("rvxShuffleHasAutomaticNext", emptyList(), "Z", 2, """
            iget-object v0, p0, $activeSelector
            if-eqz v0, :stock
            invoke-virtual {v0}, ${selector.type}->rvxHasAutomaticCandidate()Z
            move-result v0
            return v0
            :stock
            const/4 v0, 0x1
            return v0
        """)
        selector.addDownloadsBridge("rvxHasAutomaticCandidate", emptyList(), "Z", 2, """
            sget-object v0, $autoCommand
            invoke-virtual {p0, v0}, $resolver
            move-result-object v0
            invoke-virtual {v0}, $OPTIONAL->isPresent()Z
            move-result v0
            return v0
        """)

        // Stock reuses both the command parameter and the enum's register before considering lane 1.
        val (patched, prefix) = resolver.addFreeRegisters(2)
        val origin = registers
        val scratch = registers + 1
        patched.addInstructionsWithLabels(prefix + radio, """
            sget-object v$scratch, $autonav
            if-eq v$origin, v$scratch, :automatic
            sget-object v$scratch, $autoplay
            if-ne v$origin, v$scratch, :stock_radio
            :automatic
            invoke-static {v$modelRegister}, $RESTRICT
            move-result v$scratch
            if-nez v$scratch, :no_candidate
            :stock_radio
            nop
        """, ExternalLabel("no_candidate", patched.getInstruction(prefix + empty)))
        patched.addInstruction(prefix + entryKind.index + 1, "move-object v$origin, v${kindRead.registerA}")
        printInfo("Downloads: native stream shuffle boundary $resolver")
    }
}

private fun Instruction.isConstant(register: Int, value: Int): Boolean = opcode == Opcode.CONST_4 &&
    (this as OneRegisterInstruction).registerA == register && (this as NarrowLiteralInstruction).narrowLiteral == value

private fun Instruction.writes(register: Int): Boolean {
    val destination = (this as? OneRegisterInstruction)?.registerA ?: return false
    return opcode.setsRegister() && (destination == register || opcode.setsWideRegister() && destination + 1 == register)
}

/**
 * The saved queue state keeps the Watch Next response it was saved with (`currentWatchNextResponse`). Its playlist
 * panel names the playlist of the restored primary lane, as the panel of the first live commit does.
 *
 * The state's `watchNextTrackingParams` list is a different thing: opaque tracking tokens that stock only hands to
 * the server queue request. Parsing one as a Watch Next response ends in a truncated-message error.
 */
private class SavedResponse(val load: String, val toBytes: String)

/** The saved response is the only byte-string member of the state: its class declares one `()[B` converter. */
private fun BytecodePatchContext.savedResponse(state: String): SavedResponse {
    fun converter(type: String) = classDefByOrNull(type)?.methods?.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "[B"
    }

    val owner = classDefBy(state)
    val fromFields = owner.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.mapNotNull { field ->
        converter(field.type)?.let { SavedResponse("iget-object v1, p1, $field", "$it") }
    }
    val fromAccessors = owner.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
            method.name != "<init>" && method.returnType != "V"
    }.mapNotNull { method ->
        converter(method.returnType)?.let {
            SavedResponse("invoke-virtual {p1}, $method\nmove-result-object v1", "$it")
        }
    }
    return (fromFields + fromAccessors).singleOrNull() ?: error("unrecognized saved current Watch Next response")
}

/** Records the restored queue's playlist from the saved Watch Next response, never affecting stock restoration. */
internal fun BytecodePatchContext.prepareRestoredShufflePlaylist(
    queue: MutableClass, panelExtractor: MethodReference, protoDefault: FieldReference, parser: MethodReference,
): (() -> Unit)? = try {
    val abi = checkNotNull(boundaryAbis[packageMetadata.versionName])
    val restore = mutableClassDefBy(abi.restoreOwner).methods.single { method ->
        method.returnType == "V" && method.implementation?.instructions?.any {
            it.text() == "Restoration successful. Replacing queue contents. %s"
        } == true
    }
    val code = restore.body()
    val state = restore.parameterTypes.first().toString()
    val modelCast = code.indices.single { index ->
        code[index].opcode == Opcode.CHECK_CAST && code[index].getReference<TypeReference>()?.type == queue.type
    }
    val model = (code[modelCast] as OneRegisterInstruction).registerA
    val replacement = code[modelCast - 4].call()
    check(replacement?.let {
        it.returnType == "V" && it.parameterTypes.take(3) == listOf(LIST, LIST, "I")
    } == true && code[modelCast - 3].opcode == Opcode.IGET_OBJECT &&
        code[modelCast - 2].opcode == Opcode.INVOKE_INTERFACE &&
        code[modelCast - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
        (code[modelCast - 1] as OneRegisterInstruction).registerA == model) {
        "unrecognized restored native queue replacement"
    }

    val response = savedResponse(state)

    // The stock loop that copies the saved tracking tokens to the restored model marks the hook point: the queue
    // has been replaced and the model is live. Its token list is only used to find that point, never as data.
    val bytes = (modelCast + 4 until code.lastIndex - 1).single { index ->
        code[index].opcode == Opcode.CHECK_CAST && code[index].getReference<TypeReference>()?.type == "[B" &&
            code[index - 2].call()?.toString() == "$LIST->get(I)$OBJECT" &&
            code[index + 1].field()?.definingClass == queue.type &&
            code[index + 2].call()?.let { it.parameterTypes == listOf("[B") && it.returnType == "V" } == true
    }
    val listRegister = (code[bytes - 2] as FiveRegisterInstruction).registerC
    val read = (bytes - 3 downTo modelCast + 1).first { code[it].writes(listRegister) }
    val storage = code[read]
    val (snapshot, loadIndex) = when (storage.opcode) {
        Opcode.IGET_OBJECT -> {
            check(checkNotNull(storage.field()).definingClass == state)
            (storage as TwoRegisterInstruction).registerB to read
        }
        Opcode.MOVE_RESULT_OBJECT -> {
            val invoke = code[read - 1] as FiveRegisterInstruction
            val tokens = checkNotNull(invoke.call())
            check(invoke.opcode == Opcode.INVOKE_VIRTUAL && invoke.registerCount == 1 &&
                tokens.definingClass == state && tokens.parameterTypes.isEmpty()) { "invalid saved token accessor" }
            invoke.registerC to read - 1
        }
        else -> error("unknown saved token list load")
    }
    // At the listener's null check, the stock token list load is next on the fallthrough. Both operands are
    // live here even if an earlier exceptional branch reuses the snapshot register before throwing.
    val guardIndex = loadIndex - 1
    val listenerLoad = code[guardIndex - 1] as TwoRegisterInstruction
    val guard = code[guardIndex] as BuilderOffsetInstruction
    check(listenerLoad.opcode == Opcode.IGET_OBJECT && listenerLoad.registerB == model &&
        code[guardIndex - 1].field() == code[bytes + 1].field() &&
        guard.opcode == Opcode.IF_EQZ && (guard as OneRegisterInstruction).registerA == listenerLoad.registerA &&
        guard.target.location.index > bytes + 2 && model < 16 && snapshot < 16 &&
        snapshot != listenerLoad.registerA && snapshot != model) { "unrecognized restored root panel guard" }

    val install: () -> Unit = {
        val bridge = "rvxRecordRestoredShufflePlaylist"
        val commit = "${queue.type}->$COMMIT_SHUFFLE_PLAYLIST(${panelExtractor.returnType})V"
        queue.interfaces.add(RESTORED)

        // The only code stock runs before the extension: a field read and one call on the non-null saved state.
        // The extension owns every step that can fail and reports through the two bridges below.
        queue.addDownloadsBridge(bridge, listOf(state), "V", 4, """
            const/4 v0, 0x0
            ${response.load}
            if-eqz v1, :record
            invoke-virtual {v1}, ${response.toBytes}
            move-result-object v0
            :record
            invoke-static {p0, v0}, $BOUNDARY->restoreShufflePlaylist($OBJECT[B)V
            return-void
        """)
        queue.addDownloadsBridge("rvxParseRestoredPlaylist", listOf("[B"), OBJECT, 4, """
            sget-object v0, $protoDefault
            invoke-static {}, $REGISTRY->getGeneratedRegistry()$REGISTRY
            move-result-object v1
            invoke-static {v0, p1, v1}, $parser
            move-result-object v0
            check-cast v0, ${protoDefault.type}
            invoke-static {v0}, $panelExtractor
            move-result-object v0
            return-object v0
        """)
        queue.addDownloadsBridge("rvxCommitRestoredPlaylist", listOf(OBJECT), "V", 2, """
            check-cast p1, ${panelExtractor.returnType}
            invoke-virtual {p0, p1}, $commit
            return-void
        """)
        restore.addInstructionsAtControlFlowLabel(guardIndex,
            "invoke-virtual {v$model, v$snapshot}, ${queue.type}->$bridge($state)V")
        printInfo("Downloads: native stream shuffle restoration $restore")
    }
    install
} catch (failure: Exception) {
    printWarn("Downloads: restored shuffle identity not hooked on Music ${packageMetadata.versionName}: " +
        failure.message)
    null
}
