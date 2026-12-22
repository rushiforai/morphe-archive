// SPDX-License-Identifier: AGPL-3.0-or-later

// Read from the root project: the Reseam workspace applies java-library to a subproject before it gets `libs`.
val junit = libs.junit

subprojects {
    plugins.withId("java-library") {
        dependencies.add("testImplementation", junit)
    }
}
