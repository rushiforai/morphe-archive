package app.fifix.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.PatchBuilder
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val INSTANCE = "Lcom/facebook/react/runtime/ReactInstance;"
internal val discord = Compatibility(
    packageName = "com.discord",
    name = "Discord",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x5865F2,
    targets = listOf(AppTarget(
        version = "355.10 - Stable",
        versionCode = 355010,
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
    Regex("""const revision\s*=\s*"([^"]+)"""").find(source)?.groupValues?.get(1)
        ?: throw PatchException("Fifix runtime revision missing")

// Reset per run: Manager can reuse a loaded bundle for multiple selections.
private var pickerSelected = false
private var voiceSelected = false
private var copyBiosSelected = false
private var favouriteAnythingSelected = false
private var freeNitroSelected = false
private var questAgentGuarded = false
private var messageGutterGuarded = false
private val additionalSelections = mutableSetOf<String>()
private val pluginCategories = mapOf(
    "startupTimings" to CORE, "experiments" to CORE, "alwaysDeveloperMode" to CORE, "performanceBoost" to CORE,
    "privacyQuickPanel" to CORE, "youBarSettings" to CORE, "screenshotRedactor" to CHAT, "hideMessage" to CHAT, "saveAttachments" to CHAT, "remindMe" to CHAT, "sendGuardRail" to CHAT, "typingAvatars" to CHAT, "typingIndicatorUnlock" to CHAT, "pronounTags" to SERVERS_PROFILES, "inAppBranding" to CORE, "keepScreenAwake" to CORE,
    "accountSwitcher" to CORE, "statusPresets" to CORE, "customRPC" to CORE, "quietHours" to CORE,
    "voiceDownload" to VOICE_MEDIA, "unlockStreamQuality" to VOICE_MEDIA, "unlockSoundboard" to VOICE_MEDIA,
    "voiceVolumeBoost" to VOICE_MEDIA, "voiceSleepTimer" to VOICE_MEDIA, "voiceOptions" to VOICE_MEDIA,
    "autoVoiceMute" to VOICE_MEDIA, "voiceLogger" to VOICE_MEDIA, "forceKrisp" to VOICE_MEDIA,
    "callConfirm" to VOICE_MEDIA, "callTimer" to VOICE_MEDIA, "callVibration" to VOICE_MEDIA, "autoLeaveEmpty" to VOICE_MEDIA, "stayInCalls" to VOICE_MEDIA,
    "callSummary" to VOICE_MEDIA, "callReminder" to VOICE_MEDIA, "leaveWhenDeafened" to VOICE_MEDIA, "quietInCalls" to VOICE_MEDIA, "mutedJoinReminder" to VOICE_MEDIA,
    "patPat" to SERVERS_PROFILES, "socialActions" to SERVERS_PROFILES, "callJoinCount" to VOICE_MEDIA, "aloneAlert" to VOICE_MEDIA, "voiceSessionTotal" to VOICE_MEDIA, "lateCallNotice" to VOICE_MEDIA,
    "noVoiceCancel" to VOICE_MEDIA, "fakeDeafen" to VOICE_MEDIA, "listenAlong" to VOICE_MEDIA,
    "unlockSpotifyFree" to VOICE_MEDIA, "openSpotifyInApp" to VOICE_MEDIA, "spotifyShare" to VOICE_MEDIA,
    "voiceChannelStatus" to VOICE_MEDIA, "landscapeFull" to VOICE_MEDIA, "fullImages" to VOICE_MEDIA, "shareMediaAsFile" to VOICE_MEDIA,
    "autoSpoilerUploads" to VOICE_MEDIA, "originalQuality" to VOICE_MEDIA, "saveMediaAssets" to VOICE_MEDIA, "saveExpressions" to VOICE_MEDIA,
    "cloneExpressions" to VOICE_MEDIA, "reverseImageSearch" to VOICE_MEDIA,
    "hideUpsells" to APPEARANCE, "appIcons" to APPEARANCE, "nitroThemes" to APPEARANCE,
    "iconPacks" to APPEARANCE, "hideCosmetics" to APPEARANCE, "reduceAnimations" to APPEARANCE,
    "hideSystemMessages" to APPEARANCE, "hideBlocked" to APPEARANCE, "hideAnything" to APPEARANCE,
    "cleanChannels" to APPEARANCE, "cleanComposer" to APPEARANCE, "dndBanners" to APPEARANCE,
    "expandBar" to APPEARANCE, "disableStickerAutopreview" to APPEARANCE,
    "creationDate" to SERVERS_PROFILES, "hiddenChannels" to SERVERS_PROFILES, "favoriteChannels" to SERVERS_PROFILES,
    "recentChannels" to SERVERS_PROFILES, "serverEmojiBrowser" to SERVERS_PROFILES, "serverInfo" to SERVERS_PROFILES,
    "localNicknames" to SERVERS_PROFILES, "betterFolders" to SERVERS_PROFILES, "lastSeen" to SERVERS_PROFILES,
    "wordMute" to CHAT, "noMosaic" to APPEARANCE, "silentRead" to CHAT,
    "copyEmojiName" to CHAT, "aiTextHelper" to CHAT,
    "channelNotes" to SERVERS_PROFILES, "readingAnchor" to CHAT,
    "swipeGuards" to CHAT, "hideReactions" to CHAT, "unreadDigest" to SERVERS_PROFILES, "linkSafety" to PRIVACY, "linkAlertCopy" to CHAT,
    "collapseCategories" to SERVERS_PROFILES, "quickPins" to CHAT,
    "voicePlayback" to VOICE_MEDIA, "hideIcymi" to APPEARANCE,
    "messageRequests" to SERVERS_PROFILES, "pollTools" to CHAT, "codecControl" to VOICE_MEDIA,
    "serverEdit" to SERVERS_PROFILES, "modView" to SERVERS_PROFILES, "memberCount" to SERVERS_PROFILES, "permissionsViewer" to SERVERS_PROFILES,
    "roleMembers" to SERVERS_PROFILES, "staffTag" to SERVERS_PROFILES, "hypeSquad" to SERVERS_PROFILES,
    "guildLurk" to SERVERS_PROFILES, "pinDMs" to SERVERS_PROFILES, "mutualGroupDMs" to SERVERS_PROFILES,
    "friendInvites" to SERVERS_PROFILES, "friendConfirm" to SERVERS_PROFILES, "copyProfileDetails" to SERVERS_PROFILES,
    "expandBios" to SERVERS_PROFILES, "noteIndicators" to SERVERS_PROFILES, "removedAlerts" to SERVERS_PROFILES,
    "userNotif" to SERVERS_PROFILES, "autoMuteNewGuilds" to SERVERS_PROFILES, "pauseInvites" to SERVERS_PROFILES,
    "skipOnboarding" to SERVERS_PROFILES, "quickBlockIgnore" to SERVERS_PROFILES, "silentLeave" to SERVERS_PROFILES,
    "customIdle" to SERVERS_PROFILES,
    "platformSpoof" to ACCOUNT_RISK, "silentEdit" to ACCOUNT_RISK, "silentDelete" to ACCOUNT_RISK,
    "fastDeleteChannels" to ACCOUNT_RISK
)
private val knownRuntimeFeatures = linkedSetOf(
    "noTyping", "quickDelete", "noDelete", "jumpToTop", "hiddenChannels", "pastelize", "platformIndicators", "reviewDB", "readAll", "quests", "badges", "systemFont",
    "systemEmoji", "gestures", "validUser", "youBarSettings", "splitMessages", "translate", "userNotif", "accountSwitcher", "appIcons", "nitroThemes", "customThemes", "materialYou", "iconPacks", "messageHighlight", "serverInfo", "serverEdit", "fixEmbeds", "tenorGifs", "hideBlocked", "bulkDelete", "experiments", "cleanChannels", "noHandsfree", "voiceOptions", "anonFiles", "staffTag", "removedAlerts", "fullImages", "hideAnything", "alwaysTrust", "noConfirmPin", "clickableMentions", "expandBar", "quietReplies", "silentLeave", "guildLurk", "compressUploads", "timeoutDuration", "dndBanners", "landscapeFull", "voiceDownload", "cloneExpressions", "listenAlong", "silentEdit", "silentDelete", "localEdit", "hypeSquad", "customIdle", "mutualGroupDMs", "fastDeleteChannels", "pauseInvites", "platformSpoof", "backgroundMedia", "viewRaw", "fakeDeafen", "cleanLinks", "hideUpsells", "localBookmarks", "partialCopy", "callConfirm", "silentMessages", "messageTimestamps", "bypassGates", "textTransforms", "hideCosmetics", "saveMediaAssets", "roleMembers", "reduceAnimations", "externalBrowser", "unlockStreamQuality", "unlockSpotifyFree", "noVoiceCancel", "unlockSoundboard", "whoReacted", "bypassSlowmode", "typingNames", "hideSystemMessages", "quickBlockIgnore", "skipOnboarding", "alwaysDeveloperMode", "disableStickerAutopreview",
    "performanceBoost", "pinDMs", "creationDate", "copyEmbeds", "revealMaskedLinks", "confirmReactions", "keywordAlerts", "cleanComposer", "friendInvites", "quoteForward", "copyProfileDetails", "friendConfirm",
    "showMeYourName", "permissionsViewer", "reverseImageSearch", "callTimer", "memberCount", "voiceChannelStatus", "openSpotifyInApp", "startupTimings",
    "customRPC", "textMacros", "autoVoiceMute", "voiceLogger", "forceKrisp",
    "inAppBranding", "statusPresets", "keepScreenAwake", "autoMuteNewGuilds", "translateOutgoing",
    "saveExpressions", "spotifyShare", "expandBios", "autoSpoilerUploads", "noteIndicators",
    "recentChannels", "callVibration", "autoLeaveEmpty", "stayInCalls", "callSummary", "callReminder", "leaveWhenDeafened", "quietInCalls", "mutedJoinReminder", "callJoinCount", "aloneAlert", "voiceSessionTotal", "lateCallNotice", "mentionGuard", "duplicateGuard", "secretGuard", "inviteGuard", "tidyOutgoing", "autoCapitalize", "limitRepeats", "emoticonEmoji", "suppressLinkEmbeds", "capsGuard", "wallGuard", "randomTools", "timestampShortcuts", "spoilerShortcut", "patPat", "socialActions", "searchMessageWeb", "copyWithContext", "messageLinks",
    "charCounter", "persistentDrafts", "privacyQuickPanel", "amoledPreset", "quietHours",
    "shareAsQuote", "voiceVolumeBoost",
    "voiceSleepTimer", "copyCodeBlocks", "messageLinkPreview", "favoriteChannels", "serverEmojiBrowser",
    "screenshotRedactor", "hideMessage", "sendGuardRail", "saveAttachments", "remindMe", "pronounTags",
    "typingAvatars",
    "typingIndicatorUnlock",
    "localNicknames", "betterFolders", "wordMute", "lastSeen",
    "noMosaic", "silentRead", "channelNotes", "readingAnchor",
    "swipeGuards", "hideReactions", "unreadDigest", "linkSafety", "shareMediaAsFile", "originalQuality",
    "collapseCategories", "quickPins",
    "voicePlayback", "hideIcymi", "messageRequests", "pollTools", "codecControl", "modView",
    "sharpEmojiCorners", "linkAlertCopy"
)
/** Turns on a runtime feature from a patch kept in another file. */
internal fun selectRuntimeFeature(key: String) { knownRuntimeFeatures += key; additionalSelections += key }
/**
 * Fails fast when the bundle is aimed at a different Discord build. Fingerprints would otherwise fail one by one
 * with "ABI changed" messages, which reads like a broken patch instead of a mismatched APKM.
 */
internal fun requireDiscordVersion(metadata: app.morphe.patcher.PackageMetadata) {
    val expectedCode = discord.targets.first().versionCodes?.values?.first()
    val expectedName = discord.targets.first().version
    val actualCode = metadata.versionCode?.toIntOrNull()
    if (actualCode != expectedCode) {
        throw PatchException(
            "Fifix targets Discord $expectedName (versionCode $expectedCode), but this APKM is " +
                "${metadata.versionName} (versionCode ${metadata.versionCode}). Install the matching Discord APKM."
        )
    }
}

internal val discordBundleGuard = rawResourcePatch {
    execute {
        requireDiscordVersion(packageMetadata)
        HbcPrivacy.verifyOriginal(get("assets/index.android.bundle"))
    }
}

/**
 * Stamped by `scripts/build.py` (it rewrites this block before compiling), so a patched APK can say exactly which
 * commit produced it. A checkout that was built without a stamp keeps `local`, which is truthful and easy to spot.
 */
internal const val buildCommit = "local"
internal const val buildTimestamp = "unknown"
internal const val patchCount = 0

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
        val bootstrap = object {}.javaClass.getResourceAsStream("/fifix/bootstrap.js")
            ?.bufferedReader()?.use { it.readText() }
            ?: throw PatchException("Fifix runtime asset missing from bundle")
        val asset = get("assets/fifix/bootstrap.js", false)
        asset.parentFile.mkdirs()
        val selected = bootstrap.replace(
            "/*__FEATURES__*/{}",
            "{picker:$pickerSelected,voice:$voiceSelected,copyBios:$copyBiosSelected," +
                "favouriteAnything:$favouriteAnythingSelected,freeNitro:$freeNitroSelected," +
                (knownRuntimeFeatures + additionalSelections)
                    .joinToString(",") { "$it:${it in additionalSelections}" } + "}"
        )
        asset.writeText(selected)
        // One main bundle load: the prelude runs inside the existing HBC98 global entry,
        // so RN cannot mark a separate bootstrap bundle ready or flush native calls early.
        val injected = HbcPrelude.inject(get("assets/index.android.bundle"), selected)
        get("assets/fifix/injection.json", false).writeText(
            "{\"revision\":\"${runtimeRevision(bootstrap)}\",\"prefixSize\":${injected.prefixSize}," +
                "\"originalCodeSize\":${injected.originalCodeSize},\"codeOffset\":${injected.codeOffset}}"
        )
        // Build identity, for the one thing a bug report always needs: which build is actually on the phone.
        // CI fills the commit in (scripts/build.py stamps it before packing); a local build says "local" so a
        // report can never be mistaken for a release.
        get("assets/fifix/build.json", false).writeText(
            "{\"fifix\":\"${runtimeRevision(bootstrap)}\",\"commit\":\"$buildCommit\"," +
                "\"builtAt\":\"$buildTimestamp\",\"discord\":\"${discord.targets.first().version}\"," +
                "\"discordVersionCode\":${discord.targets.first().versionCodes?.values?.first()}," +
                "\"patches\":$patchCount," +
                "\"bundleFeatures\":\"${(knownRuntimeFeatures + additionalSelections).size}\"}"
        )
    }
}

internal const val LOADER_TASK = "Lkp/l;"

/**
 * Discord's bridgeless JS bundle loader (352.17: `Lum/l;->a(Lvm/g;)`, inlined per build by R8).
 * Instead of pinning one obfuscated descriptor, the class is found by the string it logs and the only
 * method in it that takes one React callable, so a new Discord release only has to keep that shape.
 */
private object BundleLoader : Fingerprint(
    custom = fun(method, classDef): Boolean {
        // ReactInstance.loadJSBundle logs "ReactInstance.loadJSBundle" and calls
        // JSBundleLoader.loadScript(delegate) without creating an asset loader itself: Discord's
        // develop-mode file loader path (R8 inlined the ReactInstance trampoline into this class).
        // The method that already creates an asset loader is left alone; there is only ever one.
        val instructions = method.implementation?.instructions ?: return false
        var logsLoad = false
        var callsLoadScript = false
        for (ins in instructions) {
            val ref = (ins as? ReferenceInstruction)?.reference ?: continue
            if (ref is StringReference && ref.string == "ReactInstance.loadJSBundle") logsLoad = true
            if (ref is com.android.tools.smali.dexlib2.iface.reference.MethodReference &&
                ref.definingClass == "Lcom/facebook/react/bridge/JSBundleLoader;" && ref.name == "loadScript")
                callsLoadScript = true
        }
        return logsLoad && callsLoadScript
    }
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
        skipLaunchOtaChecks(BundleUpdateDispatch.method)
    }
}

/**
 * The update check: a method returning a Future that hands a Runnable to an ExecutorService.
 *
 * Discord's billing helper (`Lg8/b;->h(Callable, long, Runnable, Handler, ExecutorService)`, static,
 * BillingClient logging) has the same "submit to an executor" shape, and picking it turned a billing
 * AsyncTask into an early `return null`: `[0x0] type Long (High Half) unexpected as arg to if-eqz/if-nez`
 * at BillingManagerModule.open. The real dispatch takes its own class as the first parameter
 * (`[Ll9/z;, I, Lzh/b;, I]` in 355.10), so require a self-typed first parameter: billing's has none.
 */
private object BundleUpdateDispatch : Fingerprint(
    returnType = "Ljava/util/concurrent/Future;",
    custom = fun(method, _): Boolean {
        val implementation = method.implementation ?: return false
        val params = method.parameterTypes.map { it.toString() }
        // Self parameter: R8's static flattening keeps definingClass as the first argument.
        if (params.firstOrNull() != method.definingClass) return false
        return implementation.instructions.any { ins ->
            (ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference.let { ref ->
                val target = ref as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                target != null && target.definingClass == "Ljava/util/concurrent/ExecutorService;" && target.name == "submit"
            }
        }
    }
)
/** Instructions [skipLaunchOtaChecks] adds before Discord's own code, counting the nop its label lands on. */
internal const val OTA_GUARD_SIZE = 4

/**
 * Discord checks for an over-the-air JS bundle whenever an activity opens, and after a crash it blocks the first
 * screen until that check (and any download) finishes. Fifix always runs the packaged bundle (see
 * [pinPackagedDiscordBundle]), so those bundles were downloaded, unpacked and stored for nothing.
 *
 * Launch checks pass no callback, so their Future is unused: they return null, which every caller already
 * handles (Discord does the same while a check is running). A check with a callback, such as the developer
 * "check for update and reload" action, runs unchanged.
 *
 * The guard branches on the *last* parameter — the callback — so it never inspects a wide (J/D) argument, and it
 * reuses a register that holds no parameter (some checks push every parameter up into reused locals).
 */
internal fun skipLaunchOtaChecks(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("OTA check has no code")
    val flags = method.accessFlags
    val isStatic = java.lang.reflect.Modifier.isStatic(flags)
    val params = method.parameterTypes.map { it.toString() }
    if (method.returnType != "Ljava/util/concurrent/Future;" || params.isEmpty())
        throw PatchException("BundleUpdater.checkForUpdate ABI changed")
    var wide = if (isStatic) 0 else 1
    for (type in params) wide += if (type == "J" || type == "D") 2 else 1
    val registerCount = implementation.registerCount
    // The update callback is the last parameter (or the penultimate one before a Kotlin $default bitmask).
    val hasDefaultMask = params.size >= 2 && params.last() == "I"
    val callbackType = if (hasDefaultMask) params[params.lastIndex - 1] else params.last()
    val callbackIsWide = callbackType == "J" || callbackType == "D"
    if (callbackIsWide) throw PatchException("Update callback is a wide value; guard would need if-eqz-wide")
    val callbackReg = registerCount - if (hasDefaultMask) 2 else 1
    if (callbackReg >= 16) throw PatchException("Update callback register needs a high-register branch")
    // A register that is not any parameter (the method's own scratch space) holds the early-return null.
    var scratch = -1
    for (candidate in 0 until registerCount - wide) {
        if (candidate != callbackReg) { scratch = candidate; break }
    }
    if (scratch < 0) throw PatchException("BundleUpdater.checkForUpdate has no scratch register")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        if-nez v$callbackReg, :fifix_ota_check
        const/4 v$scratch, 0x0
        return-object v$scratch
        :fifix_ota_check
        nop
    """.trimIndent())
}

/** Instructions [pinPackagedDiscordBundle] inserts right before JSBundleLoader.loadScript. */
internal const val BUNDLE_PIN_SIZE = 4

internal fun pinPackagedDiscordBundle(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    // Pin JS execution to the inspected packaged bundle, avoiding incompatible OTA cache bundles.
    val impl = method.implementation ?: throw PatchException("Bundle loader has no code")
    val code = impl.instructions.toList()
    if (code.isEmpty()) throw PatchException("Bundle loader has no code")
    // loadScript(JSBundleLoader, delegate) is the call to hijack; its first argument is the loader register.
    val loadAt = code.indexOfFirst { ins ->
        ((ins as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.let {
            it.definingClass == "Lcom/facebook/react/bridge/JSBundleLoader;" && it.name == "loadScript"
        } == true
    }
    if (loadAt < 0) throw PatchException("JSBundleLoader.loadScript call missing from $LOADER_TASK")
    val loadInsn = code[loadAt] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
    val loaderReg = loadInsn.registerC
    // The Context for createAssetLoader is the receiver of the ReactInstance constructor that was just
    // created in the same block (its first argument, moved into the parameter register). 355.10 moved this
    // to ReactHostImpl, so the old "last React-class CHECK_CAST" guess points at a ReactHostImpl scratch
    // register. VerifyError: register v3 has type PositiveByteConstant but expected Reference android.content.Context.
    val instanceNew = code.subList(0, loadAt).indexOfLast { ins ->
        ins.opcode == Opcode.NEW_INSTANCE &&
            (ins as? ReferenceInstruction)?.reference?.toString() == INSTANCE
    }
    if (instanceNew < 0) throw PatchException("ReactInstance creation missing from $LOADER_TASK")
    var createdReg = (code[instanceNew] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
    // The constructor call can be either invoke-direct or invoke-direct/range (355.10 uses /range).
    var initAt = -1
    for (i in instanceNew + 1 until loadAt) {
        val ins = code[i]
        if (ins.opcode != Opcode.INVOKE_DIRECT && ins.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
        val ref = (ins as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference ?: continue
        if (ref.definingClass == INSTANCE && ref.name == "<init>") { initAt = i; break }
    }
    if (initAt < 0) throw PatchException("ReactInstance constructor missing from $LOADER_TASK")
    // The receiver may have been moved between NEW_INSTANCE and the constructor call.
    for (i in instanceNew + 1 until initAt) {
        val ins = code[i]
        if (ins.opcode == Opcode.MOVE_OBJECT &&
            (ins as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerB == createdReg)
            createdReg = (ins as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA
    }
    val initInsn = code[initAt]
    // Receiver + first parameter: the ReactHostImpl-backed Context ReactInstance was built with.
    val (receiverReg, ctxReg) = when (initInsn) {
        is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction ->
            initInsn.registerC to initInsn.registerD
        is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction ->
            initInsn.startRegister to initInsn.startRegister + 1
        else -> throw PatchException("ReactInstance constructor shape changed in $LOADER_TASK")
    }
    if (receiverReg != createdReg) throw PatchException("ReactInstance receiver moved unexpectedly in $LOADER_TASK")
    if (loaderReg > 15 || ctxReg > 15) throw PatchException("High registers in $LOADER_TASK")
    // The loader register is dead at this point (only loadScript reads it, and that call is replaced here),
    // so blanking it with the asset path reuses it for createAssetLoader's String argument.
    val pathReg = loaderReg
    // The boolean needs its own low register. v1 is scratch in this block (the shape 352.17 had); if the loader
    // itself lives in v1, take any other register no instruction reads.
    val flagReg = if (pathReg == 1) freeLowRegister(method, 16) else 1
    if (ctxReg == pathReg || ctxReg == flagReg || pathReg == flagReg) throw PatchException("Needs two scratch registers in $LOADER_TASK")
    requireUnpatched(method, "assets://index.android.bundle")
    method.addInstructions(loadAt, """
        const-string v$pathReg, "assets://index.android.bundle"
        const/4 v$flagReg, 0x0
        invoke-static {v$ctxReg, v$pathReg, v$flagReg}, Lcom/facebook/react/bridge/JSBundleLoader;->createAssetLoader(Landroid/content/Context;Ljava/lang/String;Z)Lcom/facebook/react/bridge/JSBundleLoader;
        move-result-object v$loaderReg
    """.trimIndent())
}

/**
 * A register below [limit] that no instruction in the current method reads, for constants that must not clobber
 * a live value. Falls back to the highest reusable low register and finally to v1, the block's own scratch.
 */
internal fun freeLowRegister(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, limit: Int): Int {
    val impl = method.implementation ?: return 1
    val read = HashSet<Int>()
    for (ins in impl.instructions) {
        when (ins) {
            is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction ->
                listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG).forEach { read += it }
            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> {
                val start = ins.startRegister
                for (i in 0 until ins.registerCount) read += start + i
            }
            is com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction -> {
                read += ins.registerA; read += ins.registerB
            }
            is com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction -> read += ins.registerA
        }
    }
    // Parameters (p*) occupy the top registers; never hand one of those out.
    var paramRegs = if (java.lang.reflect.Modifier.isStatic(method.accessFlags)) 0 else 1
    for (type in method.parameterTypes) paramRegs += if (type == "J" || type == "D") 2 else 1
    val highestBody = impl.registerCount - paramRegs
    for (candidate in (highestBody - 1) downTo 1) {
        if (candidate < limit && candidate !in read) return candidate
    }
    return 1
}

/** Copies every language file from the bundle into the APK's assets/fifix/i18n. */
private val i18nAssets = rawResourcePatch {
    execute {
        val index = object {}.javaClass.getResourceAsStream("/fifix/i18n/index.txt")?.bufferedReader()?.use { it.readText() }
            ?: throw PatchException("Fifix language list missing from bundle")
        val folder = get("assets/fifix/i18n", false)
        folder.mkdirs()
        for (code in index.lines().map { it.trim() }.filter { it.isNotEmpty() }) {
            if (!Regex("^[A-Za-z-]{2,10}$").matches(code)) throw PatchException("Bad language code $code")
            val bytes = object {}.javaClass.getResourceAsStream("/fifix/i18n/$code.json")?.use { it.readBytes() }
                ?: throw PatchException("Fifix language $code missing from bundle")
            java.io.File(folder, "$code.json").writeBytes(bytes)
        }
    }
}

internal const val LANGUAGES = "Lapp/fifix/i18n/Languages;"
/** Instructions [languageBridge] adds before Discord's own readAsset code, counting the nop its label lands on. */
internal const val LANGUAGE_BRIDGE_SIZE = 11

/**
 * Fifix settings languages: assets/fifix/i18n/<code>.json, read through FileModule.readAsset with a private prefix
 * (readAsset(uri, encoding, promise): p1 is the URI, p3 the Promise). Discord's own readAsset calls fall through.
 * Its own method, like the voice and font bridges: each FileModule method gets at most one Fifix guard.
 */
internal fun languageBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 4 < 2)
        throw PatchException("FileModule.readAsset ABI changed")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        const-string v0, "fifix-i18n-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :fifix_original_asset
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, p3, v0}, $LANGUAGES->dispatch(Ljava/lang/String;${PROMISE}Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :fifix_original_asset
        return-void
        :fifix_original_asset
        nop
    """)
}

/** Hidden helper of Fifix settings: the language files and the bridge that reads them. */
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

internal const val DIAGNOSTICS = "Lapp/fifix/diag/Diagnostics;"

/**
 * Lets Fifix settings read crash reports, the phone's details and Discord's logcat, and preview the crash screen.
 * clearFolder(storageDir, path, promise): p1 is the folder, p2 the path, p3 the Promise. Discord only ever passes "cache"
 * or "documents" as the folder, so a request with the private prefix can't be one of its own. No other Fifix guard uses it.
 */
internal fun diagnosticsBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 4 < 2)
        throw PatchException("FileModule.clearFolder ABI changed")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        const-string v0, "fifix-diag-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :fifix_clear_folder
        invoke-static {p1, p2, p3}, $DIAGNOSTICS->dispatch(Ljava/lang/String;Ljava/lang/String;$PROMISE)Z
        move-result v1
        if-eqz v1, :fifix_clear_folder
        return-void
        :fifix_clear_folder
        nop
    """)
}

/** Inserts an Application.onCreate init call after super.onCreate() and after Diagnostics.init() if already installed. */
internal fun insertAfterAppInit(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, instruction: String) {
    val insns = method.implementation?.instructions
    val first = insns?.firstOrNull()
    val target = (first as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
    if (first?.opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER || target != "Landroid/app/Application;->onCreate()V")
        throw PatchException("MainApplication.onCreate no longer starts with super.onCreate()")
    val secondRef = (insns.getOrNull(1) as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
    val index = if (secondRef == "$DIAGNOSTICS->init(Landroid/content/Context;)V") 2 else 1
    method.addInstructions(index, instruction)
}

/** Installs the crash catcher right after Application.onCreate's super call, before Discord starts anything else. */
internal fun readDiagnostics(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val first = method.implementation?.instructions?.firstOrNull()
    val target = (first as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
    if (first?.opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER || target != "Landroid/app/Application;->onCreate()V")
        throw PatchException("MainApplication.onCreate no longer starts with super.onCreate()")
    method.addInstructions(1, "invoke-static {p0}, $DIAGNOSTICS->init(Landroid/content/Context;)V")
}

/** Hidden helper of Fifix settings: the crash screen and the bridge to troubleshooting logs. */
internal val diagnostics = bytecodePatch {
    dependsOn(discordBundleGuard)
    extendWith("extensions/diag.mpe")
    execute {
        diagnosticsBridge(Fingerprint(
            definingClass = FILE_MODULE,
            name = "clearFolder",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE)
        ).method)
        readDiagnostics(Fingerprint(
            definingClass = "Lcom/discord/MainApplication;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf()
        ).method)
    }
}

/**
 * Android 14-17 (API 34-37) screenshare ForegroundService fix:
 * Discord's SCREEN_SHARE permission check demands RECORD_AUDIO alongside
 * FOREGROUND_SERVICE_MEDIA_PROJECTION before starting ForegroundService. Removing that redundant
 * RECORD_AUDIO pre-gate lets ViewCompat/ForegroundServiceCompat fall back cleanly to MEDIA_PROJECTION (32).
 */
private val screenshareForegroundServiceFix = bytecodePatch {
    execute {
        val method = Fingerprint(
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;"),
            strings = listOf(
                "android.permission.FOREGROUND_SERVICE_MICROPHONE",
                "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION",
                "android.permission.RECORD_AUDIO"
            )
        ).method
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("SCREEN_SHARE invoke has no implementation")
        val mpIndex = insns.indexOfFirst {
            (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((it as ReferenceInstruction).reference as? StringReference)?.string ==
                "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION"
        }
        if (mpIndex < 0) throw PatchException("SCREEN_SHARE MEDIA_PROJECTION string not found")
        val recIndex = (mpIndex + 1 until minOf(mpIndex + 6, insns.size)).firstOrNull { idx ->
            val insn = insns[idx]
            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((insn as ReferenceInstruction).reference as? StringReference)?.string ==
                "android.permission.RECORD_AUDIO"
        } ?: throw PatchException("SCREEN_SHARE RECORD_AUDIO string not found next to MEDIA_PROJECTION")
        val reg = (insns[recIndex] as OneRegisterInstruction).registerA
        method.replaceInstruction(recIndex, "const-string v$reg, \"android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION\"")
    }
}

@Suppress("unused")
val fifixSettings = bytecodePatch(
    name = "Fifix settings",
    description = "Adds Fifix to Discord's settings, where you turn each feature on or off, in your language. Needed by every feature.",
    default = true,
) {
    compatibleWith(discord)
    section(CORE)
    dependsOn(runtimeAssets, packagedDiscordBundle, passkeyErrorHint, settingsLanguages, diagnostics, screenshareForegroundServiceFix)
}



@Suppress("unused")
val fileSizeOnPicker = rawResourcePatch(
    name = "Show file sizes when attaching",
    description = "Photos and videos in the picker show their size.",
    default = true,
) {
    compatibleWith(discord)
    section(VOICE_MEDIA)
    dependsOn(fifixSettings)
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
    "Pictures in chat and full screen load as uploaded, not as Discord's smaller, compressed copy, and profile pictures stay sharp, with an optional Wi-Fi-only toggle. Based on Uncompressed Discord Images by Knewest and HighResProfileImages by Kawtious.")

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
    "Client-only: Leave group DMs without the \"left the group\" message. Based on SilentLeave by coder.gg.")

@Suppress("unused")
val silentEdit = bundledPlugin("silentEdit", "Edit without the edited tag",
    "Account risk: Edit a message without the \"(edited)\" tag by re-sending and deleting the old one (extra API calls; latest message only).")

@Suppress("unused")
val silentDelete = bundledPlugin("silentDelete", "Delete without a trace",
    "Account risk: Blanks your message before deleting it, creating extra rapid API calls per delete.")

@Suppress("unused")
val localEdit = bundledPlugin("localEdit", "Edit messages on this phone",
    "Client-only: Hold any message and change how it reads to you. Only you see the change.")

@Suppress("unused")
val hypeSquad = bundledPlugin("hypeSquad", "HypeSquad house",
    "Client-only: Join or leave a HypeSquad house (Bravery, Brilliance or Balance) from Fifix settings. Discord limits how often you can change house.")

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
    "Client-only: Hold a server's icon to pause its invites until you resume them, to stop a raid. Needs Manage Server.")

@Suppress("unused")
val platformSpoof = bundledPlugin("platformSpoof", "Platform spoof",
    "Account risk: Spoofs Gateway identify payload as desktop, web or console instead of mobile. Violates Discord ToS; use at your own risk.")

@Suppress("unused")
val guildLurk = bundledPlugin("guildLurk", "Preview servers without joining",
    "Client-only: Open a server from its ID or invite link and read it without joining. Based on GuildLurk by fshin.")

@Suppress("unused")
val quietReplies = bundledPlugin("quietReplies", "Reply without pinging",
    "Client-only: Replies start with the ping off, so nobody gets pinged unless you turn it on.")

@Suppress("unused")
val viewRaw = bundledPlugin("viewRaw", "View raw data",
    "Client-only: Hold a message, channel, server, person or role to read its raw data as JSON and copy it. Email and phone number are left out.")

@Suppress("unused")
val showTimeoutDuration = bundledPlugin("timeoutDuration", "Show timeout duration",
    "A tag next to timed-out people says how long until they can talk again. Based on ShowTimeoutDuration by Ven.")

@Suppress("unused")
val voiceDownload = bundledPlugin("voiceDownload", "Download voice messages",
    "A Download button under each voice message saves it to your phone. Based on VoiceDownload by puv.")

@Suppress("unused")
val cloneExpressions = bundledPlugin("cloneExpressions", "Clone emojis and stickers",
    "Client-only: Tap a custom emoji or sticker in chat to add it to one of your servers. Based on ExpressionCloner by Ven.")

@Suppress("unused")
val dndBanners = bundledPlugin("dndBanners", "Banners in Do Not Disturb",
    "New messages still pop up at the top while you're on Do Not Disturb, without a sound.")

@Suppress("unused")
val landscapeFull = bundledPlugin("landscapeFull", "Full-screen chat in landscape",
    "Client-only: Chat fills the screen sideways. Swipe from the left for servers and channels.")

@Suppress("unused")
val cleanLinks = bundledPlugin("cleanLinks", "Clean tracking links",
    "Client-only: Strips tracking parameters like utm_*, fbclid, igsh and YouTube/Spotify si tokens when sending, copying or opening links.")

@Suppress("unused")
val hideUpsells = bundledPlugin("hideUpsells", "Hide Nitro and Shop upsells",
    "Hides pop-up Nitro prompts, Orbs onboarding and wallet cards, coachmarks, Shop banners, Super Reaction sheets and emoji search upsells.")

@Suppress("unused")
val localBookmarks = bundledPlugin("localBookmarks", "Local message bookmarks",
    "Client-only: Save unlimited messages on this phone from any message menu, search them and jump back later with no Nitro required.")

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
    "Client-only: Auto-reveals blurred spoilers and bypasses client-side NSFW channel and sensitive media gates.")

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
    "Client-only: Opens all web links directly in your default browser instead of Discord's in-app browser.")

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

internal const val REACTION_AVATARS = "Lapp/fifix/chat/ReactionAvatars;"
internal const val CHAT_ROWS = "Lzb/o;"
private const val REACTION_ROW = "Lbc/l0;"
private const val FILL_REACTIONS = "Lcom/discord/reactions/ShortcutsFlexbox;->w("
/** Instructions [reactionBridge] adds before Discord's own saveFileToGallery code, counting the nop its label lands on. */
internal const val REACTION_BRIDGE_SIZE = 7

/**
 * Avatars on reactions, JS to Android: FileModule.saveFileToGallery with a private prefix (saveFileToGallery(uri, fileName,
 * fileType, promise): p1 carries the request, p2 its data, p4 is the Promise). Discord's own calls pass a file's address
 * and fall through. No other Fifix guard uses this method.
 */
internal fun reactionBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", PROMISE) ||
        method.returnType != "V" || (method.implementation?.registerCount ?: 0) - 5 < 1)
        throw PatchException("FileModule.saveFileToGallery ABI changed")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        const-string v0, "fifix-reactions-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :fifix_original_gallery
        invoke-static {p1, p2, p4}, $REACTION_AVATARS->dispatch(Ljava/lang/String;Ljava/lang/String;$PROMISE)Z
        return-void
        :fifix_original_gallery
        nop
    """)
}

