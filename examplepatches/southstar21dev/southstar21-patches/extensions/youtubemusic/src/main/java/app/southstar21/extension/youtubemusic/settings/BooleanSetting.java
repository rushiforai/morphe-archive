package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;

/** A switch, read and written through {@link Settings}. */
public final class BooleanSetting extends Setting {
    public interface Getter {
        boolean get();
    }

    public interface Setter {
        void set(boolean value);
    }

    private final boolean defaultValue;
    private final Getter getter;
    private final Setter setter;

    /**
     * @param defaultValue what {@link Settings} falls back to for {@code key}: it must match, as
     *                     the reset and the "changed" dot go by it
     */
    public BooleanSetting(String key, String title, String summary, boolean defaultValue, Getter getter,
                          Setter setter) {
        super(key, title, summary);
        this.defaultValue = defaultValue;
        this.getter = getter;
        this.setter = setter;
    }

    public boolean get() {
        return getter.get();
    }

    public boolean getDefault() {
        return defaultValue;
    }

    /** Stores it and puts it into effect. */
    public void set(boolean value, Activity activity) {
        put(value, activity);
    }

    @Override
    public Object value() {
        return get();
    }

    @Override
    public Object defaultValue() {
        return defaultValue;
    }

    @Override
    void store(Object value) {
        setter.set((Boolean) value);
    }

    @Override
    boolean on() {
        return get();
    }

    @Override
    public String valueText() {
        return get() ? "On" : "Off";
    }
}
