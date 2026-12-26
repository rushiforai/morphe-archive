package app.morphe.patches.antigravity

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val STATUS = "Lcom/google/android/gms/common/api/Status;"
private const val EXCEPTION = "Ljava/lang/Exception;"
private const val LIST = "Ljava/util/List;"
private const val LONG = "Ljava/lang/Long;"
private const val PARCEL = "Landroid/os/Parcel;"
private const val CALLBACKS = "com.google.android.gms.auth.aang.internal.IGoogleAuthAangCallbacks"

internal class AangHooks(
    val symbols: Map<String, String>,
    private val context: Field,
    private val bridges: Map<String, Method>
) {
    fun install() {
        for ((name, method) in bridges) {
            val argument = if (name == "clearToken") STRING else OBJECT
            // iget と invoke のレジスタ番号は 4 ビット。引数が上位にある場合はローカルへ移す。
            val direct = method.locals + 1 <= 15
            val load = if (direct) "iget-object v0, p0, $context" else """
                move-object/from16 v0, p0
                iget-object v0, v0, $context
                move-object/from16 v1, p1
            """.trimIndent()
            val request = if (direct) "p1" else "v1"
            mutable(method).addInstructions(0, """
                $load
                invoke-static {v0, $request}, Lapp/antigravitypatch/AangBridge;->$name($CONTEXT$argument)$OBJECT
                move-result-object v0
                if-eqz v0, :original
                check-cast v0, ${method.returnType}
                return-object v0
                :original
                nop
            """.trimIndent())
        }
    }
}

internal fun resolveAang(): AangHooks {
    val client = anchoredClass("google_auth_api_client")
    val parent = classDefBy(checkNotNull(client.superclass))
    val context = parent.publicField(parent.instanceFields.single { it.type == CONTEXT })
    fun operation(id: Int, argument: String? = null, anchor: String? = null) = client.methods.single { method ->
        !method.isStatic && method.parameterTypes.size == 1 &&
            (argument == null || method.params.single() == argument) &&
            (anchor == null || method.hasString(anchor)) &&
            method.implementation?.instructions?.any { it.intConstant == id } == true
    }.checkedInstance().also {
        check(it.params.single().startsWith('L') && it.locals >= 1) { it }
    }

    val accounts = operation(1676)
    val token = operation(1680, anchor = anchors("google_auth_get_token").single())
    val bridges = mapOf(
        "clearToken" to operation(1681, STRING),
        "fetchAppRestriction" to operation(1683),
        "getAccounts" to accounts,
        "getToken" to token,
        "hasCapabilities" to operation(1682)
    )
    check(bridges.values.toSet().size == bridges.size)
    val taskBase = bridges.values.map { it.returnType }.distinct().single()
    check(taskBase.startsWith('L'))
    classDefBy(taskBase)
    val task = anchoredClass("task_completion_impl")
    check(task.superclass == taskBase)
    task.constructor()
    val success = task.methods.single {
        !it.isStatic && it.name != "<init>" && it.signature("V", OBJECT)
    }.checkedInstance()
    val failure = task.methods.single {
        !it.isStatic && it.signature("V", EXCEPTION) && it.hasString("Exception must not be null")
    }.checkedInstance()

    val symbols = buildMap {
        put("taskClass", task.type.binaryName())
        put("taskSuccessMethod", success.name)
        put("taskFailureMethod", failure.name)
        putAll(exceptionSymbols(client))
        putAll(responseSymbols())
        putAll(requestSymbols(classDefBy(accounts.params.single()), classDefBy(token.params.single())))
    }
    return AangHooks(symbols, context, bridges)
}

private fun exceptionSymbols(client: ClassDef): Map<String, String> {
    val status = classDefBy(STATUS)
    val detail = status.methods.single {
        it.name == "<init>" && it.params.size == 4 &&
            it.params.take(3) == listOf("I", STRING, "Landroid/app/PendingIntent;") && it.params.last().startsWith('L')
    }.params.last()
    status.constructor("I", STRING, "Landroid/app/PendingIntent;", detail)
    classDefBy(detail)

    val exceptions = client.methods.filter {
        it.isStatic && it.returnType == "V" && it.params.take(2) == listOf(STATUS, OBJECT)
    }.flatMap { method ->
        method.code.filter { it.opcode == Opcode.INVOKE_DIRECT || it.opcode == Opcode.INVOKE_DIRECT_RANGE }
            .map { it.ref as MethodReference }
            .filter { it.name == "<init>" && it.signature("V", STATUS) }.map { it.definingClass }
    }.distinct().map { classDefBy(it) }
    check(exceptions.size == 2)
    for (exception in exceptions) {
        exception.constructor(STATUS)
        var parent = exception.superclass
        val visited = mutableSetOf<String>()
        while (parent != EXCEPTION) {
            check(parent != null && visited.add(parent)) { exception.type }
            parent = classDefBy(parent).superclass
        }
    }
    val recoverable = exceptions.single { owner ->
        owner.methods.any { !it.isStatic && it.signature("Landroid/content/Intent;") }
    }
    val regular = exceptions.single { it != recoverable }
    return mapOf(
        "statusClass" to status.type.binaryName(),
        "statusDetailClass" to detail.binaryName(),
        "recoverableExceptionClass" to recoverable.type.binaryName(),
        "authExceptionClass" to regular.type.binaryName()
    )
}

