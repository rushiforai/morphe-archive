/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.chat

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.captureOkHttpClient
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.shared.recyclerViewPatch
import app.mix.patches.reddit.sync.shared.themePatch
import app.mix.patches.shared.resource.androidManifest
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.patch.patch
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.settings.references
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.util.smali.ExternalLabel

private const val CHAT_ENTRY = "Lapp/mix/extension/syncforreddit/chat/ui/ChatEntry;"
private const val CHIP = "Lcom/google/android/material/chip/Chip;"
private const val CHAT_NOTIFICATIONS = "Lapp/mix/extension/syncforreddit/chat/notify/ChatNotifications;"

internal val chatActivityManifestPatch = patch {
    compatibleWith(COMPATIBILITY_SYNC)
    execute {
        androidManifest {
            val application = getElementsByTagName("application").item(0)
            for (activityName in listOf("ChatRoomsActivity", "ChatThreadActivity", "ChatThreadDetailActivity",
                    "ChatRoomSettingsActivity", "ChatNewActivity", "LegacyMessagesActivity", "ChatSearchActivity")) {
                val activity = createElement("activity")
                activity.setAttribute("android:name", "app.mix.extension.syncforreddit.chat.ui.$activityName")
                activity.setAttribute("android:exported", "false")
                if (activityName == "ChatThreadActivity" || activityName == "ChatNewActivity")
                    activity.setAttribute("android:windowSoftInputMode", "adjustResize")
                application.appendChild(activity)
            }
            // A chat notification's Mute action and its dismissal.
            val receiver = createElement("receiver")
            receiver.setAttribute("android:name", "app.mix.extension.syncforreddit.chat.notify.ChatNotificationReceiver")
            receiver.setAttribute("android:exported", "false")
            application.appendChild(receiver)
        }
    }
}

private const val ACCOUNT_SWITCH = "Lapp/mix/extension/syncforreddit/chat/ui/AccountSwitch;"

/**
 * A chat notification for another account switches to it, with the steps of Sync's own account
 * switch: the session update, the singletons reset, and the cached lists cleared.
 */
