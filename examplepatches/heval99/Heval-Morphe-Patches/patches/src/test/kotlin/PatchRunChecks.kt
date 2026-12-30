import app.morphe.patcher.Patcher
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock
import org.junit.jupiter.api.Assertions.assertTrue
import org.w3c.dom.Node
import java.io.File
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

// Checks applyPatches makes after every patch run, so that every app has them without asking.

private const val EXTENSION = "Lapp/template/extension/"

/**
 * What Android would refuse in the code the patches wrote, one line each. The registers of every changed method have to hold
 * what they are used as; every name in the inserted instructions has to exist, be open to its caller and be asked the right
 * way. Our own extension classes are checked whole, because patches fill in their stubs. What the stock method does too is
 * not the patch's.
 */
internal fun refusedByAndroid(patched: List<ClassDef>, changed: List<ChangedMethod>): List<String> {
    // Android uses its own class before an app's copy of it (R8 leaves an empty android.app.AppComponentFactory in some apps).
    val byType = patched.filter { !it.type.startsWith("Landroid/") && !it.type.startsWith("Ljava/") || !Platform.has(it.type) }.associateBy { it.type }
    val types = RegisterTypes(byType)
    val references = References(byType)
    fun names(method: Method, at: Iterable<Int>): List<String> {
        val insns = method.instructions()
        return at.mapNotNull { i -> references.problem(method.definingClass, insns[i])?.let { "${method.definingClass}->${method.name} #$i ${insns[i].opcode.name}: $it" } }
    }
    val position = Regex(" #\\d+ ")
    val ours = patched.filter { it.type.startsWith(EXTENSION) }.flatMap { it.methods }.filter { it.implementation != null }
    // An extension arrives whole, so one patch alone also brings the classes of the others, with the settings screen they
    // ask missing. Only the ones the app gets to have to find it.
    val reached = reachedFrom(changed.map { it.method }.filterNot { it.definingClass.startsWith(EXTENSION) }, byType)
    fun ownNames(method: Method): List<String> {
        val insns = method.instructions()
        val at = if (method.definingClass in reached) insns.indices.toList() else insns.indices.filter { i -> insns[i].ownClass().let { it == null || it in byType } }
        return names(method, at)
    }
    return changed.parallelStream().map { change ->
        val registers = types.problems(change.method)
        val stocks = if (registers.isEmpty() || change.stock == null) mutableListOf() else types.problems(change.stock).map { it.replace(position, " ") }.toMutableList()
        registers.filterNot { stocks.remove(it.replace(position, " ")) } + names(change.method, change.inserted.flatten())
    }.toList().flatten() + ours.parallelStream().map { types.problems(it) + ownNames(it) }.toList().flatten()
}

/** The class of ours an instruction names. */
private fun Instruction.ownClass(): String? = when (val reference = (this as? ReferenceInstruction)?.reference) {
    is MethodReference -> reference.definingClass
    is FieldReference -> reference.definingClass
    is TypeReference -> reference.type.trimStart('[')
    else -> null
}?.takeIf { it.startsWith(EXTENSION) }

/** Our classes that [methods] name, and the ones those name in turn. */
private fun reachedFrom(methods: List<Method>, byType: Map<String, ClassDef>): Set<String> {
    val reached = HashSet<String>()
    val queue = ArrayDeque(methods)
    while (queue.isNotEmpty()) {
        for (type in queue.removeFirst().instructions().mapNotNull { it.ownClass() }) if (reached.add(type)) byType[type]?.methods?.forEach { queue += it }
    }
    return reached
}

internal fun assertAndroidAccepts(patched: List<ClassDef>, changed: List<ChangedMethod>) {
    val problems = refusedByAndroid(patched, changed)
    assertTrue(problems.isEmpty(), "Android would refuse ${problems.size} instructions the patches wrote:\n${problems.take(10).joinToString("\n")}")
}

