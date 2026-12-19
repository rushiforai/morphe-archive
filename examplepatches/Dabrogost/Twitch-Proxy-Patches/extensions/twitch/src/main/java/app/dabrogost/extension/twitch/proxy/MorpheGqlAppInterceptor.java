package app.dabrogost.extension.twitch.proxy;

import android.util.Log;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.ProtocolException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateException;
import java.util.zip.GZIPInputStream;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLPeerUnverifiedException;

/**
 * Application-level OkHttp interceptor that splits/sanitizes Twitch GQL playback-token requests,
 * routes only anonymous playback-token GQL requests and HLS manifest/playlist hosts through the
 * active proxy with bounded timeouts and automatic single-shot retry on stalled proxy tunnels, and
 * keeps all normal authenticated GQL traffic direct.
 *
 * <p>At patch time, this class is mutated to implement Twitch's obfuscated OkHttp {@code Interceptor}
 * interface with an {@code intercept(Chain)} method delegating to {@link #interceptImpl(Object)}.
 */
public final class MorpheGqlAppInterceptor {
    public static final MorpheGqlAppInterceptor INSTANCE = new MorpheGqlAppInterceptor();

    static final int PROXY_CONNECT_TIMEOUT_MS = 8_000;
    static final int PROXY_READ_TIMEOUT_MS = 8_000;
    static final int PROXY_WRITE_TIMEOUT_MS = 8_000;
    static final int PROXY_PLAYLIST_READ_TIMEOUT_MS = 7_000;

    private MorpheGqlAppInterceptor() {
    }

    public Object interceptImpl(Object chain) throws IOException {
        Object originalRequest = OkHttpBridge.chainRequest(chain);
        if (!ProxyConfig.isActive()) {
            return OkHttpBridge.chainProceed(chain, originalRequest);
        }

        GqlPlaybackProcessor.Plan plan = null;
        Object contentType = null;
        byte[] reqBytes = null;
        String method = null;
        String url = null;
        try {
            method = OkHttpBridge.getRequestMethod(originalRequest);
            url = OkHttpBridge.getRequestUrl(originalRequest);
            if (GqlPlaybackProcessor.isTargetGqlRequest(method, url)) {
                contentType = OkHttpBridge.getRequestBodyContentType(originalRequest);
                reqBytes = OkHttpBridge.readRequestBodyBytes(originalRequest);
                if (reqBytes != null && reqBytes.length > 0) {
                    String jsonText = new String(reqBytes, StandardCharsets.UTF_8);
                    plan = GqlPlaybackProcessor.analyzeRequestBody(jsonText);
                }
            }
        } catch (Throwable t) {
            Log.w(ProxyConfig.TAG, "Failed analyzing GQL request; failing open", t);
            plan = null;
        }

        if (plan == null) {
            Object requestToSend = rebuildFailOpenRequest(originalRequest, reqBytes, contentType);
            String host = extractHost(url);
            if (SplitTunnelProxySelector.isAlwaysProxiedHost(host)) {
                boolean isPlaylist = SplitTunnelProxySelector.isPlaylistHost(host);
                boolean allowRetry = "GET".equalsIgnoreCase(method)
                        || "HEAD".equalsIgnoreCase(method);
                return proceedProxied(chain, requestToSend, isPlaylist, false, allowRetry);
            }
            return OkHttpBridge.chainProceed(chain, requestToSend);
        }

        switch (plan.mode) {
            case STRIP_AUTH_ONLY: {
                Object anonReq = OkHttpBridge.rebuildRequest(
                        originalRequest,
                        reqBytes,
                        contentType,
                        true,
                        true,
                        false,
                        false
                );
                return proceedProxied(chain, anonReq, false, true, true);
            }

            case REWRITE_AUTH_ONLY: {
                Object rewrittenReq = OkHttpBridge.rebuildRequest(
                        originalRequest,
                        plan.rewrittenAuthBody,
                        contentType,
                        false,
                        false,
                        false,
                        false
                );
                return OkHttpBridge.chainProceed(chain, rewrittenReq);
            }

            case SCRUB_DISCOVERY_RESPONSE:
                return handleScrubDiscoveryResponse(
                        chain, originalRequest, reqBytes, contentType, plan);

            case DUAL_FETCH_SINGLE_THEATRE:
                return handleDualFetchTheatrePreload(chain, originalRequest, reqBytes, contentType);

            case SPLIT_BATCH:
                return handleSplitBatch(chain, originalRequest, reqBytes, contentType, plan);

            case PASS_THROUGH:
            default:
                return OkHttpBridge.chainProceed(
                        chain,
                        rebuildFailOpenRequest(originalRequest, reqBytes, contentType)
                );
        }
    }

