/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.comment

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.interaction.sharesheet.SHARE_MAKE_STICKER
import app.morphe.patches.pinedrama.interaction.sharesheet.addOwnedShareAction
import app.morphe.patches.pinedrama.interaction.sharesheet.ownedShareActionsPatch
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.registerForBuildDetails
import app.morphe.util.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.AnnotationVisibility
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotationElement
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.value.ImmutableArrayEncodedValue
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue

internal const val STICKER_CREATOR = "Lapp/morphe/extension/pinedrama/comment/StickerCreator;"
/** The basic sticker panel's Saved page. Since 48.0.4 it ships only in the df_im_bootfinish module. */
internal const val FAVOURITE_STICKER_PAGE = "Lcom/ss/android/ugc/aweme/im/sticker/basic/panel/BasicFavouriteStickerPageCell;"
internal const val COMMENT_KEYBOARD_PANELS =
    "Lcom/ss/android/ugc/aweme/comment/keyboard/keyboardv2/refactor/CommentKeyboardMultiPanelAssem;"
private const val STICKER_STORE_HELPER = "Lcom/ss/android/ugc/aweme/util/IStickerStoreHelper;"
private const val PHOTO_TO_STICKER_RESPONSE = "Lcom/ss/android/ugc/aweme/comment/easteregg/model/PhotoToStickerResponse;"
private const val IM_STICKER_API = "Lcom/ss/android/ugc/aweme/im/sticker/api/IMStickerApi;"
private const val STICKER_ITEM = "Lcom/ss/android/ugc/aweme/im/common/model/StickerItem;"
private const val STICKER_UPLOAD_CONFIG_API = "Lcom/ss/android/ugc/aweme/subscription/pgc/jsbridge/upload/StickerUploadConfigApi;"
private const val STICKER_ACCOUNT_SERVICE = "Lcom/ss/android/ugc/aweme/IAccountService;"
private const val STICKER_OBJECT = "Ljava/lang/Object;"
private const val STICKER_STRING = "Ljava/lang/String;"
/** What the keyboard logs as it starts opening a panel, just before it mounts the sticker panel. */
internal const val PANEL_OPEN_LOG = "startPanelOpen at "
internal const val STICKER_API_V2 = "Lcom/ss/android/ugc/aweme/stickerstore/api/StickerApiV2;"
internal const val SAVE_API = "Lapp/morphe/extension/pinedrama/comment/StickerCreator\$SaveApi;"
private const val SAVE_STICKER_RESPONSE = "Lcom/ss/android/ugc/aweme/im/sticker/api/model/SaveStickerResp;"
private const val SIGNATURE = "Ldalvik/annotation/Signature;"
/** The StickerApiV2 call the save copies its annotations from: a POST with its fields in the query. */
internal const val FAVORITES_UPDATE = "im/sticker/favorites/update"

// im/sticker/save as TikTok 48.1.3 declares it in its StickerApiV2, the call PineDrama 47.x made to
// save a new sticker and 48.0.4 dropped: a POST with every field in the query, in this order, that
// answers with a SaveStickerResp (which 48.0.4 still has).
internal const val SAVE_PATH = "im/sticker/save"
internal val SAVE_FIELDS = listOf(
    "sticker_type", "uri", "width", "height", "texts", "source", "create_source", "dedup_key",
)
internal val SAVE_TYPES = listOf(
    "I", "Ljava/lang/String;", "I", "I", "Ljava/util/List;", "Ljava/lang/String;", "Ljava/lang/Integer;", "Ljava/lang/String;",
)
/** texts is a List<String>, which the request builder needs to read from the signature. */
private val SAVE_GENERIC_TYPES = SAVE_TYPES.map { if (it == "Ljava/util/List;") "Ljava/util/List<Ljava/lang/String;>;" else it }

private fun MethodReference.stickerDescriptor() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun FieldReference.stickerDescriptor() = "$definingClass->$name:$type"

private fun Method.stickerMethodCalls(): List<MethodReference> =
    implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference } ?: emptyList()

private val Instruction.methodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference

