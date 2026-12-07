/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.feed;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/** Blocks "Ask Meta AI" post upsell prompts when enabled. */
public final class MetaAiPrompts {
    private MetaAiPrompts() {
    }

    public static boolean hideUpsell() {
        try {
            HookStatus.invoked(FamilyNames.HIDE_META_AI_PROMPTS);
            if (!Utils.settingsReady() || !Settings.HIDE_META_AI_PROMPTS.get()) return false;
            HookStatus.counted(FamilyNames.HIDE_META_AI_PROMPTS, "Meta AI prompts hidden");
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_META_AI_PROMPTS, "upsell check", t);
            return false;
        }
    }
}
