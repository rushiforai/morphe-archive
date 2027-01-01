package app.voidhack.extension.applemusic.settings;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.diagnostics.DiagnosticsPage;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.LibraryStrings;
import app.voidhack.extension.applemusic.shared.MusicReflection;

public final class PatchSettings {
    private static final String LYRICS_CONTROLLER = "app.voidhack.extension.applemusic.lyrics.LrclibController";
    public static final String MINIMIZE_BOTTOM_BAR = "minimize_bottom_bar";
    public static final String MINIMIZED_LEFT_TAB = "minimized_left_tab";
    public static final String SWIPE_TRACKS = "now_playing_swipe_tracks";
    public static final String SWIPE_UP = "now_playing_swipe_up";
    private static final String TITLE = "Nich87 Patches";
    private static final String PROFILE = "https://github.com/Nich87";
    private static WeakReference<Activity> owner = new WeakReference<>(null);
    private PatchSettings() {}

    public static boolean customFont() { return false; }
    public static boolean liquidGlass() { return false; }
    public static boolean navigation() { return false; }
    public static boolean minimizeBottomBar() { return false; }
    public static boolean immersive() { return false; }
    public static boolean nowPlayingGestures() { return false; }
    public static boolean tempoKey() { return false; }
    public static boolean lyrics() { return false; }
    public static boolean binaural() { return false; }
    public static boolean sing() { return false; }
    public static boolean backgroundPlayback() { return false; }
    public static boolean libraryTools() { return false; }
    public static boolean metadataRepair() { return false; }
    public static boolean unavailableRepair() { return false; }
    public static boolean discord() { return false; }
    public static boolean pronunciationLicense() { return false; }
    public static boolean usbDacLicense() { return false; }

    public static void attach(Object fragment) {
        try { owner = new WeakReference<>((Activity) MusicReflection.call(fragment, "getActivity")); }
        catch (ReflectiveOperationException | RuntimeException error) { owner.clear(); PatchLog.w(TITLE, "Could not attach to Apple Music settings", error); }
    }

