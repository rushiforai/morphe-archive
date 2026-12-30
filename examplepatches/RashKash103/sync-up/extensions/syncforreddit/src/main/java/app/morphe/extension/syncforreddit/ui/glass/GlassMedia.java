package app.morphe.extension.syncforreddit.ui.glass;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.SeekBar;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.syncforreddit.ui.navigation.Frost;

/**
 * The glass look in the picture and video viewer and in the album. The viewer's controls follow
 * the app's light or dark mode, since a dark pill in a light app read as something left over from
 * another theme; the album and anything drawn over the picture itself stay dark.
 *
 * <p>The viewer's row of actions becomes a pill floating over the bottom of the picture, its
 * details sheet a rounded pane, and its loose buttons round bubbles. A video's seek bar sits in a
 * glass track. The album's toolbar is a pane rounded at its foot, and its grid a set of rounded
 * tiles. Everything is found by the ids Sync's layouts give it, and given back as it was when the
 * look is turned off.
 */
public final class GlassMedia {
    private static final int EDGE = 0x2EFFFFFF;
    private static final int RIPPLE = 0x33FFFFFF;
    private static final int LIGHT_EDGE = 0x24000000;
    private static final int LIGHT_RIPPLE = 0x1F000000;
    /** The icons and words on the controls in light mode. */
    private static final int LIGHT_INK = 0xFF1C1B1F;
    /** The glass of the controls in light mode, before the opacity chosen for it. */
    private static final int LIGHT_GLASS = 0x00F4F4F7;

    /** Whether the viewer's controls are drawn light, which they are in the app's light mode. */
    private static boolean light;

    /** The mode the viewer was last dressed in, so a change of mode dresses it again. */
    @androidx.annotation.Nullable
    private static Boolean dressedLight;
    /** Behind a picture in the album's grid, in place of Sync's mid gray. */
    private static final int TILE = 0xFF1A1A1C;

    /** The viewer's row of actions, floated as a pill. */
    private static final String ACTIONS = "image_toolbar_bottom_card";
    private static final String[] ACTION_BUTTONS = {
            "image_action_comments", "image_action_external", "image_action_copy",
            "image_action_share", "image_action_save",
    };
    /** The sheet of details the viewer pulls up. */
    private static final String SHEET = "image_bottomsheet_content";
    /** Loose buttons over the picture or a video. */
    private static final String[] BUBBLES = {
            "image_options_button", "image_gif_back", "image_gif_volume", "image_hd",
            "image_gif_controls",
            "image_options_alt_download_button",
    };
    /** A video's seek bar and the strip it sits in. */
    private static final String SEEK_TRACK = "image_gif_seek_wrapper";
    private static final String SEEK = "image_gif_seek";
    /** How far the bar is lifted clear of the buttons' outlines under it. */
    private static final int SEEK_LIFT_DP = 8;

    /** The viewer's spinner, inside Sync's ImageProgressBar, and the album's. */
    private static final String[] SPINNERS = {"ipb_indeterminate", "fragment_multi_image_progress"};

    /** The spinners already given glass, which Sync colors once as they are made. */
    private static final Map<View, Boolean> spun = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** The album's toolbar and grid. */
    private static final String TOOLBAR = "toolbar";
    private static final String TILE_WRAPPER = "image_view_wrapper";

    private static final float SIDE_DP = 16;
    private static final float BELOW_DP = 12;

    /** What each floated view's layout asked for, to be given back. */
    private static final Map<View, int[]> margins = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Which floated views have been asked to blur behind them. */
    private static final Map<View, Boolean> frosted = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The least of each sheet that has been seen showing, which is how far it peeks. */
    private static final Map<View, Integer> peeks = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** @return How far open a sheet is, from 0 where it peeks to 1 where it is all showing. */
    private static float openness(View sheet) {
        // Read against the window, since what is moved may be a parent of this view.
        int[] at = new int[2];
        sheet.getLocationInWindow(at);
        int showing = sheet.getRootView().getHeight() - at[1];
        int whole = sheet.getHeight();
        if (showing <= 0 || whole <= 0) return -1f;
        Integer peek = peeks.get(sheet);
        if (peek == null || showing < peek) {
            peek = showing;
            peeks.put(sheet, peek);
        }
        if (whole <= peek) return -1f;
        return Math.max(0f, Math.min(1f, (showing - peek) / (float) (whole - peek)));
    }

    private GlassMedia() {}

