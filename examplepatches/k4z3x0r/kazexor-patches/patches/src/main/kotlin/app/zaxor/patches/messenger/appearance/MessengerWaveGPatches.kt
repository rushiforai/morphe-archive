/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/MessengerWaveGPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave G: Branding, Disguise & Appearance Studio (130 -> 136)

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_VAULT_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE13_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.allResolvedStrings
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectStaticGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.redexStringTables
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import java.io.File

private data class MessengerVectorIconPreset(
    val key: String,
    val aliasClassName: String,
    val bgColor: String,
    val ringColor: String,
    val bubbleColor: String,
    val boltColor: String,
)

private val KAZEXOR_MESSENGER_VECTOR_PRESETS = listOf(
    MessengerVectorIconPreset(
        key = "aurora",
        aliasClassName = "com.facebook.orca.LauncherAliasKazeXorAurora",
        bgColor = "#0B1220",
        ringColor = "#38BDF8",
        bubbleColor = "#0EA5E9",
        boltColor = "#F0F9FF",
    ),
    MessengerVectorIconPreset(
        key = "amoled",
        aliasClassName = "com.facebook.orca.LauncherAliasKazeXorAmoled",
        bgColor = "#000000",
        ringColor = "#38BDF8",
        bubbleColor = "#FFFFFF",
        boltColor = "#0B1220",
    ),
    MessengerVectorIconPreset(
        key = "glass",
        aliasClassName = "com.facebook.orca.LauncherAliasKazeXorGlass",
        bgColor = "#0F172A",
        ringColor = "#93C5FD",
        bubbleColor = "#3B82F6",
        boltColor = "#E0F2FE",
    ),
    MessengerVectorIconPreset(
        key = "violet",
        aliasClassName = "com.facebook.orca.LauncherAliasKazeXorViolet",
        bgColor = "#140B29",
        ringColor = "#F472B6",
        bubbleColor = "#8B5CF6",
        boltColor = "#FDF2F8",
    ),
    MessengerVectorIconPreset(
        key = "stealth",
        aliasClassName = "com.facebook.orca.LauncherAliasKazeXorStealth",
        bgColor = "#18181B",
        ringColor = "#71717A",
        bubbleColor = "#52525B",
        boltColor = "#E4E4E7",
    ),
)

