// SPDX-License-Identifier: GPL-3.0-or-later
extension { name = "extensions/capcut.mpe" }
android {
    namespace = "app.zaxor.extension.capcut"
    sourceSets { getByName("main") { java.directories.add("../../shared-ui/src/main/java") } }
}
dependencies { testImplementation("junit:junit:4.13.2") }
