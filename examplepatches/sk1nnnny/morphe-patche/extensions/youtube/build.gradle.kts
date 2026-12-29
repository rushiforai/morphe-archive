import com.android.build.api.dsl.ApplicationExtension

// Compile against base morphe-patches' extension classes; nothing here is shipped.
// Precompile base before yavot: `:extensions:youtube:compileReleaseJavaWithJavac`.
val baseExtDir = rootProject.file("../morphe-patches/extensions")
val baseClassesStaging = layout.buildDirectory.dir("base-classes-staging")

// AGP rejects raw classes.jar via compileOnly(files()), so we unpack lib jars +
// copy app-module class dirs into one staging tree.
val stageBaseClasses = tasks.register<Sync>("stageBaseClasses") {
    description = "Stages base morphe-patches' compiled extension classes into a single dir for compileOnly."
    group = "build"
    val libJars = fileTree(baseExtDir) {
        include("**/build/intermediates/compile_library_classes_jar/release/**/*.jar")
        include("**/build/intermediates/aar_main_jar/release/**/*.jar")
        include("**/build/intermediates/**/bundleLibCompileToJarRelease/**/*.jar")
    }
    libJars.forEach { from(zipTree(it)) }
    listOf(
        "youtube/build/intermediates/javac/release/compileReleaseJavaWithJavac/classes",
        "youtube/build/intermediates/built_in_kotlinc/release/compileReleaseKotlin/classes"
    ).forEach {
        val dir = file("$baseExtDir/$it")
        if (dir.exists()) from(dir)
    }
    into(baseClassesStaging)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

val compileLithoStubs by tasks.registering(JavaCompile::class) {
    source = fileTree("litho-stub")
    classpath = files(androidComponents.sdkComponents.bootClasspath)
    destinationDirectory.set(layout.buildDirectory.dir("litho-stub-classes"))
    sourceCompatibility = JavaVersion.VERSION_17.toString()
    targetCompatibility = JavaVersion.VERSION_17.toString()
}

dependencies {
    testImplementation(libs.junit)

    compileOnly(libs.annotation)
    compileOnly(libs.morphe.extensions.library)

    // Used by the audio downloader and proto element hooks.
    // Provided by the Morphe Patches extension at runtime, so it is never shipped here.
    compileOnly(libs.protobuf.javalite)
}

// AGP's variant-aware compileClasspath drops raw file deps; inject staged classes into compile tasks directly.
val baseClassesFiles = files(baseClassesStaging).builtBy(stageBaseClasses)
val lithoStubClassesFiles = files(compileLithoStubs.map { it.destinationDirectory }).builtBy(compileLithoStubs)
afterEvaluate {
    tasks.matching { it.name.startsWith("compile") && it.name.endsWith("JavaWithJavac") }.configureEach {
        val jc = this as JavaCompile
        jc.classpath = (jc.classpath ?: files()) + baseClassesFiles + lithoStubClassesFiles
    }
}

configure<ApplicationExtension> {
    defaultConfig {
        minSdk = 26
    }
}
