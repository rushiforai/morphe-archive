package patches.soundcloud

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val HELPER = "Lnl/johninnl/soundcloud/TrackDownloadHelper;"
private const val BRIDGE = "Lnl/johninnl/soundcloud/TrackDownloadBridge;"
private const val RX_OBS_BRIDGE = "Lnl/johninnl/soundcloud/RxFirstEmissionObserver;"
private const val RX_COMP_BRIDGE = "Lnl/johninnl/soundcloud/RxCompletableWaitObserver;"
private const val RX_SINGLE_BRIDGE = "Lnl/johninnl/soundcloud/RxSingleWaitObserver;"

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val THROWABLE = "Ljava/lang/Throwable;"
private const val CONTEXT = "Landroid/content/Context;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val VIEW = "Landroid/view/View;"
private const val VIEW_GROUP = "Landroid/view/ViewGroup;"
private const val VIEW_GROUP_LP = "Landroid/view/ViewGroup\$LayoutParams;"
private const val VIEW_GROUP_MARGIN_LP = "Landroid/view/ViewGroup\$MarginLayoutParams;"
private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val TOOLBAR = "Landroidx/appcompat/widget/Toolbar;"
private const val TOOLBAR_LP = "Landroidx/appcompat/widget/Toolbar\$LayoutParams;"
private const val ACTION_BAR_LP = "Landroidx/appcompat/app/ActionBar\$LayoutParams;"

private const val OBSERVABLE = "Lio/reactivex/rxjava3/core/Observable;"
private const val OBSERVABLE_SOURCE = "Lio/reactivex/rxjava3/core/ObservableSource;"
private const val OBSERVER = "Lio/reactivex/rxjava3/core/Observer;"
private const val SINGLE = "Lio/reactivex/rxjava3/core/Single;"
private const val SINGLE_SOURCE = "Lio/reactivex/rxjava3/core/SingleSource;"
private const val SINGLE_OBSERVER = "Lio/reactivex/rxjava3/core/SingleObserver;"
private const val SINGLE_MAP = "Lio/reactivex/rxjava3/internal/operators/single/SingleMap;"
private const val COMPLETABLE = "Lio/reactivex/rxjava3/core/Completable;"
private const val COMPLETABLE_SOURCE = "Lio/reactivex/rxjava3/core/CompletableSource;"
private const val COMPLETABLE_OBSERVER = "Lio/reactivex/rxjava3/core/CompletableObserver;"
private const val COMPLETABLE_SUB_ON = "Lio/reactivex/rxjava3/internal/operators/completable/CompletableSubscribeOn;"
private const val DISPOSABLE = "Lio/reactivex/rxjava3/disposables/Disposable;"

private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val STATE = "Landroidx/compose/runtime/State;"
private const val MUTABLE_STATE = "Landroidx/compose/runtime/MutableState;"
private const val SNAPSHOT_STATE_KT = "Landroidx/compose/runtime/SnapshotStateKt;"
private const val COMPOSITION_LOCAL = "Landroidx/compose/runtime/CompositionLocal;"
private const val PROVIDABLE_LOCAL = "Landroidx/compose/runtime/ProvidableCompositionLocal;"
private const val COMPOSABLE_LAMBDA_KT = "Landroidx/compose/runtime/internal/ComposableLambdaKt;"
private const val ANDROID_LOCALS = "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;"
private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val MODIFIER_COMPANION = "Landroidx/compose/ui/Modifier\$Companion;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val KOTLIN_UNIT = "Lkotlin/Unit;"

private const val DEFAULT_ENGAGEMENTS = "Lcom/soundcloud/android/libs/engagements/DefaultTrackEngagements;"
private const val DEFAULT_OFFLINE_OPS = "Lcom/soundcloud/android/offline/DefaultOfflineContentOperations;"
private const val OFFLINE_OPS = "Lcom/soundcloud/android/offline/data/OfflineContentOperations;"
private const val TRACK_DOWNLOADS_STORAGE = "Lcom/soundcloud/android/offline/data/TrackDownloadsStorage;"
private const val TRACK_OFFLINE_STATE_PROVIDER = "Lcom/soundcloud/android/offline/TrackOfflineStateProvider;"
private const val USER_PROFILE_OPS = "Lcom/soundcloud/android/profile/data/UserProfileOperations;"
private const val PLAYABLE = "Lcom/soundcloud/android/profile/data/UserProfileOperations\$Playable;"
private const val API_COLLECTION = "Lcom/soundcloud/android/foundation/api/ApiCollection;"
private const val URN = "Lcom/soundcloud/android/foundation/domain/Urn;"
private const val USER_URN = "Lcom/soundcloud/android/foundation/domain/UserUrn;"
private const val TRACK_URN = "Lcom/soundcloud/android/foundation/domain/TrackUrn;"
private const val TRACK_ITEM = "Lcom/soundcloud/android/foundation/domain/tracks/TrackItem;"
private const val TRACK_ITEM_KT = "Lcom/soundcloud/android/foundation/domain/tracks/TrackItemKt;"
private const val URNS = "Lcom/soundcloud/android/urn/Urns;"

private const val DOWNLOAD_STATE = "Lcom/soundcloud/android/ui/components/compose/buttons/DownloadActionButton\$State;"
private const val DOWNLOAD_BUTTON_KT = "Lcom/soundcloud/android/ui/components/compose/buttons/DownloadActionButtonKt;"
private const val TOP_APP_BAR_KT = "Lcom/soundcloud/android/ui/components/compose/toolbars/TopAppBarKt;"
private const val ACTION_ROW_SCOPE = "Lcom/soundcloud/android/ui/components/compose/toolbars/TopAppBarScopes\$ActionRowScope;"
private const val CAST_INSTALLER = "Lcom/soundcloud/android/cast/ui/CastButtonInstaller;"
private const val START_ACTIONS_ROW_SCOPE = "Lcom/soundcloud/android/ui/components/compose/cards/SocialPlayableActionBar\$StartActionsRowScope;"
private const val SOCIAL_BAR_KT = "Lcom/soundcloud/android/ui/components/compose/cards/SocialPlayableActionBarKt;"
private const val SOCIAL_BAR_VIEW = "Lcom/soundcloud/android/ui/components/cards/SocialPlayableActionBar;"
private const val ICON_ACTION_BUTTON_KT = "Lcom/soundcloud/android/ui/components/compose/buttons/IconActionButtonKt;"
private const val ICON_OVERFLOW = "Lcom/soundcloud/android/ui/components/compose/buttons/IconActionButton\$Type\$Overflow;"

private const val BASE_FRAGMENT = "Lcom/soundcloud/android/architecture/view/BaseFragment;"
private const val UNIFLOW_BASE_FRAGMENT = "Lcom/soundcloud/android/architecture/view/UniflowBaseFragment;"
private const val LIVE_AND_DIE = "Lcom/soundcloud/android/uniflow/LiveAndDie;"
private const val SC_VIEW_HOLDER = "Lcom/soundcloud/android/uniflow/android/ScViewHolder;"

private const val USER_TOP_TRACKS_BAR_KT = "Lcom/soundcloud/android/profile/toptracks/UserTopTracksSocialPlayableActionBarKt;"
private const val USER_HEADER_ITEM = "Lcom/soundcloud/android/profile/UserHeaderItem;"
private const val USER_HEADER_CLICK_PARAMS = "Lcom/soundcloud/android/profile/UserHeaderItemClickParams;"
private const val USER_LIKES_FRAGMENT = "Lcom/soundcloud/android/profile/UserLikesFragment;"
private const val USER_PLAYABLE_FRAGMENT = "Lcom/soundcloud/android/profile/UserProfilePlayableFragment;"
private const val USER_TRACKS_FRAGMENT = "Lcom/soundcloud/android/profile/UserTracksFragment;"
private const val USER_HEADER_RENDERER = "Lcom/soundcloud/android/profile/renderer/UserHeaderRenderer;"
private const val PROFILE_BUCKETS_FRAGMENT = "Lcom/soundcloud/android/profile/ProfileBucketsFragment;"
private const val PROFILE_SCREEN_KT = "Lcom/soundcloud/android/profile/ProfileScreenKt;"

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.typeRef() = (this as? ReferenceInstruction)?.reference as? TypeReference

