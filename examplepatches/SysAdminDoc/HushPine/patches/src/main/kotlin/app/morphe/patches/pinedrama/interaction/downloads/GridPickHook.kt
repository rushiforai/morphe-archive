/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.misc.navigation.branchTargets
import app.morphe.util.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val VIEW_HOLDER = "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;"
private const val GRID_PICKER = "Lapp/morphe/extension/pinedrama/download/GridPicker;"
private const val GRID_AWEME = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
private const val COLLECTION_CONTENT_ASSEM =
    "Lcom/ss/android/ugc/aweme/favorites/business/collection/assem/CollectionContentAssem;"

/** A drama detail page's episode row, a name PineDrama keeps. */
internal const val SERIES_EPISODE_CELL =
    "Lcom/ss/android/ugc/aweme/series/seriesdetail/powercell/SeriesDetailViewItemCell;"

/** A row of the list form of a drama's Episodes sheet, a name PineDrama keeps. */
internal const val EPISODE_PANEL_LIST_CELL = "Lcom/ss/android/ugc/aweme/episodepanel/EpisodePanelListItemCell;"

/** PineDrama's episode model, which a detail page row wraps; its `aweme` field is the post. */
internal const val EPISODE_MODEL = "Lcom/ss/android/ugc/aweme/model/PaidVideoItem;"

/**
 * A drama detail page episode row's bind (SeriesDetailViewItemCell.Y9 on 48.3.4): the one-row
 * method the cell's onBindItemView bridge casts its row for and calls. The row (X/0KRT) holds
 * [EPISODE_MODEL] in a field.
 */
internal object SeriesEpisodeRowBindFingerprint : Fingerprint(
    definingClass = SERIES_EPISODE_CELL,
    returnType = "V",
    custom = { method, classDef -> method.isCalledByBindBridge(classDef) },
)

/**
 * The Episodes sheet's list row bind: EpisodePanelListItemCell's own onBindItemView, which casts
 * its row (X/057s on 48.3.4, the post in a field) and draws it.
 */
internal object EpisodePanelRowBindFingerprint : Fingerprint(
    definingClass = EPISODE_PANEL_LIST_CELL,
    name = "onBindItemView",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 1 && !AccessFlags.BRIDGE.isSet(method.accessFlags) },
)

/** A cell of the mix player's number sheet (DramaMixVideoDialog), a name PineDrama keeps. */
internal const val EPISODE_PANEL_NUMBER_CELL = "Lcom/ss/android/ugc/aweme/episodepanel/EpisodePanelNumberCell;"

/**
 * The number sheet's cell bind: EpisodePanelNumberCell's own onBindItemView, which casts its row
 * (X/05fY on 48.3.4, holding X/05fL with the episode's number and id but no paid flags) and draws it.
 */
internal object EpisodePanelNumberBindFingerprint : Fingerprint(
    definingClass = EPISODE_PANEL_NUMBER_CELL,
    name = "onBindItemView",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 1 && !AccessFlags.BRIDGE.isSet(method.accessFlags) },
)

/** A cell of the in-player panel's numbered episode grid, a name PineDrama keeps. */
internal const val SERIES_EPISODE_GRID_CELL =
    "Lcom/ss/android/ugc/aweme/minidrama/common/component/innerfeed/playlist/cell/SeriesPanelSquareItemCell;"

/** PineDrama's episode entry, all a numbered grid cell's row (X/0KJp on 48.3.4) holds of the episode. */
internal const val EPISODE_ENTRY = "Lcom/ss/android/ugc/aweme/model/PaidCollectionEpisode;"

/**
 * A numbered episode grid cell's bind (SeriesPanelSquareItemCell.Y9 on 48.3.4): the one-row
 * method the cell's onBindItemView bridges call. Its row holds [EPISODE_ENTRY], not a post.
 */
internal object SeriesEpisodeGridBindFingerprint : Fingerprint(
    definingClass = SERIES_EPISODE_GRID_CELL,
    returnType = "V",
    custom = { method, classDef -> method.isCalledByBindBridge(classDef) },
)

