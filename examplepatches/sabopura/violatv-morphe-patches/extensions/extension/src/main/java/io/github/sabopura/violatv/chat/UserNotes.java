package io.github.sabopura.violatv.chat;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature chat.user_notes. The viewer's own notes on people in the chat, kept in the feature's list in ViolaTV's
 * settings (one per line, "#11 alice: note"), where they can be read, changed or removed, and
 * which the settings' backup carries. Nothing is sent anywhere. The menu of a long-pressed live message (a row of
 * chat.message_menu) offers to add a note on its sender, or shows the note there to change. A note belongs to the
 * Twitch user ID across renames. Older name-only notes apply only to messages without an ID. Each row on screen of a
 * person with a note carries a small mark, drawn in the row's overlay so Twitch's text and layout stay as they are.
 * Off, the marks go from the rows on screen (also when a screen comes back from the settings) and the menu has no
 * row; the notes stay in the list. The list is read with limits, as it may be typed in the settings or come from a
 * backup: [MOST] notes, each no longer than [LONGEST]; the menu shows a note's first [SHOWN] characters. The note's
 * window opens only over a screen that is still there, and closes with it (turned, folded, made again).
 */
public final class UserNotes {
    private static final int FEATURE = Features.CHAT_USER_NOTES;
    private static final int LIST = Features.LIST_CHAT_USER_NOTES_NOTES;
    /** The longest note the window takes, and the list is read with. */
    static final int LONGEST = 200;
    /** The most notes the list is read with; saving one more drops the oldest. */
    static final int MOST = 1000;
    /** The longest name a line is read with (Twitch's are 25 at most). */
    static final int LONGEST_NAME = 50;
    /** How much of a note the menu's row shows, in characters. */
    static final int SHOWN = 40;
    /** The mark's colour, an amber that reads on Twitch's dark and light chats alike. */
    static final int MARK = 0xFFFFB31A;
    static final int LIGHT_TEXT = 0xFFEFEFF1, DARK_TEXT = 0xFF0E0E10, DARK_CARD = 0xFF1F1F23, LIGHT_CARD = 0xFFFFFFFF;

    static final Map<View, MessageMenu.Seen> ROWS = new WeakHashMap<>();
    /** The mark in each row's overlay, by the row's view. */
    static final Map<View, Mark> MARKS = new WeakHashMap<>();
    /** The list last read and its notes by #ID or lower-case name. */
    private static String[] read;
    private static Map<String, String> notes = Collections.emptyMap();
    /** Saves the list's new text (tests hand in their own). */
    static BiConsumer<Context, String> saver = (context, text) -> Settings.keep(context, LIST, text);
    /** Makes the note's window (tests hand in their own). */
    static java.util.function.Function<Context, Dialog> dialogs = Dialog::new;
    static boolean watching;
    /** The note's window open now, to close with its screen. */
    static WeakReference<Editor> open = new WeakReference<>(null);

    private UserNotes() {
    }

