package app.jumpjump.extension;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@SuppressWarnings("unused")
public final class IranRoutingRewriter {

    private static final String TAG = "JJ_ROUTE";

    private static final String[] XRAY_NARROW_KEYS = {
            "domain", "ip", "source", "user", "inboundTag", "protocol", "attrs", "process", "sourcePort"
    };

    private static final String[] SINGBOX_NARROW_KEYS = {
            "domain", "domain_suffix", "domain_keyword", "domain_regex",
            "geosite", "geoip", "source_geoip", "ip_cidr", "source_ip_cidr",
            "ip_is_private", "source_ip_is_private", "port", "port_range",
            "source_port", "source_port_range", "protocol", "process_name",
            "process_path", "package_name", "rule_set", "clash_mode",
            "inbound", "auth_user", "wifi_ssid", "wifi_bssid", "network_type",
            "invert", "rules", "ip_version"
    };

    public static volatile boolean blockAds = true;
    public static volatile String customDirectDomains = "";
    public static volatile String customBlockedDomains = "";

    private IranRoutingRewriter() {
    }

    /**
     * Injects Iran domain (geosite:ir / .ir), Iran/private IP (geoip:ir, geoip:private /
     * ip_is_private) direct bypass rules, optional geosite:ads/category-ads blocking, and
     * optional custom direct/blocked domains into Xray/Sing-box node configs inside
     * connectorStartOptions JSON.
     *
     * Guarantees idempotency: transform(transform(config)) == transform(config).
     */
    public static String rewriteConnectorOptions(String rawJson) {
        if (rawJson == null || rawJson.isEmpty()) {
            return rawJson;
        }
        try {
            JSONObject root = new JSONObject(rawJson);
            JSONArray nodes = root.optJSONArray("nodes");
            if (nodes == null || nodes.length() == 0) {
                return rawJson;
            }
            int patchedXray = 0;
            int patchedSingbox = 0;
            for (int i = 0; i < nodes.length(); i++) {
                try {
                    JSONObject node = nodes.optJSONObject(i);
                    if (node == null) {
                        continue;
                    }
                    String coreType = node.optString("coreType", "").toLowerCase(Locale.US);
                    Object cfgObj = node.opt("coreConfig");
                    if (cfgObj == null) {
                        continue;
                    }
                    boolean wasString = cfgObj instanceof String;
                    JSONObject cfg = wasString ? new JSONObject((String) cfgObj)
                            : (cfgObj instanceof JSONObject ? (JSONObject) cfgObj : null);
                    if (cfg == null) {
                        continue;
                    }

                    boolean changed = false;
                    if ("xray".equals(coreType)) {
                        changed = patchXrayConfig(cfg);
                        if (changed) {
                            patchedXray++;
                        }
                    } else if ("singbox".equals(coreType)) {
                        changed = patchSingboxConfig(cfg);
                        if (changed) {
                            patchedSingbox++;
                        }
                    }

                    if (changed) {
                        node.put("coreConfig", wasString ? cfg.toString() : cfg);
                    }
                } catch (Throwable nodeErr) {
                    Log.w(TAG, "Skipping malformed node[" + i + "]: " + nodeErr.getClass().getSimpleName());
                }
            }

            if (patchedXray > 0 || patchedSingbox > 0) {
                Log.i(TAG, "Injected Iran domain/IP bypass + adblock rules (xray=" + patchedXray + ", singbox=" + patchedSingbox + ")");
                return root.toString();
            }
            return rawJson;
        } catch (Throwable t) {
            Log.w(TAG, "rewriteConnectorOptions fallback to original: " + t.getClass().getSimpleName());
            return rawJson;
        }
    }

