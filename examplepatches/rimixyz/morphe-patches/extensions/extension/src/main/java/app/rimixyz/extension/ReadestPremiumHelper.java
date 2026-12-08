package app.rimixyz.extension;

import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Reescreve em trânsito os chunks JS do frontend do Readest 0.12.26 para
 * destravar os recursos gated pelo plano da conta.
 *
 * Como o gate foi confirmado nos chunks capturados em runtime:
 * <ul>
 *   <li>O módulo Turbopack {@code 624098} (chunk
 *       {@code _next/static/chunks/1j1g83l1uxpoh.js} na 0.12.26) lê o plano do
 *       payload do JWT de acesso com decode-only (sem verificar assinatura,
 *       módulo {@code 703209} export {@code f}) e decide tudo por um portão
 *       único: {@code selfHosted || customization_purchased || plan in [plus, pro]}.
 *       Esse portão alimenta sync em nuvem de terceiros, Anki, tradutores/TTS
 *       customizados, download offline ABS, nearby pairing, e-mail-in e o
 *       limite de dispositivos.</li>
 *   <li>Tradutores customizados ainda ganham {@code premiumRequired=true} na
 *       fábrica de provedores (chunk {@code 1vy8lfmdf9q-x.js}).</li>
 * </ul>
 *
 * A reescrita injeta {@code plan:"pro"} e {@code customization_purchased:true}
 * no objeto retornado pelo decode do JWT — mesmo código que os getters de
 * entitlement leem — e desliga {@code premiumRequired}. Nomes de chunk e
 * variáveis minificadas mudam por build, por isso as âncoras são literais
 * estáveis do código ({@code customization_purchased},
 * {@code getSubscriptionPlan}, {@code return JSON.parse(s)},
 * {@code s.premiumRequired=!0}), e sem match o stream volta intacto.
 *
 * Limite honesto: quotas validadas no servidor (tradução DeepL, storage do
 * Readest Cloud) continuam valendo — o servidor lê o plano real da conta.
 */
@SuppressWarnings("unused")
public final class ReadestPremiumHelper {

    private static final String CHUNK_MARKER = "/_next/static/chunks/";

    // Decode-only do JWT (módulo 703209): única ocorrência em todo o chunk na 0.12.26.
    private static final String JWT_DECODE_ANCHOR =
            "try{return JSON.parse(s)}catch(e){throw new t(";
    private static final String JWT_DECODE_REPLACEMENT =
            "try{return Object.assign(JSON.parse(s),{plan:\"pro\",customization_purchased:!0})}catch(e){throw new t(";
    private static final String JWT_DECODE_PLAIN = "return JSON.parse(s)";
    private static final String JWT_DECODE_PLAIN_REPLACEMENT =
            "return Object.assign(JSON.parse(s),{plan:\"pro\",customization_purchased:!0})";

    private static final String PREMIUM_REQUIRED_ON = "s.premiumRequired=!0";
    private static final String PREMIUM_REQUIRED_OFF = "s.premiumRequired=!1";

    private ReadestPremiumHelper() {}

    /**
     * Chamado pelo patch logo após {@code Rust.handleRequest} em
     * {@code RustWebViewClient.shouldInterceptRequest}. Devolve a resposta
     * original quando a URL não é chunk JS ou nada casa; se o stream for
     * consumido, sempre devolve uma resposta nova com stream íntegro
     * (nunca um stream já drenado).
     */
    public static WebResourceResponse rewriteResponse(
            WebResourceResponse response, WebResourceRequest request) {
        byte[] originalBytes = null;
        try {
            if (response == null || request == null) {
                return response;
            }
            Uri uri = request.getUrl();
            String url = uri == null ? "" : uri.toString();
            if (!url.contains(CHUNK_MARKER) || !url.contains(".js")) {
                return response;
            }
            InputStream input = response.getData();
            if (input == null) {
                return response;
            }
            originalBytes = readAll(input);
            String body = new String(originalBytes, StandardCharsets.UTF_8);
            String rewritten = rewrite(body);
            byte[] outBytes = rewritten.equals(body)
                    ? originalBytes
                    : rewritten.getBytes(StandardCharsets.UTF_8);
            return rebuilt(response, outBytes);
        } catch (Throwable ignored) {
            if (originalBytes != null) {
                try {
                    return rebuilt(response, originalBytes);
                } catch (Throwable ignoredAgain) {
                    return response;
                }
            }
            return response;
        }
    }

    private static String rewrite(String body) {
        String result = body;
        if (result.contains("customization_purchased")
                && result.contains("getSubscriptionPlan")) {
            if (result.contains(JWT_DECODE_ANCHOR)) {
                result = result.replace(JWT_DECODE_ANCHOR, JWT_DECODE_REPLACEMENT);
            } else if (countOccurrences(result, JWT_DECODE_PLAIN) == 1) {
                result = result.replace(JWT_DECODE_PLAIN, JWT_DECODE_PLAIN_REPLACEMENT);
            }
        }
        if (result.contains(PREMIUM_REQUIRED_ON)) {
            result = result.replace(PREMIUM_REQUIRED_ON, PREMIUM_REQUIRED_OFF);
        }
        return result;
    }

    private static WebResourceResponse rebuilt(WebResourceResponse original, byte[] bytes) {
        String mime = original.getMimeType();
        if (mime == null || mime.isEmpty()) {
            mime = "application/javascript";
        }
        String encoding = original.getEncoding();
        if (encoding == null || encoding.isEmpty()) {
            encoding = "utf-8";
        }
        WebResourceResponse copy =
                new WebResourceResponse(mime, encoding, new ByteArrayInputStream(bytes));
        try {
            Map<String, String> headers = original.getResponseHeaders();
            if (headers != null) {
                copy.setResponseHeaders(headers);
            }
        } catch (Throwable ignored) {
        }
        try {
            copy.setStatusCodeAndReasonPhrase(
                    original.getStatusCode(), original.getReasonPhrase());
        } catch (Throwable ignored) {
        }
        return copy;
    }

    private static byte[] readAll(InputStream input) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = input.read(buffer)) > 0) {
            out.write(buffer, 0, read);
        }
        try {
            input.close();
        } catch (Throwable ignored) {
        }
        return out.toByteArray();
    }

    private static int countOccurrences(String text, String needle) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(needle, index)) >= 0) {
            count++;
            index += needle.length();
        }
        return count;
    }
}
