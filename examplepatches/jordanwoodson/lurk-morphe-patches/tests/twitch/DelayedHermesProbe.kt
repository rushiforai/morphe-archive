package io.github.jordanwoodson.patches.twitch.shared

import java.io.File
import java.security.MessageDigest

fun main(args: Array<String>) {
    val stock = File(args[0]).readBytes()
    val bundle = HermesBundle(stock)
    check(bundle.function("global").flags and 8 != 0) { "HBC99 full header lost exception flag" }
    check(bundle.function("applyModeration").flags and 8 != 0)
    // The Metro modules RNChatPatch names in its contract (the lists must stay in step with it). Each is found twice:
    // by the production scan, from the registrations in `global` to the factory's exports, and here the other way
    // round, from the one function that writes those exports to the registration that makes its closure. The module
    // number is loaded before the closure is made: right before it, or (a module with dependencies) before their array.
    val global = bundle.function("global")
    val steps = bundle.controlFlow(global).map { it.first }
    fun u8(at: Int) = global.body[at].toInt() and 255
    fun u32(at: Int) = (0..3).fold(0) { value, i -> value or (u8(at + i) shl (8 * i)) }
    val registered = steps.withIndex().filter { (_, at) -> u8(at) == 0x84 || u8(at) == 0x85 }.associate { (i, at) ->
        val number = if (u8(steps[i - 1]) == 0x8b || u8(steps[i - 1]) == 0x8c) steps[i - 1] else steps[i - 2]
        (if (u8(at) == 0x84) u32(at + 3) and 0xffff else u32(at + 3)) to number
    }
    fun owner(exports: List<String>, direct: Boolean): Int {
        val factories = exports.map { export ->
            val id = bundle.id16(export)
            val patterns = listOf("4a ?? ?? ?? $id", "4b ?? ?? ?? $id") + if (direct) emptyList() else listOf("90 ?? $id")
            bundle.functions.filter { function -> patterns.any { bundle.findAllWild(function, it).isNotEmpty() } }.map { it.id }.toSet()
        }.reduce { all, some -> all intersect some }.filter { it in registered }
        val factory = factories.singleOrNull() ?: error("$exports: factories $factories")
        val at = registered.getValue(factory)
        return when (u8(at)) { 0x8b -> u8(at + 2); 0x8c -> u32(at + 2); else -> error("$exports: no module number before its factory") }
    }
    val modules = linkedMapOf(
        listOf("createElement", "useContext", "memo") to true,
        listOf("NativeModules", "View", "Text", "StyleSheet") to false,
        listOf("ChatMessageRow") to true, listOf("MessageBody") to true,
        listOf("TimestampPart", "formatTimestamp") to true,
        listOf("useChatStore", "useChatSelector") to true,
        listOf("ChatTextMetricsContext", "ChatFontScaleContext") to true,
        listOf("badgeKey", "buildBadgeRegistry") to true,
        listOf("useClassicStagePresentation") to true,
        listOf("resolveColumnSplit", "PHONE_WIDTHS") to true,
        listOf("OneChatOverlayHost") to true, listOf("useTheatreChatStore") to true,
        listOf("ClassicChatColumn") to true, listOf("ChatColumnHeader") to true, listOf("ChatArea") to true,
        listOf("ChannelMetadata") to true, listOf("useChatData") to true, listOf("createEmoteProvider", "getEmoteMatches") to true,
    ).map { (exports, direct) ->
        val found = bundle.metroModule(exports, direct)
        check(found == owner(exports, direct)) { "$exports: module $found, but its factory registers as ${owner(exports, direct)}" }
        found
    }
    check(modules.toSet().size == modules.size) { "two contract entries share a module: $modules" }
    val donorBytes=File(args[1]).readBytes()
    val donor=HermesBundle(donorBytes,compiledPredicate=true)
    val predicate=donor.function("lurkDelayedPredicate")
    fun reject(at:Int,value:Int,label:String) {
        val changed=donorBytes.copyOf();changed[at]=value.toByte()
        MessageDigest.getInstance("SHA-1").digest(changed.copyOfRange(0,changed.size-20)).copyInto(changed,changed.size-20)
        val target=HermesBundle(stock)
        check(runCatching { target.installDelayedPredicate(changed) }.isFailure) { "Accepted unsupported donor: $label" }
        check(target.delayedAppend==null) { "Failed donor mutated main: $label" }
    }
    reject(predicate.offset,255,"opcode")
    reject(predicate.offset+1,255,"register")
    reject(predicate.offset+2,1,"parent depth")
    reject(predicate.headerOffset+donor.format.largeHeaderSize-1,0x5a,"unknown flag")
    bundle.installDelayedPredicate(File(args[1]).readBytes())
    val embedded = bundle.preview()
    check(embedded.size > stock.size)
    check(embedded.copyOfRange(108,112).contentEquals(stock.copyOfRange(108,112)))
    val append = bundle.delayedAppend!!
    val restored = embedded.copyOf(stock.size)
    append.originalHeader.copyInto(restored, append.headerOffset)
    stock.copyOfRange(32,36).copyInto(restored,32)
    MessageDigest.getInstance("SHA-1").digest(restored.copyOfRange(0,restored.size-20)).copyInto(restored,restored.size-20)
    check(restored.contentEquals(stock)) { "All-off restoration is not stock-identical" }
    check(MessageDigest.getInstance("SHA-1").digest(embedded.copyOfRange(0,embedded.size-20))
        .contentEquals(embedded.copyOfRange(embedded.size-20,embedded.size)))
    check(runCatching { bundle.installDelayedPredicate(File(args[1]).readBytes()) }.isFailure)
    File(args[2]).writeBytes(embedded)
    File(args[3]).writeText(bundle.manifest())
    println("PASS full-header flags, bounded compiled predicate append, footer, exact off restoration")
}
