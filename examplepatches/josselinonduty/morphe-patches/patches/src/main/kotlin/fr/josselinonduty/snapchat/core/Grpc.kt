package fr.josselinonduty.snapchat.core

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val GRPC_PROXY = "Lcom/snapchat/client/grpc/UnifiedGrpcService\$CppProxy;"
private val ENTRY_POINTS = setOf("unaryCall", "serverStreamingCall", "bidiStreamingCall")

/**
 * The three methods every gRPC call of the app ends in. Their names are JNI, so not obfuscated.
 * The first parameter is always the call's path.
 */
fun BytecodePatchContext.grpcEntryPoints(): List<MutableMethod> {
    val methods = mutableClassDefBy(GRPC_PROXY).methods.filter {
        it.name in ENTRY_POINTS && it.parameterTypes.firstOrNull() == "Ljava/lang/String;"
    }
    check(methods.size == ENTRY_POINTS.size) { "Expected ${ENTRY_POINTS.size} gRPC entry points, found ${methods.size}" }
    return methods
}
