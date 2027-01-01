/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

public final class RedditWeb {
    public static final String OAUTH_BASE = "https://oauth.reddit.com";
    public static final String WWW_BASE = "https://www.reddit.com";
    public static final String OAUTH_HOST = "oauth.reddit.com";
    static final String WWW_HOST = "www.reddit.com";
    static final String ROOT_BASE = "https://reddit.com";
    static final String LOGIN_URL = WWW_BASE + "/login";
    static final String LOGIN_PAGE_URL = LOGIN_URL + "/";

    private RedditWeb() {
    }
}