/** Screens of ours that a Root Mount install really cannot open, with the reason. */
private val WITHOUT_MOUNT_HOST = mapOf(
    "app.template.extension.shazam.SpotifyRedirectReceiverActivity" to
        "the browser opens it by its link, which only a manifest entry can offer; a host answers for screens the app itself starts",
)

/**
 * A mount install keeps the stock manifest, so an activity a patch adds there does not exist for Android (#222, #289). It
 * needs a host: the component factory the stock manifest names asks one of our classes which screen to make for a stock
 * activity's name, and what it answers has to be this very screen.
 */
internal fun assertAddedActivitiesHosted(apk: File, patchedApk: File, patched: List<ClassDef>) {
    fun manifest(file: File) = ZipFile(file).use { zip ->
        val manifest = zip.getInputStream(zip.getEntry("AndroidManifest.xml")).use(AndroidManifestBlock::load)
        val application = manifest.applicationElement
        val names = listOf("activity", "activity-alias").flatMap { manifest.listApplicationElementsByTag(it) }
            .mapNotNull { it.searchAttributeByName("name")?.valueString }
        names.toSet() to application?.searchAttributeByName("appComponentFactory")?.valueString
    }
    val (stockActivities, factoryName) = manifest(apk)
    val added = manifest(patchedApk).first - stockActivities - WITHOUT_MOUNT_HOST.keys
    if (added.isEmpty()) return
    val factory = patched.firstOrNull { it.type == "L${factoryName?.replace('.', '/')};" }
    val asked = factory?.methods?.filter { it.name == "instantiateActivity" }.orEmpty().flatMap { it.instructions() }
        .mapNotNull { it.methodRef() }.filter { it.definingClass.startsWith(EXTENSION) && it.name == "className" }.map { it.definingClass }.toSet()
    val known = patched.filter { it.type in asked }.flatMap { host -> host.methods.filter { it.name == "className" } + host.methods.filter { it.name == "<clinit>" } }.flatMap { it.instructions() }
        .mapNotNull { insn -> insn.stringRef() ?: insn.typeRef()?.removeSurrounding("L", ";")?.replace('/', '.') }.toSet()
    val unhosted = added - known
    assertTrue(
        unhosted.isEmpty(),
        "$unhosted are only in the manifest: a Root Mount install cannot open them. Give them a mount host (addMountHostFactory).",
    )
}

/** Counts every edit of a method or an instruction in this process: the patcher's own counter, which it does not offer. */
private fun codeEdits(): Long {
    val stamps = Class.forName("app.morphe.patcher.util.proxy.mutableTypes.ChangeStamps")
    return stamps.getMethod("getCurrent").invoke(stamps.getField("INSTANCE").get(null)) as Long
}

private fun Any.hidden(field: String): Any? = javaClass.getDeclaredField(field).apply { isAccessible = true }.get(this)

/**
 * The classes of the app that patches opened and whose own properties (flags, parent, interfaces, fields, the flags of the
 * methods) are not the stock ones, with what they are now. [codeEdits] does not count those. What nobody read yet stays unread
 * and counts as stock, so that reading it later changes nothing here.
 */
private fun reshapedClasses(patcher: Patcher, stock: Map<String, ClassDef>): Map<String, String> {
    val context = patcher.context.javaClass.getMethod("getBytecodeContext\$morphe_patcher").invoke(patcher.context)
    val opened = (context.hidden("classes") ?: return emptyMap()).hidden("mutableWrappers") as Collection<*>
    fun shape(c: ClassDef, interfaces: ClassDef, fields: ClassDef, methods: ClassDef) = listOf(
        c.accessFlags, c.superclass, interfaces.interfaces.toList(),
        fields.fields.map { "${it.accessFlags} ${it.name} ${it.type}" }.sorted(),
        methods.methods.map { "${it.accessFlags} ${it.name} ${it.parameterTypes.joinToString("")} ${it.returnType}" }.sorted(),
    ).toString()
    return opened.mapNotNull { wrapper ->
        val now = wrapper!!.javaClass.getMethod("getClassDef").invoke(wrapper) as? MutableClass ?: return@mapNotNull null
        val before = stock[now.type] ?: return@mapNotNull null
        fun source(part: String) = if ((now.hidden(part) as Lazy<*>).isInitialized()) now else before
        shape(now, source("_interfaces\$delegate"), source("_fields\$delegate"), source("methodsDelegate"))
            .takeIf { it != shape(before, before, before, before) }?.let { now.type to it }
    }.toMap()
}

