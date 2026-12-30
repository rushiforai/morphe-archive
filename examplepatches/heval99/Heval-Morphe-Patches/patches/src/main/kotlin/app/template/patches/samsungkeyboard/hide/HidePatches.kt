// Based on bearinmindcat/morphe-patches (GPL-3.0), https://github.com/bearinmindcat/morphe-patches:
// patches/src/main/kotlin/org/ungoogled/patches/samsungkeyboard/sboard/FeaturePatches.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: switches in Patch settings instead of one build, own
// anchors and further patches added.

package app.template.patches.samsungkeyboard.hide

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.requireLocal
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.samsungkeyboard.misc.SAMSUNG_KEYBOARD_EXTENSION
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.morphe.patcher.Fingerprint
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.addHevalValueHelper
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.filterThroughHevalHelper
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

internal const val HIDE = "Lapp/template/extension/samsungkeyboard/hide/Hide;"
private const val EXTENSION_PREFIX = "Lapp/template/extension/"

/** Patch settings ids; `hide/Hide.java` reads the same ones. */
internal const val HIDE_GALAXY_AI = "samsungkeyboard.hide_galaxy_ai"
internal const val HIDE_TRANSLATE = "samsungkeyboard.hide_translate"
internal const val HIDE_SAMSUNG_PASS = "samsungkeyboard.hide_samsung_pass"
internal const val HIDE_STORE_LINKS = "samsungkeyboard.hide_store_links"
internal const val HIDE_BITMOJI = "samsungkeyboard.hide_bitmoji"
internal const val HIDE_PREDICTIVE_PROMPT = "samsungkeyboard.hide_predictive_prompt"
internal const val HIDE_TIPS = "samsungkeyboard.hide_tips"
internal const val HIDE_NEW_BADGES = "samsungkeyboard.hide_new_badges"
internal const val NO_CONTACTS_ACCESS = "samsungkeyboard.no_contacts_access"
internal const val HIDE_SPACE_LABEL = "samsungkeyboard.hide_space_label"

private const val STRING = "Ljava/lang/String;"
private const val CONTEXT = "Landroid/content/Context;"
private const val BUNDLE = "Landroid/os/Bundle;"

/** SemFloatingFeature / SemCscFeature getters the keyboard reads its feature switches with. */
internal const val FLOATING_GET_BOOLEAN = "Lcom/samsung/android/feature/SemFloatingFeature;->getBoolean(Ljava/lang/String;)Z"
internal const val CSC_GET_STRING_1 = "Lcom/samsung/android/feature/SemCscFeature;->getString(Ljava/lang/String;)Ljava/lang/String;"
internal const val CSC_GET_STRING_2 = "Lcom/samsung/android/feature/SemCscFeature;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"

/** One UI's switch that turns the phone's on-device Galaxy AI off; the keyboard drops every Galaxy AI entry with it. */
internal const val NATIVE_AI_OFF = "SEC_FLOATING_FEATURE_COMMON_DISABLE_NATIVE_AI"

/** Logged when the work-profile (Knox) Galaxy AI policy cannot be read; its class answers "is Galaxy AI greyed out?". */
internal const val GALAXY_AI_POLICY_LOG = "Galaxy Ai restriction is null"

/** The region's (CSC) list of toolbar apps to leave out; "bitmoji" in it removes the Bitmoji sticker service. */
internal const val TOOLBAR_APP_LIST = "CscFeature_Sip_DisableToolbarAppList"

/** Logged when the sticker bar's store button cannot name Galaxy Store; the button's code sits right before. */
internal const val STORE_NAME_LOG = "getStoreName failed"

/** Logged as each toolbar button is registered (its one-argument registration method). */
internal const val ADD_BUTTON_LOG = "addBee : "

/** The keyboard's preference listing the languages still waiting for their predictive text download. */
internal const val WAITING_LANGUAGES = "NEED_TO_DOWNLOAD_SELECTED_LANGUAGES"
internal const val PREFS_GET_STRING = "Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"

