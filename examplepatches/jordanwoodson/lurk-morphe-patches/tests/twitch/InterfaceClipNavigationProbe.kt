package io.github.jordanwoodson.patches.twitch.clips

import io.github.jordanwoodson.patches.twitch.home.HomeTabs
import io.github.jordanwoodson.patches.twitch.shared.Env
import io.github.jordanwoodson.patches.twitch.shared.Fn
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesFunction
import io.github.jordanwoodson.patches.twitch.shared.HermesMachine
import io.github.jordanwoodson.patches.twitch.shared.JsArray
import io.github.jordanwoodson.patches.twitch.shared.JsObject
import io.github.jordanwoodson.patches.twitch.shared.Opaque
import io.github.jordanwoodson.patches.twitch.shared.Undefined

/**
 * Hide Clips on RN Home, in [patched] (the stock bundle with the edits, or a patched APK's asset): the tab structures
 * through [HomeTabs], then the clip requests that used to select the Clips tab. HermesMachine runs the edited
 * component code that builds useClipDeepLinkSurface's props, that hook from its entry with React doubled, its effects
 * and its handlers, down to the native module call, and compares the props with what the stock code builds. Sites are
 * found by the patch's own finders; the hook's environment slots are whatever its own code assigns.
 */
internal fun verifyClipNavigation(bundle: HermesBundle, patched: ByteArray, stock: ByteArray) {
    val home = HomeTabs(bundle, patched, listOf("following", "live"))
    home.verify()
    val machine = home.machine
    val content = home.content
    val entry = bundle.clipEntry()

    // The native module the callbacks end in, in the React Native namespace of the Discovery module's environment.
    val calls = mutableListOf<List<Any?>>()
    val navigation = JsObject()
    navigation.props["openClip"] = Fn("openClip") { self, args ->
        check(self === navigation && args.size == 2 && args[0] is String && args[1] == "") { "openClip($args) on $self" }
        calls += args
        Undefined
    }
    val moduleEnv = Env(label = "discovery")
    moduleEnv.slots[bundle.reactNativeSlot(content)] = JsObject("NativeModules" to JsObject("TwitchRNHostNavigation" to navigation))
    val componentEnv = Env(moduleEnv)

    // initialClipReady: true whatever the feed has loaded (stock: only with edges).
    val readiness = bundle.clipReadiness(content)
    for (loaded in listOf(false, true)) {
        fun ready(on: HermesMachine): Any? {
            val r = on.opaqueRegisters(content)
            r[readiness.condition] = loaded
            r[readiness.callee] = on.global["Boolean"]
            on.run(content, readiness.call, readiness.call + 5, r, null)
            return r[readiness.ready]
        }
        check(ready(machine) == true) { "initialClipReady with the feed ${if (loaded) "loaded" else "empty"}" }
        check(ready(HermesMachine(bundle, stock)) == loaded) { "stock initialClipReady" }
    }

    // The props block, stock and edited, on the same register values: only openClipDeepLink and its memo dependency differ.
    val block = bundle.clipProps(content, entry)
    check(block.values[ClipProps.KEYS.indexOf("initialClipReady")] == readiness.ready) { "initialClipReady isn't the edited value" }
    val initial = machine.opaqueRegisters(content)
    val slots = (0 until 10).map { content.body[block.start + 52 + 7 * it].toInt() and 255 }
    class Built(val props: JsObject, val cache: JsArray, val registers: Map<Int, Any?>)
    fun build(on: HermesMachine, edited: Boolean): Built {
        val r = initial.toMutableMap()
        val cache = JsArray(MutableList(slots.max() + 1) { on.sentinel })
        r[block.cache] = cache
        r[block.environment] = componentEnv
        if (edited) r.remove(block.free) // The edit's closure register: written before it is read.
        on.run(content, block.start, block.end, r, null)
        return Built(r[block.result] as JsObject, cache, r)
    }
    val before = build(HermesMachine(bundle, stock), false)
    val after = build(machine, true)
    check(after.props.props.keys.toList() == ClipProps.KEYS && before.props.props.keys.toList() == ClipProps.KEYS)
    ClipProps.KEYS.forEachIndexed { i, key ->
        check(before.props[key] === initial[block.values[i]]) { "stock $key" }
        if (i != ClipProps.CALLBACK) check(after.props[key] === before.props[key]) { "$key changed" }
    }
    val nativeEntry = after.props["openClipDeepLink"] as Fn
    check(nativeEntry.id == entry.id && nativeEntry.env === componentEnv) { "openClipDeepLink is $nativeEntry" }
    val dependency = slots[(block.save - 50) / 7]
    slots.dropLast(1).forEach { slot ->
        // The omitted dependency keeps the sentinel, so the block recomputes on every render.
        check(after.cache.items[slot] === if (slot == dependency) machine.sentinel else before.cache.items[slot]) { "memo slot $slot" }
    }
    check(after.cache.items[slots.last()] === after.props && before.cache.items[dependency] === initial[block.values[ClipProps.CALLBACK]])
    check(after.registers.filterKeys { it != block.free && it != block.built && it != block.result && it != block.cache && it != 0 } ==
        before.registers.filterKeys { it != block.free && it != block.built && it != block.result && it != block.cache && it != 0 } +
        mapOf(readiness.undefined to Undefined)) { "the edited props block writes other registers" }

    // A tap on an in-feed clip: the native callback with (slug, seed, metadata).
    check(nativeEntry.call(Undefined, listOf("TappedSlug", "SeedSlug", "metadata")) === Undefined)
    check(calls == listOf(listOf("TappedSlug", ""))) { "tap: $calls" }

    // useClipDeepLinkSurface, rendered with React doubled: refs kept between renders, effects run when their
    // dependencies change.
    val hook = bundle.function("useClipDeepLinkSurface")
    val hookEntry = bundle.clipHookEntry()
    val initialEffect = bundle.initialClipEffect()
    listOf(entry, hookEntry, initialEffect).forEach { validateCallbackMetadata(bundle, it, patched, stock) }
    val refs = mutableListOf<JsObject>()
    var ref = 0
    val effects = mutableListOf<Pair<Fn, List<Any?>>>()
    var previous = listOf<List<Any?>>()
    var handlers: JsObject? = null
    val collapsed = mutableListOf<Unit>()
    machine.names["useRef"] = Fn("useRef") { _, a -> if (ref == refs.size) refs += JsObject("current" to a.getOrElse(0) { Undefined }); refs[ref++] }
    machine.names["useEffectEvent"] = Fn("useEffectEvent") { _, a -> a[0] }
    machine.names["useEffect"] = Fn("useEffect") { _, a -> effects += (a[0] as Fn) to (a[1] as JsArray).items.toList(); Undefined }
    machine.names["useFeedDeepLink"] = Fn("useFeedDeepLink") { _, a -> handlers = a[0] as JsObject; Undefined }
    fun render(slug: Any?): Fn {
        ref = 0
        effects.clear()
        val props = JsObject(LinkedHashMap(ClipProps.KEYS.associateWith { key ->
            when (key) {
                "initialClipSlug" -> slug
                "initialClipReady" -> true
                "openClipDeepLink" -> nativeEntry
                "collapseStoriesShelf" -> Fn(key) { _, _ -> collapsed += Unit; Undefined }
                else -> Fn(key) { _, _ -> Undefined }
            }
        }))
        val result = machine.invoke(hook, Env(label = "module"), props) as Fn
        val now = effects.map { it.second }
        effects.forEachIndexed { i, (effect, dependencies) ->
            val changed = previous.getOrNull(i)?.let { old -> old.size != dependencies.size || old.indices.any { !machine.same(old[it], dependencies[it]) } } ?: true
            if (changed) check(effect.call(Undefined, emptyList()) === Undefined)
        }
        previous = now
        return result
    }

    // An initial clip opens natively, once: not again on a rerender, nor when the effect runs again by itself.
    calls.clear()
    var handler = render("EmptyFeedSlug")
    check(handler.id == hookEntry.id) { "the hook returns $handler" }
    check(effects.map { it.first.id }.contains(initialEffect.id)) { "the initial clip effect isn't registered" }
    render("EmptyFeedSlug")
    repeat(3) { effects.single { it.first.id == initialEffect.id }.first.call(Undefined, emptyList()) }
    check(calls == listOf(listOf("EmptyFeedSlug", ""))) { "initial clip: $calls" }
    check(collapsed.size == 1) { "the stories shelf collapsed ${collapsed.size} times for the initial clip" }
    // No slug, no call.
    for (absent in listOf(Undefined, null, "")) render(absent)
    check(calls.size == 1) { "absent slug: $calls" }
    handler = render("SecondInitialSlug")
    // The hook's handler, and a pending deep-link event (slug, seed, extra) through useFeedDeepLink's handlers.
    check(handler.call(Undefined, listOf("InitialSlug", "SeedSlug", "metadata")) === Undefined)
    val pending = handlers!!["onClipRequested"] as Fn
    check(pending.call(Undefined, listOf("PendingSlug", "SeedSlug")) === Undefined)
    check(pending.call(Undefined, listOf("SurfaceSlug", "SeedSlug", "surface")) === Undefined)
    check(calls == listOf("EmptyFeedSlug", "SecondInitialSlug", "InitialSlug", "PendingSlug", "SurfaceSlug").map { listOf(it, "") }) { "clip requests: $calls" }
    listOf("useRef", "useEffectEvent", "useEffect", "useFeedDeepLink").forEach { machine.names.remove(it) }
}

