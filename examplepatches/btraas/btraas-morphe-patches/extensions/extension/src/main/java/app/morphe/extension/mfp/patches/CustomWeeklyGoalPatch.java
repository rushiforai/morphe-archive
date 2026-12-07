package app.morphe.extension.mfp.patches;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Locale;

import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.shared.Logger;

/**
 * Custom weekly goal in the app's Weekly Goal pop-up (Goals, Weekly Goal).
 * <p>
 * The app stores the weekly goal as pounds per week (positive to lose, negative to gain,
 * 1 kg = 2.2 lb). Each pop-up option holds that value, and the pop-up saves the value of
 * the selected option. This adds "Lose / Gain a custom amount" options that ask for the
 * amount when Set is pressed.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class CustomWeeklyGoalPatch {
    private static final String WEIGHT_ENUM =
            "com.myfitnesspal.feature.goals.ui.adapter.GoalItem$Weight";

    /** The app uses 2.2 lb for 1 kg. */
    private static final float POUNDS_PER_KILOGRAM = 2.2f;

    /** Option values that ask for a custom amount. Far outside any real goal. */
    private static final float ASK_LOSE = 9001f;
    private static final float ASK_GAIN = -9001f;

    /** Largest custom amount, so a stored goal can never equal ASK_LOSE or ASK_GAIN. */
    private static final float MAX_CUSTOM_POUNDS = 9000f;
    /** 4090 kg is 8998 lb, the largest whole number of kilograms below 9001 lb. */
    private static final float MAX_CUSTOM_KILOGRAMS = 4090f;

    /** Standard option values in pounds per week (pounds and kilogram profiles). */
    private static final float[] STANDARD = {2.0f, 1.5f, 1.0f, 0.5f, 0f, -0.5f, -1.0f,
            2.2f, 1.7f, 1.1f, 0.6f, -0.6f, -1.1f};

    /** Last stored weekly goal the app displayed, in pounds per week. */
    private static volatile Float lastStoredPounds;

    /** Last weekly goal the app formatted for display, in pounds per week. */
    private static volatile Float lastDisplayedPounds;

    /** Set while a custom amount is being saved through the app. */
    private static volatile boolean savingCustom;

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    // region Units

    public static boolean isKilograms() {
        return "kg".equals(Settings.WEIGHT_UNIT_DETECTED.get());
    }

    private static void setDetectedUnit(boolean kilograms) {
        String unit = kilograms ? "kg" : "lb";
        if (!unit.equals(Settings.WEIGHT_UNIT_DETECTED.get())) Settings.WEIGHT_UNIT_DETECTED.save(unit);
    }

    /** Detects the profile weight unit from the app's user service. */
    private static void detectUnit(Object service) {
        if (service == null) return;
        try {
            for (Method method : service.getClass().getDeclaredMethods()) {
                if (method.getParameterTypes().length != 0) continue;
                Class<?> type = method.getReturnType();
                if (!type.isEnum() || !type.getSimpleName().equals("Weight")) continue;
                method.setAccessible(true);
                Object unit = method.invoke(service);
                if (unit != null) setDetectedUnit("KILOGRAMS".equals(((Enum<?>) unit).name()));
                return;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "detectUnit failure", ex);
        }
    }

    private static String format(float amount) {
        float rounded = Math.round(amount * 100f) / 100f;
        return rounded == (long) rounded
                ? String.valueOf((long) rounded)
                : String.format(Locale.getDefault(), "%s", rounded);
    }

    private static boolean isStandard(float pounds) {
        for (float value : STANDARD) {
            if (Math.abs(pounds - value) < 0.01f) return true;
        }
        return false;
    }

    private static String describePounds(float pounds) {
        boolean kilograms = isKilograms();
        float amount = Math.abs(pounds) / (kilograms ? POUNDS_PER_KILOGRAM : 1f);
        return (pounds < 0 ? "Gain " : "Lose ") + format(amount) + (kilograms ? " kg" : " lb") + " per week";
    }

    // endregion

    /**
     * Injection point. Called with the stored weekly goal (pounds per week) when the app
     * formats it for display. The app rounds it to the nearest standard option.
     *
     * @return The amount to display for a custom goal, or null to use the app's value.
     */
    public static String formatWeeklyGoal(Object userService, float storedPounds) {
        try {
            detectUnit(userService);
            lastStoredPounds = storedPounds;
            lastDisplayedPounds = storedPounds;
            if (isStandard(storedPounds)) return null;
            return format(Math.abs(storedPounds) / (isKilograms() ? POUNDS_PER_KILOGRAM : 1f));
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Injection point. Called with the app's minimum daily calorie goal (1200 or 1500)
     * and the weekly goal (pounds per week) when the daily calorie goal is calculated.
     *
     * @return No minimum for a custom weekly goal, the app's minimum otherwise.
     */
    public static float calorieFloor(float appMinimum, float weeklyPounds) {
        return isStandard(weeklyPounds) ? appMinimum : 0f;
    }

    // region Fasting adjustment

    /** Class holding the app's calorie formulas, set by the patch. */
    private static volatile Class<?> calorieCalculator;

    /** Screen the custom amount was entered on, for the adjustment alert. */
    private static volatile java.lang.ref.WeakReference<Context> lastContext =
            new java.lang.ref.WeakReference<>(null);

    /** Goals screen the custom amount was entered on, to refresh after an adjustment. */
    private static volatile java.lang.ref.WeakReference<Object> lastGoalsFragment =
            new java.lang.ref.WeakReference<>(null);

    /** Adjustment waiting to be stored and shown: requested, calories, display amount, pounds. */
    private static volatile float[] pendingAdjustment;

    private static final float CALORIES_PER_POUND_PER_WEEK = 500f;

    /**
     * Injection point. Called at the start of the daily calorie goal calculation with its
     * arguments. A custom loss goal that would need negative calories is lowered to the
     * rate that needs 0 calories (fasting).
     *
     * @return The weekly goal (pounds per week) to calculate with.
     */
    public static float adjustWeeklyGoal(int age, boolean female, float weightKilograms,
                                         float heightCentimeters, String activity, float weeklyPounds) {
        try {
            if (weeklyPounds <= 0 || isStandard(weeklyPounds)) return weeklyPounds;
            if (calorieCalculator == null) {
                // The caller is the calorie formula class.
                String caller = new Throwable().getStackTrace()[1].getClassName();
                calorieCalculator = Class.forName(caller, false, CustomWeeklyGoalPatch.class.getClassLoader());
            }
            Method maintenanceFormula = calorieCalculator.getDeclaredMethod("a",
                    int.class, float.class, String.class, float.class, boolean.class);
            maintenanceFormula.setAccessible(true);
            float maintenance = (float) maintenanceFormula.invoke(null,
                    age, weightKilograms, activity, heightCentimeters, female);

            float calories = maintenance - weeklyPounds * CALORIES_PER_POUND_PER_WEEK;
            if (calories >= 0) return weeklyPounds;

            // Rate for 0 calories, rounded down to 2 decimals in the profile unit.
            float unit = isKilograms() ? POUNDS_PER_KILOGRAM : 1f;
            float display = (float) Math.floor(maintenance / CALORIES_PER_POUND_PER_WEEK / unit * 100f) / 100f;
            float adjustedPounds = display * unit;

            pendingAdjustment = new float[]{weeklyPounds / unit, calories, display, adjustedPounds};
            return adjustedPounds;
        } catch (Exception ex) {
            Logger.printException(() -> "adjustWeeklyGoal failure", ex);
            return weeklyPounds;
        }
    }

    /** Goal preferences of the calculation in progress. */
    private static volatile Object calculatingPreferences;

    /**
     * Injection point. Called at the start of the goal preferences calorie calculation.
     */
    public static void beforeCalorieGoalCalculated(Object goalPreferences) {
        calculatingPreferences = goalPreferences;
    }

    /**
     * Injection point. Called after the daily calorie goal is calculated.
     * Stores an adjusted weekly goal and tells the user.
     */
    public static void afterCalorieGoalCalculated() {
        Object goalPreferences = calculatingPreferences;
        calculatingPreferences = null;
        float[] adjustment = pendingAdjustment;
        if (goalPreferences == null) return;
        if (adjustment == null) return;
        pendingAdjustment = null;
        try {
            Method save = goalPreferences.getClass().getMethod("d", float.class, String.class);
            save.invoke(goalPreferences, adjustment[3], "goal_loss_per_week");
            lastStoredPounds = adjustment[3];
        } catch (Exception ex) {
            Logger.printException(() -> "store adjusted weekly goal failure", ex);
        }

        refreshGoalsScreen(adjustment[3]);

        Context context = lastContext.get();
        if (context == null) return;
        String unit = isKilograms() ? "kg" : "lb";
        String message = "Calculated calories for " + format(adjustment[0]) + " " + unit
                + "/wk too low (" + Math.round(adjustment[1]) + " calories). Adjusted to "
                + format(adjustment[2]) + " " + unit + "/wk (0 calories - fasting). "
                + "Please consult a doctor before fasting.";
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            try {
                if (context instanceof android.app.Activity
                        && ((android.app.Activity) context).isFinishing()) return;
                new AlertDialog.Builder(context)
                        .setTitle("Weekly goal adjusted")
                        .setMessage(message)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            } catch (Exception ex) {
                Logger.printException(() -> "adjustment alert failure", ex);
            }
        });
    }

    /**
     * Rebuilds the Goals screen rows, as it does after a goal is saved, so the Weekly Goal
     * row shows the adjusted goal instead of the entered one. The adjusted goal reaches the
     * user's goals a little later, so this retries until the row shows it.
     */
    private static void refreshGoalsScreen(float adjustedPounds) {
        Object fragment = lastGoalsFragment.get();
        if (fragment == null) return;
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            int attempts;

            @Override
            public void run() {
                Float shown = lastDisplayedPounds;
                if (shown != null && Math.abs(shown - adjustedPounds) < 0.005f) return;
                if (++attempts > 10) return;
                try {
                    Object viewModel = null;
                    for (Method method : fragment.getClass().getDeclaredMethods()) {
                        if (method.getParameterTypes().length == 0
                                && method.getReturnType().getSimpleName().equals("GoalsViewModel")) {
                            method.setAccessible(true);
                            viewModel = method.invoke(fragment);
                            break;
                        }
                    }
                    if (viewModel == null) return;
                    // The view model's only public no-argument method reloads the rows.
                    for (Method method : viewModel.getClass().getDeclaredMethods()) {
                        int modifiers = method.getModifiers();
                        if (Modifier.isPublic(modifiers) && !Modifier.isStatic(modifiers)
                                && method.getReturnType() == void.class
                                && method.getParameterTypes().length == 0) {
                            method.invoke(viewModel);
                            break;
                        }
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "refreshGoalsScreen failure", ex);
                    return;
                }
                handler.postDelayed(this, 500);
            }
        }, 300);
    }

    // endregion

    // region Pop-up options

    private static Field valueField(Class itemClass) {
        for (Field field : itemClass.getDeclaredFields()) {
            if (field.getType() == float.class && !Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                return field;
            }
        }
        return null;
    }

    /** The "selected" flag, a boolean field of the item's superclass. */
    private static Field selectedField(Class itemClass) {
        for (Class c = itemClass.getSuperclass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (field.getType() == boolean.class && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        return null;
    }

    private static Object newItem(Constructor constructor, Object anyWeight, Field value,
                                  String label, float pounds, boolean selected) throws Exception {
        Object item = constructor.newInstance(label, selected, anyWeight, isKilograms());
        value.setFloat(item, pounds);
        return item;
    }

    /**
     * Injection point. Called with the Weekly Goal pop-up options before it is shown.
     */
    public static void addCustomOptions(ArrayList items) {
        try {
            if (items == null || items.isEmpty()) return;
            if (!Settings.CUSTOM_WEEKLY_GOAL_OPTIONS.get()) return;
            Class itemClass = items.get(0).getClass();
            Field value = valueField(itemClass);
            Field selected = selectedField(itemClass);
            if (value == null) return;

            // The first option is "lose 2 lb" (2.0) or "lose 1 kg" (2.2 lb).
            setDetectedUnit(Math.abs(value.getFloat(items.get(0)) - 2.2f) < 0.05f);

            Class weightEnum = Class.forName(WEIGHT_ENUM, true, itemClass.getClassLoader());
            Object anyWeight = weightEnum.getEnumConstants()[0];
            Constructor constructor = null;
            for (Constructor c : itemClass.getDeclaredConstructors()) {
                Class[] params = c.getParameterTypes();
                if (params.length == 4 && params[0] == String.class && params[2] == weightEnum) {
                    constructor = c;
                    break;
                }
            }
            if (constructor == null) return;
            constructor.setAccessible(true);

            String unit = isKilograms() ? "kg" : "lb";

            // A current goal that is not a built-in option selects the matching custom option.
            Float current = lastStoredPounds;
            boolean customCurrent = current != null && !isStandard(current);
            if (customCurrent && selected != null) {
                for (Object item : items) selected.setBoolean(item, false);
            }

            items.add(newItem(constructor, anyWeight, value,
                    "Lose a custom amount (" + unit + ")…", ASK_LOSE, customCurrent && current > 0));
            items.add(newItem(constructor, anyWeight, value,
                    "Gain a custom amount (" + unit + ")…", ASK_GAIN, customCurrent && current < 0));
        } catch (Exception ex) {
            Logger.printException(() -> "addCustomOptions failure", ex);
        }
    }

    // endregion

    // region Saving

    /**
     * Injection point. Called when Set is pressed in the Weekly Goal pop-up, with the
     * Goals screen and the event holding the selected option.
     *
     * @return If the event was handled here (a custom amount is asked first).
     */
    public static boolean onWeeklyGoalSelected(Object goalsFragment, Object event) {
        if (savingCustom) return false;
        final Object item;
        final Field value;
        final float pounds;
        try {
            item = firstObjectField(event);
            if (item == null) return false;
            value = valueField(item.getClass());
            if (value == null) return false;
            pounds = value.getFloat(item);
        } catch (Exception ex) {
            Logger.printException(() -> "onWeeklyGoalSelected failure", ex);
            return false;
        }
        if (pounds != ASK_LOSE && pounds != ASK_GAIN) return false;

        // A custom option is selected. From here on always return true, even on failure,
        // so the app never saves the option's value (ASK_LOSE or ASK_GAIN) as the goal.
        try {
            Context context = (Context) goalsFragment.getClass().getMethod("getContext").invoke(goalsFragment);
            if (context == null) return true;
            lastContext = new java.lang.ref.WeakReference<>(context);
            lastGoalsFragment = new java.lang.ref.WeakReference<>(goalsFragment);
            askAmount(context, pounds == ASK_GAIN, amount -> {
                try {
                    float custom = (isKilograms() ? amount * POUNDS_PER_KILOGRAM : amount)
                            * (pounds == ASK_GAIN ? -1 : 1);
                    value.setFloat(item, custom);
                    savingCustom = true;
                    try {
                        // Save through the app, as if this value was selected.
                        for (Method method : goalsFragment.getClass().getMethods()) {
                            if (method.getName().equals("onWeightLossGoalDialogEvent")) {
                                method.invoke(goalsFragment, event);
                                break;
                            }
                        }
                    } finally {
                        savingCustom = false;
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "save custom weekly goal failure", ex);
                }
            });
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "onWeeklyGoalSelected failure", ex);
            return true;
        }
    }

    private static Object firstObjectField(Object object) throws IllegalAccessException {
        for (Field field : object.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
            field.setAccessible(true);
            Object value = field.get(object);
            if (value != null) return value;
        }
        return null;
    }

    interface AmountCallback {
        void onAmount(float amount);
    }

    private static void askAmount(Context context, boolean gain, AmountCallback callback) {
        boolean kilograms = isKilograms();
        String unit = kilograms ? "kg" : "lb";

        EditText input = new EditText(context);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint(gain ? "0.75" : "1.25");

        // Fill in the current custom goal when it goes the same direction.
        Float current = lastStoredPounds;
        if (current != null && !isStandard(current) && (current < 0) == gain) {
            input.setText(format(Math.abs(current) / (kilograms ? POUNDS_PER_KILOGRAM : 1f)));
            input.setSelectAllOnFocus(true);
        }
        FrameLayout container = new FrameLayout(context);
        int padding = Math.round(20 * context.getResources().getDisplayMetrics().density);
        container.setPadding(padding, 0, padding, 0);
        container.addView(input);

        new AlertDialog.Builder(context)
                .setTitle((gain ? "Gain" : "Lose") + " per week (" + unit + ")")
                .setView(container)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    float amount;
                    try {
                        amount = Float.parseFloat(input.getText().toString().trim().replace(',', '.'));
                    } catch (NumberFormatException ex) {
                        return;
                    }
                    final float rounded = Math.round(amount * 100f) / 100f; // 2 decimals.
                    if (rounded <= 0) return;
                    // Stored goals must stay below ASK_LOSE (9001 lb per week) in size, or they
                    // would be taken for the custom options.
                    float max = kilograms ? MAX_CUSTOM_KILOGRAMS : MAX_CUSTOM_POUNDS;
                    if (rounded > max) {
                        new AlertDialog.Builder(context)
                                .setTitle("Over 9000!")
                                .setMessage("The most you can set is " + format(max) + " " + unit
                                        + " per week.")
                                .setNegativeButton(android.R.string.cancel, null)
                                .setPositiveButton("Use " + format(max), (d2, w2) -> callback.onAmount(max))
                                .show();
                        return;
                    }
                    float limit = gain ? (kilograms ? 0.5f : 1.0f) : (kilograms ? 1.0f : 2.0f);
                    if (rounded > limit) {
                        String text = (gain ? "Gain " : "Lose ") + format(rounded) + " " + unit + " per week";
                        new AlertDialog.Builder(context)
                                .setTitle("Above the recommended rate")
                                .setMessage(text + " is more than MyFitnessPal allows (" + format(limit)
                                        + " " + unit + " per week). Faster rates are generally not "
                                        + "recommended without guidance from a healthcare professional. "
                                        + "Use it anyway?")
                                .setNegativeButton(android.R.string.cancel, null)
                                .setPositiveButton("Use anyway", (d2, w2) -> callback.onAmount(rounded))
                                .show();
                    } else {
                        callback.onAmount(rounded);
                    }
                })
                .show();
        input.requestFocus();
    }

    // endregion

    // region Welcome back screen

    /*
     * The Welcome back screen has its own Goal pace sheet. Each option has a text id, and the
     * screen turns the selected id into pounds per week when it saves. Custom amounts use ids
     * that hold the amount: "morphe_custom_2.5" is lose 2.5 lb per week, "morphe_custom_-1" gain 1.
     */
    private static final String CUSTOM_ID = "morphe_custom_";
    private static final String ASK_LOSE_ID = "morphe_ask_lose";
    private static final String ASK_GAIN_ID = "morphe_ask_gain";

    private static volatile java.lang.ref.WeakReference<android.app.Activity> welcomeBackActivity =
            new java.lang.ref.WeakReference<>(null);
    /** Goal pace id the screen last converted to pounds, the one it is showing. */
    private static volatile String lastWelcomeBackId;
    /** Set while a custom amount is passed to the screen, so it is not asked for again. */
    private static volatile boolean dispatchingCustom;
    /** bsy.a.c(String): the app's text from a plain string. */
    private static volatile Method plainText;

    private static String customId(float pounds) {
        return CUSTOM_ID + format(pounds);
    }

    private static Float customPounds(String id) {
        if (id == null || !id.startsWith(CUSTOM_ID)) return null;
        try {
            return Float.parseFloat(id.substring(CUSTOM_ID.length()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** Injection point. Called when the Welcome back screen is created. */
    public static void onWelcomeBackCreated(android.app.Activity activity) {
        welcomeBackActivity = new java.lang.ref.WeakReference<>(activity);
    }

    /**
     * Injection point. Called when the Welcome back screen converts a goal pace id to pounds per week.
     *
     * @return The custom amount, or null for the app's options.
     */
    public static Float welcomeBackPounds(String id) {
        lastWelcomeBackId = id;
        return customPounds(id);
    }

    /**
     * Injection point. Called when the Welcome back screen finds the goal pace id of the stored goal.
     *
     * @return A custom id for a goal that is not one of the app's options, or null.
     */
    public static String welcomeBackId(float pounds) {
        if (!Settings.CUSTOM_WEEKLY_GOAL_OPTIONS.get() || isStandard(pounds)) return null;
        return customId(pounds);
    }

    /**
     * Injection point. Called with the Goal pace text when the Welcome back screen state is built.
     *
     * @return The custom amount's text if a custom amount is selected, or the app's text.
     */
    public static Object welcomeBackPaceText(Object appText) {
        Float pounds = customPounds(lastWelcomeBackId);
        if (pounds == null || appText == null) return appText;
        // Short, as the app's own: "Lose 1 lb/wk".
        boolean kilograms = isKilograms();
        String amount = format(Math.abs(pounds) / (kilograms ? POUNDS_PER_KILOGRAM : 1f));
        Object text = text(appText, (pounds < 0 ? "Gain " : "Lose ") + amount + (kilograms ? " kg/wk" : " lb/wk"));
        return text != null ? text : appText;
    }

    /**
     * Injection point. Called with each bottom sheet's options before the sheet is shown.
     * Adds the custom amount options to the Goal pace sheet.
     */
    public static void addWelcomeBackOptions(ArrayList options, Object sheet, Object title,
                                             Object footer, String selectedId) {
        try {
            if (!Settings.CUSTOM_WEEKLY_GOAL_OPTIONS.get()) return;
            if (options == null || options.isEmpty() || !"GOAL_PACE".equals(((Enum) sheet).name())) return;
            Object first = options.get(0);
            String firstId = (String) stringField(first).get(first);
            // The options only lose or only gain, depending on the current and goal weight.
            boolean gain;
            if (firstId.startsWith("lose_")) gain = false;
            else if (firstId.startsWith("gain_")) gain = true;
            else return;
            setDetectedUnit(firstId.contains("kilogram"));

            Constructor constructor = null;
            for (Constructor c : first.getClass().getDeclaredConstructors()) {
                Class[] params = c.getParameterTypes();
                if (params.length == 3 && params[0] == String.class) constructor = c;
            }
            if (constructor == null) return;
            constructor.setAccessible(true);
            Object sample = null;
            for (Field field : first.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() == String.class) continue;
                field.setAccessible(true);
                if (field.get(first) != null) sample = field.get(first);
            }
            if (sample == null) return;

            String unit = isKilograms() ? "kg" : "lb";
            Float current = customPounds(selectedId);
            boolean currentHere = current != null && (current < 0) == gain;
            // The selected custom amount keeps its id, so the sheet marks it as selected.
            String id = currentHere ? selectedId : (gain ? ASK_GAIN_ID : ASK_LOSE_ID);
            Object label = text(sample, (gain ? "Gain" : "Lose") + " a custom amount (" + unit + ")…");
            Object detail = currentHere ? text(sample, describePounds(current)) : null;
            if (label == null) return;
            options.add(constructor.newInstance(id, label, detail));
        } catch (Exception ex) {
            Logger.printException(() -> "addWelcomeBackOptions failure", ex);
        }
    }

    /**
     * Injection point. Called with each Welcome back screen event.
     *
     * @return Kotlin Unit if the event was handled here (a custom amount is asked first), or null.
     */
    public static Object onWelcomeBackEvent(Object handler, Object event) {
        if (dispatchingCustom || event == null) return null;
        try {
            Field sheetField = null, idField = null;
            for (Field field : event.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                if (field.getType() == String.class) idField = field;
                else if (field.getType().isEnum()) sheetField = field;
            }
            if (sheetField == null || idField == null) return null;
            sheetField.setAccessible(true);
            idField.setAccessible(true);
            Object sheet = sheetField.get(event);
            String id = (String) idField.get(event);
            if (sheet == null || !"GOAL_PACE".equals(((Enum) sheet).name())) return null;
            boolean gain;
            if (ASK_LOSE_ID.equals(id)) gain = false;
            else if (ASK_GAIN_ID.equals(id)) gain = true;
            else if (customPounds(id) != null) gain = customPounds(id) < 0;
            else return null;

            final Field selectedIdField = idField;
            final boolean gainSelected = gain;
            Object unit = CompleteDiarySheet.kotlinUnit(event.getClass().getClassLoader());
            android.app.Activity activity = welcomeBackActivity.get();
            if (activity == null || activity.isFinishing()) return unit;
            lastContext = new java.lang.ref.WeakReference<>(activity);
            lastStoredPounds = customPounds(id);
            askAmount(activity, gain, amount -> {
                try {
                    float pounds = (isKilograms() ? amount * POUNDS_PER_KILOGRAM : amount) * (gainSelected ? -1 : 1);
                    selectedIdField.set(event, customId(pounds));
                    dispatchingCustom = true;
                    try {
                        // Select it through the screen, as if this option was tapped.
                        handler.getClass().getMethod("invoke", Object.class).invoke(handler, event);
                    } finally {
                        dispatchingCustom = false;
                    }
                    // Closing the dialog focuses the weight field, which opens the keyboard.
                    android.view.View window = activity.getWindow().getDecorView();
                    window.postDelayed(() -> {
                        android.view.View focused = activity.getCurrentFocus();
                        if (focused != null) focused.clearFocus();
                        ((android.view.inputmethod.InputMethodManager) activity
                                .getSystemService(Context.INPUT_METHOD_SERVICE))
                                .hideSoftInputFromWindow(window.getWindowToken(), 0);
                    }, 300);
                } catch (Exception ex) {
                    Logger.printException(() -> "Welcome back custom goal failure", ex);
                }
            });
            return unit;
        } catch (Exception ex) {
            Logger.printException(() -> "onWelcomeBackEvent failure", ex);
            return null;
        }
    }

    private static Field stringField(Object object) throws NoSuchFieldException {
        for (Field field : object.getClass().getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new NoSuchFieldException("String");
    }

    /** The app's text type (bsy) for a plain string, made like the given text of that type. */
    private static Object text(Object sample, String value) {
        try {
            Method method = plainText;
            if (method == null) {
                Class<?> base = sample.getClass();
                while (base.getSuperclass() != null && base.getSuperclass() != Object.class) base = base.getSuperclass();
                for (Class<?> nested : base.getDeclaredClasses()) {
                    for (Method m : nested.getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length == 1
                                && m.getParameterTypes()[0] == String.class && base.isAssignableFrom(m.getReturnType())) {
                            method = m;
                        }
                    }
                }
                if (method == null) return null;
                method.setAccessible(true);
                plainText = method;
            }
            return method.invoke(null, value);
        } catch (Exception ex) {
            Logger.printException(() -> "Welcome back text failure", ex);
            return null;
        }
    }

    // endregion
}
