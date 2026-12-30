package app.tikkamasalla.stremio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.tikkamasalla.stremio.introskip.Constants
import app.tikkamasalla.stremio.introskip.MainActivityOnCreateFingerprint
import app.tikkamasalla.stremio.introskip.wrapScreen
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val ACTIVITY_NAME = "app.tikkamasalla.stremio.ModSettingsActivity"
private const val MOD_SETTINGS = "Lapp/tikkamasalla/stremio/ModSettingsActivity;"
private const val PHONE_ENTRY = "Lapp/tikkamasalla/stremio/ModSettingsPhoneEntry;"
private const val PHONE_CLICK = "Lapp/tikkamasalla/stremio/ModSettingsPhoneEntry\$Click;"
private const val PHONE_CONTENT = "Lapp/tikkamasalla/stremio/ModSettingsPhoneEntry\$Content;"
private const val PHONE_ITEM = "Lapp/tikkamasalla/stremio/ModSettingsPhoneEntry\$Item;"
private const val SETTINGS_FRAGMENT = "Lcom/stremio/tv/views/settings/SettingsFragment;"
private const val WRAP_SETTINGS = "$MOD_SETTINGS->wrapSettingsScreen(Landroid/view/View;)Landroid/view/View;"
private const val HOOK_STATUS = "Lapp/tikkamasalla/stremio/introskip/HookStatus;"
private const val MAIN_ACTIVITY = "Lcom/stremio/tv/MainActivity;"
private const val LEANBACK_SETTINGS = "Landroidx/leanback/preference/LeanbackSettingsFragmentCompat;"
private const val ANY = "Ljava/lang/Object;"

// Compose group keys shared across Stremio phone 2.x SettingsScreen builds (2.3.2 .. 2.7.1).
private const val KEY_SECTION = 1895561530
private const val KEY_BUTTON_ROW = 610810893
private const val KEY_ABOUT_SECTION = -1939908309
private const val KEY_SETTINGS_ITEM_ACCOUNT = -1418436864
private const val KEY_SETTINGS_ITEM_ABOUT = 1347570941

private val Method.code: List<Instruction>
    get() = implementation?.instructions?.toList() ?: emptyList()

private val Instruction.call: MethodReference?
    get() = (this as? ReferenceInstruction)?.reference as? MethodReference

private val Instruction.str: String?
    get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private val MethodReference.args: List<String>
    get() = parameterTypes.map { it.toString() }

private fun openedFlags(flags: Int): Int =
    (flags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or AccessFlags.PUBLIC.value

private fun Method.hasLiteral(value: Int): Boolean =
    code.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == value }

private fun <T> Iterable<T>.only(what: String, fits: (T) -> Boolean): T {
    val hits = filter(fits)
    return hits.singleOrNull() ?: error("${hits.size} x $what")
}

/**
 * Holding Back anywhere outside the player opens the Mod settings: the entry that no Stremio screen can hide.
 * It needs only the TV MainActivity (named in the manifest) and Android's own Activity.onKeyLongPress, which
 * the framework calls for Back wherever a normal Back press works. No Stremio build overrides it.
 */
private fun BytecodePatchContext.openOnLongBack() {
    val activity = mutableClassDefBy(MAIN_ACTIVITY)
    check(activity.methods.none { it.name == "onKeyLongPress" }) { "MainActivity has its own onKeyLongPress" }
    val parameters = listOf("I", "Landroid/view/KeyEvent;").map { ImmutableMethodParameter(it, null, null) }
    val longPress = ImmutableMethod(
        MAIN_ACTIVITY, "onKeyLongPress", parameters, "Z", AccessFlags.PUBLIC.value, null, null,
        MutableMethodImplementation(4), // v0, this, key code, event
    ).toMutable()
    longPress.addInstructionsWithLabels(
        0,
        """
            invoke-static {p0, p1}, $MOD_SETTINGS->onLongPress(Landroid/app/Activity;I)Z
            move-result v0
            if-nez v0, :handled
            invoke-super {p0, p1, p2}, Landroid/app/Activity;->onKeyLongPress(ILandroid/view/KeyEvent;)Z
            move-result v0
            :handled
            return v0
        """.trimIndent(),
    )
    activity.methods.add(longPress)
}

/**
 * Injects a native Compose "Mod settings" Section + ButtonRow at item #0 of Stremio phone's
 * SettingsScreen LazyColumn (above ACCOUNT), matching both obfuscated (2.5.0 / 2.7.1) and
 * un-obfuscated (2.3.2 / 2.4.0) Compose layouts without runtime reflection.
 */
