package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.drawableNamed
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"


private const val ALERTS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/settings/SettingsAlerts;"

private const val SETTLE_METHOD = "settle(Lpa/d;)V"

private const val SETTINGS_SCREEN = "Lpa/d;"

/** The category the rows sit in, and the rows, named here and in the extension. */
private const val ALERTS_CATEGORY = "sync_up_alerts"

private const val ALERT_ROW = "sync_up_alert_"

/** How many rows there are to say something with. The extension counts on exactly this many. */
private const val ROWS = 4

/** The row that opens what has been put away, which the extension hides while nothing is. */
private const val PUT_AWAY_ROW = "sync_up_alerts_dismissed_row"

/**
 * The row an alert is drawn in: a preference of ours that draws Sync's own callout card, the one
 * its *"Sync has had quite a big update!"* is drawn in.
 */
private const val CARD_CLASS = "app.morphe.extension.syncforreddit.settings.AlertCard"

private const val CARD_CLASS_DESCRIPTOR = "Lapp/morphe/extension/syncforreddit/settings/AlertCard;"

/** The row's layout, which holds nothing but Sync's own `view_tooltip`. */
private const val CARD_LAYOUT = "sync_up_alert_card"

/** Sync's callout card, a `<merge>` of a Material card, an icon, the words, and a close button. */
private const val SYNCS_CARD = "view_tooltip"

/** What the section around the cards draws, which is nothing. */
private const val NOTHING_LAYOUT = "sync_up_nothing"

/**
 * The icons the rows are given, one per level. Checked rather than assumed: most of the
 * drawables the app names are stubs the shrinker left behind, and a row given one takes its
 * whole screen down the moment it is drawn.
 */
private val icons = listOf("outline_report_24", "outline_info_24")

/**
 * Whether every one of them turned out to be a real drawing.
 *
 * <p>Worked out while the resources are being written, because that is where a drawable can be
 * read, and used while the code is being written, which happens afterwards: a patch's
 * dependencies run before it does, so by then this has been answered.
 */
private var iconsAreReal = false

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

/**
 * Writes the rows an alert is shown in onto the front page of the settings.
 *
 * <p>Hidden until something has to be said: the extension turns the whole section on only where
 * there is an alert, so a copy with nothing wrong looks exactly as it did.
 */
internal val settingsAlertsRowsPatch = resourcePatch(
    description = "Adds the rows an alert is shown in to the front page of the settings.",
) {
    execute {
        // Blank rows the app fills at runtime by looking each up by key: a copy is a blank
        // row for ever, and a second row under the same key for the lookup to find.
        GatheredSettings.notGathered("sync_up_alert")

        // Sync's own card, put in a row of ours. Built line by line rather than from a
        // template: trimming the indent off a template happens after what goes into it has been
        // put in, which has already put four spaces in front of an XML declaration once here.
        if (!get("res/layout/$SYNCS_CARD.xml").exists()) {
            throw PatchException("Sync's callout card, $SYNCS_CARD, is not in this copy")
        }
        get("res/layout/$CARD_LAYOUT.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<FrameLayout xmlns:android=\"$ANDROID_NAMESPACE\"\n" +
                    "    android:layout_width=\"match_parent\"\n" +
                    "    android:layout_height=\"wrap_content\">\n" +
                    "    <include layout=\"@layout/$SYNCS_CARD\" />\n" +
                    "</FrameLayout>\n",
        )

        // The section the cards sit in draws nothing of its own. A category with no heading
        // still takes the space a heading would, which left the first card further from Sync's
        // own callout than the cards are from one another.
        get("res/layout/$NOTHING_LAYOUT.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<View xmlns:android=\"$ANDROID_NAMESPACE\"\n" +
                    "    android:layout_width=\"match_parent\"\n" +
                    "    android:layout_height=\"0dp\" />\n",
        )

        document("res/xml/cat_root.xml").use { document ->
            val screen = document.documentElement

            val category = document.createElement("PreferenceCategory")
            category.setAttribute("android:key", ALERTS_CATEGORY)
            category.setAttribute("android:layout", "@layout/$NOTHING_LAYOUT")
            // Off until the extension turns it on, so that nothing flashes up on a screen
            // where there is nothing wrong.
            category.setAttribute("app:isPreferenceVisible", "false")

            // No heading: Sync's own callout has none, and these are drawn as it is.
            fun row(key: String): Element {
                val row = document.createElement(CARD_CLASS)
                row.setAttribute("android:key", key)
                row.setAttribute("android:layout", "@layout/$CARD_LAYOUT")
                row.setAttribute("app:isPreferenceVisible", "false")
                return row
            }

            repeat(ROWS) { at -> category.appendChild(row("$ALERT_ROW$at")) }

            // The way back to anything that was put away. Hidden until something has been,
            // and inside the same section so that it is still reachable when every alert
            // there is has been dismissed.
            category.appendChild(row(PUT_AWAY_ROW))

            // Straight under Sync's own callout, which these are drawn to match, and so above
            // every section of the screen: an alert that has to be scrolled to is one nobody
            // reads. Where the callout is not there, above the first section instead.
            // `Sync Up` puts its own row in front of the first section too, and steps past this
            // one by its key, so the two come out in the same order whichever patch runs first.
            val callout = (0 until screen.childNodes.length)
                .map { screen.childNodes.item(it) }
                .filterIsInstance<Element>()
                .firstOrNull { it.tagName.endsWith("RootLegacyTooltipPreference") }
            if (callout != null) {
                screen.insertBefore(category, callout.nextSibling)
            } else {
                val sections = document.getElementsByTagName("PreferenceCategory")
                val first = (0 until sections.length)
                    .map { sections.item(it) as Element }
                    .firstOrNull { it.parentNode === screen }
                    ?: throw PatchException("No section on the front page to put the alerts above")
                screen.insertBefore(category, first)
            }
        }

        iconsAreReal = icons.all { drawableNamed(it) != null }
    }
}