    private static boolean patchXrayConfig(JSONObject cfg) throws Exception {
        JSONArray outbounds = cfg.optJSONArray("outbounds");
        if (!hasOutboundTag(outbounds, "direct")) {
            return false;
        }
        JSONObject routing = cfg.optJSONObject("routing");
        if (routing == null) {
            return false;
        }
        JSONArray rules = routing.optJSONArray("rules");
        if (rules == null) {
            return false;
        }

        // Collect already-present direct/block entries across all existing rules for duplicate-free idempotency.
        Set<String> existingDirectDomains = new HashSet<>();
        Set<String> existingDirectIps = new HashSet<>();
        Set<String> existingBlockDomains = new HashSet<>();
        boolean hasBlockOutbound = hasOutboundTag(outbounds, "block");
        int catchAllIdx = rules.length();

        for (int i = 0; i < rules.length(); i++) {
            JSONObject r = rules.optJSONObject(i);
            if (r == null) {
                continue;
            }
            String outTag = r.optString("outboundTag", "");
            if ("direct".equals(outTag)) {
                collectStrings(r.optJSONArray("domain"), existingDirectDomains);
                collectStrings(r.optJSONArray("ip"), existingDirectIps);
            } else if ("block".equals(outTag)) {
                collectStrings(r.optJSONArray("domain"), existingBlockDomains);
            } else if (catchAllIdx == rules.length() && isXrayCatchAllProxyRule(r)) {
                catchAllIdx = i;
            }
        }

        // Desired direct domains (canonical deduplicated order)
        LinkedHashSet<String> missingDirectDomains = new LinkedHashSet<>();
        addIfMissing(missingDirectDomains, existingDirectDomains, "geosite:ir");
        for (String entry : parseEntries(customDirectDomains)) {
            addIfMissing(missingDirectDomains, existingDirectDomains, toXrayDomain(entry));
        }

        // Desired direct IPs
        LinkedHashSet<String> missingDirectIps = new LinkedHashSet<>();
        addIfMissing(missingDirectIps, existingDirectIps, "geoip:ir");
        addIfMissing(missingDirectIps, existingDirectIps, "geoip:private");

        // Desired blocked domains
        LinkedHashSet<String> missingBlockDomains = new LinkedHashSet<>();
        if (hasBlockOutbound) {
            if (blockAds) {
                addIfMissing(missingBlockDomains, existingBlockDomains, "geosite:ads");
                addIfMissing(missingBlockDomains, existingBlockDomains, "geosite:category-ads");
            }
            for (String entry : parseEntries(customBlockedDomains)) {
                addIfMissing(missingBlockDomains, existingBlockDomains, toXrayDomain(entry));
            }
        }

        List<JSONObject> toInsert = new ArrayList<>();
        if (!missingBlockDomains.isEmpty()) {
            JSONObject adsBlockRule = new JSONObject();
            adsBlockRule.put("type", "field");
            adsBlockRule.put("ruleTag", "jj-ads-block");
            adsBlockRule.put("domain", new JSONArray(missingBlockDomains));
            adsBlockRule.put("outboundTag", "block");
            toInsert.add(adsBlockRule);
        }
        if (!missingDirectDomains.isEmpty()) {
            JSONObject irDomainRule = new JSONObject();
            irDomainRule.put("type", "field");
            irDomainRule.put("ruleTag", "jj-ir-domains");
            irDomainRule.put("domain", new JSONArray(missingDirectDomains));
            irDomainRule.put("outboundTag", "direct");
            toInsert.add(irDomainRule);
        }
        if (!missingDirectIps.isEmpty()) {
            JSONObject irIpRule = new JSONObject();
            irIpRule.put("type", "field");
            irIpRule.put("ruleTag", "jj-ir-ips");
            irIpRule.put("ip", new JSONArray(missingDirectIps));
            irIpRule.put("outboundTag", "direct");
            toInsert.add(irIpRule);
        }

        if (toInsert.isEmpty()) {
            return false;
        }

        // Preserve IPOnDemand whenever inserting/ensuring geoip:ir / geoip:private rules.
        routing.put("domainStrategy", "IPOnDemand");

        JSONArray updated = insertBeforeIndex(rules, catchAllIdx, toInsert);
        routing.put("rules", updated);
        return true;
    }

