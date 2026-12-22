// SPDX-License-Identifier: AGPL-3.0-or-later

dependencies {
    compileOnly(project(":shared:behaviour-imgur-api"))
    compileOnly(project(":shared:runtime-net-http"))
    testImplementation(project(":shared:behaviour-imgur-api"))
    testImplementation(project(":shared:runtime-net-http"))
    testImplementation(libs.org.json)
}
