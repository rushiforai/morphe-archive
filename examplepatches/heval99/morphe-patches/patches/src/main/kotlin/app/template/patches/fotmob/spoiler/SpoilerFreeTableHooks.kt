package app.template.patches.fotmob.spoiler

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.models.T_LEAGUE_TABLE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_PACKAGE = "Lapp/template/extension/"

/** LeagueTable's own methods that read its fields without showing them. */
internal val LEAGUE_TABLE_OWN_METHODS = setOf("<init>", "equals", "hashCode", "toString")

/**
 * The SpoilerFree helper for a read of each LeagueTable field the tables come from, by the field's
 * runtime name: the sub-table list ("LeagueTable.tables") and the two extra Table fields.
 */
internal fun leagueTableReadHelpers(models: SpoilerModels): Map<String, String> = mapOf(
    models.name("LeagueTable.tables") to "leagueTables",
    models.name("LeagueTable.table1") to "leagueTable1",
    models.name("LeagueTable.table2") to "leagueTable2",
)

/** The SpoilerFree helper replacing [this] read, or null when it is not a read of one of [helpers]' fields. */
internal fun Instruction.leagueTableHelper(helpers: Map<String, String>): String? {
    if (opcode != Opcode.IGET_OBJECT) return null
    val field = fieldRef() ?: return null
    return if (field.definingClass == T_LEAGUE_TABLE) helpers[field.name] else null
}

/**
 * Whether [method] of class [type] is a table reader whose reads get the helpers: anything outside
 * the extension, LeagueTable's own equals/hashCode/toString/constructors and the code that builds a
 * LeagueTable (the parser and the copy that localises one; their result is read through the helpers).
 */
internal fun isLeagueTableReader(type: String, method: Method, helpers: Map<String, String>): Boolean {
    if (type.startsWith(EXTENSION_PACKAGE)) return false
    if (type == T_LEAGUE_TABLE && method.name in LEAGUE_TABLE_OWN_METHODS) return false
    val insns = method.implementation?.instructions ?: return false
    if (insns.none { it.leagueTableHelper(helpers) != null }) return false
    return insns.none {
        it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == T_LEAGUE_TABLE
    }
}

/**
 * League tables (2026-12-15, owner: a marked live match makes its competition's table a spoiler). The
 * live table folds the running result into points, goal difference and positions, and FotMob's
 * Table, built only by the table parser, reaches the screen only through LeagueTable's sub-table list
 * and its two extra Table fields. Every read of those fields outside the model's own
 * equals/hashCode/toString/constructors and the code that builds a LeagueTable (245: the league page
 * builder pfe.b and its view model bl7.a0, the team page card source ule/nu0 with the rank, the team
 * season stats kvd.emit, the match page's Table tab fi8.b0 and its graph source xh8, the position
 * graph xu5, the team summary kle, the "all tables" lambda in ta9, and LeagueTable's own team lookup
 * a(I) behind the team page card gb9.h and the graphs) is replaced with
 * `SpoilerFree.leagueTables|leagueTable1|leagueTable2(leagueTable)` (match lists switch): the stock
 * field value, or an empty list / null while the table is a spoiler. Every reader already handles a
 * competition without a table (size checks, null checks, plain iteration), so each surface shows its
 * own stock "no table" state. Found by field type, never by a reader's name, so a new reader of the
 * table gets the helper too.
 */
internal fun BytecodePatchContext.leagueTableHooks(models: SpoilerModels): () -> Unit {
    val helpers = leagueTableReadHelpers(models)
    val readers = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        for (method in classDef.methods) {
            if (isLeagueTableReader(classDef.type, method, helpers)) readers += classDef.type to method
        }
    }
    // Validate now, before the first edit; the indexes are taken again when applying.
    if (readers.none { it.first == T_LEAGUE_TABLE }) {
        throw PatchException("$T_LEAGUE_TABLE: its team lookup no longer reads the sub-table list")
    }
    if (readers.size < 5) throw PatchException("only ${readers.size} league table readers, expected the league, team and match pages")
    for ((type, method) in readers) {
        for (insn in method.implementation!!.instructions) {
            if (insn.leagueTableHelper(helpers) == null) continue
            insn as TwoRegisterInstruction
            if (insn.registerA > 255 || insn.registerB > 255) {
                throw PatchException("$type->${method.name}: a league table read does not fit invoke-static/range")
            }
        }
    }
    return {
        for ((type, found) in readers) {
            val method = mutableClassDefBy(type).methods.single {
                it.name == found.name && it.returnType == found.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
            }
            val insns = method.instructions.toList()
            for (index in insns.indices.reversed()) {
                val helper = insns[index].leagueTableHelper(helpers) ?: continue
                method.replaceMatchReadWith(index, helper)
            }
        }
    }
}
