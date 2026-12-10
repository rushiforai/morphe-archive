package com.xiaomi.micloudsdk.provider;

import android.content.ContentResolver;

import java.util.concurrent.ConcurrentHashMap;

/** Process-local stand-in for the Mi Cloud settings provider (only "micloud_network_availability" is used). */
public final class MiCloudSettings {
    private MiCloudSettings() {}

    private static final ConcurrentHashMap<String, Integer> VALUES = new ConcurrentHashMap<>();

    public static boolean putInt(ContentResolver resolver, String name, int value) {
        VALUES.put(name, value);
        return true;
    }

    public static int getInt(ContentResolver resolver, String name, int defaultValue) {
        Integer value = VALUES.get(name);
        return value != null ? value : defaultValue;
    }
}
