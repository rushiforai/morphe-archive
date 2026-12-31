package app.hushmessenger.extension;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finding a call's recording again (#443), under Find recordings in Calls and chats. Three ways in, each listing what
 * {@link CallRecordingIndex} knows:
 *
 * A call in the Calls list opens Messenger's call sheet, which hands itself over as its view is made. When a recording
 * was made during that call the sheet gets a Play recording button, and Call recordings when it's that person's other
 * calls that were recorded. A chat's details page is an activity of its own, so the screens Record calls already
 * watches see it come up, and it gets a Call recordings button for the chat in its intent. The chat list's long-press
 * menu gets a Call recordings row. A list opens in HushMessenger's own sheet; one recording plays in the phone's own
 * player, which reads it through a one-time grant.
 */
public final class CallRecordingLists {
    /** "HU" and a 9, after Add to folder. */
    static final int ROW_ID = 0x48550009;
    private static final String ROW_NAME = "hush_call_recordings";
    static final String PILL_TAG = "hush_call_recordings_pill";
    static final String THREAD_SETTINGS = "com.facebook.messaging.threadsettings2.activity.ThreadSettingsActivity";
    static final String THREAD_KEY = "com.facebook.messaging.model.threadkey.ThreadKey";
    static final String CALL_LOG = "com.facebook.rtc.tab.viewdata.calllogs.api.CallLog";
    /** The bundle key Messenger's call sheet keeps its call under. */
    static final String CALL_LOG_ARGUMENT = "callLog";

    /** Settings opened just for the list, and what it lists. */
    static final String OPEN_EXTRA = "hush_call_recordings";
    static final String IDS_EXTRA = "hush_call_recordings_ids";
    static final String NAMES_EXTRA = "hush_call_recordings_names";
    static final String TITLE_EXTRA = "hush_call_recordings_title";
    static final String FROM_EXTRA = "hush_call_recordings_from";
    static final String UNTIL_EXTRA = "hush_call_recordings_until";

