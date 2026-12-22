// SPDX-License-Identifier: AGPL-3.0-or-later

// The app classes both editions compile against, never dexed.
the<SourceSetContainer>().named("stubs") { java.srcDir(rootDir.resolve("../../runtime/stubs/syncforreddit/src/main/java")) }

dependencies {
    compileOnly(project(":shared:runtime-syncforreddit-mlkit"))
}
