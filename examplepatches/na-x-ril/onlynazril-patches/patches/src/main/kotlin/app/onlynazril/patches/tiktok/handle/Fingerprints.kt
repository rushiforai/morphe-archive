package app.onlynazril.patches.tiktok.handle

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Anchors for the handle, region and post-time patch.
 *
 * The models and the components this patch writes through are real-named ByteDance classes, so
 * those hold across builds. Everything obfuscated around them (the binder's state type, the comment
 * cell's date writer, the poll row's date writer, the mention insert) is matched by shape: a
 * signature, or the pair of calls its body makes. Obfuscated names from older builds appear in the
 * notes only as evidence that the shape survived a rename.
 */

/** The displayed name of a user, the one field every surface reads. */
internal val UserGetNicknameFingerprint = Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/profile/model/User;",
    name = "getNickname",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

/**
 * The feed bind: `paramSync2StateAccept(state, VideoItemParams)` on the base view model.
 *
 * `VideoAuthorInfoVM` inherits from `FeedBaseViewModel`, so the base carries the real bind entry and
 * hooking it covers every feed assem. The state type renames with every build (`X.08Ee` on 47.7.1,
 * `X.04rr` on 47.9.1), so it is matched as any reference type; the real-named `VideoItemParams`
 * parameter is what pins the overload.
 */
internal val VideoAuthorInfoVMBinderFingerprint = Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/feed/assem/base/FeedBaseViewModel;",
    name = "paramSync2StateAccept",
    returnType = "L",
    parameters = listOf("L", "Lcom/ss/android/ugc/aweme/feed/model/VideoItemParams;"),
    custom = { method, _ -> method.implementation != null },
)

/** The video's country code. */
internal val AwemeGetRegionFingerprint = Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;",
    name = "getRegion",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

/**
 * The author-info component's view creation: the root view of the header.
 *
 * Its own text setter (`rs`) is not the write path: the smali shows no call to it from inside the
 * class, and the post-time view is reached by id (`tv_post_time`). So the view is taken here, once
 * per component, and each bind re-applies to it.
 */
internal val AuthorInfoViewFingerprint = Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/feed/assem/videoauthorinfo/VideoAuthorInfoRelationAssem;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
)

/**
 * The header's per-item renderer: the `(Aweme) -> V` method that calls another one.
 *
 * Three methods in the class take an Aweme and return void (`cs`, `ts`, `ys` on 47.0.3). Only this
 * one calls another `(Aweme) -> V` method on itself, so the call it makes is the anchor, not its
 * obfuscated name.
 *
 * This is where the item is taken from: reading "the component's current item" returns the
 * neighbouring video once the feed starts prefetching, which is what made the For You feed show
 * another video's region and age while search and DM (no prefetch) looked right.
 */
internal val AuthorInfoItemFingerprint = Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/feed/assem/videoauthorinfo/VideoAuthorInfoRelationAssem;",
    returnType = "V",
    parameters = listOf(ITEM),
    filters = listOf(
        methodCall(
            definingClass = "this",
            returnType = "V",
            parameters = listOf(ITEM),
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)

/**
 * The comment list's per-item bind: the method that fills a comment's time.
 *
 * The cell is `BaseCommentCell`, reached as `CommentSecondaryItemCell#onBindItemView ->
 * BaseCommentCell#W6`, with the name built in `R5` and the time written here. A device log named
 * this chain, and also showed the region never moving while the hook pointed at the
 * `now.interaction` cell, which this list does not use.
 *
 * Matched on the calls and not on the method's name: the method is obfuscated (`G8` on 47.0.3) and
 * writes the time twice, in two branches.
 */
internal val CommentListDateFingerprint = Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/commentv2/commentlist/powercell/BaseCommentCell;",
    returnType = "V",
    custom = { method, _ ->
        val references = method.implementation?.instructions?.mapNotNull {
            it.getReference<MethodReference>()
        } ?: emptyList()
        references.any { it.definingClass == COMMENT_MODEL && it.name == "getCreateTime" } &&
            references.any { it.definingClass == TEXT_VIEW && it.name == "setText" }
    },
)

/**
 * The poll row's own date write: `(PollInfo) -> void` reads the poll's `createTime` and hands the
 * formatted string to a `TextView`. The row is real-named; the method name moves (`H6` on 47.9.1,
 * `Z6` on 47.7.1), so the field read and the text write are the anchor.
 */
internal val PollDateFingerprint = Fingerprint(
    definingClass = POLL_CELL,
    returnType = "V",
    parameters = listOf(POLL_INFO),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions ?: emptyList()
        val readsCreateTime = instructions.any { instruction ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                instruction.getReference<FieldReference>()?.let {
                    it.definingClass == POLL_INFO && it.name == "createTime"
                } == true
        }
        val writesText = instructions.any { instruction ->
            instruction.getReference<MethodReference>()?.let {
                it.definingClass == TEXT_VIEW && it.name == "setText"
            } == true
        }
        readsCreateTime && writesText
    },
)

/**
 * The comment composer's mention insert: `(int, name, uid, secUid, tako) -> boolean`.
 *
 * The name it inserts is appended to a literal "@" by the method itself. `HandleDelegate` already
 * stamps names with their own "@", so the duplicate is dropped here before the app adds its one.
 * The signature is unique in the APK on 47.7.1 through 47.9.1, so the class is not part of the
 * match.
 */
internal val CommentMentionFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
    ),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions ?: emptyList()
        val prefixed = instructions.any { instruction ->
            (instruction.opcode == Opcode.CONST_STRING ||
                instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                instruction.getReference<StringReference>()?.string == "@"
        }
        val buildsSpan = instructions.any { instruction ->
            instruction.getReference<MethodReference>()?.let {
                it.definingClass == MENTION_SPAN && it.name == "<init>"
            } == true
        }
        prefixed && buildsSpan
    },
)

/**
 * The comment cell's bind: `BaseCommentCell#onBindItemView`, real-named in the app. Hooked only to
 * mark the surface for the duration of the bind, so the name renderer does not walk the stack for
 * every comment cell.
 */
internal val CommentCellBindFingerprint = Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/commentv2/commentlist/powercell/BaseCommentCell;",
    name = "onBindItemView",
    returnType = "V",
    custom = { method, _ -> method.implementation != null },
)

private const val MENTION_SPAN = "Lcom/ss/android/ugc/aweme/comment/widgets/MentionSpan;"

private const val COMMENT_MODEL = "Lcom/ss/android/ugc/aweme/comment/model/Comment;"
private const val POLL_CELL =
    "Lcom/ss/android/ugc/aweme/commentv2/commentlist/powercell/PollCell;"
private const val POLL_INFO = "Lcom/ss/android/ugc/aweme/comment/model/PollInfo;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"

private const val ITEM = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
