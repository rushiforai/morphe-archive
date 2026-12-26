import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.EdECPrivateKeySpec
import java.security.spec.NamedParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import org.apache.tools.ant.filters.FixCrLfFilter
import org.gradle.jvm.tasks.Jar

group = "com.sysadmindoc.hushmessenger"

patches {
    about {
        name = "HushMessenger"
        description = "Messenger patches with exact-version compatibility checks."
        source = "https://github.com/SysAdminDoc/HushMessenger"
        author = "SysAdminDoc"
        contact = "https://github.com/SysAdminDoc/HushMessenger/issues"
        website = "https://github.com/SysAdminDoc/HushMessenger"
        license = "GPLv3"
    }
}

dependencies {
    testImplementation(kotlin("test-junit5"))
    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
}

// Shipped patch bytecode stays on the Morphe plugin's JVM 11 target, while test classpaths run on JDK 21 and use JUnit 6 (JVM 17+).
configurations.named("testCompileClasspath") {
    attributes.attribute(org.gradle.api.attributes.java.TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 17)
}
configurations.named("testRuntimeClasspath") {
    attributes.attribute(org.gradle.api.attributes.java.TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 17)
}
tasks.named<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>("compileTestKotlin") {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
}
tasks.named<JavaCompile>("compileTestJava") {
    sourceCompatibility = JavaVersion.VERSION_17.toString()
    targetCompatibility = JavaVersion.VERSION_17.toString()
}

