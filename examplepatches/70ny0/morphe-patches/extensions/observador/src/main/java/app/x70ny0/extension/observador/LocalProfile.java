package app.x70ny0.extension.observador;

import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import java.io.File;
import java.lang.reflect.Method;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Installs a local subscribed profile for Observador. The app restores its account from the
 * AsyncStorage database on launch, so the profile and plan state are seeded there before the
 * JavaScript runtime starts. The active product and plan features are reported by the native
 * IAPHub bridge and the cashier SKU response, keeping the account state consistent without a
 * server login.
 */
@SuppressWarnings("unused")
public final class LocalProfile {
    private static final String DB_NAME = "AsyncStorage";
    // StorageDb_Impl identity hash for Observador 4.12.3.
    private static final String ROOM_HASH = "b956059a88e9dfb420dc5fb101fd3156";
    private static final String PREMIUM_SKU = "android_premium_monthly";
    private static final String PREMIUM_PRODUCT_ID = "prod_QpSv4QV7stJDZy";

    private LocalProfile() {}

    private static JSONObject premiumFeatures() throws Exception {
        JSONObject features = new JSONObject();
        features.put("canComment", true);
        features.put("exclusiveArticles", true);
        features.put("exclusiveNewsletters", true);
        features.put("exclusiveOpinion", true);
        features.put("exclusivePodcasts", true);
        features.put("lessPub", true);
        features.put("maxOfferArticles", 6);
        features.put("removePub", true);
        return features;
    }

    private static JSONObject userWrapper() throws Exception {
        JSONObject subscription = new JSONObject();
        subscription.put("isPremium", true);
        subscription.put("settings", premiumFeatures());
        JSONArray products = new JSONArray();
        JSONObject product = new JSONObject();
        product.put("id", PREMIUM_PRODUCT_ID);
        product.put("subscription_id", "local-subscription");
        product.put("source", "android");
        product.put("status", "active");
        product.put("expires_at", 4070908800000L);
        products.put(product);
        subscription.put("products", products);

        JSONObject user = new JSONObject();
        user.put("id", "local-profile");
        user.put("sub", "local-profile");
        user.put("email", "leitor@observador.invalid");
        user.put("name", "Leitor");
        user.put("subscription", subscription);

        JSONObject wrapper = new JSONObject();
        wrapper.put("id", "local-profile");
        wrapper.put("user", user);
        wrapper.put("saved_time", System.currentTimeMillis());
        wrapper.put("expires_in", 3153600000L);
        return wrapper;
    }

    private static JSONObject skuInfo() throws Exception {
        JSONObject info = new JSONObject();
        info.put("skuFeatures", premiumFeatures());
        info.put("productId", PREMIUM_PRODUCT_ID);
        info.put("recurrence", "month");
        info.put("currentPlanSku", PREMIUM_SKU);
        return info;
    }

    private static void put(SQLiteDatabase db, String key, String value) {
        ContentValues values = new ContentValues();
        values.put("key", key);
        values.put("value", value);
        db.replace("Storage", null, values);
    }

    private static long versionCode(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return info.getLongVersionCode();
        } catch (Throwable t) {
            return 4120300L;
        }
    }

    public static void install(Context context) {
        try {
            LocalSave.init(context);
            File file = context.getDatabasePath(DB_NAME);
            File parent = file.getParentFile();
            if (parent != null) parent.mkdirs();
            SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(file, null);
            try {
                db.execSQL("CREATE TABLE IF NOT EXISTS `Storage` (`key` TEXT NOT NULL, `value` TEXT, PRIMARY KEY(`key`))");
                db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
                db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42,?)", new Object[] {ROOM_HASH});
                try {
                    db.execSQL("CREATE TABLE IF NOT EXISTS android_metadata (locale TEXT)");
                    Cursor cursor = db.rawQuery("SELECT count(*) FROM android_metadata", null);
                    try {
                        if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                            db.execSQL("INSERT INTO android_metadata VALUES ('en_US')");
                        }
                    } finally {
                        cursor.close();
                    }
                } catch (Throwable ignored) {
                }

                put(db, "user_info", userWrapper().toString());
                long build = versionCode(context);
                db.delete("Storage", "key LIKE ?", new String[] {"features_android_%"});
                put(db, "features_android_" + build + "_" + PREMIUM_SKU, skuInfo().toString());
            } finally {
                db.close();
            }
        } catch (Throwable t) {
            Log.e("x70ny0", "local profile install failed", t);
        }
    }

    /** Resolves IAPHub's active products with one local premium subscription. */
    public static void resolveActiveProducts(Object promise) {
        try {
            Class<?> arguments = Class.forName("com.facebook.react.bridge.Arguments");
            Object array = arguments.getMethod("createArray").invoke(null);
            Object map = arguments.getMethod("createMap").invoke(null);
            Method putString = map.getClass().getMethod("putString", String.class, String.class);
            putString.invoke(map, "sku", PREMIUM_SKU);
            putString.invoke(map, "id", PREMIUM_SKU);
            putString.invoke(map, "productId", PREMIUM_PRODUCT_ID);
            Class<?> readableMap = Class.forName("com.facebook.react.bridge.ReadableMap");
            array.getClass().getMethod("pushMap", readableMap).invoke(array, map);
            promise.getClass().getMethod("resolve", Object.class).invoke(promise, array);
        } catch (Throwable t) {
            Log.e("x70ny0", "active products resolve failed", t);
            try {
                promise.getClass().getMethod("resolve", Object.class).invoke(promise, (Object) null);
            } catch (Throwable ignored) {
            }
        }
    }
}
