package app.kaveet.patches.ring.layout.shopdeals

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal const val ENTRY_POINT =
    "Lcom/ringapp/feature/accessories/business/managers/CompatibleAccessoriesManager\$EntryPoint;"

/**
 * `CompatibleAccessoriesManager.h(locationId, entryPoint, language)` fetches deals from the server.
 * Every Shop Deals surface gets its deals from here: the dashboard toolbar button, the sidebar badge,
 * the For You feed, What's New and the deep link handler.
 */
internal object GetDealsFingerprint : Fingerprint(
    definingClass = "Lcom/ringapp/feature/accessories/business/managers/CompatibleAccessoriesManager;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lio/reactivex/subjects/SingleSubject;",
    parameters = listOf("Ljava/lang/String;", ENTRY_POINT, "Ljava/lang/String;"),
    filters = listOf(
        methodCall(name = "getShopDeals"),
    )
)
