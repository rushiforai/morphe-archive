package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideImageViewerAdsPatch = patch(
    name = "Hide Image Viewer Ads",
    description = "Skips ad requests and embedded ads when browsing images.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val helper = "Lcom/baidu/tieba/ad/under/utils/SplashForbidAdHelperKt;"
        val viewer = mutableClassDefBy("Lcom/baidu/tieba/image/ImageViewerActivity;")
        val init = viewer.methods.single {
            it.hasString("need_request_ad") && it.calls(helper)
        }
        val instructions = checkNotNull(init.implementation).instructions
        val call = instructions.indices.single {
            instructions[it].getReference<MethodReference>()?.definingClass == helper
        }
        val guard = instructions[call - 1]
        val forbid = instructions[call + 2]
        check(guard.opcode == Opcode.IF_EQZ && forbid.opcode == Opcode.IF_NEZ)
        val skip = (guard as BuilderOffsetInstruction).target
        check(skip.location == (forbid as BuilderOffsetInstruction).target.location)
        init.replaceInstruction(call - 1, BuilderInstruction20t(Opcode.GOTO_16, skip))

        classDefByStrings("recom_live_list").flatMap { it.methods }.single {
            it.returnType == "V" && it.parameterTypes == listOf("Lorg/json/JSONObject;") &&
                it.hasString("ad_id") && it.calls("Lcom/baidu/tbadk/core/data/AdvertAppInfo;")
        }.getMutableMethod().returnEarly()
    }
}
