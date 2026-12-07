import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils
import app.morphe.patcher.dex.NoOpDexVerifier
import app.morphe.patcher.dex.SdkDexVerifier
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    if (args.size < 4) {
        System.err.println("usage: <patches.mpp> <app.apk> <out.apk> <keystore.p12> [android-sdk]")
        exitProcess(2)
    }
    val (mpp, apk, out, keyStore) = args.map(::File)
    val sdk = args.getOrNull(4)?.let(::File)
    val work = File(out.parentFile ?: File("."), "morphe-work").apply { deleteRecursively() }
    val unsigned = File(work, "unsigned.apk")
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
    ApkUtils.signApk(unsigned, out, "pitchmod", ApkUtils.KeyStoreDetails(keyStore, null, "pitchmod", "pitchmod"))
    println("[done] $out")
}
