/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Original PR by jizzy002: https://github.com/SysAdminDoc/HushGram/pull/1040
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.directMessage.saveDmMedia

import app.crimera.patches.instagram.entity.decoder.MEDIA_CLASS_NAME
import app.crimera.patches.instagram.entity.decoder.decoderEntity
import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.readOnly
import app.crimera.patches.instagram.utils.bytecode.stringLoadedAt
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal const val DM_MEDIA_PATCH = "Save chat photos and videos"
private const val DM_MEDIA_SAVE = "$PATCHES_DESCRIPTOR/download/DmMediaSave;"
internal const val OFFER_DM_MEDIA = "$DM_MEDIA_SAVE->offer(ILjava/lang/Object;)Z"

private const val PLAIN_MEDIA_KEY = "media"
private const val VISUAL_MEDIA_KEY = "visual_media"
private const val MEDIA_ITEM_KEY = "message_item_dict"
private const val RAVEN_MEDIA_KEY = "raven_media"
private const val VIEW_MODE = "view_mode"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"

private val VISUAL_MEDIA_KEYS = listOf(
    VIEW_MODE,
    "seen_count",
    "url_expire_at_secs",
    "seen_user_ids",
)
private val MESSAGE_KEYS = listOf(VISUAL_MEDIA_KEY, MEDIA_ITEM_KEY, PLAIN_MEDIA_KEY, RAVEN_MEDIA_KEY)

private object VisualMediaParseFingerprint : Fingerprint(
    returnType = OBJECT,
    strings = VISUAL_MEDIA_KEYS,
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

@Suppress("unused")
val saveDmMediaPatch = bytecodePatch(
    name = DM_MEDIA_PATCH,
    description = "Adds Save to the long-press menu on plain photos and videos sent in direct messages (view-once and replayable media stay excluded).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(settingsPatch, decoderEntity)

    execute {
        val found = findDmMediaReads()
        val offer = findSaveOffer(found.messageClass, found.saveFlag)
        applyDirectSaveOffer(offer)
        applyDmMediaReads(found)
        enableSettings("dmMediaSave")
    }
}

internal class DmMediaReads(
    val messageClass: String,
    val saveFlag: FieldReference,
    val plainMedia: FieldReference,
    val visual: FieldReference,
    val item: FieldReference,
)

private fun refuse(why: String): Nothing = throw PatchException("$DM_MEDIA_PATCH: $why")

private fun BytecodePatchContext.findDmMediaReads(): DmMediaReads {
    verifyStubs()
    val (messageClass, saveFlag) = findSaveFlag()
    val visualMediaClass = findVisualMediaClass()
    val parse = findMessageParser()
    val code = parse.readOnly().implementation?.instructions?.toList() ?: refuse("message parser has no body")

    fun keyAt(key: String): Int = code.indices.filter { stringLoadedAt(code, it) == key }.singleOrNull()
        ?: refuse("message parser doesn't load \"$key\" once")
    fun storeAfter(key: String): Int = (keyAt(key) + 1 until code.size).firstOrNull { code[it].opcode == Opcode.IPUT_OBJECT }
        ?: refuse("message parser has no object store after \"$key\"")
    fun field(at: Int) = (code[at] as ReferenceInstruction).reference as FieldReference

    val plainMedia = field(storeAfter(PLAIN_MEDIA_KEY))
    val visual = field(storeAfter(VISUAL_MEDIA_KEY))
    val item = field(storeAfter(MEDIA_ITEM_KEY))

    val mediaType = MEDIA_CLASS_NAME
    if (plainMedia.type != mediaType) refuse("message's $PLAIN_MEDIA_KEY isn't $mediaType")
    if (visual.type != visualMediaClass) refuse("message's $VISUAL_MEDIA_KEY isn't $visualMediaClass")
    if (item.type != visualMediaClass) refuse("message's $MEDIA_ITEM_KEY isn't $visualMediaClass")
    if (visual == item) refuse("$VISUAL_MEDIA_KEY and $MEDIA_ITEM_KEY go into one field")

    val messageAncestors = generateSequence(messageClass) { classDefByOrNull(it)?.superclass }.toList()
    for (owner in listOf(plainMedia.definingClass, visual.definingClass, item.definingClass)) {
        if (owner !in messageAncestors) refuse("a message field is in $owner, outside $messageClass hierarchy")
    }

    return DmMediaReads(messageClass, saveFlag, plainMedia, visual, item)
}

private fun BytecodePatchContext.findVisualMediaClass(): String {
    val matches = VisualMediaParseFingerprint.matchAllOrNull().orEmpty()
    val parse = matches.singleOrNull()?.originalMethod
        ?: refuse("expected one photo/video visual media parser, found ${matches.size}")
    val code = parse.readOnly().implementation?.instructions?.toList() ?: refuse("visual media parser has no body")
    val key = code.indices.filter {
        val insn = code[it]
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as ReferenceInstruction).reference as StringReference).string == VIEW_MODE
    }.singleOrNull() ?: refuse("visual media parser doesn't load \"$VIEW_MODE\" once")
    val store = (key + 1 until code.size).firstOrNull { code[it].opcode == Opcode.IPUT_OBJECT }
        ?: refuse("visual media parser stores no view mode")
    val field = (code[store] as ReferenceInstruction).reference as FieldReference
    if (field.type != STRING) refuse("visual media parser's view mode isn't text")
    val built = code.firstOrNull { it.opcode == Opcode.NEW_INSTANCE }
        ?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
    if (field.definingClass != built) refuse("visual media view mode is stored on ${field.definingClass}, not $built")
    return field.definingClass
}

