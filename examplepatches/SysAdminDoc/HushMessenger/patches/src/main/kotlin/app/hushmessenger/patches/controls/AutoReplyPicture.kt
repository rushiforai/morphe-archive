package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

/** Builds the photo message for a chat with Messenger's media factory. The extension's stub returns null. */
internal const val AUTO_REPLY_PICTURE_MESSAGES = "$SETTINGS->autoReplyPictureMessages(Landroid/content/Context;Ljava/lang/String;Landroid/net/Uri;)Ljava/lang/Object;"
/** Sends one built message the way the notification Reply action does. The extension's stub returns null. */
internal const val AUTO_REPLY_SEND_MESSAGE = "$SETTINGS->autoReplySendMessage(Ljava/lang/Object;)Ljava/lang/Object;"
/** Whether the two above were filled in. The extension's stub returns false. */
internal const val AUTO_REPLY_PICTURES = "$SETTINGS->autoReplyPictures()Z"
/** The notification Reply action's service, whose send the picture goes through. */
internal const val AUTO_REPLY_SERVICE = "Lcom/facebook/messaging/notify/service/MessengerDirectReplyService;"
internal const val AUTO_REPLY_MEDIA = "Lcom/facebook/ui/media/attachments/model/MediaResource;"
internal const val AUTO_REPLY_FACTORY = "Lcom/facebook/messaging/media/send/MediaMessageFactory;"
internal const val AUTO_REPLY_CAPABILITIES = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;"
internal const val AUTO_REPLY_EMPTY_MAPS = "Lcom/google/common/collect/RegularImmutableMap;"
/** The name Messenger's media type enum gives a photo. */
internal const val AUTO_REPLY_PHOTO = "PHOTO"
private const val PICTURE_MAP = "Lcom/google/common/collect/ImmutableMap;"
private const val PICTURE_INTENT = "Landroid/content/Intent;"
private const val PICTURE_URI = "Landroid/net/Uri;"
private const val PICTURE_CONTEXT = "Landroid/content/Context;"
private const val PICTURE_STRING = "Ljava/lang/String;"
private const val PICTURE_ENUM = "Ljava/lang/Enum;"

/**
 * How this build sends a photo to a chat from outside the chat screen, each value read from the build at discovery.
 * [session] is the static account getter and [sender], [send], [sendKind], [trigger] with [triggerName] and [flag] the
 * notification Reply action's send. [parse] turns a thread key string back into the chat. [builder] fills a media
 * resource through its [builderUri], [builderType] and [builderThread] fields, with [photo] as the type. [factory] is
 * Messenger's media message factory and [emptyMap] its empty map. The factory is static and takes its own instance up
 * to 588; [factoryStatic] is false for 590's instance method, which also drops the app attribution and the second
 * String. [sendOptions] is null up to 590, where the send is the sender's own method. 591's send is a static that takes
 * the sender second and the trigger's options, which [sendOptions] reads from the trigger, before the flag.
 */
internal data class AutoReplyPictureRecipe(
    val session: String,
    val sender: String,
    val send: String,
    val sendKind: String,
    val trigger: String,
    val triggerName: String,
    val flag: Int,
    val parse: String,
    val builder: String,
    val builderUri: String,
    val builderType: String,
    val builderThread: String,
    val photo: String,
    val factory: String,
    val emptyMap: String,
    val factoryStatic: Boolean = true,
    val sendOptions: String? = null,
)

internal var autoReplyPictureRecipe: AutoReplyPictureRecipe? = null

private fun Instruction.pictureRef() = (this as? ReferenceInstruction)?.reference
private fun Method.pictureCode() = implementation?.instructions?.toList().orEmpty()
private fun Instruction.pictureArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}
private fun MethodReference.pictureParams() = parameterTypes.map { it.toString() }
private fun FieldReference.pictureId() = "$definingClass->$name:$type"
private val PICTURE_STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val PICTURE_VIRTUAL_CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
private val PICTURE_STRINGS = setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)
private val PICTURE_MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
private val PICTURE_FIELD_WRITES = setOf(Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_BYTE,
    Opcode.IPUT_CHAR, Opcode.IPUT_SHORT)

