package org.classicbudget.patch;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Pure Java part of the read-only Enable Banking client: no Android types, so the host contracts
 * exercise exactly the code that runs on the phone. Mirrors tools/enable_banking.py.
 */
public final class EnableBankingCore {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    /**
     * Static relay page (no storage, no scripts from elsewhere): it hands state and code to the app
     * through {@link #APP_SCHEME}. The code alone is useless without the key in this phone's Keystore.
     */
    public static final String REDIRECT_PAGE = "https://ysosrsss.github.io/classic-budget-plus-patches/enablebanking/";
    public static final String APP_SCHEME = "cbplus-enablebanking";
    /** Fallback without the relay page: nothing listens there, the owner pastes the final address. */
    public static final String REDIRECT = "https://127.0.0.1:8789/callback";
    /** Accepted only by SANDBOX applications; PRODUCTION rejects http redirects. */
    public static final String REDIRECT_HTTP = "http://127.0.0.1:8789/callback";
    public static final List<String> REDIRECTS = Arrays.asList(REDIRECT_PAGE, REDIRECT, REDIRECT_HTTP);
    public static final long MANUAL_WINDOW_SECONDS = 1800;
    static final List<String> AUTH_HOSTS = Arrays.asList(
        "auth.enablebanking.com", "tilisy.enablebanking.com", "tilisy-sandbox.enablebanking.com");

    private EnableBankingCore() {
    }

    public static final class BankException extends Exception {
        public BankException(String message) {
            super(message);
        }
    }

    /** Signs with a key that never leaves the Android Keystore (or a test key on the host). */
    public interface Signer {
        byte[] sign(byte[] message) throws Exception;
    }

    // ---------------------------------------------------------------- base64url / JWT

    private static final char[] B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_".toCharArray();

    public static String base64Url(byte[] data) {
        StringBuilder out = new StringBuilder((data.length * 4 + 2) / 3);
        for (int i = 0; i < data.length; i += 3) {
            int b = (data[i] & 0xff) << 16 | (i + 1 < data.length ? (data[i + 1] & 0xff) << 8 : 0)
                | (i + 2 < data.length ? data[i + 2] & 0xff : 0);
            out.append(B64[b >> 18 & 63]).append(B64[b >> 12 & 63]);
            if (i + 1 < data.length) out.append(B64[b >> 6 & 63]);
            if (i + 2 < data.length) out.append(B64[b & 63]);
        }
        return out.toString();
    }

    /** Standard base64 with padding and line breaks every 64 characters, for PEM. */
    public static String pem(String label, byte[] der) {
        String b64 = base64Url(der).replace('-', '+').replace('_', '/');
        while (b64.length() % 4 != 0) b64 += "=";
        StringBuilder out = new StringBuilder("-----BEGIN " + label + "-----\n");
        for (int i = 0; i < b64.length(); i += 64) out.append(b64, i, Math.min(b64.length(), i + 64)).append('\n');
        return out.append("-----END ").append(label).append("-----\n").toString();
    }

    public static String jwtSigningInput(String appId, long now) throws BankException {
        String kid = uuid(appId);
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("typ", "JWT");
        header.put("alg", "RS256");
        header.put("kid", kid);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("iss", "enablebanking.com");
        payload.put("aud", "api.enablebanking.com");
        payload.put("iat", now);
        payload.put("exp", now + 300);
        return base64Url(Json.write(header).getBytes(StandardCharsets.UTF_8)) + "."
            + base64Url(Json.write(payload).getBytes(StandardCharsets.UTF_8));
    }

    public static String jwt(String appId, long now, Signer signer) throws Exception {
        String input = jwtSigningInput(appId, now);
        return input + "." + base64Url(signer.sign(input.getBytes(StandardCharsets.US_ASCII)));
    }

