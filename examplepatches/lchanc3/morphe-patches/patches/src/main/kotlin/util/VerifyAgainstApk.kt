package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlinx.coroutines.runBlocking
import java.io.File
import java.security.MessageDigest
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.system.exitProcess

/**
 * Applies the built bundle to an APK the way Morphe Manager would, so a patch
 * whose fingerprint stopped matching fails here rather than on your phone. Only
 * the patches for that APK's app are applied, as Manager only offers those.
 * Run it with `./gradlew verifyAgainstApk`.
 *
 * The patched dex is then checked for what would only fail on the phone: calls
 * to methods the app does not have, and injected code the verifier would reject
 * outright. Both checks run even when a patch failed, so one run shows all that
 * is left to do on a new release.
 *
 * Nothing is signed or installed: this stops at the patched dex files, which are
 * left in the output directory to disassemble.
 *
 *     args[0] = APK to patch, empty when none was found
 *     args[1] = directory for the patched dex files
 */

private const val JPTT_PACKAGE = "com.joshua.jptt"

/** The JPTT release the patches support, and the SHA-256 of its `base.apk`. */
private const val KNOWN_VERSION = "3.9.8"
private const val KNOWN_APK_SHA256 =
    "0a195bd2da84fc11d854510f7744e252bb1d1bb681e0a1bd973cff9ff6045a7b"

private val MISSING_APK = """
    No APK to verify against. Pass one with -Papk=<path>, point ${'$'}JPTT_APK at one,
    or leave a JPTT_<version>.apk in the project root. It is deliberately not in the
    repository.

    The base.apk of JPTT $KNOWN_VERSION is the APK the patches are written against.
    Pull it off a phone with adb, or take it out of an .apks / .xapk with:

        python scripts/jptt-update/jptt_update.py extract <file>
""".trimIndent()

fun main(args: Array<String>) {
    val apk = args[0].takeIf { it.isNotEmpty() }?.let(::File)
    if (apk == null || !apk.isFile) {
        println(MISSING_APK)
        exitProcess(1)
    }

    // Several builds can leave several bundles behind, and verifying a stale one
    // silently proves nothing, so take the newest and say which it was.
    val bundles = File("build/libs/")
        .listFiles { file ->
            file.name.endsWith(".mpp") &&
                !file.name.contains("javadoc") &&
                !file.name.contains("sources")
        }
        ?.sortedByDescending { it.lastModified() }
        .orEmpty()
    val bundle = bundles.firstOrNull()
        ?: error("No bundle in patches/build/libs. Run `./gradlew buildAndroid` first.")

    // The patcher logs every step at INFO. Only what goes wrong is worth reading.
    Logger.getLogger("").apply {
        level = Level.WARNING
        handlers.forEach { it.level = Level.WARNING }
    }

    val outputDirectory = File(args[1]).apply { mkdirs() }
    val temporaryFiles = File(outputDirectory, "tmp").apply { mkdirs() }

    println("bundle: ${bundle.name}")
    if (bundles.size > 1) {
        println("        (newest of ${bundles.size}: ${bundles.drop(1).joinToString { it.name }} ignored)")
    }
    println("apk:    ${apk.absolutePath}")

    var failed = 0

    Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = temporaryFiles)).use { patcher ->
        val packageName = patcher.context.packageMetadata.packageName
        println("app:    $packageName ${patcher.context.packageMetadata.versionName}")

        val digest = apk.sha256()
        if (packageName == JPTT_PACKAGE && digest != KNOWN_APK_SHA256) {
            println("note:   not the $KNOWN_VERSION APK the patches are written against ($digest)")
        }

        val forApp = loadPatchesFromJar(setOf(bundle)).filter { patch ->
            patch.compatibility?.any { it.packageName == packageName } ?: true
        }
        if (forApp.none { it.compatibility != null }) {
            println("No patch in the bundle is for $packageName.")
            exitProcess(1)
        }

        // New patches are only written against the latest release, so on an
        // older one a patch that does not list it is left out, as Manager would.
        // A version no patch lists is untested by all of them, so all are tried.
        val version = patcher.context.packageMetadata.versionName
        fun Patch<*>.versions() = compatibility.orEmpty()
            .filter { it.packageName == packageName }
            .flatMap { it.targets }
            .mapNotNull { it.version }
        val known = forApp.flatMap { it.versions() }.toSet()
        val (patches, skipped) = forApp.partition { patch ->
            patch.compatibility == null || version !in known || version in patch.versions()
        }
        patcher += patches.toSet()

        runBlocking {
            patcher().collect { result ->
                val name = result.patch.name ?: result.patch.toString()
                val exception = result.exception
                if (exception == null) {
                    println("  ok      $name")
                } else {
                    failed++
                    println("  FAILED  $name: $exception")
                    // A fingerprint that no longer matches says all there is to
                    // say in its message; anything else needs the trace.
                    if (exception.message?.startsWith("Failed to match the fingerprint") != true) {
                        exception.printStackTrace()
                    }
                }
            }
        }
        skipped.forEach { println("  skip    ${it.name}: not for $version") }

        // Compiling the dex is part of the check: it is where the smali the
        // patches assembled has to survive being written back out.
        patcher.get().dexFiles.forEach { dexFile ->
            File(outputDirectory, dexFile.name).outputStream().use { dexFile.stream.copyTo(it) }
        }
    }

    val classes = loadClasses(outputDirectory)

    val unresolved = unresolvedExtensionCalls(classes)
    if (unresolved.isNotEmpty()) {
        println()
        println("${unresolved.size} call(s) to a method the patched app does not have:")
        unresolved.forEach { println("  $it") }
        println()
        println(
            """
            These compile and patch cleanly and fail when the code first runs. The
            usual cause is an extension compiled against a library the app carries
            only part of, or only under obfuscated names (JPTT 3.9.8 and later).
            """.trimIndent(),
        )
    }

    val malformed = malformedMethods(classes)
    if (malformed.isNotEmpty()) {
        println()
        println("${malformed.size} problem(s) the Android verifier would reject:")
        malformed.forEach { println("  $it") }
        println()
        println(
            """
            Each takes down the whole class with a VerifyError the first time the
            app loads it. Disassemble the method and look at what was injected.
            """.trimIndent(),
        )
    }

    if (failed != 0) {
        println()
        println("$failed patch(es) failed")
    }
    if (failed != 0 || unresolved.isNotEmpty() || malformed.isNotEmpty()) {
        exitProcess(1)
    }

    println("all patches applied, dex written to $outputDirectory")
}

