import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.reandroid.apk.ApkModule
import java.io.File
import java.util.zip.ZipFile

fun main(args: Array<String>) {
    val original = File(args[0])
    val patched = File(args[1])
    val apk = ApkModule.loadApkFile(original)
    val spec = try {
        val manifest = apk.androidManifest
        VersionHookRegistry.requireProfile(manifest.packageName, manifest.versionName)
            .hooks.getValue(HookId.CONVERSATION_UPDATE_WARNING)
    } finally {
        apk.close()
    }
    val history = "${spec.className}->${spec.methodName}${spec.methodDescriptor}"
    val receivers = listOf(history) + spec.methodSignatures

    fun methods(file: File): Map<String, Method> = ZipFile(file).use { zip ->
        zip.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*\\.dex")) }
            .flatMap { entry ->
                zip.getInputStream(entry).buffered().use {
                    DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.toList()
                }.asSequence()
            }
            .filter { owner -> receivers.any { it.substringBefore("->") == owner.type } }
            .flatMap { it.methods.asSequence() }
            .associateBy { it.toString() }
    }

    val before = methods(original)
    val after = methods(patched)
    val objectType = "Ljava/lang/Object;"
    for (receiver in receivers) {
        val body = checkNotNull(after.getValue(receiver).implementation)
        val vanilla = checkNotNull(before.getValue(receiver).implementation)
        val instructions = body.instructions.toList()
        check(body.registerCount == vanilla.registerCount) { "Conversation hook changed the receiver registers" }
        val owner = receiver.substringBefore("->")
        val helper = "$owner->morpheFilterConversationUpdate($objectType)$objectType"
        val call = instructions.first() as RegisterRangeInstruction
        check(call.opcode == Opcode.INVOKE_STATIC_RANGE && call.registerCount == 1 &&
            call.startRegister == body.registerCount - 1 &&
            (call as ReferenceInstruction).reference.toString() == helper)
        check(instructions[1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val inserted = if (receiver == history) 2 else 3
        if (receiver != history) {
            val cast = instructions[2] as ReferenceInstruction
            check(cast.opcode == Opcode.CHECK_CAST && cast.reference.toString() == spec.value("replyResponse"))
        }
        check(instructions.drop(inserted).map { it.opcode } == vanilla.instructions.map { it.opcode })
        val helperRefs = after.getValue(helper).implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
        check(helperRefs.any { it.startsWith("Lapp/geminipatch/extension/ConversationUpdateCompatibility;->filter(") })
    }
    println("Conversation update hooks verified: one history receiver and ${spec.methodSignatures.size} reply wrappers")
}
