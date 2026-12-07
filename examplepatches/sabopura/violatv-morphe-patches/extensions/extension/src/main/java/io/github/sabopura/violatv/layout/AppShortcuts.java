package io.github.sabopura.violatv.layout;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Icon;
import android.net.Uri;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature H8 (channels on the app icon). Android lists an app's dynamic shortcuts when its icon is held, and lets each
 * go onto the home screen as an icon of its own. ViolaTV publishes one per channel of its list, each opening the
 * channel's twitch.tv link in this app: the way a link from a browser opens it (LandingActivity), so no new screen and
 * no manifest change. Twitch's own shortcuts (a whisper's conversation) are left alone; only shortcuts with ViolaTV's
 * prefix are added, removed or greyed out. It runs at the app's start and when the settings screen is left.
 */
public final class AppShortcuts {
    static final int FEATURE = Features.INTERFACE_APP_SHORTCUTS;
    static final int LIST = Features.LIST_INTERFACE_APP_SHORTCUTS_CHANNELS;
    static final String PREFIX = "violatv.channel.";
    /** Launchers show four or five of an app's shortcuts; a list longer than that would only crowd out Twitch's. */
    static final int MOST = 4;
    /** A Twitch user name, as in twitch.tv/name, an @ in front or not. */
    static final Pattern NAME = Pattern.compile("@?([A-Za-z0-9_]{1,25})");
    /** ViolaTV's violet behind the letter (the mark's). */
    static final int BACKGROUND = 0xff7c3aed;
    /** Shortcut calls ask the system, so they run off the screen's thread. */
    static Executor worker = command -> new Thread(command, "ViolaTV shortcuts").start();

    private AppShortcuts() {
    }

    /** From the app's start (see AppStart). */
    public static void start(Application app) {
        refresh(app);
    }

