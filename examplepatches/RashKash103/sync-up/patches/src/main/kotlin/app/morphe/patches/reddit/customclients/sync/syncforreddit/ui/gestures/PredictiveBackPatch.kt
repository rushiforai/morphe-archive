package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.gestures

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/gestures/PredictiveBack;"

private const val WATCH_METHOD = "watch(Landroid/app/Application;)V"

private const val WINDOWS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/gestures/BackWindows;"

private const val DIALOG_SHOWN = "dialogShown(Landroid/app/Dialog;)V"

private const val NOTE_CANCELABLE = "noteCancelable(Landroid/app/Dialog;Z)V"

private const val NOTE_BUILDER = "noteBuilder(Ljava/lang/Object;Z)V"

private const val SHOWING_FROM = "showingFrom(Ljava/lang/Object;)V"

/** The builders whose dialogs this cannot otherwise see being told whether back closes them. */
private val BUILDERS = setOf(
    "Landroid/app/AlertDialog\$Builder;", "Landroidx/appcompat/app/b\$a;",
    "Lcom/google/android/material/dialog/MaterialAlertDialogBuilder;",
)

private const val POPUP_SHOWN = "popupShown(Landroid/widget/PopupWindow;)V"

/** The framework's dialogs, which everything showing a dialog extends. */
private val FRAMEWORK_DIALOGS = setOf(
    "Landroid/app/Dialog;", "Landroid/app/AlertDialog;", "Landroid/app/ProgressDialog;",
    "Landroid/app/DatePickerDialog;", "Landroid/app/TimePickerDialog;",
)

private const val POPUP_WINDOW = "Landroid/widget/PopupWindow;"

private const val CASUAL_ACTIVITY =
    "Lcom/laurencedawson/reddit_sync/ui/activities/CasualActivity;"

private const val MAIN_ACTIVITY =
    "Lcom/laurencedawson/reddit_sync/ui/activities/MainActivity;"

private const val CLOSING_METHOD = "closing(Landroid/app/Activity;II)V"

/** The base of every screen given a peek, which sets the animation each one closes with. */
private const val DRAG_ACTIVITY =
    "Lcom/laurencedawson/reddit_sync/ui/activities/BaseMaterialDragActivity;"

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

private const val FLAG = "android:enableOnBackInvokedCallback"

/** Every screen of Sync's extends this one, which closes the screen on back and nothing else. */
private const val IMAGE_ACTIVITY =
    "Lcom/laurencedawson/reddit_sync/ui/activities/media/AbstractImageActivity;"
private const val BASE_ACTIVITY = "Lcom/laurencedawson/reddit_sync/ui/activities/BaseActivity;"

/**
 * What a screen overrides to do something of its own on back.
 *
 * <p>With predictive back on, Android 13 and later stop sending the back key to a screen, and
 * stop calling its `onBackPressed`, so whatever a screen did there quietly stops. Sync does most
 * of its back handling in `onKeyUp`: the feed closes its drawer and search before leaving, a web
 * page steps back through its history, a post being written asks before it is thrown away, and
 * the picture viewer closes with its own animation.
 */
private val HANDLES_BACK = setOf("onKeyUp", "onKeyDown", "dispatchKeyEvent", "onBackPressed")

/**
 * Whether a method does something of its own on back. `onBackPressed` always does; a key method
 * only where it asks about the back key, which is key 4. The thread screen handles the volume
 * keys and nothing else, and it is the screen predictive back is most wanted on.
 */
private fun handlesBackKey(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
    if (method.name !in HANDLES_BACK) return false
    val instructions = method.implementation?.instructions ?: return false
    if (method.name == "onBackPressed") return true
    return instructions.any {
        (it as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)
            ?.narrowLiteral == 4 && (it.opcode == com.android.tools.smali.dexlib2.Opcode.CONST_4 ||
            it.opcode == com.android.tools.smali.dexlib2.Opcode.CONST_16)
    }
}

/** The screens that do something of their own on back, worked out from the app. */
private val handlesBack = linkedSetOf<String>()

/**
 * Turns predictive back on for the app and off again for each screen that handles back itself,
 * once the bytecode has said which those are.
 */
internal val predictiveBackManifestPatch = resourcePatch(
    description = "Turns predictive back on in the manifest for every screen.",
) {
    finalize {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("The manifest has no application")
            // Every screen: one that handles back itself is handed the gesture by the extension,
            // which gives it the back key it would have had.
            application.setAttributeNS(ANDROID_NAMESPACE, FLAG, "true")
        }
    }
}

private const val SETTING_KEY = "sync_up_predictive_back_style"

