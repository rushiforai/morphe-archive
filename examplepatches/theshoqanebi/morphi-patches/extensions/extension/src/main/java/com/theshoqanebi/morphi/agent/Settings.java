package com.theshoqanebi.morphi.agent;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;

/** What was chosen when the app was patched, kept as manifest meta-data. */
final class Settings {
    static final String EXPLORER_PACKAGE = "com.theshoqanebi.app_data_explorer";

    final int port;
    final boolean writable;

    /** SHA-256 of Data Explorer's certificate; null if the app cannot be woken. */
    final String explorerCertificate;

    private Settings(int port, boolean writable, String explorerCertificate) {
        this.port = port;
        this.writable = writable;
        this.explorerCertificate = explorerCertificate;
    }

    /** Whether this is the build of Data Explorer that was chosen when the app was patched. */
    boolean isExplorer(Context context, String packageName) {
        if (!EXPLORER_PACKAGE.equals(packageName)) return false;
        if (explorerCertificate == null || !explorerCertificate.matches("[0-9a-f]{64}")) {
            return false;
        }
        byte[] certificate = new byte[32];
        for (int i = 0; i < certificate.length; i++) {
            certificate[i] =
                    (byte) Integer.parseInt(explorerCertificate.substring(2 * i, 2 * i + 2), 16);
        }
        return context.getPackageManager()
                .hasSigningCertificate(packageName, certificate, PackageManager.CERT_INPUT_SHA256);
    }

    static Settings read(Context context) throws PackageManager.NameNotFoundException {
        PackageManager packages = context.getPackageManager();
        Bundle provider =
                packages.getProviderInfo(
                                new ComponentName(context, AgentProvider.class),
                                PackageManager.GET_META_DATA)
                        .metaData;
        if (provider == null) provider = new Bundle();
        String certificate = null;
        try {
            Bundle activity =
                    packages.getActivityInfo(
                                    new ComponentName(context, WakeActivity.class),
                                    PackageManager.GET_META_DATA)
                            .metaData;
            if (activity != null) certificate = activity.getString("morphi.explorer");
        } catch (PackageManager.NameNotFoundException e) {
            // Patched while Data Explorer was not installed.
        }
        return new Settings(
                provider.getInt("morphi.port", 47800),
                provider.getBoolean("morphi.writable", false),
                certificate);
    }
}
