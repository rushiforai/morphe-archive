package app.mrcool.patches.smartlauncher.autolock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.mrcool.patches.smartlauncher.shared.addBridge
import app.mrcool.patches.smartlauncher.shared.references
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c

private const val ACTION = "Lapp/mrcool/extension/smartlauncher/LockedAppAction;"
private const val LOCKED_APP = "$ACTION->lockedApp(Lfp6;)Lbm;"
private const val ADD_ACTIONS = "$ACTION->addActions(Lqc0;Ljava/util/List;Lws0;)V"
private const val PUBLISH = "$ACTION->publishActions(Lqc0;Lkf7;Ljava/lang/String;)V"
private const val ALLOW = "$AUTO_LOCK_EXTENSION->allowAppMenusWhileLocked()Z"

private class DrawerPopup(name: String) : Fingerprint(
    definingClass = "Lcs1;",
    name = name,
    parameters = listOf(
        "Lkotlinx/coroutines/CoroutineScope;", "Landroid/content/Context;", "Landroid/view/View;",
        "Lgm3;", "Lik5;", "Lwc0;"
    ),
    returnType = "V"
)

private object HomeIconLongPress : Fingerprint(
    definingClass = "Ls1;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;"
)

private object HomeIconRefresh : Fingerprint(
    definingClass = "Lp5;",
    name = "emit",
    parameters = listOf("Ljava/lang/Object;", "Lyi2;"),
    returnType = "Ljava/lang/Object;"
)

