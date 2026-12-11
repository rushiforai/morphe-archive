package com.zing.zalo.patch;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Process;
import com.zing.zalocore.CoreUtility;
import java.util.ArrayList;

public final class ZaloTweaks {
    public static final String PREFS_NAME = "zalo_patch_tweaks";

    public static final String KEY_HIDE_ZSTYLE = "hide_zstyle";
    public static final String KEY_HIDE_MEDIA_BOX = "hide_media_box";
    public static final String KEY_HIDE_BIZ_BOX = "hide_biz_box";
    public static final String KEY_HIDE_TAB_CONTACTS = "hide_tab_contacts";
    public static final String KEY_HIDE_TAB_DISCOVERY = "hide_tab_discovery";
    public static final String KEY_HIDE_TAB_TIMELINE = "hide_tab_timeline";
    public static final String KEY_HIDE_ZALO_VIDEO = "hide_zalo_video";
    public static final String KEY_HIDE_FEED_CARDS = "hide_feed_cards";
    public static final String KEY_HIDE_MY_SEEN = "hide_my_seen";
    public static final String KEY_HIDE_ZBUSINESS = "hide_zbusiness";
    public static final String KEY_HIDE_ZCLOUD = "hide_zcloud";
    public static final String KEY_HIDE_ME_ZSTYLE = "hide_me_zstyle";

    private static volatile boolean loaded;
    private static volatile boolean sHideZStyle = true;
    private static volatile boolean sHideMediaBox = true;
    private static volatile boolean sHideBizBox = true;
    private static volatile boolean sHideTabContacts = true;
    private static volatile boolean sHideTabDiscovery = true;
    private static volatile boolean sHideTabTimeline = true;
    private static volatile boolean sHideZaloVideo = true;
    private static volatile boolean sHideFeedCards = true;
    private static volatile boolean sHideMySeen = false;
    private static volatile boolean sHideZBusiness = true;
    private static volatile boolean sHideZCloud = true;
    private static volatile boolean sHideMeZStyle = true;
    private static volatile Boolean sDisableTabMeFullZinstant;

    private ZaloTweaks() {
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        Context ctx = CoreUtility.getAppContext();
        if (ctx == null) {
            return;
        }
        synchronized (ZaloTweaks.class) {
            if (loaded) {
                return;
            }
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            sHideZStyle = prefs.getBoolean(KEY_HIDE_ZSTYLE, true);
            sHideMediaBox = prefs.getBoolean(KEY_HIDE_MEDIA_BOX, true);
            sHideBizBox = prefs.getBoolean(KEY_HIDE_BIZ_BOX, true);
            sHideTabContacts = prefs.getBoolean(KEY_HIDE_TAB_CONTACTS, true);
            sHideTabDiscovery = prefs.getBoolean(KEY_HIDE_TAB_DISCOVERY, true);
            sHideTabTimeline = prefs.getBoolean(KEY_HIDE_TAB_TIMELINE, true);
            sHideZaloVideo = prefs.getBoolean(KEY_HIDE_ZALO_VIDEO, true);
            sHideFeedCards = prefs.getBoolean(KEY_HIDE_FEED_CARDS, true);
            sHideMySeen = prefs.getBoolean(KEY_HIDE_MY_SEEN, false);
            sHideZBusiness = prefs.getBoolean(KEY_HIDE_ZBUSINESS, true);
            sHideZCloud = prefs.getBoolean(KEY_HIDE_ZCLOUD, true);
            sHideMeZStyle = prefs.getBoolean(KEY_HIDE_ME_ZSTYLE, true);
            ZaloRestartTracker.track(KEY_HIDE_TAB_CONTACTS, sHideTabContacts);
            ZaloRestartTracker.track(KEY_HIDE_TAB_DISCOVERY, sHideTabDiscovery);
            ZaloRestartTracker.track(KEY_HIDE_TAB_TIMELINE, sHideTabTimeline);
            ZaloRestartTracker.track(KEY_HIDE_ZALO_VIDEO, sHideZaloVideo);
            loaded = true;
        }
    }

    public static boolean hideZStyle() {
        ensureLoaded();
        return sHideZStyle;
    }

    public static boolean hideMediaBox() {
        ensureLoaded();
        return sHideMediaBox;
    }

    public static boolean hideBizBox() {
        ensureLoaded();
        return sHideBizBox;
    }

    public static boolean hideContactsTab() {
        ensureLoaded();
        return sHideTabContacts;
    }

    public static boolean hideDiscoveryTab() {
        ensureLoaded();
        return sHideTabDiscovery;
    }

    public static boolean hideTimelineTab() {
        ensureLoaded();
        return sHideTabTimeline;
    }

    public static boolean hideZaloVideo() {
        ensureLoaded();
        return sHideZaloVideo;
    }

    public static boolean hideFeedCards() {
        ensureLoaded();
        return sHideFeedCards;
    }

    public static boolean hideMySeen() {
        ensureLoaded();
        return sHideMySeen;
    }

    public static boolean hideZBusiness() {
        ensureLoaded();
        return sHideZBusiness;
    }

    public static boolean hideZCloud() {
        ensureLoaded();
        return sHideZCloud;
    }

    public static boolean hideMeZStyle() {
        ensureLoaded();
        return sHideMeZStyle;
    }

    public static boolean shouldDisableTabMeFullZinstant() {
        Boolean cached = sDisableTabMeFullZinstant;
        if (cached == null) {
            cached = hideMeZStyle();
            sDisableTabMeFullZinstant = cached;
        }
        return cached;
    }

