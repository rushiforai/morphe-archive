package dev.roa.extension.github;

import android.app.Activity;
import android.app.Dialog;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Logger;

/**
 * Feed diario de repositorios en tendencia con paneles system24 y estética Catppuccin Mocha.
 */
public final class TrendingFeedDialog {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    public static void show(Activity activity) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            RoaSettings.init(activity);
            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setBackgroundColor(MochaUi.CRUST);
            int pad = MochaUi.dp(activity, 10);
            body.setPadding(pad, pad, pad, pad);

            // Panel: quick jump
            LinearLayout jumpRow = new LinearLayout(activity);
            jumpRow.setOrientation(LinearLayout.HORIZONTAL);
            jumpRow.setGravity(Gravity.CENTER_VERTICAL);
            EditText repoInput = MochaUi.input(activity, "owner/repo", RoaSettings.LAST_REPO.get());
            repoInput.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            jumpRow.addView(repoInput);
            MochaUi.addHorizontalGap(jumpRow, activity, 5);
            jumpRow.addView(MochaUi.button(activity, "app", MochaUi.MAUVE_TINT, MochaUi.MAUVE, MochaUi.MAUVE, v ->
                    GitHubNavigator.openRepoInApp(activity, repoInput.getText().toString())));
            MochaUi.addHorizontalGap(jumpRow, activity, 4);
            jumpRow.addView(MochaUi.button(activity, "web", MochaUi.BLUE_TINT, MochaUi.BLUE, MochaUi.BLUE, v -> {
                String clean = GitHubNavigator.normalizeOwnerRepo(repoInput.getText().toString());
                if (clean.isEmpty()) {
                    GitHubNavigator.toast(activity, "[err] owner/repo");
                    return;
                }
                RoaSettings.LAST_REPO.save(clean);
                GitHubNavigator.openInEnhancedWebView(activity, "https://github.com/" + clean, clean);
            }));
            body.addView(MochaUi.framedPanel(activity, "quick jump", jumpRow, false));

            // Panel: filters
            LinearLayout filterRow = new LinearLayout(activity);
            filterRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout listContainer = new LinearLayout(activity);
            listContainer.setOrientation(LinearLayout.VERTICAL);

            TextView statusView = MochaUi.monoText(activity, "cargando...", 10.5f, MochaUi.SUBTEXT0, false);
            LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            statusLp.bottomMargin = MochaUi.dp(activity, 6);
            statusView.setLayoutParams(statusLp);

            final TextView[] srcBtnHolder = new TextView[1];
            final TextView[] periodBtnHolder = new TextView[1];
            final TextView[] langBtnHolder = new TextView[1];
            final Runnable[] reloadRef = new Runnable[1];
            final boolean[] forceNext = {false};
            final Dialog[] dialogHolder = new Dialog[1];

            reloadRef[0] = () -> {
                String source = RoaSettings.TRENDING_SOURCE.get();
                String period = RoaSettings.TRENDING_PERIOD.get();
                String lang = RoaSettings.TRENDING_LANGUAGE.get();
                boolean force = forceNext[0];
                forceNext[0] = false;

                srcBtnHolder[0].setText(TrendingFetcher.sourceLabel(source));
                periodBtnHolder[0].setText(period);
                langBtnHolder[0].setText(lang);

                statusView.setText("cargando " + TrendingFetcher.sourceLabel(source) + " · " + period + " · " + lang + " ...");
                listContainer.removeAllViews();

                EXECUTOR.execute(() -> {
                    TrendingFetcher.FetchResult result = TrendingFetcher.fetch(source, period, lang, force);
                    activity.runOnUiThread(() -> {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        Dialog d = dialogHolder[0];
                        if (d != null && !d.isShowing()) return;
                        try {
                            renderResults(activity, listContainer, statusView, result, source);
                        } catch (Throwable ex) {
                            Logger.printException(() -> "TrendingFeedDialog renderResults failure", ex);
                        }
                    });
                });
            };

