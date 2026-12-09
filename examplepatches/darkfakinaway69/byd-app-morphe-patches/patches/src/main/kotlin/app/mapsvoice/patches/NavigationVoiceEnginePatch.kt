package app.mapsvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// Google Maps Automotive speaks directions with Google's online voice and a text-to-speech engine on the device. For
// the device voice, Maps 26.10 names Google's TTS app (com.google.android.tts) in its TextToSpeech client and, right
// after the engine starts, checks that the engine which answered is that app: any other engine counts as failed and is
// never asked for a prompt. So on a head unit without Google's TTS app, the device voice stays silent.
//
// This patch lets the user pick the engine (the system default or any installed TTS app). It is used with
// fangkampanat's Google Maps Automotive patches, in place of their "Navigation speech":
// - Each const-string "com.google.android.tts" in Maps becomes VoiceEngine.mapsEnginePackage(): Maps' client binds the
//   chosen engine and the start-up check accepts it.
// - Maps' `new TextToSpeech(...)` becomes `new VoiceEngineTts(...)` with the same registers: a subclass that answers
//   Maps' language check with a language the engine has, and counts its prompts.
// - Maps' Settings gets a "Voice engine" row before "About & help" (choose the engine, Test voice, Status), built
//   like Maps' own About row. fangkampanat's patches add their rows at the same place; each bundle finds "About &
//   help" by its title and adds its rows without labels of its own, so either can patch first.
// - The manifest gets, for Android 11+, the query that lets Maps see other TTS engines.
// - Maps' voice choice (online, device or both, from its server settings) becomes "device voice only" while another
//   engine is chosen, so the chosen engine speaks every prompt (VoiceChoice.kt, ported from fangkampanat's
//   "Navigation speech"). That patch changes the same code, so it must be turned off when this one is used.

private const val EXTENSION = "Lapp/mapsvoice/extension/"
private const val VOICE_ENGINE_CLASS = "${EXTENSION}VoiceEngine;"
private const val VOICE_ENGINE_TTS_CLASS = "${EXTENSION}VoiceEngineTts;"
private const val SETTINGS_CLASS = "${EXTENSION}VoiceEngineSettings;"
private const val TEXT_TO_SPEECH = "Landroid/speech/tts/TextToSpeech;"
private const val CONTEXT = "Landroid/content/Context;"
private const val INIT_LISTENER = "Landroid/speech/tts/TextToSpeech\$OnInitListener;"
private const val STRING = "Ljava/lang/String;"
private const val GOOGLE_TTS = "com.google.android.tts"
private const val TTS_SERVICE_ACTION = "android.intent.action.TTS_SERVICE"
private val PACKAGE_NAME = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")
private val logger = Logger.getLogger("app.mapsvoice.patches.NavigationVoiceEnginePatch")

/** The two public TextToSpeech constructors; the hidden five-argument one is left alone. */
private val supportedConstructors = listOf(
    listOf(CONTEXT, INIT_LISTENER),
    listOf(CONTEXT, INIT_LISTENER, STRING),
)

// The same app as fangkampanat/google-maps-automotive-patches, so Morphe Manager offers both sources for it.
internal val COMPATIBILITY_MAPS_AUTOMOTIVE = Compatibility(
    name = "Google Maps Automotive",
    packageName = "com.google.android.apps.maps",
    // Shown next to the app in Morphe Manager, where this source appears under the author's name.
    description = "darkfakinaway69 Automotive: for Google Maps Automotive, the car head unit version of Maps " +
        "(Android Automotive). Not for the phone app.",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x4285F4,
    signatures = setOf(
        "1975b2f17177bc89a5dff31f9e64a6cae281a53dc1d1d59b1d147fe1c82afa00",
        "d22cc500299fb22873a01a010de1c82fbe4d061119b94814dd301dab50cb7678",
    ),
    targets = listOf(AppTarget(version = null, minSdk = 29)),
    formFactor = FormFactor.AUTOMOTIVE,
)

