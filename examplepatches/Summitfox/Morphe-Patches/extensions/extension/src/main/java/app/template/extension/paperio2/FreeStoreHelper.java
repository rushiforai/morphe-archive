package app.template.extension.paperio2;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;

import org.json.JSONObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class FreeStoreHelper {
    private static final String TAG = "FreeStore";
    private static final String PREFS_NAME = "morphe_paperio2_store";
    private static final String PACKAGE_NAME = "io.voodoo.paper2";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<String, String> TOKEN_TO_PRODUCT = new ConcurrentHashMap<>();
    private static volatile Context cachedContext;

    public static Object handleLaunchBillingFlow(Object billingClient, Activity activity, Object billingFlowParams) {
        try {
            ClassLoader cl = billingClient.getClass().getClassLoader();
            Object okResult = buildOkResult(cl);

            String[] productInfo = extractProductInfo(billingFlowParams);
            String productId = productInfo[0];
            String productType = productInfo[1];
            Log.i(TAG, "Spoofing purchase for: " + productId + " (" + productType + ")");

            String token = "fake_token_" + productId + "_" + System.currentTimeMillis();
            TOKEN_TO_PRODUCT.put(token, productId);

            // Save to SharedPreferences so permanent unlocks persist across restarts
            Context ctx = getContext(billingClient, activity);
            if (ctx != null && productId != null) {
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putString(productId, productType)
                        .apply();
            }

            Object fakePurchase = buildFakePurchase(cl, productId, token);
            Object listener = getPurchasesUpdatedListener(billingClient);

            if (listener != null) {
                Class<?> billingResultClass = cl.loadClass("com.android.billingclient.api.BillingResult");
                Method onUpdated = listener.getClass().getMethod("onPurchasesUpdated", billingResultClass, List.class);
                List<Object> purchases = Collections.singletonList(fakePurchase);

                MAIN_HANDLER.post(() -> {
                    try {
                        onUpdated.invoke(listener, okResult, purchases);
                        Log.i(TAG, "Delivered fake purchase for: " + productId);
                    } catch (Throwable t) {
                        Log.e(TAG, "Failed to invoke onPurchasesUpdated", t);
                    }
                });
            } else {
                Log.e(TAG, "PurchasesUpdatedListener was null!");
            }

            return okResult;
        } catch (Throwable t) {
            Log.e(TAG, "Error in handleLaunchBillingFlow", t);
            return null;
        }
    }

    public static void handleConsumeAsync(Object billingClient, Object consumeParams, Object listener) {
        try {
            ClassLoader cl = billingClient.getClass().getClassLoader();
            Object okResult = buildOkResult(cl);
            String token = (String) consumeParams.getClass().getMethod("getPurchaseToken").invoke(consumeParams);

            // Consumables shouldn't stay in owned purchases forever
            String consumedProduct = TOKEN_TO_PRODUCT.remove(token);
            Context ctx = getContext(billingClient, null);
            if (ctx != null && consumedProduct != null) {
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .remove(consumedProduct)
                        .apply();
            }

            Class<?> billingResultClass = cl.loadClass("com.android.billingclient.api.BillingResult");
            Method onConsume = listener.getClass().getMethod("onConsumeResponse", billingResultClass, String.class);

            MAIN_HANDLER.post(() -> {
                try {
                    onConsume.invoke(listener, okResult, token);
                    Log.i(TAG, "Consumed fake purchase: " + token);
                } catch (Throwable t) {
                    Log.e(TAG, "Failed to invoke onConsumeResponse", t);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Error in handleConsumeAsync", t);
        }
    }

    public static void handleAcknowledgePurchase(Object billingClient, Object ackParams, Object listener) {
        try {
            ClassLoader cl = billingClient.getClass().getClassLoader();
            Object okResult = buildOkResult(cl);
            Class<?> billingResultClass = cl.loadClass("com.android.billingclient.api.BillingResult");
            Method onAck = listener.getClass().getMethod("onAcknowledgePurchaseResponse", billingResultClass);

            MAIN_HANDLER.post(() -> {
                try {
                    onAck.invoke(listener, okResult);
                    Log.i(TAG, "Acknowledged fake purchase");
                } catch (Throwable t) {
                    Log.e(TAG, "Failed to invoke onAcknowledgePurchaseResponse", t);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Error in handleAcknowledgePurchase", t);
        }
    }

    public static void handleQueryPurchasesAsync(Object billingClient, Object queryParams, Object listener) {
        try {
            ClassLoader cl = billingClient.getClass().getClassLoader();
            Object okResult = buildOkResult(cl);
            String requestedType = extractProductType(queryParams);
            List<Object> ownedPurchases = new ArrayList<>();

            Context ctx = getContext(billingClient, null);
            if (ctx != null) {
                Map<String, ?> saved = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getAll();
                for (Map.Entry<String, ?> entry : saved.entrySet()) {
                    String savedType = String.valueOf(entry.getValue());
                    if (requestedType == null || requestedType.equals(savedType)) {
                        String productId = entry.getKey();
                        String token = "fake_token_" + productId + "_restored";
                        TOKEN_TO_PRODUCT.put(token, productId);
                        ownedPurchases.add(buildFakePurchase(cl, productId, token));
                    }
                }
            }

            Class<?> billingResultClass = cl.loadClass("com.android.billingclient.api.BillingResult");
            Method onQuery = listener.getClass().getMethod("onQueryPurchasesResponse", billingResultClass, List.class);

            MAIN_HANDLER.post(() -> {
                try {
                    onQuery.invoke(listener, okResult, ownedPurchases);
                    Log.i(TAG, "Returned " + ownedPurchases.size() + " owned purchases for type: " + requestedType);
                } catch (Throwable t) {
                    Log.e(TAG, "Failed to invoke onQueryPurchasesResponse", t);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Error in handleQueryPurchasesAsync", t);
        }
    }

    private static Object buildOkResult(ClassLoader cl) throws Exception {
        Class<?> brClass = cl.loadClass("com.android.billingclient.api.BillingResult");
        Object builder = brClass.getMethod("newBuilder").invoke(null);
        builder.getClass().getMethod("setResponseCode", int.class).invoke(builder, 0);
        builder.getClass().getMethod("setDebugMessage", String.class).invoke(builder, "");
        return builder.getClass().getMethod("build").invoke(builder);
    }

    private static Object buildFakePurchase(ClassLoader cl, String productId, String token) throws Exception {
        JSONObject json = new JSONObject();
        json.put("orderId", "GPA.0000-0000-0000-" + (System.currentTimeMillis() % 100000));
        json.put("packageName", PACKAGE_NAME);
        json.put("productId", productId);
        json.put("purchaseTime", System.currentTimeMillis());
        json.put("purchaseState", 0);
        json.put("purchaseToken", token);
        json.put("quantity", 1);
        json.put("acknowledged", true);

        String dummySig = Base64.encodeToString(new byte[256], Base64.NO_WRAP);
        Class<?> purchaseClass = cl.loadClass("com.android.billingclient.api.Purchase");
        Constructor<?> ctor = purchaseClass.getConstructor(String.class, String.class);
        return ctor.newInstance(json.toString(), dummySig);
    }

    private static String extractProductType(Object queryParams) {
        if (queryParams == null) return null;
        Class<?> cls = queryParams.getClass();

        for (Field f : cls.getDeclaredFields()) {
            if (f.getType() == String.class) {
                try {
                    f.setAccessible(true);
                    String val = (String) f.get(queryParams);
                    if ("inapp".equals(val) || "subs".equals(val)) {
                        return val;
                    }
                } catch (Throwable ignored) {}
            }
        }

        for (Method m : cls.getDeclaredMethods()) {
            if (m.getParameterTypes().length == 0
                    && m.getReturnType() == String.class
                    && !"toString".equals(m.getName())) {
                try {
                    m.setAccessible(true);
                    String val = (String) m.invoke(queryParams);
                    if ("inapp".equals(val) || "subs".equals(val)) {
                        return val;
                    }
                } catch (Throwable ignored) {}
            }
        }

        return null;
    }

    private static String[] extractProductInfo(Object billingFlowParams) throws Exception {
        if (billingFlowParams == null) return new String[]{"unknown_product", "inapp"};

        Class<?> clazz = billingFlowParams.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field f : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                f.setAccessible(true);
                Object val = f.get(billingFlowParams);
                if (!(val instanceof List)) continue;

                List<?> list = (List<?>) val;
                if (list.isEmpty() || list.get(0) == null) continue;

                Object item = list.get(0);
                Object productDetails = findProductDetails(item);
                if (productDetails != null) {
                    String id = (String) productDetails.getClass().getMethod("getProductId").invoke(productDetails);
                    String type = (String) productDetails.getClass().getMethod("getProductType").invoke(productDetails);
                    return new String[]{id, type};
                }

                if ("com.android.billingclient.api.SkuDetails".equals(item.getClass().getName())) {
                    String id = (String) item.getClass().getMethod("getSku").invoke(item);
                    String type = (String) item.getClass().getMethod("getType").invoke(item);
                    return new String[]{id, type};
                }
            }
            clazz = clazz.getSuperclass();
        }

        return new String[]{"unknown_product", "inapp"};
    }

    private static Object findProductDetails(Object item) {
        if (item == null) return null;
        if ("com.android.billingclient.api.ProductDetails".equals(item.getClass().getName())) {
            return item;
        }

        Class<?> clazz = item.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field f : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true);
                    Object val = f.get(item);
                    if (val != null && "com.android.billingclient.api.ProductDetails".equals(val.getClass().getName())) {
                        return val;
                    }
                } catch (Throwable ignored) {}
            }
            clazz = clazz.getSuperclass();
        }

        return null;
    }

    private static Object getPurchasesUpdatedListener(Object billingClient) throws Exception {
        ClassLoader cl = billingClient.getClass().getClassLoader();
        Class<?> listenerInterface = cl.loadClass("com.android.billingclient.api.PurchasesUpdatedListener");
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        return findInstanceInBillingPackage(billingClient, listenerInterface, visited, 3);
    }

    private static Object findInstanceInBillingPackage(Object target, Class<?> targetType, Set<Object> visited, int maxDepth) {
        if (target == null || maxDepth < 0 || !visited.add(target)) return null;

        Class<?> clazz = target.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field f : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true);
                    Object val = f.get(target);
                    if (val == null) continue;
                    if (targetType.isInstance(val)) return val;

                    if (maxDepth > 0 && val.getClass().getName().startsWith("com.android.billingclient.")) {
                        Object found = findInstanceInBillingPackage(val, targetType, visited, maxDepth - 1);
                        if (found != null) return found;
                    }
                } catch (Throwable ignored) {}
            }
            clazz = clazz.getSuperclass();
        }

        return null;
    }

    private static Context getContext(Object billingClient, Activity fallback) {
        if (fallback != null) {
            cachedContext = fallback.getApplicationContext();
            return cachedContext;
        }

        if (billingClient != null) {
            Class<?> clazz = billingClient.getClass();
            while (clazz != null && clazz != Object.class) {
                for (Field f : clazz.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                    try {
                        f.setAccessible(true);
                        Object val = f.get(billingClient);
                        if (val instanceof Context) {
                            cachedContext = ((Context) val).getApplicationContext();
                            return cachedContext;
                        }
                    } catch (Throwable ignored) {}
                }
                clazz = clazz.getSuperclass();
            }
        }

        return cachedContext;
    }
}