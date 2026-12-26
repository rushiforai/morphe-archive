/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireLocals
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Show tags on filtered posts"
internal const val COVER_TAGS_LINE = "$EXTENSION_PACKAGE/ui/FilteredCoverTags;->line(Ljava/util/List;Ljava/lang/String;)Ljava/lang/CharSequence;"
internal const val COVER_TAGS_SHOW = "$EXTENSION_PACKAGE/ui/FilteredCoverTags;->show(Landroid/view/View;Ljava/lang/CharSequence;)V"

/** Tumblr's cover over a filtered post and the holder Tumblr's feed keeps it in. Both names are kept. */
internal const val FILTERING_CARD = "Lcom/tumblr/ui/widget/FilteringCard;"
internal const val FILTERING_CARD_HOLDER = "Lcom/tumblr/ui/widget/graywater/viewholder/FilteringCardViewHolder;"
private const val COVER_TIMELINEABLE = "Lcom/tumblr/rumblr/model/Timelineable;"

/**
 * What the hook reads: [bind] fills a filtered post's cover; [card] hands back the holder's card;
 * [post] hands back the timeline item's post, which is cast to [postType]; [matched] lists the
 * post's matched tags and [tags] joins all its tags with commas.
 */
internal class FilteredCoverSites(
    val bind: Method,
    val card: MethodReference,
    val post: MethodReference,
    val postType: String,
    val matched: MethodReference,
    val tags: MethodReference,
)

/**
 * Tumblr covers a post that matched one of your filtered tags or words with a card, filled by one
 * binder base class for both kinds. Its `(item, holder, payloads, position)` method takes the card
 * from the holder, puts the cover's title on it and at most two matched items, and its subclass for
 * tags answers its `()Z` question true and lists the post's matched tags through one getter of the
 * post. The post's own tags come from the post's one `()String` that joins them with commas, built
 * from its `" #"`-separated line.
 *
 * The patch puts a call in front of that binder's first instruction: it reads the post, its matched
 * tags and its tags line into the method's two locals, asks [COVER_TAGS_LINE] for the list to show,
 * and hands the answer and the card to [COVER_TAGS_SHOW]. The extension draws the list under
 * Tumblr's box of matched tags; with the switch off it takes it off again, so the cover is Tumblr's.
 *
 * In Tumblr 47.7.0.108 the binder is `sc9.i`, its tags subclass `d5m`, the post `hj1`, the matched
 * tags getter `M` and the tags line `F0` (2026-12-25).
 */
@Suppress("unused")
val filteredPostTagsPatch = bytecodePatch(
    name = PATCH,
    description = "Lists a post's tags on the cover Tumblr puts over it for your filters, the ones that matched first. " +
        "Works while Hide filtered posts is off. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed.",
    default = true,
) {
    category("Filtering")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("showFilteredPostTags")
        requireStatusMethod("filteredCoverTags")
        hookFilteredCover(resolveFilteredCover())
        enableCapability("filteredCoverTags")
        enableStatus("showFilteredPostTags")
    }
}

