package app.template.patches.brave.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DOWNLOAD_INFO = "Lorg/chromium/chrome/browser/download/DownloadInfo;"
private const val DOWNLOAD_ITEM = "Lorg/chromium/chrome/browser/download/DownloadItem;"
private const val GURL = "Lorg/chromium/url/GURL;"
private const val OTR_PROFILE_ID = "Lorg/chromium/chrome/browser/profiles/OtrProfileId;"
private const val AGGREGATOR = "Lorg/chromium/components/offline_items_collection/OfflineContentAggregatorBridge;"
private const val JNI_NATIVES = "LJ/N;"
private const val CONTEXT_MENU_PARAMS =
    "Lorg/chromium/components/embedder_support/contextmenu/ContextMenuParams;"

/**
 * DownloadInfo.createDownloadInfo, called by native code. Its parameter list is the JNI contract
 * with DownloadManagerService::OnDownloadCreated, so parameter positions have fixed meanings.
 */
private val CREATE_DOWNLOAD_INFO_PARAMETERS = listOf(
    "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", GURL, "Ljava/lang/String;",
    "J", "J", OTR_PROFILE_ID, "I", "I", "Z", "Z", "Z", "Z", GURL, GURL, "J", "J", "I", "Z", "I", "Z", "Z",
)
private const val PARAM_FILE_NAME = 1
private const val PARAM_URL = 3
private const val PARAM_MIME = 4
private const val PARAM_TOTAL_BYTES = 6
private const val PARAM_OTR_PROFILE = 7
private const val PARAM_STATE = 8
private const val PARAM_REFERRER = 15
private const val PARAM_TRANSIENT = 21

private object CreateDownloadInfoFingerprint : Fingerprint(
    definingClass = DOWNLOAD_INFO,
    name = "createDownloadInfo",
    returnType = DOWNLOAD_INFO,
    parameters = CREATE_DOWNLOAD_INFO_PARAMETERS,
)

/** Register of each parameter, by parameter index. */
private fun Method.parameterRegisters(): List<Int> {
    val implementation = implementation ?: throw PatchException("$name has no code")
    val sizes = parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    // Parameters fill the last registers; an instance method's `this` sits just before them.
    var register = implementation.registerCount - sizes.sum()
    return sizes.map { size -> register.also { register += size } }
}

private fun Instruction.invokeRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

private val MOVES = setOf(
    Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
    Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
    Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
)

/**
 * Follows values through one straight-line method: which origin each register holds when a
 * field of [store] is written. [seed] gives the starting origins; [onInvoke] may give the origin
 * of an invoke's result.
 */
private fun <T> Method.fieldOrigins(
    store: String,
    seed: Map<Int, T>,
    keepOnStaticGet: Boolean = false,
    onInvoke: (MethodReference, List<T?>) -> T? = { _, _ -> null },
    onRead: (FieldReference) -> T? = { null },
): Map<String, T> {
    val origins = seed.toMutableMap()
    val stored = mutableMapOf<String, T>()
    var result: T? = null
    for (instruction in implementation!!.instructions) {
        val opcode = instruction.opcode
        val reference = (instruction as? ReferenceInstruction)?.reference
        when {
            reference is MethodReference && opcode.name.lowercase().startsWith("invoke") -> {
                result = onInvoke(reference, instruction.invokeRegisters().map { origins[it] })
                continue
            }
            opcode == Opcode.MOVE_RESULT || opcode == Opcode.MOVE_RESULT_OBJECT || opcode == Opcode.MOVE_RESULT_WIDE -> {
                val target = (instruction as OneRegisterInstruction).registerA
                result?.let { origins[target] = it } ?: origins.remove(target)
            }
            opcode in MOVES -> {
                val target = (instruction as OneRegisterInstruction).registerA
                origins[(instruction as TwoRegisterInstruction).registerB]?.let { origins[target] = it }
                    ?: origins.remove(target)
            }
            reference is FieldReference && opcode.name.lowercase().startsWith("iput") && reference.definingClass == store -> {
                val source = (instruction as OneRegisterInstruction).registerA
                origins[source]?.let { stored.putIfAbsent(reference.name, it) }
            }
            reference is FieldReference && opcode.name.lowercase().startsWith("iget") -> {
                val target = (instruction as OneRegisterInstruction).registerA
                onRead(reference)?.let { origins[target] = it } ?: origins.remove(target)
            }
            opcode == Opcode.SGET_OBJECT && keepOnStaticGet -> Unit // a default for a null value
            opcode.setsRegister() -> origins.remove((instruction as OneRegisterInstruction).registerA)
        }
        result = null
    }
    return stored
}

