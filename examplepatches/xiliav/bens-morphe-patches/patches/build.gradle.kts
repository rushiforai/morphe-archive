group = "io.github.xiliav.benspatches"

val patchTarget = providers.gradleProperty("patchTarget").orElse("all").get()
require(patchTarget in setOf("all", "citizen", "transit")) {
    "Use -PpatchTarget=all, citizen or transit"
}
if (patchTarget != "all") {
    layout.buildDirectory.set(layout.projectDirectory.dir("build/isolated/$patchTarget"))
    val excluded = if (patchTarget == "citizen") "thetransit" else "citizen"
    listOf("main", "test").forEach { source ->
        kotlin.sourceSets.named(source) {
            kotlin.exclude("app/template/patches/$excluded/**")
        }
    }
}

if (patchTarget == "citizen") {
    // Morphe automatically adds the Android extension to main resources.
    configurations.named("extensionsDependencyScope") {
        dependencies.removeIf { it is ProjectDependency && it.path == ":extensions:extension" }
    }
} else {
    apply(from = rootProject.file("gradle/transit-maps.gradle.kts"))
    val mapsConfig = tasks.named("generateTransitConfig")
    kotlin.sourceSets.named("main") {
        kotlin.srcDir(mapsConfig)
    }
}

patches {
    about {
        name = "Ben's Morphe Patches"
        description = "Android app patches for use with Morphe Manager"
        source = "https://github.com/xiliav/bens-morphe-patches"
        author = "xiliav"
        contact = "https://github.com/xiliav/bens-morphe-patches/issues"
        website = "https://morphe.software/add-source?github=xiliav/bens-morphe-patches"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

// The catalog generator needs Gson and full Kotlin type names at runtime.
// These dependencies stay on its classpath and out of the patch bundle.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    patchListGeneratorClasspath(kotlin("reflect", "2.4.21"))
    testImplementation("junit:junit:4.13.2")
}

tasks.test {
    useJUnit()
    testLogging {
        events("passed", "failed", "skipped")
    }
}

tasks.named("check") {
    if (patchTarget != "citizen") dependsOn(":extensions:extension:testDebugUnitTest")
}

tasks {
    register<JavaExec>("generatePatchesList") {
        doFirst {
            check(patchTarget == "all") { "Only combined builds can generate the release catalog" }
        }
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
