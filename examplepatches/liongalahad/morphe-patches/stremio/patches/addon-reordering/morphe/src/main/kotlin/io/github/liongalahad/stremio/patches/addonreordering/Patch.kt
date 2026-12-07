package io.github.liongalahad.stremio.patches.addonreordering

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import io.github.liongalahad.stremio.patches.shared.Constants.STREMIO_COMPATIBILITY

private const val BRIDGE = "Lcom/stremio/morphe/AddonReorderBridge;"
private const val COMPOSE = "Lcom/stremio/morphe/AddonComposeReorder;"

@Suppress("unused")
val addonReorderingPatch = bytecodePatch(
    name = "Addon reordering",
    description = "Adds remote-friendly hold-OK reordering to Stremio's installed-addon list.",
    default = true
) {
    compatibleWith(STREMIO_COMPATIBILITY)
    extendWith("extensions/stremio.mpe")

    execute {
        if (packageMetadata.versionName == "1.13.1") {
            ComposeActivityKeyFingerprint.matchAll(1..1).single().method.apply {
                check(implementation!!.registerCount >= 3) { "Expected a local register in dispatchKeyEvent" }
                addInstructions(
                    0,
                    """
                        invoke-static {p1}, $COMPOSE->dispatchBack(Landroid/view/KeyEvent;)Z
                        move-result v0
                        if-eqz v0, :regular_key
                        return v0
                        :regular_key
                        nop
                    """
                )
            }
            val screen = ComposeAddonScreenFingerprint.matchAll(1..1).single().method
            val viewModelCast = screen.implementation!!.instructions.withIndex().single { (_, instruction) ->
                instruction.opcode == Opcode.CHECK_CAST &&
                    (instruction as OneRegisterInstruction).registerA == 5 &&
                    (instruction as ReferenceInstruction).reference.toString() == "Lr9;"
            }
            screen.addInstructions(
                viewModelCast.index + 1,
                "invoke-static {v2, v5, v7}, $COMPOSE->prepare(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;)V"
            )

            val clickable = ComposeAddonClickableFingerprint.matchAll(1..1).single().method
            val combinedClick = clickable.implementation!!.instructions.withIndex().single { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    (instruction as RegisterRangeInstruction).startRegister == 0 &&
                    (instruction as ReferenceInstruction).reference.toString() ==
                    "Lpe8;->l(Lgm4;Liq4;Lb46;ZLln2;Lln2;I)Lgm4;"
            }
            clickable.addInstructions(
                combinedClick.index,
                """
                    invoke-static {v0, v5}, $COMPOSE->decorate(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Lgm4;
                    invoke-static {v5}, $COMPOSE->longClick(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v4
                    check-cast v4, Lln2;
                """
            )

            ComposeAddonClearedFingerprint.matchAll(1..1).single().method.addInstructions(
                0,
                "invoke-static {p0}, $COMPOSE->release(Ljava/lang/Object;)V"
            )
            return@execute
        }

        listOf(
            AddonItemSelectedFingerprint,
            AddonItemClickedFingerprint,
            AddonBackPressedFingerprint
        ).forEach { it.matchAll(1..1) }

        AddonItemSelectedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1, p2 }, $BRIDGE->onItemSelected(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        AddonItemClickedFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $BRIDGE->consumeClick(Ljava/lang/Object;)Z
                move-result p1
                if-eqz p1, :morphe_normal_click
                return-void
                :morphe_normal_click
            """
        )

        AddonBackPressedFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/stremio/tv/views/addons/AddonsFragment${'$'}backPressedCallback${'$'}1;->this${'$'}0:Lcom/stremio/tv/views/addons/AddonsFragment;
                invoke-static { v0 }, $BRIDGE->cancelIfActive(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :morphe_normal_back
                return-void
                :morphe_normal_back
            """
        )
    }
}
