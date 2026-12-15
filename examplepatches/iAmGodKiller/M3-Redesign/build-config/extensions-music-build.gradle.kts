import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.tasks.compile.JavaCompile

extension {
    name = "extensions/m3navigation.mpe"
}

dependencies {
    compileOnly("io.github.fastfilter.fastfilter_java:fastfilter:1.0.5")
    compileOnly(libs.morphe.extensions.library)
    compileOnly(project(":extensions:shared-youtube:library"))
    compileOnly(project(":extensions:shared-youtube:stub"))
    compileOnly(project(":extensions:shared:library"))
    compileOnly(project(":extensions:youtube:stub"))
    if (rootProject.findProject(":extensions:assistant:library") != null) {
        compileOnly(project(":extensions:assistant:library"))
    }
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
        // Keep only standalone add-on extension classes in extensions/m3navigation.mpe
        val destDir = destinationDirectory.get().asFile
        destDir.walkTopDown()
            .filter { it.isFile && it.extension == "class" }
            .filter {
                !it.relativeTo(destDir).invariantSeparatorsPath
                    .startsWith("app/morphe/extension/music/patches/miniplayer/")
            }
            .forEach { it.delete() }
    }
}
