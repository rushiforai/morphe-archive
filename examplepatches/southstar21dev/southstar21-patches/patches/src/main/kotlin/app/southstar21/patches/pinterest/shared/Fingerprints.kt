package app.southstar21.patches.pinterest.shared

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The bottom bar. The class and its overrides keep their names, its own methods don't. */
internal const val BAR_CLASS = "Lcom/pinterest/navigation/view/FloatingBottomNavBar;"

/**
 * The main activity's own setup, which sets its layout first and then looks for the views in it.
 * Class and method keep their names.
 */
internal object MainActivitySetupFingerprint : Fingerprint(
    definingClass = "Lcom/pinterest/activityLibrary/activity/task/activity/MainActivity;",
    name = "setupActivity",
    returnType = "V",
    parameters = listOf(),
)

/** The main activity's start, which puts off making the bottom bar until the first page has been up. */
internal object MainActivityCreateFingerprint : Fingerprint(
    definingClass = "Lcom/pinterest/activityLibrary/activity/task/activity/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** The name Pinterest's timer has for it. */
internal const val BAR_DELAY_NAME = "TAG_DELAYED_BOTTOM_NAV_INFLATION"

internal object BarAttachedFingerprint : Fingerprint(
    definingClass = BAR_CLASS,
    name = "onAttachedToWindow",
    returnType = "V",
    parameters = listOf(),
)

internal object BarDispatchTouchFingerprint : Fingerprint(
    definingClass = BAR_CLASS,
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

/**
 * The bar's method that moves the selection to the tab at an index. The only one that calls
 * setSelected twice, off for the old tab and on for the new one.
 */
internal object BarSelectTabFingerprint : Fingerprint(
    definingClass = BAR_CLASS,
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.firstOrNull()?.toString() == "I" &&
            method.references<MethodReference>().count { it.name == "setSelected" } == 2
    },
)

/**
 * Works out how much room pages leave for the bar: its height, plus the upload bar's while one
 * shows, and what is left of that while the bar slides away. It answers with a small state class
 * that only its toString still names.
 */
internal object BarReservedHeightFingerprint : Fingerprint(
    parameters = listOf("I", "Z"),
    custom = { method, _ ->
        method.returnType.startsWith("L") &&
            method.references<MethodReference>().let { calls ->
                calls.any { it.name == "getHeight" && it.returnType == "I" } &&
                    calls.any { it.name == "getView" && it.returnType == "Landroid/widget/LinearLayout;" } &&
                    calls.any { it.name == "<init>" && it.definingClass == method.returnType }
            }
    },
)

/** Sets the padding of the list in Pinterest's own list view: start, top, end and bottom. */
internal object ListPaddingFingerprint : Fingerprint(
    definingClass = "Lcom/pinterest/ui/grid/PinterestRecyclerView;",
    returnType = "V",
    parameters = listOf("I", "I", "I", "I"),
    custom = { method, _ -> method.references<MethodReference>().any { it.name == "setPaddingRelative" } },
)

/**
 * onViewCreated of Pinterest's Settings page. It shares its layout with the pages under it, so what names
 * it is one of the extras only it is opened with.
 */
internal object SettingsPageViewCreatedFingerprint : Fingerprint(
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    custom = { _, classDef ->
        classDef.readsField("fragment_settings_menu") && classDef.hasString("SETTINGS_EXTRAS_KEY_ALLOW_CREATOR_HUB_ENTRY_POINTS")
    },
)

/** The base of Pinterest's pages, as each one's views are there. Its name is gone, its property names aren't. */
internal object PageViewCreatedFingerprint : Fingerprint(
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    custom = { _, classDef ->
        classDef.hasString("NAVIGATION_MODEL_BUNDLE_KEY") && classDef.hasString("bottomNavBarState")
    },
)

private const val BEHAVIOR_PACKAGE = "Lcom/pinterest/navigation/view/behavior"
internal const val SCROLL_DIRECTION_CLASS = "$BEHAVIOR_PACKAGE/VerticalScrollingBehavior\$a;"

/**
 * One of the two ways Pinterest hides its bar as a page scrolls, which one is up to its servers: this one
 * fades the row of tabs, and brings it back once the page rests.
 */
internal object ScrollFadeFingerprint : Fingerprint(
    definingClass = "$BEHAVIOR_PACKAGE/LilypadBottomNavDwellBehavior;",
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ -> method.references<FieldReference>().any { it.name == "Invisible" } },
)

/** The other one slides the whole bar, by the direction of the scroll. */
internal object ScrollSlideFingerprint : Fingerprint(
    definingClass = "$BEHAVIOR_PACKAGE/BottomNavigationBehavior;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", SCROLL_DIRECTION_CLASS),
)

private const val BANNER_CLASS = "Lcom/pinterest/feature/board/detail/actions/view/BoardActionUpsellBannerView;"

/** Puts the banner with suggestions on a board where it stands, and later moves it with the bar. */
internal fun Method.placesBoardBanner() = references<FieldReference>().let { fields ->
    fields.any { it.name == BANNER_GAP } && fields.any { it.type == BANNER_CLASS }
}
internal const val BANNER_GAP = "floating_nav_bottom_screen_offset"
internal const val BANNER_BAR = "floating_nav_bottom_bar_height"

private inline fun <reified T> Method.references(): List<T> = implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference as? T }.orEmpty()

private fun ClassDef.readsField(name: String) = methods.any { method -> method.references<FieldReference>().any { it.name == name } }

/** Whether a class's toString still has [text]: names an obfuscated class. */
internal fun ClassDef.hasString(text: String) = methods.any { method -> method.references<StringReference>().any { text in it.string } }
