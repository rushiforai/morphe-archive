group = "app.morphe"

patches {
    about {
        name = "HushTumblr"
        description = "HushTumblr patches for Tumblr, built for Morphe. They turn off tracking, hide ads and clutter, give you more control over your feed and posts, and make Tumblr easier to look at and read. You can turn most of them on or off in Tumblr settings > HushTumblr."
        source = "https://github.com/SysAdminDoc/HushTumblr"
        author = "SysAdminDoc"
        contact = "https://github.com/SysAdminDoc/HushTumblr/issues"
        website = "https://github.com/SysAdminDoc/HushTumblr"
        license = "GNU General Public License v3.0, with additional GPL section 7 requirements"
    }
}

// The Bouncy Castle pin and the check that holds the build to it.
apply(from = "gradle/bouncy-castle.gradle.kts")

dependencies {
    compileOnly(libs.morphe.patcher)

    // Used by JsonGenerator.
    implementation(libs.gson)

    // Required due to smali, or build fails. Can be removed once smali is bumped.
    implementation(libs.guava)

    // The register and instruction helpers under app.morphe.util are the only thing tested
    // here. They take dexlib2 methods, so the patcher has to be on the test runtime classpath
    // as well as the compile one.
    testImplementation(libs.junit)
    testImplementation(libs.morphe.patcher)
    // Reads the signing certificate of every retained fixture. The patcher already brings this
    // exact version at run time; this puts it on the test compile classpath as well.
    testImplementation(libs.apksig)
    // Reads the resource tables of the fixtures, for the Material You theme's colour table. The
    // catalog says why the pin moves with the patcher.
    testImplementation(libs.arsclib)
}

// The published bundle's timestamp, signature and checksum, then the SBOM written beside it.
apply(from = "gradle/release-bundle.gradle.kts")
apply(from = "gradle/sbom.gradle.kts")

// The JUnit category in patches/src/test/kotlin/app/morphe/Fixtures.kt that marks every test reading a
// vendor Tumblr APK. :patches:test leaves those out and :patches:fixtureTest runs only those.
val fixtureCategory = "app.morphe.FixtureTests"

