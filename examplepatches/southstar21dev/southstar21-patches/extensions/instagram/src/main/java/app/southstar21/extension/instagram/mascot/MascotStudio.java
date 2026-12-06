package app.southstar21.extension.instagram.mascot;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.BottomSheet;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.Fluid;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.LineIcons;
import app.southstar21.extension.instagram.settings.PatchIcons;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.instagram.settings.SpringSwitch;
import app.southstar21.extension.instagram.settings.StringSetting;
import app.southstar21.extension.instagram.settings.ValueSlider;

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
final class MascotStudio {
    private static final String[] TABS = {"Look", "Home", "Moves", "Quiet"};
    private static final String[] BACKDROPS = {"Feed", "Reels", "Dark"};
    /** Short names for the home cards, side by side. */
    private static final String[] HOME_NAMES = {"On the bar", "Bubble", "Edges"};
    private static final String[] NOTES = {
            "Colors and clothes only change how it looks. It acts the same.",
            "It never sits on a tab or a button, and taps always go to Instagram.",
            "Hold Pet on the preview to feel the bounce.",
            "Long-press it anywhere for Nap and Hide for an hour.",
    };
    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0.9f, 0.3f, 1f);
    private static final PathInterpolator LAND = new PathInterpolator(0.25f, 1f, 0.35f, 1f);
    /** The floating bar's height, dp: its 52 dp buttons and 7 dp of glass round them. */
    private static final int BAR_DP = 66;
    /** Body sizes in the tiles, dp: the design's art at 54 and 44 dp across, the body 72% of that. */
    private static final float CHARACTER_BODY_DP = 39, WEAR_BODY_DP = 32;

    /** Every setting the studio edits, in the order its changes are listed. */
    private static Setting[] settings() {
        return new Setting[]{MascotPatch.CHARACTER, MascotPatch.HUE, MascotPatch.WEAR, MascotPatch.SIZE,
                MascotPatch.NAME, MascotPatch.HOME, MascotPatch.IN_REELS, MascotPatch.BOUNCE,
                MascotPatch.FOLLOW_RANGE, MascotPatch.CHATTINESS, MascotPatch.FOLLOWS_FINGER,
                MascotPatch.RUNS_WHILE_SCROLLING, MascotPatch.NAP_AFTER, MascotPatch.REACTS_TO_LIKES,
                MascotPatch.REELS_YAWN, MascotPatch.REELS_MINUTES};
    }

    private final Activity activity;
    private final Fluid.Palette p;
    private final float density;
    private final Runnable onClose;
    /** What it grows out of and shrinks back into (the page's studio card), or null. */
    private final View from;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Setting[] all = settings();
    private final Map<String, Object> stored = new HashMap<>();
    private final Map<String, Object> draft = new HashMap<>();

    private Dialog dialog;
    private FrameLayout host, root;
    private ScrollView scroll;
    private LinearLayout list, characterRow, tuneCard;
    private HorizontalScrollView characterBlock, wearBlock;
    private View characterHeading;
    private FrameLayout.LayoutParams barLp, bandLp;
    private TextView subtitle, apply, note;
    private Stage stage;
    private int tab;
    private boolean closing;
    /** Sheets up (or about to come up) over the studio: one at a time. */
    private int sheets;
    /** The stages under the studio, paused while it covers them (see {@link Stage#coverAll}). */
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
        this.activity = activity;
        this.p = Fluid.Palette.of(activity);
        this.density = activity.getResources().getDisplayMetrics().density;
        this.onClose = onClose;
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

    private int dp(float v) {
        return Math.round(v * density);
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
            if (nameField != null) nameField.setHint(character().title);
        }
        if (s == MascotPatch.CHARACTER) markCharacters();
        if (s == MascotPatch.WEAR) markWear();
        if (s == MascotPatch.HOME) markHomes();
        if (s == MascotPatch.REELS_YAWN && minutesRow != null) showMinutes(true);
        refreshStage(s == MascotPatch.HOME);
        updateStatus();
    }

    private List<Setting> changed() {
        List<Setting> list = new ArrayList<>();
        for (Setting s : all) {
            if (!Objects.equals(stored.get(s.key), value(s))) list.add(s);
        }
        return list;
    }

    private int changes() {
        return changed().size();
    }

    // endregion

    // region Window

    private void show() {
        dialog = new Dialog(activity, p.dark ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar) {
            @Override
            public void onBackPressed() {
                requestClose();
            }
        };
        root = new FrameLayout(activity);
        root.setBackgroundColor(p.bg);
        // The page itself holds the focus, so the name field doesn't take it on open (which
        // scrolled the page down to it and could bring the keyboard up), nor again once it's done.
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);
        noFocusBox(root);

        scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // The top: one band of glass under the round buttons, which blurs for all of them.
        Fluid.Glass band = new Fluid.Glass(activity, p, Fluid.Glass.BAND);
        band.setSource(scroll);
        bandLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(100), Gravity.TOP);
        root.addView(band, bandLp);
        FrameLayout top = new FrameLayout(activity);
        top.addView(Fluid.roundButton(activity, p, Fluid.Icon.BACK, "Back", this::requestClose),
                new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));
        top.addView(Fluid.roundButton(activity, p, Fluid.Icon.RESET, "Reset to defaults", this::resetAll),
                new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.END | Gravity.CENTER_VERTICAL));
        top.setPadding(dp(14), 0, dp(14), 0);
        root.addView(top, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56), Gravity.TOP));

        // The bottom: Say hi and Apply on a floating glass bar.
        Fluid.Glass bar = new Fluid.Glass(activity, p, Fluid.Glass.BAR);
        bar.setSource(scroll);
        bar.setPadding(dp(7), dp(7), dp(7), dp(7));
        LinearLayout buttons = new LinearLayout(activity);
        TextView hi = Fluid.button(activity, p, "Say hi", false, () -> stage.sayHi(draftName()));
        buttons.addView(hi, new LinearLayout.LayoutParams(0, dp(52), 1f));
        apply = Fluid.button(activity, p, "Apply", true, () -> {
            if (changes() > 0) applySheet();
        });
        LinearLayout.LayoutParams applyLp = new LinearLayout.LayoutParams(0, dp(52), 1f);
        applyLp.leftMargin = dp(10);
        buttons.addView(apply, applyLp);
        bar.addView(buttons, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        barLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(BAR_DP), Gravity.BOTTOM);
        barLp.leftMargin = dp(16);
        barLp.rightMargin = dp(16);
        root.addView(bar, barLp);

        FrameLayout.LayoutParams topLp = (FrameLayout.LayoutParams) top.getLayoutParams();
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            // The bars, a cutout (the sides too, in landscape) and the keyboard, which the bar
            // rides up above while the name is typed.
            int t, b, l, r, keyboard = 0;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                android.graphics.Insets cut = insets.getInsets(WindowInsets.Type.displayCutout());
                t = Math.max(bars.top, cut.top);
                b = Math.max(bars.bottom, cut.bottom);
                l = Math.max(bars.left, cut.left);
                r = Math.max(bars.right, cut.right);
                keyboard = insets.getInsets(WindowInsets.Type.ime()).bottom;
            } else {
                t = insets.getSystemWindowInsetTop();
                b = insets.getSystemWindowInsetBottom();
                l = insets.getSystemWindowInsetLeft();
                r = insets.getSystemWindowInsetRight();
                DisplayCutout cut = Build.VERSION.SDK_INT >= 28 ? insets.getDisplayCutout() : null;
                if (cut != null) {
                    t = Math.max(t, cut.getSafeInsetTop());
                    l = Math.max(l, cut.getSafeInsetLeft());
                    r = Math.max(r, cut.getSafeInsetRight());
                }
            }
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
        dialog.setContentView(host);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setWindowAnimations(0);
            // Typing its name, the page makes room for the keyboard and keeps the field in view.
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | (p.dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
        }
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
                    if (!closing && covered == null) covered = Stage.coverAll(root);
                });
                return true;
            }
        });
    }

    private void uncoverStages() {
        if (covered == null) return;
        Stage.uncover(covered);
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
        if (Build.VERSION.SDK_INT >= 26) v.setDefaultFocusHighlightEnabled(false);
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
                root.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(420).setInterpolator(LAND)
                        .withEndAction(end).start();
            } else {
                root.animate().alpha(0f).scaleX(0.96f).scaleY(0.96f).setDuration(220).setInterpolator(EASE)
                        .withEndAction(end).start();
            }
            return;
        }
        float corner = 24 * density;
        ValueAnimator animator = ValueAnimator.ofFloat(open ? 0f : 1f, open ? 1f : 0f);
        animator.setDuration(open ? 480 : 360);
        animator.setInterpolator(open ? LAND : EASE);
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

    private void close() {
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
    private void requestClose() {
        if (closing || sheets > 0) return;
        int count = changes();
        if (count == 0) {
            close();
            return;
        }
        hideKeyboard();
        LinearLayout sheet = BottomSheet.card(activity, p);
        sheet.addView(BottomSheet.title(activity, p, "Apply your changes?"));
        sheet.addView(BottomSheet.note(activity, p, count == 1 ? "You changed 1 thing that isn't applied yet."
                : "You changed " + count + " things that aren't applied yet."));
        Runnable[] dismiss = new Runnable[1];
        boolean[] chosen = {false};
        TextView discard = BottomSheet.plain(activity, p, "Discard", () -> {
            if (chosen[0]) return;
            chosen[0] = true;
            dismiss[0].run();
            close();
        });
        // Red: it throws the changes away.
        discard.setTextColor(p.danger);
        sheet.addView(BottomSheet.buttons(activity, discard, Fluid.button(activity, p, "Apply", true, () -> {
            if (chosen[0]) return;
            chosen[0] = true;
            // Held until the list of changes is up, so nothing else opens in between.
            sheets++;
            dismiss[0].run();
            root.postDelayed(() -> {
                sheets--;
                applySheet();
            }, 320);
        })));
        sheets++;
        dismiss[0] = BottomSheet.present(activity, sheet, 0.3f, p.dark, false, () -> sheets--);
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
        stage = new Stage(activity, p);
        stage.setBackdrop(p.dark ? Stage.DARK : Stage.FEED);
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
        petLp.leftMargin = dp(10);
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
            fillTune(true);
        });
        segBox.addView(tabs, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
        list.addView(segBox);
        tuneCard = new LinearLayout(activity);
        tuneCard.setOrientation(LinearLayout.VERTICAL);
        tuneCard.setBackground(Fluid.card(activity, p, 24));
        tuneCard.setPadding(0, dp(6), 0, dp(6));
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
        subtitle.setText(count == 0 ? draftName() + ", " + MascotSheets.where(home()) + " now"
                : draftName() + ", " + count + (count == 1 ? " change" : " changes") + " not applied yet");
        // As designed: "Applied" once there's nothing left to apply.
        apply.setText(count == 0 ? "Applied" : "Apply");
        apply.setContentDescription(count == 0 ? "Applied, nothing to apply"
                : "Apply " + count + (count == 1 ? " change" : " changes"));
        apply.setTextColor(count == 0 ? p.sub : Color.WHITE);
        apply.setBackground(Fluid.pill(count == 0 ? p.idle : p.accent));
        stage.setChip(count == 0 ? null : "Preview");
    }

    /** Pets the mascot on the stage for as long as it's held. */
    @SuppressLint("ClickableViewAccessibility")
    private View petButton() {
        LinearLayout b = new LinearLayout(activity);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPadding(dp(14), 0, dp(16), 0);
        b.setBackground(Fluid.card(activity, p, 21));
        ImageView hand = new ImageView(activity);
        hand.setImageDrawable(PatchIcons.line("hand", p.icon, density, 18, 2f));
        b.addView(hand, new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView label = Fluid.text(activity, "Pet", 13, p.text, Fluid.BOLD);
        label.setPadding(dp(6), 0, 0, 0);
        b.addView(label);
        b.setContentDescription("Hold to pet it");
        b.setClickable(true);
        b.setFocusable(true);
        noFocusBox(b);
        // For TalkBack, whose double tap is a click: one pet.
        b.setOnClickListener(v -> stage.pet());
        b.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.92f).scaleY(0.88f).setDuration(120).setInterpolator(EASE).start();
                startPetting();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(EASE).start();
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
            ((View) characterTiles.get(k).getParent()).setContentDescription(c.title + ". " + c.blurb
                    + (on ? " Chosen." : ""));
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
                break;
            default:
                tuneCard.addView(slider(MascotPatch.NAP_AFTER));
                tuneCard.addView(toggle(MascotPatch.REACTS_TO_LIKES));
                tuneCard.addView(toggle(MascotPatch.REELS_YAWN));
                minutesRow = slider(MascotPatch.REELS_MINUTES);
                tuneCard.addView(minutesRow);
                showMinutes(false);
                break;
        }
        note.setText(NOTES[tab]);
        if (!animate) return;
        // The new settings rise in one after another, as in the glass garage.
        for (int k = 0; k < tuneCard.getChildCount(); k++) {
            View child = tuneCard.getChildAt(k);
            if (child.getVisibility() != View.VISIBLE) continue;
            // An off row rises in faint, as it stays.
            float alpha = child instanceof Row && ((Row) child).off ? OFF_ALPHA : 1f;
            child.setAlpha(0f);
            child.setTranslationY(dp(12));
            child.animate().alpha(alpha).translationY(0f).setStartDelay(k * 35L).setDuration(320).setInterpolator(EASE).start();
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
            tile.addView(name);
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
        nameField = MascotSheets.nameField(activity, p, p.dark ? 0xFF26262C : p.bg, (String) draft.get(MascotPatch.NAME.key),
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
            ((View) wearTiles.get(k).getParent()).setContentDescription(Mascot.Wear.of(k).title
                    + (on ? ", chosen" : ""));
        }
    }

    private void refreshSwatches() {
        int now = i(MascotPatch.HUE);
        for (Swatch s : swatches) {
            s.setContentDescription(colorName(character(), s.index) + (s.index == now ? ", chosen" : ""));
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
            name.setPadding(dp(8), 0, 0, 0);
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
            setText(text);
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
            views[0].setContentDescription(h.title + ". " + h.sub + (on ? ". Chosen." : ""));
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
                LineIcons.drawable(activity, LineIcons.forSetting(s), p.text, 19), new ValueSlider.Listener() {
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
        slider.setContentDescription(s.title);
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
        row.setContentDescription(off ? MascotPatch.REELS_MINUTES.title + ", off while it doesn't yawn" : null);
        for (int k = 0; k < row.getChildCount(); k++) {
            row.getChildAt(k).setImportantForAccessibility(off ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                    : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        }
        float alpha = off ? OFF_ALPHA : 1f;
        row.animate().cancel();
        if (animate) row.animate().alpha(alpha).setDuration(220).setInterpolator(EASE).start();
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
            fade.setDuration(360);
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
    private void applySheet() {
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
        TextView title = BottomSheet.title(activity, p, n == 1 ? "Apply 1 change?" : "Apply " + n + " changes?");
        title.setPadding(title.getPaddingLeft(), dp(4), title.getPaddingRight(), 0);
        sheet.addView(title);
        sheet.addView(BottomSheet.note(activity, p, list.contains(MascotPatch.CHARACTER)
                ? character().title + " " + movesIn(home()) + " right away. No restart needed."
                : "They show right away. No restart needed."));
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

    /** "moves onto your bar", for the apply sheet's line. */
    private static String movesIn(Mascot.Home home) {
        switch (home) {
            case BUBBLE:
                return "moves into its bubble";
            case EDGES:
                return "moves to the edges";
            default:
                return "moves onto your bar";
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
        TextView was = Fluid.text(activity, before + "  →  ", 15, p.sub, Typeface.DEFAULT);
        was.setSingleLine(true);
        row.addView(was);
        TextView now = Fluid.text(activity, after, 15, p.accentInk, Fluid.BOLD);
        now.setSingleLine(true);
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
        if (sat < 0.12f || d < 0.04f) return light > 0.9f ? "White" : light < 0.2f ? "Black" : "Grey";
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

    // region Stage

    /**
     * A small stage with the real mascot on it: a sketch of the feed, a reel or the dark feed
     * behind, and a little tab bar it sits on (or its bubble, or the edge). Used by the studio
     * and the page's card; only the mascot moves, so the stage itself draws once.
     */
    static final class Stage extends FrameLayout {
        static final int FEED = 0, REELS = 1, DARK = 2;
        private static final String[] TAB_ICONS = {"home", "search", "create", "reels", "person"};
        private static final String[] REEL_ICONS = {"heart", "comment", "send"};
        /** The feed sketch's photo (a gradient) and the next post's avatar. */
        private static final int PHOTO_FROM = 0xFFFFC58A, PHOTO_TO = 0xFFFF7EB3, AVATAR = 0xFF5E5CE6;
        private static final PathInterpolator HOP = new PathInterpolator(0.3f, 1.3f, 0.5f, 1f);
        /** The feed sketch's photo is this far in from the stage's sides (dp). */
        static final int PHOTO_SIDE_DP = 14;
        /**
         * A pill over the stage ("Live", "Preview") sits on the photo, this far in from its top
         * and its side (dp), and this tall: it fits the page card's shorter photo too.
         */
        static final int CHIP_INSET_DP = 8, CHIP_DP = 24;
        /** As the mascot on screen: at rest its bubble tucks into the edge, this share of it showing. */
        private static final float BUBBLE_PEEK = 0.4f;
        /** As the mascot on screen in Reels: this size and this opaque (see MascotOverlay#updatePresence). */
        private static final float REELS_SCALE = 0.8f, REELS_ALPHA = 0.7f;
        /** In Reels the bubble stays above this share of the height, clear of the reel's caption. */
        private static final float REELS_BUBBLE_BOTTOM = 0.74f;
        /** In Reels at most this much of the mascot on the bar (dp) shows above it: under the seek line. */
        private static final float REELS_ABOVE_BAR_DP = 18f;
        /** The bar's tabs: the Reels one is selected on the Reels backdrop, Home on the others. */
        private static final int HOME_TAB = 0, REELS_TAB = 3;

        /** The stages on screen, to pause the ones a studio covers (see {@link #coverAll}). */
        private static final List<Stage> ON_WINDOW = new ArrayList<>();

        final MascotView mascot;
        private final float u;
        /** Plain fills: always set through {@link #solid}, so nothing of an earlier draw stays on it. */
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        /** The gradients (the photo, the reel): always set through {@link #shaded}, fully opaque. */
        private final Paint shade = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        /** The thin light line round its inside edge, as designed. */
        private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int edgeColor;
        /** The gradients, made again only when the stage's size (or the photo's tint) changes. */
        private Shader photoShader, reelShader;
        private float photoW = -1, photoBottom = -1, reelH = -1;
        private boolean photoDark;
        private float corner;
        private final RectF rect = new RectF();
        /** How many studios cover it now: while any do, its mascot is hidden and stops drawing. */
        private int covers;
        private final TextView chip, speech;
        private final Drawable[] tabIcons = new Drawable[TAB_ICONS.length];
        private final Drawable[] reelIcons = new Drawable[REEL_ICONS.length];
        private int iconColor;
        private int backdrop;
        private Mascot.Home home = Mascot.Home.BAR;
        private Mascot.Character character = Mascot.Character.MOCHI;
        private float bodyPx;
        private boolean inReels = true, followsFinger = true;
        private int laidW, laidH, laidMw, laidMh;
        private final Runnable hush;

        Stage(Context context, Fluid.Palette p) {
            super(context);
            this.u = context.getResources().getDisplayMetrics().density;
            setWillNotDraw(false);
            corner = 28 * u;
            setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), corner);
                }
            });
            setClipToOutline(true);
            setContentDescription("Preview of your mascot");
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(Math.max(1f, 0.8f * u));
            edge.setStyle(Paint.Style.STROKE);
            edge.setStrokeWidth(Math.max(1f, u));
            edgeColor = p.dark ? 0x1FFFFFFF : Color.WHITE;

            mascot = new MascotView(context);
            addView(mascot, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            chip = Fluid.text(context, "", 12, Color.WHITE, Fluid.BOLD);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(Math.round(10 * u), 0, Math.round(10 * u), 0);
            chip.setBackground(Fluid.pill(0xB8000000));
            chip.setVisibility(GONE);
            LayoutParams chipLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Math.round(CHIP_DP * u),
                    Gravity.TOP | Gravity.START);
            // On the photo, as far in from its side as from the top.
            chipLp.leftMargin = Math.round((PHOTO_SIDE_DP + CHIP_INSET_DP) * u);
            chipLp.topMargin = Math.round(CHIP_INSET_DP * u);
            addView(chip, chipLp);

            speech = Fluid.text(context, "", 13, 0xFF141414, Fluid.BOLD);
            speech.setPadding(Math.round(12 * u), Math.round(7 * u), Math.round(12 * u), Math.round(7 * u));
            speech.setBackground(Fluid.pill(p.dark ? 0xFFF4F4F8 : Color.WHITE));
            speech.setElevation(4 * u);
            speech.setVisibility(INVISIBLE);
            addView(speech, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            hush = () -> speech.animate().alpha(0f).scaleX(0.9f).scaleY(0.9f).setDuration(200)
                    .withEndAction(() -> speech.setVisibility(INVISIBLE)).start();
        }

        int backdrop() {
            return backdrop;
        }

        void setBackdrop(int backdrop) {
            if (this.backdrop == backdrop) return;
            this.backdrop = backdrop;
            invalidate();
            if (home != Mascot.Home.BUBBLE) {
                place(true);
                return;
            }
            // As on screen, the bubble pops over to its side (the left in Reels) rather than
            // flying across, with the mascot in it.
            place(false);
            Body body = mascot.body();
            if (body != null) body.squash(0.3f);
            mascot.wakeFrames();
        }

        /** The selected tab, where the mascot living on the bar stands: Reels on the Reels backdrop. */
        private int selectedTab() {
            return backdrop == REELS ? REELS_TAB : HOME_TAB;
        }

        /** Its size here: smaller in Reels, as on screen. */
        private float reelsScale() {
            return backdrop == REELS ? REELS_SCALE : 1f;
        }

        /** A small dark pill at the top left ("Live", "Preview"), or null for none. */
        void setChip(String text) {
            chip.setText(text == null ? "" : text);
            chip.setVisibility(text == null ? GONE : VISIBLE);
        }

        /** Shows the stored settings, as the mascot on screen has them. */
        void showStored() {
            setLook(MascotPatch.character(), MascotPatch.HUE.get(), MascotPatch.wear(), MascotPatch.SIZE.get(),
                    MascotPatch.BOUNCE.get() / 100f, MascotPatch.CHATTINESS.get() / 100f, MascotPatch.IN_REELS.get(),
                    MascotPatch.FOLLOWS_FINGER.get(),
                    MascotPatch.home(), true);
        }

        void setLook(Mascot.Character character, int hue, Mascot.Wear wear, int sizeDp, float bounce,
                     float chattiness, boolean inReels, boolean followsFinger, Mascot.Home home, boolean animate) {
            this.character = character;
            boolean redraw = inReels != this.inReels;
            this.inReels = inReels;
            this.followsFinger = followsFinger;
            Body body = mascot.body();
            if (body != null) {
                body.setLook(character, hue, wear, MascotPatch.secretToday());
                body.setBounce(bounce);
                body.setChattiness(chattiness);
            }
            float px = sizeDp * u;
            if (px != bodyPx) {
                bodyPx = px;
                mascot.setBodySize(px);
                mascot.requestLayout();
            }
            boolean moved = home != this.home;
            this.home = home;
            if (moved || redraw) invalidate();
            mascot.wakeFrames();
            place(animate && moved);
        }

        void pet() {
            Body body = mascot.body();
            if (body != null) body.pet();
            mascot.wakeFrames();
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }

        /** A happy hop, and its name in a bubble over it. */
        void sayHi(String name) {
            Body body = mascot.body();
            if (body != null) {
                body.express(Mascot.Expression.HAPPY, 1500);
                body.hop(0.3f);
            }
            mascot.wakeFrames();
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            speech.setText("Hi, I'm " + name + "!");
            speech.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            float sw = speech.getMeasuredWidth(), sh = speech.getMeasuredHeight();
            float feetX = mascot.getX() + mascot.getPivotX(), feetY = mascot.getY() + mascot.getPivotY();
            float tall = MascotArt.bodyHeight(character, bodyPx) * mascot.getScaleY();
            float x, y;
            if (home == Mascot.Home.EDGES) {
                x = feetX - tall - sw - 8 * u;
                y = feetY - sh / 2f;
            } else {
                x = feetX - sw / 2f;
                y = feetY - tall - sh - 10 * u;
            }
            speech.setX(Math.max(10 * u, Math.min(getWidth() - sw - 10 * u, x)));
            speech.setY(Math.max(10 * u, Math.min(getHeight() - sh - 10 * u, y)));
            speech.setPivotX(Math.max(0f, Math.min(sw, feetX - speech.getX())));
            speech.setPivotY(sh);
            removeCallbacks(hush);
            speech.animate().cancel();
            speech.setVisibility(VISIBLE);
            speech.setAlpha(0f);
            speech.setScaleX(0.8f);
            speech.setScaleY(0.8f);
            speech.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(320).setInterpolator(HOP).start();
            postDelayed(hush, 1800);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (!ON_WINDOW.contains(this)) ON_WINDOW.add(this);
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(hush);
            ON_WINDOW.remove(this);
            super.onDetachedFromWindow();
        }

        /**
         * A studio ({@code over}, in a window of its own) now covers the whole screen: the stages
         * in the other windows under it (the page's card) pause until {@link #uncover}. Returns
         * what to pass to it.
         */
        static Object coverAll(View over) {
            View top = over.getRootView();
            List<Stage> under = new ArrayList<>();
            for (Stage stage : ON_WINDOW) {
                if (stage.getRootView() == top) continue;
                if (stage.covers++ == 0) stage.mascot.setVisibility(INVISIBLE);
                under.add(stage);
            }
            return under;
        }

        /** What {@link #coverAll} covered shows again (or is about to): its mascots go on. */
        static void uncover(Object covered) {
            if (!(covered instanceof List)) return;
            for (Object o : (List<?>) covered) {
                if (!(o instanceof Stage)) continue;
                Stage stage = (Stage) o;
                if (stage.covers > 0 && --stage.covers == 0) stage.mascot.setVisibility(VISIBLE);
            }
        }

        // Where things are, in px: the bar as on the design, 18 dp in from the sides and 15 up.

        private float barTop() {
            return getHeight() - 14.6f * u - 52.5f * u;
        }

        private float tabCenter(int index) {
            float left = 26 * u, right = getWidth() - 26 * u;
            return left + (right - left) / TAB_ICONS.length * (index + 0.5f);
        }

        private float bubbleRadius() {
            return Math.max(28 * u, bodyPx * 0.95f);
        }

        /**
         * At rest, as on screen: tucked into the right edge, only a slice of it showing. In Reels
         * it's on the left edge instead, away from the reel's buttons, and smaller.
         */
        private float bubbleX() {
            float r = bubbleRadius() * reelsScale(), peek = 2 * r * BUBBLE_PEEK;
            return backdrop == REELS ? peek - r : getWidth() - peek + r;
        }

        /**
         * Above the bar and clear of it, also on the page card's shorter stage. In Reels also
         * above {@link #REELS_BUBBLE_BOTTOM} of the height, as on screen.
         */
        private float bubbleY() {
            float r = bubbleRadius();
            float y = Math.min(getHeight() * 0.44f, barTop() - r - 10 * u);
            return backdrop == REELS ? Math.min(y, getHeight() * REELS_BUBBLE_BOTTOM - r) : y;
        }

        /**
         * How far the mascot on the bar sits down into the bar's top edge in Reels, as on screen:
         * at most {@link #REELS_ABOVE_BAR_DP} of it above the bar, never deeper than a third of the
         * bar or about half of itself.
         */
        private float reelsSink() {
            float tall = MascotArt.bodyHeight(character, bodyPx) * REELS_SCALE;
            float sink = tall - REELS_ABOVE_BAR_DP * u;
            return Math.max(0f, Math.min(sink, Math.min(tall * 0.45f, 52.5f * u * 0.3f)));
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            super.onLayout(changed, left, top, right, bottom);
            if (getWidth() == laidW && getHeight() == laidH && mascot.getWidth() == laidMw
                    && mascot.getHeight() == laidMh) return;
            laidW = getWidth();
            laidH = getHeight();
            laidMw = mascot.getWidth();
            laidMh = mascot.getHeight();
            place(false);
        }

        /** Puts its feet where its home is: on the bar's first tab, in its bubble, on the edge. */
        private void place(boolean animate) {
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float fx = mascot.feetX(), fy = mascot.feetY();
            if (fx <= 0 && fy <= 0) {
                fx = mascot.getWidth() / 2f;
                fy = mascot.getHeight();
            }
            boolean reels = backdrop == REELS;
            // In Reels it's smaller and dimmer, or not there at all, as the mascot on screen has
            // it there (see MascotOverlay#updatePresence). It's scaled round its feet.
            float scale = reelsScale();
            float alpha = reels ? (inReels ? REELS_ALPHA : 0f) : 1f;
            float tx, ty, rotation = 0f;
            switch (home) {
                case BUBBLE:
                    // In its bubble (on the left edge in Reels), the bubble scaled with it.
                    tx = bubbleX();
                    ty = bubbleY() + MascotArt.bodyHeight(character, bodyPx) * 0.45f * scale;
                    break;
                case EDGES: {
                    // Standing on the right edge, turned a quarter so its head is towards the
                    // page (the feet against the edge): all of it inside the stage. Its width
                    // (now up and down) stays between the top and the bar. In Reels it stays on
                    // its edge too, only smaller and dimmer.
                    tx = w - 3 * u;
                    float half = bodyPx * 0.6f;
                    ty = Math.max(half + 10 * u, Math.min(barTop() - half - 10 * u, h * 0.36f));
                    rotation = -90f;
                    break;
                }
                default:
                    // On the selected tab; in Reels sitting down into the bar's top edge, under
                    // the reel's seek line.
                    tx = tabCenter(selectedTab());
                    ty = barTop() + (reels ? Math.max(6 * u, 1.5f * u + reelsSink()) : 6 * u);
                    break;
            }
            mascot.setPivotX(fx);
            mascot.setPivotY(fy);
            mascot.animate().cancel();
            if (animate && mascot.isLaidOut()) {
                mascot.animate().x(tx - fx).y(ty - fy).rotation(rotation).scaleX(scale).scaleY(scale).alpha(alpha)
                        .setDuration(460).setInterpolator(HOP).start();
            } else {
                mascot.setX(tx - fx);
                mascot.setY(ty - fy);
                mascot.setRotation(rotation);
                mascot.setScaleX(scale);
                mascot.setScaleY(scale);
                mascot.setAlpha(alpha);
            }
        }

        // Its eyes follow a finger on the stage, when that's on.
        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent e) {
            Body body = mascot.body();
            if (!followsFinger || body == null) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE: {
                    float cx = mascot.getX() + mascot.getPivotX();
                    float cy = mascot.getY() + mascot.getPivotY() - bodyPx * 0.5f;
                    body.lookAt(clamp((e.getX() - cx) / (getWidth() * 0.5f)), clamp((e.getY() - cy) / (getHeight() * 0.5f)));
                    mascot.wakeFrames();
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    body.lookAt(Float.NaN, Float.NaN);
                    mascot.wakeFrames();
                    return true;
                default:
                    return true;
            }
        }

        private static float clamp(float v) {
            return Math.max(-1f, Math.min(1f, v));
        }

        // The backdrop: plain shapes, drawn again only when the backdrop or the home changes.

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            boolean dark = backdrop != FEED;
            if (backdrop == REELS) drawReel(canvas, w, h);
            else drawFeed(canvas, w, dark);
            drawBar(canvas, w, h, dark);
            if (home == Mascot.Home.BUBBLE) drawBubble(canvas, dark);
            // A thin light line round the inside edge, as the page's cards have, following the
            // corners it's cut to.
            edge.setColor(edgeColor);
            float in = edge.getStrokeWidth() / 2f;
            rect.set(in, in, w - in, h - in);
            canvas.drawRoundRect(rect, Math.max(0f, corner - in), Math.max(0f, corner - in), edge);
        }

        /**
         * {@link #paint} as a plain fill of {@code color}. Every fill sets it up through here: the
         * paint is shared, and an alpha, shader or shadow left on it by the last draw (the bar's
         * translucent fills) must never carry over to the next one.
         */
        private Paint solid(int color) {
            paint.setShader(null);
            paint.setColorFilter(null);
            paint.clearShadowLayer();
            paint.setColor(color);
            return paint;
        }

        /**
         * {@link #shade} with {@code shader}, fully opaque. A paint's alpha scales its shader, so
         * it's set back to opaque on every draw.
         */
        private Paint shaded(Shader shader) {
            shade.setColorFilter(null);
            shade.setColor(Color.BLACK);
            shade.setShader(shader);
            return shade;
        }

        /** Its corners' radius in dp (28 unless set), for the outline it's cut to and its edge line. */
        void setCorner(float radiusDp) {
            corner = radiusDp * u;
            invalidateOutline();
            invalidate();
        }

        /**
         * The feed, scrolled a little: the end of a photo at the top (under the chip), the next
         * post's name over the bar, and nothing under the bar. Laid out from the bar up, so it's
         * the same in the studio's stage and the page's shorter one, and nothing (a photo's edge,
         * an avatar) pokes out under or behind the bar.
         */
        private void drawFeed(Canvas canvas, float w, boolean dark) {
            canvas.drawColor(dark ? Color.BLACK : Color.WHITE);
            float bar = barTop();
            float bottom = bar - 66 * u;
            if (bottom > 20 * u) {
                rect.set(PHOTO_SIDE_DP * u, -40 * u, w - PHOTO_SIDE_DP * u, bottom);
                if (photoShader == null || photoW != w || photoBottom != bottom || photoDark != dark) {
                    int a = PHOTO_FROM, b = PHOTO_TO;
                    if (dark) {
                        a = dim(a);
                        b = dim(b);
                    }
                    photoShader = new LinearGradient(rect.left, rect.top, rect.right, rect.bottom, a, b,
                            Shader.TileMode.CLAMP);
                    photoW = w;
                    photoBottom = bottom;
                    photoDark = dark;
                }
                canvas.drawRoundRect(rect, 14 * u, 14 * u, shaded(photoShader));
            }
            float avatarY = bar - 42 * u;
            canvas.drawCircle(26 * u, avatarY, 12 * u, solid(AVATAR));
            rect.set(46 * u, avatarY - 4 * u, Math.min(136 * u, w - 46 * u), avatarY + 4 * u);
            canvas.drawRoundRect(rect, 4 * u, 4 * u, solid(dark ? 0xFF2C2C2E : 0xFFE5E5EA));
        }

        private static int dim(int color) {
            return Color.rgb(Math.round(Color.red(color) * 0.55f), Math.round(Color.green(color) * 0.55f),
                    Math.round(Color.blue(color) * 0.55f));
        }

        private void drawReel(Canvas canvas, float w, float h) {
            if (reelShader == null || reelH != h) {
                reelShader = new LinearGradient(0, 0, 0, h, new int[]{0xFF2E2A5C, 0xFF7A3E6E, 0xFFDB7D5E},
                        null, Shader.TileMode.CLAMP);
                reelH = h;
            }
            canvas.drawRect(0, 0, w, h, shaded(reelShader));
            float base = barTop() - 22 * u;
            canvas.drawCircle(26 * u, base - 22 * u, 10 * u, solid(0xCCFFFFFF));
            rect.set(42 * u, base - 26 * u, 122 * u, base - 18 * u);
            canvas.drawRoundRect(rect, 4 * u, 4 * u, solid(0xE6FFFFFF));
            rect.set(16 * u, base - 4 * u, Math.min(w - 70 * u, 190 * u), base + 3 * u);
            canvas.drawRoundRect(rect, 4 * u, 4 * u, solid(0x99FFFFFF));
            ensureIcons(Color.WHITE);
            int size = Math.round(24 * u);
            for (int k = 0; k < reelIcons.length; k++) {
                int cx = Math.round(w - 30 * u), cy = Math.round(base - 96 * u + k * 42 * u);
                reelIcons[k].setBounds(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2);
                reelIcons[k].draw(canvas);
            }
        }

        private void drawBar(Canvas canvas, float w, float h, boolean dark) {
            float top = barTop(), bottom = h - 14.6f * u, r = (bottom - top) / 2f;
            rect.set(18 * u, top, w - 18 * u, bottom);
            // As designed: light glass, or dark glass on a dark backdrop.
            Paint glass = solid(dark ? 0x8C1C1C1E : 0xB8FFFFFF);
            glass.setShadowLayer(9 * u, 0, 3 * u, dark ? 0x40000000 : 0x24000000);
            canvas.drawRoundRect(rect, r, r, glass);
            glass.clearShadowLayer();
            rim.setColor(dark ? 0x33FFFFFF : 0xB3FFFFFF);
            canvas.drawRoundRect(rect, r, r, rim);
            // The selected tab: a soft capsule round it (Home, or Reels on the Reels backdrop).
            float cell = (w - 52 * u) / TAB_ICONS.length, cx = tabCenter(selectedTab());
            rect.set(Math.max(21 * u, cx - cell / 2f - 4 * u), top + 3.3f * u,
                    Math.min(w - 21 * u, cx + cell / 2f + 4 * u), bottom - 3.3f * u);
            canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, solid(dark ? 0x24FFFFFF : 0x12000000));
            ensureIcons(dark ? 0xFFF5F5F5 : 0xFF141414);
            int size = Math.round(22 * u), cy = Math.round((top + bottom) / 2f);
            for (int k = 0; k < tabIcons.length; k++) {
                int x = Math.round(tabCenter(k));
                tabIcons[k].setBounds(x - size / 2, cy - size / 2, x + size / 2, cy + size / 2);
                tabIcons[k].draw(canvas);
            }
        }

        /**
         * The bubble, as on screen: in Reels smaller and dimmer with the mascot in it (or not
         * there at all with the mascot hidden in Reels).
         */
        private void drawBubble(Canvas canvas, boolean dark) {
            boolean reels = backdrop == REELS;
            if (reels && !inReels) return;
            float s = reelsScale(), a = reels ? REELS_ALPHA : 1f;
            float r = bubbleRadius() * s, x = bubbleX(), y = bubbleY();
            Paint fill = solid(fade(dark ? 0x33FFFFFF : 0x9EFFFFFF, a));
            fill.setShadowLayer(10 * u * s, 0, 4 * u * s, fade(0x2E000000, a));
            canvas.drawCircle(x, y, r, fill);
            fill.clearShadowLayer();
            rim.setShader(null);
            rim.setColorFilter(null);
            rim.setColor(fade(dark ? 0x40FFFFFF : Color.WHITE, a));
            canvas.drawCircle(x, y, r, rim);
        }

        /** {@code color} with its alpha scaled by {@code a}. */
        private static int fade(int color, float a) {
            return (Math.round(Color.alpha(color) * a) << 24) | (color & 0x00FFFFFF);
        }

        /** The line icons in {@code color}, made again only when the color changes. */
        private void ensureIcons(int color) {
            if (reelIcons[0] == null) {
                for (int k = 0; k < REEL_ICONS.length; k++) {
                    reelIcons[k] = PatchIcons.line(REEL_ICONS[k], Color.WHITE, u, 24, 1.9f);
                }
            }
            if (tabIcons[0] != null && iconColor == color) return;
            iconColor = color;
            for (int k = 0; k < TAB_ICONS.length; k++) {
                tabIcons[k] = PatchIcons.line(TAB_ICONS[k], color, u, 22, 1.9f);
            }
        }
    }

    // endregion
}