private fun loadClasses(outputDirectory: File): Map<String, ClassDef> {
    val opcodes = Opcodes.getDefault()
    return outputDirectory.listFiles { file -> file.extension == "dex" }
        .orEmpty()
        .flatMap { DexFileFactory.loadDexFile(it, opcodes).classes }
        .associateBy { it.type }
}

// dexlib2's Opcode has a `name` field of its own, the smali mnemonic, which
// Kotlin picks over Enum.name: "invoke-static", not "INVOKE_STATIC".
private val INVOKES = Opcode.entries.filter { it.name.startsWith("invoke-") }.toSet() +
    setOf(Opcode.FILLED_NEW_ARRAY, Opcode.FILLED_NEW_ARRAY_RANGE)

private val MOVE_RESULTS = setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT)

/**
 * Two mistakes injected smali is prone to, which assemble, patch and resolve
 * cleanly and are then rejected by the verifier on the phone: a move-result that
 * does not directly follow the call it collects (an invoke overwritten, or code
 * put between the two), and a register beyond what the method has. R8's own
 * output never has either, so every hit is something a patch put there.
 */
private fun malformedMethods(classes: Map<String, ClassDef>): List<String> {
    val problems = sortedSetOf<String>()

    classes.values.forEach { classDef ->
        classDef.methods.forEach methods@{ method ->
            val implementation = method.implementation ?: return@methods
            val where = "${classDef.type}->${method.name}"
            val registerCount = implementation.registerCount
            var previous: Opcode? = null

            implementation.instructions.forEach { instruction ->
                if (instruction.opcode in MOVE_RESULTS && previous !in INVOKES) {
                    problems += "$where: ${instruction.opcode.name} after ${previous?.name ?: "nothing"}"
                }
                val highest = highestRegister(instruction)
                if (highest != null && highest >= registerCount) {
                    problems += "$where: v$highest used, the method has $registerCount register(s)"
                }
                previous = instruction.opcode
            }
        }
    }

    return problems.toList()
}

