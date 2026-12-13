package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.baidumap.hasBranchTargetIn
import app.sjshb57.patches.baidumap.referenceAt
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hideSearchVoiceBarPatch = patch(
    name = "Hide Search Voice Bar",
    description = "Hides the floating voice prompt on the search page while retaining the keyboard.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")

    execute {
        val owner = "Lcom/baidu/baidumaps/poi/newpoi/home/presenter/PoiKeyboardAndVoiceBarPresenter;"
        val voice = "Lcom/baidu/baidumaps/poi/newpoi/home/widget/VoiceBar;"
        val method = mutableClassDefBy(owner).methods.single { method ->
            method.parameterTypes.map(CharSequence::toString) == listOf("Z", owner) &&
                method.returnType == "V" && (method as Method).instructionsOrNull?.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        it.getReference<TypeReference>()?.type == voice
                } == true
        }
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions

        val start = instructions.indices.single {
            instructions[it].opcode == Opcode.NEW_INSTANCE && instructions.referenceAt(it)?.toString() == voice
        }
        val pattern = listOf(
            Opcode.NEW_INSTANCE, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT, Opcode.CHECK_CAST,
            Opcode.INVOKE_STATIC, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.INVOKE_DIRECT,
            Opcode.IPUT_OBJECT, Opcode.SGET_OBJECT, Opcode.INVOKE_VIRTUAL,
        )
        val end = start + pattern.size
        check(instructions.referenceAt(start - 1)?.toString() == "$owner->destoryVoiceBar()V" &&
            instructions.drop(start).take(pattern.size).map { it.opcode } == pattern &&
            instructions.referenceAt(start + 7)?.toString() ==
                "$voice-><init>(Lcom/baidu/baidumaps/poi/newpoi/home/PoiSearchUIComponent;Landroidx/databinding/ObservableField;)V" &&
            instructions.referenceAt(start + 8)?.toString() == "$owner->voiceBar:$voice" &&
            instructions.getOrNull(end)?.opcode == Opcode.RETURN_VOID &&
            implementation.tryBlocks.isEmpty() &&
            !instructions.hasBranchTargetIn(start until end)) { "Unexpected search voice bar creation path" }

        method.removeInstructions(start, pattern.size)
    }
}
