// patches/src/main/kotlin/app/zaxor/patches/duolingo/DuolingoPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 11 Non-Root Policy-Clean Patches for Duolingo X0R
// GPL-3.0 credits (incl. §7(b)): hyzor/hyzor-morphe-patches (4aad84e), hxreborn/morphe-patches (e898390), MorpheApp

package app.zaxor.patches.duolingo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_PRIVACY
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_SETTINGS
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_SYSTEM
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_UI
import app.zaxor.patches.duolingo.shared.DuolingoConstants.COMPATIBILITY_DUOLINGO
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CORE_CLASS
import app.zaxor.patches.duolingo.shared.DuolingoConstants.EXTENSION_FILE
import app.zaxor.patches.duolingo.shared.DuolingoConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.duolingo.shared.DuolingoFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val DUO_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private const val DUO_APP_CLASS = "Lcom/duolingo/core/DuoApp;"

private fun duoLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveDuoAppOnCreate(): MutableMethod {
    if (classDefByOrNull(DUO_APP_CLASS) != null) {
        val mut = mutableClassDefBy(DUO_APP_CLASS)
        mut.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() }?.let { return it }
    }
    var fallback: String? = null
    classDefForEach { cls ->
        if (fallback == null &&
            (cls.superclass == "Landroid/app/Application;" || cls.type.contains("DuoApp")) &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() }
        ) {
            fallback = cls.type
        }
    }
    val chosen = fallback ?: throw PatchException("Duolingo X0R: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen).methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() }
}

/** Zero-scratch synthetic bootstrap safe for 0-local Application.onCreate(). */
private fun resolveDuoBootstrap(): MutableMethod {
    val onCreate = resolveDuoAppOnCreate()
    val mut = mutableClassDefBy(onCreate.definingClass)
    mut.methods.firstOrNull { it.name == "zaxor_bootstrap" }?.let { return it }
    val boot = ImmutableMethod(
        mut.type,
        "zaxor_bootstrap",
        listOf(ImmutableMethodParameter("Landroid/app/Application;", null, null)),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V
                return-void
            """.trimIndent(),
        )
    }
    mut.methods.add(boot)
    onCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, ${mut.type}->zaxor_bootstrap(Landroid/app/Application;)V",
    )
    return mut.methods.first { it.name == "zaxor_bootstrap" }
}

private fun markDuoFeatureApplied(featureId: String) {
    val boot = resolveDuoBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// 1. Duolingo X0R Settings Hub
@Suppress("unused")
val duolingoSettingsMenuPatch = patch(
    name = "Duolingo X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, Study Focus Timer & OLED Night Dimmer) with floating X0R pill and zaxor-duolingo://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveDuoBootstrap()
        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-duolingo", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Disable Tracking & Ad SDKs
@Suppress("unused")
val duolingoDisableTrackingPatch = patch(
    name = "Disable tracking & ad SDKs",
    description = "Neutralizes Sentry, Adjust, Firebase Analytics, and third-party ad network initializers while preserving FacebookContentProvider for OAuth login.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_PRIVACY)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDuoFeatureApplied(DuolingoFeatureId.DISABLE_TRACKING)

        fun guardVoidMethods(clsType: String, methodName: String, tag: String) {
            if (classDefByOrNull(clsType) == null) return
            val mutCls = mutableClassDefBy(clsType)
            var idx = 0
            for (m in mutCls.methods) {
                if (m.name == methodName && m.returnType == "V" && duoLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    val lbl = "duo_${tag}_${idx++}"
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableTrackingActive()Z
                            move-result v0
                            if-eqz v0, :$lbl
                            return-void
                        """.trimIndent(),
                        ExternalLabel(lbl, orig),
                    )
                }
            }
        }

        guardVoidMethods("Lio/sentry/android/core/SentryAndroid;", "init", "sentry")
        guardVoidMethods("Lcom/adjust/sdk/AdjustInstance;", "initSdk", "adjust")

        val dropPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
        )
        val disableCompSuffixes = setOf(
            "SystemLifecycleContentProvider",
            "MobileAdsInitProvider",
            "AudienceNetworkContentProvider",
            "IronsourceLifecycleProvider",
            "LevelPlayActivityLifecycleProvider",
            "VungleProvider",
            "AppMeasurementReceiver",
            "AppMeasurementService",
            "AppMeasurementJobService",
        )
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            val toDrop = mutableListOf<Element>()
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") in dropPerms) toDrop += el
            }
            toDrop.forEach { it.parentNode?.removeChild(it) }

            for (tag in listOf("provider", "receiver", "service")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as Element
                    val cname = el.getAttribute("android:name")
                    // Explicitly preserve FacebookContentProvider for OAuth login
                    if (cname.endsWith("FacebookContentProvider")) continue
                    if (disableCompSuffixes.any { cname.endsWith(it) }) {
                        el.setAttribute("android:enabled", "false")
                    }
                }
            }

            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                val appEl = apps.item(0) as Element
                val overrides = mapOf(
                    "firebase_analytics_collection_enabled" to "false",
                    "firebase_analytics_collection_deactivated" to "true",
                    "google_analytics_adid_collection_enabled" to "false",
                    "google_analytics_ssaid_collection_enabled" to "false",
                    "google_analytics_default_allow_ad_user_data" to "false",
                    "google_analytics_default_allow_ad_personalization_signals" to "false",
                )
                for ((k, v) in overrides) {
                    var found = false
                    val metas = appEl.getElementsByTagName("meta-data")
                    for (j in 0 until metas.length) {
                        val el = metas.item(j) as Element
                        if (el.getAttribute("android:name") == k) {
                            el.setAttribute("android:value", v)
                            found = true
                        }
                    }
                    if (!found) {
                        appEl.appendChild(doc.createElement("meta-data").apply {
                            setAttribute("android:name", k)
                            setAttribute("android:value", v)
                        })
                    }
                }
            }
        }
    }
}

