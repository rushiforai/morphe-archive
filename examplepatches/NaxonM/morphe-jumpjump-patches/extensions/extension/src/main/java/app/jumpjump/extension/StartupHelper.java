package app.jumpjump.extension;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.io.File;
import java.util.LinkedHashSet;
import java.util.Set;

@SuppressWarnings("unused")
public final class StartupHelper {

    private static final String FLUTTER_PREFS = "FlutterSharedPreferences";
    private static final String KEY_ONBOARDING_SHOWN = "flutter.showedUserDataCollectionDialog";
    private static final String KEY_LANGUAGE_CODE = "flutter.localLanguageCode";
    private static final String KEY_SPLIT_MODE = "flutter.splitMode";
    private static final String KEY_SPLIT_BYPASS = "flutter.splitSelectedByPassApps";
    private static final String KEY_SPLIT_PRESET_VERSION = "jj_ir_bypass_version";
    private static final String FLUTTER_LIST_PREFIX = "VGhpcyBpcyB0aGUgcHJlZml4IGZvciBhIGxpc3Qu!";
    private static final long IR_PRESET_VERSION = 2L;

    private static final String[] IR_BYPASS_APPS = {
            "com.sibche.aspardproject.app", "com.ada.mbank.mehr", "com.samanpr.blu",
            "com.samanpr.blujr", "com.dotin.wepod", "ir.bmi.bam.nativeweb",
            "com.tara360.tara.production", "ir.nasim", "cab.snapp.passenger",
            "ir.torob", "com.okala", "com.basalam.app", "ir.divar", "com.digikala",
            "ir.mci.ecareapp", "com.myirancell", "ir.rightel.myrightel",
            "ir.sep.sesoot", "com.farsitel.bazaar", "com.emofid.rnmofid", "ir.khabgoo.khabgoo",
            "com.behpardakht.mobilebank", "ir.tejaratbank.tata.mobile.android.tejarat",
            "com.saderat.mobilebank", "ir.sepah.mobilebank", "com.fcp.bpi",
            "com.bki.mobilebanking", "ir.refahbank.mobilebank", "com.ayandeh.mobilebank",
            "ir.rqbank.mobilebank", "com.sep.app724", "ir.eitaa.messenger",
            "ir.resaneh1.iptv", "mobi.mmdt.ottplus", "net.iGap", "ir.medu.shad",
            "taxi.tap30.passenger", "com.zoodfood.android",
            "org.rajman.neshan.traffic.tehran.navigator", "ir.balad",
            "ir.mservices.market", "com.sheypoor.mobile", "com.aparat",
            "com.aparat.filimo", "ir.namava.app", "ir.alibaba",
            "ir.shatel.myshatel", "ir.iran.mygov",
    };

    private StartupHelper() {
    }

    public static void scrubResiduals(Context context) {
        try {
            File filesDir = context.getFilesDir();
            if (filesDir == null) {
                return;
            }
            deleteQuietly(new File(filesDir, "app_log_advanced/last_app.log"));
            File dataDir = filesDir.getParentFile();
            if (dataDir != null) {
                deleteQuietly(new File(dataDir, "shared_prefs/com.google.android.gms.measurement.prefs.xml"));
                deleteQuietly(new File(dataDir, "shared_prefs/com.google.firebase.crashlytics.xml"));
            }
        } catch (Exception ignored) {
        }
    }

    public static void initOnboardingSkip(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(FLUTTER_PREFS, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_ONBOARDING_SHOWN)) {
            prefs.edit()
                    .putBoolean(KEY_ONBOARDING_SHOWN, true)
                    .putString(KEY_LANGUAGE_CODE, "dpk=")
                    .commit();
        }
    }

    public static void initIrSplitTunneling(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(FLUTTER_PREFS, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_SPLIT_MODE)) {
            JSONArray preset = new JSONArray();
            for (String pkg : IR_BYPASS_APPS) {
                preset.put(pkg);
            }
            prefs.edit()
                    .putLong(KEY_SPLIT_MODE, 2L) // 0=All Uses, 1=Uses VPN, 2=Bypass VPN
                    .putString(KEY_SPLIT_BYPASS, FLUTTER_LIST_PREFIX + preset)
                    .putLong(KEY_SPLIT_PRESET_VERSION, IR_PRESET_VERSION)
                    .commit();
            return;
        }
        if (prefs.getLong(KEY_SPLIT_PRESET_VERSION, 0L) >= IR_PRESET_VERSION) {
            return;
        }
        if (prefs.getLong(KEY_SPLIT_MODE, -1L) != 2L) {
            // Respect user's explicit split mode choice (All Uses / Uses VPN).
            prefs.edit().putLong(KEY_SPLIT_PRESET_VERSION, IR_PRESET_VERSION).commit();
            return;
        }
        try {
            String raw = prefs.getString(KEY_SPLIT_BYPASS, "");
            Set<String> merged = new LinkedHashSet<>();
            if (raw != null && raw.startsWith(FLUTTER_LIST_PREFIX)) {
                JSONArray existing = new JSONArray(raw.substring(FLUTTER_LIST_PREFIX.length()));
                for (int i = 0; i < existing.length(); i++) {
                    String pkg = existing.optString(i, "");
                    if (!pkg.isEmpty()) {
                        merged.add(pkg);
                    }
                }
            }
            int before = merged.size();
            for (String pkg : IR_BYPASS_APPS) {
                merged.add(pkg);
            }
            SharedPreferences.Editor editor = prefs.edit().putLong(KEY_SPLIT_PRESET_VERSION, IR_PRESET_VERSION);
            if (merged.size() > before) {
                JSONArray updated = new JSONArray();
                for (String pkg : merged) {
                    updated.put(pkg);
                }
                editor.putString(KEY_SPLIT_BYPASS, FLUTTER_LIST_PREFIX + updated);
            }
            editor.commit();
        } catch (Exception ignored) {
            prefs.edit().putLong(KEY_SPLIT_PRESET_VERSION, IR_PRESET_VERSION).commit();
        }
    }

    public static void replyAgeSignalsDisabled(Object result) {
        try {
            result.getClass()
                    .getMethod("error", String.class, String.class, Object.class)
                    .invoke(result, "API_NOT_AVAILABLE", "Age Signals API disabled", null);
        } catch (Exception ignored) {
        }
    }

    private static void deleteQuietly(File file) {
        try {
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        } catch (Exception ignored) {
        }
    }
}
