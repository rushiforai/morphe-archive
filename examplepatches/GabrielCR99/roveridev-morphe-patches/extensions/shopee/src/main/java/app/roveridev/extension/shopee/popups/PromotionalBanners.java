/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.popups;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import app.roveridev.extension.shopee.network.ResponseFilter;
import app.roveridev.extension.shopee.network.ShopeeInterceptor;
import app.roveridev.extension.shopee.settings.PatchSettings;

/**
 * Hides the promotional strip on Home: the wide banner under the shortcuts, sold to brands and
 * campaigns (the "skinny banners"). Each is one image, so a brand's half cannot be hidden alone.
 * Home draws no strip when the list is empty, as on days without a campaign.
 */
@SuppressWarnings("unused")
public final class PromotionalBanners implements ResponseFilter {

    private static final String TAG = "PromotionalBanners";

    private static final String[] MODULES = {"skinny_banners"};

    private PromotionalBanners() {
    }

    /** Called by the patch when the app starts. */
    public static void register(Context context) {
        if (PatchSettings.register(context, PatchSettings.PROMOTIONAL_POPUPS)) {
            ShopeeInterceptor.register(new PromotionalBanners());
        }
    }

    /** Called by the patch at the start of the method that opens Home's campaign popup. */
    public static boolean hidePopup() {
        return PatchSettings.isEnabled(PatchSettings.PROMOTIONAL_POPUPS);
    }

    @Override
    public boolean matches(String path) {
        return path.endsWith("/native/homepage");
    }

    @Override
    public boolean apply(String path, JSONObject json) {
        JSONObject data = json.optJSONObject("data");
        JSONObject modules = data == null ? null : data.optJSONObject("business_data");
        if (modules == null) {
            return false;
        }
        boolean changed = false;
        for (String name : MODULES) {
            JSONObject module = modules.optJSONObject(name);
            JSONObject endpoints = module == null ? null : module.optJSONObject("data");
            if (endpoints == null) {
                continue;
            }
            java.util.Iterator<String> keys = endpoints.keys();
            while (keys.hasNext()) {
                JSONObject endpoint = endpoints.optJSONObject(keys.next());
                JSONObject endpointData = endpoint == null ? null : endpoint.optJSONObject("data");
                JSONArray banners = endpointData == null ? null : endpointData.optJSONArray("banners");
                if (banners != null && banners.length() > 0) {
                    Log.i(TAG, "Hid " + banners.length() + " banners of " + name);
                    try {
                        endpointData.put("banners", new JSONArray());
                        changed = true;
                    } catch (Exception ex) {
                        Log.w(TAG, "Could not hide " + name, ex);
                    }
                }
            }
        }
        return changed;
    }
}
