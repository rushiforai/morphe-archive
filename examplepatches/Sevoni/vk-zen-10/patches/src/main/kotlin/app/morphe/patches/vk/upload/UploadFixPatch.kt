package app.morphe.patches.vk.upload

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vk.shared.Constants.COMPATIBILITY_VK

private const val EXTENSION_CLASS = "Lapp/morphe/extension/vk/upload/UploadFix;"

internal object UploadEntityWriteToFingerprint : Fingerprint(
    definingClass = "Lxsna/p661;",
    name = "writeTo",
    returnType = "V",
    parameters = listOf("Lxsna/sga;")
)

internal object UploadEntityContentLengthFingerprint : Fingerprint(
    definingClass = "Lxsna/p661;",
    name = "contentLength",
    returnType = "J",
    parameters = emptyList()
)

internal object FilePartWriteToFingerprint : Fingerprint(
    definingClass = "Lxsna/vhx;",
    name = "writeTo",
    returnType = "V",
    parameters = listOf("Lxsna/sga;")
)

internal object FullFileContentLengthFingerprint : Fingerprint(
    definingClass = "Lxsna/wgx;",
    name = "contentLength",
    returnType = "J",
    parameters = emptyList()
)

internal object OkHttpClientNewCallFingerprint : Fingerprint(
    definingClass = "Lokhttp3/o;",
    name = "a",
    returnType = "Lokhttp3/d;",
    parameters = listOf("Lokhttp3/p;")
)

internal object FileFullRequestBodyIsDuplexFingerprint : Fingerprint(
    definingClass = "Lxsna/wgx;",
    name = "isDuplex",
    returnType = "Z",
    parameters = emptyList()
)

internal object FileFullRequestBodyWriteToFingerprint : Fingerprint(
    definingClass = "Lxsna/wgx;",
    name = "writeTo",
    returnType = "V",
    parameters = listOf("Lxsna/sga;")
)

internal object HttpExecutorInterceptorFingerprint : Fingerprint(
    definingClass = "Lxsna/us20;",
    name = "intercept",
    returnType = "Lokhttp3/u;",
    parameters = listOf("Lokhttp3/Interceptor\$a;")
)

/**
 * Fixes VK 10.0 file uploads:
 * - streams upload RequestBodies to EOF with a 64 KB buffer (VK's UploadEntity and
 *   FilePartRequestBody stop reading when InputStream.available() returns 0, truncating the body);
 * - resolves content:// sizes through AssetFileDescriptor / OpenableColumns.SIZE / byte count;
 * - bypasses VK's Knet/Cronet HTTP/2 path for upload requests and sends them through OkHttp
 *   over HTTP/1.1 (without "Connection: close", which makes VK's upload frontend reject the
 *   multipart body with no_file_no_tmp_dir).
 */
@Suppress("unused")
val uploadFixPatch = bytecodePatch(
    name = "Fix file upload hang",
    description = "Fixes VK 10.0 file uploads hanging or failing: streams upload bodies to EOF, " +
        "resolves content:// file sizes, bypasses the Knet/Cronet HTTP/2 upload path and sends " +
        "uploads through OkHttp over HTTP/1.1 without Connection: close.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK)

    extendWith("extensions/extension.mpe")

    execute {
        UploadEntityWriteToFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->p661WriteTo(Ljava/lang/Object;Ljava/lang/Object;)V
                    return-void
                """
            )
        }

        UploadEntityContentLengthFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->p661ContentLength(Ljava/lang/Object;)J
                    move-result-wide v0
                    return-wide v0
                """
            )
        }

        FilePartWriteToFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->filePartWriteTo(Ljava/lang/Object;Ljava/lang/Object;)V
                    return-void
                """
            )
        }

        FullFileContentLengthFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->fullFileContentLength(Ljava/lang/Object;)J
                    move-result-wide v0
                    return-wide v0
                """
            )
        }

        // FileFullRequestBody is fully synchronous; marking it duplex leaves HTTP/1.1 unsupported
        // and keeps the HTTP/2 stream open waiting for END_STREAM on some servers.
        FileFullRequestBodyIsDuplexFingerprint.method.apply {
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """
            )
        }

        // Stream the whole file until EOF through the upload sink (64 KB buffer).
        FileFullRequestBodyWriteToFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->wgxWriteTo(Ljava/lang/Object;Ljava/lang/Object;)V
                    return-void
                """
            )
        }

        // For upload requests only: force HTTP/1.1 (no ALPN h2). Note: do NOT add
        // "Connection: close" here - VK's upload frontend (kittenx) drops the multipart body and
        // returns {"error":"no_file_no_tmp_dir"} when that header is present.
        OkHttpClientNewCallFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->prepareUploadRequest(Ljava/lang/Object;Ljava/lang/Object;)V
                """
            )
        }

        // VK's HttpExecutorInterceptor routes OkHttp requests through Knet/Cronet (knet.routed=true),
        // which bypasses the OkHttp HTTP/1.1 hardening above. Let upload requests continue through
        // OkHttp instead.
        HttpExecutorInterceptorFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->shouldBypassHttpExecutor(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :cond_http_executor
                    invoke-interface { p1 }, Lokhttp3/Interceptor${'$'}a;->request()Lokhttp3/p;
                    move-result-object v0
                    invoke-interface { p1, v0 }, Lokhttp3/Interceptor${'$'}a;->a(Lokhttp3/p;)Lokhttp3/u;
                    move-result-object v0
                    return-object v0
                    :cond_http_executor
                """
            )
        }
    }
}
