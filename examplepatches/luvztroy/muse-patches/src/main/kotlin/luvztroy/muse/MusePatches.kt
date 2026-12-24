package luvztroy.muse

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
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
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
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
    if (metadata.packageName != ORIGINAL ||
        metadata.versionName != "21.0.0.28.138" ||
        metadata.versionCode != "1062601821") {
        throw PatchException("Requires Muse 21.0.0.28.138 (1062601821).")
    }
}
private val museCompatibility = Compatibility(
    packageName = ORIGINAL, name = "Muse", apkFileType = ApkFileType.APK_REQUIRED,
    targets = listOf(
        AppTarget(version = "21.0.0.28.138", versionCode = 1062601821, minSdk = 29)
    )
)

// Fingerprints: stable signatures, strings and framework references only.
// Obfuscated class/method names are never declared.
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
// Muse 21 is heavily obfuscated: internal names are gone, so these
// fingerprints are structural (field sets, strings, signatures) except
// where a version-pinned long-press target has no stable surface.
private object McDebugFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, classDef ->
        val refs = method.implementation?.instructions?.mapNotNull { ref(it) } ?: emptyList()
        classDef.fields.count { it.type.startsWith("LX/") } > 50 &&
            refs.size == 4 &&
            refs[0].endsWith("->A00:LX/D70;") &&
            refs[2].startsWith("${classDef.type}->") &&
            refs[3].contains("(Ljava/lang/Object;LX/AnR;)Z")
    }
)
private object OwnAppCallerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L", "L"),
    isStatic = true,
    strings = listOf("Missing required Caller Domains "),
    custom = { method, classDef -> method.parameterTypes[2].toString() == classDef.type }
)
private object WhatsAppFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    strings = listOf(
        "content://com.whatsapp.accesslibraryprovider.credentials.FamilyAppsCredentialsProvider"
    )
)
private object JsonMenuFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    custom = { _, classDef ->
        classDef.fields.map { it.name to it.type }.toSet() == setOf(
            "\$clearOverridesMenuItem" to "Ljava/lang/String;",
            "\$forceEmergencyPushMenuItem" to "Ljava/lang/String;",
            "\$forceRefreshMenuItem" to "Ljava/lang/String;",
            "\$onOpenOverlayConfigs" to "Lkotlin/jvm/functions/Function0;",
            "\$overlayConfigsMenuItem" to "Ljava/lang/String;"
        )
    }
)
private object JsonMenuItemFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { _, classDef ->
        classDef.fields.map { it.name to it.type }.toSet() ==
            setOf("\$t" to "I") +
            (0..5).map { "A0$it" to "Ljava/lang/Object;" }.toSet() +
            (6..8).map { "A0$it" to "Ljava/lang/String;" }.toSet()
    }
)
private object HeaderButtonFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L", "Lkotlin/jvm/functions/Function0;", "I", "I", "Z"),
    custom = { method, _ ->
        val refs = method.implementation?.instructions?.mapNotNull { ref(it) } ?: emptyList()
        refs.any { it == "LX/15d;->A03:LX/15d;" } &&
            refs.any { it.startsWith("LX/0T6;->A03(LX/3FT;LX/3du;LX/3du;") }
    }
)
private object IconSurfaceFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "L", "L", "L", "L", "L", "L", "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;", "F", "F", "I", "I", "I", "Z", "Z"
    ),
    custom = { method, classDef ->
        classDef.type == "LX/0T6;" &&
            method.implementation?.instructions?.any {
                ref(it)?.startsWith("LX/2So;->A01(LX/36X;LX/3b3;LX/3du;LX/3aQ;") == true
            } == true
    }
)
private object ApplicationFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/aura/app/AuraApplication;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)
private object Resolved {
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
    var jsonMenu: Match? = null
    var jsonMenuItem: Match? = null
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
        Resolved.mcDebug = McDebugFingerprint.matchSingle()
        Resolved.serviceTrust = ServiceTrustFingerprint.matchSingle()
        Resolved.jsonMenuItem = JsonMenuItemFingerprint.matchSingle()
        Resolved.jsonMenu = JsonMenuFingerprint.matchSingle()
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
        // Share-target label string ("Ask Muse") id on Muse 21.
        val labelId = 0x7f120001L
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
        if (fields != 0 || strings == 0) throw PatchException("Unexpected identity occurrences: $strings strings, $fields fields")
        println("Changed $strings identity strings and $fields fields.")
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
        val attach = ApplicationFingerprint.matchSingle()
        val target = method(attach.originalClassDef.type, attach.originalMethod.id())
        val contextRegister = target.implementation!!.registerCount - 1
        target.implementation!!.addInstruction(0,
            com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc(
                Opcode.INVOKE_STATIC_RANGE, contextRegister, 1, installRef))
        println("Crash clipboard installed in AuraApplication.attachBaseContext.")
    }
}

