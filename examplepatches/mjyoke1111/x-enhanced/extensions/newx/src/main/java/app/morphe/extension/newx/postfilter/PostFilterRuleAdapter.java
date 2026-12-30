package app.morphe.extension.newx.postfilter;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.shared.StringRef;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.newx.ui.Theme;

@SuppressWarnings("deprecation")
final class PostFilterRuleAdapter extends BaseAdapter {
    private static final long HOUR_MS = 3_600_000L;
    private static final long DAY_MS = 86_400_000L;

    interface Listener {
        void edit(PostFilterRule rule);
        void setEnabled(PostFilterRule rule, boolean enabled);
    }

    private final Context context;
    private final Listener listener;
    private List<PostFilterRule> rules = Collections.emptyList();
    private boolean interactionsEnabled = true;

    PostFilterRuleAdapter(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
    }

    void submit(List<PostFilterRule> updatedRules) {
        rules = updatedRules;
        notifyDataSetChanged();
    }

    void setInteractionsEnabled(boolean enabled) {
        if (interactionsEnabled == enabled) return;
        interactionsEnabled = enabled;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return rules.size();
    }

    @Override
    public PostFilterRule getItem(int position) {
        return rules.get(position);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getId().hashCode();
    }

    @Override
    public View getView(int position, View reusableView, ViewGroup parent) {
        Row row;
        if (reusableView instanceof LinearLayout && reusableView.getTag() instanceof Row existing) {
            row = existing;
        } else {
            row = createRow();
            reusableView = row.root;
            reusableView.setTag(row);
        }

        PostFilterRule rule = getItem(position);
        row.phrase.setText(ruleDisplayTitle(rule));
        row.scope.setText(scopeSummary(rule, System.currentTimeMillis()));
        row.enabled.setOnCheckedChangeListener(null);
        row.enabled.setChecked(rule.isEnabled(), false);
        row.enabled.setEnabled(interactionsEnabled);
        row.enabled.setOnCheckedChangeListener(checked -> {
            if (interactionsEnabled) listener.setEnabled(rule, checked);
        });
        reusableView.setEnabled(interactionsEnabled);
        reusableView.setOnClickListener(interactionsEnabled ? ignored -> listener.edit(rule) : null);
        return reusableView;
    }

