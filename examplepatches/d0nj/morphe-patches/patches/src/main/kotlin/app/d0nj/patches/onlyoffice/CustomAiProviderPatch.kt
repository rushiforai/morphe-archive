package app.d0nj.patches.onlyoffice

import app.d0nj.patches.onlyoffice.Constants.COMPATIBILITY_ONLYOFFICE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val AI_PROVIDER = "Lcom/onlyoffice/ai/core/model/AiProvider;"
private const val AI_SERVICE = "Lgn/a;"
private const val CUSTOM_AI = "Lapp/d0nj/extension/onlyoffice/CustomAi;"
private const val CUSTOM_ACTIVITY = "app.d0nj.extension.onlyoffice.CustomAiActivity"

@Suppress("unused")
val customAiProviderPatch = bytecodePatch(
    name = "Custom AI provider",
    description = "Adds a Custom provider to AI settings where you can enter your own base URL " +
        "and choose the wire protocol: OpenAI chat completions, OpenAI responses, Anthropic " +
        "messages or Google Gemini.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ONLYOFFICE)

    extendWith("extensions/extension.mpe")

    dependsOn(
        resourcePatch {
            execute {
                document("AndroidManifest.xml").use { manifest ->
                    val application = manifest.getElementsByTagName("application").item(0)
                        ?: throw PatchException("Application element not found")

                    val activities = manifest.getElementsByTagName("activity")
                    val exists = (0 until activities.length).any { index ->
                        activities.item(index).attributes
                            ?.getNamedItem("android:name")?.nodeValue == CUSTOM_ACTIVITY
                    }
                    if (exists) return@execute

                    val activity = manifest.createElement("activity")
                    activity.setAttribute("android:name", CUSTOM_ACTIVITY)
                    activity.setAttribute("android:exported", "false")
                    activity.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.Dialog")
                    activity.setAttribute("android:label", "Custom AI provider")
                    application.appendChild(activity)
                }
            }
        },
    )

    execute {
        addCustomProviderConstant()

        val openAi = providerClass("gpt-image-2", "chat completions")
        val anthropic = providerClass("/v1/messages", "messages")
        val google = providerClass("/v1beta/models/", "gemini")

        patchProviderFactory(openAi.type, anthropic.type, google.type)
        patchResponsesSwitch(openAi)
        patchProviderSelector()
        patchProviderHeading()
    }
}

