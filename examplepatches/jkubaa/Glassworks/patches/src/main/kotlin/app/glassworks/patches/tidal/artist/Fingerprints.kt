package app.glassworks.patches.tidal.artist

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val COMPOSABLES = "com.tidal.android.feature.profile.ui.v2.composables"

/**
 * A composable of TIDAL's artist (profile v2) page, found by its Compose trace name. Trace names
 * keep source names, so they survive obfuscation; the line number is left out so the fingerprint
 * keeps matching when TIDAL edits the file. Lambdas inside the composable have their own trace
 * names ("Name.<anonymous>"), so they do not match.
 */
private fun profileComposable(name: String, file: String, packageName: String = COMPOSABLES) = Fingerprint(
    returnType = "V",
    filters = listOf(string("$packageName.$name ($file.kt:", StringComparisonType.STARTS_WITH)),
)

/** The All / Music / About tab row. */
internal val ProfileTabsRowFingerprint = profileComposable("ProfileTabsRow", "ProfileTabsRow")

/** The content of the tab row: it builds the style and calls TIDAL's tabs with a Modifier. */
internal val ProfileTabsRowContentFingerprint = Fingerprint(
    filters = listOf(
        string("$COMPOSABLES.ProfileTabsRow.<anonymous> (ProfileTabsRow.kt:", StringComparisonType.STARTS_WITH),
    ),
)

/** Square Market's Tab composable: one tab of a tab row. */
internal val MarketTabFingerprint = profileComposable(
    "Tab",
    "MarketTabs",
    "com.squareup.ui.market.components.internal",
)

/** The label of Square Market's Tab composable. */
internal val MarketTabTextFingerprint = Fingerprint(
    filters = listOf(
        string("com.squareup.ui.market.components.internal.Tab.Text (MarketTabs.kt:", StringComparisonType.STARTS_WITH),
    ),
)

/** The name, fan count and links under the artist photo: a Column of Rows, aligned to the start. */
internal val ProfileInfoDetailsFingerprint = profileComposable("ProfileInfoDetails", "ProfileHeaderView")

/** The Row of round buttons: the primary one (Play) first, then Follow and Share. */
internal val RefreshedActionsFingerprint = profileComposable("RefreshedActions", "ProfileHeaderView")

/** One round button: a Material Button clipped to a circle, white for Play and dark for the others. */
internal val CircularActionFingerprint = profileComposable("CircularAction", "ProfileHeaderView")

/** The main link line (an artist's website): a full-width clickable Text. */
internal val MainLinkFingerprint = profileComposable("MainLink", "ProfileHeaderView")

/** The content of a round button: its icon, sized with Modifier.size(20.dp). */
internal val CircularActionContentFingerprint = Fingerprint(
    filters = listOf(
        string("$COMPOSABLES.CircularAction.<anonymous> (ProfileHeaderView.kt:", StringComparisonType.STARTS_WITH),
    ),
)

/**
 * The page list's builder (the LazyColumn content lambda of ProfileScreenScrollableContent). It adds
 * the header item, then the tab row item when there is more than one tab, then the sections.
 */
internal val ProfileListContentFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(name = "item\$default"),
        fieldAccess(
            definingClass = "Lcom/tidal/android/feature/profile/domain/model/ProfileTab\$Kind;",
            name = "ALL",
        ),
    ),
)

/** The whole header: photo, name block and buttons. Its first parameter is its view state. */
internal val ProfileHeaderViewFingerprint = profileComposable("ProfileHeaderView", "ProfileHeaderView")

/** Applies the artist's page colors (ProfilePageColors, its first parameter) to the page's theme. */
internal val ProfilePageThemeFingerprint =
    profileComposable("ProfilePageTheme", "ProfilePageTheme", "com.tidal.android.feature.profile.ui.v2")

/** Marks the artist page feature as present for the settings page. */
internal object ArtistPageFeatureFingerprint : Fingerprint(
    definingClass = "Lapp/glassworks/extension/tidal/settings/Features;",
    name = "artistPage",
    returnType = "Z",
    parameters = listOf(),
)
