package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

// Custom gallery picker: the gallery button in the chat picker (QuickPickerView) opens Google Photos
// through a hard-coded package, and only shows when a server flag is on and Google Photos is installed.
// This patch makes the button always show in chats, with the chosen app's icon (else Google Photos',
// else a generic photo icon). A tap opens the chosen app (stored choice, else the patch option), asking
// with a chooser when none is chosen; the picked files are added to the picker's selection, not sent at
// once; a long-press on the button opens the chooser to change it.
// Approach adapted from quang-patches (mnhqngl, GPL-3.0), whose patch rewrote these strings to one
// package at patch time; here they call into the extension.
//
// Sites in Zalo 26.12.01 (names are obfuscated, so everything is found by its strings):
//  1. QuickPickerView launch method (N6): beginLaunch() at the top (false = return early, the chooser
//     took over); getPackageInfo / equals strings on "com.google.android.apps.photos" swapped for
//     launchPackage(), then startActivityForResult(.., 11116) as before.
//  2. QuickPickerView action bar method (n5): the server flag is forced true after its read, the package
//     strings become an always-installed package so getPackageInfo passes, getApplicationIcon becomes
//     buttonIcon(), and the created ActionBarMenuItem gets the long-press listener.
//  3. QuickPickerView.onActivityResult (11116): normalizeResult(intent) before `new ydk(15, this, intent)`
//     turns a single getData() pick (DocumentsUI) into ClipData, the only shape Zalo reads.
//  4. The same handler (ydk case 15) then sends the picked list with zvk.q(list, false, true): that call
//     becomes GallerySelection.addToSelection, which adds the items to the picker's selection (the
//     user reviews them and presses Zalo's own send button) instead of sending at once.
//  5. The picker state's prune after each media reload (v0g.m56844M) drops selected items that are not in
//     the MediaStore list; beginPrune/endPrune keep the picked external items out of its reach.
//  6. "content://.*com.google.android.apps.photos.contentprovider/.*" in several classes: recognises
//     URIs returned by Google Photos.
//  7. FileSelectView: uri.toString().contains("com.google.android.apps.photos.contentprovider").
// "com.google.android.apps.photos" elsewhere (Google Play services sign-in) is Zalo's own package check
// and is left alone.

private const val GOOGLE_PHOTOS_PACKAGE = "com.google.android.apps.photos"
private const val GOOGLE_PHOTOS_PROVIDER = "com.google.android.apps.photos.contentprovider"
private const val GOOGLE_PHOTOS_PROVIDER_REGEX = "content://.*com.google.android.apps.photos.contentprovider/.*"
private const val GET_CONTENT_ACTION = "android.intent.action.GET_CONTENT"
private const val QUICK_PICKER_VIEW = "Lcom/zing/zalo/ui/picker/QuickPickerView;"
private const val STRING_CONTAINS = "Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z"

private val photosPackageOption = stringOption(
    key = "photosPackage",
    default = "",
    title = "Default gallery app",
    description = "Package name of the app the chat picker's gallery button opens by default, for example " +
        "app.morphe.android.apps.photos. Leave empty to be asked on first use. An app picked in the chat " +
        "picker (long-press the button to change it) overrides it.",
    required = false,
    validator = { value ->
        value.isNullOrBlank() || Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+").matches(value.trim())
    },
)

