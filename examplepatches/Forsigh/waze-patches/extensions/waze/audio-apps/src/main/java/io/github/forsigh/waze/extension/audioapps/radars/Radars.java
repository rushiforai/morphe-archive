package io.github.forsigh.waze.extension.audioapps.radars;

import io.github.forsigh.waze.extension.audioapps.DebugLog;
import io.github.forsigh.waze.extension.audioapps.drive.DriveConfig;
import io.github.forsigh.waze.extension.audioapps.drive.Hud;
import io.github.forsigh.waze.extension.audioapps.drive.Sound;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Fixed speed cameras shown over Waze the way Radarbot shows them: a card from about a
 * kilometre out with the camera's type, the driver's speed against the camera's limit, how
 * sure the position is, and the distance left.
 *
 * The data is Radarbot's country databases (public CloudFront mirror of their radars_v3 feed):
 * every byte of the file is shifted by +0x10; undoing that yields "CC;ver;date;count;xx" plus one
 * ';'-separated record per radar (id;lat;lon;type;limit;road;...). All supported countries use
 * the same 25-field layout. Files are cached per country and revalidated with ETag on every start
 * (forced weekly); entering a country not loaded yet fetches it automatically, mid-drive included.
 * Cameras of two countries closer than {@link #DEDUP_M} (border overlaps) count once.
 */
public final class Radars {
    private static final String TAG = "ForsighRadars";
    private static final String RB_BASE = "https://d2vll7dn69h3vz.cloudfront.net/radars_v3/radars_%s.db";
    private static final String RB_PREFIX = "rb_";
    private static final String PREFS = "forsigh_settings";
    private static final String KEY_ON = "radars_on";
    private static final String KEY_UNITS = "radars_units";
    static final String KEY_MAP_ICONS = "radars_map_icons";
    private static final String RB_TS = "rb_ts_";
    private static final String RB_ETAG = "rb_etag_";
    /** Never hammer a failed/unchanged country: minimum gap between attempts. */
    private static final long RB_RETRY_MS = 6L * 3600 * 1000;
    private static final long RB_FAIL_RETRY_MS = 2L * 60 * 1000;
    /** After this age, re-download even if the ETag still matches. */
    private static final long RB_FORCE_MS = 7L * 24 * 3600 * 1000;
    private static final int RB_MIN_RECS = 5;
    /** Two records closer than this are the same physical camera. */
    private static final double DEDUP_M = 40;
    /** A camera this far to the side of the heading line is on another road. */
    private static final double LATERAL_M = 45;
    /** Half-angle of the "ahead" cone (straight fallback). */
    private static final double CONE_DEG = 30;
    /** User forward field-of-view half-angle when matching Radarbot precomputed FOV cones (engine_user_fov=120 -> ±60°). */
    private static final double USER_FOV_HALF_DEG = 60;
    /** Degrees of latitude per metre, matching Radarbot's tl4.latitudeDistance constant. */
    private static final double DEG_PER_M = 8.993216059187306e-6;
    /**
     * A camera checks one direction of travel (its record's heading). A driver heading more than this
     * away from it is on the other carriageway, a crossing road or a road that forks off: no alert.
     */
    private static final double HEADING_TOL_DEG = 60;
    /** Feeds whose limits are in mph: UK, US, Isle of Man, Jersey, Puerto Rico, Bahamas, Belize. */
    private static final List<String> MPH_COUNTRIES = java.util.Arrays.asList("gb", "us", "im", "je", "pr", "bs", "bz");

    /**
     * Coarse country bounding boxes (minLat maxLat minLon maxLon) - one entry per country
     * Radarbot publishes a radars_v3 feed for (174 as of 2026-12, probed over the whole CDN;
     * each box is the feed's own camera extent plus 0.35 deg, isolated stray records left out).
     * Deliberately rough and allowed to overlap: a fix may match several, each match is simply
     * fetched if not cached yet. Facts, not borders art.
     */
    private static final String[] BOXES = {
            "ad 42.0910 42.9299 1.1275 2.0385", "ae 22.5936 26.3390 51.2953 56.7106", "af 31.4046 37.0806 64.4049 69.5432",
            "al 40.1046 42.0472 19.1123 21.1358", "am 38.8534 41.5772 43.4470 46.8015", "ao -9.3908 -5.0251 11.8639 13.9269",
            "ar -54.1239 -23.2117 -72.0313 -53.3026", "at 46.1752 49.3283 9.2289 17.4482", "au -43.2608 -12.0354 114.2749 153.8963",
            "az 38.3472 42.0403 44.8920 50.6841", "ba 42.3453 45.5684 15.4505 19.7857", "bb 12.7490 13.4681 -59.9686 -59.2680",
            "bd 21.6107 25.2872 88.9780 92.3064", "be 49.1738 51.8275 2.2363 6.6027", "bf 10.5450 13.9208 -4.6741 -1.0932",
            "bg 41.0566 44.4547 22.2034 28.9060", "bh 25.5164 26.6447 49.9633 51.0131", "bi -3.7373 -2.5306 28.7681 29.7389",
            "bj 6.0012 11.7010 1.4966 3.4116", "bn 4.5948 5.2948 114.5975 115.2975", "bo -18.3431 -17.1988 -67.4619 -62.7585",
            "br -33.0259 4.8288 -69.0410 -34.4458", "bs 24.7079 25.4079 -77.6778 -76.9778", "bw -25.0389 -24.2560 25.5321 26.3103",
            "by 51.5574 56.1350 23.2815 32.5631", "bz 16.9271 17.6272 -89.0026 -88.2873", "ca 41.9009 57.0832 -130.6788 -52.4330",
            "cf 4.0264 4.7264 18.2121 18.9121", "cg -5.1583 -0.9268 11.5509 16.2487", "ch 45.4936 48.0738 5.6256 10.7700",
            "ci 4.4309 9.9100 -8.0460 -2.4621", "cl -39.1179 -32.6433 -73.1070 -70.1701", "cm 3.4190 10.9516 9.2185 14.7092",
            "cn 21.7781 40.3391 103.4411 121.8349", "co 0.8465 11.8602 -77.6289 -72.1294", "cr 9.5280 11.2079 -86.1551 -83.5330",
            "cu 22.7095 23.4903 -82.7387 -82.0325", "cv 15.6889 16.3889 -23.2411 -22.5411", "cy 34.3128 35.9433 32.0476 34.7185",
            "cz 48.3741 51.3306 12.0133 18.9711", "de 47.0496 55.1484 5.6861 15.3339", "dk 54.4646 57.7831 8.0471 13.1031",
            "do 18.1045 19.6573 -71.1786 -68.0442", "dz 24.1720 37.2676 -2.5518 9.8402", "ec -4.3227 1.3203 -81.3104 -77.5220",
            "ee 57.7958 59.8043 23.3917 28.5061", "eg 23.8446 31.9293 26.2455 35.0104", "es 27.3916 44.0799 -18.2696 4.6185",
            "et 7.3265 11.8653 36.4906 42.4194", "fi 59.5157 67.1585 21.1562 30.6744", "fj -18.6015 -17.0937 176.9753 178.8950",
            "fr 41.0678 51.3983 -4.9350 9.8990", "gb 49.7601 58.9246 -7.9246 2.0780", "gd 11.8162 12.5162 -62.0803 -61.3803",
            "ge 40.8959 43.7430 39.6646 46.2092", "gf 4.4620 5.8415 -54.3877 -51.9654", "gh 4.5418 6.0369 -2.2992 0.3376",
            "gi 35.7816 36.4980 -5.7079 -4.9937", "gn 9.1573 9.8857 -14.0654 -13.3377", "gp 15.6377 16.7590 -62.0356 -60.9379",
            "gr 34.7533 41.7566 19.9089 26.8863", "gt 13.9473 17.2802 -91.1499 -90.0513", "gw 11.5365 12.2365 -15.9984 -15.2984",
            "gy 6.2202 7.1620 -58.5164 -57.4476", "hk 21.8939 22.8729 113.5712 114.6223", "hn 13.6395 16.1426 -89.1255 -85.5460",
            "hr 42.1664 46.8768 13.1711 19.7401", "ht 18.8800 19.5800 -72.8677 -72.1677", "hu 45.4466 48.8098 15.9632 23.1127",
            "id -9.0199 5.5746 96.6253 120.0452", "ie 51.4833 55.3944 -10.0248 -5.7105", "il 30.7121 33.3706 34.2238 35.8938",
            "im 53.8115 54.6599 -4.8915 -4.1345", "in 7.7711 34.8831 68.7719 95.7870", "iq 30.0690 37.5181 41.7771 48.1416",
            "ir 24.8327 40.0598 44.3435 61.4791", "is 63.4022 66.4933 -23.5740 -13.8232", "it 36.3724 47.2710 6.3633 18.7859",
            "je 48.8172 49.5866 -2.5333 -1.6939", "jm 17.6089 18.8428 -78.6890 -76.4382", "jo 29.2008 33.0518 34.6776 37.3399",
            "jp 25.9359 43.4546 127.4266 142.1684", "ke -4.0913 0.9565 33.7872 39.4115", "kg 39.8309 43.3552 71.3109 78.7319",
            "kh 10.2809 14.1323 102.6013 106.4904", "km -12.6397 -11.9397 43.3979 44.0979", "kr 32.9141 38.5298 125.8859 129.8994",
            "kw 28.1939 30.3516 46.3788 48.7388", "kz 40.4316 55.2698 50.7607 83.0943", "la 14.4891 21.8171 101.4717 106.2989",
            "lb 33.0043 34.4736 35.0296 36.0033", "li 46.7681 47.5581 9.1522 9.8737", "lk 5.6865 10.1500 79.4968 80.9830",
            "lt 53.6593 56.7049 20.7400 26.8006", "lu 49.1230 50.4399 5.3939 6.8336", "lv 55.5582 58.0525 20.7136 27.6781",
            "ly 24.4768 33.2142 12.2185 21.7584", "ma 22.8593 36.2137 -16.4438 -1.5165", "md 45.7701 48.6147 26.4339 30.0743",
            "me 41.6592 43.7016 18.3234 20.2048", "mg -21.8128 -18.5394 46.7551 47.9213", "mk 40.7281 42.5494 20.1798 22.8462",
            "ml 10.8663 14.8414 -12.5337 -3.8413", "mm 16.4204 22.3832 95.6145 96.9149", "mn 47.5075 48.3711 106.4360 107.3506",
            "mq 14.0849 15.1675 -61.5577 -60.5227", "mr 16.3165 20.3993 -16.5116 -13.3289", "mt 35.4885 36.3028 14.0493 14.8683",
            "mu -20.8663 -19.6571 57.0054 58.1002", "mv 3.8228 4.5690 73.1369 73.8955", "mw -16.7166 -13.5028 33.4534 35.5102",
            "mx 16.3920 33.0107 -117.3581 -86.4416", "my 1.1084 6.7734 99.4459 116.4644", "mz -26.3229 -12.6732 32.1005 40.8829",
            "na -23.3267 -20.6167 14.1326 17.4319", "ne 13.1743 13.8744 1.7187 2.4281", "ng 6.2391 11.5986 3.0027 8.7498",
            "ni 10.9962 14.3831 -87.4727 -83.0434", "nl 50.4616 53.6153 3.0152 7.5763", "no 57.6874 70.3158 4.6819 26.1789",
            "np 27.3089 28.5598 83.6354 85.7546", "nz -46.7524 -34.7794 167.9486 177.1724", "om 16.6430 25.6550 53.6428 59.7722",
            "pa 7.7495 9.3613 -83.1675 -79.1697", "pe -13.4422 -4.8223 -81.0344 -76.0823", "pf -17.8963 -17.1921 -149.9331 -149.1944",
            "ph 5.7772 16.7659 118.3811 126.3291", "pk 24.5363 34.7799 66.7010 74.7471", "pl 49.0870 55.1561 13.8922 24.2316",
            "pr 17.7728 18.7964 -67.3950 -65.6154", "ps 31.4475 32.5660 34.6564 35.7621", "pt 32.2891 41.9631 -27.5432 -6.7249",
            "py -27.7572 -22.3967 -57.9903 -53.9630", "qa 24.4277 26.4772 50.4324 51.9673", "re -21.7209 -20.5302 54.9022 56.1501",
            "ro 43.6327 48.1466 20.2944 29.1518", "rs 41.8893 46.4745 18.6278 22.8821", "ru 41.6565 69.7219 19.5806 159.0124",
            "rw -2.9932 -0.8392 28.5331 31.1122", "sa 16.1822 32.0295 34.4195 56.1490", "sd 12.3707 19.6635 30.1554 33.7752",
            "se 55.0378 68.1931 10.8587 24.4387", "sg 0.8978 1.8021 103.2762 104.3787", "si 45.1587 47.1712 13.1316 16.8080",
            "sk 47.5303 49.7182 16.6388 22.4271", "sm 43.5529 44.3329 12.0567 12.8569", "sn 12.0404 16.3976 -17.8191 -15.0714",
            "so 1.6819 9.9127 43.7048 45.6638", "sr 5.5017 6.2017 -57.2271 -56.5271", "ss 4.4652 5.1959 31.2240 31.9617",
            "sv 13.1128 14.5099 -90.1906 -87.5436", "sy 33.1597 37.5260 35.9194 42.4916", "td 10.2401 10.9401 15.2243 15.9243",
            "tg 5.8120 7.8535 0.8051 1.9889", "th 6.0322 20.7691 97.6335 105.7338", "tj 36.9209 40.6478 67.2266 71.0621",
            "tl -9.5890 -8.8890 123.8755 124.5755", "tm 37.5348 42.1824 52.5826 64.0679", "tn 33.4878 37.5819 8.5075 11.2051",
            "tr 35.5446 42.3726 25.5512 44.8551", "tt 10.2594 10.9817 -61.8004 -60.9406", "tw 21.6152 25.6438 119.7817 122.2149",
            "tz -11.0144 -1.3973 31.3585 39.5796", "ua 44.0765 51.8928 21.9219 38.2047", "ug -0.4146 0.6665 31.6291 32.8701",
            "us 18.0966 61.5308 -158.2202 -65.6841", "uy -35.3095 -29.8939 -58.6727 -53.0538", "uz 36.8752 43.4052 58.4946 73.3461",
            "ve 7.8824 11.0087 -71.9866 -62.4775", "vn 8.8262 23.1803 104.6237 109.5659", "ye 12.5262 17.2990 42.5958 47.3660",
            "za -34.7625 -23.5736 17.7678 31.8419", "zm -16.0254 -9.3334 26.3006 33.0519", "zw -18.1759 -17.4335 30.7003 31.4317",
    };

    private static final Object LOCK = new Object();
    private static boolean started;
    /**
     * Cameras: [0]=lat(1e-6), [1]=lon(1e-6), [2]=limit(0=none), [3]=type idx, [4]=precise(1/0),
     * [5]=heading(<0 omni, 0..359 one-way, 360..719 bidirectional),
     * optional Radarbot precomputed FOV cones [6..12]:
     * [6]=widthM, [7]=ang1(0.1 trig deg), [8]=fov1(0.1 deg), [9]=dist1(m),
     * [10]=ang2(0.1 trig deg), [11]=fov2(0.1 deg), [12]=dist2(m).
     */
    private static int[][] cams = new int[0][];
    /** D8 desugars lambdas into default-package synthetics that collide with Waze's classes; keep none. */
    private static final java.util.function.Function<Long, List<Integer>> KEY_FACTORY =
            new java.util.function.Function<Long, List<Integer>>() {
                @Override
                public List<Integer> apply(Long key) {
                    return new ArrayList<>();
                }
            };

    /** Grid of 0.05 deg cells: key -> camera indexes. */
    private static HashMap<Long, List<Integer>> grid = new HashMap<>();

    /** Per-country working sets, kept so a late arrival can rebuild the merged view. */
    private static final HashMap<String, List<int[]>> rbRows = new HashMap<>();
    private static final Set<String> rbFetching = new LinkedHashSet<>();
    private static final HashMap<String, Long> rbLastTry = new HashMap<>();
    /**
     * Average-speed sections per country, paired from the feed: a section's start record ("SC" with a
     * limit) names its end record in field 12. Each: {startLat, startLon, endLat, endLon (1e-6),
     * limit km/h, start heading (compass, -1 unknown)}.
     */
    private static final HashMap<String, List<int[]>> rbSections = new HashMap<>();

    /** Radarbot's camera type letters; a record's type is its index here (-1: unknown). */
    static final String[] TYPES = {
            "F", "S", "FT", "SC", "ME", "R", "TT", "C", "AR", "U", "IU", "TC", "PN", "CC",
            "SB", "CM", "ZC", "CP", "AS", "IP", "B", "RB", "RV", "FU",
    };

    static String typeOf(int[] cam) {
        return cam[3] < 0 || cam[3] >= TYPES.length ? null : TYPES[cam[3]];
    }

    /**
     * False for electronic toll checkpoints (TT): truck toll pillars and gantries (Germany's trunk
     * roads, Belgium, Poland) and free-flow toll gantries (Portugal, the French A79). None of them
     * checks speed, so a driver is not warned about them.
     */
    static boolean forCars(int[] cam) {
        return !"TT".equals(typeOf(cam));
    }

    /** Angle between two headings, 0..180. */
    private static double angleBetween(double a, double b) {
        return Math.abs(((a - b) % 360 + 540) % 360 - 180);
    }

    /**
     * False when the camera's own heading is known and a driver going {@code bearing} is not on its way.
     * {@code cam[5]} encoding: {@code < 0} = omnidirectional, {@code 0..359} = one-way compass bearing,
     * {@code 360..719} = bidirectional along axis {@code cam[5] - 360} (both directions, rejects cross roads).
     */
    private static boolean headingOk(int[] cam, double bearing) {
        if (cam.length < 6 || cam[5] < 0) return true;
        int h = cam[5];
        if (h >= 360) {
            int axis = h - 360;
            return angleBetween(axis, bearing) <= HEADING_TOL_DEG
                    || angleBetween((axis + 180) % 360, bearing) <= HEADING_TOL_DEG;
        }
        return angleBetween(h, bearing) <= HEADING_TOL_DEG;
    }

    /** Two records are the same physical camera position (safe across country rebuilds). */
    private static boolean sameCam(int[] a, int[] b) {
        return a != null && b != null && a[0] == b[0] && a[1] == b[1];
    }

    /** Pre-parsed country boxes so {@link #countryAt} never splits strings or parses doubles. */
    private static final String[] BOX_CC;
    private static final double[] BOX_MIN_LAT;
    private static final double[] BOX_MAX_LAT;
    private static final double[] BOX_MIN_LON;
    private static final double[] BOX_MAX_LON;

    static {
        int count = BOXES.length;
        String[] cc = new String[count];
        double[] minLa = new double[count];
        double[] maxLa = new double[count];
        double[] minLo = new double[count];
        double[] maxLo = new double[count];
        int k = 0;
        for (String box : BOXES) {
            String[] p = box.split(" ");
            if (p.length != 5) continue;
            cc[k] = p[0];
            minLa[k] = Double.parseDouble(p[1]);
            maxLa[k] = Double.parseDouble(p[2]);
            minLo[k] = Double.parseDouble(p[3]);
            maxLo[k] = Double.parseDouble(p[4]);
            k++;
        }
        BOX_CC = java.util.Arrays.copyOf(cc, k);
        BOX_MIN_LAT = java.util.Arrays.copyOf(minLa, k);
        BOX_MAX_LAT = java.util.Arrays.copyOf(maxLa, k);
        BOX_MIN_LON = java.util.Arrays.copyOf(minLo, k);
        BOX_MAX_LON = java.util.Arrays.copyOf(maxLo, k);
    }

    /** Two records are one camera only when they face the same way (the opposite carriageway is another). */
    private static boolean sameWay(int[] a, int[] b) {
        if (a.length < 6 || b.length < 6 || a[5] < 0 || b[5] < 0) return true;
        int ha = a[5], hb = b[5];
        if (ha >= 360 || hb >= 360) {
            int aa = ha >= 360 ? ha - 360 : ha;
            int ab = hb >= 360 ? hb - 360 : hb;
            double d = angleBetween(aa, ab);
            return d <= 45 || d >= 135;
        }
        return angleBetween(ha, hb) <= 90;
    }

    /** True for cameras that take pictures, as opposed to warning zones (mobile-camera areas, blackspots). */
    static boolean isCamera(int[] cam) {
        String t = typeOf(cam);
        if (t == null) return true;
        switch (t) {
            case "F": case "S": case "FT": case "SC": case "C": case "U": case "AR": case "CM":
                return true;
            default:
                return false;
        }
    }

    private Radars() {
    }

    // region setting

    public static boolean enabled(Context context) {
        // The Speed cameras switch decides; while the driver has not set it, Speed cameras everywhere does.
        android.content.SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.contains(KEY_ON) ? prefs.getBoolean(KEY_ON, false) : externalEverywhere();
    }

    /** True while Forsigh Patches -> Speed cameras everywhere is switched on (its own cfg_ flag, default off). */
    private static boolean externalEverywhere() {
        try {
            // The row starts off; a build without it knows no default for the key and would read it as on.
            String key = "CONFIG_VALUE_DANGER_ZONE_ENABLED";
            return !io.github.forsigh.waze.extension.audioapps.settings.ConfigGate.defaultOn(key)
                    && io.github.forsigh.waze.extension.audioapps.settings.ConfigGate.isOn(key);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Called by the panel when Speed cameras everywhere changes. Turned on, it also lifts an earlier
     * "off" of the Speed cameras switch, which can still stop the feed afterwards; turned off, the feed
     * goes on only if that switch is on.
     */
    public static void externalSupplyChanged(final Context context, boolean on) {
        try {
            MapIcons.invalidate();
            if (context == null) return;
            android.content.SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (on && !prefs.getBoolean(KEY_ON, false)) prefs.edit().remove(KEY_ON).commit();
            if (enabled(context)) start(context);
            main().post(new Runnable() {
                @Override
                public void run() {
                    try {
                        refreshListening();
                    } catch (Throwable ex) {
                        Log.w(TAG, "everywhere listen", ex);
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "externalSupplyChanged", t);
        }
    }

    public static void setEnabled(Context context, boolean on) {
        // commit(), not apply(): turning the cameras on must be readable by the start below.
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_ON, on).commit();
        MapIcons.invalidate();
        if (on) start(context); // off at launch: nothing ran yet
        main().post(new Runnable() {
            @Override
            public void run() {
                refreshListening(); // the car screen and the background have no activity to resume
            }
        });
    }

    /** Camera icons on Waze's map, for the cameras Waze does not show itself (on by default). */
    static boolean mapIcons(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_MAP_ICONS, true);
    }

    /** The panel changed a switch the map icons depend on: they are rebuilt on the next tick. */
    public static void mapIconsChanged() {
        MapIcons.invalidate();
    }

    /** The unit the cards and sheets show: Texts.UNITS_WAZE (default), _METRIC or _IMPERIAL. */
    public static int units(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_UNITS, Texts.UNITS_WAZE);
    }

    public static void setUnits(Context context, int choice) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_UNITS, choice).apply();
        Texts.unitChoice = choice;
        MapIcons.invalidate();
    }

    // endregion

    /** Panel entry: honours the switch, so a stale call after "off" starts nothing. */
    public static void startNow() {
        Context context = Contexts.app();
        if (context != null && enabled(context)) {
            start(context);
        }
    }

    /** Starts once per process: data, location and the card. Safe to call again. */
    public static void start(Context context) {
        if (context != null) {
            Texts.unitChoice = units(context);
            io.github.forsigh.waze.extension.audioapps.DebugLog.init(context);
        }
        // Nothing starts while the cameras are off: no download, no location.
        if (context == null || !enabled(context)) {
            return;
        }
        synchronized (LOCK) {
            if (started || context == null) {
                return;
            }
            started = true;
        }
        Context app = context.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                WazeCameras.load(app);
                loadData(app);
            }
        }, "Radars").start();
        MapIcons.start();
        main().post(new Runnable() {
            @Override
            public void run() {
                try {
                    ((Application) app).registerActivityLifecycleCallbacks(LIFECYCLE);
                    Activity up = foreground(); // Waze's screen is usually up before its config sync
                    if (up != null) LIFECYCLE.onActivityResumed(up);
                } catch (Throwable t) {
                    Log.w(TAG, "radars off", t);
                }
            }
        });
    }

    /** Waze reports the geometry of the route it guides along (a new trip, a reroute). */
    public static void onRouteGeometry(byte[] bytes) {
        // Injected into a native callback that runs while the car is moving: nothing may escape into
        // Waze's own stack, or turning nav on with a bad read would take the app down mid-route.
        try {
            if (bytes == null) return;
            Context context = Contexts.app();
            // Always keep Waze's route polyline for radars and the driving assistant (including native multi-stop).
            if (context == null) return;
            DebugLog.init(context);
            boolean debuggable = (context.getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0;
            RouteTracker.onGeometry(bytes, debuggable);
        } catch (Throwable t) {
            Log.w(TAG, "route geometry hook", t);
        }
    }

    /** One-line diagnostic state for the panel's Logs report (no positions). */
    public static String diagnosticSummary(Context context) {
        try {
            boolean on = context != null && enabled(context);
            boolean icons = context != null && mapIcons(context);
            int total;
            List<String> countries;
            synchronized (LOCK) {
                total = cams.length;
                countries = new ArrayList<>(rbRows.keySet());
            }
            java.util.Collections.sort(countries);
            RouteTracker.Route rt = RouteTracker.current();
            String routeState = rt != null && rt.size() >= 2
                    ? "active (" + rt.size() + " pts, " + Math.round(rt.length()) + " m, mode="
                    + (lastRouteMode ? "route" : "free") + ")"
                    : "none";
            return "Radars: " + (on ? "on" : "off")
                    + ", mapIcons=" + (icons ? "on" : "off")
                    + ", countries=" + countries
                    + ", cams=" + total
                    + ", route=" + routeState
                    + ", car=" + (CarCard.active() ? "active" : "off")
                    + ", " + MapIcons.diagnosticState()
                    + ", " + WazeCameras.diagnosticState();
        } catch (Throwable ignored) {
            return "Radars: unavailable";
        }
    }

    /** Waze clears its destination: it does so on every reroute too, so this is only logged. */
    public static void onRouteCleared() {
        DebugLog.log("ForsighRoute", "callback: destination cleared");
    }

    /** Waze swaps the id of its route (every reroute does): the new geometry follows, so nothing to drop. */
    public static void onRouteIdCleared() {
        DebugLog.log("ForsighRoute", "callback: route id cleared");
    }

    /** Car session up: the feed and its location run without Waze's phone screen. */
    public static void startForCar(Context context) {
        carUp = true;
        if (context == null || !enabled(context)) return;
        start(context);
        refreshListening();
    }

    /** Car session gone: location stops unless Waze's phone screen or a navigation still needs it. */
    public static void carEnded() {
        carUp = false;
        refreshListening();
    }

    // region data loading

    private static void loadData(Context context) {
        loadRbCache(context);
        revalidateRb(context);
        seedCountryFromLastKnown(context);
    }

    /** Pre-fetches the user's country DB from cached system location before any GPS satellite lock. */
    @SuppressLint("MissingPermission")
    private static void seedCountryFromLastKnown(Context context) {
        try {
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return;
            Location freshest = null;
            String[] providers = {LocationManager.GPS_PROVIDER, "fused",
                    LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER};
            for (String p : providers) {
                try {
                    Location loc = lm.getLastKnownLocation(p);
                    if (loc != null && (freshest == null || loc.getTime() > freshest.getTime())) {
                        freshest = loc;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (freshest != null) {
                ensureCountryLoaded(context, freshest.getLatitude(), freshest.getLongitude());
            }
        } catch (Throwable ignored) {
        }
    }

    /** Never buffer more than this many bytes from any feed (files are <2 MB in practice). */
    private static final int MAX_DOWNLOAD = 32 * 1024 * 1024;

    private static byte[] read(InputStream in) throws java.io.IOException {
        try (InputStream s = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            for (int n; (n = s.read(buf)) > 0; ) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    /** Like read(), but gives up (returns null) past {@link #MAX_DOWNLOAD} bytes. */
    private static byte[] readCapped(InputStream in) throws java.io.IOException {
        try (InputStream s = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 20);
            byte[] buf = new byte[16384];
            int total = 0;
            for (int n; (n = s.read(buf)) > 0; ) {
                total += n;
                if (total > MAX_DOWNLOAD) {
                    return null;
                }
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    // endregion

    // region radarbot feed

    private static File rbCacheDir(Context context) {
        File dir = context.getNoBackupFilesDir();
        if (dir == null) dir = context.getFilesDir();
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    /** One-time move of Radarbot cache files out of files/, which Waze 5.30 clears on upgrade. */
    private static void migrateRbCache(Context context, File targetDir) {
        File oldDir = context.getFilesDir();
        if (oldDir == null || oldDir.equals(targetDir)) return;
        File[] legacy = oldDir.listFiles();
        for (File f : legacy == null ? new File[0] : legacy) {
            String n = f.getName();
            if (!n.startsWith(RB_PREFIX) || !n.endsWith(".txt") || f.length() == 0) continue;
            File dest = new File(targetDir, n);
            if (dest.exists()) continue;
            try {
                byte[] data = java.nio.file.Files.readAllBytes(f.toPath());
                try (java.io.FileOutputStream out = new java.io.FileOutputStream(dest)) {
                    out.write(data);
                }
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            } catch (Throwable t) {
                Log.w(TAG, "radars: rb cache migrate failed " + n + ": " + t);
            }
        }
    }

    /** Reads every country file cached by an earlier download. */
    private static void loadRbCache(Context context) {
        File dir = rbCacheDir(context);
        migrateRbCache(context, dir);
        File[] files = dir.listFiles();
        for (File f : files == null ? new File[0] : files) {
            String n = f.getName();
            if (!n.startsWith(RB_PREFIX) || !n.endsWith(".txt") || f.length() == 0) continue;
            String cc = n.substring(RB_PREFIX.length(), n.length() - 4).toLowerCase(Locale.ROOT);
            if (!cc.matches("[a-z]{2}")) continue;
            try {
                List<int[]> rows = new ArrayList<>();
                if (parseRb(new String(read(new java.io.FileInputStream(f)), StandardCharsets.UTF_8), cc, rows)) {
                    synchronized (LOCK) {
                        rbRows.put(cc, rows);
                    }
                    Log.i(TAG, "radars: rb " + cc + " cached, " + rows.size());
                }
            } catch (Throwable t) {
                Log.w(TAG, "radars: rb cache unreadable " + cc + ": " + t);
            }
        }
        boolean any;
        synchronized (LOCK) {
            any = !rbRows.isEmpty();
        }
        if (any) rebuild();
    }

    /** Conditional refresh of everything cached; forced full download past a week. */
    private static void revalidateRb(final Context context) {
        final SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        final long now = System.currentTimeMillis();
        List<String> cached;
        synchronized (LOCK) {
            cached = new ArrayList<>(rbRows.keySet());
        }
        for (final String cc : cached) {
            long ts = prefs.getLong(RB_TS + cc, 0);
            boolean force = now - ts > RB_FORCE_MS;
            if (!force && now - ts < RB_RETRY_MS && ts > 0) {
                continue; // tried recently, leave it alone this start
            }
            final boolean forced = force;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    fetchRb(context, cc, forced);
                }
            }, "RbRefresh-" + cc).start();
        }
    }

    /**
     * Fetch one country: ETag-conditional GET, -0x10 decode, sanity check, cache, merge.
     * Called from revalidation and from the on-fix country hook.
     */
    private static void fetchRb(final Context context, final String cc, boolean forceGet) {
        synchronized (rbFetching) {
            if (!rbFetching.add(cc)) return;
        }
        try {
            String url = String.format(RB_BASE, cc);
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(45000);
            c.setInstanceFollowRedirects(true);
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String etag = prefs.getString(RB_ETAG + cc, null);
            // A 304 only helps when the rows are already here. Waze empties its files directory when
            // its version changes, and the ETag outlives the file: a conditional GET then answers
            // "unchanged" for data the phone no longer has, and the country stays silent for a week.
            boolean held;
            synchronized (LOCK) {
                held = rbRows.containsKey(cc);
            }
            boolean cond = !forceGet && etag != null && held;
            if (cond) c.setRequestProperty("If-None-Match", etag);
            int code = c.getResponseCode();
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED) {
                prefs.edit().putLong(RB_TS + cc, System.currentTimeMillis()).apply();
                Log.i(TAG, "radars: rb " + cc + " unchanged (304)");
                return;
            }
            if (code != HttpURLConnection.HTTP_OK) {
                Log.w(TAG, "radars: rb " + cc + " HTTP " + code);
                return;
            }
            String serverEtag = c.getHeaderField("ETag");
            byte[] raw = readCapped(c.getInputStream());
            if (raw == null) {
                Log.w(TAG, "radars: rb " + cc + " response over " + MAX_DOWNLOAD + " bytes, skipped");
                return;
            }
            byte[] dec = new byte[raw.length];
            for (int i = 0; i < raw.length; i++) {
                dec[i] = (byte) ((raw[i] - 0x10) & 0xFF);
            }
            String text = new String(dec, StandardCharsets.UTF_8);
            List<int[]> rows = new ArrayList<>();
            if (!parseRb(text, cc, rows)) {
                Log.w(TAG, "radars: rb " + cc + " rejected (" + rows.size() + " usable rows)");
                return;
            }
            File cache = new File(rbCacheDir(context), RB_PREFIX + cc + ".txt");
            File tmp = new File(cache.getPath() + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(text.getBytes(StandardCharsets.UTF_8));
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.renameTo(cache);
            SharedPreferences.Editor pe = prefs.edit()
                    .putLong(RB_TS + cc, System.currentTimeMillis());
            if (serverEtag != null) pe.putString(RB_ETAG + cc, serverEtag);
            pe.apply();
            synchronized (LOCK) {
                rbRows.put(cc, rows);
            }
            rebuild();
            Log.i(TAG, "radars: rb " + cc + " updated, " + rows.size() + " rows"
                    + (serverEtag != null ? " etag=" + serverEtag : ""));
        } catch (Throwable t) {
            Log.w(TAG, "radars: rb " + cc + " fetch failed: " + t);
        } finally {
            synchronized (rbLastTry) {
                rbLastTry.put(cc, System.currentTimeMillis());
            }
            synchronized (rbFetching) {
                rbFetching.remove(cc);
            }
        }
    }

    /** Countries whose coarse box contains the point. */
    static List<String> countryAt(double lat, double lon) {
        List<String> out = new ArrayList<>(2);
        for (int i = 0; i < BOX_CC.length; i++) {
            if (lat >= BOX_MIN_LAT[i] && lat <= BOX_MAX_LAT[i]
                    && lon >= BOX_MIN_LON[i] && lon <= BOX_MAX_LON[i]) {
                out.add(BOX_CC[i]);
            }
        }
        return out;
    }

    /** On-fix hook: keep every country the driver is in (or heading through) loaded. */
    private static void ensureCountryLoaded(Context context, double lat, double lon) {
        List<String> ccs = countryAt(lat, lon);
        long now = System.currentTimeMillis();
        for (String cc : ccs) {
            fetchCountryIfNeeded(context, cc, now);
        }
    }

    /** Map-pan hook: load Radarbot country feeds visible in the map box even without a live GPS fix. */
    static void ensureCountriesInBox(Context context, double minLat, double minLon, double maxLat, double maxLon) {
        if (context == null) return;
        double cLat = (minLat + maxLat) * 0.5;
        double cLon = (minLon + maxLon) * 0.5;
        double[][] pts = {{cLat, cLon}, {minLat, minLon}, {minLat, maxLon}, {maxLat, minLon}, {maxLat, maxLon}};
        LinkedHashSet<String> ccs = new LinkedHashSet<>();
        for (double[] pt : pts) {
            for (String cc : countryAt(pt[0], pt[1])) {
                if (ccs.size() >= 4) break;
                ccs.add(cc);
            }
            if (ccs.size() >= 4) break;
        }
        long now = System.currentTimeMillis();
        for (String cc : ccs) {
            fetchCountryIfNeeded(context, cc, now);
        }
    }

    private static void fetchCountryIfNeeded(final Context context, final String cc, long now) {
        boolean have;
        synchronized (LOCK) {
            have = rbRows.containsKey(cc);
        }
        if (have) return;
        synchronized (rbFetching) {
            if (rbFetching.contains(cc)) return;
        }
        Long lastTry;
        synchronized (rbLastTry) {
            lastTry = rbLastTry.get(cc);
        }
        if (lastTry != null && !shouldRetryCountry(false, lastTry, now)) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                fetchRb(context, cc, false);
            }
        }, "RbFetch-" + cc).start();
    }

    /** Uncached countries retry quickly (2 min) after an offline failure; cached ones wait 6 h. Pure. */
    public static boolean shouldRetryCountry(boolean haveRows, long lastTryMs, long nowMs) {
        long interval = haveRows ? RB_RETRY_MS : RB_FAIL_RETRY_MS;
        return nowMs - lastTryMs >= interval;
    }

    /** Number of 0.05° longitude cells needed to cover {@code radiusM} east/west at {@code lat}. Pure. */
    public static int lonCellReach(double lat, double radiusM) {
        double cosLat = Math.max(0.1, Math.cos(Math.toRadians(lat)));
        return Math.max(1, (int) Math.ceil(radiusM / (5000.0 * cosLat)));
    }

    /**
     * Radarbot record layout: id;lat;lon;typeLetter;limit;road;f6..f24 (25 fields).
     * Header line: CC;version;date;count;flag. Accepts the file only when the header
     * country matches and enough well-formed rows were read.
     */
    private static boolean parseRb(String text, String cc, List<int[]> out) {
        String[] lines = text.split("\n");
        if (lines.length < 2) return false;
        String[] head = lines[0].split(";");
        if (head.length < 4 || !head[0].trim().equalsIgnoreCase(cc)) return false;
        int ok = 0;
        HashMap<String, int[]> scById = new HashMap<>();
        List<String[]> scStarts = new ArrayList<>();
        for (int n = 1; n < lines.length; n++) {
            String l = lines[n];
            if (l.isEmpty()) continue;
            String[] f = l.split(";", -1);
            if (f.length < 6) continue;
            try {
                double la = Double.parseDouble(f[1].trim());
                double lo = Double.parseDouble(f[2].trim());
                if (la < -90 || la > 90 || lo < -180 || lo > 180) continue;
                int limit = 0;
                String lim = f[4].trim();
                if (lim.matches("\\d{1,3}")) {
                    int v = Integer.parseInt(lim);
                    // Countries whose road signs are in miles per hour store limits in mph (the US
                    // file is full of 25/35/45/55, Jersey's 20/30/40); every other country, Ireland
                    // and Canada included, stores km/h like the cards' internal unit.
                    if (MPH_COUNTRIES.contains(cc) && v > 0) {
                        v = (int) Math.round(v * 1.60934);
                    }
                    if (v > 0 && v <= 200) limit = v;
                }
                int t = -1;
                String ty = f[3].trim();
                for (int k = 0; k < TYPES.length; k++) {
                    if (TYPES[k].equals(ty)) { t = k; break; }
                }
                int decimals = Math.min(decimals(f[1].trim()), decimals(f[2].trim()));
                // field 7: directionality (0 = all directions, 1 = one-way, 2 = bidirectional).
                // field 8: direction of travel stored in mathematical/trig degrees (0 = East, CCW).
                // Convert to standard Android compass bearing (0 = North, CW): (90 - angle) mod 360.
                int dirMode = 1;
                if (f.length > 7) {
                    String dm = f[7].trim();
                    if ("0".equals(dm)) dirMode = 0;
                    else if ("2".equals(dm)) dirMode = 2;
                }
                int heading = -1;
                if (dirMode != 0 && f.length > 8) {
                    try {
                        double h = Double.parseDouble(f[8].trim());
                        if (h >= 0 && h <= 360) {
                            int compass = ((90 - (int) Math.round(h)) % 360 + 360) % 360;
                            heading = dirMode == 2 ? (360 + compass) : compass;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
                // fields 13..19: Radarbot server-precomputed curved-road FOV cones D (primary) and E (opposite).
                // f[13]=width(m), f[14]=ang1(trig deg), f[15]=fov1(deg), f[16]=dist1(m),
                // f[17]=ang2(trig deg), f[18]=fov2(deg), f[19]=dist2(m).
                int fovW = 0, a1 = -1, fov1 = 0, d1 = 0, a2 = -1, fov2 = 0, d2 = 0;
                if (dirMode != 0 && f.length >= 17) {
                    double wVal = 30.0;
                    try {
                        double parsedW = Double.parseDouble(f[13].trim());
                        if (parsedW > 0) wVal = parsedW;
                    } catch (NumberFormatException ignored) {
                    }
                    try {
                        double a1Val = Double.parseDouble(f[14].trim());
                        double fov1Val = Double.parseDouble(f[15].trim());
                        double d1Val = Double.parseDouble(f[16].trim());
                        if (a1Val >= 0 && a1Val <= 360 && fov1Val > 0.1 && fov1Val <= 120 && d1Val > 0) {
                            fovW = (int) Math.round(Math.max(10.0, Math.min(wVal, 200.0)));
                            a1 = (int) Math.round(a1Val * 10.0);
                            fov1 = (int) Math.round(fov1Val * 10.0);
                            d1 = clampFovDist(d1Val);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                    if (dirMode == 2 && f.length >= 20) {
                        try {
                            double a2Val = Double.parseDouble(f[17].trim());
                            double fov2Val = Double.parseDouble(f[18].trim());
                            double d2Val = Double.parseDouble(f[19].trim());
                            if (a2Val >= 0 && a2Val <= 360 && fov2Val > 0.1 && fov2Val <= 120 && d2Val > 0) {
                                if (fovW == 0) {
                                    fovW = (int) Math.round(Math.max(10.0, Math.min(wVal, 200.0)));
                                }
                                a2 = (int) Math.round(a2Val * 10.0);
                                fov2 = (int) Math.round(fov2Val * 10.0);
                                d2 = clampFovDist(d2Val);
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
                if ("SC".equals(ty)) {
                    scById.put(f[0].trim(), new int[] {(int) Math.round(la * 1e6), (int) Math.round(lo * 1e6),
                            limit, heading});
                    if (limit > 0 && f.length > 12 && !f[12].trim().isEmpty()) scStarts.add(f);
                }
                if (d1 > 0 || d2 > 0) {
                    out.add(new int[] {(int) Math.round(la * 1e6), (int) Math.round(lo * 1e6),
                            limit, t, decimals >= 4 ? 1 : 0, heading,
                            fovW, a1, fov1, d1, a2, fov2, d2});
                } else {
                    out.add(new int[] {(int) Math.round(la * 1e6), (int) Math.round(lo * 1e6),
                            limit, t, decimals >= 4 ? 1 : 0, heading});
                }
                ok++;
            } catch (NumberFormatException ignored) {
            }
        }
        List<int[]> sections = new ArrayList<>();
        for (String[] f : scStarts) {
            int[] start = scById.get(f[0].trim());
            int[] end = scById.get(f[12].trim());
            if (start == null || end == null || end == start) continue;
            int h = sectionHeading(start[0], start[1], end[0], end[1], start[3]);
            sections.add(new int[] {start[0], start[1], end[0], end[1], start[2], h});
        }
        if (ok >= RB_MIN_RECS) {
            synchronized (LOCK) {
                rbSections.put(cc, sections);
            }
        }
        return ok >= RB_MIN_RECS;
    }

    /** Sections whose start lies within {@code radiusM} of the point (records shared, read only). */
    static List<int[]> sectionsNear(double lat, double lon, int radiusM) {
        List<int[]> found = new ArrayList<>();
        synchronized (LOCK) {
            for (List<int[]> list : rbSections.values()) {
                for (int[] sc : list) {
                    if (meters(lat, lon, sc[0] / 1e6, sc[1] / 1e6) <= radiusM) found.add(sc);
                }
            }
        }
        return found;
    }

    // endregion

    private static int decimals(String s) {
        int dot = s.indexOf('.');
        return dot < 0 ? 0 : s.length() - dot - 1;
    }

    private static long cell(double lat, double lon) {
        return ((long) Math.floor(lat * 20) << 32) ^ (long) (Math.floor(lon * 20) + 100000);
    }

    /**
     * The merged view of every loaded country, deduplicated by position: a camera listed by two
     * countries (border overlaps) counts once, the first record keeping its spot and taking a limit,
     * type or precision only the other one has.
     */
    private static void rebuild() {
        HashMap<String, List<int[]>> rb;
        synchronized (LOCK) {
            rb = new HashMap<>(rbRows);
        }
        List<int[]> merged = new ArrayList<>(4096);
        HashMap<Long, List<Integer>> index = new HashMap<>();
        int duplicates = 0;
        for (List<int[]> rows : rb.values()) {
            for (int[] r : rows) {
                double la = r[0] / 1e6, lo = r[1] / 1e6;
                int best = -1;
                double bestD = Double.MAX_VALUE;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        List<Integer> ids = index.get(cell(la + dy * 0.05, lo + dx * 0.05));
                        if (ids == null) continue;
                        for (int id : ids) {
                            int[] m = merged.get(id);
                            if (!sameWay(m, r)) continue;
                            double d = meters(la, lo, m[0] / 1e6, m[1] / 1e6);
                            if (d < bestD) { bestD = d; best = id; }
                        }
                    }
                }
                if (best >= 0 && bestD <= DEDUP_M) {
                    int[] m = merged.get(best);
                    // a camera beats a warning zone at the same spot: its type and limit win
                    if (!isCamera(m) && isCamera(r) && r[3] >= 0) m[3] = r[3];
                    if (m[2] == 0 && r[2] > 0 && isCamera(m)) m[2] = r[2];
                    if (m[3] < 0 && r[3] >= 0) m[3] = r[3];
                    if (m[4] == 0) m[4] = r[4];
                    if (m.length < 13 && r.length >= 13) {
                        int[] upgraded = r.clone();
                        System.arraycopy(m, 0, upgraded, 0, Math.min(m.length, 6));
                        merged.set(best, upgraded);
                    }
                    duplicates++;
                    continue;
                }
                merged.add(r.clone());
                index.computeIfAbsent(cell(la, lo), KEY_FACTORY).add(merged.size() - 1);
            }
        }
        synchronized (LOCK) {
            cams = merged.toArray(new int[0][]);
            grid = index;
        }
        Log.i(TAG, "radars: merged total=" + merged.size() + " duplicates=" + duplicates
                + " countries=" + rb.keySet());
        MapIcons.invalidate(); // the data came after the first map draw: put its icons up now
        try {
            io.github.forsigh.waze.extension.audioapps.drive.Drive.onCamerasUpdated();
        } catch (Throwable ignored) {
        }
    }

    /** True once at least one Radarbot record has been loaded into memory. */
    static boolean camerasLoaded() {
        synchronized (LOCK) {
            return cams != null && cams.length > 0;
        }
    }

    /** True when every Radarbot country feed covering the latest GPS fix is loaded in memory. */
    static boolean currentCountryLoaded() {
        Location fix = last;
        if (fix == null) return false;
        List<String> ccs = countryAt(fix.getLatitude(), fix.getLongitude());
        if (ccs.isEmpty()) return false;
        synchronized (LOCK) {
            for (String cc : ccs) {
                if (!rbRows.containsKey(cc)) return false;
            }
        }
        return true;
    }

    static int currentWarnM() {
        return warnNow;
    }

    /**
     * True when a real fixed camera for cars (never ME mobile zones, TT tolls, or warning zones)
     * lies within {@code radiusM}, respecting {@code bearingOrNaN} when provided.
     */
    static boolean hasFixedCameraNear(double lat, double lon, int radiusM, float bearingOrNaN) {
        boolean checkBearing = !Float.isNaN(bearingOrNaN);
        for (int[] c : near(lat, lon, radiusM, 16)) {
            if (!isCamera(c) || !forCars(c)) continue;
            if (checkBearing && !headingOk(c, bearingOrNaN)) continue;
            return true;
        }
        return false;
    }

    /**
     * True when a real fixed camera lies within {@code routeRadiusM} along {@code r} of
     * {@code (lat, lon)}, falling back to {@code radialFallbackM} radial match when off-route.
     */
    static boolean hasFixedCameraNearRoute(RouteTracker.Route r, double lat, double lon,
                                           int routeRadiusM, int radialFallbackM) {
        if (r != null && r.size() >= 2) {
            RouteTracker.Fit pFit = RouteTracker.locateReadOnly(r, lat, lon, Float.NaN, 80);
            if (pFit != null) {
                for (int[] c : near(lat, lon, routeRadiusM + 100, 24)) {
                    if (!isCamera(c) || !forCars(c)) continue;
                    RouteTracker.Fit cFit = RouteTracker.locateReadOnly(r, c[0] / 1e6, c[1] / 1e6, Float.NaN, 60);
                    if (cFit == null || cFit.lateral > 60) continue;
                    if (Math.abs(cFit.along - pFit.along) <= routeRadiusM && headingOk(c, pFit.bearing)) {
                        return true;
                    }
                }
                return false;
            }
        }
        return hasFixedCameraNear(lat, lon, radialFallbackM, Float.NaN);
    }

    /** The newest location fix seen; null before the first one. */
    static Location lastFix() {
        return last;
    }

    /**
     * Cameras within {@code radius} meters of a point, nearest first, at most {@code cap}. Each entry
     * is the camera's record (shared, not to be changed).
     */
    static List<int[]> near(double lat, double lon, int radius, int cap) {
        int[][] list;
        HashMap<Long, List<Integer>> g;
        synchronized (LOCK) {
            list = cams;
            g = grid;
        }
        List<int[]> out = new ArrayList<>();
        List<Float> dist = new ArrayList<>();
        int reachLat = Math.max(1, (int) Math.ceil(radius / 5000.0)); // a cell is 0.05 deg, about 5.5 km north-south
        int reachLon = lonCellReach(lat, radius);
        float[] d = new float[1];
        for (int dy = -reachLat; dy <= reachLat; dy++) {
            for (int dx = -reachLon; dx <= reachLon; dx++) {
                List<Integer> idx = g.get(cell(lat + dy * 0.05, lon + dx * 0.05));
                if (idx == null) continue;
                for (int i : idx) {
                    int[] c = list[i];
                    Location.distanceBetween(lat, lon, c[0] / 1e6, c[1] / 1e6, d);
                    if (d[0] > radius) continue;
                    int at = 0;
                    while (at < dist.size() && dist.get(at) <= d[0]) at++;
                    if (at >= cap) continue;
                    out.add(at, c);
                    dist.add(at, d[0]);
                    if (out.size() > cap) {
                        out.remove(cap);
                        dist.remove(cap);
                    }
                }
            }
        }
        return out;
    }

    /**
     * Cameras inside a latitude/longitude box (degrees), nearest to {@code (cLat, cLon)} first, at most
     * {@code cap}. Each entry is the camera's record (shared, not to be changed).
     */
    static List<int[]> inBox(double minLat, double minLon, double maxLat, double maxLon,
                             double cLat, double cLon, int cap) {
        int[][] list;
        HashMap<Long, List<Integer>> g;
        synchronized (LOCK) {
            list = cams;
            g = grid;
        }
        List<int[]> out = new ArrayList<>();
        if (g == null) return out;
        int lo0 = (int) (minLat * 1e6), lo1 = (int) (minLon * 1e6);
        int hi0 = (int) (maxLat * 1e6), hi1 = (int) (maxLon * 1e6);
        for (double la = Math.floor(minLat * 20) / 20; la <= maxLat; la += 0.05) {
            for (double lo = Math.floor(minLon * 20) / 20; lo <= maxLon; lo += 0.05) {
                List<Integer> idx = g.get(cell(la + 0.025, lo + 0.025)); // a cell's middle: no edge rounding
                if (idx == null) continue;
                for (int i : idx) {
                    int[] c = list[i];
                    if (c[0] >= lo0 && c[0] <= hi0 && c[1] >= lo1 && c[1] <= hi1) out.add(c);
                }
            }
        }
        final double kLon = Math.cos(Math.toRadians(cLat));
        out.sort((a, b) -> Double.compare(flat(a, cLat, cLon, kLon), flat(b, cLat, cLon, kLon)));
        return out.size() > cap ? new ArrayList<>(out.subList(0, cap)) : out;
    }

    /** Squared flat distance in degrees, good enough to order cameras on one screen. */
    private static double flat(int[] c, double lat, double lon, double kLon) {
        double dy = c[0] / 1e6 - lat, dx = (c[1] / 1e6 - lon) * kLon;
        return dy * dy + dx * dx;
    }

    /**
     * The camera ahead whose distance fits an alert {@code routeMeters} ahead along the road, or
     * null. Uses Waze's active route polyline when available (so bends and ramps match accurately);
     * otherwise falls back to straight-line distance (which may be up to 30% shorter on bends).
     */
    static int[] aheadAt(int routeMeters) {
        return aheadAt(routeMeters, 120);
    }

    static int[] aheadAt(int routeMeters, int minTolM) {
        return aheadAtInternal(routeMeters, minTolM, true);
    }

    /** True when any Radarbot record (including warning zones) matches {@code routeMeters} ahead. */
    static boolean hasAnyCameraAheadAt(int routeMeters, int minTolM) {
        return aheadAtInternal(routeMeters, minTolM, false) != null;
    }

    private static int[] aheadAtInternal(int routeMeters, int minTolM, boolean camerasOnly) {
        Location fix = last;
        float bearing = lastBearing;
        if (fix == null || routeMeters <= 0) return null;
        int minTol = Math.max(80, minTolM);
        double lat = fix.getLatitude(), lon = fix.getLongitude();
        RouteTracker.Route rt = RouteTracker.current();
        if (rt != null && rt.size() >= 2) {
            double acc = fix.hasAccuracy() ? fix.getAccuracy() : 10;
            RouteTracker.Fit me = RouteTracker.locateReadOnly(rt, lat, lon, bearing, Math.max(60, acc * 2));
            if (me != null) {
                int[][] list;
                HashMap<Long, List<Integer>> g;
                synchronized (LOCK) {
                    list = cams;
                    g = grid;
                }
                double tol = Math.max((double) minTol, routeMeters * 0.15);
                double maxStraight = routeMeters + tol + 100.0;
                double lateralMax = ROUTE_LATERAL_M + 10.0;
                double cosLat = Math.cos(Math.toRadians(lat));
                int reachLat = Math.max(1, (int) Math.ceil(maxStraight / 5000.0));
                int reachLon = lonCellReach(lat, maxStraight);
                int[] bestRoute = null;
                double bestGap = Double.MAX_VALUE;
                for (int dy = -reachLat; dy <= reachLat; dy++) {
                    for (int dx = -reachLon; dx <= reachLon; dx++) {
                        List<Integer> idx = g.get(cell(lat + dy * 0.05, lon + dx * 0.05));
                        if (idx == null) continue;
                        for (int i : idx) {
                            int[] c = list[i];
                            if ((camerasOnly && !isCamera(c)) || !forCars(c)) continue;
                            double cLat = c[0] / 1e6, cLon = c[1] / 1e6;
                            if (approxMeters(lat, lon, cLat, cLon, cosLat) > maxStraight) continue;
                            int camHead = c.length >= 6 ? c[5] : -1;
                            RouteTracker.Fit f = RouteTracker.ahead(rt, me.segment, cLat, cLon,
                                    0, routeMeters + tol, camHead);
                            if (f == null || f.lateral > lateralMax) continue;
                            double ds = f.along - me.along;
                            double gap = Math.abs(ds - routeMeters);
                            if (ds < 0 || gap > tol || !headingOk(c, f.bearing)) continue;
                            if (gap < bestGap) {
                                bestGap = gap;
                                bestRoute = c;
                            }
                        }
                    }
                }
                if (bestRoute != null) return bestRoute;
            }
        }
        if (Float.isNaN(bearing)) return null;
        double min = routeMeters * 0.7 - minTol, max = routeMeters + minTol;
        int[] best = null;
        double bestGap = Double.MAX_VALUE;
        float[] out = new float[2];
        for (int[] c : near(lat, lon, (int) max, 32)) {
            if ((camerasOnly && !isCamera(c)) || !forCars(c)) continue;
            Location.distanceBetween(lat, lon, c[0] / 1e6, c[1] / 1e6, out);
            double d = out[0];
            if (d < min || d > max) continue;
            double off = Math.abs(((out[1] - bearing) % 360 + 540) % 360 - 180);
            if (!fovMatches(c, lat, lon, bearing, out[1]) && (off > CONE_DEG + 15 || !headingOk(c, bearing))) continue;
            double gap = Math.abs(d - routeMeters);
            if (gap < bestGap) {
                bestGap = gap;
                best = c;
            }
        }
        return best;
    }

    /** Fast equirectangular distance (meters) for coarse pre-filtering before route projection. */
    private static double approxMeters(double la1, double lo1, double la2, double lo2, double cosLat) {
        double dx = (lo2 - lo1) * cosLat * 111320.0;
        double dy = (la2 - la1) * 110574.0;
        return Math.sqrt(dx * dx + dy * dy);
    }

    private static double meters(double la1, double lo1, double la2, double lo2) {
        float[] out = new float[2];
        Location.distanceBetween(la1, lo1, la2, lo2, out);
        return out[0];
    }

    // endregion

    // region tracking

    private static volatile Handler mainHandler;

    private static Handler main() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }
    private static volatile Location last;
    private static int[] active;
    /** The closest the car came to the active camera (meters). */
    private static int activeBest;
    /** Heading of the last usable fix (degrees), NaN before the first one. */
    private static volatile float lastBearing = Float.NaN;
    /** The camera the last beep was for, kept while the card is briefly gone, and when it was last seen. */
    private static int[] announced;
    private static long announcedAt;
    /** An announced camera unseen this long counts as news again (a later trip past it). */
    private static final long ANNOUNCED_MS = 5 * 60_000L;
    /** Over the limit this close to a camera, the beep repeats until it is passed. */
    private static final int OVERSPEED_M = 500;
    private static final long OVERSPEED_BEEP_MS = 900; // fixes come about every second: never skip one
    private static long overspeedBeepAt;
    /** The shown camera was already warned about within OVERSPEED_M ("always sound near cameras"). */
    private static boolean reminded;
    static final int SOUND_NONE = 0, SOUND_BEEP = 1, SOUND_SERIES = 2;
    /** How much longer the series lasts than a single beep: the over-limit repeat waits that long. */
    private static final long SERIES_EXTRA_MS = 1000;
    /** The Waze-only camera of the last series and when: its stand-in is rebuilt after a gap. */
    private static int[] remindedStandIn;
    private static long remindedStandInAt;

    /**
     * What to play for the shown camera on this fix: a beep when it comes up, the repeat while over its
     * limit close to it, and with "always" one series when the car gets that close, whatever its speed.
     * Pure.
     */
    static int beepFor(boolean fresh, boolean over, boolean repeatDue, int distance,
                       boolean always, boolean reminded) {
        boolean near = distance <= OVERSPEED_M;
        // already over the limit on the way in: the repeat below is the warning
        if (always && near && !reminded && (fresh || !over)) return SOUND_SERIES;
        if (fresh) return SOUND_BEEP;
        return over && near && repeatDue ? SOUND_BEEP : SOUND_NONE;
    }

    /** The time the over-limit repeat counts from, after {@code sound} started at {@code now}. Pure. */
    static long repeatFrom(int sound, long now) {
        return sound == SOUND_SERIES ? now + SERIES_EXTRA_MS : now;
    }

    /** True when {@code cam} is the Waze-only camera of {@code earlier}, rebuilt a little further. Pure. */
    static boolean sameStandIn(int[] earlier, int[] cam, long ageMs) {
        return isWazeOnly(earlier) && isWazeOnly(cam) && ageMs < 60_000L
                && approxMeters(earlier[0] / 1e6, earlier[1] / 1e6, cam[0] / 1e6, cam[1] / 1e6,
                        Math.cos(Math.toRadians(cam[0] / 1e6))) < 150;
    }

    /** True when {@code sound} was the warning close to the camera: no series after it. Pure. */
    static boolean reminds(int sound, boolean fresh) {
        return sound == SOUND_SERIES || (sound == SOUND_BEEP && !fresh);
    }

    private static LocationListener listener;
    /** The car session is there (from its creation: {@link CarCard#active} comes a moment later). */
    private static boolean carUp;
    /** Alerts go on by sound alone: a navigation is in progress and no Waze screen, phone or car, is up. */
    private static boolean background;
    private static boolean backgroundLogged;

    /**
     * GPS fixes while the cameras are on and a Waze screen is up, or a navigation goes on without one
     * ({@link NavWatch}). In free driving off screen there is no card, and Waze itself stops its GPS
     * about a minute after going to the background. Main thread.
     */
    static void refreshListening() {
        synchronized (LOCK) {
            if (!started) return;
        }
        Context context = Contexts.app();
        if (context == null) return;
        boolean screen = resumed != null && !ownScreen(resumed);
        boolean on = enabled(context) && NavWatch.keepListening(screen, carUp, NavWatch.navigating());
        background = on && !screen && !carUp;
        if (backgroundLogged && !background) {
            backgroundLogged = false;
            DebugLog.log(TAG, "background: over, " + (on ? "Waze is back" : "location off"));
        }
        if (on) {
            listen(context);
        } else {
            hide();
            unlisten();
        }
    }

    @SuppressLint("MissingPermission")
    private static void listen(Context context) {
        if (listener != null) return;
        LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return;
        // One provider only: registering on gps AND fused makes the two streams interleave and
        // `last` flip between them (caught on device: cards computed at the wrong position while
        // a mock ran on the gps test provider). Prefer the real/mock gps provider; fall back to
        // fused only when gps is absent.
        String p = null;
        java.util.List<String> all = lm.getAllProviders();
        for (String cand : new String[]{LocationManager.GPS_PROVIDER, "fused"}) {
            if (all != null && all.contains(cand)) {
                p = cand;
                break;
            }
        }
        if (p == null) {
            Log.w(TAG, "radars: no location provider");
            return;
        }
        LocationListener l = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                onFix(location);
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }

            @Override
            public void onProviderEnabled(String provider) {
            }

            @Override
            public void onProviderDisabled(String provider) {
            }
        };
        try {
            lm.requestLocationUpdates(p, 1000, 0, l, Looper.getMainLooper());
            listener = l;
        } catch (Throwable t) {
            Log.w(TAG, "radars: no " + p + " updates: " + t);
            listener = null;
        }
    }

    private static void unlisten() {
        if (listener == null) {
            last = null;
            return; // stopping twice is harmless
        }
        Context context = Contexts.app();
        try {
            if (context != null) {
                ((LocationManager) context.getSystemService(Context.LOCATION_SERVICE)).removeUpdates(listener);
            }
        } catch (Throwable t) {
            Log.w(TAG, "radars: " + t);
        }
        listener = null;
        last = null;
        lastBearing = Float.NaN;
        rawBest = null;
        rawStreak = 0;
        shownCam = null;
        clearWazeOnly();
        java.util.Arrays.fill(TRAIL, null);
    }

    /** The card comes up this far from the camera, whatever its type or limit. */
    private static final int WARN_M = 1000;
    /** Maximum configurable alert distance (matches DriveConfig.clampWarn). */
    static final int MAX_WARN_M = 2000;

    // --- stability layer (field report 2026-12-06: cards flickered on real GPS) ---
    /** Fixes worse than this never drive a card decision; the current card freezes instead. */
    private static final float MAX_ACC_M = 60f;
    /** Fixes older than this are echoes, not news — freeze rather than act on them. */
    private static final long MAX_FIX_AGE_MS = 10_000L;
    /** Shown radar survives until clearly left behind: entry WARN_M, exit this band. */
    private static final int WARN_EXIT_M = 1300;
    /**
     * The alert distance in use: the driver's choice (fixed, or by speed: motorway, road, town), kept
     * while a card is up so a slowing car does not drop the camera it is warned about.
     */
    private static int warnNow = WARN_M;
    /** Consecutive silent fixes before a card is cleared (urban GPS bounce debounce). */
    private static final int MISS_STRIKES = 4;
    private static int missStrikes;

    private static long countryCheckAt;

    // --- route mode: Waze guides along a known polyline ---
    /** A camera this close to the route (metres) is on the driver's road. */
    private static final double ROUTE_LATERAL_M = 35;
    /** A camera this far behind the car (metres) still counts as the one being passed. */
    private static final double ROUTE_PASS_M = 60;
    private static boolean lastRouteMode;
    private static boolean modeKnown;

    // --- free mode: no route, so a new camera needs evidence over several fixes ---
    /** Consecutive off-route fixes before a stale route is dropped. */
    private static final int OFF_ROUTE_FIXES = 60;
    private static final int FREE_STREAK = 2;
    private static int[] rawBest;
    private static int rawStreak;
    private static int rawDist;
    private static final android.location.Location[] TRAIL = new android.location.Location[12];

    /** Marker stored in slot 15 of synthetic Waze-only stand-in records (survives TTL clear). */
    static final int WAZE_ONLY_TAG = 0x575A4F4E;
    private static final Object WAZE_ONLY_LOCK = new Object();
    /** A camera Waze announces that Radarbot does not know: meters left when announced. */
    private static int wazeOnlyDist = -1;
    private static long wazeOnlyAt;
    private static int wazeOnlyStreak;
    /** The stand-in record for it, kept while it is announced so it stays one camera. */
    private static int[] wazeOnlyCam;

    private static void clearWazeOnly() {
        synchronized (WAZE_ONLY_LOCK) {
            wazeOnlyDist = -1;
            wazeOnlyAt = 0L;
            wazeOnlyStreak = 0;
            wazeOnlyCam = null;
        }
    }

    /** Hook from Waze's alert arbiter: a speed CAMERA alert {@code meters} ahead with no Radarbot match. */
    static void onWazeOnlyCamera(int meters) {
        if (meters <= 0 || meters > MAX_WARN_M) return;
        long now = android.os.SystemClock.elapsedRealtime();
        synchronized (WAZE_ONLY_LOCK) {
            if (wazeOnlyAt > 0 && now - wazeOnlyAt <= 4000L && meters <= wazeOnlyDist + 30) {
                wazeOnlyStreak++;
            } else {
                // New or jumped alert: require two consecutive confirming reports before showing a card.
                wazeOnlyCam = null;
                wazeOnlyStreak = 1;
            }
            wazeOnlyDist = meters;
            wazeOnlyAt = now;
        }
    }

    /** True for the stand-in record of a Waze-only camera (never learned, never drawn). Pure. */
    static boolean isWazeOnly(int[] cam) {
        return cam != null && cam.length >= 16 && cam[15] == WAZE_ONLY_TAG;
    }

    private static int wazeOnlyLeft(float speedMs) {
        synchronized (WAZE_ONLY_LOCK) {
            if (wazeOnlyDist < 0) return Integer.MAX_VALUE;
            long age = Math.max(0L, android.os.SystemClock.elapsedRealtime() - wazeOnlyAt);
            return Math.max(0, Math.round(wazeOnlyDist - speedMs * age / 1000f));
        }
    }

    private static int[] wazeOnlyAhead(double lat, double lon, float bearing, float speedMs,
                                       int warnM, int exitM, boolean moving, boolean alreadyShown) {
        long now = android.os.SystemClock.elapsedRealtime();
        synchronized (WAZE_ONLY_LOCK) {
            if (wazeOnlyDist <= 0 || now - wazeOnlyAt > 4000L || wazeOnlyStreak < 2) {
                wazeOnlyCam = null;
                return null;
            }
            long age = Math.max(0L, now - wazeOnlyAt);
            int left = Math.max(0, Math.round(wazeOnlyDist - speedMs * age / 1000f));
            if (alreadyShown) {
                if (left > exitM) return null;
            } else {
                if (!moving || Float.isNaN(bearing) || left > warnM) return null;
            }
            if (wazeOnlyCam == null) {
                int d = left;
                double b = Math.toRadians(Float.isNaN(bearing) ? 0 : bearing);
                int[] cam = new int[16];
                cam[0] = (int) Math.round((lat + d * Math.cos(b) / 111_320d) * 1e6);
                cam[1] = (int) Math.round((lon + d * Math.sin(b) / (111_320d * Math.cos(Math.toRadians(lat)))) * 1e6);
                cam[3] = 0; // "F": a fixed speed camera
                cam[15] = WAZE_ONLY_TAG;
                wazeOnlyCam = cam;
            }
            if (wazeOnlyCam[2] == 0) {
                int limit = 0;
                try {
                    limit = io.github.forsigh.waze.extension.audioapps.drive.Speedo.limitKmh();
                } catch (Throwable ignored) {
                }
                if (limit > 0) wazeOnlyCam[2] = limit;
            }
            return wazeOnlyCam;
        }
    }

    private static void onFix(Location fix) {
        Location prev = last;
        if (prev != null && isStaleFix(prev.getTime(), "forsigh-estimate".equals(prev.getProvider()),
                fix.getTime(), "forsigh-estimate".equals(fix.getProvider()))) {
            return; // two providers: keep the newest (a real fix always overrides a tunnel estimate)
        }
        last = fix;
        Context context = Contexts.app();
        if (context == null || !enabled(context)) return;
        if (background && !backgroundLogged) { // said with the first fix: Waze's own screens follow each other faster
            backgroundLogged = true;
            DebugLog.log(TAG, "background: camera alerts go on, navigation in progress");
        }
        // country watch: at most every 30 s, whichever way the driver moves
        long now = System.currentTimeMillis();
        // Stability gate: garbage or stale GPS freezes the current decision instead of
        // flickering cards in and out (accuracy bounce near thresholds was the flicker).
        if (fix.hasAccuracy() && fix.getAccuracy() > MAX_ACC_M) return;
        // age on the boot clock (immune to hand-set wall clocks), with a wall-clock fallback for
        // mock/external GNSS providers that populate elapsedRealtimeNanos from uptimeMillis().
        long wallAgeMs = Math.abs(now - fix.getTime());
        long ageMs = fix.getElapsedRealtimeNanos() > 0
                ? (android.os.SystemClock.elapsedRealtimeNanos() - fix.getElapsedRealtimeNanos()) / 1_000_000
                : wallAgeMs;
        if (ageMs > MAX_FIX_AGE_MS && wallAgeMs > MAX_FIX_AGE_MS) return;
        if (now - countryCheckAt > 30000) {
            countryCheckAt = now;
            try {
                ensureCountryLoaded(context, fix.getLatitude(), fix.getLongitude());
            } catch (Throwable ignored) {
            }
        }
        RouteTracker.Route rt = RouteTracker.current();
        boolean moving = false;
        float bearing;
        if (fix.hasBearing() && fix.getSpeed() > 2) {
            bearing = fix.getBearing();
            moving = true;
        } else if (prev != null && prev.distanceTo(fix) > 5) {
            bearing = prev.bearingTo(fix);
            moving = true;
        } else if (!Float.isNaN(lastBearing)) {
            // Stopped at a red light or in traffic: keep the last heading so the card shows 0 km/h
            // and Android Auto's 30 s alert timer stays refreshed.
            bearing = lastBearing;
        } else if (rt != null && rt.size() >= 2) {
            bearing = Float.NaN;
        } else {
            return;
        }
        if (!Float.isNaN(bearing)) {
            lastBearing = bearing;
        }
        float speed = speedOf(fix, prev);
        NavWatch.onSpeed(speed);
        if (active == null) {
            try {
                warnNow = DriveConfig.radarWarnM(Math.round(speed * 3.6f));
            } catch (Throwable t) {
                warnNow = WARN_M;
            }
        }
        final int warnM = warnNow;
        final int exitM = warnM + (WARN_EXIT_M - WARN_M);
        int[] best = null;
        int bestDist = Integer.MAX_VALUE;
        int[][] list;
        HashMap<Long, List<Integer>> g;
        synchronized (LOCK) {
            list = cams;
            g = grid;
        }
        double lat = fix.getLatitude(), lon = fix.getLongitude();
        float[] out = new float[2];
        boolean routeMode = false;
        boolean activePassedOnRoute = false;
        if (rt != null && rt.size() >= 2) {
            double acc = fix.hasAccuracy() ? fix.getAccuracy() : 10;
            RouteTracker.Fit me = RouteTracker.locate(rt, lat, lon, bearing,
                    Math.max(35, Math.min(60, acc * 2.5)));
            if (me != null) {
                routeMode = true;
                if (Float.isNaN(bearing)) {
                    bearing = (float) me.bearing;
                    lastBearing = bearing;
                }
                double lateralMax = ROUTE_LATERAL_M + Math.min(acc, 20) * 0.5;
                double maxStraight = exitM + 100.0;
                double cosLat = Math.cos(Math.toRadians(lat));
                int reachLon = lonCellReach(lat, maxStraight);
                // Scan the surrounding cells directly instead of capping at 48 nearest cameras: dense cities
                // easily hold >48 cameras within 1.4 km across parallel streets and opposite lanes.
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -reachLon; dx <= reachLon; dx++) {
                        List<Integer> idx = g.get(cell(lat + dy * 0.05, lon + dx * 0.05));
                        if (idx == null) continue;
                        for (int i : idx) {
                            int[] c = list[i];
                            if (!forCars(c)) continue;
                            double cLat = c[0] / 1e6, cLon = c[1] / 1e6;
                            if (approxMeters(lat, lon, cLat, cLon, cosLat) > maxStraight) continue;
                            boolean isActive = sameCam(c, active);
                            int camHead = c.length >= 6 ? c[5] : -1;
                            double back = isActive ? ROUTE_PASS_M + 40.0 : 15.0;
                            RouteTracker.Fit f = RouteTracker.ahead(rt, me.segment, cLat, cLon,
                                    back, exitM, camHead);
                            if (f == null || f.lateral > lateralMax) continue;
                            double ds = f.along - me.along;
                            if (isActive && ds < -ROUTE_PASS_M && activeBest <= 80) {
                                activePassedOnRoute = true;
                            }
                            if (ds < (isActive ? -ROUTE_PASS_M : 0) || ds > (isActive ? exitM : warnM)) continue;
                            if (!headingOk(c, f.bearing)) continue;
                            int d = (int) Math.max(0, ds);
                            if (d < bestDist) {
                                best = c;
                                bestDist = d;
                            }
                        }
                    }
                }
                if (best == null && active != null && !activePassedOnRoute && activeBest <= 80) {
                    // Active camera already passed far enough behind the ahead() window: check if it sits
                    // behind our current position on the route so we can dismiss cleanly.
                    int camHead = active.length >= 6 ? active[5] : -1;
                    RouteTracker.Fit f = RouteTracker.ahead(rt, me.segment, active[0] / 1e6, active[1] / 1e6,
                            ROUTE_PASS_M + 250.0, 0, camHead);
                    if (f != null && f.lateral <= lateralMax && f.along - me.along < -ROUTE_PASS_M) {
                        activePassedOnRoute = true;
                    }
                }
            }
        }
        // Waze's "cleared" callbacks fire on every reroute, so they cannot tell a finished trip: a car that
        // keeps moving off the route for a minute has left it (cancelled, detoured), the route is dropped.
        // Stationary fixes (a rest stop or fuel station mid-trip) do not count against the route.
        if (rt != null && !routeMode) {
            if (moving && ++rt.offFixes >= OFF_ROUTE_FIXES) {
                DebugLog.log(TAG, "route: left for " + OFF_ROUTE_FIXES + " fixes, dropped");
                RouteTracker.clear();
            }
        } else if (rt != null) {
            rt.offFixes = 0;
        }
        if (modeKnown && routeMode != lastRouteMode) {
            DebugLog.log(TAG, "mode: " + (routeMode ? "route (following Waze's route)" : "free driving"));
        } else if (!modeKnown) {
            DebugLog.log(TAG, "mode: " + (routeMode ? "route" : "free driving"));
        }
        modeKnown = true;
        lastRouteMode = routeMode;
        if (moving) {
            pushTrail(fix);
        }
        if (!routeMode && Float.isNaN(bearing)) return;
        boolean bestByFov = false;
        int freeReachLon = lonCellReach(lat, warnM);
        for (int dy = -1; !routeMode && dy <= 1; dy++) {
            for (int dx = -freeReachLon; dx <= freeReachLon; dx++) {
                List<Integer> idx = g.get(cell(lat + dy * 0.05, lon + dx * 0.05));
                if (idx == null) continue;
                for (int i : idx) {
                    int[] c = list[i];
                    if (!forCars(c)) continue;
                    Location.distanceBetween(lat, lon, c[0] / 1e6, c[1] / 1e6, out);
                    double d = out[0];
                    if (d > warnM || d >= bestDist) continue;
                    double off = Math.abs(((out[1] - bearing) % 360 + 540) % 360 - 180);
                    // ahead and on this road: straight/gentle-bend corridor OR Radarbot's precomputed
                    // curved-road FOV cone (which tracks urban bends and ramps up to d1/d2 without
                    // pulling in parallel city streets or opposite lanes).
                    double lateral = Math.max(LATERAL_M, Math.min(60.0, d * 0.06));
                    boolean straightOk = headingOk(c, bearing)
                            && off <= CONE_DEG && d * Math.sin(Math.toRadians(off)) <= lateral;
                    boolean fovOk = !straightOk && fovMatches(c, lat, lon, bearing, out[1], warnM);
                    if (!straightOk && !fovOk) continue;
                    best = c;
                    bestDist = (int) d;
                    bestByFov = fovOk;
                }
            }
        }
        // Hysteresis: the shown camera survives GPS jitter until it is clearly passed
        // (well behind, > 110° off) or clearly left behind (beyond the exit band or >100 m past
        // closest approach) — not on a single bad fix. The old +30 m margin made cards blink city-wide.
        if (!routeMode && best != null && !sameCam(best, active)) {
            if (!moving) {
                // Stationary GPS drift must not raise a brand-new alert in free driving.
                best = null;
                bestDist = Integer.MAX_VALUE;
            } else {
                // A new camera needs two fixes in a row, closer each time, with a consistent heading:
                // on curved roads matched by Radarbot's precomputed FOV cone, allow gentle curve yaw;
                // at urban close range (<= 400 m), settle faster after a city turn (25 m instead of 60 m).
                boolean same = sameCam(rawBest, best);
                if (same && bestDist <= rawDist + 5) {
                    rawStreak++;
                } else {
                    rawStreak = 1;
                }
                rawBest = best;
                rawDist = bestDist;
                boolean steady = bestByFov
                        ? steadyHeading(bearing, 30, 40)
                        : (bestDist <= 400 ? steadyHeading(bearing, 25, 25) : steadyHeading(bearing, 60, 25));
                if (rawStreak < FREE_STREAK || !steady) {
                    best = null;
                    bestDist = Integer.MAX_VALUE;
                }
            }
        } else if (!routeMode && best == null) {
            rawBest = null;
            rawStreak = 0;
        }
        // Only when no other camera is confirmed: a stale card (a road just left, e.g. a motorway exit)
        // must never hide the next camera, which has already passed the streak and heading checks.
        if (!routeMode && active != null && !isWazeOnly(active) && best == null) {
            Location.distanceBetween(lat, lon, active[0] / 1e6, active[1] / 1e6, out);
            double off = Math.abs(((out[1] - bearing) % 360 + 540) % 360 - 180);
            if (off <= 110 && out[0] <= exitM && out[0] <= activeBest + 100) {
                best = active;
                bestDist = (int) out[0];
            }
        }
        if (best == null) {
            int[] wz = wazeOnlyAhead(lat, lon, bearing, speed, warnM, exitM, moving, isWazeOnly(active));
            if (wz != null) {
                best = wz;
                bestDist = wazeOnlyLeft(speed);
            }
        }
        if (best == null) {
            // Debounce: four consecutive silent fixes before clearing the card, so a single bounced
            // fix never rips an alert off the screen. Once clearly passed along Waze's route (>60 m
            // behind), or once a Waze-only stand-in expires, dismiss promptly after 1 confirmation fix.
            int strikesNeeded = (activePassedOnRoute || isWazeOnly(active)) ? 1 : MISS_STRIKES;
            if (missStrikes++ >= strikesNeeded) {
                missStrikes = 0;
                if (active != null) {
                    WazeCameras.passed(active, activeBest);
                    DebugLog.log(TAG, "alert ended: closest " + activeBest + " m"
                            + (activeBest <= 80 ? " (passed)" : " (left behind)"));
                    if (activeBest <= 80 && !isWazeOnly(active)) {
                        try {
                            io.github.forsigh.waze.extension.audioapps.drive.Stats.onCamera();
                        } catch (Throwable ignored) {
                        }
                    }
                }
                hide();
                announced = null; // passed or left behind: the next time it comes up is news again
            }
            return;
        }
        missStrikes = 0;
        // By position, against the last camera announced: a data refresh rebuilds every record, and
        // Waze's screen pausing for a moment (notification shade, a call) clears the card; neither
        // makes the same camera news again.
        long nowMs = android.os.SystemClock.elapsedRealtime();
        boolean fresh = !sameCam(announced, best) || nowMs - announcedAt > ANNOUNCED_MS;
        // here, not in show(): a card that cannot be drawn yet returns early
        if (fresh) reminded = sameStandIn(remindedStandIn, best, nowMs - remindedStandInAt);
        announced = best;
        announcedAt = nowMs; // counted from the last fix that saw it: a long jam stays one camera
        // by position: a country loaded meanwhile rebuilds the records, the camera stays the same
        boolean other = !sameCam(active, best);
        if (other && active != null) WazeCameras.passed(active, activeBest);
        activeBest = other ? bestDist : Math.min(activeBest, bestDist);
        active = best;
        show(best, bestDist, speed, warnM, fresh);
    }

    /**
     * A position estimated by the driving assistant while the GPS is lost (tunnels): the card keeps
     * counting down. A real fix, newer, takes over as soon as it comes.
     */
    static void onSynthetic(final Location fix) {
        main().post(new Runnable() {
            @Override
            public void run() {
                if (listener != null) onFix(fix);
            }
        });
    }

    /**
     * Speed in m/s: trusts the receiver's Doppler speed whenever the fix carries it, including
     * 0 m/s at a stop. Position jumps while stationary are GPS jitter, not speed. Only derives
     * speed from consecutive fixes when the fix has no speed at all (basic NMEA bridges or
     * emulators that omit velocity).
     */
    private static float speedOf(Location fix, Location prev) {
        if (fix.hasSpeed()) {
            float reported = fix.getSpeed();
            return reported > 0f ? reported : 0f;
        }
        if (prev != null) {
            long dtMs = fix.getElapsedRealtimeNanos() > 0 && prev.getElapsedRealtimeNanos() > 0
                    ? (fix.getElapsedRealtimeNanos() - prev.getElapsedRealtimeNanos()) / 1_000_000L
                    : fix.getTime() - prev.getTime();
            if (dtMs >= 800 && dtMs <= 5000) {
                float dist = prev.distanceTo(fix);
                if (dist >= 3f && dist <= 180f) {
                    return Math.min(70f, dist * 1000f / dtMs);
                }
            }
        }
        return 0f;
    }

    private static void pushTrail(Location fix) {
        System.arraycopy(TRAIL, 0, TRAIL, 1, TRAIL.length - 1);
        TRAIL[0] = fix;
    }

    /** Clamps a server-precomputed FOV cone range to the maximum configurable alert distance. Pure. */
    public static int clampFovDist(double distM) {
        return (int) Math.round(Math.max(0.0, Math.min(MAX_WARN_M, distM)));
    }

    /**
     * Resolves a section start camera's compass heading toward its end camera: for bidirectional
     * cameras ({@code rawHeading >= 360}), picks whichever of the two headings aligns with start->end.
     */
    public static int sectionHeading(int startLatE6, int startLonE6, int endLatE6, int endLonE6, int rawHeading) {
        if (rawHeading < 0) return -1;
        if (rawHeading < 360) return rawHeading;
        int h1 = rawHeading - 360;
        int h2 = (h1 + 180) % 360;
        double midLat = (startLatE6 + endLatE6) * 0.5e-6;
        double dx = (endLonE6 - startLonE6) * Math.cos(Math.toRadians(midLat));
        double dy = endLatE6 - startLatE6;
        if (dx == 0 && dy == 0) return h1;
        double bearing = (Math.toDegrees(Math.atan2(dx, dy)) + 360.0) % 360.0;
        return angleBetween(h1, bearing) <= angleBetween(h2, bearing) ? h1 : h2;
    }

    /** How much older than a tunnel estimate a real fix may be and still take over (the estimate's clock runs ahead). */
    private static final long ESTIMATE_LEAD_MS = 10_000;

    /**
     * True when {@code fix} should be dropped as older than {@code prev}. A real fix overrides a
     * synthetic tunnel fix even a little older, but not one clearly older (a late, stale delivery).
     */
    public static boolean isStaleFix(long prevTime, boolean prevSynthetic, long fixTime, boolean fixSynthetic) {
        if (prevSynthetic && !fixSynthetic) return fixTime < prevTime - ESTIMATE_LEAD_MS;
        return fixTime <= prevTime;
    }

    /**
     * Exact Radarbot precomputed FOV vision cone test ({@code kz6.seePoint} + {@code tl4.seePoint})
     * combined with user forward FOV ({@code ±60°}) and approach-direction verification so curved
     * city roads alert early while opposite carriageways and cross-streets remain silent.
     */
    static boolean fovMatches(int[] cam, double carLat, double carLon, double carBearing, double bearingToCam) {
        return fovMatches(cam, carLat, carLon, carBearing, bearingToCam, WARN_M);
    }

    static boolean fovMatches(int[] cam, double carLat, double carLon, double carBearing, double bearingToCam, int maxDistM) {
        if (cam == null || cam.length < 13 || cam[5] < 0) return false;
        if (angleBetween(bearingToCam, carBearing) > USER_FOV_HALF_DEG) return false;
        double camLat = cam[0] / 1e6;
        double camLon = cam[1] / 1e6;
        double widthM = cam[6] > 0 ? cam[6] : 30.0;
        boolean bidirectional = cam[5] >= 360;
        int camCompass = bidirectional ? cam[5] - 360 : cam[5];
        int cap = Math.max(200, Math.min(MAX_WARN_M, maxDistM));
        if (cam[7] >= 0 && cam[8] > 0 && cam[9] > 0) {
            double ang1 = cam[7] / 10.0;
            double fov1 = cam[8] / 10.0;
            double dist1 = Math.min(cap, cam[9]);
            if (coneApproachOk(carBearing, ang1, camCompass)
                    && coneSees(camLat, camLon, widthM, ang1, fov1, dist1, carLat, carLon)) {
                return true;
            }
        }
        if (bidirectional && cam[10] >= 0 && cam[11] > 0 && cam[12] > 0) {
            double ang2 = cam[10] / 10.0;
            double fov2 = cam[11] / 10.0;
            double dist2 = Math.min(cap, cam[12]);
            int oppCompass = (camCompass + 180) % 360;
            if (coneApproachOk(carBearing, ang2, oppCompass)
                    && coneSees(camLat, camLon, widthM, ang2, fov2, dist2, carLat, carLon)) {
                return true;
            }
        }
        return false;
    }

    /** True when the car is moving generally along the cone toward the camera (never opposite lane). */
    private static boolean coneApproachOk(double carBearing, double coneTrigDeg, int expectedCompass) {
        double approachTrig = (coneTrigDeg + 180.0) % 360.0;
        double approachCompass = ((90.0 - approachTrig) % 360.0 + 360.0) % 360.0;
        if (angleBetween(carBearing, approachCompass) > 75.0) return false;
        return angleBetween(carBearing, expectedCompass) <= 85.0;
    }

    /** Exact geometry of Radarbot's {@code kz6.seePoint}: apex shifted behind the camera by width/(2*tan(fov/2)). */
    static boolean coneSees(double camLat, double camLon, double widthM,
                            double fovAngTrigDeg, double fovOpeningDeg, double maxDistM,
                            double carLat, double carLon) {
        if (fovOpeningDeg <= 0.1 || fovOpeningDeg > 120.0 || maxDistM <= 0) return false;
        double halfFov = Math.toRadians(fovOpeningDeg) * 0.5;
        double w = Math.max(10.0, Math.min(widthM > 0 ? widthM : 30.0, 200.0));
        double offset = (w * 0.5) / Math.tan(halfFov);
        double angRad = Math.toRadians(fovAngTrigDeg);
        double vx = Math.cos(angRad);
        double vy = Math.sin(angRad);
        double cosCamLat = Math.cos(Math.toRadians(camLat));
        if (cosCamLat < 1e-4) return false;
        double apexLon = camLon - (offset * vx / cosCamLat) * DEG_PER_M;
        double apexLat = camLat - (offset * vy) * DEG_PER_M;
        float[] tmp = new float[1];
        Location.distanceBetween(apexLat, apexLon, carLat, carLon, tmp);
        double dApex = tmp[0];
        if (dApex < offset || dApex > offset + maxDistM) return false;
        double dx = (carLon - apexLon) * Math.cos(Math.toRadians(apexLat));
        double dy = carLat - apexLat;
        double norm = Math.hypot(dx, dy);
        if (norm < 1e-12) return true;
        double cosAng = (vx * dx + vy * dy) / norm;
        if (cosAng > 1.0) cosAng = 1.0;
        else if (cosAng < -1.0) cosAng = -1.0;
        return Math.acos(cosAng) <= halfFov;
    }

    /**
     * True when the car has held its heading over the last {@code minDistM} metres within
     * {@code maxYawDeg}. Too little trail counts as steady, so a drive's first seconds are not blocked.
     */
    private static boolean steadyHeading(float bearing, float minDistM, double maxYawDeg) {
        Location now = TRAIL[0];
        if (now == null) return true;
        for (int i = 1; i < TRAIL.length; i++) {
            Location old = TRAIL[i];
            if (old == null) break;
            if (old.distanceTo(now) >= minDistM) {
                return angleBetween(old.bearingTo(now), bearing) <= maxYawDeg;
            }
        }
        return true;
    }

    // endregion

    // region card

    private static volatile Activity resumed;
    /** What the card shows now, to refill a card rebuilt between two fixes. */
    private static int[] shownCam;
    private static int shownDist, shownKmh, shownWarn;
    private static Card card;

    private static final Application.ActivityLifecycleCallbacks LIFECYCLE = new Application.ActivityLifecycleCallbacks() {
        @Override
        public void onActivityResumed(Activity activity) {
            resumed = activity;
            refreshListening();
            // back from the background with a camera ahead: its card at once, not at the next fix
            if (card == null && shownCam != null && shownCam == active && !CarCard.active()) {
                try {
                    ensureCard();
                } catch (Throwable t) {
                    Log.w(TAG, "radars: no card on return", t);
                }
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
            // Picture-in-Picture pauses the screen but the map is still in sight: alerts go on.
            if (activity.isInPictureInPictureMode()) return;
            leave(activity);
        }

        @Override
        public void onActivityStopped(Activity a) {
            leave(a); // the PiP window was closed (or the screen left without a pause seen)
        }

        private void leave(Activity activity) {
            if (resumed == activity) {
                removeCard(); // the car screen, or the sound in the background, goes on with the camera
                resumed = null;
                refreshListening();
            }
        }

        @Override
        public void onActivityCreated(Activity a, Bundle b) {
        }

        @Override
        public void onActivityStarted(Activity a) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity a, Bundle b) {
        }

        @Override
        public void onActivityDestroyed(Activity a) {
        }
    };

    /**
     * Our own screens (the panel, its pickers, the alert-distances sheet): no card over them, and no
     * location while one is in front, but for a navigation in progress.
     */
    private static boolean ownScreen(Activity activity) {
        return activity.getClass().getName().startsWith("io.github.forsigh.");
    }

    /** Compact card size (dp) in the side column. */
    private static final int COMPACT_W = 176, COMPACT_H = 124;

    /** True for the classic wide card at the top centre (the driver's choice); else the side column. */
    private static boolean classic() {
        try {
            return DriveConfig.num(DriveConfig.RAD_CARD_POS) == 2;
        } catch (Throwable t) {
            return false;
        }
    }

    private static View decorWatched;
    private static View.OnLayoutChangeListener decorLayoutListener;

    /** Repositions the phone radar card on rotation/window resize without waiting for a GPS fix. */
    static void repositionCard() {
        if (card == null) return;
        ensureCard();
    }

    private static void watchDecor(View decor) {
        if (decorWatched == decor) return;
        unwatchDecor();
        decorWatched = decor;
        decorLayoutListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if ((right - left) != (oldRight - oldLeft) || (bottom - top) != (oldBottom - oldTop)) {
                    if (card != null) {
                        v.post(new Runnable() {
                            @Override
                            public void run() {
                                repositionCard();
                            }
                        });
                    }
                }
            }
        };
        decor.addOnLayoutChangeListener(decorLayoutListener);
    }

    private static void unwatchDecor() {
        if (decorWatched != null && decorLayoutListener != null) {
            try {
                decorWatched.removeOnLayoutChangeListener(decorLayoutListener);
            } catch (Throwable ignored) {
            }
        }
        decorWatched = null;
        decorLayoutListener = null;
    }

    /**
     * The overlay card attached to Waze's window, or null when it cannot be shown now. By default a
     * compact card in the side column under Waze's top banner, so the turn card, exit signs and lane
     * guidance stay visible; the classic wide card at the top is a choice in the settings.
     */
    private static Card ensureCard() {
        Activity activity = resumed;
        if (activity == null && !background) {
            activity = resumed = foreground(); // started after Waze's screen was already up
        }
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || ownScreen(activity)) return null;
        // the window's own frame: Waze's content view does not honour a child's size or gravity
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return null;
        FrameLayout root = (FrameLayout) decor;
        float dp = activity.getResources().getDisplayMetrics().density;
        boolean pip = io.github.forsigh.waze.extension.audioapps.settings.PipUi.isInPip();
        boolean compact = pip || !classic();
        int gravity, top, side, w, h;
        if (pip) {
            // Sized as on the full page, then shrunk with it and set under the turn banner.
            gravity = Gravity.TOP | Gravity.LEFT;
            top = 0;
            side = 0;
            w = (int) (COMPACT_W * dp);
            h = (int) (COMPACT_H * dp);
        } else if (compact) {
            int[] slot = Hud.slot(activity, COMPACT_W);
            gravity = slot[0];
            top = slot[1];
            side = slot[2];
            w = slot[3];
            h = (int) (COMPACT_H * dp);
        } else {
            android.view.WindowInsets insets = root.getRootWindowInsets();
            int topInset = insets == null ? 0 : insets.getSystemWindowInsetTop();
            gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            top = topInset + (int) ((io.github.forsigh.waze.extension.audioapps.settings.FpsMeter.isVisible()
                    ? 36 : 8) * dp);
            side = 0;
            w = (int) (300 * dp);
            h = (int) (196 * dp);
        }
        if (card == null || card.getParent() != root || card.compact != compact) {
            // Only the old view goes: hide() would also forget the camera being shown (a second beep
            // on the next fix) and take the card off the car screen it was just put on.
            removeCard();
            card = new Card(activity, compact);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(w, h, gravity);
            lp.topMargin = top;
            lp.leftMargin = side;
            lp.rightMargin = side;
            root.addView(card, lp);
            watchDecor(root);
            // rebuilt (PiP in or out, card style changed): keep showing the camera, no blank card
            if (shownCam != null && shownCam == active) card.update(shownCam, shownDist, shownKmh, shownWarn);
        } else if (card.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) card.getLayoutParams();
            if (lp.topMargin != top || lp.gravity != gravity || lp.leftMargin != side
                    || lp.rightMargin != side || lp.width != w || lp.height != h) {
                lp.topMargin = top;
                lp.gravity = gravity;
                lp.leftMargin = side;
                lp.rightMargin = side;
                lp.width = w;
                lp.height = h;
                card.setLayoutParams(lp);
            }
            watchDecor(root);
        }
        placeForPip(activity, card, pip, dp);
        card.setVisibility(View.VISIBLE);
        return card;
    }

    /** In PiP the card takes the page's scale and sits under the banner; else it is reset. */
    private static void placeForPip(Activity activity, Card c, boolean pip, float dp) {
        float s = pip ? io.github.forsigh.waze.extension.audioapps.settings.PipUi.pageScale() : 1f;
        c.setPivotX(0f);
        c.setPivotY(0f);
        c.setScaleX(s);
        c.setScaleY(s);
        if (!pip) {
            c.setTranslationX(0f);
            c.setTranslationY(0f);
            return;
        }
        int bannerBottom = io.github.forsigh.waze.extension.audioapps.settings.PipUi.bannerBottom(activity);
        c.setTranslationX(8 * dp * s);
        c.setTranslationY(Math.max(bannerBottom, Math.round(12 * dp * s)) + Math.round(6 * dp * s));
    }

    /** Bottom edge (px from the window top) of the phone card, 0 when none is up. */
    static int cardBottom() {
        Card c = card;
        if (c == null || c.getParent() == null || !(c.getLayoutParams() instanceof FrameLayout.LayoutParams)) return 0;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) c.getLayoutParams();
        if (io.github.forsigh.waze.extension.audioapps.settings.PipUi.isInPip()) {
            return Math.round(c.getTranslationY() + lp.height * c.getScaleY());
        }
        return lp.topMargin + lp.height;
    }

    private static void show(int[] cam, int distance, float speedMs, int warn, boolean fresh) {
        boolean car = CarCard.active();
        if (car) CarCard.show(title(cam), distance, Math.round(speedMs * 3.6f), cam[2]);
        // with a car screen up the phone shows Waze's step list: the car shows the card, not the phone
        if (car) removeCard();
        Card c = car ? null : ensureCard();
        if (c != null) c.update(cam, distance, Math.round(speedMs * 3.6f), warn);
        shownCam = cam;
        shownDist = distance;
        shownKmh = Math.round(speedMs * 3.6f);
        shownWarn = warn;
        if (c == null && !car && !background) return;
        if (fresh) {
            // Verbose on purpose: invisible to normal logcat reads, kept for field diagnostics.
            Log.v(TAG, "card: type=" + cam[3] + " (" + title(cam) + ") dist=" + distance
                    + "m limit=" + cam[2] + " speedKmh=" + Math.round(speedMs * 3.6f));
            DebugLog.log(TAG, "alert: " + title(cam) + " type=" + cam[3] + " in " + distance + " m, limit="
                    + cam[2] + ", " + Math.round(speedMs * 3.6f) + " km/h, "
                    + (lastRouteMode ? "on the route" : "free driving"));
        }
        // Still over the camera's limit close to it: keep beeping until the driver slows down or the
        // camera is passed. Not for a section, which checks the average.
        boolean over = cam[2] > 0 && !"SC".equals(typeOf(cam)) && Math.round(speedMs * 3.6f) > cam[2];
        long now = android.os.SystemClock.elapsedRealtime();
        boolean always = false;
        try {
            always = DriveConfig.on(DriveConfig.CAM_ALWAYS);
        } catch (Throwable ignored) {
        }
        int sound = beepFor(fresh, over, now - overspeedBeepAt >= OVERSPEED_BEEP_MS, distance, always, reminded);
        if (sound == SOUND_NONE) return;
        if (reminds(sound, fresh)) reminded = true;
        if (sound == SOUND_SERIES && isWazeOnly(cam)) {
            remindedStandIn = cam;
            remindedStandInAt = now;
        }
        overspeedBeepAt = repeatFrom(sound, now);
        if (!fresh || sound == SOUND_SERIES) {
            Log.v(TAG, (sound == SOUND_SERIES ? "reminder" : "overspeed") + ": dist=" + distance
                    + "m limit=" + cam[2] + " speedKmh=" + Math.round(speedMs * 3.6f));
        }
        beep(sound == SOUND_SERIES ? 3 : 1);
    }

    /** Thread-safe check for whether Waze has a foreground phone activity (avoids off-thread ActivityThread reflection). */
    static boolean hasForeground() {
        Activity a = resumed;
        if (a != null && !a.isFinishing() && !a.isDestroyed()) return true;
        try {
            return io.github.forsigh.waze.extension.audioapps.drive.Drive.hasScreen();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** The activity on screen, from the process's activity records (resumed and not paused). */
    static Activity foreground() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object thread = at.getMethod("currentActivityThread").invoke(null);
            java.lang.reflect.Field f = at.getDeclaredField("mActivities");
            f.setAccessible(true);
            for (Object record : ((java.util.Map<?, ?>) f.get(thread)).values()) {
                java.lang.reflect.Field paused = record.getClass().getDeclaredField("paused");
                paused.setAccessible(true);
                if (paused.getBoolean(record)) continue;
                java.lang.reflect.Field act = record.getClass().getDeclaredField("activity");
                act.setAccessible(true);
                return (Activity) act.get(record);
            }
        } catch (Throwable t) {
            Log.w(TAG, "radars: no foreground activity: " + t);
        }
        return null;
    }

    private static void hide() {
        active = null;
        shownCam = null;
        clearWazeOnly();
        missStrikes = 0;
        CarCard.hide();
        removeCard();
    }

    private static void removeCard() {
        unwatchDecor();
        if (card != null && card.getParent() instanceof ViewGroup) {
            ((ViewGroup) card.getParent()).removeView(card);
        }
        card = null;
    }

    private static void beep(int times) {
        try {
            if (!DriveConfig.on(DriveConfig.CAM_BEEP)) return; // the driver turned camera beeps off
        } catch (Throwable ignored) {
        }
        try {
            Sound.tone(Sound.CAMERA, ToneGenerator.TONE_PROP_BEEP2, 320, times);
        } catch (Throwable ignored) {
        }
    }

    static String title(int[] cam) {
        return Texts.cameraTitle(typeOf(cam), cam[2]);
    }

    /** Hand-drawn overlay card: the camera type, speed against limit, reliability, distance left. */
    private static final class Card extends View {
        /**
         * Draws [text] centred (or from x for LEFT) on one line within [maxWidth]: the size shrinks down
         * to 60%, then the end is cut with an ellipsis. Every language fits the card.
         */
        private void drawFit(Canvas c, String text, float x, float y, float maxWidth, float size) {
            p.setTextSize(size);
            float width = p.measureText(text);
            if (width > maxWidth) {
                p.setTextSize(Math.max(size * 0.6f, size * maxWidth / width));
                if (p.measureText(text) > maxWidth) {
                    int end = p.breakText(text, true, maxWidth - p.measureText("…"), null);
                    text = text.substring(0, Math.max(0, end)) + "…";
                }
            }
            c.drawText(text, x, y, p);
        }

        private static final long FLASH_MS = 500L;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final float dp;
        private int[] cam;
        private int distance, speed, warn;
        private boolean flashing;
        private boolean flashWhite;
        private final Runnable flashTick = new Runnable() {
            @Override
            public void run() {
                if (!flashing || !isAttachedToWindow()) return;
                flashWhite = !flashWhite;
                invalidate();
                postDelayed(this, FLASH_MS);
            }
        };
        final boolean compact;

        Card(Context c, boolean compact) {
            super(c);
            this.compact = compact;
            dp = c.getResources().getDisplayMetrics().density;
            setElevation(12 * dp);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (flashing) {
                removeCallbacks(flashTick);
                postDelayed(flashTick, FLASH_MS);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(flashTick);
            super.onDetachedFromWindow();
        }

        /** The side-column card: title, speed against the limit, distance bar. */
        private void drawCompact(Canvas c) {
            float w = getWidth(), h = getHeight();
            int limit = cam[2];
            boolean over = limit > 0 && speed > limit;
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xF00B0B0D);
            r.set(0, 0, w, h);
            c.drawRoundRect(r, 16 * dp, 16 * dp, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth((over ? 3f : 1f) * dp);
            p.setColor(over ? (flashWhite ? Color.WHITE : 0xFFE53935) : 0x55FFFFFF);
            c.drawRoundRect(r, 16 * dp, 16 * dp, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.WHITE);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            drawFit(c, title(cam), w / 2, 22 * dp, w - 20 * dp, 14 * dp);
            float cy = 56 * dp;
            // the car's speed
            float dx = w / 2 - 36 * dp, rad = 22 * dp;
            p.setColor(over ? (flashWhite ? Color.WHITE : 0xFFD32F2F) : 0xFF2A2A2E);
            c.drawCircle(dx, cy, rad, p);
            p.setColor(over && flashWhite ? 0xFFD32F2F : Color.WHITE);
            p.setTextSize(18 * dp);
            c.drawText(speed < 0 ? "—" : String.valueOf(Texts.speed(speed)), dx, cy + 4 * dp, p);
            p.setTypeface(Typeface.DEFAULT);
            drawFit(c, Texts.speedUnit(), dx, cy + 15 * dp, 2 * rad - 8 * dp, 8 * dp);
            // the limit sign
            float sx = w / 2 + 36 * dp, sr = 21 * dp;
            p.setColor(0xFFD32F2F);
            c.drawCircle(sx, cy, sr, p);
            p.setColor(Color.WHITE);
            c.drawCircle(sx, cy, sr - 4.5f * dp, p);
            p.setColor(Color.BLACK);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            int shownLimit = Texts.speed(limit);
            p.setTextSize(shownLimit >= 100 ? 13 * dp : 16 * dp);
            c.drawText(limit > 0 ? String.valueOf(shownLimit) : "!", sx, cy + 5 * dp, p);
            // distance bar
            float bx = 10 * dp, by = h - 34 * dp, bw = w - 20 * dp, bh = 24 * dp;
            r.set(bx, by, bx + bw, by + bh);
            p.setColor(0xFF2A2A2E);
            c.drawRoundRect(r, bh / 2, bh / 2, p);
            float f = warn <= 0 ? 1 : Math.max(0.08f, Math.min(1f, 1f - distance / (float) warn));
            r.set(bx, by, bx + bw * f, by + bh);
            p.setColor(0xFF1E3BFF);
            c.drawRoundRect(r, bh / 2, bh / 2, p);
            p.setColor(Color.WHITE);
            drawFit(c, Texts.distance(distance), w / 2, by + bh / 2 + 5 * dp, bw - 12 * dp, 14 * dp);
        }

        void update(int[] cam, int distance, int speed, int warn) {
            this.cam = cam;
            this.distance = distance;
            this.speed = speed;
            this.warn = warn;
            boolean over = cam != null && cam[2] > 0 && speed > cam[2];
            if (over && !flashing) {
                flashing = true;
                flashWhite = false;
                removeCallbacks(flashTick);
                postDelayed(flashTick, FLASH_MS);
            } else if (!over && flashing) {
                flashing = false;
                flashWhite = false;
                removeCallbacks(flashTick);
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            if (cam == null) {
                return;
            }
            if (compact) {
                drawCompact(c);
                return;
            }
            float w = getWidth(), h = getHeight();
            float inner = w - 28 * dp;
            int limit = cam[2];
            int shownSpeed = speed;
            boolean over = limit > 0 && shownSpeed > limit;
            // panel
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xF00B0B0D);
            r.set(0, 0, w, h);
            c.drawRoundRect(r, 18 * dp, 18 * dp, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth((over ? 3f : 1f) * dp);
            p.setColor(over ? (flashWhite ? Color.WHITE : 0xFFE53935) : 0x55FFFFFF);
            c.drawRoundRect(r, 18 * dp, 18 * dp, p);
            // title + source line
            String titleText = title(cam);
            String sourceText = Texts.sourceRadarbot();
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.WHITE);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            drawFit(c, titleText, w / 2, 30 * dp, inner, 20 * dp);
            p.setTypeface(Typeface.DEFAULT);
            p.setColor(0xFFCCCCCC);
            drawFit(c, sourceText, w / 2, 48 * dp, inner, 12 * dp);
            {
                // capsule behind dial and sign, red when over the limit
                float cy = 92 * dp, rad = 32 * dp;
                r.set(w / 2 - 78 * dp, cy - 30 * dp, w / 2 + 70 * dp, cy + 30 * dp);
                p.setColor(over ? (flashWhite ? Color.WHITE : 0xFFD32F2F) : 0xFF2A2A2E);
                c.drawRoundRect(r, 30 * dp, 30 * dp, p);
                // speed dial: the car's speed
                float dx = w / 2 - 46 * dp;
                p.setColor(0xFF111114);
                c.drawCircle(dx, cy, rad, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(4 * dp);
                p.setColor(0xFF3A3A3E);
                c.drawCircle(dx, cy, rad - 2 * dp, p);
                p.setColor(over ? 0xFFE53935 : 0xFF2E7DFF);
                r.set(dx - rad + 2 * dp, cy - rad + 2 * dp, dx + rad - 2 * dp, cy + rad - 2 * dp);
                float dialFrac = shownSpeed < 0 ? 0f : Math.min(1f, shownSpeed / 150f);
                c.drawArc(r, 135, 270f * dialFrac, false, p);
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.WHITE);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setTextSize(24 * dp);
                c.drawText(shownSpeed < 0 ? "—" : String.valueOf(Texts.speed(shownSpeed)), dx, cy + 6 * dp, p);
                p.setTypeface(Typeface.DEFAULT);
                drawFit(c, Texts.speedUnit(), dx, cy + 18 * dp, 2 * rad - 10 * dp, 9 * dp);
                // limit sign with a camera badge
                float sx = w / 2 + 40 * dp, sr = 24 * dp;
                p.setColor(0xFFD32F2F);
                c.drawCircle(sx, cy, sr, p);
                p.setColor(Color.WHITE);
                c.drawCircle(sx, cy, sr - 5 * dp, p);
                p.setColor(Color.BLACK);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                int shownLimit = Texts.speed(limit);
                p.setTextSize(shownLimit >= 100 ? 15 * dp : 18 * dp);
                c.drawText(limit > 0 ? String.valueOf(shownLimit) : "!", sx, cy + 6 * dp, p);
                p.setColor(0xFFFFB300);
                r.set(sx + 10 * dp, cy - sr - 2 * dp, sx + 26 * dp, cy - sr + 12 * dp);
                c.drawRoundRect(r, 3 * dp, 3 * dp, p);
                p.setColor(Color.BLACK);
                c.drawCircle(sx + 18 * dp, cy - sr + 5 * dp, 3.5f * dp, p);
            }
            {
                // reliability: how precisely the record places the camera (decimals of its position)
                boolean precise = cam[4] == 1;
                p.setTypeface(Typeface.DEFAULT);
                p.setTextSize(13 * dp);
                p.setColor(Color.WHITE);
                p.setTextAlign(Paint.Align.LEFT);
                String rel = Texts.reliability(precise);
                float dotsWidth = 64 * dp;
                float tw = Math.min(p.measureText(rel), inner - dotsWidth);
                float x0 = w / 2 - (tw + dotsWidth) / 2;
                drawFit(c, rel, x0, 146 * dp, tw, 13 * dp);
                int[] dots = {0xFFE53935, 0xFFFF6E40, 0xFFFFB300, 0xFF00E676};
                int lit = precise ? 4 : 2;
                for (int i = 0; i < 4; i++) {
                    p.setColor(i < lit ? dots[i] : 0xFF333333);
                    c.drawCircle(x0 + tw + 12 * dp + i * 15 * dp, 141 * dp, 5.5f * dp, p);
                }
            }
            // bottom bar: fills as the camera nears
            float bx = 14 * dp, by = 158 * dp, bw = w - 28 * dp, bh = 26 * dp;
            r.set(bx, by, bx + bw, by + bh);
            p.setColor(0xFF2A2A2E);
            c.drawRoundRect(r, bh / 2, bh / 2, p);
            float f = warn <= 0 ? 1 : Math.max(0.08f, Math.min(1f, 1f - distance / (float) warn));
            r.set(bx, by, bx + bw * f, by + bh);
            p.setColor(0xFF1E3BFF);
            c.drawRoundRect(r, bh / 2, bh / 2, p);
            p.setColor(Color.WHITE);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            drawFit(c, Texts.distance(distance), w / 2, by + bh / 2 + 5 * dp, bw - 16 * dp, 14 * dp);
        }
    }

    // endregion
}