/** How a back gesture is drawn, each as stored and as it reads. */
private val STYLES = listOf(
    "off" to "Off",
    "shrink" to "Shrink the post, with the feed beside it",
    "slide" to "Slide the post away, with the feed beneath it",
)

/** Slide unless the reader chooses otherwise: it reads much as Sync's own closing does. */
private const val DEFAULT_STYLE = "slide"

/** One choice in the Predictive back category: its key, its title, its choices, and its default. */
private class BackChoice(
    val key: String,
    val title: String,
    val choices: List<Pair<String, String>>,
    val default: String,
)

/** How each kind of thing back closes is drawn, each its own row, the post's first. */
private val CHOICES = listOf(
    BackChoice(SETTING_KEY, "Swiping back from a post", STYLES, DEFAULT_STYLE),
    BackChoice(
        "sync_up_predictive_back_screens", "Swiping back from other screens",
        listOf(
            "off" to "Off",
            "shrink" to "Shrink the screen, with the one beneath beside it",
            "slide" to "Slide the screen away, with the one beneath it",
        ),
        "slide",
    ),
    BackChoice(
        "sync_up_predictive_back_inside", "Going back inside the main screen",
        listOf("off" to "Off", "on" to "Shrink and fade, then grow in what was before"), "on",
    ),
    BackChoice(
        "sync_up_predictive_back_sheets", "Back from sheets",
        listOf("off" to "Off", "on" to "Slide down with your finger"), "on",
    ),
    BackChoice(
        "sync_up_predictive_back_menus", "Back from menus and pop-ups",
        listOf("off" to "Off", "on" to "Shrink toward the button they came from"), "on",
    ),
    BackChoice(
        "sync_up_predictive_back_dialogs", "Back from dialogs",
        listOf("off" to "Off", "on" to "Shrink toward their middle"), "on",
    ),
    BackChoice(
        "sync_up_predictive_back_viewer", "Back from the picture viewer",
        listOf("off" to "Off", "shrink" to "Shrink the picture in place"), "shrink",
    ),
)

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"

private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"

/**
 * The choice of how a back gesture is drawn, in a category of its own straight after Sync's Gestures, since Sync
 * hides whole categories of the General screen in tablet mode. Slide until changed.
 */
internal val predictiveBackSettingsPatch = resourcePatch(
    description = "Adds the choice of how a back gesture is drawn.",
) {
    execute {
        GatheredSettings.gather(
            "Predictive back",
            "What the back gesture shows as it is drawn",
            ours = CHOICES.map { it.key },
            icon = "outline_arrow_back_24",
        )

        document("res/xml/cat_general.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val gestures = (0 until headers.length).map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Gestures" }
                ?.parentNode as? Element
                ?: throw PatchException("No Gestures category to put the switch after")

            val category = document.createElement("PreferenceCategory")
            val header = document.createElement(CATEGORY_HEADER)
            header.setAttribute("app:categoryTitle", "Predictive back")
            category.appendChild(header)
            CHOICES.forEach { choice ->
                val row = document.createElement(LIST)
                row.setAttribute("android:key", choice.key)
                row.setAttribute("android:title", choice.title)
                row.setAttribute("android:summary", "%s")
                row.setAttribute("android:entries", "@array/${choice.key}_entries")
                row.setAttribute("android:entryValues", "@array/${choice.key}_values")
                row.setAttribute("android:defaultValue", choice.default)
                category.appendChild(row)
            }
            gestures.parentNode.insertBefore(category, gestures.nextSibling)
        }

        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            fun array(name: String, items: List<String>) {
                val array = document.createElement("string-array")
                array.setAttribute("name", name)
                items.forEach {
                    val item = document.createElement("item")
                    item.appendChild(document.createTextNode(it))
                    array.appendChild(item)
                }
                resources.appendChild(array)
            }
            CHOICES.forEach { choice ->
                array("${choice.key}_entries", choice.choices.map { it.second })
                array("${choice.key}_values", choice.choices.map { it.first })
            }
        }
    }
}

