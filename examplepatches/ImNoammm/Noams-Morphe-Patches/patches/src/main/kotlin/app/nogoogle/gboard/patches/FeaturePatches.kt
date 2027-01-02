package app.nogoogle.gboard.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.w3c.dom.Element

private const val EXT = "Lapp/nogoogle/gboard"
private const val VOICE = "$EXT/voice/VoiceController;"
private const val TRANSLATE = "$EXT/translate/LocalTranslate;"
private const val FLAGS = "$EXT/FlagOverrides;"
private const val KEYBOARD_DIRECTION = "$EXT/KeyboardDirection;"
private const val TABS = "$EXT/ExpressionTabs;"
private const val INCOGNITO = "$EXT/Incognito;"
private const val PORTED = "$EXT/extras/PortedFeatures;"
private const val GIF_BRIDGE = "$EXT/gif/GifBridge;"
private const val MY_PICTURES = "$EXT/gif/MyPictures;"
private const val EMOJI_KITCHEN = "$EXT/gif/EmojiKitchen;"
private const val EMOJI_FONT = "$EXT/EmojiFont;"
private const val FONTS = "$EXT/Fonts;"
private const val KEYBOARD_PICKER = "$EXT/KeyboardPicker;"
private const val DICTIONARIES = "$EXT/Dictionaries;"
private const val CLIPBOARD = "$EXT/ClipboardHistory;"
private const val CLIPBOARD_CLEAR = "$EXT/ClipboardClear;"
private const val BOTTOM_ROW = "$EXT/BottomRow;"
private const val WRAP_SELECTION = "$EXT/WrapSelection;"
private const val TOOLBAR_BUTTON = "$EXT/ToolbarButton;"
private const val TOOLBAR_SWIPE = "$EXT/ToolbarSwipe;"
private const val APP_AUTOCORRECT = "$EXT/AppAutocorrect;"
private const val VOLUME_CURSOR = "$EXT/VolumeCursor;"
private const val SERVER_VALUES = "$EXT/ServerValues;"
private const val KEYBOARD_EXTRAS = "$EXT/KeyboardExtras;"
private const val SIDEWAYS_HEIGHT = "$EXT/SidewaysHeight;"
private const val KEYBOARD_NOTE = "$EXT/KeyboardNote;"
private const val CALCULATOR = "$EXT/Calculator;"
private const val PINNED_CLIPBOARD = "$EXT/PinnedClipboard;"
private const val CURRENCIES = "$EXT/Currencies;"
private const val GIF_EXTENSION_INTERFACE =
    "Lcom/google/android/apps/inputmethod/libs/expression/extension/IGifKeyboardExtension;"
private const val GIF_SEARCH_KEYBOARD = "Lcom/google/android/apps/inputmethod/libs/search/gif/GifSearchKeyboard;"
internal const val GIF_HELPER_PACKAGE = "app.nogoogle.gifproxy"
internal const val MOD_MENU_ACTIVITY = "app.nogoogle.gboard.ModMenuActivity"
private const val SETTINGS_ACTIVITY = "com.google.android.apps.inputmethod.latin.preference.SettingsActivity"

private fun Method.strings(): List<String> =
    implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    } ?: emptyList()

private fun Method.params() = parameterTypes.map { it.toString() }

private fun Method.calls() = implementation?.instructions?.mapNotNull {
    (it as? ReferenceInstruction)?.reference as? MethodReference
} ?: emptyList()

private fun Method.sameAs(other: Method) =
    name == other.name && returnType == other.returnType && params() == other.params()

private fun BytecodePatchContext.findMethods(predicate: (ClassDef, Method) -> Boolean): List<Pair<ClassDef, Method>> {
    val found = ArrayList<Pair<ClassDef, Method>>()
    classDefForEach { cd ->
        if (cd.type.startsWith("$EXT/")) return@classDefForEach
        for (m in cd.methods) if (predicate(cd, m)) found += cd to m
    }
    return found
}

private fun BytecodePatchContext.mutable(target: Pair<ClassDef, Method>): MutableMethod =
    mutableClassDefBy(target.first).methods.first { it.sameAs(target.second) }

private fun BytecodePatchContext.single(what: String, predicate: (ClassDef, Method) -> Boolean): MutableMethod {
    val found = findMethods(predicate)
    if (found.size != 1) throw PatchException("$what: expected 1 match, found ${found.size}")
    return mutable(found.single())
}

/** Inserts [smali] before the instruction at [index] so that branches to that instruction run it too. */
private fun MutableMethod.addInstructionsAtLabel(index: Int, smali: String) {
    // addInstructions leaves the labels on the instruction: a copy of it goes after the new code, and
    // removing the original moves its labels to the new code.
    addInstruction(index + 1, getInstruction(index))
    addInstructions(index + 1, smali)
    removeInstruction(index)
}

/** Android 12L, the oldest version the extension is built and tested for. */
private const val MIN_SDK = 32

/** Gboard 18.5 says it runs on Android 8 and up: the patched keyboard installs from 12L up only. */
private val minimumAndroidPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val usesSdk = doc.getElementsByTagName("uses-sdk").item(0) as? Element
                ?: throw PatchException("uses-sdk not found in the manifest")
            val plain = usesSdk.getAttributeNode("android:minSdkVersion")
            val namespaced = usesSdk.getAttributeNodeNS(ANDROID_NS, "minSdkVersion")
            val current = (plain ?: namespaced)?.value?.toIntOrNull() ?: 0
            if (current >= MIN_SDK) return@use
            when {
                plain != null -> plain.value = "$MIN_SDK"
                namespaced != null -> namespaced.value = "$MIN_SDK"
                else -> usesSdk.setAttributeNS(ANDROID_NS, "android:minSdkVersion", "$MIN_SDK")
            }
        }
    }
}

/**
 * All runtime code (blocker, mod menu, voice, translate) lives in one extension. Every patch depends on
 * it, so it also carries what every build needs: the app icon walks through turning the keyboard on and
 * choosing it (KeyboardPicker).
 */
internal val extensionPatch = bytecodePatch {
    dependsOn(minimumAndroidPatch)
    extendWith("extensions/nogoogle.mpe")

    execute {
        // Gboard's launcher (transparent, so the setup shows over the home screen) waits for Google's
        // Firebase before anything else, so without it the icon did nothing: ours runs right after
        // onResume's super call and Gboard's (Firebase link, setup wizard, settings) is skipped.
        val onResume = mutableClassDefBy("Lcom/google/android/libraries/inputmethod/launcher/LauncherActivity;")
            .methods.single { it.name == "onResume" && it.params().isEmpty() }
        val superCall = onResume.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER && ((it as ReferenceInstruction).reference as MethodReference).name == "onResume"
        }
        if (superCall < 0) throw PatchException("LauncherActivity.onResume: super call not found")
        onResume.addInstructions(superCall + 1, """
            invoke-static/range {p0 .. p0}, $KEYBOARD_PICKER->onLauncherResume(Landroid/app/Activity;)V
            return-void
        """)
    }
}

/** Gboard gives the phone's colors only to its own kind of activity: the settings activity gets them too. */
private val modMenuColorsPatch = bytecodePatch {
    execute {
        val colored = mutable(findMethods { _, m ->
            m.returnType == "Z" && m.params() == listOf("Landroid/app/Activity;") &&
                m.implementation?.instructions?.map { it.opcode } == listOf(Opcode.INSTANCE_OF, Opcode.RETURN)
        }.singleOrNull() ?: return@execute)
        val check = colored.getInstruction<TwoRegisterInstruction>(0)
        colored.addInstructionsWithLabels(
            1,
            """
                if-nez v${check.registerA}, :colored
                instance-of v${check.registerA}, v${check.registerB}, L${MOD_MENU_ACTIVITY.replace('.', '/')};
            """,
            ExternalLabel("colored", colored.getInstruction(1)),
        )
    }
}

/** Declares the settings activity (No-Google menu and Gboard patches page). */
internal val modMenuActivityPatch = resourcePatch {
    dependsOn(modMenuColorsPatch)

    finalize {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            fun Element.android(name: String) = getAttributeNS(ANDROID_NS, name).ifEmpty { getAttribute("android:$name") }
            val nodes = doc.getElementsByTagName("activity")
            val activities = (0 until nodes.length).map { nodes.item(it) as Element }.associateBy { it.android("name") }
            if (MOD_MENU_ACTIVITY in activities) return@use
            val activity = doc.createElement("activity")
            activity.setAttributeNS(ANDROID_NS, "android:name", MOD_MENU_ACTIVITY)
            activity.setAttributeNS(ANDROID_NS, "android:exported", "false")
            activity.setAttributeNS(ANDROID_NS, "android:label", "No-Google")
            activity.setAttributeNS(ANDROID_NS, "android:configChanges", "orientation|screenSize")
            // The look of Gboard's own settings
            activity.setAttributeNS(ANDROID_NS, "android:theme", activities.getValue(SETTINGS_ACTIVITY).android("theme"))
            app.appendChild(activity)
        }
    }
}

private val SETTINGS_ORDER = listOf("nogoogle_search", "nogoogle_mod_menu", "nogoogle_gboard_patches")

/** [path] is that of one of Google's Material Symbols (24 px, outlined, Apache 2.0), unless [size] says otherwise. */
private fun ResourcePatchContext.addIcon(name: String, path: String, size: Int = 960) = get("res/drawable/$name.xml", false).writeText(
    """
        <vector xmlns:android="$ANDROID_NS" android:width="24dp" android:height="24dp"
            android:viewportWidth="$size" android:viewportHeight="$size" android:tint="?android:attr/textColorSecondary">
            <path android:fillColor="@android:color/white" android:pathData="$path"/>
        </vector>
    """.trimIndent(),
)

/** Adds an entry at the top of Gboard's settings that opens the settings activity. */
internal fun ResourcePatchContext.addSettingsEntry(key: String, title: String, summary: String?, section: String?, icon: String) {
    addIcon(key, icon)
    val pkg = document("AndroidManifest.xml").use { it.documentElement.getAttribute("package") }
    var added = 0
    for (path in listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")) {
        if (!get(path, false).exists()) continue
        document(path).use { doc ->
            val root = doc.documentElement
            val header = "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
            val pref = doc.createElement(header)
            pref.setAttributeNS(ANDROID_NS, "android:key", key)
            pref.setAttributeNS(ANDROID_NS, "android:title", title)
            if (summary != null) pref.setAttributeNS(ANDROID_NS, "android:summary", summary)
            pref.setAttributeNS(ANDROID_NS, "android:persistent", "false")
            pref.setAttributeNS(ANDROID_NS, "android:icon", "@drawable/$key")
            val intent = doc.createElement("intent")
            intent.setAttributeNS(ANDROID_NS, "android:action", "android.intent.action.MAIN")
            intent.setAttributeNS(ANDROID_NS, "android:targetPackage", pkg)
            intent.setAttributeNS(ANDROID_NS, "android:targetClass", MOD_MENU_ACTIVITY)
            if (section != null) {
                val extra = doc.createElement("extra")
                extra.setAttributeNS(ANDROID_NS, "android:name", "section")
                extra.setAttributeNS(ANDROID_NS, "android:value", section)
                intent.appendChild(extra)
            }
            pref.appendChild(intent)
            // Put ours first so they are easy to find, in SETTINGS_ORDER whatever order the patches run in.
            val rank = SETTINGS_ORDER.indexOf(key)
            val next = (0 until root.childNodes.length).map { root.childNodes.item(it) }.filterIsInstance<Element>()
                .firstOrNull { el ->
                    val r = SETTINGS_ORDER.indexOf(el.getAttributeNS(ANDROID_NS, "key").ifEmpty { el.getAttribute("android:key") })
                    r < 0 || r > rank
                }
            if (next != null) root.insertBefore(pref, next) else root.appendChild(pref)
            added++
        }
    }
    if (added == 0) throw PatchException("Gboard settings XML not found")
}

@Suppress("unused")
val modMenuPatch = resourcePatch(
    name = "No-Google settings",
    description = "Adds a \"No-Google\" entry to Gboard's settings with switches for every " +
        "runtime patch: blocking categories, Play services, GIF sources and the sticker tab, " +
        "keyboard direction, offline voice typing (engine, model, threads, auto stop), offline " +
        "translation (engine), model downloads and import, and a log of blocked calls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch, modMenuActivityPatch)

    finalize {
        // "search"
        addSettingsEntry("nogoogle_search", "Search settings", null, "search",
            "M784,840L532,588Q502,612 463,626Q424,640 380,640Q271,640 195.5,564.5Q120,489 120,380Q120,271 195.5,195.5" +
                "Q271,120 380,120Q489,120 564.5,195.5Q640,271 640,380Q640,424 626,463Q612,502 588,532L840,784L784,840Z" +
                "M380,560Q455,560 507.5,507.5Q560,455 560,380Q560,305 507.5,252.5Q455,200 380,200Q305,200 252.5,252.5" +
                "Q200,305 200,380Q200,455 252.5,507.5Q305,560 380,560Z")
        // "shield"
        addSettingsEntry("nogoogle_mod_menu", "No-Google", "Privacy, offline voice & translation", null,
            "M480,880Q341,845 250.5,720.5Q160,596 160,444L160,200L480,80L800,200L800,444Q800,596 709.5,720.5" +
                "Q619,845 480,880ZM480,796Q584,763 652,664Q720,565 720,444L720,255L480,165L240,255L240,444" +
                "Q240,565 308,664Q376,763 480,796Z")
    }
}

private val NATIVE_LIBS = listOf("libnogoogle_jni.so", "libnogoogle_llm.so", "libc++_shared.so")

internal val nativeLibrariesPatch = resourcePatch {
    execute {
        for (lib in NATIVE_LIBS) {
            val bytes = object {}.javaClass.getResourceAsStream("/nogoogle-native/arm64-v8a/$lib")
                ?.readBytes() ?: throw PatchException("$lib missing from the patch bundle")
            val target = get("lib/arm64-v8a/$lib", false)
            target.parentFile.mkdirs()
            target.writeBytes(bytes)
        }
        // The patcher stores added files compressed; let Android extract native libs at install.
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            val plain = app.getAttributeNode("android:extractNativeLibs")
            val namespaced = app.getAttributeNodeNS(ANDROID_NS, "extractNativeLibs")
            when {
                plain != null -> plain.value = "true"
                namespaced != null -> namespaced.value = "true"
                else -> app.setAttributeNS(ANDROID_NS, "android:extractNativeLibs", "true")
            }
        }
    }
}