    static void dress(View root, boolean on, float density) {
        boolean nowLight;
        try {
            nowLight = !t7.s.e();
        } catch (Throwable ex) {
            nowLight = false;
        }
        light = nowLight;
        if (dressedLight == null || dressedLight != nowLight) {
            if (dressedLight != null) GlassLook.dressAgain();
            dressedLight = nowLight;
        }
        // The buttons that change their picture, morphing between the two.
        for (View button : GlassLook.all(root, "image_options_button")) {
            GlassMorph.follow(button, MorphIcon.CHEVRON_TO_CLOSE, GlassMorph.CLOSED);
        }
        for (View button : GlassLook.all(root, "image_gif_controls")) {
            GlassMorph.follow(button, MorphIcon.PAUSE_TO_PLAY, GlassMorph.PLAY);
        }
        for (View button : GlassLook.all(root, "image_gif_volume")) {
            GlassMorph.follow(button, MorphIcon.SOUND_TO_MUTE, GlassMorph.MUTED);
        }
        for (View actions : GlassLook.all(root, ACTIONS)) {
            if (on) {
                float radius = 999 * density;
                GlassLook.wear(actions, () -> pane(radius, density, true));
                lift(actions, density);
                if (actions.getElevation() != 0) actions.setElevation(0);
                round(actions, radius);
                if (!frosted.containsKey(actions)) {
                    frosted.put(actions, Frost.behind(actions, true));
                }
                ink(actions, true, 6);
            } else {
                ink(actions, false, 6);
                unfloat(actions);
                GlassLook.giveBack(actions);
                if (frosted.remove(actions) == Boolean.TRUE) {
                    Frost.behind(actions, false);
                }
                if (actions.getClipToOutline()) actions.setClipToOutline(false);
            }
        }
        for (String name : ACTION_BUTTONS) {
            for (View button : GlassLook.all(root, name)) {
                if (on) GlassMotion.pressable(button); else GlassMotion.unpressable(button);
            }
        }
        // Sync paints a view of its own behind the details sheet as it is dragged, darker the
        // further it is pulled up, which covered the glass with Sync's old panel. It is taken
        // away on every frame, since Sync paints it afresh on every frame of a drag.
        for (View behind : GlassLook.all(root, "bottom")) {
            if (on) {
                if (behind.getBackground() != null) behind.setBackground(null);
            }
        }

        // The button opening and closing the details sheet turns with the sheet as it moves,
        // rather than once it has stopped: Sync only changes its picture when the sheet settles.
        for (View sheet : GlassLook.all(root, SHEET)) {
            float open = openness(sheet);
            if (open > 0f && open < 1f) {
                for (View button : GlassLook.all(root, "image_options_button")) {
                    GlassMorph.hold(button, open);
                }
            }
        }

        // The details sheet stops above the navigation bar, so a pane squared off at its foot
        // read as reaching for an edge it never meets. It floats instead, rounded all round and
        // in from the sides and the bottom, and its contents are padded by as much.
        for (View sheet : GlassLook.all(root, SHEET)) {
            // With buttons only there is no pane to keep the buttons inside or concentric with,
            // so they are padded in only enough to clear the screen's edge, where Sync lays the
            // first one out.
            int side = Math.round(GlassConfig.sideDp * density * (GlassConfig.mediaFill == 0 ? 0.5f : 1f));
            if (on) {
                float radius = (GlassConfig.cornerDp + 8) * density;
                GlassLook.wear(sheet, () -> new Floating(pane(radius, density, false), side));
                pad(sheet, side);
                readable(sheet, density);
                keepInSight(sheet);
                ink(sheet, true, 12);
            } else {
                GlassLook.giveBack(sheet);
                pad(sheet, 0);
                even(sheet, 0, 0);
                drop(sheet, 0);
                ink(sheet, false, 12);
            }
        }
        // The other buttons' bubbles, as laid out, which the details button's is drawn to match.
        for (String name : BUBBLES) {
            if ("image_options_button".equals(name)) continue;
            for (View button : GlassLook.all(root, name)) {
                if (button.getVisibility() == View.VISIBLE && button.getHeight() > 0) {
                    peer = Math.min(button.getWidth(), button.getHeight());
                    break;
                }
            }
        }
        for (String name : BUBBLES) {
            for (View button : GlassLook.all(root, name)) {
                if (on) {
                    // The details button is twice as tall as the others, and a bubble filling it
                    // reached up into the scrub bar's row. Its bubble is drawn the size of theirs.
                    boolean details = "image_options_button".equals(name);
                    GlassLook.wear(button, () -> details ? smallBubble(density) : bubble(density, true));
                    // Sized again whenever the others' size is known or changes.
                    Drawable worn = button.getBackground();
                    if (details && worn != null && !Integer.valueOf(peer).equals(sizedTo.get(button))) {
                        sizedTo.put(button, peer);
                        android.graphics.Rect at = new android.graphics.Rect(worn.getBounds());
                        worn.setBounds(0, 0, 0, 0);
                        worn.setBounds(at);
                        button.invalidate();
                    }
                    GlassMotion.pressable(button);
                    // The details button draws its own morphing chevron, already sized.
                    if (button instanceof android.widget.ImageView
                            && !"image_options_button".equals(name)) {
                        sizeIcon((android.widget.ImageView) button, density);
                    }
                } else {
                    GlassLook.giveBack(button);
                    GlassMotion.unpressable(button);
                    if (button instanceof android.widget.ImageView) {
                        unsizeIcon((android.widget.ImageView) button);
                    }
                }
            }
        }
        // The seek bar's own strip is left as it is: it sits on the edge of the details pane,
        // and a pane of its own was taller than the bar and overlapped it.
        for (View track : GlassLook.all(root, SEEK_TRACK)) {
            unfloat(track);
            GlassLook.giveBack(track);
            // With the buttons in their round outlines, the knob reached down into the top of
            // their circles, so the bar is lifted clear of them. Sync's own buttons have no
            // outline and the bar stays where Sync put it.
            // Over the video it is the bar that moves; on a pane the buttons move down instead.
            float lift = on && GlassConfig.mediaFill == 0 ? -SEEK_LIFT_DP * density : 0f;
            if (track.getTranslationY() != lift) track.setTranslationY(lift);
        }
        for (View seek : GlassLook.all(root, SEEK)) {
            // The bar runs along the top of the details pane, inside its rounded corners, so its
            // ends crossed the curve and stood out past the glass. Its track is kept to the
            // straight part of the pane's edge, the same at both ends.
            if (seek instanceof SeekBar) {
                int inset = on && GlassConfig.mediaFill != 0 ? Math.round(GlassConfig.sideDp * density
                        + (GlassConfig.cornerDp + 8) * density * 0.5f) : 0;
                padSides(seek, inset, inset);
            }
            // The bar itself as glass: an etched track, the knob a bead of glass.
            if (seek instanceof SeekBar) {
                // In the app's mode: on a light pane, dark ink; with buttons only, a band of
                // light glass of its own, since it sits on the video itself.
                if (on) GlassScrub.dress((SeekBar) seek, density, light, GlassConfig.mediaFill != 0);
                else GlassScrub.undress((SeekBar) seek);
            }
        }
        // The spinners: a bright arc over a faint glass track, and in the viewer a disc of its
        // glass behind them, as its buttons have. The album's is too small for a disc.
        for (String name : SPINNERS) {
            for (View spinner : GlassLook.all(root, name)) {
                if (!on || !(spinner instanceof
                        com.google.android.material.progressindicator.BaseProgressIndicator)) continue;
                if (spun.containsKey(spinner)) continue;
                spun.put(spinner, true);
                try {
                    com.google.android.material.progressindicator.BaseProgressIndicator indicator =
                            (com.google.android.material.progressindicator.BaseProgressIndicator) spinner;
                    indicator.s(Color.WHITE);
                    indicator.u(0x33FFFFFF);
                } catch (Throwable ex) {
                    app.morphe.extension.shared.Logger.printInfo(
                            () -> "glass: could not color a spinner: " + ex);
                }
                Object around = spinner.getParent();
                if ("ipb_indeterminate".equals(name) && around instanceof ViewGroup) {
                    ViewGroup holder = (ViewGroup) around;
                    GlassLook.wear(holder, () -> new SpinnerDisc(holder, density));
                }
            }
        }

        // The album's toolbar is clear, and each of its buttons is a bubble of its own: a pane
        // across the whole top for a single button in one corner was mostly empty glass.
        for (View toolbar : GlassLook.all(root, TOOLBAR)) {
            if (on) {
                GlassLook.wear(toolbar, (Drawable) null);
            } else {
                GlassLook.giveBack(toolbar);
            }
            buttonsOf(toolbar, on, density, 4);
        }
        for (View tile : GlassLook.all(root, TILE_WRAPPER)) {
            if (on) {
                round(tile, GlassConfig.innerDp() * density);
            } else {
                if (tile.getClipToOutline()) tile.setClipToOutline(false);
            }
        }
        // The album's grid holds its tiles in rows of its own, which the walk for ids stops
        // short of, so its tiles are reached through it.
        for (View grid : GlassLook.all(root, "image_grid")) {
            if (!(grid instanceof ViewGroup)) continue;
            ViewGroup tiles = (ViewGroup) grid;
            for (int at = 0; at < tiles.getChildCount(); at++) {
                View tile = tiles.getChildAt(at).findViewById(GlassLook.id(TILE_WRAPPER));
                if (tile == null) continue;
                if (on) {
                    round(tile, GlassConfig.innerDp() * density);
                    GlassLook.wear(tile, () -> new android.graphics.drawable.ColorDrawable(TILE));
                    GlassMotion.pressable(tiles.getChildAt(at));
                } else {
                    GlassLook.giveBack(tile);
                    if (tile.getClipToOutline()) tile.setClipToOutline(false);
                    GlassMotion.unpressable(tiles.getChildAt(at));
                }
            }
        }
    }

