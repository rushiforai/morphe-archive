package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.IntConsumer;

/** Collapsed room search controls. The screen owns the current match and performs jumps. */
final class ChatMatchBar extends LinearLayout {
    private final TextView count;
    private final View older, newer;

    ChatMatchBar(Context ctx, int background, int iconColor, int lineColor,
                 Runnable reopen, IntConsumer stepMatch, Runnable close) {
        super(ctx);
        setOrientation(LinearLayout.VERTICAL);
        setBackgroundColor(background);
        setClickable(true);
        View rule = new View(ctx);
        rule.setBackgroundColor(lineColor);
        addView(rule, new LinearLayout.LayoutParams(-1, Math.max(1, dp(ctx, 1) / 2)));

        LinearLayout controls = new LinearLayout(ctx);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        count = text(ctx, "Body");
        count.setTextColor(color(ctx, "rdt_meta_text_color"));
        count.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        count.setSingleLine(true);
        count.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(0, -2, 1);
        countParams.setMarginStart(dp(ctx, 16));
        controls.addView(count, countParams);

        View listButton = ChatSearchHeader.iconButton(ctx, "icon_list_bulleted", iconColor, "results");
        if (Diagnostics.RECORDING) Diagnostics.watch(listButton, "matches.list");
        listButton.setOnClickListener(v -> reopen.run());
        older = ChatSearchHeader.iconButton(ctx, "icon_chevron_up", iconColor, "older");
        if (Diagnostics.RECORDING) Diagnostics.watch(older, "matches.older");
        older.setOnClickListener(v -> stepMatch.accept(1));
        newer = ChatSearchHeader.iconButton(ctx, "icon_chevron_down", iconColor, "newer");
        if (Diagnostics.RECORDING) Diagnostics.watch(newer, "matches.newer");
        newer.setOnClickListener(v -> stepMatch.accept(-1));
        View exit = ChatSearchHeader.iconButton(ctx, "icon_close_24", iconColor, "close");
        if (Diagnostics.RECORDING) Diagnostics.watch(exit, "matches.exit");
        exit.setOnClickListener(v -> close.run());
        setVisibility(View.GONE);
        for (View button : new View[]{listButton, older, newer, exit}) {
            controls.addView(button, new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48)));
        }
        controls.setPadding(0, dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));
        addView(controls, new LinearLayout.LayoutParams(-1, -2));
    }

    void update(int current, int total) {
        Context activity = getContext();
        if (current >= 0 && current < total) {
            count.setText(activity.getString(string(activity, "position"), current + 1, total));
        } else {
            count.setText(total == 0 ? activity.getString(string(activity, "none")) : ChatSearchUi.plural(activity, "count", total));
        }
        setEnabled(older, current < total - 1);
        setEnabled(newer, current > 0);
    }

    private static void setEnabled(View button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.38f);
    }
}
