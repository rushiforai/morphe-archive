package luvztroy.muse

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.string
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableEncodedValue.Companion.toMutable
import app.morphe.patcher.resource.ResourceType
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x
import org.w3c.dom.Element

private const val ORIGINAL = "com.facebook.aura"
private const val DEFAULT_PACKAGE = "com.facebook.aura.mcdebug"
private const val DEFAULT_APP_NAME = "Muse"
private val packageNameOption = stringOption(
    key = "packageName", default = DEFAULT_PACKAGE, title = "Package name",
    description = "Unique app ID, different from com.facebook.aura.",
    required = true,
    validator = { value -> value != null && value != ORIGINAL && value.length <= 160 &&
        Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+").matches(value) }
)
private val appNameOption = stringOption(
    key = "appName", default = DEFAULT_APP_NAME, title = "App name",
    description = "Name shown in the launcher and share menu.",
    required = true,
    validator = { value -> value != null && value.isNotBlank() && value.length <= 80 &&
        value == value.trim() && value.none { it.code < 32 || it.code == 127 } }
)
private val clonePackage get() = packageNameOption.value!!
private val cloneAppName get() = appNameOption.value!!
private const val ANDROID = "http://schemas.android.com/apk/res/android"
private object Assets
private fun asset(path: String) = Assets::class.java.classLoader!!.getResourceAsStream("muse/$path")
    ?: throw PatchException("Missing bundle resource: $path")
private val identityKeys by lazy {
    asset("identity-map.tsv").bufferedReader().useLines { lines ->
        lines.filter { it.isNotBlank() }.map { it.substringBefore('\t') }.toSet()
    }
}
private fun identity(value: String?): String? =
    if (value in identityKeys) clonePackage + value!!.removePrefix(ORIGINAL) else null
private fun Method.id() = name + "(" + parameterTypes.joinToString("") + ")" + returnType
private fun requireInput(metadata: PackageMetadata) {
    if (metadata.packageName != ORIGINAL || !(
        metadata.versionName == "13.0.0.4.159" && metadata.versionCode == "1061801514" ||
        metadata.versionName == "14.0.0.4.149" && metadata.versionCode == "1061901406" ||
        metadata.versionName == "15.0.0.3.156" && metadata.versionCode == "1062001464" ||
        metadata.versionName == "15.0.0.9.156" && metadata.versionCode == "1062001524" ||
        metadata.versionName == "16.0.0.2.159" && metadata.versionCode == "1062101702" ||
        metadata.versionName == "18.0.0.14.161" && metadata.versionCode == "1062301956" ||
        metadata.versionName == "19.0.0.18.147" && metadata.versionCode == "1062401822" ||
        metadata.versionName == "20.0.0.10.143" && metadata.versionCode == "1062501698"
    )) {
        throw PatchException("Requires a supported original Muse APK.")
    }
}
private val museCompatibility = Compatibility(
    packageName = ORIGINAL, name = "Muse", apkFileType = ApkFileType.APK_REQUIRED,
    targets = listOf(
        AppTarget(version = "13.0.0.4.159", versionCode = 1061801514, minSdk = 29),
        AppTarget(version = "14.0.0.4.149", versionCode = 1061901406, minSdk = 29),
        AppTarget(version = "15.0.0.3.156", versionCode = 1062001464, minSdk = 29),
        AppTarget(version = "15.0.0.9.156", versionCode = 1062001524, minSdk = 29),
        AppTarget(version = "16.0.0.2.159", versionCode = 1062101702, minSdk = 29),
        AppTarget(version = "18.0.0.14.161", versionCode = 1062301956, minSdk = 29),
        AppTarget(version = "19.0.0.18.147", versionCode = 1062401822, minSdk = 29),
        AppTarget(version = "20.0.0.10.143", versionCode = 1062501698, minSdk = 29)
    )
)
private val longPressCompatibility20 = Compatibility(
    packageName = ORIGINAL, name = "Muse", apkFileType = ApkFileType.APK_REQUIRED,
    targets = listOf(AppTarget(version = "20.0.0.10.143", versionCode = 1062501698, minSdk = 29))
)

// Per-version behavior differences that fingerprints cannot express. New
// versions fall through to the modern (18/19) behavior, so adding a target
// only needs a requireInput/Compatibility entry unless behavior changes.
private data class Behavior(
    val serviceOnlyTrust: Boolean = false,
    val atomicSetters: Boolean = true,
    val providerContextExtra: Boolean = false,
    val providerSelfExtra: Boolean = false,
    val ownAppExtra: Boolean = false,
    val gateVariant: String = "field",
    val whatsappVariant: String = "modern",
    val jsonGroup: String = "jsonhooks19",
    val expectedFields: Int = 5
)
private fun behaviorFor(versionName: String?) = when (versionName) {
    "13.0.0.4.159" -> Behavior(providerSelfExtra = true, ownAppExtra = true,
        jsonGroup = "jsonhooks", expectedFields = 3)
    "14.0.0.4.149" -> Behavior(providerContextExtra = true,
        gateVariant = "containsFallthrough", whatsappVariant = "legacy",
        jsonGroup = "jsonhooks14", expectedFields = 3)
    "15.0.0.3.156" -> Behavior(atomicSetters = false,
        gateVariant = "containsTarget", whatsappVariant = "legacy",
        jsonGroup = "jsonhooks15", expectedFields = 4)
    "15.0.0.9.156" -> Behavior(atomicSetters = false,
        gateVariant = "containsTarget", whatsappVariant = "legacy",
        jsonGroup = "jsonhooks15_9", expectedFields = 4)
    "16.0.0.2.159" -> Behavior(serviceOnlyTrust = true,
        jsonGroup = "jsonhooks16", expectedFields = 4)
    "18.0.0.14.161" -> Behavior(jsonGroup = "jsonhooks18")
    "20.0.0.10.143" -> Behavior(jsonGroup = "jsonhooks20", expectedFields = 6)
    else -> Behavior()
}

// Fingerprints: stable signatures, strings and framework references only.
// Obfuscated class/method names are never declared.
private object McDebugFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/aura/utils/HatchUtil;",
    name = "isInternalSettingsEnabled",
    returnType = "Z",
    parameters = emptyList()
)
private object ServiceTrustFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    isStatic = true,
    strings = listOf("com.facebook.services", "com.facebook.services.dev")
)
private object TrustCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "I", "I"),
    isStatic = true
)
private object ProviderTrustFingerprint : Fingerprint(
    returnType = "Landroid/content/ContentProviderClient;",
    parameters = listOf("Landroid/content/Context;", "Landroid/net/Uri;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/ContentResolver;",
            name = "acquireUnstableContentProviderClient"
        )
    )
)
private object BroadcastTrustAFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/content/pm/ApplicationInfo;",
        "Landroid/content/pm/ApplicationInfo;",
        "L"
    ),
    isStatic = true,
    custom = { method, classDef -> method.parameterTypes[3].toString() == classDef.type }
)
private object BroadcastTrustBFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/content/pm/ApplicationInfo;",
        "L"
    ),
    isStatic = true,
    custom = { method, classDef -> method.parameterTypes[2].toString() == classDef.type }
)
private object AtomicTrustFingerprint : Fingerprint(
    superclass = "Landroid/content/ContentProvider;",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "L"),
    isStatic = true,
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Ljava/util/concurrent/atomic/AtomicBoolean;" }
    }
)
private object OwnAppCallerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L", "L"),
    isStatic = true,
    custom = { method, classDef -> method.parameterTypes[2].toString() == classDef.type }
)
private object GateFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/Set;",
        "L"
    ),
    filters = listOf(
        anyInstruction(
            string("permission_check"),
            methodCall(
                definingClass = "Landroid/os/BaseBundle;",
                name = "containsKey"
            )
        )
    )
)
private object WhatsAppFingerprint : Fingerprint(
    name = "readWhatsAppAccount",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("com.whatsapp")
)
private object JsonMenuItemFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/aura/settings/internal/mcdebug/AuraMCDebugScreenKt\$OptionsMenu\$1\$1\$1;",
    name = "invoke",
    returnType = "V",
    parameters = listOf("Lcom/facebook/aura/vds/compose/contextmenu/AuraContextMenuItem;")
)
private object JsonMenuFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/aura/settings/internal/mcdebug/AuraMCDebugScreenKt\$OptionsMenu\$1\$2;",
    name = "invoke",
    returnType = "L",
    parameters = listOf("L", "I")
)
private object HeaderButtonFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/aura/header/view/HatchHeaderLeadingButtonKt;",
    name = "HatchHeaderLeadingButton",
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/aura/header/view/HeaderLeadingButton;",
        "Lkotlin/jvm/functions/Function0;",
        "L", "Z", "L", "I", "I"
    )
)
// v20 surface method: 15 params, composer scope is parameter 11.
private object IconSurfaceFingerprint20 : Fingerprint(
    definingClass = "Lcom/facebook/aura/vds/compose/button/AuraElevatedButtonKt;",
    name = "AuraElevatedIconSurface-FPnaZWo",
    returnType = "V",
    parameters = listOf(
        "L", "Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;",
        "L", "Z", "F",
        "Lcom/facebook/aura/vds/compose/icons/AuraIconSize;",
        "L", "L", "Z", "F", "L", "I", "I", "I"
    )
)
private object ApplicationFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/aura/app/AuraApplication;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)
private object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/aura/app/AuraApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList()
)

