package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.baidumap.references
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideTaxiMyPromotionsPatch = patch(
    name = "Hide Taxi My Promotions",
    description = "Hides coupon and badge entries and the promotional banner in the taxi user center.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val owner = "Lmap/android/baidu/rentcaraar/mycenter/page/MyCenterPage;"
        val response = "Lmap/android/baidu/rentcaraar/mycenter/model/MyCenterResponse;"
        val fields = listOf("discountInfo", "operationInfo").map {
            "${response.removeSuffix(";")}\$Data;->$it:Ljava/util/ArrayList;"
        }
        val method = classDefBy(owner).methods.single { candidate ->
            candidate.returnType == "Ljava/util/ArrayList;" &&
                candidate.parameterTypes.map(CharSequence::toString) == listOf(response) &&
                fields.all { candidate.references(it) }
        }.getMutableMethod()
        val instructions = checkNotNull(method.implementation).instructions
        val matches = fields.map { field ->
            val index = method.referenceIndex(Opcode.IGET_OBJECT, field)
            val register = instructions[index].registersUsed.first()
            val branch = instructions.getOrNull(index + 1)
            check(branch?.opcode == Opcode.IF_EQZ &&
                branch.registersUsed.singleOrNull() == register) {
                "Unexpected taxi user center list branch: $field"
            }
            index to register
        }
        matches.forEach { (index, register) ->
            method.replaceInstruction(index, "const/4 v$register, 0x0")
        }
    }
}
