package app.voidhack.extension.applemusic.immersive;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.PlayerUiBridge;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.*;
import android.view.accessibility.AccessibilityManager;
import android.widget.ImageView;
import android.widget.TextView;

import app.voidhack.extension.applemusic.gestures.NowPlayingGestures;


import java.util.ArrayList;

public final class ImmersivePlayerController implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener,
        ViewTreeObserver.OnWindowFocusChangeListener, SharedPreferences.OnSharedPreferenceChangeListener {
    private static ImmersivePlayerController current;
    private static Reattach pendingAttach;
    private final Object fragment;
    private final Activity activity;
    private final ViewGroup song, root;
    private final View sheet, card, motion, video, fullscreen, artwork, preview, divider, title, subtitle, controls, emoji;
    private final ImageView image;
    private final ImmersiveArtworkView backdrop;
    private final View tapShield;
    private final ArrayList<Chrome> chrome = new ArrayList<>();
    private final Rect hit = new Rect();
    private final Rect titleBounds = new Rect();
    private boolean wasPhoneLandscape;
    private final int[] origin = new int[2];
    private final ImmersivePolicy.Tap tap;
    private MotionEvent artworkDown;
    private final float travel;
    private ImmersivePrefs prefs;
    private ValueAnimator animation;
    private Dialog settingsDialog;
    private Drawable drawable;
    private boolean seenDrawable, expanded, hidden, playing = true, pointer, dialog, reactionWasOpen;
    private boolean disposed, resumed = true, artworkEligible;
    private boolean ownsCard, systemBarsHiddenByUs, keepScreenOnByUs;
    private int ownedBars, priorBehavior, state;
    private float offset, chromeProgress, assignedAlpha;
    private final Runnable timeout = () -> { if (isCurrent() && mayAutoHide()) chrome(true, true); };
    private final Runnable hold = this::openFromArtwork;

    private static Object call(Object target, String method) throws ReflectiveOperationException {
        return target.getClass().getMethod(method).invoke(target);
    }

    static { PlayerUiBridge.registerChromeHider(ImmersivePlayerController::hidesChrome); }

    public static void syncSong(Object fragment) {
        try {
            if (!(Boolean) call(fragment, "isResumed") || (Boolean) call(fragment, "isHidden")) {
                leave(fragment);
                return;
            }
            View view = (View) call(fragment, "getView");
            Activity owner = (Activity) call(fragment, "getActivity");
            if (owner == null || view == null) return;
            ViewGroup song = view.findViewById(id(view, "player_container"));
            ViewGroup root = ancestor(view, "player_root");
            View sheet = ancestor(view, "player_sheet_container");
            if (root == null || song == null || sheet == null) return;
            if (pendingAttach != null) pendingAttach.cancel();
            if (current != null && current.song == song) return;
            if (current != null) current.dispose();
            current = new ImmersivePlayerController(fragment, owner, song, root, sheet);
            current.refresh();
        } catch (ReflectiveOperationException error) {
            PatchLog.w("ImmersivePlayer", "Could not attach Song", error);
        }
    }

    public static void leave(Object fragment) {
        if (pendingAttach != null && pendingAttach.fragment == fragment) pendingAttach.cancel();
        if (current != null && current.fragment == fragment) current.dispose();
    }

    public static void otherResumed(Object fragment) {
        if (current == null) return;
        try {
            View view = (View) call(fragment, "getView");
            if (view != null && !(Boolean) call(fragment, "isHidden") &&
                    ancestor(view, "player_root") == current.root && !descendsFrom(view, current.song)) current.dispose();
        } catch (ReflectiveOperationException error) {
            PatchLog.w("ImmersivePlayer", "Could not inspect player page", error);
        }
    }

    private static boolean descendsFrom(View view, View parent) {
        while (view != null) {
            if (view == parent) return true;
            view = view.getParent() instanceof View ? (View) view.getParent() : null;
        }
        return false;
    }

    private static int id(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }

    private static ViewGroup ancestor(View view, String name) {
        int id = id(view, name);
        while (view != null) {
            if (view.getId() == id && view instanceof ViewGroup) return (ViewGroup) view;
            view = view.getParent() instanceof View ? (View) view.getParent() : null;
        }
        return null;
    }

    private View child(String name) { return song.findViewById(id(song, name)); }

    private ImmersivePlayerController(Object fragment, Activity activity, ViewGroup song, ViewGroup root, View sheet) {
        this.fragment = fragment;
        this.activity = activity;
        this.song = song;
        this.root = root;
        this.sheet = sheet;
        card = child("fullplayerSongImage");
        image = (ImageView) child("artwork_image");
        artwork = child("artwork_container");
        video = child("video_surface");
        fullscreen = child("enter_full_screen");
        preview = child("voidhack_landscape_lyrics");
        divider = child("artwork_guideline_end");
        controls = child("player_controls");
        title = child("title");
        subtitle = child("subtitle");
        emoji = child("emoji_container");
        motion = root.findViewById(id(root, "motion_switcher"));
        prefs = new ImmersivePrefs(activity);
        tap = new ImmersivePolicy.Tap(ViewConfiguration.get(activity).getScaledTouchSlop());
        travel = 10 * song.getResources().getDisplayMetrics().density;
        state = sheetState(sheet);
        offset = state == 3 ? 1f : 0f;
        artworkEligible = ImmersivePolicy.prepareOnState(state, offset);
        try {
            Object browser = call(fragment, "getMediaBrowser");
            if (browser != null) playing = (Boolean) call(browser, "isPlaying");
        } catch (ReflectiveOperationException ignored) { /* PlayerListener supplies subsequent state. */ }
        backdrop = new ImmersiveArtworkView(activity, this::isCurrent, this::refresh);
        root.addView(backdrop, root.indexOfChild(motion), new ViewGroup.LayoutParams(-1, -1));
        // Hidden controls cannot receive a DOWN (some seek bars act before UP).
        // Parent interception stays enabled throughout the stream.
        tapShield = new View(activity);
        tapShield.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tapShield.setOnTouchListener((v, event) -> !nativeTouch(event.getRawX(), event.getRawY()));
        tapShield.setVisibility(View.GONE);
        song.addView(tapShield, new ViewGroup.LayoutParams(-1, -1));
        song.addOnAttachStateChangeListener(this);
        root.getViewTreeObserver().addOnPreDrawListener(this);
        root.getViewTreeObserver().addOnWindowFocusChangeListener(this);
        prefs.store.registerOnSharedPreferenceChangeListener(this);
    }

    // Bound to BottomSheetBehavior.from(sheet) and its state field by the patch.
    private static int sheetState(View sheet) { return 4; }

    public static void slide(View sheet, float position) {
        if (current == null || current.sheet != sheet) return;
        current.offset = position;
        current.artworkEligible = ImmersivePolicy.prepareOnSlide(position);
        current.refresh();
    }

    public static void state(View sheet, int value) {
        if (current == null || current.sheet != sheet) return;
        current.state = value;
        if (value == 3 || value == 4 || value == 5) current.offset = value == 3 ? 1 : 0;
        current.artworkEligible = ImmersivePolicy.prepareOnState(value, current.offset);
        current.refresh();
    }

    public static void playback(Object fragment, int nativeState) {
        if (current == null || current.fragment != fragment) return;
        boolean playing = nativeState == 1;
        if (current.playing == playing) return;
        current.playing = playing;
        if (!playing) current.chrome(false, true);
        current.schedule();
    }

    public static void bitmap(View image, Bitmap bitmap) {
        if (current == null || current.image != image || !current.wantsArtwork(current.media())) return;
        current.drawable = current.image.getDrawable();
        current.seenDrawable = true;
        current.backdrop.source(bitmap);
    }

    private static Bitmap bitmapIn(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) return ((BitmapDrawable) drawable).getBitmap();
        if (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) drawable;
            for (int i = layers.getNumberOfLayers() - 1; i >= 0; i--) {
                Bitmap image = bitmapIn(layers.getDrawable(i));
                if (image != null) return image;
            }
        } else if (drawable != null && drawable.getCurrent() != drawable) {
            return bitmapIn(drawable.getCurrent());
        }
        return null;
    }

    @Override public boolean onPreDraw() { refresh(); return true; }

    private boolean isCurrent() { return !disposed && current == this; }

    private static float visibleAlpha(View view) {
        return view != null && view.getVisibility() == View.VISIBLE ? view.getAlpha() : 0f;
    }

    private ImmersivePolicy.Media media() {
        // DETAIL_SQUARE hides the button and attaches a motion listener to this texture.
        // The backdrop can own the card parent's alpha, so inspect the children themselves.
        boolean square = fullscreen != null && fullscreen.getVisibility() == View.GONE
                && video instanceof TextureView && video.getVisibility() == View.VISIBLE
                && ((TextureView) video).getSurfaceTextureListener() != null;
        return ImmersivePolicy.media(visibleAlpha(motion) > .05f, visibleAlpha(video), visibleAlpha(image), square);
    }

    private boolean wantsArtwork(ImmersivePolicy.Media media) {
        return artworkEligible && prefs.enabled && prefs.artwork && resumed && song.isShown()
                && media == ImmersivePolicy.Media.STATIC;
    }

    private boolean phoneLandscape() {
        Configuration config = song.getResources().getConfiguration();
        return ImmersivePolicy.phoneLandscape(config.orientation == Configuration.ORIENTATION_LANDSCAPE,
                config.smallestScreenWidthDp);
    }

    private float horizontalEdge(View view, boolean right) {
        if (view == null || !view.isLaidOut()) return Float.NaN;
        view.getDrawingRect(hit);
        root.offsetDescendantRectToMyCoords(view, hit);
        return right ? hit.right : hit.left;
    }

    private boolean split() {
        Configuration config = song.getResources().getConfiguration();
        return config.orientation == Configuration.ORIENTATION_LANDSCAPE
                && (preview != null || config.smallestScreenWidthDp >= 600
                || ImmersivePolicy.insideColumns(horizontalEdge(divider, false), root.getWidth()));
    }

    private float splitFraction(boolean rtl) {
        View content = preview != null && preview.getWidth() > 0 ? preview : controls;
        return ImmersivePolicy.splitFraction(root.getWidth(), horizontalEdge(divider, false),
                horizontalEdge(artwork, !rtl), horizontalEdge(content, rtl), rtl);
    }

    private void refresh() {
        if (!isCurrent()) return;
        boolean phoneLandscape = phoneLandscape();
        if (wasPhoneLandscape != phoneLandscape) {
            wasPhoneLandscape = phoneLandscape;
            cancelPointer();
            if (phoneLandscape) chrome(false, false);
            schedule();
        }
        boolean active = ImmersivePolicy.active(prefs.enabled, resumed, song.isShown() && song.isAttachedToWindow(),
                root.hasWindowFocus());
        boolean next = ImmersivePolicy.expanded(active, state, offset, expanded);
        if (next != expanded) {
            expanded = next;
            if (!next) {
                cancelPointer();
                chrome(false, false);
            }
            schedule();
        }
        boolean reacting = reactionOpen();
        if (reacting != reactionWasOpen) {
            reactionWasOpen = reacting;
            if (reacting && hidden) chrome(false, true);
            schedule();
        }
        window(expanded);
        ImmersivePolicy.Media media = media();
        boolean wants = wantsArtwork(media);
        if (!wants) {
            drawable = null;
            seenDrawable = false;
            backdrop.clear();
        }
        if (wants && image != null && (!seenDrawable || drawable != image.getDrawable())) {
            drawable = image.getDrawable();
            seenDrawable = true;
            backdrop.source(bitmapIn(drawable));
        }
        boolean tall = media == ImmersivePolicy.Media.TALL_MOTION;
        ImmersivePolicy.Artwork mode = ImmersivePolicy.artwork(wants, backdrop.ready(), media, split());
        float alpha = mode == ImmersivePolicy.Artwork.NATIVE ? 0 : ImmersivePolicy.backdropAlpha(offset);
        titleBounds.setEmpty();
        if (prefs.title && chromeProgress > 0 && wants) {
            includeTitle(title);
            includeTitle(subtitle);
        }
        backdrop.titleBand(titleBounds, titleBounds.isEmpty() ? 0 : chromeProgress);
        boolean splitCover = mode == ImmersivePolicy.Artwork.SPLIT_COVER;
        boolean rtl = root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        backdrop.style(prefs.crop, splitCover, rtl, splitCover ? splitFraction(rtl) : .5f);
        if (backdrop.getAlpha() != alpha) backdrop.setAlpha(alpha);
        backdrop.setVisibility(alpha > 0 ? View.VISIBLE : View.INVISIBLE);
        if (card != null && alpha > 0) {
            if (card.getVisibility() != View.VISIBLE) card.setVisibility(View.VISIBLE);
            assignedAlpha = 1f - alpha;
            if (card.getAlpha() != assignedAlpha) card.setAlpha(assignedAlpha);
            ownsCard = true;
        } else releaseCard(tall);
    }

    private void includeTitle(View label) {
        if (label == null || !label.isShown()) return;
        label.getDrawingRect(hit);
        root.offsetDescendantRectToMyCoords(label, hit);
        titleBounds.union(hit);
    }

    private void releaseCard(boolean tall) {
        if (ownsCard && !tall && card.getAlpha() == assignedAlpha) card.setAlpha(1);
        ownsCard = false;
    }

    private void window(boolean active) {
        Window window = activity.getWindow();
        boolean keep = active && prefs.awake;
        if (keep && !keepScreenOnByUs && (window.getAttributes().flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            keepScreenOnByUs = true;
        } else if (!keep && keepScreenOnByUs) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            keepScreenOnByUs = false;
        }
        boolean hide = active && prefs.bars;
        if (hide == systemBarsHiddenByUs) return;
        View decor = window.getDecorView();
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = window.getInsetsController();
            WindowInsets insets = decor.getRootWindowInsets();
            if (controller == null || hide && insets == null) return;
            if (hide) {
                ownedBars = 0;
                int status = WindowInsets.Type.statusBars(), nav = WindowInsets.Type.navigationBars();
                if (insets.isVisible(status)) ownedBars |= status;
                if (insets.isVisible(nav)) ownedBars |= nav;
                priorBehavior = controller.getSystemBarsBehavior();
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(status | nav);
            } else {
                controller.show(ownedBars);
                if (controller.getSystemBarsBehavior() == WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE)
                    controller.setSystemBarsBehavior(priorBehavior);
            }
        } else {
            int flags = decor.getSystemUiVisibility();
            if (hide) {
                int desired = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
                ownedBars = desired & ~flags;
                decor.setSystemUiVisibility(flags | desired);
            } else decor.setSystemUiVisibility(flags & ~ownedBars);
        }
        systemBarsHiddenByUs = hide;
    }

    private boolean hasInteractive(View view) {
        if (visibleAlpha(view) <= .05f) return false;
        if (ImmersivePolicy.interactive(false, view.isClickable(), view.isLongClickable(), view.isFocusableInTouchMode()))
            return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++)
                if (hasInteractive(group.getChildAt(i))) return true;
        }
        return false;
    }

    private boolean reactionOpen() {
        return emoji != null && emoji.isShown() && hasInteractive(emoji);
    }

    private boolean mayAutoHide() {
        AccessibilityManager accessibility = (AccessibilityManager) activity.getSystemService(Activity.ACCESSIBILITY_SERVICE);
        return root.hasWindowFocus() && !dialog && !hidden && !accessibility.isTouchExplorationEnabled()
                && ImmersivePolicy.autoHide(expanded, playing, pointer, reactionOpen(), phoneLandscape(), prefs.timeout);
    }

    private void schedule() {
        song.removeCallbacks(timeout);
        if (mayAutoHide()) song.postDelayed(timeout, prefs.timeout);
    }

    private final class Chrome {
        final View view;
        final float alpha, y;
        final int accessibility;
        final TextView label;
        final float shadowRadius, shadowDx, shadowDy, density;
        final int shadowColor;
        boolean shadowApplied;

        Chrome(View view) {
            this.view = view;
            alpha = view.getAlpha();
            y = view.getTranslationY();
            accessibility = view.getImportantForAccessibility();
            label = (view == title || view == subtitle) && view instanceof TextView ? (TextView) view : null;
            shadowRadius = label == null ? 0 : label.getShadowRadius();
            shadowDx = label == null ? 0 : label.getShadowDx();
            shadowDy = label == null ? 0 : label.getShadowDy();
            shadowColor = label == null ? 0 : label.getShadowColor();
            density = view.getResources().getDisplayMetrics().density;
        }
        void apply(float progress) {
            boolean keep = prefs.title && (view == title || view == subtitle);
            view.setAlpha(keep ? ImmersivePolicy.retainedAlpha(alpha, view == subtitle, progress)
                    : alpha * (1 - progress));
            if (label != null && keep && progress > 0) {
                label.setShadowLayer(6 * density * progress, 0, density * progress,
                        Color.argb(Math.round(96 * progress), 0, 0, 0));
                shadowApplied = true;
            } else if (shadowApplied) {
                label.setShadowLayer(shadowRadius, shadowDx, shadowDy, shadowColor);
                shadowApplied = false;
            }
            view.setTranslationY(y + (keep ? 0 : travel * progress));
            view.setImportantForAccessibility(progress > 0 && !keep ?
                    View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS : accessibility);
        }
    }

    private void chrome(boolean hide, boolean animate) {
        if (hidden == hide && (animate || chromeProgress == 0 || hide)) return;
        hidden = hide;
        if (animation != null) animation.cancel();
        if (hide && chrome.isEmpty()) {
            // Restore swipe transforms before Chrome captures the native label alphas.
            NowPlayingGestures.cancelForChrome(activity, song);
            float highestZ = 0;
            for (int i = 0; i < song.getChildCount(); i++) {
                View child = song.getChildAt(i);
                if (child == tapShield) continue;
                highestZ = Math.max(highestZ, child.getZ());
                if (child != artwork && child != preview) chrome.add(new Chrome(child));
            }
            // Elevated native buttons can otherwise receive DOWN through the shield.
            tapShield.setZ(highestZ + 1);
        }
        tapShield.setVisibility(hide ? View.VISIBLE : View.GONE);
        backdrop.quiet(hide);
        if (!animate) { progress(hide ? 1f : 0f); return; }
        animation = ValueAnimator.ofFloat(chromeProgress, hide ? 1 : 0);
        animation.setDuration(hide ? 380 : 220);
        animation.addUpdateListener(a -> { if (isCurrent()) progress((Float) a.getAnimatedValue()); });
        animation.start();
    }

    private void progress(float value) {
        chromeProgress = value;
        for (int i = 0; i < chrome.size(); i++) chrome.get(i).apply(value);
        if (value == 0 && !hidden) chrome.clear();
    }

    private boolean inside(View view, float rawX, float rawY) {
        if (view == null || !view.isShown() || !view.getGlobalVisibleRect(hit)) return false;
        song.getRootView().getLocationOnScreen(origin);
        return hit.contains((int)(rawX - origin[0]), (int)(rawY - origin[1]));
    }

    public static boolean ownsChrome(View song) {
        return current != null && current.song == song && (current.hidden || !current.chrome.isEmpty());
    }

    public static boolean hidesChrome(View view) {
        if (current == null || view == null || current.chrome.isEmpty()) return false;
        View child = view;
        while (child != null && child.getParent() != current.song)
            child = child.getParent() instanceof View ? (View) child.getParent() : null;
        if (child == null) return false;
        boolean owned = false;
        for (Chrome entry : current.chrome) {
            if (entry.view == child) { owned = true; break; }
        }
        return ImmersivePolicy.invisibleChrome(owned, child.getAlpha());
    }

    private boolean nativeTouch(float x, float y) {
        return inside(preview, x, y) || hidden && prefs.title && (inside(title, x, y) || inside(subtitle, x, y))
                || media() == ImmersivePolicy.Media.MUSIC_VIDEO && inside(fullscreen, x, y);
    }

    private boolean interactiveAt(View view, float x, float y) {
        if (visibleAlpha(view) <= .05f || !inside(view, x, y)) return false;
        boolean reserved = view == controls || view == title || view == subtitle;
        if (ImmersivePolicy.interactive(reserved, view.isClickable(), view.isLongClickable(), view.isFocusableInTouchMode()))
            return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++)
                if (interactiveAt(group.getChildAt(i), x, y)) return true;
        }
        return false;
    }

    private boolean artworkSide(float rawX) {
        boolean rtl = root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        root.getLocationOnScreen(origin);
        float localX = rawX - origin[0];
        float boundary = splitFraction(rtl) * root.getWidth();
        return rtl ? localX >= boundary : localX < boundary;
    }

    private boolean playerTouchArea(float x, float y) {
        if (inside(song, x, y)) return true;
        if (!inside(root, x, y) || !split() || !artworkSide(x)) return false;
        // The song can be inset inside the full-bleed root. Use its empty margins,
        // while leaving interactive siblings (including a tablet's other pane) alone.
        for (View child = song; child != root; ) {
            ViewGroup parent = (ViewGroup) child.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                View sibling = parent.getChildAt(i);
                if (sibling != child && interactiveAt(sibling, x, y)) return false;
            }
            child = parent;
        }
        return true;
    }

    private boolean unoccupied(float x, float y) {
        ImmersivePolicy.Media media = media();
        if (media == ImmersivePolicy.Media.MUSIC_VIDEO || media == ImmersivePolicy.Media.SQUARE_MOTION
                || inside(preview, x, y)) return false;
        boolean onArtwork = split() ? artworkSide(x) : inside(artwork, x, y);
        if (!onArtwork) return false;
        song.getRootView().getLocationOnScreen(origin);
        if (PlayerUiBridge.protects(song, null, (int)(x - origin[0]), (int)(y - origin[1]))) return false;
        for (int i = 0; i < song.getChildCount(); i++) {
            View child = song.getChildAt(i);
            if (child != artwork && child != tapShield && interactiveAt(child, x, y)) return false;
        }
        return true;
    }

    public static boolean touch(Activity activity, MotionEvent event) {
        return current != null && current.activity == activity && current.observe(event);
    }

    private boolean observe(MotionEvent event) {
        if (!expanded || dialog) return false;
        float x = event.getRawX(), y = event.getRawY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                cancelPointer();
                pointer = playerTouchArea(x, y);
                boolean available = pointer && !nativeTouch(x, y);
                boolean artworkTap = available && unoccupied(x, y);
                tap.start(x, y, available && (hidden || artworkTap));
                schedule();
                if (artworkTap) {
                    artworkDown = MotionEvent.obtain(event);
                    song.postDelayed(hold, 550);
                }
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                tap.cancel();
                song.removeCallbacks(hold);
                break;
            case MotionEvent.ACTION_MOVE:
                if (!tap.track(x, y)) song.removeCallbacks(hold);
                break;
            case MotionEvent.ACTION_UP:
                boolean toggle = tap.track(x, y) && playerTouchArea(x, y);
                cancelPointer();
                if (toggle) {
                    // Deliver CANCEL to Glass and the original Android touch target before claiming only UP.
                    MotionEvent cancel = MotionEvent.obtain(event);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    activity.dispatchTouchEvent(cancel);
                    cancel.recycle();
                    chrome(!hidden, true);
                }
                schedule();
                if (emoji != null) song.post(() -> { if (isCurrent()) schedule(); });
                return toggle;
            case MotionEvent.ACTION_CANCEL:
                cancelPointer();
                schedule();
                break;
        }
        return false;
    }

    private void cancelPointer() {
        pointer = false;
        tap.cancel();
        if (artworkDown != null) {
            artworkDown.recycle();
            artworkDown = null;
        }
        song.removeCallbacks(hold);
    }

    private void openFromArtwork() {
        if (!isCurrent() || !root.hasWindowFocus() || artworkDown == null || !tap.possible() || !expanded) return;
        MotionEvent cancel = MotionEvent.obtain(artworkDown);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        activity.dispatchTouchEvent(cancel);
        cancel.recycle();
        cancelPointer();
        song.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        dialog = true;
        schedule();
        settingsDialog = ImmersiveSettings.open(activity, this::isCurrent, () -> {
            settingsDialog = null;
            if (!isCurrent()) return;
            dialog = false;
            schedule();
        });
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences store, String key) {
        if (!isCurrent()) return;
        chrome(false, false);
        prefs = new ImmersivePrefs(activity);
        refresh();
        schedule();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        if (!isCurrent()) return;
        if (!focused) {
            expanded = false;
            cancelPointer();
            song.removeCallbacks(timeout);
            chrome(false, false);
            window(false);
            return;
        }
        syncSong(fragment);
        if (!isCurrent()) return;
        prefs = new ImmersivePrefs(activity);
        state = sheetState(sheet);
        if (state == 3 || state == 4 || state == 5) {
            offset = state == 3 ? 1f : 0f;
            artworkEligible = ImmersivePolicy.prepareOnState(state, offset);
        }
        refresh();
        schedule();
    }

    private void dispose() { dispose(false); }

    private void dispose(boolean detaching) {
        if (disposed) return;
        disposed = true;
        expanded = resumed = false;
        if (current == this) current = null;
        if (animation != null) {
            animation.removeAllUpdateListeners();
            animation.cancel();
        }
        if (settingsDialog != null) {
            try { if (settingsDialog.isShowing()) settingsDialog.dismiss(); }
            catch (IllegalArgumentException ignored) {}
            settingsDialog = null;
        }
        cancelPointer();
        song.removeCallbacks(timeout);
        chrome(false, false);
        window(false);
        releaseCard(motion != null && motion.getAlpha() > .05f);
        song.removeOnAttachStateChangeListener(this);
        prefs.store.unregisterOnSharedPreferenceChangeListener(this);
        ViewTreeObserver observer = root.getViewTreeObserver();
        if (observer.isAlive()) {
            observer.removeOnPreDrawListener(this);
            observer.removeOnWindowFocusChangeListener(this);
        }
        backdrop.clear();
        Runnable removeViews = () -> {
            root.removeView(backdrop);
            song.removeView(tapShield);
        };
        if (detaching) new android.os.Handler(android.os.Looper.getMainLooper()).post(removeViews);
        else removeViews.run();
    }

    @Override public void onViewAttachedToWindow(View v) { refresh(); }
    @Override public void onViewDetachedFromWindow(View v) {
        dispose(true);
        // A window reattachment need not be accompanied by another Fragment.onResume.
        if (pendingAttach != null) pendingAttach.cancel();
        pendingAttach = new Reattach(v, fragment);
    }

    private static final class Reattach implements View.OnAttachStateChangeListener, Runnable {
        final View view;
        final Object fragment;

        Reattach(View view, Object fragment) {
            this.view = view;
            this.fragment = fragment;
            view.addOnAttachStateChangeListener(this);
        }

        void cancel() {
            view.removeOnAttachStateChangeListener(this);
            view.removeCallbacks(this);
            pendingAttach = null;
        }

        @Override public void run() {
            if (pendingAttach != this) return;
            cancel();
            if (current == null && view.isAttachedToWindow()) syncSong(fragment);
        }

        @Override public void onViewAttachedToWindow(View view) { view.post(this); }
        @Override public void onViewDetachedFromWindow(View view) { view.removeCallbacks(this); }
    }
}