/** The keyboard's pop-up tips (space bar, auto-replace, stickers) are all inflated from this one binding. */
internal const val SMART_TIP_BINDING = "Lcom/samsung/android/honeyboard/base/databinding/SmartTipLayoutBinding;"

/** Keys only the settings' row visibility checks name (in 5.9.50.48 inside the checks' Boolean parts). */
internal val VISIBILITY_MARKERS = listOf("landscape_view_type", "split_keyboard_land")
internal const val SEARCH_VISIBILITY_MARKER = "split_keyboard_land"

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun MethodReference.key() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun Instruction.call() = methodRef()?.key()
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.strings() = code().mapNotNull { it.string() }
private fun Method.params() = parameterTypes.map(CharSequence::toString)
private fun Method.key() = "$definingClass->$name(${params().joinToString("")})$returnType"
private val Method.isStatic get() = AccessFlags.STATIC.isSet(accessFlags)

/** The registers an invoke passes, in order. */
private fun Instruction.argumentRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/** Every method of the app (not of our extensions) with code that matches [predicate]. */
private fun BytecodePatchContext.methodsWhere(predicate: (Method) -> Boolean): List<Method> {
    val found = mutableListOf<Method>()
    classDefForEach { c ->
        if (!c.type.startsWith(EXTENSION_PREFIX)) c.methods.filterTo(found) { it.implementation != null && predicate(it) }
    }
    return found
}

private fun BytecodePatchContext.methodsWithString(string: String) = methodsWhere { m -> m.code().any { it.string() == string } }

private fun BytecodePatchContext.mutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType && it.params() == method.params()
    }

/** The register of the first parameter of type [type] ("p1" for an instance method's first). */
private fun Method.parameterRegister(type: String): String {
    val index = params().indexOf(type)
    if (index < 0) throw PatchException("$definingClass->$name has no $type parameter")
    return "p${index + if (isStatic) 0 else 1}"
}

/** A read of a One UI switch: the getter's move-result at [result] keeps the answer in [register]. */
private class SwitchRead(val method: MutableMethod, val result: Int, val register: Int)

/**
 * Every read of the switch [key] through one of [getters]: the key's string, within 8 instructions the getter with it as
 * an argument, then its move-result. Indexes are taken from the current (mutable) code, so earlier edits by other patches
 * do not shift them; each method's reads come last-first, so editing them in order keeps the others valid.
 */
private fun BytecodePatchContext.switchReads(key: String, getters: Set<String>): List<SwitchRead> {
    val reads = mutableListOf<SwitchRead>()
    for (reader in methodsWithString(key)) {
        val method = mutable(reader)
        val code = method.code()
        for (index in code.indices.filter { code[it].string() == key }.reversed()) {
            val keyRegister = (code[index] as OneRegisterInstruction).registerA
            val read = (index + 1 until minOf(index + 8, code.size)).firstOrNull {
                code[it].call() in getters && keyRegister in code[it].argumentRegisters()
            } ?: continue
            val result = code.getOrNull(read + 1)
                ?.takeIf { it.opcode == Opcode.MOVE_RESULT || it.opcode == Opcode.MOVE_RESULT_OBJECT } ?: continue
            reads += SwitchRead(method, read + 1, (result as OneRegisterInstruction).registerA)
        }
    }
    if (reads.isEmpty()) throw PatchException("the keyboard's switch $key is not read through $getters")
    return reads
}

/** A `(Z)Z` helper on the reader's class that answers true while [id] is on, and the keyboard's own value while off. */
private fun BytecodePatchContext.forceTrue(read: SwitchRead, id: String, helperName: String) {
    val helper = mutableClassDefBy(read.method.definingClass).addHevalValueHelper(id, helperName, "Z") { v -> "const/4 $v, 0x1\nreturn $v" }
    read.method.filterThroughHevalHelper(read.result + 1, read.register, helper)
}