private val voiceEngineOption = stringOption(
    key = "voiceEngine",
    default = "system",
    values = mapOf(
        "System default (or the only installed engine)" to "system",
        "SherpaTTS" to "org.woheller69.ttsengine",
        "RHVoice" to "com.github.olga_yakovleva.rhvoice.android",
        "eSpeak NG" to "com.reecedunn.espeak",
        "Google Speech Services (no change)" to "maps",
    ),
    title = "Voice engine",
    description = "The text-to-speech app that speaks directions: \"system\" for Android's default engine (or the " +
        "first installed one where the head unit sets none), or the package name of any installed TTS app. " +
        "Maps' Settings → Voice engine can change it later.",
    required = true,
) { it != null && (it == "system" || it == "maps" || PACKAGE_NAME.matches(it.trim())) }

@Suppress("unused")
val navigationVoiceEnginePatch = patch(
    name = "Navigation voice engine",
    description = "Speaks directions with the text-to-speech app you pick, such as SherpaTTS, instead of Google's TTS " +
        "app, which Maps otherwise requires. Adds Settings → Voice engine to choose and test it. Replaces " +
        "fangkampanat's \"Navigation speech\": turn that one off.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")
    voiceEngineOption()

    execute {
        val engine = voiceEngineOption.value!!.trim()

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            // Android 11+ shows an app only the packages it declares; Maps declares Google's TTS app only.
            val queries = manifest.elements("queries").firstOrNull() ?: root.appendChild("queries")
            val declared = queries.elements("action").any { it.attribute("android:name") == TTS_SERVICE_ACTION }
            if (!declared) {
                queries.appendChild("intent") {
                    appendChild("action") { setAttribute("android:name", TTS_SERVICE_ACTION) }
                }
            }
        }

        // The option becomes the body of VoiceEngine.patchedEngine(); its validator allows letters, digits, '_' and
        // '.' only, so the literal needs no escaping.
        mutableClassDefBy(VOICE_ENGINE_CLASS).methods.single {
            it.name == "patchedEngine" && it.parameterTypes.isEmpty() && AccessFlags.STATIC.isSet(it.accessFlags)
        }.addInstructions(
            0,
            """
                const-string v0, "$engine"
                return-object v0
            """,
        )

        val (clients, names) = redirectMapsVoice()
        addSettingsRow(SETTINGS_CLASS, "Voice engine")
        val choice = hookVoiceChoice(VOICE_ENGINE_CLASS, listOf(EXTENSION, "Lapp/morphe/extension/"))
        logger.info("Voice choice hooked in $choice")
        logger.info("Navigation voice engine: option $engine; $clients TextToSpeech clients, $names Google TTS names")
    }
}

private fun Instruction.isGoogleTtsName() =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
        getReference<StringReference>()?.string == GOOGLE_TTS

private fun Instruction.isTextToSpeechInit() =
    (opcode == Opcode.INVOKE_DIRECT || opcode == Opcode.INVOKE_DIRECT_RANGE) &&
        getReference<MethodReference>()?.let { it.definingClass == TEXT_TO_SPEECH && it.name == "<init>" } == true

private fun Instruction.registerList(): List<Int>? = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> null
}

private fun mutableMethodOf(classType: String, method: Method): MutableMethod =
    mutableClassDefBy(classType).methods.first {
        it.name == method.name && it.returnType == method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }

/**
 * One pass over Maps' code (outside the extensions of any bundle) for both changes; returns the clients and the names
 * changed.
 * - Each `new-instance vX, TextToSpeech` + `invoke-direct {vX, ...}, TextToSpeech-><init>(...)` becomes the
 *   extension's subclass with the same registers. The new-instance is the last write of vX before the call, as R8
 *   emits it; any other shape fails the patch rather than leave a client unchanged.
 * - Each `const-string vX, "com.google.android.tts"` becomes `invoke-static VoiceEngine.mapsEnginePackage()` +
 *   `move-result-object vX`, from the method's end so earlier indexes stay valid.
 */
