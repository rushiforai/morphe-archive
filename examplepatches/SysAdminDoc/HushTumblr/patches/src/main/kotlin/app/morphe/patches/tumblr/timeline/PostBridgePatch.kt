/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.moshiGetter
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.ui.IMAGE_BLOCK
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

// Shared by every post patch, so its messages name the bridge rather than one of them.
private const val PATCH = "Post bridge"

/** Tumblr's post, the trail entry of a reblog and a text block. Model classes, so R8 keeps their names. */
internal const val POST = "Lcom/tumblr/rumblr/model/post/Post;"
internal const val POST_STATE = "Lcom/tumblr/rumblr/model/post/PostState;"
internal const val POST_REPLY_PREVIEW = "Lcom/tumblr/rumblr/model/post/PostReplyPreview;"
internal const val REBLOG_TRAIL = "Lcom/tumblr/rumblr/model/post/ReblogTrail;"
internal const val TEXT_BLOCK = "Lcom/tumblr/rumblr/model/post/blocks/TextBlock;"
internal const val POST_HEADER_CONTEXT = "Lcom/tumblr/rumblr/model/post/PostHeaderContext;"
/** What of your own filters a post matched, the note behind "This post contains filtered content". */
internal const val FILTERED = "Lcom/tumblr/rumblr/model/post/asset/Filtered;"

/** The extension's interfaces the bridge makes them implement. */
internal const val HUSH_POST = "$EXTENSION_PACKAGE/timeline/HushPost;"
internal const val HUSH_POST_STATE = "$EXTENSION_PACKAGE/timeline/HushPostState;"
internal const val HUSH_TRAIL = "$EXTENSION_PACKAGE/timeline/HushTrail;"
internal const val HUSH_TEXT = "$EXTENSION_PACKAGE/timeline/HushText;"
internal const val HUSH_PAID_POST = "$EXTENSION_PACKAGE/timeline/HushPaidPost;"
internal const val HUSH_FILTERED_POST = "$EXTENSION_PACKAGE/timeline/HushFilteredPost;"
internal const val HUSH_FILTERED = "$EXTENSION_PACKAGE/timeline/HushFiltered;"
internal const val HUSH_LIKED_POST = "$EXTENSION_PACKAGE/timeline/HushLikedPost;"
internal const val HUSH_POST_IDS = "$EXTENSION_PACKAGE/timeline/HushPostIds;"
internal const val HUSH_PHOTO_BLOCK = "$EXTENSION_PACKAGE/ui/HushPhotoBlock;"
internal const val HUSH_PHOTO_FILE = "$EXTENSION_PACKAGE/ui/HushPhotoFile;"
internal const val MEDIA_ITEM = "Lcom/tumblr/rumblr/model/post/blocks/MediaItem;"
internal const val HUSH_COMMUNITY_POST = "$EXTENSION_PACKAGE/timeline/HushCommunityPost;"
internal const val HUSH_COMMUNITY_INFO = "$EXTENSION_PACKAGE/timeline/HushCommunityInfo;"
internal const val HUSH_REBLOG_SOURCE = "$EXTENSION_PACKAGE/timeline/HushReblogSource;"
internal const val HUSH_ACCOUNT_BLOG = "$EXTENSION_PACKAGE/timeline/HushAccountBlog;"
internal const val HUSH_ACCOUNT_BLOGS = "$EXTENSION_PACKAGE/timeline/HushAccountBlogs;"
internal const val HUSH_LAYOUT = "$EXTENSION_PACKAGE/timeline/HushLayout;"

/** A blog as a post or an account names it, and the signed-in account Tumblr builds from user/info. */
internal const val SHORT_BLOG_INFO = "Lcom/tumblr/rumblr/model/blog/ShortBlogInfo;"
internal const val SHORT_COMMUNITY_INFO = "Lcom/tumblr/rumblr/communities/ShortCommunityInfo;"
internal const val ACCOUNT_USER_INFO_MODEL = "Lcom/tumblr/UserInfo;"
private const val USER_INFO_RESPONSE = "Lcom/tumblr/rumblr/response/UserInfoResponse;"
private const val USER_INFO_BLOGS = "Lcom/tumblr/rumblr/model/UserInfo;->getBlogs()Ljava/util/List;"
/** UserInfo's private final list of the account's blogs, filled from a fresh user/info response. */
private const val ACCOUNT_BLOGS_FIELD = "l"

