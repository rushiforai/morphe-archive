package dev.roa.extension.github;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.morphe.extension.shared.Logger;

/**
 * Hub de funciones exclusivas de navegador / herramientas de terceros con estética system24.
 */
public final class WebHubDialog {
    public static void show(Activity activity) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            RoaSettings.init(activity);
            ScrollView scroll = new ScrollView(activity);
            scroll.setBackgroundColor(MochaUi.CRUST);
            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            int pad = MochaUi.dp(activity, 10);
            body.setPadding(pad, pad, pad, pad);
            scroll.addView(body);

            EditText repoInput = MochaUi.input(activity, "owner/repo", RoaSettings.LAST_REPO.get());
            body.addView(MochaUi.framedPanel(activity, "target repo", repoInput, false));

            final RunnableWithTarget openRepoUrl = (suffix, label, external) -> {
                String clean = GitHubNavigator.normalizeOwnerRepo(repoInput.getText().toString());
                if (clean.isEmpty()) {
                    GitHubNavigator.toast(activity, "[err] indica owner/repo");
                    return;
                }
                RoaSettings.LAST_REPO.save(clean);
                String url = suffix.startsWith("http")
                        ? suffix.replace("{repo}", clean)
                        : "https://github.com/" + clean + suffix;
                if (external) {
                    GitHubNavigator.openInExternalBrowser(activity, url);
                } else {
                    GitHubNavigator.openInEnhancedWebView(activity, url, clean + " · " + label);
                }
            };

            LinearLayout repoGrid = new LinearLayout(activity);
            repoGrid.setOrientation(LinearLayout.VERTICAL);

            addRow(activity, repoGrid,
                    MochaUi.button(activity, "github.dev", MochaUi.MAUVE_TINT, MochaUi.MAUVE, MochaUi.MAUVE,
                            v -> openRepoUrl.run("https://github.dev/{repo}", "github.dev", false)),
                    MochaUi.button(activity, "settings", MochaUi.CRUST, MochaUi.TEXT, MochaUi.SURFACE0,
                            v -> openRepoUrl.run("/settings", "settings", false))
            );
            addRow(activity, repoGrid,
                    MochaUi.button(activity, "actions / ci", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0,
                            v -> openRepoUrl.run("/actions", "actions", false)),
                    MochaUi.button(activity, "pulse / insights", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0,
                            v -> openRepoUrl.run("/pulse", "insights", false))
            );
            addRow(activity, repoGrid,
                    MochaUi.button(activity, "network graph", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0,
                            v -> openRepoUrl.run("/network", "network", false)),
                    MochaUi.button(activity, "releases", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0,
                            v -> openRepoUrl.run("/releases", "releases", false))
            );
            addRow(activity, repoGrid,
                    MochaUi.button(activity, "deepwiki", MochaUi.CRUST, MochaUi.YELLOW, MochaUi.SURFACE0,
                            v -> openRepoUrl.run("https://deepwiki.com/{repo}", "deepwiki", false)),
                    MochaUi.button(activity, "star history", MochaUi.CRUST, MochaUi.YELLOW, MochaUi.SURFACE0,
                            v -> openRepoUrl.run("https://star-history.com/#{repo}&Date", "stars", false))
            );
            addRow(activity, repoGrid,
                    MochaUi.button(activity, "descargar zip", MochaUi.CRUST, MochaUi.YELLOW, MochaUi.SURFACE0,
                            v -> openRepoUrl.run("/archive/HEAD.zip", "zip", true)),
                    MochaUi.button(activity, "abrir en app", MochaUi.CRUST, MochaUi.TEXT, MochaUi.SURFACE0,
                            v -> GitHubNavigator.openRepoInApp(activity, repoInput.getText().toString()))
            );
            body.addView(MochaUi.framedPanel(activity, "repo tools", repoGrid, true));

            LinearLayout webGrid = new LinearLayout(activity);
            webGrid.setOrientation(LinearLayout.VERTICAL);
            addRow(activity, webGrid,
                    MochaUi.button(activity, "code search", MochaUi.CRUST, MochaUi.MAUVE, MochaUi.SURFACE0,
                            v -> GitHubNavigator.openInEnhancedWebView(activity, "https://github.com/search?type=code", "Code Search")),
                    MochaUi.button(activity, "trending web", MochaUi.CRUST, MochaUi.MAUVE, MochaUi.SURFACE0,
                            v -> GitHubNavigator.openInEnhancedWebView(activity, "https://github.com/trending", "Trending"))
            );
            addRow(activity, webGrid,
                    MochaUi.button(activity, "explore", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0,
                            v -> GitHubNavigator.openInEnhancedWebView(activity, "https://github.com/explore", "Explore")),
                    MochaUi.button(activity, "topics", MochaUi.CRUST, MochaUi.BLUE, MochaUi.SURFACE0,
                            v -> GitHubNavigator.openInEnhancedWebView(activity, "https://github.com/topics", "Topics"))
            );
            addRow(activity, webGrid,
                    MochaUi.button(activity, "gists", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0,
                            v -> GitHubNavigator.openInEnhancedWebView(activity, "https://gist.github.com", "Gists")),
                    MochaUi.button(activity, "marketplace", MochaUi.CRUST, MochaUi.GREEN, MochaUi.SURFACE0,
                            v -> GitHubNavigator.openInEnhancedWebView(activity, "https://github.com/marketplace", "Marketplace"))
            );
            addRow(activity, webGrid,
                    MochaUi.button(activity, "home web", MochaUi.CRUST, MochaUi.SUBTEXT0, MochaUi.SURFACE0,
                            v -> GitHubNavigator.openInEnhancedWebView(activity, "https://github.com/", "GitHub Web")),
                    MochaUi.button(activity, "status", MochaUi.CRUST, MochaUi.SUBTEXT0, MochaUi.SURFACE0,
                            v -> GitHubNavigator.openInEnhancedWebView(activity, "https://www.githubstatus.com/", "Status"))
            );
            body.addView(MochaUi.framedPanel(activity, "github web", webGrid, false));

            Dialog dialog = MochaUi.createMochaDialog(activity, "roa :: web hub", scroll, false);
            dialog.show();
        } catch (Throwable ex) {
            Logger.printException(() -> "WebHubDialog.show failure", ex);
            if (activity != null) {
                GitHubNavigator.toast(activity, "[err] web hub no disponible");
            }
        }
    }

    private static void addRow(Activity activity, LinearLayout parent, View left, View right) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rlp.bottomMargin = MochaUi.dp(activity, 5);
        row.setLayoutParams(rlp);

        left.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        right.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(left);
        MochaUi.addHorizontalGap(row, activity, 5);
        row.addView(right);
        parent.addView(row);
    }

    private interface RunnableWithTarget {
        void run(String suffixOrUrl, String label, boolean external);
    }

    private WebHubDialog() {
    }
}
