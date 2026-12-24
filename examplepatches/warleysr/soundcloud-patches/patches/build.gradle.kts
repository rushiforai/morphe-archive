import org.jetbrains.kotlin.gradle.dsl.JvmTarget

group = "io.github.warleysr"

patches {
    about {
        name = "SoundCloud Morphe Patches"
        description = "Custom Morphe patches for SoundCloud (YouTube-style double-tap to seek)."
        source = "git@github.com:warleysr/soundcloud-patches.git"
        author = "warleysr"
        contact = "https://github.com/warleysr/soundcloud-patches"
        website = "https://github.com/warleysr/soundcloud-patches"
        license = "GNU General Public License v3.0"
    }
}

configurations.compileClasspath {
    attributes {
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.guava)
    implementation(libs.morphe.patches.library)

    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.core)
    testRuntimeOnly(libs.junit.jupiter.engine)
}

tasks {
    test {
        useJUnitPlatform()
        maxHeapSize = "3g"
    }
}
