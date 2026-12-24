package xyz.urro.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val ANDROID = "http://schemas.android.com/apk/res/android"
internal val gboardCompatibility = Compatibility(
    name = "Gboard", packageName = "com.google.android.inputmethod.latin",
    // Do not require republishing for every version number; native contracts are
    // checked against the actual input before any APK can be produced.
    description = "Structurally checked native API. Tested on ARM64 18.0.3, 18.5.4 and 18.8.3.",
    targets = listOf(AppTarget(version = null)),
)

internal fun Element.android(name: String, value: String) = setAttributeNS(ANDROID, "android:$name", value)

internal fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

/** Add a section without replacing the native settings screen or other patch entries. */
internal fun addSection(document: Document, title: String, key: String): Element {
    val entries = document.getElementsByTagName("*")
    for (i in entries.length - 1 downTo 0) {
        val element = entries.item(i) as Element
        if (element.getAttributeNS(ANDROID, "key") == key) element.parentNode.removeChild(element)
    }
    return document.createElement("androidx.preference.PreferenceCategory").also {
        it.android("key", key); it.android("title", title); document.documentElement.appendChild(it)
    }
}

internal fun Element.preference(title: String, key: String, summary: String = "", toggle: Boolean? = null) {
    val entry = ownerDocument.createElement(if (toggle == null) "androidx.preference.Preference" else "androidx.preference.SwitchPreferenceCompat")
    entry.android("key", key); entry.android("title", title); entry.android("persistent", "false")
    if (summary.isNotEmpty()) entry.android("summary", summary)
    if (toggle != null) entry.android("defaultValue", toggle.toString())
    appendChild(entry)
}

internal fun removeOldSettings(document: Document) {
    val entries = document.getElementsByTagName("*")
    for (i in entries.length - 1 downTo 0) {
        val element = entries.item(i) as Element
        if (element.getAttributeNS(ANDROID, "key") in setOf("urro_clipcascade", "urro_translation_shortcuts")) element.parentNode.removeChild(element)
    }
}

internal val gboardSettingsHook = bytecodePatch {
    compatibleWith(gboardCompatibility)
    extendWith("extensions/gboard.mpe")
    execute {
        val api = GboardNative(this)
        val preference = api.type("Landroidx/preference/Preference;")
        fun resolved(role: String, predicate: (com.android.tools.smali.dexlib2.iface.Method) -> Boolean) =
            mutableClassDefBy(preference.type).methods.single { it.toString() == preference.method(role, predicate).toString() }
        val method = resolved("preference click") { it.signature("V") && it.calls().any { c -> c.name == "startActivity" && c.definingClass == "Landroid/content/Context;" } }
        check(method.implementation!!.registerCount >= 2) { "No local register in Gboard preference handler" }
        method.addInstructions(0, """
            invoke-static/range {p0 .. p0}, Lxyz/urro/gboard/SettingsRoutes;->open(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :urro_existing_preference
            return-void
            :urro_existing_preference
            nop
        """)
        val read = resolved("boolean preference read") { it.signature("Z", "Z") && it.calls().any { c -> c.name == "getBoolean" && c.definingClass == "Landroid/content/SharedPreferences;" } }
        val key = read.fields().filter { it.definingClass == preference.type && it.type == "Ljava/lang/String;" }.distinctBy { it.name }.unique("preference storage key")
        val context = preference.fields.filter { it.type == "Landroid/content/Context;" }.unique("preference context")
        val summary = preference.fields.filter { it.type == "Ljava/lang/CharSequence;" && it.accessFlags and 2 != 0 }.unique("preference summary")
        val summarySetter = preference.method("preference summary setter") { it.signature("V", "Ljava/lang/CharSequence;") && it.fields().any { f -> f.name == summary.name && f.definingClass == preference.type } }
        nativeString("preferenceKey", key.name)
        nativeString("preferenceContext", context.name)
        nativeString("preferenceSummary", summary.name)
        nativeString("preferenceSummarySetter", summarySetter.name)
        read.addInstructions(0, "invoke-static/range {p0 .. p1}, Lxyz/urro/gboard/SettingsRoutes;->read(Ljava/lang/Object;Z)Z\nmove-result p1")
        val write = resolved("boolean preference write") { it.signature("Z", "Z") && it.calls().any { c -> c.name == "putBoolean" && c.definingClass == "Landroid/content/SharedPreferences\$Editor;" } }
        write.addInstructions(0, "invoke-static/range {p0 .. p1}, Lxyz/urro/gboard/SettingsRoutes;->write(Ljava/lang/Object;Z)V")
        val bind = resolved("preference view binding") { it.returnType == "V" && it.parameterTypes.size == 1 && it.calls().any { c -> c.name == "setText" && c.definingClass == "Landroid/widget/TextView;" } }
        bind.addInstructions(0, "invoke-static/range {p0 .. p0}, Lxyz/urro/gboard/SettingsRoutes;->bind(Ljava/lang/Object;)V")
    }
}