/**
 * The comment keyboard opening its sticker panel (WC on PineDrama 48.0.4). It asks for the sticker
 * store helper, mounts the panel into its slot, then shows the slot.
 */
internal object CommentStickerPanelFingerprint : Fingerprint(
    definingClass = COMMENT_KEYBOARD_PANELS,
    returnType = "V",
    strings = listOf(PANEL_OPEN_LOG),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == STICKER_STORE_HELPER
        } == true
    },
)

/**
 * The suspend fun asking im/upload_config for an ImageX token, the only caller of
 * StickerUploadConfigApi.getUploadConfig (04AH.LIZ on PineDrama 48.0.4).
 */
internal object StickerUploadConfigFingerprint : Fingerprint(
    returnType = STICKER_OBJECT,
    parameters = listOf("L"),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.stickerMethodCalls().any { it.definingClass == STICKER_UPLOAD_CONFIG_API && it.name == "getUploadConfig" }
    },
)

/**
 * The server parameter the comment image uploader hands ImageX (04AI.LIZ on PineDrama 48.0.4). A
 * sibling builds the same string from a cached account holder, so the store region read through
 * IAccountService is what tells them apart.
 */
internal object StickerServerParameterFingerprint : Fingerprint(
    returnType = STICKER_STRING,
    parameters = listOf(),
    strings = listOf("&StoreRegion="),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.stickerMethodCalls().any { it.definingClass == STICKER_ACCOUNT_SERVICE && it.name == "getStoreRegionUpperCase" }
    },
)

/**
 * The comment photo-to-sticker's finish (0W48.invokeSuspend on PineDrama 48.0.4): it takes the
 * sticker the server made from a comment's photo and adds it to Saved through the sticker store.
 * The add-to-Saved bridge comes out of it.
 */
internal object StickerAddToSavedFingerprint : Fingerprint(
    returnType = STICKER_OBJECT,
    parameters = listOf(STICKER_OBJECT),
    custom = { method, _ ->
        method.name == "invokeSuspend" &&
            method.implementation?.instructions?.any {
                val field = (it as? ReferenceInstruction)?.reference as? FieldReference
                field?.definingClass == PHOTO_TO_STICKER_RESPONSE && field.type == STICKER_ITEM
            } == true &&
            method.stickerMethodCalls().any { it.definingClass == IM_STICKER_API && it.name == "getImStickerStoreService" }
    },
)

private fun isServiceCreate(reference: MethodReference?) = reference != null && reference.returnType == STICKER_OBJECT &&
    reference.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Class;", STICKER_STRING)

/**
 * Where PineDrama builds its StickerApiV2 (a merged Kotlin lambda on 48.0.4): it asks the app's API
 * factory for that interface on the sticker calls' base path. The save is built the same way.
 */
internal object StickerApiFactoryFingerprint : Fingerprint(
    returnType = STICKER_OBJECT,
    custom = { method, _ ->
        method.implementation?.instructions?.let { code ->
            code.any { it.opcode == Opcode.CONST_CLASS && ((it as ReferenceInstruction).reference as TypeReference).type == STICKER_API_V2 } &&
                code.any { isServiceCreate(it.methodReference) }
        } == true
    },
)

/** One call PineDrama makes, with the invoke it makes it with. */
internal data class StickerCall(val invoke: String, val reference: MethodReference)

/**
 * What the save needs from PineDrama: the API factory's getter and its create call, the sticker
 * calls' base path, and the annotations its StickerApiV2 puts on favorites/update.
 */
internal class StickerSaveCalls(
    val factory: StickerCall,
    val basePath: FieldReference,
    val create: StickerCall,
    val post: Annotation,
    val query: Annotation,
    val continuation: String,
)

internal class StickerCreatorCalls(
    val uploadConfig: MethodReference,
    val serverParameter: MethodReference,
    val storeHolder: FieldReference,
    val storeApi: StickerCall,
    val storeService: StickerCall,
    val addToStore: StickerCall,
) {
    val continuation: String get() = uploadConfig.parameterTypes.single().toString()
}

