package biz.kushan.ltkey;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Our own private storage (never touches the app's data): recovered OwnerPSK credentials keyed by
 * OCF di — which, for OCF devices, equals the SmartThings cloud deviceId the Edit screen holds.
 * Keys are small strings; no secrets are logged.
 */
final class DtStore {
    private static final String PREFS = "dt_ltkey";
    private static final String CRED = "cred_";   // cred_<di> = "<identity>|<pskHex>"
    private static final String MAP = "map_";     // map_<cloudDeviceId> = "<di>|<tsMs>|<diSetFp>"
    static final long MAP_TTL_MS = 7L * 24 * 60 * 60 * 1000;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void putCred(Context c, String di, String identity, String pskHex) {
        try { prefs(c).edit().putString(CRED + di, identity + "|" + pskHex).apply(); }
        catch (Throwable t) { DtLog.w("putCred", t); }
    }

    /**
     * Persist an authoritatively resolved {@code cloudDeviceId -> OCF di} mapping alongside a
     * timestamp and fingerprint of the harvested {@code di} set, so re-onboarding a factory-reset
     * device triggers re-validation instead of serving a stale key indefinitely.
     */
    static void putMappedDi(Context c, String cloudDeviceId, String di, String diSetFp) {
        try {
            if (cloudDeviceId == null || di == null) return;
            String val = di + "|" + System.currentTimeMillis() + "|" + (diSetFp == null ? "" : diSetFp);
            prefs(c).edit().putString(MAP + cloudDeviceId, val).apply();
        } catch (Throwable t) { DtLog.w("putMappedDi", t); }
    }

    /** @return previously resolved OCF {@code di} for {@code cloudDeviceId}, or null. */
    static String getMappedDi(Context c, String cloudDeviceId) {
        try {
            if (cloudDeviceId == null) return null;
            String v = prefs(c).getString(MAP + cloudDeviceId, null);
            if (v == null || v.isEmpty()) return null;
            int sep = v.indexOf('|');
            return sep > 0 ? v.substring(0, sep) : v;
        } catch (Throwable t) { DtLog.w("getMappedDi", t); return null; }
    }

    /**
     * @return true if {@code cloudDeviceId} has a cached mapping whose target {@code di} still has
     * a stored cred, is within {@link #MAP_TTL_MS}, and was recorded against the same harvested
     * {@code di} set fingerprint.
     */
    static boolean isMappingFresh(Context c, String cloudDeviceId, String currentDiSetFp) {
        try {
            if (cloudDeviceId == null) return false;
            String v = prefs(c).getString(MAP + cloudDeviceId, null);
            if (v == null || v.isEmpty()) return false;
            int p1 = v.indexOf('|');
            if (p1 <= 0) return false;                       // legacy untimed entry → revalidate
            int p2 = v.indexOf('|', p1 + 1);
            if (p2 <= p1 + 1) return false;
            String di = v.substring(0, p1);
            if (getCred(c, di) == null) return false;
            long ts = Long.parseLong(v.substring(p1 + 1, p2));
            if (System.currentTimeMillis() - ts > MAP_TTL_MS) return false;
            String savedFp = v.substring(p2 + 1);
            return currentDiSetFp != null && currentDiSetFp.equals(savedFp);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Stable sorted fingerprint of the currently harvested {@code di} set (no secrets). */
    static String diSetFingerprint(List<String> dis) {
        if (dis == null || dis.isEmpty()) return "";
        List<String> sorted = new ArrayList<>(dis);
        java.util.Collections.sort(sorted);
        StringBuilder sb = new StringBuilder();
        for (String d : sorted) {
            if (sb.length() > 0) sb.append(',');
            sb.append(d);
        }
        return sb.toString();
    }

    static void clearMappedDi(Context c, String cloudDeviceId) {
        try {
            if (cloudDeviceId != null) prefs(c).edit().remove(MAP + cloudDeviceId).apply();
        } catch (Throwable t) { DtLog.w("clearMappedDi", t); }
    }

    /** @return {identity, pskHex} or null. */
    static String[] getCred(Context c, String di) {
        try {
            String v = prefs(c).getString(CRED + di, null);
            if (v == null) return null;
            int i = v.indexOf('|');
            if (i <= 0) return null;
            return new String[]{ v.substring(0, i), v.substring(i + 1) };
        } catch (Throwable t) { DtLog.w("getCred", t); return null; }
    }

    /**
     * @return true if we hold at least one recovered credential for ANY device. Used to tell
     * "the patch found no keys at all" apart from "it found keys, just not for this device"
     * (the latter points at a non-OCF device, e.g. a cooktop, that stores no OCF OwnerPSK).
     */
    static boolean hasAnyCred(Context c) {
        try {
            for (String k : prefs(c).getAll().keySet()) {
                if (k.startsWith(CRED)) return true;
            }
            return false;
        } catch (Throwable t) { DtLog.w("hasAnyCred", t); return false; }
    }

    /**
     * @return the device ids (OCF di) we hold a credential for, comma-joined. Diagnostics only:
     * di is a device UUID, not a secret — the identity and PSK are never included or logged.
     * Used to compare against the Edit screen's cloud deviceId when a device shows no key.
     */
    static String storedDis(Context c) {
        try {
            StringBuilder sb = new StringBuilder();
            for (String k : prefs(c).getAll().keySet()) {
                if (k.startsWith(CRED)) {
                    if (sb.length() > 0) sb.append(',');
                    sb.append(k.substring(CRED.length()));
                }
            }
            return sb.toString();
        } catch (Throwable t) { DtLog.w("storedDis", t); return ""; }
    }

    /** @return the device ids (OCF di) we hold a credential for. Device UUIDs only, no secrets. */
    static List<String> storedDiList(Context c) {
        List<String> out = new ArrayList<>();
        try {
            for (String k : prefs(c).getAll().keySet()) {
                if (k.startsWith(CRED)) out.add(k.substring(CRED.length()));
            }
        } catch (Throwable t) { DtLog.w("storedDiList", t); }
        return out;
    }

    /**
     * @return harvested creds that are NOT currently mapped to any device, as {di, identity, pskHex}
     * triples. Backs the fallback "unmatched keys" display so a device we couldn't auto-identify
     * (e.g. a TV that's asleep / off-LAN when its Edit screen is opened) is still usable: the user
     * can read the key and pick it by its di. Excludes dis already resolved to a device via a map
     * entry, so resolved media devices don't show up as unmatched.
     */
    static List<String[]> unmatchedCreds(Context c) {
        List<String[]> out = new ArrayList<>();
        try {
            Map<String, ?> all = prefs(c).getAll();
            Set<String> mappedDis = new HashSet<>();
            for (Map.Entry<String, ?> e : all.entrySet()) {
                if (!e.getKey().startsWith(MAP)) continue;
                Object v = e.getValue();
                if (v instanceof String) {
                    String s = (String) v;
                    int bar = s.indexOf('|');
                    mappedDis.add(bar > 0 ? s.substring(0, bar) : s);
                }
            }
            for (Map.Entry<String, ?> e : all.entrySet()) {
                String k = e.getKey();
                if (!k.startsWith(CRED)) continue;
                String di = k.substring(CRED.length());
                if (mappedDis.contains(di)) continue;
                Object v = e.getValue();
                if (!(v instanceof String)) continue;
                String val = (String) v;
                int bar = val.indexOf('|');
                if (bar <= 0) continue;
                out.add(new String[]{ di, val.substring(0, bar), val.substring(bar + 1) });
            }
        } catch (Throwable t) { DtLog.w("unmatchedCreds", t); }
        return out;
    }

}
