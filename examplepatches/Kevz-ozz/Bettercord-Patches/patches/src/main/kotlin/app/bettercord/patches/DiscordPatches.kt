package app.bettercord.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.PatchBuilder
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val INSTANCE = "Lcom/facebook/react/runtime/ReactInstance;"
internal const val LOADER_TASK = "Leq/m;"
internal val discord = Compatibility(
    packageName = "com.discord",
    name = "Discord",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x5865F2,
    targets = listOf(AppTarget(
        version = "359.24 - Stable",
        versionCode = 359024,
        minSdk = 26
    ))
)

/** Section headings in Morphe's patch list. */
internal const val CORE = "Core & Branding"
internal const val CHAT = "Chat & Messages"
internal const val VOICE_MEDIA = "Voice & Media"
internal const val APPEARANCE = "Appearance & Themes"
internal const val SERVERS_PROFILES = "Servers & Profiles"
internal const val PRIVACY = "Privacy"
internal const val ACCOUNT_RISK = "Account Risk (Use at own risk)"
internal const val PLUGINS = CHAT

/** Groups a patch under a heading in Morphe. A patcher without categories just shows a flat list. */
internal fun PatchBuilder<*>.section(name: String) {
    try { category(name) } catch (_: LinkageError) { }
}

/** The runtime version recorded next to the injected prelude, read from bootstrap.js itself. */
private fun runtimeRevision(source: String): String =
    Regex("""const revision\s*=\s*["']([^"']+)["']""").find(source)?.groupValues?.get(1)
        ?: throw PatchException("Bettercord runtime revision missing")

private fun runtimeLabBuild(source: String): String =
    Regex("""const labBuild\s*=\s*["']([^"']+)["']""").find(source)?.groupValues?.get(1).orEmpty()

// Reset per run: Manager can reuse a loaded bundle for multiple selections.
private var pickerSelected = false
private var voiceSelected = false
private var copyBiosSelected = false
private var favouriteAnythingSelected = false
private var freeNitroSelected = false
private var questAgentGuarded = false
private var messageGutterGuarded = false
private val additionalSelections = mutableSetOf<String>()
private val recommendedDefaults = setOf(
    "fixEmbeds", "cleanLinks", "noDelete", "copyCodeBlocks", "messageLinkPreview", "shareAsQuote",
    "viewRaw", "charCounter", "persistentDrafts", "noTyping", "jumpToTop", "partialCopy",
    "copyEmbeds", "revealMaskedLinks", "whoReacted", "tenorGifs",
    "voiceDownload", "unlockStreamQuality", "unlockSoundboard", "voiceVolumeBoost", "voiceSleepTimer",
    "hideUpsells", "appIcons", "nitroThemes",
    "saveMediaAssets", "saveExpressions", "serverEmojiBrowser", "creationDate", "hiddenChannels",
    "favoriteChannels", "recentChannels", "youBarSettings", "experiments", "alwaysDeveloperMode",
    "performanceBoost", "privacyQuickPanel", "achievements", "amoledPreset", "autoMuteNewGuilds",
    "messageHighlight", "wordFilter", "unreadJump", "quickReplies", "invitePreview", "smoothAnimations",
    "cleanUsernames", "guardLeaveGroup", "noBandwidthKick", "timestampBuilder",
    "customWallpaper", "customAddons",
    // #52: 59 additional safe bundledPlugin JS patches (5 native/DEX patches remain opt-in)
    "anonFiles", "staffTag", "removedAlerts", "fullImages", "clickableMentions", "expandBar",
    "hypeSquad", "customIdle", "mutualGroupDMs", "pauseInvites", "quietReplies", "timeoutDuration",
    "cloneExpressions", "dndBanners", "landscapeFull", "localBookmarks", "messageTimestamps",
    "textTransforms", "roleMembers", "noVoiceCancel", "typingNames", "pinDMs", "keywordAlerts",
    "friendInvites", "copyProfileDetails", "showMeYourName", "permissionsViewer", "callTimer",
    "memberCount", "voiceChannelStatus", "startupTimings", "platformIndicators", "readAll",
    "serverInfo", "serverEdit", "gestures", "validUser", "splitMessages", "userNotif",
    "accountSwitcher", "iconPacks", "voiceOptions", "customRPC", "textMacros", "voiceLogger",
    "inAppBranding", "statusPresets", "keepScreenAwake", "spotifyShare", "expandBios",
    "noteIndicators", "callVibration", "quietHours", "chatExport", "localNicknames",
    "userTimezones", "messageReminders", "questRewardsBadge", "imageEditor",
    // #56: chat translation enabled by default
    "translate", "translateOutgoing"
)
private val pluginCategories = mapOf(
    "startupTimings" to CORE, "experiments" to CORE, "alwaysDeveloperMode" to CORE, "performanceBoost" to CORE, "customAddons" to CORE,
    "privacyQuickPanel" to CORE, "youBarSettings" to CORE, "inAppBranding" to CORE, "keepScreenAwake" to CORE,
    "accountSwitcher" to CORE, "statusPresets" to CORE, "customRPC" to CORE, "quietHours" to CORE,
    "voiceDownload" to VOICE_MEDIA, "unlockStreamQuality" to VOICE_MEDIA, "unlockSoundboard" to VOICE_MEDIA,
    "voiceVolumeBoost" to VOICE_MEDIA, "voiceSleepTimer" to VOICE_MEDIA, "voiceOptions" to VOICE_MEDIA,
    "autoVoiceMute" to VOICE_MEDIA, "voiceLogger" to VOICE_MEDIA, "forceKrisp" to VOICE_MEDIA,
    "callConfirm" to VOICE_MEDIA, "callTimer" to VOICE_MEDIA, "callVibration" to VOICE_MEDIA,
    "noVoiceCancel" to VOICE_MEDIA, "fakeDeafen" to VOICE_MEDIA, "listenAlong" to VOICE_MEDIA,
    "unlockSpotifyFree" to VOICE_MEDIA, "openSpotifyInApp" to VOICE_MEDIA, "spotifyShare" to VOICE_MEDIA,
    "voiceChannelStatus" to VOICE_MEDIA, "landscapeFull" to VOICE_MEDIA, "fullImages" to VOICE_MEDIA,
    "autoSpoilerUploads" to VOICE_MEDIA, "saveMediaAssets" to VOICE_MEDIA, "saveExpressions" to VOICE_MEDIA,
    "cloneExpressions" to VOICE_MEDIA, "reverseImageSearch" to VOICE_MEDIA, "noBandwidthKick" to VOICE_MEDIA,
    "hideUpsells" to APPEARANCE, "appIcons" to APPEARANCE, "nitroThemes" to APPEARANCE,
    "iconPacks" to APPEARANCE, "hideCosmetics" to APPEARANCE, "reduceAnimations" to APPEARANCE, "smoothAnimations" to APPEARANCE,
    "customWallpaper" to APPEARANCE,
    "hideSystemMessages" to APPEARANCE, "hideBlocked" to APPEARANCE, "hideAnything" to APPEARANCE,
    "cleanChannels" to APPEARANCE, "cleanComposer" to APPEARANCE, "dndBanners" to APPEARANCE,
    "expandBar" to APPEARANCE, "disableStickerAutopreview" to APPEARANCE,
    "creationDate" to SERVERS_PROFILES, "hiddenChannels" to SERVERS_PROFILES, "favoriteChannels" to SERVERS_PROFILES,
    "recentChannels" to SERVERS_PROFILES, "serverEmojiBrowser" to SERVERS_PROFILES, "serverInfo" to SERVERS_PROFILES,
    "serverEdit" to SERVERS_PROFILES, "memberCount" to SERVERS_PROFILES, "permissionsViewer" to SERVERS_PROFILES,
    "roleMembers" to SERVERS_PROFILES, "staffTag" to SERVERS_PROFILES, "hypeSquad" to SERVERS_PROFILES,
    "guildLurk" to SERVERS_PROFILES, "pinDMs" to SERVERS_PROFILES, "mutualGroupDMs" to SERVERS_PROFILES,
    "friendInvites" to SERVERS_PROFILES, "friendConfirm" to SERVERS_PROFILES, "copyProfileDetails" to SERVERS_PROFILES,
    "expandBios" to SERVERS_PROFILES, "noteIndicators" to SERVERS_PROFILES, "removedAlerts" to SERVERS_PROFILES,
    "userNotif" to SERVERS_PROFILES, "autoMuteNewGuilds" to SERVERS_PROFILES, "pauseInvites" to SERVERS_PROFILES,
    "achievements" to SERVERS_PROFILES, "unreadJump" to SERVERS_PROFILES, "invitePreview" to SERVERS_PROFILES,
    "skipOnboarding" to SERVERS_PROFILES, "quickBlockIgnore" to SERVERS_PROFILES, "silentLeave" to SERVERS_PROFILES,
    "customIdle" to SERVERS_PROFILES, "cleanUsernames" to SERVERS_PROFILES, "localNicknames" to SERVERS_PROFILES,
    "userTimezones" to SERVERS_PROFILES, "guardLeaveGroup" to SERVERS_PROFILES,
    "platformSpoof" to ACCOUNT_RISK, "silentEdit" to ACCOUNT_RISK, "silentDelete" to ACCOUNT_RISK,
    "fastDeleteChannels" to ACCOUNT_RISK
)
private val knownRuntimeFeatures = linkedSetOf(
    // Non-bundledPlugin runtime keys; bundledPlugin auto-registers all 159 bundledPlugin keys below.
    "aiReply", "amoledPreset", "backgroundMedia", "badges", "bulkDelete", "compressUploads",
    "customThemes", "materialYou", "messageHighlight", "noHandsfree", "pastelize", "quests",
    "smoothAnimations", "systemEmoji", "systemFont"
)
/** Turns on a runtime feature from a patch kept in another file. */
internal fun selectRuntimeFeature(key: String) { knownRuntimeFeatures += key; additionalSelections += key }
internal val discordBundleGuard = rawResourcePatch {
    execute { HbcPrivacy.verifyOriginal(get("assets/index.android.bundle")) }
}

private val runtimeAssets = rawResourcePatch {
    dependsOn(discordBundleGuard)
    execute {
        additionalSelections.clear()
        pickerSelected = false
        voiceSelected = false
        copyBiosSelected = false
        favouriteAnythingSelected = false
        freeNitroSelected = false
        questAgentGuarded = false
        messageGutterGuarded = false
    }
    finalize {
        val bootstrap = object {}.javaClass.getResourceAsStream("/bettercord/bootstrap.js")
            ?.bufferedReader()?.use { it.readText() }
            ?: throw PatchException("Bettercord runtime asset missing from bundle")
        val selected = bootstrap.replace(
            "/*__FEATURES__*/{}",
            "{picker:$pickerSelected,voice:$voiceSelected,copyBios:$copyBiosSelected," +
                "favouriteAnything:$favouriteAnythingSelected,freeNitro:$freeNitroSelected," +
                (knownRuntimeFeatures + additionalSelections)
                    .joinToString(",") { "$it:${it in additionalSelections}" } + "}"
        )
        // One main bundle load: the prelude runs inside the existing HBC98 global entry,
        // so RN cannot mark a separate bootstrap bundle ready or flush native calls early.
        // Never write plaintext bootstrap.js into the patched APK's assets/.
        val assetFolder = get("assets/bettercord", false)
        assetFolder.mkdirs()
        java.io.File(assetFolder, "bootstrap.js").delete()
        val injected = HbcPrelude.inject(get("assets/index.android.bundle"), selected)
        val labBuild = runtimeLabBuild(bootstrap)
        val labJson = if (labBuild.isNotEmpty()) ",\"labBuild\":\"$labBuild\"" else ""
        get("assets/bettercord/injection.json", false).writeText(
            "{\"revision\":\"${runtimeRevision(bootstrap)}\"$labJson,\"prefixSize\":${injected.prefixSize}," +
                "\"originalCodeSize\":${injected.originalCodeSize},\"codeOffset\":${injected.codeOffset}}"
        )
    }
}

private object BundleLoader : Fingerprint(
    definingClass = LOADER_TASK,
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lfq/g;"),
    strings = listOf("ReactInstance.loadJSBundle")
)

internal val packagedDiscordBundle = bytecodePatch {
    dependsOn(discordBundleGuard)
    execute {
        val method = BundleLoader.method
        val loader = Fingerprint(
            definingClass = "Lcom/facebook/react/bridge/JSBundleLoader;",
            name = "createAssetLoader",
            parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z")
        ).originalMethod
        if (loader.returnType != "Lcom/facebook/react/bridge/JSBundleLoader;")
            throw PatchException("Asset loader factory ABI changed")
        pinPackagedDiscordBundle(method)
        skipLaunchOtaChecks(Fingerprint(
            definingClass = BUNDLE_UPDATER,
            name = "b",
            returnType = "Ljava/util/concurrent/Future;",
            parameters = listOf("Ls9/z;", "I", "Lmc/f1;", "I")
        ).method)
    }
}

internal const val BUNDLE_UPDATER = "Ls9/z;"
/** Instructions [skipLaunchOtaChecks] adds before Discord's own code, counting the nop its label lands on. */
internal const val OTA_GUARD_SIZE = 4

/**
 * Discord checks for an over-the-air JS bundle every time an activity opens, and after a crash it blocks
 * the first screen until that check (and any download) finishes. Bettercord always runs the packaged bundle
 * (see [pinPackagedDiscordBundle]), so those bundles were downloaded, unpacked and stored for nothing,
 * using network, disk and CPU while Discord starts. Launch checks pass no callback: they now return no
 * Future, which every caller already handles (Discord does the same while a check is running). A check
 * with a callback, such as the developer "check for update and reload" action, runs unchanged.
 * 6 registers, 4 static parameters (Lw6/z, I, Lq9/v, I): v0 is free.
 */
internal fun skipLaunchOtaChecks(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("OTA check has no code")
    if (method.definingClass != BUNDLE_UPDATER || method.parameterTypes.map { it.toString() } != listOf("Ls9/z;", "I", "Lmc/f1;", "I") ||
        method.returnType != "Ljava/util/concurrent/Future;" || implementation.registerCount - 4 < 1)
        throw PatchException("BundleUpdater.checkForUpdate ABI changed")
    requireLowRegisters(method)
    requireUnpatched(method, "bettercord-")
    if (implementation.instructions.take(4).any { it.opcode == Opcode.RETURN_OBJECT })
        throw PatchException("${method.definingClass}->${method.name} already has Bettercord OTA guard")
    method.addInstructions(0, """
        if-nez p2, :bettercord_ota_check
        const/4 v0, 0x0
        return-object v0
        :bettercord_ota_check
        nop
    """)
}

/** Instructions [pinPackagedDiscordBundle] inserts right before JSBundleLoader.loadScript. */
internal const val BUNDLE_PIN_SIZE = 4