private fun BytecodePatchContext.hookPhoneSettingsScreen() {
    val all = mutableListOf<ClassDef>()
    classDefForEach { all += it }

    val section = all.flatMap { it.methods }.only("Settings Section") { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameterTypes.size == 7 &&
            m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            m.parameterTypes[1].toString() == "I" &&
            m.parameterTypes[2].toString() == "Z" &&
            m.parameterTypes[5].toString() == "I" &&
            m.parameterTypes[6].toString() == "I" &&
            m.hasLiteral(KEY_SECTION)
    }
    val secParam3 = section.parameterTypes[3].toString()
    val composerType = section.parameterTypes[4].toString()

    val buttonRow = all.flatMap { it.methods }.only("Settings ButtonRow") { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameterTypes.size == 11 &&
            m.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            m.parameterTypes[2].toString() == "Ljava/lang/String;" &&
            m.parameterTypes[4].toString() == "Z" &&
            m.parameterTypes[8].toString() == composerType &&
            m.parameterTypes[9].toString() == "I" &&
            m.parameterTypes[10].toString() == "I" &&
            m.hasLiteral(KEY_BUTTON_ROW)
    }
    val modifierType = buttonRow.parameterTypes[0].toString()
    val fn0Type = buttonRow.parameterTypes[5].toString()
    val colorType = buttonRow.parameterTypes[7].toString()
    val fn0Method = classDefBy(fn0Type).methods.only("Function0.invoke") {
        AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == ANY
    }

    val aboutLambda = all.flatMap { it.methods }.only("AboutSection lambda") { m ->
        val c = m.code
        c.any { it.str == "Request support" } && c.any { it.str == "Zendesk" }
    }
    val unitField = aboutLambda.code
        .filter { it.opcode == Opcode.SGET_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { fr ->
            if (fr.definingClass != fr.type) return@firstOrNull false
            val u = classDefByOrNull(fr.type) ?: return@firstOrNull false
            u.superclass == ANY && u.interfaces.isEmpty()
        } ?: error("Kotlin Unit.INSTANCE not found in AboutSection lambda")

    val aboutSection = all.flatMap { it.methods }.only("AboutSection") { m ->
        m.hasLiteral(KEY_ABOUT_SECTION)
    }
    val aboutIcon = aboutSection.code
        .mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
        .firstOrNull { (it ushr 16) == 0x7f08 } ?: 0

    val secParam3Class = classDefBy(secParam3)
    val secParam3IsInterface = AccessFlags.INTERFACE.isSet(secParam3Class.accessFlags)
    val clFactory: Method?
    val clType: String
    if (secParam3IsInterface) {
        clFactory = all.flatMap { it.methods }.only("composableLambdaInstance") { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name == "composableLambdaInstance" &&
                m.parameterTypes.map { it.toString() } == listOf("I", "Z", ANY)
        }
        clType = clFactory.returnType
    } else {
        check(
            secParam3Class.methods.any { m ->
                m.name == "<init>" && m.parameterTypes.map { it.toString() } == listOf("I", ANY, "Z")
            },
        ) { "Unexpected ComposableLambda constructor on $secParam3" }
        clFactory = null
        clType = secParam3
    }

    val clClass = classDefBy(clType)
    val fn2Type = if (secParam3IsInterface) {
        secParam3
    } else {
        clClass.interfaces.only("Function2 interface") { iface ->
            classDefByOrNull(iface)?.methods?.any { m ->
                AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                    m.returnType == ANY &&
                    m.parameterTypes.map { it.toString() } == listOf(ANY, ANY)
            } == true
        }
    }
    val fn2Method = classDefBy(fn2Type).methods.only("Function2.invoke") { m ->
        AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
            m.returnType == ANY &&
            m.parameterTypes.map { it.toString() } == listOf(ANY, ANY)
    }

    val fn3Type = clClass.interfaces.only("Function3 interface") { iface ->
        classDefByOrNull(iface)?.methods?.any { m ->
            AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                m.returnType == ANY &&
                m.parameterTypes.map { it.toString() } == listOf(ANY, ANY, ANY)
        } == true
    }
    val fn3Method = classDefBy(fn3Type).methods.only("Function3.invoke") { m ->
        AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
            m.returnType == ANY &&
            m.parameterTypes.map { it.toString() } == listOf(ANY, ANY, ANY)
    }

    val lazySettings = all.flatMap { it.methods }.only("SettingsScreen LazyColumn lambda") { m ->
        m.hasLiteral(KEY_SETTINGS_ITEM_ACCOUNT) && m.hasLiteral(KEY_SETTINGS_ITEM_ABOUT)
    }

    val itemCounts = linkedMapOf<MethodReference, Int>()
    for (ins in lazySettings.code) {
        if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
        val mr = ins.call ?: continue
        val args = mr.args
        val isTwoArg = mr.returnType == "V" && args.size == 2 && args[1] == clType
        val isDefaultSixArg = mr.returnType == "V" && args.size == 6 &&
            args[1] == ANY && args[2] == ANY && args[3] == fn3Type && args[4] == "I" && args[5] == ANY
        if (isTwoArg || isDefaultSixArg) {
            itemCounts[mr] = (itemCounts[mr] ?: 0) + 1
        }
    }
    val itemRef = itemCounts.entries.only("LazyListScope.item") { it.value >= 7 }.key
    val itemArgs = itemRef.args
    val lazyScopeType = itemArgs[0]
    val itemIsDefault = itemArgs.size == 6

    var reg = if (AccessFlags.STATIC.isSet(lazySettings.accessFlags)) 0 else 1
    var lazyReg = -1
    for (pt in lazySettings.parameterTypes) {
        val t = pt.toString()
        if (t == lazyScopeType) {
            lazyReg = reg
            break
        }
        reg += if (t == "J" || t == "D") 2 else 1
    }
    if (lazyReg < 0 && !AccessFlags.STATIC.isSet(lazySettings.accessFlags) &&
        lazySettings.parameterTypes.size == 1 && lazySettings.parameterTypes[0].toString() == ANY
    ) {
        lazyReg = 1
    }
    check(lazyReg >= 0) {
        "Could not resolve LazyListScope parameter register in ${lazySettings.definingClass}->${lazySettings.name}"
    }

    fun openClass(type: String): MutableClass = mutableClassDefBy(type).apply {
        setAccessFlags(accessFlags or AccessFlags.PUBLIC.value)
    }

    fun openMethod(definingClass: String, name: String, params: List<String>, ret: String) {
        mutableClassDefBy(definingClass).methods.firstOrNull {
            it.name == name && it.parameterTypes.map { p -> p.toString() } == params && it.returnType == ret
        }?.let { it.setAccessFlags(openedFlags(it.accessFlags)) }
    }

    fun openField(fr: FieldReference) {
        mutableClassDefBy(fr.definingClass).fields.firstOrNull {
            it.name == fr.name && it.type == fr.type
        }?.let { it.setAccessFlags(openedFlags(it.accessFlags)) }
    }

    fun wireFunc(clsType: String, ifaceType: String, methodName: String, arity: Int) {
        val cls = mutableClassDefBy(clsType)
        if (ifaceType !in cls.interfaces) cls.interfaces.add(ifaceType)
        if (methodName == "invoke") return
        val params = List(arity) { ANY }
        val paramList = (0 until arity).joinToString(", ") { "p${it + 1}" }
        val regs = 1 + arity + 1
        cls.methods.removeAll { it.name == methodName && it.parameterTypes.map { p -> p.toString() } == params }
        val bridge = ImmutableMethod(
            clsType,
            methodName,
            params.map { ImmutableMethodParameter(it, null, null) },
            ANY,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(regs),
        ).toMutable()
        val receiverAndArgs = if (arity == 0) "p0" else "p0, $paramList"
        val desc = "(${params.joinToString("")})$ANY"
        bridge.addInstructions(
            0,
            """
                invoke-virtual {$receiverAndArgs}, $clsType->invoke$desc
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
        cls.methods.add(bridge)
    }

    fun replaceStub(entry: MutableClass, name: String, params: List<String>, ret: String, regs: Int, smali: String) {
        val old = entry.methods.single {
            it.name == name && it.parameterTypes.map { p -> p.toString() } == params && it.returnType == ret
        }
        val flags = old.accessFlags
        entry.methods.remove(old)
        val replacement = ImmutableMethod(
            PHONE_ENTRY,
            name,
            params.map { ImmutableMethodParameter(it, null, null) },
            ret,
            flags,
            null,
            null,
            MutableMethodImplementation(regs),
        ).toMutable()
        replacement.addInstructions(0, smali.trimIndent())
        entry.methods.add(replacement)
    }

    listOf(
        section.definingClass,
        buttonRow.definingClass,
        fn0Type,
        fn2Type,
        fn3Type,
        composerType,
        secParam3,
        clType,
        lazyScopeType,
        itemRef.definingClass,
        unitField.definingClass,
    ).distinct().forEach { openClass(it) }

    openMethod(section.definingClass, section.name, section.parameterTypes.map { it.toString() }, section.returnType)
    openMethod(buttonRow.definingClass, buttonRow.name, buttonRow.parameterTypes.map { it.toString() }, buttonRow.returnType)
    openMethod(itemRef.definingClass, itemRef.name, itemArgs, itemRef.returnType)
    if (clFactory != null) {
        openClass(clFactory.definingClass)
        openMethod(clFactory.definingClass, clFactory.name, clFactory.parameterTypes.map { it.toString() }, clFactory.returnType)
    } else {
        openMethod(clType, "<init>", listOf("I", ANY, "Z"), "V")
    }
    openField(unitField)

    wireFunc(PHONE_CLICK, fn0Type, fn0Method.name, 0)
    wireFunc(PHONE_CONTENT, fn2Type, fn2Method.name, 2)
    wireFunc(PHONE_ITEM, fn3Type, fn3Method.name, 3)

    val entry = mutableClassDefBy(PHONE_ENTRY)
    replaceStub(
        entry, "fallbackIcon", emptyList(), "I", 1,
        """
            const v0, 0x${Integer.toHexString(aboutIcon)}
            return v0
        """,
    )
    replaceStub(
        entry, "unit", emptyList(), ANY, 1,
        """
            sget-object v0, ${unitField.definingClass}->${unitField.name}:${unitField.type}
            return-object v0
        """,
    )
    val makeLambdaSmali = if (clFactory != null) {
        """
            invoke-static {p0, p2, p1}, ${clFactory.definingClass}->${clFactory.name}(IZLjava/lang/Object;)${clFactory.returnType}
            move-result-object v0
            return-object v0
        """
    } else {
        """
            new-instance v0, $clType
            invoke-direct {v0, p0, p1, p2}, $clType-><init>(ILjava/lang/Object;Z)V
            return-object v0
        """
    }
    replaceStub(entry, "makeComposableLambda", listOf("I", ANY, "Z"), ANY, 4, makeLambdaSmali)

    val invokeItemRegs = if (itemIsDefault) 8 else 2
    val invokeItemSmali = if (itemIsDefault) {
        """
            move-object/from16 v0, p0
            check-cast v0, $lazyScopeType
            const/4 v1, 0x0
            const/4 v2, 0x0
            move-object/from16 v3, p1
            check-cast v3, $fn3Type
            const/4 v4, 0x3
            const/4 v5, 0x0
            invoke-static/range {v0 .. v5}, ${itemRef.definingClass}->${itemRef.name}(${lazyScopeType}Ljava/lang/Object;Ljava/lang/Object;${fn3Type}ILjava/lang/Object;)V
            return-void
        """
    } else {
        """
            check-cast p0, $lazyScopeType
            check-cast p1, $clType
            invoke-static {p0, p1}, ${itemRef.definingClass}->${itemRef.name}($lazyScopeType$clType)V
            return-void
        """
    }
    replaceStub(entry, "invokeItem", listOf(ANY, ANY), "V", invokeItemRegs, invokeItemSmali)

    replaceStub(
        entry, "callSection", listOf("Ljava/lang/String;", "I", "Z", ANY, ANY, "I", "I"), "V", 7,
        """
            check-cast p3, $secParam3
            check-cast p4, $composerType
            invoke-static/range {p0 .. p6}, ${section.definingClass}->${section.name}(Ljava/lang/String;IZ$secParam3${composerType}II)V
            return-void
        """,
    )
    replaceStub(
        entry, "callButtonRow", listOf("Ljava/lang/String;", "Ljava/lang/String;", ANY, ANY, "I", "I"), "V", 17,
        """
            const/4 v0, 0x0
            move-object/from16 v1, p0
            move-object/from16 v2, p1
            const/4 v3, 0x0
            const/4 v4, 0x0
            move-object/from16 v5, p2
            check-cast v5, $fn0Type
            const/4 v6, 0x0
            const/4 v7, 0x0
            move-object/from16 v8, p3
            check-cast v8, $composerType
            move/from16 v9, p4
            move/from16 v10, p5
            invoke-static/range {v0 .. v10}, ${buttonRow.definingClass}->${buttonRow.name}(${modifierType}Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Z${fn0Type}Ljava/lang/Integer;${colorType}${composerType}II)V
            return-void
        """,
    )

    val targetLazy = mutableClassDefBy(lazySettings.definingClass).methods.single {
        it.name == lazySettings.name &&
            it.parameterTypes == lazySettings.parameterTypes &&
            it.returnType == lazySettings.returnType
    }
    targetLazy.addInstructions(
        0,
        "invoke-static/range {p$lazyReg .. p$lazyReg}, $PHONE_ENTRY->addItem(Ljava/lang/Object;)V",
    )
}

/** Phone (2.x) launcher activity; the shortcut is installed from its onCreate. */
object PhoneMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/stremio/android/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** Declares the Mod settings activity. It also answers the system "app settings" intent (App info > Settings). */
val modSettingsManifestPatch = resourcePatch(
    name = "Mod settings manifest",
    description = "Declares the Mod settings screen in the manifest. Runs with Mod settings.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.documentElement.getElementsByTagName("application").item(0) ?: return@execute
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                if (activities.item(i).attributes?.getNamedItem("android:name")?.nodeValue == ACTIVITY_NAME) {
                    return@execute
                }
            }
            val activity = doc.createElement("activity")
            activity.setAttributeNS(ANDROID_NS, "android:name", ACTIVITY_NAME)
            activity.setAttributeNS(ANDROID_NS, "android:label", "Mod settings")
            // Exported so System settings can open it from App info; it only edits the mod's own switches.
            activity.setAttributeNS(ANDROID_NS, "android:exported", "true")
            activity.setAttributeNS(ANDROID_NS, "android:theme", "@android:style/Theme.Material.NoActionBar")
            activity.setAttributeNS(
                ANDROID_NS, "android:configChanges",
                "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden|keyboard|uiMode",
            )
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttributeNS(ANDROID_NS, "android:name", "android.intent.action.APPLICATION_PREFERENCES")
            val category = doc.createElement("category")
            category.setAttributeNS(ANDROID_NS, "android:name", "android.intent.category.DEFAULT")
            filter.appendChild(action)
            filter.appendChild(category)
            activity.appendChild(filter)
            application.appendChild(activity)
            // CR-2b: test switch for `adb shell am broadcast`. The sender must hold DUMP: the shell does, installed apps do not.
            val receiver = doc.createElement("receiver")
            receiver.setAttributeNS(ANDROID_NS, "android:name", "app.tikkamasalla.stremio.introskip.TestSourcesReceiver")
            receiver.setAttributeNS(ANDROID_NS, "android:exported", "true")
            receiver.setAttributeNS(ANDROID_NS, "android:permission", "android.permission.DUMP")
            application.appendChild(receiver)
        }
    }
}

/**
 * One "Mod settings" screen for every setting of the patches, reachable on the Compose TV builds
 * (a row at the top of Stremio's Settings, or hold Back) and on phone 2.x (a native section at the
 * top of Stremio's Settings, launcher shortcut, and App info). The older Preference-based rows of
 * 1.6.12 stay where they are.
 */
val modSettingsPatch = bytecodePatch(
    name = "Mod settings",
    description = "Adds one Mod settings screen with every setting of these patches: from the top of Stremio Settings or by holding Back on TV 1.10.4 and newer, and from the top of Stremio Settings, the launcher shortcut, or App info on phone 2.x.",
    default = true,
) {
    dependsOn(modSettingsManifestPatch)
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val onTv = classDefByOrNull(MAIN_ACTIVITY) != null || classDefByOrNull(SETTINGS_FRAGMENT) != null
        // 1.6.12 has every row in Stremio's own (Leanback) settings and keeps them; it gets no other entry.
        if (onTv && classDefByOrNull(SETTINGS_FRAGMENT)?.superclass != LEANBACK_SETTINGS) {
            tryHook("settings screen") { wrapScreen(SETTINGS_FRAGMENT, WRAP_SETTINGS) } ?: inactive("Mod settings row in Stremio Settings")
            tryHook("MainActivity.onKeyLongPress") { openOnLongBack() } ?: inactive("Hold Back for the Mod settings")
        }
        // Phone: a dynamic launcher shortcut (long press the icon) and host Activity capture.
        val shortcut = tryHook("phone main activity") {
            PhoneMainActivityOnCreateFingerprint.method.addInstructions(
                0,
                "invoke-static {p0}, $MOD_SETTINGS->installShortcut(Landroid/app/Activity;)V",
            )
        }
        if (!onTv && shortcut == null) inactive("Mod settings shortcut of the app icon")
        // Phone: native Compose "Mod settings" section at the top of Stremio Settings (above ACCOUNT).
        if (!onTv) {
            tryHook("phone settings screen") { hookPhoneSettingsScreen() }
                ?: inactive("Mod settings section in Stremio Settings")
        }
        // The list of what does not work in this version, in the device log at every app start.
        val start = if (onTv) MainActivityOnCreateFingerprint else PhoneMainActivityOnCreateFingerprint
        tryHook("feature list at app start") {
            start.method.addInstructions(0, "invoke-static/range {p0 .. p0}, $HOOK_STATUS->onAppStart(Landroid/app/Activity;)V")
        }
    }
}
