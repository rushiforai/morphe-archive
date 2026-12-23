/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.notifications

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.extension.writeStub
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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide Activity suggestions"
internal const val ACTIVITY_SUGGESTIONS = "$EXTENSION_PACKAGE/notifications/ActivitySuggestions;"
internal const val ACTIVITY_ENTRIES = "$ACTIVITY_SUGGESTIONS->entries(Ljava/util/List;)Ljava/util/List;"

/** The use case that turns the server's answer into Activity's list, a name Threads keeps. */
internal const val ACTIVITY_USE_CASE = "Lcom/instagram/barcelona/activityfeed/usecase/ActivityFeedUseCase;"

/** The one kind of entry Threads itself looks for by name while it builds the list. */
internal const val PENDING_REPLY_ENTRY = "text_post_app_pending_reply_approval"

private const val LIST = "Ljava/util/List;"
private const val STRING = "Ljava/lang/String;"
private const val STRING_EQUALS = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"

/** Priority, new and earlier: the lists of entries in the server's answer. */
private const val SECTIONS = 3

/**
 * Takes follow suggestions and suggested threads out of Activity.
 *
 * The server answers with three lists of entries (priority, new and earlier), each entry carrying
 * the name of its kind. The use case reads the lists off the answer, may split the new ones by day,
 * drops every section that came out empty and launches the coroutine that draws the rest, headings
 * first. Each list goes to the extension right after it's read, so a section left with nothing in
 * it goes the way of Threads' own empty ones and leaves no heading behind.
 *
 * The coroutine looks for one kind by name itself, the pending replies, and that comparison is
 * where the entry's class and its name field are read off.
 *
 * Found by reading 460 (2026-12-21).
 */
@Suppress("unused")
val hideActivitySuggestionsPatch = patch(
    name = PATCH,
    description = "Takes accounts to follow and suggested threads out of your Activity list. Likes, replies, " +
        "follows and requests stay. Starts off. Turn it on in HushThreads settings > Feed.",
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideActivitySuggestions")
        // Everything is found and checked before the first change, so a refusal leaves Threads as it was.
        val lists = activityLists()
        val name = activityEntryName(lists.method)

        writeStub(
            ACTIVITY_SUGGESTIONS, "entryName", 2,
            """
                instance-of v0, p0, ${name.definingClass}
                if-eqz v0, :none
                check-cast p0, ${name.definingClass}
                iget-object v0, p0, $name
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        val method = mutableClassDefBy(lists.method.definingClass).findMutableMethodOf(lists.method)
        // Last read first, so the earlier ones keep their places.
        for (read in lists.reads.sortedDescending()) {
            val list = (lists.method.body()[read] as OneRegisterInstruction).registerA
            method.addInstructions(
                read + 1,
                """
                    invoke-static { v$list }, $ACTIVITY_ENTRIES
                    move-result-object v$list
                """,
            )
        }
        enableStatus("hideActivitySuggestions")
    }
}

/** The use case's method that builds Activity's sections, and where it reads the lists off the answer. */
internal class ActivityLists(val method: Method, val reads: List<Int>)

/**
 * [ActivityLists]: the use case's one static method handed the use case and the server's answer that
 * reads lists off the answer. The answer has [SECTIONS] of them. Nothing may jump in right behind a
 * read, or the list there would skip the extension.
 */
internal fun activityLists(): ActivityLists {
    val useCase = classDefByOrNull(ACTIVITY_USE_CASE) ?: throw PatchException("$PATCH: Threads carries no $ACTIVITY_USE_CASE")
    val lists = useCase.methods.map { ActivityLists(it, it.answerListReads()) }.filter { it.reads.isNotEmpty() }
        .singleOrPatchException("$PATCH: the method of $ACTIVITY_USE_CASE that reads the answer's lists")
    val body = lists.method.body()
    val fields = lists.reads.map { body[it].getReference<FieldReference>().toString() }.distinct()
    if (fields.size != SECTIONS) {
        throw PatchException("$PATCH: Activity's answer is read for ${fields.size} lists, not $SECTIONS: $fields")
    }
    val flow = ControlFlow.of(lists.method)
    for (read in lists.reads) {
        if (body.indices.any { from -> read + 1 in flow.normal[from] && from != read }) {
            throw PatchException("$PATCH: something in ${lists.method.definingClass}->${lists.method.name} jumps in behind its read of a list at $read")
        }
    }
    return lists
}

/** Where [this] reads a list off its second parameter's class, the server's answer. */
private fun Method.answerListReads(): List<Int> {
    if (!AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.size < 2 || parameterTypes[0].toString() != ACTIVITY_USE_CASE) {
        return emptyList()
    }
    val answer = parameterTypes[1].toString()
    return body().withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IGET_OBJECT &&
            instruction.getReference<FieldReference>()?.let { it.definingClass == answer && it.type == LIST } == true
    }.map { it.index }
}

/**
 * The String field naming an entry's kind. The coroutine [builder] makes holds
 * [PENDING_REPLY_ENTRY], reads the field right before it and compares the two right after.
 */
internal fun activityEntryName(builder: Method): FieldReference {
    val made = builder.body().filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { it.getReference<TypeReference>()?.type }.toSet()
    val drawer = classDefByStrings(PENDING_REPLY_ENTRY, StringComparisonType.EQUALS)
        .distinctBy { it.type }.filter { it.type in made }.flatMap { it.methods }
        .filter { method -> method.body().any { it.isPendingReplyName() } }
        .singleOrPatchException("$PATCH: the coroutine drawing Activity, one ${builder.name} makes that holds \"$PENDING_REPLY_ENTRY\"")
    val where = "${drawer.definingClass}->${drawer.name}"
    val body = drawer.body()
    val names = body.indices.filter { body[it].isPendingReplyName() }.map { at ->
        body.nameComparedAt(at) ?: throw PatchException("$PATCH: $where doesn't compare an entry's name with \"$PENDING_REPLY_ENTRY\"")
    }.distinctBy { it.toString() }
    val name = names.singleOrPatchException("$PATCH: the name field of an Activity entry in $where")
    val entry = classDefByOrNull(name.definingClass) ?: throw PatchException("$PATCH: Threads carries no ${name.definingClass}")
    val field = entry.fields.singleOrNull { it.name == name.name && it.type == STRING }
    if (!AccessFlags.PUBLIC.isSet(entry.accessFlags) || field == null || !AccessFlags.PUBLIC.isSet(field.accessFlags)) {
        throw PatchException("$PATCH: the extension can't read $name")
    }
    return name
}

private fun Instruction.isPendingReplyName() = getReference<StringReference>()?.string == PENDING_REPLY_ENTRY

/** The String field read right before the constant at [at], when the instruction after compares the two. */
private fun List<Instruction>.nameComparedAt(at: Int): FieldReference? {
    val read = getOrNull(at - 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT } ?: return null
    val field = read.getReference<FieldReference>()?.takeIf { it.type == STRING } ?: return null
    val equals = getOrNull(at + 1) as? FiveRegisterInstruction ?: return null
    if (equals.getReference<MethodReference>()?.toString() != STRING_EQUALS) return null
    val compared = setOf(equals.registerC, equals.registerD)
    val held = setOf((read as OneRegisterInstruction).registerA, (this[at] as OneRegisterInstruction).registerA)
    return field.takeIf { held.size == 2 && compared == held }
}

private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
