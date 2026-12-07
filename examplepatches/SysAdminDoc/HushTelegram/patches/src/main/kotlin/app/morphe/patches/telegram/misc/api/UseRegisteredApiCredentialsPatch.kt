/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.api

import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.analytics.SESSION_DEVICE
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.ByteEncodedValue
import com.android.tools.smali.dexlib2.iface.value.EncodedValue
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue
import com.android.tools.smali.dexlib2.iface.value.NullEncodedValue
import com.android.tools.smali.dexlib2.iface.value.ShortEncodedValue
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull

private const val PATCH = "Use registered Telegram API credentials"
internal const val BUILD_VARS = "Lorg/telegram/messenger/BuildVars;"
internal const val CONNECTIONS = "Lorg/telegram/tgnet/ConnectionsManager;"
private const val STRING = "Ljava/lang/String;"
private const val PASSKEYS = "Lorg/telegram/messenger/PasskeysController;"
private val AUTH_REQUESTS = setOf("Lorg/telegram/tgnet/TLRPC\$TL_auth_sendCode;", "Lorg/telegram/tgnet/tl/TL_account\$initPasskeyLogin;")
/** Play 13.2.1's sign-in by Firebase phone number verification sends the pair too. */
private const val FIREBASE_LOGIN = "Lorg/telegram/tgnet/TLRPC\$TL_auth_initFirebasePnvLogin;"
/** Plus Messenger signs in by QR code too. */
private const val EXPORT_LOGIN_TOKEN = "Lorg/telegram/tgnet/TLRPC\$TL_auth_exportLoginToken;"
/**
 * auth.importBotAuthorization's constructor. Plus Messenger signs bots in with a request class of its
 * own whose fields have no source names, so its serializer says which field is which.
 */
private const val IMPORT_BOT_AUTHORIZATION = 0x67a3ff2c
private const val OUTPUT = "Lorg/telegram/tgnet/OutputSerializedData;"
private const val UNKNOWN = -1
internal const val QUOTE_ID_HINT =
    "On the command line, quote the ID (-O \"apiId='12345'\"): a bare number never reaches this option."

/**
 * The types APP_ID can have, with the opcodes that read and write each: the source's int, or since 13.4
 * the smallest type the app's own ID fits, which R8 narrows it to (a byte on Telegram's builds, a short
 * on Plus Messenger).
 */
private val ID_ACCESS = mapOf(
    "I" to (Opcode.SGET to Opcode.SPUT),
    "S" to (Opcode.SGET_SHORT to Opcode.SPUT_SHORT),
    "B" to (Opcode.SGET_BYTE to Opcode.SPUT_BYTE),
)
private val STATIC_WRITES = setOf(Opcode.SPUT, Opcode.SPUT_SHORT, Opcode.SPUT_BYTE, Opcode.SPUT_OBJECT)
/**
 * The instance reads and writes of each type [ID_ACCESS] names, for a request's own copy of the ID: since
 * 13.4 Plus Messenger's bot sign-in request keeps it in a short, narrowed with APP_ID.
 */
private val ID_FIELD_ACCESS = mapOf(
    "I" to (Opcode.IGET to Opcode.IPUT),
    "S" to (Opcode.IGET_SHORT to Opcode.IPUT_SHORT),
    "B" to (Opcode.IGET_BYTE to Opcode.IPUT_BYTE),
)

/** Own registered application identity, configured while patching, before native initialization. */
@Suppress("unused")
val useRegisteredApiCredentialsPatch = bytecodePatch(
    name = PATCH,
    description = "Signs in to Telegram with the API ID and hash you registered at my.telegram.org. Fill in both " +
        "options, or leave both empty to keep the originals. It has no switch and isn't selected by default. " +
        "Use Expert mode in Morphe Manager.",
    default = false,
) {
    category("Fixes")
    compatibleWith(*AppCompatibilities.telegram())
    val apiId by stringOption(
        key = "apiId", default = null, title = "Your API ID",
        description = "The number shown as App api_id at my.telegram.org/apps. Fill in the API hash too, " +
            "or leave both empty.", required = false,
    )
    val apiHash by stringOption(
        key = "apiHash", default = null, title = "Your API hash",
        description = "The 32-character code shown as App api_hash at my.telegram.org/apps. Keep it " +
            "private, and fill in the API ID too.",
        required = false,
    )
    execute { applyRegisteredApiCredentials(apiId, apiHash) }
}

