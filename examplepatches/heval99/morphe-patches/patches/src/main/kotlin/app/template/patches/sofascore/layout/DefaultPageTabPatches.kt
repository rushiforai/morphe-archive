package app.template.patches.sofascore.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_PAGE_TABS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val LEAGUE_ACTIVITY_CLASS = "Lcom/sofascore/results/league/LeagueActivity;"
internal const val TEAM_ACTIVITY_CLASS = "Lcom/sofascore/results/team/TeamActivity;"
internal const val PLAYER_ACTIVITY_CLASS = "Lcom/sofascore/results/player/PlayerActivity;"

/** The competition tabs offered, as tab enum names (the extension's PageTabs.COMPETITION_TABS lists the same ones). */
internal val DEFAULT_COMPETITION_TAB_TITLES = listOf(
    "DETAILS" to "Details", "MATCHES" to "Matches", "STANDINGS" to "Standings", "KNOCKOUT" to "Knockout",
    "STATS" to "Statistics",
)

/** The team tabs offered (PageTabs.TEAM_TABS). Details is the page's first tab already, so it is not offered. */
internal val DEFAULT_TEAM_TAB_TITLES = listOf(
    "MATCHES" to "Matches", "STANDINGS" to "Standings", "SQUAD" to "Squad", "TOP_PLAYERS" to "Top players",
    "STATISTICS" to "Statistics", "MEDIA" to "Media",
)

/**
 * The player tabs offered (PageTabs.PLAYER_TABS), titled like the app's tabs. Details is the page's first
 * tab already, so it is not offered.
 */
internal val DEFAULT_PLAYER_TAB_TITLES = listOf(
    "STATISTICS" to "Season", "MATCHES" to "Matches", "CAREER_STATISTICS" to "Career", "MEDIA" to "Media",
    "FANTASY" to "Fantasy",
)

private fun pageTabFeatures(prefix: String, page: String, choice: String, titles: List<Pair<String, String>>) =
    titles.map { (tab, title) ->
        tab to HevalFeature(
            id = "sofascore.${prefix}_" + tab.lowercase(),
            name = title,
            description = "$page pages open on $title when they have it and the tab is not hidden.",
            category = SofascoreControlsCategory.PAGES,
            default = false,
            icon = "tabs",
            choice = choice,
        )
    }

/** One option per tab of the "Default competition tab" choice (stock is "Normal"). */
internal val DEFAULT_COMPETITION_TAB_FEATURES =
    pageTabFeatures("competition_tab", "Competition", "Default competition tab", DEFAULT_COMPETITION_TAB_TITLES)

/** One option per tab of the "Default team tab" choice (stock is "Normal"). */
internal val DEFAULT_TEAM_TAB_FEATURES = pageTabFeatures("team_tab", "Team", "Default team tab", DEFAULT_TEAM_TAB_TITLES)

/** One option per tab of the "Default player tab" choice (stock is "Normal"). */
internal val DEFAULT_PLAYER_TAB_FEATURES =
    pageTabFeatures("player_tab", "Player", "Default player tab", DEFAULT_PLAYER_TAB_TITLES)

internal object LeagueActivityCreateFingerprint : Fingerprint(
    definingClass = LEAGUE_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf(string("initialTab", StringComparisonType.EQUALS)),
)

/**
 * The competition page's season observer (26.12.07: an R8-merged lambda class's onChanged, so it is
 * found by its strings, not its class): the first time the tabs are built it reads the "initialTab"
 * extra and, when there is none, picks Details for football and basketball and Matches otherwise, then
 * selects that tab if the list has it.
 */
internal object LeagueInitialTabFingerprint : Fingerprint(
    name = "onChanged",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(
        string("initialTab", StringComparisonType.EQUALS),
        string("basketball", StringComparisonType.EQUALS),
        string("football", StringComparisonType.EQUALS),
    ),
)

internal object TeamActivityCreateFingerprint : Fingerprint(
    definingClass = TEAM_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf(string("INITIAL_TAB", StringComparisonType.EQUALS)),
)

internal object PlayerActivityCreateFingerprint : Fingerprint(
    definingClass = PLAYER_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf(string("SELECT_TAB", StringComparisonType.EQUALS)),
)

private fun MutableMethod.label() = "$definingClass->$name"

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.stringRef() =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.methodRef() =
    (this as? ReferenceInstruction)?.reference as? MethodReference

/** Every offered tab must still be a constant of the page's tab enum. */
private fun BytecodePatchContext.requireTabs(tabEnum: String, offered: List<Pair<String, String>>) {
    val known = mutableClassDefBy(tabEnum).methods.single { it.name == "<clinit>" }.instructions
        .mapNotNull { it.stringRef() }.toSet()
    val missing = offered.map { it.first }.filter { it !in known }
    if (missing.isNotEmpty()) throw PatchException("$tabEnum no longer lists the tabs $missing")
}

