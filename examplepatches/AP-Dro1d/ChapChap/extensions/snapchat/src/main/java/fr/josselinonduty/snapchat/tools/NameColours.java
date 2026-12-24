package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

import fr.josselinonduty.snapchat.ui.BC;

/** BC38 stable readable per-person name colours for AMOLED; order-independent hash pick. */
public final class NameColours {
    private NameColours() {}

    public static final int BACKGROUND = 0xFF0B0D13;
    public static final int[] PALETTE = {
            0xFFFFD54F, 0xFF7FD7FF, 0xFFFF9E80, 0xFFA5D6A7,
            0xFFCE93D8, 0xFFF48FB1, 0xFF90CAF9, 0xFFFFCC80
    };

    public static int colorFor(String name) {
        String key = name == null ? "" : name.trim().toLowerCase(Locale.US);
        if (key.isEmpty()) return PALETTE[0];
        int h = 0;
        for (int i = 0; i < key.length(); i++) h = 31 * h + key.charAt(i);
        int idx = Math.floorMod(h, PALETTE.length);
        return PALETTE[idx];
    }

    /** WCAG relative luminance contrast ratio against BACKGROUND. */
    public static double contrastRatio(int color) {
        double l1 = relativeLuminance(color);
        double l2 = relativeLuminance(BACKGROUND);
        double hi = Math.max(l1, l2), lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    public static double relativeLuminance(int color) {
        double r = channel((color >> 16) & 0xff);
        double g = channel((color >> 8) & 0xff);
        double b = channel(color & 0xff);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double channel(int c) {
        double s = c / 255.0;
        return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }

    public static void showPreview(Activity a) {
        if (a == null) return;
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(BACKGROUND);
        box.setPadding(28, 18, 28, 18);
        String[] names = {"Alice", "Bob", "Charlie", "Diana", "Eve", "Farah", "Group Member", "Alice"};
        for (String n : names) {
            TextView tv = new TextView(a);
            tv.setText(n);
            tv.setTextSize(15f);
            tv.setTextColor(colorFor(n));
            tv.setPadding(0, 8, 0, 8);
            box.addView(tv);
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Stable name colours (BC38)"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            boolean stable = colorFor("Alice") == colorFor("alice") && colorFor("Alice") == colorFor("  ALICE  ")
                    && colorFor("Alice") != 0;
            sb.append((stable ? "PASS " : "FAIL ") + "name_colour_stable_case_trim\n");
            if (stable) pass++; else fail++;

            boolean paletteOk = PALETTE.length == 8;
            int alice = colorFor("Alice"), bob = colorFor("Bob");
            boolean independent = alice == colorFor("Alice") && bob == colorFor("Bob");
            sb.append((paletteOk && independent ? "PASS " : "FAIL ") + "name_colour_order_independent_palette\n");
            if (paletteOk && independent) pass++; else fail++;

            boolean contrastOk = true;
            double min = 99;
            for (int c : PALETTE) {
                double cr = contrastRatio(c);
                if (cr < 4.5) contrastOk = false;
                if (cr < min) min = cr;
            }
            boolean readable = contrastOk && contrastRatio(0xFFFFFFFF) > 4.5 && contrastRatio(0xFF000000) < 4.5;
            sb.append((readable ? "PASS " : "FAIL ") + "name_colour_amoled_contrast\n");
            if (readable) pass++; else fail++;

            boolean fallback = colorFor(null) == PALETTE[0] && colorFor("") == PALETTE[0];
            sb.append((fallback ? "PASS " : "FAIL ") + "name_colour_empty_fallback\n");
            if (fallback) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL name_colour_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