@Suppress("unused")
val predictiveBackPatch = bytecodePatch(
    name = "Predictive back gesture",
    description = "Shows what is beneath while you swipe back, on Android 14 and later: a " +
            "screen slides or shrinks away, a sheet sinks, and a dialog or menu shrinks.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, predictiveBackManifestPatch, predictiveBackSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$CLOSING_METHOD",
            "$WINDOWS_CLASS_DESCRIPTOR->$DIALOG_SHOWN",
            "$WINDOWS_CLASS_DESCRIPTOR->$NOTE_CANCELABLE",
            "$WINDOWS_CLASS_DESCRIPTOR->$NOTE_BUILDER",
            "$WINDOWS_CLASS_DESCRIPTOR->$SHOWING_FROM",
            "$WINDOWS_CLASS_DESCRIPTOR->$POPUP_SHOWN",
        )
        Fingerprint(
            definingClass = WINDOWS_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // The peek on the screens that only close on back. Before any window exists, so the
        // first screen opened is given one too.
        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
        )

        // The closing animation Sync sets as one of these screens closes, answered by the peek,
        // which has already carried the screen off by then. Same registers, same shape, so
        // nothing around the call moves.
        // The picture viewer's own fade too, which a peek replaces with its own when the picture
        // is not drawn back into the feed.
        var closings = 0
        listOf(DRAG_ACTIVITY, IMAGE_ACTIVITY).flatMap { mutableClassDefBy(it).methods }.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    instruction.getReference<MethodReference>()?.let {
                        it.name == "overridePendingTransition" && it.parameterTypes.size == 2
                    } == true
            }.forEach { (at, instruction) ->
                val call = instruction as FiveRegisterInstruction
                method.replaceInstruction(
                    at,
                    "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, " +
                        "$EXTENSION_CLASS_DESCRIPTOR->$CLOSING_METHOD",
                )
                closings++
            }
        }
        if (closings == 0) {
            throw PatchException("Sync no longer sets the animation its screens close with")
        }

        val byType = mutableMapOf<String, com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { byType[it.type] = it }

        fun handles(type: String): Boolean {
            var at: String? = type
            while (at != null && at != BASE_ACTIVITY) {
                val classDef = byType[at] ?: return false
                if (classDef.methods.any { handlesBackKey(it) }) {
                    return true
                }
                at = classDef.superclass
            }
            return false
        }

        fun extendsBase(type: String): Boolean {
            var at: String? = type
            while (at != null) {
                if (at == BASE_ACTIVITY) return true
                at = byType[at]?.superclass
            }
            return false
        }

        byType.values.filter { it.type.startsWith("Lcom/laurencedawson/reddit_sync/") }
            .filter { extendsBase(it.type) && handles(it.type) }
            .forEach { handlesBack += it.type.removePrefix("L").removeSuffix(";").replace('/', '.') }

        // What the extension asks ahead of a gesture, checked rather than assumed: were any of
        // these to move, a screen would lose what it does on back before it closes.
        fun requireMember(type: String, name: String, returns: String) {
            byType[type]?.methods?.firstOrNull { method ->
                method.name == name && method.parameters.isEmpty() && method.returnType == returns &&
                    method.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value != 0
            } ?: throw PatchException("$type has no public $name()$returns")
        }
        requireMember(CASUAL_ACTIVITY, "a", "Z")
        requireMember(MAIN_ACTIVITY, "a", "Z")
        requireMember(MAIN_ACTIVITY, "b1", "Z")
        listOf("drawer", "panel", "c0").forEach { name ->
            byType[MAIN_ACTIVITY]?.fields?.firstOrNull { it.name == name }
                ?: throw PatchException("$MAIN_ACTIVITY has no field $name")
        }

        // Asked ahead by the extension rather than handed the gesture, so that where back would
        // only close them Android draws its own peek, or its way home from the main screen.
        listOf(CASUAL_ACTIVITY, MAIN_ACTIVITY,
            "Lcom/laurencedawson/reddit_sync/ui/activities/WebViewActivity;").forEach {
            handlesBack -= it.removePrefix("L").removeSuffix(";").replace('/', '.')
        }

        if (handlesBack.isEmpty()) {
            throw PatchException("No screen of Sync's handles back, which is not this app")
        }

        // Every dialog and popup window the app shows, wherever it is shown from (Sync's own
        // code, androidx's DialogFragment showing a sheet, Material, and this bundle's own), is
        // handed to the extension straight after, which gives its window a back gesture of its
        // own. A dialog is anything whose class leads to the framework's; the call is `show()`,
        // and a popup window's is any of its `show` methods.
        fun leadsTo(type: String, roots: Set<String>): Boolean {
            var at: String? = type
            var steps = 0
            while (at != null && steps++ < 20) {
                if (at in roots) return true
                at = byType[at]?.superclass
            }
            return false
        }
        val shows = mutableListOf<Triple<String, String, List<Pair<Int, String>>>>()
        byType.values.forEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val found = mutableListOf<Pair<Int, String>>()
                instructions.forEachIndexed { at, instruction ->
                    if (instruction.opcode != Opcode.INVOKE_VIRTUAL &&
                        instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    val called = instruction.getReference<MethodReference>() ?: return@forEachIndexed
                    // Whether back closes a dialog cannot be asked of it (Android 17 refuses the
                    // field), so it is noted as it is said: on the dialog, or on a builder whose
                    // dialog then comes out of show().
                    if (called.name == "setCancelable" && called.parameterTypes == listOf("Z") &&
                        instruction is FiveRegisterInstruction && instruction.registerCount == 2) {
                        val on = instruction.registerC
                        val value = instruction.registerD
                        if (called.returnType == "V" && leadsTo(called.definingClass, FRAMEWORK_DIALOGS)) {
                            found += at to "invoke-static { v$on, v$value }, " +
                                "$WINDOWS_CLASS_DESCRIPTOR->$NOTE_CANCELABLE"
                        } else if (called.definingClass in BUILDERS || leadsTo(called.definingClass, BUILDERS)) {
                            // After the move-result, which nothing may come between; and not
                            // where it writes over the value being noted.
                            val next = instructions.getOrNull(at + 1)
                            val after = if (next?.opcode == Opcode.MOVE_RESULT_OBJECT) at + 1 else at
                            val overwritten = next?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                                (next as OneRegisterInstruction).registerA == value
                            if (!overwritten) {
                                found += after to "invoke-static { v$on, v$value }, " +
                                    "$WINDOWS_CLASS_DESCRIPTOR->$NOTE_BUILDER"
                            }
                        }
                        return@forEachIndexed
                    }
                    if (!called.name.startsWith("show")) return@forEachIndexed
                    val register = when (instruction) {
                        is FiveRegisterInstruction -> instruction.registerC
                        is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction ->
                            instruction.startRegister
                        else -> return@forEachIndexed
                    }
                    // A builder's show() hands the dialog back rather than being called on it: the
                    // dialog is then the result, read from the move-result that follows.
                    if (called.name == "show" && called.parameterTypes.isEmpty() &&
                        leadsTo(called.returnType, FRAMEWORK_DIALOGS)) {
                        val next = instructions.getOrNull(at + 1)
                        if (next?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                            val result = (next as OneRegisterInstruction).registerA
                            val invoke = if (result > 15) "invoke-static/range { v$result .. v$result }"
                                else "invoke-static { v$result }"
                            found += (at + 1) to "$invoke, $WINDOWS_CLASS_DESCRIPTOR->$DIALOG_SHOWN"
                            // The builder, noted just before, so the dialog it hands back is
                            // known to be the one its setCancelable was about.
                            val from = if (register > 15) "invoke-static/range { v$register .. v$register }"
                                else "invoke-static { v$register }"
                            found += (at - 1) to "$from, $WINDOWS_CLASS_DESCRIPTOR->$SHOWING_FROM"
                        }
                        return@forEachIndexed
                    }
                    if (called.returnType != "V") return@forEachIndexed
                    val call = when {
                        called.name == "show" && called.parameterTypes.isEmpty() &&
                            leadsTo(called.definingClass, FRAMEWORK_DIALOGS) -> DIALOG_SHOWN
                        (called.name == "showAsDropDown" || called.name == "showAtLocation") &&
                            leadsTo(called.definingClass, setOf(POPUP_WINDOW)) -> POPUP_SHOWN
                        else -> return@forEachIndexed
                    }
                    val invoke = if (register > 15) "invoke-static/range { v$register .. v$register }"
                        else "invoke-static { v$register }"
                    found += at to "$invoke, $WINDOWS_CLASS_DESCRIPTOR->$call"
                }
                if (found.isNotEmpty()) {
                    shows += Triple(classDef.type, method.name + method.parameterTypes.joinToString("") +
                        method.returnType, found)
                }
            }
        }
        var dialogs = 0
        var popups = 0
        shows.forEach { (type, signature, found) ->
            val method = mutableClassDefBy(type).methods.first {
                it.name + it.parameterTypes.joinToString("") + it.returnType == signature
            }
            found.sortedByDescending { it.first }.forEach { (at, call) ->
                method.addInstruction(at + 1, call)
                if (call.endsWith(DIALOG_SHOWN)) dialogs++ else popups++
            }
        }
        if (dialogs == 0) throw PatchException("No dialog is shown anywhere in the app")

        // Handed to the extension: each of these is given the back key it would have had.
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "handlesBack",
            returnType = "Ljava/lang/String;",
        ).method.addInstructions(
            0,
            """
                const-string v0, "${handlesBack.joinToString(",")}"
                return-object v0
            """,
        )
    }
}
