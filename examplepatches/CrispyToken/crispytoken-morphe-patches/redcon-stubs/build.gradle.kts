// Compile-only stubs of REDCON's (net.hexage.redcon 2.2.0) obfuscated game classes
// (c1.a, o3.z0, mojo.Platform, j3.b, ...). The fort-mod-loader extension code references
// them by their real dex names; at runtime the actual game classes satisfy those
// references. This module is a `compileOnly` dependency of :extensions:extension, so
// its classes are NEVER packaged into the extension dex and cannot collide with the
// real game classes.
//
// Layout note: deliberately top-level (not under extensions/). The Morphe patches
// plugin auto-applies com.android.application to every module it discovers under the
// extensions path, which conflicts with an explicit com.android.library. Outside that
// path the plugin leaves this module alone (it's included manually in settings).
import com.android.build.api.dsl.LibraryExtension

plugins {
    id("com.android.library")
}

configure<LibraryExtension> {
    namespace = "app.crispytoken.extension.redcon.stub"
    // Matches the compileSdk the Morphe plugin uses for extensions (already installed).
    compileSdk = 37

    defaultConfig {
        // getExternalMediaDirs() (used by the mod loader) is API 19+.
        minSdk = 19
    }
}
