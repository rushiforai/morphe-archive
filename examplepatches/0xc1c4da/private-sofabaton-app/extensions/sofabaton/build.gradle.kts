val fixtureResources = tasks.register<Sync>("prepareTestStrings") {
    from(rootProject.file("patches/src/main/resources/addresources")) {
        eachFile { path = "${relativePath.segments[0]}/${relativePath.segments[1]}.xml" }
        includeEmptyDirs = false
    }
    into(layout.buildDirectory.dir("test-strings"))
}

android {
    namespace = "org.local.x2.core"
    compileSdk = 37
    defaultConfig { minSdk = 26 }
    // This application packages the library once; other payloads use it compile-only.
    sourceSets["main"].java.setSrcDirs(emptyList<String>())
    sourceSets["debug"].res.srcDir(layout.buildDirectory.dir("test-strings").get().asFile)
    sourceSets["test"].resources.srcDir(rootProject.file("tests/fixtures"))
    // Exercise the optional payloads together with the real preferences UI
    // under Robolectric. No optional class or host stub enters the core MPE.
    sourceSets["test"].java.srcDirs("../backup/src/main/java", "../backup/src/host/java",
        "../catalogues/src/main/java")
    testOptions.unitTests.isIncludeAndroidResources = true
    lint { checkOnly += "NewApi" }
}

tasks.matching { it.name == "preDebugBuild" }.configureEach { dependsOn(fixtureResources) }

dependencies {
    implementation(project(":extensions:sofabaton:library"))
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}

tasks.withType<Test>().configureEach {
    // Robolectric's API 36 ApplicationSharedMemory shadow uses this JDK API.
    jvmArgs("--add-exports=java.base/jdk.internal.access=ALL-UNNAMED")
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
}