private fun responseSymbols(): Map<String, String> {
    val callbacks = classDefByStrings(CALLBACKS, StringComparisonType.EQUALS).single()
    // 複数のコールバックが同じ応答型を共有するため、型ごとに候補をまとめる。
    val responses = callbacks.methods.filter {
        !it.isStatic && it.returnType == "V" && it.params.size == 2 &&
            it.params.first() == STATUS && it.params.last().startsWith('L')
    }.map { it.params.last() }.distinct().map { classDefBy(it) }
    val accounts = responses.single { owner ->
        owner.methods.any { it.name == "<init>" && it.signature("V", LIST, LIST) }
    }
    accounts.constructor(LIST, LIST)
    val tokenConstructor = responses.flatMap { it.methods }.single { init ->
        init.name == "<init>" && init.params.size == 2 && init.params.first() == STRING &&
            classDefByOrNull(init.params.last())?.methods?.any {
                it.name == "<init>" && it.signature("V", LONG, LIST)
            } == true
    }
    val token = classDefBy(tokenConstructor.definingClass)
    val metadata = classDefBy(tokenConstructor.params.last())
    token.constructor(STRING, metadata.type)
    metadata.constructor(LONG, LIST)
    val data = classDefBy("Lcom/google/android/gms/auth/TokenData;")
    return mapOf(
        "accountsResponseClass" to accounts.type.binaryName(),
        "tokenResponseClass" to token.type.binaryName(),
        "tokenMetadataClass" to metadata.type.binaryName(),
        "expirationField" to data.publicField(data.instanceFields.single { it.type == LONG }).name,
        "grantedScopesField" to data.publicField(data.instanceFields.single { it.type == LIST }).name
    )
}

private fun requestSymbols(accounts: ClassDef, token: ClassDef): Map<String, String> {
    val account = anchoredClass("aang_account_model")
    account.constructor(STRING, STRING, STRING)
    val accountFields = account.parcelFields(setOf(3))
    val accountsFields = accounts.parcelFields(setOf(1, 4))
    val tokenFields = token.parcelFields((1..9).toSet())
    fun Map<Int, Field>.name(id: Int, type: String) = getValue(id).also { check(it.type == type) { it } }.name
    return mapOf(
        "googleAccountClass" to account.type.binaryName(),
        "accountNameField" to accountFields.name(3, STRING),
        "accountTypeField" to accountsFields.name(1, STRING),
        "includeRestrictedField" to accountsFields.name(4, "Z"),
        "tokenAccountField" to tokenFields.name(1, account.type),
        "accountIdField" to tokenFields.name(2, STRING),
        "oauthScopesField" to tokenFields.name(3, LIST),
        "webLoginUrlsField" to tokenFields.name(4, LIST),
        "clientScopesField" to tokenFields.name(5, LIST),
        "tokenIdsField" to tokenFields.name(6, LIST),
        "delegationTypeField" to tokenFields.name(7, "I"),
        "delegateeIdField" to tokenFields.name(8, STRING),
        "handleNotificationField" to tokenFields.name(9, "Z")
    )
}

/** SafeParcelable の書き込み引数から番号・値・受信側を追い、ヘッダー前の読み出しも拾う。 */
private fun ClassDef.parcelFields(required: Set<Int>): Map<Int, Field> {
    val write = methods.single { it.name == "writeToParcel" && it.signature("V", PARCEL, "I") }.checkedInstance()
    val body = write.code
    check(body.none { it is OffsetInstruction } && write.implementation!!.tryBlocks.isEmpty()) { write }
    val receiver = RegisterSource(write.locals)
    val parcel = RegisterSource(write.locals + 1)
    val calls = body.indices.filter {
        body[it].opcode == Opcode.INVOKE_STATIC || body[it].opcode == Opcode.INVOKE_STATIC_RANGE
    }
    fun source(index: Int, arg: Int) = body.source(index, body[index].arguments()[arg])
    val header = calls.single { index ->
        (body[index].ref as MethodReference).signature("I", PARCEL, "I") &&
            source(index, 0) == parcel && source(index, 1).instruction?.intConstant == 20293
    }
    val writer = (body[header].ref as MethodReference).definingClass
    val handle = body[header + 1]
    check(handle.opcode == Opcode.MOVE_RESULT)
    val end = calls.single { index ->
        val call = body[index].ref as MethodReference
        index > header && call.definingClass == writer && call.signature("V", PARCEL, "I") &&
            source(index, 0) == parcel && source(index, 1).instruction === handle
    }
    val fields = mutableMapOf<Int, Field>()
    for (index in calls.filter { it in (header + 1) until end }) {
        val call = body[index].ref as MethodReference
        if (call.params.take(2) != listOf(PARCEL, "I") || source(index, 0) != parcel) continue
        val id = checkNotNull(source(index, 1).instruction?.intConstant) { call }
        // 将来追加される番号のフィールドは拡張から参照しない。
        if (id !in required) continue
        check(call.definingClass == writer && call.returnType == "V" && call.params.size >= 3) { call }
        val read = checkNotNull(source(index, 2).instruction) { call }
        val ref = read.ref as FieldReference
        val opcode = when (ref.type) {
            "Z" -> Opcode.IGET_BOOLEAN
            "I" -> Opcode.IGET
            else -> Opcode.IGET_OBJECT
        }
        check(read.opcode == opcode && body.source(body.indexOf(read), (read as TwoRegisterInstruction).registerB) == receiver)
        check(call.params[2] == ref.type || (call.params[2] == "Landroid/os/Parcelable;" && ref.type.startsWith('L')))
        check(fields.put(id, publicField(ref)) == null) { "Duplicate parcel field $type #$id" }
    }
    check(fields.keys == required && fields.values.toSet().size == fields.size) { "Unexpected parcel fields: $type" }
    return fields
}