    private static boolean patchSingboxConfig(JSONObject cfg) throws Exception {
        JSONArray outbounds = cfg.optJSONArray("outbounds");
        if (!hasOutboundTag(outbounds, "direct")) {
            return false;
        }
        JSONObject route = cfg.optJSONObject("route");
        if (route == null) {
            return false;
        }
        JSONArray rules = route.optJSONArray("rules");
        if (rules == null) {
            return false;
        }

        // Note: JumpJump's libgojni.so ships no Sing-box geoip.db/geosite.db/rule-sets,
        // so Sing-box receives .ir suffix, ip_is_private, and explicit custom domain rules only.
        Set<String> existingDirectSuffix = new HashSet<>();
        Set<String> existingDirectFull = new HashSet<>();
        Set<String> existingDirectKey = new HashSet<>();
        Set<String> existingBlockSuffix = new HashSet<>();
        Set<String> existingBlockFull = new HashSet<>();
        Set<String> existingBlockKey = new HashSet<>();
        boolean hasPrivateIp = false;
        boolean hasBlockOutbound = hasOutboundTag(outbounds, "block");
        int catchAllIdx = rules.length();

        for (int i = 0; i < rules.length(); i++) {
            JSONObject r = rules.optJSONObject(i);
            if (r == null) {
                continue;
            }
            String outbound = r.optString("outbound", "");
            if ("direct".equals(outbound)) {
                collectStrings(r.optJSONArray("domain_suffix"), existingDirectSuffix);
                collectStrings(r.optJSONArray("domain"), existingDirectFull);
                collectStrings(r.optJSONArray("domain_keyword"), existingDirectKey);
                if (r.optBoolean("ip_is_private", false)) {
                    hasPrivateIp = true;
                }
            } else if ("block".equals(outbound)) {
                collectStrings(r.optJSONArray("domain_suffix"), existingBlockSuffix);
                collectStrings(r.optJSONArray("domain"), existingBlockFull);
                collectStrings(r.optJSONArray("domain_keyword"), existingBlockKey);
            } else if (catchAllIdx == rules.length() && isSingboxCatchAllProxyRule(r)) {
                catchAllIdx = i;
            }
        }

        List<JSONObject> toInsert = new ArrayList<>();

        if (hasBlockOutbound) {
            LinkedHashSet<String> bSuffix = new LinkedHashSet<>();
            LinkedHashSet<String> bFull = new LinkedHashSet<>();
            LinkedHashSet<String> bKey = new LinkedHashSet<>();
            for (String entry : parseEntries(customBlockedDomains)) {
                addSingboxEntryIfMissing(entry, existingBlockSuffix, existingBlockFull, existingBlockKey, bSuffix, bFull, bKey);
            }
            if (!bSuffix.isEmpty() || !bFull.isEmpty() || !bKey.isEmpty()) {
                JSONObject blockRule = new JSONObject();
                if (!bSuffix.isEmpty()) blockRule.put("domain_suffix", new JSONArray(bSuffix));
                if (!bFull.isEmpty()) blockRule.put("domain", new JSONArray(bFull));
                if (!bKey.isEmpty()) blockRule.put("domain_keyword", new JSONArray(bKey));
                blockRule.put("outbound", "block");
                toInsert.add(blockRule);
            }
        }

        LinkedHashSet<String> dSuffix = new LinkedHashSet<>();
        LinkedHashSet<String> dFull = new LinkedHashSet<>();
        LinkedHashSet<String> dKey = new LinkedHashSet<>();
        addIfMissing(dSuffix, existingDirectSuffix, ".ir");
        for (String entry : parseEntries(customDirectDomains)) {
            addSingboxEntryIfMissing(entry, existingDirectSuffix, existingDirectFull, existingDirectKey, dSuffix, dFull, dKey);
        }
        if (!dSuffix.isEmpty() || !dFull.isEmpty() || !dKey.isEmpty()) {
            JSONObject irRule = new JSONObject();
            if (!dSuffix.isEmpty()) irRule.put("domain_suffix", new JSONArray(dSuffix));
            if (!dFull.isEmpty()) irRule.put("domain", new JSONArray(dFull));
            if (!dKey.isEmpty()) irRule.put("domain_keyword", new JSONArray(dKey));
            irRule.put("outbound", "direct");
            toInsert.add(irRule);
        }

        if (!hasPrivateIp) {
            JSONObject privRule = new JSONObject();
            privRule.put("ip_is_private", true);
            privRule.put("outbound", "direct");
            toInsert.add(privRule);
        }

        if (toInsert.isEmpty()) {
            return false;
        }

        JSONArray updated = insertBeforeIndex(rules, catchAllIdx, toInsert);
        route.put("rules", updated);
        return true;
    }

    private static boolean isXrayCatchAllProxyRule(JSONObject r) {
        String type = r.optString("type", "field");
        if (!type.isEmpty() && !"field".equals(type)) {
            return false;
        }
        String outboundTag = r.optString("outboundTag", "");
        if (outboundTag.isEmpty() || "direct".equals(outboundTag) || "block".equals(outboundTag)) {
            return false;
        }
        for (String key : XRAY_NARROW_KEYS) {
            if (r.has(key) && !r.isNull(key)) {
                return false;
            }
        }
        String port = r.optString("port", "").trim();
        if (!port.isEmpty() && !"0-65535".equals(port)) {
            return false;
        }
        String network = r.optString("network", "").trim().toLowerCase(Locale.US);
        if (!network.isEmpty()) {
            boolean hasTcp = network.contains("tcp");
            boolean hasUdp = network.contains("udp");
            // Match either a combined tcp,udp catch-all or JumpJump's split port "0-65535" tcp/udp catch-all pair.
            if (!"0-65535".equals(port) && (!hasTcp || !hasUdp)) {
                return false;
            }
            if (!hasTcp && !hasUdp) {
                return false;
            }
        }
        return true;
    }

