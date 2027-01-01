import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters
import org.bouncycastle.crypto.signers.Ed25519Signer
import org.gradle.api.GradleException
import org.gradle.jvm.tasks.Jar
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("org.bouncycastle:bcprov-jdk18on:1.77")
    }
}

group = "app.mcpengu"

patches {
    about {
        name = "MCPEngu Patches"
        description = "Patches for apps I like"
        source = "https://github.com/MCPEngu/morphe-patches"
        author = "MCPEngu"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

private val SIGNING_PRIVATE_KEY_FILE = "morphe-signing.key"
private val SIGNING_PUBLIC_KEY_FILE = "morphe-signing.pub"
private val SIGNING_PRIVATE_KEY_ENVIRONMENT_VARIABLE = "MORPHE_SIGNING_KEY"
private val SIGNING_MAGIC = "MorpheSig1"
private val EOCD_SIGNATURE = 0x06054b50
private val EOCD_SIZE = 22

private val signingEncoder = Base64.getEncoder()
private val signingDecoder = Base64.getDecoder()

private fun generateSigningKeyPair(directory: File) {
    val privateKeyFile = directory.resolve(SIGNING_PRIVATE_KEY_FILE)
    val publicKeyFile = directory.resolve(SIGNING_PUBLIC_KEY_FILE)
    if (privateKeyFile.exists() || publicKeyFile.exists()) {
        throw GradleException(
            "$SIGNING_PRIVATE_KEY_FILE or $SIGNING_PUBLIC_KEY_FILE already exists, " +
                "delete both to create a new key"
        )
    }

    val privateKey = Ed25519PrivateKeyParameters(SecureRandom())
    privateKeyFile.writeText(signingEncoder.encodeToString(privateKey.encoded) + "\n")
    publicKeyFile.writeText(signingEncoder.encodeToString(privateKey.generatePublicKey().encoded) + "\n")
}

/**
 * Signs [bundle] if a private key is set, matching Morphe's PatchBundleSignature format.
 *
 * The signature is stored in the zip comment as
 * `MorpheSig1 <Base64 Ed25519 public key> <Base64 Ed25519 signature>`.
 *
 * @return false if no private key is set and [bundle] stays unsigned.
 */
private fun signPatchesBundle(bundle: File, rootDirectory: File): Boolean {
    val privateKey = readSigningPrivateKey(rootDirectory) ?: return false
    val publicKey = signingEncoder.encodeToString(privateKey.generatePublicKey().encoded)

    rootDirectory.resolve(SIGNING_PUBLIC_KEY_FILE).takeIf(File::exists)?.readText()?.trim()?.let { published ->
        if (published != publicKey) {
            throw GradleException("The signing key does not match $SIGNING_PUBLIC_KEY_FILE")
        }
    }

    RandomAccessFile(bundle, "rw").use { archive ->
        if (archive.length() < EOCD_SIZE) {
            throw GradleException("$bundle is not a zip archive")
        }
        val eocd = ByteArray(EOCD_SIZE).also {
            archive.seek(archive.length() - EOCD_SIZE)
            archive.readFully(it)
        }
        fun int(at: Int, bytes: Int) = (0 until bytes).fold(0) { value, i ->
            value or ((eocd[at + i].toInt() and 0xFF) shl (8 * i))
        }
        if (int(0, 4) != EOCD_SIGNATURE || int(EOCD_SIZE - 2, 2) != 0) {
            throw GradleException("$bundle is already signed or not a zip archive")
        }

        val digest = MessageDigest.getInstance("SHA-256")
        archive.seek(0)
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val read = archive.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }

        val message = SIGNING_MAGIC.toByteArray(Charsets.US_ASCII) + digest.digest()
        val signature = Ed25519Signer().run {
            init(true, privateKey)
            update(message, 0, message.size)
            generateSignature()
        }

        val comment = "$SIGNING_MAGIC $publicKey ${signingEncoder.encodeToString(signature)}"
            .toByteArray(Charsets.US_ASCII)
        archive.seek(archive.length() - 2)
        archive.write(comment.size and 0xFF)
        archive.write(comment.size shr 8)
        archive.write(comment)
    }

    return true
}

private fun readSigningPrivateKey(rootDirectory: File): Ed25519PrivateKeyParameters? {
    val key = System.getenv(SIGNING_PRIVATE_KEY_ENVIRONMENT_VARIABLE)?.takeIf(String::isNotBlank)
        ?: rootDirectory.resolve(SIGNING_PRIVATE_KEY_FILE).takeIf(File::exists)?.readText()
        ?: return null

    return try {
        Ed25519PrivateKeyParameters(signingDecoder.decode(key.trim()))
    } catch (_: IllegalArgumentException) {
        throw GradleException("The signing key is not a Base64 Ed25519 key")
    }
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    register("generateSigningKey") {
        description = "Creates the key pair that signs the patches file."
        group = "build"

        doLast {
            generateSigningKeyPair(rootDir)
            logger.lifecycle(
                "Created $SIGNING_PUBLIC_KEY_FILE to commit and $SIGNING_PRIVATE_KEY_FILE " +
                    "to keep private, see the README of the patches template"
            )
        }
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

val patchesJar = tasks.named<Jar>("jar")
val projectRootDirectory = rootDir
tasks.named("buildAndroid") {
    doLast {
        val patchesFile = patchesJar.get().archiveFile.get().asFile
        if (!signPatchesBundle(patchesFile, projectRootDirectory) &&
            projectRootDirectory.resolve(SIGNING_PUBLIC_KEY_FILE).exists()
        ) {
            logger.warn("No signing key is set, ${patchesFile.name} is not signed")
        }
    }
}
