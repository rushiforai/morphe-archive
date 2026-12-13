import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.tasks.compile.JavaCompile

extension {
    name = "extensions/ytfullscreen.mpe"
}

dependencies {
    compileOnly(libs.morphe.extensions.library)
    compileOnly(project(":extensions:shared:library"))
    compileOnly(libs.annotation)
    compileOnly(libs.protobuf.javalite)
}

configure<ApplicationExtension> {
    defaultConfig {
        minSdk = 26
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

tasks.withType<JavaCompile>().configureEach {
    doLast {
        // Keep only standalone YouTube add-on extension classes in extensions/ytfullscreen.mpe
        val destDir = destinationDirectory.get().asFile
        destDir.walkTopDown()
            .filter { it.isFile && it.extension == "class" }
            .filter {
                !it.relativeTo(destDir).invariantSeparatorsPath
                    .startsWith("app/morphe/extension/youtube/patches/fullscreen/")
            }
            .forEach { it.delete() }
    }
}
