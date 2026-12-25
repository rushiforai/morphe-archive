import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.reandroid.apk.ApkModule
import java.io.File
import java.util.zip.ZipFile

fun main(args: Array<String>) {
    val original = File(args[0])
    val apk = ApkModule.loadApkFile(original)
    val spec = try {
        val manifest = apk.androidManifest
        VersionHookRegistry.requireProfile(manifest.packageName, manifest.versionName).hooks.getValue(HookId.GEMINI_VOICE_LANGUAGES)
    } finally {
        apk.close()
    }
    fun method(file: File): Method = ZipFile(file).use { zip ->
        zip.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*\\.dex")) }.flatMap { entry ->
            zip.getInputStream(entry).buffered().use {
                DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.filter { c -> c.type == spec.className }
            }.asSequence()
        }.flatMap { it.methods }.single { spec.matches(it) }
    }
    val before = method(original).implementation!!
    val after = method(File(args[1])).implementation!!
    check(before.registerCount == after.registerCount)
    val code = after.instructions.toList()
    val calls = code.indices.filter {
        (code[it] as? ReferenceInstruction)?.reference?.toString() ==
            "Lapp/geminipatch/extension/VoiceLanguages;->extend(Ljava/lang/Object;)Ljava/lang/Object;"
    }
    check(calls.size == spec.expectedMatches && code.count { it.opcode == Opcode.RETURN_OBJECT } == calls.size)
    for (index in calls) {
        val call = code[index] as RegisterRangeInstruction
        check(code[index].opcode == Opcode.INVOKE_STATIC_RANGE && call.registerCount == 1)
        check(code[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT && code[index + 2].opcode == Opcode.RETURN_OBJECT)
        check((1..2).all { (code[index + it] as OneRegisterInstruction).registerA == call.startRegister })
    }
    check(code.filterIndexed { i, _ -> i !in calls && i - 1 !in calls }.map { it.opcode } ==
        before.instructions.map { it.opcode }) { "Voice language hook changed other instructions" }
    println("Voice language hook verified: ${calls.size} result")
}
