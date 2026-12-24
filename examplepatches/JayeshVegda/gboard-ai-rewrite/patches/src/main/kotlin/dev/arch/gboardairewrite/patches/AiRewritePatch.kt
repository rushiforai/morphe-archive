package dev.arch.gboardairewrite.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
internal const val VERIFIED_GBOARD_18_8_3_VERSION = "18.8.3.1022711984-release-arm64-v8a"
internal val COMPATIBILITY_GBOARD = Compatibility(
    name = "Gboard",
    packageName = GBOARD_PACKAGE,
    appIconColor = 0x1A73E8,
    targets = listOf(
        AppTarget(
            version = VERIFIED_GBOARD_18_8_3_VERSION,
            isExperimental = false,
            description = "Verified target (stacks cleanly with Gboard-patches and Rambler Enhancements).",
        ),
    ),
)

private const val DYNAMIC_CONFIG_TYPE = "Ldev/arch/gboardairewrite/AiRewriteDynamicConfig;"
private const val SESSION_MANAGER_TYPE = "Ldev/arch/gboardairewrite/AiRewriteSessionManager;"
private const val HOST_BRIDGE_TYPE = "Ldev/arch/gboardairewrite/AiRewriteHostBridge;"
private const val EDITOR_INFO_TYPE = "Landroid/view/inputmethod/EditorInfo;"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val SETTINGS_ACTIVITY_CLASS = "dev.arch.gboardairewrite.AiRewriteSettingsActivity"
private const val OPEN_SETTINGS_ACTION = "dev.arch.gboardairewrite.OPEN_SETTINGS"
private const val DRAWABLE_ICON_SPARKLES = "@drawable/ic_ai_rewrite_sparkles"

internal val aiRewriteSettingsResourcePatch = resourcePatch(
    description = "Registers the Material You One-Tap AI Rewrite settings activity and fallback settings entry.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        document("AndroidManifest.xml").use { manifestDoc ->
            registerSettingsActivity(manifestDoc)
        }

        val iconTarget = get("res/drawable/ic_ai_rewrite_sparkles.xml", false)
        iconTarget.parentFile?.mkdirs()
        iconTarget.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp"
                android:height="24dp"
                android:viewportWidth="24"
                android:viewportHeight="24"
                android:tint="?android:attr/colorControlNormal">
                <path
                    android:fillColor="#FFFFFFFF"
                    android:pathData="M10.2,5.8 L12.2,10.6 L17.0,12.6 L12.2,14.6 L10.2,19.4 L8.2,14.6 L3.4,12.6 L8.2,10.6 Z M18.2,2.8 L19.2,5.2 L21.6,6.2 L19.2,7.2 L18.2,9.6 L17.2,7.2 L14.8,6.2 L17.2,5.2 Z M17.8,15.4 L18.55,17.05 L20.2,17.8 L18.55,18.55 L17.8,20.2 L17.05,18.55 L15.4,17.8 L17.05,17.05 Z" />
            </vector>
            """.trimIndent() + "\n",
            Charsets.UTF_8,
        )

        val stringsPath = "res/values/strings.xml"
        if (get(stringsPath).isFile) {
            document(stringsPath).use { stringsDoc ->
                ensureString(stringsDoc, "ai_rewrite_settings_title", "One-Tap AI Rewrite")
                ensureString(
                    stringsDoc,
                    "ai_rewrite_settings_summary",
                    "Configure ✨ quick button, British English & Rambler prompts, strength, and auto-send",
                )
            }
        }

        val candidateXmls = listOf(
            "res/xml/setting_rambler_voice_typing.xml",
            "res/xml/setting_jetson_voice.xml",
            "res/xml/setting_voice_unified.xml",
            "res/xml/setting_voice.xml",
        )
        for (xmlPath in candidateXmls) {
            if (!get(xmlPath).isFile) continue
            document(xmlPath).use { screenDoc ->
                injectVoiceSettingsFallbackEntry(screenDoc)
            }
        }
    }
}

@Suppress("unused")
val oneTapAiRewritePatch = bytecodePatch(
    name = "One-Tap AI Rewrite Button",
    description = "Adds a permanent ✨ AI Rewrite button beside Gboard's microphone icon (all languages), a Material You settings hub inside Patches & Rambler Enhancements, synced Rambler prompts, and optional Auto-Send.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(aiRewriteSettingsResourcePatch)
    extendWith("extensions/gboard-ai-rewrite.rve")

    execute {
        val imeTargets = AiRewriteDynamicResolver.resolveImeLifecycleTargets(this)
        val genAiTargets = AiRewriteDynamicResolver.resolveGenAiTargets(this)
        val ramblerS3Targets = AiRewriteDynamicResolver.resolveRamblerS3Targets(
            this,
            "L${genAiTargets.immutableListClass.replace('.', '/')};",
        )
        val appTargets = AiRewriteDynamicResolver.resolveAppStartupTargets(this)

        installImeLifecycleHooks(imeTargets)
        if (appTargets != null) {
            installAppStartupHook(appTargets)
        }
        rewriteDynamicConfigClinit(genAiTargets, ramblerS3Targets)
    }
}

private fun installAppStartupHook(targets: AppStartupTargets) {
    val onCreate = targets.onCreateMethod
    val origHelperName = "aiRewrite\$origAppOnCreate"
    if (targets.ownerClass.methods.none { it.name == origHelperName }) {
        wrapInstanceMethod(
            owner = targets.ownerClass,
            original = onCreate,
            helperName = origHelperName,
            wrapperRegisters = 2,
            wrapperBody = """
                invoke-direct {p0}, ${targets.ownerClass.type}->$origHelperName()V
                invoke-static/range {p0 .. p0}, $HOST_BRIDGE_TYPE->install(Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )
    }
}

