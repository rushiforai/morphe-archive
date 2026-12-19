package app.dabrogost.patches.twitch.common

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.proxy.OkHttpResolver
import app.dabrogost.patches.twitch.proxy.OkHttpSymbols
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val GQL_EXT_PKG = "Lapp/dabrogost/extension/twitch/gql/"
private const val WEBSOCKET_MODULE_TYPE = "Lcom/facebook/react/modules/websocket/WebSocketModule;"

internal fun BytecodePatchContext.enableGqlFilterFlag(getterName: String) {
    val configClass = mutableClassDefBy("${GQL_EXT_PKG}GqlFeedFilterConfig;")
    replaceMethodBody(
        targetClass = configClass,
        methodName = getterName,
        localsCount = 1,
        smaliBody = """
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
    )
}

internal val twitchGqlFilterBasePatch = bytecodePatch {
    compatibleWith(TWITCH_COMPATIBILITY)
    extendWith("extensions/twitch.mpe")

    execute {
        val s = OkHttpResolver.resolve(this)
        patchGqlFilterBridge(s)
        patchGqlFilterInterceptor(s)
        installGqlFilterOnOkHttp(s)
        hookRnFeedPreloadHolder()
        hookRnWebSocketTextMessage()
    }
}

private fun BytecodePatchContext.patchGqlFilterBridge(s: OkHttpSymbols) {
    val bridge = mutableClassDefBy("${GQL_EXT_PKG}MorpheGqlFilterBridge;")

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawChainRequest",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.chainImplType}
            iget-object v0, p0, ${s.chainRequestField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawChainProceed",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.chainImplType}
            check-cast p1, ${s.requestType}
            invoke-virtual {p0, p1}, ${s.chainProceedMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestUrl",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            iget-object v0, p0, ${s.requestUrlField.ref()}
            invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestMethod",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            iget-object v0, p0, ${s.requestMethodField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestHeader",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            iget-object v0, p0, ${s.requestHeadersField.ref()}
            invoke-virtual {v0, p1}, ${s.headersGetMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestBody",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            iget-object v0, p0, ${s.requestBodyField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawReadRequestBodyBytes",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestBodyType}
            new-instance v0, ${s.okioBufferType}
            invoke-direct {v0}, ${s.okioBufferInitOwner}-><init>()V
            invoke-virtual {p0, v0}, ${s.requestBodyWriteToMethod.ref()}
            invoke-virtual {v0}, ${s.okioBufferReadByteArrayMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawNewRequestBuilder",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestType}
            invoke-virtual {p0}, ${s.requestNewBuilderMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetRequestBuilderHeaders",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestBuilderType}
            iget-object v0, p0, ${s.requestBuilderHeadersField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawRemoveHeader",
        localsCount = 0,
        smaliBody = """
            check-cast p0, ${s.headersBuilderType}
            invoke-virtual {p0, p1}, ${s.headersBuilderRemoveAllMethod.ref()}
            return-void
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawBuildRequest",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.requestBuilderType}
            invoke-virtual {p0}, ${s.requestBuilderBuildMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseCode",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseType}
            iget v0, p0, ${s.responseCodeField.ref()}
            return v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseHeader",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseType}
            iget-object v0, p0, ${s.responseHeadersField.ref()}
            invoke-virtual {v0, p1}, ${s.headersGetMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseBody",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseType}
            iget-object v0, p0, ${s.responseBodyField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawReadResponseBodyBytes",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseBodyType}
            invoke-virtual {p0}, ${s.responseBodyBytesMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseBodyContentType",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseBodyType}
            invoke-virtual {p0}, ${s.responseBodyContentTypeMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawCreateResponseBody",
        localsCount = 1,
        smaliBody = """
            check-cast p1, ${s.mediaTypeType}
            invoke-static {p0, p1}, ${s.responseBodyCreateBytesMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawNewResponseBuilder",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseType}
            invoke-virtual {p0}, ${s.responseNewBuilderMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawGetResponseBuilderHeaders",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseBuilderType}
            iget-object v0, p0, ${s.responseBuilderHeadersField.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawSetResponseBuilderBody",
        localsCount = 0,
        smaliBody = """
            check-cast p0, ${s.responseBuilderType}
            check-cast p1, ${s.responseBodyType}
            iput-object p1, p0, ${s.responseBuilderBodyField.ref()}
            return-void
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawBuildResponse",
        localsCount = 1,
        smaliBody = """
            check-cast p0, ${s.responseBuilderType}
            invoke-virtual {p0}, ${s.responseBuilderBuildMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawBuildEmpty204Response",
        localsCount = 2,
        smaliBody = """
            check-cast p0, ${s.requestType}
            check-cast p1, ${s.responseBodyType}
            new-instance v0, ${s.responseBuilderType}
            invoke-direct {v0}, ${s.responseBuilderType}-><init>()V
            iput-object p0, v0, ${s.responseBuilderRequestField.ref()}
            sget-object v1, ${s.protocolHttp11Field.ref()}
            iput-object v1, v0, ${s.responseBuilderProtocolField.ref()}
            const/16 v1, 0xcc
            iput v1, v0, ${s.responseBuilderCodeField.ref()}
            const-string v1, "No Content"
            iput-object v1, v0, ${s.responseBuilderMessageField.ref()}
            iput-object p1, v0, ${s.responseBuilderBodyField.ref()}
            invoke-virtual {v0}, ${s.responseBuilderBuildMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawCreateMediaType",
        localsCount = 2,
        smaliBody = """
            const/4 v0, 0x0
            new-array v1, v0, [Ljava/lang/String;
            new-instance v0, ${s.mediaTypeType}
            invoke-direct {v0, p0, p1, p2, v1}, ${s.mediaTypeCtor.ref()}
            return-object v0
        """.trimIndent(),
    )

    replaceMethodBody(
        targetClass = bridge,
        methodName = "rawBuildSyntheticResponse",
        localsCount = 2,
        smaliBody = """
            check-cast p0, ${s.requestType}
            check-cast p1, ${s.responseBodyType}
            new-instance v0, ${s.responseBuilderType}
            invoke-direct {v0}, ${s.responseBuilderType}-><init>()V
            iput-object p0, v0, ${s.responseBuilderRequestField.ref()}
            sget-object v1, ${s.protocolHttp11Field.ref()}
            iput-object v1, v0, ${s.responseBuilderProtocolField.ref()}
            iput p2, v0, ${s.responseBuilderCodeField.ref()}
            iput-object p3, v0, ${s.responseBuilderMessageField.ref()}
            iput-object p1, v0, ${s.responseBuilderBodyField.ref()}
            invoke-virtual {v0}, ${s.responseBuilderBuildMethod.ref()}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.patchGqlFilterInterceptor(s: OkHttpSymbols) {
    val cls = mutableClassDefBy("${GQL_EXT_PKG}MorpheGqlFilterInterceptor;")
    if (s.interceptorInterfaceType !in cls.interfaces) {
        cls.interfaces.add(s.interceptorInterfaceType)
    }
    addHelperMethod(
        targetClass = cls,
        name = s.interceptorInterceptMethodName,
        paramTypes = listOf(s.chainInterfaceType),
        returnType = s.responseType,
        accessFlags = AccessFlags.PUBLIC.value,
        localsCount = 1,
        smaliBody = """
            invoke-virtual {p0, p1}, ${cls.type}->interceptImpl(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, ${s.responseType}
            return-object v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.installGqlFilterOnOkHttp(s: OkHttpSymbols) {
    addHelperMethod(
        targetClass = s.okHttpClientClass,
        name = "morpheInstallGqlFilter",
        paramTypes = listOf(s.okHttpBuilderType),
        returnType = "V",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        localsCount = 1,
        smaliBody = """
            iget-object v0, p0, ${s.builderInterceptorsField.ref()}
            invoke-static {v0}, ${GQL_EXT_PKG}MorpheGqlFilterHooks;->installOnBuilder(Ljava/util/List;)V
            return-void
        """.trimIndent(),
    )
    val firstInsn = s.okHttpClientCtor.instructions.firstOrNull()
        ?: throw PatchException("Empty OkHttpClient.<init>(Builder)")
    if (firstInsn.opcode != Opcode.INVOKE_DIRECT) {
        throw PatchException("Unexpected first instruction in OkHttpClient.<init>: ${firstInsn.opcode}")
    }
    s.okHttpClientCtor.addInstructions(
        1,
        "invoke-static/range {p1 .. p1}, ${s.okHttpClientType}->morpheInstallGqlFilter(${s.okHttpBuilderType})V",
    )
}

private fun BytecodePatchContext.hookRnFeedPreloadHolder() {
    val holder = mutableClassDefByOrNull(
        "Ltv/twitch/android/feature/discovery/feed/rn/feed/TwitchRNFeedPreloadHolder;",
    ) ?: throw PatchException("TwitchRNFeedPreloadHolder not found")

    // Filter consumeIfReady() result right after casting Deferred.getCompleted() to String.
    val consumeIfReady = holder.methods.firstOrNull {
        it.name == "consumeIfReady" && it.parameters.isEmpty() && it.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("TwitchRNFeedPreloadHolder.consumeIfReady() not found")
    val consumeCastIdx = consumeIfReady.instructions.indexOfLast { ins ->
        ins.opcode == Opcode.CHECK_CAST &&
            ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Ljava/lang/String;"
    }
    if (consumeCastIdx < 0) {
        throw PatchException("String check-cast not found in TwitchRNFeedPreloadHolder.consumeIfReady()")
    }
    val consumeReg = (consumeIfReady.instructions[consumeCastIdx] as OneRegisterInstruction).registerA
    consumeIfReady.addInstructions(
        consumeCastIdx + 1,
        """
        invoke-static/range {v$consumeReg .. v$consumeReg}, ${GQL_EXT_PKG}GqlFeedFilter;->filterPreloadedFeedJson(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v$consumeReg
        """.trimIndent(),
    )

    // Filter awaitPreload(...) result right after casting Deferred.await() to String.
    val awaitPreload = holder.methods.firstOrNull {
        it.name == "awaitPreload" && it.parameters.size == 1 && it.returnType == "Ljava/lang/Object;"
    } ?: throw PatchException("TwitchRNFeedPreloadHolder.awaitPreload() not found")
    val awaitCastIdx = awaitPreload.indexOfFirstInsn("String check-cast in awaitPreload") { ins ->
        ins.opcode == Opcode.CHECK_CAST &&
            ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Ljava/lang/String;"
    }
    val awaitReg = (awaitPreload.instructions[awaitCastIdx] as OneRegisterInstruction).registerA
    awaitPreload.addInstructions(
        awaitCastIdx + 1,
        """
        invoke-static/range {v$awaitReg .. v$awaitReg}, ${GQL_EXT_PKG}GqlFeedFilter;->filterPreloadedFeedJson(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v$awaitReg
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookRnWebSocketTextMessage() {
    val wsListenerClass = findSingleClass("React Native WebSocket text message listener") { cls ->
        cls.methods.any { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameters.size == 2 &&
                m.parameters[1].type == "Ljava/lang/String;" &&
                m.constStrings().let { strs ->
                    "websocketMessage" in strs && "text" in strs && "data" in strs
                } &&
                m.implementation?.instructions?.any { ins ->
                    ins.methodRef()?.let {
                        it.definingClass == WEBSOCKET_MODULE_TYPE &&
                            (it.name == "sendEvent" || it.name == "access\$sendEvent")
                    } == true
                } == true
        }
    }
    val onTextMessage = wsListenerClass.methods.first { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameters.size == 2 &&
            m.parameters[1].type == "Ljava/lang/String;" &&
            m.constStrings().let { strs ->
                "websocketMessage" in strs && "text" in strs && "data" in strs
            }
    }
    onTextMessage.addInstructions(
        0,
        """
        invoke-static {p2}, ${GQL_EXT_PKG}MorpheGqlFilterHooks;->onWebSocketTextMessage(Ljava/lang/String;)Ljava/lang/String;
        move-result-object p2
        if-nez p2, :allow_ws_msg
        return-void
        :allow_ws_msg
        nop
        """.trimIndent(),
    )
}
