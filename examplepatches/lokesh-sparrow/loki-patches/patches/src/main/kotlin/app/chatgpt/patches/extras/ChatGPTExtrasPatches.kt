/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.extras

import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.loki.patches.universal.menuFlagPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val EXTRAS = "Lapp/loki/extension/ChatGPTExtras;"

/** ChatGPT 1.2026.328's own (obfuscated) class, looked up by name; fails the patch, not the phone, if it is gone. */
private fun BytecodePatchContext.method(type: String, what: String, match: (MutableMethod) -> Boolean): MutableMethod =
    try {
        mutableClassDefBy(type).methods.first(match)
    } catch (e: Exception) {
        throw PatchException("ChatGPT: $what not found in this version ($type)")
    }

/** The one method that loads all of [strings]. */
private fun BytecodePatchContext.classDefByStrings(vararg strings: String): MutableMethod {
    var found: Pair<String, com.android.tools.smali.dexlib2.iface.Method>? = null
    classDefForEach { def ->
        def.methods.forEach { m ->
            val loaded = m.implementation?.instructions?.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
            }?.toSet() ?: return@forEach
            if (strings.all { it in loaded }) found = def.type to m
        }
    }
    val (type, m) = found ?: throw PatchException("ChatGPT: Settings list builder not found")
    return mutableClassDefBy(type).methods.first {
        it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
    }
}



private fun ClassDef.ctorParams(): List<List<String>> =
    methods.filter { it.name == "<init>" }.map { m -> m.parameterTypes.map { it.toString() } }

private fun Method.params() = parameterTypes.map { it.toString() }

private fun Method.strings(): Set<String> = implementation?.instructions?.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}?.toSet().orEmpty()

private fun obfuscated(type: String) = type.startsWith("L") && !type.contains('/')

private fun isStatic(flags: Int) = flags and AccessFlags.STATIC.value != 0

