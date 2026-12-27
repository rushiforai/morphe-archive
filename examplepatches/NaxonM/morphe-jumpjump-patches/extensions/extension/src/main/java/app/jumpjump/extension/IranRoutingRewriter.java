package app.jumpjump.extension;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class IranRoutingRewriter {

    private static final String TAG = "JJ_ROUTE";

    public static volatile boolean blockAds = true;
    public static volatile String customDirectDomains = "";
    public static volatile String customBlockedDomains = "";

    private IranRoutingRewriter() {
    }

    /**
     * Injects Iran domain (.ir, geosite:ir, geosite:category-ir), Iran/private IP (geoip:ir,
     * geoip:private) direct bypass rules, optional geosite:ads blocking, and optional custom
     * direct/blocked domains into Xray/Sing-box node configs inside connectorStartOptions JSON.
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
                JSONObject node = nodes.optJSONObject(i);
                if (node == null) {
                    continue;
                }
                String coreType = node.optString("coreType", "").toLowerCase();
                Object cfgObj = node.opt("coreConfig");
                if (cfgObj == null) {
                    continue;
                }
                boolean wasString = cfgObj instanceof String;
                JSONObject cfg = wasString ? new JSONObject((String) cfgObj) : (cfgObj instanceof JSONObject ? (JSONObject) cfgObj : null);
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
        for (int i = 0; i < rules.length(); i++) {
            JSONObject r = rules.optJSONObject(i);
            if (r != null && "jj-ir-domains".equals(r.optString("ruleTag"))) {
                return false;
            }
        }

        routing.put("domainStrategy", "IPIfNonMatch");

        JSONObject irDomainRule = new JSONObject();
        irDomainRule.put("type", "field");
        irDomainRule.put("ruleTag", "jj-ir-domains");
        JSONArray domains = new JSONArray();
        domains.put("regexp:^.+\\.ir$");
        domains.put("geosite:ir");
        domains.put("geosite:category-ir");
        for (String entry : parseEntries(customDirectDomains)) {
            domains.put(toXrayDomain(entry));
        }
        irDomainRule.put("domain", domains);
        irDomainRule.put("outboundTag", "direct");

        JSONObject irIpRule = new JSONObject();
        irIpRule.put("type", "field");
        irIpRule.put("ruleTag", "jj-ir-ips");
        JSONArray ips = new JSONArray();
        ips.put("geoip:ir");
        ips.put("geoip:private");
        irIpRule.put("ip", ips);
        irIpRule.put("outboundTag", "direct");

        JSONObject adsBlockRule = null;
        if (hasOutboundTag(outbounds, "block")) {
            JSONArray adsDomains = new JSONArray();
            if (blockAds) {
                adsDomains.put("geosite:ads");
            }
            for (String entry : parseEntries(customBlockedDomains)) {
                adsDomains.put(toXrayDomain(entry));
            }
            if (adsDomains.length() > 0) {
                adsBlockRule = new JSONObject();
                adsBlockRule.put("type", "field");
                adsBlockRule.put("ruleTag", "jj-ads-block");
                adsBlockRule.put("domain", adsDomains);
                adsBlockRule.put("outboundTag", "block");
            }
        }

        // Insert right before catch-all proxy rules (port "0-65535"), preserving JumpJump's measureUrl/server rules first.
        int insertAt = rules.length();
        for (int i = 0; i < rules.length(); i++) {
            JSONObject r = rules.optJSONObject(i);
            if (r != null && "0-65535".equals(r.optString("port"))) {
                insertAt = i;
                break;
            }
        }

        JSONArray updated = new JSONArray();
        for (int i = 0; i < rules.length(); i++) {
            if (i == insertAt) {
                if (adsBlockRule != null) {
                    updated.put(adsBlockRule);
                }
                updated.put(irDomainRule);
                updated.put(irIpRule);
            }
            updated.put(rules.get(i));
        }
        if (insertAt == rules.length()) {
            if (adsBlockRule != null) {
                updated.put(adsBlockRule);
            }
            updated.put(irDomainRule);
            updated.put(irIpRule);
        }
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
        // Avoid duplicate injection without adding non-standard fields to sing-box rules.
        for (int i = 0; i < rules.length(); i++) {
            JSONObject r = rules.optJSONObject(i);
            if (r != null && "direct".equals(r.optString("outbound"))) {
                JSONArray ds = r.optJSONArray("domain_suffix");
                if (ds != null) {
                    for (int j = 0; j < ds.length(); j++) {
                        if (".ir".equals(ds.optString(j))) {
                            return false;
                        }
                    }
                }
            }
        }

        JSONObject irRule = new JSONObject();
        JSONArray suffixes = new JSONArray();
        suffixes.put(".ir");
        JSONArray fullDomains = new JSONArray();
        JSONArray keywords = new JSONArray();
        for (String entry : parseEntries(customDirectDomains)) {
            addSingboxDomain(entry, suffixes, fullDomains, keywords);
        }
        irRule.put("domain_suffix", suffixes);
        if (fullDomains.length() > 0) {
            irRule.put("domain", fullDomains);
        }
        if (keywords.length() > 0) {
            irRule.put("domain_keyword", keywords);
        }
        irRule.put("outbound", "direct");

        JSONObject privRule = new JSONObject();
        privRule.put("ip_is_private", true);
        privRule.put("outbound", "direct");

        JSONObject blockRule = null;
        if (hasOutboundTag(outbounds, "block")) {
            JSONArray bSuffix = new JSONArray();
            JSONArray bFull = new JSONArray();
            JSONArray bKey = new JSONArray();
            for (String entry : parseEntries(customBlockedDomains)) {
                addSingboxDomain(entry, bSuffix, bFull, bKey);
            }
            if (bSuffix.length() > 0 || bFull.length() > 0 || bKey.length() > 0) {
                blockRule = new JSONObject();
                if (bSuffix.length() > 0) blockRule.put("domain_suffix", bSuffix);
                if (bFull.length() > 0) blockRule.put("domain", bFull);
                if (bKey.length() > 0) blockRule.put("domain_keyword", bKey);
                blockRule.put("outbound", "block");
            }
        }

        int insertAt = Math.max(0, rules.length() - 1);
        JSONArray updated = new JSONArray();
        for (int i = 0; i < rules.length(); i++) {
            if (i == insertAt) {
                if (blockRule != null) {
                    updated.put(blockRule);
                }
                updated.put(irRule);
                updated.put(privRule);
            }
            updated.put(rules.get(i));
        }
        if (rules.length() == 0) {
            if (blockRule != null) {
                updated.put(blockRule);
            }
            updated.put(irRule);
            updated.put(privRule);
        }
        route.put("rules", updated);
        return true;
    }

    private static List<String> parseEntries(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return out;
        }
        for (String part : raw.split("[,\\n;]")) {
            String trimmed = part.trim().toLowerCase(Locale.US);
            if (!trimmed.isEmpty()) {
                out.add(trimmed);
            }
        }
        return out;
    }

    private static String toXrayDomain(String entry) {
        if (entry.startsWith("geosite:") || entry.startsWith("domain:")
                || entry.startsWith("full:") || entry.startsWith("regexp:")
                || entry.startsWith("keyword:")) {
            return entry;
        }
        return "domain:" + (entry.startsWith(".") ? entry.substring(1) : entry);
    }

    private static void addSingboxDomain(String entry, JSONArray suffixes, JSONArray full, JSONArray keywords) {
        if (entry.startsWith("geosite:") || entry.startsWith("regexp:")) {
            return;
        }
        if (entry.startsWith("full:")) {
            full.put(entry.substring(5));
        } else if (entry.startsWith("keyword:")) {
            keywords.put(entry.substring(8));
        } else if (entry.startsWith("domain:")) {
            String d = entry.substring(7);
            suffixes.put(d.startsWith(".") ? d : "." + d);
        } else {
            suffixes.put(entry.startsWith(".") ? entry : "." + entry);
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