private object Resolved {
    lateinit var behavior: Behavior
    var mcDebug: Match? = null
    var serviceTrust: Match? = null
    var trustCheck: Match? = null
    var providerTrust: Match? = null
    var broadcastA: Match? = null
    var broadcastB: Match? = null
    var atomicTrust: Match? = null
    var ownAppCaller: Match? = null
    var gate: Match? = null
    var whatsApp: Match? = null
    var trustClassTypes: Set<String> = emptySet()
}

private fun BytecodePatchContext.method(type: String, id: String): MutableMethod =
    mutableClassDefBy(type).methods.singleOrNull { it.id() == id }
        ?: throw PatchException("Expected exactly one $type->$id; unsupported build")
private fun ref(instruction: Any): String? =
    ((instruction as? ReferenceInstruction)?.reference)?.toString()

private val validateMuse = bytecodePatch {
    execute {
        requireInput(packageMetadata)
        val behavior = behaviorFor(packageMetadata.versionName)
        Resolved.behavior = behavior
        Resolved.mcDebug = McDebugFingerprint.matchSingle()
        Resolved.serviceTrust = ServiceTrustFingerprint.matchSingle()
        JsonMenuItemFingerprint.matchSingle()
        JsonMenuFingerprint.matchSingle()
        if (!behavior.serviceOnlyTrust) {
            Resolved.trustCheck = TrustCheckFingerprint.matchSingle()
            Resolved.providerTrust = ProviderTrustFingerprint.matchSingle()
            Resolved.broadcastA = BroadcastTrustAFingerprint.matchSingle()
            Resolved.broadcastB = BroadcastTrustBFingerprint.matchSingle()
            Resolved.atomicTrust = AtomicTrustFingerprint.matchSingle()
            Resolved.ownAppCaller = OwnAppCallerFingerprint.matchSingle()
            Resolved.gate = GateFingerprint.matchSingle()
            Resolved.whatsApp = WhatsAppFingerprint.matchSingle()
            Resolved.trustClassTypes = setOf(
                Resolved.trustCheck!!.originalClassDef.type,
                Resolved.serviceTrust!!.originalClassDef.type,
                Resolved.providerTrust!!.originalClassDef.type,
                Resolved.broadcastA!!.originalClassDef.type,
                Resolved.broadcastB!!.originalClassDef.type,
                Resolved.atomicTrust!!.originalClassDef.type,
                Resolved.ownAppCaller!!.originalClassDef.type,
                Resolved.gate!!.originalClassDef.type
            )
            println(
                "Resolved trust targets: " +
                    Resolved.trustClassTypes.sorted().joinToString(", ")
            )
        }
    }
}

