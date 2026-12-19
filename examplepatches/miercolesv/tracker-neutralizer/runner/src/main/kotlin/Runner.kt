import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils
import app.morphe.patcher.dex.NoOpDexVerifier
import app.morphe.patcher.dex.SdkDexVerifier
import app.morphe.patcher.patch.PatchBundleSignature
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    if (args.size < 4) {
        System.err.println("usage: <patches.mpp> <app.apk> <out.apk> <keystore.p12> [alias] [password] [android-sdk]")
        exitProcess(2)
    }
    val (mpp, apk, out, keyStore) = args.map(::File)
    val alias = args.getOrNull(4) ?: "key"
    val password = args.getOrNull(5) ?: ""
    val sdk = args.getOrNull(6)?.let(::File)
    val work = File(out.parentFile ?: File("."), "morphe-work").apply { deleteRecursively() }
    val unsigned = File(work, "unsigned.apk")
    // Morphe Manager rejects a bundle whose source publishes a key the bundle is not signed with.
    val signer = PatchBundleSignature.verify(mpp)
    println(
        if (signer == null) "[bundle] unsigned"
        else "[bundle] signed by $signer (fingerprint ${PatchBundleSignature.fingerprint(signer)})",
    )
    val published = File(mpp.absoluteFile.parentFile, "../../../morphe-signing.pub").takeIf(File::exists)?.readText()?.trim()
    if (published != null && published != signer) {
        println("[bundle] WARNING: morphe-signing.pub is $published, Morphe Manager will reject this bundle")
    }
    val patches = loadPatchesFromJar(setOf(mpp))
    var failed = false
    Patcher(
        PatcherConfig(
            apkFile = apk,
            temporaryFilesPath = work,
            verifier = if (sdk != null) SdkDexVerifier(sdk) else NoOpDexVerifier,
        )
    ).use { patcher ->
        patcher += patches
        runBlocking {
            patcher().collect { r ->
                println("[${if (r.exception == null) "ok" else "FAIL"}] ${r.patch}" + (r.exception?.let { ": $it" } ?: ""))
                r.exception?.printStackTrace()
                if (r.exception != null) failed = true
            }
        }
        if (failed) exitProcess(1)
        patcher.writeApk(unsigned)
    }
    ApkUtils.signApk(unsigned, out, alias, ApkUtils.KeyStoreDetails(keyStore, null, alias, password))
    println("[done] $out")
}
