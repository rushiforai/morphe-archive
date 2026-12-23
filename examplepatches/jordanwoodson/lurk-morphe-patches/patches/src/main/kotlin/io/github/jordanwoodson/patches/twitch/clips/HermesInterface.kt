package io.github.jordanwoodson.patches.twitch.clips

import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesFunction
import io.github.jordanwoodson.patches.twitch.shared.HermesMatch
import io.github.jordanwoodson.patches.twitch.shared.hex

/** Keep the home pager and tab bar on the same following/live tab source. */
internal fun HermesBundle.hideClipDiscoveryTabs() {
    // The original hook still localizes labels and runs all hooks. Only its final array excludes
    // the Clips object; its memo cache may retain that unused object without changing tab indexes.
    // Only the array's length and its third entry change, so Hide Live tab (home/HermesHomeTabs.kt) can replace the
    // first two on its own. The register the third entry's bytes load undefined into is free there.
    val tabs = function("useFeedTabs")
    val row = feedTabRow(tabs)
    replaceAt(tabs, "hide_clips", row.at, row.bytes("09 array 03 00"), row.bytes("09 array 02 00"))
    replaceAt(tabs, "hide_clips", row.at + 12, row.bytes("5a array clips 02"), row.bytes("93 number 93 number"))

    // The chrome hook is not the pager's model. Remove the same key before Object.keys builds
    // exported TABS; following/live retain indexes 0/1. Its numeric sort is then redundant.
    // The 32 bytes from the read of Object up to the store into TABS: its keys, their sort closure and its call. They
    // become `delete FEED_TAB_INDEX.clips`, the keys, and a move into the register that is stored.
    val model = feedTabModel()
    val code = model.match
    replaceAt(model.function, "hide_clips", model.keys, model.function.body.copyOfRange(model.keys, model.keys + 32),
        code.bytes("90 scratch ${id16("clips")} 63 scratch index scratch 00 ${model.readKeys} 10 result list 93 undefined 93 undefined"))

    // DiscoveryFeedContent's pager children, the Following, Live and Clips pages: two entries instead.
    val content = function("DiscoveryFeedContent")
    val pager = pagerChildren(content)
    val children = "%02x".format(pager.array)
    replaceAt(content, "hide_clips", pager.first, hex("09 $children 03 00"), hex("09 $children 02 00"))
    // Skip creation and insertion of ClipsFeedPage. The first two children, parent JSX call,
    // scroll ranges and initial selection now all use the same two-entry TABS model. Nothing
    // outside the skipped range jumps into it, and it writes none of the registers read after it.
    // After `children[1] = page`, the clips page's first instruction (GetByIdShort jsx) becomes a long jump to the
    // parent props after the third child. Hide Live tab jumps from the Live page to the same instruction.
    replaceAt(content, "hide_clips", pager.clips, content.body.copyOfRange(pager.clips, pager.clips + 5),
        hex("b0") + address(pager.props - pager.clips))

    // Explicit in-feed clip requests use Twitch's existing native clip pager instead. The
    // original t86 callback selected index 2 before injecting a clip, which is no longer valid.
    val entry = clipEntry()
    if (entry.body.size != 71 || entry.frameSize < 6 || entry.numberRegisters + entry.nonPointerRegisters > 2)
        throw PatchException("Twitch: unexpected explicit clip callback registers")
    fun get(dst: Int, src: Int, cache: Int, property: String): ByteArray {
        val id = stringId(property)
        if (id !in 0..65535) throw PatchException("Twitch: native clip property exceeds instruction width")
        return byteArrayOf(0x45, dst.toByte(), src.toByte(), cache.toByte(), id.toByte(), (id ushr 8).toByte())
    }
    val empty = stringId("")
    // The Discovery module's React Native namespace, one environment above the component's.
    val native = hex("34 02 01 3b 02 02 %02x".format(reactNativeSlot(content))) +
        get(2, 2, 0, "NativeModules") + get(2, 2, 1, "TwitchRNHostNavigation") +
        // A read cache index must be below the function's cache size (2 here): 255 would read past it.
        get(3, 2, 1, "openClip") + hex("89 04 01") +
        byteArrayOf(0x90.toByte(), 5, empty.toByte(), (empty ushr 8).toByte()) +
        hex("6f 03 03 02 04 05 93 00 76 00")
    replace(entry, "hide_clips", entry.body, native.copyOf(entry.body.size))

    // The native pager fetches the requested slug itself. The old readiness gate waited for
    // Home feed edges, which could remain empty after falling back from initialTab=clips.
    // The effect still requires a non-empty initialClipSlug and deduplicates it through its ref.
    // `ready = Boolean(clipSlug && !loading && edges.length > 0)`: Not; JmpFalse; GetByIdShort length; Greater; then
    // the Call2 of Boolean, which becomes LoadConstTrue in its result register.
    val body = content.body
    val readiness = clipReadiness(content)
    val undefined = "%02x".format(readiness.undefined)
    val ready = "%02x".format(readiness.ready)
    replaceAt(content, "hide_clips", readiness.call, body.copyOfRange(readiness.call, readiness.call + 5), hex("95 $ready 10 $ready $ready"))

    // Give initial clipSlug effects and pending deep-link events the same native callback.
    // Omit one memo dependency save, so this small props block recomputes safely.
    val block = clipProps(content, entry)
    val props = body.copyOfRange(block.start, block.end)
    val updatedProps = props.copyOf()
    updatedProps[10 + 4 * ClipProps.CALLBACK + 2] = block.free.toByte()
    val closure = byteArrayOf(0x84.toByte(), block.free.toByte(), block.environment.toByte(), entry.id.toByte(), (entry.id ushr 8).toByte())
    replaceAt(content, "hide_clips", block.start, props, closure + updatedProps.copyOfRange(0, block.save) +
        updatedProps.copyOfRange(block.save + 7, updatedProps.size) + hex("93 $undefined"))

    // The former hook handler awaited the in-feed data injector then scrolled that page.
    // Its replacement delegates once and returns undefined, matching all fire-and-forget callers.
    val hookEntry = clipHookEntry()
    if (hookEntry.body.size != 75) throw PatchException("Twitch: unexpected clip hook callback")
    replace(hookEntry, "hide_clips", hookEntry.body,
        hex("34 02 00 3b 02 02 03 89 03 01 93 01 6e 02 02 01 03 76 01").copyOf(hookEntry.body.size))

    // Initial params were previously injected by the feed query. Open them through the native
    // callback once; keep the existing slug/ref checks so ordinary rerenders do not reopen it.
    val initial = initialClipEffect()
    if (initial.body.size != 50) throw PatchException("Twitch: unexpected initial clip effect")
    val initialBody = hex("93 00 34 01 00 3b 03 01 00 b3 1f 03 3b 02 01 08 44 04 02 00 ${id8("current")} d4 13 04 03 " +
        "4a 02 03 00 ${id16("current")} 3b 01 01 03 6e 01 01 00 03 76 00")
        .copyOf(initial.body.size)
    replace(initial, "hide_clips", initial.body, initialBody)
}