private fun redirectMapsVoice(): Pair<Int, Int> {
    val targets = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        // Extension code of this and other bundles (Morphe's are under app/morphe/extension/) is left alone.
        if (classDef.type.startsWith(EXTENSION) || classDef.type.startsWith("Lapp/morphe/extension/")) {
            return@classDefForEach
        }
        classDef.methods.forEach { method ->
            if (method.implementation?.instructions?.any { it.isTextToSpeechInit() || it.isGoogleTtsName() } == true) {
                targets += classDef.type to method
            }
        }
    }

    var clients = 0
    var names = 0
    targets.forEach { (classType, target) ->
        val method = mutableMethodOf(classType, target)
        var code = method.implementation!!.instructions.toList()
        code.indices.filter { code[it].isTextToSpeechInit() }.forEach { index ->
            val instruction = code[index]
            val parameters = instruction.getReference<MethodReference>()!!.parameterTypes.map { it.toString() }
            if (parameters !in supportedConstructors) {
                throw PatchException("Unsupported TextToSpeech constructor $parameters in $target")
            }
            val registers = instruction.registerList()
                ?: throw PatchException("Unexpected TextToSpeech constructor call in $target at $index")
            val self = registers.first()
            val writer = (index - 1 downTo 0).firstOrNull { previous ->
                code[previous].opcode.setsRegister() && (code[previous] as? OneRegisterInstruction)?.registerA == self
            }
            // No writer: a super(...) call in a subclass's constructor, where `this` is a parameter. Left as it is.
            if (writer == null) return@forEach
            val created = code[writer]
            if (created.opcode != Opcode.NEW_INSTANCE || created.getReference<TypeReference>()?.type != TEXT_TO_SPEECH) {
                throw PatchException("TextToSpeech in $target at $index is not made by new-instance (${created.opcode})")
            }
            method.replaceInstruction(writer, "new-instance v$self, $VOICE_ENGINE_TTS_CLASS")
            val constructor = "$VOICE_ENGINE_TTS_CLASS-><init>(${parameters.joinToString("")})V"
            method.replaceInstruction(
                index,
                if (instruction.opcode == Opcode.INVOKE_DIRECT_RANGE) {
                    "invoke-direct/range { v${registers.first()} .. v${registers.last()} }, $constructor"
                } else {
                    "invoke-direct { ${registers.joinToString { "v$it" }} }, $constructor"
                },
            )
            clients++
        }
        code = method.implementation!!.instructions.toList()
        for (index in code.indices.reversed()) {
            if (!code[index].isGoogleTtsName()) continue
            val register = (code[index] as OneRegisterInstruction).registerA
            method.replaceInstruction(index, "invoke-static { }, $VOICE_ENGINE_CLASS->mapsEnginePackage()$STRING")
            method.addInstructions(index + 1, "move-result-object v$register")
            names++
        }
        logger.info("Maps' voice redirected in $target")
    }
    if (clients == 0) throw PatchException("Maps creates no TextToSpeech client")
    if (names == 0) throw PatchException("Maps names no Google TTS app")
    return clients to names
}

// Settings row.

private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val VIEW_GROUP = "Landroid/view/ViewGroup;"

private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val target = (this as? OneRegisterInstruction)?.registerA ?: return false
    return target == register || (opcode.setsWideRegister() && target + 1 == register)
}

private fun Instruction.literal() = (this as? NarrowLiteralInstruction)?.narrowLiteral?.toLong()

/** Maps' "About & help" row in its Settings screen: the pieces a new row is built from. */
private class AboutRow(
    val start: Int,
    val contextRegister: Int,
    val rowInit: MethodReference,
    val veField: FieldReference,
    val itemInit: MethodReference,
    val itemKind: Int,
    val add: MethodReference,
    val addOpcode: Opcode,
    val builderRegister: Int,
)

