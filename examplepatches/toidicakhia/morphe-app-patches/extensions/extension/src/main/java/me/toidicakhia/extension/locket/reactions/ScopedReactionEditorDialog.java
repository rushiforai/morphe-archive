package me.toidicakhia.extension.locket.reactions;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Small self-contained dark editor. It deliberately has no free-form identity fields.
 * Rules can only target the exact active moment supplied by ScopedReactionBridge.observeMoment.
 */
public final class ScopedReactionEditorDialog extends Dialog {
    private static final int WHITE = Color.rgb(248, 248, 248);
    private static final int SECONDARY = Color.rgb(172, 174, 184);
    private static final int GOLD = Color.rgb(255, 183, 3);
    private static final int RED = Color.rgb(255, 110, 110);
    private static ScopedReactionEditorDialog visible;

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (visible != null && visible.isShowing()) {
            visible.dismiss();
        }
        ScopedReactionEditorDialog dialog = new ScopedReactionEditorDialog(activity);
        visible = dialog;
        dialog.setOnDismissListener(ignored -> {
            if (visible == dialog) visible = null;
        });
        dialog.show();
    }

    private final Activity activity;
    private LinearLayout content;

    private ScopedReactionEditorDialog(Activity activity) {
        super(activity);
        this.activity = activity;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
    }

    private int dp(int value) {
        return Math.round(value * getContext().getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new GradientDrawable());
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        rebuild();
    }

    private TextView label(int sizeSp, int color) {
        TextView text = new TextView(activity);
        text.setTextColor(color);
        text.setTextSize(sizeSp);
        text.setLineSpacing(0f, 1.15f);
        return text;
    }

    private TextView padded(TextView view) {
        view.setPadding(dp(16), dp(8), dp(16), dp(8));
        return view;
    }

    private Button outline(String title) {
        Button button = new Button(activity);
        button.setAllCaps(false);
        button.setTextColor(WHITE);
        button.setTextSize(14);
        button.setText(title);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(12), dp(5), dp(12), dp(5));
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(44, 46, 55));
        background.setCornerRadius(dp(9));
        button.setBackground(background);
        return button;
    }

    private void addOutlineRow(String title, View control) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(3), dp(16), dp(3));
        row.addView(titleView(title), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(control);
        content.addView(row);
    }

    private TextView titleView(String title) {
        TextView view = label(15, WHITE);
        view.setText(title);
        return view;
    }

    private void rebuild() {
        if (content == null) {
            content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setBackgroundColor(Color.rgb(27, 28, 34));
            ScrollView scroll = new ScrollView(activity);
            scroll.addView(content);
            setContentView(scroll);
        } else {
            content.removeAllViews();
        }

        TextView title = padded(label(22, WHITE));
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setText("Reactions by friend & Locket");
        content.addView(title);
        TextView explanation = padded(label(13, SECONDARY));
        explanation.setText("Changes only the emoji used by your explicit reaction tap. "
                + "Priority: this Locket → this friend → default → stock. Never sends automatically.");
        content.addView(explanation);

        ScopedReactionSelection rules = ScopedReactionBridge.rules(activity).get();
        Switch enabled = new Switch(activity);
        enabled.setTextColor(WHITE);
        enabled.setText("Selection enabled");
        enabled.setTextSize(15);
        enabled.setChecked(rules.isEnabled());
        enabled.setPadding(dp(16), dp(5), dp(16), dp(5));
        enabled.setOnCheckedChangeListener((button, checked) ->
                ScopedReactionBridge.rules(activity).update(old ->
                        old.edit().setEnabled(checked).build()));
        content.addView(enabled);

        ScopedReactionTarget target = ScopedReactionBridge.getCurrentMoment();
        TextView targetLabel = padded(label(12, GOLD));
        targetLabel.setTypeface(Typeface.MONOSPACE);
        if (target == null) {
            targetLabel.setText("TARGET UNAVAILABLE\nOpen a Locket in History first. Names cannot be used as IDs.");
        } else {
            targetLabel.setText((target.senderName.isEmpty() ? "Author captured" : target.senderName)
                    + (target.isOwn ? " · your Locket (rules stay stock)" : "")
                    + "\nmoment uid: " + target.uid
                    + "\nauthorUid: " + target.authorUid);
        }
        content.addView(targetLabel);

        ScopedReactionDecision decision = ScopedReactionBridge.decideForCurrentMoment("");
        TextView preview = padded(label(14, WHITE));
        preview.setTextSize(16);
        String chosen = decision.reaction.isEmpty() ? "stock button choice" : decision.reaction;
        preview.setText("Next explicit tap: " + chosen + "\n"
                + "Source: " + sourceLabel(decision.source));
        content.addView(preview);

        Button global = outline(display(rules.getGlobalReaction()));
        global.setEnabled(rules.isEnabled());
        global.setOnClickListener(v -> pick(rules.getGlobalReaction(), value ->
                ScopedReactionBridge.rules(activity).update(old ->
                        old.edit().setGlobalReaction(value).build())));
        addOutlineRow("Default reaction", global);
        TextView globalNote = padded(label(11, SECONDARY));
        globalNote.setText("Default ❤️ keeps existing global substitution. 'Stock choice' keeps the emoji tapped.");
        content.addView(globalNote);

        String friendRule = target == null ? null : rules.getFriendReaction(target.authorUid);
        Button friend = outline(friendRule == null ? "Add" : display(friendRule));
        friend.setEnabled(rules.isEnabled() && target != null && !target.isOwn);
        friend.setOnClickListener(v -> {
            ScopedReactionTarget exact = ScopedReactionBridge.getCurrentMoment();
            if (exact != null && !exact.isOwn) {
                pick(friendRule, value -> ScopedReactionBridge.rules(activity).update(old ->
                        old.edit().setFriendReaction(exact.authorUid, value).build()));
            }
        });
        addOutlineRow(target == null ? "This friend (no captured target)"
                : "This friend: " + safeName(target), friend);

        String momentRule = target == null ? null : rules.getMomentReaction(target);
        Button moment = outline(momentRule == null ? "Add" : display(momentRule));
        moment.setEnabled(rules.isEnabled() && target != null && !target.isOwn);
        moment.setOnClickListener(v -> {
            ScopedReactionTarget exact = ScopedReactionBridge.getCurrentMoment();
            if (exact != null && !exact.isOwn) {
                pick(momentRule, value -> ScopedReactionBridge.rules(activity).update(old ->
                        old.edit().setMomentReaction(exact, value).build()));
            }
        });
        addOutlineRow("This exact Locket", moment);
        TextView idsNote = padded(label(11, SECONDARY));
        idsNote.setText("Friend and Locket IDs come only from the captured model. Always check both IDs above before saving.");
        content.addView(idsNote);

        Button reset = outline("Reset all reaction rules");
        reset.setTextColor(RED);
        reset.setOnClickListener(v -> {
            ScopedReactionBridge.reset(activity);
            rebuild();
        });
        addOutlineRow("Back to disabled / stock defaults", reset);

        Button close = outline("Done");
        close.setOnClickListener(v -> dismiss());
        addOutlineRow("Changes save immediately; no reaction is sent here", close);
    }

    private String sourceLabel(ScopedReactionDecision.Source source) {
        switch (source) {
            case MOMENT: return "this exact Locket";
            case FRIEND: return "this friend";
            case GLOBAL: return "default";
            case DISABLED: return "selection disabled";
            case OWN_MOMENT: return "own Locket safety";
            default: return "stock";
        }
    }

    private static String safeName(ScopedReactionTarget target) {
        return target.senderName.isEmpty() ? "Captured author" : target.senderName;
    }

    private static String display(String reaction) {
        return reaction.isEmpty() ? "Stock choice" : reaction;
    }

    /** All picker actions are persisted as rules, never treated as a react/send action. */
    private void pick(String current, ReactionChosen update) {
        ScopedReactionPalette.show(this, "Choose reaction", current, value -> {
            update.accept(value);
            rebuild();
        });
    }

    private interface ReactionChosen {
        void accept(String reaction);
    }
}