/**
 * Gboard builds its provider authorities from the running package name. Renaming patches from other
 * bundles can leave the manifest with a different prefix, and then Gboard's own clipboard comes up
 * empty. This runs after those patches and puts every package-derived name back on the final package.
 */
internal val gboardIdentity = resourcePatch {
    compatibleWith(gboardCompatibility)
    var source = ""
    val authorities = mutableMapOf<String, List<String>>()
    val permissions = mutableSetOf<String>()
    fun suffix(value: String) = when {
        value == source -> ""
        value.startsWith("$source.") -> value.removePrefix(source)
        else -> null
    }
    execute {
        authorities.clear(); permissions.clear()
        document("AndroidManifest.xml").use { xml ->
            source = xml.documentElement.getAttribute("package")
            for (provider in xml.elements("provider")) {
                val values = provider.getAttributeNS(ANDROID, "authorities").split(';')
                val suffixes = values.mapNotNull(::suffix)
                if (suffixes.isNotEmpty() && suffixes.size == values.size) authorities[provider.getAttributeNS(ANDROID, "name")] = suffixes
            }
            for (permission in xml.elements("permission")) suffix(permission.getAttributeNS(ANDROID, "name"))?.takeIf { it.isNotEmpty() }?.let(permissions::add)
        }
    }
    finalize {
        document("AndroidManifest.xml").use { xml ->
            val target = xml.documentElement.getAttribute("package")
            for (provider in xml.elements("provider")) authorities[provider.getAttributeNS(ANDROID, "name")]?.let { suffixes ->
                provider.android("authorities", suffixes.joinToString(";") { target + it })
            }
            fun repair(element: Element, attribute: String) {
                val value = element.getAttributeNS(ANDROID, attribute)
                val suffix = permissions.firstOrNull { value.endsWith(it) && source in value } ?: return
                element.android(attribute, target + suffix)
            }
            for (tag in listOf("permission", "uses-permission")) xml.elements(tag).forEach { repair(it, "name") }
            for (tag in listOf("activity", "activity-alias", "service", "receiver", "provider")) xml.elements(tag).forEach { repair(it, "permission") }
        }
    }
}

