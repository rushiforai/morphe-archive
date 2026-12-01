package app.morphe.extension.twitch.base;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * TV friendly settings dialog for Twitch. Plain Android views are used so the
 * dialog does not depend on the remote web UI or the host app's obfuscated code.
 *
 * <p>Feature sections are discovered by class name, grouped by category and
 * drawn with SettingsUi. A section only appears when its feature patch was
 * applied as well.</p>
 */
public final class SimonSettings {

    /** Sections contributed by feature patches. */
    private static final String[] SECTION_CLASSES = {
            "app.morphe.extension.twitch.amoled.AmoledSection",
            "app.morphe.extension.twitch.adblock.AdBlockSection",
            "app.morphe.extension.twitch.emotes.EmoteSection",
            "app.morphe.extension.twitch.expandchat.ExpandChatSection",
            "app.morphe.extension.twitch.hometab.HomeTabSection",
            "app.morphe.extension.twitch.maturewarning.MatureWarningSection",
            "app.morphe.extension.twitch.hidepinned.PinnedChatSection",
    };

    private SimonSettings() {
    }

    public static void show(Context context) {
        final Activity activity = findActivity(context);
        if (activity == null || activity.isFinishing()) {
            return;
        }
        activity.runOnUiThread(() -> showInternal(activity));
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        activity.runOnUiThread(() -> showInternal(activity));
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        for (int depth = 0; current != null && depth < 10; depth++) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            if (current instanceof ContextWrapper) {
                current = ((ContextWrapper) current).getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    private static void showInternal(final Activity activity) {
        final Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final int pad = MorpheTheme.dp(activity, 26);
        final int dialogWidth = MorpheTheme.dp(activity, 620);

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(MorpheTheme.COLOR_BG);

        SettingsUi.header(activity, root, "Simon's Patch Settings", "Twitch TV tweaks");

        final LinearLayout sections = new LinearLayout(activity);
        sections.setOrientation(LinearLayout.VERTICAL);
        sections.setPadding(0, MorpheTheme.dp(activity, 6), 0, 0);

        final ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(false);
        scroll.setFocusable(false);
        scroll.addView(sections, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, MorpheTheme.matchWidth());

        Map<String, LinearLayout> cards = new LinkedHashMap<>();
        int installed = 0;
        for (String className : SECTION_CLASSES) {
            SimonSettingsSection section = createSection(className);
            if (section == null) {
                continue;
            }
            String category = section.category();
            LinearLayout card = cards.get(category);
            if (card == null) {
                SettingsUi.category(activity, sections, category);
                card = SettingsUi.card(activity, sections);
                cards.put(category, card);
            }
            section.addTo(activity, card);
            installed++;
        }

        if (installed == 0) {
            TextView empty = new TextView(activity);
            empty.setText("No tweaks installed. Apply a feature patch together with Simon's Patch Settings.");
            empty.setTextColor(MorpheTheme.COLOR_MUTED);
            empty.setTextSize(15);
            empty.setPadding(0, MorpheTheme.dp(activity, 10), 0, MorpheTheme.dp(activity, 12));
            sections.addView(empty, MorpheTheme.matchWidth());
        }

        final Button close = new Button(activity);
        close.setAllCaps(false);
        close.setText("Close");
        close.setTextColor(MorpheTheme.COLOR_ACCENT);
        close.setTextSize(18);
        MorpheTheme.makeFocusable(activity, close);
        close.setOnClickListener(v -> dialog.dismiss());
        root.addView(close, MorpheTheme.matchWidth());

        root.measure(
                View.MeasureSpec.makeMeasureSpec(dialogWidth, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int naturalHeight = root.getMeasuredHeight();
        int maxHeight = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.9f);
        if (naturalHeight > maxHeight) {
            ViewGroup.LayoutParams params = scroll.getLayoutParams();
            params.height = Math.max(MorpheTheme.dp(activity, 120),
                    scroll.getMeasuredHeight() - (naturalHeight - maxHeight));
            scroll.setLayoutParams(params);
        }

        dialog.setContentView(root);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(MorpheTheme.COLOR_BG));
            window.setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        if (!focusFirst(sections)) {
            close.requestFocus();
        }
    }

    private static SimonSettingsSection createSection(String className) {
        try {
            Class<?> type = Class.forName(className);
            Object instance = type.getDeclaredConstructor().newInstance();
            if (instance instanceof SimonSettingsSection) {
                return (SimonSettingsSection) instance;
            }
        } catch (Throwable ignored) {
            // The feature patch is not applied, so its extension is not merged.
        }
        return null;
    }

    private static boolean focusFirst(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.isFocusable()) {
                child.requestFocus();
                return true;
            }
            if (child instanceof ViewGroup && focusFirst((ViewGroup) child)) {
                return true;
            }
        }
        return false;
    }
}
