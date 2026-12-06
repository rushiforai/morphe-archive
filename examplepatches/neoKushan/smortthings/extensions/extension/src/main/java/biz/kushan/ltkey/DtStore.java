package biz.kushan.ltkey;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

/**
 * Our own private storage (never touches the app's data): recovered OwnerPSK credentials keyed by
 * OCF di — which, for OCF devices, equals the SmartThings cloud deviceId the Edit screen holds.
 * Keys are small strings; no secrets are logged.
 */
final class DtStore {
    private static final String PREFS = "dt_ltkey";
    private static final String CRED = "cred_";   // cred_<di> = "<identity>|<pskHex>"

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void putCred(Context c, String di, String identity, String pskHex) {
        try { prefs(c).edit().putString(CRED + di, identity + "|" + pskHex).apply(); }
        catch (Throwable t) { DtLog.w("putCred", t); }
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

}
