package io.github.jordanwoodson.patches.twitch.badges

import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.twitch.chat.chatLineBuilder
import io.github.jordanwoodson.patches.twitch.chat.spanGroupConstructor
import io.github.jordanwoodson.patches.twitch.chat.twitchRNChatPatch

import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.settings.requireLocals
import io.github.jordanwoodson.patches.twitch.emotes.thirdPartyEmotesPatch
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.emotes.chatImageSizePatch
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.chat.ChatLineSenderFingerprint
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val BADGES = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchBadges;"
private const val PAINTS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchSevenTvPaints;"

@Suppress("unused")
val thirdPartyBadgesPatch = bytecodePatch(
    name = "Third-party badges",
    description = "Shows FrankerFaceZ, Chatterino and 7TV badges, and 7TV name paints. Optional pronoun lookups send " +
        "chatters' names to pronouns.alejo.io.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    // Third-party emotes' chat-connect hook tells the 7TV badge connection which channel is open.
    dependsOn(twitchRNChatPatch, twitchSettingsPatch, chatImageSizePatch, thirdPartyEmotesPatch)
    execute {
        val spanGroup = SpanGroupFingerprint.twitchMatch("chat line span group").classDef.type
        val user = ChatLineSenderFingerprint.twitchMatch("chat message user").classDef.type
        val badge = BadgeViewModelFingerprint.twitchMatch("badge view model").classDef.type
        val method = ChatLineSpanBuilderFingerprint.twitchMatch("chat line span builder").method
        if (method.returnType != spanGroup || method.parameterTypes[3].toString() != user) {
            throw PatchException("Twitch: chat line span builder changed")
        }
        // The badge list (p2) is read as the badge view models.
        if (method.implementation!!.instructions.none {
                it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == badge
            }) throw PatchException("Twitch: chat line badges aren't $badge")
        method.requireLocals(3)
        // At the start every local is unset, so v0-v2 are free.
        method.addInstructions(0, """
            move-object/from16 v0, p2
            move-object/from16 v1, p3
            const-class v2, $badge
            invoke-static { v0, v1, v2 }, $BADGES->badges(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Class;)Ljava/util/List;
            move-result-object v0
            move-object/from16 p2, v0
        """)
        hookNamePaints()
        twitchSettings.add(
            SwitchSetting("badges_ffz", "FrankerFaceZ badges",
                "Shows FrankerFaceZ supporter, developer and bot badges in chat. Downloads FrankerFaceZ's list of " +
                    "badge holders from api.frankerfacez.com and the badge images from cdn.frankerfacez.com.",
                Section.CHAT, default = false),
            SwitchSetting("badges_chatterino", "Chatterino badges",
                "Shows Chatterino supporter and contributor badges in chat. Downloads Chatterino's list of badge " +
                    "holders from api.chatterino.com and the badge images from the https hosts that list names " +
                    "(fourtf.com today).",
                Section.CHAT, default = false),
            SwitchSetting("badges_7tv", "7TV badges",
                "Shows 7TV badges beside chatters' names. A connection to 7TV shares the channel ID while chat is " +
                    "open.",
                Section.CHAT, default = false),
            SwitchSetting("badges_7tv_self", "My 7TV badge",
                "Shows your badge on your own messages. Sends your Twitch user ID to 7TV once per app start.",
                Section.CHAT, default = false, parent = "badges_7tv"),
            SwitchSetting("paints_7tv", "7TV name paints",
                "Shows the colors and glows chatters chose for their names on 7TV, in native chat. A connection to " +
                    "7TV shares the channel ID while chat is open. Images load from cdn.7tv.app.",
                Section.CHAT, default = false),
            SwitchSetting("paints_7tv_self", "My 7TV name paint",
                "Shows your paint on your own messages. Sends your Twitch user ID to 7TV " +
                    "every 5 minutes while chat is active.",
                Section.CHAT, default = false, parent = "paints_7tv"),
            SwitchSetting("badges_pronouns", "Pronouns",
                "Shows chatters' pronouns from pronouns.alejo.io as a badge. Sends the username of each chatter " +
                    "whose message you see to pronouns.alejo.io (answers are kept for an hour).",
                Section.CHAT, default = false),
        )
    }
}

/** 7TV name paints in native chat: note the line's sender at the start, paint the sender span at the end. */
private fun BytecodePatchContext.hookNamePaints() {
    val method = chatLineBuilder()
    method.addInstructions(0, """
        move-object/from16 v0, p3
        invoke-static { v0 }, $PAINTS->beginLine(Ljava/lang/Object;)V
    """)
    val (init, start) = method.spanGroupConstructor()
    val sender = start + 3
    method.addInstructions(init, """
        ${invokeStatic("$PAINTS->sender(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;", sender)}
        move-result-object v$sender
    """)
}
