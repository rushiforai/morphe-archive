/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.metaai;

import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.regex.Pattern;

import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;

/**
 * Runtime hooks for the "Hide Meta AI" patch.
 */
@SuppressWarnings("unused")
public final class HideMetaAiPatch {
    private static final Set<String> FEED_UNITS = Set.of(
            "VIBES_IN_FEED_UNIT",
            "HATCH_IMMERSIVE_IN_FEED_UNIT",
            "MEMU_IN_FEED_UNIT"
    );
    private static final Set<String> HOME_BUTTONS = Set.of("meta_ai", "hatch");
    private static final Set<String> COMPOSER_BUTTONS = Set.of(
            "META_AI_DISCOVERY",
            "META_AI_INVOCATION",
            "META_AI_VOICE"
    );
    private static final String STORY_CREDIT = "META_AI_ATTRIBUTION";
    private static final String RESTYLE_GATE = "EDITS_AI_RESTYLE";
    private static final Set<String> MUSE_SLOTS = Set.of("MAIN_FEED", "PERSONAL_PROFILE");
    private static final Pattern MUSE_WORD = Pattern.compile(
            "(?<![\\p{L}\\p{N}])muse(?![\\p{L}\\p{N}])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private static final Map<Class<?>, List<Field>> ENUM_FIELDS_CACHE = new ConcurrentHashMap<>();
    static volatile Function<Object, String[]> promotionReader = HideMetaAiPatch::readPromotion;

    private HideMetaAiPatch() {
    }

    static boolean isHidden() {
        try {
            return SettingsStatus.hideMetaAi && Pref.hideMetaAi();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static View followUpBar(View view) {
        if (view == null) return null;
        return isHidden() ? null : view;
    }

    public static View followUpStub(View stub) {
        if (stub == null) return null;
        return isHidden() ? null : stub;
    }

    public static View summaryCard(View row) {
        if (row == null) return null;
        try {
            SummaryRow folder = new SummaryRow(row);
            row.addOnAttachStateChangeListener(folder);
            folder.apply();
        } catch (Throwable e) {
            Logger.printException(() -> "Meta AI: failed attaching summary card folder", e);
        }
        return row;
    }

    private static final class SummaryRow implements View.OnAttachStateChangeListener {
        private final View row;
        private boolean folded;
        private int savedHeight;
        private int savedVisibility;

        SummaryRow(View row) {
            this.row = row;
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            apply();
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
        }

        void apply() {
            try {
                boolean fold = isHidden();
                ViewGroup.LayoutParams params = row.getLayoutParams();
                if (fold == folded || params == null) return;
                if (fold) {
                    savedHeight = params.height;
                    savedVisibility = row.getVisibility();
                    params.height = 0;
                    row.setVisibility(View.GONE);
                } else {
                    params.height = savedHeight;
                    if (row.getVisibility() == View.GONE) {
                        row.setVisibility(savedVisibility);
                    }
                }
                folded = fold;
                row.setLayoutParams(params);
            } catch (Throwable e) {
                Logger.printException(() -> "Meta AI: failed toggling summary card visibility", e);
            }
        }
    }

    public static String homeButton(String name) {
        if (!HOME_BUTTONS.contains(name)) return name;
        return isHidden() ? null : name;
    }

    public static boolean composerButton(Object button, int visible) {
        if (visible == 0) return false;
        if (!(button instanceof Enum<?>) || !COMPOSER_BUTTONS.contains(((Enum<?>) button).name())) {
            return true;
        }
        return !isHidden();
    }

    public static Object inboxRow(Object row) {
        if (row == null) return null;
        return isHidden() ? null : row;
    }

    public static Object aboutThisReel(Object summary) {
        if (summary == null) return null;
        return isHidden() ? null : summary;
    }

    public static void askMetaAiBox(ViewGroup row, View box) {
        if (!isHidden()) {
            row.addView(box);
        }
    }

    public static boolean shareTarget(int matches) {
        if (matches == 0) return false;
        return !isHidden();
    }

    public static Object museRecipient(Object action) {
        if (action == null) return null;
        return isHidden() ? null : action;
    }

    static boolean mentionsMuse(String... texts) {
        if (texts == null) return false;
        for (String text : texts) {
            if (text != null && !text.isEmpty() && MUSE_WORD.matcher(text).find()) {
                return true;
            }
        }
        return false;
    }

    public static boolean dropsPromotion(Object promotion) {
        if (promotion == null || !isHidden()) return false;
        try {
            String[] fields = promotionReader.apply(promotion);
            if (fields == null || fields.length == 0) return false;
            String slot = fields[0];
            boolean inSlot = slot == null || MUSE_SLOTS.contains(slot);
            if (!inSlot) return false;
            for (int i = 1; i < fields.length; i++) {
                if (mentionsMuse(fields[i])) return true;
            }
            return false;
        } catch (Throwable e) {
            Logger.printException(() -> "Meta AI: failed checking quick promotion card", e);
            return false;
        }
    }

    static String[] readPromotion(Object promotion) {
        return new String[]{
                guarded(() -> promotionSlot(promotion)),
                guarded(() -> promotionText1(promotion)),
                guarded(() -> promotionText2(promotion)),
                guarded(() -> promotionText3(promotion))
        };
    }

    private static String guarded(Callable<String> reader) {
        try {
            return reader.call();
        } catch (Throwable ignored) {
            return null;
        }
    }

    // Populated by bytecode instructions during patching.
    public static String promotionSlot(Object promotion) {
        return null;
    }

    public static String promotionText1(Object promotion) {
        return null;
    }

    public static String promotionText2(Object promotion) {
        return null;
    }

    public static String promotionText3(Object promotion) {
        return null;
    }

    public static boolean museBanner() {
        return isHidden();
    }

    public static boolean museButton() {
        return isHidden();
    }

    public static boolean blendButton() {
        return isHidden();
    }

    public static boolean storyCredit(Object kind) {
        if (!(kind instanceof Enum<?>) || !STORY_CREDIT.equals(((Enum<?>) kind).name())) {
            return false;
        }
        return isHidden();
    }

    public static boolean restyleByline(Object name) {
        if (!RESTYLE_GATE.equals(name)) return false;
        return isHidden();
    }

    public static boolean restylePill() {
        return isHidden();
    }

    public static Object filterFeedItem(Object item) {
        if (item == null || !isHidden()) return item;
        try {
            for (Field field : enumFieldsFor(item.getClass())) {
                Object value = field.get(item);
                if (value instanceof Enum<?> && FEED_UNITS.contains(((Enum<?>) value).name())) {
                    return null;
                }
            }
        } catch (Throwable e) {
            Logger.printException(() -> "Meta AI: failed filtering parsed feed item", e);
        }
        return item;
    }

    private static List<Field> enumFieldsFor(Class<?> owner) {
        return ENUM_FIELDS_CACHE.computeIfAbsent(owner, clazz -> {
            List<Field> fields = new ArrayList<>();
            for (Field field : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !Enum.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                field.setAccessible(true);
                fields.add(field);
            }
            return List.copyOf(fields);
        });
    }
}