private fun javaName(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')

/** Section keys that only the method building the Settings list mentions. */
private val SETTINGS_KEYS = listOf("misc_section", "data_controls")

/** A Settings row's optional sixth argument: a text id up to 1.2026.342, a composable from 1.2026.349. Loki passes null. */
private val ROW_EXTRA = setOf("Ljava/lang/Integer;", "Lkotlin/jvm/functions/Function2;")

/** ChatGPT's renamed classes, found by shape; one lookup per patching run. */
private var namesCache: Map<String, String>? = null

/**
 * ChatGPT renames its classes in every build (two builds of 1.2026.328 differ completely), so every piece Loki uses is
 * found by its shape, never by name. Fails the patch, not the phone, if a piece is missing or not unique.
 */
internal fun BytecodePatchContext.chatGPTNames(): Map<String, String> {
    namesCache?.let { return it }
    val sections = mutableMapOf<String, String>() // class to its list type
    val builtBySettings = mutableSetOf<String>()
    val rows = mutableSetOf<Triple<String, String, String>>()
    val resources = mutableSetOf<String>()
    val sized = mutableSetOf<Pair<String, String>>()
    val composables = mutableSetOf<String>()
    val units = mutableSetOf<Pair<String, String>>()
    val menuItems = mutableSetOf<Pair<String, String>>()
    classDefForEach { def ->
        if (def.type.startsWith("Lapp/")) return@classDefForEach
        val own = obfuscated(def.type)
        val ctors = def.ctorParams()
        if (own) {
            ctors.forEach { p ->
                if (p.size == 4 && p[0] == "Ljava/lang/String;" && p[1] == "Ljava/lang/Integer;" &&
                    p[2] == "Ljava/lang/Integer;" && obfuscated(p[3]) && def.fields.count() == 4
                ) sections[def.type] = p[3]
                if (p.size == 8 && p[0] == "Ljava/lang/String;" && obfuscated(p[1]) && p[2] == "I" && obfuscated(p[3]) &&
                    p[4] == "I" && p[5] in ROW_EXTRA && p[6] == "Ljava/lang/Integer;" && p[7] == "I"
                ) rows += Triple(def.type, p[1], p[3])
                if (p == listOf("Ljava/util/Set;", "Ljava/lang/String;", "J", "J") &&
                    def.methods.any { "ResourceItem(qualifiers=" in it.strings() }
                ) resources += def.type
                if (p.size == 4 && obfuscated(p[0]) && p[1] == "F" && p[2] == p[0] && p[3] == "I") sized += def.type to p[0]
                if (p == listOf("I", "Ljava/lang/Object;", "Z") && "Lkotlin/jvm/functions/Function2;" in def.interfaces) composables += def.type
            }
            def.fields.firstOrNull { isStatic(it.accessFlags) && it.type == def.type }?.let { f ->
                // kotlin.Unit: just its INSTANCE and a toString that says so.
                if (def.fields.count() == 1 && def.interfaces.isEmpty() && def.methods.count() == 2 &&
                    def.methods.any { m -> m.name == "toString" && "kotlin.Unit" in m.strings() }
                ) units += def.type to f.name
            }
        }
        def.methods.forEach { m ->
            if (m.strings().containsAll(SETTINGS_KEYS)) {
                m.implementation!!.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
                    .mapTo(builtBySettings) { ((it as ReferenceInstruction).reference as TypeReference).type }
            }
            val p = m.params()
            if (isStatic(m.accessFlags) && m.returnType == "V" && p.size == 12 && p[1] == "I" &&
                p[2] == "Lkotlin/jvm/functions/Function0;" && p.subList(3, 8).all { it == "Z" } &&
                p[8] == "Lkotlin/jvm/functions/Function3;" && p[9] == "I" && p[11] == "I"
            ) menuItems += def.type to m.name
        }
    }
    fun <T> one(what: String, found: Collection<T>): T =
        found.singleOrNull() ?: throw PatchException("ChatGPT: $what not found by shape (${found.size})")
    // From 1.2026.349 another class has the same shape; the real one is what the Settings list is built from.
    val section = one("Settings section", sections.keys.filter { it in builtBySettings })
    val listType = sections.getValue(section)
    val (row, icon, action) = one("Settings row", rows)
    val resource = one("icon resource", resources)
    val (size, drawable) = one("icon size", sized)
    val composable = one("composable holder", composables)
    val (unit, unitField) = one("Unit", units)
    val (menuItem, menuItemMethod) = one("menu item builder", menuItems)

    val emptyLists = mutableSetOf<Pair<String, String>>()
    val urlActions = sortedSetOf<String>()
    val holders = sortedSetOf<String>()
    val draws = mutableSetOf<Triple<String, String, String>>()
    classDefForEach { def ->
        if (!obfuscated(def.type)) return@classDefForEach
        def.methods.forEach { m ->
            val p = m.params()
            if (isStatic(m.accessFlags) && p.isEmpty() && m.returnType == listType) emptyLists += def.type to m.name
            if (isStatic(m.accessFlags) && m.returnType == "V" && p.size == 7 && p[1] == icon && p[3] == "J" &&
                p[5] == "I" && p[6] == "I" && obfuscated(p[2])
            ) draws += Triple(def.type, m.name, p[2])
        }
        if (action in def.interfaces && def.ctorParams().any { it == listOf("Ljava/lang/String;") }) urlActions += def.type
        if (def.superclass == icon && def.fields.any { isStatic(it.accessFlags) && it.type == def.type }) holders += def.type
    }
    val (emptyList, emptyListMethod) = one("empty list", emptyLists)
    val (iconDraw, iconDrawMethod, modifierType) = one("icon painter", draws)
    // Several actions take a String. The link action is the one whose branch in the Settings click handler (the
    // method taking just an action) is the plain "open this URL": instance-of, read the string, hand it on, return.
    // Other String actions sit behind conditions (subscriptions, account ids) and are much longer branches, and a
    // row carrying one of those never reaches the handler. Measured as instructions from the instance-of to the
    // branch's return; the shortest wins.
    val actionType = action
    val branch = mutableMapOf<String, Int>()
    val searches = mutableMapOf<String, Boolean>()
    // The handler hands the string to a helper, and only the search helper mentions a search query. Resolving that
    // one call is what separates the link action from the search action when both branches are the same length.
    fun mentionsSearch(reference: MethodReference): Boolean {
        var found = false
        classDefForEach { def ->
            if (found || def.type != reference.definingClass) return@classDefForEach
            def.methods.forEach { method ->
                if (found) return@forEach
                if (method.name != reference.name) return@forEach
                if (method.parameterTypes.toList() != reference.parameterTypes.toList()) return@forEach
                method.implementation?.instructions?.forEach { instruction ->
                    val text = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                    if (text != null && text.contains("search", ignoreCase = true)) found = true
                }
            }
        }
        return found
    }
    classDefForEach { def ->
        if (!obfuscated(def.type)) return@classDefForEach
        def.methods.forEach { m ->
            if (isStatic(m.accessFlags) || m.returnType != "V" || m.params() != listOf(actionType)) return@forEach
            val code = m.implementation?.instructions?.toList() ?: return@forEach
            code.forEachIndexed { i, ins ->
                if (ins.opcode != Opcode.INSTANCE_OF) return@forEachIndexed
                val t = ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type ?: return@forEachIndexed
                if (t !in urlActions) return@forEachIndexed
                val end = (i + 1 until code.size).firstOrNull { code[it].opcode == Opcode.RETURN_VOID } ?: return@forEachIndexed
                val helper = code.subList(i, end).firstNotNullOfOrNull { step ->
                    val reference = (step as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.takeIf { it.definingClass != actionType && it.parameterTypes.contains("Ljava/lang/String;") }
                }
                val search = helper != null && mentionsSearch(helper)
                java.util.logging.Logger.getLogger("Loki").info("chatgpt link: ${def.type}->${m.name} action=$t length=${end - i} search=$search")
                branch[t] = minOf(branch[t] ?: Int.MAX_VALUE, end - i)
                searches[t] = (searches[t] ?: false) || search
            }
        }
    }
    val ordered = branch.entries.sortedWith(compareBy({ searches[it.key] ?: false }, { it.value }))
    val best = ordered.firstOrNull()
    val runnerUp = ordered.getOrNull(1)
    val urlAction = best?.takeIf { candidate ->
        runnerUp == null ||
            (searches[candidate.key] ?: false) != (searches[runnerUp.key] ?: false) ||
            candidate.value != runnerUp.value
    }?.key ?: throw PatchException(
        "ChatGPT: link action not found by shape (candidates=${urlActions.size}, branches=$branch, search=$searches)",
    )
    // Every one of ChatGPT's icons is such a holder; Loki only borrows the class shape (and one as a fallback icon).
    val holder = holders.firstOrNull() ?: throw PatchException("ChatGPT: icon holder not found by shape")

    val modifiers = mutableSetOf<Pair<String, String>>()
    classDefForEach { def ->
        if (!obfuscated(def.type) || modifierType !in def.interfaces) return@classDefForEach
        val f = def.fields.singleOrNull() ?: return@classDefForEach
        if (isStatic(f.accessFlags) && f.type == def.type) modifiers += def.type to f.name
    }
    val (modifier, modifierField) = one("empty modifier", modifiers)

    return mapOf(
        "section" to section, "list" to listType, "emptyList" to emptyList, "emptyListMethod" to emptyListMethod,
        "row" to row, "icon" to icon, "action" to action, "urlAction" to urlAction,
        "iconHolder" to holder,
        "sized" to size, "drawable" to drawable, "resource" to resource, "menuItem" to menuItem,
        "menuItemMethod" to menuItemMethod, "iconDraw" to iconDraw, "iconDrawMethod" to iconDrawMethod,
        "modifier" to modifier, "modifierField" to modifierField, "composable" to composable, "unit" to unit,
        "unitField" to unitField,
    ).mapValues { (key, value) -> if (key.endsWith("Method") || key.endsWith("Field")) value else javaName(value) }
        .also { namesCache = it }
}

/** Writes the names into the extension (ChatGPTNames.table()). */
private fun BytecodePatchContext.writeNames(names: Map<String, String>) {
    val table = mutableClassDefBy("Lapp/loki/extension/ChatGPTNames;").methods.first { it.name == "table" }
    val index = table.implementation!!.instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "LOKI_CHATGPT_NAMES"
    }
    val register = (table.getInstruction(index) as OneRegisterInstruction).registerA
    val value = names.entries.joinToString(";") { "${it.key}=${it.value}" }
    table.replaceInstruction(index, "const-string v$register, \"$value\"")
}

private val settingsRowLabel = resourcePatch {
    execute {
        // Loki's puzzle piece (same shape as in the Loki menu), as a ChatGPT icon file.
        val icons = get("assets").resolve("composeResources/com.openai.kmp.platform.design.resources/drawable")
        if (!icons.isDirectory) throw PatchException("ChatGPT: icon folder not found")
        icons.resolve("loki_puzzle_24.xml").writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp"
                android:height="24dp"
                android:viewportWidth="24"
                android:viewportHeight="24">
                <path
                    android:fillColor="#FF000000"
                    android:pathData="M20.5,11H19V7c0,-1.1 -0.9,-2 -2,-2h-4V3.5C13,2.12 11.88,1 10.5,1S8,2.12 8,3.5V5H4c-1.1,0 -1.99,0.9 -1.99,2v3.8H3.5c1.49,0 2.7,1.21 2.7,2.7s-1.21,2.7 -2.7,2.7H2V20c0,1.1 0.9,2 2,2h3.8v-1.5c0,-1.49 1.21,-2.7 2.7,-2.7 1.49,0 2.7,1.21 2.7,2.7V22H17c1.1,0 2,-0.9 2,-2v-4h1.5c1.38,0 2.5,-1.12 2.5,-2.5S21.88,11 20.5,11z" />
            </vector>
            """.trimIndent() + "\n",
        )
        document("res/values/strings.xml").use { document ->
            val root = document.documentElement
            for (i in 0 until root.childNodes.length) {
                val node = root.childNodes.item(i)
                if (node is Element && node.getAttribute("name") == "loki_patches_row") return@use
            }
            root.appendChild(document.createElement("string").apply {
                setAttribute("name", "loki_patches_row")
                textContent = "Loki Patches"
            })
        }
    }
}

/**
 * The Loki Patches card in ChatGPT's Settings, right below Account. Part of the Loki Patches screen itself, like the
 * entry in every other app: not listed as a patch of its own, it comes with any ChatGPT patch.
 */
internal val settingsRowPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuPatch)
    dependsOn(settingsRowLabel)

    execute {
        val names = chatGPTNames()
        writeNames(names)

        // The Settings list is built in one lambda (pxn0.invoke): one section after another, the always-present
        // "misc_section" (General ... Ads controls), then "logout_section" only on some setups. The hook runs once the
        // list holds misc_section, and settingsSection puts our own card right below the Account card.
        val build = classDefByStrings("misc_section", "data_controls")
        val code = build.implementation!!.instructions.toList()
        val misc = code.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "misc_section"
        }
        val add = (misc + 1 until code.size).first {
            (code[it].opcode == Opcode.INVOKE_INTERFACE || code[it].opcode == Opcode.INVOKE_VIRTUAL) &&
                ((code[it] as ReferenceInstruction).reference as MethodReference).name == "add"
        }
        val sections = (build.getInstruction(add) as FiveRegisterInstruction).registerC
        val after = if (code.getOrNull(add + 1)?.opcode == Opcode.MOVE_RESULT) add + 2 else add + 1
        build.addInstruction(after, "invoke-static/range {v$sections .. v$sections}, $EXTRAS->settingsSection(Ljava/util/List;)V")

        // Settings click handler: the one method taking just a Settings action and returning nothing.
        val action = "L" + names.getValue("action").replace('.', '/') + ";"
        val clicks = mutableListOf<Pair<String, com.android.tools.smali.dexlib2.iface.Method>>()
        classDefForEach { def ->
            if (!obfuscated(def.type)) return@classDefForEach
            def.methods.forEach { m ->
                if (!isStatic(m.accessFlags) && m.returnType == "V" && m.params() == listOf(action)) clicks += def.type to m
            }
        }
        // A method taking the action type is not enough: the real dispatcher branches on the URL action with
        // instance-of. Requiring that here turns a renamed/reshuffled build into a patch failure instead of a
        // Settings row that renders and does nothing.
        val urlActionType = "L" + names.getValue("urlAction").replace('.', '/') + ";"
        val dispatchers = clicks.filter { (type, m) ->
            val body = classDefBy(type).methods
                .first { it.name == m.name && it.parameterTypes == m.parameterTypes }
                .implementation?.instructions ?: return@filter false
            body.any { ins ->
                ins.opcode == Opcode.INSTANCE_OF &&
                    ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == urlActionType
            }
        }
        if (dispatchers.size != 1) {
            throw PatchException("ChatGPT: settings dispatcher not found (${dispatchers.size} of ${clicks.size})")
        }
        val (clickType, clickMethod) = dispatchers.single()
        val click = mutableClassDefBy(clickType).methods.first {
            it.name == clickMethod.name && it.parameterTypes == clickMethod.parameterTypes
        }
        click.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p1}, $EXTRAS->settingsAction(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :loki_keep
                return-void
            """,
            ExternalLabel("loki_keep", click.getInstruction(0)),
        )
    }
}

