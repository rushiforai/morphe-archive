package app.template.patches.scores365.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.scores365.controls.SCORES365_EXTENSION
import app.template.patches.scores365.controls.Scores365ControlsCategory
import app.template.patches.scores365.controls.scores365Controls
import app.template.patches.shared.Constants.COMPATIBILITY_365SCORES
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val MAIN_TABS = "Lapp/template/extension/scores365/MainTabs;"
internal const val DASHBOARD = "Lcom/scores365/dashboard/MainDashboardActivity;"
internal const val MENU_ITEM = "Lcom/scores365/entitys/BottomNavigationMenuItem;"
internal const val DASHBOARD_SECTION = "Lcom/scores365/entitys/eDashboardSection;"

private val CONST_STRINGS = setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)
private val CONST_LITERALS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

/** Constants of the dashboard's tab enum (R8-renamed, p9n in 15.0.4). */
internal val TAB_NAMES = listOf("SCORES", "PICKS", "MEDIA", "FOLLOWING", "MORE", "FIFTH_BTN", "SPECIAL", "SPECIAL_FIFTH", "BETTING_FIFTH_BTN")

/**
 * One switch per hideable bottom tab, off by default. MainTabs.featureOf maps the enum constant names
 * to these ids (the promotion slot covers FIFTH_BTN, SPECIAL and SPECIAL_FIFTH). Scores has none.
 * Restart required: the bar is built when the dashboard is created.
 */
internal val MAIN_TAB_FEATURES: List<HevalFeature> = listOf(
    Triple("news", "News", "News tab"),
    Triple("following", "Following", "Following tab"),
    Triple("picks", "Picks", "Picks tab"),
    Triple("betting", "Betting", "betting tab"),
    Triple("promotions", "Promotion", "promoted event or special section tab"),
).map { (id, title, what) ->
    HevalFeature(
        id = "scores365.hide_main_tab_$id",
        name = "Hide $title tab",
        description = "Hides the $what from the bottom bar.",
        checklist = "Hide bottom bar tabs",
        label = title,
        icon = when (id) {
            "news" -> "app:bottom_media_selector"
            "following" -> "app:bottom_follow_selector"
            "picks" -> "app:ic_picks_target"
            "betting" -> "app:ic_betting_bottom_menu"
            else -> "tag"
        },
        category = Scores365ControlsCategory.MAIN_TABS,
        default = false,
        restartRequired = true,
    )
}

/** The menu builder (15.0.4: MainDashboardActivity.q0()): the ArrayList of bottom bar items. */
internal object DashboardMenuItemsFingerprint : Fingerprint(
    definingClass = DASHBOARD,
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf(),
    strings = listOf("MainDashboardActivity.getMenuItems: picksTabEnabled=", "MOBILE_MENU_SCORES"),
)

/**
 * Applies the selected tab (15.0.4: MainDashboardActivity.P0()): reads the selected tab field first;
 * a tab other than Scores is selected on the bar, none (null) takes the Scores path, which also
 * reports the landing page.
 */
internal object DashboardApplyTabFingerprint : Fingerprint(
    definingClass = DASHBOARD,
    returnType = "V",
    parameters = listOf(),
    strings = listOf("MOBILE_MENU_SCORES", "reported_landing_page"),
)

private fun ClassDef.isTabEnum() = superclass == "Ljava/lang/Enum;" && methods.any { method ->
    method.name == "<clinit>" && method.implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }?.toSet()?.containsAll(TAB_NAMES) == true
}

/**
 * Name to menu id of every tab constant, from <clinit>: each constant is built as `const ordinal;
 * const id; const-string NAME; new Tab(NAME, ordinal, id)`, so the id is the literal loaded right
 * before the name. Cross-checked against the enum's static id lookup ((I)Tab), which compares its
 * argument with exactly these ids: a different shape fails instead of writing wrong ids.
 */