private fun buildMsgVectorBgXml(color: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path android:fillColor="$color" android:pathData="M0,0h108v108h-108z" />
    </vector>
""".trimIndent() + "\n"

private fun buildMsgVectorFgXml(p: MessengerVectorIconPreset) = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path android:fillColor="${p.ringColor}" android:fillAlpha="0.16"
            android:pathData="M54,19A35,35 0 1,0 54,89A35,35 0 1,0 54,19Z" />
        <path android:fillColor="${p.bubbleColor}"
            android:pathData="M54,26C38.5,26 26,37.4 26,51.6C26,59.7 30.1,66.9 36.5,71.6L36.5,82L46.4,76.5C48.8,77.1 51.4,77.5 54,77.5C69.5,77.5 82,66.1 82,51.9C82,37.4 69.5,26 54,26Z" />
        <path android:fillColor="${p.boltColor}"
            android:pathData="M56.8,58.8L49.7,51.3L36.2,58.8L51.1,43.0L58.2,50.5L71.7,43.0L56.8,58.8Z" />
    </vector>
""".trimIndent() + "\n"

private fun buildMsgVectorMonoXml() = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path android:fillColor="#FFFFFFFF"
            android:pathData="M54,26C38.5,26 26,37.4 26,51.6C26,59.7 30.1,66.9 36.5,71.6L36.5,82L46.4,76.5C48.8,77.1 51.4,77.5 54,77.5C69.5,77.5 82,66.1 82,51.9C82,37.4 69.5,26 54,26Z" />
    </vector>
""".trimIndent() + "\n"

private fun buildMsgAdaptiveIconXml(base: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
        <background android:drawable="@drawable/${base}_bg" />
        <foreground android:drawable="@drawable/${base}_fg" />
        <monochrome android:drawable="@drawable/${base}_mono" />
    </adaptive-icon>
""".trimIndent() + "\n"

private fun buildMsgLegacyIconXml(base: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
        <item android:drawable="@drawable/${base}_bg" />
        <item android:drawable="@drawable/${base}_fg" />
    </layer-list>
""".trimIndent() + "\n"

@Suppress("unused")
val x0rCustomAppIconPatch = resourcePatch(
    name = "Custom Messenger launcher icon",
    description = "Replaces Messenger's launcher icon with a custom PNG icon path on your device for personalization or home-screen disguise. [Packaging option: static]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)

    val customIconPath by stringOption(
        key = "customIconPath",
        default = "",
        title = "Custom PNG icon path (optional)",
        description = "Absolute path to a square 192x192+ PNG icon file to replace Messenger's mipmap launcher icons.",
    )

    execute {
        val path = customIconPath?.trim().orEmpty()
        if (path.isNotEmpty()) {
            val src = File(path)
            if (src.isFile && src.length() in 128L..(4L * 1024L * 1024L)) {
                val resDir = get("res")
                resDir.listFiles { f -> f.isDirectory && f.name.startsWith("mipmap") }?.forEach { mipDir ->
                    mipDir.listFiles { f ->
                        f.isFile && (f.name.startsWith("ic_launcher") || f.name.contains("launcher")) &&
                            (f.name.endsWith(".png") || f.name.endsWith(".webp"))
                    }?.forEach { target ->
                        src.copyTo(target, overwrite = true)
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val x0rCustomAppNamePatch = resourcePatch(
    name = "Custom Messenger app name (Standard or Clone)",
    description = "Renames Messenger's home-screen launcher label independently (e.g., Notes, Work Chat, Messenger X0R) even without cloning the package. [Packaging option: static]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)

    val appLabel by stringOption(
        key = "appLabel",
        default = "Messenger X0R",
        title = "Custom launcher name",
        description = "Custom home-screen display name for Messenger.",
    )

    execute {
        val label = appLabel?.trim().orEmpty()
        if (label.isNotEmpty()) {
            document("AndroidManifest.xml").use { doc ->
                val appEl = doc.getElementsByTagName("application").item(0)
                appEl?.attributes?.getNamedItem("android:label")?.nodeValue = label
            }
        }
    }
}

@Suppress("unused")
val x0rCustomAccentColorPatch = bytecodePatch(
    name = "Liquid Glass accent color studio",
    description = "Customizes X0R Liquid Glass borders, glow badges, and controls live using 8 luxury palettes or any custom #RRGGBB hex code. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CUSTOM_ACCENT_COLOR)
    }
}

@Suppress("unused")
val x0rHideReelsTabBadgePatch = bytecodePatch(
    name = "Suppress Reels & Watch tab badges",
    description = "Suppresses Reels and Watch promotional badges and notification dots across navigation tabs and inbox surfaces. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_REELS_TAB_BADGE)
    }
}

@Suppress("unused")
val x0rCompactInboxDensityPatch = bytecodePatch(
    name = "Compact inbox row density",
    description = "Reduces excess vertical row padding in the chat list so more conversations fit comfortably on screen at once. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_COMPACT_INBOX_DENSITY)
    }
}

@Suppress("unused")
val x0rHideChatAvatarsPrivacyPatch = bytecodePatch(
    name = "Stealth contact avatar privacy mask",
    description = "Hides contact profile pictures in the inbox and chat headers for public-space privacy or clean screen recordings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CHAT_AVATARS_PRIVACY)
    }
}

@Suppress("unused")
val x0rOledStatusNavBarsPatch = bytecodePatch(
    name = "Pure OLED black system bars",
    description = "Applies pure #000000 status and navigation bars on Messenger windows for seamless AMOLED and Liquid Glass immersion. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_OLED_STATUS_NAV_BARS)

        mutableClassDefByOrNull(MAIN_ACTIVITY_CLASS)?.methods
            ?.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
            ?.addInstructions(
                0,
                "invoke-static {p0}, $WAVE13_CLASS->onActivityWindowPolished(Landroid/app/Activity;)V",
            )
    }
}

@Suppress("unused")
val x0rMetaOneAppIconsPatch = patch(
    name = "Meta One custom app icons switcher",
    description = "Unlocks all 7 built-in Meta One icons plus 5 KazeXor original Adaptive Vector icons (Aurora Cyan, AMOLED Black, Liquid Glass, Royal Violet, Stealth) with Material You monochrome, blocks auto-revert, and adds a live switcher in X0R Settings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_META_ONE_APP_ICONS)

        // 0) Bundle 5 clean-room KazeXor Original Adaptive Vector Icons + live-switchable LAUNCHER aliases
        val resRoot = resourceFile("res")
        val drawableDir = File(resRoot, "drawable").also { it.mkdirs() }
        val adaptiveDir = File(resRoot, "drawable-anydpi-v26").also { it.mkdirs() }
        for (p in KAZEXOR_MESSENGER_VECTOR_PRESETS) {
            val base = "zaxor_msg_icon_${p.key}"
            File(drawableDir, "${base}_bg.xml").writeText(buildMsgVectorBgXml(p.bgColor))
            File(drawableDir, "${base}_fg.xml").writeText(buildMsgVectorFgXml(p))
            File(drawableDir, "${base}_mono.xml").writeText(buildMsgVectorMonoXml())
            File(drawableDir, "$base.xml").writeText(buildMsgLegacyIconXml(base))
            File(adaptiveDir, "$base.xml").writeText(buildMsgAdaptiveIconXml(base))
        }

        document("AndroidManifest.xml").use { manifest ->
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
            if (appEl != null) {
                val existingAliases = mutableSetOf<String>()
                var inheritedLabel = appEl.getAttribute("android:label")
                var targetActivity = "com.facebook.messenger.neue.MainActivity"
                val aliasNodes = manifest.getElementsByTagName("activity-alias")
                for (i in 0 until aliasNodes.length) {
                    val el = aliasNodes.item(i) as? Element ?: continue
                    val n = el.getAttribute("android:name")
                    if (n.isNotEmpty()) existingAliases.add(n)
                    if (n == "com.facebook.orca.LauncherAliasClassicBlue") {
                        val lbl = el.getAttribute("android:label")
                        if (lbl.isNotEmpty()) inheritedLabel = lbl
                        val tgt = el.getAttribute("android:targetActivity")
                        if (tgt.isNotEmpty()) targetActivity = tgt
                    }
                }
                for (p in KAZEXOR_MESSENGER_VECTOR_PRESETS) {
                    if (p.aliasClassName in existingAliases) continue
                    val drawableRef = "@drawable/zaxor_msg_icon_${p.key}"
                    val aliasEl = manifest.createElement("activity-alias")
                    aliasEl.setAttribute("android:name", p.aliasClassName)
                    if (inheritedLabel.isNotEmpty()) {
                        aliasEl.setAttribute("android:label", inheritedLabel)
                    }
                    aliasEl.setAttribute("android:icon", drawableRef)
                    aliasEl.setAttribute("android:roundIcon", drawableRef)
                    aliasEl.setAttribute("android:enabled", "false")
                    aliasEl.setAttribute("android:exported", "true")
                    aliasEl.setAttribute("android:targetActivity", targetActivity)

                    // Required by Meta's AppComponentManager so cold-start never auto-enables dormant aliases
                    val metaDefault = manifest.createElement("meta-data")
                    metaDefault.setAttribute("android:name", "default-state")
                    metaDefault.setAttribute("android:value", "false")
                    aliasEl.appendChild(metaDefault)

                    val metaStage = manifest.createElement("meta-data")
                    metaStage.setAttribute("android:name", "enable-stage")
                    metaStage.setAttribute("android:value", "false")
                    aliasEl.appendChild(metaStage)

                    val filterEl = manifest.createElement("intent-filter")
                    val actionEl = manifest.createElement("action")
                    actionEl.setAttribute("android:name", "android.intent.action.MAIN")
                    val catEl = manifest.createElement("category")
                    catEl.setAttribute("android:name", "android.intent.category.LAUNCHER")
                    filterEl.appendChild(actionEl)
                    filterEl.appendChild(catEl)
                    aliasEl.appendChild(filterEl)
                    appEl.appendChild(aliasEl)
                }
            }
        }

        val tables = redexStringTables()
        var appIconManagerClass: String? = null
        var revertObserverTarget: Pair<String, String>? = null
        var killSwitchEvalTarget: Pair<String, String>? = null

        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (appIconManagerClass == null) {
                val clinit = cls.methods.firstOrNull { it.name == "<clinit>" && it.implementation != null }
                if (clinit != null) {
                    val strs = clinit.allResolvedStrings(tables)
                    if ("com.facebook.orca.LauncherAliasClassicBlue" in strs &&
                        "com.facebook.orca.LauncherAliasVaporwave" in strs
                    ) {
                        appIconManagerClass = cls.type
                    }
                }
            }
            if (revertObserverTarget == null || killSwitchEvalTarget == null) {
                for (m in cls.methods) {
                    if (m.implementation == null) continue
                    if (revertObserverTarget == null &&
                        m.name == "onStop" &&
                        m.returnType == "V" &&
                        m.parameterTypes.map { it.toString() } == listOf("Landroidx/lifecycle/LifecycleOwner;")
                    ) {
                        val strs = m.allResolvedStrings(tables)
                        if ("AppIconManager" in strs && "CUSTOM_APP_ICON" in strs) {
                            revertObserverTarget = cls.type to m.hookId()
                        }
                    }
                    if (killSwitchEvalTarget == null &&
                        "com.facebook.messaging.appicon.plugins.AppiconKillSwitch" in m.allResolvedStrings(tables)
                    ) {
                        val insns = m.implementation!!.instructions.toList()
                        for (i in insns.indices) {
                            val str = ((insns[i] as? ReferenceInstruction)?.reference as? StringReference)?.string
                            if (str != "com.facebook.messaging.appicon.plugins.AppiconKillSwitch") continue
                            for (j in i + 1 until minOf(insns.size, i + 16)) {
                                if (insns[j].opcode == Opcode.INVOKE_STATIC) {
                                    val ref = (insns[j] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                                    if (ref.returnType == "Ljava/lang/Boolean;" &&
                                        ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;")
                                    ) {
                                        killSwitchEvalTarget = ref.definingClass to ref.name
                                        break
                                    }
                                }
                            }
                            if (killSwitchEvalTarget != null) break
                        }
                    }
                }
            }
        }

        // 1) Bypass AppIconManager entitlement & visibility gates + discover CUSTOM_APP_ICON benefit checker
        var benefitCheckerTarget: Pair<String, String>? = null
        appIconManagerClass?.let { mgrType ->
            val mutMgr = mutableClassDefBy(mgrType)
            for (m in mutMgr.methods) {
                if (m.returnType != "Z" || m.implementation == null) continue
                val params = m.parameterTypes.map { it.toString() }
                val isEntitlementGate = params == listOf(FB_USER_SESSION) ||
                    params == listOf("Landroid/content/Context;", FB_USER_SESSION)
                if (!isEntitlementGate) continue
                if ("CUSTOM_APP_ICON" !in m.allResolvedStrings(tables)) continue

                if (benefitCheckerTarget == null) {
                    val insns = m.implementation!!.instructions.toList()
                    for (i in insns.indices) {
                        val str = ((insns[i] as? ReferenceInstruction)?.reference as? StringReference)?.string
                        if (str != "CUSTOM_APP_ICON") continue
                        for (j in i + 1 until minOf(insns.size, i + 8)) {
                            val op = insns[j].opcode
                            if (op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_STATIC) {
                                val ref = (insns[j] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                                if (ref.returnType == "Z" && ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;")) {
                                    benefitCheckerTarget = ref.definingClass to ref.name
                                    break
                                }
                            }
                        }
                        if (benefitCheckerTarget != null) break
                    }
                }

                if (m.localRegisterCount() >= 1) {
                    m.injectStaticGuard(
                        WAVE13_CLASS,
                        "isMetaOneAppIconUnlockActive",
                        "const/4 v0, 0x1\nreturn v0",
                    )
                }
            }
        }

        // 2) Bypass CUSTOM_APP_ICON benefit check so native Meta AppIconSetting & MeSettings row unlock cleanly
        benefitCheckerTarget?.let { (bCls, bName) ->
            mutableClassDefByOrNull(bCls)?.methods
                ?.firstOrNull {
                    it.name == bName &&
                        it.returnType == "Z" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") &&
                        it.implementation != null &&
                        it.localRegisterCount() >= 1
                }
                ?.let { m ->
                    val argIdx = if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
                    val argReg = m.parameterRegister(argIdx)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            move-object/from16 v0, v$argReg
                            invoke-static {v0}, $WAVE13_CLASS->shouldBypassHiddenBenefit(Ljava/lang/String;)Z
                            move-result v0
                            if-eqz v0, :stock_benefit_check
                            const/4 v0, 0x1
                            return v0
                        """.trimIndent(),
                        ExternalLabel("stock_benefit_check", m.getInstruction(0)),
                    )
                }
        }

        // 3) Block AppIconRevertRegistrarAppJob's LifecycleObserver.onStop auto-revert to default
        revertObserverTarget?.let { (obsCls, obsHookId) ->
            mutableClassDefByOrNull(obsCls)?.methods
                ?.firstOrNull { it.hookId() == obsHookId && it.localRegisterCount() >= 1 }
                ?.injectStaticGuard(
                    WAVE13_CLASS,
                    "isMetaOneAppIconUnlockActive",
                    "return-void",
                )
        }

        // 4) Force-enable AppiconKillSwitch in Me Settings so Messenger's native "App icon" row shows up like Meta One
        killSwitchEvalTarget?.let { (ksCls, ksName) ->
            mutableClassDefByOrNull(ksCls)?.methods
                ?.firstOrNull {
                    it.name == ksName &&
                        it.returnType == "Ljava/lang/Boolean;" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") &&
                        it.implementation != null &&
                        it.localRegisterCount() >= 1
                }
                ?.let { m ->
                    val argIdx = if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
                    val argReg = m.parameterRegister(argIdx)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            move-object/from16 v0, v$argReg
                            invoke-static {v0}, $WAVE13_CLASS->shouldForceEnableHiddenKillSwitch(Ljava/lang/String;)Z
                            move-result v0
                            if-eqz v0, :stock_ks_eval
                            sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                            return-object v0
                        """.trimIndent(),
                        ExternalLabel("stock_ks_eval", m.getInstruction(0)),
                    )
                }
        }
    }
}

@Suppress("unused")
val x0rUnlockHiddenFeaturesPatch = bytecodePatch(
    name = "Meta One & hidden features unlocker",
    description = "Unlocks hidden Messenger features and Meta One paywall surfaces (Branded Chat Themes, native Accent Color, per-chat Fonts, Early Access, Quicksnap, Third-Party Chats, Custom Reactions, Status Pog) with quick-launchers in X0R Hub. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch, x0rMetaOneAppIconsPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_UNLOCK_HIDDEN_FEATURES)

        // Hook standalone boolean KillSwitch classes (Cuckoo / ThirdPartyChats)
        val standaloneKillSwitches = listOf(
            "Lcom/facebook/messaging/cuckoo/plugins/CuckooKillSwitch;",
            "Lcom/facebook/messaging/cuckoo/thirdpartychats/plugins/ThirdPartyChatsKillSwitch;",
        )
        for (ksType in standaloneKillSwitches) {
            val mutCls = mutableClassDefByOrNull(ksType) ?: continue
            for (m in mutCls.methods) {
                if (m.returnType == "Z" && m.parameterTypes.isEmpty() && m.implementation != null && m.localRegisterCount() >= 1) {
                    m.injectStaticGuard(
                        WAVE13_CLASS,
                        "isHiddenFeaturesUnlockActive",
                        "const/4 v0, 0x1\nreturn v0",
                    )
                }
            }
        }
    }
}

@Suppress("unused")
val x0rQuicksnapDailyVaultPatch = bytecodePatch(
    name = "Quicksnap Daily Replay Vault & saver",
    description = "Automatically archives every received/viewed Quicksnap photo into a per-day vault (YYYY-MM-DD) so you can replay all photos from today or any past day and export them to Gallery. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_QUICKSNAP_DAILY_VAULT)

        // 1) Auto-capture every Quicksnap media item when MsgrQuicksnapMedia is constructed
        mutableClassDefByOrNull("Lcom/facebook/messaging/quicksnap/data/model/MsgrQuicksnapMedia;")
            ?.methods
            ?.filter { it.name == "<init>" && it.implementation != null }
            ?.forEach { ctor ->
                val insns = ctor.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    if (insns[i].opcode == Opcode.RETURN_VOID) {
                        ctor.addInstructions(
                            i,
                            """
                                move-object/from16 v0, p0
                                invoke-static {v0}, $QUICKSNAP_VAULT_CLASS->captureFromMediaObject(Ljava/lang/Object;)V
                            """.trimIndent(),
                        )
                    }
                }
            }

        // 2) Attach floating Save & Daily Replay Vault buttons onto MsgrQuicksnapViewerFragment
        mutableClassDefByOrNull("Lcom/facebook/messaging/quicksnap/consumption/viewer/MsgrQuicksnapViewerFragment;")
            ?.methods
            ?.firstOrNull {
                it.name == "onViewCreated" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                    it.implementation != null &&
                    it.localRegisterCount() >= 2
            }
            ?.let { onView ->
                val insns = onView.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    if (insns[i].opcode == Opcode.RETURN_VOID) {
                        onView.addInstructions(
                            i,
                            """
                                move-object/from16 v0, p0
                                move-object/from16 v1, p1
                                invoke-static {v0, v1}, $QUICKSNAP_VAULT_CLASS->attachViewerOverlay(Ljava/lang/Object;Landroid/view/View;)V
                            """.trimIndent(),
                        )
                    }
                }
            }

        // 3) Block markQuickSnapSeen coroutine when vault is active so viewed Quicksnaps never vanish and can be replayed
        mutableClassDefByOrNull("Lcom/facebook/messaging/quicksnap/consumption/viewer/MsgrQuicksnapViewerViewModel\$markQuickSnapSeen\$1;")
            ?.methods
            ?.firstOrNull {
                it.name == "invokeSuspend" &&
                    it.returnType == "Ljava/lang/Object;" &&
                    it.implementation != null &&
                    it.localRegisterCount() >= 1
            }
            ?.let { m ->
                m.addInstructions(
                    0,
                    """
                        invoke-static {}, $QUICKSNAP_VAULT_CLASS->shouldBlockMarkSeen()Z
                        move-result v0
                        if-eqz v0, :x0r_qs_allow_seen
                        invoke-static {}, $QUICKSNAP_VAULT_CLASS->kotlinUnitOrNull()Ljava/lang/Object;
                        move-result-object v0
                        return-object v0
                        :x0r_qs_allow_seen
                        nop
                    """.trimIndent(),
                )
            }
    }
}