@Suppress("unused")
val temporaryByDefaultPatch = bytecodePatch(
    name = "Temporary chats by default (ChatGPT)",
    description = "Every new chat starts as a temporary chat: not saved to history, not used for training.",
    default = false,
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.loki.menu.tempchat"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        // The new-conversation builder (fb00.g in 1.2026.335, eky.g in 1.2026.342) is the static default-arguments
        // function g(self, mode, ..., isTemporaryChat, ..., mask1, mask2): param 10 is isTemporaryChat and bit 1024 of
        // the first mask (second-to-last int) means "not temporary". Its parameter count moves between builds (40 ->
        // 38), so it is found by shape plus its second parameter, the conversation-mode enum (Voice / Sketch /
        // Whisper). The registers are worked out from the parameter list, so a dropped field changes nothing here.
        // The mode enum (Text / Voice / Sketch / Whisper ...) keeps its constant names only as strings in its own
        // <clinit>; the field names are obfuscated. Its type is the builder's second parameter.
        fun loads(m: com.android.tools.smali.dexlib2.iface.Method) = m.implementation?.instructions?.mapNotNull {
            ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
        }?.toSet().orEmpty()
        val modes = mutableSetOf<String>()
        classDefForEach { def ->
            if (!obfuscated(def.type)) return@classDefForEach
            val init = def.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val strings = loads(init)
            if ("Voice" in strings && "Whisper" in strings && "Sketch" in strings) modes += def.type
        }
        val builders = mutableListOf<Pair<String, com.android.tools.smali.dexlib2.iface.Method>>()
        classDefForEach { def ->
            if (!obfuscated(def.type)) return@classDefForEach
            def.methods.forEach { m ->
                val types = m.parameterTypes.map { it.toString() }
                if (types.size !in 30..60 || types[0] != def.type || types[1] !in modes || types[9] != "Z") return@forEach
                if (types[types.size - 1] != "I" || types[types.size - 2] != "I") return@forEach
                if (!obfuscated(m.returnType) || m.returnType == def.type) return@forEach
                builders += def.type to m
            }
        }
        val (builderType, builderMethod) = builders.distinctBy { it.first + it.second.name }.singleOrNull()
            ?: throw PatchException("ChatGPT: new chat builder not found (${builders.size})")
        val build = mutableClassDefBy(builderType).methods.first {
            it.name == builderMethod.name && it.parameterTypes == builderMethod.parameterTypes
        }
        val types = build.parameterTypes.map { it.toString() }
        fun register(index: Int) = "p" + types.subList(0, index).sumOf { if (it == "J" || it == "D") 2 else 1 }.toInt()
        val temporary = register(9)
        val mask = register(types.size - 2)
        build.addInstructions(
            0,
            """
                invoke-static/range {$temporary .. $temporary}, $EXTRAS->temporary(Z)Z
                move-result $temporary
                invoke-static/range {$mask .. $mask}, $EXTRAS->temporaryMask(I)I
                move-result $mask
            """,
        )
    }
}

