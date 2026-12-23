/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Built on SysAdminDoc/Hushfacebook (GPL-3.0). The feed cache's merge as the place to take ads out
 * is the one zeldrisho/morphe-patches found: https://github.com/zeldrisho/morphe-patches
 * The feed unit types read as ads are the ones MrxSiN/ThreadsHideAds named (2.0.0, GPL-3.0):
 * https://github.com/MrxSiN/ThreadsHideAds
 */
package app.morphe.patches.threads.ads

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.download.postModel
import app.morphe.patches.threads.feed.reaching
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.extension.writeStub
import app.morphe.patches.threads.misc.settings.enumConstant
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide ads"

/**
 * Constant names that tell Threads' feed unit type enum apart, which Threads keeps: the ad kinds
 * FeedAds drops (an ad, an ad for ads, the two ad pivots and the ads feedback prompt) and the
 * ordinary post and suggestion kinds it keeps.
 */
internal val UNIT_TYPE_NAMES = listOf(
    "AD", "AD4AD", "INTENT_AWARE_AD_PIVOT", "STAND_ALONE_MULTI_AD_PIVOT", "ADS_FEEDBACK_INTERFACE",
    "THREAD", "SUGGESTED_USERS",
)

/** The name Kotlin's lateinit check gives the feed item's unit type when it's read unset. */
internal const val FEED_ITEM_TYPE = "feedItemType"

/** What Threads' enum of insert answers calls the one for having no page to put the item in. */
internal const val NO_PAGE_ANSWER = "FEED_CACHE_EMPTY"

/**
 * Takes ad posts out of the feed.
 *
 * Each page Threads fetches for the feed goes to the extension before the feed cache merges it,
 * and comes back without the items whose post Threads itself would call an ad. Two of the
 * extension's methods are written in here, since what they call has a new name in every build:
 * the feed item's getter for its post, which the merge itself calls, and the post's own ad check,
 * the one method of the post's model that asks the "injected" check.
 *
 * Found by reading 449 (2026-09-29). A thread unit's own ad check asks its first post's, so an
 * item counts by the post the feed shows.
 *
 * An item also counts as an ad by its feed unit type. Each item carries an enum saying what kind of
 * unit it is, and that enum keeps its constant names, so the extension reads the type's name and
 * drops the ad kinds whole (AD, AD4AD, the ad pivots and the ads feedback prompts), whatever post
 * the unit carries. A third stub reads the item's field for it. The field is found by its type, the
 * one enum on the item naming every ad kind and the ordinary ones, and checked against the item's
 * own getter for it, which [feedItemTypeGetter] finds by the name "feedItemType".
 *
 * An opened post fetches its own ads to show among its replies, and those never reach the feed
 * cache. [permalinkAdsPatch] hands that list to the extension too.
 *
 * Threads can also put an ad into a For You page it already holds, one item at a position, which
 * passes no merge. The insert asks the extension first, and an ad goes the way the insert goes
 * when the cache holds no page, instead of going in (454, 2026-11-05; 455 inlined the insert, 456
 * put it back on the cache's handler).
 */
@Suppress("unused")
val hideAdsPatch = patch(
    name = PATCH,
    description = "Removes sponsored posts from your feed and from under the posts you open before Threads shows" +
        " them, so they leave no gap. On by default. Turn it off in HushThreads settings > Feed.",
    default = true,
) {
    category("Ads")
    dependsOn(settingsPatch)
    dependsOn(feedPageFilterPatch)
    dependsOn(feedUnitTypePatch)
    dependsOn(permalinkAdsPatch)
    compatibleWith(*AppCompatibilities.threads())
    dependsOn(threadsExtensionPatch)

    execute {
        requireStatusMethod("hideAds")
        // The post's own ad check directly returns the injected check, without an alternate exit.
        val injected = InjectedAdCheckFingerprint.method
        val post = postModel(PATCH).type
        val isAd = mutableClassDefBy(post).methods.filter { method ->
            if (method.returnType != "Z" || method.parameterTypes.isNotEmpty() || AccessFlags.STATIC.isSet(method.accessFlags)) {
                return@filter false
            }
            val body = method.implementation?.instructions?.toList() ?: return@filter false
            val calls = body.mapIndexedNotNull { index, instruction ->
                instruction.getReference<MethodReference>()?.takeIf {
                    it.definingClass == injected.definingClass && it.name == injected.name &&
                        it.returnType == injected.returnType &&
                        it.parameterTypes.map(CharSequence::toString) == injected.parameterTypes.map(CharSequence::toString)
                }?.let { index }
            }
            body.size >= 3 && calls.singleOrNull() == body.size - 3 &&
                body[body.size - 3].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                body[body.size - 2].opcode == Opcode.MOVE_RESULT && body.last().opcode == Opcode.RETURN &&
                (body[body.size - 2] as OneRegisterInstruction).registerA == (body.last() as OneRegisterInstruction).registerA &&
                method.implementation!!.tryBlocks.isEmpty() &&
                body.dropLast(1).all { it.opcode.canContinue() && it !is OffsetInstruction }
        }.singleOrPatchException("$PATCH: the post's own boolean method that directly returns the injected check")

        writeStub(
            FEED_ADS, "isAd", 2,
            """
                check-cast p0, $post
                invoke-virtual { p0 }, $post->${isAd.name}()Z
                move-result v0
                return v0
            """,
        )

        val item = FeedPageMergeFingerprint.method.itemMediaGetter(post).definingClass
        hookAdInserts(item)

        enableStatus("hideAds")
    }
}

