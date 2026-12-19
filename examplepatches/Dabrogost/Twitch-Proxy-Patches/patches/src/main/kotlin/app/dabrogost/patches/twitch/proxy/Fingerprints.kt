package app.dabrogost.patches.twitch.proxy

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal val okHttpClientCtorFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
    returns("V")
    strings(
        "Null interceptor: ",
        "Null network interceptor: ",
        "sslSocketFactory == null",
        "x509TrustManager == null",
    )
}

internal val realConnectionCreateTunnelFingerprint = fingerprint {
    returns("V")
    strings(
        "CONNECT",
        "Proxy-Connection",
        "OkHttp-Preemptive",
        "Failed to authenticate with proxy",
        "TLS tunnel buffered too many bytes!",
    )
}

internal val realConnectionConnectSocketFingerprint = fingerprint {
    returns("V")
    strings(
        "Failed to connect to ",
        "throw with null exception",
    )
}

internal val realInterceptorChainProceedFingerprint = fingerprint {
    strings(
        "network interceptor ",
        " must call proceed() exactly once",
        " returned a response with no body",
    )
}
