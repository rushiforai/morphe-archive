package dev.roa.extension.github;

import android.content.Context;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Logger;

/**
 * Vista integrada dentro de ExploreTrendingFragment (sin ventanas emergentes ni botones flotantes).
 * Conserva la barra de navegación inferior nativa de GitHub Mobile y permite alternar entre:
 *   trending+ | native | web hub
 */
@SuppressWarnings("unused")
public final class RoaEmbeddedExplore {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    public static View wrapTrendingView(View nativeComposeView) {
        try {
            if (nativeComposeView == null) return null;
            Context context = nativeComposeView.getContext();
            if (context == null) return nativeComposeView;
            RoaSettings.init(context);

            if (!RoaSettings.isFeaturePatched(RoaSettings.FEATURE_TRENDING)
                    || !RoaSettings.TRENDING_ENABLED.get()) {
                return nativeComposeView;
            }

            boolean hasWebHub = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_WEB_BRIDGE);

            LinearLayout root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(MochaUi.CRUST);
            root.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            // Barra de pestañas integrada estilo system24
            LinearLayout tabBar = new LinearLayout(context);
            tabBar.setOrientation(LinearLayout.HORIZONTAL);
            tabBar.setGravity(Gravity.CENTER_VERTICAL);
            tabBar.setBackgroundColor(MochaUi.MANTLE);
            int statusPad = getStatusBarHeight(context);
            int tp = MochaUi.dp(context, 8);
            tabBar.setPadding(tp, statusPad + MochaUi.dp(context, 6), tp, MochaUi.dp(context, 6));