private fun Element.replaceIdentityAttributes() {
    for (i in 0 until attributes.length) {
        val attr = attributes.item(i)
        identity(attr.nodeValue)?.let { attr.nodeValue = it }
    }
}
private val cloneResources = resourcePatch {
    dependsOn(validateMuse)
    execute {
        requireInput(packageMetadata)
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            if (manifest.getAttribute("package") != ORIGINAL) throw PatchException("Input is already renamed")
            val nodes = doc.getElementsByTagName("*")
            for (i in 0 until nodes.length) (nodes.item(i) as Element).replaceIdentityAttributes()
            manifest.setAttribute("package", clonePackage)

            manifest.removeAttributeNS(ANDROID, "requiredSplitTypes")
            manifest.removeAttributeNS(ANDROID, "splitTypes")
            manifest.setAttributeNS(ANDROID, "android:isSplitRequired", "false")
            val app = doc.getElementsByTagName("application").item(0) as Element
            app.setAttributeNS(ANDROID, "android:label", cloneAppName)
            app.removeAttributeNS(ANDROID, "requiredSplitTypes")
            app.removeAttributeNS(ANDROID, "splitTypes")
            app.setAttributeNS(ANDROID, "android:isSplitRequired", "false")
            val metadata = doc.getElementsByTagName("meta-data")
            for (i in metadata.length - 1 downTo 0) {
                val node = metadata.item(i) as Element
                val name = node.getAttributeNS(ANDROID, "name")
                if (name.startsWith("com.android.stamp.") || name.startsWith("com.android.vending.splits") || name == "com.android.vending.derived.apk.id") {
                    node.parentNode.removeChild(node)
                }
            }
        }
        var accountTypes = 0
        decode("res/xml").filter { it.endsWith(".xml") }.forEach { path ->
            document(path).use { doc ->
                val nodes = doc.getElementsByTagName("*")
                for (i in 0 until nodes.length) {
                    val e = nodes.item(i) as Element
                    if (e.getAttributeNS(ANDROID, "accountType") == "$ORIGINAL.accesslibrary") accountTypes++
                    e.replaceIdentityAttributes()
                }
            }
        }
        if (accountTypes != 1) throw PatchException("Expected one account-authenticator, got $accountTypes")
        var labels = 0
        // Share-target label string moved: 0x7f120006 on 19 and earlier,
        // 0x7f120001 on 20 ("Ask Muse" in both; ids shift between builds).
        val labelId = if (packageMetadata.versionName == "20.0.0.10.143") 0x7f120001L else 0x7f120006L
        decode("res/values*/strings.xml").forEach { path ->
            document(path).use { doc ->
                val strings = doc.getElementsByTagName("string")
                for (i in 0 until strings.length) {
                    val e = strings.item(i) as Element
                    if (resourceIds.getOrNull(ResourceType.STRING, e.getAttribute("name")) == labelId) {
                        e.textContent = cloneAppName
                        labels++
                    }
                }
            }
        }
        if (labels == 0) throw PatchException("Share-target label resource 0x${labelId.toString(16)} not found")
        listOf("stamp-cert-sha256", "META-INF/code_transparency_signed.jwt",
            "assets/dexopt/baseline.prof", "assets/dexopt/baseline.profm").forEach { delete(it) }
        println("Updated account type and $labels labels.")
    }
}

