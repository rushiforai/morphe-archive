package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/** The views of one section: its count line, its list and what shows when the list is empty. */
final class ChatResultPage extends LinearLayout {
    final ListView list;
    final ChatSearchRows rows;
    final TextView coverage;
    final TextView keepSearching;
    final TextView status;
    final LinearLayout emptyState;
    final ImageView emptyIcon;
    final TextView emptyTitle;
    final TextView emptyBody;
    final TextView emptyAction;
    final FrameLayout listStage;
    final ChatStickyDate stickyDate;

    /** What the rows were built from. */
    int version = -1;
    int limit;
    boolean recents;
    boolean skeletons;
    String key;
    /** The question these rows answer. A new question starts the list at the top. */
    String question;

    ChatResultPage(Context ctx, int background, int limit, ChatSearchRows rows, Runnable onKeepSearching) {
        super(ctx);
        this.rows = rows;
        this.limit = limit;
        setOrientation(VERTICAL);
        int foreground = color(ctx, "rdt_body_text_color");
        int secondary = color(ctx, "rdt_meta_text_color");
        int primary = accent(ctx);

        // Scope + settled count line (always keeps room name in single-room scope)
        status = text(ctx, "Body.Small");
        status.setTextColor(secondary);
        status.setGravity(Gravity.CENTER_VERTICAL);
        status.setMinHeight(dp(ctx, 28));
        status.setPaddingRelative(dp(ctx, 16), dp(ctx, 4), dp(ctx, 16), dp(ctx, 4));
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        addView(status, new LayoutParams(-1, -2));

        // Centered empty / error state with muted icon, bold title, muted helper text, and optional action pill
        emptyState = new LinearLayout(ctx);
        emptyState.setOrientation(VERTICAL);
        emptyState.setGravity(Gravity.CENTER);
        emptyState.setPadding(dp(ctx, 32), dp(ctx, 24), dp(ctx, 32), dp(ctx, 64));
        emptyState.setVisibility(GONE);

        emptyIcon = new ImageView(ctx);
        emptyIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        emptyIcon.setImageResource(icon(ctx, "icon_search_24"));
        emptyIcon.setImageTintList(ColorStateList.valueOf(secondary));
        emptyIcon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LayoutParams iconLp = new LayoutParams(dp(ctx, 44), dp(ctx, 44));
        iconLp.bottomMargin = dp(ctx, 14);
        emptyState.addView(emptyIcon, iconLp);

        emptyTitle = text(ctx, "Body.H3");
        emptyTitle.setTypeface(emptyTitle.getTypeface(), Typeface.BOLD);
        emptyTitle.setTextColor(foreground);
        emptyTitle.setGravity(Gravity.CENTER);
        emptyState.addView(emptyTitle);

        emptyBody = text(ctx, "Body.Small");
        emptyBody.setTextColor(secondary);
        emptyBody.setGravity(Gravity.CENTER);
        emptyBody.setPadding(0, dp(ctx, 6), 0, dp(ctx, 16));
        emptyState.addView(emptyBody);

        emptyAction = text(ctx, "Body.Small");
        emptyAction.setTextColor(primary);
        emptyAction.setTypeface(emptyAction.getTypeface(), Typeface.BOLD);
        emptyAction.setGravity(Gravity.CENTER);
        emptyAction.setMinHeight(dp(ctx, 44));
        emptyAction.setPaddingRelative(dp(ctx, 20), dp(ctx, 8), dp(ctx, 20), dp(ctx, 8));
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(dp(ctx, 22));
        pill.setStroke(dp(ctx, 1), primary);
        emptyAction.setBackground(pill);
        emptyAction.setForeground(ctx.getDrawable(attribute(ctx, android.R.attr.selectableItemBackground)));
        emptyAction.setVisibility(GONE);
        emptyState.addView(emptyAction, new LayoutParams(-2, -2));
        addView(emptyState, new LayoutParams(-1, 0, 1));

        list = new ListView(ctx);
        list.setDivider(null);
        list.setSelector(attribute(ctx, android.R.attr.selectableItemBackground));
        list.setClipToPadding(false);
        list.setDefaultFocusHighlightEnabled(false);

        LinearLayout footer = new LinearLayout(ctx);
        footer.setOrientation(HORIZONTAL);
        footer.setGravity(Gravity.CENTER);
        footer.setPaddingRelative(dp(ctx, 8), 0, dp(ctx, 8), 0);

        coverage = text(ctx, "Body.Small");
        coverage.setTextColor(secondary);
        coverage.setGravity(Gravity.CENTER);
        coverage.setMinHeight(dp(ctx, 40));
        coverage.setPaddingRelative(dp(ctx, 8), dp(ctx, 4), dp(ctx, 8), dp(ctx, 4));
        footer.addView(coverage, new LayoutParams(-2, -2));

        keepSearching = text(ctx, "Body.Small");
        keepSearching.setText(string(ctx, "keep_searching"));
        keepSearching.setTextColor(primary);
        keepSearching.setTypeface(keepSearching.getTypeface(), Typeface.BOLD);
        keepSearching.setGravity(Gravity.CENTER);
        keepSearching.setMinHeight(dp(ctx, 48));
        keepSearching.setPaddingRelative(dp(ctx, 8), dp(ctx, 4), dp(ctx, 8), dp(ctx, 4));
        keepSearching.setForeground(ctx.getDrawable(attribute(ctx, android.R.attr.selectableItemBackground)));
        keepSearching.setVisibility(GONE);
        if (Diagnostics.RECORDING) Diagnostics.watch(keepSearching, "results.continue");
        keepSearching.setOnClickListener(v -> onKeepSearching.run());
        footer.addView(keepSearching, new LayoutParams(-2, -2));

        list.addFooterView(footer, null, false);
        list.setAdapter(rows);

        // The pinned day header floats above the scrolling rows.
        listStage = new FrameLayout(ctx);
        listStage.addView(list, new FrameLayout.LayoutParams(-1, -1));
        stickyDate = new ChatStickyDate(ctx, background);
        listStage.addView(stickyDate, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));
        addView(listStage, new LayoutParams(-1, 0, 1));
    }
}
