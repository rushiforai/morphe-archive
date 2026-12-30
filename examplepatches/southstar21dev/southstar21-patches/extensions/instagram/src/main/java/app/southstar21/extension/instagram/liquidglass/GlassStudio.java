package app.southstar21.extension.instagram.liquidglass;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import app.southstar21.extension.instagram.ui.PatchIcons;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.southstar21.extension.shared.liquidglass.Jelly;
import app.southstar21.extension.shared.settings.Motion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.shared.settings.RestartSplash;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.ui.StudioBase;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.instagram.ui.Restart;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The Liquid Glass page (the Glass studio): the real glass of the header, Reels, the share menu and
 * comments on previews you swipe between, the feel every place shares (styles, Frost, Milk and Rim
 * light), and a list of every place the glass can be, each with its switch. A place opens its own
 * small page: its preview, its own few settings, and its own feel if it should differ. The tab bar
 * is on the list too and opens its own editor, the Glass garage. Nothing is stored until Apply,
 * which says what waits for a restart.
 */
final class GlassStudio extends StudioBase {
    private static final String[] NAMES = {"Header", "Reels", "Share menu", "Comments"};
    private static final String[] ON_NAMES = {"Header glass", "Reels glass", "Glass share menu", "Glass comments"};
    /** Chats have a page of their own but no preview and no feel of their own: they take the Header's. */
    private static final int CHATS = 4;
    private static final String[] PAGE_NAMES = {"Header", "Reels", "Share menu", "Comments", "Chats"};
    private static final String[] PAGE_ICONS = {"home", "reels", "share", "comment", "message"};
    private static final String[] PAGE_LINES = {
            "The top of Home and Explore blurs what scrolls under it",
            "Reels run behind the bar, with a frosted strip under the caption",
            "The share sheet becomes frosted glass",
            "The comments sheet becomes frosted glass",
            "The top bar and the message bar of a chat"};
    private static final BooleanSetting[] ON = {LiquidGlassNavBarPatch.HEADER_BLUR, LiquidGlassNavBarPatch.REELS_BLUR,
            LiquidGlassNavBarPatch.GLASS_SHARE_MENU, LiquidGlassNavBarPatch.GLASS_COMMENTS};
    /** Name, Frost, Milk, Rim light. */
    private static final Object[][] STYLES = {{"iOS 26", 4, 5, 6}, {"Crystal", 1, 2, 9}, {"Frosted", 9, 6, 4},
            {"Mist", 7, 8, 3}};

    private final Map<String, Integer> stored = new HashMap<>();
    private final Map<String, Integer> draft = new HashMap<>();
    private final List<Setting> settings = new ArrayList<>();

    /** The patch's icon on the home row it was opened from (it flies in from there), or null. */
    private final View fromIcon;
    /** The patch's icon here, in the switch card at the top. */
    private ImageView headTile;
    private TextView subtitle, partName, feelNote;
    private LinearLayout dots, styleRow, masterCard;
    private final FrameLayout[] frames = new FrameLayout[4];
    private final NavbarPreview[] previews = new NavbarPreview[4];
    /** Every preview: the home page's four and those on the places' pages. */
    private final List<NavbarPreview> allPreviews = new ArrayList<>();
    /** Each place's page, built the first time it opens; the Chats page is the last. */
    private final LinearLayout[] partPages = new LinearLayout[5];
    /** The places' rows on the home page, and the tab bar's and the screen edges'. */
    private final LinearLayout[] placeRows = new LinearLayout[5];
    private LinearLayout tabRow, edgesRow;
    /** The Own feel row on each place's page, once it's built. */
    private final LinearLayout[] ownRows = new LinearLayout[4];
    /** Every switch for a setting: a place's switch is on its row and on its page, and they move together. */
    private final Map<BooleanSetting, List<SpringSwitch>> switches = new HashMap<>();
    /** Sets each slider from the draft again, after a reset. */
    private final List<Runnable> refreshers = new ArrayList<>();
    /** The preview in the middle of the home page's carousel. */
    private int part;
    /** The place whose page was opened last, for the help sheet. */
    private int shownPart;
    private boolean comparing;

    private GlassStudio(Activity activity, int part, Runnable onClose, View fromIcon) {
        super(activity, onClose);
        this.fromIcon = fromIcon;
        this.part = part;
        settings.add(LiquidGlassNavBarPatch.EFFECTS.enabled);
        for (BooleanSetting s : ON) settings.add(s);
        settings.add(GlassLook.FROST);
        settings.add(GlassLook.MILK);
        settings.add(GlassLook.RIM);
        for (int i = 0; i < 4; i++) {
            settings.add(GlassLook.PART_OWN[i]);
            settings.add(GlassLook.PART_FROST[i]);
            settings.add(GlassLook.PART_MILK[i]);
            settings.add(GlassLook.PART_RIM[i]);
        }
        settings.add(GlassLook.HEADER_REACH);
        settings.add(GlassLook.EDGE_ONLY);
        settings.add(GlassLook.THIN_TOP_EDGE);
        settings.add(LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS);
        settings.add(LiquidGlassNavBarPatch.WHITE_HEADER_TITLE);
        settings.add(GlassLook.REELS_STRIP);
        settings.add(LiquidGlassNavBarPatch.REELS_FROSTED_STRIP);
        settings.add(LiquidGlassNavBarPatch.REELS_CLEAR_GLASS);
        settings.add(LiquidGlassNavBarPatch.REELS_LIGHT_BAR);
        settings.add(LiquidGlassNavBarPatch.REELS_FULL_SCREEN);
        settings.add(LiquidGlassNavBarPatch.REELS_GLASS_SEEK);
        settings.add(LiquidGlassNavBarPatch.REELS_GLASS_BUTTONS);
        settings.add(LiquidGlassNavBarPatch.REELS_SEEK_ALWAYS);
        settings.add(LiquidGlassNavBarPatch.REELS_SEEK_HAPTICS);
        settings.add(GlassLook.SHARE_ROUND);
        settings.add(GlassLook.SHARE_BUTTONS);
        settings.add(GlassLook.COMMENTS_ROUND);
        settings.add(GlassLook.COMMENTS_FIELD);
        settings.add(LiquidGlassNavBarPatch.GLASS_CHATS);
        settings.add(LiquidGlassNavBarPatch.CHATS_BLUR);
        settings.add(LiquidGlassNavBarPatch.FROSTED_EDGES);
        settings.add(LiquidGlassNavBarPatch.JELLY);
        for (Setting s : settings) stored.put(s.key, read(s));
        draft.putAll(stored);
    }

    /**
     * Opens the studio, and the page of the place that has {@code focus} if it's on one. {@code
     * fromIcon} is the patch's icon it was opened from, which flies into the studio's own, or null.
     */
    static void open(Activity activity, Setting focus, Runnable onClose, View fromIcon) {
        int page = pageOf(focus);
        GlassStudio studio = new GlassStudio(activity, page >= 0 && page < CHATS ? page : GlassLook.HEADER, onClose,
                fromIcon);
        studio.show();
        if (page >= 0) studio.root.postDelayed(() -> studio.openPart(page), 480);
    }

    /** The place whose page has {@code s}, or -1 for a setting on the home page. */
    private static int pageOf(Setting s) {
        if (s == null || s == LiquidGlassNavBarPatch.EFFECTS.enabled || s == GlassLook.FROST || s == GlassLook.MILK
                || s == GlassLook.RIM || s == LiquidGlassNavBarPatch.FROSTED_EDGES
                || s == LiquidGlassNavBarPatch.JELLY) return -1;
        if (s == LiquidGlassNavBarPatch.GLASS_CHATS || s == LiquidGlassNavBarPatch.CHATS_BLUR) return CHATS;
        for (int i = 0; i < 4; i++) {
            if (s == GlassLook.PART_OWN[i] || s == GlassLook.PART_FROST[i] || s == GlassLook.PART_MILK[i]
                    || s == GlassLook.PART_RIM[i]) return i;
        }
        return partOf(s);
    }

    private static int partOf(Setting s) {
        if (s == null) return GlassLook.HEADER;
        if (s == LiquidGlassNavBarPatch.REELS_BLUR || s == LiquidGlassNavBarPatch.REELS_FULL_SCREEN
                || s == LiquidGlassNavBarPatch.REELS_FROSTED_STRIP
                || s == LiquidGlassNavBarPatch.REELS_CLEAR_GLASS || s == LiquidGlassNavBarPatch.REELS_GLASS_SEEK
                || s == LiquidGlassNavBarPatch.REELS_LIGHT_BAR
                || s == LiquidGlassNavBarPatch.REELS_GLASS_BUTTONS
                || s == LiquidGlassNavBarPatch.REELS_SEEK_ALWAYS
                || s == LiquidGlassNavBarPatch.REELS_SEEK_HAPTICS
                || s == GlassLook.REELS_STRIP) return GlassLook.REELS;
        if (s == LiquidGlassNavBarPatch.GLASS_SHARE_MENU || s == GlassLook.SHARE_ROUND || s == GlassLook.SHARE_BUTTONS) {
            return GlassLook.SHARE;
        }
        if (s == LiquidGlassNavBarPatch.GLASS_COMMENTS || s == GlassLook.COMMENTS_ROUND
                || s == GlassLook.COMMENTS_FIELD) return GlassLook.COMMENTS;
        return GlassLook.HEADER;
    }

    // region Values

    private static int read(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get() ? 1 : 0;
        return ((IntSetting) s).get();
    }

    private static void write(Setting s, int v) {
        if (s instanceof BooleanSetting) ((BooleanSetting) s).set(v != 0);
        else ((IntSetting) s).set(v);
    }