private fun BytecodePatchContext.method(reference: MethodReference): Method =
    mutableClassDefBy(reference.definingClass).methods.singleOrNull {
        it.name == reference.name && it.returnType == reference.returnType &&
            it.parameterTypes.map(CharSequence::toString) == reference.parameterTypes.map(CharSequence::toString)
    } ?: throw PatchException("Method not found: $reference")

/**
 * Resolves Brave's obfuscated download names from code structure: data flow through
 * createDownloadInfo and its builder, the DownloadItem constructor, and the aggregator bridge.
 * Returns key=value pairs for BraveExternalDownloader.symbols().
 */
internal fun BytecodePatchContext.resolveDownloadSymbols(): String {
    val symbols = linkedMapOf<String, String>()

    // createDownloadInfo: parameter -> builder field; the GURL getter it calls is getSpec().
    val create = CreateDownloadInfoFingerprint.match().method
    val parameters = create.parameterRegisters()
    var spec: MethodReference? = null
    val builderOrigins = create.fieldOrigins(
        store = create.implementation!!.instructions.firstNotNullOfOrNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { ref -> it.opcode == Opcode.INVOKE_VIRTUAL && ref.returnType == DOWNLOAD_INFO && ref.parameterTypes.isEmpty() }
                ?.definingClass
        } ?: throw PatchException("DownloadInfo builder not found"),
        seed = parameters.withIndex().associate { (index, register) -> register to index },
        onInvoke = { reference, arguments ->
            if (reference.definingClass == GURL && reference.returnType == "Ljava/lang/String;" &&
                reference.parameterTypes.isEmpty() && arguments.firstOrNull() == PARAM_URL
            ) {
                spec = reference
                null
            } else if (reference.returnType == "Ljava/lang/String;" && PARAM_MIME in arguments) {
                PARAM_MIME // MimeUtils.remapGenericMimeType(mime, ...)
            } else {
                null
            }
        },
    )
    symbols["gurlSpec"] = spec?.name ?: throw PatchException("GURL.getSpec call not found")

    // Builder.build(): builder field -> DownloadInfo field.
    val build = create.implementation!!.instructions.firstNotNullOf {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)
            ?.takeIf { ref -> it.opcode == Opcode.INVOKE_VIRTUAL && ref.returnType == DOWNLOAD_INFO && ref.parameterTypes.isEmpty() }
    }
    val builder = build.definingClass
    val infoOrigins = method(build).fieldOrigins(
        store = DOWNLOAD_INFO,
        seed = emptyMap<Int, Int>(),
        keepOnStaticGet = true,
        onRead = { field -> if (field.definingClass == builder) builderOrigins[field.name] else null },
    )
    fun infoField(key: String, parameter: Int) {
        symbols[key] = infoOrigins.entries.firstOrNull { it.value == parameter }?.key
            ?: throw PatchException("DownloadInfo field for parameter $parameter not found")
    }
    infoField("infoFileName", PARAM_FILE_NAME)
    infoField("infoUrl", PARAM_URL)
    infoField("infoMime", PARAM_MIME)
    infoField("infoTotalBytes", PARAM_TOTAL_BYTES)
    infoField("infoOtr", PARAM_OTR_PROFILE)
    infoField("infoState", PARAM_STATE)
    infoField("infoReferrer", PARAM_REFERRER)
    infoField("infoTransient", PARAM_TRANSIENT)

    // DownloadItem(boolean useAndroidDownloadManager, DownloadInfo info).
    val itemConstructor = mutableClassDefBy(DOWNLOAD_ITEM).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", DOWNLOAD_INFO)
    } ?: throw PatchException("DownloadItem(boolean, DownloadInfo) not found")
    val itemOrigins = itemConstructor.fieldOrigins(
        store = DOWNLOAD_ITEM,
        seed = itemConstructor.parameterRegisters().withIndex().associate { (index, register) -> register to index },
    )
    symbols["itemAndroid"] = itemOrigins.entries.firstOrNull { it.value == 0 }?.key
        ?: throw PatchException("DownloadItem Android flag not found")
    symbols["itemInfo"] = itemOrigins.entries.firstOrNull { it.value == 1 }?.key
        ?: throw PatchException("DownloadItem info field not found")

    // The aggregator's per-item natives take a ContentId. JNI natives are numbered in name
    // order, so cancel, pause and resume come in that order.
    val aggregator = mutableClassDefBy(AGGREGATOR)
    val itemNatives = aggregator.methods.mapNotNull { method ->
        if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V" || method.parameterTypes.size != 1) {
            return@mapNotNull null
        }
        val instructions = method.implementation?.instructions?.toList() ?: return@mapNotNull null
        val call = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == JNI_NATIVES
        }
        if (call < 0) return@mapNotNull null
        val id = instructions.take(call).lastOrNull { it is NarrowLiteralInstruction }
            ?.let { (it as NarrowLiteralInstruction).narrowLiteral } ?: return@mapNotNull null
        Triple(method, method.parameterTypes.single().toString(), id)
    }
    val contentId = itemNatives.map { it.second }.distinct().singleOrNull()
        ?: throw PatchException("Aggregator ContentId methods not found: ${itemNatives.size}")
    if (itemNatives.size != 3 || itemNatives.map { it.third }.distinct().size != 3) {
        throw PatchException("Expected cancel, pause and resume natives: ${itemNatives.map { it.first.name to it.third }}")
    }
    symbols["contentIdClass"] = contentId.removePrefix("L").removeSuffix(";").replace('/', '.')
    // Name order: cancelDownload, pauseDownload, resumeDownload.
    val byNumber = itemNatives.sortedBy { it.third }
    symbols["cancelMethod"] = byNumber[0].first.name
    symbols["pauseMethod"] = byNumber[1].first.name
    symbols["resumeMethod"] = byNumber[2].first.name

    // DownloadInfo stores the item's ContentId.
    val infoClass = mutableClassDefBy(DOWNLOAD_INFO)
    symbols["infoContentId"] = infoClass.fields.singleOrNull { it.type == contentId }?.name
        ?: throw PatchException("DownloadInfo ContentId field not found")

    // OfflineContentAggregatorFactory.get(): the only static, argument-free getter of the bridge.
    val factories = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        if (classDef.type == AGGREGATOR) return@classDefForEach
        classDef.methods.forEach { method ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
                method.returnType == AGGREGATOR
            ) {
                factories += classDef.type to method.name
            }
        }
    }
    val factory = factories.singleOrNull() ?: throw PatchException("Aggregator factory not found: $factories")
    symbols["factoryClass"] = factory.first.removePrefix("L").removeSuffix(";").replace('/', '.')
    symbols["factoryMethod"] = factory.second

    return symbols.entries.joinToString(";") { "${it.key}=${it.value}" }
}

/**
 * Resolves the ContextMenuParams fields the context menu download hook reads. create(...) is
 * called by native code, so parameter positions are the JNI contract: page URL, link URL, link
 * text, unfiltered link URL, source (image or video) URL, alternate text, image data, ...
 */
internal fun BytecodePatchContext.resolveContextMenuSymbols(): String {
    val create = mutableClassDefBy(CONTEXT_MENU_PARAMS).methods.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == CONTEXT_MENU_PARAMS && it.parameterTypes.size == 20
    } ?: throw PatchException("ContextMenuParams.create not found")
    val origins = create.fieldOrigins(
        store = CONTEXT_MENU_PARAMS,
        seed = create.parameterRegisters().withIndex().associate { (index, register) -> register to index },
    )
    val symbols = linkedMapOf<String, String>()
    fun field(key: String, parameter: Int) {
        symbols[key] = origins.entries.firstOrNull { it.value == parameter }?.key
            ?: throw PatchException("ContextMenuParams field for parameter $parameter not found")
    }
    field("cmPage", 4)
    field("cmLink", 5)
    field("cmUnfiltered", 7)
    field("cmSrc", 8)
    return symbols.entries.joinToString(";") { "${it.key}=${it.value}" }
}
