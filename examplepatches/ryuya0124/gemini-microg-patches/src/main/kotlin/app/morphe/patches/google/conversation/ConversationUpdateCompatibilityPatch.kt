package app.morphe.patches.google.conversation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.MethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter


val conversationUpdateCompatibilityPatch = bytecodePatch(
    name = "Conversation update warning compatibility",
    description = "Keeps chats usable when Gemini returns the recognized conversation update notice.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox"))
    extendWith(java.util.function.Supplier {
        checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream("extensions/conversation-update.bin"))
    })
    execute {
        val spec = VersionHookRegistry.target(HookId.CONVERSATION_UPDATE_WARNING, packageMetadata)
        val historyResponse = spec.value("historyResponse")
        val replyResponse = spec.value("replyResponse")
        val warningType = spec.value("warningType")
        val warningFields = listOf(spec.value("warningTitle"), spec.value("warningBody"), spec.value("warningBehavior"))
        val presence = spec.value("presenceField")
        val historyFields = listOf(spec.value("historyWarningFields") to spec.int("historyPresence"))
        val replyFields = spec.value("replyWarningFields").split(",")
            .zip(listOf(spec.int("replyPresence"), spec.int("replyThreadPresence")))
        val warning = classDefBy(warningType)
        check(warningFields.zip(listOf("Ljava/lang/String;", "Ljava/lang/String;", "I")).all { (name, type) ->
            warning.fields.any { it.name == name && it.type == type }
        }) { "Conversation warning fields changed" }

        fun profile(response: String, fields: List<Pair<String, Int>>): String {
            val definition = classDefBy(response)
            check(definition.fields.any { it.name == presence && it.type == "I" })
            check(fields.all { (name, _) -> definition.fields.any { it.name == name && it.type == warningType } })
            fun binaryName(descriptor: String) = descriptor.removePrefix("L").removeSuffix(";").replace('/', '.')
            return (listOf(binaryName(response), binaryName(warningType), presence) + warningFields +
                fields.flatMap { (name, mask) -> listOf(name, mask.toString()) }).joinToString(":")
        }

        fun inject(method: MutableMethod, profile: String, castTo: String? = null) {
            val owner = mutableClassDefBy(classDefBy(method.definingClass))
            val responseType = "Ljava/lang/Object;"
            val helperName = "morpheFilterConversationUpdate"
            check(owner.methods.none { it.name == helperName })
            val helper = MutableMethod(ImmutableMethod(
                owner.type, helperName, listOf<MethodParameter>(ImmutableMethodParameter(responseType, emptySet(), null)),
                responseType, AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
                emptySet(), emptySet(), ImmutableMethodImplementation(2, emptyList<Instruction>(), emptyList(), emptyList())
            ))
            helper.addInstructions(0, """
                const-string v0, "$profile"
                invoke-static {p0, v0}, Lapp/geminipatch/extension/ConversationUpdateCompatibility;->filter(${responseType}Ljava/lang/String;)$responseType
                move-result-object v0
                return-object v0
            """.trimIndent())
            owner.methods.add(helper)
            val registers = method.implementation!!.registerCount
            val call = """
                invoke-static/range {p1 .. p1}, ${owner.type}->$helperName($responseType)$responseType
                move-result-object p1
            """.trimIndent()
            method.addInstructions(0, call + if (castTo == null) "" else "\ncheck-cast p1, $castTo")
            check(method.implementation!!.registerCount == registers)
        }

        val history = classDefBy(requireNotNull(spec.className))
        check(history.superclass == spec.value("receiverParent")) { "Conversation history receiver changed" }
        val historyMethod = mutableClassDefBy(history).methods.single { spec.matches(it) }
        check(historyMethod.implementation!!.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string in spec.anchorStrings
        }) { "Conversation history receive anchor missing" }
        inject(historyMethod, profile(historyResponse, historyFields))

        check(spec.methodSignatures.size == spec.expectedMatches && spec.methodSignatures.isNotEmpty())
        val streamProfile = profile(replyResponse, replyFields)
        for (descriptor in spec.methodSignatures) {
            val owner = mutableClassDefBy(classDefBy(descriptor.substringBefore("->")))
            val stream = owner.methods.single {
                it.name == "<init>" && it.parameterTypes == listOf(replyResponse) && it.returnType == "V"
            }
            check(stream.implementation!!.instructions.any {
                (it as? ReferenceInstruction)?.reference?.toString() == "${owner.type}->a:$replyResponse"
            }) { "Conversation reply wrapper changed" }
            inject(stream, streamProfile, replyResponse)
        }
        VersionHookRegistry.logHook(HookId.CONVERSATION_UPDATE_WARNING, "profile", "history and reply receivers hooked")
    }
}
