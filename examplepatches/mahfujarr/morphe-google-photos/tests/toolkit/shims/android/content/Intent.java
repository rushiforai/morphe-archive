package android.content;

import android.os.Parcelable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Intent implements Parcelable {
    public static final String ACTION_BATTERY_CHANGED = "android.intent.action.BATTERY_CHANGED";
    public static final String ACTION_SEND = "android.intent.action.SEND";
    public static final String ACTION_SEND_MULTIPLE = "android.intent.action.SEND_MULTIPLE";
    public static final String ACTION_CHOOSER = "android.intent.action.CHOOSER";

    public static final String EXTRA_TEXT = "android.intent.extra.TEXT";
    public static final String EXTRA_HTML_TEXT = "android.intent.extra.HTML_TEXT";
    public static final String EXTRA_STREAM = "android.intent.extra.STREAM";
    public static final String EXTRA_INTENT = "android.intent.extra.INTENT";
    public static final String EXTRA_INITIAL_INTENTS = "android.intent.extra.INITIAL_INTENTS";
    public static final String EXTRA_TITLE = "android.intent.extra.TITLE";

    public static final int FLAG_GRANT_READ_URI_PERMISSION = 1;

    private String action;
    private int flags;
    private ClipData clipData;
    private final Map<String, Integer> intExtras = new HashMap<>();
    private final Map<String, Object> objExtras = new HashMap<>();

    public Intent() {}
    public Intent(String action) { this.action = action; }

    public Intent setAction(String action) { this.action = action; return this; }
    public String getAction() { return action; }

    public Intent addFlags(int f) { this.flags |= f; return this; }
    public int getFlags() { return flags; }

    public void setClipData(ClipData clip) { this.clipData = clip; }
    public ClipData getClipData() { return clipData; }

    public boolean hasExtra(String name) { return intExtras.containsKey(name) || objExtras.containsKey(name); }

    public Intent putExtra(String name, int value) { intExtras.put(name, value); return this; }
    public int getIntExtra(String name, int defaultValue) { Integer v = intExtras.get(name); return v != null ? v : defaultValue; }

    public Intent putExtra(String name, CharSequence value) { objExtras.put(name, value); return this; }
    public Intent putExtra(String name, String value) { objExtras.put(name, value); return this; }
    public Intent putExtra(String name, Parcelable value) { objExtras.put(name, value); return this; }
    public Intent putExtra(String name, Parcelable[] value) { objExtras.put(name, value); return this; }
    public Intent putParcelableArrayListExtra(String name, ArrayList<? extends Parcelable> value) { objExtras.put(name, value); return this; }

    public CharSequence getCharSequenceExtra(String name) {
        Object v = objExtras.get(name);
        return v instanceof CharSequence ? (CharSequence) v : null;
    }

    public String getStringExtra(String name) {
        Object v = objExtras.get(name);
        return v != null ? v.toString() : null;
    }

    @SuppressWarnings("unchecked")
    public <T extends Parcelable> T getParcelableExtra(String name) {
        Object v = objExtras.get(name);
        return v instanceof Parcelable ? (T) v : null;
    }

    public Parcelable[] getParcelableArrayExtra(String name) {
        Object v = objExtras.get(name);
        return v instanceof Parcelable[] ? (Parcelable[]) v : null;
    }

    @SuppressWarnings("unchecked")
    public <T extends Parcelable> ArrayList<T> getParcelableArrayListExtra(String name) {
        Object v = objExtras.get(name);
        return v instanceof ArrayList ? (ArrayList<T>) v : null;
    }

    public static Intent createChooser(Intent target, CharSequence title) {
        return createChooser(target, title, null);
    }

    public static Intent createChooser(Intent target, CharSequence title, IntentSender sender) {
        Intent chooser = new Intent(ACTION_CHOOSER);
        chooser.putExtra(EXTRA_INTENT, target);
        if (title != null) chooser.putExtra(EXTRA_TITLE, title);
        return chooser;
    }
}
