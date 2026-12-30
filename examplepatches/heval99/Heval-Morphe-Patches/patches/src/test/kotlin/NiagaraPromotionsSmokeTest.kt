import app.template.patches.niagara.misc.HIDDEN_HOME_TILES
import app.template.patches.niagara.misc.HOME_TILES
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class NiagaraPromotionsSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Hide promotions keeps the listed tiles off the home screen`() {
        assertEquals(true, app.template.patches.niagara.misc.hidePromotionsPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/niagara/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "bitpit.launcher", version = "1.16.42",
            patchNames = setOf("Hide promotions", "Fix home screen numbers tile", "Enable Premium", "Disable telemetry", "Custom weather provider"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        val names = classes.theMethod("tile names") { it.name == "<clinit>" && it.strings().containsAll(listOf("discovery_channel_survey", "price_changes")) }
        val tile = names.definingClass
        assertEquals("Ljava/lang/Enum;", classes.single { it.type == tile }.superclass, "the tiles are an enum")

        // The one method that adds or removes a tile asks the extension first.
        val update = classes.theMethod("tile update") { method ->
            method.returnType == "V" && method.params().let { it.size == 2 && it[0] == tile } &&
                method.instructions().firstOrNull { it.opcode == Opcode.INVOKE_INTERFACE }?.methodRef()
                    ?.let { it.definingClass == method.params()[1] && it.returnType == "Z" && it.params() == listOf(tile) } == true
        }
        val self = update.implementation!!.registerCount - 3
        assertTrue(0 !in stockOf(update).liveRegistersAt(0) && self > 0, "v0 is in use at the start")
        assertInserted(
            "tile update", update,
            mapOf(0 to listOf("invoke-static[${self + 1}] $HOME_TILES->isHidden(Ljava/lang/Enum;)Z", "move-result v0", "if-eqz v0", "return-void")),
            takesJumps = false,
        )
        assertEquals(4, branchTargetOf(update.instructions(), 2), "a tile that stays runs the stock code")

        // The extension knows the names the patch checked, and only those.
        val extension = classes.single { it.type == HOME_TILES }
        val hidden = extension.methods.single { it.name == "<clinit>" }.strings()
        assertEquals(HIDDEN_HOME_TILES.toSet(), hidden.toSet(), "the names in the extension")
        assertEquals(emptyList<String>(), HIDDEN_HOME_TILES - names.strings().toSet(), "names the app does not have")
        val isHidden = extension.method("isHidden", listOf("Ljava/lang/Enum;"))
        assertTrue(isHidden.isStatic() && AccessFlags.PUBLIC.isSet(isHidden.accessFlags) && isHidden.returnType == "Z", "isHidden is not public static")
    }
}
