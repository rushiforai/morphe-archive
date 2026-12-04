package app.nicoid.patches

import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.util.FieldUtil
import com.android.tools.smali.dexlib2.util.MethodUtil
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

private object Payload {
    fun open(name: String) = checkNotNull(javaClass.getResourceAsStream("/nicoid/$name")) {
        "Missing nicoid patch payload: $name"
    }
}

private val nicoid649 = Compatibility(
    name = "nicoid",
    packageName = "com.sauzask.nicoid",
    apkFileType = ApkFileType.APK,
    targets = listOf(AppTarget(version = "6.49"))
)




private fun ResourcePatchContext.originalApk(): File {
    fun readField(owner: Class<*>, instance: Any, name: String): Any? =
        owner.getDeclaredField(name).apply { isAccessible = true }.get(instance)

    return try {
        val config = readField(ResourcePatchContext::class.java, this, "config") as PatcherConfig
        readField(PatcherConfig::class.java, config, "apkFile") as File
    } catch (failure: ReflectiveOperationException) {
        throw IllegalStateException("Could not locate the original APK for integrity verification.", failure)
    }
}

internal fun verifyOriginalApk(file: File, hashes: InputStream) {
    val required = setOf("classes.dex", "resources.arsc", "AndroidManifest.xml")
    val entries = hashes.bufferedReader().use { reader ->
        val result = LinkedHashMap<String, String>()
        reader.forEachLine { line ->
            if (line.isBlank()) return@forEachLine
            val (digest, path) = line.split(' ', limit = 2)
            check(path in required && digest.length == 64 && result.put(path, digest) == null) {
                "Invalid original APK integrity entry: $path"
            }
        }
        check(result.keys == required) { "Missing original APK integrity entries" }
        result
    }

    ZipFile(file).use { archive ->
        val contents = archive.entries().asSequence().filter { it.name in required }.toList()
        check(contents.size == required.size && contents.map { it.name }.toSet() == required &&
            contents.none { it.isDirectory }) { "Missing or duplicate original APK entries." }
        val buffer = ByteArray(8192)
        for (entry in contents) {
            val digest = MessageDigest.getInstance("SHA-256")
            archive.getInputStream(entry).use { input ->
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            check(actual == entries.getValue(entry.name)) {
                "Unsupported input APK: ${entry.name} differs from the tested nicoid 6.49."
            }
        }
    }
    check(LegacyOkHttpPrune262.isSupportedOriginalApk(file)) {
        "Unsupported input APK: archive differs from the tested nicoid 6.49."
    }
}

private val castRootEntries = setOf(
    "play-services-base.properties", "play-services-basement.properties",
    "play-services-cast.properties", "play-services-cast-framework.properties",
    "play-services-flags.properties", "play-services-tasks.properties",
    "firebase-encoders-json.properties", "firebase-encoders-proto.properties", "firebase-encoders.properties",
    "transport-api.properties", "transport-backend-cct.properties", "transport-runtime.properties",
)

// Raw compiled resource differences preserve the exact IDs referenced by the original smali.
// Verify the complete original archive before any resource write.
private val nicoidResources = rawResourcePatch {
    compatibleWith(nicoid649)
    execute {
        Payload.open("input-hashes.txt").use { hashes ->
            verifyOriginalApk(originalApk(), hashes)
        }
        val root = get("classes.dex").parentFile.canonicalFile
        ZipInputStream(Payload.open("resources.zip")).use { zip ->
            val seen = HashSet<String>()
            while (true) {
                val entry = zip.nextEntry ?: break
                val path = entry.name
                check(!entry.isDirectory && path.split('/').none { it.isEmpty() || it == "." || it == ".." }
                    && '\\' !in path && seen.add(path) &&
                    (path in castRootEntries || path == "AndroidManifest.xml" || path == "resources.arsc" || path.startsWith("res/"))) {
                    "Unexpected compiled resource path: $path"
                }
                val output = root.resolve(path).canonicalFile
                check(output.toPath().startsWith(root.toPath())) { "Compiled resource escapes the work directory" }
                output.parentFile.mkdirs()
                output.outputStream().use { zip.copyTo(it) }
                zip.closeEntry()
            }
        }
        LegacyOkHttpPrune262.deleteRootAds92(this)
        for (name in listOf("play-services-measurement-base.properties", "play-services-measurement-sdk-api.properties")) {
            delete(name, null)
        }
    }
}


@Suppress("unused")
val nicoidModPatch = bytecodePatch(
    name = "nicoid Re",
    description = "Morphe patch for nicoid. Supports the current NicoNico video service, dark mode, and Android 16, with additional feature improvements.",
    default = true
) {
    compatibleWith(nicoid649)
    dependsOn(nicoidResources)
    extendWith("nicoid/helpers.mpe")
    execute {
        BufferedInputStream(Payload.open("method-delta.dex")).use { stream ->
            val delta = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), stream)
            for (source in delta.classes) {
                val target = mutableClassDefBy(source.type)
                check(target.superclass == source.superclass) { "Unexpected class hierarchy: ${source.type}" }
                // Materialize all views before editing so lazy direct/virtual views stay in sync.
                val methods = target.methods
                val direct = target.directMethods
                val virtual = target.virtualMethods
                for (method in source.methods) {
                    val prior = methods.filter { it.name == method.name &&
                        it.parameterTypes == method.parameterTypes && it.returnType == method.returnType }
                    methods.removeAll(prior.toSet())
                    direct.removeAll(prior.toSet())
                    virtual.removeAll(prior.toSet())
                    val replacement = method.toMutable()
                    methods.add(replacement)
                    if (MethodUtil.isDirect(method)) direct.add(replacement) else virtual.add(replacement)
                }
                val fields = target.fields
                val static = target.staticFields
                val instance = target.instanceFields
                fields.clear(); static.clear(); instance.clear()
                for (field in source.fields) {
                    val replacement = field.toMutable()
                    fields.add(replacement)
                    if (FieldUtil.isStatic(field)) static.add(replacement) else instance.add(replacement)
                }
                target.setAccessFlags(source.accessFlags)
                SwipeInterfaceMerge220.apply(target, source)
            }
        }
        val settings = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidSetting;")
        var loginSummaries = 0
        for (method in settings.methods) {
            for ((index, instruction) in (method.implementation?.instructions?.toList() ?: continue).withIndex()) {
                val text = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                if (text == "ログイン情報を保存済み（サイト側の認証は未確認）") {
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-string v$register, \"ログイン情報を保存済み\"")
                    loginSummaries++
                }
            }
        }
        check(loginSummaries == 1) { "Unexpected login summaries: $loginSummaries" }
        val webLogin = mutableClassDefBy("Lcom/sauzask/nicoid/ModernLoginActivity;").methods.single { it.name == "onCreate" }
        var loginLoads = 0
        for ((index, instruction) in checkNotNull(webLogin.implementation).instructions.toList().withIndex()) {
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.definingClass == "Landroid/webkit/WebView;" && ref.name == "loadUrl") {
                val call = instruction as FiveRegisterInstruction
                webLogin.replaceInstruction(index, "invoke-static {v${call.registerC}, v${call.registerD}}, Le/e/a/LoginSupport;->loadLogin(Landroid/webkit/WebView;Ljava/lang/String;)V")
                loginLoads++
            }
        }
        check(loginLoads == 1) { "Unexpected login page loads: $loginLoads" }
        // Stored history uses bare IDs; displayed rows use full watch URLs.
        val deletionTypes = listOf("Lcom/sauzask/nicoid/LocalHistoryBulkDelete;", "Lcom/sauzask/nicoid/NicoidVideoListFragment\$f\$e;")
        for (type in deletionTypes) {
            val deletion = mutableClassDefBy(type).methods.single { it.name == "onClick" && it.parameterTypes.size == 2 }
            var comparisons = 0
            var writes = 0
            for ((index, instruction) in checkNotNull(deletion.implementation).instructions.toList().withIndex()) {
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val call = instruction as? FiveRegisterInstruction ?: continue
                if (ref.definingClass == "Ljava/lang/String;" && ref.name == "equals") {
                    deletion.replaceInstruction(index, "invoke-static {v${call.registerC}, v${call.registerD}}, Le/e/a/HistoryRules;->same(Ljava/lang/String;Ljava/lang/Object;)Z")
                    comparisons++
                } else if (ref.definingClass == "Ljava/util/HashSet;" && ref.name == "contains") {
                    deletion.replaceInstruction(index, "invoke-static {v${call.registerC}, v${call.registerD}}, Le/e/a/HistoryRules;->contains(Ljava/util/Set;Ljava/lang/Object;)Z")
                    comparisons++
                } else if (ref.definingClass == "Le/e/a/v0;" && ref.parameterTypes == listOf("I", "Lorg/json/JSONArray;", "Landroid/content/Context;")) {
                    deletion.replaceInstruction(index, "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}}, Le/e/a/HistorySupport;->write(ILorg/json/JSONArray;Landroid/content/Context;)I")
                    writes++
                }
            }
            check(comparisons == 1 && writes == 1) { "Unexpected history deletion hooks: $type ($comparisons, $writes)" }
        }
        val historyLoad = mutableClassDefBy("Le/e/a/y1;").methods.single { it.name == "run" }
        var historyFormats = 0
        for ((index, instruction) in checkNotNull(historyLoad.implementation).instructions.toList().withIndex()) {
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.definingClass == "Ljava/lang/String;" && ref.name == "format") {
                val call = instruction as FiveRegisterInstruction
                historyLoad.replaceInstruction(index, "invoke-static {v${call.registerC}, v${call.registerD}}, Le/e/a/HistorySupport;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;")
                historyFormats++
            }
        }
        check(historyFormats == 1) { "Unexpected history date formats: $historyFormats" }
        val historyStore = mutableClassDefBy("Le/e/a/v0;").methods.single {
            it.name == "a" && it.parameterTypes == listOf("Lorg/json/JSONObject;", "Landroid/content/Context;")
        }
        val historyRecord = checkNotNull(historyStore.implementation).registerCount - 2
        historyStore.addInstructions(0, "invoke-static/range {v$historyRecord .. v$historyRecord}, Le/e/a/ContentFilter;->rememberHistory(Lorg/json/JSONObject;)V")
        val historyInstructions = checkNotNull(historyLoad.implementation).instructions.toList()
        val newHistoryRow = historyInstructions.indices.single { index ->
            val ref = (historyInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Le/e/a/x1;" && ref.name == "<init>"
        }
        val rowCall = historyInstructions[newHistoryRow] as FiveRegisterInstruction
        // The supported local-history loader keeps its source JSON record in v0.
        historyLoad.addInstructions(newHistoryRow + 1,
            "invoke-static {v${rowCall.registerC}, v0}, Le/e/a/ContentFilter;->restoreHistory(Ljava/lang/Object;Lorg/json/JSONObject;)V")
        val adapter = mutableClassDefBy("Le/e/a/b0;")
        val notify = adapter.methods.single { it.name == "notifyDataSetChanged" }
        val notifyThis = checkNotNull(notify.implementation).registerCount - 1
        notify.addInstructions(0, "invoke-static/range {v$notifyThis .. v$notifyThis}, Le/e/a/ContentFilter;->filter(Ljava/lang/Object;)V")
        val adapterConstructor = adapter.methods.single { it.name == "<init>" }
        val adapterThis = checkNotNull(adapterConstructor.implementation).registerCount - 5
        val constructorReturn = checkNotNull(adapterConstructor.implementation).instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        adapterConstructor.addInstructions(constructorReturn, "invoke-static/range {v$adapterThis .. v$adapterThis}, Le/e/a/ContentFilter;->filter(Ljava/lang/Object;)V")
        mutableClassDefBy("Lcom/sauzask/nicoid/NicoidChromecastReceiverSelect;").methods.single { it.name == "onCreate" }
            .addInstructions(0, "invoke-static {}, Le/e/a/CastDiagnostics;->discovery()V")
        mutableClassDefBy("Lcom/sauzask/nicoid/NicoidChormecastSenderService\$c;").methods.single {
            it.name == "a" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        }.addInstructions(0, "invoke-static {}, Le/e/a/CastDiagnostics;->connected()V")
        val castResult = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidChormecastSenderService\$c\$a;").methods.single { it.name == "a" }
        val castResultCode = checkNotNull(castResult.implementation).instructions.toList()
        val castStatus = castResultCode.indices.single { index ->
            val ref = (castResultCode[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.returnType == "Lcom/google/android/gms/common/api/Status;"
        }
        val castStatusRegister = (castResultCode[castStatus + 1] as OneRegisterInstruction).registerA
        castResult.addInstructions(castStatus + 2, "invoke-static {v$castStatusRegister}, Le/e/a/CastDiagnostics;->receiverResult(Ljava/lang/Object;)V")
        val castStream = mutableClassDefBy("Le/e/a/p;").methods.single {
            it.name == "a" && it.parameterTypes == listOf("Ljava/lang/String;", "Lorg/apache/http/client/CookieStore;", "Ljava/lang/String;")
        }
        val castUrlRegister = checkNotNull(castStream.implementation).registerCount - 3
        val castStreamCode = checkNotNull(castStream.implementation).instructions.toList()
        val startRelay = castStreamCode.indices.single { index ->
            val ref = (castStreamCode[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "start" && ref.parameterTypes.isEmpty() &&
                ref.definingClass in setOf("Ljava/lang/Thread;", "Le/e/a/o2;")
        }
        val castCallback = castUrlRegister - 1
        castStream.addInstructions(startRelay,
            "invoke-static/range {v$castCallback .. v$castCallback}, Le/e/a/CastRelay;->attach(Ljava/lang/Object;)V")
        castStream.addInstructions(0, """
            invoke-static/range {v$castUrlRegister .. v$castUrlRegister}, Le/e/a/CastDiagnostics;->stream(Ljava/lang/String;)V
            invoke-static/range {v$castCallback .. v$castUrlRegister}, Le/e/a/CastRelay;->prepare(Ljava/lang/Object;Ljava/lang/String;)V
        """.trimIndent())
        val castServer = mutableClassDefBy("Le/e/a/o2;")
        val socketHandler = castServer.methods.single { it.name == "a" && it.parameterTypes == listOf("Ljava/net/Socket;") }
        val socketThis = checkNotNull(socketHandler.implementation).registerCount - 2
        check(socketThis >= 2) { "Cast handler requires scratch registers" }
        socketHandler.addInstructions(0, """
            invoke-static/range {v$socketThis .. v${socketThis + 1}}, Le/e/a/CastRelay;->dispatch(Ljava/lang/Object;Ljava/net/Socket;)Z
            move-result v0
            if-eqz v0, :legacy_cast_socket
            return-void
            :legacy_cast_socket
            nop
        """.trimIndent())
        val stopRelay = castServer.methods.single { it.name == "b" && it.parameterTypes.isEmpty() }
        val stopThis = checkNotNull(stopRelay.implementation).registerCount - 1
        stopRelay.addInstructions(0, "invoke-static/range {v$stopThis .. v$stopThis}, Le/e/a/CastRelay;->detach(Ljava/lang/Object;)V")
        val runRelay = castServer.methods.single { it.name == "run" }
        val runThis = checkNotNull(runRelay.implementation).registerCount - 1
        checkNotNull(runRelay.implementation).instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }.reversed().forEach { index ->
                runRelay.addInstructions(index, "invoke-static/range {v$runThis .. v$runThis}, Le/e/a/CastRelay;->detach(Ljava/lang/Object;)V")
            }
        for (type in listOf("Le/e/a/ModernRanking;", "Le/e/a/ModernSearch;")) {
            val loadPage = mutableClassDefBy(type).methods.single { it.name == "load" }
            val code = checkNotNull(loadPage.implementation).instructions.toList()
            val input = code.indices.single { index ->
                val ref = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Ljava/net/HttpURLConnection;" && ref.name == "getInputStream"
            }
            val register = (code[input] as FiveRegisterInstruction).registerC
            loadPage.replaceInstruction(input, "invoke-static {v$register}, Le/e/a/PageCache;->input(Ljava/net/HttpURLConnection;)Ljava/io/InputStream;")
        }
        // Y is the original menu refresh; PullRefresh.a is the swipe refresh.
        mutableClassDefBy("Lcom/sauzask/nicoid/NicoidVideoListFragment;").methods.single { it.name == "Y" && it.parameterTypes.isEmpty() }
            .addInstructions(0, "invoke-static {}, Le/e/a/PageCache;->refresh()V")
        mutableClassDefBy("Le/e/a/PullRefresh;").methods.single { it.name == "a" && it.parameterTypes.isEmpty() }
            .addInstructions(0, "invoke-static {}, Le/e/a/PageCache;->refresh()V")
        val cache = mutableClassDefBy("Le/e/a/CacheHls;")
        val download = cache.methods.single { it.name == "download" }
        val firstParameter = checkNotNull(download.implementation).registerCount - 4
        val cookieParameter = firstParameter + 3
        // Snapshot the delivery token once for this download, rather than reading a
        // mutable global token for every segment while another video may be playing.
        download.addInstructions(0, """
            invoke-static {v$firstParameter, v$cookieParameter}, Le/e/a/CacheSupport;->cookieFor(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$cookieParameter
        """.trimIndent())
        val connect = cache.methods.single { it.name == "connect" }
        val connectInstructions = checkNotNull(connect.implementation).instructions.toList()
        val response = connectInstructions.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Ljava/net/HttpURLConnection;" && ref.name == "getResponseCode"
        }
        check(response >= 0) { "Cache response-code hook was not found" }
        val connectionRegister = (connectInstructions[response] as FiveRegisterInstruction).registerC
        val statusRegister = (connectInstructions[response + 1] as OneRegisterInstruction).registerA
        connect.addInstructions(response + 2, """
            invoke-static {v$connectionRegister, v$statusRegister}, Le/e/a/CacheSupport;->http(Ljava/net/HttpURLConnection;I)V
        """.trimIndent())
        connect.addInstructions(response, """
            invoke-static {v$connectionRegister}, Le/e/a/CacheSupport;->beforeRequest(Ljava/net/HttpURLConnection;)V
        """.trimIndent())
        val cacheInstructions = checkNotNull(download.implementation).instructions.toList()
        val failure = cacheInstructions.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "printStackTrace"
        }
        check(failure >= 0) { "Cache error hook was not found" }
        val exceptionRegister = (cacheInstructions[failure] as FiveRegisterInstruction).registerC
        download.addInstructions(failure, """
            invoke-static {v$exceptionRegister}, Le/e/a/CacheSupport;->failed(Ljava/lang/Throwable;)V
        """.trimIndent())
        val top = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidTopActivity;")
        val create = top.methods.single { it.name == "onCreate" }
        var migrationChecks = 0
        for ((index, instruction) in checkNotNull(create.implementation).instructions.toList().withIndex()) {
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.definingClass == "Ljava/io/File;" && ref.name == "exists") {
                val register = (instruction as FiveRegisterInstruction).registerC
                create.replaceInstruction(index,
                    "invoke-static {v$register}, Le/e/a/CacheSupport;->needsMigration(Ljava/io/File;)Z")
                migrationChecks++
            }
        }
        check(migrationChecks == 4) { "Unexpected legacy storage migration checks: $migrationChecks" }
        val menu = top.methods.single {
            it.name == "a" && it.parameterTypes == listOf("Landroid/content/Context;", "Landroid/widget/ListView;", "Z")
        }
        val code = checkNotNull(menu.implementation)
        val bind = code.instructions.indexOfFirst {
            val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Landroid/widget/ListView;" && reference.name == "setAdapter"
        }
        check(bind >= 0) { "nicoid menu adapter binding was not found" }
        // The supported method-delta keeps Context in v0 and its complete row list in v7.
        menu.addInstructions(bind + 1, """
            invoke-static {v0, v7}, Le/e/a/ModernShorts;->finishMenu(Landroid/content/Context;Ljava/util/ArrayList;)V
            invoke-virtual {v8}, Landroid/widget/BaseAdapter;->notifyDataSetChanged()V
        """.trimIndent())
        // Capture payment flags from the same responses already used to build lists.
        for (type in listOf("Le/e/a/ModernRanking;", "Le/e/a/ModernSearch;", "Le/e/a/ModernRelated;")) {
            for (method in mutableClassDefBy(type).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                for ((index, instruction) in instructions.withIndex()) {
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val call = instruction as? FiveRegisterInstruction ?: continue
                    if (ref.definingClass == "Lorg/json/JSONArray;" && ref.name == "getJSONObject")
                        method.replaceInstruction(index, "invoke-static {v${call.registerC}, v${call.registerD}}, Le/e/a/PaidVideos;->item(Lorg/json/JSONArray;I)Lorg/json/JSONObject;")
                }
            }
        }
        // Older mylist/list loaders cast each JSON item before creating the row.
        for (method in mutableClassDefBy("Le/e/a/e0;").methods) {
            val instructions = method.implementation?.instructions?.toList() ?: continue
            for (index in instructions.indices.reversed()) {
                val instruction = instructions[index]
                val ref = (instruction as? ReferenceInstruction)?.reference as? TypeReference
                if (instruction.opcode == Opcode.CHECK_CAST && ref?.type == "Lorg/json/JSONObject;") {
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.addInstructions(index + 1, "invoke-static/range {v$register .. v$register}, Le/e/a/PaidVideos;->remember(Lorg/json/JSONObject;)V")
                }
            }
        }
        // Bind after the legacy Spanned-to-String conversion, so icon spans survive.
        // The supported adapter keeps the count TextView in v12 (post time is v1).
        val rows = mutableClassDefBy("Le/e/a/b0;").methods.single { it.name == "getView" }
        var countBindings = 0
        for ((index, instruction) in checkNotNull(rows.implementation).instructions.toList().withIndex()) {
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            val call = instruction as? FiveRegisterInstruction ?: continue
            if (ref?.definingClass == "Landroid/widget/TextView;" && ref.name == "setText" &&
                ref.parameterTypes == listOf("Ljava/lang/CharSequence;") && call.registerC == 12) {
                rows.replaceInstruction(index,
                    "invoke-static {v${call.registerC}, v${call.registerD}}, Le/e/a/VideoCounts;->setText(Landroid/widget/TextView;Ljava/lang/CharSequence;)V")
                countBindings++
            }
        }
        check(countBindings == 1) { "Unexpected video count bindings: $countBindings" }
        val rowInstructions = checkNotNull(rows.implementation).instructions.toList()
        val rowThis = checkNotNull(rows.implementation).registerCount - 4
        for (index in rowInstructions.indices.reversed()) {
            val instruction = rowInstructions[index]
            if (instruction.opcode == Opcode.RETURN_OBJECT) {
                val register = (instruction as OneRegisterInstruction).registerA
                // Keep original branch labels on the first hook instruction. Inserting
                // before RETURN alone lets goto/if paths jump over the badge binding.
                check(register != 0 && register != 1 && register != 2) { "Unexpected list return register: $register" }
                rows.replaceInstruction(index, "move-object/from16 v0, v$register")
                rows.addInstructions(index + 1, """
                    move-object/from16 v1, v$rowThis
                    move/from16 v2, v${rowThis + 1}
                    invoke-static {v0, v1, v2}, Le/e/a/PaidVideos;->bindAdapter(Landroid/view/View;Ljava/lang/Object;I)V
                    invoke-static {v0, v1, v2}, Le/e/a/ListActions;->bind(Landroid/view/View;Ljava/lang/Object;I)V
                    return-object v$register
                """.trimIndent())
            }
        }

        val info = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidVideoInfoFragment;")
            .methods.single { it.name == "a" && it.parameterTypes == listOf(
                "Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;") }
        val infoInstructions = checkNotNull(info.implementation).instructions.toList()
        val registrationText = infoInstructions.indices.filter {
            (infoInstructions[it] as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f0f01ef
        }.single()
        val registrationBind = (registrationText + 1 until infoInstructions.size).first { index ->
            val ref = (infoInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/widget/TextView;" && ref.name == "setText" &&
                ref.parameterTypes == listOf("Ljava/lang/CharSequence;")
        }
        val registrationCall = infoInstructions[registrationBind] as FiveRegisterInstruction
        info.replaceInstruction(registrationBind,
            "invoke-static {v${registrationCall.registerC}, v${registrationCall.registerD}}, Le/e/a/VideoInfoUi;->hideRegistration(Landroid/widget/TextView;Ljava/lang/CharSequence;)V")
        // Native delta builds the original tag buttons after an early VideoExtras bind.
        // Hook the final surface call, after the tag loop, preserving all original listeners.
        val tagFinishCode = checkNotNull(info.implementation).instructions.toList()
        val tagFinish = tagFinishCode.indices.single { index ->
            val ref = (tagFinishCode[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Le/e/a/UiTheme191;" && ref.name == "surface" &&
                ref.parameterTypes == listOf("Landroid/view/View;") &&
                tagFinishCode.getOrNull(index + 1)?.opcode == Opcode.RETURN_OBJECT
        }
        val tagSurfaceCall = tagFinishCode[tagFinish] as FiveRegisterInstruction
        check(tagSurfaceCall.registerC == 0 && checkNotNull(info.implementation).registerCount == 20) { "Unexpected video info tag hook registers" }
        // v1 is the original fragment (copied from p0 at method entry); v0 is the root view.
        info.addInstructions(tagFinish + 1,
            "invoke-static {v1, v0}, Le/e/a/VideoTags224;->finish(Lcom/sauzask/nicoid/NicoidVideoInfoFragment;Landroid/view/View;)V")
        val infoCreate = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidVideoInfoActivity;")
            .methods.single { it.name == "onCreate" }
        val infoCreateCode = checkNotNull(infoCreate.implementation)
        val infoCreateInstructions = infoCreateCode.instructions.toList()
        val contentView = infoCreateInstructions.indices.single { index ->
            val ref = (infoCreateInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "setContentView" && ref.parameterTypes == listOf("I")
        }
        val activityRegister = infoCreateCode.registerCount - 2
        infoCreate.addInstructions(contentView + 1,
            "invoke-static/range {v$activityRegister .. v$activityRegister}, Le/e/a/VideoInfoUi;->hideDivider(Landroid/app/Activity;)V")
        // Replace legacy authenticated writes before they inspect obsolete nullable metadata.
        val commentPost = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidVideoFragment;").methods.single {
            it.name == "a" && it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;") && it.returnType == "V"
        }
        val commentThis = checkNotNull(commentPost.implementation).registerCount - 3
        commentPost.addInstructions(0, """
            invoke-static/range {v$commentThis .. v${commentThis + 2}}, Le/e/a/ModernPosting;->comment(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V
            return-void
        """.trimIndent())
        val watchLater = mutableClassDefBy("Le/e/a/b1;").methods.single {
            it.name == "b" && it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == "V"
        }
        val laterThis = checkNotNull(watchLater.implementation).registerCount - 2
        watchLater.addInstructions(0, """
            invoke-static/range {v$laterThis .. v${laterThis + 1}}, Le/e/a/ModernPosting;->later(Ljava/lang/Object;Ljava/lang/String;)V
            return-void
        """.trimIndent())
        val languageChange = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidSetting\$e;").methods.single { it.name == "onPreferenceChange" }
        val languageThis = checkNotNull(languageChange.implementation).registerCount - 3
        languageChange.addInstructions(0, """
            invoke-static/range {v$languageThis .. v${languageThis + 2}}, Le/e/a/Review181;->language(Ljava/lang/Object;Landroid/preference/Preference;Ljava/lang/Object;)Z
            move-result v0
            return v0
        """.trimIndent())
        val settingsCreate = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidSetting;").methods.single { it.name == "onCreate" }
        val settingsThis = checkNotNull(settingsCreate.implementation).registerCount - 2
        for ((index, instruction) in checkNotNull(settingsCreate.implementation).instructions.toList().withIndex().toList().asReversed()) {
            if (instruction.opcode == Opcode.RETURN_VOID) settingsCreate.addInstructions(index,
                "invoke-static/range {v$settingsThis .. v$settingsThis}, Le/e/a/Review181;->settings(Landroid/preference/PreferenceActivity;)V")
        }
        val popupClick = mutableClassDefBy("Le/e/a/b0\$a;").methods.single { it.name == "onClick" }
        val popupCode = checkNotNull(popupClick.implementation)
        val popupThis = popupCode.registerCount - 2
        val showPopup = popupCode.instructions.toList().withIndex().single { (_, instruction) ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Ld/b/q/z;" && ref.name == "a" && ref.parameterTypes.isEmpty()
        }
        val popupRegister = (showPopup.value as FiveRegisterInstruction).registerC
        popupClick.addInstructions(showPopup.index, """
            invoke-static {v$popupThis, v$popupRegister}, Le/e/a/ListActions;->extra(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())
        popupClick.replaceInstruction(showPopup.index + 1,
            "invoke-static {v$popupThis, v$popupRegister}, Le/e/a/ListActions;->show(Ljava/lang/Object;Ljava/lang/Object;)V")
        val topMenu = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidTopActivity;").methods.single {
            it.name == "a" && it.parameterTypes == listOf("Landroid/content/Context;", "Landroid/widget/ListView;", "Z")
        }
        val menuIndex = checkNotNull(topMenu.implementation).instructions.toList().indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Le/e/a/ModernShorts;" && ref.name == "finishMenu"
        }
        check(menuIndex >= 0) { "Device menu insertion point is missing" }
        topMenu.addInstructions(menuIndex, "invoke-static {v0, v7}, Le/e/a/LocalPlaylists;->menu(Landroid/content/Context;Ljava/util/ArrayList;)V")
        val devicePage = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidNicorepoActivity;").methods.single { it.name == "t" && it.parameterTypes.isEmpty() }
        val pageThis = checkNotNull(devicePage.implementation).registerCount - 1
        devicePage.addInstructions(0, """
            invoke-static/range {v$pageThis .. v$pageThis}, Le/e/a/LocalPlaylists;->loadOrFeed(Landroid/app/Activity;)V
            return-void
        """.trimIndent())
        val videoTap = mutableClassDefBy("Lcom/devbrackets/android/exomedia/ui/widget/VideoView\$TouchListener;")
        val nativeSingle = videoTap.methods.single {
            it.name == "onSingleTapConfirmed" && it.parameterTypes == listOf("Landroid/view/MotionEvent;")
        }
        check(checkNotNull(nativeSingle.implementation).registerCount > 2) {
            "The native single tap callback has no scratch register"
        }
        // The Activity and popup routes each own single-tap controls.
        nativeSingle.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        // The nicoid overlays toggle on DOWN before ExoMedia sees any input.
        // Skip just that block; keep the rest of the native drag/seek listener.
        for ((listener, fragment, visible, command) in listOf(
            listOf("Le/e/a/d1;", "Lcom/sauzask/nicoid/NicoidVideoFragment;", "Q1", "j"),
            listOf("Le/e/a/t2;", "Le/e/a/a3;", "T1", "i")
        )) {
            val overlayTouch = mutableClassDefBy(listener).methods.single {
                it.name == "onTouch" && it.parameterTypes == listOf("Landroid/view/View;", "Landroid/view/MotionEvent;")
            }
            val code = checkNotNull(overlayTouch.implementation)
            val instructions = code.instructions.toList()
            val fallback = instructions.indices.single { index ->
                val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == fragment && ref.name == "c0" && ref.parameterTypes.isEmpty()
            }
            val branch = (fallback - 12 until fallback).single { index ->
                val instruction = instructions[index]
                val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.IGET_BOOLEAN && ref?.definingClass == fragment && ref.name == visible
            }
            check(instructions.subList(branch, fallback).any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == fragment && ref.name == command && ref.parameterTypes == listOf("I")
            }) { "Missing nicoid tap toggle: $listener" }
            val owner = (instructions[branch] as TwoRegisterInstruction).registerB
            val event = code.registerCount - 1
            check(event < 16) { "Unexpected nicoid overlay event register: $listener" }
            overlayTouch.addInstructionsWithLabels(branch, """
                invoke-static {v$owner, v$event}, Le/e/a/TapControls141;->nativeDown(Ljava/lang/Object;Landroid/view/MotionEvent;)V
                goto :nicoid_after_stock_toggle
            """.trimIndent(), ExternalLabel("nicoid_after_stock_toggle", instructions[fallback + 1]))
        }
        val touch = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidVideoActivity;").methods.single { it.name == "dispatchTouchEvent" }
        touch.addInstructions(0, """
            invoke-static {v1, v2}, Le/e/a/TapControls141;->activityInput(Landroid/app/Activity;Landroid/view/MotionEvent;)V
            invoke-static {v1, v2}, Le/e/a/Review181;->seekTouch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z
            move-result v0
            if-eqz v0, :review_normal_touch
            return v0
            :review_normal_touch
            nop
            invoke-static {v1, v2}, Le/e/a/Review181;->shortTap(Landroid/app/Activity;Landroid/view/MotionEvent;)V
        """.trimIndent())
        val fullscreen = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidVideoFragment;").methods.single { it.name == "h0" && it.parameterTypes.isEmpty() }
        val fullscreenThis = checkNotNull(fullscreen.implementation).registerCount - 1
        fullscreen.addInstructions(0, """
            invoke-static/range {v$fullscreenThis .. v$fullscreenThis}, Le/e/a/Review181;->portraitFullscreen(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :review_normal_fullscreen
            return-void
            :review_normal_fullscreen
            nop
        """.trimIndent())
        val preparedRun = mutableClassDefBy("Lcom/sauzask/nicoid/NicoidVideoFragment\$n;").methods.single { it.name == "onPrepared" }
        val preparedIndex = checkNotNull(preparedRun.implementation).instructions.toList().indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Le/e/a/PlaybackSession;" && ref.name == "prepared"
        }
        check(preparedIndex >= 0) { "Player preparation hook is missing" }
        preparedRun.addInstructions(preparedIndex,"invoke-static {v0}, Le/e/a/Review181;->restorePosition(Ljava/lang/Object;)V")
        val accountLoad=mutableClassDefBy("Le/e/a/b1;").methods.single {it.name=="a" && it.parameterTypes==listOf("Ljava/lang/String;")}
        val loadThis=checkNotNull(accountLoad.implementation).registerCount-2
        accountLoad.addInstructions(0,"""
            invoke-static/range {v$loadThis .. v${loadThis+1}}, Le/e/a/AccountLists;->load(Ljava/lang/Object;Ljava/lang/String;)V
            return-void
        """.trimIndent())
        val accountChooser = mutableClassDefBy("Le/e/a/b1;").methods.single {
            it.name == "a" && it.parameterTypes == listOf("Ljava/util/ArrayList;", "Ljava/lang/String;")
        }
        val chooserThis=checkNotNull(accountChooser.implementation).registerCount-3
        accountChooser.addInstructions(0,"""
            invoke-static/range {v$chooserThis .. v${chooserThis+2}}, Le/e/a/AccountLists;->show(Ljava/lang/Object;Ljava/util/ArrayList;Ljava/lang/String;)V
            return-void
        """.trimIndent())
        val userCreate=mutableClassDefBy("Lcom/sauzask/nicoid/NicoidUserVideoListActivity;").methods.single {it.name=="onCreate"}
        val userThis=checkNotNull(userCreate.implementation).registerCount-2
        val userSuper=checkNotNull(userCreate.implementation).instructions.toList().indexOfFirst {
            it.opcode==Opcode.INVOKE_SUPER && ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name=="onCreate"
        }
        check(userSuper>=0)
        userCreate.addInstructionsWithLabels(userSuper+1,"""
            invoke-static/range {v$userThis .. v$userThis}, Le/e/a/ChannelPage;->redirect(Landroid/app/Activity;)Z
            move-result v0
            if-eqz v0, :review_user_listing
            return-void
        """.trimIndent(), ExternalLabel("review_user_listing", userCreate.getInstruction(userSuper+1)))
        val localActivity=mutableClassDefBy("Lcom/sauzask/nicoid/NicoidNicorepoActivity;")
        val options=localActivity.methods.single {it.name=="onCreateOptionsMenu"}
        for((i,insn) in checkNotNull(options.implementation).instructions.toList().withIndex()) {
            val ref=(insn as? ReferenceInstruction)?.reference as? MethodReference
            if(ref?.definingClass=="Le/e/a/FollowFeed;" && ref.name=="menu") {
                val r=insn as FiveRegisterInstruction
                options.replaceInstruction(i,"invoke-static {v${r.registerC}, v${r.registerD}}, Le/e/a/LocalPlaylists;->menuOrFeed(Landroid/app/Activity;Landroid/view/Menu;)Z")
            }
        }
        val localDestroy=localActivity.methods.single {it.name=="onDestroy"}
        val destroyThis=checkNotNull(localDestroy.implementation).registerCount-1
        localDestroy.addInstructions(0,"invoke-static/range {v$destroyThis .. v$destroyThis}, Le/e/a/LocalPlaylists;->destroy(Landroid/app/Activity;)V")
        val localOptions=localActivity.methods.single {it.name=="onOptionsItemSelected"}
        val optionThis=checkNotNull(localOptions.implementation).registerCount-2
        localOptions.addInstructions(0,"""
            invoke-static/range {v$optionThis .. v${optionThis+1}}, Le/e/a/LocalPlaylists;->home(Landroid/app/Activity;Landroid/view/MenuItem;)Z
            move-result v0
            if-eqz v0, :review_default_option
            const/4 v0, 0x1
            return v0
            :review_default_option
            nop
        """.trimIndent())
        val videoListActivity=mutableClassDefBy("Lcom/sauzask/nicoid/NicoidVideoListActivity;")
        val historyMenu=videoListActivity.methods.single {it.name=="onCreateOptionsMenu"}
        // p1 is overwritten by move-result after the superclass call. Insert while it is still Menu.
        val historyMenuSuper=checkNotNull(historyMenu.implementation).instructions.indexOfLast { it.opcode==Opcode.INVOKE_SUPER }
        check(historyMenuSuper>=0)
        historyMenu.addInstructions(historyMenuSuper,"invoke-static {p0, p1}, Le/e/a/ListActions;->adjustHistoryMenu(Ljava/lang/Object;Landroid/view/Menu;)V")
        val historyOption=videoListActivity.methods.single {it.name=="onOptionsItemSelected"}
        historyOption.addInstructions(0,"""
            invoke-static {p0, p1}, Le/e/a/ListActions;->handleHistoryShuffle(Ljava/lang/Object;Landroid/view/MenuItem;)Z
            move-result v0
            if-eqz v0, :history_option_default
            const/4 v0, 0x1
            return v0
            :history_option_default
            nop
        """.trimIndent())
        val backMethod=ImmutableMethod(localActivity.type,"onBackPressed",emptyList(),"V",AccessFlags.PUBLIC.value,emptySet(),emptySet(),MutableMethodImplementation(2)).toMutable()
        backMethod.addInstructions(0,"""
            invoke-static {v1}, Le/e/a/LocalPlaylists;->back(Landroid/app/Activity;)Z
            move-result v0
            if-eqz v0, :review_back_default
            return-void
            :review_back_default
            invoke-super {v1}, Lcom/sauzask/nicoid/NicoidActivity;->onBackPressed()V
            return-void
        """.trimIndent())
        localActivity.methods.add(backMethod);localActivity.virtualMethods.add(backMethod)
        // Apply the same palette to all existing native forms, including comments and account folders.
        val dialogs=mutableListOf<String>()
        classDefForEach {cls->if((cls.type.startsWith("Lcom/sauzask/nicoid/")||cls.type.startsWith("Le/e/a/")) && cls.type!="Le/e/a/UiDialogs;" && !cls.type.startsWith("Le/e/a/PlaybackSession")) dialogs.add(cls.type)}
        for(type in dialogs) for(method in mutableClassDefBy(type).methods) {
            val code=method.implementation?.instructions?.toList() ?: continue
            for((i,insn) in code.withIndex()) {
                val ref=(insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if(ref.name!="show" || ref.parameterTypes.isNotEmpty()) continue
                val register=(insn as? FiveRegisterInstruction)?.registerC ?: continue
                if(ref.definingClass=="Landroid/app/AlertDialog;" && ref.returnType=="V")
                    method.replaceInstruction(i,"invoke-static/range {v$register .. v$register}, Le/e/a/UiDialogs;->show(Landroid/app/AlertDialog;)V")
                else if(ref.definingClass=="Landroid/app/AlertDialog\$Builder;" && ref.returnType=="Landroid/app/AlertDialog;")
                    method.replaceInstruction(i,"invoke-static/range {v$register .. v$register}, Le/e/a/UiDialogs;->showBuilder(Landroid/app/AlertDialog\$Builder;)Landroid/app/AlertDialog;")
            }
        }
        // Only known UI text is translated. URLs, IDs and preference values are preserved.
        val translatedStrings = Payload.open("ui-strings.txt").bufferedReader().useLines { lines ->
            lines.map { it.replace("\\n", "\n") }.toSet()
        }
        fun isUiResource(ref: MethodReference) = ref.name == "getString" &&
            ref.returnType == "Ljava/lang/String;" &&
            // SharedPreferences.getString(String, String) returns application data,
            // including credentials and IDs. Only Android resource overloads are UI.
            ((ref.parameterTypes.size == 1 && ref.parameterTypes[0] == "I") ||
                (ref.parameterTypes.size == 2 && ref.parameterTypes[0] == "I" &&
                    ref.parameterTypes[1] == "[Ljava/lang/Object;")) &&
            (ref.definingClass.startsWith("Landroid/content/") || ref.definingClass.startsWith("Landroid/app/") ||
                ref.definingClass.startsWith("Landroid/preference/") || ref.definingClass.startsWith("Lcom/sauzask/nicoid/"))
        fun isPreferenceString(ref: MethodReference) = ref.definingClass == "Landroid/content/SharedPreferences;" &&
            ref.name == "getString" && ref.parameterTypes.map { it.toString() } ==
                listOf("Ljava/lang/String;", "Ljava/lang/String;")
        val uiClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if ((cls.type.startsWith("Lcom/sauzask/nicoid/") || cls.type.startsWith("Le/e/a/")) &&
                !cls.type.startsWith("Le/e/a/UiStrings") && !cls.type.startsWith("Le/e/a/UiText") &&
                !cls.type.startsWith("Le/e/a/VideoCount") && !cls.type.startsWith("Le/e/a/ContentFilterRules") &&
                !cls.type.startsWith("Le/e/a/HistoryRules") && !cls.type.startsWith("Le/e/a/CastHls") &&
                !cls.type.startsWith("Le/e/a/CastRelay") && !cls.type.startsWith("Le/e/a/PageCache")) {
                if (cls.methods.any { method -> method.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    (ref is StringReference && ref.string in translatedStrings) ||
                        (ref is MethodReference && (isUiResource(ref) || isPreferenceString(ref)))
                } == true }) uiClasses.add(cls.type)
            }
        }
        for (type in uiClasses) for (method in mutableClassDefBy(type).methods) {
            // Older method payloads already contain translation hooks. Remove only
            // the paired hook immediately following a preference read, preserving
            // the original result register and every resource translation.
            val previous = method.implementation?.instructions?.toList() ?: continue
            for (index in previous.indices.reversed()) {
                if (index + 3 >= previous.size) continue
                val call = (previous[index] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (!isPreferenceString(call) || previous[index + 1].opcode != Opcode.MOVE_RESULT_OBJECT) continue
                var result = (previous[index + 1] as OneRegisterInstruction).registerA
                var cursor = index + 2
                while (true) {
                    val current = method.implementation!!.instructions.toList()
                    if (cursor + 1 >= current.size || current[cursor + 1].opcode != Opcode.MOVE_RESULT_OBJECT) break
                    val hook = current[cursor]
                    val translate = (hook as? ReferenceInstruction)?.reference as? MethodReference ?: break
                    val argument = when (hook) {
                        is FiveRegisterInstruction -> if (hook.registerCount == 1) hook.registerC else -1
                        is RegisterRangeInstruction -> if (hook.registerCount == 1) hook.startRegister else -1
                        else -> -1
                    }
                    if (argument != result || translate.definingClass != "Le/e/a/UiStrings;" ||
                        translate.name != "translate" || translate.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;")) break
                    val target = (current[cursor + 1] as OneRegisterInstruction).registerA
                    if (target == result) method.removeInstructions(cursor, 2)
                    else {
                        method.replaceInstruction(cursor, "move-object/16 v$target, v$result")
                        method.removeInstructions(cursor + 1, 1)
                        result = target
                        cursor++
                    }
                }
            }
            val instructions = method.implementation?.instructions?.toList() ?: continue
            for (index in instructions.indices.reversed()) {
                val insn = instructions[index]
                val ref = (insn as? ReferenceInstruction)?.reference
                val register = when {
                    ref is StringReference && ref.string in translatedStrings ->
                        (insn as? OneRegisterInstruction)?.registerA
                    insn.opcode == Opcode.MOVE_RESULT_OBJECT && index > 0 -> {
                        val call = (instructions[index - 1] as? ReferenceInstruction)?.reference as? MethodReference
                        if (call != null && isUiResource(call))
                            (insn as OneRegisterInstruction).registerA else null
                    }
                    else -> null
                } ?: continue
                method.addInstructions(index + 1, """
                    invoke-static/range {v$register .. v$register}, Le/e/a/UiStrings;->translate(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """.trimIndent())
            }
        }
        LegacyOkHttpPrune262.runAudited(this)
        migrateCastPublicCalls()
        isolateLegacyGoogleServices()
        Payload.open("cast-sdk.zip").use { installCastSdk(it) }
    }
}

/**
 * Establishes the public signatures on the bundled compatibility SDK. This lets the
 * app call public APIs before replacing the remainder of the legacy Cast transport.
 */
private fun BytecodePatchContext.migrateCastPublicCalls() {
    val sender = "Lcom/sauzask/nicoid/NicoidChormecastSenderService"
    val api = listOf(
        CastPublicCall("Lcom/google/android/gms/common/api/Status;", "o", "isSuccess", emptyList(), "Z",
            mapOf("Landroidx/appcompat/app/AppCompatDelegateImpl\$j;" to 1, "$sender\$c\$a;" to 1)),
        CastPublicCall("Lcom/google/android/gms/common/ConnectionResult;", "l", "getErrorCode", emptyList(), "I",
            mapOf("$sender\$d;" to 1)),
        CastPublicCall("Lcom/google/android/gms/cast/CastDevice;", "b", "getFromBundle",
            listOf("Landroid/os/Bundle;"), "Lcom/google/android/gms/cast/CastDevice;", mapOf("$sender;" to 1))
    )
    for (call in api) {
        val owner = mutableClassDefBy(call.owner)
        val methods = owner.methods
        val direct = owner.directMethods
        val virtual = owner.virtualMethods
        val original = methods.single {
            it.name == call.oldName && it.parameterTypes.map(CharSequence::toString) == call.parameters &&
                it.returnType == call.result
        }
        check(methods.none { it.name == call.publicName && it.parameterTypes.map(CharSequence::toString) == call.parameters })
        val publicMethod = ImmutableMethod(owner.type, call.publicName, original.parameters, original.returnType,
            original.accessFlags, original.annotations, original.hiddenApiRestrictions, original.implementation).toMutable()
        methods.add(publicMethod)
        if (MethodUtil.isDirect(publicMethod)) direct.add(publicMethod) else virtual.add(publicMethod)

        val signature = call.parameters.joinToString("") + ")" + call.result
        for ((caller, expected) in call.callers) {
            var replaced = 0
            for (method in mutableClassDefBy(caller).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                for ((index, instruction) in instructions.withIndex()) {
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (reference.definingClass != call.owner || reference.name != call.oldName ||
                        reference.parameterTypes.map(CharSequence::toString) != call.parameters || reference.returnType != call.result
                    ) continue
                    val opcode = if (MethodUtil.isDirect(original)) Opcode.INVOKE_STATIC else Opcode.INVOKE_VIRTUAL
                    check(instruction.opcode == opcode)
                    val invoke = instruction as FiveRegisterInstruction
                    check(invoke.registerCount == 1) { "Unexpected Cast call arity in $caller" }
                    method.replaceInstruction(index,
                        "${if (opcode == Opcode.INVOKE_STATIC) "invoke-static" else "invoke-virtual"} {v${invoke.registerC}}, ${call.owner}->${call.publicName}($signature")
                    replaced++
                }
            }
            check(replaced == expected) { "Unexpected public Cast call count in $caller: $replaced" }
        }
    }
}

private data class CastPublicCall(
    val owner: String,
    val oldName: String,
    val publicName: String,
    val parameters: List<String>,
    val result: String,
    val callers: Map<String, Int>
)