/** The extension class every hide patch answers through. */
private val hideExtensionPatch = bytecodePatch(
    description = "Merges the answers of the Samsung Keyboard hide patches.",
) {
    extendWith(SAMSUNG_KEYBOARD_EXTENSION)

    execute {
        classDefBy(HIDE)
    }
}

/**
 * The settings' row visibility checks: a `(key, Context[, Bundle]) -> Boolean` dispatcher that asks Boolean parts in turn
 * (the part that names [markers] is one of them). Returns the dispatchers; fails when there is none.
 */
private fun BytecodePatchContext.rowDispatchers(parameters: List<String>, markers: List<String>): List<Method> {
    val parts = methodsWhere { m ->
        m.params() == parameters && (m.returnType == "Ljava/lang/Boolean;" || m.returnType == "Z") && m.strings().containsAll(markers)
    }
    if (parts.isEmpty()) throw PatchException("no settings row visibility part ${parameters.joinToString("")} names $markers")
    val partKeys = parts.map { it.key() }.toSet()
    val dispatchers = methodsWhere { m ->
        m.returnType == "Z" && m.params() == parameters && (m.key() in partKeys || m.code().any { it.call() in partKeys })
    }
    if (dispatchers.isEmpty()) throw PatchException("no settings row visibility check ${parameters.joinToString("")} asks $partKeys")
    return dispatchers
}

/**
 * Hides settings rows by key: each row visibility check (the settings pages' and the settings search's) first asks
 * Hide.settingsRow, which answers "hidden" only for the rows of a hide switch that is on.
 */
