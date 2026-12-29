package community.prism.vaporgram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c

@Suppress("unused")
val hideAdItems = patch(
    name = "Hide AD-marked effects and frames",
    description = "Collapse the entire thumbnail for ad-supported items. Does not unlock them.",
    default = true
) {
    compatibleWith(vaporgram)
    dependsOn(prismExtension)
    execute {
        requireSupportedVersion()
        for (kind in listOf("Effect", "Frame")) {
            val binding = "L${PACKAGE.replace('.', '/')}/databinding/${kind}ItemBinding;"
            val match = object : Fingerprint(
                name = "onBindViewHolder", isStatic = false, returnType = "V",
                parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;", "I"),
                filters = listOf(
                    methodCall(smali = "Ljava/util/ArrayList;->get(I)Ljava/lang/Object;"),
                    fieldAccess(opcode = Opcode.IGET_OBJECT, type = binding),
                    fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = binding, type = "Landroid/widget/TextView;"),
                    fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
                    methodCall(smali = "Landroid/view/View;->setVisibility(I)V")
                )
            ) {}.matchAll(1..1).single()
            val code = checkNotNull(match.method.implementation).instructions
            val badge = match.instructionMatches[2].index
            val setter = match.instructionMatches.last().index
            val call = code[setter] as Instruction35c
            check(setter - badge in 4..9 && call.registerCount == 2 &&
                (code[badge] as TwoRegisterInstruction).registerA == call.registerC)
            match.method.addInstructions(setter + 1,
                "invoke-static {v${call.registerC}}, Lcommunity/prism/extension/AdItems;->bind(Landroid/view/View;)V")
        }
    }
}
