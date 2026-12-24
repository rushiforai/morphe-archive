/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.crimera.patches.instagram.misc.directMessage.chatSwipe

import app.crimera.patches.instagram.entity.decoder.MEDIA_CLASS_NAME
import app.crimera.patches.instagram.misc.reels.origin.mediaIdGetter
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.Constants.USER_SESSION_CLASS
import app.crimera.patches.instagram.utils.bytecode.classesAccessing
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.readOnly
import app.crimera.patches.instagram.utils.bytecode.stringLoadedAt
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import java.util.logging.Logger

internal val chatSwipeLog: Logger = Logger.getLogger("app.crimera.patches.instagram.directMessage.chatSwipe")

internal const val CHAT_SWIPE_PKG = "$PATCHES_DESCRIPTOR/dm"
internal const val MEDIA_WALK = "$CHAT_SWIPE_PKG/ChatMediaWalk;"
internal const val VIEWER_CHAT = "$CHAT_SWIPE_PKG/ViewerChat;"
internal const val CHAT_REELS = "$CHAT_SWIPE_PKG/ChatReels;"
internal const val CHAT_REELS_EXIT = "$CHAT_SWIPE_PKG/ChatReelsExit;"
internal const val CHAT_REELS_NOTICE = "$CHAT_SWIPE_PKG/ChatReelsNotice;"

internal val MEDIA: String
    get() = MEDIA_CLASS_NAME
internal const val PRODUCT_TYPE = "Lcom/instagram/model/mediatype/ProductType;"
internal const val VIEW_PAGER = "Landroidx/viewpager2/widget/ViewPager2;"
internal const val SET_USER_INPUT = "setUserInputEnabled"
internal const val VIEWER_CONFIG = "Lcom/instagram/clips/intf/ClipsViewerConfig;"
internal const val VIEWER_SOURCE = "Lcom/instagram/clips/intf/ClipsViewerSource;"
internal const val DIRECT_DATA = "Lcom/instagram/clips/intf/ClipsViewerDirectData;"
internal const val USER_SESSION = USER_SESSION_CLASS
internal const val USER_ID = "$USER_SESSION->userId:Ljava/lang/String;"
internal const val THREAD_KEY = "Lcom/instagram/model/direct/DirectThreadKey;"
internal const val MESSAGE_ID = "Lcom/instagram/model/direct/messageid/MessageIdentifier;"
internal const val PAGER_VIEW_LOOKUP = "ClipsViewPagerImpl_getViewAtIndex"

internal val REELS_SINGLE_INSERT_TRACES = listOf(
    "ClipsStandaloneAdapterDataSource:insertItem",
    "ClipsStandaloneAdapterDataSource:insertItemGranular",
)

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val ENUM = "Ljava/lang/Enum;"
private const val ANDROID_VIEW = "Landroid/view/View;"

private const val VISUAL_MEDIA_KEY = "visual_media"
private const val MEDIA_ITEM_KEY = "message_item_dict"
private const val SENT_BY_VIEWER = "is_sent_by_viewer"
private val MESSAGE_KEYS = listOf(VISUAL_MEDIA_KEY, MEDIA_ITEM_KEY, SENT_BY_VIEWER, "raven_media")

private const val KEY_ID = "item_id"
private const val KEY_TIME = "timestamp"
private const val KEY_SENDER = "user_id"
private const val KEY_SENT = "is_sent_by_viewer"
private const val KEY_TEXT = "text"
private const val KEY_KIND = "item_type"
private const val KEY_SHARED = "original_media_igid"

internal fun Method.code(): List<Instruction> = readOnly().implementation?.instructions?.toList().orEmpty()

internal fun Instruction.reference() = (this as? ReferenceInstruction)?.reference

internal fun Instruction.call(): MethodReference? = reference() as? MethodReference

internal fun Instruction.field(): FieldReference? = reference() as? FieldReference

internal fun Instruction.arguments(): List<Int> = when (this) {
    is RegisterRangeInstruction -> List(registerCount) { startRegister + it }
    is Instruction35c -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

internal fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val destination = (this as? OneRegisterInstruction)?.registerA ?: return false
    return destination == register || (opcode.setsWideRegister() && destination + 1 == register)
}

internal fun Method.isStaticStub(name: String, parameters: List<String>, returns: String): Boolean =
    this.name == name && AccessFlags.STATIC.isSet(accessFlags) && returnType == returns &&
        parameterTypes.map(Any::toString) == parameters

internal fun replaced(stub: Method, registers: Int, body: String? = null): MutableMethod =
    ImmutableMethod(
        stub.definingClass,
        stub.name,
        stub.parameters,
        stub.returnType,
        stub.accessFlags,
        stub.annotations,
        stub.hiddenApiRestrictions,
        ImmutableMethodImplementation(registers, emptyList(), null, null),
    ).toMutable().apply {
        if (body != null) addInstructionsWithLabels(0, body.trimIndent())
    }