private fun Element.queryChildren(tag: String) =
    (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>().filter { it.tagName == tag }

/** Adds a `<queries>` GET_CONTENT intent so Android 11+ lets Zalo see the apps that can serve files. */
internal fun addGetContentQuery() {
    document("AndroidManifest.xml").use { document ->
        val queries = document.manifestQueries()
        val declared = queries.queryChildren("intent").any { intent ->
            intent.queryChildren("action").any { it.getAttribute("android:name") == GET_CONTENT_ACTION } &&
                intent.queryChildren("data").any { it.getAttribute("android:mimeType") == "*/*" }
        }
        if (!declared) queries.appendChild(document.createElement("intent").apply {
            appendChild(document.createElement("action").apply { setAttribute("android:name", GET_CONTENT_ACTION) })
            appendChild(document.createElement("data").apply { setAttribute("android:mimeType", "*/*") })
        })
    }
}

/** Internal dependency of Custom gallery picker: package visibility for the GET_CONTENT lookups. */
private val galleryPickerQueriesPatch = patch {
    execute {
        addGetContentQuery()
    }
}

private fun ClassDef.stringIndexes(value: String, method: com.android.tools.smali.dexlib2.iface.Method) =
    method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((instruction as ReferenceInstruction).reference as? StringReference)?.string == value
    }.map { it.index }

/** Smali that follows a `const-string vR` so vR holds the extension's answer instead of Zalo's constant. */
private fun swapConstString(register: Int, getter: String) = """
    invoke-static {}, $CUSTOM_GALLERY_PICKER->$getter()Ljava/lang/String;
    move-result-object v$register
""".trimIndent()

/**
 * Hooks the two QuickPickerView methods that mention Google Photos. Returns the modified methods.
 * Edits are applied from the highest index down so earlier indexes stay valid.
 */
