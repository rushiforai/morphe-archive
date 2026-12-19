package app.dabrogost.patches.twitch.proxy

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal enum class ByteArrayBodyArg {
    MEDIA_TYPE,
    BYTES,
    BYTE_COUNT,
    ZERO_OFFSET,
}

internal data class OkHttpSymbols(
    val twitchAppClass: MutableClass,
    val twitchAppOnCreate: MutableMethod,
    val androidxFragmentType: String,
    val settingsListClass: MutableClass,
    val settingsListSectionMethod: MutableMethod,
    val settingsListRowMethod: Method,
    val okHttpClientType: String,
    val okHttpClientClass: MutableClass,
    val okHttpClientCtor: MutableMethod,
    val okHttpBuilderType: String,
    val builderProxySelectorField: Field,
    val builderInterceptorsField: Field,
    val builderNetworkInterceptorsField: Field,
    val builderConnectionPoolField: Field,
    val connectionPoolWrapperType: String,
    val connectionPoolDelegateField: Field,
    val realConnectionPoolType: String,
    val realConnectionPoolConnectionsField: Field,
    val realConnectionType: String,
    val realConnectionClass: MutableClass,
    val realConnectionConnectSocket: MutableMethod,
    val connectSocketCallIndex: Int,
    val connectSocketRegister: Int,
    val socksSocketNewIndex: Int,
    val socksSocketInitIndex: Int,
    val socksSocketRegister: Int,
    val socksProxyRegister: Int,
    val realConnectionCreateTunnel: MutableMethod,
    val tunnelBuildRequestCallIndex: Int,
    val tunnelBuilderRegister: Int,
    val realConnectionRouteField: Field,
    val realConnectionRawSocketField: Field,
    val realConnectionSocketField: Field,
    val realConnectionCallsField: Field,
    val realConnectionNoNewExchangesMethod: Method,
    val realConnectionIsEligibleMethod: MutableMethod,
    val realConnectionStartHttp2Method: MutableMethod,
    val addressType: String,
    val addressUrlField: Field,
    val httpUrlHostField: Field,
    val routeType: String,
    val routeProxyField: Field,
    val interceptorInterfaceType: String,
    val interceptorInterceptMethodName: String,
    val chainInterfaceType: String,
    val chainImplType: String,
    val chainCtor: Method,
    val chainProceedMethod: Method,
    val chainCallField: Field,
    val chainInterceptorsField: Field,
    val chainIndexField: Field,
    val chainExchangeField: Field,
    val chainRequestField: Field,
    val chainConnectTimeoutField: Field,
    val chainReadTimeoutField: Field,
    val chainWriteTimeoutField: Field,
    val realCallType: String,
    val realCallCanceledField: Field,
    val requestType: String,
    val requestUrlField: Field,
    val requestMethodField: Field,
    val requestHeadersField: Field,
    val requestBodyField: Field,
    val requestNewBuilderMethod: Method,
    val requestBuilderType: String,
    val requestBuilderHeadersField: Field,
    val requestBuilderHeaderMethod: Method,
    val requestBuilderMethodBodyMethod: Method,
    val requestBuilderBuildMethod: Method,
    val headersType: String,
    val headersGetMethod: Method,
    val headersBuilderType: String,
    val headersBuilderRemoveAllMethod: Method,
    val requestBodyType: String,
    val requestBodyContentTypeMethod: Method,
    val requestBodyWriteToMethod: Method,
    val byteArrayRequestBodyType: String,
    val byteArrayRequestBodyCtor: Method,
    val byteArrayRequestBodyArgOrder: List<ByteArrayBodyArg>,
    val mediaTypeType: String,
    val mediaTypeCtor: Method,
    val bufferedSinkType: String,
    val okioBufferType: String,
    val okioBufferInitOwner: String,
    val okioBufferReadByteArrayMethod: Method,
    val responseType: String,
    val responseCodeField: Field,
    val responseHeadersField: Field,
    val responseBodyField: Field,
    val responseNewBuilderMethod: Method,
    val responseCloseMethod: Method,
    val responseBuilderType: String,
    val responseBuilderRequestField: Field,
    val responseBuilderProtocolField: Field,
    val responseBuilderCodeField: Field,
    val responseBuilderMessageField: Field,
    val responseBuilderHeadersField: Field,
    val responseBuilderBodyField: Field,
    val responseBuilderBuildMethod: Method,
    val protocolHttp11Field: Field,
    val responseBodyType: String,
    val responseBodyBytesMethod: Method,
    val responseBodyContentTypeMethod: Method,
    val responseBodyCreateBytesMethod: Method,
)

internal object OkHttpResolver {

    fun resolve(context: BytecodePatchContext): OkHttpSymbols {
        val twitchAppClass = context.mutableClassDefByOrNull("Ltv/twitch/android/app/consumer/TwitchApplication;")
            ?: throw PatchException("TwitchApplication class not found")
        val twitchAppOnCreate = twitchAppClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameters.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("TwitchApplication.onCreate()V not found")

        val androidxFragmentType = resolveAndroidxFragmentType(context)

        // Dynamically locate Twitch's Compose Settings row renderer and account section
        // (e.g., Lc4f;->F/K on 32.1.0, Lljd;->r/t on 32.3.0).
        val (settingsListClass, settingsListRowMethod, settingsListSectionMethod) =
            resolveSettingsCompose(context)

        val okHttpCtorMatch: Match
        val createTunnelMatch: Match
        val connectSocketMatch: Match
        val proceedMatch: Match
        with(context) {
            okHttpCtorMatch = okHttpClientCtorFingerprint.matchOrNull()
                ?: throw PatchException("Failed to match OkHttpClient.<init>(Builder)")
            createTunnelMatch = realConnectionCreateTunnelFingerprint.matchOrNull()
                ?: throw PatchException("Failed to match RealConnection.createTunnel")
            connectSocketMatch = realConnectionConnectSocketFingerprint.matchOrNull()
                ?: throw PatchException("Failed to match RealConnection.connectSocket")
            proceedMatch = realInterceptorChainProceedFingerprint.matchOrNull()
                ?: throw PatchException("Failed to match RealInterceptorChain.proceed")
        }

        val okHttpClientClass = okHttpCtorMatch.classDef
        val okHttpClientType = okHttpClientClass.type
        val okHttpClientCtor = okHttpCtorMatch.method
        val okHttpBuilderType = okHttpClientCtor.parameters.singleOrNull()?.type
            ?: throw PatchException("Unexpected OkHttpClient.<init> params: ${okHttpClientCtor.parameters}")
        val okHttpBuilderDef = context.classDefBy(okHttpBuilderType)

        // Interceptors & ProxySelector on OkHttpClient.Builder
        val builderProxySelectorField = okHttpBuilderDef.fields.singleOrNull {
            it.type == "Ljava/net/ProxySelector;"
        } ?: throw PatchException("ProxySelector field not found on $okHttpBuilderType")

        val copiedArrayListFields = findCopiedArrayListFieldsInClientCtor(
            okHttpClientCtor,
            okHttpBuilderType,
            okHttpBuilderDef,
        )
        val builderInterceptorsField = copiedArrayListFields.first
        val builderNetworkInterceptorsField = copiedArrayListFields.second

        // RealConnection & pool / route types
        val realConnectionClass = connectSocketMatch.classDef
        val realConnectionType = realConnectionClass.type
        if (createTunnelMatch.classDef.type != realConnectionType) {
            throw PatchException(
                "createTunnel ($createTunnelMatch) and connectSocket ($connectSocketMatch) disagree on RealConnection class",
            )
        }
        val realConnCtor = realConnectionClass.methods.firstOrNull {
            AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) && it.parameters.size == 2
        } ?: throw PatchException("RealConnection(Pool, Route) ctor not found on $realConnectionType")