    public static List<?> withEntry(List<?> items) {
        WeakReference<Activity> reference = owner;
        Activity activity = reference.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return items;
        String lyricsTitle = lyrics() ? lyricsTitle(activity) : null;
        List<LicenseDocument> licenses = LicenseDocument.forPatches(pronunciationLicense(), usbDacLicense(), sing());
        try {
            Object action = MusicReflection.action(() -> {
                Activity current = reference.get();
                if (current != null && !current.isFinishing() && !current.isDestroyed()) {
                    new Page(current, lyricsTitle, licenses);
                }
            });
            Object row = MusicReflection.create("com.apple.android.music.settings2.model.b$b$b",
                    TITLE, null, false, null, null, action, 382);
            Object category = MusicReflection.create("com.apple.android.music.settings2.model.b$a",
                    null, Collections.singletonList(row), null, 59);
            List<Object> result = new ArrayList<>(items);
            result.add(Math.min(1, result.size()), category);
            return result;
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TITLE, "Could not add patch settings entry", error);
            return items;
        }
    }

    private static String lyricsTitle(Activity activity) {
        try {
            return (String) MusicReflection.invoke(LYRICS_CONTROLLER, "settingsTitle", activity);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            PatchLog.w(TITLE, "Could not load lyrics settings", error);
            return null;
        }
    }

    public static boolean usesNavigationDrawer(Context c) {
        int id=c.getResources().getIdentifier("useNavigationDrawer","bool",c.getPackageName());
        return id!=0 && c.getResources().getBoolean(id);
    }
    public static SharedPreferences appearancePreferences(Context c) { return c.getSharedPreferences("voidhack_appearance",Context.MODE_PRIVATE); }
    public static String label(Context c,String key) { return c.getString(LibraryStrings.id(c,"string","voidhack_settings_"+key)); }
    public static String backLabel(Context c) { return label(c,"back"); }

    private static void contribute(SettingsSection section,String className) {
        try { MusicReflection.invoke(className,"contributeSettings",section); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            PatchLog.w(TITLE, "Could not load settings from " + className, error);
        }
    }
    private static final class Page extends SettingsPage {
        private final LinearLayout body=createScrollBody();
        Page(Activity activity, String lyricsTitle, List<LicenseDocument> licenses) {
            super(activity,TITLE,backLabel(activity));
            addContributor("appearance",activity,section -> {
                if(customFont()) contribute(section,"app.voidhack.extension.applemusic.font.FontController");
                if(liquidGlass()&&Build.VERSION.SDK_INT>=33) contribute(section,"app.voidhack.extension.applemusic.glass.GlassSettings");
            });
            addContributor("navigation",activity,section -> {
                if(navigation()) contribute(section,"app.voidhack.extension.applemusic.menus.MenuSettings");
                if(minimizeBottomBar()&&!usesNavigationDrawer(activity)) contribute(section,"app.voidhack.extension.applemusic.menus.BottomBarMinimizer");
            });
            addContributor("now_playing",activity,section -> {
                if(immersive()) contribute(section,"app.voidhack.extension.applemusic.immersive.ImmersiveSettings");
                if(nowPlayingGestures()) contribute(section,"app.voidhack.extension.applemusic.gestures.NowPlayingGestures");
                if(tempoKey()) contribute(section,"app.voidhack.extension.applemusic.analysis.TempoKeyController");
            });
            if (lyricsTitle != null) {
                addContributor("lyrics", activity, section -> section.addEntry(lyricsTitle, () -> {
                    try {
                        MusicReflection.invoke(LYRICS_CONTROLLER, "openSettings", activity);
                    } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                        PatchLog.w(TITLE, "Could not open lyrics settings", error);
                    }
                }));
            }
            addContributor("audio",activity,section -> {
                if(binaural()) contribute(section,"app.voidhack.extension.applemusic.quality.BinauralSettings");
                if(sing()) contribute(section,"app.voidhack.extension.applemusic.sing.SingSettings");
                if(backgroundPlayback()) contribute(section,"app.voidhack.extension.applemusic.playback.BackgroundPlayback");
            });
            addContributor("library",activity,section -> {
                if(libraryTools()) contribute(section,"app.voidhack.extension.applemusic.library.LibraryTools");
                if(metadataRepair()) contribute(section,"app.voidhack.extension.applemusic.metadata.MetadataRepair");
                if(unavailableRepair()) contribute(section,"app.voidhack.extension.applemusic.unavailable.UnavailableRepair");
            });
            addContributor("services",activity,section -> { if(discord()) contribute(section,"app.voidhack.extension.applemusic.discord.DiscordSettings"); });
            LinearLayout about = section("about");
            DiagnosticsPage.populateAbout(this, about, () -> {
                if (!licenses.isEmpty()) {
                    addActionRow(about, label(activity, "licenses"), null, () -> LicensePage.open(activity, licenses));
                }
                addAboutLinks(about);
            });
        }
        private void addContributor(String key,Activity activity,java.util.function.Consumer<SettingsSection> action) {
            int start=body.getChildCount();
            body.addView(sectionHeader(label(activity,key)));
            LinearLayout group=addListGroup(body);
            Runnable[] refresh = new Runnable[1];
            refresh[0] = () -> {
                if (dialog.isShowing()) {
                    group.removeAllViews();
                    action.accept(new SettingsSection(this, group, activity, refresh[0]));
                }
            };
            SettingsSection section = new SettingsSection(this, group, activity, refresh[0]);
            action.accept(section);
            if(section.isEmpty()) { body.removeViewAt(start+1); body.removeViewAt(start); }
        }
        private LinearLayout section(String key) {
            body.addView(sectionHeader(label(activity,key))); return addListGroup(body);
        }
        private void addAboutLinks(LinearLayout group) {
            Drawable mark = icon("github");
            mark.setTint(primary);
            addActionRow(group,label(activity,"repository"),"Nich87/nich87-patches",mark,()->openLink(PROFILE+"/nich87-patches"));
            addActionRow(group,label(activity,"profile"),"@Nich87",icon("nich87"),()->openLink(PROFILE));
        }
        private Drawable icon(String name) { int id=LibraryStrings.id(activity,"drawable","voidhack_settings_"+name); return activity.getDrawable(id).mutate(); }
        private void openLink(String url) { try { activity.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url))); } catch(ActivityNotFoundException|SecurityException e) { Toast.makeText(activity, label(activity, "link_error"), Toast.LENGTH_SHORT).show(); } }
    }
}
