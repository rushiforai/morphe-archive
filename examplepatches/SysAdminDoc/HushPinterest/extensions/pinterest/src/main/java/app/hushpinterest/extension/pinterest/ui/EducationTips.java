/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Hide tips and tooltips (#48): Pinterest's how-to tips, such as the hint on the Save button, and
 * the first-run tours it shows again to people who've used the app for years. Pinterest's server
 * hands the app an experience for a spot in the app, kept by spot until something asks for it. Each
 * one names what it is and how it's shown, by numbers the app's own lists turn into names. While
 * the switch is on, an experience whose names say it's a tip reads as not there: the store answers
 * nothing for its spot, and the code that shows one turns it down before it builds anything.
 * Nothing goes back to Pinterest, so a tip isn't marked seen, and it may be offered again later.
 * The pop-up after a save that asks you to invite collaborators, and the board invite nudges like
 * it, go the same way.
 *
 * <p>Consent, privacy and account prompts, surveys (Hide survey prompts' own switch) and Pinterest's
 * new-account setup are never touched, whatever else their names hold. Anything whose names can't
 * be read stays as it is.
 *
 * <p>Hide Save button hint, a switch of its own on the same hooks, turns down just the one
 * experience named {@link #SAVE_BUTTON_HINT} and leaves every other tip as Pinterest shows it.
 */
public final class EducationTips {
    private EducationTips() {}

    /** What an experience's names are, for tests, in place of the stubs the patch writes. */
    interface Names {
        @Nullable String experience(Object model);
        @Nullable String display(Object model);
    }

    @Nullable static volatile Names namesForTests;

    /** How an experience is shown, when it's one that always stays. */
    private static final Set<String> KEPT_DISPLAYS = set("NUX", "COOKIE_CONSENT_BANNER", "SURVEY",
            "PHONE_NUMBER_COLLECTION_MODAL", "BEDTIME_NUDGE");
    /** A word in an experience's name that means it always stays. */
    private static final Set<String> KEPT_WORDS = set("CONSENT", "PRIVACY", "GDPR", "COOKIE", "COOKIES", "TERMS",
            "POLICY", "LEGAL", "VERIFICATION", "VERIFY", "AGE", "TEEN", "PARENTAL", "SAFETY", "SECURITY", "PASSWORD",
            "EU", "SURVEY");
    /** How an experience is shown, when it's a tip. */
    private static final Set<String> TIP_DISPLAYS = set("TOOLTIP", "GUIDE", "POPOVER", "CALLOUT", "FLASHLIGHT");
    /** A word in an experience's name that says it's a tip or a tour. */
    private static final Set<String> TIP_WORDS = set("TOOLTIP", "EDUCATION", "EDU", "NUX", "RENUX", "FRE",
            "ONBOARDING", "COACHMARK");
    /**
     * How the names of the pop-up after a save start, the one that asks you to invite collaborators
     * to the board (#48), and the one after you make a board while saving.
     */
    private static final String SAVE_INVITE = "ANDROID_POST_REPIN_BOARD_UPSELL";
    /** The experience the save-for-later hint on the Save button carries, by name. */
    static final String SAVE_BUTTON_HINT = "ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP";

    private static Set<String> set(String... words) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(words)));
    }

    /** The name of the experience [model] carries, or null. The patch writes its body. */
    @Nullable public static String experienceName(Object model) {
        return null;
    }

    /** How the experience [model] carries is shown, by name, or null. The patch writes its body. */
    @Nullable public static String displayName(Object model) {
        return null;
    }

    /**
     * Called by the store as it answers for a spot: [model], or null when it's a tip turned down.
     * Never throws.
     */
    @Nullable public static Object kept(@Nullable Object model) {
        return model != null && decline(model) ? null : model;
    }

    /**
     * Called first by the code that shows an experience: true turns [model] down before anything
     * is built. Never throws.
     */
    public static boolean decline(@Nullable Object model) {
        if (model == null) return false;
        boolean tips = UiHooks.enabled(FamilyNames.HIDE_POPUP_BANNERS, Settings.HIDE_TIPS);
        if (!tips && !UiHooks.enabled(FamilyNames.HIDE_POPUP_BANNERS, Settings.HIDE_SAVE_BUTTON_HINT)) return false;
        try {
            Names names = namesForTests;
            String experience = names != null ? names.experience(model) : experienceName(model);
            if (!tips) {
                if (!SAVE_BUTTON_HINT.equals(experience)) return false;
                HookStatus.counted(FamilyNames.HIDE_POPUP_BANNERS, "Save button hint turned down");
                return true;
            }
            String display = names != null ? names.display(model) : displayName(model);
            if (!isTip(experience, display)) return false;
            HookStatus.counted(FamilyNames.HIDE_POPUP_BANNERS, "tip turned down");
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_POPUP_BANNERS, "tips", failure);
            return false;
        }
    }

    /** Whether an experience named [experience], shown as [display], is a tip to turn down. */
    static boolean isTip(@Nullable String experience, @Nullable String display) {
        if (experience == null && display == null) return false;
        if (display != null && KEPT_DISPLAYS.contains(display)) return false;
        Set<String> words = words(experience);
        for (String word : words) if (KEPT_WORDS.contains(word)) return false;
        if (experience != null && experience.toUpperCase(Locale.ROOT).startsWith(SAVE_INVITE)) return true;
        if (words.contains("INVITE") && words.contains("UPSELL")) return true;
        if (display != null && TIP_DISPLAYS.contains(display)) return true;
        for (String word : words) if (TIP_WORDS.contains(word)) return true;
        return false;
    }

    private static Set<String> words(@Nullable String name) {
        if (name == null) return Collections.emptySet();
        return new HashSet<>(Arrays.asList(name.toUpperCase(Locale.ROOT).split("_")));
    }
}
