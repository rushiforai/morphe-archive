package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;

import app.southstar21.extension.shared.settings.ValueSlider;

/** A number from {@link #min} to {@link #max}, picked with a pill slider. Not counted in "N on". */
public final class IntSetting extends Setting implements ValueSlider.Range {
    public interface Getter {
        int get();
    }

    public interface Setter {
        void set(int value);
    }

    public final int min, max;
    /** Shown after the value, e.g. "%" or "s"; null for none. */
    public final String unit;
    /** Stored while its slider moves (put into effect only once it's let go), for what shows it live. */
    public boolean live;
    private final int defaultValue;
    private final Getter getter;
    private final Setter setter;

    /** The number stored as {@code stored}, with its key and default, written through {@code setter}. */
    public IntSetting(Settings.StoredInt stored, String title, String summary, int min, int max, String unit,
                      Setter setter) {
        this(stored.key, title, summary, min, max, unit, stored.defaultValue, stored::get, setter);
    }

    public IntSetting(String key, String title, String summary, int min, int max, String unit, int defaultValue,
                      Getter getter, Setter setter) {
        super(key, title, summary);
        this.min = min;
        this.max = max;
        this.unit = unit;
        this.defaultValue = defaultValue;
        this.getter = getter;
        this.setter = setter;
        counts = false;
    }

    /** Stores each value while its slider moves, so what's drawn from it follows the finger. */
    public IntSetting live() {
        this.live = true;
        return this;
    }

    public int get() {
        return Math.max(min, Math.min(max, getter.get()));
    }

    public int getDefault() {
        return defaultValue;
    }

    public void set(int value, Activity activity) {
        put(Math.max(min, Math.min(max, value)), activity);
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
        setter.set((Integer) value);
    }

    @Override
    boolean on() {
        return get() != defaultValue;
    }

    /** {@code value} with its unit; a percent or degree sign goes straight after the number. */
    public String format(int value) {
        if (unit == null) return String.valueOf(value);
        boolean attached = "%".equals(unit) || unit.startsWith("°");
        return attached ? value + unit : value + " " + unit;
    }

    @Override
    public String valueText() {
        return format(get());
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public int min() {
        return min;
    }

    @Override
    public int max() {
        return max;
    }

    @Override
    public String unit() {
        return unit;
    }
}