/** Whether the class's one-row onBindItemView bridge calls this one-parameter instance method. */
internal fun Method.isCalledByBindBridge(classDef: ClassDef): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.size != 1 || name == "onBindItemView") return false
    val parameters = parameterTypes.map(CharSequence::toString)
    return classDef.methods.any { bridge ->
        bridge.name == "onBindItemView" && bridge.parameterTypes.size == 1 &&
            bridge.implementation?.instructions?.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == definingClass && it.name == name &&
                        it.parameterTypes.map(CharSequence::toString) == parameters
                } == true
            } == true
    }
}

/** How far up the holder's superclasses RecyclerView.ViewHolder is looked for. */
private const val HOLDER_DEPTH = 8

/**
 * A Favorites collection folder's cell holder's bind (X/10J3.z0 on 47.1.4). The folder draws its
 * posts with its own holder and adapter (X/10J1), not the profile grid's, and this bind takes no
 * post: the adapter stores the post in the holder's field and then calls it, and it reads that
 * field first. Its holder is the one built for CollectionContentAssem, a name PineDrama keeps, and
 * it logs as "AbsAwemeViewHolder" while it loads the cover.
 */
internal object CollectionGridHolderBindFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("AbsAwemeViewHolder"),
    custom = { method, classDef ->
        classDef.methods.any {
            it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == COLLECTION_CONTENT_ASSEM
        } && method.boundPostField() != null
    },
)

/** `this` plus each parameter, a long or a double taking two. */
private fun Method.parameterRegisters() = parameterTypes.fold(1) { total, type ->
    total + if (type.toString() == "J" || type.toString() == "D") 2 else 1
}

/**
 * The holder field a bind that takes no post reads it from: its first instruction has to be
 * `iget-object` of a post off `this`. Null otherwise.
 */
internal fun Method.boundPostField(): FieldReference? {
    val body = implementation ?: return null
    val first = body.instructions.firstOrNull() ?: return null
    if (first.opcode != Opcode.IGET_OBJECT) return null
    val field = (first as ReferenceInstruction).reference as? FieldReference ?: return null
    val thisRegister = body.registerCount - parameterRegisters()
    return field.takeIf { it.type == GRID_AWEME && (first as TwoRegisterInstruction).registerB == thisRegister }
}

/**
 * Why the profile grid cell holder's bind can't take the picker's hook, or null when it can. The
 * bind is ProfileGridHolderBindFingerprint's method (X/0Oec.r6 on 47.1.4), which every profile,
 * Liked and Favorites cell runs through with the post it is about to draw first.
 *
 * <p>The hook reads the holder's `itemView` at the very top, so the bind has to be an instance
 * method of a RecyclerView.ViewHolder (the field is named, androidx keeps it), it has to take the
 * post as its first parameter, and it needs two locals of its own for the view and the post.
 */
internal fun Method.gridPickProblem(superclassOf: (String) -> String?): String? {
    if (AccessFlags.STATIC.isSet(accessFlags)) return "the grid holder's bind is static"
    if (parameterTypes.firstOrNull()?.toString() != GRID_AWEME) {
        return "the grid holder's bind doesn't take the cell's post first"
    }
    return holderProblem(superclassOf)
}

/**
 * The same for a bind that reads its post from the holder (CollectionGridHolderBindFingerprint's):
 * instead of taking the post, it has to read it from `this` as its first instruction.
 */
internal fun Method.gridPickFieldProblem(superclassOf: (String) -> String?): String? {
    if (AccessFlags.STATIC.isSet(accessFlags)) return "the grid holder's bind is static"
    if (boundPostField() == null) return "the grid holder's bind doesn't read the cell's post first"
    return holderProblem(superclassOf)
}

private fun Method.holderProblem(superclassOf: (String) -> String?): String? {
    val body = implementation ?: return "the grid holder's bind has no code"
    if (body.registerCount - parameterRegisters() < 2) {
        return "the grid holder's bind has fewer than two local registers"
    }
    var type: String? = definingClass
    repeat(HOLDER_DEPTH) {
        if (type == VIEW_HOLDER) return null
        type = type?.let(superclassOf) ?: return "the grid holder isn't a RecyclerView.ViewHolder"
    }
    return if (type == VIEW_HOLDER) null else "the grid holder isn't a RecyclerView.ViewHolder"
}