private fun installImeLifecycleHooks(targets: ImeLifecycleTargets) {
    val startView = targets.onStartInputView
    val origHelperName = "aiRewrite\$origOnStartInputView"
    if (targets.imeClass.methods.none { it.name == origHelperName }) {
        wrapInstanceMethod(
            owner = targets.imeClass,
            original = startView,
            helperName = origHelperName,
            wrapperRegisters = 4,
            wrapperBody = """
                invoke-direct {p0, p1, p2}, ${targets.imeClass.type}->$origHelperName(${EDITOR_INFO_TYPE}Z)V
                invoke-static {p0, p1}, $SESSION_MANAGER_TYPE->onStartInputView(Ljava/lang/Object;$EDITOR_INFO_TYPE)V
                return-void
            """.trimIndent(),
        )
    }

    prependVoidCallIfMissing(
        targets.onStartInput,
        SESSION_MANAGER_TYPE,
        "onInputChanged",
    )
    prependVoidCallIfMissing(
        targets.onFinishInputView,
        SESSION_MANAGER_TYPE,
        "onInputEnded",
    )
    prependVoidCallIfMissing(
        targets.onFinishInput,
        SESSION_MANAGER_TYPE,
        "onInputEnded",
    )
    prependVoidCallIfMissing(
        targets.onWindowHidden,
        SESSION_MANAGER_TYPE,
        "onInputEnded",
    )

    val destroyInsns = targets.onDestroy.implementation?.instructions.orEmpty()
    val hasDestroyHook = destroyInsns.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == SESSION_MANAGER_TYPE && ref.name == "onServiceDestroyed"
    }
    if (!hasDestroyHook) {
        targets.onDestroy.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $SESSION_MANAGER_TYPE->onServiceDestroyed(Ljava/lang/Object;)V",
        )
    }
}

private fun prependVoidCallIfMissing(
    method: MutableMethod,
    ownerType: String,
    methodName: String,
) {
    val insns = method.implementation?.instructions.orEmpty()
    val alreadyHooked = insns.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == ownerType && ref.name == methodName
    }
    if (!alreadyHooked) {
        method.addInstructions(
            0,
            "invoke-static {}, $ownerType->$methodName()V",
        )
    }
}

private fun wrapInstanceMethod(
    owner: MutableClass,
    original: MutableMethod,
    helperName: String,
    wrapperRegisters: Int,
    wrapperBody: String,
) {
    val origImpl = original.implementation
        ?: throw PatchException("Cannot wrap abstract method ${owner.type}->${original.name}")
    val helper = ImmutableMethod(
        owner.type,
        helperName,
        original.parameters,
        original.returnType,
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        emptySet(),
        emptySet(),
        origImpl,
    ).toMutable()
    val wrapper = ImmutableMethod(
        owner.type,
        original.name,
        original.parameters,
        original.returnType,
        original.accessFlags,
        original.annotations,
        original.hiddenApiRestrictions,
        MutableMethodImplementation(wrapperRegisters),
    ).toMutable()
    wrapper.addInstructions(0, wrapperBody)
    owner.methods.remove(original)
    owner.methods.add(helper)
    owner.methods.add(wrapper)
}

