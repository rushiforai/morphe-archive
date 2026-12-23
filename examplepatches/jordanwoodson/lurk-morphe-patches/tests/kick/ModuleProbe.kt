package io.github.jordanwoodson.patches.kick.shared

import java.io.File
import java.util.zip.ZipFile

/** What the composer (runtime/kick/chat.js) uses of a module, looked for in the module's own code, functions included. */
private class Uses(val exports: List<String>, val functions: List<String> = emptyList(), val strings: List<String> = emptyList(),
                   val direct: Boolean = false)

private val MODULES = mapOf(
    // chatRoomStore.getState(), subscribe and setState; the store is made of slices, each a module of its own.
    "store" to Uses(listOf("chatRoomStore", "useChatroomStore"),
        strings = listOf("createStore", "createChatroomEmotesSlice", "createChatroomInputSlice")),
    // ImageCacheV2.getImage(url)
    "images" to Uses(listOf("ImageCacheV2"), listOf("getImage")),
    // useSessionStore.getState().status === 'authenticated'
    "session" to Uses(listOf("useSessionStore", "AppSessionTiming"), strings = listOf("status", "authenticated")),
    // getInternalInstanceHandleFromPublicInstance(ref), Fabric's: it reads the handle off the instance.
    "host" to Uses(listOf("getInternalInstanceHandleFromPublicInstance", "getNativeTagFromPublicInstance"),
        listOf("getInternalInstanceHandleFromPublicInstance"), direct = true),
    // Commands.setTextAndSelection and the view config of AndroidTextInput
    "input" to Uses(listOf("Commands", "__INTERNAL_VIEW_CONFIG", "AndroidTextInput"),
        strings = listOf("setTextAndSelection", "uiViewClassName", "mostRecentEventCount")),
)

/** The parts of the chat store the composer changes and calls, which the store module takes from these two. */
private val SLICES = mapOf(
    "emotes slice" to Uses(listOf("createChatroomEmotesSlice"), listOf("insertEmote", "autofillEmote", "setEmotes"),
        listOf("emotes", "emotesSections", "allowedEmotes")),
    "input slice" to Uses(listOf("createChatroomInputSlice"), listOf("setInputContent", "setSelection"),
        listOf("inputContent", "selection", "inputRef")),
)

/** The factory `global` registers as Metro module [id]: `__d(factory, id[, dependencies])`. */
private fun HermesBundle.factory(id: Int): HermesFunction {
    val define = stringId("__d")
    val global = instructions(function("global"))
    return global.indices.filter { index ->
        val number = global.getOrNull(index + 1) ?: return@filter false
        global[index].propertyId() == define && when (number.op) {
            HermesOp.LOAD_CONST_UINT8 -> number.u8(2) == id
            HermesOp.LOAD_CONST_INT -> number.u32(2) == id
            else -> false
        }
    }.map { index -> functions[global.subList(index + 2, index + 4).first { it.op == HermesOp.CREATE_CLOSURE }.u16(3)] }
        .singleOrNull() ?: error("module $id isn't registered once")
}

/**
 * Finds the five modules the 7TV composer uses in the stock bundle, as the patch does, and checks that each one's code
 * has what the composer calls and reads there, which the search itself doesn't look at. With a patched APK the module
 * numbers it carries (assets/lurk/locators.json, kick.third_party_emotes.module_*) must be the same.
 * Usage: ModuleProbe <stock index.android.bundle> [patched.apk]
 */
fun main(args: Array<String>) {
    val bundle = HermesBundle(File(args[0]).readBytes())
    val found = MODULES.mapValues { (_, uses) -> bundle.metroModule(uses.exports, direct = uses.direct) }
    check(found.values.toSet().size == found.size) { "two of the modules are the same one: $found" }
    for ((name, uses) in MODULES + SLICES) {
        val module = found[name] ?: bundle.metroModule(uses.exports, direct = uses.direct)
        val code = mutableListOf(bundle.factory(module))
        val ids = mutableSetOf(code[0].id)
        var next = 0
        while (next < code.size) bundle.closures(code[next++]).forEach { if (ids.add(it.id)) code += it }
        val functions = code.map { it.name }.toSet()
        // Names read as properties, loaded as strings, or kept in the keys and values of object and array literals.
        val strings = mutableSetOf<String>()
        for (function in code) for (instruction in bundle.instructions(function)) {
            (instruction.propertyId() ?: instruction.stringLoaded())?.let { strings += bundle.string(it) }
        }
        for (literal in bundle.literals) if (literal.function.id in ids) {
            strings += literal.keys.orEmpty().filterNotNull()
            strings += bundle.literalValues(literal).filter { it.type in 4..5 }.map { bundle.string(it.value.toInt()) }
        }
        val missing = uses.functions.filter { it !in functions } + uses.strings.filter { it !in strings }
        check(missing.isEmpty()) { "module $name ($module) has no ${missing.joinToString()}" }
        println("ok  $name is module $module: ${code.size} functions, with ${(uses.functions + uses.strings).joinToString()}")
    }
    check(runCatching { bundle.metroModule(listOf("missing-export")) }.isFailure) { "a missing export was found" }

    val recorded = args.getOrNull(1)?.let { apk ->
        ZipFile(apk).use { zip ->
            zip.getEntry("assets/lurk/locators.json")?.let { entry -> zip.getInputStream(entry).readBytes().decodeToString() }
        }
    }?.let { json ->
        Regex("\"kick\\.third_party_emotes\\.module_(\\w+)\":\"(\\d+)\"").findAll(json)
            .associate { it.groupValues[1] to it.groupValues[2].toInt() }
    }.orEmpty()
    if (recorded.isEmpty()) {
        println("SKIP: module numbers of a patched APK (" +
            (if (args.size > 1) "it has no 7TV emotes" else "none given") + ")")
    } else {
        check(recorded == found) { "the APK uses modules $recorded, the bundle has $found" }
        println("ok  the APK uses the same ${recorded.size} modules")
    }
    println("PASS: Kick's modules for the 7TV composer")
}
