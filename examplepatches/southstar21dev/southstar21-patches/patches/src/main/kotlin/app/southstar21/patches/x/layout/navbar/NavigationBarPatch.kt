package app.southstar21.patches.x.layout.navbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.southstar21.patches.x.misc.extension.xSharedExtensionPatch
import app.southstar21.patches.x.misc.settings.xSettingsRowPatch
import app.southstar21.patches.x.shared.Constants.COMPATIBILITY_X
import app.southstar21.patches.x.shared.FUNCTION2
import app.southstar21.patches.x.shared.call
import app.southstar21.patches.x.shared.classWithString
import app.southstar21.patches.x.shared.fillStub
import app.southstar21.patches.x.shared.hasString
import app.southstar21.patches.x.shared.method
import app.southstar21.patches.x.shared.orChanged
import app.southstar21.patches.x.shared.parameters1
import app.southstar21.patches.x.shared.string
import app.southstar21.patches.x.shared.theOnly
import app.southstar21.util.markExtensionIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NAV_BAR = "Lapp/southstar21/extension/x/navbar/NavBar;"
private const val BRIDGE = "Lapp/southstar21/extension/x/navbar/Bridge;"
private const val GLASS_SWITCH = "android_x_lite_glass_bottom_nav_enabled"

@Suppress("unused")
val xNavigationBarPatch = bytecodePatch(
    name = "Liquid Glass navigation bar",
    description = "Replaces X's bottom navigation bar with a floating one: Liquid Glass, Solid or Material 3 Expressive.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xSharedExtensionPatch, xSettingsRowPatch)

    execute {
        // Everything is looked up before anything is changed.
        val pill = findPill()
        val expand = findExpand(pill)
        val button = findButton(pill)
        val sides = findSides(pill)
        val badges = findBadges()
        val landing = findLanding(pill, badges)
        val look = findTabLook(pill, landing)
        val haze = findHaze(pill)
        val post = findPostButton(look, pill)

        fillComposeStubs(pill, expand)
        fillSides(sides)
        fillComposeViewStubs()
        fillTabStubs(pill, badges, look)
        fillBackdropStubs(haze, pill)
        fillPostButtonStubs(post)

        hookGlassSwitch()
        mutable(landing).addInstructions(0, "invoke-static/range { p0 .. p0 }, $NAV_BAR->landing(Ljava/lang/Object;)V")
        // While our bar is there, X never folds the bar into its small form: ours shrinks by itself.
        mutable(expand.isOpen).addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $NAV_BAR->holdsOpen()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
                :original
                nop
            """,
        )
        // Before the function's first line, so Compose sees either our view or X's bar, never half of one.
        mutable(pill.method).addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p20 }, $PILL_HOOK
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """,
        )
        // After the button in the same method, so it comes first here and leaves the button's place as it was.
        mutable(sides.page).apply {
            replaceInstruction(
                sides.at,
                "invoke-static/range { v${sides.register} .. v${sides.register} }, $NAV_BAR->sides(Ljava/lang/Object;)Ljava/lang/Object;",
            )
            val result = (instructions[sides.at + 1] as OneRegisterInstruction).registerA
            addInstructions(sides.at + 2, "check-cast v$result, Landroidx/compose/ui/Modifier;")
            addInstructions(sides.at, "invoke-static/range { p${sides.tabs} .. p${sides.tabs} }, $NAV_BAR->tabs(Ljava/util/List;)V")
        }
        // Where X hands the button its modifier, not in the button: that keeps what it got for the next time.
        mutable(button.page).addInstructions(
            button.after,
            """
                invoke-static/range { v${button.register} .. v${button.register} }, $NAV_BAR->button(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v${button.register}
                check-cast v${button.register}, Landroidx/compose/ui/Modifier;
            """,
        )
        hookPostButton(post)
        markExtensionIncluded(NAV_BAR)
    }
}

private const val PILL_HOOK = "$NAV_BAR->pill(Ljava/lang/Object;Ljava/lang/Object;ZLjava/lang/Object;Z" +
    "Ljava/lang/Object;Ljava/util/List;ZLjava/util/Map;Lkotlin/jvm/functions/Function1;" +
    "Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Ljava/lang/Object;Ljava/lang/Object;" +
    "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;II)Z"

