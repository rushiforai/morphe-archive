// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.messenger

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXT = "Lapp/zaxor/extension/messenger/"
private const val FEATURES = "${EXT}MessengerFeatures;"
private const val SCREEN = "${EXT}MessengerScreen;"
private const val MEDIA = "${EXT}MessengerMedia;"
private const val LINKS = "${EXT}MessengerLinks;"
private const val APPLICATION = "Lcom/facebook/messenger/app/MessengerApplication;"
private const val MONTAGE_CARD = "Lcom/facebook/messaging/montage/model/MontageCard;"
private const val LAUNCHER = "Lcom/facebook/messaging/browser/util/MessengerBrowserLauncher;"
private const val CONTEXT = "Landroid/content/Context;"
private const val URI = "Landroid/net/Uri;"

private fun fail(message: String): Nothing = throw PatchException("Messenger 348119500: $message")

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MethodReference.parameters() = parameterTypes.map { it.toString() }

/** Runs [body] instead of the method while the extension's boolean [hook] says so. Needs free local v0. */
private fun MutableMethod.whenOn(hook: String, body: String) = addInstructionsWithLabels(
    0,
    "invoke-static {}, $hook()Z\nmove-result v0\nif-eqz v0, :kzx_continue\n$body",
    ExternalLabel("kzx_continue", instructions.first()),
)

/** The plugin gate: one (String)Boolean method every optional feature asks before it is built. */
private val messengerPluginGatePatch = patch(default = false) {
    dependsOn(messengerSettingsPatch)
    execute {
        findMethod("plugin gate", "SpectraImplementationOverrider") {
            it.returnType == "Ljava/lang/Boolean;" && it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/String;")
        }.apply {
            addInstructionsWithLabels(
                0,
                "invoke-static {p1}, $FEATURES->blocks(Ljava/lang/String;)Z\nmove-result v0\nif-eqz v0, :kzx_continue\n" +
                    "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object v0",
                ExternalLabel("kzx_continue", instructions.first()),
            )
        }
    }
}

private fun enableAtStartup(method: String, owner: String = FEATURES) {
    val onCreate = mutableClassDefByOrNull(APPLICATION)?.methods
        ?.singleOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ?: fail("MessengerApplication.onCreate()V not found exactly once")
    onCreate.addInstruction(0, "invoke-static {}, $owner->$method()V")
}

private fun pluginGroupPatch(name: String, description: String, category: String, enable: String) =
    patch(name = name, description = description, default = false) {
        compatibleWith(messenger)
        category(category)
        dependsOn(messengerPluginGatePatch)
        execute { enableAtStartup(enable) }
    }

val messengerHideAdsPatch = pluginGroupPatch(
    "Messenger Hide Ads and Promotions",
    "Refuse the business ad, marketing message and quick promotion plugins in the chat list and in chats.",
    "Messenger · Ads",
    "enableAds",
)

val messengerHideAiStickersPatch = pluginGroupPatch(
    "Messenger Hide AI Stickers",
    "Refuse the generated sticker tab and the AI sticker suggestion row.",
    "Messenger · Meta AI",
    "enableAiStickers",
)

val messengerHideClutterPatch = pluginGroupPatch(
    "Messenger Hide Clutter Prompts",
    "Hide people suggestions, friend request cards, upsell banners, event prompts, business reply suggestions and the Reels badge.",
    "Messenger · Inbox",
    "enableClutter",
)

val messengerHideExtraTabsPatch = pluginGroupPatch(
    "Messenger Hide Extra Tabs",
    "Refuse the content of the People and Notifications tabs.",
    "Messenger · Inbox",
    "enableExtraTabs",
)

val messengerHideInstantsPatch = pluginGroupPatch(
    "Messenger Hide Instants",
    "Refuse the Instants toolbar button, notifications and feature plugins.",
    "Messenger · Cleanup",
    "enableInstants",
)

val messengerHideGamesPatch = pluginGroupPatch(
    "Messenger Hide Games",
    "Refuse the game entry points in the composer, the chat list and the games tab.",
    "Messenger · Cleanup",
    "enableGames",
)