val museLocalTrust = buildMuseLocalTrust()

val museClone = bytecodePatch(
    name = "Side-by-side clone",
    description = "Change package and app name; fix standalone install.",
    default = true
) {
    compatibleWith(museCompatibility)
    dependsOn(museLocalTrust)
    packageNameOption()
    appNameOption()
    dependsOn(cloneResources)
    execute {
        var strings = 0
        var fields = 0
        classDefForEach { cls ->
            if (cls.type !in Resolved.trustClassTypes) {
                cls.fields.forEach { field ->
                    val value = (field.initialValue as? StringEncodedValue)?.value
                    identity(value)?.let { replacement ->
                        mutableClassDefBy(cls.type).fields.single { it.name == field.name && it.type == field.type }
                            .setInitialValue(ImmutableStringEncodedValue(replacement).toMutable())
                        fields++
                    }
                }
                cls.methods.forEach { m ->
                    m.implementation?.instructions?.forEachIndexed { index, instruction ->
                        val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                        identity(value)?.let { replacement ->
                            val reg = (instruction as OneRegisterInstruction).registerA
                            val newRef = ImmutableStringReference(replacement)
                            val newInstruction = if (instruction.opcode == Opcode.CONST_STRING_JUMBO)
                                BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, reg, newRef)
                            else BuilderInstruction21c(Opcode.CONST_STRING, reg, newRef)
                            method(cls.type, m.id()).implementation!!.replaceInstruction(index, newInstruction)
                            strings++
                        }
                    }
                }
            }
        }
        val expectedFields = Resolved.behavior.expectedFields
        if (fields != expectedFields || strings == 0) throw PatchException("Unexpected identity occurrences: $strings strings, $fields fields")
        println("Changed $strings identity strings and $fields fields.")
    }
}

private fun BytecodePatchContext.replaceBodies(group: String, allowNewMethods: Set<String> = emptySet()) {
    val replacements = asset("$group.dex").buffered().use {
        DexBackedDexFile.fromInputStream(Opcodes.forApi(33), it)
    }
    replacements.classes.forEach { c ->
        val target = mutableClassDefBy(c.type)
        c.methods.forEach { replacement ->
            val old = target.methods.singleOrNull { it.id() == replacement.id() }
            if (old == null) {
                if ("${c.type}->${replacement.id()}" !in allowNewMethods) {
                    throw PatchException("Expected existing method: ${c.type}->${replacement.id()}; unsupported build")
                }
                target.methods.add(replacement.toMutable())
            } else {
                val patched = ImmutableMethod(old.definingClass, old.name, old.parameters, old.returnType,
                    old.accessFlags, old.annotations, old.hiddenApiRestrictions, replacement.implementation).toMutable()
                target.methods.remove(old)
                target.methods.add(patched)
            }
        }
    }
}

