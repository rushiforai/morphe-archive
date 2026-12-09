import org.gradle.jvm.tasks.Jar
import java.util.zip.ZipFile

group = "dev.zioyre.ramblercustomendpoint"

val patchMetadataSourceSet = sourceSets.create("patchMetadata") {
    java.srcDir("src/patchMetadata/kotlin")
}
patchMetadataSourceSet.compileClasspath += sourceSets.main.get().output
patchMetadataSourceSet.runtimeClasspath += sourceSets.main.get().output

configurations.named(patchMetadataSourceSet.implementationConfigurationName) {
    extendsFrom(configurations["implementation"])
}

patches {
    about {
        name = "Gboard Rambler Custom Endpoint"
        description = "Routes Gboard Rambler voice typing to your own self-hosted streaming STT + LLM / Voxtral gateway (Protocol v1). Off by default; stacks with Gboard Patches v5.0.0 and Gboard Rambler Enhancements v2.0.0 (Gboard 18.8.3)."
        source = "git@github.com:Zioyre/gboard-rambler-custom-endpoint.git"
        author = "Zioyre"
        contact = "https://github.com/Zioyre/gboard-rambler-custom-endpoint/issues"
        website = "https://github.com/Zioyre/gboard-rambler-custom-endpoint"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

dependencies {
    implementation(libs.gson)
    add(patchMetadataSourceSet.implementationConfigurationName, libs.gson)
    testImplementation(libs.gson)
    testImplementation(libs.junit)
}

tasks {
    val syncExtensionTask = project(":extensions:extension").tasks.named("syncExtension")

    named<Jar>("jar") {
        dependsOn(syncExtensionTask)
    }

    named<Test>("test") {
        dependsOn(named<Jar>("jar"), syncExtensionTask)
        // Tests read the generated .rve to verify the extension ABI used by our smali hooks.
        systemProperty(
            "rce.extensionDex",
            project(":extensions:extension").layout.buildDirectory
                .file("morphe/extensions/rambler-custom-endpoint.rve").get().asFile.absolutePath,
        )
    }

    matching { it.name == "buildAndroid" }.configureEach {
        // Never let :patches:test -> :patches:jar overwrite classes.dex after buildAndroid.
        mustRunAfter(named<Test>("test"), named<Jar>("jar"))
        doLast {
            val mpp = layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile
            check(mpp.isFile) { "Expected Android patch bundle at $mpp" }
            ZipFile(mpp).use { zip ->
                check(zip.getEntry("classes.dex") != null) {
                    "Android patch bundle $mpp is missing classes.dex (Morphe Manager requires it)"
                }
            }
        }
    }

    register<JavaExec>("generatePatchesList") {
        description = "Generate patches-list.json from the built Morphe patch bundle."
        dependsOn("buildAndroid", patchMetadataSourceSet.classesTaskName)
        classpath = patchMetadataSourceSet.runtimeClasspath
        mainClass.set("dev.zioyre.ramblercustomendpoint.util.PatchListGeneratorKt")
        workingDir = projectDir
    }
}
