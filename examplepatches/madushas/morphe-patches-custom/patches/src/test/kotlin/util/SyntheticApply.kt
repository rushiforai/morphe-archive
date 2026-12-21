package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.system.exitProcess

/**
 * Headless patch application for the CI synthetic APK job and local smoke tests.
 *
 * Usage:
 *   SyntheticApply <bundle.mpp> <input.apk> <output.apk> [enable=<patch name>]...
 *                  [option=<patch name>:<key>=<value>]...
 *
 * Selects the named patches (or all default patches when none are named), applies
 * options, runs the patcher pipeline, and fails non-zero with the exception trace
 * if any selected patch fails. Lives in the test source set so it is never
 * included in the shipped patch JAR.
 */
object SyntheticApply {

    @JvmStatic
    fun main(args: Array<String>) {
        require(args.size >= 3) {
            "Usage: SyntheticApply <bundle.mpp> <input.apk> <output.apk> " +
                "[enable=<patch name>]... [option=<patch name>:<key>=<value>]..."
        }
        val bundle = File(args[0])
        val input = File(args[1])
        val output = File(args[2])
        require(bundle.isFile) { "Bundle not found: $bundle" }
        require(input.isFile) { "Input APK not found: $input" }

        val requestedNames = mutableListOf<String>()
        val requestedOptions = mutableListOf<Pair<String, Pair<String, Any>>>()
        args.drop(3).filter { it.isNotBlank() }.forEach { spec ->
            when {
                spec.startsWith("enable=") -> requestedNames += spec.removePrefix("enable=")
                spec.startsWith("option=") -> {
                    val rest = spec.removePrefix("option=")
                    val colon = rest.indexOf(':')
                    val eq = rest.indexOf('=', colon + 1)
                    require(colon > 0 && eq > colon) {
                        "Invalid option spec '$spec' (expected option=<patch name>:<key>=<value>)"
                    }
                    val patchName = rest.substring(0, colon)
                    val key = rest.substring(colon + 1, eq)
                    val raw = rest.substring(eq + 1)
                    val value: Any = when (raw.lowercase()) {
                        "true" -> true
                        "false" -> false
                        else -> raw
                    }
                    requestedOptions += patchName to (key to value)
                }
                else -> error("Unknown argument spec: $spec")
            }
        }

        val patches = loadPatchesFromJar(setOf(bundle)).filter { patch ->
            if (requestedNames.isEmpty()) patch.default else patch.name in requestedNames
        }
        require(patches.isNotEmpty()) {
            "No patches selected for ${bundle.name} (requested: $requestedNames)"
        }
        requestedOptions.forEach { (patchName, pair) ->
            val (key, value) = pair
            val patch = patches.firstOrNull { it.name == patchName }
                ?: error("Option set for unselected patch '$patchName'")
            val options = patch.options
            require(key in options) {
                "Patch '$patchName' has no option '$key' (available: ${options.keys})"
            }
            options[key] = value
        }

        System.out.println(
            "synthetic-apply: selected ${patches.size} patch(es): " +
                patches.joinToString { it.name.orEmpty() },
        )

        val workspace = File(output.parentFile ?: File("."), "workspace-" + System.nanoTime())
        workspace.mkdirs()
        val failures = mutableListOf<String>()
        val applied = mutableListOf<String>()

        Patcher(PatcherConfig(input, workspace)).use { patcher ->
            patcher += patches.toSet()
            runBlocking {
                patcher().collect { result ->
                    val patch: Patch = result.patch
                    val patchName = patch.name ?: "<unnamed>"
                    val exception = result.exception
                    if (exception != null) {
                        val message = exception.message ?: exception.javaClass.simpleName
                        val trace = StringWriter().also { exception.printStackTrace(PrintWriter(it)) }.toString()
                        failures += "$patchName: $message\n$trace"
                        System.err.println("synthetic-apply: FAIL $patchName: $message")
                    } else {
                        applied += patchName
                        System.out.println("synthetic-apply: OK   $patchName")
                    }
                }
            }
            if (failures.isEmpty()) {
                patcher.writeApk(output)
            }
        }

        workspace.deleteRecursively()
        if (failures.isNotEmpty()) {
            System.err.println("synthetic-apply: ${failures.size} patch failure(s):")
            failures.forEach { System.err.println(it) }
            exitProcess(1)
        }
        require(output.isFile) { "Patcher finished but did not write $output" }
        System.out.println("synthetic-apply: wrote ${output.absolutePath} (${applied.size} patch(es) applied)")
    }
}