// The local tools (patches/src/tools/kotlin: CompatTool and its report, CatalogTool, DexScanner, DexInspector) run on
// the patch classes' dependencies, so recording profiles, checking the catalog or reading a DEX never compiles the
// tests. The tools use the patches' internal finders, and the tests the tools' internals.
val tools = sourceSets.create("tools")
configurations.named(tools.implementationConfigurationName) { extendsFrom(configurations["implementation"]) }
configurations.named(tools.runtimeOnlyConfigurationName) { extendsFrom(configurations["runtimeOnly"]) }
kotlin.target.compilations.named("tools") { associateWith(kotlin.target.compilations.getByName("main")) }
kotlin.target.compilations.named("test") { associateWith(kotlin.target.compilations.getByName("tools")) }
dependencies {
    // JSON for local tooling and tests only. Patcher 2.7.0 stopped shipping kotlinx-serialization, so this is the one
    // copy; 1.13.0 is the newest release and the one patcher 2.6.0 brought, which the tests ran on until then.
    tools.implementationConfigurationName("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
    // CatalogTool writes each option's KType, which reads "kotlin.Int (Kotlin reflection is not available)" without
    // kotlin-reflect. Patcher 2.7.0 stopped bringing it, so the tools get it here and the bundle stays without it.
    // 2.4.21 is the Kotlin the software.morphe.patches settings plugin brings; move it with the plugin's kotlin-gradle-plugin.
    tools.runtimeOnlyConfigurationName("org.jetbrains.kotlin:kotlin-reflect:2.4.21")
}
// What CompatTool runs on, in Gradle and outside it (compatToolClasspath, release.ps1 -CompatClasspath).
val compatToolRuntime: FileCollection = tools.runtimeClasspath
// The association puts the patch classes into toolsRuntimeClasspath as files. CatalogTool, DexScanner and DexInspector
// run on the tool classes and their dependencies without them: the catalog's loader has to read the MPP, never loose
// patch classes.
val toolsDependencies: FileCollection = configurations[tools.runtimeClasspathConfigurationName]
    .filter { it !in sourceSets["main"].output }
val catalogToolRuntime: FileCollection = tools.output + toolsDependencies

val nativeFixtureRoot = providers.environmentVariable("HUSH_NATIVE_FIXTURES").getOrElse("")
val requireNativeFixtures = tasks.register("requireNativeFixtures") {
    group = "verification"
    description = "Require private stock inputs for the complete compatibility gate."
    doLast {
        require(nativeFixtureRoot.isNotBlank() && file(nativeFixtureRoot).isDirectory) {
            "Set HUSH_NATIVE_FIXTURES to the exact stock APK directory before running :patches:check or :patches:nativeTest. Use :patches:test for unit-only work."
        }
    }
}

tasks.test {
    useJUnitPlatform {
        excludeTags("native")
    }
    maxHeapSize = "1536m"
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceIn(2, 4)
    inputs.dir(rootProject.file("scripts/profiles")).withPropertyName("stockProfiles")
    inputs.files(rootProject.files("README.md", "patches-bundle.json")).withPropertyName("compatibilitySources")
    // CompatToolTest checks the classpath compatToolClasspath prints, which release.ps1 runs CompatTool on.
    jvmArgumentProviders.add(object : CommandLineArgumentProvider {
        @get:Classpath val compatTool = compatToolRuntime
        override fun asArguments() = listOf("-Dhush.compatToolClasspath=${compatTool.asPath}")
    })
}

val nativeTest = tasks.register<Test>("nativeTest") {
    group = "verification"
    description = "Run stock APK native replay tests using HUSH_NATIVE_FIXTURES."
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform {
        includeTags("native")
    }
    // Native replay caches parsed stock DEXes across tests and runs full Patcher replays in WholePatchTest. Each fork walks
    // the six profile builds once and keeps them with their walks (StockFixtureCache, about 1.2 GB); their soft references
    // are cleared only when the heap runs short, not after about a second per free MB, which would lose them between tests.
    maxHeapSize = "2g"
    maxParallelForks = 2
    jvmArgs("-XX:ActiveProcessorCount=2", "-XX:SoftRefLRUPolicyMSPerMB=100000")
    dependsOn(requireNativeFixtures)
    mustRunAfter(tasks.test)
    inputs.property("nativeFixtureRoot", nativeFixtureRoot)
    if (nativeFixtureRoot.isNotBlank()) inputs.files(fileTree(nativeFixtureRoot) { include("*.apk") })
        .withPropertyName("nativeApks").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.dir(rootProject.file("scripts/profiles")).withPropertyName("stockProfiles")
}

tasks.named<Jar>("jar") {
    manifest.attributes["Timestamp"] = providers.gradleProperty("bundleTimestampMillis").get()
    from(listOf(rootProject.file("LICENSE"), rootProject.file("NOTICE"))) {
        into("META-INF")
        // Git writes LF or CRLF depending on the checkout; the bundle bytes must not.
        filter(mapOf("eol" to FixCrLfFilter.CrLf.newInstance("lf")), FixCrLfFilter::class.java)
    }
}

// The bundle's new bytes go to a file beside it that's then moved over it in one step, so a build stopped mid-write
// never leaves half an .mpp where the catalog check, a release or Manager would read it.
fun replaceBundle(bundle: File, bytes: ByteArray) {
    val temp = File.createTempFile("${bundle.name}.", ".tmp", bundle.parentFile)
    try {
        temp.writeBytes(bytes)
        Files.move(temp.toPath(), bundle.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    } finally {
        temp.delete()
    }
}

// MorpheSig1, the bundle signature morphe-patcher 2.1 checks and Morphe Manager 2.3 pins per source:
// Ed25519 over "MorpheSig1" and the SHA-256 of the archive with an empty comment, stored in the zip
// comment as "MorpheSig1 <public key> <signature>". scripts/bundle_signature.py checks it the same
// way. MORPHE_SIGNING_KEY is the Base64 private key, as the Morphe patches plugin 2.1 reads it, and
// release.ps1 sets it. Without it the bundle stays unsigned, which only a release refuses. The
// plugin signs the archive from the same variable (or a morphe-signing.key file) inside its own
// action; the doLast below strips whatever comment that left and signs again, so the result only
// ever carries this key's signature.
fun signBundle(bundle: File, privateKey: String?, publicKey: String) {
    val bytes = bundle.readBytes()
    // The end of central directory record is the last one whose comment reaches the end.
    fun length(at: Int) = (bytes[at].toInt() and 0xFF) or ((bytes[at + 1].toInt() and 0xFF) shl 8)
    val end = (bytes.size - 22 downTo maxOf(0, bytes.size - 22 - 0xFFFF)).firstOrNull {
        bytes[it] == 0x50.toByte() && bytes[it + 1] == 0x4b.toByte() && bytes[it + 2] == 5.toByte() &&
            bytes[it + 3] == 6.toByte() && length(it + 20) == bytes.size - it - 22
    } ?: throw GradleException("$bundle is not a zip archive")
    // A rerun of buildAndroid rewrites the archive, so an earlier signature no longer applies.
    val unsigned = bytes.copyOf(end + 22).also { it[end + 20] = 0; it[end + 21] = 0 }
    if (privateKey.isNullOrBlank()) {
        if (unsigned.size != bytes.size) replaceBundle(bundle, unsigned)
        return
    }
    val message = "MorpheSig1".toByteArray(Charsets.US_ASCII) + MessageDigest.getInstance("SHA-256").digest(unsigned)
    val keys = KeyFactory.getInstance("Ed25519")
    val signature = Signature.getInstance("Ed25519").run {
        initSign(keys.generatePrivate(EdECPrivateKeySpec(NamedParameterSpec.ED25519, Base64.getDecoder().decode(privateKey.trim()))))
        update(message)
        sign()
    }
    // A raw Ed25519 public key behind its fixed X.509 prefix.
    val x509 = byteArrayOf(0x30, 0x2a, 0x30, 0x05, 0x06, 0x03, 0x2b, 0x65, 0x70, 0x03, 0x21, 0x00) +
        Base64.getDecoder().decode(publicKey)
    val matches = Signature.getInstance("Ed25519").run {
        initVerify(keys.generatePublic(X509EncodedKeySpec(x509)))
        update(message)
        verify(signature)
    }
    if (!matches) throw GradleException("MORPHE_SIGNING_KEY is not the key morphe-signing.pub publishes")
    val comment = "MorpheSig1 $publicKey ${Base64.getEncoder().encodeToString(signature)}".toByteArray(Charsets.US_ASCII)
    unsigned[end + 20] = (comment.size and 0xFF).toByte()
    unsigned[end + 21] = (comment.size shr 8).toByte()
    replaceBundle(bundle, unsigned + comment)
}

// The Morphe patches plugin 2.2.0 adds META-INF/morphe/patch-classes to the finished jar stamped with the clock, after
// Gradle wrote every other entry at its one fixed time, so two builds of one commit came out different and a release's
// rebuild no longer matched the checksum README.md pins. Every entry gets the manifest entry's time again. The entries
// are written out anew, since the zip API can't copy compressed bytes across; nothing here reads a clock, so two runs
// give the same bytes.
fun pinEntryTimes(bundle: File) {
    val entries = ZipFile(bundle).use { zip ->
        zip.entries().toList().map { it to zip.getInputStream(it).use { input -> input.readBytes() } }
    }
    val stamp = entries.firstOrNull { it.first.name == "META-INF/MANIFEST.MF" }?.first?.time
        ?: throw GradleException("$bundle has no META-INF/MANIFEST.MF")
    val rebuilt = ByteArrayOutputStream()
    ZipOutputStream(rebuilt).use { out ->
        for ((old, bytes) in entries) {
            val entry = ZipEntry(old.name)
            entry.time = stamp
            entry.method = old.method
            if (old.method == ZipEntry.STORED) {
                entry.size = bytes.size.toLong()
                entry.compressedSize = bytes.size.toLong()
                entry.crc = CRC32().apply { update(bytes) }.value
            }
            out.putNextEntry(entry)
            out.write(bytes)
            out.closeEntry()
        }
    }
    replaceBundle(bundle, rebuilt.toByteArray())
}

tasks.named("buildAndroid") {
    mustRunAfter(tasks.test, nativeTest)
    val bundle = tasks.named<Jar>("jar").flatMap { it.archiveFile }
    val privateKey = providers.environmentVariable("MORPHE_SIGNING_KEY")
    val publicKey = rootProject.file("morphe-signing.pub")
    // Whether a signing key is set and the public key it has to match both change the bundle's bytes, so both are
    // inputs. The private key never is: only whether it's there.
    inputs.property("signingKeySet", privateKey.map { it.isNotBlank() }.orElse(false))
    inputs.file(publicKey).withPropertyName("signingPublicKey").withPathSensitivity(PathSensitivity.NONE)
    // After the plugin's own action, which writes classes.dex into the archive.
    doLast {
        pinEntryTimes(bundle.get().asFile)
        signBundle(bundle.get().asFile, privateKey.orNull, publicKey.readText().trim())
    }
}

dependencyLocking {
    lockAllConfigurations()
}

// The patcher and the Android build tools ask for Bouncy Castle 1.77 and 1.80.2 in this graph.
// See gradle/libs.versions.toml for the advisories and why the pinned release.
val safeBouncyCastleVersion = libs.versions.bouncycastle.get()
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.bouncycastle") useVersion(safeBouncyCastleVersion)
    }
}