    private static Object proceedProxied(
            Object chain,
            Object request,
            boolean isPlaylistPoll,
            boolean proxyGql,
            boolean allowRetry
    ) throws IOException {
        int readTimeoutMs = isPlaylistPoll
                ? PROXY_PLAYLIST_READ_TIMEOUT_MS
                : PROXY_READ_TIMEOUT_MS;
        Object effectiveChain = OkHttpBridge.chainWithBoundedTimeouts(
                chain,
                PROXY_CONNECT_TIMEOUT_MS,
                readTimeoutMs,
                PROXY_WRITE_TIMEOUT_MS
        );
        ProxyConfig.ParsedProxy activeProxy = ProxyConfig.getActiveProxy();
        boolean prevProxyGql = SplitTunnelProxySelector.setProxyGqlForCurrentThread(proxyGql);
        try {
            try {
                Object response = OkHttpBridge.chainProceed(effectiveChain, request);
                recordProxiedResponse(activeProxy, response);
                return response;
            } catch (IOException firstError) {
                if (!allowRetry
                        || !ProxyConfig.isActive()
                        || OkHttpBridge.isChainCallCanceled(chain)
                        || !isRetryableProxyFailure(firstError)) {
                    if (!OkHttpBridge.isChainCallCanceled(chain)) {
                        ProxyConnectionStatus.recordFailure(activeProxy, firstError);
                    }
                    throw firstError;
                }
                Log.w(
                        ProxyConfig.TAG,
                        "Retrying proxied request after " + firstError.getClass().getSimpleName()
                                + (firstError.getMessage() != null ? ": " + firstError.getMessage() : "")
                );
                try {
                    Object retryResponse = OkHttpBridge.chainProceed(effectiveChain, request);
                    recordProxiedResponse(activeProxy, retryResponse);
                    return retryResponse;
                } catch (IOException retryError) {
                    if (!OkHttpBridge.isChainCallCanceled(chain)) {
                        ProxyConnectionStatus.recordFailure(activeProxy, retryError);
                    }
                    throw retryError;
                }
            }
        } finally {
            SplitTunnelProxySelector.setProxyGqlForCurrentThread(prevProxyGql);
        }
    }

    private static void recordProxiedResponse(
            ProxyConfig.ParsedProxy activeProxy,
            Object response
    ) {
        if (activeProxy == null || response == null) {
            return;
        }
        int code = -1;
        try {
            code = OkHttpBridge.getResponseCode(response);
        } catch (Throwable ignored) {
        }
        if (code == 407) {
            ProxyConnectionStatus.recordFailureSummary(activeProxy, "HTTP 407");
        } else {
            ProxyConnectionStatus.recordSuccess(activeProxy);
        }
    }

    static boolean isRetryableProxyFailure(IOException error) {
        if (error == null) {
            return false;
        }
        String msg = error.getMessage();
        if (msg != null && "Canceled".equalsIgnoreCase(msg.trim())) {
            return false;
        }
        if (error instanceof ProtocolException || error instanceof SSLPeerUnverifiedException) {
            return false;
        }
        if (error instanceof SSLHandshakeException
                && error.getCause() instanceof CertificateException) {
            return false;
        }
        return true;
    }

