package semicoloncolonel.mobilestream.patches.kcl.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

// ─────────────────────────────────────────────────────────────────────────────
// Krazy Coupon Lady 2026.36.0 keeps its native libraries (libsqliteJni.so,
// libsigner.so, and the rest) in the ABI split APK
// (config.arm64_v8a.apk), not in base.apk. Patching a base.apk or a single
// .apk alone drops them, and the patched app crashes at launch when it opens
// its database. The Play Store copy patched with "Use installed app", and the
// full .apkm bundle, both keep them. Every Krazy Coupon Lady patch depends on
// this check, which refuses such an input with a clear message instead of
// building an app that cannot start.
// ─────────────────────────────────────────────────────────────────────────────

private val ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")

internal val requireNativeLibsPatch = resourcePatch {
    execute {
        val present = ABIS.any { abi ->
            try {
                get("lib/$abi/libsqliteJni.so", true).exists()
            } catch (e: Exception) {
                false
            }
        }
        if (!present) {
            throw PatchException(
                "Krazy Coupon Lady's native libraries are missing from this input, so the patched app would crash " +
                    "at launch. Install Krazy Coupon Lady from Google Play and patch it with \"Use installed app\", " +
                    "or patch the full .apkm bundle. A base.apk or a single .apk does not have them.",
            )
        }
    }
}
