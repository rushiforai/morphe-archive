package org.classicbudget.patch;

import android.content.Context;
import android.content.SharedPreferences;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Enable Banking "PSU headers": sent with a download the person started (Download, Refresh from the bank), so the bank
 * treats it as asked by its customer. Without them every download counts as a background access, and many banks allow
 * only about four of those a day (HTTP 429, ASPSP_RATE_LIMIT_EXCEEDED). Background downloads send none, as Enable
 * Banking requires. A bank lists the headers it requires (GET /aspsps, required_psu_headers); Enable Banking accepts
 * either all of them or none, so when one cannot be given (a referer, a location) nothing is sent.
 */
final class PsuHeaders {
    private PsuHeaders() {
    }

    /** Required headers per bank, read once from /aspsps (JSON list; "[]" = none required). */
    static String requiredKey(String bank) {
        return "psu_required|" + bank;
    }

    /** Set after the bank or Enable Banking rejected our headers once: that bank is asked without them. */
    static String offKey(String bank) {
        return "psu_off|" + bank;
    }

    /** The headers for a download the person started, or null to ask as a background download. */
    static Map<String, String> forBank(Context context, EnableBankingClient client, String bank, Object session) {
        SharedPreferences prefs = EnableBankingStore.prefs(context);
        if (prefs.getBoolean(offKey(bank), false)) return null;
        return pick(required(context, client, bank, session), values());
    }

    /** All required headers or none (null); then the user agent and the address, "as many as possible". */
    static Map<String, String> pick(List<String> required, Map<String, String> values) {
        Map<String, String> out = new LinkedHashMap<>();
        for (String name : required) {
            String value = null;
            for (Map.Entry<String, String> v : values.entrySet()) if (v.getKey().equalsIgnoreCase(name)) value = v.getValue();
            // All or none: a header we cannot give honestly (referer, location) makes it a background download.
            if (value == null) return null;
            out.put(name, value);
        }
        for (Map.Entry<String, String> v : values.entrySet()) {
            boolean listed = false;
            for (String name : out.keySet()) listed |= name.equalsIgnoreCase(v.getKey());
            if (!listed && (v.getKey().equals("Psu-User-Agent") || v.getKey().equals("Psu-Ip-Address"))) out.put(v.getKey(), v.getValue());
        }
        return out.isEmpty() ? null : out;
    }

    /** What this phone can say about the person using it now. */
    static Map<String, String> values() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put("Psu-User-Agent", "ClassicBudgetPlus (Linux; Android " + android.os.Build.VERSION.RELEASE + ")");
        String ip = address();
        if (ip != null) out.put("Psu-Ip-Address", ip);
        out.put("Psu-Accept", "application/json");
        out.put("Psu-Accept-Charset", "utf-8");
        out.put("Psu-Accept-Encoding", "identity");
        out.put("Psu-Accept-Language", Locale.getDefault().toLanguageTag());
        return out;
    }

    /**
     * The phone's own address on its network (Wi-Fi or mobile), IPv4 first. Not looked up at any outside service: the
     * public address would need one, and Enable Banking sees the real source of the request anyway.
     */
    static String address() {
        String v6 = null;
        try {
            for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!nic.isUp() || nic.isLoopback()) continue;
                for (InetAddress a : Collections.list(nic.getInetAddresses())) {
                    if (a.isLoopbackAddress() || a.isLinkLocalAddress() || a.isAnyLocalAddress()) continue;
                    if (a instanceof Inet4Address) return a.getHostAddress();
                    if (v6 == null) {
                        String text = a.getHostAddress();
                        int zone = text.indexOf('%');
                        v6 = zone > 0 ? text.substring(0, zone) : text;
                    }
                }
            }
        } catch (Exception unavailable) {
            // no address: the user agent alone still marks the person as present
        }
        return v6;
    }

    /** The bank's required headers, cached; unknown (no country, list not available) = none required. */
    @SuppressWarnings("unchecked")
    private static List<String> required(Context context, EnableBankingClient client, String bank, Object session) {
        SharedPreferences prefs = EnableBankingStore.prefs(context);
        List<String> out = new ArrayList<>();
        String cached = prefs.getString(requiredKey(bank), null);
        if (cached == null) {
            String country = prefs.getString("country|" + bank, "");
            if (country.isEmpty() && session instanceof Map && ((Map<String, Object>) session).get("aspsp") instanceof Map) {
                Object c = ((Map<String, Object>) ((Map<String, Object>) session).get("aspsp")).get("country");
                if (c instanceof String) country = (String) c;
            }
            if (country.isEmpty()) return out;
            List<String> found = new ArrayList<>();
            try {
                for (Object item : client.banks(country)) {
                    if (!(item instanceof Map) || !bank.equals(((Map<String, Object>) item).get("name"))) continue;
                    Object list = ((Map<String, Object>) item).get("required_psu_headers");
                    if (list instanceof List) for (Object name : (List<Object>) list) if (name instanceof String) found.add((String) name);
                }
            } catch (Exception unavailable) {
                return out;  // asked again next time; the download goes on with the default headers
            }
            cached = EnableBankingCore.Json.write(found);
            prefs.edit().putString(requiredKey(bank), cached).apply();
        }
        try {
            Object parsed = EnableBankingCore.Json.parse(cached);
            if (parsed instanceof List) for (Object name : (List<Object>) parsed) if (name instanceof String) out.add((String) name);
        } catch (EnableBankingCore.BankException corrupted) {
            prefs.edit().remove(requiredKey(bank)).apply();
        }
        return out;
    }
}