    public static String uuid(String value) throws BankException {
        try {
            String text = value == null ? "" : value.trim();
            if (!text.matches("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")) throw new IllegalArgumentException();
            return UUID.fromString(text).toString();
        } catch (IllegalArgumentException invalid) {
            throw new BankException(tr("Invalid identifier (UUID).", "Nieprawidłowy identyfikator (UUID)."));
        }
    }

    /** Our own explanation per status; the response body is never shown. */
    public static String httpMessage(int status, String path) {
        String hint = "";
        if (status == 401) hint = tr(" This phone's key does not match the application with this ID (a different certificate in the panel?), or the bank's consent has ended: renew it.", " Klucz tego telefonu nie pasuje do aplikacji o tym identyfikatorze (inny certyfikat w panelu?) albo zgoda banku wygasła: odnów ją.");
        else if (status == 403 && path.startsWith("/aspsps")) hint = tr(" The application in the panel is inactive: link accounts via “Activate by linking accounts”.", " Aplikacja w panelu jest nieaktywna: połącz rachunki przez „Activate by linking accounts”.");
        else if (status == 403) hint = tr(" No access: the application is inactive or the account is not linked in the panel.", " Brak dostępu: aplikacja nieaktywna albo rachunek nie jest połączony w panelu.");
        else if (status == 422 && path.equals("/auth")) hint = tr(" The return address (Redirect URL) is not added in the panel, or the bank rejected the consent parameters.", " Adres powrotu nie jest dodany w panelu albo bank odrzucił parametry zgody.");
        else if (status == 429) hint = tr(" The bank limited downloads (often about 4 background downloads a day). Try again in a few hours; background download once a day or only on demand leaves the limit for your own downloads.", " Bank ograniczył liczbę pobrań (często ok. 4 pobrania w tle na dobę). Spróbuj za kilka godzin; pobieranie w tle raz na dobę albo tylko na żądanie zostawia limit na Twoje pobrania.");
        // What happened first; the number is for a report ("HTTP 429" is also what BankSync looks for).
        if (hint.isEmpty()) hint = status >= 500 ? tr("The bank or Enable Banking has a failure. Try again later.", "Awaria po stronie banku albo Enable Banking. Spróbuj później.")
            : tr("Enable Banking refused the request.", "Enable Banking odrzucił zapytanie.");
        return hint.trim() + tr(" Not retried automatically.", " Nie ponawiano automatycznie.") + " (HTTP " + status + ")";
    }

    // ---------------------------------------------------------------- consent

    public static String checkConsentUrl(Object url) throws BankException {
        try {
            URI uri = new URI((String) url);
            if ("https".equals(uri.getScheme()) && AUTH_HOSTS.contains(uri.getHost()) && uri.getUserInfo() == null
                && (uri.getPort() == -1 || uri.getPort() == 443)) return (String) url;
        } catch (Exception ignored) {
            // fall through: same message for every malformed answer
        }
        throw new BankException(tr("The API returned an unexpected consent URL.", "API zwróciło nieoczekiwany adres zgody."));
    }

