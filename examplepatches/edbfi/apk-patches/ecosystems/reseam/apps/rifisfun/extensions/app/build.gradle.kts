// SPDX-License-Identifier: AGPL-3.0-or-later

// Everything the patches add to rif beyond :shared:common, in one DEX file: this edition's hooks and the runtime/ leaves
// only rif uses, with their tests.
for (leaf in listOf(
    "runtime/rifisfun/api",
    "runtime/rifisfun/imgur",
    "runtime/rifisfun/links",
    "runtime/rifisfun/media",
)) {
    val source = rootDir.resolve("../../$leaf")
    the<SourceSetContainer>().named("main") { java.srcDir(source.resolve("src/main/java")) }
    the<SourceSetContainer>().named("test") { java.srcDir(source.resolve("src/test/java")) }
}
// The app classes both editions compile against, never dexed.
the<SourceSetContainer>().named("stubs") { java.srcDir(rootDir.resolve("../../runtime/stubs/rifisfun/src/main/java")) }

dependencies {
    compileOnly(project(":shared:common"))
    testImplementation(project(":shared:common"))
    testImplementation(libs.org.json)
}
