package app.venus.patches

import app.neptune.patches.DiscordBuild
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.PatchBuilder
import com.android.tools.smali.dexlib2.AccessFlags

internal val discord = Compatibility(
    packageName = "com.discord",
    name = "Discord",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x5865F2,
    targets = listOf(AppTarget(
        version = DiscordBuild.VERSION,
        versionCode = DiscordBuild.VERSION_CODE,
        minSdk = 26
    ))
)

/** Section headings in Morphe's patch list. */
internal const val PLUGINS = "Features"
internal const val PRIVACY = "Privacy"

/** Groups a patch under a heading in Morphe. A patcher without categories just shows a flat list. */
internal fun PatchBuilder<*>.section(name: String) {
    try { category(name) } catch (_: LinkageError) { }
}

/** The runtime version recorded next to the injected prelude, read from bootstrap.js itself. */
private fun runtimeRevision(source: String): String =
    Regex("""const revision\s*=\s*"([^"]+)"""").find(source)?.groupValues?.get(1)
        ?: throw PatchException("Neptune runtime revision missing")

// Reset per run: Manager can reuse a loaded bundle for multiple selections.
private var pickerSelected = false
private var voiceSelected = false
private var copyBiosSelected = false
private var favouriteAnythingSelected = false
private var freeNitroSelected = false
private var questAgentGuarded = false
private var messageGutterGuarded = false
private val additionalSelections = mutableSetOf<String>()
/** Turns on a runtime feature from a patch kept in another file. */
internal fun selectRuntimeFeature(key: String) { additionalSelections += key }
internal val discordBundleGuard = rawResourcePatch {
    execute {
        HbcPrivacy.verifyOriginal(get("assets/index.android.bundle"))
        checkNativeLibraries(this)
    }
}

/** Every Discord build ships this in lib/<abi>/; an ABI without it can't start React Native. */
private const val NATIVE_PROBE = "/libreactnative.so"

/**
 * Stops patching a Discord that can't start on this phone, instead of installing one that crashes instantly.
 *
 * APKPure's XAPK and Uptodown's bundle carry the same base.apk as APKMirror's APKM, but only the splits for the phone
 * they were fetched for, often just `config.armeabi_v7a`. Discord's native code (libreactnative, libkv_storage,
 * liblibdiscore-rn-jsi-module…) lives only in those ABI splits, never in base.apk. So the merged APK Morphe patches
 * either has no `lib/` at all (Morphe Manager's "Optimize for device architecture" drops the 32-bit split on a 64-bit
 * phone) or none for the phone's own ABI. Android then installs it with no native libraries (`primaryCpuAbi=null`), and
 * Discord dies before drawing anything with `UnsatisfiedLinkError: dlopen failed: library "libkv_storage.so" not found`.
 * That's what the S23 Ultra in #158 and the Tab A7 in #147 logged. APKMirror's APKM has all four ABIs, so it never
 * hit this.
 *
 * Reads only the archive's entry names (no extraction). Where the phone's ABIs can't be read ([deviceAbis]; always on
 * a computer), only an APK with no Discord native code at all is refused. A patcher too old to list entries skips the
 * check.
 */
private fun checkNativeLibraries(context: app.morphe.patcher.patch.ResourcePatchContext) {
    val entries = try {
        context.listApkEntries("lib/")
    } catch (_: LinkageError) {
        return
    }
    val shipped = nativeAbis(entries)
    val problem = nativeLibraryProblem(shipped, deviceAbis()) ?: return
    throw PatchException("Neptune Patches: $problem")
}

/** The ABIs whose `lib/<abi>/` folder has Discord's React Native library, in archive order. */
internal fun nativeAbis(entries: Collection<String>): List<String> {
    val abis = LinkedHashSet<String>()
    for (name in entries) {
        if (!name.startsWith("lib/") || !name.endsWith(NATIVE_PROBE)) continue
        val abi = name.substring(4, name.length - NATIVE_PROBE.length)
        if (abi.isNotEmpty() && '/' !in abi) abis += abi
    }
    return abis.toList()
}

/**
 * Why a Discord APK with native code for [shipped] ABIs can't run on a phone that supports [device] ABIs (null when
 * unknown, as on a computer), or null when it can.
 */
internal fun nativeLibraryProblem(shipped: List<String>, device: List<String>?): String? {
    val apkm = "Use the full Discord ${DiscordBuild.VERSION} APKM from APKMirror, which has all 4 architectures. APKPure and " +
        "Uptodown files only carry the parts for one kind of phone."
    if (shipped.isEmpty()) return "This Discord file has none of Discord's native libraries, so it would crash as " +
        "soon as it opens. $apkm If you must use one, turn off \"Optimize for device architecture\" in Morphe's " +
        "settings and patch again."
    if (device == null || device.isEmpty() || shipped.any { it in device }) return null
    return "This Discord file only has native libraries for ${shipped.joinToString()}, but this phone only runs " +
        "${device.joinToString()}, so Discord can't run from it. $apkm"
}

private val log = java.util.logging.Logger.getLogger("Neptune")

/**
 * The ABIs this phone runs, most preferred first (what `Build.SUPPORTED_ABIS` holds), or null off a phone, as with
 * Morphe CLI on a computer.
 *
 * Morphe Manager patches in a HotSpot JVM it embeds, not in Android's runtime, so `android.os.Build` doesn't exist
 * there: reading only that saw every phone as a computer, and a 32-bit-only file passed on a 64-bit-only phone. The
 * list Build reads, `ro.product.cpu.abilist`, comes from the partitions' build.prop files, which any app can read, so
 * those are read next, then `getprop`. Anything unreadable gives null, which only refuses a file with no native code.
 */
internal fun deviceAbis(): List<String>? {
    buildSupportedAbis()?.let { log.info("Neptune: phone ABIs from Build: ${it.joinToString()}"); return it }
    if (System.getenv("ANDROID_ROOT") == null && !java.io.File("/system/build.prop").isFile) return null
    abisFromBuildProps(BUILD_PROPS.mapNotNull(::readOrNull))?.let {
        log.info("Neptune: phone ABIs from build.prop: ${it.joinToString()}"); return it
    }
    getpropAbis()?.let { log.info("Neptune: phone ABIs from getprop: ${it.joinToString()}"); return it }
    linkerAbis()?.let { log.info("Neptune: phone ABIs from its linkers: ${it.joinToString()}"); return it }
    log.warning("Neptune: couldn't read this phone's ABIs; only checking that Discord's native libraries are there")
    return null
}

/** Read reflectively: patches build without Android, and Morphe Manager's JVM doesn't have it. */
private fun buildSupportedAbis(): List<String>? = try {
    (Class.forName("android.os.Build").getField("SUPPORTED_ABIS").get(null) as? Array<*>)
        ?.mapNotNull { (it as? String)?.trim()?.takeIf(String::isNotEmpty) }?.takeIf { it.isNotEmpty() }
} catch (_: Throwable) {
    null
}

/** In the order init loads them, so a later file wins like it does on the phone. */
private val BUILD_PROPS = listOf(
    "/system/build.prop", "/system/system/build.prop", "/system_ext/etc/build.prop", "/vendor/build.prop",
    "/vendor/default.prop", "/odm/etc/build.prop", "/vendor/odm/etc/build.prop", "/product/etc/build.prop"
)

private fun readOrNull(path: String): String? = try {
    java.io.File(path).takeIf { it.isFile && it.length() < 4L * 1024 * 1024 }?.readText()
} catch (_: Throwable) {
    null
}

/**
 * `ro.product.cpu.abilist` as init builds it from [texts] (build.prop contents): the property itself when a file sets
 * it, otherwise the first partition in Android's default `ro.product.property_source_order` that sets
 * `ro.<partition>.product.cpu.abilist64`/`abilist32` (64-bit first) or `ro.<partition>.product.cpu.abilist`.
 */
internal fun abisFromBuildProps(texts: List<String>): List<String>? {
    val props = HashMap<String, String>()
    for (text in texts) for (raw in text.lineSequence()) {
        val line = raw.trim()
        if (line.isEmpty() || line.startsWith("#")) continue
        val eq = line.indexOf('=')
        if (eq > 0) props[line.substring(0, eq).trim()] = line.substring(eq + 1).trim()
    }
    fun list(key: String) = props[key]?.split(',')?.map(String::trim)?.filter(String::isNotEmpty)
    list("ro.product.cpu.abilist")?.takeIf { it.isNotEmpty() }?.let { return it }
    for (source in listOf("product", "odm", "vendor", "system_ext", "system")) {
        val bits64 = list("ro.$source.product.cpu.abilist64")
        val bits32 = list("ro.$source.product.cpu.abilist32")
        if (bits64 != null || bits32 != null) (bits64.orEmpty() + bits32.orEmpty()).takeIf { it.isNotEmpty() }?.let { return it }
        list("ro.$source.product.cpu.abilist")?.takeIf { it.isNotEmpty() }?.let { return it }
    }
    return null
}

/**
 * Last resort on ARM: a phone runs 32-bit code only if it has the 32-bit linker, which 64-bit-only phones (Galaxy S25,
 * Pixel 7 and later) don't ship. Null when the JVM isn't 64-bit ARM, where this can't tell.
 */
private fun linkerAbis(): List<String>? {
    if (System.getProperty("os.arch") != "aarch64" || !java.io.File("/system/bin/linker64").exists()) return null
    return if (java.io.File("/system/bin/linker").exists()) listOf("arm64-v8a", "armeabi-v7a", "armeabi") else listOf("arm64-v8a")
}

/** Next to last: the property itself. The embedded JVM may be unable to start processes, so any failure is null. */
private fun getpropAbis(): List<String>? = try {
    val process = ProcessBuilder("/system/bin/getprop", "ro.product.cpu.abilist").redirectErrorStream(true).start()
    try {
        if (!process.waitFor(3, java.util.concurrent.TimeUnit.SECONDS)) null
        else process.inputStream.bufferedReader().readText().split(',').map(String::trim).filter(String::isNotEmpty)
            .takeIf { it.isNotEmpty() }
    } finally {
        process.destroy()
    }
} catch (_: Throwable) {
    null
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
        val bootstrap = object {}.javaClass.getResourceAsStream("/venus/bootstrap.js")
            ?.bufferedReader()?.use { it.readText() }
            ?: throw PatchException("Neptune runtime asset missing from bundle")
        val asset = get("assets/venus/bootstrap.js", false)
        asset.parentFile.mkdirs()
        val selected = bootstrap.replace(
            "/*__FEATURES__*/",
            "{picker:$pickerSelected,voice:$voiceSelected,copyBios:$copyBiosSelected," +
                "favouriteAnything:$favouriteAnythingSelected,freeNitro:$freeNitroSelected," +
                listOf("noTyping", "quickDelete", "noDelete", "jumpToTop", "hiddenChannels", "pastelize", "platformIndicators", "reviewDB", "readAll", "quests", "badges", "systemFont",
                    "systemEmoji", "gestures", "validUser", "youBarSettings", "splitMessages", "translate", "userNotif", "accountSwitcher", "appIcons", "nitroThemes", "customThemes", "materialYou", "iconPacks", "messageHighlight", "serverInfo", "serverEdit", "fixEmbeds", "tenorGifs", "hideBlocked", "bulkDelete", "experiments", "cleanChannels", "noHandsfree", "voiceOptions", "anonFiles", "staffTag", "removedAlerts", "fullImages", "hideAnything", "alwaysTrust", "noConfirmPin", "clickableMentions", "expandBar", "quietReplies", "silentLeave", "guildLurk", "compressUploads", "timeoutDuration", "dndBanners", "landscapeFull", "voiceDownload", "cloneExpressions", "listenAlong", "silentEdit", "silentDelete", "localEdit", "localBookmarks", "customIdle", "mutualGroupDMs", "fastDeleteChannels", "pauseInvites", "platformSpoof", "backgroundMedia", "viewRaw", "fakeDeafen", "timezones", "profileMedia", "copyMention")
                    .joinToString(",") { "$it:${it in additionalSelections}" } + "}"
        )
        asset.writeText(selected)
        // One main bundle load: the prelude runs inside the existing HBC98 global entry,
        // so RN cannot mark a separate bootstrap bundle ready or flush native calls early.
        val injected = HbcPrelude.inject(get("assets/index.android.bundle"), selected)
        get("assets/venus/injection.json", false).writeText(
            "{\"revision\":\"${runtimeRevision(bootstrap)}\",\"prefixSize\":${injected.prefixSize}," +
                "\"originalCodeSize\":${injected.originalCodeSize},\"codeOffset\":${injected.codeOffset}}"
        )
    }
}

