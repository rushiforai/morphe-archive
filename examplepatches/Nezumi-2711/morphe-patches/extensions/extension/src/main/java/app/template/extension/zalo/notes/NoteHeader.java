package app.template.extension.zalo.notes;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.template.extension.zalo.buglog.Hits;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * The note button in the chat screen's header: shown only while the conversation has a non-empty note, a
 * tap opens {@link NoteEditor}. It is one of Zalo's own {@code ChatViewActionBarButton}s added to the
 * header's trailing items, first among them, so Modern UI's header tints it like the others.
 *
 * <p>Hooks (both pass the ChatView, which is a ZaloViewNewActionBar with a {@code ZdsActionBar}): the end
 * of its onResume, which also covers coming back from the editor or from chat info after an edit, and the end
 * of the method that clears the trailing buttons before Zalo adds them again for a one-to-one chat.
 */
public final class NoteHeader {
    private NoteHeader() { }

    private static final String TAG = "NoteHeader";
    private static final String ACTION_BAR = "com.zing.zalo.zdesign.component.header.ZdsActionBar";
    private static final String HEADER_BUTTON = "com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton";
    private static final String CHAT_UID_EXTRA = "extra_chat_profile_uid";
    private static final String NOTE_ICON = "zds_ic_note_line_24";
    private static final String TITLE_ID = "actionbar_txtTitle";

    /** Hook after the ChatView's onResume called super. */
    public static void onChatResume(Object chatView) {
        sync(chatView);
    }

    /** Hook at the end of the ChatView method that removed the trailing header buttons. */
    public static void onButtonsReset(Object chatView) {
        sync(chatView);
    }

    /** The ChatView synced last: chat info and the editor open on top of it without resuming it afterwards. */
    private static java.lang.ref.WeakReference<Object> last = new java.lang.ref.WeakReference<>(null);

    /** Re-syncs the last chat screen's button, after the editor closed (main thread). */
    static void refreshLast() {
        Object chatView = last.get();
        if (chatView != null) sync(chatView);
    }

    /** Adds, keeps or removes the note button to match the conversation's note. Main thread. */
    private static void sync(Object chatView) {
        try {
            if (chatView != null) last = new java.lang.ref.WeakReference<>(chatView);
            Hits.conversationNotes();
            ViewGroup bar = actionBar(chatView);
            String uid = chatUid(chatView);
            if (bar == null || uid == null) return;
            Context context = bar.getContext();
            String key = ConversationNotes.keyFor(uid);
            View existing = bar.getTag(TAG_KEY) instanceof View ? (View) bar.getTag(TAG_KEY) : null;
            boolean wanted = key != null && ConversationNotes.has(context, key);
            if (!wanted) {
                if (existing != null && existing.getParent() instanceof ViewGroup) ((ViewGroup) existing.getParent()).removeView(existing);
                return;
            }
            View button = existing != null ? existing : createButton(context);
            if (button == null) return;
            bar.setTag(TAG_KEY, button);
            button.setOnClickListener(view -> open(bar, uid, chatView));
            if (isUnder(bar, button)) return;
            place(bar, button);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CONVERSATION_NOTES, TAG, "header note button failed", failure);
        }
    }

    private static final int TAG_KEY = 0x7E4E5A31;

    private static void open(ViewGroup bar, String uid, Object chatView) {
        try {
            Context context = bar.getContext();
            View title = bar.findViewById(context.getResources().getIdentifier(TITLE_ID, "id", context.getPackageName()));
            CharSequence name = title instanceof TextView ? ((TextView) title).getText() : null;
            NoteEditor.show(context, uid, name == null ? null : name.toString(), () -> sync(chatView));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.CONVERSATION_NOTES, TAG, "unable to open the note", failure);
        }
    }

    /** A {@code ChatViewActionBarButton} with the note icon, built like Zalo builds the other header buttons. */
    private static View createButton(Context context) {
        try {
            Class<?> type = Class.forName(HEADER_BUTTON, false, context.getClassLoader());
            View button = (View) type.getConstructor(Context.class, android.util.AttributeSet.class).newInstance(context, null);
            int icon = context.getResources().getIdentifier(NOTE_ICON, "drawable", context.getPackageName());
            if (icon == 0) {
                NezumiLog.w(Patch.CONVERSATION_NOTES, TAG, "header icon missing (" + NOTE_ICON + ")");
                return null;
            }
            type.getMethod("setIconResId", int.class).invoke(button, icon);
            boolean vi = ZaloEnv.isVietnamese(Patch.CONVERSATION_NOTES, context);
            button.setContentDescription(vi ? "Ghi chú riêng" : "Private note");
            return button;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CONVERSATION_NOTES, TAG, "header button unavailable (ChatViewActionBarButton)", failure);
            return null;
        }
    }

    /** Appends {@code button} to the bar's trailing items through Zalo's API, then moves it to the front of them. */
    private static void place(ViewGroup bar, View button) throws ReflectiveOperationException {
        if (button.getParent() instanceof ViewGroup) ((ViewGroup) button.getParent()).removeView(button);
        Method add = bar.getClass().getMethod("setCustomTrailingItem", View.class);
        add.invoke(bar, button);
        if (button.getParent() instanceof ViewGroup) {
            ViewGroup trailing = (ViewGroup) button.getParent();
            if (trailing.indexOfChild(button) > 0) {
                trailing.removeView(button);
                trailing.addView(button, 0);
            }
        }
    }

    /** True while {@code button} sits somewhere in {@code bar} (Zalo's reset detaches it from the trailing container). */
    private static boolean isUnder(ViewGroup bar, View button) {
        for (android.view.ViewParent parent = button.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == bar) return true;
        }
        return false;
    }

    private static Class<?> scannedType;
    private static Field barField;
    private static final java.util.List<Field> BUNDLE_FIELDS = new java.util.ArrayList<>();

    /** Finds the fields once per ChatView class (it has thousands, so a scan per call would be slow). */
    private static synchronized void scan(Class<?> chatViewType) {
        if (scannedType == chatViewType) return;
        scannedType = chatViewType;
        barField = null;
        BUNDLE_FIELDS.clear();
        for (Class<?> type = chatViewType; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (barField == null && ACTION_BAR.equals(field.getType().getName())) {
                    field.setAccessible(true);
                    barField = field;
                } else if (field.getType() == Bundle.class) {
                    field.setAccessible(true);
                    BUNDLE_FIELDS.add(field);
                }
            }
        }
    }

    /** The ChatView's {@code ZdsActionBar}: the field of that type, found by type so no obfuscated name is needed. */
    private static ViewGroup actionBar(Object chatView) {
        if (chatView == null) return null;
        try {
            scan(chatView.getClass());
            Object bar = barField == null ? null : barField.get(chatView);
            return bar instanceof ViewGroup ? (ViewGroup) bar : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CONVERSATION_NOTES, TAG, "chat header bar unavailable", failure);
            return null;
        }
    }

    /** The conversation uid from the ChatView's arguments Bundle, found by type and content, not by field name. */
    private static String chatUid(Object chatView) {
        if (chatView == null) return null;
        try {
            scan(chatView.getClass());
            for (Field field : BUNDLE_FIELDS) {
                Object value = field.get(chatView);
                if (!(value instanceof Bundle)) continue;
                String uid = ((Bundle) value).getString(CHAT_UID_EXTRA);
                if (uid != null && !uid.isEmpty()) return uid;
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CONVERSATION_NOTES, TAG, "chat arguments unavailable", failure);
        }
        return null;
    }
}

