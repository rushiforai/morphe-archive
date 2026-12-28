// SPDX-License-Identifier: GPL-3.0-or-later
extension { name = "extensions/booking.mpe" }
android {
    namespace = "app.zaxor.extension.booking"
    sourceSets.getByName("main") { java.directories.add("../../shared-ui/src/main/java") }
    buildFeatures { buildConfig = true }
    defaultConfig {
        val bundleVersion = rootProject.version.toString().replace("\\", "\\\\").replace("\"", "\\\"")
        buildConfigField("String", "BUNDLE_VERSION", "\"$bundleVersion\"")
    }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
}
