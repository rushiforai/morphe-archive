/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 460 (2026-12-21).
 */
package app.morphe.patches.threads.ads

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.download.TreeModel
import app.morphe.patches.threads.download.modelField
import app.morphe.patches.threads.download.postModel
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.extension.writeStub
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide AI-labeled posts"

/** The server's name for a post's AI label: its text, whether to show it, and the sheet behind it. */
internal const val AI_LABEL_FIELD = "ai_label_info"

/** The server's name for how a post was found to be made with AI, kept apart from the label. */
internal const val AI_DETECTION_FIELD = "gen_ai_detection_method"

/** The label's key for whether Threads shows its text. */
internal const val AI_LABEL_SHOWS = "should_read_attribution_label"

private const val STRING_TYPE = "Ljava/lang/String;"
private const val BOOLEAN_TYPE = "Ljava/lang/Boolean;"

/**
 * The reads from a post to what marks it as made with AI: the field of its data holding its [label],
 * the label's getters for whether it [shows] and for its [text], the field holding its [detection]
 * and that one's getter for the [method]'s name. The getters are all on interfaces.
 */
internal class AiLabelReads(
    val label: FieldReference,
    val shows: MethodReference,
    val text: MethodReference,
    val detection: FieldReference,
    val method: MethodReference,
)

/** Whether this writes a label of type [label] as JSON: static, a writer and the label in, nothing out, [AI_LABEL_SHOWS] loaded. */
internal fun Method.isAiLabelWriter(label: String): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" && parameterTypes.size == 2 &&
        parameterTypes.count { it.toString() == label } == 1 &&
        implementation?.instructions?.any { it.getReference<StringReference>()?.string == AI_LABEL_SHOWS } == true

/** How the writer gets to a Boolean's key: its getter, a null test, then the plain boolean. */
private val BOOLEAN_READ = listOf(
    Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT,
)

/** The no-argument getter this calls on a label of type [label], else null. */
private fun Instruction.labelGetter(label: String): MethodReference? =
    takeIf { it.opcode == Opcode.INVOKE_INTERFACE }?.getReference<MethodReference>()
        ?.takeIf { it.definingClass == label && it.parameterTypes.isEmpty() }

/** The interface [type], which [what] calls through. Anything else stops the patch naming [patch]. */
private fun requireInterface(patch: String, type: String, what: String): ClassDef =
    classDefByOrNull(type)?.takeIf { AccessFlags.INTERFACE.isSet(it.accessFlags) }
        ?: throw PatchException("$patch: $type, which $what calls through, isn't an interface in the app")

/**
 * [AiLabelReads], as Threads writes a post's label out as JSON. The writer goes through the label's
 * fields in the order of their names, each getter called right before its key, so the getter whose
 * answer is unwrapped right before [AI_LABEL_SHOWS] says whether the label shows, and the first one
 * of all answers its text ("attribution_label_text", ahead of the Boolean "can_edit_self_disclosure").
 * The text's key itself comes out of Redex's pool of shared strings in the ARMv7 build, so it's told
 * by its place. The post's detection is an object of its own holding one String.
 */
internal fun aiLabelReads(patch: String, post: TreeModel): AiLabelReads {
    val label = modelField(patch, post, AI_LABEL_FIELD)
    requireInterface(patch, label.type, "a post's AI label")
    val writer = classDefByStrings(AI_LABEL_SHOWS, StringComparisonType.EQUALS).flatMap { it.methods }
        .filter { it.isAiLabelWriter(label.type) }
        .distinctBy { "${it.definingClass}->${it.name}" }
        .singleOrPatchException("$patch: the writer of a post's AI label ${label.type} as JSON")
    val where = "${writer.definingClass}->${writer.name}"
    val body = writer.implementation!!.instructions.toList()
    val key = body.indexOfFirst { it.getReference<StringReference>()?.string == AI_LABEL_SHOWS }
    val shows = body.getOrNull(key - BOOLEAN_READ.size)?.labelGetter(label.type)?.takeIf {
        it.returnType == BOOLEAN_TYPE && body.subList(key - BOOLEAN_READ.size, key).map { read -> read.opcode } == BOOLEAN_READ
    } ?: throw PatchException("$patch: $where doesn't read a Boolean of the label's right before \"$AI_LABEL_SHOWS\"")
    val getters = body.mapNotNull { it.labelGetter(label.type) }
    val text = getters.first().takeIf { it.returnType == STRING_TYPE && getters.getOrNull(1)?.returnType == BOOLEAN_TYPE }
        ?: throw PatchException("$patch: $where doesn't start with the label's text and a Boolean: ${getters.take(2)}")
    val detection = modelField(patch, post, AI_DETECTION_FIELD)
    val method = requireInterface(patch, detection.type, "a post's AI detection").methods
        .filter { it.parameterTypes.isEmpty() && it.returnType == STRING_TYPE }
        .singleOrPatchException("$patch: the String of a post's AI detection ${detection.type}")
    return AiLabelReads(label, shows, text, detection, method)
}

/**
 * Writes the extension's reads of a post's AI label and AI detection into [FEED_ADS]. The label's
 * text is answered only when the server says to show it. Both answer null for anything that isn't a
 * post, and for a post without one.
 */
internal fun writeAiLabelReads(patch: String) {
    val post = postModel(patch)
    val reads = aiLabelReads(patch, post)
    writeStub(
        FEED_ADS, "aiLabelText", 3,
        """
            instance-of v0, p0, ${post.type}
            if-eqz v0, :none
            check-cast p0, ${post.type}
            ${post.read(reads.label, "v0", "p0")}
            if-eqz v0, :none
            invoke-interface { v0 }, ${reads.shows}
            move-result-object v1
            if-eqz v1, :none
            invoke-virtual { v1 }, Ljava/lang/Boolean;->booleanValue()Z
            move-result v1
            if-eqz v1, :none
            invoke-interface { v0 }, ${reads.text}
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
    writeStub(
        FEED_ADS, "aiDetectionMethod", 2,
        """
            instance-of v0, p0, ${post.type}
            if-eqz v0, :none
            check-cast p0, ${post.type}
            ${post.read(reads.detection, "v0", "p0")}
            if-eqz v0, :none
            invoke-interface { v0 }, ${reads.method}
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
}

/**
 * Takes the posts Threads marks as made with AI out of the feed.
 *
 * The server sends a post's AI label with the post: a text, and whether to show it above the post.
 * Apart from that it names how the post was found to be made with AI (its author said so, a tag in
 * the file, Meta's own watermark), which Threads turns into a label for some accounts. Each page goes
 * to the extension before the feed cache merges it (the boundary Hide ads uses), and an item whose
 * post carries a label that shows, or a method that means made with AI, doesn't come back. A repost
 * shows the post it reposts, label and all, so that post is asked about too, through the read Hide
 * reposts uses. Posts marked as only edited with AI stay unless Threads shows a label on them.
 */
@Suppress("unused")
val hideAiLabeledPostsPatch = patch(
    name = PATCH,
    description = "Takes posts marked as made with AI out of For you and Following, and reposts of them. It goes by " +
        "the AI label Threads puts on a post, so one nobody labeled still shows. Starts off. Turn it on in " +
        "HushThreads settings > Feed.",
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    dependsOn(feedPageFilterPatch)
    dependsOn(repostedPostPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideAiLabeledPosts")
        writeAiLabelReads(PATCH)
        enableStatus("hideAiLabeledPosts")
    }
}