private val settingsRowsHookPatch = bytecodePatch(
    description = "Lets the hide patches remove rows from the keyboard's settings.",
) {
    dependsOn(hideExtensionPatch)

    execute {
        // Validate both families first, then edit.
        val checks = (rowDispatchers(listOf(STRING, CONTEXT, BUNDLE), VISIBILITY_MARKERS) +
            rowDispatchers(listOf(STRING, CONTEXT), listOf(SEARCH_VISIBILITY_MARKER))).map { mutable(it) }
        checks.forEach { it.requireLocal() }
        for (check in checks) {
            val key = check.parameterRegister(STRING)
            check.addInstructionsWithLabelsChecked(
                0,
                """
                    invoke-static/range { $key .. $key }, $HIDE->settingsRow(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :morphe_stock
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("morphe_stock", check.getInstruction(0)),
            )
            log.info("Hide: settings rows checked in ${check.definingClass}->${check.name}")
        }
    }
}

/**
 * Removes toolbar buttons by id: the toolbar's registration of each button drops (and destroys) the ones Hide.toolbarButton
 * names, as it already does for buttons that are "dead" on a phone. Their visibility can only grey a button out.
 */
private val toolbarButtonsHookPatch = bytecodePatch(
    description = "Lets the hide patches remove toolbar buttons.",
) {
    dependsOn(hideExtensionPatch)

    execute {
        val registration = methodsWithString(ADD_BUTTON_LOG).singleOrNull { it.returnType == "V" && it.parameterTypes.size == 1 }
            ?: throw PatchException("the toolbar's button registration ($ADD_BUTTON_LOG) was not found")
        val method = mutable(registration)
        method.requireLocal()
        val code = method.code()
        fun reference(name: String, type: String) = code.mapNotNull { it.methodRef() }
            .firstOrNull { it.name == name && it.parameterTypes.isEmpty() && it.returnType == type }
            ?: throw PatchException("the toolbar's button registration has no $name()")
        val getId = reference("getBeeId", STRING)
        val destroy = reference("onDestroy", "V")
        fun kind(owner: String) =
            if (classDefByOrNull(owner)?.accessFlags?.let { AccessFlags.INTERFACE.isSet(it) } == true) "interface" else "virtual"
        val button = if (method.isStatic) "p0" else "p1"
        method.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-${kind(getId.definingClass)}/range { $button .. $button }, ${getId.key()}
                move-result-object v0
                invoke-static/range { v0 .. v0 }, $HIDE->toolbarButton(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :morphe_keep
                invoke-${kind(destroy.definingClass)}/range { $button .. $button }, ${destroy.key()}
                return-void
            """,
            ExternalLabel("morphe_keep", method.getInstruction(0)),
        )
        log.info("Hide: toolbar buttons checked in ${method.definingClass}->${method.name}")
    }
}

@Suppress("unused")
val hideGalaxyAiPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_GALAXY_AI,
        name = "Hide Galaxy AI",
        description = "Removes Galaxy AI from the toolbar, stickers and settings. The Translate button is not part of it.",
        checklist = "Hide buttons and links",
        label = "Galaxy AI, also in settings; not the Translate button",
        icon = "app:ic_intelligence_galaxyai_4point_star",
        category = SamsungKeyboardControlsCategory.TOOLBAR,
        // The phone's switch is read once when the keyboard's feature table is built.
        restartRequired = true,
    ),
    default = false,
    dependencies = setOf(settingsRowsHookPatch, toolbarButtonsHookPatch),
) {
    val what = "Hide Galaxy AI"
    // Validate every site first, then edit.
    // 1. The keyboard asks One UI whether on-device AI is off (the features table and the object capture SDK).
    val reads = switchReads(NATIVE_AI_OFF, setOf(FLOATING_GET_BOOLEAN))
    // 2. What the switch does not reach asks the Galaxy AI policy a work profile can set ("greyed out?").
    val policyReaders = methodsWithString(GALAXY_AI_POLICY_LOG)
    if (policyReaders.isEmpty()) throw PatchException("$what: the Galaxy AI policy reader ($GALAXY_AI_POLICY_LOG) was not found")
    val readerKeys = policyReaders.map { it.key() }.toSet()
    val readerClasses = policyReaders.map { it.definingClass }.toSet()
    val checks = methodsWhere { m ->
        m.returnType == "Z" && m.params() == listOf(STRING) && m.definingClass in readerClasses &&
            (GALAXY_AI_POLICY_LOG in m.strings() || m.code().any { it.call() in readerKeys })
    }.map { mutable(it) }
    if (checks.isEmpty()) throw PatchException("$what: the Galaxy AI policy check was not found")

    // While the switch is on, the switch reads "AI off": the writing-assist button, panel, suggested replies and the AI
    // stickers go, as on a phone without Galaxy AI.
    reads.forEach { forceTrue(it, HIDE_GALAXY_AI, "morpheHevalHideGalaxyAi") }
    // ...and the policy says "greyed out" for every Galaxy AI key.
    checks.forEach { it.hevalReturnEarly(HIDE_GALAXY_AI, true) }
    // 3. The settings rows and the toolbar buttons go through the shared hooks (Hide.settingsRow, Hide.toolbarButton).
    log.info("$what: ${reads.size} switch reads, ${checks.size} policy checks")
}

@Suppress("unused")
val hideTranslatePatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_TRANSLATE,
        name = "Hide Translate",
        description = "Removes the Translate button from the toolbar.",
        checklist = "Hide buttons and links",
        label = "Translate",
        icon = "app:ic_toolbar_translate",
        category = SamsungKeyboardControlsCategory.TOOLBAR,
        restartRequired = true,
    ),
    default = false,
    dependencies = setOf(toolbarButtonsHookPatch),
) {
    // The toolbar hook drops "translation" and "sogou_translation" while the switch is on (Hide.toolbarButton).
}

@Suppress("unused")
val hideSamsungPassPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_SAMSUNG_PASS,
        name = "Hide Samsung Pass",
        description = "Removes the Samsung Pass button from the toolbar.",
        checklist = "Hide buttons and links",
        label = "Samsung Pass",
        icon = "lock",
        category = SamsungKeyboardControlsCategory.TOOLBAR,
        restartRequired = true,
    ),
    default = false,
    dependencies = setOf(toolbarButtonsHookPatch),
) {
    // The toolbar hook drops the Samsung Pass plugin's button while the switch is on (Hide.toolbarButton).
}

