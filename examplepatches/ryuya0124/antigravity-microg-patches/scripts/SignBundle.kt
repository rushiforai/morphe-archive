import app.morphe.patcher.patch.PatchBundleSignature
import java.io.File
import kotlin.system.exitProcess

/**
 * Morphe Patcher 互換の Ed25519 署名を `.mpp` バンドルへ付与・検証する。
 *
 * 使い方:
 * - `sign <mppファイル> <秘密鍵ファイル>`: 署名を付与して検証し、`<公開鍵>\t<フィンガープリント>` を出力する。
 * - `verify <mppファイル>`: 署名を検証し、`<公開鍵>\t<フィンガープリント>` を出力する（未署名なら異常終了）。
 */
fun main(args: Array<String>) {
    if (args.size < 2) {
        System.err.println("Usage: SignBundleKt sign <mpp> <keyFile> | verify <mpp>")
        exitProcess(2)
    }
    val command = args[0]
    val bundleFile = File(args[1])
    require(bundleFile.isFile) { "Bundle file not found: ${bundleFile.path}" }

    when (command) {
        "sign" -> {
            if (args.size != 3) {
                System.err.println("Usage: SignBundleKt sign <mpp> <keyFile>")
                exitProcess(2)
            }
            val keyFile = File(args[2])
            require(keyFile.isFile) { "Signing key file not found: ${keyFile.path}" }
            val privateKey = keyFile.readText(Charsets.UTF_8).trim()
            require(privateKey.isNotEmpty()) { "Signing key file is empty" }

            val publicKey = PatchBundleSignature.sign(bundleFile, privateKey)
            val verifiedKey = PatchBundleSignature.verify(bundleFile)
            check(verifiedKey == publicKey) { "Bundle signature verification mismatch after signing" }
            val fingerprint = PatchBundleSignature.fingerprint(publicKey)
            println("$publicKey\t$fingerprint")
        }

        "verify" -> {
            if (args.size != 2) {
                System.err.println("Usage: SignBundleKt verify <mpp>")
                exitProcess(2)
            }
            val verifiedKey = PatchBundleSignature.verify(bundleFile)
            if (verifiedKey == null) {
                System.err.println("Bundle is not signed: ${bundleFile.path}")
                exitProcess(1)
            }
            val fingerprint = PatchBundleSignature.fingerprint(verifiedKey)
            println("$verifiedKey\t$fingerprint")
        }

        else -> {
            System.err.println("Unknown command: $command")
            exitProcess(2)
        }
    }
}