    private static boolean isSingboxCatchAllProxyRule(JSONObject r) {
        String type = r.optString("type", "");
        if ("logical".equals(type)) {
            return false;
        }
        String action = r.optString("action", "");
        if (!action.isEmpty() && !"route".equals(action)) {
            return false;
        }
        String outbound = r.optString("outbound", "");
        if (outbound.isEmpty() || "direct".equals(outbound) || "block".equals(outbound)) {
            return false;
        }
        for (String key : SINGBOX_NARROW_KEYS) {
            if (r.has(key) && !r.isNull(key)) {
                return false;
            }
        }
        if (r.has("network") && !r.isNull("network")) {
            boolean hasTcp = false;
            boolean hasUdp = false;
            Object netObj = r.opt("network");
            if (netObj instanceof JSONArray) {
                JSONArray arr = (JSONArray) netObj;
                for (int i = 0; i < arr.length(); i++) {
                    String s = arr.optString(i, "").toLowerCase(Locale.US);
                    if ("tcp".equals(s)) hasTcp = true;
                    if ("udp".equals(s)) hasUdp = true;
                }
            } else if (netObj instanceof String) {
                String s = ((String) netObj).toLowerCase(Locale.US);
                hasTcp = s.contains("tcp");
                hasUdp = s.contains("udp");
            }
            if (!hasTcp || !hasUdp) {
                return false;
            }
        }
        return true;
    }

    private static JSONArray insertBeforeIndex(JSONArray rules, int insertAt, List<JSONObject> toInsert) throws Exception {
        JSONArray updated = new JSONArray();
        int clamped = Math.max(0, Math.min(insertAt, rules.length()));
        for (int i = 0; i < rules.length(); i++) {
            if (i == clamped) {
                for (JSONObject nr : toInsert) {
                    updated.put(nr);
                }
            }
            updated.put(rules.get(i));
        }
        if (clamped == rules.length()) {
            for (JSONObject nr : toInsert) {
                updated.put(nr);
            }
        }
        return updated;
    }

    private static void collectStrings(JSONArray arr, Set<String> out) {
        if (arr == null) {
            return;
        }
        for (int i = 0; i < arr.length(); i++) {
            String s = arr.optString(i, "");
            if (!s.isEmpty()) {
                out.add(s);
            }
        }
    }

    private static void addIfMissing(Set<String> target, Set<String> existing, String value) {
        if (value == null || value.isEmpty() || existing.contains(value)) {
            return;
        }
        target.add(value);
    }

    private static List<String> parseEntries(String raw) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        if (raw == null || raw.trim().isEmpty()) {
            return new ArrayList<>(out);
        }
        for (String part : raw.split("[,\\n;]")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            int colon = trimmed.indexOf(':');
            if (colon > 0) {
                String prefix = trimmed.substring(0, colon).toLowerCase(Locale.US);
                String body = trimmed.substring(colon + 1).trim();
                if (body.isEmpty()) {
                    continue;
                }
                if ("regexp".equals(prefix)) {
                    // Preserve regex case sensitivity.
                    out.add("regexp:" + body);
                } else {
                    out.add(prefix + ":" + body.toLowerCase(Locale.US));
                }
            } else {
                out.add(trimmed.toLowerCase(Locale.US));
            }
        }
        return new ArrayList<>(out);
    }

    private static String toXrayDomain(String entry) {
        if (entry.startsWith("geosite:") || entry.startsWith("full:")
                || entry.startsWith("regexp:") || entry.startsWith("keyword:")) {
            return entry;
        }
        if (entry.startsWith("domain:")) {
            String d = entry.substring(7);
            return "domain:" + (d.startsWith(".") ? d.substring(1) : d);
        }
        return "domain:" + (entry.startsWith(".") ? entry.substring(1) : entry);
    }

    private static void addSingboxEntryIfMissing(
            String entry,
            Set<String> existingSuffix,
            Set<String> existingFull,
            Set<String> existingKey,
            Set<String> outSuffix,
            Set<String> outFull,
            Set<String> outKey
    ) {
        if (entry.startsWith("geosite:") || entry.startsWith("regexp:")) {
            return;
        }
        if (entry.startsWith("full:")) {
            addIfMissing(outFull, existingFull, entry.substring(5));
        } else if (entry.startsWith("keyword:")) {
            addIfMissing(outKey, existingKey, entry.substring(8));
        } else if (entry.startsWith("domain:")) {
            String d = entry.substring(7);
            String val = d.startsWith(".") ? d : "." + d;
            addIfMissing(outSuffix, existingSuffix, val);
        } else {
            String val = entry.startsWith(".") ? entry : "." + entry;
            addIfMissing(outSuffix, existingSuffix, val);
        }
    }

    private static boolean hasOutboundTag(JSONArray outbounds, String tag) {
        if (outbounds == null) {
            return false;
        }
        for (int i = 0; i < outbounds.length(); i++) {
            JSONObject o = outbounds.optJSONObject(i);
            if (o != null && tag.equals(o.optString("tag"))) {
                return true;
            }
        }
        return false;
    }
}
