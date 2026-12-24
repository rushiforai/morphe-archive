package semicoloncolonel.mobilestream.patches.kcl.misc

import semicoloncolonel.mobilestream.patches.kcl.shared.Constants
import semicoloncolonel.mobilestream.patches.kcl.shared.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// Krazy Coupon Lady 2026.36.0 signs in with Google through the Google Sign-In
// API (com.google.android.gms.auth.api.signin). A re-signed copy fails Google
// sign-in, because Play Services checks the caller's package and signing
// certificate. GmsCore presents the original package name and certificate
// instead. Email and Facebook sign-in do not use Google, so this is off by
// default.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "Krazy Coupon Lady",
    packageName = "com.thekrazycouponlady.kcl",
    clonePackageName = "app.mobilestream.kcl",
    // SHA-1 of the app signing certificate (CN=Krazy Coupon Lady, LLC).
    signature = "a2af53f98729b55fd460f08cffebdc24f5721eea",
    launcherActivity = "Lcom/thekrazycouponlady/kcl/app/MainActivity;",
    extraPatches = setOf(requireNativeLibsPatch),
)
