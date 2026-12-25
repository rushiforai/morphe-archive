package app.morphe.extension.mfp.patches;

import java.time.LocalDate;

import app.morphe.extension.mfp.settings.Settings;

/**
 * The optional date to reach the goal weight by. MyFitnessPal has no goal date, so it is saved
 * on the device. The goal starts at the profile's starting weight and date.
 */
public final class GoalDate {
    private GoalDate() {
    }

    static final class Goal {
        final LocalDate startDate;
        final double startWeight;
        final LocalDate goalDate;
        final double goalWeight;

        Goal(LocalDate startDate, double startWeight, LocalDate goalDate, double goalWeight) {
            this.startDate = startDate;
            this.startWeight = startWeight;
            this.goalDate = goalDate;
            this.goalWeight = goalWeight;
        }
    }

    /** The goal date, or null if none is set. */
    public static LocalDate goalDate() {
        return parse(Settings.GOAL_WEIGHT_DATE.get());
    }

    /** Sets the goal date, or removes it with null. */
    public static void save(LocalDate date) {
        if (date == null) {
            Settings.GOAL_WEIGHT_DATE.save("");
            return;
        }
        Settings.GOAL_WEIGHT_DATE.save(date.toString());
    }

    /** Remembers the goal weight in pounds, read from the app, for the goal line. */
    static void setGoalPounds(double pounds) {
        if (pounds > 0) Settings.GOAL_WEIGHT_POUNDS.save(String.valueOf(pounds));
    }

    /**
     * Remembers the start of the goal: the profile's starting weight and its date (an
     * MfpProfile, whose startingWeight and startingWeightDate fields keep their names).
     */
    static void setStartFromProfile(Object profile) {
        try {
            java.lang.reflect.Field dateField = profile.getClass().getDeclaredField("startingWeightDate");
            java.lang.reflect.Field weightField = profile.getClass().getDeclaredField("startingWeight");
            dateField.setAccessible(true);
            weightField.setAccessible(true);
            String date = (String) dateField.get(profile);
            Object weight = weightField.get(profile);
            if (date == null || date.length() < 10 || weight == null) return;
            LocalDate start = LocalDate.parse(date.substring(0, 10));
            // MfpMeasuredValue: a unit name ("pounds", "kilograms", "stones") and a number value.
            double value = 0;
            String unit = "";
            for (java.lang.reflect.Field field : weight.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object fieldValue = field.get(weight);
                if (fieldValue instanceof Number) value = ((Number) fieldValue).doubleValue();
                else if (fieldValue instanceof String) unit = ((String) fieldValue).toLowerCase(java.util.Locale.ROOT);
            }
            double pounds = unit.startsWith("k") ? value * 2.20462 : unit.startsWith("st") ? value * 14 : value;
            if (pounds <= 0) return;
            Settings.GOAL_START_DATE.save(start.toString());
            Settings.GOAL_START_POUNDS.save(String.valueOf(pounds));
        } catch (Exception ex) {
            app.morphe.extension.shared.Logger.printDebug(() -> "GoalDate starting weight unavailable: " + ex);
        }
    }

    /** The profile's starting weight date, or null if not known. */
    static LocalDate startDate() {
        return parse(Settings.GOAL_START_DATE.get());
    }

    /** The profile's starting weight in pounds, or 0 if not known. */
    static double startPounds() {
        return number(Settings.GOAL_START_POUNDS.get());
    }

    /** The goal, with weights in pounds, or null if a part of it is not known. */
    static Goal get() {
        LocalDate goalDate = goalDate();
        LocalDate startDate = parse(Settings.GOAL_START_DATE.get());
        double startPounds = number(Settings.GOAL_START_POUNDS.get());
        double goalPounds = number(Settings.GOAL_WEIGHT_POUNDS.get());
        if (goalDate == null || startDate == null || startPounds <= 0 || goalPounds <= 0) return null;
        return new Goal(startDate, startPounds, goalDate, goalPounds);
    }

    private static LocalDate parse(String value) {
        try {
            return value == null || value.isEmpty() ? null : LocalDate.parse(value);
        } catch (Exception ex) {
            return null;
        }
    }

    private static double number(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception ex) {
            return 0;
        }
    }
}
