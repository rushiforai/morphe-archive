import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.reandroid.apk.ApkModule
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import java.io.File
import java.util.zip.ZipFile

fun main(args: Array<String>) {
    val vendor = if (args.firstOrNull() == "--morphe8") "app.morphe" else "app.revanced"
    val file = File(args.dropWhile { it == "--morphe8" }.single())
    val apk = ApkModule.loadApkFile(file)
    val spec = try {
        VersionHookRegistry.requireProfile(apk.androidManifest.packageName.removeSuffix(".morphe"),
            apk.androidManifest.versionName).hooks.getValue(HookId.MICROG_RUNTIME_PERMISSIONS)
    } finally { apk.close() }
    val classes = ZipFile(file).use { zip ->
        zip.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*\\.dex")) }.flatMap { entry ->
            zip.getInputStream(entry).buffered().use {
                DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.toList()
            }.asSequence()
        }.associateBy { it.type }
    }
    val helper = "Lapp/geminipatch/extension/MicrogPermissions;"
    val dialog = helper.dropLast(1) + "\$PermissionDialog;"
    val refresh = "Lapp/geminipatch/extension/AccountRefresh;"
    check(classes.getValue(refresh).superclass == "Landroid/app/Fragment;")
    check(classes.getValue(helper).methods.single { it.name == "onCreate" }.implementation!!.instructions.any {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == refresh && ref.name == "install"
    }) { "Missing foreground account refresh" }
    val updates = "Lapp/geminipatch/extension/MicrogUpdates;"
    val updateDialog = updates.dropLast(1) + "\$UpdateDialog;"
    check(classes.getValue(updateDialog).superclass == "Landroid/app/DialogFragment;")
    check(classes.getValue(helper).methods.single { it.name == "onCreate" }.implementation!!.instructions.any {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == updates && ref.name == "check"
    }) { "Missing microG update check" }
    check(classes.containsKey(helper) && classes.containsKey(dialog)) { "Permission runtime not merged into APK" }
    check(classes.getValue(dialog).superclass == "Landroid/app/DialogFragment;")
    val method = classes.getValue(requireNotNull(spec.className)).methods.single { spec.matches(it) }
    val body = method.implementation!!.instructions.toList()
    val call = body.withIndex().single {
        val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == helper && ref.name == "onCreate"
    }
    check(call.value.opcode == Opcode.INVOKE_STATIC)
    val invoke = call.value as FiveRegisterInstruction
    val activityRegister = spec.integers["activityAlias"] ?: (method.implementation!!.registerCount - spec.int("thisParameterOffset"))
    check(invoke.registerCount == 1 && invoke.registerC == activityRegister)
    check(call.index > 0 && body[call.index - 1].opcode == Opcode.IPUT_BOOLEAN)
    check((body[call.index - 1] as ReferenceInstruction).reference.toString() ==
        "${spec.className}->${spec.fieldName}:${spec.fieldType}")
    check(body.none {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.name == "requestPermissions"
    }) { "Old unexplained startup request remains" }
    val config = "Lapp/geminipatch/extension/MicrogConfig;"
    // Auto mode initializes 7.x from DEX static values and selects 8.x in install().
    val strings = mutableSetOf<String>()
    classes[config]?.staticFields?.mapNotNullTo(strings) { (it.initialValue as? StringEncodedValue)?.value }
    for (type in listOfNotNull(helper, dialog, updates, updateDialog, refresh, config.takeIf { it in classes })) for (runtime in classes.getValue(type).methods) {
        val impl = runtime.implementation ?: continue
        for (instruction in impl.instructions) {
            val registers = when (instruction) {
                is RegisterRangeInstruction -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
                is FiveRegisterInstruction -> listOf(instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF, instruction.registerG).take(instruction.registerCount)
                is ThreeRegisterInstruction -> listOf(instruction.registerA, instruction.registerB, instruction.registerC)
                is TwoRegisterInstruction -> listOf(instruction.registerA, instruction.registerB)
                is OneRegisterInstruction -> listOf(instruction.registerA)
                else -> emptyList()
            }
            check(registers.all { it in 0 until impl.registerCount }) { "Invalid extension registers in $type->${runtime.name}" }
            val reference = (instruction as? ReferenceInstruction)?.reference
            if (reference is StringReference) strings.add(reference.string)
            if (reference is MethodReference) check(!reference.definingClass.startsWith("Lapp/morphe/patcher/")
                && !reference.definingClass.startsWith("Lkotlin/")) { "Patcher dependency leaked into app runtime" }
        }
    }
    check("android.permission.GET_ACCOUNTS" in strings)
    val providers = if (config in classes) listOf("app.revanced", "app.morphe") else listOf(vendor)
    for (provider in providers) check("$provider.gms.EXTENDED_ACCESS" in strings) { "Missing permission for $provider" }
    check("android.permission.READ_CONTACTS" !in strings)
    check("microG RE not found" in strings && "android.settings.APPLICATION_DETAILS_SETTINGS" in strings)
    check("https://api.github.com/repositories/725874642/releases?per_page=100" in strings)
    println("Permission setup verified: Activity alias, single startup hook, merged runtime and register bounds; no contact-reading request")
}