/**
 * Discord's chat adapter (`Lzb/o;->f` in 355.10) fills a message's reaction row in one branch: it reads the row's
 * reactions, builds the click handlers over the row's register, calls ShortcutsFlexbox and returns. The row is kept in a
 * register that branch doesn't use, and right after the call the pills, their reactions and the message's id go to
 * [REACTION_AVATARS]. Nothing runs after that but the return, so the registers it reads into are free.
 */
internal fun bindReactions(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val insns = method.implementation?.instructions?.toList() ?: throw PatchException("The chat adapter's bind has no code")
    requireUnpatched(method, "fifix-")
    fun target(index: Int) = (insns.getOrNull(index) as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
    val fill = insns.indices.singleOrNull { target(it)?.startsWith(FILL_REACTIONS) == true }
        ?: throw PatchException("The chat adapter no longer fills reactions in one place")
    val call = insns[fill] as? com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
        ?: throw PatchException("The reaction row's call changed")
    if (insns.getOrNull(fill + 1)?.opcode != Opcode.RETURN_VOID) throw PatchException("The reaction row's code goes on after its call")
    val read = insns.indices.singleOrNull { target(it) == "$REACTION_ROW->e:Ljava/util/List;" && it < fill && fill - it < 60 }
        ?: throw PatchException("The reaction row's list changed")
    val list = insns[read] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
    val row = list.registerB
    val pills = call.startRegister
    // One register past the call's own, which no instruction of this branch may touch.
    val kept = pills + call.registerCount
    if (list.registerA != pills + 1 || insns[read - 1].opcode != Opcode.CHECK_CAST || target(read - 1) != REACTION_ROW ||
        kept < 16 || kept >= (method.implementation?.registerCount ?: 0) - 3 || pills > 14)
        throw PatchException("The reaction row's registers changed")
    for (index in read..fill) {
        val insn = insns[index]
        if (insn.opcode.name.startsWith("if-") || insn.opcode.name.startsWith("goto") || insn.opcode.name.endsWith("-switch"))
            throw PatchException("The reaction row's code branches now")
        val used = listOfNotNull((insn as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA,
            (insn as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction)?.registerB)
        if (kept in used) throw PatchException("The reaction row uses the register its message is kept in")
    }
    if (method.implementation?.tryBlocks?.isNotEmpty() == true) throw PatchException("The chat adapter's bind catches errors now")
    // The later one first, so the earlier index still holds.
    method.addInstructions(fill + 1, """
        move-object/from16 v0, v$kept
        iget-object v0, v0, $REACTION_ROW->d:Ljava/lang/String;
        invoke-static {v$pills, v${pills + 1}, v0}, $REACTION_AVATARS->bind(Landroid/view/View;Ljava/util/List;Ljava/lang/String;)V
    """)
    method.addInstructions(read, "move-object/from16 v$kept, v$row")
}

@Suppress("unused")
val whoReacted = bytecodePatch(
    name = "Detailed message reactors",
    description = "Adds a View all reactors sheet to message hold menus that auto-loads reactors with one-tap ID copying, and can show who reacted as small avatars on each reaction in chat.",
    default = true,
) {
    compatibleWith(discord)
    section(CHAT)
    dependsOn(fifixSettings)
    extendWith("extensions/chat.mpe")
    execute {
        additionalSelections += "whoReacted"
        reactionBridge(Fingerprint(definingClass = FILE_MODULE, name = "saveFileToGallery", returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", PROMISE)).method)
        bindReactions(Fingerprint(definingClass = CHAT_ROWS, name = "f", returnType = "V").method)
    }
}

@Suppress("unused")
val linkAlertCopy = bundledPlugin("linkAlertCopy", "Copy link in the leaving warning",
    "Safe: Adds a Copy link button to Discord's question before it opens a link outside the app.")

@Suppress("unused")
val bypassSlowmode = bundledPlugin("bypassSlowmode", "Bypass client slowmode lock",
    "Client-only: Unlocks the message composer during slowmode and auto-queues early messages to send the instant slowmode ends.")

@Suppress("unused")
val typingNames = bundledPlugin("typingNames", "Full typing usernames",
    "Shows full usernames and exact counts in the typing indicator bar instead of \"Several people are typing...\".")

@Suppress("unused")
val hideSystemMessages = bundledPlugin("hideSystemMessages", "Hide system messages",
    "Filters noisy join, boost, pin, thread creation, poll result, promo prompt, call, and chat cosmetic system notices from chat.")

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
    "Create, share, and revoke direct discord.gg friend invite links straight from Fifix settings.")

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
    description = "Hold a bio to select and copy it.",
    default = true,
) {
    compatibleWith(discord)
    section(SERVERS_PROFILES)
    dependsOn(fifixSettings)
    execute { copyBiosSelected = true }
}

@Suppress("unused")
val cleanChannels = bundledPlugin("cleanChannels", "Clean channel names",
    "Removes emoji and symbols from channel names, and can show spaces instead of dashes.")

@Suppress("unused")
val favouriteAnything = rawResourcePatch(
    name = "Favourite any image or video",
    description = "Star any image or video to keep it in your GIF favourites.",
    default = true,
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(fifixSettings)
    execute { favouriteAnythingSelected = true }
}

@Suppress("unused")
val freeNitro = rawResourcePatch(
    name = "Send Nitro stickers and emojis as links",
    description = "Client-only: Sends Nitro emojis and stickers as image links instead of real server-entitled Nitro reactions.",
    default = true,
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(fifixSettings)
    execute { freeNitroSelected = true }
}

@Suppress("unused")
val customVoiceMessages = bytecodePatch(
    name = "Send audio as voice messages",
    description = "Audio files are sent as voice messages. Android 10 or newer.",
    default = true,
) {
    compatibleWith(discord)
    section(VOICE_MEDIA)
    dependsOn(fifixSettings)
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
 * Each Discord method gets at most one Fifix prefix. Morphe re-encodes an earlier prefix's branches
 * when a second one is inserted in front of it, and in 1.5.0 that left getSize's branches pointing
 * into the middle of an instruction: Android rejected FileModule and Discord froze on its icon.
 */
internal fun voiceBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if ((method.implementation?.registerCount ?: 0) - 3 < 2)
        throw PatchException("File bridge no longer has two safe scratch registers")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        const-string v0, "fifix-voice-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :fifix_original_size
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, p2, v0}, Lapp/fifix/extension/VoiceProcessor;->dispatch(Ljava/lang/String;${PROMISE}Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :fifix_original_size
        return-void
        :fifix_original_size
        nop
    """)
}

internal const val MEDIA_COMPRESSOR = "Lapp/fifix/compress/MediaCompressor;"
/** Instructions [compressBridge] adds before Discord's own removeFile code, counting the nop its label lands on. */
internal const val COMPRESS_BRIDGE_SIZE = 11

/**
 * Compress big files shrinks photos and audio natively. removeFile(storageDir, path, promise) is the one FileModule
 * Promise method no other Fifix feature guards: p1 carries the private prefix and the request, p3 is the Promise.
 * Discord never passes a "fifix-compress-v1:" folder, so its own calls fall straight through.
 */
internal fun compressBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 4 < 2)
        throw PatchException("FileModule.removeFile ABI changed")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        const-string v0, "fifix-compress-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :fifix_original_remove
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, p3, v0}, $MEDIA_COMPRESSOR->dispatch(Ljava/lang/String;${PROMISE}Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :fifix_original_remove
        return-void
        :fifix_original_remove
        nop
    """)
}

/** Fails the patch, instead of freezing Discord, if another Fifix prefix already sits in this method. */
internal fun requireUnpatched(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, marker: String) {
    val strings = method.implementation?.instructions?.mapNotNull {
        ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
    } ?: emptyList()
    val calls = method.implementation?.instructions?.mapNotNull {
        ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.definingClass
    } ?: emptyList()
    if (strings.any { it.startsWith(marker) } || calls.any { it.startsWith("Lapp/fifix/") })
        throw PatchException("${method.definingClass}->${method.name} already has a Fifix guard; each method may only get one")
}

// Each feature is its own selectable patch, bundled offline in the Fifix runtime.
private fun bundledPlugin(key: String, title: String, summary: String): app.morphe.patcher.patch.RawResourcePatch {
    knownRuntimeFeatures += key
    return rawResourcePatch(
        name = title,
        description = summary,
        default = true,
    ) {
        compatibleWith(discord)
        section(pluginCategories[key] ?: CHAT)
        dependsOn(fifixSettings)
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
    dependsOn(fifixSettings)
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
val noTyping = bundledPlugin("noTyping", "Hide typing indicator", "Others won't see when you're typing, with server/DM scope and an optional channel, server, or user allowlist.")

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
internal const val REPLY_LAMBDA_CLASS = "Lad/d;"
internal const val REPLY_BINDING = "Lfb/c0;"
internal const val BRIDGE_MESSAGE = "Lcom/discord/chat/bridge/Message;"
/** Instructions [pastelReplyText] adds at index 0 of [REPLY_LAMBDA_CLASS]->invoke, counting the nop its label lands on. */
internal const val PASTEL_REPLY_GUARD_SIZE = 27

/**
 * Discord's reply preview paints the quoted text in one theme color, set once when the view is made, and
 * never reads the message's textColor, so Pastelize's "Color message text" never reached replies (#45).
 * In 355.10 R8 merged the reply text lambda into [REPLY_LAMBDA_CLASS]->invoke (case 16): running at index 0
 * when `d == 16` (`v` is [BRIDGE_MESSAGE], `i` is [REPLY_PREVIEW]), this sets `replyText` (`M` on `U`) to the replied
 * message's `textColor`, or Discord's theme default when null, using only `v0-v2` before Discord overwrites them.
 */
internal fun pastelReplyText(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("Reply preview text has no code")
    if (method.definingClass != REPLY_LAMBDA_CLASS || method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Object;") ||
        method.returnType != "Ljava/lang/Object;" || implementation.registerCount < 16)
        throw PatchException("MessageViewReplyPreview reply text ABI changed")
    requireUnpatched(method, "fifix_")
    method.addInstructions(0, """
        move-object/from16 v0, p0
        iget v1, v0, $REPLY_LAMBDA_CLASS->d:I
        const/16 v2, 0x10
        if-ne v1, v2, :fifix_reply_text
        iget-object v2, v0, $REPLY_LAMBDA_CLASS->v:Ljava/lang/Object;
        instance-of v1, v2, $BRIDGE_MESSAGE
        if-eqz v1, :fifix_reply_text
        check-cast v2, $BRIDGE_MESSAGE
        invoke-virtual {v2}, $BRIDGE_MESSAGE->getTextColor()Ljava/lang/Integer;
        move-result-object v1
        if-nez v1, :fifix_reply_color
        invoke-static {}, Ljk/l0;->a()Ljk/i;
        move-result-object v1
        invoke-virtual {v1}, Ljk/i;->F()I
        move-result v1
        goto :fifix_reply_set
        :fifix_reply_color
        invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I
        move-result v1
        :fifix_reply_set
        iget-object v0, v0, $REPLY_LAMBDA_CLASS->i:Ljava/lang/Object;
        instance-of v2, v0, $REPLY_PREVIEW
        if-eqz v2, :fifix_reply_text
        check-cast v0, $REPLY_PREVIEW
        iget-object v0, v0, $REPLY_PREVIEW->U:$REPLY_BINDING
        iget-object v0, v0, $REPLY_BINDING->M:Ljava/lang/Object;
        check-cast v0, Lcom/discord/chat/presentation/message/view/MessageContentView;
        invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V
        :fifix_reply_text
        nop
    """)
}

@Suppress("unused")
val pastelize = bytecodePatch(
    name = "Pastel name colors",
    description = "Names without a role color get a soft pastel one.",
    default = true,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(fifixSettings)
    execute {
        additionalSelections += "pastelize"
        pastelReplyText(Fingerprint(
            definingClass = REPLY_LAMBDA_CLASS,
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;"),
            strings = listOf("getPaint(...)")
        ).method)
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

@Suppress("unused")
val modView = bundledPlugin("modView", "Mod View", "Inspect member details, join info, roles, permissions, cached messages, and quick moderation actions from any profile or message menu.")

internal const val FONT_MANAGER = "Lxn/c;"
internal const val FONT_STYLE = "Lxn/b;"
internal const val SYSTEM_FONT = "Lapp/fifix/font/SystemFont;"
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
    requireUnpatched(method, "fifix_")
    method.addInstructions(0, """
        sget-boolean v0, $SYSTEM_FONT->enabled:Z
        if-eqz v0, :fifix_discord_font
        iget v0, p2, $FONT_STYLE->b:I
        const/16 v1, 0x2bc
        if-lt v0, v1, :fifix_font_normal
        const/4 v0, 0x1
        goto :fifix_font_italic
        :fifix_font_normal
        const/4 v0, 0x0
        :fifix_font_italic
        iget-boolean v1, p2, $FONT_STYLE->a:Z
        if-eqz v1, :fifix_font_lookup
        or-int/lit8 v0, v0, 0x2
        :fifix_font_lookup
        invoke-static {p1, v0}, $SYSTEM_FONT->typeface(Ljava/lang/String;I)Landroid/graphics/Typeface;
        move-result-object v0
        if-eqz v0, :fifix_discord_font
        return-object v0
        :fifix_discord_font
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
 * Lets Fifix settings reopen Discord after the font changes. Uses fileExists, not getSize: voice messages
 * already guard getSize, and a second prefix in one method breaks the first one's branches (see [voiceBridge]).
 * Fifix only ever asks fileExists about absolute paths, so the private prefix can't match a real request.
 */
internal fun systemFontBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 3 < 2)
        throw PatchException("FileModule.fileExists ABI changed")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        const-string v0, "fifix-font-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :fifix_font_exists
        invoke-static {p1, p2}, $SYSTEM_FONT->dispatch(Ljava/lang/String;$PROMISE)Z
        move-result v1
        if-eqz v1, :fifix_font_exists
        return-void
        :fifix_font_exists
        nop
    """)
}

@Suppress("unused")
val forceSystemFont = bytecodePatch(
    name = "Use your phone's font",
    description = "Replaces Discord's font everywhere with your phone's or one you import. Android 9 or newer.",
    default = true,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(fifixSettings)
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

internal const val SURROGATES = "Lk7/f;"
internal const val SYSTEM_EMOJI = "Lapp/fifix/emoji/SystemEmoji;"
/** Instructions [useSystemEmoji] adds before Discord's own emoji picture lookup, counting the nop its label lands on. */
internal const val SYSTEM_EMOJI_GUARD_SIZE = 7

/**
 * Native chat, reactions and the emoji picker all get a Unicode emoji's picture from this one method
 * (Surrogates.toAssetUrl, merged into the shared Lk7/f holder in 355.10), which returns Discord's
 * bundled asset:///emoji-….png. When Force system emojis is on, it returns the
 * phone's drawing instead; an emoji the phone can't draw, and every lookup while it's off, runs Discord's
 * code untouched. 3 registers, 1 of them the parameter: v0-v1 are free.
 */
internal fun useSystemEmoji(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("Emoji picture lookup has no code")
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;") || method.returnType != "Ljava/lang/String;" ||
        implementation.registerCount - 1 < 2)
        throw PatchException("Surrogates emoji asset lookup ABI changed")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        sget-boolean v0, $SYSTEM_EMOJI->enabled:Z
        if-eqz v0, :fifix_discord_emoji
        invoke-static {p0}, $SYSTEM_EMOJI->url(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v0
        if-eqz v0, :fifix_discord_emoji
        return-object v0
        :fifix_discord_emoji
        nop
    """)
}

/** Instructions [systemEmojiBridge] adds before Discord's own getVideoDimensions code, counting the nop its label lands on. */
internal const val SYSTEM_EMOJI_BRIDGE_SIZE = 7

/**
 * Lets Fifix settings reopen Discord after the emoji setting changes. getVideoDimensions only ever rejects on
 * Android ("only supported on iOS") and Discord's JS never calls it, so a request with the private prefix
 * goes to Fifix and anything else still gets Discord's own answer. No other Fifix guard uses this method.
 */
internal fun systemEmojiBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 3 < 1)
        throw PatchException("FileModule.getVideoDimensions ABI changed")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        const-string v0, "fifix-emoji-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :fifix_emoji_dimensions
        invoke-static {p1, p2}, $SYSTEM_EMOJI->dispatch(Ljava/lang/String;$PROMISE)V
        return-void
        :fifix_emoji_dimensions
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
    default = true,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(fifixSettings)
    extendWith("extensions/emoji.mpe")
    execute {
        additionalSelections += "systemEmoji"
        useSystemEmoji(Fingerprint(
            definingClass = SURROGATES,
            name = "S",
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
    "Tap a button you never use to remove it, right where it is: turn on removal mode, then tap the red X on the voice message, attach, gift, call, video, search, Quests, Shop or Nitro buttons, the Quests banner, attach menu items, message menu rows and quick reactions, profile menu items, Settings rows and more. Bring them back any time in Fifix.")

@Suppress("unused")
val validUser = bundledPlugin("validUser", "Fix unknown mentions",
    "@unknown-user mentions are looked up and show the person's name. Based on ValidUser by fshin, o.oer and kmmiio99o.")

@Suppress("unused")
val youBarSettings = bundledPlugin("youBarSettings", "Fifix button on profile bar",
    "A shortcut to Fifix settings, next to the notifications bell.")

@Suppress("unused")
val bringBackTenorGifs = bundledPlugin("tenorGifs", "Bring back Tenor GIFs",
    "Client-only: Tenor GIFs show in Discord's GIF picker again, mixed with Discord's own or on their own. Inspired by BringBackTenor by Livie.")

@Suppress("unused")
val fixLinkPreviews = bundledPlugin("fixEmbeds", "Fix link previews",
    "Client-only: Links to X, Instagram, TikTok, Tumblr and more show the post. Links you send go through an embed service like FxTwitter, without tracking, and X and Bluesky posts can be translated. Inspired by FixEmbed by the ShiggyCord team.")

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
    dependsOn(fifixSettings)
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
    description = "Client-only: Install color themes from a link and switch between them. Works with Revenge and Vendetta themes.",
    default = true,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    // Themes recolor Discord's native chat list and embeds too, through the same color swap as Material You colors.
    dependsOn(fifixSettings, nativeThemeColors)
    execute { additionalSelections += "customThemes" }
}

@Suppress("unused")
val iconPacks = bundledPlugin("iconPacks", "Icon packs",
    "Client-only: Replace Discord's icons with community icon packs or a custom icon pack link. Works with Themes+ icon packs.")

internal const val HIGHLIGHT_DRAWER = "Lac/c;"
internal const val GUTTER_WIDTH_DIMEN = 0x7f0703b1
internal const val BULK_DELETE_DRAWER = "Lapp/fifix/chat/BulkDeleteDrawer;"
/** Instructions [scaleMessageGutterWidth] adds before Discord's own drawHighlight code, counting the nop its label lands on. */
internal const val MESSAGE_GUTTER_GUARD_SIZE = 33

/**
 * Discord's native HighlightedMessageDrawer (merged into [HIGHLIGHT_DRAWER] in 352.17) sets `b` (gutterWidth)
 * once from R.dimen.message_gutter_width (0x7f0703b1, 2dp) in its constructor, and paints the left bar with
 * `i:Ljava/lang/Object;` (gutterPaintColor: Integer).
 * - Message highlights encodes a width multiplier (2x..8x) in gutterPaintColor's alpha byte (`code = 256 - alpha` in 2..8).
 * - Bulk delete messages encodes a right-side selection circle in gutterPaintColor's alpha byte (`code = 256 - alpha` in 16..40,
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
        throw PatchException("${method.definingClass}->${method.name} already has a Fifix guard; each method may only get one")
    requireUnpatched(method, "fifix_")
    method.addInstructions(0, """
        iget-object v0, p0, $HIGHLIGHT_DRAWER->i:Ljava/lang/Object;
        check-cast v0, Ljava/lang/Integer;
        if-eqz v0, :fifix_gutter_done
        invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
        move-result v0
        ushr-int/lit8 v1, v0, 0x18
        rsub-int v1, v1, 0x100
        const/16 v2, 0x10
        if-lt v1, v2, :fifix_gutter_check_mult
        const/16 v2, 0x28
        if-gt v1, v2, :fifix_gutter_default
        invoke-static {p1, p2, v1}, $BULK_DELETE_DRAWER->drawCircle(Landroid/graphics/Canvas;Landroid/view/View;I)I
        move-result v1
        if-nez v1, :fifix_gutter_restore_color
        const/4 v0, 0x0
        iput-object v0, p0, $HIGHLIGHT_DRAWER->i:Ljava/lang/Object;
        goto :fifix_gutter_done
        :fifix_gutter_check_mult
        const/4 v2, 0x2
        if-lt v1, v2, :fifix_gutter_default
        const/16 v2, 0x8
        if-gt v1, v2, :fifix_gutter_default
        :fifix_gutter_restore_color
        const/high16 v2, -0x1000000
        or-int/2addr v0, v2
        invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v0
        iput-object v0, p0, $HIGHLIGHT_DRAWER->i:Ljava/lang/Object;
        goto :fifix_gutter_scale
        :fifix_gutter_default
        const/4 v1, 0x1
        :fifix_gutter_scale
        const v2, $GUTTER_WIDTH_DIMEN
        invoke-static {p2, v2, v1}, $BULK_DELETE_DRAWER->gutterWidthPx(Landroid/view/View;II)I
        move-result v0
        iput v0, p0, $HIGHLIGHT_DRAWER->b:I
        :fifix_gutter_done
        nop
    """)
}

@Suppress("unused")
val messageHighlights = bytecodePatch(
    name = "Message highlights",
    description = "Pick bar width (or none) and colors for replies, mentions and deleted messages.",
    default = true,
) {
    compatibleWith(discord)
    section(CHAT)
    dependsOn(fifixSettings)
    extendWith("extensions/chat.mpe")
    execute {
        additionalSelections += "messageHighlight"
        if (!messageGutterGuarded) {
            messageGutterGuarded = true
            scaleMessageGutterWidth(Fingerprint(
                definingClass = HIGHLIGHT_DRAWER,
                name = "b",
                returnType = "V",
                parameters = listOf("Landroid/graphics/Canvas;", "Landroid/view/View;")
            ).method)
        }
    }
}

internal const val USER_AGENT_INTERCEPTOR = "Ldd/b;"
internal const val OKHTTP_CHAIN = "Lg80/e;"
internal const val OKHTTP_REQUEST = "Lb80/i0;"
internal const val OKHTTP_HEADERS = "Lb80/y;"
internal const val OKHTTP_RESPONSE = "Lb80/n0;"
/** The start of the Windows desktop User-Agent that Quest Completer sends Play and Activity heartbeats with. */
internal const val QUEST_DESKTOP_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) discord/"
/** Instructions [keepDesktopQuestAgent] adds at index 0, counting the nop its label lands on. */
internal const val QUEST_AGENT_GUARD_SIZE = 20

/**
 * Discord's OkHttp interceptor (case 0 of [USER_AGENT_INTERCEPTOR]->a in 352.17) replaces every request's
 * User-Agent with Discord-Android/352017;RNA. When `a == 0`, a request that already says it's the Windows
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
        if-nez v1, :fifix_android_agent
        move-object/from16 v0, p1
        iget-object v0, v0, $OKHTTP_CHAIN->e:$OKHTTP_REQUEST
        iget-object v1, v0, $OKHTTP_REQUEST->v:Ljava/lang/Object;
        check-cast v1, $OKHTTP_HEADERS
        const-string v2, "User-Agent"
        invoke-virtual {v1, v2}, $OKHTTP_HEADERS->a(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v1
        if-eqz v1, :fifix_android_agent
        const-string v2, "$QUEST_DESKTOP_AGENT"
        invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v1
        if-eqz v1, :fifix_android_agent
        move-object/from16 v1, p1
        invoke-virtual {v1, v0}, $OKHTTP_CHAIN->b($OKHTTP_REQUEST)$OKHTTP_RESPONSE
        move-result-object v0
        return-object v0
        :fifix_android_agent
        nop
    """)
}

@Suppress("unused")
val questCompleter = bytecodePatch(
    name = "Complete Quests automatically",
    description = "Account risk: Finishes video, Play and Activity Quests in the background using desktop heartbeats. Discord may pause Quests or restrict accounts.",
    default = true,
) {
    compatibleWith(discord)
    section(ACCOUNT_RISK)
    dependsOn(fifixSettings)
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
    default = true,
) {
    compatibleWith(discord)
    section(ACCOUNT_RISK)
    dependsOn(fifixSettings)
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

internal const val SYSTEM_COLORS = "Lapp/fifix/monet/SystemColors;"
/** Instructions [materialYouBridge] adds before Discord's own getFileHash code, counting the nop its label lands on. */
internal const val MATERIAL_YOU_BRIDGE_SIZE = 11

/**
 * Lets Fifix read the phone's wallpaper palettes. Discord's JS never calls getFileHash, so a request with the private
 * prefix goes to Fifix and anything else still runs Discord's code. No other Fifix guard uses this method.
 * getFileHash(uri, algorithm, double, promise): p1 = uri, p5 = Promise; 15 registers, 6 of them parameters.
 */
internal fun materialYouBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", "D", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 6 < 2)
        throw PatchException("FileModule.getFileHash ABI changed")
    requireUnpatched(method, "fifix-")
    method.addInstructions(0, """
        const-string v0, "fifix-monet-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :fifix_file_hash
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, v0, p5}, $SYSTEM_COLORS->dispatch(Ljava/lang/String;Landroid/content/Context;$PROMISE)Z
        move-result v1
        if-eqz v1, :fifix_file_hash
        return-void
        :fifix_file_hash
        nop
    """)
}

/**
 * Static applySaturationFactor(I)I: every theme color passes through it before Discord applies its own
 * saturation setting (352.17: Lvh/c;->a, 355.10: Lkk/c;->a - verified by the colorToHSV/HSVToColor body).
 */
internal const val COLOR_UTILS = "Lkk/c;"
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
    requireUnpatched(method, "fifix_")
    method.addInstructions(0, """
        sget-boolean v0, $SYSTEM_COLORS->enabled:Z
        if-eqz v0, :fifix_native_color
        invoke-static {p0}, $SYSTEM_COLORS->remap(I)I
        move-result p0
        :fifix_native_color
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
    // 355.10 renamed the button themer (was Lq9/k;->v) and its trailing parameter (now Ljj/c;).
    Triple("Lfc/n;", "v",
        listOf("Lcom/discord/core/DCDButton;", "Lz9/c;", "J", "Ljava/lang/String;", "Ljj/c;")),
    // 355.10: the call-to-action button moved to Lfc/e0 (same getColor(Context) constructor shape).
    Triple("Lfc/e0;", "<init>",
        listOf("Landroid/content/Context;")),
    Triple("Lcom/discord/chat/presentation/message/view/voicemessages/AudioPlayerView;", "h",
        listOf("Lsc/k;")),
    // 355.10: the audio-player themer constructor (was Lda/t) now takes its binding type (Lsc/n).
    Triple("Lsc/n;", "<init>",
        listOf("Landroid/content/Context;", "Lfb/d;"))
)

/** Loads the saved native Material You colors once, right after Application.onCreate's super call. */
internal fun readMaterialYouColors(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    insertAfterAppInit(method, "invoke-static {p0}, $SYSTEM_COLORS->init(Landroid/content/Context;)V")
}

@Suppress("unused")
val materialYou = bytecodePatch(
    name = "Material You colors",
    description = "Client-only: Colors Discord to match your wallpaper, in light and dark. Wallpaper colors need Android 12 or newer.",
    default = true,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(fifixSettings, nativeThemeColors)
    execute { additionalSelections += "materialYou" }
}

@Suppress("unused")
val hideBlockedMessages = bundledPlugin("hideBlocked", "Hide blocked or ignored messages",
    "Removes the \"blocked messages\" and \"ignored messages\" rows from chat, and can hide replies to them too. From Rain.")

@Suppress("unused")
val unlockExperiments = bundledPlugin("experiments", "Unlock Discord experiments",
    "Client-only: Adds Dev Tools to Settings, to try features Discord is still testing. Only on this phone. Based on Experiments by maisy.")

@Suppress("unused")
val bulkDelete = bytecodePatch(
    name = "Bulk delete messages",
    description = "Select multiple messages and delete them all at once, in one chat or across channels, servers and DMs.",
    default = true,
) {
    compatibleWith(discord)
    section(CHAT)
    dependsOn(fifixSettings)
    extendWith("extensions/chat.mpe")
    execute {
        additionalSelections += "bulkDelete"
        if (!messageGutterGuarded) {
            messageGutterGuarded = true
            scaleMessageGutterWidth(Fingerprint(
                definingClass = HIGHLIGHT_DRAWER,
                name = "b",
                returnType = "V",
                parameters = listOf("Landroid/graphics/Canvas;", "Landroid/view/View;")
            ).method)
        }
    }
}

internal const val HANDSFREE = "Lapp/fifix/audio/Handsfree;"
internal const val AUDIO_MANAGER = "Landroid/media/AudioManager;"

/** The AudioManager calls Discord makes to put Bluetooth headphones in hands-free mode, and Fifix's replacement for each. */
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
    Quad4("Lz8/l;", "g", listOf("Z"), 3),
    Quad4("Lz8/l;", "k", listOf("Lz8/o;"), 1),
    Quad4("La6/e0;", "onReceive", listOf("Landroid/content/Context;", "Landroid/content/Intent;"), 1),
    Quad4("Lor/i;", "onAudioDevicesAdded", listOf("[Landroid/media/AudioDeviceInfo;"), 1),
    Quad4("Lz8/k;", "g", listOf("Z"), 2),
    Quad4("Lz8/j;", "onAudioDevicesAdded", listOf("[Landroid/media/AudioDeviceInfo;"), 2),
    Quad4("Lz8/k;", "i", listOf("Landroid/media/AudioDeviceInfo;"), 1)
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

/** Lets the hands-free guard find Fifix's settings file, right after Application.onCreate's super call. */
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
    "Customize Fifix's Settings title, Hub wordmark, and optional chat input placeholder live inside Discord.")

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
    "One-tap controls in Fifix Hub & settings for Online/Idle/DND/Invisible status, Activity Sharing, Hide Typing, and Stealth mode.")

@Suppress("unused")
val amoledPreset = bytecodePatch(
    name = "Pitch-black AMOLED theme",
    description = "Built-in pure #000000 OLED dark theme across React Native and native chat surfaces without needing an external theme URL.",
    default = true,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(fifixSettings, nativeThemeColors)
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
val stayInCalls = bundledPlugin("stayInCalls", "Stay in empty calls",
    "Client-only: Discord no longer drops you from a call after you have been alone in it for 3 minutes. You stay until you leave.")

@Suppress("unused")
val autoLeaveEmpty = bundledPlugin("autoLeaveEmpty", "Leave empty voice calls",
    "Leaves a voice call by itself after you have been alone in it for a while.")

@Suppress("unused")
val callSummary = bundledPlugin("callSummary", "Voice call summary",
    "Shows how long you were in a voice call when you leave it.")

@Suppress("unused")
val callReminder = bundledPlugin("callReminder", "Voice call reminder",
    "Reminds you now and then how long you have been in a voice call.")

@Suppress("unused")
val leaveWhenDeafened = bundledPlugin("leaveWhenDeafened", "Leave when deafened",
    "Leaves a voice call after you have stayed deafened in it for a while.")

@Suppress("unused")
val quietInCalls = bundledPlugin("quietInCalls", "Quiet notifications in calls",
    "Silences in-app message banners and sounds while you are in a voice call.")

@Suppress("unused")
val mutedJoinReminder = bundledPlugin("mutedJoinReminder", "Muted join reminder",
    "Shows a reminder when you join a voice call with your mic muted.")

@Suppress("unused")
val callJoinCount = bundledPlugin("callJoinCount", "Show people count on join",
    "Shows how many others are in a voice call when you join it.")

@Suppress("unused")
val aloneAlert = bundledPlugin("aloneAlert", "Alone in call alert",
    "Tells you when everyone else has left the voice call you are in.")

@Suppress("unused")
val voiceSessionTotal = bundledPlugin("voiceSessionTotal", "Total voice time",
    "Shows your total voice time since opening Discord when you leave a call.")

@Suppress("unused")
val lateCallNotice = bundledPlugin("lateCallNotice", "Late call notice",
    "Reminds you once per call if you are still in a voice call between midnight and 5 AM.")

@Suppress("unused")
val mentionGuard = bundledPlugin("mentionGuard", "Mention guard",
    "Asks before a message that pings @everyone or @here is sent.")

@Suppress("unused")
val duplicateGuard = bundledPlugin("duplicateGuard", "Duplicate guard",
    "Asks before you send the exact same message again within a minute.")

@Suppress("unused")
val secretGuard = bundledPlugin("secretGuard", "Secret guard",
    "Asks before a message that looks like it holds a token, API key or private key is sent.")

@Suppress("unused")
val inviteGuard = bundledPlugin("inviteGuard", "Invite guard",
    "Asks before a message with a Discord server invite link is sent.")

@Suppress("unused")
val tidyOutgoing = bundledPlugin("tidyOutgoing", "Tidy outgoing messages",
    "Trims extra spaces and collapses long runs of blank lines before sending. Code blocks are left alone.")

@Suppress("unused")
val autoCapitalize = bundledPlugin("autoCapitalize", "Capitalize first letter",
    "Starts your message with a capital letter if you forgot. Links, code and commands are left alone.")

@Suppress("unused")
val limitRepeats = bundledPlugin("limitRepeats", "Shorten repeated characters",
    "Turns soooooo into sooo and !!!!!! into !!! before sending. Code and links are left alone.")

@Suppress("unused")
val emoticonEmoji = bundledPlugin("emoticonEmoji", "Emoticons to emoji",
    "Turns :) :D <3 and similar into emoji when you send.")

@Suppress("unused")
val suppressLinkEmbeds = bundledPlugin("suppressLinkEmbeds", "Hide link previews on send",
    "Wraps links in <> so Discord does not embed them. A message that is only one link is left alone.")

@Suppress("unused")
val capsGuard = bundledPlugin("capsGuard", "Caps lock guard",
    "Asks before you send a long message that is mostly capital letters.")

@Suppress("unused")
val wallGuard = bundledPlugin("wallGuard", "Long message guard",
    "Asks before you send a message over 1200 characters.")

@Suppress("unused")
val randomTools = bundledPlugin("randomTools", "Dice and coin shortcuts",
    "Send /flip, /roll 2d6 or /pick a, b, c to get a random result in chat.")

@Suppress("unused")
val timestampShortcuts = bundledPlugin("timestampShortcuts", "Time shortcuts",
    "Send /now, /in 10m or /at 18:30 to post a time everyone sees in their own time zone.")

@Suppress("unused")
val spoilerShortcut = bundledPlugin("spoilerShortcut", "Spoiler shortcut",
    "Start a message with /spoiler to hide the rest behind a spoiler tag.")

@Suppress("unused")
val patPat = bundledPlugin("patPat", "Pat pat",
    "Adds a pat pat action to profiles: send a petting GIF of their avatar to the chat or copy its link. Uses a public GIF service.")

@Suppress("unused")
val socialActions = bundledPlugin("socialActions", "Friendly actions on profiles",
    "Adds hug, boop, high five, wave and cheer actions to profiles that post a short message to the chat.")

@Suppress("unused")
val searchMessageWeb = bundledPlugin("searchMessageWeb", "Search the web for a message",
    "Adds a search option to a message's menu to look up its text on Google, DuckDuckGo, Wikipedia or YouTube.")

@Suppress("unused")
val copyWithContext = bundledPlugin("copyWithContext", "Copy with sender and time",
    "Adds a copy option to a message's menu that includes who sent it and when.")

@Suppress("unused")
val messageLinks = bundledPlugin("messageLinks", "Message links list",
    "Adds an option to a message's menu that lists every link in it so you can open or copy them.")

@Suppress("unused")
val copyCodeBlocks = bundledPlugin("copyCodeBlocks", "Copy code blocks",
    "Adds a Copy code block row to message hold menus to copy fenced code blocks cleanly without surrounding text.")

@Suppress("unused")
val typingAvatars = bundledPlugin("typingAvatars", "Avatars in the typing bar",
    "Client-only: The typing bar shows the avatar of everyone typing instead of plain dots, with a +N badge when more people are typing than fit.")

@Suppress("unused")
val typingIndicatorUnlock = bundledPlugin("typingIndicatorUnlock", "Custom typing indicator",
    "Client-only: The emoji, animation and suggestion Nitro pays for, chosen from Discord's own editor and drawn on this phone only.")

@Suppress("unused")
val screenshotRedactor = bundledPlugin("screenshotRedactor", "Safe screenshots",
    "Client-only: Turns every name into User 1, User 2 and so on, drops avatars, and blanks tokens, card numbers, e-mails, phone numbers and IP addresses in chat, so a screenshot can be shared as it is. Only this phone's view changes.")

@Suppress("unused")
val hideMessage = bundledPlugin("hideMessage", "Hide a message here",
    "Client-only: Adds Hide this message to a hold menu. The message disappears on this phone only, and comes back when Discord restarts.")

@Suppress("unused")
val sendGuardRail = bundledPlugin("sendGuardRail", "Check before sending",
    "Client-only: Asks first when a message looks like it carries a token, card number, e-mail or phone number, before it leaves the phone.")

@Suppress("unused")
val saveAttachments = bundledPlugin("saveAttachments", "Save message attachments",
    "Client-only: Adds Save attachment to a message's hold menu, so pictures and files go straight to Downloads.")

@Suppress("unused")
val remindMe = bundledPlugin("remindMe", "Remind me later",
    "Client-only: Adds Remind me later to a message's hold menu, with the reminder kept on the phone across restarts.")

@Suppress("unused")
val pronounTags = bundledPlugin("pronounTags", "Show pronouns next to names",
    "Shows the pronouns on someone's Discord profile beside their name in chat, asking PronounDB with only the user ID when a profile has none.")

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
val localNicknames = bundledPlugin("localNicknames", "Local user nicknames",
    "Client-only: Give any user your own nickname in chat and replies. Stored offline and visible only on this phone.")

@Suppress("unused")
val betterFolders = bundledPlugin("betterFolders", "Auto-close server folders",
    "Automatically closes other server folders when you open one, or collapses all folders on startup.")

@Suppress("unused")
val wordMute = bundledPlugin("wordMute", "Mute keywords & long messages",
    "Client-only: Collapse or hide chat messages matching your words, regex patterns, or a length limit on this phone.")

@Suppress("unused")
val lastSeen = bundledPlugin("lastSeen", "Local last seen tracker",
    "Client-only: Passively records locally when users were last seen sending messages, typing, in voice, or online.")

@Suppress("unused")
val noMosaic = bundledPlugin("noMosaic", "Disable media mosaic grid",
    "Client-only: Shows multiple photos and videos one per row instead of cropping them into a mosaic grid.")

internal const val EMBED_VIEW = "Lfc/u;"
internal const val EMBED_URL = "Lca/c;->h:Ljava/lang/String;"
internal const val ROUND_CORNERS = "Lxg/c;->b(Landroid/view/View;I)V"
internal const val EMOJI_CORNERS = "Lapp/fifix/chat/EmojiCorners;"

/**
 * Discord's native EmbedView (`Lfc/u;->b` in 355.10) rounds itself, its image grid, its single image and its thumbnail
 * with four [ROUND_CORNERS] calls in a row on every bind, then asks whether the embed is only an image. An emoji sent as
 * a link is such an embed, so right after those calls the view, the single image and the embed's link go to
 * [EMOJI_CORNERS], which undoes the clip for emoji links only.
 * The radius register is free by then: Discord overwrites it two instructions later, which is checked here.
 */
internal fun squareEmojiEmbeds(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val insns = method.implementation?.instructions?.toList() ?: throw PatchException("EmbedView bind has no code")
    requireUnpatched(method, "fifix-")
    fun target(index: Int) = (insns.getOrNull(index) as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
    fun written(index: Int) = (insns.getOrNull(index) as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA
    val rounds = insns.indices.filter { target(it) == ROUND_CORNERS }
    val first = rounds.firstOrNull() ?: throw PatchException("EmbedView no longer rounds its corners")
    if (rounds != (first..first + 3).toList()) throw PatchException("EmbedView's corner rounding changed")
    val calls = rounds.map { insns[it] as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c }
    val root = calls[0].registerC
    val media = calls[2].registerC
    val radius = calls[0].registerD
    val next = first + 4
    if (calls.any { it.registerD != radius } || target(next)?.endsWith("(Lca/c;)Z") != true ||
        insns[next + 1].opcode != Opcode.MOVE_RESULT || insns[next + 2].opcode != Opcode.CONST_4 || written(next + 2) != radius)
        throw PatchException("EmbedView's code after its corner rounding changed")
    if (insns.indices.none { it < first && target(it) == EMBED_URL }) throw PatchException("EmbedView no longer reads the embed's link")
    val embed = (insns[next] as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c).registerC
    method.addInstructions(next, """
        iget-object v$radius, v$embed, $EMBED_URL
        invoke-static {v$root, v$media, v$radius}, $EMOJI_CORNERS->square(Landroid/view/View;Landroid/view/View;Ljava/lang/String;)V
    """)
}

@Suppress("unused")
val sharpEmojiCorners = bytecodePatch(
    name = "Sharp emoji corners",
    description = "Client-only: Custom and animated (Nitro) emojis in chat are drawn with sharp corners instead of rounded ones, including emojis sent as links. Only how this phone draws them; the emoji images themselves never change. Thanks to @itserenx for the suggestion (#23).",
    default = true,
) {
    compatibleWith(discord)
    section(APPEARANCE)
    dependsOn(fifixSettings)
    extendWith("extensions/chat.mpe")
    execute {
        additionalSelections += "sharpEmojiCorners"
        squareEmojiEmbeds(Fingerprint(definingClass = EMBED_VIEW, name = "b", returnType = "V").method)
    }
}

@Suppress("unused")
val copyEmojiName = bundledPlugin("copyEmojiName", "Copy emoji name",
    "Safe: Adds Copy emoji name to the emoji long-press sheet, so you can paste :name: anywhere.")

@Suppress("unused")
val aiTextHelper = bundledPlugin("aiTextHelper", "AI text helper",
    "Client-only: Rewrites text with your own OpenAI-compatible endpoint and key. Text goes only to the endpoint you set; Fifix has no server in the middle.")

@Suppress("unused")
val shareMediaAsFile = bundledPlugin("shareMediaAsFile", "Share media as file",
    "Client-only: Share in the full-screen viewer sends the picture or video itself, not its link. Turns on Discord's own file sharing, which Discord is still testing. Only on this phone.")

@Suppress("unused")
val originalQuality = bundledPlugin("originalQuality", "Send original quality",
    "Photos and videos you send upload as they are, not as Discord's smaller, compressed copy, with an optional Wi-Fi-only toggle. HEIC photos still become JPEG. Videos over your limit still shrink to fit; pair with Compress big files for oversized photos.")

@Suppress("unused")
val silentRead = bundledPlugin("silentRead", "Ghost read (no read receipts)",
    "Client-only: Blocks automatic mark-as-read receipts across servers or DMs with manual bypass and auto-ack on send.")

@Suppress("unused")
val channelNotes = bundledPlugin("channelNotes", "Local channel notes",
    "Save private offline notes per channel, thread, or DM directly from the channel hold menu and Fifix settings.")

@Suppress("unused")
val readingAnchor = bundledPlugin("readingAnchor", "Local reading anchor",
    "Pin one offline resume-reading message per channel from the message hold menu and jump back anytime.")

@Suppress("unused")
val swipeGuards = bundledPlugin("swipeGuards", "Disable chat swipe gestures",
    "Stops accidental swipe-to-reply and swipe-for-member-list gestures in chat.")

@Suppress("unused")
val hideReactions = bundledPlugin("hideReactions", "Hide message reactions",
    "Hides all reactions or Nitro Super Reactions locally in chat on this phone.")

@Suppress("unused")
val unreadDigest = bundledPlugin("unreadDigest", "Unread & mentions inbox",
    "Searchable inbox of all unread channels, mentions, and DMs with 1-tap jump and mark-read.")

@Suppress("unused")
val linkSafety = bundledPlugin("linkSafety", "Suspicious link shield",
    "Warns before opening punycode, direct-IP, @-redirect, lookalike, or blocked-domain links and flags them in chat.")

@Suppress("unused")
val collapseCategories = bundledPlugin("collapseCategories", "Collapse server categories",
    "Adds Collapse/Expand all categories to server and channel hold menus, with accordion mode and a per-server toggle list.")

@Suppress("unused")
val quickPins = bundledPlugin("quickPins", "Quick pinned messages",
    "Opens pinned messages in one tap from any channel or thread hold menu and adds an optional channel header button.")

@Suppress("unused")
val hideIcymi = bundledPlugin("hideIcymi", "Hide ICYMI tab & feeds",
    "Hides Discord's 'In Case You Missed It' experiment, home tab, and feed prompts cleanly without breaking React hooks.")

@Suppress("unused")
val messageRequests = bundledPlugin("messageRequests", "Message request tools",
    "Adds a quick triage bar and bulk accept/dismiss tools for filtered DM message requests and spam.")

@Suppress("unused")
val pollTools = bundledPlugin("pollTools", "Poll power tools",
    "Adds instant poll result copy from message hold menus plus quick poll presets in the poll builder.")

@Suppress("unused")
val codecControl = bundledPlugin("codecControl", "Codec & voice quality control",
    "Unlocks Voice Activity everywhere and lets you prefer AV1/HEVC hardware codecs, H.264 compatibility, or higher Go Live bitrates.")

internal const val VOICE_SPEED = "Lapp/fifix/audio/VoiceSpeed;"

private fun assertParamUnwritten(
    method: com.android.tools.smali.dexlib2.iface.Method,
    beforeIndex: Int,
    paramIndex: Int,
    label: String
) {
    val impl = method.implementation ?: throw PatchException("$label: ${method.definingClass}->${method.name} has no implementation")
    var totalParamRegs = if (java.lang.reflect.Modifier.isStatic(method.accessFlags)) 0 else 1
    var paramOffset = -1
    var cursor = 0
    if (!java.lang.reflect.Modifier.isStatic(method.accessFlags)) {
        if (paramIndex == 0) paramOffset = 0
        cursor = 1
    }
    for (type in method.parameterTypes) {
        if (cursor == paramIndex && paramOffset < 0) paramOffset = cursor
        val width = if (type.toString() == "J" || type.toString() == "D") 2 else 1
        cursor += width
        totalParamRegs += width
    }
    if (paramOffset < 0) throw PatchException("$label: invalid parameter index p$paramIndex")
    val targetReg = impl.registerCount - totalParamRegs + paramOffset
    val code = impl.instructions.toList()
    for (i in 0 until minOf(beforeIndex, code.size)) {
        val ins = code[i]
        if (!ins.opcode.setsRegister()) continue
        val written = (ins as? OneRegisterInstruction)?.registerA ?: continue
        if (written == targetReg) {
            throw PatchException("$label: ${method.definingClass}->${method.name} overwrites p$paramIndex (v$targetReg) at instruction $i (${ins.opcode})")
        }
    }
}

internal fun injectVoiceSpeed(
    method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    exoField: String,
    exoClass: String,
    setParamsMethod: String,
    paramsClass: String
) {
    val code = method.implementation?.instructions?.toList()
        ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")
    var paramRegs = if (java.lang.reflect.Modifier.isStatic(method.accessFlags)) 0 else 1
    for (type in method.parameterTypes) paramRegs += if (type == "J" || type == "D") 2 else 1
    val regs = method.implementation?.registerCount ?: 0
    if (regs - paramRegs < 3) throw PatchException("${method.definingClass}->${method.name} needs 3 local registers")
    val retIndex = code.lastIndex
    if (retIndex < 0 || code[retIndex].opcode != Opcode.RETURN_VOID)
        throw PatchException("${method.definingClass}->${method.name} does not end with return-void")
    assertParamUnwritten(method, retIndex, 0, "injectVoiceSpeed")
    requireUnpatched(method, VOICE_SPEED)
    // Not addInstructions: past index 0 it leaves labels pointing at Discord's own code instead of the lines added here.
    method.addInstructionsWithLabels(retIndex, """
        move-object/from16 v0, p0
        invoke-static {v0}, $VOICE_SPEED->speedFor(Ljava/lang/Object;)F
        move-result v0
        const/4 v1, 0x0
        cmpl-float v1, v0, v1
        if-lez v1, :fifix_skip_speed
        new-instance v1, $paramsClass
        const/high16 v2, 0x3f800000
        invoke-direct {v1, v0, v2}, $paramsClass-><init>(FF)V
        move-object/from16 v2, p0
        iget-object v2, v2, $exoField
        if-eqz v2, :fifix_skip_speed
        invoke-virtual {v2, v1}, $exoClass->$setParamsMethod($paramsClass)V
        :fifix_skip_speed
        nop
    """.trimIndent())
}

@Suppress("unused")
val voicePlayback = bytecodePatch(
    name = "Voice note speed & background play",
    description = "Adds playback speed control (1.0x-2.0x) and background playback for voice messages without affecting videos.",
    default = true,
) {
    compatibleWith(discord)
    section(VOICE_MEDIA)
    dependsOn(fifixSettings)
    extendWith("extensions/audio.mpe")
    execute {
        additionalSelections += "voicePlayback"

        insertAfterAppInit(
            Fingerprint(
                definingClass = "Lcom/discord/MainApplication;",
                name = "onCreate",
                returnType = "V",
                parameters = listOf()
            ).method,
            "invoke-static {p0}, $VOICE_SPEED->registerContext(Landroid/content/Context;)V"
        )

        val setRate = Fingerprint(
            definingClass = "Lcom/brentvatne/exoplayer/ReactExoplayerViewManager;",
            name = "setRate"
        ).originalMethod
        val setRateInsns = setRate.implementation?.instructions?.toList()
            ?: throw PatchException("ReactExoplayerViewManager.setRate has no implementation")
        val initFF = setRateInsns.mapNotNull {
            val ref = (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            if (it.opcode == Opcode.INVOKE_DIRECT && ref?.name == "<init>" &&
                ref.parameterTypes.map { t -> t.toString() } == listOf("F", "F") && ref.returnType == "V") ref else null
        }.firstOrNull() ?: throw PatchException("PlaybackParameters.<init>(FF) not found in setRate")
        val paramsClass = initFF.definingClass
        val setParams = setRateInsns.mapNotNull {
            val ref = (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            if (it.opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.parameterTypes?.map { t -> t.toString() } == listOf(paramsClass) && ref.returnType == "V") ref else null
        }.firstOrNull() ?: throw PatchException("ExoPlayer setPlaybackParameters($paramsClass) not found in setRate")
        val exoClass = setParams.definingClass
        val setParamsName = setParams.name

        val audioInit = Fingerprint(
            parameters = listOf("Landroid/content/Context;"),
            returnType = "V",
            strings = listOf("onCoreStateChanged(Lcom/discord/media_player/MediaPlayer\$Event;)V")
        ).method
        val initInsns = audioInit.implementation?.instructions?.toList()
            ?: throw PatchException("AudioPlayerManager init has no implementation")
        val sputIdx = initInsns.indexOfFirst { ins ->
            if (ins.opcode != Opcode.SPUT_OBJECT) return@indexOfFirst false
            val ref = (ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.FieldReference ?: return@indexOfFirst false
            ref.definingClass == audioInit.definingClass && ref.type.startsWith("L")
        }
        if (sputIdx < 0) throw PatchException("AudioPlayerManager player field missing")
        val playerReg = (initInsns[sputIdx] as OneRegisterInstruction).registerA
        requireUnpatched(audioInit, VOICE_SPEED)
        audioInit.addInstructions(
            sputIdx + 1,
            "invoke-static/range {v$playerReg .. v$playerReg}, $VOICE_SPEED->registerVoicePlayer(Ljava/lang/Object;)V"
        )

        val playMatch = Fingerprint(
            returnType = "V",
            strings = listOf("mediaSource"),
            custom = fun(method, classDef): Boolean {
                val p = method.parameterTypes.map { it.toString() }
                return p.size == 4 && p[1] == "Z" && p[2] == "J" &&
                    classDef.fields.any { it.type == exoClass } &&
                    classDef.methods.any { it.name == "release" }
            }
        )
        val playMethod = playMatch.method
        val playClass = playMatch.classDef
        val exoField = playClass.fields.single { it.type == exoClass }
        val exoFieldStr = "${playClass.type}->${exoField.name}:${exoField.type}"
        val resumeName = playClass.methods.single { m ->
            m.parameterTypes.isEmpty() && m.returnType == "V" &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                        as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                        ?.let { it.definingClass == exoClass && it.name == "getDuration" && it.returnType == "J" } == true
                } == true
        }.name
        val resumeMethod = Fingerprint(
            definingClass = playClass.type,
            name = resumeName,
            parameters = emptyList(),
            returnType = "V"
        ).method

        injectVoiceSpeed(playMethod, exoFieldStr, exoClass, setParamsName, paramsClass)
        injectVoiceSpeed(resumeMethod, exoFieldStr, exoClass, setParamsName, paramsClass)
    }
}

@Suppress("unused")
val keepBluetoothAudioClear = bytecodePatch(
    name = "Keep Bluetooth audio clear in calls",
    description = "Headphones stay in music quality in calls. Your phone's mic picks up your voice.",
    default = true,
) {
    compatibleWith(discord)
    section(VOICE_MEDIA)
    dependsOn(fifixSettings)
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