internal fun pinPackagedDiscordBundle(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    // Pin JS execution to the inspected packaged bundle, avoiding incompatible OTA cache bundles.
    // In 352.17 ReactInstance.loadJSBundle is inlined into Lum/l;->a: replace the JSBundleLoader
    // register right before loadScript() using the BridgelessReactContext (v8) and scratch v1.
    val code = method.implementation?.instructions?.toList() ?: throw PatchException("Bundle loader has no code")
    val loadAt = code.indexOfFirst { ins ->
        ((ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as?
            com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.let {
            it.definingClass == "Lcom/facebook/react/bridge/JSBundleLoader;" && it.name == "loadScript"
        } == true
    }
    if (loadAt < 0) throw PatchException("JSBundleLoader.loadScript call missing from $LOADER_TASK")
    val loadInsn = code[loadAt] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
    val loaderReg = loadInsn.registerC
    val ctxCast = code.take(loadAt).lastOrNull { ins ->
        ins.opcode == com.android.tools.smali.dexlib2.Opcode.CHECK_CAST &&
            ((ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString() == "Leq/f;")
    } as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
        ?: throw PatchException("BridgelessReactContext register missing from $LOADER_TASK")
    val ctxReg = ctxCast.registerA
    if (loaderReg > 15 || ctxReg > 15) throw PatchException("High registers in $LOADER_TASK")
    if (loaderReg == 1 || ctxReg == 1) throw PatchException("Register v1 collides with scratch register in $LOADER_TASK (loader=v$loaderReg ctx=v$ctxReg)")
    requireUnpatched(method, "assets://index.android.bundle")
    method.addInstructions(loadAt, """
        const-string v$loaderReg, "assets://index.android.bundle"
        const/4 v1, 0x0
        invoke-static {v$ctxReg, v$loaderReg, v1}, Lcom/facebook/react/bridge/JSBundleLoader;->createAssetLoader(Landroid/content/Context;Ljava/lang/String;Z)Lcom/facebook/react/bridge/JSBundleLoader;
        move-result-object v$loaderReg
    """)
}

/** Copies every language file from the bundle into the APK's assets/bettercord/i18n. */
private val i18nAssets = rawResourcePatch {
    execute {
        val index = object {}.javaClass.getResourceAsStream("/bettercord/i18n/index.txt")?.bufferedReader()?.use { it.readText() }
            ?: throw PatchException("Bettercord language list missing from bundle")
        val folder = get("assets/bettercord/i18n", false)
        folder.mkdirs()
        for (code in index.lines().map { it.trim() }.filter { it.isNotEmpty() }) {
            if (!Regex("^[A-Za-z-]{2,10}$").matches(code)) throw PatchException("Bad language code $code")
            val bytes = object {}.javaClass.getResourceAsStream("/bettercord/i18n/$code.json")?.use { it.readBytes() }
                ?: throw PatchException("Bettercord language $code missing from bundle")
            java.io.File(folder, "$code.json").writeBytes(bytes)
        }
    }
}

internal const val LANGUAGES = "Lapp/bettercord/i18n/Languages;"
/** Instructions [languageBridge] adds before Discord's own readAsset code, counting the nop its label lands on. */
internal const val LANGUAGE_BRIDGE_SIZE = 11

/**
 * Bettercord settings languages: assets/bettercord/i18n/<code>.json, read through FileModule.readAsset with a private prefix
 * (readAsset(uri, encoding, promise): p1 is the URI, p3 the Promise). Discord's own readAsset calls fall through.
 * Its own method, like the voice and font bridges: each FileModule method gets at most one Bettercord guard.
 */
internal fun languageBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 4 < 2)
        throw PatchException("FileModule.readAsset ABI changed")
    requireUnpatched(method, "bettercord-")
    requireLowRegisters(method)
    method.addInstructions(0, """
        const-string v0, "bettercord-i18n-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :bettercord_original_asset
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, p3, v0}, $LANGUAGES->dispatch(Ljava/lang/String;${PROMISE}Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :bettercord_original_asset
        return-void
        :bettercord_original_asset
        nop
    """)
}

/** Hidden helper of Bettercord settings: the language files and the bridge that reads them. */
internal val settingsLanguages = bytecodePatch {
    dependsOn(discordBundleGuard, i18nAssets)
    extendWith("extensions/i18n.mpe")
    execute {
        languageBridge(Fingerprint(
            definingClass = FILE_MODULE,
            name = "readAsset",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE)
        ).method)
    }
}

internal const val DIAGNOSTICS = "Lapp/bettercord/diag/Diagnostics;"
/** Instructions [diagnosticsBridge] adds before Discord's own clearFolder code, counting the nop its label lands on. */
internal const val DIAGNOSTICS_BRIDGE_SIZE = 9

/**
 * Lets Bettercord settings read crash reports, the phone's details and Discord's logcat, and preview the crash screen.
 * clearFolder(storageDir, path, promise): p1 is the folder, p2 the path, p3 the Promise. Discord only ever passes "cache"
 * or "documents" as the folder, so a request with the private prefix can't be one of its own. No other Bettercord guard uses it.
 */
internal fun diagnosticsBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 4 < 2)
        throw PatchException("FileModule.clearFolder ABI changed")
    requireUnpatched(method, "bettercord-")
    requireLowRegisters(method)
    method.addInstructions(0, """
        const-string v0, "bettercord-diag-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :bettercord_clear_folder
        invoke-static {p1, p2, p3}, $DIAGNOSTICS->dispatch(Ljava/lang/String;Ljava/lang/String;$PROMISE)Z
        move-result v1
        if-eqz v1, :bettercord_clear_folder
        return-void
        :bettercord_clear_folder
        nop
    """)
}

/** Finds super.onCreate() at the top of MainApplication.onCreate (index 0, or index 1 after move-object/from16 when >16 regs). */
private fun findAppSuperOnCreateIndex(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Int {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("MainApplication.onCreate has no code")
    val idx = insns.take(4).indexOfFirst { ins ->
        (ins.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER ||
            ins.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER_RANGE) &&
            (ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString() ==
            "Landroid/app/Application;->onCreate()V"
    }
    if (idx < 0) throw PatchException("MainApplication.onCreate no longer starts with super.onCreate()")
    return idx
}

/** Inserts an Application.onCreate init call after super.onCreate() and after Diagnostics.init() if already installed. */
internal fun insertAfterAppInit(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, instruction: String) {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("MainApplication.onCreate has no code")
    val superIdx = findAppSuperOnCreateIndex(method)
    val safeInstruction = instruction.replace("invoke-static {p0},", "invoke-static/range {p0 .. p0},")
    val targetMethodRef = safeInstruction.trim().substringAfter("}, ").trim()
    if (insns.take(superIdx + 12).any {
            ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                ?.toString() == targetMethodRef
        }) {
        throw PatchException("${method.definingClass}->${method.name} already invokes $targetMethodRef")
    }
    val afterSuper = superIdx + 1
    val nextRef = (insns.getOrNull(afterSuper) as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
    val index = if (nextRef == "$DIAGNOSTICS->init(Landroid/content/Context;)V") afterSuper + 1 else afterSuper
    method.addInstructions(index, safeInstruction)
}

/** Installs the crash catcher right after Application.onCreate's super call, before Discord starts anything else. */
internal fun readDiagnostics(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("MainApplication.onCreate has no code")
    val superIdx = findAppSuperOnCreateIndex(method)
    val initRef = "$DIAGNOSTICS->init(Landroid/content/Context;)V"
    if (insns.take(superIdx + 4).any {
            ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                ?.toString() == initRef
        }) {
        throw PatchException("${method.definingClass}->${method.name} already invokes $initRef")
    }
    method.addInstructions(superIdx + 1, "invoke-static/range {p0 .. p0}, $initRef")
}

/** Registers isolated :bettercord_restart trampoline Activity for BAL-safe cold restarts. */
internal val diagnosticsRestartManifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? org.w3c.dom.Element ?: return@use
            val acts = application.getElementsByTagName("activity")
            var exists = false
            for (i in 0 until acts.length) {
                val el = acts.item(i) as org.w3c.dom.Element
                if (el.getAttribute("android:name") == "app.bettercord.diag.RestartActivity") { exists = true; break }
            }
            if (!exists) {
                val act = manifest.createElement("activity")
                act.setAttribute("android:name", "app.bettercord.diag.RestartActivity")
                act.setAttribute("android:process", ":bettercord_restart")
                act.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                act.setAttribute("android:excludeFromRecents", "true")
                act.setAttribute("android:exported", "false")
                act.setAttribute("android:noHistory", "true")
                application.appendChild(act)
            }
            val root = manifest.documentElement
            val queriesNodes = root.getElementsByTagName("queries")
            val queriesEl = if (queriesNodes.length > 0) queriesNodes.item(0) as org.w3c.dom.Element
            else manifest.createElement("queries").also { root.insertBefore(it, application) }
            val pkgNodes = queriesEl.getElementsByTagName("package")
            var hasMorpheQuery = false
            for (i in 0 until pkgNodes.length) {
                val el = pkgNodes.item(i) as? org.w3c.dom.Element
                if (el?.getAttribute("android:name") == "app.morphe.manager") { hasMorpheQuery = true; break }
            }
            if (!hasMorpheQuery) {
                val p = manifest.createElement("package")
                p.setAttribute("android:name", "app.morphe.manager")
                queriesEl.appendChild(p)
            }
        }
    }
}

/** Hidden helper of Bettercord settings: the crash screen and the bridge to troubleshooting logs. */
internal val diagnostics = bytecodePatch {
    dependsOn(discordBundleGuard, diagnosticsRestartManifest)
    extendWith("extensions/diag.mpe")
    execute {
        diagnosticsBridge(fingerprintMethod(FILE_MODULE, "clearFolder", "V", listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE)))
        readDiagnostics(fingerprintMethod("Lcom/discord/MainApplication;", "onCreate", "V"))
        // Pause GIF animations during ChatListView fast flings (#27) when performanceBoost + perfPauseScrollGifs are ON.
        val scrollMethod = fingerprintMethod("Lbc/u0;", "a", "V", listOf("Landroidx/recyclerview/widget/RecyclerView;", "I"))
        requireLowRegisters(scrollMethod)
        requireUnpatched(scrollMethod, "ScrollPerf")
        scrollMethod.addInstructions(0, "invoke-static {p1, p2}, Lapp/bettercord/diag/ScrollPerf;->onScrollStateChanged(Ljava/lang/Object;I)V")

        val draweeMethod = Fingerprint(
            definingClass = "Lir/a;",
            name = "N",
            returnType = "V",
            parameters = listOf(
                "Lcom/facebook/drawee/view/SimpleDraweeView;",
                "Ljava/lang/String;",
                "Ljava/lang/Boolean;",
                "Ljava/lang/Boolean;",
                "Lrm/h;",
                "Ljava/lang/Integer;",
                "Ljava/lang/Integer;",
                "Ljava/lang/String;"
            )
        ).method
        requireUnpatched(draweeMethod, "ScrollPerf")
        val draweeInsns = draweeMethod.implementation?.instructions?.toList()
            ?: throw PatchException("Lfo/a;->C has no code")
        val autoPlayIdx = draweeInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.IPUT_BOOLEAN &&
                ((ins as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)?.let {
                    it.definingClass == "Lrm/f;" && it.name == "g"
                } == true
        }
        if (autoPlayIdx < 0) throw PatchException("Lfo/a;->C autoPlay field Lpm/f;->g missing")
        val reg = (draweeInsns[autoPlayIdx] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA
        if (reg > 15) throw PatchException("Lfo/a;->C autoPlay register $reg > 15")
        draweeMethod.addInstructions(autoPlayIdx, """
            invoke-static {v$reg}, Lapp/bettercord/diag/ScrollPerf;->shouldAutoPlay(Z)Z
            move-result v$reg
        """)
    }
}

/**
 * Android 14-17 (API 34-37) screenshare ForegroundService fix:
 * Discord's SCREEN_SHARE permission check (Laf/g;->invoke) demands RECORD_AUDIO alongside
 * FOREGROUND_SERVICE_MEDIA_PROJECTION before starting ForegroundService. Removing that redundant
 * RECORD_AUDIO pre-gate lets Landroidx/core/view/f1;->v fall back cleanly to MEDIA_PROJECTION (32).
 */
private val screenshareForegroundServiceFix = bytecodePatch {
    execute {
        val method = Fingerprint(
            definingClass = "Lgc/a0;",
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;"),
            strings = listOf(
                "android.permission.FOREGROUND_SERVICE_MICROPHONE",
                "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION",
                "android.permission.RECORD_AUDIO"
            )
        ).methodOrNull
        if (method == null) {
            java.util.logging.Logger.getLogger("Bettercord").warning(
                "screenshareForegroundServiceFix target Lgj/d;->invoke not matched; skipping optional screenshare FGS workaround"
            )
            return@execute
        }
        val insns = method.implementation?.instructions?.toList()
        if (insns == null) {
            java.util.logging.Logger.getLogger("Bettercord").warning("Lgj/d;->invoke has no implementation; skipping")
            return@execute
        }
        val mpIndex = insns.indexOfFirst {
            (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((it as ReferenceInstruction).reference as? StringReference)?.string ==
                "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION"
        }
        if (mpIndex < 0) {
            java.util.logging.Logger.getLogger("Bettercord").warning("SCREEN_SHARE MEDIA_PROJECTION string not found in Lgj/d; skipping")
            return@execute
        }
        val recIndex = (mpIndex + 1 until minOf(mpIndex + 6, insns.size)).firstOrNull { idx ->
            val insn = insns[idx]
            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((insn as ReferenceInstruction).reference as? StringReference)?.string ==
                "android.permission.RECORD_AUDIO"
        }
        if (recIndex == null) {
            java.util.logging.Logger.getLogger("Bettercord").warning("SCREEN_SHARE RECORD_AUDIO string not found next to MEDIA_PROJECTION in Lgj/d; skipping")
            return@execute
        }
        val orig = insns[recIndex]
        val reg = (orig as OneRegisterInstruction).registerA
        val op = if (orig.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
        if (orig.opcode != Opcode.CONST_STRING_JUMBO && reg > 15) {
            throw PatchException("SCREEN_SHARE RECORD_AUDIO register v$reg > 15 in Lgj/d")
        }
        method.replaceInstruction(recIndex, "$op v$reg, \"android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION\"")
    }
}

internal val biometricManifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val application = root.getElementsByTagName("application").item(0)
            val needed = listOf("android.permission.USE_BIOMETRIC", "android.permission.USE_FINGERPRINT")
            val permissions = manifest.getElementsByTagName("uses-permission")
            val existing = mutableSetOf<String>()
            for (i in 0 until permissions.length) {
                existing.add((permissions.item(i) as org.w3c.dom.Element).getAttribute("android:name"))
            }
            for (perm in needed) {
                if (perm !in existing) {
                    val el = manifest.createElement("uses-permission")
                    el.setAttribute("android:name", perm)
                    root.insertBefore(el, application)
                }
            }
        }
    }
}

@Suppress("unused")
val bettercordSettings = bytecodePatch(
    name = "Bettercord settings",
    description = "Adds Bettercord to Discord's settings, where you turn each feature on or off, in your language. Needed by every feature."
) {
    compatibleWith(discord)
    section(CORE)
    dependsOn(runtimeAssets, packagedDiscordBundle, passkeyErrorHint, settingsLanguages, diagnostics, screenshareForegroundServiceFix, biometricManifest)
}



@Suppress("unused")
val fileSizeOnPicker = rawResourcePatch(
    name = "Show file sizes when attaching",
    description = "Photos and videos in the picker show their size."
) {
    compatibleWith(discord)
    section(VOICE_MEDIA)
    dependsOn(bettercordSettings)
    execute { pickerSelected = true }
}

