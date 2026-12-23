package io.github.jordanwoodson.patches.kick.shared

import io.github.jordanwoodson.patches.kick.shared.HermesBundle.Constant
import io.github.jordanwoodson.patches.shared.hermes.positions
import java.io.File
import java.security.MessageDigest

/**
 * Runs against the supplied Kick bundle, not a reconstructed or synthetic bytecode file.
 * Usage: HermesProbe <stock index.android.bundle> <patched bundle out> <manifest out>
 */
fun main(args: Array<String>) {
    val original = File(args[0]).readBytes()
    val bundle = HermesBundle(original)
    // A function's header gives the right place: the shop button's body starts with the prologue returnNull replaces,
    // its instructions end exactly at its last byte, in a Ret, and no other function's bytes overlap it.
    val shop = bundle.function("KicksShopButton")
    val shopCode = bundle.instructions(shop)
    check(original.copyOfRange(shop.offset, shop.offset + shop.body.size).contentEquals(shop.body))
    check(shopCode.first().opcode == 0x34 && shopCode.last().let { it.opcode == 0x76 && it.offset + it.bytes.size == shop.body.size })
    check(bundle.functions.none { it.offset != shop.offset && it.body.isNotEmpty() &&
        it.offset < shop.offset + shop.body.size && shop.offset < it.offset + it.body.size })
    // The search through the whole file finds what a plain one does, overlapping matches too.
    val runs = ByteArray(9000) { if (it % 700 < 40) 7 else (it * 31 % 251).toByte() }
    for (pattern in listOf(ByteArray(4) { 7 }, ByteArray(39) { 7 }, runs.copyOfRange(8900, 9000), runs.copyOfRange(0, 900), byteArrayOf(1, 2, 3, 4, 5))) {
        check(runs.positions(pattern) == (0..runs.size - pattern.size).filter { at -> pattern.indices.all { runs[at + it] == pattern[it] } })
    }
    val slice = bundle.function("preferencesSettingsSlice").body.size
    fun rejects(block: () -> Unit) = check(runCatching(block).isFailure)
    rejects { HermesBundle(original.copyOf().also { it[8] = 98 }) }
    rejects { HermesBundle(original.copyOf().also { it[500] = (it[500].toInt() xor 1).toByte() }) }
    rejects { bundle.function("missing") }
    rejects { bundle.function("get") }
    val disabled = HermesBundle(original)
    disabled.returnNull("KicksShopButton", "hide_buttons", defaultEnabled = false)
    check(disabled.preview().contentEquals(original))
    rejects { bundle.replace("KicksShopButton", "invalid", byteArrayOf(52), byteArrayOf(1, 2)) }
    for (name in listOf("KicksShopButton", "GetKicksButton")) {
        bundle.returnNull(name, "hide_buttons")
    }
    // ChannelSubButton, ChannelGiftSubButton and LeaderboardKicksFooter (since 40.35) load their props before their
    // environment: returnNull refuses that prologue, returnAtEntry takes it.
    for (name in listOf("ChannelSubButton", "ChannelGiftSubButton", "LeaderboardKicksFooter")) {
        rejects { bundle.returnNull(name, "hide_buttons") }
        bundle.returnAtEntry(name, "hide_buttons")
    }
    rejects { bundle.returnNull("KicksShopButton", "overlap") }
    // A whole-body replacement must keep the body's length (Disable autoplay's edit; test_hermes.py checks it).
    rejects { bundle.replaceBody("preferencesSettingsSlice", "invalid", ByteArray(slice - 1)) }

    // The decoder walks every function body exactly, including ones with switch tables.
    val ban = bundle.function("handleBanUserEvent")
    val decoded = bundle.instructions(ban)
    check(decoded.last().let { it.opcode == 0x76 && it.offset + it.bytes.size == ban.body.size }) // Ends in its Ret.
    check(decoded.zipWithNext().all { (a, b) -> a.offset + a.bytes.size == b.offset })
    val boundaries = decoded.map { it.offset }.toSet()
    check(decoded.count { it.target() != null } >= 2 && decoded.mapNotNull { it.target() }.all { it in boundaries })
    branchChecks(original)

    // Object literal keys come from the shape table, in the slot order PutOwnBySlotIdx fills.
    val chatConfig = bundle.functionUsing("web chat config", reads = listOf("searchParams", "getRequestBaseHeaders"),
        loads = listOf("https://chat.mobile.kick.com"))
    // NewObjectWithBuffer and its Long form; which one a literal gets is the compiler's choice for the version.
    val literals = bundle.instructions(chatConfig).filter { it.opcode == 1 || it.opcode == 2 }.map { bundle.objectKeys(it) }
    val config = literals.single { it.containsAll(listOf("token", "selfUser", "headers")) }
    check(config.take(3) == listOf("chatroomId", "subscriberBadges", "userCanModerate")) { "chat config keys $config" }
    // Kick adds keys over time (channelLanguage in 40.35, retries in 40.35.7): each key once, none empty.
    check(config.size >= 12 && config.toSet().size == config.size && config.none { it.isNullOrEmpty() }) { "chat config keys $config" }
    check(literals.count { it == listOf("id", "slug", "username") } == 1 && literals.count { it == listOf("uri") } == 1) { "chat config literals $literals" }
    rejects { bundle.objectKeys(bundle.instructions(chatConfig).first()) }

    // returnAtEntry covers prologues returnNull rejects, and returns the requested constant.
    bundle.returnAtEntry("AppUpdateHandler", "block_update_prompts")
    bundle.returnAtEntry("shouldShowAppRating", "hide_app_rating", Constant.FALSE)
    rejects { bundle.returnNull("shouldShowAppRating", "invalid") }
    bundle.returnAtEntry("handleClearChatEvent", "chat_ignore_clears", Constant.UNDEFINED)
    val clear = bundle.function("handleClearChatEvent")
    val general = (clear.numberRegisters + clear.nonPointerRegisters).toByte()
    check(general > 0 && bundle.edits.last().replacement.contentEquals(
        byteArrayOf(0x93.toByte(), general, 0x76, general, 0, 0, 0, 0)))
    rejects { bundle.returnAtEntry("handleSubscriptionEvent", "invalid") } // JmpTrue isn't a prologue.

    // An anonymous function is selected by what it reads and loads; no match is rejected.
    bundle.functionUsing("delete message", reads = listOf("userCanModerate"), loads = listOf("user_deleted"))
    rejects { bundle.functionUsing("missing", reads = listOf("userCanModerate"), loads = listOf("clear-")) }

    // Both guard shapes; a function without one, or with another JmpTrue first, is rejected.
    bundle.skipGuard(bundle.function("handleSubscriptionEvent"), "hide_sub_messages", defaultEnabled = false)
    check(bundle.edits.last().replacement.contentEquals(hex("10 07 07")))
    bundle.skipGuard(bundle.function("addHistoryEntry"), "no_search_history")
    check(bundle.edits.last().original.contentEquals(hex("b1 05 02")) &&
        bundle.edits.last().replacement.contentEquals(hex("10 02 02")))
    rejects { bundle.skipGuard(bundle.function("shouldShowAppRating"), "invalid") }
    val hostEnd = bundle.functionUsing("host countdown end", reads = listOf("currentPath"),
        loads = listOf("/stream", "/clip", "/vod"))
    rejects { bundle.skipGuard(hostEnd, "invalid") } // Its first JmpTrue isn't a return guard.
    bundle.returnAtEntry(hostEnd, "host_end", Constant.UNDEFINED, defaultEnabled = false)
    // This is decoder/helper coverage only, not a Stay on channel execution test.
    // verify_hosting.py executes the APK manifest's real countdown edit, retained React caches,
    // actual JSX handlers/countdown callbacks and stock/off/mutated bytecode controls.
    check(bundle.instructions(bundle.function("JoinHostDialogContent")).count {
        (it.opcode == 1 || it.opcode == 2) && bundle.objectKeys(it) == listOf("duration", "startOnMount", "onEnd")
    } == 1)

    // Structural matches: GetById with this bundle's string ID, and one instruction run with register flow.
    check(bundle.getById(4, 9, 22, "subscription").contentEquals(hex("45 04 09 16") +
        byteArrayOf(bundle.stringId("subscription").toByte(), (bundle.stringId("subscription") ushr 8).toByte())))
    rejects { bundle.getById(4, 9, 22, "missing-property") }
    check(bundle.functionsNamed("?anon_0_getVodSession").size == 2) // Generator wrapper and body.
    val home = bundle.functionsNamed("ChannelHomeContent")
    val (_, row) = bundle.sequence("PopularClipsRow element", home,
        listOf(bundle.reads("PopularClipsRow"), bundle.creates("channelSlug"), { it.opcode == HermesOp.PUT_OWN_BY_SLOT_IDX },
            { it.opcode == HermesOp.CALL3 })) { (component, props, _, call) ->
        call.u8(4) == component.u8(1) && call.u8(5) == props.u8(1)
    }
    check(row.size == 4)
    rejects { bundle.sequence("ambiguous", home, listOf(bundle.reads("jsx"))) } // Many jsx reads.
    rejects { bundle.sequence("missing", home, listOf(bundle.reads("PopularClipsRow"), bundle.creates("missing-key"))) }
    rejects { bundle.sequence("wrong flow", home, listOf(bundle.reads("PopularClipsRow"), bundle.creates("channelSlug"))) {
        (component, props) -> component.u8(1) == props.u8(1)
    } }

    // Literal readers: every array/object literal instruction with the bytes its values occupy.
    check(bundle.literals.size > 50000)
    val skipScale = bundle.literals.single { it.keys == listOf("livestream", "vod", "live-vod", "clip") }
    val skipValues = bundle.literalValues(skipScale)
    check(skipValues.map { it.value } == listOf(60L, 10L, 10L, 10L) && skipValues.all { it.type == 7 && it.width == 4 })
    val skip = skipValues[1].offset
    check(skipValues[2].offset == skip + 4)
    val skipReaders = listOf(skipScale)
    check(bundle.literalsReading(skip, skip + 8) == skipReaders)
    // Hermes stores equal runs of literal values once, so two literals can read the same bytes. The first value that
    // a second literal reads too: editing it for one reader is refused, for all of its readers accepted.
    val (shared, oneReader) = bundle.literals.sortedBy { it.start }.zipWithNext().firstNotNullOf { (a, b) ->
        if (b.start >= a.end) null
        else bundle.literalValues(a).firstOrNull { it.width > 0 && it.offset >= b.start && it.offset + it.width <= b.end }?.let { it to a }
    }
    val sharedReaders = bundle.literalsReading(shared.offset, shared.offset + shared.width)
    check(sharedReaders.size > 1 && oneReader in sharedReaders)
    val other = mapOf("1" to ByteArray(shared.width) { 0x3d })
    rejects { bundle.dataChoice(shared.offset, "invalid", bundle.literal(shared.offset, shared.width), other, listOf(oneReader)) }
    HermesBundle(original).let { control ->
        control.dataChoice(shared.offset, "probe", control.literal(shared.offset, shared.width), other,
            control.literalsReading(shared.offset, shared.offset + shared.width))
    }

    // Literal edits: exact original bytes, only their own readers, unique windows, choices with their own bytes.
    check(bundle.literal(skip, 8).contentEquals(hex("0a000000 0a000000")))
    rejects { bundle.dataChoice(skip, "invalid", hex("0b000000"), mapOf("1" to hex("0c000000")), skipReaders) }
    rejects { bundle.dataChoice(-1, "invalid", hex("00"), mapOf("1" to hex("01")), skipReaders) }
    rejects { bundle.dataChoice(skip, "vod_skip_seconds", hex("0a000000 0a000000"),
        mapOf("5" to hex("05000000 05000000")), readers = listOf(bundle.literals.first { it !== skipScale })) } // Wrong reader.
    val choice = bundle.dataChoice(skip, "vod_skip_seconds", hex("0a000000 0a000000"),
        mapOf("5" to hex("05000000 05000000"), "30" to hex("1e000000 1e000000")), readers = skipReaders)
    check(choice.embedded.contentEquals(choice.original))
    rejects { bundle.dataChoice(skip, "vod_skip_seconds", hex("0a"), mapOf("x" to hex("0b")), skipReaders) }
    fun id(colour: String) = bundle.stringId(colour).let { byteArrayOf(it.toByte(), (it ushr 8).toByte()) }
    val surfaceValues = byteArrayOf(0x58) + id("#1C1E20") + id("#141517") + id("#090A0B")
    val surface = bundle.literals.single {
        it.keys?.take(3) == listOf("highest", "base", "lowest") && bundle.literal(it.start, 7).contentEquals(surfaceValues)
    }
    val lowest = surface.start + 5
    val base = surface.start + 3
    rejects { bundle.dataChoice(lowest, "vod_skip_seconds", id("#090A0B"), mapOf("1" to id("#000000")), listOf(surface),
        defaultValue = "1") } // One key, two defaults.
    bundle.dataChoice(lowest, "amoled_black", id("#090A0B"), mapOf("1" to id("#000000"), "2" to id("#000000")),
        readers = listOf(surface))
    bundle.dataChoice(base, "amoled_black", id("#141517"), mapOf("2" to id("#0B0B0C")), readers = listOf(surface))
    rejects { bundle.dataChoice(lowest - 1, "amoled_black", bundle.literal(lowest - 1, 2),
        mapOf("1" to bundle.literal(lowest - 1, 2).also { it[1] = (it[1] + 1).toByte() }), readers = listOf(surface)) }
    val shipped = HermesBundle(original)
    shipped.dataChoice(skip, "vod_skip_seconds", hex("0a000000 0a000000"),
        mapOf("5" to hex("05000000 05000000")), readers = skipReaders, defaultValue = "5")
    check(shipped.replacements().single().let { (from, to) -> from != to && from.length == to.length })

    val patched = bundle.preview()
    check(patched.size == original.size)
    check(MessageDigest.getInstance("SHA-1").digest(patched.copyOfRange(0, patched.size - 20))
        .contentEquals(patched.copyOfRange(patched.size - 20, patched.size)))
    val restored = patched.copyOf()
    for (edit in bundle.edits) edit.original.copyInto(restored, edit.offset)
    MessageDigest.getInstance("SHA-1").digest(restored.copyOfRange(0, restored.size - 20))
        .copyInto(restored, restored.size - 20)
    check(restored.contentEquals(original))
    // Functions with edits, plus one window for the adjacent colour edits and one for the skip interval.
    check(bundle.replacements().size == bundle.edits.filter { it.functionId >= 0 }.map { it.functionId }.toSet().size + 2)
    for ((from, to) in bundle.replacements()) {
        val pattern = hex(from)
        check((0..original.size - pattern.size).count { start ->
            original[start] == pattern[0] && pattern.indices.all { original[start + it] == pattern[it] }
        } == 1)
        check(from.length == to.length)
    }
    val manifest = bundle.manifest()
    check(manifest.contains("\"format\":2") && manifest.contains("\"embeddedSha256\""))
    val black = id("#000000").joinToString("") { "%02x".format(it.toInt() and 255) }
    check(manifest.contains("\"values\":{\"1\":\"$black\",\"2\":\"$black\"},\"default\":\"0\""))
    File(args[1]).writeBytes(patched)
    File(args[2]).writeText(manifest)
    println("PASS: actual v99 headers, fail-closed checks, ${bundle.edits.size} edits (entry returns, guards, " +
        "literal choices), footer, unique windows and exact disabled restoration")
}

