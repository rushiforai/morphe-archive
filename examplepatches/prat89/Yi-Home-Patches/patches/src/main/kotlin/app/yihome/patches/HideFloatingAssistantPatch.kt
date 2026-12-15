package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

val hideFloatingAssistantPatch = patch(
    name = "Hide floating assistant",
    description = "Prevents creation of the floating support robot and its expandable feedback bubble.",
    default = true,
) {
    category("\u200BAppearance & Interface")
    compatibleWith(homeUiCompatibility)
    execute {
        // This is the only entry point constructing/attaching ChatBotView to an activity.
        // Other configuration/observer callbacks guard the nullable view before using it.
        val method = resolveUi("Lcom/xiaoyi/base/ui/BaseActivity;", "showOrHideChatRobot", 6, 2)
        method.addInstructions(0, "return-void")
        homeUiLog.info("[YI UI] Floating assistant creation disabled")
    }
}