@Suppress("unused")
val plainCopyPatch = bytecodePatch(
    name = "Copy answers as plain text (ChatGPT)",
    description = "Copying an answer gives clean text: no ** stars, # headings or [link](...) marks. Code is kept as is.",
    default = false,
) {
    category("Feature")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.loki.menu.plaincopy"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        var changed = 0
        classDefForEach { def ->
            if (def.type.startsWith("Lapp/loki/")) return@classDefForEach
            val hits = def.methods.mapNotNull { m ->
                val idx = m.implementation?.instructions?.withIndex()?.filter { (_, ins) ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((ins as ReferenceInstruction).reference as MethodReference).let {
                            it.definingClass == "Landroid/content/ClipboardManager;" && it.name == "setPrimaryClip"
                        }
                }?.map { it.index }.orEmpty()
                if (idx.isEmpty()) null else m to idx
            }
            if (hits.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            hits.forEach { (m, idx) ->
                val target = mutable.methods.first { it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType }
                idx.forEach { i ->
                    val ins = target.getInstruction(i) as FiveRegisterInstruction
                    target.replaceInstruction(
                        i,
                        "invoke-static {v${ins.registerC}, v${ins.registerD}}, $EXTRAS->setClip(Landroid/content/ClipboardManager;Landroid/content/ClipData;)V",
                    )
                    changed++
                }
            }
        }
        if (changed == 0) throw PatchException("ChatGPT: no copy-to-clipboard call found")
        java.util.logging.Logger.getLogger("Loki").info("Copy answers as plain text (ChatGPT): $changed copy calls routed")
    }
}

