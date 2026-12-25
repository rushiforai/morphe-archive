package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.mfp.Reflection;
import app.morphe.extension.shared.Logger;

/**
 * Classic diary layout shown over the diary screen: date bar, "Calories Remaining"
 * (Goal - Food + Exercise = Remaining) and meal sections with entries and ADD FOOD.
 * <p>
 * It is drawn from the diary screen's own state, and actions use the diary's own
 * view model and navigator, so logging, editing and date changes work as usual.
 * The state is read through its Kotlin data class text (toString), which lists
 * property names, instead of obfuscated field names.
 */
@SuppressWarnings({"unused", "rawtypes"})
public final class ClassicDiary {
    private static final int ACCENT = 0xFF0066FF;
    private static final long REFRESH_MILLIS = 400;

    /** Log food view model method name, set during patching. */
    public static String logFoodMethodName() {
        return ""; // Modified during patching.
    }

    /**
     * The diary service that deletes exercise entries, as "service class,get method,delete method":
     * get(long localId) returns the entry, delete(entry) deletes it. Modified during patching.
     */
    public static String exerciseServiceNames() {
        return ""; // Modified during patching.
    }

    /** Diary event classes that take arguments ("Name=class;..."), set during patching. */
    public static String eventClassNames() {
        return ""; // Modified during patching.
    }

    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    public static boolean enabled() {
        try {
            return isPatchIncluded() && Settings.CLASSIC_DIARY.get();
        } catch (Exception ex) {
            return false;
        }
    }

    // region Attach

    /**
     * Injection point. Called at the end of the diary screen's onCreate. Adds the classic
     * layout above the new diary and below the Diary tab's tab bar, if there is one.
     */
    public static void onDiaryCreated(Activity activity) {
        if (!enabled()) return;
        try {
            boolean tabMode = activity.getIntent().getBooleanExtra(DiaryTabPatch.EXTRA_DIARY_TAB, false);
            // The Diary tab's own hook does this in tab mode.
            if (!tabMode) DiaryIdleFix.attach(activity);
            new ClassicDiary(activity, tabMode).install();
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary attach failure", ex);
        }
    }

    private final Activity activity;
    /** Canonical meal name to display name, in diary order. */
    private final Map<String, String> meals = new java.util.LinkedHashMap<>();
    private final Map<Long, String> entryMeals = new java.util.HashMap<>();
    private String currentDate;
    private final boolean tabMode;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private FrameLayout content;
    private View screen;
    private FrameLayout root;
    private LinearLayout list;
    private String lastRendered;
    private Object lastState;

    private ClassicDiary(Activity activity, boolean tabMode) {
        this.activity = activity;
        this.tabMode = tabMode;
    }

    private void install() {
        content = activity.findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;
        screen = content.getChildAt(0);

        root = new FrameLayout(activity);
        root.setBackgroundColor(color(android.R.attr.colorBackground, 0xFFFFFFFF));
        root.setClickable(true); // The new diary below must not get touches.

        ScrollView scroll = new ScrollView(activity);
        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll);