@Suppress("unused")
val anonymousFileNames = bundledPlugin("anonFiles", "Anonymous file names",
    "Files you send get a random name instead of the one on your phone. Based on Anonymous File Names by k1ng_op.")

@Suppress("unused")
val staffTags = bundledPlugin("staffTag", "Show owner and mod tags",
    "Shows an Owner, Admin, Manager or Mod tag next to people's names in chat. Based on StaffTag by mwittrien.")

@Suppress("unused")
val removedConnectionAlerts = bundledPlugin("removedAlerts", "Alert when you're removed",
    "Get a heads-up when a friend unfriends you, or a server kicks or bans you. Based on RemovedConnectionAlerts by iyu46.")

@Suppress("unused")
val fullQualityImages = bundledPlugin("fullImages", "Load full-quality images",
    "Pictures in chat and full screen load as uploaded, not as Discord's smaller, compressed copy, and profile pictures stay sharp. Based on Uncompressed Discord Images by Knewest and HighResProfileImages by Kawtious.")

@Suppress("unused")
val alwaysTrust = bundledPlugin("alwaysTrust", "Always trust links and files",
    "Opens links and files without Discord's \"Are you sure?\" warnings. Based on AlwaysTrust by zt and Trwy.")

@Suppress("unused")
val noConfirmPin = bundledPlugin("noConfirmPin", "Skip pin confirmation",
    "Pins and unpins messages without asking first. Based on NoConfirmPin by Skamt.")

@Suppress("unused")
val clickableMentions = bundledPlugin("clickableMentions", "Tap mentions to open profiles",
    "Tap an @mention in the message bar to see who it is. Based on ClickableMentions by mwittrien.")

@Suppress("unused")
val expandBar = bundledPlugin("expandBar", "Expand the message bar",
    "Adds a button to the top right of the message bar that opens it up tall, so you can see much more of what you're typing.")

@Suppress("unused")
val silentLeave = bundledPlugin("silentLeave", "Leave group DMs silently",
    "Leave group DMs without the \"left the group\" message. Based on SilentLeave by coder.gg.")

@Suppress("unused")
val silentEdit = bundledPlugin("silentEdit", "Edit without \"(edited)\"",
    "Account risk: Edit a message without the \"(edited)\" tag by re-sending and deleting the old one (extra API calls; latest message only).")

@Suppress("unused")
val silentDelete = bundledPlugin("silentDelete", "Delete without a trace",
    "Account risk: Blanks your message before deleting it, creating extra rapid API calls per delete.")

@Suppress("unused")
val localEdit = bundledPlugin("localEdit", "Edit messages on this phone",
    "Hold any message and change how it reads to you. Only you see the change.")

@Suppress("unused")
val hypeSquad = bundledPlugin("hypeSquad", "HypeSquad house",
    "Join or leave a HypeSquad house (Bravery, Brilliance or Balance) from Bettercord settings. Discord limits how often you can change house.")

@Suppress("unused")
val customIdle = bundledPlugin("customIdle", "Custom idle time",
    "Choose how long Discord waits before setting you to Idle, or never. Discord's own time is 10 minutes.")

@Suppress("unused")
val mutualGroupDMs = bundledPlugin("mutualGroupDMs", "Mutual group DMs",
    "Profiles show the group DMs you share with that person.")

@Suppress("unused")
val fastDeleteChannels = bundledPlugin("fastDeleteChannels", "Fast delete channels",
    "Account risk: Delete a channel without confirmation or from its hold menu. Needs Manage Channels. Permanent, no undo.")

@Suppress("unused")
val pauseInvites = bundledPlugin("pauseInvites", "Pause invites",
    "Hold a server's icon to pause its invites until you resume them, to stop a raid. Needs Manage Server.")

@Suppress("unused")
val platformSpoof = bundledPlugin("platformSpoof", "Platform & device spoof",
    "Account risk: Spoofs Gateway IDENTIFY and REST X-Super-Properties as Galaxy S24, Pixel, iOS, Desktop, Web, Console or custom JSON. Violates Discord ToS; use at your own risk.")

@Suppress("unused")
val guildLurk = bundledPlugin("guildLurk", "Preview servers without joining",
    "Open a server from its ID or invite link and read it without joining. Based on GuildLurk by fshin.")

@Suppress("unused")
val quietReplies = bundledPlugin("quietReplies", "Reply without pinging",
    "Replies start with the ping off, so nobody gets pinged unless you turn it on.")

@Suppress("unused")
val viewRaw = bundledPlugin("viewRaw", "View raw data",
    "Hold a message, channel, server, person or role to read its raw data as JSON and copy it. Email and phone number are left out.")

@Suppress("unused")
val showTimeoutDuration = bundledPlugin("timeoutDuration", "Show timeout duration",
    "A tag next to timed-out people says how long until they can talk again. Based on ShowTimeoutDuration by Ven.")

@Suppress("unused")
val voiceDownload = bundledPlugin("voiceDownload", "Download voice messages",
    "A Download button under each voice message saves it to your phone. Based on VoiceDownload by puv.")

@Suppress("unused")
val cloneExpressions = bundledPlugin("cloneExpressions", "Clone emojis and stickers",
    "Tap a custom emoji or sticker in chat to add it to one of your servers. Based on ExpressionCloner by Ven.")

@Suppress("unused")
val dndBanners = bundledPlugin("dndBanners", "Banners in Do Not Disturb",
    "New messages still pop up at the top while you're on Do Not Disturb, without a sound.")

@Suppress("unused")
val landscapeFull = bundledPlugin("landscapeFull", "Full-screen chat in landscape",
    "Chat fills the screen sideways. Swipe from the left for servers and channels.")

@Suppress("unused")
val cleanLinks = bundledPlugin("cleanLinks", "Clean tracking links",
    "Strips tracking parameters like utm_*, fbclid, igsh and YouTube/Spotify si tokens when sending, copying or opening links.")

@Suppress("unused")
val hideUpsells = bundledPlugin("hideUpsells", "Hide Nitro and Shop upsells",
    "Hides pop-up Nitro prompts, Shop banners, Super Reaction sheets and emoji search upsells.")

@Suppress("unused")
val localBookmarks = bundledPlugin("localBookmarks", "Local message bookmarks",
    "Save unlimited messages on this phone from any message menu, search them and jump back later with no Nitro required.")

@Suppress("unused")
val partialCopy = bundledPlugin("partialCopy", "Selective copy and quote",
    "Select and copy part of any message, or quote it into your draft or clipboard from its hold menu.")

@Suppress("unused")
val callConfirm = bundledPlugin("callConfirm", "Confirm before calling",
    "Asks before starting voice or video calls so you never dial by accident, or skips Discord's call prompt.")

@Suppress("unused")
val silentMessages = bundledPlugin("silentMessages", "Send silent messages",
    "Sends messages silently without push notifications (@silent), with a quick toggle option.")

@Suppress("unused")
val messageTimestamps = bundledPlugin("messageTimestamps", "Exact message timestamps",
    "Shows seconds in message timestamps and exact edit times next to edited messages.")

@Suppress("unused")
val bypassGates = bundledPlugin("bypassGates", "Bypass NSFW and spoiler gates",
    "Auto-reveals blurred spoilers and bypasses client-side NSFW channel and sensitive media gates.")

@Suppress("unused")
val textTransforms = bundledPlugin("textTransforms", "Quick text transforms",
    "Transform messages or drafts into mock case, letter spoilers, l33tspeak, uppercase, or code blocks.")

@Suppress("unused")
val hideCosmetics = bundledPlugin("hideCosmetics", "Hide profile cosmetics",
    "Hide avatar decorations, profile effects, nameplates, and server clan tags across chat and profiles.")

@Suppress("unused")
val saveMediaAssets = bundledPlugin("saveMediaAssets", "Save avatars and server icons",
    "Download or copy high-resolution user avatars, banners, and server icons from profile and server menus.")

@Suppress("unused")
val roleMembers = bundledPlugin("roleMembers", "Role info and member viewer",
    "Tap any role on a profile to view its color hex, ID, mention, and cached server members with that role.")

@Suppress("unused")
val reduceAnimations = bundledPlugin("reduceAnimations", "Reduce chat animations",
    "Disables heavy super reaction burst animations and custom animated typing indicators.")

@Suppress("unused")
val externalBrowser = bundledPlugin("externalBrowser", "Always open links externally",
    "Opens all web links directly in your default browser instead of Discord's in-app browser.")

@Suppress("unused")
val unlockStreamQuality = bundledPlugin("unlockStreamQuality", "Unlock 1080p/60fps streaming",
    "Client-only: Unlocks client stream quality controls (up to 1080p/60fps) and applies the Android 14-17 screenshare ForegroundService fix. Server-side Nitro caps may still apply.")

@Suppress("unused")
val unlockSpotifyFree = bundledPlugin("unlockSpotifyFree", "Unlock Spotify free features",
    "Client-only: Bypasses Spotify Premium checks inside Discord and falls back to launching tracks directly in your Spotify app.")

@Suppress("unused")
val noVoiceCancel = bundledPlugin("noVoiceCancel", "Prevent voice note cancel",
    "Stops accidental gesture slips or switching apps from cancelling a voice message recording.")

@Suppress("unused")
val unlockSoundboard = bundledPlugin("unlockSoundboard", "Unlock soundboard sounds",
    "Client-only: Unlocks cross-server soundboard buttons & previews with local audio download/send fallback when Nitro is required.")

@Suppress("unused")
val whoReacted = bundledPlugin("whoReacted", "Detailed message reactors",
    "Adds a View all reactors sheet to message hold menus that auto-loads reactors with one-tap ID copying.")

@Suppress("unused")
val bypassSlowmode = bundledPlugin("bypassSlowmode", "Bypass client slowmode lock",
    "Unlocks the message composer during slowmode and auto-queues early messages to send the instant slowmode ends.")

@Suppress("unused")
val typingNames = bundledPlugin("typingNames", "Full typing usernames",
    "Shows full usernames and exact counts in the typing indicator bar instead of \"Several people are typing...\".")

@Suppress("unused")
val hideSystemMessages = bundledPlugin("hideSystemMessages", "Hide system messages",
    "Filters noisy join, boost, pin, thread creation, and poll result system notices from chat.")

@Suppress("unused")
val quickBlockIgnore = bundledPlugin("quickBlockIgnore", "Skip block/ignore confirmation",
    "Skips Discord's multi-step confirmation sheets for instant one-tap blocking and ignoring.")

@Suppress("unused")
val skipOnboarding = bundledPlugin("skipOnboarding", "Skip server onboarding",
    "Automatically dismisses mandatory multi-page server onboarding quizzes when opening Community servers.")

@Suppress("unused")
val alwaysDeveloperMode = bundledPlugin("alwaysDeveloperMode", "Enhanced Developer Mode",
    "Keeps Developer Mode enabled everywhere and adds quick Copy Mention and Copy Link + ID actions to hold menus.")

@Suppress("unused")
val disableStickerAutopreview = bundledPlugin("disableStickerAutopreview", "Freeze animated stickers",
    "Stops looping animated stickers in chat until you tap them, saving battery and reducing visual clutter.")

@Suppress("unused")
val performanceBoost = bundledPlugin("performanceBoost", "Performance & Speed Booster",
    "Stops scroll-time impression/telemetry trackers, pauses idle animated media, trims image cache, and suppresses nag surveys.")

@Suppress("unused")
val pinDMs = bundledPlugin("pinDMs", "Pin DMs to top",
    "Pin favorite direct messages and group DMs to the top of your Direct Messages list.")

@Suppress("unused")
val creationDate = bundledPlugin("creationDate", "Account & server creation dates",
    "Shows exact creation dates and ages decoded from Discord Snowflakes on user profiles and server menus.")

@Suppress("unused")
val copyEmbeds = bundledPlugin("copyEmbeds", "Copy bot & webhook embeds",
    "Adds a Copy Embed action to message hold menus to copy formatted embed titles, fields, descriptions, and links.")

@Suppress("unused")
val revealMaskedLinks = bundledPlugin("revealMaskedLinks", "Reveal masked links",
    "Appends the real destination domain next to disguised Markdown links in chat to prevent phishing and rickrolls.")

@Suppress("unused")
val confirmReactions = bundledPlugin("confirmReactions", "Confirm before reacting",
    "Asks before adding reactions on older messages or tap-reactions so scrolling never adds accidental reactions.")

@Suppress("unused")
val keywordAlerts = bundledPlugin("keywordAlerts", "Local keyword highlights",
    "Highlights messages matching custom keywords or phrases locally in chat and notifies you without needing an @mention.")

@Suppress("unused")
val cleanComposer = bundledPlugin("cleanComposer", "Clean chat input buttons",
    "Individually hide the Gift Nitro, Apps/Commands, or Voice Message buttons from the message composer bar.")

@Suppress("unused")
val friendInvites = bundledPlugin("friendInvites", "Direct friend invite links",
    "Create, share, and revoke direct discord.gg friend invite links straight from Bettercord settings.")

@Suppress("unused")
val quoteForward = bundledPlugin("quoteForward", "Quote & forward anywhere",
    "Forward any message (text, attachments, embeds, and attribution) to any DM or channel, bypassing forward restrictions.")

@Suppress("unused")
val copyProfileDetails = bundledPlugin("copyProfileDetails", "Copy profile info & connections",
    "One-tap copy sheet on user profiles for bio, display name, pronouns, status, and linked platform accounts.")

@Suppress("unused")
val friendConfirm = bundledPlugin("friendConfirm", "Unfriend & request guard",
    "Configure extra confirmation before removing friends or enable one-tap friend request cleanup.")

@Suppress("unused")
val showMeYourName = bundledPlugin("showMeYourName", "Show me your name",
    "Displays @username next to display names and server nicknames in chat messages.")

@Suppress("unused")
val permissionsViewer = bundledPlugin("permissionsViewer", "Permissions viewer",
    "Hold any server, channel, or user profile to inspect all resolved Discord permissions and role sources.")

@Suppress("unused")
val reverseImageSearch = bundledPlugin("reverseImageSearch", "Reverse image search",
    "Hold any image, sticker, or profile avatar to search it instantly in Google Lens, SauceNAO, TinEye, IQDB, or Yandex.")

@Suppress("unused")
val callTimer = bundledPlugin("callTimer", "Live voice call timer",
    "Shows an always-visible live elapsed call duration timer in voice channels and call headers.")

@Suppress("unused")
val memberCount = bundledPlugin("memberCount", "Server member & online count",
    "Displays live online and total member counts in server menus and headers using GuildMemberCountStore.")

@Suppress("unused")
val voiceChannelStatus = bundledPlugin("voiceChannelStatus", "Voice channel status editor",
    "View, edit, or clear Voice Channel Status text from mobile voice panels and channel hold menus.")

@Suppress("unused")
val openSpotifyInApp = bundledPlugin("openSpotifyInApp", "Open Spotify links in app",
    "Routes open.spotify.com links directly into the native Spotify Android app via spotify: URIs.")

@Suppress("unused")
val startupTimings = bundledPlugin("startupTimings", "Startup & memory profiler",
    "Surfaces measured Discord cold-start phase timings, live Hermes JS heap stats, and one-tap cache trimming.")

