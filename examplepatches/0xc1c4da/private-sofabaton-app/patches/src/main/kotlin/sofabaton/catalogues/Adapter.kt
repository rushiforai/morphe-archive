package sofabaton.catalogues

import app.morphe.patcher.patch.*
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.AccessFlags

internal const val GO = "Lcom/lzy/okgo/OkGo;"
internal const val REQUEST = "Lcom/lzy/okgo/request/base/Request;"
internal const val CALLBACK = "Lcom/lzy/okgo/callback/Callback;"
internal const val EXECUTE = "$REQUEST->execute($CALLBACK)V"
private const val RESPONSE = "Lcom/lzy/okgo/model/Response;"
private const val PROGRESS = "Lcom/lzy/okgo/model/Progress;"
private const val CONVERTER = "Lcom/lzy/okgo/convert/Converter;"
private const val CLIENT = "Lokhttp3/OkHttpClient;"
private const val BUILDER = "Lokhttp3/OkHttpClient\$Builder;"
private const val INTERCEPTOR = "Lokhttp3/Interceptor;"
private const val CHAIN = "Lokhttp3/Interceptor\$Chain;"
private const val HTTP_RESPONSE = "Lokhttp3/Response;"
private const val HTTP_REQUEST = "Lokhttp3/Request;"
private const val CALL = "Lokhttp3/Call;"

/**
 * Bind the host interfaces directly, after extension merge. The only register
 * names below belong to these new methods, never to existing host methods.
 */
internal fun bindAdapter() {
    val adapter = mutableClassDefBy(CAT)
    fun requireMethod(owner: String, signature: String) {
        classDefBy(owner).methods.filter { it.toString() == "$owner->$signature" }
            .unique("$owner->$signature")
    }
    requireMethod(CAT, "<init>(${OBJ}I)V")
    adapter.fields.filter { it.name == "delegate" && it.type == OBJ }.unique("$CAT delegate")
    requireMethod(GO, "getInstance()$GO")
    requireMethod(GO, "getOkHttpClient()$CLIENT")
    requireMethod(CLIENT, "newBuilder()$BUILDER")
    requireMethod(BUILDER, "addInterceptor($INTERCEPTOR)$BUILDER")
    requireMethod(BUILDER, "addNetworkInterceptor($INTERCEPTOR)$BUILDER")
    requireMethod(BUILDER, "build()$CLIENT")
    requireMethod(REQUEST, "client($CLIENT)$REQUEST")
    requireMethod(REQUEST, "execute($CALLBACK)V")
    requireMethod(INTERCEPTOR, "intercept($CHAIN)$HTTP_RESPONSE")
    requireMethod(CHAIN, "request()$HTTP_REQUEST")
    requireMethod(CHAIN, "proceed($HTTP_REQUEST)$HTTP_RESPONSE")
    requireMethod(RESPONSE, "getRawCall()$CALL")
    requireMethod(CALL, "isCanceled()Z")
    requireMethod(HTTP_RESPONSE, "close()V")
    requireMethod(CONVERTER, "convertResponse($HTTP_RESPONSE)$OBJ")
    check(CONVERTER in classDefBy(CALLBACK).interfaces)
    adapter.interfaces.addAll(listOf(INTERCEPTOR, CALLBACK))

    val flags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
    val args = listOf(REQUEST, CALLBACK)
    for ((suffix, type) in listOf("Ir" to 1, "Bt" to 3)) {
        adapter.addMethod("execute$suffix", flags, parameters = args, smali = """
            const/4 v0, $type
            invoke-static {p0, p1, v0}, $CAT->execute($REQUEST${CALLBACK}I)V
            return-void
        """)
    }
    // Use a per-request client so unrelated OkGo calls keep their normal policy.
    // Check both OkGo's fresh calls and OkHttp's internal follow-ups/redirects.
    adapter.addMethod("execute", flags, parameters = args + "I", smali = """
        new-instance v0, $CAT
        invoke-direct {v0, p1, p2}, $CAT-><init>(${OBJ}I)V
        invoke-virtual {v0}, $CAT->allowed()Z
        move-result v1
        if-eqz v1, :done
        invoke-static {}, $GO->getInstance()$GO
        move-result-object v1
        invoke-virtual {v1}, $GO->getOkHttpClient()$CLIENT
        move-result-object v1
        invoke-virtual {v1}, $CLIENT->newBuilder()$BUILDER
        move-result-object v1
        invoke-virtual {v1, v0}, $BUILDER->addInterceptor($INTERCEPTOR)$BUILDER
        invoke-virtual {v1, v0}, $BUILDER->addNetworkInterceptor($INTERCEPTOR)$BUILDER
        invoke-virtual {v1}, $BUILDER->build()$CLIENT
        move-result-object v1
        invoke-virtual {p0, v1}, $REQUEST->client($CLIENT)$REQUEST
        invoke-virtual {p0, v0}, $EXECUTE
        :done
        return-void
    """)
    adapter.addMethod("intercept", returnType = HTTP_RESPONSE, parameters = listOf(CHAIN), smali = """
        invoke-virtual {p0}, $CAT->checkAttempt()V
        invoke-interface {p1}, $CHAIN->request()$HTTP_REQUEST
        move-result-object v0
        invoke-interface {p1, v0}, $CHAIN->proceed($HTTP_REQUEST)$HTTP_RESPONSE
        move-result-object v0
        return-object v0
    """)
    adapter.addMethod("convertResponse", returnType = OBJ, parameters = listOf(HTTP_RESPONSE), smali = """
        invoke-virtual {p0}, $CAT->allowed()Z
        move-result v0
        if-nez v0, :convert
        invoke-virtual {p1}, $HTTP_RESPONSE->close()V
        invoke-virtual {p0}, $CAT->checkAttempt()V
        :convert
        iget-object v0, p0, $CAT->delegate:$OBJ
        check-cast v0, $CONVERTER
        invoke-interface {v0, p1}, $CONVERTER->convertResponse($HTTP_RESPONSE)$OBJ
        move-result-object v0
        return-object v0
    """)
    val callbacks = mapOf(
        "onSuccess" to RESPONSE, "onCacheSuccess" to RESPONSE, "onError" to RESPONSE,
        "onStart" to REQUEST, "onFinish" to "", "downloadProgress" to PROGRESS, "uploadProgress" to PROGRESS,
    )
    check(classDefBy(CALLBACK).methods.count() == callbacks.size) { "Catalogues: changed OkGo callback interface" }
    for ((name, parameter) in callbacks) {
        requireMethod(CALLBACK, "$name($parameter)V")
        val operands = if (parameter.isEmpty()) "v0" else "v0, p1"
        val cancellation = if (parameter != RESPONSE) "" else """
            if-eqz p1, :deliver
            invoke-virtual {p1}, $RESPONSE->getRawCall()$CALL
            move-result-object v0
            if-eqz v0, :deliver
            invoke-interface {v0}, $CALL->isCanceled()Z
            move-result v0
            if-eqz v0, :deliver
            invoke-virtual {p0}, $CAT->cancel()V
            return-void
            :deliver
        """
        adapter.addMethod(name, parameters = listOf(parameter).filter { it.isNotEmpty() }, smali = """
            $cancellation
            invoke-virtual {p0}, $CAT->allowed()Z
            move-result v0
            if-eqz v0, :done
            iget-object v0, p0, $CAT->delegate:$OBJ
            check-cast v0, $CALLBACK
            invoke-interface {$operands}, $CALLBACK->$name($parameter)V
            :done
            return-void
        """)
    }
}