/** The one instruction that sets [register] wherever the code reaches [at], or null when that's a parameter or more than one. */
private fun ReadFlow.pictureSource(at: Int, register: Int): Int? = definitionsAt(at, register).singleOrNull()?.takeIf { it >= 0 }

/**
 * Reads the recipe from the notification Reply action's send, Messenger's media factory and the media resource, or null
 * when any of them moved. Every class, method and field the generated code names is public, since it runs from the
 * extension's package.
 */
internal fun resolveAutoReplyPictureRecipe(
    classes: Iterable<ClassDef>,
    tables: Map<String, Map<Int, String>> = activeStringTables,
): AutoReplyPictureRecipe? = try {
    resolvePictureRecipe(classes.classesByType(), tables)
} catch (_: PatchException) {
    // ReadFlow refuses a branch that lands between instructions.
    null
}

private fun pictureMethod(byType: Map<String, ClassDef>, id: String): Method? =
    byType[id.substringBefore("->")]?.methods?.singleOrNull { it.hookId() == id }

/** The media resource's builder, the fields a photo needs set on it, and the photo constant. */
private data class PictureMedia(val builder: String, val uri: FieldReference, val type: FieldReference, val thread: String, val photo: String)

private fun resolvePictureMedia(byType: Map<String, ClassDef>): PictureMedia? {
    // The media resource checks the values a resource can't go without: its file, its media type and, on the 273 family,
    // a second enum. The builder's own constructor fills in everything checked but the media type, so that's the one
    // checked enum it leaves unset.
    val media = byType[AUTO_REPLY_MEDIA] ?: return null
    val shaped = media.methods.filter { it.name == "<init>" && it.parameterTypes.size == 1 }.mapNotNull { ctor ->
        val builderType = ctor.parameterTypes[0].toString()
        val defaults = pictureMethod(byType, "$builderType-><init>()V")?.let { init ->
            val self = init.parameterRegister(0)
            init.pictureCode().mapNotNull { insn ->
                val field = insn.pictureRef() as? FieldReference
                field?.takeIf { insn.opcode in PICTURE_FIELD_WRITES && (insn as TwoRegisterInstruction).registerB == self && it.definingClass == builderType }
                    ?.pictureId()
            }.toSet()
        } ?: return@mapNotNull null
        val code = ctor.pictureCode()
        val param = ctor.parameterRegister(1)
        val required = code.indices.mapNotNull { i ->
            val read = code[i] as? TwoRegisterInstruction ?: return@mapNotNull null
            val field = code[i].pictureRef() as? FieldReference ?: return@mapNotNull null
            if (code[i].opcode != Opcode.IGET_OBJECT || read.registerB != param || field.definingClass != builderType) return@mapNotNull null
            val check = (i + 1 until code.size).firstOrNull { code[it].opcode !in PICTURE_STRINGS } ?: return@mapNotNull null
            field.takeIf { code[check].opcode == Opcode.IF_EQZ && (code[check] as OneRegisterInstruction).registerA == read.registerA }
        }
        val uri = required.singleOrNull { it.type == PICTURE_URI }
        val kind = required.filter { it.type != PICTURE_URI && it.pictureId() !in defaults }.singleOrNull()
            ?.takeIf { byType[it.type]?.superclass == PICTURE_ENUM }
        if (uri != null && kind != null) Triple(builderType, uri, kind) else null
    }
    val (builder, uriField, typeField) = shaped.singleOrNull() ?: return null
    val threadField = byType[builder]?.fields?.singleOrNull { it.type == THREAD_KEY_TYPE && !AccessFlags.STATIC.isSet(it.accessFlags) }
        ?.let { "$builder->${it.name}:${it.type}" } ?: return null
    // The photo constant is the enum entry its initializer names PHOTO.
    val mediaType = typeField.type
    val photo = pictureMethod(byType, "$mediaType-><clinit>()V")?.pictureCode()?.let { c ->
        c.indices.filter { (c[it].pictureRef() as? StringReference)?.string == AUTO_REPLY_PHOTO && c[it].opcode in PICTURE_STRINGS }.mapNotNull { k ->
            val name = (c[k] as OneRegisterInstruction).registerA
            val init = (k + 1 until c.size).firstOrNull { j ->
                val ref = c[j].pictureRef() as? MethodReference
                c[j].opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == mediaType && ref.name == "<init>" && c[j].pictureArgs().getOrNull(1) == name
            } ?: return@mapNotNull null
            if ((k + 1 until init).any { j -> c[j].writesRegister(name) }) return@mapNotNull null
            val store = (init + 1 until c.size).firstOrNull { j -> c[j].opcode == Opcode.SPUT_OBJECT || c[j].opcode == Opcode.NEW_INSTANCE } ?: return@mapNotNull null
            (c[store].pictureRef() as? FieldReference)?.takeIf { c[store].opcode == Opcode.SPUT_OBJECT && it.definingClass == mediaType && it.type == mediaType }?.pictureId()
        }.distinct().singleOrNull()
    } ?: return null
    return PictureMedia(builder, uriField, typeField, threadField, photo)
}

