package com.google.firebase.analytics;

public final class FirebaseAnalytics {
    public static native FirebaseAnalytics getInstance(android.content.Context context);

    public native void setAnalyticsCollectionEnabled(boolean enabled);
}
