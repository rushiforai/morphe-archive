/*
 * Forked from https://github.com/SysAdminDoc/HushGram at da5815b6 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Found by reading 457 and 458 (2026-12-08).
 */
package app.morphe.patches.threads.misc.recentsearches

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireFreeAt
import app.morphe.patches.threads.misc.extension.requireLocals
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.screenshot.holdsString
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Don't save recent searches"
internal const val RECENT_SEARCHES = "$EXTENSION_PACKAGE/search/RecentSearches;"
internal const val KEEP = "$RECENT_SEARCHES->keep()Z"
private const val ALLOW_SYNC = "$RECENT_SEARCHES->allowSync()Z"

private const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"

/** What Threads calls on whatever wants to know it came to the front. It keeps this name. */
private const val FOREGROUNDED = "onAppForegrounded"

/** The endpoint Search tells about each result you open, which keeps Recent on Meta's side. */
internal const val REGISTER_RECENT = "fbsearch/register_recent_search_click/"

/** What the method sending [REGISTER_RECENT] takes first: the session, the result's id and name, and its type. */
internal val REGISTER_PARAMETERS = listOf(USER_SESSION, "Ljava/lang/String;", "Ljava/lang/String;", "I")

/** Two lines the recent searches cache logs when it can't write its list, which find its class. */
internal const val RECENT_CACHE = "RecentSearchCache"
internal const val RECENT_CACHE_FAILED = "Error saving recent searches. Clearing results."

/** The cache's add puts the new entry at the top of its list, which its remove doesn't. */
internal const val LIST_ADD_AT = "Ljava/util/List;->add(ILjava/lang/Object;)V"

/** The messages search's own Recent list. Threads keeps this class's name. */
internal const val MESSAGES_SEARCH = "Lcom/instagram/barcelona/messaging/search/data/BcnSlideSearchRepository;"

/** The messages search's add puts the new entry at the top of its list the same way. */
internal const val ABSTRACT_LIST_ADD_AT = "Ljava/util/AbstractList;->add(ILjava/lang/Object;)V"

/**
 * Keeps new searches out of Search's Recent list.
 *
 * Threads remembers a search in three places, all from Instagram's search code. Opening a result
 * calls one method that tells Meta's servers about it, which keep Recent for the account. The
 * recent searches cache's add puts the result or word at the top of the list on the phone, which
 * Search's Recent shows. The messages search keeps a Recent list of its own in its repository, and
 * its add does the same there. The extension is asked first thing in all three, and on a no each
 * returns before it does anything. All three return nothing, so leaving early needs no answer.
 *
 * 460 adds a job that runs each time Threads comes to the front. The first time, it tells Meta's
 * servers about each search saved on the phone. Once that's done it asks them for their list, at most
 * once an hour, and swaps the phone's list for it. Stopping only the sending would let the swap drop
 * every search the servers never heard of, so the job asks its own question where it starts
 * ([savedSearchSync]) and on a no does neither. It marks nothing as done, so it picks up from there
 * once the switch is off.
 *
 * The cache's remove and clear aren't touched, so what's already in Recent stays and clearing it
 * works as before. Searching itself never goes through these methods.
 *
 * Each anchor is a string, a kept class name or a framework call, and the patch refuses rather than
 * guessing when one of them isn't there exactly once.
 */
@Suppress("unused")
val dontSaveRecentSearchesPatch = patch(
    name = PATCH,
    description = "Accounts and words you search for stay out of your Recent list, in Search and in messages. " +
        "Searches already there stay until you clear them. Starts off. Turn it on in HushThreads settings > Privacy.",
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("dontSaveRecentSearches")
        // Everything is found before anything changes, so a refusal leaves the app as it was.
        val writes = listOf(registerRecentSearch(), recentSearchAdd(), messagesRecentSearchAdd())
        val sync = savedSearchSync()
        (writes + sync).forEach { it.requireAskable() }
        writes.forEach { it.askFirst(KEEP) }
        sync.askFirst(ALLOW_SYNC)
        enableStatus("dontSaveRecentSearches")
    }
}

private fun refuse(detail: String): Nothing = throw PatchException("$PATCH: $detail")

private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Method.calls(reference: String): Boolean = implementation?.instructions?.any {
    it.getReference<MethodReference>()?.toString() == reference
} == true

/** Every method that sends [REGISTER_RECENT]. */
private fun recentSenders(): List<MutableMethod> =
    classDefByStrings(REGISTER_RECENT, StringComparisonType.EQUALS)
        .distinctBy { it.type }
        .flatMap { classDef -> mutableClassDefBy(classDef.type).methods.filter { it.holdsString(REGISTER_RECENT) } }

/** Whether [this] takes [REGISTER_PARAMETERS] first and returns nothing: the sender for one result you open. */
internal fun Method.sendsOneResult(): Boolean =
    returnType == "V" && parameterTypes.take(REGISTER_PARAMETERS.size).map { it.toString() } == REGISTER_PARAMETERS