private fun Instruction.argumentRegister(argIndex: Int): Int = when (this) {
    is FiveRegisterInstruction -> when (argIndex) {
        0 -> registerC
        1 -> registerD
        2 -> registerE
        3 -> registerF
        4 -> registerG
        else -> throw PatchException("Register index $argIndex out of 5-reg bounds")
    }
    is RegisterRangeInstruction -> startRegister + argIndex
    else -> throw PatchException("Unsupported invoke instruction format: ${this.opcode}")
}

private fun setMethod(
    methods: MutableCollection<MutableMethod>,
    ownerType: String,
    name: String,
    params: List<String>,
    returnType: String,
    accessFlags: Int,
    registerCount: Int,
    body: String,
) {
    methods.removeAll { it.name == name && it.parameterTypes.map(CharSequence::toString) == params }
    methods.add(
        MutableMethod(
            ImmutableMethod(
                ownerType,
                name,
                params.map { ImmutableMethodParameter(it, emptySet(), null) },
                returnType,
                accessFlags,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(registerCount, emptyList(), emptyList(), emptyList()),
            ),
        ).apply { addInstructions(0, body) },
    )
}

private fun findScratchRegister4Bit(
    instructions: List<Instruction>,
    registerCount: Int,
    accessFlags: Int,
    parameterTypes: List<CharSequence>,
    tryBlocks: List<TryBlock<*>>,
    startIndex: Int,
    excluded: Set<Int>,
): Int? {
    val paramRegs = (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val localsCount = registerCount - paramRegs
    val maxCandidate = minOf(16, localsCount)
    if (maxCandidate <= 0) return null

    val indexByAddress = HashMap<Int, Int>(instructions.size)
    val addressByIndex = IntArray(instructions.size)
    var addr = 0
    for (i in instructions.indices) {
        addressByIndex[i] = addr
        indexByAddress[addr] = i
        addr += instructions[i].codeUnits
    }

    val nonFallthroughOpcodes = setOf(
        Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT,
        Opcode.THROW, Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32,
    )
    val oneRegPureWriteOpcodes = setOf(
        Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
        Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE, Opcode.CONST_WIDE_HIGH16,
        Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS,
        Opcode.NEW_INSTANCE,
        Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION,
        Opcode.SGET, Opcode.SGET_WIDE, Opcode.SGET_OBJECT,
        Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE, Opcode.SGET_CHAR, Opcode.SGET_SHORT,
    )
    val twoRegPureWriteOpcodes = setOf(
        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
        Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
        Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
        Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT,
        Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
        Opcode.INSTANCE_OF, Opcode.ARRAY_LENGTH, Opcode.NEW_ARRAY,
    )

    fun isWideOpcode(opcode: Opcode): Boolean =
        opcode.name.contains("_WIDE") ||
            opcode == Opcode.CMP_LONG ||
            opcode == Opcode.CMPG_DOUBLE ||
            opcode == Opcode.CMPL_DOUBLE

    fun addReg(set: MutableSet<Int>, reg: Int, wide: Boolean) {
        set.add(reg)
        if (wide) set.add(reg + 1)
    }

    fun readsRegister(insn: Instruction, target: Int): Boolean {
        val read = HashSet<Int>()
        val wide = isWideOpcode(insn.opcode)
        when (insn) {
            is FiveRegisterInstruction -> {
                val count = insn.registerCount
                if (count >= 1) read.add(insn.registerC)
                if (count >= 2) read.add(insn.registerD)
                if (count >= 3) read.add(insn.registerE)
                if (count >= 4) read.add(insn.registerF)
                if (count >= 5) read.add(insn.registerG)
            }
            is RegisterRangeInstruction -> {
                for (r in insn.startRegister until insn.startRegister + insn.registerCount) {
                    read.add(r)
                }
            }
            is ThreeRegisterInstruction -> {
                if (insn.opcode.name.startsWith("APUT")) addReg(read, insn.registerA, wide)
                addReg(read, insn.registerB, wide)
                addReg(read, insn.registerC, wide)
            }
            is TwoRegisterInstruction -> {
                if (insn.opcode !in twoRegPureWriteOpcodes) addReg(read, insn.registerA, wide)
                addReg(read, insn.registerB, wide)
            }
            is OneRegisterInstruction -> {
                if (insn.opcode !in oneRegPureWriteOpcodes) addReg(read, insn.registerA, wide)
            }
        }
        return target in read
    }

    fun writesRegister(insn: Instruction, target: Int): Boolean {
        val wide = isWideOpcode(insn.opcode)
        val written = when {
            insn is OneRegisterInstruction && insn.opcode in oneRegPureWriteOpcodes -> insn.registerA
            insn is TwoRegisterInstruction && insn.opcode in twoRegPureWriteOpcodes -> insn.registerA
            else -> return false
        }
        return target == written || (wide && target == written + 1)
    }

    fun successorsOf(idx: Int): List<Int> {
        val insn = instructions[idx]
        val result = ArrayList<Int>(4)
        if (insn.opcode !in nonFallthroughOpcodes && idx + 1 < instructions.size) {
            result.add(idx + 1)
        }
        val curAddr = addressByIndex[idx]
        if (insn is OffsetInstruction) {
            val targetIdx = indexByAddress[curAddr + insn.codeOffset]
            if (targetIdx != null) {
                if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                    val payload = instructions[targetIdx] as? SwitchPayload
                    payload?.switchElements?.forEach { elem ->
                        indexByAddress[curAddr + elem.offset]?.let(result::add)
                    }
                } else {
                    result.add(targetIdx)
                }
            }
        }
        for (tb in tryBlocks) {
            if (curAddr >= tb.startCodeAddress && curAddr < tb.startCodeAddress + tb.codeUnitCount) {
                for (eh in tb.exceptionHandlers) {
                    indexByAddress[eh.handlerCodeAddress]?.let(result::add)
                }
            }
        }
        return result
    }

    for (candidate in (maxCandidate - 1) downTo 0) {
        if (candidate in excluded) continue
        val visited = BooleanArray(instructions.size)
        val stack = ArrayDeque<Int>()
        stack.addLast(startIndex)
        var safe = true
        while (stack.isNotEmpty()) {
            val idx = stack.removeLast()
            if (visited[idx]) continue
            visited[idx] = true
            val insn = instructions[idx]
            if (readsRegister(insn, candidate)) {
                safe = false
                break
            }
            if (writesRegister(insn, candidate)) {
                continue
            }
            for (next in successorsOf(idx)) {
                if (!visited[next]) stack.addLast(next)
            }
        }
        if (safe) return candidate
    }
    return null
}

private fun BytecodePatchContext.resolveMethod(
    owner: String,
    what: String,
    predicate: (Method) -> Boolean,
): Method = classDefBy(owner).methods.singleOrNull(predicate)
    ?: throw PatchException("SoundCloud $what not found in $owner")