private fun patchQuickPicker(): List<MutableMethod> {
    val classDef = mutableClassDefBy(QUICK_PICKER_VIEW)
    val modified = mutableListOf<MutableMethod>()
    var launchHooks = 0
    var buttonHooks = 0
    for (method in classDef.methods) {
        if (method.implementation == null) continue
        val photosIndexes = classDef.stringIndexes(GOOGLE_PHOTOS_PACKAGE, method)
        if (photosIndexes.isEmpty()) continue
        val instructions = method.implementation!!.instructions.toList()
        val isLaunch = classDef.stringIndexes(GET_CONTENT_ACTION, method).isNotEmpty()

        // Insertions as (index to insert before, smali) and replacements, applied highest index first.
        val edits = mutableListOf<Triple<Int, Boolean, String>>() // index, replace?, smali
        for (index in photosIndexes) {
            val register = (instructions[index] as OneRegisterInstruction).registerA
            if (register > 15) throw PatchException("Google Photos string register v$register is out of range")
            edits += Triple(index + 1, false, swapConstString(register, if (isLaunch) "launchPackage" else "alwaysInstalledPackage"))
        }
        if (isLaunch) {
            if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.parameterTypes.map { it.toString() } != listOf("Landroid/app/Activity;")) {
                throw PatchException("QuickPickerView launch method has an unexpected signature: ${method.name}")
            }
            if (method.implementation!!.registerCount - method.parameterTypes.size < 1) {
                throw PatchException("QuickPickerView launch method has no free register for the abort check")
            }
            // v0 is free here: nothing is live yet but p0. false = the chooser took over, skip Zalo's launch.
            edits += Triple(0, false, """
                invoke-static {p0}, $CUSTOM_GALLERY_PICKER->beginLaunch(Landroid/app/Activity;)Z
                move-result v0
                if-nez v0, :nezumi_continue
                return-void
                :nezumi_continue
                nop
            """.trimIndent())
            launchHooks++
        } else {
            // The server flag: the first Boolean.booleanValue() after the package string, followed by
            // its move-result, with the package check (getPackageInfo) after it.
            val packageRegister = (instructions[photosIndexes.first()] as OneRegisterInstruction).registerA
            val flagCall = instructions.withIndex().firstOrNull { (index, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                index > photosIndexes.first() && instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    reference?.definingClass == "Ljava/lang/Boolean;" && reference.name == "booleanValue"
            }?.index ?: throw PatchException("QuickPickerView button: server flag read not found")
            val flagResult = instructions.getOrNull(flagCall + 1)
            if (flagResult == null || flagResult.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("QuickPickerView button: server flag result not found")
            }
            val packageCheck = instructions.drop(flagCall).any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getPackageInfo"
            }
            if (!packageCheck) throw PatchException("QuickPickerView button: package check not found after the server flag")
            val flagRegister = (flagResult as OneRegisterInstruction).registerA
            if (flagRegister > 15 || flagRegister == packageRegister) {
                throw PatchException("QuickPickerView button: unexpected flag register v$flagRegister")
            }
            // Always show the button in chats: the flag is true whatever the server says.
            edits += Triple(flagCall + 2, false, "const/4 v$flagRegister, 0x1")

            // PackageManager.getApplicationIcon(String) -> buttonIcon(PackageManager, String).
            val iconCall = instructions.indexOfFirst {
                val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                it.opcode == Opcode.INVOKE_VIRTUAL && reference?.definingClass == "Landroid/content/pm/PackageManager;" &&
                    reference.name == "getApplicationIcon"
            }
            if (iconCall < flagCall) throw PatchException("QuickPickerView button: getApplicationIcon not found after the server flag")
            val icon = instructions[iconCall] as FiveRegisterInstruction
            if (icon.registerCount != 2) throw PatchException("QuickPickerView button: unexpected getApplicationIcon call")
            edits += Triple(iconCall, true,
                "invoke-static {v${icon.registerC}, v${icon.registerD}}, " +
                    "$CUSTOM_GALLERY_PICKER->buttonIcon(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/graphics/drawable/Drawable;")

            // The ActionBarMenu call that takes that icon and returns the new item: long-press goes on it.
            val itemCall = (iconCall + 1 until minOf(iconCall + 6, instructions.size)).firstOrNull { callIndex ->
                val reference = (instructions[callIndex] as? ReferenceInstruction)?.reference as? MethodReference
                reference != null && instructions[callIndex].opcode == Opcode.INVOKE_VIRTUAL &&
                    reference.parameterTypes.lastOrNull() == "Landroid/graphics/drawable/Drawable;" && reference.returnType != "V"
            } ?: throw PatchException("QuickPickerView button: menu item creation not found after the icon")
            val itemResult = instructions.getOrNull(itemCall + 1)
            if (itemResult == null || itemResult.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("QuickPickerView button: menu item result not found")
            }
            val itemRegister = (itemResult as OneRegisterInstruction).registerA
            if (itemRegister > 15) throw PatchException("QuickPickerView button: menu item register v$itemRegister is out of range")
            edits += Triple(itemCall + 2, false,
                "invoke-static {v$itemRegister}, $CUSTOM_GALLERY_PICKER->attachLongPress(Landroid/view/View;)V")
            buttonHooks++
        }
        edits.sortedByDescending { it.first }.forEach { (index, replace, smali) ->
            if (replace) method.replaceInstruction(index, smali) else method.addInstructionsWithLabels(index, smali)
        }
        modified += method
    }
    if (launchHooks != 1 || buttonHooks != 1) {
        throw PatchException("QuickPickerView: expected 1 launch and 1 button method mentioning Google Photos, found $launchHooks and $buttonHooks")
    }
    return modified
}

/**
 * QuickPickerView.onActivityResult, request 11116: Zalo wraps the result in `ydk(15, this, intent)` and
 * only reads its ClipData, but a single pick from a file app (DocumentsUI) comes back as plain data.
 * normalizeResult(intent) runs right before that object is created. Returns the modified method.
 */
