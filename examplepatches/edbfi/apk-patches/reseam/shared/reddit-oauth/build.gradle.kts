// SPDX-License-Identifier: AGPL-3.0-or-later

// OAuthConfig is patch-time code that each app's patch module compiles; its tests run here.
kotlin.sourceSets.named("test") {
    kotlin.srcDir("src/patch/kotlin")
}
