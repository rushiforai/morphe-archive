package app.yamako.ads;

import android.app.Activity;
import android.os.Bundle;

import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnPaidEventListener;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.ResponseInfo;
import com.google.android.gms.ads.rewarded.OnAdMetadataChangedListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.ServerSideVerificationOptions;

/** AdMob ads that close as soon as they are shown. */
final class FakeAdMob {
    private FakeAdMob() {}

    static final RewardItem REWARD = new RewardItem() {
        @Override public int getAmount() { return Ads.rewardAmount(); }
        @Override public String getType() { return "reward"; }
    };

    static void play(FullScreenContentCallback callback, OnUserEarnedRewardListener listener) {
        Ads.post(() -> {
            if (callback != null) {
                callback.onAdShowedFullScreenContent();
                callback.onAdImpression();
            }
            if (listener != null) listener.onUserEarnedReward(REWARD);
            if (callback != null) callback.onAdDismissedFullScreenContent();
        });
    }

    static final class Interstitial extends com.google.android.gms.ads.interstitial.InterstitialAd {
        private FullScreenContentCallback callback;
        private OnPaidEventListener paid;

        @Override public String getAdUnitId() { return ""; }
        @Override public FullScreenContentCallback getFullScreenContentCallback() { return callback; }
        @Override public OnPaidEventListener getOnPaidEventListener() { return paid; }
        @Override public ResponseInfo getResponseInfo() { return null; }
        @Override public void setFullScreenContentCallback(FullScreenContentCallback c) { callback = c; }
        @Override public void setImmersiveMode(boolean immersive) {}
        @Override public void setOnPaidEventListener(OnPaidEventListener l) { paid = l; }
        @Override public void show(Activity activity) { play(callback, null); }
    }

    static final class AppOpen extends com.google.android.gms.ads.appopen.AppOpenAd {
        private FullScreenContentCallback callback;
        private OnPaidEventListener paid;

        @Override public String getAdUnitId() { return ""; }
        @Override public FullScreenContentCallback getFullScreenContentCallback() { return callback; }
        @Override public OnPaidEventListener getOnPaidEventListener() { return paid; }
        @Override public ResponseInfo getResponseInfo() { return null; }
        @Override public void setFullScreenContentCallback(FullScreenContentCallback c) { callback = c; }
        @Override public void setImmersiveMode(boolean immersive) {}
        @Override public void setOnPaidEventListener(OnPaidEventListener l) { paid = l; }
        @Override public void show(Activity activity) { play(callback, null); }
    }

    static final class Rewarded extends com.google.android.gms.ads.rewarded.RewardedAd {
        private FullScreenContentCallback callback;
        private OnPaidEventListener paid;
        private OnAdMetadataChangedListener metadata;

        @Override public Bundle getAdMetadata() { return new Bundle(); }
        @Override public String getAdUnitId() { return ""; }
        @Override public FullScreenContentCallback getFullScreenContentCallback() { return callback; }
        @Override public OnAdMetadataChangedListener getOnAdMetadataChangedListener() { return metadata; }
        @Override public OnPaidEventListener getOnPaidEventListener() { return paid; }
        @Override public ResponseInfo getResponseInfo() { return null; }
        @Override public RewardItem getRewardItem() { return REWARD; }
        @Override public void setFullScreenContentCallback(FullScreenContentCallback c) { callback = c; }
        @Override public void setImmersiveMode(boolean immersive) {}
        @Override public void setOnAdMetadataChangedListener(OnAdMetadataChangedListener l) { metadata = l; }
        @Override public void setOnPaidEventListener(OnPaidEventListener l) { paid = l; }
        @Override public void setServerSideVerificationOptions(ServerSideVerificationOptions options) {}
        @Override public void show(Activity activity, OnUserEarnedRewardListener l) { play(callback, l); }
    }

    static final class RewardedInterstitial extends com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd {
        private FullScreenContentCallback callback;
        private OnPaidEventListener paid;
        private OnAdMetadataChangedListener metadata;

        @Override public Bundle getAdMetadata() { return new Bundle(); }
        @Override public String getAdUnitId() { return ""; }
        @Override public FullScreenContentCallback getFullScreenContentCallback() { return callback; }
        @Override public OnAdMetadataChangedListener getOnAdMetadataChangedListener() { return metadata; }
        @Override public OnPaidEventListener getOnPaidEventListener() { return paid; }
        @Override public ResponseInfo getResponseInfo() { return null; }
        @Override public RewardItem getRewardItem() { return REWARD; }
        @Override public void setFullScreenContentCallback(FullScreenContentCallback c) { callback = c; }
        @Override public void setImmersiveMode(boolean immersive) {}
        @Override public void setOnAdMetadataChangedListener(OnAdMetadataChangedListener l) { metadata = l; }
        @Override public void setOnPaidEventListener(OnPaidEventListener l) { paid = l; }
        @Override public void setServerSideVerificationOptions(ServerSideVerificationOptions options) {}
        @Override public void show(Activity activity, OnUserEarnedRewardListener l) { play(callback, l); }
    }
}