internal class ApiCredentials(val id: Int, val hash: String)
internal data class ApiLiteral(val index: Int, val register: Int)
internal data class ApiCredentialsPlan(
    val initializer: MutableMethod, val id: ApiLiteral, val hash: ApiLiteral,
    val readers: List<Method>, val connectionInitializer: MutableMethod,
    val nativeCall: Int, val versionRegister: Int, val apiRegister: Int,
)

/** Error messages name an option, never echo either supplied credential. */
internal fun checkedApiCredentials(id: String?, hash: String?): ApiCredentials? {
    // Copied from my.telegram.org, a value often brings a space or line break along, and a field
    // cleared in Manager can arrive empty rather than unset: both empty keeps the originals.
    val givenId = id?.trim()?.takeIf { it.isNotEmpty() }
    val givenHash = hash?.trim()?.takeIf { it.isNotEmpty() }
    if (givenId == null && givenHash == null) return null
    // The CLI's -O turns a bare number into an Integer, which this string option drops, so only the hash arrives.
    if (givenId == null) throw PatchException("$PATCH: supply both apiId and apiHash. $QUOTE_ID_HINT")
    if (givenHash == null) throw PatchException("$PATCH: supply both apiId and apiHash.")
    val number = givenId.takeIf { it.matches(Regex("[1-9][0-9]*")) }?.toIntOrNull()
        ?: throw PatchException("$PATCH: apiId must be a positive 32-bit decimal integer.")
    if (!givenHash.matches(Regex("[0-9a-fA-F]{32}"))) {
        throw PatchException("$PATCH: apiHash must contain exactly 32 hexadecimal characters.")
    }
    return ApiCredentials(number, givenHash)
}

internal fun BytecodePatchContext.applyRegisteredApiCredentials(id: String?, hash: String?) {
    val credentials = checkedApiCredentials(id, hash) ?: return
    val plan = resolveApiCredentials()
    // An ID from my.telegram.org rarely fits the byte or short 13.4's R8 leaves the field.
    requireShape(widenApiId(), "the API ID field can't hold an int")
    plan.initializer.replaceInstruction(plan.id.index, "const v${plan.id.register}, ${credentials.id}")
    plan.initializer.replaceInstruction(plan.hash.index, "const-string v${plan.hash.register}, \"${credentials.hash}\"")
    // XOR preserves every ID and build-version bit. Zero is the uninitialized sentinel, so use
    // version XOR -129 for that one case. It cannot collide with the released -128..-1 tags.
    plan.connectionInitializer.addInstructionsWithLabels(plan.nativeCall, """
        xor-int v${plan.versionRegister}, v${plan.versionRegister}, v${plan.apiRegister}
        if-nez v${plan.versionRegister}, :native
        xor-int/lit16 v${plan.versionRegister}, v${plan.apiRegister}, 0x80
        xor-int/lit8 v${plan.versionRegister}, v${plan.versionRegister}, -0x1
    """, ExternalLabel("native", plan.connectionInitializer.instructions()[plan.nativeCall]))
}

