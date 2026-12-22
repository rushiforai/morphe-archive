// SPDX-License-Identifier: AGPL-3.0-or-later

// The app classes both editions compile against, never dexed.
the<SourceSetContainer>().named("stubs") { java.srcDir(rootDir.resolve("../../runtime/stubs/rifisfun/src/main/java")) }

dependencies {
    compileOnly(project(":shared:behaviour-reddit-links"))
    compileOnly(project(":shared:runtime-rifisfun-media"))
}
