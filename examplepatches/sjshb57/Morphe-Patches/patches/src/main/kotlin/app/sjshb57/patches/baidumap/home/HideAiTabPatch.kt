package app.sjshb57.patches.baidumap.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.baiduMapMethod
import app.sjshb57.patches.baidumap.referenceAt
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideAiTabPatch = patch(
    name = "Hide AI Tab",
    description = "Hides the changeable third navigation entry and its AI overlay.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Home")

    execute {
        val owner = "Lcom/baidu/baidumaps/aihome/panel/presenter/HomeTabPresenter;"
        val method = baiduMapMethod("aihome/panel/presenter/HomeTabPresenter", "initChangeableTab()V")
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions
        val binding = "Lcom/baidu/baidumaps/databinding/AiHomeUFOBinding;"
        fun callIndex(name: String) = method.referenceIndex(Opcode.INVOKE_DIRECT, "$owner->$name()V")

        val update = callIndex("updateThirdTab")
        val branch = (0 until update).single { index ->
            val jump = instructions[index] as? BuilderOffsetInstruction
            val target = jump?.target?.location?.index ?: return@single false
            jump.opcode == Opcode.IF_EQZ && target > update &&
                instructions.referenceAt(target + 3).toString() == "$binding->newThird:Landroid/widget/FrameLayout;" &&
                instructions.referenceAt(target + 4).toString() == "Landroid/view/View;->setVisibility(I)V"
        }
        val hidden = (instructions[branch] as BuilderOffsetInstruction).target.location.index
        val result = (0 until branch).last { instructions[it].opcode == Opcode.MOVE_RESULT }
        val config = instructions.referenceAt(result - 1) as? MethodReference
        val register = instructions[result].registersUsed.single()
        check(config?.definingClass == "Lcom/baidu/baidumaps/aihome/panel/HomePanelTabConfig;" &&
            config.returnType == "Z" && config.parameterTypes.isEmpty() &&
            instructions[result - 1].opcode == Opcode.INVOKE_VIRTUAL &&
            instructions[branch].registersUsed.single() == register &&
            instructions.subList(result + 1, branch).all {
                it.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) &&
                    it.registersUsed.single() != register
            }) { "Unexpected third-tab configuration flow" }

        val overlay = callIndex("alignAiContainerToThird")
        check(overlay > hidden) { "Unexpected AI overlay placement" }
        val resultRegister = method.registerName(register)

        method.addInstructions(overlay, """
            iget-object t0, p0, Lcom/baidu/mapframework/uicomponent/mvvm/MVVMPresenter;->component:Lcom/baidu/mapframework/uicomponent/mvvm/MVVMComponent;
            check-cast t0, Lcom/baidu/baidumaps/aihome/panel/HomeUIComponent;
            iget-object t0, t0, Lcom/baidu/baidumaps/aihome/panel/HomeUIComponent;->ufoBinding:$binding
            if-eqz t0, :morphe_ai_tab_done
            const/16 t2, 0x8
            iget-object t1, t0, $binding->homeAiContainer:Landroid/widget/FrameLayout;
            if-eqz t1, :morphe_ai_tab_touch
            invoke-virtual {t1, t2}, Landroid/view/View;->setVisibility(I)V
            :morphe_ai_tab_touch
            iget-object t1, t0, $binding->newHomeAiTouchView:Landroid/view/View;
            if-eqz t1, :morphe_ai_tab_done
            invoke-virtual {t1, t2}, Landroid/view/View;->setVisibility(I)V
            :morphe_ai_tab_done
        """.trimIndent())
        method.replaceInstruction(result, "const/4 $resultRegister, 0x0")

        val panelOwner = "Lcom/baidu/mapframework/aihome/AIHomePanel;"
        val panel = mutableClassDefBy(panelOwner).methods.single {
            it.name == "getAiHomePanel" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Ljava/lang/String;") &&
                it.returnType == "Landroid/view/View;"
        }
        val panelImpl = checkNotNull(panel.implementation)
        val panelInstructions = panelImpl.instructions
        val configCall = panelInstructions.indices.single {
            panelInstructions[it].opcode == Opcode.INVOKE_VIRTUAL && panelInstructions.referenceAt(it) == config
        }
        val panelResult = panelInstructions[configCall + 1]
        val panelResultRegister = panelResult.registersUsed.single()
        val panelBranch = panelInstructions[configCall + 3] as BuilderOffsetInstruction
        val panelHidden = panelBranch.target.location.index
        check(panelResult.opcode == Opcode.MOVE_RESULT && panelBranch.opcode == Opcode.IF_EQZ &&
            panelBranch.registersUsed.single() == panelResultRegister &&
            panelInstructions[configCall + 2].opcode == Opcode.CONST_16 &&
            panelInstructions[configCall + 2].registersUsed.single() != panelResultRegister &&
            panelInstructions.referenceAt(panelHidden + 2).toString() == "$binding->newThird:Landroid/widget/FrameLayout;" &&
            panelInstructions.referenceAt(panelHidden + 3).toString() == "Landroid/view/View;->setVisibility(I)V") {
            "Unexpected secondary tab configuration flow"
        }

        val panelOverlay = panel.referenceIndex(Opcode.INVOKE_DIRECT, "$panelOwner->showRedPoints()V")
        check(panelOverlay > panelHidden &&
            panelInstructions.referenceAt(panelOverlay - 1).toString() == "$panelOwner->bindClick()V") {
            "Unexpected secondary tab binding flow"
        }
        val panelRegister = panel.registerName(panelResultRegister)
        panel.addInstructions(panelOverlay, """
            invoke-virtual {p0}, $panelOwner->getAihomeBinding()$binding
            move-result-object t0
            const/16 t2, 0x8
            iget-object t1, t0, $binding->homeAiContainer:Landroid/widget/FrameLayout;
            invoke-virtual {t1, t2}, Landroid/view/View;->setVisibility(I)V
            iget-object t1, t0, $binding->newHomeAiTouchView:Landroid/view/View;
            invoke-virtual {t1, t2}, Landroid/view/View;->setVisibility(I)V
            iget-object t1, t0, $binding->newAiHomeTopShadow:Landroid/widget/ImageView;
            invoke-virtual {t1, t2}, Landroid/view/View;->setVisibility(I)V
        """.trimIndent())
        panel.replaceInstruction(configCall + 1, "const/4 $panelRegister, 0x0")
    }
}
