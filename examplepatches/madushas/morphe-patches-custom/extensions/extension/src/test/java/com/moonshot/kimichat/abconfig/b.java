package com.moonshot.kimichat.abconfig;

/** JVM test double for Kimi's local-test AB setter (new {@code a} method). */
public final class b {
    public static String lastMethod;
    public static String lastKey;
    public static String lastValue;

    private b() {}

    public static void reset() {
        lastMethod = null;
        lastKey = null;
        lastValue = null;
    }

    public static void a(String key, String value) {
        lastMethod = "a";
        lastKey = key;
        lastValue = value;
    }

    public static void b(String key, String value) {
        lastMethod = "b";
        lastKey = key;
        lastValue = value;
    }
}