/** All writers, authentication readers and native identity arguments are proved before either edit. */
internal fun BytecodePatchContext.resolveApiCredentials(): ApiCredentialsPlan {
    val types = linkedSetOf(BUILD_VARS, CONNECTIONS, PASSKEYS)
    val credentials = Mention.member(BUILD_VARS, "APP_ID") or Mention.member(BUILD_VARS, "APP_HASH") or Mention.member(CONNECTIONS, "native_init")
    forEachClassMentioning(credentials) { owner ->
        if (owner.methods.any { method -> method.instructions().any { instruction ->
            instruction.credentialField() != null || instruction.call()?.let {
                it.origDefiningClass == CONNECTIONS && it.origName == "native_init"
            } == true
        } }) types += owner.origType
    }
    val classes = types.map { tgMutableClassDefBy(it) }
    val build = classes.single { it.origType == BUILD_VARS }
    requireShape(AccessFlags.PUBLIC.isSet(build.accessFlags), "credential owner is inaccessible")
    for (name in listOf("APP_ID", "APP_HASH")) {
        val field = build.fields.filter { it.origName == name }.unique("$name field")
        val initial = field.initialValue
        val isId = name == "APP_ID"
        val defaultValue = initial == null || if (isId) initial.isZero() else initial is NullEncodedValue
        // 13.2's R8 marks both fields final since only the initializer sets them. With no encoded value
        // that holds no constant a reader could have copied; a final field carrying one would.
        val constant = AccessFlags.FINAL.isSet(field.accessFlags) && initial != null
        requireShape((if (isId) field.origType in ID_ACCESS else field.origType == STRING) &&
            AccessFlags.PUBLIC.isSet(field.accessFlags) && AccessFlags.STATIC.isSet(field.accessFlags) && !constant &&
            defaultValue, "$name is not an initialized mutable static field")
    }
    val idType = build.fields.single { it.origName == "APP_ID" }.origType
    val idOpcodes = ID_ACCESS.getValue(idType).toList()
    val initializer = build.methods.filter { it.origName == "<clinit>" && it.parameterTypes.isEmpty() &&
        it.origReturnType == "V" && AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
    }.unique("credential initializer")
    val methods = classes.flatMap { it.methods.toList() }
    val accesses = methods.flatMap { method -> method.instructions().mapIndexedNotNull { index, instruction ->
        instruction.credentialField()?.let { ApiAccess(method, index, instruction, it) }
    } }
    val writes = accesses.filter { it.instruction.opcode in STATIC_WRITES }
    requireShape(writes.size == 2 && writes.all { it.method === initializer } &&
        writes.map { it.field.origName }.toSet() == setOf("APP_ID", "APP_HASH"), "credential writes are not confined to initialization")
    requireShape(accesses.all { access -> if (access.field.origName == "APP_ID")
        access.field.origType == idType && access.instruction.opcode in idOpcodes
        else access.field.origType == STRING && access.instruction.opcode in setOf(Opcode.SGET_OBJECT, Opcode.SPUT_OBJECT)
    }, "a credential access lost its field type or static opcode")

    val origins = mutableMapOf<Method, ApiOrigins>()
    fun origin(method: Method, at: Int, register: Int) = origins.getOrPut(method) { ApiOrigins(method) }.at(at, register)
    val instructions = initializer.instructions()
    fun literal(name: String): ApiLiteral {
        val writer = writes.single { it.field.origName == name }
        val at = writer.index - 1
        val producer = instructions.getOrNull(at)
        val register = writer.instruction.namedRegisters().singleOrNull()
        requireShape(producer != null && register != null && producer.namedRegisters() == listOf(register) &&
            origin(initializer, writer.index, register) == setOf(at), "$name has no sole literal definition")
        requireShape(if (name == "APP_ID") producer is NarrowLiteralInstruction &&
            producer.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16) &&
            producer.narrowLiteral > 0 else producer!!.opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
            producer.string()?.matches(Regex("[0-9a-fA-F]{32}")) == true, "$name initializer is not a valid literal")
        requireShape(instructions.getOrNull(writer.index + 1)?.let { next -> next.opcode.setsRegister() &&
            next.namedRegisters().firstOrNull() == register && !next.opcode.name.startsWith("move") } == true,
            "$name literal register is reused after its field write")
        return ApiLiteral(at, register!!)
    }
    val id = literal("APP_ID")
    val hash = literal("APP_HASH")
    val reads = accesses.filter { it !in writes }
    // Phone and passkey sign-in read both, and the Play build's Firebase number check does too. Plus
    // Messenger adds QR code and bot sign-in. The connection and the two support email appendices read
    // the ID alone.
    val hashReads = reads.count { it.field.origName == "APP_HASH" }
    requireShape(hashReads in 2..5 && reads.count { it.field.origName == "APP_ID" } == hashReads + 3,
        "credential reader inventory changed")
    val authentication = reads.filter { it.field.origName == "APP_HASH" }.map { it.method }.distinct()
    val requestTypes = linkedSetOf<String>()
    val botRequests = mutableMapOf<String, Pair<String, String>?>()
    fun botFields(type: String) = if (type in botRequests) botRequests[type] else botRequestFields(type).also { botRequests[type] = it }
    for (method in authentication) {
        val body = method.instructions()
        val methodReads = reads.filter { it.method === method }
        requireShape(methodReads.size == 2 && methodReads.map { it.field.origName }.toSet() == setOf("APP_ID", "APP_HASH"),
            "authentication no longer reads a paired identity")
        val stores = methodReads.map { read ->
            val isId = read.field.origName == "APP_ID"
            val fieldName = if (isId) "api_id" else "api_hash"
            val store = body.indices.filter { index -> body[index].field()?.let { field ->
                (field.origName == fieldName || botFields(field.origDefiningClass)?.let { if (isId) it.first else it.second } == field.origName) &&
                    body[index].opcode == if (isId) ID_FIELD_ACCESS[field.origType]?.second else Opcode.IPUT_OBJECT.takeIf { field.origType == STRING }
            } == true && body[index].namedRegisters().firstOrNull()?.let { register ->
                origin(method, index, register) == setOf(read.index)
            } == true }.unique("authentication $fieldName binding")
            store to origin(method, store, body[store].namedRegisters()[1])
        }
        val allocation = stores.first().second.singleOrNull()
        requireShape(allocation != null && allocation >= 0 && stores.all { it.second == setOf(allocation) } &&
            body[allocation].opcode == Opcode.NEW_INSTANCE, "authentication pair targets different request objects")
        val request = ((body[allocation!!] as? ReferenceInstruction)?.reference as? TypeReference)?.type
        requireShape(request != null && (request in AUTH_REQUESTS + FIREBASE_LOGIN + EXPORT_LOGIN_TOKEN || botFields(request) != null) &&
            stores.all { body[it.first].field()?.origDefiningClass == request }, "authentication request type changed")
        requireShape(requestTypes.add(request!!), "authentication request binding is ambiguous")
    }
    requireShape(requestTypes.containsAll(AUTH_REQUESTS), "phone or passkey authentication binding is missing")

    val connection = classes.single { it.origType == CONNECTIONS }
    val nativeDefinition = connection.methods.filter { it.origName == "native_init" }.unique("native initializer declaration")
    val nativeTypes = List(4) { "I" } + List(11) { STRING } + listOf("I", "J", "Z", "Z", "Z", "I", "I")
    requireShape(nativeDefinition.hasShape(nativeTypes, "V") && nativeDefinition.implementation == null &&
        AccessFlags.PUBLIC.isSet(nativeDefinition.accessFlags) && AccessFlags.STATIC.isSet(nativeDefinition.accessFlags) &&
        AccessFlags.NATIVE.isSet(nativeDefinition.accessFlags), "native initializer declaration changed")
    val constructor = connection.methods.filter { it.origName == "<init>" && it.hasShape(listOf("I"), "V") }
        .unique("connection constructor")
    val connectionRead = reads.filter { it.method === constructor && it.field.origName == "APP_ID" }.unique("native API ID source")
    val javaInit = connection.methods.filter { it.origName == "init" && it.parameterTypes.take(3) == listOf("I", "I", "I") &&
        it.origReturnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.unique("connection initializer")
    val call = constructor.instructions().indices.filter { constructor.instructions()[it].call()?.same(javaInit) == true }
        .unique("connection initializer call")
    val arguments = constructor.instructions()[call].namedRegisters()
    requireShape(arguments.size >= 4 && origin(constructor, call, arguments[3]) == setOf(connectionRead.index),
        "native connection setup no longer receives the registered API ID")
    val nativeSites = methods.flatMap { method -> method.instructions().mapIndexedNotNull { index, instruction ->
        instruction.call()?.takeIf { it.origDefiningClass == CONNECTIONS && it.origName == "native_init" }?.let { method to index }
    } }.unique("native connection initialization")
    requireShape(nativeSites.first === javaInit, "native initialization bypasses the verified bridge")
    val nativeCall = javaInit.instructions()[nativeSites.second]
    val nativeArguments = nativeCall.namedRegisters()
    val parameter = javaInit.implementation!!.registerCount - javaInit.parameterWords() + 3
    requireShape(nativeCall.opcode == Opcode.INVOKE_STATIC_RANGE && nativeCall.call()?.same(nativeDefinition) == true &&
        nativeArguments.size == nativeDefinition.parameterWords() &&
        nativeArguments.all { it in 0 until javaInit.implementation!!.registerCount } &&
        origin(javaInit, nativeSites.second, nativeArguments[3]) == setOf(parameterToken(parameter)),
        "native initialization no longer receives the intact API ID parameter")
    val versionRegister = nativeArguments[1]
    val apiRegister = nativeArguments[3]
    requireShape(versionRegister <= 0xf && apiRegister <= 0xf && origin(javaInit, nativeSites.second, versionRegister) ==
        setOf(parameterToken(parameter - 2)), "native initialization no longer receives the intact build version parameter")
    val initFlow = ControlFlow.of(javaInit)
    requireShape(nativeSites.second > 0 && javaInit.instructions()[nativeSites.second - 1] !is OffsetInstruction &&
        javaInit.instructions().indices.filter { nativeSites.second in initFlow.normal[it] } == listOf(nativeSites.second - 1) &&
        initFlow.exceptional.none { nativeSites.second in it },
        "native initialization has an entry that can skip the version marker")
    for (read in reads.filter { it.method !in authentication && it.method !== constructor }) {
        val body = read.method.instructions()
        requireShape(read.field.origName == "APP_ID" && body.indices.count { index ->
            body[index].call()?.let { it.origDefiningClass == "Ljava/lang/StringBuilder;" && it.origName == "append" &&
                it.hasShape(listOf("I"), "Ljava/lang/StringBuilder;") } == true &&
                body[index].namedRegisters().getOrNull(1)?.let { origin(read.method, index, it) == setOf(read.index) } == true
        } == 1, "an API ID read has an unrecognized use")
    }
    return ApiCredentialsPlan(initializer, id, hash, reads.map { it.method }.distinct(), javaInit, nativeSites.second, versionRegister, apiRegister)
}