private fun BytecodePatchContext.addCustomProviderConstant() {
    val provider = mutableClassDefBy(AI_PROVIDER)
    val values = provider.methods.firstOrNull { it.name == "\$values" }
        ?: throw PatchException("AiProvider.values() not found")

    addRegisters(values, 3)
    values.removeInstructions(0, values.instructions.count())
    values.addInstructions(
        0,
        """
            const/4 v0, 0x7
            new-array v0, v0, [$AI_PROVIDER
            const/4 v1, 0x0
            sget-object v2, $AI_PROVIDER->ANTHROPIC:$AI_PROVIDER
            aput-object v2, v0, v1
            const/4 v1, 0x1
            sget-object v2, $AI_PROVIDER->OPENAI:$AI_PROVIDER
            aput-object v2, v0, v1
            const/4 v1, 0x2
            sget-object v2, $AI_PROVIDER->GOOGLE:$AI_PROVIDER
            aput-object v2, v0, v1
            const/4 v1, 0x3
            sget-object v2, $AI_PROVIDER->MISTRAL:$AI_PROVIDER
            aput-object v2, v0, v1
            const/4 v1, 0x4
            sget-object v2, $AI_PROVIDER->GROK:$AI_PROVIDER
            aput-object v2, v0, v1
            const/4 v1, 0x5
            sget-object v2, $AI_PROVIDER->DEEPSEEK:$AI_PROVIDER
            aput-object v2, v0, v1
            const/4 v1, 0x6
            new-instance v2, $AI_PROVIDER
            const-string v3, "CUSTOM"
            const/4 v4, 0x6
            const-string v5, "Custom"
            const-string v6, ""
            const-string v7, ""
            invoke-direct/range {v2 .. v7}, $AI_PROVIDER-><init>(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            aput-object v2, v0, v1
            return-object v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchProviderFactory(
    openAiClass: String,
    anthropicClass: String,
    googleClass: String,
) {
    val method = findFactoryMethod()
    val mutable = mutableClassDefBy(method.definingClass)
    val factory = mutable.methods.first {
        it.name == method.name && it.parameterTypes == method.parameterTypes
    }
    factory.addInstructions(
        0,
        """
            invoke-static {p0}, $CUSTOM_AI->isCustom(Ljava/lang/Object;)Z
            move-result v0
            invoke-static {v0}, $CUSTOM_AI->setActive(Z)V
            if-eqz v0, :custom_provider_plain
            const-string v0, "${openAiClass.trim('L', ';').replace('/', '.')}"
            const-string v1, "${anthropicClass.trim('L', ';').replace('/', '.')}"
            const-string v2, "${googleClass.trim('L', ';').replace('/', '.')}"
            invoke-static {v0, v1, v2}, $CUSTOM_AI->create(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $AI_SERVICE
            return-object v0
            :custom_provider_plain
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchResponsesSwitch(openAi: ClassDef) {
    val method = openAi.methods.firstOrNull {
        it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/util/List;") && it.returnType == "Z"
    } ?: throw PatchException("OpenAI responses switch not found")

    val mutable = mutableClassDefBy(openAi)
    val target = mutable.methods.first { it.name == method.name }
    addRegisters(target, 1)
    target.addInstructions(
        0,
        """
            invoke-static {}, $CUSTOM_AI->forceResponses()Z
            move-result v0
            if-eqz v0, :custom_responses_keep
            const/4 v0, 0x1
            return v0
            :custom_responses_keep
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchProviderSelector() {
    val selector = classDefBy { classDef ->
        classDef.methods.any { method ->
            method.parameterTypes == listOf(
                "Lkotlin/jvm/functions/Function1;",
                AI_PROVIDER,
                "Lp1/b3;",
            ) && method.returnType == "Llr/o0;" && method.hasString("\$onChange")
        }
    } ?: throw PatchException("AI provider selector not found")

    val method = selector.methods.first { it.hasString("\$onChange") }
    val mutable = mutableClassDefBy(selector)
    val target = mutable.methods.first { it.name == method.name }
    target.addInstructions(0, "invoke-static {p1}, $CUSTOM_AI->onProviderSelected(Ljava/lang/Object;)V")
}

private fun BytecodePatchContext.patchProviderHeading() {
    val selector = classDefBy { classDef ->
        classDef.methods.any { method -> method.hasString("\$onChange") }
    } ?: throw PatchException("AI settings screen not found")
    val screenType = selector.type.substringBeforeLast('$') + ";"
    val screen = mutableClassDefBy(screenType)
    val method = screen.methods.firstOrNull {
        it.parameterTypes == listOf(AI_PROVIDER) &&
            it.returnType == "I" &&
            it.implementation?.instructions?.any { instruction -> instruction.opcode == Opcode.PACKED_SWITCH } == true
    } ?: throw PatchException("AI provider heading not found")

    method.addInstructions(
        0,
        """
            invoke-static {p0}, $CUSTOM_AI->isCustom(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :custom_heading_keep
            sget p0, Lsn/l;->b1:I
            return p0
            :custom_heading_keep
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.findFactoryMethod(): Method {
    var found: Method? = null
    classDefForEach { classDef ->
        if (found != null) return@classDefForEach
        for (method in classDef.methods) {
            if (method.parameterTypes != listOf(AI_PROVIDER)) continue
            if (method.returnType != AI_SERVICE) continue
            if (method.implementation?.instructions?.any { it.opcode == Opcode.PACKED_SWITCH } == true) {
                found = method
                break
            }
        }
    }
    return found ?: throw PatchException("AI provider factory not found")
}

private fun BytecodePatchContext.providerClass(string: String, label: String): ClassDef {
    val matches = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.interfaces.contains(AI_SERVICE) && classDef.hasString(string)) {
            matches.add(classDef)
        }
    }
    return when {
        matches.size == 1 -> matches.first()
        matches.isEmpty() -> throw PatchException("AI $label provider not found")
        else -> matches.firstOrNull { it.hasString("/v1/chat/completions") }
            ?: matches.first()
    }
}

private fun ClassDef.hasString(value: String): Boolean = methods.any { it.hasString(value) }

private fun Method.hasString(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        instruction is ReferenceInstruction &&
            (instruction.reference as? StringReference)?.string == value
    } == true

private fun addRegisters(method: MutableMethod, count: Int) {
    val adder = MutableMethod::class.java.getDeclaredMethod(
        "addRegistersBeforeParameters\$morphe_patcher",
        Int::class.javaPrimitiveType,
    )
    adder.isAccessible = true
    adder.invoke(method, count)
}
