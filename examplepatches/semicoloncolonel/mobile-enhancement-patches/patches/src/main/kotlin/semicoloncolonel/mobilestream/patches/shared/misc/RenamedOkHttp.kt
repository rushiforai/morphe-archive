package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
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
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// ─────────────────────────────────────────────────────────────────────────────
// Lets an extension interceptor run in an app that keeps OkHttp's class names
// but renames its methods, and renames okio (JustWatch 26.51.2).
//
// The extension is compiled against OkHttp's public API, so its calls would
// fail with NoSuchMethodError there. Each call the interceptors make is matched
// to the app's own method by what the method takes, returns, and does, never by
// its letter, and the extension's calls are pointed at it. A method that is not
// found exactly once fails the patch.
//
// It does nothing in an app that keeps the names, and running it twice is safe:
// the second run finds no call left under its public name.
// ─────────────────────────────────────────────────────────────────────────────

private const val OK = "Lokhttp3/"
private const val BUFFER = "Lokio/Buffer;"
private const val STRING = "Ljava/lang/String;"
private const val MEDIA_TYPE = "${OK}MediaType;"
private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/"
private const val INTERCEPTOR = "${OK}Interceptor;"
private const val CHAIN = "${OK}Interceptor\$Chain;"
private const val RESPONSE = "${OK}Response;"

private val Method.types get() = parameterTypes.map { it.toString() }
private val Method.code: List<Instruction> get() = implementation?.instructions?.toList().orEmpty()
private val Method.isStatic get() = AccessFlags.STATIC.isSet(accessFlags)
private val Instruction.methodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.fieldReference get() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun MethodReference.descriptor() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** The field a plain getter returns, or null when the method does anything else. */
private fun Method.gotField(): String? {
    val code = code
    if (code.size != 2 || code[0].opcode != Opcode.IGET_OBJECT || code[1].opcode != Opcode.RETURN_OBJECT) return null
    return code[0].fieldReference?.name
}

private class OkHttpNames(private val context: BytecodePatchContext) {
    private fun methods(type: String): List<Method> =
        context.classDefByOrNull(type)?.methods?.toList() ?: throw PatchException("$type not found")

    private fun find(type: String, what: String, parameters: List<String>, returnType: String, test: (Method) -> Boolean = { true }): String {
        val found = methods(type).filter {
            !it.isStatic && it.types == parameters && it.returnType == returnType && it.name != "toString" && test(it)
        }
        return found.singleOrNull()?.name ?: throw PatchException("OkHttp $what in $type: expected 1 method, found ${found.size}")
    }

    /** A getter. OkHttp keeps a deprecated twin of each, so all of them must read the same field. */
    private fun getter(type: String, what: String, returnType: String, field: String? = null): String {
        val found = methods(type).filter { !it.isStatic && it.types.isEmpty() && it.returnType == returnType && it.gotField() != null }
            .filter { field == null || it.gotField() == field }
        if (found.map { it.gotField() }.distinct().size != 1) throw PatchException("OkHttp $what in $type not found")
        return found.first().name
    }

    /** The field HttpUrl's constructor stores its fourth parameter, the host, in. */
    private fun hostField(): String {
        val init = methods("${OK}HttpUrl;").singleOrNull {
            it.name == "<init>" && it.types.take(5) == listOf(STRING, STRING, STRING, STRING, "I")
        } ?: throw PatchException("OkHttp HttpUrl constructor not found")
        val self = init.implementation!!.registerCount - init.types.sumOf { (if (it == "J" || it == "D") 2 else 1).toInt() } - 1
        return init.code.firstNotNullOfOrNull {
            if (it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == self + 4) it.fieldReference?.name else null
        } ?: throw PatchException("OkHttp HttpUrl host field not found")
    }

    private val sink = methods("${OK}RequestBody;").filter {
        !it.isStatic && it.returnType == "V" && it.types.size == 1 && AccessFlags.ABSTRACT.isSet(it.accessFlags)
    }.singleOrNull() ?: throw PatchException("OkHttp RequestBody.writeTo not found")

