import java.io.ByteArrayOutputStream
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

// The bundle a release publishes: when it says it was built, its signature, its checksum and the
// check of the finished file. Applied by patches/build.gradle.kts before sbom.gradle.kts, which
// reads the moment set here.

/** SOURCE_DATE_EPOCH, when the environment sets one. It wins over everything below. */
val sourceDateEpochFromEnvironment: Long? =
    providers.environmentVariable("SOURCE_DATE_EPOCH").orNull?.trim()?.toLongOrNull()

/**
 * What `git status --porcelain` says the working tree holds that HEAD doesn't, read once as the
 * build starts: a line for each change, none for a clean tree, and null when git couldn't say (no
 * git, no repository). Untracked files count, since a new source compiles in whether or not it's
 * committed; ignored ones don't. No optional locks, so reading the tree never refreshes the index
 * under a git command running in the same checkout.
 */
val uncommittedChanges: List<String>? = try {
    providers.exec {
        commandLine("git", "--no-optional-locks", "status", "--porcelain")
        workingDir = rootProject.projectDir
    }.standardOutput.asText.get().lines().filter { it.isNotBlank() }
} catch (_: Exception) {
    null
}

/**
 * The moment the bundle says it was built.
 *
 * Two builds of one commit used to differ in exactly one field, the manifest's Timestamp, so a
 * third party could rebuild the bundle and never match the published hash: a checksum then
 * attests to one file rather than to the source it came from. This pins the field to
 * SOURCE_DATE_EPOCH when the environment sets one, otherwise to the commit being built,
 * otherwise to zero. Anything read from the clock would put the difference straight back.
 *
 * A tree with uncommitted changes isn't the commit, so it gets zero as well. Stamped with HEAD's
 * time whatever the tree held, a bundle built while someone else had uncommitted edits in a shared
 * checkout read as a clean build of HEAD, and once the edits were gone nothing could tell. The
 * release receipt holds the stamp to the commit it names, so it refuses that bundle now. Only the
 * tree as the build starts is seen here: scripts/build-release-receipt.ps1 also refuses a bundle
 * older than any of its sources, which is the trace an edit made and put back later leaves.
 */
val sourceDateEpoch: Long = run {
    sourceDateEpochFromEnvironment?.let { return@run it }
    // Only a tree git calls clean is the commit its time would name.
    if (uncommittedChanges?.isEmpty() != true) return@run 0L
    try {
        providers.exec {
            commandLine("git", "log", "-1", "--format=%ct")
            workingDir = rootProject.projectDir
            isIgnoreExitValue = true
        }.standardOutput.asText.orNull?.trim()?.toLongOrNull() ?: 0L
    } catch (_: Exception) {
        // No git, or no repository. Zero is stable, which is the only property that matters.
        0L
    }
}

/**
 * MorpheSig1, the bundle signature morphe-patcher 2.1 checks and Morphe Manager 2.3 pins per
 * source: Ed25519 over "MorpheSig1" and the SHA-256 of the archive with an empty comment, stored
 * in the zip comment as "MorpheSig1 <public key> <signature>" (PatchBundleSignature.sign writes
 * the same bytes). MORPHE_SIGNING_KEY is the Base64 raw private key; scripts/release/release.ps1
 * loads it from HUSHTUMBLR_BUNDLE_SIGNING_KEY. Without it the bundle stays unsigned. Ed25519 is
 * deterministic, so the same bundle always gets the same signature. Returns whether it signed.
 */