    /**
     * Accepts the app link from the relay page, the relay page address itself (pasted), or the pasted
     * 127.0.0.1 address. State, single code and time window are checked the same way for all three.
     */
    public static String validateCallback(String address, String expectedState, long started, long now) throws BankException {
        URI uri;
        try {
            uri = new URI(address == null ? "" : address.trim());
        } catch (Exception invalid) {
            throw new BankException(tr("Invalid return address.", "Nieprawidłowy adres powrotu."));
        }
        URI page = URI.create(REDIRECT_PAGE);
        boolean local = ("https".equals(uri.getScheme()) || "http".equals(uri.getScheme())) && "127.0.0.1".equals(uri.getHost())
            && uri.getPort() == 8789 && "/callback".equals(uri.getPath());
        boolean relay = "https".equals(uri.getScheme()) && page.getHost().equals(uri.getHost()) && uri.getPort() == -1
            && (page.getPath().equals(uri.getPath()) || (page.getPath() + "index.html").equals(uri.getPath()));
        boolean app = APP_SCHEME.equals(uri.getScheme()) && "callback".equals(uri.getHost())
            && (uri.getPath() == null || uri.getPath().isEmpty() || "/".equals(uri.getPath()));
        if (!(local || relay || app) || uri.getUserInfo() != null || now - started > MANUAL_WINDOW_SECONDS || now < started) {
            throw new BankException(tr("Invalid or expired return address. Start the consent again.", "Nieprawidłowy lub wygasły adres powrotu. Rozpocznij zgodę ponownie."));
        }
        Map<String, List<String>> query = query(uri.getRawQuery());
        List<String> state = query.get("state");
        if (state == null || state.size() != 1 || !MessageDigest.isEqual(
            state.get(0).getBytes(StandardCharsets.UTF_8), expectedState.getBytes(StandardCharsets.UTF_8))) {
            throw new BankException(tr("The return address does not match the consent that was started.", "Adres powrotu nie pasuje do rozpoczętej zgody."));
        }
        if (query.containsKey("error")) throw new BankException(tr("The bank did not grant consent.", "Bank nie udzielił zgody."));
        List<String> code = query.get("code");
        if (code == null || code.size() != 1 || code.get(0).isEmpty() || code.get(0).length() > 4096) {
            throw new BankException(tr("The pasted address has no valid authorization code. Start the consent again.", "We wklejonym adresie nie ma poprawnego kodu autoryzacji. Rozpocznij zgodę ponownie."));
        }
        return code.get(0);
    }

    private static Map<String, List<String>> query(String raw) throws BankException {
        Map<String, List<String>> result = new LinkedHashMap<>();
        if (raw == null) return result;
        try {
            for (String part : raw.split("&")) {
                if (part.isEmpty()) continue;
                int eq = part.indexOf('=');
                String key = URLDecoder.decode(eq < 0 ? part : part.substring(0, eq), "UTF-8");
                String value = eq < 0 ? "" : URLDecoder.decode(part.substring(eq + 1), "UTF-8");
                if (!result.containsKey(key)) result.put(key, new ArrayList<String>());
                result.get(key).add(value);
            }
        } catch (Exception invalid) {
            throw new BankException(tr("Invalid return address.", "Nieprawidłowy adres powrotu."));
        }
        return result;
    }

    // ---------------------------------------------------------------- transactions