private fun ClassDef.tabIds(): Map<String, Int> {
    val insns = methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
    val ids = mutableMapOf<String, Int>()
    insns.forEachIndexed { index, insn ->
        // const-string/jumbo too: 365Scores' dex has more than 65536 strings.
        if (insn.opcode !in CONST_STRINGS || index == 0) return@forEachIndexed
        val name = ((insn as ReferenceInstruction).reference as StringReference).string
        val literal = insns[index - 1] as? NarrowLiteralInstruction ?: return@forEachIndexed
        if (insns[index - 1].opcode in CONST_LITERALS) ids[name] = literal.narrowLiteral
    }
    val lookup = methods.singleOrNull { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == type &&
            method.parameterTypes.map(CharSequence::toString) == listOf("I")
    } ?: throw PatchException("Hide main tabs: $type has no single static (I)$type id lookup")
    val known = lookup.implementation!!.instructions.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.toSet()
    val wrong = ids.filterKeys { it in TAB_NAMES }.filterValues { it !in known }
    if (wrong.isNotEmpty()) throw PatchException("Hide main tabs: the ids read for $wrong are not the ids ${lookup.name}(I) knows")
    return ids
}

// Several Heval Controls features in one patch: they are registered once the hooks are in place.
// (2026-12-20, 15.0.4.) Hidden: the bar item (menu builder return). Kept from opening: the restored
// / default landing / promoted tab (the apply-tab method) and a dashboard deep link to a hidden tab;
// both take the stock Scores path. Other code that selects a tab by id (a promotion opening its
// slot, for example) finds no item on the bar and does nothing, as the stock bar does for a tab it
// does not show.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = "Hide main tabs",
    description = "Adds switches to hide tabs from the bottom bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    dependsOn(scores365Controls.patch)

    extendWith(SCORES365_EXTENSION)

    execute {
        val extension = mutableClassDefBy(MAIN_TABS)

        // 1. The tab enum and its menu ids.
        val enums = classDefByStrings("BETTING_FIFTH_BTN").filter { it.isTabEnum() }
        val tabEnum = enums.singleOrNull()
            ?: throw PatchException("Hide main tabs: expected one tab enum, found ${enums.map { it.type }}")
        val ids = tabEnum.tabIds()
        if (!ids.keys.containsAll(TAB_NAMES)) {
            val shape = tabEnum.methods.single { it.name == "<clinit>" }.implementation!!.instructions.take(6)
                .joinToString { "${it.opcode}:${it.javaClass.simpleName}" }
            throw PatchException("Hide main tabs: menu ids missing for ${TAB_NAMES - ids.keys} in ${tabEnum.type} (<clinit> starts $shape)")
        }
        val table = TAB_NAMES.joinToString(";") { "$it=${ids.getValue(it)}" }

        // The extension reads the item's id by name: a rename fails here instead of at run time.
        if (classDefBy(MENU_ITEM).fields.none { it.name == "id" && it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) }) {
            throw PatchException("Hide main tabs: $MENU_ITEM has no int field id")
        }

        // 2. The menu builder: every return.
        val builder = DashboardMenuItemsFingerprint.method
        val returns = builder.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
        if (returns.isEmpty()) throw PatchException("Hide main tabs: the menu builder has no return-object")

        // 3. The apply-tab method: its first instruction reads the selected tab field.
        val apply = DashboardApplyTabFingerprint.method
        val first = apply.getInstruction(0)
        val selected = (first as? ReferenceInstruction)?.reference as? FieldReference
            ?: throw PatchException("Hide main tabs: the apply-tab method does not start with a field read")
        if (first.opcode != Opcode.IGET_OBJECT || selected.definingClass != DASHBOARD || selected.type != tabEnum.type) {
            throw PatchException("Hide main tabs: the apply-tab method does not start by reading the selected ${tabEnum.type}")
        }
        val tab = (first as TwoRegisterInstruction).registerA
        val self = first.registerB
        val thisReg = apply.implementation!!.registerCount - 1
        if (self != thisReg || tab >= 16 || self >= 16) {
            throw PatchException("Hide main tabs: the apply-tab read is v$tab <- v$self (p0 = v$thisReg)")
        }
        apply.requireNoBranchTargetAt(1, "selected tab")

        // 4. The deep link (15.0.4: in MainDashboardActivity.w0(), after eDashboardSection.create):
        // `if-eq id, scoresId -> Scores path`, then the bar's setSelectedItemId(id). The id is checked
        // right before the comparison, so a hidden tab takes the Scores path.
        val deepLinks = mutableClassDefBy(DASHBOARD).methods.filter { method ->
            method.implementation?.instructions?.any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == DASHBOARD_SECTION && ref.name == "create"
            } == true
        }
        // Several dashboard methods read a section; the deep link is the one (or ones: all are hooked)
        // where `if-eq id, x -> sget-object Tab.SCORES` comes right before `bar.setSelectedItemId(id)`.
        val scoresField = tabEnum.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList().let { clinit ->
            val at = clinit.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "SCORES" }
            (clinit.drop(at).first { it.opcode == Opcode.SPUT_OBJECT } as ReferenceInstruction).reference as FieldReference
        }
        val sites = deepLinks.mapNotNull { method ->
            val linkInsns = method.instructions.toList()
            val addresses = linkInsns.runningFold(0) { address, insn -> address + insn.codeUnits }
            val createAt = linkInsns.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref -> ref.definingClass == DASHBOARD_SECTION && ref.name == "create" } == true
            }
            val selectAt = (createAt + 1..linkInsns.lastIndex).firstOrNull { index ->
                val ref = (linkInsns[index] as? ReferenceInstruction)?.reference as? MethodReference
                linkInsns[index].opcode == Opcode.INVOKE_VIRTUAL && ref?.name == "setSelectedItemId" && ref.parameterTypes.map(CharSequence::toString) == listOf("I")
            } ?: return@mapNotNull null
            val linkId = (linkInsns[selectAt] as FiveRegisterInstruction).registerD
            val compareAt = selectAt - 2
            val compare = linkInsns.getOrNull(compareAt) as? TwoRegisterInstruction ?: return@mapNotNull null
            if (linkInsns[compareAt].opcode != Opcode.IF_EQ || linkId !in listOf(compare.registerA, compare.registerB) ||
                linkInsns[selectAt - 1].opcode != Opcode.IGET_OBJECT
            ) return@mapNotNull null
            val target = addresses.indexOf(addresses[compareAt] + (linkInsns[compareAt] as OffsetInstruction).codeOffset)
            val landing = (linkInsns.getOrNull(target) as? ReferenceInstruction)?.reference as? FieldReference
            if (linkInsns.getOrNull(target)?.opcode != Opcode.SGET_OBJECT || landing?.name != scoresField.name || landing.definingClass != tabEnum.type) return@mapNotNull null
            if (linkId >= 16) throw PatchException("Hide main tabs: the deep-link tab id is in v$linkId, out of 4-bit range")
            Triple(method, compareAt, linkId)
        }
        if (sites.isEmpty()) throw PatchException("Hide main tabs: no dashboard deep link compares its tab id with Scores before selecting it")

        // Edits (each in its own method, so the indexes found above stay valid).
        extension.methods.single { it.name == "table" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }
            .addInstructionsChecked(
                0,
                """
                    const-string v0, "$table"
                    return-object v0
                """,
            )

        returns.sortedDescending().forEach { ret ->
            val register = (builder.getInstruction(ret) as OneRegisterInstruction).registerA
            builder.addInstructionsAtControlFlowLabelChecked(
                ret,
                """
                    invoke-static/range { v$register .. v$register }, $MAIN_TABS->filterMainTabs(Ljava/util/ArrayList;)Ljava/util/ArrayList;
                    move-result-object v$register
                """,
            )
        }

        apply.addInstructionsChecked(
            1,
            """
                invoke-static { v$tab }, $MAIN_TABS->visibleTab(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$tab
                check-cast v$tab, ${tabEnum.type}
                iput-object v$tab, v$self, $DASHBOARD->${selected.name}:${tabEnum.type}
            """,
        )

        // At the label: the goto to the comparison runs the check too.
        sites.forEach { (deepLink, compareAt, linkId) ->
            deepLink.addInstructionsAtControlFlowLabelChecked(
                compareAt,
                """
                    invoke-static { v$linkId }, $MAIN_TABS->selectableId(I)I
                    move-result v$linkId
                """,
            )
        }

        MAIN_TAB_FEATURES.forEach { scores365Controls.register(it) }
    }
}
