package dev.jason.gboardpatches.extension.advancedvoice;

import android.content.Context;
import android.content.pm.PackageManager;

public final class GboardSpeechServicesDetector {
    public static final String PACKAGE_NAME = "com.google.android.tts";
    private GboardSpeechServicesDetector() {}

    public static Status detect(Context ctx) {
        if (ctx == null) return Status.UNKNOWN;
        try {
            Context app = ctx.getApplicationContext();
            PackageManager pm = (app != null ? app : ctx).getPackageManager();
            if (pm == null) return Status.UNKNOWN;
            pm.getApplicationInfo(PACKAGE_NAME, 0);
            return Status.PRESENT;
        } catch (PackageManager.NameNotFoundException ignored) { return Status.ABSENT; }
        catch (Throwable ignored) { return Status.UNKNOWN; }
    }

    public enum Status { PRESENT, ABSENT, UNKNOWN }
}
