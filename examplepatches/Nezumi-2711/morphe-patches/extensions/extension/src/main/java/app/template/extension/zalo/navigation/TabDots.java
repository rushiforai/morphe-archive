package app.template.extension.zalo.navigation;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;

/**
 * "Hide tab red dots": the "N" label of every main tab and the red dot of Discovery.
 *
 * <p>Zalo switches these views on and off from many places, so they are made transparent and their visibility stays
 * Zalo's. The Liquid glass bar and Modern UI keep Zalo's own tab views, so they follow. The "N" shares its view with
 * the unread count, so the text decides.
 */
@SuppressWarnings("unused")
public final class TabDots {
    private TabDots() { }

    private static WeakReference<View> tabBar = new WeakReference<>(null);

    /** End of MainTabView.onCreateView; {@code root} is the inflated main screen. */
    public static void attach(View root) {
        try {
            View tabs = root.findViewById(id(root, "sliding_tabs"));
            if (tabs == null) {
                NezumiLog.w(Patch.HIDE_TAB_RED_DOTS, "TabDots", "tab bar not found");
                return;
            }
            tabBar = new WeakReference<>(tabs);
            watchLabels(tabs, id(root, "numnotification"));
            refresh();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.HIDE_TAB_RED_DOTS, "TabDots", "attach failed", failure);
        }
    }

    /** Applies the current setting to the tab bar on screen. */
    public static void refresh() {
        View tabs = tabBar.get();
        if (tabs == null) return;
        boolean hidden = isHidden(tabs);
        View discovery = tabs.findViewById(id(tabs, "maintab_discovery"));
        View dot = discovery == null ? null : discovery.findViewById(id(tabs, "badge_dot"));
        if (dot != null) dot.setAlpha(hidden ? 0f : 1f);
        updateLabels(tabs, id(tabs, "numnotification"), hidden);
    }

    static boolean isNewLabel(CharSequence text) {
        return text != null && "N".contentEquals(text);
    }

    private static boolean isHidden(View view) {
        return NezumiPrefs.bool(view.getContext(), NezumiPrefs.HIDE_TAB_RED_DOTS, false);
    }

    private static void updateLabels(View view, int labelId, boolean hidden) {
        if (view.getId() == labelId && view instanceof TextView) {
            view.setAlpha(hidden && isNewLabel(((TextView) view).getText()) ? 0f : 1f);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) updateLabels(group.getChildAt(i), labelId, hidden);
        }
    }

    private static void watchLabels(View view, int labelId) {
        if (view.getId() == labelId && view instanceof TextView) {
            TextView label = (TextView) view;
            label.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
                @Override public void afterTextChanged(Editable text) {
                    updateLabels(label, labelId, isHidden(label));
                }
            });
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) watchLabels(group.getChildAt(i), labelId);
        }
    }

    private static int id(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }
}
