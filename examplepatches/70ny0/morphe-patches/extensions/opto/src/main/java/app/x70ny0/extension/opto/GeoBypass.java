package app.x70ny0.extension.opto;

import android.os.Handler;
import android.os.Looper;
import com.magycal.ottmodels.core.MGOTTCoreContent;
import com.magycal.ottmodels.core.MGOTTCoreEPG;
import com.magycal.androidott.ui.main.reels.j;
import com.magycal.androidott.ui.main.reels.t;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Scanner;
import o1.g1;
import org.json.JSONArray;
import org.json.JSONObject;

public final class GeoBypass {
    private static final String CH_SIC = "14229a5c-765a-46ab-a43b-56822565e5b3";
    private static final String CH_SIC_NOT = "38719848-2a57-42e3-8640-63a9aa39f107";
    private static final String MEDIA_SIC = "d3ba2235-a8cb-4dca-8eba-31d95c136e5b";
    private static final String MEDIA_SIC_NOT = "10daaa58-49bc-4cd4-955e-4440b5f75d3b";
    private static final String MEDIA_FAST1 = "549519c3-31fa-42de-a621-15e981082fd9";
    private static final String MEDIA_FAST2 = "d47400e0-19d9-4f71-94f4-2b4cfdc1a2ca";
    private static final String URL_FAST1 = "https://production-fast-sic.content.okast.tv/fa2e8c4385712f9af0508e74284739fb/channels/d9070446-8448-455e-8075-773b1ba12562/cf37a93d-f1fe-472f-b03a-13b53377746b/index.m3u8";
    private static final String URL_FAST2 = "https://production-fast-sic.content.okast.tv/fa2e8c4385712f9a54c9282206df7ee3/channels/d9070446-8448-455e-8075-773b1ba12562/bec73a74-9427-4443-9829-dc5aba354a07/index.m3u8";
    private static final String SIC_CATCHUP_BASE = "https://d1zx6l1dn8vaj5.cloudfront.net/out/v1/5e99aa024db04f4a877d37ad9512ef24/index.mpd?start=";
    private static final String SIC_NOT_CATCHUP_BASE = "https://d277k9d1h9dro4.cloudfront.net/out/v1/2a9b0375a99e49a9b84feea2b46e2871/index.m3u8?start=";

    /** Player hook. True when one of the geo routes took over loading the media. */
    public static boolean prepare(g1 p) {
        return prepareCatchup(p) || prepareLive(p) || prepareVod(p);
    }

