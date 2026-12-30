import app.template.patches.soundhound.tabs.NAVIGATION_ACTIVITY
import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class SoundHoundInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Hide main tabs turns the chosen menu items invisible right after the bar is found`() {
        val root = repoRoot()
        val apk = File(root, "apks/soundhound/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Playlists is the default; History is added.
        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.melodis.midomiMusicIdentifier.freemium", version = "10.5.8",
            patchNames = setOf("Hide main tabs"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide main tabs" to mapOf("hideHistory" to true)),
        )

        val method = classes.single { it.type == NAVIGATION_ACTIVITY }.methods.single { it.name == "configureBottomNavigationView" }
        val stock = stockOf(method).instructions()
        val store = stock.indices.single { stock[it].opcode == Opcode.IPUT_OBJECT && stock[it].fieldRef()?.name == "bottomNavigationView" }
        val self = stockOf(method).implementation!!.registerCount - 1
        // Stock writes v0 right behind the insert and has not used v2 yet, so both are free here.
        assertEquals("move-result-object v0", stock[store + 2].code(), "v0 is not rewritten")
        assertTrue(stock.take(store + 1).none { Regex("\\bv2\\b").containsMatchIn(it.code()) }, "v2 is in use")
        assertEquals(3, self, "this")

        val patched = method.instructions()
        val ids = patched.filter { it.opcode == Opcode.CONST }.map { it.code().substringAfter('#').toInt() }
        assertEquals(2, ids.distinct().size, "Playlists and History")
        assertInserted(
            "bottom bar", method,
            mapOf(
                store + 1 to ids.flatMap { id ->
                    listOf(
                        "iget-object v0 v$self ${stock[store].fieldRef()}",
                        "invoke-virtual[0] Lcom/google/android/material/navigation/NavigationBarView;->getMenu()Landroid/view/Menu;",
                        "move-result-object v0",
                        "const v2 #$id",
                        "invoke-interface[0, 2] Landroid/view/Menu;->findItem(I)Landroid/view/MenuItem;",
                        "move-result-object v0",
                        "const/4 v2 #0",
                        "invoke-interface[0, 2] Landroid/view/MenuItem;->setVisible(Z)Landroid/view/MenuItem;",
                    )
                },
            ),
        )
        // The ids are the bar's own items: the click handler compares against fields that hold them.
        assertTrue(ids.all { it ushr 16 == 0x7f0a }, "item ids: $ids")
    }
}