@Suppress("unused")
val copyBios = rawResourcePatch(
    name = "Copy profile bios",
    description = "Hold a bio to select and copy it."
) {
    compatibleWith(discord)
    section(SERVERS_PROFILES)
    dependsOn(bettercordSettings)
    execute { copyBiosSelected = true }
}

@Suppress("unused")
val cleanChannels = bundledPlugin("cleanChannels", "Clean channel names",
    "Removes emoji and symbols from channel names, and can show spaces instead of dashes.")

@Suppress("unused")
val favouriteAnything = rawResourcePatch(
    name = "Favourite any image or video",
    description = "Star any image or video to keep it in your GIF favourites."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(bettercordSettings)
    execute { favouriteAnythingSelected = true }
}

@Suppress("unused")
val freeNitro = rawResourcePatch(
    name = "Send Nitro stickers and emojis as links",
    description = "Client-only: Sends Nitro emojis and stickers as image links instead of real server-entitled Nitro reactions."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(bettercordSettings)
    execute { freeNitroSelected = true }
}

@Suppress("unused")
val customVoiceMessages = bytecodePatch(
    name = "Send audio as voice messages",
    description = "Audio files are sent as voice messages. Android 10 or newer.",
    default = false,
) {
    compatibleWith(discord)
    section(VOICE_MEDIA)
    dependsOn(bettercordSettings)
    extendWith("extensions/voice.mpe")
    execute {
        voiceSelected = true
        voiceBridge(Fingerprint(
            definingClass = FILE_MODULE,
            name = "getSize",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", PROMISE)
        ).method)
    }
}

internal const val FILE_MODULE = "Lcom/discord/file_manager/FileModule;"
internal const val PROMISE = "Lcom/facebook/react/bridge/Promise;"
/** Instructions [voiceBridge] adds before Discord's own getSize code, counting the nop its label lands on. */
internal const val VOICE_BRIDGE_SIZE = 11

/**
 * Existing TurboModule schemas cannot expose arbitrary new ReactMethod functions, so voice messages
 * dispatch a private URI prefix through getSize's Promise; normal size requests fall through.
 *
 * Each Discord method gets at most one Bettercord prefix. Morphe re-encodes an earlier prefix's branches
 * when a second one is inserted in front of it, and in 1.5.0 that left getSize's branches pointing
 * into the middle of an instruction: Android rejected FileModule and Discord froze on its icon.
 */
internal fun voiceBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if ((method.implementation?.registerCount ?: 0) - 3 < 2)
        throw PatchException("File bridge no longer has two safe scratch registers")
    requireUnpatched(method, "bettercord-")
    requireLowRegisters(method)
    method.addInstructions(0, """
        const-string v0, "bettercord-voice-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :bettercord_original_size
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, p2, v0}, Lapp/bettercord/extension/VoiceProcessor;->dispatch(Ljava/lang/String;${PROMISE}Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :bettercord_original_size
        return-void
        :bettercord_original_size
        nop
    """)
}

internal const val MEDIA_COMPRESSOR = "Lapp/bettercord/compress/MediaCompressor;"
/** Instructions [compressBridge] adds before Discord's own removeFile code, counting the nop its label lands on. */
internal const val COMPRESS_BRIDGE_SIZE = 11

/**
 * Compress big files shrinks photos and audio natively. removeFile(storageDir, path, promise) is the one FileModule
 * Promise method no other Bettercord feature guards: p1 carries the private prefix and the request, p3 is the Promise.
 * Discord never passes a "bettercord-compress-v1:" folder, so its own calls fall straight through.
 */
internal fun compressBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 4 < 2)
        throw PatchException("FileModule.removeFile ABI changed")
    requireUnpatched(method, "bettercord-")
    requireLowRegisters(method)
    method.addInstructions(0, """
        const-string v0, "bettercord-compress-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :bettercord_original_remove
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, p3, v0}, $MEDIA_COMPRESSOR->dispatch(Ljava/lang/String;${PROMISE}Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :bettercord_original_remove
        return-void
        :bettercord_original_remove
        nop
    """)
}

/** Fails if more than 16 registers exist, because 4-bit p0..pN references only encode register indices 0..15. */
internal fun requireLowRegisters(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val count = method.implementation?.registerCount ?: 0
    if (count > 16) throw PatchException("${method.definingClass}->${method.name} uses $count registers (>16); 4-bit parameter instructions require <=16")
}

/** Resolves a method by exact [Fingerprint] attributes, throwing [PatchException] if missing. */
internal fun app.morphe.patcher.patch.BytecodePatchContext.fingerprintMethod(
    definingClass: String,
    name: String,
    returnType: String,
    parameters: List<String>? = null,
    strings: List<String>? = null
): app.morphe.patcher.util.proxy.mutableTypes.MutableMethod = Fingerprint(
    definingClass = definingClass,
    name = name,
    returnType = returnType,
    parameters = parameters,
    strings = strings
).method

/** Fails the patch, instead of freezing Discord, if the method has no code or another Bettercord prefix already sits in it. */
internal fun requireUnpatched(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, marker: String, targetRef: String? = null) {
    val insns = method.implementation?.instructions
        ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")
    val strings = insns.mapNotNull {
        ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
    }
    val calls = insns.mapNotNull {
        ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.toString()
    }
    if (strings.any { it.startsWith(marker) } ||
        calls.any { it.startsWith("Lapp/bettercord/") || (targetRef != null && it.startsWith(targetRef)) })
        throw PatchException("${method.definingClass}->${method.name} already has a Bettercord guard; each method may only get one")
}

// Each feature is its own selectable patch, bundled offline in the Bettercord runtime.
private fun bundledPlugin(key: String, title: String, summary: String): app.morphe.patcher.patch.RawResourcePatch {
    knownRuntimeFeatures += key
    return rawResourcePatch(
        name = title,
        description = summary,
        default = key in recommendedDefaults,
    ) {
        compatibleWith(discord)
        section(pluginCategories[key] ?: CHAT)
        dependsOn(bettercordSettings)
        execute { additionalSelections += key }
    }
}

@Suppress("unused")
val compressUploads = bytecodePatch(
    name = "Compress big files",
    description = "Photos, videos and audio over Discord's file size limit are made smaller to fit as you send them, instead of being refused."
) {
    compatibleWith(discord)
    section(VOICE_MEDIA)
    dependsOn(bettercordSettings)
    extendWith("extensions/compress.mpe")
    execute {
        additionalSelections += "compressUploads"
        compressBridge(Fingerprint(
            definingClass = FILE_MODULE,
            name = "removeFile",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE)
        ).method)
    }
}

@Suppress("unused")
val noTyping = bundledPlugin("noTyping", "Hide typing indicator", "Others won't see when you're typing. You still see when they are.")

@Suppress("unused")
val fakeDeafen = bundledPlugin("fakeDeafen", "Fake deafen", "Look deafened in a call while you can still hear. Choose whether your mic stays muted.")

@Suppress("unused")
val quickDelete = bundledPlugin("quickDelete", "Skip delete confirmation", "Messages and link previews are removed right away, with no \"Are you sure?\". It can't be undone.")

@Suppress("unused")
val noDelete = bundledPlugin("noDelete", "Keep deleted messages", "Deleted messages stay in chat, outlined in red, and edited messages show what they said before. Can be kept after restarting.")

@Suppress("unused")
val jumpToTop = bundledPlugin("jumpToTop", "Jump to first message", "A button to go straight to the start of a chat, channel or thread.")

@Suppress("unused")
val hiddenChannels = bundledPlugin("hiddenChannels", "Show hidden channels", "Channels you can't open appear with a lock. Only their name and dates show, not messages.")

internal const val REPLY_PREVIEW = "Lcom/discord/chat/presentation/message/MessageViewReplyPreview;"
internal const val REPLY_LAMBDA_CLASS = "Lbd/s0;"
internal const val REPLY_BINDING = "Lmb/d0;"
internal const val BRIDGE_MESSAGE = "Lcom/discord/chat/bridge/Message;"
/** Instructions [pastelReplyText] adds at index 0 of [REPLY_LAMBDA_CLASS]->invoke, counting the nop its label lands on. */
internal const val PASTEL_REPLY_GUARD_SIZE = 27

/**
 * Discord's reply preview paints the quoted text in one theme color, set once when the view is made, and
 * never reads the message's textColor, so Pastelize's "Color message text" never reached replies (#45).
 * In 357.17 R8 merged the reply text lambda into [REPLY_LAMBDA_CLASS]->invoke (case 14): running at index 0
 * when `d == 14` (`v` is [BRIDGE_MESSAGE], `i` is [REPLY_PREVIEW]), this sets `replyText` (`O`) to the replied
 * message's `textColor`, or Discord's theme default when null, using only `v0-v2` before Discord overwrites them.
 */
internal fun pastelReplyText(
    method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    themeManager: String = "Lel/m0;",
    themeClass: String = "Lel/i;",
) {
    val implementation = method.implementation ?: throw PatchException("Reply preview text has no code")
    if (method.definingClass != REPLY_LAMBDA_CLASS || method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Object;") ||
        method.returnType != "Ljava/lang/Object;" || implementation.registerCount < 16)
        throw PatchException("MessageViewReplyPreview reply text ABI changed")
    requireUnpatched(method, "bettercord_")
    if (implementation.instructions.take(15).any {
            ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                ?.toString() == "$BRIDGE_MESSAGE->getTextColor()Ljava/lang/Integer;"
        }) {
        throw PatchException("${method.definingClass}->${method.name} already has Bettercord reply text guard")
    }
    val instrs = implementation.instructions.toList()
    var bindingFieldName = ""
    var contentFieldName = ""
    for (i in instrs.indices) {
        val ref = (instrs[i] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference ?: continue
        if (bindingFieldName.isEmpty() && ref.definingClass == REPLY_PREVIEW && ref.type == REPLY_BINDING) {
            bindingFieldName = ref.name
        } else if (bindingFieldName.isNotEmpty() && contentFieldName.isEmpty() && ref.definingClass == REPLY_BINDING && ref.type == "Ljava/lang/Object;") {
            val nextType = ((instrs.getOrNull(i + 1) as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type
            if (nextType == "Lcom/discord/chat/presentation/message/view/MessageContentView;") {
                contentFieldName = ref.name
                break
            }
        }
    }
    if (bindingFieldName.isEmpty() || contentFieldName.isEmpty()) {
        throw PatchException("MessageViewReplyPreview reply binding fields not found in ${method.definingClass}->${method.name} (binding='$bindingFieldName', content='$contentFieldName')")
    }
    method.addInstructions(0, """
        move-object/from16 v0, p0
        iget v1, v0, $REPLY_LAMBDA_CLASS->d:I
        const/16 v2, 0x12
        if-ne v1, v2, :bettercord_reply_text
        iget-object v2, v0, $REPLY_LAMBDA_CLASS->v:Ljava/lang/Object;
        instance-of v1, v2, $BRIDGE_MESSAGE
        if-eqz v1, :bettercord_reply_text
        check-cast v2, $BRIDGE_MESSAGE
        invoke-virtual {v2}, $BRIDGE_MESSAGE->getTextColor()Ljava/lang/Integer;
        move-result-object v1
        if-nez v1, :bettercord_reply_color
        invoke-static {}, $themeManager->a()$themeClass
        move-result-object v1
        invoke-virtual {v1}, $themeClass->F()I
        move-result v1
        goto :bettercord_reply_set
        :bettercord_reply_color
        invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I
        move-result v1
        :bettercord_reply_set
        iget-object v0, v0, $REPLY_LAMBDA_CLASS->i:Ljava/lang/Object;
        instance-of v2, v0, $REPLY_PREVIEW
        if-eqz v2, :bettercord_reply_text
        check-cast v0, $REPLY_PREVIEW
        iget-object v0, v0, $REPLY_PREVIEW->$bindingFieldName:$REPLY_BINDING
        iget-object v0, v0, $REPLY_BINDING->$contentFieldName:Ljava/lang/Object;
        check-cast v0, Lcom/discord/chat/presentation/message/view/MessageContentView;
        invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V
        :bettercord_reply_text
        nop
    """)
}

@Suppress("unused")
val pastelize = bytecodePatch(
    name = "Pastel name colors",
    description = "Names without a role color get a soft pastel one.",
    default = false,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(bettercordSettings)
    execute {
        additionalSelections += "pastelize"
        var themeManager: String? = null
        var themeClass: String? = null
        classDefForEach { cls ->
            val hasInit = cls.methods.any { m ->
                m.name == "b" && m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf("Lcom/discord/MainApplication;")
            }
            if (hasInit) {
                val getter = cls.methods.firstOrNull { m ->
                    m.name == "a" && m.parameterTypes.isEmpty() && m.returnType.startsWith("L") && m.returnType != "Ljava/lang/Object;"
                }
                if (getter != null) {
                    themeManager = cls.type
                    themeClass = getter.returnType
                }
            }
        }
        val resolvedThemeManager = themeManager ?: throw PatchException("Discord ThemeManager class missing")
        val resolvedThemeClass = themeClass ?: throw PatchException("Discord Theme class missing on $resolvedThemeManager")
        pastelReplyText(Fingerprint(
            definingClass = REPLY_LAMBDA_CLASS,
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;"),
            strings = listOf("getPaint(...)")
        ).method, resolvedThemeManager, resolvedThemeClass)
    }
}

@Suppress("unused")
val platformIndicators = bundledPlugin("platformIndicators", "Show device indicators", "Desktop, mobile, web, console or VR icons next to names, colored by status.")

@Suppress("unused")
val reviewDB = bundledPlugin("reviewDB", "User and server reviews", "Read and write reviews on profiles and servers, from the community ReviewDB service (manti.vendicated.dev).")

@Suppress("unused")
val readAll = bundledPlugin("readAll", "Read all button", "A button under Direct Messages that marks servers, DMs or both as read.")

@Suppress("unused")
val serverInfo = bundledPlugin("serverInfo", "Server info", "Hold a server's icon to see its details, boosts and friends there. Based on ServerInfo by fshin.")

@Suppress("unused")
val serverEdit = bundledPlugin("serverEdit", "Edit servers locally", "Give any server your own name and icon. Only you see them. Based on EditServers by mwittrien.")

internal const val FONT_MANAGER = "Lso/c;"
internal const val FONT_STYLE = "Lso/b;"
internal const val SYSTEM_FONT = "Lapp/bettercord/font/SystemFont;"
/** Instructions [useSystemFont] adds before Discord's own font lookup, counting the nop its label lands on. */
internal const val SYSTEM_FONT_GUARD_SIZE = 16

/**
 * Every Discord text, React Native or native chat, gets its font from this one ReactFontManager method.
 * When Force system font is on, Discord's own families come back as the phone's font; everything else,
 * and every lookup while it's off, runs Discord's code untouched. 10 registers, 4 of them parameters: v0-v1 are free.
 */
internal fun useSystemFont(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("Font lookup has no code")
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", FONT_STYLE, "Landroid/content/res/AssetManager;") ||
        method.returnType != "Landroid/graphics/Typeface;" || implementation.registerCount - 4 < 2)
        throw PatchException("ReactFontManager.getTypeface ABI changed")
    requireUnpatched(method, "bettercord_")
    requireLowRegisters(method)
    method.addInstructions(0, """
        sget-boolean v0, $SYSTEM_FONT->enabled:Z
        if-eqz v0, :bettercord_discord_font
        iget v0, p2, $FONT_STYLE->b:I
        const/16 v1, 0x2bc
        if-lt v0, v1, :bettercord_font_normal
        const/4 v0, 0x1
        goto :bettercord_font_italic
        :bettercord_font_normal
        const/4 v0, 0x0
        :bettercord_font_italic
        iget-boolean v1, p2, $FONT_STYLE->a:Z
        if-eqz v1, :bettercord_font_lookup
        or-int/lit8 v0, v0, 0x2
        :bettercord_font_lookup
        invoke-static {p1, v0}, $SYSTEM_FONT->typeface(Ljava/lang/String;I)Landroid/graphics/Typeface;
        move-result-object v0
        if-eqz v0, :bettercord_discord_font
        return-object v0
        :bettercord_discord_font
        nop
    """)
}

/** Reads the saved Force system font setting once, right after Application.onCreate's super call. */
internal fun readSystemFontSetting(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    insertAfterAppInit(method, "invoke-static {p0}, $SYSTEM_FONT->init(Landroid/content/Context;)V")
}

/** Instructions [systemFontBridge] adds before Discord's own fileExists code, counting the nop its label lands on. */
internal const val SYSTEM_FONT_BRIDGE_SIZE = 9

/**
 * Lets Bettercord settings reopen Discord after the font changes. Uses fileExists, not getSize: voice messages
 * already guard getSize, and a second prefix in one method breaks the first one's branches (see [voiceBridge]).
 * Bettercord only ever asks fileExists about absolute paths, so the private prefix can't match a real request.
 */
internal fun systemFontBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 3 < 2)
        throw PatchException("FileModule.fileExists ABI changed")
    requireUnpatched(method, "bettercord-")
    requireLowRegisters(method)
    method.addInstructions(0, """
        const-string v0, "bettercord-font-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :bettercord_font_exists
        invoke-static {p1, p2}, $SYSTEM_FONT->dispatch(Ljava/lang/String;$PROMISE)Z
        move-result v1
        if-eqz v1, :bettercord_font_exists
        return-void
        :bettercord_font_exists
        nop
    """)
}