        val poolParamType = realConnCtor.parameters[0].type
        val routeParamType = realConnCtor.parameters[1].type
        val realConnectionPoolDef = context.classDefBy(poolParamType)
        val realConnectionPoolType = realConnectionPoolDef.type
        val realConnectionPoolConnectionsField = realConnectionPoolDef.fields.singleOrNull {
            it.type == "Ljava/util/concurrent/ConcurrentLinkedQueue;"
        } ?: throw PatchException("ConcurrentLinkedQueue field not found on $realConnectionPoolType")

        val routeDef = context.classDefBy(routeParamType)
        val routeType = routeDef.type
        val routeProxyField = routeDef.fields.singleOrNull {
            it.type == "Ljava/net/Proxy;"
        } ?: throw PatchException("Proxy field not found on $routeType")

        // ConnectionPool wrapper field on OkHttpClient.Builder (e.g., bq90.a -> uhw)
        val (builderConnectionPoolField, connectionPoolDelegateField) =
            resolveBuilderConnectionPoolField(context, okHttpBuilderDef, realConnectionPoolType)
        val connectionPoolWrapperType = builderConnectionPoolField.type

        // RealConnection fields & methods
        val realConnectionRouteField = realConnectionClass.fields.singleOrNull {
            it.type == routeType
        } ?: throw PatchException("Route field not found on $realConnectionType")

        val realConnectionConnectSocket = connectSocketMatch.method
        val connectSocketHook = inspectConnectSocket(realConnectionConnectSocket, realConnectionType)
        val rawSocketFieldRef = connectSocketHook.rawSocketField
        val realConnectionRawSocketField = realConnectionClass.fields.firstOrNull {
            it.name == rawSocketFieldRef.name && it.type == rawSocketFieldRef.type
        } ?: throw PatchException("Resolved rawSocket field ${rawSocketFieldRef.name} not found on $realConnectionType")

        val realConnectionSocketField = realConnectionClass.fields.singleOrNull {
            it.type == "Ljava/net/Socket;" && it.name != realConnectionRawSocketField.name
        } ?: throw PatchException("Secondary Socket field not found on $realConnectionType")

        val realConnectionCallsField = realConnectionClass.fields.singleOrNull {
            it.type == "Ljava/util/ArrayList;"
        } ?: throw PatchException("Calls ArrayList field not found on $realConnectionType")

        val realConnectionNoNewExchangesMethod = realConnectionClass.methods.firstOrNull { m ->
            !AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameters.isEmpty() &&
                m.returnType == "V" &&
                (AccessFlags.SYNCHRONIZED.isSet(m.accessFlags) ||
                    AccessFlags.DECLARED_SYNCHRONIZED.isSet(m.accessFlags)) &&
                setsBooleanFieldTrue(m)
        } ?: throw PatchException("noNewExchanges() method not found on $realConnectionType")

        val realConnectionIsEligibleMethod = realConnectionClass.methods.singleOrNull { m ->
            !AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameters.size == 2 &&
                m.parameters[1].type == "Ljava/util/List;" &&
                m.returnType == "Z"
        } ?: throw PatchException("isEligible(Address, List)Z method not found on $realConnectionType")
        val addressType = realConnectionIsEligibleMethod.parameters[0].type

        val realConnectionStartHttp2Method = realConnectionClass.methods.singleOrNull { m ->
            !AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameters.size == 1 &&
                m.parameters[0].type == "I" &&
                m.returnType == "V"
        } ?: throw PatchException("startHttp2(I)V method not found on $realConnectionType")

        // RealInterceptorChain.proceed & Response/Interceptor types
        val chainImplDef = proceedMatch.classDef
        val chainImplType = chainImplDef.type
        val chainProceedMethod = proceedMatch.method
        val requestType = chainProceedMethod.parameters.singleOrNull()?.type
            ?: throw PatchException("Unexpected chain.proceed params: ${chainProceedMethod.parameters}")
        val responseType = chainProceedMethod.returnType
        val chainRequestField = chainImplDef.fields.singleOrNull { it.type == requestType }
            ?: throw PatchException("Request field not found on $chainImplType")
        val chainLayout = inspectChainLayout(context, chainImplDef, chainRequestField)

        val (interceptorInterfaceType, interceptorMethodName, chainInterfaceType, responseBodyField) =
            inspectChainProceed(chainProceedMethod, responseType)
        val responseBodyType = responseBodyField.type

        // RequestBuilder / Headers / HeadersBuilder from RealConnection.createTunnel
        val realConnectionCreateTunnel = createTunnelMatch.method
        val tunnelInfo = inspectCreateTunnel(
            realConnectionCreateTunnel,
            requestType,
        )
        val requestBuilderType = tunnelInfo.requestBuilderType
        val requestBuilderHeaderMethod = tunnelInfo.requestBuilderHeaderMethod
        val requestBuilderMethodBodyMethod = tunnelInfo.requestBuilderMethodBodyMethod
        val requestBuilderBuildMethod = tunnelInfo.requestBuilderBuildMethod
        val requestBodyType = tunnelInfo.requestBodyType
        val headersBuilderType = tunnelInfo.headersBuilderType
        val headersBuilderRemoveAllMethod = tunnelInfo.headersBuilderRemoveAllMethod
        val headersType = tunnelInfo.headersType

        // Request class members
        val requestDef = context.classDefBy(requestType)
        val requestMethodField = requestDef.fields.singleOrNull { it.type == "Ljava/lang/String;" }
            ?: throw PatchException("Method String field not found on $requestType")
        val requestHeadersField = requestDef.fields.singleOrNull { it.type == headersType }
            ?: throw PatchException("Headers field not found on $requestType")
        val requestBodyField = requestDef.fields.singleOrNull { it.type == requestBodyType }
            ?: throw PatchException("Body field not found on $requestType")
        val requestUrlField = requestDef.fields.firstOrNull { fld ->
            fld.type.startsWith("L") &&
                fld.type != "Ljava/lang/String;" &&
                fld.type != "Ljava/util/Map;" &&
                fld.type != headersType &&
                fld.type != requestBodyType &&
                hasUriMethod(context.classDefByOrNull(fld.type))
        } ?: throw PatchException("HttpUrl field not found on $requestType")
        val (addressUrlField, httpUrlHostField) = resolveAddressHostFields(
            context,
            realConnectionIsEligibleMethod,
            addressType,
            requestUrlField.type,
        )
        val requestNewBuilderMethod = requestDef.methods.singleOrNull {
            !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                it.parameters.isEmpty() &&
                it.returnType == requestBuilderType
        } ?: throw PatchException("Request.newBuilder() not found on $requestType")

        val requestBuilderHeadersField = findRequestBuilderHeadersField(
            requestNewBuilderMethod,
            headersType,
            headersBuilderType,
            requestBuilderType,
        )

