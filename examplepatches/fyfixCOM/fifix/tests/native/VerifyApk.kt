import com.android.apksig.ApkVerifier
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import com.android.apksig.apk.ApkUtils
import com.android.apksig.util.DataSources
import com.android.apksig.internal.apk.AndroidBinXmlParser
import java.io.RandomAccessFile

fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Usage: VerifyApkKt patched.apk [signed] [--some]   (--some: not every patch was selected)" }
    val apk = File(args[0])
    ZipFile(apk).use { zip ->
        val script = zip.getInputStream(zip.getEntry("assets/fifix/bootstrap.js")).bufferedReader().readText()
        check("/*__FEATURES__*/" !in script) { "Unresolved feature selection placeholder" }
        check(Regex("const features\\s*=\\s*\\{picker:").containsMatchIn(script))
        val metadata = zip.getInputStream(zip.getEntry("assets/fifix/injection.json")).bufferedReader().readText()
        // The recorded revision must match the runtime that was actually injected.
        val revision = Regex("const revision\\s*=\\s*\"([^\"]+)\"").find(script)!!.groupValues[1]
        check("\"revision\":\"$revision\"" in metadata) { "injection.json revision does not match the runtime" }
        // Every feature the runtime knows is in the selection object; with every patch on, all of them are true.
        // Read from the APK itself, so the list never goes stale when a feature is added.
        val selection = Regex("const features\\s*=\\s*\\{([^}]*)\\}").find(script)!!.groupValues[1]
        val chosen = selection.split(",").map { it.split(":") }.associate { it[0].trim() to it.getOrNull(1)?.trim() }
        check(chosen.size >= 30 && chosen.values.all { it == "true" || it == "false" }) { "Malformed feature selection: $selection" }
        if ("--some" !in args.drop(1)) check(chosen.values.all { it == "true" }) { "Not selected: ${chosen.filterValues { it != "true" }.keys}" }
        check("FifixRoot" !in script && "RN.Modal" !in script && "registerRoot" !in script)
        check("SETTING_RENDERER_CONFIG" in script && "FIFIX_FREENITRO" in script)
        fun number(key: String) = Regex("\"$key\":([0-9]+)").find(metadata)!!.groupValues[1].toInt()
        val hbc = zip.getInputStream(zip.getEntry("assets/index.android.bundle")).readBytes()
        val header = ByteBuffer.wrap(hbc).order(ByteOrder.LITTLE_ENDIAN)
        check(header.getInt(8) == 98 && header.getInt(32) == hbc.size && header.getInt(36) == 0)
        val large = (((header.getInt(132) ushr 14) and 255) shl 24) or (header.getInt(128) and 0x1ffffff)
        val offset = header.getInt(large)
        check(offset == number("codeOffset"))
        check(header.getInt(large + 12) == number("prefixSize") + number("originalCodeSize"))
        check(hbc[large + 36].toInt() and 8 != 0 && hbc[large + 36].toInt() and 16 == 0)
        check(header.getInt(large + 40) == 1)
        // The prelude ends: JmpLong +7 over Catch r14, then LoadConstUndefined r15 and r16 that both paths run, so the
        // exception range ends at the jump and the handler is the Catch.
        val prefix = number("prefixSize")
        val tail = offset + prefix - 11
        check(header.getInt(large + 44) == 0 && header.getInt(large + 48) == prefix - 11) { "Exception range doesn't end at the prelude's jump" }
        check(header.getInt(large + 52) == prefix - 6) { "Exception handler isn't the prelude's Catch" }
        check(hbc[tail].toInt() and 255 == 175 && ByteBuffer.wrap(hbc, tail + 1, 4).order(ByteOrder.LITTLE_ENDIAN).getInt() == 7 &&
            hbc[tail + 5].toInt() and 255 == 119 && hbc[tail + 7].toInt() and 255 == 147 && hbc[tail + 9].toInt() and 255 == 147) { "Prelude tail changed" }
        val hash = MessageDigest.getInstance("SHA-256")
        hash.update(hbc, offset + number("prefixSize"), number("originalCodeSize"))
        check(hash.digest().joinToString("") { "%02x".format(it) } ==
            app.fifix.patches.HbcPrelude.GLOBAL_SHA256) { "Discord's own global code changed under the prelude" }
        val footer = MessageDigest.getInstance("SHA-1")
        footer.update(hbc, 0, hbc.size - 20)
        check(footer.digest().contentEquals(hbc.copyOfRange(hbc.size - 20, hbc.size)))
    }
    val dex = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault())
    val instances = dex.dexEntryNames.flatMap { name ->
        dex.getEntry(name)!!.dexFile.classes.filter { it.type == app.fifix.patches.LOADER_TASK }
    }
    check(instances.size == 1) { "Expected one loader task definition, got ${instances.size}" }
    val owner = instances.single()
    val method = owner.methods.single { it.name == "a" && it.returnType == "Ljava/lang/Object;" }
    val implementation = method.implementation!!
    val instructions = implementation.instructions.toList()
    check(implementation.registerCount >= 4)
    val refs = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference }
    val assets = refs.filterIsInstance<StringReference>().map { it.string }
    check("assets://fifix/bootstrap.js" !in assets && "assets://index.android.bundle" in assets)
    val calls = refs.filterIsInstance<MethodReference>().map { it.name }
    check(calls.count { it == "createAssetLoader" } == 1)
    check(calls.none { it == "loadJSBundleFromAssets" || it == "loadJSBundleFromFile" }) {
        "Private native loader must not be invoked from the patched entry point"
    }
    check(calls.count { it == "loadScript" } == 1) { "Expected one main bundle load" }
    // The injected createAssetLoader call must pass (Context, String, boolean) in registers the verifier can prove.
    // 355.10 builds ReactInstance with invoke-direct/range, so the old "last react CHECK_CAST" guess fed a
    // PositiveByteConstant where android.content.Context was expected: dalvik VerifyError at app start.
    val invokeAt = instructions.indices.first { i ->
        val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.name == "createAssetLoader" && ref.definingClass == "Lcom/facebook/react/bridge/JSBundleLoader;"
    }
    val call = (instructions[invokeAt] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction)
    val ctxReg = call.registerC
    val pathReg = call.registerD
    val flagReg = call.registerE
    fun writtenBy(register: Int, opcode: com.android.tools.smali.dexlib2.Opcode, from: Int): Int =
        instructions.indices.take(from).lastOrNull { i ->
            instructions[i].opcode == opcode &&
                (instructions[i] as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA == register
        } ?: -1
    check(pathReg != ctxReg && flagReg != ctxReg && flagReg != pathReg) { "createAssetLoader arguments share a register" }
    check(writtenBy(pathReg, com.android.tools.smali.dexlib2.Opcode.CONST_STRING, invokeAt).let { it >= invokeAt - 3 && it < invokeAt }) {
        "Asset path register must be loaded with the bundle path right before createAssetLoader"
    }
    check(writtenBy(flagReg, com.android.tools.smali.dexlib2.Opcode.CONST_4, invokeAt).let { it >= invokeAt - 3 && it < invokeAt }) {
        "createAssetLoader's boolean must be a literal in its own register right before the call"
    }
    // Whatever produced the Context register must not be a constant: that is exactly the 355.10 VerifyError.
    val ctxWriters = instructions.indices.take(invokeAt).filter { i ->
        (instructions[i] as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA == ctxReg
    }
    check(ctxWriters.isNotEmpty()) { "Context register is never written before createAssetLoader" }
    check(instructions[ctxWriters.last()].opcode !in setOf(
        com.android.tools.smali.dexlib2.Opcode.CONST_4, com.android.tools.smali.dexlib2.Opcode.CONST_16,
        com.android.tools.smali.dexlib2.Opcode.CONST, com.android.tools.smali.dexlib2.Opcode.CONST_HIGH16
    )) { "Context register for createAssetLoader holds a constant (dalvik VerifyError)" }
    val abiErrors = mutableListOf<String>()
    val allClasses = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }.associateBy { it.type }
    fun resolve(reference: MethodReference, type: String = reference.definingClass, seen: MutableSet<String> = mutableSetOf()): Method? {
        if (!seen.add(type)) return null
        val definition = allClasses[type] ?: return null
        return definition.methods.firstOrNull {
            it.name == reference.name && it.parameterTypes == reference.parameterTypes && it.returnType == reference.returnType
        } ?: definition.superclass?.let { resolve(reference, it, seen) }
            ?: definition.interfaces.firstNotNullOfOrNull { resolve(reference, it, seen) }
    }
    // A successful D8 build does not prove that an obfuscated host supplies Kotlin helper ABIs.
    // Check real definitions (including inherited methods), not the compiler's stock stdlib.
    val extensionClasses = allClasses.values.filter { it.type.startsWith("Lapp/fifix/") }
    val references = extensionClasses.flatMap { definition -> definition.methods.flatMap { method ->
        method.implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference }?.toList() ?: emptyList()
    } }.distinct()
    fun resolveField(reference: FieldReference, type: String = reference.definingClass, seen: MutableSet<String> = mutableSetOf()): Field? {
        if (!seen.add(type)) return null
        val definition = allClasses[type] ?: return null
        return definition.fields.firstOrNull { it.name == reference.name && it.type == reference.type }
            ?: definition.superclass?.let { resolveField(reference, it, seen) }
            ?: definition.interfaces.firstNotNullOfOrNull { resolveField(reference, it, seen) }
    }
    // A Fifix class that extends an Android class (Keep media playing's MediaService extends android.app.Service) calls methods
    // the platform supplies, which the APK's DEX doesn't contain. Its chain ends at an android.* or java.* type outside the APK.
    fun inheritsPlatform(type: String, seen: MutableSet<String> = mutableSetOf()): Boolean {
        if (!type.startsWith("Lapp/fifix/") || !seen.add(type)) return false
        val superclass = allClasses[type]?.superclass ?: return false
        if (superclass !in allClasses) return superclass.startsWith("Landroid/") || superclass.startsWith("Ljava/")
        return inheritsPlatform(superclass, seen)
    }
    fun isHost(type: String) = type.startsWith("Lkotlin/") || type.startsWith("Lapp/fifix/") ||
        type.startsWith("Lcom/facebook/react/")
    for (reference in references) {
        when (reference) {
            is MethodReference -> if (isHost(reference.definingClass)) {
                val resolved = resolve(reference)
                if (resolved == null) { if (!inheritsPlatform(reference.definingClass)) abiErrors.add("Unresolved extension dependency: $reference") }
                else if (!reference.definingClass.startsWith("Lapp/fifix/") && resolved.accessFlags and 0x1 == 0)
                    abiErrors.add("Non-public host dependency: $reference")
            }
            is FieldReference -> if (isHost(reference.definingClass)) {
                val resolved = resolveField(reference)
                if (resolved == null) abiErrors.add("Unresolved extension field: $reference")
                else if (!reference.definingClass.startsWith("Lapp/fifix/") && resolved.accessFlags and 0x1 == 0)
                    abiErrors.add("Non-public host field: $reference")
            }
            is TypeReference -> if (isHost(reference.type) && reference.type !in allClasses)
                abiErrors.add("Unresolved extension type: $reference")
        }
    }
    check(abiErrors.isEmpty()) { abiErrors.joinToString("\n") }
    // Quest Completer: Discord's User-Agent interceptor lets a Windows desktop agent through, and only that.
    val interceptors = dex.dexEntryNames.flatMap { name ->
        dex.getEntry(name)!!.dexFile.classes.filter { it.type == app.fifix.patches.USER_AGENT_INTERCEPTOR }
    }
    check(interceptors.size == 1) { "Expected one User-Agent interceptor" }
    val intercept = interceptors.single().methods.single {
        it.name == "a" && it.returnType == app.fifix.patches.OKHTTP_RESPONSE
    }.implementation!!
    val interceptCode = intercept.instructions.toList()
    val agentStrings = interceptCode.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
    check("User-Agent" in agentStrings &&
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) discord/" in agentStrings) { "Desktop agent guard missing" }
    check(interceptCode[18].opcode == Opcode.RETURN_OBJECT && interceptCode[19].opcode == Opcode.NOP)
    // Discord's own code after the guard still forces Discord-Android on every other request.
    // Discord's own code after the guard still writes Discord's User-Agent over whatever the request had.
    check(interceptCode.drop(20).any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
        ref.definingClass == app.fifix.patches.OKHTTP_HEADERS && ref.name == "a" } == true })
    val fileModules = dex.dexEntryNames.flatMap { name ->
        dex.getEntry(name)!!.dexFile.classes.filter { it.type == "Lcom/discord/file_manager/FileModule;" }
    }
    check(fileModules.size == 1) { "Expected one FileModule definition" }
    val bridge = fileModules.single().methods.single { it.name == "getSize" }
    val bridgeRefs = bridge.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference }
    val bridgeInstructions = bridge.implementation!!.instructions.toList()
    val prefixGuard = bridgeInstructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
            ref.definingClass == "Ljava/lang/String;" && ref.name == "startsWith"
        } == true
    }
    val dispatchCall = bridgeInstructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == "Lapp/fifix/extension/VoiceProcessor;"
    }
    check(prefixGuard >= 0 && prefixGuard < dispatchCall) { "Ordinary getSize calls must bypass extension linkage" }
    check(bridgeInstructions.subList(prefixGuard + 1, dispatchCall).any { it.opcode == Opcode.IF_EQZ })
    check(bridgeRefs.filterIsInstance<MethodReference>().any {
        it.definingClass == "Lapp/fifix/extension/VoiceProcessor;" && it.name == "dispatch"
    }) { "Native conversion dispatch missing from getSize" }
    val processors = dex.dexEntryNames.flatMap { name ->
        dex.getEntry(name)!!.dexFile.classes.filter { it.type == "Lapp/fifix/extension/VoiceProcessor;" }
    }
    check(processors.size == 1) { "Expected one native conversion extension" }
    check(processors.single().methods.any { it.name == "dispatch" })
    val promises = dex.dexEntryNames.sumOf { name ->
        dex.getEntry(name)!!.dexFile.classes.count { it.type == "Lcom/facebook/react/bridge/Promise;" }
    }
    check(promises == 1) { "Compile-only Promise stub leaked into the APK" }
    // Every branch, try range and handler in every patched or added method lands on an instruction start.
    // ART refuses a class with a bad branch, so one broken guard (1.5.0's double getSize guard) freezes Discord at boot.
    for (name in dex.dexEntryNames) for (cls in dex.getEntry(name)!!.dexFile.classes) for (method in cls.methods) {
        val implementation = method.implementation ?: continue
        val code = implementation.instructions.toList()
        val starts = HashSet<Int>(); val at = IntArray(code.size); var pc = 0
        for ((i, instruction) in code.withIndex()) { at[i] = pc; starts += pc; pc += instruction.codeUnits }
        for ((i, instruction) in code.withIndex()) if (instruction is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction)
            check(at[i] + instruction.codeOffset in starts) { "$name ${cls.type}->${method.name}: branch at ${at[i]} lands inside an instruction" }
        for (block in implementation.tryBlocks) {
            check(block.startCodeAddress in starts) { "$name ${cls.type}->${method.name}: try block inside an instruction" }
            block.exceptionHandlers.forEach { check(it.handlerCodeAddress in starts) { "$name ${cls.type}->${method.name}: handler inside an instruction" } }
        }
    }
    // Force system font, when selected: its reopen request owns fileExists, never getSize.
    val fontBridge = fileModules.single().methods.single { it.name == "fileExists" }
    val fontCalls = fontBridge.implementation!!.instructions.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass }
    if ("Lapp/fifix/font/SystemFont;" in fontCalls)
        check(bridgeRefs.filterIsInstance<MethodReference>().none { it.definingClass == "Lapp/fifix/font/SystemFont;" }) { "Font bridge must not share getSize" }
    // Force system emojis, when selected: its reopen request owns getVideoDimensions, never a bridge another feature uses.
    val videoBridge = fileModules.single().methods.single { it.name == "getVideoDimensions" }
    val videoCalls = videoBridge.implementation!!.instructions.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass }
    if ("Lapp/fifix/emoji/SystemEmoji;" in videoCalls) {
        check(videoCalls.count { it.startsWith("Lapp/fifix/") } == 1) { "getVideoDimensions has more than one Fifix guard" }
        check(fontCalls.none { it == "Lapp/fifix/emoji/SystemEmoji;" } && bridgeRefs.filterIsInstance<MethodReference>().none { it.definingClass == "Lapp/fifix/emoji/SystemEmoji;" }) { "Emoji bridge must not share another FileModule method" }
    }
    val some = "--some" in args.drop(1)
    // A 16 KB page-aligned build can be checked before it is signed: Morphe signs after aligning, so an unsigned
    // intermediate has every library at its final offset. ZipFile cannot open a zip whose entries are aligned past the
    // central directory, so fall back to the central-directory walk in that case.
    ZipFile(apk).use { zip -> checkPackaging(zip, some) }
    checkManifest(apk)
    // Every Fifix extension the .mpp carries made it into the APK's DEX.
    for (pkg in listOf("audio", "chat", "diag", "emoji", "extension", "font", "i18n", "media", "monet"))
        check(allClasses.keys.any { it.startsWith("Lapp/fifix/$pkg/") }) { "No app.fifix.$pkg classes in the APK" }
    // VoiceSpeed: context comes from MainApplication.onCreate (never a clobbered local/param), and AudioPlayerManager
    // registers the singleton right after storing it while skipping pre-existing singletons.
    val mainApp = allClasses["Lcom/discord/MainApplication;"]?.methods?.single { it.name == "onCreate" }
        ?: error("MainApplication.onCreate missing")
    val mainAppRefs = mainApp.implementation!!.instructions.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString()
    }
    check("Lapp/fifix/audio/VoiceSpeed;->registerContext(Landroid/content/Context;)V" in mainAppRefs) {
        "VoiceSpeed.registerContext missing from MainApplication.onCreate"
    }
    val audioInitMethod = allClasses.values.flatMap { it.methods }.singleOrNull { m ->
        m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;") &&
            m.returnType == "V" &&
            m.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                    "onCoreStateChanged(Lcom/discord/media_player/MediaPlayer\$Event;)V"
            } == true
    } ?: error("AudioPlayerManager init missing")
    val audioInitInsns = audioInitMethod.implementation!!.instructions.toList()
    val audioRegIdx = audioInitInsns.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
            "Lapp/fifix/audio/VoiceSpeed;->registerVoicePlayer(Ljava/lang/Object;)V"
    }
    check(audioRegIdx > 0 && audioInitInsns[audioRegIdx - 1].opcode == Opcode.SPUT_OBJECT) {
        "VoiceSpeed.registerVoicePlayer must follow sput-object directly (idx=$audioRegIdx)"
    }
    var off = 0
    val offsetToIdx = HashMap<Int, Int>()
    for ((idx, ins) in audioInitInsns.withIndex()) {
        offsetToIdx[off] = idx
        off += ins.codeUnits
    }
    off = 0
    for ((idx, ins) in audioInitInsns.withIndex()) {
        if (ins is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction && idx < audioRegIdx) {
            val targetIdx = offsetToIdx[off + ins.codeOffset] ?: -1
            check(targetIdx != audioRegIdx) { "Branch at $idx jumps straight into VoiceSpeed.registerVoicePlayer" }
        }
        off += ins.codeUnits
    }
    val speedCalls = allClasses.values.flatMap { it.methods }.sumOf { m ->
        m.implementation?.instructions?.count {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                "Lapp/fifix/audio/VoiceSpeed;->speedFor(Ljava/lang/Object;)F"
        } ?: 0
    }
    check(speedCalls >= 2) { "Expected at least 2 VoiceSpeed.speedFor calls, found $speedCalls" }
    if ("signed" in args.drop(1)) {
        val verification = ApkVerifier.Builder(apk).setMinCheckedPlatformVersion(26).build().verify()
        check(verification.isVerified) { "APK signature invalid: ${verification.errors}" }
        println("APK signing certificate and signature verified")
    }
    // Build identity: the patched app must be able to name the commit that produced it (assets/fifix/build.json).
    ZipFile(apk).use { zip ->
        val entry = zip.getEntry("assets/fifix/build.json")
        check(entry != null) { "assets/fifix/build.json is missing: a bug report could not name this build" }
        val identity = zip.getInputStream(entry).readBytes().toString(Charsets.UTF_8)
        for (field in listOf("\"commit\"", "\"builtAt\"", "\"patches\"", "\"discord\""))
            check(identity.contains(field)) { "build.json has no $field: $identity" }
        println("Build identity: " + identity.trim())
    }
    println("PASS: privacy stubs in place, language files, manifest and providers renamed together, ${alignedPage / 1024} KB aligned native libraries, every extension, no private startup invocation, one main bundle load, guarded HBC98 prelude and footer, preserved original global instructions, host extension method/field/type linkage, ordinary-size bypass, instruction-aligned branches in every method, unique classes, valid registers, stubs excluded")
}

