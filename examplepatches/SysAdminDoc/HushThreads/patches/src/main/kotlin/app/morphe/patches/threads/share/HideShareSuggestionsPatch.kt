/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.share

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.extension.writeStub
import app.morphe.patches.threads.misc.screenshot.holdsString
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SHARE_PEOPLE_PATCH = "Hide suggested people when sharing"
internal const val SHARE_SUGGESTIONS = "$EXTENSION_PACKAGE/share/ShareSuggestions;"
internal const val SHARE_PEOPLE = "$SHARE_SUGGESTIONS->people(Ljava/lang/Iterable;)Ljava/lang/Iterable;"

private const val SHARE_DATA = "Lcom/instagram/barcelona/share/data/messaging"

/** What fills the share sheet's list before anything is typed. Threads keeps its name. */
internal const val SHARE_REPOSITORY = "$SHARE_DATA/MessageCandidatesSuggestionsRepository;"

/** The three sessions that move entries up the list, which only the merging method is handed together. */
private val SHARE_SESSIONS = listOf("FreshnessBoostSession", "RecentTargetPromotionSession", "TrendChatPromotionSession")
    .map { "$SHARE_DATA/$it;" }

/** The server's two kinds of entry, by their GraphQL types: a person and a chat. */
internal const val SHARE_PERSON_KIND = "SlideUser"
internal const val SHARE_CHAT_KIND = "SlideThread"

private const val OBJECT = "Ljava/lang/Object;"
private const val ITERABLE = "Ljava/lang/Iterable;"

/**
 * Takes the people Threads suggests off the share sheet's list, so it holds only chats.
 *
 * Until something is typed, the sheet lists a ranked mix the server sends: chats from the account's
 * inbox, one-on-one ones included, and people it thinks the post may be for, with no chat behind
 * them. Threads' own disk cache calls the first slide_thread and the second threads_user, and keeps
 * a "people you may know" label beside a person. One repository loads both, keeps them in memory
 * and on disk, and one method of it merges them right before each list goes to the sheet. The
 * merged list goes to the extension there, so what Threads keeps stays whole and turning the switch
 * off brings the people back with the next list. Typing a name searches with another method, which
 * isn't touched.
 *
 * Found by reading 460 (2026-12-22).
 */
@Suppress("unused")
val hideShareSuggestionsPatch = patch(
    name = "Hide suggested people when sharing",
    description = "Takes the people Threads suggests off the share sheet, so it lists only chats you already have. " +
        "Searching still finds anyone. Starts off. Turn it on in HushThreads settings > Appearance.",
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideShareSuggestions")
        // Everything is found and checked before the first change, so a refusal leaves Threads as it was.
        val merged = mergedShareList()
        val person = sharePersonEntry()

        writeStub(
            SHARE_SUGGESTIONS, "isPerson", 2,
            """
                instance-of v0, p0, $person
                return v0
            """,
        )
        mutableClassDefBy(SHARE_REPOSITORY).findMutableMethodOf(merged.method).addInstructions(
            merged.copy,
            """
                invoke-static { v${merged.list} }, $SHARE_PEOPLE
                move-result-object v${merged.list}
            """,
        )
        enableStatus("hideShareSuggestions")
    }
}

/** The repository's method that merges the sheet's list, and the call at [copy] that copies [list], its answer. */
internal class MergedShareList(val method: Method, val copy: Int, val list: Int)

/**
 * [MergedShareList]: the one static method handed all three sessions. It ends by copying the merged
 * list into an immutable one and returning that. Nothing but the instruction before the copy may
 * lead into it, or a list could reach it without passing the extension.
 */
internal fun mergedShareList(): MergedShareList {
    val method = shareRepository().filter { method -> SHARE_SESSIONS.all { it in method.parameterTypes.map { type -> type.toString() } } }
        .singleOrPatchException("$SHARE_PEOPLE_PATCH: the method of $SHARE_REPOSITORY that merges the share sheet's list")
    val where = "${method.definingClass}->${method.name}"
    val body = method.shareCode()
    val copy = body.indices.filter { body.copiesAndReturns(it) }
        .singleOrPatchException("$SHARE_PEOPLE_PATCH: the copy of the merged list $where returns")
    val from = ControlFlow.of(method).normal.withIndex().filter { copy in it.value }.map { it.index }
    if (from != listOf(copy - 1)) {
        throw PatchException("$SHARE_PEOPLE_PATCH: $where reaches its copy of the merged list from $from, not only from ${copy - 1}")
    }
    return MergedShareList(method, copy, (body[copy] as FiveRegisterInstruction).registerC)
}

/** Whether the instruction at [at] hands one Iterable to a static method whose answer is returned right after. */
private fun List<Instruction>.copiesAndReturns(at: Int): Boolean {
    val call = this[at] as? FiveRegisterInstruction ?: return false
    if (call.opcode != Opcode.INVOKE_STATIC) return false
    if (call.getReference<MethodReference>()?.parameterTypes?.map { it.toString() } != listOf(ITERABLE)) return false
    val result = getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction ?: return false
    val answer = getOrNull(at + 2)?.takeIf { it.opcode == Opcode.RETURN_OBJECT } as? OneRegisterInstruction ?: return false
    return result.registerA == answer.registerA
}

/**
 * The class of a person on the sheet. The method that reads the server's answer holds both kinds'
 * GraphQL types. It has a chat built by another static method of the repository and builds a person
 * itself, and the two extend the same class.
 */
internal fun sharePersonEntry(): String {
    val loader = shareRepository().filter { it.holdsString(SHARE_PERSON_KIND) && it.holdsString(SHARE_CHAT_KIND) }
        .singleOrPatchException("$SHARE_PEOPLE_PATCH: the method of $SHARE_REPOSITORY that reads the server's suggestions")
    val where = "${loader.definingClass}->${loader.name}"
    val body = loader.shareCode()
    val chats = body.filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .mapNotNull { it.getReference<MethodReference>() }.filter { it.definingClass == SHARE_REPOSITORY }
        .map { it.returnType }.distinct().filter { entryType(it) != null }
    val chat = chats.singleOrPatchException("$SHARE_PEOPLE_PATCH: the class of a chat $where has built")
    val entry = entryType(chat)
    val person = body.filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { it.getReference<TypeReference>()?.type }.distinct()
        .filter { it != chat && entryType(it) == entry }
        .singleOrPatchException("$SHARE_PEOPLE_PATCH: the class of a person $where builds, a $entry like $chat")
    if (!AccessFlags.PUBLIC.isSet(classDefBy(person).accessFlags)) {
        throw PatchException("$SHARE_PEOPLE_PATCH: the extension can't see $person")
    }
    return person
}

/** The class of the app that [type] extends, or null when it extends none. */
private fun entryType(type: String): String? =
    classDefByOrNull(type)?.superclass?.takeIf { it != OBJECT && classDefByOrNull(it) != null }

/** The repository's static methods. */
private fun shareRepository(): List<Method> =
    (classDefByOrNull(SHARE_REPOSITORY) ?: throw PatchException("$SHARE_PEOPLE_PATCH: Threads carries no $SHARE_REPOSITORY"))
        .methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) }

private fun Method.shareCode(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