    private static final Pattern TIME = Pattern.compile("callTime=(\\d+)");
    private static final Pattern LENGTH = Pattern.compile("callDuration=(\\d+)");
    private static final Pattern KEY = Pattern.compile("threadKey=([A-Z_0-9]+(?::-?\\d+)+)");
    private static final Pattern TITLE = Pattern.compile("itemTitle=(.*?), itemSubtitle=");
    private static final Pattern PLAIN_NAME = Pattern.compile("threadNameWithoutNickname=(.*)\\)$");
    private static final Pattern NUMBER = Pattern.compile("\\d{5,}");

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** Reading the saved recordings, off Messenger's thread. Tests run it in place. */
    static volatile Executor worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "HushCallRecordings");
        thread.setDaemon(true);
        return thread;
    });

    private CallRecordingLists() {}

    /** Whether the lists show at all: Record calls on and Find recordings in Calls and chats on under it. */
    static boolean on() {
        return Settings.preferences != null && Settings.wouldUse(CallRecording.KEY) && Settings.preferences.getBoolean(CallRecordings.LISTS, false);
    }

    /** One call from the Calls list: when it started, how long it ran, and who it was with. */
    static final class Call {
        final long start, millis;
        final List<String> keys = new ArrayList<>();
        final List<String> names = new ArrayList<>();

        Call(long start, long millis) {
            this.start = start;
            this.millis = millis;
        }

        /** Read off the call's own text, which names each part, so it reads the same whatever its fields are called. */
        static Call parse(String text) {
            if (text == null) return null;
            Matcher time = TIME.matcher(text);
            if (!time.find()) return null;
            Matcher length = LENGTH.matcher(text);
            Call call = new Call(Long.parseLong(time.group(1)), length.find() ? Long.parseLong(length.group(1)) : 0);
            Matcher key = KEY.matcher(text);
            if (key.find()) call.keys.add(key.group(1));
            for (Pattern name : new Pattern[] {TITLE, PLAIN_NAME}) {
                Matcher found = name.matcher(text);
                String named = found.find() ? found.group(1).trim() : "";
                if (!named.isEmpty() && !"null".equals(named) && !call.names.contains(named)) call.names.add(named);
            }
            return call;
        }
    }

    /**
     * The ids that stand for one person or chat in [keys], like ONE_TO_ONE:123:456: each key's first number, and its
     * others unless they're this account's own [self]. With no account known, only the first, since a one-to-one key
     * carries this account too and would match every chat.
     */
    static Set<String> personIds(Collection<String> keys, String self) {
        Set<String> found = new LinkedHashSet<>();
        for (String key : keys) {
            if (key == null) continue;
            Matcher number = NUMBER.matcher(key);
            boolean first = true;
            while (number.find()) {
                String id = number.group();
                if (!id.equals(self) && (first || self != null)) found.add(id);
                first = false;
            }
        }
        return found;
    }

    /** This account's id, from the database Messenger keeps for it. Null when it can't tell. */
    static String self(Context context) {
        try {
            File folder = context.getDatabasePath(ChatHiding.KEY).getParentFile();
            return folder == null ? null : LocalSearchStore.currentUser(folder);
        } catch (RuntimeException unknown) {
            return null;
        }
    }

    // ---- The Calls list's call sheet ----

    /** Messenger's call sheet, as its view is made (#443). The sheet builds its rows in the same pass, so this waits for it. */
    public static void callSheet(Object sheet, View view) {
        try {
            if (sheet == null || view == null || !on()) return;
            MAIN.post(() -> {
                try {
                    dressSheet(sheet, view);
                } catch (Throwable error) {
                    Settings.hookFailed(CallRecording.KEY, "Can't show the call's recording", error);
                }
            });
        } catch (Throwable error) {
            Settings.hookFailed(CallRecording.KEY, "Can't show the call's recording", error);
        }
    }

    static void dressSheet(Object sheet, View root) throws ReflectiveOperationException {
        Context context = root.getContext();
        removePill(root);
        Object log = callLogOf(sheet);
        Call call = log == null ? null : Call.parse(String.valueOf(log));
        if (call == null) return;
        collectKeys(log, call.keys);
        String self = self(context);
        Set<String> ids = personIds(call.keys, self);
        List<CallRecordingIndex.Entry> all = CallRecordingIndex.all(context);
        List<CallRecordingIndex.Entry> during = CallRecordingIndex.forCall(all, call.start, call.millis);
        // The Calls list knows whose call this was, which an outgoing call's recording didn't, so its chat goes with it.
        if (!ids.isEmpty()) for (CallRecordingIndex.Entry entry : during)
            if (entry.chat.isEmpty()) CallRecordingIndex.learnChat(context, entry.uri, ids.iterator().next());
        List<CallRecordingIndex.Entry> theirs = CallRecordingIndex.forPerson(CallRecordingIndex.all(context), ids, call.names);
        if (during.isEmpty() && theirs.isEmpty()) return;
        SettingsText text = new SettingsText(context);
        String title = call.names.isEmpty() ? null : call.names.get(0);
        View pill;
        if (during.size() == 1) {
            CallRecordingIndex.Entry only = during.get(0);
            pill = pill(context, text.get("call_recording_play"), tapped -> play(tapped.getContext(), only));
        } else if (!during.isEmpty()) {
            pill = pill(context, text.get("call_recording_list_count", during.size()),
                tapped -> open(tapped.getContext(), ids, call.names, title, call.start, call.start + call.millis));
        } else {
            pill = pill(context, text.get("call_recording_list_count", theirs.size()),
                tapped -> open(tapped.getContext(), ids, call.names, title, 0, 0));
        }
        if (place(root, pill)) Settings.enabled(CallRecording.KEY);
    }

    /** The call the sheet is for: its own field once it has read it, or the argument it reads it from. */
    static Object callLogOf(Object sheet) throws IllegalAccessException {
        for (Class<?> type = sheet.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !CALL_LOG.equals(field.getType().getName())) continue;
                field.setAccessible(true);
                Object log = field.get(sheet);
                if (log != null) return log;
            }
        }
        Bundle arguments = arguments(sheet);
        if (arguments == null) return null;
        arguments.setClassLoader(sheet.getClass().getClassLoader());
        @SuppressWarnings("deprecation") Object log = arguments.get(CALL_LOG_ARGUMENT);
        return log != null && CALL_LOG.equals(log.getClass().getName()) ? log : null;
    }

    /** A fragment's arguments, from the field androidx keeps them in. */
    private static Bundle arguments(Object fragment) throws IllegalAccessException {
        for (Class<?> type = fragment.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != Bundle.class || !"mArguments".equals(field.getName())) continue;
                field.setAccessible(true);
                return (Bundle) field.get(fragment);
            }
        }
        return null;
    }

    /** The chat keys and person ids [holder] carries in fields of its own: every ThreadKey, and every boxed Long id. */
    static void collectKeys(Object holder, List<String> keys) throws IllegalAccessException {
        for (Field field : holder.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            String type = field.getType().getName();
            if (!THREAD_KEY.equals(type) && field.getType() != Long.class) continue;
            field.setAccessible(true);
            Object value = field.get(holder);
            if (value instanceof Long && (Long) value <= 0) continue;
            if (value != null && !keys.contains(String.valueOf(value))) keys.add(String.valueOf(value));
        }
    }

    // ---- A chat's details page ----

    /** A screen coming up, which Record calls already watches. Only the chat details page gets anything. */
    static void screen(Activity activity) {
        try {
            if (activity == null || !THREAD_SETTINGS.equals(activity.getClass().getName())) return;
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;
            removePill(content);
            if (!on()) return;
            List<String> keys = threadKeysIn(activity.getIntent(), activity.getClassLoader());
            Set<String> ids = personIds(keys, self(activity));
            if (ids.isEmpty()) return;
            List<CallRecordingIndex.Entry> theirs = CallRecordingIndex.forPerson(CallRecordingIndex.all(activity), ids, Collections.emptyList());
            if (theirs.isEmpty()) return;
            String title = theirs.get(0).name.isEmpty() ? null : theirs.get(0).name;
            List<String> names = title == null ? Collections.emptyList() : Collections.singletonList(title);
            View pill = pill(activity, new SettingsText(activity).get("call_recording_list_count", theirs.size()),
                tapped -> open(tapped.getContext(), ids, names, title, 0, 0));
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
            int margin = dp(activity, 16);
            params.setMargins(margin, margin, margin, margin + dp(activity, 48));
            ((FrameLayout) content).addView(pill, params);
            Settings.enabled(CallRecording.KEY);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(CallRecording.KEY, "Can't show the chat's recordings", error);
        }
    }

    /** Every chat key the details page's intent carries, on its own or inside the page's parameters. */
    static List<String> threadKeysIn(Intent intent, ClassLoader loader) throws IllegalAccessException {
        List<String> keys = new ArrayList<>();
        Bundle extras = intent == null ? null : intent.getExtras();
        if (extras == null) return keys;
        extras.setClassLoader(loader);
        for (String name : extras.keySet()) {
            @SuppressWarnings("deprecation") Object value = extras.get(name);
            if (value == null) continue;
            if (THREAD_KEY.equals(value.getClass().getName())) {
                keys.add(String.valueOf(value));
                continue;
            }
            if (!(value instanceof android.os.Parcelable) || value.getClass().getName().startsWith("android.")) continue;
            for (Field field : value.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !THREAD_KEY.equals(field.getType().getName())) continue;
                field.setAccessible(true);
                Object key = field.get(value);
                if (key != null) keys.add(String.valueOf(key));
            }
        }
        return keys;
    }

    // ---- The chat list's long-press menu ----

    /** Adds Call recordings to the chat's menu when that chat has any. */
    static void menuRow(ChatHiding.Route target, Object summary, ArrayList<Object> rows) {
        try {
            Context context = Settings.appContext;
            if (context == null || !on()) return;
            Person person = person(context, target, summary);
            if (CallRecordingIndex.forPerson(CallRecordingIndex.all(context), person.ids, person.names).isEmpty()) return;
            Object row = target.row(ROW_ID, ROW_NAME, new SettingsText(context).get("call_recording_list_row"), "MICROPHONE", "PHONE", "PLAY");
            if (row == null) return;
            ChatHiding.place(rows, row);
            Settings.enabled(CallRecording.KEY);
        } catch (Throwable error) {
            Settings.hookFailed(CallRecording.KEY, "Can't add Call recordings", error);
        }
    }

    /** Opens the list for the chat whose menu was tapped. */
    static void menuTapped(ChatHiding.Route target, Object menu) {
        try {
            Context context = Settings.appContext;
            if (context == null || target == null || !target.menu.isInstance(menu) || !on()) return;
            Object summary = target.menuSummary.get(menu);
            if (!target.summary.isInstance(summary)) return;
            Person person = person(context, target, summary);
            open(context, person.ids, person.names, person.names.isEmpty() ? null : person.names.get(0), 0, 0);
        } catch (Throwable error) {
            Settings.hookFailed(CallRecording.KEY, "Can't open the chat's recordings", error);
        }
    }

    /** Who a chat in the list is, as the recordings know people: its ids, and the names it goes by. */
    static final class Person {
        final Set<String> ids;
        final List<String> names = new ArrayList<>();

        Person(Set<String> ids) {
            this.ids = ids;
        }
    }

    private static Person person(Context context, ChatHiding.Route target, Object summary) throws IllegalAccessException {
        String self = self(context);
        List<String> keys = new ArrayList<>(Collections.singletonList(target.key(summary)));
        String[] other = target.other(summary, self);
        if (other != null) keys.add(other[0]);
        Person person = new Person(personIds(keys, self));
        String name = target.name(summary, self);
        if (name != null && !name.isEmpty()) person.names.add(name);
        if (other != null && !other[1].isEmpty() && !person.names.contains(other[1])) person.names.add(other[1]);
        return person;
    }

    // ---- Opening and playing ----

    /** Opens HushMessenger's list of the recordings for [ids] and [names], or of one call's when [from] is set. */
    static void open(Context context, Set<String> ids, List<String> names, String title, long from, long until) {
        try {
            context.startActivity(HostScreens.sheetIntentFor(context).putExtra(OPEN_EXTRA, true)
                .putExtra(IDS_EXTRA, ids.toArray(new String[0])).putExtra(NAMES_EXTRA, names.toArray(new String[0]))
                .putExtra(TITLE_EXTRA, title).putExtra(FROM_EXTRA, from).putExtra(UNTIL_EXTRA, until));
        } catch (RuntimeException refused) {
            Settings.hookFailedPrivately(CallRecording.KEY, "Couldn't open the recordings", refused);
        }
    }

    /** Plays one recording in the phone's own player, or says why it can't. */
    static void play(Context context, CallRecordingIndex.Entry entry) {
        SettingsText text = new SettingsText(context);
        if (!CallRecordingIndex.exists(context, entry)) {
            CallRecordingIndex.remove(context, entry.uri);
            Toast.makeText(context, text.get("call_recording_list_gone"), Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            context.startActivity(CallRecordings.play(entry.address(), entry.mime()));
        } catch (ActivityNotFoundException | SecurityException noPlayer) {
            Toast.makeText(context, text.get("call_recording_list_cant_open"), Toast.LENGTH_SHORT).show();
        }
    }

    /** Fills the list from the recordings already saved, the first time, and drops the ones whose files have gone. */
    static void tidyUp(Context context, Runnable done) {
        worker.execute(() -> {
            try {
                CallRecordingIndex.fillFromSaved(context);
                for (CallRecordingIndex.Entry entry : CallRecordingIndex.all(context))
                    if (!CallRecordingIndex.exists(context, entry)) CallRecordingIndex.remove(context, entry.uri);
            } catch (RuntimeException | LinkageError error) {
                Settings.hookFailedPrivately(CallRecording.KEY, "Couldn't look over the recordings", error);
            }
            if (done != null) MAIN.post(done);
        });
    }

    // ---- The button ----

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    /** A blue pill with a play mark, which reads the same on Messenger's light and dark sheets. */
    static TextView pill(Context context, String label, View.OnClickListener tap) {
        TextView pill = new TextView(context);
        pill.setTag(PILL_TAG);
        pill.setText(label);
        pill.setContentDescription(label);
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setMinHeight(dp(context, 48));
        pill.setPadding(dp(context, 18), dp(context, 8), dp(context, 20), dp(context, 8));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0xFF0866FF);
        shape.setCornerRadius(dp(context, 24));
        pill.setBackground(shape);
        Drawable mark = context.getDrawable(android.R.drawable.ic_media_play);
        if (mark != null) {
            mark = mark.mutate();
            mark.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
            pill.setCompoundDrawablesRelativeWithIntrinsicBounds(mark, null, null, null);
            pill.setCompoundDrawablePadding(dp(context, 6));
        }
        pill.setFocusable(true);
        pill.setClickable(true);
        pill.setOnClickListener(tap);
        return pill;
    }

    /**
     * Puts the pill in the sheet: in its column above the call's rows, which the sheet's own layout keeps a column
     * with the rows in its last place, or at the foot of a sheet laid out any other way. False when neither is there.
     */
    static boolean place(View root, View pill) {
        LinearLayout column = firstColumn(root);
        int margin = dp(root.getContext(), 8);
        if (column != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
            params.gravity = Gravity.CENTER_HORIZONTAL;
            params.setMargins(margin, margin, margin, margin);
            column.addView(pill, column.getChildCount() - 1, params);
            return true;
        }
        if (root instanceof FrameLayout) {
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            params.setMargins(margin, margin, margin, margin * 2);
            ((FrameLayout) root).addView(pill, params);
            return true;
        }
        return false;
    }

    /** The first column of two or more views under [root], breadth first. */
    private static LinearLayout firstColumn(View root) {
        Deque<View> left = new ArrayDeque<>(Collections.singletonList(root));
        while (!left.isEmpty()) {
            View view = left.poll();
            if (view instanceof LinearLayout && ((LinearLayout) view).getOrientation() == LinearLayout.VERTICAL
                && ((LinearLayout) view).getChildCount() >= 2) return (LinearLayout) view;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) left.add(group.getChildAt(i));
            }
        }
        return null;
    }

    /** Takes off a pill an earlier pass put under [root]. */
    static void removePill(View root) {
        View old;
        while ((old = root.findViewWithTag(PILL_TAG)) != null && old.getParent() instanceof ViewGroup)
            ((ViewGroup) old.getParent()).removeView(old);
    }

    /** The names a list is for, without blanks or repeats. */
    static List<String> names(String[] given) {
        Set<String> kept = new LinkedHashSet<>();
        if (given != null) for (String name : Arrays.asList(given)) if (name != null && !name.trim().isEmpty()) kept.add(name.trim());
        return new ArrayList<>(kept);
    }
}