private fun resolvePictureRecipe(byType: Map<String, ClassDef>, tables: Map<String, Map<Int, String>>): AutoReplyPictureRecipe? {
    fun method(id: String) = pictureMethod(byType, id)
    fun publicMethod(id: String, static: Boolean): Boolean {
        val owner = byType[id.substringBefore("->")] ?: return false
        val m = owner.methods.singleOrNull { it.hookId() == id } ?: return false
        return AccessFlags.PUBLIC.isSet(owner.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags) &&
            AccessFlags.STATIC.isSet(m.accessFlags) == static
    }
    fun publicField(id: String, static: Boolean): Boolean {
        val owner = byType[id.substringBefore("->")] ?: return false
        val name = id.substringAfter("->").substringBefore(':')
        val f = owner.fields.singleOrNull { it.name == name && it.type == id.substringAfter(':') } ?: return false
        // A field the generated code writes can't be final.
        return AccessFlags.PUBLIC.isSet(owner.accessFlags) && AccessFlags.PUBLIC.isSet(f.accessFlags) &&
            AccessFlags.STATIC.isSet(f.accessFlags) == static && (static || !AccessFlags.FINAL.isSet(f.accessFlags))
    }

    // The service's one reply send: a static call given the reply intent, the account, a helper, a text and the trigger name, and a flag.
    val service = byType[AUTO_REPLY_SERVICE] ?: return null
    val replies = service.methods.toList().flatMap { m ->
        m.pictureCode().withIndex().filter { (_, insn) ->
            val p = (insn.pictureRef() as? MethodReference)?.pictureParams()
            insn.opcode in PICTURE_STATIC_CALLS && p != null && p.size == 6 && p[0] == PICTURE_INTENT && p[1] == FB_USER_SESSION &&
                p[2].startsWith("L") && p[3] == PICTURE_STRING && p[4] == PICTURE_STRING && p[5] == "Z"
        }.map { m to it.index }
    }
    val (serviceMethod, replyAt) = replies.singleOrNull() ?: return null
    val serviceCode = serviceMethod.pictureCode()
    val serviceFlow = ReadFlow(serviceMethod)
    val replyArgs = serviceCode[replyAt].pictureArgs()
    val sessionRead = serviceFlow.pictureSource(replyAt, replyArgs[1])?.takeIf { it > 0 } ?: return null
    val sessionCall = serviceCode[sessionRead - 1].pictureRef() as? MethodReference
    if (serviceCode[sessionRead].opcode != Opcode.MOVE_RESULT_OBJECT || serviceCode[sessionRead - 1].opcode != Opcode.INVOKE_STATIC ||
        sessionCall == null || sessionCall.parameterTypes.isNotEmpty() || sessionCall.returnType != FB_USER_SESSION) return null
    val session = sessionCall.toString()
    val triggerName = serviceFlow.pictureSource(replyAt, replyArgs[4])?.let { i ->
        (serviceCode[i].pictureRef() as? StringReference)?.takeIf { serviceCode[i].opcode in PICTURE_STRINGS }?.string
            // 590 looks the name up in a Redex string table and moves the answer in.
            ?: serviceCode.takeIf { serviceCode[i].opcode == Opcode.MOVE_RESULT_OBJECT }?.tableLookupAt(i - 1, tables)
    } ?: return null
    val flag = serviceFlow.pictureSource(replyAt, replyArgs[5])?.let { i ->
        (serviceCode[i] as? NarrowLiteralInstruction)?.takeIf { serviceCode[i].opcode == Opcode.CONST_4 }?.narrowLiteral
    }?.takeIf { it == 0 || it == 1 } ?: return null

    // The reply itself: one send of the built message, with a kind read from a static field and the service's flag passed on.
    val reply = method((serviceCode[replyAt].pictureRef() as MethodReference).toString()) ?: return null
    val replyCode = reply.pictureCode()
    val replyFlow = ReadFlow(reply)
    // The built stub keeps the send's result with move-result-object, so the send must return an object. 591's is static.
    val sends = replyCode.indices.filter { i ->
        val ref = replyCode[i].pictureRef() as? MethodReference
        val p = ref?.pictureParams() ?: return@filter false
        ref.returnType.startsWith("L") && when (replyCode[i].opcode) {
            in PICTURE_VIRTUAL_CALLS -> p.size == 4 && p[0].startsWith("L") && p[1] == MESSAGE && p[2].startsWith("L") && p[3] == "Z"
            in PICTURE_STATIC_CALLS -> p.size == 6 && p[0].startsWith("L") && p[1] == ref.definingClass && p[2] == MESSAGE &&
                p[3].startsWith("L") && p[4].startsWith("L") && p[5] == "Z"
            else -> false
        }
    }
    val sendRef = sends.map { replyCode[it].pictureRef() as MethodReference }.distinctBy { it.toString() }.singleOrNull() ?: return null
    val sendStatic = sendRef.pictureParams().size == 6
    val kindType = sendRef.pictureParams()[0]
    val triggerType = sendRef.pictureParams()[if (sendStatic) 3 else 2]
    val flagParam = reply.parameterRegister(5)
    if (replyCode.any { insn -> insn.opcode.setsRegister() && insn is OneRegisterInstruction &&
            (insn.registerA == flagParam || (insn.opcode.setsWideRegister() && insn.registerA + 1 == flagParam)) }) return null
    val kinds = sends.map { s ->
        val args = replyCode[s].pictureArgs()
        val kind = replyFlow.pictureSource(s, args[if (sendStatic) 0 else 1])?.let { i ->
            (replyCode[i].pictureRef() as? FieldReference)?.takeIf { replyCode[i].opcode == Opcode.SGET_OBJECT && it.type == kindType }?.pictureId()
        } ?: return null
        // The flag is the reply's own last parameter, which the service sets.
        // 591 moves it twice on the way.
        var at = s
        var flagRegister = args.last()
        for (step in 0 until 3) {
            if (flagRegister == flagParam) break
            at = replyFlow.pictureSource(at, flagRegister) ?: return null
            if (replyCode[at].opcode !in PICTURE_MOVES) return null
            flagRegister = (replyCode[at] as TwoRegisterInstruction).registerB
        }
        if (at == s || flagRegister != flagParam) return null
        kind
    }
    val sendKind = kinds.distinct().singleOrNull() ?: return null
    // The static send's options come from the trigger it's given.
    val sendOptions = if (!sendStatic) null else sends.map { s ->
        val args = replyCode[s].pictureArgs()
        val made = replyFlow.pictureSource(s, args[4])?.takeIf { it > 0 && replyCode[it].opcode == Opcode.MOVE_RESULT_OBJECT } ?: return null
        val maker = replyCode[made - 1].pictureRef() as? MethodReference ?: return null
        if (replyCode[made - 1].opcode !in PICTURE_STATIC_CALLS || maker.pictureParams() != listOf(triggerType) ||
            maker.returnType != sendRef.pictureParams()[4] || replyCode[made - 1].pictureArgs() != listOf(args[3])) return null
        maker.toString()
    }.distinct().singleOrNull() ?: return null
    fun staticCalls(code: List<Instruction>, params: List<String>, returns: String) = code.mapNotNull { insn ->
        (insn.pictureRef() as? MethodReference)?.takeIf { insn.opcode in PICTURE_STATIC_CALLS && it.pictureParams() == params && it.returnType == returns }?.toString()
    }.distinct()
    val trigger = staticCalls(replyCode, listOf(PICTURE_STRING), triggerType).singleOrNull() ?: return null
    // The chat comes back from the reply intent's thread key string, the same way the reply reads it. 590's reader is an
    // instance method of the sender.
    val readers = replyCode.mapNotNull { insn ->
        (insn.pictureRef() as? MethodReference)?.takeIf {
            insn.opcode in PICTURE_STATIC_CALLS + PICTURE_VIRTUAL_CALLS && it.pictureParams() == listOf(PICTURE_INTENT) &&
                it.returnType == THREAD_KEY_TYPE
        }?.toString()
    }.distinct()
    val reader = readers.singleOrNull()?.let(::method) ?: return null
    val parse = staticCalls(reader.pictureCode(), listOf(PICTURE_STRING), THREAD_KEY_TYPE).singleOrNull() ?: return null
    val sender = sendRef.definingClass
    if (method("$sender-><init>($FB_USER_SESSION)V") == null) return null

    val (builder, uriField, typeField, threadField, photo) = resolvePictureMedia(byType) ?: return null

    // The factory: given the chat, the kind and the list of resources, it builds the messages to send. Up to 588 it's a
    // static that takes the factory itself; 590 has an instance method without the app attribution and second String.
    val factoryClass = byType[AUTO_REPLY_FACTORY] ?: return null
    if (method("$AUTO_REPLY_FACTORY-><init>($PICTURE_CONTEXT)V") == null) return null
    val maps = listOf(AUTO_REPLY_CAPABILITIES, PICTURE_MAP, PICTURE_MAP)
    val factories = factoryClass.methods.mapNotNull { m ->
        val p = m.parameterTypes.map(CharSequence::toString)
        val static = AccessFlags.STATIC.isSet(m.accessFlags)
        val shaped = m.returnType.startsWith("L") && if (static) {
            p.size == 14 && p.subList(0, 5) == listOf(PICTURE_CONTEXT, FB_USER_SESSION, kindType, AUTO_REPLY_FACTORY, THREAD_KEY_TYPE) &&
                p[5].startsWith("L") && p[6].startsWith("L") && p.subList(7, 14) == maps + listOf(PICTURE_STRING, PICTURE_STRING, "Ljava/util/List;", "I")
        } else {
            p.size == 11 && p.subList(0, 4) == listOf(PICTURE_CONTEXT, FB_USER_SESSION, kindType, THREAD_KEY_TYPE) &&
                p[4].startsWith("L") && p.subList(5, 11) == maps + listOf(PICTURE_STRING, "Ljava/util/List;", "I")
        }
        if (shaped) m.hookId() to static else null
    }
    val (factory, factoryStatic) = factories.singleOrNull() ?: return null
    if (method("$AUTO_REPLY_CAPABILITIES-><init>(Ljava/util/BitSet;)V") == null) return null
    val emptyMap = byType[AUTO_REPLY_EMPTY_MAPS]?.fields?.singleOrNull { it.type == PICTURE_MAP && AccessFlags.STATIC.isSet(it.accessFlags) }
        ?.let { "$AUTO_REPLY_EMPTY_MAPS->${it.name}:${it.type}" } ?: return null

    val methods = listOf(session to true, "$sender-><init>($FB_USER_SESSION)V" to false, sendRef.toString() to sendStatic, trigger to true,
        parse to true, "$builder-><init>()V" to false, "$AUTO_REPLY_MEDIA-><init>($builder)V" to false,
        "$AUTO_REPLY_FACTORY-><init>($PICTURE_CONTEXT)V" to false, factory to factoryStatic, "$AUTO_REPLY_CAPABILITIES-><init>(Ljava/util/BitSet;)V" to false) +
        listOfNotNull(sendOptions?.let { it to true })
    val fields = listOf(sendKind to true, uriField.pictureId() to false, typeField.pictureId() to false, threadField to false,
        photo to true, emptyMap to true)
    if (methods.any { (id, static) -> !publicMethod(id, static) } || fields.any { (id, static) -> !publicField(id, static) }) return null
    if (byType[MESSAGE]?.let { AccessFlags.PUBLIC.isSet(it.accessFlags) } != true) return null
    return AutoReplyPictureRecipe(session, sender, sendRef.toString(), sendKind, trigger, triggerName, flag, parse, builder,
        uriField.pictureId(), typeField.pictureId(), threadField, photo, factory, emptyMap, factoryStatic, sendOptions)
}

