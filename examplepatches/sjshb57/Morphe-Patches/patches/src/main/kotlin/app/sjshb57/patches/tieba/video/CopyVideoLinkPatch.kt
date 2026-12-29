package app.sjshb57.patches.tieba.video

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.tiebaExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VIDEO = "Lcom/baidu/tieba/video/VideoItemData;"
private const val MENU = "Lapp/sjshb57/extension/tieba/VideoLinkMenu;"

@Suppress("unused")
val copyVideoLinkPatch = patch(
    name = "Copy Video Link",
    description = "Adds a direct video link menu when long-pressing the share button on the video page.",
    default = false
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Player")

    dependsOn(tiebaExtensionPatch)

    execute {
        val controller = classDefByStrings("videoData.thread_id").single { candidate ->
            candidate.methods.any { it.hasString("extra_share_status") }
        }
        val share = classDefByStrings("share_button_click").single { candidate ->
            candidate.methods.any { it.hasString("c12797") }
        }
        val action = controller.methods.single { it.calls(share.type) && it.parameterTypes.size == 2 &&
            it.implementation!!.instructions.any { instruction ->
                instruction.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass == share.type && share.methods.any { it == ref && it.hasString("share_button_click") }
                } == true
            }
        }
        val data = controller.fields.single { it.type == VIDEO }
        val setup = mutableClassDefBy(controller).methods.single {
            it.returnType == "V" && it.parameterTypes.isEmpty() &&
                it.calls("Lcom/baidu/tbadk/core/util/WebPManager;") &&
                it.implementation!!.instructions.any { instruction ->
                    instruction.getReference<MethodReference>()?.name == "setOnClickListener"
                }
        }
        val instructions = setup.implementation!!.instructions
        val index = instructions.indices.single { i ->
            if (instructions[i].getReference<MethodReference>()?.name != "setOnClickListener" || i == 0) return@single false
            val constructor = instructions[i - 1].getReference<MethodReference>() ?: return@single false
            constructor.name == "<init>" && constructor.parameterTypes == listOf(controller.type) &&
                classDefBy(constructor.definingClass).methods.any { method ->
                    method.name == "onClick" && method.implementation?.instructions?.any {
                        it.getReference<MethodReference>() == action
                    } == true
                }
        }
        check(instructions[index].opcode == Opcode.INVOKE_VIRTUAL)
        val view = (instructions[index] as FiveRegisterInstruction).registerC
        setup.addInstructions(index + 1, """
            iget-object t0, p0, $data
            if-eqz t0, :done
            iget-object t0, t0, $VIDEO->video_url:Ljava/lang/String;
            invoke-static {v$view, t0}, $MENU->attach(Landroid/view/View;Ljava/lang/String;)V
            :done
        """)
    }
}
