// SPDX-License-Identifier: AGPL-3.0-or-later

// Everything the patches add to rif beyond :shared:common, in one DEX file: the facades the hooks call and what only rif
// uses of behaviour/ and runtime/, with the tests.
for (root in listOf("facades/rifisfun", "behaviour/app/rifisfun", "runtime/rifisfun")) {
    val source = rootDir.resolve("../../$root/src")
    the<SourceSetContainer>().named("main") { java.srcDir(source.resolve("main/java")) }
    the<SourceSetContainer>().named("test") { java.srcDir(source.resolve("test/java")) }
}
// The app classes both editions compile against, never dexed.
the<SourceSetContainer>().named("stubs") { java.srcDir(rootDir.resolve("../../runtime/stubs/rifisfun/src/main/java")) }

dependencies {
    compileOnly(project(":shared:common"))
    testImplementation(project(":shared:common"))
    testImplementation(libs.org.json)
}
