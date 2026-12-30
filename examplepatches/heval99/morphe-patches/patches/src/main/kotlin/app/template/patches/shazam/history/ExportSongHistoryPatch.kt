package app.template.patches.shazam.history

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SHAZAM
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

internal const val EXPORT_SONG_HISTORY = "Export song history"
internal const val EXPORT_ROW_KEY = "heval_export_song_history"
internal const val GENERAL_SETTINGS = "preferences_general.xml"
internal const val GENERAL_CATEGORY = "@string/settings_category_general"
internal const val EXPORT_EXTENSION = "Lapp/template/extension/shazam/SongHistoryExport;"

/** The tables and columns the extension's query reads. */
internal val LIBRARY_COLUMNS = mapOf(
    "tag" to listOf("request_id", "timestamp", "track_key", "status"),
    "track" to listOf("track_key", "track_title"),
    "apple_artist_track" to listOf("track_key", "artist_adam_id"),
    "artist" to listOf("artist_id", "artist_name"),
)

/** The row, last in "Shazam preferences". The settings fragment gives it the rounded look of the other rows. */
private val exportRowPatch = resourcePatch {
    execute {
        document("res/xml/$GENERAL_SETTINGS").use { xml ->
            val categories = xml.getElementsByTagName("PreferenceCategory").let { list -> (0 until list.length).map { list.item(it) as Element } }
            val general = categories.singleOrNull { category ->
                (0 until category.attributes.length).any { category.attributes.item(it).nodeValue == GENERAL_CATEGORY }
            } ?: throw PatchException("$EXPORT_SONG_HISTORY: expected one category with the key $GENERAL_CATEGORY in $GENERAL_SETTINGS")
            general.appendChild(
                xml.createElement("Preference").apply {
                    setAttribute("android:key", EXPORT_ROW_KEY)
                    setAttribute("android:title", "Export song history")
                    setAttribute("android:summary", "Save the songs on this phone as a CSV file")
                    setAttribute("android:persistent", "false")
                },
            )
        }
    }
}

// 2026-12-26, 17.3.0: a tap on a row without a listener reaches SettingsFragment.onPreferenceTreeClick, where the row is
// told apart by its key. The extension reads Shazam's database directly, so its name, tables and columns are checked here.
@Suppress("unused")
val exportSongHistoryPatch = bytecodePatch(
    name = EXPORT_SONG_HISTORY,
    description = "Adds a row to the settings that saves the songs on this phone as a CSV file.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SHAZAM)
    dependsOn(exportRowPatch)

    extendWith("extensions/shazam.mpe")

    execute {
        // 1. The database is still the one the extension's query is written for.
        if (LibraryDatabaseFingerprint.method.instructions.none {
                it.opcode == Opcode.CONST_CLASS && ((it as ReferenceInstruction).reference as TypeReference).type == LIBRARY_DATABASE
            }
        ) throw PatchException("$EXPORT_SONG_HISTORY: library.db is not opened as $LIBRARY_DATABASE any more")
        val tables = LibraryTablesFingerprint.method.instructions
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        LIBRARY_COLUMNS.forEach { (table, columns) ->
            val create = tables.singleOrNull { it.startsWith("CREATE TABLE IF NOT EXISTS `$table` (") }
                ?: throw PatchException("$EXPORT_SONG_HISTORY: the library has no table $table")
            val missing = columns.filter { "`$it` " !in create.substringBefore("PRIMARY KEY") }
            if (missing.isNotEmpty()) throw PatchException("$EXPORT_SONG_HISTORY: the table $table has no column $missing")
        }

        // 2. A tap on the new row starts the export; every other row runs the stock code.
        val getActivity = generateSequence(SettingsRowTapFingerprint.classDef.superclass) { classDefBy(it).superclass }
            .takeWhile { it != "Ljava/lang/Object;" }
            .firstNotNullOfOrNull { type -> classDefBy(type).methods.singleOrNull { it.name == "getActivity" && it.parameterTypes.isEmpty() } }
            ?: throw PatchException("$EXPORT_SONG_HISTORY: $SETTINGS_FRAGMENT has no getActivity()")
        SettingsRowTapFingerprint.method.apply {
            // The stock code reads one text of the row, its key, for its statistics.
            val key = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .filter { it.definingClass == PREFERENCE && it.type == "Ljava/lang/String;" }.distinctBy { it.name }.singleOrNull()
                ?: throw PatchException("$EXPORT_SONG_HISTORY: $definingClass.$name does not read the row's key")
            if (implementation!!.registerCount < 4) throw PatchException("$EXPORT_SONG_HISTORY: $definingClass.$name has no two local registers")
            addInstructionsWithLabelsChecked(
                0,
                """
                    iget-object v0, p1, $PREFERENCE->${key.name}:Ljava/lang/String;
                    const-string v1, "$EXPORT_ROW_KEY"
                    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :stock
                    invoke-virtual {p0}, $SETTINGS_FRAGMENT->getActivity()${getActivity.returnType}
                    move-result-object v0
                    invoke-static {v0}, $EXPORT_EXTENSION->start(Landroid/app/Activity;)V
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("stock", getInstruction(0)),
            )
        }
    }
}