// Transplant a framework-only template body onto a fingerprinted method.
private fun BytecodePatchContext.transplantBody(match: Match, templateName: String) {
    val templates = asset("templates.dex").buffered().use {
        DexBackedDexFile.fromInputStream(Opcodes.forApi(33), it)
    }
    val template = templates.classes.flatMap { it.methods }
        .singleOrNull { it.name == templateName }
        ?: throw PatchException("Missing template body: $templateName")
    val target = mutableClassDefBy(match.originalClassDef.type)
    val old = target.methods.singleOrNull { it.id() == match.originalMethod.id() }
        ?: throw PatchException("Missing method: ${match.originalClassDef.type}->${match.originalMethod.id()}")
    val patched = ImmutableMethod(old.definingClass, old.name, old.parameters, old.returnType,
        old.accessFlags, old.annotations, old.hiddenApiRestrictions, template.implementation).toMutable()
    target.methods.remove(old)
    target.methods.add(patched)
}

private fun BytecodePatchContext.classMethod(match: Match, predicate: (Method) -> Boolean): MutableMethod {
    val type = match.originalClassDef.type
    val candidates = mutableClassDefBy(type).methods.filter(predicate)
    return candidates.singleOrNull()
        ?: throw PatchException("Expected exactly one method in $type, got ${candidates.size}")
}

private fun BytecodePatchContext.wireMuse16JsonActions() {
    val screen = method("Lcom/facebook/aura/settings/HatchSettingsScreenKt\$InternalSettingsSection\$1\$1\$1\$1;",
        "invoke(LX/0pL;LX/4KG;I)V")
    val implementation = screen.implementation ?: throw PatchException("Missing Internal Settings callback")
    val callbackLoad = implementation.instructions.indices.single {
        ref(implementation.instructions[it]) == "Lcom/facebook/aura/settings/HatchSettingsScreenKt\$InternalSettingsSection\$1\$1\$1\$1;->\$onInternalSettingsClick:Lkotlin/jvm/functions/Function0;"
    }
    val callbackPass = implementation.instructions.indices.single { index ->
        index > callbackLoad && implementation.instructions[index].opcode == Opcode.MOVE_OBJECT_FROM16 &&
            (implementation.instructions[index] as? TwoRegisterInstruction)?.let { it.registerA == 34 && it.registerB == 0 } == true
    }
    implementation.replaceInstruction(callbackPass, BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, 34, 47))
    val activityGetter = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
        "LX/005;", "A0I", listOf("LX/4KG;"), "Landroidx/activity/ComponentActivity;")
    val actionType = "Lcom/facebook/aura/settings/internal/mcdebug/AuraMCDebugJsonBridge\$SettingsAction;"
    val constructor = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(actionType, "<init>",
        listOf("Landroid/content/Context;", "Lkotlin/jvm/functions/Function0;"), "V")
    val injected = listOf(
        com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, 49, 0),
        com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 1, 0, 0, 0, 0, activityGetter),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 48),
        BuilderInstruction21c(Opcode.NEW_INSTANCE, 47,
            com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference(actionType)),
        com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, 47, 3, constructor)
    )
    injected.forEachIndexed { offset, instruction -> implementation.addInstruction(callbackLoad + 1 + offset, instruction) }
}

val museMcDebug = bytecodePatch(
    name = "Enable MC Debug",
    description = "Enable internal settings.",
    default = true
) {
    compatibleWith(museCompatibility)
    dependsOn(museClone)
    execute { Resolved.mcDebug!!.method.returnEarly(true) }
}

val museCrashClipboard = bytecodePatch(
    name = "Copy crash log",
    description = "Copies the crash log to the clipboard when the app crashes.",
    default = true
) {
    compatibleWith(museCompatibility)
    extendWith("muse/crashclipboard.dex")
    execute {
        requireInput(packageMetadata)
        val installRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Lluvztroy/muse/crash/CrashClipboard;", "install",
            listOf("Landroid/content/Context;"), "V")
        val attach = ApplicationFingerprint.matchOrNull()
        if (attach != null) {
            val target = method(attach.originalClassDef.type, attach.originalMethod.id())
            val contextRegister = target.implementation!!.registerCount - 1
            target.implementation!!.addInstruction(0,
                com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc(
                    Opcode.INVOKE_STATIC_RANGE, contextRegister, 1, installRef))
            println("Crash clipboard installed in AuraApplication.attachBaseContext.")
        } else {
            val onCreate = ApplicationOnCreateFingerprint.matchSingle()
            val target = method(onCreate.originalClassDef.type, onCreate.originalMethod.id())
            val thisRegister = target.implementation!!.registerCount - 1
            target.implementation!!.addInstruction(0,
                com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc(
                    Opcode.INVOKE_STATIC_RANGE, thisRegister, 1, installRef))
            println("Crash clipboard installed in AuraApplication.onCreate.")
        }
    }
}

