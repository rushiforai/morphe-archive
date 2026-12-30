package app.southstar21.extension.youtubemusic.settings;

/**
 * A setting no plain row fits, like the order of the player's buttons: its value is whatever
 * {@link Settings} keeps (a list, say), and its row is built by its {@link Setting#row}. Search,
 * the reset and the undo handle it like any other.
 */
public final class CustomSetting extends Setting {
    public interface Getter {
        Object get();
    }

    public interface Setter {
        void set(Object value);
    }

    /** Its value in words, for search, e.g. "Your order". */
    public interface Words {
        String text();
    }

    private final Object defaultValue;
    private final Getter getter;
    private final Setter setter;
    private Condition on;
    private Words words;
    private Getter kept;
    private boolean canReset = true;

    public CustomSetting(String key, String title, String summary, Object defaultValue, Getter getter, Setter setter) {
        super(key, title, summary);
        this.defaultValue = defaultValue;
        this.getter = getter;
        this.setter = setter;
    }

    /** Counts as on for "N on" while {@code on} holds; never, unless set. */
    public CustomSetting onWhen(Condition on) {
        this.on = on;
        return this;
    }

    public CustomSetting words(Words words) {
        this.words = words;
        return this;
    }

    /** The setting only says how things are: its own Reset stays off. */
    public CustomSetting notResettable() {
        canReset = false;
        return this;
    }

    @Override
    public boolean canReset() {
        return canReset;
    }

    /** What the Undo after a reset hands the setter, when the value alone can't bring it back. */
    public CustomSetting undoWith(Getter kept) {
        this.kept = kept;
        return this;
    }

    @Override
    Object undoValue() {
        return kept != null ? kept.get() : value();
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
        setter.set(value);
    }

    @Override
    boolean on() {
        return on != null && on.test();
    }

    @Override
    public String valueText() {
        return words != null ? words.text() : null;
    }
}
