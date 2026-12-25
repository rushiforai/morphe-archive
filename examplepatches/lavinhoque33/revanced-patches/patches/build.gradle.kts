// Modified by lavin33, 2026-12-04.

import java.util.zip.ZipFile

// Resolve local composite build projects (smali, patcher) to jars for compilation,
// same as the runtime classpath. Otherwise, both the classes directory and the jar
// are passed to D8 by buildAndroid, and it fails with "Classpath type already present".
configurations.compileClasspath {
    attributes {
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    }
}

group = "app.morphe"

patches {
    about {
        name = "RVX Patches"
        description = "Patches for RVX"
        source = "git@github.com:anddea/revanced-patches.git"
        author = "Aaron Veil (anddea)"
        contact = "https://github.com/anddea/revanced-patches/issues"
        website = "https://rvxtranslate.vercel.app/"
        license = "GNU General Public License v3.0"
    }
}

dependencies {
    // Used by JsonGenerator.
    implementation(libs.gson)
    testImplementation(libs.junit)
}

tasks {
    // Empty inline XML comments wrap long source lines without adding a space or a line break.
    // The Android resource writer treats those comments as literal text. Join them before packaging.
    named<ProcessResources>("processResources") {
        doLast {
            val wrap = Regex("<!--\\s*-->")
            outputs.files.asFileTree.matching { include("**/strings.xml") }.forEach { file ->
                val xml = file.readText()
                if (wrap.containsMatchIn(xml)) file.writeText(xml.replace(wrap, ""))
            }
        }
    }
    named<JavaCompile>("compileTestJava") {
        options.release.set(17)
    }
    jar {
        exclude("app/morphe/generator")
        from(rootProject.file("NOTICE")) { into("META-INF") }
    }
    // Desktop patching can succeed with JVM classes alone. Both Android Managers need the root DEX.
    val bundle = jar.flatMap { it.archiveFile }
    val verifyAndroidBundle = register("verifyAndroidBundle") {
        dependsOn("buildAndroid")
        inputs.file(bundle)
        doLast {
            ZipFile(bundle.get().asFile).use { zip ->
                val dex = checkNotNull(zip.getEntry("classes.dex")) { "${zip.name} is missing classes.dex" }
                zip.getInputStream(dex).use { input ->
                    check(dex.size >= 112 && input.readNBytes(4).contentEquals("dex\n".toByteArray())) {
                        "${zip.name} has an invalid classes.dex"
                    }
                }
            }
        }
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build, verifyAndroidBundle)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.generator.MainKt")
    }
    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs = listOf("-Xcontext-parameters")
    }
}
