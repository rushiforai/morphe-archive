import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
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
    val flag = before.indices.single {
        (before[it] as? ReferenceInstruction)?.reference?.toString() == spec.anchorStrings.single()
    }
    val changed = before.indices.single { before[it].opcode != after[it].opcode }
    check(changed in (flag + 4)..(flag + 5))
    check(before[changed].opcode == Opcode.MOVE_RESULT)
    check(after[changed].opcode == Opcode.CONST_4 && (after[changed] as WideLiteralInstruction).wideLiteral == 1L)
    check((before[changed] as OneRegisterInstruction).registerA == (after[changed] as OneRegisterInstruction).registerA)
    for (index in before.indices) {
        check(before[index].codeUnits == after[index].codeUnits)
        check((before[index] as? ReferenceInstruction)?.reference == (after[index] as? ReferenceInstruction)?.reference)
        check((before[index] as? OffsetInstruction)?.codeOffset == (after[index] as? OffsetInstruction)?.codeOffset)
    }
    println("Task mode verified: shared feature reader changed, branch targets preserved")
}