private fun BytecodePatchContext.applyLongPress() {
    // Muse 21 header: forwards onClick to the icon surface (below).
    // forwards onClick (v18) to the icon surface LX/0T6.A03 at one call site.
    val header = HeaderButtonFingerprint.matchSingle()
    val headerMethod = method(header.originalClassDef.type, header.originalMethod.id())
    val headerImpl = headerMethod.implementation!!
    val surfaceCall = headerImpl.instructions.indices.singleOrNull { index ->
        ref(headerImpl.instructions[index])?.startsWith("LX/0T6;->A03(LX/3FT;LX/3du;LX/3du;") == true
    } ?: throw PatchException("Side Panel icon surface call changed; unsupported build")
    val callRegisters = headerImpl.instructions[surfaceCall].registersUsed
    if (callRegisters.size != 16) throw PatchException("Side Panel icon surface registers changed")
    val composerRegister = callRegisters[0]
    val onClickRegister = callRegisters[7]
    // Enum register: the move-object/from16 feeding parameter 2 (v24 in the
    // stock build), found via the SidePanel comparison operand instead.
    val sidePanelRead = headerImpl.instructions.indices.singleOrNull { index ->
        ref(headerImpl.instructions[index]) == "LX/15d;->A03:LX/15d;"
    } ?: throw PatchException("Side Panel enum read changed; unsupported build")
    val compare = headerImpl.instructions.getOrNull(sidePanelRead + 1) as? TwoRegisterInstruction
        ?: throw PatchException("Side Panel enum comparison changed")
    val enumRegister = compare.registerA
    // onClick is moved into a high register for the range call; wrap from
    // its source register instead, since invoke-static only takes v0-v15.
    val onClickMove = headerImpl.instructions.getOrNull(surfaceCall - 1)
        as? TwoRegisterInstruction
        ?: throw PatchException("Side Panel onClick move changed")
    if (onClickMove.registerA != onClickRegister) throw PatchException(
        "Side Panel onClick move target changed")
    val onClickSource = onClickMove.registerB
    headerMethod.addInstructions(surfaceCall, """
        invoke-static {v$enumRegister, v$onClickSource, v$composerRegister}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->maybeWrap(LX/15d;Lkotlin/jvm/functions/Function0;LX/3FT;)Lkotlin/jvm/functions/Function0;
        move-result-object v$onClickRegister
    """.trimIndent())

    // Icon surface LX/0T6.A02 builds its clickable modifier with
    // LX/2So.A01(indication, role, modifier, interaction, label, onClick,
    // enabled). Swap that one call for maybeCombinedClickable, which
    // upgrades to combinedClickable only for the Side Panel callback.
    val surface = IconSurfaceFingerprint.matchSingle()
    val surfaceMethod = method(surface.originalClassDef.type, surface.originalMethod.id())
    val surfaceImpl = surfaceMethod.implementation!!
    val clickableCall = surfaceImpl.instructions.indices.singleOrNull { index ->
        ref(surfaceImpl.instructions[index])?.startsWith(
            "LX/2So;->A01(LX/36X;LX/3b3;LX/3du;LX/3aQ;"
        ) == true
    } ?: throw PatchException("Elevated icon clickable call changed; unsupported build")
    val clickableRegisters = surfaceImpl.instructions[clickableCall].registersUsed
    if (clickableRegisters.size != 7) throw PatchException("Elevated icon clickable registers changed")
    val resultRegister = (surfaceImpl.instructions.getOrNull(clickableCall + 1)
        as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("Elevated icon clickable result changed")
    val first = clickableRegisters.first()
    val last = clickableRegisters.last()
    surfaceMethod.replaceInstructions(clickableCall, """
        invoke-static/range {v$first .. v$last}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->maybeCombinedClickable(LX/36X;LX/3b3;LX/3du;LX/3aQ;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Z)LX/3du;
        move-result-object v$resultRegister
    """.trimIndent())
    println("Debug long-press added to the Side Panel menu; tap behavior remains delegated to the original callback.")
}

val museDebugLongPress = bytecodePatch(
    name = "Debug settings long-press",
    description = "Open Internal Settings by long-pressing the top-left menu button.",
    default = true
) {
    compatibleWith(museCompatibility)
    dependsOn(museMcDebug)
    extendWith("muse/longpress.dex")
    execute { applyLongPress() }
}

// Muse 21 OptionsMenu: the menu builder and click handler are merged
// lambdas (LX/0Hd / LX/1H4 in the stock build), so instead of replacing
// whole bodies, hook the item array and the item id read and delegate to
// JsonMenuHelper (jsonhelper group). Item ids 4/5: export/import.
private fun BytecodePatchContext.applyJson() {
    // FragmentActivity.onActivityResult is final on Muse 21, so hook
    // the inherited method itself: Android dispatches the picker result
    // here, the bridge ignores every request code except its own
    // export/import codes, and the original body still runs after it.
    method("Landroidx/fragment/app/FragmentActivity;",
        "onActivityResult(IILandroid/content/Intent;)V").addInstructions(0, """
        invoke-static {p0, p1, p2, p3}, Lcom/facebook/aura/settings/internal/mcdebug/AuraMCDebugJsonBridge;->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)V
    """.trimIndent())
    val helper = "Lcom/facebook/aura/settings/internal/mcdebug/JsonMenuHelper;"
    val builder = Resolved.jsonMenu!!
    val builderMethod = method(builder.originalClassDef.type, builder.originalMethod.id())
    val builderImpl = builderMethod.implementation!!
    val arraySites = builderImpl.instructions.indices.filter { index ->
        builderImpl.instructions[index].opcode == Opcode.FILLED_NEW_ARRAY &&
            ref(builderImpl.instructions[index]) == "[LX/0Ql;"
    }
    if (arraySites.size != 2) throw PatchException(
        "Expected two menu item arrays, got ${arraySites.size}; unsupported build")
    val addItemsRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
        helper, "addItems", listOf("[LX/0Ql;"), "[LX/0Ql;")
    // Higher index first so the lower site stays valid.
    for (site in arraySites.sortedDescending()) {
        val resultRegister = (builderImpl.instructions.getOrNull(site + 1)
            as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Menu item array result changed")
        builderImpl.addInstruction(site + 2,
            com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c(
                Opcode.INVOKE_STATIC, 1, resultRegister, 0, 0, 0, 0, addItemsRef))
        builderImpl.addInstruction(site + 3, BuilderInstruction11x(
            Opcode.MOVE_RESULT_OBJECT, resultRegister))
    }

    val click = Resolved.jsonMenuItem!!
    val clickMethod = method(click.originalClassDef.type, click.originalMethod.id())
    val clickImpl = clickMethod.implementation!!
    val idReads = clickImpl.instructions.indices.filter {
        ref(clickImpl.instructions[it]) == "LX/0Ql;->A01:I"
    }
    if (idReads.size != 1) throw PatchException(
        "Expected one menu item id read, got ${idReads.size}; unsupported build")
    val idRead = idReads.single()
    val idRegister = (clickImpl.instructions[idRead] as OneRegisterInstruction).registerA
    // v0 is dead here: it held the null-check constant and every later
    // branch overwrites it before reading.
    val contextField = com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
        click.originalClassDef.type, "A00", "Ljava/lang/Object;")
    val handleRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
        helper, "handleClick", listOf("I", "Ljava/lang/Object;"), "Ljava/lang/Object;")
    val unitField = com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
        "Lkotlin/Unit;", "INSTANCE", "Lkotlin/Unit;")
    // invoke(Object)Object: regs=15, ins=2, so p0/this is v13 and the
    // menu item parameter p1 is v14. Reading A00 (the Context capture)
    // from v14 was the bundle 1.3.5 VerifyError.
    val thisRegister = clickImpl.registerCount - 2
    val insert = idRead + 1
    val done = clickImpl.newLabelForIndex(insert)
    clickImpl.addInstruction(insert, BuilderInstruction22c(
        Opcode.IGET_OBJECT, 0, thisRegister, contextField))
    clickImpl.addInstruction(insert + 1,
        com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c(
            Opcode.INVOKE_STATIC, 2, idRegister, 0, 0, 0, 0, handleRef))
    clickImpl.addInstruction(insert + 2, BuilderInstruction11x(
        Opcode.MOVE_RESULT_OBJECT, 0))
    clickImpl.addInstruction(insert + 3, BuilderInstruction21t(
        Opcode.IF_EQZ, 0, done))
    clickImpl.addInstruction(insert + 4, BuilderInstruction21c(
        Opcode.SGET_OBJECT, 0, unitField))
    clickImpl.addInstruction(insert + 5, BuilderInstruction11x(
        Opcode.RETURN_OBJECT, 0))
    println("Mobile Config JSON import/export items added to the MC Debug menu.")
}

