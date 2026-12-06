/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.chat

import app.morphe.patcher.Fingerprint

internal object MessagingChipsFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    custom = { _, classDef ->
        classDef.type == "Lcom/laurencedawson/reddit_sync/sections/posts/toolbar/chip_groups/MessagingChipGroup;"
    },
)

/** Sync's bottom navigation, whose Inbox badge also counts unread chat messages. */
internal object BottomNavigationFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    custom = { _, classDef ->
        classDef.type == "Lcom/laurencedawson/reddit_sync/ui/views/main/SyncBottomNavigationView;"
    },
)

internal object EditorKeyboardImageFingerprint : Fingerprint(
    name = "uploadImageKeyboardImage",
    returnType = "V",
    parameters = listOf("Lh7/o;"),
    custom = { _, classDef ->
        classDef.type == "Lcom/laurencedawson/reddit_sync/ui/views/editor/EditorView;"
    },
)

/**
 * Sync's listener for other apps' notifications. With Sync's push notifications on, it cancels each of
 * the Reddit app's and checks Sync's inbox, which has no chat messages.
 */
internal object RedditAppNotificationFingerprint : Fingerprint(
    name = "onNotificationPosted",
    returnType = "V",
    parameters = listOf("Landroid/service/notification/StatusBarNotification;"),
    custom = { _, classDef ->
        classDef.type == "Lcom/laurencedawson/reddit_sync/service/AllNotificationService;"
    },
)

/** Sync's scheduled inbox check, run at the interval set in Sync's notification settings. */
internal object MessageJobFingerprint : Fingerprint(
    name = "startWork",
    returnType = "Lcom/google/common/util/concurrent/ListenableFuture;",
    parameters = listOf(),
    custom = { _, classDef ->
        classDef.type == "Lcom/laurencedawson/reddit_sync/jobs/MessageJobService;"
    },
)

/** Sync's message notifications, whose class holds their colour. */
internal object MessageNotificationsFingerprint : Fingerprint(
    name = "<clinit>",
    custom = { _, classDef -> classDef.sourceFile == "MessagingHelper.java" },
)

/** Sync's account switch from the account sheet. */
internal object AccountSwitchFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    strings = listOf("Switching to account: "),
)

/** Sync's reader for one Inbox message, which takes its id from the reply. */
internal object InboxMessageParserFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("dest", "link_title", "context"),
)

/** A tap on an Inbox message row, which opens Sync's message screen. */
internal object InboxMessageClickFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    custom = { _, classDef ->
        classDef.type.startsWith("Lcom/laurencedawson/reddit_sync/ui/viewholders/messaging/MessageHolder$") &&
            "Landroid/view/View\$OnClickListener;" in classDef.interfaces
    },
)