/** KeyboardNote shows its notes over the keyboard: one that came while it was hidden waits for it to show. */
private val keyboardNotePatch = bytecodePatch {
    dependsOn(extensionPatch)

    execute {
        val startInputView = findMethods { cd, m ->
            cd.superclass == "Landroid/inputmethodservice/InputMethodService;" && m.name == "onStartInputView" &&
                m.params() == listOf("Landroid/view/inputmethod/EditorInfo;", "Z") && m.implementation != null
        }.singleOrNull() ?: throw PatchException("onStartInputView not found")
        mutable(startInputView).addInstructions(0,
            "invoke-static/range {p0 .. p0}, $KEYBOARD_NOTE->keyboardShown(Landroid/inputmethodservice/InputMethodService;)V")
    }
}

@Suppress("unused")
val offlineVoicePatch = bytecodePatch(
    name = "Offline voice typing",
    description = "Replaces Gboard's voice typing (Google servers / Google app) with on-device " +
        "Whisper (whisper.cpp) in the keyboard's current language. Phrases are transcribed while " +
        "you talk and typed when you tap Done; ACFT models only encode the recorded audio, so they " +
        "are several times faster. Models are downloaded in No-Google settings (through the " +
        "network helper app) or copied into the app's models folder. No-Google settings can instead " +
        "hand the mic to Google voice typing (Speech Services by Google, offline), as stock Gboard does " +
        "when the phone is offline, or to another voice keyboard you installed, like FUTO Voice Input.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch, nativeLibrariesPatch, keyboardNotePatch)

    execute {
        // Capture the InputMethodService so the controller can type through it.
        val imeClass = findMethods { cd, m ->
            cd.superclass == "Landroid/inputmethodservice/InputMethodService;" && m.name == "onCreate" &&
                m.params().isEmpty() && m.implementation != null
        }.singleOrNull() ?: throw PatchException("InputMethodService.onCreate not found")
        mutable(imeClass).addInstructions(0, "invoke-static {p0}, $VOICE->attach(Landroid/inputmethodservice/InputMethodService;)V")

        findMethods { cd, m ->
            cd.type == imeClass.first.type && m.name == "onFinishInputView" && m.params() == listOf("Z")
        }.singleOrNull()?.let {
            mutable(it).addInstructions(0, "invoke-static {}, $VOICE->onFinishInputView()V")
        }

        // VoiceInputHandler: the LAUNCH_VOICE_IME branch (mic key). Hook right before Gboard checks
        // for "auto start voice", passing the event data register.
        val handler = single("LAUNCH_VOICE_IME handler") { _, m ->
            m.returnType == "Z" && m.strings().any { it.startsWith("handling LAUNCH_VOICE_IME") } &&
                m.strings().contains("auto start voice")
        }
        val ins = handler.implementation!!.instructions
        val autoIdx = ins.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "auto start voice"
        }
        val equalsCall = ins.drop(autoIdx).firstOrNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "equals"
        } as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
            ?: throw PatchException("auto start voice check not found")
        val data = equalsCall.registerC
        val scratch = (ins[autoIdx] as OneRegisterInstruction).registerA
        if (data > 15 || scratch > 255) throw PatchException("unexpected registers in voice handler")
        handler.addInstructionsWithLabels(
            autoIdx,
            """
                invoke-static {v$data}, $VOICE->onLaunchVoice(Ljava/lang/Object;)Z
                move-result v$scratch
                if-eqz v$scratch, :stock
                return v$scratch
            """,
            ExternalLabel("stock", handler.getInstruction(autoIdx)),
        )

        // Whisper listens for the keyboard's language. Gboard's notice about it has a static method for it, beside one
        // that gives the phone's language instead of nothing. (Android itself only knows it on newer versions.)
        val language = classWithString("CurrentInputMethodEntryNotification.notify->NotificationCenter.notify").methods.single { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.params().isEmpty() && m.returnType == "Ljava/util/Locale;" &&
                m.calls().none { it.name == "getDefault" }
        }
        mutableClassDefBy(VOICE).methods.single { it.name == "keyboardLanguage" }.addInstructions(0, """
            invoke-static {}, ${ReferenceUtil.getMethodDescriptor(language)}
            move-result-object v0
            return-object v0
        """)

        // The mic key is gray in password, email and incognito fields: a static check with the field and whether it is
        // incognito, which asks one other check of its class with the same arguments.
        fun shape(params: List<String>, returns: String) =
            returns == "Z" && params == listOf("Landroid/content/Context;", "Landroid/view/inputmethod/EditorInfo;", "Z")
        single("mic key's check") { cd, m ->
            shape(m.params(), m.returnType) && m.calls().count {
                it.definingClass == cd.type && shape(it.parameterTypes.map { p -> p.toString() }, it.returnType)
            } == 1
        }.addInstructions(0, """
            invoke-static/range {p2 .. p2}, $VOICE->micOff(Z)Z
            move-result p2
        """)
    }
}

/** Translate panel texts that name Google Translate, by their English text, and what they become. */
private val TRANSLATE_TEXTS = mapOf(
    "Type here to translate" to "Type here: offline translation, not Google",
    "Connecting to Google Translate server" to "Loading the offline translator…",
    "Cannot connect to Google Translate server" to "Offline translation failed",
)

/**
 * Replaces texts, given by their English one, in every language Gboard ships (the names are obfuscated).
 * Returns how many it found.
 */
internal fun ResourcePatchContext.replaceTexts(texts: Map<String, String>): Int {
    val names = HashMap<String, String>()
    document("res/values/strings.xml").use { doc ->
        val strings = doc.getElementsByTagName("string")
        for (i in 0 until strings.length) {
            val e = strings.item(i) as Element
            texts[e.textContent]?.let { names[e.getAttribute("name")] = it }
        }
    }
    get("res", false).listFiles { f: java.io.File -> f.isDirectory && f.name.startsWith("values") }?.forEach { dir ->
        if (!java.io.File(dir, "strings.xml").exists()) return@forEach
        document("res/${dir.name}/strings.xml").use { doc ->
            val strings = doc.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val e = strings.item(i) as Element
                names[e.getAttribute("name")]?.let { e.textContent = it }
            }
        }
    }
    return names.size
}

/** Says what really translates. */
private val translateTextsPatch = resourcePatch {
    execute {
        val found = replaceTexts(TRANSLATE_TEXTS)
        if (found != TRANSLATE_TEXTS.size) throw PatchException("translate texts: found $found of ${TRANSLATE_TEXTS.size}")
    }
}

