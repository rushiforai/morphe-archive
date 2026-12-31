package me.toidicakhia.extension.locket.displaytime;

import android.app.Activity;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.time.ZoneId;
import java.util.TimeZone;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketBaseSheetDialog;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketToggleView;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** A Locket-native sheet for the independent local capture-time override. */
public final class CaptureTimeSheet extends LocketBaseSheetDialog {
    private LocketToggleView overrideToggle;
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
        handle.setOrientation(LinearLayout.VERTICAL);
        handle.addView(ui.buildGrabber());
        handle.addView(text(LocketStrings.t("locket.local_display_time_title"), 20,
                LocketTheme.COLOR_WHITE, theme.fontBold));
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
        View toggleRow = ui.addToggleRow(toggleCard, "ic_clock_outline", LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_WHITE_08, "locket.capture_time.toggle_title",
                LocketStrings.t("locket.capture_time.toggle_summary", LocketStrings.t("locket.spoof_time")), null,
                state.enabled, checked -> {
                    if (!PostCaptureTimeSettings.setEnabled(checked)) {
                        errorText.setText(LocketStrings.t("locket.capture_time.enable_error"));
                    }
                    refresh();
                }, null);
        overrideToggle = LocketSheetComponents.findToggleView(toggleRow);
        content.addView(toggleCard);
        content.addView(text(LocketStrings.t("locket.capture_time.epoch_label"), 13,
                LocketTheme.COLOR_WHITE, theme.fontSemibold));
        epochInput = input(LocketStrings.t("locket.capture_time.epoch_hint", "946684800", "4102444800"),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        content.addView(epochInput);
        content.addView(button(LocketStrings.t("locket.capture_time.apply_epoch"), () -> {
            if (PostCaptureTimeSettings.saveEpochText(textOf(epochInput))) {
                errorText.setText("");
            } else {
                errorText.setText(LocketStrings.t("locket.capture_time.epoch_error"));
            }
            refresh();
        }));

        content.addView(text(LocketStrings.t("locket.capture_time.local_label", PostCaptureTimeMath.LOCAL_EDITOR_PATTERN),
                13, LocketTheme.COLOR_WHITE, theme.fontSemibold));
        localInput = input("2000-01-01 00:00", InputType.TYPE_CLASS_DATETIME);
        content.addView(localInput);
        content.addView(button(LocketStrings.t("locket.capture_time.apply_local"), () -> {
            if (PostCaptureTimeSettings.saveLocalDateTime(textOf(localInput), TimeZone.getDefault())) {
                errorText.setText("");
            } else {
                errorText.setText(LocketStrings.t("locket.capture_time.local_error",
                        PostCaptureTimeMath.LOCAL_EDITOR_PATTERN));
            }
            refresh();
        }));
        stateText = text("", 13, LocketTheme.COLOR_GOLD, theme.fontSemibold);
        previewText = text("", 14, LocketTheme.COLOR_WHITE, theme.fontMedium);
        errorText = text("", 12, LocketTheme.COLOR_DANGER, theme.fontMedium);
        content.addView(stateText);
        content.addView(previewText);
        content.addView(errorText);
        content.addView(text(LocketStrings.t("locket.capture_time.preview_note"),
                11, LocketTheme.COLOR_WHITE_50, theme.fontMedium));
        content.addView(button(LocketStrings.t("locket.reset"), () -> {
            PostCaptureTimeSettings.reset();
            errorText.setText("");
            refresh();
        }));
        backdrop.addView(sheet);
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
        EditText result = LocketUiKit.createTextField(getContext(), hint, null, inputType);
        result.setSingleLine(true);
        return result;
    }

    private TextView button(String label, Runnable action) {
        TextView result = LocketUiKit.buildModalButton(getContext(), label,
                LocketUiKit.BUTTON_OUTLINED, action);
        result.setSingleLine(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = theme.dp(8);
        params.bottomMargin = theme.dp(8);
        result.setLayoutParams(params);
        return result;
    }

    private String textOf(EditText input) {
        return input.getText().toString().trim();
    }

    private void refresh() {
        PostCaptureTimeSettings.State state = PostCaptureTimeSettings.snapshot();
        overrideToggle.setChecked(state.enabled, false);
        boolean active = state.isActive();
        ZoneId zone = TimeZone.getDefault().toZoneId();
        if (state.epochValid) {
            epochInput.setText(Long.toString(state.epochSeconds));
            localInput.setText(PostCaptureTimeMath.formatLocalEditor(state.epochSeconds, zone));
        }
        stateText.setText(LocketStrings.t(active ? "locket.capture_time.active" : "locket.capture_time.inactive",
                LocketStrings.t(active ? "locket.on" : "locket.off")));
        String selected = state.epochValid
                ? PostCaptureTimeMath.previewDate(state.epochSeconds, zone) + "  "
                    + PostCaptureTimeMath.previewTime(state.epochSeconds, zone)
                : "—";
        previewText.setText(LocketStrings.t("locket.capture_time.preview", zone.getId(),
                active ? selected : LocketStrings.t("locket.capture_time.original"), selected));
    }
}