@Suppress("unused")
val hideStoreLinksPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_STORE_LINKS,
        name = "Hide store links",
        description = "Removes the Galaxy Store sticker button and Contact us.",
        checklist = "Hide buttons and links",
        label = "Galaxy Store sticker button and Contact us",
        icon = "app:ic_galaxy_store",
        category = SamsungKeyboardControlsCategory.TOOLBAR,
    ),
    default = false,
    dependencies = setOf(settingsRowsHookPatch),
) {
    val what = "Hide store links"
    // 1. The sticker bar's "+" opens Galaxy Store's sticker shop; the bar already hides it in some phone states (a ()Z
    //    test right before setVisibility(VISIBLE), which jumps to the hide when true). While the switch is on, that
    //    test reads true.
    val sites = methodsWithString(STORE_NAME_LOG).map { method ->
        val mutable = mutable(method)
        val code = mutable.code()
        val show = code.indices.firstOrNull { i ->
            i >= 3 && code[i].call() == "Landroid/view/View;->setVisibility(I)V" &&
                (code[i - 1] as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
                code[i - 2].opcode == Opcode.IF_NEZ &&
                code[i - 3].opcode == Opcode.MOVE_RESULT &&
                (code[i - 3] as OneRegisterInstruction).registerA == (code[i - 2] as OneRegisterInstruction).registerA &&
                code.getOrNull(i - 4)?.methodRef()?.let { it.returnType == "Z" && it.parameterTypes.isEmpty() } == true
        } ?: throw PatchException("$what: the sticker store button's hide test was not found in ${method.definingClass}->${method.name}")
        Triple(mutable, show - 2, (code[show - 2] as OneRegisterInstruction).registerA)
    }
    if (sites.isEmpty()) throw PatchException("$what: the sticker bar's store button ($STORE_NAME_LOG) was not found")
    for ((method, branch, register) in sites) {
        val helper = mutableClassDefBy(method.definingClass)
            .addHevalValueHelper(HIDE_STORE_LINKS, "morpheHevalHideStoreButton", "Z") { v -> "const/4 $v, 0x1\nreturn $v" }
        method.filterThroughHevalHelper(branch, register, helper)
    }
    // 2. Settings: "Contact us" (Samsung Members) goes through the shared row hook (Hide.settingsRow).
    log.info("$what: ${sites.size} store buttons")
}

@Suppress("unused")
val hideBitmojiPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_BITMOJI,
        name = "Hide Bitmoji",
        description = "Removes the Bitmoji sticker service.",
        checklist = "Hide buttons and links",
        label = "Bitmoji",
        icon = "person",
        category = SamsungKeyboardControlsCategory.TOOLBAR,
        // The features table reads the list once.
        restartRequired = true,
    ),
    default = false,
    dependencies = setOf(hideExtensionPatch),
) {
    // Every read of the region's toolbar app list goes through Hide.toolbarAppList, which adds "bitmoji" while the
    // switch is on (the keyboard leaves Bitmoji out when the list names it).
    val reads = switchReads(TOOLBAR_APP_LIST, setOf(CSC_GET_STRING_1, CSC_GET_STRING_2))
    for (read in reads) {
        if (read.method.code()[read.result].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Hide Bitmoji: ${read.method.definingClass}->${read.method.name} does not keep the list as an object")
        }
    }
    for (read in reads) {
        val r = "v${read.register}"
        read.method.addInstructionsAtControlFlowLabelChecked(
            read.result + 1,
            """
                invoke-static/range { $r .. $r }, $HIDE->toolbarAppList(Ljava/lang/String;)Ljava/lang/String;
                move-result-object $r
            """,
        )
    }
    log.info("Hide Bitmoji: ${reads.size} list reads")
}