/** The one method that sends [REGISTER_RECENT] for a result you open, taking [REGISTER_PARAMETERS] first and returning nothing. */
internal fun registerRecentSearch(): MutableMethod {
    val senders = recentSenders()
    val single = senders.filter { it.sendsOneResult() }
    return single.singleOrNull()
        ?: refuse("expected one method sending \"$REGISTER_RECENT\" for a result you open, found ${single.size} of ${senders.size}")
}

/** Whether [this] makes its class from the session alone. */
private fun Method.isSessionConstructor(): Boolean =
    name == "<init>" && parameterTypes.map { it.toString() } == listOf(USER_SESSION)

/**
 * Where 460's job for Recent starts: the one static method of its class that takes the job, returns
 * nothing and reads the uploader it holds.
 *
 * Nothing in the job is named or holds a string of its own, so it's found from the lambda that sends
 * [REGISTER_RECENT] for the searches saved on the phone. Redex merges that lambda with others and a
 * dozen classes make one, but the uploader is made from the session alone, and the job is made from
 * the session alone too, makes the uploader and is told when Threads comes to the front.
 */
internal fun savedSearchSync(): MutableMethod {
    val senders = recentSenders().filterNot { it.sendsOneResult() }
    val lambda = senders.singleOrNull()?.definingClass
        ?: refuse("expected one method sending \"$REGISTER_RECENT\" for the searches saved on the phone, found ${senders.size}")
    // What each class made from the session makes in turn.
    val makes = mutableMapOf<String, Set<String>>()
    val foregrounded = mutableSetOf<String>()
    classDefForEach { classDef ->
        val constructor = classDef.methods.firstOrNull { it.isSessionConstructor() } ?: return@classDefForEach
        makes[classDef.type] = constructor.implementation?.instructions.orEmptyList()
            .filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.getReference<TypeReference>()?.type }.toSet()
        if (classDef.methods.any { it.name == FOREGROUNDED }) foregrounded += classDef.type
    }
    val uploaders = makes.filterValues { lambda in it }.keys
    val starts = foregrounded.filter { job -> makes.getValue(job).any { it in uploaders } }.flatMap { job ->
        mutableClassDefBy(job).methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf(job) &&
                method.implementation?.instructions.orEmptyList().any { it.getReference<FieldReference>()?.type in uploaders }
        }
    }
    return starts.singleOrNull()
        ?: refuse("expected one start of the job that syncs recent searches, found ${starts.size}")
}

private fun Iterable<Instruction>?.orEmptyList(): List<Instruction> = this?.toList() ?: emptyList()

/** Whether [this] is the recent searches cache's add: an instance method taking an object, returning nothing, that calls [LIST_ADD_AT]. */
internal fun Method.isCacheAdd(): Boolean =
    !AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
        parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") && calls(LIST_ADD_AT)

/** The recent searches cache's add, in the one class holding [RECENT_CACHE] and [RECENT_CACHE_FAILED]. */
internal fun recentSearchAdd(): MutableMethod {
    val caches = classDefByStrings(RECENT_CACHE_FAILED, StringComparisonType.EQUALS)
        .distinctBy { it.type }
        .map { mutableClassDefBy(it.type) }
        .filter { cache -> cache.methods.any { it.holdsString(RECENT_CACHE) } && cache.methods.any { it.holdsString(RECENT_CACHE_FAILED) } }
    val cache = caches.singleOrNull() ?: refuse("expected one class holding \"$RECENT_CACHE\", found ${caches.size}")
    val adds = cache.methods.filter { it.isCacheAdd() }
    return adds.singleOrNull() ?: refuse("expected one add in ${cache.type}, found ${adds.size}")
}

/** Whether [this] is the messages search's add: the instance method returning nothing that calls [ABSTRACT_LIST_ADD_AT]. */
internal fun Method.isMessagesAdd(): Boolean =
    !AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" && calls(ABSTRACT_LIST_ADD_AT)

/** The messages search's add: the one method of [MESSAGES_SEARCH] that [isMessagesAdd]. */
internal fun messagesRecentSearchAdd(): MutableMethod {
    if (classDefByOrNull(MESSAGES_SEARCH) == null) refuse("$MESSAGES_SEARCH isn't in this build")
    // Read through the mutable copy, so what's checked is what the patch changes.
    val adds = mutableClassDefBy(MESSAGES_SEARCH).methods.filter { it.isMessagesAdd() }
    return adds.singleOrNull() ?: refuse("expected one add in $MESSAGES_SEARCH, found ${adds.size}")
}

/** Throws unless v0, which [askFirst] borrows, is a local nothing reads before the method writes it. */
private fun MutableMethod.requireAskable() {
    requireLocals(PATCH, 1)
    requireFreeAt(PATCH, 0, listOf(0))
    if (returnType != "V") refuse("${signature()} returns $returnType, not void")
}

/**
 * Puts [question] first: on a false the method returns before doing anything, so nothing is saved,
 * sent or swapped. It borrows v0, which holds nothing before the method's own first instruction runs.
 */
private fun MutableMethod.askFirst(question: String) {
    addInstructions(
        0,
        """
            invoke-static { }, $question
            move-result v0
            if-nez v0, :keep
            return-void
        """,
        ExternalLabel("keep", getInstruction(0)),
    )
}
