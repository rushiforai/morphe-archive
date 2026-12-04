package app.template.patches.drtv.misc.ads

import app.morphe.patcher.Fingerprint

// DRTV is built on the Massive Axis SDK (axis.android.sdk.*) and R8 keeps its class and member
// names (see COMPATIBILITY_DRTV), as it keeps the Smart AdServer library (com.smartadserver.*).

internal const val DRX11_VIEW_HOLDER = "Laxis/android/sdk/app/templates/pageentry/webview/viewholder/DRX11ViewHolder;"
internal const val DRX11_BINDING = "Laxis/android/sdk/app/databinding/Drx11ViewHolderBinding;"

// The 'DRX11' page-entry template is the Smart AdServer banner row (front and sports pages). Both the
// editorial and the sports path build this holder; registerViewItems() inflates the banner layout
// and its own catch block is the "no banner" case (binding = null, itemView hidden).
internal object BannerRowRegisterViewItemsFingerprint : Fingerprint(
    definingClass = DRX11_VIEW_HOLDER,
    name = "registerViewItems",
    returnType = "V",
    parameters = listOf(),
)

// Smart AdServer SDK start-up: SASConfiguration.configure(Context, siteId) fetches the remote
// config and initialises OpenMeasurement. The 3-argument overload delegates to this one.
internal object SmartAdServerConfigureFingerprint : Fingerprint(
    definingClass = "Lcom/smartadserver/android/library/util/SASConfiguration;",
    name = "configure",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I"),
)