    /** Gives every button in a toolbar a bubble, or takes it away. */
    private static void buttonsOf(View view, boolean on, float density, int depth) {
        if (!(view instanceof ViewGroup) || depth == 0) {
            return;
        }
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            String name = child.getClass().getName();
            if (child instanceof android.widget.ImageButton || name.contains("ActionMenuItemView")) {
                if (on) {
                    GlassLook.wear(child, () -> bubble(density, false));
                    GlassMotion.pressable(child);
                    if (child instanceof android.widget.ImageButton) {
                        sizeIcon((android.widget.ImageButton) child, density);
                    }
                } else {
                    GlassLook.giveBack(child);
                    GlassMotion.unpressable(child);
                    if (child instanceof android.widget.ImageButton) {
                        unsizeIcon((android.widget.ImageButton) child);
                    }
                }
            } else {
                buttonsOf(child, on, density, depth - 1);
            }
        }
    }

    /** Each button's own padding and scaling, before its icon was sized to its bubble. */
    private static final Map<View, Object[]> iconsSized = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * An icon at about half the bubble it sits in, as Material draws one: Sync's own padding left
     * the icon filling nearly all of the circle drawn round it.
     */
    private static void sizeIcon(android.widget.ImageView button, float density) {
        int width = button.getWidth();
        int height = button.getHeight();
        if (width == 0 || height == 0) return;
        // The bubble is inset from the button's bounds by its edge.
        int circle = Math.min(width, height) - Math.round(4 * density);
        int icon = Math.round(circle * 0.5f);
        int across = Math.max(0, (width - icon) / 2);
        int down = Math.max(0, (height - icon) / 2);
        if (button.getPaddingLeft() == across && button.getPaddingTop() == down
                && button.getScaleType() == android.widget.ImageView.ScaleType.FIT_CENTER) {
            return;
        }
        if (!iconsSized.containsKey(button)) {
            iconsSized.put(button, new Object[] {new int[] {button.getPaddingLeft(),
                    button.getPaddingTop(), button.getPaddingRight(), button.getPaddingBottom()},
                    button.getScaleType()});
        }
        button.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        button.setPadding(across, down, across, down);
    }

    private static void unsizeIcon(android.widget.ImageView button) {
        Object[] was = iconsSized.remove(button);
        if (was == null) return;
        int[] padding = (int[]) was[0];
        button.setPadding(padding[0], padding[1], padding[2], padding[3]);
        button.setScaleType((android.widget.ImageView.ScaleType) was[1]);
    }

    /** How far each view's own side padding was added to, so it is added once. */
    private static final Map<View, int[]> sidesPadded = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Adds this much to a view's padding at each side, in place of what was. */
    private static void padSides(View view, int left, int right) {
        int[] was = sidesPadded.get(view);
        int beforeLeft = was == null ? 0 : was[0];
        int beforeRight = was == null ? 0 : was[1];
        if (beforeLeft == left && beforeRight == right) return;
        view.setPadding(view.getPaddingLeft() - beforeLeft + left, view.getPaddingTop(),
                view.getPaddingRight() - beforeRight + right, view.getPaddingBottom());
        if (left == 0 && right == 0) sidesPadded.remove(view);
        else sidesPadded.put(view, new int[] {left, right});
        // A seek bar works out where its track is only when its size changes, so new padding on
        // one already laid out moves nothing until it is given a size again.
        if (view instanceof SeekBar && view.getWidth() > 0) {
            int l = view.getLeft(), t = view.getTop(), r = view.getRight(), b = view.getBottom();
            view.layout(l, t, r - 1, b);
            view.layout(l, t, r, b);
        }
    }

    /** How far each view's own padding was added to, so it is added once. */
    private static final Map<View, Integer> padded = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Adds this much to a view's padding at the sides and the foot, in place of what was. */
    private static void pad(View view, int by) {
        Integer was = padded.get(view);
        int already = was == null ? 0 : was;
        if (already == by) return;
        view.setPadding(view.getPaddingLeft() - already + by, view.getPaddingTop(),
                view.getPaddingRight() - already + by, view.getPaddingBottom() - already + by);
        if (by == 0) padded.remove(view); else padded.put(view, by);
    }

    /** Moves a full-width strip in from the sides and up from the bottom. */
    private static void lift(View view, float density) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (!(params instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) params;
        int side = Math.round(SIDE_DP * density);
        int below = Math.round(BELOW_DP * density);
        if (around.leftMargin == side && around.bottomMargin == below) return;
        if (!margins.containsKey(view)) {
            margins.put(view, new int[] {around.leftMargin, around.topMargin,
                    around.rightMargin, around.bottomMargin});
        }
        around.setMargins(side, around.topMargin, side, below);
        view.setLayoutParams(around);
    }

    private static void unfloat(View view) {
        int[] was = margins.remove(view);
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (was != null && params instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) params).setMargins(was[0], was[1], was[2], was[3]);
            view.setLayoutParams(params);
        }
    }

    private static void round(View view, float radius) {
        if (view.getClipToOutline()) return;
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View of, Outline outline) {
                outline.setRoundRect(0, 0, of.getWidth(), of.getHeight(),
                        Math.min(radius, Math.min(of.getWidth(), of.getHeight()) / 2f));
            }
        });
        view.setClipToOutline(true);
    }

    /** The fill each details pane was last given, since asking the pane needs Android 7. */
    private static final java.util.Map<Drawable, Integer> filled = new java.util.WeakHashMap<>();

    /** The glass the details are drawn on once they are open, whatever the bar is collapsed. */
    private static final int OPEN_FILL = 0x661C1C1E;

    /**
     * Nearly clear and buttons only are for the collapsed bar: over a picture the details can
     * not be read through them. The sheet's glass grows from the chosen fill to the normal one
     * as it is pulled open, following the drag rather than jumping.
     */
    private static void readable(View sheet, float density) {
        if (!(sheet.getBackground() instanceof Floating)) return;
        Drawable inner = ((Floating) sheet.getBackground()).inner;
        if (!(inner instanceof GradientDrawable)) return;
        int closed = GlassConfig.mediaFill;
        int open = (closed >>> 24) >= (OPEN_FILL >>> 24) ? closed : OPEN_FILL;
        if (closed == open) return;
        float at = Math.max(0f, openness(sheet));
        int alpha = Math.round((closed >>> 24) + ((open >>> 24) - (closed >>> 24)) * at);
        // With buttons only, the words in the sheet stay light, so the glass it grows as it is
        // pulled open stays dark in either mode.
        boolean lit = light && closed != 0;
        int fill = (alpha << 24) | (open & 0x00FFFFFF);
        if (lit) fill = paneFill(fill);
        int edge = lit ? LIGHT_EDGE : EDGE;
        GradientDrawable pane = (GradientDrawable) inner;
        Integer had = filled.get(pane);
        if (had == null || had != fill) {
            filled.put(pane, fill);
            pane.setColor(fill);
            pane.setStroke(Math.max(1, Math.round(density)),
                    (Math.round((edge >>> 24) * Math.max(at, closed == 0 ? 0f : 1f)) << 24)
                            | (edge & 0x00FFFFFF));
        }
    }

    /**
     * What a video gesture says while it is made, as one of the viewer's glass panes: frosted
     * where the phone can blur, with the light edge, and never left clear, since its words are
     * read over moving video.
     *
     * @return Whether it was dressed, which it is only in the Glass style with the viewer on.
     */
    public static boolean gesturePane(View view) {
        try {
            if (!GlassConfig.styled() || !GlassConfig.media) return false;
            float density = view.getResources().getDisplayMetrics().density;
            GradientDrawable pane = new GradientDrawable();
            pane.setCornerRadius(GlassConfig.cornerDp * density);
            pane.setColor(GlassConfig.mediaFill == 0 ? 0x661C1C1E : GlassConfig.mediaFill);
            pane.setStroke(Math.max(1, Math.round(density)), EDGE);
            view.setBackground(pane);
            Frost.behind(view, true);
            return true;
        } catch (Throwable ex) {
            return false;
        }
    }

    private static Drawable pane(float radius, float density, boolean pressable) {
        GradientDrawable pane = new GradientDrawable();
        pane.setCornerRadius(radius);
        pane.setColor(paneFill(GlassConfig.mediaFill));
        if (GlassConfig.mediaFill != 0) {
            pane.setStroke(Math.max(1, Math.round(density)), light ? LIGHT_EDGE : EDGE);
        }
        if (!pressable) return pane;
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(radius);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(light ? LIGHT_RIPPLE : RIPPLE), pane, mask);
    }

    private static Drawable topPane(float radius, float density) {
        GradientDrawable pane = new GradientDrawable();
        pane.setCornerRadii(new float[] {radius, radius, radius, radius, 0, 0, 0, 0});
        pane.setColor(GlassConfig.mediaFill);
        if (GlassConfig.mediaFill != 0) {
            pane.setStroke(Math.max(1, Math.round(density)), EDGE);
        }
        return pane;
    }

    private static Drawable bottomPane(float radius, float density) {
        GradientDrawable pane = new GradientDrawable();
        pane.setCornerRadii(new float[] {0, 0, 0, 0, radius, radius, radius, radius});
        pane.setColor(GlassConfig.mediaFill);
        if (GlassConfig.mediaFill != 0) {
            pane.setStroke(Math.max(1, Math.round(density)), EDGE);
        }
        return pane;
    }

    /**
     * A disc of the viewer's glass behind whichever of Sync's loading rings is showing, the
     * spinner or the download ring, centered on it. Sync's holder for them can fill the screen,
     * so the disc is a size of its own rather than the holder's, and nothing is drawn once
     * neither ring is showing.
     */
    private static final class SpinnerDisc extends Drawable {
        private final ViewGroup holder;
        private final float density;
        private final android.graphics.Paint paint =
                new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        SpinnerDisc(ViewGroup holder, float density) {
            this.holder = holder;
            this.density = density;
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            View ring = null;
            for (int at = 0; at < holder.getChildCount(); at++) {
                View child = holder.getChildAt(at);
                if (child instanceof android.widget.ProgressBar && child.getVisibility() == View.VISIBLE
                        && (ring == null || child.getWidth() > ring.getWidth())) {
                    ring = child;
                }
            }
            if (ring == null) return;
            float cx = ring.getX() + ring.getWidth() / 2f;
            float cy = ring.getY() + ring.getHeight() / 2f;
            float radius = 26 * density;
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(GlassConfig.mediaFill == 0 ? 0x661C1C1E : GlassConfig.mediaFill);
            canvas.drawCircle(cx, cy, radius, paint);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, density));
            paint.setColor(EDGE);
            canvas.drawCircle(cx, cy, radius - density / 2f, paint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(android.graphics.ColorFilter filter) {}
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    /** The size the player's other buttons are laid out at, or 0 before any is. */
    private static int peer;

    /** The size each details button's bubble was last drawn to match. */
    private static final Map<View, Integer> sizedTo = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The diameter to draw at before any other button has been laid out. */
    private static final float BUTTON_DP = 35;

    /** A bubble the size of the player's other buttons, centered in a button that is larger. */
    private static Drawable smallBubble(float density) {
        Drawable round = bubble(density, true);
        Drawable wrapper = new Drawable() {
            @Override
            protected void onBoundsChange(android.graphics.Rect bounds) {
                int wanted = peer > 0 ? peer : Math.round(BUTTON_DP * density);
                int size = Math.min(wanted, Math.min(bounds.width(), bounds.height()));
                int left = bounds.centerX() - size / 2;
                int top = bounds.centerY() - size / 2;
                round.setBounds(left, top, left + size, top + size);
            }

            @Override
            public void draw(android.graphics.Canvas canvas) {
                round.draw(canvas);
            }

            @Override
            protected boolean onStateChange(int[] state) {
                return round.setState(state);
            }

            @Override
            public boolean isStateful() {
                return true;
            }

            @Override
            public void setHotspot(float x, float y) {
                round.setHotspot(x, y);
            }

            @Override public void setAlpha(int alpha) { round.setAlpha(alpha); }
            @Override public void setColorFilter(android.graphics.ColorFilter filter) {
                round.setColorFilter(filter);
            }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
        // The ripple inside animates by asking to be drawn again, which has to reach the button.
        round.setCallback(new Drawable.Callback() {
            @Override public void invalidateDrawable(Drawable who) { wrapper.invalidateSelf(); }
            @Override public void scheduleDrawable(Drawable who, Runnable what, long when) {
                wrapper.scheduleSelf(what, when);
            }
            @Override public void unscheduleDrawable(Drawable who, Runnable what) {
                wrapper.unscheduleSelf(what);
            }
        });
        return wrapper;
    }

    /** @param themed Whether it follows the app's mode, as the viewer's controls do. */
    private static Drawable bubble(float density, boolean themed) {
        // Kept even where the panes are not, so the buttons can still be seen over a picture.
        int fill = GlassConfig.mediaFill == 0 ? 0x661C1C1E : GlassConfig.mediaFill;
        boolean lit = themed && light;
        Bubble round = new Bubble(lit ? lightened(fill) : fill, lit ? LIGHT_EDGE : EDGE,
                Math.max(1f, density), 2 * density, 22 * density);
        return new RippleDrawable(ColorStateList.valueOf(lit ? LIGHT_RIPPLE : RIPPLE), round, null);
    }

    /** A dark glass fill as light glass, a little more opaque, since dark ink is read through it. */
    private static int lightened(int fill) {
        int alpha = Math.min(0xF2, (fill >>> 24) * 2);
        return (alpha << 24) | LIGHT_GLASS;
    }

    /** The fill for the viewer's panes, in the app's mode. */
    private static int paneFill(int fill) {
        return light && fill != 0 ? lightened(fill) : fill;
    }

    /** What each text and icon in the controls had before it was inked, to be given back. */
    private static final Map<View, Object> inked = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The controls' words and icons in dark ink while they are light glass, and as Sync drew them
     * otherwise. Only words Sync drew light are inked, so a link or a flair keeps its color, and
     * only icons that are not pictures: a thumbnail or an avatar in the details is left alone.
     */
    private static void ink(View view, boolean on, int depth) {
        boolean wanted = on && light;
        if (view instanceof android.widget.TextView) {
            // Words only go dark on a pane: with buttons only they are read over the video.
            if (GlassConfig.mediaFill == 0) wanted = false;
            android.widget.TextView text = (android.widget.TextView) view;
            if (wanted) {
                if (!inked.containsKey(text)) {
                    ColorStateList had = text.getTextColors();
                    if (luminance(had.getDefaultColor()) < 0.6) return;
                    inked.put(text, had);
                }
                if (text.getCurrentTextColor() != LIGHT_INK) text.setTextColor(LIGHT_INK);
            } else if (inked.containsKey(text)) {
                text.setTextColor((ColorStateList) inked.remove(text));
            }
            return;
        }
        if (view instanceof android.widget.ImageView && inkable(view)) {
            android.widget.ImageView icon = (android.widget.ImageView) view;
            if (wanted) {
                if (!inked.containsKey(icon)) {
                    ColorStateList had = icon.getImageTintList();
                    inked.put(icon, had == null ? NO_TINT : had);
                }
                ColorStateList dark = ColorStateList.valueOf(LIGHT_INK);
                if (icon.getImageTintList() == null
                        || icon.getImageTintList().getDefaultColor() != LIGHT_INK) {
                    icon.setImageTintList(dark);
                }
                if (icon.getDrawable() instanceof MorphIcon) {
                    ((MorphIcon) icon.getDrawable()).setColor(LIGHT_INK);
                }
            } else if (inked.containsKey(icon)) {
                Object had = inked.remove(icon);
                ColorStateList tint = had == NO_TINT ? null : (ColorStateList) had;
                icon.setImageTintList(tint);
                if (icon.getDrawable() instanceof MorphIcon) {
                    ((MorphIcon) icon.getDrawable()).setColor(
                            tint == null ? Color.WHITE : tint.getDefaultColor());
                }
            }
            return;
        }
        if (view instanceof ViewGroup && depth > 0) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                ink(group.getChildAt(at), on, depth - 1);
            }
        }
    }

    /** Stands for an icon that had no tint of its own, since a map cannot hold one as null. */
    private static final Object NO_TINT = new Object();

    /** Whether an image is one of the controls' icons, by its id, rather than a picture. */
    private static boolean inkable(View view) {
        if (view.getId() == View.NO_ID) return false;
        String name;
        try {
            name = view.getResources().getResourceEntryName(view.getId());
        } catch (Throwable ex) {
            return false;
        }
        for (String button : BUBBLES) if (button.equals(name)) return true;
        for (String button : ACTION_BUTTONS) if (button.equals(name)) return true;
        return false;
    }

    private static double luminance(int color) {
        return (0.2126 * Color.red(color) + 0.7152 * Color.green(color)
                + 0.0722 * Color.blue(color)) / 255.0;
    }

    /**
     * The details pane, floated in from the sides and up from its foot. While the sheet only
     * peeks, its foot is below the screen, which left the pane squared off at the screen's edge;
     * the pane's foot is kept above the bottom of the screen instead, so it is rounded all round
     * wherever the sheet stands.
     */
    static final class Floating extends Drawable {
        final Drawable inner;
        private final int side;
        /** How much of the pane is below the screen, which its foot is drawn above. */
        int hidden;
        /**
         * Where the pane's foot goes so that its lower corners are concentric with the leftmost
         * button, measured from the top of the sheet, or -1 to leave it where the sheet's is.
         */
        int foot = -1;

        Floating(Drawable inner, int side) {
            this.inner = inner;
            this.side = side;
            inner.setCallback(new Drawable.Callback() {
                @Override public void invalidateDrawable(Drawable who) { invalidateSelf(); }
                @Override public void scheduleDrawable(Drawable who, Runnable what, long when) {
                    scheduleSelf(what, when);
                }
                @Override public void unscheduleDrawable(Drawable who, Runnable what) {
                    unscheduleSelf(what);
                }
            });
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            // Where the foot is below the screen, the pane stops just above the navigation bar
            // rather than a side's width above it, which left the buttons hard against its foot.
            int bottom = hidden > 0 ? bounds.bottom - hidden : bounds.bottom - side;
            if (foot >= 0) bottom = Math.min(bottom, bounds.top + foot);
            bottom = Math.max(bounds.top, bottom);
            inner.setBounds(bounds.left + side, bounds.top, bounds.right - side, bottom);
            inner.draw(canvas);
        }

        @Override
        public boolean getPadding(android.graphics.Rect padding) {
            padding.set(0, 0, 0, 0);
            return false;
        }

        @Override public void setAlpha(int alpha) { inner.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) {
            inner.setColorFilter(filter);
        }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    /** Keeps the details pane's foot on the screen, above the navigation bar, as the sheet moves. */
    private static void keepInSight(View sheet) {
        if (!(sheet.getBackground() instanceof Floating)) return;
        Floating pane = (Floating) sheet.getBackground();
        int[] at = new int[2];
        sheet.getLocationInWindow(at);
        View root = sheet.getRootView();
        int below = 0;
        android.view.WindowInsets insets = root.getRootWindowInsets();
        if (insets != null) below = insets.getStableInsetBottom();
        int hidden = Math.max(0, at[1] + sheet.getHeight() - (root.getHeight() - below));
        // A foot that is on the screen but inside the side's margin is drawn as hidden as well,
        // so the pane never drops below the navigation bar's top.
        int side = Math.round(GlassConfig.sideDp * sheet.getResources().getDisplayMetrics().density
                * (GlassConfig.mediaFill == 0 ? 0.5f : 1f));
        if (hidden > 0 && hidden < side) hidden = side;
        if (hidden != pane.hidden) {
            pane.hidden = hidden;
            pane.invalidateSelf();
        }
        concentric(sheet, pane, side, openness(sheet));
    }

    /** The pane's corner radius as last set, so it is only set again when it changes. */
    private static final Map<Drawable, Integer> cornered = new WeakHashMap<>();

    /** What each sheet's sides were padded by, beyond {@link #pad}, to even the gaps out. */
    private static final Map<View, int[]> evened = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The gap between the end buttons and the pane's sides and foot. */
    private static final float GAP_DP = 10;

    /**
     * Lays the pane round its end buttons with one gap on every side: from the leftmost button to
     * the pane's left edge, from the rightmost to its right edge, and from both to its foot while
     * the sheet only peeks. The corners are the buttons' radius plus that gap, so both end
     * buttons sit centered in the curves. Sync lays the two ends out at different distances from
     * the sheet's sides, so each side's padding is worked out on its own.
     *
     * @param open How far the sheet is open, from 0 where it peeks, or below 0 where it cannot open.
     */
    private static void concentric(View sheet, Floating pane, int side, float open) {
        if (!(pane.inner instanceof GradientDrawable) || GlassConfig.mediaFill == 0) {
            even(sheet, 0, 0);
            drop(sheet, 0);
            return;
        }
        float density = sheet.getResources().getDisplayMetrics().density;
        // On a pane, the buttons go down rather than the bar up, which would leave the bar on
        // the pane's top edge; the pane's foot follows them, being worked out from where they are.
        drop(sheet, Math.round(SEEK_LIFT_DP * density));
        View first = null;
        View last = null;
        int[] at = new int[2];
        int least = Integer.MAX_VALUE;
        int most = Integer.MIN_VALUE;
        for (String name : BUBBLES) {
            for (View button : GlassLook.all(sheet, name)) {
                if (!button.isShown() || button.getWidth() == 0) continue;
                button.getLocationInWindow(at);
                if (at[0] < least) {
                    least = at[0];
                    first = button;
                }
                if (at[0] + button.getWidth() > most) {
                    most = at[0] + button.getWidth();
                    last = button;
                }
            }
        }
        int foot = -1;
        if (first != null && last != null) {
            int[] sheetAt = new int[2];
            sheet.getLocationInWindow(sheetAt);
            int gap = Math.round(GAP_DP * density);
            int firstRadius = drawnRadius(first, density);
            int lastRadius = drawnRadius(last, density);
            first.getLocationInWindow(at);
            int firstMiddleX = at[0] - sheetAt[0] + first.getWidth() / 2;
            int middleY = at[1] - sheetAt[1] + first.getHeight() / 2;
            last.getLocationInWindow(at);
            int lastMiddleX = at[0] - sheetAt[0] + last.getWidth() / 2;
            // How far each end is from where it should be, which the padding on that side makes up.
            int leftOff = (side + gap) - (firstMiddleX - firstRadius);
            int rightOff = (lastMiddleX + lastRadius) - (sheet.getWidth() - side - gap);
            int[] had = evened.get(sheet);
            int left = (had == null ? 0 : had[0]) + leftOff;
            int right = (had == null ? 0 : had[1]) + rightOff;
            // With one button showing, as while the sheet peeks with only its chevron, it is both
            // the first and the last, and only the side it sits on can be made up: correcting the
            // other added the same error every frame, without end, until the row was ten million
            // pixels wide and everything on it was pushed off the pane.
            if (first == last) {
                boolean onTheRight = firstMiddleX > sheet.getWidth() / 2;
                if (onTheRight) left = had == null ? 0 : had[0];
                else right = had == null ? 0 : had[1];
            }
            // And never more than half the sheet on either side, whatever the reading.
            int limit = sheet.getWidth() / 2;
            left = Math.max(-limit, Math.min(limit, left));
            right = Math.max(-limit, Math.min(limit, right));
            even(sheet, left, right);
            int radius = Math.max(firstRadius, lastRadius) + gap;
            Integer was = cornered.get(pane.inner);
            if (was == null || was != radius) {
                cornered.put(pane.inner, radius);
                ((GradientDrawable) pane.inner).setCornerRadius(radius);
            }
            int snug = middleY + firstRadius + gap;
            int own = sheet.getHeight() - side;
            foot = open <= 0f ? snug : Math.round(snug + (own - snug) * Math.min(1f, open));
        }
        if (foot != pane.foot) {
            pane.foot = foot;
            pane.invalidateSelf();
        }
    }

    /** The radius a button's bubble is drawn at, as {@link #bubble} and {@link #smallBubble} draw it. */
    private static int drawnRadius(View button, float density) {
        int across = Math.min(button.getWidth(), button.getHeight());
        if ("image_options_button".equals(nameOf(button))) {
            across = Math.min(across, peer > 0 ? peer : Math.round(BUTTON_DP * density));
        }
        return Math.round(Math.max(0f, Math.min(22 * density, across / 2f - 2 * density)));
    }

    @androidx.annotation.Nullable
    private static String nameOf(View view) {
        if (view.getId() == View.NO_ID) return null;
        try {
            return view.getResources().getResourceEntryName(view.getId());
        } catch (Throwable ex) {
            return null;
        }
    }

    /** Pads a sheet's sides by this much beyond what {@link #pad} gave it, in place of what was. */
    /** What each sheet's top padding was raised by, to clear the bar over its buttons. */
    private static final Map<View, Integer> dropped = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Moves what the sheet holds down by {@code by}, taking back whatever it was moved before. */
    private static void drop(View sheet, int by) {
        Integer had = dropped.get(sheet);
        int before = had == null ? 0 : had;
        if (before == by) return;
        sheet.setPadding(sheet.getPaddingLeft(), sheet.getPaddingTop() - before + by,
                sheet.getPaddingRight(), sheet.getPaddingBottom());
        if (by == 0) dropped.remove(sheet);
        else dropped.put(sheet, by);
    }

    private static void even(View sheet, int left, int right) {
        int[] had = evened.get(sheet);
        int beforeLeft = had == null ? 0 : had[0];
        int beforeRight = had == null ? 0 : had[1];
        if (Math.abs(left - beforeLeft) < 1 && Math.abs(right - beforeRight) < 1) return;
        sheet.setPadding(sheet.getPaddingLeft() - beforeLeft + left, sheet.getPaddingTop(),
                sheet.getPaddingRight() - beforeRight + right, sheet.getPaddingBottom());
        if (left == 0 && right == 0) evened.remove(sheet);
        else evened.put(sheet, new int[] {left, right});
    }
}
