package app.jumpjump.extension;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class IranRoutingRewriter {

    private static final String TAG = "JJ_ROUTE";

    private IranRoutingRewriter() {
    }

    /**
     * Injects Iran domain (.ir, geosite:ir, geosite:category-ir), Iran/private IP (geoip:ir,
     * geoip:private) direct bypass rules, and Chocolate4U geosite:ads blocking into Xray/Sing-box
     * node configs inside connectorStartOptions JSON.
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
            adsBlockRule = new JSONObject();
            adsBlockRule.put("type", "field");
            adsBlockRule.put("ruleTag", "jj-ads-block");
            JSONArray adsDomains = new JSONArray();
            adsDomains.put("geosite:ads");
            adsBlockRule.put("domain", adsDomains);
            adsBlockRule.put("outboundTag", "block");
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
        if (!hasOutboundTag(cfg.optJSONArray("outbounds"), "direct")) {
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
        JSONObject irRule = new JSONObject();
        JSONArray suffixes = new JSONArray();
        suffixes.put(".ir");
        irRule.put("domain_suffix", suffixes);
        irRule.put("outbound", "direct");

        JSONObject privRule = new JSONObject();
        privRule.put("ip_is_private", true);
        privRule.put("outbound", "direct");

        int insertAt = Math.max(0, rules.length() - 1);
        JSONArray updated = new JSONArray();
        for (int i = 0; i < rules.length(); i++) {
            if (i == insertAt) {
                updated.put(irRule);
                updated.put(privRule);
            }
            updated.put(rules.get(i));
        }
        route.put("rules", updated);
        return true;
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
