package app.sjshb57.patches.baidumap.home

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideHomeTaxiCornerBadgePatch = patch(
    name = "Hide Home Taxi Corner Badge",
    description = "Hides the promotional badge on the taxi tab of the home bottom bar.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Home")

    execute {
        val owner = "Lcom/baidu/baidumaps/aihome/panel/presenter/TabRedPointPresenter;"
        val method = classDefBy(owner).methods.single {
            it.name == "updateView" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Ljava/util/List;")
        }.getMutableMethod()
        val instructions = checkNotNull(method.implementation).instructions
        val index = instructions.indices.single {
            instructions[it].opcode == Opcode.CONST_STRING &&
                instructions[it].getReference<StringReference>()?.string == "rentcar"
        }
        val equals = instructions[index + 1]
        val result = instructions[index + 2]
        val branch = instructions[index + 3] as? BuilderOffsetInstruction
        val miss = instructions[index + 4] as? BuilderOffsetInstruction
        val selector = instructions[index + 5]
        val next = instructions[index + 6] as? BuilderOffsetInstruction
        check(equals.opcode == Opcode.INVOKE_VIRTUAL &&
            equals.getReference<MethodReference>()?.toString() == "Ljava/lang/String;->equals(Ljava/lang/Object;)Z" &&
            equals.registersUsed.last() == instructions[index].registersUsed.single() &&
            result.opcode == Opcode.MOVE_RESULT && branch?.opcode == Opcode.IF_NEZ &&
            branch.registersUsed == result.registersUsed &&
            branch.target.location.index == index + 5 &&
            selector.opcode == Opcode.CONST_4 &&
            miss?.opcode == Opcode.GOTO && next?.opcode == Opcode.GOTO &&
            miss.target.location.index == next.target.location.index) {
            "Unexpected home taxi badge selector"
        }

        val register = selector.registersUsed.single()
        val dispatchIndex = next.target.location.index
        val dispatch = instructions[dispatchIndex] as? BuilderOffsetInstruction
        check(dispatch?.opcode == Opcode.PACKED_SWITCH && dispatch.registersUsed == listOf(register)) {
            "Unexpected home badge dispatch"
        }
        val payload = instructions[dispatch.target.location.index] as BuilderSwitchPayload
        val key = (selector as NarrowLiteralInstruction).narrowLiteral
        val caseStart = payload.switchElements.single { it.key == key }.target.location.index
        val caseEnd = payload.switchElements.map { it.target.location.index }.filter { it > caseStart }.min()
        val defaultBranch = instructions[dispatchIndex + 1] as? BuilderOffsetInstruction
        check(-1 !in payload.switchElements.map { it.key } &&
            instructions.subList(0, index).any {
                it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == -1 &&
                    it.registersUsed == listOf(register)
            } &&
            defaultBranch?.opcode == Opcode.GOTO &&
            instructions[defaultBranch.target.location.index].getReference<MethodReference>()?.toString() ==
                "Ljava/util/Iterator;->hasNext()Z") {
            "Unexpected home badge default path"
        }

        val taxiCase = instructions.subList(caseStart, caseEnd)
        val binding = "Lcom/baidu/baidumaps/databinding/AiHomeUFOBinding;"
        check(taxiCase.any { it.getReference<StringReference>()?.string == "taxi" } &&
            listOf("tagThirdStub", "tagFourthStub").all { name ->
                taxiCase.count {
                    it.opcode == Opcode.IGET_OBJECT &&
                        it.getReference<FieldReference>()?.toString() == "$binding->$name:Landroidx/databinding/ViewStubProxy;"
                } == 1
            } &&
            taxiCase.count {
                it.opcode == Opcode.INVOKE_DIRECT && it.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass == owner && ref.name == "showTag" && ref.returnType == "V"
                } == true
            } == 2) { "Unexpected home taxi badge case" }

        method.replaceInstruction(index + 5, "const/4 v$register, -0x1")
    }
}
