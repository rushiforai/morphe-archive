package app.template.patches.eyecon.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import org.w3c.dom.Element

private const val MAIN_LAYOUT = "res/layout/activity_main_new.xml"

/** The bottom bar buttons of the main screen, in layout order. */
private val BOTTOM_TABS = listOf("EIB_home", "EIB_sms", "EB_keypad", "EIB_id", "EIB_spam", "EIB_rewards", "EIB_premium")

/**
 * Sets android:visibility="gone" on one bottom bar button of the main screen. The button stays in the
 * layout (the app still looks the view up by id and wires its click handler), it is just not drawn, and
 * the buttons that are left share the bar. The bar is checked first: it must still hold every expected
 * button, so a layout rework fails the patch instead of hiding something else.
 */
private fun hideBottomTab(id: String) = resourcePatch(
    description = "Hides one bottom bar button on the main screen.",
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        decode(MAIN_LAYOUT)
        document(MAIN_LAYOUT).use { doc ->
            val all = doc.getElementsByTagName("*")
            val views = (0 until all.length).mapNotNull { all.item(it) as? Element }
            fun byId(name: String) = views.filter { it.getAttribute("android:id").substringAfter('/') == name }
            val bar = byId("LL_bottom_navigation").singleOrNull()
                ?: throw PatchException("$MAIN_LAYOUT: expected one LL_bottom_navigation")
            val children = (0 until bar.childNodes.length).mapNotNull { bar.childNodes.item(it) as? Element }
                .map { it.getAttribute("android:id").substringAfter('/') }
            if (children != BOTTOM_TABS) {
                throw PatchException("$MAIN_LAYOUT: the bottom bar holds $children, expected $BOTTOM_TABS")
            }
            val tab = byId(id).singleOrNull() ?: throw PatchException("$MAIN_LAYOUT: expected one $id")
            if (tab.parentNode !== bar) throw PatchException("$MAIN_LAYOUT: $id is not in the bottom bar")
            tab.setAttribute("android:visibility", "gone")
        }
    }
}

@Suppress("unused")
val hideSmsTabPatch = resourcePatch(
    name = "Hide SMS tab",
    description = "Hides the SMS tab in the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)
    dependsOn(hideBottomTab("EIB_sms"))
}

@Suppress("unused")
val hideIdPlusTabPatch = resourcePatch(
    name = "Hide ID+ tab",
    description = "Hides the ID+ tab in the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)
    dependsOn(hideBottomTab("EIB_id"))
}

@Suppress("unused")
val hideSpamTabPatch = bytecodePatch(
    name = "Hide Spam tab",
    description = "Hides the Spam tab in the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)
    // The layout edit covers the screen until the keypad-position method first runs.
    dependsOn(hideBottomTab("EIB_spam"))

    execute {
        // The keypad-position method sets EIB_spam VISIBLE whenever the remote Rewards flag is off (always so with
        // Hide Rewards tab), which undoes the layout edit; before every return the button is set GONE again.
        hideBarButtonBeforeReturns(KeypadPositionFingerprint.method, "EIB_spam", "Hide Spam tab")
    }
}
