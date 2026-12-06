package app.southstar21.extension.instagram.community;

import java.util.ArrayList;
import java.util.List;

/**
 * The privacy policy of Community themes and bug reports, in the app: the same as PRIVACY.md in the
 * server's repo, as rows of what's kept and why. It ships with the patch, so reading it sends nothing.
 */
final class Privacy {
    /**
     * The policy's version. Raise it, and add what changed to {@link #CHANGES}, whenever its words
     * change: everyone who agreed to an older one is asked again before anything more is sent.
     */
    static final int VERSION = 2;
    static final String UPDATED = "7 December 2026";

    /**
     * One policy and one agreement for both: what agreeing turns on, and how to take it back. Shown
     * above the sections, with {@link #LEAVE}.
     */
    static final String INTRO = "One policy and one agreement for Community themes and bug reports. Agreeing "
            + "turns on both; Stop using Community, in your Profile tab, takes the agreement back and turns off both.";
    static final String LEAVE = "You can always leave: turn off bug reports and Community whenever you like, in "
            + "your Profile tab. Nothing more is sent after that. Have an account? Delete it there too, with "
            + "everything you shared.";

    static final String REPO = "https://github.com/southstar21dev/southstar21-patches-community";
    static final String ON_GITHUB = REPO + "/blob/main/PRIVACY.md";
    static final String CONTACT = "support@southstar21.dev";

    private Privacy() {
    }

    /** A row: its line icon, what, why, and what tapping it opens (a link, or null). */
    static final class Item {
        final String icon, title, body, link;

        Item(String icon, String title, String body) {
            this(icon, title, body, null);
        }

        Item(String icon, String title, String body, String link) {
            this.icon = icon;
            this.title = title;
            this.body = body;
            this.link = link;
        }
    }

    /** A heading, a line under it if any, its rows, and a note after them if any. */
    static final class Section {
        final String title, intro, outro;
        final Item[] items;

        Section(String title, String intro, String outro, Item... items) {
            this.title = title;
            this.intro = intro;
            this.outro = outro;
            this.items = items;
        }
    }

    /** The short version, first on the policy and on the first-open notice. */
    static final Item[] GLANCE = {
            new Item("nocam", "Your Instagram account is never used", "Never linked, read or sent."),
            new Item("lock", "Nothing is sent until you agree",
                    "Before that, neither Community nor bug reports contact the server at all."),
            new Item("trash", "Delete everything at once",
                    "Your account, the themes you shared, your ratings and your bug reports, from your Profile tab."),
            new Item("code", "The server is open source",
                    "Its code is public, so you can check what it keeps.", REPO),
    };

    static final Section[] SECTIONS = {
            new Section("At a glance", null, null, GLANCE),
            new Section("Without an account", null, null,
                    new Item("hash", "Adding a theme", "The app sends a random id made for this install, never "
                            + "anything from your phone. The server keeps only a one-way hash of it, next to the "
                            + "theme, so each install counts once."),
                    new Item("link", "Opening a shared link",
                            "The theme's open count goes up by one. Nothing about you is kept.")),
            new Section("With an account",
                    "You need one only to share and rate themes. You sign in with Google or GitHub.",
                    "Your name and profile picture from Google or GitHub are not copied.",
                    new Item("mail", "Your Google or GitHub id and email", "To recognise you when you sign in "
                            + "again. Never shown to anyone, never used to contact you unless you write first."),
                    new Item("at", "Your handle and avatar",
                            "Shown next to the themes you share. The avatar is one of the app's own."),
                    new Item("palette", "The themes you share", "Name, build code, when, and where they are in "
                            + "review, to show them in Community."),
                    new Item("star_o", "Your ratings", "To count each account once per theme.")),
            new Section("Bug reports", null, null,
                    new Item("person", "No account needed", "Anyone who agrees to this policy can send one."),
                    new Item("send", "What a report sends", "What you write, the phone details and settings you "
                            + "leave on, screenshots if you add them, the settings you changed in other patch sets "
                            + "like Piko or HushGram if you say yes, and the random id made for this install, so "
                            + "this phone can list your reports. The server keeps only a one-way hash of the id."),
                    new Item("grid", "Screenshots", "Up to 4, 10 MB each. They're public on the issue, on GitHub. "
                            + "Screen recordings can only be added on GitHub itself, with your own GitHub account."),
                    new Item("eye", "What becomes public", "The issue on GitHub: everything the Review screen shows "
                            + "you before you send. Never the install id."),
                    new Item("at", "Your GitHub name", "Only when you're signed in with GitHub and turn on Mention "
                            + "me. Then it's on the issue, and GitHub notifies you of replies."),
                    new Item("clock", "How long the server keeps it", "Until 30 days after the issue is closed, "
                            + "then it's deleted. Issues on GitHub stay, like any other."),
                    new Item("trash", "Deleting a report", "Delete it in the app: it leaves the server at once, "
                            + "and its text on GitHub is replaced with \"Removed by the reporter\"."),
                    new Item("lock", "Limits", "A few reports a day per install, to keep spam out.")),
            new Section("Logs", null, null,
                    new Item("list", "Requests, kept 3 days",
                            "Time, path and status, to spot errors and abuse. No IP addresses."),
                    new Item("timer", "Rate limits", "Use your IP address in memory only, for up to a minute.")),
            new Section("Where it lives", null, null,
                    new Item("server", "A server I run myself",
                            "Behind Cloudflare. Backups are encrypted and kept for 14 days."),
                    new Item("code", "Open source", "The server's code, the rules for who may read and change "
                            + "what, and this policy are all on GitHub, under the AGPL-3.0.", REPO)),
            new Section("Stopping", null, null,
                    new Item("stop", "Stop using Community", "In your Profile tab, Danger zone. It turns off "
                            + "Community and bug reports, signs you out on this phone and takes back your agreement: "
                            + "nothing more is sent until you agree again. Your account, if you have one, stays "
                            + "until you delete it, and themes you added stay.")),
            new Section("Deleting", null, null,
                    new Item("trash", "Delete my account and themes", "In your Profile tab, Danger zone. Your "
                            + "account, the themes you shared, your ratings and your bug reports all go at once, and "
                            + "leave the backups within 14 days. The issues of your reports on GitHub say \"Removed "
                            + "by the reporter\" and are closed. A theme you added from someone else stays on your "
                            + "phone: it's yours.")),
            new Section("Changes", null, null,
                    new Item("restart", "If this policy changes",
                            "The app shows what changed and asks you to agree again before it sends anything more.")),
            new Section("Contact", null, null,
                    new Item("mail", CONTACT, "For questions, or to ask what is stored about you.",
                            "mailto:" + CONTACT)),
    };

    /**
     * What changed in each version after the first, as {title, why} rows: {@code CHANGES[0]} is
     * version 2's, and so on.
     */
    static final String[][][] CHANGES = {
            {
                    {"Bug reports", "What a report sends, what becomes public on GitHub, and how long the server keeps it."},
                    {"Your GitHub name", "Kept only if you sign in with GitHub and turn on Mention me."},
            },
    };

    /** What changed since {@code agreed}, newest first. */
    static List<String[]> changesSince(int agreed) {
        List<String[]> out = new ArrayList<>();
        for (int v = VERSION; v > Math.max(1, agreed); v--) {
            int i = v - 2;
            if (i >= 0 && i < CHANGES.length) {
                for (String[] change : CHANGES[i]) out.add(change);
            }
        }
        return out;
    }
}
