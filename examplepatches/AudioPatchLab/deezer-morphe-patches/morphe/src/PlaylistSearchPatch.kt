package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ADD_SEARCH = "morpheAddPlaylistSearch"

private data class PlaylistSearchTarget(
    val actionOwner: String,
    val action: String,
    val searchAction: String,
    val searchLabel: Int,
    val label: String,
    val labelContent: String,
    val headerLabels: String,
    val searchModel: String,
    val headerRenderer: String,
    val listBuilder: String,
    val firstAction: String,
)

private val playlistSearch28 = PlaylistSearchTarget(
    actionOwner = "LIllIIlllIIlIIII;",
    action = "LIlllIlIlIlllIIl;",
    searchAction = "LIlIIlIIIIIlllIIl;",
    searchLabel = 0x7f14079b,
    label = "LlIIIIllIIlllIlIl;",
    labelContent = "LllIllllIIlllIII;",
    headerLabels = "LllIllIllIlIII;",
    searchModel = "LIIlIllIlIIlIlll;",
    headerRenderer = "LIlIllIllllIIIIlI;",
    listBuilder = "LlIIlllIIlIlIIll;->lIIIIlIIlIIIIIlI([Ljava/lang/Object;)LlIIIlllIlIIIIIl;",
    firstAction = "LIllIIlllIIlIIII;->lIIIIIlIllIIlIll:LIlllIlIlIlllIIl;",
)

private fun PlaylistSearchTarget.addPlaylistSearch(): MutableMethod {
    val method = MutableMethod(ImmutableMethod(
        actionOwner,
        ADD_SEARCH,
        listOf(ImmutableMethodParameter("[$action", emptySet(), null)),
        "[$action",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        emptySet(), emptySet(), ImmutableMethodImplementation(7, emptyList(), emptyList(), emptyList()),
    ))
    method.addInstructionsWithLabels(
        0,
        """
            const/4 v0, 0x0
            array-length v1, p0
            :find_search
            if-ge v0, v1, :append_search
            aget-object v2, p0, v0
            instance-of v2, v2, $searchAction
            if-nez v2, :keep_actions
            add-int/lit8 v0, v0, 0x1
            goto :find_search
            :append_search
            add-int/lit8 v2, v1, 0x1
            new-array v0, v2, [$action
            const/4 v2, 0x0
            const/4 v3, 0x1
            invoke-static {p0, v2, v0, v3, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V
            new-instance v2, $label
            const v3, $searchLabel
            const/16 v4, 0xe
            const/4 v5, 0x0
            invoke-direct {v2, v3, v4, v5, v5}, $label-><init>(IILjava/lang/Integer;Ljava/util/List;)V
            new-instance v3, $headerLabels
            invoke-direct {v3, v5, v2}, $headerLabels-><init>($labelContent$labelContent)V
            new-instance v2, $searchModel
            invoke-direct {v2, v3}, $searchModel-><init>($headerLabels)V
            new-instance v3, $searchAction
            invoke-direct {v3, v2}, $searchAction-><init>($searchModel)V
            aput-object v3, v0, v5
            return-object v0
            :keep_actions
            return-object p0
        """.trimIndent(),
    )
    return method
}

private fun PlaylistSearchTarget.patchHeader() {
    check(mutableClassDefBy(actionOwner).methods.add(addPlaylistSearch()))
    val header = mutableClassDefBy(headerRenderer).methods.single {
        it.name == "invoke" && it.parameterTypes == List(3) { "Ljava/lang/Object;" }
    }
    val instructions = checkNotNull(header.implementation).instructions
    val listActions = instructions.indices.single { index ->
        instructions[index].opcode == Opcode.INVOKE_STATIC &&
            (instructions[index] as ReferenceInstruction).reference.toString() == listBuilder &&
            (index - 8 until index).any { previous ->
                (instructions.getOrNull(previous) as? ReferenceInstruction)?.reference.toString() == firstAction
            }
    }
    val call = instructions[listActions] as FiveRegisterInstruction
    check(call.registerCount == 1)
    val actions = call.registerC
    // Keep the normal native renderer and its existing search callback.
    header.addInstructionsWithLabels(
        listActions,
        """
            invoke-static {v$actions}, $actionOwner->$ADD_SEARCH([$action)[$action
            move-result-object v$actions
        """.trimIndent(),
    )
}

internal val playlistSearchPatch = patch {
    compatibleWith(deezerCompatibility)
    execute { playlistSearch28.patchHeader() }
}
