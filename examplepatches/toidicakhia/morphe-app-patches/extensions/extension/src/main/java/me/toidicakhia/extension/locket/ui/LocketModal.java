package me.toidicakhia.extension.locket.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import java.util.function.IntConsumer;

/** Locket chrome for patch menus and forms. Actions stack so translated labels can wrap. */
public final class LocketModal {
    private final Activity activity;
    private final LinearLayout body;
    private final Dialog dialog;

    public LocketModal(Activity activity, String title, String message) {
        this.activity = activity;
        body = LocketUiKit.createModalBody(activity);
        TextView heading = LocketUiKit.createModalTitle(activity, title);
        heading.setPaddingRelative(0, 0, 0, LocketUiKit.dp(activity, 8));
        body.addView(heading);
        if (message != null) {
            TextView description = LocketUiKit.createModalSubtitle(activity, message);
            description.setPaddingRelative(0, 0, 0, LocketUiKit.dp(activity, 8));
            body.addView(description);
        }
        dialog = LocketUiKit.createDarkDialog(activity, body);
    }

    public LinearLayout body() {
        return body;
    }

    public Dialog dialog() {
        return dialog;
    }

    public boolean show() {
        return LocketUiKit.showIfAlive(activity, dialog);
    }

    public TextView addButton(String label, int variant, Runnable action) {
        TextView button = LocketUiKit.buildModalButton(activity, label, variant, action);
        button.setSingleLine(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = LocketUiKit.dp(activity, LocketUiKit.BUTTON_GAP_DP);
        body.addView(button, params);
        return button;
    }

    public void addToggle(String label, LocketToggleView toggle) {
        body.addView(toggleRow(activity, label, toggle));
    }

    public static View toggleRow(Context context, String label, LocketToggleView toggle) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(LocketUiKit.dp(context, LocketUiKit.TOUCH_TARGET_DP));
        int pad = LocketUiKit.dp(context, 8);
        row.setPaddingRelative(0, pad, 0, pad);
        row.setBackground(LocketUiKit.rippleBackground(null, pad, LocketUiKit.COLOR_RIPPLE));
        TextView title = LocketUiKit.createModalSubtitle(context, label);
        title.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        title.setPaddingRelative(0, 0, pad, 0);
        title.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.addView(toggle);
        LocketSheetComponents.bindSwitchAccessibility(row, toggle, title.getText().toString());
        row.setOnClickListener(view -> toggle.toggle());
        return row;
    }

    public void addChoice(String label, Runnable action) {
        addChoice(label, false, action);
    }

    public void addAction(String label, int variant, Runnable action) {
        addButton(label, variant, () -> {
            dialog.dismiss();
            if (action != null) action.run();
        });
    }

    public void addChoice(String label, boolean selected, Runnable action) {
        TextView row = addButton(label, LocketUiKit.BUTTON_OUTLINED, () -> {
            dialog.dismiss();
            action.run();
        });
        row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        if (selected) {
            row.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                    LocketUiKit.checkmarkDrawable(activity, LocketUiKit.COLOR_ACCENT), null);
            row.setCompoundDrawablePadding(LocketUiKit.dp(activity, 8));
            row.setSelected(true);
        }
    }

    public static void showMenu(Activity activity, String title, List<String> labels, String cancelLabel,
            IntConsumer onChoice) {
        if (!LocketUiKit.isActivityAlive(activity)) return;
        LocketModal modal = new LocketModal(activity, title, null);
        for (int index = 0; index < labels.size(); index++) {
            int choice = index;
            modal.addChoice(labels.get(index), () -> onChoice.accept(choice));
        }
        if (cancelLabel != null) {
            modal.addAction(cancelLabel, LocketUiKit.BUTTON_TEXT_SECONDARY, null);
        }
        modal.show();
    }
}