/**
 * A function the patch rewrote from its entry (to its Ret): every result is in a register the collector traces (not
 * a number or non-pointer register), and every property cache index is one the function has. 255 is only a valid
 * entry in functions with 256 caches; elsewhere it reads past them.
 */
private fun validateCallbackMetadata(bundle: HermesBundle, function: HermesFunction, patched: ByteArray, stock: ByteArray) {
    val header = function.headerOffset
    val readCaches = stock[header + if (function.largeHeader) 32 else 9].toInt() and 255
    val writeCaches = stock[header + if (function.largeHeader) 33 else 10].toInt() and 255
    val firstGeneral = function.numberRegisters + function.nonPointerRegisters
    val code = patched.copyOfRange(function.offset, function.offset + function.body.size)
    var at = 0
    while (true) {
        val opcode = code[at].toInt() and 255
        val operands = HermesMachine.operands(code, at)
        val what = "${function.name} #${function.id} at $at"
        when (opcode) {
            0x34, 0x3b, 0x89, 0x90, 0x6e, 0x6f -> check(operands[0] >= firstGeneral) { "untraced result in $what" }
            0x44, 0x45 -> check(operands[0] >= firstGeneral && operands[2] < readCaches) { "result or read cache in $what" }
            0x4a -> check(operands[2] < writeCaches) { "write cache in $what" }
            0x93, 0xb3, 0xd4 -> Unit
            0x76 -> return
            else -> error("unexpected replacement instruction ${opcode.toString(16)} in $what")
        }
        at += HermesMachine.length(opcode)
    }
}