/**
 * Hands each grid cell's root view and post to the picker before TikTok draws the post (#27). It
 * adds two views of its own over the cell when the switch is on and never touches PineDrama's
 * listeners, so off or paused the cell is PineDrama's as it was.
 */
internal fun MutableMethod.hookGridPick(superclassOf: (String) -> String?) {
    gridPickProblem(superclassOf)?.let { throw PatchException("Advanced downloads: $it.") }
    addInstructions(
        0,
        """
            iget-object v0, p0, $VIEW_HOLDER->itemView:Landroid/view/View;
            move-object/from16 v1, p1
            invoke-static { v0, v1 }, $GRID_PICKER->bind(Landroid/view/View;Ljava/lang/Object;)V
        """,
    )
}

/**
 * The same hand-over for a bind that reads its post from the holder, as a Favorites collection
 * folder's does: the post comes from the field the bind itself reads first, which the adapter
 * has just set.
 */
internal fun MutableMethod.hookGridPickFromField(superclassOf: (String) -> String?) {
    gridPickFieldProblem(superclassOf)?.let { throw PatchException("Advanced downloads: $it.") }
    val post = boundPostField()!!
    addInstructions(
        0,
        """
            iget-object v0, p0, $VIEW_HOLDER->itemView:Landroid/view/View;
            iget-object v1, p0, ${post.definingClass}->${post.name}:${post.type}
            invoke-static { v0, v1 }, $GRID_PICKER->bind(Landroid/view/View;Ljava/lang/Object;)V
        """,
    )
}

/**
 * Why a drama episode row bind can't take the picker's hook, or null when it can: the grid
 * holder's checks, the row as its one parameter, and nothing in the bind jumping back to its first
 * instruction, where the hook goes.
 */
internal fun Method.episodeRowPickProblem(superclassOf: (String) -> String?): String? {
    if (AccessFlags.STATIC.isSet(accessFlags)) return "the episode row bind is static"
    if (parameterTypes.size != 1 || !parameterTypes.single().startsWith("L")) {
        return "the episode row bind doesn't take one row"
    }
    if (0 in branchTargets()) return "the episode row bind jumps back to its start"
    return holderProblem(superclassOf)
}

/**
 * Hands each drama episode row's root view and row to the picker before PineDrama draws it. The
 * picker reads the post from the row and gives an episode the account hasn't unlocked no circle
 * (Discussion #12), so nothing here can reach a paid episode.
 */
internal fun MutableMethod.hookEpisodeRowPick(superclassOf: (String) -> String?) =
    hookRowPick(superclassOf, "bindRow")

/**
 * The same hand-over for a numbered episode grid cell, whose row holds only the episode's id and
 * paid flags: the picker gives a locked episode no circle, and Save fetches the others' posts.
 */
internal fun MutableMethod.hookEpisodeGridPick(superclassOf: (String) -> String?) =
    hookRowPick(superclassOf, "bindEpisode")

/**
 * The same hand-over for a cell of the mix player's number sheet, whose row holds only the
 * episode's number and id: the picker looks the id up among the posts PineDrama has loaded and
 * gives anything else, a locked episode included, no circle. Nothing is fetched for these cells.
 */
internal fun MutableMethod.hookEpisodeNumberPick(superclassOf: (String) -> String?) =
    hookRowPick(superclassOf, "bindNumber")

private fun MutableMethod.hookRowPick(superclassOf: (String) -> String?, entry: String) {
    episodeRowPickProblem(superclassOf)?.let { throw PatchException("Advanced downloads: $it.") }
    addInstructions(
        0,
        """
            iget-object v0, p0, $VIEW_HOLDER->itemView:Landroid/view/View;
            move-object/from16 v1, p1
            invoke-static { v0, v1 }, $GRID_PICKER->$entry(Landroid/view/View;Ljava/lang/Object;)V
        """,
    )
}
