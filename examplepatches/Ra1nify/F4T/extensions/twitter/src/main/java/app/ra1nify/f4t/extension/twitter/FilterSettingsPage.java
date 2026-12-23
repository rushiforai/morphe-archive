package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Single-page filter settings (replaces the old preset/selection/editor trio):
 *  - Feed source (For You / Following), part of the filter state.
 *  - Tab 1 Tweet Format: positive per-component display toggles.
 *  - Tab 2 Blacklist: body-text block entries with enable/disable and
 *    optional per-entry regex.
 * Every change applies immediately via {@link Host#onFilterStateChanged()}.
 */
final class FilterSettingsPage implements HarpyPage {

    interface Host {
        void onFilterStateChanged();

        void onFilterClose();
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;

    private View rootView;
    private LinearLayout content;
    private boolean blacklistTab;
    private LinearLayout formatBody;
    private LinearLayout blacklistBody;
    private TextView formatTabBtn;
    private TextView blacklistTabBtn;
    private TextView feedForYouBtn;
    private TextView feedFollowingBtn;
    private EditText blacklistInput;
    private LinearLayout blacklistList;

    FilterSettingsPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ScrollView scroll = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        buildContent();
        rootView = scroll;
        return rootView;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (content == null) return;
        content.removeAllViews();
        buildContent();
    }

    private void buildContent() {
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);
        content.addView(buildHeader());
        content.addView(spacer(16));
        content.addView(buildFeedSourceRow());
        content.addView(spacer(16));
        content.addView(buildTabsRow());
        content.addView(spacer(12));

        formatBody = new LinearLayout(activity);
        formatBody.setOrientation(LinearLayout.VERTICAL);
        buildFormatBody(formatBody);
        content.addView(formatBody);

        blacklistBody = new LinearLayout(activity);
        blacklistBody.setOrientation(LinearLayout.VERTICAL);
        buildBlacklistBody(blacklistBody);
        content.addView(blacklistBody);

        applyTabVisibility();
    }

    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);
        header.setMinimumHeight(dp(56));

        ImageView close = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE, dp(20), theme.text);
        close.setPadding(dp(10), dp(10), dp(10), dp(10));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onFilterClose();
            }
        });
        header.addView(close, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.START));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("filter.timeline_filter", "timeline filter"));
        title.setTextSize(20 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        tp.leftMargin = dp(48);
        tp.rightMargin = dp(48);
        header.addView(title, tp);
        return header;
    }

    // ---- Feed source ----

    private View buildFeedSourceRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(8), dp(4), dp(8));
        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("filter.feed_source", "feed source"));
        label.setTextSize(16);
        label.setTypeface(Fonts.comfortaaLight(activity));
        label.setTextColor(theme.text);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
        feedForYouBtn = feedBtn(HarpyI18n.t("feed.for_you", "For You"), false);
        feedFollowingBtn = feedBtn(HarpyI18n.t("feed.following", "Following"), true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(8);
        feedForYouBtn.setLayoutParams(lp);
        feedFollowingBtn.setLayoutParams(lp);
        row.addView(feedForYouBtn);
        row.addView(feedFollowingBtn);
        restyleFeedSource();
        return row;
    }

    private TextView feedBtn(String label, final boolean following) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(15);
        btn.setPadding(dp(14), dp(8), dp(14), dp(8));
        btn.setBackground(HarpyButtons.cardRipple(activity, theme));
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FilterState state = FilterState.current;
                if (state.followingFeed == following) return;
                state.followingFeed = following;
                restyleFeedSource();
                changed();
            }
        });
        return btn;
    }

    private void restyleFeedSource() {
        if (feedForYouBtn == null || feedFollowingBtn == null) return;
        boolean following = FilterState.current.followingFeed;
        feedForYouBtn.setTextColor(following ? theme.subtext : theme.primary);
        feedFollowingBtn.setTextColor(following ? theme.primary : theme.subtext);
        feedForYouBtn.setTypeface(feedForYouBtn.getTypeface(),
                following ? android.graphics.Typeface.NORMAL : android.graphics.Typeface.BOLD);
        feedFollowingBtn.setTypeface(feedFollowingBtn.getTypeface(),
                following ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }

    // ---- Tabs ----

    private View buildTabsRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        formatTabBtn = tabBtn(HarpyI18n.t("filter.tab_format", "tweet format"), false);
        blacklistTabBtn = tabBtn(HarpyI18n.t("filter.tab_blacklist", "blacklist"), true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        row.addView(formatTabBtn, lp);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, -2, 1f);
        rp.leftMargin = dp(8);
        blacklistTabBtn.setLayoutParams(rp);
        row.addView(blacklistTabBtn);
        restyleTabs();
        return row;
    }

    private TextView tabBtn(String label, final boolean blacklist) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(15);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(12), dp(10), dp(12), dp(10));
        btn.setBackground(outlinedBackground());
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (blacklistTab == blacklist) return;
                blacklistTab = blacklist;
                restyleTabs();
                applyTabVisibility();
            }
        });
        return btn;
    }

    private void restyleTabs() {
        if (formatTabBtn == null || blacklistTabBtn == null) return;
        formatTabBtn.setTextColor(blacklistTab ? theme.subtext : theme.primary);
        blacklistTabBtn.setTextColor(blacklistTab ? theme.primary : theme.subtext);
        formatTabBtn.setTypeface(formatTabBtn.getTypeface(),
                blacklistTab ? android.graphics.Typeface.NORMAL : android.graphics.Typeface.BOLD);
        blacklistTabBtn.setTypeface(blacklistTabBtn.getTypeface(),
                blacklistTab ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }

    private void applyTabVisibility() {
        if (formatBody != null) {
            formatBody.setVisibility(blacklistTab ? View.GONE : View.VISIBLE);
        }
        if (blacklistBody != null) {
            blacklistBody.setVisibility(blacklistTab ? View.VISIBLE : View.GONE);
        }
    }

    // ---- Tweet Format ----

    private void buildFormatBody(LinearLayout body) {
        FilterState state = FilterState.current;
        body.addView(buildSwitchRow(
                HarpyI18n.t("filter.images", "image(s)"), state.showImages, 0));
        body.addView(buildSwitchRow(
                HarpyI18n.t("filter.gif", "gif"), state.showGif, 1));
        body.addView(buildSwitchRow(
                HarpyI18n.t("filter.video", "video"), state.showVideo, 2));
        body.addView(buildSwitchRow(
                HarpyI18n.t("filter.polls", "polls"), state.showPolls, 3));
        body.addView(buildSwitchRow(
                HarpyI18n.t("filter.quotes", "quote tweets"), state.showQuotes, 4));
        body.addView(buildSwitchRow(
                HarpyI18n.t("filter.link_cards", "link cards"), state.showLinkCards, 5));
        body.addView(buildSwitchRow(
                HarpyI18n.t("filter.replies", "replies"), state.showReplies, 6));
        body.addView(buildSwitchRow(
                HarpyI18n.t("filter.retweets", "retweets"), state.showRetweets, 7));
        TextView hint = new TextView(activity);
        hint.setText(HarpyI18n.t("filter.format_hint",
                "unchecked components are hidden; tweets stay visible without them (replies hide the whole tweet)"));
        hint.setTextSize(13);
        hint.setTextColor(theme.subtext);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(12);
        hint.setLayoutParams(hp);
        body.addView(hint);
    }

    private View buildSwitchRow(String label, boolean checked, final int kind) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(8), dp(4), dp(8));
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTypeface(Fonts.comfortaaLight(activity));
        labelView.setTextColor(theme.text);
        row.addView(labelView, new LinearLayout.LayoutParams(0, -2, 1f));
        final HarpySwitch toggle = new HarpySwitch(activity, theme);
        toggle.setChecked(checked);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
        sp.leftMargin = dp(12);
        toggle.setLayoutParams(sp);
        toggle.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                FilterState state = FilterState.current;
                switch (kind) {
                    case 0:
                        state.showImages = isChecked;
                        break;
                    case 1:
                        state.showGif = isChecked;
                        break;
                    case 2:
                        state.showVideo = isChecked;
                        break;
                    case 3:
                        state.showPolls = isChecked;
                        break;
                    case 4:
                        state.showQuotes = isChecked;
                        break;
                    case 5:
                        state.showLinkCards = isChecked;
                        break;
                    case 6:
                        state.showReplies = isChecked;
                        break;
                    default:
                        state.showRetweets = isChecked;
                        break;
                }
                changed();
            }
        });
        row.addView(toggle);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggle.toggle();
            }
        });
        return row;
    }

    // ---- Blacklist ----

    private void buildBlacklistBody(LinearLayout body) {
        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("filter.blacklist_hint",
                "hide tweets whose body text matches any enabled entry"));
        label.setTextSize(13);
        label.setTextColor(theme.subtext);
        body.addView(label);

        LinearLayout inputRow = new LinearLayout(activity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setBackground(outlinedBackground());
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(-1, -2);
        inputParams.topMargin = dp(12);
        body.addView(inputRow, inputParams);

        blacklistInput = new EditText(activity);
        blacklistInput.setBackground(null);
        blacklistInput.setPadding(dp(12), dp(10), dp(4), dp(10));
        blacklistInput.setTextSize(15);
        blacklistInput.setTypeface(Fonts.openSans(activity, false));
        blacklistInput.setTextColor(theme.text);
        blacklistInput.setHint(HarpyI18n.t("filter.blacklist_add_hint", "word or phrase"));
        blacklistInput.setHintTextColor(theme.subtext);
        blacklistInput.setSingleLine(true);
        blacklistInput.setInputType(InputType.TYPE_CLASS_TEXT);
        blacklistInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        inputRow.addView(blacklistInput, new LinearLayout.LayoutParams(0, -2, 1f));
        blacklistInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || actionId == EditorInfo.IME_ACTION_GO
                        || (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER
                        && event.getAction() == android.view.KeyEvent.ACTION_DOWN)) {
                    addBlacklistEntry();
                    return true;
                }
                return false;
            }
        });

        TextView addBtn = new TextView(activity);
        addBtn.setText(HarpyI18n.t("common.add", "add"));
        addBtn.setTextSize(15);
        addBtn.setTypeface(Fonts.comfortaaLight(activity));
        addBtn.setTextColor(theme.primary);
        addBtn.setPadding(dp(12), dp(10), dp(12), dp(10));
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addBlacklistEntry();
            }
        });
        inputRow.addView(addBtn);

        blacklistList = new LinearLayout(activity);
        blacklistList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(-1, -2);
        listParams.topMargin = dp(12);
        body.addView(blacklistList, listParams);
        rebuildBlacklistRows();
    }

    private void addBlacklistEntry() {
        String value = blacklistInput.getText() != null
                ? blacklistInput.getText().toString().trim() : "";
        if (value.isEmpty()) return;
        FilterState.current.blacklist.add(new FilterState.Entry(value, true, false));
        blacklistInput.setText("");
        rebuildBlacklistRows();
        changed();
    }

    private void rebuildBlacklistRows() {
        if (blacklistList == null) return;
        blacklistList.removeAllViews();
        final FilterState state = FilterState.current;
        for (final FilterState.Entry entry : new ArrayList<>(state.blacklist)) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(6), dp(12), dp(6));
            row.setBackground(outlinedBackground());
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            rowParams.topMargin = dp(4);
            row.setLayoutParams(rowParams);

            TextView text = new TextView(activity);
            text.setText(entry.text);
            text.setTextSize(15);
            text.setTypeface(Fonts.openSans(activity, false));
            text.setTextColor(entry.enabled ? theme.text : theme.subtext);
            text.setSingleLine(true);
            text.setEllipsize(android.text.TextUtils.TruncateAt.END);
            row.addView(text, new LinearLayout.LayoutParams(0, -2, 1f));

            final TextView regexBtn = new TextView(activity);
            regexBtn.setText(".*");
            regexBtn.setTextSize(14);
            regexBtn.setPadding(dp(8), dp(4), dp(8), dp(4));
            regexBtn.setTextColor(entry.regex ? theme.primary : theme.subtext);
            regexBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    entry.regex = !entry.regex;
                    regexBtn.setTextColor(entry.regex ? theme.primary : theme.subtext);
                    changed();
                }
            });
            row.addView(regexBtn);

            final HarpySwitch toggle = new HarpySwitch(activity, theme);
            toggle.setChecked(entry.enabled);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
            sp.leftMargin = dp(8);
            toggle.setLayoutParams(sp);
            toggle.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                    entry.enabled = isChecked;
                    rebuildBlacklistRows();
                    changed();
                }
            });
            row.addView(toggle);

            TextView remove = new TextView(activity);
            remove.setText("✕");
            remove.setTextSize(15);
            remove.setTextColor(theme.subtext);
            remove.setPadding(dp(10), dp(4), dp(4), dp(4));
            remove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    state.blacklist.remove(entry);
                    rebuildBlacklistRows();
                    changed();
                }
            });
            row.addView(remove);
            blacklistList.addView(row);
        }
    }

    private void changed() {
        FilterState.current.invalidateCache();
        host.onFilterStateChanged();
    }

    private GradientDrawable outlinedBackground() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0x00000000);
        d.setCornerRadius(dp(12));
        d.setStroke(dp(1), theme.divider);
        return d;
    }

    private View spacer(int dpValue) {
        View view = new View(activity);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(dpValue)));
        return view;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
