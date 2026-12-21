// SPDX-License-Identifier: AGPL-3.0-or-later

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.apk.SplitArchive
import app.morphe.patcher.patch.PatchLoader
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Member
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import kotlin.system.exitProcess
import kotlinx.coroutines.runBlocking

private const val EXTENSION = "Lapp/bliola/extension/"
private val STATIC_USES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE, Opcode.SGET_OBJECT)

/** Whether code of class [caller] can use this member as a static one. */
private fun Member.isStaticFor(caller: String) =
    AccessFlags.STATIC.isSet(accessFlags) && (definingClass == caller || !AccessFlags.PRIVATE.isSet(accessFlags))

/** The static methods and fields of the extension that the code in [dexFiles] uses but the extension lacks or keeps private. */
private fun missingExtensionMembers(dexFiles: List<DexBackedDexFile>): Set<String> {
    val classes = dexFiles.flatMap { it.classes }
    val members = classes.flatMap { it.methods + it.fields }.associateBy { it.toString() }
    return classes.flatMapTo(LinkedHashSet()) { caller ->
        caller.methods
            .flatMap { it.implementation?.instructions ?: emptyList() }
            .filter { it.opcode in STATIC_USES }
            .map { (it as ReferenceInstruction).reference.toString() }
            .filter { it.startsWith(EXTENSION) && members[it]?.isStaticFor(caller.type) != true }
    }
}

/** The strings in the extension's code in [dexFiles]: the view ids and icons it looks for, among others. */
private fun extensionStrings(dexFiles: List<DexBackedDexFile>): Set<String> = dexFiles
    .flatMap { it.classes }
    .filter { it.type.startsWith(EXTENSION) }
    .flatMap { it.methods }
    .flatMap { it.implementation?.instructions ?: emptyList() }
    .mapNotNullTo(sortedSetOf()) { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

/** The arm64 libraries of an APK or APKM, Phoenix's among them, as text to search for names in. */
private fun nativeCode(app: File): String = ZipFile(app).use { zip ->
    val split = zip.getEntry("split_config.arm64_v8a.apk")
    ZipInputStream(if (split == null) app.inputStream() else zip.getInputStream(split)).use { apk ->
        generateSequence { apk.nextEntry }
            .filter { it.name.startsWith("lib/arm64-v8a/") }
            .joinToString("") { String(apk.readBytes(), Charsets.ISO_8859_1) }
    }
}.also { check(it.isNotEmpty()) { "${app.name} has no arm64 libraries" } }

/**
 * Applies every Discord patch in the patches file args[0] to the APK or APKM args[1], working in args[2], and checks
 * that the extension has what the patched code uses of it. Also lists the extension's strings that Discord's native code
 * had in the next older APKM in the same folder and lacks now.
 */
fun main(args: Array<String>) {
    val (patchesFile, input, workDir) = args.map(::File)
    workDir.deleteRecursively()
    val apk = if (SplitArchive.isSplitArchive(input)) ApkMerger().mergeBundle(input, workDir.resolve("merged")) {}.apk else input
    val patches = PatchLoader.Jar(setOf(patchesFile))
        .filter { patch -> patch.compatibility?.any { it.packageName == "com.discord" } == true }
        .toSet()
    check(patches.isNotEmpty()) { "${patchesFile.name} has no Discord patches" }

    val failed = mutableListOf<String>()
    var missing = emptySet<String>()
    var strings = emptySet<String>()
    Patcher(PatcherConfig(apk, workDir.resolve("patcher"))).use { patcher ->
        patcher += patches
        runBlocking {
            patcher().collect { result ->
                val exception = result.exception
                if (exception == null) {
                    println("Applied ${result.patch}")
                } else {
                    failed += result.patch.toString()
                    println("Failed ${result.patch}: ${exception.stackTraceToString()}")
                }
            }
        }
        // Builds the patched dex files and resources, which an app needs on top of the patches applying.
        if (failed.isEmpty()) {
            val dexFiles = patcher.get().dexFiles.map { DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it.stream.buffered()) }
            missing = missingExtensionMembers(dexFiles)
            strings = extensionStrings(dexFiles)
        }
    }

    println("${patches.size - failed.size} of ${patches.size} patches apply to ${input.name}")
    missing.forEach { println("The extension lacks $it") }
    if (failed.isNotEmpty() || missing.isNotEmpty()) exitProcess(1)

    val older = input.absoluteFile.parentFile
        .listFiles { file -> file.extension == "apkm" && file.lastModified() < input.lastModified() }!!
        .maxByOrNull { it.lastModified() }
    if (older == null) {
        println("No older APKM next to ${input.name} to compare its native code with")
        return
    }
    println("Comparing its native code with ${older.name}")
    val gone = nativeCode(input).let { now -> strings.filterNot(now::contains) }
    val before = nativeCode(older)
    gone.filter(before::contains).forEach { println("Discord no longer has \"$it\"") }
}
