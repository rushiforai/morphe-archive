package app.morphe.extension.syncforreddit.mirror;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * Asking for the username and password the instance wants.
 *
 * <p>Here rather than on the screen that shows the rows, because the alert at the top of the
 * settings asks for the same thing: a copy restored from a backup comes back knowing that the
 * instance asks for a password and without the password, and the alert's whole point is to fix
 * that where the reader is rather than four screens away.
 */
public final class MirrorCredentials {
    /** Which of the two is being typed. */
    public enum Which {
        USER,
        PASSWORD,
    }

    /** How far a typed field is held off the edges of its dialog, before the screen's density. */
    private static final int AN_EDGE = 20;

    private MirrorCredentials() {}

    /** @return What the row for this should say, which for a password is never what it is. */
    public static String saying(MirrorSite site, Which which) {
        String held = held(site, which);
        if (held == null) {
            return "Not set";
        }
        return which == Which.PASSWORD ? "Set" : held;
    }

    /**
     * Puts the dialog up.
     *
     * @param afterwards What to run once something has changed, for whatever is showing the
     *                   state of it. May be null.
     */
    public static void ask(Context context, MirrorSite site, Which which,
                           @Nullable Runnable afterwards) {
        // A field holding a secret is not put on a screen that is being recorded.
        if (app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.refuseEditing(context)) {
            return;
        }
        try {
            boolean secret = which == Which.PASSWORD;
            EditText typing = new EditText(context);
            typing.setHint(secret
                    ? "Leave empty if there is none"
                    : "The one the server asks for");
            // A password is not filled in with what is there already: it is write-only, and
            // putting it back on the screen is the one thing keeping it out of a backup was
            // meant to avoid. A username is, so it can be corrected rather than retyped.
            if (!secret) {
                String held = held(site, which);
                typing.setText(held == null ? "" : held);
                typing.setSelection(typing.getText().length());
            }
            typing.setInputType(secret
                    ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                    : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            typing.setSingleLine(true);

            AlertDialog.Builder asking = new AlertDialog.Builder(context)
                    .setTitle(secret ? "Password" : "Username")
                    .setView(heldOffTheEdges(context, typing))
                    .setPositiveButton("Save", (dialog, button) -> {
                        put(site, which, typing.getText().toString().trim());
                        if (afterwards != null) {
                            afterwards.run();
                        }
                    })
                    .setNegativeButton("Cancel", null);
            if (held(site, which) != null) {
                asking.setNeutralButton("Clear", (dialog, button) -> {
                    put(site, which, "");
                    if (afterwards != null) {
                        afterwards.run();
                    }
                });
            }
            app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(asking);
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not ask for the " + which + ": " + ex);
        }
    }

    @Nullable
    static String held(MirrorSite site, Which which) {
        return which == Which.USER ? MirrorServer.user(site) : MirrorServer.password(site);
    }

    private static void put(MirrorSite site, Which which, String typed) {
        if (which == Which.USER) {
            MirrorServer.setUser(site, typed);
        } else {
            MirrorServer.setPassword(site, typed);
        }
    }

    private static FrameLayout heldOffTheEdges(Context context, EditText field) {
        int edge = Math.round(AN_EDGE * context.getResources().getDisplayMetrics().density);
        FrameLayout around = new FrameLayout(context);
        around.setPadding(edge, edge, edge, 0);
        around.addView(field);
        return around;
    }
}