@Suppress("unused")
val offlineTranslatePatch = bytecodePatch(
    name = "Offline translation",
    description = "Replaces Google Translate in Gboard's translate panel with on-device models: " +
        "Tencent Hy-MT (LLM, llama.cpp) for quality, with Firefox Translations (Bergamot, slimt) " +
        "shown instantly while Hy-MT works; the panel's texts say so instead of naming Google " +
        "Translate. Models are read from the app's models folder.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch, nativeLibrariesPatch, translateTextsPatch)

    execute {
        // The translate-provider interface = the one SystemTranslateProvider implements that has
        // a (Locale, callback) method.
        val system = classDefBy("Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;")
        val iface = system.interfaces.firstOrNull { name ->
            classDefByOrNull(name)?.methods?.any { it.params().firstOrNull() == "Ljava/util/Locale;" } == true
        } ?: throw PatchException("Translate provider interface not found")

        // Cloud provider factory: no-arg method returning the interface that builds a provider
        // from a Context (Google Translate client).
        val factory = single("cloud translate factory") { cd, m ->
            m.returnType == iface && m.params().isEmpty() && cd.type != system.type &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.INVOKE_DIRECT && ((ins as ReferenceInstruction).reference as? MethodReference)
                        ?.let { it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Context;" } == true
                } == true
        }
        factory.addInstructionsWithLabels(
            0,
            """
                const-class v0, $iface
                invoke-static {v0}, $TRANSLATE->create(Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :stock
                check-cast v0, $iface
                return-object v0
            """,
            ExternalLabel("stock", factory.getInstruction(0)),
        )

        // Its language list starts with "auto", under a name that a method of Gboard gives.
        val google = factory.calls().first { it.name == "<init>" && it.parameterTypes.isNotEmpty() }.definingClass
        val name = classDefBy(google).methods.flatMap { it.calls() }.firstOrNull {
            it.returnType == "Ljava/lang/String;" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;", "Ljava/util/Locale;")
        } ?: throw PatchException("name of Detect language not found")
        mutableClassDefBy(TRANSLATE).methods.single { it.name == "detectName" }.addInstructions(0, """
            invoke-static {p0, p1}, ${ReferenceUtil.getMethodDescriptor(name)}
            move-result-object p0
            return-object p0
        """)

        // Before the first translation Gboard asks whether the text may go to Google.
        val asks = single("question before translating") { _, m ->
            m.returnType == "Z" && m.params() == listOf("Landroid/content/Context;", "Ljava/lang/Runnable;") &&
                "PrivacyTerm" in m.strings()
        }
        asks.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $TRANSLATE->offline()Z
                move-result v0
                if-eqz v0, :ask
                return v0
            """,
            ExternalLabel("ask", asks.getInstruction(0)),
        )
    }
}

/**
 * Feature flag getter → FlagOverrides.apply(name, value): our online-feature switches (only with
 * runtimeTogglesPatch) and the features ported from Gboard-patches. Class with <init>(String, Class), name field a:String and g()Object.
 */
internal val flagHookPatch = bytecodePatch {
    dependsOn(extensionPatch)

    execute {
        val flagGetter = findMethods { cd, m ->
            m.name == "g" && m.params().isEmpty() && m.returnType == "Ljava/lang/Object;" &&
                cd.methods.any { it.name == "<init>" && it.params() == listOf("Ljava/lang/String;", "Ljava/lang/Class;") } &&
                cd.fields.any { it.name == "a" && it.type == "Ljava/lang/String;" } &&
                cd.methods.any { it.name == "h" && it.params().isEmpty() && it.returnType == "Ljava/lang/String;" }
        }.singleOrNull() ?: throw PatchException("Flag getter not found")
        val flagClass = flagGetter.first.type
        val getter = mutable(flagGetter)
        val instructions = getter.implementation!!.instructions
        // iget-object vValue, vHolder, ...->a:Ljava/lang/Object;  followed by return-object vValue
        val loadIndex = instructions.indices.firstOrNull { i ->
            val ins = instructions[i]
            ins.opcode == Opcode.IGET_OBJECT &&
                ((ins as ReferenceInstruction).reference as FieldReference).type == "Ljava/lang/Object;" &&
                instructions.getOrNull(i + 1)?.opcode == Opcode.RETURN_OBJECT
        } ?: throw PatchException("Flag value load not found")
        val load = instructions[loadIndex] as TwoRegisterInstruction
        val value = load.registerA
        val locals = getter.implementation!!.registerCount - 1 // minus p0
        val temp = (0 until locals).firstOrNull { it != load.registerB && it != value }
            ?: throw PatchException("No free register in flag getter")
        if (temp > 15 || value > 15) throw PatchException("Flag getter registers out of range")
        getter.addInstructions(loadIndex + 1, """
            invoke-static {v$temp, v$value}, $FLAGS->apply(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$value
        """)
        getter.addInstructions(loadIndex, "iget-object v$temp, p0, $flagClass->a:Ljava/lang/String;")
    }
}

@Suppress("unused")
val runtimeTogglesPatch = bytecodePatch(
    name = "Runtime feature toggles",
    description = "Lets the No-Google settings turn off Gboard features that only work through " +
        "Google servers (GIF and sticker suggestions, Assistant voice, proofread…), hide the GIF, sticker " +
        "and emoticon tabs, and keep Gboard in incognito mode everywhere (with the clipboard still working).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch, flagHookPatch)

    execute {
        // Always incognito: each text field's options get the flag private browser tabs set, before
        // Gboard's keyboard service reads them.
        val startInput = findMethods { cd, m ->
            cd.superclass == "Landroid/inputmethodservice/InputMethodService;" &&
                (m.name == "onStartInput" || m.name == "onStartInputView") &&
                m.params() == listOf("Landroid/view/inputmethod/EditorInfo;", "Z") && m.implementation != null
        }
        if (startInput.size != 2) throw PatchException("onStartInput / onStartInputView: ${startInput.size} found")
        startInput.forEach {
            mutable(it).addInstructions(0, "invoke-static/range {p1 .. p1}, $INCOGNITO->apply(Landroid/view/inputmethod/EditorInfo;)V")
        }
        // Gboard's clipboard (ClipboardDataHandler.onPrimaryClipChanged) drops copied text while the field is
        // incognito: its static incognito check, which skips the rest. Incognito.clipboardBlocked keeps the text
        // for fields that are incognito only because of "Always use incognito mode". Another bundle's patch
        // (GboardWu's clipboard) may have taken that check out already; the text is kept then anyway.
        val clipChanged = single("clipboard listener") { cd, m ->
            "Landroid/content/ClipboardManager\$OnPrimaryClipChangedListener;" in cd.interfaces &&
                m.name == "onPrimaryClipChanged" && m.params().isEmpty() &&
                cd.methods.any { "clipboard_primary_uri" in it.strings() }
        }
        val clipIns = clipChanged.implementation!!.instructions.toList()
        val incognitoCheck = clipIns.indices.lastOrNull { i ->
            clipIns[i].opcode == Opcode.INVOKE_STATIC && ((clipIns[i] as ReferenceInstruction).reference as MethodReference).let {
                it.returnType == "Z" && it.parameterTypes.isEmpty()
            } && clipIns.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT &&
                (clipIns.getOrNull(i + 2)?.opcode == Opcode.IF_NEZ ||
                    clipIns.getOrNull(i + 2)?.opcode == Opcode.IF_EQZ && clipIns.getOrNull(i + 3)?.opcode == Opcode.RETURN_VOID)
        }
        if (incognitoCheck != null) {
            val incognito = (clipIns[incognitoCheck + 1] as OneRegisterInstruction).registerA
            clipChanged.addInstructions(incognitoCheck + 2, """
                invoke-static/range {v$incognito .. v$incognito}, $INCOGNITO->clipboardBlocked(Z)Z
                move-result v$incognito
            """)
        }
        // The flag hook is shared with the Gboard-patches features: the online rules come with this patch.
        mutableClassDefBy(FLAGS).methods.single { it.name == "<clinit>" }.addInstructions(0, """
            const/4 v0, 0x1
            sput-boolean v0, $FLAGS->onlineRules:Z
        """)
        // Without the sticker id there, the toolbar, its saved order and its item count all agree.
        toolbarIds("$TABS->accessPoints")
    }
}

/**
 * The toolbar's items are the ids in one string array, which AccessPointOrderHelper reads when it is built; the saved and
 * default toolbar orders keep only ids from it. The given method gets that array and returns the one to use. (Another
 * class logs under the helper's name.)
 */
private fun BytecodePatchContext.toolbarIds(change: String) {
    val helper = "com/google/android/libraries/inputmethod/accesspoint/impl/AccessPointOrderHelper"
    val init = single("AccessPointOrderHelper constructor") { cd, m ->
        m.name == "<init>" && m.implementation?.instructions?.any { it.isStringArrayRead() } == true &&
            cd.methods.any { helper in it.strings() }
    }
    val read = init.implementation!!.instructions.indexOfFirst { it.isStringArrayRead() }
    if (read < 0) throw PatchException("toolbar item ids not found")
    val ids = (init.getInstruction(read + 1) as OneRegisterInstruction).registerA
    init.addInstructions(read + 2, """
        invoke-static/range {v$ids .. v$ids}, $change([Ljava/lang/String;)[Ljava/lang/String;
        move-result-object v$ids
    """)
}

@Suppress("unused")
val keyboardLtrPatch = bytecodePatch(
    name = "Keyboard stays left-to-right",
    description = "Right-to-left languages (Hebrew, Arabic…) change only the letters on the keys: the " +
        "toolbar, suggestions and keys are not mirrored and the keyboard's menus stay in the phone's " +
        "language. Switched in No-Google settings → Keyboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        // KeyboardContextProvider.createKeyboardContext(LanguageTag): a context in the input language
        // (its strings and direction) when a boolean (a field, in 18.8 a parameter) says so, otherwise the
        // app's context with just the language's direction, from a static (Context, Z)Context helper.
        // KeyboardDirection.follow(Z)Z vetoes both booleans.
        val create = single("keyboard context") { _, m -> "createKeyboardContext" in m.strings() }
        val ins = create.implementation!!.instructions
        val directionAt = ins.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC && ((it as ReferenceInstruction).reference as MethodReference).let { r ->
                r.returnType == "Landroid/content/Context;" &&
                    r.parameterTypes.map { t -> t.toString() } == listOf("Landroid/content/Context;", "Z")
            }
        }
        // The two ways part at the last test before the direction is read.
        val languageAt = (directionAt - 1 downTo 0).firstOrNull { ins[it].opcode == Opcode.IF_EQZ }
            ?: throw PatchException("keyboard context: switches not found")
        val language = (ins[languageAt] as OneRegisterInstruction).registerA
        val rtl = (ins[directionAt] as FiveRegisterInstruction).registerD
        // The later one first, so that the earlier index stays valid.
        create.addInstructions(directionAt, """
            invoke-static/range {v$rtl .. v$rtl}, $KEYBOARD_DIRECTION->follow(Z)Z
            move-result v$rtl
        """)
        create.addInstructions(languageAt, """
            invoke-static/range {v$language .. v$language}, $KEYBOARD_DIRECTION->follow(Z)Z
            move-result v$language
        """)

        // Layout directions read elsewhere go through KeyboardDirection.layout(I)I; typing itself
        // (cursor moves, space swipes, handwriting) keeps reading the language's direction.
        // 1. Keyboard's direction getter, an interface call (pan.h in 18.2.4) that the candidate strips
        //    and the symbols / clipboard / extension keyboards read: every call site.
        val keyboard = classDefBy("Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;")
        val viewDirection = keyboard.methods.mapNotNull { m ->
            if (m.params().isNotEmpty() || m.returnType != "I") return@mapNotNull null
            val calls = m.implementation?.instructions?.filter { it.opcode == Opcode.INVOKE_INTERFACE }
            ((calls?.singleOrNull() as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { it.returnType == "I" && it.parameterTypes.isEmpty() }
        }.singleOrNull() ?: throw PatchException("keyboard direction getter not found")
        // 2. The language's own direction (LanguageTag.a in 18.2.4, the getter its isRtl compares with
        //    1), where LatinIMEBase (the class LatinIME extends) lays out the keyboard's holder views (toolbar) and
        //    PopupViewContainer its popups.
        val languageTag = classWithString("LanguageTag.java")
        val languageDirection = languageTag.methods.mapNotNull { m ->
            val ins = m.implementation?.instructions?.toList()
            if (m.params().isNotEmpty() || m.returnType != "Z" || ins == null || ins.size > 8) return@mapNotNull null
            val call = ins.singleOrNull { it is ReferenceInstruction && it.reference is MethodReference }
                ?.let { (it as ReferenceInstruction).reference as MethodReference }
            val one = ins.any { it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 1 }
            call?.takeIf { one && it.definingClass == languageTag.type && it.returnType == "I" && it.parameterTypes.isEmpty() }
        }.singleOrNull() ?: throw PatchException("language direction getter not found")

        fun MethodReference.matches(o: MethodReference) = definingClass == o.definingClass && name == o.name &&
            returnType == o.returnType && parameterTypes.map { it.toString() } == o.parameterTypes.map { it.toString() }
        fun wrapCalls(of: MethodReference, where: (ClassDef) -> Boolean): Int {
            var wrapped = 0
            val targets = findMethods { cd, m ->
                where(cd) && m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.matches(of) == true
                } == true
            }
            for (target in targets) {
                val m = mutable(target)
                val ins = m.implementation!!.instructions
                val sites = ins.indices.filter { i ->
                    ((ins[i] as? ReferenceInstruction)?.reference as? MethodReference)?.matches(of) == true &&
                        ins.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT
                }
                for (at in sites.reversed()) {
                    val reg = (ins[at + 1] as OneRegisterInstruction).registerA
                    m.addInstructions(at + 2, """
                        invoke-static/range {v$reg .. v$reg}, $KEYBOARD_DIRECTION->layout(I)I
                        move-result v$reg
                    """)
                    wrapped++
                }
            }
            return wrapped
        }
        if (wrapCalls(viewDirection) { true } == 0) throw PatchException("keyboard direction: no readers")
        // LatinIMEBase lost its source name in 18.5; LatinIME keeps its name (the manifest's service).
        val holders = classDefBy("Lcom/android/inputmethod/latin/LatinIME;").superclass
            ?: throw PatchException("LatinIME has no superclass")
        val popups = classWithString("PopupViewContainer.java").type
        if (wrapCalls(languageDirection) { it.type == holders || it.type == popups } != 2) {
            throw PatchException("language direction: expected the holder views and the popups")
        }

        // 3. Every View.setLayoutDirection(I) call in Gboard's code goes through
        //    KeyboardDirection.setLayoutDirection(View, I), which turns right-to-left into left-to-right.
        val setters = findMethods { _, m ->
            m.implementation?.instructions?.any { it.isLayoutDirectionSetter() } == true
        }
        var redirected = 0
        for (target in setters) {
            val m = mutable(target)
            val ins = m.implementation!!.instructions
            for (at in ins.indices.filter { ins[it].isLayoutDirectionSetter() }.reversed()) {
                val op = if (ins[at] is RegisterRangeInstruction) "invoke-static/range" else "invoke-static"
                m.replaceInstruction(at, "$op ${ins[at].registerList()}, $KEYBOARD_DIRECTION->setLayoutDirection(Landroid/view/View;I)V")
                redirected++
            }
        }
        if (redirected == 0) throw PatchException("no setLayoutDirection calls found")

        // 4. Keyboard views (SoftKeyboardView: the toolbar row and the keys) come out of their
        //    definitions right-to-left for such languages: left-to-right once inflated and attached.
        val keyboardView = mutableClassDefBy("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;")
        for (name in listOf("onFinishInflate", "onAttachedToWindow")) {
            keyboardView.methods.single { it.name == name && it.params().isEmpty() && it.returnType == "V" }
                .addInstructions(0, "invoke-static/range {p0 .. p0}, $KEYBOARD_DIRECTION->keyboardView(Landroid/view/View;)V")
        }
    }
}

/** invoke-virtual(/range) of a View's setLayoutDirection(I)V (not super calls inside overrides). */
private fun Instruction.isLayoutDirectionSetter(): Boolean =
    (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
        ((this as ReferenceInstruction).reference as MethodReference).let {
            it.name == "setLayoutDirection" && it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == listOf("I")
        }

private fun BytecodePatchContext.classWithString(string: String): ClassDef {
    val found = ArrayList<ClassDef>()
    classDefForEach { cd ->
        if (!cd.type.startsWith("$EXT/") && cd.methods.any { string in it.strings() }) found += cd
    }
    return found.singleOrNull() ?: throw PatchException("class with \"$string\": ${found.size} matches")
}

/** Puts a file of the patch bundle into the app, as assets/nogoogle/<its name>. */
private fun ResourcePatchContext.addAsset(path: String) {
    val file = object {}.javaClass.getResourceAsStream("/$path")
        ?.readBytes() ?: throw PatchException("$path missing from the patch bundle")
    val asset = get("assets/nogoogle/${path.substringAfter('/')}", false)
    asset.parentFile.mkdirs()
    asset.writeBytes(file)
}

/**
 * The GIF helper app: lets the keyboard see it (Android package visibility) and ships it inside the
 * keyboard, which installs it itself (HelperApk) when the GIF tab or the settings ask. Beside it, the list
 * of Emoji Kitchen's mixes.
 */
private val gifHelperAppPatch = resourcePatch {
    execute {
        addAsset("nogoogle-helper/gif-helper.apk")
        addAsset("nogoogle-kitchen/emoji-kitchen.bin")
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val queries = (0 until root.childNodes.length).map { root.childNodes.item(it) }
                .filterIsInstance<Element>().firstOrNull { it.tagName == "queries" }
                ?: doc.createElement("queries").also { root.appendChild(it) }
            val pkg = doc.createElement("package")
            pkg.setAttributeNS(ANDROID_NS, "android:name", GIF_HELPER_PACKAGE)
            queries.appendChild(pkg)
            // Installing needs this; Android still asks the user to allow it and to confirm.
            val install = doc.createElement("uses-permission")
            install.setAttributeNS(ANDROID_NS, "android:name", "android.permission.REQUEST_INSTALL_PACKAGES")
            root.appendChild(install)
        }
    }
}

@Suppress("unused")
val gifProvidersPatch = bytecodePatch(
    name = "GIF providers",
    description = "Brings the GIF tab back without giving Gboard network access: Gboard's Tenor " +
        "(Google) requests and GIF downloads are answered from the GIF sources chosen in No-Google " +
        "settings (KLIPY, GIPHY, nekos.best, Wikimedia Commons, Openverse) through the separate " +
        "network helper app (included: the GIF tab offers to install it), which can only reach " +
        "those sites. Off until a GIF source is chosen. Your own stickers and GIFs can go in the tab too, " +
        "without the helper. Emoji Kitchen works the same way, with a list of its mixes inside the keyboard " +
        "and the pictures from Google. Off until turned on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch, gifHelperAppPatch, flagHookPatch, keyboardNotePatch)

    execute {
        // Gboard's network layer: HttpRequest / HttpResponse (AutoValue classes).
        val request = classWithString("com/google/android/libraries/inputmethod/net/common/HttpRequest")
        val response = classWithString("code;success;exception;body;headers;totalTimeInMillis;isFromCache")
        val factory = response.methods.single { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.params().isEmpty() && m.returnType != response.type &&
                classDefByOrNull(m.returnType)?.methods?.any { it.params().isEmpty() && it.returnType == response.type } == true
        }
        val builderType = factory.returnType
        val builder = classDefBy(builderType)
        val build = builder.methods.single { it.params().isEmpty() && it.returnType == response.type }
        // The body setter checks for null with a "Null body" message; beta builds drop that message, so
        // otherwise it is the setter whose type has a static (byte[]) factory: ByteString.copyFrom.
        val setBody = builder.methods.singleOrNull { it.returnType == "V" && it.params().size == 1 && "Null body" in it.strings() }
            ?: builder.methods.single { m ->
                m.returnType == "V" && m.params().size == 1 && m.params()[0].let { type ->
                    type.startsWith("L") && !type.startsWith("Ljava/") && classDefByOrNull(type)?.methods?.any {
                        AccessFlags.STATIC.isSet(it.accessFlags) && it.params() == listOf("[B") && it.returnType == type
                    } == true
                }
            }
        val bodyType = setBody.params().single()
        val setHeaders = builder.methods.single { it.returnType == "V" && it.params() == listOf("Ljava/util/Map;") }
        // AutoValue marks each primitive property set with one bit, in declaration order:
        // code (1), success (2), totalTimeInMillis (4), isFromCache (8).
        fun bitSetter(type: String, bit: Int) = builder.methods.single { m ->
            m.returnType == "V" && m.params() == listOf(type) &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.OR_INT_LIT8 && (it as NarrowLiteralInstruction).narrowLiteral == bit
                } == true
        }
        val setCode = bitSetter("I", 1)
        val setSuccess = bitSetter("Z", 2)
        val setTime = bitSetter("I", 4)
        val setCached = bitSetter("Z", 8)
        // ByteString.copyFrom(byte[]): the ([B) factory that copies through the ([BII) one.
        val bytes = classDefBy(bodyType).methods.single { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.params() == listOf("[B") && m.returnType == bodyType &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == bodyType && it.parameterTypes.map { t -> t.toString() } == listOf("[B", "I", "I")
                    } == true
                } == true
        }

        // private static Object GifBridge.gboardResponse(int code, boolean success, byte[] body)
        val respond = ImmutableMethod(
            GIF_BRIDGE, "gboardResponse",
            listOf(
                ImmutableMethodParameter("I", null, null),
                ImmutableMethodParameter("Z", null, null),
                ImmutableMethodParameter("[B", null, null),
            ),
            "Ljava/lang/Object;", AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null,
            MutableMethodImplementation(5),
        ).toMutable()
        respond.addInstructions(0, """
            invoke-static {}, ${response.type}->${factory.name}()$builderType
            move-result-object v0
            invoke-virtual {v0, p0}, $builderType->${setCode.name}(I)V
            invoke-virtual {v0, p1}, $builderType->${setSuccess.name}(Z)V
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, $builderType->${setTime.name}(I)V
            invoke-virtual {v0, v1}, $builderType->${setCached.name}(Z)V
            invoke-static {}, Ljava/util/Collections;->emptyMap()Ljava/util/Map;
            move-result-object v1
            invoke-virtual {v0, v1}, $builderType->${setHeaders.name}(Ljava/util/Map;)V
            invoke-static {p2}, $bodyType->${bytes.name}([B)$bodyType
            move-result-object v1
            invoke-virtual {v0, v1}, $builderType->${setBody.name}($bodyType)V
            invoke-virtual {v0}, $builderType->${build.name}()${response.type}
            move-result-object v0
            return-object v0
        """)
        mutableClassDefBy(GIF_BRIDGE).methods.add(respond)

        // The executor interface: execute(HttpRequest) returning a Future subtype (ListenableFuture).
        val candidates = ArrayList<Pair<ClassDef, Method>>()
        classDefForEach { cd ->
            if (AccessFlags.INTERFACE.isSet(cd.accessFlags) && !cd.type.startsWith("$EXT/")) {
                cd.methods.filter { it.params() == listOf(request.type) }.forEach { candidates += cd to it }
            }
        }
        val (executor, execute) = candidates.singleOrNull { (_, m) ->
            classDefByOrNull(m.returnType)?.let { f ->
                AccessFlags.INTERFACE.isSet(f.accessFlags) && "Ljava/util/concurrent/Future;" in f.interfaces
            } == true
        } ?: throw PatchException("HTTP executor interface not found")
        val future = execute.returnType
        val impls = ArrayList<ClassDef>()
        classDefForEach { cd ->
            if (executor.type in cd.interfaces && !cd.type.startsWith("$EXT/")) impls += cd
        }
        if (impls.isEmpty()) throw PatchException("no HTTP executors found")
        // Every executor (Cronet, OkHttp and the wrappers around them) asks GifBridge first.
        for (cd in impls) {
            val m = mutableClassDefBy(cd).methods.single {
                it.name == execute.name && it.params() == listOf(request.type) && it.returnType == future
            }
            val impl = m.implementation ?: throw PatchException("${cd.type}: abstract executor")
            if (impl.registerCount - 2 < 1) throw PatchException("${cd.type}: no free register")
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. p1}, $GIF_BRIDGE->execute(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    if-eqz v0, :stock
                    check-cast v0, $future
                    return-object v0
                """,
                ExternalLabel("stock", m.getInstruction(0)),
            )
        }

        // GIF tab: the enabled sources replace the suggestion chips (GifBridge answers the chips'
        // Tenor autocomplete request), so Gboard's built-in default words go; the search hint names
        // the active source instead of Tenor.
        val gifExtension = ArrayList<ClassDef>()
        classDefForEach { cd ->
            if (GIF_EXTENSION_INTERFACE in cd.interfaces) gifExtension += cd
        }
        val extension = gifExtension.singleOrNull() ?: throw PatchException("GIF extension: ${gifExtension.size} matches")
        val defaults = mutableClassDefBy(extension).methods.single { m ->
            m.params().isEmpty() && m.returnType.startsWith("L") && m.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getStringArray"
            } == true
        }
        val defaultIns = defaults.implementation!!.instructions
        val arrayAt = defaultIns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getStringArray"
        }
        val listFactory = defaultIns.drop(arrayAt + 1).first { it.opcode == Opcode.INVOKE_STATIC }
            .let { (it as ReferenceInstruction).reference as MethodReference }
        if (listFactory.parameterTypes.map { it.toString() } != listOf("[Ljava/lang/Object;")) {
            throw PatchException("GIF default chips: unexpected list factory $listFactory")
        }
        defaults.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $GIF_BRIDGE->enabled()Z
                move-result v0
                if-eqz v0, :stock
                const/4 v0, 0x0
                new-array v0, v0, [Ljava/lang/String;
                invoke-static {v0}, ${listFactory.definingClass}->${listFactory.name}([Ljava/lang/Object;)${listFactory.returnType}
                move-result-object v0
                return-object v0
            """,
            ExternalLabel("stock", defaults.getInstruction(0)),
        )

        // The "Search Tenor" string id, from GifSearchKeyboard's hint getter.
        fun Method.stringIds() = implementation?.instructions?.withIndex()?.filter { (i, ins) ->
            ins.opcode == Opcode.CONST && implementation!!.instructions.drop(i + 1).firstOrNull {
                it.opcode == Opcode.INVOKE_VIRTUAL
            }.let { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getString" }
        }?.map { (_, ins) -> (ins as NarrowLiteralInstruction).narrowLiteral } ?: emptyList()
        val keyboard = classDefBy(GIF_SEARCH_KEYBOARD)
        val hintId = keyboard.methods.single { m ->
            m.params().isEmpty() && m.returnType == "Ljava/lang/String;" && m.stringIds().size == 1
        }.stringIds().single()
        var hints = 0
        for (cd in listOf(keyboard, extension)) {
            val mc = mutableClassDefBy(cd)
            for (m in mc.methods.filter {
                it.params().isEmpty() && (it.returnType == "Ljava/lang/String;" || it.returnType == "Ljava/lang/CharSequence;") &&
                    it.stringIds() == listOf(hintId)
            }) {
                if (m.implementation!!.registerCount - m.parameters.size - 1 < 1) throw PatchException("${cd.type}: no free register")
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $GIF_BRIDGE->searchHint()Ljava/lang/String;
                        move-result-object v0
                        if-eqz v0, :stock
                        return-object v0
                    """,
                    ExternalLabel("stock", m.getInstruction(0)),
                )
                hints++
            }
        }
        if (hints == 0) throw PatchException("GIF search hint not found")

        // The GIF keyboards' error card (GifKeyboardM2 / GifKeyboardTablet GifCallback.onErrorInternal):
        // once Gboard has drawn it into the error view, GifBridge.onErrorCard may change its message
        // and button (no network helper app, no GIF source).
        val errorHandlers = findMethods { _, m ->
            "onErrorInternal" in m.strings() && m.params().getOrNull(1) == "Landroid/view/ViewGroup;"
        }
        if (errorHandlers.isEmpty()) throw PatchException("GIF error card not found")
        for (target in errorHandlers) {
            val m = mutable(target)
            // ErrorCard.draw(Context, ViewGroup, ...)V: the only such call in the handler.
            val draws = m.implementation!!.instructions.withIndex().filter { (_, ins) ->
                (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((ins as ReferenceInstruction).reference as MethodReference).let { r ->
                        r.returnType == "V" && r.parameterTypes.map { it.toString() }.let {
                            it.size == 3 && it[0] == "Landroid/content/Context;" && it[1] == "Landroid/view/ViewGroup;"
                        }
                    }
            }
            val (at, draw) = draws.singleOrNull()
                ?: throw PatchException("${target.first.type}: error card draws: ${draws.size}")
            val card = when (draw) {
                is FiveRegisterInstruction -> draw.registerE // {card, context, view, ...}
                is RegisterRangeInstruction -> draw.startRegister + 2
                else -> throw PatchException("${target.first.type}: unexpected draw call")
            }
            m.addInstructions(at + 1, "invoke-static/range {v$card .. v$card}, $GIF_BRIDGE->onErrorCard(Landroid/view/ViewGroup;)V")
        }

        // Gboard's built-in GIF words, shown when the trending request fails (the category builder, the
        // only class naming "enable_tenor_trending_categories"): the enabled sources instead.
        val categoryBuilder = classWithString("enable_tenor_trending_categories")
        var words = 0
        for (target in findMethods { cd, m -> cd.type == categoryBuilder.type && m.implementation?.instructions?.any { it.isStringArrayRead() } == true }) {
            val m = mutable(target)
            val ins = m.implementation!!.instructions
            for (at in ins.indices.filter { ins[it].isStringArrayRead() && ins.getOrNull(it + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT }.reversed()) {
                val reg = (ins[at + 1] as OneRegisterInstruction).registerA
                m.addInstructions(at + 2, """
                    invoke-static/range {v$reg .. v$reg}, $GIF_BRIDGE->fallbackTerms([Ljava/lang/String;)[Ljava/lang/String;
                    move-result-object v$reg
                """)
                words++
            }
        }
        if (words == 0) throw PatchException("GIF fallback words not found")

        // Gboard's Tenor answer cache (the class that keeps them in "tenor_cache/"): its "expired?" check,
        // a(Duration)Z on the cache entry, reports expired while GIF sources are set.
        val tenorCache = classWithString("tenor_cache/")
        var checks = 0
        for (target in findMethods { cd, m -> cd.type == tenorCache.type && m.implementation?.instructions?.any { it.isExpiryCheck() } == true }) {
            val m = mutable(target)
            val ins = m.implementation!!.instructions
            for (at in ins.indices.filter { ins[it].isExpiryCheck() && ins.getOrNull(it + 1)?.opcode == Opcode.MOVE_RESULT }.reversed()) {
                val reg = (ins[at + 1] as OneRegisterInstruction).registerA
                m.addInstructions(at + 2, """
                    invoke-static/range {v$reg .. v$reg}, $GIF_BRIDGE->tenorCacheExpired(Z)Z
                    move-result v$reg
                """)
                checks++
            }
        }
        if (checks == 0) throw PatchException("Tenor cache expiry check not found")

        // Gboard's check of its own Emoji Kitchen setting, which shows the row of stickers above the emojis.
        val kitchen = classWithString("enable_emoji_kitchen_scaling")
        val setting = single("Emoji Kitchen setting") { cd, m ->
            cd.type == kitchen.type && m.returnType == "Z" && m.params() == listOf("Landroid/content/Context;")
        }
        setting.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $EMOJI_KITCHEN->off()Z
                move-result v0
                if-eqz v0, :stock
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("stock", setting.getInstruction(0)),
        )

        // The downloader of the list behind Emoji Kitchen's own page.
        val downloader = single("Emoji Kitchen list") { _, m -> m.params().size == 1 && "unknown scheme for url" in m.strings() }
        downloader.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $EMOJI_KITCHEN->download(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :stock
                check-cast v0, ${downloader.returnType}
                return-object v0
            """,
            ExternalLabel("stock", downloader.getInstruction(0)),
        )

        // Sending a picture: Gboard has its files by type (Map<String, Uri>) and copies that map for the step that
        // sends the first one the field takes. MyPictures puts what WhatsApp and Telegram take first in it.
        val share = single("picture to send") { _, m -> "Failed to create webp for %s" in m.strings() }
        val shareIns = share.implementation!!.instructions
        val converter = shareIns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Failed to create webp for %s"
        }
        val at = (converter until shareIns.size).firstOrNull { i ->
            shareIns[i].opcode == Opcode.INVOKE_STATIC &&
                ((shareIns[i] as ReferenceInstruction).reference as MethodReference).parameterTypes.map { it.toString() } == listOf("Ljava/util/Map;")
        } ?: throw PatchException("files of the picture to send not found")
        val files = (shareIns[at] as FiveRegisterInstruction).registerC
        share.addInstructionsAtLabel(at, "invoke-static/range {v$files .. v$files}, $MY_PICTURES->toSend(Ljava/util/Map;)V")

        // Moving WebP pictures (the user's own stickers): Glide can't turn those into a bitmap to transform,
        // and refuses the picture then unless the transformation is optional. It is now, always.
        val transform = single("picture transformation") { _, m ->
            m.strings().containsAll(listOf("Unable to convert ", " to a Bitmap"))
        }
        val required = transform.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
        if (required < 0) throw PatchException("picture transformation: no required flag")
        transform.replaceInstruction(required,
            "const/16 v${transform.getInstruction<OneRegisterInstruction>(required).registerA}, 0x0")
    }
}

private fun Instruction.isExpiryCheck(): Boolean =
    opcode == Opcode.INVOKE_VIRTUAL && ((this as ReferenceInstruction).reference as MethodReference).let {
        it.returnType == "Z" && it.parameterTypes.map { p -> p.toString() } == listOf("Lj\$/time/Duration;")
    }

private fun Instruction.isStringArrayRead(): Boolean =
    opcode == Opcode.INVOKE_VIRTUAL && ((this as ReferenceInstruction).reference as MethodReference).let {
        it.definingClass == "Landroid/content/res/Resources;" && it.name == "getStringArray"
    }

@Suppress("unused")
val dictionaryDownloadsPatch = bytecodePatch(
    name = "Dictionary downloads",
    description = "Adds switches for dictionaries, handwriting models and themes from Google to No-Google settings → " +
        "Downloads (all off by default). Only English's " +
        "dictionary comes with Gboard; with a switch on, Gboard's own downloader gets the other languages' " +
        "dictionaries (word suggestions, autocorrect, emoji search, typing in Chinese, Japanese and Korean) and " +
        "the models of Smart Compose and Grammar check, the handwriting models that writing with a " +
        "stylus needs, or its landscape and gradient themes, through the network helper app (included), which " +
        "for this can only reach those Google folders. With it off, a hint says so the first time something " +
        "has no dictionary or model.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch, gifHelperAppPatch, keyboardNotePatch)

    execute {
        // Gboard's file downloader (MDD) opens each connection with b(String id, String url), which first
        // throws unless the app holds INTERNET: Dictionaries.permission decides for the dictionary folder,
        // and Dictionaries.connection swaps the new (not yet connected) connection for the helper's.
        val factory = single("downloader connection factory") { _, m ->
            m.returnType == "Ljava/net/HttpURLConnection;" && m.params() == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                "Missing INTERNET permission, can't start download" in m.strings()
        }
        val ins = factory.implementation!!.instructions.toList()
        val url = factory.implementation!!.registerCount - 1 // p2
        val permission = ins.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "android.permission.INTERNET" }
        val check = (permission + 1 until ins.size).firstOrNull { ins[it].opcode == Opcode.INVOKE_STATIC }
            ?.takeIf { ((ins[it] as ReferenceInstruction).reference as MethodReference).returnType == "I" && ins.getOrNull(it + 1)?.opcode == Opcode.MOVE_RESULT }
            ?: throw PatchException("downloader: INTERNET check not found")
        val granted = (ins[check + 1] as OneRegisterInstruction).registerA
        val open = (check + 2 until ins.size).firstOrNull { i ->
            ins[i].opcode == Opcode.INVOKE_INTERFACE && ((ins[i] as ReferenceInstruction).reference as MethodReference).let {
                it.returnType == "Ljava/net/HttpURLConnection;" && it.parameterTypes.map { t -> t.toString() } == listOf("Ljava/lang/String;")
            } && (ins[i] as FiveRegisterInstruction).registerD == url && ins.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
        } ?: throw PatchException("downloader: connection not found")
        val connection = (ins[open + 1] as OneRegisterInstruction).registerA
        if (granted > 15 || url > 15) throw PatchException("downloader: registers out of range")
        factory.addInstructions(open + 2, """
            invoke-static/range {v$connection .. v$connection}, $DICTIONARIES->connection(Ljava/net/HttpURLConnection;)Ljava/net/HttpURLConnection;
            move-result-object v$connection
        """)
        factory.addInstructions(check + 2, """
            invoke-static {v$granted, v$url}, $DICTIONARIES->permission(ILjava/lang/String;)I
            move-result v$granted
        """)

        // DelightKLPDownloader logs the version of each language's bundled dictionary (0: none): the hint
        // is only for languages without one.
        val format = "bundled KLP for %s version = %d"
        val lookup = single("bundled dictionary version") { _, m -> format in m.strings() }
        val li = lookup.implementation!!.instructions.toList()
        val at = li.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == format }
        val log = (at + 1 until li.size).firstOrNull { i ->
            ((li[i] as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes?.map { it.toString() } ==
                listOf("Ljava/lang/String;", "Ljava/lang/Object;", "I")
        } ?: throw PatchException("bundled dictionary version: log call not found")
        val (locale, version) = when (val call = li[log]) {
            is FiveRegisterInstruction -> call.registerE to call.registerF
            is RegisterRangeInstruction -> call.startRegister + 2 to call.startRegister + 3
            else -> throw PatchException("bundled dictionary version: unexpected log call")
        }
        if (locale > 15 || version > 15) throw PatchException("bundled dictionary version: registers out of range")
        lookup.addInstructions(log + 1, "invoke-static {v$locale, v$version}, $DICTIONARIES->bundled(Ljava/lang/Object;I)V")

        // Stylus writing that can't start logs "failed to start handwriting status = %s" with the status
        // (NOT_DOWNLOADED without the language's handwriting model): Dictionaries.stylusFailed hints at
        // the switch then.
        val failure = "failed to start handwriting status = %s"
        val start = single("stylus writing start") { _, m -> failure in m.strings() }
        val si = start.implementation!!.instructions.toList()
        val text = si.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == failure }
        val textRegister = (si[text] as OneRegisterInstruction).registerA
        val failed = (text + 1 until si.size).firstOrNull { i ->
            ((si[i] as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes?.map { it.toString() } ==
                listOf("Ljava/lang/String;", "Ljava/lang/Object;")
        } ?: throw PatchException("stylus writing start: log call not found")
        val status = when (val call = si[failed]) {
            is FiveRegisterInstruction -> call.registerE.takeIf { call.registerD == textRegister }
            is RegisterRangeInstruction -> (call.startRegister + 2).takeIf { call.startRegister + 1 == textRegister }
            else -> null
        } ?: throw PatchException("stylus writing start: unexpected log call")
        start.addInstructions(failed + 1,
            "invoke-static/range {v$status .. v$status}, $DICTIONARIES->stylusFailed(Ljava/lang/Object;)V")

        // The Smart Compose, Grammar check and emoji search downloads (superpacks) start in JobScheduler jobs that need
        // a network. GrapheneOS never runs such a job for an app without INTERNET, so the helper was never asked.
        val scheduler = single("download scheduler") { _, m ->
            "This scheduler does not support running in foreground" in m.strings()
        }
        var jobs = 0
        for (method in mutableClassDefBy(scheduler.definingClass).methods) {
            val code = method.implementation?.instructions?.toList() ?: continue
            for (index in code.indices.reversed()) {
                val call = (code[index] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (call.definingClass != "Landroid/app/job/JobInfo\$Builder;" || call.name != "setRequiredNetworkType") continue
                val type = (code[index] as? FiveRegisterInstruction)?.registerD
                    ?: throw PatchException("download scheduler: unexpected call")
                method.addInstructionsAtLabel(index, """
                    invoke-static/range {v$type .. v$type}, $DICTIONARIES->jobNetwork(I)I
                    move-result v$type
                """)
                jobs++
            }
        }
        if (jobs != 2) throw PatchException("download scheduler: expected 2 jobs, found $jobs")
    }
}

/**
 * "Clear" next to Recent in the clipboard: ClipboardClear puts the button into that header, and the clipboard gets a run()
 * that deletes the recent items as if they had been selected.
 */
private fun BytecodePatchContext.clearButton() {
    val clipboard = "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;"
    val sparseArray = "Landroid/util/SparseArray;"
    val rows = single("clipboard rows") { _, m ->
        "onCreateViewHolder" in m.strings() && "ClipboardAdapter.java" in m.strings()
    }
    val adapter = mutableClassDefBy(rows.definingClass)
    rows.addInstructions(0, "invoke-static/range {p2 .. p2}, $CLIPBOARD_CLEAR->making(I)V")

    // A header's holder is made with the adapter and the header's view; an item's gets its view only.
    fun MethodReference.makesHeader() =
        name == "<init>" && parameterTypes.map { it.toString() } == listOf(adapter.type, "Landroid/view/View;")
    val header = adapter.methods.single { m -> m.calls().any { it.makesHeader() } }
    val made = header.implementation!!.instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.makesHeader() == true
    }
    val (holder, view) = header.getInstruction<FiveRegisterInstruction>(made).let { it.registerC to it.registerE }
    val create = (made downTo 0).first { header.getInstruction(it).opcode == Opcode.NEW_INSTANCE }
    val shown = adapter.fields.single { it.type == clipboard }
    header.addInstructions(create, """
        iget-object v$holder, p0, ${ReferenceUtil.getFieldDescriptor(shown)}
        invoke-static { v$view, v$holder }, $CLIPBOARD_CLEAR->header(Landroid/view/View;Ljava/lang/Runnable;)Landroid/view/View;
        move-result-object v$view
    """)

    val keyboard = mutableClassDefBy(clipboard)
    val list = keyboard.fields.single { it.type == adapter.type }
    val items = adapter.fields.single { it.type == "Ljava/util/List;" }
    // Deleting one item puts it into an array and calls the method that deletes the items of one.
    val deleteOne = keyboard.methods.single { m -> m.params().let { it.size == 3 && it.drop(1) == listOf("I", "Z") } }
    val delete = deleteOne.calls().single { it.parameterTypes.map { t -> t.toString() } == listOf(sparseArray, "Z") }
    // The headers are constants of the item class, in this order: Recent, Pinned, Tips.
    val headers = classDefBy(deleteOne.params()[0]).methods.single { it.name == "<clinit>" }.implementation!!.instructions
        .filter { it.opcode == Opcode.SPUT_OBJECT }.map { (it as ReferenceInstruction).reference as FieldReference }
    if (headers.size != 3) throw PatchException("clipboard headers: expected 3, found ${headers.size}")
    val (recent, pinned, tips) = headers.map { ReferenceUtil.getFieldDescriptor(it) }
    // Gboard's own trash button ends with three more calls: the panel and its list leave the select mode, and the list is
    // drawn anew. Without the last one, wrong rows stay on screen when several items go at once.
    fun MethodReference.redraws() = definingClass == adapter.superclass && parameterTypes.isEmpty() && returnType == "V"
    val buttons = keyboard.methods.map { it.calls() }.single { c -> delete in c && c.any { it.redraws() } }
    val redraw = buttons.indexOfFirst { it.redraws() }
    val (panelMode, listMode) = buttons.subList(redraw - 2, redraw)
    if (panelMode.definingClass != clipboard || panelMode.parameterTypes.size != 2 || listMode.definingClass != adapter.type) {
        throw PatchException("clipboard trash button: unknown steps")
    }
    keyboard.interfaces.add("Ljava/lang/Runnable;")
    keyboard.methods.add(ImmutableMethod(clipboard, "run", emptyList(), "V",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(5)).toMutable().apply {
        addInstructions(0, """
            iget-object v0, p0, ${ReferenceUtil.getFieldDescriptor(list)}
            iget-object v0, v0, ${ReferenceUtil.getFieldDescriptor(items)}
            sget-object v1, $recent
            sget-object v2, $pinned
            sget-object v3, $tips
            invoke-static { v0, v1, v2, v3 }, $CLIPBOARD_CLEAR->recent(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)$sparseArray
            move-result-object v0
            const/4 v1, 0x1
            invoke-direct { p0, v0, v1 }, ${ReferenceUtil.getMethodDescriptor(delete)}
            const/4 v1, 0x0
            invoke-virtual { p0, v1, v1 }, ${ReferenceUtil.getMethodDescriptor(panelMode)}
            iget-object v0, p0, ${ReferenceUtil.getFieldDescriptor(list)}
            invoke-virtual { v0 }, ${ReferenceUtil.getMethodDescriptor(listMode)}
            invoke-virtual { v0 }, ${ReferenceUtil.getMethodDescriptor(buttons[redraw])}
            return-void
        """)
    })
}

@Suppress("unused")
val clipboardHistoryPatch = bytecodePatch(
    name = "Clipboard history",
    description = "Lets the No-Google settings keep clipboard items longer than Gboard's 1 hour, up to " +
        "forever, and show more than its 5 latest copies, and adds a button that clears it. Set in No-Google " +
        "settings → Clipboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        val clipboard = mutableClassDefBy(CLIPBOARD)
        clipboard.methods.single { it.name == "patched" }.replaceInstruction(0, "const/4 v0, 0x1")
        clearButton()

        // ClipboardContentProviderUtils' time limit for unpinned items (1 hour): the chosen one comes first.
        val limit = single("clipboard time limit") { _, m ->
            m.returnType == "J" && m.params() == listOf("Landroid/content/Context;") &&
                "getUnpinnedItemTimeLimitInMilliSeconds" in m.strings()
        }
        if (limit.implementation!!.registerCount < 5) throw PatchException("clipboard time limit: no free registers")
        limit.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $CLIPBOARD->keepMillis(Landroid/content/Context;)J
                move-result-wide v0
                const-wide/16 v2, 0x0
                cmp-long v2, v0, v2
                if-lez v2, :stock
                return-wide v0
            """,
            ExternalLabel("stock", limit.getInstruction(0)),
        )

        // The loader of the items shown reads the time Gboard saved, from which it hides older unpinned
        // items: store(context).getLong(id, 0). ClipboardHistory.hiddenBefore gets the same read.
        val loader = single("clipboard loader") { _, m -> "(%s & %d) = 0 AND (%s & %d) = 0 AND %s >= ?" in m.strings() }
        val li = loader.implementation!!.instructions.toList()
        val read = li.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_VIRTUAL && ((ins as ReferenceInstruction).reference as MethodReference).let {
                it.returnType == "J" && it.parameterTypes.map { t -> t.toString() } == listOf("I", "J")
            }
        }
        val shape = listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.CONST, Opcode.CONST_WIDE_16)
        if (read < 4 || shape.indices.any { li[read - 4 + it].opcode != shape[it] }) {
            throw PatchException("clipboard loader: read of the saved time not found")
        }
        val call = li[read] as FiveRegisterInstruction
        if (call.registerC != (li[read - 3] as OneRegisterInstruction).registerA ||
            call.registerD != (li[read - 2] as OneRegisterInstruction).registerA
        ) throw PatchException("clipboard loader: unexpected read of the saved time")
        val store = (li[read - 4] as ReferenceInstruction).reference as MethodReference
        if (store.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;")) {
            throw PatchException("clipboard loader: unexpected preference store")
        }
        val id = (li[read - 2] as NarrowLiteralInstruction).narrowLiteral
        val getLong = (li[read] as ReferenceInstruction).reference as MethodReference
        val stub = clipboard.methods.single { it.name == "hiddenBefore" }
        val hiddenBefore = ImmutableMethod(
            CLIPBOARD, stub.name, listOf(ImmutableMethodParameter("Landroid/content/Context;", null, null)),
            "J", stub.accessFlags, null, null, MutableMethodImplementation(5),
        ).toMutable()
        hiddenBefore.addInstructions(0, """
            invoke-static {p0}, ${ReferenceUtil.getMethodDescriptor(store)}
            move-result-object v0
            const v1, $id
            const-wide/16 v2, 0x0
            invoke-virtual {v0, v1, v2, v3}, ${ReferenceUtil.getMethodDescriptor(getLong)}
            move-result-wide v0
            return-wide v0
        """)
        clipboard.methods.remove(stub)
        clipboard.methods.add(hiddenBefore)

        // It takes the recent copies (items copied together count once) until their number reaches 5:
        // const/4 vN, 0x5, then if-ge copies, vN in its loop. Items of the same copy jump to that check.
        val five = li.indexOfFirst { it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 5 }
        if (five < 0) throw PatchException("clipboard loader: number of recent copies not found")
        val copies = (li[five] as OneRegisterInstruction).registerA
        val check = (five + 1 until li.size).singleOrNull { i ->
            li[i].opcode == Opcode.IF_GE && (li[i] as TwoRegisterInstruction).registerB == copies
        } ?: throw PatchException("clipboard loader: recent copies check not found")
        loader.addInstructionsAtLabel(check, """
            invoke-static/range {v$copies .. v$copies}, $CLIPBOARD->recentCopies(I)I
            move-result v$copies
        """)

        // Two more loops stop when the number of copies goes over 5: const/4 vN, 0x5, then if-gt copies, vN.
        fun overFive(m: Method) = m.implementation!!.instructions.toList().let { ins ->
            (0 until ins.size - 1).singleOrNull { i ->
                ins[i].opcode == Opcode.CONST_4 && (ins[i] as NarrowLiteralInstruction).narrowLiteral == 5 &&
                    ins[i + 1].opcode == Opcode.IF_GT &&
                    (ins[i + 1] as TwoRegisterInstruction).registerB == (ins[i] as OneRegisterInstruction).registerA
            }
        }
        fun MutableMethod.useRecentCopies(five: Int) {
            val n = (getInstruction(five) as OneRegisterInstruction).registerA
            addInstructionsAtLabel(five + 1, """
                invoke-static/range {v$n .. v$n}, $CLIPBOARD->recentCopies(I)I
                move-result v$n
            """)
        }

        // After a change (pinning an item, for one) Gboard reloads the items with its own copy of that loop.
        val reloader = single("clipboard reloader") { _, m ->
            m.strings().let { "((%s | ?) - (%s & ?)) & ? = 0" in it && "timestamp DESC limit %d" in it }
        }
        reloader.useRecentCopies(
            overFive(reloader) ?: throw PatchException("clipboard reloader: number of recent copies not found"),
        )

        // The clipboard's list then cuts the recent items after the 5th copy, right before Gboard saves the
        // time of the oldest one it shows: a method with no parameters that counts the copies in a HashSet,
        // keeps at most 100 items in all (rsub-int/lit8 100) and removes the rest with List.remove(int).
        val trim = single("clipboard list trim") { _, m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() && m.implementation != null &&
                m.implementation!!.instructions.let { ins ->
                    ins.any { it.opcode == Opcode.RSUB_INT_LIT8 && (it as NarrowLiteralInstruction).narrowLiteral == 100 } &&
                        ins.any {
                            it.opcode == Opcode.NEW_INSTANCE &&
                                ((it as ReferenceInstruction).reference as TypeReference).type == "Ljava/util/HashSet;"
                        } &&
                        ins.any {
                            it.opcode == Opcode.INVOKE_INTERFACE &&
                                ((it as ReferenceInstruction).reference as MethodReference).let { r ->
                                    r.definingClass == "Ljava/util/List;" && r.name == "remove" && r.parameterTypes.map { t -> t.toString() } == listOf("I")
                                }
                        }
                } && overFive(m) != null
        }
        trim.useRecentCopies(overFive(trim)!!)

        // The cleanup of expired items deletes the unpinned ones older than now minus the time limit
        // (Instant.minusMillis, toEpochMilli). With a longer time it also deletes the ones Gboard hides.
        val cleanup = single("clipboard cleanup") { _, m -> "deleteExpiredItemsInternal" in m.strings() }
        val ci = cleanup.implementation!!.instructions.toList()
        val limitCall = ci.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_STATIC && ((ins as ReferenceInstruction).reference as MethodReference).let {
                it.definingClass == limit.definingClass && it.name == limit.name && it.returnType == "J" &&
                    it.parameterTypes.map { t -> t.toString() } == listOf("Landroid/content/Context;")
            }
        }
        if (limitCall < 0) throw PatchException("clipboard cleanup: time limit not found")
        val toMillis = (limitCall + 1 until ci.size - 1).firstOrNull { i ->
            ci[i].opcode == Opcode.INVOKE_VIRTUAL && ci[i + 1].opcode == Opcode.MOVE_RESULT_WIDE &&
                ((ci[i] as ReferenceInstruction).reference as MethodReference).name == "toEpochMilli"
        } ?: throw PatchException("clipboard cleanup: cutoff not found")
        val cutoff = (ci[toMillis + 1] as OneRegisterInstruction).registerA
        cleanup.addInstructions(toMillis + 2, """
            invoke-static/range {v$cutoff .. v${cutoff + 1}}, $CLIPBOARD->deleteBefore(J)J
            move-result-wide v$cutoff
        """)
    }
}

