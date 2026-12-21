package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;

/**
 * One of a few options, as words (a segmented control) or color swatches. Rows go by the
 * option's place in {@link #labels}; what's stored can differ (see {@link #stored}), so options
 * can be shown in an order of their own without touching the stored values.
 */
public final class ChoiceSetting extends Setting {
    public interface Getter {
        int get();
    }

    public interface Setter {
        void set(int value);
    }

    /** An option's swatch color, worked out when drawn (a color you pick changes). */
    public interface Colors {
        int color(int index);
    }

    public final String[] labels;
    /** The value stored for each option, in the order shown; null when it's the option's place. */
    public int[] stored;
    /** Swatch colors, or null for words. */
    public Colors colors;
    private final int defaultValue;
    private final Getter getter;
    private final Setter setter;
    /** The stored value that counts as off for "N on"; the default unless set. */
    private Integer off;

    /** The choice stored as {@code stored}, with its key and default. */
    public ChoiceSetting(Settings.StoredInt stored, String title, String summary, String[] labels) {
        this(stored.key, title, summary, labels, stored.defaultValue, stored::get, stored::set);
    }

    /**
     * For a choice {@link Settings} keeps another way, e.g. as a switch.
     *
     * @param defaultValue the stored value {@link Settings} falls back to for {@code key}
     */
    public ChoiceSetting(String key, String title, String summary, String[] labels, int defaultValue, Getter getter,
                         Setter setter) {
        super(key, title, summary);
        this.labels = labels;
        this.defaultValue = defaultValue;
        this.getter = getter;
        this.setter = setter;
    }

    /** Shows the options in their own order: {@code stored[i]} is what option {@code i} stores. */
    public ChoiceSetting order(int[] stored) {
        this.stored = stored;
        return this;
    }

    /** Shows the options as swatches of these colors. */
    public ChoiceSetting colors(Colors colors) {
        this.colors = colors;
        return this;
    }

    /** Counts as on for "N on" whenever it isn't {@code storedValue}, e.g. a seek that's Off. */
    public ChoiceSetting offAt(int storedValue) {
        this.off = storedValue;
        return this;
    }

    /** The chosen option's place in {@link #labels}. */
    public int get() {
        return indexOf(getter.get());
    }

    public int getDefault() {
        return indexOf(defaultValue);
    }

    /** Chooses option {@code index} and puts it into effect. */
    public void set(int index, Activity activity) {
        put(storedAt(index), activity);
    }

    private int storedAt(int index) {
        return stored == null ? index : stored[index];
    }

    private int indexOf(int storedValue) {
        if (stored == null) return storedValue >= 0 && storedValue < labels.length ? storedValue : indexOf(defaultValue);
        for (int i = 0; i < stored.length; i++) if (stored[i] == storedValue) return i;
        return 0;
    }

    @Override
    public Object value() {
        return getter.get();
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
        return getter.get() != (off != null ? off : defaultValue);
    }

    @Override
    public String valueText() {
        return labels[get()];
    }
}