/** One of the extension's picture stubs as shipped: static, not private, and returning null or false. */
internal fun MutableMethod.validateAutoReplyPictureStub(id: String) {
    val code = pictureCode()
    val returns = if (id == AUTO_REPLY_PICTURES) Opcode.RETURN else Opcode.RETURN_OBJECT
    if (hookId() != id || !AccessFlags.STATIC.isSet(accessFlags) || AccessFlags.PRIVATE.isSet(accessFlags) ||
        code.map { it.opcode } != listOf(Opcode.CONST_4, returns) || (code[0] as? NarrowLiteralInstruction)?.narrowLiteral != 0 ||
        implementation!!.tryBlocks.isNotEmpty())
        throw PatchException("Messenger controls: the auto reply picture's extension stub changed")
}

private fun MutableMethod.pictureCopy(registers: Int) = MutableMethod(ImmutableMethod(definingClass, name, parameters, returnType, accessFlags,
    annotations, hiddenApiRestrictions, ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList())))

/**
 * The autoReplyPictureMessages(context, thread, picture) stub's replacement: one photo resource for the chat, handed to
 * Messenger's media factory with the reply's kind, no caption and portrait orientation. Returns the factory's future of
 * built messages, or null when there's no account or the thread key doesn't parse.
 */
internal fun autoReplyMessagesBuilder(stub: MutableMethod, recipe: AutoReplyPictureRecipe): MutableMethod {
    stub.validateAutoReplyPictureStub(AUTO_REPLY_PICTURE_MESSAGES)
    // Fourteen locals for the factory's range call, then the three parameters.
    val built = stub.pictureCopy(17)
    if (!recipe.factoryStatic) {
        // 590: the factory, then the context, account, kind, chat, no summary, capabilities, both maps, no caption, the
        // list and the orientation, all in v0 to v11. v12 and v13 hold the BitSet and the builder on the way.
        built.addInstructionsWithLabels(0, """
            move-object/from16 v1, p0
            invoke-static {}, ${recipe.session}
            move-result-object v2
            if-eqz v2, :none
            sget-object v3, ${recipe.sendKind}
            new-instance v0, $AUTO_REPLY_FACTORY
            invoke-direct {v0, v1}, $AUTO_REPLY_FACTORY-><init>($PICTURE_CONTEXT)V
            move-object/from16 v4, p1
            invoke-static {v4}, ${recipe.parse}
            move-result-object v4
            if-eqz v4, :none
            const/4 v5, 0x0
            new-instance v6, $AUTO_REPLY_CAPABILITIES
            new-instance v12, Ljava/util/BitSet;
            invoke-direct {v12}, Ljava/util/BitSet;-><init>()V
            invoke-direct {v6, v12}, $AUTO_REPLY_CAPABILITIES-><init>(Ljava/util/BitSet;)V
            sget-object v7, ${recipe.emptyMap}
            move-object v8, v7
            const/4 v9, 0x0
            new-instance v12, ${recipe.builder}
            invoke-direct {v12}, ${recipe.builder}-><init>()V
            move-object/from16 v13, p2
            iput-object v13, v12, ${recipe.builderUri}
            sget-object v13, ${recipe.photo}
            iput-object v13, v12, ${recipe.builderType}
            iput-object v4, v12, ${recipe.builderThread}
            new-instance v13, $AUTO_REPLY_MEDIA
            invoke-direct {v13, v12}, $AUTO_REPLY_MEDIA-><init>(${recipe.builder})V
            invoke-static {v13}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
            move-result-object v10
            const/4 v11, 0x1
            invoke-virtual/range {v0 .. v11}, ${recipe.factory}
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """.trimIndent())
        return built
    }
    built.addInstructionsWithLabels(0, """
        move-object/from16 v0, p0
        invoke-static {}, ${recipe.session}
        move-result-object v1
        if-eqz v1, :none
        sget-object v2, ${recipe.sendKind}
        new-instance v3, $AUTO_REPLY_FACTORY
        invoke-direct {v3, v0}, $AUTO_REPLY_FACTORY-><init>($PICTURE_CONTEXT)V
        move-object/from16 v4, p1
        invoke-static {v4}, ${recipe.parse}
        move-result-object v4
        if-eqz v4, :none
        const/4 v5, 0x0
        const/4 v6, 0x0
        new-instance v7, $AUTO_REPLY_CAPABILITIES
        new-instance v8, Ljava/util/BitSet;
        invoke-direct {v8}, Ljava/util/BitSet;-><init>()V
        invoke-direct {v7, v8}, $AUTO_REPLY_CAPABILITIES-><init>(Ljava/util/BitSet;)V
        sget-object v8, ${recipe.emptyMap}
        move-object v9, v8
        const/4 v10, 0x0
        const/4 v11, 0x0
        new-instance v12, ${recipe.builder}
        invoke-direct {v12}, ${recipe.builder}-><init>()V
        move-object/from16 v13, p2
        iput-object v13, v12, ${recipe.builderUri}
        sget-object v13, ${recipe.photo}
        iput-object v13, v12, ${recipe.builderType}
        iput-object v4, v12, ${recipe.builderThread}
        new-instance v13, $AUTO_REPLY_MEDIA
        invoke-direct {v13, v12}, $AUTO_REPLY_MEDIA-><init>(${recipe.builder})V
        invoke-static {v13}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
        move-result-object v12
        const/4 v13, 0x1
        invoke-static/range {v0 .. v13}, ${recipe.factory}
        move-result-object v0
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """.trimIndent())
    return built
}

