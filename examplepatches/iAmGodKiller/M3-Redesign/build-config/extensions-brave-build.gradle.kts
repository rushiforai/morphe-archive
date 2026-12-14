import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.tasks.compile.JavaCompile

extension {
    name = "extensions/bravehidestatusbar.mpe"
}

dependencies {
    compileOnly(libs.morphe.extensions.library)
    compileOnly(libs.annotation)
}

configure<ApplicationExtension> {
    defaultConfig {
        minSdk = 28
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

tasks.withType<JavaCompile>().configureEach {
    doLast {
        // Keep only standalone Brave add-on extension classes in extensions/bravehidestatusbar.mpe
        val destDir = destinationDirectory.get().asFile
        destDir.walkTopDown()
            .filter { it.isFile && it.extension == "class" }
            .filter {
                !it.relativeTo(destDir).invariantSeparatorsPath
                    .startsWith("app/morphe/extension/brave/patches/hidestatusbar/")
            }
            .forEach { it.delete() }
    }
}
