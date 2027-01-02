package app.itu.ext;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.provider.CalendarContract;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CalendarDialogHelper {
    private static final String PREFS_NAME = "itu_cal_presets";
    private static final String ITEM_NAME = "NAME";
    private static final String ITEM_HW = "HW";
    private static final String ITEM_CODE = "CODE";
    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr");
    private static final Pattern PAT_WORD = Pattern.compile("[\\p{L}][\\p{L}-]{1,}");
    private static final Pattern PAT_MULTI_SPACE = Pattern.compile("\\s{2,}");
    private static final Pattern PAT_LEAD_PUNCT = Pattern.compile("^\\s*[-,–:_/]+\\s*");
    private static final Pattern PAT_TRAIL_PUNCT = Pattern.compile("\\s*[-,–:_/]+\\s*$");
    private static final Pattern PAT_TIME = Pattern.compile("(\\d{1,2}):(\\d{2})(?:\\s*(AM|PM|ÖÖ|ÖS))?", Pattern.CASE_INSENSITIVE);
    private static final Pattern PAT_DMY = Pattern.compile("(\\d{1,2})\\s+([\\p{L}]+)\\s+(\\d{4})");
    private static final Pattern PAT_MDY = Pattern.compile("([\\p{L}]+)\\s+(\\d{1,2}),?\\s+(\\d{4})");
    private static final Pattern PAT_NUM_DATE = Pattern.compile("(\\d{1,2})[./](\\d{1,2})[./](\\d{4})");

    // Built-in word pool matched against assignment titles (longest phrases first)
    private static final String[] COMMON_WORD_POOL = new String[]{
            "Problem Set", "Take-Home", "Take Home",
            "Laboratory", "Laboratuvar", "Presentation", "Assignment", "Assigment",
            "Worksheet", "Exercises", "Exercise", "Homework", "Reading",
            "Midterm", "Project", "Report", "Sunum", "Rapor", "Proje",
            "Çalışma", "Uygulama", "Final", "Paper", "Essay",
            "PSet", "Quiz", "Vize", "Ödev", "Odev", "Task", "Lab", "HW"
    };

    private static final Set<String> STOP_WORDS = new LinkedHashSet<String>(Arrays.asList(
            "the", "and", "for", "with", "from", "part", "ve", "ile", "bir", "için", "icin", "of", "in", "on", "to"
    ));

    // Fallback palette when the target calendar has no rows in CalendarContract.Colors
    private static final int[] FALLBACK_PALETTE = new int[]{
            0xFF54B6E5, // Sky Blue
            0xFFF05248, // Coral Red
            0xFFEB6598, // Pink
            0xFFF57C00, // Orange
            0xFFFBC02D, // Amber Yellow
            0xFF1DB978, // Emerald
            0xFF68B92E, // Lime
            0xFF2BC4C4, // Teal
            0xFF5D9CEC, // Cornflower Blue
            0xFF2962FF, // Royal Blue
            0xFF9C6ADE  // Purple
    };

    private static final class ColorOption {
        final int argb;       // 0 = calendar default
        final String key;     // CalendarContract.Colors.COLOR_KEY if available, else null

        ColorOption(int argb, String key) {
            this.argb = argb;
            this.key = key;
        }
    }

    private CalendarDialogHelper() {}

    private static Activity resolveActivity(Object module) {
        Class<?> c = module.getClass();
        while (c != null) {
            try {
                Method m = c.getDeclaredMethod("getCurrentActivity");
                m.setAccessible(true);
                Object act = m.invoke(module);
                if (act instanceof Activity) return (Activity) act;
            } catch (Throwable ignored) {
            }
            c = c.getSuperclass();
        }
        return null;
    }

    public static boolean interceptSaveEvent(
            final Object module,
            final String title,
            final Object details,
            final Object options,
            final Object promise) {
        if (module == null || promise == null) return false;
        try {
            final Activity activity = resolveActivity(module);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                android.util.Log.w("ITU_CAL", "interceptSaveEvent: activity is null/finishing");
                return false;
            }
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    showCalendarDialog(activity, module, title, details, options, promise);
                }
            });
            return true;
        } catch (Throwable t) {
            android.util.Log.w("ITU_CAL", "interceptSaveEvent error", t);
            return false;
        }
    }

    private static SharedPreferences presetPrefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static int dp(Context ctx, float v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
    }

    private static String courseKey(String dersKodu) {
        if (dersKodu == null || dersKodu.trim().isEmpty()) return "_default";
        return dersKodu.trim().toUpperCase().replaceAll("[^A-Z0-9]", "_");
    }

    private static String extractCalendarId(Object details) {
        if (details == null) return null;
        try {
            Method hasKey = details.getClass().getMethod("hasKey", String.class);
            Boolean has = (Boolean) hasKey.invoke(details, "calendarId");
            if (has != null && has.booleanValue()) {
                Method getString = details.getClass().getMethod("getString", String.class);
                return (String) getString.invoke(details, "calendarId");
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static List<ColorOption> loadCalendarColors(Context ctx, String calendarIdStr) {
        List<ColorOption> out = new ArrayList<ColorOption>();
        out.add(new ColorOption(0, null)); // Always first: calendar default

        String[] accInfo = new String[2];
        List<ColorOption> dynamic = queryCalendarProviderColors(ctx, calendarIdStr, accInfo);
        if (dynamic.size() >= 8) {
            out.addAll(dynamic);
            return out;
        }

        // Samsung / local calendars often register only 5 legacy rows in CalendarContract.Colors
        // even though they accept arbitrary EVENT_COLOR values (12+ presets in Samsung Calendar).
        String accType = accInfo[1] != null ? accInfo[1].toLowerCase(Locale.US) : "";
        boolean isLocalOrSamsung = dynamic.isEmpty()
                || accType.contains("local")
                || accType.contains("samsung")
                || accType.contains("sec")
                || accType.contains("osp")
                || accType.contains("phone")
                || accType.contains("device");

        if (isLocalOrSamsung) {
            for (int c : FALLBACK_PALETTE) {
                out.add(new ColorOption(c, null));
            }
        } else {
            out.addAll(dynamic);
            for (int c : FALLBACK_PALETTE) {
                if (out.size() >= 12) break;
                if (!hasSimilarColor(out, c)) {
                    out.add(new ColorOption(c, null));
                }
            }
        }
        return out;
    }

    private static boolean hasSimilarColor(List<ColorOption> list, int argb) {
        int r = Color.red(argb);
        int g = Color.green(argb);
        int b = Color.blue(argb);
        for (int i = 1; i < list.size(); i++) {
            int col = list.get(i).argb;
            int dr = Color.red(col) - r;
            int dg = Color.green(col) - g;
            int db = Color.blue(col) - b;
            if (dr * dr + dg * dg + db * db < 3500) return true;
        }
        return false;
    }

    private static List<ColorOption> queryCalendarProviderColors(
            Context ctx, String calendarIdStr, String[] outAccInfo) {
        List<ColorOption> out = new ArrayList<ColorOption>();
        if (ctx == null || calendarIdStr == null) return out;
        long calId;
        try {
            calId = Long.parseLong(calendarIdStr.trim());
        } catch (Throwable t) {
            return out;
        }
        ContentResolver cr = ctx.getContentResolver();
        String accName = null;
        String accType = null;
        Cursor calCur = null;
        try {
            calCur = cr.query(
                    ContentUris.withAppendedId(CalendarContract.Calendars.CONTENT_URI, calId),
                    new String[]{
                            CalendarContract.Calendars.ACCOUNT_NAME,
                            CalendarContract.Calendars.ACCOUNT_TYPE
                    },
                    null, null, null);
            if (calCur != null && calCur.moveToFirst()) {
                accName = calCur.getString(0);
                accType = calCur.getString(1);
            }
        } catch (Throwable ignored) {
        } finally {
            if (calCur != null) calCur.close();
        }
        if (outAccInfo != null && outAccInfo.length >= 2) {
            outAccInfo[0] = accName;
            outAccInfo[1] = accType;
        }
        if (accName == null || accType == null) return out;

        Cursor c = null;
        try {
            c = cr.query(
                    CalendarContract.Colors.CONTENT_URI,
                    new String[]{CalendarContract.Colors.COLOR_KEY, CalendarContract.Colors.COLOR},
                    CalendarContract.Colors.ACCOUNT_NAME + "=? AND "
                            + CalendarContract.Colors.ACCOUNT_TYPE + "=? AND "
                            + CalendarContract.Colors.COLOR_TYPE + "=?",
                    new String[]{accName, accType, String.valueOf(CalendarContract.Colors.TYPE_EVENT)},
                    null);
            if (c != null) {
                Set<Integer> seen = new LinkedHashSet<Integer>();
                while (c.moveToNext()) {
                    String key = c.getString(0);
                    int col = c.getInt(1) | 0xFF000000;
                    if (seen.add(col)) {
                        out.add(new ColorOption(col, key));
                    }
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) c.close();
        }
        return out;
    }

    private static int findInitialColorIndex(List<ColorOption> palette, int savedColor, String savedKey) {
        if (savedColor == 0 && (savedKey == null || savedKey.isEmpty())) return 0;
        if (savedKey != null && !savedKey.isEmpty()) {
            for (int i = 1; i < palette.size(); i++) {
                if (savedKey.equals(palette.get(i).key)) return i;
            }
        }
        if (savedColor != 0) {
            for (int i = 1; i < palette.size(); i++) {
                if (palette.get(i).argb == savedColor) return i;
            }
            // Closest RGB match if calendar palette changed
            int tr = Color.red(savedColor);
            int tg = Color.green(savedColor);
            int tb = Color.blue(savedColor);
            long bestDist = Long.MAX_VALUE;
            int bestIdx = 0;
            for (int i = 1; i < palette.size(); i++) {
                int col = palette.get(i).argb;
                int dr = Color.red(col) - tr;
                int dg = Color.green(col) - tg;
                int db = Color.blue(col) - tb;
                long dist = (long) dr * dr + (long) dg * dg + (long) db * db;
                if (dist < bestDist) {
                    bestDist = dist;
                    bestIdx = i;
                }
            }
            return bestIdx;
        }
        return 0;
    }

    private static String detectCourseNameFromScreen(Activity activity, String dersKodu) {
        if (activity == null || dersKodu == null || dersKodu.trim().isEmpty()) return "";
        try {
            View root = activity.findViewById(android.R.id.content);
            if (!(root instanceof ViewGroup)) return "";
            String target = dersKodu.trim();
            String[] found = new String[]{null};
            findCourseNameInTree((ViewGroup) root, target, found);
            return found[0] != null ? found[0].trim() : "";
        } catch (Throwable t) {
            return "";
        }
    }

    private static void findCourseNameInTree(ViewGroup vg, String dersKodu, String[] out) {
        if (out[0] != null || vg == null || vg.getVisibility() != View.VISIBLE) return;
        int n = vg.getChildCount();
        for (int i = 0; i < n; i++) {
            if (out[0] != null) return;
            View ch = vg.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE) continue;
            if (ch instanceof TextView) {
                CharSequence cs = ((TextView) ch).getText();
                if (cs != null) {
                    String txt = cs.toString().trim();
                    if (txt.startsWith(dersKodu)) {
                        String rest = txt.substring(dersKodu.length()).trim();
                        if (rest.startsWith("-")) {
                            String afterDash = rest.substring(1).trim();
                            if (!afterDash.isEmpty()) {
                                out[0] = afterDash;
                                return;
                            }
                            for (int j = i + 1; j < n; j++) {
                                TextView nextTv = firstVisibleTextView(vg.getChildAt(j));
                                if (nextTv != null && nextTv.getText() != null) {
                                    String cand = nextTv.getText().toString().trim();
                                    if (!cand.isEmpty() && !cand.equals("-")) {
                                        out[0] = cand;
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (ch instanceof ViewGroup) {
                findCourseNameInTree((ViewGroup) ch, dersKodu, out);
            }
        }
    }

    private static TextView firstVisibleTextView(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof TextView) return (TextView) v;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView tv = firstVisibleTextView(vg.getChildAt(i));
                if (tv != null) return tv;
            }
        }
        return null;
    }

    private static List<String> parseOrder(String raw) {
        List<String> out = new ArrayList<String>();
        if (raw != null && !raw.isEmpty()) {
            for (String p : raw.split(",")) {
                String t = p.trim();
                if ((ITEM_NAME.equals(t) || ITEM_HW.equals(t) || ITEM_CODE.equals(t)) && !out.contains(t)) {
                    out.add(t);
                }
            }
        }
        if (!out.contains(ITEM_HW)) out.add(ITEM_HW);
        if (!out.contains(ITEM_CODE)) out.add(ITEM_CODE);
        if (!out.contains(ITEM_NAME)) out.add(ITEM_NAME);
        return out;
    }

    private static String joinOrder(List<String> order) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < order.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(order.get(i));
        }
        return sb.toString();
    }

    private static void resolvePromise(Object promise, Object value) {
        try {
            Method m = promise.getClass().getMethod("resolve", Object.class);
            m.invoke(promise, value);
        } catch (Throwable ignored) {
        }
    }

    private static void rejectPromise(Object promise, String code, String msg) {
        try {
            Method m = promise.getClass().getMethod("reject", String.class, String.class);
            m.invoke(promise, code, msg);
        } catch (Throwable ignored) {
        }
    }

    private static Drawable makeInputBg(Context ctx, boolean dark) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(dark ? "#1E2026" : "#FFFFFF"));
        gd.setCornerRadius(dp(ctx, 6));
        gd.setStroke(dp(ctx, 1), Color.parseColor(dark ? "#4B5563" : "#CBD5E1"));
        return gd;
    }

    private static String normalizeTag(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase(TR_LOCALE);
    }

    private static List<String> loadDelimitedList(SharedPreferences sp, String key, String sep) {
        List<String> out = new ArrayList<String>();
        String raw = sp.getString(key, "");
        if (raw == null || raw.isEmpty()) return out;
        for (String part : raw.split(Pattern.quote(sep))) {
            String t = part.trim();
            if (!t.isEmpty() && !out.contains(t)) {
                out.add(t);
            }
        }
        return out;
    }

    private static String joinDelimited(List<String> items, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(sep);
            sb.append(items.get(i));
        }
        return sb.toString();
    }

    private static void saveCourseHistory(SharedPreferences sp, String courseKey, String title) {
        if (title == null) return;
        String t = title.trim();
        if (t.isEmpty()) return;
        List<String> hist = loadDelimitedList(sp, courseKey + "_hist", "\n");
        hist.remove(t);
        hist.add(0, t);
        while (hist.size() > 6) {
            hist.remove(hist.size() - 1);
        }
        sp.edit().putString(courseKey + "_hist", joinDelimited(hist, "\n")).apply();
    }

    private static List<String> collectTagCandidates(
            String odevBaslik,
            List<String> historyTitles,
            List<String> customTags,
            List<String> excludedTags) {
        // Key = lowercase normalized, Value = display label
        Map<String, String> found = new LinkedHashMap<String, String>();
        String safeTitle = odevBaslik != null ? odevBaslik.trim() : "";

        // 1. Custom tags that user explicitly added for this course (always show if matching OR excluded)
        for (String ct : customTags) {
            String norm = normalizeTag(ct);
            if (!norm.isEmpty() && !found.containsKey(norm)) {
                if (containsTag(safeTitle, ct) || containsNormalized(excludedTags, norm)) {
                    found.put(norm, ct.trim());
                }
            }
        }

        // 2. Common words from built-in pool that appear in the current assignment title
        for (String word : COMMON_WORD_POOL) {
            String matched = findMatchedSubstring(safeTitle, word);
            if (matched != null) {
                String norm = normalizeTag(word);
                if (!found.containsKey(norm)) {
                    found.put(norm, matched);
                }
            }
        }

        // 3. Words shared with previously added assignment titles for this course
        if (!safeTitle.isEmpty() && historyTitles != null && !historyTitles.isEmpty()) {
            Set<String> prevTokens = new LinkedHashSet<String>();
            for (String prev : historyTitles) {
                if (prev == null || prev.trim().equalsIgnoreCase(safeTitle)) continue;
                Matcher pm = PAT_WORD.matcher(prev);
                while (pm.find()) {
                    String tok = pm.group();
                    String nt = normalizeTag(tok);
                    if (nt.length() >= 2 && !STOP_WORDS.contains(nt)) {
                        prevTokens.add(nt);
                    }
                }
            }
            if (!prevTokens.isEmpty()) {
                Matcher cm = PAT_WORD.matcher(safeTitle);
                while (cm.find()) {
                    String tok = cm.group();
                    String nt = normalizeTag(tok);
                    if (prevTokens.contains(nt) && !found.containsKey(nt)) {
                        found.put(nt, tok);
                    }
                }
            }
        }

        return new ArrayList<String>(found.values());
    }

    private static boolean containsNormalized(List<String> list, String norm) {
        for (String s : list) {
            if (normalizeTag(s).equals(norm)) return true;
        }
        return false;
    }

    private static boolean containsTag(String text, String tag) {
        return findMatchedSubstring(text, tag) != null;
    }

    private static String findMatchedSubstring(String text, String tag) {
        if (text == null || text.isEmpty() || tag == null || tag.trim().isEmpty()) return null;
        try {
            Pattern p = Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(tag.trim()) + "(?![\\p{L}\\p{N}])",
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            Matcher m = p.matcher(text);
            if (m.find()) return m.group();
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String stripExcludedWords(String original, List<String> excludedTags) {
        if (original == null || original.trim().isEmpty() || excludedTags == null || excludedTags.isEmpty()) {
            return original != null ? original.trim() : "";
        }
        List<String> sorted = new ArrayList<String>(excludedTags);
        Collections.sort(sorted, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(b.length(), a.length());
            }
        });
        String out = original;
        for (String tag : sorted) {
            if (tag == null || tag.trim().isEmpty()) continue;
            try {
                Pattern p = Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(tag.trim()) + "(?![\\p{L}\\p{N}])",
                        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                out = p.matcher(out).replaceAll(" ");
            } catch (Throwable ignored) {
            }
        }
        out = PAT_MULTI_SPACE.matcher(out).replaceAll(" ");
        out = PAT_LEAD_PUNCT.matcher(out).replaceFirst("");
        out = PAT_TRAIL_PUNCT.matcher(out).replaceFirst("");
        out = out.trim();
        return out.isEmpty() ? original.trim() : out;
    }

    private static final class TagFlowLayout extends ViewGroup {
        private final int hGap;
        private final int vGap;

        TagFlowLayout(Context context, int hGapPx, int vGapPx) {
            super(context);
            this.hGap = hGapPx;
            this.vGap = vGapPx;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int maxWidth = MeasureSpec.getSize(widthMeasureSpec);
            int widthMode = MeasureSpec.getMode(widthMeasureSpec);
            int availW = (widthMode == MeasureSpec.UNSPECIFIED || maxWidth <= 0) ? Integer.MAX_VALUE : maxWidth;

            int x = getPaddingLeft();
            int y = getPaddingTop();
            int rowH = 0;
            int maxUsedW = 0;
            int childCount = getChildCount();

            for (int i = 0; i < childCount; i++) {
                View ch = getChildAt(i);
                if (ch.getVisibility() == View.GONE) continue;
                measureChild(ch,
                        MeasureSpec.makeMeasureSpec(availW, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int cw = ch.getMeasuredWidth();
                int chH = ch.getMeasuredHeight();
                if (x > getPaddingLeft() && x + cw + getPaddingRight() > availW) {
                    x = getPaddingLeft();
                    y += rowH + vGap;
                    rowH = 0;
                }
                x += cw + hGap;
                if (chH > rowH) rowH = chH;
                if (x > maxUsedW) maxUsedW = x;
            }
            int totalH = y + rowH + getPaddingBottom();
            int totalW = (widthMode == MeasureSpec.EXACTLY) ? maxWidth : Math.min(maxWidth, maxUsedW + getPaddingRight());
            setMeasuredDimension(totalW, totalH);
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int availW = r - l;
            int x = getPaddingLeft();
            int y = getPaddingTop();
            int rowH = 0;
            int childCount = getChildCount();

            for (int i = 0; i < childCount; i++) {
                View ch = getChildAt(i);
                if (ch.getVisibility() == View.GONE) continue;
                int cw = ch.getMeasuredWidth();
                int chH = ch.getMeasuredHeight();
                if (x > getPaddingLeft() && x + cw + getPaddingRight() > availW) {
                    x = getPaddingLeft();
                    y += rowH + vGap;
                    rowH = 0;
                }
                ch.layout(x, y, x + cw, y + chH);
                x += cw + hGap;
                if (chH > rowH) rowH = chH;
            }
        }
    }

    private static Drawable makeChipBg(Context ctx, boolean dark, boolean excluded) {
        GradientDrawable gd = new GradientDrawable();
        if (dark) {
            gd.setColor(Color.parseColor(excluded ? "#20232A" : "#343946"));
            gd.setStroke(dp(ctx, 1), Color.parseColor(excluded ? "#343842" : "#4B5563"));
        } else {
            gd.setColor(Color.parseColor(excluded ? "#F3F4F6" : "#E5E7EB"));
            gd.setStroke(dp(ctx, 1), Color.parseColor(excluded ? "#E5E7EB" : "#CBD5E1"));
        }
        gd.setCornerRadius(dp(ctx, 5));
        return gd;
    }

    private static void styleChipText(TextView tv, boolean dark, boolean excluded) {
        int color = dark
                ? Color.parseColor(excluded ? "#6B7280" : "#E5E7EB")
                : Color.parseColor(excluded ? "#9CA3AF" : "#1F2937");
        tv.setTextColor(color);
        int flags = tv.getPaintFlags();
        if (excluded) {
            tv.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            tv.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }
        tv.setBackground(makeChipBg(tv.getContext(), dark, excluded));
    }

    private static void populateTagChips(
            final Activity activity,
            final Context dlgCtx,
            final TagFlowLayout flow,
            final List<String> candidates,
            final List<String> customTags,
            final List<String> excludedTags,
            final boolean isEn,
            final boolean dark,
            final Runnable onChanged) {
        flow.removeAllViews();

        for (final String label : candidates) {
            final String norm = normalizeTag(label);
            final TextView chip = new TextView(dlgCtx);
            chip.setText(label);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(chip.getTypeface(), Typeface.BOLD);
            chip.setPadding(dp(activity, 9), dp(activity, 4), dp(activity, 9), dp(activity, 4));
            chip.setClickable(true);
            styleChipText(chip, dark, containsNormalized(excludedTags, norm));

            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean nowExcluded;
                    if (containsNormalized(excludedTags, norm)) {
                        for (int i = excludedTags.size() - 1; i >= 0; i--) {
                            if (normalizeTag(excludedTags.get(i)).equals(norm)) {
                                excludedTags.remove(i);
                            }
                        }
                        nowExcluded = false;
                    } else {
                        excludedTags.add(norm);
                        nowExcluded = true;
                    }
                    styleChipText(chip, dark, nowExcluded);
                    onChanged.run();
                }
            });
            flow.addView(chip);
        }

        // Steam-style "+" chip to add a custom word/phrase to exclude for this course
        TextView plusChip = new TextView(dlgCtx);
        plusChip.setText("+");
        plusChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        plusChip.setTypeface(plusChip.getTypeface(), Typeface.BOLD);
        plusChip.setPadding(dp(activity, 10), dp(activity, 3), dp(activity, 10), dp(activity, 3));
        plusChip.setClickable(true);
        styleChipText(plusChip, dark, false);
        plusChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final EditText etWord = new EditText(dlgCtx);
                etWord.setSingleLine(true);
                etWord.setTextColor(Color.parseColor(dark ? "#F3F4F6" : "#111827"));
                etWord.setHintTextColor(Color.parseColor(dark ? "#9CA3AF" : "#6B7280"));
                etWord.setHint(isEn ? "e.g. Homework" : "ör. Homework");
                etWord.setBackground(makeInputBg(activity, dark));
                etWord.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8));

                LinearLayout wrap = new LinearLayout(dlgCtx);
                wrap.setOrientation(LinearLayout.VERTICAL);
                int p = dp(activity, 18);
                wrap.setPadding(p, dp(activity, 10), p, dp(activity, 4));
                wrap.addView(etWord);

                new AlertDialog.Builder(activity, AutoTopUpHelper.dialogTheme(activity))
                        .setTitle(isEn ? "Exclude word from title" : "Başlıktan çıkarılacak kelime")
                        .setView(wrap)
                        .setNegativeButton(isEn ? "Cancel" : "İptal", null)
                        .setPositiveButton(isEn ? "Add" : "Ekle", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String word = etWord.getText().toString().trim();
                                if (word.isEmpty()) return;
                                String norm = normalizeTag(word);
                                if (!containsNormalized(customTags, norm)) {
                                    customTags.add(word);
                                }
                                if (!containsNormalized(excludedTags, norm)) {
                                    excludedTags.add(norm);
                                }
                                if (!containsNormalized(candidates, norm)) {
                                    candidates.add(word);
                                }
                                populateTagChips(activity, dlgCtx, flow, candidates, customTags, excludedTags, isEn, dark, onChanged);
                                onChanged.run();
                            }
                        })
                        .show();
            }
        });
        flow.addView(plusChip);
    }

    private static void showCalendarDialog(
            final Activity activity,
            final Object module,
            final String rawTitle,
            final Object details,
            final Object options,
            final Object promise) {
        final boolean[] resolved = new boolean[]{false};
        try {
            final boolean isEn = "en".equals(AutoTopUpHelper.getLang());
            final boolean dark = AutoTopUpHelper.isDarkMode(activity);
            final Context dlgCtx = new ContextThemeWrapper(activity, AutoTopUpHelper.dialogTheme(activity));

            // Parse rawTitle: "<hwPrefix> - <dersKodu>, <odevBaslik>"
            String safeTitle = rawTitle != null ? rawTitle.trim() : "";
            String parsedHw = isEn ? "Homework" : "Ödev";
            String parsedCode = "";
            String parsedHwTitle = safeTitle;
            int dashIdx = safeTitle.indexOf(" - ");
            if (dashIdx > 0) {
                int commaIdx = safeTitle.indexOf(", ", dashIdx + 3);
                if (commaIdx > dashIdx + 3) {
                    parsedHw = safeTitle.substring(0, dashIdx).trim();
                    parsedCode = safeTitle.substring(dashIdx + 3, commaIdx).trim();
                    parsedHwTitle = safeTitle.substring(commaIdx + 2).trim();
                } else {
                    parsedHw = safeTitle.substring(0, dashIdx).trim();
                    parsedHwTitle = safeTitle.substring(dashIdx + 3).trim();
                }
            }
            final String hwLabel = parsedHw;
            final String dersKodu = parsedCode;
            final String odevBaslik = parsedHwTitle;
            final String detectedName = detectCourseNameFromScreen(activity, dersKodu);

            // Load calendar colors dynamically from target calendar (fallback to built-in palette)
            final String calIdStr = extractCalendarId(details);
            final List<ColorOption> palette = loadCalendarColors(activity, calIdStr);

            // Load per-course preset
            final SharedPreferences sp = presetPrefs(activity);
            final String key = courseKey(dersKodu);
            final List<String> order = parseOrder(sp.getString(key + "_order", "HW,CODE,NAME"));
            final boolean[] useName = new boolean[]{sp.getBoolean(key + "_use_name", false)};
            final boolean[] useHw = new boolean[]{sp.getBoolean(key + "_use_hw", true)};
            final boolean[] useCode = new boolean[]{sp.getBoolean(key + "_use_code", true)};
            String savedName = sp.getString(key + "_custom_name", null);
            final String initCourseName = (savedName != null && !savedName.trim().isEmpty())
                    ? savedName
                    : (detectedName.isEmpty() ? dersKodu : detectedName);
            int savedColor = sp.getInt(key + "_color", 0);
            String savedColorKey = sp.getString(key + "_color_key", null);
            final int[] selectedIdx = new int[]{findInitialColorIndex(palette, savedColor, savedColorKey)};
            final List<String> historyTitles = loadDelimitedList(sp, key + "_hist", "\n");
            final List<String> customTags = loadDelimitedList(sp, key + "_custom_tags", "\t");
            final List<String> excludedTags = loadDelimitedList(sp, key + "_excluded", "\t");
            final List<String> tagCandidates = collectTagCandidates(odevBaslik, historyTitles, customTags, excludedTags);

            final int textColor = Color.parseColor(dark ? "#F3F4F6" : "#111827");
            final int subColor = Color.parseColor(dark ? "#9CA3AF" : "#555555");
            final int rowBgColor = Color.parseColor(dark ? "#26282E" : "#F3F4F6");
            final int rowDragBgColor = Color.parseColor(dark ? "#353944" : "#E5E7EB");
            final int rowBorderColor = Color.parseColor(dark ? "#3A3D46" : "#D1D5DB");
            final int handleColor = Color.parseColor(dark ? "#9CA3AF" : "#6B7280");
            final int accentColor = Color.parseColor(dark ? "#60A5FA" : "#1D4ED8");

            ScrollView scroll = new ScrollView(dlgCtx);
            LinearLayout root = new LinearLayout(dlgCtx);
            root.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(activity, 16);
            root.setPadding(pad, dp(activity, 10), pad, dp(activity, 8));
            scroll.addView(root);

            TextView hintOrder = new TextView(dlgCtx);
            hintOrder.setText(isEn
                    ? "Drag ↕ on the left to reorder title parts"
                    : "Sırayı değiştirmek için soldaki ↕ simgesinden sürükleyin");
            hintOrder.setTextColor(subColor);
            hintOrder.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            root.addView(hintOrder);

            final LinearLayout rowsContainer = new LinearLayout(dlgCtx);
            rowsContainer.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams rcLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rcLp.topMargin = dp(activity, 6);
            root.addView(rowsContainer, rcLp);

            // Preview box
            TextView lblPrev = new TextView(dlgCtx);
            lblPrev.setText(isEn ? "Calendar title (editable)" : "Takvim başlığı (düzenlenebilir)");
            lblPrev.setTextColor(subColor);
            lblPrev.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            LinearLayout.LayoutParams lpPrevLbl = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpPrevLbl.topMargin = dp(activity, 12);
            lpPrevLbl.bottomMargin = dp(activity, 4);
            root.addView(lblPrev, lpPrevLbl);

            final EditText etPreview = new EditText(dlgCtx);
            etPreview.setTextColor(textColor);
            etPreview.setHintTextColor(subColor);
            etPreview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            etPreview.setSingleLine(false);
            etPreview.setMaxLines(3);
            etPreview.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            etPreview.setBackground(makeInputBg(activity, dark));
            etPreview.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8));
            root.addView(etPreview);

            // Steam-style clickable filter tag chips directly below the preview box
            TextView lblTags = new TextView(dlgCtx);
            lblTags.setText(isEn
                    ? "Tap words to remove from title:"
                    : "Başlıktan çıkarmak için dokun:");
            lblTags.setTextColor(subColor);
            lblTags.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            LinearLayout.LayoutParams lpTagsLbl = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpTagsLbl.topMargin = dp(activity, 8);
            lpTagsLbl.bottomMargin = dp(activity, 4);
            root.addView(lblTags, lpTagsLbl);

            final TagFlowLayout tagFlow = new TagFlowLayout(dlgCtx, dp(activity, 6), dp(activity, 6));
            root.addView(tagFlow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Course name EditText (lives inside NAME row)
            final EditText etCourseName = new EditText(dlgCtx);
            etCourseName.setTextColor(textColor);
            etCourseName.setHintTextColor(subColor);
            etCourseName.setHint(isEn ? "Course name" : "Ders adı");
            etCourseName.setText(initCourseName);
            etCourseName.setSingleLine(true);
            etCourseName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            etCourseName.setInputType(InputType.TYPE_CLASS_TEXT);
            etCourseName.setBackground(makeInputBg(activity, dark));
            etCourseName.setPadding(dp(activity, 8), dp(activity, 5), dp(activity, 8), dp(activity, 5));

            final Runnable updatePreview = new Runnable() {
                @Override
                public void run() {
                    List<String> parts = new ArrayList<String>();
                    for (String id : order) {
                        if (ITEM_NAME.equals(id) && useName[0]) {
                            String n = etCourseName.getText().toString().trim();
                            if (!n.isEmpty()) parts.add(n);
                        } else if (ITEM_HW.equals(id) && useHw[0]) {
                            if (!hwLabel.isEmpty()) parts.add(hwLabel);
                        } else if (ITEM_CODE.equals(id) && useCode[0]) {
                            if (!dersKodu.isEmpty()) parts.add(dersKodu);
                        }
                    }
                    String cleanHwTitle = stripExcludedWords(odevBaslik, excludedTags);
                    String result;
                    if (parts.isEmpty()) {
                        result = cleanHwTitle;
                    } else if (parts.size() == 1) {
                        result = cleanHwTitle.isEmpty() ? parts.get(0) : (parts.get(0) + " - " + cleanHwTitle);
                    } else {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < parts.size(); i++) {
                            if (i > 0) sb.append(" - ");
                            sb.append(parts.get(i));
                        }
                        if (!cleanHwTitle.isEmpty()) {
                            sb.append(", ").append(cleanHwTitle);
                        }
                        result = sb.toString();
                    }
                    etPreview.setText(result);
                    etPreview.setSelection(result.length());
                }
            };

            populateTagChips(activity, dlgCtx, tagFlow, tagCandidates, customTags, excludedTags, isEn, dark, updatePreview);

            etCourseName.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    if (useName[0]) updatePreview.run();
                }
            });

            // Build the 3 draggable rows
            for (int idx = 0; idx < 3; idx++) {
                final String itemId = order.get(idx);
                LinearLayout rowView = buildOrderRow(
                        activity, dlgCtx, itemId, hwLabel, dersKodu, isEn,
                        rowBgColor, rowDragBgColor, rowBorderColor, textColor, handleColor, accentColor,
                        useName, useHw, useCode, etCourseName,
                        rowsContainer, order, updatePreview);
                rowsContainer.addView(rowView);
            }

            // Color picker section (dynamically sized rows of 6)
            TextView lblColor = new TextView(dlgCtx);
            lblColor.setText(isEn ? "Event color" : "Etkinlik rengi");
            lblColor.setTextColor(subColor);
            lblColor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            LinearLayout.LayoutParams lpColLbl = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpColLbl.topMargin = dp(activity, 12);
            lpColLbl.bottomMargin = dp(activity, 6);
            root.addView(lblColor, lpColLbl);

            final int count = palette.size();
            final View[] swatches = new View[count];
            final Runnable refreshSwatches = new Runnable() {
                @Override
                public void run() {
                    int ringColor = dark ? Color.WHITE : Color.parseColor("#1F2937");
                    for (int i = 0; i < count; i++) {
                        if (swatches[i] != null) {
                            swatches[i].setBackground(makeSwatchDrawable(
                                    activity, palette.get(i).argb, i == selectedIdx[0], ringColor, dark));
                        }
                    }
                }
            };

            int numRows = (count + 5) / 6;
            for (int r = 0; r < numRows; r++) {
                LinearLayout colorRow = new LinearLayout(dlgCtx);
                colorRow.setOrientation(LinearLayout.HORIZONTAL);
                colorRow.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (r > 0) crLp.topMargin = dp(activity, 8);
                for (int c = 0; c < 6; c++) {
                    final int ci = r * 6 + c;
                    if (ci >= count) break;
                    View swatch = new View(dlgCtx);
                    int sz = dp(activity, 34);
                    LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(sz, sz);
                    slp.leftMargin = dp(activity, 5);
                    slp.rightMargin = dp(activity, 5);
                    swatch.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            selectedIdx[0] = ci;
                            refreshSwatches.run();
                        }
                    });
                    swatches[ci] = swatch;
                    colorRow.addView(swatch, slp);
                }
                root.addView(colorRow, crLp);
            }
            refreshSwatches.run();
            updatePreview.run();

            AlertDialog dlg = new AlertDialog.Builder(activity, AutoTopUpHelper.dialogTheme(activity))
                    .setTitle(isEn ? "Add to Calendar" : "Takvime Ekle")
                    .setView(scroll)
                    .setNegativeButton(isEn ? "Cancel" : "İptal", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            if (!resolved[0]) {
                                resolved[0] = true;
                                resolvePromise(promise, null);
                            }
                        }
                    })
                    .setPositiveButton(isEn ? "Add" : "Ekle", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            if (resolved[0]) return;
                            resolved[0] = true;
                            final String finalTitle = etPreview.getText().toString().trim().isEmpty()
                                    ? safeTitle
                                    : etPreview.getText().toString().trim();
                            final ColorOption chosen = (selectedIdx[0] >= 0 && selectedIdx[0] < palette.size())
                                    ? palette.get(selectedIdx[0])
                                    : new ColorOption(0, null);

                            // Save per-course preset
                            SharedPreferences.Editor ed = sp.edit()
                                    .putString(key + "_order", joinOrder(order))
                                    .putBoolean(key + "_use_name", useName[0])
                                    .putBoolean(key + "_use_hw", useHw[0])
                                    .putBoolean(key + "_use_code", useCode[0])
                                    .putString(key + "_custom_name", etCourseName.getText().toString().trim())
                                    .putString(key + "_custom_tags", joinDelimited(customTags, "\t"))
                                    .putString(key + "_excluded", joinDelimited(excludedTags, "\t"))
                                    .putInt(key + "_color", chosen.argb);
                            if (chosen.key != null) {
                                ed.putString(key + "_color_key", chosen.key);
                            } else {
                                ed.remove(key + "_color_key");
                            }
                            ed.apply();
                            saveCourseHistory(sp, key, odevBaslik);

                            // Execute addEvent on background thread just like RNCalendarEvents.saveEvent
                            new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        Class<?> rmCls = Class.forName("com.facebook.react.bridge.ReadableMap");
                                        Method addEvent = module.getClass().getDeclaredMethod(
                                                "addEvent", String.class, rmCls, rmCls);
                                        addEvent.setAccessible(true);
                                        Object res = addEvent.invoke(module, finalTitle, details, options);
                                        int eventId = (res instanceof Integer) ? ((Integer) res).intValue() : -1;
                                        if (eventId > 0 && chosen.argb != 0) {
                                            applyEventColor(activity.getApplicationContext(), eventId, chosen);
                                        }
                                        if (eventId > 0) {
                                            resolvePromise(promise, String.valueOf(eventId));
                                        } else {
                                            rejectPromise(promise, "add event error", "Unable to save event");
                                        }
                                    } catch (Throwable t) {
                                        Throwable cause = t.getCause() != null ? t.getCause() : t;
                                        rejectPromise(promise, "add event error",
                                                cause.getMessage() != null ? cause.getMessage() : cause.toString());
                                    }
                                }
                            }).start();
                        }
                    })
                    .create();

            dlg.setOnCancelListener(new DialogInterface.OnCancelListener() {
                @Override
                public void onCancel(DialogInterface dialog) {
                    if (!resolved[0]) {
                        resolved[0] = true;
                        resolvePromise(promise, null);
                    }
                }
            });
            dlg.show();
        } catch (Throwable t) {
            if (!resolved[0]) {
                resolved[0] = true;
                rejectPromise(promise, "dialog error", t.getMessage());
            }
        }
    }

    private static LinearLayout buildOrderRow(
            final Activity activity,
            final Context dlgCtx,
            final String itemId,
            final String hwLabel,
            final String dersKodu,
            final boolean isEn,
            final int rowBgColor,
            final int rowDragBgColor,
            final int rowBorderColor,
            final int textColor,
            final int handleColor,
            final int accentColor,
            final boolean[] useName,
            final boolean[] useHw,
            final boolean[] useCode,
            final EditText etCourseName,
            final LinearLayout rowsContainer,
            final List<String> order,
            final Runnable updatePreview) {

        final LinearLayout row = new LinearLayout(dlgCtx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTag(itemId);
        row.setPadding(dp(activity, 6), dp(activity, 6), dp(activity, 10), dp(activity, 6));
        row.setBackground(makeRowBg(activity, rowBgColor, rowBorderColor));

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(activity, 6);
        row.setLayoutParams(rlp);

        // Left Samsung-style reorder handle (↕)
        TextView handle = new TextView(dlgCtx);
        handle.setText("↕");
        handle.setTextColor(handleColor);
        handle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        handle.setTypeface(Typeface.DEFAULT_BOLD);
        handle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(activity, 34), dp(activity, 38));
        row.addView(handle, hlp);

        // Drag-to-reorder on the left handle
        handle.setOnTouchListener(new View.OnTouchListener() {
            private float lastRawY;
            private boolean dragging;

            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    lastRawY = ev.getRawY();
                    dragging = true;
                    ViewParent p = rowsContainer.getParent();
                    if (p != null) p.requestDisallowInterceptTouchEvent(true);
                    row.setBackground(makeRowBg(activity, rowDragBgColor, rowBorderColor));
                    row.setElevation(dp(activity, 4));
                    return true;
                } else if (action == MotionEvent.ACTION_MOVE && dragging) {
                    float dy = ev.getRawY() - lastRawY;
                    int curIdx = rowsContainer.indexOfChild(row);
                    int threshold = Math.max(dp(activity, 28), row.getHeight() / 2);
                    if (dy < -threshold && curIdx > 0) {
                        swapRows(rowsContainer, order, curIdx, curIdx - 1);
                        lastRawY = ev.getRawY();
                        updatePreview.run();
                    } else if (dy > threshold && curIdx < rowsContainer.getChildCount() - 1) {
                        swapRows(rowsContainer, order, curIdx, curIdx + 1);
                        lastRawY = ev.getRawY();
                        updatePreview.run();
                    }
                    return true;
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    dragging = false;
                    ViewParent p = rowsContainer.getParent();
                    if (p != null) p.requestDisallowInterceptTouchEvent(false);
                    row.setBackground(makeRowBg(activity, rowBgColor, rowBorderColor));
                    row.setElevation(0);
                    return true;
                }
                return false;
            }
        });

        CheckBox cb = new CheckBox(dlgCtx);
        cb.setTextColor(textColor);
        cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        if (Build.VERSION.SDK_INT >= 21) {
            int[][] states = new int[][]{
                    new int[]{android.R.attr.state_checked},
                    new int[]{}
            };
            int[] colors = new int[]{accentColor, handleColor};
            cb.setButtonTintList(new ColorStateList(states, colors));
        }
        if (ITEM_NAME.equals(itemId)) {
            cb.setChecked(useName[0]);
            cb.setText(isEn ? "Course:" : "Ders:");
            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    useName[0] = isChecked;
                    updatePreview.run();
                }
            });
            row.addView(cb);

            if (etCourseName.getParent() instanceof ViewGroup) {
                ((ViewGroup) etCourseName.getParent()).removeView(etCourseName);
            }
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            nlp.leftMargin = dp(activity, 6);
            row.addView(etCourseName, nlp);
        } else if (ITEM_HW.equals(itemId)) {
            cb.setChecked(useHw[0]);
            cb.setText(hwLabel);
            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    useHw[0] = isChecked;
                    updatePreview.run();
                }
            });
            row.addView(cb, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        } else {
            cb.setChecked(useCode[0]);
            String codeTxt = isEn ? "Course Code" : "Ders Kodu";
            if (!dersKodu.isEmpty()) codeTxt += " (" + dersKodu + ")";
            cb.setText(codeTxt);
            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    useCode[0] = isChecked;
                    updatePreview.run();
                }
            });
            row.addView(cb, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        return row;
    }

    private static void swapRows(LinearLayout container, List<String> order, int from, int to) {
        if (from == to || from < 0 || to < 0 || from >= order.size() || to >= order.size()) return;
        String id = order.remove(from);
        order.add(to, id);
        View v = container.getChildAt(from);
        container.removeViewAt(from);
        container.addView(v, to);
    }

    private static Drawable makeRowBg(Context ctx, int fillColor, int borderColor) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(dp(ctx, 8));
        gd.setStroke(dp(ctx, 1), borderColor);
        return gd;
    }

    private static Drawable makeSwatchDrawable(
            final Context ctx, final int color, final boolean selected, final int ringColor, final boolean dark) {
        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            public void draw(Canvas canvas) {
                android.graphics.Rect b = getBounds();
                float cx = b.exactCenterX();
                float cy = b.exactCenterY();
                float r = Math.min(b.width(), b.height()) / 2f;

                if (selected) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(ctx, 2.2f));
                    paint.setColor(ringColor);
                    canvas.drawCircle(cx, cy, r - dp(ctx, 1.5f), paint);
                }

                float innerR = r - dp(ctx, 4.5f);
                if (color == 0) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(ctx, 1.8f));
                    paint.setColor(dark ? 0xFF9CA3AF : 0xFF6B7280);
                    canvas.drawCircle(cx, cy, innerR, paint);
                    float d = innerR * 0.68f;
                    canvas.drawLine(cx - d, cy + d, cx + d, cy - d, paint);
                } else {
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(color);
                    canvas.drawCircle(cx, cy, innerR, paint);
                }
            }

            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private static void applyEventColor(Context ctx, int eventId, ColorOption chosen) {
        try {
            ContentResolver cr = ctx.getContentResolver();
            Uri eventUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId);
            ContentValues cv = new ContentValues();
            if (chosen.key != null && !chosen.key.isEmpty()) {
                cv.put(CalendarContract.Events.EVENT_COLOR_KEY, chosen.key);
            } else {
                cv.put(CalendarContract.Events.EVENT_COLOR, chosen.argb);
            }
            cr.update(eventUri, cv, null, null);
        } catch (Throwable ignored) {
        }
    }

    private static long findPrimaryCalendarId(Context ctx) {
        Cursor c = null;
        try {
            ContentResolver cr = ctx.getContentResolver();
            c = cr.query(
                    CalendarContract.Calendars.CONTENT_URI,
                    new String[]{
                            CalendarContract.Calendars._ID,
                            CalendarContract.Calendars.IS_PRIMARY,
                            CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL
                    },
                    CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL + ">=?",
                    new String[]{String.valueOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR)},
                    null);
            long fallbackId = -1L;
            if (c != null) {
                while (c.moveToNext()) {
                    long id = c.getLong(0);
                    int primary = c.getInt(1);
                    if (primary == 1) return id;
                    if (fallbackId < 0) fallbackId = id;
                }
            }
            return fallbackId;
        } catch (Throwable t) {
            return -1L;
        } finally {
            if (c != null) c.close();
        }
    }

    public static void openDirectCalendarDialog(
            final Activity activity,
            final String dersKodu,
            final String dersAdi,
            final String odevBaslik,
            final long dueMs,
            final String notes) {
        if (activity == null || activity.isFinishing()) return;
        final boolean isEn = "en".equals(AutoTopUpHelper.getLang());
        if (Build.VERSION.SDK_INT >= 23) {
            if (activity.checkSelfPermission("android.permission.WRITE_CALENDAR") != PackageManager.PERMISSION_GRANTED
                    || activity.checkSelfPermission("android.permission.READ_CALENDAR") != PackageManager.PERMISSION_GRANTED) {
                activity.requestPermissions(new String[]{
                        "android.permission.READ_CALENDAR",
                        "android.permission.WRITE_CALENDAR"
                }, 9043);
                Toast.makeText(activity,
                        isEn ? "Please grant calendar permission and try again."
                             : "Lütfen takvim izni verip tekrar deneyin.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }
        final long calId = findPrimaryCalendarId(activity);
        if (calId < 0) {
            Toast.makeText(activity,
                    isEn ? "No writable calendar found on device."
                         : "Cihazda yazılabilir takvim bulunamadı.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        final String hwLabel = isEn ? "Homework" : "Ödev";
        final String rawTitle = hwLabel + " - " + (dersKodu != null ? dersKodu : "") + ", " + (odevBaslik != null ? odevBaslik : "");
        final String calIdStr = String.valueOf(calId);
        final boolean dark = AutoTopUpHelper.isDarkMode(activity);
        final Context dlgCtx = new ContextThemeWrapper(activity, AutoTopUpHelper.dialogTheme(activity));

        final List<ColorOption> palette = loadCalendarColors(activity, calIdStr);
        final SharedPreferences sp = presetPrefs(activity);
        final String key = courseKey(dersKodu);
        final List<String> order = parseOrder(sp.getString(key + "_order", "HW,CODE,NAME"));
        final boolean[] useName = new boolean[]{sp.getBoolean(key + "_use_name", false)};
        final boolean[] useHw = new boolean[]{sp.getBoolean(key + "_use_hw", true)};
        final boolean[] useCode = new boolean[]{sp.getBoolean(key + "_use_code", true)};
        String savedName = sp.getString(key + "_custom_name", null);
        final String initCourseName = (savedName != null && !savedName.trim().isEmpty())
                ? savedName
                : ((dersAdi != null && !dersAdi.trim().isEmpty()) ? dersAdi.trim() : (dersKodu != null ? dersKodu : ""));
        int savedColor = sp.getInt(key + "_color", 0);
        String savedColorKey = sp.getString(key + "_color_key", null);
        final int[] selectedIdx = new int[]{findInitialColorIndex(palette, savedColor, savedColorKey)};

        final int textColor = Color.parseColor(dark ? "#F3F4F6" : "#111827");
        final int subColor = Color.parseColor(dark ? "#9CA3AF" : "#555555");
        final int rowBgColor = Color.parseColor(dark ? "#26282E" : "#F3F4F6");
        final int rowDragBgColor = Color.parseColor(dark ? "#353944" : "#E5E7EB");
        final int rowBorderColor = Color.parseColor(dark ? "#3A3D46" : "#D1D5DB");
        final int handleColor = Color.parseColor(dark ? "#9CA3AF" : "#6B7280");
        final int accentColor = Color.parseColor(dark ? "#60A5FA" : "#1D4ED8");

        ScrollView scroll = new ScrollView(dlgCtx);
        LinearLayout root = new LinearLayout(dlgCtx);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 16);
        root.setPadding(pad, dp(activity, 10), pad, dp(activity, 8));
        scroll.addView(root);

        TextView hintOrder = new TextView(dlgCtx);
        hintOrder.setText(isEn
                ? "Drag ↕ on the left to reorder title parts"
                : "Sırayı değiştirmek için soldaki ↕ simgesinden sürükleyin");
        hintOrder.setTextColor(subColor);
        hintOrder.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        root.addView(hintOrder);

        final LinearLayout rowsContainer = new LinearLayout(dlgCtx);
        rowsContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rcLp.topMargin = dp(activity, 6);
        root.addView(rowsContainer, rcLp);

        TextView lblPrev = new TextView(dlgCtx);
        lblPrev.setText(isEn ? "Calendar title (editable)" : "Takvim başlığı (düzenlenebilir)");
        lblPrev.setTextColor(subColor);
        lblPrev.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams lpPrevLbl = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpPrevLbl.topMargin = dp(activity, 12);
        lpPrevLbl.bottomMargin = dp(activity, 4);
        root.addView(lblPrev, lpPrevLbl);

        final EditText etPreview = new EditText(dlgCtx);
        etPreview.setTextColor(textColor);
        etPreview.setHintTextColor(subColor);
        etPreview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        etPreview.setSingleLine(false);
        etPreview.setMaxLines(3);
        etPreview.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        etPreview.setBackground(makeInputBg(activity, dark));
        etPreview.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8));
        root.addView(etPreview);

        final EditText etCourseName = new EditText(dlgCtx);
        etCourseName.setTextColor(textColor);
        etCourseName.setHintTextColor(subColor);
        etCourseName.setHint(isEn ? "Course name" : "Ders adı");
        etCourseName.setText(initCourseName);
        etCourseName.setSingleLine(true);
        etCourseName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        etCourseName.setInputType(InputType.TYPE_CLASS_TEXT);
        etCourseName.setBackground(makeInputBg(activity, dark));
        etCourseName.setPadding(dp(activity, 8), dp(activity, 5), dp(activity, 8), dp(activity, 5));

        final String safeCode = dersKodu != null ? dersKodu.trim() : "";
        final String safeHwTitle = odevBaslik != null ? odevBaslik.trim() : "";
        final Runnable updatePreview = new Runnable() {
            @Override
            public void run() {
                List<String> parts = new ArrayList<String>();
                for (String id : order) {
                    if (ITEM_NAME.equals(id) && useName[0]) {
                        String n = etCourseName.getText().toString().trim();
                        if (!n.isEmpty()) parts.add(n);
                    } else if (ITEM_HW.equals(id) && useHw[0]) {
                        parts.add(hwLabel);
                    } else if (ITEM_CODE.equals(id) && useCode[0]) {
                        if (!safeCode.isEmpty()) parts.add(safeCode);
                    }
                }
                String result;
                if (parts.isEmpty()) {
                    result = safeHwTitle;
                } else if (parts.size() == 1) {
                    result = safeHwTitle.isEmpty() ? parts.get(0) : (parts.get(0) + " - " + safeHwTitle);
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < parts.size(); i++) {
                        if (i > 0) sb.append(" - ");
                        sb.append(parts.get(i));
                    }
                    if (!safeHwTitle.isEmpty()) sb.append(", ").append(safeHwTitle);
                    result = sb.toString();
                }
                etPreview.setText(result);
                etPreview.setSelection(result.length());
            }
        };

        etCourseName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (useName[0]) updatePreview.run();
            }
        });

        for (int idx = 0; idx < 3; idx++) {
            rowsContainer.addView(buildOrderRow(
                    activity, dlgCtx, order.get(idx), hwLabel, safeCode, isEn,
                    rowBgColor, rowDragBgColor, rowBorderColor, textColor, handleColor, accentColor,
                    useName, useHw, useCode, etCourseName,
                    rowsContainer, order, updatePreview));
        }

        TextView lblColor = new TextView(dlgCtx);
        lblColor.setText(isEn ? "Event color" : "Etkinlik rengi");
        lblColor.setTextColor(subColor);
        lblColor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams lpColLbl = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpColLbl.topMargin = dp(activity, 12);
        lpColLbl.bottomMargin = dp(activity, 6);
        root.addView(lblColor, lpColLbl);

        final int count = palette.size();
        final View[] swatches = new View[count];
        final Runnable refreshSwatches = new Runnable() {
            @Override
            public void run() {
                int ringColor = dark ? Color.WHITE : Color.parseColor("#1F2937");
                for (int i = 0; i < count; i++) {
                    if (swatches[i] != null) {
                        swatches[i].setBackground(makeSwatchDrawable(
                                activity, palette.get(i).argb, i == selectedIdx[0], ringColor, dark));
                    }
                }
            }
        };

        int numRows = (count + 5) / 6;
        for (int r = 0; r < numRows; r++) {
            LinearLayout colorRow = new LinearLayout(dlgCtx);
            colorRow.setOrientation(LinearLayout.HORIZONTAL);
            colorRow.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) crLp.topMargin = dp(activity, 8);
            for (int c = 0; c < 6; c++) {
                final int ci = r * 6 + c;
                if (ci >= count) break;
                View swatch = new View(dlgCtx);
                int sz = dp(activity, 34);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(sz, sz);
                slp.leftMargin = dp(activity, 5);
                slp.rightMargin = dp(activity, 5);
                swatch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        selectedIdx[0] = ci;
                        refreshSwatches.run();
                    }
                });
                swatches[ci] = swatch;
                colorRow.addView(swatch, slp);
            }
            root.addView(colorRow, crLp);
        }
        refreshSwatches.run();
        updatePreview.run();

        new AlertDialog.Builder(activity, AutoTopUpHelper.dialogTheme(activity))
                .setTitle(isEn ? "Add to Calendar" : "Takvime Ekle")
                .setView(scroll)
                .setNegativeButton(isEn ? "Cancel" : "İptal", null)
                .setPositiveButton(isEn ? "Add" : "Ekle", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        final String finalTitle = etPreview.getText().toString().trim().isEmpty()
                                ? rawTitle
                                : etPreview.getText().toString().trim();
                        final ColorOption chosen = (selectedIdx[0] >= 0 && selectedIdx[0] < palette.size())
                                ? palette.get(selectedIdx[0])
                                : new ColorOption(0, null);

                        SharedPreferences.Editor ed = sp.edit()
                                .putString(key + "_order", joinOrder(order))
                                .putBoolean(key + "_use_name", useName[0])
                                .putBoolean(key + "_use_hw", useHw[0])
                                .putBoolean(key + "_use_code", useCode[0])
                                .putString(key + "_custom_name", etCourseName.getText().toString().trim())
                                .putInt(key + "_color", chosen.argb);
                        if (chosen.key != null) {
                            ed.putString(key + "_color_key", chosen.key);
                        } else {
                            ed.remove(key + "_color_key");
                        }
                        ed.apply();

                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                boolean ok = false;
                                try {
                                    ContentValues cv = new ContentValues();
                                    cv.put(CalendarContract.Events.CALENDAR_ID, calId);
                                    cv.put(CalendarContract.Events.TITLE, finalTitle);
                                    cv.put(CalendarContract.Events.DTSTART, dueMs);
                                    cv.put(CalendarContract.Events.DTEND, dueMs);
                                    cv.put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().getID());
                                    if (notes != null && !notes.isEmpty()) {
                                        cv.put(CalendarContract.Events.DESCRIPTION, notes);
                                    }
                                    if (chosen.argb != 0) {
                                        if (chosen.key != null && !chosen.key.isEmpty()) {
                                            cv.put(CalendarContract.Events.EVENT_COLOR_KEY, chosen.key);
                                        } else {
                                            cv.put(CalendarContract.Events.EVENT_COLOR, chosen.argb);
                                        }
                                    }
                                    Uri inserted = activity.getApplicationContext().getContentResolver()
                                            .insert(CalendarContract.Events.CONTENT_URI, cv);
                                    ok = (inserted != null);
                                } catch (Throwable ignored) {
                                }
                                final boolean added = ok;
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(activity,
                                                added
                                                        ? (isEn ? "Added to calendar" : "Takvime eklendi")
                                                        : (isEn ? "Failed to add to calendar" : "Takvime eklenemedi"),
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        }).start();
                    }
                })
                .show();
    }

    public static final class FinalExamItem {
        public final String crn;
        public final String courseName;
        public final String courseCode;
        public final String dateRaw;
        public final String location;
        public final long startMs;
        public final long endMs;

        public FinalExamItem(String crn, String courseName, String courseCode,
                             String dateRaw, String location, long startMs, long endMs) {
            this.crn = crn != null ? crn.trim() : "";
            this.courseName = courseName != null ? courseName.trim() : "";
            this.courseCode = courseCode != null ? courseCode.trim() : "";
            this.dateRaw = dateRaw != null ? dateRaw.trim() : "";
            this.location = location != null ? location.trim() : "";
            this.startMs = startMs;
            this.endMs = endMs;
        }
    }

    private static int parseMonthName(String m) {
        if (m == null) return -1;
        String s = m.trim().toLowerCase(TR_LOCALE);
        if (s.startsWith("oca") || s.startsWith("jan")) return Calendar.JANUARY;
        if (s.startsWith("şub") || s.startsWith("sub") || s.startsWith("feb")) return Calendar.FEBRUARY;
        if (s.startsWith("mar")) return Calendar.MARCH;
        if (s.startsWith("nis") || s.startsWith("apr")) return Calendar.APRIL;
        if (s.startsWith("may")) return Calendar.MAY;
        if (s.startsWith("haz") || s.startsWith("jun")) return Calendar.JUNE;
        if (s.startsWith("tem") || s.startsWith("jul")) return Calendar.JULY;
        if (s.startsWith("ağu") || s.startsWith("agu") || s.startsWith("aug")) return Calendar.AUGUST;
        if (s.startsWith("eyl") || s.startsWith("sep")) return Calendar.SEPTEMBER;
        if (s.startsWith("eki") || s.startsWith("oct")) return Calendar.OCTOBER;
        if (s.startsWith("kas") || s.startsWith("nov")) return Calendar.NOVEMBER;
        if (s.startsWith("ara") || s.startsWith("dec")) return Calendar.DECEMBER;
        return -1;
    }

    private static int[] parseTimePart(String s) {
        if (s == null) return null;
        Matcher m = PAT_TIME.matcher(s);
        if (!m.find()) return null;
        int h = Integer.parseInt(m.group(1));
        int min = Integer.parseInt(m.group(2));
        String ampm = m.group(3);
        if (ampm != null) {
            String u = ampm.toUpperCase(Locale.US);
            if ((u.equals("PM") || u.equals("ÖS")) && h < 12) h += 12;
            if ((u.equals("AM") || u.equals("ÖÖ")) && h == 12) h = 0;
        }
        return new int[]{h, min};
    }

    private static long parseSingleMomentDate(String part, Calendar fallbackDate) {
        if (part == null) return -1L;
        String s = part.trim();
        int year = -1, month = -1, day = -1;

        // TR / DMY format: "15 Ocak 2027 09:00"
        Matcher mDmy = PAT_DMY.matcher(s);
        if (mDmy.find()) {
            day = Integer.parseInt(mDmy.group(1));
            month = parseMonthName(mDmy.group(2));
            year = Integer.parseInt(mDmy.group(3));
        } else {
            // EN / MDY format: "January 15, 2027 9:00 AM"
            Matcher mMdy = PAT_MDY.matcher(s);
            if (mMdy.find()) {
                month = parseMonthName(mMdy.group(1));
                day = Integer.parseInt(mMdy.group(2));
                year = Integer.parseInt(mMdy.group(3));
            } else {
                // Numeric format: "15.01.2027" or "15/01/2027"
                Matcher mNum = PAT_NUM_DATE.matcher(s);
                if (mNum.find()) {
                    day = Integer.parseInt(mNum.group(1));
                    month = Integer.parseInt(mNum.group(2)) - 1;
                    year = Integer.parseInt(mNum.group(3));
                }
            }
        }

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (year > 2000 && month >= 0 && day >= 1) {
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, month);
            cal.set(Calendar.DAY_OF_MONTH, day);
        } else if (fallbackDate != null) {
            cal.set(Calendar.YEAR, fallbackDate.get(Calendar.YEAR));
            cal.set(Calendar.MONTH, fallbackDate.get(Calendar.MONTH));
            cal.set(Calendar.DAY_OF_MONTH, fallbackDate.get(Calendar.DAY_OF_MONTH));
        } else {
            return -1L;
        }

        int[] hm = parseTimePart(s);
        if (hm != null) {
            cal.set(Calendar.HOUR_OF_DAY, hm[0]);
            cal.set(Calendar.MINUTE, hm[1]);
        } else {
            cal.set(Calendar.HOUR_OF_DAY, 9);
            cal.set(Calendar.MINUTE, 0);
        }
        return cal.getTimeInMillis();
    }

    public static long[] parseFinalDateRange(String raw) {
        if (raw == null || raw.trim().isEmpty()) return new long[]{-1L, -1L};
        String[] parts = raw.split("\\s*[-–]\\s*");
        long start = parseSingleMomentDate(parts[0], null);
        long end = -1L;
        if (start > 0 && parts.length >= 2) {
            Calendar startCal = Calendar.getInstance();
            startCal.setTimeInMillis(start);
            end = parseSingleMomentDate(parts[1], startCal);
        }
        if (start > 0 && (end <= 0 || end < start)) {
            end = start + 2L * 3600L * 1000L; // default 2h exam duration if end missing
        }
        return new long[]{start, end};
    }

    private static List<String> splitLocationEntries(String rawLocation) {
        List<String> out = new ArrayList<String>();
        if (rawLocation == null || rawLocation.trim().isEmpty()) return out;
        String[] lines = rawLocation.split("\\r?\\n");
        for (String line : lines) {
            String t = line.trim();
            if (t.isEmpty()) continue;
            // If multiple "Building - Room, Building - Room" were joined by ", ", split them safely
            String[] commaParts = t.split(",\\s+");
            if (commaParts.length > 1) {
                boolean allHaveDash = true;
                for (String cp : commaParts) {
                    if (!cp.contains(" - ")) {
                        allHaveDash = false;
                        break;
                    }
                }
                if (allHaveDash) {
                    for (String cp : commaParts) {
                        String c = cp.trim();
                        if (!c.isEmpty()) out.add(c);
                    }
                    continue;
                }
            }
            out.add(t);
        }
        return out;
    }

    private static List<String> collectFinalLocationCandidates(
            List<FinalExamItem> exams,
            List<String> customTags,
            List<String> excludedTags) {
        Map<String, String> found = new LinkedHashMap<String, String>();
        for (String ct : customTags) {
            String norm = normalizeTag(ct);
            if (!norm.isEmpty() && !found.containsKey(norm)) {
                found.put(norm, ct.trim());
            }
        }
        if (exams != null) {
            for (FinalExamItem ex : exams) {
                for (String entry : splitLocationEntries(ex.location)) {
                    int dash = entry.lastIndexOf(" - ");
                    if (dash > 0) {
                        String bldg = entry.substring(0, dash).trim();
                        String norm = normalizeTag(bldg);
                        if (!norm.isEmpty() && !found.containsKey(norm)) {
                            found.put(norm, bldg);
                        }
                    }
                }
            }
        }
        return new ArrayList<String>(found.values());
    }

    private static String formatGroupedLocation(String rawLocation, List<String> excludedTags) {
        List<String> entries = splitLocationEntries(rawLocation);
        if (entries.isEmpty()) return "";

        Map<String, List<String>> grouped = new LinkedHashMap<String, List<String>>();
        List<String> standalone = new ArrayList<String>();
        for (String entry : entries) {
            int dash = entry.lastIndexOf(" - ");
            if (dash > 0) {
                String bldg = entry.substring(0, dash).trim();
                String room = entry.substring(dash + 3).trim();
                List<String> rooms = grouped.get(bldg);
                if (rooms == null) {
                    rooms = new ArrayList<String>();
                    grouped.put(bldg, rooms);
                }
                if (!room.isEmpty() && !rooms.contains(room)) {
                    rooms.add(room);
                }
            } else {
                String clean = stripExcludedWords(entry, excludedTags);
                if (!clean.isEmpty() && !standalone.contains(clean)) {
                    standalone.add(clean);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<String>> e : grouped.entrySet()) {
            String bldg = e.getKey();
            List<String> rooms = e.getValue();
            boolean bldgExcluded = containsNormalized(excludedTags, normalizeTag(bldg));
            String cleanBldg = bldgExcluded ? "" : stripExcludedWords(bldg, excludedTags);
            // If stripExcludedWords fell back to full bldg when all words were excluded, treat as excluded
            if (bldgExcluded) cleanBldg = "";
            String joinedRooms = joinDelimited(rooms, ", ");
            String line;
            if (cleanBldg.isEmpty()) {
                line = joinedRooms;
            } else if (joinedRooms.isEmpty()) {
                line = cleanBldg;
            } else {
                line = cleanBldg + " - " + joinedRooms;
            }
            if (!line.isEmpty()) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(line);
            }
        }
        for (String st : standalone) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(st);
        }
        return sb.toString();
    }

    public static void openFinalExamsDialog(final Activity activity, final List<FinalExamItem> exams) {
        if (activity == null || activity.isFinishing()) return;
        final boolean isEn = "en".equals(AutoTopUpHelper.getLang());
        if (exams == null || exams.isEmpty()) {
            Toast.makeText(activity,
                    isEn ? "No final exam dates found on screen."
                         : "Ekranda final sınav tarihi bulunamadı.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            if (activity.checkSelfPermission("android.permission.WRITE_CALENDAR") != PackageManager.PERMISSION_GRANTED
                    || activity.checkSelfPermission("android.permission.READ_CALENDAR") != PackageManager.PERMISSION_GRANTED) {
                activity.requestPermissions(new String[]{
                        "android.permission.READ_CALENDAR",
                        "android.permission.WRITE_CALENDAR"
                }, 9044);
                Toast.makeText(activity,
                        isEn ? "Please grant calendar permission and try again."
                             : "Lütfen takvim izni verip tekrar deneyin.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }
        final long calId = findPrimaryCalendarId(activity);

        final boolean dark = AutoTopUpHelper.isDarkMode(activity);
        final Context dlgCtx = new ContextThemeWrapper(activity, AutoTopUpHelper.dialogTheme(activity));
        final List<ColorOption> palette = loadCalendarColors(activity, calId >= 0 ? String.valueOf(calId) : null);
        final SharedPreferences sp = presetPrefs(activity);

        final int textColor = Color.parseColor(dark ? "#F3F4F6" : "#111827");
        final int subColor = Color.parseColor(dark ? "#9CA3AF" : "#555555");
        final int cardBg = Color.parseColor(dark ? "#26282E" : "#F3F4F6");
        final int cardDragBg = Color.parseColor(dark ? "#353944" : "#E5E7EB");
        final int cardBorder = Color.parseColor(dark ? "#3A3D46" : "#D1D5DB");
        final int handleColor = Color.parseColor(dark ? "#9CA3AF" : "#6B7280");
        final int accentColor = Color.parseColor(dark ? "#60A5FA" : "#1D4ED8");
        final int ringColor = dark ? Color.WHITE : Color.parseColor("#1F2937");

        final List<String> finalOrder = parseOrder(sp.getString("final_order", "CODE,NAME,HW"));
        final boolean[] usePrefix = new boolean[]{sp.getBoolean("final_use_prefix", true)};
        final boolean[] useCode = new boolean[]{sp.getBoolean("final_use_code", true)};
        final boolean[] useName = new boolean[]{sp.getBoolean("final_use_name", false)};
        final String defaultFinalLabel = isEn ? "Final Exam" : "Final";
        final String savedFinalPrefix = sp.getString("final_custom_prefix", defaultFinalLabel);

        // Location exclude tags (auto-extracted buildings + custom tags)
        final List<String> locCustomTags = loadDelimitedList(sp, "final_loc_custom_tags", "\t");
        final List<String> locExcludedTags = loadDelimitedList(sp, "final_loc_excluded", "\t");
        final List<String> locCandidates = collectFinalLocationCandidates(exams, locCustomTags, locExcludedTags);

        ScrollView scroll = new ScrollView(dlgCtx);
        LinearLayout root = new LinearLayout(dlgCtx);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 14);
        root.setPadding(pad, dp(activity, 10), pad, dp(activity, 8));
        scroll.addView(root);

        TextView hintOrder = new TextView(dlgCtx);
        hintOrder.setText(isEn
                ? "Drag ↕ on the left to reorder title format for all exams:"
                : "Tüm sınavların başlık sırasını değiştirmek için soldaki ↕ simgesinden sürükleyin:");
        hintOrder.setTextColor(subColor);
        hintOrder.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        root.addView(hintOrder);

        final LinearLayout orderContainer = new LinearLayout(dlgCtx);
        orderContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ocLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ocLp.topMargin = dp(activity, 4);
        root.addView(orderContainer, ocLp);

        // Editable prefix textbox inside the Final Exam reorderable row
        final EditText etFinalPrefix = new EditText(dlgCtx);
        etFinalPrefix.setText(savedFinalPrefix != null && !savedFinalPrefix.trim().isEmpty() ? savedFinalPrefix : defaultFinalLabel);
        etFinalPrefix.setHint(defaultFinalLabel);
        etFinalPrefix.setTextColor(textColor);
        etFinalPrefix.setHintTextColor(subColor);
        etFinalPrefix.setSingleLine(true);
        etFinalPrefix.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        etFinalPrefix.setInputType(InputType.TYPE_CLASS_TEXT);
        etFinalPrefix.setBackground(makeInputBg(activity, dark));
        etFinalPrefix.setPadding(dp(activity, 8), dp(activity, 5), dp(activity, 8), dp(activity, 5));

        TextView hint = new TextView(dlgCtx);
        hint.setText(isEn
                ? "Exclude buildings / pick color for all exams:"
                : "Binaları gizle veya tüm sınavlar için ortak renk seç:");
        hint.setTextColor(subColor);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.topMargin = dp(activity, 12);
        hLp.bottomMargin = dp(activity, 4);
        root.addView(hint, hLp);

        // Top toolbar above exam list: Exclude building tag chips (left) + Apply-to-all color circle (right)
        LinearLayout filterBar = new LinearLayout(dlgCtx);
        filterBar.setOrientation(LinearLayout.HORIZONTAL);
        filterBar.setGravity(Gravity.CENTER_VERTICAL);
        final TagFlowLayout locTagFlow = new TagFlowLayout(dlgCtx, dp(activity, 6), dp(activity, 6));
        filterBar.addView(locTagFlow, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final int[] masterColorIdx = new int[]{0};
        final View masterColorDot = new View(dlgCtx);
        int masterSz = dp(activity, 32);
        LinearLayout.LayoutParams mclp = new LinearLayout.LayoutParams(masterSz, masterSz);
        mclp.leftMargin = dp(activity, 8);
        masterColorDot.setBackground(makeSwatchDrawable(activity, palette.get(0).argb, true, ringColor, dark));
        filterBar.addView(masterColorDot, mclp);
        root.addView(filterBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final int n = exams.size();
        final CheckBox[] checks = new CheckBox[n];
        final EditText[] titleInputs = new EditText[n];
        final TextView[] infoViews = new TextView[n];
        final String[] resolvedNames = new String[n];
        final String[] formattedLocs = new String[n];
        final int[] colorIndices = new int[n];
        final View[] colorDots = new View[n];

        final Runnable updateAllTitles = new Runnable() {
            @Override
            public void run() {
                String curPrefix = etFinalPrefix.getText().toString().trim();
                for (int i = 0; i < n; i++) {
                    if (titleInputs[i] == null) continue;
                    FinalExamItem ex = exams.get(i);
                    List<String> parts = new ArrayList<String>();
                    for (String id : finalOrder) {
                        if (ITEM_CODE.equals(id) && useCode[0]) {
                            if (!ex.courseCode.isEmpty()) parts.add(ex.courseCode);
                        } else if (ITEM_NAME.equals(id) && useName[0]) {
                            String nm = resolvedNames[i] != null ? resolvedNames[i].trim() : "";
                            if (!nm.isEmpty()) parts.add(nm);
                        } else if (ITEM_HW.equals(id) && usePrefix[0]) {
                            if (!curPrefix.isEmpty()) parts.add(curPrefix);
                        }
                    }
                    StringBuilder sb = new StringBuilder();
                    for (int k = 0; k < parts.size(); k++) {
                        if (k > 0) sb.append(" - ");
                        sb.append(parts.get(k));
                    }
                    String built = sb.toString();
                    if (built.isEmpty()) {
                        built = !ex.courseCode.isEmpty() ? ex.courseCode : ex.courseName;
                    }
                    titleInputs[i].setText(built);
                }
            }
        };

        final Runnable updateAllInfoViews = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < n; i++) {
                    FinalExamItem ex = exams.get(i);
                    formattedLocs[i] = formatGroupedLocation(ex.location, locExcludedTags);
                    if (infoViews[i] == null) continue;
                    StringBuilder info = new StringBuilder();
                    String dispName = (resolvedNames[i] != null && !resolvedNames[i].trim().isEmpty())
                            ? resolvedNames[i].trim() : ex.courseName;
                    if (!dispName.isEmpty()) info.append(dispName).append('\n');
                    if (!ex.dateRaw.isEmpty()) info.append(ex.dateRaw);
                    if (formattedLocs[i] != null && !formattedLocs[i].isEmpty()) {
                        info.append('\n').append(formattedLocs[i]);
                    }
                    infoViews[i].setText(info.toString().trim());
                }
            }
        };

        etFinalPrefix.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (usePrefix[0]) updateAllTitles.run();
            }
        });

        // Build the 3 draggable template rows (with editable prefix box on the Final Exam row!)
        final EditText dummyNameHint = new EditText(dlgCtx);
        dummyNameHint.setVisibility(View.GONE);
        for (int idx = 0; idx < 3; idx++) {
            final String itemId = finalOrder.get(idx);
            LinearLayout rowView = buildOrderRow(
                    activity, dlgCtx, itemId, defaultFinalLabel, "", isEn,
                    cardBg, cardDragBg, cardBorder, textColor, handleColor, accentColor,
                    useName, usePrefix, useCode, dummyNameHint,
                    orderContainer, finalOrder, updateAllTitles);
            if (ITEM_NAME.equals(itemId)) {
                for (int c = 0; c < rowView.getChildCount(); c++) {
                    View ch = rowView.getChildAt(c);
                    if (ch instanceof CheckBox) {
                        ((CheckBox) ch).setText(isEn ? "Course Name" : "Ders Adı");
                    }
                }
            } else if (ITEM_HW.equals(itemId)) {
                for (int c = 0; c < rowView.getChildCount(); c++) {
                    View ch = rowView.getChildAt(c);
                    if (ch instanceof CheckBox) {
                        CheckBox cb = (CheckBox) ch;
                        cb.setText("");
                        cb.setLayoutParams(new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    }
                }
                if (etFinalPrefix.getParent() instanceof ViewGroup) {
                    ((ViewGroup) etFinalPrefix.getParent()).removeView(etFinalPrefix);
                }
                LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                flp.leftMargin = dp(activity, 4);
                rowView.addView(etFinalPrefix, flp);
            }
            orderContainer.addView(rowView);
        }

        // Master color picker: applies picked color to ALL exams at once
        masterColorDot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showQuickColorPicker(activity, dlgCtx, palette, masterColorIdx[0], dark, null, new ColorPickCallback() {
                    @Override
                    public void onPicked(int newIndex) {
                        masterColorIdx[0] = newIndex;
                        masterColorDot.setBackground(makeSwatchDrawable(
                                activity, palette.get(newIndex).argb, true, ringColor, dark));
                        for (int i = 0; i < n; i++) {
                            colorIndices[i] = newIndex;
                            if (colorDots[i] != null) {
                                colorDots[i].setBackground(makeSwatchDrawable(
                                        activity, palette.get(newIndex).argb, true, ringColor, dark));
                            }
                        }
                    }
                });
            }
        });

        populateTagChips(activity, dlgCtx, locTagFlow, locCandidates, locCustomTags, locExcludedTags, isEn, dark, updateAllInfoViews);

        for (int i = 0; i < n; i++) {
            final int idx = i;
            final FinalExamItem ex = exams.get(i);
            final String cKey = courseKey(ex.courseCode);
            int savedCol = sp.getInt("final_" + cKey + "_color", 0);
            String savedColKey = sp.getString("final_" + cKey + "_color_key", null);
            colorIndices[i] = findInitialColorIndex(palette, savedCol, savedColKey);

            // Synced with Ninova course custom name (cKey + "_custom_name")
            String ninovaName = sp.getString(cKey + "_custom_name", null);
            resolvedNames[i] = (ninovaName != null && !ninovaName.trim().isEmpty())
                    ? ninovaName.trim()
                    : ex.courseName;

            LinearLayout card = new LinearLayout(dlgCtx);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8));
            card.setBackground(makeRowBg(activity, cardBg, cardBorder));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dp(activity, 8);
            root.addView(card, clp);

            // Top row: checkbox + editable title + color swatch
            LinearLayout topRow = new LinearLayout(dlgCtx);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            CheckBox cb = new CheckBox(dlgCtx);
            cb.setChecked(ex.startMs > 0);
            cb.setEnabled(ex.startMs > 0);
            if (Build.VERSION.SDK_INT >= 21) {
                cb.setButtonTintList(new ColorStateList(
                        new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                        new int[]{accentColor, subColor}));
            }
            checks[i] = cb;
            topRow.addView(cb);

            EditText etTitle = new EditText(dlgCtx);
            etTitle.setTextColor(textColor);
            etTitle.setHintTextColor(subColor);
            etTitle.setSingleLine(true);
            etTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            etTitle.setBackground(makeInputBg(activity, dark));
            etTitle.setPadding(dp(activity, 8), dp(activity, 5), dp(activity, 8), dp(activity, 5));
            titleInputs[i] = etTitle;
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tlp.leftMargin = dp(activity, 4);
            tlp.rightMargin = dp(activity, 8);
            topRow.addView(etTitle, tlp);

            final View dot = new View(dlgCtx);
            int sz = dp(activity, 28);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(sz, sz);
            dot.setBackground(makeSwatchDrawable(activity, palette.get(colorIndices[i]).argb, true, ringColor, dark));
            dot.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showQuickColorPicker(activity, dlgCtx, palette, colorIndices[idx], dark, null, new ColorPickCallback() {
                        @Override
                        public void onPicked(int newIndex) {
                            colorIndices[idx] = newIndex;
                            dot.setBackground(makeSwatchDrawable(
                                    activity, palette.get(newIndex).argb, true, ringColor, dark));
                        }
                    });
                }
            });
            colorDots[i] = dot;
            topRow.addView(dot, dlp);
            card.addView(topRow);

            // Bottom row: Meta info (left) + Pencil edit icon for Course Name (bottom-right)
            LinearLayout metaRow = new LinearLayout(dlgCtx);
            metaRow.setOrientation(LinearLayout.HORIZONTAL);
            metaRow.setGravity(Gravity.BOTTOM);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.topMargin = dp(activity, 4);
            mlp.leftMargin = dp(activity, 32);

            TextView tvInfo = new TextView(dlgCtx);
            tvInfo.setTextColor(subColor);
            tvInfo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            infoViews[i] = tvInfo;
            metaRow.addView(tvInfo, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView btnEditName = new TextView(dlgCtx);
            btnEditName.setText("✎");
            btnEditName.setTextColor(accentColor);
            btnEditName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            btnEditName.setGravity(Gravity.CENTER);
            btnEditName.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 4), dp(activity, 2));
            btnEditName.setClickable(true);
            btnEditName.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final EditText etEditCourse = new EditText(dlgCtx);
                    etEditCourse.setSingleLine(true);
                    etEditCourse.setTextColor(textColor);
                    etEditCourse.setHintTextColor(subColor);
                    etEditCourse.setHint(isEn ? "Course name" : "Ders adı");
                    etEditCourse.setText(resolvedNames[idx]);
                    etEditCourse.setSelection(etEditCourse.getText().length());
                    etEditCourse.setBackground(makeInputBg(activity, dark));
                    etEditCourse.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8));

                    LinearLayout wrap = new LinearLayout(dlgCtx);
                    wrap.setOrientation(LinearLayout.VERTICAL);
                    int wp = dp(activity, 18);
                    wrap.setPadding(wp, dp(activity, 10), wp, dp(activity, 4));
                    wrap.addView(etEditCourse);

                    new AlertDialog.Builder(activity, AutoTopUpHelper.dialogTheme(activity))
                            .setTitle(isEn
                                    ? ("Course Name (" + ex.courseCode + ")")
                                    : ("Ders Adı (" + ex.courseCode + ")"))
                            .setView(wrap)
                            .setNegativeButton(isEn ? "Cancel" : "İptal", null)
                            .setPositiveButton(isEn ? "Save" : "Kaydet", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface d, int w) {
                                    String updated = etEditCourse.getText().toString().trim();
                                    resolvedNames[idx] = updated.isEmpty() ? ex.courseName : updated;
                                    // Sync immediately with Ninova course preset
                                    sp.edit().putString(cKey + "_custom_name", resolvedNames[idx]).apply();
                                    updateAllInfoViews.run();
                                    updateAllTitles.run();
                                }
                            })
                            .show();
                }
            });
            metaRow.addView(btnEditName);
            card.addView(metaRow, mlp);
        }

        updateAllInfoViews.run();
        updateAllTitles.run();

        new AlertDialog.Builder(activity, AutoTopUpHelper.dialogTheme(activity))
                .setTitle(isEn ? "Add Final Exams to Calendar" : "Finalleri Takvime Ekle")
                .setView(scroll)
                .setNegativeButton(isEn ? "Cancel" : "İptal", null)
                .setPositiveButton(isEn ? "Add Selected" : "Seçilenleri Ekle", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        final List<FinalExamItem> toInsert = new ArrayList<FinalExamItem>();
                        final List<String> finalTitles = new ArrayList<String>();
                        final List<String> finalLocs = new ArrayList<String>();
                        final List<ColorOption> finalColors = new ArrayList<ColorOption>();
                        String curPrefix = etFinalPrefix.getText().toString().trim();
                        SharedPreferences.Editor ed = sp.edit()
                                .putString("final_order", joinOrder(finalOrder))
                                .putBoolean("final_use_prefix", usePrefix[0])
                                .putBoolean("final_use_code", useCode[0])
                                .putBoolean("final_use_name", useName[0])
                                .putString("final_custom_prefix", curPrefix.isEmpty() ? defaultFinalLabel : curPrefix)
                                .putString("final_loc_custom_tags", joinDelimited(locCustomTags, "\t"))
                                .putString("final_loc_excluded", joinDelimited(locExcludedTags, "\t"));
                        for (int i = 0; i < n; i++) {
                            if (!checks[i].isChecked()) continue;
                            FinalExamItem ex = exams.get(i);
                            if (ex.startMs <= 0) continue;
                            String t = titleInputs[i].getText().toString().trim();
                            if (t.isEmpty()) t = ex.courseCode + " - Final";
                            ColorOption co = palette.get(colorIndices[i]);
                            String cKey = courseKey(ex.courseCode);
                            ed.putString("final_" + cKey + "_title", t);
                            ed.putInt("final_" + cKey + "_color", co.argb);
                            if (co.key != null) ed.putString("final_" + cKey + "_color_key", co.key);
                            else ed.remove("final_" + cKey + "_color_key");
                            toInsert.add(ex);
                            finalTitles.add(t);
                            finalLocs.add(formattedLocs[i] != null ? formattedLocs[i].replace('\n', ';').replace(";", "; ") : ex.location);
                            finalColors.add(co);
                        }
                        ed.apply();

                        if (toInsert.isEmpty()) {
                            Toast.makeText(activity,
                                    isEn ? "No exams selected." : "Hiç sınav seçilmedi.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (calId < 0) {
                            Toast.makeText(activity,
                                    isEn ? "No writable calendar found on device."
                                         : "Cihazda yazılabilir takvim bulunamadı.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                int added = 0;
                                ContentResolver cr = activity.getApplicationContext().getContentResolver();
                                String tz = TimeZone.getDefault().getID();
                                for (int i = 0; i < toInsert.size(); i++) {
                                    try {
                                        FinalExamItem ex = toInsert.get(i);
                                        ColorOption co = finalColors.get(i);
                                        String loc = finalLocs.get(i);
                                        ContentValues cv = new ContentValues();
                                        cv.put(CalendarContract.Events.CALENDAR_ID, calId);
                                        cv.put(CalendarContract.Events.TITLE, finalTitles.get(i));
                                        cv.put(CalendarContract.Events.DTSTART, ex.startMs);
                                        cv.put(CalendarContract.Events.DTEND, ex.endMs);
                                        cv.put(CalendarContract.Events.EVENT_TIMEZONE, tz);
                                        if (loc != null && !loc.trim().isEmpty()) {
                                            cv.put(CalendarContract.Events.EVENT_LOCATION, loc.trim());
                                        }
                                        StringBuilder desc = new StringBuilder();
                                        if (!ex.courseCode.isEmpty()) desc.append(ex.courseCode).append(" - ");
                                        if (!ex.courseName.isEmpty()) desc.append(ex.courseName);
                                        if (!ex.crn.isEmpty()) desc.append("\nCRN: ").append(ex.crn);
                                        if (desc.length() > 0) {
                                            cv.put(CalendarContract.Events.DESCRIPTION, desc.toString().trim());
                                        }
                                        if (co.argb != 0) {
                                            if (co.key != null && !co.key.isEmpty()) {
                                                cv.put(CalendarContract.Events.EVENT_COLOR_KEY, co.key);
                                            } else {
                                                cv.put(CalendarContract.Events.EVENT_COLOR, co.argb);
                                            }
                                        }
                                        Uri ins = cr.insert(CalendarContract.Events.CONTENT_URI, cv);
                                        if (ins != null) added++;
                                    } catch (Throwable ignored) {
                                    }
                                }
                                final int countAdded = added;
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        String msg = isEn
                                                ? (countAdded + " exam(s) added to calendar")
                                                : (countAdded + " sınav takvime eklendi");
                                        Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        }).start();
                    }
                })
                .show();
    }

    private interface ColorPickCallback {
        void onPicked(int newIndex);
    }

    private static void showQuickColorPicker(
            final Activity activity,
            final Context dlgCtx,
            final List<ColorOption> palette,
            final int currentIdx,
            final boolean dark,
            final Runnable unused,
            final ColorPickCallback cb) {
        final boolean isEn = "en".equals(AutoTopUpHelper.getLang());
        LinearLayout box = new LinearLayout(dlgCtx);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(activity, 16);
        box.setPadding(p, p, p, p);

        final int count = palette.size();
        final int ringColor = dark ? Color.WHITE : Color.parseColor("#1F2937");
        final AlertDialog[] holder = new AlertDialog[1];

        int numRows = (count + 5) / 6;
        for (int r = 0; r < numRows; r++) {
            LinearLayout row = new LinearLayout(dlgCtx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) rlp.topMargin = dp(activity, 10);
            for (int c = 0; c < 6; c++) {
                final int ci = r * 6 + c;
                if (ci >= count) break;
                View sw = new View(dlgCtx);
                int sz = dp(activity, 36);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(sz, sz);
                slp.leftMargin = dp(activity, 5);
                slp.rightMargin = dp(activity, 5);
                sw.setBackground(makeSwatchDrawable(activity, palette.get(ci).argb, ci == currentIdx, ringColor, dark));
                sw.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        cb.onPicked(ci);
                        if (holder[0] != null) holder[0].dismiss();
                    }
                });
                row.addView(sw, slp);
            }
            box.addView(row, rlp);
        }
        holder[0] = new AlertDialog.Builder(activity, AutoTopUpHelper.dialogTheme(activity))
                .setTitle(isEn ? "Pick color" : "Renk seç")
                .setView(box)
                .setNegativeButton(isEn ? "Close" : "Kapat", null)
                .show();
    }
}
