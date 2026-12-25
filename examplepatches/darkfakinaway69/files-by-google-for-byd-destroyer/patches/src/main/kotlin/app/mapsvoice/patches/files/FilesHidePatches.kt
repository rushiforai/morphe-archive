package app.mapsvoice.patches.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Two patches that take features off Files by Google's screens (1.13458 names in brackets).

private const val FILES_HIDE = "Lapp/mapsvoice/extension/FilesHide;"
private const val TWO_PANE_CLASS = "Lapp/mapsvoice/extension/twopane/TwoPane;"

/** Browse's screen (ikl.M): adds its parts as fragments by tag, Recents ("QUICK_ACCESS_FRAGMENT") among them. */
internal object BrowseScreenFingerprint : Fingerprint(
    filters = listOf(
        string("QUICK_ACCESS_FRAGMENT"),
        string("CATEGORIES_FRAGMENT_TAG"),
    ),
)

/** Whether Files offers Quick Share (kwx.a): off on Samsung phones, which have their own. */
internal object QuickShareFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("SAMSUNG"),
    ),
)

/** Settings' Browse section (llt.a): the "Safe folder" row is added there. */
internal object BrowseSettingsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("SafeFolder preference clicked"),
    ),
)

val filesDisableRecentsPatch = patch(
    name = "Disable Recents",
    description = "Removes the Recents row (recently added and opened files) from the Browse screen of Files by Google " +
        "(and from the folder pane of Two panes).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FILES)
    extendWith("extensions/extension.mpe")

    execute {
        // Two panes (if chosen too) then opens Internal storage in its pane instead of Recents.
        mutableClassDefBy(TWO_PANE_CLASS).methods.single { it.name == "recentsHidden" }
            .addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        // Browse adds Recents only when the fragment manager doesn't have it yet:
        //   const-string vT, "QUICK_ACCESS_FRAGMENT" ... findFragmentByTag(vT) -> vF; if-nez vF, :added
        // A jump straight to :added leaves it out (both of its designs).
        val method = BrowseScreenFingerprint.method
        val code = method.instructions.toList()
        val tagAt = code.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                it.getReference<StringReference>()?.string == "QUICK_ACCESS_FRAGMENT"
        }
        if (tagAt < 0) throw PatchException("Disable Recents: no Recents tag in $method")
        val tagRegister = (code[tagAt] as OneRegisterInstruction).registerA
        val lookupAt = (tagAt + 1 until code.size).firstOrNull { i ->
            val call = code[i] as? FiveRegisterInstruction ?: return@firstOrNull false
            code[i].opcode == Opcode.INVOKE_VIRTUAL && call.registerCount == 2 && call.registerD == tagRegister &&
                code[i].getReference<MethodReference>()?.parameterTypes?.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;")
        } ?: throw PatchException("Disable Recents: no lookup of the Recents fragment in $method")
        val checkAt = (lookupAt + 1 until minOf(code.size, lookupAt + 4)).firstOrNull {
            code[it].opcode == Opcode.IF_NEZ
        } ?: throw PatchException("Disable Recents: no check of the Recents fragment in $method")
        val added = (method.getInstruction(checkAt) as BuilderOffsetInstruction).target.location.index
        method.addInstructionsWithLabels(
            checkAt,
            "goto :added",
            ExternalLabel("added", method.getInstruction(added)),
        )
    }
}

