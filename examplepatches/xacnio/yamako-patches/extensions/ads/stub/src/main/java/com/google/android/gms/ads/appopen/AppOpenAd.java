package com.google.android.gms.ads.appopen;

import android.app.Activity;
import com.google.android.gms.ads.AdLoadCallback;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnPaidEventListener;
import com.google.android.gms.ads.ResponseInfo;

public abstract class AppOpenAd {
    public abstract String getAdUnitId();
    public abstract FullScreenContentCallback getFullScreenContentCallback();
    public abstract OnPaidEventListener getOnPaidEventListener();
    public abstract ResponseInfo getResponseInfo();
    public abstract void setFullScreenContentCallback(FullScreenContentCallback callback);
    public abstract void setImmersiveMode(boolean immersive);
    public abstract void setOnPaidEventListener(OnPaidEventListener listener);
    public abstract void show(Activity activity);
    public abstract static class AppOpenAdLoadCallback extends AdLoadCallback<AppOpenAd> {}
}
