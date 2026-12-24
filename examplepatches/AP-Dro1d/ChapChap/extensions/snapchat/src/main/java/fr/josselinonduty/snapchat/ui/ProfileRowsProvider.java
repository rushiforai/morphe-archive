package fr.josselinonduty.snapchat.ui;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.tools.FriendExtras;
import fr.josselinonduty.snapchat.tools.FriendNotesDialog;
import fr.josselinonduty.snapchat.tools.MessageVault;

/** Native profile rows: 4 toggles, ChapChap panel, private note, nickname/time, compact friend card. */
public final class ProfileRowsProvider {
    public static final int ROW_COUNT = 10;
    private static final String TAG_SUB = "snaptweaks_row_sub";
    private static final String[] TITLES = {
            "Snapchat+ badge", "Stealth mode", "Fake Snapscore", "Fake Snapstreak",
            "Open full ChapChap panel", "Private friend note", "Nickname & local time", "Friend card",
            "Read full bio", "Select bio text"
    };
    private static final String[] SUBS = {
            "Show the gold Snapchat+ badge on your profile",
            "Ghost reads, saves, typing and presence together",
            "Custom score shown on your own profile",
            "Custom Snapstreak count shown on your profile",
            "Open the full ChapChap control panel",
            "Add or edit a local note for this friend",
            "Private nickname and manual friend time zone",
            "Compact nickname, note and local time",
            "Open long bio at natural height with Show less",
            "Selectable bio text, line breaks preserved"
    };

    private ProfileRowsProvider() {}

    public static View createRowView(Context c, int index) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(BC.dp(c, 20f), BC.dp(c, 12f), BC.dp(c, 20f), BC.dp(c, 12f));
        // RecyclerView defaults unmeasured items to WRAP_CONTENT; pin MATCH_PARENT so the row spans
        // the full profile width on phones and tablets alike.
        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        root.setMinimumHeight(BC.dp(c, 64f));
        // Prefix-tagged so BioTools and other text scanners ignore injected ChapChap rows.
        root.setTag("snaptweaks_profile_row_" + index);