@Suppress("unused")
val pinnedClipboardFirstPatch = bytecodePatch(
    name = "Pinned clipboard items first",
    description = "Lets the No-Google settings show the pinned items at the top of Gboard's clipboard, above the recent " +
        "ones. Turned on in No-Google settings → Clipboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        mutableClassDefBy(PINNED_CLIPBOARD).methods.single { it.name == "patched" }.replaceInstruction(0, "const/4 v0, 0x1")

        fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
        fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference
        fun Method.code() = implementation?.instructions?.toList() ?: emptyList()
        fun Instruction.calls(type: String, name: String, vararg params: String) = method()?.let {
            it.definingClass == type && it.name == name && it.parameterTypes.map { t -> t.toString() } == params.toList()
        } == true
        val list = "Ljava/util/List;"

        // ClipboardAdapter's list holds three headers, constants of the item class, each before its items:
        // Recent, Pinned and a third one. Gboard finds an item's place from its header, so the sections can
        // trade places in the list; the code patched below is what expects Recent to come first.
        val name = "com/google/android/apps/inputmethod/libs/clipboard/ClipboardAdapter"
        val adapter = findMethods { _, m -> m.name == "<clinit>" && name in m.strings() }
            .singleOrNull()?.first?.type ?: throw PatchException("clipboard adapter not found")
        val methods = mutableClassDefBy(adapter).methods
        fun only(what: String, predicate: (Method) -> Boolean) =
            methods.filter(predicate).singleOrNull() ?: throw PatchException("clipboard adapter: $what not found")

        // It counts each section's items: indexOf(Pinned), indexOf(third), then sets the three counts.
        val count = only("item counts") { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() && m.code().let { ins ->
                ins.count { it.opcode == Opcode.IPUT && it.field()?.definingClass == adapter } == 3 &&
                    ins.count { it.calls(list, "indexOf", "Ljava/lang/Object;") } == 4
            }
        }
        val counts = count.code().filter { it.opcode == Opcode.IPUT }.map { it.field()!! }
        val (recentCount, pinnedCount) = counts
        val headers = count.code().filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { it.field() }
            .filter { it.type == it.definingClass }
        if (headers.size != 2) throw PatchException("clipboard adapter: section headers not found")
        val (pinnedHeader, thirdHeader) = headers
        val recentHeader = methods.flatMap { it.code() }
            .filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { it.field() }
            .filter { it.definingClass == pinnedHeader.definingClass && it.type == pinnedHeader.type }
            .distinctBy { it.name }.singleOrNull { it.name != pinnedHeader.name && it.name != thirdHeader.name }
            ?: throw PatchException("clipboard adapter: Recent header not found")

        // It cuts the recent items to 100 minus the pinned ones, which tells the two counts apart.
        val trim = only("list trim") { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() && m.code().let { ins ->
                ins.any { it.opcode == Opcode.RSUB_INT_LIT8 && (it as NarrowLiteralInstruction).narrowLiteral == 100 } &&
                    ins.any { it.calls(list, "remove", "I") }
            }
        }
        val trimCounts = trim.code().filter { it.opcode == Opcode.IGET }.map { it.field()!!.name }
        if (trimCounts.firstOrNull() != pinnedCount.name || trimCounts.drop(1).any { it != recentCount.name }) {
            throw PatchException("clipboard adapter: unexpected item counts")
        }

        // Which headers show is worked out after every change; the toolbar's title and the Edit button
        // that moves between the headers follow the first item on screen.
        fun usesHeaders(m: Method) = m.returnType == "V" && m.code().mapNotNull { it.field() }.let { fields ->
            fields.any { it.name == pinnedHeader.name && it.definingClass == pinnedHeader.definingClass } &&
                fields.any { it.name == thirdHeader.name && it.definingClass == thirdHeader.definingClass }
        }
        val showHeaders = only("header visibility") { it.params() == listOf("Z") && usesHeaders(it) }
        val title = only("title") { m ->
            m.parameterTypes.isEmpty() && usesHeaders(m) && m.code().none { it.opcode == Opcode.IPUT }
        }
        val editButton = only("edit button") {
            it.params() == listOf("Landroid/support/v7/widget/RecyclerView;") && usesHeaders(it)
        }
        val shown = showHeaders.code().filter { it.opcode == Opcode.IPUT_BOOLEAN }.map { it.field()!! }
        if (shown.size != 3) throw PatchException("clipboard adapter: header switches not found")
        val (recentShown, pinnedShown) = shown
        val views = editButton.code().filter { it.opcode == Opcode.IGET_OBJECT && it.field()!!.definingClass == adapter }
            .map { it.field()!! }.groupBy { it.name }.values.filter { it.size == 2 }.map { it.first() }
        if (views.size != 3 || views.distinctBy { it.type }.size != 1) {
            throw PatchException("clipboard adapter: header views not found")
        }

        // All of it treats the two sections alike, so it's right again once Recent and Pinned trade places.
        val pairs = listOf(recentCount to pinnedCount, recentShown to pinnedShown, views[0] to views[1])
        fun MutableMethod.tradePlaces() {
            code().forEachIndexed { i, ins ->
                val field = ins.field() ?: return@forEachIndexed
                if (ins.opcode == Opcode.SGET_OBJECT && field.definingClass == pinnedHeader.definingClass &&
                    field.name == pinnedHeader.name
                ) {
                    val register = (ins as OneRegisterInstruction).registerA
                    replaceInstruction(i, "sget-object v$register, ${ReferenceUtil.getFieldDescriptor(recentHeader)}")
                }
                if (field.definingClass != adapter || ins !is TwoRegisterInstruction) return@forEachIndexed
                val other = pairs.firstNotNullOfOrNull { (a, b) ->
                    if (field.name == a.name) b else if (field.name == b.name) a else null
                } ?: return@forEachIndexed
                replaceInstruction(
                    i, "${ins.opcode.name} v${ins.registerA}, v${ins.registerB}, ${ReferenceUtil.getFieldDescriptor(other)}",
                )
            }
        }

        // The switch decides the order when Gboard loads the list, so each of these methods keeps its own code and
        // gets a copy with the changes, which runs while the list has the pinned items on top.
        fun copyForPinnedFirst(method: MutableMethod, vararg listPath: FieldReference): MutableMethod {
            val copy = ImmutableMethod(
                method.definingClass, "${method.name}PinnedFirst", method.parameters, method.returnType, method.accessFlags,
                null, null, method.implementation,
            ).toMutable()
            mutableClassDefBy(method.definingClass).methods.add(copy)
            val call = if (AccessFlags.PRIVATE.isSet(method.accessFlags)) "invoke-direct" else "invoke-virtual"
            method.addInstructionsWithLabels(
                0,
                "move-object/from16 v0, p0\n" +
                    listPath.joinToString("") { "iget-object v0, v0, ${ReferenceUtil.getFieldDescriptor(it)}\n" } + """
                    invoke-static {v0}, $PINNED_CLIPBOARD->pinnedOnTop(Ljava/util/List;)Z
                    move-result v0
                    if-eqz v0, :recent_first
                    $call/range {p0 .. p${method.parameters.size}}, ${ReferenceUtil.getMethodDescriptor(copy)}
                    return-void
                """,
                ExternalLabel("recent_first", method.getInstruction(0)),
            )
            return copy
        }
        val listField = count.code().first { it.opcode == Opcode.IGET_OBJECT && it.field()!!.type == list }.field()!!
        val copies = listOf(count, showHeaders, title, editButton).map { copyForPinnedFirst(it, listField) }
        val (countCopy, _, titleCopy) = copies

        // The title is one of three strings: Recent, Pinned and the third section's.
        val strings = titleCopy.code().withIndex().filter { (_, it) ->
            it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral ushr 24 == 0x7f
        }
        if (strings.size != 3) throw PatchException("clipboard adapter: titles not found")
        for ((to, from) in listOf(strings[0] to strings[1], strings[1] to strings[0])) {
            val register = (to.value as OneRegisterInstruction).registerA
            titleCopy.replaceInstruction(to.index, "const v$register, ${(from.value as NarrowLiteralInstruction).narrowLiteral}")
        }
        copies.forEach { it.tradePlaces() }

        // Gboard also notes the length of each pinned item, from indexOf(Pinned) + 1 to indexOf(third): now
        // from 0 + 1 to indexOf(Recent), which the swap above left in the first of the two.
        val ends = countCopy.code().withIndex().filter { (_, it) -> it.calls(list, "indexOf", "Ljava/lang/Object;") }
            .map { (i, _) ->
                (countCopy.getInstruction(i + 1) as Instruction).takeIf { it.opcode == Opcode.MOVE_RESULT }
                    ?.let { i + 1 to (it as OneRegisterInstruction).registerA }
                    ?: throw PatchException("clipboard adapter: unexpected item counts")
            }
        val (start, end) = ends[2].second to ends[3].second
        countCopy.addInstructions(ends[3].first + 1, """
            move/from16 v$end, v$start
            const/16 v$start, 0x0
        """)

        // The trim reads and removes recent items by their number, the same as their position with Recent first.
        val item = trim.code().withIndex().singleOrNull { (_, it) -> it.calls(list, "get", "I") }
            ?: throw PatchException("clipboard list trim: item read not found")
        fun recentItem(call: Instruction) = (call as FiveRegisterInstruction).let {
            "invoke-static {v${it.registerC}, v${it.registerD}}, $PINNED_CLIPBOARD->recentItem(Ljava/util/List;I)Ljava/lang/Object;"
        }
        trim.replaceInstruction(item.index, recentItem(item.value))
        val ti = trim.code()
        val remove = ti.indices.single { ti[it].calls(list, "remove", "I") }
        val (items, position) = (ti[remove] as FiveRegisterInstruction).let { it.registerC to it.registerD }
        val notify = remove + 1
        if (ti[notify].opcode != Opcode.INVOKE_VIRTUAL || ti[notify].method()!!.parameterTypes.map { it.toString() } != listOf("I") ||
            (ti[notify] as FiveRegisterInstruction).registerD != position
        ) throw PatchException("clipboard list trim: unexpected removal")
        trim.addInstructions(notify + 1, """
            invoke-static {v$items, v$position}, $PINNED_CLIPBOARD->recentPosition(Ljava/util/List;I)I
            move-result v$position
        """)
        trim.addInstructionsAtLabel(remove, """
            invoke-static {v$items, v$position}, $PINNED_CLIPBOARD->listPosition(Ljava/util/List;I)I
            move-result v$position
        """)

        // After pinning or unpinning, the keyboard saves the time of the last recent item, found the same way,
        // and hides every older one.
        val pin = single("clipboard pinning") { cd, m ->
            cd.type != adapter && m.code().any { it.opcode == Opcode.IGET && it.field()!!.let { f ->
                f.definingClass == adapter && f.name == recentCount.name
            } }
        }
        val pi = pin.code()
        val read = pi.indexOfFirst { it.opcode == Opcode.IGET && it.field()!!.let { f ->
            f.definingClass == adapter && f.name == recentCount.name
        } }
        val last = (read + 1 until pi.size).firstOrNull { pi[it].calls(list, "get", "I") }
            ?.takeIf { (pi[it] as FiveRegisterInstruction).registerD == (pi[read] as TwoRegisterInstruction).registerA }
            ?: throw PatchException("clipboard pinning: last recent item not found")
        pin.replaceInstruction(last, recentItem(pi[last]))

        // The Edit button over the list hides by the first item in view, counting hidden headers.
        val scroll = single("clipboard scroll listener") { cd, m ->
            cd.type != adapter && m.params() == listOf("Landroid/support/v7/widget/RecyclerView;", "I", "I") &&
                m.code().any { it.opcode == Opcode.IGET_BOOLEAN && it.field()!!.let { f ->
                    f.definingClass == adapter && f.name == recentShown.name
                } }
        }
        val scrolled = scroll.code().first { it.opcode == Opcode.IGET_OBJECT && it.field()!!.type == adapter }.field()!!
        copyForPinnedFirst(scroll, scrolled, listField).tradePlaces()

        // Loaded items go into the list with addAll, then the headers are worked out.
        fun Instruction.callsShowHeaders() = calls(adapter, showHeaders.name, "Z")
        val loaded = single("clipboard items loaded") { cd, m ->
            cd.type != adapter && m.code().let { ins ->
                val shows = ins.indexOfFirst { it.callsShowHeaders() }
                shows > 0 && ins[shows - 1].let { it.calls(list, "addAll", "Ljava/util/Collection;") } ||
                    shows > 1 && ins[shows - 2].calls(list, "addAll", "Ljava/util/Collection;")
            }
        }
        val fill = loaded.code().let { ins ->
            val shows = ins.indexOfFirst { it.callsShowHeaders() }
            (shows - 1 downTo 0).first { ins[it].calls(list, "addAll", "Ljava/util/Collection;") }
        }
        val fresh = (loaded.getInstruction(fill) as FiveRegisterInstruction).registerD
        loaded.addInstructionsAtLabel(fill, """
            invoke-static {v$fresh}, $PINNED_CLIPBOARD->pinnedFirst(Ljava/util/List;)Ljava/util/List;
            move-result-object v$fresh
        """)

        val extension = mutableClassDefBy(PINNED_CLIPBOARD).methods
        for ((stub, header) in listOf("recentHeader" to recentHeader, "pinnedHeader" to pinnedHeader, "thirdHeader" to thirdHeader)) {
            extension.single { it.name == stub }
                .replaceInstruction(0, "sget-object v0, ${ReferenceUtil.getFieldDescriptor(header)}")
        }
    }
}

