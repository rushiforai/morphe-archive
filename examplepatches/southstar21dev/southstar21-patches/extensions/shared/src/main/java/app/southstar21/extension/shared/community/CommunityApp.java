package app.southstar21.extension.shared.community;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/**
 * What Community (themes, bug reports and suggestions) has to know about the app it is in. One per app,
 * handed to {@link #init} before anything of Community is opened. Until then nothing counts as agreed to,
 * so nothing is sent.
 */
public abstract class CommunityApp {
    private static volatile CommunityApp current;

    public static void init(CommunityApp app) {
        current = app;
    }

    static CommunityApp get() {
        return current;
    }

    // region The app

    /** What the server calls the app: instagram, youtubemusic, reddit, x, youtube or pinterest. */
    public abstract String id();

    /** The app's name as its users know it, which is its label on GitHub too. */
    public abstract String name();

    /** The patches' version, e.g. {@code BuildConfig.PATCHES_VERSION}. */
    public abstract String patchesVersion();

    /** The application, or null this early. */
    public abstract Context context();

    /** Where bookkeeping is kept (the agreement, the reports last listed), or null this early. */
    public abstract SharedPreferences state();

    /** Where the sign-in and the install's id are kept, or null this early. */
    public SharedPreferences account() {
        return state();
    }

    public String logTag() {
        return "southstar21";
    }

    /** The menu's colors. */
    public Fluid.Palette palette(Activity activity) {
        return Fluid.Palette.of(activity);
    }

    /** The accent of Community's buttons, and what is written on it. */
    public int accent(Fluid.Palette palette) {
        return palette.accentFill();
    }

    public int onAccent(Fluid.Palette palette) {
        return palette.onAccent();
    }

    /** The accent for words. */
    public int accentInk(Fluid.Palette palette) {
        return palette.accentInk;
    }

    /** Whether the menu's pages run on under the navigation bar. */
    public boolean underNavigationBar() {
        return true;
    }

    /** The top of the page with the reports: a picture over its name and a line, or null for the plain title. */
    public View header(Activity activity, String title, String line) {
        return null;
    }

    // endregion

    // region Reports

    /** Something of the app a report can be about: one of its patches. */
    public static class Subject {
        /** Its name, in English: the label on GitHub. */
        public final String title;
        public final boolean on;

        public Subject(String title, boolean on) {
            this.title = title;
            this.on = on;
        }

        /** Its icon, {@code sizeDp} square, or null for the plain one. */
        public Drawable tile(float density, float sizeDp) {
            return null;
        }

        /** Its settings as they are now, {title, value} in English. Never anything typed or picked from the phone. */
        public List<String[]> settings() {
            return Collections.emptyList();
        }
    }

    /** The app's patches that are in this build, in the menu's order. */
    public abstract List<Subject> subjects();

    /** Patch sets other than ours found in the app, with the settings changed in them. */
    public List<Diagnostics.OtherSet> otherSets(Context context) {
        return new ArrayList<>();
    }

    /** What the form says while no other patch set is found: which ones it looked for. */
    public String noOtherSets() {
        return "Nothing about other patches is sent.";
    }

    /** What stopped working in this session and the last. */
    public List<Diagnostics.Stopped> stopped() {
        return new ArrayList<>();
    }

    /** {title, words} about a crash that goes with a report, or null. */
    public String[] crashNote(Activity activity) {
        return null;
    }

    // endregion

    // region Themes

    /** The looks of the app's glass bar, as codes to share. */
    public interface Looks {
        /** A code as it is stored, or null if it isn't one of this app's. */
        String canonical(String code);

        /** Why {@link #canonical} said no. */
        String problem(String code);

        /** What a code says, by setting key, or null if it isn't one of this app's. */
        Map<String, Integer> values(String code);

        /** The key of how round the bar is, which tells looks apart the most. */
        String roundness();

        /** The ready-made looks, as codes. */
        List<String> starters();

        /** The looks saved in the garage, {name, code}. */
        List<String[]> saved();

        boolean isSaved(String code);

        /**
         * Saves a look in the garage, unless it's there already. Returns the name of the oldest one that made
         * room for it, or null.
         */
        String save(String name, String code);

        /** The look on the bar now. */
        String barCode();

        /** Opens the garage with a look in it as the draft: nothing changes until Apply. */
        void tryInGarage(Activity activity, String name, String code);

        /**
         * The bar with a look on it, or null if the code doesn't read. A live one can be touched. A still, for
         * lists, is made once it can be seen and then kept as a picture.
         */
        Stage stage(Activity activity, String code, int cornerPx, boolean live);

        /** What a stage can sit over, by name, the one it starts with first. */
        String[] backdrops();
    }

    /** A bar on something it sits over, as wide as the view it's given. */
    public interface Stage {
        View view();

        /** Puts one of eight posters behind the bar. Before it's shown; one with pictures of its own keeps those. */
        void poster(int index);

        /** Puts one of {@link Looks#backdrops} behind the bar. */
        void backdrop(int index);

        /**
         * Where the bar is in {@link #view}, into {@code out}, and its corner radius; -1 until it is made and laid
         * out.
         */
        float barShape(RectF out);

        /** How much of its top a small picture leaves out, as a part of its width. */
        float topCut();
    }

    /** Null while the app has no themes: Community is only its reports then. */
    public Looks looks() {
        return null;
    }

    final boolean themes() {
        return looks() != null;
    }

    // endregion

    /**
     * A sentence that names the app: Instagram has its own, the others share one, and the app's name is put into
     * that after {@code args}.
     */
    static String named(String instagrams, String others, Object... args) {
        CommunityApp app = current;
        if (app == null || ThemeCodes.INSTAGRAM.equals(app.id())) return Tr.f(instagrams, args);
        Object[] all = Arrays.copyOf(args, args.length + 1);
        all[args.length] = app.name();
        return Tr.f(others, all);
    }
}