internal fun BytecodePatchContext.addLockedAppMenus() {
    val method = HomeIconLongPress.method
    val code = method.instructions
    if (code.any { it.references(ADD_ACTIONS) }) {
        // Morphe retains extension classes already present in the input APK.
        if (DrawerPopup("M").method.instructions.none { it.references(PUBLISH) }) {
            throw PatchException(
                "This APK has the older home-screen-only menu patch. " +
                    "Apply the update to the original Smart Launcher 6.6 build 034 APK."
            )
        }
        return
    }

    // Build 034 checks PreventChanges twice. Only the first check controls the
    // unlock prompt. The second prevents starting a drag, even with the popup open.
    val locks = code.indices.filter { code[it].references("Lf59;->l1:La59;") }
    if (locks.size != 2) throw PatchException("Expected separate home icon popup and drag locks")
    val gate = locks.first() + 7
    val primary = code.indexOfFirst { it.references("Lqc0;->f(Ljava/util/List;)V") }
    val call = code.getOrNull(primary) as? Instruction35c
    val actions = primary + 5
    if (gate >= primary || actions >= locks.last() ||
        !code[gate - 2].references("Ljava/lang/Boolean;->booleanValue()Z") ||
        code[gate].opcode != Opcode.IF_EQZ || (code[gate] as OneRegisterInstruction).registerA != 10 ||
        code.take(gate).none { it.references("Lfp6;->o()Lhn6;") && (it as? Instruction35c)?.registerC == 0 } ||
        call?.registerC != 0 || call.registerD != 12 ||
        !code[primary + 1].references("Lws0;->b:Ljava/lang/Object;") ||
        !code[actions].references("Lqc0;->e(Ljava/util/List;)V")
    ) {
        throw PatchException("Unexpected home icon popup or drag lock in Smart Launcher")
    }

    // The launcher dismisses a popup without shortcuts, notifications or main actions.
    // Populate the main list after the stock setter discards the locked edit actions.
    method.addInstructions(actions + 1, "invoke-static {v0, v12, v2}, $ADD_ACTIONS")
    method.addInstructionsWithLabels(
        gate,
        """
            if-eqz v10, :stock
            invoke-static {v0}, $LOCKED_APP
            move-result-object v10
            if-eqz v10, :blocked
            const/4 v10, 0x0
            goto :stock
            :blocked
            const/4 v10, 0x1
        """.trimIndent(),
        ExternalLabel("stock", method.instructions[gate])
    )

    // The icon observer emits immediately and on layout changes. Its edit-list
    // refresh would replace our actions with an empty list on a locked popup.
    val refresh = HomeIconRefresh.method
    val update = refresh.instructions.indexOfFirst { it.references("Lqc0;->e(Ljava/util/List;)V") }
    val setter = refresh.instructions.getOrNull(update) as? Instruction35c
    if (setter?.registerC != 0 || setter.registerD != 1 ||
        refresh.instructions[update + 1].opcode != Opcode.RETURN_OBJECT ||
        (refresh.instructions[update + 1] as OneRegisterInstruction).registerA == 2
    ) throw PatchException("Unexpected home icon action refresh")
    refresh.addInstructionsWithLabels(
        update,
        """
            iget-boolean v2, v0, Lqc0;->q:Z
            if-eqz v2, :done
        """.trimIndent(),
        ExternalLabel("done", refresh.instructions[update + 1])
    )

    addLockedDrawerMenus()
    val action = mutableClassDefBy(ACTION)
    action.interfaces.add("Lc45;")
    action.addBridge(
        "invoke", emptyList(), "Ljava/lang/Object;", 2,
        """
            iget-object v0, p0, $ACTION->popup:Ljava/lang/Object;
            check-cast v0, Li39;
            invoke-virtual {v0}, Li39;->a()V
            invoke-virtual {p0}, $ACTION->open()V
            sget-object v0, Lodc;->a:Lodc;
            return-object v0
        """.trimIndent()
    )

    // As in the launcher's shortcut lookup, only a primary app (bm) qualifies.
    // Exclude folders, including ones with a secondary app gesture.
    action.addBridge(
        "lockedApp", listOf("Lfp6;"), "Lbm;", 3,
        """
            invoke-static {}, $ALLOW
            move-result v0
            if-eqz v0, :none
            invoke-virtual {p0}, Lfp6;->k()Lhn6;
            move-result-object v0
            if-nez v0, :none
            invoke-virtual {p0}, Lfp6;->o()Lhn6;
            move-result-object v0
            iget-object v0, v0, Lhn6;->d:Lm8c;
            instance-of v1, v0, Lbm;
            if-eqz v1, :none
            check-cast v0, Lbm;
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(), isStatic = true
    )

    // Reuse the launcher's profile-aware Get details callback. Never pass through
    // unknown actions or the secondary list (Remove icon, Rename, Edit group, etc).
    action.addBridge(
        "addActions", listOf("Lqc0;", "Ljava/util/List;", "Lws0;"), "V", 6,
        """
            iget-boolean v0, p0, Lqc0;->q:Z
            if-nez v0, :done
            iget-object v0, p2, Lws0;->b:Ljava/lang/Object;
            check-cast v0, Lfp6;
            invoke-static {v0}, $LOCKED_APP
            move-result-object v0
            if-eqz v0, :done
            invoke-interface {p1}, Ljava/util/List;->isEmpty()Z
            move-result v1
            if-nez v1, :done
            const/4 v1, 0x0
            invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v1
            check-cast v1, Lkf7;
            iget v2, v0, Lbm;->x:I
            invoke-virtual {v0}, Lbm;->W()Landroid/content/Intent;
            move-result-object v0
            invoke-static {v0, v2}, $ACTION->currentPackage(Landroid/content/Intent;I)Ljava/lang/String;
            move-result-object v0
            invoke-static {p0, v1, v0}, $PUBLISH
            :done
            return-void
        """.trimIndent(), isStatic = true
    )

    // Both surfaces use the same restricted list, including the native profile-aware
    // details action. Only an app in this profile gets store and uninstall intents.
    action.addBridge(
        "publishActions", listOf("Lqc0;", "Lkf7;", "Ljava/lang/String;"), "V", 12,
        """
            iget v0, p1, Lkf7;->b:I
            const v1, 0x7f1200a6
            if-ne v0, v1, :done
            new-instance v6, Ljava/util/ArrayList;
            invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V
            invoke-virtual {v6, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            move-object v7, p2
            if-eqz v7, :publish
            iget-object v8, p0, Lqc0;->n:Landroid/content/Context;
            ${menuItem("0x7f08024d", "0x7f1205cc", false)}
            ${menuItem("0x7f0801af", "0x7f120810", true)}
            :publish
            iget-object v0, p0, Lqc0;->p:Lid0;
            iget-object v0, v0, Lid0;->Q:Lyq7;
            check-cast v0, Ljab;
            invoke-virtual {v0, v6}, Ljab;->setValue(Ljava/lang/Object;)V
            :done
            return-void
        """.trimIndent(), isStatic = true
    )
}

private fun BytecodePatchContext.addLockedDrawerMenus() {
    // All apps and category grids resolve the pressed row to a gm3 before y0.
    // Only y90 is an app. Leave folder, shortcut and drag handling unchanged.
    val request = DrawerPopup("y0").method
    val code = request.instructions
    val lock = code.indexOfFirst { it.references("Lf59;->l1:La59;") }
    val check = lock + 7
    val dispatch = code.indexOfFirst { it.references("Lzu4;") && it.opcode == Opcode.INSTANCE_OF }
    val item = code.getOrNull(dispatch) as? TwoRegisterInstruction
    if (lock < 0 || dispatch <= check || item?.registerA != 0 || item.registerB != 12 ||
        !code[check - 2].references("Ljava/lang/Boolean;->booleanValue()Z") ||
        code[check].opcode != Opcode.IF_EQZ || (code[check] as OneRegisterInstruction).registerA != 0 ||
        !code[check + 1].references("Landroid/os/Build\$VERSION;->SDK_INT:I")
    ) throw PatchException("Unexpected drawer popup lock")
    request.addInstructionsWithLabels(
        check + 1,
        """
            instance-of v0, v12, Ly90;
            if-eqz v0, :stock
            invoke-static {}, $ALLOW
            move-result v0
            if-nez v0, :dispatch
        """.trimIndent(),
        ExternalLabel("stock", code[check + 1]),
        ExternalLabel("dispatch", code[dispatch])
    )

    // M has already attached the app shortcuts and built its Get details action
    // in v12. Reuse that action and the same app model, never a grid position.
    val popup = DrawerPopup("M").method
    val body = popup.instructions
    val title = body.indexOfFirst { it.references("Lqc0;->f(Ljava/util/List;)V") }
    val show = body.indexOfFirst { it.references("Li39;->c(I)Z") }
    val details = body.getOrNull(title - 11) as? Instruction35c
    val display = body.getOrNull(show) as? Instruction35c
    if (title < 11 || show <= title || display?.registerC != 2 || display.registerD != 1 ||
        details?.registerD != 4 || details.registerF != 2 ||
        !body[title - 11].references("Lam3;-><init>(Lgm3;Landroid/content/Context;Lqc0;)V") ||
        (body[title - 8] as? WideLiteralInstruction)?.wideLiteral != 0x7f1200a6L ||
        (body[title - 4] as? Instruction35c)?.registerD != 12 ||
        !body[show - 1].references("Lqc0;->e(Ljava/util/List;)V")
    ) throw PatchException("Unexpected drawer app actions")
    popup.addInstructionsWithLabels(
        title + 1,
        """
            iget-boolean v0, v2, Lqc0;->q:Z
            if-nez v0, :stock
            invoke-static {}, $ALLOW
            move-result v0
            if-eqz v0, :stock
            check-cast v4, Ly90;
            iget-object v0, v4, Ly90;->d:Lginlemon/library/models/AppModel;
            iget v1, v0, Lginlemon/library/models/AppModel;->c:I
            iget-object v0, v0, Lginlemon/library/models/AppModel;->a:Ljava/lang/String;
            invoke-static {v0, v1}, $ACTION->currentPackage(Ljava/lang/String;I)Ljava/lang/String;
            move-result-object v0
            invoke-static {v2, v12, v0}, $PUBLISH
            const/4 v1, 0x0
            goto :show
        """.trimIndent(),
        ExternalLabel("stock", body[title + 1]),
        ExternalLabel("show", body[show])
    )
}

private fun menuItem(icon: String, label: String, uninstall: Boolean) = """
    new-instance v4, $ACTION
    const/4 v5, ${if (uninstall) 1 else 0}
    invoke-direct {v4, p0, v8, v7, v5}, $ACTION-><init>(Ljava/lang/Object;Landroid/content/Context;Ljava/lang/String;Z)V
    new-instance v0, Lkf7;
    const v1, $icon
    const v2, $label
    const/16 v3, 0x1c
    const/4 v5, 0x0
    invoke-direct/range {v0 .. v5}, Lkf7;-><init>(IIILc45;Ljava/lang/String;)V
    invoke-virtual {v6, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
""".trimIndent()
