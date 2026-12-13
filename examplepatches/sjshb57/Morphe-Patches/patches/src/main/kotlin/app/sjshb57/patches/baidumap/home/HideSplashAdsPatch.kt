package app.sjshb57.patches.baidumap.home

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.hasBranchTargetIn
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideSplashAdsPatch = patch(
    name = "Hide Splash Ads",
    description = "Skips the home map startup and resume advertisement display paths.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Ads")

    execute {
        val owner = "Lcom/baidu/baidumaps/operation/splash/HomeSplashPresenter;"
        val methods = mutableClassDefBy(owner).methods
        val display = methods.single { method ->
            method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "Z", "Ljava/lang/String;") &&
                (method as Method).instructionsOrNull?.any {
                    it.opcode == Opcode.NEW_INSTANCE && it.getReference<Reference>().toString() ==
                        "Lcom/baidu/baidumaps/splash/view/SplashViewContainer;"
                } == true && (method as Method).instructionsOrNull?.any {
                    it.getReference<Reference>().toString() ==
                        "Landroid/app/Activity;->addContentView(Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V"
                } == true
        }
        val show = "$owner->${display.name}(Ljava/lang/String;ZLjava/lang/String;)V"
        val callers = methods.filter { method ->
            (method as Method).instructionsOrNull?.any {
                it.opcode == Opcode.INVOKE_VIRTUAL && it.getReference<Reference>().toString() == show
            } == true
        }
        check(callers.size == 2) { "Unexpected splash display callers" }
        val cold = callers.single { it.parameterTypes.isEmpty() && it.returnType == "V" }
        val warm = callers.single { it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && it.returnType == "V" }
        val coldImpl = checkNotNull(cold.implementation)
        val warmImpl = checkNotNull(warm.implementation)
        val ci = coldImpl.instructions
        val wi = warmImpl.instructions
        fun ref(instruction: Instruction?) = instruction?.getReference<Reference>()
        fun isText(instruction: Instruction?, text: String) = instruction?.getReference<StringReference>()?.string == text
        val coldCall = ci.indices.single { ref(ci[it]).toString() == show }
        val warmCall = wi.indices.single { ref(wi[it]).toString() == show }

        val notLauncher = ci.indices.single { isText(ci[it], "notLauncher") }
        val fallback = notLauncher + 2
        val pattern = listOf(Opcode.SGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC,
            Opcode.MOVE_RESULT, Opcode.XOR_INT_2ADDR, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID)
        check(ci.drop(fallback).take(pattern.size).map { it.opcode } == pattern &&
            ref(ci[fallback + 2]).toString() == "Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z" &&
            (0 until fallback).count { index ->
                ci.drop(index).take(pattern.size).map { it.opcode } == pattern &&
                    ref(ci[index + 5]) == ref(ci[fallback + 5])
            } >= 2 && fallback + pattern.size <= coldCall &&
            ci.getOrNull(coldCall + 1)?.opcode == Opcode.RETURN_VOID) { "Unexpected startup notification path" }

        val coldStart = coldCall - 2
        val result = ci.getOrNull(coldCall - 1)
        val flag = ci[fallback + 4]
        val source = ref(ci.getOrNull(coldStart)).toString()
        check(coldStart == fallback + pattern.size &&
            ci[coldStart].opcode == Opcode.INVOKE_STATIC &&
            source.startsWith("Lcom/baidu/baidumaps/splash/SplashAdManager;->") &&
            source.endsWith("()Ljava/lang/String;") &&
            result?.opcode == Opcode.MOVE_RESULT_OBJECT && result.registersUsed.single() == flag.registersUsed.first() &&
            coldImpl.tryBlocks.isEmpty() &&
            !ci.hasBranchTargetIn((coldStart + 1)..coldCall)) { "Unexpected cold splash data path" }

        val warmBranch = warmCall - 3
        check(wi.getOrNull(warmBranch)?.opcode == Opcode.IF_EQZ &&
            isText(wi.getOrNull(warmBranch + 1), "active") &&
            wi.getOrNull(warmBranch + 2)?.opcode == Opcode.IPUT_OBJECT &&
            ref(wi[warmBranch + 2]) == ref(ci[fallback + 1]) &&
            (wi[warmBranch] as BuilderOffsetInstruction).target.location.index == warmCall + 1) {
            "Unexpected resume splash branch"
        }

        cold.replaceInstruction(coldStart, BuilderInstruction30t(Opcode.GOTO_32, coldImpl.newLabelForIndex(fallback)))
        cold.removeInstructions(coldStart + 1, 2)
        warm.replaceInstruction(warmBranch, BuilderInstruction30t(Opcode.GOTO_32, warmImpl.newLabelForIndex(warmCall + 1)))
    }
}