context(patchContext: BytecodePatchContext)
internal fun mutable(method: Method): MutableMethod = patchContext.mutableClassDefBy(method.definingClass).methods
    .filter { it.name == method.name && it.parameters1 == method.parameters1 && it.returnType == method.returnType }
    .theOnly("method $method")

/** X has the glass layout, which our bar goes in, behind a switch of its server. */
context(_: BytecodePatchContext)
private fun hookGlassSwitch() {
    val reader = classWithString(GLASS_SWITCH).method("reader of $GLASS_SWITCH") { it.hasString(GLASS_SWITCH) }
    mutable(reader).apply {
        val at = instructions.withIndex().filter { it.value.string == GLASS_SWITCH }.map { it.index }
            .theOnly("place where $GLASS_SWITCH is read")
        val read = instructions.getOrNull(at + 1)?.call
        val result = instructions.getOrNull(at + 2)
        if (read?.name != "getBoolean" || read.returnType != "Z" || result?.opcode != Opcode.MOVE_RESULT) {
            null.orChanged("the read of $GLASS_SWITCH")
        }
        val register = (result as OneRegisterInstruction).registerA
        addInstructions(
            at + 3,
            """
                invoke-static/range { v$register .. v$register }, $NAV_BAR->glassLayout(Z)Z
                move-result v$register
            """,
        )
    }
}