/**
 * At the start of onCreate (before super; p0 and p1 are untouched there): PageTabs.onCreate notes
 * whether the page starts without saved state, so a restored page (rotation, process death) stays stock.
 */
private fun MutableMethod.noteFreshPage() {
    requireNoBranchTargetAt(0, "page tab note")
    addInstructionsChecked(
        0,
        "invoke-static/range { p0 .. p1 }, $SOFASCORE_PAGE_TABS->onCreate(Landroid/app/Activity;Landroid/os/Bundle;)V",
    )
}

/**
 * A page that stores its tab extra ([key]) in a field in onCreate and selects that tab later: right after
 * the store, when no tab came with the intent, PageTabs.[pick]'s answer goes into the field (the
 * register keeps the extra). [offered] must all be constants of the field's enum.
 */
private fun BytecodePatchContext.seedTabField(
    onCreate: MutableMethod,
    activityClass: String,
    key: String,
    offered: List<Pair<String, String>>,
    pick: String,
) {
    val insns = onCreate.instructions.toList()
    val label = onCreate.label()
    val keyIndex = insns.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.stringRef() == key }
    val storeIndex = (keyIndex + 1 until insns.size).firstOrNull { i ->
        val field = (insns[i] as? ReferenceInstruction)?.reference as? FieldReference
        insns[i].opcode == Opcode.IPUT_OBJECT && field?.definingClass == activityClass && field.type != "Ljava/lang/Object;"
    } ?: throw PatchException("$label no longer stores the $key extra in a field")
    val store = insns[storeIndex] as TwoRegisterInstruction
    val field = (insns[storeIndex] as ReferenceInstruction).reference as FieldReference
    val tabEnum = field.type
    val value = store.registerA
    val activity = store.registerB
    val thisRegister = onCreate.implementation!!.registerCount - 2 // p0: (this, Bundle)
    if (activity != thisRegister) throw PatchException("$label stores the $key extra on v$activity, not p0")
    requireTabs(tabEnum, offered)

    val at = storeIndex + 1
    onCreate.requireNoBranchTargetAt(at, "PageTabs.$pick")
    val scratch = onCreate.findFreeRegister(at, value, activity)
    onCreate.addInstructionsWithLabelsChecked(
        at,
        """
            if-nez v$value, :heval_stock
            const-class v$scratch, $tabEnum
            invoke-static { v$activity, v$scratch }, $SOFASCORE_PAGE_TABS->$pick(Landroid/app/Activity;Ljava/lang/Class;)Ljava/lang/Enum;
            move-result-object v$scratch
            if-eqz v$scratch, :heval_stock
            check-cast v$scratch, $tabEnum
            iput-object v$scratch, v$activity, $field
        """.trimIndent(),
        ExternalLabel("heval_stock", onCreate.getInstruction(at)),
    )

    onCreate.noteFreshPage()
}

