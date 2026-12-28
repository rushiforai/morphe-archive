package app.pebblepatches.extension.pebble;

import android.os.Bundle;

/**
 * An AppMessage dictionary in the Bundle format of PebbleKit Android 2:
 * each entry is stored as {@code "<key>_TYPE"} (type name) and {@code "<key>_VALUE"}.
 */
public final class PebbleDictionary {
    private static final String TYPE_SUFFIX = "_TYPE";
    private static final String VALUE_SUFFIX = "_VALUE";

    private final Bundle bundle;

    public PebbleDictionary() {
        this(new Bundle());
    }

    private PebbleDictionary(Bundle bundle) {
        this.bundle = bundle;
    }

    /**
     * Wraps a dictionary Bundle received from the Pebble app.
     */
    public static PebbleDictionary fromBundle(Bundle bundle) {
        return new PebbleDictionary(bundle == null ? new Bundle() : bundle);
    }

    public Bundle toBundle() {
        return bundle;
    }

    public PebbleDictionary copy() {
        return new PebbleDictionary(new Bundle(bundle));
    }

    public PebbleDictionary putUInt8(int key, int value) {
        return putNumber(key, "UInt8", value & 0xFF);
    }

    public PebbleDictionary putInt8(int key, int value) {
        return putNumber(key, "Int8", (byte) value);
    }

    public PebbleDictionary putUInt16(int key, int value) {
        return putNumber(key, "UInt16", value & 0xFFFF);
    }

    public PebbleDictionary putInt32(int key, int value) {
        return putNumber(key, "Int32", value);
    }

    public PebbleDictionary putText(int key, String value) {
        bundle.putString(key + TYPE_SUFFIX, "String");
        bundle.putString(key + VALUE_SUFFIX, value);
        return this;
    }

    public PebbleDictionary putBytes(int key, byte[] value) {
        bundle.putString(key + TYPE_SUFFIX, "ByteArray");
        bundle.putByteArray(key + VALUE_SUFFIX, value);
        return this;
    }

    public boolean contains(int key) {
        return bundle.containsKey(key + TYPE_SUFFIX);
    }

    /**
     * Returns a numeric entry of any integer type, or {@code fallback} if it is missing.
     */
    public long getNumber(int key, long fallback) {
        String type = bundle.getString(key + TYPE_SUFFIX);
        if (type == null || type.equals("String") || type.equals("ByteArray")) {
            return fallback;
        }
        return bundle.getLong(key + VALUE_SUFFIX, fallback);
    }

    public String getText(int key) {
        return bundle.getString(key + VALUE_SUFFIX);
    }

    public byte[] getBytes(int key) {
        return bundle.getByteArray(key + VALUE_SUFFIX);
    }

    private PebbleDictionary putNumber(int key, String type, long value) {
        bundle.putString(key + TYPE_SUFFIX, type);
        bundle.putLong(key + VALUE_SUFFIX, value);
        return this;
    }
}
