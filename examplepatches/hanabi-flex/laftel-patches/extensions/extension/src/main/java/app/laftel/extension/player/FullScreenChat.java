package app.laftel.extension.player;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Chevron;
import app.laftel.extension.shared.FloatingButton;
import app.laftel.extension.shared.RoundIcon;
import app.laftel.extension.shared.Utils;

/**
 * PROTOTYPE (Full screen chat patch, 2026-12-24): the 같이보기 (premiere) chat over the full screen
 * player.
 *
 * <p>The patch's bundle edit keeps the app's own chat (list and input) mounted in full screen, where
 * it lies off-screen below the player. This layer shows the newest rows of that list and has an
 * input field that copies its text into the app's own chat input. The keyboard's send key (or Enter)
 * hands the editor action to the app's input, so the app's composer sends it with all its checks; this
 * class makes no request of its own (findings 2026-12-24-premiere-fullscreen-chat.md).
 *
 * <p>Found by framework types only: the app's input is the {@link EditText} whose hint mentions
 * "채팅"; the list is the nearest {@link ScrollView} around it.
 *
 * <p>The box (a bar, the rows and the input) can be moved by dragging its bar and resized by
 * dragging the bar's corner grip; position and size are saved as fractions of the window and dp.
 * The bar's arrow folds the rows away (the input stays), its ✕ closes the chat: a round button
 * stays that opens it again. Whether it is shown and the row text size are also in the patch settings.
 */
public final class FullScreenChat {

    /** Must match the patch name, which registers itself as applied. */
    private static final String PATCH_NAME = "Full screen chat";
    private static final String HINT_WORD = "채팅";
    private static final int MAX_ROWS = 20;
    private static final long TICK_MS = 500;
    /** Tick while nothing is to be shown (no full screen premiere, app in the background). */
    private static final long IDLE_TICK_MS = 1500;
    private static final long SEARCH_AGAIN_MS = 3000;
    /** One send per key press, even if the keyboard reports it twice. */
    private static final long SEND_GAP_MS = 1500;

    private static final String PREF_SHOWN = "chat.fullscreen_shown";
    private static final String PREF_FOLDED = "chat.fullscreen_folded";
    private static final String PREF_BUTTON = "chat.fullscreen_button";
    private static final String PREF_FONT = "chat.fullscreen_font";
    /** Box left edge, fraction of the window width. */
    private static final String PREF_LEFT = "chat.fullscreen_left";
    /** Gap below the input, fraction of the window height. */
    private static final String PREF_BOTTOM = "chat.fullscreen_bottom";
    /** Box width and the rows' maximum height, dp (0: default). */
    private static final String PREF_WIDTH = "chat.fullscreen_width";
    private static final String PREF_HEIGHT = "chat.fullscreen_height";

    /** Row text sizes (sp) for the settings, the default first. */
    public static final int[] FONT_SIZES = {13, 11, 12, 15, 17, 20};
    private static final int DEFAULT_FONT = 13;
    private static final int MIN_WIDTH_DP = 220;
    /**
     * The premiere's full screen controller has a row along the top (X, title, ⋮) and one along the
     * bottom (LIVE, the exit full screen icon, the progress bar). The box stays between them so it
     * never covers those buttons (chat-ctrl-1 D2: an input moved to the bottom right took the exit
     * icon's taps). Evidence: premiere-live-ph 04b-full-ctrl.png (icons end about 49dp from the top
     * and start about 41dp from the bottom).
     */
    private static final int TOP_RESERVE_DP = 64;
    private static final int BOTTOM_RESERVE_DP = 52;
    /** No drag value. */
    private static final int NONE = Integer.MIN_VALUE;

    private static Boolean available;

    private FullScreenChat() {
    }

