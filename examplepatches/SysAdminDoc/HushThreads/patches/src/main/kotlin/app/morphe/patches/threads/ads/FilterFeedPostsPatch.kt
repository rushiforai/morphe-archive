/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * KazeXor's idea of matching feed posts against a word list was the starting point; no code was
 * used. The reads and the matching are Filter comments' own.
 */
package app.morphe.patches.threads.ads

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.comments.postTextReads
import app.morphe.patches.threads.download.postModel
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.settingsPatch

private const val PATCH = "Filter feed posts"

/**
 * Takes the feed posts that match Filter comments' list of words and domains out of For you and
 * Following.
 *
 * Each page goes to the extension before the feed cache merges it (the boundary Hide ads uses), and
 * a post whose text, caption or link preview address holds one of the listed patterns doesn't come
 * back. A repost says nothing itself, so the post it carries is read too, the way Hide reposts finds
 * it. The reads of a post's text are the ones Filter comments matches a reply's posts with, written
 * into the same extension class, so either patch can be selected without the other. A post another
 * feed rule takes out, such as an ad or a repost, is left to that rule and isn't counted twice.
 */
@Suppress("unused")
val filterFeedPostsPatch = patch(
    name = PATCH,
    description = "Leaves out the posts in For you and Following that match the words or domains you list for " +
        "Filter comments, before Threads shows them. It reads a post's text, its caption and the address of any link " +
        "card on it. The posts that stay keep their order. Starts off. Turn it on in HushThreads settings > Comments.",
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    dependsOn(feedPageFilterPatch)
    dependsOn(repostedPostPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("filterFeedPosts")
        // Found before anything is written, so a refusal leaves the extension as it was.
        val writePostText = postTextReads(PATCH, postModel(PATCH))
        writePostText()
        enableStatus("filterFeedPosts")
    }
}
