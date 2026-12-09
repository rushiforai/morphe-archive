package oto.lastfm;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.NumberFormat;
import java.util.EnumMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class Stats {
    private static final int NATIVE_SCROLL = 0x7f0a0393;
    private static final int NATIVE_PROGRESS = 0x7f0a0621;
    private static final int NATIVE_EMPTY = 0x7f0a023e;
    private static final int SCREEN_TITLE = 0x7f14042e;
    private static final int HEADLINE = 0x7f1503fd;
    private static final int SECTION_TITLE = 0x7f150418;
    private static final int BODY = 0x7f150405;
    private static final int SUPPORTING = 0x7f150403;
    private static final int CARD = 0x7f080187;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService REQUESTS = Executors.newSingleThreadExecutor();
    private static final String[] PERIOD_LABELS = {"7 giorni", "1 mese", "Sempre"};

    private Stats() {}

    public static void attach(View root) {
        LastFm manager = LastFm.get(root.getContext());
        manager.database.execute(() -> MAIN.post(() -> {
            if (manager.account.linked()) root.post(() -> show(root, manager));
        }));
    }

    private static void show(View root, LastFm manager) {
        LastFm.Account account = manager.account;
        if (!account.linked() || !(root instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) root;
        View original = parent.findViewById(NATIVE_SCROLL);
        View progress = parent.findViewById(NATIVE_PROGRESS);
        View empty = parent.findViewById(NATIVE_EMPTY);
        if (original == null || original.getParent() != parent || progress == null || empty == null) return;

        Context context = root.getContext();
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setNestedScrollingEnabled(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setPadding(original.getPaddingLeft(), original.getPaddingTop(),
                original.getPaddingRight(), original.getPaddingBottom());
        scroll.setClipToPadding(false);
        LinearLayout page = column(context);
        int inset = dp(context, 20);
        page.setPadding(inset, dp(context, 4), inset, inset);
        scroll.addView(page);
        addText(page, context.getString(SCREEN_TITLE), HEADLINE, 0).setAccessibilityHeading(true);
        TextView source = addText(page, "Dati da Last.fm", SECTION_TITLE, 8);
        source.setTextColor(Color.WHITE);
        source.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        GradientDrawable badge = new GradientDrawable();
        badge.setCornerRadius(dp(context, 16));
        badge.setColor(0xffa70918);
        source.setBackground(badge);
        addText(page, account.user, SUPPORTING, 8);

        ViewGroup.LayoutParams params = original.getLayoutParams();
        int index = parent.indexOfChild(original);
        parent.removeView(original);
        parent.removeView(progress);
        parent.removeView(empty);
        parent.addView(scroll, index, params);
        new Screen(page, manager, account);
    }

    private static final class Screen implements View.OnAttachStateChangeListener {
        private final LastFm manager;
        private final LastFm.Account account;
        private final LinearLayout results;
        private final Button[] periods = new Button[PERIOD_LABELS.length];
        private final EnumMap<LastFmClient.Period, LastFmClient.Statistics> loaded =
                new EnumMap<>(LastFmClient.Period.class);
        private LastFmClient.Period selected = LastFmClient.Period.WEEK;
        private Future<?> request;
        private int generation;

        Screen(LinearLayout page, LastFm manager, LastFm.Account account) {
            this.manager = manager;
            this.account = account;
            Context context = page.getContext();
            LinearLayout choices = new LinearLayout(context);
            LinearLayout.LayoutParams choiceParams = new LinearLayout.LayoutParams(-1, -2);
            choiceParams.topMargin = dp(context, 12);
            page.addView(choices, choiceParams);
            for (LastFmClient.Period period : LastFmClient.Period.values()) {
                Button button = new Button(context);
                button.setText(PERIOD_LABELS[period.ordinal()]);
                button.setAllCaps(false);
                button.setTextAppearance(BODY);
                button.setMinimumWidth(0);
                button.setOnClickListener(view -> load(period));
                choices.addView(button, new LinearLayout.LayoutParams(0, -2, 1));
                periods[period.ordinal()] = button;
            }
            results = column(context);
            page.addView(results);
            page.addOnAttachStateChangeListener(this);
            if (page.isAttachedToWindow()) load(selected);
        }

        @Override public void onViewAttachedToWindow(View view) { load(selected); }

        @Override public void onViewDetachedFromWindow(View view) {
            generation++;
            if (request != null) request.cancel(true);
        }

        private void load(LastFmClient.Period period) {
            selected = period;
            int current = ++generation;
            if (request != null) request.cancel(true);
            for (int i = 0; i < periods.length; i++) periods[i].setEnabled(i != period.ordinal());
            results.removeAllViews();
            LastFmClient.Statistics cached = loaded.get(period);
            if (cached != null) {
                display(cached);
                return;
            }
            addText(results, "Caricamento statistiche Last.fm…", BODY, 16);
            request = REQUESTS.submit(() -> {
                LastFmClient.Statistics data;
                try {
                    data = account.client().statistics(account.user, period);
                } catch (Exception ignored) {
                    data = null;
                }
                LastFmClient.Statistics snapshot = data;
                MAIN.post(() -> {
                    if (current != generation || !results.isAttachedToWindow()) return;
                    LastFm.Account active = manager.account;
                    if (!active.linked() || !active.id().equals(account.id())) return;
                    results.removeAllViews();
                    if (snapshot != null) {
                        loaded.put(period, snapshot);
                        display(snapshot);
                    } else {
                        addText(results, "Impossibile caricare le statistiche Last.fm.", BODY, 16);
                        Button retry = new Button(results.getContext());
                        retry.setText("Riprova");
                        retry.setAllCaps(false);
                        retry.setOnClickListener(view -> load(period));
                        results.addView(retry, new LinearLayout.LayoutParams(-2, -2));
                    }
                });
            });
        }

        private void display(LastFmClient.Statistics data) {
            LinearLayout total = card("Scrobble totali");
            addText(total, NumberFormat.getIntegerInstance().format(data.total), HEADLINE, 4);
            ranking("Brani più ascoltati", data.tracks);
            ranking("Artisti più ascoltati", data.artists);
            ranking("Album più ascoltati", data.albums);
        }

        private LinearLayout card(String title) {
            Context context = results.getContext();
            LinearLayout card = column(context);
            card.setBackgroundResource(CARD);
            int inset = dp(context, 16);
            card.setPadding(inset, inset, inset, inset);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.topMargin = dp(context, 12);
            results.addView(card, params);
            addText(card, title, SECTION_TITLE, 0).setAccessibilityHeading(true);
            return card;
        }

        private void ranking(String title, List<LastFmClient.Rank> ranks) {
            LinearLayout card = card(title);
            if (ranks.isEmpty()) addText(card, "Nessun ascolto nel periodo", SUPPORTING, 8);
            NumberFormat format = NumberFormat.getIntegerInstance();
            for (LastFmClient.Rank item : ranks) {
                Context context = card.getContext();
                LinearLayout row = new LinearLayout(context);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                params.topMargin = dp(context, 12);
                card.addView(row, params);
                LinearLayout names = column(context);
                names.setPaddingRelative(0, 0, dp(context, 12), 0);
                row.addView(names, new LinearLayout.LayoutParams(0, -2, 1));
                addText(names, item.name, BODY, 0);
                if (!item.artist.isEmpty()) addText(names, item.artist, SUPPORTING, 2);
                addText(row, format.format(item.plays), BODY, 0);
            }
        }
    }

    private static LinearLayout column(Context context) {
        LinearLayout group = new LinearLayout(context);
        group.setOrientation(LinearLayout.VERTICAL);
        return group;
    }

    private static TextView addText(LinearLayout group, String value, int appearance, int top) {
        Context context = group.getContext();
        TextView text = new TextView(context);
        text.setTextAppearance(appearance);
        text.setText(value);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.topMargin = dp(context, top);
        group.addView(text, params);
        return text;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