    /** okio.Buffer: the class that can be written to, cloned, and made with no arguments. */
    val buffer: String = run {
        val found = mutableListOf<String>()
        context.classDefForEach { classDef ->
            if (sink.types.single() in classDef.interfaces && "Ljava/lang/Cloneable;" in classDef.interfaces &&
                classDef.methods.any { it.name == "<init>" && it.parameterTypes.isEmpty() }
            ) found += classDef.type
        }
        found.singleOrNull() ?: throw PatchException("okio Buffer: expected 1 class, found ${found.size}")
    }

    val intercept = find(INTERCEPTOR, "intercept", listOf(CHAIN), RESPONSE)

    /** Each public descriptor the interceptors use, and the app's own. */
    val renamed: Map<String, String> = buildMap {
        fun add(type: String, name: String, signature: String, actual: String) = put("$type->$name$signature", "$type->$actual$signature")
        val request = "${OK}Request;"
        val requestBuilder = "${OK}Request\$Builder;"
        val requestBody = "${OK}RequestBody;"
        val responseBuilder = "${OK}Response\$Builder;"
        val responseBody = "${OK}ResponseBody;"
        val clientBuilder = "${OK}OkHttpClient\$Builder;"
        val url = "${OK}HttpUrl;"

        // OkHttpClient reads the application interceptors before the network ones.
        val interceptors = methods("${OK}OkHttpClient;").single { it.name == "<init>" && it.types == listOf(clientBuilder) }
            .code.firstNotNullOfOrNull { instruction ->
                instruction.methodReference?.takeIf { it.definingClass == clientBuilder && it.returnType == "Ljava/util/List;" }?.name
            } ?: throw PatchException("OkHttp interceptors list not found")
        add(clientBuilder, "interceptors", "()Ljava/util/List;", interceptors)

        add(CHAIN, "request", "()$request", find(CHAIN, "request", listOf(), request))
        add(CHAIN, "proceed", "($request)$RESPONSE", find(CHAIN, "proceed", listOf(request), RESPONSE))

        add(request, "url", "()$url", getter(request, "url", url))
        add(request, "body", "()$requestBody", getter(request, "body", requestBody))
        add(request, "method", "()$STRING", getter(request, "method", STRING))
        add(request, "newBuilder", "()$requestBuilder", find(request, "newBuilder", listOf(), requestBuilder))
        add(requestBuilder, "post", "($requestBody)$requestBuilder", find(requestBuilder, "post", listOf(requestBody), requestBuilder))
        add(requestBuilder, "build", "()$request", find(requestBuilder, "build", listOf(), request))
        add(url, "host", "()$STRING", getter(url, "host", STRING, hostField()))

        add(requestBody, "contentLength", "()J", find(requestBody, "contentLength", listOf(), "J"))
        add(requestBody, "contentType", "()$MEDIA_TYPE", find(requestBody, "contentType", listOf(), MEDIA_TYPE))
        put("$requestBody->writeTo(Lokio/BufferedSink;)V", "$requestBody->${sink.name}(${sink.types.single()})V")

        add(RESPONSE, "body", "()$responseBody", getter(RESPONSE, "body", responseBody))
        add(RESPONSE, "newBuilder", "()$responseBuilder", find(RESPONSE, "newBuilder", listOf(), responseBuilder))
        add(RESPONSE, "header", "($STRING)$STRING", find(RESPONSE, "header", listOf(STRING), STRING))
        // isRedirect has the same signature. This one compares with 200 and 300.
        add(RESPONSE, "isSuccessful", "()Z", find(RESPONSE, "isSuccessful", listOf(), "Z") { method ->
            method.code.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.containsAll(listOf(200, 300)) ||
                method.code.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.containsAll(listOf(200, 299))
        })
        add(responseBuilder, "body", "($responseBody)$responseBuilder", find(responseBuilder, "body", listOf(responseBody), responseBuilder))
        add(responseBuilder, "build", "()$RESPONSE", find(responseBuilder, "build", listOf(), RESPONSE))
        // message(String) has the same signature. This one changes the headers.
        add(responseBuilder, "removeHeader", "($STRING)$responseBuilder", find(responseBuilder, "removeHeader", listOf(STRING), responseBuilder) { method ->
            method.code.any { it.methodReference?.definingClass == "${OK}Headers\$Builder;" }
        })
        add(responseBody, "contentType", "()$MEDIA_TYPE", find(responseBody, "contentType", listOf(), MEDIA_TYPE))
        add(responseBody, "string", "()$STRING", find(responseBody, "string", listOf(), STRING))

        put("$BUFFER-><init>()V", "$buffer-><init>()V")
        // readUtf8Line has the same signature. This one decodes with a charset.
        put("$BUFFER->readUtf8()$STRING", "$buffer->" + find(buffer, "readUtf8", listOf(), STRING) { method ->
            method.code.any { it.methodReference?.parameterTypes?.map { p -> p.toString() } == listOf("J", "Ljava/nio/charset/Charset;") }
        } + "()$STRING")

        listOf(requestBody, responseBody).forEach { put("$it->create($STRING$MEDIA_TYPE)$it", "$it->$CREATE($STRING$MEDIA_TYPE)$it") }
    }

