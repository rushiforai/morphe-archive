// SPDX-License-Identifier: AGPL-3.0-or-later

// What both apps' extensions use, in one module and so one DEX file: the leaves of behaviour/ and runtime/ below,
// compiled into this edition with their tests. App extensions take it compileOnly. A leaf only one app uses belongs in
// that app's extension: Reseam fingerprints a patch by the modules it uses, so a change here re-patches both apps.
for (leaf in listOf(
    "behaviour/app/imgur/api",
    "behaviour/app/reddit/api",
    "behaviour/app/reddit/links",
    "behaviour/app/reddit/media",
    "behaviour/app/redgifs/api",
    "runtime/net/http",
    "runtime/reddit/api",
    "runtime/reddit/media",
    "runtime/redgifs/api",
)) {
    val source = rootDir.resolve("../../$leaf")
    the<SourceSetContainer>().named("main") { java.srcDir(source.resolve("src/main/java")) }
    the<SourceSetContainer>().named("test") { java.srcDir(source.resolve("src/test/java")) }
}

dependencies {
    testImplementation(libs.org.json)
}