internal fun BytecodePatchContext.fillStub(
    extension: String,
    name: String,
    returns: String,
    registers: Int,
    body: String,
    parameters: List<String> = listOf(OBJECT),
) {
    val methods = mutableClassDefBy(extension).methods
    val stub = methods.singleOrNull { it.isStaticStub(name, parameters, returns) }
        ?: throw PatchException("Missing static stub $extension->$name($parameters)$returns")
    methods.remove(stub)
    methods.add(replaced(stub, registers, body))
}

private const val REEL_ORIGIN_MEDIA = "Lapp/morphe/extension/instagram/patches/reels/ReelOriginMedia;"

internal fun BytecodePatchContext.mediaIdRead(register: String): String {
    val getter = mediaIdGetter()
    return if (getter != null) {
        "invoke-virtual { $register }, $MEDIA->${getter.name}()Ljava/lang/String;"
    } else {
        // IG 458+ dispatches model fields through Media's modelValue(I) accessor, which ReelOriginMedia reads via Entity.
        "invoke-static { $register }, $REEL_ORIGIN_MEDIA->mediaId(Ljava/lang/Object;)Ljava/lang/String;"
    }
}

internal class MessageFields(
    val owner: String,
    val id: FieldReference,
    val time: FieldReference,
    val sender: FieldReference,
    val sent: FieldReference,
    val text: FieldReference,
    val kind: FieldReference?,
    val shared: FieldReference? = null,
)

private val BASE_MESSAGE_KEYS = listOf(VISUAL_MEDIA_KEY, MEDIA_ITEM_KEY, "raven_media")

private fun Method.isFieldReaderShape(): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
        parameterTypes.size == 3 && parameterTypes.all { it.startsWith("L") } &&
        parameterTypes[2].toString() == STRING

private fun Method.isMessageParserShape(): Boolean =
    (returnType == OBJECT && parameterTypes.size == 1) || isFieldReaderShape()