/**
 * Gives BuildVars.APP_ID back the int the source declares: the field, its one write and every read.
 * 13.4's R8 narrows it to the smallest type the app's own ID fits (see [ID_ACCESS]), and an ID registered
 * at my.telegram.org rarely fits that, whether it goes in while patching or from the extension when the
 * app starts. A bot sign-in request's narrowed copy of the ID gets the int back with it. A build that kept
 * the int, or a second call, changes nothing.
 *
 * @return false, having changed nothing, when BuildVars or the field is missing, an access isn't a plain
 *   static read or write of its type, or the ID goes into a narrow field other than a bot sign-in request's
 */
internal fun BytecodePatchContext.widenApiId(): Boolean {
    val build = tgMutableClassDefByOrNull(BUILD_VARS) ?: return false
    val field = build.fields.singleOrNull { it.origName == "APP_ID" } ?: return false
    if (field.type == "I") return true
    val (read, write) = ID_ACCESS[field.type] ?: return false
    if (!AccessFlags.STATIC.isSet(field.accessFlags) || field.initialValue?.isZero() == false) return false
    val owners = linkedSetOf(build.origType)
    forEachClassMentioning(Mention.member(BUILD_VARS, "APP_ID")) { owners += it.origType }
    val sites = owners.flatMap { owner -> tgMutableClassDefBy(owner).methods.flatMap { method ->
        method.instructions().mapIndexedNotNull { index, instruction ->
            instruction.field()?.takeIf { it.definingClass == field.definingClass && it.name == field.name && it.type == field.type }
                ?.let { Triple(method, index, instruction) }
        }
    } }
    if (sites.any { it.third.opcode != read && it.third.opcode != write }) return false
    // Since 13.4 Plus Messenger's bot sign-in request keeps the ID it sends in a short R8 narrowed along with
    // APP_ID, which would send a registered ID cut short. Such a copy takes the int back too; a narrow copy
    // anywhere else changes nothing.
    val copies = sites.filter { it.third.opcode == read }.flatMap { (method, index, _) ->
        val origins = ApiOrigins(method)
        method.instructions().mapIndexedNotNull { at, put ->
            put.field()?.takeIf { put.opcode in NARROW_FIELD_WRITES && index in origins.at(at, put.namedRegisters().first()) }
        }
    }.distinct().map { copy ->
        if (botRequestFields(copy.origDefiningClass)?.first != copy.origName) return false
        val (get, put) = ID_FIELD_ACCESS[copy.type] ?: return false
        val request = tgMutableClassDefBy(copy.origDefiningClass)
        val declared = request.fields.singleOrNull { it.name == copy.name && it.type == copy.type } ?: return false
        if (AccessFlags.STATIC.isSet(declared.accessFlags)) return false
        val users = linkedSetOf(request.origType)
        forEachClassMentioning(Mention.member(copy.origDefiningClass, copy.origName)) { users += it.origType }
        val uses = users.flatMap { user -> tgMutableClassDefBy(user).methods.flatMap { method ->
            method.instructions().mapIndexedNotNull { index, instruction ->
                instruction.field()?.takeIf { it.definingClass == copy.definingClass && it.name == copy.name && it.type == copy.type }
                    ?.let { Triple(method, index, instruction) }
            }
        } }
        if (uses.any { it.third.opcode != get && it.third.opcode != put }) return false
        Triple(request, declared, uses)
    }
    val wide = ImmutableFieldReference(field.definingClass, field.name, "I")
    for ((method, index, instruction) in sites) {
        val opcode = if (instruction.opcode == read) Opcode.SGET else Opcode.SPUT
        method.replaceInstruction(index, BuilderInstruction21c(opcode, (instruction as OneRegisterInstruction).registerA, wide))
    }
    build.makeInt(field)
    for ((request, declared, uses) in copies) {
        val wideCopy = ImmutableFieldReference(declared.definingClass, declared.name, "I")
        for ((method, index, instruction) in uses) {
            val opcode = if (instruction.opcode in NARROW_FIELD_WRITES) Opcode.IPUT else Opcode.IGET
            val registers = instruction as TwoRegisterInstruction
            method.replaceInstruction(index, BuilderInstruction22c(opcode, registers.registerA, registers.registerB, wideCopy))
        }
        request.makeInt(declared)
    }
    return true
}