            srcBtnHolder[0] = MochaUi.button(activity, "trending", MochaUi.MAUVE_TINT, MochaUi.MAUVE, MochaUi.MAUVE, v -> {
                RoaSettings.TRENDING_SOURCE.save(RoaSettings.nextValue(RoaSettings.TRENDING_SOURCE.get(), TrendingFetcher.SOURCES));
                reloadRef[0].run();
            });
            srcBtnHolder[0].setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));

            periodBtnHolder[0] = MochaUi.button(activity, "daily", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0, v -> {
                RoaSettings.TRENDING_PERIOD.save(RoaSettings.nextValue(RoaSettings.TRENDING_PERIOD.get(), TrendingFetcher.PERIODS));
                reloadRef[0].run();
            });
            periodBtnHolder[0].setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));

            langBtnHolder[0] = MochaUi.button(activity, "all", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0, v -> {
                RoaSettings.TRENDING_LANGUAGE.save(RoaSettings.nextValue(RoaSettings.TRENDING_LANGUAGE.get(), TrendingFetcher.LANGUAGES));
                reloadRef[0].run();
            });
            langBtnHolder[0].setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

            TextView refreshBtn = MochaUi.button(activity, "↻", MochaUi.CRUST, MochaUi.TEXT, MochaUi.SURFACE0, v -> {
                forceNext[0] = true;
                reloadRef[0].run();
            });

            filterRow.addView(srcBtnHolder[0]);
            MochaUi.addHorizontalGap(filterRow, activity, 4);
            filterRow.addView(periodBtnHolder[0]);
            MochaUi.addHorizontalGap(filterRow, activity, 4);
            filterRow.addView(langBtnHolder[0]);
            MochaUi.addHorizontalGap(filterRow, activity, 4);
            filterRow.addView(refreshBtn);

            body.addView(MochaUi.framedPanel(activity, "filters", filterRow, false));

            // Panel: browse (foco principal en Mauve, como en la captura de system24)
            LinearLayout browseContent = new LinearLayout(activity);
            browseContent.setOrientation(LinearLayout.VERTICAL);
            browseContent.addView(statusView);

            ScrollView scroll = new ScrollView(activity);
            scroll.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
            ));
            scroll.addView(listContainer);
            browseContent.addView(scroll);

            FrameLayout browsePanel = MochaUi.framedPanel(activity, "browse", browseContent, true);
            browsePanel.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
            ));
            // Asegura que el contenedor interno del panel también se estire verticalmente.
            View inner = browsePanel.getChildAt(0);
            if (inner instanceof FrameLayout) {
                FrameLayout.LayoutParams innerLp = (FrameLayout.LayoutParams) inner.getLayoutParams();
                innerLp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                inner.setLayoutParams(innerLp);
                browseContent.setLayoutParams(new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                ));
            }
            body.addView(browsePanel);

            Dialog dialog = MochaUi.createMochaDialog(activity, "roa :: trending feed", body, true);
            dialogHolder[0] = dialog;
            dialog.show();
            reloadRef[0].run();
        } catch (Throwable ex) {
            Logger.printException(() -> "TrendingFeedDialog.show failure", ex);
            if (activity != null) {
                GitHubNavigator.toast(activity, "[err] trending no disponible");
            }
        }
    }

    private static void renderResults(
            Activity activity,
            LinearLayout container,
            TextView statusView,
            TrendingFetcher.FetchResult result,
            String requestedSource
    ) {
        container.removeAllViews();
        List<TrendingFetcher.TrendingRepo> repos = result.repos;
        if (repos.isEmpty()) {
            statusView.setText("sin resultados · revisa tu conexión o pulsa ↻");
            return;
        }

        String meta = repos.size() + " repos · " + TrendingFetcher.sourceLabel(result.actualSource);
        if (!result.actualSource.equals(requestedSource)) {
            meta += " (respaldo)";
        }
        if (result.fromCache) {
            meta += " · caché";
        }
        statusView.setText(meta);

        for (int i = 0; i < repos.size(); i++) {
            TrendingFetcher.TrendingRepo repo = repos.get(i);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            if (i == 0) {
                card.setBackground(MochaUi.leftAccentBox(activity, MochaUi.CRUST, MochaUi.MAUVE, MochaUi.MAUVE));
            } else {
                card.setBackground(MochaUi.box(MochaUi.CRUST, MochaUi.SURFACE0, 1f, activity));
            }
            int cp = MochaUi.dp(activity, 9);
            card.setPadding(i == 0 ? MochaUi.dp(activity, 12) : cp, cp, cp, cp);
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cardLp.bottomMargin = MochaUi.dp(activity, 6);
            card.setLayoutParams(cardLp);

            TextView title = MochaUi.monoText(activity, repo.ownerRepo, 12f, MochaUi.MAUVE, true);
            title.setOnClickListener(v -> GitHubNavigator.openRepoInApp(activity, repo.ownerRepo));
            card.addView(title);

            if (!repo.description.isEmpty()) {
                TextView desc = MochaUi.monoText(activity, repo.description, 10.5f, MochaUi.SUBTEXT0, false);
                desc.setMaxLines(3);
                desc.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                dlp.topMargin = MochaUi.dp(activity, 3);
                desc.setLayoutParams(dlp);
                card.addView(desc);
            }

            StringBuilder stats = new StringBuilder();
            if (!repo.language.isEmpty()) stats.append(repo.language);
            if (!repo.starsTotal.isEmpty()) {
                if (stats.length() > 0) stats.append(" · ");
                stats.append("★ ").append(repo.starsTotal);
            }
            if (!repo.starsPeriod.isEmpty()) {
                if (stats.length() > 0) stats.append(" · ");
                stats.append(repo.starsPeriod);
            }
            if (stats.length() > 0) {
                TextView statsView = MochaUi.monoText(activity, stats.toString(), 10f, MochaUi.GREEN, false);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                slp.topMargin = MochaUi.dp(activity, 5);
                statsView.setLayoutParams(slp);
                card.addView(statsView);
            }

            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            alp.topMargin = MochaUi.dp(activity, 6);
            actions.setLayoutParams(alp);

            TextView appBtn = MochaUi.button(activity, "app", MochaUi.MANTLE, MochaUi.TEXT, MochaUi.SURFACE0,
                    v -> GitHubNavigator.openRepoInApp(activity, repo.ownerRepo));
            TextView webBtn = MochaUi.button(activity, "web", MochaUi.MANTLE, MochaUi.BLUE, MochaUi.SURFACE0,
                    v -> {
                        RoaSettings.LAST_REPO.save(repo.ownerRepo);
                        GitHubNavigator.openInEnhancedWebView(activity, repo.url, repo.ownerRepo);
                    });
            TextView cloneBtn = MochaUi.button(activity, "clone", MochaUi.MANTLE, MochaUi.SUBTEXT0, MochaUi.SURFACE0,
                    v -> GitHubNavigator.copyToClipboard(activity, "git clone", "git clone " + repo.url + ".git"));
            TextView zipBtn = MochaUi.button(activity, "zip", MochaUi.MANTLE, MochaUi.YELLOW, MochaUi.SURFACE0,
                    v -> GitHubNavigator.openInExternalBrowser(activity, repo.url + "/archive/HEAD.zip"));

            int bpx = MochaUi.dp(activity, 8);
            int bpy = MochaUi.dp(activity, 4);
            for (View b : new View[]{appBtn, webBtn, cloneBtn, zipBtn}) {
                b.setPadding(bpx, bpy, bpx, bpy);
            }

            actions.addView(appBtn);
            MochaUi.addHorizontalGap(actions, activity, 4);
            actions.addView(webBtn);
            MochaUi.addHorizontalGap(actions, activity, 4);
            actions.addView(cloneBtn);
            MochaUi.addHorizontalGap(actions, activity, 4);
            actions.addView(zipBtn);

            card.addView(actions);
            container.addView(card);
        }
    }

    private TrendingFeedDialog() {
    }
}