private fun patchResultShape(): MutableMethod {
    val classDef = mutableClassDefBy(QUICK_PICKER_VIEW)
    val method = classDef.methods.firstOrNull {
        it.name == "onActivityResult" && it.parameterTypes.map { type -> type.toString() } ==
            listOf("I", "I", "Landroid/content/Intent;")
    } ?: throw PatchException("QuickPickerView.onActivityResult not found")
    val instructions = method.implementation!!.instructions.toList()
    val matches = instructions.withIndex().filter { (index, instruction) ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" &&
            reference.parameterTypes.map { it.toString() } == listOf("I", "Ljava/lang/Object;", "Ljava/lang/Object;") &&
            index >= 2 && (instructions[index - 2] as? ReferenceInstruction)?.let {
                it.opcode == Opcode.NEW_INSTANCE && (it.reference as? TypeReference)?.type == reference.definingClass
            } == true &&
            (instructions[index - 1] as? WideLiteralInstruction)?.wideLiteral == 15L
    }
    if (matches.size != 1) throw PatchException("QuickPickerView.onActivityResult: expected 1 result wrapper (ydk, 15), found ${matches.size}")
    val (initIndex, init) = matches.single()
    val intentRegister = (init as FiveRegisterInstruction).registerF
    if (init.registerCount != 4 || intentRegister > 15) throw PatchException("QuickPickerView.onActivityResult: unexpected result wrapper call")
    method.addInstructions(initIndex - 2, "invoke-static {v$intentRegister}, $CUSTOM_GALLERY_PICKER->normalizeResult(Landroid/content/Intent;)V")
    return method
}

/**
 * The end of the 11116 result handler (ydk case 15): after building the MediaItem list it sends it with
 * `zvk.q(list, false, true)`. That call is replaced by GallerySelection.addToSelection(zvk, quickPicker,
 * list), which adds the items to the picker's selection for the user to send. The method is found by
 * reading Intent.getClipData plus exactly one interface call (List, boolean, boolean) returning void.
 * Returns the modified method.
 */
private fun patchResultSelection(): MutableMethod {
    var target: ClassDef? = null
    classDefForEach { classDef ->
        if (classDef.isExtensionClass()) return@classDefForEach
        if (classDef.methods.any { it.selectionSendIndex() != null }) {
            if (target != null) throw PatchException("More than one class sends the picked gallery result")
            target = classDef
        }
    }
    val found = target ?: throw PatchException("Gallery result handler (getClipData then zvk.q(List, boolean, boolean)) not found")
    val method = mutableClassDefBy(found).methods.single { it.selectionSendIndex() != null }
    val instructions = method.implementation!!.instructions.toList()
    val index = method.selectionSendIndex()!!
    val send = instructions[index] as FiveRegisterInstruction
    // The QuickPickerView the callback was read from: `iget-object zvk, quickPicker, QuickPickerView.s2`.
    val read = (index - 1 downTo maxOf(0, index - 12)).firstOrNull { readIndex ->
        val instruction = instructions[readIndex]
        instruction.opcode == Opcode.IGET_OBJECT && (instruction as OneRegisterInstruction).registerA == send.registerC &&
            ((instruction as ReferenceInstruction).reference as? FieldReference)?.definingClass == QUICK_PICKER_VIEW
    } ?: throw PatchException("Gallery result handler: QuickPickerView callback field read not found")
    val quickPickerRegister = (instructions[read] as TwoRegisterInstruction).registerB
    if (send.registerC > 15 || send.registerD > 15 || quickPickerRegister > 15) {
        throw PatchException("Gallery result handler: registers out of range")
    }
    if ((read + 1 until index).any { (instructions[it] as? OneRegisterInstruction)?.registerA == quickPickerRegister }) {
        throw PatchException("Gallery result handler: QuickPickerView register is reused before the send")
    }
    method.replaceInstruction(index,
        "invoke-static {v${send.registerC}, v$quickPickerRegister, v${send.registerD}}, $GALLERY_SELECTION->" +
            "addToSelection(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/List;)V")
    return method
}