/**
 * Says at the top of the settings what is wrong, where anything is.
 *
 * <p>Has no name, so it is not offered as a patch to choose. Anything that wants to be able to
 * say something depends on it, and Morphe applies it once however many of them do — so the rows
 * are written once, the hook is injected once, and a patch that needs alerts does not have to
 * carry a copy of any of it.
 *
 * <p>What is said comes from the extension, which asks each source in turn; a source answers
 * for itself whether its own patch is in this copy, so a build without it has nothing to say
 * and the section never appears.
 */
internal val settingsAlertsPatch = bytecodePatch(
    description = "Says at the top of the settings what needs attention.",
) {
    dependsOn(sharedExtensionPatch, settingsAlertsRowsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        // Reached from whatever app package the call is injected into, so a class that is not
        // public throws the first time a settings screen is opened rather than at patch time.
        val alerts = classDefByOrNull(ALERTS_CLASS_DESCRIPTOR)
            ?: throw PatchException("$ALERTS_CLASS_DESCRIPTOR is not in the app to be called")
        if (alerts.accessFlags and AccessFlags.PUBLIC.value == 0) {
            throw PatchException("$ALERTS_CLASS_DESCRIPTOR is not public, so it cannot be called")
        }

        Fingerprint(definingClass = ALERTS_CLASS_DESCRIPTOR, name = "isPatchIncluded")
            .method.returnEarly(true)

        // Only where every icon is a real drawing. Nothing cosmetic should be able to take a
        // screen down, and the front page of the settings is the worst one to lose.
        if (iconsAreReal) {
            Fingerprint(definingClass = ALERTS_CLASS_DESCRIPTOR, name = "iconsAreThere")
                .method.returnEarly(true)
        }

        // Built by the preference library by class name, from the XML above, so it has to be
        // public with a public (Context, AttributeSet) constructor. Neither fails until the
        // settings are opened, and then it takes the screen down, so both are checked here.
        val card = classDefByOrNull(CARD_CLASS_DESCRIPTOR)
            ?: throw PatchException("$CARD_CLASS_DESCRIPTOR is not in the app to be shown")
        if (card.accessFlags and AccessFlags.PUBLIC.value == 0) {
            throw PatchException("$CARD_CLASS_DESCRIPTOR is not public, so it cannot be built")
        }
        card.methods.firstOrNull { method ->
            method.name == "<init>" &&
                    method.accessFlags and AccessFlags.PUBLIC.value != 0 &&
                    method.parameterTypes.map { it.toString() } ==
                    listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
        } ?: throw PatchException("$CARD_CLASS_DESCRIPTOR cannot be built from the settings XML")

        // Sync's settings screens are its own fragments, so there is nowhere of ours to run
        // from. Done as a screen finishes loading its rows, which every screen passes through;
        // a screen without these rows is left alone.
        Fingerprint(
            definingClass = SETTINGS_SCREEN,
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                instructions.count() - 1,
                "invoke-static { p0 }, $ALERTS_CLASS_DESCRIPTOR->$SETTLE_METHOD",
            )
        }
    }
}