private fun defineAccountSwitch() {
    val steps = AccountSwitchFingerprint.method.implementation!!.instructions
    val methods = steps.mapNotNull { it.getReference<MethodReference>() }
    val update = methods.single {
        it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z")
    }
    val instance = methods.single {
        it.definingClass == update.definingClass && it.parameterTypes.isEmpty() && it.returnType == update.definingClass
    }
    val reset = methods.single { it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == "V" }
    val lists = steps.mapNotNull { it.getReference<FieldReference>() }.single { it.type == "Landroid/net/Uri;" }
    val provider = lists.definingClass
    val accounts = classDefBy { it.sourceFile == "AccountPickerFragment.java" && it.type.endsWith("/AccountPickerFragment;") }
        .methods.single { method ->
            method.implementation?.instructions?.any {
                it.getReference<StringReference>()?.string == "account_refresh_token"
            } == true
        }.implementation!!.instructions.mapNotNull { it.getReference<FieldReference>() }
        .single { it.definingClass == provider && it.type == "Landroid/net/Uri;" }
    val switch = mutableClassDefBy(ACCOUNT_SWITCH)
    switch.define("accountsUri", emptyList(), "Landroid/net/Uri;", """
        sget-object v0, ${accounts.definingClass}->${accounts.name}:Landroid/net/Uri;
        return-object v0
    """.trimIndent(), AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)
    switch.define("switchTo", listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", """
        invoke-static {}, ${instance.definingClass}->${instance.name}()${instance.returnType}
        move-result-object v0
        const/4 v1, 0x1
        invoke-virtual {v0, p1, p2, v1}, ${update.definingClass}->${update.name}(Ljava/lang/String;Ljava/lang/String;Z)V
        invoke-static {v1}, ${reset.definingClass}->${reset.name}(Z)V
        invoke-virtual {p0}, Landroid/app/Activity;->getContentResolver()Landroid/content/ContentResolver;
        move-result-object v0
        sget-object v1, ${lists.definingClass}->${lists.name}:Landroid/net/Uri;
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2, v2}, Landroid/content/ContentResolver;->delete(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;)I
        return-void
    """.trimIndent(), AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)
}

@Suppress("unused")
val chatPatch = patch(
    name = "Add Reddit chat",
    description = "Adds Reddit chat to the Inbox.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch, chatActivityManifestPatch, themePatch, recyclerViewPatch)

    execute {
        // Messages between people are listed in Chat, under Legacy PMs.
        installOkHttpInterceptor("Lapp/mix/extension/syncforreddit/chat/data/InboxInterceptor;")
        captureOkHttpClient("Lapp/mix/extension/syncforreddit/web/InboxRequests;")
        MessagingChipsFingerprint.method.addInstructions(1,
            "invoke-static {p0}, $CHAT_ENTRY->install(Landroid/view/ViewGroup;)V")
        val chips = mutableClassDefBy(MessagingChipsFingerprint.method.definingClass)
        // The "New message" chip opens Chat instead.
        chips.methods.single { it.name == "onMessageClicked" }.addInstructions(0, """
            invoke-static {p0}, $CHAT_ENTRY->open(Landroid/view/View;)V
            return-void
        """)
        // Sync sets the section chip's icon from a resource with the chip's icon setter.
        val chipIcon = chips.methods.flatMap { it.references() }.first {
            it.definingClass == CHIP && it.parameterTypes.map(CharSequence::toString) == listOf("I") && it.returnType == "V"
        }
        mutableClassDefBy(CHAT_ENTRY).define("chipIcon", listOf("Landroid/view/View;", "I"), "V", """
            check-cast p0, $CHIP
            invoke-virtual {p0, p1}, $CHIP->${chipIcon.name}(I)V
            return-void
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        EditorKeyboardImageFingerprint.method.apply {
            addInstructions(0, """
                invoke-static {p0}, Lapp/mix/extension/syncforreddit/chat/ui/ChatEntry;->blockEditorImage(Landroid/view/View;)Z
                move-result t0
                if-eqz t0, :normal_editor
                return-void
            """, ExternalLabel("normal_editor", getInstruction(0)))
        }
        // Reddit's app gets a notification for each new chat message, so any of its notifications checks
        // chat, whether or not Sync takes them over. Sync's scheduled inbox check also checks chat, for
        // anything that came without one.
        RedditAppNotificationFingerprint.method.addInstructions(0,
            "invoke-static {p0, p1}, $CHAT_NOTIFICATIONS->posted(Landroid/service/notification/NotificationListenerService;Landroid/service/notification/StatusBarNotification;)V")
        MessageJobFingerprint.method.addInstructions(0, "invoke-static {}, $CHAT_NOTIFICATIONS->scheduledCheck()V")
        // Chat notifications look like Sync's message notifications: its icon and its colour.
        val notifications = mutableClassDefBy(CHAT_NOTIFICATIONS)
        val messaging = mutableClassDefBy(MessageNotificationsFingerprint.originalClassDef.type)
        // The icon the message notifications get from Sync's IconHelper, not its launcher icon.
        val icon = messaging.methods.flatMap { it.references() }.first {
            it.parameterTypes.isEmpty() && it.returnType == "I" &&
                mutableClassDefBy(it.definingClass).sourceFile == "IconHelper.java"
        }
        notifications.define("syncIcon", listOf(), "I", """
            invoke-static {}, ${icon.definingClass}->${icon.name}()I
            move-result v0
            return v0
        """.trimIndent(), AccessFlags.STATIC.value)
        val color = messaging.fields
            .single { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I" }
        notifications.define("syncColor", listOf(), "I", """
            sget v0, ${color.definingClass}->${color.name}:I
            return v0
        """.trimIndent(), AccessFlags.STATIC.value)
        defineAccountSwitch()
        addChatToInboxBadge(BottomNavigationFingerprint.originalClassDef.type)
        openChatsFromInbox()
    }
}

private const val CHAT_INBOX_ITEMS = "Lapp/mix/extension/syncforreddit/chat/ui/ChatInboxItems;"
private const val MESSAGE_HOLDER = "Lcom/laurencedawson/reddit_sync/ui/viewholders/messaging/MessageHolder;"