    public static String referenceForVod(g1 p) {
        try {
            if (p == null) return null;
            MGOTTCoreContent c = p.G;
            if (c == null) return null;
            if (p.n1 || p.j0 || p.i0) return null;
            if (MGOTTCoreContent.ActionType.live.equals(c.getActionType())) return null;
            HashMap map = c.getExtraParameters();
            if (map == null) return null;
            Object ref = map.get("reference");
            if (ref == null) return null;
            String s = ref.toString();
            if (s.isEmpty()) return null;
            return s;
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean prepareVod(g1 p) {
        try {
            String ref = referenceForVod(p);
            if (ref == null) return false;
            new FetchEntry(p, ref).start();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String fetchEntryId(String ref) {
        try {
            String ksJson = httpGet("https://www.kaltura.com/api_v3/service/session/action/startWidgetSession?format=1&widgetId=_4526593");
            if (ksJson == null) return null;
            String ks = new JSONObject(ksJson).getString("ks");
            String url = "https://www.kaltura.com/api_v3/service/baseEntry/action/list?format=1&ks="
                    + URLEncoder.encode(ks, "UTF-8")
                    + "&filter%5BobjectType%5D=KalturaBaseEntryFilter&filter%5BreferenceIdEqual%5D="
                    + URLEncoder.encode(ref, "UTF-8");
            String json = httpGet(url);
            if (json == null) return null;
            JSONArray objects = new JSONObject(json).optJSONArray("objects");
            if (objects != null && objects.length() > 0) {
                String id = objects.getJSONObject(0).optString("id");
                if (id != null && !id.isEmpty()) {
                    return id;
                }
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    public static void postApplyVod(g1 p, String entry) {
        try {
            new Handler(Looper.getMainLooper()).post(new ApplyVod(p, entry));
        } catch (Throwable t) {
        }
    }

    public static boolean resolveReel(MGOTTCoreContent c, j cb) {
        try {
            if (c == null || cb == null) return false;
            HashMap map = c.getExtraParameters();
            if (map == null) return false;
            Object r = map.get("reference");
            if (r == null) return false;
            String ref = r.toString();
            if (ref.isEmpty()) return false;
            new FetchReel(cb, ref).start();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void postApplyReel(j cb, String entry) {
        try {
            new Handler(Looper.getMainLooper()).post(new ApplyReel(cb, entry));
        } catch (Throwable t) {
        }
    }

    public static boolean prepareLive(g1 p) {
        try {
            if (p == null) return false;
            String id = p.Z;
            if (id == null || id.isEmpty()) {
                if (p.G != null) id = p.G.getMediaId();
            }
            if (id == null || id.isEmpty()) return false;
            if (id.equals(MEDIA_SIC) || id.equals(CH_SIC)) {
                applyLiveEntry(p, "1_ipncecrg");
                return true;
            }
            if (id.equals(MEDIA_SIC_NOT) || id.equals(CH_SIC_NOT)) {
                applyLiveEntry(p, "1_j8ztwihx");
                return true;
            }
            if (id.equals(MEDIA_FAST1)) {
                applyLiveUrl(p, URL_FAST1);
                return true;
            }
            if (id.equals(MEDIA_FAST2)) {
                applyLiveUrl(p, URL_FAST2);
                return true;
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void applyLiveEntry(g1 p, String entry) {
        p.a0 = entry;
        p.b0 = "";
        p.c0 = "";
        p.d0 = "";
        p.e0 = "";
        p.J();
    }

    private static void applyLiveUrl(g1 p, String url) {
        p.b0 = url;
        p.c0 = "hls";
        p.d0 = "";
        p.e0 = "";
        p.J();
    }

    public static boolean prepareCatchup(g1 p) {
        try {
            if (p == null || !p.j0) return false;
            MGOTTCoreContent c = p.G;
            if (!(c instanceof MGOTTCoreEPG)) return false;
            MGOTTCoreEPG epg = (MGOTTCoreEPG) c;
            long start = epg.getStartDate();
            long end = epg.getEndDate();
            String ch = p.l0;
            if (ch == null || ch.isEmpty()) return false;
            if (ch.equals(CH_SIC)) {
                String url = SIC_CATCHUP_BASE + start + "&end=" + end;
                new Fetch(p, url, "1_ipncecrg").start();
                return true;
            }
            if (ch.equals(CH_SIC_NOT)) {
                String url = SIC_NOT_CATCHUP_BASE + start + "&end=" + end;
                postApply(p, url, "hls", "");
                return true;
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void postApply(g1 p, String url, String fmt, String license) {
        try {
            Handler h = new Handler(Looper.getMainLooper());
            h.post(new Apply(p, url, fmt, license == null ? "" : license));
        } catch (Throwable t) {
        }
    }

    public static String fetchWidevineLicense(String entryId) {
        try {
            String ksJson = httpGet("https://www.kaltura.com/api_v3/service/session/action/startWidgetSession?format=1&widgetId=_4526593");
            if (ksJson == null) return null;
            String ks = new JSONObject(ksJson).getString("ks");
            String url = "https://www.kaltura.com/api_v3/service/baseEntry/action/getPlaybackContext?format=1&ks="
                    + URLEncoder.encode(ks, "UTF-8")
                    + "&entryId=" + URLEncoder.encode(entryId, "UTF-8")
                    + "&contextDataParams%5BobjectType%5D=KalturaContextDataParams";
            String ctx = httpGet(url);
            if (ctx == null) return null;
            JSONArray sources = new JSONObject(ctx).optJSONArray("sources");
            if (sources == null) return null;
            for (int i = 0; i < sources.length(); i++) {
                JSONObject src = sources.getJSONObject(i);
                JSONArray drm = src.optJSONArray("drm");
                if (drm == null) continue;
                for (int j = 0; j < drm.length(); j++) {
                    JSONObject d = drm.getJSONObject(j);
                    String scheme = d.optString("scheme");
                    if (scheme != null && scheme.toUpperCase().contains("WIDEVINE")) {
                        String lic = d.optString("licenseURL");
                        if (lic == null || lic.isEmpty()) lic = d.optString("licenseUrl");
                        if (lic != null && !lic.isEmpty()) return lic;
                    }
                }
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String httpGet(String url) {
        try {
            URLConnection conn = new URL(url).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10000);
            InputStream in = conn.getInputStream();
            Scanner sc = new Scanner(in);
            sc.useDelimiter("\\A");
            String out = sc.hasNext() ? sc.next() : null;
            sc.close();
            in.close();
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

    private static final class Apply implements Runnable {
        private final g1 g;
        private final String url;
        private final String fmt;
        private final String license;

        Apply(g1 g, String url, String fmt, String license) {
            this.g = g;
            this.url = url;
            this.fmt = fmt;
            this.license = license;
        }

        public void run() {
            try {
                if (g == null) return;
                g.b0 = url;
                g.c0 = fmt;
                g.d0 = license;
                g.e0 = "catchup";
                g.J();
            } catch (Throwable t) {
            }
        }
    }

    private static final class Fetch extends Thread {
        private final g1 g;
        private final String url;
        private final String entry;

        Fetch(g1 g, String url, String entry) {
            this.g = g;
            this.url = url;
            this.entry = entry;
        }

        public void run() {
            String lic = fetchWidevineLicense(entry);
            postApply(g, url, "dash", lic);
        }
    }

    private static final class ApplyVod implements Runnable {
        private final g1 g;
        private final String entry;

        ApplyVod(g1 g, String entry) {
            this.g = g;
            this.entry = entry;
        }

        public void run() {
            try {
                if (g == null) return;
                if (entry != null && !entry.isEmpty()) {
                    g.a0 = entry;
                }
                g.b0 = "";
                g.c0 = "";
                g.d0 = "";
                g.e0 = "";
                g.J();
            } catch (Throwable t) {
            }
        }
    }

    private static final class FetchEntry extends Thread {
        private final g1 g;
        private final String ref;

        FetchEntry(g1 g, String ref) {
            this.g = g;
            this.ref = ref;
        }

        public void run() {
            String entry = fetchEntryId(ref);
            postApplyVod(g, entry);
        }
    }

    private static final class ApplyReel implements Runnable {
        private final j cb;
        private final String entry;

        ApplyReel(j cb, String entry) {
            this.cb = cb;
            this.entry = entry;
        }

        public void run() {
            try {
                if (cb != null && entry != null && !entry.isEmpty()) {
                    cb.a(new t(entry, null));
                }
            } catch (Throwable t) {
            }
        }
    }

    private static final class FetchReel extends Thread {
        private final j cb;
        private final String ref;

        FetchReel(j cb, String ref) {
            this.cb = cb;
            this.ref = ref;
        }

        public void run() {
            String entry = fetchEntryId(ref);
            postApplyReel(cb, entry);
        }
    }
}
