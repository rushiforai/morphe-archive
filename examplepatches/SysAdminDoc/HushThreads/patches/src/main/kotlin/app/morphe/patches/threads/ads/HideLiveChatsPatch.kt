/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.download.postModel
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide live chats"
internal const val LIVE_CHAT_UNIT_TYPE = "LIVE_CHAT_IN_FEED_UNIT"
internal const val LIVE_CHAT_WIRE_NAME = "text_app_live_chat_in_feed_unit"

/**
 * Takes Live Chats cards out of the feed (#43).
 *
 * Threads parses Live Chats feed cards (`text_app_live_chat_in_feed_unit`) into feed items whose
 * `feedItemType` enum constant is `LIVE_CHAT_IN_FEED_UNIT`, and merges them through
 * `BarcelonaFeedCache` alongside ordinary posts. [feedPageFilterPatch] and [feedUnitTypePatch]
 * wire the pre-cache page filter and the item's unit-type field read into [FeedAds], so this patch
 * verifies that the build's `feedItemType` enum still defines `LIVE_CHAT_IN_FEED_UNIT` and turns on
 * the `Hide live chats` rule (its switch starts off).
 */
@Suppress("unused")
val hideLiveChatsPatch = patch(
    name = PATCH,
    description = "Removes Live Chats cards from your feed before Threads shows them, leaving ordinary posts " +
        "untouched. Starts off. Turn it on in HushThreads settings > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(feedPageFilterPatch)
    dependsOn(feedUnitTypePatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideLiveChats")
        val post = postModel(PATCH).type
        val item = FeedPageMergeFingerprint.method.itemMediaGetter(post).definingClass
        val unitTypeField = feedUnitTypeField(item)
        val enumType = unitTypeField.substringAfterLast(':')
        val enumClass = classDefByOrNull(enumType)
            ?: throw PatchException("$PATCH: feed unit type enum $enumType is missing")
        val strings = enumClass.methods.singleOrNull { it.name == "<clinit>" }
            ?.implementation?.instructions
            ?.mapNotNull { it.getReference<StringReference>()?.string }
            ?.toSet().orEmpty()
        if (LIVE_CHAT_UNIT_TYPE !in strings || LIVE_CHAT_WIRE_NAME !in strings) {
            throw PatchException("$PATCH: $enumType no longer defines $LIVE_CHAT_UNIT_TYPE ($LIVE_CHAT_WIRE_NAME)")
        }
        enableStatus("hideLiveChats")
    }
}