/**
 * The autoReplySendMessage(message) stub's replacement: the notification Reply action's own send, with its kind,
 * trigger and flag. Returns Messenger's send future, or null when it isn't a message or there's no account.
 */
internal fun autoReplySendBuilder(stub: MutableMethod, recipe: AutoReplyPictureRecipe): MutableMethod {
    stub.validateAutoReplyPictureStub(AUTO_REPLY_SEND_MESSAGE)
    val built = stub.pictureCopy(7)
    if (recipe.sendOptions != null) {
        // 591: the kind, the sender, the message, the trigger, its options and the flag, in v0 to v5.
        built.addInstructionsWithLabels(0, """
            instance-of v0, p0, $MESSAGE
            if-eqz v0, :none
            invoke-static {}, ${recipe.session}
            move-result-object v0
            if-eqz v0, :none
            new-instance v1, ${recipe.sender}
            invoke-direct {v1, v0}, ${recipe.sender}-><init>($FB_USER_SESSION)V
            sget-object v0, ${recipe.sendKind}
            move-object v2, p0
            check-cast v2, $MESSAGE
            const-string v3, "${recipe.triggerName}"
            invoke-static {v3}, ${recipe.trigger}
            move-result-object v3
            invoke-static {v3}, ${recipe.sendOptions}
            move-result-object v4
            const/4 v5, 0x${recipe.flag}
            invoke-static/range {v0 .. v5}, ${recipe.send}
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """.trimIndent())
        return built
    }
    built.addInstructionsWithLabels(0, """
        instance-of v0, p0, $MESSAGE
        if-eqz v0, :none
        invoke-static {}, ${recipe.session}
        move-result-object v0
        if-eqz v0, :none
        new-instance v1, ${recipe.sender}
        invoke-direct {v1, v0}, ${recipe.sender}-><init>($FB_USER_SESSION)V
        sget-object v2, ${recipe.sendKind}
        move-object v3, p0
        check-cast v3, $MESSAGE
        const-string v4, "${recipe.triggerName}"
        invoke-static {v4}, ${recipe.trigger}
        move-result-object v4
        const/4 v5, 0x${recipe.flag}
        invoke-virtual {v1, v2, v3, v4, v5}, ${recipe.send}
        move-result-object v0
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """.trimIndent())
    return built
}

/** The autoReplyPictures() stub's replacement, which tells the settings the picture can be sent on this build. */
internal fun autoReplyPicturesFlag(stub: MutableMethod): MutableMethod {
    stub.validateAutoReplyPictureStub(AUTO_REPLY_PICTURES)
    val built = stub.pictureCopy(1)
    built.addInstructionsWithLabels(0, """
        const/4 v0, 0x1
        return v0
    """.trimIndent())
    return built
}