val museJsonFlags = bytecodePatch(
    name = "Import/export Mobile Config overrides",
    description = "Copy the app's mc_overrides.json file in and out.",
    default = true
) {
    compatibleWith(museCompatibility)
    dependsOn(museMcDebug)
    extendWith("muse/jsonbridge.dex")
    extendWith("muse/jsonhelper.dex")
    execute { applyJson() }
}

private fun buildMuseLocalTrust() = bytecodePatch(
    name = "Local trust",
    description = "Relax local caller checks. Reduces caller protection.",
    default = true
) {
    compatibleWith(museCompatibility)
    dependsOn(validateMuse)
    execute {
        transplantBody(Resolved.serviceTrust!!, "serviceTrust")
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

        // Muse 21 inlined the broadcast receiver sibling into
        // SecureBroadcastReceiverBase.onReceive, where the trusted/same-key
        // branches are already covered by the provider and trust-check
        // returnEarly patches above.
        listOf(Resolved.broadcastA!!, Resolved.broadcastB!!).forEach { broadcast ->
            broadcast.method.returnEarly(true)
        }

        val atomic = Resolved.atomicTrust!!
        atomic.method.returnEarly(true)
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

        // Caller-identity validation: relax every check except the null
        // identity one. Stock throws SecurityException on a null identity
        // and callers rely on it: AuraDeeplinkHandlerActivity catches that
        // SecurityException around the identity lookup, so returning early
        // unconditionally let a null identity through and the handler then
        // dereferenced identity.A03 (package names) -> NPE when a Muse
        // link was opened into the clone. Keep the null throw, skip the rest.
        Resolved.ownAppCaller!!.method.addInstructions(0, """
            if-nez p1, :identity_ok
            new-instance v0, Ljava/lang/SecurityException;
            const-string v1, "Invalid Caller Identity (null)"
            invoke-direct {v0, v1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V
            throw v0
            :identity_ok
            return-void
        """.trimIndent())

        applyGateSurgery()
        applyOwnPackageSurgery(trustCheck, trustStringCheck)
        applyWhatsAppSurgery()
        println("Local trust applied; server checks unchanged.")
    }
}

