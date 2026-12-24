package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import fr.josselinonduty.snapchat.Prefs;

/** BC27 sticker preview confirmation + double-tap dispatch de-duplication. */
public final class StickerGuard {
    private StickerGuard() {}

    public static final class DispatchGate {
        private long lastDispatchAt = -1L;
        private int sends = 0;

        public boolean tryDispatch(long now, long debounceMs) {
            if (lastDispatchAt >= 0L && now - lastDispatchAt < debounceMs) return false;
            lastDispatchAt = now;
            sends++;
            return true;
        }
        public int sends() { return sends; }
        public void reset() { lastDispatchAt = -1L; }
    }

    public static String previewSummary(String recipient, String sticker) {
        String r = (recipient == null || recipient.trim().isEmpty()) ? "this chat" : recipient.trim();
        String s = (sticker == null || sticker.trim().isEmpty()) ? "selected sticker" : sticker.trim();
        return "Recipient: " + r + "\nSticker: " + s + "\nTap Send once to dispatch.";
    }

    public static void showConfig(final Activity a) {
        if (a == null) return;
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(28, 16, 28, 8);
        final CheckBox on = new CheckBox(a);
        on.setText(Loc.t("Preview sticker + recipient before sending"));
        on.setChecked(Prefs.getBool(Prefs.BC_STICKER_CONFIRM, false));
        box.addView(on);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Sticker confirmation (BC27)"))
                .setView(box)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setBool(Prefs.BC_STICKER_CONFIRM, on.isChecked());
                    Toast.makeText(a, Loc.t("Sticker confirmation ") + (on.isChecked() ? "on" : "off"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            DispatchGate g = new DispatchGate();
            boolean first = g.tryDispatch(1000L, 500L);
            boolean doubleTap = !g.tryDispatch(1100L, 500L) && !g.tryDispatch(1499L, 500L);
            boolean later = g.tryDispatch(1501L, 500L) && g.sends() == 2;
            boolean ok = first && doubleTap && later;
            sb.append((ok ? "PASS " : "FAIL ") + "sticker_double_tap_single_dispatch\n");
            if (ok) pass++; else fail++;

            String preview = previewSummary("Alice", "smiling star");
            boolean text = preview.contains("Recipient: Alice") && preview.contains("Sticker: smiling star")
                    && previewSummary("", "").contains("this chat");
            sb.append((text ? "PASS " : "FAIL ") + "sticker_preview_recipient_and_sticker\n");
            if (text) pass++; else fail++;

            boolean key = Prefs.BC_STICKER_CONFIRM.equals("bc_sticker_confirm");
            sb.append((key ? "PASS " : "FAIL ") + "sticker_pref_key_stable\n");
            if (key) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL sticker_guard_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