@Suppress("unused")
val trackDownloadPatch = bytecodePatch(
    name = "Download tracks from anywhere",
    description = "Adds native offline download buttons to Artist Top Tracks, User Likes/Reposts, Artist All Tracks, and Artist Profile.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(PLAYBACK)
    dependsOn(originalInput)
    extendWith("extensions/soundcloud.mpe")

    execute {
        // ---------------------------------------------------------------------
        // 1. Динамический резолв RxJava3 / Kotlin / Compose / SoundCloud API
        // ---------------------------------------------------------------------
        val obsSourceSubscribe = resolveMethod(OBSERVABLE_SOURCE, "ObservableSource.subscribe(Observer)") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(OBSERVER)
        }
        val obsSubscribe = resolveMethod(OBSERVABLE, "Observable.subscribe(Observer)") {
            !AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                it.name == obsSourceSubscribe.name &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(OBSERVER)
        }
        val obsOnSubscribe = resolveMethod(OBSERVER, "Observer.onSubscribe") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(DISPOSABLE)
        }
        val obsOnNext = resolveMethod(OBSERVER, "Observer.onNext") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT)
        }
        val obsOnError = resolveMethod(OBSERVER, "Observer.onError") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(THROWABLE)
        }
        val obsOnComplete = resolveMethod(OBSERVER, "Observer.onComplete") {
            it.returnType == "V" && it.parameterTypes.isEmpty()
        }

        val singleSourceSubscribe = resolveMethod(SINGLE_SOURCE, "SingleSource.subscribe(SingleObserver)") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(SINGLE_OBSERVER)
        }
        val singleSubscribe = resolveMethod(SINGLE, "Single.subscribe(SingleObserver)") {
            !AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                it.name == singleSourceSubscribe.name &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(SINGLE_OBSERVER)
        }
        val singleOnSubscribe = resolveMethod(SINGLE_OBSERVER, "SingleObserver.onSubscribe") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(DISPOSABLE)
        }
        val singleOnSuccess = resolveMethod(SINGLE_OBSERVER, "SingleObserver.onSuccess") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT)
        }
        val singleOnError = resolveMethod(SINGLE_OBSERVER, "SingleObserver.onError") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(THROWABLE)
        }

        val compSourceSubscribe = resolveMethod(COMPLETABLE_SOURCE, "CompletableSource.subscribe(CompletableObserver)") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(COMPLETABLE_OBSERVER)
        }
        val compSubscribe = resolveMethod(COMPLETABLE, "Completable.subscribe(CompletableObserver)") {
            !AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                it.name == compSourceSubscribe.name &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(COMPLETABLE_OBSERVER)
        }
        val compOnSubscribe = resolveMethod(COMPLETABLE_OBSERVER, "CompletableObserver.onSubscribe") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(DISPOSABLE)
        }
        val compOnError = resolveMethod(COMPLETABLE_OBSERVER, "CompletableObserver.onError") {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(THROWABLE)
        }
        val compOnComplete = resolveMethod(COMPLETABLE_OBSERVER, "CompletableObserver.onComplete") {
            it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        val disposeMethod = resolveMethod(DISPOSABLE, "Disposable.dispose") {
            it.returnType == "V" && it.parameterTypes.isEmpty()
        }

        val unitField = classDefBy(KOTLIN_UNIT).fields.singleOrNull {
            it.type == KOTLIN_UNIT && AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException("Kotlin Unit instance field not found")

        val offlineOpsField = classDefBy(DEFAULT_ENGAGEMENTS).fields.singleOrNull {
            it.type == OFFLINE_OPS
        } ?: throw PatchException("DefaultTrackEngagements OfflineContentOperations field not found")

        if (classDefBy(OFFLINE_OPS).methods.none {
                it.name == "makeTrackAvailableOffline" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(URN) &&
                    it.returnType == COMPLETABLE_SUB_ON
            }
        ) throw PatchException("OfflineContentOperations.makeTrackAvailableOffline changed")

        if (classDefBy(OFFLINE_OPS).methods.none {
                it.name == "makeTrackNotAvailableOffline" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(URN) &&
                    it.returnType == COMPLETABLE_SUB_ON
            }
        ) throw PatchException("OfflineContentOperations.makeTrackNotAvailableOffline changed")

        val trackDownloadsField = classDefBy(DEFAULT_OFFLINE_OPS).fields.singleOrNull {
            it.type == TRACK_DOWNLOADS_STORAGE && AccessFlags.PUBLIC.isSet(it.accessFlags)
        } ?: throw PatchException("DefaultOfflineContentOperations TrackDownloadsStorage field not found")

        val stateProviderSubscribe = resolveMethod(TRACK_OFFLINE_STATE_PROVIDER, "TrackOfflineStateProvider.subscribe") {
            it.parameterTypes.isEmpty() &&
                (it.implementation?.instructions?.any { insn ->
                    insn.methodRef()?.definingClass == TRACK_DOWNLOADS_STORAGE
                } == true)
        }
        val loadDownloadsMapMethod = (stateProviderSubscribe.implementation?.instructions ?: emptyList())
            .firstNotNullOfOrNull { insn ->
                insn.methodRef()?.takeIf { ref ->
                    ref.definingClass == TRACK_DOWNLOADS_STORAGE &&
                        ref.parameterTypes.isEmpty() &&
                        (ref.returnType == SINGLE_MAP || ref.returnType == SINGLE)
                }
            } ?: throw PatchException("TrackDownloadsStorage downloads map method not found")

        val userProfileDef = classDefBy(USER_PROFILE_OPS)
        fun assertProfileOp(name: String, paramType: String) {
            if (userProfileDef.methods.none {
                    AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                        it.name == name &&
                        it.returnType == OBSERVABLE &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(paramType)
                }
            ) throw PatchException("UserProfileOperations.$name($paramType) not found")
        }
        assertProfileOp("userTracksLargePage", URN)
        assertProfileOp("userTracks", STRING)
        assertProfileOp("userLikes", URN)
        assertProfileOp("userLikes", STRING)
        assertProfileOp("userReposts", URN)
        assertProfileOp("userReposts", STRING)

        val apiCollectionDef = classDefBy(API_COLLECTION)
        if (apiCollectionDef.methods.none { it.name == "getCollection" && it.parameterTypes.isEmpty() && it.returnType == LIST }) {
            throw PatchException("ApiCollection.getCollection not found")
        }
        if (apiCollectionDef.methods.none { it.name == "getNextPageLink" && it.parameterTypes.isEmpty() && it.returnType == STRING }) {
            throw PatchException("ApiCollection.getNextPageLink not found")
        }

        // В 2026.12.x R8 закрыл и поле, и геттер TrackItem в UserProfileOperations$Playable
        // (private / package-private), так что читать их снаружи нельзя (IllegalAccessError).
        // Поэтому добавляем в сам Playable публичный final-метод morpheGetTrack(),
        // который читает своё же поле/геттер легально, а мост вызывает уже его.
        val playableMut = mutableClassDefBy(PLAYABLE)
        val playableTrackFields = playableMut.fields.filter {
            it.type == TRACK_ITEM && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val playableTrackGetters = playableMut.methods.filter {
            it.returnType == TRACK_ITEM &&
                it.parameterTypes.isEmpty() &&
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.name != "morpheGetTrack"
        }
        val playableTrackField = playableTrackFields.singleOrNull()
        val playableTrackGetter = playableTrackGetters.singleOrNull()
            ?: playableTrackGetters.firstOrNull { it.name.startsWith("get") }
            ?: playableTrackGetters.firstOrNull { !it.name.startsWith("component") && it.name != "copy" }
            ?: playableTrackGetters.firstOrNull()
        val playableAccessorBody = when {
            playableTrackField != null -> """
                iget-object v0, p0, $PLAYABLE->${playableTrackField.name}:$TRACK_ITEM
                return-object v0
            """
            playableTrackGetter != null -> {
                val invokeOp = if (AccessFlags.PRIVATE.isSet(playableTrackGetter.accessFlags)) "invoke-direct" else "invoke-virtual"
                """
                    $invokeOp {p0}, $PLAYABLE->${playableTrackGetter.name}()$TRACK_ITEM
                    move-result-object v0
                    return-object v0
                """
            }
            else -> {
                val ms = playableMut.methods.joinToString(",") {
                    "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}[${it.accessFlags}]"
                }
                val fs = playableMut.fields.joinToString(",") { "${it.name}:${it.type}[${it.accessFlags}]" }
                throw PatchException("UserProfileOperations\$Playable TrackItem accessor not found. methods=[$ms] fields=[$fs]")
            }
        }
        setMethod(
            playableMut.methods,
            PLAYABLE,
            "morpheGetTrack",
            emptyList(),
            TRACK_ITEM,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            2,
            playableAccessorBody,
        )

        val headerClickParamsField = classDefBy(USER_HEADER_ITEM).fields.singleOrNull {
            it.type == USER_HEADER_CLICK_PARAMS
        } ?: throw PatchException("UserHeaderItem clickParams field not found")
        val headerTracksField = classDefBy(USER_HEADER_CLICK_PARAMS).fields.singleOrNull {
            it.type == LIST
        } ?: throw PatchException("UserHeaderItemClickParams tracks field not found")

        val downloadStateInit = resolveMethod(DOWNLOAD_STATE, "DownloadActionButton\$State.<init>") {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING, "I", "I", "I")
        }
        val stateIntFields = (downloadStateInit.implementation?.instructions ?: emptyList())
            .filter { it.opcode == Opcode.IPUT }
            .mapNotNull { it.fieldRef() }
            .filter { it.definingClass == DOWNLOAD_STATE && it.type == "I" }
        if (stateIntFields.size < 2) {
            throw PatchException("DownloadActionButton\$State int fields changed")
        }
        val stateIconField = stateIntFields[0]
        val stateDescField = stateIntFields[1]

        val downloadButtonMethod = resolveMethod(DOWNLOAD_BUTTON_KT, "DownloadActionButtonKt") {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "V" &&
                it.parameterTypes.size in 5..6 &&
                it.parameterTypes.take(4).map(CharSequence::toString) == listOf(
                    DOWNLOAD_STATE, FUNCTION0, MODIFIER, COMPOSER,
                ) &&
                it.parameterTypes.drop(4).all { p -> p.toString() == "I" }
        }

        val mutableStateOfMethod = resolveMethod(SNAPSHOT_STATE_KT, "SnapshotStateKt.mutableStateOf") {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == MUTABLE_STATE &&
                it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT)
        }
        val composerConsumeMethod = resolveMethod(COMPOSER, "Composer.consume") {
            it.returnType == OBJECT &&
                it.parameterTypes.map(CharSequence::toString) == listOf(COMPOSITION_LOCAL)
        }
        val getLocalViewMethod = resolveMethod(ANDROID_LOCALS, "AndroidCompositionLocals_androidKt.getLocalView") {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.isEmpty() &&
                it.returnType == PROVIDABLE_LOCAL &&
                it.name == "getLocalView"
        }

        val baseOnResume = resolveMethod(BASE_FRAGMENT, "BaseFragment.onResume") {
            it.name == "onResume" && it.parameterTypes.isEmpty()
        }
        val baseInsns = baseOnResume.implementation?.instructions?.toList()
            ?: throw PatchException("BaseFragment.onResume missing implementation")
        val findViewIdx = baseInsns.indexOfFirst {
            it.methodRef()?.let { ref -> ref.definingClass == VIEW && ref.name == "findViewById" } == true
        }
        if (findViewIdx <= 0) throw PatchException("BaseFragment.onResume findViewById not found")
        val toolbarIdField = (findViewIdx - 1 downTo maxOf(0, findViewIdx - 4))
            .firstNotNullOfOrNull { idx ->
                baseInsns[idx].fieldRef()?.takeIf { it.type == "I" }
            } ?: throw PatchException("BaseFragment toolbar_id field not found")

        val userLikesCreatePresenter = resolveMethod(USER_LIKES_FRAGMENT, "UserLikesFragment.createPresenter") {
            it.returnType == LIVE_AND_DIE && it.parameterTypes.isEmpty()
        }
        val urnsFromBundleMethod = (userLikesCreatePresenter.implementation?.instructions ?: emptyList())
            .firstNotNullOfOrNull { insn ->
                insn.methodRef()?.takeIf { ref ->
                    ref.definingClass == URNS &&
                        ref.returnType == USER_URN &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf(BUNDLE, STRING)
                }
            } ?: throw PatchException("Urns.fromBundle(Bundle, String) not found")

        val uniflowOnViewCreated = resolveMethod(UNIFLOW_BASE_FRAGMENT, "UniflowBaseFragment.onViewCreated") {
            it.name == "onViewCreated" && it.parameterTypes.map(CharSequence::toString) == listOf(VIEW, BUNDLE)
        }
        val onFragmentViewHookMethod = (uniflowOnViewCreated.implementation?.instructions ?: emptyList())
            .firstNotNullOfOrNull { insn ->
                insn.methodRef()?.takeIf { ref ->
                    ref.definingClass == UNIFLOW_BASE_FRAGMENT &&
                        ref.returnType == "V" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf(VIEW, BUNDLE)
                }
            } ?: throw PatchException("UniflowBaseFragment view hook method not found")

        val toolbarLpClass = classDefBy(TOOLBAR_LP)
        val toolbarLpInit3 = toolbarLpClass.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "I", "I")
        }
        val toolbarLpInit2 = toolbarLpClass.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "I")
        }
        val toolbarLpBody = if (toolbarLpInit3 != null) {
            """
                check-cast p0, $VIEW_GROUP
                check-cast p1, $VIEW
                new-instance v0, $TOOLBAR_LP
                const v1, 0x800015
                invoke-direct {v0, p2, p2, v1}, $TOOLBAR_LP-><init>(III)V
                invoke-virtual {v0, p3}, $VIEW_GROUP_MARGIN_LP->setMarginEnd(I)V
                invoke-virtual {p0, p1, v0}, $VIEW_GROUP->addView($VIEW$VIEW_GROUP_LP)V
                return-void
            """
        } else if (toolbarLpInit2 != null) {
            val gravityField = classDefBy(ACTION_BAR_LP).fields.singleOrNull {
                it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags)
            } ?: throw PatchException("ActionBar\$LayoutParams gravity field not found")
            """
                check-cast p0, $VIEW_GROUP
                check-cast p1, $VIEW
                new-instance v0, $TOOLBAR_LP
                invoke-direct {v0, p2, p2}, $TOOLBAR_LP-><init>(II)V
                const v1, 0x800015
                iput v1, v0, $ACTION_BAR_LP->${gravityField.name}:I
                invoke-virtual {v0, p3}, $VIEW_GROUP_MARGIN_LP->setMarginEnd(I)V
                invoke-virtual {p0, p1, v0}, $VIEW_GROUP->addView($VIEW$VIEW_GROUP_LP)V
                return-void
            """
        } else {
            val gravityField = classDefBy(ACTION_BAR_LP).fields.singleOrNull {
                it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags)
            } ?: throw PatchException("ActionBar\$LayoutParams gravity field not found")
            """
                check-cast p0, $VIEW_GROUP
                check-cast p1, $VIEW
                new-instance v0, $VIEW_GROUP_MARGIN_LP
                invoke-direct {v0, p2, p2}, $VIEW_GROUP_MARGIN_LP-><init>(II)V
                invoke-virtual {p0, p1, v0}, $VIEW_GROUP->addView($VIEW$VIEW_GROUP_LP)V
                invoke-virtual {p1}, $VIEW->getLayoutParams()$VIEW_GROUP_LP
                move-result-object v0
                check-cast v0, $ACTION_BAR_LP
                const v1, 0x800015
                iput v1, v0, $ACTION_BAR_LP->${gravityField.name}:I
                invoke-virtual {v0, p3}, $VIEW_GROUP_MARGIN_LP->setMarginEnd(I)V
                invoke-virtual {p1, v0}, $VIEW->setLayoutParams($VIEW_GROUP_LP)V
                return-void
            """
        }

        // ---------------------------------------------------------------------
        // 2. Внедряем Rx-интерфейсы и smali-мосты в extension
        // ---------------------------------------------------------------------
        mutableClassDefBy(RX_OBS_BRIDGE).apply {
            if (OBSERVER !in interfaces) interfaces.add(OBSERVER)
            setMethod(methods, type, obsOnSubscribe.name, listOf(DISPOSABLE), "V", AccessFlags.PUBLIC.value, 2, """
                invoke-virtual {p0, p1}, $RX_OBS_BRIDGE->handleSubscribe($OBJECT)V
                return-void
            """)
            setMethod(methods, type, obsOnNext.name, listOf(OBJECT), "V", AccessFlags.PUBLIC.value, 2, """
                invoke-virtual {p0, p1}, $RX_OBS_BRIDGE->handleNext($OBJECT)V
                return-void
            """)
            setMethod(methods, type, obsOnError.name, listOf(THROWABLE), "V", AccessFlags.PUBLIC.value, 2, """
                invoke-virtual {p0, p1}, $RX_OBS_BRIDGE->handleError($THROWABLE)V
                return-void
            """)
            setMethod(methods, type, obsOnComplete.name, emptyList(), "V", AccessFlags.PUBLIC.value, 1, """
                invoke-virtual {p0}, $RX_OBS_BRIDGE->handleComplete()V
                return-void
            """)
        }

        mutableClassDefBy(RX_COMP_BRIDGE).apply {
            if (COMPLETABLE_OBSERVER !in interfaces) interfaces.add(COMPLETABLE_OBSERVER)
            setMethod(methods, type, compOnSubscribe.name, listOf(DISPOSABLE), "V", AccessFlags.PUBLIC.value, 2, """
                invoke-virtual {p0, p1}, $RX_COMP_BRIDGE->handleSubscribe($OBJECT)V
                return-void
            """)
            setMethod(methods, type, compOnComplete.name, emptyList(), "V", AccessFlags.PUBLIC.value, 1, """
                invoke-virtual {p0}, $RX_COMP_BRIDGE->handleComplete()V
                return-void
            """)
            setMethod(methods, type, compOnError.name, listOf(THROWABLE), "V", AccessFlags.PUBLIC.value, 2, """
                invoke-virtual {p0, p1}, $RX_COMP_BRIDGE->handleError($THROWABLE)V
                return-void
            """)
        }

        mutableClassDefBy(RX_SINGLE_BRIDGE).apply {
            if (SINGLE_OBSERVER !in interfaces) interfaces.add(SINGLE_OBSERVER)
            setMethod(methods, type, singleOnSubscribe.name, listOf(DISPOSABLE), "V", AccessFlags.PUBLIC.value, 2, """
                invoke-virtual {p0, p1}, $RX_SINGLE_BRIDGE->handleSubscribe($OBJECT)V
                return-void
            """)
            setMethod(methods, type, singleOnSuccess.name, listOf(OBJECT), "V", AccessFlags.PUBLIC.value, 2, """
                invoke-virtual {p0, p1}, $RX_SINGLE_BRIDGE->handleSuccess($OBJECT)V
                return-void
            """)
            setMethod(methods, type, singleOnError.name, listOf(THROWABLE), "V", AccessFlags.PUBLIC.value, 2, """
                invoke-virtual {p0, p1}, $RX_SINGLE_BRIDGE->handleError($THROWABLE)V
                return-void
            """)
        }

        val bridge = mutableClassDefBy(BRIDGE)
        fun staticBridge(
            name: String,
            params: List<String>,
            returnType: String,
            registerCount: Int,
            body: String,
        ) = setMethod(bridge.methods, bridge.type, name, params, returnType, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, registerCount, body)

        staticBridge("getOfflineContentOperations", listOf(OBJECT), OBJECT, 2, """
            check-cast p0, $DEFAULT_ENGAGEMENTS
            iget-object v0, p0, $DEFAULT_ENGAGEMENTS->${offlineOpsField.name}:$OFFLINE_OPS
            return-object v0
        """)
        staticBridge("makeTrackAvailableOffline", listOf(OBJECT, OBJECT), OBJECT, 3, """
            check-cast p0, $OFFLINE_OPS
            check-cast p1, $URN
            invoke-interface {p0, p1}, $OFFLINE_OPS->makeTrackAvailableOffline($URN)$COMPLETABLE_SUB_ON
            move-result-object v0
            return-object v0
        """)
        staticBridge("makeTrackNotAvailableOffline", listOf(OBJECT, OBJECT), OBJECT, 3, """
            check-cast p0, $OFFLINE_OPS
            check-cast p1, $URN
            invoke-interface {p0, p1}, $OFFLINE_OPS->makeTrackNotAvailableOffline($URN)$COMPLETABLE_SUB_ON
            move-result-object v0
            return-object v0
        """)
        staticBridge("queryTrackDownloadsMapSingle", listOf(OBJECT), OBJECT, 2, """
            instance-of v0, p0, $DEFAULT_OFFLINE_OPS
            if-eqz v0, :fallback
            check-cast p0, $DEFAULT_OFFLINE_OPS
            iget-object v0, p0, $DEFAULT_OFFLINE_OPS->${trackDownloadsField.name}:$TRACK_DOWNLOADS_STORAGE
            invoke-interface {v0}, $TRACK_DOWNLOADS_STORAGE->${loadDownloadsMapMethod.name}()${loadDownloadsMapMethod.returnType}
            move-result-object v0
            return-object v0
            :fallback
            const/4 v0, 0x0
            return-object v0
        """)
        staticBridge("subscribeCompletable", listOf(OBJECT, OBJECT), "V", 2, """
            check-cast p0, $COMPLETABLE
            check-cast p1, $COMPLETABLE_OBSERVER
            invoke-virtual {p0, p1}, $COMPLETABLE->${compSubscribe.name}($COMPLETABLE_OBSERVER)V
            return-void
        """)
        staticBridge("subscribeSingle", listOf(OBJECT, OBJECT), "V", 2, """
            check-cast p0, $SINGLE
            check-cast p1, $SINGLE_OBSERVER
            invoke-virtual {p0, p1}, $SINGLE->${singleSubscribe.name}($SINGLE_OBSERVER)V
            return-void
        """)
        staticBridge("subscribeObservable", listOf(OBJECT, OBJECT), "V", 2, """
            check-cast p0, $OBSERVABLE
            check-cast p1, $OBSERVER
            invoke-virtual {p0, p1}, $OBSERVABLE->${obsSubscribe.name}($OBSERVER)V
            return-void
        """)
        staticBridge("dispose", listOf(OBJECT), "V", 1, """
            if-eqz p0, :done
            check-cast p0, $DISPOSABLE
            invoke-interface {p0}, $DISPOSABLE->${disposeMethod.name}()V
            :done
            return-void
        """)
        staticBridge("userTracksLargePage", listOf(OBJECT, OBJECT), OBJECT, 3, """
            check-cast p0, $USER_PROFILE_OPS
            check-cast p1, $URN
            invoke-virtual {p0, p1}, $USER_PROFILE_OPS->userTracksLargePage($URN)$OBSERVABLE
            move-result-object v0
            return-object v0
        """)
        staticBridge("userTracksNext", listOf(OBJECT, STRING), OBJECT, 3, """
            check-cast p0, $USER_PROFILE_OPS
            invoke-virtual {p0, p1}, $USER_PROFILE_OPS->userTracks($STRING)$OBSERVABLE
            move-result-object v0
            return-object v0
        """)
        staticBridge("userLikesFirst", listOf(OBJECT, OBJECT), OBJECT, 3, """
            check-cast p0, $USER_PROFILE_OPS
            check-cast p1, $URN
            invoke-virtual {p0, p1}, $USER_PROFILE_OPS->userLikes($URN)$OBSERVABLE
            move-result-object v0
            return-object v0
        """)
        staticBridge("userLikesNext", listOf(OBJECT, STRING), OBJECT, 3, """
            check-cast p0, $USER_PROFILE_OPS
            invoke-virtual {p0, p1}, $USER_PROFILE_OPS->userLikes($STRING)$OBSERVABLE
            move-result-object v0
            return-object v0
        """)
        staticBridge("userRepostsFirst", listOf(OBJECT, OBJECT), OBJECT, 3, """
            check-cast p0, $USER_PROFILE_OPS
            check-cast p1, $URN
            invoke-virtual {p0, p1}, $USER_PROFILE_OPS->userReposts($URN)$OBSERVABLE
            move-result-object v0
            return-object v0
        """)
        staticBridge("userRepostsNext", listOf(OBJECT, STRING), OBJECT, 3, """
            check-cast p0, $USER_PROFILE_OPS
            invoke-virtual {p0, p1}, $USER_PROFILE_OPS->userReposts($STRING)$OBSERVABLE
            move-result-object v0
            return-object v0
        """)
        staticBridge("apiCollectionItems", listOf(OBJECT), LIST, 2, """
            check-cast p0, $API_COLLECTION
            invoke-virtual {p0}, $API_COLLECTION->getCollection()$LIST
            move-result-object v0
            return-object v0
        """)
        staticBridge("apiCollectionNextPage", listOf(OBJECT), STRING, 2, """
            check-cast p0, $API_COLLECTION
            invoke-virtual {p0}, $API_COLLECTION->getNextPageLink()$STRING
            move-result-object v0
            return-object v0
        """)
        staticBridge("playableToTrack", listOf(OBJECT), OBJECT, 2, """
            check-cast p0, $PLAYABLE
            invoke-virtual {p0}, $PLAYABLE->morpheGetTrack()$TRACK_ITEM
            move-result-object v0
            return-object v0
        """)
        staticBridge("isTrackPlayable", listOf(OBJECT), "Z", 2, """
            check-cast p0, $TRACK_ITEM
            invoke-static {p0}, $TRACK_ITEM_KT->isFullyPlayableForMe($TRACK_ITEM)Z
            move-result v0
            return v0
        """)
        staticBridge("trackUrn", listOf(OBJECT), OBJECT, 2, """
            check-cast p0, $TRACK_ITEM
            invoke-virtual {p0}, $TRACK_ITEM->getUrn()$TRACK_URN
            move-result-object v0
            return-object v0
        """)
        staticBridge("userHeaderTracks", listOf(OBJECT), LIST, 2, """
            check-cast p0, $USER_HEADER_ITEM
            iget-object v0, p0, $USER_HEADER_ITEM->${headerClickParamsField.name}:$USER_HEADER_CLICK_PARAMS
            iget-object v0, v0, $USER_HEADER_CLICK_PARAMS->${headerTracksField.name}:$LIST
            return-object v0
        """)
        staticBridge("userUrnFromArgs", listOf(OBJECT), OBJECT, 3, """
            check-cast p0, $FRAGMENT
            invoke-virtual {p0}, $FRAGMENT->getArguments()$BUNDLE
            move-result-object v0
            const-string v1, "user_urn_key"
            invoke-static {v0, v1}, $URNS->${urnsFromBundleMethod.name}($BUNDLE$STRING)$USER_URN
            move-result-object v0
            return-object v0
        """)
        staticBridge("fragmentContext", listOf(OBJECT), CONTEXT, 2, """
            check-cast p0, $FRAGMENT
            invoke-virtual {p0}, $FRAGMENT->getContext()$CONTEXT
            move-result-object v0
            return-object v0
        """)
        staticBridge("toolbarId", emptyList(), "I", 1, """
            sget v0, ${toolbarIdField.definingClass}->${toolbarIdField.name}:I
            return v0
        """)
        staticBridge("isToolbar", listOf(OBJECT), "Z", 2, """
            instance-of v0, p0, $TOOLBAR
            return v0
        """)
        staticBridge("addToolbarEndButton", listOf(VIEW_GROUP, VIEW, "I", "I"), "V", 6, toolbarLpBody)
        staticBridge("downloadStateEnum", listOf(STRING), OBJECT, 2, """
            invoke-static {p0}, $DOWNLOAD_STATE->valueOf($STRING)$DOWNLOAD_STATE
            move-result-object v0
            return-object v0
        """)
        staticBridge("downloadStateIconRes", listOf(OBJECT), "I", 2, """
            check-cast p0, $DOWNLOAD_STATE
            iget v0, p0, $DOWNLOAD_STATE->${stateIconField.name}:I
            return v0
        """)
        staticBridge("downloadStateDescRes", listOf(OBJECT), "I", 2, """
            check-cast p0, $DOWNLOAD_STATE
            iget v0, p0, $DOWNLOAD_STATE->${stateDescField.name}:I
            return v0
        """)
        staticBridge("createMutableState", listOf(OBJECT), OBJECT, 2, """
            invoke-static {p0}, $SNAPSHOT_STATE_KT->${mutableStateOfMethod.name}($OBJECT)$MUTABLE_STATE
            move-result-object v0
            return-object v0
        """)
        staticBridge("readMutableState", listOf(OBJECT), OBJECT, 2, """
            check-cast p0, $STATE
            invoke-interface {p0}, $STATE->getValue()$OBJECT
            move-result-object v0
            return-object v0
        """)
        staticBridge("writeMutableState", listOf(OBJECT, OBJECT), "V", 2, """
            check-cast p0, $MUTABLE_STATE
            invoke-interface {p0, p1}, $MUTABLE_STATE->setValue($OBJECT)V
            return-void
        """)
        staticBridge("composeLocalView", listOf(OBJECT), OBJECT, 2, """
            invoke-static {}, $ANDROID_LOCALS->${getLocalViewMethod.name}()$PROVIDABLE_LOCAL
            move-result-object v0
            check-cast p0, $COMPOSER
            invoke-interface {p0, v0}, $COMPOSER->${composerConsumeMethod.name}($COMPOSITION_LOCAL)$OBJECT
            move-result-object v0
            return-object v0
        """)
        staticBridge("kotlinUnit", emptyList(), OBJECT, 1, """
            sget-object v0, $KOTLIN_UNIT->${unitField.name}:$KOTLIN_UNIT
            return-object v0
        """)

        val renderSignature = downloadButtonMethod.parameterTypes.joinToString("")
        val renderInvoke = if (downloadButtonMethod.parameterTypes.size == 5) {
            """
                check-cast p0, $DOWNLOAD_STATE
                check-cast p1, $FUNCTION0
                check-cast p2, $COMPOSER
                move-object v0, p0
                move-object v1, p1
                sget-object v2, $MODIFIER->Companion:$MODIFIER_COMPANION
                move-object v3, p2
                const/4 v4, 0x0
                invoke-static/range {v0 .. v4}, $DOWNLOAD_BUTTON_KT->${downloadButtonMethod.name}($renderSignature)V
                return-void
            """
        } else {
            """
                check-cast p0, $DOWNLOAD_STATE
                check-cast p1, $FUNCTION0
                check-cast p2, $COMPOSER
                move-object v0, p0
                move-object v1, p1
                sget-object v2, $MODIFIER->Companion:$MODIFIER_COMPANION
                move-object v3, p2
                const/4 v4, 0x0
                const/4 v5, 0x4
                invoke-static/range {v0 .. v5}, $DOWNLOAD_BUTTON_KT->${downloadButtonMethod.name}($renderSignature)V
                return-void
            """
        }
        staticBridge("renderComposeDownloadButton", listOf(OBJECT, OBJECT, OBJECT), "V", 9, renderInvoke)

        // ---------------------------------------------------------------------
        // 3. Захват @Singleton-инстансов в конструкторах
        // ---------------------------------------------------------------------
        mutableClassDefBy(DEFAULT_ENGAGEMENTS).methods.single { it.name == "<init>" }.apply {
            val end = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (end < 0) throw PatchException("DefaultTrackEngagements.<init> return-void not found")
            addInstructions(end, "invoke-static/range {p0 .. p0}, $HELPER->setTrackEngagements($OBJECT)V")
        }

        mutableClassDefBy(USER_PROFILE_OPS).methods.single { it.name == "<init>" }.apply {
            val end = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (end < 0) throw PatchException("UserProfileOperations.<init> return-void not found")
            addInstructions(end, "invoke-static/range {p0 .. p0}, $HELPER->setUserProfileOperations($OBJECT)V")
        }

        // ---------------------------------------------------------------------
        // 4. Экран 1: Топ-треки артиста (после "..." в StartActionsRowScope)
        // ---------------------------------------------------------------------
        run {
            val barKtMethod = resolveMethod(USER_TOP_TRACKS_BAR_KT, "UserTopTracksSocialPlayableActionBarKt") {
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "V" &&
                    it.parameterTypes.any { p -> p.toString() == USER_HEADER_ITEM } &&
                    it.parameterTypes.any { p -> p.toString() == COMPOSER }
            }

            val barInsns = barKtMethod.implementation?.instructions?.toList()
                ?: throw PatchException("UserTopTracksSocialPlayableActionBarKt missing implementation")
            val socialCallIdx = barInsns.indexOfFirst {
                it.methodRef()?.definingClass == SOCIAL_BAR_KT
            }
            if (socialCallIdx < 0) throw PatchException("UserTopTracksSocialPlayableActionBarKt SocialPlayableActionBarKt call not found")

            val lambdaWrapIdx = (socialCallIdx - 1 downTo 0).firstOrNull {
                barInsns[it].methodRef()?.definingClass == COMPOSABLE_LAMBDA_KT
            } ?: throw PatchException("UserTopTracksSocialPlayableActionBarKt ComposableLambdaKt wrapper not found")

            val startActionsLambdaType = (lambdaWrapIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
                val insn = barInsns[idx]
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    insn.typeRef()?.type?.takeIf { !it.startsWith("Landroidx/") && !it.startsWith("Lkotlin/") }
                } else null
            } ?: throw PatchException("UserTopTracks StartActionsRowScope lambda class not found")

            val lambdaClass = mutableClassDefBy(startActionsLambdaType)
            val targetMethod = lambdaClass.methods.singleOrNull { m ->
                val insns = m.implementation?.instructions ?: return@singleOrNull false
                val hasScope = insns.any { it.opcode == Opcode.CHECK_CAST && it.typeRef()?.type == START_ACTIONS_ROW_SCOPE }
                val hasOverflow = insns.any { it.fieldRef()?.definingClass == ICON_OVERFLOW }
                hasScope && hasOverflow
            } ?: throw PatchException("StartActionsRowScope Overflow branch not found in $startActionsLambdaType")

            val insns = targetMethod.instructions.toList()
            val impl = targetMethod.implementation
                ?: throw PatchException("Missing implementation in $startActionsLambdaType->${targetMethod.name}")

            val startIdx = insns.indexOfFirst {
                it.opcode == Opcode.CHECK_CAST && it.typeRef()?.type == START_ACTIONS_ROW_SCOPE
            }
            val userHeaderReg = (startIdx - 1 downTo maxOf(0, startIdx - 15)).firstNotNullOfOrNull { idx ->
                val insn = insns[idx]
                if (insn.opcode == Opcode.CHECK_CAST && insn.typeRef()?.type == USER_HEADER_ITEM) {
                    (insn as OneRegisterInstruction).registerA
                } else null
            } ?: throw PatchException("UserHeaderItem register not found in $startActionsLambdaType")

            val endIdx = (startIdx until insns.size).firstOrNull {
                insns[it].opcode == Opcode.RETURN_OBJECT
            } ?: throw PatchException("Return not found in StartActionsRowScope block")

            val overflowCallIdx = (startIdx..endIdx).firstOrNull {
                insns[it].methodRef()?.definingClass == ICON_ACTION_BUTTON_KT
            } ?: throw PatchException("IconActionButtonKt call not found in StartActionsRowScope")

            val overflowGotoIdx = (overflowCallIdx + 1..endIdx).firstOrNull {
                insns[it].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
            } ?: throw PatchException("Overflow branch goto not found")

            val addressByIndex = IntArray(insns.size)
            var addr = 0
            for (i in insns.indices) {
                addressByIndex[i] = addr
                addr += insns[i].codeUnits
            }
            val targetAddr = addressByIndex[overflowGotoIdx] + (insns[overflowGotoIdx] as OffsetInstruction).codeOffset

            val emptyGotoIdx = (overflowGotoIdx + 1..endIdx).firstOrNull { idx ->
                val insn = insns[idx]
                insn.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) &&
                    addressByIndex[idx] + (insn as OffsetInstruction).codeOffset == targetAddr
            } ?: throw PatchException("Empty branch goto matching overflow target not found")

            val composerOverflowReg = (overflowGotoIdx - 1 downTo overflowCallIdx).firstNotNullOfOrNull { idx ->
                insns[idx].methodRef()?.takeIf { it.definingClass == COMPOSER }?.let {
                    insns[idx].argumentRegister(0)
                }
            } ?: throw PatchException("Composer register after Overflow not found")

            val composerEmptyReg = (emptyGotoIdx - 1 downTo overflowGotoIdx).firstNotNullOfOrNull { idx ->
                insns[idx].methodRef()?.takeIf { it.definingClass == COMPOSER }?.let {
                    insns[idx].argumentRegister(0)
                }
            } ?: throw PatchException("Composer register in empty branch not found")

            val s0 = findScratchRegister4Bit(
                instructions = insns,
                registerCount = impl.registerCount,
                accessFlags = targetMethod.accessFlags,
                parameterTypes = targetMethod.parameterTypes,
                tryBlocks = impl.tryBlocks,
                startIndex = emptyGotoIdx,
                excluded = setOf(userHeaderReg, composerEmptyReg),
            ) ?: throw PatchException("No scratch register s0 found in $startActionsLambdaType")

            val s1 = findScratchRegister4Bit(
                instructions = insns,
                registerCount = impl.registerCount,
                accessFlags = targetMethod.accessFlags,
                parameterTypes = targetMethod.parameterTypes,
                tryBlocks = impl.tryBlocks,
                startIndex = emptyGotoIdx,
                excluded = setOf(userHeaderReg, composerEmptyReg, s0),
            ) ?: throw PatchException("No scratch register s1 found in $startActionsLambdaType")

            targetMethod.addInstructions(
                emptyGotoIdx,
                """
                    move-object/16 v$s0, v$userHeaderReg
                    move-object/16 v$s1, v$composerEmptyReg
                    invoke-static {v$s0, v$s1}, $HELPER->renderTopTracksDownloadButton($OBJECT$OBJECT)V
                """,
            )
            targetMethod.addInstructionsWithLabels(
                overflowGotoIdx,
                """
                    move-object/16 v$s0, v$userHeaderReg
                    move-object/16 v$s1, v$composerOverflowReg
                    goto/16 :morphe_after_overflow
                """,
                ExternalLabel("morphe_after_overflow", targetMethod.getInstruction(emptyGotoIdx + 2)),
            )
        }

        // ---------------------------------------------------------------------
        // 5. Экран 2: Лайки и репосты пользователя (Toolbar правый край)
        // ---------------------------------------------------------------------
        mutableClassDefBy(USER_PLAYABLE_FRAGMENT).methods.single {
            it.name == onFragmentViewHookMethod.name &&
                it.parameterTypes.map(CharSequence::toString) == listOf(VIEW, BUNDLE)
        }.apply {
            val end = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (end < 0) throw PatchException("UserProfilePlayableFragment view hook return-void not found")
            addInstructions(end, "invoke-static/range {p0 .. p1}, $HELPER->onPlayableFragmentViewCreated($OBJECT$OBJECT)V")
        }

        // ---------------------------------------------------------------------
        // 6. Экран 3: Все треки артиста (левый край SocialPlayableActionBar)
        // ---------------------------------------------------------------------
        mutableClassDefBy(USER_TRACKS_FRAGMENT).methods.single {
            it.name == onFragmentViewHookMethod.name &&
                it.parameterTypes.map(CharSequence::toString) == listOf(VIEW, BUNDLE)
        }.apply {
            val end = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (end < 0) throw PatchException("UserTracksFragment view hook return-void not found")
            addInstructions(end, "invoke-static/range {p0 .. p1}, $HELPER->onUserTracksFragmentViewCreated($OBJECT$OBJECT)V")
        }

        mutableClassDefBy(USER_HEADER_RENDERER).methods.single {
            it.returnType == SC_VIEW_HOLDER &&
                it.parameterTypes.map(CharSequence::toString) == listOf(VIEW_GROUP)
        }.apply {
            val insns = instructions.toList()
            val castIdx = insns.indexOfFirst {
                it.opcode == Opcode.CHECK_CAST && it.typeRef()?.type == SOCIAL_BAR_VIEW
            }
            if (castIdx < 0) throw PatchException("UserHeaderRenderer SocialPlayableActionBar cast not found")
            val barReg = (insns[castIdx] as OneRegisterInstruction).registerA
            addInstructions(
                castIdx + 1,
                "invoke-static/range {v$barReg .. v$barReg}, $HELPER->attachToUserTracksActionBar($OBJECT)V",
            )
        }

        // ---------------------------------------------------------------------
        // 7. Экран 4: Профиль артиста (ProfileBucketsFragment + ProfileScreenKt)
        // ---------------------------------------------------------------------
        run {
            val profileFrag = mutableClassDefBy(PROFILE_BUCKETS_FRAGMENT)
            val userUrnGetter = profileFrag.methods.singleOrNull {
                it.parameterTypes.isEmpty() && it.returnType == USER_URN
            } ?: throw PatchException("ProfileBucketsFragment UserUrn getter not found")

            val onCreateView = profileFrag.methods.single {
                it.name == "onCreateView" &&
                    it.parameterTypes.size == 3 &&
                    it.returnType == VIEW
            }
            val returnIdx = onCreateView.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIdx < 0) throw PatchException("ProfileBucketsFragment.onCreateView return not found")
            val returnReg = (onCreateView.getInstruction(returnIdx) as OneRegisterInstruction).registerA

            onCreateView.addInstructions(
                returnIdx,
                "invoke-static/range {v$returnReg .. v$returnReg}, $HELPER->tagProfileView($OBJECT)V",
            )
            onCreateView.addInstructions(
                0,
                """
                    invoke-virtual/range {p0 .. p0}, $PROFILE_BUCKETS_FRAGMENT->${userUrnGetter.name}()$USER_URN
                    move-result-object v0
                    invoke-static {v0}, $HELPER->setPendingProfileUrn($OBJECT)V
                """,
            )

            val profileScreenClass = classDefBy(PROFILE_SCREEN_KT)
            val (topBarMethod, topBarCallIdx) = profileScreenClass.methods.firstNotNullOfOrNull { m ->
                val insns = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
                val idx = insns.indexOfFirst { insn ->
                    insn.methodRef()?.let { ref ->
                        ref.definingClass == TOP_APP_BAR_KT &&
                            ref.parameterTypes.count { it.toString() == "Lkotlin/jvm/functions/Function3;" } >= 2
                    } == true
                }
                if (idx >= 0) m to idx else null
            } ?: throw PatchException("ProfileScreenKt TopAppBarKt call not found")

            val psInsns = topBarMethod.implementation!!.instructions.toList()
            val actionsWrapIdx = (topBarCallIdx - 1 downTo 0).firstOrNull {
                psInsns[it].methodRef()?.definingClass == COMPOSABLE_LAMBDA_KT
            } ?: throw PatchException("ProfileScreenKt actions ComposableLambdaKt wrapper not found")

            val actionsLambdaType = (actionsWrapIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
                val insn = psInsns[idx]
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    insn.typeRef()?.type?.takeIf { !it.startsWith("Landroidx/") && !it.startsWith("Lkotlin/") }
                } else null
            } ?: throw PatchException("ProfileScreenKt ActionRowScope lambda class not found")

            val actionsLambdaClass = mutableClassDefBy(actionsLambdaType)
            val actionsMethod = actionsLambdaClass.methods.singleOrNull { m ->
                val insns = m.implementation?.instructions ?: return@singleOrNull false
                val hasScope = insns.any { it.opcode == Opcode.CHECK_CAST && it.typeRef()?.type == ACTION_ROW_SCOPE }
                val hasCast = insns.any { it.opcode == Opcode.CHECK_CAST && it.typeRef()?.type == CAST_INSTALLER }
                hasScope && hasCast
            } ?: throw PatchException("ProfileScreenKt ActionRowScope method not found in $actionsLambdaType")

            val amInsns = actionsMethod.instructions.toList()
            val scopeCastIdx = amInsns.indexOfFirst {
                it.opcode == Opcode.CHECK_CAST && it.typeRef()?.type == ACTION_ROW_SCOPE
            }
            val castCallIdx = (scopeCastIdx until amInsns.size).firstOrNull { idx ->
                amInsns[idx].methodRef()?.let { ref ->
                    ref.definingClass == ACTION_ROW_SCOPE &&
                        ref.parameterTypes.any { it.toString() == CAST_INSTALLER } &&
                        ref.parameterTypes.any { it.toString() == COMPOSER }
                } == true
            } ?: throw PatchException("ActionRowScope Cast installer call not found in $actionsLambdaType")

            val castCallRef = amInsns[castCallIdx].methodRef()!!
            val composerParamPos = castCallRef.parameterTypes.indexOfFirst { it.toString() == COMPOSER }
            val composerReg = amInsns[castCallIdx].argumentRegister(1 + composerParamPos)

            actionsMethod.addInstructions(
                castCallIdx,
                "invoke-static/range {v$composerReg .. v$composerReg}, $HELPER->renderProfileDownloadButton($OBJECT)V",
            )
        }
    }
}
