package app.template.patches.brave.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.brave.menu.addPageMenuAction
import app.template.patches.brave.menu.addPageMenuRow
import app.template.patches.brave.toolbar.a11y.LockedByTabStateFingerprint
import app.template.patches.brave.userscripts.ApplicationOnCreateFingerprint
import app.template.patches.brave.userscripts.TAB_TYPE
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

internal const val FULLSCREEN_MODE = "Lapp/template/extension/brave/FullscreenMode;"
internal const val COMPOSITOR_VIEW_HOLDER = "Lorg/chromium/chrome/browser/compositor/CompositorViewHolder;"

internal const val INPUT_TRANSFER = "Lorg/chromium/content_public/browser/InputTransferHandler;"

/**
 * The two methods native calls (JNI, so the names stay) to hand a touch sequence to the graphics process, with an answer
 * each already gives for "not handed over": 6 while the keyboard has a text box, 8 when Android refuses. 0 means it was.
 */
internal val INPUT_TRANSFER_REFUSED = mapOf("maybeTransferInputToViz" to 6, "transferInputToViz" to 8)

// The page-menu row id (see addPageMenuRow), next to the Userscripts row's 0x0b3a1001.
private const val MENU_ID = 0x0b3a1002
private const val STRINGS = "res/values/strings.xml"

/** The menu row's two titles; FullscreenMode.titleId picks one by name at runtime. */
private val fullscreenModeResourcePatch = resourcePatch {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    execute {
        decode(STRINGS)
        document(STRINGS).use { strings ->
            val resources = strings.getElementsByTagName("resources").item(0) as Element
            mapOf(
                "heval_fullscreen_mode" to "Fullscreen mode",
                "heval_fullscreen_mode_exit" to "Exit fullscreen mode",
            ).forEach { (name, text) ->
                resources.appendChild(strings.createElement("string").also {
                    it.setAttribute("name", name)
                    it.textContent = text
                })
            }
        }
    }
}