    private Row createRow() {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setMinimumHeight(Theme.dpToPx(context, 72f));
        root.setPadding(
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 10f),
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 10f)
        );
        SettingsUi.applyRippleBackground(root);

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView phrase = SettingsUi.titleText(context);
        TextView scope = SettingsUi.summaryText(context);
        scope.setPadding(0, Theme.dpToPx(context, 5f), 0, 0);
        labels.addView(phrase);
        labels.addView(scope);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1f);
        labelParams.setMarginEnd(Theme.dpToPx(context, 12f));
        root.addView(labels, labelParams);

        SettingsUi.SwitchControl enabled = new SettingsUi.SwitchControl(context);
        enabled.setInteractive(true);
        enabled.setContentDescription(StringRef.str("piko_newx_post_filtering_rule_enabled"));
        root.addView(enabled, new LinearLayout.LayoutParams(
                Theme.dpToPx(context, 52f),
                Theme.dpToPx(context, 32f)
        ));
        return new Row(root, phrase, scope, enabled);
    }

    static String ruleDisplayTitle(PostFilterRule rule) {
        if (!rule.getPhrase().isEmpty()) {
            return rule.getPhrase();
        }
        List<String> labels = new ArrayList<>(2);
        if (rule.getMediaFilter() != PostFilterRule.MediaFilter.ANY) {
            labels.add(mediaFilterLabel(rule.getMediaFilter()));
        }
        if (!rule.getLanguageFilter().isEmpty()) {
            labels.add(StringRef.str("piko_newx_post_filtering_badge_lang", rule.getLanguageFilter()));
        }
        return labels.isEmpty() ? rule.getPhrase() : String.join(" · ", labels);
    }

    static String mediaFilterLabel(PostFilterRule.MediaFilter mediaFilter) {
        return switch (mediaFilter) {
            case ANY -> StringRef.str("piko_newx_post_filtering_media_any");
            case IMAGES -> StringRef.str("piko_newx_post_filtering_media_images");
            case VIDEOS -> StringRef.str("piko_newx_post_filtering_media_videos");
            case GIFS -> StringRef.str("piko_newx_post_filtering_media_gifs");
            case LINKS_OR_CARDS -> StringRef.str("piko_newx_post_filtering_media_links_or_cards");
            case TEXT_ONLY -> StringRef.str("piko_newx_post_filtering_media_text_only");
            case HAS_ANY_MEDIA -> StringRef.str("piko_newx_post_filtering_media_has_any");
        };
    }

    static String timelineScopeLabel(PostFilterRule.TimelineScope timelineScope) {
        return switch (timelineScope) {
            case ALL -> StringRef.str("piko_newx_post_filtering_timeline_all");
            case FOR_YOU -> StringRef.str("piko_newx_post_filtering_timeline_for_you");
            case FOLLOWING -> StringRef.str("piko_newx_post_filtering_timeline_following");
            case REPLIES -> StringRef.str("piko_newx_post_filtering_timeline_replies");
            case SEARCH -> StringRef.str("piko_newx_post_filtering_timeline_search");
        };
    }

    static String formatExpirationBadge(long expiresAtMs, long nowMs) {
        long remainingMs = expiresAtMs - nowMs;
        if (remainingMs <= 0L) {
            return StringRef.str("piko_newx_post_filtering_badge_expired");
        }
        if (remainingMs < HOUR_MS) {
            return StringRef.str("piko_newx_post_filtering_badge_expires_under_hour");
        }
        if (remainingMs < DAY_MS) {
            long hours = Math.max(1L, Math.min(24L, (remainingMs + (HOUR_MS / 2L)) / HOUR_MS));
            return StringRef.str("piko_newx_post_filtering_badge_expires_hours", hours);
        }
        long days = Math.max(1L, (remainingMs + (DAY_MS / 2L)) / DAY_MS);
        return StringRef.str("piko_newx_post_filtering_badge_expires_days", days);
    }

    private CharSequence scopeSummary(PostFilterRule rule, long nowMs) {
        List<String> parts = new ArrayList<>(10);
        if (!rule.isStandaloneFilter()) {
            if (rule.matchesContent()) parts.add(StringRef.str("piko_newx_post_filtering_scope_content"));
            if (rule.matchesUsernames()) parts.add(StringRef.str("piko_newx_post_filtering_scope_usernames"));
            if (rule.matchesDisplayNames()) parts.add(StringRef.str("piko_newx_post_filtering_scope_display_names"));
            if (rule.matchesUrls()) parts.add(StringRef.str("piko_newx_post_filtering_scope_urls"));
            if (rule.matchesHashtags()) parts.add(StringRef.str("piko_newx_post_filtering_scope_hashtags"));
            if (rule.getMatchMode() == PostFilterRule.MatchMode.WHOLE_WORD) {
                parts.add(StringRef.str("piko_newx_post_filtering_mode_whole_word"));
            } else if (rule.getMatchMode() == PostFilterRule.MatchMode.REGEX) {
                parts.add(StringRef.str("piko_newx_post_filtering_mode_regex"));
            }
            if (rule.isCaseSensitive()) {
                parts.add(StringRef.str("piko_newx_post_filtering_case_sensitive"));
            }
        }
        if (rule.getMediaFilter() != PostFilterRule.MediaFilter.ANY) {
            parts.add("[" + mediaFilterLabel(rule.getMediaFilter()) + "]");
        }
        if (rule.getTimelineScope() != PostFilterRule.TimelineScope.ALL) {
            parts.add("[" + timelineScopeLabel(rule.getTimelineScope()) + "]");
        }
        if (!rule.getLanguageFilter().isEmpty()) {
            parts.add("[" + StringRef.str("piko_newx_post_filtering_badge_lang", rule.getLanguageFilter()) + "]");
        }
        if (rule.getExpiresAtMs() > PostFilterRule.EXPIRES_NEVER) {
            parts.add("[" + formatExpirationBadge(rule.getExpiresAtMs(), nowMs) + "]");
        }
        return String.join(" · ", parts);
    }

    private static final class Row {
        final LinearLayout root;
        final TextView phrase;
        final TextView scope;
        final SettingsUi.SwitchControl enabled;

        Row(
                LinearLayout root,
                TextView phrase,
                TextView scope,
                SettingsUi.SwitchControl enabled
        ) {
            this.root = root;
            this.phrase = phrase;
            this.scope = scope;
            this.enabled = enabled;
        }
    }
}