/**
 * DiscoveryFeedContent's pager children, `[FollowingPage, LiveFeedPage, ClipsFeedPage]`, each inside a ThemeRegion
 * since 32.3.0: `NewArray array, 3` and `array[0] = value` at [first]; then each page's ThemeRegion is built into
 * `value` by a jsx call (its child, the page itself, by a call inside that) and stored, `array[1] = value`
 * at [second] and `array[2] = value` at [third], which the pager's props follow. The registers are the compiler's
 * for the version at hand and are read from the instructions.
 */
internal class PagerChildren(val first: Int, val second: Int, val third: Int, val array: Int, val value: Int,
                             val parent: Int, val slot: Int) {
    /** The Live page's first instruction, GetByIdShort jsx. */
    val live get() = first + 8
    /** The Clips page's first instruction, the same read. */
    val clips get() = second + 4
    /** The pager's props, after the last child: PutOwnBySlotIdx [parent], [array], [slot] (its children). */
    val props get() = third + 4
}

internal fun HermesBundle.pagerChildren(content: HermesFunction): PagerChildren {
    val body = content.body
    val first = findWild(content, "09 ?? 03 00 5a ?? ?? 00 44 ?? ?? ff ${id8("jsx")}")
    val array = body[first + 1].toInt() and 255
    val value = body[first + 6].toInt() and 255
    if ((body[first + 5].toInt() and 255) != array) throw PatchException("Twitch: unexpected pager children array")
    val store = "5a %02x %02x".format(array, value)
    val second = find(content, hex("$store 01") + body.copyOfRange(first + 8, first + 13))
    val third = findWild(content, "$store 02 52 ?? %02x ??".format(array))
    if (!(first < second && second < third)) throw PatchException("Twitch: unexpected pager children order")
    // The Live and Clips pages each start GetByIdShort jsx; GetByIndex; Call2; GetById component, module, ThemeRegion.
    val region = hex(id16("ThemeRegion"))
    for (page in listOf(first + 8, second + 4)) {
        if ((body[page + 14].toInt() and 255) != 0x45 || body[page + 18] != region[0] || body[page + 19] != region[1]) {
            throw PatchException("Twitch: unexpected pager page wrapper")
        }
    }
    return PagerChildren(first, second, third, array, value, body[third + 5].toInt() and 255, body[third + 7].toInt() and 255)
}