context(context: BytecodePatchContext)
private fun rewriteDynamicConfigClinit(
    targets: GenAiTargets,
    ramblerTargets: RamblerS3Targets,
) {
    val configClass = runCatching { context.mutableClassDefBy(DYNAMIC_CONFIG_TYPE) }.getOrNull()
        ?: throw PatchException("Missing $DYNAMIC_CONFIG_TYPE in extension")

    configClass.methods.removeAll { it.name == "<clinit>" }
    val clinit = ImmutableMethod(
        configClass.type,
        "<clinit>",
        emptyList(),
        "V",
        AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(2),
    ).toMutable()

    val sb = StringBuilder()
    fun putStr(fieldName: String, value: String) {
        val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
        sb.appendLine("const-string v0, \"$escaped\"")
        sb.appendLine("sput-object v0, $DYNAMIC_CONFIG_TYPE->$fieldName:Ljava/lang/String;")
    }

    putStr("GENAI_GRPC_CLIENT_CLASS", AiRewriteDynamicResolver.descriptorToJavaName(targets.grpcClientClass.type))
    putStr("GENAI_CLIENT_PROMPT_METHOD", targets.promptMethodName)
    putStr("METRICS_SINGLETON_CLASS", targets.metricsSingletonClass)
    putStr("METRICS_SINGLETON_METHOD", targets.metricsSingletonMethod)
    putStr("GENAI_MESSAGE_CLASS", targets.messageClass)
    putStr("GENAI_MESSAGE_TEXT_FACTORY", targets.messageTextFactory)
    putStr("IMMUTABLE_LIST_CLASS", targets.immutableListClass)
    putStr("IMMUTABLE_LIST_OF_METHOD", targets.immutableListOfMethod)
    putStr("IMMUTABLE_LIST_COPY_METHOD", ramblerTargets.immutableListCopyMethod)
    putStr("RESPONSE_CLASS", targets.responseClass)
    putStr("RESPONSE_TEXT_FIELD", targets.responseTextField)
    putStr("RESPONSE_STATUS_FIELD", targets.responseStatusField)
    putStr("NATIVE_PROMPTER_CLASS", targets.nativePrompterClass)
    putStr("NATIVE_PARSE_DRAFTS_METHOD", targets.nativeParseDraftsMethod)

    putStr("S3_NETWORK_RECOGNIZER_CLASS", ramblerTargets.networkRecognizerClass)
    putStr("S3_START_LISTENING_METHOD", ramblerTargets.startListeningMethod)
    putStr("S3_CANCEL_METHOD", ramblerTargets.cancelMethod)
    putStr("S3_RECOGNITION_PARAMS_CLASS", ramblerTargets.recognitionParamsClass)
    putStr("S3_HEADER_PRODUCER_INTF", ramblerTargets.headerProducerIntf)
    putStr("S3_HEADER_MUTATOR_CLASS", ramblerTargets.headerMutatorClass)
    putStr("S3_CALLBACK_INTERFACE", ramblerTargets.callbackInterface)
    putStr("S3_AUDIO_DUMPER_CLASS", ramblerTargets.audioDumperClass)
    putStr("S3_AUDIO_HELPER_CLASS", ramblerTargets.audioHelperClass)
    putStr("S3_SESSION_PARAMS_CLASS", ramblerTargets.sessionParamsClass)
    putStr("S3_FALLBACK_REASON_ENUM", ramblerTargets.fallbackReasonEnum)
    putStr("LANGUAGE_TAG_CLASS", ramblerTargets.languageTagClass)
    putStr("LANGUAGE_TAG_FROM_LOCALE_METHOD", ramblerTargets.languageTagFromLocaleMethod)
    putStr("SURROUNDING_TEXT_CLASS", ramblerTargets.surroundingTextClass)
    putStr("SURROUNDING_TEXT_OF_METHOD", ramblerTargets.surroundingTextOfMethod)
    putStr("FUTURES_CLASS", ramblerTargets.futuresClass)
    putStr("FUTURES_IMMEDIATE_METHOD", ramblerTargets.futuresImmediateMethod)
    putStr("S3_CALLBACK_ON_RESULTS_METHOD", ramblerTargets.onResultsMethod)
    putStr("S3_CALLBACK_ON_PARTIALS_METHOD", ramblerTargets.onPartialsMethod)
    putStr("S3_CALLBACK_ON_ERROR_METHOD", ramblerTargets.onErrorMethod)
    putStr("S3_CALLBACK_ON_FINISHED_METHOD", ramblerTargets.onFinishedMethod)
    putStr("S3_CALLBACK_ON_TERMINATED_METHOD", ramblerTargets.onTerminatedMethod)
    putStr("SPAN_CLASS", ramblerTargets.spanClass)
    putStr("SPAN_TEXT_FIELD", ramblerTargets.spanTextField)
    putStr("SPAN_IS_FINAL_FIELD", ramblerTargets.spanIsFinalField)
    putStr("SPAN_VOICE_ACTION_FIELD", ramblerTargets.spanVoiceActionField)
    putStr("VOICE_ACTION_CLASS", ramblerTargets.voiceActionClass)
    putStr("VOICE_ACTION_INTENT_FIELD", ramblerTargets.voiceActionIntentField)
    putStr("VOICE_ACTION_EDITED_TEXT_FIELD", ramblerTargets.voiceActionEditedTextField)
    putStr("EDITED_TEXT_CLASS", ramblerTargets.editedTextClass)
    putStr("EDITED_TEXT_BEFORE_FIELD", ramblerTargets.editedTextBeforeField)
    putStr("EDITED_TEXT_TARGET_FIELD", ramblerTargets.editedTextTargetField)
    putStr("EDITED_TEXT_AFTER_FIELD", ramblerTargets.editedTextAfterField)
    sb.appendLine("return-void")

    clinit.addInstructions(0, sb.toString().trimIndent())
    configClass.methods.add(clinit)
}