@Suppress("unused")
val filesDisableQuickSharePatch = patch(
    name = "Disable Quick Share",
    description = "Removes Quick Share from Files by Google: the Receive button on the home screen and the " +
        "\"Quick Share\" entries in the folders' menus, as Files does on Samsung phones.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FILES)

    execute {
        // Files asks this one check before every Quick Share button and menu entry (false on Samsung phones).
        QuickShareFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}

val filesDisableSafeFolderPatch = patch(
    name = "Disable Safe folder",
    description = "Removes Safe folder from Files by Google: its card in Browse's Collections, its row in Settings " +
        "and the \"Move to Safe folder\", \"Move out of Safe folder\" and \"Show/Hide Safe folder\" menu entries. " +
        "Files already in Safe folder stay there, untouched.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FILES)
    extendWith("extensions/extension.mpe")

    execute {
        removeCollectionsCard()
        removeSettingsRow()
        hideMenuEntries()
        hideInMenuClasses()
    }
}

private fun Method.literals() = implementation?.instructions?.mapNotNull {
    (it as? NarrowLiteralInstruction)?.narrowLiteral
}.orEmpty()

private fun mutableMethod(classType: String, method: Method) = mutableClassDefBy(classType).methods.first {
    it.name == method.name && it.returnType == method.returnType &&
        it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
}

/**
 * Browse's Collections list (Favorites, then Safe folder) is built in two places: when the screen opens (ilz.M) and
 * again each time Files has loaded which collections are shown (kec.b, where its own "Show/Hide Safe folder" applies).
 * Both add the card the same way: `list.add(collections.safeFolderCard())`. The screen's builder is found by the
 * "Show/Hide Safe folder" menu entry (the only place its id appears); the call just before its add is the card's
 * getter (ime.c). Every add of that getter's card, anywhere in Files, is removed, so the card stays hidden after
 * Files reloads the list too. The menu code still finds its entry.
 */
private fun removeCollectionsCard() {
    val menuEntry = resourceId(ResourceType.ID, "show_hide_safe_folder_option").toInt()
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/mapsvoice/")) return@classDefForEach
        classDef.methods.forEach { if (menuEntry in it.literals()) found += classDef.type to it }
    }
    val (type, collections) = found.singleOrNull()
        ?: throw PatchException("Disable Safe folder: expected one Collections list, found ${found.size}")
    val code = collections.implementation!!.instructions.toList()
    val entryAt = code.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == menuEntry }
    val addAt = (entryAt - 1 downTo maxOf(0, entryAt - 8)).firstOrNull { code[it].isListAdd() }
        ?: throw PatchException("Disable Safe folder: no Safe folder card added in $collections")
    val card = (addAt - 1 downTo maxOf(0, addAt - 4)).firstNotNullOfOrNull { i ->
        val call = code[i].getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
        if (code[i].opcode == Opcode.INVOKE_VIRTUAL && call.parameterTypes.isEmpty() && call.returnType.startsWith("L")) {
            call.signature()
        } else null
    } ?: throw PatchException("Disable Safe folder: no Safe folder card getter before its add in $collections")

    // Every method that adds that card: the screen's builder and the list's reload.
    val adders = linkedMapOf(type + collections.key() to (type to collections))
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/mapsvoice/") || classDef.type.startsWith("Lapp/morphe/")) {
            return@classDefForEach
        }
        classDef.methods.forEach { method ->
            val calls = method.implementation?.instructions ?: return@forEach
            if (calls.any { it.getReference<MethodReference>()?.signature() == card }) {
                adders.putIfAbsent(classDef.type + method.key(), classDef.type to method)
            }
        }
    }
    var removed = 0
    for ((owner, found) in adders.values) {
        val method = mutableMethod(owner, found)
        // From the end, so the earlier indexes stay where they are.
        val list = method.instructions.toList()
        val adds = list.indices.filter { i ->
            list[i].getReference<MethodReference>()?.signature() == card &&
                (i + 1 until minOf(list.size, i + 4)).any { list[it].isListAdd() }
        }.map { i -> (i + 1 until minOf(list.size, i + 4)).first { list[it].isListAdd() } }
        for (at in adds.sortedDescending()) {
            method.removeInstruction(at)
            removed++
        }
    }
    if (removed == 0) throw PatchException("Disable Safe folder: Safe folder card not removed")
}

/** `list.add(item)` as Collections' list builder does it: a virtual call taking one Object and returning nothing. */
private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isListAdd(): Boolean {
    val call = getReference<MethodReference>() ?: return false
    return opcode == Opcode.INVOKE_VIRTUAL && call.returnType == "V" &&
        call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
}

private fun Method.key() = "->$name(${parameterTypes.joinToString("")})$returnType"

private fun MethodReference.signature() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** Settings (llt.a): after the row's key "SAFE_FOLDER_PREF_KEY", the first addPreference(row) is removed. */
private fun removeSettingsRow() {
    val method = BrowseSettingsFingerprint.method
    val code = method.instructions.toList()
    val keyAt = code.indexOfFirst {
        it.opcode == Opcode.CONST_STRING && it.getReference<StringReference>()?.string == "SAFE_FOLDER_PREF_KEY"
    }
    if (keyAt < 0) throw PatchException("Disable Safe folder: no Safe folder row in $method")
    val addAt = (keyAt + 1 until code.size).firstOrNull { i ->
        val call = code[i].getReference<MethodReference>() ?: return@firstOrNull false
        code[i].opcode == Opcode.INVOKE_VIRTUAL && call.definingClass == "Landroidx/preference/PreferenceGroup;" &&
            call.returnType == "V" &&
            call.parameterTypes.map(CharSequence::toString) == listOf("Landroidx/preference/Preference;")
    } ?: throw PatchException("Disable Safe folder: Safe folder row not added in $method")
    method.removeInstruction(addAt)
}

