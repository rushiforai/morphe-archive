package app.aqua.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private data class MessageAdsMatch(
    val method: MutableMethod,
    val insertionIndex: Int,
    val nextIndex: Int,
)

@Suppress("unused")
val hideMessageAdsPatch = patch(
    name = "Hide ads in Messages",
    description = "Hide Z Instant Ads rows in Zalo's Messages page when enabled in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        var adRowClass: String? = null
        classDefForEach { classDef ->
            if (classDef.superclass != "Ljava/lang/Object;" && classDef.type != "Ljava/lang/Object;") {
                val hasStableAdId = classDef.methods.any { method ->
                    method.returnType == "Ljava/lang/String;" &&
                        method.implementation?.instructions?.any { instruction ->
                            instruction.opcode == Opcode.CONST_STRING &&
                                (instruction as? ReferenceInstruction)?.reference.toString() == "zinstant_ads"
                        } == true
                }
                if (hasStableAdId) {
                    check(adRowClass == null)
                    adRowClass = classDef.type
                }
            }
        }
        val rowClass = checkNotNull(adRowClass)
        val matches = mutableListOf<MessageAdsMatch>()

        classDefForEach { classDef ->
            classDef.methods
                .filter { method ->
                    method.accessFlags and AccessFlags.ABSTRACT.value == 0 &&
                        method.returnType == "V" &&
                        method.parameterTypes.firstOrNull() == "Ljava/util/ArrayList;" &&
                        method.implementation != null
                }
                .forEach { original ->
                    val instructions = original.implementation!!.instructions.toList()
                    instructions.indices.filter { index ->
                        index + 5 < instructions.size &&
                            instructions[index].opcode == Opcode.NEW_INSTANCE &&
                            (instructions[index] as? ReferenceInstruction)?.reference.toString() == rowClass &&
                            instructions[index + 1].opcode == Opcode.INVOKE_DIRECT &&
                            ((instructions[index + 1] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                                it.definingClass == rowClass && it.name == "<init>" &&
                                    it.parameterTypes.size == 1
                            } == true &&
                            instructions[index + 2].opcode == Opcode.ADD_INT_LIT8 &&
                            instructions[index + 3].opcode == Opcode.INVOKE_VIRTUAL &&
                            (instructions[index + 3] as? ReferenceInstruction)?.reference.toString() ==
                            "Ljava/util/ArrayList;->add(ILjava/lang/Object;)V" &&
                            instructions[index + 4].opcode == Opcode.MOVE &&
                            instructions[index + 5].opcode == Opcode.GOTO
                    }.forEach { index ->
                        val mutableClassDef = mutableClassDefBy(classDef)
                        val method = mutableClassDef.methods.single {
                            it.name == original.name &&
                                it.parameterTypes == original.parameterTypes &&
                                it.returnType == original.returnType
                        }
                        matches.add(MessageAdsMatch(method, index, index + 5))
                    }
                }
        }

        check(matches.size == 1) { "Expected one Messages ad row builder, found ${matches.size}" }
        val match = matches.single()
        val instructions = match.method.implementation!!.instructions.toList()
        // instructions[insertionIndex] is `new-instance v<scratch>, rowClass`, so scratch is dead
        // on the fall-through path and unused at the loop-back goto (nextIndex).
        val scratch = (instructions[match.insertionIndex] as OneRegisterInstruction).registerA
        check(scratch < 16)
        match.method.addInstructions(
            match.insertionIndex,
            """
                invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
                move-result-object v$scratch
                invoke-static {v$scratch}, $MESSAGES_TAB->isMessageAdsHidden(Landroid/content/Context;)Z
                move-result v$scratch
                if-eqz v$scratch, :aqua_show_message_ad
                goto :aqua_next_message_ad
            """.trimIndent(),
            ExternalLabel("aqua_show_message_ad", instructions[match.insertionIndex]),
            ExternalLabel("aqua_next_message_ad", instructions[match.nextIndex]),
        )

        val repoClass = classDefBy(match.method.definingClass)
        val singletonMethod = repoClass.methods.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.isEmpty() &&
                it.returnType == repoClass.type
        }?.name
        val builderSig = match.method.parameterTypes.joinToString("", "(", ")")
        val builderRef = "${match.method.definingClass}->${match.method.name}${builderSig}V"
        val runnerClasses = mutableSetOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { m ->
                    m.name == "run" && m.parameterTypes.isEmpty() &&
                        m.implementation?.instructions?.any {
                            (it as? ReferenceInstruction)?.reference?.toString() == builderRef
                        } == true
                }
            ) {
                runnerClasses += classDef.type
            }
        }
        val refreshMethod = repoClass.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name != "<init>" &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "V" &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        (it as ReferenceInstruction).reference.toString() in runnerClasses
                } == true
        }?.name

        if (singletonMethod != null && refreshMethod != null) {
            val messagesTab = mutableClassDefBy(MESSAGES_TAB)
            fun bakeString(stub: String, value: String) {
                val method = messagesTab.methods.single { it.name == stub && it.parameterTypes.isEmpty() }
                repeat(method.implementation!!.instructions.size) { method.implementation!!.removeInstruction(0) }
                method.addInstructions(0, "const-string v0, \"$value\"\nreturn-object v0")
            }
            bakeString("repositoryClass", repoClass.type.removePrefix("L").removeSuffix(";").replace('/', '.'))
            bakeString("singletonMethod", singletonMethod)
            bakeString("refreshMethod", refreshMethod)
        }

        attachAquaSettings("attachMessageAds")
    }
}
