// SPDX-License-Identifier: AGPL-3.0-or-later

dependencies {
    compileOnly(project(":shared:behaviour-imgur-api"))
    // Sync bundles OkHttp, so the extension calls the app's copy.
    compileOnly(libs.okhttp)
    testImplementation(project(":shared:behaviour-imgur-api"))
    testImplementation(libs.okhttp)
    testImplementation(libs.org.json)
}