/**
 * For You's insert of one feed item at a position in a page the cache already holds: the one method
 * taking the feed item and an int and answering an enum with a [NO_PAGE_ANSWER] that
 * [FOR_YOU_LOCAL_SOURCE] or, since 459, an interface of it declares (the vending orchestrator
 * implements that interface too). Through 459 the answer was an Integer code. Threads places an ad
 * through it apart from any page fetch, so the ad never meets the merge's filter. 455 inlined the
 * insert into its caller, 456 to 458 kept its body in [FEED_CACHE_HANDLER]'s override, and 459 moved
 * the body into [FEED_CACHE], which the handler's override, the vending orchestrator's and the replay
 * of a vending pass's buffered inserts all call.
 * The body takes the cache's first page and, for none, goes to its own code for having no page.
 * Right before that check the insert asks [FeedAds], and an ad goes the no-page way, which tells the
 * caller nothing went in. Threads logs every answer but success as an insert that didn't happen and
 * moves on (it retries only one other answer), so the ad reads as one Threads itself declined, never
 * as one to try again.
 */
private fun hookAdInserts(item: String) {
    val source = classDefBy(FOR_YOU_LOCAL_SOURCE)
    val declared = (listOf(source) + source.interfaces.mapNotNull { classDefByOrNull(it) }).flatMap { it.methods }.filter {
        it.parameterTypes.size == 2 && it.parameterTypes[1].toString() == "I" &&
            it.parameterTypes[0].startsWith("L") && noPageAnswer(it.returnType) != null
    }.distinctBy { it.name + it.parameterTypes.joinToString() }
        .singleOrPatchException("$PATCH: For You's insert of one item at a position")
    val answer = declared.returnType
    val noPageAnswer = noPageAnswer(answer)!!
    if (declared.parameterTypes[0].toString() != item) {
        throw PatchException("$PATCH: For You's insert takes ${declared.parameterTypes[0]}, not the feed item $item")
    }
    val handler = mutableClassDefBy(FEED_CACHE_HANDLER)
    if (handler.superclass != FOR_YOU_LOCAL_SOURCE) {
        throw PatchException("$PATCH: $FEED_CACHE_HANDLER no longer extends $FOR_YOU_LOCAL_SOURCE")
    }
    val override = handler.methods.filter {
        it.name == declared.name && it.returnType == answer &&
            it.parameterTypes.map(CharSequence::toString) == declared.parameterTypes.map(CharSequence::toString)
    }.singleOrPatchException("$PATCH: $FEED_CACHE_HANDLER's insert ${declared.name}")
    val insert = if (override.noPageChecks(noPageAnswer).isNotEmpty()) override else {
        // Since 459 the override hands the item and position to the feed cache's own insert and returns its answer.
        val forwarded = override.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }.filter {
            it.definingClass == FEED_CACHE && it.returnType == answer &&
                it.parameterTypes.map(CharSequence::toString) == declared.parameterTypes.map(CharSequence::toString)
        }.singleOrPatchException("$PATCH: the feed cache's insert $FEED_CACHE_HANDLER's ${declared.name} hands on to")
        mutableClassDefBy(FEED_CACHE).methods.filter {
            it.name == forwarded.name && it.returnType == answer &&
                it.parameterTypes.map(CharSequence::toString) == declared.parameterTypes.map(CharSequence::toString)
        }.singleOrPatchException("$PATCH: $FEED_CACHE's insert ${forwarded.name}")
    }
    val (check, noPage) = insert.noPageCheck(noPageAnswer)
    val held = insert.parameterRegisterNumber(0)
    val reaching = insert.reaching(check, setOf(held))
    if (!reaching.fromEntry || reaching.writes.isNotEmpty()) {
        throw PatchException("$PATCH: the insert's item register v$held doesn't hold the item at its page check")
    }
    // A register the ask can borrow: read on neither way on from it.
    val liveness = RegisterLiveness.of(insert)
    val free = (0 until minOf(16, insert.implementation!!.registerCount)).firstOrNull {
        it != held && it !in liveness.liveInto(check) && it !in liveness.liveInto(noPage)
    } ?: throw PatchException("$PATCH: the insert has no register free at its page check")
    insert.addInstructions(
        check,
        """
            invoke-static/range { v$held .. v$held }, $FEED_ADS->insertedAd(Ljava/lang/Object;)Z
            move-result v$free
            if-nez v$free, :no_page
        """,
        ExternalLabel("no_page", insert.getInstruction(noPage)),
    )
}

