// The code that all Morphe extensions share, such as Logger, Utils and the settings classes.
// It has no code of its own. Built to extensions/shared.mpe, which sharedExtensionPatch() adds to the app.

dependencies {
    implementation(libs.morphe.extensions.library)
}

android {
    namespace = "app.morphe.extension"
}