internal val packagedDiscordBundle = bytecodePatch {
    dependsOn(discordBundleGuard)
    execute {
        pinPackagedDiscordBundle(named(
            definingClass = BUNDLE_UPDATER,
            name = "getBundle",
            returnType = "Lcom/discord/bundle_updater/BundleUpdater\$OtaBundle;",
            parameters = listOf()
        ).method)
        skipLaunchOtaChecks(LaunchOtaCheck.method)
    }
}

/**
 * Discord ships two clients in one APK: React Native, which Venus modifies, and Phoenix, its native Rust
 * client (com.discord.nativeapp). This check decides at every launch, and for push messages and the
 * background host, whether Phoenix runs; a server rollout can turn it on for any install. When it answers
 * false Discord takes its own "launching React Native" path: Phoenix's activity never opens and
 * FatClient never starts, so the Venus bundle and settings are always what you get.
 */
private object PhoenixLaunchChoice : Fingerprint(
    definingClass = "Lcom/discord/phoenix_launch/PhoenixLaunch;",
    returnType = "Z",
    filters = listOf(string("Phoenix didn't stay up for 3 launches", StringComparisonType.STARTS_WITH)),
)

internal val reactNativeClient = bytecodePatch {
    execute {
        val method = PhoenixLaunchChoice.method
        if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.parameterTypes.size != 1)
            throw PatchException("Discord's Phoenix launch check changed")
        method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}

internal const val BUNDLE_UPDATER = "Lcom/discord/bundle_updater/BundleUpdater;"
/** Instructions [skipLaunchOtaChecks] adds before Discord's own code, counting the nop its label lands on. */
internal const val OTA_GUARD_SIZE = 4

/**
 * BundleUpdater's update check, found by shape: R8 folds the instance method into its static default-arguments
 * wrapper and narrows the callback to one of its lambda classes, so neither its name nor its exact signature
 * lasts. It is the static method of BundleUpdater that takes (BundleUpdater, flags, callback, default mask)
 * and returns the check's Future.
 */
internal fun isLaunchOtaCheck(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
    val parameters = method.parameterTypes.map { it.toString() }
    return AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Ljava/util/concurrent/Future;" &&
        method.definingClass == Names.cls(BUNDLE_UPDATER) && parameters.size == 4 && parameters[0] == method.definingClass &&
        parameters[1] == "I" && parameters[2].startsWith("L") && parameters[3] == "I"
}

// No accessFlags filter: Morphe compares flags exactly, and [isLaunchOtaCheck] checks STATIC whatever else is set.
private object LaunchOtaCheck : Fingerprint(
    returnType = "Ljava/util/concurrent/Future;",
    custom = { method, _ -> isLaunchOtaCheck(method) }
)

/**
 * Discord checks for an over-the-air JS bundle every time an activity opens, and after a crash it blocks
 * the first screen until that check (and any download) finishes. Venus always runs the packaged bundle
 * (see [pinPackagedDiscordBundle]), so those bundles were downloaded, unpacked and stored for nothing,
 * using network, disk and CPU while Discord starts. Launch checks pass no callback: they now return no
 * Future, which every caller already handles (Discord does the same while a check is running). A check
 * with a callback, such as the developer "check for update and reload" action, runs unchanged.
 * Static (updater, flags, callback, mask) with at least one local: p2 is the callback, v0 is free.
 */
internal fun skipLaunchOtaChecks(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("OTA check has no code")
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.definingClass != Names.cls(BUNDLE_UPDATER) ||
        method.parameterTypes.size != 4 || method.returnType != "Ljava/util/concurrent/Future;" ||
        implementation.registerCount - 4 < 1)
        throw PatchException("BundleUpdater's update check ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        if-nez p2, :venus_ota_check
        const/4 v0, 0x0
        return-object v0
        :venus_ota_check
        nop
    """)
}

/**
 * Pins JS to the packaged bundle Venus inspected and patched: BundleUpdater.getBundle answers that no
 * over-the-air bundle is installed, and every caller then loads assets://index.android.bundle (the loader,
 * the crash reporter's release name and the installed-commit lookup all handle that case).
 */
internal fun pinPackagedDiscordBundle(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.isNotEmpty() || method.returnType != Names.cls("Lcom/discord/bundle_updater/BundleUpdater\$OtaBundle;") ||
        (method.implementation?.registerCount ?: 0) < 1)
        throw PatchException("BundleUpdater.getBundle ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        const/4 v0, 0x0
        return-object v0
    """)
}

/** Copies every language file from the bundle into the APK's assets/venus/i18n. */
private val i18nAssets = rawResourcePatch {
    execute {
        val index = object {}.javaClass.getResourceAsStream("/venus/i18n/index.txt")?.bufferedReader()?.use { it.readText() }
            ?: throw PatchException("Neptune language list missing from bundle")
        val folder = get("assets/venus/i18n", false)
        folder.mkdirs()
        for (code in index.lines().map { it.trim() }.filter { it.isNotEmpty() }) {
            if (!Regex("^[A-Za-z-]{2,10}$").matches(code)) throw PatchException("Bad language code $code")
            val bytes = object {}.javaClass.getResourceAsStream("/venus/i18n/$code.json")?.use { it.readBytes() }
                ?: throw PatchException("Neptune language $code missing from bundle")
            java.io.File(folder, "$code.json").writeBytes(bytes)
        }
    }
}

internal const val LANGUAGES = "Lapp/venus/i18n/Languages;"
/** Instructions [languageBridge] adds before Discord's own readAsset code, counting the nop its label lands on. */
internal const val LANGUAGE_BRIDGE_SIZE = 11

/**
 * Venus settings languages: assets/venus/i18n/<code>.json, read through FileModule.readAsset with a private prefix
 * (readAsset(uri, encoding, promise): p1 is the URI, p3 the Promise). Discord's own readAsset calls fall through.
 * Its own method, like the voice and font bridges: each FileModule method gets at most one Venus guard.
 */