val messengerHideStoryCardsPatch = pluginGroupPatch(
    "Messenger Hide Story Interstitial Cards",
    "Refuse the friend and active-now cards shown between stories.",
    "Messenger · Cleanup",
    "enableStoryCards",
)

val messengerHideFriendCardsPatch = pluginGroupPatch(
    "Messenger Hide Friend Cards",
    "Refuse friend request and people suggestion rows in the chat list and menu.",
    "Messenger · Inbox",
    "enableFriendCards",
)

val messengerHideQrCodePatch = pluginGroupPatch(
    "Messenger Hide QR Code",
    "Refuse the QR code toolbar button and menu entry.",
    "Messenger · Cleanup",
    "enableQrCode",
)

val messengerHideNewMessagePatch = pluginGroupPatch(
    "Messenger Hide New Message Button",
    "Refuse the compose button in the chat list toolbar.",
    "Messenger · Inbox",
    "enableNewMessage",
)

private fun windowPatch(name: String, description: String, method: String) =
    patch(name = name, description = description, default = false) {
        compatibleWith(messenger)
        category("Messenger · Display")
        dependsOn(messengerSettingsPatch)
        execute {
            val onCreate = mutableClassDefByOrNull(APPLICATION)?.methods
                ?.singleOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
                ?: fail("MessengerApplication.onCreate()V not found exactly once")
            onCreate.addInstruction(0, "invoke-static {p0}, ${EXT}MessengerWindow;->$method(Landroid/app/Application;)V")
        }
    }

val messengerHideStatusBarPatch = windowPatch(
    "Messenger Hide Status Bar",
    "Hide the system status bar on Messenger screens.",
    "hideStatusBar",
)

val messengerRefreshRatePatch = windowPatch(
    "Messenger Highest Refresh Rate",
    "Ask for the fastest refresh rate the screen offers at its current resolution. Uses more battery.",
    "fastestRefreshRate",
)

val messengerHideMarkReadPatch = pluginGroupPatch(
    "Messenger Hide Mark as Read",
    "Remove the Mark as read entry from the chat list long-press menu.",
    "Messenger · Privacy",
    "enableHideMarkRead",
)

val messengerSaveStoriesPatch = patch(
    name = "Messenger Save Viewed Stories",
    description = "Download the photo or video of each story you view to Pictures/Messenger stories.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Media")
    dependsOn(messengerSettingsPatch)
    execute {
        val method = findMethod("story mark-read handler", "MontageMsysMarkReadHandler") {
            it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf(MONTAGE_CARD, "Z")
        }
        // At entry, while p1 still holds the story card.
        method.addInstructions(0, "invoke-static/range {p1 .. p1}, ${EXT}MessengerStories;->viewed(Ljava/lang/Object;)V")
    }
}

val messengerHideCallButtonsPatch = pluginGroupPatch(
    "Messenger Hide Video Call Button",
    "Remove the video call and join call buttons from the chat header. Incoming calls are not changed.",
    "Messenger · Display",
    "enableHideCallButtons",
)

val messengerHideAvatarStickersPatch = pluginGroupPatch(
    "Messenger Hide Avatar Stickers",
    "Refuse the avatar sticker tab and suggestion rows.",
    "Messenger · Cleanup",
    "enableHideAvatarStickers",
)

val messengerHideQuickReactionPatch = pluginGroupPatch(
    "Messenger Hide Quick Reaction Button",
    "Refuse the quick reaction button beside the composer.",
    "Messenger · Cleanup",
    "enableHideQuickReaction",
)

val messengerHideMenuItemsPatch = pluginGroupPatch(
    "Messenger Hide Chat Info Items",
    "Remove Customize, Add friend and Moments entries from chat information.",
    "Messenger · Cleanup",
    "enableHideMenuItems",
)

val messengerHideCommunitySuggestionsPatch = pluginGroupPatch(
    "Messenger Hide Community Chat Suggestions",
    "Refuse suggested community chat lists.",
    "Messenger · Cleanup",
    "enableHideCommunitySuggestions",
)

