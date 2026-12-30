import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** Which patches count as having done nothing, whatever way they work, with the real patcher on a small app. */
class IdlePatchesTest {
    @TempDir
    lateinit var workDir: File

    @Test
    fun `finds the patches that did nothing, and only those`() {
        val apk = File(repoRoot(), "apks/nativecamera/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val stock = StockApk.read(apk)
        val types = stock.filter { c -> !AccessFlags.INTERFACE.isSet(c.accessFlags) && c.methods.any { it.implementation != null } && c.fields.any() }.map { it.type }
        fun app.morphe.patcher.patch.BytecodePatchContext.edit(type: String) =
            mutableClassDefBy(type).methods.first { it.implementation != null }.addInstruction(0, "nop")

        val shrugs = bytecodePatch(name = "shrugs") { execute { classDefByOrNull("Lno/Such;") } }
        val opens = bytecodePatch(name = "only looks") { execute { mutableClassDefBy(types[0]).apply { methods.size; fields.size } } }
        val idlePart = bytecodePatch { execute { classDefByOrNull("Lno/Such;") } }
        val hasIdlePart = bytecodePatch(name = "has an idle part") { dependsOn(idlePart); execute { } }
        val busyPart = bytecodePatch { execute { edit(types[1]) } }
        val hasBusyPart = bytecodePatch(name = "has a busy part") { dependsOn(busyPart) }
        val needed = bytecodePatch(name = "works, and another needs it") { execute { edit(types[2]) } }
        val needsNamed = bytecodePatch(name = "does nothing beside the one it needs") { dependsOn(needed); execute { } }
        // Two with a finalize block: the patcher reports both only after everything else.
        val late = bytecodePatch(name = "works at the end") { finalize { edit(types[3]) } }
        val lateShrugs = bytecodePatch(name = "shrugs at the end") { finalize { classDefByOrNull("Lno/Such;") } }
        val flags = bytecodePatch(name = "class flags") { execute { mutableClassDefBy(types[4]).let { it.setAccessFlags(it.accessFlags xor AccessFlags.FINAL.value) } } }
        val fieldFlags = bytecodePatch(name = "field flags") { execute { mutableClassDefBy(types[5]).fields.first().let { it.setAccessFlags(it.accessFlags xor AccessFlags.VOLATILE.value) } } }
        val opensManifest = resourcePatch(name = "only opens the manifest") { execute { document("AndroidManifest.xml").use { it.documentElement } } }
        val editsManifest = resourcePatch(name = "edits the manifest") { execute { document("AndroidManifest.xml").use { it.documentElement.setAttribute("probe", "1") } } }
        val opensAgain = resourcePatch(name = "opens the edited manifest") { dependsOn(editsManifest); execute { document("AndroidManifest.xml").use { it.documentElement } } }
        val readsLater = bytecodePatch(name = "looks after the change") { dependsOn(flags); execute { mutableClassDefBy(types[4]).apply { methods.size; fields.size; interfaces.size } } }
        val all: List<Patch> = listOf(shrugs, opens, hasIdlePart, hasBusyPart, needed, needsNamed, late, lateShrugs, flags, fieldFlags, readsLater, opensManifest, editsManifest, opensAgain)

        fun idleOf(name: String, patches: List<Patch>) = Patcher(PatcherConfig(apk, workDir.resolve(name), validate = true)).use { patcher ->
            patcher += patches.toSet()
            val watch = IdlePatches(patcher, workDir.resolve(name), stock)
            for (result in runBlocking { patcher.invoke(watch::starts).toList() }) assertTrue(result.exception == null, "${result.patch}: ${result.exception}")
            watch.among(patches)
        }
        // On its own: the first patch that asks for the manifest is the one the patcher unpacks it for.
        assertEquals(listOf("only opens the manifest"), idleOf("alone", listOf(opensManifest)))
        val idle = idleOf("out", all)
        assertEquals(setOf("shrugs", "only looks", "has an idle part", "does nothing beside the one it needs", "shrugs at the end",
            "looks after the change", "only opens the manifest", "opens the edited manifest"), idle.toSet())
    }
}