internal fun languageBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 4 < 2)
        throw PatchException("FileModule.readAsset ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        const-string v0, "venus-i18n-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :venus_original_asset
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, p3, v0}, $LANGUAGES->dispatch(Ljava/lang/String;${PROMISE}Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :venus_original_asset
        return-void
        :venus_original_asset
        nop
    """)
}

/** Hidden helper of Venus settings: the language files and the bridge that reads them. */
internal val settingsLanguages = bytecodePatch {
    dependsOn(discordBundleGuard, i18nAssets)
    extendWith("extensions/i18n.mpe")
    execute {
        languageBridge(named(
            definingClass = FILE_MODULE,
            name = "readAsset",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE)
        ).method)
    }
}

internal const val DIAGNOSTICS = "Lapp/venus/diag/Diagnostics;"
/** Instructions [diagnosticsBridge] adds before Discord's own clearFolder code, counting the nop its label lands on. */
internal const val DIAGNOSTICS_BRIDGE_SIZE = 9

/**
 * Lets Venus settings read crash reports, the phone's details and Discord's logcat, and preview the crash screen.
 * clearFolder(storageDir, path, promise): p1 is the folder, p2 the path, p3 the Promise. Discord only ever passes "cache"
 * or "documents" as the folder, so a request with the private prefix can't be one of its own. No other Venus guard uses it.
 */
internal fun diagnosticsBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 4 < 2)
        throw PatchException("FileModule.clearFolder ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        const-string v0, "venus-diag-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :venus_clear_folder
        invoke-static {p1, p2, p3}, $DIAGNOSTICS->dispatch(Ljava/lang/String;Ljava/lang/String;$PROMISE)Z
        move-result v1
        if-eqz v1, :venus_clear_folder
        return-void
        :venus_clear_folder
        nop
    """)
}

/**
 * Where code may run right after MainApplication.onCreate's super call. R8 may first copy `this` to a low register
 * (358.15 does, with 18 registers), so leading moves are skipped.
 */
