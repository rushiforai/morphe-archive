package app.template.extension.phaseai.deepseek;

import android.widget.LinearLayout;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;

/** DeepSeek's Morphe settings page. Only selected patches appear here. */
public final class DeepSeekSettingsActivity extends PhaseAiSettingsActivity {
    @Override protected void buildContent(LinearLayout root) {
        if (DeepSeekSettingsStatus.trackers()) {
            section("Privacy");
            toggle(PhaseAiSettings.TELEMETRY, "Disable telemetry",
                    "Suppress ByteDance APM/AppLog and WebView telemetry. On by default.",
                    true, true);
        }

        if (DeepSeekSettingsStatus.updatePrompts()) {
            section("Updates");
            toggle(PhaseAiSettings.DS_UPDATE_PROMPTS, "Disable update prompts",
                    "Skip the automatic update check and its dialog at launch and during chats. " +
                            "Leaves Check for updates in Settings and the Update required dialog " +
                            "working. On by default.", true, true);
        }

        if (DeepSeekSettingsStatus.expertVision()) {
            section("Models");
            toggle(PhaseAiSettings.DS_EXPERT_VISION_MODELS, "Show Expert and Vision models",
                    "Lists the Expert and Vision models in the model picker. UI experiment only: " +
                            "server-side model access and quotas remain enforced. Off by default.",
                    true, false);
        }

        if (DeepSeekSettingsStatus.knobs()) {
            section("Local settings knobs");
            intRow(PhaseAiSettings.DS_UPLOAD_SIZE, "Upload size limit (MB)", 1024, "MB");
            intRow(PhaseAiSettings.DS_FILE_COUNT, "Files per message", 200, "files");
            toggle(PhaseAiSettings.DS_PLAIN_COPY, "Disable $ math + plain-text copy",
                    "Stop $...$ being swallowed by the markdown parser and copy " +
                            "selections without markdown syntax. Client-side rendering only.",
                    true);
            toggle(PhaseAiSettings.DS_WEBVIEW_REPORT, "Disable web-content reporting",
                    "Stop DeepSeek's own in-app web-content reporting (separate from the " +
                            "ByteDance monitors). On by default.", true);
            toggle(PhaseAiSettings.DS_ALERTS, "Suppress alerts & banners",
                    "Suppress DeepSeek's server-pushed alert, banner and welcome message. " +
                            "Turning this off restores the server values.", true);
            toggle(PhaseAiSettings.DS_FILE_WITH_SEARCH, "Allow files with web search",
                    "Let files and web search be used together when the local default " +
                            "forbids it.", true);
            toggle(PhaseAiSettings.DS_PLAIN_SELECT, "Plain-text selection",
                    "Select text without markdown syntax markers. Rendering/selection only.",
                    true);
            toggle(PhaseAiSettings.DS_OPTIMIZE_MARKDOWN, "Markdown rendering optimization",
                    "Keep DeepSeek's optimized markdown path enabled even when the server " +
                            "pushes it off.", true);
            toggle(PhaseAiSettings.DS_SSE_MANUAL_SCROLL, "Manual-scroll streaming",
                    "Streaming keeps the manual-scroll experience (bottom whitespace, " +
                            "smooth return, fade-in). Off restores auto-follow-bottom.", true);
            toggle(PhaseAiSettings.DS_OVERFLOW_GUARD, "Long-reply render guard",
                    "Keep the inline-lexer overflow guard enabled so huge replies keep " +
                            "rendering smoothly.", true);
            toggle(PhaseAiSettings.DS_CONVERSATION_SEARCH, "Full-text conversation search",
                    "Keep DeepSeek's full-text search over conversations enabled.", true);
            button("Apply now", () -> DeepSeekHooks.applyLocalSettings(this));
        }

        if (DeepSeekSettingsStatus.accountSwitcher()) {
            app.template.extension.phaseai.accounts.AccountSwitcher switcher = null;
            try {
                switcher = DeepSeekAccounts.switcher(this);
            } catch (Throwable ignored) {
                // Fail closed: the section reports unavailability instead of crashing.
            }
            accountsControls(switcher, true, "DeepSeek");
        }

        if (!DeepSeekSettingsStatus.trackers() && !DeepSeekSettingsStatus.knobs()
                && !DeepSeekSettingsStatus.updatePrompts()
                && !DeepSeekSettingsStatus.expertVision()
                && !DeepSeekSettingsStatus.accountSwitcher()) {
            note("No runtime feature patches are selected; static compatibility changes are active.");
        }
        section("Built-in changes");
        note("Permanent patches stay built in and have no switches: PairIP bypass, MicroG "
                + "Google Sign-In, ad-ID permission cleanup and the tracker manifest changes.");
        pauseControl();
        backupControls();
        storageControls();
        aboutControls("Morphe patches are community work; DeepSeek server-side quota and captcha " +
                "checks still apply.");
    }
}
