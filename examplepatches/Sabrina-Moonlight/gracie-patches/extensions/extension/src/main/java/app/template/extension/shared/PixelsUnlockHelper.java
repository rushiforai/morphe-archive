/*
 * Copyright (C) 2026 Sabrina-Moonlight / Gracie Patches
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.template.extension.shared;

import android.util.Log;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Synthetic Play Billing purchases for com.tribalfs.pixels.
 * Product IDs are best-effort; purchaseState PURCHASED + acknowledged is the
 * main signal apps usually trust after queryPurchases.
 */
@SuppressWarnings("unused")
public final class PixelsUnlockHelper {

    private static final String TAG = "PixelsUnlockHelper";
    private static final String PURCHASE_CLASS = "com.android.billingclient.api.Purchase";
    private static final String PACKAGE_NAME = "com.tribalfs.pixels";

    /** Common id patterns used by tribalfs / similar premium apps. */
    private static final String[] PRODUCT_IDS = new String[] {
        "premium",
        "premium_unlock",
        "pixels_premium",
        "pixels_pro",
        "pro",
        "pro_unlock",
        "subscription",
        "premium_subscription",
        "remove_ads",
        "no_ads",
        "lifetime",
        "premium_lifetime",
        "com.tribalfs.pixels.premium",
        "com.tribalfs.pixels.pro",
        "com.tribalfs.pixels.subscription",
    };

    private PixelsUnlockHelper() {
    }

    public static List<Object> withSyntheticPurchases(List<Object> purchases) {
        try {
            List<Object> result = new ArrayList<>();
            if (purchases != null) {
                result.addAll(purchases);
            }
            long purchaseTime = System.currentTimeMillis() - 24L * 60L * 60L * 1000L;
            for (String productId : PRODUCT_IDS) {
                Object purchase = Class.forName(PURCHASE_CLASS)
                    .getConstructor(String.class, String.class)
                    .newInstance(purchaseJson(productId, purchaseTime), "");
                result.add(purchase);
            }
            return result;
        } catch (Throwable t) {
            Log.w(TAG, "synthetic purchase inject failed", t);
            return purchases;
        }
    }

    private static String purchaseJson(String productId, long purchaseTime) throws Exception {
        return new JSONObject()
            .put("orderId", "GPA.3370-" + Math.abs(productId.hashCode()))
            .put("packageName", PACKAGE_NAME)
            .put("productId", productId)
            .put("productIds", new JSONArray().put(productId))
            .put("purchaseTime", purchaseTime)
            .put("purchaseState", 0) // PURCHASED
            .put("purchaseToken", UUID.randomUUID().toString())
            .put("quantity", 1)
            .put("acknowledged", true)
            .put("autoRenewing", true)
            .toString();
    }
}