tasks {
    // The README tests read the README and the patch list, both outside this module. Declare
    // those inputs so Gradle reruns them when either changes. Both test tasks run from the same
    // classes, so both declare them.
    withType<Test>().configureEach {
        inputs.file(rootProject.file("README.md"))
            .withPropertyName("readme")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.file(rootProject.file("patches-list.json"))
            .withPropertyName("patchList")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        // PatchCategoriesTest holds the GitHub bug report form's selected_patches list to the catalog.
        inputs.file(rootProject.file(".github/ISSUE_TEMPLATE/bug_report.yml"))
            .withPropertyName("bugReportForm")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.file(rootProject.file("provenance.json"))
            .withPropertyName("provenance")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        // ProvenanceTest also reads NOTICE and every shipped source's header. A header-only edit
        // compiles to the same classes, so without these the task came back up to date and the
        // check never saw the change.
        inputs.file(rootProject.file("NOTICE"))
            .withPropertyName("notice")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        // ShortcutCallsTest holds the settings patch's shortcut rewrite to the no-call rules there.
        inputs.file(rootProject.file("scripts/injected-mutation-contracts.txt"))
            .withPropertyName("mutationContracts")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.files(
            rootProject.fileTree("patches/src/main"),
            rootProject.fileTree("extensions") {
                include("**/src/main/**")
                exclude("**/build/**")
            },
        )
            .withPropertyName("shippedSources")
            .withPathSensitivity(PathSensitivity.RELATIVE)
    }
    // The quick run: everything but the vendor APKs. A test that reads them without the category
    // fails here (Fixtures.TASK_PROPERTY) rather than slowing this task down.
    test {
        useJUnit { excludeCategories(fixtureCategory) }
        systemProperty("hushtumblr.fixtures", "refuse")
    }
    // The tests that open the vendor APKs, after the quick ones. One fork: FixtureDex keeps each
    // build's dex files for the whole run, about 60 MB for a Pinterest build when this was measured, and the decoded
    // manifests beside them, so every build is unzipped once per run instead of once per test.
    // A second fork would read every build again and need this heap as well.
    val fixtureTest = register<Test>("fixtureTest") {
        group = "verification"
        description = "Runs the patch tests that read the vendor Tumblr APKs in HUSHTUMBLR_FIXTURE_DIR."
        testClassesDirs = sourceSets["test"].output.classesDirs
        classpath = sourceSets["test"].runtimeClasspath
        useJUnit { includeCategories(fixtureCategory) }
        shouldRunAfter(test)
        maxParallelForks = 1
        maxHeapSize = "1g"
        // The fixture tests skip when this is unset and read the folder when it is set. What the
        // folder holds is the input, not its name: a run whose APK was swapped, re-signed or
        // deleted under the same path has to run again, not come back up to date or out of the
        // build cache with the last folder's verdict. Relative, so where the folder sits on this
        // machine does not count, and an APK moved into or out of a subfolder does: the tests
        // read only the folder's top level, and name only would call that move no change.
        // Blank counts as unset, as Fixtures.kt reads it; File("") would be the whole project.
        val fixtureDirectory = providers.environmentVariable("HUSHTUMBLR_FIXTURE_DIR")
        inputs.files(fixtureDirectory.map { if (it.isBlank()) emptyList() else listOf(File(it)) }.orElse(emptyList()))
            .withPropertyName("fixtures")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        // Gradle counts a skipped test as a pass, and a category nothing carries runs no test at
        // all. Either would let the push gate through without a fixture read, so the results are
        // counted here: no test is always a failure, and a skip is one whenever the gate asks for
        // the fixtures (HUSHTUMBLR_REQUIRE_FIXTURES=1).
        val results = reports.junitXml.outputLocation
        val required = providers.environmentVariable("HUSHTUMBLR_REQUIRE_FIXTURES").map { it == "1" }.orElse(false)
        inputs.property("requireFixtures", required)
        val category = fixtureCategory
        doLast {
            val suites = results.get().asFile.listFiles { file -> file.name.startsWith("TEST-") && file.name.endsWith(".xml") }.orEmpty()
            var ran = 0
            var skipped = 0
            for (suite in suites) {
                val header = Regex("""<testsuite\b[^>]*>""").find(suite.readText())?.value
                    ?: throw GradleException("${suite.name} holds no testsuite element.")
                ran += Regex("""\btests="(\d+)"""").find(header)?.groupValues?.get(1)?.toInt() ?: 0
                skipped += Regex("""\bskipped="(\d+)"""").find(header)?.groupValues?.get(1)?.toInt() ?: 0
            }
            if (ran == 0) {
                throw GradleException(
                    "fixtureTest ran no tests. Nothing carries the $category category, or a filter left none."
                )
            }
            if (required.get() && skipped > 0) {
                throw GradleException(
                    "fixtureTest skipped $skipped of $ran tests while the push gate requires the fixtures. " +
                        "Read the skipped tests' reasons in ${results.get().asFile}."
                )
            }
        }
    }
    // Without the fixtures every one of them skips, as they did inside :patches:test, so check
    // still runs them and a contributor without the APKs sees why.
    check {
        dependsOn(fixtureTest)
    }
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        // jar, not build. build runs check, which runs test, and ReadmePatchNamesTest asserts
        // that the checked-in patches-list.json names exactly the patches the Kotlin sources
        // declare. Adding or renaming a patch therefore failed the test before the task that
        // regenerates the list could run, and the only ways through were -x test or editing the
        // generated JSON by hand. The generator reads build/libs/patches-<version>.mpp, which
        // jar produces; the test and verifyBundle are still the gate afterwards, which is the
        // order that can actually pass.
        dependsOn(jar)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
        args(project.version.toString())
    }
    // The patch list has to be regenerated before anything publishes the bundle.
    publish {
        dependsOn("generatePatchesList")
    }
}