// 3. AMOLED Dark Theme (Zero-R8 Color Literal Replacement)
@Suppress("unused")
val duolingoAmoledDarkThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Replaces Duolingo's dark slate surfaces (#131F22) with pure OLED black (#000000) and pure black navigation bars.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_UI)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDuoFeatureApplied(DuolingoFeatureId.AMOLED_DARK_THEME)
        val longReplacements = mapOf(
            0xff131f22L to 0xff000000L,
            0xcc131f22L to 0xcc000000L,
            (0xff131f22L shl 32) to (0xff000000L shl 32),
            (0xcc131f22L shl 32) to (0xcc000000L shl 32),
        )
        val intReplacements = mapOf(
            0xff131f22.toInt() to 0xff000000.toInt(),
            0xcc131f22.toInt() to 0xcc000000.toInt(),
        )
        val targets = mutableListOf<String>()
        classDefForEach { cls ->
            if (!cls.type.startsWith("Lcom/duolingo/")) return@classDefForEach
            val clinit = cls.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val insns = clinit.implementation?.instructions ?: return@classDefForEach
            val hit = insns.any { ins ->
                (ins.opcode == Opcode.CONST_WIDE && ins is WideLiteralInstruction && ins.wideLiteral in longReplacements) ||
                    (ins.opcode == Opcode.CONST && ins is NarrowLiteralInstruction && ins.narrowLiteral in intReplacements)
            }
            if (hit) targets += cls.type
        }
        for (type in targets) {
            val mutCls = mutableClassDefBy(type)
            val clinit = mutCls.methods.firstOrNull { it.name == "<clinit>" } ?: continue
            val impl = clinit.implementation ?: continue
            val insns = impl.instructions
            for (idx in insns.indices) {
                val ins = insns[idx]
                if (ins.opcode == Opcode.CONST_WIDE && ins is WideLiteralInstruction && ins is OneRegisterInstruction) {
                    longReplacements[ins.wideLiteral]?.let { nv ->
                        impl.replaceInstruction(idx, BuilderInstruction51l(Opcode.CONST_WIDE, ins.registerA, nv))
                    }
                } else if (ins.opcode == Opcode.CONST && ins is NarrowLiteralInstruction && ins is OneRegisterInstruction) {
                    intReplacements[ins.narrowLiteral]?.let { nv ->
                        impl.replaceInstruction(idx, BuilderInstruction31i(Opcode.CONST, ins.registerA, nv))
                    }
                }
            }
        }
    }
}

