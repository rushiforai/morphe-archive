package com.google.android.gms.ads.rewardedinterstitial;

import android.app.Activity;
import android.os.Bundle;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnPaidEventListener;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.ResponseInfo;
import com.google.android.gms.ads.rewarded.OnAdMetadataChangedListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.ServerSideVerificationOptions;

public abstract class RewardedInterstitialAd {
    public abstract Bundle getAdMetadata();
    public abstract String getAdUnitId();
    public abstract FullScreenContentCallback getFullScreenContentCallback();
    public abstract OnAdMetadataChangedListener getOnAdMetadataChangedListener();
    public abstract OnPaidEventListener getOnPaidEventListener();
    public abstract ResponseInfo getResponseInfo();
    public abstract RewardItem getRewardItem();
    public abstract void setFullScreenContentCallback(FullScreenContentCallback callback);
    public abstract void setImmersiveMode(boolean immersive);
    public abstract void setOnAdMetadataChangedListener(OnAdMetadataChangedListener listener);
    public abstract void setOnPaidEventListener(OnPaidEventListener listener);
    public abstract void setServerSideVerificationOptions(ServerSideVerificationOptions options);
    public abstract void show(Activity activity, OnUserEarnedRewardListener listener);
}
