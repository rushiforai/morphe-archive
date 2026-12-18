import neptune.AndroidJar
import neptune.D8
import neptune.HostLinkageCheck
import neptune.MPE_USAGE
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

// An extension: Kotlin that runs inside Discord's own process, compiled against android.jar and dexed into
// build/mpe/<name>.mpe, which :patches puts in the bundle's extensions/ folder.
plugins {
    id("neptune.kotlin")
}

val catalog = versionCatalogs.named("libs")
val artifactType = Attribute.of("artifactType", String::class.java)

val androidPlatform = configurations.create("androidPlatform") { isCanBeConsumed = false }
configurations.create("r8") { isCanBeConsumed = false; isTransitive = false }
val androidJar = androidPlatform.incoming.artifactView {
    attributes { attribute(artifactType, "android-jar") }
}.files

dependencies {
    registerTransform(AndroidJar::class) {
        from.attribute(artifactType, "zip")
        to.attribute(artifactType, "android-jar")
    }
    addProvider<MinimalExternalModuleDependency, ExternalModuleDependency>(
        "androidPlatform", catalog.findLibrary("android-platform").get()) { artifact { type = "zip"; extension = "zip" } }
    add("r8", catalog.findLibrary("r8").get())
    "compileOnly"(androidJar)
    "compileOnly"(catalog.findLibrary("morphe-api").get())
    "compileOnly"(project(":stubs"))
}

kotlin {
    compilerOptions {
        languageVersion = KotlinVersion.KOTLIN_2_1
        apiVersion = KotlinVersion.KOTLIN_2_1
        freeCompilerArgs.add("-Xsuppress-version-warnings")
    }
}

val hostLinkage = tasks.register<HostLinkageCheck>("hostLinkage") {
    description = "Fails on calls into Kotlin stdlib classes that Discord's R8 renamed away."
    group = "verification"
    classes.from(sourceSets.main.map { it.output.classesDirs })
    stamp = layout.buildDirectory.file("host-linkage.ok")
}
tasks.named("check") { dependsOn(hostLinkage) }

val dex = tasks.register<D8>("dex") {
    description = "Dexes the extension into one classes.dex."
    dependsOn(hostLinkage)
    this.r8.from(configurations.named("r8"))
    program.from(tasks.named("jar"))
    library.from(androidJar)
    classpathJars.from(configurations.named("compileClasspath").map { classpath -> classpath.filter { it !in androidJar.files } })
    singleDex = true
    outputDir = layout.buildDirectory.dir("dex")
}

val extensionName = project.name
val mpe = tasks.register<Copy>("mpe") {
    from(dex) { rename { "$extensionName.mpe" } }
    into(layout.buildDirectory.dir("mpe"))
}

configurations.consumable("mpeElements") {
    attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(MPE_USAGE)) }
    outgoing.artifact(layout.buildDirectory.file("mpe/$extensionName.mpe")) { builtBy(mpe) }
}