/** Index of the `zvk.q(List, boolean, boolean)` call in a method that also reads Intent.getClipData, else null. */
private fun com.android.tools.smali.dexlib2.iface.Method.selectionSendIndex(): Int? {
    val instructions = implementation?.instructions?.toList() ?: return null
    if (instructions.none {
        ((it as? ReferenceInstruction)?.reference as? MethodReference).let { ref ->
            ref?.definingClass == "Landroid/content/Intent;" && ref.name == "getClipData"
        }
    }) return null
    val sends = instructions.withIndex().filter { (_, instruction) ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_INTERFACE && ref != null && ref.returnType == "V" &&
            ref.parameterTypes.map { it.toString() } == listOf("Ljava/util/List;", "Z", "Z")
    }
    return sends.singleOrNull()?.index
}

/**
 * The picker state's prune (v0g.m56844M): after every media reload it removes the selected items whose path
 * is not in the MediaStore list, which would drop the files picked in the external app. Found as the class's
 * only no-argument int method that tests paths against "http" and "https". beginPrune/endPrune take the
 * extension's items out of the selection for its duration. Returns the modified method.
 */
private fun patchSelectionPrune(): MutableMethod {
    var target: ClassDef? = null
    var matches = 0
    classDefForEach { classDef ->
        if (classDef.isExtensionClass()) return@classDefForEach
        classDef.methods.filter { it.isSelectionPrune() }.forEach {
            matches++
            target = classDef
        }
    }
    val found = target
    if (found == null || matches != 1) throw PatchException("Selection prune (no-arg int method testing http/https paths) expected once, found $matches")
    val method = mutableClassDefBy(found).methods.single { it.isSelectionPrune() }
    val returns = method.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }
    if (returns.size != 1) throw PatchException("Selection prune: expected one return, found ${returns.size}")
    // Branches to the return must run endPrune too, so the return itself becomes the call and is re-added
    // after it (inserting before it would leave the loop's exit branch jumping over the call).
    val returnIndex = returns.single().index
    val returnRegister = (method.implementation!!.instructions.elementAt(returnIndex) as OneRegisterInstruction).registerA
    if (returnRegister > 255) throw PatchException("Selection prune: unexpected return register")
    method.replaceInstruction(returnIndex, "invoke-static {p0}, $GALLERY_SELECTION->endPrune(Ljava/lang/Object;)V")
    method.addInstructions(returnIndex + 1, "return v$returnRegister")
    method.addInstructions(0, "invoke-static {p0}, $GALLERY_SELECTION->beginPrune(Ljava/lang/Object;)V")
    return method
}

private fun com.android.tools.smali.dexlib2.iface.Method.isSelectionPrune(): Boolean {
    if (returnType != "I" || parameterTypes.isNotEmpty() || AccessFlags.STATIC.isSet(accessFlags)) return false
    val instructions = implementation?.instructions ?: return false
    val strings = instructions.mapNotNull {
        if (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) {
            ((it as ReferenceInstruction).reference as? StringReference)?.string
        } else null
    }
    return "http" in strings && "https" in strings && instructions.any {
        ((it as? ReferenceInstruction)?.reference as? MethodReference).let { ref ->
            ref?.definingClass == "Ljava/util/HashMap;" && ref.name == "containsKey"
        }
    }
}

/**
 * The URI-recognition sites outside QuickPickerView: every method holding the provider regex gets the
 * extension's regex after the constant; every `contains(provider)` call is routed through the
 * extension. Returns the modified methods.
 */