    static String extractHost(String urlString) {
        if (urlString == null || urlString.isEmpty()) {
            return null;
        }
        try {
            return URI.create(urlString).getHost();
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static Object handleScrubDiscoveryResponse(
            Object chain,
            Object originalRequest,
            byte[] reqBytes,
            Object contentType,
            GqlPlaybackProcessor.Plan plan
    ) throws IOException {
        byte[] bodyToSend = plan.rewrittenAuthBody != null ? plan.rewrittenAuthBody : reqBytes;
        Object authReq = OkHttpBridge.rebuildRequest(
                originalRequest,
                bodyToSend,
                contentType,
                false,
                false,
                false,
                true
        );

        Object authResp = OkHttpBridge.chainProceed(chain, authReq);
        int authCode = OkHttpBridge.getResponseCode(authResp);
        if (authCode < 200 || authCode >= 300) {
            return authResp;
        }

        Object respContentType = OkHttpBridge.getResponseBodyContentType(authResp);
        byte[] rawAuthBytes = readDecompressedBodyBytes(authResp);
        if (rawAuthBytes == null) {
            return authResp;
        }

        byte[] finalBytes = rawAuthBytes;
        try {
            String scrubbed = GqlPlaybackProcessor.scrubDiscoveryFeedResponse(
                    new String(rawAuthBytes, StandardCharsets.UTF_8),
                    plan
            );
            if (scrubbed != null) {
                finalBytes = scrubbed.getBytes(StandardCharsets.UTF_8);
            }
        } catch (Throwable t) {
            Log.w(ProxyConfig.TAG, "Failed scrubbing discovery feed response; keeping original", t);
        }
        return OkHttpBridge.rebuildResponseWithBody(authResp, finalBytes, respContentType);
    }

    private static Object handleDualFetchTheatrePreload(
            Object chain,
            Object originalRequest,
            byte[] reqBytes,
            Object contentType
    ) throws IOException {
        Object authReq = OkHttpBridge.rebuildRequest(
                originalRequest,
                reqBytes,
                contentType,
                false,
                false,
                false,
                true
        );
        Object anonReq = OkHttpBridge.rebuildRequest(
                originalRequest,
                reqBytes,
                contentType,
                true,
                true,
                false,
                true
        );

        Object authResp = OkHttpBridge.chainProceed(chain, authReq);
        int authCode = OkHttpBridge.getResponseCode(authResp);
        if (authCode < 200 || authCode >= 300) {
            return authResp;
        }

        Object respContentType = OkHttpBridge.getResponseBodyContentType(authResp);
        byte[] rawAuthBytes = readDecompressedBodyBytes(authResp);
        if (rawAuthBytes == null) {
            return authResp;
        }
        OkHttpBridge.closeResponse(authResp);

        byte[] finalBytes = rawAuthBytes;
        Object anonResp = null;
        try {
            anonResp = proceedProxied(chain, anonReq, false, true, true);
            int anonCode = OkHttpBridge.getResponseCode(anonResp);
            if (anonCode >= 200 && anonCode < 300) {
                byte[] rawAnonBytes = readDecompressedBodyBytes(anonResp);
                if (rawAnonBytes != null) {
                    String spliced = GqlPlaybackProcessor.spliceTheatrePreloadResponse(
                            new String(rawAuthBytes, StandardCharsets.UTF_8),
                            new String(rawAnonBytes, StandardCharsets.UTF_8)
                    );
                    if (spliced != null) {
                        finalBytes = spliced.getBytes(StandardCharsets.UTF_8);
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(ProxyConfig.TAG, "Companion anonymous TheatrePortalPreload fetch failed; keeping auth response", t);
        } finally {
            OkHttpBridge.closeResponse(anonResp);
        }

        return OkHttpBridge.rebuildResponseWithBody(authResp, finalBytes, respContentType);
    }

    private static Object handleSplitBatch(
            Object chain,
            Object originalRequest,
            byte[] reqBytes,
            Object contentType,
            GqlPlaybackProcessor.Plan plan
    ) throws IOException {
        Object authReq = OkHttpBridge.rebuildRequest(
                originalRequest,
                plan.rewrittenAuthBody,
                contentType,
                false,
                false,
                false,
                true
        );
        Object anonReq = OkHttpBridge.rebuildRequest(
                originalRequest,
                plan.anonBatchBody,
                contentType,
                true,
                true,
                false,
                true
        );

        Object authResp = OkHttpBridge.chainProceed(chain, authReq);
        int authCode = OkHttpBridge.getResponseCode(authResp);
        if (authCode < 200 || authCode >= 300) {
            return authResp;
        }

        Object respContentType = OkHttpBridge.getResponseBodyContentType(authResp);
        byte[] rawAuthBytes = readDecompressedBodyBytes(authResp);
        if (rawAuthBytes == null) {
            return authResp;
        }
        OkHttpBridge.closeResponse(authResp);

        Object anonResp = null;
        try {
            anonResp = proceedProxied(chain, anonReq, false, true, true);
            int anonCode = OkHttpBridge.getResponseCode(anonResp);
            if (anonCode >= 200 && anonCode < 300) {
                byte[] rawAnonBytes = readDecompressedBodyBytes(anonResp);
                if (rawAnonBytes != null) {
                    String merged = GqlPlaybackProcessor.mergeBatchResponses(
                            new String(rawAuthBytes, StandardCharsets.UTF_8),
                            new String(rawAnonBytes, StandardCharsets.UTF_8),
                            plan
                    );
                    if (merged != null) {
                        return OkHttpBridge.rebuildResponseWithBody(
                                authResp,
                                merged.getBytes(StandardCharsets.UTF_8),
                                respContentType
                        );
                    }
                }
            } else {
                Log.w(ProxyConfig.TAG, "Anonymous split-batch request returned HTTP " + anonCode);
            }
        } catch (Throwable t) {
            Log.w(ProxyConfig.TAG, "Anonymous split-batch request failed; falling back to original request", t);
        } finally {
            OkHttpBridge.closeResponse(anonResp);
        }

        // Fail open: replay a fresh buffered copy of the unsplit original request rather than
        // returning a truncated array length or a potentially consumed one-shot RequestBody.
        OkHttpBridge.closeResponse(authResp);
        return OkHttpBridge.chainProceed(
                chain,
                rebuildFailOpenRequest(originalRequest, reqBytes, contentType)
        );
    }

    private static Object rebuildFailOpenRequest(
            Object originalRequest,
            byte[] reqBytes,
            Object contentType
    ) {
        if (reqBytes == null) {
            return originalRequest;
        }
        return OkHttpBridge.rebuildRequest(
                originalRequest,
                reqBytes,
                contentType,
                false,
                false,
                false,
                false
        );
    }

    private static byte[] readDecompressedBodyBytes(Object response) throws IOException {
        byte[] raw = OkHttpBridge.readResponseBodyBytes(response);
        if (raw == null || raw.length == 0) {
            return raw;
        }
        String encoding = OkHttpBridge.getResponseHeader(response, "Content-Encoding");
        boolean isGzip = "gzip".equalsIgnoreCase(encoding)
                || (raw.length >= 2 && raw[0] == (byte) 0x1F && raw[1] == (byte) 0x8B);
        if (!isGzip) {
            return raw;
        }
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(raw));
             ByteArrayOutputStream out = new ByteArrayOutputStream(raw.length * 2)) {
            byte[] buf = new byte[4096];
            int read;
            while ((read = gis.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            return out.toByteArray();
        }
    }
}
