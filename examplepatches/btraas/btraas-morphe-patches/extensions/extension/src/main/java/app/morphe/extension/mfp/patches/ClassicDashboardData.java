package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.mfp.Reflection;
import app.morphe.extension.shared.Logger;

/**
 * Data and navigation for the classic dashboard.
 * <p>
 * Values come from the app's legacy services, the same ones the 26.14 dashboard used:
 * the diary day (nutrients eaten, goals adjusted for exercise, exercise), the step service,
 * the progress service (weight entries) and the user weight service (goal weight).
 * Obfuscated names are found during patching and passed in {@link #names()}.
 * Loading runs off the main thread; the screen reads the last loaded values.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
final class ClassicDashboardData {

    /** Obfuscated names, "key=value;...", set during patching. */
    static String names() {
        return ""; // Modified during patching.
    }

    private static Map<String, String> nameMap;

    private static String name(String key) {
        if (nameMap == null) {
            Map<String, String> map = new HashMap<>();
            for (String pair : names().split(";")) {
                int index = pair.indexOf('=');
                if (index > 0) map.put(pair.substring(0, index), pair.substring(index + 1));
            }
            nameMap = map;
        }
        return nameMap.get(key);
    }

    /** Nutrient goal cards: key to {name, unit, diary nutrient index}. */
    static final Map<String, String[]> NUTRIENTS = new LinkedHashMap<>();

    static {
        NUTRIENTS.put("carbohydrates", new String[]{"Carbohydrates", "g", "9"});
        NUTRIENTS.put("protein", new String[]{"Protein", "g", "12"});
        NUTRIENTS.put("fat", new String[]{"Fat", "g", "1"});
        NUTRIENTS.put("fiber", new String[]{"Fiber", "g", "10"});
        NUTRIENTS.put("sugar", new String[]{"Sugar", "g", "11"});
        NUTRIENTS.put("saturated_fat", new String[]{"Saturated Fat", "g", "2"});
        NUTRIENTS.put("sodium", new String[]{"Sodium", "mg", "7"});
        NUTRIENTS.put("cholesterol", new String[]{"Cholesterol", "mg", "6"});
        NUTRIENTS.put("potassium", new String[]{"Potassium", "mg", "8"});
    }

    static final class WeightPoint {
        final LocalDate date;
        final float value;

        WeightPoint(LocalDate date, float value) {
            this.date = date;
            this.value = value;
        }
    }

    private final Activity activity;
    /** One background thread for all dashboards, so recreated screens do not leave threads behind. */
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "ClassicDashboardData");
        thread.setDaemon(true);
        return thread;
    });
    /** Values are reloaded when the dashboard is shown again, and otherwise at most this often. */
    private static final long RELOAD_MILLIS = 60_000;

    // Values shown, replaced as a whole when a load finishes.
    float calorieGoal;
    float foodCalories;
    float exerciseCalories;
    float exerciseMinutes;
    boolean exerciseCounted = true;
    /** Net carbs mode is on: shown instead of carbohydrates. */
    boolean netCarbs;
    /** The user does not have Premium for the nutrient dashboard (Heart Healthy, Low Carb). */
    boolean nutrientDashboardLocked = true;
    float netCarbsConsumed;
    float netCarbsGoal;
    float carbs, carbsGoal, fat, fatGoal, protein, proteinGoal;
    float sodium, sodiumGoal, cholesterol, cholesterolGoal, sugar, sugarGoal, fiber, fiberGoal;
    private final float[] consumed = new float[21];
    private final float[] goals = new float[21];
    int mealsLogged;
    int daysSinceRegistration = -1;
    boolean hasStepSource;
    int steps;
    int stepGoal = 10000;
    int[] stepsHistory = new int[30];
    List<WeightPoint> weights = new ArrayList<>();
    float goalWeight;
    boolean kilograms;

    private volatile boolean loading;
    private volatile long loadedAt;
    private volatile int version;

    ClassicDashboardData(Activity activity) {
        this.activity = activity;
    }

    // region Loading

    void invalidate() {
        loadedAt = 0;
    }

    /** Starts a load if the values are older than RELOAD_MILLIS, or were invalidated. */
    void update() {
        if (loading || System.currentTimeMillis() - loadedAt < RELOAD_MILLIS) return;
        loading = true;
        EXECUTOR.execute(() -> {
            try {
                load();
            } catch (Throwable ex) {
                Logger.printException(() -> "ClassicDashboardData load failure", ex);
            } finally {
                loadedAt = System.currentTimeMillis();
                loading = false;
            }
        });
    }

    /** Text that changes when any shown value changes. */
    String snapshot() {
        return version + "";
    }

    private void load() throws Exception {
        Date today = startOfToday();
        String before = describe();

        loadDiaryDay(today);
        loadSteps(today);
        loadWeight();
        loadAccount();
        loadNetCarbs();

        if (!describe().equals(before)) version++;
    }

    private String describe() {
        return java.util.Arrays.toString(consumed) + java.util.Arrays.toString(goals) + exerciseCalories
                + exerciseMinutes + exerciseCounted + mealsLogged + daysSinceRegistration + hasStepSource + steps
                + stepGoal + java.util.Arrays.toString(stepsHistory) + weights.size()
                + (weights.isEmpty() ? "" : weights.get(weights.size() - 1).value) + goalWeight + kilograms
                + netCarbs + nutrientDashboardLocked;
    }

    private static Date startOfToday() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /** A legacy service from the app's Dagger component, by provider field name. */
    private Object service(String key) {
        try {
            Object app = activity.getApplication();
            Field componentField = Reflection.field(app.getClass(), name("component"));
            Object component = componentField.get(app);
            Field providerField = Reflection.field(component.getClass(), name(key));
            Object provider = providerField.get(component);
            return provider.getClass().getMethod("get").invoke(provider);
        } catch (Exception ex) {
            Logger.printDebug(() -> "ClassicDashboard service " + key + " unavailable: " + ex);
            return null;
        }
    }

    // Diary day: nutrients, goals, exercise, meals.

    /**
     * A diary day read from the database now. The diary service's cached day stays marked
     * valid after the new diary adds or changes entries, so its food, exercise and goal can be
     * out of date. This does what the service does on a cache miss: new day, set its date, load.
     */
    private Object freshDay(Class<?> dayClass, Date date) {
        try {
            Object day = dayClass.getConstructor().newInstance();
            for (Field field : dayClass.getDeclaredFields()) {
                if (field.getType() == Date.class && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    field.set(day, new Date(date.getTime()));
                    break;
                }
            }
            Method load = dayClass.getMethod(name("load"));
            load.invoke(day);
            return day;
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDashboardData freshDay failure", ex);
            return null;
        }
    }

    private void loadDiaryDay(Date date) throws Exception {
        Object diaryService = service("diary");
        Class<?> dayClass = Class.forName(name("day"), true, activity.getClassLoader());
        Object day = freshDay(dayClass, date);
        if (day == null && diaryService != null) {
            // getDiaryDayCacheEntry(Date) returns a cache entry holding the day.
            for (Method method : diaryService.getClass().getMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 1 && params[0] == Date.class
                        && method.getReturnType().getName().equals("com.myfitnesspal.feature.diary.service.a")) {
                    Object entry = method.invoke(diaryService, date);
                    for (Field field : entry.getClass().getDeclaredFields()) {
                        if (dayClass.isAssignableFrom(field.getType())) {
                            field.setAccessible(true);
                            day = field.get(entry);
                        }
                    }
                    break;
                }
            }
        }
        if (day == null) return;

        Method consumedMethod = dayClass.getMethod(name("consumed"), int.class);
        Method goalMethod = dayClass.getMethod(name("goal"), int.class);
        for (int i = 0; i <= 20; i++) {
            if (i > 16 && i != 20) continue;
            consumed[i] = (float) consumedMethod.invoke(day, i);
            goals[i] = (float) goalMethod.invoke(day, i);
        }
        exerciseCalories = (float) dayClass.getMethod(name("burned"), boolean.class).invoke(day, false);
        exerciseMinutes = (float) dayClass.getMethod(name("minutes")).invoke(day);

        // Meals with entries: the day's meal name to entries table.
        mealsLogged = 0;
        for (Field field : dayClass.getDeclaredFields()) {
            if (!Map.class.isAssignableFrom(field.getType())) continue;
            field.setAccessible(true);
            Object meals = field.get(day);
            if (meals instanceof Map) {
                for (Object entries : ((Map) meals).values()) {
                    if (entries instanceof Collection && !((Collection) entries).isEmpty()) mealsLogged++;
                }
            }
        }

        // Exercise calories count toward the goal unless exercise adjustment is off.
        for (Field field : dayClass.getDeclaredFields()) {
            if (!field.getName().equals("nutrientGoalService")) continue;
            field.setAccessible(true);
            Object goalService = Reflection.unwrapLazy(field.get(day));
            for (Method method : goalService.getClass().getMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 1 && params[0] == Date.class
                        && method.getReturnType().getName().equals("com.myfitnesspal.data.goals.model.MfpDailyGoal")) {
                    Object goal = method.invoke(goalService, date);
                    if (goal != null) {
                        Field assign = Reflection.field(goal.getClass(), "assignExerciseEnergy");
                        Object value = assign.get(goal);
                        exerciseCounted = value == null || !"off".equalsIgnoreCase(value.toString());
                    }
                    break;
                }
            }
        }

        foodCalories = consumed[0];
        // The day's calorie goal is the base goal; exercise is added to it separately.
        calorieGoal = goals[0];
        carbs = consumed[9];
        carbsGoal = goals[9];
        fat = consumed[1];
        fatGoal = goals[1];
        protein = consumed[12];
        proteinGoal = goals[12];
        sodium = consumed[7];
        sodiumGoal = goals[7];
        cholesterol = consumed[6];
        cholesterolGoal = goals[6];
        sugar = consumed[11];
        sugarGoal = goals[11];
        fiber = consumed[10];
        fiberGoal = goals[10];
        netCarbsConsumed = consumed[20];
        netCarbsGoal = goals[20];
    }

    float nutrient(String key) {
        String[] info = NUTRIENTS.get(key);
        return info == null ? 0 : consumed[Integer.parseInt(info[2])];
    }

    float nutrientGoal(String key) {
        String[] info = NUTRIENTS.get(key);
        return info == null ? 0 : goals[Integer.parseInt(info[2])];
    }

    // Steps: step service of the main screen.

    private void loadSteps(Date today) throws Exception {
        Object stepService = null;
        for (Class<?> c = activity.getClass(); c != null && stepService == null; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (field.getName().equals("stepService")) {
                    field.setAccessible(true);
                    stepService = Reflection.unwrapLazy(field.get(activity));
                }
            }
        }
        if (stepService == null) return;
        Object source = null;
        Method stepsForDay = null;
        Method stepsForRange = null;
        for (Method method : stepService.getClass().getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            String returnType = method.getReturnType().getName();
            if (params.length == 0 && returnType.equals("com.myfitnesspal.servicecore.model.MfpStepSource")) {
                source = method.invoke(stepService);
            } else if (params.length == 2 && params[0] == Date.class
                    && params[1].getName().equals("com.myfitnesspal.servicecore.model.MfpStepSource")) {
                stepsForDay = method;
            } else if (params.length == 2 && params[0] == Date.class && params[1] == Date.class
                    && List.class.isAssignableFrom(method.getReturnType())) {
                stepsForRange = method;
            }
        }
        hasStepSource = source != null;
        if (source == null) return;
        Object goal = Reflection.field(source.getClass(), "stepGoal").get(source);
        int goalValue = goal instanceof Number ? ((Number) goal).intValue() : 0;
        stepGoal = goalValue > 0 ? goalValue : 10000;
        if (stepsForDay != null) {
            Object day = stepsForDay.invoke(stepService, today, source);
            steps = day == null ? 0 : stepCount(day);
        }
        if (stepsForRange != null) {
            int[] history = new int[30];
            Calendar start = Calendar.getInstance();
            start.setTime(today);
            start.add(Calendar.DAY_OF_YEAR, -29);
            Calendar end = Calendar.getInstance();
            end.setTime(today);
            end.add(Calendar.DAY_OF_YEAR, 1);
            List list = (List) stepsForRange.invoke(stepService, start.getTime(), end.getTime());
            LocalDate first = LocalDate.now().minusDays(29);
            for (Object item : list) {
                Date date = firstOfType(item, Date.class);
                if (date == null) continue;
                LocalDate local = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                int index = (int) java.time.temporal.ChronoUnit.DAYS.between(first, local);
                if (index >= 0 && index < 30) history[index] = Math.max(history[index], stepCount(item));
            }
            history[29] = Math.max(history[29], steps);
            stepsHistory = history;
        }
    }

    private static int stepCount(Object metadata) {
        try {
            Object value = Reflection.field(metadata.getClass(), "steps").get(metadata);
            return value instanceof Number ? ((Number) value).intValue() : 0;
        } catch (Exception ex) {
            return 0;
        }
    }

    private static <T> T firstOfType(Object object, Class<T> type) {
        for (Class<?> c = object.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != type) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(object);
                    if (value != null) return (T) value;
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    // Weight: entries of the last 90 days from the progress service, goal from the user weight service.

    private void loadWeight() throws Exception {
        Object weightService = service("weight");
        Object unit = null;
        if (weightService != null) {
            for (Method method : weightService.getClass().getMethods()) {
                if (method.getParameterTypes().length == 0
                        && method.getReturnType().getName().equals("com.myfitnesspal.platform.units.Weight")) {
                    unit = method.invoke(weightService);
                }
            }
            kilograms = unit instanceof Enum && ((Enum) unit).name().startsWith("KILOGRAM");
            float goalPounds = (float) weightService.getClass().getMethod(name("goalWeight")).invoke(weightService);
            goalWeight = toUnit(goalPounds);
        }

        Object progressService = service("progress");
        if (progressService == null || unit == null) return;
        for (Method method : progressService.getClass().getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (params.length != 3 || params[0] != String.class || params[1] != int.class
                    || !params[2].isInstance(unit)) {
                continue;
            }
            // Ten years back, so the last entry before the 90 days starts the line.
            List entries = (List) method.invoke(progressService, "Weight", 3650, unit);
            List<WeightPoint> points = new ArrayList<>();
            for (Object entry : entries) {
                Date date = firstOfType(entry, Date.class);
                Double pounds = null;
                Boolean include = null;
                for (Field field : entry.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    field.setAccessible(true);
                    if (field.getType() == double.class && pounds == null) pounds = field.getDouble(entry);
                    if (field.getType() == boolean.class && include == null) include = field.getBoolean(entry);
                }
                if (date == null || pounds == null || Boolean.FALSE.equals(include)) continue;
                points.add(new WeightPoint(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                        toUnit(pounds.floatValue())));
            }
            points.sort((a, b) -> a.date.compareTo(b.date));
            weights = points;
            return;
        }
    }

    private float toUnit(float pounds) {
        return kilograms ? pounds / 2.20462f : pounds;
    }

    // Account: days since registration, for the logging progress messages.

    /**
     * Net carbs mode and the nutrient dashboard Premium feature, from the app's net carbs
     * service. Net carbs mode is on when its setting is on, it is available, and the user has
     * Premium for it.
     */
    private void loadNetCarbs() {
        // Premium cards stay locked unless the Premium check succeeds.
        boolean locked = true;
        try {
            Object service = service("netCarbs");
            if (service == null) return;
            netCarbs = (boolean) service.getClass().getMethod(name("netCarbsEnabled")).invoke(service);
            locked = !hasPremiumFeature(service, "NutrientDashboard");
        } catch (Exception ex) {
            if (!netCarbsFailureLogged) {
                netCarbsFailureLogged = true;
                Logger.printException(() -> "ClassicDashboardData loadNetCarbs failure", ex);
            }
        } finally {
            nutrientDashboardLocked = locked;
        }
    }

    /** Logged once: the data reloads every minute. */
    private static boolean netCarbsFailureLogged;

    /** The Premium check of a feature, with the Premium service the net carbs service holds. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private boolean hasPremiumFeature(Object netCarbsService, String featureName) throws Exception {
        Class featureClass = Class.forName(name("feature"), true, activity.getClassLoader());
        Object feature = Enum.valueOf(featureClass, featureName);
        for (Field field : netCarbsService.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object premium = Reflection.unwrapLazy(field.get(netCarbsService));
            if (premium == null) continue;
            try {
                Method has = premium.getClass().getMethod(name("premiumHas"), featureClass);
                return (boolean) has.invoke(premium, feature);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new IllegalStateException("Premium service not found");
    }

    private void loadAccount() {
        try {
            Object session = service("session");
            if (session == null) return;
            Object user = session.getClass().getMethod("getUser").invoke(session);
            for (Method method : user.getClass().getMethods()) {
                if (method.getParameterTypes().length == 0
                        && method.getReturnType().getName().equals("com.myfitnesspal.servicecore.model.MfpAccount")) {
                    Object account = method.invoke(user);
                    Object created = account == null ? null : Reflection.field(account.getClass(), "createdAt").get(account);
                    if (created != null) {
                        LocalDate date = LocalDate.parse(created.toString().substring(0, 10));
                        daysSinceRegistration = (int) java.time.temporal.ChronoUnit.DAYS.between(date, LocalDate.now());
                    }
                    return;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "ClassicDashboard account: " + ex);
        }
    }

    // endregion

    // region Display text

    String energyLabel() {
        return "Calories";
    }

    String exerciseTimeText() {
        int minutes = Math.round(exerciseMinutes);
        return String.format(java.util.Locale.getDefault(), "%d:%02d hr", minutes / 60, minutes % 60);
    }

    private static final String[] TITLES = {
            "Powering up", "Charging ahead", "On a roll", "Crushing it!", "Final push, let’s go", "Goal getter!"
    };

    private static final String[] DAY_MESSAGES = {
            "Welcome! Logging what you eat is the first step toward your goals. Tap + to get started.",
            "Wanna move that bar? Just focus on logging for now. It’ll be a habit in no time! ✨",
            "Don’t sweat the numbers this week. Learning to log can move you closer to your goals.",
            "Simply keeping track of your food leads to better choices. It’s science! Tap + to log.",
            "Building a logging habit takes practice — and the more you log, the easier it becomes. 💫",
            "As you log, you’ll become aware of your habits—and it’ll get easier to make healthy choices.",
            "Log as many meals as you can today. You’ll have a more realistic picture of how you eat.",
            "Nutrition features unlocked! Now you can fill your bar with smart food choices, too! 🎉",
            "Logging is still #1, but these three nutrients can support your weight goal—and fill your bar.",
            "Focus on logging foods with protein & fiber—eating enough can help you feel fuller, longer.",
            "People who track a whole day of meals are often surprised by their protein. 😲",
            "Are you getting enough of the nutrients that support your goal? Check here!",
            "Greater awareness = better decisions. Keep logging and learning! Tap + to log.",
            "The more you log, the smarter we get. Keep logging for personalized recommendations.",
    };

    /**
     * Today's logging progress, 0 to 1. The 26.14 card used a score from MyFitnessPal's servers
     * that 26.46 no longer provides; this uses meals logged and calories toward the goal.
     */
    float loggingFraction() {
        float meals = Math.min(1f, mealsLogged / 3f);
        float calories = calorieGoal <= 0 ? (foodCalories > 0 ? 1 : 0) : Math.min(1f, foodCalories / calorieGoal);
        return meals * 0.5f + calories * 0.5f;
    }

    String loggingTitle() {
        float score = loggingFraction();
        int index = score <= 0.1f ? 0 : score <= 0.25f ? 1 : score <= 0.49f ? 2 : score <= 0.74f ? 3 : score <= 0.89f ? 4 : 5;
        return TITLES[index];
    }

    String loggingDescription() {
        if (daysSinceRegistration >= 0 && daysSinceRegistration < DAY_MESSAGES.length) {
            return DAY_MESSAGES[daysSinceRegistration];
        }
        if (mealsLogged == 0) return DAY_MESSAGES[0];
        return "You’ve logged " + mealsLogged + (mealsLogged == 1 ? " meal" : " meals") + " and "
                + ClassicDashboard.number(protein) + "g of " + ClassicDashboard.number(proteinGoal)
                + "g protein today. See how to boost your progress!";
    }

    // endregion

    // region Today tab

    private static final java.util.Set<String> MAIN_TABS = new java.util.HashSet<>(java.util.Arrays.asList(
            "MANAGE_MY_DAY", "DASHBOARD", "DIARY", "COACH", "PROGRESS", "MEAL_PLANNING", "MORE"));

    private Object mainViewModel;
    private Field selectedTabField;

    /** If the main screen shows the Today tab (MANAGE_MY_DAY). */
    boolean isTodayTabSelected() {
        try {
            if (selectedTabField == null) findSelectedTab();
            if (selectedTabField == null) return false;
            Object holder = selectedTabField.get(mainViewModel);
            Object value = holder.getClass().getMethod("getValue").invoke(holder);
            return value != null && value.toString().equals("MANAGE_MY_DAY");
        } catch (Exception ex) {
            return false;
        }
    }

    private void findSelectedTab() throws Exception {
        Object store = activity.getClass().getMethod("getViewModelStore").invoke(activity);
        for (Field mapField : store.getClass().getDeclaredFields()) {
            if (!Map.class.isAssignableFrom(mapField.getType())) continue;
            mapField.setAccessible(true);
            for (Object vm : ((Map<?, ?>) mapField.get(store)).values()) {
                for (Field field : vm.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    field.setAccessible(true);
                    Object holder = field.get(vm);
                    if (holder == null) continue;
                    try {
                        Object value = holder.getClass().getMethod("getValue").invoke(holder);
                        // The selected tab, a MainTab object whose text is its name.
                        if (value != null && MAIN_TABS.contains(value.toString())) {
                            mainViewModel = vm;
                            selectedTabField = field;
                            return;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    // endregion

    // region Navigation

    private void start(String className, Bundle extras) {
        try {
            Intent intent = new Intent();
            intent.setClassName(activity, className);
            if (extras != null) intent.putExtras(extras);
            activity.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDashboard open " + className + " failure", ex);
        }
    }

    private static Bundle extras(Object... pairs) {
        Bundle bundle = new Bundle();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            String key = (String) pairs[i];
            Object value = pairs[i + 1];
            if (value instanceof String) bundle.putString(key, (String) value);
            else if (value instanceof Integer) bundle.putInt(key, (Integer) value);
            else if (value instanceof Boolean) bundle.putBoolean(key, (Boolean) value);
        }
        return bundle;
    }

    private static String mealForTimeOfDay() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour < 11 ? "Breakfast" : hour < 15 ? "Lunch" : hour < 21 ? "Dinner" : "Snacks";
    }

    void openFoodSearch() {
        start("com.myfitnesspal.feature.search.ui.activity.FoodSearchActivityV2",
                extras("user_meal_name", mealForTimeOfDay(), "entry_point", "Dashboard", "feature", "tap_search"));
    }

    /** Nutrition screen: 0 Calories, 1 Nutrients, 2 Macros. */
    void openNutrition(int tab) {
        String screen = tab == 2 ? "Macros" : tab == 1 ? "Nutrients" : "Calories";
        start("com.myfitnesspal.feature.nutrition.uiV2.host.NutritionActivity", extras("screen", screen));
    }

    void openStepsSettings() {
        start("com.myfitnesspal.feature.settings.ui.activity.StepsSettingsActivity", null);
    }

    void openStepsProgress() {
        start("com.myfitnesspal.feature.progress.ui.activity.ProgressActivity", extras("measurementType", "Steps"));
    }

    void openWeightProgress() {
        openWeightProgress(null);
    }

    /**
     * Opens the weight progress screen.
     *
     * @param graphPeriod Name of the app's GraphPeriod to show, or null for the app's choice.
     */
    void openWeightProgress(String graphPeriod) {
        String className = "com.myfitnesspal.feature.progress.ui.activity.ProgressActivity";
        try {
            Intent intent = new Intent();
            intent.setClassName(activity, className);
            intent.putExtra("measurementType", "Weight");
            if (graphPeriod != null) {
                putEnum(intent, "graph_period", "com.myfitnesspal.feature.progress.constants.GraphPeriod", graphPeriod);
            }
            activity.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDashboard open " + className + " failure", ex);
        }
    }

    void openAddWeight() {
        try {
            Intent intent = new Intent();
            intent.setClassName(activity, "com.myfitnesspal.feature.progress.ui.activity.AddWeightActivity");
            putEnum(intent, "extra_entry_point", "com.myfitnesspal.feature.progress.constants.ProgressEntryPoint", "Unknown");
            putEnum(intent, "extra_initial_import_device", "com.myfitnesspal.feature.progress.constants.ImportDevice", "None");
            activity.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "openAddWeight failure", ex);
            openWeightProgress();
        }
    }

    private void putEnum(Intent intent, String key, String enumClass, String constant) {
        try {
            Class type = Class.forName(enumClass, true, activity.getClassLoader());
            for (Object value : type.getEnumConstants()) {
                if (((Enum) value).name().equalsIgnoreCase(constant)) {
                    intent.putExtra(key, (java.io.Serializable) value);
                    return;
                }
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Shows the Today tab as Dashboard, with the classic dashboard icons. The tab is a
     * singleton with an Integer title and two int icons (normal and selected).
     */
    static void relabelTodayTab(Activity activity) {
        try {
            int title = app.morphe.extension.shared.ResourceUtils.getStringIdentifier("morphe_mfp_classic_dashboard_tab");
            int icon = app.morphe.extension.shared.ResourceUtils.getDrawableIdentifier("morphe_classic_ic_bottom_nav_dashboard");
            int selected = app.morphe.extension.shared.ResourceUtils.getDrawableIdentifier("morphe_classic_ic_bottom_nav_dashboard_selected");
            int home = app.morphe.extension.shared.ResourceUtils.getDrawableIdentifier("ic_system_home");
            if (title == 0 || icon == 0 || selected == 0) return;
            Class<?> tabClass = Class.forName(name("todayTab"), true, activity.getClassLoader());
            Object tab = null;
            for (Field field : tabClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == tabClass) {
                    field.setAccessible(true);
                    tab = field.get(null);
                }
            }
            if (tab == null) return;
            List<Field> icons = new ArrayList<>();
            for (Field field : tabClass.getSuperclass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (field.getType() == Integer.class) field.set(tab, title);
                else if (field.getType() == int.class) icons.add(field);
            }
            // The normal icon is ic_system_home; the other int is the selected icon.
            for (Field field : icons) {
                int current = field.getInt(tab);
                if (current == icon || current == selected) continue;
                field.setInt(tab, current == home ? icon : selected);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "relabelTodayTab failure", ex);
        }
    }

    /** As in the classic dashboard: Cardiovascular, Strength or Workout Routines. */
    void openAddExercise() {
        String[] types = {"Cardiovascular", "Strength", "Workout Routines"};
        new AlertDialog.Builder(activity)
                .setTitle("Exercises")
                .setItems(types, (dialog, which) -> {
                    if (which == 2) {
                        openWorkouts();
                        return;
                    }
                    start("com.myfitnesspal.feature.exercise.ui.activity.ExerciseSearchActivity",
                            extras("exerciseType", which, "go_to_diary", false));
                })
                .show();
    }

    void openDiary() {
        start("com.myfitnesspal.feature.diary.ui.diaryV2.DiaryV2Activity", null);
    }

    void openGoals() {
        start("com.myfitnesspal.feature.goals.ui.activity.GoalsActivity", null);
    }

    void openProfile() {
        start("com.myfitnesspal.feature.profile.ui.me.MeMainActivity", null);
    }

    void openMessages() {
        start("com.myfitnesspal.feature.home.ui.activity.HomeMessagesActivity", null);
    }

    void openUpsell() {
        start("com.myfitnesspal.feature.upsell.UpsellActivity", null);
    }

    void openSleep() {
        start("com.myfitnesspal.sleep.feature.ui.SleepActivity", null);
    }

    void openRecipes() {
        start("com.myfitnesspal.feature.recipecollection.ui.activity.ManagedRecipesActivity",
                extras("return_to_caller", false));
    }

    void openWorkouts() {
        // The workout routines SDK screen, opened as the More menu does.
        try {
            String[] parts = name("workouts").split(",");
            Class holder = Class.forName(parts[0], true, activity.getClassLoader());
            Object sdk = holder.getMethod(parts[1]).invoke(null);
            sdk.getClass().getMethod(parts[2], android.content.Context.class).invoke(sdk, activity);
        } catch (Exception ex) {
            Logger.printException(() -> "openWorkouts failure", ex);
        }
    }

    void openAppGallery() {
        start("com.myfitnesspal.feature.appgallery.ui.AppGalleryActivity", null);
    }

    void openFriends() {
        start("com.myfitnesspal.feature.friends.ui.FriendsActivity", null);
    }

    void openCommunity() {
        start("com.myfitnesspal.feature.community.ui.CommunityActivity", null);
    }

    // endregion
}
