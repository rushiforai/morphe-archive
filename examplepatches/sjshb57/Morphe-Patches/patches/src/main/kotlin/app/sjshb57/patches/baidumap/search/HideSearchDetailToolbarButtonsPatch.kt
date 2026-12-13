package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.baiduMapMethod
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideSearchDetailToolbarButtonsPatch = patch(
    name = "Hide Search Detail Toolbar Buttons",
    description = "Hides the write review and report buttons on the place detail toolbar.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")
    extendWith("extensions/baidumap.mpe")

    execute {
        val owner = "poi/newpoi/detail/wiget/DetailTitleToolBar"
        val update = baiduMapMethod(owner, "update(Ljava/util/List;I)V")
        val report = baiduMapMethod(owner, "showDefaultReportView(Z)V")
        val implementation = checkNotNull(report.implementation)
        val instructions = implementation.instructions
        val index = instructions.indices.single { i ->
            val call = instructions[i].getReference<MethodReference>()
            instructions[i].opcode == Opcode.INVOKE_VIRTUAL &&
                call != null && call.definingClass == report.definingClass && call.returnType == "V" &&
                call.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        }
        val call = instructions[index].registersUsed
        check(call.size == 3 && call[0] == report.p0Register &&
            call[2] == report.p0Register + 1) { "Unexpected default toolbar argument flow" }

        val target = checkNotNull(instructions[index].getReference<MethodReference>())
        val builder = baiduMapMethod(owner, "${target.name}(ZZ)V")
        val builderImpl = checkNotNull(builder.implementation)
        val code = builderImpl.instructions
        val reportLabel = code.indices.single {
            code[it].getReference<StringReference>()?.string == "报错"
        }
        check(code.any { it.getReference<StringReference>()?.string == "新增" } &&
            code.any {
                it.opcode == Opcode.IF_EQZ && it is BuilderOffsetInstruction &&
                    it.target.location.index == reportLabel &&
                    it.registersUsed.single() == builder.p0Register + 2
            }) { "Unexpected default add/report branch" }

        report.addInstructions(index, """
            if-nez p1, :keep_default_add
            return-void
            :keep_default_add
        """.trimIndent())

        update.addInstructions(0, """
            invoke-static/range {p1 .. p1}, Lapp/morphe/extension/baidumap/search/SearchDetailFilter;->filterToolbarButtons(Ljava/util/List;)Ljava/util/List;
            move-result-object p1
        """.trimIndent())
    }
}