/**
 * Finds the About row: `const vT, <About title>; Context.getString(vT)`, then `new Row(title, Runnable, VE,
 * subtitle)` with the VE from a static field, `new Item(<kind>, row)`, and `builder.add(item)`.
 */
private fun aboutRow(method: Method, aboutTitle: Long): AboutRow {
    val code = method.implementation!!.instructions.toList()
    fun unexpected(reason: String): Nothing = throw PatchException("Unexpected About & help row in $method: $reason")

    val start = code.indices.firstOrNull { code[it].literal() == aboutTitle } ?: unexpected("no title")
    val getString = code.getOrNull(start + 1) as? FiveRegisterInstruction
    val getStringCall = (getString as? Instruction)?.getReference<MethodReference>()
    if (getString == null || getStringCall?.definingClass != CONTEXT || getStringCall.name != "getString" ||
        getString.registerD != (code[start] as OneRegisterInstruction).registerA
    ) unexpected("title not read with Context.getString")

    val rowIndex = (start until minOf(code.size, start + 30)).firstOrNull { index ->
        val call = code[index].getReference<MethodReference>()
        code[index].opcode == Opcode.INVOKE_DIRECT && call?.name == "<init>" &&
            call.parameterTypes.map { it.toString() }.let {
                it.size == 4 && it[0] == CHAR_SEQUENCE && it[1] == RUNNABLE && it[3] == CHAR_SEQUENCE
            }
    } ?: unexpected("no text row")
    val rowCall = code[rowIndex] as FiveRegisterInstruction
    val rowInit = (rowCall as Instruction).getReference<MethodReference>()!!
    val veWrite = (rowIndex - 1 downTo start).firstOrNull { code[it].writes(rowCall.registerF) } ?: unexpected("VE not set")
    val veField = (code[veWrite] as? ReferenceInstruction)?.reference as? FieldReference
    if (code[veWrite].opcode != Opcode.SGET_OBJECT || veField?.type != rowInit.parameterTypes[2].toString()) {
        unexpected("VE is not a static field")
    }

    val itemIndex = (rowIndex + 1 until minOf(code.size, rowIndex + 6)).firstOrNull { index ->
        val call = code[index].getReference<MethodReference>()
        code[index].opcode == Opcode.INVOKE_DIRECT && call?.name == "<init>" &&
            call.parameterTypes.size == 2 && call.parameterTypes[0].toString() == "I" &&
            (code[index] as FiveRegisterInstruction).registerE == rowCall.registerC
    } ?: unexpected("row not wrapped in a list item")
    val itemCall = code[itemIndex] as FiveRegisterInstruction
    val itemKind = (itemIndex - 1 downTo rowIndex + 1).firstOrNull { code[it].writes(itemCall.registerD) }
        ?.let { code[it].literal()?.toInt() } ?: unexpected("item kind is not a constant")

    val addCall = code.getOrNull(itemIndex + 1) as? FiveRegisterInstruction ?: unexpected("no builder add")
    val add = (addCall as Instruction).getReference<MethodReference>()
    if (addCall.opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE) || add == null ||
        add.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Object;") || add.returnType != "V" ||
        addCall.registerCount != 2 || addCall.registerD != itemCall.registerC
    ) unexpected("item is not added to a builder")

    return AboutRow(
        start, getString.registerC, rowInit, veField!!, (itemCall as Instruction).getReference<MethodReference>()!!,
        itemKind, add, addCall.opcode, addCall.registerC,
    )
}

/**
 * Adds a row to Maps' Settings, just before "About & help": the screen is the one method that loads both the Settings
 * title and About's. The row's title, subtitle and click action come from [settingsClass]'s static
 * getSettingsTitle(Context), getSettingsSummary(Context) and getSettingsAction(Context, View). Used by more than one
 * patch: each row goes in just before About, so they follow each other.
 */
