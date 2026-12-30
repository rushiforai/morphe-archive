import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val EXT = "Lapp/template/extension/chromiumdownloads/ExternalDownloads;"
private const val DOWNLOAD_INFO = "Lorg/chromium/chrome/browser/download/DownloadInfo;"
private const val DOWNLOAD_SERVICE = "Lorg/chromium/chrome/browser/download/DownloadManagerService;"
private const val CHROME_APP = "Lorg/chromium/chrome/browser/base/SplitChromeApplication;"

/**
 * "External download manager" on Brave 1.101.68 and Lemur Browser 2.7.6.049: the application records the resumed
 * activity, createDownloadInfo hands all 23 arguments (27 registers) to the extension, onDownloadItemCreated and
 * onDownloadItemUpdated tell the extension, the extension's spec getter names the method the factory itself uses for
 * the URL, and each stock body follows unchanged.
 */
class ChromiumDownloadsSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.shape(): String = buildString {
        append(opcode.name)
        if (this@shape is ReferenceInstruction) append(' ').append(reference.toString())
        if (this@shape is NarrowLiteralInstruction) append(' ').append(narrowLiteral)
    }

    private fun method(classes: List<ClassDef>, type: String, name: String): Method =
        classes.single { it.type == type }.methods.single { it.name == name }

    private fun insns(m: Method) = m.implementation!!.instructions.toList()

    private fun ref(i: Instruction) = (i as ReferenceInstruction).reference as MethodReference

    private fun check(apkPath: String, pkg: String, version: String) {
        val root = repoRoot()
        val apk = File(root, apkPath)
        assumeTrue(apk.exists(), "skipping: ${apk.path} not present")
        val classes = applyPatches(
            apk = apk,
            workDir = File(workDir, pkg),
            pkg = pkg,
            version = version,
            patchNames = setOf("External download manager"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val stock = patchedApkClasses(apk)

        // 1. Application.onCreate
        val onCreate = insns(method(classes, CHROME_APP, "onCreate"))
        val onCreateStock = insns(method(stock, CHROME_APP, "onCreate"))
        assertEquals(Opcode.INVOKE_STATIC_RANGE, onCreate[0].opcode, "$pkg: onCreate hook")
        assertEquals("$EXT->onApplicationCreate(Landroid/app/Application;)V", ref(onCreate[0]).toString(), "$pkg: onCreate target")
        val appRegs = method(classes, CHROME_APP, "onCreate").implementation!!.registerCount
        assertEquals(appRegs - 1, (onCreate[0] as RegisterRangeInstruction).startRegister, "$pkg: onCreate passes p0")
        assertEquals(onCreateStock.map { it.shape() }, onCreate.drop(1).map { it.shape() }, "$pkg: onCreate stock body")

        // 2. createDownloadInfo: all arguments, p0 .. p26
        val createMethod = method(classes, DOWNLOAD_INFO, "createDownloadInfo")
        val create = insns(createMethod)
        val createStock = insns(method(stock, DOWNLOAD_INFO, "createDownloadInfo"))
        val call = create[0] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, create[0].opcode, "$pkg: capture hook")
        assertEquals(27, call.registerCount, "$pkg: capture takes 27 registers")
        assertEquals(createMethod.implementation!!.registerCount - 27, call.startRegister, "$pkg: capture starts at p0")
        val target = ref(create[0])
        assertEquals(EXT, target.definingClass)
        assertEquals("capture", target.name)
        assertEquals(23, target.parameterTypes.size, "$pkg: capture arity")
        val types = target.parameterTypes.map(CharSequence::toString)
        assertEquals(listOf(3, 7, 14, 15), types.indices.filter { types[it] == "Ljava/lang/Object;" }, "$pkg: Chromium types passed as Object")
        assertEquals(createStock.map { it.shape() }, create.drop(1).map { it.shape() }, "$pkg: createDownloadInfo stock body")

        // 3. onDownloadItemCreated
        val created = insns(method(classes, DOWNLOAD_SERVICE, "onDownloadItemCreated"))
        val createdStock = insns(method(stock, DOWNLOAD_SERVICE, "onDownloadItemCreated"))
        assertEquals("$EXT->onItemCreated()V", ref(created[0]).toString(), "$pkg: item hook")
        assertEquals(createdStock.map { it.shape() }, created.drop(1).map { it.shape() }, "$pkg: onDownloadItemCreated stock body")
        val updated = insns(method(classes, DOWNLOAD_SERVICE, "onDownloadItemUpdated"))
        val updatedStock = insns(method(stock, DOWNLOAD_SERVICE, "onDownloadItemUpdated"))
        assertEquals("$EXT->onItemUpdated()V", ref(updated[0]).toString(), "$pkg: update hook")
        assertEquals(updatedStock.map { it.shape() }, updated.drop(1).map { it.shape() }, "$pkg: onDownloadItemUpdated stock body")

        // 4. The spec getter the extension calls is the one the factory calls on the URL.
        val specName = ref(createStock.first { it.opcode == Opcode.INVOKE_VIRTUAL }).name
        val getter = insns(method(classes, EXT, "specGetter"))
        assertEquals(Opcode.CONST_STRING_JUMBO, getter[0].opcode, "$pkg: spec getter not rewritten")
        assertEquals(specName, ((getter[0] as ReferenceInstruction).reference as StringReference).string, "$pkg: spec getter name")
        assertEquals(Opcode.RETURN_OBJECT, getter[1].opcode)

        // The extension's capture method exists with exactly that descriptor.
        assertTrue(classes.single { it.type == EXT }.methods.any { m ->
            m.name == "capture" && m.parameterTypes.map(CharSequence::toString) == types
        }, "$pkg: extension capture descriptor mismatch")
    }

    @Test
    fun `Brave hands new downloads to the chooser`() = check("apks/brave/base.apk", "com.brave.browser", "1.101.68")

    @Test
    fun `Lemur hands new downloads to the chooser`() = check("apks/lemurbrowser/base.apk", "com.lemurbrowser.exts", "2.7.6.049")
}