val messengerHideMetaAiPatch = patch(
    name = "Messenger Hide Meta AI",
    description = "Hide the Meta AI floating button, toolbar button, tabs and menu entries. Existing Meta AI chats still open.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Meta AI")
    dependsOn(messengerPluginGatePatch)
    execute {
        enableAtStartup("enableMetaAi")
        findMethod("floating AI button", "AiFabComponent") { it.name == "render" && it.parameterTypes.size == 1 }
            .whenOn("$FEATURES->hideAiButton", "const/4 v0, 0x0\nreturn-object v0")
    }
}

val messengerAnonymousStoriesPatch = patch(
    name = "Messenger View Stories Anonymously",
    description = "Open stories without telling their author. Your own seen state is still kept on this phone.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    dependsOn(messengerSettingsPatch)
    execute {
        val method = findMethod("story mark-read handler", "MontageMsysMarkReadHandler") {
            it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf(MONTAGE_CARD, "Z")
        }
        val body = method.instructions.toList()
        // The send sits between the account read and the first use of the card for the local update.
        val local = body.indices.filter { i ->
            body[i].methodRef()?.let { it.name == "of" && it.definingClass.endsWith("/ImmutableList;") && it.parameterTypes.size == 1 } == true
        }.singleOrNull() ?: fail("story handler: local update not found exactly once")
        // Save Viewed Stories may already have added its call at the entry.
        val start = if (body.firstOrNull()?.methodRef()?.definingClass == "${EXT}MessengerStories;") 1 else 0
        val zero = body.getOrNull(start)
        if (zero?.opcode != Opcode.CONST_4 || (zero as NarrowLiteralInstruction).narrowLiteral != 0 ||
            body.getOrNull(start + 1)?.opcode != Opcode.IGET_OBJECT || local < start + 3
        ) {
            fail("story handler has an unexpected start")
        }
        // v2 is rewritten on both paths before it is read again.
        method.addInstructionsWithLabels(
            start + 2,
            "invoke-static {}, $FEATURES->anonymousStories()Z\nmove-result v2\nif-nez v2, :kzx_local",
            ExternalLabel("kzx_local", body[local]),
        )
    }
}

val messengerHoldStoriesPatch = patch(
    name = "Messenger Hold Stories",
    description = "Stay on a story when it finishes instead of moving on. Taps and swipes still move.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Display")
    dependsOn(messengerSettingsPatch)
    execute {
        val method = findMethod("story completion", "story_playback_finished") {
            it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        val body = method.instructions.toList()
        val self = method.implementation!!.registerCount - 1
        // The hand-off to the next page: a null-checked listener called with this page, then return.
        val advance = body.indices.filter { i ->
            val call = body[i] as? FiveRegisterInstruction ?: return@filter false
            val ref = body[i].methodRef() ?: return@filter false
            call.registerCount == 2 && call.registerD == self && ref.returnType == "V" && ref.parameterTypes.size == 1 &&
                body.getOrNull(i - 1)?.opcode == Opcode.IF_EQZ &&
                (body[i - 1] as OneRegisterInstruction).registerA == call.registerC &&
                body.getOrNull(i + 1)?.opcode == Opcode.RETURN_VOID
        }.singleOrNull() ?: fail("story completion: hand-off not found exactly once")
        // Only return follows, so any local other than the listener's is free.
        val listener = (body[advance] as FiveRegisterInstruction).registerC
        val scratch = (0 until self).firstOrNull { it != listener } ?: fail("story completion: no free register")
        method.addInstructionsWithLabels(
            advance,
            "invoke-static {}, $FEATURES->holdStories()Z\nmove-result v$scratch\nif-eqz v$scratch, :kzx_advance\nreturn-void",
            ExternalLabel("kzx_advance", body[advance]),
        )
    }
}

