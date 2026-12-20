package app.ayufa.extension.twitch;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Adds a stock-styled white reload button right beside the speaker (mute/unmute) button
 * on both Live streams (bottom_player_overlay_controls) and VODs (bottom_player_control_overlay_widget),
 * without ever disturbing settings_button's top-right container.
 */
@SuppressWarnings("unused")
public final class TwitchReloadButton {
    private static final String RELOAD_TAG = "ayufa_twitch_reload_btn";

    private static final String[] SPEAKER_ID_CANDIDATES = {
            "mute_button", "player_mute_button", "audio_button",
            "volume_button", "sound_button", "mute_unmute_button"
    };

    private static final String[] SPEAKER_NAME_KEYWORDS = {
            "mute", "audio", "volume", "sound", "speaker"
    };

    private static final String[] SPEAKER_DESC_KEYWORDS = {
            "ミュート", "消音", "音声", "音量", "mute", "unmute", "audio", "sound", "volume"
    };

    private static final String[] SETTINGS_OVERLAY_IDS = {
            "stream_settings_container",
            "multi_option_settings",
            "view_mode_settings_compose"
    };

    private static final class AttachedPlayer {
        final WeakReference<View> view;
        final long order;

        AttachedPlayer(View view, long order) {
            this.view = new WeakReference<View>(view);
            this.order = order;
        }
    }

    private static final Map<Object, AttachedPlayer> PLAYER_VIEWS = new WeakHashMap<Object, AttachedPlayer>();
    private static long attachOrder = 0L;

    private TwitchReloadButton() {
    }

    /** Injection point: called when a native player presenter attaches its player view. */
    public static void playerView(Object presenter, View view) {
        if (presenter == null || view == null) return;
        synchronized (PLAYER_VIEWS) {
            PLAYER_VIEWS.put(presenter, new AttachedPlayer(view, ++attachOrder));
        }
        TwitchChatRoomState.onStreamOpened();
    }

    /**
     * Injection point: called when a bottom player controls bar looks up R.id.video_debug_info_button
     * (present right next to the speaker button in both live bottom_player_overlay_controls and
     * VOD bottom_player_control_overlay_widget).
     */
    public static void attachNearStatsButton(final View statsButton) {
        if (statsButton == null) return;
        try {
            observeViewForInstall(statsButton, false);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Injection point: called right after a live or VOD player overlay resolves its settings_button.
     */
    public static void attach(final View settingsButton) {
        if (settingsButton == null) return;
        try {
            TwitchStreamUi.registerSettingsButton(settingsButton);
            observeViewForInstall(settingsButton, true);
        } catch (Throwable ignored) {
        }
    }

    private static void observeViewForInstall(final View anchorView, final boolean isSettingsButton) {
        final ImageView[] btnHolder = new ImageView[1];
        final ViewGroup[] hostHolder = new ViewGroup[1];

        final ViewTreeObserver.OnPreDrawListener listener = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                try {
                    if (isSettingsButton) {
                        TwitchStreamUi.dismissChatModeTooltips(anchorView);
                    }
                    ensureAndSyncReloadButton(anchorView, btnHolder, hostHolder);
                } catch (Throwable ignored) {
                }
                return true;
            }
        };

        final View.OnAttachStateChangeListener attachListener = new View.OnAttachStateChangeListener() {
            private ViewTreeObserver attachedVto;

            @Override
            public void onViewAttachedToWindow(View v) {
                detach();
                attachedVto = v.getViewTreeObserver();
                if (attachedVto.isAlive()) {
                    attachedVto.addOnPreDrawListener(listener);
                }
                v.post(new Runnable() {
                    @Override
                    public void run() {
                        listener.onPreDraw();
                    }
                });
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                detach();
            }

            private void detach() {
                if (attachedVto != null && attachedVto.isAlive()) {
                    attachedVto.removeOnPreDrawListener(listener);
                }
                attachedVto = null;
            }
        };
        anchorView.addOnAttachStateChangeListener(attachListener);

        if (anchorView.isAttachedToWindow()) {
            attachListener.onViewAttachedToWindow(anchorView);
        } else {
            anchorView.post(new Runnable() {
                @Override
                public void run() {
                    listener.onPreDraw();
                }
            });
        }
    }