    /**
     * The static create(String, MediaType) that R8 left only on the companion
     * object, put back on the class under a name of its own.
     */
    fun restoreCreate(type: String) {
        val classDef = context.mutableClassDefBy(type)
        if (classDef.methods.any { it.name == CREATE }) return
        val companion = type.dropLast(1) + "\$Companion;"
        val field = classDef.fields.singleOrNull { it.type == companion } ?: throw PatchException("$companion field not found")
        val create = find(companion, "create", listOf(STRING, MEDIA_TYPE), type)
        val method = ImmutableMethod(
            type, CREATE,
            listOf(ImmutableMethodParameter(STRING, null, null), ImmutableMethodParameter(MEDIA_TYPE, null, null)),
            type, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(3),
        ).toMutable()
        method.addInstructions(
            0,
            """
                sget-object v0, $type->${field.name}:$companion
                invoke-virtual { v0, p0, p1 }, $companion->$create($STRING$MEDIA_TYPE)$type
                move-result-object v0
                return-object v0
            """,
        )
        classDef.methods.add(method)
    }

    private companion object {
        const val CREATE = "mspCreate"
    }
}

/** Points the extension's OkHttp and okio calls at the app's renamed methods. */
internal fun BytecodePatchContext.bridgeRenamedOkHttp() {
    if (missingMethods(OKHTTP_JSON_FILTER_API).isEmpty()) return

    val names = OkHttpNames(this)
    listOf("${OK}RequestBody;", "${OK}ResponseBody;").forEach(names::restoreCreate)

    fun Instruction.isOldBuffer() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type == BUFFER
    fun Instruction.renamed() = methodReference?.let { names.renamed[it.descriptor()] }

    val targets = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION) &&
            (INTERCEPTOR in classDef.interfaces || classDef.methods.any { m -> m.code.any { it.isOldBuffer() || it.renamed() != null } })
        ) targets += classDef.type
    }
    targets.forEach { type ->
        val classDef = mutableClassDefBy(type)
        classDef.methods.forEach { method ->
            method.code.forEachIndexed { index, instruction ->
                if (instruction.opcode == Opcode.NEW_INSTANCE && instruction.isOldBuffer()) {
                    method.replaceInstruction(index, "new-instance v${(instruction as OneRegisterInstruction).registerA}, ${names.buffer}")
                }
                val target = instruction.renamed() ?: return@forEachIndexed
                val registers = when (instruction) {
                    is FiveRegisterInstruction -> with(instruction) {
                        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).joinToString { "v$it" }
                    }
                    is RegisterRangeInstruction -> "v${instruction.startRegister} .. v${instruction.startRegister + instruction.registerCount - 1}"
                    else -> throw PatchException("Unexpected call to ${instruction.methodReference}")
                }
                method.replaceInstruction(index, "${instruction.opcode.name} { $registers }, $target")
            }
        }

        // OkHttp calls the interceptor by its renamed method.
        if (INTERCEPTOR in classDef.interfaces && classDef.methods.none { it.name == names.intercept && it.types == listOf(CHAIN) }) {
            val bridge = ImmutableMethod(
                type, names.intercept, listOf(ImmutableMethodParameter(CHAIN, null, null)), RESPONSE,
                AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(2),
            ).toMutable()
            bridge.addInstructions(
                0,
                """
                    invoke-virtual { p0, p1 }, $type->intercept($CHAIN)$RESPONSE
                    move-result-object p0
                    return-object p0
                """,
            )
            classDef.methods.add(bridge)
        }
    }
}
