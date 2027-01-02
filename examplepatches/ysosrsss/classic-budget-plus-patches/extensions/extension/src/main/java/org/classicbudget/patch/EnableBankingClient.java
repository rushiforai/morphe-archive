package org.classicbudget.patch;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only Enable Banking API client. Allowed operations mirror tools/enable_banking.py. */
public final class EnableBankingClient {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    static final String BASE = "https://api.enablebanking.com";
    private static final int LIMIT = 16 * 1024 * 1024;

    private final String appId;
    private final EnableBankingCore.Signer signer;

    public EnableBankingClient(String appId, EnableBankingCore.Signer signer) throws EnableBankingCore.BankException {
        this.appId = EnableBankingCore.uuid(appId);
        this.signer = signer;
    }

    static boolean allowed(String method, String path) {
        return ("GET".equals(method) && (path.equals("/application") || path.equals("/aspsps")
            || path.matches("/accounts/[a-fA-F0-9-]{36}/(transactions|balances)")))
            || ("POST".equals(method) && (path.equals("/auth") || path.equals("/sessions")))
            || ("DELETE".equals(method) && path.matches("/sessions/[a-fA-F0-9-]{36}"));
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> request(String method, String path, Map<String, String> query, Map<String, Object> body)
        throws Exception {
        return request(method, path, query, body, null);
    }

    /**
     * {@code psu}: the PSU headers of a person using the app right now (PsuHeaders), only for account data. A bank
     * then treats the download as asked by its customer, not as a background access limited to a few per day.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> request(String method, String path, Map<String, String> query, Map<String, Object> body,
                                       Map<String, String> psu) throws Exception {
        if (!allowed(method, path)) throw new EnableBankingCore.BankException(tr("Operation not allowed for the read-only connector.", "Niedozwolona operacja konektora tylko do odczytu."));
        StringBuilder url = new StringBuilder(BASE).append(path);
        if (query != null && !query.isEmpty()) {
            char sep = '?';
            for (Map.Entry<String, String> entry : query.entrySet()) {
                url.append(sep).append(URLEncoder.encode(entry.getKey(), "UTF-8")).append('=')
                    .append(URLEncoder.encode(entry.getValue(), "UTF-8"));
                sep = '&';
            }
        }
        HttpURLConnection connection = (HttpURLConnection) new URL(url.toString()).openConnection();
        try {
            // Never forward the bearer JWT to a redirect target.
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(45000);
            connection.setRequestMethod(method);
            connection.setRequestProperty("Authorization", "Bearer "
                + EnableBankingCore.jwt(appId, System.currentTimeMillis() / 1000, signer));
            connection.setRequestProperty("Accept", "application/json");
            if (psu != null && path.startsWith("/accounts/")) {
                for (Map.Entry<String, String> header : psu.entrySet()) connection.setRequestProperty(header.getKey(), header.getValue());
            }
            if (body != null) {
                byte[] data = EnableBankingCore.Json.write(body).getBytes(StandardCharsets.UTF_8);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(data.length);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(data);
                }
            }
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                // No retries after 401/429 and no response text in diagnostics.
                throw new EnableBankingCore.BankException(EnableBankingCore.httpMessage(status, path));
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] chunk = new byte[8192];
                int size;
                while ((size = in.read(chunk)) != -1) {
                    if (buffer.size() + size > LIMIT) throw new EnableBankingCore.BankException(tr("API response too large.", "Zbyt duża odpowiedź API."));
                    buffer.write(chunk, 0, size);
                }
            }
            Object parsed = EnableBankingCore.Json.parse(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
            if (!(parsed instanceof Map)) throw new EnableBankingCore.BankException(tr("Invalid API response format.", "Błędny format odpowiedzi API."));
            return (Map<String, Object>) parsed;
        } catch (EnableBankingCore.BankException known) {
            throw known;
        } catch (Exception network) {
            throw new EnableBankingCore.BankException(tr("Connection error with Enable Banking. Not retried automatically.", "Błąd połączenia z Enable Banking. Nie ponawiano automatycznie."));
        } finally {
            connection.disconnect();
        }
    }

    public String environment() throws Exception {
        Object env = request("GET", "/application", null, null).get("environment");
        return env instanceof String ? (String) env : tr("not given", "niepodane");
    }

    @SuppressWarnings("unchecked")
    public List<Object> banks(String country) throws Exception {
        Map<String, String> query = new LinkedHashMap<>();
        query.put("country", country);
        Object list = request("GET", "/aspsps", query, null).get("aspsps");
        if (!(list instanceof List)) throw new EnableBankingCore.BankException(tr("Invalid bank list format.", "Błędny format listy banków."));
        return (List<Object>) list;
    }

    public String startAuth(String bank, String country, String state, int days, String redirect) throws Exception {
        if (!EnableBankingCore.REDIRECTS.contains(redirect)) {
            throw new EnableBankingCore.BankException(tr("Unsupported return address.", "Nieobsługiwany adres powrotu."));
        }
        if (days < 1 || days > 180) throw new EnableBankingCore.BankException(tr("Consent validity: 1 to 180 days.", "Ważność zgody: od 1 do 180 dni."));
        Map<String, Object> access = new LinkedHashMap<>();
        java.text.SimpleDateFormat iso = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.ROOT);
        iso.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        access.put("valid_until", iso.format(new java.util.Date(System.currentTimeMillis() + days * 86400000L)));
        Map<String, Object> aspsp = new LinkedHashMap<>();
        aspsp.put("name", bank);
        aspsp.put("country", country);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("access", access);
        body.put("aspsp", aspsp);
        body.put("state", state);
        body.put("redirect_url", redirect);
        body.put("psu_type", "personal");
        body.put("language", PlusLang.polish() ? "pl" : "en");
        return EnableBankingCore.checkConsentUrl(request("POST", "/auth", null, body).get("url"));
    }

    public Map<String, Object> createSession(String code) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code);
        Map<String, Object> session = request("POST", "/sessions", null, body);
        EnableBankingCore.uuid((String) session.get("session_id"));
        return session;
    }

    /** GET /accounts/{uid}/balances: the bank's balances (booked, available...) as it reports them. */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> balances(String account) throws Exception {
        return balances(account, null);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> balances(String account, Map<String, String> psu) throws Exception {
        Object list = request("GET", "/accounts/" + EnableBankingCore.uuid(account) + "/balances", null, null, psu).get("balances");
        List<Map<String, Object>> out = new java.util.ArrayList<>();
        if (list instanceof List) for (Object item : (List<Object>) list) if (item instanceof Map) out.add((Map<String, Object>) item);
        return out;
    }

    public List<Map<String, Object>> transactions(String account, String from, String to) throws Exception {
        return transactions(account, from, to, null);
    }

    public List<Map<String, Object>> transactions(String account, String from, String to, Map<String, String> psu) throws Exception {
        final String path = "/accounts/" + EnableBankingCore.uuid(account) + "/transactions";
        final Map<String, String> query = new LinkedHashMap<>();
        query.put("date_from", from);
        query.put("date_to", to);
        // No status filter: some banks reject PDNG queries but all return booked lines this way,
        // and banks that report pending lines include them.
        query.put("strategy", "default");
        return EnableBankingCore.allPages(continuation -> {
            if (continuation != null) query.put("continuation_key", continuation);
            return request("GET", path, query, null, psu);
        });
    }
}