@Suppress("unused")
val spaceBarRowHeightPatch = bytecodePatch(
    name = "Space bar row height",
    description = "Lets the No-Google settings make the keyboard's bottom row, the one with the space bar, " +
        "shorter, so the keyboard takes less of the screen. Set in No-Google settings → Keyboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        mutableClassDefBy(BOTTOM_ROW).methods.single { it.name == "patched" }.replaceInstruction(0, "const/4 v0, 0x1")

        // SoftKeyboardView's height setter, the only place it sets its own height: BottomRow picks the height.
        val keyboardView = mutableClassDefBy("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;")
        val setter = keyboardView.methods.filter { m ->
            val ins = m.implementation?.instructions?.toList() ?: return@filter false
            m.returnType == "V" && m.params() == listOf("I") && ins.any {
                it.opcode == Opcode.IPUT && ((it as ReferenceInstruction).reference as FieldReference).let { f ->
                    f.definingClass == "Landroid/view/ViewGroup\$LayoutParams;" && f.name == "height"
                }
            } && ins.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setLayoutParams" }
        }.singleOrNull() ?: throw PatchException("keyboard height setter not found")
        setter.addInstructions(0, """
            invoke-static/range {p0 .. p1}, $BOTTOM_ROW->height(Landroid/view/View;I)I
            move-result p1
        """)
    }
}