context(_: BytecodePatchContext)
private fun fillComposeStubs(pill: Pill, expand: Expand) {
    fillStub(
        BRIDGE,
        "unit",
        1,
        """
            sget-object v0, ${findUnit()}
            return-object v0
        """,
    )
    val newState = findNewState(expand.writable)
    fillStub(
        BRIDGE,
        "newState",
        1,
        """
            invoke-static { p0 }, $newState
            move-result-object v0
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "readState",
        1,
        """
            check-cast p0, ${pill.state}
            invoke-interface { p0 }, ${pill.state}->getValue()Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "writeState",
        0,
        """
            check-cast p0, ${expand.writable}
            invoke-interface { p0, p1 }, ${expand.writable}->setValue(Ljava/lang/Object;)V
            return-void
        """,
    )
    val size = findSizeListener(pill)
    fillStub(
        BRIDGE,
        "sizeListener",
        2,
        """
            new-instance v0, ${size.make.definingClass}
            const/16 v1, ${size.kind}
            invoke-direct { v0, p0, v1 }, ${size.make}
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "emptyModifier",
        1,
        """
            sget-object v0, ${findEmptyModifier()}
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "onSized",
        1,
        """
            check-cast p0, Landroidx/compose/ui/Modifier;
            invoke-static { p0, p1 }, ${findOnSized(pill)}
            move-result-object v0
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "ownLayer",
        1,
        """
            check-cast p0, Landroidx/compose/ui/Modifier;
            invoke-static { p0, p1 }, ${findOwnLayer()}
            move-result-object v0
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "raised",
        1,
        """
            check-cast p0, Landroidx/compose/ui/Modifier;
            const/high16 v0, 0x3f800000
            invoke-static { p0, v0 }, ${findZIndex()}
            move-result-object v0
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "androidView",
        0,
        """
            check-cast p1, Landroidx/compose/ui/Modifier;
            check-cast p3, Landroidx/compose/runtime/Composer;
            invoke-static/range { p0 .. p5 }, ${findAndroidView()}
            return-void
        """,
    )
}

context(_: BytecodePatchContext)
private fun fillSides(sides: Sides) {
    fillStub(
        BRIDGE,
        "sides",
        1,
        """
            check-cast p0, Landroidx/compose/ui/Modifier;
            invoke-static { p0 }, ${sides.call}
            move-result-object v0
            return-object v0
        """,
    )
    // Start, top, end, bottom: all but the end are left out.
    fillStub(
        BRIDGE,
        "endPadding",
        6,
        """
            check-cast p0, Landroidx/compose/ui/Modifier;
            move-object v0, p0
            move v3, p1
            const/4 v1, 0x0
            const/4 v2, 0x0
            const/4 v4, 0x0
            const/16 v5, 0xb
            invoke-static/range { v0 .. v5 }, ${sides.padding}
            move-result-object v0
            return-object v0
        """,
    )
}

/** Compose's own view for composables, whose name X keeps. */
context(_: BytecodePatchContext)
private fun fillComposeViewStubs() {
    val view = findComposeView()
    fillStub(
        BRIDGE,
        "composeView",
        1,
        """
            new-instance v0, ${view.make.definingClass}
            invoke-direct { v0, p0 }, ${view.make}
            return-object v0
        """,
    )
    fillStub(
        BRIDGE,
        "setContent",
        0,
        """
            check-cast p0, ${view.make.definingClass}
            check-cast p1, $FUNCTION2
            invoke-virtual { p0, p1 }, ${view.show}
            return-void
        """,
    )
}

context(_: BytecodePatchContext)
private fun fillTabStubs(pill: Pill, badges: Badges, look: TabLook) {
    fillStub(BRIDGE, "tabData", 1, getter(badges.tabs, "iget-object", "return-object"))
    fillStub(
        BRIDGE,
        "allTabs",
        1,
        """
            invoke-static { }, ${findAllTabs(pill)}
            move-result-object v0
            return-object v0
        """,
    )
    fillStub(BRIDGE, "iconId", 1, getter(look.iconId, "iget", "return"))
    fillStub(BRIDGE, "badge", 1, getter(badges.count, "iget", "return"))
    fillStub(BRIDGE, "unread", 1, getter(badges.unread, "iget-boolean", "return"))
    fillStub(
        BRIDGE,
        "label",
        1,
        """
            check-cast p0, ${pill.tab}
            invoke-static { p0 }, ${look.label}
            move-result v0
            return v0
        """,
    )
    val icon = { of: MethodReference ->
        """
            check-cast p0, ${pill.tab}
            invoke-static { p0 }, $of
            move-result-object v0
            iget v0, v0, ${look.iconId}
            return v0
        """
    }
    fillStub(BRIDGE, "selectedIcon", 1, icon(look.selected))
    fillStub(BRIDGE, "icon", 1, icon(look.unselected))
    fillStub(
        BRIDGE,
        "grokIcon",
        1,
        """
            sget-object v0, ${look.grok}
            iget v0, v0, ${look.iconId}
            return v0
        """,
    )
    val palette = look.palette
    fillStub(
        BRIDGE,
        "palette",
        1,
        """
            check-cast p0, ${palette.read.definingClass}
            sget-object v0, ${palette.key}
            invoke-virtual { p0, v0 }, ${palette.read}
            move-result-object v0
            return-object v0
        """,
    )
    fillStub(BRIDGE, "isLight", 1, getter(palette.light, "iget-boolean", "return"))
    fillStub(BRIDGE, "ink", 2, getter(palette.ink, "iget-wide", "return-wide"))
    fillStub(BRIDGE, "background", 2, getter(palette.background, "iget-wide", "return-wide"))
    fillStub(BRIDGE, "accent", 2, getter(palette.accent, "iget-wide", "return-wide"))
}

context(_: BytecodePatchContext)
private fun fillBackdropStubs(haze: Haze, pill: Pill) {
    fillStub(BRIDGE, "areas", 1, getter(haze.areas, "iget-object", "return-object"))
    fillStub(BRIDGE, "demand", 1, getter(haze.demand, "iget-object", "return-object"))
    fillStub(BRIDGE, "watchers", 1, getter(haze.watchers, "iget-object", "return-object"))
    fillStub(
        BRIDGE,
        "renderNode",
        2,
        """
            check-cast p0, ${haze.area}
            invoke-virtual { p0 }, ${haze.layer}
            move-result-object v0
            if-eqz v0, :none
            iget-object v0, v0, ${haze.drawing}
            instance-of v1, v0, ${haze.drawingWithNode}
            if-eqz v1, :none
            check-cast v0, ${haze.drawingWithNode}
            iget-object v0, v0, ${haze.node}
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
    fillStub(BRIDGE, "recordings", 2, getter(haze.recordings, "iget-wide", "return-wide"))
    fillStub(
        BRIDGE,
        "placeInPage",
        2,
        """
            check-cast p0, ${haze.area}
            iget-object v0, p0, ${haze.position}
            iget-object v0, v0, ${haze.inPage}
            check-cast v0, ${pill.state}
            invoke-interface { v0 }, ${pill.state}->getValue()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, ${haze.offset.definingClass}
            iget-wide v0, v0, ${haze.offset}
            return-wide v0
        """,
    )
}

/** Reads one field of the first parameter. */
private fun getter(
    field: FieldReference,
    read: String,
    back: String,
) = """
    check-cast p0, ${field.definingClass}
    $read v0, p0, $field
    $back v0
"""