    // Populated at patch time by HideZStylePatch / HideMediaAndBusinessBoxPatch / HideMeTabItemsPatch.
    public static boolean isZStylePatchActive() {
        return false;
    }

    public static boolean isMediaAndBizBoxPatchActive() {
        return false;
    }

    public static boolean isMeTabItemsPatchActive() {
        return false;
    }

    public static String extractTabMeItemKey(Object item) {
        return null;
    }

    public static void addTabMeItemIfAllowed(ArrayList<Object> list, Object item) {
        if (list == null) {
            return;
        }
        if (item != null) {
            try {
                String key = extractTabMeItemKey(item);
                if (hideZBusiness() && ("tab_me_business_tools".equals(key)
                    || "tab_me_promote_ba".equals(key)
                    || "tab_me_ba_iap".equals(key))) {
                    return;
                }
                if (hideZCloud() && "tab_me_z_cloud".equals(key)) {
                    return;
                }
            } catch (Throwable t) {
                ZaloBugLog.e("ZaloTweaks", "addTabMeItemIfAllowed failed", t);
            }
        }
        list.add(item);
    }

    public static boolean isTabMeDynamicSectionEmpty(ArrayList<?> items) {
        return hideMeZStyle() || items == null || items.isEmpty();
    }

    public static boolean get(String key) {
        ensureLoaded();
        if (KEY_HIDE_ZSTYLE.equals(key)) return sHideZStyle;
        if (KEY_HIDE_MEDIA_BOX.equals(key)) return sHideMediaBox;
        if (KEY_HIDE_BIZ_BOX.equals(key)) return sHideBizBox;
        if (KEY_HIDE_TAB_CONTACTS.equals(key)) return sHideTabContacts;
        if (KEY_HIDE_TAB_DISCOVERY.equals(key)) return sHideTabDiscovery;
        if (KEY_HIDE_TAB_TIMELINE.equals(key)) return sHideTabTimeline;
        if (KEY_HIDE_ZALO_VIDEO.equals(key)) return sHideZaloVideo;
        if (KEY_HIDE_FEED_CARDS.equals(key)) return sHideFeedCards;
        if (KEY_HIDE_MY_SEEN.equals(key)) return sHideMySeen;
        if (KEY_HIDE_ZBUSINESS.equals(key)) return sHideZBusiness;
        if (KEY_HIDE_ZCLOUD.equals(key)) return sHideZCloud;
        if (KEY_HIDE_ME_ZSTYLE.equals(key)) return sHideMeZStyle;
        return true;
    }

    public static void set(Context ctx, String key, boolean value) {
        ensureLoaded();
        if (KEY_HIDE_ZSTYLE.equals(key)) {
            sHideZStyle = value;
        } else if (KEY_HIDE_MEDIA_BOX.equals(key)) {
            sHideMediaBox = value;
        } else if (KEY_HIDE_BIZ_BOX.equals(key)) {
            sHideBizBox = value;
        } else if (KEY_HIDE_TAB_CONTACTS.equals(key)) {
            sHideTabContacts = value;
        } else if (KEY_HIDE_TAB_DISCOVERY.equals(key)) {
            sHideTabDiscovery = value;
        } else if (KEY_HIDE_TAB_TIMELINE.equals(key)) {
            sHideTabTimeline = value;
        } else if (KEY_HIDE_ZALO_VIDEO.equals(key)) {
            sHideZaloVideo = value;
        } else if (KEY_HIDE_FEED_CARDS.equals(key)) {
            sHideFeedCards = value;
        } else if (KEY_HIDE_MY_SEEN.equals(key)) {
            sHideMySeen = value;
        } else if (KEY_HIDE_ZBUSINESS.equals(key)) {
            sHideZBusiness = value;
        } else if (KEY_HIDE_ZCLOUD.equals(key)) {
            sHideZCloud = value;
        } else if (KEY_HIDE_ME_ZSTYLE.equals(key)) {
            sHideMeZStyle = value;
        }
        ZaloRestartTracker.changed(key, value);

        Context appCtx = ctx != null ? ctx.getApplicationContext() : null;
        if (appCtx == null) {
            appCtx = CoreUtility.getAppContext();
        }
        if (appCtx != null) {
            SharedPreferences.Editor editor = appCtx
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(key, value);
            if (KEY_HIDE_MY_SEEN.equals(key)) {
                editor.commit();
            } else {
                editor.apply();
            }
        }
        if (KEY_HIDE_MY_SEEN.equals(key)) {
            ZaloTweaksUI.onSeenToggleChanged();
        }
    }

    public static void refreshMessagesList() {
        // Populated at patch time by TweaksUiPatch.
    }

    public static void restartApp(Context ctx) {
        if (ctx == null) {
            return;
        }
        Activity activity = ZaloRestartTracker.activityOf(ctx);
        Context starter = activity != null ? activity : ctx.getApplicationContext();
        if (starter == null) {
            starter = ctx;
        }
        try {
            starter.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().commit();
        } catch (Throwable ignored) {
        }
        ZaloBugLog.i("ZaloTweaks", "restart requested by user");
        try {
            Intent launch = starter.getPackageManager().getLaunchIntentForPackage(starter.getPackageName());
            ComponentName component = launch != null ? launch.getComponent() : null;
            if (component != null) {
                starter.startActivity(Intent.makeRestartActivityTask(component));
            } else if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                starter.startActivity(launch);
            }
            if (activity != null) {
                activity.finishAffinity();
            }
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloTweaks", "restartApp failed", t);
        }
        Process.killProcess(Process.myPid());
        System.exit(0);
    }
}