/** A 32-bit little-endian jump displacement or string ID. */
internal fun address(value: Int) = ByteArray(4) { i -> (value ushr (8 * i)).toByte() }

/**
 * useFeedTabs' `[following, live, clips]` at [HermesMatch.at]: NewArray and one DefineOwnInDenseArray per tab, then the
 * memo saves of the three tabs and the array, and its return. `number`, the saves' slot register, is free until them.
 */
internal fun HermesBundle.feedTabRow(tabs: HermesFunction): HermesMatch =
    match(tabs, "09 array 03 00 5a array following 00 5a array live 01 5a array clips 02 " +
        "8b number ?? 60 cache number following 8b number ?? 60 cache number live 8b number ?? 60 cache number clips " +
        "8b number ?? 60 cache number array 10 result array 76 result")

/**
 * The module function that defines the Home tabs, from its export of useFeedTabs to its end:
 * `FEED_TAB_INDEX = {following: 0, live: 1, clips: 2}` at [literal] and `TABS = Object.keys(FEED_TAB_INDEX).sort(...)`
 * at [keys]. `scratch` held useFeedTabs' closure, which nothing after [keys] reads.
 */
internal class FeedTabModel(val match: HermesMatch, val readKeys: String) {
    val function get() = match.function
    val literal get() = match.at + 25
    val keys get() = literal + 20
}

internal fun HermesBundle.feedTabModel(): FeedTabModel {
    val readKeys = "48 object global objectCache ${id16("Object")} 44 keys object keysCache ${id8("keys")} 6e list keys object index"
    val match = matchAnywhere("84 scratch env ?? ?? 4a exports scratch ?? ${id16("useFeedTabs")} " +
        "5e ?? ?? ?? 6e ?? ?? undefined ?? 6e ?? ?? undefined ?? " +
        "02 index ?? ?? ?? ?? ?? ?? ?? ?? 4a exports index ?? ${id16("FEED_TAB_INDEX")} 37 env ?? index $readKeys " +
        "45 sort list ?? ${id16("sort")} 84 compare env ?? ?? 6e result sort list compare 4a exports result ?? ${id16("TABS")} 76 undefined")
    if (match["scratch"] in listOf("env", "exports", "undefined", "index", "global", "object", "keys", "list", "result").map { match[it] }) {
        throw PatchException("Twitch: no free register for TABS")
    }
    return FeedTabModel(match, readKeys)
}

