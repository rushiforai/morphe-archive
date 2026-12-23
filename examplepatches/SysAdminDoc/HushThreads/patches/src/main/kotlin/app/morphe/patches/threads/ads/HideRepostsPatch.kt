/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 450, 449 and 448 (2026-10-06), again on 458 (2026-12-12), and checked on 459
 * (2026-12-18).
 */
package app.morphe.patches.threads.ads

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.comments.TEXT_POST_INFO_FIELD
import app.morphe.patches.threads.download.TreeModel
import app.morphe.patches.threads.download.modelField
import app.morphe.patches.threads.download.postModel
import app.morphe.patches.threads.download.userModel
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.extension.writeStub
import app.morphe.patches.threads.misc.settings.settingsPatch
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

private const val PATCH = "Hide reposts"

// The shared read fails for whichever of its patches was selected, so its messages name both.
private const val REPOSTED_POST_READ = "Reposted posts (Hide reposts, Hide AI-labeled posts)"

/** The key a post's reposted post goes under, in the server's data and in the view state JSON. */
internal const val REPOSTED_POST = "reposted_post"

/** The key the share info goes under, inside the post's Threads info. */
internal const val SHARE_INFO = "share_info"

private const val JSON_OBJECT = "Lorg/json/JSONObject;"

/**
 * The reads from a post to the post it reposts: the field of the post's data holding its Threads
 * info, that info's getter for its share info, and the share info's getter for the reposted post.
 * Both getters are on interfaces, and the stubs call them with `invoke-interface`.
 */
internal class RepostReads(val info: FieldReference, val shareInfo: MethodReference, val repostedPost: MethodReference)

/**
 * Whether this is the post's view state as JSON: a post and a flag in, a JSONObject out, and the keys
 * for the reposted post and the share info loaded. The third key, "text_post_app_info", comes out of
 * Redex's pool of shared strings since 460, so it isn't asked for here. [repostReads] checks the read
 * of the Threads info itself.
 */
internal fun Method.isViewStateJson(post: String): Boolean {
    if (returnType != JSON_OBJECT || parameterTypes.map { it.toString() } != listOf(post, "Z")) return false
    val strings = implementation?.instructions?.mapNotNull { it.getReference<StringReference>()?.string }?.toSet()
        ?: return false
    return strings.containsAll(listOf(REPOSTED_POST, SHARE_INFO))
}

/**
 * The post's view state as JSON: its id, then, for a quote or a repost, the quoted or reposted post
 * under `text_post_app_info.share_info`. It reads the whole way Threads keeps a repost: the post's
 * Threads info off its data, that info's share info and the share info's reposted post, the last two
 * through getters whose names change with every build. No other method of that shape loads the
 * reposted post's key and the share info's together, and exactly one has to.
 */
internal fun viewStateJson(patch: String, post: TreeModel): Method =
    classDefByStrings(REPOSTED_POST, StringComparisonType.EQUALS).flatMap { it.methods }
        .filter { it.isViewStateJson(post.type) }
        .distinctBy { "${it.definingClass}->${it.name}" }
        .singleOrPatchException("$patch: the post's view state JSON, ${post.type} to $JSON_OBJECT")

/**
 * [RepostReads], as the view state JSON reads them: the share info's getter for the post it puts
 * under "reposted_post" (called, its answer tested for null, then the key), the Threads info's one
 * getter answering that share info, and the field of the post's data it calls that getter on, which
 * has to be the one the post's model hands out for "text_post_app_info". Anything else stops the
 * patch naming [patch].
 */
