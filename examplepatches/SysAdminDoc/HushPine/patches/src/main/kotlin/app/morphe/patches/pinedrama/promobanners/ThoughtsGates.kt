/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.promobanners

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.shared.checkBooleanWhenOn
import app.morphe.patches.pinedrama.shared.isLazyAbRead
import app.morphe.patches.pinedrama.shared.resolveLazyAbGate
import app.morphe.patches.pinedrama.shared.returnBooleanWhenOn
import com.android.tools.smali.dexlib2.iface.Method

internal const val THOUGHTS_SWITCH = "Lapp/morphe/extension/pinedrama/profile/ThoughtsGate;->isOn()Z"

/**
 * The AB key behind writing a Thought (#186): the "Share your thoughts..." prompt on your own
 * profile and the composer it opens. Its default is 1, so an account without it has been sent 0.
 */
internal const val THOUGHTS_PUBLISH_KEY = "story_note_enable_publish"

/**
 * The AB key behind seeing Thoughts (#186): the bubble above a profile picture and the Thoughts
 * row in the inbox. Same default and same shape as [THOUGHTS_PUBLISH_KEY].
 */
internal const val THOUGHTS_CONSUMPTION_KEY = "story_note_enable_consumption"

private const val THOUGHTS_WHAT = "Turn on Thoughts"

/**
 * PineDrama's two Thoughts gates, `X.0Yo9.LIZ()` (publish) and `X.0Gup.LIZ()` (consumption) on
 * 47.5.3, and `X.07fW.LIZ()` (publish) alone on 48.2.3 (see [THOUGHTS_CONSUMPTION_INLINED]).
 * Each is a static no-argument boolean on a class of its own that reads its key's lazy
 * value and answers yes when it is 1 and the account's Stories experiment (tt_story2_exp) is
 * above 0. Every Thoughts surface asks one of the two, directly or through the helper that ORs
 * them with the two redesign gates, so these are the whole switch. The Under 16 and account type
 * check that sits beside them is PineDrama's and is left alone.
 */
internal class ThoughtsGates(val publish: MutableMethod, val consumption: MutableMethod?)

/**
 * Builds where R8 inlined the consumption gate into its readers, so no method of the gate's shape
 * reads [THOUGHTS_CONSUMPTION_KEY]. On 48.2.3 its lazy value sits alone in a class with no getter,
 * and its only two readers, the helper that ORs the gates and the profile picture's onViewCreated,
 * both ask the publish gate first and skip the consumption read when it says yes. The publish gate
 * is the whole switch there. ProfileThoughtsAnchorsTest holds every reader of the key to that on
 * each build listed here, and holds every other declared build to having the gate.
 */
internal val THOUGHTS_CONSUMPTION_INLINED = setOf("48.2.3")

/** A Thoughts gate's shape: a no-argument boolean that reads its key's lazy value. */
internal fun isThoughtsGate(method: Method): Boolean =
    method.returnType == "Z" && method.parameterTypes.none() && method.isLazyAbRead()

private fun BytecodePatchContext.resolveThoughtsGate(key: String): MutableMethod =
    resolveLazyAbGate(THOUGHTS_WHAT, key) { method, _ -> isThoughtsGate(method) }

/** Both gates, checked for the hook before either is written. Throws when either is missing. */
context(patchContext: BytecodePatchContext)
internal fun resolveThoughtsGates(): ThoughtsGates {
    val publish = patchContext.resolveThoughtsGate(THOUGHTS_PUBLISH_KEY)
    val consumption = if (patchContext.packageMetadata.versionName in THOUGHTS_CONSUMPTION_INLINED) {
        null
    } else {
        patchContext.resolveThoughtsGate(THOUGHTS_CONSUMPTION_KEY)
    }
    if (consumption != null && publish.definingClass == consumption.definingClass && publish.name == consumption.name) {
        throw PatchException("$THOUGHTS_WHAT: both keys led to ${publish.definingClass}->${publish.name}")
    }
    publish.checkBooleanWhenOn(THOUGHTS_WHAT)
    consumption?.checkBooleanWhenOn(THOUGHTS_WHAT)
    return ThoughtsGates(publish, consumption)
}

/**
 * With the switch on both gates answer yes, and with it off, or while HushPine is paused, PineDrama
 * reads its own values. Whether a Thought written this way posts is still up to PineDrama's servers.
 */
context(patchContext: BytecodePatchContext)
internal fun ThoughtsGates.installThoughtsSwitch() {
    publish.returnBooleanWhenOn(THOUGHTS_WHAT, THOUGHTS_SWITCH, true)
    consumption?.returnBooleanWhenOn(THOUGHTS_WHAT, THOUGHTS_SWITCH, true)
}