/** The names and icons of the toolbar's Incognito and Autocorrect buttons. */
private val toolbarButtonsPatch = resourcePatch {
    execute {
        // "incognito" of Pictogrammers' Material Design Icons (Apache 2.0)
        addIcon("nogoogle_incognito", "M17.06 13C15.2 13 13.64 14.33 13.24 16.1C12.29 15.69 11.42 15.8 10.76 16.09C10.35 14.31 " +
            "8.79 13 6.94 13C4.77 13 3 14.79 3 17C3 19.21 4.77 21 6.94 21C9 21 10.68 19.38 10.84 17.32C11.18 17.08 12.07 16.63 " +
            "13.16 17.34C13.34 19.39 15 21 17.06 21C19.23 21 21 19.21 21 17C21 14.79 19.23 13 17.06 13M6.94 19.86C5.38 19.86 " +
            "4.13 18.58 4.13 17S5.39 14.14 6.94 14.14C8.5 14.14 9.75 15.42 9.75 17S8.5 19.86 6.94 19.86M17.06 19.86C15.5 19.86 " +
            "14.25 18.58 14.25 17S15.5 14.14 17.06 14.14C18.62 14.14 19.88 15.42 19.88 17S18.61 19.86 17.06 19.86M22 10.5H2V12H22" +
            "V10.5M15.53 2.63C15.31 2.14 14.75 1.88 14.22 2.05L12 2.79L9.77 2.05L9.72 2.04C9.19 1.89 8.63 2.17 8.43 2.68L6 9H18" +
            "L15.56 2.68L15.53 2.63Z", 24)
        // "spellcheck"
        addIcon("nogoogle_autocorrect", "M564,880L394,710L450,654L564,768L790,542L846,598L564,880ZM120,640L314,120L408,120" +
            "L602,640L510,640L464,508L254,508L208,640L120,640ZM282,432L438,432L362,216L358,216L282,432Z")
        document("res/values/strings.xml").use { doc ->
            for (text in listOf("Incognito", "Autocorrect")) {
                val name = doc.createElement("string")
                name.setAttribute("name", "nogoogle_${text.lowercase()}")
                name.textContent = text
                doc.documentElement.appendChild(name)
            }
        }
    }
}

