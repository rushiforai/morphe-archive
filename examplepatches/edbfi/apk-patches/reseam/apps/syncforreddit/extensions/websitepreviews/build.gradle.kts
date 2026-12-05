// SPDX-License-Identifier: AGPL-3.0-or-later

dependencies {
    compileOnly(project(":shared:behaviour-web-previews"))
    compileOnly(project(":shared:behaviour-tenor-api"))
    // Sync 23033 ships this version of OkHttp.
    compileOnly("com.squareup.okhttp3:okhttp:5.0.0-alpha.8")
    testImplementation(project(":shared:behaviour-web-previews"))
    testImplementation(project(":shared:behaviour-tenor-api"))
    // Sync's image client as the image client hook builds it, with ImageServer last.
    testImplementation(project(":apps:syncforreddit:extensions:imageserver"))
    testImplementation("com.squareup.okhttp3:okhttp:5.0.0-alpha.8")
}
