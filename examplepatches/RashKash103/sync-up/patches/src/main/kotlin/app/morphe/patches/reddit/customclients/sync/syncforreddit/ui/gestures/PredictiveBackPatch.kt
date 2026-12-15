package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.gestures

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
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

private const val CASUAL_ACTIVITY =
    "Lcom/laurencedawson/reddit_sync/ui/activities/CasualActivity;"

private const val CLOSING_METHOD = "closing(Landroid/app/Activity;II)V"

/** The base of every screen given a peek, which sets the animation each one closes with. */
private const val DRAG_ACTIVITY =
    "Lcom/laurencedawson/reddit_sync/ui/activities/BaseMaterialDragActivity;"

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

private const val FLAG = "android:enableOnBackInvokedCallback"

/** Every screen of Sync's extends this one, which closes the screen on back and nothing else. */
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
    description = "Turns predictive back on in the manifest, except where a screen handles back.",
) {
    finalize {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("The manifest has no application")
            application.setAttributeNS(ANDROID_NAMESPACE, FLAG, "true")

            val activities = document.getElementsByTagName("activity")
            val packageName = document.documentElement.getAttribute("package")
            var excluded = 0
            for (at in 0 until activities.length) {
                val activity = activities.item(at) as Element
                var name = activity.getAttribute("android:name")
                if (name.startsWith(".")) {
                    name = packageName + name
                }
                if (name in handlesBack) {
                    activity.setAttributeNS(ANDROID_NAMESPACE, FLAG, "false")
                    excluded++
                }
            }
            if (excluded == 0) {
                throw PatchException("No screen that handles back was found in the manifest")
            }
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
        GatheredSettings.gather("Predictive back", ours = listOf(SETTING_KEY))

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
            val row = document.createElement(LIST)
            row.setAttribute("android:key", SETTING_KEY)
            row.setAttribute("android:title", "Swiping back from a post")
            row.setAttribute("android:summary", "%s")
            row.setAttribute("android:entries", "@array/${SETTING_KEY}_entries")
            row.setAttribute("android:entryValues", "@array/${SETTING_KEY}_values")
            row.setAttribute("android:defaultValue", DEFAULT_STYLE)
            category.appendChild(row)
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
            array("${SETTING_KEY}_entries", STYLES.map { it.second })
            array("${SETTING_KEY}_values", STYLES.map { it.first })
        }
    }
}

@Suppress("unused")
val predictiveBackPatch = bytecodePatch(
    name = "Predictive back gesture",
    description = "Shows the feed while you swipe back from a post, by sliding the post away or " +
            "shrinking it, on Android 14 and later.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, predictiveBackManifestPatch, predictiveBackSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$CLOSING_METHOD",
        )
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
        var closings = 0
        mutableClassDefBy(DRAG_ACTIVITY).methods.forEach { method ->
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

        // A feed in a window of its own handles back only to close its side panel or its
        // drawer first, which the peek asks about and does itself, so it opts in like the rest.
        // Checked rather than assumed: were either member to move, the window would lose the
        // panel and drawer closing on back.
        val casual = byType[CASUAL_ACTIVITY]
            ?: throw PatchException("Sync no longer opens a feed in a window of its own")
        listOf("a" to "Z", "O0" to "V").forEach { (name, returns) ->
            casual.methods.firstOrNull { method ->
                method.name == name && method.parameters.isEmpty() && method.returnType == returns &&
                    method.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value != 0
            } ?: throw PatchException("$CASUAL_ACTIVITY has no public $name()$returns")
        }
        handlesBack -= CASUAL_ACTIVITY.removePrefix("L").removeSuffix(";").replace('/', '.')

        if (handlesBack.isEmpty()) {
            throw PatchException("No screen of Sync's handles back, which is not this app")
        }
    }
}