fun signBundle(bundle: File, privateKey: String?, publicKey: String): Boolean {
    val bytes = bundle.readBytes()
    fun length(at: Int) = (bytes[at].toInt() and 0xFF) or ((bytes[at + 1].toInt() and 0xFF) shl 8)
    // The end of central directory record is the last one whose comment reaches the end.
    val end = (bytes.size - 22 downTo maxOf(0, bytes.size - 22 - 0xFFFF)).firstOrNull {
        bytes[it] == 0x50.toByte() && bytes[it + 1] == 0x4b.toByte() && bytes[it + 2] == 5.toByte() &&
            bytes[it + 3] == 6.toByte() && length(it + 20) == bytes.size - it - 22
    } ?: throw GradleException("$bundle is not a zip archive")
    val unsigned = bytes.copyOf(end + 22).also { it[end + 20] = 0; it[end + 21] = 0 }
    if (privateKey.isNullOrBlank()) {
        if (unsigned.size != bytes.size) bundle.writeBytes(unsigned)
        return false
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
    bundle.writeBytes(unsigned + comment)
    return true
}

/**
 * Rewrites the bundle with the timestamp pinned, leaving everything else as it was.
 *
 * <p>Every entry is written again rather than copied compressed, because the zip API offers no
 * way to move compressed bytes across without decoding them. That makes the output differ from
 * what the plugin first wrote, which does not matter: what matters is that two runs of this
 * produce the same bytes, and they do, because nothing here reads a clock.
 *
 * <p>Every entry also gets the manifest entry's time. Gradle writes all of the jar's entries at
 * one fixed time, but the patches plugin (2.2.0 and later) adds META-INF/morphe/patch-classes to
 * the finished jar stamped with the clock, which kept the build time in the bundle and gave two
 * builds of one commit different hashes.
 */
fun pinBundleTimestamp(bundle: File, epochSeconds: Long) {
    val stampMillis = epochSeconds * 1000L
    val names = mutableListOf<String>()
    val contents = mutableMapOf<String, ByteArray>()
    val times = mutableMapOf<String, Long>()
    val methods = mutableMapOf<String, Int>()

    ZipFile(bundle).use { zip ->
        for (entry in zip.entries()) {
            val bytes = zip.getInputStream(entry).use { it.readBytes() }
            names += entry.name
            contents[entry.name] = bytes
            times[entry.name] = entry.time
            methods[entry.name] = entry.method
        }
    }

    val manifestName = "META-INF/MANIFEST.MF"
    val manifest = contents[manifestName]
        ?: throw GradleException("The bundle has no $manifestName: $bundle")
    val pinned = String(manifest, Charsets.UTF_8)
        .replace(Regex("(?m)^Timestamp: [0-9]+"), "Timestamp: $stampMillis")
    if (!pinned.contains("Timestamp: $stampMillis")) {
        throw GradleException("The bundle manifest has no Timestamp line to pin: $bundle")
    }
    contents[manifestName] = pinned.toByteArray(Charsets.UTF_8)
    val entryTime = times.getValue(manifestName)

    val rebuilt = ByteArrayOutputStream()
    ZipOutputStream(rebuilt).use { out ->
        for (name in names) {
            val bytes = contents.getValue(name)
            val entry = ZipEntry(name)
            entry.time = entryTime
            entry.method = methods.getValue(name)
            if (entry.method == ZipEntry.STORED) {
                entry.size = bytes.size.toLong()
                entry.crc = CRC32().apply { update(bytes) }.value
            }
            out.putNextEntry(entry)
            out.write(bytes)
            out.closeEntry()
        }
    }
    bundle.writeBytes(rebuilt.toByteArray())
}

// sbom.gradle.kts dates the SBOM with the same moment.
extra["sourceDateEpoch"] = sourceDateEpoch

// The bundle a release publishes lives in build/release, not build/libs. The plugin's
// buildAndroid merges the DEX payload into the jar task's own output in place, so any later
// task that reruns jar (test does) put the plain jar back over the finished bundle under the
// same name: v0.43.0 shipped with no classes.dex that way, and on 2026-09-21 the pre-push
// test run did it again between the build and the index push. Nothing but buildAndroid
// writes build/release. scripts/common.ps1 names the same path for every release script.
val releaseBundleName = "patches-${project.version}.mpp"
val verifyBundle = tasks.register<JavaExec>("verifyBundle") {
    group = "verification"
    description = "Check the Android bundle and its published patch list without rebuilding it"
    dependsOn("classes")
    classpath = project.extensions.getByType(SourceSetContainer::class.java)["main"].runtimeClasspath
    mainClass.set("app.morphe.util.BundleVerifier")
    args(
        providers.gradleProperty("patchBundle").getOrElse(
            layout.buildDirectory.file("release/$releaseBundleName").get().asFile.absolutePath
        ),
        rootProject.file("patches-list.json").absolutePath,
        project.version.toString(),
        layout.buildDirectory.file("release/bundle.sha256").get().asFile.absolutePath
    )
}

tasks.named("buildAndroid") {
    // Resolved at configuration time. Reaching for project inside doLast is what the
    // configuration cache refuses, and Gradle 10 turns that refusal into an error.
    val bundleFile = layout.buildDirectory.file("libs/$releaseBundleName")
    val releaseDirectory = layout.buildDirectory.dir("release")
    val pinnedEpoch = sourceDateEpoch
    // Why the stamp is zero, when the tree is the reason, said where the stamp is written: the
    // release receipt refuses such a bundle, and only this build saw the tree it came from.
    val unheldChanges = if (sourceDateEpochFromEnvironment == null) uncommittedChanges else emptyList()
    val signingKey = providers.environmentVariable("MORPHE_SIGNING_KEY")
    val publicKeyFile = rootProject.layout.projectDirectory.file("morphe-signing.pub")
    // Whether the bundle is signed changes the output, but the key itself is never an input.
    inputs.property("bundleSigned", signingKey.map { it.isNotBlank() }.orElse(false))
    doLast {
        // Emptied first, so the directory never holds a bundle of another version or a
        // checksum of another build: the release scripts take the one file they find.
        val directory = releaseDirectory.get().asFile
        directory.mkdirs()
        directory.listFiles()?.filter { it.isFile }?.forEach { stale ->
            if (!stale.delete()) throw GradleException("Could not clear the old release file $stale")
        }
        val releaseBundle = directory.resolve(releaseBundleName)
        bundleFile.get().asFile.copyTo(releaseBundle)
        // Before the checksum, so what is recorded is what a rebuild will produce.
        pinBundleTimestamp(releaseBundle, pinnedEpoch)
        if (unheldChanges == null) {
            logger.warn("git couldn't say whether the working tree matches HEAD, so $releaseBundleName is " +
                "stamped 0 rather than a commit's time, and no release receipt will take it.")
        } else if (unheldChanges.isNotEmpty()) {
            val shown = unheldChanges.take(5).joinToString("; ") { it.trim() } +
                (if (unheldChanges.size > 5) "; and ${unheldChanges.size - 5} more" else "")
            logger.warn("The working tree had uncommitted changes as the build started ($shown), so " +
                "$releaseBundleName is stamped 0 rather than HEAD's commit time, and no release receipt " +
                "will take it. Commit or stash them and build again to release it.")
        }
        // Signed before the checksum too: the bundle a release publishes is the signed file.
        if (!signBundle(releaseBundle, signingKey.orNull, publicKeyFile.asFile.readText().trim())) {
            logger.lifecycle("MORPHE_SIGNING_KEY isn't set, so $releaseBundleName is unsigned. A release " +
                "signs it; Morphe Manager pins the first key a source signs with.")
        }
        // Record only at the producer boundary. Standalone verification must not
        // bless a modified bundle by generating its own expected checksum.
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(releaseBundle.readBytes())
            .joinToString("") { "%02x".format(it) }
        directory.resolve("bundle.sha256").writeText(digest)
    }
    finalizedBy(verifyBundle)
}
