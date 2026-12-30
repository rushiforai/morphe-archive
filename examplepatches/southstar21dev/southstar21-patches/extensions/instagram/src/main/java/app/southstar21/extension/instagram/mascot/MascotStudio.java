package app.southstar21.extension.instagram.mascot;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import app.southstar21.extension.instagram.ui.StudioBase;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.ui.LineIcons;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.instagram.settings.StringSetting;
import app.southstar21.extension.shared.settings.ValueSlider;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The Mascot studio: a live stage on top (Feed, Reels and Dark backdrops, hold to pet), the
 * characters, and Look, Home, Moves and Quiet tabs. Nothing is stored until Apply.
 * CONTRACT (owned by the settings work): keep {@link #open}.
 * <p>
 * Built like the Glass studio: a full screen window of its own, a glass band under the round
 * buttons at the top and a floating glass bar with Say hi and Apply at the bottom. Every value
 * is a draft until Apply, which lists the changes first; back with changes not applied asks
 * what to do with them. Nothing needs a restart: the mascot on screen follows the stored
 * settings (see {@link MascotPatch}).
 */
final class MascotStudio extends StudioBase {
    private static final String[] TABS = {"Look", "Home", "Moves", "Quiet"};
    private static final String[] BACKDROPS = {"Feed", "Reels", "Dark"};
    /** Short names for the home cards, side by side. */
    private static final String[] HOME_NAMES = {"On the bar", "Bubble", "Edges"};
    private static final String[] NOTES = {
            "Colors and clothes only change how it looks. It acts the same.",
            "A tap on it is a pet. On the bar, a button just behind it still gets your tap.",
            "Hold Pet on the preview to feel the bounce.",
            "Long-press it anywhere for Nap and Hide for an hour.",
    };
    /** The floating bar's height, dp: its 52 dp buttons and 7 dp of glass round them. */
    private static final int BAR_DP = 66;
    /** Body sizes in the tiles, dp: the design's art at 54 and 44 dp across, the body 72% of that. */
    private static final float CHARACTER_BODY_DP = 39, WEAR_BODY_DP = 32;

    /** Every setting the studio edits, in the order its changes are listed. */
    private static Setting[] settings() {
        return new Setting[]{MascotPatch.CHARACTER, MascotPatch.HUE, MascotPatch.WEAR, MascotPatch.SIZE,
                MascotPatch.NAME, MascotPatch.HOME, MascotPatch.IN_REELS, MascotPatch.BOUNCE,
                MascotPatch.FOLLOW_RANGE, MascotPatch.CHATTINESS, MascotPatch.FOLLOWS_FINGER,
                MascotPatch.RUNS_WHILE_SCROLLING, MascotPatch.REACTS_TO_LIKES, MascotPatch.NAP_AFTER,
                MascotPatch.REELS_YAWN, MascotPatch.REELS_MINUTES};
    }

    /** What it grows out of and shrinks back into (the page's studio card), or null. */
    private final View from;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Setting[] all = settings();
    private final Map<String, Object> stored = new HashMap<>();
    private final Map<String, Object> draft = new HashMap<>();

    private LinearLayout list, characterRow, tuneCard;
    private HorizontalScrollView characterBlock, wearBlock;
    private View characterHeading;
    private FrameLayout.LayoutParams barLp, bandLp;
    private TextView subtitle, note;
    private MascotStage stage;
    private int tab;
    /** Sheets up (or about to come up) over the studio: one at a time. */
    private int sheets;
    /** The stages under the studio, paused while it covers them (see {@link MascotStage#coverAll}). */
    private Object covered;

    /** The tab's rows by setting, to find a searched one. */
    private final Map<Setting, View> rows = new HashMap<>();
    private final List<ArtTile> characterTiles = new ArrayList<>();
    private final List<TextView> characterNames = new ArrayList<>();
    private final List<ArtTile> wearTiles = new ArrayList<>();
    private final List<TextView> wearNames = new ArrayList<>();
    private final List<Swatch> swatches = new ArrayList<>();
    private final List<View[]> homeCards = new ArrayList<>();
    private View minutesRow;
    private EditText nameField;

    private MascotStudio(Activity activity, Setting focus, Runnable onClose, View from) {
        super(activity, onClose);
        this.from = from;
        for (Setting s : all) stored.put(s.key, read(s));
        // A name that's just the character's own counts as no name, so it follows a new character.
        stored.put(MascotPatch.NAME.key, nameFor(stored.get(MascotPatch.NAME.key),
                Mascot.Character.of((Integer) stored.get(MascotPatch.CHARACTER.key))));
        draft.putAll(stored);
        tab = tabOf(focus);
    }

    /** The studio on screen, so a second tap on its card doesn't open another over it. */
    private static java.lang.ref.WeakReference<MascotStudio> showing = new java.lang.ref.WeakReference<>(null);

    /**
     * Matches {@link app.southstar21.extension.instagram.settings.PatchSettings.Studio#open}: opens
     * on the tab that has {@code focus} and points it out. {@code fromIcon} is what the studio
     * grows out of (the page's studio card, or the patch's icon), or null.
     */
    static void open(Activity activity, Setting focus, Runnable onClose, View fromIcon) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        MascotStudio open = showing.get();
        if (open != null && !open.closing && open.dialog != null && open.dialog.isShowing()
                && !open.activity.isDestroyed()) return;
        MascotStudio studio = new MascotStudio(activity, focus, onClose, fromIcon);
        showing = new java.lang.ref.WeakReference<>(studio);
        studio.show();
        if (focus != null) studio.handler.postDelayed(() -> studio.reveal(focus), 480);
    }

    /** The tab with {@code s}: the studio's groups on the patch are its tabs, in order. */
    private static int tabOf(Setting s) {
        if (s == null) return 0;
        List<SettingsGroup> groups = MascotPatch.SETTINGS.studioGroups;
        for (int k = 0; k < groups.size() && k < TABS.length; k++) {
            if (groups.get(k).settings.contains(s)) return k;
        }
        return 0;
    }

    // region Values

    private static Object read(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get();
        if (s instanceof IntSetting) return ((IntSetting) s).get();
        if (s instanceof ChoiceSetting) return ((ChoiceSetting) s).get();
        return ((StringSetting) s).get().trim();
    }

    private static void write(Setting s, Object v) {
        if (s instanceof BooleanSetting) ((BooleanSetting) s).set((Boolean) v);
        else if (s instanceof IntSetting) ((IntSetting) s).set((Integer) v);
        else if (s instanceof ChoiceSetting) ((ChoiceSetting) s).set((Integer) v);
        else ((StringSetting) s).set((String) v);
    }

    private static Object defaultOf(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).getDefault();
        if (s instanceof IntSetting) return ((IntSetting) s).getDefault();
        if (s instanceof ChoiceSetting) return ((ChoiceSetting) s).getDefault();
        return "";
    }

    private int i(Setting s) {
        Object v = draft.get(s.key);
        return v instanceof Integer ? (Integer) v : 0;
    }

    private boolean b(BooleanSetting s) {
        return Boolean.TRUE.equals(draft.get(s.key));
    }

    private Mascot.Character character() {
        return Mascot.Character.of(i(MascotPatch.CHARACTER));
    }

    private Mascot.Home home() {
        return Mascot.Home.of(i(MascotPatch.HOME));
    }

    /** Its name as the draft has it: the one typed, or the character's. */
    private String draftName() {
        Object v = draft.get(MascotPatch.NAME.key);
        String name = v == null ? "" : v.toString().trim();
        return name.isEmpty() ? character().title : name;
    }

    /** {@code value} as {@link MascotPatch#NAME} keeps it for {@code character}: empty for the character's own name. */
    private static String nameFor(Object value, Mascot.Character character) {
        String name = value == null ? "" : value.toString().trim();
        return name.equals(character.title) ? "" : name;
    }

    /** What Apply stores for {@code s}: the draft, with the name as {@link #nameFor} keeps it. */
    private Object value(Setting s) {
        if (s == MascotPatch.NAME) return nameFor(draft.get(s.key), character());
        return draft.get(s.key);
    }

    private void put(Setting s, Object value) {
        Mascot.Character before = character();
        draft.put(s.key, value);
        // A name that's still the old character's follows the new one, as on the hello sheet.
        if (s == MascotPatch.CHARACTER && before != character()
                && nameFor(draft.get(MascotPatch.NAME.key), before).isEmpty()) {
            draft.put(MascotPatch.NAME.key, "");
            if (nameField != null && nameField.length() > 0) nameField.setText("");
        }
        if (s == MascotPatch.CHARACTER || s == MascotPatch.HUE) {
            refreshWearTiles();
            refreshSwatches();
            if (nameField != null) nameField.setHint(Tr.t(character().title));
        }
        if (s == MascotPatch.CHARACTER) markCharacters();
        if (s == MascotPatch.WEAR) markWear();
        if (s == MascotPatch.HOME) markHomes();
        if (s == MascotPatch.REELS_YAWN && minutesRow != null) showMinutes(true);
        refreshStage(s == MascotPatch.HOME);
        updateStatus();
    }

    @Override
    protected List<Setting> changed() {
        return changedOf(java.util.Arrays.asList(all), s -> !Objects.equals(stored.get(s.key), value(s)));
    }

    // endregion

    // region Window

    private void show() {
        dialog = newDialog();
        root = newRoot();
        // The page itself holds the focus, so the name field doesn't take it on open (which
        // scrolled the page down to it and could bring the keyboard up), nor again once it's done.
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);
        noFocusBox(root);

        list = new LinearLayout(activity);
        scroll = addScroll(list);

        bandLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(100), Gravity.TOP);
        addBand(bandLp);
        FrameLayout top = addTopRow(null, this::resetAll);

        // The bottom: Say hi and Apply on a floating glass bar.
        LinearLayout buttons = new LinearLayout(activity);
        TextView hi = Fluid.button(activity, p, "Say hi", false, () -> stage.sayHi(draftName()));
        buttons.addView(hi, new LinearLayout.LayoutParams(0, dp(52), 1f));
        apply = Fluid.button(activity, p, "Apply", true, () -> {
            if (changes() > 0) applySheet();
        });
        LinearLayout.LayoutParams applyLp = new LinearLayout.LayoutParams(0, dp(52), 1f);
        applyLp.setMarginStart(dp(10));
        buttons.addView(apply, applyLp);
        barLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(BAR_DP), Gravity.BOTTOM);
        barLp.setMarginStart(dp(16));
        barLp.setMarginEnd(dp(16));
        addBar(buttons, barLp);

        FrameLayout.LayoutParams topLp = (FrameLayout.LayoutParams) top.getLayoutParams();
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            // The bars, a cutout (the sides too, in landscape) and the keyboard, which the bar
            // rides up above while the name is typed.
            Bars bars = Bars.of(insets);
            int t = bars.top, b = bars.bottom, l = bars.left, r = bars.right, keyboard = bars.keyboard;
            int bottom = Math.max(b, keyboard);
            bandLp.height = t + dp(84);
            topLp.topMargin = t;
            topLp.leftMargin = l;
            topLp.rightMargin = r;
            barLp.bottomMargin = bottom + dp(18);
            barLp.leftMargin = l + dp(16);
            barLp.rightMargin = r + dp(16);
            // Room under the last card for the bar and a gap above it.
            scroll.setPadding(l, t + dp(54), r, bottom + dp(18 + BAR_DP + 26));
            root.requestLayout();
            // The keyboard came up (or the bar moved): the field being typed in stays in view,
            // once the page is laid out with the new room.
            keepFocusInViewSoon();
            return insets.consumeSystemWindowInsets();
        });

        buildContent();

        host = new FrameLayout(activity);
        host.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        fillWindow(true);
        dialog.setOnDismissListener(d -> {
            stopPetting();
            uncoverStages();
            handler.removeCallbacksAndMessages(null);
            // Gone with its activity (see below): what's under it went too, nothing to rebuild.
            if (onClose != null && !activity.isDestroyed()) onClose.run();
        });
        updateStatus();
        root.setAlpha(0f);
        root.requestFocus();
        // A field tapped (the keyboard on its way, or already up): it comes into view, and again
        // while the keyboard slides in, also when its insets arrive late.
        root.getViewTreeObserver().addOnGlobalFocusChangeListener((was, now) -> {
            if (!(now instanceof EditText)) return;
            keepFocusInViewSoon();
            handler.postDelayed(this::keepFocusInView, 250);
            handler.postDelayed(this::keepFocusInView, 600);
        });
        // The window resized for the keyboard (with no insets of its own to tell): the same.
        scroll.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (b - t != ob - ot) keepFocusInViewSoon();
        });
        // Recreated under it (a new system theme): the studio goes with its activity, not leaked.
        BottomSheet.dismissWithActivity(activity, dialog);
        dialog.show();
        root.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                root.getViewTreeObserver().removeOnPreDrawListener(this);
                // The chosen character and hat in view, also when they're at the end of their rows.
                showChosen(characterBlock, characterTiles, character().ordinal(), false);
                // Over the whole screen once it's in: the live stages under it pause.
                animateOpen(true, () -> {
                    if (!closing && covered == null) covered = MascotStage.coverAll(root);
                });
                return true;
            }
        });
    }

    private void uncoverStages() {
        if (covered == null) return;
        MascotStage.uncover(covered);
        covered = null;
    }

    /** Puts the keyboard away, and the focus back on the page (a typed value is kept). */
    private void hideKeyboard() {
        if (root == null) return;
        View focus = root.findFocus();
        if (focus instanceof EditText) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
            root.requestFocus();
        }
    }

    /**
     * Keeps the field being typed in above the keyboard and the bar riding on it: its bottom (and
     * its label, when there's room) above the bar's top, with a gap.
     */
    private void keepFocusInView() {
        if (root == null || closing || scroll == null) return;
        View focus = root.findFocus();
        if (!(focus instanceof EditText) || !focus.isShown()) return;
        int top = topInList(focus);
        if (top < 0) return;
        int bottom = top + focus.getHeight();
        // The name: its label over it comes along.
        View row = focus == nameField ? rows.get(MascotPatch.NAME) : null;
        int rowTop = row == null ? -1 : topInList(row);
        if (rowTop >= 0 && rowTop < top) top = rowTop;
        scrollToShow(top, bottom - top, dp(16));
    }

    /** {@link #keepFocusInView} once the page is laid out again (the new room counted). */
    private void keepFocusInViewSoon() {
        if (root == null) return;
        afterLayout(root, this::keepFocusInView);
        root.invalidate();
    }

    /** No grey box round a focused tile or swatch (after a key press): they show their own state. */
    private static void noFocusBox(View v) {
        v.setDefaultFocusHighlightEnabled(false);
    }

    private static boolean isIn(View v, View parent) {
        while (v != null) {
            if (v == parent) return true;
            ViewParent up = v.getParent();
            v = up instanceof View ? (View) up : null;
        }
        return false;
    }

    /** Runs {@code r} once {@code v} is laid out (before its next frame is drawn). */
    private static void afterLayout(View v, Runnable r) {
        v.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (v.getViewTreeObserver().isAlive()) v.getViewTreeObserver().removeOnPreDrawListener(this);
                r.run();
                return true;
            }
        });
    }

    /** {@code v}'s top in {@link #list}, or -1 when it isn't in it. */
    private int topInList(View v) {
        int y = 0;
        while (v != null && v != list) {
            y += v.getTop();
            ViewParent parent = v.getParent();
            v = parent instanceof View ? (View) parent : null;
        }
        return v == list ? y : -1;
    }

    /**
     * Scrolls as little as it takes to show {@code height} px from {@code top} of the list (and
     * {@code gap} round it) between the glass band at the top and the bar at the bottom (riding
     * on the keyboard while it's up). Nothing moves when it's already in view.
     */
    private void scrollToShow(int top, int height, int gap) {
        int y = scroll.getScrollY();
        // The list starts under the round buttons; the band's glass reaches a little lower.
        int under = Math.max(0, bandLp.height - scroll.getPaddingTop());
        // The bar's top, in the list's terms (the scroll fills the window).
        int seen = scroll.getHeight() - scroll.getPaddingTop() - barLp.bottomMargin - dp(BAR_DP);
        int to = y;
        if (top - gap < y + under) {
            to = top - gap - under;
        } else if (top + height + gap > y + seen) {
            // Its bottom into view, but never its top out of it.
            to = Math.min(top - gap - under, top + height + gap - seen);
        }
        if (to != y) scroll.smoothScrollTo(0, Math.max(0, to));
    }

    /** Scrolls a row of tiles so its chosen one is in view. */
    private void showChosen(HorizontalScrollView row, List<ArtTile> tiles, int index, boolean animate) {
        if (row == null || index < 0 || index >= tiles.size()) return;
        View tile = (View) tiles.get(index).getParent();
        int x = row.getScrollX(), w = row.getWidth(), edge = dp(18);
        if (w <= 0) return;
        int to = x;
        if (tile.getLeft() - edge < x) to = tile.getLeft() - edge;
        else if (tile.getRight() + edge > x + w) to = tile.getRight() + edge - w;
        if (to == x) return;
        if (animate) row.smoothScrollTo(Math.max(0, to), 0);
        else row.scrollTo(Math.max(0, to), 0);
    }

    /** Where it grows from, in the window's coordinates, or null to fade in place. */
    private RectF origin() {
        if (from == null || !from.isAttachedToWindow() || from.getWidth() == 0 || host == null) return null;
        int[] at = new int[2], hostAt = new int[2];
        from.getLocationOnScreen(at);
        host.getLocationOnScreen(hostAt);
        float left = at[0] - hostAt[0], top = at[1] - hostAt[1];
        if (top + from.getHeight() < 0 || top > host.getHeight()) return null;
        return new RectF(left, top, left + from.getWidth(), top + from.getHeight());
    }

    /**
     * Grows the studio out of {@link #from} (or shrinks it back into it), the way the glass
     * garage grows out of its card; without one, it fades and scales in place.
     */
    private void animateOpen(boolean open, Runnable end) {
        RectF origin = origin();
        float w = root.getWidth(), h = root.getHeight();
        if (origin == null || w <= 0 || h <= 0) {
            if (open) {
                root.setScaleX(0.94f);
                root.setScaleY(0.94f);
                growIn().withEndAction(end).start();
            } else {
                shrinkOut().withEndAction(end).start();
            }
            return;
        }
        float corner = 24 * density;
        ValueAnimator animator = ValueAnimator.ofFloat(open ? 0f : 1f, open ? 1f : 0f);
        animator.setDuration(open ? 480 : 360);
        animator.setInterpolator(open ? Motion.SPRING : Motion.EASE);
        animator.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            float left = origin.left * (1f - f), top = origin.top * (1f - f);
            float right = origin.right + (w - origin.right) * f, bottom = origin.bottom + (h - origin.bottom) * f;
            float scale = Math.max(0.01f, (right - left) / w);
            int clip = Math.round(Math.min(h, (bottom - top) / scale));
            float r = corner * (1f - f) / scale;
            root.setPivotX(0);
            root.setPivotY(0);
            root.setScaleX(scale);
            root.setScaleY(scale);
            root.setTranslationX(left);
            root.setTranslationY(top);
            root.setAlpha(Math.min(1f, Math.max(0f, f / 0.2f)));
            boolean full = f >= 1f;
            root.setClipToOutline(!full);
            root.setOutlineProvider(full ? ViewOutlineProvider.BACKGROUND : new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), clip, r);
                }
            });
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (end != null) end.run();
            }
        });
        animator.start();
    }

    @Override
    protected void close() {
        if (closing) return;
        closing = true;
        stopPetting();
        hideKeyboard();
        // What's under the studio goes on as it shrinks away.
        uncoverStages();
        animateOpen(false, () -> {
            // Not once its activity is gone: its window went with it, and dismissing would throw.
            if (!dialog.isShowing() || activity.isDestroyed()) return;
            try {
                dialog.dismiss();
            } catch (IllegalArgumentException ignored) {
                // Already taken off the screen.
            }
        });
    }

    /** Closes, first asking about changes that aren't applied yet. */
    @Override
    protected void requestClose() {
        if (closing || sheets > 0) return;
        int count = changes();
        if (count == 0) {
            close();
            return;
        }
        hideKeyboard();
        // Held while it's up, and until the list of changes is up, so nothing else opens in between.
        askApply(count, true, () -> sheets++, () -> sheets--);
    }

    // endregion

    // region Page

    private void buildContent() {
        LinearLayout head = new LinearLayout(activity);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(dp(24), dp(2), dp(24), 0);
        head.addView(Fluid.title(activity, MascotPatch.SETTINGS.studioTitle, p));
        subtitle = Fluid.text(activity, "", 14, p.sub, Typeface.DEFAULT);
        subtitle.setPadding(0, dp(6), 0, 0);
        head.addView(subtitle);
        list.addView(head);

        // The stage: the real mascot, with the draft on it.
        stage = new MascotStage(activity, p);
        stage.setBackdrop(p.dark ? MascotStage.DARK : MascotStage.FEED);
        // A soft shadow under it, as designed (on black it wouldn't show).
        if (!p.dark) stage.setElevation(dp(3));
        LinearLayout.LayoutParams stageLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(250));
        stageLp.setMargins(dp(16), dp(22), dp(16), 0);
        list.addView(stage, stageLp);
        refreshStage(false);

        // Its backdrops, and Pet.
        LinearLayout tools = new LinearLayout(activity);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        tools.setPadding(dp(16), dp(12), dp(16), 0);
        Fluid.Segmented backdrops = new Fluid.Segmented(activity, p, BACKDROPS, stage.backdrop(), 42, 13);
        backdrops.setListener(stage::setBackdrop);
        tools.addView(backdrops, new LinearLayout.LayoutParams(0, dp(42), 1f));
        LinearLayout.LayoutParams petLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        petLp.setMarginStart(dp(10));
        tools.addView(petButton(), petLp);
        list.addView(tools);

        characterHeading = Fluid.heading(activity, "Characters", p);
        list.addView(characterHeading);
        HorizontalScrollView row = new HorizontalScrollView(activity);
        row.setHorizontalScrollBarEnabled(false);
        row.setOverScrollMode(View.OVER_SCROLL_NEVER);
        characterRow = new LinearLayout(activity);
        characterRow.setPadding(dp(18), 0, dp(18), dp(4));
        row.addView(characterRow);
        list.addView(row);
        characterBlock = row;
        fillCharacters();

        list.addView(Fluid.heading(activity, "Tune", p));
        FrameLayout segBox = new FrameLayout(activity);
        segBox.setPadding(dp(16), 0, dp(16), 0);
        Fluid.Segmented tabs = new Fluid.Segmented(activity, p, TABS, tab, 40, 12);
        tabs.setListener(index -> {
            if (index == tab) return;
            tab = index;
            // A shorter tab would end the page above where it's scrolled to, and the scroll
            // would pull everything down under the finger: the list keeps the height it needs
            // to stay put.
            list.setMinimumHeight(scroll.getScrollY() + scroll.getHeight() - scroll.getPaddingTop()
                    - scroll.getPaddingBottom());
            fillTune(true);
        });
        segBox.addView(tabs, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
        list.addView(segBox);
        tuneCard = new Fluid.RowCard(activity, dp(6), dp(6));
        tuneCard.setBackground(Fluid.card(activity, p, 24));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(dp(16), dp(12), dp(16), 0);
        list.addView(tuneCard, cardLp);
        note = Fluid.text(activity, "", 13, p.sub, Typeface.DEFAULT);
        note.setLineSpacing(0, 1.2f);
        note.setPadding(dp(32), dp(12), dp(32), dp(8));
        list.addView(note);
        fillTune(false);
    }

    private void refreshStage(boolean animate) {
        if (stage == null) return;
        stage.setLook(character(), i(MascotPatch.HUE), Mascot.Wear.of(i(MascotPatch.WEAR)), i(MascotPatch.SIZE),
                i(MascotPatch.BOUNCE) / 100f, i(MascotPatch.CHATTINESS) / 100f, b(MascotPatch.IN_REELS),
                b(MascotPatch.FOLLOWS_FINGER), home(), animate);
    }

    /** The title's line, Apply and the stage's chip, from the draft. */
    private void updateStatus() {
        int count = changes();
        subtitle.setText(count == 0 ? Tr.f("%1$s, %2$s now", draftName(), Tr.t(MascotSheets.where(home())))
                : Tr.f("%1$s, %2$s", draftName(), Tr.n(count, "1 change not applied yet", "%s changes not applied yet")));
        // As designed: "Applied" once there's nothing left to apply.
        apply.setText(Tr.t(count == 0 ? "Applied" : "Apply"));
        apply.setContentDescription(count == 0 ? Tr.t("Applied, nothing to apply")
                : Tr.n(count, "Apply 1 change", "Apply %s changes"));
        apply.setTextColor(count == 0 ? p.sub : Color.WHITE);
        apply.setBackground(Fluid.pill(count == 0 ? p.idle : p.accent));
        stage.setChip(count == 0 ? null : "Preview");
    }

    /** Pets the mascot on the stage for as long as it's held. */
    @SuppressLint("ClickableViewAccessibility")
    private View petButton() {
        LinearLayout b = new LinearLayout(activity);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPaddingRelative(dp(14), 0, dp(16), 0);
        b.setBackground(Fluid.card(activity, p, 21));
        ImageView hand = new ImageView(activity);
        hand.setImageDrawable(PatchIcons.line("hand", p.icon, density, 18, 2f));
        b.addView(hand, new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView label = Fluid.text(activity, "Pet", 13, p.text, Fluid.BOLD);
        label.setPaddingRelative(dp(6), 0, 0, 0);
        b.addView(label);
        b.setContentDescription(Tr.t("Hold to pet it"));
        b.setClickable(true);
        b.setFocusable(true);
        noFocusBox(b);
        // For TalkBack, whose double tap is a click: one pet.
        b.setOnClickListener(v -> stage.pet());
        b.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.92f).scaleY(0.88f).setDuration(Motion.FAST).setInterpolator(Motion.EASE).start();
                startPetting();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.EASE).start();
                stopPetting();
            }
            return true;
        });
        return b;
    }

    private final Runnable petting = new Runnable() {
        @Override
        public void run() {
            stage.pet();
            handler.postDelayed(this, 420);
        }
    };

    private void startPetting() {
        handler.removeCallbacks(petting);
        petting.run();
    }

    private void stopPetting() {
        handler.removeCallbacks(petting);
    }

    // endregion

    // region Characters

    private void fillCharacters() {
        characterRow.removeAllViews();
        characterTiles.clear();
        characterNames.clear();
        for (Mascot.Character c : Mascot.Character.values()) {
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            ArtTile art = new ArtTile(activity, p, p.card, 24, CHARACTER_BODY_DP);
            art.setLook(c, 0, Mascot.Wear.NOTHING);
            tile.addView(art, new LinearLayout.LayoutParams(dp(86), dp(86)));
            TextView name = Fluid.text(activity, c.title, 13, p.sub, Fluid.BOLD);
            name.setGravity(Gravity.CENTER_HORIZONTAL);
            name.setPadding(0, dp(4), 0, 0);
            tile.addView(name);
            tile.setClickable(true);
            tile.setFocusable(true);
            noFocusBox(tile);
            tile.setOnClickListener(v -> {
                if (character() == c) return;
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                put(MascotPatch.CHARACTER, c.ordinal());
                showChosen(characterBlock, characterTiles, c.ordinal(), true);
            });
            Fluid.press(tile, 0.94f, 0.92f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(2), dp(4), dp(2), 0);
            characterRow.addView(tile, lp);
            characterTiles.add(art);
            characterNames.add(name);
        }
        markCharacters();
    }

    private void markCharacters() {
        Mascot.Character now = character();
        for (int k = 0; k < characterTiles.size(); k++) {
            boolean on = k == now.ordinal();
            Mascot.Character c = Mascot.Character.of(k);
            characterTiles.get(k).setChosen(on);
            characterNames.get(k).setTextColor(on ? p.accentInk : p.sub);
            ((View) characterTiles.get(k).getParent()).setContentDescription(Tr.t(c.title) + ". " + Tr.t(c.blurb)
                    + (on ? " " + Tr.t("Chosen.") : ""));
        }
    }

    // endregion

    // region Tune

    private void fillTune(boolean animate) {
        // A field being typed in goes with its tab: the keyboard goes too, and what was typed stays.
        View focus = root == null ? null : root.findFocus();
        if (isIn(focus, tuneCard)) hideKeyboard();
        tuneCard.removeAllViews();
        rows.clear();
        wearTiles.clear();
        wearNames.clear();
        swatches.clear();
        homeCards.clear();
        minutesRow = null;
        nameField = null;
        wearBlock = null;
        switch (tab) {
            case 0:
                look();
                break;
            case 1:
                homeTab();
                break;
            case 2:
                tuneCard.addView(slider(MascotPatch.BOUNCE));
                tuneCard.addView(slider(MascotPatch.FOLLOW_RANGE));
                tuneCard.addView(slider(MascotPatch.CHATTINESS));
                tuneCard.addView(toggle(MascotPatch.FOLLOWS_FINGER));
                tuneCard.addView(toggle(MascotPatch.RUNS_WHILE_SCROLLING));
                tuneCard.addView(toggle(MascotPatch.REACTS_TO_LIKES));
                break;
            default:
                tuneCard.addView(slider(MascotPatch.NAP_AFTER));
                tuneCard.addView(toggle(MascotPatch.REELS_YAWN));
                minutesRow = slider(MascotPatch.REELS_MINUTES);
                tuneCard.addView(minutesRow);
                showMinutes(false);
                break;
        }
        note.setText(Tr.t(NOTES[tab]));
        if (!animate) return;
        // The new settings rise in one after another, as in the glass garage.
        for (int k = 0; k < tuneCard.getChildCount(); k++) {
            View child = tuneCard.getChildAt(k);
            if (child.getVisibility() != View.VISIBLE) continue;
            // An off row rises in faint, as it stays.
            float alpha = child instanceof Row && ((Row) child).off ? OFF_ALPHA : 1f;
            child.setAlpha(0f);
            child.setTranslationY(dp(12));
            child.animate().alpha(alpha).translationY(0f).setStartDelay(k * 35L).setDuration(Motion.LONG).setInterpolator(Motion.EASE).start();
        }
    }

    private TextView label(String s, int top, int bottom) {
        TextView t = Fluid.text(activity, s, 13, p.sub, Fluid.BOLD);
        t.setPadding(dp(20), dp(top), dp(20), dp(bottom));
        return t;
    }

    private void look() {
        LinearLayout color = new LinearLayout(activity);
        color.setOrientation(LinearLayout.VERTICAL);
        color.addView(label("Color", 12, 0));
        LinearLayout swatchRow = new LinearLayout(activity);
        swatchRow.setPadding(dp(8), dp(10), dp(8), dp(2));
        for (int k = 0; k < Mascot.HUES.length; k++) {
            Swatch swatch = new Swatch(k);
            swatches.add(swatch);
            swatchRow.addView(swatch, new LinearLayout.LayoutParams(0, dp(48), 1f));
        }
        color.addView(swatchRow);
        tuneCard.addView(color);
        rows.put(MascotPatch.HUE, color);
        refreshSwatches();

        LinearLayout wearing = new LinearLayout(activity);
        wearing.setOrientation(LinearLayout.VERTICAL);
        wearing.addView(label("Wearing", 12, 6));
        HorizontalScrollView scroller = new HorizontalScrollView(activity);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        wearBlock = scroller;
        LinearLayout wearRow = new LinearLayout(activity);
        wearRow.setPadding(dp(12), 0, dp(12), dp(6));
        for (Mascot.Wear wear : Mascot.Wear.values()) {
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            ArtTile art = new ArtTile(activity, p, p.bg, 20, WEAR_BODY_DP);
            tile.addView(art, new LinearLayout.LayoutParams(dp(74), dp(74)));
            TextView name = Fluid.text(activity, wear.title, 12, p.sub, Fluid.MEDIUM);
            name.setGravity(Gravity.CENTER_HORIZONTAL);
            name.setPadding(0, dp(2), 0, 0);
            // As wide as its name, not the tile's art: "Headphones" stays whole at large font sizes.
            tile.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            tile.setClickable(true);
            tile.setFocusable(true);
            noFocusBox(tile);
            tile.setOnClickListener(v -> {
                if (i(MascotPatch.WEAR) == wear.ordinal()) return;
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                put(MascotPatch.WEAR, wear.ordinal());
                showChosen(wearBlock, wearTiles, wear.ordinal(), true);
            });
            Fluid.press(tile, 0.94f, 0.92f);
            wearRow.addView(tile, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            wearTiles.add(art);
            wearNames.add(name);
        }
        scroller.addView(wearRow);
        wearing.addView(scroller);
        tuneCard.addView(wearing);
        rows.put(MascotPatch.WEAR, wearing);
        refreshWearTiles();
        markWear();
        afterLayout(tuneCard, () -> showChosen(wearBlock, wearTiles, i(MascotPatch.WEAR), false));

        tuneCard.addView(slider(MascotPatch.SIZE));

        LinearLayout name = new LinearLayout(activity);
        name.setOrientation(LinearLayout.VERTICAL);
        name.setPadding(0, 0, 0, dp(10));
        name.addView(label(MascotPatch.NAME.title, 10, 8));
        // The menu's text field fill: a soft grey, not the page's pure black in dark mode.
        nameField = MascotSheets.nameField(activity, p, p.dark ? SystemColors.TRACK_DARK : p.bg, (String) draft.get(MascotPatch.NAME.key),
                character().title);
        nameField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                put(MascotPatch.NAME, s.toString().trim());
            }
        });
        // Done (or Enter on a keyboard) puts the keyboard away and the focus back on the page, not
        // on the next thing down (a swatch, which then showed a grey focus box).
        nameField.setOnEditorActionListener((v, actionId, event) -> {
            hideKeyboard();
            return true;
        });
        LinearLayout.LayoutParams fieldLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        fieldLp.setMargins(dp(16), 0, dp(16), 0);
        name.addView(nameField, fieldLp);
        tuneCard.addView(name);
        rows.put(MascotPatch.NAME, name);
    }

    private void refreshWearTiles() {
        Mascot.Character c = character();
        int hue = i(MascotPatch.HUE);
        for (int k = 0; k < wearTiles.size(); k++) wearTiles.get(k).setLook(c, hue, Mascot.Wear.of(k));
    }

    private void markWear() {
        int now = i(MascotPatch.WEAR);
        for (int k = 0; k < wearTiles.size(); k++) {
            boolean on = k == now;
            wearTiles.get(k).setChosen(on);
            wearNames.get(k).setTextColor(on ? p.accentInk : p.sub);
            ((View) wearTiles.get(k).getParent()).setContentDescription(Tr.t(Mascot.Wear.of(k).title)
                    + (on ? Tr.t(", chosen") : ""));
        }
    }

    private void refreshSwatches() {
        int now = i(MascotPatch.HUE);
        for (Swatch s : swatches) {
            s.setContentDescription(Tr.t(colorName(character(), s.index)) + (s.index == now ? Tr.t(", chosen") : ""));
            s.invalidate();
        }
    }

    private void homeTab() {
        LinearLayout cards = new LinearLayout(activity);
        cards.setPadding(dp(12), dp(10), dp(12), dp(4));
        for (Mascot.Home h : Mascot.Home.values()) {
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout top = new LinearLayout(activity);
            // The radio by the first line, also when the name takes two.
            top.setGravity(Gravity.TOP);
            FrameLayout radio = new FrameLayout(activity);
            View dot = new View(activity);
            dot.setBackground(oval(p.accent));
            radio.addView(dot, new FrameLayout.LayoutParams(dp(10), dp(10), Gravity.CENTER));
            LinearLayout.LayoutParams radioLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            radioLp.topMargin = dp(1);
            top.addView(radio, radioLp);
            // Three cards side by side leave little room: "On the bar" wraps between its words on
            // narrow phones (or with big text), and shrinks a little when even that won't fit,
            // rather than being cut off.
            TextView name = new FitName(activity, HOME_NAMES[h.ordinal()], 15, 11, 2);
            name.setTextColor(p.text);
            name.setTypeface(Fluid.BOLD);
            name.setPaddingRelative(dp(8), 0, 0, 0);
            top.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(top);
            TextView sub = Fluid.text(activity, h.sub, 12, p.sub, Typeface.DEFAULT);
            sub.setLineSpacing(0, 1.25f);
            sub.setPadding(0, dp(5), 0, 0);
            card.addView(sub);
            card.setClickable(true);
            card.setFocusable(true);
            noFocusBox(card);
            card.setOnClickListener(v -> {
                if (home() == h) return;
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                put(MascotPatch.HOME, h.ordinal());
            });
            Fluid.press(card, 0.95f, 0.93f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lp.setMargins(dp(4), 0, dp(4), 0);
            cards.addView(card, lp);
            homeCards.add(new View[]{card, radio, dot});
        }
        tuneCard.addView(cards);
        rows.put(MascotPatch.HOME, cards);
        markHomes();
        tuneCard.addView(toggle(MascotPatch.IN_REELS));
    }

    /**
     * A short name that wraps only between words, in at most {@code lines} lines: it shrinks (to
     * {@code smallestSp} at the least) until it fits so, never cut inside a word.
     */
    private static final class FitName extends TextView {
        private final float largest, smallest, step;
        private final int lines;
        private final Paint measure = new Paint(Paint.ANTI_ALIAS_FLAG);

        FitName(Context context, String text, float sp, float smallestSp, int lines) {
            super(context);
            setText(Tr.t(text));
            setIncludeFontPadding(false);
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, sp);
            setMaxLines(lines);
            this.lines = lines;
            largest = getTextSize();
            float scaled = context.getResources().getDisplayMetrics().scaledDensity;
            smallest = Math.min(largest, smallestSp * scaled);
            step = Math.max(1f, 0.5f * scaled);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            if (MeasureSpec.getMode(widthSpec) != MeasureSpec.UNSPECIFIED) {
                float room = MeasureSpec.getSize(widthSpec) - getCompoundPaddingLeft() - getCompoundPaddingRight();
                float size = largest;
                while (size > smallest && !fits(size, room)) size = Math.max(smallest, size - step);
                if (size != getTextSize()) setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
            }
            super.onMeasure(widthSpec, heightSpec);
        }

        /** Whether the words, broken only between them, take at most {@link #lines} lines of {@code room}. */
        private boolean fits(float size, float room) {
            measure.set(getPaint());
            measure.setTextSize(size);
            float space = measure.measureText(" "), line = -1;
            int used = 1;
            for (String word : getText().toString().trim().split("\\s+")) {
                float w = measure.measureText(word);
                if (w > room) return false;
                if (line < 0) {
                    line = w;
                } else if (line + space + w <= room) {
                    line += space + w;
                } else {
                    used++;
                    line = w;
                }
            }
            return used <= lines;
        }
    }

    private void markHomes() {
        int now = i(MascotPatch.HOME);
        for (int k = 0; k < homeCards.size(); k++) {
            boolean on = k == now;
            View[] views = homeCards.get(k);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(18));
            bg.setColor(Color.TRANSPARENT);
            bg.setStroke(on ? dp(2) : Math.max(1, dp(1)), on ? p.accent : p.off);
            views[0].setBackground(bg);
            GradientDrawable ring = new GradientDrawable();
            ring.setShape(GradientDrawable.OVAL);
            ring.setStroke(dp(2), on ? p.accent : p.off);
            views[1].setBackground(ring);
            views[2].setVisibility(on ? View.VISIBLE : View.INVISIBLE);
            Mascot.Home h = Mascot.Home.of(k);
            views[0].setContentDescription(Tr.t(h.title) + ". " + Tr.t(h.sub) + (on ? ". " + Tr.t("Chosen.") : ""));
        }
    }

    private static GradientDrawable oval(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        return d;
    }

    /**
     * A number: the menu's own slider row, its icon and name inside, the default under it, and
     * the setting's line from the patch's page under that.
     */
    private View slider(IntSetting s) {
        Row box = new Row(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(8), dp(16), dp(6));
        ValueSlider slider = new ValueSlider(activity, p, s, v -> format(s, v),
                null, new ValueSlider.Listener() {
            @Override
            public void moved(int value) {
                put(s, value);
            }

            @Override
            public void set(int before, int after) {
                put(s, after);
            }
        });
        slider.show(i(s));
        slider.setContentDescription(Tr.t(s.title));
        box.addView(slider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (s.summary != null && !s.summary.isEmpty()) {
            TextView about = Fluid.text(activity, s.summary, 13, p.sub, Typeface.DEFAULT);
            about.setLineSpacing(0, 1.15f);
            about.setPadding(dp(14), dp(6), dp(14), dp(2));
            box.addView(about);
        }
        rows.put(s, box);
        return box;
    }

    /** A setting's row that can be shown off: dimmed, in its place, and taking no touches. */
    private static final class Row extends LinearLayout {
        boolean off;

        Row(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            // Off, the touch stops here: nothing in it moves, and nothing under it gets it.
            return off || super.dispatchTouchEvent(e);
        }
    }

    /** How faint a row is while it's off. */
    private static final float OFF_ALPHA = 0.38f;

    /** A switch, named and described as on the patch's page. */
    private View toggle(BooleanSetting s) {
        SpringSwitch sw = new SpringSwitch(activity, p.dark, p.accent);
        sw.setChecked(b(s), false);
        sw.setListener(on -> put(s, on));
        LinearLayout row = Fluid.switchRow(activity, p, s.title, s.summary, sw);
        rows.put(s, row);
        return row;
    }

    /**
     * The long run's slider works only while yawning is on. Off, it stays where it is, faint and
     * taking no touches, so nothing under the finger moves when yawning is switched.
     */
    private void showMinutes(boolean animate) {
        if (!(minutesRow instanceof Row)) return;
        Row row = (Row) minutesRow;
        boolean off = !b(MascotPatch.REELS_YAWN);
        row.off = off;
        // TalkBack skips its slider while it's off, and says why.
        row.setImportantForAccessibility(off ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        row.setContentDescription(off ? Tr.f("%s, off while it doesn't yawn", Tr.t(MascotPatch.REELS_MINUTES.title)) : null);
        for (int k = 0; k < row.getChildCount(); k++) {
            row.getChildAt(k).setImportantForAccessibility(off ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                    : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        }
        float alpha = off ? OFF_ALPHA : 1f;
        row.animate().cancel();
        if (animate) row.animate().alpha(alpha).setDuration(Motion.BASE).setInterpolator(Motion.EASE).start();
        else row.setAlpha(alpha);
    }

    /** A value with its unit, as the menu shows it: 40%, 20 s, 36 dp. */
    static String format(IntSetting s, int v) {
        if (s.unit == null) return String.valueOf(v);
        return "%".equals(s.unit) ? v + s.unit : v + " " + s.unit;
    }

    // endregion

    // region Focus

    /** Scrolls to {@code s} and lights it up for a moment, so the eye finds it. */
    private void reveal(Setting s) {
        // The long run works only while yawning is on: point out the switch that turns it on.
        if (s == MascotPatch.REELS_MINUTES && !b(MascotPatch.REELS_YAWN)) s = MascotPatch.REELS_YAWN;
        View target = s == MascotPatch.CHARACTER ? characterBlock : rows.get(s);
        if (target == null || closing || !target.isShown()) return;
        int y = topInList(target);
        if (y < 0) return;
        int height = target.getHeight();
        // The characters come with their heading, which keeps clear of the glass band too.
        int head = s == MascotPatch.CHARACTER && characterHeading != null ? topInList(characterHeading) : -1;
        if (head >= 0 && head < y) {
            height += y - head;
            y = head;
        }
        // Only as far as it takes to show it: the characters (from the long-press menu's "Change
        // mascot") are usually in view already, under the stage, which then stays in view too.
        scrollToShow(y, height, dp(16));
        if (s == MascotPatch.CHARACTER) showChosen(characterBlock, characterTiles, character().ordinal(), true);
        if (s == MascotPatch.WEAR) showChosen(wearBlock, wearTiles, i(MascotPatch.WEAR), true);
        Drawable before = target.getBackground();
        GradientDrawable lit = new GradientDrawable();
        lit.setColor((p.accent & 0x00FFFFFF) | 0x1F000000);
        lit.setCornerRadius(dp(18));
        lit.setStroke(dp(2), p.accent);
        // The character row runs edge to edge: its light keeps off the screen's sides.
        int side = target == characterBlock ? dp(8) : 0;
        target.setBackground(new android.graphics.drawable.InsetDrawable(lit, side, 0, side, 0));
        // It fades out, then the row has its own background back.
        handler.postDelayed(() -> {
            ValueAnimator fade = ValueAnimator.ofInt(255, 0);
            fade.setDuration(Motion.SLOW);
            fade.addUpdateListener(a -> {
                lit.setAlpha((int) a.getAnimatedValue());
                target.invalidate();
            });
            fade.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    target.setBackground(before);
                }
            });
            fade.start();
        }, 1400);
    }

    // endregion

    // region Reset and apply

    private void resetAll() {
        for (Setting s : all) draft.put(s.key, defaultOf(s));
        markCharacters();
        showChosen(characterBlock, characterTiles, character().ordinal(), true);
        fillTune(true);
        refreshStage(true);
        updateStatus();
    }

    /** Lists the changes and applies them. Nothing waits for a restart. */
    @Override
    protected void applySheet() {
        if (closing || sheets > 0) return;
        List<Setting> list = changed();
        if (list.isEmpty()) return;
        hideKeyboard();
        LinearLayout sheet = BottomSheet.card(activity, p);
        // The mascot as it will be, live.
        MascotView mascot = new MascotView(activity);
        mascot.setBodySize(dp(34));
        Body body = mascot.body();
        if (body != null) {
            body.setLook(character(), i(MascotPatch.HUE), Mascot.Wear.of(i(MascotPatch.WEAR)), MascotPatch.secretToday());
            body.setBounce(i(MascotPatch.BOUNCE) / 100f);
            body.setChattiness(i(MascotPatch.CHATTINESS) / 100f);
        }
        LinearLayout.LayoutParams mascotLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        mascotLp.gravity = Gravity.CENTER_HORIZONTAL;
        mascotLp.topMargin = dp(10);
        sheet.addView(mascot, mascotLp);
        int n = list.size();
        TextView title = BottomSheet.title(activity, p, Tr.n(n, "Apply 1 change?", "Apply %s changes?"));
        title.setPaddingRelative(title.getPaddingStart(), dp(4), title.getPaddingEnd(), 0);
        sheet.addView(title);
        boolean moves = list.contains(MascotPatch.CHARACTER);
        sheet.addView(BottomSheet.note(activity, p, (moves
                ? Tr.f(movesIn(home()), Tr.t(character().title)) : Tr.t("They show right away."))
                + " " + Tr.t("No restart needed.")));
        LinearLayout changes = new LinearLayout(activity);
        changes.setOrientation(LinearLayout.VERTICAL);
        for (int k = 0; k < list.size(); k++) {
            if (k > 0) {
                View div = new View(activity);
                div.setBackgroundColor(p.div);
                changes.addView(div, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
            }
            changes.addView(changeRow(list.get(k)));
        }
        ScrollView changeScroll = new ScrollView(activity);
        changeScroll.setVerticalScrollBarEnabled(false);
        changeScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        changeScroll.addView(changes);
        // As tall as its rows (a long value may take two lines), up to 300 dp, then it scrolls
        // inside its rounded box.
        int most = dp(300);
        FrameLayout box = new FrameLayout(activity) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(most, MeasureSpec.AT_MOST));
            }
        };
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(p.bg);
        bg.setCornerRadius(dp(24));
        box.setBackground(bg);
        box.setClipToOutline(true);
        box.addView(changeScroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams changesLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        changesLp.setMargins(dp(16), dp(16), dp(16), 0);
        sheet.addView(box, changesLp);
        Runnable[] dismiss = new Runnable[1];
        boolean[] done = {false};
        sheet.addView(BottomSheet.buttons(activity,
                BottomSheet.plain(activity, p, "Not yet", () -> dismiss[0].run()),
                Fluid.button(activity, p, "Apply", true, () -> {
                    // Once: a second tap while the sheet slides away stores nothing more.
                    if (done[0]) return;
                    done[0] = true;
                    applyNow();
                    dismiss[0].run();
                    close();
                })));
        sheets++;
        dismiss[0] = BottomSheet.present(activity, sheet, 0.3f, p.dark, false, () -> sheets--);
    }

    /** The apply sheet's line for a new character, with room for its name. */
    private static String movesIn(Mascot.Home home) {
        switch (home) {
            case BUBBLE:
                return "%s moves into its bubble right away.";
            case EDGES:
                return "%s moves to the edges right away.";
            default:
                return "%s moves onto your bar right away.";
        }
    }

    private View changeRow(Setting s) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(18), dp(8), dp(18), dp(8));
        row.setMinimumHeight(dp(58));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(Fluid.text(activity, s.title, 15, p.text, Fluid.BOLD));
        TextView where = Fluid.text(activity, TABS[tabOf(s)], 13, p.sub, Typeface.DEFAULT);
        where.setPadding(0, dp(3), 0, 0);
        words.addView(where);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        String before = valueText(s, stored.get(s.key)), after = valueText(s, value(s));
        Mascot.Character storedCharacter = Mascot.Character.of((Integer) stored.get(MascotPatch.CHARACTER.key));
        if (s == MascotPatch.NAME) {
            // An empty name is the character's: say which.
            if (before.isEmpty()) before = storedCharacter.title;
            if (after.isEmpty()) after = character().title;
        } else if (s == MascotPatch.HUE) {
            // The colors as they look on each character, not the stored choice's number.
            before = colorName(storedCharacter, (Integer) stored.get(s.key));
            after = colorName(character(), i(MascotPatch.HUE));
        }
        // Long names (up to 16 letters) at a large font size: each value gives up its end before the
        // setting's name runs out of room.
        TextView was = Fluid.text(activity, before, 15, p.sub, Typeface.DEFAULT);
        was.setSingleLine(true);
        was.setEllipsize(TextUtils.TruncateAt.END);
        was.setMaxWidth(dp(96));
        row.addView(was);
        TextView arrow = Fluid.text(activity, "  →  ", 15, p.sub, Typeface.DEFAULT);
        arrow.setSingleLine(true);
        row.addView(arrow);
        TextView now = Fluid.text(activity, after, 15, p.accentInk, Fluid.BOLD);
        now.setSingleLine(true);
        now.setEllipsize(TextUtils.TruncateAt.END);
        now.setMaxWidth(dp(96));
        row.addView(now);
        return row;
    }

    /**
     * A plain name for the color choice {@code hue} as {@code character} wears it ("Own colors"
     * for its own): a shade turns each character's colors its own way, so a fixed name per
     * choice could say pink while showing blue.
     */
    static String colorName(Mascot.Character character, int hue) {
        if (hue <= 0 || hue >= Mascot.HUES.length) return "Own colors";
        return colorName(MascotArt.bodyColor(character, hue));
    }

    /** A plain name for {@code color}, by its hue, saturation and lightness. */
    static String colorName(int color) {
        float r = Color.red(color) / 255f, g = Color.green(color) / 255f, b = Color.blue(color) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float light = (max + min) / 2f, d = max - min;
        float sat = d == 0 ? 0 : d / (1f - Math.abs(2f * light - 1f));
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        float h = hsv[0];
        if (sat < 0.12f || d < 0.04f) return light > 0.9f ? "White" : light < 0.2f ? "Black" : "Gray";
        if (h < 12 || h >= 335) return light >= 0.7f ? "Pink" : sat < 0.5f ? "Rose" : "Red";
        if (h < 40) return light >= 0.8f ? "Peach" : light < 0.4f ? "Brown" : "Orange";
        if (h < 65) return light >= 0.88f ? "Cream" : light < 0.45f ? "Gold" : "Yellow";
        if (h < 95) return "Lime";
        if (h < 140) return light >= 0.88f ? "Mint" : "Green";
        if (h < 165) return "Mint";
        if (h < 200) return light >= 0.75f ? "Sky" : "Teal";
        if (h < 225) return sat >= 0.5f && light >= 0.68f ? "Sky" : "Blue";
        if (h < 245) return "Blue";
        if (h < 265) return light >= 0.8f ? "Lilac" : "Violet";
        if (h < 300) return "Purple";
        return light >= 0.75f ? "Pink" : "Magenta";
    }

    private static String valueText(Setting s, Object v) {
        if (s instanceof BooleanSetting) return Boolean.TRUE.equals(v) ? "On" : "Off";
        if (s instanceof ChoiceSetting) {
            String[] labels = ((ChoiceSetting) s).labels;
            int index = v instanceof Integer ? (Integer) v : 0;
            return labels[Math.max(0, Math.min(labels.length - 1, index))];
        }
        if (s instanceof IntSetting) return format((IntSetting) s, v instanceof Integer ? (Integer) v : 0);
        return v == null ? "" : v.toString();
    }

    private void applyNow() {
        List<Setting> list = changed();
        // A new character takes the name along: a stored name that was the old character's own
        // is cleared, so it goes by the new one's.
        if (list.contains(MascotPatch.CHARACTER) && !list.contains(MascotPatch.NAME)) list.add(MascotPatch.NAME);
        for (Setting s : list) {
            Object v = value(s);
            write(s, v);
            stored.put(s.key, v);
        }
        updateStatus();
    }

    // endregion

    // region Pieces

    /** One color: a round swatch, ringed in the accent while it's the draft's. */
    private final class Swatch extends View {
        final int index;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Swatch(int index) {
            super(activity);
            this.index = index;
            setClickable(true);
            setFocusable(true);
            noFocusBox(this);
            setOnClickListener(v -> {
                if (i(MascotPatch.HUE) == index) return;
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                put(MascotPatch.HUE, index);
            });
            Fluid.press(this, 0.88f, 0.88f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            boolean chosen = i(MascotPatch.HUE) == index;
            float cx = getWidth() / 2f, cy = getHeight() / 2f, r = 18 * density;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(MascotArt.bodyColor(character(), index));
            canvas.drawCircle(cx, cy, r, paint);
            paint.setStyle(Paint.Style.STROKE);
            if (chosen) {
                paint.setStrokeWidth(2 * density);
                paint.setColor(p.accent);
                canvas.drawCircle(cx, cy, r + 3.5f * density, paint);
            } else {
                paint.setStrokeWidth(1.5f * density);
                paint.setColor(p.off);
                canvas.drawCircle(cx, cy, r - 0.75f * density, paint);
            }
        }
    }

    /**
     * A still of the real mascot, drawn by {@link MascotArt} from a pose that doesn't move: for
     * the character and wardrobe tiles, so a row of them costs one draw each, not a live mascot
     * apiece. The chosen one is ringed in the accent.
     */
    static final class ArtTile extends View {
        private final Pose pose = new Pose();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Fluid.Palette p;
        private final int fill;
        private final float radius, body, u;
        private boolean chosen;

        ArtTile(Context context, Fluid.Palette p, int fill, float radiusDp, float bodyDp) {
            super(context);
            this.p = p;
            this.fill = fill;
            this.u = context.getResources().getDisplayMetrics().density;
            this.radius = radiusDp * u;
            this.body = bodyDp * u;
        }

        void setLook(Mascot.Character character, int hue, Mascot.Wear wear) {
            pose.character = character;
            pose.hue = hue;
            pose.wear = wear;
            invalidate();
        }

        void setChosen(boolean chosen) {
            if (this.chosen == chosen) return;
            this.chosen = chosen;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), inset = 5 * u;
            if (chosen) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.5f * u);
                paint.setColor(p.accent);
                rect.set(1.25f * u, 1.25f * u, w - 1.25f * u, h - 1.25f * u);
                canvas.drawRoundRect(rect, radius + 4 * u, radius + 4 * u, paint);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(fill);
            rect.set(inset, inset, w - inset, h - inset);
            canvas.drawRoundRect(rect, radius, radius, paint);
            int save = canvas.save();
            canvas.clipRect(rect);
            // Centered as the design's art is: its 100 unit box (the body is 72 of them across)
            // in the middle of the tile, the feet at 90 units down it.
            float box = body * 100f / MascotArt.UNITS;
            float feet = rect.centerY() - box / 2f + box * 0.9f;
            MascotArt.draw(canvas, pose, rect.centerX(), feet, body);
            canvas.restoreToCount(save);
        }
    }

    // endregion
}
