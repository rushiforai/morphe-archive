package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.content.Intent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Shows or hides bottom tab bar items and adds a Diary tab.
 * <p>
 * The Diary tab reuses the app's Coach tab object, relabeled, because new tab
 * objects cannot be created. Tapping it opens the full diary screen.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class TabBarPatch {
    private static final String DIARY_ACTIVITY =
            "com.myfitnesspal.feature.diary.ui.diaryV2.DiaryV2Activity";

    // Tab analytics names, set by the app.
    private static final String TAB_PLAN = "meal_planner";
    private static final String TAB_PROGRESS = "progress";
    private static final String TAB_ADD = "add";
    private static final String TAB_COACH = "coach";

    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    static String tabName(Object tab) {
        // The tab has two String fields: analytics name ("progress") and test tag ("Progress").
        try {
            for (Field field : tab.getClass().getSuperclass().getDeclaredFields()) {
                if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                String value = (String) field.get(tab);
                if (value != null && value.equals(value.toLowerCase())) return value;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static boolean diaryEnabled() {
        return Settings.TAB_BAR_SHOW_DIARY.get();
    }

    private static boolean relabeled;

    /**
     * Changes the Coach tab title and icons to Diary.
     */
    private static void relabelAsDiary(Object coachTab) {
        if (relabeled) return;
        try {
            int title = ResourceUtils.getStringIdentifier("diary");
            int icon = ResourceUtils.getDrawableIdentifier("ic_diary");
            if (title == 0 || icon == 0) return;

            // Fields: Integer title, int icon, int selected icon.
            List<Field> intFields = new ArrayList<>();
            for (Field field : coachTab.getClass().getSuperclass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (field.getType() == Integer.class) field.set(coachTab, title);
                else if (field.getType() == int.class) intFields.add(field);
            }
            for (Field field : intFields) field.setInt(coachTab, icon);
            relabeled = true;
        } catch (Exception ex) {
            Logger.printException(() -> "relabelAsDiary failure", ex);
        }
    }

    /**
     * Injection point. Called with the bottom tab bar state after the app builds it.
     */
    public static void customizeTabs(Object state, Object coachTab) {
        try {
            Field listField = null;
            for (Field field : state.getClass().getDeclaredFields()) {
                if (List.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    listField = field;
                    break;
                }
            }
            if (listField == null) return;

            List tabs = new ArrayList((List) listField.get(state));
            boolean showDiary = diaryEnabled();

            List result = new ArrayList();
            for (Object tab : tabs) {
                String name = tabName(tab);
                if (TAB_PLAN.equals(name) && !Settings.TAB_BAR_SHOW_PLAN.get()) continue;
                if (TAB_PROGRESS.equals(name) && !Settings.TAB_BAR_SHOW_PROGRESS.get()) continue;
                if (TAB_ADD.equals(name) && !Settings.TAB_BAR_SHOW_ADD_BUTTON.get()) continue;
                // The Coach tab is used as the Diary tab.
                if (TAB_COACH.equals(name) && showDiary) continue;
                result.add(tab);
            }

            if (showDiary && coachTab != null) {
                relabelAsDiary(coachTab);
                // After Today, like the old Diary tab.
                result.add(Math.min(1, result.size()), coachTab);
            }

            listField.set(state, result);
            DiaryTabPatch.setTabs(result);
        } catch (Exception ex) {
            Logger.printException(() -> "customizeTabs failure", ex);
        }
    }

    /**
     * Injection point. Called when a bottom tab is tapped.
     *
     * @return If the tap was handled.
     */
    public static boolean onTabTapped(Object tab, Activity activity, Object listener) {
        try {
            DiaryTabPatch.setTabListener(listener);
            DiaryTabPatch.onMainTabTapped(activity, tab);
            if (!diaryEnabled() || !TAB_COACH.equals(tabName(tab))) return false;
            DiaryTabPatch.openDiaryAsTab(activity, DIARY_ACTIVITY);
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "onTabTapped failure", ex);
            return false;
        }
    }
}
