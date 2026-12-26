// SPDX-License-Identifier: AGPL-3.0-or-later
// rif's compile-only stand-ins and the facade annotation use only Java types.
plugins {
    `java-library`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

sourceSets.main {
    java.setSrcDirs(listOf("runtime/stubs/rifisfun", "facades/export").map { rootDir.resolve("../../$it/src/main/java") })
}
