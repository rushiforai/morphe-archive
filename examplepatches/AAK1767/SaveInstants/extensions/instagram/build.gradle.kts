/**
 * Writes NOTICE into a Java constant, so the in-app Licenses row shows exactly the file the
 * repository ships. Morphe's GPL section 7 notice has to reach the person using the app, and a
 * hand-kept copy would drift from NOTICE the first time either changed.
 */
abstract class GenerateLicenseNotice : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val notice: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val text = notice.get().asFile.readText(Charsets.UTF_8).replace("\r\n", "\n")
        val literal = buildString {
            for (ch in text) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    else -> if (ch.code < 0x20 || ch.code > 0x7e) append("\\u%04x".format(ch.code)) else append(ch)
                }
            }
        }
        val directory = outputDir.get().asFile.resolve("app/saveinstants/extension")
        directory.mkdirs()
        directory.resolve("LicenseNotice.java").writeText(
            "package app.saveinstants.extension;\n\n" +
                "/** Generated from NOTICE by :extensions:instagram:generateLicenseNotice. Do not edit. */\n" +
                "public final class LicenseNotice {\n" +
                "    public static final String TEXT = \"$literal\";\n\n" +
                "    private LicenseNotice() {\n    }\n}\n",
            Charsets.UTF_8,
        )
    }
}

val generateLicenseNotice = tasks.register<GenerateLicenseNotice>("generateLicenseNotice") {
    notice.set(rootProject.layout.projectDirectory.file("NOTICE"))
    outputDir.set(layout.buildDirectory.dir("generated/source/licenseNotice"))
}

extensions.getByType<com.android.build.api.variant.ApplicationAndroidComponentsExtension>().onVariants { variant ->
    variant.sources.java?.addGeneratedSourceDirectory(generateLicenseNotice, GenerateLicenseNotice::outputDir)
}

dependencies {
    compileOnly(libs.annotation)
    compileOnly(libs.kotlin.stdlib)
    testImplementation("junit:junit:4.13.2")
}

extension {
    name = "extensions/instagram.mpe"
}

android {
    namespace = "app.saveinstants.extension"

    defaultConfig {
        // Instagram's arm64 builds declare minSdk 28, and the patch raises the others' 26 to it,
        // so nothing below it can run this code.
        minSdk = 28
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // The payload runs inside Instagram. javac compiles against a modern JDK, so a call above
    // Instagram's floor is green all the way to a phone, where it throws. NewApi reads the
    // SDK_INT guards; ObsoleteSdkInt catches a guard at or below the floor.
    lint {
        checkOnly += "NewApi"
        error += "NewApi"
        checkOnly += "ObsoleteSdkInt"
        error += "ObsoleteSdkInt"
        abortOnError = true
    }
}