    /** Shared hook (chat.message_menu, after Twitch bound [row]): notes who the row is from and marks it if they have a note. */
    static void bound(View row, MessageMenu.Seen seen) {
        try {
            watch(row.getContext().getApplicationContext());
            if (seen == null || !validLogin(seen.login)) ROWS.remove(row);
            else ROWS.put(row, seen);
            mark(row);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Gives [row] its mark while on and its sender has a note, or takes the mark away. */
    static void mark(View row) {
        MessageMenu.Seen who = ROWS.get(row);
        boolean wanted = on() && who != null && noteOf(who) != null;
        Mark mark = MARKS.get(row);
        if (wanted && mark == null) {
            mark = new Mark(row);
            MARKS.put(row, mark);
            row.getOverlay().add(mark);
        } else if (!wanted && mark != null) {
            MARKS.remove(row);
            row.getOverlay().remove(mark);
            return;
        }
        if (mark != null) mark.place();
    }

    /** Marks the rows on screen again, as the switch and the notes say now. On the main thread. */
    static void refresh() {
        for (View row : new ArrayList<>(ROWS.keySet())) mark(row);
    }

    /** The menu's row for [seen]: add a note on its sender, or theirs to change; none while off or for no sender. */
    static List<MessageMenu.Row> rows(MessageMenu.Seen seen, Context context) {
        if (!on() || !validLogin(seen.login)) return new ArrayList<>();
        boolean japanese = Translate.japanese();
        String note = noteOf(seen);
        String text = note == null ? (japanese ? "メモを付ける" : "Add a note") : (japanese ? "メモ：" : "Note: ") + shortened(note);
        return Collections.singletonList(new MessageMenu.Row(FEATURE, text, noteIcon(), () -> edit(context, seen, note)));
    }

    /** [note] as the menu's row shows it: its first [SHOWN] characters, then an ellipsis. */
    static String shortened(String note) {
        if (note.codePointCount(0, note.length()) <= SHOWN) return note;
        return note.substring(0, note.offsetByCodePoints(0, SHOWN)).trim() + "…";
    }

    /** Opens the sender's note over the screen of [context], while that screen is still there. */
    static void edit(Context context, MessageMenu.Seen sender, String note) {
        Activity screen = screenOf(context);
        if (screen == null || screen.isFinishing() || screen.isDestroyed()) return;
        Editor shown = open.get();
        if (shown != null) shown.dialog.dismiss();
        Editor editor = new Editor(context, sender, note);
        editor.dialog.show();
        open = new WeakReference<>(editor);
    }

    /** The screen [context] belongs to, or null. */
    static Activity screenOf(Context context) {
        for (int depth = 0; context != null && depth < 16; depth++) {
            if (context instanceof Activity) return (Activity) context;
            context = context instanceof ContextWrapper ? ((ContextWrapper) context).getBaseContext() : null;
        }
        return null;
    }

    private static boolean validLogin(String login) {
        if (login == null || login.isEmpty() || login.length() > LONGEST_NAME) return false;
        for (int i = 0; i < login.length(); i++) {
            char c = login.charAt(i);
            if (c != '_' && !(c >= 'a' && c <= 'z') && !(c >= 'A' && c <= 'Z') && !(c >= '0' && c <= '9')) return false;
        }
        return true;
    }

    private static String owner(MessageMenu.Seen sender) {
        return sender.userId == null ? key(sender.login) : "#" + sender.userId;
    }

    private static String alias(MessageMenu.Seen sender) {
        return sender.userId == null ? key(sender.name) : "";
    }

    static String noteOf(MessageMenu.Seen sender) {
        Map<String, String> all = notes();
        String note = all.get(owner(sender));
        return note == null ? all.get(alias(sender)) : note;
    }

    /** [name] as the list's names are kept, trimmed and in lower case; "" for none. */
    static String key(String name) {
        if (name != null && name.indexOf('#') >= 0) return "";
        return Settings.trim(name).toLowerCase(Locale.ROOT);
    }

    /**
     * The notes in the list, by the owner of each line (its first wins), [MOST] at most; lines without a
     * name or a note are left out.
     */
    static Map<String, String> notes() {
        String[] words = Settings.words(LIST);
        if (words != read) {
            Map<String, String> parsed = new HashMap<>();
            for (String line : words) {
                if (parsed.size() >= MOST) break;
                String[] parts = split(line);
                if (parts != null && !parsed.containsKey(parts[0])) parsed.put(parts[0], parts[1]);
            }
            notes = parsed;
            read = words;
        }
        return notes;
    }

    /**
     * A line as {#ID or lower-case name, note}, or null when it has no name (or one longer than [LONGEST_NAME])
     * or no note; the note is cut to [LONGEST]. The name ends at the first colon, a full-width one too, as a Japanese
     * keyboard types it.
     */
    static String[] split(String line) {
        if (line == null) return null;
        int ascii = line.indexOf(':');
        int wide = line.indexOf('：');
        int colon = ascii < 0 ? wide : wide < 0 ? ascii : Math.min(ascii, wide);
        if (colon <= 0) return null;
        String name = Settings.trim(line.substring(0, colon));
        if (name.startsWith("#")) {
            int space = name.indexOf(' ');
            if (space < 2 || space > 1 + MessageMenu.MAX_USER_ID_DIGITS || MessageMenu.userId(name.substring(1, space)) == null
                    || !validLogin(name.substring(space + 1))) return null;
            name = name.substring(0, space);
        } else {
            name = key(name);
        }
        String note = clean(line.substring(colon + 1));
        return name.isEmpty() || name.length() > LONGEST_NAME || note.isEmpty() ? null : new String[] {name, note};
    }

    /**
     * Removes the sender's previous lines and appends the new note unless it is empty.
     * When there are more than [MOST] notes, the oldest go so the new one is read.
     */
    static String with(String[] lines, MessageMenu.Seen sender, String note) {
        String own = owner(sender);
        String shown = alias(sender);
        String kept = clean(note);
        List<String> left = new ArrayList<>();
        int noted = 0;
        for (String line : lines) {
            String[] parts = split(line);
            if (parts != null && (parts[0].equals(own) || parts[0].equals(shown))) continue;
            left.add(line);
            if (parts != null) noted++;
        }
        StringBuilder out = new StringBuilder();
        int over = noted + (kept.isEmpty() ? 0 : 1) - MOST;
        for (String line : left) {
            if (over > 0 && split(line) != null) {
                over--;
                continue;
            }
            out.append(line).append('\n');
        }
        if (!kept.isEmpty()) {
            if (sender.userId != null) out.append(own).append(' ');
            out.append(sender.login.trim()).append(": ").append(kept).append('\n');
        }
        return out.toString();
    }

    /** [note] on one line, trimmed, no longer than [LONGEST]. */
    static String clean(String note) {
        String one = Settings.oneSpace(note);
        return one.length() > LONGEST ? Settings.trim(ChatText.cut(one, LONGEST)) : one;
    }

    /** Saves [note] on the sender (empty: none) and marks the rows on screen again. */
    static void save(Context context, MessageMenu.Seen sender, String note) {
        saver.accept(context, with(Settings.words(LIST), sender, note));
        refresh();
    }

    /** Watches the screens of the app [app], once: the settings, where the switch and the list are, are a screen of their own. */
    static void watch(Context app) {
        if (watching || !(app instanceof Application)) return;
        watching = true;
        ((Application) app).registerActivityLifecycleCallbacks(new Screens());
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the resource ID of Twitch's pencil icon. */
    static int noteIcon() {
        return 0;
    }

    /** The small mark of a row whose sender has a note: a dot by the row's top right corner, under nothing of Twitch's. */
    static final class Mark extends Drawable {
        /** Its row, held weakly: the marks are kept by their rows, weakly, and a mark holding its row would keep it. */
        private final WeakReference<View> row;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Mark(View row) {
            this.row = new WeakReference<>(row);
            paint.setColor(MARK);
        }

        /** Sizes the mark to its row as it is now (a row just made is laid out after it is bound; the dot follows its width as drawn). */
        void place() {
            View shown = row.get();
            if (shown != null) setBounds(0, 0, shown.getWidth(), shown.getHeight());
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            View row = this.row.get();
            if (row == null) return;
            float density = row.getResources().getDisplayMetrics().density;
            float radius = 3f * density;
            canvas.drawCircle(row.getWidth() - 6f * density, row.getPaddingTop() + 9f * density, radius, paint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** The window to write a note on one person: its title, the field, and Save, Remove (for a note there is) and a cross. */
    static final class Editor {
        final Dialog dialog;
        final EditText field;
        final Context context;
        private final MessageMenu.Seen sender;

        Editor(Context context, MessageMenu.Seen sender, String note) {
            this.context = context;
            this.sender = sender;
            boolean japanese = Translate.japanese();
            boolean dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            int text = dark ? LIGHT_TEXT : DARK_TEXT;
            int dim = dark ? 0xFFADADB8 : 0xFF53535F;
            dialog = dialogs.apply(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            LinearLayout root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(dp(16), dp(12), dp(16), dp(12));
            GradientDrawable card = new GradientDrawable();
            card.setColor(dark ? DARK_CARD : LIGHT_CARD);
            card.setCornerRadius(dp(12));
            root.setBackground(card);
            TextView title = label(16, text);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            String login = sender.login, name = sender.name;
            String who = name == null || name.trim().isEmpty() ? login : name.trim();
            title.setText(japanese ? who + " のメモ" : "Note on " + who);
            root.addView(title);
            TextView hint = label(12, dim);
            hint.setText(japanese ? "この端末の中だけに置き、自分だけが見ます" : "Kept on this phone, for you alone");
            hint.setPadding(0, dp(2), 0, dp(4));
            root.addView(hint);
            field = new EditText(context);
            field.setSingleLine(true);
            field.setTextColor(text);
            field.setHintTextColor(dim);
            field.setHint(japanese ? "例：大会で会った人" : "Such as: met at the cup");
            field.setFilters(new InputFilter[] {new InputFilter.LengthFilter(LONGEST)});
            if (note != null) {
                field.setText(note);
                field.setSelection(field.length());
            }
            root.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout buttons = new LinearLayout(context);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            buttons.setPadding(0, dp(8), 0, 0);
            if (note != null) buttons.addView(button(japanese ? "消す" : "Remove", dim, () -> done("")));
            buttons.addView(button(japanese ? "やめる" : "Cancel", dim, dialog::dismiss));
            TextView save = button(japanese ? "保存" : "Save", MARK, () -> done(String.valueOf(field.getText())));
            save.setTypeface(Typeface.DEFAULT_BOLD);
            buttons.addView(save);
            root.addView(buttons, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.setContentView(root);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            }
            field.requestFocus();
        }

        /** Saves [note] (empty: removes it) and closes the window. */
        void done(String note) {
            save(context, sender, note);
            dialog.dismiss();
        }

        private TextView button(String said, int color, Runnable action) {
            TextView button = label(15, color);
            button.setText(said);
            button.setGravity(Gravity.CENTER);
            button.setPadding(dp(12), dp(8), dp(12), dp(8));
            button.setOnClickListener(view -> click(action));
            return button;
        }

        private TextView label(int sp, int color) {
            TextView label = new TextView(context);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            label.setTextColor(color);
            return label;
        }

        private int dp(float dp) {
            return Math.round(dp * context.getResources().getDisplayMetrics().density);
        }

        static void click(Runnable action) {
            try {
                action.run();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }
    }

    /**
     * A screen came back, maybe from the settings: the rows on screen get their marks as the switch and the list now
     * say. A screen going (turned, folded, closed) takes the note's window over it along, before Android would find it
     * left behind.
     */
    static final class Screens implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            try {
                refresh();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        @Override public void onActivityCreated(Activity activity, Bundle saved) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityPaused(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle out) { }
        @Override
        public void onActivityDestroyed(Activity activity) {
            try {
                Editor editor = open.get();
                if (editor == null || screenOf(editor.context) != activity) return;
                open = new WeakReference<>(null);
                editor.dialog.dismiss();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }
    }
}