/** Replaces every framework call [redirect] knows with the static stand-in, keeping the same registers. */
private fun redirectCalls(redirect: (MethodReference) -> String?): Int {
    var count = 0
    classDefForEach { cls ->
        if (cls.type.startsWith(EXT)) return@classDefForEach
        val hit = cls.methods.any { m ->
            m.implementation?.instructions?.any { i -> i.methodRef()?.let(redirect) != null } == true
        }
        if (!hit) return@classDefForEach
        for (method in mutableClassDefBy(cls.type).methods) {
            val body = method.implementation?.instructions?.toList() ?: continue
            body.forEachIndexed { index, instruction ->
                // Only plain virtual calls; a super call inside an override must keep its meaning.
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE &&
                    instruction.opcode != Opcode.INVOKE_INTERFACE && instruction.opcode != Opcode.INVOKE_INTERFACE_RANGE
                ) return@forEachIndexed
                val target = instruction.methodRef()?.let(redirect) ?: return@forEachIndexed
                val call = when (instruction) {
                    is RegisterRangeInstruction ->
                        "invoke-static/range {v${instruction.startRegister} .. v${instruction.startRegister + instruction.registerCount - 1}}, $target"
                    is FiveRegisterInstruction -> {
                        val registers = listOf(
                            instruction.registerC, instruction.registerD, instruction.registerE,
                            instruction.registerF, instruction.registerG,
                        ).take(instruction.registerCount).joinToString { "v$it" }
                        "invoke-static {$registers}, $target"
                    }
                    else -> fail("unexpected call form")
                }
                method.replaceInstruction(index, call)
                count++
            }
        }
    }
    return count
}

private fun windowStandIn(ref: MethodReference): String? {
    val p = ref.parameters()
    return when {
        ref.definingClass == "Landroid/view/Window;" && ref.name == "addFlags" && p == listOf("I") ->
            "$SCREEN->addFlags(Landroid/view/Window;I)V"
        ref.definingClass == "Landroid/view/Window;" && ref.name == "setFlags" && p == listOf("I", "I") ->
            "$SCREEN->setFlags(Landroid/view/Window;II)V"
        ref.definingClass == "Landroid/view/Window;" && ref.name == "setAttributes" ->
            "$SCREEN->setAttributes(Landroid/view/Window;Landroid/view/WindowManager\$LayoutParams;)V"
        ref.definingClass == "Landroid/view/SurfaceView;" && ref.name == "setSecure" && p == listOf("Z") ->
            "$SCREEN->setSecure(Landroid/view/SurfaceView;Z)V"
        else -> null
    }
}

val messengerAllowScreenshotsPatch = patch(
    name = "Messenger Allow Screenshots",
    description = "Stop the app from marking windows secure, so view-once media and protected screens can be captured.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    dependsOn(messengerSettingsPatch)
    execute {
        if (redirectCalls(::windowStandIn) == 0) fail("no window flag calls found")
    }
}

private const val EXECUTOR = "Ljava/util/concurrent/Executor;"
private const val CAPTURE_CALLBACK = "Landroid/app/Activity\$ScreenCaptureCallback;"
private const val CONSUMER = "Ljava/util/function/Consumer;"
private const val WINDOW_MANAGER = "Landroid/view/WindowManager;"

private fun captureStandIn(ref: MethodReference): String? {
    val p = ref.parameters()
    return when {
        ref.name == "registerScreenCaptureCallback" && p == listOf(EXECUTOR, CAPTURE_CALLBACK) ->
            "$SCREEN->registerScreenCaptureCallback(Landroid/app/Activity;$EXECUTOR$CAPTURE_CALLBACK)V"
        ref.name == "unregisterScreenCaptureCallback" && p == listOf(CAPTURE_CALLBACK) ->
            "$SCREEN->unregisterScreenCaptureCallback(Landroid/app/Activity;$CAPTURE_CALLBACK)V"
        ref.name == "addScreenRecordingCallback" && p == listOf(EXECUTOR, CONSUMER) ->
            "$SCREEN->addScreenRecordingCallback($WINDOW_MANAGER$EXECUTOR$CONSUMER)I"
        ref.name == "removeScreenRecordingCallback" && p == listOf(CONSUMER) ->
            "$SCREEN->removeScreenRecordingCallback($WINDOW_MANAGER$CONSUMER)V"
        else -> null
    }
}