for ((taskName, mode) in mapOf("generatePatchCatalog" to "generate", "checkPatchCatalog" to "check")) {
    tasks.register<JavaExec>(taskName) {
        group = "verification"
        description = "$mode the public catalog against the built Android patch bundle."
        dependsOn("buildAndroid", "toolsClasses")
        // Exclude main output: the loader must read the MPP, never stale loose classes.
        classpath = catalogToolRuntime
        mainClass.set("app.hushmessenger.tools.CatalogTool")
        // The bundle's path is read when the task runs, so configuring it doesn't create the jar task.
        val bundle = tasks.named<Jar>("jar").flatMap { it.archiveFile }
        val root = rootDir.absolutePath
        argumentProviders.add(CommandLineArgumentProvider { listOf(mode, bundle.get().asFile.absolutePath, root) })
    }
}

tasks.check { dependsOn("checkPatchCatalog", requireNativeFixtures, nativeTest) }

for (taskName in listOf("checkFrozenPatchCatalog", "checkRebuiltApk")) tasks.register<JavaExec>(taskName) {
    group = "verification"
    description = "Check a frozen bundle without running any bundle producer."
    // Plain paths, never the file collections themselves: Kotlin's tools compilation graph also depends on jar, and the
    // required preceding test run supplies these classes, so validation must never rebuild them. Providers keep the
    // paths and the resolved classpath from being worked out until the task is about to run.
    val toolClassDirs = tools.output.classesDirs
    val toolRuntime = toolsDependencies
    val toolClasses = providers.provider { toolClassDirs.files }
    val toolSource = file("src/tools/kotlin/app/hushmessenger/tools/CatalogTool.kt")
    mustRunAfter("compileToolsKotlin")
    classpath = files(providers.provider { toolClassDirs.files + toolRuntime.files })
    doFirst {
        val compiled = toolClasses.get().map { it.resolve("app/hushmessenger/tools/CatalogTool.class") }.firstOrNull { it.isFile }
        require(compiled != null && compiled.lastModified() >= toolSource.lastModified()) {
            "Run :patches:test before validating a frozen bundle. The catalog tool is missing or stale."
        }
    }
    mainClass.set("app.hushmessenger.tools.CatalogTool")
    maxHeapSize = "1024m"
    jvmArgs("-XX:ActiveProcessorCount=2")
    if (taskName == "checkRebuiltApk") {
        description = "Parse a rebuilt APK without running any bundle producer."
        args("apk", providers.gradleProperty("validationApk").getOrElse(""),
            providers.gradleProperty("validationAapt2").getOrElse(""))
    } else {
        args("check", providers.gradleProperty("validationBundle").getOrElse(""), rootDir.absolutePath,
            providers.gradleProperty("validationEvidence").getOrElse(""))
    }
}