private val NARROW_FIELD_WRITES = setOf(Opcode.IPUT_SHORT, Opcode.IPUT_BYTE)

/** Gives [field] the int type. The class keeps its fields in a hashed set, and a field's hash takes in its type. */
private fun MutableClass.makeInt(field: MutableField) {
    fields.remove(field)
    field.setInitialValue(null)
    field.setType("I")
    fields.add(field)
}

/** Whether [this] is the zero of an int, short or byte, what a field with no encoded value starts at. */
private fun EncodedValue.isZero() = (this as? IntEncodedValue)?.value == 0 ||
    (this as? ShortEncodedValue)?.value == 0.toShort() || (this as? ByteEncodedValue)?.value == 0.toByte()

private data class ApiAccess(val method: Method, val index: Int, val instruction: Instruction, val field: FieldReference)

/**
 * The API ID and hash fields of [type] when it serializes as auth.importBotAuthorization: its constructor
 * first, then the flags, the ID and the hash, read from the request's own fields. Null for anything else.
 */
private fun BytecodePatchContext.botRequestFields(type: String): Pair<String, String>? {
    val serializer = tgClassDefByOrNull(type)?.methods?.singleOrNull { it.origName == "serializeToStream" &&
        it.origParameterTypes == listOf(OUTPUT) && it.origReturnType == "V" } ?: return null
    val body = serializer.instructions()
    val constructor = body.firstOrNull() as? NarrowLiteralInstruction
    if (constructor?.opcode != Opcode.CONST || constructor.narrowLiteral != IMPORT_BOT_AUTHORIZATION) return null
    val idRead = body.firstOrNull { instruction -> ID_FIELD_ACCESS.values.any { it.first == instruction.opcode } }
    val id = idRead?.field()
    val hash = body.firstOrNull { it.opcode == Opcode.IGET_OBJECT }?.field()
    if (id == null || hash == null || ID_FIELD_ACCESS[id.origType]?.first != idRead?.opcode || hash.origType != STRING ||
        id.origDefiningClass != type || hash.origDefiningClass != type) return null
    return id.origName to hash.origName
}

