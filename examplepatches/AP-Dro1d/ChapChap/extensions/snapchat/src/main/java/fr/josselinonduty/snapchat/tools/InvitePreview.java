package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.Locale;

import fr.josselinonduty.snapchat.ui.BC;

/** BC40 group invite preview: shows destination/group info before join; expired never changes membership. */
public final class InvitePreview {
    private InvitePreview() {}

    public static final String AVAILABLE = "available", EXPIRED = "expired", INVALID = "invalid";

    public static final class Info {
        public String destination = "";
        public String group = "";
        public String state = INVALID;
        public String note = "";
    }

    public static Info parse(String raw, boolean expired) {
        Info out = new Info();
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) {
            out.state = INVALID;
            out.note = "No invite link or code supplied";
            return out;
        }
        try {
            String lower = s.toLowerCase(Locale.US);
            String host = "";
            String path = s;
            if (lower.startsWith("http://") || lower.startsWith("https://")) {
                String rest = s.substring(s.indexOf("://") + 3);
                int slash = rest.indexOf('/');
                host = slash < 0 ? rest : rest.substring(0, slash);
                path = slash < 0 ? "" : rest.substring(slash);
            } else if (lower.startsWith("snapchat://")) {
                host = "snapchat.app";
                path = "/" + s.substring("snapchat://".length());
            }
            String lowerPath = path.toLowerCase(Locale.US);
            boolean looksInvite = false;
            for (String part : lowerPath.split("/")) {
                if (part.equals("add") || part.equals("group") || part.equals("join") || part.equals("invite")) {
                    looksInvite = true;
                    break;
                }
            }
            if (!looksInvite) {
                out.state = INVALID;
                out.note = "Link does not look like a group invite";
                return out;
            }
            String cleaned = path.replaceAll("[?#].*$", "");
            String[] parts = cleaned.split("/");
            String slug = "";
            for (String p : parts) {
                if (p == null || p.trim().isEmpty()) continue;
                if (p.equalsIgnoreCase("add") || p.equalsIgnoreCase("group") || p.equalsIgnoreCase("join") || p.equalsIgnoreCase("invite")) continue;
                slug = p.trim();
            }
            out.destination = host.isEmpty() ? ("snapchat path " + path) : (host + path);
            out.group = slug.isEmpty() ? "unknown group" : slug;
            if (expired) {
                out.state = EXPIRED;
                out.note = "Invite expired \u00b7 membership unchanged";
            } else {
                out.state = AVAILABLE;
                out.note = "Preview only \u00b7 membership unchanged until you join in Snapchat";
            }
            return out;
        } catch (Throwable ignored) {
            out.state = INVALID;
            out.note = "Could not parse invite";
            return out;
        }
    }

    public static String summary(Info info) {
        if (info == null) return "Invalid invite";
        if (INVALID.equals(info.state)) return "Status: invalid\n" + info.note;
        return "Status: " + info.state + "\nGroup: " + info.group + "\nDestination: " + info.destination + "\n" + info.note;
    }

    public static void showDialog(final Activity a) {
        if (a == null) return;
        LinearLayout box = BC.vertical(a);
        box.setPadding(BC.dp(a, 18f), BC.dp(a, 8f), BC.dp(a, 18f), BC.dp(a, 8f));
        final EditText input = new EditText(a);
        input.setHint(Loc.t("Paste group invite link or code"));
        input.setText(Loc.t("https://snapchat.com/add/group/example-invite"));
        input.setSingleLine(true);
        box.addView(input);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Invite preview (BC40)"))
                .setView(box)
                .setPositiveButton(Loc.t("Preview"), (d, w) -> {
                    Info info = parse(input.getText().toString(), false);
                    new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Group invite preview"))
                            .setMessage(summary(info))
                            .setPositiveButton(Loc.t("Close"), null)
                            .show();
                })
                .setNeutralButton(Loc.t("Preview expired"), (d, w) -> {
                    Info info = parse(input.getText().toString(), true);
                    new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Group invite preview"))
                            .setMessage(summary(info))
                            .setPositiveButton(Loc.t("Close"), null)
                            .show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            Info ok = parse("https://snapchat.com/add/group/example-invite", false);
            boolean okFields = AVAILABLE.equals(ok.state) && "example-invite".equals(ok.group)
                    && ok.destination.contains("snapchat.com/add/group/example-invite")
                    && ok.note.contains("membership unchanged");
            sb.append((okFields ? "PASS " : "FAIL ") + "invite_preview_destination_and_group\n");
            if (okFields) pass++; else fail++;

            Info exp = parse("snapchat://group/old-invite", true);
            boolean expOk = EXPIRED.equals(exp.state) && "old-invite".equals(exp.group) && exp.note.contains("membership unchanged");
            sb.append((expOk ? "PASS " : "FAIL ") + "invite_expired_without_membership_change\n");
            if (expOk) pass++; else fail++;

            Info bad = parse("https://example.com/not-an-invite", false);
            boolean badOk = INVALID.equals(bad.state) && summary(bad).contains("invalid") && INVALID.equals(parse("", false).state);
            sb.append((badOk ? "PASS " : "FAIL ") + "invite_invalid_input_safe\n");
            if (badOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL invite_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