internal fun BytecodePatchContext.findMessageParser(patch: String): MutableMethod {
    val combined = classesLoadingString(MEDIA_ITEM_KEY).flatMap { classDef ->
        classDef.methods.filter { method -> method.isMessageParserShape() && MESSAGE_KEYS.all { loadsString(method, it) } }
    }
    val native = if (combined.isNotEmpty()) {
        combined.singleOrNull() ?: throw PatchException(
            "$patch: expected one direct message parser, found ${combined.joinToString { "${it.definingClass}->${it.name}" }}",
        )
    } else {
        // IG 458+ splits direct message base fields (item_id, is_sent_by_viewer, etc.) into a shared 3-arg static helper.
        val roots = classesLoadingString(MEDIA_ITEM_KEY).flatMap { classDef ->
            classDef.methods.filter { method -> method.isMessageParserShape() && BASE_MESSAGE_KEYS.all { loadsString(method, it) } }
        }
        val delegated = roots.flatMap { root ->
            root.code().mapNotNull { step ->
                if (step.opcode != Opcode.INVOKE_STATIC && step.opcode != Opcode.INVOKE_STATIC_RANGE) return@mapNotNull null
                val call = (step as ReferenceInstruction).reference as MethodReference
                classDefByOrNull(call.definingClass)?.methods?.singleOrNull { m ->
                    m.name == call.name && m.returnType == call.returnType &&
                        m.parameterTypes.map(Any::toString) == call.parameterTypes.map(Any::toString) &&
                        m.isFieldReaderShape() && loadsString(m, SENT_BY_VIEWER) && loadsString(m, KEY_ID)
                }
            }
        }.distinctBy { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
        delegated.singleOrNull() ?: throw PatchException(
            "$patch: expected exactly one direct message parser, found " +
                if (delegated.isEmpty()) "none" else delegated.joinToString { "${it.definingClass}->${it.name}" },
        )
    }
    return mutableClassDefBy(native.definingClass).methods.single {
        it.name == native.name && it.parameterTypes == native.parameterTypes && it.returnType == native.returnType
    }
}

internal fun BytecodePatchContext.findMessageFields(patch: String): MessageFields {
    fun refuse(why: String): Nothing = throw PatchException("$patch: $why")

    val parse = findMessageParser(patch)
    val code = parse.implementation?.instructions?.toList() ?: refuse("the message parser has no code")
    val address = IntArray(code.size + 1)
    code.forEachIndexed { index, instruction -> address[index + 1] = address[index] + instruction.codeUnits }
    fun keyAt(key: String): Int = code.indices.filter { stringLoadedAt(code, it) == key }.singleOrNull()
        ?: refuse("the message parser doesn't load \"$key\" once")
    fun field(at: Int) = (code[at] as ReferenceInstruction).reference as FieldReference
    fun storeFrom(from: Int, store: Opcode, key: String): FieldReference {
        val end = minOf(code.size, from + 12)
        for (at in from until end) {
            if (code[at].opcode == store) return field(at)
            if (code[at].opcode == Opcode.GOTO || code[at].opcode == Opcode.GOTO_16 || code[at].opcode == Opcode.GOTO_32) break
        }
        refuse("the message parser has no store for \"$key\"")
    }
    fun storeFor(key: String, store: Opcode): FieldReference {
        val at = keyAt(key)
        val branch = (at + 1 until minOf(code.size, at + 8)).firstOrNull {
            code[it].opcode == Opcode.IF_NEZ || code[it].opcode == Opcode.IF_EQZ
        } ?: refuse("the message parser's \"$key\" test isn't followed by a branch")
        if (code[branch].opcode == Opcode.IF_EQZ) return storeFrom(branch + 1, store, key)
        val target = address.indexOf(address[branch] + (code[branch] as OffsetInstruction).codeOffset)
        if (target < 0) refuse("the message parser's \"$key\" branch lands between instructions")
        return storeFrom(target, store, key)
    }

    val id = storeFor(KEY_ID, Opcode.IPUT_OBJECT)
    val time = storeFor(KEY_TIME, Opcode.IPUT_OBJECT)
    val sender = storeFor(KEY_SENDER, Opcode.IPUT_OBJECT)
    val sent = storeFor(KEY_SENT, Opcode.IPUT_BOOLEAN)
    val text = storeFor(KEY_TEXT, Opcode.IPUT_OBJECT)
    val kind = storeFor(KEY_KIND, Opcode.IPUT_OBJECT)
    val shared = if (code.indices.count { stringLoadedAt(code, it) == KEY_SHARED } == 1) {
        storeFor(KEY_SHARED, Opcode.IPUT_OBJECT)
    } else {
        null
    }

    for ((key, field) in listOf(KEY_ID to id, KEY_TIME to time, KEY_SENDER to sender, KEY_TEXT to text)) {
        if (field.type != STRING) refuse("the message's $key isn't text")
    }
    if (sent.type != "Z") refuse("the message's $KEY_SENT isn't a flag")
    val owner = id.definingClass
    for (field in listOf(time, sender, sent, text, kind)) {
        if (field.definingClass != owner) refuse("the message keeps ${field.name} in ${field.definingClass}, not in $owner")
    }
    val ownerClass = classDefByOrNull(owner) ?: refuse("$owner isn't in this build")
    if (!AccessFlags.PUBLIC.isSet(ownerClass.accessFlags)) refuse("$owner isn't public")
    for (field in listOfNotNull(id, time, sender, sent, text, kind)) {
        val declared = ownerClass.fields.firstOrNull { it.name == field.name && it.type == field.type }
            ?: refuse("$owner doesn't declare ${field.name}")
        if (!AccessFlags.PUBLIC.isSet(declared.accessFlags) || AccessFlags.STATIC.isSet(declared.accessFlags)) {
            refuse("${field.name} isn't a public instance field, so the extension can't reach it")
        }
    }
    val kindClass = classDefByOrNull(kind.type)
    val kindField = kind.takeIf { kindClass != null && kindClass.superclass == ENUM && AccessFlags.PUBLIC.isSet(kindClass.accessFlags) }
    val sharedField = shared?.takeIf { field ->
        field.type == STRING && field.definingClass == owner && ownerClass.fields.any {
            it.name == field.name && it.type == field.type &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
    }
    return MessageFields(owner, id, time, sender, sent, text, kindField, sharedField)
}

internal class ReelsPager(val owner: String, val field: String)

internal fun BytecodePatchContext.reelsPager(refuse: (String) -> Nothing): ReelsPager {
    val lookups = classesLoadingString(PAGER_VIEW_LOOKUP).sortedBy { it.type }.flatMap { it.methods }
        .filter { loadsString(it, PAGER_VIEW_LOOKUP) }
    val lookup = lookups.singleOrNull() ?: refuse("expected one method loading \"$PAGER_VIEW_LOOKUP\", found ${lookups.size}")
    val owner = lookup.definingClass
    val pagerClass = classDefBy(owner)
    val fields = pagerClass.fields.filter { it.type == VIEW_PAGER && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val field = fields.singleOrNull()?.let { "$owner->${it.name}:$VIEW_PAGER" }
        ?: refuse("expected $owner to hold one $VIEW_PAGER field, found ${fields.size}")
    val switches = pagerClass.methods.filter { method ->
        val code = method.code()
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parameterTypes.map(CharSequence::toString) == listOf(owner) &&
            code.any { it.opcode == Opcode.IGET_OBJECT && it.field()?.toString() == field } &&
            code.any { it.call()?.let { called -> called.definingClass == VIEW_PAGER && called.name == SET_USER_INPUT } == true }
    }
    if (switches.size != 1) {
        refuse("expected one static method of $owner taking it that reads $field and calls $VIEW_PAGER->$SET_USER_INPUT, found ${switches.size}")
    }
    return ReelsPager(owner, field)
}

internal fun BytecodePatchContext.reelsPagerSetup(pager: ReelsPager, refuse: (String) -> Nothing): Method {
    val name = pager.field.substringAfter("->").substringBefore(":")
    val setups = classesAccessing(pager.owner, name, Opcode.IPUT_OBJECT).flatMap { it.methods }.filter { method ->
        ANDROID_VIEW in method.parameterTypes.map(CharSequence::toString) &&
            method.code().any { it.opcode == Opcode.IPUT_OBJECT && it.field()?.toString() == pager.field }
    }
    return setups.singleOrNull()
        ?: refuse("expected one method handed a $ANDROID_VIEW to store ${pager.field}, found ${setups.size}")
}