/**
 * What the APK carries besides code: the privacy stubs really overwrote their targets, the language files are the ones in
 * the repository, and native libraries can be mapped straight from the APK (extractNativeLibs=false).
 */
fun checkPackaging(zip: ZipFile, some: Boolean) {
    // Privacy: the prelude only appends to the bundle, so every target is still at its pinned offset. Each group is all
    // stubbed (selected) or all original (not selected); a mix means a stub went to the wrong place.
    val hbc = zip.getInputStream(zip.getEntry("assets/index.android.bundle")).readBytes()
    val groups = mapOf("analytics" to app.fifix.patches.HbcPrivacy.analytics, "telemetry" to app.fifix.patches.HbcPrivacy.telemetry,
        "crash" to app.fifix.patches.HbcPrivacy.crash)
    for ((group, targets) in groups) {
        val stubbed = targets.count { target ->
            val body = hbc.copyOfRange(target.offset, target.offset + target.size)
            val stub = app.fifix.patches.HbcPrivacy.stub(target)
            body.copyOfRange(0, stub.size).contentEquals(stub) && body.drop(stub.size).all { it.toInt() == 0 }
        }
        val original = targets.count { app.fifix.patches.HbcPrivacy.digest(hbc.copyOfRange(it.offset, it.offset + it.size)) == it.sha256 }
        check(stubbed == targets.size || (some && original == targets.size)) {
            "Privacy $group: $stubbed of ${targets.size} stubbed, $original original"
        }
        // Their compact headers are untouched: a stub never changes a function's size or frame.
        for (target in targets) check(hbc.copyOfRange(128 + target.id * 12, 140 + target.id * 12)
            .contentEquals(app.fifix.patches.HbcPrivacy.hex(target.header))) { "Privacy $group: header of ${target.name} #${target.id} changed" }
    }
    // Languages: exactly the files the repository lists, byte for byte.
    val folder = File("patches/src/main/resources/fifix/i18n")
    val codes = File(folder, "index.txt").readLines().map { it.trim() }.filter { it.isNotEmpty() }
    check(codes.size >= 10) { "Language index looks empty" }
    for (code in codes) {
        val entry = zip.getEntry("assets/fifix/i18n/$code.json") ?: error("assets/fifix/i18n/$code.json missing")
        check(zip.getInputStream(entry).readBytes().contentEquals(File(folder, "$code.json").readBytes())) { "assets/fifix/i18n/$code.json differs from the repository" }
    }
    val shipped = zip.entries().asSequence().map { it.name }.filter { it.startsWith("assets/fifix/i18n/") && it.endsWith(".json") }.count()
    check(shipped == codes.size) { "$shipped language files in the APK, ${codes.size} in index.txt" }
    // Native libraries: stored and page aligned, so Android maps them from the APK on 4 KB and 16 KB page devices alike.
    // 16 KB is the Play Store requirement for new builds; a 4 KB-aligned side build still installs on every device, so
    // it is reported (page: 16384 or 4096 in the PASS line) instead of failing the run. Morphe's own signer decides
    // the alignment, and scripts/sign_apk.py --alignment 16384 is the way to get the 16 KB variant.
    RandomAccessFile(zip.name, "r").use { raf ->
        var libraries = 0
        var fourK = false
        for (entry in zip.entries()) {
            if (!entry.name.startsWith("lib/") || !entry.name.endsWith(".so")) continue
            libraries++
            check(entry.method == java.util.zip.ZipEntry.STORED) { "${entry.name} is compressed" }
            val local = localHeaderOffset(raf, entry.name)
            raf.seek(local + 26)
            val nameLength = raf.readUnsignedByte() or (raf.readUnsignedByte() shl 8)
            val extraLength = raf.readUnsignedByte() or (raf.readUnsignedByte() shl 8)
            val data = local + 30 + nameLength + extraLength
            check(data % 16384 == 0L || data % 4096 == 0L) { "${entry.name} starts at $data, not page aligned" }
            if (data % 16384 != 0L) fourK = true
        }
        check(libraries > 0) { "No native libraries" }
        alignedPage = if (fourK) 4096 else 16384
    }
}