/**
 * Reaching definitions on every normal and caught-exception path; moves preserve the source
 * identity, and so does the session device's build number hook.
 */
private class ApiOrigins(method: Method) {
    private val body = method.instructions()
    private val flow = ControlFlow.of(method)
    private val states = arrayOfNulls<Array<Set<Int>>>(body.size)
    init {
        val registers = method.implementation!!.registerCount
        val parameters = registers - method.parameterWords()
        states[0] = Array(registers) { register -> setOf(if (register >= parameters) parameterToken(register) else UNKNOWN) }
        val pending = java.util.ArrayDeque<Int>().apply { add(0) }
        fun merge(target: Int, values: Array<Set<Int>>) {
            val previous = states[target]
            val next = Array(registers) { register -> previous?.get(register).orEmpty() + values[register] }
            if (previous == null || !next.contentEquals(previous)) { states[target] = next; pending.add(target) }
        }
        while (pending.isNotEmpty()) {
            val at = pending.removeFirst()
            val before = states[at]!!
            val after = before.copyOf()
            val instruction = body[at]
            if (instruction.opcode.setsRegister()) {
                val operands = instruction.namedRegisters()
                val destination = operands.firstOrNull()
                if (destination != null && destination in after.indices) {
                    after[destination] = if (instruction.opcode in REGISTER_MOVES && operands.size == 2)
                        before[operands[1]] else keptBuildNumber(at)?.let { before[it] } ?: setOf(at)
                    if (instruction.opcode.setsWideRegister() && destination + 1 in after.indices) after[destination + 1] = after[destination]
                }
            }
            flow.normal[at].forEach { merge(it, after) }
            // A try range lists its handlers for every instruction in it, but only one that can throw gets
            // there. 13.4's connection constructor moves registers about inside one.
            if (instruction.opcode.canThrow()) flow.exceptional[at].forEach { merge(it, before) }
        }
    }
    fun at(index: Int, register: Int): Set<Int> = states.getOrNull(index)?.getOrNull(register).orEmpty()