@Suppress("unused")
val forceSystemFont = bytecodePatch(
    name = "Use your phone's font",
    description = "Replaces Discord's font everywhere with your phone's or one you import. Android 9 or newer.",
    default = false,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(bettercordSettings)
    extendWith("extensions/font.mpe")
    execute {
        additionalSelections += "systemFont"
        useSystemFont(Fingerprint(
            definingClass = FONT_MANAGER,
            name = "a",
            returnType = "Landroid/graphics/Typeface;",
            parameters = listOf("Ljava/lang/String;", FONT_STYLE, "Landroid/content/res/AssetManager;")
        ).method)
        systemFontBridge(Fingerprint(
            definingClass = FILE_MODULE,
            name = "fileExists",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", PROMISE)
        ).method)
        readSystemFontSetting(Fingerprint(
            definingClass = "Lcom/discord/MainApplication;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf()
        ).method)
    }
}

internal const val SURROGATES = "Lcom/facebook/imagepipeline/nativecode/c;"
internal const val SYSTEM_EMOJI = "Lapp/bettercord/emoji/SystemEmoji;"
/** Instructions [useSystemEmoji] adds before Discord's own emoji picture lookup, counting the nop its label lands on. */
internal const val SYSTEM_EMOJI_GUARD_SIZE = 7

/**
 * Native chat, reactions and the emoji picker all get a Unicode emoji's picture from this one method,
 * which returns Discord's bundled asset:///emoji-….png. When Force system emojis is on, it returns the
 * phone's drawing instead; an emoji the phone can't draw, and every lookup while it's off, runs Discord's
 * code untouched. 3 registers, 1 of them the parameter: v0-v1 are free.
 */
internal fun useSystemEmoji(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("Emoji picture lookup has no code")
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;") || method.returnType != "Ljava/lang/String;" ||
        implementation.registerCount - 1 < 2)
        throw PatchException("Surrogates.toAssetUrl ABI changed")
    requireUnpatched(method, "bettercord-")
    requireLowRegisters(method)
    method.addInstructions(0, """
        sget-boolean v0, $SYSTEM_EMOJI->enabled:Z
        if-eqz v0, :bettercord_discord_emoji
        invoke-static {p0}, $SYSTEM_EMOJI->url(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v0
        if-eqz v0, :bettercord_discord_emoji
        return-object v0
        :bettercord_discord_emoji
        nop
    """)
}

/** Instructions [systemEmojiBridge] adds before Discord's own getVideoDimensions code, counting the nop its label lands on. */
internal const val SYSTEM_EMOJI_BRIDGE_SIZE = 7

/**
 * Lets Bettercord settings reopen Discord after the emoji setting changes. getVideoDimensions only ever rejects on
 * Android ("only supported on iOS") and Discord's JS never calls it, so a request with the private prefix
 * goes to Bettercord and anything else still gets Discord's own answer. No other Bettercord guard uses this method.
 */
internal fun systemEmojiBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 3 < 1)
        throw PatchException("FileModule.getVideoDimensions ABI changed")
    requireUnpatched(method, "bettercord-")
    requireLowRegisters(method)
    method.addInstructions(0, """
        const-string v0, "bettercord-emoji-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :bettercord_emoji_dimensions
        invoke-static {p1, p2}, $SYSTEM_EMOJI->dispatch(Ljava/lang/String;$PROMISE)V
        return-void
        :bettercord_emoji_dimensions
        nop
    """)
}

/** Reads the saved Force system emojis setting once, right after Application.onCreate's super call. */
internal fun readSystemEmojiSetting(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    insertAfterAppInit(method, "invoke-static {p0}, $SYSTEM_EMOJI->init(Landroid/content/Context;)V")
}

@Suppress("unused")
val forceSystemEmojis = bytecodePatch(
    name = "Use your phone's emojis",
    description = "In chat, reactions and the emoji picker, or from an emoji font you import.",
    default = false,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(bettercordSettings)
    extendWith("extensions/emoji.mpe")
    execute {
        additionalSelections += "systemEmoji"
        useSystemEmoji(Fingerprint(
            definingClass = SURROGATES,
            name = "n0",
            returnType = "Ljava/lang/String;",
            parameters = listOf("Ljava/lang/String;"),
            strings = listOf("asset:///emoji-")
        ).method)
        systemEmojiBridge(Fingerprint(
            definingClass = FILE_MODULE,
            name = "getVideoDimensions",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", PROMISE)
        ).method)
        readSystemEmojiSetting(Fingerprint(
            definingClass = "Lcom/discord/MainApplication;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf()
        ).method)
    }
}

@Suppress("unused")
val messageGestures = bundledPlugin("gestures", "Double-tap to reply",
    "Double-tap a message to reply, or your own to edit it. Triple-tap your own to delete it. Based on Geastures+ by kmmiio99o.")

@Suppress("unused")
val removeAnything = bundledPlugin("hideAnything", "Remove anything",
    "Tap a button you never use to remove it, right where it is: turn on removal mode, then tap the red X on the voice message, attach, gift, call, video, search, Quests, Shop or Nitro buttons, the Quests banner, attach menu items, message menu rows and quick reactions, profile menu items, Settings rows and more. Bring them back any time in Bettercord.")

@Suppress("unused")
val validUser = bundledPlugin("validUser", "Fix unknown mentions",
    "@unknown-user mentions are looked up and show the person's name. Based on ValidUser by fshin, o.oer and kmmiio99o.")

@Suppress("unused")
val youBarSettings = bundledPlugin("youBarSettings", "Bettercord button on profile bar",
    "A shortcut to Bettercord settings, next to the notifications bell.")

@Suppress("unused")
val bringBackTenorGifs = bundledPlugin("tenorGifs", "Bring back Tenor GIFs",
    "Tenor GIFs show in Discord's GIF picker again, mixed with Discord's own or on their own. Inspired by BringBackTenor by Livie.")

@Suppress("unused")
val fixLinkPreviews = bundledPlugin("fixEmbeds", "Fix link previews",
    "Links to X, Instagram, TikTok, Tumblr and more show the post. Links you send go through an embed service like FxTwitter, without tracking, and X and Bluesky posts can be translated. Inspired by FixEmbed by the ShiggyCord team.")

@Suppress("unused")
val splitLargeMessages = bundledPlugin("splitMessages", "Send long messages",
    "Type past the character limit. Long messages are sent in parts, split between lines or words. Based on SplitLargeMessages by sunnie.")

@Suppress("unused")
val translateMessages = bundledPlugin("translate", "Translate messages",
    "Messages in other languages show in yours. Their text is sent to Google Translate, without your account.")

@Suppress("unused")
val userActivityNotifications = bundledPlugin("userNotif", "User activity notifications",
    "Shows a notice when chosen friends or users change status, start typing or send a message. Based on UserNotif by cywrx and coder.gg.")

@Suppress("unused")
val accountSwitcher = bundledPlugin("accountSwitcher", "Account switcher",
    "Switch between multiple Discord accounts from the You tab, your profile bar or Settings.")

@Suppress("unused")
val unlockAppIcons = bundledPlugin("appIcons", "Unlock app icons",
    "Client-only: Use any Discord app icon in Settings on this device without Nitro.")

@Suppress("unused")
val unlockNitroThemes = bundledPlugin("nitroThemes", "Unlock Nitro themes",
    "Client-only: Use Discord's gradient themes in Settings > Appearance without Nitro. Only this phone sees them.")

/**
 * The native color swap both Material You colors and Custom themes use: Discord's Android views (the chat list, embeds,
 * the voice overlay, the window) draw with built-in theme colors JS can't reach, so JS sends a Discord color -> new color
 * table through getFileHash and every native color read goes through it. Installed once, whichever patches are selected.
 */
private val nativeThemeColors = bytecodePatch {
    dependsOn(bettercordSettings)
    extendWith("extensions/monet.mpe")
    execute {
        materialYouBridge(Fingerprint(
            definingClass = FILE_MODULE,
            name = "getFileHash",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "D", PROMISE)
        ).method)
        materialYouNativeColors(Fingerprint(
            definingClass = COLOR_UTILS,
            name = "a",
            returnType = "I",
            parameters = listOf("I")
        ).method)
        for ((owner, name, parameters) in MATERIAL_YOU_DIRECT_READS)
            materialYouDirectColors(Fingerprint(definingClass = owner, name = name, parameters = parameters).method)
        readMaterialYouColors(Fingerprint(
            definingClass = "Lcom/discord/MainApplication;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf()
        ).method)
    }
}

@Suppress("unused")
val customThemes = bytecodePatch(
    name = "Custom themes",
    description = "Install color themes from a link and switch between them. Works with Revenge and Vendetta themes."
) {
    compatibleWith(discord)
    section(APPEARANCE)
    // Themes recolor Discord's native chat list and embeds too, through the same color swap as Material You colors.
    dependsOn(bettercordSettings, nativeThemeColors)
    execute { additionalSelections += "customThemes" }
}

@Suppress("unused")
val iconPacks = bundledPlugin("iconPacks", "Icon packs",
    "Replace Discord's icons with community icon packs or a custom icon pack link. Works with Themes+ icon packs.")

internal const val HIGHLIGHT_DRAWER = "Lcom/discord/nativeapp/voice/e1;"
internal const val HIGHLIGHT_DRAWER_METHOD = "c"
internal const val BULK_DELETE_DRAWER = "Lapp/bettercord/chat/BulkDeleteDrawer;"
/** Instructions [scaleMessageGutterWidth] adds before Discord's own drawHighlight code, counting the nop its label lands on. */
internal const val MESSAGE_GUTTER_GUARD_SIZE = 37

/**
 * Discord's native HighlightedMessageDrawer (merged into [HIGHLIGHT_DRAWER] in 357.17) sets `b` (gutterWidth)
 * once from R.dimen.message_gutter_width in its constructor, and paints the left bar with
 * `i:Ljava/lang/Object;` (gutterColor: Integer; `h` is full-row backgroundColor).
 * - Message highlights encodes a width multiplier (2x..8x) in gutterColor's alpha byte (`code = 256 - alpha` in 2..8).
 * - Bulk delete messages encodes a right-side selection circle in gutterColor's alpha byte (`code = 256 - alpha` in 16..40,
 *   where bit 5 is selected vs unselected and `code & 15` is the optional left-bar width multiplier 0..8).
 * Normal 0xFF colors reset gutterWidth to 1x so toggling or changing thickness updates every row live without restarting Discord (#60, #94).
 * 16 registers, 3 of them parameters (p0..p2 = v13..v15): v0-v2 are free before Discord's own field reads.
 */
internal fun scaleMessageGutterWidth(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("HighlightedMessageDrawer.drawHighlight has no code")
    if (method.definingClass != HIGHLIGHT_DRAWER || method.parameterTypes.map { it.toString() } != listOf("Landroid/graphics/Canvas;", "Landroid/view/View;") ||
        method.returnType != "V" || implementation.registerCount - 3 < 3)
        throw PatchException("HighlightedMessageDrawer.drawHighlight ABI changed")
    if (implementation.instructions.firstOrNull()?.let { ins ->
        ins.opcode == com.android.tools.smali.dexlib2.Opcode.IGET_OBJECT &&
            ((ins as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference.toString() == "$HIGHLIGHT_DRAWER->i:Ljava/lang/Object;")
    } == true)
        throw PatchException("${method.definingClass}->${method.name} already has a Bettercord guard; each method may only get one")
    requireUnpatched(method, "bettercord_")
    requireLowRegisters(method)
    method.addInstructions(0, """
        iget-object v0, p0, $HIGHLIGHT_DRAWER->i:Ljava/lang/Object;
        check-cast v0, Ljava/lang/Integer;
        if-eqz v0, :bettercord_gutter_done
        invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
        move-result v0
        ushr-int/lit8 v1, v0, 0x18
        rsub-int v1, v1, 0x100
        const/16 v2, 0x10
        if-lt v1, v2, :bettercord_gutter_check_mult
        const/16 v2, 0x28
        if-gt v1, v2, :bettercord_gutter_default
        invoke-static {p1, p2, v1}, $BULK_DELETE_DRAWER->drawCircle(Landroid/graphics/Canvas;Landroid/view/View;I)I
        move-result v1
        if-nez v1, :bettercord_gutter_restore_color
        const/4 v0, 0x0
        iput-object v0, p0, $HIGHLIGHT_DRAWER->i:Ljava/lang/Object;
        goto :bettercord_gutter_done
        :bettercord_gutter_check_mult
        const/16 v2, 0x9
        if-ne v1, v2, :bettercord_gutter_check_range
        const/4 v1, 0x0
        goto :bettercord_gutter_restore_color
        :bettercord_gutter_check_range
        const/4 v2, 0x2
        if-lt v1, v2, :bettercord_gutter_default
        const/16 v2, 0x8
        if-gt v1, v2, :bettercord_gutter_default
        :bettercord_gutter_restore_color
        const/high16 v2, -0x1000000
        or-int/2addr v0, v2
        invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v0
        iput-object v0, p0, $HIGHLIGHT_DRAWER->i:Ljava/lang/Object;
        goto :bettercord_gutter_scale
        :bettercord_gutter_default
        const/4 v1, 0x1
        :bettercord_gutter_scale
        const/4 v2, 0x0
        invoke-static {p2, v2, v1}, $BULK_DELETE_DRAWER->gutterWidthPx(Landroid/view/View;II)I
        move-result v0
        iput v0, p0, $HIGHLIGHT_DRAWER->b:I
        :bettercord_gutter_done
        nop
    """)
}

@Suppress("unused")
val messageHighlights = bytecodePatch(
    name = "Message highlights",
    description = "Pick bar width and colors for replies, mentions and deleted messages.",
    default = false,
) {
    compatibleWith(discord)
    section(CHAT)
    dependsOn(bettercordSettings)
    extendWith("extensions/chat.mpe")
    execute {
        additionalSelections += "messageHighlight"
        if (!messageGutterGuarded) {
            messageGutterGuarded = true
            scaleMessageGutterWidth(Fingerprint(
                definingClass = HIGHLIGHT_DRAWER,
                name = HIGHLIGHT_DRAWER_METHOD,
                returnType = "V",
                parameters = listOf("Landroid/graphics/Canvas;", "Landroid/view/View;")
            ).method)
        }
    }
}

internal const val USER_AGENT_INTERCEPTOR = "Lcom/discord/nativeapp/modules/ea;"
internal const val OKHTTP_CHAIN = "Lm90/y;"
internal const val OKHTTP_REQUEST = "Lm90/i0;"
internal const val OKHTTP_HEADERS = "Lm90/w;"
internal const val OKHTTP_RESPONSE = "Lm90/o0;"
/** The start of the Windows desktop User-Agent that Quest Completer sends Play and Activity heartbeats with. */
internal const val QUEST_DESKTOP_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) discord/"
/** Instructions [keepDesktopQuestAgent] adds at index 0, counting the nop its label lands on. */
internal const val QUEST_AGENT_GUARD_SIZE = 21