/**
 * The redirects above only catch calls that name the framework's MenuInflater, PopupMenu or MenuItem. Files' own
 * menu classes (AndroidX's, compiled into the app: 1.13458 gl, gp, hd, hi) are reached by other calls too (toolbars,
 * AndroidX popup menus, action modes, items that wrap the framework's). So these classes check themselves:
 * - every MenuInflater subclass's inflate(int, Menu) goes through FilesHide.inflateMenu, which inflates once and hides
 *   the Safe folder entries in the result;
 * - every MenuItem's setVisible(boolean) first asks FilesHide.visible, so those entries can't be shown again.
 */
private fun hideInMenuClasses() {
    var inflaters = 0
    var items = 0
    val targets = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/mapsvoice/") || classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.implementation == null) return@forEach
            val params = method.parameterTypes.map(CharSequence::toString)
            val inflate = classDef.superclass == "Landroid/view/MenuInflater;" && method.name == "inflate" &&
                method.returnType == "V" && params == listOf("I", "Landroid/view/Menu;")
            val setVisible = method.name == "setVisible" && method.returnType == "Landroid/view/MenuItem;" &&
                params == listOf("Z") && !AccessFlags.STATIC.isSet(method.accessFlags)
            if (inflate || setVisible) targets += classDef.type to method
        }
    }
    for ((type, found) in targets) {
        val method = mutableMethod(type, found)
        if (found.name == "inflate") {
            // p0 this, p1 menu resource, p2 menu: v0 is a free local at the start.
            if (method.implementation!!.registerCount < 4) throw PatchException("Disable Safe folder: no free register in $method")
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1, p2 }, $FILES_HIDE->inflateMenu(Landroid/view/MenuInflater;ILandroid/view/Menu;)Z
                    move-result v0
                    if-eqz v0, :inflate
                    return-void
                """,
                ExternalLabel("inflate", method.getInstruction(0)),
            )
            inflaters++
        } else {
            method.addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $FILES_HIDE->visible(Landroid/view/MenuItem;Z)Z
                    move-result p1
                """,
            )
            items++
        }
    }
    if (inflaters == 0 && items == 0) throw PatchException("Disable Safe folder: no menu classes found")
}

private class Redirect(val owner: String, val name: String, val parameters: String, val returnType: String) {
    fun matches(call: MethodReference) = call.definingClass == owner && call.name == name &&
        call.returnType == returnType && call.parameterTypes.joinToString("") == parameters

    /** The static FilesHide method: the instance first, then the same parameters. */
    val target = "$FILES_HIDE->$name($owner$parameters)$returnType"
}

private val redirects = listOf(
    Redirect("Landroid/view/MenuItem;", "setVisible", "Z", "Landroid/view/MenuItem;"),
    Redirect("Landroid/view/MenuInflater;", "inflate", "ILandroid/view/Menu;", "V"),
    Redirect("Landroid/widget/PopupMenu;", "inflate", "I", "V"),
)

private val invokeOpcodes = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE_RANGE,
)

/**
 * The Safe folder menu entries are shown from many places (file lists, previews, selection bars). Every menu inflate
 * and every MenuItem.setVisible in Files goes through FilesHide instead, which keeps those entries hidden.
 */
private fun hideMenuEntries() {
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/mapsvoice/") || classDef.type.startsWith("Lapp/morphe/")) {
            return@classDefForEach
        }
        classDef.methods.forEach { method ->
            val calls = method.implementation?.instructions ?: return@forEach
            if (calls.any { it.opcode in invokeOpcodes && it.redirect() != null }) found += classDef.type to method
        }
    }
    if (found.isEmpty()) throw PatchException("Disable Safe folder: no menus found")
    for ((type, found) in found) {
        val method = mutableMethod(type, found)
        method.instructions.toList().forEachIndexed { i, instruction ->
            if (instruction.opcode !in invokeOpcodes) return@forEachIndexed
            val redirect = instruction.redirect() ?: return@forEachIndexed
            val registers = when (instruction) {
                is RegisterRangeInstruction -> {
                    val last = instruction.startRegister + instruction.registerCount - 1
                    "invoke-static/range { v${instruction.startRegister} .. v$last }"
                }
                is FiveRegisterInstruction -> {
                    val all = listOf(
                        instruction.registerC, instruction.registerD, instruction.registerE,
                        instruction.registerF, instruction.registerG,
                    ).take(instruction.registerCount)
                    "invoke-static { ${all.joinToString(", ") { "v$it" }} }"
                }
                else -> return@forEachIndexed
            }
            method.replaceInstruction(i, "$registers, ${redirect.target}")
        }
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.redirect(): Redirect? {
    val call = getReference<MethodReference>() ?: return null
    return redirects.firstOrNull { it.matches(call) }
}
