package app.hushmessenger.extension;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * #359: a + at the end of the story viewer's reaction row, for reacting with any emoji. Messenger sends a story
 * reaction as one emoji string (StorySendReactionMutation's reaction), and its row is built from a list of those strings
 * on the row view itself, each tap sending its own. So the + asks for an emoji, puts it in the row's list, has Messenger
 * rebuild the row the way it builds it for a new story, and taps the new emoji the way a finger does, so the reaction
 * goes out through Messenger's own path. The last few picks stay at the end of the row.
 *
 * <p>The patch calls {@link #populating} at the start of the row's own static fill, with Messenger's session and the
 * row, every time Messenger fills it.
 * Public, since the call comes from Messenger's own class in another package.
 */
public final class StoryReactions {
    static final String KEY = "story_reaction_pick";
    /** The picks kept for the row, newest first, one per line. */
    static final String PICKS = "story_reaction_picks";
    static final int MAX_PICKS = 6;
    /** The longest pick taken, in UTF-16 units: a family or flag sequence fits, a sentence doesn't. */
    static final int MAX_PICK_LENGTH = 16;
    static final String PLUS_TAG = "hush_story_reaction_plus";
    static final String TITLE = "story_reaction_pick_title";
    static final String HINT = "story_reaction_pick_hint";
    static final String SEND = "story_reaction_pick_send";
    static final String CANCEL = "story_reaction_pick_cancel";
    static final String BUTTON = "story_reaction_pick_button";
    static final String FAILED = "story_reaction_pick_failed";
    private static final String SESSION = "com.facebook.auth.usersession.FbUserSession";
    private static final String TAG = "HushMessenger";
    /** The row is filled before Messenger attaches it, and a detached view holds its posts until then, so posts go here. */
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<String> said = ConcurrentHashMap.newKeySet();
    /** The session Messenger last filled a row with, so the + can have the row filled again. */
    static WeakReference<Object> lastSession = new WeakReference<>(null);

    private StoryReactions() {}

    /** Messenger is about to fill [row]: the kept picks join its list, and the + goes on once it's drawn. Never throws. */
    public static void populating(Object session, Object row) {
        try {
            if (row == null || !Settings.enabled(KEY)) return;
            if (session != null) lastSession = new WeakReference<>(session);
            List<Object> list = emojiList(row);
            if (list != null) for (String pick : picks()) if (!list.contains(pick)) list.add(pick);
            if (row instanceof View) MAIN.post(() -> addPlus((View) row));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add to the story reactions", error);
        }
    }

    /** The kept picks, newest first. */
    static List<String> picks() {
        List<String> picks = new ArrayList<>();
        SharedPreferences prefs = Settings.preferences;
        String saved = prefs == null ? null : prefs.getString(PICKS, null);
        if (saved == null) return picks;
        for (String pick : saved.split("\n")) if (usable(pick) && !picks.contains(pick)) picks.add(pick);
        return picks;
    }

    /** [pick] first, then the older picks, at most MAX_PICKS. */
    static void keep(String pick) {
        if (Settings.preferences == null) return;
        List<String> picks = picks();
        picks.remove(pick);
        picks.add(0, pick);
        while (picks.size() > MAX_PICKS) picks.remove(picks.size() - 1);
        Settings.preferences.edit().putString(PICKS, String.join("\n", picks)).apply();
    }

    /**
     * What the box can send: something short with no spaces or letters and at least one character past plain ASCII,
     * like an emoji. Digits pass for the keycap emoji, which start with one.
     */
    static boolean usable(String pick) {
        if (pick == null || pick.isEmpty() || pick.length() > MAX_PICK_LENGTH) return false;
        boolean wide = false;
        for (int i = 0; i < pick.length(); ) {
            int c = pick.codePointAt(i);
            if (Character.isWhitespace(c) || Character.isLetter(c)) return false;
            if (c > 0x7F) wide = true;
            i += Character.charCount(c);
        }
        return wide;
    }

    /** The row's list of emoji strings: the one List of the one field whose class holds a List and a Set. */
    @SuppressWarnings("unchecked")
    static List<Object> emojiList(Object row) throws IllegalAccessException {
        List<Object> found = null;
        for (Field field : row.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive() || platform(field.getType().getName())) continue;
            field.setAccessible(true);
            Object holder = field.get(row);
            if (holder == null || platform(holder.getClass().getName())) continue;
            Object list = null;
            boolean set = false;
            int fields = 0;
            for (Field inner : holder.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(inner.getModifiers()) || inner.isSynthetic()) continue;
                fields++;
                if (inner.getType() == List.class) {
                    if (list != null) { list = null; set = false; break; }
                    inner.setAccessible(true);
                    list = inner.get(holder);
                } else if (inner.getType() == Set.class) set = true;
            }
            if (list instanceof List && set && fields == 2) {
                if (found != null) return null;
                found = (List<Object>) list;
            }
        }
        return found;
    }

    private static boolean platform(String name) {
        return name.startsWith("android.") || name.startsWith("java.") || name.startsWith("kotlin.");
    }

    /** The row's emoji-to-view map: its one Map field whose values are views. */
    static Map<?, ?> emojiViews(Object row) throws IllegalAccessException {
        for (Field field : row.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !Map.class.isAssignableFrom(field.getType())) continue;
            field.setAccessible(true);
            Object map = field.get(row);
            if (!(map instanceof Map) || ((Map<?, ?>) map).isEmpty()) continue;
            Collection<?> values = ((Map<?, ?>) map).values();
            if (values.iterator().next() instanceof View && ((Map<?, ?>) map).keySet().iterator().next() instanceof String) return (Map<?, ?>) map;
        }
        return null;
    }

    /** The row's own static fill, found by its parameters: Messenger's session, then the row. */
    static Method fill(Class<?> rowClass) {
        Method found = null;
        for (Method method : rowClass.getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (!Modifier.isStatic(method.getModifiers()) || method.getReturnType() != void.class || types.length != 2
                || types[1] != rowClass || !types[0].getName().equals(SESSION)) continue;
            if (found != null) return null;
            found = method;
        }
        return found;
    }

    /** Puts the + after the row's last emoji, once. */
    static void addPlus(View row) {
        try {
            if (!Settings.enabled(KEY)) return;
            Map<?, ?> views = emojiViews(row);
            if (views == null) return;
            ViewGroup strip = null;
            for (Object view : views.values()) {
                if (view instanceof View && ((View) view).getParent() instanceof ViewGroup) {
                    strip = (ViewGroup) ((View) view).getParent();
                    break;
                }
            }
            if (strip == null) return;
            View plus = strip.findViewWithTag(PLUS_TAG);
            if (plus != null && strip.indexOfChild(plus) == strip.getChildCount() - 1) return;
            if (plus != null) strip.removeView(plus);
            else plus = plus(row.getContext(), row);
            View sample = (View) views.values().iterator().next();
            ViewGroup.LayoutParams size = sample.getLayoutParams();
            strip.addView(plus, size == null ? new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                : copy(size));
            said("added a + to the story reactions");
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add to the story reactions", error);
        }
    }

    private static ViewGroup.LayoutParams copy(ViewGroup.LayoutParams size) {
        if (size instanceof LinearLayout.LayoutParams) return new LinearLayout.LayoutParams((LinearLayout.LayoutParams) size);
        if (size instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) size;
            ViewGroup.MarginLayoutParams copy = new ViewGroup.MarginLayoutParams(margins);
            copy.setMargins(margins.leftMargin, margins.topMargin, margins.rightMargin, margins.bottomMargin);
            return copy;
        }
        return new ViewGroup.LayoutParams(size);
    }

    private static TextView plus(Context context, View row) {
        TextView plus = new TextView(context);
        plus.setTag(PLUS_TAG);
        plus.setText("+");
        plus.setGravity(Gravity.CENTER);
        plus.setTextColor(0xFFFFFFFF);
        plus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0x33FFFFFF);
        plus.setBackground(circle);
        plus.setContentDescription(new SettingsText(context).get(BUTTON));
        plus.setOnClickListener(tapped -> ask(row));
        return plus;
    }

    /** Asks for an emoji over the story, and reacts with it. */
    static void ask(View row) {
        Context context = row.getContext();
        SettingsText words = new SettingsText(context);
        EditText box = new EditText(context);
        box.setHint(words.get(HINT));
        box.setSingleLine(true);
        box.setInputType(InputType.TYPE_CLASS_TEXT);
        box.setGravity(Gravity.CENTER);
        box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        AlertDialog dialog = new AlertDialog.Builder(context)
            .setTitle(words.get(TITLE))
            .setView(box)
            .setPositiveButton(words.get(SEND), (shown, which) -> react(row, box.getText().toString().trim()))
            .setNegativeButton(words.get(CANCEL), null)
            .create();
        ChatJump.showOverChat(dialog, context);
        if (dialog.getWindow() != null) dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            | WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        box.requestFocus();
    }

    /** Puts [pick] in the row, has Messenger fill the row again, and taps the pick's new emoji. */
    static void react(View row, String pick) {
        if (!usable(pick)) return;
        try {
            List<Object> list = emojiList(row);
            Method fill = fill(row.getClass());
            Object session = lastSession.get();
            if (list == null || fill == null || session == null) throw new IllegalStateException("the row's list, fill or session is gone");
            keep(pick);
            if (!list.contains(pick)) list.add(pick);
            fill.setAccessible(true);
            fill.invoke(null, session, row);
            MAIN.post(() -> tap(row, pick));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't react with that emoji", error);
            Toast.makeText(row.getContext(), new SettingsText(row.getContext()).get(FAILED), Toast.LENGTH_SHORT).show();
        }
    }

    static void tap(View row, String pick) {
        try {
            Map<?, ?> views = emojiViews(row);
            Object view = views == null ? null : views.get(pick);
            if (!(view instanceof View)) throw new IllegalStateException("no view for the pick in the row");
            ((View) view).performClick();
            said("reacted to a story with an emoji you picked");
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't react with that emoji", error);
            Toast.makeText(row.getContext(), new SettingsText(row.getContext()).get(FAILED), Toast.LENGTH_SHORT).show();
        }
    }

    private static void said(String what) {
        Settings.activeAt.put(KEY, System.currentTimeMillis());
        if (said.add(what)) Log.i(TAG, KEY + ": " + what);
    }

    /** Forgets what was said and the session, for the tests. */
    static void resetForTests() {
        said.clear();
        lastSession = new WeakReference<>(null);
    }
}