val messengerBlockCaptureDetectionPatch = patch(
    name = "Messenger Block Screenshot Detection",
    description = "Do not listen for screenshots or screen recordings, so the other person is not told about them.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    dependsOn(messengerSettingsPatch)
    execute {
        listOf("ScreenshotContentObserver", "ScreenRecordContentObserver").forEach { observer ->
            mutableClassDefByOrNull("Lcom/facebook/screenshot/$observer;")?.methods
                ?.singleOrNull { it.name == "onChange" && it.parameterTypes.map { type -> type.toString() } == listOf("Z", URI) }
                ?.whenOn("$SCREEN->blockDetection", "return-void")
                ?: fail("$observer.onChange not found")
        }
        if (redirectCalls(::captureStandIn) == 0) fail("no capture callback calls found")
    }
}

val messengerBlockUpdatePromptsPatch = patch(
    name = "Messenger Block Update Prompts",
    description = "Do not start the in-app update screen.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Cleanup")
    dependsOn(messengerSettingsPatch)
    execute {
        findMethod("in-app update start", "Play Core didn't start the in-app update flow") { it.returnType == "Z" }
            .whenOn("$MEDIA->blockUpdatePrompts", "const/4 v0, 0x0\nreturn v0")
    }
}

val messengerFullQualityPhotosPatch = patch(
    name = "Messenger Full Quality Photos",
    description = "Encode photos you send at the highest JPEG quality. Messenger may still resize them. Uploads are larger.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Media")
    dependsOn(messengerSettingsPatch)
    execute {
        val method = mutableClassDefByOrNull("Lcom/facebook/msys/mci/transcoder/DefaultMediaTranscoder;")?.methods
            ?.singleOrNull { it.name == "getImageTranscodeQuality" && it.returnType == "I" }
            ?: fail("image quality method not found")
        method.whenOn("$MEDIA->fullQualityPhotos", "if-eqz p1, :kzx_continue\nconst/16 v0, 100\nreturn v0")
    }
}

val messengerSaveVoicePatch = patch(
    name = "Messenger Save Played Voice Messages",
    description = "Keep a copy of each voice message you play in Music/Messenger voice. Android 10 and newer.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Media")
    dependsOn(messengerSettingsPatch)
    execute {
        val method = findMethod("voice file lookup", "Download audio") { it.returnType == URI }
        val body = method.instructions.toList()
        val at = body.indices.filter { body[it].opcode == Opcode.RETURN_OBJECT }.singleOrNull()
            ?: fail("voice file lookup: expected one return")
        val register = (body[at] as OneRegisterInstruction).registerA
        // Replacing keeps the jump target on the call; the return follows it.
        method.replaceInstruction(at, "invoke-static/range {v$register .. v$register}, $MEDIA->voicePlayed($URI)V")
        method.addInstructions(at + 1, "return-object v$register")
    }
}