    /** Whether the chat is shown (the setting; off once its ✕ was tapped, on again with the round button). */
    public static boolean isShown() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_SHOWN, true);
    }

    public static boolean setShown(boolean shown) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs != null && prefs.edit().putBoolean(PREF_SHOWN, shown).commit();
    }

    /** Whether the rows are folded away, leaving the bar and the input. */
    private static boolean isFolded() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs != null && prefs.getBoolean(PREF_FOLDED, false);
    }

    private static void setFolded(boolean folded) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs != null) prefs.edit().putBoolean(PREF_FOLDED, folded).apply();
    }

    public static int getFontSize() {
        SharedPreferences prefs = PatchSettings.prefs();
        int value = prefs == null ? DEFAULT_FONT : prefs.getInt(PREF_FONT, DEFAULT_FONT);
        for (int size : FONT_SIZES) if (size == value) return value;
        return DEFAULT_FONT;
    }

    public static boolean setFontSize(int size) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs != null && prefs.edit().putInt(PREF_FONT, size).commit();
    }

    public static String describeFontSize(int size) {
        switch (size) {
            case 11:
                return "아주 작게";
            case 12:
                return "작게";
            case 15:
                return "크게";
            case 17:
                return "더 크게";
            case 20:
                return "아주 크게";
            default:
                return "보통";
        }
    }

    /** Back to the default position and size. */
    public static boolean resetLayout() {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        SharedPreferences.Editor editor = prefs.edit().remove(PREF_LEFT).remove(PREF_BOTTOM).remove(PREF_WIDTH)
                .remove(PREF_HEIGHT);
        FloatingButton.resetPlace(editor, PREF_BUTTON);
        return editor.commit();
    }

    private static float prefFloat(String key) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null ? -1f : prefs.getFloat(key, -1f);
    }

    private static int prefInt(String key) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null ? 0 : prefs.getInt(key, 0);
    }

    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    /** Sets up the layer of the player's window (once per window). */
    static void install(View player) {
        try {
            if (!isAvailable()) return;
            View root = player.getRootView();
            View content = root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            Host host = Host.find(root);
            if (host == null) new Host((ViewGroup) content, root).tick();
        } catch (Throwable ex) {
            Utils.logException("Full screen chat: install failure", ex);
        }
    }

    /** Whether window point (x, y) is on a part of the shown chat that takes touches. */
    static boolean contains(View root, float x, float y) {
        Host host = Host.find(root);
        if (host == null || host.layer.getVisibility() != View.VISIBLE) return false;
        int[] at = new int[2];
        for (View part : new View[]{host.button, host.handle, host.fold, host.close, host.grip, host.input}) {
            if (!part.isShown()) continue;
            part.getLocationInWindow(at);
            if (x >= at[0] && y >= at[1] && x < at[0] + part.getWidth() && y < at[1] + part.getHeight()) return true;
        }
        return false;
    }

    static final class Host {

        private final View root;
        private final ViewGroup content;
        private final FrameLayout layer;
        private final LinearLayout box;
        private final LinearLayout header;
        private final TextView handle;
        private final View fold;
        private final Chevron foldIcon;
        private final TextView close;
        private final TextView grip;
        private final LinearLayout panel;
        private final TextView[] rows = new TextView[MAX_ROWS];
        private final String[] shownRows = new String[MAX_ROWS];
        private final EditText input;
        /** Stays when the chat was closed. */
        private final FloatingButton button;
        private final float density;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable tickRunnable = this::tick;
        private final ViewTreeObserver.OnGlobalFocusChangeListener focusGuard;

        private WeakReference<EditText> appInput = new WeakReference<>(null);
        private WeakReference<ScrollView> appList = new WeakReference<>(null);
        private boolean forwarding;
        private boolean loggedShown;
        private boolean loggedNoInput;
        private int loggedRowCount = -1;
        /** Inner width of the rows (px), from place(). */
        private int rowWidth = 1;
        private Boolean loggedInverted;
        private WeakReference<View> lastPlayer = new WeakReference<>(null);
        private boolean imeWasShown;
        private long inputSearchedAt;
        private long listSearchedAt;
        private String shownHint;
        /** While the focus guard clears the app's input: its own focus changes are not acted on. */
        private boolean releasing;
        private int appliedFont;
        private Boolean appliedShown;
        private boolean appliedFolded;
        /** From the last place(), window px: box left, input bottom (as placed by the user), width, rows' max height. */
        private int curLeft;
        private int curInputBottom;
        private int curWidth;
        private int curMaxPanel;
        /** Height the rows may take from the last place() (px), and the drawn input bottom (window px). */
        private int rowRoom;
        private int drawnInputBottom;
        /** While a drag is on (else NONE): may be past the edges, place() clamps them. */
        private int dragLeft = NONE;
        private int dragInputBottom = NONE;
        private int dragWidth = NONE;
        private int dragMaxPanel = NONE;
        /** A probe for row heights (not attached). */
        private final TextView probe;

        static Host find(View root) {
            View content = root == null ? null : root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) content;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                Object tag = group.getChildAt(i).getTag();
                if (tag instanceof Host) return (Host) tag;
            }
            return null;
        }

        Host(ViewGroup content, View root) {
            this.root = root;
            this.content = content;
            Context context = content.getContext();
            density = context.getResources().getDisplayMetrics().density;

            layer = new FrameLayout(context);
            layer.setTag(this);
            layer.setClickable(false);
            layer.setFocusable(false);
            layer.setVisibility(View.GONE);

            box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setClickable(false);
            box.setFocusable(false);

            // The bar: a drag handle (moves the box), fold and close, and the corner grip (resizes it).
            header = new LinearLayout(context);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setBackground(rounded(0x40000000));
            handle = barButton(context, "• • •   채팅", 12, "채팅 옮기기");
            handle.setTextColor(0xB3FFFFFF);
            handle.setSingleLine(true);
            handle.setPadding(dp(10), 0, dp(10), 0);
            // With a large font: the buttons beside it must stay in the narrowest box.
            handle.setMaxWidth(dp(MIN_WIDTH_DP - 32 - 2 * 36));
            // Only the handle and the buttons take touches: the rest of the bar lets taps through to the
            // player (show the controls, double tap to seek).
            handle.setOnTouchListener(new Drag(false));
            header.addView(handle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(28)));
            header.addView(new android.widget.Space(context), new LinearLayout.LayoutParams(0, 1, 1f));
            foldIcon = new Chevron(density);
            fold = new View(context);
            fold.setBackground(foldIcon);
            fold.setContentDescription("채팅 목록 접기");
            fold.setOnClickListener(v -> change("fold", () -> setFolded(!isFolded())));
            header.addView(fold, new LinearLayout.LayoutParams(dp(36), dp(28)));
            close = barButton(context, "✕", 13, "채팅 닫기");
            close.setOnClickListener(v -> change("close", () -> setShown(false)));
            header.addView(close, new LinearLayout.LayoutParams(dp(36), dp(28)));
            grip = barButton(context, "◢", 14, "채팅 크기 바꾸기");
            grip.setOnTouchListener(new Drag(true));
            header.addView(grip, new LinearLayout.LayoutParams(dp(32), dp(28)));
            box.addView(header, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            panel = new LinearLayout(context);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setGravity(Gravity.BOTTOM);
            panel.setClickable(false);
            panel.setFocusable(false);
            int pad = dp(8);
            panel.setPadding(pad, pad / 2, pad, pad / 2);
            panel.setBackground(rounded(0x66000000));
            for (int i = 0; i < MAX_ROWS; i++) {
                TextView row = new TextView(context);
                styleRow(row);
                row.setVisibility(View.GONE);
                rows[i] = row;
                panel.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            probe = new TextView(context);
            styleRow(probe);
            // TextView checks its layout params when its text changes after measurement.
            probe.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            panelParams.topMargin = dp(2);
            box.addView(panel, panelParams);
            // Bottom-anchored by layout: a row change that makes the box taller grows it upwards in
            // the same layout pass, never over the input (chat-overlay-3 D8).
            layer.addView(box, new FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.START));

            input = new EditText(context);
            input.setSingleLine(true);
            input.setHint("채팅 입력");
            input.setHintTextColor(0xB3FFFFFF);
            input.setTextColor(Color.WHITE);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            input.setBackground(rounded(0x99000000));
            input.setPadding(dp(12), dp(8), dp(12), dp(8));
            // A send key, and no full screen extract editor in landscape.
            input.setImeOptions(EditorInfo.IME_ACTION_SEND | EditorInfo.IME_FLAG_NO_EXTRACT_UI
                    | EditorInfo.IME_FLAG_NO_FULLSCREEN);
            input.setOnEditorActionListener((v, actionId, event) -> {
                // Key events (hardware Enter) come through the key listener below.
                if (event == null) send();
                return true;
            });
            // Focus must never move to the app's off-screen chat input. Keys that move focus are
            // eaten; Enter sends through the app (see send()); focus moves stay here.
            input.setId(View.generateViewId());
            input.setNextFocusForwardId(input.getId());
            input.setNextFocusUpId(input.getId());
            input.setNextFocusDownId(input.getId());
            input.setNextFocusLeftId(input.getId());
            input.setNextFocusRightId(input.getId());
            input.setOnKeyListener((v, keyCode, event) -> {
                if (!isTrappedKey(keyCode)) return false;
                if ((keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER)
                        && event.getAction() == KeyEvent.ACTION_UP) {
                    send();
                }
                return true;
            });
            input.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        if (!forwarding) forward(s.toString());
                    } catch (Throwable ex) {
                        Utils.logException("Full screen chat: forward failure", ex);
                    }
                }
            });
            layer.addView(input, new FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));

            button = new FloatingButton(context, new ChatIcon(density), "채팅 열기", "Full screen chat", new ButtonOwner())
                    .fadeWhenIdle();
            button.addTo(layer);

            content.addView(layer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            focusGuard = this::onGlobalFocusChanged;
            root.getViewTreeObserver().addOnGlobalFocusChangeListener(focusGuard);
            Utils.logInfo("Full screen chat installed");
        }

        private TextView barButton(Context context, String text, float size, String description) {
            TextView view = new TextView(context);
            view.setText(text);
            view.setTextColor(0xCCFFFFFF);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
            view.setShadowLayer(3f, 0f, 1f, 0xCC000000);
            view.setGravity(Gravity.CENTER);
            view.setContentDescription(description);
            return view;
        }

        /** A tap on one of the bar's buttons or the round button. */
        private void change(String what, Runnable change) {
            try {
                change.run();
                Utils.logDebug("Full screen chat: " + what + ", shown = " + isShown() + ", folded = " + isFolded());
                update();
            } catch (Throwable ex) {
                Utils.logException("Full screen chat: " + what + " failure", ex);
            }
        }

        /** The round button keeps clear of the controller's rows, like the box; by default at the bottom left. */
        private final class ButtonOwner implements FloatingButton.Owner {
            @Override
            public int[] room(int size) {
                int width = root.getWidth();
                int height = root.getHeight();
                if (width == 0 || height == 0) return null;
                int[] layerAt = new int[2];
                layer.getLocationInWindow(layerAt);
                int bottom = Math.max(0, height - dp(BOTTOM_RESERVE_DP) - size);
                // Split screen: as in place(), the bottom row is the one that is kept free.
                int top = bottom >= dp(TOP_RESERVE_DP) ? dp(TOP_RESERVE_DP) : Math.min(dp(8), bottom);
                return new int[]{-layerAt[0], top - layerAt[1], width - size - layerAt[0], bottom - layerAt[1]};
            }

            @Override
            public float[] defaultPlace(int[] room, int size) {
                return new float[]{room[0] + dp(16), room[3]};
            }

            @Override
            public String placeKey() {
                return PREF_BUTTON;
            }

            @Override
            public void onTap() {
                change("open", () -> setShown(true));
            }
        }

        private void styleRow(TextView row) {
            row.setTextColor(Color.WHITE);
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, DEFAULT_FONT);
            row.setShadowLayer(3f, 0f, 1f, 0xCC000000);
            row.setMaxLines(2);
            row.setEllipsize(TextUtils.TruncateAt.END);
            row.setPadding(0, dp(1), 0, dp(1));
        }

        private int dp(float value) {
            return Math.round(value * density);
        }

        private GradientDrawable rounded(int color) {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setColor(color);
            drawable.setCornerRadius(dp(10));
            return drawable;
        }

        void tick() {
            handler.removeCallbacks(tickRunnable);
            try {
                if (layer.getParent() != content || !root.isAttachedToWindow()) {
                    dispose();
                    return;
                }
                if (root.getWindowVisibility() != View.VISIBLE) {
                    hide();
                } else {
                    update();
                }
                releaseAppFocus();
            } catch (Throwable ex) {
                Utils.logException("Full screen chat: update failure", ex);
                try {
                    hide();
                } catch (Throwable hideEx) {
                    Utils.logException("Full screen chat: hide failure", hideEx);
                }
            }
            boolean busy = layer.getVisibility() == View.VISIBLE
                    || (root.getWidth() > root.getHeight() && root.getWindowVisibility() == View.VISIBLE);
            handler.postDelayed(tickRunnable, busy ? TICK_MS : IDLE_TICK_MS);
        }

        private void dispose() {
            hide();
            handler.removeCallbacks(tickRunnable);
            root.getViewTreeObserver().removeOnGlobalFocusChangeListener(focusGuard);
            ViewGroup parent = (ViewGroup) layer.getParent();
            if (parent != null) parent.removeView(layer);
        }

        /** Keys that would move focus out of our input or submit it. */
        private static boolean isTrappedKey(int keyCode) {
            switch (keyCode) {
                case KeyEvent.KEYCODE_TAB:
                case KeyEvent.KEYCODE_ENTER:
                case KeyEvent.KEYCODE_NUMPAD_ENTER:
                case KeyEvent.KEYCODE_DPAD_UP:
                case KeyEvent.KEYCODE_DPAD_DOWN:
                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_NAVIGATE_NEXT:
                case KeyEvent.KEYCODE_NAVIGATE_PREVIOUS:
                    return true;
                default:
                    return false;
            }
        }

        /** The app's off-screen chat input must not hold focus while the chat is mounted in full screen. */
        private void onGlobalFocusChanged(View oldFocus, View newFocus) {
            if (releasing || !isAppChatInput(newFocus)) return;
            // Taken away after the focus change has finished: inside the listener the input is still
            // gaining focus (its own focus callbacks run after this one), final review.
            handler.post(() -> {
                try {
                    if (newFocus.isFocused() && isAppChatInput(newFocus)
                            && PlayerOverlay.Host.findFullScreenPlayer(root) != null) {
                        takeFocusFromApp(newFocus);
                    }
                } catch (Throwable ex) {
                    Utils.logException("Full screen chat: focus guard failure", ex);
                }
            });
        }

        /**
         * Takes focus (and the keyboard) away from the app's chat input while a full screen player is
         * shown: it is off-screen then, and Enter there would send. Found by what it is, not by the
         * cached view, so it also works before the overlay has found it (for example when the input
         * had focus in portrait and the screen turned to full screen).
         */
        private void releaseAppFocus() {
            View focused = root.findFocus();
            if (isAppChatInput(focused) && PlayerOverlay.Host.findFullScreenPlayer(root) != null) {
                takeFocusFromApp(focused);
            }
        }

        private void takeFocusFromApp(View app) {
            if (releasing) return;
            releasing = true;
            try {
                InputMethodManager imm = (InputMethodManager) app.getContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(app.getWindowToken(), 0);
                clearWithoutRefocus(app);
            } finally {
                releasing = false;
            }
            Utils.logDebug("Full screen chat: took focus away from the app's hidden chat input");
        }

        /**
         * Clears focus without the framework handing it to the first focusable view, which is the
         * app's chat input (it comes before our layer in tree order). clearFocus() refocuses always before
         * Android 9 (API 24-27) and outside touch mode on API 28+; then the guard would take it again, and again
         * (final review: focus guard recursion). Descendants of the window are blocked for the call,
         * as React Native's own text input does when it clears its focus.
         */
        private void clearWithoutRefocus(View view) {
            if (!view.hasFocus()) return;
            View top = view.getRootView();
            if (!(top instanceof ViewGroup)) {
                view.clearFocus();
                return;
            }
            ViewGroup group = (ViewGroup) top;
            int focusability = group.getDescendantFocusability();
            group.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
            try {
                view.clearFocus();
            } finally {
                group.setDescendantFocusability(focusability);
            }
        }

        /** An app EditText (not ours) for chat, known by its hint or description. */
        private boolean isAppChatInput(View view) {
            if (!(view instanceof EditText) || view == input) return false;
            for (View v = view; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
                if (v == layer) return false;
            }
            CharSequence hint = ((EditText) view).getHint();
            CharSequence description = view.getContentDescription();
            return (hint != null && hint.toString().contains(HINT_WORD))
                    || (description != null && description.toString().contains(HINT_WORD));
        }

        private void update() {
            View player = PlayerOverlay.Host.findFullScreenPlayer(root);
            View last = lastPlayer.get();
            if (player == null && input.hasFocus() && last != null && last.isAttachedToWindow()
                    && last.getRootView() == root && root.getWidth() > root.getHeight()) {
                // The window may shrink for the keyboard (adjustResize without edge-to-edge, older
                // Android): the player no longer fills it, but it is still the full screen player.
                player = last;
            }
            if (player == null || !(player instanceof PlayerAccess)
                    || ((PlayerAccess) player).patch_hasOsMediaControls()
                    || AppMenu.isKnownDrawerOpen(root) || isInPictureInPicture()) {
                hide();
                return;
            }
            lastPlayer = new WeakReference<>(player);
            EditText app = findAppInput();
            if (app == null) {
                if (!loggedNoInput) {
                    loggedNoInput = true;
                    Utils.logDebug("Full screen chat: no chat input in the full screen premiere");
                }
                hide();
                return;
            }
            if (PlayerOverlay.needsFront(content, layer)) layer.bringToFront();
            applyFont();
            applyState(isShown(), isFolded());
            if (appliedShown) {
                place();
                if (!appliedFolded) showRows(findAppList(app));
            } else {
                button.place();
            }
            syncState(app);
            if (!input.hasFocus()) syncFromApp(app);
            if (layer.getVisibility() != View.VISIBLE) {
                layer.setVisibility(View.VISIBLE);
                if (!loggedShown) {
                    loggedShown = true;
                    Utils.logDebug("Full screen chat shown");
                }
            }
        }

        private void hide() {
            if (layer.getVisibility() == View.GONE) return;
            boolean hadFocus = input.hasFocus();
            if (hadFocus) {
                InputMethodManager imm = (InputMethodManager) input.getContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
            }
            // Cleared before hiding: a focused view that goes GONE clears its focus the framework's
            // way, which may hand it to the app's chat input (final review). With the window's
            // descendants blocked no other view is focused.
            if (hadFocus && input.hasFocus()) clearWithoutRefocus(input);
            layer.setVisibility(View.GONE);
            imeWasShown = false;
            releaseAppFocus();
        }

        private void applyFont() {
            int font = getFontSize();
            if (font == appliedFont) return;
            appliedFont = font;
            for (TextView row : rows) row.setTextSize(TypedValue.COMPLEX_UNIT_SP, font);
            probe.setTextSize(TypedValue.COMPLEX_UNIT_SP, font);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, font + 1);
            // Texts are set again with the new size.
            java.util.Arrays.fill(shownRows, null);
        }

        /** Closed: only the round button. Folded: the bar and the input, without the rows and the grip. */
        private void applyState(boolean shown, boolean folded) {
            if (appliedShown != null && appliedShown == shown && appliedFolded == folded) return;
            appliedShown = shown;
            appliedFolded = folded;
            if (!shown && input.hasFocus()) {
                InputMethodManager imm = (InputMethodManager) input.getContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
                clearWithoutRefocus(input);
            }
            button.setVisibility(shown ? View.GONE : View.VISIBLE);
            box.setVisibility(shown ? View.VISIBLE : View.GONE);
            input.setVisibility(shown ? View.VISIBLE : View.GONE);
            foldIcon.setDown(folded);
            fold.setContentDescription(folded ? "채팅 목록 펼치기" : "채팅 목록 접기");
            grip.setVisibility(folded ? View.GONE : View.VISIBLE);
            panel.setVisibility(folded ? View.GONE : View.INVISIBLE); // Invisible until the rows are shown.
        }

        private boolean showsRows() {
            return appliedShown != null && appliedShown && !appliedFolded;
        }

        /** Moves the box (bar) or resizes it (grip). A tap without movement does nothing. */
        private final class Drag implements View.OnTouchListener {
            private final boolean resize;
            private final int slop;
            private float downX;
            private float downY;
            private int startLeft;
            private int startBottom;
            private int startWidth;
            private int startHeight;
            private boolean dragging;
            /** The finger that started the drag; other fingers are ignored. -1: no drag (ended early). */
            private int pointerId = -1;
            /** False while the keyboard is open: the input is held above it, so only sideways moves. */
            private boolean vertical;

            Drag(boolean resize) {
                this.resize = resize;
                this.slop = ViewConfiguration.get(content.getContext()).getScaledTouchSlop();
            }

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                try {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            pointerId = event.getPointerId(0);
                            downX = event.getRawX();
                            downY = event.getRawY();
                            startLeft = curLeft;
                            // From what is drawn: the input raised above the keyboard, the rows' room.
                            startBottom = drawnInputBottom;
                            startWidth = curWidth;
                            startHeight = Math.min(curMaxPanel, Math.max(panel.getHeight(),
                                    rowRoom + panel.getPaddingTop() + panel.getPaddingBottom()));
                            vertical = !imeWasShown && imeBottom() <= dp(80);
                            dragging = false;
                            return true;
                        case MotionEvent.ACTION_MOVE: {
                            // getRawX() is the first finger's (getRawX(int) needs API 29). It is the
                            // starting finger until that one lifts, which ends the drag below.
                            if (pointerId < 0 || event.getPointerId(0) != pointerId) return true;
                            float dx = event.getRawX() - downX;
                            float dy = event.getRawY() - downY;
                            if (!dragging && Math.hypot(dx, dy) < slop) return true;
                            dragging = true;
                            if (resize) {
                                // The grip is the box's top right corner: right widens, up heightens.
                                dragWidth = Math.round(startWidth + dx);
                                if (vertical) dragMaxPanel = Math.round(startHeight - dy);
                            } else {
                                dragLeft = Math.round(startLeft + dx);
                                if (vertical) dragInputBottom = Math.round(startBottom + dy);
                            }
                            place();
                            ScrollView list = appList.get();
                            if (showsRows() && list != null && list.isAttachedToWindow()) showRows(list);
                            return true;
                        }
                        case MotionEvent.ACTION_POINTER_UP:
                            // The starting finger lifted while another stays: end here, so the box
                            // does not jump to the other finger (review: multi-touch).
                            if (event.getPointerId(event.getActionIndex()) == pointerId) finish();
                            return true;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            finish();
                            return true;
                        default:
                            return true;
                    }
                } catch (Throwable ex) {
                    Utils.logException("Full screen chat: drag failure", ex);
                    dragging = false;
                    pointerId = -1;
                    clearOwn();
                    return false;
                }
            }

            private void finish() {
                if (pointerId < 0) return;
                if (dragging) saveLayout();
                dragging = false;
                pointerId = -1;
                clearOwn();
            }

            /** Only this drag's values: the other control may be dragged by another finger. */
            private void clearOwn() {
                if (resize) {
                    dragWidth = dragMaxPanel = NONE;
                } else {
                    dragLeft = dragInputBottom = NONE;
                }
            }
        }

        private void saveLayout() {
            int width = root.getWidth();
            int height = root.getHeight();
            SharedPreferences prefs = PatchSettings.prefs();
            if (prefs == null || width <= 0 || height <= 0) return;
            prefs.edit()
                    .putFloat(PREF_LEFT, curLeft / (float) width)
                    .putFloat(PREF_BOTTOM, (height - curInputBottom) / (float) height)
                    .putInt(PREF_WIDTH, Math.round(curWidth / density))
                    .putInt(PREF_HEIGHT, Math.round(curMaxPanel / density))
                    .apply();
            Utils.logDebug("Full screen chat: moved or resized, left " + curLeft + " input bottom "
                    + curInputBottom + " width " + curWidth + " max height " + curMaxPanel);
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }

        private boolean isInPictureInPicture() {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false;
            android.app.Activity activity = PlayerOverlay.activityOf(content.getContext());
            return activity != null && activity.isInPictureInPictureMode();
        }

        /** Our input follows the app's: disabled while the app does not take chat, with the app's hint. */
        private void syncState(EditText app) {
            boolean enabled = app.isEnabled();
            if (input.isEnabled() != enabled) {
                input.setEnabled(enabled);
                if (!enabled && input.hasFocus()) {
                    InputMethodManager imm = (InputMethodManager) input.getContext()
                            .getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
                    clearWithoutRefocus(input);
                }
            }
            CharSequence appHint = app.getHint();
            String hint = appHint == null ? "" : appHint.toString();
            if (!hint.equals(shownHint)) {
                shownHint = hint;
                input.setHint(hint);
            }
        }

        /**
         * The box where the user put it (default: bottom left), the input above the keyboard when it
         * is open, and as many rows as fit the box's height.
         */
        private void place() {
            int width = root.getWidth();
            int height = root.getHeight();
            int[] layerAt = new int[2];
            layer.getLocationInWindow(layerAt);
            int inputHeight = input.getHeight() > 0 ? input.getHeight() : dp(40);
            int headerHeight = header.getHeight() > 0 ? header.getHeight() : dp(28);

            // Width: at most 360dp by default; on a tablet 36% of the width runs into the video's
            // subtitles (chat-overlay-tab-1).
            int storedWidth = prefInt(PREF_WIDTH);
            int boxWidth = dragWidth != NONE ? dragWidth
                    : storedWidth > 0 ? dp(storedWidth) : Math.min(Math.round(width * 0.36f), dp(360));
            boxWidth = clamp(boxWidth, dp(MIN_WIDTH_DP), Math.max(dp(MIN_WIDTH_DP), Math.round(width * 0.8f)));
            float leftFraction = prefFloat(PREF_LEFT);
            int left = dragLeft != NONE ? dragLeft : leftFraction >= 0 ? Math.round(leftFraction * width) : dp(16);
            left = clamp(left, 0, Math.max(0, width - boxWidth));
            float bottomFraction = prefFloat(PREF_BOTTOM);
            int userBottom = dragInputBottom != NONE ? dragInputBottom
                    : bottomFraction >= 0 ? height - Math.round(bottomFraction * height) : height - dp(BOTTOM_RESERVE_DP);
            // The smallest shown box above the input: gap, rows' padding, margin, bar, and a top margin.
            int minAbove = headerHeight + dp(6) + dp(2) + dp(4) + panel.getPaddingTop() + panel.getPaddingBottom();
            // A very short window (split screen) cannot keep both rows free: the bottom one (exit full
            // screen) is kept, the top margin shrinks.
            int topReserve = height - dp(BOTTOM_RESERVE_DP) >= dp(TOP_RESERVE_DP) + inputHeight + minAbove
                    ? dp(TOP_RESERVE_DP) : dp(8);
            userBottom = clamp(userBottom, topReserve + inputHeight + minAbove,
                    Math.max(topReserve + inputHeight + minAbove, height - dp(BOTTOM_RESERVE_DP)));
            int storedHeight = prefInt(PREF_HEIGHT);
            int maxPanel = dragMaxPanel != NONE ? dragMaxPanel
                    : storedHeight > 0 ? dp(storedHeight) : Math.round(height * 0.45f);
            maxPanel = clamp(maxPanel, dp(40), Math.max(dp(40), Math.round(height * 0.85f)));
            curLeft = left;
            curInputBottom = userBottom;
            curWidth = boxWidth;
            curMaxPanel = maxPanel;

            int ime = imeBottom();
            // Window coordinates: above the keyboard, and inside the layer when the window was
            // resized for the keyboard (then the inset and the resize must not add up).
            int layerBottom = layerAt[1] + (layer.getHeight() > 0 ? layer.getHeight() : height);
            int inputBottom = Math.min(userBottom, Math.min(layerBottom, height - ime) - dp(8));
            // Keep the input and the bar on screen even when little is left above the keyboard.
            inputBottom = Math.max(inputBottom, inputHeight + minAbove);
            drawnInputBottom = inputBottom;
            int inputTop = inputBottom - inputHeight - layerAt[1];
            boolean imeShown = ime > dp(80);
            if (imeWasShown && !imeShown && input.hasFocus()) clearWithoutRefocus(input);
            imeWasShown = imeShown && input.hasFocus();

            setWidth(input, boxWidth);
            input.setTranslationX(left - layerAt[0]);
            input.setTranslationY(inputTop);

            int boxBottom = inputTop - dp(6);
            setWidth(box, boxWidth);
            // Below the controller's top row; while the keyboard is open (little room) up to the window top.
            int topLimit = imeShown ? dp(8) : topReserve;
            int free = boxBottom - headerHeight - dp(2) - (topLimit - layerAt[1]);
            if (dragMaxPanel != NONE) {
                // A resize stops where the room ends: no hidden growth that shows up later.
                maxPanel = Math.min(maxPanel, Math.max(dp(40), free));
                curMaxPanel = maxPanel;
            }
            rowRoom = Math.max(0, Math.min(free, maxPanel) - panel.getPaddingTop() - panel.getPaddingBottom());
            rowWidth = Math.max(1, boxWidth - panel.getPaddingLeft() - panel.getPaddingRight());
            box.setTranslationX(left - layerAt[0]);
            int layerHeight = layer.getHeight() > 0 ? layer.getHeight() : height;
            setBottomMargin(box, Math.max(0, layerHeight - boxBottom));
        }

        private void setBottomMargin(View view, int margin) {
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
            if (params.bottomMargin != margin) {
                params.bottomMargin = margin;
                view.setLayoutParams(params);
            }
        }

        private void setWidth(View view, int width) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params.width != width) {
                params.width = width;
                view.setLayoutParams(params);
            }
        }

        private int imeBottom() {
            WindowInsets insets = root.getRootWindowInsets();
            if (insets == null) return 0;
            if (Build.VERSION.SDK_INT >= 30) return insets.getInsets(WindowInsets.Type.ime()).bottom;
            // API 24-29 (3.124.0): the system window inset includes the keyboard.
            return insets.getSystemWindowInsetBottom();
        }

        // ---- the app's chat ----

        private EditText findAppInput() {
            EditText cached = appInput.get();
            if (cached != null && cached.isAttachedToWindow() && cached.getRootView() == root) return cached;
            long now = android.os.SystemClock.uptimeMillis();
            if (cached == null && inputSearchedAt != 0 && now - inputSearchedAt < SEARCH_AGAIN_MS) return null;
            inputSearchedAt = now;
            EditText found = findInput(root);
            appInput = new WeakReference<>(found);
            appList = new WeakReference<>(null);
            if (found != null) Utils.logDebug("Full screen chat: found the app's chat input");
            return found;
        }

        private EditText findInput(View view) {
            if (view == layer) return null;
            if (view instanceof EditText) {
                CharSequence hint = ((EditText) view).getHint();
                CharSequence description = view.getContentDescription();
                if ((hint != null && hint.toString().contains(HINT_WORD))
                        || (description != null && description.toString().contains(HINT_WORD))) {
                    return (EditText) view;
                }
                return null;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    EditText found = findInput(group.getChildAt(i));
                    if (found != null) return found;
                }
            }
            return null;
        }

        /** The nearest ScrollView in the ancestors' subtrees of the app's input. */
        private ScrollView findAppList(EditText app) {
            ScrollView cached = appList.get();
            if (cached != null && cached.isAttachedToWindow()) return cached;
            long now = android.os.SystemClock.uptimeMillis();
            if (listSearchedAt != 0 && now - listSearchedAt < SEARCH_AGAIN_MS) return null;
            listSearchedAt = now;
            // At the nearest ancestor level that has any, the ScrollView with the most rows.
            ScrollView found = null;
            View child = app;
            for (int level = 0; level < 12 && found == null; level++) {
                if (!(child.getParent() instanceof ViewGroup)) break;
                ViewGroup parent = (ViewGroup) child.getParent();
                List<ScrollView> candidates = new ArrayList<>();
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View sibling = parent.getChildAt(i);
                    if (sibling != child) collectScrollViews(sibling, candidates);
                }
                for (ScrollView candidate : candidates) {
                    if (found == null || score(candidate) > score(found)) found = candidate;
                }
                child = parent;
            }
            // A list without rows yet may be the wrong one: search again later.
            if (found != null && rowCount(found) > 0) {
                appList = new WeakReference<>(found);
                Utils.logDebug("Full screen chat: found the app's chat list");
            }
            return found;
        }

        private void collectScrollViews(View view, List<ScrollView> out) {
            if (view == layer) return;
            if (view instanceof ScrollView) {
                out.add((ScrollView) view);
                return;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) collectScrollViews(group.getChildAt(i), out);
            }
        }

        /** The chat list is the inverted one; among equals, the one with the most rows. */
        private static long score(ScrollView list) {
            boolean inverted = list.getChildCount() > 0 && isFlipped(list.getChildAt(0));
            return (inverted ? 1L << 32 : 0L) + rowCount(list);
        }

        private static int rowCount(ScrollView list) {
            if (list.getChildCount() == 0 || !(list.getChildAt(0) instanceof ViewGroup)) return 0;
            return ((ViewGroup) list.getChildAt(0)).getChildCount();
        }

        /** Shows the newest rows (lowest on the list) of the app's chat list. */
        private void showRows(ScrollView list) {
            List<View> found = new ArrayList<>();
            if (list != null && list.getChildCount() > 0 && list.getChildAt(0) instanceof ViewGroup) {
                ViewGroup items = (ViewGroup) list.getChildAt(0);
                for (int i = 0; i < items.getChildCount(); i++) {
                    View item = items.getChildAt(i);
                    if (item.getVisibility() == View.VISIBLE && item.getHeight() > 0) found.add(item);
                }
                Collections.sort(found, (a, b) -> Integer.compare(a.getTop(), b.getTop()));
                // An inverted list (RN `inverted`: scaleY -1) has its newest row at the top of its
                // content, drawn at the bottom (chat-overlay-2 D6). Order the rows oldest first.
                boolean inverted = isFlipped(items);
                if (inverted) Collections.reverse(found);
                if (loggedInverted == null || loggedInverted != inverted) {
                    loggedInverted = inverted;
                    Utils.logDebug("Full screen chat: the app's list is " + (inverted ? "inverted" : "not inverted"));
                }
            }
            if (found.size() != loggedRowCount && (loggedRowCount <= 0 || found.isEmpty())) {
                loggedRowCount = found.size();
                Utils.logDebug("Full screen chat: " + found.size() + " rows in the app's list");
            }
            // The newest non-empty rows that fit the room (rows wrap to 2 lines), shown oldest first.
            List<CharSequence> texts = new ArrayList<>();
            int used = 0;
            int widthSpec = View.MeasureSpec.makeMeasureSpec(rowWidth, View.MeasureSpec.EXACTLY);
            int heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            for (int i = found.size() - 1; i >= 0 && texts.size() < MAX_ROWS; i--) {
                CharSequence text = rowText(found.get(i));
                if (text.length() == 0) continue;
                probe.setText(text);
                probe.measure(widthSpec, heightSpec);
                used += probe.getMeasuredHeight();
                if (used > rowRoom) break;
                texts.add(0, text);
            }
            int shown = 0;
            for (CharSequence text : texts) {
                TextView row = rows[shown];
                String key = text.toString();
                if (!key.equals(shownRows[shown])) {
                    shownRows[shown] = key;
                    row.setText(text);
                }
                if (row.getVisibility() != View.VISIBLE) row.setVisibility(View.VISIBLE);
                shown++;
            }
            for (int i = shown; i < MAX_ROWS; i++) {
                shownRows[i] = null;
                if (rows[i].getVisibility() != View.GONE) rows[i].setVisibility(View.GONE);
            }
            panel.setVisibility(shown > 0 ? View.VISIBLE : View.INVISIBLE);
        }

        /**
         * The texts of a row's TextViews, in order, keeping their spans (nickname colors) except dark
         * text colors made for the app's light page (chat-overlay-1 D3).
         */
        private static CharSequence rowText(View row) {
            SpannableStringBuilder out = new SpannableStringBuilder();
            appendTexts(row, out);
            for (ForegroundColorSpan span : out.getSpans(0, out.length(), ForegroundColorSpan.class)) {
                if (isDark(span.getForegroundColor())) out.removeSpan(span);
            }
            // The app's text sizes would override the row size setting (chat-ctrl-1 D1).
            for (android.text.style.AbsoluteSizeSpan span : out.getSpans(0, out.length(),
                    android.text.style.AbsoluteSizeSpan.class)) out.removeSpan(span);
            for (android.text.style.RelativeSizeSpan span : out.getSpans(0, out.length(),
                    android.text.style.RelativeSizeSpan.class)) out.removeSpan(span);
            // Inline views (ReplacementSpan: badge icons, the gap after the nickname) draw nothing here.
            // Each becomes one space, so a leading badge leaves no indent (chat-overlay-3 D5) and the
            // nickname keeps its gap to the message (chat-overlay-4 D9).
            android.text.style.ReplacementSpan[] images =
                    out.getSpans(0, out.length(), android.text.style.ReplacementSpan.class);
            java.util.Arrays.sort(images, (a, b) -> Integer.compare(out.getSpanStart(b), out.getSpanStart(a)));
            for (android.text.style.ReplacementSpan image : images) {
                int start = out.getSpanStart(image);
                int end = out.getSpanEnd(image);
                out.removeSpan(image);
                if (start >= 0 && end > start) out.replace(start, end, " ");
            }
            int lead = 0;
            while (lead < out.length() && isBlank(out.charAt(lead))) lead++;
            if (lead > 0) out.delete(0, lead);
            return out;
        }

        private static boolean isBlankText(CharSequence text) {
            if (text instanceof android.text.Spanned && ((android.text.Spanned) text).getSpans(0, text.length(),
                    android.text.style.ReplacementSpan.class).length > 0) {
                // Only an image: nothing to show. Text with an image keeps its text.
                for (int i = 0; i < text.length(); i++) {
                    if (!isBlank(text.charAt(i)) && ((android.text.Spanned) text).getSpans(i, i + 1,
                            android.text.style.ReplacementSpan.class).length == 0) return false;
                }
                return true;
            }
            for (int i = 0; i < text.length(); i++) if (!isBlank(text.charAt(i))) return false;
            return true;
        }

        private static boolean isBlank(char c) {
            return Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '\uFFFC' || c == '\u200B';
        }

        /** Whether the view is drawn upside down by itself or a near ancestor (an odd number of flips). */
        private static boolean isFlipped(View view) {
            boolean flipped = false;
            View current = view;
            for (int level = 0; level < 5 && current != null; level++) {
                if (current.getScaleY() < 0) flipped = !flipped;
                current = current.getParent() instanceof View ? (View) current.getParent() : null;
            }
            return flipped;
        }

        /** Grey-to-black text colors made for the light page; colored nicknames are kept (chat-overlay-3 D7). */
        private static boolean isDark(int color) {
            int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
            int spread = Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b));
            double luminance = 0.299 * r + 0.587 * g + 0.114 * b;
            return spread < 48 && luminance < 150;
        }

        private static void appendTexts(View view, SpannableStringBuilder out) {
            if (view.getVisibility() != View.VISIBLE) return;
            if (view instanceof TextView) {
                CharSequence text = ((TextView) view).getText();
                if (text != null && !isBlankText(text)) {
                    if (out.length() > 0) out.append("  ");
                    out.append(text);
                }
                return;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) appendTexts(group.getChildAt(i), out);
            }
        }

        /** Copies our text into the app's chat input. JS reads it from there; sending is {@link #send()}. */
        private void forward(String text) {
            EditText app = findAppInput();
            if (app == null) {
                Utils.logDebug("Full screen chat: no app input to forward to");
                return;
            }
            if (!app.isEnabled()) {
                Utils.logDebug("Full screen chat: the app does not take chat now, not forwarded");
                return;
            }
            String clean = text.replace('\r', ' ').replace('\n', ' ');
            if (!clean.contentEquals(app.getText())) {
                app.setText(clean);
                app.setSelection(app.getText().length());
            }
            // The app may have changed it (length limit): show what it holds.
            if (!app.getText().toString().contentEquals(input.getText())) syncFromApp(app);
            Utils.logDebug("Full screen chat: forwarded " + text.length() + " chars, app input has "
                    + app.getText().length());
        }

        /** Shows what the app's input already holds (typed on the portrait page, or cleared by JS). */
        private long sentAt;

        /**
         * Sends what was typed the way the app does on its own keyboard's send key: the app's chat
         * input (holding our text) gets the editor action, and the app's composer sends it
         * (onSubmitEditing, the same handler as its send button), with all of the app's checks
         * (login, block, cooldown, words, length). No request of our own.
         */
        private void send() {
            try {
                long now = android.os.SystemClock.uptimeMillis();
                if (now - sentAt < SEND_GAP_MS) return;
                String text = input.getText().toString().trim();
                EditText app = findAppInput();
                if (text.isEmpty() || app == null || !app.isEnabled()
                        || layer.getVisibility() != View.VISIBLE) {
                    Utils.logDebug("Full screen chat: nothing to send");
                    return;
                }
                forward(input.getText().toString());
                if (!app.getText().toString().trim().equals(text)) {
                    Utils.logDebug("Full screen chat: the app's input differs, not sent");
                    return;
                }
                sentAt = now;
                app.onEditorAction(EditorInfo.IME_ACTION_SEND);
                Utils.logDebug("Full screen chat: sent through the app's input (" + text.length() + " chars)");
                // The app clears its input once the message is accepted; follow it.
                handler.postDelayed(() -> {
                    try {
                        EditText current = appInput.get();
                        if (current != null && current.getText().length() == 0) {
                            forwarding = true;
                            try {
                                input.setText("");
                            } finally {
                                forwarding = false;
                            }
                            Utils.logDebug("Full screen chat: the app cleared its input after sending");
                        }
                    } catch (Throwable ex) {
                        Utils.logException("Full screen chat: after send failure", ex);
                    }
                }, 800);
            } catch (Throwable ex) {
                Utils.logException("Full screen chat: send failure", ex);
            }
        }

        private void syncFromApp(EditText app) {
            CharSequence text = app.getText();
            if (text == null || text.toString().contentEquals(input.getText())) return;
            forwarding = true;
            try {
                input.setText(text.toString());
                input.setSelection(input.getText().length());
            } finally {
                forwarding = false;
            }
        }
    }

    /** A speech bubble with three dots. */
    private static final class ChatIcon extends RoundIcon {
        private final RectF bubble = new RectF();
        private final android.graphics.Path tail = new android.graphics.Path();

        ChatIcon(float density) {
            super(density);
        }

        @Override
        protected void drawGlyph(Canvas canvas, float cx, float cy) {
            float d = density;
            color(0xFFFFFFFF);
            bubble.set(cx - 10 * d, cy - 9 * d, cx + 10 * d, cy + 5 * d);
            canvas.drawRoundRect(bubble, 4 * d, 4 * d, paint);
            tail.reset();
            tail.moveTo(cx - 6 * d, cy + 4 * d);
            tail.lineTo(cx - 6 * d, cy + 10 * d);
            tail.lineTo(cx, cy + 4 * d);
            tail.close();
            canvas.drawPath(tail, paint);
            color(0xFF333333);
            for (int i = -1; i <= 1; i++) canvas.drawCircle(cx + i * 5 * d, cy - 2 * d, 1.5f * d, paint);
        }
    }
}
