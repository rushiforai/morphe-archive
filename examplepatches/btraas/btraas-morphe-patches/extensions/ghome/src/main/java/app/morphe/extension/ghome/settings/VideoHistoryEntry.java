package app.morphe.extension.ghome.settings;

import static app.morphe.extension.shared.StringRef.str;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;

/**
 * Adds a "Saved on this device" entry to a camera's Video History settings page, which opens
 * that camera's Morphe settings.
 */
@SuppressWarnings("unused")
public final class VideoHistoryEntry {
    private static final String TAG = "morphe_video_history_entry";
    private static final String TITLE = "video history";

    /** Injection point. Called when the camera settings screen is created. */
    public static void onCreate(Activity activity) {
        // Called before the activity is set up: add the entry once its views exist.
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> register(activity));
    }

    private static void register(Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            String deviceId = deviceId(activity);
            View decor = activity.getWindow().getDecorView();
            int headerId = id(activity, "header_title");
            int radiosId = id(activity, "radio_list_buttons");
            Logger.printDebug(() -> "VideoHistoryEntry ids " + headerId + " " + radiosId);
            if (radiosId == 0) return;
            ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                try {
                    if (!onVideoHistoryPage(decor, headerId)) {
                        // The options' list is reused for other pages: no entry there.
                        View stale = decor.findViewWithTag(TAG);
                        if (stale != null && stale.getParent() instanceof ViewGroup) {
                            ((ViewGroup) stale.getParent()).removeView(stale);
                        }
                        return;
                    }
                    View radios = decor.findViewById(radiosId);
                    if (radios == null) return;
                    // The radio options' list: our row goes right after it.
                    if (!(radios.getParent() instanceof LinearLayout)) {
                        Logger.printDebug(() -> "VideoHistoryEntry: options parent is " + radios.getParent());
                        return;
                    }
                    LinearLayout list = (LinearLayout) radios.getParent();
                    View existing = list.findViewWithTag(TAG);
                    if (existing != null) {
                        update(existing, deviceId);
                        return;
                    }
                    list.addView(row(activity, radios, deviceId), list.indexOfChild(radios) + 1);
                    Logger.printDebug(() -> "VideoHistoryEntry added for " + deviceId);
                } catch (Exception ex) {
                    Logger.printException(() -> "VideoHistoryEntry layout failure", ex);
                }
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
        } catch (Exception ex) {
            Logger.printException(() -> "VideoHistoryEntry failure", ex);
        }
    }

    /**
     * The camera's id (the one its events carry). The older camera settings screen has it as
     * "hgsDeviceId"; the newer one (HomeSettingsActivity) as "deviceId", in a form that may differ:
     * then the camera whose events were shown last.
     */
    private static String deviceId(Activity activity) {
        Intent intent = activity.getIntent();
        String id = intent.getStringExtra("hgsDeviceId");
        if (id != null) return id;
        id = intent.getStringExtra("deviceId");
        if (id != null && app.morphe.extension.ghome.events.EventFetch.known(activity, id)) return id;
        String last = app.morphe.extension.ghome.events.EventSaver.lastDeviceId();
        return last != null ? last : id;
    }

    /** Whether the page's title (its header, or the screen's toolbar) is "Video history". */
    private static boolean onVideoHistoryPage(View decor, int headerId) {
        if (headerId != 0) {
            View header = decor.findViewById(headerId);
            if (header instanceof TextView && header.isShown() && isTitle(((TextView) header).getText())) return true;
        }
        return toolbarTitled(decor);
    }

    private static boolean toolbarTitled(View view) {
        if (!view.isShown()) return false;
        if (view instanceof android.widget.Toolbar) return isTitle(((android.widget.Toolbar) view).getTitle());
        if (view.getClass().getName().endsWith("Toolbar")) {
            try {
                Object title = view.getClass().getMethod("getTitle").invoke(view);
                if (title instanceof CharSequence) return isTitle((CharSequence) title);
            } catch (Exception ignored) {
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (toolbarTitled(group.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static boolean isTitle(CharSequence text) {
        return text != null && TITLE.equalsIgnoreCase(text.toString().trim());
    }

    private static int id(Activity activity, String name) {
        return activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    private static int dp(Activity activity, float value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics());
    }

    /** A row styled like the page's own options, copying their text styles, with a Morphe tag. */
    private static View row(Activity activity, View radios, String deviceId) {
        TextView nativeTitle = radios.findViewById(id(activity, "title_text"));
        TextView nativeSubtitle = radios.findViewById(id(activity, "sub_title_text"));

        LinearLayout row = new LinearLayout(activity);
        row.setTag(TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int vertical = dp(activity, 16);
        View firstOption = radios instanceof ViewGroup && ((ViewGroup) radios).getChildCount() > 0
                ? ((ViewGroup) radios).getChildAt(0) : null;
        int start = firstOption != null ? firstOption.getPaddingStart() : 0;
        int end = firstOption != null ? firstOption.getPaddingEnd() : 0;
        row.setPaddingRelative(start, vertical, end, vertical);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TypedValue ripple = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            row.setBackgroundResource(ripple.resourceId);
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout titleLine = new LinearLayout(activity);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(activity);
        title.setText(str("morphe_ghome_saved_on_device"));
        copyStyle(nativeTitle, title, 16);
        titleLine.addView(title);

        TextView tag = new TextView(activity);
        tag.setText("Morphe");
        tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tag.setTextColor(Color.rgb(200, 185, 255));
        GradientDrawable tagBackground = new GradientDrawable();
        tagBackground.setColor(Color.argb(60, 140, 110, 240));
        tagBackground.setCornerRadius(dp(activity, 8));
        tag.setBackground(tagBackground);
        tag.setPadding(dp(activity, 6), dp(activity, 1), dp(activity, 6), dp(activity, 1));
        LinearLayout.LayoutParams tagParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tagParams.setMarginStart(dp(activity, 8));
        titleLine.addView(tag, tagParams);
        texts.addView(titleLine);

        TextView summary = new TextView(activity);
        summary.setTag(TAG + "_summary");
        copyStyle(nativeSubtitle, summary, 14);
        summary.setText(CameraSettings.summary(deviceId));
        texts.addView(summary);

        TextView chevron = new TextView(activity);
        chevron.setText("\u203A");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        if (nativeSubtitle != null) chevron.setTextColor(nativeSubtitle.getTextColors());
        chevron.setPaddingRelative(dp(activity, 16), 0, dp(activity, 8), 0);
        row.addView(chevron);

        row.setClickable(true);
        row.setOnClickListener(v -> {
            Intent intent = new Intent(activity, MorpheSettingsActivity.class);
            intent.putExtra(MorpheSettingsActivity.EXTRA_DEVICE_ID, deviceId);
            activity.startActivity(intent);
        });
        return row;
    }

    private static void copyStyle(TextView from, TextView to, int fallbackSp) {
        if (from == null) {
            to.setTextSize(TypedValue.COMPLEX_UNIT_SP, fallbackSp);
            return;
        }
        to.setTextSize(TypedValue.COMPLEX_UNIT_PX, from.getTextSize());
        to.setTextColor(from.getTextColors());
        to.setTypeface(from.getTypeface());
        to.setLineSpacing(from.getLineSpacingExtra(), from.getLineSpacingMultiplier());
    }

    private static void update(View row, String deviceId) {
        TextView summary = row.findViewWithTag(TAG + "_summary");
        String text = CameraSettings.summary(deviceId);
        if (summary != null && !text.contentEquals(summary.getText())) summary.setText(text);
    }
}