/**
 * The slot of the Discovery module's environment that holds the React Native namespace: the one
 * DiscoveryFeedContent reads `useWindowDimensions` from, through its parent environment.
 */
internal fun HermesBundle.reactNativeSlot(content: HermesFunction): Int {
    val body = content.body
    if ((body[0].toInt() and 255) != 0x34 || body[2].toInt() != 0) throw PatchException("Twitch: unexpected feed prologue")
    val at = findWild(content, "3b ?? %02x ?? 45 ?? ?? ?? ${id16("useWindowDimensions")}".format(body[1].toInt() and 255))
    if (body[at + 6] != body[at + 1]) throw PatchException("Twitch: unexpected React Native namespace read")
    return body[at + 3].toInt() and 255
}

/** The stock in-feed clip callback, which selected the Clips tab (`FEED_TAB_INDEX.clips`) and injected the clip. */
internal fun HermesBundle.clipEntry(): HermesFunction =
    matchAnywhere("45 index module ?? ${id16("FEED_TAB_INDEX")} 45 clips index ?? ${id16("clips")} 96").function

/** useClipDeepLinkSurface's handler, which awaited the stock callback (environment slot 3) and scrolled the page. */
internal fun HermesBundle.clipHookEntry(): HermesFunction =
    matchAnywhere("3b callback env 03 70 promise callback undefined ?? ?? ?? 44 ?? promise ?? ${id8("then")}").function

/** useClipDeepLinkSurface's effect for an initial clip slug (slot 0), once ready (slot 1), deduplicated by a ref (slot 8). */
internal fun HermesBundle.initialClipEffect(): HermesFunction =
    matchAnywhere("34 env 00 3b slug env 00 b3 ?? slug 3b ready env 01 b3 ?? ready 3b ref env 08 44 opened ref ?? ${id8("current")} " +
        "d4 ?? opened slug").function

/**
 * DiscoveryFeedContent's `ready = Boolean(clipSlug && !loading && edges.length > 0)`: Not; JmpFalse; GetByIdShort
 * length; Greater; then at [call] the Call2 of Boolean, with its result in [ready] and `this` in [undefined], the
 * function's undefined register.
 */
internal class ClipReadiness(val call: Int, val ready: Int, val callee: Int, val undefined: Int, val condition: Int)

internal fun HermesBundle.clipReadiness(content: HermesFunction): ClipReadiness {
    val body = content.body
    fun u8(at: Int) = body[at].toInt() and 255
    val gate = findWild(content, "13 ?? ?? b3 0c ?? 44 ?? ?? ?? ${id8("length")} 1c ?? ?? ?? 6e ?? ?? ?? ??")
    val call = gate + 15
    val condition = u8(gate + 1)
    if (u8(gate + 5) != condition || u8(gate + 12) != condition || u8(gate + 13) != u8(gate + 7) || u8(call + 4) != condition) {
        throw PatchException("Twitch: unexpected clip readiness check")
    }
    findWild(content, "48 %02x ?? ?? ${id16("Boolean")}".format(u8(call + 2))) // The callee register holds the global Boolean.
    return ClipReadiness(call, u8(call + 1), u8(call + 2), u8(call + 3), condition)
}

/**
 * DiscoveryFeedContent's props for useClipDeepLinkSurface, [start] until [end]: NewObjectWithBufferLong into [built],
 * ten PutOwnBySlotIdx (from [values], in the order of [KEYS]), ten memo saves into [cache] (LoadConstUInt8 slot;
 * PutByValLoose) and a Mov into [result]. [save], from [start], is the save of the dependency openClipDeepLink.
 * Just after the block, Twitch reads the callback from memo slot 256 into [free], or creates it in the
 * component's function [environment] and moves it into [free]. Both paths overwrite it before use.
 */