// 4. Disable Dynamic App Icon
@Suppress("unused")
val duolingoDisableDynamicIconPatch = patch(
    name = "Disable dynamic app icon",
    description = "Removes disabled streak-nag activity aliases from AndroidManifest so the app icon never auto-switches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_UI)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDuoFeatureApplied(DuolingoFeatureId.DISABLE_DYNAMIC_ICON)
        document("AndroidManifest.xml").use { doc ->
            val aliases = doc.getElementsByTagName("activity-alias")
            val drop = mutableListOf<Element>()
            for (i in 0 until aliases.length) {
                val el = aliases.item(i) as Element
                val enabled = el.getAttribute("android:enabled")
                val target = el.getAttribute("android:targetActivity")
                if (enabled == "false" && target.endsWith("LaunchActivity")) {
                    drop += el
                }
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// 5. Disable Reminder Notifications (Opt-In)
@Suppress("unused")
val duolingoDisableNotificationsPatch = patch(
    name = "Disable reminder notifications",
    description = "Opt-in patch removing POST_NOTIFICATIONS permission to silence daily streak reminder prompts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_PRIVACY)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDuoFeatureApplied(DuolingoFeatureId.DISABLE_NOTIFICATIONS)
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") == "android.permission.POST_NOTIFICATIONS") drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// 7–10. Study Focus Timer, OLED Night Dimmer, 120Hz, Keep Awake
@Suppress("unused")
val duolingoStudyFocusTimerPatch = patch(
    name = "Study Focus Pomodoro Timer",
    description = "Adds a 15/25/45-minute Pomodoro study session timer inside the Duolingo X0R Hub with live pill countdown.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_UI)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDuoFeatureApplied(DuolingoFeatureId.STUDY_FOCUS_TIMER) }
}

@Suppress("unused")
val duolingoOledNightDimmerPatch = patch(
    name = "OLED Night Dimmer",
    description = "Adds an adjustable warm amber eye-protection screen overlay (0–65%) inside the Duolingo X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_UI)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDuoFeatureApplied(DuolingoFeatureId.OLED_NIGHT_DIMMER) }
}

@Suppress("unused")
val duolingoHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate mode for silky animations.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_UI)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDuoFeatureApplied(DuolingoFeatureId.HIGH_REFRESH_RATE) }
}

@Suppress("unused")
val duolingoKeepScreenAwakePatch = patch(
    name = "Keep screen awake while studying",
    description = "Keeps the screen awake during lessons and listening drills. Toggleable live in the X0R Hub.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_UI)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDuoFeatureApplied(DuolingoFeatureId.KEEP_SCREEN_AWAKE) }
}

// 11. Custom App Name
@Suppress("unused")
val duolingoCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of Duolingo.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_SYSTEM)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "Duolingo X0R",
        title = "Custom app name",
        description = "Launcher display name (default: Duolingo X0R).",
    )

    execute {
        markDuoFeatureApplied(DuolingoFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Duolingo X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 12. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val duolingoChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs Duolingo X0R alongside official Duolingo by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)
    category(CATEGORY_SYSTEM)
    dependsOn(duolingoSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.duolingo.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.duolingo.x0r).",
    )

    execute {
        markDuoFeatureApplied(DuolingoFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.duolingo.x0r"
        if (!DUO_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val origPkg = manifest.getAttribute("package")
            if (origPkg.isNullOrEmpty() || origPkg == target) return@use
            manifest.setAttribute("package", target)
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val list = doc.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as Element
                    val n = el.getAttribute("android:name")
                    if (n.startsWith(".")) el.setAttribute("android:name", origPkg + n)
                    val ta = el.getAttribute("android:targetActivity")
                    if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                }
            }
            val suffix = target.substringAfterLast('.')
            fun rewriteAttrs(el: Element) {
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i) as Attr
                    val name = attr.name
                    val value = attr.value
                    if (name == "android:authorities") {
                        attr.value = value.split(";").joinToString(";") { part ->
                            when {
                                part.contains(origPkg) -> part.replace(origPkg, target)
                                !part.endsWith(".$suffix") -> "$part.$suffix"
                                else -> part
                            }
                        }
                    } else if ((name == "android:name" || name == "android:permission" || name == "android:readPermission" || name == "android:writePermission") &&
                        (value.startsWith("$origPkg.permission.") || value.startsWith("$origPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
                    ) {
                        attr.value = value.replaceFirst(origPkg, target)
                    }
                }
                val children = el.childNodes
                for (i in 0 until children.length) {
                    val c = children.item(i)
                    if (c is Element) rewriteAttrs(c)
                }
            }
            rewriteAttrs(manifest)
        }
    }
}
