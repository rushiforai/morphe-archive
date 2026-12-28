package app.template.extension.shared;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class PuzzlesKidsUnlockHelper {

    private static final String TAG = "PuzzlesKidsUnlock";
    private static final String PKG = "com.gamesforkids.animals.puzzles.jigsaw";
    private static final String PURCHASE_CLASS = "com.android.billingclient.api.Purchase";

    private static final String[] PRODUCT_IDS = new String[] {
        "full_version",
        "full_version_playpass",
        "remove_ads",
        "RemoveAds",
        "no_ads",
    };

    private static final String[] BOOL_KEYS = new String[] {
        "isFullVersion", "isAdFree", "FullVersion", "AdFree",
        "RemoveAds", "remove_ads", "premium", "isPremium",
    };

    private PuzzlesKidsUnlockHelper() {}

    public static void activate(Context ctx) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext();
            // Unity PlayerPrefs on Android: <package>.v2.playerprefs
            SharedPreferences sp = app.getSharedPreferences(PKG + ".v2.playerprefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor ed = sp.edit();
            for (String key : BOOL_KEYS) {
                ed.putInt(key, 1);
            }
            ed.apply();
            Log.i(TAG, "activate ok");
        } catch (Throwable t) {
            Log.w(TAG, "activate failed", t);
        }
    }

    public static List<Object> withSyntheticPurchases(List<Object> purchases) {
        try {
            List<Object> result = new ArrayList<>();
            if (purchases != null) result.addAll(purchases);
            long purchaseTime = System.currentTimeMillis() - 86_400_000L;
            for (String productId : PRODUCT_IDS) {
                Object purchase = Class.forName(PURCHASE_CLASS)
                        .getConstructor(String.class, String.class)
                        .newInstance(purchaseJson(productId, purchaseTime), "");
                result.add(purchase);
            }
            return result;
        } catch (Throwable t) {
            Log.w(TAG, "synthetic failed", t);
            return purchases;
        }
    }

    private static String purchaseJson(String productId, long purchaseTime) throws Exception {
        return new JSONObject()
                .put("orderId", "GPA.3370-" + Math.abs(productId.hashCode()))
                .put("packageName", PKG)
                .put("productId", productId)
                .put("productIds", new JSONArray().put(productId))
                .put("purchaseTime", purchaseTime)
                .put("purchaseState", 0)
                .put("purchaseToken", UUID.randomUUID().toString())
                .put("quantity", 1)
                .put("acknowledged", true)
                .toString();
    }
}
