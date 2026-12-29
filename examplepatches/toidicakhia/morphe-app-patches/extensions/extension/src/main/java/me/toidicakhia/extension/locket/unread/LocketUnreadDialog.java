package me.toidicakhia.extension.locket.unread;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.FeatureIntSetting;
import me.toidicakhia.extension.locket.ui.LocketBaseSheetDialog;
import me.toidicakhia.extension.locket.ui.LocketTheme;

/** Independent local-only sheet using existing Locket theme and sheet components. */
final class LocketUnreadDialog extends LocketBaseSheetDialog {
    private final FeatureBoolSetting enabled;
    private final FeatureIntSetting count;
    private EditText countInput;
    private TextView preview;
    private TextView previewState;

    LocketUnreadDialog(Activity host, FeatureBoolSetting enabled, FeatureIntSetting count) {
        super(host, new LocketTheme(host));
        this.enabled = enabled;
        this.count = count;
        buildUi(host);
    }

    private static String tr(String key) {
        return LocketUnreadStrings.text(key);
    }

    private void buildUi(Activity host) {
        FrameLayout backdrop = new FrameLayout(host);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;
        LinearLayout sheet = new LinearLayout(host);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setFocusable(true);
        sheet.setFocusableInTouchMode(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetParams.topMargin = theme.dp(48);
        sheet.setLayoutParams(sheetParams);
        this.sheetContainer = sheet;

        LinearLayout header = new LinearLayout(host);
        header.setOrientation(LinearLayout.VERTICAL);
        header.addView(ui.buildGrabber());
        TextView heading = text(tr("unread.title"), 21, LocketTheme.COLOR_WHITE);
        heading.setTypeface(theme.fontBold);
        heading.setGravity(Gravity.CENTER);
        header.addView(heading);
        header.addView(ui.buildCloseButton(tr("unread.close"), this::dismiss));
        attachSwipeToDismiss(header);
        sheet.addView(header);

        ScrollView scrollView = new ScrollView(host);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1f));
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout page = new LinearLayout(host);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(theme.dp(16), theme.dp(6), theme.dp(16), theme.dp(24));
        page.addView(text(tr("unread.disclosure_title"), 13, LocketTheme.COLOR_GOLD));
        page.addView(text(tr("unread.disclosure"), 13, LocketTheme.COLOR_WHITE_88));
        space(page, 12);

        LinearLayout controls = ui.buildCard();
        ui.addToggleRow(controls, "notifications", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                tr("unread.enable_title"), tr("unread.enable_summary"),
                null, enabled.get(), checked -> {
                    enabled.set(host, checked);
                    refreshPreview();
                }, null);
        countInput = new EditText(host);
        countInput.setHint(tr("unread.count_hint"));
        countInput.setText(String.valueOf(UnreadCountSpoofer.clamp(count.get())));
        countInput.setSelectAllOnFocus(true);
        countInput.setSingleLine(true);
        countInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        countInput.setTextColor(LocketTheme.COLOR_WHITE);
        countInput.setHintTextColor(LocketTheme.COLOR_WHITE_60);
        countInput.setTextSize(18f);
        controls.addView(countInput, fullWidth());
        Button apply = new Button(host);
        apply.setText(tr("unread.count_apply"));
        apply.setTextColor(LocketTheme.COLOR_WHITE);
        apply.setOnClickListener(v -> applyCount());
        apply.setContentDescription(tr("unread.count_apply_description"));
        controls.addView(apply, fullWidth());
        controls.addView(text(tr("unread.display_rule"), 12, LocketTheme.COLOR_WHITE_60));
        ui.syncCardDividers(controls);
        page.addView(controls, fullWidth());
        space(page, 12);

        LinearLayout previewCard = ui.buildCard();
        previewCard.addView(text(tr("unread.preview_title"), 14, LocketTheme.COLOR_GOLD));
        preview = text("", 26, LocketTheme.COLOR_GOLD);
        preview.setGravity(Gravity.CENTER);
        preview.setTypeface(theme.fontBold);
        previewCard.addView(preview, fullWidth());
        previewState = text("", 12, LocketTheme.COLOR_WHITE_60);
        previewCard.addView(previewState, fullWidth());
        ui.syncCardDividers(previewCard);
        page.addView(previewCard, fullWidth());
        scrollView.addView(page);
        sheet.addView(scrollView);
        backdrop.addView(sheet);
        setContentView(backdrop);
        refreshPreview();
    }

    private LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void space(LinearLayout parent, int height) {
        View spacer = new View(theme.context);
        parent.addView(spacer, new LinearLayout.LayoutParams(1, theme.dp(height)));
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(theme.context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setPadding(0, theme.dp(6), 0, theme.dp(6));
        return view;
    }

    private void applyCount() {
        String entered = countInput.getText().toString().trim();
        try {
            if (entered.isEmpty()) throw new NumberFormatException("empty");
            int value = Integer.parseInt(entered);
            if (value < 0 || value > UnreadCountSpoofer.MAX_COUNT) throw new NumberFormatException("out of bounds");
            // Only the user-facing feature prefs are written; never unread/readAt or backend models.
            count.set(theme.context, UnreadCountSpoofer.clamp(value));
            countInput.setError(null);
            refreshPreview();
        } catch (NumberFormatException exception) {
            countInput.setError(tr("unread.count_error"));
        }
    }

    private String localPreview(int value) {
        int safeCount = UnreadCountSpoofer.clamp(value);
        String label = safeCount == 0 ? tr("unread.preview_hidden")
                : UnreadCountSpoofer.previewLabel(safeCount);
        return LocketUnreadStrings.text("unread.preview_label", label);
    }

    private void refreshPreview() {
        if (preview == null || previewState == null) return;
        if (!enabled.get()) {
            preview.setText(tr("unread.preview_stock"));
            previewState.setText(tr("unread.preview_off"));
            return;
        }
        String entered = countInput.getText().toString().trim();
        int value;
        try {
            value = Integer.parseInt(entered);
        } catch (NumberFormatException exception) {
            value = count.get();
        }
        preview.setText(localPreview(value));
        previewState.setText(tr("unread.preview_on"));
    }
}
