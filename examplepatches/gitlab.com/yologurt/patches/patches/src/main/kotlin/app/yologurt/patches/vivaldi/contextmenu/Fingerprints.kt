package app.yologurt.patches.vivaldi.contextmenu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.instanceOf
import app.morphe.patcher.literal
import app.morphe.patcher.newInstance
import com.android.tools.smali.dexlib2.AccessFlags

internal const val CHROME_TABBED_ACTIVITY_CLASS = "Lorg/chromium/chrome/browser/ChromeTabbedActivity;"

/**
 * Called when "Open in tab stack" is picked from the long press menu of a link.
 * In the browser window it shows a list of stacks to choose from, everywhere else it opens
 * the link in a new background tab in the current tab's stack (launch type 14).
 */
internal object OpenInTabGroupFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lorg/chromium/url/GURL;",
        "L",
        "Lorg/chromium/content_public/browser/AdditionalNavigationParams;",
    ),
    filters = listOf(
        newInstance("Lorg/chromium/content_public/browser/LoadUrlParams;"),
        instanceOf(CHROME_TABBED_ACTIVITY_CLASS),
        literal(14),
    )
)

/**
 * Returns the label of a long press menu item. The tab stack item is named
 * "Open in tab stack" in the browser window when stacks exist, and "Open in new tab stack" otherwise.
 */
internal object ContextMenuItemTitleFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lorg/chromium/chrome/browser/profiles/Profile;",
        "I",
    ),
    filters = listOf(
        instanceOf(CHROME_TABBED_ACTIVITY_CLASS),
    )
)
