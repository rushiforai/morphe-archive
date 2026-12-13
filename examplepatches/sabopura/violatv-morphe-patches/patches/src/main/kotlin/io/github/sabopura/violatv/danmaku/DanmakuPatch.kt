package io.github.sabopura.violatv.danmaku

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.callIn
import io.github.sabopura.violatv.targets.callersOf
import io.github.sabopura.violatv.targets.chatReplay
import io.github.sabopura.violatv.targets.chatRow
import io.github.sabopura.violatv.targets.chatUser
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.fieldAfter
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.inTwitch
import io.github.sabopura.violatv.targets.liveChatMessage
import io.github.sabopura.violatv.targets.replayCommenter
import io.github.sabopura.violatv.targets.replayMessage
import io.github.sabopura.violatv.violaTvPatch

private const val DANMAKU = "Lio/github/sabopura/violatv/danmaku/Danmaku;"
private const val EMOTICON = "Ltv/twitch/android/models/EmoticonModel;"

@Suppress("unused")
val danmakuPatch = bytecodePatch(name = Group.DANMAKU.patchName, description = Group.DANMAKU.description) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch, violaTvPatch, danmakuButtonPatch)

    execute {
        applyFeature(Registry.danmaku) {
            // The layer goes over the player on screen, live or video, which the player's shared hooks see take its view.
            usesSharedHooks(Registry.playerHooks.id)
            // The chat takes in each message (a live message, or a batch of history) by one method whose
            // parameter is the live message's base class and which makes chat rows from live messages; every
            // caller of it hands a message over, and ViolaTV sends a live one flying after the chat takes it.
            val message = find(liveChatMessage)
            val messageType = message.method.definingClass
            val base = classDefBy(messageType).superclass ?: throw PatchException("a live message has no base class")
            val rowType = find(chatRow).method.definingClass
            val takers = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.returnType == "V" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf(base) &&
                    method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == rowType
                    } == true
            }).matchAllOrNull().orEmpty()
            val take = takers.singleOrNull()?.method?.descriptor() ?: throw PatchException("${takers.size} methods take in chat messages")
            val user = find(chatUser)
            bridge(Ext(DANMAKU, "give"), take)
            bridge(Ext(DANMAKU, "tokens"), message.fieldAfter(", messageTokens="))
            bridge(Ext(DANMAKU, "sender"), message.fieldAfter(", sender="))
            // Its tags tell history (a reply thread's old replies) and a message flown already (a reply, again in its thread).
            bridge(Ext(DANMAKU, "tagsOf"), message.fieldAfter(", messageTags="))
            bridge(Ext(DANMAKU, "username"), user.fieldAfter(", username="))
            bridge(Ext(DANMAKU, "displayName"), user.fieldAfter(", displayName="))
            for (caller in callersOf(take)) hook(caller, Hook.ReplaceCalls(take, Ext(DANMAKU, "deliver")))

            // A video's chat replay shows the comments of each second as the video reaches it: the row maker takes
            // them as a list, which it first passes through one (List)ArrayList call, then makes a row of each.
            val replay = chatReplay()
            val comment = classDefBy(replay.comment.method.definingClass)
            val offset = comment.fields.singleOrNull { it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) }
                ?: throw PatchException("a chat replay comment has no single offset")
            val shown = callIn(replay.rows, listOf("Ljava/util/List;"), "Ljava/util/ArrayList;")
            val text = find(replayMessage)
            val commenter = find(replayCommenter)
            bridge(Ext(DANMAKU, "shown"), shown)
            bridge(Ext(DANMAKU, "offsetOf"), "${comment.type}->${offset.name}:I")
            bridge(Ext(DANMAKU, "commenter"), replay.comment.fieldAfter(", commenter="))
            bridge(Ext(DANMAKU, "commentMessage"), replay.comment.fieldAfter(", message="))
            bridge(Ext(DANMAKU, "commentBody"), text.fieldAfter("ChommentMessageModel(body="))
            // An ArrayList on 32.2.0, a List beside the badges' List on 32.1.0.
            bridge(Ext(DANMAKU, "commentEmotes"), text.fieldAfter(", emoticons="))
            bridge(Ext(DANMAKU, "commenterName"), commenter.fieldAfter(", username="))
            bridge(Ext(DANMAKU, "commenterDisplayName"), commenter.fieldAfter(", displayName="))
            // A replay comment's Twitch emotes (EmoticonModel, whose name R8 keeps) are an id and where the body has it.
            bridge(Ext(DANMAKU, "emoteId"), "$EMOTICON->id:Ljava/lang/String;")
            bridge(Ext(DANMAKU, "emoteStart"), "$EMOTICON->begin:I")
            hook(replay.rows, Hook.ReplaceCalls(shown, Ext(DANMAKU, "replay")))
        }

        applyFeature(Registry.danmakuButton) { danmakuButton(danmakuButtonPlaces) }

        applyFeature(Registry.danmakuTranslate) {
            usesSharedHooks(Registry.danmaku.id)
        }
    }
}
