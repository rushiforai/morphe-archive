package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.baiduMapMethod
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideSearchDetailAiTabPatch = patch(
    name = "Hide Search Detail AI Tab",
    description = "Hides the AI assistant tab on the place detail page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")
    extendWith("extensions/baidumap.mpe")

    execute {
        baiduMapMethod(
            "poi/newpoi/detail/wiget/DetailTabLayout",
            "updateViews(Ljava/util/List;ZZLcom/baidu/baidumaps/poi/newpoi/detail/wiget/f;Z)V"
        ).addInstructions(0, """
            invoke-static/range {p1 .. p1}, Lapp/morphe/extension/baidumap/search/SearchDetailFilter;->filterAiTabs(Ljava/util/List;)Ljava/util/List;
            move-result-object p1
        """.trimIndent())

        val callback = "Lcom/baidu/mapframework/braavos/CallbackContext;"
        val method = baiduMapMethod(
            "poi/newpoi/detail/presenter/PoiDetailTitlePresenter",
            "dispatchMessage(Ljava/lang/String;Lorg/json/JSONArray;$callback)V"
        )
        val instructions = checkNotNull(method.implementation).instructions
        val index = instructions.indices.single { i ->
            instructions[i].opcode == Opcode.INVOKE_VIRTUAL &&
                instructions[i].getReference<MethodReference>()?.toString() ==
                "Lcom/baidu/entity/pb/Template;->getDetailheadH5TabData()Ljava/lang/String;" &&
                instructions.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                instructions.getOrNull(i + 2)?.opcode == Opcode.INVOKE_VIRTUAL &&
                instructions[i + 2].getReference<MethodReference>()?.toString() ==
                "$callback->success(Ljava/lang/String;)V"
        }
        val result = instructions[index + 1].registersUsed.single()
        val call = instructions[index + 2].registersUsed
        check(call.size == 2 && call[1] == result) {
            "Unexpected detail tab callback data flow"
        }
        val register = method.registerName(result)
        method.addInstructions(index + 2, """
            invoke-static/range {$register .. $register}, Lapp/morphe/extension/baidumap/search/SearchDetailFilter;->filter(Ljava/lang/String;)Ljava/lang/String;
            move-result-object $register
        """.trimIndent())
    }
}
