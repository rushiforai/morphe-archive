package app.bensonheimer.patches.schoolplanner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val FOLDERS = "Lapp/bensonheimer/backup/WebDavFolders;"
private const val CLIENT = "Lokhttp3/OkHttpClient;"
private const val BUILDER = "Lokhttp3/OkHttpClient\$Builder;"
private const val REQUEST = "Lokhttp3/Request\$Builder;"
private const val BODY = "Lokhttp3/RequestBody;"
private const val CALLBACK = "Lokhttp3/Callback;"
private const val CALL = "Lokhttp3/Call;"
private const val RESPONSE = "Lokhttp3/Response;"
private const val URL = "Ljava/net/URL;"
private const val STRING = "Ljava/lang/String;"

// Android's HttpsURLConnection rejects PROPFIND. Use build 720's own OkHttp
// with an independent client, no interceptors, cookies or redirected requests.
internal fun addWebDavFolders() {
    val builder = Fingerprint(
        definingClass = BUILDER, name = "q", returnType = "Z",
        filters = listOf(fieldAccess(BUILDER, "h", "Z", Opcode.IGET_BOOLEAN))
    ).match().classDef
    Fingerprint(
        definingClass = CLIENT, name = "<init>", parameters = listOf(BUILDER),
        filters = listOf(methodCall(BUILDER, "q"), fieldAccess(CLIENT, "A", "Z", Opcode.IPUT_BOOLEAN))
    ).match()
    Fingerprint(
        definingClass = CLIENT, name = "t", returnType = "Z",
        filters = listOf(fieldAccess(CLIENT, "A", "Z", Opcode.IGET_BOOLEAN))
    ).match()
    Fingerprint(
        definingClass = "Lokhttp3/internal/http/RetryAndFollowUpInterceptor;", name = "b",
        filters = listOf(methodCall(CLIENT, "t"))
    ).match()
    Fingerprint(definingClass = REQUEST, name = "g", parameters = listOf(STRING, BODY)).match()
    Fingerprint(definingClass = "Lso/g;", name = "a1", returnType = "Ljava/io/InputStream;").match()

    // Reuse connections between listings. Credentials are set on individual requests.
    builder.fields.add(MutableField(ImmutableField(BUILDER, "webDavClient", CLIENT,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.VOLATILE.value, null, null, null)))
    // R8 removed the followRedirects setter. Only touch this freshly created builder.
    builder.addMethod("listWebDavFolders", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
        parameters = listOf(URL, STRING, STRING, CALLBACK), smali = """
        const/4 v1, 0x0
        sget-object v0, $BUILDER->webDavClient:$CLIENT
        if-nez v0, :request
        new-instance v0, $BUILDER
        invoke-direct {v0}, $BUILDER-><init>()V
        iput-boolean v1, v0, $BUILDER->h:Z
        const/16 v2, 0x7530
        invoke-virtual {v0, v2}, $BUILDER->J(I)V
        invoke-virtual {v0}, $BUILDER->b()$CLIENT
        move-result-object v0
        sput-object v0, $BUILDER->webDavClient:$CLIENT
        :request
        new-instance v2, $REQUEST
        invoke-direct {v2}, $REQUEST-><init>()V
        invoke-virtual {v2, p0}, $REQUEST->p($URL)$REQUEST
        const-string v3, "Authorization"
        invoke-virtual {v2, v3, p1}, $REQUEST->e($STRING$STRING)$REQUEST
        const-string v3, "Depth"
        const-string v4, "1"
        invoke-virtual {v2, v3, v4}, $REQUEST->e($STRING$STRING)$REQUEST
        const-string v3, "Content-Type"
        const-string v4, "application/xml; charset=utf-8"
        invoke-virtual {v2, v3, v4}, $REQUEST->e($STRING$STRING)$REQUEST
        invoke-static {v1, p2}, $BODY->c(Lokhttp3/MediaType;$STRING)$BODY
        move-result-object v1
        const-string v3, "PROPFIND"
        invoke-virtual {v2, v3, v1}, $REQUEST->g($STRING$BODY)$REQUEST
        invoke-virtual {v2}, $REQUEST->b()Lokhttp3/Request;
        move-result-object v2
        invoke-virtual {v0, v2}, $CLIENT->a(Lokhttp3/Request;)$CALL
        move-result-object v0
        invoke-interface {v0, p3}, $CALL->B($CALLBACK)V
        return-void
    """)

    val request = Fingerprint(definingClass = FOLDERS, name = "request", parameters = listOf(URL, STRING, STRING)).match()
    request.classDef.interfaces.add(CALLBACK)
    request.method.addInstructions(0, """
        invoke-static {p1, p2, p3, p0}, $BUILDER->listWebDavFolders($URL$STRING$STRING$CALLBACK)V
        return-void
    """)
    request.classDef.addMethod("a", parameters = listOf(CALL, "Ljava/io/IOException;"), smali = """
        invoke-virtual {p0}, $FOLDERS->failed()V
        return-void
    """)
    request.classDef.addMethod("b", parameters = listOf(CALL, RESPONSE), smali = """
        invoke-virtual {p2}, $RESPONSE->B()I
        move-result v0
        invoke-virtual {p2}, $RESPONSE->b()Lokhttp3/ResponseBody;
        move-result-object v1
        invoke-virtual {v1}, Lokhttp3/ResponseBody;->E()Lso/g;
        move-result-object v1
        invoke-interface {v1}, Lso/g;->a1()Ljava/io/InputStream;
        move-result-object v1
        invoke-virtual {p0, v0, v1}, $FOLDERS->response(ILjava/io/InputStream;)V
        return-void
    """)
}