/** Whether two manifests say the same; the patcher writes the file again whenever a patch only opened it. */
private fun sameManifest(a: ByteArray, b: ByteArray): Boolean {
    if (a.contentEquals(b)) return true
    fun parse(bytes: ByteArray) = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(bytes.inputStream()).documentElement.apply { dropBlanks() }
    return parse(a).isEqualNode(parse(b))
}

private fun Node.dropBlanks() {
    generateSequence(firstChild) { it.nextSibling }.toList().forEach { child ->
        if (child.nodeType == Node.TEXT_NODE && child.nodeValue.isBlank()) removeChild(child) else child.dropBlanks()
    }
}

/**
 * Which patches ran without doing anything: a patch that looks for its place and shrugs when it is gone is "applied" all the
 * same. Give [starts] to [Patcher.invoke], which calls it before every patch, before the unnamed ones too and once more before
 * a patch's finalize block; what happens until the next call is that patch's work. One silent step beside others that work is
 * not seen: that needs an assertion of its own (Listonic's ad start-up, 24 November). Nor is a patch that opens another file
 * than the manifest and writes it back as it was.
 */
internal class IdlePatches(private val patcher: Patcher, private val workDir: File, stock: List<ClassDef>) {
    private val stock = stock.associateBy { it.type }
    private val worked = HashSet<Patch>()
    private var running: Patch? = null
    private var edits = 0L
    private var shapes = emptyMap<String, String>()
    private var began = 0L
    private var manifests = emptyMap<File, ByteArray>()

    fun starts(patch: Patch) {
        note()
        running = patch
        if (patch !is ResourcePatch) return
        // The patcher unpacks the manifest when a patch first asks for it: do that before, so that asking is no work.
        val resources = patcher.context.javaClass.getMethod("getResourceContext\$morphe_patcher").invoke(patcher.context) as ResourcePatchContext
        val manifest = resources.get("AndroidManifest.xml", false)
        manifests = manifests + (manifest.canonicalFile to manifest.readBytes())
        began = System.currentTimeMillis()
    }

    /** Whether the patch that ran until now changed code, a class or a file. Dex files are the patcher's: it unpacks them, and extensions. */
    private fun note() {
        val editsNow = codeEdits()
        val shapesNow = reshapedClasses(patcher, stock)
        val written = workDir.walkTopDown().filter { it.isFile && it.extension != "dex" && it.lastModified() >= began }.map { it.canonicalFile }.toList()
        val manifestsNow = manifests + written.filter { it.name == "AndroidManifest.xml" }.associateWith { it.readBytes() }
        running?.let { patch ->
            val changed = written.any { file -> manifests[file]?.let { !sameManifest(it, manifestsNow.getValue(file)) } ?: true }
            if (editsNow != edits || shapesNow != shapes || changed) worked += patch
        }
        manifests = manifestsNow
        edits = editsNow
        shapes = shapesNow
        began = System.currentTimeMillis()
    }

    /** Neither [patch] nor an unnamed patch it is made of changed anything. */
    private fun isIdle(patch: Patch): Boolean = patch !in worked && patch.dependencies.all { it.name != null || isIdle(it) }

    /** The names of those of [patches] that did nothing; to be asked when all have run. */
    fun among(patches: Iterable<Patch>): List<String> {
        note()
        running = null
        return patches.filter(::isIdle).map { "${it.name}" }
    }

    fun assertNoneAmong(patches: Iterable<Patch>) {
        val idle = among(patches)
        assertTrue(idle.isEmpty(), "$idle ran without changing any code or file: they no longer find their place")
    }
}