        if (index == 4) {
            TextView title = BC.text(c, Loc.t(TITLES[index]), 15.5f, BC.text(), true);
            root.addView(title, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            View open = NativeUi.button(c, Loc.t("Open"), false, true, () -> openPanel(c));
            root.addView(open, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), BC.dp(c, 8f), 0, 0, 0));
            root.setClickable(true);
            root.setBackground(BC.pressable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.08f)));
            root.setOnClickListener(v -> openPanel(c));
            return root;
        }

        if (index == 5) {
            LinearLayout col = new LinearLayout(c);
            col.setOrientation(LinearLayout.VERTICAL);
            col.addView(BC.text(c, Loc.t(TITLES[index]), 15.5f, BC.text(), true), BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView sub = BC.text(c, Loc.t(SUBS[index]), 12.5f, BC.dim(), false);
            sub.setTag(TAG_SUB);
            sub.setPadding(0, BC.dp(c, 2f), 0, 0);
            sub.setSingleLine(true);
            sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
            col.addView(sub, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(col, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            root.setClickable(true);
            root.setFocusable(true);
            root.setBackground(BC.pressable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.08f)));
            View edit = NativeUi.button(c, Loc.t("Edit"), false, true, () -> editNote(c));
            root.addView(edit, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), BC.dp(c, 8f), 0, 0, 0));
            root.setOnClickListener(v -> editNote(c));
            return root;
        }

        if (index >= 8) {
            LinearLayout col = new LinearLayout(c);
            col.setOrientation(LinearLayout.VERTICAL);
            col.addView(BC.text(c, Loc.t(TITLES[index]), 15.5f, BC.text(), true), BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView sub = BC.text(c, Loc.t(SUBS[index]), 12.5f, BC.dim(), false);
            sub.setTag(TAG_SUB);
            sub.setPadding(0, BC.dp(c, 2f), 0, 0);
            sub.setSingleLine(true);
            sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
            col.addView(sub, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(col, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            root.setClickable(true);
            root.setFocusable(true);
            root.setBackground(BC.pressable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.08f)));
            final boolean selectable = index == 9;
            root.setOnClickListener(v -> openBio(c, selectable));
            setRowShown(root, false);
            return root;
        }

        if (index >= 6) {
            LinearLayout col = new LinearLayout(c);
            col.setOrientation(LinearLayout.VERTICAL);
            col.addView(BC.text(c, Loc.t(TITLES[index]), 15.5f, BC.text(), true), BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView sub = BC.text(c, Loc.t(SUBS[index]), 12.5f, BC.dim(), false);
            sub.setTag(TAG_SUB);
            sub.setPadding(0, BC.dp(c, 2f), 0, 0);
            sub.setSingleLine(true);
            sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
            col.addView(sub, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(col, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            root.setClickable(true);
            root.setFocusable(true);
            root.setBackground(BC.pressable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.08f)));
            root.setOnClickListener(v -> editExtras(c));
            return root;
        }

        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(BC.text(c, Loc.t(TITLES[index]), 15.5f, BC.text(), true), BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView sub = BC.text(c, Loc.t(SUBS[index]), 12.5f, BC.dim(), false);
        sub.setPadding(0, BC.dp(c, 2f), 0, 0);
        col.addView(sub, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(col, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (index == 3) {
            // Visible fake-streak count badge: Snapchat's own profile has no streak pill model to
            // rewrite, so surface the Valdi override value right in the own-profile row until a
            // native streak pill is present (friend profiles already use Valdi ProfileStreakData).
            TextView streakBadge = BC.text(c, "", 12.5f, BC.text(), true);
            streakBadge.setTag("snaptweaks_row_streak_value");
            streakBadge.setPadding(BC.dp(c, 8f), BC.dp(c, 4f), BC.dp(c, 8f), BC.dp(c, 4f));
            streakBadge.setBackground(BC.round(BC.chip(), BC.dpf(c, 10f)));
            streakBadge.setVisibility(View.GONE);
            root.addView(streakBadge, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), BC.dp(c, 8f), 0, 0, 0));
        }
        ToggleView toggle = new ToggleView(c);
        toggle.setTag("snaptweaks_row_toggle");
        root.addView(toggle, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), BC.dp(c, 10f), 0, 0, 0));
        return root;
    }

    private static void openPanel(Context c) {
        try { ModOverlay.openPanel((Activity) c, "home"); } catch (Throwable ignored) {}
    }

    private static void editNote(Context c) {
        try {
            Activity a = c instanceof Activity ? (Activity) c : ModOverlay.getCurrentActivity();
            if (a != null) FriendNotesDialog.showForFriend(a, FriendNotesDialog.detectProfileName(a), null);
        } catch (Throwable ignored) {}
    }

    private static void openBio(Context c, boolean selectable) {
        try {
            Activity a = c instanceof Activity ? (Activity) c : ModOverlay.getCurrentActivity();
            if (a == null) return;
            String bio = fr.josselinonduty.snapchat.tools.BioTools.findBioText(a);
            if (bio.isEmpty()) {
                android.widget.Toast.makeText(a, Loc.t("No bio text visible on this profile"), android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            fr.josselinonduty.snapchat.tools.BioTools.showBioDialog(a, bio, selectable);
        } catch (Throwable ignored) {}
    }

    private static void editExtras(Context c) {
        try {
            Activity a = c instanceof Activity ? (Activity) c : ModOverlay.getCurrentActivity();
            if (a != null) FriendExtras.showConfig(a, FriendNotesDialog.detectProfileName(a), null);
        } catch (Throwable ignored) {}
    }

    /** Shows/hides a fixed adapter item; a GONE view still reserves measured height in some RecyclerViews. */
    private static void setRowShown(View root, boolean shown) {
        if (root == null) return;
        root.setVisibility(shown ? View.VISIBLE : View.GONE);
        ViewGroup.LayoutParams lp = root.getLayoutParams();
        if (lp == null) {
            lp = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        lp.height = shown ? ViewGroup.LayoutParams.WRAP_CONTENT : 0;
        root.setLayoutParams(lp);
    }

    public static void bindRowView(View root, int index) {
        if (root == null || index < 0 || index >= ROW_COUNT) return;
        if (index == 4) return;
        if (index >= 8) {
            TextView sub = findByTag(root, TAG_SUB);
            if (sub == null) return;
            String bio = "";
            try {
                Activity a = root.getContext() instanceof Activity
                        ? (Activity) root.getContext() : ModOverlay.getCurrentActivity();
                if (a != null) bio = fr.josselinonduty.snapchat.tools.BioTools.findBioText(a);
            } catch (Throwable ignored) {}
            if (bio.isEmpty()) {
                setRowShown(root, false);
            } else {
                setRowShown(root, true);
                String preview = bio.replace('\n', ' ');
                sub.setText(preview.length() > 90 ? preview.substring(0, 90) + Loc.t("\u2026") : preview);
            }
            return;
        }
        if (index >= 5) {
            TextView sub = findByTag(root, TAG_SUB);
            if (sub == null) return;
            String name = "";
            try {
                Activity a = root.getContext() instanceof Activity
                        ? (Activity) root.getContext() : ModOverlay.getCurrentActivity();
                if (a != null) name = FriendNotesDialog.detectProfileName(a);
            } catch (Throwable ignored) {}
            String conv = MessageVault.findConversationHex(name);
            if (index == 5) {
                String note = FriendNotesDialog.noteFor(conv, name);
                boolean enabled = Prefs.getBool(Prefs.FRIEND_NOTES, false);
                sub.setText(!enabled ? (note.isEmpty() ? Loc.t(SUBS[index]) : Loc.t("Hidden while Friend notes is off")) : (note.isEmpty() ? Loc.t(SUBS[index]) : note));
                return;
            }
            String nick = FriendExtras.nicknameFor(conv, name);
            String tz = FriendExtras.timezoneFor(conv, name);
            String tsum = FriendExtras.localTimeSummary(tz, System.currentTimeMillis());
            if (index == 6) {
                String line = FriendExtras.compactCard(nick, "", tsum);
                sub.setText(line.isEmpty() ? Loc.t(SUBS[index]) : line);
                setRowShown(root, true);
            } else {
                boolean enabled = Prefs.getBool(Prefs.FRIEND_NOTES, false);
                String note = enabled ? FriendNotesDialog.noteFor(conv, name) : "";
                String card = FriendExtras.compactCard(nick, note, tsum);
                if (card.isEmpty()) {
                    setRowShown(root, false);
                } else {
                    setRowShown(root, true);
                    sub.setText(card);
                }
            }
            return;
        }
        ToggleView toggle = findToggle(root);
        if (toggle == null) return;
        boolean on;
        if (index == 1) on = Prefs.isStealth();
        else if (index == 0) on = Prefs.getBool(Prefs.SNAPCHAT_PLUS_SPOOF, false);
        else if (index == 2) on = Prefs.getBool(Prefs.FAKE_SNAP_SCORE_ON, false);
        else on = Prefs.getBool(Prefs.FAKE_SNAPSTREAK_ON, false);
        toggle.setChecked(on);
        final int rowIndex = index;
        final TextView streakBadge = index == 3 ? findByTag(root, "snaptweaks_row_streak_value") : null;
        if (index == 3 && streakBadge != null) updateStreakBadge(streakBadge, on);
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            try {
                if (rowIndex == 1) Prefs.setStealth(isChecked);
                else if (rowIndex == 0) Prefs.setBool(Prefs.SNAPCHAT_PLUS_SPOOF, isChecked);
                else if (rowIndex == 2) Prefs.setBool(Prefs.FAKE_SNAP_SCORE_ON, isChecked);
                else if (rowIndex == 3) Prefs.setBool(Prefs.FAKE_SNAPSTREAK_ON, isChecked);
                if (rowIndex == 3 && streakBadge != null) updateStreakBadge(streakBadge, isChecked);
            } catch (Throwable ignored) {}
        });
    }

    private static void updateStreakBadge(TextView badge, boolean enabled) {
        if (badge == null) return;
        if (!enabled) {
            badge.setVisibility(View.GONE);
            return;
        }
        String val = fr.josselinonduty.snapchat.tools.ValdiFakeScore.displayStreak();
        badge.setText(val == null ? Loc.t("\uD83D\uDD25 Set value") : ("\uD83D\uDD25 " + val));
        badge.setContentDescription(val == null ? Loc.t("Fake Snapstreak not set") : ("Fake Snapstreak " + val));
        badge.setVisibility(View.VISIBLE);
    }

    private static TextView findByTag(View v, String tag) {
        if (v == null) return null;
        if (tag.equals(v.getTag())) return v instanceof TextView ? (TextView) v : null;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                TextView t = findByTag(g.getChildAt(i), tag);
                if (t != null) return t;
            }
        }
        return null;
    }

    private static ToggleView findToggle(View v) {
        if (v instanceof ToggleView) return (ToggleView) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                ToggleView t = findToggle(g.getChildAt(i));
                if (t != null) return t;
            }
        }
        return null;
    }
}