private fun Opcode.stickerInvoke(): String? = when (this) {
    Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE -> "invoke-static"
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> "invoke-virtual"
    Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE -> "invoke-interface"
    else -> null
}

/** The one call in [method] that [wanted] takes, with its invoke. */
private fun stickerCall(method: Method, where: String, what: String, wanted: (MethodReference) -> Boolean): StickerCall {
    val found = method.implementation?.instructions?.mapNotNull { instruction ->
        val reference = instruction.methodReference
        val invoke = instruction.opcode.stickerInvoke()
        if (reference != null && invoke != null && wanted(reference)) StickerCall(invoke, reference) else null
    }?.distinct() ?: emptyList()
    if (found.size != 1) throw PatchException("Create stickers: ${found.size} $what calls in $where, expected 1")
    return found.single()
}

/** Reads every call the bridges need: the upload's two, and the add to Saved from the photo-to-sticker. */
internal fun stickerCreatorCalls(uploadConfig: Method, serverParameter: Method, addToSaved: Method): StickerCreatorCalls {
    val where = "the photo-to-sticker"
    val storeService = stickerCall(addToSaved, where, "sticker store") {
        it.definingClass == IM_STICKER_API && it.name == "getImStickerStoreService" && it.parameterTypes.isEmpty()
    }
    val storeApi = stickerCall(addToSaved, where, "IMStickerApi getter") {
        it.returnType == IM_STICKER_API && it.parameterTypes.isEmpty() && it.definingClass != IM_STICKER_API
    }
    val addToStore = stickerCall(addToSaved, where, "add to Saved") {
        it.definingClass == storeService.reference.returnType && it.returnType == "V" &&
            it.parameterTypes.map { type -> type.toString() } == listOf(STICKER_ITEM)
    }
    val holders = addToSaved.implementation!!.instructions.filter { it.opcode == Opcode.SGET_OBJECT }
        .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
        .filter { it.definingClass == IM_STICKER_API && it.type == storeApi.reference.definingClass }
        .distinct()
    if (holders.size != 1) throw PatchException("Create stickers: ${holders.size} IMStickerApi holders in $where, expected 1")
    for (call in listOf(storeApi, storeService, addToStore)) {
        if (call.invoke == "invoke-static") throw PatchException("Create stickers: ${call.reference.name} is called static")
    }
    if (uploadConfig.parameterTypes.size != 1) throw PatchException("Create stickers: the upload config takes ${uploadConfig.parameterTypes.size} arguments")
    return StickerCreatorCalls(uploadConfig, serverParameter, holders.single(), storeApi, storeService, addToStore)
}

private fun Annotation.stringValue() = elements.singleOrNull { it.name == "value" }?.let { (it.value as? StringEncodedValue)?.value }

/**
 * Reads the save's parts out of the StickerApiV2 factory and StickerApiV2 itself. [continuation] is
 * the one the upload config takes, which StickerCreator's own continuation implements.
 */
internal fun stickerSaveCalls(factory: Method, stickerApi: ClassDef, continuation: String): StickerSaveCalls {
    val where = "the StickerApiV2 factory"
    val create = stickerCall(factory, where, "service create") { isServiceCreate(it) }
    val getter = stickerCall(factory, where, "API factory") {
        it.parameterTypes.isEmpty() && it.returnType == create.reference.definingClass
    }
    if (getter.invoke != "invoke-static") throw PatchException("Create stickers: the API factory isn't a static call")
    if (create.invoke == "invoke-static") throw PatchException("Create stickers: the service create is called static")
    val paths = factory.implementation!!.instructions.filter { it.opcode == Opcode.SGET_OBJECT }
        .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
        .filter { it.type == STICKER_STRING }
        .distinct()
    if (paths.size != 1) throw PatchException("Create stickers: ${paths.size} base paths in $where, expected 1")

    if (stickerApi.methods.any { method -> method.annotations.any { it.stringValue() == SAVE_PATH } }) {
        throw PatchException("Create stickers: StickerApiV2 has its own $SAVE_PATH again")
    }
    val update = stickerApi.methods.singleOrNull { method -> method.annotations.any { it.stringValue() == FAVORITES_UPDATE } }
        ?: throw PatchException("Create stickers: StickerApiV2 has no $FAVORITES_UPDATE")
    val post = update.annotations.single { it.stringValue() == FAVORITES_UPDATE }
    val queries = update.parameters.dropLast(1).map { parameter ->
        parameter.annotations.singleOrNull { it.stringValue() != null }
            ?: throw PatchException("Create stickers: a $FAVORITES_UPDATE field has no query name")
    }
    if (queries.map { it.type }.distinct().size != 1) throw PatchException("Create stickers: $FAVORITES_UPDATE mixes field kinds")
    val updateContinuation = update.parameterTypes.last().toString()
    if (updateContinuation != continuation) {
        throw PatchException("Create stickers: $FAVORITES_UPDATE takes $updateContinuation, the upload $continuation")
    }
    return StickerSaveCalls(getter, paths.single(), create, post, queries.first(), continuation)
}