@Suppress("unused")
val hidePredictiveTextPromptPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_PREDICTIVE_PROMPT,
        name = "Hide predictive text download prompt",
        description = "Stops asking to download predictive text on phones other than Galaxy.",
        category = SamsungKeyboardControlsCategory.POPUPS,
    ),
    dependencies = setOf(hideExtensionPatch),
) {
    val what = "Hide predictive text download prompt"
    // Predictive text comes only from Samsung's Galaxy Store server, which refuses every phone but a Galaxy. The keyboard
    // keeps a list of languages whose prediction model is still to be downloaded and keeps asking from it (the settings
    // banner, the toolbar settings button's dot, swipe typing's prompt). Every SharedPreferences.getString in a method
    // that names the list goes through Hide.waiting, which answers the list's reads (by key, at run time) and passes
    // every other read through. The list's own bookkeeping reads it too, so it may write the empty answer back and
    // clear the stored list; off a Galaxy those downloads can never finish, so nothing is lost.
    val sites = methodsWithString(WAITING_LANGUAGES).map { method ->
        val mutable = mutable(method)
        mutable to mutable.code().withIndex().filter { (_, insn) ->
            (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) && insn.call() == PREFS_GET_STRING
        }.map { it.index }
    }
    val reads = sites.sumOf { it.second.size }
    // Measured on 5.9.50.48: the settings page's banner, the toolbar badge, swipe typing and the list's own bookkeeping.
    if (reads < 3) throw PatchException("$what: only $reads reads of the keyboard's $WAITING_LANGUAGES list found")
    val target = "$HIDE->waiting(Landroid/content/SharedPreferences;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"
    for ((method, indexes) in sites) for (index in indexes) {
        // Same registers, same result: an interface call with three arguments becomes a static call with the same three.
        val call = when (val insn = method.code()[index]) {
            is FiveRegisterInstruction -> "invoke-static { v${insn.registerC}, v${insn.registerD}, v${insn.registerE} }, $target"
            is RegisterRangeInstruction -> "invoke-static/range { v${insn.startRegister} .. v${insn.startRegister + 2} }, $target"
            else -> throw PatchException("$what: unexpected getString shape in ${method.definingClass}->${method.name}")
        }
        method.replaceInstruction(index, call)
    }
    log.info("$what: $reads reads in ${sites.size} methods")
}

@Suppress("unused")
val hideTipsPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_TIPS,
        name = "Hide tips",
        description = "Stops the keyboard's pop-up tips.",
        category = SamsungKeyboardControlsCategory.POPUPS,
    ),
    default = false,
) {
    // Every tip is shown by one method of the tip pop-up's class (Context, anchor view, text, three ints, a flag, ...);
    // while the switch is on it returns at once. The class is the one that inflates the tip's binding.
    val tipClasses = mutableSetOf<String>()
    classDefForEach { c ->
        if (c.type.startsWith("Lcom/samsung/android/honeyboard/base/databinding/") || c.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (c.methods.any { m ->
                m.returnType == SMART_TIP_BINDING || m.params().any { it == SMART_TIP_BINDING } ||
                    m.code().any { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == SMART_TIP_BINDING }
            }
        ) tipClasses += c.type
    }
    val shape = listOf(CONTEXT, "Landroid/view/View;", STRING, "I", "I", "I", "Z")
    val shows = methodsWhere { m -> m.definingClass in tipClasses && m.returnType == "V" && m.params().take(7) == shape }
        .map { mutable(it) }
    if (shows.isEmpty()) throw PatchException("Hide tips: the keyboard's tip pop-up was not found (classes $tipClasses)")
    shows.forEach { it.hevalReturnEarly(HIDE_TIPS) }
    log.info("Hide tips: ${shows.size} tip pop-ups")
}

private fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

/** The "new" dots on toolbar buttons, the toolbar's "..." button and the emoji/sticker tabs. */
private val BADGES = setOf("@id/bee_item_badge", "@id/toolbar_expand_badge", "@id/expression_item_badge")
private val BADGE_LAYOUTS = listOf("bee_item", "bee_expand_item", "expression_item")

private val newBadgesResourcePatch = resourcePatch {
    execute {
        val found = mutableSetOf<String>()
        for (layout in BADGE_LAYOUTS) document("res/layout/$layout.xml").use { xml ->
            for (view in xml.elements("*").filter { it.getAttribute("android:id") in BADGES }) {
                // The code shows and hides the dot; with no size it never takes room or shows.
                view.setAttribute("android:layout_width", "0dp")
                view.setAttribute("android:layout_height", "0dp")
                found += view.getAttribute("android:id")
            }
        }
        if (found != BADGES) throw PatchException("Hide new badges: badge views missing: ${BADGES - found}")
    }
}

// The layout edit is fixed in the APK, so Patch settings can only show it (a read-only "Applied at patch time" row).
@Suppress("unused")
val hideNewBadgesPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_NEW_BADGES,
        name = "Hide new badges",
        description = "The \"new\" dots were removed when the keyboard was patched. Patch again without Hide new badges to go back.",
        category = SamsungKeyboardControlsCategory.TOOLBAR,
        buildTimeOnly = true,
    ),
    name = "Hide new badges",
    description = "Removes the \"new\" dots from the toolbar and emoji tabs.",
    dependencies = setOf(newBadgesResourcePatch),
) {
    // Nothing to edit in code: the resource step did the work; this registers the settings row.
}

