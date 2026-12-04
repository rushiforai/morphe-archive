// SPDX-License-Identifier: AGPL-3.0-or-later

dependencies {
    compileOnly(project(":shared:behaviour-reddit-api"))
    compileOnly(project(":shared:reddit-oauth"))
    testImplementation(project(":shared:behaviour-reddit-api"))
    testImplementation(project(":shared:reddit-oauth"))
}