@Suppress("unused")
val ownBrowserPatch = bytecodePatch(
    name = "Open links in your browser (ChatGPT)",
    description = "Links open in your default browser app instead of ChatGPT's in-app browser tab.",
    default = false,
) {
    category("Feature")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.loki.menu.extbrowser"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        // Custom-tab builder h1y.a(): fills the VIEW intent with tab extras and returns the launcher.
        val tabs = mutableListOf<Pair<String, com.android.tools.smali.dexlib2.iface.Method>>()
        classDefForEach { def ->
            if (!obfuscated(def.type)) return@classDefForEach
            def.methods.forEach { m ->
                if (m.parameterTypes.isEmpty() && m.returnType.startsWith("L") &&
                    "androidx.browser.customtabs.extra.SHARE_STATE" in m.strings()
                ) tabs += def.type to m
            }
        }
        val (tabType, tabMethod) = tabs.singleOrNull()
            ?: throw PatchException("ChatGPT: browser tab builder not found (${tabs.size})")
        val build = mutableClassDefBy(tabType).methods.first {
            it.name == tabMethod.name && it.parameterTypes == tabMethod.parameterTypes
        }
        val returns = build.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }.reversed()
        returns.forEach { i ->
            val r = (build.getInstruction(i) as OneRegisterInstruction).registerA
            build.addInstruction(i, "invoke-static/range {v$r .. v$r}, $EXTRAS->browser(Ljava/lang/Object;)V")
        }
    }
}
