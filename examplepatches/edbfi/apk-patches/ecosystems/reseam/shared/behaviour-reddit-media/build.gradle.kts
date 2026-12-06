// SPDX-License-Identifier: AGPL-3.0-or-later

// Shared behaviour from behaviour/app/reddit/media, compiled into this edition with its tests. Extensions that call it
// take it compileOnly; each app's patch module adds it once to reseamExtensions.
val behaviour = rootDir.resolve("../../behaviour/app/reddit/media")
the<SourceSetContainer>().named("main") { java.srcDir(behaviour.resolve("src/main/java")) }
the<SourceSetContainer>().named("test") { java.srcDir(behaviour.resolve("src/test/java")) }

dependencies {
    testImplementation("org.json:json:20260814")
}
