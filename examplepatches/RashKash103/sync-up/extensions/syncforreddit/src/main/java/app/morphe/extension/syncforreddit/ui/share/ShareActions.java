package app.morphe.extension.syncforreddit.ui.share;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.service.chooser.ChooserAction;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.api.Browsers;

/**
 * Puts actions of Sync's own at the top of Android's share sheet, from Android 14 on.
 *
 * <p>Every share of a post, a comment, or a link goes through one of three methods of Sync's that
 * build a {@code SEND} intent and hand it to {@link Intent#createChooser}; that call is answered
 * here instead. The share sheet already offers to copy what is shared, so the actions are the
 * things it cannot do itself: open the address in a browser, copy the title, and copy the two as
 * a Markdown link. Each is offered only where there is something for it to work on.
 *
 * @noinspection unused
 */
public final class ShareActions {
    static final String EXTRA_COPY = "sync_up_copy";
    static final String EXTRA_LABEL = "sync_up_copy_label";

    private ShareActions() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /** In place of {@link Intent#createChooser(Intent, CharSequence)}. */
    public static Intent createChooser(Intent target, CharSequence title) {
        Intent chooser = Intent.createChooser(target, title);
        if (!isPatchIncluded() || Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return chooser;
        }
        try {
            Context context = app.morphe.extension.shared.Utils.getContext();
            if (context == null) return chooser;
            List<ChooserAction> actions = actionsFor(context,
                    target.getStringExtra(Intent.EXTRA_SUBJECT),
                    target.getStringExtra(Intent.EXTRA_TEXT));
            if (!actions.isEmpty()) {
                chooser.putExtra(Intent.EXTRA_CHOOSER_CUSTOM_ACTIONS,
                        actions.toArray(new ChooserAction[0]));
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "share: could not add actions: " + ex);
        }
        return chooser;
    }

    /** @return The text as an address, where it is one and nothing else. */
    @Nullable
    static String addressIn(@Nullable String text) {
        if (text == null) return null;
        String trimmed = text.trim();
        if (trimmed.isEmpty() || trimmed.contains(" ") || trimmed.contains("\n")) return null;
        String lower = trimmed.toLowerCase(java.util.Locale.ENGLISH);
        return lower.startsWith("https://") || lower.startsWith("http://") ? trimmed : null;
    }

    /** @return The title as a Markdown link's words: brackets escaped, one line. */
    static String markdownLink(String title, String address) {
        String words = title.replace("\\", "\\\\").replace("[", "\\[").replace("]", "\\]")
                .replaceAll("\\s+", " ").trim();
        String target = address.replace("(", "%28").replace(")", "%29");
        return "[" + words + "](" + target + ")";
    }

    @SuppressLint("NewApi")
    private static List<ChooserAction> actionsFor(Context context, @Nullable String subject,
                                                  @Nullable String text) {
        List<ChooserAction> actions = new ArrayList<>();
        String address = addressIn(text);
        String title = TextUtils.isEmpty(subject) ? null : subject.trim();

        if (address != null) {
            String browser = Browsers.find(context);
            if (browser != null) {
                Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(address))
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                        .setPackage(browser)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                actions.add(action(context, "outline_open_in_browser_24", "Open in browser",
                        PendingIntent.getActivity(context, 0, open,
                                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)));
            }
        }
        if (title != null) {
            actions.add(action(context, "baseline_title_24", "Copy title",
                    copy(context, 1, title, "Title")));
            if (address != null) {
                actions.add(action(context, "outline_link_24", "Copy as Markdown",
                        copy(context, 2, markdownLink(title, address), "Markdown link")));
            }
        }
        return actions;
    }

    private static PendingIntent copy(Context context, int code, String what, String label) {
        Intent copy = new Intent(context, ShareActionReceiver.class)
                .putExtra(EXTRA_COPY, what)
                .putExtra(EXTRA_LABEL, label);
        return PendingIntent.getBroadcast(context, code, copy,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    @SuppressLint({"NewApi", "DiscouragedApi"})
    private static ChooserAction action(Context context, String drawable, String label,
                                        PendingIntent does) {
        int id = context.getResources().getIdentifier(drawable, "drawable",
                context.getPackageName());
        Icon icon = id != 0
                ? Icon.createWithResource(context, id)
                : Icon.createWithResource(context, android.R.drawable.ic_menu_share);
        return new ChooserAction.Builder(icon, label, does).build();
    }
}
