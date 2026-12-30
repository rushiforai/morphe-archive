package app.southstar21.extension.shared.community;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.southstar21.extension.shared.settings.SystemColors;
import java.util.List;
import java.util.Locale;

import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Community's sheets and dialogs: the first-open notice, the account question, signing in,
 * your name and picture, sharing a build and reporting a theme. Every sheet is the menu's own
 * bottom sheet.
 */
final class Sheets {
    private final Ui ui;
    /** Runs when something changes that pages show: signed in or out, a theme shared. */
    private final Runnable changed;

    Sheets(Ui ui, Runnable changed) {
        this.ui = ui;
        this.changed = changed != null ? changed : () -> {
        };
    }

    // region Sheet frames

    /** A sheet's card, as the garage's: its rounded top, its handle, and a title if given. */
    LinearLayout sheetCard(String title) {
        LinearLayout content = new LinearLayout(ui.activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(ui.dp(18), ui.dp(8), ui.dp(18), ui.dp(18));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(ui.card);
        float r = ui.dp(34);
        shape.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        content.setBackground(shape);
        View handle = new View(ui.activity);
        handle.setBackground(ui.round(ui.p.off, ui.dp(3)));
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(ui.dp(36), ui.dp(5));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = ui.dp(16);
        content.addView(handle, handleLp);
        if (title != null) {
            TextView t = ui.text(title, 20, ui.text1, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(ui.dp(8), 0, ui.dp(8), 0);
            content.addView(t, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        return content;
    }

    Runnable present(View content, boolean typing, Runnable onDismiss) {
        return BottomSheet.present(ui.activity, content, ui.dark ? 0.45f : 0.3f, ui.dark, typing, onDismiss);
    }

    /** The sheets {@link #after} closed: a second tap while one slides out runs nothing again. */
    private final java.util.Set<Runnable> closed =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** Closes a sheet, then runs {@code next} once it's gone: a sheet never opens over one leaving. */
    void after(Runnable close, Runnable next) {
        if (!closed.add(close)) return;
        close.run();
        if (next != null) ui.activity.getWindow().getDecorView().postDelayed(next, 300);
    }

    LinearLayout.LayoutParams below(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = ui.dp(topDp);
        return lp;
    }

    LinearLayout.LayoutParams buttonBelow(int topDp) {
        LinearLayout.LayoutParams lp = ui.buttonLp(0);
        lp.topMargin = ui.dp(topDp);
        return lp;
    }

    TextView centeredNote(String value, float sp, int topDp) {
        TextView t = ui.text(value, sp, ui.text2, false);
        t.setGravity(Gravity.CENTER);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(ui.dp(8), ui.dp(topDp), ui.dp(8), 0);
        return t;
    }

    /** A link in words under a sheet's buttons: Not now, Cancel. */
    TextView textLink(String label, Runnable onClick) {
        TextView t = ui.text(label, 15, ui.ink, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(4));
        t.setOnClickListener(v -> onClick.run());
        app.southstar21.extension.shared.settings.Fluid.press(t, 0.96f, 0.96f);
        return t;
    }

    /** A question with two plain answers: {@code no} just closes, {@code yes} runs {@code then}. */
    void ask(String title, String message, String no, String yes, Runnable then) {
        LinearLayout card = sheetCard(title);
        card.addView(centeredNote(message, 14, 8));
        LinearLayout buttons = new LinearLayout(ui.activity);
        Runnable[] close = new Runnable[1];
        buttons.addView(ui.button(no, Ui.SECONDARY, () -> close[0].run()), ui.buttonLp(1));
        buttons.addView(new View(ui.activity), new LinearLayout.LayoutParams(ui.dp(10), 1));
        buttons.addView(ui.button(yes, Ui.PRIMARY, () -> after(close[0], then)), ui.buttonLp(1));
        card.addView(buttons, below(20));
        close[0] = present(card, false, null);
    }

    /** Are you sure: what happens, Cancel and the red button. {@code yes} runs once it's closed. */
    void confirm(String title, String message, String action, Runnable yes) {
        LinearLayout card = sheetCard(title);
        card.addView(centeredNote(message, 14, 8));
        LinearLayout buttons = new LinearLayout(ui.activity);
        Runnable[] close = new Runnable[1];
        buttons.addView(ui.button("Cancel", Ui.SECONDARY, () -> close[0].run()), ui.buttonLp(1));
        buttons.addView(new View(ui.activity), new LinearLayout.LayoutParams(ui.dp(10), 1));
        buttons.addView(ui.button(action, Ui.DESTRUCTIVE, () -> after(close[0], yes)), ui.buttonLp(1));
        card.addView(buttons, below(20));
        close[0] = present(card, false, null);
    }

    // endregion

    // region First open and the privacy policy

    /**
     * What Community is and what it sends, and the agreement to the privacy policy: nothing is
     * sent before Agree and continue. Once agreed, the same notice to read again, with Done.
     */
    void firstOpen(Runnable open) {
        boolean agreed = Api.consented();
        LinearLayout body = sheetCard(null);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.addView(tile(app.southstar21.extension.shared.settings.Icons.Glyph.COMMUNITY, Ui.PURPLE));
        LinearLayout titleRow = new LinearLayout(ui.activity);
        titleRow.setGravity(Gravity.CENTER);
        titleRow.setPadding(0, ui.dp(14), 0, 0);
        titleRow.addView(ui.text("Community", 22, ui.text1, true));
        TextView beta = app.southstar21.extension.shared.settings.Fluid.betaBadge(ui.activity, ui.p);
        LinearLayout.LayoutParams betaLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        betaLp.setMarginStart(ui.dp(8));
        titleRow.addView(beta, betaLp);
        body.addView(titleRow);
        body.addView(centeredNote("Glass themes made by other people. Try one on your bar, keep the ones you like.",
                15, 6));

        LinearLayout glance = ui.panel();
        glance.addView(ui.infoRow("nocam", ui.text1, CommunityApp.named("Your Instagram account is never used",
                "Your account in the %s app is never used"), ui.text1,
                "Never linked, read or sent.", null));
        glance.addView(ui.hairline(Ui.indent(true)));
        glance.addView(ui.infoRow("cloud", ui.text1, "Themes come from the southstar21 Patches server", ui.text1,
                "Adding one sends a random id made for this install, nothing about you.", null));
        glance.addView(ui.hairline(Ui.indent(true)));
        glance.addView(ui.infoRow("person", ui.text1, "An account is optional", ui.text1,
                "Only to share and rate, with Google or GitHub.", null));
        glance.addView(ui.hairline(Ui.indent(true)));
        glance.addView(ui.infoRow("code", ui.text1, "The server is open source", ui.text1,
                linked("Check what it keeps: its code on GitHub.", "its code on GitHub", null), () -> openUrl(Privacy.REPO)));
        body.addView(glance, below(16));

        Runnable[] close = new Runnable[1];
        Runnable agree = () -> {
            Api.consent();
            changed.run();
            if (open != null) open.run();
        };
        TextView terms = centeredNote("", 13, 14);
        terms.setText(Tr.t(agreed
                ? linked(since().isEmpty() ? "You agreed to the privacy policy." : Tr.f("You agreed to the privacy policy on %s.", since()), "privacy policy",
                () -> after(close[0], () -> policy(null)))
                : linked("Nothing is sent until you agree. By tapping Agree and continue you accept the privacy policy, "
                + "which covers bug reports and suggestions too: agreeing turns them on as well.",
                "privacy policy", () -> after(close[0], () -> policy(agree)))));
        terms.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
        terms.setHighlightColor(Color.TRANSPARENT);
        body.addView(terms);

        if (agreed) {
            body.addView(ui.button("Done", Ui.SECONDARY, () -> close[0].run()), buttonBelow(16));
        } else {
            LinearLayout buttons = new LinearLayout(ui.activity);
            buttons.addView(ui.button("Not now", Ui.SECONDARY, () -> close[0].run()), ui.buttonLp(1));
            buttons.addView(new View(ui.activity), new LinearLayout.LayoutParams(ui.dp(10), 1));
            buttons.addView(ui.button("Agree and continue", Ui.PRIMARY, () -> after(close[0], agree)),
                    ui.buttonLp(1.6f));
            body.addView(buttons, below(16));
        }
        close[0] = present(body, false, null);
    }

    /** Before anything is sent: the first-open notice, or what changed if an older policy was agreed to. */
    void agreeFirst(Runnable then) {
        if (Api.agreedToOlder()) policyChanged(then);
        else firstOpen(then);
    }

    /**
     * The privacy policy, from the patch: what the server keeps, and why, as rows. With {@code agree},
     * read before agreeing: Not now and Agree and continue, which agrees and runs it. Without, Done.
     */
    void policy(Runnable agree) {
        LinearLayout card = sheetCard(null);
        LinearLayout content = new LinearLayout(ui.activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.addView(tile(app.southstar21.extension.shared.settings.Icons.Glyph.SHIELD, ui.accent));
        TextView title = ui.text("Privacy", 24, ui.text1, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, ui.dp(12), 0, 0);
        content.addView(title);
        content.addView(centeredNote(Tr.f("Community, bug reports and suggestions, version %1$s, updated %2$s", Privacy.VERSION,
                Privacy.updated()), 14, 4));
        TextView intro = centeredNote("What the server at patches.southstar21.dev keeps, and why. It's part of "
                + "the app, so reading it sends nothing.", 14, 10);
        intro.setTextColor(ui.text1);
        content.addView(intro);
        content.addView(bothBox("One policy for all of it", Privacy.INTRO), below(14));
        content.addView(leaveCard(Privacy.LEAVE_HOW), below(10));
        // What the latest version added gets a New next to its heading.
        java.util.Set<String> fresh = new java.util.HashSet<>();
        for (String[] change : Privacy.changesSince(Privacy.VERSION - 1)) fresh.add(change[0]);
        for (Privacy.Section section : Privacy.SECTIONS) {
            View heading = ui.heading(section.title, null, null);
            if (fresh.contains(section.title) && heading instanceof LinearLayout) {
                LinearLayout h = (LinearLayout) heading;
                h.getChildAt(0).setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
                TextView pill = ui.pill("New", ui.accent);
                LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                pillLp.setMarginStart(ui.dp(8));
                h.addView(pill, pillLp);
            }
            content.addView(heading, fill());
            if (section.intro != null) content.addView(sheetNote(section.intro, 0, 10), fill());
            LinearLayout panel = ui.panel();
            for (int i = 0; i < section.items.length; i++) {
                Privacy.Item item = section.items[i];
                if (i > 0) panel.addView(ui.hairline(Ui.indent(true)));
                Runnable open = item.link != null ? () -> openUrl(item.link) : null;
                View end = null;
                LinearLayout row = ui.infoRow(item.icon, ui.text1, item.title, ui.text1, item.body, open);
                if (open != null) {
                    end = ui.iconView("external", ui.text3, 18);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18));
                    lp.gravity = Gravity.CENTER_VERTICAL;
                    lp.setMarginStart(ui.dp(8));
                    row.addView(end, lp);
                }
                panel.addView(row);
            }
            content.addView(panel, fill());
            if (section.outro != null) content.addView(sheetNote(section.outro, 10, 0), fill());
        }
        TextView github = centeredNote("", 13, 18);
        github.setText(Tr.t(linked("The same text is on GitHub.", "on GitHub", () -> openUrl(Privacy.ON_GITHUB))));
        github.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
        github.setHighlightColor(Color.TRANSPARENT);
        content.addView(github);

        android.widget.ScrollView scroll = new android.widget.ScrollView(ui.activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(content);
        int tall = Math.round(ui.activity.getResources().getDisplayMetrics().heightPixels * 0.66f);
        card.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, tall));

        Runnable[] close = new Runnable[1];
        if (agree == null) {
            card.addView(ui.button("Done", Ui.SECONDARY, () -> close[0].run()), buttonBelow(14));
        } else {
            LinearLayout buttons = new LinearLayout(ui.activity);
            buttons.addView(ui.button("Not now", Ui.SECONDARY, () -> close[0].run()), ui.buttonLp(1));
            buttons.addView(new View(ui.activity), new LinearLayout.LayoutParams(ui.dp(10), 1));
            buttons.addView(ui.button("Agree and continue", Ui.PRIMARY, () -> after(close[0], agree)),
                    ui.buttonLp(1.6f));
            card.addView(buttons, below(14));
        }
        close[0] = present(card, false, null);
    }

    /**
     * The policy changed since it was agreed to (board K3, second): what's new, the one agreement
     * for Community, bug reports and suggestions, how to leave, and Agree and continue (which runs {@code open}).
     * Not now sends nothing, the themes on the phone keep working.
     */
    void policyChanged(Runnable open) {
        LinearLayout card = sheetCard(null);
        LinearLayout body = new LinearLayout(ui.activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.addView(badge("shield", ui.accent, 60, 30));
        TextView title = ui.text("The privacy policy changed", 22, ui.text1, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, ui.dp(12), 0, 0);
        body.addView(title);
        int agreed = Api.agreedVersion();
        TextView lead = centeredNote(agreed == 1
                ? (since().isEmpty() ? Tr.t("You agreed to it for Community. It now covers bug reports too, so it asks again first.")
                : Tr.f("You agreed to it for Community on %s. It now covers bug reports too, so it asks again first.", since()))
                : (since().isEmpty() ? Tr.t("It changed since you agreed to it, so it asks again first.")
                : Tr.f("It changed since you agreed to it on %s, so it asks again first.", since())), 15, 6);
        lead.setTextColor(ui.text1);
        body.addView(lead);
        body.addView(bothBox("One agreement for all of it", CommunityApp.get().themes()
                ? "Agreeing keeps Community themes, bug reports and suggestions on. Not now turns them off until you agree; nothing is sent."
                : "Agreeing keeps bug reports and suggestions on. Not now turns them off until you agree; nothing is sent."), below(14));
        java.util.List<String[]> changes = Privacy.changesSince(agreed);
        if (!changes.isEmpty()) {
            body.addView(listLabel("What's new"), fill());
            LinearLayout list = ui.panel();
            for (int i = 0; i < changes.size(); i++) {
                if (i > 0) list.addView(ui.hairline(Ui.indent(true)));
                String[] c = changes.get(i);
                String icon = c[0].contains("GitHub") ? "at" : "plus";
                list.addView(ui.infoRow(icon, ui.ink, c[0], ui.text1, c.length > 1 ? c[1] : null, null));
            }
            body.addView(list, fill());
            if (agreed == 1) body.addView(sheetNote("Nothing else changed for themes.", 10, 0), fill());
        }
        body.addView(leaveCard(), below(12));
        Runnable[] close = new Runnable[1];
        Runnable agree = agreeAndThen(open);
        body.addView(textLink("Read the whole policy", () -> after(close[0], () -> policy(agree))));
        card.addView(capped(body, 0.7f), fill());
        card.addView(agreeButtons(close, agree), below(14));
        close[0] = present(card, false, null);
    }

    /** Before a report: its variant of the first-open notice, or what changed if an older policy was agreed to. */
    void agreeReports(Kind kind, Runnable then) {
        if (Api.agreedToOlder()) policyChanged(then);
        else reportFirstOpen(kind, then);
    }

    /**
     * Board K3: what a report is and what it sends, and that agreeing turns on Community too (one
     * policy, one agreement). Nothing is sent before Agree and continue, which runs {@code then}.
     */
    private void reportFirstOpen(Kind kind, Runnable then) {
        boolean bug = kind == Kind.BUG;
        LinearLayout card = sheetCard(null);
        LinearLayout body = new LinearLayout(ui.activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.addView(bug ? tile(app.southstar21.extension.shared.settings.Icons.Glyph.BUG, Ui.RED)
                : tile(app.southstar21.extension.shared.settings.Icons.Glyph.IDEA, Ui.ORANGE));
        TextView title = ui.text(bug ? "Report a bug" : "Suggest a feature", 24, ui.text1, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, ui.dp(12), 0, 0);
        body.addView(title);
        TextView lead = centeredNote(bug ? "Tell me what's broken. No account needed."
                : "Tell me what you'd like. No account needed.", 15, 6);
        lead.setTextColor(ui.text1);
        body.addView(lead);
        body.addView(bothBox(CommunityApp.get().themes() ? "Agreeing turns on Community too"
                : "One agreement for both", CommunityApp.get().themes() ? "Bug reports, suggestions and Community themes share one "
                + "privacy policy and one agreement. Agree, and you can send reports and browse, try and add themes. "
                + "All of it talks to the southstar21 Patches server." : "Bug reports and suggestions share one privacy policy "
                + "and one agreement. Both talk to the southstar21 Patches server."), below(14));
        LinearLayout glance = ui.panel();
        glance.addView(ui.infoRow("globe", ui.text1, bug ? "A report becomes a public issue on GitHub"
                : "A suggestion becomes a public issue on GitHub", ui.text1, bug
                ? "What you write, screenshots you add, and the phone details and settings you leave on. You see "
                + "all of it before it's sent."
                : "What you write, screenshots you add, and the app's version and the patches'. You see all of it before it's sent.", null));
        glance.addView(ui.hairline(Ui.indent(true)));
        glance.addView(ui.infoRow("nocam", ui.text1, CommunityApp.named("Your Instagram account is never used",
                "Your account in the %s app is never used"), ui.text1,
                "Never linked, read or sent.", null));
        glance.addView(ui.hairline(Ui.indent(true)));
        glance.addView(ui.infoRow("octocat", ui.text1, "Your name only if you want it", ui.text1,
                "Sign in with GitHub and turn on Mention me. Off by default.", null));
        body.addView(glance, below(10));
        body.addView(leaveCard(), below(10));
        Runnable[] close = new Runnable[1];
        Runnable agree = agreeAndThen(then);
        body.addView(textLink("Privacy policy", () -> after(close[0], () -> policy(agree))));
        card.addView(capped(body, 0.7f), fill());
        card.addView(agreeButtons(close, agree), below(14));
        close[0] = present(card, false, null);
    }

    private Runnable agreeAndThen(Runnable then) {
        return () -> {
            Api.consent();
            changed.run();
            if (then != null) then.run();
        };
    }

    /** Not now (nothing is sent) and Agree and continue. */
    private LinearLayout agreeButtons(Runnable[] close, Runnable agree) {
        LinearLayout buttons = new LinearLayout(ui.activity);
        buttons.addView(ui.button("Not now", Ui.SECONDARY, () -> {
            close[0].run();
            toast("Nothing was sent");
        }), ui.buttonLp(1));
        buttons.addView(new View(ui.activity), new LinearLayout.LayoutParams(ui.dp(10), 1));
        buttons.addView(ui.button("Agree and continue", Ui.PRIMARY, () -> after(close[0], agree)), ui.buttonLp(1.6f));
        return buttons;
    }

    /**
     * The one agreement for both, centered in a panel: the bug and Community tiles joined by a
     * grey plus, then what agreeing means.
     */
    LinearLayout bothBox(String title, String text) {
        LinearLayout box = ui.panel();
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(ui.dp(20), ui.dp(16), ui.dp(20), ui.dp(16));
        LinearLayout logos = new LinearLayout(ui.activity);
        // As wide as the panel: what's in it goes to the middle.
        logos.setGravity(Gravity.CENTER);
        ImageView bug = new ImageView(ui.activity);
        bug.setImageDrawable(CommunityIcons.tile(
                app.southstar21.extension.shared.settings.Icons.Glyph.BUG, Ui.RED, ui.density, 34));
        logos.addView(bug, new LinearLayout.LayoutParams(ui.dp(34), ui.dp(34)));
        ImageView plus = ui.iconView(Ui.PLUS_SMALL, ui.text3, 16);
        LinearLayout.LayoutParams plusLp = new LinearLayout.LayoutParams(ui.dp(16), ui.dp(16));
        plusLp.leftMargin = plusLp.rightMargin = ui.dp(8);
        logos.addView(plus, plusLp);
        ImageView people = new ImageView(ui.activity);
        people.setImageDrawable(CommunityIcons.tile(
                app.southstar21.extension.shared.settings.Icons.Glyph.COMMUNITY, Ui.PURPLE, ui.density, 34));
        logos.addView(people, new LinearLayout.LayoutParams(ui.dp(34), ui.dp(34)));
        box.addView(logos);
        TextView t = ui.text(title, 16, ui.text1, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, ui.dp(12), 0, 0);
        box.addView(t);
        TextView s = ui.text(text, 13, ui.text2, false);
        s.setGravity(Gravity.CENTER);
        s.setLineSpacing(0, 1.2f);
        s.setPadding(0, ui.dp(3), 0, 0);
        box.addView(s);
        return box;
    }

    /** Its own panel: you can always leave, and where. */
    LinearLayout leaveCard() {
        return leaveCard(Privacy.LEAVE_HOW);
    }

    LinearLayout leaveCard(String body) {
        LinearLayout card = ui.panel();
        card.addView(ui.infoRow("leave", ui.text1, "You can always leave", ui.text1, body, null));
        return card;
    }

    /** A line icon on a soft circle of its color, at the top of a sheet. */
    FrameLayout badge(String icon, int color, int sizeDp, int iconDp) {
        FrameLayout badge = new FrameLayout(ui.activity);
        badge.setBackground(ui.round((color & 0x00FFFFFF) | (ui.dark ? 0x33000000 : 0x24000000), ui.dp(sizeDp / 2f)));
        ImageView i = new ImageView(ui.activity);
        android.graphics.drawable.Drawable d = CommunityIcons.line(icon,
                ui.dark && color == ui.accent ? ui.ink : color, ui.density, iconDp, 1.8f);
        i.setImageDrawable(d != null ? d : ui.icon(icon, color));
        badge.addView(i, new FrameLayout.LayoutParams(ui.dp(iconDp), ui.dp(iconDp), Gravity.CENTER));
        badge.setLayoutParams(new LinearLayout.LayoutParams(ui.dp(sizeDp), ui.dp(sizeDp)));
        return badge;
    }

    /**
     * {@code content} in a scroller no taller than {@code fraction} of the screen: a sheet's
     * middle, so its buttons stay in reach on a small screen.
     */
    android.widget.ScrollView capped(View content, float fraction) {
        int max = Math.round(ui.activity.getResources().getDisplayMetrics().heightPixels * fraction);
        android.widget.ScrollView scroll = new android.widget.ScrollView(ui.activity) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                int h = View.MeasureSpec.getMode(heightSpec) == View.MeasureSpec.UNSPECIFIED ? max
                        : Math.min(max, View.MeasureSpec.getSize(heightSpec));
                super.onMeasure(widthSpec, View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(content);
        return scroll;
    }

    // endregion

    // region Danger zone

    /** Asks before stopping: what goes, what stays. {@code done} runs once it's stopped. */
    void stopUsing(Runnable done) {
        boolean signedIn = Api.account() != null;
        String reports = "The list of your bug reports on this phone. The reports stay on the server and GitHub; "
                + "delete them first if you want them gone.";
        String[][] goes = signedIn
                ? new String[][]{{"Your sign-in on this phone"}, {"Your agreement to the privacy policy"}, {reports}}
                : new String[][]{{"Your agreement to the privacy policy"}, {reports}};
        // Without themes nothing of Community is on this phone to stay.
        boolean themes = CommunityApp.get().themes();
        String[][] stays = !themes ? signedIn ? new String[][]{{"Your account on the server"}} : null
                : signedIn
                ? new String[][]{{"Themes you added, and your builds"},
                {"Your account and shared themes on the server. Delete them in Danger zone first if you want them gone."}}
                : new String[][]{{"Themes you added, and your builds"}};
        danger(CommunityIcons.line("stop", Ui.RED, ui.density, 28),
                "Stop using Community?", "Bug reports, suggestions and Community turn off. Nothing more is sent until you "
                        + "agree again.",
                "Goes", goes, "Stays", stays, null, "Stop using", () -> {
                    Api.withdraw();
                    changed.run();
                    toast("Community and bug reports are off. Nothing more is sent.");
                    if (done != null) done.run();
                });
    }

    /** Asks before deleting the account: what's deleted for good, what stays. */
    void deleteAccount(Runnable done) {
        Api.Account me = Api.account();
        if (me == null) return;
        danger(CommunityIcons.line("trash", Ui.RED, ui.density, 28),
                "Delete your account?", "This can't be undone.",
                "Deleted for good", new String[][]{{Tr.f("Your account, %s", me.handle)},
                        {"The themes you shared, and their ratings and adds"}, {"Your ratings of other themes"},
                        {"Your bug reports. Their issues on GitHub say “Removed by the reporter”; screenshots may stay."}},
                "Stays on this phone", new String[][]{{"Builds you saved, and themes you added from others"}},
                "They leave the backups within 14 days. You're signed out once it's done.", "Delete for good",
                () -> Api.deleteAccount((ok, error) -> {
                    toast(error != null ? error : "Your account is deleted");
                    changed.run();
                    if (done != null) done.run();
                }));
    }

    /** A sheet for something that can't be taken back: its red icon, what goes and stays, Cancel and the red button. */
    private void danger(android.graphics.drawable.Drawable icon, String title, String sub, String goesLabel,
                        String[][] goes, String staysLabel, String[][] stays, String note, String action,
                        Runnable yes) {
        LinearLayout card = sheetCard(null);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout badge = new FrameLayout(ui.activity);
        badge.setBackground(ui.round((Ui.RED & 0x00FFFFFF) | (ui.dark ? 0x33000000 : 0x24000000), ui.dp(28)));
        ImageView i = new ImageView(ui.activity);
        i.setImageDrawable(icon);
        badge.addView(i, new FrameLayout.LayoutParams(ui.dp(28), ui.dp(28), Gravity.CENTER));
        card.addView(badge, new LinearLayout.LayoutParams(ui.dp(56), ui.dp(56)));
        TextView t = ui.text(title, 21, ui.text1, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, ui.dp(12), 0, 0);
        card.addView(t);
        card.addView(centeredNote(sub, 14, 6));
        card.addView(listLabel(goesLabel), fill());
        card.addView(marks(goes, "stop", Ui.RED), fill());
        if (stays != null) {
            card.addView(listLabel(staysLabel), fill());
            card.addView(marks(stays, "tick", Ui.GREEN), fill());
        }
        if (note != null) card.addView(sheetNote(note, 12, 0), fill());
        LinearLayout buttons = new LinearLayout(ui.activity);
        Runnable[] close = new Runnable[1];
        buttons.addView(ui.button("Cancel", Ui.SECONDARY, () -> close[0].run()), ui.buttonLp(1));
        buttons.addView(new View(ui.activity), new LinearLayout.LayoutParams(ui.dp(10), 1));
        buttons.addView(ui.button(action, Ui.DESTRUCTIVE, () -> after(close[0], yes)), ui.buttonLp(1.4f));
        card.addView(buttons, below(18));
        close[0] = present(card, false, null);
    }

    TextView listLabel(String label) {
        TextView t = ui.text(label, 13, ui.text2, true);
        t.setPadding(ui.dp(14), ui.dp(16), ui.dp(14), ui.dp(6));
        return t;
    }

    /** Short lines, each after a small mark: what goes (a red stop) or stays (a green tick). */
    private LinearLayout marks(String[][] lines, String mark, int color) {
        LinearLayout panel = ui.panel();
        panel.setPadding(0, ui.dp(4), 0, ui.dp(4));
        for (String[] line : lines) {
            LinearLayout row = new LinearLayout(ui.activity);
            row.setPadding(ui.dp(16), ui.dp(8), ui.dp(16), ui.dp(8));
            ImageView m = ui.iconView(mark, color, 18);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18));
            lp.topMargin = ui.dp(1);
            row.addView(m, lp);
            TextView t = ui.text(line[0], 14, ui.text1, false);
            t.setLineSpacing(0, 1.2f);
            t.setPaddingRelative(ui.dp(12), 0, 0, 0);
            row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            panel.addView(row);
        }
        return panel;
    }

    // endregion

    // region Small parts

    /** A patch-style colored icon, 60dp, at the top of a sheet. */
    ImageView tile(app.southstar21.extension.shared.settings.Icons.Glyph glyph, int color) {
        ImageView icon = new ImageView(ui.activity);
        icon.setImageDrawable(CommunityIcons.tile(glyph, color, ui.density, 60));
        icon.setLayoutParams(new LinearLayout.LayoutParams(ui.dp(60), ui.dp(60)));
        return icon;
    }

    LinearLayout.LayoutParams fill() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** A quiet note in a sheet, lined up with the panels' words. */
    TextView sheetNote(String value, int topDp, int bottomDp) {
        TextView t = ui.text(value, 13, ui.text2, false);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(ui.dp(16), ui.dp(topDp), ui.dp(16), ui.dp(bottomDp));
        return t;
    }

    /** {@code text} with {@code part} in the accent, bold, and tappable if {@code onClick}. */
    CharSequence linked(String text, String part, Runnable onClick) {
        // Both in the menu's language: a translation keeps the linked words in its sentence.
        text = Tr.t(text);
        part = Tr.t(part);
        android.text.SpannableString s = new android.text.SpannableString(text);
        int at = text.indexOf(part);
        if (at < 0) return s;
        int end = at + part.length();
        s.setSpan(new android.text.style.ForegroundColorSpan(ui.ink), at, end, 0);
        s.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), at, end, 0);
        if (onClick != null) {
            s.setSpan(new android.text.style.ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    onClick.run();
                }

                @Override
                public void updateDrawState(android.text.TextPaint ds) {
                    ds.setColor(ui.ink);
                    ds.setUnderlineText(false);
                }
            }, at, end, 0);
        }
        return s;
    }

    /** "4 December 2026" in the menu's language, when it was agreed to, or "" if that isn't known. */
    static String since() {
        long at = Api.agreedAt();
        if (at <= 0) return "";
        // As the policy writes its own date: "7 December 2026".
        return new java.text.SimpleDateFormat("d MMMM yyyy", Tr.locale()).format(new java.util.Date(at));
    }

    // endregion

    // region The account question (board 23)

    /** Board 23: an account, or carry on without one. Asked once. */
    void accountQuestion() {
        Api.markAskedAboutAccount();
        LinearLayout body = sheetCard("Create an account?");
        body.addView(centeredNote(CommunityApp.named("With Google or GitHub. Your Instagram account is never used.",
                "With Google or GitHub. Your account in the %s app is never used."), 14, 6));
        LinearLayout perks = ui.panel();
        perks.setPadding(0, ui.dp(4), 0, ui.dp(4));
        String[][] items = {{"Rate themes", Ui.STAR_OUTLINE}, {"Share your own builds", Ui.SHARE},
                {"Your name on the leaderboards", Ui.TROPHY}};
        for (String[] item : items) {
            LinearLayout row = new LinearLayout(ui.activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPaddingRelative(ui.dp(18), ui.dp(10), ui.dp(16), ui.dp(10));
            row.addView(ui.iconView(item[1], ui.text1, 22));
            TextView t = ui.text(item[0], 15, ui.text1, true);
            t.setPaddingRelative(ui.dp(14), 0, 0, 0);
            row.addView(t);
            perks.addView(row);
        }
        body.addView(perks, below(16));
        Runnable[] close = new Runnable[1];
        View google = ui.iconButton("Continue with Google", ui.icon(Ui.GOOGLE, 0), Ui.OUTLINE,
                () -> after(close[0], () -> signInWith("google", null)));
        body.addView(google, buttonBelow(16));
        View github = ui.iconButton("Continue with GitHub", ui.icon(Ui.GITHUB, ui.dark ? SystemColors.INK_ON_LIGHT : Color.WHITE),
                Ui.BLACK, () -> after(close[0], () -> signInWith("github", null)));
        body.addView(github, buttonBelow(10));
        body.addView(textLink("Continue without an account", () -> close[0].run()));
        body.addView(centeredNote("You can still browse, try and add themes, but you'll miss the three above. "
                + "Sign in any time from Community's Profile.", 12, 4));
        close[0] = present(body, false, null);
    }

    // endregion

    // region Signing in (board 29)

    private Api.SignIn signing;

    /** Board 29: sign in to rate and share. {@code then} runs once signed in. */
    void signIn(String why, Runnable then) {
        signIn(why, then, null);
    }

    /** Like {@link #signIn(String, Runnable)}, going straight to {@code start}'s sign-in if given. */
    private void signIn(String why, Runnable then, String start) {
        LinearLayout card = sheetCard(null);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView heart = ui.avatar(4, 64);
        card.addView(heart);
        TextView title = ui.text(why != null ? why : "Sign in to rate and share", 20, ui.text1, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, ui.dp(14), 0, 0);
        card.addView(title);
        card.addView(centeredNote(CommunityApp.named("Your browser opens to sign in, then come back here. "
                + "Your Instagram account is never used.", "Your browser opens to sign in, then come back here. "
                + "Your account in the %s app is never used."), 14, 6));
        LinearLayout buttons = new LinearLayout(ui.activity);
        buttons.setOrientation(LinearLayout.VERTICAL);
        card.addView(buttons, below(14));
        TextView waiting = centeredNote("", 15, 18);
        waiting.setVisibility(View.GONE);
        card.addView(waiting);
        TextView cancel = textLink("Cancel", () -> {
        });
        cancel.setVisibility(View.GONE);
        card.addView(cancel);
        card.addView(centeredNote("You pick your name and picture here, not from Google or GitHub.", 13, 16));

        Runnable[] close = new Runnable[1];
        Runnable stopWaiting = () -> {
            if (signing != null) signing.cancel();
            signing = null;
            waiting.setVisibility(View.GONE);
            cancel.setVisibility(View.GONE);
            buttons.setVisibility(View.VISIBLE);
        };
        String[] providers = {"google", "github"};
        Runnable[] starts = new Runnable[providers.length];
        for (int i = 0; i < providers.length; i++) {
            String provider = providers[i];
            boolean google = "google".equals(provider);
            starts[i] = () -> {
                        buttons.setVisibility(View.GONE);
                        waiting.setText(CommunityApp.named("Finish signing in with %s in your browser, then come back to Instagram.",
                                "Finish signing in with %1$s in your browser, then come back to the %2$s app.",
                                google ? "Google" : "GitHub"));
                        waiting.setVisibility(View.VISIBLE);
                        cancel.setVisibility(View.VISIBLE);
                        signing = Api.signIn(ui.activity, provider, (isNew, error) -> {
                            signing = null;
                            if (error != null) {
                                stopWaiting.run();
                                if (!error.isEmpty()) toast(error);
                                return;
                            }
                            close[0].run();
                            changed.run();
                            Runnable after = then != null ? then : () -> {
                            };
                            if (Boolean.TRUE.equals(isNew)) {
                                ui.activity.getWindow().getDecorView().postDelayed(() -> profile(true, after), 350);
                            } else {
                                toast(Tr.f("Signed in as %s", handleOf(Api.account())));
                                after.run();
                            }
                        });
                    };
            View b = ui.iconButton(google ? "Continue with Google" : "Continue with GitHub",
                    google ? ui.icon(Ui.GOOGLE, 0) : ui.icon(Ui.GITHUB, ui.dark ? SystemColors.INK_ON_LIGHT : Color.WHITE),
                    google ? Ui.OUTLINE : Ui.BLACK, starts[i]);
            buttons.addView(b, buttonBelow(i == 0 ? 0 : 10));
        }
        cancel.setOnClickListener(v -> stopWaiting.run());
        close[0] = present(card, false, () -> {
            if (signing != null) signing.cancel();
            signing = null;
        });
        for (int i = 0; i < providers.length; i++) {
            if (providers[i].equals(start)) starts[i].run();
        }
    }

    /** Straight to signing in with GitHub, for Mention me on a bug report. */
    void signInWithGitHub(Runnable then) {
        signIn("Sign in with GitHub", then, "github");
    }

    /** Straight to a provider's sign-in (from board 23), with board 29's sheet showing the wait. */
    private void signInWith(String provider, Runnable then) {
        signIn(null, then, provider);
    }

    private static String handleOf(Api.Account a) {
        return a != null ? a.handle : "";
    }

    // endregion

    // region Your name and picture

    /** Pick a handle and one of the avatars: right after signing up ({@code first}), or from Profile. */
    void profile(boolean first, Runnable then) {
        Api.Account me = Api.account();
        if (me == null) return;
        LinearLayout card = sheetCard(first ? "Your name and picture" : "Edit profile");
        TextView about = centeredNote(first ? "Shown on the themes you share. You can change them any time."
                : "Shown on the themes you share.", 14, 6);
        card.addView(about);
        int[] chosen = {me.avatar};
        ImageView big = ui.avatar(me.avatar, 72);
        LinearLayout.LayoutParams bigLp = new LinearLayout.LayoutParams(ui.dp(72), ui.dp(72));
        bigLp.gravity = Gravity.CENTER_HORIZONTAL;
        bigLp.topMargin = ui.dp(14);
        card.addView(big, bigLp);

        GridLayout grid = new GridLayout(ui.activity);
        grid.setColumnCount(6);
        View[] cells = new View[Avatars.COUNT];
        View[] taps = new View[Avatars.COUNT];
        for (int i = 0; i < Avatars.COUNT; i++) {
            FrameLayout cell = new FrameLayout(ui.activity);
            cell.setContentDescription(Tr.f("Picture %s", i + 1));
            cell.setSelected(i == me.avatar);
            taps[i] = cell;
            // The ring goes on a square around the picture: the cell is as wide as its column.
            FrameLayout square = new FrameLayout(ui.activity);
            ImageView a = new ImageView(ui.activity);
            a.setImageDrawable(Avatars.drawable(i));
            square.addView(a, new FrameLayout.LayoutParams(ui.dp(36), ui.dp(36), Gravity.CENTER));
            cell.addView(square, new FrameLayout.LayoutParams(ui.dp(46), ui.dp(46), Gravity.CENTER));
            int index = i;
            cell.setOnClickListener(v -> {
                chosen[0] = index;
                big.setImageDrawable(Avatars.drawable(index));
                for (int k = 0; k < cells.length; k++) {
                    cells[k].setBackground(k == index ? ring() : null);
                    taps[k].setSelected(k == index);
                }
            });
            square.setBackground(i == me.avatar ? ring() : null);
            cells[i] = square;
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(GridLayout.spec(i / 6, 1f), GridLayout.spec(i % 6, 1f));
            lp.width = 0;
            lp.height = ui.dp(46);
            grid.addView(cell, lp);
        }
        card.addView(grid, below(12));

        EditText name = ui.field("Your name");
        // With the keyboard up the sheet is too tall for the screen: the big picture and the note
        // step aside while you type, the grid still shows which picture is picked.
        boolean[] typingName = {false};
        card.getViewTreeObserver().addOnPreDrawListener(() -> {
            boolean now;
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsets insets = card.getRootWindowInsets();
                now = insets != null && insets.isVisible(android.view.WindowInsets.Type.ime());
            } else {
                now = name.hasFocus();
            }
            if (now == typingName[0]) return true;
            typingName[0] = now;
            big.setVisibility(now ? View.GONE : View.VISIBLE);
            about.setVisibility(now ? View.GONE : View.VISIBLE);
            return false;
        });
        name.setText(me.handle);
        name.setSelection(name.getText().length());
        name.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(48));
        nameLp.topMargin = ui.dp(14);
        card.addView(name, nameLp);
        TextView error = ui.text("", 13, Ui.RED, false);
        error.setPadding(ui.dp(18), ui.dp(8), ui.dp(18), 0);
        error.setVisibility(View.GONE);
        card.addView(error);
        TextView hint = ui.text("3 to 24 lowercase letters, numbers, dots or underscores.", 13, ui.text2, false);
        hint.setPadding(ui.dp(18), ui.dp(8), ui.dp(18), 0);
        card.addView(hint);
        // Only what a handle may hold: lowercase as you type.
        name.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String clean = s.toString().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.]", "");
                if (clean.length() > 24) clean = clean.substring(0, 24);
                if (!clean.equals(s.toString())) {
                    name.setText(clean);
                    name.setSelection(clean.length());
                }
                error.setVisibility(View.GONE);
            }
        });

        Runnable[] close = new Runnable[1];
        TextView save = ui.button("Save", Ui.PRIMARY, null);
        save.setOnClickListener(v -> {
            String handle = name.getText().toString();
            if (handle.length() < 3) {
                error.setText(Tr.t("At least 3 characters."));
                error.setVisibility(View.VISIBLE);
                return;
            }
            save.setEnabled(false);
            save.setAlpha(0.6f);
            Api.updateProfile(handle, chosen[0], (account, err) -> {
                save.setEnabled(true);
                save.setAlpha(1f);
                if (err != null) {
                    error.setText(Tr.t(err));
                    error.setVisibility(View.VISIBLE);
                    return;
                }
                hideKeyboard(name);
                close[0].run();
                changed.run();
                if (then != null) then.run();
            });
        });
        name.setImeOptions(EditorInfo.IME_ACTION_DONE);
        name.setOnEditorActionListener((v, action, event) -> {
            save.performClick();
            return true;
        });
        card.addView(save, buttonBelow(16));
        if (first) {
            TextView later = textLink(Tr.f("Keep %s for now", me.handle), () -> {
                hideKeyboard(name);
                close[0].run();
                if (then != null) then.run();
            });
            card.addView(later);
        }
        close[0] = present(card, false, null);
    }

    private GradientDrawable ring() {
        GradientDrawable r = new GradientDrawable();
        r.setShape(GradientDrawable.OVAL);
        r.setStroke(ui.dp(2), ui.accent);
        r.setColor(Color.TRANSPARENT);
        r.setSize(ui.dp(44), ui.dp(44));
        return r;
    }

    // endregion

    // region Sharing (board 28)

    /** Pick what to share: the look on your bar now, or one of your saved builds. */
    void pickBuild() {
        CommunityApp.Looks looks = CommunityApp.get().looks();
        List<String[]> builds = new java.util.ArrayList<>(looks.saved());
        // Your bar first, under its saved name if it's one of them: nothing to save before sharing.
        String bar = looks.canonical(looks.barCode());
        String[] onBar = null;
        for (String[] b : builds) {
            if (b[1].equals(bar)) onBar = b;
        }
        if (onBar != null) builds.remove(onBar);
        else if (bar != null) onBar = new String[]{"My bar", bar};
        if (onBar != null) builds.add(0, onBar);
        if (builds.isEmpty()) {
            toast("Nothing to share yet. Save a build in the Glass garage first.");
            return;
        }

        LinearLayout card = sheetCard("Share a build");
        card.addView(centeredNote("Your bar as it is, or one of the builds you saved in the garage.", 14, 6));
        LinearLayout list = ui.panel();
        android.widget.ScrollView scroll = new android.widget.ScrollView(ui.activity);
        scroll.addView(list);
        Runnable[] close = new Runnable[1];
        for (int i = 0; i < builds.size(); i++) {
            String[] b = builds.get(i);
            if (i > 0) list.addView(ui.hairline(20 + 72 + 12));
            LinearLayout row = ui.row(60);
            View picture = still(looks, b[1], 10);
            if (picture != null) row.addView(picture, new LinearLayout.LayoutParams(ui.dp(72), ui.dp(42)));
            LinearLayout words = new LinearLayout(ui.activity);
            words.setOrientation(LinearLayout.VERTICAL);
            words.setPaddingRelative(ui.dp(12), 0, 0, 0);
            words.addView(ui.line(b[0], 16, ui.text1, true));
            if (b == onBar) {
                TextView sub = ui.line("On your bar now", 13, ui.text2, false);
                sub.setPadding(0, ui.dp(3), 0, 0);
                words.addView(sub);
            }
            row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(ui.chevron());
            row.setOnClickListener(v -> after(close[0], () -> share(b[0], b[1])));
            list.addView(row);
        }
        int rows = Math.min(builds.size(), 5);
        scroll.setVerticalScrollBarEnabled(false);
        card.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(61 * rows)));
        ((LinearLayout.LayoutParams) scroll.getLayoutParams()).topMargin = ui.dp(14);
        close[0] = present(card, false, null);
    }

    private View still(CommunityApp.Looks looks, String code, int cornerDp) {
        CommunityApp.Stage stage = looks.stage(ui.activity, code, ui.dp(cornerDp), false);
        return stage != null ? stage.view() : null;
    }

    /** Board 28: a build, named, sent for review. Signs in first if needed. */
    void share(String buildName, String code) {
        if (Boolean.FALSE.equals(Api.themesTaken())) {
            toast(Api.THEMES_NOT_YET);
            return;
        }
        if (!Api.consented()) {
            agreeFirst(() -> share(buildName, code));
            return;
        }
        if (Api.account() == null) {
            signIn("Sign in to share", () -> share(buildName, code));
            return;
        }
        CommunityApp.Looks looks = CommunityApp.get().looks();
        String canonical = looks.canonical(code);
        if (canonical == null) {
            toast(looks.problem(code));
            return;
        }
        LinearLayout card = sheetCard("Share to Community");
        View picture = still(looks, canonical, 20);
        if (picture != null) {
            LinearLayout.LayoutParams lp = below(16);
            lp.height = ui.dp(150);
            card.addView(picture, lp);
        }
        TextView label = ui.text("Name", 14, ui.text2, false);
        label.setTypeface(app.southstar21.extension.shared.settings.Fluid.MEDIUM);
        label.setPaddingRelative(ui.dp(18), ui.dp(18), 0, ui.dp(8));
        card.addView(label);
        EditText name = ui.field("Name your theme");
        name.setText(buildName);
        name.setSelection(name.getText().length());
        name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(40)});
        card.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(48)));
        TextView note = ui.text(CommunityApp.named("I look at every theme before it's public, usually within a day. Your name (%s) shows on it; "
                + "nothing from Instagram does.", "I look at every theme before it's public, usually within a day. Your name (%1$s) "
                + "shows on it; nothing from your account in the %2$s app does.", handleOf(Api.account())), 13, ui.text2, false);
        note.setLineSpacing(0, 1.15f);
        note.setPadding(ui.dp(18), ui.dp(10), ui.dp(18), 0);
        card.addView(note);
        TextView error = ui.text("", 13, Ui.RED, false);
        error.setPadding(ui.dp(18), ui.dp(8), ui.dp(18), 0);
        error.setVisibility(View.GONE);
        card.addView(error);
        Runnable[] close = new Runnable[1];
        TextView send = ui.button("Send for review", Ui.PRIMARY, null);
        send.setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            if (n.isEmpty()) {
                error.setText(Tr.t("Give your theme a name."));
                error.setVisibility(View.VISIBLE);
                return;
            }
            send.setEnabled(false);
            send.setAlpha(0.6f);
            Api.share(n, canonical, (theme, err) -> {
                send.setEnabled(true);
                send.setAlpha(1f);
                if (err != null) {
                    error.setText(Tr.t(err));
                    error.setVisibility(View.VISIBLE);
                    return;
                }
                hideKeyboard(name);
                close[0].run();
                changed.run();
                toast("Sent. You'll see in Profile when it goes live.");
            });
        });
        card.addView(send, buttonBelow(16));
        close[0] = present(card, false, null);
    }

    // endregion

    // region Reporting

    void report(Api.Theme theme) {
        LinearLayout card = sheetCard("Report " + theme.name);
        card.addView(centeredNote("I look at every report. What's wrong with it?", 14, 6));
        LinearLayout list = ui.panel();
        String[] reasons = {"It copies someone else's theme", "Its name is offensive", "It's broken or looks wrong",
                "Something else"};
        Runnable[] close = new Runnable[1];
        // One report at a time: the rows wait, dimmed, for the answer.
        boolean[] sending = {false};
        for (int i = 0; i < reasons.length; i++) {
            if (i > 0) list.addView(ui.hairline(20));
            LinearLayout row = ui.row(52);
            row.addView(ui.line(reasons[i], 16, ui.text1, true));
            String reason = reasons[i];
            row.setOnClickListener(v -> {
                if (sending[0]) return;
                sending[0] = true;
                list.setAlpha(0.5f);
                Api.report(theme.id, reason, (ok, err) -> {
                    sending[0] = false;
                    list.setAlpha(1f);
                    close[0].run();
                    toast(err != null ? err : "Thanks. I'll take a look.");
                });
            });
            list.addView(row);
        }
        card.addView(list, below(14));
        close[0] = present(card, false, null);
    }

    // endregion

    void toast(String message) {
        if (message == null || message.isEmpty()) return;
        Toast.makeText(ui.activity, Tr.t(message), Toast.LENGTH_SHORT).show();
    }

    void openUrl(String url) {
        try {
            ui.activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception ignored) {
        }
    }

    void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) ui.activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
