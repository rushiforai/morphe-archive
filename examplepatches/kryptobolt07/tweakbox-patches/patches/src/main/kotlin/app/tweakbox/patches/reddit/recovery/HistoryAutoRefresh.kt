package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AUTO_REFRESH = "Lapp/tweakbox/extension/reddit/HistoryAutoRefresh;"
private const val COMPOSITION_VM = "Lcom/reddit/screen/presentation/CompositionViewModel;"
private const val FEED_VM = "Lcom/reddit/feeds/impl/ui/RedditFeedViewModel;"
private const val FEED_VM_VISIBILITY_EFFECT =
    "Lcom/reddit/feeds/impl/ui/RedditFeedViewModel\$createFeedViewState\$1\$3\$1;"
private const val FEED_TYPE = "Lcom/reddit/feeds/data/FeedType;"
private const val HISTORY_SORT_TYPE_DESC = "Lcom/reddit/listing/model/sort/SortType;"
private const val ON_FEED_REFRESH = "Lcom/reddit/feeds/ui/events/OnFeedRefresh;"
private const val REFRESH_TYPE = "Lcom/reddit/feeds/ui/events/FeedRefreshType;"
private const val REFRESH_MODE = "Lcom/reddit/feeds/ui/events/FeedRefreshInteractionMode;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"

private object FeedVisibilityEffectFingerprint : Fingerprint(
    definingClass = FEED_VM_VISIBILITY_EFFECT,
    name = "invokeSuspend",
    parameters = listOf(OBJECT),
    returnType = OBJECT,
    filters = listOf(
        methodCall(definingClass = COMPOSITION_VM, returnType = "Z", parameters = emptyList()),
    ),
)

private object FeedStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    filters = listOf(
        string(", firstFetchCompleted="),
        string(", isRefreshButtonVisible="),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, location = MatchAfterWithin(4)),
    ),
)

private object SortStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    strings = listOf("Sort(sortType=", ", sortTimeFrame="),
)

private object HistoryDataSourceHeaderFingerprint : Fingerprint(
    strings = listOf("history_sort_header"),
    returnType = "Ljava/lang/Object;",
)

/**
 * Wires automatic refresh for the native own-profile History tab (RECENT sort only) when its
 * feed ViewModel becomes visible after a confirmed post visit.
 */
