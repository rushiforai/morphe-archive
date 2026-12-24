package semicoloncolonel.mobilestream.patches.fetch.shared

import semicoloncolonel.mobilestream.patches.shared.misc.requireNativeLibsPatch as sharedRequireNativeLibsPatch

// Fetch Rewards 4.73.0 keeps its native libraries (libc++_shared.so and the
// rest) in the ABI split APK, not in base.apk. Patching a base.apk or a single
// .apk alone drops them, and the patched app crashes at launch. The Play Store
// copy patched with "Use installed app", and the full .apkm bundle, both keep
// them. The Fetch patch depends on this check so a libs-less input is refused
// with a clear message instead of building an app that cannot start.
internal val requireNativeLibsPatch = sharedRequireNativeLibsPatch("Fetch Rewards", "libc++_shared.so")
