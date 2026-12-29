package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hidePostBannerAdsPatch = patch(
    name = "Hide Post Banner Ads",
    description = "Hides post header banners, including cached, fallback and deferred ads.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val header = mutableClassDefBy("Lcom/baidu/tieba/pb/legacy/header/LegacyHeaderBusinessKt;")
        val banner = header.methods.single { it.hasString("PB Banner异步接口缓存返回") }
        val marker = " stage=banner_fallback_add pos="
        val hosts = classDefByStrings(marker)
        check(hosts.size == 2) { "Expected 2 post banner hosts, found ${hosts.size}" }
        hosts.forEach { owner ->
            val method = mutableClassDefBy(owner).methods.single { it.hasString(marker) }
            val instructions = checkNotNull(method.implementation).instructions
            val call = instructions.indices.single {
                instructions[it].getReference<MethodReference>() == banner
            }
            val loaded = instructions[call + 2] as BuilderOffsetInstruction
            val empty = instructions[call + 5] as BuilderOffsetInstruction
            check(instructions[call + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                loaded.opcode == Opcode.IF_NEZ && empty.opcode == Opcode.IF_EQZ &&
                instructions[call + 3].opcode == Opcode.IGET_OBJECT &&
                instructions[call + 4].opcode == Opcode.IGET_OBJECT &&
                loaded.target.location == empty.target.location)
            method.replaceInstruction(call + 2, BuilderInstruction20t(Opcode.GOTO_16, empty.target))
        }

        for (label in listOf("adEmpty", "pb_banner")) {
            header.methods.single { it.returnType == banner.returnType && it.hasString(label) }.returnEarly(null)
        }
        banner.returnEarly(null)
    }
}
