package app.hagiahaya.patches.pepper.api

import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addPatchInterface

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/api/PepperApi;"

private const val CLIENT_INTERFACE = "Lapp/hagiahaya/extension/pepper/api/PepperApiInterface;"
private const val RESPONSE_INTERFACE = "Lapp/hagiahaya/extension/pepper/api/PepperResponseInterface;"

/**
 * Lets the extension make requests to the REST API of Pepper with the HTTP client of the app.
 * The obfuscated OkHttp client and response classes implement [CLIENT_INTERFACE] and
 * [RESPONSE_INTERFACE], respectively.
 */
internal val pepperApiPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "onCallCreated")

        val realCallClass = RealCallExecuteFingerprint.classDef
        val responseType = RealCallExecuteFingerprint.method.returnType
        val realCallConstructorMatch = RealCallConstructorFingerprint.match(realCallClass)
        val realCallConstructor = realCallConstructorMatch.method
        val (clientType, requestType) = realCallConstructor.parameterTypes.take(2).map { it.toString() }

        // Request(Builder builder)
        val requestConstructor = RequestFromBuilderConstructorFingerprint.match(classDefBy(requestType)).method
        val builderType = requestConstructor.parameterTypes.single().toString()

        // Request.Builder.url(String), which turns "ws:" and "wss:" into "http:" and "https:".
        val urlMethod = Fingerprint(
            definingClass = builderType,
            parameters = listOf("Ljava/lang/String;"),
            filters = listOf(
                string("wss:"),
            ),
        ).method

        // Request.Builder.header(String, String), which removes the headers of the name before adding it,
        // unlike addHeader(String, String), which R8 removes from some versions of the app.
        val headerMethod = Fingerprint(
            definingClass = builderType,
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            filters = listOf(
                // Headers.Builder.removeAll(String)
                methodCall(returnType = "V", parameters = listOf("Ljava/lang/String;")),
            ),
        ).method

        val responseConstructorMatch = ResponseConstructorFingerprint.match(classDefBy(responseType))
        val codeField = responseConstructorMatch.instructionMatches[0].fieldReference
        val bodyField = responseConstructorMatch.instructionMatches[3].fieldReference

        // Keep the client of the requests to the REST API.
        realCallConstructor.addInstruction(
            0,
            "invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->onCallCreated(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        // Let the extension build a request with the HTTP client, and send it.
        mutableClassDefBy(clientType).apply {
            addPatchInterface(
                CLIENT_INTERFACE,
                "patch_newRequest",
                """
                    new-instance v0, $builderType
                    invoke-direct { v0 }, $builderType-><init>()V
                    invoke-virtual { v0, p1 }, $builderType->${urlMethod.name}(Ljava/lang/String;)${urlMethod.returnType}
                    if-eqz p2, :build
                    invoke-virtual { v0, p2, p3 }, $builderType->${headerMethod.name}(Ljava/lang/String;Ljava/lang/String;)${headerMethod.returnType}
                    :build
                    new-instance v1, $requestType
                    invoke-direct { v1, v0 }, $requestType-><init>($builderType)V
                    return-object v1
                """
            )

            addPatchInterface(
                CLIENT_INTERFACE,
                "patch_execute",
                """
                    new-instance v0, ${realCallClass.type}
                    check-cast p1, $requestType
                    const/4 v1, 0x0
                    invoke-direct { v0, p0, p1, v1 }, ${realCallClass.type}-><init>(${clientType}${requestType}Z)V
                    invoke-virtual { v0 }, ${realCallClass.type}->execute()$responseType
                    move-result-object v0
                    return-object v0
                """
            )
        }

        // Let the extension read the code and the body of a response.
        mutableClassDefBy(responseType).apply {
            addPatchInterface(RESPONSE_INTERFACE, "patch_getResponseCode", codeField)

            addPatchInterface(
                RESPONSE_INTERFACE,
                "patch_getResponseBody",
                """
                    iget-object v0, p0, $responseType->${bodyField.name}:${bodyField.type}
                    if-nez v0, :body
                    const/4 v0, 0x0
                    return-object v0
                    :body
                    invoke-virtual { v0 }, ${bodyField.type}->string()Ljava/lang/String;
                    move-result-object v0
                    return-object v0
                """
            )
        }
    }
}
