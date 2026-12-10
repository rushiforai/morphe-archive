/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

/**
 * Centralized, verified Support & Feedback channel configuration shared across all patched
 * applications in the KazeXor Patches portfolio.
 *
 * <p>Policy invariants:
 * <ul>
 *   <li>Contains ONLY verified project endpoints and ZERO embedded API tokens or credentials.</li>
 *   <li>{@link #TELEGRAM_SUPPORT_URL} remains empty unless an official public project channel is
 *       explicitly published; never fabricates placeholder handles or links.</li>
 * </ul>
 */
public final class AuroraSupportConfig {
    private AuroraSupportConfig() { }

    public static final String GITHUB_REPO_URL = "https://github.com/k4z3x0r/kazexor-patches";
    public static final String GITHUB_ISSUES_URL = "https://github.com/k4z3x0r/kazexor-patches/issues";
    public static final String GITHUB_NEW_ISSUE_URL = "https://github.com/k4z3x0r/kazexor-patches/issues/new";
    public static final String GITHUB_RELEASES_URL = "https://github.com/k4z3x0r/kazexor-patches/releases";

    public static final String DEVELOPER_EMAIL = "nguyenngocanhtuwork@gmail.com";

    /**
     * Official public Telegram support URL. Intentionally empty because this repository does not
     * publish a public Telegram group, channel, handle, or support bot.
     */
    public static final String TELEGRAM_SUPPORT_URL = "";

    /** Conservative URL length ceiling to guarantee browser & GitHub compatibility across Android 7–18. */
    public static final int MAX_GITHUB_URL_LENGTH = 3800;

    /** Maximum diagnostic report length to keep clipboard/email/GitHub payloads bounded. */
    public static final int MAX_DIAGNOSTIC_CHARS = 12000;

    /** Maximum crash excerpt length included in opt-in diagnostic reports. */
    public static final int MAX_CRASH_EXCERPT_CHARS = 1800;

    public static boolean hasTelegramSupport() {
        return TELEGRAM_SUPPORT_URL != null
            && TELEGRAM_SUPPORT_URL.startsWith("https://")
            && TELEGRAM_SUPPORT_URL.length() > "https://".length();
    }
}