private const val LIST = "Ljava/util/List;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"

/** Methods every class has. A getter that turns out to be one of them is a wrong match. */
private val OBJECT_METHODS = setOf("hashCode", "equals", "toString", "getClass")

/**
 * One interface method: its name, the JSON key its getter is written under, and what it returns.
 * The getter itself returns [nativeType], which is [returnType] unless the interface hands back
 * one of Tumblr's own models as an object.
 */
internal class BridgeGetter(val name: String, val key: String, val returnType: String, val nativeType: String = returnType)

/** A model class and the extension interface the bridge adds to it. */
internal class ModelBridge(val model: String, val bridge: String, val getters: List<BridgeGetter>) {
    /** Moshi's generated adapter, which Moshi finds by this name, so R8 keeps it. */
    val adapter: String get() = model.removeSuffix(";") + "JsonAdapter;"
}

internal val POST_BRIDGES = listOf(
    ModelBridge(
        POST, HUSH_POST,
        listOf(
            BridgeGetter("hushContent", "content", LIST),
            BridgeGetter("hushTrail", "trail", LIST),
            BridgeGetter("hushTags", "tags", LIST),
            BridgeGetter("hushSummary", "summary", STRING),
            BridgeGetter("hushRebloggedFrom", "reblogged_from_id", STRING),
            BridgeGetter("hushBlogName", "blog_name", STRING),
        ),
    ),
    ModelBridge(REBLOG_TRAIL, HUSH_TRAIL, listOf(BridgeGetter("hushContent", "content", LIST))),
    ModelBridge(TEXT_BLOCK, HUSH_TEXT, listOf(BridgeGetter("hushText", "text", STRING))),
)

/** The post's state enum and blog-Comments-tab reply preview, so feed post filters leave drafts, queued posts, submissions and blog Comments tab items alone. */
internal val POST_STATE_BRIDGE = ModelBridge(
    POST, HUSH_POST_STATE,
    listOf(
        BridgeGetter("hushState", "state", OBJECT, POST_STATE),
        BridgeGetter("hushReplyPreview", "reply_preview", OBJECT, POST_REPLY_PREVIEW),
    ),
)

internal val PAID_POST_BRIDGE = ModelBridge(
    POST, HUSH_PAID_POST,
    listOf(
        BridgeGetter("hushHeaderIcon", "header_context", STRING),
        BridgeGetter("hushFollowed", "followed", "Z"),
        BridgeGetter("hushCanEdit", "can_edit", "Z"),
        BridgeGetter("hushPaidContextKnown", "", "Z"),
    ),
)

/** Post's note on what of your filters it matched, and that note's two lists. */
internal val FILTERED_POST_BRIDGES = listOf(
    ModelBridge(POST, HUSH_FILTERED_POST, listOf(BridgeGetter("hushFiltered", "filtered", OBJECT, FILTERED))),
    ModelBridge(
        FILTERED, HUSH_FILTERED,
        listOf(BridgeGetter("hushFilteredTags", "tags", LIST), BridgeGetter("hushFilteredContent", "content", LIST)),
    ),
)

/** Post's liked state as Tumblr sent it, the like button's first state. */
internal val LIKED_POST_BRIDGE = ModelBridge(POST, HUSH_LIKED_POST, listOf(BridgeGetter("hushLiked", "liked", "Z")))

/** The post's own id and the ids of the posts a reblog came through, how a feed tells two reblogs of one post. */
internal val POST_ID_BRIDGE = ModelBridge(
    POST, HUSH_POST_IDS,
    listOf(
        BridgeGetter("hushPostId", "id", STRING),
        BridgeGetter("hushReblogRootId", "reblogged_root_id", STRING),
        BridgeGetter("hushReblogParentId", "reblogged_from_id", STRING),
    ),
)