        val headersDef = context.classDefBy(headersType)
        val headersGetMethod = headersDef.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameters.size == 1 &&
                it.parameters[0].type == "Ljava/lang/String;" &&
                it.returnType == "Ljava/lang/String;"
        } ?: throw PatchException("Headers.get(String)String not found on $headersType")

        // RequestBody, MediaType, BufferedSink, okio.Buffer, ByteArray RequestBody
        val requestBodyDef = context.classDefBy(requestBodyType)
        val requestBodyWriteToMethod = requestBodyDef.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                it.parameters.size == 1 &&
                it.returnType == "V" &&
                it.parameters[0].type != "Ljava/lang/Object;"
        } ?: throw PatchException("RequestBody.writeTo not found on $requestBodyType")
        val bufferedSinkType = requestBodyWriteToMethod.parameters[0].type

        val requestBodyContentTypeMethod = requestBodyDef.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                it.parameters.isEmpty() &&
                it.returnType.startsWith("L") &&
                it.returnType != "Ljava/lang/Object;"
        } ?: throw PatchException("RequestBody.contentType() not found on $requestBodyType")
        val mediaTypeType = requestBodyContentTypeMethod.returnType
        val mediaTypeDef = context.classDefBy(mediaTypeType)
        val mediaTypeCtor = mediaTypeDef.methods.firstOrNull {
            AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                it.parameters.size == 4 &&
                it.parameters[0].type == "Ljava/lang/String;" &&
                it.parameters[1].type == "Ljava/lang/String;" &&
                it.parameters[2].type == "Ljava/lang/String;" &&
                it.parameters[3].type == "[Ljava/lang/String;"
        } ?: throw PatchException("MediaType.<init>(String, String, String, String[]) not found on $mediaTypeType")

        val byteArrayBodyInfo = findByteArrayRequestBody(
            context,
            requestBodyDef,
            requestBodyType,
            mediaTypeType,
        )
        val byteArrayRequestBodyType = byteArrayBodyInfo.first
        val byteArrayRequestBodyCtor = byteArrayBodyInfo.second
        val byteArrayRequestBodyArgOrder = byteArrayBodyInfo.third

        val okioBufferDef = findOkioBufferClass(context, bufferedSinkType)
        val okioBufferType = okioBufferDef.type
        val okioBufferInitOwner = if (okioBufferDef.methods.any {
                AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) && it.parameters.isEmpty()
            }
        ) {
            okioBufferType
        } else {
            okioBufferDef.superclass ?: "Ljava/lang/Object;"
        }
        val okioBufferReadByteArrayMethod = okioBufferDef.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameters.isEmpty() &&
                it.returnType == "[B"
        } ?: throw PatchException("Buffer.readByteArray()[B not found on $okioBufferType")

        // Response / Response.Builder / ResponseBody
        val responseDef = context.classDefBy(responseType)
        val responseCodeField = responseDef.fields.singleOrNull { it.type == "I" }
            ?: throw PatchException("Response.code int field not found on $responseType")
        val responseHeadersField = responseDef.fields.singleOrNull { it.type == headersType }
            ?: throw PatchException("Response.headers field not found on $responseType")
        val responseCloseMethod = responseDef.methods.singleOrNull {
            it.name == "close" && it.parameters.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Response.close() not found on $responseType")
        val responseNewBuilderMethod = responseDef.methods.singleOrNull {
            !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                it.parameters.isEmpty() &&
                it.returnType != "Ljava/lang/String;" &&
                it.returnType != responseType &&
                it.returnType.startsWith("L") &&
                context.classDefByOrNull(it.returnType)?.fields?.any { f ->
                    f.type == headersBuilderType
                } == true
        } ?: throw PatchException("Response.newBuilder() not found on $responseType")
        val responseBuilderType = responseNewBuilderMethod.returnType
        val responseBuilderDef = context.classDefBy(responseBuilderType)
        val responseBuilderRequestField = responseBuilderDef.fields.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == requestType
        } ?: throw PatchException("Response.Builder.request field not found on $responseBuilderType")
        val responseBuilderCodeField = responseBuilderDef.fields.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I"
        } ?: throw PatchException("Response.Builder.code field not found on $responseBuilderType")
        val responseBuilderMessageField = responseBuilderDef.fields.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/String;"
        } ?: throw PatchException("Response.Builder.message field not found on $responseBuilderType")
        val (responseBuilderProtocolField, protocolHttp11Field) = responseBuilderDef.fields
            .asSequence()
            .filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type.startsWith("L") }
            .mapNotNull { fld ->
                val enumDef = context.classDefByOrNull(fld.type) ?: return@mapNotNull null
                if (!AccessFlags.ENUM.isSet(enumDef.accessFlags)) return@mapNotNull null
                val http11ByName = enumDef.fields.firstOrNull {
                    AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.type == enumDef.type &&
                        it.name == "HTTP_1_1"
                }
                val http11 = http11ByName ?: run {
                    val clinit = enumDef.methods.firstOrNull { it.name == "<clinit>" }
                        ?: return@mapNotNull null
                    val insns = clinit.implementation?.instructions?.toList() ?: return@mapNotNull null
                    var sawHttp11 = false
                    var foundFieldName: String? = null
                    for (ins in insns) {
                        if (ins.opcode == Opcode.CONST_STRING &&
                            ((ins as ReferenceInstruction).reference as? StringReference)?.string == "http/1.1"
                        ) {
                            sawHttp11 = true
                        } else if (sawHttp11 && ins.opcode == Opcode.SPUT_OBJECT) {
                            val fRef = (ins as ReferenceInstruction).reference as? FieldReference
                            if (fRef != null && fRef.definingClass == enumDef.type && fRef.type == enumDef.type) {
                                foundFieldName = fRef.name
                                break
                            }
                        }
                    }
                    enumDef.fields.firstOrNull {
                        AccessFlags.STATIC.isSet(it.accessFlags) &&
                            it.type == enumDef.type &&
                            it.name == foundFieldName
                    }
                } ?: return@mapNotNull null
                fld to http11
            }
            .singleOrNull()
            ?: throw PatchException("Response.Builder.protocol / Protocol.HTTP_1_1 not found on $responseBuilderType")
        val responseBuilderHeadersField = responseBuilderDef.fields.singleOrNull {
            it.type == headersBuilderType
        } ?: throw PatchException("Response.Builder.headers field not found on $responseBuilderType")
        val responseBuilderBodyField = responseBuilderDef.fields.singleOrNull {
            it.type == responseBodyType
        } ?: throw PatchException("Response.Builder.body field not found on $responseBuilderType")
        val responseBuilderBuildMethod = responseBuilderDef.methods.singleOrNull {
            !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameters.isEmpty() &&
                it.returnType == responseType
        } ?: throw PatchException("Response.Builder.build() not found on $responseBuilderType")

        val responseBodyDef = context.classDefBy(responseBodyType)
        val responseBodyBytesMethod = responseBodyDef.methods.firstOrNull {
            it.name == "bytes" && it.parameters.isEmpty() && it.returnType == "[B"
        } ?: responseBodyDef.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameters.isEmpty() &&
                it.returnType == "[B"
        } ?: throw PatchException("ResponseBody.bytes()[B not found on $responseBodyType")

        val responseBodyContentTypeMethod = responseBodyDef.methods.firstOrNull {
            it.name == "contentType" && it.parameters.isEmpty() && it.returnType == mediaTypeType
        } ?: responseBodyDef.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameters.isEmpty() &&
                it.returnType == mediaTypeType
        } ?: throw PatchException("ResponseBody.contentType() not found on $responseBodyType")

        val responseBodyCreateBytesMethod = responseBodyDef.methods.firstOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == responseBodyType &&
                it.parameters.size == 2 &&
                it.parameters[0].type == "[B" &&
                it.parameters[1].type == mediaTypeType
        } ?: throw PatchException("ResponseBody.create(byte[], MediaType) not found on $responseBodyType")

        return OkHttpSymbols(
            twitchAppClass = twitchAppClass,
            twitchAppOnCreate = twitchAppOnCreate,
            androidxFragmentType = androidxFragmentType,
            settingsListClass = settingsListClass,
            settingsListSectionMethod = settingsListSectionMethod,
            settingsListRowMethod = settingsListRowMethod,
            okHttpClientType = okHttpClientType,
            okHttpClientClass = okHttpClientClass,
            okHttpClientCtor = okHttpClientCtor,
            okHttpBuilderType = okHttpBuilderType,
            builderProxySelectorField = builderProxySelectorField,
            builderInterceptorsField = builderInterceptorsField,
            builderNetworkInterceptorsField = builderNetworkInterceptorsField,
            builderConnectionPoolField = builderConnectionPoolField,
            connectionPoolWrapperType = connectionPoolWrapperType,
            connectionPoolDelegateField = connectionPoolDelegateField,
            realConnectionPoolType = realConnectionPoolType,
            realConnectionPoolConnectionsField = realConnectionPoolConnectionsField,
            realConnectionType = realConnectionType,
            realConnectionClass = realConnectionClass,
            realConnectionConnectSocket = realConnectionConnectSocket,
            connectSocketCallIndex = connectSocketHook.callIndex,
            connectSocketRegister = connectSocketHook.socketRegister,
            socksSocketNewIndex = connectSocketHook.socksSocketNewIndex,
            socksSocketInitIndex = connectSocketHook.socksSocketInitIndex,
            socksSocketRegister = connectSocketHook.socksSocketRegister,
            socksProxyRegister = connectSocketHook.socksProxyRegister,
            realConnectionCreateTunnel = realConnectionCreateTunnel,
            tunnelBuildRequestCallIndex = tunnelInfo.buildRequestCallIndex,
            tunnelBuilderRegister = tunnelInfo.builderRegister,
            realConnectionRouteField = realConnectionRouteField,
            realConnectionRawSocketField = realConnectionRawSocketField,
            realConnectionSocketField = realConnectionSocketField,
            realConnectionCallsField = realConnectionCallsField,
            realConnectionNoNewExchangesMethod = realConnectionNoNewExchangesMethod,
            realConnectionIsEligibleMethod = realConnectionIsEligibleMethod,
            realConnectionStartHttp2Method = realConnectionStartHttp2Method,
            addressType = addressType,
            addressUrlField = addressUrlField,
            httpUrlHostField = httpUrlHostField,
            routeType = routeType,
            routeProxyField = routeProxyField,
            interceptorInterfaceType = interceptorInterfaceType,
            interceptorInterceptMethodName = interceptorMethodName,
            chainInterfaceType = chainInterfaceType,
            chainImplType = chainImplType,
            chainCtor = chainLayout.ctor,
            chainProceedMethod = chainProceedMethod,
            chainCallField = chainLayout.callField,
            chainInterceptorsField = chainLayout.interceptorsField,
            chainIndexField = chainLayout.indexField,
            chainExchangeField = chainLayout.exchangeField,
            chainRequestField = chainRequestField,
            chainConnectTimeoutField = chainLayout.connectTimeoutField,
            chainReadTimeoutField = chainLayout.readTimeoutField,
            chainWriteTimeoutField = chainLayout.writeTimeoutField,
            realCallType = chainLayout.realCallType,
            realCallCanceledField = chainLayout.realCallCanceledField,
            requestType = requestType,
            requestUrlField = requestUrlField,
            requestMethodField = requestMethodField,
            requestHeadersField = requestHeadersField,
            requestBodyField = requestBodyField,
            requestNewBuilderMethod = requestNewBuilderMethod,
            requestBuilderType = requestBuilderType,
            requestBuilderHeadersField = requestBuilderHeadersField,
            requestBuilderHeaderMethod = requestBuilderHeaderMethod,
            requestBuilderMethodBodyMethod = requestBuilderMethodBodyMethod,
            requestBuilderBuildMethod = requestBuilderBuildMethod,
            headersType = headersType,
            headersGetMethod = headersGetMethod,
            headersBuilderType = headersBuilderType,
            headersBuilderRemoveAllMethod = headersBuilderRemoveAllMethod,
            requestBodyType = requestBodyType,
            requestBodyContentTypeMethod = requestBodyContentTypeMethod,
            requestBodyWriteToMethod = requestBodyWriteToMethod,
            byteArrayRequestBodyType = byteArrayRequestBodyType,
            byteArrayRequestBodyCtor = byteArrayRequestBodyCtor,
            byteArrayRequestBodyArgOrder = byteArrayRequestBodyArgOrder,
            mediaTypeType = mediaTypeType,
            mediaTypeCtor = mediaTypeCtor,
            bufferedSinkType = bufferedSinkType,
            okioBufferType = okioBufferType,
            okioBufferInitOwner = okioBufferInitOwner,
            okioBufferReadByteArrayMethod = okioBufferReadByteArrayMethod,
            responseType = responseType,
            responseCodeField = responseCodeField,
            responseHeadersField = responseHeadersField,
            responseBodyField = responseBodyField,
            responseNewBuilderMethod = responseNewBuilderMethod,
            responseCloseMethod = responseCloseMethod,
            responseBuilderType = responseBuilderType,
            responseBuilderRequestField = responseBuilderRequestField,
            responseBuilderProtocolField = responseBuilderProtocolField,
            responseBuilderCodeField = responseBuilderCodeField,
            responseBuilderMessageField = responseBuilderMessageField,
            responseBuilderHeadersField = responseBuilderHeadersField,
            responseBuilderBodyField = responseBuilderBodyField,
            responseBuilderBuildMethod = responseBuilderBuildMethod,
            protocolHttp11Field = protocolHttp11Field,
            responseBodyType = responseBodyType,
            responseBodyBytesMethod = responseBodyBytesMethod,
            responseBodyContentTypeMethod = responseBodyContentTypeMethod,
            responseBodyCreateBytesMethod = responseBodyCreateBytesMethod,
        )
    }

    private fun findCopiedArrayListFieldsInClientCtor(
        ctor: Method,
        builderType: String,
        builderDef: ClassDef,
    ): Pair<Field, Field> {
        val builderListFields = builderDef.fields
            .filter { it.type == "Ljava/util/ArrayList;" }
            .associateBy { it.name }
        if (builderListFields.size != 2) {
            throw PatchException(
                "Expected 2 ArrayList fields on $builderType, found ${builderListFields.keys}",
            )
        }
        val orderedReads = mutableListOf<Field>()
        val insns = ctor.implementation?.instructions ?: emptyList()
        for (ins in insns) {
            if (ins.opcode == Opcode.IGET_OBJECT) {
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (ref.definingClass == builderType && ref.type == "Ljava/util/ArrayList;") {
                    val fld = builderListFields[ref.name]
                    if (fld != null && orderedReads.none { it.name == fld.name }) {
                        orderedReads += fld
                    }
                }
            }
        }
        if (orderedReads.size != 2) {
            throw PatchException(
                "Expected OkHttpClient.<init> to copy 2 ArrayList fields from $builderType, found $orderedReads",
            )
        }
        return orderedReads[0] to orderedReads[1]
    }

    private fun resolveBuilderConnectionPoolField(
        context: BytecodePatchContext,
        builderDef: ClassDef,
        realConnectionPoolType: String,
    ): Pair<Field, Field> {
        for (fld in builderDef.fields) {
            if (!fld.type.startsWith("L") ||
                fld.type.startsWith("Ljava/") ||
                fld.type.startsWith("Ljavax/")
            ) {
                continue
            }
            val candidateDef = context.classDefByOrNull(fld.type) ?: continue
            val objectFields = candidateDef.fields.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/Object;"
            }
            if (objectFields.isEmpty()) continue
            for (ctor in candidateDef.methods) {
                if (!AccessFlags.CONSTRUCTOR.isSet(ctor.accessFlags)) continue
                val insns = ctor.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val ref = (insns[i] as? ReferenceInstruction)?.reference as? TypeReference
                    if (insns[i].opcode == Opcode.NEW_INSTANCE && ref?.type == realConnectionPoolType) {
                        for (j in i + 1 until minOf(i + 20, insns.size)) {
                            if (insns[j].opcode == Opcode.IPUT_OBJECT) {
                                val fRef = (insns[j] as ReferenceInstruction).reference as FieldReference
                                if (fRef.definingClass == candidateDef.type) {
                                    val resolved = candidateDef.fields.firstOrNull {
                                        it.name == fRef.name && it.type == fRef.type
                                    } ?: continue
                                    return fld to resolved
                                }
                            }
                        }
                    }
                }
            }
        }
        throw PatchException(
            "Failed to resolve ConnectionPool wrapper field on ${builderDef.type} for $realConnectionPoolType",
        )
    }

    private data class ConnectSocketHook(
        val callIndex: Int,
        val socketRegister: Int,
        val rawSocketField: FieldReference,
        val socksSocketNewIndex: Int,
        val socksSocketInitIndex: Int,
        val socksSocketRegister: Int,
        val socksProxyRegister: Int,
    )

    private fun inspectConnectSocket(method: Method, realConnectionType: String): ConnectSocketHook {
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("No implementation for connectSocket")
        var rawSocketFieldRef: FieldReference? = null
        var socksSocketNewIndex = -1
        var socksSocketInitIndex = -1
        var socksSocketRegister = -1
        var socksProxyRegister = -1
        for (i in insns.indices) {
            val ins = insns[i]
            if (ins.opcode == Opcode.NEW_INSTANCE && i + 1 < insns.size && socksSocketNewIndex == -1) {
                val tRef = (ins as ReferenceInstruction).reference as? TypeReference
                val next = insns[i + 1]
                if (tRef?.type == "Ljava/net/Socket;" &&
                    (next.opcode == Opcode.INVOKE_DIRECT || next.opcode == Opcode.INVOKE_DIRECT_RANGE)
                ) {
                    val mRef = (next as ReferenceInstruction).reference as MethodReference
                    if (mRef.definingClass == "Ljava/net/Socket;" &&
                        mRef.name == "<init>" &&
                        mRef.parameterTypes.size == 1 &&
                        mRef.parameterTypes[0] == "Ljava/net/Proxy;"
                    ) {
                        val (sockReg, proxyReg) = when (next) {
                            is FiveRegisterInstruction -> next.registerC to next.registerD
                            is RegisterRangeInstruction -> next.startRegister to (next.startRegister + 1)
                            else -> throw PatchException("Unexpected Socket(Proxy) init instruction: $next")
                        }
                        socksSocketNewIndex = i
                        socksSocketInitIndex = i + 1
                        socksSocketRegister = sockReg
                        socksProxyRegister = proxyReg
                    }
                }
            }
            if (ins.opcode == Opcode.IPUT_OBJECT && rawSocketFieldRef == null) {
                val fRef = (ins as ReferenceInstruction).reference as FieldReference
                if (fRef.definingClass == realConnectionType && fRef.type == "Ljava/net/Socket;") {
                    rawSocketFieldRef = fRef
                }
            }
            if (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                val mRef = (ins as ReferenceInstruction).reference as MethodReference
                val params = mRef.parameterTypes
                if (mRef.returnType == "V" &&
                    params.size == 3 &&
                    params[0] == "Ljava/net/Socket;" &&
                    params[1] == "Ljava/net/InetSocketAddress;" &&
                    params[2] == "I"
                ) {
                    val sockReg = when (ins) {
                        is FiveRegisterInstruction -> ins.registerD
                        is RegisterRangeInstruction -> ins.startRegister + 1
                        else -> throw PatchException("Unexpected connectSocket instruction format: $ins")
                    }
                    val resolvedRef = rawSocketFieldRef
                        ?: throw PatchException("Raw Socket field IPUT not found before connectSocket call")
                    if (socksSocketNewIndex == -1 || socksSocketInitIndex >= i) {
                        throw PatchException(
                            "new Socket(Proxy) site not found before Platform.connectSocket inside $realConnectionType.${method.name}",
                        )
                    }
                    return ConnectSocketHook(
                        callIndex = i,
                        socketRegister = sockReg,
                        rawSocketField = resolvedRef,
                        socksSocketNewIndex = socksSocketNewIndex,
                        socksSocketInitIndex = socksSocketInitIndex,
                        socksSocketRegister = socksSocketRegister,
                        socksProxyRegister = socksProxyRegister,
                    )
                }
            }
        }
        throw PatchException("Platform.connectSocket call not found inside $realConnectionType.${method.name}")
    }

    private fun setsBooleanFieldTrue(method: Method): Boolean {
        val insns = method.implementation?.instructions ?: return false
        var sawTrue = false
        for (ins in insns) {
            if (ins.opcode == Opcode.CONST_4 && (ins as? NarrowLiteralInstruction)?.narrowLiteral == 1) {
                sawTrue = true
            }
            if (ins.opcode == Opcode.IPUT_BOOLEAN && sawTrue) {
                val ref = (ins as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == method.definingClass && ref.type == "Z") {
                    return true
                }
            }
        }
        return false
    }

    private data class ChainProceedInfo(
        val interceptorInterfaceType: String,
        val interceptMethodName: String,
        val chainInterfaceType: String,
        val responseBodyField: Field,
    )

    private fun inspectChainProceed(method: Method, responseType: String): ChainProceedInfo {
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("No implementation for chain.proceed")

        var interceptorInterfaceType: String? = null
        var interceptMethodName: String? = null
        var chainInterfaceType: String? = null
        var lastBodyFieldRef: FieldReference? = null

        for (ins in insns) {
            if (ins.opcode == Opcode.INVOKE_INTERFACE) {
                val mRef = (ins as ReferenceInstruction).reference as MethodReference
                if (mRef.returnType == responseType && mRef.parameterTypes.size == 1) {
                    interceptorInterfaceType = mRef.definingClass
                    interceptMethodName = mRef.name
                    chainInterfaceType = mRef.parameterTypes[0].toString()
                }
            }
            if (ins.opcode == Opcode.IGET_OBJECT) {
                val fRef = (ins as ReferenceInstruction).reference as FieldReference
                if (fRef.definingClass == responseType) {
                    lastBodyFieldRef = fRef
                }
            }
            if (ins.opcode == Opcode.CONST_STRING && lastBodyFieldRef != null) {
                val str = ((ins as ReferenceInstruction).reference as StringReference).string
                if (str == " returned a response with no body") {
                    val capturedBodyFieldRef = lastBodyFieldRef
                    val bodyFld = object : com.android.tools.smali.dexlib2.base.reference.BaseFieldReference(), Field {
                        override fun getDefiningClass() = capturedBodyFieldRef.definingClass
                        override fun getName() = capturedBodyFieldRef.name
                        override fun getType() = capturedBodyFieldRef.type
                        override fun getAccessFlags() = 0
                        override fun getInitialValue() = null
                        override fun getAnnotations() = emptySet<com.android.tools.smali.dexlib2.iface.Annotation>()
                        override fun getHiddenApiRestrictions() = emptySet<com.android.tools.smali.dexlib2.HiddenApiRestriction>()
                    }
                    if (interceptorInterfaceType != null && interceptMethodName != null && chainInterfaceType != null) {
                        return ChainProceedInfo(
                            interceptorInterfaceType = interceptorInterfaceType,
                            interceptMethodName = interceptMethodName,
                            chainInterfaceType = chainInterfaceType,
                            responseBodyField = bodyFld,
                        )
                    }
                }
            }
        }
        throw PatchException("Failed to resolve Interceptor interface or Response.body field in ${method.definingClass}.${method.name}")
    }

    private data class TunnelInfo(
        val buildRequestCallIndex: Int,
        val builderRegister: Int,
        val requestBuilderType: String,
        val requestBuilderHeaderMethod: Method,
        val requestBuilderMethodBodyMethod: Method,
        val requestBuilderBuildMethod: Method,
        val requestBodyType: String,
        val headersBuilderType: String,
        val headersBuilderRemoveAllMethod: Method,
        val headersType: String,
    )

    private fun inspectCreateTunnel(method: Method, requestType: String): TunnelInfo {
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("No implementation for createTunnel")

        var buildRequestCallIndex = -1
        var builderRegister = -1
        var requestBuilderBuildRef: MethodReference? = null
        var requestBuilderHeaderRef: MethodReference? = null
        var requestBuilderMethodBodyRef: MethodReference? = null
        var headersBuilderType: String? = null
        var headersBuilderRemoveAllRef: MethodReference? = null
        var headersType: String? = null

        var seenUserAgent = false
        var seenConnect = false
        var seenProxyAuthenticate = false

        for (i in insns.indices) {
            val ins = insns[i]
            if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
                val s = ((ins as ReferenceInstruction).reference as StringReference).string
                if (s == "User-Agent") seenUserAgent = true
                if (s == "CONNECT") seenConnect = true
                if (s == "Proxy-Authenticate") seenProxyAuthenticate = true
            }
            if (ins.opcode == Opcode.INVOKE_VIRTUAL) {
                val mRef = (ins as ReferenceInstruction).reference as MethodReference
                if (seenConnect && requestBuilderMethodBodyRef == null &&
                    mRef.returnType == "V" &&
                    mRef.parameterTypes.size == 2 &&
                    mRef.parameterTypes[0] == "Ljava/lang/String;" &&
                    mRef.parameterTypes[1] != "Ljava/lang/String;"
                ) {
                    requestBuilderMethodBodyRef = mRef
                }
                if (requestBuilderHeaderRef == null &&
                    mRef.returnType == "V" &&
                    mRef.parameterTypes.size == 2 &&
                    mRef.parameterTypes[0] == "Ljava/lang/String;" &&
                    mRef.parameterTypes[1] == "Ljava/lang/String;" &&
                    mRef.definingClass == requestBuilderMethodBodyRef?.definingClass
                ) {
                    requestBuilderHeaderRef = mRef
                }
                if (seenUserAgent && buildRequestCallIndex == -1 &&
                    mRef.returnType == requestType &&
                    mRef.parameterTypes.isEmpty() &&
                    mRef.definingClass == requestBuilderMethodBodyRef?.definingClass
                ) {
                    buildRequestCallIndex = i
                    builderRegister = (ins as FiveRegisterInstruction).registerC
                    requestBuilderBuildRef = mRef
                }
                if (seenProxyAuthenticate && headersBuilderRemoveAllRef == null &&
                    mRef.returnType == "V" &&
                    mRef.parameterTypes.size == 1 &&
                    mRef.parameterTypes[0] == "Ljava/lang/String;" &&
                    mRef.definingClass != requestBuilderMethodBodyRef?.definingClass
                ) {
                    headersBuilderType = mRef.definingClass
                    headersBuilderRemoveAllRef = mRef
                }
                if (headersBuilderType != null &&
                    headersType == null &&
                    mRef.definingClass == headersBuilderType &&
                    mRef.parameterTypes.isEmpty() &&
                    mRef.returnType.startsWith("L")
                ) {
                    headersType = mRef.returnType
                }
            }
        }

        if (buildRequestCallIndex == -1 ||
            requestBuilderBuildRef == null ||
            requestBuilderHeaderRef == null ||
            requestBuilderMethodBodyRef == null ||
            headersBuilderType == null ||
            headersBuilderRemoveAllRef == null ||
            headersType == null
        ) {
            throw PatchException(
                "Incomplete createTunnel resolution: build=$buildRequestCallIndex " +
                    "header=$requestBuilderHeaderRef methodBody=$requestBuilderMethodBodyRef " +
                    "headersBuilder=$headersBuilderType headers=$headersType",
            )
        }

        return TunnelInfo(
            buildRequestCallIndex = buildRequestCallIndex,
            builderRegister = builderRegister,
            requestBuilderType = requestBuilderBuildRef.definingClass,
            requestBuilderHeaderMethod = asMethod(requestBuilderHeaderRef),
            requestBuilderMethodBodyMethod = asMethod(requestBuilderMethodBodyRef),
            requestBuilderBuildMethod = asMethod(requestBuilderBuildRef),
            requestBodyType = requestBuilderMethodBodyRef.parameterTypes[1].toString(),
            headersBuilderType = headersBuilderType,
            headersBuilderRemoveAllMethod = asMethod(headersBuilderRemoveAllRef),
            headersType = headersType,
        )
    }

    private fun hasUriMethod(def: ClassDef?): Boolean {
        return def?.methods?.any {
            it.parameters.isEmpty() && it.returnType == "Ljava/net/URI;"
        } == true
    }

    private fun findRequestBuilderHeadersField(
        newBuilderMethod: Method,
        headersType: String,
        headersBuilderType: String,
        requestBuilderType: String,
    ): Field {
        val insns = newBuilderMethod.implementation?.instructions?.toList()
            ?: throw PatchException("No implementation for Request.newBuilder()")
        var sawHeadersToBuilder = false
        for (ins in insns) {
            if (ins.opcode == Opcode.INVOKE_VIRTUAL) {
                val mRef = (ins as ReferenceInstruction).reference as MethodReference
                if (mRef.definingClass == headersType &&
                    mRef.parameterTypes.isEmpty() &&
                    mRef.returnType == headersBuilderType
                ) {
                    sawHeadersToBuilder = true
                }
            } else if (sawHeadersToBuilder && ins.opcode == Opcode.IPUT_OBJECT) {
                val fRef = (ins as ReferenceInstruction).reference as FieldReference
                if (fRef.definingClass == requestBuilderType) {
                    return asField(fRef)
                }
            }
        }
        throw PatchException("Request.Builder.headers field not found in ${newBuilderMethod.definingClass}.${newBuilderMethod.name}")
    }

    private fun findByteArrayRequestBody(
        context: BytecodePatchContext,
        requestBodyDef: ClassDef,
        requestBodyType: String,
        mediaTypeType: String,
    ): Triple<String, Method, List<ByteArrayBodyArg>> {
        fun matchSubclass(subDef: ClassDef): Triple<String, Method, List<ByteArrayBodyArg>>? {
            if (subDef.superclass != requestBodyType) return null
            val contentLengthMethod = subDef.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                    it.parameters.isEmpty() &&
                    it.returnType == "J"
            }
            val contentLengthFieldName = contentLengthMethod?.implementation?.instructions
                ?.firstOrNull { it.opcode == Opcode.IGET }
                ?.let { ((it as ReferenceInstruction).reference as? FieldReference) }
                ?.takeIf { it.definingClass == subDef.type && it.type == "I" }
                ?.name

            for (ctor in subDef.methods) {
                if (!AccessFlags.CONSTRUCTOR.isSet(ctor.accessFlags)) continue
                val paramTypes = ctor.parameters.map { it.type }
                if (paramTypes.size !in 3..4) continue
                if (paramTypes.count { it == mediaTypeType } != 1) continue
                if (paramTypes.count { it == "[B" } != 1) continue
                val intIndices = paramTypes.indices.filter { paramTypes[it] == "I" }
                if (intIndices.size != paramTypes.size - 2) continue

                val byteCountIdx = if (intIndices.size == 1) {
                    intIndices.single()
                } else {
                    val impl = ctor.implementation ?: continue
                    val firstParamReg = impl.registerCount - paramTypes.size
                    val matched = impl.instructions.firstOrNull { ins ->
                        ins.opcode == Opcode.IPUT &&
                            ((ins as ReferenceInstruction).reference as? FieldReference)?.let { fRef ->
                                fRef.definingClass == subDef.type &&
                                    fRef.name == contentLengthFieldName &&
                                    fRef.type == "I"
                            } == true
                    }?.let { ins ->
                        (ins as TwoRegisterInstruction).registerA - firstParamReg
                    }
                    if (matched == null || matched !in intIndices) continue
                    matched
                }

                val argOrder = paramTypes.mapIndexed { idx, type ->
                    when (type) {
                        mediaTypeType -> ByteArrayBodyArg.MEDIA_TYPE
                        "[B" -> ByteArrayBodyArg.BYTES
                        "I" -> if (idx == byteCountIdx) ByteArrayBodyArg.BYTE_COUNT else ByteArrayBodyArg.ZERO_OFFSET
                        else -> error("Unexpected parameter type $type")
                    }
                }
                return Triple(subDef.type, ctor, argOrder)
            }
            return null
        }

        val factory = requestBodyDef.methods.firstOrNull {
            it.parameters.size == 1 &&
                it.parameters[0].type == "[B" &&
                it.returnType != requestBodyType &&
                it.returnType.startsWith("L")
        }
        if (factory != null) {
            matchSubclass(context.classDefBy(factory.returnType))?.let { return it }
        }

        var fallback: Triple<String, Method, List<ByteArrayBodyArg>>? = null
        context.classDefForEach { cd ->
            if (fallback == null && cd.superclass == requestBodyType) {
                fallback = matchSubclass(cd)
            }
        }
        return fallback ?: throw PatchException("ByteArray RequestBody subclass not found for $requestBodyType")
    }

    private fun findOkioBufferClass(context: BytecodePatchContext, bufferedSinkType: String): ClassDef {
        var found: ClassDef? = null
        context.classDefForEach { cd ->
            if (found == null &&
                bufferedSinkType in cd.interfaces &&
                "Ljava/lang/Cloneable;" in cd.interfaces &&
                "Ljava/nio/channels/ByteChannel;" in cd.interfaces
            ) {
                found = cd
            }
        }
        return found ?: throw PatchException("okio.Buffer implementation not found for $bufferedSinkType")
    }

    private data class ChainLayout(
        val ctor: Method,
        val callField: Field,
        val interceptorsField: Field,
        val indexField: Field,
        val exchangeField: Field,
        val connectTimeoutField: Field,
        val readTimeoutField: Field,
        val writeTimeoutField: Field,
        val realCallType: String,
        val realCallCanceledField: Field,
    )

    private fun inspectChainLayout(
        context: BytecodePatchContext,
        chainImplDef: ClassDef,
        chainRequestField: Field,
    ): ChainLayout {
        val ctor = chainImplDef.methods.singleOrNull { m ->
            AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
                m.parameters.size == 8 &&
                m.parameters[2].type == "I" &&
                m.parameters[4].type == chainRequestField.type &&
                m.parameters[5].type == "I" &&
                m.parameters[6].type == "I" &&
                m.parameters[7].type == "I"
        } ?: throw PatchException("RealInterceptorChain 8-arg ctor not found on ${chainImplDef.type}")

        val impl = ctor.implementation
            ?: throw PatchException("No implementation for RealInterceptorChain ctor on ${chainImplDef.type}")
        val firstParamReg = impl.registerCount - 9 // p0 (this) + 8 single-slot params
        val fieldByParamIdx = arrayOfNulls<Field>(8)
        for (ins in impl.instructions) {
            if (ins.opcode == Opcode.IPUT_OBJECT || ins.opcode == Opcode.IPUT) {
                val twoReg = ins as TwoRegisterInstruction
                val ref = (ins as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == chainImplDef.type && twoReg.registerB == firstParamReg) {
                    val paramIdx = twoReg.registerA - (firstParamReg + 1)
                    if (paramIdx in 0..7) {
                        fieldByParamIdx[paramIdx] = chainImplDef.fields.firstOrNull {
                            it.name == ref.name && it.type == ref.type
                        }
                    }
                }
            }
        }
        val callField = fieldByParamIdx[0]
            ?: throw PatchException("RealInterceptorChain.call field not resolved on ${chainImplDef.type}")
        val interceptorsField = fieldByParamIdx[1]
            ?: throw PatchException("RealInterceptorChain.interceptors field not resolved on ${chainImplDef.type}")
        val indexField = fieldByParamIdx[2]
            ?: throw PatchException("RealInterceptorChain.index field not resolved on ${chainImplDef.type}")
        val exchangeField = fieldByParamIdx[3]
            ?: throw PatchException("RealInterceptorChain.exchange field not resolved on ${chainImplDef.type}")
        val connectTimeoutField = fieldByParamIdx[5]
            ?: throw PatchException("RealInterceptorChain.connectTimeout field not resolved on ${chainImplDef.type}")
        val readTimeoutField = fieldByParamIdx[6]
            ?: throw PatchException("RealInterceptorChain.readTimeout field not resolved on ${chainImplDef.type}")
        val writeTimeoutField = fieldByParamIdx[7]
            ?: throw PatchException("RealInterceptorChain.writeTimeout field not resolved on ${chainImplDef.type}")

        val realCallType = callField.type
        val realCallDef = context.classDefBy(realCallType)
        val cancelMethod = realCallDef.methods.singleOrNull {
            it.name == "cancel" && it.parameters.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("RealCall.cancel()V not found on $realCallType")
        val canceledRef = cancelMethod.implementation?.instructions
            ?.filter { it.opcode == Opcode.IPUT_BOOLEAN }
            ?.map { (it as ReferenceInstruction).reference as FieldReference }
            ?.singleOrNull { it.definingClass == realCallType && it.type == "Z" }
            ?: throw PatchException("RealCall.canceled boolean field not found in $realCallType->cancel()")
        val realCallCanceledField = realCallDef.fields.firstOrNull {
            it.name == canceledRef.name && it.type == canceledRef.type
        } ?: throw PatchException("Field ${canceledRef.name} not found on $realCallType")

        return ChainLayout(
            ctor = ctor,
            callField = callField,
            interceptorsField = interceptorsField,
            indexField = indexField,
            exchangeField = exchangeField,
            connectTimeoutField = connectTimeoutField,
            readTimeoutField = readTimeoutField,
            writeTimeoutField = writeTimeoutField,
            realCallType = realCallType,
            realCallCanceledField = realCallCanceledField,
        )
    }

    private fun resolveAddressHostFields(
        context: BytecodePatchContext,
        isEligibleMethod: Method,
        addressType: String,
        httpUrlType: String,
    ): Pair<Field, Field> {
        val addressDef = context.classDefBy(addressType)
        val addressUrlField = addressDef.fields.singleOrNull { it.type == httpUrlType }
            ?: throw PatchException("Address.url ($httpUrlType) field not found on $addressType")

        val insns = isEligibleMethod.implementation?.instructions?.toList()
            ?: throw PatchException("No implementation for RealConnection.isEligible")
        var hostFieldRef: FieldReference? = null
        for (i in insns.indices) {
            if (insns[i].opcode == Opcode.IGET_OBJECT) {
                val ref = (insns[i] as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == addressType &&
                    ref.name == addressUrlField.name &&
                    ref.type == httpUrlType
                ) {
                    val urlReg = (insns[i] as TwoRegisterInstruction).registerA
                    for (j in i + 1 until minOf(i + 6, insns.size)) {
                        if (insns[j].opcode == Opcode.IGET_OBJECT) {
                            val nextTwo = insns[j] as TwoRegisterInstruction
                            val nextRef = (insns[j] as ReferenceInstruction).reference as FieldReference
                            if (nextTwo.registerB == urlReg &&
                                nextRef.definingClass == httpUrlType &&
                                nextRef.type == "Ljava/lang/String;"
                            ) {
                                hostFieldRef = nextRef
                                break
                            }
                        }
                    }
                    if (hostFieldRef != null) break
                }
            }
        }
        val resolvedHostRef = hostFieldRef
            ?: throw PatchException("HttpUrl.host String field not resolved from RealConnection.isEligible")
        val httpUrlDef = context.classDefBy(httpUrlType)
        val httpUrlHostField = httpUrlDef.fields.firstOrNull {
            it.name == resolvedHostRef.name && it.type == resolvedHostRef.type
        } ?: throw PatchException("Field ${resolvedHostRef.name} not found on $httpUrlType")
        return addressUrlField to httpUrlHostField
    }

    private fun resolveAndroidxFragmentType(context: BytecodePatchContext): String {
        var current: ClassDef? = context.classDefByOrNull(
            "Ltv/twitch/android/feature/discovery/feed/rn/theatre/TwitchRNTheatreFragment;",
        )
        var hops = 0
        while (current != null && hops < 8) {
            val sup = current.superclass ?: break
            if (sup.startsWith("Landroidx/fragment/app/")) {
                return sup
            }
            current = context.classDefByOrNull(sup)
            hops++
        }
        throw PatchException("Could not resolve obfuscated androidx.fragment.app.Fragment base class")
    }

    private fun resolveSettingsCompose(
        context: BytecodePatchContext,
    ): Triple<MutableClass, Method, MutableMethod> {
        val candidates = mutableListOf<Triple<ClassDef, Method, Method>>()
        context.classDefForEach { cls ->
            val rowRenderers = cls.methods.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameters.size == 8 &&
                    m.parameters[0].type == "Ljava/lang/String;" &&
                    m.parameters[1].type == "Ljava/lang/String;" &&
                    m.parameters[2].type.startsWith("L") &&
                    m.parameters[3].type == "I" &&
                    m.parameters[4].type.startsWith("L") &&
                    m.parameters[5].type.startsWith("L") &&
                    m.parameters[6].type == "I" &&
                    m.parameters[7].type == "I"
            }
            if (rowRenderers.isEmpty()) return@classDefForEach

            for (rowMethod in rowRenderers) {
                val actionType = rowMethod.parameters[2].type
                val composerType = rowMethod.parameters[5].type
                for (sectionMethod in cls.methods) {
                    if (!AccessFlags.STATIC.isSet(sectionMethod.accessFlags)) continue
                    if (sectionMethod.returnType != "V") continue
                    if (sectionMethod.parameters.size != 10) continue
                    if (sectionMethod.parameters[0].type != "Z") continue
                    if (!(1..7).all { idx -> sectionMethod.parameters[idx].type == actionType }) continue
                    if (sectionMethod.parameters[8].type != composerType) continue
                    if (sectionMethod.parameters[9].type != "I") continue

                    val rowCalls = sectionMethod.implementation?.instructions?.count { instruction ->
                        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null &&
                            ref.definingClass == cls.type &&
                            ref.name == rowMethod.name &&
                            ref.parameterTypes.size == rowMethod.parameters.size
                    } ?: 0
                    if (rowCalls >= 7) {
                        candidates += Triple(cls, rowMethod, sectionMethod)
                    }
                }
            }
        }
        if (candidates.size != 1) {
            throw PatchException(
                "Expected 1 Twitch Settings Compose account section, found ${candidates.size}: " +
                    candidates.map { "${it.first.type}->${it.third.name}" },
            )
        }
        val (clsDef, rowMethodDef, sectionMethodDef) = candidates.single()
        val mutableCls = context.mutableClassDefBy(clsDef)
        val mutableSection = mutableCls.methods.first {
            it.name == sectionMethodDef.name &&
                it.parameterTypes == sectionMethodDef.parameterTypes &&
                it.returnType == sectionMethodDef.returnType
        }
        return Triple(mutableCls, rowMethodDef, mutableSection)
    }

    private fun asMethod(ref: MethodReference): Method = object :
        com.android.tools.smali.dexlib2.base.reference.BaseMethodReference(), Method {
        override fun getDefiningClass() = ref.definingClass
        override fun getName() = ref.name
        override fun getParameterTypes() = ref.parameterTypes
        override fun getReturnType() = ref.returnType
        override fun getParameters() = emptyList<com.android.tools.smali.dexlib2.iface.MethodParameter>()
        override fun getAccessFlags() = 0
        override fun getAnnotations() = emptySet<com.android.tools.smali.dexlib2.iface.Annotation>()
        override fun getHiddenApiRestrictions() = emptySet<com.android.tools.smali.dexlib2.HiddenApiRestriction>()
        override fun getImplementation() = null
    }

    private fun asField(ref: FieldReference): Field = object :
        com.android.tools.smali.dexlib2.base.reference.BaseFieldReference(), Field {
        override fun getDefiningClass() = ref.definingClass
        override fun getName() = ref.name
        override fun getType() = ref.type
        override fun getAccessFlags() = 0
        override fun getInitialValue() = null
        override fun getAnnotations() = emptySet<com.android.tools.smali.dexlib2.iface.Annotation>()
        override fun getHiddenApiRestrictions() = emptySet<com.android.tools.smali.dexlib2.HiddenApiRestriction>()
    }
}