internal fun installHistoryAutoRefresh() {
    val vmClass = Fingerprint(definingClass = FEED_VM, name = "<init>").match().classDef
    val feedTypeField = vmClass.fields.single { it.type == FEED_TYPE }
    check(AccessFlags.PUBLIC.isSet(feedTypeField.accessFlags)) { "$feedTypeField is not public" }

    val feedStateMatch = FeedStateToStringFingerprint.match()
    val feedStateType = feedStateMatch.classDef.type
    val firstFetchField = (feedStateMatch.instructionMatches[2].instruction as ReferenceInstruction)
        .reference as FieldReference
    val firstFetchDef = feedStateMatch.classDef.fields.single {
        it.name == firstFetchField.name && it.type == firstFetchField.type
    }
    check(AccessFlags.PUBLIC.isSet(firstFetchDef.accessFlags)) { "$firstFetchField is not public" }

    val stateGetterMethod = vmClass.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == feedStateType
    }
    check(AccessFlags.PUBLIC.isSet(stateGetterMethod.accessFlags)) { "$stateGetterMethod is not public" }

    val sortStateMatch = SortStateToStringFingerprint.match()
    val sortStateType = sortStateMatch.classDef.type
    val sortStateFieldDef = sortStateMatch.classDef.fields.single { it.type == HISTORY_SORT_TYPE_DESC }
    check(AccessFlags.PUBLIC.isSet(sortStateFieldDef.accessFlags)) { "$sortStateFieldDef is not public" }
    val sortStateField = sortStateFieldDef

    val dataMatch = HistoryDataSourceHeaderFingerprint.match()
    val dataInsns = dataMatch.method.body.instructions
    val sortHeaderIndex = dataInsns.indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.StringReference)
                .string == "history_sort_header"
    }
    check(sortHeaderIndex > 0)
    val sortProviderCallInsn = (sortHeaderIndex - 1 downTo 0).first { index ->
        val insn = dataInsns[index]
        (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_VIRTUAL) &&
            ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.parameterTypes.isEmpty() && ref.returnType == sortStateType
            }
    }.let { dataInsns[it] }
    val sortProviderInvokeOp = if (sortProviderCallInsn.opcode == Opcode.INVOKE_INTERFACE) {
        "invoke-interface"
    } else {
        "invoke-virtual"
    }
    val sortProviderMethod = (sortProviderCallInsn as ReferenceInstruction).reference as MethodReference
    val sortProviderField = vmClass.fields.single { it.type == sortProviderMethod.definingClass }
    check(AccessFlags.PUBLIC.isSet(sortProviderField.accessFlags)) { "$sortProviderField is not public" }

    val onEventMethod = Fingerprint(
        definingClass = COMPOSITION_VM,
        name = "onEvent",
        parameters = listOf(OBJECT),
        returnType = "V",
    ).match().method
    check(AccessFlags.PUBLIC.isSet(onEventMethod.accessFlags)) { "$onEventMethod is not public" }

    replaceSignedOutBridge(AUTO_REFRESH, "onFeedVisible", locals = 5) {
        """
            if-eqz p0, :tweakbox_done
            instance-of v0, p0, $FEED_VM
            if-eqz v0, :tweakbox_done
            check-cast p0, $FEED_VM
            iget-object v2, p0, $feedTypeField
            sget-object v0, $FEED_TYPE->HISTORY:$FEED_TYPE
            if-ne v2, v0, :tweakbox_done
            iget-object v1, p0, $sortProviderField
            if-eqz v1, :tweakbox_done
            $sortProviderInvokeOp {v1}, $sortProviderMethod
            move-result-object v3
            if-eqz v3, :tweakbox_done
            iget-object v3, v3, $sortStateField
            if-eqz v3, :tweakbox_done
            invoke-virtual {v3}, Ljava/lang/Enum;->name()$STRING
            move-result-object v3
            invoke-virtual {p0}, $stateGetterMethod
            move-result-object v4
            if-eqz v4, :tweakbox_done
            iget-boolean v4, v4, $firstFetchField
            move-object v0, p0
            invoke-static {v0, v1, v2, v3, v4}, $AUTO_REFRESH->shouldRefresh($OBJECT$OBJECT$OBJECT${STRING}Z)Z
            move-result v0
            if-eqz v0, :tweakbox_done
            new-instance v0, $ON_FEED_REFRESH
            sget-object v1, $REFRESH_TYPE->AUTO_REFRESH:$REFRESH_TYPE
            sget-object v2, $REFRESH_MODE->AUTOMATIC:$REFRESH_MODE
            const/4 v3, 0x0
            invoke-direct {v0, v1, v2, v3}, $ON_FEED_REFRESH-><init>($REFRESH_TYPE${REFRESH_MODE}Z)V
            invoke-virtual {p0, v0}, $onEventMethod
            :tweakbox_done
            return-void
        """.trimIndent()
    }

    val effectMatch = FeedVisibilityEffectFingerprint.match()
    val effectMethod = effectMatch.method
    val effectInsns = effectMethod.body.instructions
    val visibilityCallIndex = effectMatch.instructionMatches[0].index
    val ifVisibleIndex = ((visibilityCallIndex + 1) until effectInsns.size).first {
        effectInsns[it].opcode == Opcode.IF_EQZ
    }
    val vmLoadIndex = ((ifVisibleIndex + 1) until effectInsns.size).first {
        effectInsns[it].opcode == Opcode.IGET_OBJECT &&
            ((effectInsns[it] as ReferenceInstruction).reference as FieldReference).type == FEED_VM
    }
    val vmReg = (effectInsns[vmLoadIndex] as TwoRegisterInstruction).registerA
    effectMethod.addInstruction(
        vmLoadIndex + 1,
        "invoke-static/range {v$vmReg .. v$vmReg}, $AUTO_REFRESH->onFeedVisible($OBJECT)V",
    )
}
