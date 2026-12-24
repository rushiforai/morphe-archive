package dev.rea.morphe.patches.desktop.cli

import dev.rea.morphe.patches.common.PatchDiagnosticException
import dev.rea.morphe.patches.common.PatchTransaction
import dev.rea.morphe.patches.common.SignerPolicy
import dev.rea.morphe.patches.common.SignerTrust
import dev.rea.morphe.patches.common.SpecRegistry
import dev.rea.morphe.patches.common.ValidationPhase
import dev.rea.morphe.patches.desktop.ApkVerifierHost
import dev.rea.morphe.patches.desktop.DesktopHost
import dev.rea.morphe.patches.desktop.PortableSpecs
import dev.rea.morphe.patches.desktop.PatchFailure
import dev.rea.morphe.patches.desktop.PatchPublication
import dev.rea.morphe.patches.desktop.PinnedPatchWorkflow
import dev.rea.morphe.patches.desktop.PublicationChecks
import dev.rea.morphe.patches.desktop.PatchRequest
import dev.rea.morphe.patches.desktop.SecureStagingUnavailable
import dev.rea.morphe.patches.desktop.StageDestinationExists
import dev.rea.morphe.patches.desktop.StageWriter
import dev.rea.morphe.patches.desktop.VerificationFailure
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.InvalidPathException
import java.nio.file.Path
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.system.exitProcess

private const val VERIFY_USAGE = "Usage: rea-patch verify --apk <path> [--snapshot-sha256 <hex>] " +
    "[--expected-cert-sha256 <hex>]..."
private const val STAGE_USAGE = "Usage: rea-patch stage --apk <path> --spec-id <portable-id> " +
    "--expected-cert-sha256 <hex>... [--snapshot-sha256 <hex>] [--stage-dir <path>] " +
    "[--allow-unverified-version]"
private const val PATCH_USAGE = "Usage: rea-patch patch --apk <path> --output <path> --snapshot-sha256 <hex> " +
    "--expected-cert-sha256 <hex>... --keystore <path> --key-alias <alias> [--store-password-file <path>] " +
    "[--spec-id <id>] [--allow-unverified-version] [--no-bump-version-code] [--dry-run]"
private const val USAGE = "$VERIFY_USAGE\n$STAGE_USAGE\n$PATCH_USAGE"
private const val VERIFY_POLICY_ID = "verified-stock"
private val digest = Regex("[0-9A-Fa-f]{64}")
private val displayToken = Regex("[A-Za-z0-9_][A-Za-z0-9_.+-]{0,127}")
// JUL registers loggers weakly; keep them alive until the process exits.
private val jnaLoggers by lazy { listOf(Logger.getLogger("com.sun.jna"), Logger.getLogger("com.sun.jna.Native")) }

fun main(args: Array<String>) {
    for (logger in jnaLoggers) {
        logger.useParentHandlers = false
        logger.level = Level.OFF
    }
    exitProcess(runCli(args, System.out, System.err))
}

internal fun runCli(
    args: Array<String>, out: PrintStream, err: PrintStream, workflow: PinnedPatchWorkflow? = null,
    checks: PublicationChecks = PublicationChecks(),
): Int = try {
    when (args.firstOrNull()) {
        "verify" -> runVerifyCli(args, out, err)
        "stage" -> runStageCli(args, out, err)
        "patch" -> {
            val request = parsePatch(args)
            if (request == null) {
                err.println(PATCH_USAGE)
                2
            } else runPatchCli(request, out, err, workflow, checks)
        }
        else -> {
            err.println(USAGE)
            2
        }
    }
} catch (_: Throwable) {
    err.println("ERROR unexpected failure")
    7
}

private fun runPatchCli(
    request: PatchRequest, out: PrintStream, err: PrintStream, workflow: PinnedPatchWorkflow?, checks: PublicationChecks,
): Int = try {
    val report = PatchPublication.execute(request, workflow, checks)
    printVerified(out, report.input)
    out.println("AUTHORIZED policy=${render(report.authorized.policyId)} " +
        "cert=${report.authorized.certificateSha256.sorted().joinToString(",")}")
    out.println("VALIDATED sha256=${report.sha256} size=${report.size} engine=${report.engineScope}")
    if (report.published) {
        out.println("PUBLISHED sha256=${report.sha256} size=${report.size} scope=${report.hostScope}")
        if (report.durabilityWarning) out.println("WARNING destination directory sync failed")
        if (report.cleanupWarning) out.println("WARNING publication staging cleanup failed")
    } else {
        out.println("DRY-RUN sha256=${report.sha256} size=${report.size} scope=${report.hostScope}")
    }
    0
} catch (failure: PatchFailure) {
    err.println("ERROR ${failure.error.text}")
    failure.error.status
}