internal class ClipProps(val start: Int, val built: Int, val values: List<Int>, val cache: Int, val save: Int,
                         val result: Int, val free: Int, val environment: Int) {
    val end get() = start + 123

    companion object {
        val KEYS = listOf("initialClipSlug", "initialClipReady", "collapseStoriesShelf", "onTabRequested",
            "onSubfeedRequested", "onEntrySurfaceRequested", "onEntry", "openClipDeepLink", "setActiveIndex", "scrollToTop")
        /** openClipDeepLink's place in [KEYS]. */
        const val CALLBACK = 7
    }
}

internal fun HermesBundle.clipProps(content: HermesFunction, entry: HermesFunction): ClipProps {
    val body = content.body
    fun u8(at: Int) = body[at].toInt() and 255
    val shape = objectShape(*ClipProps.KEYS.toTypedArray())
    val props = match(content, "02 built " + (0..3).joinToString(" ") { "%02x".format((shape ushr (8 * it)) and 255) } + " ?? ?? ?? ?? " +
        (0..9).joinToString(" ") { "52 built value$it %02x".format(it) } + " " +
        (0..9).joinToString(" ") { "8b number ?? 60 cache number memo$it" } + " 10 result built")
    val values = (0..9).map { props["value$it"] }
    val callback = values[ClipProps.CALLBACK]
    val save = (0 until 9).filter { props["memo$it"] == callback }.map { 50 + 7 * it }.singleOrNull()
        ?: throw PatchException("Twitch: missing clip props memo dependency")
    val entryId = "%02x %02x".format(entry.id and 255, entry.id ushr 8)
    if (entry.id > 65535) throw PatchException("Twitch: the clip callback's ID exceeds CreateClosure's width")
    // Slot 256 needs LoadConstInt + GetByVal. CreateClosure reuses the props register,
    // so only the shared destination of GetByVal and Mov is available for the edit.
    val stock = match(content, "8c number 00 01 00 00 5d free cache number af 1b 84 built environment $entryId " +
        "8b number ff 60 cache number ?? 8c number 00 01 00 00 60 cache number built 10 free built")
    val free = stock["free"]
    val environment = stock["environment"]
    val start = props.at
    if (stock.at != start + 155 || u8(3) != 0x40 || u8(4) != environment ||
        listOf("number", "cache", "built").any { stock[it] != props[it] } ||
        free in values || free in listOf("number", "built", "cache", "result").map { props[it] } || free == environment) {
        throw PatchException("Twitch: unexpected clip callback registers")
    }
    return ClipProps(start, props["built"], values, props["cache"], save, props["result"], free, environment)
}

/**
 * Clip shelves in the Home feeds, such as "Clips for you" on the Live tab (issue 89). FeedShelfContainer already
 * renders nothing for a shelf without items, after all of its hooks: `if (items.length === 0) return null; if
 * (x == null) return null`. The second check becomes a jump to a stub that makes the same check and also returns
 * null when the first item is a FeedClip, so every hook still runs and a recycled feed cell keeps its hook order.
 * The stub lives in the shelf's title code, whose "Clips for you" fallback no clip shelf reaches any more: the
 * title is now the shelf's own.
 */
