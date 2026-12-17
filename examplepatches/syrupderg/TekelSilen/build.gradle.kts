import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

// Reseam asks for a JDK 17. This also accepts newer ones, and still builds for Java 17.
subprojects {
    afterEvaluate {
        extensions.findByType<JavaPluginExtension>()?.toolchain {
            languageVersion = JavaLanguageVersion.of(JavaVersion.current().majorVersion)
        }
        tasks.withType<JavaCompile>().configureEach { options.release = 17 }
        tasks.withType<KotlinCompile>().configureEach {
            compilerOptions {
                jvmTarget = JvmTarget.JVM_17
                freeCompilerArgs.add("-Xjdk-release=17")
            }
        }
    }
}