internal fun repostReads(patch: String, post: TreeModel): RepostReads {
    val json = viewStateJson(patch, post)
    val body = json.implementation!!.instructions.toList()
    val where = "${json.definingClass}->${json.name}"
    val keys = body.indices.filter { body[it].getReference<StringReference>()?.string == REPOSTED_POST }
    val key = keys.singleOrNull()
        ?: throw PatchException("$patch: expected one \"$REPOSTED_POST\" in $where, found ${keys.size}")
    val repost = body.getOrNull(key - 3)?.noArgumentInterfaceCall(post.type)
    val result = body.getOrNull(key - 2)
    val test = body.getOrNull(key - 1)
    if (repost == null || result?.opcode != Opcode.MOVE_RESULT_OBJECT || test?.opcode != Opcode.IF_EQZ ||
        (test as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA
    ) {
        throw PatchException("$patch: the post $where puts under \"$REPOSTED_POST\" isn't read by its own getter and tested first")
    }
    val shareInfo = body.mapNotNull { it.noArgumentInterfaceCall(repost.definingClass) }.distinctBy { it.toString() }
        .singleOrNull() ?: throw PatchException("$patch: expected one getter in $where answering the share info ${repost.definingClass}")
    val info = modelField(patch, post, TEXT_POST_INFO_FIELD, shareInfo.definingClass)
    if (body.none { it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.toString() == info.toString() }) {
        throw PatchException("$patch: $where doesn't read the post's Threads info $info")
    }
    for (type in listOf(shareInfo.definingClass, repost.definingClass)) {
        val classDef = classDefByOrNull(type)
        if (classDef == null || !AccessFlags.INTERFACE.isSet(classDef.accessFlags)) {
            throw PatchException("$patch: $type, which $where calls through, isn't an interface in the app")
        }
    }
    return RepostReads(info, shareInfo, repost)
}

/** The method this calls when it's a no-argument `invoke-interface` answering [returns], else null. */
private fun Instruction.noArgumentInterfaceCall(returns: String): MethodReference? {
    if (opcode != Opcode.INVOKE_INTERFACE || (this as FiveRegisterInstruction).registerCount != 1) return null
    return getReference<MethodReference>()?.takeIf { it.parameterTypes.isEmpty() && it.returnType == returns }
}

/**
 * Writes {@code FeedAds.repostedPost(Object)} once for each patch that asks what a post reposts (Hide
 * reposts, Hide AI-labeled posts, Filter feed posts), so any one on its own still wires the read. It answers null for
 * anything that isn't a post, and for a post that reposts nothing.
 */
internal val repostedPostPatch = patch {
    dependsOn(threadsExtensionPatch)
    execute { writeRepostedPostRead(REPOSTED_POST_READ) }
}

private fun writeRepostedPostRead(patch: String) {
    val post = postModel(patch)
    val reads = repostReads(patch, post)
    writeStub(
        FEED_ADS, "repostedPost", 2,
        """
            instance-of v0, p0, ${post.type}
            if-eqz v0, :none
            check-cast p0, ${post.type}
            ${post.read(reads.info, "v0", "p0")}
            if-eqz v0, :none
            invoke-interface { v0 }, ${reads.shareInfo}
            move-result-object v0
            if-eqz v0, :none
            invoke-interface { v0 }, ${reads.repostedPost}
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
}

/**
 * Writes the extension's read of a post's author's username into [FEED_ADS]. It answers null for
 * anything that isn't a post, and for a post without an author.
 */
private fun writePostAuthorRead(patch: String) {
    val post = postModel(patch)
    val user = userModel(patch)
    val author = modelField(patch, post, "user", user.type)
    val username = modelField(patch, user, "username", "Ljava/lang/String;")
    writeStub(
        FEED_ADS, "postAuthor", 2,
        """
            instance-of v0, p0, ${post.type}
            if-eqz v0, :none
            check-cast p0, ${post.type}
            ${post.read(author, "v0", "p0")}
            if-eqz v0, :none
            ${user.read(username, "v0")}
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
}

/**
 * Takes reposts out of the feed, every one or only those of accounts the person lists.
 *
 * A repost reaches the feed as a post by the person who reposted it, holding the original under its
 * Threads info's share info, and Threads draws the original under a "reposted" line naming the
 * post's own author. Each page goes to the extension before the feed cache merges it (the boundary
 * Hide ads uses), and an item whose post holds a reposted post doesn't come back. With accounts
 * listed, only a repost whose own author is one of them goes. Ordinary posts, quotes and replies
 * stay, in their order.
 *
 * The extension's stubs read the post's reposted post with the getters the view state JSON uses,
 * since each has a new name in every build, and the post's author's username the way Sanitize
 * sharing links reads it.
 */
@Suppress("unused")
val hideRepostsPatch = patch(
    name = PATCH,
    description = "Takes reposts out of For you and Following, every one of them or only the ones by accounts you " +
        "list. Original posts, quotes and replies stay, in the order Threads had them. Starts off. Turn it on, and " +
        "add any accounts, in HushThreads settings > Feed.",
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    dependsOn(feedPageFilterPatch)
    dependsOn(repostedPostPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideReposts")
        writePostAuthorRead(PATCH)
        enableStatus("hideReposts")
    }
}