internal fun afterSuperOnCreate(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Int {
    val code = method.implementation?.instructions?.toList() ?: throw PatchException("MainApplication.onCreate has no code")
    val moves = setOf(com.android.tools.smali.dexlib2.Opcode.MOVE_OBJECT, com.android.tools.smali.dexlib2.Opcode.MOVE_OBJECT_FROM16,
        com.android.tools.smali.dexlib2.Opcode.MOVE_OBJECT_16)
    val index = code.indexOfFirst { it.opcode !in moves }
    val call = code.getOrNull(index)
    val target = (call as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
    if (call?.opcode !in setOf(com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER, com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER_RANGE) ||
        target != "Landroid/app/Application;->onCreate()V")
        throw PatchException("MainApplication.onCreate no longer starts with super.onCreate()")
    return index + 1
}

/** Calls [owner].init(Context) right after MainApplication.onCreate's super call; the range form reaches p0 in any frame. */
internal fun initAfterSuperOnCreate(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, owner: String) =
    method.addInstructions(afterSuperOnCreate(method), "invoke-static/range {p0 .. p0}, $owner->init(Landroid/content/Context;)V")

/** Installs the crash catcher right after Application.onCreate's super call, before Discord starts anything else. */
internal fun readDiagnostics(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) =
    initAfterSuperOnCreate(method, DIAGNOSTICS)

internal const val NATIVE_LIBRARIES = "Lapp/venus/diag/NativeLibraries;"
/** React Native's DirectApkSoSource (minified to `c`): maps native libraries straight from the APKs. */
internal const val DIRECT_APK_SO_SOURCE = "Lcom/facebook/soloader/c;"

/**
 * Root mount installs: one copy of Discord's native libraries, not two. A mount lays the patched APK, which carries
 * every library itself, over base.apk while the stock splits stay installed. Android's loader then takes
 * libreactnative, libfbjni and libc++_shared from base.apk and SoLoader takes them from split_config.<abi>.apk, and two
 * React Native copies crashed Discord on launch ("'AppState' could not be found"). [NativeLibraries.soLoaderFolders]
 * trims SoLoader's folders to base.apk's when base.apk ships React Native and split folders exist; a normal or Shizuku
 * install has one folder and nothing changes.
 *
 * The call goes right after the constructor stores its folder set (`iput-object vX, p0, c`) and passes only that
 * register: the store just proved to the verifier that it holds a HashSet. Never pass p1 (the Context) from there: the
 * constructor reuses it for the split paths, and a String[] handed over as a Context made ART reject the whole class
 * (VerifyError on launch). Not before the store either: the null check and the split loop both jump straight to it,
 * so code placed in front of it was skipped on exactly the mount path.
 */
internal fun oneNativeLibraryCopy(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("DirectApkSoSource has no constructor code")
    val code = implementation.instructions.toList()
    val field = "$DIRECT_APK_SO_SOURCE->c:Ljava/util/HashSet;"
    val store = code.indexOfLast {
        it.opcode == com.android.tools.smali.dexlib2.Opcode.IPUT_OBJECT &&
            (it as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference.toString() == field
    }
    if (method.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;") || store < 0 ||
        code.none { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString() ==
            "Landroid/content/pm/ApplicationInfo;->splitSourceDirs:[Ljava/lang/String;" })
        throw PatchException("SoLoader's DirectApkSoSource ABI changed")
    val set = (code[store] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA
    if (set > 15) throw PatchException("DirectApkSoSource keeps its folder set in v$set, out of invoke-static's reach")
    // The store must be the last thing before the constructor returns, so the call after it runs on every path.
    if (code.getOrNull(store + 1)?.opcode != com.android.tools.smali.dexlib2.Opcode.RETURN_VOID || store + 2 != code.size)
        throw PatchException("DirectApkSoSource no longer returns right after storing its folder set")
    requireUnpatched(method, "venus-")
    method.addInstructions(store + 1, "invoke-static {v$set}, $NATIVE_LIBRARIES->soLoaderFolders(Ljava/util/HashSet;)V")
}

/** Hidden helper of Venus settings: the crash screen and the bridge to troubleshooting logs. */
internal val diagnostics = bytecodePatch {
    dependsOn(discordBundleGuard)
    extendWith("extensions/diag.mpe")
    execute {
        diagnosticsBridge(named(
            definingClass = FILE_MODULE,
            name = "clearFolder",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE)
        ).method)
        readDiagnostics(named(
            definingClass = "Lcom/discord/MainApplication;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf()
        ).method)
        oneNativeLibraryCopy(named(
            definingClass = DIRECT_APK_SO_SOURCE,
            name = "<init>",
            returnType = "V",
            parameters = listOf("Landroid/content/Context;")
        ).method)
    }
}

internal const val FOREGROUND_GUARD = "Lapp/venus/diag/ForegroundGuard;"
private const val FOREGROUND_SERVICE = "Lcom/discord/foreground_service/ForegroundService;"

/**
 * Sends each Service.startForeground call in [method] to [FOREGROUND_GUARD] with the same registers, so Android refusing
 * to promote the service stops it instead of crashing Discord. Returns how many calls it moved.
 */
internal fun guardForegroundStart(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Int {
    val calls = method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        val reference = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        instruction.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL &&
            reference?.definingClass == "Landroid/app/Service;" && reference.name == "startForeground"
    }.toList()
    for ((index, instruction) in calls) {
        val call = instruction as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
        val reference = (instruction as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference
            as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        val registers = listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG).take(call.registerCount)
        method.replaceInstruction(index, "invoke-static {${registers.joinToString { "v$it" }}}, " +
            "$FOREGROUND_GUARD->startForeground(Landroid/app/Service;${reference.parameterTypes.joinToString("")})V")
    }
    return calls.size
}

/** Hidden helper of Venus settings: Discord's foreground service stops instead of crashing when Android won't promote it. */
internal val foregroundServiceGuard = bytecodePatch {
    dependsOn(diagnostics)
    execute {
        // One call for Android 9 and older, one with the service type for Android 10 and newer.
        val moved = guardForegroundStart(named(
            definingClass = "Lcom/discord/foreground_service/utils/ForegroundServiceUtilsKt;",
            name = "startForegroundCompat",
            returnType = "V",
            parameters = listOf(FOREGROUND_SERVICE, FOREGROUND_SERVICE, "Landroid/app/Notification;")
        ).method)
        if (moved != 2) throw PatchException("startForegroundCompat makes $moved startForeground calls, expected 2")
    }
}

internal const val VIDEO_VIEW = "Lcom/brentvatne/exoplayer/ReactExoplayerView;"
private const val VIDEO_PLAYER = "$VIDEO_VIEW->player:Lcom/google/android/exoplayer2/SimpleExoPlayer;"
internal const val VIDEO_SEEK = "Lcom/google/android/exoplayer2/SimpleExoPlayer;->seekTo(JIIZ)V"

/** updateResumePosition() returns when the video's player is already released. */
internal fun guardResumePosition(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if ((method.implementation?.registerCount ?: 0) !in 2..16) throw PatchException("updateResumePosition ABI changed")
    method.addInstructions(0, """
        iget-object v0, p0, $VIDEO_PLAYER
        if-nez v0, :neptune_has_player
        return-void
        :neptune_has_player
        nop
    """)
}

/** onHostResume() seeks, then reads the player again to prepare it: it returns when the seek left no player. */
internal fun guardVideoResume(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Int {
    val code = method.implementation!!.instructions.toList()
    fun reference(index: Int) = (code.getOrNull(index) as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
    val seek = code.indices.singleOrNull { reference(it) == Names.smali(VIDEO_SEEK) } ?: throw PatchException("onHostResume no longer seeks once")
    val read = seek + 1
    if (code[read].opcode != com.android.tools.smali.dexlib2.Opcode.IGET_OBJECT || reference(read) != Names.smali(VIDEO_PLAYER))
        throw PatchException("onHostResume no longer reads the player after seeking")
    val player = (code[read] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA
    // Smali labels only encode right at index 0, so this branches to the method's own return.
    val body = method.implementation!!
    val end = code.indices.last { code[it].opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
    body.addInstruction(read + 1, com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t(
        com.android.tools.smali.dexlib2.Opcode.IF_EQZ, player, body.newLabelForIndex(end)))
    return read + 1
}

/** Hidden helper of Venus settings: a video whose player is released while Discord resumes no longer crashes Discord. */
internal val videoResumeGuard = bytecodePatch {
    execute {
        guardResumePosition(named(definingClass = VIDEO_VIEW, name = "updateResumePosition", returnType = "V", parameters = listOf()).method)
        guardVideoResume(named(definingClass = VIDEO_VIEW, name = "onHostResume", returnType = "V", parameters = listOf()).method)
    }
}

internal const val REMOTE_ICONS = "Lapp/neptune/diag/RemoteIcons;"
private const val URL_CONNECTION = "Ljava/net/URLConnection;"
internal const val URL_CONNECT = "$URL_CONNECTION->connect()V"
internal const val URL_INPUT_STREAM = "$URL_CONNECTION->getInputStream()Ljava/io/InputStream;"
private const val DECODE_STREAM = "Landroid/graphics/BitmapFactory;->decodeStream(Ljava/io/InputStream;)Landroid/graphics/Bitmap;"

/**
 * The coroutine of Discord's setReactIcon (react_asset_fetcher), which turns an icon's uri into a Drawable for native
 * views: a file path, a bundled asset, or a web link it downloads. R8 merges it with other coroutines into one class,
 * so it's found by what it does.
 */
internal fun isRemoteIconFetch(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
    if (method.name != "invokeSuspend") return false
    val refs = references(method)
    return URL_CONNECT in refs && URL_INPUT_STREAM in refs && DECODE_STREAM in refs &&
        "Landroid/graphics/drawable/Drawable;->createFromPath(Ljava/lang/String;)Landroid/graphics/drawable/Drawable;" in refs
}

private object RemoteIconFetch : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("null cannot be cast to non-null type java.net.HttpURLConnection"),
    custom = { method, _ -> isRemoteIconFetch(method) }
)

/**
 * Sends the icon download's connect() and getInputStream() (the one whose stream goes straight to decodeStream) to
 * [REMOTE_ICONS] with the same register, so a missing icon or no network can't crash Discord. Same instruction count
 * and registers. Returns how many calls it moved.
 */
internal fun guardRemoteIcon(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Int {
    val code = method.implementation?.instructions?.toList() ?: throw PatchException("${method.name} has no code")
    fun ref(i: Int) = ((code.getOrNull(i) as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference)?.toString()
    fun register(i: Int) = (code[i] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC
    val reads = code.indices.filter { i ->
        code[i].opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL && ref(i) == URL_INPUT_STREAM &&
            code.getOrNull(i + 1)?.opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT && ref(i + 2) == DECODE_STREAM
    }
    if (reads.size != 1) throw PatchException("Discord's icon download reads ${reads.size} streams into images, expected 1")
    val read = reads.single()
    val connect = (read - 1 downTo maxOf(0, read - 6)).firstOrNull { ref(it) == URL_CONNECT }
        ?: throw PatchException("Discord's icon download no longer connects right before reading")
    for ((at, call) in listOf(connect to "connect($URL_CONNECTION)V", read to "inputStream($URL_CONNECTION)Ljava/io/InputStream;")) {
        if (code[at].opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL || register(at) > 15)
            throw PatchException("Discord's icon download changed at $at")
        method.replaceInstruction(at, "invoke-static {v${register(at)}}, $REMOTE_ICONS->$call")
    }
    return 2
}

/** Hidden helper of Neptune settings: an icon that can't be downloaded is left empty instead of crashing Discord. */
internal val remoteIconGuard = bytecodePatch {
    dependsOn(diagnostics)
    execute { guardRemoteIcon(RemoteIconFetch.method) }
}

@Suppress("unused")
val venusSettings = bytecodePatch(
    name = "Neptune settings",
    description = "Adds Neptune to Discord's settings, where you turn each feature on or off, in your language. Needed by every feature."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(reactNativeClient, runtimeAssets, packagedDiscordBundle, passkeyErrorHint, settingsLanguages, diagnostics,
        foregroundServiceGuard, remoteIconGuard, videoResumeGuard)
}



@Suppress("unused")
val fileSizeOnPicker = rawResourcePatch(
    name = "Show file sizes when attaching",
    description = "Photos and videos in the picker show their size."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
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
    "Edit a message without the \"(edited)\" tag. Only works while your message is the latest one in the chat: Neptune sends the new text as a new message and deletes the old one. Older messages are edited the normal way.")

@Suppress("unused")
val silentDelete = bundledPlugin("silentDelete", "Delete without a trace",
    "Blanks your message before deleting it, so message loggers on other clients keep nothing.")

@Suppress("unused")
val localEdit = bundledPlugin("localEdit", "Edit messages on this phone",
    "Hold any message and change how it reads to you. Only you see the change.")

@Suppress("unused")
val localBookmarks = bundledPlugin("localBookmarks", "Local bookmarks",
    "Bookmark as many messages as you like. They're kept on this phone instead of your account.")

@Suppress("unused")
val customIdle = bundledPlugin("customIdle", "Custom idle time",
    "Choose how long Discord waits before setting you to Idle, or never. Discord's own time is 10 minutes.")

@Suppress("unused")
val mutualGroupDMs = bundledPlugin("mutualGroupDMs", "Mutual group DMs",
    "Profiles show the group DMs you share with that person.")

@Suppress("unused")
val fastDeleteChannels = bundledPlugin("fastDeleteChannels", "Fast delete channels",
    "Delete a channel without the confirmation, or hold it and tap Delete channel in its menu. Needs Manage Channels. There is no undo.")

@Suppress("unused")
val pauseInvites = bundledPlugin("pauseInvites", "Pause invites",
    "Hold a server's icon to pause its invites until you resume them, to stop a raid. Needs Manage Server.")

@Suppress("unused")
val platformSpoof = bundledPlugin("platformSpoof", "Platform spoof",
    "Show as desktop, web or console instead of mobile. Discord doesn't allow this and it could put your account at risk. Use at your own risk.")

@Suppress("unused")
val guildLurk = bundledPlugin("guildLurk", "Preview servers without joining",
    "Open a server from its ID or invite link and read it without joining. Based on GuildLurk by fshin.")

@Suppress("unused")
val quietReplies = bundledPlugin("quietReplies", "Reply without pinging",
    "Replies start with the ping off, so nobody gets pinged unless you turn it on.")

@Suppress("unused")
val timezones = bundledPlugin("timezones", "Time zones",
    "Set someone's time zone to see their local time on their messages and profile. Based on Timezones by Equicord.")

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
val copyMention = bundledPlugin("copyMention", "Copy mentions",
    "Copy anyone's mention from the ⋯ menu on their profile. Based on CopyUserMention by Cortex and castdrian.")

@Suppress("unused")
val profileMedia = bundledPlugin("profileMedia", "Download profile pictures and banners",
    "Open a profile picture or banner and save it from the ⋯ button, like photos in chat.")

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
val copyBios = rawResourcePatch(
    name = "Copy profile bios",
    description = "Hold a bio to select and copy it."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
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
    dependsOn(venusSettings)
    execute { favouriteAnythingSelected = true }
}

@Suppress("unused")
val freeNitro = rawResourcePatch(
    name = "Send Nitro stickers and emojis as links",
    description = "Sends Nitro emojis and stickers as links that show as the image."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    execute { freeNitroSelected = true }
}

@Suppress("unused")
val customVoiceMessages = bytecodePatch(
    name = "Send audio as voice messages",
    description = "Audio files are sent as voice messages. Android 10 or newer."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    extendWith("extensions/voice.mpe")
    execute {
        voiceSelected = true
        voiceBridge(named(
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
 * Each Discord method gets at most one Venus prefix. Morphe re-encodes an earlier prefix's branches
 * when a second one is inserted in front of it, and in 1.5.0 that left getSize's branches pointing
 * into the middle of an instruction: Android rejected FileModule and Discord froze on its icon.
 */
internal fun voiceBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if ((method.implementation?.registerCount ?: 0) - 3 < 2)
        throw PatchException("File bridge no longer has two safe scratch registers")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        const-string v0, "venus-voice-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :venus_original_size
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, p2, v0}, Lapp/venus/extension/VoiceProcessor;->dispatch(Ljava/lang/String;${PROMISE}Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :venus_original_size
        return-void
        :venus_original_size
        nop
    """)
}

internal const val MEDIA_COMPRESSOR = "Lapp/venus/compress/MediaCompressor;"
/** Instructions [compressBridge] adds before Discord's own removeFile code, counting the nop its label lands on. */
internal const val COMPRESS_BRIDGE_SIZE = 11

/**
 * Compress big files shrinks photos and audio natively. removeFile(storageDir, path, promise) is the one FileModule
 * Promise method no other Venus feature guards: p1 carries the private prefix and the request, p3 is the Promise.
 * Discord never passes a "venus-compress-v1:" folder, so its own calls fall straight through.
 */
internal fun compressBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 4 < 2)
        throw PatchException("FileModule.removeFile ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        const-string v0, "venus-compress-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :venus_original_remove
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, p3, v0}, $MEDIA_COMPRESSOR->dispatch(Ljava/lang/String;${PROMISE}Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :venus_original_remove
        return-void
        :venus_original_remove
        nop
    """)
}

/** Fails the patch, instead of freezing Discord, if another Venus prefix already sits in this method. */
internal fun requireUnpatched(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, marker: String) {
    val strings = method.implementation?.instructions?.mapNotNull {
        ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
    } ?: emptyList()
    val calls = method.implementation?.instructions?.mapNotNull {
        ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.definingClass
    } ?: emptyList()
    if (strings.any { it.startsWith(marker) } || calls.any { it.startsWith("Lapp/venus/") })
        throw PatchException("${method.definingClass}->${method.name} already has a Neptune guard; each method may only get one")
}

// Each feature is its own selectable patch, bundled offline in the Venus runtime.
private fun bundledPlugin(key: String, title: String, summary: String) = rawResourcePatch(
    name = title,
    description = summary
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    execute { additionalSelections += key }
}

@Suppress("unused")
val compressUploads = bytecodePatch(
    name = "Compress big files",
    description = "Photos, videos and audio over Discord's file size limit are made smaller to fit as you send them, instead of being refused."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    extendWith("extensions/compress.mpe")
    execute {
        additionalSelections += "compressUploads"
        compressBridge(named(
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
internal const val REPLY_BINDING = "Lcom/discord/chat/databinding/MessageViewReplyPreviewBinding;"
internal const val BRIDGE_MESSAGE = "Lcom/discord/chat/bridge/Message;"
/**
 * Instructions [pastelReplyText] adds before Discord's own reply text code, counting the nop its label lands on,
 * after the merged case check ([MergedCase.ONLY_SIZE] more).
 */
internal const val PASTEL_REPLY_GUARD_SIZE = 20

/**
 * The lambda that fills a reply preview's text, found by what it touches: R8 merges it with other lambdas into one
 * Function1 class, so neither its class nor its number lasts. It reads the preview's binding and asks the replied
 * message whether to show the role on the author's name.
 */
internal fun isReplyPreviewText(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
    if (method.name != "invoke" || method.returnType != "Ljava/lang/Object;" ||
        method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Object;")) return false
    val used = references(method)
    return Names.smali("$REPLY_PREVIEW->binding:$REPLY_BINDING") in used &&
        Names.smali("$BRIDGE_MESSAGE->getShouldShowRoleOnName()Z") in used
}

private object ReplyPreviewText : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ -> isReplyPreviewText(method) }
)

/**
 * Discord's reply preview paints the quoted text in one theme color, set once when the view is made, and
 * never reads the message's textColor, so Pastelize's "Color message text" never reached replies (#45).
 * Before the reply text is drawn, this sets it to the replied message's textColor, or Discord's own
 * color when there is none: Venus only sends textColor on a reply when it colors it. Recycled previews
 * get their color set each time. The lambda keeps the preview and the message in fields, which the guard
 * takes from the case's own code. Needs 3 locals: v0-v2.
 */
internal fun pastelReplyText(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("Reply preview text has no code")
    if (implementation.registerCount - 2 < 3) throw PatchException("MessageViewReplyPreview reply text ABI changed")
    requireUnpatched(method, "venus-")
    val preview = Names.cls(REPLY_PREVIEW)
    val case = mergedCase(method, "Reply preview text") { code -> code.any {
        it.opcode == com.android.tools.smali.dexlib2.Opcode.CHECK_CAST &&
            (it as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference.toString() == preview
    } } ?: throw PatchException("Reply preview text is no longer a merged lambda")
    val previewField = case.fieldCastTo(preview)
    val messageField = case.fieldCastTo(Names.cls(BRIDGE_MESSAGE))
    method.addInstructions(0, case.only("v2", "v0", "v1", "venus_reply_text") + """
        iget-object v1, v2, $messageField
        if-eqz v1, :venus_reply_text
        check-cast v1, $BRIDGE_MESSAGE
        invoke-virtual {v1}, $BRIDGE_MESSAGE->getTextColor()Ljava/lang/Integer;
        move-result-object v0
        if-nez v0, :venus_reply_color
        invoke-static {}, Lcom/discord/theme/ThemeManager;->getTheme()Lcom/discord/theme/DiscordThemeObject;
        move-result-object v0
        invoke-virtual {v0}, Lcom/discord/theme/DiscordThemeObject;->getInteractiveTextDefault()I
        move-result v0
        goto :venus_reply_set
        :venus_reply_color
        invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
        move-result v0
        :venus_reply_set
        iget-object v1, v2, $previewField
        check-cast v1, $REPLY_PREVIEW
        iget-object v1, v1, $REPLY_PREVIEW->binding:$REPLY_BINDING
        iget-object v1, v1, $REPLY_BINDING->replyText:Ljava/lang/Object;
        check-cast v1, Lcom/discord/chat/presentation/message/view/MessageContentView;
        invoke-virtual {v1, v0}, Landroid/widget/TextView;->setTextColor(I)V
        :venus_reply_text
        nop
    """)
}

@Suppress("unused")
val pastelize = bytecodePatch(
    name = "Pastel name colors",
    description = "Names without a role color get a soft pastel one."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    execute {
        additionalSelections += "pastelize"
        pastelReplyText(ReplyPreviewText.method)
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

internal const val FONT_MANAGER = "Lcom/facebook/react/common/assets/ReactFontManager;"
internal const val FONT_STYLE = "Lcom/facebook/react/common/assets/ReactFontManager\$TypefaceStyle;"
internal const val SYSTEM_FONT = "Lapp/venus/font/SystemFont;"
/** Instructions [useSystemFont] adds before Discord's own font lookup, counting the nop its label lands on. */
internal const val SYSTEM_FONT_GUARD_SIZE = 15

/**
 * Every Discord text, React Native or native chat, gets its font from this one ReactFontManager method.
 * When Force system font is on, Discord's own families come back as the phone's font; everything else,
 * and every lookup while it's off, runs Discord's code untouched. The style SystemFont takes is React
 * Native's nearest style: bit 0 bold (weight 700 or more), bit 1 italic. Needs 3 locals (v0-v2), and the
 * parameters below v16 for iget and invoke.
 */
internal fun useSystemFont(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("Font lookup has no code")
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", Names.cls(FONT_STYLE), "Landroid/content/res/AssetManager;") ||
        method.returnType != "Landroid/graphics/Typeface;" || implementation.registerCount - 4 < 3 || implementation.registerCount > 16)
        throw PatchException("ReactFontManager.getTypeface ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        sget-boolean v0, $SYSTEM_FONT->enabled:Z
        if-eqz v0, :venus_discord_font
        const/4 v1, 0x0
        iget v0, p2, $FONT_STYLE->weight:I
        const/16 v2, 0x2bc
        if-lt v0, v2, :venus_font_upright
        const/4 v1, 0x1
        :venus_font_upright
        iget-boolean v0, p2, $FONT_STYLE->italic:Z
        if-eqz v0, :venus_font_style
        add-int/lit8 v1, v1, 0x2
        :venus_font_style
        invoke-static {p1, v1}, $SYSTEM_FONT->typeface(Ljava/lang/String;I)Landroid/graphics/Typeface;
        move-result-object v0
        if-eqz v0, :venus_discord_font
        return-object v0
        :venus_discord_font
        nop
    """)
}

/** Reads the saved Force system font setting once, right after Application.onCreate's super call. */
internal fun readSystemFontSetting(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) =
    initAfterSuperOnCreate(method, SYSTEM_FONT)

/** Instructions [systemFontBridge] adds before Discord's own fileExists code, counting the nop its label lands on. */
internal const val SYSTEM_FONT_BRIDGE_SIZE = 9

/**
 * Lets Venus settings reopen Discord after the font changes. Uses fileExists, not getSize: voice messages
 * already guard getSize, and a second prefix in one method breaks the first one's branches (see [voiceBridge]).
 * Venus only ever asks fileExists about absolute paths, so the private prefix can't match a real request.
 */
internal fun systemFontBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 3 < 2)
        throw PatchException("FileModule.fileExists ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        const-string v0, "venus-font-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :venus_font_exists
        invoke-static {p1, p2}, $SYSTEM_FONT->dispatch(Ljava/lang/String;$PROMISE)Z
        move-result v1
        if-eqz v1, :venus_font_exists
        return-void
        :venus_font_exists
        nop
    """)
}

@Suppress("unused")
val forceSystemFont = bytecodePatch(
    name = "Use your phone's font",
    description = "Replaces Discord's font everywhere with your phone's or one you import. Android 9 or newer."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    extendWith("extensions/font.mpe")
    execute {
        additionalSelections += "systemFont"
        useSystemFont(named(
            definingClass = FONT_MANAGER,
            name = "getTypeface",
            returnType = "Landroid/graphics/Typeface;",
            parameters = listOf("Ljava/lang/String;", FONT_STYLE, "Landroid/content/res/AssetManager;")
        ).method)
        systemFontBridge(named(
            definingClass = FILE_MODULE,
            name = "fileExists",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", PROMISE)
        ).method)
        readSystemFontSetting(named(
            definingClass = "Lcom/discord/MainApplication;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf()
        ).method)
    }
}

internal const val SURROGATES = "Lcom/discord/emoji/Surrogates;"
internal const val SYSTEM_EMOJI = "Lapp/venus/emoji/SystemEmoji;"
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
        !AccessFlags.STATIC.isSet(method.accessFlags) || implementation.registerCount - 1 < 2 || implementation.registerCount > 16)
        throw PatchException("Surrogates.toAssetUrl ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        sget-boolean v0, $SYSTEM_EMOJI->enabled:Z
        if-eqz v0, :venus_discord_emoji
        invoke-static {p0}, $SYSTEM_EMOJI->url(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v0
        if-eqz v0, :venus_discord_emoji
        return-object v0
        :venus_discord_emoji
        nop
    """)
}

/** Instructions [systemEmojiBridge] adds before Discord's own getVideoDimensions code, counting the nop its label lands on. */
internal const val SYSTEM_EMOJI_BRIDGE_SIZE = 7

/**
 * Lets Venus settings reopen Discord after the emoji setting changes. getVideoDimensions only ever rejects on
 * Android ("only supported on iOS") and Discord's JS never calls it, so a request with the private prefix
 * goes to Venus and anything else still gets Discord's own answer. No other Venus guard uses this method.
 */
internal fun systemEmojiBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 3 < 1)
        throw PatchException("FileModule.getVideoDimensions ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        const-string v0, "venus-emoji-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :venus_emoji_dimensions
        invoke-static {p1, p2}, $SYSTEM_EMOJI->dispatch(Ljava/lang/String;$PROMISE)V
        return-void
        :venus_emoji_dimensions
        nop
    """)
}

/** Reads the saved Force system emojis setting once, right after Application.onCreate's super call. */
internal fun readSystemEmojiSetting(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) =
    initAfterSuperOnCreate(method, SYSTEM_EMOJI)

@Suppress("unused")
val forceSystemEmojis = bytecodePatch(
    name = "Use your phone's emojis",
    description = "In chat, reactions and the emoji picker, or from an emoji font you import."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings, discordNames)
    extendWith("extensions/emoji.mpe")
    execute {
        additionalSelections += "systemEmoji"
        useSystemEmoji(named(
            definingClass = SURROGATES,
            name = "toAssetUrl-impl",
            returnType = "Ljava/lang/String;",
            parameters = listOf("Ljava/lang/String;")
        ).method)
        systemEmojiBridge(named(
            definingClass = FILE_MODULE,
            name = "getVideoDimensions",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", PROMISE)
        ).method)
        readSystemEmojiSetting(named(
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
    "Tap a button you never use to remove it, right where it is: turn on removal mode, then tap the red X on the voice message, attach, gift, call, video, search, Quests, Shop or Nitro buttons, the Quests banner, attach menu items, message menu rows and quick reactions, profile menu items, Settings rows and more. Bring them back any time in Venus.")

@Suppress("unused")
val validUser = bundledPlugin("validUser", "Fix unknown mentions",
    "@unknown-user mentions are looked up and show the person's name. Based on ValidUser by fshin, o.oer and kmmiio99o.")

@Suppress("unused")
val youBarSettings = bundledPlugin("youBarSettings", "Neptune button on profile bar",
    "A shortcut to Neptune settings, next to the notifications bell.")

@Suppress("unused")
val bringBackTenorGifs = bundledPlugin("tenorGifs", "Bring back Tenor GIFs",
    "Tenor and Giphy GIFs in Discord's GIF picker, with a switcher by the search bar. Inspired by BringBackTenor by Livie and GifProviderSwitcher by Lunascape and Ven.")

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

internal const val ACCOUNT_NOTIFICATIONS = "Lapp/venus/accounts/AccountNotifications;"
private const val NOTIFICATION_CLIENT = "Lcom/discord/notifications/client/NotificationClient;"
private const val NOTIFICATION_DATA = "Lcom/discord/notifications/api/NotificationData;"

/**
 * Notifications from every account while Discord is open (#152). showNotification asks shouldDisplayNotification() (false
 * while Discord is in front) and drops the push unless it's a call ring, since the signed-in account shows its own in-app
 * banners. Saved accounts you aren't on have no connection, so their pushes would vanish.
 *
 * Two calls, neither with a branch. The first, as the method starts, hands the Context and the push to
 * [app.venus.accounts.AccountNotifications.enter] straight from the parameter registers: further in, the method keeps
 * them in registers it also reuses, and above v15. The second goes right before Discord's if-nez reads its answer and
 * swaps it for [app.venus.accounts.AccountNotifications.display]'s: true for another saved account, so the push is shown
 * as in the background. The signed-in account is unchanged.
 */
internal fun otherAccountsWhileOpen(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val code = method.implementation?.instructions?.toList() ?: throw PatchException("showNotification has no code")
    fun ref(i: Int) = (code.getOrNull(i) as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
    val field = Names.smali("$NOTIFICATION_CLIENT->shouldDisplayNotification:Lkotlin/jvm/functions/Function0;")
    val reads = code.indices.filter { ref(it) == field }
    if (reads.size != 1) throw PatchException("showNotification reads shouldDisplayNotification ${reads.size} times")
    val read = reads.single()
    val branch = read + 6
    val expected = listOf(com.android.tools.smali.dexlib2.Opcode.IGET_OBJECT, com.android.tools.smali.dexlib2.Opcode.INVOKE_INTERFACE,
        com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT, com.android.tools.smali.dexlib2.Opcode.CHECK_CAST,
        com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL, com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT,
        com.android.tools.smali.dexlib2.Opcode.IF_NEZ)
    if (code.subList(read, minOf(code.size, read + 7)).map { it.opcode } != expected || ref(read + 4) != "Ljava/lang/Boolean;->booleanValue()Z")
        throw PatchException("showNotification's in-front check changed")
    val flag = (code[branch] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
    if (flag > 15) throw PatchException("showNotification keeps its answer in v$flag, out of invoke-static's reach")
    // R8 made it static with the client as p0, which leaves the Context and the push in p1 and p2 as before.
    val params = method.parameterTypes.map { it.toString() }
    if (params.size < 3 || params[0] != Names.cls(NOTIFICATION_CLIENT) || !params[1].startsWith("Landroid/content/Context") ||
        params[2] != Names.cls(NOTIFICATION_DATA))
        throw PatchException("showNotification no longer takes the client, the Context and the push first")
    requireUnpatched(method, "venus-")
    // The later index first, so the earlier one still points where it did.
    method.addInstructions(branch, """
        invoke-static {v$flag}, $ACCOUNT_NOTIFICATIONS->display(Z)Z
        move-result v$flag
    """)
    method.addInstructions(0, "invoke-static/range {p1 .. p2}, $ACCOUNT_NOTIFICATIONS->enter(Landroid/content/Context;Ljava/lang/Object;)V")
}

/** Hidden helper of Account switcher: shows your other accounts' notifications while Discord is open. */
private val otherAccountNotifications = bytecodePatch {
    dependsOn(discordBundleGuard, discordNames)
    extendWith("extensions/accounts.mpe")
    execute {
        otherAccountsWhileOpen(named(
            definingClass = NOTIFICATION_CLIENT,
            name = "showNotification",
            returnType = "V",
            parameters = listOf(NOTIFICATION_CLIENT, "Landroid/content/ContextWrapper;", NOTIFICATION_DATA, "Ljava/util/Map;", "Z", "Lag/a;", "I")
        ).method)
    }
}

@Suppress("unused")
val accountSwitcher = bytecodePatch(
    name = "Account switcher",
    description = "Switch between multiple Discord accounts from the You tab, your profile bar or Settings."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings, otherAccountNotifications)
    execute { additionalSelections += "accountSwitcher" }
}

@Suppress("unused")
val unlockAppIcons = bundledPlugin("appIcons", "Unlock app icons",
    "Use any Discord app icon in Settings without Nitro.")

@Suppress("unused")
val unlockNitroThemes = bundledPlugin("nitroThemes", "Unlock Nitro themes",
    "Use Discord's gradient themes in Settings > Appearance without Nitro. Only this phone sees them.")

/**
 * The native color swap both Material You colors and Custom themes use: Discord's Android views (the chat list, embeds,
 * the voice overlay, the window) draw with built-in theme colors JS can't reach, so JS sends a Discord color -> new color
 * table through getFileHash and every native color read goes through it. Installed once, whichever patches are selected.
 */
private val nativeThemeColors = bytecodePatch {
    dependsOn(venusSettings, discordNames)
    extendWith("extensions/monet.mpe")
    execute {
        materialYouBridge(named(
            definingClass = FILE_MODULE,
            name = "getFileHash",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "D", PROMISE)
        ).method)
        materialYouNativeColors(named(
            definingClass = COLOR_UTILS,
            name = "applySaturationFactor",
            returnType = "I",
            parameters = listOf("I")
        ).method)
        for ((owner, name, parameters) in MATERIAL_YOU_DIRECT_READS)
            materialYouDirectColors(named(definingClass = owner, name = name, returnType = "V", parameters = parameters).method)
        readMaterialYouColors(named(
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
    section(PLUGINS)
    // Themes recolor Discord's native chat list and embeds too, through the same color swap as Material You colors.
    dependsOn(venusSettings, nativeThemeColors)
    execute { additionalSelections += "customThemes" }
}

@Suppress("unused")
val iconPacks = bundledPlugin("iconPacks", "Icon packs",
    "Replace Discord's icons with community icon packs or a custom icon pack link. Works with Themes+ icon packs.")

internal const val HIGHLIGHT_DRAWER = "Lcom/discord/chat/presentation/message/decorations/HighlightedMessageDrawer;"
internal const val BULK_DELETE_DRAWER = "Lapp/venus/chat/BulkDeleteDrawer;"
/** Instructions [scaleMessageGutterWidth] adds before Discord's own drawHighlight code, counting the nop its label lands on. */
internal const val MESSAGE_GUTTER_GUARD_SIZE = 36

/**
 * The resource id of message_gutter_width (2dp): the drawer's constructor reads it with getDimensionPixelSize and
 * stores the result in gutterWidth. R8 inlines the R class, so the id is taken from that code.
 */
internal fun gutterWidthResource(drawer: com.android.tools.smali.dexlib2.iface.ClassDef): Int {
    val width = Names.smali("$HIGHLIGHT_DRAWER->gutterWidth:I")
    val ids = drawer.methods.filter { it.name == "<init>" }.mapNotNull { constructor ->
        val code = constructor.implementation?.instructions?.toList() ?: return@mapNotNull null
        code.indices.firstNotNullOfOrNull { i ->
            val id = (code[i] as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)?.narrowLiteral
            val next = code.getOrNull(i + 1)?.let { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString() }
            val stored = code.getOrNull(i + 3)?.let { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString() }
            id?.takeIf { next == "Landroid/content/res/Resources;->getDimensionPixelSize(I)I" && stored == width }
        }
    }.distinct()
    return ids.singleOrNull() ?: throw PatchException("message_gutter_width not found in the highlight drawer's constructor: $ids")
}

/**
 * Discord's native HighlightedMessageDrawer sets gutterWidth once from R.dimen.message_gutter_width (2dp)
 * in its constructor, and paints the left bar with gutterPaintColor.
 * - Message highlights encodes a width multiplier (2x..8x) in gutterPaintColor's alpha byte (`code = 256 - alpha` in 2..8).
 * - Bulk delete messages encodes a right-side selection circle in gutterPaintColor's alpha byte (`code = 256 - alpha` in 16..40,
 *   where bit 5 is selected vs unselected and `code & 15` is the optional left-bar width multiplier 0..8).
 * Normal 0xFF colors reset gutterWidth to 1x so toggling or changing thickness updates every row live without restarting Discord (#60, #94).
 * R8 types the color field as Object. Needs 3 locals (v0-v2); p0-p2 must sit below v16.
 */
internal fun scaleMessageGutterWidth(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, gutterWidthResource: Int) {
    val implementation = method.implementation ?: throw PatchException("HighlightedMessageDrawer.drawHighlight has no code")
    if (method.definingClass != Names.cls(HIGHLIGHT_DRAWER) ||
        method.parameterTypes.map { it.toString() } != listOf("Landroid/graphics/Canvas;", "Landroid/view/View;") ||
        method.returnType != "V" || implementation.registerCount - 3 < 3 || implementation.registerCount > 16)
        throw PatchException("HighlightedMessageDrawer.drawHighlight ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        iget-object v0, p0, $HIGHLIGHT_DRAWER->gutterPaintColor:Ljava/lang/Object;
        if-eqz v0, :venus_gutter_done
        check-cast v0, Ljava/lang/Integer;
        invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
        move-result v0
        ushr-int/lit8 v1, v0, 0x18
        rsub-int v1, v1, 0x100
        const/16 v2, 0x10
        if-lt v1, v2, :venus_gutter_check_mult
        const/16 v2, 0x28
        if-gt v1, v2, :venus_gutter_default
        invoke-static {p1, p2, v1}, $BULK_DELETE_DRAWER->drawCircle(Landroid/graphics/Canvas;Landroid/view/View;I)I
        move-result v1
        if-nez v1, :venus_gutter_restore_color
        const/4 v0, 0x0
        iput-object v0, p0, $HIGHLIGHT_DRAWER->gutterPaintColor:Ljava/lang/Object;
        goto :venus_gutter_done
        :venus_gutter_check_mult
        const/4 v2, 0x2
        if-lt v1, v2, :venus_gutter_default
        const/16 v2, 0x8
        if-gt v1, v2, :venus_gutter_default
        :venus_gutter_restore_color
        const/high16 v2, -0x1000000
        or-int/2addr v0, v2
        invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v0
        iput-object v0, p0, $HIGHLIGHT_DRAWER->gutterPaintColor:Ljava/lang/Object;
        goto :venus_gutter_scale
        :venus_gutter_default
        const/4 v1, 0x1
        :venus_gutter_scale
        invoke-virtual {p2}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        const v2, $gutterWidthResource
        invoke-virtual {v0, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I
        move-result v0
        mul-int/2addr v0, v1
        iput v0, p0, $HIGHLIGHT_DRAWER->gutterWidth:I
        :venus_gutter_done
        nop
    """)
}

/** Guards the highlight drawer once, for whichever of Message highlights and Bulk delete messages runs first. */
private fun app.morphe.patcher.patch.BytecodePatchContext.guardMessageGutter() {
    if (messageGutterGuarded) return
    messageGutterGuarded = true
    val drawer = named(
        definingClass = HIGHLIGHT_DRAWER,
        name = "drawHighlight",
        returnType = "V",
        parameters = listOf("Landroid/graphics/Canvas;", "Landroid/view/View;")
    ).method
    val owner = classDefByOrNull(drawer.definingClass) ?: throw PatchException("Highlight drawer class missing")
    scaleMessageGutterWidth(drawer, gutterWidthResource(owner))
}

@Suppress("unused")
val messageHighlights = bytecodePatch(
    name = "Message highlights",
    description = "Pick bar width and colors for replies, mentions and deleted messages."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    extendWith("extensions/chat.mpe")
    execute {
        additionalSelections += "messageHighlight"
        guardMessageGutter()
    }
}

private const val OKHTTP_CHAIN = "Lokhttp3/Interceptor${'$'}Chain;"
internal const val QUEST_DESKTOP_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) discord/"
/**
 * Instructions [keepDesktopQuestAgent] adds before Discord's own code, counting the nop its label lands on; in a
 * merged interceptor class the case check adds [MergedCase.ONLY_SIZE] more.
 */
internal const val QUEST_AGENT_GUARD_SIZE = 16

/**
 * The case of a merged interceptor (or the whole method) that sets the User-Agent from the interceptor's own string:
 * a field of [owner] that is a String, or that R8 retyped as Object and the code casts to String.
 */
private fun setsOwnUserAgent(code: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, owner: String) =
    code.hasString("User-Agent") && code.withIndex().any { (index, it) ->
        val field = (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.FieldReference
        val next = code.getOrNull(index + 1)
        it.opcode == com.android.tools.smali.dexlib2.Opcode.IGET_OBJECT && field?.definingClass == owner && (field.type == "Ljava/lang/String;" ||
            next?.opcode == com.android.tools.smali.dexlib2.Opcode.CHECK_CAST &&
            (next as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference.toString() == "Ljava/lang/String;")
    }

/**
 * Discord's User-Agent interceptor, found by what it does: R8 merges it with other OkHttp interceptors into one
 * class, so it has no name of its own. It is an Interceptor's intercept method that writes the interceptor's own
 * User-Agent string (OkHttp's bridge interceptor, merged into the same class, writes a constant one).
 */
internal fun isUserAgentInterceptor(method: com.android.tools.smali.dexlib2.iface.Method, classDef: com.android.tools.smali.dexlib2.iface.ClassDef): Boolean =
    Names.cls("Lokhttp3/Interceptor;") in classDef.interfaces && method.returnType == Names.cls("Lokhttp3/Response;") &&
        method.parameterTypes.map { it.toString() } == listOf(Names.cls(OKHTTP_CHAIN)) &&
        setsOwnUserAgent(method.implementation?.instructions?.toList() ?: emptyList(), classDef.type)

private object UserAgentInterceptor : Fingerprint(
    strings = listOf("User-Agent"),
    custom = { method, classDef -> isUserAgentInterceptor(method, classDef) }
)

/**
 * Discord's OkHttp interceptor replaces every request's User-Agent with Discord-Android/358015;RNA.
 * A request that already says it's the Windows desktop app passes through untouched; everything else is unchanged.
 * The guard uses v0-v3, so the method needs 4 locals; parameters can sit above v15, so p1 is copied first.
 */
internal fun keepDesktopQuestAgent(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val implementation = method.implementation ?: throw PatchException("User-Agent interceptor has no code")
    if (method.parameterTypes.map { it.toString() } != listOf(Names.cls(OKHTTP_CHAIN)) ||
        method.returnType != Names.cls("Lokhttp3/Response;") || implementation.registerCount - 2 < 4)
        throw PatchException("Discord's User-Agent interceptor ABI changed")
    requireUnpatched(method, "venus-")
    val case = mergedCase(method, "User-Agent interceptor") { setsOwnUserAgent(it, method.definingClass) }
    method.addInstructions(0, (case?.only("v3", "v0", "v1", "venus_android_agent") ?: "") + """
        move-object/from16 v3, p1
        invoke-interface {v3}, $OKHTTP_CHAIN->request()Lokhttp3/Request;
        move-result-object v0
        iget-object v1, v0, Lokhttp3/Request;->headers:Lokhttp3/Headers;
        const-string v2, "User-Agent"
        invoke-virtual {v1, v2}, Lokhttp3/Headers;->get(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v1
        if-eqz v1, :venus_android_agent
        const-string v2, "$QUEST_DESKTOP_AGENT"
        invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v1
        if-eqz v1, :venus_android_agent
        invoke-interface {v3, v0}, $OKHTTP_CHAIN->proceed(Lokhttp3/Request;)Lokhttp3/Response;
        move-result-object v0
        return-object v0
        :venus_android_agent
        nop
    """)
}

@Suppress("unused")
val questCompleter = bytecodePatch(
    name = "Complete Quests automatically",
    description = "Finishes video and Activity Quests in the background. Risky: Discord can warn your account for this and limit your Quest access."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    execute {
        additionalSelections += "quests"
    }
}

@Suppress("unused")
val badgeCompleter = bytecodePatch(
    name = "Complete badges automatically",
    description = "Plays real PC games in the background, up to 3 at once, toward your Hours Played and Unique Games Played badges."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    execute {
        additionalSelections += "badges"
        if (!questAgentGuarded) {
            questAgentGuarded = true
            keepDesktopQuestAgent(UserAgentInterceptor.method)
        }
    }
}

internal const val SYSTEM_COLORS = "Lapp/venus/monet/SystemColors;"
/** Instructions [materialYouBridge] adds before Discord's own getFileHash code, counting the nop its label lands on. */
internal const val MATERIAL_YOU_BRIDGE_SIZE = 11

/**
 * Lets Venus read the phone's wallpaper palettes. Discord's JS never calls getFileHash, so a request with the private
 * prefix goes to Venus and anything else still runs Discord's code. No other Venus guard uses this method.
 * getFileHash(uri, algorithm, double, promise): p1 = uri, p5 = Promise; 15 registers, 6 of them parameters.
 */
internal fun materialYouBridge(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    if (method.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Ljava/lang/String;", "D", PROMISE) || method.returnType != "V" ||
        (method.implementation?.registerCount ?: 0) - 6 < 2)
        throw PatchException("FileModule.getFileHash ABI changed")
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        const-string v0, "venus-monet-v1:"
        invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :venus_file_hash
        invoke-virtual {p0}, Lcom/facebook/react/bridge/ReactContextBaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
        move-result-object v0
        invoke-static {p1, v0, p5}, $SYSTEM_COLORS->dispatch(Ljava/lang/String;Landroid/content/Context;$PROMISE)Z
        move-result v1
        if-eqz v1, :venus_file_hash
        return-void
        :venus_file_hash
        nop
    """)
}

internal const val COLOR_UTILS = "Lcom/discord/theme/utils/ColorUtilsKt;"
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
    requireUnpatched(method, "venus-")
    method.addInstructions(0, """
        sget-boolean v0, $SYSTEM_COLORS->enabled:Z
        if-eqz v0, :venus_native_color
        invoke-static {p0}, $SYSTEM_COLORS->remap(I)I
        move-result p0
        :venus_native_color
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
        if (register > 255) throw PatchException("${method.name}: color register v$register is out of range")
        method.addInstructions(at, """
            invoke-static {v$register}, $SYSTEM_COLORS->remap(I)I
            move-result v$register
        """)
    }
    return reads.size
}

/** The native views that read brand colors directly: class, method name, parameter types. Each returns void. */
internal val MATERIAL_YOU_DIRECT_READS = listOf(
    Triple("Lcom/discord/chat/presentation/message/view/CtaButtonView;", "configureButton-CMNjcK4",
        listOf("Lcom/discord/core/DCDButton;", "Lcom/discord/chat/bridge/ctabutton/CtaButton;", "J", "Ljava/lang/String;",
            "Lcom/discord/chat/presentation/message/MessageTapCallbacks;")),
    Triple("Lcom/discord/chat/presentation/message/view/ForumPostActionBarView;", "<init>", listOf("Landroid/content/Context;")),
    Triple("Lcom/discord/chat/presentation/message/view/voicemessages/AudioPlayerView;", "configureAudioProgressView",
        listOf("Lcom/discord/chat/presentation/message/view/voicemessages/AudioPlayerViewState;")),
    Triple("Lcom/discord/chat/presentation/message/view/voicemessages/AudioPlayerWipeAnimatorManager;", "<init>",
        listOf("Landroid/content/Context;", "Lcom/discord/chat/databinding/AudioPlayerViewBinding;"))
)

/** Loads the saved native Material You colors once, right after Application.onCreate's super call. */
internal fun readMaterialYouColors(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) =
    initAfterSuperOnCreate(method, SYSTEM_COLORS)

@Suppress("unused")
val materialYou = bytecodePatch(
    name = "Material You colors",
    description = "Colors Discord to match your wallpaper, in light and dark. Wallpaper colors need Android 12 or newer."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings, nativeThemeColors)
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
    description = "Select multiple messages and delete them all at once, in one chat or across channels, servers and DMs."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    extendWith("extensions/chat.mpe")
    execute {
        additionalSelections += "bulkDelete"
        guardMessageGutter()
    }
}

internal const val HANDSFREE = "Lapp/venus/audio/Handsfree;"
internal const val AUDIO_MANAGER = "Landroid/media/AudioManager;"

/** The AudioManager calls Discord makes to put Bluetooth headphones in hands-free mode, and Venus's replacement for each. */
internal val HANDSFREE_CALLS = mapOf(
    "setMode(I)V" to "setMode($AUDIO_MANAGER" + "I)V",
    "startBluetoothSco()V" to "startBluetoothSco($AUDIO_MANAGER)V",
    "setCommunicationDevice(Landroid/media/AudioDeviceInfo;)Z" to "setCommunicationDevice(${AUDIO_MANAGER}Landroid/media/AudioDeviceInfo;)Z"
)

/**
 * The places Discord calls one of [HANDSFREE_CALLS] with Venus names, and how many calls each makes. DiscordAudioManager
 * runs below Android 13 (SCO), DiscordAudioManager2 on Android 13 and newer (communication device). DiscordAudioManager's own two callbacks are in [ScoDeviceCallback] and [ScoStateReceiver].
 * Phoenix's audio router makes the same calls; Venus runs React Native, so it is left alone.
 */
internal val HANDSFREE_SITES = listOf(
    HandsfreeSite("Lcom/discord/audio/DiscordAudioManager;", "setCommunicationModeOn", listOf("Z"), "V", 3),
    HandsfreeSite("Lcom/discord/audio/DiscordAudioManager;", "setActiveAudioDevice", listOf("Lcom/discord/audio/SimpleDeviceType;"), "V", 1),
    HandsfreeSite("Lcom/discord/audio/DiscordAudioManager2;", "setCommunicationModeOn", listOf("Z"), "V", 2),
    HandsfreeSite("Lcom/discord/audio/DiscordAudioManager2;", "setActiveAudioDevice", listOf("Landroid/media/AudioDeviceInfo;"), "Z", 1),
    HandsfreeSite("Lcom/discord/audio/DiscordAudioManager2\$setupAudioDeviceCallback\$1;", "onAudioDevicesAdded", listOf("[Landroid/media/AudioDeviceInfo;"), "V", 2)
)

private const val START_SCO = "Landroid/media/AudioManager;->startBluetoothSco()V"

/**
 * DiscordAudioManager's device callback, which starts SCO when headphones connect, found by what it does: R8 merges
 * it with other device callbacks into one class. Makes 1 hands-free call.
 */
internal fun isScoDeviceCallback(method: com.android.tools.smali.dexlib2.iface.Method, classDef: com.android.tools.smali.dexlib2.iface.ClassDef): Boolean =
    method.name == "onAudioDevicesAdded" && method.parameterTypes.map { it.toString() } == listOf("[Landroid/media/AudioDeviceInfo;") &&
        classDef.superclass == "Landroid/media/AudioDeviceCallback;" && START_SCO in references(method)

private object ScoDeviceCallback : Fingerprint(
    name = "onAudioDevicesAdded",
    returnType = "V",
    parameters = listOf("[Landroid/media/AudioDeviceInfo;"),
    custom = { method, classDef -> isScoDeviceCallback(method, classDef) }
)

/**
 * DiscordAudioManager's SCO state receiver, which retries SCO when it drops, found by what it does: R8 merges it with
 * other receivers into one class. Makes 1 hands-free call.
 */
internal fun isScoStateReceiver(method: com.android.tools.smali.dexlib2.iface.Method, classDef: com.android.tools.smali.dexlib2.iface.ClassDef): Boolean =
    method.name == "onReceive" && method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "Landroid/content/Intent;") &&
        classDef.superclass == "Landroid/content/BroadcastReceiver;" && START_SCO in references(method)

private object ScoStateReceiver : Fingerprint(
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    strings = listOf("android.media.extra.SCO_AUDIO_STATE"),
    custom = { method, classDef -> isScoStateReceiver(method, classDef) }
)

internal data class HandsfreeSite(val owner: String, val name: String, val parameters: List<String>, val returnType: String, val calls: Int)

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

/** Lets the hands-free guard find Venus's settings file, right after Application.onCreate's super call. */
internal fun readHandsfreeContext(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) =
    initAfterSuperOnCreate(method, HANDSFREE)

@Suppress("unused")
val voiceChannelOptions = bundledPlugin("voiceOptions", "Voice channel options",
    "Choose the volume, audio output and sounds for voice channels.")

@Suppress("unused")
val listenAlong = bundledPlugin("listenAlong", "Listen along",
    "Play what a friend is listening to on Spotify, from their profile. Needs Spotify Premium.")

@Suppress("unused")
val keepBluetoothAudioClear = bytecodePatch(
    name = "Keep Bluetooth audio clear in calls",
    description = "Headphones stay in music quality in calls. Your phone's mic picks up your voice."
) {
    compatibleWith(discord)
    section(PLUGINS)
    dependsOn(venusSettings)
    extendWith("extensions/audio.mpe")
    execute {
        additionalSelections += "noHandsfree"
        for (site in HANDSFREE_SITES) {
            val method = named(definingClass = site.owner, name = site.name, returnType = site.returnType, parameters = site.parameters).method
            val count = keepBluetoothA2dp(method)
            if (count != site.calls) throw PatchException("${site.owner}->${site.name}: $count hands-free calls, expected ${site.calls}")
        }
        for (callback in listOf(ScoDeviceCallback, ScoStateReceiver)) {
            val count = keepBluetoothA2dp(callback.method)
            if (count != 1) throw PatchException("${callback.javaClass.simpleName}: $count hands-free calls, expected 1")
        }
        readHandsfreeContext(named(
            definingClass = "Lcom/discord/MainApplication;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf()
        ).method)
    }
}