val messengerExternalLinksPatch = patch(
    name = "Messenger Open Links Externally",
    description = "Open web links in your default browser, without the redirect wrapper and tracking parameters.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    dependsOn(messengerSettingsPatch)
    execute {
        val opener = findMethod("browser opener", "Start openBrowser.") { it.returnType.startsWith("L") }
        val openerKey = opener.name to opener.parameterTypes.map { it.toString() }
        var hooked = 0
        classDefForEach { cls ->
            val entries = cls.methods.filter { m ->
                m.returnType == "V" && m.parameterTypes.take(2).map { it.toString() } == listOf(CONTEXT, URI) &&
                    m.implementation?.instructions?.any { i ->
                        i.methodRef()?.let { it.definingClass == LAUNCHER && (it.name to it.parameters()) == openerKey } == true
                    } == true
            }
            if (entries.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(cls.type)
            entries.forEach { entry ->
                val method = mutable.methods.single { it.name == entry.name && it.parameterTypes == entry.parameterTypes }
                val first = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0 .. p1" else "p1 .. p2"
                method.addInstructionsWithLabels(
                    0,
                    "invoke-static/range {$first}, $LINKS->openExternally($CONTEXT$URI)Z\nmove-result v0\n" +
                        "if-eqz v0, :kzx_continue\nreturn-void",
                    ExternalLabel("kzx_continue", method.instructions.first()),
                )
                hooked++
            }
        }
        if (hooked != 2) fail("expected 2 link entry points, found $hooked")
    }
}

private const val NOTIFICATIONS = "${EXT}MessengerNotifications;"
private const val SYSTEM = "${EXT}MessengerSystem;"
private const val NOTIFICATION = "Landroid/app/Notification;"

private fun notifyStandIn(ref: MethodReference): String? {
    if (ref.definingClass != "Landroid/app/NotificationManager;" || ref.name != "notify") return null
    return when (ref.parameters()) {
        listOf("I", NOTIFICATION) -> "$NOTIFICATIONS->notify(Landroid/app/NotificationManager;I$NOTIFICATION)V"
        listOf("Ljava/lang/String;", "I", NOTIFICATION) ->
            "$NOTIFICATIONS->notify(Landroid/app/NotificationManager;Ljava/lang/String;I$NOTIFICATION)V"
        else -> null
    }
}

/** Shared by the notification features so the calls are redirected once. */
private val messengerNotificationRedirectPatch = patch(default = false) {
    dependsOn(messengerSettingsPatch)
    execute {
        if (redirectCalls(::notifyStandIn) == 0) fail("no notification posts found")
    }
}

private fun notificationPatch(name: String, description: String, enable: String) =
    patch(name = name, description = description, default = false) {
        compatibleWith(messenger)
        category("Messenger · Notifications")
        dependsOn(messengerNotificationRedirectPatch)
        execute { enableAtStartup(enable, NOTIFICATIONS) }
    }

val messengerMessageLogPatch = notificationPatch(
    "Messenger Keep a Message Log",
    "Save the text of notified messages on this phone, so it stays readable after an unsend. Only messages that raised a notification are kept. Stored unencrypted in app-private storage.",
    "enableLog",
)

val messengerQuietModePatch = notificationPatch(
    "Messenger Quiet Mode",
    "Post message notifications on a silent channel. Calls are not changed.",
    "enableQuiet",
)

val messengerOpenChatListPatch = notificationPatch(
    "Messenger Open Chat List From Notifications",
    "Tapping a message notification opens the chat list instead of the chat.",
    "enableOpenList",
)

val messengerAutoReplyPatch = notificationPatch(
    "Messenger Auto Reply",
    "Answer one-to-one message notifications with your own text, at most once per person every 30 minutes. Nothing is sent until you enter a text.",
    "enableAutoReply",
)

val messengerCustomSoundPatch = notificationPatch(
    "Messenger Custom Message Sound",
    "Play a notification sound you choose for messages.",
    "enableCustomSound",
)

val messengerQuietGroupsPatch = notificationPatch(
    "Messenger Silence Group Chats",
    "Post group chat notifications on a silent channel.",
    "enableQuietGroups",
)

val messengerHideWordsPatch = notificationPatch(
    "Messenger Hide Messages by Word",
    "Do not post a message notification that contains one of your words. The message stays in the chat.",
    "enableHideWords",
)

val messengerBlurMenusPatch = patch(
    name = "Messenger Blur Behind Menus",
    description = "Blur the screen behind dialogs and menus on Android 12 and newer.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Display")
    dependsOn(messengerSettingsPatch)
    execute {
        enableAtStartup("enableBlur", SYSTEM)
        val count = redirectCalls {
            if (it.definingClass == "Landroid/app/Dialog;" && it.name == "show" && it.parameterTypes.isEmpty()) {
                "$SYSTEM->show(Landroid/app/Dialog;)V"
            } else {
                null
            }
        }
        if (count == 0) fail("no dialog calls found")
    }
}

val messengerAppListPatch = patch(
    name = "Messenger Limit Installed App List",
    description = "Answer the app's installed-package queries with system and Meta apps only.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    dependsOn(messengerSettingsPatch)
    execute {
        enableAtStartup("enableAppListLimit", SYSTEM)
        val count = redirectCalls {
            val flags = it.parameters().singleOrNull()
            if (it.definingClass == "Landroid/content/pm/PackageManager;" && it.name == "getInstalledPackages" &&
                (flags == "I" || flags == "Landroid/content/pm/PackageManager\$PackageInfoFlags;")
            ) {
                "$SYSTEM->getInstalledPackages(Landroid/content/pm/PackageManager;$flags)Ljava/util/List;"
            } else {
                null
            }
        }
        if (count == 0) fail("no installed package queries found")
    }
}
