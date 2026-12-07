package io.github.sabopura.violatv.watch;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.net.Uri;

import java.util.List;
import java.util.Locale;

/**
 * The notifications of the favorite channels, on two channels of ViolaTV's own beside Twitch's: "Worth watching"
 * (sound as Android sets it) and "Worth watching (quiet)" (no sound or vibration), which the sleeping hours, a channel
 * that usually starts soon and the morning digest use. Each
 * shows Twitch's notification icon and opens its channel's twitch.tv link in this app (as a link from a browser
 * would). A channel that usually starts soon is only a hint, so it always comes quietly. They carry a tag of ViolaTV's, so their numbers never meet Twitch's. Nothing is posted while Android
 * blocks this app's notifications; the reasons count as told all the same, so no backlog comes when they are allowed.
 */
final class Notes {
    static final String LOUD = "violatv_watch";
    static final String QUIET = "violatv_watch_quiet";
    static final String TAG = "violatv.watch";
    static final String GROUP = "violatv.watch";
    static final String ICON = "ic_twitch_glitch_uv_alpha_only";

    private Notes() {
    }

    /**
     * Posts [notes], on the quiet channel when [quiet]; how many were posted. Twitch's manifest asks for the permission to
     * notify (the extension's has none of its own), and nothing is posted while Android doesn't grant it.
     */
    @SuppressLint("NotificationPermission")
    static int post(Context app, List<Situations.Note> notes, boolean quiet) {
        NotificationManager manager = app.getSystemService(NotificationManager.class);
        if (notes.isEmpty() || !manager.areNotificationsEnabled()) return 0;
        boolean japanese = "ja".equals(Locale.getDefault().getLanguage());
        channels(manager, japanese);
        for (Situations.Note note : notes) {
            Notification.Builder made = new Notification.Builder(app, quiet || note.kind == Situations.SOON ? QUIET : LOUD);
            made.setSmallIcon(icon(app));
            made.setContentTitle(japanese ? note.titleJa : note.titleEn);
            made.setContentText(japanese ? note.textJa : note.textEn);
            made.setAutoCancel(true);
            made.setGroup(GROUP);
            made.setContentIntent(open(app, note.login, note.key.hashCode()));
            manager.notify(TAG, note.key.hashCode(), made.build());
        }
        return notes.size();
    }

    /** Makes (or renames to the phone's language) the two channels; Android keeps the viewer's own changes to them. */
    static void channels(NotificationManager manager, boolean japanese) {
        NotificationChannel loud = new NotificationChannel(LOUD, japanese ? "見たい配信" : "Worth watching", NotificationManager.IMPORTANCE_DEFAULT);
        loud.setDescription(japanese ? "選んだチャンネルが見たい状況になったとき（ViolaTV）" : "When a channel you picked is worth watching (ViolaTV)");
        NotificationChannel quiet = new NotificationChannel(QUIET, japanese ? "見たい配信（静か）" : "Worth watching (quiet)", NotificationManager.IMPORTANCE_LOW);
        quiet.setDescription(japanese ? "寝る時間のあいだの通知、もうすぐ始まりそうな配信、昨夜のまとめ。音と振動なし（ViolaTV）"
                : "During your sleeping hours, a channel that usually starts soon, and last night's digest, without sound or vibration (ViolaTV)");
        manager.createNotificationChannel(loud);
        manager.createNotificationChannel(quiet);
    }

    /** Twitch's own notification icon; the app's icon when this Twitch has none of that name. */
    static Icon icon(Context app) {
        int id = app.getResources().getIdentifier(ICON, "drawable", app.getPackageName());
        return Icon.createWithResource(app, id != 0 ? id : app.getApplicationInfo().icon);
    }

    /** Opens channel [login] in this app, as its twitch.tv link. */
    static PendingIntent open(Context app, String login, int number) {
        Intent link = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.twitch.tv/" + login));
        link.setPackage(app.getPackageName());
        link.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(app, number, link, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
