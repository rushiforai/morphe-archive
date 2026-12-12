import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.reandroid.apk.ApkModule
import com.reandroid.arsc.chunk.xml.ResXmlElement
import java.io.File
import java.util.zip.ZipFile

/** Pass an expected MPP version, then APKs. --anchor-only checks archived launcher targets only. */
fun main(args: Array<String>) {
    require(args.size > 1)
    val expected = args.first()
    val anchorOnly = expected == "--anchor-only"
    for (path in args.drop(1)) {
        val file = File(path)
        val apk = ApkModule.loadApkFile(file)
        val profile = try {
            val manifest = apk.androidManifest
            val pkg = manifest.packageName
            check(pkg.endsWith(".morphe"))
            if (!anchorOnly) {
                val application = manifest.manifestElement.getElements("application").asSequence().single() as ResXmlElement
                val stamp = application.getElements("meta-data").asSequence().map { it as ResXmlElement }.single {
                    it.searchAttributeByName("name")?.dataAsString == "app.geminipatch.MPP_VERSION"
                }
                check(stamp.searchAttributeByName("value")?.dataAsString == expected) { "MPP version mismatch in $file" }
            }
            VersionHookRegistry.requireProfile(pkg.removeSuffix(".morphe"), manifest.versionName)
        } finally { apk.close() }
        if (profile.packageName == "com.google.android.apps.bard") {
            val spec = profile.hooks.getValue(HookId.GEMINI_TARGET_REDIRECT)
            ZipFile(file).use { zip ->
                val classes = zip.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*[.]dex")) }
                    .flatMap { entry -> zip.getInputStream(entry).buffered().use {
                        DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.toList()
                    } }.associateBy { it.type }
                val method = classes.getValue(requireNotNull(spec.className)).methods.single { spec.matches(it) }
                val code = requireNotNull(method.implementation)
                check(code.registerCount >= 2 && method.accessFlags and 8 == 0)
                if (!anchorOnly) {
                    val entry = code.instructions.first()
                    check(entry.opcode == Opcode.INVOKE_STATIC_RANGE)
                    val range = entry as RegisterRangeInstruction
                    check(range.registerCount == 1 && range.startRegister == code.registerCount - 2)
                    val ref = (entry as ReferenceInstruction).reference as MethodReference
                    check(ref.definingClass == "Lapp/geminipatch/extension/PatchPair;" && ref.name == "check")
                    check(classes.getValue(ref.definingClass).methods.any { it.name == ref.name })
                }
            }
        } else check(!anchorOnly && profile.packageName == "com.google.android.googlequicksearchbox")
        println("$expected verified for ${profile.versionName}")
    }
}
