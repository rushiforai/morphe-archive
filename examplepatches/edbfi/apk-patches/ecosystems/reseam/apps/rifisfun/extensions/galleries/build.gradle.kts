// SPDX-License-Identifier: AGPL-3.0-or-later

dependencies {
    compileOnly(project(":shared:behaviour-reddit-api"))
    compileOnly(project(":shared:behaviour-reddit-media"))
    compileOnly(project(":shared:runtime-net-http"))
    compileOnly(project(":shared:runtime-reddit-api"))
    compileOnly(project(":shared:runtime-reddit-media"))
    testImplementation(project(":shared:behaviour-reddit-api"))
    testImplementation(project(":shared:behaviour-reddit-media"))
    testImplementation(project(":shared:runtime-net-http"))
    testImplementation(project(":shared:runtime-reddit-api"))
    testImplementation(project(":shared:runtime-reddit-media"))
    testImplementation(libs.org.json)
}
