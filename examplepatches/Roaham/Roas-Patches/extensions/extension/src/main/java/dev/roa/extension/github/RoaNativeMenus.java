package dev.roa.extension.github;

import android.content.Context;
import android.view.Menu;
import android.view.MenuItem;

import app.morphe.extension.shared.Logger;

/**
 * Integra acciones de navegador directamente en los menús nativos (...) de
 * RepositoryDetailFragment y RepositoryFileFragment.
 */
@SuppressWarnings("unused")
public final class RoaNativeMenus {
    private static final int GROUP_ROA = 0x524F41;

    private static final int ID_REPO_GITHUB_DEV = 0x524F4101;
    private static final int ID_REPO_ACTIONS = 0x524F4102;
    private static final int ID_REPO_INSIGHTS = 0x524F4103;
    private static final int ID_REPO_NETWORK = 0x524F4104;
    private static final int ID_REPO_SETTINGS = 0x524F4105;
    private static final int ID_REPO_DEEPWIKI = 0x524F4106;
    private static final int ID_REPO_STAR_HISTORY = 0x524F4107;
    private static final int ID_REPO_COPY_CLONE = 0x524F4108;
    private static final int ID_REPO_DOWNLOAD_ZIP = 0x524F4109;

    private static final int ID_FILE_GITHUB_DEV = 0x524F4121;
    private static final int ID_FILE_BLAME = 0x524F4122;
    private static final int ID_FILE_WEBVIEW = 0x524F4123;
    private static final int ID_FILE_COPY_RAW = 0x524F4124;

    public static void populateRepoMenu(Menu menu) {
        try {
            if (menu == null) return;
            if (!RoaSettings.isFeaturePatched(RoaSettings.FEATURE_WEB_BRIDGE)
                    || !RoaSettings.REPO_MENU_ENABLED.get()) {
                return;
            }
            if (menu.findItem(ID_REPO_GITHUB_DEV) != null) return;

            addOverflow(menu, ID_REPO_GITHUB_DEV, 101, "Open in github.dev");
            addOverflow(menu, ID_REPO_ACTIONS, 102, "Actions / CI (Web)");
            addOverflow(menu, ID_REPO_INSIGHTS, 103, "Insights / Pulse");
            addOverflow(menu, ID_REPO_NETWORK, 104, "Network Graph");
            addOverflow(menu, ID_REPO_SETTINGS, 105, "Repo Settings (Web)");
            addOverflow(menu, ID_REPO_DEEPWIKI, 106, "DeepWiki");
            addOverflow(menu, ID_REPO_STAR_HISTORY, 107, "Star History");
            addOverflow(menu, ID_REPO_COPY_CLONE, 108, "Copy git clone");
            addOverflow(menu, ID_REPO_DOWNLOAD_ZIP, 109, "Download ZIP");
        } catch (Throwable ex) {
            Logger.printException(() -> "RoaNativeMenus.populateRepoMenu failure", ex);
        }
    }

    public static boolean isRoaRepoMenuId(int itemId) {
        return itemId >= ID_REPO_GITHUB_DEV && itemId <= ID_REPO_DOWNLOAD_ZIP;
    }