/** Unread chats listed in Sync's Inbox open their chat, on a tap or with the row's menu. */
private fun openChatsFromInbox() {
    val parser = InboxMessageParserFingerprint.method.implementation!!.instructions.toList()
    val idString = parser.indexOfFirst { it.getReference<StringReference>()?.string == "id" }
    val id = parser.drop(idString).first { it.opcode == Opcode.IPUT_OBJECT }
        .getReference<FieldReference>()!!
    mutableClassDefBy(CHAT_INBOX_ITEMS).define("messageId", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", """
        check-cast p0, ${id.definingClass}
        iget-object v0, p0, ${id.definingClass}->${id.name}:${id.type}
        return-object v0
    """.trimIndent(), AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)

    val holder = mutableClassDefBy(MESSAGE_HOLDER)
    val message = holder.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == id.definingClass && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val open = "$CHAT_INBOX_ITEMS->open(Landroid/view/View;Ljava/lang/Object;)Z"
    // Sync keeps the Inbox as loaded, so a chat read since then is hidden when its row is shown.
    val card = holder.fields.single { it.name == "mCardView" }
    holder.methods.single { it.parameterTypes.map(CharSequence::toString) == listOf(id.definingClass) && it.returnType == "V" }
        .addInstructions(0, """
            iget-object t0, p0, $MESSAGE_HOLDER->mCardView:${card.type}
            invoke-static {t0, p1}, $CHAT_INBOX_ITEMS->bind(Landroid/view/View;Ljava/lang/Object;)V
        """)
    InboxMessageClickFingerprint.apply {
        val holderField = originalClassDef.fields.single { it.type == MESSAGE_HOLDER }
        method.addInstructions(0, """
            iget-object t0, p0, ${holderField.definingClass}->${holderField.name}:$MESSAGE_HOLDER
            invoke-virtual {t0}, $MESSAGE_HOLDER->${message.name}()${message.returnType}
            move-result-object t0
            invoke-static {p1, t0}, $open
            move-result t0
            if-eqz t0, :sync_message
            return-void
        """, ExternalLabel("sync_message", method.getInstruction(0)))
    }
    // A chat has no message menu: its Reply, Mark read and Block would go to Reddit's inbox.
    holder.methods.single { it.name == "onMoreClicked" }.apply {
        addInstructions(0, """
            invoke-virtual {p0}, $MESSAGE_HOLDER->${message.name}()${message.returnType}
            move-result-object t0
            iget-object t1, p0, $MESSAGE_HOLDER->mMore:Landroidx/appcompat/widget/AppCompatImageView;
            invoke-static {t1, t0}, $open
            move-result t0
            if-eqz t0, :sync_menu
            return-void
        """, ExternalLabel("sync_menu", getInstruction(0)))
    }
}

private const val CHAT_BADGES = "Lapp/mix/extension/syncforreddit/chat/ui/ChatBadges;"
private const val BADGE_DRAWABLE = "Lcom/google/android/material/badge/BadgeDrawable;"
// Sync's orange Inbox badge.
private const val SYNC_BADGE_COLOR = 0xFFFF5A01.toInt()

/** Sync's Inbox badge counts unread chat messages too, and is redrawn when they change. */
private fun addChatToInboxBadge(navigationClass: String) {
    val badge = mutableClassDefBy(navigationClass).methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.implementation?.instructions?.any {
                it.getReference<MethodReference>()?.returnType == "Lcom/google/android/material/badge/BadgeDrawable;"
            } == true
    }
    // Every Inbox count Sync reads there, a static call with no arguments, gets the chat count added.
    val counts = badge.implementation!!.instructions.withIndex().filter { (index, instruction) ->
        val reference = instruction.getReference<MethodReference>()
        instruction.opcode == Opcode.INVOKE_STATIC && reference != null &&
            reference.parameterTypes.isEmpty() && reference.returnType == "I" &&
            badge.getInstruction(index + 1).opcode == Opcode.MOVE_RESULT
    }.map { it.index }
    check(counts.isNotEmpty()) { "Missing Inbox badge count" }
    for (index in counts.reversed()) {
        val register = (badge.getInstruction(index + 1) as OneRegisterInstruction).registerA
        badge.addInstructions(index + 2, """
            invoke-static {p0, v$register}, $CHAT_BADGES->withChat(Landroid/view/View;I)I
            move-result v$register
        """)
    }
    // The badge's colour and its number's colour, Sync's fixed values passed to the badge, follow chat.
    val colors = badge.implementation!!.instructions.withIndex().filter { (index, instruction) ->
        val next = badge.implementation!!.instructions.elementAtOrNull(index + 1)?.getReference<MethodReference>()
        instruction is NarrowLiteralInstruction && next?.definingClass == BADGE_DRAWABLE &&
            next.parameterTypes.map(CharSequence::toString) == listOf("I") && next.returnType == "V"
    }.map { it.index }
    val background = colors.single { (badge.getInstruction(it) as NarrowLiteralInstruction).narrowLiteral == SYNC_BADGE_COLOR }
    val number = colors.first { it > background }
    for ((index, call) in listOf(number to "badgeTextColor", background to "badgeColor")) {
        val register = (badge.getInstruction(index) as OneRegisterInstruction).registerA
        badge.addInstructions(index + 1, """
            invoke-static {v$register}, $CHAT_BADGES->$call(I)I
            move-result v$register
        """)
    }
    mutableClassDefBy(CHAT_BADGES).define("refreshNavigation", listOf("Landroid/view/View;"), "V", """
        check-cast p0, $navigationClass
        invoke-virtual {p0}, $navigationClass->${badge.name}()V
        return-void
    """.trimIndent(), AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)
}
