package tw.pamogug.engine

import app.morphe.patcher.patch.loadPatchesFromJar
import tw.pamogug.core.DeviceSpec
import tw.pamogug.core.PatchListener
import tw.pamogug.core.PatchRequest
import tw.pamogug.core.PatchStep
import tw.pamogug.core.SigningKey
import java.io.File
import kotlin.system.exitProcess

/** Desktop entry point for development: apply a bundle to an APK without a phone. PAMOGUG_ABI=x86_64 makes it one for an emulator. */
fun main(args: Array<String>) {
    val engine = MorphePatchEngine(36) { loadPatchesFromJar(setOf(it)) }
    when {
        args.size == 2 && args[0] == "inspect" -> println(engine.inspect(File(args[1])))
        args.size == 2 && args[0] == "patches" -> engine.patches(File(args[1])).forEach(::println)
        args.size == 2 && args[0] == "revision" -> println(revisionOf(File(args[1])))
        args.size == 2 && args[0] == "supported" -> engine.supported(File(args[1])).forEach(::println)
        args.size >= 5 && args[0] == "patch" -> {
            val (_, input, bundle, output, work) = args
            val started = System.nanoTime()
            engine.run(
                PatchRequest(
                    input = File(input), bundle = File(bundle), output = File(output), workDir = File(work),
                    signingKey = SigningKey(File("$output.keystore"), "pamogug-dev", "pamogug-dev"),
                    device = DeviceSpec(listOf(System.getenv("PAMOGUG_ABI") ?: "arm64-v8a"), listOf("zh-TW", "en-US"), 480),
                    patches = args.drop(5).toSet().ifEmpty { null },
                ),
                object : PatchListener {
                    override fun step(step: PatchStep) = println("== $step ${(System.nanoTime() - started) / 1_000_000_000}s")
                    override fun log(message: String) = println("   $message")
                },
            )
            println("OK $output ${(System.nanoTime() - started) / 1_000_000_000}s")
        }
        else -> {
            System.err.println("inspect <apk> | patches <bundle> | supported <bundle> | revision <bundle> | " +
                    "patch <apk> <bundle> <output.apk> <new work dir, deleted after> [patch name]...")
            exitProcess(2)
        }
    }
    exitProcess(0)
}