private fun registerSettingsActivity(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: throw PatchException("AndroidManifest.xml is missing <application>")

    val existing = application.childElements("activity").firstOrNull {
        it.androidAttr("name") == SETTINGS_ACTIVITY_CLASS
    }
    val activity = existing ?: manifestDoc.createElement("activity").also(application::appendChild)
    activity.setAndroidAttr("name", SETTINGS_ACTIVITY_CLASS)
    activity.setAndroidAttr("exported", "false")
    activity.setAndroidAttr("theme", "@android:style/Theme.DeviceDefault.Settings")
    activity.setAndroidAttr("label", "@string/ai_rewrite_settings_title")
    activity.setAndroidAttr("configChanges", "orientation|screenSize")

    val filter = activity.childElements("intent-filter").firstOrNull { f ->
        f.childElements("action").any { it.androidAttr("name") == OPEN_SETTINGS_ACTION }
    } ?: manifestDoc.createElement("intent-filter").also(activity::appendChild)

    if (filter.childElements("action").none { it.androidAttr("name") == OPEN_SETTINGS_ACTION }) {
        filter.appendChild(
            manifestDoc.createElement("action").apply {
                setAndroidAttr("name", OPEN_SETTINGS_ACTION)
            },
        )
    }
    if (filter.childElements("category").none { it.androidAttr("name") == "android.intent.category.DEFAULT" }) {
        filter.appendChild(
            manifestDoc.createElement("category").apply {
                setAndroidAttr("name", "android.intent.category.DEFAULT")
            },
        )
    }
}

private fun injectVoiceSettingsFallbackEntry(screenDoc: Document) {
    if (screenDoc.hasPreferenceKey("ai_rewrite_settings_entry")) {
        return
    }
    val root = screenDoc.documentElement
    val categoryTag = root.childElements()
        .firstOrNull { it.tagName.endsWith("PreferenceCategory") }
        ?.tagName
        ?: "PreferenceCategory"
    val anchor = root.childElements()
        .lastOrNull { el ->
            el.tagName.endsWith("PreferenceCategory") &&
                el.androidAttr("key")?.startsWith("rambler_enh_") != true
        }

    val category = screenDoc.createElement(categoryTag).apply {
        setAndroidAttr("key", "ai_rewrite_settings_category")
        setAndroidAttr("title", "@string/ai_rewrite_settings_title")
    }
    val pref = screenDoc.createElement("Preference").apply {
        setAndroidAttr("key", "ai_rewrite_settings_entry")
        setAndroidAttr("persistent", "false")
        setAndroidAttr("icon", DRAWABLE_ICON_SPARKLES)
        setAndroidAttr("title", "@string/ai_rewrite_settings_title")
        setAndroidAttr("summary", "@string/ai_rewrite_settings_summary")
    }
    pref.appendChild(
        screenDoc.createElement("intent").apply {
            setAndroidAttr("action", OPEN_SETTINGS_ACTION)
        },
    )
    category.appendChild(pref)
    if (anchor != null) {
        root.insertBefore(category, anchor)
    } else {
        root.appendChild(category)
    }
}

private fun Document.hasPreferenceKey(key: String): Boolean {
    val all = getElementsByTagName("*")
    for (i in 0 until all.length) {
        val el = all.item(i) as? Element ?: continue
        if (el.androidAttr("key") == key) {
            return true
        }
    }
    return false
}

private fun ensureString(stringsDoc: Document, name: String, value: String) {
    val root = stringsDoc.documentElement
    if (root.childElements("string").any { it.getAttribute("name") == name }) {
        return
    }
    root.appendChild(
        stringsDoc.createElement("string").apply {
            setAttribute("name", name)
            textContent = value
        },
    )
}

private fun Element.childElements(tagName: String? = null): List<Element> {
    val result = mutableListOf<Element>()
    val children = childNodes
    for (i in 0 until children.length) {
        val child = children.item(i) as? Element ?: continue
        if (tagName == null || child.tagName == tagName) {
            result.add(child)
        }
    }
    return result
}

private fun Element.androidAttr(localName: String): String? {
    val ns = getAttributeNS(ANDROID_NS, localName)
    if (ns.isNotBlank()) return ns
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.setAndroidAttr(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}
