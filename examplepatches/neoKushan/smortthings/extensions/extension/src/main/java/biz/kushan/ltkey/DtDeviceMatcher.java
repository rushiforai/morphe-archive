package biz.kushan.ltkey;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Authoritative, collision-safe matcher and Android-free table-row merger linking a SmartThings
 * cloud device ({@link CloudProfile}, read from SmartThings's own SQLite tables) to a
 * LAN-discovered OCF responder ({@link DtCoap.OcfDeviceInfo}, pre-filtered to {@code di}s we hold
 * a harvested OwnerPSK for).
 *
 * <p>Matching tiers (strictly fail-closed — NEVER guesses or borrows another device's key):
 * <ol>
 *   <li><b>Tier 1 (Per-device unique ID):</b> exact match on Samsung TV {@code :8001/api/v2/}
 *       {@code id}/{@code duid} (against {@code cloudDeviceId} or {@code upnpUuid}), MAC address
 *       match, OR {@code NearbyDeviceItem.deviceIP} <i>corroborated</i> by model/firmware/name
 *       match (never IP alone, since DHCP leases are ephemeral), with no device-type contradiction.</li>
 *   <li><b>Tier 2 (Multi-attribute OCF hardware/name match + Two-Sided Uniqueness Guard):</b>
 *       requires zero contradictions on {@code ocfDeviceType}/{@code modelNumber}/{@code vendorId},
 *       at least one strong positive match ({@code modelNumber}, {@code firmwareVersion},
 *       {@code name + deviceType/vendorId}, or {@code vendorId + deviceType}), AND uniqueness on
 *       BOTH sides: exactly one LAN responder matches the target cloud device, AND zero other cloud
 *       devices in the user's account match that LAN responder (protects against two identical TVs
 *       where one is powered off).</li>
 * </ol>
 *
 * <p>Android-free so every DB-reader column mapping, join rule, tier, and guard path unit-tests
 * directly on a plain JDK.
 */
final class DtDeviceMatcher {

    // Verified against base-1.8.54.23.apk Room CREATE TABLE schemas:
    // - datalayer DeviceDomain: deviceId, name, label, deviceModel, ocfDeviceType, integration
    // - mediaoutput DeviceDomain: deviceId, deviceName, macAddress, udn
    // - domainlayer DeviceItem: id, name, displayName, deviceType, vendorId, modelCode, firmwareVersion
    // - domainlayer NearbyDeviceItem: id ("NearbyDevice_<idx>"), name, deviceType, upnpUUID,
    //     wifiMac, ethMac, mainMacAddress, btMac, bleMac, deviceIP
    static final String[] DEVICE_DOMAIN_COLS = {
        "deviceId", "name", "label", "deviceName", "deviceModel",
        "ocfDeviceType", "integration", "macAddress", "udn"
    };
    static final String[] DEVICE_ITEM_COLS = {
        "id", "name", "displayName", "deviceType", "vendorId", "modelCode", "firmwareVersion"
    };
    static final String[] NEARBY_ITEM_COLS = {
        "id", "name", "deviceType", "upnpUUID", "wifiMac", "ethMac",
        "mainMacAddress", "btMac", "bleMac", "deviceIP"
    };

    private DtDeviceMatcher() {}

    /** Minimal cursor abstraction so DB-reader logic unit-tests on plain JDK without Android SQLite. */
    interface RowAccessor {
        String getString(String column);
    }

    /** Metadata for one SmartThings cloud device, assembled from DeviceDomain/DeviceItem/NearbyDeviceItem. */
    static final class CloudProfile {
        final String cloudDeviceId;
        String ocfDeviceType;
        String modelNumber;
        String firmwareVersion;
        String vendorId;
        final Set<String> names = new LinkedHashSet<>();
        final Set<String> macs = new LinkedHashSet<>();   // normalised 12-hex MACs
        String deviceIp;
        String upnpUuid;

        CloudProfile(String cloudDeviceId) {
            this.cloudDeviceId = cloudDeviceId;
        }

        void addName(String n) {
            if (n == null) return;
            String t = n.trim();
            if (!t.isEmpty()) names.add(t);
        }

        void addMac(String m) {
            String nm = normMac(m);
            if (nm != null && !"000000000000".equals(nm)) macs.add(nm);
        }
    }

    /** One row read from {@code NearbyDeviceItem} before joining to {@link CloudProfile}. */
    static final class NearbyRow {
        final String id;               // "NearbyDevice_<dbIndex>" on 1.8.54.23 (NOT cloudDeviceId)
        final String cloudDeviceId;    // present on some older schemas, null on 1.8.54.23
        final String name;
        final String upnpUuid;
        final String deviceIp;
        final Set<String> macs = new LinkedHashSet<>();

        NearbyRow(String id, String cloudDeviceId, String name, String upnpUuid, String deviceIp) {
            this.id = id;
            this.cloudDeviceId = cloudDeviceId;
            this.name = name;
            this.upnpUuid = upnpUuid;
            this.deviceIp = deviceIp;
        }

        void addMac(String m) {
            String nm = normMac(m);
            if (nm != null && !"000000000000".equals(nm)) macs.add(nm);
        }
    }

    /** Result of a match attempt, carrying both the matched {@code di} and a diagnostic reason. */
    static final class MatchResult {
        final String di;        // null if no authoritative match
        final String reason;    // secret-free diagnostic string

        MatchResult(String di, String reason) {
            this.di = di;
            this.reason = reason;
        }
    }

    // ---- Android-free DB row mergers (shared by DtDeviceMap and DtSelfTest) ----

    private static CloudProfile getOrCreate(Map<String, CloudProfile> profiles, String id) {
        String t = nonEmpty(id);
        if (t == null) return null;
        CloudProfile p = profiles.get(t);
        if (p == null) {
            p = new CloudProfile(t);
            profiles.put(t, p);
        }
        return p;
    }

    /**
     * Merge one row from either {@code datalayer.DeviceDomain} or {@code mediaoutput.DeviceDomain}
     * (both are keyed by {@code deviceId}).
     */
    static void mergeDeviceDomainRow(RowAccessor row, Map<String, CloudProfile> profiles) {
        CloudProfile p = getOrCreate(profiles, row.getString("deviceId"));
        if (p == null) return;
        p.addName(row.getString("name"));
        p.addName(row.getString("label"));
        p.addName(row.getString("deviceName"));     // mediaoutput.DeviceDomain
        String model = nonEmpty(row.getString("deviceModel"));
        if (model != null && p.modelNumber == null) p.modelNumber = model;
        String ocfType = nonEmpty(row.getString("ocfDeviceType"));
        if (ocfType != null && p.ocfDeviceType == null) p.ocfDeviceType = ocfType;
        extractIntegrationFields(row.getString("integration"), p);
        extractIntegrationFields(row.getString("integrationStr"), p); // BackgroundDeviceDomain
        p.addMac(row.getString("macAddress"));      // mediaoutput.DeviceDomain
        String udn = nonEmpty(row.getString("udn")); // mediaoutput.DeviceDomain
        if (udn != null && p.upnpUuid == null && normUuid(udn) != null) p.upnpUuid = udn;
    }

    /** Merge one row from {@code domainlayer.DeviceItem} (keyed by {@code id}, fallback {@code cloudDeviceId}). */
    static void mergeDeviceItemRow(RowAccessor row, Map<String, CloudProfile> profiles) {
        String id = nonEmpty(row.getString("id"));
        if (id == null) id = nonEmpty(row.getString("cloudDeviceId"));
        CloudProfile p = getOrCreate(profiles, id);
        if (p == null) return;
        p.addName(row.getString("name"));
        p.addName(row.getString("displayName"));
        p.addName(row.getString("visibleName"));    // older builds
        String type = nonEmpty(row.getString("deviceType"));
        if (type != null && p.ocfDeviceType == null) p.ocfDeviceType = type;
        String model = nonEmpty(row.getString("modelCode"));
        if (model != null && p.modelNumber == null) p.modelNumber = model;
        String fw = nonEmpty(row.getString("firmwareVersion"));
        if (fw != null && p.firmwareVersion == null) p.firmwareVersion = fw;
        String vid = nonEmpty(row.getString("vendorId"));
        if (vid != null && p.vendorId == null) p.vendorId = vid;
        p.addMac(row.getString("wifiMac"));         // older builds
    }

    /** Read one row from {@code NearbyDeviceItem}. */
    static NearbyRow readNearbyRow(RowAccessor row) {
        String id = nonEmpty(row.getString("id"));
        String cloudId = nonEmpty(row.getString("cloudDeviceId")); // null on 1.8.54.23
        String name = nonEmpty(row.getString("name"));
        String upnp = nonEmpty(row.getString("upnpUUID"));
        String ip = nonEmpty(row.getString("deviceIP"));
        if (id == null && cloudId == null && upnp == null && ip == null) return null;
        NearbyRow nr = new NearbyRow(id, cloudId, name, upnp, ip);
        nr.addMac(row.getString("wifiMac"));
        nr.addMac(row.getString("ethMac"));
        nr.addMac(row.getString("mainMacAddress"));
        nr.addMac(row.getString("btMac"));
        nr.addMac(row.getString("bleMac"));
        return nr;
    }

    /**
     * Join {@code NearbyDeviceItem} rows to {@link CloudProfile}s ONLY by an authoritative unique
     * key:
     * <ol>
     *   <li>Direct {@code cloudDeviceId} column (older builds where it exists).</li>
     *   <li>Exact {@code upnpUUID} match against a single unique {@code CloudProfile.upnpUuid}.</li>
     *   <li>Exact MAC match against a single unique {@code CloudProfile.macs}.</li>
     * </ol>
     * Never joins by {@code NearbyDeviceItem.id} (which is {@code NearbyDevice_<dbIndex>} on
     * 1.8.54.23) and never joins by name. Also collects all valid {@code deviceIP}s into
     * {@code outHintIps} purely as best-effort unicast CoAP probe targets.
     */
    static void joinNearbyRows(List<NearbyRow> nearbyRows,
                               Map<String, CloudProfile> profiles,
                               Set<String> outHintIps) {
        if (nearbyRows == null || nearbyRows.isEmpty()) return;
        for (NearbyRow nr : nearbyRows) {
            if (nr == null) continue;
            if (nr.deviceIp != null && outHintIps != null) {
                outHintIps.add(nr.deviceIp);
            }

            CloudProfile matched = null;
            // 1. Direct cloudDeviceId (if present on this build)
            if (nr.cloudDeviceId != null) {
                matched = findProfileById(profiles, nr.cloudDeviceId);
            }
            // 2. Exact unique upnpUUID match
            if (matched == null && nr.upnpUuid != null) {
                String nUpnp = normUuid(nr.upnpUuid);
                if (nUpnp != null) {
                    CloudProfile unique = null;
                    int count = 0;
                    for (CloudProfile p : profiles.values()) {
                        if (nUpnp.equals(normUuid(p.upnpUuid))) { unique = p; count++; }
                    }
                    if (count == 1) matched = unique;
                }
            }
            // 3. Exact unique MAC match
            if (matched == null && !nr.macs.isEmpty()) {
                CloudProfile unique = null;
                int count = 0;
                for (CloudProfile p : profiles.values()) {
                    if (sharesAny(p.macs, nr.macs)) { unique = p; count++; }
                }
                if (count == 1) matched = unique;
            }

            if (matched != null) {
                if (nr.name != null) matched.addName(nr.name);
                if (nr.deviceIp != null && matched.deviceIp == null) matched.deviceIp = nr.deviceIp;
                if (nr.upnpUuid != null && matched.upnpUuid == null && normUuid(nr.upnpUuid) != null) {
                    matched.upnpUuid = nr.upnpUuid;
                }
                matched.macs.addAll(nr.macs);
            }
        }
    }

    private static CloudProfile findProfileById(Map<String, CloudProfile> profiles, String cloudId) {
        CloudProfile direct = profiles.get(cloudId);
        if (direct != null) return direct;
        String norm = normUuid(cloudId);
        if (norm == null) return null;
        for (CloudProfile p : profiles.values()) {
            if (norm.equals(normUuid(p.cloudDeviceId))) return p;
        }
        return null;
    }

    private static boolean sharesAny(Set<String> a, Set<String> b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) return false;
        for (String x : a) {
            if (b.contains(x)) return true;
        }
        return false;
    }

    /**
     * Populate OCF fields on {@code out} from the {@code DeviceDomain.integration} JSON string
     * (Gson-serialized {@code Integration$Ocf}).
     */
    static void extractIntegrationFields(String integrationJson, CloudProfile out) {
        if (integrationJson == null || integrationJson.isEmpty() || out == null) return;
        String ocfType = DtCoap.jsonString(integrationJson, "ocfDeviceType");
        if (nonEmpty(ocfType) != null && out.ocfDeviceType == null) out.ocfDeviceType = ocfType.trim();

        String model = DtCoap.jsonString(integrationJson, "modelNumber");
        if (nonEmpty(model) != null && out.modelNumber == null) out.modelNumber = model.trim();

        String fw = DtCoap.jsonString(integrationJson, "firmwareVersion");
        if (nonEmpty(fw) != null && out.firmwareVersion == null) out.firmwareVersion = fw.trim();

        String vid = DtCoap.jsonString(integrationJson, "vendorId");
        if (nonEmpty(vid) != null && out.vendorId == null) out.vendorId = vid.trim();

        String name = DtCoap.jsonString(integrationJson, "name");
        if (nonEmpty(name) != null) out.addName(name);
    }

    /**
     * Authoritatively match {@code target} against {@code lanCandidates}.
     *
     * @param target          the SmartThings cloud device currently being edited
     * @param allCloudDevices all SmartThings cloud devices in the account (for fleet-uniqueness guard)
     * @param lanCandidates   LAN OCF responders whose {@code di} we hold a harvested OwnerPSK for
     */
    static MatchResult match(CloudProfile target,
                             List<CloudProfile> allCloudDevices,
                             List<DtCoap.OcfDeviceInfo> lanCandidates) {
        if (target == null || target.cloudDeviceId == null || lanCandidates == null || lanCandidates.isEmpty()) {
            return new MatchResult(null, "no-candidates");
        }

        // --- Tier 1: Per-device unique identifier (UUID / MAC / corroborated IP) ---
        List<DtCoap.OcfDeviceInfo> tier1 = new ArrayList<>();
        String tier1Via = null;
        for (DtCoap.OcfDeviceInfo ocf : lanCandidates) {
            if (hasTypeContradiction(target, ocf)) continue;
            String via = tier1MatchReason(target, ocf);
            if (via != null) {
                tier1.add(ocf);
                tier1Via = via;
            }
        }
        if (tier1.size() == 1) {
            return new MatchResult(tier1.get(0).di, "tier1:" + tier1Via);
        }
        if (tier1.size() > 1) {
            return new MatchResult(null, "tier1-ambiguous(" + tier1.size() + ")");
        }

        // --- Tier 2: Multi-attribute OCF match + Two-Sided Uniqueness Guard ---
        List<DtCoap.OcfDeviceInfo> tier2 = new ArrayList<>();
        String tier2Via = null;
        for (DtCoap.OcfDeviceInfo ocf : lanCandidates) {
            String via = tier2MatchReason(target, ocf);
            if (via != null) {
                tier2.add(ocf);
                tier2Via = via;
            }
        }
        if (tier2.isEmpty()) {
            return new MatchResult(null, "tier2-none");
        }
        if (tier2.size() > 1) {
            return new MatchResult(null, "tier2-lan-ambiguous(" + tier2.size() + ")");
        }

        DtCoap.OcfDeviceInfo winner = tier2.get(0);

        // Cloud-fleet uniqueness guard: ensure no OTHER cloud device in the user's account
        // also matches this exact LAN responder (e.g. two identical TVs where one is powered off).
        if (allCloudDevices != null) {
            String targetNormId = normUuid(target.cloudDeviceId);
            int otherMatches = 0;
            for (CloudProfile other : allCloudDevices) {
                if (other == null || other.cloudDeviceId == null) continue;
                String otherNormId = normUuid(other.cloudDeviceId);
                if (targetNormId != null && targetNormId.equals(otherNormId)) continue;
                if (target.cloudDeviceId.equalsIgnoreCase(other.cloudDeviceId)) continue;
                if (tier2MatchReason(other, winner) != null) {
                    otherMatches++;
                }
            }
            if (otherMatches > 0) {
                return new MatchResult(null, "tier2-fleet-ambiguous(" + (otherMatches + 1) + ")");
            }
        }

        return new MatchResult(winner.di, "tier2:" + tier2Via);
    }

    private static String tier1MatchReason(CloudProfile c, DtCoap.OcfDeviceInfo o) {
        // 1a. Samsung TV :8001/api/v2/ UUID matches cloudDeviceId or upnpUuid.
        String cNorm = normUuid(c.cloudDeviceId);
        String uNorm = normUuid(c.upnpUuid);
        String tvId = normUuid(o.tvRestId);
        String tvDuid = normUuid(o.tvRestDuid);
        if (cNorm != null && (cNorm.equals(tvId) || cNorm.equals(tvDuid))) return "tvRest-cloudId";
        if (uNorm != null && (uNorm.equals(tvId) || uNorm.equals(tvDuid))) return "tvRest-upnpUuid";

        // 1b. MAC address match (Samsung TV :8001/api/v2/ wifiMac vs mediaoutput/NearbyDeviceItem MACs).
        String oMac = normMac(o.tvRestWifiMac);
        if (oMac != null && c.macs.contains(oMac)) return "tvRest-mac";

        // 1c. Ephemeral IP from NearbyDeviceItem is NEVER accepted alone (DHCP reassignment risk);
        // require corroboration by model, firmware, or name with zero attribute contradictions.
        if (nonEmpty(c.deviceIp) != null && nonEmpty(o.ip) != null
                && c.deviceIp.trim().equals(o.ip.trim())) {
            String ocfModel = nonEmpty(o.modelNumber) != null ? o.modelNumber : nonEmpty(o.tvRestModelName);
            boolean modelKnownBoth = nonEmpty(c.modelNumber) != null && ocfModel != null;
            boolean modelMatches = modelKnownBoth && modelsMatch(c.modelNumber, ocfModel);
            if (modelKnownBoth && !modelMatches) return null;

            boolean vidKnownBoth = nonEmpty(c.vendorId) != null && nonEmpty(o.vendorId) != null;
            if (vidKnownBoth && !c.vendorId.trim().equalsIgnoreCase(o.vendorId.trim())) return null;

            boolean fwMatches = nonEmpty(c.firmwareVersion) != null && nonEmpty(o.firmwareVersion) != null
                    && c.firmwareVersion.trim().equalsIgnoreCase(o.firmwareVersion.trim());
            boolean nameMatches = namesMatch(c.names, o.name) || namesMatch(c.names, o.tvRestName);
            if (modelMatches || fwMatches || nameMatches) return "nearby-ip+corroborated";
        }
        return null;
    }

    private static String tier2MatchReason(CloudProfile c, DtCoap.OcfDeviceInfo o) {
        // Hard contradiction checks: any disagreement disqualifies immediately.
        if (hasTypeContradiction(c, o)) return null;

        String ocfModel = nonEmpty(o.modelNumber) != null ? o.modelNumber : nonEmpty(o.tvRestModelName);
        boolean modelKnownBoth = nonEmpty(c.modelNumber) != null && ocfModel != null;
        boolean modelMatches = modelKnownBoth && modelsMatch(c.modelNumber, ocfModel);
        if (modelKnownBoth && !modelMatches) return null;

        boolean vidKnownBoth = nonEmpty(c.vendorId) != null && nonEmpty(o.vendorId) != null;
        boolean vidMatches = vidKnownBoth && c.vendorId.trim().equalsIgnoreCase(o.vendorId.trim());
        if (vidKnownBoth && !vidMatches) return null;

        boolean fwMatches = nonEmpty(c.firmwareVersion) != null && nonEmpty(o.firmwareVersion) != null
                && c.firmwareVersion.trim().equalsIgnoreCase(o.firmwareVersion.trim());

        boolean typeMatches = nonEmpty(c.ocfDeviceType) != null && nonEmpty(o.deviceType()) != null
                && c.ocfDeviceType.trim().equalsIgnoreCase(o.deviceType().trim());

        boolean nameMatches = namesMatch(c.names, o.name) || namesMatch(c.names, o.tvRestName);

        // Positive evidence requirement: must prove identity, not merely lack contradictions.
        if (modelMatches && fwMatches) return "model+fw";
        if (modelMatches && nameMatches) return "model+name";
        if (modelMatches) return "model";
        if (fwMatches) return "fw";
        if (nameMatches && (typeMatches || vidMatches)) return "name+type";
        if (vidMatches && typeMatches) return "vid+type";
        return null;
    }

    private static boolean hasTypeContradiction(CloudProfile c, DtCoap.OcfDeviceInfo o) {
        String ct = nonEmpty(c.ocfDeviceType);
        String ot = nonEmpty(o.deviceType());
        return ct != null && ot != null && !ct.equalsIgnoreCase(ot);
    }

    /**
     * Samsung sometimes stores a region/variant suffix on one side (e.g. {@code QE55Q80RATXXU} vs
     * {@code QE55Q80R}, or {@code HW-Q950AWWB} vs {@code HW-Q950A}). Accept exact match or a
     * prefix match where the shorter string is at least 5 alphanumeric chars.
     */
    static boolean modelsMatch(String a, String b) {
        String na = normModel(a);
        String nb = normModel(b);
        if (na == null || nb == null) return false;
        if (na.equals(nb)) return true;
        String shorter = na.length() <= nb.length() ? na : nb;
        String longer = na.length() <= nb.length() ? nb : na;
        return shorter.length() >= 5 && longer.startsWith(shorter);
    }

    private static String normModel(String s) {
        if (s == null) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.isLetterOrDigit(ch)) sb.append(Character.toUpperCase(ch));
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private static boolean namesMatch(Set<String> cloudNames, String ocfName) {
        if (cloudNames == null || cloudNames.isEmpty() || ocfName == null) return false;
        String no = normName(ocfName);
        if (no == null) return false;
        for (String cn : cloudNames) {
            String nc = normName(cn);
            if (nc != null && nc.equals(no)) return true;
        }
        return false;
    }

    /** Lowercase, strip leading {@code [TV]}/{@code [AV]} bracket tags, collapse whitespace. */
    static String normName(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.startsWith("[")) {
            int close = t.indexOf(']');
            if (close > 0 && close < 8) t = t.substring(close + 1).trim();
        }
        StringBuilder sb = new StringBuilder();
        boolean prevSpace = false;
        for (int i = 0; i < t.length(); i++) {
            char ch = t.charAt(i);
            if (Character.isWhitespace(ch)) {
                if (!prevSpace && sb.length() > 0) { sb.append(' '); prevSpace = true; }
            } else {
                sb.append(Character.toLowerCase(ch));
                prevSpace = false;
            }
        }
        String res = sb.toString().trim();
        return res.isEmpty() ? null : res;
    }

    /** Normalise a UUID (dashed or dashless, optional short scheme prefix like {@code uuid:}) to 32 lowercase hex. */
    static String normUuid(String s) {
        if (s == null) return null;
        String t = s.trim();
        int c = t.indexOf(':');
        if (c >= 0 && c < 8) t = t.substring(c + 1);
        StringBuilder sb = new StringBuilder(32);
        for (int i = 0; i < t.length(); i++) {
            char ch = t.charAt(i);
            if (ch == '-') continue;
            if (Character.digit(ch, 16) < 0) return null;
            sb.append(Character.toLowerCase(ch));
            if (sb.length() > 32) return null;
        }
        return sb.length() == 32 ? sb.toString() : null;
    }

    /** Normalise a MAC address to 12 lowercase hex digits, or null if not a MAC. */
    static String normMac(String s) {
        if (s == null) return null;
        StringBuilder sb = new StringBuilder(12);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == ':' || ch == '-' || ch == '.') continue;
            if (Character.digit(ch, 16) < 0) return null;
            sb.append(Character.toLowerCase(ch));
            if (sb.length() > 12) return null;
        }
        return sb.length() == 12 ? sb.toString() : null;
    }

    private static String nonEmpty(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
