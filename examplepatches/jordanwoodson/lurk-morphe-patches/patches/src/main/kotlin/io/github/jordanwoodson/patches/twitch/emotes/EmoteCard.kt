package io.github.jordanwoodson.patches.twitch.emotes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.localCount
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.twitch.chat.printedField
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val CARD = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchEmoteCard;"
private const val CONTENT = "Landroidx/constraintlayout/widget/ConstraintLayout;"

/**
 * Favorite emotes in Twitch's own emote card (issue 112), which opens for a signed-in viewer who taps one of Twitch's
 * emotes in chat. Its view delegate draws a state: loading, failed, or loaded with the emote's model. The hook runs
 * before each drawing with the view that holds the loaded card's rows, and the bridges read the model.
 */
internal fun BytecodePatchContext.hookEmoteCard() {
    val loaded = EmoteCardLoadedFingerprint.twitchMatch("loaded emote card").method
    val state = loaded.definingClass
    val model = loaded.printedField(", emoteCardModel=")
    bridge(CARD, "emote", """
        instance-of v0, p0, $state
        if-eqz v0, :none
        check-cast p0, $state
        iget-object p0, p0, $model
        return-object p0
        :none
        const/4 p0, 0x0
        return-object p0
    """, locals = 1)

    // Both models, a channel's emote and any other, answer the getters of one base class.
    val generic = GenericEmoteCardModelFingerprint.twitchMatch("emote card model").classDef
    val channel = ChannelEmoteCardModelFingerprint.twitchMatch("channel emote card model").method
    if (generic.superclass != model.type || classDefBy(channel.definingClass).superclass != model.type) {
        throw PatchException("Twitch: the emote card's models have no common class")
    }
    for ((name, argument) in listOf("id" to 0, "code" to 1, "asset" to 2)) {
        val getter = emoteGetter(generic.type, argument, arguments = 4)
        val own = emoteGetter(channel.definingClass, argument, arguments = 6)
        if (own.name != getter.name || (argument < 2) != (getter.returnType == "Ljava/lang/String;")) {
            throw PatchException("Twitch: unexpected emote card getters")
        }
        bridge(CARD, name, """
            check-cast p0, ${model.type}
            invoke-virtual { p0 }, ${model.type}->${getter.name}()${getter.returnType}
            move-result-object p0
            return-object p0
        """)
    }

    val kind = channel.printedField(", emoteCardType=")
    val subscriber = SubscriberEmoteFingerprint.twitchMatch("subscriber emote").classDef
    if (subscriber.superclass != kind.type) throw PatchException("Twitch: a subscriber emote is no emote card type")
    bridge(CARD, "needsSubscription", """
        instance-of v0, p0, ${channel.definingClass}
        if-eqz v0, :no
        check-cast p0, ${channel.definingClass}
        iget-object p0, p0, $kind
        instance-of v0, p0, ${subscriber.type}
        :no
        return v0
    """, locals = 1)
    val status = loaded.printedField(", subscriptionStatus=")
    val subscribed = SubscribedFingerprint.twitchMatch("subscribed at the emote's tier").classDef
    if (subscribed.superclass != status.type) throw PatchException("Twitch: the emote card's subscription status changed")
    bridge(CARD, "subscribed", """
        instance-of v0, p0, $state
        if-eqz v0, :no
        check-cast p0, $state
        iget-object p0, p0, $status
        instance-of v0, p0, ${subscribed.type}
        :no
        return v0
    """, locals = 1)

    // The view delegate: it draws the state's base class and has one ConstraintLayout, the loaded card's content.
    val base = classDefBy(state).superclass!!
    val draw = Fingerprint(
        returnType = "V", parameters = listOf(base),
        custom = { _, classDef -> classDef.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/RxViewDelegate;" },
    ).twitchMatch("emote card view")
    val content = draw.classDef.fields.singleOrNull { it.type == CONTENT }
        ?: throw PatchException("Twitch: the emote card's content view changed")
    Locators.record("twitch.emote_card.content", "${content.definingClass}->${content.name}:$CONTENT")
    draw.method.apply {
        val argument = argumentRegister(0, base)
        if (localCount() < 1 || argument > 15) throw PatchException("Twitch: no register for the emote card hook")
        addInstructions(0, """
            iget-object v0, v${parameterRegister(0)}, ${content.definingClass}->${content.name}:$CONTENT
            invoke-static { v0, v$argument }, $CARD->shown(Landroid/view/View;Ljava/lang/Object;)V
        """)
    }
}