private fun parsePatch(args: Array<String>): PatchRequest? {
    val values = mutableMapOf<String, String>()
    val options = mutableSetOf<String>()
    val certs = mutableSetOf<String>()
    var index = 1
    while (index < args.size) {
        val option = args[index++]
        if (option in setOf("--allow-unverified-version", "--no-bump-version-code", "--dry-run")) {
            if (!options.add(option)) return null
            continue
        }
        val value = args.getOrNull(index++) ?: return null
        if (value.isEmpty() || value.startsWith("--") || value.any(Char::isISOControl)) return null
        when (option) {
            "--expected-cert-sha256" -> if (!digest.matches(value) || !certs.add(value.lowercase())) return null
            "--apk", "--output", "--snapshot-sha256", "--keystore", "--key-alias", "--store-password-file",
            "--spec-id" -> if (values.put(option, value) != null) return null
            else -> return null
        }
    }
    if (certs.isEmpty()) return null
    return try {
        val snapshot = values["--snapshot-sha256"]?.takeIf(digest::matches) ?: return null
        PatchRequest(
            Path.of(values["--apk"] ?: return null), Path.of(values["--output"] ?: return null),
            snapshot.lowercase(), certs, Path.of(values["--keystore"] ?: return null),
            values["--key-alias"] ?: return null, values["--store-password-file"]?.let(Path::of),
            values["--spec-id"], "--allow-unverified-version" in options,
            "--no-bump-version-code" in options, "--dry-run" in options,
        )
    } catch (_: InvalidPathException) {
        null
    }
}

internal fun runVerifyCli(args: Array<String>, out: PrintStream, err: PrintStream): Int {
    return try {
        val command = parseVerify(args) ?: run {
            err.println(VERIFY_USAGE)
            return 2
        }
        val verified = ApkVerifierHost.verify(command.apk, command.snapshot)
        printVerified(out, verified)
        val evidence = verified.evidence
        if (command.certs.isNotEmpty()) {
            val authorized = SignerTrust.authorize(
                verified, SignerPolicy(VERIFY_POLICY_ID, evidence.packageName, command.certs),
            )
            out.println("AUTHORIZED policy=${authorized.policyId} cert=${authorized.certificateSha256.joinToString(",")}")
        }
        0
    } catch (failure: VerificationFailure) {
        err.println(when (failure.reason) {
            VerificationFailure.Reason.SNAPSHOT_MISMATCH -> "ERROR snapshot SHA-256 mismatch"
            VerificationFailure.Reason.INVALID_APK -> "ERROR APK verification failed"
        })
        3
    } catch (_: PatchDiagnosticException) {
        err.println("ERROR signer authorization failed")
        3
    } catch (_: Exception) {
        err.println("ERROR unexpected verification failure")
        7
    }
}

internal fun runStageCli(args: Array<String>, out: PrintStream, err: PrintStream): Int {
    return try {
        val command = parseStage(args) ?: run {
            err.println(STAGE_USAGE)
            return 2
        }
        val registration = when (val resolution = PortableSpecs.resolve(command.specId)) {
            is PortableSpecs.Resolution.Portable -> resolution.registration
            PortableSpecs.Resolution.Pinned -> {
                err.println("ERROR stage requires a portable --spec-id; use patch for pinned specs")
                return 2
            }
            PortableSpecs.Resolution.Unknown -> {
                err.println("ERROR unknown --spec-id")
                return 2
            }
        }
        command.stageDir?.let(StageWriter::prepare).use { writer ->
            // Implicit staging opens the native writer after verification and planning.
            val pendingOutput = if (writer == null) ByteArrayOutputStream() else null
            val stageOut = pendingOutput?.let(::PrintStream) ?: out
            val verified = ApkVerifierHost.verify(command.apk, command.snapshot)
            printVerified(stageOut, verified)
            val evidence = verified.evidence
            val spec = registration.payload
            if (spec.packageName != evidence.packageName) {
                pendingOutput?.writeTo(out)
                err.println("ERROR spec package mismatch")
                return 4
            }
            val authorized = try {
                SignerTrust.authorize(verified, SignerPolicy(spec.signerPolicyId, evidence.packageName, command.certs))
            } catch (_: PatchDiagnosticException) {
                pendingOutput?.writeTo(out)
                err.println("ERROR signer authorization failed")
                return 3
            }
            stageOut.println(
                "AUTHORIZED policy=${authorized.policyId} cert=${authorized.certificateSha256.joinToString(",")}",
            )
            val registry = SpecRegistry(listOf(registration))
            val staged = try {
                PatchTransaction.planSelected(
                    authorized, registry, command.allowUnverifiedVersion,
                    DesktopHost.admissionBudget, DesktopHost.capabilities,
                )
            } catch (failure: PatchDiagnosticException) {
                pendingOutput?.writeTo(out)
                val selectionFailure = failure.diagnostic.phase == ValidationPhase.SELECTION
                err.println(if (selectionFailure) "ERROR spec selection failed" else "ERROR staging failed")
                return if (selectionFailure) 4 else 7
            }
            val entries = staged.entries.sorted()
            val payloads = entries.associateWith { entry ->
                checkNotNull(staged.bytes(entry)) { "missing staged bytes" }
            }
            if (writer != null) writer.write(payloads) else StageWriter.prepare(null).use { it.write(payloads) }
            pendingOutput?.writeTo(out)
            out.println("STAGED entries=${entries.joinToString(",")}")
            for (entry in entries) {
                val artifact = checkNotNull(staged.artifact(entry)) { "missing staged artifact" }
                out.println(
                    "ARTIFACT entry=$entry input=${artifact.inputDigestSha256} output=${artifact.outputDigestSha256}",
                )
            }
        }
        0
    } catch (failure: VerificationFailure) {
        err.println(when (failure.reason) {
            VerificationFailure.Reason.SNAPSHOT_MISMATCH -> "ERROR snapshot SHA-256 mismatch"
            VerificationFailure.Reason.INVALID_APK -> "ERROR APK verification failed"
        })
        3
    } catch (_: SecureStagingUnavailable) {
        err.println("ERROR secure staging unavailable")
        7
    } catch (_: StageDestinationExists) {
        err.println("ERROR --stage-dir must not exist")
        2
    } catch (_: LinkageError) {
        err.println("ERROR staging failed")
        7
    } catch (_: Exception) {
        err.println("ERROR staging failed")
        7
    }
}

