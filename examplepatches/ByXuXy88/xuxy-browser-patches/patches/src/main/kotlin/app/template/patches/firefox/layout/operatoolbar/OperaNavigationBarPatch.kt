package app.template.patches.firefox.layout.operatoolbar

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.firefoxClass
import app.template.patches.firefox.shared.insns
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.params
import app.template.patches.firefox.shared.readClass
import app.template.patches.firefox.shared.settingsGetter
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val MID = "Lorg/mozilla/fenix/components/toolbar/BrowserToolbarMiddleware;"
private const val ACTION = "Lorg/mozilla/fenix/components/toolbar/BrowserToolbarMiddleware\$ToolbarAction;"
private const val CONFIG = "Lorg/mozilla/fenix/components/toolbar/BrowserToolbarMiddleware\$ToolbarActionConfig;"
private const val CONTINUATION = "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"

private const val HOOK = "Lapp/template/extension/firefoxtoolbar/ToolbarEditor;"
private const val SETTINGS_MENU = "Lorg/mozilla/fenix/settings/SettingsMenuItemProvider;"
private const val EVENT = "Lmozilla/components/compose/menu/store/MenuEvent;"
private const val HOST = "Lorg/mozilla/fenix/components/menu/DefaultMenuHost;"
private const val ARRAYLIST = "Ljava/util/List;"
private const val HOME_MID = "Lorg/mozilla/fenix/home/toolbar/BrowserToolbarMiddleware;"
private const val HOME_CONFIG = "Lorg/mozilla/fenix/home/toolbar/BrowserToolbarMiddleware\$HomeToolbarActionConfig;"

