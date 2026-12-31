package com.anime.witcher.startio;

import android.app.Activity;
import android.app.Application;
import android.app.UiModeManager;
import android.content.Context;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import com.startapp.sdk.ads.banner.BannerCreator;
import com.startapp.sdk.ads.banner.BannerFormat;
import com.startapp.sdk.ads.banner.BannerRequest;
import com.startapp.sdk.adsbase.StartAppAd;
import com.startapp.sdk.adsbase.StartAppSDK;

/** One in-flow banner on Home. Player and other activity layouts are never modified. */
public final class HomeBanner implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "AnimeWitcherBanner";
    // Start.io app ID of the Anime Witcher + publisher account.
    private static final String APP_ID = "211563172";
    private static final int WIDTH_DP = 320;
    private static final int HEIGHT_DP = 50;
    // Rebranding changes the package to app.catsmoker.anime.witcher; match by simple name.
    private static final String HOME_ACTIVITY_SIMPLE = "HomeActivity";

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ConnectivityManager connectivity;
    private Activity home;
    private ConnectivityManager.NetworkCallback networkCallback;
    private FrameLayout slot;
    private boolean initialized;
    private boolean initializationFailed;
    private boolean requested;
    private int generation;

    private HomeBanner(Application app) {
        connectivity = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    public static void install(Application app) {
        UiModeManager uiMode = (UiModeManager) app.getSystemService(Context.UI_MODE_SERVICE);
        if (uiMode != null && uiMode.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION) {
            return;
        }
        if (app.getPackageManager().hasSystemFeature("android.software.leanback")
                || app.getPackageManager().hasSystemFeature("android.hardware.type.television")) {
            return;
        }
        app.registerActivityLifecycleCallbacks(new HomeBanner(app));
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (!HOME_ACTIVITY_SIMPLE.equals(activity.getClass().getSimpleName()) || home == activity) {
            return;
        }
        home = activity;
        if (connectivity != null) {
            networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
                    main.post(() -> {
                        if (networkCallback != this) return;
                        if (isOnline()) request();
                        else clearBanner();
                    });
                }

                @Override public void onLost(Network network) {
                    main.post(() -> {
                        if (networkCallback == this && !isOnline()) clearBanner();
                    });
                }
            };
            try {
                if (Build.VERSION.SDK_INT >= 24) {
                    connectivity.registerDefaultNetworkCallback(networkCallback);
                } else {
                    connectivity.registerNetworkCallback(new NetworkRequest.Builder()
                            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build(), networkCallback);
                }
            } catch (RuntimeException error) {
                networkCallback = null;
                Log.w(TAG, "Network monitoring unavailable", error);
            }
        }
        request();
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (home != activity) return;
        clearBanner();
        home = null;
        slot = null;
        if (networkCallback != null) {
            connectivity.unregisterNetworkCallback(networkCallback);
            networkCallback = null;
        }
    }

    private boolean isOnline() {
        if (connectivity == null) return false;
        Network network = connectivity.getActiveNetwork();
        NetworkCapabilities capabilities = network == null ? null : connectivity.getNetworkCapabilities(network);
        return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    private void request() {
        Activity activity = home;
        if (activity == null || requested || initializationFailed || !isOnline()
                || activity.getResources().getConfiguration().screenWidthDp < WIDTH_DP) {
            return;
        }
        if (!initialized) {
            try {
                // Production ID: test ads would fill but never earn impressions.
                StartAppSDK.setTestAdsEnabled(false);
                StartAppAd.disableSplash();
                StartAppAd.disableAutoInterstitial();
                StartAppSDK.init(activity, APP_ID, false);
                initialized = true;
                Log.i(TAG, "Start.io initialized");
            } catch (RuntimeException | LinkageError error) {
                initializationFailed = true;
                Log.w(TAG, "Start.io initialization failed", error);
                return;
            }
        }
        requested = true;
        int token = ++generation;
        try {
            new BannerRequest(activity.getApplicationContext())
                    .setAdFormat(BannerFormat.BANNER)
                    .setAdSize(WIDTH_DP, HEIGHT_DP)
                    .load((creator, error) -> main.post(() -> show(token, creator, error)));
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "Start.io banner request failed", error);
        }
    }

    private void show(int token, BannerCreator creator, String error) {
        Activity activity = home;
        if (token != generation || activity == null || !isOnline()) return;
        if (creator == null) {
            Log.i(TAG, "Start.io banner unavailable: " + error);
            return;
        }
        try {
            View banner = creator.create(activity, null);
            if (banner == null) return;
            FrameLayout container = getSlot(activity);
            if (container == null) return;
            container.addView(banner, new FrameLayout.LayoutParams(
                    dp(activity, WIDTH_DP), dp(activity, HEIGHT_DP), Gravity.CENTER));
            container.setVisibility(View.VISIBLE);
            Log.i(TAG, "Start.io banner attached");
        } catch (RuntimeException | LinkageError failure) {
            Log.w(TAG, "Start.io banner could not be displayed", failure);
        }
    }

    private FrameLayout getSlot(Activity activity) {
        if (slot != null) return slot;
        ViewGroup host = activity.findViewById(android.R.id.content);
        if (host == null) return null;
        View content = host.getChildCount() > 0 ? host.getChildAt(0) : null;
        if (content == null) return null;

        if (content instanceof LinearLayout && "witcher_banner_host".equals(content.getTag())) {
            if (((LinearLayout) content).getChildCount() >= 2) {
                slot = (FrameLayout) ((LinearLayout) content).getChildAt(1);
                return slot;
            }
        }

        LinearLayout column = new LinearLayout(activity);
        column.setTag("witcher_banner_host");
        column.setOrientation(LinearLayout.VERTICAL);
        host.removeView(content);
        host.addView(column, new ViewGroup.LayoutParams(-1, -1));
        column.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));
        slot = new FrameLayout(activity);
        TypedValue background = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.windowBackground, background, true)) {
            if (background.resourceId != 0) slot.setBackgroundResource(background.resourceId);
            else if (background.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && background.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                slot.setBackgroundColor(background.data);
            }
        }
        slot.setVisibility(View.GONE);
        column.addView(slot, new LinearLayout.LayoutParams(-1, dp(activity, HEIGHT_DP)));
        return slot;
    }

    private void clearBanner() {
        generation++;
        requested = false;
        if (slot == null) return;
        slot.removeAllViews();
        slot.setVisibility(View.GONE);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    @Override public void onActivityCreated(Activity activity, Bundle savedState) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
    @Override public void onActivityDestroyed(Activity activity) {}
}
