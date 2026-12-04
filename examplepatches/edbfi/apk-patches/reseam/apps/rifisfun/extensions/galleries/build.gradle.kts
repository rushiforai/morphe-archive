// SPDX-License-Identifier: AGPL-3.0-or-later

dependencies {
    compileOnly(project(":shared:behaviour-reddit-api"))
    compileOnly(project(":shared:behaviour-reddit-media"))
    testImplementation(project(":shared:behaviour-reddit-api"))
    testImplementation(project(":shared:behaviour-reddit-media"))
    testImplementation("org.json:json:20260814")
}