private fun BytecodePatchContext.applyLongPress() {
    val header = HeaderButtonFingerprint.matchSingle()
    val headerMethod = method(header.originalClassDef.type, header.originalMethod.id())
    val headerImpl = headerMethod.implementation!!
    val iconButtonCall = headerImpl.instructions.indices.singleOrNull { index ->
        ref(headerImpl.instructions[index])?.startsWith(
            "Lcom/facebook/aura/vds/compose/button/AuraElevatedButtonKt;->AuraElevatedIconButton-"
        ) == true
    } ?: throw PatchException("Side Panel icon-button call changed; unsupported build")
    val callRegisters = headerImpl.instructions[iconButtonCall].registersUsed
    // AuraElevatedIconButton(icon, description, onClick, modifier, ..., scope, ...)
    val onClickRegister = callRegisters[2]
    val scopeParamRegister = headerImpl.registerCount - 3
    val scopeRegister = headerImpl.instructions.indices.firstNotNullOfOrNull { index ->
        val instruction = headerImpl.instructions[index]
        if (instruction.opcode == Opcode.MOVE_OBJECT_FROM16 &&
            (instruction as? TwoRegisterInstruction)?.registerB == scopeParamRegister
        ) (instruction as TwoRegisterInstruction).registerA else null
    } ?: throw PatchException("Composer scope register not found")
    val scopeType = header.originalMethod.parameterTypes[4].toString()
    val buttonParamRegister = headerImpl.registerCount -
        header.originalMethod.parameterTypes.size
    val buttonRegister = headerImpl.instructions.indices.firstNotNullOfOrNull { index ->
        val instruction = headerImpl.instructions[index]
        if (instruction.opcode == Opcode.MOVE_OBJECT_FROM16 &&
            (instruction as? TwoRegisterInstruction)?.registerB == buttonParamRegister
        ) (instruction as TwoRegisterInstruction).registerA else null
    } ?: throw PatchException("Side Panel button register not found")
    val maybeWrapRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
        "Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;", "maybeWrap",
        listOf("Lcom/facebook/aura/header/view/HeaderLeadingButton;",
            "Lkotlin/jvm/functions/Function0;", scopeType),
        "Lkotlin/jvm/functions/Function0;")
    headerImpl.addInstruction(iconButtonCall,
        com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c(
            Opcode.INVOKE_STATIC, 3, buttonRegister, onClickRegister, scopeRegister, 0, 0, maybeWrapRef))
    headerImpl.addInstruction(iconButtonCall + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, onClickRegister))

    val surface = IconSurfaceFingerprint20.matchSingle()
    val surfaceMethod = method(surface.originalClassDef.type, surface.originalMethod.id())
    val surfaceImpl = surfaceMethod.implementation!!
    val surfaceCall = surfaceImpl.instructions.indices.singleOrNull { index ->
        ref(surfaceImpl.instructions[index])?.startsWith(
            "Lcom/facebook/aura/vds/compose/surface/AuraElevatedSurfaceKt;->auraElevatedSurface("
        ) == true
    } ?: throw PatchException("Elevated icon surface call changed; unsupported build")
    val surfaceRegisters = surfaceImpl.instructions[surfaceCall].registersUsed
    // auraElevatedSurface(modifier, colors, shape, interaction, onClick)
    val modifierRegister = surfaceRegisters[0]
    val surfaceOnClickRegister = surfaceRegisters[4]
    val modifierType = surface.originalMethod.parameterTypes[3].toString()
    // Composer scope is parameter 11 (a Float param precedes it).
    val surfaceScopeType = surface.originalMethod.parameterTypes[11].toString()
    val surfaceScopeRegister = surfaceImpl.instructions.indices.firstNotNullOfOrNull { index ->
        val instruction = surfaceImpl.instructions[index]
        if (instruction.opcode == Opcode.INVOKE_INTERFACE &&
            ref(instruction)?.startsWith("$surfaceScopeType->") == true
        ) instruction.registersUsed.firstOrNull() else null
    } ?: throw PatchException("Composer scope register not found")
    surfaceMethod.addInstructions(surfaceCall, """
        invoke-static {v$modifierRegister, v$surfaceOnClickRegister, v$surfaceScopeRegister}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->maybeAttachLongPress($modifierType${"Lkotlin/jvm/functions/Function0;"}$surfaceScopeType)$modifierType
        move-result-object v$modifierRegister
        invoke-static {v$surfaceOnClickRegister, v$surfaceOnClickRegister}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->maybeKeepDefaultTap(Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)Lkotlin/jvm/functions/Function0;
        move-result-object v$surfaceOnClickRegister
    """.trimIndent())
    println("Debug long-press added to the Side Panel menu; tap behavior remains delegated to the original callback.")
}

val museDebugLongPress20 = bytecodePatch(
    name = "Debug settings long-press",
    description = "Open Internal Settings by long-pressing the top-left menu button.",
    default = true
) {
    compatibleWith(longPressCompatibility20)
    dependsOn(museMcDebug)
    extendWith("muse/longpress20.dex")
    execute { applyLongPress() }
}