private val noContactsResourcePatch = resourcePatch {
    execute {
        // READ_CONTACTS is a runtime permission, so the stock keyboard already has to run without it (a fresh install has
        // not granted it); a request for an undeclared permission is answered "denied" at once. Without the declaration
        // it can never be granted.
        document("AndroidManifest.xml").use { manifest ->
            val contacts = manifest.elements("uses-permission").filter { it.getAttribute("android:name") == "android.permission.READ_CONTACTS" }
            if (contacts.isEmpty()) throw PatchException("No contacts access: no READ_CONTACTS permission in the manifest")
            contacts.forEach { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val noContactsAccessPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = NO_CONTACTS_ACCESS,
        name = "No contacts access",
        description = "The contacts permission was removed when the keyboard was patched. Patch again without No contacts access to go back.",
        category = SamsungKeyboardControlsCategory.PRIVACY,
        buildTimeOnly = true,
    ),
    name = "No contacts access",
    description = "Removes the contacts permission (names in suggestions).",
    default = false,
    dependencies = setOf(noContactsResourcePatch),
) {
    // Nothing to edit in code: the manifest step did the work; this registers the settings row.
}

/** The space bar's main label (the language name), a view model whose class name the keyboard keeps. */
internal const val SPACE_LABEL_VIEW_MODEL =
    "Lcom/samsung/android/honeyboard/textboard/keyboard/presenter/viewmodel/keylabel/SpaceKeyMainKeyLabelViewModel;"

/** Its visibility: the base label's answer, with GONE turned into INVISIBLE so the key keeps its layout. */
internal object SpaceLabelVisibilityFingerprint : Fingerprint(
    definingClass = SPACE_LABEL_VIEW_MODEL,
    name = "getVisible",
    returnType = "I",
    parameters = listOf(),
)

/** View.INVISIBLE: the label is not drawn but keeps its place, as stock does for a hidden label. */
private const val INVISIBLE = 4

@Suppress("unused")
val hideSpaceBarLabelPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = HIDE_SPACE_LABEL,
        name = "Hide space bar label",
        description = "Removes the language name from the space bar.",
        category = SamsungKeyboardControlsCategory.APPEARANCE,
    ),
    default = false,
) {
    // While the switch is on, the label's visibility answers INVISIBLE before asking the base label.
    val method = SpaceLabelVisibilityFingerprint.method
    method.addHevalGate(HIDE_SPACE_LABEL) { v ->
        // const/4 only addresses v0-v15.
        val const = if (v.removePrefix("v").toInt() < 16) "const/4" else "const/16"
        "$const $v, $INVISIBLE\nreturn $v"
    }
    log.info("Hide space bar label: ${method.definingClass}->${method.name} answers INVISIBLE while the switch is on")
}