/** Local header offsets from the ZIP's central directory (java.util.zip doesn't expose them). */
private var centralDirectory: Map<String, Long>? = null
/** Page size the native libraries in the checked APK are aligned to; set by checkPackaging. */
private var alignedPage = 16384
fun localHeaderOffset(raf: RandomAccessFile, name: String): Long {
    centralDirectory?.let { return it[name] ?: error("$name not in the central directory") }
    val length = raf.length()
    val tail = ByteArray(minOf(length, 65557L).toInt())
    raf.seek(length - tail.size); raf.readFully(tail)
    val end = (tail.size - 22 downTo 0).first { ByteBuffer.wrap(tail, it, 4).order(ByteOrder.LITTLE_ENDIAN).int == 0x06054b50 }
    val eocd = ByteBuffer.wrap(tail).order(ByteOrder.LITTLE_ENDIAN)
    val size = eocd.getInt(end + 12).toLong() and 0xffffffffL
    val start = eocd.getInt(end + 16).toLong() and 0xffffffffL
    val directory = ByteArray(size.toInt()).also { raf.seek(start); raf.readFully(it) }
    val buffer = ByteBuffer.wrap(directory).order(ByteOrder.LITTLE_ENDIAN)
    val map = HashMap<String, Long>()
    var at = 0
    while (at + 46 <= directory.size && buffer.getInt(at) == 0x02014b50) {
        val nameLength = buffer.getShort(at + 28).toInt() and 0xffff
        val extra = buffer.getShort(at + 30).toInt() and 0xffff
        val comment = buffer.getShort(at + 32).toInt() and 0xffff
        map[String(directory, at + 46, nameLength, Charsets.UTF_8)] = buffer.getInt(at + 42).toLong() and 0xffffffffL
        at += 46 + nameLength + extra + comment
    }
    centralDirectory = map
    return map[name] ?: error("$name not in the central directory")
}