val museJsonFlags = bytecodePatch(
    name = "Import/export Mobile Config overrides",
    description = "Copy the app's mc_overrides.json file in and out.",
    default = true
) {
    compatibleWith(museCompatibility)
    dependsOn(museMcDebug)
    extendWith("muse/jsonbridge.dex")
    execute {
        // OptionsMenu bodies differ structurally between versions, not only
        // by obfuscated names, so the per-version smali groups stay. The
        // fingerprint check above replaces the old opcode-hash guard.
        replaceBodies(Resolved.behavior.jsonGroup,
            setOf("Lcom/facebook/aura/main/AuraMainActivity;->onActivityResult(IILandroid/content/Intent;)V"))
        if (packageMetadata.versionName == "16.0.0.2.159") wireMuse16JsonActions()
    }
}

private fun buildMuseLocalTrust() = bytecodePatch(
    name = "Local trust",
    description = "Relax local caller checks. Reduces caller protection.",
    default = true
) {
    compatibleWith(museCompatibility)
    dependsOn(validateMuse)
    execute {
        val behavior = Resolved.behavior
        transplantBody(Resolved.serviceTrust!!, "serviceTrust")
        if (!behavior.serviceOnlyTrust) {
            val trustCheck = Resolved.trustCheck!!
            classMethod(trustCheck) {
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
                    it.returnType == "Z"
            }.returnEarly(false)
            trustCheck.method.returnEarly(true)
            val trustStringCheck = classMethod(trustCheck) {
                it.parameterTypes.map { p -> p.toString() } ==
                    listOf("Landroid/content/Context;", "Ljava/lang/String;") && it.returnType == "Z"
            }
            trustStringCheck.returnEarly(true)

            val provider = Resolved.providerTrust!!
            transplantBody(provider, "providerTrust")
            classMethod(provider) {
                it.parameterTypes.size == 2 && it.parameterTypes[1].toString() == "Z" &&
                    it.returnType == "Z"
            }.returnEarly(true)
            if (behavior.providerSelfExtra) {
                classMethod(provider) {
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Landroid/content/Context;", provider.originalClassDef.type, "I"
                    ) && it.returnType == "Z"
                }.returnEarly(true)
            }
            if (behavior.providerContextExtra) {
                classMethod(provider) {
                    it.parameterTypes.map { p -> p.toString() } ==
                        listOf("Landroid/content/Context;") && it.returnType == "Z"
                }.returnEarly(true)
            }

            listOf(Resolved.broadcastA!!, Resolved.broadcastB!!).forEach { broadcast ->
                broadcast.method.returnEarly(true)
                classMethod(broadcast) {
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Landroid/content/BroadcastReceiver;",
                        "Landroid/content/Context;",
                        "Landroid/content/Intent;"
                    ) && it.returnType == "Landroid/content/Intent;"
                }.addInstructions(0, "return-object p3")
            }

            val atomic = Resolved.atomicTrust!!
            atomic.method.returnEarly(true)
            if (behavior.atomicSetters) {
                val atomicClass = mutableClassDefBy(atomic.originalClassDef.type)
                val field = atomicClass.fields.single {
                    it.type == "Ljava/util/concurrent/atomic/AtomicBoolean;"
                }
                atomicClass.methods.filter {
                    it.parameterTypes.isEmpty() && it.returnType == "V" &&
                        it.accessFlags and 0x2 != 0
                }.forEach { setter ->
                    setter.addInstructions(0, """
                        iget-object v0, p0, ${atomic.originalClassDef.type}->${field.name}:Ljava/util/concurrent/atomic/AtomicBoolean;
                        const/4 v1, 0x1
                        invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V
                        return-void
                    """.trimIndent())
                }
            }

            val ownApp = Resolved.ownAppCaller!!
            ownApp.method.returnEarly()
            if (behavior.ownAppExtra) {
                classMethod(ownApp) {
                    it.parameterTypes.map { p -> p.toString() } == listOf(
                        "Landroid/content/Context;",
                        "Landroid/content/Intent;",
                        ownApp.originalClassDef.type
                    ) && it.returnType == "V"
                }.returnEarly()
            }

            applyGateSurgery(behavior)
            applyOwnPackageSurgery(trustCheck, trustStringCheck)
            applyWhatsAppSurgery(behavior)
        }
        println("Local trust applied; server checks unchanged.")
    }
}

