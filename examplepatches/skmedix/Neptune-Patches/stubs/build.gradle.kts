// Compile-only stand-ins for Discord classes the extensions call. Discord supplies the real ones, so these are on
// the extensions' classpath and never in their dex.
plugins {
    id("neptune.kotlin")
}

dependencies {
    compileOnly(libs.morphe.api)
}