/**
 * Switch and exception table decoding over the whole bundle, and the edit check that keeps branches out of replaced
 * bytes: a jump, a switch case or an exception handler landing inside an edit's changed bytes is refused, an edit that
 * changes only bytes after the landing point is allowed, and returnNull refuses a function that jumps into its
 * replaced prologue.
 */
private fun branchChecks(original: ByteArray) {
    val bundle = HermesBundle(original)
    fun message(block: () -> Unit) = runCatching(block).exceptionOrNull()?.message.orEmpty()
    val decoded = bundle.functions.filter { it.body.isNotEmpty() }.distinctBy { it.offset }
        .associateWith { bundle.instructions(it) }
    var uintSwitches = 0
    var stringSwitches = 0
    var tryRanges = 0
    for ((function, instructions) in decoded) {
        val boundaries = instructions.map { it.offset }.toSet()
        for (instruction in instructions) {
            if (instruction.opcode == 0xa7) uintSwitches++
            if (instruction.opcode == 0xa8) stringSwitches++
            for (target in instruction.targets()) check(target in boundaries) { "branch to a non-boundary $target" }
        }
        // The exception table follows v99's 36-byte large function header: a try range starts and ends on
        // instructions and its handler is a Catch, which only holds when the table is read from the right place.
        for ((from, to, handler) in bundle.exceptionHandlers(function)) {
            tryRanges++
            check(from in boundaries && (to in boundaries || to == function.body.size) &&
                instructions.firstOrNull { it.offset == handler }?.opcode == 0x77) {
                "${function.label}: try range $from-$to with its handler at $handler is off the instructions"
            }
        }
    }
    check(uintSwitches > 0 && stringSwitches > 0 && tryRanges > 0)

    // Flip a register operand on each side of a landing point: the changed bytes then span it.
    fun flipped(bytes: ByteArray, vararg at: Int) = bytes.copyOf().also { for (i in at) it[i] = (it[i].toInt() xor 1).toByte() }
    fun spanning(switch: Boolean) = decoded.firstNotNullOf { (function, instructions) ->
        val plain = instructions.mapNotNull { it.target() }.toSet()
        val landing = instructions.flatMap { if (switch) it.switchTargets.drop(1) else listOfNotNull(it.target()) }
            .firstOrNull { target ->
                val index = instructions.indexOfFirst { it.offset == target }
                index > 0 && instructions[index - 1].bytes.size >= 2 && instructions[index].bytes.size >= 2 &&
                    instructions[index - 1].targets().isEmpty() && instructions[index].targets().isEmpty() &&
                    (!switch || target !in plain)
            } ?: return@firstNotNullOf null
        val index = instructions.indexOfFirst { it.offset == landing }
        Triple(function, instructions[index - 1], instructions[index])
    }
    for (switch in listOf(false, true)) {
        val (function, before, at) = spanning(switch)
        val window = before.bytes + at.bytes
        val error = message {
            HermesBundle(original).replace(function, "probe", window, flipped(window, 1, before.bytes.size + 1))
        }
        check("jumps into the edited bytes" in error) { "${if (switch) "switch case" else "jump"} into an edit: $error" }
        // Control: changing only the instruction at the landing point keeps the landing point an unchanged boundary.
        HermesBundle(original).replace(function, "probe", window, flipped(window, before.bytes.size + 1))
    }
    // The same for an exception handler, which nothing jumps to: the try range's table names it.
    decoded.firstNotNullOf { (function, instructions) ->
        val reached = instructions.flatMap { it.targets() }.toSet()
        bundle.exceptionHandlers(function).map { it[2] }.filter { it !in reached }.firstNotNullOfOrNull { handler ->
            val index = instructions.indexOfFirst { it.offset == handler }
            if (index < 1) return@firstNotNullOfOrNull null
            listOf(instructions[index - 1], instructions[index]).takeIf { (before, _) ->
                before.bytes.size >= 2 && before.targets().isEmpty()
            }?.let { function to it }
        }
    }.let { (function, run) ->
        val window = run[0].bytes + run[1].bytes
        val error = message {
            HermesBundle(original).replaceInstructions(function, "probe", run, flipped(window, 1, run[0].bytes.size + 1))
        }
        check("jumps into the edited bytes" in error) { "exception handler in an edit: $error" }
        HermesBundle(original).replaceInstructions(function, "probe", run, flipped(window, run[0].bytes.size + 1))
    }

    // returnNull pads its prologue with Unreachable: a function that jumps into it is refused.
    val prologues = decoded.keys.filter { function ->
        val body = function.body
        function.name.isNotEmpty() && body.size >= 9 && body[0].toInt() == 0x34 && (body[3].toInt() and 255) in setOf(0x40, 0x89, 0x41) &&
            function.flags and 0x18 == 0
    }
    val jumpsIn = prologues.filter { function ->
        val length = if ((function.body[3].toInt() and 255) == 0x41) 9 else 6
        decoded.getValue(function).any { instruction -> instruction.targets().any { it in 1 until length } } &&
            runCatching { bundle.function(function.name) }.isSuccess
    }
    for (function in jumpsIn) check("branches into its prologue" in message { HermesBundle(original).returnNull(function.name, "probe") })
    println("PASS: ${decoded.size} functions decoded with $uintSwitches UInt and $stringSwitches string switches and " +
        "$tryRanges try ranges, every branch and handler on an instruction boundary; jumps, switch cases and exception " +
        "handlers into edited bytes refused, ${jumpsIn.size} returnNull prologues with a jump into them refused")
}
