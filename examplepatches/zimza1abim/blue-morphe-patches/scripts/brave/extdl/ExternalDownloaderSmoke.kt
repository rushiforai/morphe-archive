import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.dex.SdkDexVerifier
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking

private const val RUNTIME = "Lapp/fontism/extension/brave/BraveExternalDownloader;"
private const val DOWNLOAD_SERVICE = "Lorg/chromium/chrome/browser/download/DownloadManagerService;"
private const val DOWNLOAD_CONTROLLER = "Lorg/chromium/chrome/browser/download/DownloadController;"
private const val CONTEXT_MENU_PARAMS =
    "Lorg/chromium/components/embedder_support/contextmenu/ContextMenuParams;"
private const val ACTIVITY_CLASS = "app.fontism.extension.brave.BraveExternalDownloaderActivity"

private var failures = 0

private fun check(name: String, condition: Boolean, detail: String = "") {
    if (condition) {
        println("PASS $name")
    } else {
        failures++
        println("FAIL $name $detail")
    }
}

private fun ClassDef.method(name: String, params: List<String>, returnType: String) = methods.singleOrNull {
    it.name == name && it.returnType == returnType && it.parameterTypes.map(CharSequence::toString) == params
}

private fun invokeReference(invocation: ReferenceInstruction?): MethodReference? =
    invocation?.reference as? MethodReference

private fun Method.firstInvoke(): MethodReference? =
    implementation?.instructions?.firstOrNull { it is ReferenceInstruction }?.let {
        invokeReference(it as ReferenceInstruction)
    }

/**
 * Applies "Brave external downloader" to an original Brave APK and asserts the hooks, the symbol
 * table and the settings resources the runtime relies on. Args: apk, mpp, output, sdk.
 */
fun main(args: Array<String>) = runBlocking {
    val output = File(args[2]).apply { mkdirs() }
    val selected = loadPatchesFromJar(setOf(File(args[1])))
        .single { it.name == "Brave external downloader" }
    Patcher(PatcherConfig(
        apkFile = File(args[0]),
        temporaryFilesPath = File(output, "work"),
        verifier = SdkDexVerifier(File(args[3]), "36.0.0"),
    )).use { patcher ->
        patcher += setOf(selected)
        patcher().collect { result ->
            println("PATCH ${result.patch.name}: ${result.exception ?: "OK"}")
            result.exception?.let { throw it }
        }
        val result = patcher.get()
        val classes = mutableMapOf<String, ClassDef>()
        result.dexFiles?.forEach { dex ->
            val file = File(output, dex.name)
            file.outputStream().use { dex.stream.copyTo(it) }
            DexFileFactory.loadDexFile(file, Opcodes.getDefault()).classes.forEach { classes[it.type] = it }
        }

        val created = classes[DOWNLOAD_SERVICE]?.method("onDownloadItemCreated", listOf("Lorg/chromium/chrome/browser/download/DownloadItem;"), "V")
        check("onDownloadItemCreated hooked", created?.firstInvoke()?.let {
            it.definingClass == RUNTIME && it.name == "onCreated"
        } == true)

        val enqueue = classes[DOWNLOAD_CONTROLLER]?.method(
            "enqueueAndroidDownloadManagerRequest",
            listOf(
                "Lorg/chromium/url/GURL;", "Ljava/lang/String;", "Ljava/lang/String;",
                "Ljava/lang/String;", "Ljava/lang/String;", "Lorg/chromium/url/GURL;",
            ),
            "V",
        )
        check("enqueueAndroidDownloadManagerRequest hooked", enqueue?.firstInvoke()?.let {
            it.definingClass == RUNTIME && it.name == "onAndroidDownload"
        } == true)

        val downloadsPage = classes[DOWNLOAD_SERVICE]?.method(
            "openDownloadsPage",
            listOf("Lorg/chromium/chrome/browser/profiles/OtrProfileId;", "I"),
            "V",
        )
        check("openDownloadsPage hooked", downloadsPage?.firstInvoke()?.let {
            it.definingClass == RUNTIME && it.name == "skipDownloadsPage"
        } == true)

        val duplicate = classes["Lorg/chromium/chrome/browser/download/DuplicateDownloadDialogBridge;"]
            ?.methods?.singleOrNull { it.name == "showDialog" }
        check("duplicate download prompt hooked", duplicate?.firstInvoke()?.let {
            it.definingClass == RUNTIME && it.name == "acceptDuplicate"
        } == true)

        val menuHooks = classes.values.filter { classDef ->
            classDef.fields.any { it.type == CONTEXT_MENU_PARAMS } && classDef.methods.any { method ->
                method.parameterTypes.map(CharSequence::toString) == listOf("I") && method.returnType == "Z" &&
                    method.firstInvoke()?.let { it.definingClass == RUNTIME && it.name == "onContextMenu" } == true
            }
        }
        check("context menu click hooked", menuHooks.size == 1, "matches=${menuHooks.map { it.type }}")

        val symbols = classes[RUNTIME]?.method("symbols", emptyList(), "Ljava/lang/String;")
            ?.implementation?.instructions?.firstOrNull { it is ReferenceInstruction }
            ?.let { ((it as ReferenceInstruction).reference as? StringReference)?.string }.orEmpty()
        val table = symbols.split(';').mapNotNull {
            val split = it.indexOf('=')
            if (split > 0) it.substring(0, split) to it.substring(split + 1) else null
        }.toMap()
        val required = listOf(
            "gurlSpec", "infoFileName", "infoUrl", "infoMime", "infoTotalBytes", "infoOtr",
            "infoState", "infoReferrer", "infoTransient", "infoContentId", "itemAndroid", "itemInfo",
            "contentIdClass", "cancelMethod", "pauseMethod", "resumeMethod", "factoryClass", "factoryMethod",
            "cmPage", "cmLink", "cmUnfiltered", "cmSrc",
        )
        check("symbol table complete", required.all { table[it].orEmpty().isNotEmpty() }, "symbols=$symbols")

        val root = File(output, "work/apk")
        val manifest = File(root, "AndroidManifest.xml").readText()
        check("settings activity declared", manifest.contains(ACTIVITY_CLASS))
        val preferences = File(root, "resources").walkTopDown().filter {
            it.isFile && it.extension == "xml" &&
                it.readText().contains("android:key=\"brave_external_downloader\"")
        }.toList()
        check("download settings preferences added", preferences.size == 1, "files=${preferences.map { it.name }}")
        val strings = File(root, "resources").walkTopDown().filter {
            it.isFile && it.extension == "xml" && it.readText().contains("brave_external_downloader_keep")
        }.toList()
        check("picker strings added", strings.isNotEmpty())
        println(if (failures == 0) "BRAVE_EXTDL_SMOKE_OK" else "BRAVE_EXTDL_SMOKE_FAILED $failures")
        if (failures != 0) throw IllegalStateException("Brave external downloader smoke failed")
    }
}