/** Where Gboard asks Google's font service for a font. The ones that come with the keyboard are the answer from here on. */
private val fontsPatch = bytecodePatch {
    dependsOn(extensionPatch)

    execute {
        val service = single("font service") { _, m ->
            "FontProvider.getFontFamilyResult" in m.strings() && m.params() == listOf("Landroid/content/Context;", "Ljava/util/List;")
        }
        val answer = service.returnType
        val font = classDefBy(answer).methods.single { it.params().isEmpty() && it.returnType.startsWith("[L") }.returnType.drop(1)
        service.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                const-class v2, $answer
                const-class v3, $font
                invoke-static {v0, v1, v2, v3}, $FONTS->answer(Landroid/content/Context;Ljava/util/List;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :ask
                check-cast v0, $answer
                return-object v0
            """,
            ExternalLabel("ask", service.getInstruction(0)),
        )
    }
}

/** The original's font, made by keyfont/make.py. */
private val lettersPatch = resourcePatch {
    execute { addAsset("nogoogle-font/letters.ttf") }
}

@Suppress("unused")
val keyboardFontPatch = bytecodePatch(
    name = "Keyboard font",
    description = "The keys and suggestions use Google Sans, as in the original. Gboard gets that font through Google Play " +
        "services, here it comes with the keyboard. No-Google settings can take a font file of your own instead.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(fontsPatch, lettersPatch)

    execute {
        // A phone that has Google Sans itself is never asked for the font, so an own one has to get in there
        single("font of the phone") { _, m ->
            m.returnType == "Landroid/graphics/Typeface;" && m.params() == listOf("Ljava/lang/String;") &&
                m.calls().any { it.definingClass == m.returnType && it.name == "equals" }
        }.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $FONTS->family(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p0
            """,
        )
    }
}

/** The pictures of the newest emojis, a font made by emojifont/make.py. */
private val emojiFontPatch = resourcePatch {
    execute { addAsset("nogoogle-emoji/new-emojis.ttf") }
}

@Suppress("unused")
val newestEmojisPatch = bytecodePatch(
    name = "Newest emojis",
    description = "Emojis that are newer than your phone's, in the apps that can show them. Gboard gets their pictures " +
        "through Google Play services, here they come with the keyboard. A switch in No-Google settings → Keyboard offers " +
        "them in every app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(flagHookPatch, fontsPatch, emojiFontPatch)

    execute {
        // Gboard keeps one emoji of each version, the newest first: version 18 in 18.8.4, 17 in 18.5.4
        val newest = classWithString("emoji_compat_version_representatives").methods.flatMap { it.strings() }
            .first { ",\uD83E\uDEE8," in it }.substringBefore(',').map { "\\u%04x".format(it.code) }.joinToString("")
        mutableClassDefBy(EMOJI_FONT).methods.single { it.name == "newest" }.replaceInstruction(0, "const-string v0, \"$newest\"")

        // An app says in its text field which emojis it can show. For a few that don't, EmojiFont does
        val apps = findMethods { _, m -> m.params() == listOf("Landroid/view/inputmethod/EditorInfo;") &&
            "android.support.text.emoji.emojiCompat_metadataVersion" in m.strings() }
        mutable(apps.singleOrNull() ?: throw PatchException("the apps' emoji versions: ${apps.size} matches"))
            .addInstructions(0, "invoke-static { p1 }, $EMOJI_FONT->field(Landroid/view/inputmethod/EditorInfo;)V")

        // Where an app takes new emojis, Gboard would only offer what that font has. The phone's own ones come first...
        val checker = classWithString("com/google/android/libraries/inputmethod/emoji/renderer/UnicodeRenderableChecker")
        mutableClassDefBy(checker.type).methods.single { m ->
            m.returnType == "Z" && m.params().size == 2 && m.params()[0] == "Ljava/lang/String;"
        }.addInstructionsWithLabels(0, """
            invoke-static { p1 }, $EMOJI_FONT->phoneHas(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :font
            return v0
            :font
            nop
        """)
        // ...in the keyboard's pictures too: 2 draws only what the phone doesn't have with the font, 1 whatever it can.
        findMethods { cd, m ->
            val text = "Ljava/lang/CharSequence;"
            m.returnType == text && m.params() == listOf(text, "I", "I", "I", "I") &&
                cd.methods.any { it.strings().any { s -> s.startsWith("EmojiCompat is not initialized") } }
        }.ifEmpty { throw PatchException("the emoji font's drawing was not found") }
            .forEach { mutable(it).addInstructions(0, "const/16 p5, 0x2") }
    }
}

@Suppress("unused")
val keyboardExtrasPatch = bytecodePatch(
    name = "Keyboard extras",
    description = "Adds switches to No-Google settings → Keyboard for a language key that works right after typing, a " +
        "swipe on the space bar that changes the language, a language remembered for each app, a floating keyboard in " +
        "landscape, no space after a suggestion you pick, a calculator that answers a sum when you type =, quotes or " +
        "brackets that go around the selected text, volume keys that move the cursor, more buttons for the toolbar (copy, " +
        "cut, paste, select all, incognito, and no autocorrect in one app), a swipe down that closes the keyboard, endings " +
        "for email addresses, a black background in dark mode, rounded top corners, a row of emojis in every app, keys " +
        "without the small numbers and symbols and less space under the keyboard. Resize can also make the keyboard higher " +
        "than Gboard allows when the phone is sideways.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch, flagHookPatch, keyboardNotePatch, toolbarButtonsPatch)

    execute {
        val typed = single("onUpdateSelection") { cd, m ->
            cd.superclass == "Landroid/inputmethodservice/InputMethodService;" && m.name == "onUpdateSelection" &&
                m.params() == List(6) { "I" } && m.implementation != null
        }
        typed.addInstructions(0,
            "invoke-static/range {p0 .. p0}, $CALCULATOR->typed(Landroid/inputmethodservice/InputMethodService;)V")
        swipeEvents()
        toolbarButtons()
        keyTexts()
        sidewaysHeight()
        single("autocorrect in a text field") { cd, m ->
            cd.type == "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;" && m.returnType == "Z" &&
                m.params().size == 2 && m.params()[0] == "Landroid/view/inputmethod/EditorInfo;"
        }.addInstructionsWithLabels(0, """
            invoke-static/range { p1 .. p1 }, $APP_AUTOCORRECT->off(Landroid/view/inputmethod/EditorInfo;)Z
            move-result v0
            if-eqz v0, :gboard
            const/4 v0, 0x0
            return v0
            :gboard
            nop
        """)
        single("text sent to the app") { _, m -> m.returnType == "V" && "InputConnectionUtil.commitText" in m.strings() }
            .addInstructionsWithLabels(0, """
                invoke-static { p0, p1 }, $WRAP_SELECTION->wrap(Landroid/view/inputmethod/InputConnection;Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :type
                return-void
                :type
                nop
            """)
        // The colors a theme takes from the wallpaper, read by name and set in the constructor. Two are backgrounds: the
        // keyboard's and the emoji page's.
        val colors = single("wallpaper colors") { _, m -> "color_gm3_surface_container" in m.strings() }
        val made = mutableClassDefBy(colors.definingClass).methods.single { it.name == "<init>" }
        fun MutableMethod.field(at: Int) = ReferenceUtil.getFieldDescriptor(
            getInstruction<ReferenceInstruction>(at).reference as FieldReference)
        val light = made.field(made.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.IPUT_BOOLEAN })
        for (name in listOf("color_gm3_surface_container", "color_gm3_surface_container_low")) {
            val named = colors.implementation!!.instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == name
            }
            val background = colors.field((named downTo 0).first { colors.getInstruction(it).opcode == Opcode.IGET })
            made.addInstructionsAtLabel(made.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }, """
                iget v0, p0, $background
                iget-boolean v1, p0, $light
                invoke-static { v0, v1 }, $KEYBOARD_EXTRAS->background(IZ)I
                move-result v0
                iput v0, p0, $background
            """)
        }
        // Hardware keys, the volume keys too, come to the class that LatinIME extends
        val service = mutableClassDefBy(classDefBy("Lcom/android/inputmethod/latin/LatinIME;").superclass!!)
        for (key in listOf("onKeyDown", "onKeyUp")) service.methods.single { it.name == key }.addInstructionsWithLabels(0, """
            invoke-static/range { p0 .. p2 }, $VOLUME_CURSOR->key(Landroid/inputmethodservice/InputMethodService;ILandroid/view/KeyEvent;)Z
            move-result v0
            if-eqz v0, :gboard
            return v0
            :gboard
            nop
        """)
        single("touch on the keyboard") { cd, m ->
            cd.type == "Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;" && m.name == "dispatchTouchEvent"
        }.addInstructionsWithLabels(0, """
            invoke-static { p0, p1 }, $TOOLBAR_SWIPE->touch(Landroid/view/View;Landroid/view/MotionEvent;)Z
            move-result v0
            if-eqz v0, :gboard
            return v0
            :gboard
            nop
        """)
        // The bar with the arrow under the keyboard, which Gboard itself hides while the keyboard floats
        val bar = single("bar under the keyboard") { _, m -> m.name == "<clinit>" && "disable_hide_nav_bar" in m.strings() }
        mutableClassDefBy(bar.definingClass).methods.single { m ->
            m.params() == listOf("Landroid/view/Window;", "Z") &&
                m.calls().any { it.returnType == "Landroid/view/WindowInsetsController;" }
        }.addInstructions(0, """
            invoke-static { p1 }, $KEYBOARD_EXTRAS->bottomBar(Z)Z
            move-result p1
        """)
        mutableClassDefBy(KEYBOARD_EXTRAS).methods.single { it.name == "patched" }.replaceInstruction(0, "const/4 v0, 0x1")
    }
}

/** More room for Gboard's own Resize when the phone is sideways, see SidewaysHeight. */
private fun BytecodePatchContext.sidewaysHeight() {
    val greatest = single("greatest height of the keyboard") { _, m -> "calculateMaxKeyboardBodyHeight" in m.strings() }
    val minus = greatest.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.SUB_INT }
    val left = greatest.getInstruction<ThreeRegisterInstruction>(minus).registerC // taken off the screen's height for the app
    greatest.addInstructions(minus, """
        invoke-static { v$left, p1 }, $SIDEWAYS_HEIGHT->leave(IZ)I
        move-result v$left
    """)
    // Each keyboard and panel asks for it when it comes up
    val told = single("greatest height told to a keyboard") { _, m -> "Set max keyboard height:%d." in m.strings() }
    val ask = told.implementation!!.instructions.withIndex().single { (_, it) ->
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { m ->
            m.returnType == "I" && m.parameterTypes.map { t -> t.toString() } == listOf("Z")
        } == true
    }.index
    val answer = told.getInstruction<OneRegisterInstruction>(ask + 1).registerA
    told.addInstructions(ask + 2, """
        invoke-static { v$answer }, $SIDEWAYS_HEIGHT->own(I)I
        move-result v$answer
    """)
    // Its height: what it comes with, times what it was resized to, and at most the greatest one
    val height = single("height of a keyboard") { cd, m ->
        cd.type == "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;" && m.returnType == "I" &&
            m.params().isEmpty() && m.calls().map { it.name }.containsAll(listOf("min", "ceil"))
    }
    val most = height.implementation!!.instructions.indexOfLast {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "min"
    }
    val limit = height.getInstruction<FiveRegisterInstruction>(most).registerD
    height.addInstructions(most, """
        invoke-static { v$limit }, $SIDEWAYS_HEIGHT->raised(F)F
        move-result v$limit
    """)
    val changed = single("height after a new greatest one") { _, m -> "maybeAdjustHeightOnMaxHeightChange" in m.strings() }
    val round = changed.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.FLOAT_TO_INT }
    val whole = changed.getInstruction<TwoRegisterInstruction>(round).registerA
    changed.addInstructions(round + 1, """
        invoke-static { v$whole }, $SIDEWAYS_HEIGHT->raised(I)I
        move-result v$whole
    """)
}