/** The constant [type] calls [NO_PAGE_ANSWER], or null when it isn't an enum with one. */
private fun noPageAnswer(type: String): FieldReference? =
    classDefByOrNull(type)?.takeIf { it.superclass == "Ljava/lang/Enum;" }
        ?.methods?.singleOrNull { it.name == "<clinit>" }?.let { enumConstant(it, NO_PAGE_ANSWER) }

/**
 * The insert's check for a page to put the item in, and where it goes for none: the `check-cast`
 * of the page right before an `if-eqz` on it, which jumps to a read of [answer].
 */
private fun Method.noPageCheck(answer: FieldReference): Pair<Int, Int> =
    noPageChecks(answer).singleOrPatchException("$PATCH: $definingClass->$name's check for having no page")

private fun Method.noPageChecks(answer: FieldReference): List<Pair<Int, Int>> {
    val flow = ControlFlow.of(this)
    val body = flow.instructions
    val checks = body.indices.filter { index ->
        index + 1 < body.size && body[index].opcode == Opcode.CHECK_CAST && body[index + 1].opcode == Opcode.IF_EQZ &&
            (body[index] as OneRegisterInstruction).registerA == (body[index + 1] as OneRegisterInstruction).registerA
    }.mapNotNull { index ->
        val target = flow.normal[index + 1].singleOrNull { it != index + 2 } ?: return@mapNotNull null
        val read = body[target]
        (index to target).takeIf {
            read.opcode == Opcode.SGET_OBJECT && read.getReference<FieldReference>()?.toString() == answer.toString()
        }
    }
    return checks
}

private fun Method.strings(): Set<String> =
    implementation?.instructions?.mapNotNull { it.getReference<StringReference>()?.string }?.toSet().orEmpty()

/** Whether [type] is Threads' feed unit type: an enum whose constants include every one of [UNIT_TYPE_NAMES]. */
internal fun isFeedUnitType(type: String): Boolean {
    val enum = classDefByOrNull(type) ?: return false
    if (enum.superclass != "Ljava/lang/Enum;") return false
    val names = feedUnitTypeNames(type)
    return UNIT_TYPE_NAMES.all { it in names }
}

/** Every string the enum [type] makes its constants from: the constants' names and their names on the wire. */
internal fun feedUnitTypeNames(type: String): Set<String> =
    classDefByOrNull(type)?.methods?.singleOrNull { it.name == "<clinit>" }?.strings().orEmpty()

/**
 * The feed item class's own getter for its unit type, found by the name [FEED_ITEM_TYPE] its unset
 * check throws with. Through 459 the getter held that name itself. 460 moved the throw into a static
 * that reads no field, so there the getter is the method that calls it.
 */
internal fun ClassDef.feedItemTypeGetter(patch: String): Method {
    val named = methods.filter { FEED_ITEM_TYPE in it.strings() }
        .singleOrPatchException("$patch: the method of $type naming $FEED_ITEM_TYPE")
    val candidates: List<Method> = if (!AccessFlags.STATIC.isSet(named.accessFlags)) listOf(named) else methods.filter { method ->
        method.implementation?.instructions?.any { it.getReference<MethodReference>()?.toString() == named.toString() } == true
    }
    return candidates.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            it.parameterTypes.isEmpty() && it.returnType.startsWith("L") && it.returnType == named.returnType
    }.singleOrPatchException("$patch: the $FEED_ITEM_TYPE getter of $type")
}

/**
 * The feed item's field holding its unit type, as smali names it: the item's one instance field of
 * the feed unit type enum, and the one its [feedItemTypeGetter] reads. Throws unless both agree.
 */
internal fun feedUnitTypeField(item: String): String {
    val itemClass = classDefByOrNull(item) ?: throw PatchException("$PATCH: Threads carries no feed item class $item")
    val fields = itemClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && isFeedUnitType(it.type) }
    val field = fields.singleOrNull()
        ?: throw PatchException("$PATCH: expected one feed unit type field in $item, found ${fields.map { it.name }}")
    val getter = itemClass.feedItemTypeGetter(PATCH)
    val reads = getter.implementation!!.instructions.mapNotNull { instruction ->
        instruction.getReference<FieldReference>()?.takeIf { instruction.opcode == Opcode.IGET_OBJECT }
    }
    val read = reads.singleOrNull()
    if (read == null || read.definingClass != item || read.name != field.name || read.type != field.type ||
        getter.returnType != field.type
    ) {
        throw PatchException("$PATCH: $item's $FEED_ITEM_TYPE getter ${getter.name} doesn't answer ${field.name}")
    }
    return "$item->${field.name}:${field.type}"
}
