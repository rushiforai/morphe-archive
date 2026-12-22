package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.tweakbox.extension.reddit.ChatSearchMode.Tab;
import java.util.function.Consumer;

/** Tab strip, warnings and suggestion states above the paged results. */
final class ChatSearchPanel extends LinearLayout {
    private final Activity activity;
    final HorizontalScrollView tabScroller;
    private final LinearLayout tabStrip;
    private final TextView singleTabHeading;
    private final TextView warningBanner;
    final ChatSectionPager pager;
    private Tab lastRevealedTab;

    ChatSearchPanel(Activity ctx, int background, int lineColor, ChatSectionPager.Host turns) {
        super(ctx);
        activity = ctx;
        int foreground = color(ctx, "rdt_body_text_color");

        setOrientation(LinearLayout.VERTICAL);
        setBackgroundColor(background);
        setClickable(true);

        // Single horizontally scrollable category tab strip
        tabScroller = new HorizontalScrollView(ctx);
        tabScroller.setHorizontalScrollBarEnabled(false);
        tabScroller.setFillViewport(false);
        tabScroller.setFocusable(false);
        // A tab shows its state with the underline alone.
        tabScroller.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        tabStrip = new ChatSearchTabs.Strip(ctx);
        tabStrip.setPaddingRelative(dp(ctx, 8), 0, dp(ctx, 24), 0);
        tabScroller.addView(tabStrip, new ViewGroup.LayoutParams(-2, -2));
        addView(tabScroller, new LinearLayout.LayoutParams(-1, -2));

        // Heading shown when active filters narrow down to a single category
        singleTabHeading = text(ctx, "Body.Small");
        singleTabHeading.setTypeface(singleTabHeading.getTypeface(), Typeface.BOLD);
        singleTabHeading.setTextColor(foreground);
        singleTabHeading.setGravity(Gravity.CENTER_VERTICAL);
        singleTabHeading.setMinHeight(dp(ctx, 44));
        singleTabHeading.setPaddingRelative(dp(ctx, 16), dp(ctx, 6), dp(ctx, 16), dp(ctx, 6));
        singleTabHeading.setVisibility(View.GONE);
        addView(singleTabHeading);

        View divider = new View(ctx);
        divider.setBackgroundColor(lineColor);
        addView(divider, new LinearLayout.LayoutParams(-1, Math.max(1, dp(ctx, 1) / 2)));

        // Inline warning banner for scope conflict / unsupported operator / invalid date
        warningBanner = text(ctx, "Body.Small");
        warningBanner.setTextColor(color(ctx, "rdt_ds_color_caution"));
        warningBanner.setPaddingRelative(dp(ctx, 16), dp(ctx, 8), dp(ctx, 16), dp(ctx, 8));
        warningBanner.setVisibility(View.GONE);
        addView(warningBanner);

        pager = new ChatSectionPager(ctx, turns);
        addView(pager, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    void showSuggestions(ChatResultPage page) {
        tabScroller.setVisibility(View.GONE);
        singleTabHeading.setVisibility(View.GONE);
        warningBanner.setVisibility(View.GONE);
        page.status.setVisibility(View.GONE);
        page.coverage.setVisibility(View.GONE);
        page.keepSearching.setVisibility(View.GONE);
        if (page.stickyDate != null) page.stickyDate.setVisibility(View.INVISIBLE);
    }

    void showSuggestionState(ChatResultPage page, ChatFilters.DraftFilter draftFilter, boolean empty) {
        if (empty) {
            page.emptyState.setVisibility(View.VISIBLE);
            page.emptyIcon.setImageResource(icon(activity, "icon_search_24"));
            page.emptyTitle.setText(string(activity, draftFilter == ChatFilters.DraftFilter.IN_CHAT
                    || draftFilter == ChatFilters.DraftFilter.KIND
                    ? "no_chats" : "no_senders"));
            page.emptyBody.setText(string(activity, draftFilter == ChatFilters.DraftFilter.IN_CHAT
                    || draftFilter == ChatFilters.DraftFilter.KIND
                    ? "empty_chats_hint" : "empty_members_hint"));
            page.emptyBody.setVisibility(View.VISIBLE);
            page.emptyAction.setVisibility(View.GONE);
            page.listStage.setVisibility(View.GONE);
            page.list.setVisibility(View.GONE);
        } else {
            page.emptyState.setVisibility(View.GONE);
            page.listStage.setVisibility(View.VISIBLE);
            page.list.setVisibility(View.VISIBLE);
        }
    }

    void move(Tab from, float remaining) {
        ChatSearchTabs.move(tabStrip, from, remaining);
    }

    void rebuildTabs(ChatSearchSelection selection, int people, int messages,
                     boolean restoringHeader, Consumer<Tab> selectTab) {
        ChatSearchTabs.render(activity, tabScroller, tabStrip, singleTabHeading, selection.visibleTabs(), selection.tab,
                lastRevealedTab != selection.tab && !restoringHeader,
                tab -> tabLabel(tab, selection.searching(), people, messages), selectTab);
        lastRevealedTab = selection.tab;
    }

    private String tabLabel(Tab tab, boolean typed, int people, int messages) {
        switch (tab) {
            case ALL: return activity.getString(string(activity, "tab_all"));
            case CHATS: return typed || people > 0
                    ? activity.getString(string(activity, "tab_chats_count"), people)
                    : activity.getString(string(activity, "tab_chats"));
            case MEMBERS: return typed
                    ? activity.getString(string(activity, "tab_members_count"), people)
                    : activity.getString(string(activity, "tab_members"));
            case MESSAGES: return typed
                    ? activity.getString(string(activity, "tab_messages_count"), messages)
                    : activity.getString(string(activity, "tab_messages"));
            case MEDIA: return activity.getString(string(activity, "tab_media"));
            case PINS: return activity.getString(string(activity, "tab_pins"));
            case LINKS: return activity.getString(string(activity, "tab_links"));
            default: return "";
        }
    }

    void renderWarning(String activeWarningKey, String activeWarningArg) {
        if (activeWarningKey == null) {
            warningBanner.setVisibility(View.GONE);
            return;
        }
        String arg = activeWarningArg == null ? "" : activeWarningArg;
        warningBanner.setText(activity.getString(string(activity, activeWarningKey), arg));
        warningBanner.setVisibility(View.VISIBLE);
    }
}