/** A photo's sizes, largest first, and each size's address, for saving every photo in a post. */
internal val PHOTO_BRIDGES = listOf(
    ModelBridge(IMAGE_BLOCK, HUSH_PHOTO_BLOCK, listOf(BridgeGetter("hushPhotoSizes", "media", LIST))),
    ModelBridge(MEDIA_ITEM, HUSH_PHOTO_FILE, listOf(BridgeGetter("hushPhotoUrl", "url", STRING))),
)

/** The community a post was shared to, which a post outside any community doesn't have. */
internal val COMMUNITY_POST_BRIDGE = ModelBridge(
    POST, HUSH_COMMUNITY_POST,
    listOf(BridgeGetter("hushCommunity", "community", OBJECT, SHORT_COMMUNITY_INFO)),
)

/** Whether the signed-in account is a member of a post's community, as Tumblr sent it. */
internal val COMMUNITY_INFO_BRIDGE = ModelBridge(
    SHORT_COMMUNITY_INFO, HUSH_COMMUNITY_INFO,
    listOf(BridgeGetter("hushCommunityMember", "is_member", "Z")),
)

/** The blogs a post was reblogged from and first made on, and a blog's name, as Tumblr sent them. */
internal val REBLOG_SOURCE_BRIDGES = listOf(
    ModelBridge(
        POST, HUSH_REBLOG_SOURCE,
        listOf(
            BridgeGetter("hushRebloggedFromName", "reblogged_from_name", STRING),
            BridgeGetter("hushRebloggedRootName", "reblogged_root_name", STRING),
        ),
    ),
    ModelBridge(SHORT_BLOG_INFO, HUSH_ACCOUNT_BLOG, listOf(BridgeGetter("hushAccountBlogName", "name", STRING))),
)

/** How a post and each entry of its reblog trail lay their blocks out, an answered ask's layout among them. */
internal val ASK_LAYOUT_BRIDGES = listOf(
    ModelBridge(POST, HUSH_LAYOUT, listOf(BridgeGetter("hushLayout", "layout", LIST))),
    ModelBridge(REBLOG_TRAIL, HUSH_LAYOUT, listOf(BridgeGetter("hushLayout", "layout", LIST))),
)

/** A bridge found in this build: each interface method with the getter it calls, `Lclass;->name()type`. */
internal class ResolvedBridge(val bridge: ModelBridge, val calls: Map<BridgeGetter, String>)

/**
 * Makes Tumblr's `Post`, `ReblogTrail` and `TextBlock` implement the extension's `HushPost`,
 * `HushTrail` and `HushText`, each added method calling the model's own getter, so the post rules
 * in `PostRules` can read a post's blocks, trail, tags, summary and where it was reblogged from.
 * It has no switch or name of its own: each post patch depends on it.
 *
 * The getters' names change with every build, so each is read from the model's Moshi adapter,
 * whose `toJson` writes every field the same way: `const-string` with the key, then the getter's
 * call on the model. Found by reading Tumblr 46.5.0.109 (2026-10-11): Post's content is `K()`,
 * trail `B0()`, tags `j1()`, summary `f1()` and reblogged_from_id `G0()`; ReblogTrail's content is
 * `e()`; TextBlock's text is `q()`.
 */
internal val postBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        // Every getter is found before the first class changes, so a refusal leaves the APK as it was.
        val resolved = resolvePostBridges()
        resolved.forEach { addBridge(it) }
    }
}

/**
 * Makes Tumblr's `Post` implement the extension's `HushPostState`, so every feed post filter
 * (including Hide filtered posts, Hide Featured posts and Mute posts locally when installed
 * without the full post bridge) leaves drafts, queued posts, inbox submissions, processing videos
 * and posts under review alone.
 */
internal val postStateBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        resolveBridges(listOf(POST_STATE_BRIDGE)).forEach { addBridge(it) }
    }
}

/**
 * Hide ads reads the server's structured header icon without inspecting its localized label.
 * The post's followed and can_edit fields protect followed-blog and own-blog Blaze posts. The
 * generic is_blazed flag says nothing about placement and is deliberately not bridged.
 */