private fun patchProviderChecks(): List<MutableMethod> {
    val targets = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.isExtensionClass()) return@classDefForEach
        val holdsProvider = classDef.methods.any { method ->
            method.implementation?.instructions?.any { instruction ->
                (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((instruction as ReferenceInstruction).reference as? StringReference)?.string
                        .let { it == GOOGLE_PHOTOS_PROVIDER_REGEX || it == GOOGLE_PHOTOS_PROVIDER }
            } == true
        }
        if (holdsProvider) targets += classDef
    }
    val modified = mutableListOf<MutableMethod>()
    var regexSites = 0
    var containsSites = 0
    targets.forEach { target ->
        val mutableClass = mutableClassDefBy(target)
        mutableClass.methods.forEach { method ->
            val implementation = method.implementation ?: return@forEach
            val instructions = implementation.instructions.toList()
            val edits = mutableListOf<Triple<Int, Boolean, String>>() // index, replace?, smali
            instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                val value = ((instruction as ReferenceInstruction).reference as StringReference).string
                val register = (instruction as OneRegisterInstruction).registerA
                when (value) {
                    GOOGLE_PHOTOS_PROVIDER_REGEX -> {
                        if (register > 15) throw PatchException("Provider regex register v$register is out of range")
                        edits += Triple(index + 1, false, swapConstString(register, "providerRegex"))
                        regexSites++
                    }
                    GOOGLE_PHOTOS_PROVIDER -> {
                        // The constant stays; the contains() call that consumes it is redirected.
                        val call = (index + 1 until minOf(index + 9, instructions.size)).firstOrNull { callIndex ->
                            val candidate = instructions[callIndex]
                            val reference = (candidate as? ReferenceInstruction)?.reference as? MethodReference
                            candidate.opcode == Opcode.INVOKE_VIRTUAL && reference != null &&
                                "${reference.definingClass}->${reference.name}(${reference.parameterTypes.joinToString("")})${reference.returnType}" == STRING_CONTAINS &&
                                (candidate as FiveRegisterInstruction).registerD == register
                        } ?: throw PatchException("Provider authority in ${target.type} is not used by String.contains")
                        val contains = instructions[call] as FiveRegisterInstruction
                        edits += Triple(call, true,
                            "invoke-static {v${contains.registerC}, v${contains.registerD}}, " +
                                "$CUSTOM_GALLERY_PICKER->containsProvider(Ljava/lang/String;Ljava/lang/CharSequence;)Z")
                        containsSites++
                    }
                }
            }
            if (edits.isEmpty()) return@forEach
            edits.sortedByDescending { it.first }.forEach { (index, replace, smali) ->
                if (replace) method.replaceInstruction(index, smali) else method.addInstructions(index, smali)
            }
            modified += method
        }
    }
    if (regexSites == 0) throw PatchException("Google Photos provider regex not found in Zalo")
    if (containsSites == 0) throw PatchException("Google Photos provider authority check (String.contains) not found in Zalo")
    return modified
}

@Suppress("unused")
val customGalleryPickerPatch = patch(
    name = "Custom gallery picker",
    description = "Always shows the gallery button in the chat picker and lets it open any installed gallery " +
        "or file app instead of Google Photos; the picked files join the picker's selection to review and send. Asks which app on first use; long-press the button to change " +
        "it. A default app can be set in the patch options.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, galleryPickerQueriesPatch)
    extendWith("extensions/extension.mpe")
    photosPackageOption()

    execute {
        val defaultPackage = photosPackageOption.value?.trim().orEmpty()
        registerApplied(PatchId.CUSTOM_GALLERY_PICKER, mapOf("photosPackage" to defaultPackage))
        // The generic photo icon of the button; no Nezumi Settings row to bring the icons along.
        addNezumiIcons()
        bakeStringStub(CUSTOM_GALLERY_PICKER, "defaultPackage", defaultPackage)

        val picker = patchQuickPicker() + patchResultShape()
        registerHooks(PatchId.CUSTOM_GALLERY_PICKER, *picker.toTypedArray())
        // Constant and call swaps in many obfuscated classes: attributed for crashes, no breadcrumb.
        // ydk runs for many unrelated tasks: attributed for crashes, no breadcrumb.
        registerTouched(PatchId.CUSTOM_GALLERY_PICKER, patchResultSelection())
        registerTouched(PatchId.CUSTOM_GALLERY_PICKER, patchSelectionPrune())
        patchProviderChecks().forEach { registerTouched(PatchId.CUSTOM_GALLERY_PICKER, it) }
    }
}