    private static int defaultOf(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).getDefault() ? 1 : 0;
        return ((IntSetting) s).getDefault();
    }

    private int v(Setting s) {
        Integer v = draft.get(s.key);
        return v != null ? v : read(s);
    }

    private boolean b(BooleanSetting s) {
        return v(s) != 0;
    }

    private void put(Setting s, int value) {
        draft.put(s.key, value);
        changedDraft();
    }

    /** Everything that shows the draft, after it changed. */
    private void changedDraft() {
        GlassLook.setDraft(draft);
        for (NavbarPreview preview : allPreviews) preview.studioChanged();
        updateStatus();
        for (Map.Entry<View, BooleanSetting> e : parents.entrySet()) {
            e.getKey().setVisibility(b(e.getValue()) ? View.VISIBLE : View.GONE);
        }
        // A place's switch on its row and on its page show the same.
        for (Map.Entry<BooleanSetting, List<SpringSwitch>> e : switches.entrySet()) {
            boolean on = b(e.getKey());
            for (SpringSwitch sw : e.getValue()) if (sw.isChecked() != on) sw.setChecked(on, true);
        }
        updatePlaces();
    }

    /** Rows that only mean something while another switch is on, and that switch (see {@link #shownWhen}). */
    private final Map<View, BooleanSetting> parents = new java.util.WeakHashMap<>();

    /** Shows {@code row} only while {@code parent} is on in the draft, as the menu does. */
    private View shownWhen(View row, BooleanSetting parent) {
        parents.put(row, parent);
        row.setVisibility(b(parent) ? View.VISIBLE : View.GONE);
        return row;
    }

    @Override
    protected List<Setting> changed() {
        return changedOf(settings, s -> !stored.get(s.key).equals(draft.get(s.key)));
    }

    // endregion

    // region Window

    private void show() {
        dialog = newDialog();
        root = newRoot();

        LinearLayout list = new LinearLayout(activity);
        scroll = addScroll(list);

        Fluid.Glass band = addBand(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(100),
                Gravity.TOP));
        FrameLayout top = addTopRow(this::showHelp, this::askReset);

        // The bottom: Apply on a floating glass bar.
        apply = applyText(() -> {
            if (changes() > 0) applySheet();
        });
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        barLp.setMarginStart(dp(16));
        barLp.setMarginEnd(dp(16));
        addBar(apply, barLp);

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            // Side bars and cutouts too (landscape, three button navigation), as the garage does.
            Bars bars = Bars.system(insets);
            int t = bars.top, b = bars.bottom, l = bars.left, r = bars.right;
            ((FrameLayout.LayoutParams) band.getLayoutParams()).height = t + dp(84);
            // The round buttons and the title where the menu's pages and the garage have them.
            FrameLayout.LayoutParams topLp = (FrameLayout.LayoutParams) top.getLayoutParams();
            topLp.topMargin = t;
            topLp.leftMargin = l;
            topLp.rightMargin = r;
            barLp.bottomMargin = b + dp(18);
            barLp.leftMargin = l + dp(16);
            barLp.rightMargin = r + dp(16);
            padPages(l, t + dp(54), r, b + dp(110));
            root.requestLayout();
            return insets.consumeSystemWindowInsets();
        });

        buildContent(list);

        host = new FrameLayout(activity);
        host.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        fillWindow(false);
        // If Instagram's activity goes with the studio still open, the dismiss listener never runs:
        // the real glass must still go back to the stored values when the studio's window goes.
        host.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                GlassLook.setDraft(null);
            }
        });
        dialog.setOnDismissListener(d -> {
            uncoverMenu();
            // The real glass goes back to the stored values.
            GlassLook.setDraft(null);
            if (onClose != null) onClose.run();
        });
        updateStatus();
        root.setAlpha(0f);
        root.setScaleX(0.94f);
        root.setScaleY(0.94f);
        dialog.show();
        // The patch's icon flies in from its row once the page is laid out.
        if (fromIcon != null) {
            root.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    root.getViewTreeObserver().removeOnPreDrawListener(this);
                    // After the first frame, which is a heavy one: started now, it would skip ahead.
                    // Its landing spot stays empty until then.
                    if (headTile != null) headTile.setAlpha(0f);
                    root.post(() -> root.postOnAnimation(() -> {
                        if (!flyIcon(true, null) && headTile != null) headTile.setAlpha(1f);
                    }));
                    return true;
                }
            });
        }
        growIn()
                // Over the whole screen now: the stages under it pause.
                .withEndAction(() -> {
                    if (!closing && covered == null) covered = NavbarPreview.cover(root);
                }).start();
    }

    /** The stages under the studio, paused while it covers them (see NavbarPreview#cover). */
    private Object covered;

    private void uncoverMenu() {
        if (covered == null) return;
        NavbarPreview.uncover(covered);
        covered = null;
    }

    @Override
    protected void close() {
        if (closing) return;
        closing = true;
        // What's under the studio shows again as it fades away.
        uncoverMenu();
        Runnable dismiss = () -> {
            if (dialog.isShowing()) dialog.dismiss();
        };
        // The icon flies back into its row as the studio fades; it closes once it has landed.
        boolean flying = flyIcon(false, dismiss);
        shrinkOut().withEndAction(flying ? null : dismiss).start();
    }

    /**
     * Flies a copy of the patch's icon between its home row and the studio's switch card, over
     * the page, hiding both icons meanwhile. Both ends are looked up on every frame: the page
     * grows in (or shrinks away) as it flies.
     *
     * @return false if there's nothing to fly (no row, or it's off screen): nothing runs then
     */
    private boolean flyIcon(boolean in, Runnable end) {
        if (fromIcon == null || headTile == null || !fromIcon.isAttachedToWindow() || fromIcon.getWidth() == 0
                || headTile.getWidth() == 0) return false;
        int[] at = new int[2];
        fromIcon.getLocationOnScreen(at);
        if (at[1] + fromIcon.getHeight() < 0 || at[1] > root.getHeight()) return false;
        ImageView copy = new ImageView(activity);
        copy.setImageDrawable(PatchIcons.tile(LiquidGlassNavBarPatch.EFFECTS, density, 34));
        copy.setPivotX(0f);
        copy.setPivotY(0f);
        copy.setElevation(dp(8));
        host.addView(copy, new FrameLayout.LayoutParams(headTile.getWidth(), headTile.getHeight()));
        fromIcon.setAlpha(0f);
        headTile.setAlpha(0f);
        int[] hostAt = new int[2], rowAt = new int[2], tileAt = new int[2];
        android.animation.ValueAnimator flight = android.animation.ValueAnimator.ofFloat(0f, 1f);
        flight.setDuration(in ? 440 : 300);
        flight.setInterpolator(Motion.SPRING);
        flight.addUpdateListener(a -> {
            host.getLocationOnScreen(hostAt);
            fromIcon.getLocationOnScreen(rowAt);
            headTile.getLocationOnScreen(tileAt);
            float f = (float) a.getAnimatedValue();
            if (!in) f = 1f - f;
            float rowScale = fromIcon.getWidth() / (float) headTile.getWidth();
            float tileScale = headTile.getWidth() * root.getScaleX() / headTile.getWidth();
            copy.setX(rowAt[0] + (tileAt[0] - rowAt[0]) * f - hostAt[0]);
            copy.setY(rowAt[1] + (tileAt[1] - rowAt[1]) * f - hostAt[1]);
            float scale = rowScale + (tileScale - rowScale) * f;
            copy.setScaleX(scale);
            copy.setScaleY(scale);
        });
        flight.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                headTile.setAlpha(1f);
                fromIcon.setAlpha(1f);
                host.removeView(copy);
                if (end != null) end.run();
            }
        });
        flight.start();
        return true;
    }

    /** Back: a place's page goes back to the home page; the home page closes, first asking about changes. */
    @Override
    protected void requestClose() {
        if (onSmallPage()) {
            popPage(null);
            return;
        }
        int count = changes();
        if (count == 0) {
            close();
            return;
        }
        askApply(count, false, null, null);
    }

    // endregion

    // region Page

    private void buildContent(LinearLayout list) {
        list.addView(GlassIconHero.create(activity),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(GlassIconHero.HEIGHT_DP)));
        subtitle = addPageHead(list, LiquidGlassNavBarPatch.EFFECTS.pageTitle, "");

        // Centered under the header, as every page's title is.
        if (subtitle.getParent() instanceof LinearLayout) {
            LinearLayout head = (LinearLayout) subtitle.getParent();
            head.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
            for (int k = 0; k < head.getChildCount(); k++) {
                View v = head.getChildAt(k);
                if (v instanceof TextView) ((TextView) v).setGravity(android.view.Gravity.CENTER);
            }
        }

        // The patch's own switch, with its icon, as on every patch's page.
        masterCard = card();
        SpringSwitch master = new SpringSwitch(activity, p.dark, p.accent);
        master.setChecked(b(LiquidGlassNavBarPatch.EFFECTS.enabled), false);
        LinearLayout masterRow = Fluid.switchRow(activity, p, "Liquid Glass", masterSub(), master);
        master.setListener(on -> {
            put(LiquidGlassNavBarPatch.EFFECTS.enabled, on ? 1 : 0);
            Fluid.setRowSub(masterRow, masterSub());
        });
        headTile = new ImageView(activity);
        headTile.setImageDrawable(PatchIcons.tile(LiquidGlassNavBarPatch.EFFECTS, density, 34));
        LinearLayout.LayoutParams tileLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        tileLp.setMarginEnd(dp(14));
        masterRow.addView(headTile, 0, tileLp);
        masterRow.setPaddingRelative(dp(16), masterRow.getPaddingTop(), masterRow.getPaddingEnd(),
                masterRow.getPaddingBottom());
        list.addView(masterCard, cardLp(16));
        masterCard.addView(masterRow);
        View stopped = app.southstar21.extension.instagram.ui.StoppedNote.line(activity, p,
                LiquidGlassNavBarPatch.EFFECTS.title, 32);
        if (stopped != null) list.addView(stopped);
        View status = app.southstar21.extension.instagram.ui.StatusNote.lines(activity, p, LiquidGlassNavBarPatch.EFFECTS.title, 32);
        if (status != null) list.addView(status);

        // Room under the subtitle, so the phones don't press onto it.
        // The box reaches into the room its phones keep for their shadows, above and below, so
        // the page doesn't cut them off; everything else stays where it was.
        int room = dp(PhoneFrame.SHADOW_ROOM_DP);
        LinearLayout.LayoutParams carouselLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(282) + 2 * room);
        carouselLp.topMargin = dp(12) - room;
        carouselLp.bottomMargin = -room;
        list.addView(carousel(), carouselLp);
        list.addView(carouselControls());

        // The feel every place shares, unless a place has its own.
        list.addView(heading("Feel", "Every place"));
        LinearLayout feel = card();
        styleRow = new LinearLayout(activity);
        styleRow.setPadding(dp(8), dp(10), dp(8), dp(2));
        feel.addView(styleRow);
        fillStyles();
        feel.addView(feelSlider(GlassLook.FROST, "Frost"), sliderLp());
        feel.addView(feelSlider(GlassLook.MILK, "Milk"), sliderLp());
        feel.addView(feelSlider(GlassLook.RIM, "Rim light"), sliderLp());
        feelNote = Fluid.text(activity, "", 13, p.sub, Typeface.DEFAULT);
        feelNote.setLineSpacing(0, 1.2f);
        feelNote.setPadding(dp(22), dp(4), dp(22), dp(4));
        feel.addView(feelNote);
        list.addView(feel, cardLp(0));

        // How it moves, in every place.
        list.addView(heading("Motion", ""));
        LinearLayout motion = card();
        motion.addView(jellyRow());
        list.addView(motion, cardLp(0));
        String rests = jellyRests();
        if (rests != null) {
            TextView why = Fluid.text(activity, rests, 13, p.sub, Typeface.DEFAULT);
            why.setLineSpacing(0, 1.2f);
            why.setPadding(dp(32), dp(10), dp(32), 0);
            list.addView(why);
        }

        // Every place the glass can be: a switch each, and a tap opens its page.
        list.addView(heading("Where it shows", ""));
        LinearLayout places = card();
        tabRow = openRow("tabs", "Tab bar", null, this::openGarage);
        tabRow.setContentDescription(Tr.t("Tab bar, opens the Glass garage"));
        places.addView(tabRow);
        for (int i = 0; i <= CHATS; i++) {
            final int which = i;
            BooleanSetting on = i == CHATS ? LiquidGlassNavBarPatch.GLASS_CHATS : ON[i];
            placeRows[i] = openRow(PAGE_ICONS[i], PAGE_NAMES[i], syncedSwitch(on, PAGE_NAMES[i]), () -> openPart(which));
            placeRows[i].setContentDescription(Tr.f("%s, opens its page", Tr.t(PAGE_NAMES[i])));
            places.addView(placeRows[i]);
        }
        SpringSwitch edges = syncedSwitch(LiquidGlassNavBarPatch.FROSTED_EDGES, "Screen edges");
        // No page of its own: the row flips its switch.
        edgesRow = openRow("blur", "Screen edges", edges, edges::toggle, false);
        places.addView(edgesRow);
        list.addView(places, cardLp(0));
        TextView note = Fluid.text(activity, "Tap a place with an arrow to change its settings. The switch turns it "
                + "on or off. The tab bar has its own editor, the Glass garage.", 13, p.sub, Typeface.DEFAULT);
        note.setLineSpacing(0, 1.2f);
        note.setPadding(dp(32), dp(14), dp(32), dp(8));
        list.addView(note);
        updatePlaces();
    }

    /** A small grey heading over a card, with words at its end. */
    private View heading(String title, String end) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.BOTTOM);
        row.setPadding(dp(30), dp(24), dp(30), dp(8));
        row.addView(Fluid.text(activity, title, 14, p.sub, Fluid.SEMIBOLD), new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (!end.isEmpty()) row.addView(Fluid.text(activity, end, 12.5f, p.sub, Fluid.MEDIUM));
        return row;
    }

    private LinearLayout card() {
        // Its rows' presses stay inside its corners and reach its edges.
        LinearLayout card = new Fluid.RowCard(activity, dp(4), dp(10));
        card.setBackground(Fluid.card(activity, p, 24));
        return card;
    }

    private LinearLayout.LayoutParams cardLp(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(16), dp(top), dp(16), 0);
        return lp;
    }

    /** One of the shared Frost, Milk and Rim light sliders: moving it leaves the styles. */
    private Fluid.PillSlider feelSlider(IntSetting s, String label) {
        Fluid.PillSlider slider = new Fluid.PillSlider(activity, p, label, s.min, s.max, v(s));
        slider.setStock(defaultOf(s));
        slider.setListener((value, fromUser) -> {
            put(s, value);
            markStyles();
        });
        refreshers.add(() -> slider.setValue(v(s)));
        return slider;
    }

    private Fluid.PillSlider slider(IntSetting s, String label) {
        Fluid.PillSlider slider = new Fluid.PillSlider(activity, p, label, s.min, s.max, v(s));
        slider.setStock(defaultOf(s));
        slider.setListener((value, fromUser) -> put(s, value));
        refreshers.add(() -> slider.setValue(v(s)));
        return slider;
    }

    private LinearLayout.LayoutParams sliderLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(22), dp(6), dp(22), dp(6));
        return lp;
    }

    /** A switch for {@code s} that moves with every other switch for it (a place's row and its page). */
    private SpringSwitch syncedSwitch(BooleanSetting s, String name) {
        SpringSwitch sw = new SpringSwitch(activity, p.dark, p.accent);
        sw.setChecked(b(s), false);
        sw.setListener(checked -> put(s, checked ? 1 : 0));
        sw.setContentDescription(Tr.t(name));
        List<SpringSwitch> list = switches.get(s);
        if (list == null) {
            list = new ArrayList<>();
            switches.put(s, list);
        }
        list.add(sw);
        return sw;
    }

    private LinearLayout toggle(BooleanSetting s, String name, String sub) {
        return Fluid.switchRow(activity, p, name, sub, syncedSwitch(s, name));
    }

    /** Jelly mode's switch, with its tag after the name. */
    private View jellyRow() {
        BooleanSetting s = LiquidGlassNavBarPatch.JELLY;
        LinearLayout row = toggle(s, s.title, s.summary);
        LinearLayout words = (LinearLayout) row.getChildAt(0);
        View name = words.getChildAt(0);
        words.removeViewAt(0);
        LinearLayout titleRow = new LinearLayout(activity);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        // Only the name gives way when both don't fit.
        titleRow.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.setMarginStart(dp(8));
        titleRow.addView(Fluid.badge(activity, p, s.badge), badgeLp);
        words.addView(titleRow, 0, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    /** Why Jelly mode does nothing right now, or null while it works. */
    private String jellyRests() {
        if (!Jelly.supported()) return "Jelly mode needs Android 10 or newer.";
        if (Jelly.failed()) return "Jelly mode ran into a problem and is off until Instagram restarts.";
        if (Jelly.saving(activity)) return "Jelly mode rests while battery saver is on.";
        return Jelly.animates(activity) ? null : "Jelly mode rests while Android's animations are off.";
    }

    private String masterSub() {
        return b(LiquidGlassNavBarPatch.EFFECTS.enabled) ? "On"
                : "Off for now: the header, Reels, sheets and chats look like Instagram's own.";
    }

    /** The title's line, the Apply button and the master card, from the draft. */
    private void updateStatus() {
        int count = changes();
        subtitle.setText(count == 0 ? Tr.t("Glass on the header, Reels, sheets and chats. Most of it shows right away.")
                : Tr.n(count, "1 change not applied yet", "%s changes not applied yet"));
        apply.setText(count == 0 ? Tr.t("Apply") : Tr.n(count, "Apply 1 change", "Apply %s changes"));
        apply.setTextColor(count == 0 ? p.sub : Color.WHITE);
        apply.setBackground(Fluid.pill(count == 0 ? p.idle : p.accent));
    }

    /** What each place's row says it has, and which places keep a feel of their own. */
    private void updatePlaces() {
        if (tabRow == null) return;
        setRowValue(tabRow, !LiquidGlassNavBarPatch.SETTINGS.isActive() ? "Off, on the Navigation bar page"
                : LiquidGlassNavBarPatch.solidNow() ? "Solid, picked on the Navigation bar page" : "Glass garage");
        for (int i = 0; i < 4; i++) {
            setRowValue(placeRows[i], placeSummary(i));
            if (ownRows[i] != null) Fluid.setRowSub(ownRows[i], ownSub(i));
        }
        setRowValue(placeRows[CHATS], !b(LiquidGlassNavBarPatch.GLASS_CHATS) ? "Off"
                : b(LiquidGlassNavBarPatch.CHATS_BLUR) ? "Top and message bars, messages blurred" : "Top and message bars");
        setRowValue(edgesRow, b(LiquidGlassNavBarPatch.FROSTED_EDGES) ? "Home and Search, top and bottom" : "Off");
        List<String> own = new ArrayList<>();
        for (int i = 0; i < 4; i++) if (b(GlassLook.PART_OWN[i])) own.add(Tr.t(NAMES[i]));
        feelNote.setText(own.isEmpty() ? Tr.t("Every place uses this feel. Chats take the header's.")
                : Tr.f(own.size() == 1 ? "%s has a feel of its own, set on its page."
                : "%s have a feel of its own, set on their pages.", Tr.list(own)));
    }

    private String ownSub(int part) {
        return b(GlassLook.PART_OWN[part]) ? "Its own Frost, Milk and Rim light, below"
                : "Off, it uses the feel on the Glass settings page";
    }

    /** A place's row: what's on, in a few words. */
    private String placeSummary(int part) {
        if (!b(ON[part])) return "Off";
        List<String> on = new ArrayList<>();
        switch (part) {
            case GlassLook.HEADER:
                on.add(b(GlassLook.EDGE_ONLY) ? Tr.t("Edge only") : Tr.f("Reach %s", v(GlassLook.HEADER_REACH)));
                if (b(LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS)) on.add(Tr.t("glass buttons"));
                if (b(LiquidGlassNavBarPatch.WHITE_HEADER_TITLE)) on.add(Tr.t("white title"));
                break;
            case GlassLook.REELS:
                if (!glassBar()) return "Needs the Liquid Glass bar";
                if (!LiquidGlassNavBarPatch.BLUR_VIDEOS.get()) return "Needs Blur videos behind the bar";
                on.add(Tr.t(b(LiquidGlassNavBarPatch.REELS_FULL_SCREEN) ? "Full screen" : "Under the clock"));
                if (b(LiquidGlassNavBarPatch.REELS_FROSTED_STRIP)) on.add(Tr.t("frosted strip"));
                if (b(LiquidGlassNavBarPatch.REELS_GLASS_SEEK)) on.add(Tr.t("glass seek bar"));
                break;
            case GlassLook.SHARE:
                on.add(Tr.f("Roundness %s", v(GlassLook.SHARE_ROUND)));
                if (b(GlassLook.SHARE_BUTTONS)) on.add(Tr.t("glass buttons"));
                break;
            default:
                on.add(Tr.f("Roundness %s", v(GlassLook.COMMENTS_ROUND)));
                if (b(GlassLook.COMMENTS_FIELD)) on.add(Tr.t("glass text field"));
                break;
        }
        if (b(GlassLook.PART_OWN[part])) on.add(Tr.t("own feel"));
        return Tr.list(on);
    }

    private static boolean glassBar() {
        return LiquidGlassNavBarPatch.SETTINGS.isActive() && !LiquidGlassNavBarPatch.solidNow();
    }

    /** Why the glass on Reels does nothing with the bar as it is, or null when it works. */
    private static String reelsNote() {
        if (LiquidGlassNavBarPatch.SOLID.get() && LiquidGlassNavBarPatch.SETTINGS.isActive()) {
            return "Your bar isn't Liquid Glass now, so only Light bar on Reels and Seek bar on every reel do "
                    + "anything here. Full screen has its own switch for your bar: Full screen Reels, on the "
                    + "Navigation bar page.";
        }
        if (!glassBar()) {
            return "Your bar isn't Liquid Glass now, so only Light bar on Reels and Seek bar on every reel do "
                    + "anything here. Pick Liquid Glass on the Style page for the rest.";
        }
        if (!LiquidGlassNavBarPatch.BLUR_VIDEOS.get()) {
            return "The glass here needs Blur videos behind the bar, on the Navigation bar page. Until then only "
                    + "Light bar on Reels and Seek bar on every reel do anything.";
        }
        return null;
    }

    /** Greys out a row that does nothing with the bar as it is. */
    private static View greyed(View row, boolean grey) {
        if (!grey) return row;
        row.setAlpha(0.45f);
        disable(row);
        return row;
    }

    private static void disable(View view) {
        view.setEnabled(false);
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) disable(group.getChildAt(i));
    }

    /** The tab bar's editor, the Glass garage, while the bar is Liquid Glass. */
    private void openGarage() {
        if (!glassBar()) {
            android.widget.Toast.makeText(activity, Tr.t("The tab bar isn't glass now. Pick Liquid Glass on the "
                    + "Style page to tune it here."), android.widget.Toast.LENGTH_LONG).show();
            return;
        }
        Garage.open(activity, null, () -> {
            if (!closing) updatePlaces();
        }, null);
    }

    // endregion

    // region Places

    /** Opens a place's page over the home page, building it the first time. */
    void openPart(int which) {
        if (closing || pageMoving || onSmallPage()) return;
        if (partPages[which] == null) partPages[which] = partPage(which);
        shownPart = which;
        pushPage(partPages[which]);
    }

    /** A place's page: its preview, its switch, its own settings and, but for chats, its own feel. */
    private LinearLayout partPage(int which) {
        LinearLayout page = new LinearLayout(activity);
        page.setOrientation(LinearLayout.VERTICAL);
        addPageHead(page, PAGE_NAMES[which], PAGE_LINES[which]);
        if (which < CHATS) {
            page.addView(singlePreview(which));
            LinearLayout.LayoutParams compareLp = compareLp();
            compareLp.gravity = Gravity.CENTER_HORIZONTAL;
            compareLp.topMargin = 0;
            page.addView(compareButton(), compareLp);
        }
        String needs = which == GlassLook.REELS ? reelsNote() : null;
        boolean inert = needs != null;
        if (inert) {
            TextView why = Fluid.text(activity, needs, 13, p.sub, Typeface.DEFAULT);
            why.setPadding(dp(32), dp(14), dp(32), dp(4));
            page.addView(why);
        }
        LinearLayout onCard = card();
        onCard.addView(toggle(which == CHATS ? LiquidGlassNavBarPatch.GLASS_CHATS : ON[which],
                which == CHATS ? "Glass chats" : ON_NAMES[which], null));
        page.addView(greyed(onCard, inert), cardLp(18));

        LinearLayout settingsCard = card();
        if (which == GlassLook.HEADER) {
            settingsCard.addView(slider(GlassLook.HEADER_REACH, "Reach"), sliderLp());
            settingsCard.addView(toggle(GlassLook.EDGE_ONLY, "Edge only",
                    "The header's blur, and the blur behind the bar, shrink to a thin lip"));
            settingsCard.addView(shownWhen(toggle(GlassLook.THIN_TOP_EDGE, "Thin top edge",
                    "Top lip stays at the screen's edge, not over the status bar"), GlassLook.EDGE_ONLY));
            settingsCard.addView(shownWhen(toggle(LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS, "Glass buttons",
                    "Round glass behind the header icons"), LiquidGlassNavBarPatch.HEADER_BLUR));
            settingsCard.addView(shownWhen(toggle(LiquidGlassNavBarPatch.WHITE_HEADER_TITLE, "White title",
                    "Once posts scroll under it"), LiquidGlassNavBarPatch.HEADER_BLUR));
        } else if (which == GlassLook.REELS) {
            settingsCard.addView(greyed(shownWhen(toggle(LiquidGlassNavBarPatch.REELS_FROSTED_STRIP, "Frosted strip",
                    "Off, the reel stays sharp behind the bar"), LiquidGlassNavBarPatch.REELS_BLUR), inert));
            settingsCard.addView(greyed(shownWhen(slider(GlassLook.REELS_STRIP, "Strip height"),
                    LiquidGlassNavBarPatch.REELS_FROSTED_STRIP), inert), sliderLp());
            settingsCard.addView(greyed(shownWhen(toggle(LiquidGlassNavBarPatch.REELS_CLEAR_GLASS, "Clear glass",
                    "The bar turns clearer over a reel"), LiquidGlassNavBarPatch.REELS_BLUR), inert));
            settingsCard.addView(toggle(LiquidGlassNavBarPatch.REELS_LIGHT_BAR, "Light bar on Reels",
                    "In light mode, with dark icons"));
            settingsCard.addView(greyed(shownWhen(toggle(LiquidGlassNavBarPatch.REELS_FULL_SCREEN, "Full screen",
                    "Up behind the status bar"), LiquidGlassNavBarPatch.REELS_BLUR), inert));
            settingsCard.addView(greyed(shownWhen(toggle(LiquidGlassNavBarPatch.REELS_GLASS_SEEK, "Glass seek bar",
                    "With a lens as you drag it"), LiquidGlassNavBarPatch.REELS_BLUR), inert));
            settingsCard.addView(greyed(shownWhen(toggle(LiquidGlassNavBarPatch.REELS_SEEK_HAPTICS, "Seek bar haptics",
                    "Ticks as you drag it"), LiquidGlassNavBarPatch.REELS_GLASS_SEEK), inert));
            settingsCard.addView(toggle(LiquidGlassNavBarPatch.REELS_SEEK_ALWAYS, "Seek bar on every reel",
                    "Short reels too"));
            settingsCard.addView(greyed(shownWhen(toggle(LiquidGlassNavBarPatch.REELS_GLASS_BUTTONS, "Play and mute buttons",
                    "Clear glass in the middle of a reel"), LiquidGlassNavBarPatch.REELS_BLUR), inert));
        } else if (which == GlassLook.SHARE) {
            settingsCard.addView(slider(GlassLook.SHARE_ROUND, "Roundness"), sliderLp());
            settingsCard.addView(toggle(GlassLook.SHARE_BUTTONS, "Glass buttons", "Add to story, Copy link and the rest"));
        } else if (which == GlassLook.COMMENTS) {
            settingsCard.addView(slider(GlassLook.COMMENTS_ROUND, "Roundness"), sliderLp());
            settingsCard.addView(toggle(GlassLook.COMMENTS_FIELD, "Glass text field", null));
        } else {
            settingsCard.addView(shownWhen(toggle(LiquidGlassNavBarPatch.CHATS_BLUR, "Blur messages",
                    "Frosts the messages behind the chat bars"), LiquidGlassNavBarPatch.GLASS_CHATS));
        }
        page.addView(heading("Glass", ""));
        page.addView(settingsCard, cardLp(0));

        if (which < CHATS) {
            // Its own feel, or the one every place shares.
            page.addView(heading("Feel", ""));
            LinearLayout feel = card();
            ownRows[which] = toggle(GlassLook.PART_OWN[which], "Own feel", ownSub(which));
            feel.addView(ownRows[which]);
            feel.addView(shownWhen(slider(GlassLook.PART_FROST[which], "Frost"), GlassLook.PART_OWN[which]), sliderLp());
            feel.addView(shownWhen(slider(GlassLook.PART_MILK[which], "Milk"), GlassLook.PART_OWN[which]), sliderLp());
            feel.addView(shownWhen(slider(GlassLook.PART_RIM[which], "Rim light"), GlassLook.PART_OWN[which]),
                    sliderLp());
            page.addView(greyed(feel, inert), cardLp(0));
        } else {
            TextView note = Fluid.text(activity, "Chats use the header's feel.", 13, p.sub, Typeface.DEFAULT);
            note.setPadding(dp(32), dp(14), dp(32), dp(8));
            page.addView(note);
        }
        return page;
    }

    /** One place's preview, as big as the carousel's middle one, with room round it for its shadow. */
    private View singlePreview(int which) {
        FrameLayout holder = new FrameLayout(activity);
        holder.setClipChildren(false);
        holder.setClipToPadding(false);
        // The shadow under the frame (elevation 10) stays inside the holder.
        holder.setPadding(0, dp(16), 0, dp(28));
        FrameLayout frame = new FrameLayout(activity);
        frame.setBackground(Fluid.card(activity, p, 26));
        frame.setPadding(dp(4), dp(4), dp(4), dp(4));
        frame.setElevation(dp(10));
        FrameLayout clip = new FrameLayout(activity);
        clip.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(22));
            }
        });
        clip.setClipToOutline(true);
        NavbarPreview preview = NavbarPreview.studio(activity, which, studioFor(which));
        allPreviews.add(preview);
        float scale = 142f / 300f;
        clip.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        preview.setPivotX(0);
        preview.setPivotY(0);
        preview.setScaleX(scale);
        preview.setScaleY(scale);
        clip.addView(preview, new FrameLayout.LayoutParams(dp(300), dp(554)));
        frame.addView(clip, new FrameLayout.LayoutParams(dp(142), dp(262)));
        frame.setContentDescription(Tr.f("%s preview", Tr.t(NAMES[which])));
        holder.addView(frame, new FrameLayout.LayoutParams(dp(150), dp(270), Gravity.CENTER_HORIZONTAL));
        return holder;
    }

    // endregion

    // region Previews

    /** The four parts' previews side by side, the chosen one in the middle. */
    @SuppressLint("ClickableViewAccessibility")
    private View carousel() {
        FrameLayout box = new FrameLayout(activity) {
            private float downX, downY, anchorX;
            private boolean swiping;
            private int startPart, nearest;
            private android.view.VelocityTracker velocity;
            private final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();

            @Override
            public boolean dispatchTouchEvent(MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    if (velocity != null) velocity.recycle();
                    velocity = android.view.VelocityTracker.obtain();
                }
                if (velocity != null) velocity.addMovement(e);
                return super.dispatchTouchEvent(e);
            }

            @Override
            public boolean onInterceptTouchEvent(MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    downX = e.getX();
                    downY = e.getY();
                    swiping = false;
                } else if (e.getActionMasked() == MotionEvent.ACTION_MOVE && sideways(e)) {
                    startSwipe(e);
                    return true;
                }
                return false;
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        // Nothing under the finger took it (the middle preview): follow it from here.
                        downX = e.getX();
                        downY = e.getY();
                        swiping = false;
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (!swiping && sideways(e)) startSwipe(e);
                        if (swiping) follow(e.getX());
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (swiping) settle();
                        swiping = false;
                        break;
                    default:
                        break;
                }
                return true;
            }

            private boolean sideways(MotionEvent e) {
                float dx = Math.abs(e.getX() - downX), dy = Math.abs(e.getY() - downY);
                return dx > slop && dx > dy;
            }

            private void startSwipe(MotionEvent e) {
                swiping = true;
                anchorX = e.getX();
                startPart = part;
                nearest = part;
                getParent().requestDisallowInterceptTouchEvent(true);
            }

            /** The previews follow the finger; past the first or last they give way slowly. */
            private void follow(float x) {
                float position = startPart - dir() * (x - anchorX) / dp(STEP_DP);
                if (position < 0f) position *= 0.3f;
                else if (position > 3f) position = 3f + (position - 3f) * 0.3f;
                layoutFrames(position);
                int now = Math.round(Math.max(0f, Math.min(3f, position)));
                if (now != nearest) {
                    nearest = now;
                    tick(this);
                    showName(now);
                }
            }

            /** On to the nearest, or one on in a quick flick's direction. */
            private void settle() {
                int target = nearest;
                if (velocity != null) {
                    velocity.computeCurrentVelocity(1000);
                    float vx = velocity.getXVelocity();
                    if (Math.abs(vx) > dp(350)) {
                        target = Math.max(0, Math.min(3, startPart + (vx * dir() < 0 ? 1 : -1)));
                        if (Math.abs(target - startPart) < Math.abs(nearest - startPart)) target = nearest;
                    }
                }
                if (target != nearest) tick(this);
                if (target != part) pick(target);
                else {
                    placeFrames(true);
                    showName(part);
                }
            }
        };
        box.setClipChildren(false);
        box.setClipToPadding(false);
        for (int i = 0; i < 4; i++) {
            final int which = i;
            FrameLayout frame = new FrameLayout(activity) {
                @Override
                public boolean dispatchTouchEvent(MotionEvent e) {
                    // The room around the phone is only for its shadow.
                    if (e.getActionMasked() == MotionEvent.ACTION_DOWN && !PhoneFrame.onPhone(this, e)) return false;
                    return super.dispatchTouchEvent(e);
                }

                @Override
                public boolean onInterceptTouchEvent(MotionEvent e) {
                    // The previews only show: a tap picks the part.
                    return true;
                }
            };
            frame.setClipChildren(false);
            frame.setClipToPadding(false);
            frame.setOnClickListener(v -> {
                if (which == part) return;
                tick(v);
                pick(which);
            });
            // The preview is laid out at a phone's size and shrunk into a phone, its screen shaped
            // like the user's own.
            NavbarPreview preview = NavbarPreview.studio(activity, i, studioFor(i));
            preview.framed = true;
            allPreviews.add(preview);
            previews[i] = preview;
            // Only the place shown first goes on screen now: four live stages starting in one frame
            // stalled the studio as it opened. The others follow one a frame once it's in.
            FrameLayout screen = new FrameLayout(activity);
            View scaled = PhoneFrame.scaled(activity, preview, dp(300));
            if (i == part) {
                screen.addView(scaled);
            } else {
                later.add(() -> screen.addView(scaled));
            }
            PhoneFrame phone = new PhoneFrame(activity, screen, p.dark, dp(266), dp(300));
            phone.setElevation(dp(10));
            frame.addView(phone, new FrameLayout.LayoutParams(phone.fullWidth(), dp(266), Gravity.CENTER));
            frame.setContentDescription(Tr.f("%s preview", Tr.t(NAMES[i])));
            frames[i] = frame;
            // With room for the shadow all round (see PhoneFrame#SHADOW_ROOM_DP).
            int room = dp(PhoneFrame.SHADOW_ROOM_DP);
            box.addView(frame, new FrameLayout.LayoutParams(dp(150) + 2 * room, dp(270) + 2 * room,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        }
        placeFrames(false);
        box.postDelayed(this::addLater, 460);
        return box;
    }

    /** The previews still to go on screen, see the carousel. */
    private final List<Runnable> later = new ArrayList<>();

    /** One of {@link #later} now, the next on the frame after. */
    private void addLater() {
        if (later.isEmpty() || closing) return;
        later.remove(0).run();
        // Apart, so their first frames never land one after another.
        if (!later.isEmpty()) root.postDelayed(this::addLater, 260);
    }

    /** What a preview of place {@code which} shows: the draft, or Instagram's own while comparing. */
    private NavbarPreview.Studio studioFor(int which) {
        return new NavbarPreview.Studio() {
            @Override
            public boolean on() {
                return !comparing && b(LiquidGlassNavBarPatch.EFFECTS.enabled) && b(ON[which]);
            }

            @Override
            public boolean buttons() {
                return b(LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS);
            }

            @Override
            public boolean clear() {
                return b(LiquidGlassNavBarPatch.REELS_CLEAR_GLASS);
            }

            @Override
            public boolean whiteTitle() {
                return b(LiquidGlassNavBarPatch.WHITE_HEADER_TITLE);
            }

            @Override
            public boolean fullScreen() {
                return b(LiquidGlassNavBarPatch.REELS_FULL_SCREEN);
            }

            @Override
            public boolean frostedStrip() {
                return b(LiquidGlassNavBarPatch.REELS_FROSTED_STRIP);
            }

            @Override
            public boolean shareButtons() {
                return b(GlassLook.SHARE_BUTTONS);
            }

            @Override
            public boolean commentsField() {
                return b(GlassLook.COMMENTS_FIELD);
            }
        };
    }

    /** How far apart the previews sit, in dp. */
    private static final float STEP_DP = 158f;

    private void placeFrames(boolean animate) {
        for (int i = 0; i < 4; i++) {
            int d = i - part;
            FrameLayout f = frames[i];
            f.setTranslationZ(d == 0 ? dp(4) : 0);
            f.setClickable(Math.abs(d) == 1);
            float x = dir() * d * dp(STEP_DP), scale = frameScale(d), alpha = frameAlpha(d);
            if (animate) {
                f.animate().translationX(x).scaleX(scale).scaleY(scale).alpha(alpha).setDuration(460)
                        .setInterpolator(Motion.SPRING).start();
            } else {
                f.setTranslationX(x);
                f.setScaleX(scale);
                f.setScaleY(scale);
                f.setAlpha(alpha);
            }
        }
    }

    /** The previews mid-drag, {@code position} being the part (fractional) in the middle. */
    private void layoutFrames(float position) {
        for (int i = 0; i < 4; i++) {
            float d = i - position;
            FrameLayout f = frames[i];
            f.animate().cancel();
            f.setTranslationX(dir() * d * dp(STEP_DP));
            f.setScaleX(frameScale(d));
            f.setScaleY(frameScale(d));
            f.setAlpha(frameAlpha(d));
            f.setTranslationZ(Math.abs(d) < 0.5f ? dp(4) : 0);
        }
    }

    /** The middle one full size, its neighbours a little smaller: never bigger than full size. */
    private static float frameScale(float d) {
        return 1f - 0.14f * Math.min(1f, Math.abs(d));
    }

    private static float frameAlpha(float d) {
        float a = Math.abs(d);
        return a <= 1f ? 1f - 0.45f * a : Math.max(0f, 0.55f * (2f - a));
    }

    private void tick(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    /** The name and the dots for {@code which}, also while it's only being dragged to. */
    private void showName(int which) {
        partName.setText(Tr.t(NAMES[which]));
        markDots(which);
    }

    private View carouselControls() {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(24), dp(6), dp(24), 0);
        row.addView(circle(Fluid.Icon.PREV, "Previous part", () -> pick((part + 3) % 4)),
                new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout middle = new LinearLayout(activity);
        middle.setOrientation(LinearLayout.VERTICAL);
        middle.setGravity(Gravity.CENTER_HORIZONTAL);
        partName = Fluid.text(activity, NAMES[part], 19, p.text, Fluid.BOLD);
        partName.setGravity(Gravity.CENTER);
        middle.addView(partName, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        dots = new LinearLayout(activity);
        dots.setGravity(Gravity.CENTER);
        dots.setPadding(0, dp(8), 0, 0);
        for (int i = 0; i < 4; i++) {
            View dot = new View(activity);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(6), dp(6));
            lp.setMargins(dp(3), 0, dp(3), 0);
            dots.addView(dot, lp);
        }
        middle.addView(dots);
        row.addView(middle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(circle(Fluid.Icon.NEXT, "Next part", () -> pick((part + 1) % 4)),
                new LinearLayout.LayoutParams(dp(40), dp(40)));
        markDots();

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        column.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(compareButton(), compareLp());
        return column;
    }

    private LinearLayout.LayoutParams compareLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        lp.topMargin = dp(14);
        return lp;
    }

    private View circle(Fluid.Icon icon, String description, Runnable action) {
        FrameLayout b = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(p.card);
        bg.setStroke(Math.max(1, dp(1)), p.rim);
        b.setBackground(bg);
        ImageView i = new ImageView(activity);
        i.setImageDrawable(Fluid.icon(activity, icon, p.icon, 20));
        b.addView(i, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        b.setContentDescription(Tr.t(description));
        b.setClickable(true);
        b.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            action.run();
        });
        Fluid.press(b, 0.88f, 0.84f);
        return b;
    }

    /** Held, every preview shows Instagram's own look. */
    @SuppressLint("ClickableViewAccessibility")
    private View compareButton() {
        LinearLayout b = new LinearLayout(activity);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPaddingRelative(dp(14), 0, dp(16), 0);
        b.setBackground(Fluid.pill(p.card));
        ImageView eye = new ImageView(activity);
        eye.setImageDrawable(Fluid.icon(activity, Fluid.Icon.EYE, p.icon, 18));
        b.addView(eye, new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView label = Fluid.text(activity, "Hold to compare", 14, p.text, Fluid.BOLD);
        label.setPaddingRelative(dp(8), 0, 0, 0);
        b.addView(label);
        b.setContentDescription(Tr.t("Hold to compare with Instagram's own look"));
        // TalkBack can't hold: its double tap shows Instagram's own look, and the next one goes back.
        b.setOnClickListener(v -> {
            setComparing(!comparing);
            label.setText(Tr.t(comparing ? "Instagram's own" : "Hold to compare"));
        });
        b.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.94f).scaleY(0.9f).setDuration(Motion.FAST).setInterpolator(Motion.EASE).start();
                setComparing(true);
                label.setText(Tr.t("Instagram's own"));
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.EASE).start();
                setComparing(false);
                label.setText(Tr.t("Hold to compare"));
            }
            return true;
        });
        return b;
    }

    private void setComparing(boolean on) {
        if (comparing == on) return;
        comparing = on;
        for (NavbarPreview preview : allPreviews) preview.studioChanged();
    }

    private void pick(int which) {
        if (which == part) return;
        part = which;
        placeFrames(true);
        showName(part);
    }

    private void markDots() {
        markDots(part);
    }

    private void markDots(int which) {
        for (int i = 0; i < dots.getChildCount(); i++) {
            View dot = dots.getChildAt(i);
            boolean on = i == which;
            dot.setBackground(Fluid.pill(on ? p.accent : p.off));
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) dot.getLayoutParams();
            lp.width = dp(on ? 18 : 6);
            dot.setLayoutParams(lp);
        }
    }

    // endregion

    // region Styles

    private void fillStyles() {
        styleRow.removeAllViews();
        for (int k = 0; k < STYLES.length; k++) {
            Object[] style = STYLES[k];
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            StyleChip chip = new StyleChip(k);
            tile.addView(chip, new LinearLayout.LayoutParams(dp(68), dp(68)));
            TextView name = Fluid.text(activity, (String) style[0], 13, p.sub, Fluid.BOLD);
            name.setGravity(Gravity.CENTER_HORIZONTAL);
            name.setPadding(0, dp(8), 0, 0);
            tile.addView(name);
            tile.setTag(new Object[]{style, chip, name});
            tile.setContentDescription(Tr.f("%s style", Tr.t((String) style[0])));
            tile.setClickable(true);
            tile.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                pickStyle(style);
            });
            Fluid.press(chip, 0.92f, 0.9f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(0, dp(4), 0, 0);
            styleRow.addView(tile, lp);
        }
        markStyles();
    }

    /** A style sets the feel every place shares. */
    private void pickStyle(Object[] style) {
        draft.put(GlassLook.FROST.key, (int) style[1]);
        draft.put(GlassLook.MILK.key, (int) style[2]);
        put(GlassLook.RIM, (int) style[3]);
        for (Runnable r : refreshers) r.run();
        markStyles();
    }

    private void markStyles() {
        int f = v(GlassLook.FROST), m = v(GlassLook.MILK), r = v(GlassLook.RIM);
        for (int i = 0; i < styleRow.getChildCount(); i++) {
            Object[] tag = (Object[]) styleRow.getChildAt(i).getTag();
            Object[] style = (Object[]) tag[0];
            boolean on = (int) style[1] == f && (int) style[2] == m && (int) style[3] == r;
            ((StyleChip) tag[1]).setChosen(on);
            ((TextView) tag[2]).setTextColor(on ? p.accent : p.sub);
        }
    }

    /**
     * A style's icon, each its own picture of that glass: iOS 26 a glass tab bar over a sunset,
     * Crystal a clear cut gem, Frosted a snowflake half behind a frosted pane, Mist a sun through
     * drifting fog. Drawn on a 100 unit square inside the tile.
     */
    private final class StyleChip extends View {
        private final int kind;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path path = new Path();
        private boolean chosen;

        StyleChip(int kind) {
            super(activity);
            this.kind = kind;
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setChosen(boolean chosen) {
            if (this.chosen == chosen) return;
            this.chosen = chosen;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), u = density;
            float inset = 5 * u;
            if (chosen) {
                paint.setShader(null);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.5f * u);
                paint.setColor(p.accent);
                rect.set(1.5f * u, 1.5f * u, w - 1.5f * u, h - 1.5f * u);
                // Around the 17dp tile 3.5dp out: 20.5dp keeps the two concentric.
                canvas.drawRoundRect(rect, 20.5f * u, 20.5f * u, paint);
            }
            rect.set(inset, inset, w - inset, h - inset);
            path.reset();
            path.addRoundRect(rect, 17 * u, 17 * u, Path.Direction.CW);
            int save = canvas.save();
            canvas.clipPath(path);
            canvas.translate(inset, inset);
            float unit = (w - 2 * inset) / 100f;
            canvas.scale(unit, unit);
            switch (kind) {
                case 0:
                    tabBar(canvas);
                    break;
                case 1:
                    gem(canvas);
                    break;
                case 2:
                    frost(canvas);
                    break;
                default:
                    mist(canvas);
                    break;
            }
            canvas.restoreToCount(save);
            paint.setShader(null);
            paint.setMaskFilter(null);
        }

        private void background(Canvas c, int from, int to) {
            paint.setMaskFilter(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(0, 0, 100, 100, from, to, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, 100, 100, paint);
            paint.setShader(null);
        }

        private void fill(int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
        }

        private void stroke(int color, float width) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(width);
            paint.setColor(color);
        }

        /** iOS 26: a sunset, and a capsule of glass across it like its tab bar. */
        private void tabBar(Canvas c) {
            paint.setShader(new LinearGradient(0, 0, 0, 100, new int[]{0xFFFFB067, 0xFFF2577F, 0xFF7B5CF0},
                    null, Shader.TileMode.CLAMP));
            paint.setStyle(Paint.Style.FILL);
            c.drawRect(0, 0, 100, 100, paint);
            paint.setShader(null);
            fill(0xFFFFE6A0);
            c.drawCircle(32, 34, 13, paint);
            path.reset();
            path.moveTo(0, 66);
            path.quadTo(46, 48, 100, 64);
            path.lineTo(100, 100);
            path.lineTo(0, 100);
            path.close();
            fill(0x8C4A2FA8);
            c.drawPath(path, paint);
            rect.set(10, 62, 90, 86);
            fill(0x66FFFFFF);
            c.drawRoundRect(rect, 12, 12, paint);
            stroke(0xE6FFFFFF, 1.6f);
            c.drawRoundRect(rect, 12, 12, paint);
            rect.set(14, 65.5f, 40, 82.5f);
            fill(0x99FFFFFF);
            c.drawRoundRect(rect, 8.5f, 8.5f, paint);
            fill(0xFFFFFFFF);
            for (float x : new float[]{52, 64, 76}) c.drawCircle(x, 74, 2.6f, paint);
        }

        /** Crystal: a clear cut gem, bright edges and nothing frosted. */
        private void gem(Canvas c) {
            background(c, 0xFF22307E, 0xFF27B6CC);
            path.reset();
            path.moveTo(35, 28);
            path.lineTo(65, 28);
            path.lineTo(80, 42);
            path.lineTo(50, 80);
            path.lineTo(20, 42);
            path.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(0, 28, 0, 80, 0x59FFFFFF, 0x0DFFFFFF, Shader.TileMode.CLAMP));
            c.drawPath(path, paint);
            paint.setShader(null);
            stroke(0xB3FFFFFF, 1.2f);
            c.drawLine(20, 42, 80, 42, paint);
            c.drawLine(35, 28, 42, 42, paint);
            c.drawLine(42, 42, 50, 28, paint);
            c.drawLine(50, 28, 58, 42, paint);
            c.drawLine(58, 42, 65, 28, paint);
            c.drawLine(42, 42, 50, 80, paint);
            c.drawLine(58, 42, 50, 80, paint);
            stroke(0xF2FFFFFF, 2.2f);
            c.drawPath(path, paint);
            sparkle(c, 78, 22, 6);
            sparkle(c, 22, 70, 4);
        }

        private void sparkle(Canvas c, float x, float y, float r) {
            path.reset();
            path.moveTo(x, y - r);
            path.quadTo(x, y, x + r, y);
            path.quadTo(x, y, x, y + r);
            path.quadTo(x, y, x - r, y);
            path.quadTo(x, y, x, y - r);
            path.close();
            fill(0xFFFFFFFF);
            c.drawPath(path, paint);
        }

        /** Frosted: a snowflake, its lower half blurred behind a frosted pane. */
        private void frost(Canvas c) {
            background(c, 0xFF7FD0FA, 0xFF3B78DF);
            stroke(0xFFFFFFFF, 3.4f);
            flake(c);
            rect.set(12, 50, 88, 90);
            int save = c.save();
            c.clipRect(rect);
            background(c, 0xFF7FD0FA, 0xFF3B78DF);
            stroke(0xB3FFFFFF, 3.4f);
            paint.setMaskFilter(new BlurMaskFilter(3.2f, BlurMaskFilter.Blur.NORMAL));
            flake(c);
            paint.setMaskFilter(null);
            c.restoreToCount(save);
            fill(0x80FFFFFF);
            c.drawRoundRect(rect, 12, 12, paint);
            stroke(0xD9FFFFFF, 1.5f);
            c.drawRoundRect(rect, 12, 12, paint);
        }

        private void flake(Canvas c) {
            float cx = 50, cy = 46, r = 26;
            for (int i = 0; i < 3; i++) {
                double a = Math.PI / 2 + i * Math.PI / 3;
                float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
                c.drawLine(cx - dx * r, cy - dy * r, cx + dx * r, cy + dy * r, paint);
                for (int end = -1; end <= 1; end += 2) {
                    float bx = cx + end * dx * r * 0.62f, by = cy + end * dy * r * 0.62f;
                    for (int side = -1; side <= 1; side += 2) {
                        double b = a + (end > 0 ? 0 : Math.PI) + side * Math.PI / 4;
                        c.drawLine(bx, by, bx + (float) Math.cos(b) * 8, by + (float) Math.sin(b) * 8, paint);
                    }
                }
            }
        }

        /** Mist: a soft sun through bands of drifting fog. */
        private void mist(Canvas c) {
            paint.setShader(new LinearGradient(0, 0, 0, 100, 0xFFC3B8EC, 0xFF8796D6, Shader.TileMode.CLAMP));
            paint.setStyle(Paint.Style.FILL);
            c.drawRect(0, 0, 100, 100, paint);
            paint.setShader(null);
            paint.setMaskFilter(new BlurMaskFilter(5f, BlurMaskFilter.Blur.NORMAL));
            fill(0xFFFFF1C2);
            c.drawCircle(64, 36, 15, paint);
            paint.setMaskFilter(new BlurMaskFilter(2.6f, BlurMaskFilter.Blur.NORMAL));
            fill(0x99FFFFFF);
            rect.set(4, 48, 70, 60);
            c.drawRoundRect(rect, 6, 6, paint);
            fill(0x80FFFFFF);
            rect.set(30, 64, 98, 76);
            c.drawRoundRect(rect, 6, 6, paint);
            fill(0xA6FFFFFF);
            rect.set(8, 80, 78, 92);
            c.drawRoundRect(rect, 6, 6, paint);
            paint.setMaskFilter(null);
        }
    }

    // endregion

    // region Reset and apply

    /** Asks first: Reset puts every value on the page back at once, with no way to undo it. */
    private void askReset() {
        boolean any = false;
        for (Setting s : settings) {
            if (s != LiquidGlassNavBarPatch.EFFECTS.enabled && v(s) != defaultOf(s)) any = true;
        }
        for (BooleanSetting own : GlassLook.PART_OWN) if (b(own)) any = true;
        if (!any) return;
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle("Reset to defaults?"));
        sheet.addView(sheetText("Every slider and switch here goes back to its default. Nothing changes in "
                + "Instagram until you tap Apply."));
        Runnable[] dismiss = new Runnable[1];
        TextView reset = Fluid.button(activity, p, "Reset", true, () -> {
            dismiss[0].run();
            resetAll();
        });
        sheet.addView(sheetButtons(Fluid.button(activity, p, "Cancel", false, () -> dismiss[0].run()), reset));
        dismiss[0] = BottomSheet.present(activity, sheet, p.dark ? 0.45f : 0.3f, p.dark, false, null);
    }

    private void resetAll() {
        for (Setting s : settings) {
            if (s == LiquidGlassNavBarPatch.EFFECTS.enabled) continue;
            draft.put(s.key, defaultOf(s));
        }
        // Every place back on the shared feel, also where the old shared switch was off.
        for (BooleanSetting own : GlassLook.PART_OWN) draft.put(own.key, 0);
        changedDraft();
        for (Runnable r : refreshers) r.run();
        markStyles();
    }

    /** Lists the changes, says which wait for a restart, and applies them. */
    @Override
    protected void applySheet() {
        List<Setting> list = changed();
        if (list.isEmpty()) return;
        boolean restart = false;
        for (Setting s : list) restart |= s.requiresRestart;
        LinearLayout sheet = sheetCard();
        int n = list.size();
        sheet.addView(sheetTitle(Tr.n(n, "Apply 1 change?", "Apply %s changes?")));
        sheet.addView(sheetText(restart ? "Some of them show after Instagram restarts. The rest show right away, "
                + "sheets and chats the next time they open." : "They show right away, sheets and chats the next time they open."));
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable rowsBg = new GradientDrawable();
        rowsBg.setColor(p.bg);
        rowsBg.setCornerRadius(dp(24));
        rows.setBackground(rowsBg);
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                View div = new View(activity);
                div.setBackgroundColor(p.div);
                rows.addView(div, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
            }
            rows.addView(changeRow(list.get(i)));
        }
        ScrollView rowScroll = new ScrollView(activity);
        rowScroll.setVerticalScrollBarEnabled(false);
        rowScroll.addView(rows);
        LinearLayout.LayoutParams rowsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.min(dp(60) * list.size(), dp(300)));
        rowsLp.setMargins(dp(16), dp(14), dp(16), 0);
        sheet.addView(rowScroll, rowsLp);
        Runnable[] dismiss = new Runnable[1];
        boolean needsRestart = restart;
        sheet.addView(sheetButtons(
                Fluid.button(activity, p, needsRestart ? "Restart later" : "Not yet", false, () -> {
                    if (needsRestart) {
                        applyNow();
                        dismiss[0].run();
                        close();
                    } else {
                        dismiss[0].run();
                    }
                }),
                Fluid.button(activity, p, needsRestart ? "Restart now" : "Apply", true, () -> {
                    applyNow();
                    dismiss[0].run();
                    if (needsRestart) root.postDelayed(() -> RestartSplash.restart(activity, Restart.SPLASH), 200);
                    else close();
                })));
        dismiss[0] = BottomSheet.present(activity, sheet, p.dark ? 0.45f : 0.3f, p.dark, false, null);
    }

    private View changeRow(Setting s) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(18), dp(10), dp(18), dp(10));
        row.setMinimumHeight(dp(60));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(Fluid.text(activity, nameOf(s), 15, p.text, Fluid.BOLD));
        LinearLayout under = new LinearLayout(activity);
        under.setGravity(Gravity.CENTER_VERTICAL);
        under.setPadding(0, dp(4), 0, 0);
        under.addView(Fluid.text(activity, whereOf(s), 12, p.sub, Typeface.DEFAULT));
        if (s.requiresRestart) {
            TextView tag = Fluid.text(activity, "Restart", 11, p.warn, Fluid.BOLD);
            tag.setPadding(dp(8), dp(2), dp(8), dp(2));
            tag.setBackground(Fluid.pill((p.warn & 0x00FFFFFF) | 0x24000000));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(dp(8));
            under.addView(tag, lp);
        }
        words.addView(under);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(Fluid.text(activity, valueText(s, stored.get(s.key)) + "  →  ", 15, p.sub, Typeface.DEFAULT));
        row.addView(Fluid.text(activity, valueText(s, draft.get(s.key)), 15, p.accent, Fluid.BOLD));
        return row;
    }

    private static String valueText(Setting s, int v) {
        if (s instanceof BooleanSetting) return v != 0 ? "On" : "Off";
        return String.valueOf(v);
    }

    private String nameOf(Setting s) {
        for (int i = 0; i < 4; i++) {
            if (s == ON[i]) return ON_NAMES[i];
            if (s == GlassLook.PART_OWN[i]) return "Own feel";
            if (s == GlassLook.PART_FROST[i]) return "Frost";
            if (s == GlassLook.PART_MILK[i]) return "Milk";
            if (s == GlassLook.PART_RIM[i]) return "Rim light";
        }
        if (s == LiquidGlassNavBarPatch.EFFECTS.enabled) return "Liquid Glass";
        if (s == LiquidGlassNavBarPatch.REELS_CLEAR_GLASS) return "Clear glass";
        return s.title;
    }

    private String whereOf(Setting s) {
        for (int i = 0; i < 4; i++) {
            if (s == ON[i] || s == GlassLook.PART_OWN[i] || s == GlassLook.PART_FROST[i]
                    || s == GlassLook.PART_MILK[i] || s == GlassLook.PART_RIM[i]) {
                return NAMES[i];
            }
        }
        if (s == GlassLook.FROST || s == GlassLook.MILK || s == GlassLook.RIM
                || s == LiquidGlassNavBarPatch.EFFECTS.enabled || s == LiquidGlassNavBarPatch.JELLY) return "Every place";
        if (s == LiquidGlassNavBarPatch.GLASS_CHATS || s == LiquidGlassNavBarPatch.CHATS_BLUR) return "Chats";
        if (s == LiquidGlassNavBarPatch.FROSTED_EDGES) return "Screen edges";
        return NAMES[partOf(s)];
    }

    private void applyNow() {
        for (Setting s : changed()) {
            write(s, draft.get(s.key));
            stored.put(s.key, draft.get(s.key));
        }
        GlassLook.setDraft(null);
        GlassLook.changed();
        updateStatus();
    }

    // endregion

    // region Help

    /** What each thing in the studio does: one sheet, the part on show first among the parts. */
    private static final String[][] HELP_GENERAL = {
            {"The previews", "Instagram's header, Reels, share menu and comments with your glass on them. "
                    + "Drag them sideways or tap one at the side to see another."},
            {"Hold to compare", "Shows the part in Instagram's own look, without the glass, while you hold it."},
            {"Feel", "How the glass looks on every place: a style, or Frost, Milk and Rim light by hand. A "
                    + "place can have its own feel instead, on its page."},
            {"Jelly mode", LiquidGlassNavBarPatch.JELLY_HELP},
            {"Where it shows", "Every place the glass can be, with its switch. Tap a place for its page: its "
                    + "own settings and its own feel. The tab bar opens the Glass garage."},
            {"Frost", "How strongly what's behind the glass is blurred. Low is clearer, high is softer."},
            {"Milk", "How much white (black in dark mode) is mixed into the glass. Words on the sheets and "
                    + "under the header always stay readable, however low it goes."},
            {"Rim light", "How bright the light along the glass's edge is."},
            {"Apply", "Nothing changes in Instagram until you press it. Reset puts every value back to its default."},
    };
    private static final String[][][] HELP_PARTS = {
            {{"Header glass", "The top of Home and Explore blurs what scrolls under it, fading out below."},
                    {"Reach", "How far below the header the blur reaches."},
                    {"Edge only", "On, the blur at the top of the screen and behind the bar shrinks to a thin "
                            + "lip at the very edge, so more of the feed stays visible. Off, it reaches as far "
                            + "as it always has."},
                    {"Thin top edge", "Needs Edge only. Keeps the top lip to the screen's edge instead of "
                            + "covering the status bar. Looks best with Hide status bar (under When scrolling, "
                            + "set to Hide), which hides the clock and icons while the bar is hidden."},
                    {"Glass buttons", "Round glass behind the new post and heart buttons."},
                    {"White title", "\"For you\" turns white with a soft shadow once posts scroll under it, "
                            + "so it reads over dark photos."}},
            {{"Reels glass", "A frosted strip under each reel's caption, which scrolls away with the reel."},
                    {"Strip height", "How tall that strip is."},
                    {"Clear glass", "The tab bar turns clearer glass over a reel."},
                    {"Full screen", "Reels fill the whole screen, up behind the clock. Off, the status bar "
                            + "stays black above them."}},
            {{"Glass share menu", "The share sheet becomes frosted glass."},
                    {"Roundness", "How round its top corners are."},
                    {"Glass buttons", "Add to story, Copy link and the rest get glass, not grey circles."}},
            {{"Glass comments", "The comments sheet becomes frosted glass."},
                    {"Roundness", "How round its top corners are."},
                    {"Glass text field", "The field you type a comment in gets glass."}},
    };

    private void showHelp() {
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle("What each thing does"));
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(24), dp(4), dp(24), dp(4));
        for (String[] row : HELP_GENERAL) helpRow(rows, row);
        // The place whose page was open last first, then the others in order.
        for (int k = 0; k < 4; k++) {
            int which = ((shownPart < 4 ? shownPart : part) + k) % 4;
            TextView heading = Fluid.text(activity, NAMES[which], 13, p.sub, Fluid.BOLD);
            heading.setAllCaps(true);
            heading.setLetterSpacing(0.04f);
            heading.setPadding(0, dp(22), 0, 0);
            rows.addView(heading);
            for (String[] row : HELP_PARTS[which]) helpRow(rows, row);
        }
        ScrollView scroller = new ScrollView(activity);
        scroller.setVerticalScrollBarEnabled(false);
        scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroller.addView(rows);
        int max = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.62f);
        scroller.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        FrameLayout box = new FrameLayout(activity) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
            }
        };
        box.addView(scroller);
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.topMargin = dp(10);
        sheet.addView(box, boxLp);
        Runnable[] close = new Runnable[1];
        TextView done = Fluid.button(activity, p, "Got it", true, () -> close[0].run());
        LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        doneLp.setMargins(dp(16), dp(16), dp(16), 0);
        sheet.addView(done, doneLp);
        close[0] = BottomSheet.present(activity, sheet, p.dark ? 0.45f : 0.3f, p.dark, false, null);
    }

    private void helpRow(LinearLayout rows, String[] row) {
        TextView name = Fluid.text(activity, row[0], 15, p.text, Fluid.BOLD);
        name.setPadding(0, dp(14), 0, 0);
        rows.addView(name);
        TextView say = Fluid.text(activity, row[1], 14, p.sub, Typeface.DEFAULT);
        say.setLineSpacing(0, 1.2f);
        say.setPadding(0, dp(3), 0, 0);
        rows.addView(say);
    }

    // endregion

    // region Sheets

    @Override
    protected LinearLayout sheetCard() {
        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        // Its card and corners come from BottomSheet.
        sheet.setPadding(0, dp(10), 0, dp(20));
        View handle = new View(activity);
        handle.setBackground(Fluid.pill(p.off));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(36), dp(5));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        sheet.addView(handle, lp);
        return sheet;
    }

    @Override
    protected TextView sheetTitle(String s) {
        TextView t = Fluid.text(activity, s, 21, p.text, Fluid.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(24), dp(18), dp(24), 0);
        return t;
    }

    @Override
    protected TextView sheetText(String s) {
        TextView t = Fluid.text(activity, s, 14, p.sub, Typeface.DEFAULT);
        t.setGravity(Gravity.CENTER);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(dp(28), dp(8), dp(28), 0);
        return t;
    }

    /** Like the menu's: a pill button (Discard on the apply sheet is red like the garage's). */
    @Override
    protected TextView sheetPlain(String label, Runnable action) {
        return Fluid.button(activity, p, label, false, action);
    }

    @Override
    protected float sheetDim() {
        return p.dark ? 0.45f : 0.3f;
    }

    @Override
    protected View sheetButtons(View left, View right) {
        LinearLayout row = new LinearLayout(activity);
        row.setPadding(dp(16), dp(18), dp(16), 0);
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, dp(52), 1f);
        a.setMarginEnd(dp(5));
        LinearLayout.LayoutParams b = new LinearLayout.LayoutParams(0, dp(52), 1f);
        b.setMarginStart(dp(5));
        // On the card colored sheet, a pill that shows in both modes.
        if (left instanceof TextView) left.setBackground(Fluid.pill(p.dark ? p.track : p.bg));
        row.addView(left, a);
        row.addView(right, b);
        return row;
    }

    // endregion
}