internal val paidPostBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch, postJsonPresencePatch)

    execute {
        requireBridgeInterface(PAID_POST_BRIDGE)
        val direct = PAID_POST_BRIDGE.getters.filter { it.name in setOf("hushFollowed", "hushCanEdit") }
            .associateWith { resolveGetter(POST, it) }
        val header = resolveGetter(POST, BridgeGetter("hushHeaderIcon", "header_context", POST_HEADER_CONTEXT))
        val icon = resolveGetter(POST_HEADER_CONTEXT, BridgeGetter("hushHeaderIcon", "icon", STRING))
        addBridge(ResolvedBridge(PAID_POST_BRIDGE, direct))
        mutableClassDefBy(POST).methods.add(ImmutableMethod(
            POST, "hushPaidContextKnown", emptyList(), "Z", AccessFlags.PUBLIC.value,
            null, null, MutableMethodImplementation(2),
        ).toMutable().apply { addInstructions(0, """
            iget-boolean v0, p0, $POST_PAID_KNOWN
            return v0
        """) })
        mutableClassDefBy(POST).methods.add(
            ImmutableMethod(
                POST, "hushHeaderIcon", emptyList(), STRING, AccessFlags.PUBLIC.value,
                null, null, MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-virtual { p0 }, $header
                        move-result-object v0
                        if-eqz v0, :absent
                        invoke-virtual { v0 }, $icon
                        move-result-object v0
                        return-object v0
                        :absent
                        const/4 v0, 0x0
                        return-object v0
                    """,
                )
            },
        )
    }
}

/**
 * Makes Tumblr's `Post` implement the extension's `HushFilteredPost` and its `Filtered` note
 * `HushFiltered`, so Hide filtered posts can tell which posts Tumblr would cover for your
 * filtered tags and words. Found by reading Tumblr 46.8.1.100 (2026-10-23): Post's filtered is
 * `c0()`, and Filtered's tags are `b()` and its content `a()`.
 */
internal val filteredPostBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        resolveBridges(FILTERED_POST_BRIDGES).forEach { addBridge(it) }
    }
}

/**
 * Makes Tumblr's `Post` implement the extension's `HushLikedPost`, so Hide liked posts can tell
 * which posts the signed-in account had liked when the page came. Found by reading Tumblr
 * 47.0.0.108 (2026-11-06). In 47.4.1.100 Post's liked is `C1()`.
 */
internal val likedPostBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        resolveBridges(listOf(LIKED_POST_BRIDGE)).forEach { addBridge(it) }
    }
}

/**
 * Makes Tumblr's `Post` implement the extension's `HushPostIds`, so Hide repeated reblogs can tell
 * which post a reblog goes back to. Found by reading Tumblr 47.7.0.108 (2026-12-25), where
 * reblogged_root_id is `N0()` and reblogged_from_id is `I0()`.
 */
internal val postIdBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        resolveBridges(listOf(POST_ID_BRIDGE)).forEach { addBridge(it) }
    }
}

/**
 * Makes Tumblr's `Post` and `ReblogTrail` implement the extension's `HushLayout`, so Hide asks can
 * tell an answered ask, or a reblog of one, by the ask part in its layout. Found by reading Tumblr
 * 47.7.0.108 (2026-12-28), where Post's layout is `K()` and ReblogTrail's `b()`.
 */
internal val askLayoutBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        resolveBridges(ASK_LAYOUT_BRIDGES).forEach { addBridge(it) }
    }
}

/**
 * Makes Tumblr's photo block and its sizes implement the extension's `HushPhotoBlock` and
 * `HushPhotoFile`, so Download all photos can read a post's photos. Found by reading Tumblr
 * 47.7.0.108 (2026-12-25).
 */
internal val photoBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        resolveBridges(PHOTO_BRIDGES).forEach { addBridge(it) }
    }
}

/**
 * Makes Tumblr's `Post` implement the extension's `HushCommunityPost`, so Keep reblogs in
 * communities can tell a reblog shared to a community from one on somebody's blog. Found by reading
 * Tumblr 47.0.0.108 (2026-11-18). In 47.4.1.100 Post's community is `Y0()`.
 */
internal val communityPostBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        resolveBridges(listOf(COMMUNITY_POST_BRIDGE)).forEach { addBridge(it) }
    }
}

/**
 * Makes Tumblr's `ShortCommunityInfo`, the community a post was shared to, implement the
 * extension's `HushCommunityInfo`, so the community post switches can tell a community the
 * account joined from one it didn't. It's the server's is_member, the flag Tumblr's own post
 * header (offering Join) and community footer read. Found by reading Tumblr 47.4.1.100
 * (2026-12-05), where it's `i()`.
 */
internal val communityMemberBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch, communityPostBridgePatch)

    execute {
        resolveBridges(listOf(COMMUNITY_INFO_BRIDGE)).forEach { addBridge(it) }
    }
}

/**
 * Makes Tumblr's `Post` implement the extension's `HushReblogSource`, `ShortBlogInfo`
 * `HushAccountBlog` and `UserInfo` `HushAccountBlogs`, so Hide reblogs of your posts can tell a
 * reblog of one of the signed-in account's posts. The account's blogs are UserInfo's private final
 * list, which its constructor from a fresh user/info response fills from `getBlogs()` and nothing
 * else writes, read as stored. Found by reading Tumblr 47.0.0.108 (2026-11-13). In 47.4.1.100
 * Post's reblogged_from_name is `K0()` and reblogged_root_name `O0()`, ShortBlogInfo's name `j()`,
 * and UserInfo's blogs `l`.
 */
internal val reblogSourceBridgePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        // Every piece is found before the first class changes, so a refusal leaves the APK as it was.
        val resolved = resolveBridges(REBLOG_SOURCE_BRIDGES)
        requireAccountBlogs()
        resolved.forEach { addBridge(it) }
        mutableClassDefBy(ACCOUNT_USER_INFO_MODEL).apply {
            interfaces.add(HUSH_ACCOUNT_BLOGS)
            methods.add(
                ImmutableMethod(
                    ACCOUNT_USER_INFO_MODEL, "hushAccountBlogs", emptyList(), LIST, AccessFlags.PUBLIC.value,
                    null, null, MutableMethodImplementation(2),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            iget-object v0, p0, $ACCOUNT_USER_INFO_MODEL->$ACCOUNT_BLOGS_FIELD:$LIST
                            return-object v0
                        """,
                    )
                },
            )
        }
    }
}