private fun printVerified(out: PrintStream, verified: ApkVerifierHost) {
    val evidence = verified.evidence
    out.println(
        "VERIFIED package=${render(evidence.packageName)} versionName=${render(evidence.versionName)} " +
            "versionCode=${evidence.versionCode} snapshotSha256=${evidence.snapshotId}",
    )
    for ((scheme, certs) in evidence.schemes) {
        out.println("SCHEME $scheme sha256=${certs.sorted().joinToString(",")}")
    }
}

private fun render(value: String): String =
    if (value.length <= 128 && displayToken.matches(value)) value else "[redacted]"

private data class VerifyCommand(val apk: Path, val snapshot: String?, val certs: Set<String>)

private fun parseVerify(args: Array<String>): VerifyCommand? {
    if (args.firstOrNull() != "verify" || args.size % 2 == 0) return null
    var apk: Path? = null
    var snapshot: String? = null
    val certs = HashSet<String>()
    for (i in 1 until args.size step 2) {
        val value = args[i + 1]
        if (value.isEmpty() || value.startsWith("--")) return null
        when (args[i]) {
            "--apk" -> {
                if (apk != null) return null
                apk = try {
                    Path.of(value)
                } catch (_: InvalidPathException) {
                    return null
                }
            }
            "--snapshot-sha256" -> {
                if (snapshot != null || !digest.matches(value)) return null
                snapshot = value.lowercase()
            }
            "--expected-cert-sha256" -> {
                if (!digest.matches(value)) return null
                certs += value
            }
            else -> return null
        }
    }
    return VerifyCommand(apk ?: return null, snapshot, certs)
}

private data class StageCommand(
    val apk: Path,
    val specId: String,
    val snapshot: String?,
    val certs: Set<String>,
    val stageDir: String?,
    val allowUnverifiedVersion: Boolean,
)

private fun parseStage(args: Array<String>): StageCommand? {
    if (args.firstOrNull() != "stage") return null
    var apk: Path? = null
    var specId: String? = null
    var snapshot: String? = null
    var stageDir: String? = null
    var allowUnverifiedVersion = false
    val certs = HashSet<String>()
    var index = 1
    while (index < args.size) {
        val flag = args[index++]
        if (flag == "--allow-unverified-version") {
            if (allowUnverifiedVersion) return null
            allowUnverifiedVersion = true
            continue
        }
        val value = args.getOrNull(index) ?: return null
        if (value.isEmpty() || value.startsWith("--")) return null
        index++
        when (flag) {
            "--apk" -> {
                if (apk != null) return null
                apk = try {
                    Path.of(value)
                } catch (_: InvalidPathException) {
                    return null
                }
            }
            "--spec-id" -> {
                if (specId != null || value.any { it.isISOControl() }) return null
                specId = value
            }
            "--snapshot-sha256" -> {
                if (snapshot != null || !digest.matches(value)) return null
                snapshot = value.lowercase()
            }
            "--expected-cert-sha256" -> {
                if (!digest.matches(value)) return null
                certs += value
            }
            "--stage-dir" -> {
                if (stageDir != null) return null
                stageDir = value
            }
            else -> return null
        }
    }
    return StageCommand(
        apk ?: return null,
        specId ?: return null,
        snapshot,
        certs.takeIf { it.isNotEmpty() } ?: return null,
        stageDir,
        allowUnverifiedVersion,
    )
}