/** The save, declared the way StickerApiV2 declares its calls, for the API factory to build. */
internal fun stickerSaveMethod(save: StickerSaveCalls, accessFlags: Int): MutableMethod {
    fun named(annotation: Annotation, value: String) = ImmutableAnnotation(
        annotation.visibility, annotation.type,
        annotation.elements.map { if (it.name == "value") ImmutableAnnotationElement("value", ImmutableStringEncodedValue(value)) else it },
    )
    val parameters = SAVE_TYPES.mapIndexed { index, type ->
        ImmutableMethodParameter(type, setOf(named(save.query, SAVE_FIELDS[index])), null)
    } + ImmutableMethodParameter(save.continuation, null, null)
    val signature = "(${SAVE_GENERIC_TYPES.joinToString("")}${save.continuation.dropLast(1)}<-$SAVE_STICKER_RESPONSE>;)$STICKER_OBJECT"
    val annotations = setOf(
        named(save.post, SAVE_PATH),
        ImmutableAnnotation(
            AnnotationVisibility.SYSTEM, SIGNATURE,
            listOf(ImmutableAnnotationElement("value", ImmutableArrayEncodedValue(listOf(ImmutableStringEncodedValue(signature))))),
        ),
    )
    return MutableMethod(ImmutableMethod(SAVE_API, "save", parameters, STICKER_OBJECT, accessFlags, annotations, null, null))
}

/** Puts the annotated save in place of the plain one StickerCreator.SaveApi declares. */
internal fun MutableClass.swapSaveApi(save: StickerSaveCalls) {
    val stub = methods.singleOrNull { it.name == "save" } ?: throw PatchException("Create stickers: SaveApi has no save")
    val shape = stub.parameterTypes.map { it.toString() }
    if (shape != SAVE_TYPES + STICKER_OBJECT || stub.returnType != STICKER_OBJECT) {
        throw PatchException("Create stickers: SaveApi.save takes $shape")
    }
    methods.remove(stub)
    methods.add(stickerSaveMethod(save, stub.accessFlags))
}

private fun stickerBridge(name: String, parameters: List<String>, returnType: String, locals: Int, accessFlags: Int, smali: String) =
    MutableMethod(
        ImmutableMethod(
            STICKER_CREATOR, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returnType, accessFlags,
            null, null, ImmutableMethodImplementation(locals + parameters.size, emptyList(), null, null),
        ),
    ).apply { addInstructions(0, smali) }

