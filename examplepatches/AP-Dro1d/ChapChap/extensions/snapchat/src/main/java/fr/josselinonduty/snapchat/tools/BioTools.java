package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * BC36 expanded bio + BC37 selectable bio text. Collects visible long profile text from the
 * active profile view tree, offers a natural-height reader with Show less/Show more, and a native
 * selectable mode preserving line breaks without copying adjacent private profile labels.
 */
public final class BioTools {
    private BioTools() {}

    public static String cleanBio(String raw) {
        if (raw == null) return "";
        String s = raw.replace("\r\n", "\n").replace('\r', '\n').trim();
        s = s.replaceAll("[ \\t]+\\n", "\n");
        s = s.replaceAll("\\n{3,}", "\n\n");
        return s;
    }

    public static boolean isLongBio(String raw, int thresholdChars) {
        String s = cleanBio(raw);
        if (s.isEmpty()) return false;
        int lines = s.split("\n", -1).length;
        return s.length() >= Math.max(1, thresholdChars) || lines >= 3;
    }

    /** Selection slice clamped to the bio only; preserves line breaks and never takes adjacent labels. */
    public static String selectedSlice(String raw, int start, int end) {
        String s = cleanBio(raw);
        int a = Math.max(0, Math.min(s.length(), Math.min(start, end)));
        int b = Math.max(0, Math.min(s.length(), Math.max(start, end)));
        return s.substring(a, b);
    }

    public static String pickLongest(List<String> candidates) {
        String best = "";
        if (candidates == null) return best;
        for (String t : candidates) {
            String c = cleanBio(t);
            if (c.length() < 48) continue;
            if (!c.contains(" ")) continue;
            if (c.length() > best.length()) best = c;
        }
        return best;
    }

    private static void collectText(View v, List<String> out, int depth) {
        if (v == null || depth > 36) return;
        try {
            if (v.getVisibility() != View.VISIBLE) return;
            Object tag = v.getTag();
            if (tag instanceof String && ((String) tag).startsWith("snaptweaks_")) return;
            if (v instanceof TextView && !(v instanceof Button) && !(v instanceof android.widget.EditText)) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.length() >= 32) out.add(cs.toString());
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                int n = Math.min(g.getChildCount(), 120);
                for (int i = 0; i < n; i++) collectText(g.getChildAt(i), out, depth + 1);
            }
        } catch (Throwable ignored) {
        }
    }

    public static String findBioText(Activity a) {
        if (a == null || a.getWindow() == null) return "";
        try {
            List<String> candidates = new ArrayList<>();
            collectText(a.getWindow().getDecorView(), candidates, 0);
            return pickLongest(candidates);
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void showBioDialog(final Activity a, String raw, final boolean selectable) {
        if (a == null) return;
        final String text = cleanBio(raw);
        if (text.isEmpty()) return;
        final TextView body = new TextView(a);
        body.setText(text);
        body.setTextSize(14.5f);
        body.setLineSpacing(4f, 1.12f);
        body.setTextIsSelectable(selectable);
        body.setEllipsize(TextUtils.TruncateAt.END);
        body.setMaxLines(Integer.MAX_VALUE);
        body.setPadding(28, 18, 28, 18);
        ScrollView scroll = new ScrollView(a);
        scroll.addView(body, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.round(380f * a.getResources().getDisplayMetrics().density)));
        final AlertDialog dialog = new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(selectable ? Loc.t("Select bio text") : Loc.t("Expanded bio"))
                .setView(box)
                .setPositiveButton(Loc.t("Show less"), null)
                .setNegativeButton(Loc.t("Close"), null)
                .create();
        dialog.show();
        final boolean[] collapsed = {false};
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            collapsed[0] = !collapsed[0];
            body.setMaxLines(collapsed[0] ? 2 : Integer.MAX_VALUE);
            body.setEllipsize(collapsed[0] ? TextUtils.TruncateAt.END : null);
            ((Button) v).setText(collapsed[0] ? Loc.t("Show more") : Loc.t("Show less"));
        });
    }

    public static void showSample(Activity a) {
        if (a == null) return;
        String sample = "Coffee first, then adventures.\nCollecting postcards from every city I visit.\nAsk me about the best trail snacks and the worst karaoke songs.\nLine four stays visible at natural height with Show less available.";
        showBioDialog(a, sample, true);
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            String cleaned = cleanBio("  Line one\r\n\r\n\r\n\r\nLine two   \r\nline three  ");
            boolean cleanOk = "Line one\n\nLine two\nline three".equals(cleaned);
            sb.append((cleanOk ? "PASS " : "FAIL ") + "bio_clean_preserves_line_breaks\n");
            if (cleanOk) pass++; else fail++;

            boolean longOk = isLongBio("Short bio\nline two\nline three", 80) && !isLongBio("Short bio", 80)
                    && isLongBio("A".repeat(90), 80);
            sb.append((longOk ? "PASS " : "FAIL ") + "bio_long_detection_natural_height\n");
            if (longOk) pass++; else fail++;

            String multi = "First line\nSecond line\nThird line";
            boolean selOk = "First line\nSecond".equals(selectedSlice(multi, 0, 17))
                    && "".equals(selectedSlice(multi, 999, 1000)) && selectedSlice(multi, 5, 0).length() == 5;
            sb.append((selOk ? "PASS " : "FAIL ") + "bio_selection_clamped_preserves_newlines\n");
            if (selOk) pass++; else fail++;

            List<String> candidates = new ArrayList<>();
            candidates.add("Short label");
            candidates.add("This is a longer visible profile bio with enough words to qualify for expansion.");
            candidates.add("Another shorter text");
            String longest = pickLongest(candidates);
            boolean pickOk = longest.startsWith("This is a longer visible profile bio") && "".equals(pickLongest(new ArrayList<>()));
            sb.append((pickOk ? "PASS " : "FAIL ") + "bio_pick_longest_candidate\n");
            if (pickOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL bio_tools_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
