import app.template.patches.shazam.history.EXPORT_EXTENSION
import app.template.patches.shazam.history.EXPORT_ROW_KEY
import app.template.patches.shazam.history.EXPORT_SONG_HISTORY
import app.template.patches.shazam.history.GENERAL_CATEGORY
import app.template.patches.shazam.history.GENERAL_SETTINGS
import app.template.patches.shazam.history.LIBRARY_COLUMNS
import app.template.patches.shazam.history.PREFERENCE
import app.template.patches.shazam.history.SETTINGS_FRAGMENT
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class ShazamHistorySmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Export song history adds a settings row, handles its tap and reads tables the app has`() {
        assertEquals(false, app.template.patches.shazam.history.exportSongHistoryPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/shazam/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.shazam.android", version = "17.3.0-261203",
            patchNames = setOf(EXPORT_SONG_HISTORY),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }

        // The row: one plain Preference, last in "Shazam preferences".
        val views = decodedViews(workDir, "xml", GENERAL_SETTINGS)
        val row = views.single { it.getAttribute("android:key") == EXPORT_ROW_KEY }
        assertEquals("Preference", row.tagName, "the row")
        assertEquals("Export song history", row.getAttribute("android:title"), "the row's title")
        val category = row.parentNode as org.w3c.dom.Element
        assertEquals(GENERAL_CATEGORY, category.getAttribute("android:key"), "the row's category")
        assertEquals(row, category.children("*").last(), "the row's place")

        // The tap: the row's own key goes to the extension and is handled, any other row runs the whole stock method.
        val tap = byType.getValue(SETTINGS_FRAGMENT).method("onPreferenceTreeClick", listOf(PREFERENCE))
        val self = tap.implementation!!.registerCount - 2
        val stock = stockOf(tap).instructions()
        val key = stock.first { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == PREFERENCE }
        val getActivity = tap.instructions()[5].methodRef()!!
        assertInserted(
            "row tap", tap,
            mapOf(
                0 to listOf(
                    "iget-object v0 v${self + 1} ${key.fieldRef()}", "const-string v1 $EXPORT_ROW_KEY",
                    "invoke-virtual[1, 0] Ljava/lang/String;->equals(Ljava/lang/Object;)Z", "move-result v0", "if-eqz v0",
                    "invoke-virtual[$self] $SETTINGS_FRAGMENT->getActivity()${getActivity.returnType}", "move-result-object v0",
                    "invoke-static[0] $EXPORT_EXTENSION->start(Landroid/app/Activity;)V", "const/4 v0 #1", "return v0",
                ),
            ),
        )
        assertEquals(10, branchTargetOf(tap.instructions(), 4), "another row does not reach the stock code")
        // The field read is the key: the one the row's constructor fills and the stock statistics report as the row's name.
        assertEquals("type", stock.drop(stock.indexOf(key)).firstNotNullOf { it.stringRef() }, "the row's key")
        assertTrue(
            generateSequence(getActivity.returnType) { byType[it]?.superclass }.any { it == "Landroid/app/Activity;" },
            "${getActivity.returnType} is no activity",
        )

        // The extension: its query names only tables and columns the app creates, and Android can make the fragment again.
        val export = byType.getValue(EXPORT_EXTENSION)
        val query = export.methods.flatMap { it.strings() }.single { it.startsWith("SELECT tag.request_id") }
        val creates = classes.theMethod("library tables") { m -> m.strings().any { it.startsWith("CREATE TABLE IF NOT EXISTS `tag` (") } }.strings()
        val read = Regex("\\b(tag|track|apple_artist_track|artist)\\.(\\w+)").findAll(query).map { it.groupValues[1] to it.groupValues[2] }.toSet()
        assertEquals(LIBRARY_COLUMNS.flatMap { (table, columns) -> columns.map { table to it } }.toSet() + ("apple_artist_track" to "rowid"), read, "the query")
        for ((table, column) in read - ("apple_artist_track" to "rowid")) {
            assertTrue(creates.single { it.startsWith("CREATE TABLE IF NOT EXISTS `$table` (") }.contains("`$column` "), "$table has no $column")
        }
        // rowid exists on every table that is not made WITHOUT ROWID.
        assertTrue(creates.none { "WITHOUT ROWID" in it }, "a table without rowid")
        val dialog = byType.getValue("Lapp/template/extension/shazam/SongHistorySaveDialog;")
        assertEquals("Landroid/app/Fragment;", dialog.superclass, "the save dialog")
        assertTrue(AccessFlags.PUBLIC.isSet(dialog.accessFlags) && AccessFlags.PUBLIC.isSet(dialog.method("<init>", emptyList()).accessFlags), "Android cannot make the save dialog's fragment again")
    }
}
