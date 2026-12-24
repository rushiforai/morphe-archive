// SPDX-License-Identifier: AGPL-3.0-or-later

// What both apps' extensions use of behaviour/ and runtime/, in one module and so one DEX file, with its tests. App
// extensions take it compileOnly. Reseam fingerprints a patch by the modules it uses, so a change here re-patches both apps.
for (root in listOf("behaviour/app/common", "runtime/common")) {
    val source = rootDir.resolve("../../$root/src")
    the<SourceSetContainer>().named("main") { java.srcDir(source.resolve("main/java")) }
    the<SourceSetContainer>().named("test") { java.srcDir(source.resolve("test/java")) }
}

dependencies {
    testImplementation(libs.org.json)
}