internal fun addSettingsRow(settingsClass: String, name: String) {
    val settingsTitle = resourceId(ResourceType.STRING, "CAR_SETTINGS_TITLE")
    val aboutTitle = resourceId(ResourceType.STRING, "CAR_ABOUT_AND_HELP")
    val screens = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION) || classDef.type.startsWith("Lapp/morphe/extension/")) {
            return@classDefForEach
        }
        classDef.methods.forEach { method ->
            val literals = method.implementation?.instructions?.mapNotNullTo(HashSet()) { it.literal() } ?: return@forEach
            if (settingsTitle in literals && aboutTitle in literals) screens += classDef.type to method
        }
    }
    val (screenClass, screen) = screens.singleOrNull()
        ?: throw PatchException("Expected one Settings screen with its title and About & help, found ${screens.size}")
    val about = aboutRow(screen, aboutTitle)
    val method = mutableMethodOf(screenClass, screen)

    // The Settings container view, a parameter of the screen method, gives the activity. Parameters take the last
    // registers of the frame.
    val viewGroupIndex = screen.parameterTypes.indexOfFirst { it.toString() == VIEW_GROUP }
    val viewGroupRegister = if (viewGroupIndex < 0) null else {
        val sizes = screen.parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
        method.implementation!!.registerCount - sizes.sum() + sizes.take(viewGroupIndex).sum()
    }

    val excluded = listOfNotNull(about.contextRegister, about.builderRegister, viewGroupRegister).toIntArray()
    val needed = 5 + listOf(about.contextRegister, about.builderRegister).count { it >= 16 }
    val free = method.getFreeRegisterProvider(about.start, needed, *excluded)
    val title = free.getFreeRegister4Bit()
    val summary = free.getFreeRegister4Bit()
    val action = free.getFreeRegister4Bit()
    val value = free.getFreeRegister4Bit()
    val row = free.getFreeRegister4Bit()
    val context = if (about.contextRegister < 16) about.contextRegister else free.getFreeRegister4Bit()
    val builder = if (about.builderRegister < 16) about.builderRegister else free.getFreeRegister4Bit()
    val kindConst = if (about.itemKind in -8..7) "const/4" else "const/16"
    val add = if (about.addOpcode == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"

    method.addInstructions(
        about.start,
        buildString {
            if (context != about.contextRegister) appendLine("move-object/from16 v$context, v${about.contextRegister}")
            if (builder != about.builderRegister) appendLine("move-object/from16 v$builder, v${about.builderRegister}")
            appendLine("invoke-static { v$context }, $settingsClass->getSettingsTitle($CONTEXT)$STRING")
            appendLine("move-result-object v$title")
            appendLine("invoke-static { v$context }, $settingsClass->getSettingsSummary($CONTEXT)$STRING")
            appendLine("move-result-object v$summary")
            if (viewGroupRegister == null) appendLine("const/4 v$value, 0x0")
            else appendLine("move-object/from16 v$value, v$viewGroupRegister")
            appendLine(
                "invoke-static { v$context, v$value }, $settingsClass->getSettingsAction(" +
                    "${CONTEXT}Landroid/view/View;)$RUNNABLE",
            )
            appendLine("move-result-object v$action")
            appendLine("sget-object v$value, ${about.veField}")
            appendLine("new-instance v$row, ${about.rowInit.definingClass}")
            appendLine("invoke-direct { v$row, v$title, v$action, v$value, v$summary }, ${about.rowInit}")
            appendLine("new-instance v$title, ${about.itemInit.definingClass}")
            appendLine("$kindConst v$summary, ${about.itemKind}")
            appendLine("invoke-direct { v$title, v$summary, v$row }, ${about.itemInit}")
            appendLine("$add { v$builder, v$title }, ${about.add}")
        }.trimEnd(),
    )
    logger.info("$name row added to Settings $screen before About & help (index ${about.start})")
}
