/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.popups;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.settings.Settings;

/**
 * The prompts Block popups can't reach through the popup layer's labels.
 *
 * <p>Pop Suite is how PineDrama's server sends its own sheets and floating cards, each one a campaign
 * with a name. The popup layer task it queues for one carries no label, so the checklist never saw
 * them. The campaign's name now goes through the checklist the same way a label does: recorded the
 * first time, dropped once ticked, and never recorded or dropped when it reads like a prompt the
 * account has to answer. A dropped campaign is handed back as null, which Pop Suite already treats
 * as nothing to show, and its caller's failure callback runs as if the popup had been turned down.
 *
 * <p>Hushfeed's LIVE bubble switch isn't here: PineDrama 48.2.3 has no LiveBubbleUtil.
 */
public final class PopupSwitches {
    /** What the checklist calls PineDrama's "Tap the stars to rate your experience" sheet. */
    static final String RATING_PROMPT = "Rate your experience";
    /** And its offer to put a drama widget on the home screen, made on the way out of a drama. */
    static final String WIDGET_PROMPT = "Add the drama widget to your home screen";

    /** What a test hands {@link #isWidgetPrompt} in place of PineDrama's own popup. */
    interface WidgetPromptForTests {
    }

    private static volatile Field nameField;

    private PopupSwitches() {
    }

    /**
     * Injection point, where Pop Suite picks up the campaign it's about to show. Returns the
     * campaign, or null when the reader ticked its name.
     */
    @Nullable
    public static Object campaign(@Nullable Object config) {
        if (config == null) return null;
        try {
            String name = campaignName(config);
            if (!PopupLabels.shouldDrop(name, config.getClass().getName())) return config;
            Logger.printDebug(() -> "Block popups: skipped the campaign " + name);
            return null;
        } catch (Throwable failure) {
            Logger.printException(() -> "Block popups: could not read a campaign's name", failure);
            return config;
        }
    }

    /**
     * Injection point, right after {@link #campaign} dropped one. Pop Suite's caller hands it a
     * callback for a popup that didn't show, and its popup task runs that when the popup layer
     * turns the popup down. The profile guide, for one, resets its own state there. A dropped
     * campaign never gets a task, so the callback runs here instead, posted to the main thread
     * the way the task's report arrives, after the trigger has returned.
     */
    public static void campaignDropped(@Nullable Object callback) {
        if (callback == null) return;
        try {
            Utils.runOnMainThread(() -> runCallback(callback));
        } catch (Throwable failure) {
            Logger.printException(() -> "Block popups: could not report a skipped campaign", failure);
        }
    }

    /** Runs a Kotlin Function0 this can't name by its invoke(). */
    static void runCallback(Object callback) {
        try {
            Method invoke = callback.getClass().getMethod("invoke");
            invoke.setAccessible(true);
            invoke.invoke(callback);
        } catch (Throwable failure) {
            Logger.printException(() -> "Block popups: could not report a skipped campaign", failure);
        }
    }

    /**
     * Injection point, first thing where PineDrama queues its rating sheet, whose task carries no
     * label. Records it for the checklist under {@link #RATING_PROMPT} and answers whether the
     * reader ticked it, in which case the sheet is never built.
     */
    public static boolean dropRatingPrompt() {
        try {
            if (!PopupLabels.shouldDrop(RATING_PROMPT, null)) return false;
            Logger.printDebug(() -> "Block popups: skipped the rating sheet");
            return true;
        } catch (Throwable failure) {
            Logger.printException(() -> "Block popups: could not check the rating sheet", failure);
            return false;
        }
    }

    /**
     * Whether this popup layer task is PineDrama's widget offer. PineDrama's own class for it is
     * queued with no label and no trigger, and the one it shares with TikTok has both or neither,
     * by a server flag, so the class is what tells. Block popups replaces this body with a check
     * for the two.
     */
    static boolean isWidgetPrompt(Object task) {
        return task instanceof WidgetPromptForTests;
    }

    /** The campaign's popupName, or empty when it names none. */
    static String campaignName(Object config) throws ReflectiveOperationException {
        Field field = nameField;
        if (field == null || !field.getDeclaringClass().isInstance(config)) {
            field = config.getClass().getField("popupName");
            nameField = field;
        }
        Object value = field.get(config);
        return value instanceof String ? (String) value : "";
    }
}
