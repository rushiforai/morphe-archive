group = "app.morphe"

patches {
    about {
        name = "Patches VK Video TV"
        description = "Patches for VK Video TV (com.vk.tv)"
        source = "https://github.com/PerfLite/morphe-patches-vk-video-tv"
        author = "PerfLite"
        contact = "na"
        website = "https://github.com/PerfLite/morphe-patches-vk-video-tv"
        license = "GNU General Public License v3.0, with additional GPL section 7 requirements"
    }
}

val patchListGeneratorClasspath: Configuration by configurations.creating

dependencies {
    implementation(libs.guava)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.morphe.patcher)
    implementation(libs.morphe.patches.library)
    patchListGeneratorClasspath(libs.gson)
    compileOnly(project(":patches:stub"))
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"
        dependsOn("buildAndroid")
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }

    register<JavaExec>("patchVkVideo") {
        description = "Applies Morphe patches to VK Video TV APK/APKS and creates vk-video-tv-morphe.apk"
        dependsOn("jar")

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.patches.vkvideo.VkVideoPatcherRunnerKt")
        maxHeapSize = "4g"

        val inputFiles = project.rootProject.projectDir.listFiles { f ->
            f.isFile && (f.name.endsWith(".apks", ignoreCase = true) || (f.name.endsWith(".apk", ignoreCase = true) && !f.name.contains("cloned", ignoreCase = true) && !f.name.contains("merged", ignoreCase = true) && !f.name.contains("morphe", ignoreCase = true)))
        }
        val inputApk = inputFiles?.firstOrNull()?.absolutePath ?: project.rootProject.file("com-vk-tv.apks").absolutePath
        val outputApk = project.rootProject.file("vk-video-tv-morphe.apk").absolutePath
        args = listOf(inputApk, outputApk)
    }

    publish {
        dependsOn("generatePatchesList")
    }

    named("build") {
        dependsOn("buildAndroid")
    }
}
