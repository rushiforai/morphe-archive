package app.sjshb57.patches.tieba.post

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.readsObject
import app.sjshb57.patches.tieba.referenceIndex
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction

@Suppress("unused")
val hideCommentEmojiPromotionsPatch = patch(
    name = "Hide Comment Emoji Promotions",
    description = "Hides reuse and AI emoji creation prompts below comments.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Posts")

    execute {
        val meme = "Ltbclient/SpriteMemeInfo;"
        val checks = mutableClassDefBy("Lcom/baidu/tieba/tbadkcore/data/PostData;").methods.filter {
            it.returnType == "Z" && it.parameterTypes.isEmpty() &&
                it.readsObject("$meme->use_same_guide:Ljava/lang/String;")
        }
        check(checks.size == 2) { "Expected 2 meme guide checks, found ${checks.size}" }
        val reuse = checks.single { it.readsObject("$meme->use_same_text:Ljava/lang/String;") }
        val marker = "spriteMemeInfo.use_same_guide"
        val holder = "Lcom/baidu/tieba/pb/widget/holder/PbCommenFloorItemViewHolder;"
        val legacy = classDefByStrings(marker).single { candidate ->
            candidate.methods.any { holder in it.parameterTypes && it.hasString(marker) }
        }
        val bind = mutableClassDefBy(legacy).methods.single { it.hasString(marker) && holder in it.parameterTypes }
        val body = checkNotNull(bind.implementation).instructions
        val guard = bind.referenceIndex(Opcode.INVOKE_VIRTUAL, reuse.toString()) + 2
        val show = body[guard] as BuilderOffsetInstruction
        check(show.opcode == Opcode.IF_NEZ)
        val fallback = (guard + 1 until show.target.location.index).single {
            val branch = body[it] as? BuilderOffsetInstruction
            branch?.opcode == Opcode.IF_EQZ && branch.target.location == show.target.location
        }
        bind.removeInstruction(fallback)
        checks.forEach { it.returnEarly(false) }
    }
}