/**
 * Throws unless the extension declares `HushAccountBlogs` and UserInfo's blog list is still the
 * private final field its user/info constructor fills straight from `getBlogs()`.
 */
private fun BytecodePatchContext.requireAccountBlogs() {
    val face = classDefByOrNull(HUSH_ACCOUNT_BLOGS)
    val declares = face != null && AccessFlags.INTERFACE.isSet(face.accessFlags) && face.methods.count() == 1 &&
        face.methods.single().let {
            it.name == "hushAccountBlogs" && it.parameterTypes.isEmpty() && it.returnType == LIST && AccessFlags.ABSTRACT.isSet(it.accessFlags)
        }
    if (!declares) throw PatchException("$PATCH: the extension has no $HUSH_ACCOUNT_BLOGS declaring hushAccountBlogs")
    val user = classDefByOrNull(ACCOUNT_USER_INFO_MODEL) ?: throw PatchException("$PATCH: Tumblr's $ACCOUNT_USER_INFO_MODEL wasn't found")
    if (HUSH_ACCOUNT_BLOGS in user.interfaces || user.methods.any { it.name == "hushAccountBlogs" }) {
        throw PatchException("$PATCH: $ACCOUNT_USER_INFO_MODEL already has hushAccountBlogs")
    }
    val held = user.fields.singleOrNull { it.name == ACCOUNT_BLOGS_FIELD && it.type == LIST }
    if (held == null || !AccessFlags.PRIVATE.isSet(held.accessFlags) || !AccessFlags.FINAL.isSet(held.accessFlags) ||
        AccessFlags.STATIC.isSet(held.accessFlags)
    ) {
        throw PatchException("$PATCH: $ACCOUNT_USER_INFO_MODEL->$ACCOUNT_BLOGS_FIELD isn't a private final list")
    }
    val field = "$ACCOUNT_USER_INFO_MODEL->$ACCOUNT_BLOGS_FIELD:$LIST"
    val writers = user.methods.filter { method -> method.instructionList().any { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.toString() == field } }
    val fresh = writers.singleOrNull()
    val body = fresh?.instructionList().orEmpty()
    val read = body.indexOfFirst { it.methodRef()?.toString() == USER_INFO_BLOGS }
    val filled = fresh != null && fresh.name == "<init>" && fresh.parameterTypes.map { it.toString() } == listOf(USER_INFO_RESPONSE) &&
        read >= 0 && body.count { it.methodRef()?.toString() == USER_INFO_BLOGS } == 1 &&
        body.getOrNull(read + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
        body.getOrNull(read + 2)?.let { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.toString() == field } == true &&
        body.count { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.toString() == field } == 1
    if (!filled) throw PatchException("$PATCH: $field no longer comes from a fresh user/info response alone")
}

/** Each of [POST_BRIDGES] resolved, throwing for the first model, adapter or getter this build lacks. */
internal fun BytecodePatchContext.resolvePostBridges(): List<ResolvedBridge> = resolveBridges(POST_BRIDGES)

/** Each of [bridges] resolved before any class changes, throwing for the first piece this build lacks. */
internal fun BytecodePatchContext.resolveBridges(bridges: List<ModelBridge>): List<ResolvedBridge> = bridges.map { bridge ->
    requireBridgeInterface(bridge)
    ResolvedBridge(bridge, bridge.getters.associateWith { resolveGetter(bridge.model, it) })
}

/** A model's public getter, located by the JSON key in its generated adapter. */
private fun BytecodePatchContext.resolveGetter(type: String, getter: BridgeGetter): String {
    val model = classDefByOrNull(type) ?: throw PatchException("$PATCH: Tumblr's $type wasn't found")
    if (model.methods.any { it.name == getter.name && it.parameterTypes.isEmpty() }) {
        throw PatchException("$PATCH: $type already has a method named ${getter.name}")
    }
    val call = moshiGetter(PATCH, type, getter.key, getter.nativeType)
    val declared = model.methods.any {
        it.name == call.name && it.parameterTypes.isEmpty() && it.returnType == getter.nativeType && !it.isStatic() &&
            AccessFlags.PUBLIC.isSet(it.accessFlags)
    }
    if (call.name in OBJECT_METHODS || !declared) {
        throw PatchException("$PATCH: $type->${call.name} isn't a public getter of ${getter.nativeType}")
    }
    return "$type->${call.name}()${getter.nativeType}"
}

/** Throws unless the extension has [bridge]'s interface declaring exactly its getters. */
private fun BytecodePatchContext.requireBridgeInterface(bridge: ModelBridge) {
    val type = classDefByOrNull(bridge.bridge)
    val declares = type != null && AccessFlags.INTERFACE.isSet(type.accessFlags) &&
        type.methods.count { AccessFlags.ABSTRACT.isSet(it.accessFlags) } == bridge.getters.size &&
        bridge.getters.all { getter ->
            type.methods.any { it.name == getter.name && it.parameterTypes.isEmpty() && it.returnType == getter.returnType }
        }
    if (!declares) {
        throw PatchException("$PATCH: the extension has no ${bridge.bridge} declaring ${bridge.getters.joinToString { it.name }}")
    }
}

/** Adds [resolved]'s interface to its model, and one method per getter that calls it. */
internal fun BytecodePatchContext.addBridge(resolved: ResolvedBridge) {
    val bridge = resolved.bridge
    val model = mutableClassDefBy(bridge.model)
    if (bridge.bridge !in model.interfaces) model.interfaces.add(bridge.bridge)
    resolved.calls.forEach { (getter, call) ->
        val objectResult = getter.returnType.startsWith("L") || getter.returnType.startsWith("[")
        val move = if (objectResult) "move-result-object" else "move-result"
        val result = if (objectResult) "return-object" else "return"
        model.methods.add(
            ImmutableMethod(
                bridge.model, getter.name, emptyList(), getter.returnType, AccessFlags.PUBLIC.value,
                null, null, MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-virtual { p0 }, $call
                        $move v0
                        $result v0
                    """,
                )
            },
        )
    }
}