/** The bridge bodies StickerCreator's stubs get, by name. Each passes its arguments straight on. */
internal fun stickerCreatorBridges(
    calls: StickerCreatorCalls,
    flagsFor: (String) -> Int = { AccessFlags.STATIC.value },
): List<MutableMethod> {
    val continuation = calls.continuation
    return listOf(
        stickerBridge(
            "uploadConfig", listOf(STICKER_OBJECT), STICKER_OBJECT, 1, flagsFor("uploadConfig"),
            """
                check-cast p0, $continuation
                invoke-static { p0 }, ${calls.uploadConfig.stickerDescriptor()}
                move-result-object v0
                return-object v0
            """,
        ),
        stickerBridge(
            "uploadServerParameter", listOf(), STICKER_STRING, 1, flagsFor("uploadServerParameter"),
            """
                invoke-static { }, ${calls.serverParameter.stickerDescriptor()}
                move-result-object v0
                return-object v0
            """,
        ),
        stickerBridge(
            "addToSaved", listOf(STICKER_OBJECT), "V", 1, flagsFor("addToSaved"),
            """
                sget-object v0, ${calls.storeHolder.stickerDescriptor()}
                ${calls.storeApi.invoke} { v0 }, ${calls.storeApi.reference.stickerDescriptor()}
                move-result-object v0
                ${calls.storeService.invoke} { v0 }, ${calls.storeService.reference.stickerDescriptor()}
                move-result-object v0
                check-cast p0, $STICKER_ITEM
                ${calls.addToStore.invoke} { v0, p0 }, ${calls.addToStore.reference.stickerDescriptor()}
                return-void
            """,
        ),
        stickerBridge(
            "continuationType", listOf(), "Ljava/lang/Class;", 1, flagsFor("continuationType"),
            """
                const-class v0, $continuation
                return-object v0
            """,
        ),
    )
}

/**
 * The save's bridges: whether the build can save (yes), the SaveApi from PineDrama's own API factory
 * on the sticker base path, and the save through it, every argument passed straight on.
 */
internal fun stickerSaveBridges(
    save: StickerSaveCalls,
    flagsFor: (String) -> Int = { AccessFlags.STATIC.value },
): List<MutableMethod> {
    val saveTypes = SAVE_TYPES + STICKER_OBJECT
    // The API in v0 with the nine arguments right after it, so one range call takes them all.
    val last = saveTypes.size
    return listOf(
        stickerBridge(
            "canSave", listOf(), "Z", 1, flagsFor("canSave"),
            """
                const/4 v0, 0x1
                return v0
            """,
        ),
        stickerBridge(
            "saveApi", listOf(), STICKER_OBJECT, 3, flagsFor("saveApi"),
            """
                ${save.factory.invoke} { }, ${save.factory.reference.stickerDescriptor()}
                move-result-object v0
                sget-object v1, ${save.basePath.stickerDescriptor()}
                const-class v2, $SAVE_API
                ${save.create.invoke} { v0, v2, v1 }, ${save.create.reference.stickerDescriptor()}
                move-result-object v0
                return-object v0
            """,
        ),
        stickerBridge(
            "saveSticker", saveTypes, STICKER_OBJECT, 1, flagsFor("saveSticker"),
            """
                invoke-static { }, $STICKER_CREATOR->saveApi()$STICKER_OBJECT
                move-result-object v0
                check-cast v0, $SAVE_API
                check-cast p${last - 1}, ${save.continuation}
                invoke-interface/range { v0 .. v$last }, $SAVE_API->save(${SAVE_TYPES.joinToString("")}${save.continuation})$STICKER_OBJECT
                move-result-object v0
                return-object v0
            """,
        ),
    )
}

/**
 * Puts the bridges [bridges] builds in place of StickerCreator's stubs. Each bridge keeps its stub's
 * flags: R8 makes the Java package-private stubs public, and the extension's callers were built
 * against that.
 */
internal fun MutableClass.swapStickerStubs(bridges: ((String) -> Int) -> List<MutableMethod>) {
    val stubs = bridges { AccessFlags.STATIC.value }.associate { shape ->
        val stub = methods.singleOrNull {
            it.name == shape.name && it.returnType == shape.returnType &&
                it.parameterTypes.map { type -> type.toString() } == shape.parameterTypes.map { type -> type.toString() }
        } ?: throw PatchException("Create stickers: StickerCreator has no ${shape.name} stub")
        if (!AccessFlags.STATIC.isSet(stub.accessFlags)) {
            throw PatchException("Create stickers: the ${shape.name} stub isn't static")
        }
        shape.name to stub
    }
    for (bridge in bridges { name -> stubs.getValue(name).accessFlags }) {
        methods.remove(stubs.getValue(bridge.name))
        methods.add(bridge)
    }
}