    private static void ensureAndSyncReloadButton(View seed, ImageView[] btnHolder, ViewGroup[] hostHolder) {
        ViewGroup playerScope = findPlayerScopeContainer(seed);
        if (playerScope == null) return;

        // Check if a reload button already exists anywhere in this player scope (prevents duplicates).
        if (btnHolder[0] == null || !btnHolder[0].isAttachedToWindow()) {
            View existing = playerScope.findViewWithTag(RELOAD_TAG);
            if (existing instanceof ImageView) {
                btnHolder[0] = (ImageView) existing;
                ViewParent ep = existing.getParent();
                if (ep instanceof ViewGroup) {
                    hostHolder[0] = (ViewGroup) ep;
                }
            }
        }

        // First preference: insert natively into the horizontal LinearLayout bottom-right button row
        // right before the speaker (mute/unmute) button (or video_debug_info_button).
        if (btnHolder[0] == null) {
            View speaker = findSpeakerButton(playerScope, null, playerScope.getHeight());
            View statsBtn = findByIdName(playerScope, "video_debug_info_button");
            View rowMember = speaker != null ? speaker : statsBtn;
            if (rowMember != null && rowMember.getParent() instanceof LinearLayout) {
                LinearLayout row = (LinearLayout) rowMember.getParent();
                if (row.getOrientation() == LinearLayout.HORIZONTAL) {
                    ImageView created = createInlineReloadButton(seed.getContext(), row, speaker, statsBtn);
                    btnHolder[0] = created;
                    hostHolder[0] = row;
                }
            }
        }

        // Second preference (when bottom controls use ConstraintLayout / FrameLayout / RelativeLayout):
        // attach to a full-sized (>= 120dp x 120dp) non-LinearLayout player container that contains the speaker.
        if (btnHolder[0] == null) {
            ViewGroup fullOverlay = findMeasuredOverlayHost(seed, playerScope);
            if (fullOverlay != null) {
                ImageView created = createFloatingReloadButton(seed.getContext(), fullOverlay);
                btnHolder[0] = created;
                hostHolder[0] = fullOverlay;
            }
        }

        if (btnHolder[0] != null && hostHolder[0] != null) {
            if (hostHolder[0] instanceof LinearLayout) {
                syncInlineState(btnHolder[0], hostHolder[0], playerScope);
            } else {
                syncFloatingState(seed, playerScope, hostHolder[0], btnHolder[0]);
            }
        }
    }