private fun BytecodePatchContext.applyGateSurgery() {
    val gate = Resolved.gate!!.method
    val impl = gate.implementation!!
    val fieldRead = impl.instructions.indices.singleOrNull { index ->
        val instruction = impl.instructions[index]
        (instruction.opcode == Opcode.IGET_OBJECT || instruction.opcode == Opcode.SGET_OBJECT) &&
            ref(instruction)?.endsWith(":Ljava/lang/String;") == true &&
            impl.instructions.getOrNull(index + 1)?.opcode == Opcode.IF_EQZ
    } ?: throw PatchException("Gate precheck field read changed; unsupported build")
    val branch = impl.instructions[fieldRead + 1] as? BuilderInstruction21t
        ?: throw PatchException("Gate precheck branch changed")
    impl.replaceInstruction(fieldRead + 1, BuilderInstruction30t(Opcode.GOTO_32, branch.target))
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

private fun BytecodePatchContext.applyWhatsAppSurgery() {
    val wa = Resolved.whatsApp!!.method
    val impl = wa.implementation!!
    val owner = impl.instructions.indices.single {
        ref(impl.instructions[it]) == "Landroid/content/pm/PackageItemInfo;->packageName:Ljava/lang/String;"
    }
    val query = impl.instructions.indices.single {
        ref(impl.instructions[it]) == "Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;"
    }
    if (query <= owner) throw PatchException("WhatsApp query moved before provider check")
    impl.replaceInstruction(owner, BuilderInstruction30t(Opcode.GOTO_32, impl.newLabelForIndex(query)))
}