internal fun HermesBundle.hideClipShelves() {
    val shelf = function("FeedShelfContainer")
    val body = shelf.body
    fun u8(at: Int) = body[at].toInt() and 255
    fun s32(at: Int) = (0..3).fold(0) { value, i -> value or (u8(at + i) shl (8 * i)) }

    // `title = node.title || (isAllClips(items) ? formatMessage("Clips for you") : undefined)`, from the
    // GetByIdShort of title up to the fallbackText read, 42 bytes: GetByIdShort test, node, title; JmpTrue test;
    // LoadConstUndefined heading; JmpFalse; GetByIdShort formatMessage; NewObjectWithBufferLong; Call2 heading; Jmp;
    // GetByIdShort heading, node, title; Jmp.
    val readTitle = "44 heading node titleCache ${id8("title")}"
    val title = match(shelf, "44 test node titleCache ${id8("title")} b1 1e test 93 heading b3 17 ?? " +
        "44 format intl ?? ${id8("formatMessage")} 02 message ?? ?? ?? ?? ?? ?? ?? ?? 6e heading format intl message af 07 " +
        "$readTitle af 08 45 heading ?? ?? ${id16("fallbackText")}")
    val titleEnd = title.at + 42
    val afterTitle = title.end // Where every title path continues.

    // `GetByIdShort count, items, length; LoadConstZero; JStrictEqualLong ret, count, zero; JEqualLong ret, other,
    // nothing`, then a read into count, which is therefore free in the stub.
    val empty = match(shelf, "44 count items lengthCache ${id8("length")} 97 zero d5 ?? ?? ?? ?? count zero " +
        "d1 ?? ?? ?? ?? other nothing 45 count")
    val second = empty.at + 14
    val ret = empty.at + 7 + s32(empty.at + 8)
    if (second + s32(second + 1) != ret || u8(ret) != 0x76 || u8(ret + 1) != empty["nothing"]) {
        throw PatchException("Twitch: the empty shelf checks don't share a return in FeedShelfContainer")
    }
    val resume = second + 7

    val typename = stringId("__typename")
    val clip = stringId("FeedClip")
    // The cache slot of `items.length`: an array, never of a feed item's hidden class.
    val readTypename = if (typename < 256) empty.bytes("44 count count lengthCache ${id8("__typename")}")
        else empty.bytes("45 count count lengthCache ${id16("__typename")}")
    val loadClip = if (clip < 65536) empty.bytes("90 zero ${id16("FeedClip")}") else empty.bytes("91 zero") + address(clip)

    // The stub starts where the original JmpTrue ended: a jump may only land on an original instruction start.
    val stub = title.at + 8
    var at = stub
    val code = mutableListOf<ByteArray>()
    fun emit(bytes: ByteArray) { code += bytes; at += bytes.size }
    emit(hex("d1") + address(ret - at) + empty.bytes("d1 other nothing").drop(1)) // JEqualLong: the second check, as before.
    emit(empty.bytes("5e count items 00")) // GetByIndex: there is a first item.
    emit(readTypename) // count = count.__typename
    emit(loadClip) // zero = "FeedClip"
    emit(hex("d5") + address(ret - at) + empty.bytes("d5 count zero").drop(1)) // JStrictEqualLong ret, count, zero
    emit(hex("b0") + address(resume - at)) // JmpLong back after the checks.
    val titleCode = title.bytes("$readTitle af") + byteArrayOf((afterTitle - (title.at + 5)).toByte())
    val replacement = (listOf(titleCode, ByteArray(1)) + code).fold(ByteArray(0)) { all, part -> all + part }
    if (replacement.size > 42 || afterTitle - (title.at + 5) > 127) throw PatchException("Twitch: clip shelf stub doesn't fit")
    replaceAt(shelf, "hide_clips", title.at, body.copyOfRange(title.at, titleEnd), replacement.copyOf(42))
    replaceAt(shelf, "hide_clips", second, body.copyOfRange(second, second + 7), (hex("b0") + address(stub - second)).copyOf(7))
}

internal fun HermesBundle.hideBitsInterface() {
    falseProperty("ChatComposerBar", "showBitsButton", "hide_tipping")
    falseProperty("OneChatOverlayHost", "showCheerButton", "hide_tipping")
    falseProperty("OverlayActionButtons", "showCheerButton", "hide_tipping")
    listOf("AddBitsChipButton", "BuyBitsCard", "BitsTrayContainer", "QuickCheeringSurface").forEach {
        returnNull(it, "hide_tipping")
    }
}

