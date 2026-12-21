package app.tweakbox.patches.reddit.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ENTRY = "Lapp/tweakbox/extension/reddit/SignedOutEntry;"
private const val SESSION_EXT = "Lapp/tweakbox/extension/reddit/SignedOutSession;"
internal const val NETWORK = "Lapp/tweakbox/extension/reddit/TweakboxNetwork;"

/**
 * Puts Tweakbox's interceptors on every OkHttpClient Reddit builds (Apollo GraphQL and Retrofit REST), after Reddit's
 * auth interceptors and right before its Cronet transport. Each feature patch switches its own interceptor on.
 */
internal val redditNetworkPatch = bytecodePatch(
    description = "Adds Tweakbox's network interceptors to Reddit's HTTP clients.",
) {
    extendWith("extensions/reddit.mpe")

    execute {
        installSessionAndCachePolicy()
        val mainCronetType = CronetProviderInterceptorFingerprint.match().classDef.type
        val matrixCronetType = (
            (OkHttpClientFinalizeFingerprint.match().instructionMatches[1].instruction as ReferenceInstruction)
                .reference as TypeReference
            ).type
        replaceSignedOutBridge(NETWORK, "isCronetInterceptor", locals = 1) {
            """
                instance-of v0, p0, $mainCronetType
                if-nez v0, :is_cronet
                instance-of v0, p0, $matrixCronetType
                :is_cronet
                return v0
            """
        }
        OkHttpClientBuildFingerprint.match().method.addInstruction(
            0,
            "invoke-static {p0}, $NETWORK->install(Lokhttp3/OkHttpClient\$Builder;)V",
        )
        installRequestBytesBridge()
    }
}

/** Reads an OkHttp RequestBody via Reddit's obfuscated okio.Buffer without referencing okio names at runtime. */
private fun installRequestBytesBridge() {
    val sinkType = RequestBodyWriteToFingerprint.match().method.parameterTypes.single().toString()
    val createMatch = ResponseBodyCreateStringFingerprint.match()
    val bufferType = (
        (createMatch.instructionMatches[0].instruction as ReferenceInstruction).reference as TypeReference
        ).type
    val sourceCreate = (
        (createMatch.instructionMatches[1].instruction as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        )
    val sourceType = sourceCreate.parameterTypes[0].toString()
    replaceSignedOutBridge(NETWORK, "requestBytes", locals = 4) {
        """
            new-instance v0, $bufferType
            invoke-direct {v0}, $bufferType-><init>()V
            invoke-virtual {p0, v0}, Lokhttp3/RequestBody;->writeTo($sinkType)V
            const/4 v1, 0x0
            const-wide/16 v2, -0x1
            invoke-static {v1, v2, v3, v0}, Lokhttp3/ResponseBody;->create(Lokhttp3/MediaType;J$sourceType)Lokhttp3/ResponseBody;
            move-result-object v0
            invoke-virtual {v0}, Lokhttp3/ResponseBody;->bytes()[B
            move-result-object v0
            return-object v0
        """
    }
}

/** Switches on one interceptor by replacing its `TweakboxNetwork` flag with `return true`. */
internal fun enableInterceptor(flag: String) {
    replaceSignedOutBridge(NETWORK, flag, locals = 1) {
        """
            const/4 v0, 0x1
            return v0
        """
    }
}


private fun installSessionAndCachePolicy() {
    // Track Session.isLoggedOut() from the first authenticated request.
    OAuthHeaderHelperFingerprint.match().method.addInstruction(
        0,
        "invoke-static {p1}, $ENTRY->observeSession(Ljava/lang/Object;)V",
    )
    replaceSignedOutBridge(ENTRY, "isSessionLoggedOut", locals = 1) {
        """
            check-cast p0, $SESSION
            invoke-interface {p0}, $SESSION->isLoggedOut()Z
            move-result v0
            return v0
        """
    }
    replaceSignedOutBridge(ENTRY, "incognito", locals = 1) {
        """
            check-cast p0, $SESSION
            invoke-interface {p0}, $SESSION->isIncognito()Z
            move-result v0
            return v0
        """
    }
    replaceSignedOutBridge(ENTRY, "username", locals = 1) {
        """
            check-cast p0, $SESSION
            invoke-interface {p0}, $SESSION->getUsername()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """
    }
    replaceSignedOutBridge(ENTRY, "sessionId", locals = 1) {
        """
            check-cast p0, $SESSION
            invoke-interface {p0}, $SESSION->getId()Lcom/reddit/session/mode/common/SessionId;
            move-result-object v0
            return-object v0
        """
    }

    // Route only the operations that name the post on screen. The interceptor replaces a withheld
    //    reply. Once a post is shown signed out, its calls also get NetworkOnly + doNotStore=true, so
    //    the signed-in normalized cache is neither read nor overwritten.
    val factory = ApolloCreateCallFingerprint.match().method
    val operation = factory.parameterTypes[1]
    factory.addInstructions(
        0,
        """
            move-object/from16 v0, p1
            if-eqz v0, :host_apollo_call
            invoke-static {v0}, $SESSION_EXT->routeFor(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v1
            if-eqz v1, :check_recovery
            move-object/from16 v0, p2
            invoke-static {v0, v1}, $SESSION_EXT->withRoute(Ljava/util/Map;Ljava/lang/String;)Ljava/util/Map;
            move-result-object v0
            move-object/16 p2, v0
            invoke-static {v1}, $SESSION_EXT->isSignedOutRoute(Ljava/lang/String;)Z
            move-result v0
            if-nez v0, :isolated_read
            :check_recovery
            move-object/from16 v0, p1
            invoke-interface {v0}, $operation->name()Ljava/lang/String;
            move-result-object v1
            invoke-static {v1}, $NETWORK->isolatedRead(Ljava/lang/String;)Z
            move-result v1
            if-eqz v1, :host_apollo_call
            :isolated_read
            sget-object v0, Lcom/reddit/graphql/FetchPolicy;->NetworkOnly:Lcom/reddit/graphql/FetchPolicy;
            move-object/16 p5, v0
            const/4 v0, 0x1
            move/16 p7, v0
            const/4 v0, 0x0
            move/16 p8, v0
            move/from16 v0, p9
            const/16 v1, -0xc1
            and-int/2addr v0, v1
            or-int/lit8 v0, v0, 0x20
            move/16 p9, v0
            :host_apollo_call
        """.trimIndent(),
    )
}
