package app.ahmedyarub.extension.instagram;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.shared.Logger;

@SuppressWarnings("unused")
public final class AutoNotInterested {

    private static final String NOT_INTERESTED_ACTION = "not_interested";
    /** The popup's title view: action_sheet_header_text_view before 457, title_text_view since. */
    private static final Set<String> SHEET_HEADER_IDS =
            new HashSet<>(Arrays.asList("action_sheet_header_text_view", "title_text_view"));
    /**
     * Each reason row's click listener holds the reason as an enum constant (MEDIA, AUDIO,
     * AUTHOR, TOPIC, INTEGRITY, HIDE_WORDS, UNDO); this is "Not interested in this topic".
     */
    private static final String TOPIC_REASON = "TOPIC";

    /** The localized label of the overflow menu's Not Interested option, which titles the reasons popup. */
    private static volatile String notInterestedLabel;

    private AutoNotInterested() {
    }

    /**
     * Called with the overflow menu's options as it is presented. Each option holds its action
     * id ("not_interested") and its label in String fields.
     */
    public static void onMenuOptions(List<Object> options) {
        try {
            if (options == null) return;
            for (Object option : options) {
                List<String> strings = new ArrayList<>();
                for (Field field : option.getClass().getDeclaredFields()) {
                    if (field.getType() != String.class) continue;
                    field.setAccessible(true);
                    Object value = field.get(option);
                    if (value != null) strings.add((String) value);
                }
                if (!strings.remove(NOT_INTERESTED_ACTION) || strings.size() != 1) continue;
                notInterestedLabel = strings.get(0);
                return;
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "AutoNI: onMenuOptions failed", ex);
        }
    }

    public static void onActionSheetCreated(Object fragment) {
        try {
            View rootView = getFragmentView(fragment);
            if (rootView == null) return;

            ViewTreeObserver.OnGlobalLayoutListener layoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
                private boolean fired;

                @Override
                public void onGlobalLayout() {
                    if (fired) return;
                    List<TextView> textViews = new ArrayList<>();
                    collectTextViews(rootView, textViews);

                    // Only the reasons popup is titled with the Not Interested label. Other
                    // sheets, such as the story options menu, must be left alone.
                    if (!isReasonsPopup(textViews)) return;

                    View topicRow = topicRow(textViews);
                    if (topicRow == null) return;

                    fired = true;
                    rootView.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                    topicRow.performClick();
                    rootView.postDelayed(() -> dismissFragment(fragment), 300);
                }
            };
            rootView.getViewTreeObserver().addOnGlobalLayoutListener(layoutListener);
            // The listener lives on the window's observer, so a sheet that is not the reasons
            // popup would leave it scanning on every layout after the sheet closes.
            rootView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View view) {
                }

                @Override
                public void onViewDetachedFromWindow(View view) {
                    view.getViewTreeObserver().removeOnGlobalLayoutListener(layoutListener);
                    view.removeOnAttachStateChangeListener(this);
                }
            });
        } catch (Throwable ex) {
            Logger.printException(() -> "AutoNI: onActionSheetCreated failed", ex);
        }
    }

    /** The row whose click listener answers "Not interested in this topic". */
    private static View topicRow(List<TextView> textViews) {
        for (int i = 1; i < textViews.size(); i++) {
            View row = textViews.get(i);
            while (!row.isClickable() && row.getParent() instanceof View) row = (View) row.getParent();
            Object listener = clickListener(row);
            if (listener != null && holdsReason(listener, TOPIC_REASON)) return row;
        }
        return null;
    }

    private static Object clickListener(View view) {
        try {
            Field infoField = View.class.getDeclaredField("mListenerInfo");
            infoField.setAccessible(true);
            Object info = infoField.get(view);
            if (info == null) return null;
            Field listenerField = info.getClass().getDeclaredField("mOnClickListener");
            listenerField.setAccessible(true);
            return listenerField.get(info);
        } catch (Throwable ex) {
            Logger.printException(() -> "AutoNI: reading a row's click listener failed", ex);
            return null;
        }
    }

    private static boolean holdsReason(Object listener, String reason) {
        try {
            // The listener class is shared by many lambdas, so its fields are declared as Object.
            for (Field field : listener.getClass().getDeclaredFields()) {
                if (field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                Object value = field.get(listener);
                if (value instanceof Enum && reason.equals(((Enum<?>) value).name())) return true;
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "AutoNI: reading a row's reason failed", ex);
        }
        return false;
    }

    private static boolean isReasonsPopup(List<TextView> textViews) {
        String label = notInterestedLabel;
        if (label == null || textViews.size() < 2) return false;
        TextView header = textViews.get(0);
        // Generated view ids have no resource name.
        if (header.getId() == View.NO_ID || (header.getId() >>> 24) != 0x7f) return false;
        try {
            if (!SHEET_HEADER_IDS.contains(header.getResources().getResourceEntryName(header.getId()))) return false;
        } catch (Throwable ex) {
            return false;
        }
        return label.contentEquals(header.getText());
    }

    private static void collectTextViews(View root, List<TextView> list) {
        if (root instanceof TextView) {
            CharSequence text = ((TextView) root).getText();
            if (text != null && text.length() > 0) {
                list.add((TextView) root);
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectTextViews(group.getChildAt(i), list);
            }
        }
    }

    private static View getFragmentView(Object fragment) {
        try {
            Method getView = fragment.getClass().getMethod("getView");
            return (View) getView.invoke(fragment);
        } catch (Throwable e) {
            return null;
        }
    }

    private static void dismissFragment(Object fragment) {
        try {
            Method dismiss = fragment.getClass().getMethod("dismissAllowingStateLoss");
            dismiss.invoke(fragment);
        } catch (Throwable ignored) {
        }
    }
}