private fun BytecodePatchContext.findMessageParser(): Method {
    val parsers = classesLoadingString(MEDIA_ITEM_KEY).flatMap { classDef ->
        classDef.methods.filter { method -> method.isMessageParserShape() && MESSAGE_KEYS.all { loadsString(method, it) } }
    }
    return parsers.singleOrNull() ?: refuse(
        "expected one direct message parser, found " +
            if (parsers.isEmpty()) "none" else parsers.joinToString { "${it.definingClass}->${it.name}" },
    )
}

private fun Method.isMessageParserShape(): Boolean {
    val isBuilder = returnType == OBJECT && parameterTypes.size == 1
    val isFieldReader = AccessFlags.STATIC.isSet(accessFlags) &&
        returnType == "V" &&
        parameterTypes.size == 3 &&
        parameterTypes.all { it.startsWith("L") } &&
        parameterTypes[2].toString() == STRING
    return isBuilder || isFieldReader
}

private fun BytecodePatchContext.applyDmMediaReads(found: DmMediaReads) {
    replaceStub(
        "hasPlainMedia",
        listOf(OBJECT),
        "Z",
        2,
        """
            const/4 v0, 0x0
            if-eqz p0, :none
            instance-of v1, p0, ${found.messageClass}
            if-eqz v1, :none
            check-cast p0, ${found.messageClass}
            iget-object v1, p0, ${found.plainMedia}
            if-eqz v1, :none
            const/4 v0, 0x1
            :none
            return v0
        """,
    )
    replaceStub(
        "visualMedia",
        listOf(OBJECT),
        OBJECT,
        2,
        """
            const/4 v0, 0x0
            if-eqz p0, :none
            instance-of v1, p0, ${found.messageClass}
            if-eqz v1, :none
            check-cast p0, ${found.messageClass}
            iget-object v1, p0, ${found.visual}
            if-eqz v1, :try_item
            return-object v1
            :try_item
            iget-object v0, p0, ${found.item}
            :none
            return-object v0
        """,
    )
}

private fun BytecodePatchContext.verifyStubs() {
    val extension = classDefByOrNull(DM_MEDIA_SAVE) ?: refuse("extension lacks $DM_MEDIA_SAVE")
    if (extension.methods.none {
            "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == OFFER_DM_MEDIA &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                AccessFlags.STATIC.isSet(it.accessFlags)
        }
    ) {
        refuse("extension lacks public static $OFFER_DM_MEDIA")
    }
    for ((name, returns) in listOf("hasPlainMedia" to "Z", "visualMedia" to OBJECT)) {
        extension.methods.singleOrNull {
            it.name == name &&
                it.parameterTypes.map(Any::toString) == listOf(OBJECT) &&
                it.returnType == returns &&
                AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: refuse("$DM_MEDIA_SAVE lacks static $returns $name(Object)")
    }
}

private fun BytecodePatchContext.replaceStub(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    body: String,
) {
    val owner = mutableClassDefBy(DM_MEDIA_SAVE)
    val stub = owner.methods.single {
        it.name == name && it.parameterTypes.map(Any::toString) == parameters && it.returnType == returnType
    }
    val replacement = ImmutableMethod(
        stub.definingClass,
        stub.name,
        stub.parameters,
        stub.returnType,
        stub.accessFlags,
        stub.annotations,
        stub.hiddenApiRestrictions,
        ImmutableMethodImplementation(registers + 1, emptyList(), null, null),
    ).toMutable().apply {
        addInstructions(0, body.trimIndent())
    }
    owner.methods.remove(stub)
    owner.methods.add(replacement)
}
