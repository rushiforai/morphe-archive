package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * Local recent search history (SharedPreferences), shown on the search landing
 * page and search input pages. Supports add, single delete and clear all.
 */
final class SearchHistory {

    interface Listener {
        void onQuerySelected(String query);
    }

    static final String KIND_TWEETS = "tweets";
    static final String KIND_USERS = "users";
    private static final String PREFS = "f4t_harpy";
    private static final String KEY_PREFIX = "recentSearchQueriesV2_";
    private static final String KEY_MIGRATED_PREFIX = "recentSearchMigratedV1_";
    private static final int MAX_ITEMS = 12;

    private static android.content.SharedPreferences prefs(Context context) {
        Context app = context.getApplicationContext();
        return (app != null ? app : context).getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String normalizedKind(String kind) {
        return KIND_USERS.equals(kind) ? KIND_USERS : KIND_TWEETS;
    }

    private static String legacyKeyFor(String kind) {
        return KEY_PREFIX + normalizedKind(kind);
    }

    private static String keyFor(Context context, String kind) {
        return KEY_PREFIX + normalizedKind(kind) + "_" + HarpyAccount.activeScopeKey(context);
    }

    private SearchHistory() {
    }

    static List<String> load(Context context, String kind) {
        List<String> out = new ArrayList<>();
        if (context == null) return out;
        try {
            android.content.SharedPreferences p = prefs(context);
            String scope = HarpyAccount.activeScopeKey(context);
            String scopedKey = keyFor(context, kind);
            String migratedKey = KEY_MIGRATED_PREFIX + normalizedKind(kind);
            String raw;
            if (p.contains(scopedKey)) {
                raw = p.getString(scopedKey, null);
            } else if (!"u_0".equals(scope)
                    && !p.getBoolean(migratedKey, false)
                    && p.contains(legacyKeyFor(kind))) {
                raw = p.getString(legacyKeyFor(kind), null);
                p.edit()
                        .putString(scopedKey, raw != null ? raw : "[]")
                        .putBoolean(migratedKey, true)
                        .apply();
            } else {
                raw = null;
            }
            if (raw == null || raw.isEmpty()) return out;
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                String q = array.optString(i, "").trim();
                if (!q.isEmpty()) out.add(q);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    static void add(Context context, String kind, String query) {
        if (context == null || query == null) return;
        String value = query.trim();
        if (value.isEmpty()) return;
        List<String> list = load(context, kind);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).equalsIgnoreCase(value)) list.remove(i);
        }
        list.add(0, value);
        while (list.size() > MAX_ITEMS) list.remove(list.size() - 1);
        save(context, kind, list);
    }

    static void remove(Context context, String kind, String query) {
        if (context == null || query == null) return;
        List<String> list = load(context, kind);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).equalsIgnoreCase(query.trim())) list.remove(i);
        }
        save(context, kind, list);
    }

    static void clear(Context context, String kind) {
        if (context == null) return;
        try {
            prefs(context).edit()
                    .putString(keyFor(context, kind), "[]")
                    .putBoolean(KEY_MIGRATED_PREFIX + normalizedKind(kind), true)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static void save(Context context, String kind, List<String> list) {
        try {
            JSONArray array = new JSONArray();
            for (String q : list) array.put(q);
            prefs(context).edit()
                    .putString(keyFor(context, kind), array.toString())
                    .putBoolean(KEY_MIGRATED_PREFIX + normalizedKind(kind), true)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    /** Builds a self-refreshing recent-searches section; hidden when empty. */
    static LinearLayout buildRecentSection(final Activity activity, final HarpyTheme theme,
                                           final String kind, final Listener listener) {
        final LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        fillSection(box, activity, theme, kind, listener);
        return box;
    }

    private static void fillSection(final LinearLayout box, final Activity activity,
                                    final HarpyTheme theme, final String kind,
                                    final Listener listener) {
        box.removeAllViews();
        final List<String> history = load(activity, kind);
        if (history.isEmpty()) {
            box.setVisibility(View.GONE);
            return;
        }
        box.setVisibility(View.VISIBLE);
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(activity, 4), 0, dp(activity, 4), dp(activity, 6));
        TextView title = new TextView(activity);
        title.setText(KIND_USERS.equals(kind)
                ? HarpyI18n.t("search.recent_user_searches", "recent user searches")
                : HarpyI18n.t("search.recent_tweet_searches", "recent tweet searches"));
        title.setTextSize(15);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.subtext);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView clear = new TextView(activity);
        clear.setText(HarpyI18n.t("search.clear_recent", "clear"));
        clear.setTextSize(14);
        clear.setTypeface(Fonts.comfortaa(activity, false));
        clear.setTextColor(theme.primary);
        clear.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 4), dp(activity, 4));
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SearchHistory.clear(activity, kind);
                fillSection(box, activity, theme, kind, listener);
            }
        });
        header.addView(clear);
        box.addView(header);

        for (final String query : history) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 8), dp(activity, 10));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.alternateCard);
            bg.setCornerRadius(dp(activity, 12));
            row.setBackground(bg);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            rowParams.bottomMargin = dp(activity, 6);
            row.setLayoutParams(rowParams);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) listener.onQuerySelected(query);
                }
            });

            ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.SEARCH,
                    dp(activity, 16), theme.subtext);
            row.addView(icon, new LinearLayout.LayoutParams(dp(activity, 16), dp(activity, 16)));

            TextView text = new TextView(activity);
            text.setText(query);
            text.setTextSize(15);
            text.setTypeface(Fonts.openSans(activity, false));
            text.setTextColor(theme.text);
            text.setSingleLine(true);
            text.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
            tp.leftMargin = dp(activity, 10);
            row.addView(text, tp);

            ImageView remove = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE,
                    dp(activity, 14), theme.subtext);
            remove.setPadding(dp(activity, 8), dp(activity, 8),
                    dp(activity, 8), dp(activity, 8));
            remove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SearchHistory.remove(activity, kind, query);
                    fillSection(box, activity, theme, kind, listener);
                }
            });
            row.addView(remove, new LinearLayout.LayoutParams(
                    dp(activity, 32), dp(activity, 32)));
            box.addView(row);
        }
    }

    private static int dp(Context context, float value) {
        return HarpySpacing.dp(context, value);
    }
}
