// SPDX-License-Identifier: AGPL-3.0-or-later

// Shared Android runtime from runtime/redgifs/api, compiled into this edition with its tests. Extensions that call it
// take it compileOnly; each app's patch module adds it once to reseamExtensions.
val runtime = rootDir.resolve("../../runtime/redgifs/api")
the<SourceSetContainer>().named("main") { java.srcDir(runtime.resolve("src/main/java")) }
the<SourceSetContainer>().named("test") { java.srcDir(runtime.resolve("src/test/java")) }

dependencies {
    compileOnly(project(":shared:behaviour-redgifs-api"))
    compileOnly(project(":shared:runtime-net-http"))
    testImplementation(project(":shared:behaviour-redgifs-api"))
    testImplementation(project(":shared:runtime-net-http"))
    testImplementation(libs.org.json)
}