@Suppress("unused")
val operaNavigationBarPatch = bytecodePatch(
    name = "Opera-style bottom navigation",
    description = "Adds a native toolbar editor with direct links to Downloads, History, Bookmarks and optional Quit. Menu stays fixed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)
    extendWith("extensions/firefoxtoolbar.mpe")

    execute {
        val actions = readClass(ACTION)
        for (field in listOf("Back", "Homepage", "Share", "NewTab", "TabCounter", "Menu")) {
            if (actions.fields.none { it.name == field && it.type == ACTION }) {
                throw PatchException("Firefox toolbar action $field missing")
            }
        }
        val middleware = firefoxClass(MID)
        val nav = middleware.methods.singleOrNull {
            it.name == "buildNavigationActions" && it.params() == listOf(CONTINUATION) &&
                it.implementation != null && it.returnType == "Ljava/io/Serializable;"
        } ?: throw PatchException("Firefox browser navigation bar method shape changed")
        val code = nav.insns()
        val constructors = code.indices.filter { index ->
            val insn = code[index]
            val ref = insn.methodRef()
            insn.opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == CONFIG && ref.name == "<init>" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf(ACTION, "Z", "Lkotlin/jvm/functions/Function0;")
        }
        if (constructors.size != 5) throw PatchException("Firefox navigation bar slot count changed")
        val expected = listOf("Share", "NewTab", "TabCounter", "Menu")
        constructors.drop(1).zip(expected).forEach { (ctorIndex, field) ->
            val ctor = code[ctorIndex] as FiveRegisterInstruction
            val load = code[ctorIndex - 1]
            val reference = load.fieldRef()
            if (load.opcode != Opcode.SGET_OBJECT || reference?.definingClass != ACTION || reference.name != field ||
                (load as OneRegisterInstruction).registerA != ctor.registerD)
                throw PatchException("Firefox navigation bar slot $field changed")
        }
        val back = constructors[0]
        val home = constructors[1]
        val firstSlot = code[back] as FiveRegisterInstruction
        val secondSlot = code[home] as FiveRegisterInstruction
        if (firstSlot.registerCount != 4 || secondSlot.registerCount != 4)
            throw PatchException("Firefox navigation bar slot register count changed")
        nav.requireNoBranchTargetAt(back, "setting the Back slot")
        nav.requireNoBranchTargetAt(home, "setting the Home slot")

        // Replace the action inputs, retaining Firefox's native action handlers, labels,
        // edge-to-edge layout and landscape/tablet visibility rules.
        nav.addInstructionsChecked(home, "sget-object v${secondSlot.registerD}, $ACTION->Homepage:$ACTION")
        nav.addInstructionsChecked(back, "sget-object v${firstSlot.registerD}, $ACTION->Back:$ACTION")
        val homeNav = firefoxClass(HOME_MID).methods.singleOrNull {
            it.name.startsWith("buildNavigationActions") && it.params() == listOf(CONTINUATION) &&
                it.implementation != null && it.returnType == "Ljava/io/Serializable;"
        } ?: throw PatchException("Firefox home toolbar method shape changed")
        for ((method, config, homeScreen) in listOf(Triple(nav, CONFIG, 0), Triple(homeNav, HOME_CONFIG, 1))) {
            val insns = method.insns()
            val anchor = insns.indices.singleOrNull { i ->
                val x = insns[i]
                val ref = x.methodRef()
                ref?.definingClass == "Ljava/lang/Iterable;" && ref.name == "iterator" &&
                    x.opcode == Opcode.INVOKE_INTERFACE && (x as FiveRegisterInstruction).registerCount == 1
            } ?: throw PatchException("Firefox toolbar list iterator changed")
            if (insns.take(anchor).none { it.methodRef()?.definingClass == config })
                throw PatchException("Firefox toolbar configs not found")
            val list = (insns[anchor] as FiveRegisterInstruction).registerC
            val zero = insns.indices.firstOrNull { i ->
                i < anchor && i > anchor - 12 && insns[i].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    (insns[i] as OneRegisterInstruction).registerA == list &&
                    insns.getOrNull(i - 1)?.methodRef()?.name == "listOf"
            } ?: throw PatchException("Firefox toolbar list origin changed")
            method.requireNoBranchTargetAt(zero + 1, "customizing toolbar")
            // Use a no-extra-register hook instead; separate methods avoid clobbering live locals.
            val chooser = if (homeScreen == 1) "homeActions" else "webActions"
            method.addInstructionsChecked(zero + 1, """
                invoke-static {v$list}, $HOOK->$chooser($ARRAYLIST)$ARRAYLIST
                move-result-object v$list
            """)
            // The final return is the mapped ArrayList; earlier returns suspend the coroutine.
            // Transfer its loop-exit label so very short/empty lists hit the same checked hook.
            val rendered = method.insns()
            val ret = rendered.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val actionBuilder = if (homeScreen == 1) "buildHomeAction" else "buildAction"
            if (ret < 0 || rendered.take(ret).none { it.methodRef()?.name?.startsWith(actionBuilder) == true })
                throw PatchException("Firefox rendered toolbar action list not found")
            val result = (rendered[ret] as OneRegisterInstruction).registerA
            val render = if (homeScreen == 1) "homeButtons" else "webButtons"
            method.addInstructionsAtControlFlowLabelChecked(ret, """
                invoke-static/range {v$result .. v$result}, $HOOK->$render(Ljava/io/Serializable;)Ljava/io/Serializable;
                move-result-object v$result
            """)
        }
        for (middlewareType in listOf(MID, HOME_MID)) {
            val dispatch = concreteMethod(middlewareType, "invoke", List(3) { "Ljava/lang/Object;" })
            val body = dispatch.implementation!!
            if (dispatch.returnType != "Ljava/lang/Object;" || body.registerCount !in 4..255 ||
                dispatch.insns().firstOrNull()?.opcode != Opcode.MOVE_OBJECT_FROM16)
                throw PatchException("Firefox toolbar dispatcher registers changed")
            dispatch.requireNoBranchTargetAt(0, "dispatching optional Firefox shortcuts")
            dispatch.addInstructionsWithLabelsChecked(0, """
                move-object/from16 v0, p0
                move-object/from16 v1, p3
                invoke-static {v0, v1}, $HOOK->dispatchExtra(Ljava/lang/Object;Ljava/lang/Object;)Lkotlin/Unit;
                move-result-object v0
                if-eqz v0, :stock
                return-object v0
            """, ExternalLabel("stock", body.instructions[0]))
        }
        val activity = concreteMethod("Lorg/mozilla/fenix/HomeActivity;", "onCreate", listOf("Landroid/os/Bundle;"))
        activity.requireNoBranchTargetAt(0, "remembering Firefox window")
        activity.addInstructionsChecked(0,
            "invoke-static/range {p0 .. p0}, $HOOK->bind(Landroid/app/Activity;)V")

        val menuCtor = concreteMethod(SETTINGS_MENU, "<init>", listOf("Lorg/mozilla/fenix/components/menu/MenuTarget;"))
        val items = menuCtor.insns()
        val addEntry = items.indices.singleOrNull { i ->
            items[i].methodRef()?.name == "listOf" && items[i].opcode == Opcode.INVOKE_STATIC &&
                items.getOrNull(i - 2)?.methodRef()?.name?.startsWith("copy-") == true &&
                items.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
        } ?: throw PatchException("Normal Firefox Settings menu entry changed")
        val itemRegister = (items[addEntry] as FiveRegisterInstruction).registerC
        val listRegister = (items[addEntry + 1] as OneRegisterInstruction).registerA
        if (itemRegister != listRegister) throw PatchException("Settings menu register changed")
        menuCtor.requireNoBranchTargetAt(addEntry, "adding toolbar editor to browser menu")
        menuCtor.implementation!!.replaceInstruction(addEntry, BuilderInstruction35c(
            Opcode.INVOKE_STATIC, 1, itemRegister, 0, 0, 0, 0,
            ImmutableMethodReference(HOOK, "withEditor", listOf("Ljava/lang/Object;"), ARRAYLIST),
        ))

        val handles = concreteMethod(SETTINGS_MENU, "handles", listOf(EVENT))
        handles.requireNoBranchTargetAt(0, "routing toolbar editor event")
        // handles uses two registers in the pinned app. Reuse p0, unused in its stock implementation.
        if (handles.implementation!!.registerCount != 2) throw PatchException("Settings menu handle shape changed")
        handles.addInstructionsWithLabelsChecked(0, """
            invoke-static {p1}, $HOOK->isEditor(Ljava/lang/Object;)Z
            move-result p0
            if-eqz p0, :stock
            return p0
        """, ExternalLabel("stock", handles.implementation!!.instructions[0]))
        val onEvent = concreteMethod(SETTINGS_MENU, "onEvent", listOf(EVENT, HOST))
        onEvent.requireNoBranchTargetAt(0, "opening toolbar editor")
        if (onEvent.implementation!!.registerCount !in 3..16)
            throw PatchException("Settings menu event register shape changed")
        onEvent.addInstructionsWithLabelsChecked(0, """
            invoke-static {p1, p2}, $HOOK->openEditor(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :stock
            return-void
        """, ExternalLabel("stock", onEvent.implementation!!.instructions[0]))
        settingsGetter("getShouldUseBottomToolbar").returnEarly(true)
        settingsGetter("getShouldUseExpandedToolbar").returnEarly(true)
    }
}
