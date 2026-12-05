import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.reandroid.apk.ApkModule
import java.io.File
import java.util.zip.ZipFile

fun main(args: Array<String>) {
    require(args.size == 2) { "ORIGINAL_GOOGLE_APK APK_WITH_TASK_SWITCH" }
    val apk = ApkModule.loadApkFile(File(args[0]))
    val spec = try {
        val manifest = apk.androidManifest
        VersionHookRegistry.requireProfile(manifest.packageName, manifest.versionName, manifest.versionCode.toString())
            .hooks.getValue(HookId.GEMINI_TASK_SWITCH)
    } finally {
        apk.close()
    }

    fun method(path: String): Method = ZipFile(path).use { zip ->
        zip.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*\\.dex")) }.mapNotNull { entry ->
            zip.getInputStream(entry).buffered().use {
                val dex = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it)
                dex.classes.singleOrNull { owner -> owner.type == spec.className }
                    ?.methods?.single { spec.matches(it) }
            }
        }.single()
    }

    val original = checkNotNull(method(args[0]).implementation)
    val patched = checkNotNull(method(args[1]).implementation)
    val before = original.instructions.toList()
    val after = patched.instructions.toList()
    check(before.size == after.size && original.registerCount == patched.registerCount)
    val branch = before.indices.single { before[it].opcode != after[it].opcode }
    check(before[branch].opcode == Opcode.IF_NEZ && after[branch].opcode == Opcode.GOTO_16)
    val field = "${spec.value("controller")}->${spec.fieldName}:Z"
    check((before[branch - 1] as ReferenceInstruction).reference.toString() == field)
    for (index in before.indices) {
        check(before[index].codeUnits == after[index].codeUnits)
        check((before[index] as? ReferenceInstruction)?.reference == (after[index] as? ReferenceInstruction)?.reference)
        check((before[index] as? OffsetInstruction)?.codeOffset == (after[index] as? OffsetInstruction)?.codeOffset)
    }
    println("Task switch verified: one UI branch changed, registers and targets preserved")
}