            FrameLayout content = new FrameLayout(context);
            content.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
            ));

            View trendingPane = buildTrendingPane(context);
            View webHubPane = hasWebHub ? buildWebHubPane(context) : null;

            content.addView(trendingPane, matchParent());
            content.addView(nativeComposeView, matchParent());
            nativeComposeView.setVisibility(View.GONE);
            if (webHubPane != null) {
                content.addView(webHubPane, matchParent());
                webHubPane.setVisibility(View.GONE);
            }

            final TextView[] tabs = new TextView[hasWebHub ? 3 : 2];
            Runnable updateTabs = () -> {
                styleTab(context, tabs[0], trendingPane.getVisibility() == View.VISIBLE, MochaUi.MAUVE, MochaUi.MAUVE_TINT);
                styleTab(context, tabs[1], nativeComposeView.getVisibility() == View.VISIBLE, MochaUi.BLUE, MochaUi.BLUE_TINT);
                if (hasWebHub && webHubPane != null) {
                    styleTab(context, tabs[2], webHubPane.getVisibility() == View.VISIBLE, MochaUi.GREEN, 0x22A6E3A1);
                }
            };

            tabs[0] = makeTab(context, "trending+", v -> {
                trendingPane.setVisibility(View.VISIBLE);
                nativeComposeView.setVisibility(View.GONE);
                if (webHubPane != null) webHubPane.setVisibility(View.GONE);
                updateTabs.run();
            });
            tabs[1] = makeTab(context, "native", v -> {
                trendingPane.setVisibility(View.GONE);
                nativeComposeView.setVisibility(View.VISIBLE);
                if (webHubPane != null) webHubPane.setVisibility(View.GONE);
                updateTabs.run();
            });
            tabBar.addView(tabs[0]);
            MochaUi.addHorizontalGap(tabBar, context, 5);
            tabBar.addView(tabs[1]);

            if (hasWebHub && webHubPane != null) {
                tabs[2] = makeTab(context, "web hub", v -> {
                    trendingPane.setVisibility(View.GONE);
                    nativeComposeView.setVisibility(View.GONE);
                    webHubPane.setVisibility(View.VISIBLE);
                    updateTabs.run();
                });
                MochaUi.addHorizontalGap(tabBar, context, 5);
                tabBar.addView(tabs[2]);
            }

            updateTabs.run();

            root.addView(tabBar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            root.addView(MochaUi.accentHairline(context, 0.72f));
            root.addView(content);
            return root;
        } catch (Throwable ex) {
            Logger.printException(() -> "RoaEmbeddedExplore.wrapTrendingView failure", ex);
            return nativeComposeView;
        }
    }

    private static View buildTrendingPane(Context context) {
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setBackgroundColor(MochaUi.CRUST);
        int pad = MochaUi.dp(context, 10);
        body.setPadding(pad, pad, pad, MochaUi.dp(context, 6));

        // Panel: quick jump
        LinearLayout jumpRow = new LinearLayout(context);
        jumpRow.setOrientation(LinearLayout.HORIZONTAL);
        jumpRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText repoInput = MochaUi.input(context, "owner/repo", RoaSettings.LAST_REPO.get());
        repoInput.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        jumpRow.addView(repoInput);
        MochaUi.addHorizontalGap(jumpRow, context, 5);
        jumpRow.addView(MochaUi.button(context, "app", MochaUi.MAUVE_TINT, MochaUi.MAUVE, MochaUi.MAUVE, v ->
                GitHubNavigator.openRepoInApp(context, repoInput.getText().toString())));
        MochaUi.addHorizontalGap(jumpRow, context, 4);
        jumpRow.addView(MochaUi.button(context, "web", MochaUi.BLUE_TINT, MochaUi.BLUE, MochaUi.BLUE, v -> {
            String clean = GitHubNavigator.normalizeOwnerRepo(repoInput.getText().toString());
            if (clean.isEmpty()) {
                GitHubNavigator.toast(context, "[err] owner/repo");
                return;
            }
            RoaSettings.LAST_REPO.save(clean);
            GitHubNavigator.openInEnhancedWebView(context, "https://github.com/" + clean, clean);
        }));
        body.addView(MochaUi.framedPanel(context, "quick jump", jumpRow, false));

        // Panel: filters
        LinearLayout filterBox = new LinearLayout(context);
        filterBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout filterRow = new LinearLayout(context);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);

        final TextView[] srcBtnHolder = new TextView[1];
        final TextView[] periodBtnHolder = new TextView[1];
        final TextView[] langBtnHolder = new TextView[1];
        final Runnable[] reloadRef = new Runnable[1];
        final boolean[] forceNext = {false};
        final List<TrendingFetcher.TrendingRepo> loadedRepos = new ArrayList<>();
        final String[] lastMeta = {"cargando..."};

        LinearLayout listContainer = new LinearLayout(context);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        TextView statusView = MochaUi.monoText(context, "cargando...", 10.5f, MochaUi.SUBTEXT0, false);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        statusLp.bottomMargin = MochaUi.dp(context, 6);
        statusView.setLayoutParams(statusLp);

        EditText searchInput = MochaUi.input(context, "filtrar resultados...", "");
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        slp.topMargin = MochaUi.dp(context, 6);
        searchInput.setLayoutParams(slp);

        Runnable applyFilter = () -> {
            String query = searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
            List<TrendingFetcher.TrendingRepo> filtered;
            if (query.isEmpty()) {
                filtered = loadedRepos;
            } else {
                filtered = new ArrayList<>();
                for (TrendingFetcher.TrendingRepo repo : loadedRepos) {
                    if (repo.ownerRepo.toLowerCase(Locale.ROOT).contains(query)
                            || repo.description.toLowerCase(Locale.ROOT).contains(query)
                            || repo.language.toLowerCase(Locale.ROOT).contains(query)) {
                        filtered.add(repo);
                    }
                }
            }
            renderRepos(context, listContainer, statusView, filtered,
                    query.isEmpty() ? lastMeta[0] : (filtered.size() + " / " + loadedRepos.size() + " · filtro"));
        };

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter.run();
            }
        });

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
                body.post(() -> {
                    try {
                        loadedRepos.clear();
                        loadedRepos.addAll(result.repos);
                        if (result.repos.isEmpty()) {
                            lastMeta[0] = "sin resultados · revisa conexión o pulsa ↻";
                        } else {
                            String meta = result.repos.size() + " repos · " + TrendingFetcher.sourceLabel(result.actualSource);
                            if (!result.actualSource.equals(source)) meta += " (respaldo)";
                            if (result.fromCache) meta += " · caché";
                            lastMeta[0] = meta;
                        }
                        applyFilter.run();
                    } catch (Throwable ex) {
                        Logger.printException(() -> "RoaEmbeddedExplore render failure", ex);
                    }
                });
            });
        };

        srcBtnHolder[0] = MochaUi.button(context, "trending", MochaUi.MAUVE_TINT, MochaUi.MAUVE, MochaUi.MAUVE, v -> {
            RoaSettings.TRENDING_SOURCE.save(RoaSettings.nextValue(RoaSettings.TRENDING_SOURCE.get(), TrendingFetcher.SOURCES));
            reloadRef[0].run();
        });
        srcBtnHolder[0].setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));

        periodBtnHolder[0] = MochaUi.button(context, "daily", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0, v -> {
            RoaSettings.TRENDING_PERIOD.save(RoaSettings.nextValue(RoaSettings.TRENDING_PERIOD.get(), TrendingFetcher.PERIODS));
            reloadRef[0].run();
        });
        periodBtnHolder[0].setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));

        langBtnHolder[0] = MochaUi.button(context, "all", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0, v -> {
            RoaSettings.TRENDING_LANGUAGE.save(RoaSettings.nextValue(RoaSettings.TRENDING_LANGUAGE.get(), TrendingFetcher.LANGUAGES));
            reloadRef[0].run();
        });
        langBtnHolder[0].setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView refreshBtn = MochaUi.button(context, "↻", MochaUi.CRUST, MochaUi.TEXT, MochaUi.SURFACE0, v -> {
            forceNext[0] = true;
            reloadRef[0].run();
        });

        filterRow.addView(srcBtnHolder[0]);
        MochaUi.addHorizontalGap(filterRow, context, 4);
        filterRow.addView(periodBtnHolder[0]);
        MochaUi.addHorizontalGap(filterRow, context, 4);
        filterRow.addView(langBtnHolder[0]);
        MochaUi.addHorizontalGap(filterRow, context, 4);
        filterRow.addView(refreshBtn);

        filterBox.addView(filterRow);
        filterBox.addView(searchInput);
        body.addView(MochaUi.framedPanel(context, "filters", filterBox, false));

        // Panel: browse
        LinearLayout browseContent = new LinearLayout(context);
        browseContent.setOrientation(LinearLayout.VERTICAL);
        browseContent.addView(statusView);

        ScrollView scroll = new ScrollView(context);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));
        scroll.addView(listContainer);
        browseContent.addView(scroll);

        FrameLayout browsePanel = MochaUi.framedPanel(context, "browse", browseContent, true);
        browsePanel.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));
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

        body.post(reloadRef[0]);
        return body;
    }

    private static View buildWebHubPane(Context context) {
        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(MochaUi.CRUST);
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = MochaUi.dp(context, 10);
        body.setPadding(pad, pad, pad, pad);
        scroll.addView(body);

        EditText repoInput = MochaUi.input(context, "owner/repo", RoaSettings.LAST_REPO.get());
        body.addView(MochaUi.framedPanel(context, "target repo", repoInput, false));

        final RepoRunner openRepo = (suffix, label, external) -> {
            String clean = GitHubNavigator.normalizeOwnerRepo(repoInput.getText().toString());
            if (clean.isEmpty()) {
                GitHubNavigator.toast(context, "[err] indica owner/repo");
                return;
            }
            RoaSettings.LAST_REPO.save(clean);
            String url = suffix.startsWith("http")
                    ? suffix.replace("{repo}", clean)
                    : "https://github.com/" + clean + suffix;
            if (external) {
                GitHubNavigator.openInExternalBrowser(context, url);
            } else {
                GitHubNavigator.openInEnhancedWebView(context, url, clean + " · " + label);
            }
        };

        LinearLayout repoGrid = new LinearLayout(context);
        repoGrid.setOrientation(LinearLayout.VERTICAL);
        addRow(context, repoGrid,
                MochaUi.button(context, "github.dev", MochaUi.MAUVE_TINT, MochaUi.MAUVE, MochaUi.MAUVE,
                        v -> openRepo.run("https://github.dev/{repo}", "github.dev", false)),
                MochaUi.button(context, "settings", MochaUi.CRUST, MochaUi.TEXT, MochaUi.SURFACE0,
                        v -> openRepo.run("/settings", "settings", false))
        );
        addRow(context, repoGrid,
                MochaUi.button(context, "actions / ci", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0,
                        v -> openRepo.run("/actions", "actions", false)),
                MochaUi.button(context, "pulse / insights", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0,
                        v -> openRepo.run("/pulse", "insights", false))
        );
        addRow(context, repoGrid,
                MochaUi.button(context, "network graph", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0,
                        v -> openRepo.run("/network", "network", false)),
                MochaUi.button(context, "releases", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0,
                        v -> openRepo.run("/releases", "releases", false))
        );
        addRow(context, repoGrid,
                MochaUi.button(context, "deepwiki", MochaUi.CRUST, MochaUi.YELLOW, MochaUi.SURFACE0,
                        v -> openRepo.run("https://deepwiki.com/{repo}", "deepwiki", false)),
                MochaUi.button(context, "star history", MochaUi.CRUST, MochaUi.YELLOW, MochaUi.SURFACE0,
                        v -> openRepo.run("https://star-history.com/#{repo}&Date", "stars", false))
        );
        addRow(context, repoGrid,
                MochaUi.button(context, "descargar zip", MochaUi.CRUST, MochaUi.YELLOW, MochaUi.SURFACE0,
                        v -> openRepo.run("/archive/HEAD.zip", "zip", true)),
                MochaUi.button(context, "abrir en app", MochaUi.CRUST, MochaUi.TEXT, MochaUi.SURFACE0,
                        v -> GitHubNavigator.openRepoInApp(context, repoInput.getText().toString()))
        );
        body.addView(MochaUi.framedPanel(context, "repo tools", repoGrid, true));

        LinearLayout webGrid = new LinearLayout(context);
        webGrid.setOrientation(LinearLayout.VERTICAL);
        addRow(context, webGrid,
                MochaUi.button(context, "code search", MochaUi.CRUST, MochaUi.MAUVE, MochaUi.SURFACE0,
                        v -> GitHubNavigator.openInEnhancedWebView(context, "https://github.com/search?type=code", "Code Search")),
                MochaUi.button(context, "trending web", MochaUi.CRUST, MochaUi.MAUVE, MochaUi.SURFACE0,
                        v -> GitHubNavigator.openInEnhancedWebView(context, "https://github.com/trending", "Trending"))
        );
        addRow(context, webGrid,
                MochaUi.button(context, "explore", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0,
                        v -> GitHubNavigator.openInEnhancedWebView(context, "https://github.com/explore", "Explore")),
                MochaUi.button(context, "topics", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0,
                        v -> GitHubNavigator.openInEnhancedWebView(context, "https://github.com/topics", "Topics"))
        );
        addRow(context, webGrid,
                MochaUi.button(context, "gists", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0,
                        v -> GitHubNavigator.openInEnhancedWebView(context, "https://gist.github.com", "Gists")),
                MochaUi.button(context, "marketplace", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0,
                        v -> GitHubNavigator.openInEnhancedWebView(context, "https://github.com/marketplace", "Marketplace"))
        );
        addRow(context, webGrid,
                MochaUi.button(context, "home web", MochaUi.CRUST, MochaUi.SUBTEXT0, MochaUi.SURFACE0,
                        v -> GitHubNavigator.openInEnhancedWebView(context, "https://github.com/", "GitHub Web")),
                MochaUi.button(context, "status", MochaUi.CRUST, MochaUi.SUBTEXT0, MochaUi.SURFACE0,
                        v -> GitHubNavigator.openInEnhancedWebView(context, "https://www.githubstatus.com/", "Status"))
        );
        body.addView(MochaUi.framedPanel(context, "github web", webGrid, false));
        return scroll;
    }

    private static void renderRepos(
            Context context,
            LinearLayout container,
            TextView statusView,
            List<TrendingFetcher.TrendingRepo> repos,
            String meta
    ) {
        container.removeAllViews();
        statusView.setText(meta);
        for (int i = 0; i < repos.size(); i++) {
            TrendingFetcher.TrendingRepo repo = repos.get(i);
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            if (i == 0) {
                card.setBackground(MochaUi.leftAccentBox(context, MochaUi.CRUST, MochaUi.MAUVE, MochaUi.MAUVE));
            } else {
                card.setBackground(MochaUi.box(MochaUi.CRUST, MochaUi.SURFACE0, 1f, context));
            }
            int cp = MochaUi.dp(context, 9);
            card.setPadding(i == 0 ? MochaUi.dp(context, 12) : cp, cp, cp, cp);
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cardLp.bottomMargin = MochaUi.dp(context, 6);
            card.setLayoutParams(cardLp);

            TextView title = MochaUi.monoText(context, repo.ownerRepo, 12f, MochaUi.MAUVE, true);
            title.setOnClickListener(v -> GitHubNavigator.openRepoInApp(context, repo.ownerRepo));
            card.addView(title);

            if (!repo.description.isEmpty()) {
                TextView desc = MochaUi.monoText(context, repo.description, 10.5f, MochaUi.SUBTEXT0, false);
                desc.setMaxLines(3);
                desc.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                dlp.topMargin = MochaUi.dp(context, 3);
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
                TextView statsView = MochaUi.monoText(context, stats.toString(), 10f, MochaUi.GREEN, false);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                slp.topMargin = MochaUi.dp(context, 5);
                statsView.setLayoutParams(slp);
                card.addView(statsView);
            }

            LinearLayout actions = new LinearLayout(context);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            alp.topMargin = MochaUi.dp(context, 6);
            actions.setLayoutParams(alp);

            TextView appBtn = MochaUi.button(context, "app", MochaUi.MANTLE, MochaUi.TEXT, MochaUi.SURFACE0,
                    v -> GitHubNavigator.openRepoInApp(context, repo.ownerRepo));
            TextView webBtn = MochaUi.button(context, "web", MochaUi.MANTLE, MochaUi.BLUE, MochaUi.SURFACE0,
                    v -> {
                        RoaSettings.LAST_REPO.save(repo.ownerRepo);
                        GitHubNavigator.openInEnhancedWebView(context, repo.url, repo.ownerRepo);
                    });
            TextView cloneBtn = MochaUi.button(context, "clone", MochaUi.MANTLE, MochaUi.SUBTEXT0, MochaUi.SURFACE0,
                    v -> GitHubNavigator.copyToClipboard(context, "git clone", "git clone " + repo.url + ".git"));
            TextView zipBtn = MochaUi.button(context, "zip", MochaUi.MANTLE, MochaUi.YELLOW, MochaUi.SURFACE0,
                    v -> GitHubNavigator.openInExternalBrowser(context, repo.url + "/archive/HEAD.zip"));

            int bpx = MochaUi.dp(context, 8);
            int bpy = MochaUi.dp(context, 4);
            for (View b : new View[]{appBtn, webBtn, cloneBtn, zipBtn}) {
                b.setPadding(bpx, bpy, bpx, bpy);
            }

            actions.addView(appBtn);
            MochaUi.addHorizontalGap(actions, context, 4);
            actions.addView(webBtn);
            MochaUi.addHorizontalGap(actions, context, 4);
            actions.addView(cloneBtn);
            MochaUi.addHorizontalGap(actions, context, 4);
            actions.addView(zipBtn);

            card.addView(actions);
            container.addView(card);
        }
    }

    private static TextView makeTab(Context context, String label, View.OnClickListener onClick) {
        TextView btn = MochaUi.button(context, label, MochaUi.CRUST, MochaUi.SUBTEXT0, MochaUi.SURFACE0, onClick);
        btn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        btn.setPadding(MochaUi.dp(context, 8), MochaUi.dp(context, 7), MochaUi.dp(context, 8), MochaUi.dp(context, 7));
        return btn;
    }

    private static void styleTab(Context context, TextView tab, boolean active, int color, int tint) {
        tab.setTextColor(active ? color : MochaUi.SUBTEXT0);
        tab.setBackground(MochaUi.box(active ? tint : MochaUi.CRUST, active ? color : MochaUi.SURFACE0, 1f, context));
    }

    private static void addRow(Context context, LinearLayout parent, View left, View right) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rlp.bottomMargin = MochaUi.dp(context, 5);
        row.setLayoutParams(rlp);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        right.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(left);
        MochaUi.addHorizontalGap(row, context, 5);
        row.addView(right);
        parent.addView(row);
    }

    private static FrameLayout.LayoutParams matchParent() {
        return new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
    }

    private static int getStatusBarHeight(Context context) {
        try {
            int id = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (id > 0) return context.getResources().getDimensionPixelSize(id);
        } catch (Throwable ignored) {
        }
        return MochaUi.dp(context, 24);
    }

    private interface RepoRunner {
        void run(String suffixOrUrl, String label, boolean external);
    }

    private RoaEmbeddedExplore() {
    }
}
