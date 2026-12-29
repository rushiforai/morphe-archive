package me.toidicakhia.extension.locket.displaytime;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.TimeZone;
import me.toidicakhia.extension.locket.ui.LocketBaseSheetDialog;
import me.toidicakhia.extension.locket.ui.LocketTheme;

/** A self-contained Locket-native sheet. It touches no shared settings, time-spoofer or i18n file. */
public final class CaptureTimeSheet extends LocketBaseSheetDialog {
    private EditText epochInput;
    private EditText localInput;
    private TextView stateText;
    private TextView previewText;
    private TextView errorText;

    public CaptureTimeSheet(Activity activity) {
        super(activity, null);
        buildUi(activity);
    }

    private void buildUi(Activity activity) {
        FrameLayout backdrop = new FrameLayout(activity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(ignored -> dismiss());
        backdropView = backdrop;
        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams bounds = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        bounds.topMargin = theme.dp(48);
        sheet.setLayoutParams(bounds);
        sheetContainer = sheet;

        LinearLayout handle = new LinearLayout(activity);
        handle.addView(ui.buildGrabber());
        handle.addView(text("Post capture time", 20, LocketTheme.COLOR_WHITE, theme.fontBold));
        handle.addView(text(PostCaptureTimeSettings.disclosure(), 12,
                LocketTheme.COLOR_WHITE_60, theme.fontMedium));
        handle.setPadding(theme.dp(16), 0, theme.dp(16), 0);
        attachSwipeToDismiss(handle);
        sheet.addView(handle);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(8), theme.dp(16), theme.dp(28));
        scroll.addView(content);

        PostCaptureTimeSettings.State state = PostCaptureTimeSettings.snapshot();
        LinearLayout toggleCard = ui.buildCard();
        ui.addToggleRow(toggleCard, "ic_clock_outline", LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_WHITE_08, "Override displayed post capture time",
                "Independent of Spoof time; server values stay real", null,
                state.enabled, checked -> {
                    if (!PostCaptureTimeSettings.setEnabled(checked)) {
                        errorText.setText("Save a valid epoch/local date before enabling.");
                    }
                    refresh();
                }, null);
        content.addView(toggleCard);
        content.addView(text("Unix epoch seconds (signed, before or after now)", 13,
                LocketTheme.COLOR_WHITE, theme.fontSemibold));
        epochInput = input("e.g. 946684800 or 4102444800",
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        content.addView(epochInput);
        content.addView(button("Apply epoch seconds", () -> {
            if (PostCaptureTimeSettings.saveEpochText(textOf(epochInput))) {
                errorText.setText("");
            } else {
                errorText.setText("Invalid or out-of-range whole epoch seconds; value was not saved.");
            }
            refresh();
        }));

        content.addView(text("Local date/time (yyyy-MM-dd HH:mm)", 13,
                LocketTheme.COLOR_WHITE, theme.fontSemibold));
        localInput = input("2000-01-01 00:00", InputType.TYPE_CLASS_DATETIME);
        content.addView(localInput);
        content.addView(button("Apply local date/time", () -> {
            if (PostCaptureTimeSettings.saveLocalDateTime(textOf(localInput), TimeZone.getDefault())) {
                errorText.setText("");
            } else {
                errorText.setText("Use a real calendar date/time in yyyy-MM-dd HH:mm");
            }
            refresh();
        }));
        stateText = text("", 13, LocketTheme.COLOR_GOLD, theme.fontSemibold);
        previewText = text("", 14, LocketTheme.COLOR_WHITE, theme.fontMedium);
        errorText = text("", 12, LocketTheme.COLOR_DANGER, theme.fontMedium);
        content.addView(stateText);
        content.addView(previewText);
        content.addView(errorText);
        content.addView(text("Preview is an exact local date/time. The native post byline may use relative text when appropriate; its reference time remains stock. Local edits use minute precision; exact signed epoch seconds are retained.",
                11, LocketTheme.COLOR_WHITE_50, theme.fontMedium));
        content.addView(button("Reset / OFF / restore each post's stock timestamp", () -> {
            PostCaptureTimeSettings.reset();
            errorText.setText("");
            refresh();
        }));
        refresh();
        setContentView(backdrop);
    }

    private TextView text(String value, int sp, int color, android.graphics.Typeface face) {
        TextView view = new TextView(getContext());
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setTypeface(face);
        view.setPadding(0, theme.dp(6), 0, theme.dp(4));
        return view;
    }

    private EditText input(String hint, int inputType) {
        EditText result = new EditText(getContext());
        result.setHint(hint);
        result.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        result.setTextColor(LocketTheme.COLOR_WHITE);
        result.setTextSize(15);
        result.setSingleLine(true);
        result.setInputType(inputType);
        result.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable background = new GradientDrawable();
        background.setColor(LocketTheme.COLOR_WHITE_08);
        background.setCornerRadius(theme.dp(12));
        background.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        result.setBackground(background);
        return result;
    }

    private TextView button(String label, Runnable action) {
        TextView result = text(label, 14, LocketTheme.COLOR_GOLD, theme.fontSemibold);
        result.setGravity(Gravity.CENTER);
        result.setBackground(theme.buildSubCardBackground());
        result.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = theme.dp(8);
        params.bottomMargin = theme.dp(8);
        result.setLayoutParams(params);
        result.setOnClickListener(ignored -> {
            errorText.clearFocus();
            action.run();
        });
        return result;
    }

    private String textOf(EditText input) {
        return input.getText().toString().trim();
    }

    private void refresh() {
        PostCaptureTimeSettings.State state = PostCaptureTimeSettings.snapshot();
        TimeZone zone = TimeZone.getDefault();
        if (state.epochValid) {
            epochInput.setText(Long.toString(state.epochSeconds));
            localInput.setText(PostCaptureTimeMath.formatLocalEditor(state.epochSeconds, zone.toZoneId()));
        }
        stateText.setText(PostCaptureTimeSettings.isActive()
                ? "ON • selected post text uses local override" : "OFF • every post uses stock timestamp");
        String selected = state.epochValid
                ? PostCaptureTimeMath.previewDate(state.epochSeconds, zone.toZoneId()) + "  "
                    + PostCaptureTimeMath.previewTime(state.epochSeconds, zone.toZoneId())
                : "—";
        previewText.setText("Preview (" + zone.getID() + "): "
                + (PostCaptureTimeSettings.isActive() ? selected : "original per-post time")
                + "\nSelected value: " + selected
                + "\nOriginal saved/API object and real server timestamp: UNCHANGED.");
    }
}