internal fun BytecodePatchContext.resolveFilteredCover(): FilteredCoverSites {
    requireExtensionHook(PATCH, COVER_TAGS_LINE)
    requireExtensionHook(PATCH, COVER_TAGS_SHOW)
    val binds = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.methods.filterTo(binds) { method ->
            val types = method.parameterTypes.map(CharSequence::toString)
            !method.isStatic() && method.returnType == "V" && types.size == 4 && types[1] == FILTERING_CARD_HOLDER &&
                method.instructionList().any { step ->
                    step.methodRef()?.let { it.definingClass == FILTERING_CARD && it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;", "Z") } == true
                }
        }
    }
    val bind = binds.only(PATCH, "the binder that fills a filtered post's cover")
    val body = bind.instructionList()
    val card = body.mapNotNull { it.methodRef() }.filter {
        it.definingClass == FILTERING_CARD_HOLDER && it.returnType == FILTERING_CARD && it.parameterTypes.isEmpty()
    }.distinctBy(MethodReference::toString).only(PATCH, "the holder's cover card")
    val reads = body.indices.mapNotNull { at ->
        val call = body[at].methodRef()
        val cast = body.getOrNull(at + 2)
        if (call == null || call.returnType != COVER_TIMELINEABLE || call.parameterTypes.isNotEmpty() ||
            body.getOrNull(at + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT || cast?.opcode != Opcode.CHECK_CAST
        ) return@mapNotNull null
        call to ((cast as ReferenceInstruction).reference as TypeReference).type
    }.distinctBy { (call, type) -> "$call$type" }
    val (post, postType) = reads.only(PATCH, "the post the cover is over")

    val base = classDefBy(bind.definingClass)
    val itemType = bind.parameterTypes[0].toString()
    val question = base.methods.filter {
        AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.isEmpty()
    }.only(PATCH, "the cover's question whether it lists tags")
    val items = base.methods.filter {
        AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "Ljava/util/List;" &&
            it.parameterTypes.map(CharSequence::toString) == listOf(itemType)
    }.only(PATCH, "the cover's list of matched items")
    val tagCovers = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.superclass != base.type) return@classDefForEach
        val asked = owner.methods.singleOrNull { it.name == question.name && it.returnType == "Z" && it.parameterTypes.isEmpty() }
        val answer = asked?.instructionList()
        val yes = answer != null && answer.size == 2 && answer[0].opcode == Opcode.CONST_4 &&
            (answer[0] as NarrowLiteralInstruction).narrowLiteral == 1 &&
            answer[1].opcode == Opcode.RETURN
        if (yes) owner.methods.filterTo(tagCovers) {
            it.name == items.name && it.parameterTypes.map(CharSequence::toString) == listOf(itemType)
        }
    }
    val tagCover = tagCovers.only(PATCH, "the tags cover's list of matched tags")
    val matched = tagCover.instructionList().mapNotNull { it.methodRef() }.filter {
        it.definingClass == postType && it.returnType == "Ljava/util/List;" && it.parameterTypes.isEmpty()
    }.distinctBy(MethodReference::toString).only(PATCH, "the post's matched tags")
    val tags = classDefBy(postType).methods.filter {
        !it.isStatic() && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() &&
            it.strings().containsAll(listOf(" #", ", ", "#"))
    }.only(PATCH, "the post's tags joined by commas")
    return FilteredCoverSites(bind, card, post, postType, matched, tags)
}

/**
 * Reads the post's matched tags and tags line into the binder's two locals, asks the extension for
 * the list and hands it the card, all in front of the binder's first instruction, where neither
 * local holds anything yet and every parameter is still what Tumblr passed.
 */
internal fun BytecodePatchContext.hookFilteredCover(found: FilteredCoverSites) {
    val bind = mutableOf(found.bind)
    requireShape(PATCH, !bind.isJumpTarget(0), "Tumblr's code jumps back to the start of ${bind.name}")
    bind.requireLocals(PATCH, 2)
    // p1 and p2, the item and the holder, are named in four-bit invokes.
    val registers = bind.implementation!!.registerCount
    requireShape(PATCH, registers - bind.parameterTypes.size - 1 + 2 <= 15, "${bind.name} keeps its holder past v15")
    bind.addInstructions(
        0,
        """
            invoke-virtual {p1}, ${found.post}
            move-result-object v1
            check-cast v1, ${found.postType}
            invoke-virtual {v1}, ${found.matched}
            move-result-object v0
            invoke-virtual {v1}, ${found.tags}
            move-result-object v1
            invoke-static {v0, v1}, $COVER_TAGS_LINE
            move-result-object v0
            invoke-virtual {p2}, ${found.card}
            move-result-object v1
            invoke-static {v1, v0}, $COVER_TAGS_SHOW
        """,
    )
}