    /** One page request; the client implements it over HTTPS, the contracts with fixtures. */
    public interface Pages {
        Map<String, Object> page(String continuationKey) throws Exception;
    }

    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> allPages(Pages pages) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String continuation = null;
        for (int i = 0; i < 1000; i++) {
            Map<String, Object> page = pages.page(continuation);
            Object list = page.get("transactions");
            if (!(list instanceof List)) throw new BankException(tr("Incomplete transaction list response.", "Niepełna odpowiedź listy operacji."));
            for (Object item : (List<Object>) list) {
                if (!(item instanceof Map)) throw new BankException(tr("Incomplete transaction list response.", "Niepełna odpowiedź listy operacji."));
                result.add((Map<String, Object>) item);
            }
            Object next = page.get("continuation_key");
            if (next == null || "".equals(next)) return dated(result);
            if (!(next instanceof String) || !seen.add((String) next)) {
                throw new BankException(tr("The bank kept sending the same page of transactions, so nothing is shown. Try again later.", "Bank przysyłał w kółko tę samą stronę operacji, więc nic nie pokazano. Spróbuj później."));
            }
            continuation = (String) next;
        }
        throw new BankException(tr("The bank sent too many pages of transactions, so nothing is shown.", "Bank przysłał zbyt wiele stron operacji, więc nic nie pokazano."));
    }

    /**
     * Without lines that are not booked and have no date at all: there is nothing to show or enter yet, and they come
     * back with a date. A booked line without a date stays and stops the bank, as every other incomplete one.
     */
    private static List<Map<String, Object>> dated(List<Map<String, Object>> transactions) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> tx : transactions) {
            boolean waiting = tx.get("status") instanceof String && !"BOOK".equals(tx.get("status"));
            if (!waiting || tx.get("booking_date") != null || tx.get("transaction_date") != null || tx.get("value_date") != null) result.add(tx);
        }
        return result;
    }

    /** Anything ambiguous in a line stops that bank: nothing is guessed. */
    @SuppressWarnings("unchecked")
    public static BankRow normalize(Map<String, Object> tx, String accountHash) throws BankException {
        try {
            Object status = tx.get("status");
            // BOOK and PDNG are imported; any other bank status (CNCL, RJCT, HOLD, …) is shown but never written.
            if (!(status instanceof String) || !((String) status).matches("[A-Z]{4}")) throw new IllegalArgumentException();
            Map<String, Object> value = (Map<String, Object>) tx.get("transaction_amount");
            String currency = (String) value.get("currency");
            BigDecimal number = new BigDecimal((String) value.get("amount"));
            if (number.signum() < 0 || number.scale() > 12 || number.precision() > 30) throw new IllegalArgumentException();
            String direction = (String) tx.get("credit_debit_indicator");
            if (!("CRDT".equals(direction) || "DBIT".equals(direction)) || currency == null || !currency.matches("[A-Z]{3}")) {
                throw new IllegalArgumentException();
            }
            BigDecimal signed = ("DBIT".equals(direction) ? number.negate() : number);
            // Lines that are not booked (pending, held, cancelled) often have no booking date: the transaction or value date then.
            Object date = tx.get("booking_date");
            if (date == null && !"BOOK".equals(status)) date = tx.get("transaction_date") != null ? tx.get("transaction_date") : tx.get("value_date");
            String booked = (String) date;
            if (booked == null || !booked.matches("\\d{4}-\\d{2}-\\d{2}")) throw new IllegalArgumentException();
            Object party = tx.get("DBIT".equals(direction) ? "creditor" : "debtor");
            Object name = party instanceof Map ? ((Map<String, Object>) party).get("name") : null;
            Object remittance = tx.get("remittance_information");
            List<String> memo = new ArrayList<>();
            if (remittance != null) {
                for (Object line : (List<Object>) remittance) memo.add((String) line);
            }
            Object reference = tx.get("entry_reference");
            BankRow row = new BankRow();
            row.date = booked;
            row.valueDate = tx.get("value_date") instanceof String ? (String) tx.get("value_date") : booked;
            // The purchase day (card payments are booked a day or more later). Never after the booking day: a date
            // after it would be a bank's error, and the booking day is then the safer choice.
            Object made = tx.get("transaction_date");
            if (made instanceof String && ((String) made).matches("\\d{4}-\\d{2}-\\d{2}") && ((String) made).compareTo(booked) <= 0) {
                row.purchaseDate = (String) made;
            }
            row.kind = "Enable Banking";
            row.pending = "PDNG".equals(status);
            row.reverted = !"BOOK".equals(status) && !"PDNG".equals(status);
            row.amount = signed.toPlainString();
            row.currency = currency;
            row.payee = name instanceof String ? (String) name : "";
            row.memo = join(memo);
            row.bankRemittance = memo;
            Object code = tx.get("bank_transaction_code");
            if (code instanceof Map && ((Map<String, Object>) code).get("code") instanceof String) {
                row.typeCode = ((String) ((Map<String, Object>) code).get("code")).trim();
            }
            row.sourceId = reference instanceof String && !((String) reference).isEmpty()
                ? sha256Hex(accountHash + "\0" + reference) : "";
            return row;
        } catch (BankException known) {
            throw known;
        } catch (Exception invalid) {
            throw new BankException(tr("The bank sent a transaction with incomplete data, so nothing from it is shown.", "Bank podał operację z niepełnymi danymi, więc nic z niego nie pokazano."));
        }
    }

    private static String join(List<String> parts) {
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (out.length() > 0) out.append(" | ");
            out.append(part);
        }
        return out.toString();
    }

    public static String sha256Hex(String text) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        StringBuilder out = new StringBuilder();
        for (byte b : digest) out.append(String.format("%02x", b & 0xff));
        return out.toString();
    }

    // ---------------------------------------------------------------- balances

    /** One bank balance in the budget currency. */
    public static final class Balance {
        public String type, label, amount, date;
    }

    private static final String[] BALANCE_ORDER = {"ITAV", "CLAV", "XPCD", "ITBD", "CLBD", "OPBD"};

    /**
     * Balances of the budget currency, one per kind, most useful first: available (what the bank's own app shows,
     * holds included), then booked. Unknown kinds keep their code. Amounts stay as the bank wrote them.
     */
    @SuppressWarnings("unchecked")
    public static List<Balance> balances(List<Map<String, Object>> raw, String currency) {
        List<Balance> out = new ArrayList<>();
        Set<String> labels = new HashSet<>();
        List<Map<String, Object>> sorted = new ArrayList<>(raw);
        java.util.Collections.sort(sorted, (a, b) -> Integer.compare(rank(a.get("balance_type")), rank(b.get("balance_type"))));
        for (Map<String, Object> item : sorted) {
            Object money = item.get("balance_amount");
            if (!(money instanceof Map)) continue;
            Object amount = ((Map<String, Object>) money).get("amount");
            if (!(amount instanceof String) || !currency.equals(((Map<String, Object>) money).get("currency"))) continue;
            try {
                new BigDecimal((String) amount);
            } catch (NumberFormatException bad) {
                continue;
            }
            String type = item.get("balance_type") instanceof String ? (String) item.get("balance_type") : "?";
            String label = type.equals("ITAV") || type.equals("CLAV") ? "dostępne" : type.equals("XPCD") ? "oczekiwane"
                : type.equals("ITBD") || type.equals("CLBD") ? "zaksięgowane" : type.equals("OPBD") ? "na początek dnia" : type;
            if (!labels.add(label)) continue;
            Balance b = new Balance();
            b.type = type;
            b.label = label;
            b.amount = (String) amount;
            b.date = item.get("reference_date") instanceof String ? (String) item.get("reference_date") : "";
            out.add(b);
        }
        return out;
    }

    /**
     * Two bank accounts that feed one YNAB account: their balances added up kind by kind. Only kinds both accounts
     * give are kept (booked + available of one and booked only of the other gives booked); empty when nothing is common.
     */
    public static List<Balance> sumBalances(List<Balance> first, List<Balance> second) {
        List<Balance> out = new ArrayList<>();
        for (Balance a : first) {
            for (Balance b : second) {
                if (!a.label.equals(b.label)) continue;
                Balance sum = new Balance();
                sum.type = a.type;
                sum.label = a.label;
                sum.amount = new BigDecimal(a.amount).add(new BigDecimal(b.amount)).toPlainString();
                // The older date: the sum is only as fresh as its older part.
                sum.date = a.date.compareTo(b.date) <= 0 ? a.date : b.date;
                out.add(sum);
                break;
            }
        }
        return out;
    }

    private static int rank(Object type) {
        for (int i = 0; i < BALANCE_ORDER.length; i++) if (BALANCE_ORDER[i].equals(type)) return i;
        return BALANCE_ORDER.length;
    }

    // ---------------------------------------------------------------- minimal JSON

    /** Small strict JSON reader/writer; Android's org.json is not available to the host contracts. */
    public static final class Json {
        private final String text;
        private int at;

        private Json(String text) {
            this.text = text;
        }

        public static Object parse(String text) throws BankException {
            Json json = new Json(text);
            try {
                Object value = json.value(0);
                json.space();
                if (json.at != text.length()) throw new IllegalArgumentException();
                return value;
            } catch (RuntimeException invalid) {
                throw new BankException(tr("Invalid API response format.", "Błędny format odpowiedzi API."));
            }
        }

        private void space() {
            while (at < text.length() && " \t\r\n".indexOf(text.charAt(at)) >= 0) at++;
        }

        private Object value(int depth) {
            if (depth > 64) throw new IllegalArgumentException();
            space();
            char c = text.charAt(at);
            if (c == '{') {
                at++;
                Map<String, Object> map = new LinkedHashMap<>();
                space();
                if (text.charAt(at) == '}') {
                    at++;
                    return map;
                }
                while (true) {
                    space();
                    String key = string();
                    space();
                    expect(':');
                    map.put(key, value(depth + 1));
                    space();
                    if (text.charAt(at) == ',') {
                        at++;
                        continue;
                    }
                    expect('}');
                    return map;
                }
            }
            if (c == '[') {
                at++;
                List<Object> list = new ArrayList<>();
                space();
                if (text.charAt(at) == ']') {
                    at++;
                    return list;
                }
                while (true) {
                    list.add(value(depth + 1));
                    space();
                    if (text.charAt(at) == ',') {
                        at++;
                        continue;
                    }
                    expect(']');
                    return list;
                }
            }
            if (c == '"') return string();
            if (text.startsWith("true", at)) {
                at += 4;
                return Boolean.TRUE;
            }
            if (text.startsWith("false", at)) {
                at += 5;
                return Boolean.FALSE;
            }
            if (text.startsWith("null", at)) {
                at += 4;
                return null;
            }
            int start = at;
            while (at < text.length() && "+-0123456789.eE".indexOf(text.charAt(at)) >= 0) at++;
            if (start == at) throw new IllegalArgumentException();
            return new BigDecimal(text.substring(start, at));
        }

        private void expect(char c) {
            if (text.charAt(at) != c) throw new IllegalArgumentException();
            at++;
        }

        private String string() {
            expect('"');
            StringBuilder out = new StringBuilder();
            while (true) {
                char c = text.charAt(at++);
                if (c == '"') return out.toString();
                if (c < 0x20) throw new IllegalArgumentException();
                if (c != '\\') {
                    out.append(c);
                    continue;
                }
                char e = text.charAt(at++);
                switch (e) {
                    case '"': case '\\': case '/': out.append(e); break;
                    case 'b': out.append('\b'); break;
                    case 'f': out.append('\f'); break;
                    case 'n': out.append('\n'); break;
                    case 'r': out.append('\r'); break;
                    case 't': out.append('\t'); break;
                    case 'u':
                        out.append((char) Integer.parseInt(text.substring(at, at + 4), 16));
                        at += 4;
                        break;
                    default: throw new IllegalArgumentException();
                }
            }
        }

        @SuppressWarnings("unchecked")
        public static String write(Object value) {
            if (value == null) return "null";
            if (value instanceof String) return quote((String) value);
            if (value instanceof Number || value instanceof Boolean) return value.toString();
            StringBuilder out = new StringBuilder();
            if (value instanceof Map) {
                out.append('{');
                for (Map.Entry<String, Object> entry : ((Map<String, Object>) value).entrySet()) {
                    if (out.length() > 1) out.append(',');
                    out.append(quote(entry.getKey())).append(':').append(write(entry.getValue()));
                }
                return out.append('}').toString();
            }
            if (value instanceof List) {
                out.append('[');
                for (Object item : (List<Object>) value) {
                    if (out.length() > 1) out.append(',');
                    out.append(write(item));
                }
                return out.append(']').toString();
            }
            throw new IllegalArgumentException("unsupported JSON value");
        }

        private static String quote(String text) {
            StringBuilder out = new StringBuilder("\"");
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == '"' || c == '\\') out.append('\\').append(c);
                else if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                else out.append(c);
            }
            return out.append('"').toString();
        }
    }
}
