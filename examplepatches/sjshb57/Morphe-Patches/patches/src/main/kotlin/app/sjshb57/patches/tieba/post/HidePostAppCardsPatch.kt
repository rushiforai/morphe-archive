package app.sjshb57.patches.tieba.post

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val hidePostAppCardsPatch = patch(
    name = "Hide Post App Cards",
    description = "Hides attached app download cards while keeping the main item and ordinary reviews.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Posts")

    execute {
        val parser = mutableClassDefBy("Lcom/baidu/tieba/tbadkcore/data/PostData;").methods.single {
            it.returnType == "V" && it.parameterTypes == listOf("Ltbclient/Post;", "Lcom/baidu/tbadk/core/data/ThreadData;")
        }
        val instructions = checkNotNull(parser.implementation).instructions
        val index = instructions.indices.single {
            instructions[it].opcode == Opcode.IGET_OBJECT &&
                instructions[it].getReference<FieldReference>()?.toString() == "Ltbclient/Post;->outer_item:Ltbclient/Item;" &&
                instructions[it + 1].opcode == Opcode.IF_EQZ
        }
        val guard = instructions[index + 1] as BuilderInstruction21t
        check(guard.registerA == (instructions[index] as TwoRegisterInstruction).registerA)
        val item = parser.registerName(guard.registerA)
        parser.addInstructions(
            index + 2,
            """
                iget-object t0, $item, Ltbclient/Item;->apk_detail:Ltbclient/ApkDetail;
                if-eqz t0, :keep
                iget-object t0, $item, Ltbclient/Item;->button_link:Ljava/lang/String;
                invoke-static {t0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result t0
                if-eqz t0, :skip
                :keep
            """,
            ExternalLabel("skip", guard.target.location.index)
        )
    }
}
