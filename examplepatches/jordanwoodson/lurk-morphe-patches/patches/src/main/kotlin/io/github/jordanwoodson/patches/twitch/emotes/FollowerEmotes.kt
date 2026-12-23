package io.github.jordanwoodson.patches.twitch.emotes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.thisRegister
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.requireKept
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val FOLLOWER_EMOTES = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchFollowerEmotes;"
private const val CHAT_STATE =
    "Ltv/twitch/android/shared/messageinput/impl/chatrestrictions/ChatRestrictionsState;"
private const val CHANNEL_INFO = "Ltv/twitch/android/models/channel/ChannelInfo;"
private const val OPTIONAL = "Ltv/twitch/android/util/Optional;"
private const val OBJECT = "Ljava/lang/Object;"

/**
 * The presenter combines the viewer's own sets with the channel's two locked ones in a Function3 case, whose
 * arguments are cast at its start: the list of own sets, then the Optional with the follower set, then the one with
 * the subscriber sets. The distances leave room for the hook [hookEmotePicker] puts after the list.
 */
private fun pickerSetsFingerprint(pickerType: String) = Fingerprint(
    name = "invoke", returnType = OBJECT, parameters = listOf(OBJECT, OBJECT, OBJECT),
    filters = listOf(
        checkCast(pickerType),
        checkCast(TUID, MatchAfterWithin(2)),
        checkCast("Ljava/util/List;", MatchAfterWithin(6)),
        checkCast(OPTIONAL, MatchAfterWithin(4)),
        checkCast(OPTIONAL, MatchAfterWithin(2)),
    ),
)

/**
 * Follower emotes in the native picker (issue 80, part of Use native player). The chat input's state says whether the
 * viewer follows the open channel; for a follower, the channel's follower set joins the viewer's own sets, which is
 * how the presenter knows an emote is unlocked. The subscriber sets are never touched.
 */
internal fun BytecodePatchContext.hookFollowerEmotes() {
    // The state is an immutable object: every follow, unfollow and answer of Twitch's makes a new one, always
    // through this constructor (the other two, with defaults, call it).
    val state = mutableClassDefBy(CHAT_STATE)
    val constructor = state.methods.filter { method ->
        method.name == "<init>" && method.parameterTypes.none { it.toString().endsWith("/DefaultConstructorMarker;") }
    }.maxByOrNull { it.parameterTypes.size } ?: throw PatchException("Twitch: the chat input's state has no constructor")
    constructor.apply {
        val returns = implementation!!.instructions.toList().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        val end = returns.singleOrNull()?.index
            ?: throw PatchException("Twitch: the chat input's state constructor has ${returns.size} returns")
        requireNotBranchTarget(end, "chat input state")
        addInstructions(end, invokeStatic("$FOLLOWER_EMOTES->chatState($OBJECT)V", thisRegister()))
    }
    bridge(FOLLOWER_EMOTES, "stateChannel", """
        check-cast p0, $CHAT_STATE
        invoke-virtual { p0 }, $CHAT_STATE->getChannelInfo()$CHANNEL_INFO
        move-result-object p0
        if-eqz p0, :none
        invoke-interface { p0 }, $CHANNEL_INFO->getTuid()$TUID
        move-result-object p0
        :none
        return-object p0
    """)
    bridge(FOLLOWER_EMOTES, "stateFollowing", """
        check-cast p0, $CHAT_STATE
        invoke-virtual { p0 }, $CHAT_STATE->getUserIsFollowing()Z
        move-result p0
        return p0
    """)
    bridge(FOLLOWER_EMOTES, "stateFollowedAt", """
        check-cast p0, $CHAT_STATE
        invoke-virtual { p0 }, $CHAT_STATE->getFollowedAt()J
        move-result-wide v0
        invoke-static { v0, v1 }, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object p0
        return-object p0
    """, locals = 2)

    val picker = EmotePickerFingerprint.twitchMatch("emote picker presenter").classDef
    val sets = pickerSetsFingerprint(picker.type).twitchMatch("follower emote picker sets")
    sets.method.apply {
        val (channelCast, listCast, followerCast) = sets.instructionMatches.slice(1..3)
        val last = sets.instructionMatches[4].index
        val channel = (channelCast.instruction as OneRegisterInstruction).registerA
        val list = (listCast.instruction as OneRegisterInstruction).registerA
        val follower = (followerCast.instruction as OneRegisterInstruction).registerA
        val insert = last + 1
        requireKept(channelCast.index, insert, channel, "follower emotes channel")
        requireKept(followerCast.index, insert, follower, "follower emotes set")
        requireNotBranchTarget(insert, "follower emotes")
        addInstructions(insert, """
            ${invokeStatic("$FOLLOWER_EMOTES->ownedSets(Ljava/util/List;$OBJECT$OBJECT)Ljava/util/List;", list, channel, follower)}
            move-result-object v$list
        """)
    }

    val held = classDefBy(OPTIONAL).fields.singleOrNull {
        it.type == OBJECT && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("Twitch: an Optional no longer holds one object")
    bridge(FOLLOWER_EMOTES, "value", "check-cast p0, $OPTIONAL\niget-object p0, p0, $OPTIONAL->${held.name}:$OBJECT\nreturn-object p0")
    val setClass = OwnerEmoteSetFingerprint.twitchMatch("owner emote set").classDef
    bridge(FOLLOWER_EMOTES, "isOwnerSet", "instance-of p0, p0, ${setClass.type}\nreturn p0")
    val base = setClass.superclass!!
    val emotes = classDefBy(base).methods.singleOrNull { it.returnType == "Ljava/util/List;" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("Twitch: an emote set no longer lists its emotes")
    bridge(FOLLOWER_EMOTES, "setEmotes",
        "check-cast p0, $base\ninvoke-virtual { p0 }, $base->${emotes.name}()Ljava/util/List;\nmove-result-object p0\nreturn-object p0")
    val emoteType = ClientEmoteFingerprint.twitchMatch("client emote class").classDef
    val kind = emoteGetter(emoteType.type, 5)
    bridge(FOLLOWER_EMOTES, "emoteType", """
        check-cast p0, ${emoteType.superclass}
        invoke-virtual { p0 }, ${emoteType.superclass}->${kind.name}()${kind.returnType}
        move-result-object p0
        return-object p0
    """)
    // For the probe: the class that turns Twitch's answers and follow events into that state.
    Locators.record("twitch.follower_emotes.state", CHAT_STATE)
}