/** The upload, save and add-to-Saved bridges in place of their stubs. */
internal fun MutableClass.swapStickerStubs(calls: StickerCreatorCalls, save: StickerSaveCalls) =
    swapStickerStubs { flags -> stickerCreatorBridges(calls, flags) + stickerSaveBridges(save, flags) }

/** Whether [instruction] is the static call that sets a view's visibility: (I, View)V. */
private fun isVisibilityCall(instruction: Instruction): Boolean {
    val reference = instruction.methodReference ?: return false
    return instruction.opcode == Opcode.INVOKE_STATIC && reference.returnType == "V" &&
        reference.parameterTypes.map { it.toString() } == listOf("I", "Landroid/view/View;")
}

/** Whether [instruction] mounts an assem into a UI assem: (UIAssem, Function1)V. */
private fun isMountCall(instruction: Instruction): Boolean {
    val reference = instruction.methodReference ?: return false
    return reference.returnType == "V" && reference.parameterTypes.map { it.toString() } ==
        listOf("Lcom/bytedance/assem/arch/core/UIAssem;", "Lkotlin/jvm/functions/Function1;")
}

/**
 * Hands the sticker slot to StickerCreator right after the keyboard shows it: the first visibility
 * call after the panel open log and the sticker panel's mount. The keyboard's fallback with no
 * sticker panel shows the same slot, and StickerCreator finds no Saved page in it.
 */
internal fun MutableMethod.addStickerPanelHook() {
    val code = implementation?.instructions?.toList()
        ?: throw PatchException("Create stickers: the sticker panel opener has no code")
    val opened = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == PANEL_OPEN_LOG }
    if (opened < 0) throw PatchException("Create stickers: the sticker panel opener doesn't log its open")
    val mounted = (opened until code.size).firstOrNull { isMountCall(code[it]) }
        ?: throw PatchException("Create stickers: the sticker panel opener mounts no panel")
    val shown = (mounted until code.size).firstOrNull { isVisibilityCall(code[it]) }
        ?: throw PatchException("Create stickers: the sticker panel opener never shows the slot")
    val slot = (code[shown] as FiveRegisterInstruction).registerD
    addInstructions(
        shown + 1,
        "invoke-static/range { v$slot .. v$slot }, $STICKER_CREATOR->onStickerPanel(Landroid/view/View;)V",
    )
}

@Suppress("unused")
val createStickersPatch = bytecodePatch(
    name = "Create stickers",
    description = "Adds a Create button to the Saved page of the comment sticker panel. Pick a photo and " +
        "it turns into one of your saved stickers. Make sticker in a video's share sheet does the same " +
        "with its cover. PineDrama 48.0.4 dropped its own sticker save, so this calls a save the app " +
        "itself no longer makes. Needs a PineDrama from Google " +
        "Play, since the APKMirror bundle comes without the sticker panel. " +
        "Works as soon as you patch it in, with no switch. TikTok, which makes " +
        "PineDrama, can see this one.",
    default = true,
) {
    category("Comments")
    // The native Report carrier, for the share sheet's Make sticker (#88).
    dependsOn(sharedExtensionPatch, ownedShareActionsPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // The keyboard, the uploader, the add to Saved and the API factory are all in the base
        // APK, so each anchor is hard. The sticker panel itself comes from a feature module, which
        // StickerCreator looks for at run time.
        val calls = stickerCreatorCalls(
            StickerUploadConfigFingerprint.originalMethod,
            StickerServerParameterFingerprint.originalMethod,
            StickerAddToSavedFingerprint.originalMethod,
        )
        val save = stickerSaveCalls(StickerApiFactoryFingerprint.originalMethod, classDefBy(STICKER_API_V2), calls.continuation)
        mutableClassDefBy(SAVE_API).swapSaveApi(save)
        mutableClassDefBy(STICKER_CREATOR).swapStickerStubs(calls, save)
        CommentStickerPanelFingerprint.method.addStickerPanelHook()
        addOwnedShareAction(SHARE_MAKE_STICKER)
        registerForBuildDetails("enableStickerCreator")
    }
}