        // Above the new diary, below the tab bar (added later).
        content.addView(root, 1, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Clear the status bar; leave room for the tab bar like the diary below.
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            WindowInsets insets = root.getRootWindowInsets();
            int top = insets == null ? 0 : insets.getInsets(WindowInsets.Type.statusBars()).top;
            if (root.getPaddingTop() != top) root.setPadding(0, top, 0, 0);
            ViewGroup.MarginLayoutParams below = (ViewGroup.MarginLayoutParams) screen.getLayoutParams();
            ViewGroup.MarginLayoutParams own = (ViewGroup.MarginLayoutParams) root.getLayoutParams();
            if (own.bottomMargin != below.bottomMargin) {
                own.bottomMargin = below.bottomMargin;
                root.setLayoutParams(own);
            }
        });

        renderLoading();
        new ScreenLoop(activity, REFRESH_MILLIS, this::refresh, null).start();
    }

    private void refresh() {
        try {
            update();
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary update failure", ex);
        }
    }

    // endregion

    // region Diary state

    private Object viewModel;
    private Field stateField;

    private Object viewModel() throws Exception {
        if (viewModel != null) return viewModel;
        Object store = activity.getClass().getMethod("getViewModelStore").invoke(activity);
        for (Field field : store.getClass().getDeclaredFields()) {
            if (!Map.class.isAssignableFrom(field.getType())) continue;
            field.setAccessible(true);
            for (Object value : ((Map<?, ?>) field.get(store)).values()) {
                if (value.getClass().getName().endsWith("DiaryV2ViewModel")) return viewModel = value;
            }
        }
        return null;
    }

    /** The diary UI state: "DiaryV2UiState(pages=[...], settledIndex=..., ...)". */
    private Object state() throws Exception {
        Object vm = viewModel();
        if (vm == null) return null;
        if (stateField == null) {
            for (Field field : vm.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object holder = field.get(vm);
                Object value = flowValue(holder);
                if (value != null && value.toString().startsWith("DiaryV2UiState(")) {
                    stateField = field;
                    break;
                }
            }
        }
        return stateField == null ? null : flowValue(stateField.get(vm));
    }

    private static Object flowValue(Object holder) {
        if (holder == null) return null;
        try {
            return holder.getClass().getMethod("getValue").invoke(holder);
        } catch (Exception ex) {
            return null;
        }
    }

    private void update() throws Exception {
        Object state = state();
        // The view model replaces its state whenever something changes.
        if (state == null || state == lastState) return;
        lastState = state;

        Matcher index = Pattern.compile(", settledIndex=(\\d+)").matcher(state.toString());
        List pages = null;
        for (Field field : state.getClass().getDeclaredFields()) {
            if (List.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                pages = (List) field.get(state);
                break;
            }
        }
        if (pages == null || !index.find()) return;
        int settled = Integer.parseInt(index.group(1));
        if (settled < 0 || settled >= pages.size()) return;

        String page = pages.get(settled).toString();
        if (page.equals(lastRendered)) return;
        lastRendered = page;
        render(page);
    }

    // endregion

    // region Parsing

    private static String value(String text, String key) {
        Matcher m = Pattern.compile("\\b" + Pattern.quote(key) + "=([^,()\\[\\]]*)").matcher(text);
        return m.find() ? m.group(1).trim() : null;
    }

    private static String textResource(String text, String key) {
        Matcher m = Pattern.compile("\\b" + Pattern.quote(key) + "=SimpleTextResource\\(text=([^)]*)\\)").matcher(text);
        return m.find() ? m.group(1) : null;
    }

    private static float number(String text) {
        if (text == null) return 0;
        Matcher m = Pattern.compile("-?\\d+(\\.\\d+)?").matcher(text.replace(",", ""));
        return m.find() ? Float.parseFloat(m.group()) : 0;
    }

    /** The bracketed value after "key=[", with nested brackets. */
    private static String bracketed(String text, String key) {
        int start = text.indexOf(key + "=[");
        if (start < 0) return null;
        start += key.length() + 2;
        int depth = 1;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '[' || c == '(') depth++;
            else if (c == ']' || c == ')') {
                if (--depth == 0) return text.substring(start, i);
            }
        }
        return null;
    }

    /**
     * The diary's meal items, by where each MealHeader, FoodRow and MealFooter starts. Food
     * names are free text, so their brackets and commas can't be counted.
     */
    private static List<String> diaryItems(String page) {
        List<String> items = new ArrayList<>();
        int listStart = page.indexOf("items=[");
        if (listStart < 0) return items;
        Matcher m = Pattern.compile("(?<=\\[|, )(MealHeader|FoodRow|MealFooter)\\(").matcher(page);
        int start = -1;
        while (m.find(start < 0 ? listStart : start + 1)) {
            if (start >= 0) items.add(page.substring(start, m.start()));
            start = m.start();
        }
        if (start >= 0) items.add(page.substring(start));
        return items;
    }

    /** A meal's calories, such as "1,450". */
    private static String energyDisplay(String item) {
        Matcher m = Pattern.compile("\\benergyDisplay=(-?[\\d,.]+)").matcher(item);
        return m.find() ? m.group(1) : null;
    }

    /** Splits "A(...), B(...)" at the top level. */
    private static List<String> topLevel(String text) {
        List<String> parts = new ArrayList<>();
        if (text == null) return parts;
        int depth = 0, start = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '(' || c == '[') depth++;
            else if (c == ')' || c == ']') depth--;
            else if (c == ',' && depth == 0) {
                parts.add(text.substring(start, i).trim());
                start = i + 1;
            }
        }
        if (start < text.length()) parts.add(text.substring(start).trim());
        return parts;
    }

    // endregion

    // region Rendering

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics()));
    }

    private int color(int attr, int fallback) {
        TypedArray array = activity.getTheme().obtainStyledAttributes(new int[]{attr});
        try {
            return array.getColor(0, fallback);
        } finally {
            array.recycle();
        }
    }

    private int primary() {
        return color(android.R.attr.textColorPrimary, 0xFF000000);
    }

    private int secondary() {
        return color(android.R.attr.textColorSecondary, 0xFF757575);
    }

    private int divider() {
        return (secondary() & 0x00FFFFFF) | 0x33000000;
    }

    private int sectionBackground() {
        return (secondary() & 0x00FFFFFF) | 0x14000000;
    }

    private TextView text(String value, float sp, int color, boolean bold) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private View line() {
        View view = new View(activity);
        view.setBackgroundColor(divider());
        view.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.5f))));
        return view;
    }

    private View gap() {
        View view = new View(activity);
        view.setBackgroundColor(sectionBackground());
        view.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(10)));
        return view;
    }

    private static String formatCalories(float value) {
        return NumberFormat.getIntegerInstance().format(Math.round(value));
    }

    private void renderLoading() {
        list.removeAllViews();
        TextView loading = text("Loading…", 16, secondary(), false);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(0, dp(48), 0, dp(48));
        list.addView(loading);
    }

    private void render(String page) {
        list.removeAllViews();
        String date = value(page, "date");
        list.addView(dateBar(date));
        list.addView(line());

        if (!page.contains("dayState=Content(")) {
            TextView loading = text("Loading…", 16, secondary(), false);
            loading.setGravity(Gravity.CENTER);
            loading.setPadding(0, dp(48), 0, dp(48));
            list.addView(loading);
            return;
        }

        int dayStart = page.indexOf("mmdDay=MMDDay(");
        if (dayStart < 0) return;
        String day = page.substring(dayStart);
        boolean dayComplete = "true".equals(value(day, "isDayComplete"));
        float goal = number(value(day, "calorieGoal"));
        float food = number(value(day, "calories"));
        float exercise = exerciseCalories(day);
        list.addView(caloriesRemaining(goal, food, exercise));
        list.addView(gap());

        // Meal sections: MealHeader, FoodRow..., MealFooter.
        meals.clear();
        entryMeals.clear();
        currentDate = date;
        LinearLayout section = null;
        String meal = null;
        for (String item : diaryItems(page)) {
            if (item.startsWith("MealHeader(")) {
                // Edit mode has no MealFooter items, so close the previous meal here too.
                if (section != null) finishMeal(section, meal);
                meal = value(item, "canonicalMealName");
                String name = textResource(item, "displayName");
                meals.put(meal, name == null ? meal : name);
                section = mealSection(name == null ? meal : name, energyDisplay(item));
                list.addView(section);
                if (item.contains("isEmpty=true")) {
                    finishMeal(section, meal);
                    section = null;
                }
            } else if (item.startsWith("FoodRow(") && section != null) {
                section.addView(foodRow(item, meal));
            } else if (item.startsWith("MealFooter(") && section != null) {
                finishMeal(section, meal);
                section = null;
            }
        }
        if (section != null) finishMeal(section, meal);

        list.addView(exerciseSection(day, exercise));
        list.addView(waterSection(number(value(day, "waterMilliliters"))));
        list.addView(bottomButtons(dayComplete));
    }

    private float exerciseCalories(String day) {
        String entries = bracketed(day, "exerciseEntries");
        if (entries == null || entries.isEmpty()) return 0;
        float total = 0;
        for (String entry : topLevel(entries)) {
            String burned = value(entry, "calories");
            if (burned == null) burned = value(entry, "energy");
            total += number(burned);
        }
        return total;
    }

    private View dateBar(String isoDate) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));

        if (!tabMode) {
            TextView back = arrow("←");
            back.setOnClickListener(v -> activity.finish());
            bar.addView(back);
        }

        TextView previous = arrow("‹");
        previous.setOnClickListener(v -> sendEvent("ChevronPrevious"));
        bar.addView(previous);

        TextView label = text(dateLabel(isoDate), 17, primary(), false);
        label.setGravity(Gravity.CENTER);
        bar.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView next = arrow("›");
        next.setOnClickListener(v -> sendEvent("ChevronNext"));
        bar.addView(next);
        return bar;
    }

    private TextView arrow(String symbol) {
        TextView view = text(symbol, 26, primary(), false);
        view.setGravity(Gravity.CENTER);
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(52), dp(48)));
        return view;
    }

    private static String dateLabel(String isoDate) {
        try {
            LocalDate date = LocalDate.parse(isoDate);
            LocalDate today = LocalDate.now();
            if (date.equals(today)) return "Today";
            if (date.equals(today.minusDays(1))) return "Yesterday";
            if (date.equals(today.plusDays(1))) return "Tomorrow";
            return date.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()));
        } catch (Exception ex) {
            return isoDate == null ? "" : isoDate;
        }
    }

    private View caloriesRemaining(float goal, float food, float exercise) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));
        box.addView(text("Calories Remaining", 16, primary(), false));

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, 0);
        // From the rounded numbers shown, so the sum adds up.
        float remaining = Math.round(goal) - Math.round(food) + Math.round(exercise);
        LinearLayout result = column(formatCalories(remaining), "Remaining", true);
        if (remaining < 0) ((TextView) result.getChildAt(0)).setTextColor(0xFFE53935);
        // Equal space between every number and sign, as in the classic diary.
        View[] items = {column(formatCalories(goal), "Goal", false), operator("−"),
                column(formatCalories(food), "Food", false), operator("+"),
                column(formatCalories(exercise), "Exercise", false), operator("="), result};
        for (int i = 0; i < items.length; i++) {
            if (i > 0) row.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
            row.addView(items[i]);
        }
        box.addView(row);
        return box;
    }

    private LinearLayout column(String value, String label, boolean emphasized) {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        column.addView(text(value, emphasized ? 22 : 18, primary(), emphasized));
        column.addView(text(label, 13, secondary(), false));
        return column;
    }

    private TextView operator(String symbol) {
        TextView view = text(symbol, 18, secondary(), false);
        view.setPadding(0, 0, 0, dp(18));
        return view;
    }

    private LinearLayout mealSection(String name, String energy) {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(16), dp(16), dp(12));
        header.addView(text(name, 22, primary(), true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        float calories = energy == null || energy.equals("null") ? 0 : number(energy);
        header.addView(text(formatCalories(calories), 18, primary(), true));
        section.addView(header);
        section.addView(line());
        return section;
    }

    private View foodRow(String item, String meal) {
        String id = value(item, "foodEntryId");
        String name = textResource(item, "name");
        String brand = value(item, "brandName");
        String serving = value(item, "secondaryText");
        Matcher energy = Pattern.compile("energyDisplay=(-?[\\d,.]+)\\)").matcher(item);
        String calories = energy.find() ? energy.group(1) : "";

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(16), dp(10));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(name == null ? "" : name, 16, primary(), false));
        StringBuilder detail = new StringBuilder();
        if (brand != null && !brand.isEmpty() && !brand.equals("null")) detail.append(brand).append(", ");
        if (serving != null && !serving.equals("null")) detail.append(serving);
        if (detail.length() > 0) texts.addView(text(detail.toString(), 13, secondary(), false));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text(calories, 16, primary(), false));

        row.setBackground(ripple());
        if (id != null) {
            long entryId = Long.parseLong(id);
            entryMeals.put(entryId, meal);
            row.setOnClickListener(v -> openEntry(entryId));
            row.setOnLongClickListener(v -> {
                showEntryMenu(entryId);
                return true;
            });
        }

        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(row);
        wrapper.addView(line());
        return wrapper;
    }

    private void finishMeal(LinearLayout section, String meal) {
        TextView add = text("ADD FOOD", 16, ACCENT, true);
        add.setPadding(dp(16), dp(14), dp(16), dp(14));
        add.setBackground(ripple());
        add.setOnClickListener(v -> logFood(meal));
        section.addView(add);
        section.addView(gap());
    }

    private TextView actionText(String label, View.OnClickListener listener) {
        TextView add = text(label, 16, ACCENT, true);
        add.setPadding(dp(16), dp(14), dp(16), dp(14));
        add.setBackground(ripple());
        add.setOnClickListener(listener);
        return add;
    }

    private View exerciseSection(String day, float total) {
        LinearLayout section = mealSection("Exercise", String.valueOf(Math.round(total)));
        String entries = bracketed(day, "exerciseEntries");
        for (String entry : topLevel(entries)) {
            if (entry.isEmpty()) continue;
            // MMDExerciseEntry(timestamp=..., description=..., calories=..., seconds=..., ...).
            // The description can contain commas.
            int start = entry.indexOf("description=");
            int end = entry.indexOf(", calories=");
            String name = start >= 0 && end > start ? entry.substring(start + 12, end) : "";
            String detail = null;
            if (entry.contains("exerciseType=STRENGTH")) {
                int sets = Math.round(number(value(entry, "sets")));
                int reps = Math.round(number(value(entry, "repetitions")));
                if (sets > 0) detail = sets + " sets x " + reps + " reps";
            } else {
                int minutes = Math.round(number(value(entry, "seconds")) / 60);
                if (minutes > 0) detail = minutes + " minutes";
            }
            String id = value(entry, "exerciseEntryId");
            View.OnClickListener open = id == null ? null : v -> openExercise(Long.parseLong(id));
            View row = detailRow(name, detail, formatCalories(number(value(entry, "calories"))), open);
            if (id != null) {
                ((ViewGroup) row).getChildAt(0).setOnLongClickListener(v -> {
                    dialog("Diary").setItems(new CharSequence[]{"Delete Entry"},
                            (d, which) -> deleteExercise(Long.parseLong(id))).show();
                    return true;
                });
            }
            section.addView(row);
        }
        section.addView(actionText("ADD EXERCISE", v -> addExercise()));
        section.addView(gap());
        return section;
    }

    private View waterSection(float milliliters) {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);
        TextView header = text("Water", 22, primary(), true);
        header.setPadding(dp(16), dp(16), dp(16), dp(12));
        section.addView(header);
        section.addView(line());
        String amount = CustomWeeklyGoalPatch.isKilograms()
                ? Math.round(milliliters) + " mL"
                : Math.round(milliliters / 29.5735f) + " oz";
        View row = detailRow("Water", amount, "", v -> openWater());
        section.addView(row);
        section.addView(actionText("ADD WATER", v -> openWater()));
        section.addView(gap());
        return section;
    }

    private View detailRow(String title, String detail, String trailing, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(title, 16, primary(), false));
        if (detail != null) texts.addView(text(detail, 13, secondary(), false));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text(trailing, 16, primary(), false));
        if (listener != null) {
            row.setBackground(ripple());
            row.setOnClickListener(listener);
        }
        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(row);
        wrapper.addView(line());
        return wrapper;
    }

    /** @param dayComplete If the shown day is already complete: the Complete button is then grey. */
    private View bottomButtons(boolean dayComplete) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(24));

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView nutrition = pillButton("Nutrition", false);
        nutrition.setOnClickListener(v -> openNutrition());
        TextView notes = pillButton("Notes", false);
        notes.setOnClickListener(v -> showNotesMenu());
        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0, dp(44), 1f);
        left.setMarginEnd(dp(8));
        LinearLayout.LayoutParams right = new LinearLayout.LayoutParams(0, dp(44), 1f);
        right.setMarginStart(dp(8));
        row.addView(nutrition, left);
        row.addView(notes, right);
        box.addView(row);

        // Still opens the sheet when the day is already complete, as Today does.
        TextView complete = dayComplete
                ? pillButton("\u2713 Diary Complete", false)
                : pillButton("Complete Diary", true);
        complete.setOnClickListener(v -> completeDiary());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        params.topMargin = dp(16);
        box.addView(complete, params);
        return box;
    }

    private TextView pillButton(String label, boolean filled) {
        TextView button = text(label, 16, filled ? 0xFFFFFFFF : primary(), filled);
        button.setGravity(Gravity.CENTER);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(24));
        shape.setColor(filled ? ACCENT : sectionBackground() | 0x18000000);
        button.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x33FFFFFF), shape, null));
        return button;
    }

    private android.graphics.drawable.Drawable ripple() {
        TypedValue value = new TypedValue();
        activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, value, true);
        return value.resourceId != 0 ? activity.getDrawable(value.resourceId) : new GradientDrawable();
    }

    // endregion

    // region Actions

    /** Sends a diary UI event without arguments, such as "ChevronNext". */
    private void sendEvent(String name) {
        try {
            Object vm = viewModel();
            if (vm == null) return;
            for (Method method : vm.getClass().getDeclaredMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length != 1 || !params[0].isInterface() || method.getReturnType() != void.class) continue;
                for (Class<?> event : params[0].getDeclaredClasses()) {
                    for (Field field : event.getDeclaredFields()) {
                        if (!Modifier.isStatic(field.getModifiers()) || field.getType() != event) continue;
                        field.setAccessible(true);
                        Object instance = field.get(null);
                        if (instance != null && name.equals(instance.toString())) {
                            method.setAccessible(true);
                            method.invoke(vm, instance);
                            return;
                        }
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary sendEvent failure: " + name, ex);
        }
    }

    private void logFood(String meal) {
        try {
            Object vm = viewModel();
            String name = logFoodMethodName();
            if (vm == null || meal == null || name.isEmpty()) return;
            Method method = vm.getClass().getDeclaredMethod(name, String.class);
            method.setAccessible(true);
            method.invoke(vm, meal);
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary logFood failure", ex);
        }
    }

    // region Entry menu

    private android.app.AlertDialog.Builder dialog(String title) {
        return new android.app.AlertDialog.Builder(activity).setTitle(title);
    }

    private void showEntryMenu(long entryId) {
        dialog("Diary").setItems(new CharSequence[]{"Move to…", "Delete Entry"}, (d, which) -> {
            if (which == 0) showMoveMenu(entryId);
            else deleteEntry(entryId);
        }).show();
    }

    private void showMoveMenu(long entryId) {
        List<String> canonical = new ArrayList<>(meals.keySet());
        CharSequence[] names = new CharSequence[canonical.size()];
        for (int i = 0; i < names.length; i++) names[i] = meals.get(canonical.get(i));
        dialog("Move to…").setItems(names, (d, which) -> moveEntry(entryId, canonical.get(which))).show();
    }

    /** Long press, then confirm delete, as the new diary does. */
    private void deleteEntry(long entryId) {
        if (sendEventInstance(newEvent("FoodRowLongPressed", entryId, null))) {
            sendEvent("DeleteEntryConfirmed");
        }
    }

    /** Select the entry in edit mode and move the selection, as the new diary does. */
    private void moveEntry(long entryId, String meal) {
        if (meal == null || meal.equals(entryMeals.get(entryId))) return;
        boolean editing = isEditing();
        if (!editing) sendEvent("EnterEditMode");
        sendEventInstance(newEvent("ToggleRowSelection", entryId, null));
        sendEventInstance(newEvent("MoveToMeal", entryId, meal));
        if (editing) return;
        long start = System.currentTimeMillis();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                // Stop if the screen closed, so this does not hold on to it.
                if (activity.isFinishing() || activity.isDestroyed()) return;
                boolean moved = meal.equals(entryMeals.get(entryId));
                if (!moved && System.currentTimeMillis() - start < 5000) {
                    handler.postDelayed(this, 200);
                    return;
                }
                if (isEditing()) sendEvent("ExitEditMode");
            }
        }, 300);
    }

    private boolean isEditing() {
        try {
            Object state = state();
            return state != null && state.toString().contains(", isEditing=true");
        } catch (Exception ex) {
            return false;
        }
    }

    /** Creates a diary event with an entry id and an optional text argument. */
    private Object newEvent(String name, long entryId, String text) {
        try {
            String className = null;
            for (String pair : eventClassNames().split(";")) {
                if (pair.startsWith(name + "=")) className = pair.substring(name.length() + 1);
            }
            Object vm = viewModel();
            if (className == null || vm == null) return null;
            Class<?> type = Class.forName(className, true, vm.getClass().getClassLoader());
            Object event = null;
            for (java.lang.reflect.Constructor<?> constructor : type.getDeclaredConstructors()) {
                Class<?>[] params = constructor.getParameterTypes();
                constructor.setAccessible(true);
                if (params.length == 1 && params[0] == long.class) {
                    event = constructor.newInstance(entryId);
                    break;
                }
                if (params.length == 0) event = constructor.newInstance();
            }
            if (event == null) {
                // R8 can remove trivial constructors: allocate without one.
                Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
                theUnsafe.setAccessible(true);
                event = unsafeClass.getMethod("allocateInstance", Class.class)
                        .invoke(theUnsafe.get(null), type);
            }
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (field.getType() == long.class) field.setLong(event, entryId);
                else if (field.getType() == String.class) field.set(event, text);
            }
            return event;
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary newEvent failure: " + name, ex);
            return null;
        }
    }

    private boolean sendEventInstance(Object event) {
        if (event == null) return false;
        try {
            Object vm = viewModel();
            if (vm == null) return false;
            for (Method method : vm.getClass().getDeclaredMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length != 1 || !params[0].isInterface() || method.getReturnType() != void.class) continue;
                if (!params[0].isInstance(event)) continue;
                method.setAccessible(true);
                method.invoke(vm, event);
                return true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary sendEventInstance failure", ex);
        }
        return false;
    }

    /**
     * Deletes an exercise entry with the diary service (a navigator of the screen holds it):
     * service.get(localId) and service.delete(entry), with the names found during patching.
     * The entry is then deleted on the server by the next sync. If the service or its methods
     * are not found, nothing is deleted and a message says so.
     */
    private void deleteExercise(long entryId) {
        if (!tryDeleteExercise(entryId)) {
            Toast.makeText(activity, "Could not delete exercise", Toast.LENGTH_SHORT).show();
        }
    }

    /** @return If the exercise was deleted. */
    private boolean tryDeleteExercise(long entryId) {
        try {
            String[] names = exerciseServiceNames().split(",");
            if (names.length != 3) {
                Logger.printDebug(() -> "ClassicDiary deleteExercise: service names missing");
                return false;
            }
            ClassLoader loader = activity.getClassLoader();
            Class<?> serviceClass = Class.forName(names[0], true, loader);
            Class<?> entryType = Class.forName("com.myfitnesspal.shared.model.v2.MfpExerciseEntry", true, loader);
            Method get = serviceClass.getMethod(names[1], long.class);
            Method delete = serviceClass.getMethod(names[2], entryType);

            for (Field field : activity.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object navigator = field.get(activity);
                if (navigator == null) continue;
                try {
                    Method getValue = navigator.getClass().getMethod("getValue");
                    getValue.setAccessible(true);
                    navigator = getValue.invoke(navigator);
                } catch (Exception ignored) {
                }
                if (navigator == null) continue;
                for (Field serviceField : navigator.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(serviceField.getModifiers())) continue;
                    serviceField.setAccessible(true);
                    Object service = Reflection.unwrapLazy(serviceField.get(navigator));
                    if (!serviceClass.isInstance(service)) continue;
                    Object entry = get.invoke(service, entryId);
                    if (entry == null) {
                        Logger.printDebug(() -> "ClassicDiary deleteExercise: entry " + entryId + " not found");
                        return false;
                    }
                    delete.invoke(service, entry);
                    sendEvent("Resumed");
                    return true;
                }
            }
            Logger.printDebug(() -> "ClassicDiary deleteExercise: diary service not found");
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary deleteExercise failure", ex);
        }
        return false;
    }

    // endregion

    // region Other screens

    /** Midnight of the shown day, in the device time zone. */
    private java.util.Date shownDate() {
        try {
            return java.util.Date.from(LocalDate.parse(currentDate)
                    .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        } catch (Exception ex) {
            return new java.util.Date();
        }
    }

    /**
     * Searches objects reachable from the diary view model through fields
     * (and dependency injection Lazy values) for one that passes the test.
     */
    private Object findReachable(java.util.function.Predicate<Object> test) {
        try {
            Object vm = viewModel();
            if (vm == null) return null;
            List<Object> level = new ArrayList<>();
            level.add(vm);
            java.util.Set<Object> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            for (int depth = 0; depth < 3; depth++) {
                List<Object> next = new ArrayList<>();
                for (Object object : level) {
                    for (Class<?> type = object.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                        if (type.getName().startsWith("java.") || type.getName().startsWith("kotlin.")) break;
                        for (Field field : type.getDeclaredFields()) {
                            if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                            field.setAccessible(true);
                            Object value = Reflection.unwrapLazy(field.get(object));
                            if (value == null || !seen.add(value)) continue;
                            if (test.test(value)) return value;
                            next.add(value);
                        }
                    }
                }
                level = next;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary findReachable failure", ex);
        }
        return null;
    }
    /**
     * Sets the app wide active diary date that older screens (water, exercise, notes) use.
     * The session interface has a setter taking a Date and getters returning one.
     */
    private void setActiveDate() {
        Object session = findReachable(value -> sessionDateSetter(value) != null);
        Method setter = sessionDateSetter(session);
        if (setter == null) return;
        try {
            setter.invoke(session, shownDate());
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary setActiveDate failure", ex);
        }
    }

    private static Method sessionDateSetter(Object value) {
        if (value == null) return null;
        for (Class<?> type : value.getClass().getInterfaces()) {
            Method setter = null;
            int getters = 0;
            for (Method method : type.getDeclaredMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 1 && params[0] == java.util.Date.class && method.getReturnType() == void.class) {
                    setter = method;
                } else if (params.length == 0 && method.getReturnType() == java.util.Date.class) {
                    getters++;
                }
            }
            if (setter != null && getters >= 2) return setter;
        }
        return null;
    }

    private void startScreen(String className, android.content.Intent extras) {
        try {
            android.content.Intent intent = extras == null ? new android.content.Intent() : extras;
            intent.setClassName(activity, className);
            activity.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary startScreen failure: " + className, ex);
        }
    }

    private void openWater() {
        setActiveDate();
        startScreen("com.myfitnesspal.waterlogging.ui.WaterLoggingActivity", null);
    }

    private void addExercise() {
        dialog("Add Exercise").setItems(new CharSequence[]{"Cardiovascular", "Strength Training"}, (d, which) -> {
            setActiveDate();
            startScreen("com.myfitnesspal.feature.exercise.ui.activity.ExerciseSearchActivity",
                    new android.content.Intent().putExtra("exerciseType", which)
                            // Return here after saving, instead of opening the diary.
                            .putExtra("go_to_diary", false));
        }).show();
    }

    private void showNotesMenu() {
        dialog("Notes").setItems(new CharSequence[]{"Food Notes", "Exercise Notes"}, (d, which) -> {
            setActiveDate();
            startScreen("com.myfitnesspal.features.notes.details.NotesActivity",
                    new android.content.Intent().putExtra("type", which));
        }).show();
    }

    private void openNutrition() {
        startScreen("com.myfitnesspal.feature.nutrition.uiV2.host.NutritionActivity",
                new android.content.Intent().putExtra("extra_active_date", shownDate()));
    }

    // endregion

    // region Complete diary

    /** Shows the app's own "Diary complete!" sheet, as Today's Complete diary button does. */
    private void completeDiary() {
        // The sheet marks the day complete: reload the diary when it closes, for the grey button.
        if (!CompleteDiarySheet.show(activity, () -> sendEvent("Resumed"))) {
            Toast.makeText(activity, "Could not open Complete diary", Toast.LENGTH_SHORT).show();
        }
    }

    // endregion

    private void openEntry(long entryId) {
        invokeNavigator(entryId, false);
    }

    private void openExercise(long entryId) {
        invokeNavigator(entryId, true);
    }

    /**
     * Opens a food or exercise entry with the diary's navigator. Both take (entryId, context).
     * The food entry method is also declared alone in a smaller interface; the exercise
     * entry method is the other one.
     */
    private void invokeNavigator(long entryId, boolean exercise) {
        try {
            for (Field field : activity.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object navigator = field.get(activity);
                if (navigator == null) continue;
                Object resolved = navigator;
                try {
                    // Lazy values. The Lazy implementation class is not public.
                    Method getValue = navigator.getClass().getMethod("getValue");
                    getValue.setAccessible(true);
                    resolved = getValue.invoke(navigator);
                } catch (Exception ignored) {
                }
                if (resolved == null) continue;

                Map<String, Method> methods = new java.util.LinkedHashMap<>();
                String food = null;
                for (Class<?> type : resolved.getClass().getInterfaces()) {
                    List<Method> found = new ArrayList<>();
                    for (Method method : type.getMethods()) {
                        Class<?>[] params = method.getParameterTypes();
                        if (params.length == 2 && params[0] == long.class && params[1] == Context.class) {
                            found.add(method);
                            methods.put(method.getName(), method);
                        }
                    }
                    if (found.size() == 1) food = found.get(0).getName();
                }
                if (methods.isEmpty()) continue;
                if (food == null) food = methods.keySet().iterator().next();
                for (Method method : methods.values()) {
                    if (method.getName().equals(food) != exercise) {
                        method.invoke(resolved, entryId, activity);
                        return;
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDiary invokeNavigator failure", ex);
        }
    }

    // endregion
}