    /**
     * The register Disable analytics' build number hook read, when [at] takes its answer back.
     * That hook only folds the saved session device into the number, so its answer is still the
     * build number for the credentials' tag, and the patcher runs it first (patches go by name).
     */
    private fun keptBuildNumber(at: Int): Int? {
        if (body[at].opcode != Opcode.MOVE_RESULT || at == 0) return null
        val hook = body[at - 1]
        val called = hook.call() ?: return null
        if (hook.opcode != Opcode.INVOKE_STATIC_RANGE || called.origDefiningClass != SESSION_DEVICE ||
            called.origName != "version" || called.origParameterTypes != listOf("I") || called.origReturnType != "I") return null
        return hook.namedRegisters().singleOrNull()
    }
}

private val REGISTER_MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16, Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16,
    Opcode.MOVE_WIDE_16, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
private fun parameterToken(register: Int) = -register - 2
private fun Method.parameterWords() = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
    if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.credentialField() = field()?.takeIf { it.origDefiningClass == BUILD_VARS && it.origName in setOf("APP_ID", "APP_HASH") }
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun MethodReference.hasShape(parameters: List<String>, result: String) = parameterTypes.map(CharSequence::toString) == parameters && returnType == result
private fun MethodReference.same(other: MethodReference) = definingClass == other.definingClass && name == other.name &&
    parameterTypes.map(CharSequence::toString) == other.parameterTypes.map(CharSequence::toString) && returnType == other.returnType
private fun requireShape(valid: Boolean, reason: String) {
    if (!valid) throw PatchException("$PATCH: $reason; refuses changed client identity before editing")
}
private fun <T> List<T>.unique(what: String): T { requireShape(size == 1, "$what has $size matches"); return single() }