    public static void handleRepoMenuClick(Context context, String repoUrl, int itemId) {
        try {
            if (context == null) return;
            RoaSettings.init(context);
            String clean = GitHubNavigator.normalizeOwnerRepo(repoUrl);
            if (clean.isEmpty()) {
                GitHubNavigator.toast(context, "[err] repo no disponible");
                return;
            }
            RoaSettings.LAST_REPO.save(clean);
            String base = "https://github.com/" + clean;

            switch (itemId) {
                case ID_REPO_GITHUB_DEV:
                    GitHubNavigator.openInEnhancedWebView(context, "https://github.dev/" + clean, clean + " · github.dev");
                    break;
                case ID_REPO_ACTIONS:
                    GitHubNavigator.openInEnhancedWebView(context, base + "/actions", clean + " · actions");
                    break;
                case ID_REPO_INSIGHTS:
                    GitHubNavigator.openInEnhancedWebView(context, base + "/pulse", clean + " · insights");
                    break;
                case ID_REPO_NETWORK:
                    GitHubNavigator.openInEnhancedWebView(context, base + "/network", clean + " · network");
                    break;
                case ID_REPO_SETTINGS:
                    GitHubNavigator.openInEnhancedWebView(context, base + "/settings", clean + " · settings");
                    break;
                case ID_REPO_DEEPWIKI:
                    GitHubNavigator.openInEnhancedWebView(context, "https://deepwiki.com/" + clean, clean + " · deepwiki");
                    break;
                case ID_REPO_STAR_HISTORY:
                    GitHubNavigator.openInEnhancedWebView(context, "https://star-history.com/#" + clean + "&Date", clean + " · stars");
                    break;
                case ID_REPO_COPY_CLONE:
                    GitHubNavigator.copyToClipboard(context, "git clone", "git clone " + base + ".git");
                    break;
                case ID_REPO_DOWNLOAD_ZIP:
                    GitHubNavigator.openInExternalBrowser(context, base + "/archive/HEAD.zip");
                    break;
                default:
                    break;
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "RoaNativeMenus.handleRepoMenuClick failure", ex);
        }
    }

    public static void populateFileMenu(Menu menu) {
        try {
            if (menu == null) return;
            if (!RoaSettings.isFeaturePatched(RoaSettings.FEATURE_WEB_BRIDGE)
                    || !RoaSettings.REPO_MENU_ENABLED.get()) {
                return;
            }
            if (menu.findItem(ID_FILE_GITHUB_DEV) != null) return;

            addOverflow(menu, ID_FILE_GITHUB_DEV, 111, "Open file in github.dev");
            addOverflow(menu, ID_FILE_BLAME, 112, "View Blame (Web)");
            addOverflow(menu, ID_FILE_WEBVIEW, 113, "Open file in WebView");
            addOverflow(menu, ID_FILE_COPY_RAW, 114, "Copy raw URL");
        } catch (Throwable ex) {
            Logger.printException(() -> "RoaNativeMenus.populateFileMenu failure", ex);
        }
    }

    public static boolean isRoaFileMenuId(int itemId) {
        return itemId >= ID_FILE_GITHUB_DEV && itemId <= ID_FILE_COPY_RAW;
    }

    public static void handleFileMenuClick(Context context, String fileUrl, int itemId) {
        try {
            if (context == null || fileUrl == null || fileUrl.isEmpty()) {
                if (context != null) GitHubNavigator.toast(context, "[err] archivo no disponible");
                return;
            }
            RoaSettings.init(context);
            String cleanRepo = GitHubNavigator.normalizeOwnerRepo(fileUrl);
            if (!cleanRepo.isEmpty()) {
                RoaSettings.LAST_REPO.save(cleanRepo);
            }
            switch (itemId) {
                case ID_FILE_GITHUB_DEV:
                    String devUrl = fileUrl.replace("://github.com/", "://github.dev/");
                    GitHubNavigator.openInEnhancedWebView(context, devUrl, "github.dev");
                    break;
                case ID_FILE_BLAME:
                    String blameUrl = fileUrl.replaceFirst("/blob/", "/blame/");
                    GitHubNavigator.openInEnhancedWebView(context, blameUrl, "blame");
                    break;
                case ID_FILE_WEBVIEW:
                    GitHubNavigator.openInEnhancedWebView(context, fileUrl, cleanRepo.isEmpty() ? "GitHub Web" : cleanRepo);
                    break;
                case ID_FILE_COPY_RAW:
                    String rawUrl = fileUrl
                            .replace("://github.com/", "://raw.githubusercontent.com/")
                            .replaceFirst("/blob/", "/");
                    GitHubNavigator.copyToClipboard(context, "raw url", rawUrl);
                    break;
                default:
                    break;
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "RoaNativeMenus.handleFileMenuClick failure", ex);
        }
    }

    private static void addOverflow(Menu menu, int id, int order, String title) {
        MenuItem item = menu.add(GROUP_ROA, id, order, title);
        if (item != null) {
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        }
    }

    private RoaNativeMenus() {
    }
}
