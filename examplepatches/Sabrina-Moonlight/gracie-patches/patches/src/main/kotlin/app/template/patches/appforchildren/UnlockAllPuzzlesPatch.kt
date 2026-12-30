package app.template.patches.appforchildren

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * App For Children — com.tappyhappy.appforchildren
 * versionName 1.09 / versionCode 9 (smali verified).
 *
 * Local IAP unlock: SharedPreferences key "purchase".
 * SKU: com.tappyhappy.appforchildren.allpuzzles (inapp).
 *
 * Layers (smali-confirmed):
 *  1) x0.j(Context)Z — getBoolean("purchase", false) → return true
 *  2) x0.o(Context, Z, Date)V — force p1=true so billing cannot clear unlock
 *  3) j1.h()Z — private gate that only calls x0.j → return true
 *
 * x0.b(Context) already returns all h1 puzzles when j() is true — no extra patch.
 * No ads, PairIP, or analytics trackers in this APK.
 */
internal val APP_FOR_CHILDREN = Compatibility(
    name = "App For Children",
    packageName = "com.tappyhappy.appforchildren",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF9800,
    targets = listOf(
        AppTarget(version = "1.09", versionCode = 9, minSdk = 19),
    ),
)

/** public static j(Context)Z — prefs "purchase". */
private object AppForChildrenPurchaseGetterFingerprint : Fingerprint(
    definingClass = "Lcom/tappyhappy/appforchildren/x0;",
    name = "j",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
    strings = listOf("purchase"),
)

/** public static o(Context, Z, Date)V — writes purchase + purchaseDate. */
private object AppForChildrenPurchaseSetterFingerprint : Fingerprint(
    definingClass = "Lcom/tappyhappy/appforchildren/x0;",
    name = "o",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Ljava/util/Date;",
    ),
    isStatic = true,
    strings = listOf("purchase", "purchaseDate"),
)

/**
 * private h()Z on abstract j1 — only body is x0.j(Context).
 * Matched by class + name + return; not static.
 */
private object AppForChildrenJ1PurchaseGateFingerprint : Fingerprint(
    definingClass = "Lcom/tappyhappy/appforchildren/j1;",
    name = "h",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = false,
)

@Suppress("unused")
val unlockAllPuzzlesPatch = bytecodePatch(
    name = "Unlock all puzzles",
    description = "Unlocks every puzzle so the whole set is available without purchase.",
    default = true,
) {
    compatibleWith(APP_FOR_CHILDREN)

    execute {
        // Layer 1 — purchase getter always true (main unlock)
        AppForChildrenPurchaseGetterFingerprint.method.returnEarly(true)

        // Layer 2 — setter always stores true (billing cannot clear)
        AppForChildrenPurchaseSetterFingerprint.method.addInstructions(
            0,
            "const/4 p1, 0x1",
        )

        // Layer 3 — j1.h gate always true
        AppForChildrenJ1PurchaseGateFingerprint.method.returnEarly(true)
    }
}