private fun highestRegister(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Int? =
    when (instruction) {
        is RegisterRangeInstruction ->
            if (instruction.registerCount == 0) null
            else instruction.startRegister + instruction.registerCount - 1
        is FiveRegisterInstruction -> listOf(
            instruction.registerC, instruction.registerD, instruction.registerE,
            instruction.registerF, instruction.registerG,
        ).take(instruction.registerCount).maxOrNull()
        is ThreeRegisterInstruction ->
            maxOf(instruction.registerA, instruction.registerB, instruction.registerC)
        is TwoRegisterInstruction -> maxOf(instruction.registerA, instruction.registerB)
        is OneRegisterInstruction -> instruction.registerA
        else -> null
    }

/** Types whose methods are the platform's to define, not the APK's. */
private val PLATFORM_PREFIXES = listOf(
    "Ljava/", "Ljavax/", "Landroid/", "Ldalvik/", "Llibcore/",
    "Lorg/w3c/", "Lorg/xml/", "Lorg/json/", "Lorg/apache/http/", "Lsun/",
)

private const val EXTENSION_PREFIX = "Lapp/lchanc3/"

private const val OBJECT = "Ljava/lang/Object;"

private val OBJECT_METHODS = setOf(
    "<init>", "equals", "getClass", "hashCode", "toString",
    "clone", "finalize", "notify", "notifyAll", "wait",
)

/**
 * Every call the extension makes into the app, and every call the patches point
 * at the extension, checked against what the patched dex actually defines.
 *
 * The patcher only reports whether a patch applied, so a call to a method that is
 * not there -- an extension built against a full library that the app ships a
 * shrunk copy of, or a typo in injected smali -- gets through it and fails at
 * runtime instead.
 */
private fun unresolvedExtensionCalls(classes: Map<String, ClassDef>): List<String> {
    val unresolved = sortedSetOf<String>()

    classes.values.forEach { classDef ->
        val fromExtension = classDef.type.startsWith(EXTENSION_PREFIX)
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEach { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@forEach
                val toExtension = reference.definingClass.startsWith(EXTENSION_PREFIX)
                if (!fromExtension && !toExtension) return@forEach
                if (PLATFORM_PREFIXES.any { reference.definingClass.startsWith(it) }) return@forEach

                if (!classes.defines(reference)) {
                    unresolved += "${classDef.type}->${method.name}() calls " +
                        "${reference.definingClass}->${reference.name}" +
                        "(${reference.parameterTypes.joinToString("")})${reference.returnType}"
                }
            }
        }
    }

    return unresolved.toList()
}

/**
 * Whether [reference] resolves, following the class it names up through its
 * superclasses. Interfaces are deliberately not followed: a call to an interface
 * method names that interface directly, while walking into the ones a class
 * happens to implement only finds platform types like Comparable, which are
 * opaque and would wave everything through.
 */
private fun Map<String, ClassDef>.defines(reference: MethodReference): Boolean {
    var type: String? = reference.definingClass

    while (type != null) {
        // Every chain ends at Object, so treating it as opaque would answer yes
        // to everything. It defines a known, short list and nothing else. This is
        // checked before the platform prefixes, which Object also matches.
        if (type == OBJECT) return reference.name in OBJECT_METHODS

        // Anything else the platform provides cannot be looked inside, so a method
        // found nowhere below it is taken to be its.
        if (PLATFORM_PREFIXES.any { type!!.startsWith(it) }) return true

        // A class the APK ships should be in the dex. One that is not is exactly
        // the symptom being looked for.
        val classDef = this[type] ?: return false

        if (classDef.methods.any {
                it.name == reference.name &&
                    it.returnType == reference.returnType &&
                    it.parameterTypes.map(CharSequence::toString) ==
                    reference.parameterTypes.map(CharSequence::toString)
            }
        ) {
            return true
        }

        type = classDef.superclass
    }

    return false
}

private fun File.sha256(): String =
    MessageDigest.getInstance("SHA-256")
        .digest(readBytes())
        .joinToString("") { "%02x".format(it) }
