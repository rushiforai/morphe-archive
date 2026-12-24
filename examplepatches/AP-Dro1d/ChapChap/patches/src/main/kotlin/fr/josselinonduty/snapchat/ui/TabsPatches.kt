package fr.josselinonduty.snapchat.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import fr.josselinonduty.shared.prepend
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.core.spoofSignaturePatch
import fr.josselinonduty.snapchat.snapBytecodePatch
import org.w3c.dom.Element

private const val UI_TABS = "Lfr/josselinonduty/snapchat/UiTabs;"

private val TAB_CONTAINERS = setOf(
    "ngs_map_icon_container",
    "ngs_community_icon_container",
    "ngs_spotlight_icon_container",
)

// Read from the resource table at patch time: every Snapchat build reassigns the ids.
private var tabContainerIds = emptySet<Long>()

private val tabContainerIdsPatch = resourcePatch {
    compatibleWith(SNAPCHAT)
    execute {
        document("res/values/public.xml").use { document ->
            val entries = document.getElementsByTagName("public")
            tabContainerIds = (0 until entries.length)
                .map { entries.item(it) as Element }
                .filter { it.getAttribute("type") == "id" && it.getAttribute("name") in TAB_CONTAINERS }
                .map { it.getAttribute("id").removePrefix("0x").toLong(16) }
                .toSet()
        }
        check(tabContainerIds.size == TAB_CONTAINERS.size) { "Tab icon container ids not found" }
    }
}

// Anchor: the only list getter of the class that uses the tab icon containers. The tab bar adapts
// to the size of that list.
object TabListFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    custom = { _, classDef ->
        classDef.methods
            .flatMap { it.implementation?.instructions ?: emptyList() }
            .mapNotNullTo(mutableSetOf()) { (it as? WideLiteralInstruction)?.wideLiteral }
            .containsAll(tabContainerIds)
    },
)

// Anchor: the transition that a swipe, a tap or a link takes between two pages, by its toString().
object PageTransitionFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("Present(inputGesture="),
)

// Anchor: the swipe handler, which asks the current page for the transitions a gesture triggers.
object GestureHandlerFingerprint : Fingerprint(
    strings = listOf("Spec is null for gesture "),
)

// Shared hook: filters the returned list through UiTabs (runtime switches + any static patches),
// and keeps transitions from landing on a removed tab.
val tabListHookPatch = bytecodePatch {
    compatibleWith(SNAPCHAT)
    dependsOn(spoofSignaturePatch, tabContainerIdsPatch)
    extendWith("extensions/snapchat.mpe")

    execute {
        val method = TabListFingerprint.method
        val (index, instruction) = method.implementation!!.instructions.withIndex()
            .last { it.value.opcode == Opcode.RETURN_OBJECT }
        val list = (instruction as OneRegisterInstruction).registerA
        method.addInstructions(
            index,
            """
                invoke-static/range { v$list .. v$list }, $UI_TABS->filter(Ljava/util/List;)Ljava/util/List;
                move-result-object v$list
            """,
        )
        redirectRemovedDestinations()
        dropStationaryGestures()
    }
}

// A transition to a removed tab leads to the next shown one.
private fun redirectRemovedDestinations() {
    val constructor = PageTransitionFingerprint.classDef.methods.single {
        it.name == "<init>" && it.accessFlags and AccessFlags.SYNTHETIC.value == 0
    }
    val source = constructor.parameterTypes.zipWithNext().indexOfFirst { (a, b) -> a == b && a.startsWith("L") }
    val destination = "p${source + 2}"
    constructor.addInstructions(
        0,
        """
            invoke-static { p1, p${source + 1}, $destination }, $UI_TABS->redirect(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object $destination
            check-cast $destination, ${constructor.parameterTypes[source]}
        """,
    )
}

// At the end of the bar a swipe has nowhere to go: no transition, instead of one onto the same page.
private fun BytecodePatchContext.dropStationaryGestures() {
    for (method in mutableClassDefBy(GestureHandlerFingerprint.classDef.type).methods) {
        val instructions = method.implementation?.instructions?.toList() ?: continue
        for (index in instructions.indices.reversed()) {
            val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            if (reference?.returnType != "Ljava/util/Collection;" ||
                reference.parameterTypes.lastOrNull() != "Landroid/view/MotionEvent;") continue
            val result = (instructions[index + 1] as OneRegisterInstruction).registerA
            method.addInstructions(
                index + 2,
                """
                    invoke-static { v$result }, $UI_TABS->moving(Ljava/util/Collection;)Ljava/util/Collection;
                    move-result-object v$result
                """,
            )
        }
    }
}

// Runs before the hook (prepended => earlier in the method). Optional static variants, off by
// default; the SnapTweaks menu toggles tabs at runtime without these patches.
private fun hideTabs(mask: Int) = TabListFingerprint.method.prepend(
    """
        const/4 v0, 0x$mask
        invoke-static {v0}, $UI_TABS->hide(I)V
    """,
)

val removeMapTabPatch = snapBytecodePatch(
    name = "Remove Map tab",
    description = "Safe: Always removes the Map tab (static variant; the SnapTweaks menu toggle is runtime).",
    default = false,
) {
    dependsOn(tabListHookPatch)
    execute { hideTabs(1) }
}

val removeStoriesTabPatch = snapBytecodePatch(
    name = "Remove Stories tab",
    description = "Safe: Always removes the Stories tab (static variant; the SnapTweaks menu toggle is runtime).",
    default = false,
) {
    dependsOn(tabListHookPatch)
    execute { hideTabs(2) }
}

val removeSpotlightTabPatch = snapBytecodePatch(
    name = "Remove Spotlight tab",
    description = "Safe: Always removes the Spotlight tab (static variant; the SnapTweaks menu toggle is runtime).",
    default = false,
) {
    dependsOn(tabListHookPatch)
    execute { hideTabs(4) }
}
