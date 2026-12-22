// SPDX-License-Identifier: AGPL-3.0-or-later

dependencies {
    compileOnly(project(":shared:behaviour-redgifs-api"))
    compileOnly(project(":shared:runtime-redgifs-api"))
    testImplementation(project(":shared:behaviour-redgifs-api"))
    testImplementation(project(":shared:runtime-redgifs-api"))
    testImplementation(project(":shared:runtime-net-http"))
    testImplementation(libs.org.json)
}