/**
 * Discord's OkHttp interceptor (case 2 of [USER_AGENT_INTERCEPTOR]->a in 357.17) replaces every request's
 * User-Agent with Discord-Android/357017;RNA. When `a == 2`, a request that already says it's the Windows
 * desktop app passes through untouched; everything else and every other merged OkHttp case run unchanged.
 * Uses only `v0-v2`, which Discord's prologue immediately overwrites.
 */
internal fun keepDesktopQuestAgent(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("User-Agent interceptor has no code")
    if (method.definingClass != USER_AGENT_INTERCEPTOR || method.parameterTypes.map { it.toString() } != listOf(OKHTTP_CHAIN) ||
        method.returnType != OKHTTP_RESPONSE || implementation.registerCount < 5)
        throw PatchException("Discord's User-Agent interceptor ABI changed")
    requireUnpatched(method, QUEST_DESKTOP_AGENT)
    method.addInstructions(0, """
        move-object/from16 v0, p0
        iget v1, v0, $USER_AGENT_INTERCEPTOR->a:I
        const/4 v2, 0x2
        if-ne v1, v2, :bettercord_desktop_ua
        move-object/from16 v0, p1
        invoke-interface {v0}, $OKHTTP_CHAIN->a()$OKHTTP_REQUEST
        move-result-object v0
        iget-object v1, v0, $OKHTTP_REQUEST->c:$OKHTTP_HEADERS
        const-string v2, "User-Agent"
        invoke-virtual {v1, v2}, $OKHTTP_HEADERS->a(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v1
        if-eqz v1, :bettercord_desktop_ua
        const-string v2, "$QUEST_DESKTOP_AGENT"
        invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v1
        if-eqz v1, :bettercord_desktop_ua
        move-object/from16 v1, p1
        invoke-interface {v1, v0}, $OKHTTP_CHAIN->c($OKHTTP_REQUEST)$OKHTTP_RESPONSE
        move-result-object v0
        return-object v0
        :bettercord_desktop_ua
        nop
    """)
}

@Suppress("unused")
val questCompleter = bytecodePatch(
    name = "Complete Quests automatically",
    description = "Account risk: Finishes Video Quests on mobile and includes an isolated Web Quest Runner for Play, Stream & Activity Quests without logging out. Discord may pause Quests or restrict accounts.",
    default = false,
) {
    compatibleWith(discord)
    section(ACCOUNT_RISK)
    dependsOn(bettercordSettings)
    execute {
        additionalSelections += "quests"
        // Play and Activity time only counts when it comes from the desktop app.
        if (!questAgentGuarded) {
            questAgentGuarded = true
            keepDesktopQuestAgent(Fingerprint(
                definingClass = USER_AGENT_INTERCEPTOR,
                name = "a",
                returnType = OKHTTP_RESPONSE,
                parameters = listOf(OKHTTP_CHAIN),
                strings = listOf("User-Agent")
            ).method)
        }
    }
}

@Suppress("unused")
val badgeCompleter = bytecodePatch(
    name = "Complete badges automatically",
    description = "Account risk: Sends simulated desktop PC game heartbeats toward Hours Played and Unique Games badges. Violates Discord ToS.",
    default = false,
) {
    compatibleWith(discord)
    section(ACCOUNT_RISK)
    dependsOn(bettercordSettings)
    execute {
        additionalSelections += "badges"
        if (!questAgentGuarded) {
            questAgentGuarded = true
            keepDesktopQuestAgent(Fingerprint(
                definingClass = USER_AGENT_INTERCEPTOR,
                name = "a",
                returnType = OKHTTP_RESPONSE,
                parameters = listOf(OKHTTP_CHAIN),
                strings = listOf("User-Agent")
            ).method)
        }
    }
}

internal const val SYSTEM_COLORS = "Lapp/bettercord/monet/SystemColors;"
/** Instructions [materialYouBridge] adds before Discord's own getFileHash code, counting the nop its label lands on. */
internal const val MATERIAL_YOU_BRIDGE_SIZE = 11

/**
 * Lets Bettercord read the phone's wallpaper palettes. Discord's JS never calls getFileHash, so a request with the private
 * prefix goes to Bettercord and anything else still runs Discord's code. No other Bettercord guard uses this method.
 * getFileHash(uri, algorithm, double, promise): p1 = uri, p5 = Promise; 15 registers, 6 of them parameters.
 */
internal fun materialYouBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", "D", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 6 < 2)
        throw PatchException("FileModule.getFileHash ABI changed")
    requireUnpatched(method, "bettercord-")
    requireLowRegisters(method)
    method.addInstructions(0, """
        const-string v0, "bettercord-monet-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :bettercord_file_hash
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, v0, p5}, $SYSTEM_COLORS->dispatch(Ljava/lang/String;Landroid/content/Context;$PROMISE)Z
        move-result v1
        if-eqz v1, :bettercord_file_hash
        return-void
        :bettercord_file_hash
        nop
    """)
}

internal const val COLOR_UTILS = "Lfl/c;"
/** Instructions [materialYouNativeColors] adds before Discord's saturation code, counting the nop its label lands on. */
internal const val MATERIAL_YOU_NATIVE_SIZE = 5

/**
 * Every theme color Discord's native views draw with (the chat list, voice overlay, reactions, notifications, the window
 * background: all 672 colors of each appearance) comes from getColorCompat, which passes it through this one method.
 * While Material You is on, the color is swapped for its Material You twin first, and Discord's own saturation setting
 * still applies on top. While it's off, one field read. applySaturationFactor(I)I is static: 12 registers, p0 = color.
 */
internal fun materialYouNativeColors(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("I") || method.returnType != "I" ||
        method.accessFlags and 8 == 0 || (method.implementation?.registerCount ?: 0) - 1 < 1)
        throw PatchException("ColorUtilsKt.applySaturationFactor ABI changed")
    requireUnpatched(method, "bettercord_")
    requireLowRegisters(method)
    method.addInstructions(0, """
        sget-boolean v0, $SYSTEM_COLORS->enabled:Z
        if-eqz v0, :bettercord_native_color
        invoke-static {p0}, $SYSTEM_COLORS->remap(I)I
        move-result p0
        :bettercord_native_color
        nop
    """)
}

/**
 * A few native views read a brand color straight from resources instead of through getColorCompat (the voice message
 * progress, call-to-action and forum buttons). Each of those reads gets the same Material You swap right after it.
 * Returns how many reads were found.
 */
