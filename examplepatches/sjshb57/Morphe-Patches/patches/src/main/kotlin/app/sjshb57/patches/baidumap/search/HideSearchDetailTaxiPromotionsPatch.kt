package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.references
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideSearchDetailTaxiPromotionsPatch = patch(
    name = "Hide Search Detail Taxi Promotions",
    description = "Hides the taxi button promotional badge, banner and animation on the place detail page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")

    execute {
        val owner = "Lcom/baidu/baidumaps/poi/adapter/AihomePoiDetailButtons;"
        val presenter = "Lcom/baidu/baidumaps/poi/newpoi/detail/presenter/PoiDetailBottomBarPresenter;"
        val method = mutableClassDefBy(owner).methods.single {
            it.returnType == "V" && it.parameterTypes.size == 2 &&
                it.parameterTypes[0].startsWith(presenter.removeSuffix(";") + "$") &&
                it.parameterTypes[1] == "Z" && it.references("$owner->sServerBtnShowed:Z")
        }
        val model = method.parameterTypes[0].toString()
        val mapper = classDefBy(presenter).methods.asSequence()
            .flatMap { it.instructionsOrNull?.asSequence() ?: emptySequence() }
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .mapNotNull { it.getReference<MethodReference>() }
            .filter {
                it.returnType == model && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
            }.map { it.definingClass }.distinct().single()

        val getters = listOf("getSubIconUrl", "getGifUrl", "getOnceBubble", "getOnceBubbleIconUrl")
        val conversion = classDefBy(mapper).methods.single {
            it.returnType == model && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                it.references("Lcom/baidu/entity/pb/PoiResult\$Contents\$Button;->getSubIconUrl()Ljava/lang/String;")
        }
        val instructions = checkNotNull(conversion.instructionsOrNull).toList()
        val fields = getters.map { getter ->
            instructions.indices.filter { i ->
                val call = instructions[i].getReference<MethodReference>()
                instructions[i].opcode == Opcode.INVOKE_VIRTUAL && call?.name == getter &&
                    call.returnType == "Ljava/lang/String;" && call.parameterTypes.isEmpty()
            }.map { i ->
                val result = instructions.getOrNull(i + 1)
                val store = instructions.getOrNull(i + 2)
                val field = store?.getReference<FieldReference>()
                check(result?.opcode == Opcode.MOVE_RESULT_OBJECT && store?.opcode == Opcode.IPUT_OBJECT &&
                    result.registersUsed.single() == store.registersUsed.first() &&
                    field?.definingClass == model && field.type == "Ljava/lang/String;") {
                    "Unexpected taxi promotion field assignment: $getter"
                }
                field.toString()
            }.distinct().single()
        }
        check(fields.distinct().size == getters.size) { "Overlapping taxi promotion fields" }

        val implementation = checkNotNull(method.implementation)
        val first = implementation.instructions.first()
        check(first.opcode == Opcode.SGET_OBJECT) { "Unexpected taxi button method entry" }
        val register = first.registersUsed.single()
        check(register in 0..15 && register < method.p0Register &&
            method.p0Register + 1 <= 15) { "Unexpected taxi button register layout" }

        method.addInstructions(0, buildString {
            appendLine("if-eqz p1, :keep_taxi_button")
            appendLine("const-string v$register, \"\"")
            fields.forEach { appendLine("iput-object v$register, p1, $it") }
            append(":keep_taxi_button")
        })
    }
}
