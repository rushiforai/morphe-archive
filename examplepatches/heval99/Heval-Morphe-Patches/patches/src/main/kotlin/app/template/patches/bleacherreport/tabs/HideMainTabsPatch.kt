package app.template.patches.bleacherreport.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_BLEACHER_REPORT
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PATCH = "Hide main tabs"
private const val LIST = "Ljava/util/List;"
internal const val TAB_FILTER = "hideMainTabs"

// Turns the navigation menu (from the server, or the built-in default) into the bottom bar's items: it walks
// the bottom list once and maps each entry's route to a screen. Other code uses single routes only.
internal object BottomBarItemsFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("/home", "/alerts", "/following", "/mybr", "/scores", "/search", "/profile"),
)

/** A bottom tab "Hide main tabs" can remove: its route and its option. Home always stays. */
private class HideableTab(val route: String, key: String, title: String, default: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes the $title tab from the bottom bar.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab("/search", "hideSearch", "Search", default = true),
    HideableTab("/following", "hideFollowing", "Following"),
    HideableTab("/alerts", "hideAlerts", "Alerts"),
    HideableTab("/scores", "hideScores", "Scores"),
    HideableTab("/mybr", "hideMyBr", "My B/R"),
)

private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference

// 2026-12-23, 11.16.0.40: the bottom list is filtered by route where the bar's items are built, so it covers
// the server's menu and the default one. The menu object itself is unchanged (headers and badges read it),
// and a link to a hidden tab finds no bar item to highlight, which the app handles (it selects none).
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BLEACHER_REPORT)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }.map { it.route }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }

        val method = BottomBarItemsFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        val read = insns.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.field()?.type == LIST }
        if (read < 0) throw PatchException("$PATCH: the bottom list is not read")
        val menu = insns[read].field()!!.definingClass
        val list = (insns[read] as TwoRegisterInstruction).registerA

        // The route: the String field whose value is compared first.
        val compare = insns.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL && it.call()?.name == "equals" }
        if (compare < 0) throw PatchException("$PATCH: no route is compared")
        val compared = (insns[compare] as FiveRegisterInstruction).registerC
        val route = (compare - 1 downTo read).firstNotNullOfOrNull { i ->
            insns[i].takeIf { it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerA == compared }?.field()
        }?.takeIf { it.type == "Ljava/lang/String;" } ?: throw PatchException("$PATCH: the compared route is no field")
        val item = route.definingClass
        val field = classDefBy(item).fields.singleOrNull { it.name == route.name && it.type == route.type }
        if (field == null || !AccessFlags.PUBLIC.isSet(field.accessFlags)) throw PatchException("$PATCH: $item->${route.name} is not public")
        method.requireNoBranchTargetAt(read + 1, PATCH)

        val owner = mutableClassDefBy(menu)
        if (!AccessFlags.PUBLIC.isSet(owner.accessFlags) || owner.methods.any { it.name == TAB_FILTER }) {
            throw PatchException("$PATCH: $menu cannot take the tab filter")
        }
        val filter = ImmutableMethod(
            menu, TAB_FILTER, listOf(ImmutableMethodParameter(LIST, null, null)), LIST,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
            null, null, MutableMethodImplementation(6),
        ).toMutable()
        val skips = hidden.joinToString("\n") {
            """
                const-string v4, "$it"
                invoke-virtual { v4, v3 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v4
                if-nez v4, :next
            """
        }
        filter.addInstructionsWithLabelsChecked(
            0,
            """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct { v0 }, Ljava/util/ArrayList;-><init>()V
                invoke-interface { p0 }, $LIST->iterator()Ljava/util/Iterator;
                move-result-object v1
                :next
                invoke-interface { v1 }, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :done
                invoke-interface { v1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                move-object v3, v2
                check-cast v3, $item
                iget-object v3, v3, $item->${route.name}:Ljava/lang/String;
                $skips
                invoke-virtual { v0, v2 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :next
                :done
                return-object v0
            """,
        )
        owner.methods.add(filter)

        method.addInstructionsChecked(
            read + 1,
            """
                invoke-static/range { v$list .. v$list }, $menu->$TAB_FILTER($LIST)$LIST
                move-result-object v$list
            """,
        )
    }
}