internal fun materialYouDirectColors(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Int {
    val code = method.implementation?.instructions?.toList() ?: throw PatchException("${method.name} has no code")
    val reads = ArrayList<Pair<Int, Int>>()
    for (i in 0 until code.size - 1) {
        val ref = (code[i] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
        if (code[i].opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL || ref != "Landroid/content/Context;->getColor(I)I") continue
        val next = code[i + 1]
        if (next.opcode != com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT) throw PatchException("${method.name}: getColor result isn't kept")
        reads += (i + 2) to (next as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
    }
    if (reads.isEmpty()) throw PatchException("${method.definingClass}->${method.name} no longer reads a color directly")
    for ((at, register) in reads.asReversed()) {
        if (register > 15) throw PatchException("${method.name}: color register v$register is out of 4-bit invoke-static range")
        method.addInstructions(at, """
            invoke-static {v$register}, $SYSTEM_COLORS->remap(I)I
            move-result v$register
        """)
    }
    return reads.size
}

/** The native views that read brand colors directly: class, method name, parameter types. */
internal val MATERIAL_YOU_DIRECT_READS = listOf(
    Triple("Lmc/l;", "v",
        listOf("Lcom/discord/core/DCDButton;", "Lga/c;", "J", "Ljava/lang/String;", "Lbd/p;")),
    Triple("Lmc/b0;", "<init>",
        listOf("Landroid/content/Context;")),
    Triple("Lcom/discord/chat/presentation/message/view/voicemessages/AudioPlayerView;", "h",
        listOf("Lad/d0;")),
    Triple("Lad/i0;", "<init>",
        listOf("Landroid/content/Context;", "Lmb/c;"))
)

/** Loads the saved native Material You colors once, right after Application.onCreate's super call. */
internal fun readMaterialYouColors(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    insertAfterAppInit(method, "invoke-static {p0}, $SYSTEM_COLORS->init(Landroid/content/Context;)V")
}

@Suppress("unused")
val materialYou = bytecodePatch(
    name = "Material You colors",
    description = "Colors Discord to match your wallpaper, in light and dark. Wallpaper colors need Android 12 or newer.",
    default = false,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(bettercordSettings, nativeThemeColors)
    execute { additionalSelections += "materialYou" }
}

@Suppress("unused")
val hideBlockedMessages = bundledPlugin("hideBlocked", "Hide blocked or ignored messages",
    "Removes the \"blocked messages\" and \"ignored messages\" rows from chat, and can hide replies to them too. From Rain.")

@Suppress("unused")
val unlockExperiments = bundledPlugin("experiments", "Unlock Discord experiments",
    "Adds Dev Tools to Settings, to try features Discord is still testing. Only on this phone. Based on Experiments by maisy.")

@Suppress("unused")
val bulkDelete = bytecodePatch(
    name = "Bulk delete messages",
    description = "Select multiple messages and delete them all at once, in one chat or across channels, servers and DMs.",
    default = false,
) {
    compatibleWith(discord)
    section(CHAT)
    dependsOn(bettercordSettings)
    extendWith("extensions/chat.mpe")
    execute {
        additionalSelections += "bulkDelete"
        if (!messageGutterGuarded) {
            messageGutterGuarded = true
            scaleMessageGutterWidth(Fingerprint(
                definingClass = HIGHLIGHT_DRAWER,
                name = HIGHLIGHT_DRAWER_METHOD,
                returnType = "V",
                parameters = listOf("Landroid/graphics/Canvas;", "Landroid/view/View;")
            ).method)
        }
    }
}

internal const val HANDSFREE = "Lapp/bettercord/audio/Handsfree;"
internal const val AUDIO_MANAGER = "Landroid/media/AudioManager;"

/** The AudioManager calls Discord makes to put Bluetooth headphones in hands-free mode, and Bettercord's replacement for each. */
internal val HANDSFREE_CALLS = mapOf(
    "setMode(I)V" to "setMode($AUDIO_MANAGER" + "I)V",
    "startBluetoothSco()V" to "startBluetoothSco($AUDIO_MANAGER)V",
    "setCommunicationDevice(Landroid/media/AudioDeviceInfo;)Z" to "setCommunicationDevice(${AUDIO_MANAGER}Landroid/media/AudioDeviceInfo;)Z"
)

/**
 * Every place Discord calls one of [HANDSFREE_CALLS]: class, method name, parameter types, and how many calls it makes.
 * Lh6/k + Lap/j/l run below Android 13 (SCO), Lh6/j + Lh6/i on Android 13 and newer (communication device).
 */
internal val HANDSFREE_SITES = listOf(
    Quad4("Lg9/n;", "f", listOf("Z"), 3),
    Quad4("Lg9/n;", "k", listOf("Lg9/q;"), 1),
    Quad4("Lb4/f;", "onAudioDevicesAdded", listOf("[Landroid/media/AudioDeviceInfo;"), 1),
    Quad4("Lb4/h;", "onReceive", listOf("Landroid/content/Context;", "Landroid/content/Intent;"), 1),
    Quad4("Lg9/m;", "f", listOf("Z"), 2),
    Quad4("Lg9/m;", "A", listOf("Landroid/media/AudioDeviceInfo;"), 1),
    Quad4("Lg9/l;", "onAudioDevicesAdded", listOf("[Landroid/media/AudioDeviceInfo;"), 2)
)

internal data class Quad4(val owner: String, val name: String, val parameters: List<String>, val calls: Int)

/**
 * Turns each of Discord's [HANDSFREE_CALLS] in [method] into a static call to [HANDSFREE] with the same registers, the
 * AudioManager first. Nothing else moves: same instruction count, same registers, same branches. Returns how many.
 */
internal fun keepBluetoothA2dp(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Int {
    val code = method.implementation?.instructions?.toList() ?: throw PatchException("${method.name} has no code")
    var count = 0
    for ((i, instruction) in code.withIndex()) {
        if (instruction.opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL) continue
        val ref = (instruction as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference
            as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        if (ref.definingClass != AUDIO_MANAGER) continue
        val replacement = HANDSFREE_CALLS["${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"] ?: continue
        val five = instruction as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
        val registers = listOf(five.registerC, five.registerD, five.registerE).take(five.registerCount)
        if (registers.any { it > 15 }) throw PatchException("${method.name}: AudioManager call uses a high register")
        method.replaceInstruction(i, "invoke-static {${registers.joinToString(", ") { "v$it" }}}, $HANDSFREE->$replacement")
        count++
    }
    return count
}

/** Lets the hands-free guard find Bettercord's settings file, right after Application.onCreate's super call. */
internal fun readHandsfreeContext(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    insertAfterAppInit(method, "invoke-static {p0}, $HANDSFREE->init(Landroid/content/Context;)V")
}

@Suppress("unused")
val voiceChannelOptions = bundledPlugin("voiceOptions", "Voice channel options",
    "Choose the volume, audio output and sounds for voice channels.")

@Suppress("unused")
val listenAlong = bundledPlugin("listenAlong", "Listen along",
    "Play what a friend is listening to on Spotify, from their profile. Needs Spotify Premium.")

@Suppress("unused")
val customRichPresence = bundledPlugin("customRPC", "Custom Rich Presence",
    "Rich Presence Studio: custom Playing/Streaming/Listening/Watching/Competing status with images, 2 clickable buttons, party size, timers, and saved profiles.")

@Suppress("unused")
val quickTextMacros = bundledPlugin("textMacros", "Quick text macros & timestamps",
    "Expand /shrug, /tableflip, /lenny, dynamic /ts Discord timestamps and your own custom chat macros without touching code blocks.")

@Suppress("unused")
val autoVoiceMute = bundledPlugin("autoVoiceMute", "Auto-mute / deafen on voice join",
    "Automatically mute your mic or deafen when joining a voice channel without fighting manual unmuting.")

@Suppress("unused")
val voiceChannelLogger = bundledPlugin("voiceLogger", "Voice channel join & leave alerts",
    "Shows an in-app toast when someone joins or leaves your current voice call and keeps a recent activity log.")

@Suppress("unused")
val forceKrispFullband = bundledPlugin("forceKrisp", "Force Krisp fullband noise cancellation",
    "Client-only: Unlocks Discord's Krisp fullband voice noise cancellation option locally on Android devices.")

@Suppress("unused")
val inAppBranding = bundledPlugin("inAppBranding", "Custom in-app branding",
    "Customize Bettercord's Settings title, Hub wordmark, and optional chat input placeholder live inside Discord.")

@Suppress("unused")
val statusPresets = bundledPlugin("statusPresets", "Custom status presets",
    "Save unlimited Discord custom statuses (emoji, text, expiry, and online/idle/DND presence) and switch in one tap.")

@Suppress("unused")
val keepScreenAwake = bundledPlugin("keepScreenAwake", "Keep screen awake in calls",
    "Holds Android's native screen wake lock while you are in a voice/video call or stream, and releases it automatically when you leave.")

@Suppress("unused")
val autoMuteNewGuilds = bundledPlugin("autoMuteNewGuilds", "Auto-mute new servers",
    "Automatically mutes and suppresses @everyone/@here/role pings on newly joined servers without touching existing ones.")

@Suppress("unused")
val translateOutgoing = bundledPlugin("translateOutgoing", "Translate outgoing messages",
    "Translate messages you send via /tr <lang> or auto-translate mode using Google Translate while keeping mentions, emojis, and code intact.")

@Suppress("unused")
val saveExpressions = bundledPlugin("saveExpressions", "Save emojis & stickers",
    "Download custom emojis and stickers to your gallery or copy their full-resolution CDN links straight from tap sheets.")

@Suppress("unused")
val spotifyShare = bundledPlugin("spotifyShare", "Copy Spotify track & cover art",
    "One-tap menu on user profiles to copy the song/artist, track URL, open in Spotify, or download 640px album cover art.")

@Suppress("unused")
val expandBios = bundledPlugin("expandBios", "Always expand profile bios",
    "Removes line clamping on user profile bios so full About Me text is readable without tapping View Full Bio.")

@Suppress("unused")
val autoSpoilerUploads = bundledPlugin("autoSpoilerUploads", "Auto-spoiler media uploads",
    "Automatically marks outgoing photos, videos, or all file uploads as spoilers across all chats, servers, or NSFW channels.")

@Suppress("unused")
val noteIndicators = bundledPlugin("noteIndicators", "Personal note badges",
    "Shows a subtle indicator on messages from people you've saved a personal Discord note on, with quick note viewing from hold menus.")

@Suppress("unused")
val recentChannels = bundledPlugin("recentChannels", "Recent channels & DMs switcher",
    "Tracks your last 20 visited channels, threads, and DMs with a searchable quick-jump list and one-tap Jump to Previous Chat.")

@Suppress("unused")
val callVibration = bundledPlugin("callVibration", "Call connect & join vibration",
    "Crisp haptic pulse when a voice call connects, disconnects, or when someone joins your empty voice channel.")

@Suppress("unused")
val charCounter = bundledPlugin("charCounter", "Live character counter",
    "Shows a live character count and limit badge (2000/4000) in the chat composer while typing.")

@Suppress("unused")
val persistentDrafts = bundledPlugin("persistentDrafts", "Persistent message drafts",
    "Saves unsent message drafts locally on your phone so they survive Discord restarts and restores them automatically.")

@Suppress("unused")
val privacyQuickPanel = bundledPlugin("privacyQuickPanel", "Quick privacy toggles",
    "One-tap controls in Bettercord Hub & settings for Online/Idle/DND/Invisible status, Activity Sharing, Hide Typing, and Stealth mode.")

@Suppress("unused")
val amoledPreset = bytecodePatch(
    name = "Pitch-black AMOLED theme",
    description = "Built-in pure #000000 OLED dark theme across React Native and native chat surfaces without needing an external theme URL."
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(bettercordSettings, nativeThemeColors)
    execute { additionalSelections += "amoledPreset" }
}

@Suppress("unused")
val quietHours = bundledPlugin("quietHours", "Scheduled quiet hours",
    "Automatically silences in-app message banners and sounds during a daily schedule without changing your online status.")

@Suppress("unused")
val shareAsQuote = bundledPlugin("shareAsQuote", "Share message as quote",
    "Adds a Share as quote action to message hold menus to send a formatted quote to any Android app via the system share sheet.")

@Suppress("unused")
val voiceVolumeBoost = bundledPlugin("voiceVolumeBoost", "Voice volume boost (up to 400%)",
    "Raises per-user and stream voice volume sliders above Discord's 200% cap up to 300%, 400%, or 500%.")

@Suppress("unused")
val voiceSleepTimer = bundledPlugin("voiceSleepTimer", "Voice call sleep timer",
    "Set a 15-120 minute countdown that automatically disconnects you from voice calls with a 1-minute warning.")

@Suppress("unused")
val copyCodeBlocks = bundledPlugin("copyCodeBlocks", "Copy code blocks",
    "Adds a Copy code block row to message hold menus to copy fenced code blocks cleanly without surrounding text.")

@Suppress("unused")
val messageLinkPreview = bundledPlugin("messageLinkPreview", "Preview Discord message links",
    "Hold any message containing a discord.com/channels/... link to inspect the linked message or jump straight to it.")

@Suppress("unused")
val favoriteChannels = bundledPlugin("favoriteChannels", "Pinned favorite channels",
    "Star any text or voice channel from its hold menu into a 1-tap Favorite Channels list.")

@Suppress("unused")
val serverEmojiBrowser = bundledPlugin("serverEmojiBrowser", "Browse & save server emojis",
    "Adds Browse emojis & stickers to any server hold menu with search, CDN link copy, and gallery download.")

@Suppress("unused")
val keepBluetoothAudioClear = bytecodePatch(
    name = "Keep Bluetooth audio clear in calls",
    description = "Headphones stay in music quality in calls. Your phone's mic picks up your voice.",
    default = false,
) {
    compatibleWith(discord)
    section(VOICE_MEDIA)
    dependsOn(bettercordSettings)
    extendWith("extensions/audio.mpe")
    execute {
        additionalSelections += "noHandsfree"
        for (site in HANDSFREE_SITES) {
            val method = Fingerprint(definingClass = site.owner, name = site.name, parameters = site.parameters).method
            val count = keepBluetoothA2dp(method)
            if (count != site.calls) throw PatchException("${site.owner}->${site.name}: $count hands-free calls, expected ${site.calls}")
        }
        readHandsfreeContext(Fingerprint(
            definingClass = "Lcom/discord/MainApplication;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf()
        ).method)
    }
}

@Suppress("unused")
val achievements = bundledPlugin("achievements", "Discord Achievements",
    "Client-side Discord achievements inspired by ilickft's Revenge Achievements plugin — earn trophies as you chat, react, join calls, and customize Bettercord.")

@Suppress("unused")
val wordFilter = bundledPlugin("wordFilter", "Spoiler & spam word filter",
    "Automatically hides or spoiler-blurs incoming messages matching your custom spoiler, keyword, or spam filter list.")

@Suppress("unused")
val unreadJump = bundledPlugin("unreadJump", "Unread & mentions inbox",
    "Browse all servers, channels, and DMs with unread mentions or messages in one inbox and jump straight to any chat.")

@Suppress("unused")
val quickReplies = bundledPlugin("quickReplies", "Quick reply snippets",
    "Save reusable reply templates and send or insert them from any message's hold menu in one tap.")

@Suppress("unused")
val invitePreview = bundledPlugin("invitePreview", "Invite link inspector",
    "Inspect any discord.gg or discord.com/invite link from a message's hold menu to view server name, member count, and verification level before joining.")

internal const val ANIM_SPEED = "Lapp/bettercord/anim/AnimationSpeed;"

@Suppress("unused")
val smoothAnimations = bytecodePatch(
    name = "Animation speed & smoothness",
    description = "Scales Reanimated 4 UI-thread worklets (sheets, drawers, modals, springs), CSS transitions, RN Animated, and screen/FormSheet transitions (0x, 0.25x, 0.5x, 0.75x, 1.25x, 1.5x) live with no restart."
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(bettercordSettings)
    extendWith("extensions/anim.mpe")
    execute {
        additionalSelections += "smoothAnimations"

        insertAfterAppInit(Fingerprint(
            definingClass = "Lcom/discord/MainApplication;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf()
        ).method, "invoke-static {p0}, $ANIM_SPEED->init(Landroid/content/Context;)V")

        // 1. Reanimated 4 Reduced Motion on 0x Instant (no Choreographer/timestamp warping, preventing view ghosting)
        val getReducedMotion = Fingerprint(
            definingClass = "Lcom/swmansion/reanimated/NativeProxy;",
            name = "getIsReducedMotion",
            returnType = "Z",
            parameters = listOf()
        ).method
        if ((getReducedMotion.implementation?.registerCount ?: 0) < 2) {
            throw PatchException("NativeProxy.getIsReducedMotion needs at least 2 registers")
        }
        requireUnpatched(getReducedMotion, ANIM_SPEED)
        getReducedMotion.addInstructions(0, """
            invoke-static {}, $ANIM_SPEED->isInstant()Z
            move-result v0
            if-eqz v0, :bc_orig_rm
            const/4 v0, 0x1
            return v0
            :bc_orig_rm
            nop
        """.trimIndent())

        // 2. Reanimated 4 CSS platform transitions
        val cssScale = Fingerprint(
            definingClass = "Lcom/swmansion/reanimated/css/DurationScale;",
            name = "effectiveScale",
            returnType = "F",
            parameters = listOf("Landroid/content/Context;")
        ).method
        if ((cssScale.implementation?.registerCount ?: 0) < 3) {
            throw PatchException("DurationScale.effectiveScale needs at least 3 registers")
        }
        requireUnpatched(cssScale, ANIM_SPEED)
        cssScale.addInstructions(0, """
            invoke-static {}, $ANIM_SPEED->isActive()Z
            move-result v0
            if-eqz v0, :bc_orig_css
            invoke-static {}, $ANIM_SPEED->getScale()F
            move-result v0
            return v0
            :bc_orig_css
            nop
        """.trimIndent())

        // 3. Android Fragment / react-native-screens push & pop transitions (durations clamped >= 1L)
        fun matchFragAnim(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
            val insns = method.implementation?.instructions ?: return false
            var hasLoadAnim = false
            var hasLoadAnimator = false
            for (insn in insns) {
                if (insn is ReferenceInstruction) {
                    val ref = insn.reference.toString()
                    if (ref == "Landroid/view/animation/AnimationUtils;->loadAnimation(Landroid/content/Context;I)Landroid/view/animation/Animation;") hasLoadAnim = true
                    else if (ref == "Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;") hasLoadAnimator = true
                }
            }
            return hasLoadAnim && hasLoadAnimator
        }
        val fragAnim = Fingerprint(
            parameters = listOf("Landroid/content/Context;"),
            strings = listOf("anim"),
            custom = { method, classDef ->
                classDef.type.startsWith("Lcom/swmansion/") && matchFragAnim(method)
            }
        ).methodOrNull ?: Fingerprint(
            parameters = listOf("Landroid/content/Context;"),
            strings = listOf("anim"),
            custom = { method, _ -> matchFragAnim(method) }
        ).method
        requireUnpatched(fragAnim, ANIM_SPEED)
        val fragInsns = fragAnim.implementation?.instructions?.toList()
            ?: throw PatchException("FragmentAnim loadAnimation method has no code")
        var replacedFrag = 0
        for ((idx, insn) in fragInsns.withIndex()) {
            if (insn.opcode != Opcode.INVOKE_STATIC) continue
            val ref = (insn as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
            val sig = "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
            val targetName = when (sig) {
                "Landroid/view/animation/AnimationUtils;->loadAnimation(Landroid/content/Context;I)Landroid/view/animation/Animation;" ->
                    "$ANIM_SPEED->loadAnimation(Landroid/content/Context;I)Landroid/view/animation/Animation;"
                "Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;" ->
                    "$ANIM_SPEED->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;"
                else -> continue
            }
            val five = insn as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
            val regs = listOf(five.registerC, five.registerD).take(five.registerCount)
            if (regs.any { it > 15 }) throw PatchException("FragmentAnim call uses high register")
            fragAnim.replaceInstruction(idx, "invoke-static {${regs.joinToString(", ") { "v$it" }}}, $targetName")
            replacedFrag++
        }
        if (replacedFrag == 0) throw PatchException("No loadAnimation/loadAnimator calls replaced in FragmentAnim")

        // 4. Scale programmatic Fragment.onCreateAnimator (react-native-screens FormSheet & modal AnimatorSet)
        val onCreateAnimIdx = fragInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
            insn is ReferenceInstruction &&
            (insn.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.let {
                it.returnType == "Landroid/animation/Animator;" && it.parameterTypes == listOf("Z")
            } == true
        }
        if (onCreateAnimIdx < 0 || onCreateAnimIdx + 1 >= fragInsns.size) {
            throw PatchException("Fragment.onCreateAnimator call not found in FragmentAnim")
        }
        val moveAnim = fragInsns[onCreateAnimIdx + 1]
        if (moveAnim.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Expected move-result-object after Fragment.onCreateAnimator")
        }
        val animReg = (moveAnim as OneRegisterInstruction).registerA
        if (animReg > 15) throw PatchException("Fragment.onCreateAnimator register > 15")
        fragAnim.addInstructions(onCreateAnimIdx + 2, """
            invoke-static {v$animReg}, $ANIM_SPEED->wrapAnimator(Landroid/animation/Animator;)Landroid/animation/Animator;
            move-result-object v$animReg
        """.trimIndent())

        // 5. Scale native overlay opening/closing AnimatorInflater modals (classes defining getClosingAnimator())
        val closingClasses = java.util.ArrayList<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { cls ->
            if (cls.methods.any { m -> m.name == "getClosingAnimator" && m.returnType == "Landroid/animation/Animator;" }) {
                closingClasses.add(cls)
            }
        }
        var replacedOverlay = 0
        for (cls in closingClasses) {
            val mutCls = mutableClassDefBy(cls)
            for (pm in mutCls.methods) {
                val pInsns = pm.implementation?.instructions?.toList() ?: continue
                for ((idx, insn) in pInsns.withIndex()) {
                    if (insn.opcode != Opcode.INVOKE_STATIC || insn !is ReferenceInstruction) continue
                    if (insn.reference.toString() != "Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;") continue
                    val five = insn as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
                    val regs = listOf(five.registerC, five.registerD).take(five.registerCount)
                    if (regs.any { it > 15 }) throw PatchException("OverlayAnimator call uses high register")
                    pm.replaceInstruction(idx, "invoke-static {${regs.joinToString(", ") { "v$it" }}}, $ANIM_SPEED->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;")
                    replacedOverlay++
                }
            }
        }
        if (replacedOverlay == 0) {
            java.util.logging.Logger.getLogger("Bettercord").warning(
                "No AnimatorInflater.loadAnimator calls replaced in overlay modals; skipping optional overlay anim hook"
            )
        }
    }
}

@Suppress("unused")
val chatExport = bundledPlugin("chatExport", "Chat & channel exporter",
    "Export cached messages from any channel or DM to a clean TXT or HTML transcript directly from the channel hold menu.")

@Suppress("unused")
val cleanUsernames = bundledPlugin("cleanUsernames", "Clean username display",
    "Hide noisy server tags, clan badges, and decorative username flair across chat rows and user profiles.")

@Suppress("unused")
val localNicknames = bundledPlugin("localNicknames", "Local friend nicknames",
    "Set private local nicknames for anyone on your device—visible in chat messages and profile menus without changing server nicknames.")

@Suppress("unused")
val userTimezones = bundledPlugin("userTimezones", "User local timezones",
    "Save a contact's timezone locally and see their current local time right beside their name in chat.")

@Suppress("unused")
val guardLeaveGroup = bundledPlugin("guardLeaveGroup", "Confirm leaving group DMs",
    "Always show Discord's confirmation alert before leaving a group DM, even if you previously dismissed it.")

@Suppress("unused")
val noBandwidthKick = bundledPlugin("noBandwidthKick", "Prevent AFK voice disconnect",
    "Keep your voice call connected instead of automatically disconnecting after prolonged idle or bandwidth timeouts.")

@Suppress("unused")
val messageReminders = bundledPlugin("messageReminders", "Message reminders",
    "Schedule local reminders on any message from the hold menu and jump straight back to it when it's due.")

@Suppress("unused")
val timestampBuilder = bundledPlugin("timestampBuilder", "Discord timestamp builder",
    "Build and copy or insert <t:unix:style> Discord dynamic timestamps with live preview and quick date presets.")

@Suppress("unused")
val customWallpaper = bundledPlugin("customWallpaper", "Custom wallpapers",
    "Upload a custom wallpaper from your device or URL with live preview, scaling, position, blur, brightness, and per-channel or full-UI scope.")

@Suppress("unused")
val customAddons = bundledPlugin("customAddons", "Custom & local add-ons",
    "In-app toggle starts OFF: Safe-Mode-guarded loader to import and run local .js add-ons inside Discord's runtime with error isolation.")

@Suppress("unused")
val linkShortener = bundledPlugin("linkShortener", "Built-in link shortener",
    "Shorten URLs in chat using /shorten: <url> via TinyURL or is.gd without leaving Discord.")

@Suppress("unused")
val questRewardsBadge = bundledPlugin("questRewardsBadge", "Quest rewards claim badge",
    "Display a live badge counter for ready-to-claim Quest rewards and Orbs on Bettercord Hub without opening the Quests page.")

@Suppress("unused")
val stickerConfirm = bundledPlugin("stickerConfirm", "Confirm before sending stickers",
    "Ask for confirmation before sending a sticker to prevent accidental taps in the picker.")

@Suppress("unused")
val inviteConfirm = bundledPlugin("inviteConfirm", "Confirm before joining servers",
    "Ask for confirmation before accepting a server invite link or embed.")

@Suppress("unused")
val noSwipeToReply = bundledPlugin("noSwipeToReply", "Disable swipe-to-reply",
    "Disable Discord's swipe-to-reply gesture on chat messages.")

@Suppress("unused")
val noAutoEmoji = bundledPlugin("noAutoEmoji", "Disable auto-emoji conversion",
    "Stop Discord from automatically converting typed emoticons like :) into emojis.")

@Suppress("unused")
val imageEditor = bundledPlugin("imageEditor", "Built-in image editor",
    "Telegram-style native editor with pinch-to-zoom, crop, rotate, shapes, mosaic blur, stickers, text, warmth/vignette/presets, and pre-upload attach.")

@Suppress("unused")
val betterMessageMenu = bundledPlugin("betterMessageMenu", "Better message menu",
    "Collapses Bettercord's message long-press actions into a single categorized Bettercord Tools sheet with optional pinned shortcuts.")

@Suppress("unused")
val betterMediaViewer = bundledPlugin("betterMediaViewer", "Better media viewer",
    "Adds a native Edit (pencil) button and Better Media Tools menu (HD save, copy URL, reverse search, info) directly to Discord's media viewer.")

@Suppress("unused")
val betterComposer = bundledPlugin("betterComposer", "Better chat composer",
    "Adds a collapsible Bettercord Quick Bar above the chat input with 1-tap Timestamp, Quick Reply, @silent, /shorten, and Char Count tools.")

@Suppress("unused")
val betterProfile = bundledPlugin("betterProfile", "Better user profile card",
    "Injects a compact Better Profile card showing Snowflake creation date, account age, local timezone, local nickname, and quick ID/avatar actions.")

@Suppress("unused")
val betterVoicePanel = bundledPlugin("betterVoicePanel", "Better voice control bar",
    "Adds a live voice quick strip in calls with 1-tap Fake Deafen, Sleep Timer, Volume Boost cap, and Call Timer controls.")

@Suppress("unused")
val betterChannelMenu = bundledPlugin("betterChannelMenu", "Better channel menu",
    "Collapses Bettercord's channel long-press actions into a single Bettercord Channel Tools sheet while keeping top pinned actions inline.")

@Suppress("unused")
val betterServerMenu = bundledPlugin("betterServerMenu", "Better server menu",
    "Groups overflow Bettercord server hold-menu tools cleanly into a Bettercord Server Tools sheet without cluttering Discord's stock menu.")

@Suppress("unused")
val betterSettingsNav = bundledPlugin("betterSettingsNav", "Better settings quick jump",
    "Adds a 1-tap Bettercord Quick Jump launcher button to the YouBar & Settings so any patch, studio, or log opens effortlessly.")

@Suppress("unused")
val forceMobileNotifications = bundledPlugin("forceMobileNotifications", "Force mobile notifications",
    "Forces local Android alerts for chosen accounts and devices while connected, keeping device lists strictly local and private.")

@Suppress("unused")
val voiceSpeed = bundledPlugin("voiceSpeed", "Voice-message speed pill",
    "Choose your default voice-message playback speed (1.0x / 1.25x / 1.5x / 2.0x) right from Features.")

@Suppress("unused")
val voiceChanger = bundledPlugin("voiceChanger", "Voice changer preset (Beta)",
    "Configures Beta voice preset & AudioEffect EQ/BassBoost profiles via BettercordVoiceDsp.kt. Live mic PCM shifting requires a native ADM hook.")

@Suppress("unused")
val undoSend = bundledPlugin("undoSend", "Undo Send delay",
    "Holds outgoing messages for 3, 5, or 10 seconds so you can cancel before they are sent.")

@Suppress("unused")
val exifStrip = bundledPlugin("exifStrip", "Strip JPEG EXIF metadata",
    "Removes GPS, camera, XMP, and IPTC metadata segments from JPEG images before upload.")

@Suppress("unused")
val bettercordLock = bundledPlugin("bettercordLock", "App biometric lock (Beta)",
    "Locks Discord behind fingerprint or device credential via native BettercordLock.kt after a chosen timeout.")

@Suppress("unused")
val dynamicPill = bundledPlugin("dynamicPill", "Dynamic status pill (Beta)",
    "Shows a compact edge-to-edge status pill for active call timer, voice speed, and Undo Send countdown.")

@Suppress("unused")
val netInspector = bundledPlugin("netInspector", "Request Inspector",
    "Dedicated page showing redacted HTTP request counts, 4xx/5xx error counts, Copy JSON, and Clear controls.")

@Suppress("unused")
val storageManager = bundledPlugin("storageManager", "Storage Manager",
    "Dedicated page showing Bettercord's local storage and buffer footprint with 1-tap Clear controls.")

@Suppress("unused")
val autoRetrySend = bundledPlugin("autoRetrySend", "Auto-retry failed sends",
    "Automatically queues failed outgoing messages (offline, 429, 5xx) and retries with backoff.")

@Suppress("unused")
val quickEditLast = bundledPlugin("quickEditLast", "1-tap edit last message",
    "Quickly jumps to editing your most recent sent message in the current channel.")

// --- lab78: Verified Discord 359.24 native unlocks ---
@Suppress("unused")
val channelSummaries = bundledPlugin("channelSummaries", "Channel Summaries (Unlock)",
    "Unlocks Discord's built-in hidden Channel Summaries experiment on mobile (#11708).")

@Suppress("unused")
val losslessUploadV2 = bundledPlugin("losslessUploadV2", "Lossless image upload V2",
    "Enables Discord's built-in mobile lossless image upload pipeline experiment (#6609).")

@Suppress("unused")
val soundmojiUnlock = bundledPlugin("soundmojiUnlock", "Soundmoji & soundpacks",
    "Unlocks hidden Soundmoji rendering (#6743) and local notification soundpacks (#6748).")

@Suppress("unused")
val superReactionsUx = bundledPlugin("superReactionsUx", "Always Super Reactions UX",
    "Skips the First Send action sheet (#5243) and suppresses local out-of-super-reactions prompts (#11541). Server quota still applies.")

@Suppress("unused")
val mediaVoiceExperiments = bundledPlugin("mediaVoiceExperiments", "Media & Voice experiments",
    "Unlocks hidden mobile experiments: Voice in Threads, Media Viewer Video Perf, AV1 bitrate, and Stage Video.")

// --- lab78: Safe / offline ecosystem QoL ---
@Suppress("unused")
val scamLinkWarnings = bundledPlugin("scamLinkWarnings", "Scam & phishing link warnings",
    "Offline lookalike host detector (dlscord, discrod, punycode, suspicious .gift) that warns before opening or sending.")

@Suppress("unused")
val sendGuards = bundledPlugin("sendGuards", "Pre-send secret & token guard",
    "Warns before accidentally sending a Discord token, API key, JWT, or private key.")

@Suppress("unused")
val stripHiddenChars = bundledPlugin("stripHiddenChars", "Strip hidden zero-width chars",
    "Removes invisible zero-width Unicode characters and bidi overrides from outgoing messages.")

@Suppress("unused")
val chatMicroTools = bundledPlugin("chatMicroTools", "Offline chat micro-tools",
    "Built-in calculator, dice roller, Base64/Hex/ROT13 encoder, and unit converter right in Bettercord.")

@Suppress("unused")
val toneIndicators = bundledPlugin("toneIndicators", "Tone indicators helper",
    "Quick reference and picker for /s, /j, /hj, /gen, /srs, /lh, /pos, /neg, and /nm tags.")

@Suppress("unused")
val readMoreCollapse = bundledPlugin("readMoreCollapse", "Collapse long messages",
    "Folds giant walls of text behind a clean Read more / Show less toggle.")

@Suppress("unused")
val betterForwards = bundledPlugin("betterForwards", "Better message forwards",
    "Unlocks client-side Forward checks (#12093) and enhances forward metadata.")

@Suppress("unused")
val betterSessions = bundledPlugin("betterSessions", "Better device sessions",
    "Adds local custom labels for your signed-in Discord devices (#16849/#17048).")

@Suppress("unused")
val showPronouns = bundledPlugin("showPronouns", "Show pronouns helper",
    "Surfaces Discord's pronoun formatter cleanly (#5952/#14837).")

@Suppress("unused")
val betterPolls = bundledPlugin("betterPolls", "Better poll details",
    "Cleaner poll leader indicators, totals, and countdown display (#8455/#12127).")

// --- lab78: Opt-in Account Risk / testing (OFF by default, coral warning modal) ---
@Suppress("unused")
val typingSpoofer = bundledPlugin("typingSpoofer", "Typing indicator spoofer (Risk)",
    "Account Risk: keeps the typing indicator active for testing with a mandatory auto-stop timer.")

@Suppress("unused")
val alwaysOnline = bundledPlugin("alwaysOnline", "Always online keeper (Risk)",
    "Account Risk: opt-in anti-idle presence keeper for testing (pairs with Custom idle).")

@Suppress("unused")
val autoReact = bundledPlugin("autoReact", "Rule-based auto-react (Risk)",
    "Account Risk: single-emoji auto-reaction for chosen test channels with a hard 3s+ cooldown.")

private const val AICORE_BIND_PERMISSION = "com.google.android.apps.aicore.service.BIND_SERVICE"
private const val AICORE_SERVICE_ACTION = "com.google.android.apps.aicore.service.START"
private val AI_QUERY_PACKAGES = listOf("com.google.android.aicore", "com.google.android.as", "com.termux")

internal val aiReplyManifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val application = root.getElementsByTagName("application").item(0)
            val permissions = manifest.getElementsByTagName("uses-permission")
            var present = false
            for (i in 0 until permissions.length)
                if ((permissions.item(i) as org.w3c.dom.Element).getAttribute("android:name") == AICORE_BIND_PERMISSION) present = true
            if (!present) {
                val permission = manifest.createElement("uses-permission")
                permission.setAttribute("android:name", AICORE_BIND_PERMISSION)
                root.insertBefore(permission, application)
            }
            val queriesNodes = root.getElementsByTagName("queries")
            val queriesEl = if (queriesNodes.length > 0) queriesNodes.item(0) as org.w3c.dom.Element
            else manifest.createElement("queries").also { root.insertBefore(it, application) }

            val existingPkgs = mutableSetOf<String>()
            val pkgNodes = queriesEl.getElementsByTagName("package")
            for (i in 0 until pkgNodes.length) {
                existingPkgs.add((pkgNodes.item(i) as org.w3c.dom.Element).getAttribute("android:name"))
            }
            for (pkg in AI_QUERY_PACKAGES) {
                if (pkg !in existingPkgs) {
                    val pkgEl = manifest.createElement("package")
                    pkgEl.setAttribute("android:name", pkg)
                    queriesEl.appendChild(pkgEl)
                }
            }
            var hasAiIntent = false
            val intentNodes = queriesEl.getElementsByTagName("intent")
            for (i in 0 until intentNodes.length) {
                val acts = (intentNodes.item(i) as org.w3c.dom.Element).getElementsByTagName("action")
                for (j in 0 until acts.length) {
                    if ((acts.item(j) as org.w3c.dom.Element).getAttribute("android:name") == AICORE_SERVICE_ACTION) hasAiIntent = true
                }
            }
            if (!hasAiIntent) {
                val intentEl = manifest.createElement("intent")
                val actEl = manifest.createElement("action")
                actEl.setAttribute("android:name", AICORE_SERVICE_ACTION)
                intentEl.appendChild(actEl)
                queriesEl.appendChild(intentEl)
            }
        }
    }
}

@Suppress("unused")
val aiReply = bytecodePatch(
    name = "AI DM draft reply",
    description = "On-device Gemini Nano, local LLM, and BYOK draft-only AI tools for replies, rewrites, chat summaries, and smart settings search."
) {
    compatibleWith(discord)
    section(CHAT)
    dependsOn(bettercordSettings, aiReplyManifest)
    extendWith("extensions/ai.mpe")
    execute {
        selectRuntimeFeature("aiReply")
    }
}
