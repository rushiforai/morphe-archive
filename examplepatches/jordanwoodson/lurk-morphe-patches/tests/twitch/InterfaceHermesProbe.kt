package io.github.jordanwoodson.patches.twitch.clips

import io.github.jordanwoodson.patches.twitch.home.hideHomeLiveTab
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesMachine
import io.github.jordanwoodson.patches.twitch.shared.JsObject
import io.github.jordanwoodson.patches.twitch.shared.Opaque
import io.github.jordanwoodson.patches.twitch.shared.Undefined
import java.io.File
import java.security.MessageDigest

/**
 * Exercises production transforms on the pinned stock asset; Android/RN runtime is tested separately.
 * Usage: InterfaceHermesProbeKt <stock bundle> <patched bundle out> <manifest out> [a patched APK's bundle]
 */
fun main(args: Array<String>) {
    val stock = File(args[0]).readBytes()
    val bundle = HermesBundle(stock)
    val subscribeStock = bundle.function("SubscribeButton").body
    bundle.hideClipDiscoveryTabs()
    bundle.hideHomeLiveTab()
    bundle.hideBitsInterface()
    bundle.hideSubscriptionInterface()
    check(bundle.edits.map { it.key }.toSet() == setOf("hide_clips", "hide_home_live", "hide_tipping", "hide_subscription_upsells"))
    val patched = bundle.preview()
    verifyClipNavigation(bundle, patched, stock)
    println("PASS: emitted Clips model, tab row, pager children, initial selection, index comparisons, and the clip props, hook, " +
        "effects and handlers down to the native clip call")
    check(patched.size == stock.size)
    val restore = patched.copyOf()
    bundle.edits.forEach { it.original.copyInto(restore, it.offset) }
    MessageDigest.getInstance("SHA-1").digest(restore.copyOfRange(0, restore.size - 20)).copyInto(restore, restore.size - 20)
    check(restore.contentEquals(stock))

    // SubscribeButton's three return paths (text, icon and primary button), each through its injected guard: a
    // subscriber gets the very element the path computed, or the one its memo cache held; anyone else gets null.
    val subscribe = bundle.function("SubscribeButton")
    val machine = HermesMachine(bundle, patched)
    val results = bundle.subscribeResults(subscribe)
    check(results.size == 3) { "SubscribeButton has ${results.size} return paths" }
    val body = patched.copyOfRange(subscribe.offset, subscribe.offset + subscribe.body.size)
    for (result in results) for (subscribed in listOf(false, true)) for (cacheHit in listOf(false, true)) {
        val element = Opaque("element")
        val r = mutableMapOf<Int, Any?>(result.element to element)
        // The cache-hit jump lands after the element copy, with the cached element in the output register.
        val jump = HermesMachine.operands(body, result.jump)[0]
        check(result.jump + jump == result.save + 3) { "cache-hit jump at ${result.jump.toString(16)} lands at ${(result.jump + jump).toString(16)}" }
        if (cacheHit) r[subscribeStock[result.save + 15].toInt() and 255] = element // The path's output register.
        val returned = machine.run(subscribe, if (cacheHit) result.jump else result.save, -1, r, null,
            listOf(JsObject("isSubscribed" to subscribed)))
        check(if (subscribed) returned === element else returned == null) { "guard at ${result.save.toString(16)} returns $returned" }
        check(returned !== Undefined)
    }
    // Everything before the first edit, the hook setup and the subscription status read among it, is Twitch's.
    val first = bundle.edits.filter { it.functionId == subscribe.id }.minOf { it.offset - subscribe.offset }
    check(first > 0 && body.copyOfRange(0, first).contentEquals(subscribeStock.copyOfRange(0, first)))
    check(bundle.edits.none { edit -> bundle.functions[edit.functionId].name in setOf("CheerPart", "onSubscriptionEvent", "onSubscriptionGiftEvent", "onFirstCheerEvent", "feedNavMedium") })
    File(args[1]).writeBytes(patched)
    File(args[2]).writeText(bundle.manifest())
    if (args.size > 3) {
        val actual = File(args[3]).readBytes()
        bundle.edits.forEach { edit ->
            check(actual.copyOfRange(edit.offset, edit.offset + edit.replacement.size)
                .contentEquals(if (edit.defaultEnabled) edit.replacement else edit.original))
        }
        verifyClipNavigation(bundle, actual, stock)
        println("PASS: actual APK asset contains every UI transform and passes the caller probe")
    }
    println("PASS: UI Hermes transforms, twelve subscribed output/cache cases, hook preservation and exact restoration")
}