// The competition page reads its "initialTab" extra twice: onCreate (only to compare it with Player
// stats) and the season observer, which applies it. The hook sits in the observer where the extra
// turned out null: PageTabs.competitionTab answers the chosen tab for a page created without saved
// state (noted at the start of onCreate), and the page's own tab list (the adapter's indexOf, the same
// call the stock code makes next) must hold it; otherwise the register stays null and the stock
// sport default runs. A page opened with a tab, a restored page and a missing tab stay stock.
@Suppress("unused")
val defaultCompetitionTabPatch = bytecodePatch(
    name = "Default competition tab",
    description = "Adds a setting to open competition pages on the tab you choose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        val onCreate = LeagueActivityCreateFingerprint.method
        val observer = LeagueInitialTabFingerprint.method
        val insns = observer.instructions.toList()
        val label = observer.label()

        val key = insns.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.stringRef() == "initialTab" }
        // The extra read: a static (Bundle, String, Class)Serializable, its result, the cast to the tab enum.
        val read = (key + 1 until insns.size).firstOrNull { i ->
            insns[i].opcode == Opcode.INVOKE_STATIC && insns[i].methodRef()?.let {
                it.returnType == "Ljava/io/Serializable;" && it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroid/os/Bundle;", "Ljava/lang/String;", "Ljava/lang/Class;")
            } == true
        } ?: throw PatchException("$label no longer reads the initialTab extra")
        val cast = insns[read + 2]
        if (insns[read + 1].opcode != Opcode.MOVE_RESULT_OBJECT || cast.opcode != Opcode.CHECK_CAST) {
            throw PatchException("$label: the initialTab read is not followed by move-result-object and check-cast")
        }
        val tabEnum = ((cast as ReferenceInstruction).reference as TypeReference).type
        val value = (cast as OneRegisterInstruction).registerA
        val at = read + 3
        val nullCheck = insns[at]
        if (nullCheck.opcode != Opcode.IF_NEZ || (nullCheck as OneRegisterInstruction).registerA != value) {
            throw PatchException("$label: the initialTab value is not null-checked right after the cast")
        }
        // The null check jumps to the tab lookup: the page's adapter getter on the activity, then its
        // (Enum)I indexOf with the tab. Both are reused below, so they must keep that shape.
        val lookup = (nullCheck as BuilderOffsetInstruction).target.location.index
        val adapterCall = insns[lookup]
        val adapterRef = adapterCall.methodRef()
        if (adapterCall.opcode != Opcode.INVOKE_VIRTUAL || adapterRef == null || adapterRef.definingClass != LEAGUE_ACTIVITY_CLASS ||
            adapterRef.parameterTypes.isNotEmpty()
        ) {
            throw PatchException("$label: the tab lookup does not start with a $LEAGUE_ACTIVITY_CLASS getter")
        }
        val activity = (adapterCall as FiveRegisterInstruction).registerC
        val indexCall = insns[lookup + 2]
        val indexRef = indexCall.methodRef()
        if (insns[lookup + 1].opcode != Opcode.MOVE_RESULT_OBJECT || indexCall.opcode != Opcode.INVOKE_VIRTUAL ||
            indexRef == null || indexRef.returnType != "I" || indexRef.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/Enum;") ||
            (indexCall as FiveRegisterInstruction).registerD != value
        ) {
            throw PatchException("$label: the tab lookup no longer calls the adapter's (Enum)I indexOf with the tab")
        }
        // The activity register must already hold the activity at the hook (it called getIntent() for the read).
        val intent = (key - 1 downTo 0).firstOrNull { i ->
            insns[i].methodRef()?.let { it.definingClass == "Landroid/app/Activity;" && it.name == "getIntent" } == true
        } ?: throw PatchException("$label: no getIntent() before the initialTab read")
        if ((insns[intent] as FiveRegisterInstruction).registerC != activity ||
            (intent + 1 until at).any { i -> insns[i].opcode.setsRegister() && (insns[i] as? OneRegisterInstruction)?.registerA == activity }
        ) {
            throw PatchException("$label: the activity register v$activity is not the one that read the intent")
        }
        requireTabs(tabEnum, DEFAULT_COMPETITION_TAB_TITLES)

        observer.requireNoBranchTargetAt(at, "default competition tab")
        val tab = observer.findFreeRegister(at, value, activity)
        val scratch = observer.findFreeRegister(at, value, activity, tab)
        observer.addInstructionsWithLabelsChecked(
            at,
            """
                if-nez v$value, :heval_stock
                const-class v$tab, $tabEnum
                invoke-static { v$activity, v$tab }, $SOFASCORE_PAGE_TABS->competitionTab(Landroid/app/Activity;Ljava/lang/Class;)Ljava/lang/Enum;
                move-result-object v$tab
                if-eqz v$tab, :heval_stock
                check-cast v$tab, $tabEnum
                invoke-virtual { v$activity }, $adapterRef
                move-result-object v$scratch
                invoke-virtual { v$scratch, v$tab }, $indexRef
                move-result v$scratch
                if-ltz v$scratch, :heval_stock
                move-object v$value, v$tab
            """.trimIndent(),
            ExternalLabel("heval_stock", observer.getInstruction(at)),
        )

        onCreate.noteFreshPage()

        DEFAULT_COMPETITION_TAB_FEATURES.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}

// The team page stores its INITIAL_TAB extra in a field in onCreate; once the head flags arrive it
// selects that tab if the list has it (else nothing: the first tab or the restored one) and clears the
// field. Right after the store, when no tab came with the intent and the page has no saved state,
// PageTabs.teamTab's answer goes into the field only (the register keeps the extra, which onCreate
// compares with Player stats next), so a tab the team does not have is skipped as stock does.
@Suppress("unused")
val defaultTeamTabPatch = bytecodePatch(
    name = "Default team tab",
    description = "Adds a setting to open team pages on the tab you choose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        seedTabField(TeamActivityCreateFingerprint.method, TEAM_ACTIVITY_CLASS, "INITIAL_TAB", DEFAULT_TEAM_TAB_TITLES, "teamTab")

        DEFAULT_TEAM_TAB_FEATURES.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}

// The player page works like the team page: onCreate stores its SELECT_TAB extra in a field, and the
// profile observer selects that tab once if the list has it (else the page stays where it is) and clears
// the field. A page opened from Fantasy selects the Fantasy tab right after, so that still wins.
@Suppress("unused")
val defaultPlayerTabPatch = bytecodePatch(
    name = "Default player tab",
    description = "Adds a setting to open player pages on the tab you choose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        seedTabField(PlayerActivityCreateFingerprint.method, PLAYER_ACTIVITY_CLASS, "SELECT_TAB", DEFAULT_PLAYER_TAB_TITLES, "playerTab")

        DEFAULT_PLAYER_TAB_FEATURES.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}
