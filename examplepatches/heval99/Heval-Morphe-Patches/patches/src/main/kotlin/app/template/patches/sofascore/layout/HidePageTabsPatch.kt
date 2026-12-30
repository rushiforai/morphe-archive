package app.template.patches.sofascore.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_PAGE_TABS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * One page whose tabs can be hidden: the [tabs] are its tab enum's names (the extension's PageTabs lists the
 * same ones) with the shown titles, [stub] the PageTabs method that answers the enum's class. Details, the
 * page's first tab, is not offered.
 */
internal class HideablePage(val id: String, val pages: String, val stub: String, val tabs: List<Pair<String, String>>) {
    val features = tabs.map { (tab, title) ->
        HevalFeature(
            id = "sofascore.hide_${id}_tab_" + tab.lowercase(),
            name = "Hide $title on $pages",
            description = "Hides the $title tab on $pages.",
            checklist = "Hide ${pages.removeSuffix("s")} tabs",
            label = title,
            category = SofascoreControlsCategory.PAGES,
            default = false,
        )
    }
}

internal val HIDEABLE_PAGES = listOf(
    HideablePage(
        "competition", "competition pages", "competitionTabs",
        listOf(
            "MATCHES" to "Matches", "STANDINGS" to "Standings", "KNOCKOUT" to "Knockout", "STATS" to "Statistics",
            "PLAYER_STATS" to "Player stats", "POWER_RANKINGS" to "Power rankings", "TRANSACTIONS" to "Transactions",
            "DRAFT" to "Draft", "AWARDS" to "Awards",
        ),
    ),
    HideablePage(
        "team", "team pages", "teamTabs",
        listOf(
            "MATCHES" to "Matches", "STANDINGS" to "Standings", "SQUAD" to "Squad", "TOP_PLAYERS" to "Top players",
            "PLAYER_STATS" to "Player stats", "STATISTICS" to "Statistics", "MEDIA" to "Media",
        ),
    ),
    HideablePage(
        "player", "player pages", "playerTabs",
        listOf(
            "STATISTICS" to "Season", "MATCHES" to "Matches", "CAREER_STATISTICS" to "Career", "MEDIA" to "Media",
            "FANTASY" to "Fantasy",
        ),
    ),
)

/** The team page's tab builder: keeps the tabs the head flags allow and hands the list to the page adapter. */
internal object TeamTabsFingerprint : Fingerprint(
    definingClass = TEAM_ACTIVITY_CLASS,
    returnType = "V",
    parameters = listOf("Lcom/sofascore/model/mvvm/model/TeamDetailsHeadFlags;"),
)

/** The page's tab enum: the only enum whose names hold every offered tab. */
private fun BytecodePatchContext.tabEnum(page: HideablePage): String {
    val found = classDefByStrings(page.tabs.last().first).filter { classDef ->
        classDef.superclass == "Ljava/lang/Enum;" && classDef.methods.singleOrNull { it.name == "<clinit>" }?.implementation
            ?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()
            .containsAll(page.tabs.map { it.first })
    }.map { it.type }.distinct()
    return found.singleOrNull() ?: throw PatchException("${found.size} tab enums hold every ${page.id} tab, expected one: $found")
}

// Competition, team and player pages build their tab list from the head flags the server sent and hand it to
// one method of the shared page adapter. That method starts with PageTabs.visibleTabs, which leaves the
// hidden tabs out; it knows the page by the tabs' enum and gives every other page (match, manager, stage,
// Favorites) its own list back. The app looks a tab up in the adapter's list before it opens one, so a link
// to a hidden tab stays where it is, as for a competition that has no such tab.
@Suppress("unused")
val hidePageTabsPatch = bytecodePatch(
    name = "Hide competition, team and player tabs",
    description = "Adds switches to hide tabs on competition, team and player pages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        val builder = TeamTabsFingerprint.method
        val calls = builder.instructions.mapNotNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                instruction.opcode == Opcode.INVOKE_VIRTUAL && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
            }
        }
        val setTabs = calls.singleOrNull()
            ?: throw PatchException("${builder.definingClass}->${builder.name} hands over ${calls.size} tab lists, expected one")
        val adapter = mutableClassDefBy(setTabs.definingClass).methods.singleOrNull {
            it.name == setTabs.name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
        } ?: throw PatchException("$setTabs is not declared in the class it is called on")
        val enums = HIDEABLE_PAGES.associateWith { tabEnum(it) }

        val pageTabs = mutableClassDefBy(SOFASCORE_PAGE_TABS)
        enums.forEach { (page, type) ->
            pageTabs.methods.single { it.name == page.stub && it.parameterTypes.isEmpty() }.addInstructionsChecked(
                0,
                """
                    const-class v0, $type
                    return-object v0
                """.trimIndent(),
            )
        }

        adapter.requireNoBranchTargetAt(0, "hidden page tabs")
        adapter.addInstructionsChecked(
            0,
            """
                invoke-static/range { p1 .. p1 }, $SOFASCORE_PAGE_TABS->visibleTabs(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """.trimIndent(),
        )

        HIDEABLE_PAGES.flatMap { it.features }.forEach { sofascoreControls.register(it) }
    }
}