/**
 * The manifest still describes the Discord build Fifix targets, and every provider authority and app permission uses the
 * APK's own package name. Custom branding renames them together; one left behind stops the copy installing next to Discord.
 */
fun checkManifest(apk: File) {
    RandomAccessFile(apk, "r").use { raf ->
        val parser = AndroidBinXmlParser(ApkUtils.getAndroidManifest(DataSources.asDataSource(raf)))
        fun attr(name: String) = (0 until parser.attributeCount).firstOrNull { parser.getAttributeName(it) == name }
            ?.let { runCatching { parser.getAttributeStringValue(it) }.getOrNull() }
        var pkg: String? = null
        val stray = mutableListOf<String>()
        var event = parser.eventType
        while (event != AndroidBinXmlParser.EVENT_END_DOCUMENT) {
            if (event == AndroidBinXmlParser.EVENT_START_ELEMENT) when (parser.name) {
                "manifest" -> {
                    pkg = attr("package")
                    check(attr("versionCode") == "355010" && attr("versionName") == "355.10 - Stable") {
                        "Manifest is ${attr("versionName")} (${attr("versionCode")}), not Discord 355.10 - Stable"
                    }
                }
                "provider" -> attr("authorities")?.split(";")?.filter { !it.startsWith("$pkg.") }?.let { stray += it }
                "permission" -> attr("name")?.let { if (!it.startsWith("$pkg.")) stray += it }
            }
            event = parser.next()
        }
        check(pkg != null && Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$").matches(pkg)) { "Bad package name $pkg" }
        check(stray.isEmpty()) { "Not renamed to $pkg: $stray" }
        println("Manifest: $pkg, Discord 355.10 - Stable, providers and permissions under $pkg")
    }
}
// probe