/** ToolbarButton's buttons, made with the calls that make the toolbar's Undo and added before Gboard adds its first one. */
private fun BytecodePatchContext.toolbarButtons() {
    toolbarIds("$TOOLBAR_BUTTON->ids")
    val add = single("toolbar button added") { _, m ->
        "AddAccessPointNotification.notifyInternal->NotificationCenter.notify" in m.strings()
    }
    val undo = classDefBy(single("undo button") { _, m ->
        "UndoAccessPointModuleProvider\$AccessPointProviderModule.onCreate" in m.strings()
    }.definingClass).methods.single { it.params() == listOf("Landroid/content/Context;") && it.returnType.startsWith("L") }
    val button = add.params()[0]
    val steps = undo.calls().let { c -> c.drop(c.indexOfFirst { it.definingClass == button }).take(6) }
    if (steps.map { it.parameterTypes.joinToString("") } != listOf("", "Ljava/lang/String;", "I", "I", "I", "")) {
        throw PatchException("undo button: unknown steps")
    }
    val tap = classDefBy(steps[0].returnType).methods.single { it.params() == listOf("Ljava/lang/Runnable;") }
    val (start, id, icon, label, spoken) = steps.map { ReferenceUtil.getMethodDescriptor(it) }
    mutableClassDefBy(add.definingClass).methods.add(ImmutableMethod(add.definingClass, "nogoogleButton", emptyList(), "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(3)).toMutable().apply {
        addInstructionsWithLabels(0, """
            invoke-static { }, $TOOLBAR_BUTTON->next()$TOOLBAR_BUTTON
            move-result-object v1
            if-eqz v1, :none
            invoke-static { }, $start
            move-result-object v0
            iget-object v2, v1, $TOOLBAR_BUTTON->id:Ljava/lang/String;
            invoke-virtual { v0, v2 }, $id
            iget v2, v1, $TOOLBAR_BUTTON->icon:I
            invoke-virtual { v0, v2 }, $icon
            iget v2, v1, $TOOLBAR_BUTTON->name:I
            invoke-virtual { v0, v2 }, $label
            invoke-virtual { v0, v2 }, $spoken
            invoke-virtual { v0, v1 }, ${ReferenceUtil.getMethodDescriptor(tap)}
            invoke-virtual { v0 }, ${ReferenceUtil.getMethodDescriptor(steps[5])}
            move-result-object v0
            const/4 v1, 0x0
            filled-new-array { v1 }, [I
            move-result-object v2
            invoke-static { v0, v1, v2 }, ${ReferenceUtil.getMethodDescriptor(add)}
            :none
            return-void
        """)
    })
    add.addInstructions(0, "invoke-static { }, ${add.definingClass}->nogoogleButton()V") // which comes back here for the next
}

/** Every text a key shows goes through KeyboardExtras.keyText, which can leave out the small symbol. */
private fun BytecodePatchContext.keyTexts() {
    // A key flicked down for its symbol looks up the views to animate: the letter first, then the symbol
    val flicked = single("flicked key") { _, m ->
        m.returnType == "V" && m.params() ==
            listOf("Lcom/google/android/libraries/inputmethod/metadata/ActionDef;", "Z", "Z", "Z", "J", "I")
    }
    val (letter, symbol) = flicked.implementation!!.instructions.withIndex().filter { (_, i) ->
        ((i as? ReferenceInstruction)?.reference as? MethodReference)?.name == "findViewById"
    }.map { flicked.getInstruction<NarrowLiteralInstruction>(it.index - 1).narrowLiteral }
    val shown = single("texts of a key") { cd, m ->
        cd.type == "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;" && m.params() ==
            listOf("Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;") && m.calls().any { it.name == "setText" }
    }
    val code = shown.implementation!!.instructions.toList()
    if (code.none { (it as? NarrowLiteralInstruction)?.narrowLiteral == letter }) throw PatchException("letter of a key not found")
    fun call(name: String, from: Int) = (from until code.size).first {
        ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.name == name
    }
    val empty = call("isEmpty", 0)
    val text = shown.getInstruction<FiveRegisterInstruction>(empty).registerC
    val view = shown.getInstruction<FiveRegisterInstruction>(call("setVisibility", empty)).registerC
    val free = shown.getInstruction<OneRegisterInstruction>(empty + 1).registerA // move-result
    shown.addInstructionsAtLabel(empty, """
        const v$free, $symbol
        invoke-static { v$view, v$text, v$free }, $KEYBOARD_EXTRAS->keyText(Landroid/view/View;Ljava/lang/CharSequence;I)Ljava/lang/CharSequence;
        move-result-object v$text
    """)
}

/**
 * A swipe on a key: KeyboardExtras says after how much time and way it counts as one, and every event it sends goes
 * through KeyboardExtras.swipe, which can send another key or none.
 */
private fun BytecodePatchContext.swipeEvents() {
    val handler = "Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;"
    val started = single("start of a swipe") { cd, m ->
        cd.type == handler && m.returnType == "Z" && m.params() == listOf("Landroid/view/MotionEvent;", "I")
    }
    val delay = started.implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.IGET_WIDE && ((it as ReferenceInstruction).reference as FieldReference).definingClass != handler
    }
    val millis = started.getInstruction<TwoRegisterInstruction>(delay).registerA
    started.addInstructions(delay + 1, """
        invoke-static { p0, v$millis, v${millis + 1} }, $KEYBOARD_EXTRAS->swipeDelay(Ljava/lang/Object;J)J
        move-result-wide v$millis
    """)
    val start = mutableClassDefBy(handler).fields.single { it.type == "F" }.name
    single("way of a swipe") { cd, m -> cd.type == handler && m.returnType == "Z" && m.params() == listOf("I", "F", "F") }
        .addInstructionsWithLabels(0, """
            iget v0, p0, $handler->$start:F
            sub-float v0, p2, v0
            invoke-static { p0, v0 }, $KEYBOARD_EXTRAS->swipes(Ljava/lang/Object;F)Z
            move-result v0
            if-nez v0, :far
            return v0
            :far
            nop
        """)
    val send = single("swipe events") { cd, m ->
        cd.type == handler && m.returnType == "V" && m.params().size == 2 && m.params()[1] == "J"
    }
    val data = send.params()[0] // a key's code and what comes with it, here how far the swipe went
    val key = mutableClassDefBy(data)
    val fields = key.fields.filter { AccessFlags.FINAL.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val code = fields.single { it.type == "I" }.name
    val steps = fields.single { it.type == "Ljava/lang/Object;" }.name
    val constructor = key.methods.single { it.name == "<init>" && it.params().size == 4 }.params().joinToString("")
    key.methods.add(ImmutableMethod(data, "nogoogleKey", listOf(ImmutableMethodParameter("I", null, null)), data,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(4)).toMutable().apply {
        addInstructions(0, """
            new-instance v0, $data
            const/4 v1, 0x0
            const v2, 0x7fffffff
            invoke-direct { v0, p0, v1, v1, v2 }, $data-><init>($constructor)V
            return-object v0
        """)
    })
    send.addInstructionsWithLabels(0, """
        iget v0, p1, $data->$code:I
        iget-object v1, p1, $data->$steps:Ljava/lang/Object;
        invoke-static { v0, v1 }, $KEYBOARD_EXTRAS->swipe(ILjava/lang/Object;)I
        move-result v1
        if-eq v0, v1, :send
        if-nez v1, :other
        return-void
        :other
        invoke-static { v1 }, $data->nogoogleKey(I)$data
        move-result-object p1
        :send
        nop
    """)
}

/**
 * AccessPointsBar keeps the toolbar capacity it read when it was built; every read asks
 * PortedFeatures.toolbarCapacity instead, so a new count applies at once. Its "bar is full" tests
 * become count >= capacity, so a capacity lowered below the items shown never lets the bar grow.
 */
internal val toolbarCapacityPatch = bytecodePatch {
    dependsOn(extensionPatch)

    execute {
        val bar = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;"
        // The capacity field: adding an item compares the item count with it (iget, iget, if-ne).
        val capacity = classDefBy(bar).methods.flatMap { m ->
            val ins = m.implementation?.instructions?.toList() ?: emptyList()
            if (m.params().size != 1 || m.returnType != "V") return@flatMap emptyList()
            (0 until maxOf(0, ins.size - 2)).mapNotNull { i ->
                val (a, b, c) = Triple(ins[i], ins[i + 1], ins[i + 2])
                if (a.opcode != Opcode.IGET || b.opcode != Opcode.IGET || c.opcode != Opcode.IF_NE) return@mapNotNull null
                val count = (a as ReferenceInstruction).reference as FieldReference
                val cap = (b as ReferenceInstruction).reference as FieldReference
                cap.takeIf { count.definingClass == bar && it.definingClass == bar && count.type == "I" && it.type == "I" }
            }
        }.distinctBy { it.name }.singleOrNull() ?: throw PatchException("toolbar capacity field not found")
        var wrapped = 0
        for (m in mutableClassDefBy(bar).methods) {
            if (m.name == "<init>") continue
            val ins = m.implementation?.instructions ?: continue
            val reads = ins.indices.filter { i ->
                ins[i].opcode == Opcode.IGET && ((ins[i] as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == bar && it.name == capacity.name && it.type == "I"
                }
            }
            for (at in reads.reversed()) {
                val reg = (ins[at] as TwoRegisterInstruction).registerA
                // iget capacity; if-ne count, capacity, :not_full  ->  if-lt count, capacity, :not_full
                (ins.getOrNull(at + 1) as? BuilderInstruction22t)?.takeIf { it.opcode == Opcode.IF_NE && it.registerB == reg }?.let {
                    m.implementation!!.replaceInstruction(at + 1, BuilderInstruction22t(Opcode.IF_LT, it.registerA, it.registerB, it.target))
                }
                m.addInstructions(at + 1, """
                    invoke-static/range {v$reg .. v$reg}, $PORTED->toolbarCapacity(I)I
                    move-result v$reg
                """)
                wrapped++
            }
        }
        if (wrapped == 0) throw PatchException("toolbar capacity: no reads")
    }
}

@Suppress("unused")
val serverValuesPatch = bytecodePatch(
    name = "Original Gboard behavior",
    description = "Google's servers tell the original Gboard how to behave: how it reads swipes and taps, when it corrects " +
        "an earlier word, which emojis it suggests. This Gboard can't ask them, so those settings are built in.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        val manager = "com/google/android/libraries/inputmethod/flag/FlagManager"
        val create = single("flag creation") { cd, m ->
            m.params() == listOf("Ljava/lang/Class;", "Ljava/lang/String;", "Ljava/lang/Object;", "Z") &&
                cd.methods.any { manager in it.strings() }
        }
        create.addInstructions(0, """
            invoke-static/range {p2 .. p3}, $SERVER_VALUES->of(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p3
        """)
        // the ones whose default is in a resource, all switches
        single("flag creation from a resource") { cd, m ->
            m.params() == listOf("Ljava/lang/String;", "Z") && m.returnType.startsWith("L") && cd.methods.any { manager in it.strings() }
        }.addInstructions(0, """
            invoke-static/range {p1 .. p2}, $SERVER_VALUES->of(Ljava/lang/String;Z)Z
            move-result p2
        """)

        // Emoji Kitchen's list has to be of the version that this Gboard reads: it logs both before it compares them.
        val said = "EmojiKitchenDatabaseInfo version: %d, current schema version: %d"
        val code = single("Emoji Kitchen's database version") { _, m -> said in m.strings() }.implementation!!.instructions.toList()
        val at = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == said }
        val current = (code.drop(at).first { it is FiveRegisterInstruction } as FiveRegisterInstruction).registerF
        val version = code.take(at).last { it.opcode == Opcode.CONST_4 && (it as OneRegisterInstruction).registerA == current }
        mutableClassDefBy(SERVER_VALUES).methods.single { it.name == "kitchenDatabase" }
            .replaceInstruction(0, "const/4 v0, 0x${(version as NarrowLiteralInstruction).narrowLiteral}")
    }
}

/** The parts of Smart Compose that its flags alone don't cover: PortedFeatures sets those. */
internal val smartComposeEnginePatch = bytecodePatch {
    dependsOn(extensionPatch)

    execute {
        // Gboard switches the engine's side off for each field, app and language it isn't for, over the flag's
        // default. So the default becomes true here: a value from the flag hook would undo what Gboard decided.
        val flag = "enable_inline_suggestions_on_decoder_side"
        val flags = single("Smart Compose flags") { _, m -> m.name == "<clinit>" && flag in m.strings() }
        val ins = flags.implementation!!.instructions.toList()
        // const-string vName, "<flag>"; invoke-static {vName, vDefault}, ...->a(String, Z); move-result-object
        val name = ins.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == flag }
        val create = ins[name + 1].takeIf {
            it.opcode == Opcode.INVOKE_STATIC && ins[name + 2].opcode == Opcode.MOVE_RESULT_OBJECT &&
                ((it as ReferenceInstruction).reference as MethodReference).parameterTypes.map { t -> t.toString() } ==
                listOf("Ljava/lang/String;", "Z")
        } ?: throw PatchException("Smart Compose: flag creation not found")
        val default = (create as FiveRegisterInstruction).registerD
        val current = ins.take(name).last { it is OneRegisterInstruction && it.registerA == default }
        if (current.opcode != Opcode.CONST_4 || (current as NarrowLiteralInstruction).narrowLiteral != 0) {
            throw PatchException("Smart Compose: the flag isn't off by default")
        }
        flags.addInstruction(name + 3, "const/4 v$default, 0x0") // other flags share the register
        flags.addInstruction(name + 1, "const/4 v$default, 0x1")

        // AbstractModelManager looks up a model by the keyboard's language.
        val lookup = single("model lookup") { _, m ->
            "getPackNameForModel" in m.strings() && m.params() == listOf("Ljava/util/Locale;", "Ljava/lang/String;")
        }
        lookup.addInstructions(0, """
            invoke-static/range {p1 .. p1}, $PORTED->modelLanguage(Ljava/util/Locale;)Ljava/util/Locale;
            move-result-object p1
        """)
    }
}

@Suppress("unused")
val otherCurrenciesPatch = bytecodePatch(
    name = "Currencies of your other keyboards",
    description = "Touch & hold the currency key to also get the currencies of your other installed keyboards, like the " +
        "shekel while you type English with Hebrew installed. Each one shows once. Turned on in No-Google settings → Keyboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        mutableClassDefBy(CURRENCIES).methods.single { it.name == "patched" }.replaceInstruction(0, "const/4 v0, 0x1")

        val key = "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;"
        val set = single("key of a key view") { cd, m ->
            cd.type == "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;" &&
                m.params() == listOf(key, "J") && "SoftKeyView.setSoftKeyDef" in m.strings()
        }
        set.addInstructions(0, """
            invoke-static/range {p1 .. p1}, $CURRENCIES->key(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p1
            check-cast p1, $key
        """)
    }
}