private fun BytecodePatchContext.applyGateSurgery(behavior: Behavior) {
    val gate = Resolved.gate!!.method
    val impl = gate.implementation!!
    if (behavior.gateVariant == "field") {
        val fieldRead = impl.instructions.indices.singleOrNull { index ->
            val instruction = impl.instructions[index]
            (instruction.opcode == Opcode.IGET_OBJECT || instruction.opcode == Opcode.SGET_OBJECT) &&
                ref(instruction)?.endsWith(":Ljava/lang/String;") == true &&
                impl.instructions.getOrNull(index + 1)?.opcode == Opcode.IF_EQZ
        } ?: throw PatchException("Gate precheck field read changed; unsupported build")
        val branch = impl.instructions[fieldRead + 1] as? BuilderInstruction21t
            ?: throw PatchException("Gate precheck branch changed")
        impl.replaceInstruction(fieldRead + 1, BuilderInstruction30t(Opcode.GOTO_32, branch.target))
    } else {
        val containsKey = impl.instructions.indices.single {
            ref(impl.instructions[it]) == "Landroid/os/BaseBundle;->containsKey(Ljava/lang/String;)Z"
        }
        val gateIndex = containsKey + 3
        val branch = impl.instructions[gateIndex] as? BuilderInstruction22t
            ?: throw PatchException("Gate permission preflight branch changed")
        if (branch.opcode != Opcode.IF_NE) throw PatchException("Gate permission branch is not IF_NE")
        val target = if (behavior.gateVariant == "containsFallthrough")
            impl.newLabelForIndex(gateIndex + 1) else branch.target
        impl.replaceInstruction(gateIndex, BuilderInstruction30t(Opcode.GOTO_32, target))
    }
}

private fun BytecodePatchContext.applyOwnPackageSurgery(trustCheck: Match, trustStringCheck: MutableMethod) {
    val trustRef = "${trustCheck.originalClassDef.type}->${trustStringCheck.name}" +
        "(Landroid/content/Context;Ljava/lang/String;)Z"
    data class Candidate(val type: String, val method: MutableMethod, val callIndex: Int)
    val candidates = mutableListOf<Candidate>()
    classDefForEach { cls ->
        if (cls.type == trustCheck.originalClassDef.type) return@classDefForEach
        cls.methods.forEach { m ->
            val impl = m.implementation ?: return@forEach
            val instructions = impl.instructions.toList()
            val calls = instructions.indices.filter { ref(instructions[it]) == trustRef }
            if (calls.size == 1) {
                candidates += Candidate(cls.type, method(cls.type, m.id()), calls.single())
            }
        }
    }
    val candidate = candidates.singleOrNull { it.method.implementation!!.instructions.count() > 200 }
        ?: candidates.singleOrNull { it.method.returnType == "Landroid/content/Intent;" }
        ?: throw PatchException(
            "Own-package trust call site not unique: " +
                candidates.joinToString { "${it.type}->${it.method.id()}" }
        )
    val impl = candidate.method.implementation!!
    val registers = impl.instructions[candidate.callIndex].registersUsed
    val contextRegister = registers[0]
    val packageRegister = registers[1]
    candidate.method.addInstructions(candidate.callIndex + 1, """
        invoke-virtual {v$contextRegister}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
        move-result-object v$contextRegister
        invoke-virtual {v$contextRegister, v$packageRegister}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    """.trimIndent())
    impl.removeInstruction(candidate.callIndex)
}

private fun BytecodePatchContext.applyWhatsAppSurgery(behavior: Behavior) {
    val wa = Resolved.whatsApp!!.method
    val impl = wa.implementation!!
    val owner = impl.instructions.indices.single {
        ref(impl.instructions[it]) == "Landroid/content/pm/PackageItemInfo;->packageName:Ljava/lang/String;"
    }
    val query = impl.instructions.indices.single {
        ref(impl.instructions[it]) == "Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;"
    }
    if (query <= owner) throw PatchException("WhatsApp query moved before provider check")
    if (behavior.whatsappVariant == "legacy") {
        val equalsCall = impl.instructions.indices.firstOrNull {
            it > owner && ref(impl.instructions[it]) == "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"
        } ?: throw PatchException("WhatsApp provider package comparison changed")
        val branchIndex = equalsCall + 2
        val branch = impl.instructions[branchIndex] as? BuilderInstruction21t
            ?: throw PatchException("WhatsApp provider check branch changed")
        if (branch.opcode != Opcode.IF_EQZ) throw PatchException("WhatsApp provider check is not IF_EQZ")
        impl.replaceInstruction(branchIndex, BuilderInstruction30t(Opcode.GOTO_32, impl.newLabelForIndex(query)))
    } else {
        impl.replaceInstruction(owner, BuilderInstruction30t(Opcode.GOTO_32, impl.newLabelForIndex(query)))
    }
}