internal val translationResources = resourcePatch {
    compatibleWith(gboardCompatibility)
    finalize {
        for (file in listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")) document(file).use(::removeOldSettings)
        document("res/xml/setting_translate.xml").use { xml ->
            val section = addSection(xml, "Translation shortcuts", "urro_translation_section")
            section.preference("Simplify input field", "urro_simplify_translation_input", "Use a compact language-pair field. Reopen Translate after changing this.", false)
            section.preference("Language codes", "urro_translation_help", "Type es or en-es, then a space to confirm. ISO and regional codes work too.")
            (section.lastChild as Element).android("selectable", "false")
        }
    }
}

private const val KEYBOARD = "Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;"
private const val HOOK = "Lxyz/urro/gboard/TranslationHooks;"

@Suppress("unused")
val translationShortcutsPatch = bytecodePatch(
    name = "Better translate UX",
    description = "Changes translation languages with ISO/BCP language codes followed by whitespace. Adds an optional compact language-pair editor in Gboard settings.",
    default = false,
) {
    compatibleWith(gboardCompatibility)
    dependsOn(gboardIdentity, translationResources, gboardSettingsHook)
    extendWith("extensions/gboard.mpe")
    execute {
        val api = GboardNative(this)
        val keyboard = api.type(KEYBOARD)
        val editorType = "Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;"
        val barType = "Lcom/google/android/apps/inputmethod/libs/translate/TranslateLanguageBar;"
        val ui = keyboard.fields.map { it.type }.distinct().filter { it.startsWith("L") }
            .flatMap { type -> api.all { it.type == type } }.filter { c -> c.fields.any { it.type == barType } }.unique("translation UI")
        val uiRender = ui.method("translation focus UI") { it.signature("V") && it.calls().any { c -> c.name == "setActivated" } }
        // The method touches the root, then the options row, then the query background.
        val uiViews = uiRender.fields().filter { it.definingClass == ui.type && it.type == "Landroid/view/View;" }.map { it.name }.distinct()
        check(uiViews.size == 3) { "Unsupported translation layout: expected 3 views, found ${uiViews.size}" }
        val languages = api.logged("com/google/android/apps/inputmethod/libs/translate/TranslateLanguage")
        val controller = api.logged("com/google/android/apps/inputmethod/libs/translate/TranslateUiExtension")
        val controllerBase = api.type(controller.superclass!!)
        // Source and target selectors share a base class; only the source can detect a language.
        val selectors = languages.fields.filter { it.accessFlags and 8 == 0 && it.type.startsWith("L") }
        val source = selectors.filter { f -> api.type(f.type).methods.any { "auto" in it.strings() } }.unique("translation source selector")
        val selectorBase = api.type(api.type(source.type).superclass!!)
        val target = selectors.filter { it.type != source.type && api.type(it.type).superclass == selectorBase.type }.unique("translation target selector")
        val editorMethod = keyboard.method("translation input connection") {
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/inputmethod/EditorInfo;") && it.returnType.startsWith("L")
        }
        // Applies a new language pair, and retranslates the stored query.
        val apply = controller.method("translation language refresh") { it.signature("V", "Z") && it.calls().any { c -> c.name == "setPrivateImeOptions" } }
        val reconnect = controller.method("translation editor refresh") {
            it.signature("V") && it.calls().any { c -> c.definingClass == KEYBOARD && c.name == editorMethod.name && c.returnType == editorMethod.returnType }
        }
        val query = apply.fields().filter { f -> f.type == "Ljava/lang/String;" && f.definingClass in setOf(controller.type, controllerBase.type) &&
            controllerBase.fields.any { it.name == f.name && it.type == f.type } }.map { it.name }.distinct().unique("translation query")
        val attach = keyboard.method("translation query watcher") { "attachQueryWatcher" in it.strings() }
        val embedded = api.type(editorType)
        val focusMethod = embedded.method("editor focus styling") {
            it.signature("V", "Z") && it.calls().any { c -> c.name == "refreshDrawableState" }
        }
        for ((name, value) in mapOf(
            "editorFocus" to focusMethod.name,
            "translateQueryView" to api.field(keyboard, "translation input") { it == editorType },
            "translateUi" to api.field(keyboard, "translation UI field") { it == ui.type },
            "translateConsumer" to api.field(keyboard, "translation text consumer") { it == "Ljava/util/function/Consumer;" },
            "translateTouch" to api.field(keyboard, "translation touch listener") { it == "Landroid/view/View\$OnTouchListener;" },
            "editorConsumer" to attach.fields().filter { it.definingClass == editorType && it.type == "Ljava/util/function/Consumer;" }
                .map { it.name }.distinct().unique("editor text consumer"),
            "uiRoot" to uiViews[0], "uiOptions" to uiViews[1], "uiQueryBackground" to uiViews[2],
            "uiLanguageBar" to api.field(ui, "translation language bar") { it == barType },
            "uiQueryView" to api.field(ui, "translation UI input") { it == "Landroid/widget/EditText;" },
            "controllerClass" to controller.type.removePrefix("L").removeSuffix(";").replace('/', '.'),
            "controllerLanguages" to api.field(controller, "translation languages") { it == languages.type },
            "controllerQuery" to query, "controllerApply" to apply.name, "controllerReconnect" to reconnect.name,
            "sourceLanguage" to source.name, "targetLanguage" to target.name,
            "selectedLanguage" to selectorBase.method("selected translation language") { it.signature("Ljava/lang/String;") && it.implementation != null && it.calls().isEmpty() }.name,
            "availableLanguages" to selectorBase.method("available translation languages") { it.signature("Ljava/util/Map;") }.name,
            "selectLanguage" to selectorBase.method("translation language selection") { it.signature("Z", "Ljava/lang/String;") }.name,
        )) nativeString(name, value)
        val editor = Fingerprint(definingClass = KEYBOARD, name = editorMethod.name, returnType = editorMethod.returnType,
            parameters = listOf("Landroid/view/inputmethod/EditorInfo;"))
        // Stock methods reuse parameter registers. A wrapper preserves the receiver and
        // runs our callback only after Gboard has finished binding or updating its UI.
        fun afterNative(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, callback: String) {
            val owner = mutableClassDefBy(method.definingClass)
            val nativeName = "urroNative_" + method.name
            check(owner.methods.none { it.name == nativeName }) { "Translation hook already installed" }
            val native = ImmutableMethod(
                method.definingClass, nativeName, method.parameters, method.returnType,
                method.accessFlags, method.annotations, method.hiddenApiRestrictions, method.implementation,
            ).toMutable()
            val wrapper = ImmutableMethod(
                method.definingClass, method.name, method.parameters, method.returnType,
                method.accessFlags, method.annotations, method.hiddenApiRestrictions,
                ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            wrapper.addInstructions(0, """
                invoke-virtual {p0}, ${method.definingClass}->$nativeName()V
                invoke-static {p0}, $HOOK->$callback(Ljava/lang/Object;)V
                return-void
            """)
            check(owner.methods.remove(method))
            owner.methods.add(native)
            owner.methods.add(wrapper)
        }
        afterNative(mutableClassDefBy(KEYBOARD).methods.single { it.toString() == attach.toString() }, "attach")
        val render = keyboard.method("translation UI refresh") {
            it.signature("V") && it.calls().size == 1 && it.calls().single().definingClass == ui.type &&
                it.fields().any { f -> f.type == ui.type } && (it.implementation?.instructions?.count() ?: 0) <= 4
        }
        afterNative(mutableClassDefBy(KEYBOARD).methods.single { it.toString() == render.toString() }, "render")
        afterNative(mutableClassDefBy(ui.type).methods.single { it.toString() == uiRender.toString() }, "renderUi")
        // Embedded Gboard editors pretend to be focused whenever enabled. Restrict
        // that behavior to the selected editor only when our compact UI is attached.
        for (name in listOf("isFocused", "hasFocus", "hasWindowFocus")) {
            val original = Fingerprint(definingClass = editorType, name = name, returnType = "Z", parameters = emptyList()).method
            val nativeName = "urroNative_" + name
            val owner = mutableClassDefBy(editorType)
            val native = ImmutableMethod(original.definingClass, nativeName, original.parameters,
                original.returnType, original.accessFlags, original.annotations,
                original.hiddenApiRestrictions, original.implementation).toMutable()
            val wrapper = ImmutableMethod(original.definingClass, original.name, original.parameters,
                original.returnType, original.accessFlags, original.annotations,
                original.hiddenApiRestrictions, ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList())).toMutable()
            wrapper.addInstructions(0, """
                invoke-static {p0}, $HOOK->focusState(Ljava/lang/Object;)I
                move-result v0
                if-ltz v0, :native_focus
                return v0
                :native_focus
                invoke-virtual {p0}, $editorType->$nativeName()Z
                move-result v0
                return v0
            """)
            check(owner.methods.remove(original))
            owner.methods.add(native)
            owner.methods.add(wrapper)
        }
        val method = editor.method
        for ((index, instruction) in method.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.asReversed()) {
            val register = (instruction as OneRegisterInstruction).registerA
            method.addInstructions(index, """
                invoke-static/range {v$register .. v$register}, $HOOK->editor(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$register
                check-cast v$register, ${editorMethod.returnType}
            """)
        }
    }
}