    /** Publishes the list as it is now, or takes ViolaTV's shortcuts away while the feature is off; the settings screen calls it when left. */
    public static void refresh(Context context) {
        try {
            Context app = context.getApplicationContext();
            worker.execute(() -> publish(app));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * On the worker: the list while the switch is on, none while it is off; a stopped feature touches nothing. One at a
     * time: the settings screen asks each time it is left, and two runs at once could read the same shortcuts and both add.
     */
    static synchronized void publish(Context app) {
        try {
            if (Guard.failed(FEATURE)) return;
            boolean on = Settings.enabled(FEATURE);
            publish(app, on ? names(Settings.words(LIST)) : new LinkedHashMap<>(), "ja".equals(Locale.getDefault().getLanguage()));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * The channels of [words], up to MOST: each user name (lower case, the id's part) to the name as written (the label),
     * full-width letters as their plain forms (QA 1.1.0, R1a-4).
     */
    static Map<String, String> names(String[] words) {
        Map<String, String> names = new LinkedHashMap<>();
        for (String word : words) {
            Matcher name = NAME.matcher(Normalizer.normalize(word, Normalizer.Form.NFKC));
            if (!name.matches()) continue;
            String login = name.group(1).toLowerCase(Locale.ROOT);
            if (!names.containsKey(login) && names.size() < MOST) names.put(login, name.group(1));
        }
        return names;
    }

    /**
     * Makes ViolaTV's shortcuts what [names] say: the ones no longer listed go (greyed out where they are on the home
     * screen), the listed ones are published in their order. Nothing is asked of Android when nothing changes.
     */
    static void publish(Context app, Map<String, String> names, boolean japanese) {
        ShortcutManager shortcuts = app.getSystemService(ShortcutManager.class);
        List<String> listed = new ArrayList<>();
        for (String login : names.keySet()) listed.add(PREFIX + login);
        List<ShortcutInfo> dynamic = shortcuts.getDynamicShortcuts();
        int others = 0;
        for (ShortcutInfo shortcut : dynamic) if (!shortcut.getId().startsWith(PREFIX)) others++;
        // The launcher holds so many of an app's shortcuts, Twitch's own among them: the listed channels that fit, in
        // their order, are the ones in the menu, and the rest of ViolaTV's go, so an add never goes over the limit.
        int room = Math.max(0, Math.min(names.size(), shortcuts.getMaxShortcutCountPerActivity() - others));
        Map<String, String> shown = new LinkedHashMap<>();
        for (Map.Entry<String, String> name : names.entrySet()) {
            if (shown.size() >= room) break;
            shown.put(name.getKey(), name.getValue());
        }
        List<String> wanted = new ArrayList<>();
        for (String login : shown.keySet()) wanted.add(PREFIX + login);
        List<ShortcutInfo> ours = new ArrayList<>();
        List<String> stale = new ArrayList<>();
        for (ShortcutInfo shortcut : dynamic) {
            if (!shortcut.getId().startsWith(PREFIX)) continue;
            if (wanted.contains(shortcut.getId())) ours.add(shortcut);
            else stale.add(shortcut.getId());
        }
        if (!stale.isEmpty()) shortcuts.removeDynamicShortcuts(stale);
        // Pinned ones stay usable while listed at all, whether or not the menu has room for them.
        List<String> unpinned = new ArrayList<>();
        List<String> pinned = new ArrayList<>();
        for (ShortcutInfo shortcut : shortcuts.getPinnedShortcuts()) {
            if (!shortcut.getId().startsWith(PREFIX)) continue;
            if (listed.contains(shortcut.getId())) {
                if (!shortcut.isEnabled()) pinned.add(shortcut.getId());
            } else if (shortcut.isEnabled()) {
                unpinned.add(shortcut.getId());
            }
        }
        if (!unpinned.isEmpty()) shortcuts.disableShortcuts(unpinned, japanese ? "ViolaTV の設定で外しました" : "Taken off in ViolaTV's settings");
        if (!pinned.isEmpty()) shortcuts.enableShortcuts(pinned);
        if (wanted.isEmpty() || published(ours, shown)) return;
        ComponentName opener = opener(app);
        if (opener == null) return;
        List<ShortcutInfo> made = new ArrayList<>();
        int rank = 0;
        for (Map.Entry<String, String> name : shown.entrySet()) made.add(shortcut(app, opener, name.getKey(), name.getValue(), rank++));
        shortcuts.addDynamicShortcuts(made);
    }

    /**
     * Whether [ours] (ViolaTV's published shortcuts that are listed) are all of [names], with their labels, in their
     * order. Android renumbers the ranks of an app's shortcuts together, so only the order of the ranks counts.
     */
    static boolean published(List<ShortcutInfo> ours, Map<String, String> names) {
        if (ours.size() != names.size()) return false;
        ours.sort((one, other) -> Integer.compare(one.getRank(), other.getRank()));
        int at = 0;
        for (Map.Entry<String, String> name : names.entrySet()) {
            ShortcutInfo shortcut = ours.get(at++);
            if (!shortcut.getId().equals(PREFIX + name.getKey()) || !name.getValue().equals(String.valueOf(shortcut.getShortLabel()))) return false;
        }
        return true;
    }

    /** This app's screen that opens a twitch.tv link (Twitch's LandingActivity, under whatever package it was installed as). */
    static ComponentName opener(Context app) {
        Intent link = link(app.getPackageName(), "twitch");
        ResolveInfo found = app.getPackageManager().resolveActivity(link, 0);
        ActivityInfo activity = found == null ? null : found.activityInfo;
        return activity == null ? null : new ComponentName(activity.packageName, activity.name);
    }

    /** The twitch.tv link of channel [login], for this app [app] only. */
    static Intent link(String app, String login) {
        Intent link = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.twitch.tv/" + login));
        link.setPackage(app);
        return link;
    }

    static ShortcutInfo shortcut(Context app, ComponentName opener, String login, String label, int rank) {
        Intent open = link(app.getPackageName(), login);
        open.setComponent(opener);
        ShortcutInfo.Builder made = new ShortcutInfo.Builder(app, PREFIX + login);
        made.setShortLabel(label);
        made.setIcon(icon(app, label));
        made.setIntent(open);
        made.setRank(rank);
        return made.build();
    }

    /** An adaptive icon: the name's first letter in white on ViolaTV's violet, inside the safe circle. */
    static Icon icon(Context app, String label) {
        int size = Math.round(108 * app.getResources().getDisplayMetrics().density);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(BACKGROUND);
        Paint letter = new Paint(Paint.ANTI_ALIAS_FLAG);
        letter.setColor(0xffffffff);
        letter.setTextAlign(Paint.Align.CENTER);
        letter.setTypeface(Typeface.DEFAULT_BOLD);
        letter.setTextSize(size * 0.4f);
        // Centred on the font's middle (between its ascent and descent), not on its baseline.
        float middle = (letter.descent() + letter.ascent()) / 2;
        canvas.drawText(label.substring(0, 1).toUpperCase(Locale.ROOT), size / 2f, size / 2f - middle, letter);
        return Icon.createWithAdaptiveBitmap(bitmap);
    }
}
