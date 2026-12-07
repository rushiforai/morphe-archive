/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package hx.ads;

import android.util.Log;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Drops the shop and invite material MovieBox receives from its API.
 *
 * <p>The home "Online Shopping" rail and the in-player "Shop While You Watch"
 * panel are both filled from product entries the API returns; every product
 * carries a price, an image and a merchant link. Invite and premium reminders
 * ride along as dedicated members ({@code inviteH5Url}, {@code inviteRewardDays},
 * {@code remindData}), so removing those members leaves the app with nothing to
 * render.</p>
 */
public final class CommerceRewriter {

    private static final String[] PRODUCT_FIELDS = {
        "price", "originalPrice", "imageUrl", "discount",
    };

    private static final int PRODUCT_FIELD_MATCHES = 2;

    private static final String[] SHOP_CONTAINER_KEYS = {
        "products", "productItems", "skuList", "skuData", "goodsList", "ecommerceSku",
    };

    private static final String[] PRODUCT_MARKERS = {
        "\"originalPrice\"", "\"productItems\"", "\"discount\"",
    };

    private static final String[] INVITE_FIELDS = {
        "inviteH5Url", "inviteRewardDays", "inviteBannerEnabled", "remindData",
    };

    private static final String[] INVITE_MARKERS = {
        "\"inviteH5Url\"", "\"inviteRewardDays\"", "\"remindData\"",
    };

    private CommerceRewriter() {
    }

    public static boolean mayCarryShopping(String body) {
        return containsAny(body, PRODUCT_MARKERS);
    }

    public static boolean mayCarryInviteOffers(String body) {
        return containsAny(body, INVITE_MARKERS);
    }

    public static String withoutShopping(String body) {
        try {
            JSONObject root = new JSONObject(body);
            return prune(root) ? root.toString() : body;
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "shop entries not rewritten: " + ex.getMessage());
            return body;
        }
    }

    public static String withoutInviteOffers(String body) {
        try {
            JSONObject root = new JSONObject(body);
            return dropMembers(root) ? root.toString() : body;
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "invite offers not rewritten: " + ex.getMessage());
            return body;
        }
    }

    public static boolean carriesShopping(JSONObject entry) {
        try {
            return holdsProduct(entry);
        } catch (JSONException ex) {
            return false;
        }
    }

    private static boolean isShoppingContainer(JSONObject entry) {
        for (String key : SHOP_CONTAINER_KEYS) {
            if (entry.has(key)) {
                return true;
            }
        }
        return false;
    }

    private static boolean prune(JSONObject object) throws JSONException {
        boolean changed = false;
        for (String name : names(object)) {
            Object value = object.opt(name);
            if (value instanceof JSONObject) {
                changed |= prune((JSONObject) value);
            } else if (value instanceof JSONArray) {
                changed |= pruneArray((JSONArray) value);
            }
        }
        for (String key : SHOP_CONTAINER_KEYS) {
            Object value = object.opt(key);
            if (value instanceof JSONArray && ((JSONArray) value).length() == 0) {
                object.remove(key);
                changed = true;
            }
        }
        return changed;
    }

    private static boolean pruneArray(JSONArray entries) throws JSONException {
        boolean changed = false;
        for (int i = entries.length() - 1; i >= 0; i--) {
            Object entry = entries.opt(i);
            if (entry instanceof JSONObject) {
                JSONObject object = (JSONObject) entry;
                if (holdsProduct(object) || isShoppingContainer(object)) {
                    entries.remove(i);
                    changed = true;
                } else {
                    changed |= prune(object);
                }
            } else if (entry instanceof JSONArray) {
                changed |= pruneArray((JSONArray) entry);
            }
        }
        return changed;
    }

    private static boolean dropMembers(JSONObject object) throws JSONException {
        boolean changed = false;
        for (String name : names(object)) {
            if (isInviteOffer(name)) {
                object.remove(name);
                changed = true;
                continue;
            }
            Object value = object.opt(name);
            if (value instanceof JSONObject) {
                changed |= dropMembers((JSONObject) value);
            } else if (value instanceof JSONArray) {
                changed |= dropArrayMembers((JSONArray) value);
            }
        }
        return changed;
    }

    private static boolean dropArrayMembers(JSONArray entries) throws JSONException {
        boolean changed = false;
        for (int i = 0; i < entries.length(); i++) {
            Object entry = entries.opt(i);
            if (entry instanceof JSONObject) {
                changed |= dropMembers((JSONObject) entry);
            } else if (entry instanceof JSONArray) {
                changed |= dropArrayMembers((JSONArray) entry);
            }
        }
        return changed;
    }

    private static boolean holdsProduct(JSONObject object) throws JSONException {
        if (looksLikeProduct(object) || isShoppingContainer(object)) {
            return true;
        }
        for (String name : names(object)) {
            Object value = object.opt(name);
            if (value instanceof JSONObject) {
                if (holdsProduct((JSONObject) value)) {
                    return true;
                }
            } else if (value instanceof JSONArray && holdsProduct((JSONArray) value)) {
                return true;
            }
        }
        return false;
    }

    private static boolean holdsProduct(JSONArray entries) throws JSONException {
        for (int i = 0; i < entries.length(); i++) {
            Object entry = entries.opt(i);
            if (entry instanceof JSONObject) {
                if (holdsProduct((JSONObject) entry)) {
                    return true;
                }
            } else if (entry instanceof JSONArray && holdsProduct((JSONArray) entry)) {
                return true;
            }
        }
        return false;
    }

    private static boolean looksLikeProduct(JSONObject entry) {
        int matches = 0;
        for (String field : PRODUCT_FIELDS) {
            String value = entry.optString(field);
            if (!value.isEmpty()) {
                matches++;
            }
        }
        return matches >= PRODUCT_FIELD_MATCHES;
    }

    private static boolean isInviteOffer(String name) {
        for (String field : INVITE_FIELDS) {
            if (field.equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static String[] names(JSONObject object) {
        JSONArray names = object.names();
        if (names == null) {
            return new String[0];
        }
        String[] values = new String[names.length()];
        for (int i = 0; i < names.length(); i++) {
            values[i] = names.optString(i);
        }
        return values;
    }

    private static boolean containsAny(String body, String[] markers) {
        for (String marker : markers) {
            if (body.contains(marker)) {
                return true;
            }
        }
        return false;
    }

}
