package semicoloncolonel.mobilestream.patches.groupon.shared

import semicoloncolonel.mobilestream.patches.shared.misc.requireNativeLibsPatch as requireNativeLibs

// ─────────────────────────────────────────────────────────────────────────────
// Groupon 26.20.1 is an Expo / React Native app, and its native libraries
// (libreactnative.so, libhermes.so, and the rest) are in the ABI split APK
// (config.arm64_v8a.apk or config.armeabi_v7a.apk), not in base.apk. Patching
// a base.apk or a single .apk alone drops them, and the patched app crashes at
// launch. The Play Store copy patched with "Use installed app", and the full
// .apkm bundle, both keep them. The bundle patches depend on this check, which
// refuses such an input with a clear message instead of building an app that
// cannot start.
// ─────────────────────────────────────────────────────────────────────────────

internal val requireNativeLibsPatch = requireNativeLibs("Groupon", "libreactnative.so")