tasks.register<JavaExec>("scanDex") {
    group = "verification"
    description = "Scan a stock Messenger APK for hookable method anchors."
    dependsOn("toolsClasses")
    classpath = catalogToolRuntime
    mainClass.set("app.hushmessenger.tools.DexScanner")
    val apkPath = providers.gradleProperty("apkPath").orNull
    val feature = providers.gradleProperty("feature").orNull ?: "all"
    args(listOfNotNull(apkPath, feature))
}

tasks.register<JavaExec>("inspectDex") {
    group = "verification"
    description = "Deep-inspect specific classes/methods in a stock Messenger APK."
    dependsOn("toolsClasses")
    classpath = catalogToolRuntime
    mainClass.set("app.hushmessenger.tools.DexInspector")
    val apkPath = providers.gradleProperty("apkPath").orNull
    val target = providers.gradleProperty("target").orNull ?: "all"
    args(listOfNotNull(apkPath, target))
}

// CompatTool writes scripts/profiles and ControlProfiles.kt's profiles from the stock APKs through the patches' own finders
// and validateHook (patches/src/tools/kotlin/app/hushmessenger/tools/CompatTool.kt). -PapkDir names the stock APK folder
// and defaults to HUSH_NATIVE_FIXTURES.
//   recordControl -Pcontrols=<key>[,<key>...]   writes the controls' hooks into every record and profile
//   recordProfiles -Pout=<dir> [-Pcodes=<code>,...]   writes every record and ControlProfiles.kt again into <dir>, then
//                                               compares them with the committed ones (exit 1 when they differ)
//   profileKotlin -Precord=<record.txt>        prints the Kotlin a recorded build needs
//   compatReport -Papk=<apk> [-Psave=<profiles dir> -Pdesktop=<desktop.jar> -Pbundle=<bundle.mpp>]
//                                               checks every patch against one APK, with the 1 GB heap releases use
// compatToolClasspath prints the classpath that runs CompatTool outside Gradle (release.ps1 -CompatClasspath).
for (taskName in listOf("recordControl", "recordProfiles", "profileKotlin", "compatReport")) tasks.register<JavaExec>(taskName) {
    group = "verification"
    description = if (taskName == "compatReport") "Check every patch against one stock APK with the patches' own checks."
        else "Write build records and control profiles from stock APKs with the patches' own finders."
    classpath = compatToolRuntime
    mainClass.set("app.hushmessenger.tools.CompatTool")
    maxHeapSize = if (taskName == "compatReport") "1024m" else "2g"
    jvmArgs("-XX:ActiveProcessorCount=2", "-Dfile.encoding=UTF-8")
    workingDir(rootDir)
    val root = rootDir.absolutePath
    val apkDir = providers.gradleProperty("apkDir").orElse(providers.environmentVariable("HUSH_NATIVE_FIXTURES")).getOrElse("")
    args(when (taskName) {
        "recordControl" -> listOf("record-control", providers.gradleProperty("controls").getOrElse(""), apkDir, root)
        "recordProfiles" -> listOf("record", apkDir, providers.gradleProperty("out").getOrElse(""), root) +
            providers.gradleProperty("codes").getOrElse("").split(',').filter { it.isNotBlank() }
        "profileKotlin" -> listOf("kotlin", providers.gradleProperty("record").getOrElse(""), root)
        else -> listOf("report", providers.gradleProperty("apk").getOrElse(""), root) +
            listOf("save", "desktop", "bundle").mapNotNull { providers.gradleProperty(it).orNull }
                .let { if (it.isEmpty()) it else listOf("--save") + it }
    })
}

tasks.register("compatToolClasspath") {
    group = "help"
    description = "Print the classpath that runs app.hushmessenger.tools.CompatTool outside Gradle."
    dependsOn("toolsClasses")
    val classpath = compatToolRuntime
    doLast { println(classpath.asPath) }
}

tasks.register<JavaExec>("benchmarkWifiIdentity") {
    group = "verification"
    description = "Compare Wi-Fi finder time, allocation and heap peaks on one exact stock APK."
    dependsOn("testClasses")
    classpath = sourceSets["test"].output + sourceSets["main"].output + configurations["testRuntimeClasspath"]
    mainClass.set("app.hushmessenger.patches.controls.WifiIdentityBenchmark")
    maxHeapSize = "2g"
    jvmArgs("-XX:ActiveProcessorCount=2")
    args(providers.gradleProperty("apkPath").getOrElse(""))
    workingDir(projectDir)
}

tasks.register<Exec>("verifyReleaseMetadata") {
    group = "verification"
    description = "Check the bundle hash and all public release versions before publication."
    dependsOn("checkPatchCatalog")
    workingDir(rootDir)
    commandLine("python", "scripts/check_release.py")
}