@Suppress("unused")
val fullscreenModePatch = bytecodePatch(
    name = "Fullscreen mode",
    description = "Adds a menu switch that hides the toolbars and system bars while you browse. With an accessibility app on, it also needs \"Auto-hide toolbar with accessibility services\".",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    dependsOn(browserControlsHookPatch, fullscreenModeResourcePatch)

    execute {
        // ── 1. App start: read the saved switch (off by default) and watch activities for the system bars ──
        ApplicationOnCreateFingerprint.method.addInstructionsChecked(
            0,
            "invoke-static {p0}, $FULLSCREEN_MODE->install(Landroid/app/Application;)V",
        )

        // ── 2. Toolbars follow a switch right away ──────────────────────────────────────────
        //  FullscreenMode.updateControls(holder, current, animate) is an empty stub filled here with
        //  TabBrowserControlsConstraintsHelper.update(tab, current, animate) (static, (I, Tab, Z)V on the helper
        //  class) for the tab of the CompositorViewHolder's BrowserControlsManager. The manager is the holder
        //  field whose class has restoreControlsPositions(): a ()V that calls the helper's static get(Tab) and
        //  then a ()V helper method (d13.B in 1.101.63); its Tab is the one that method reads. The stub only
        //  reuses its three parameter registers.
        val helper = ConstraintsUpdateFingerprint.classDef
        fun isStatic(flags: Int) = AccessFlags.STATIC.isSet(flags)
        val update = helper.methods.filter {
            isStatic(it.accessFlags) && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I", TAB_TYPE, "Z")
        }.singleOrNull() ?: throw PatchException("${helper.type}: no single static update(I, Tab, Z)V")
        val get = helper.methods.filter {
            isStatic(it.accessFlags) && it.returnType == helper.type &&
                it.parameterTypes.map(CharSequence::toString) == listOf(TAB_TYPE)
        }.singleOrNull() ?: throw PatchException("${helper.type}: no single static get(Tab)")

        fun MethodReference.isHelperCall(name: String, returnType: String, parameters: List<String>) =
            definingClass == helper.type && this.name == name && this.returnType == returnType &&
                parameterTypes.map(CharSequence::toString) == parameters
        val holder = classDefBy(COMPOSITOR_VIEW_HOLDER)
        // (field, Tab field the restore method reads) for every holder field whose class has the restore shape.
        val managers = holder.fields.mapNotNull { field ->
            val type = classDefByOrNull(field.type) ?: return@mapNotNull null
            val restore = type.methods.firstOrNull { m ->
                if (m.returnType != "V" || m.parameterTypes.isNotEmpty() || isStatic(m.accessFlags)) return@firstOrNull false
                val refs = m.implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference }.orEmpty()
                val calls = refs.filterIsInstance<MethodReference>()
                calls.any { it.isHelperCall(get.name, helper.type, listOf(TAB_TYPE)) } &&
                    calls.any { it.definingClass == helper.type && it.returnType == "V" && it.parameterTypes.isEmpty() }
            } ?: return@mapNotNull null
            val tab = restore.implementation!!.instructions.firstNotNullOfOrNull {
                val ref = (it as? ReferenceInstruction)?.reference
                if (it.opcode == Opcode.IGET_OBJECT && ref is FieldReference && ref.definingClass == type.type &&
                    ref.type == TAB_TYPE
                ) ref else null
            } ?: return@mapNotNull null
            field to tab
        }
        val (managerField, tabField) = managers.singleOrNull()
            ?: throw PatchException("$COMPOSITOR_VIEW_HOLDER: expected one BrowserControlsManager field, found ${managers.size}")

        val stub = mutableClassDefBy(FULLSCREEN_MODE).methods.single {
            it.name == "updateControls" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "I", "Z")
        }
        stub.addInstructionsWithLabelsChecked(
            0,
            """
                if-eqz p0, :done
                check-cast p0, $COMPOSITOR_VIEW_HOLDER
                iget-object p0, p0, $COMPOSITOR_VIEW_HOLDER->${managerField.name}:${managerField.type}
                if-eqz p0, :done
                iget-object p0, p0, ${tabField.definingClass}->${tabField.name}:${tabField.type}
                if-eqz p0, :done
                invoke-static {p1, p0, p2}, ${helper.type}->${update.name}(I${TAB_TYPE}Z)V
                :done
                return-void
            """.trimIndent(),
        )

        // ── 3. Two-finger swipe down: the extension watches the compositor's touches first ──────
        //  Observe only: no register is written and the stock dispatch runs unchanged.
        val touch = mutableClassDefBy(COMPOSITOR_VIEW_HOLDER).methods.singleOrNull {
            it.name == "dispatchTouchEvent" && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
        } ?: throw PatchException("$COMPOSITOR_VIEW_HOLDER: no single dispatchTouchEvent(MotionEvent)Z")
        touch.requireNoBranchTargetAt(0, "touch hook")
        touch.addInstructionsChecked(
            0,
            "invoke-static/range {p0 .. p1}, $FULLSCREEN_MODE->onTouch(Ljava/lang/Object;Landroid/view/MotionEvent;)V",
        )

        // ── 3b. Android 15 and later: keep the touches ─────────────────────────────────────────
        //  There the page's touches go to the graphics process after the first one, so the watcher above gets a cancel.
        val transfer = mutableClassDefBy(INPUT_TRANSFER)
        for ((name, refused) in INPUT_TRANSFER_REFUSED) {
            val method = transfer.methods.singleOrNull {
                it.name == name && it.returnType == "I" && isStatic(it.accessFlags) && it.parameterTypes.map(CharSequence::toString) == listOf("I")
            } ?: throw PatchException("$INPUT_TRANSFER: no single static $name(I)I")
            if (method.implementation!!.registerCount < 2) throw PatchException("$INPUT_TRANSFER->$name: no free register")
            method.requireNoBranchTargetAt(0, "touch transfer")
            method.addInstructionsWithLabelsChecked(
                0,
                """
                    invoke-static {}, $FULLSCREEN_MODE->keepsTouches()Z
                    move-result v0
                    if-eqz v0, :stock
                    const/16 v0, 0x$refused
                    return v0
                """.trimIndent(),
                ExternalLabel("stock", method.getInstruction(0)),
            )
        }

        // ── 4. A focused text box does not bring the toolbars back (#316) ─────────────────────
        //  Stock pins them while a text box on the page has the focus. TabStateBrowserControlsVisibilityDelegate keeps
        //  that in a boolean, written from the first parameter of its onNodeAttributeUpdated(editable, password), its
        //  only (ZZ)V method. The one read of it, in the calculation of the reasons, goes through the extension.
        val reasons = LockedByTabStateFingerprint.method
        val focusChanged = LockedByTabStateFingerprint.classDef.methods.singleOrNull {
            !isStatic(it.accessFlags) && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        } ?: throw PatchException("${reasons.definingClass}: no single (editable, password) method")
        val editable = focusChanged.implementation!!.instructions.first().let { insn ->
            val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
            field.takeIf {
                insn.opcode == Opcode.IPUT_BOOLEAN &&
                    (insn as OneRegisterInstruction).registerA == focusChanged.implementation!!.registerCount - 2
            }
        } ?: throw PatchException("${reasons.definingClass}->${focusChanged.name}: does not start by keeping \"editable\"")
        val reads = reasons.instructions.withIndex().filter { (_, insn) ->
            insn.opcode == Opcode.IGET_BOOLEAN && ((insn as ReferenceInstruction).reference as FieldReference).let {
                it.definingClass == editable.definingClass && it.name == editable.name
            }
        }
        val read = reads.singleOrNull() ?: throw PatchException("${reasons.name}: reads the text box state ${reads.size} times")
        val focused = (read.value as OneRegisterInstruction).registerA
        reasons.requireNoBranchTargetAt(read.index + 1, "text box focus")
        reasons.addInstructionsChecked(
            read.index + 1,
            """
                invoke-static/range {v$focused .. v$focused}, $BROWSER_CONTROLS->pinsForTextBox(Z)Z
                move-result v$focused
            """,
        )

        // ── 5. Menu row and its click ───────────────────────────────────────────────────────
        addPageMenuRow(MENU_ID, "$FULLSCREEN_MODE->titleId(Landroid/content/Context;)I")
        addPageMenuAction(MENU_ID, "invoke-static {p0}, $FULLSCREEN_MODE->toggle(Landroid/app/Activity;)V")
    }
}