internal fun HermesBundle.hideSubscriptionInterface() {
    // Gift and promotional UI never carries the existing subscribed indicator.
    listOf("GiftButton", "GiftSubLink", "TurboUpsellButton", "TheatreSDAUpsell").forEach {
        returnNull(it, "hide_subscription_upsells")
    }
    falseProperty("SubscribeButton", "isUpgrade", "hide_subscription_upsells")

    // SubscribeButton renders a text button, an icon button or (since 31.9.0) a primary-variant button. Each
    // path has a compiler memo-cache save block immediately before return. Use its last 19 bytes for a result
    // guard, and redirect the corresponding cache-hit edge through that guard. All React hooks and the
    // original subscribed element remain intact. The replaced cache entries merely recompute.
    val function = function("SubscribeButton")
    fun guard(result: SubscribeResult): ByteArray {
        val output = "%02x".format(result.output)
        // Any pointer register but the output: nothing runs after the guard.
        val free = result.output + 1
        if (function.frameSize <= free || function.numberRegisters + function.nonPointerRegisters > free) {
            throw PatchException("Twitch: subscribed result guard has no safe pointer register")
        }
        val props = "%02x".format(free)
        return hex("10 $output %02x ".format(result.element) + // Mov output, computed JSX element.
            "89 $props 01 " + // LoadParam props.
            "45 $props $props 01 ${id16("isSubscribed")} " + // GetById isSubscribed.
            "b1 05 $props " + // JmpTrue to Ret.
            "94 $output " + // LoadConstNull for a non-subscriber.
            "76 $output") // Ret.
    }
    // The text, icon and primary buttons, in that order.
    val results = subscribeResults(function)
    if (results.size != 3) throw PatchException("Twitch: expected three SubscribeButton results, found ${results.size}")
    val body = function.body
    results.forEach { result ->
        replaceAt(function, "hide_subscription_upsells", result.save, body.copyOfRange(result.save, result.save + 19),
            guard(result))
        // The cache-hit jump went to the Ret; it lands on the guard's LoadParam, after the element copy.
        val jump = body.copyOfRange(result.jump, result.jump + if (result.long) 5 else 2)
        val displacement = result.save + 3 - result.jump
        if (!result.long && displacement > 127) throw PatchException("Twitch: subscribed result guard is out of the jump's reach")
        replaceAt(function, "hide_subscription_upsells", result.jump, jump,
            if (result.long) hex("b0") + address(displacement) else byteArrayOf(jump[0], displacement.toByte()))
    }
}

/**
 * One of SubscribeButton's return paths. At [save] its last 19 bytes: two memo saves (LoadConstUInt8 slot;
 * PutByValLoose cache, slot, value), the second of the JSX [element], then `Mov output, element; Ret output`. At [jump]
 * the path's cache-hit branch, a Jmp ([long]: JmpLong) to that Ret with the cached element already in [output].
 */
internal class SubscribeResult(val save: Int, val element: Int, val output: Int, val jump: Int, val long: Boolean)

internal fun HermesBundle.subscribeResults(function: HermesFunction): List<SubscribeResult> {
    val body = function.body
    fun u8(at: Int) = body[at].toInt() and 255
    val flow = controlFlow(function)
    return matches(function, "8b slot ?? 60 cache slot ?? 8b slot ?? 60 cache slot element 10 output element 76 output").map { match ->
        val save = match.at
        val ret = save + 17
        val jump = flow.filter { (at, targets) -> ret in targets && (at < save || at >= save + 19) }.singleOrNull()?.first
            ?: throw PatchException("Twitch: expected one cache-hit jump to a SubscribeButton result")
        if (u8(jump) != 0xaf && u8(jump) != 0xb0) throw PatchException("Twitch: unexpected SubscribeButton cache-hit jump")
        SubscribeResult(save, match["element"], match["output"], jump, u8(jump) == 0xb0)
    }
}
