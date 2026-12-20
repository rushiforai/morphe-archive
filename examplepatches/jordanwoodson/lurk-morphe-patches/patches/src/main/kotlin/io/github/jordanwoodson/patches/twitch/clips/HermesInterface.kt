package io.github.jordanwoodson.patches.twitch.clips

import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesFunction
import io.github.jordanwoodson.patches.twitch.shared.hex

/** Keep the home pager and tab bar on the same following/live tab source. */
internal fun HermesBundle.hideClipDiscoveryTabs() {
    // The original hook still localizes labels and runs all hooks. Only its final array excludes
    // the Clips object; its memo cache may retain that unused object without changing tab indexes.
    // `[following, live, clips]`: NewArray r3, 3, then one DefineOwnInDenseArray per tab. Only the length and the
    // third entry change, so Hide Live tab (home/HermesHomeTabs.kt) can replace the first two on its own.
    val tabs = function("useFeedTabs")
    val array = find(tabs, hex("09 03 03 00 5a 03 07 00 5a 03 06 01 5a 03 05 02"))
    replaceAt(tabs, "hide_clips", array, hex("09 03 03 00"), hex("09 03 02 00"))
    replaceAt(tabs, "hide_clips", array + 12, hex("5a 03 05 02"), hex("93 00 93 00"))

    // The chrome hook is not the pager's model. Remove the same key before Object.keys builds
    // exported TABS; following/live retain indexes 0/1. Its numeric sort is then redundant.
    // `TABS = Object.keys(FEED_TAB_INDEX).sort(...)`, found by its string operands.
    val objectId = id16("Object")
    val keys = id8("keys")
    val model = feedTabModel()
    // The 32 bytes from the read of Object up to the store into TABS: its keys, their sort closure and its call.
    val list = find(model, hex("48 04 03 00 $objectId 44 03 04 02 $keys 6e 04 03 04 05"))
    if (find(model, hex("4a 02 01 01 ${id16("TABS")}")) != list + 32) throw PatchException("Twitch: unexpected TABS definition")
    replace(model, "hide_clips", model.body.copyOfRange(list, list + 32),
        hex("90 07 ${id16("clips")} 63 07 05 07 00 48 04 03 00 $objectId 44 03 04 02 $keys 6e 04 03 04 05 10 01 04 93 00 93 00"))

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
 * The module function that defines the Home tabs: `FEED_TAB_INDEX = {following: 0, live: 1, clips: 2}` and
 * `TABS = Object.keys(FEED_TAB_INDEX).sort(...)`, found by the string operands of the latter.
 */
internal fun HermesBundle.feedTabModel(): HermesFunction =
    matchingFunction(hex("48 04 03 00 ${id16("Object")} 44 03 04 02 ${id8("keys")} 6e 04 03 04 05 45 03 04 03 ${id16("sort")}"))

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
    matchingFunction(hex("45 03 03 00 ${id16("FEED_TAB_INDEX")} 45 03 03 01 ${id16("clips")}"))

/** useClipDeepLinkSurface's handler, which awaited the stock callback (environment slot 3) and scrolled the page. */
internal fun HermesBundle.clipHookEntry(): HermesFunction = matchingFunction(hex("3b 03 02 03 70 04 03 00 06 05 04 44 03 04 00"))

/** useClipDeepLinkSurface's effect for an initial clip slug (slot 0), once ready (slot 1), deduplicated by a ref (slot 8). */
internal fun HermesBundle.initialClipEffect(): HermesFunction =
    matchingFunction(hex("34 01 00 3b 03 01 00 b3 27 03 3b 02 01 01 b3 20 02 3b 02 01 08"))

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
 * ten PutOwnBySlotIdx (from [values], in the order of [KEYS]), ten memo saves into [cache] (LoadConstUInt8 r0, slot;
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
    val start = findWild(content, "02 ?? " + (0..3).joinToString(" ") { "%02x".format((shape ushr (8 * it)) and 255) } +
        " ?? ?? ?? ??")
    val built = u8(start + 1)
    val cache = u8(start + 54)
    val puts = (0 until 10).all { i -> u8(start + 10 + 4 * i) == 0x52 && u8(start + 11 + 4 * i) == built && u8(start + 13 + 4 * i) == i }
    val saves = (0 until 10).all { i -> u8(start + 50 + 7 * i) == 0x8b && u8(start + 51 + 7 * i) == 0 && u8(start + 53 + 7 * i) == 0x60 &&
        u8(start + 54 + 7 * i) == cache && u8(start + 55 + 7 * i) == 0 }
    if (!puts || !saves || u8(start + 120) != 0x10 || u8(start + 122) != built) throw PatchException("Twitch: unexpected clip props block")
    val values = (0 until 10).map { u8(start + 10 + 4 * it + 2) }
    val callback = values[ClipProps.CALLBACK]
    val save = (0 until 9).map { 50 + 7 * it }.singleOrNull { u8(start + it + 6) == callback }
        ?: throw PatchException("Twitch: missing clip props memo dependency")
    val entryId = "%02x %02x".format(entry.id and 255, entry.id ushr 8)
    if (entry.id > 65535) throw PatchException("Twitch: the clip callback's ID exceeds CreateClosure's width")
    // Slot 256 needs LoadConstInt + GetByVal. CreateClosure reuses the props register,
    // so only the shared destination of GetByVal and Mov is available for the edit.
    val stock = findWild(content, "8c 00 00 01 00 00 5d ?? ?? 00 af 1b 84 ?? ?? $entryId " +
        "8b 00 ff 60 ?? 00 ?? 8c 00 00 01 00 00 60 ?? 00 ?? 10 ?? ??")
    val free = u8(stock + 7)
    val environment = u8(stock + 14)
    if (stock != start + 155 || u8(3) != 0x40 || u8(4) != environment ||
        listOf(8, 21, 31).any { u8(stock + it) != cache } ||
        listOf(13, 33, 36).any { u8(stock + it) != built } || u8(stock + 35) != free ||
        free in values || free in listOf(0, built, cache, environment, u8(start + 121))) {
        throw PatchException("Twitch: unexpected clip callback registers")
    }
    return ClipProps(start, built, values, cache, save, u8(start + 121), free, environment)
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
    fun addr32(value: Int) = ByteArray(4) { i -> (value ushr (8 * i)).toByte() }
    fun single(pattern: ByteArray, what: String) = (0..body.size - pattern.size).singleOrNull { at ->
        body.copyOfRange(at, at + pattern.size).contentEquals(pattern)
    } ?: throw PatchException("Twitch: unexpected $what in FeedShelfContainer")

    // `title = node.title || (isAllClips(items) ? formatMessage("Clips for you") : undefined)`, from the
    // GetByIdShort of title (title in r11, the node in r27) up to the fallbackText read, 42 bytes:
    // GetByIdShort r9, r27, title; JmpTrue r9; LoadConstUndefined r11; JmpFalse r30; GetByIdShort formatMessage;
    // NewObjectWithBufferLong; Call2 r11; Jmp; GetByIdShort r11, r27, title; Jmp.
    val title = single(hex("44 09 1b 25 ${id8("title")} b1 1e 09 93 0b b3 17 1e 44 1d 0d 27 ${id8("formatMessage")} 02 09"), "shelf title")
    val titleEnd = title + 42
    if (!body.copyOfRange(title + 33, titleEnd).contentEquals(hex("af 07 44 0b 1b 25 ${id8("title")} af 08")) ||
        !body.copyOfRange(titleEnd, titleEnd + 6).contentEquals(hex("45 0b 1c 28 ${id16("fallbackText")}"))) {
        throw PatchException("Twitch: unexpected shelf title flow in FeedShelfContainer")
    }
    val afterTitle = titleEnd + 6 // Where every title path continues.

    // `GetByIdShort r11, r18, length; LoadConstZero r0; JStrictEqualLong ret, r11, r0; JEqualLong ret, r20, r2`.
    val empty = single(hex("44 0b 12 0e ${id8("length")} 97 00 d5"), "empty shelf check")
    val second = empty + 14
    if (u8(second) != 0xd1 || u8(second + 5) != 0x14 || u8(second + 6) != 0x02) {
        throw PatchException("Twitch: unexpected second empty shelf check in FeedShelfContainer")
    }
    val ret = empty + 7 + s32(empty + 8)
    if (second + s32(second + 1) != ret || u8(ret) != 0x76 || u8(ret + 1) != 0x02) {
        throw PatchException("Twitch: the empty shelf checks don't share a return in FeedShelfContainer")
    }
    val resume = second + 7

    val typename = stringId("__typename")
    val clip = stringId("FeedClip")
    // The cache slot of `items.length` (14): an array, never of a feed item's hidden class.
    val readTypename = if (typename < 256) hex("44 0b 0b 0e") + byteArrayOf(typename.toByte())
        else if (typename < 65536) hex("45 0b 0b 0e") + byteArrayOf(typename.toByte(), (typename ushr 8).toByte())
        else throw PatchException("Twitch: __typename has no 16-bit string ID")
    val loadClip = if (clip < 65536) hex("90 00") + byteArrayOf(clip.toByte(), (clip ushr 8).toByte())
        else hex("91 00") + addr32(clip)

    // The stub starts where the original JmpTrue ended: a jump may only land on an original instruction start.
    val stub = title + 8
    var at = stub
    val code = mutableListOf<ByteArray>()
    fun emit(bytes: ByteArray) { code += bytes; at += bytes.size }
    emit(hex("d1") + addr32(ret - at) + hex("14 02")) // JEqualLong ret, r20, r2: the second check, as before.
    emit(hex("5e 0b 12 00")) // GetByIndex r11, r18, 0: there is a first item.
    emit(readTypename) // r11 = r11.__typename
    emit(loadClip) // r0 = "FeedClip"
    emit(hex("d5") + addr32(ret - at) + hex("0b 00")) // JStrictEqualLong ret, r11, r0
    emit(hex("b0") + addr32(resume - at)) // JmpLong back after the checks.
    val titleCode = hex("44 0b 1b 25 ${id8("title")} af") + byteArrayOf((afterTitle - (title + 5)).toByte())
    val replacement = (listOf(titleCode, ByteArray(1)) + code).fold(ByteArray(0)) { all, part -> all + part }
    if (replacement.size > 42 || afterTitle - (title + 5) > 127) throw PatchException("Twitch: clip shelf stub doesn't fit")
    replace(shelf, "hide_clips", body.copyOfRange(title, titleEnd), replacement.copyOf(42))
    replace(shelf, "hide_clips", body.copyOfRange(second, second + 7), (hex("b0") + addr32(stub - second)).copyOf(7))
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
    if (function.frameSize <= 5 || function.numberRegisters + function.nonPointerRegisters > 5) {
        throw PatchException("Twitch: subscribed result guard has no safe pointer register")
    }
    val id = stringId("isSubscribed")
    if (id !in 0..65535) throw PatchException("Twitch: subscribed property exceeds instruction width")
    fun guard(result: Int) = byteArrayOf(
        0x10, 4, result.toByte(), // Mov output, computed JSX element.
        0x89.toByte(), 5, 1, // LoadParam props.
        0x45, 5, 5, 1, id.toByte(), (id ushr 8).toByte(), // GetById isSubscribed.
        0xb1.toByte(), 5, 5, // JmpTrue to Ret.
        0x94.toByte(), 4, // LoadConstNull for a non-subscriber.
        0x76, 4, // Ret.
    )
    // The text, icon and primary buttons, in that order.
    val results = subscribeResults(function)
    if (results.size != 3) throw PatchException("Twitch: expected three SubscribeButton results, found ${results.size}")
    val body = function.body
    results.forEach { result ->
        replaceAt(function, "hide_subscription_upsells", result.save, body.copyOfRange(result.save, result.save + 19),
            guard(result.element))
        // The cache-hit jump went to the Ret; it lands on the guard's LoadParam, after the element copy.
        val jump = body.copyOfRange(result.jump, result.jump + if (result.long) 5 else 2)
        val displacement = result.save + 3 - result.jump
        if (!result.long && displacement > 127) throw PatchException("Twitch: subscribed result guard is out of the jump's reach")
        replaceAt(function, "hide_subscription_upsells", result.jump, jump,
            if (result.long) hex("b0") + address(displacement) else byteArrayOf(jump[0], displacement.toByte()))
    }
}

/**
 * One of SubscribeButton's return paths. At [save] its last 19 bytes: two memo saves (LoadConstUInt8 r0, slot;
 * PutByValLoose cache, r0, value), the second of the JSX [element], then `Mov r4, element; Ret r4`. At [jump] the
 * path's cache-hit branch, a Jmp ([long]: JmpLong) to that Ret with the cached element already in r4.
 */
internal class SubscribeResult(val save: Int, val element: Int, val jump: Int, val long: Boolean)

internal fun HermesBundle.subscribeResults(function: HermesFunction): List<SubscribeResult> {
    val body = function.body
    fun u8(at: Int) = body[at].toInt() and 255
    val flow = controlFlow(function)
    return findAllWild(function, "8b 00 ?? 60 ?? 00 ?? 8b 00 ?? 60 ?? 00 ?? 10 04 ?? 76 04").map { save ->
        val element = u8(save + 13)
        if (u8(save + 16) != element || u8(save + 4) != u8(save + 11)) throw PatchException("Twitch: unexpected SubscribeButton result")
        val ret = save + 17
        val jump = flow.filter { (at, targets) -> ret in targets && (at < save || at >= save + 19) }.singleOrNull()?.first
            ?: throw PatchException("Twitch: expected one cache-hit jump to a SubscribeButton result")
        if (u8(jump) != 0xaf && u8(jump) != 0xb0) throw PatchException("Twitch: unexpected SubscribeButton cache-hit jump")
        SubscribeResult(save, element, jump, u8(jump) == 0xb0)
    }
}