    /**
     * Walks up from [seed] to the highest ViewGroup belonging to the video player area
     * (encompassing both player_control_overlay and its sibling bottom_player_overlay_controls on live streams),
     * stopping before leaving into full-screen containers that also hold live/VOD chat lists.
     */
    private static ViewGroup findPlayerScopeContainer(View seed) {
        ViewParent p = seed.getParent();
        ViewGroup best = null;
        int depth = 0;
        while (p instanceof ViewGroup && depth < 8) {
            ViewGroup g = (ViewGroup) p;
            if (containsChatViews(g)) {
                break;
            }
            best = g;
            int id = g.getId();
            if (id != View.NO_ID && id != 0) {
                try {
                    String name = g.getResources().getResourceEntryName(id);
                    if ("video_presenter_container".equals(name) || "player_container".equals(name)) {
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }
            p = g.getParent();
            depth++;
        }
        return best;
    }

    private static boolean containsChatViews(ViewGroup g) {
        return findByIdName(g, "chat_message_input_view_container") != null
                || findByIdName(g, "chat_header_container") != null
                || findByIdName(g, "chomments_header_title") != null;
    }

    private static ViewGroup findMeasuredOverlayHost(View seed, ViewGroup playerScope) {
        int minSize = dp(seed.getContext(), 120);
        ViewParent p = seed.getParent();
        int depth = 0;
        ViewGroup best = null;
        while (p instanceof ViewGroup && depth < 10) {
            ViewGroup g = (ViewGroup) p;
            String name = resourceEntryName(g);
            // Stop before leaving the player overlay layer. In particular, never attach directly
            // to video_presenter_container or theatre_root_container: bringToFront() there puts the
            // reload button above stream settings bottom sheets (which live in theatre_root_container).
            if (containsChatViews(g) || isOutsidePlayerOverlay(name)) {
                break;
            }
            if (!(g instanceof LinearLayout) && g.getWidth() >= minSize && g.getHeight() >= minSize) {
                best = g;
            }
            if (g == playerScope || "player_overlay_container".equals(name)
                    || "overlay_frame".equals(name) || "player_view_delegate".equals(name)) {
                break;
            }
            p = g.getParent();
            depth++;
        }
        if (best != null) return best;
        if (playerScope != null) {
            View overlayContainer = findByIdName(playerScope, "player_overlay_container");
            if (overlayContainer instanceof ViewGroup) {
                ViewGroup container = (ViewGroup) overlayContainer;
                if (container.getWidth() >= minSize && container.getHeight() >= minSize) {
                    return container;
                }
            }
        }
        return null;
    }

    private static boolean isOutsidePlayerOverlay(String name) {
        return "video_presenter_container".equals(name)
                || "draggable_layout".equals(name)
                || "draggable_container".equals(name)
                || "theatre_root_container".equals(name)
                || "fullscreen_layout".equals(name);
    }

    private static String resourceEntryName(View view) {
        int id = view.getId();
        if (id == View.NO_ID || id == 0) return null;
        try {
            return view.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ImageView createBaseReloadImageView(Context ctx) {
        final ImageView reloadBtn = new ImageView(ctx);
        reloadBtn.setTag(RELOAD_TAG);
        reloadBtn.setImageDrawable(new StockReloadIconDrawable(ctx));
        reloadBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        reloadBtn.setContentDescription(TwitchI18n.t(TwitchI18n.ACTION_RELOAD_STREAM));
        reloadBtn.setClickable(true);
        reloadBtn.setFocusable(true);

        TypedValue outValue = new TypedValue();
        if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true)) {
            reloadBtn.setBackgroundResource(outValue.resourceId);
        }

        int pad = dp(ctx, 8);
        reloadBtn.setPadding(pad, pad, pad, pad);

        reloadBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!TwitchSettings.isReloadButtonEnabled()) return;
                triggerReload(v);
            }
        });
        reloadBtn.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (!TwitchSettings.isReloadButtonEnabled()) return false;
                try {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    Toast.makeText(
                            v.getContext().getApplicationContext(),
                            TwitchSettingsUi.statusSummary(),
                            Toast.LENGTH_LONG
                    ).show();
                } catch (Throwable ignored) {
                }
                return true;
            }
        });
        return reloadBtn;
    }

    private static ImageView createInlineReloadButton(Context ctx, LinearLayout row, View speaker, View statsBtn) {
        ImageView reloadBtn = createBaseReloadImageView(ctx);
        View ref = speaker != null ? speaker : statsBtn;

        int w = dp(ctx, 40);
        int h = dp(ctx, 40);
        if (ref != null) {
            ViewGroup.LayoutParams refLp = ref.getLayoutParams();
            if (refLp != null) {
                if (refLp.width > 0) w = refLp.width;
                else if (ref.getWidth() > 0) w = ref.getWidth();
                if (refLp.height > 0) h = refLp.height;
                else if (ref.getHeight() > 0) h = ref.getHeight();
            }
            if (ref.getPaddingLeft() > 0 || ref.getPaddingTop() > 0) {
                reloadBtn.setPadding(
                        ref.getPaddingLeft(),
                        ref.getPaddingTop(),
                        ref.getPaddingRight(),
                        ref.getPaddingBottom()
                );
            }
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
        lp.gravity = Gravity.CENTER_VERTICAL;
        if (ref != null && ref.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) ref.getLayoutParams();
            lp.setMargins(mlp.leftMargin, mlp.topMargin, mlp.rightMargin, mlp.bottomMargin);
        }

        int insertIdx = -1;
        if (speaker != null && speaker.getParent() == row) {
            insertIdx = row.indexOfChild(speaker);
        } else if (statsBtn != null && statsBtn.getParent() == row) {
            insertIdx = row.indexOfChild(statsBtn);
        }
        if (insertIdx >= 0 && insertIdx <= row.getChildCount()) {
            row.addView(reloadBtn, insertIdx, lp);
        } else {
            row.addView(reloadBtn, 0, lp);
        }
        return reloadBtn;
    }

    private static ImageView createFloatingReloadButton(Context ctx, ViewGroup overlay) {
        ImageView reloadBtn = createBaseReloadImageView(ctx);
        int size = dp(ctx, 40);
        overlay.addView(reloadBtn, new ViewGroup.LayoutParams(size, size));
        reloadBtn.bringToFront();
        return reloadBtn;
    }

    private static void syncInlineState(ImageView reloadBtn, ViewGroup row, ViewGroup playerScope) {
        boolean enabled = TwitchSettings.isReloadButtonEnabled() && !isSettingsOverlayOpen(row);
        int desired = enabled ? View.VISIBLE : View.GONE;
        if (reloadBtn.getVisibility() != desired) {
            reloadBtn.setVisibility(desired);
        }
        if (!enabled) return;

        // Match speaker dimensions if speaker was 0x0 during initial inflation and measured later.
        View speaker = findSpeakerButton(row, reloadBtn, playerScope.getHeight());
        if (speaker != null && speaker.getWidth() > 0 && speaker.getHeight() > 0) {
            ViewGroup.LayoutParams lp = reloadBtn.getLayoutParams();
            if (lp != null && (lp.width != speaker.getWidth() || lp.height != speaker.getHeight())) {
                lp.width = speaker.getWidth();
                lp.height = speaker.getHeight();
                reloadBtn.setLayoutParams(lp);
            }
        }
    }

    private static void syncFloatingState(View seed, ViewGroup playerScope, ViewGroup overlay, ImageView reloadBtn) {
        boolean enabled = TwitchSettings.isReloadButtonEnabled();
        int overlayW = overlay.getWidth();
        int overlayH = overlay.getHeight();
        if (overlayW <= 0 || overlayH <= 0) {
            if (reloadBtn.getVisibility() != View.GONE) reloadBtn.setVisibility(View.GONE);
            return;
        }

        View speaker = findSpeakerButton(playerScope, reloadBtn, playerScope.getHeight());
        View controlRef = speaker != null ? speaker : seed;
        boolean controlsShown = controlRef.isShown()
                && controlRef.getVisibility() == View.VISIBLE
                && effectiveAlpha(controlRef, overlay) > 0.03f;

        boolean settingsOpen = isSettingsOverlayOpen(seed);
        int desiredVis = (enabled && controlsShown && !settingsOpen) ? View.VISIBLE : View.GONE;
        if (reloadBtn.getVisibility() != desiredVis) {
            reloadBtn.setVisibility(desiredVis);
        }
        if (desiredVis != View.VISIBLE) return;

        reloadBtn.setAlpha(effectiveAlpha(controlRef, overlay));

        Context ctx = reloadBtn.getContext();
        int gap = dp(ctx, 4);

        View anchor = speaker != null ? speaker : findBottomRightControl(playerScope, reloadBtn, overlayW, overlayH);
        int btnW = (anchor != null && anchor.getWidth() > 0) ? anchor.getWidth() : dp(ctx, 40);
        int btnH = (anchor != null && anchor.getHeight() > 0) ? anchor.getHeight() : dp(ctx, 40);

        ViewGroup.LayoutParams lp = reloadBtn.getLayoutParams();
        if (lp != null && (lp.width != btnW || lp.height != btnH)) {
            lp.width = btnW;
            lp.height = btnH;
            reloadBtn.setLayoutParams(lp);
        }

        if (anchor != null) {
            int[] overlayLoc = new int[2];
            int[] anchorLoc = new int[2];
            overlay.getLocationInWindow(overlayLoc);
            anchor.getLocationInWindow(anchorLoc);
            int anchorLeft = anchorLoc[0] - overlayLoc[0];
            int anchorTop = anchorLoc[1] - overlayLoc[1];
            float targetX = Math.max(dp(ctx, 8), anchorLeft - btnW - gap);
            float targetY = anchorTop + (anchor.getHeight() - btnH) / 2f;
            reloadBtn.setX(targetX);
            reloadBtn.setY(targetY);
        } else {
            reloadBtn.setX(overlayW - btnW - dp(ctx, 56));
            reloadBtn.setY(overlayH - btnH - dp(ctx, 12));
        }
    }

    private static boolean isSettingsOverlayOpen(View anchor) {
        if (anchor == null) return false;
        try {
            View root = anchor.getRootView();
            if (root == null) return false;
            String pkg = root.getContext().getPackageName();
            for (String name : SETTINGS_OVERLAY_IDS) {
                int id = root.getResources().getIdentifier(name, "id", pkg);
                if (id == 0) continue;
                View overlay = root.findViewById(id);
                if (overlay != null && overlay.getVisibility() == View.VISIBLE && overlay.isShown()) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static float effectiveAlpha(View v, View stopAt) {
        float alpha = 1f;
        View cur = v;
        int depth = 0;
        while (cur != null && cur != stopAt && depth < 6) {
            alpha *= cur.getAlpha();
            ViewParent p = cur.getParent();
            cur = (p instanceof View) ? (View) p : null;
            depth++;
        }
        return alpha;
    }

    private static View findByIdName(View root, String entryName) {
        if (root == null) return null;
        try {
            int id = root.getResources().getIdentifier(entryName, "id", root.getContext().getPackageName());
            return id != 0 ? root.findViewById(id) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static View findSpeakerButton(ViewGroup scope, View ignore, int scopeH) {
        String pkg = scope.getContext().getPackageName();
        for (String name : SPEAKER_ID_CANDIDATES) {
            try {
                int id = scope.getResources().getIdentifier(name, "id", pkg);
                if (id != 0) {
                    View v = scope.findViewById(id);
                    if (v != null && v != ignore) {
                        return v;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        // Also check siblings of video_debug_info_button, which always sits right beside Mute/Unmute!
        View statsBtn = findByIdName(scope, "video_debug_info_button");
        if (statsBtn != null && statsBtn.getParent() instanceof ViewGroup) {
            ViewGroup bar = (ViewGroup) statsBtn.getParent();
            for (int i = 0; i < bar.getChildCount(); i++) {
                View sibling = bar.getChildAt(i);
                if (sibling != ignore && sibling != statsBtn && sibling instanceof ImageView && looksLikeSpeaker(sibling)) {
                    return sibling;
                }
            }
        }
        int[] scopeLoc = new int[2];
        scope.getLocationInWindow(scopeLoc);
        return scanForSpeaker(scope, scopeLoc, ignore, scopeH);
    }

    private static View scanForSpeaker(ViewGroup group, int[] scopeLoc, View ignore, int scopeH) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == ignore) continue;
            if (child instanceof ImageView && (child.isClickable() || child.getContentDescription() != null)) {
                if (looksLikeSpeaker(child)) {
                    if (scopeH <= 0 || child.getHeight() <= 0) return child;
                    int[] loc = new int[2];
                    child.getLocationInWindow(loc);
                    int top = loc[1] - scopeLoc[1];
                    if (top >= scopeH * 0.40f) {
                        return child;
                    }
                }
            } else if (child instanceof ViewGroup) {
                View found = scanForSpeaker((ViewGroup) child, scopeLoc, ignore, scopeH);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean looksLikeSpeaker(View v) {
        int id = v.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                String entry = v.getResources().getResourceEntryName(id);
                if (entry != null) {
                    String lower = entry.toLowerCase(Locale.ROOT);
                    for (String kw : SPEAKER_NAME_KEYWORDS) {
                        if (lower.contains(kw)) return true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        CharSequence desc = v.getContentDescription();
        if (desc != null) {
            String lower = desc.toString().toLowerCase(Locale.ROOT);
            for (String kw : SPEAKER_DESC_KEYWORDS) {
                if (lower.contains(kw)) return true;
            }
        }
        return false;
    }

    private static View findBottomRightControl(ViewGroup scope, View ignore, int overlayW, int overlayH) {
        int[] scopeLoc = new int[2];
        scope.getLocationInWindow(scopeLoc);
        return scanBottomRight(scope, scopeLoc, ignore, overlayW, overlayH, null, -1);
    }

    private static View scanBottomRight(ViewGroup group, int[] scopeLoc, View ignore, int overlayW, int overlayH, View best, int bestLeft) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == ignore || !child.isShown() || child.getWidth() <= 0 || child.getHeight() <= 0) continue;
            if (child instanceof ImageView && child.isClickable()) {
                int[] loc = new int[2];
                child.getLocationInWindow(loc);
                int left = loc[0] - scopeLoc[0];
                int top = loc[1] - scopeLoc[1];
                if (left >= overlayW * 0.50f && top >= overlayH * 0.55f) {
                    if (best == null || left < bestLeft) {
                        best = child;
                        bestLeft = left;
                    }
                }
            } else if (child instanceof ViewGroup) {
                View candidate = scanBottomRight((ViewGroup) child, scopeLoc, ignore, overlayW, overlayH, best, bestLeft);
                if (candidate != best && candidate != null) {
                    int[] loc = new int[2];
                    candidate.getLocationInWindow(loc);
                    best = candidate;
                    bestLeft = loc[0] - scopeLoc[0];
                }
            }
        }
        return best;
    }

    private static void triggerReload(View button) {
        try {
            int[] loc = new int[2];
            button.getLocationOnScreen(loc);
            float cx = loc[0] + button.getWidth() / 2f;
            float cy = loc[1] + button.getHeight() / 2f;
            Object presenter = presenterAt(button, cx, cy);
            if (presenter == null) return;

            button.animate().cancel();
            button.setRotation(0f);
            button.animate().rotation(360f).setDuration(350L).start();
            button.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);

            retryPlayer(presenter, 0, true);
            Toast.makeText(
                    button.getContext().getApplicationContext(),
                    TwitchI18n.t(TwitchI18n.TOAST_RELOADING_STREAM),
                    Toast.LENGTH_SHORT
            ).show();
        } catch (Throwable ignored) {
        }
    }

    private static Object presenterAt(View anchor, float x, float y) {
        Object best = null;
        Object fallback = null;
        long bestOrder = -1L;
        long fallbackOrder = -1L;
        int[] loc = new int[2];
        synchronized (PLAYER_VIEWS) {
            for (Map.Entry<Object, AttachedPlayer> entry : PLAYER_VIEWS.entrySet()) {
                View view = entry.getValue().view.get();
                long order = entry.getValue().order;
                if (view == null || !view.isShown() || view.getWidth() <= 0) continue;
                if (anchor != null && view.getRootView() != anchor.getRootView()) continue;
                view.getLocationOnScreen(loc);
                boolean contains = x >= loc[0] && x < loc[0] + view.getWidth()
                        && y >= loc[1] && y < loc[1] + view.getHeight();
                if (contains && order > bestOrder) {
                    best = entry.getKey();
                    bestOrder = order;
                } else if (!contains && order > fallbackOrder) {
                    fallback = entry.getKey();
                    fallbackOrder = order;
                }
            }
        }
        return best != null ? best : fallback;
    }

    /** Replaced at patch time with the resolved player presenter Retry interface call. */
    private static void retryPlayer(Object presenter, Integer position, boolean newToken) {
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    private static final class StockReloadIconDrawable extends Drawable {
        private final Paint strokePaint;
        private final Paint fillPaint;
        private final float density;

        StockReloadIconDrawable(Context ctx) {
            this.density = ctx.getResources().getDisplayMetrics().density;
            this.strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.strokePaint.setColor(Color.WHITE);
            this.strokePaint.setStyle(Paint.Style.STROKE);
            this.strokePaint.setStrokeCap(Paint.Cap.ROUND);
            this.strokePaint.setStrokeJoin(Paint.Join.ROUND);

            this.fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.fillPaint.setColor(Color.WHITE);
            this.fillPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float size = Math.min(b.width(), b.height());
            if (size <= 0f) return;

            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float iconSize = Math.min(size, 22f * density);
            float radius = iconSize * 0.36f;
            float stroke = Math.max(2.0f * density, iconSize * 0.095f);
            strokePaint.setStrokeWidth(stroke);

            RectF oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);
            canvas.drawArc(oval, 45f, 270f, false, strokePaint);

            double rad = Math.toRadians(-45.0);
            float tipX = cx + (float) (radius * Math.cos(rad));
            float tipY = cy + (float) (radius * Math.sin(rad));
            float a = stroke * 1.9f;

            Path arrow = new Path();
            arrow.moveTo(tipX + a * 0.55f, tipY + a * 0.25f);
            arrow.lineTo(tipX + a * 0.45f, tipY - a * 0.85f);
            arrow.lineTo(tipX - a * 0.65f, tipY + a * 0.05f);
            arrow.close();
            canvas.drawPath(arrow, fillPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            fillPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            strokePaint.setColorFilter(colorFilter);
            fillPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
