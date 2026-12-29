package dev.materialtidal.extension.tidal.jam;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.materialtidal.extension.tidal.jam.JamModels.DiscoveredJam;
import dev.materialtidal.extension.tidal.jam.JamModels.JamParticipant;
import dev.materialtidal.extension.tidal.jam.JamModels.JamSessionState;
import dev.materialtidal.extension.tidal.jam.JamModels.JamTrack;
import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapes;
import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit;
import dev.materialtidal.extension.tidal.settings.PatchSettingsIcons;
import dev.materialtidal.extension.tidal.settings.PatchSettingsWidgets;
import dev.materialtidal.extension.tidal.settings.PatchSettingsWidgets.ExpressiveSwitchView;
import dev.materialtidal.extension.tidal.sheets.ExpressiveSheetsBridge;
import dev.materialtidal.extension.tidal.theme.ExpressiveBlurKit;
import dev.materialtidal.extension.tidal.theme.ExpressiveLoadingIndicatorDrawable;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;

/**
 * Material 3 Expressive Jam Session modal bottom sheet matching TIDAL's Song-Menüs &amp; PlayQueue sheets:
 * <ul>
 *     <li>Real blurred modal window with dark Monet-tinted sheet background and lighter elevated cards.</li>
 *     <li>Drag handle with velocity-tracked swipe-to-dismiss and spring slide-up entrance.</li>
 *     <li><b>Idle:</b> Start Jam hero with 8-cookie badge, in-place nearby Wi-Fi Jams with expressive
 *         loading indicator, dedicated 6-character segmented <i>Join with Code</i> card (with Paste
 *         chip and inline error recovery), and collapsible <i>Advanced</i> accordion for Join via
 *         Link / IP:Port / Relay URL and optional display name.</li>
 *     <li><b>Host:</b> Tonal header pills, expressive animated QR code hero with tap-to-copy check
 *         feedback, connected Copy/Share buttons, grouped M3 Expressive permission switches with
 *         morphing squircle icon badges, participant avatars with tonal role pills, and End Jam pill.
 *         (No queue list.)</li>
 *     <li><b>Guest (Variant B):</b> Enhanced Now Playing hero with in-place updates during Search,
 *         connected Queue/Search toggle with icons, queue rows with bottom-right avatar badges,
 *         empty-state Search CTA, pill search bar with clear button, and Leave Jam pill.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class JamBottomSheet {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> COVER_CACHE = new LruCache<>(40);
    private static final Map<String, List<WeakReference<ImageView>>> IN_FLIGHT_COVERS = new HashMap<>();
    private static final ExecutorService COVER_EXEC = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "JamSheetCover");
        t.setDaemon(true);
        return t;
    });

    private static final Interpolator SPRING_SPATIAL = new PathInterpolator(0.22f, 1.18f, 0.36f, 1.0f);
    private static final Interpolator EASE_STANDARD = new PathInterpolator(0.20f, 0.0f, 0.0f, 1.0f);
    private static final Interpolator DISMISS_ACCEL = new PathInterpolator(0.32f, 0.0f, 0.80f, 0.16f);

    private static WeakReference<Dialog> activeDialogRef = new WeakReference<>(null);

    private JamBottomSheet() {
    }

    public static void show(Activity activity) {
        showInternal(activity, null);
    }

    public static void showAndJoin(Activity activity, String rawDeepLink) {
        showInternal(activity, rawDeepLink);
    }

    private static void showInternal(Activity activity, String pendingJoinInput) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> showInternal(activity, pendingJoinInput));
            return;
        }
        Dialog existing = activeDialogRef.get();
        if (existing != null && existing.isShowing()) {
            try {
                existing.dismiss();
            } catch (Throwable ignored) {
            }
        }
        JamSessionManager.preloadTidalUserProfile();
        SheetController ctrl = new SheetController(activity);
        ctrl.open();
        if (pendingJoinInput != null && !pendingJoinInput.trim().isEmpty()) {
            String trimmed = pendingJoinInput.trim();
            ctrl.draftLink = trimmed;
            ctrl.setAdvancedExpanded(true, false, false);
            if (ctrl.linkInputView != null) {
                ctrl.linkInputView.setText(trimmed);
                ctrl.linkInputView.setSelection(trimmed.length());
            }
            ctrl.joinTarget(trimmed, "", BUSY_LINK);
        }
    }

    private static void loadCoverInto(ImageView target, String coverUuid) {
        String url = JamModels.coverUrl(coverUuid, 160);
        target.setTag(url);
        if (url.isEmpty()) {
            target.setImageDrawable(null);
            return;
        }
        Bitmap cached = COVER_CACHE.get(url);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }
        target.setImageDrawable(null);
        boolean start;
        synchronized (IN_FLIGHT_COVERS) {
            List<WeakReference<ImageView>> waiters = IN_FLIGHT_COVERS.get(url);
            if (waiters != null) {
                if (waiters.size() < 32) {
                    waiters.add(new WeakReference<>(target));
                }
                start = false;
            } else {
                waiters = new ArrayList<>(4);
                waiters.add(new WeakReference<>(target));
                IN_FLIGHT_COVERS.put(url, waiters);
                start = true;
            }
        }
        if (!start) {
            return;
        }
        COVER_EXEC.execute(() -> {
            Bitmap bmp = null;
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(4500);
                conn.setReadTimeout(4500);
                if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
                    try (InputStream in = conn.getInputStream()) {
                        bmp = BitmapFactory.decodeStream(in);
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
            List<WeakReference<ImageView>> toNotify;
            synchronized (IN_FLIGHT_COVERS) {
                toNotify = IN_FLIGHT_COVERS.remove(url);
            }
            if (bmp != null) {
                COVER_CACHE.put(url, bmp);
                final Bitmap ready = bmp;
                MAIN.post(() -> {
                    if (toNotify == null) return;
                    for (WeakReference<ImageView> ref : toNotify) {
                        ImageView iv = ref.get();
                        if (iv != null && url.equals(iv.getTag())) {
                            iv.setImageBitmap(ready);
                        }
                    }
                });
            }
        });
    }

    private static final class JamPalette {
        final boolean light;
        final int sheetBg;
        final int cardBg;
        final int surfaceHigh;
        final int surfaceHighest;
        final int onSurface;
        final int onSurfaceVar;
        final int primary;
        final int onPrimary;
        final int primaryContainer;
        final int onPrimaryContainer;
        final int secondaryContainer;
        final int onSecondaryContainer;
        final int tertiary;
        final int tertiaryContainer;
        final int onTertiaryContainer;
        final int outline;
        final int outlineVar;
        final int error;
        final int errorContainer;
        final int onErrorContainer;
        final PatchSettingsWidgets.Palette widgetPalette;

        JamPalette(Context ctx) {
            this.light = MaterialYouColorEngine.isLightMode(ctx);
            this.sheetBg = ExpressiveSheetsBridge.resolveSheetBackgroundColor(light);
            this.cardBg = ExpressiveSheetsBridge.resolveOptionCardColor(light);
            this.widgetPalette = new PatchSettingsWidgets.Palette(ctx);
            this.surfaceHigh = MaterialYouColorEngine.getSurfaceContainerHigh();
            this.surfaceHighest = MaterialYouColorEngine.getSurfaceContainerHighest();
            this.onSurface = MaterialYouColorEngine.getOnSurface();
            this.onSurfaceVar = MaterialYouColorEngine.getOnSurfaceVariant();
            this.primary = MaterialYouColorEngine.getPrimaryAccent();
            this.onPrimary = MaterialYouColorEngine.getOnPrimary();
            this.primaryContainer = MaterialYouColorEngine.getPrimaryContainer();
            this.onPrimaryContainer = MaterialYouColorEngine.getOnPrimaryContainer();
            this.secondaryContainer = MaterialYouColorEngine.getSecondaryContainer();
            this.onSecondaryContainer = MaterialYouColorEngine.getOnSecondaryContainer();
            this.tertiary = widgetPalette.tertiary;
            this.tertiaryContainer = widgetPalette.tertiaryContainer;
            this.onTertiaryContainer = widgetPalette.onTertiaryContainer;
            this.outline = widgetPalette.outline;
            this.outlineVar = widgetPalette.outlineVar;
            this.error = MaterialYouColorEngine.getError();
            this.errorContainer = MaterialYouColorEngine.getErrorContainer();
            this.onErrorContainer = MaterialYouColorEngine.getOnErrorContainer();
        }
    }

    /** Expressive M3 shape badge (e.g. 8-cookie or 4-clover) hosting a crisp vector icon. */
    private static final class ExpressiveShapeBadgeView extends FrameLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final ExpressiveCoverShapes.Scratch scratch = new ExpressiveCoverShapes.Scratch();
        private final int shapeIndex;
        private int badgeColor;
        private final ImageView iconView;

        ExpressiveShapeBadgeView(Context ctx, int shapeIndex, int badgeColor, Drawable icon, int iconSizePx) {
            super(ctx);
            setWillNotDraw(false);
            this.shapeIndex = shapeIndex;
            this.badgeColor = badgeColor;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(badgeColor);
            iconView = new ImageView(ctx);
            iconView.setImageDrawable(icon);
            iconView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            addView(iconView, new FrameLayout.LayoutParams(iconSizePx, iconSizePx, Gravity.CENTER));
        }

        void setBadgeColor(int color) {
            if (this.badgeColor != color) {
                this.badgeColor = color;
                paint.setColor(color);
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w > 0 && h > 0) {
                float r = Math.min(w, h) * 0.5f;
                ExpressiveCoverShapes.buildStaticShapePath(path, scratch, w * 0.5f, h * 0.5f, r, shapeIndex);
                canvas.drawPath(path, paint);
            }
            super.onDraw(canvas);
        }
    }

    private static final class TinyGlyphDrawable extends Drawable {
        static final int COPY = 1;
        static final int SHARE = 2;
        static final int PLAY = 3;
        static final int PAUSE = 4;
        static final int PREV = 5;
        static final int NEXT = 6;
        static final int PLUS = 7;
        static final int PLAY_NEXT = 8;
        static final int CLOSE = 9;
        static final int CHECK = 10;
        static final int CHEVRON_DOWN = 11;
        static final int LINK = 12;
        static final int PASTE = 13;

        private final int kind;
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rf = new RectF();
        private int color;
        private int alpha = 255;

        TinyGlyphDrawable(int kind, int color) {
            this.kind = kind;
            this.color = color;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(2.0f);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            fill.setStyle(Paint.Style.FILL);
        }

        void setColor(int color) {
            this.color = color;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            int col = withAlpha(color, Math.round(((color >>> 24) & 0xFF) * (alpha / 255f)));
            stroke.setColor(col);
            fill.setColor(col);
            float s = Math.min(b.width(), b.height()) / 24f;
            c.save();
            c.translate(b.left + (b.width() - 24f * s) * 0.5f, b.top + (b.height() - 24f * s) * 0.5f);
            c.scale(s, s);
            path.reset();
            stroke.setStrokeWidth(2.0f);
            switch (kind) {
                case COPY:
                    rf.set(8.5f, 8.5f, 19.5f, 19.5f);
                    c.drawRoundRect(rf, 2.2f, 2.2f, stroke);
                    path.moveTo(15.5f, 8.5f);
                    path.lineTo(15.5f, 6.2f);
                    path.quadTo(15.5f, 4.5f, 13.8f, 4.5f);
                    path.lineTo(6.2f, 4.5f);
                    path.quadTo(4.5f, 4.5f, 4.5f, 6.2f);
                    path.lineTo(4.5f, 13.8f);
                    path.quadTo(4.5f, 15.5f, 6.2f, 15.5f);
                    path.lineTo(8.5f, 15.5f);
                    c.drawPath(path, stroke);
                    break;
                case SHARE:
                    c.drawCircle(17.5f, 6.0f, 2.3f, stroke);
                    c.drawCircle(6.5f, 12.0f, 2.3f, stroke);
                    c.drawCircle(17.5f, 18.0f, 2.3f, stroke);
                    c.drawLine(8.6f, 10.9f, 15.4f, 7.1f, stroke);
                    c.drawLine(8.6f, 13.1f, 15.4f, 16.9f, stroke);
                    break;
                case PLAY:
                    path.moveTo(8f, 5.5f);
                    path.lineTo(18.5f, 12f);
                    path.lineTo(8f, 18.5f);
                    path.close();
                    c.drawPath(path, fill);
                    break;
                case PAUSE:
                    rf.set(6.5f, 5.5f, 10.5f, 18.5f);
                    c.drawRoundRect(rf, 1.4f, 1.4f, fill);
                    rf.set(13.5f, 5.5f, 17.5f, 18.5f);
                    c.drawRoundRect(rf, 1.4f, 1.4f, fill);
                    break;
                case PREV:
                    rf.set(5.5f, 6.0f, 7.8f, 18.0f);
                    c.drawRoundRect(rf, 1f, 1f, fill);
                    path.moveTo(18.2f, 6.2f);
                    path.lineTo(9.4f, 12f);
                    path.lineTo(18.2f, 17.8f);
                    path.close();
                    c.drawPath(path, fill);
                    break;
                case NEXT:
                    rf.set(16.2f, 6.0f, 18.5f, 18.0f);
                    c.drawRoundRect(rf, 1f, 1f, fill);
                    path.moveTo(5.8f, 6.2f);
                    path.lineTo(14.6f, 12f);
                    path.lineTo(5.8f, 17.8f);
                    path.close();
                    c.drawPath(path, fill);
                    break;
                case PLUS:
                    c.drawLine(12f, 5.5f, 12f, 18.5f, stroke);
                    c.drawLine(5.5f, 12f, 18.5f, 12f, stroke);
                    break;
                case PLAY_NEXT:
                    c.drawLine(4.5f, 7.5f, 14.5f, 7.5f, stroke);
                    c.drawLine(4.5f, 12.5f, 12.5f, 12.5f, stroke);
                    path.moveTo(15f, 11f);
                    path.lineTo(20f, 14.8f);
                    path.lineTo(15f, 18.6f);
                    path.close();
                    c.drawPath(path, fill);
                    break;
                case CLOSE:
                    c.drawLine(7f, 7f, 17f, 17f, stroke);
                    c.drawLine(17f, 7f, 7f, 17f, stroke);
                    break;
                case CHECK:
                    stroke.setStrokeWidth(2.4f);
                    path.moveTo(5.5f, 12.6f);
                    path.lineTo(9.8f, 17f);
                    path.lineTo(18.5f, 7.5f);
                    c.drawPath(path, stroke);
                    break;
                case CHEVRON_DOWN:
                    stroke.setStrokeWidth(2.2f);
                    path.moveTo(6.5f, 9.5f);
                    path.lineTo(12f, 15f);
                    path.lineTo(17.5f, 9.5f);
                    c.drawPath(path, stroke);
                    break;
                case LINK:
                    rf.set(3.2f, 8.6f, 11.4f, 15.4f);
                    c.drawRoundRect(rf, 3.4f, 3.4f, stroke);
                    rf.set(12.6f, 8.6f, 20.8f, 15.4f);
                    c.drawRoundRect(rf, 3.4f, 3.4f, stroke);
                    c.drawLine(8.8f, 12f, 15.2f, 12f, stroke);
                    break;
                case PASTE:
                    rf.set(6.0f, 5.2f, 18.0f, 19.6f);
                    c.drawRoundRect(rf, 2.2f, 2.2f, stroke);
                    rf.set(9.2f, 3.6f, 14.8f, 6.8f);
                    c.drawRoundRect(rf, 1.4f, 1.4f, stroke);
                    c.drawLine(9.2f, 11.2f, 14.8f, 11.2f, stroke);
                    c.drawLine(9.2f, 14.8f, 13.4f, 14.8f, stroke);
                    break;
            }
            c.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = Math.max(0, Math.min(255, alpha));
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            stroke.setColorFilter(colorFilter);
            fill.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static final int BUSY_NONE = 0;
    private static final int BUSY_START = 1;
    private static final int BUSY_CODE = 2;
    private static final int BUSY_LINK = 3;
    private static final int BUSY_NEARBY = 4;

    private static final class SheetController implements JamSessionManager.StateListener, JamLanDiscovery.DiscoveryListener {
        final Activity activity;
        final float density;
        final boolean de;
        final JamPalette pal;
        final Dialog dialog;

        FrameLayout outerRoot;
        LinearLayout sheet;
        View dragHandle;
        LinearLayout headerRow;
        TextView headerTitle;
        TextView headerSub;
        LinearLayout hostHeaderPills;
        TextView hostHeaderCodePill;
        TextView hostHeaderCountPill;
        TextView hostHeaderRelayPill;
        ScrollView scrollView;
        LinearLayout content;

        // Retained Idle-mode refs (so Wi-Fi beacons & busy/error states never wipe typed input)
        String draftCode = "";
        String draftLink = "";
        String draftName = "";
        boolean advancedExpanded;
        String inlineJoinError = "";
        String inlineLinkError = "";
        TextView nearbySectionLabel;
        LinearLayout nearbyContainer;
        String lastNearbySig = "";
        LinearLayout idleStartBtnWrap;
        TextView idleStartBtnLabel;
        ImageView idleStartSpinner;
        ExpressiveCodeInputView codeInputView;
        LinearLayout inlineCodeErrorView;
        TextView inlineCodeErrorText;
        LinearLayout idleJoinCodeBtnWrap;
        TextView idleJoinCodeBtnLabel;
        ImageView idleJoinCodeSpinner;
        LinearLayout advancedBody;
        ImageView advancedChevron;
        EditText linkInputView;
        LinearLayout inlineLinkErrorView;
        TextView inlineLinkErrorText;
        LinearLayout idleJoinLinkBtnWrap;
        TextView idleJoinLinkBtnLabel;
        ImageView idleJoinLinkSpinner;
        EditText nameInputView;

        // Retained Host views so state updates do NOT recreate QR or interrupt switch spring animations
        ExpressiveQrCodeView qrView;
        LinearLayout hostOfflineBanner;
        TextView roomCodeText;
        ImageView roomCodeCopyIcon;
        LinearLayout copyBtnWrap;
        ImageView copyBtnIcon;
        TextView copyBtnLabel;
        ExpressiveSwitchView swPlayback;
        ExpressiveSwitchView swPlayNext;
        ExpressiveSwitchView swQueueEdit;
        final FrameLayout[] permIconBadges = new FrameLayout[3];
        final PatchSettingsIcons.SettingsVectorDrawable[] permIconDrawables =
                new PatchSettingsIcons.SettingsVectorDrawable[3];
        TextView participantsSectionLabel;
        LinearLayout participantsContainer;
        Runnable pendingCodeReset;
        Runnable pendingCopyReset;

        // Retained Guest Now Playing views (so Search tab keeps EditText & keyboard on SSE updates)
        ImageView guestNpCover;
        TextView guestNpTitle;
        TextView guestNpArtist;
        TextView guestNpAddedByPill;
        ImageView guestNpPlayIcon;
        LinearLayout guestNpControls;

        // Transient state
        int guestTab = 0; // 0 = Queue, 1 = Search
        String lastSearchQuery = "";
        List<JamTrack> searchResults = new ArrayList<>();
        boolean searching;
        List<DiscoveredJam> nearbyJams = new ArrayList<>();
        String qrCachedUrl = "";
        boolean[][] qrCachedMatrix;
        boolean busy;
        int busySource = BUSY_NONE;
        boolean dismissing;
        int renderedMode = -1;
        long renderedRev = -1;
        int renderedGuestTab = -1;
        String lastParticipantsSig = "";
        Runnable pendingSearch;

        SheetController(Activity activity) {
            this.activity = activity;
            this.density = activity.getResources().getDisplayMetrics().density;
            this.de = "de".equals(Locale.getDefault().getLanguage());
            this.pal = new JamPalette(activity);
            String customOverride = JamConfig.getHostDisplayName();
            if (customOverride != null && !customOverride.isEmpty()) {
                this.draftName = customOverride;
            }
            this.dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar) {
                @Override
                public void onBackPressed() {
                    dismissAnimated();
                }
            };
        }

        void open() {
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);
            Context ctx = dialog.getContext();

            outerRoot = new FrameLayout(ctx);
            outerRoot.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            outerRoot.setBackgroundColor(Color.TRANSPARENT);
            outerRoot.setOnClickListener(v -> dismissAnimated());

            sheet = new LinearLayout(ctx);
            sheet.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            float topR = ExpressiveSheetsBridge.getSheetCornerRadiusDp() * density;
            sheet.setBackground(roundedTop(pal.sheetBg, topR));
            sheet.setElevation(12f * density);
            sheet.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    int w = view.getWidth();
                    int h = view.getHeight();
                    if (w > 0 && h > 0) {
                        outline.setRoundRect(0, 0, w, h + Math.round(topR) + 4, topR);
                    }
                }
            });
            sheet.setClipToOutline(true);
            sheet.setPadding(dp(16), dp(10), dp(16), dp(18));

            // Drag handle (centered pill expanding on drag)
            FrameLayout handleZone = new FrameLayout(ctx);
            dragHandle = new View(ctx);
            dragHandle.setBackground(rounded(withAlpha(pal.onSurfaceVar, 0x8A), 100f, false));
            FrameLayout.LayoutParams hLp = new FrameLayout.LayoutParams(
                    dp(ExpressiveSheetsBridge.getDragHandleWidthDp()),
                    dp(ExpressiveSheetsBridge.getDragHandleHeightDp()),
                    Gravity.CENTER
            );
            handleZone.addView(dragHandle, hLp);
            sheet.addView(handleZone, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(20)));

            // Clean M3 Expressive header
            headerRow = new LinearLayout(ctx);
            headerRow.setOrientation(LinearLayout.VERTICAL);
            headerRow.setPadding(dp(6), dp(4), dp(6), dp(14));

            headerTitle = new TextView(ctx);
            headerTitle.setText("Jam Session");
            headerTitle.setTextColor(pal.onSurface);
            headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
            headerTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            headerTitle.setLetterSpacing(-0.015f);
            headerTitle.setSingleLine(true);
            headerTitle.setEllipsize(TextUtils.TruncateAt.END);
            headerRow.addView(headerTitle);

            headerSub = new TextView(ctx);
            headerSub.setTextColor(pal.onSurfaceVar);
            headerSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            headerSub.setPadding(0, dp(2), 0, 0);
            headerSub.setSingleLine(true);
            headerSub.setEllipsize(TextUtils.TruncateAt.END);
            headerRow.addView(headerSub);

            // Tonal pill strip for Host mode header
            hostHeaderPills = new LinearLayout(ctx);
            hostHeaderPills.setOrientation(LinearLayout.HORIZONTAL);
            hostHeaderPills.setGravity(Gravity.CENTER_VERTICAL);
            hostHeaderPills.setPadding(0, dp(8), 0, 0);
            hostHeaderPills.setVisibility(View.GONE);

            hostHeaderCodePill = headerChip(ctx, pal.primaryContainer, pal.onPrimaryContainer);
            hostHeaderCountPill = headerChip(ctx, pal.surfaceHigh, pal.onSurface);
            hostHeaderRelayPill = headerChip(ctx, pal.surfaceHigh, pal.onSurfaceVar);

            LinearLayout.LayoutParams hcLp0 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hcLp0.setMarginEnd(dp(6));
            LinearLayout.LayoutParams hcLp1 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hcLp1.setMarginEnd(dp(6));
            hostHeaderPills.addView(hostHeaderCodePill, hcLp0);
            hostHeaderPills.addView(hostHeaderCountPill, hcLp1);
            hostHeaderPills.addView(hostHeaderRelayPill);
            headerRow.addView(hostHeaderPills);

            sheet.addView(headerRow);

            // Velocity-tracked drag-to-dismiss on drag handle & header zone
            View.OnTouchListener dragListener = createDragDismissListener();
            handleZone.setClickable(true);
            handleZone.setOnTouchListener(dragListener);
            headerRow.setClickable(true);
            headerRow.setOnTouchListener(dragListener);

            scrollView = new ScrollView(ctx);
            scrollView.setVerticalScrollBarEnabled(false);
            scrollView.setVerticalFadingEdgeEnabled(false);
            scrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
            content = new LinearLayout(ctx);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(0, dp(2), 0, dp(10));
            scrollView.addView(content);
            sheet.addView(scrollView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            android.util.DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int screenW = dm.widthPixels;
            int screenH = dm.heightPixels;
            int sheetW = (screenW / density >= 600f)
                    ? Math.min(dp(560), Math.max(dp(320), screenW - dp(48)))
                    : ViewGroup.LayoutParams.MATCH_PARENT;
            FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                    sheetW,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
            );
            outerRoot.addView(sheet, sheetLp);

            final int maxSheetH = Math.round(screenH * 0.88f);
            sheet.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                if (b - t > maxSheetH && scrollView != null) {
                    int chromeH = (headerRow.getHeight() + dp(38) + sheet.getPaddingBottom());
                    int targetScrollH = Math.max(dp(160), maxSheetH - chromeH);
                    ViewGroup.LayoutParams slp = scrollView.getLayoutParams();
                    if (slp != null && slp.height != targetScrollH) {
                        slp.height = targetScrollH;
                        scrollView.setLayoutParams(slp);
                    }
                }
            });

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                outerRoot.setOnApplyWindowInsetsListener((v, insets) -> {
                    int bot = insets.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.ime()).bottom;
                    sheet.setPadding(dp(16), dp(10), dp(16), dp(18) + bot);
                    return insets;
                });
            }

            dialog.setContentView(outerRoot);
            dialog.setOnKeyListener((d, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_BACK && event != null && event.getAction() == KeyEvent.ACTION_UP) {
                    dismissAnimated();
                    return true;
                }
                return false;
            });

            Window w = dialog.getWindow();
            if (w != null) {
                w.setWindowAnimations(0);
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
                w.setGravity(Gravity.BOTTOM);
                w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                w.setStatusBarColor(Color.TRANSPARENT);
                w.setNavigationBarColor(Color.TRANSPARENT);
                w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    w.setNavigationBarContrastEnforced(false);
                }
                ExpressiveBlurKit.applyWindowBackdropBlur(w, 22, 0, 0.56f, 0.42f, density);
                MaterialYouColorEngine.applySystemBarAppearance(w, pal.light);
                View decor = w.getDecorView();
                if (decor != null && Build.VERSION.SDK_INT >= 29) {
                    decor.setForceDarkAllowed(false);
                }
            }

            dialog.setOnDismissListener(d -> {
                JamSessionManager.removeListener(this);
                JamSessionManager.stopNearbyScan();
                if (pendingSearch != null) MAIN.removeCallbacks(pendingSearch);
                if (pendingCodeReset != null) MAIN.removeCallbacks(pendingCodeReset);
                if (pendingCopyReset != null) MAIN.removeCallbacks(pendingCopyReset);
                if (sheet != null) sheet.animate().cancel();
            });

            activeDialogRef = new WeakReference<>(dialog);
            JamSessionManager.addListener(this);
            if (!JamSessionManager.isSessionActive()) {
                nearbyJams = JamSessionManager.getNearbyJams();
                JamSessionManager.startNearbyScan(this);
            }
            render(true);

            boolean reduced = isReducedMotion(ctx);
            if (!reduced) {
                sheet.setTranslationY(dpf(180f));
                sheet.setAlpha(0.92f);
            }
            dialog.show();
            if (!reduced) {
                sheet.post(() -> {
                    if (!dismissing && dialog.isShowing()) {
                        sheet.animate()
                                .translationY(0f)
                                .alpha(1f)
                                .setDuration(360L)
                                .setInterpolator(SPRING_SPATIAL)
                                .start();
                    }
                });
            }
        }

        private TextView headerChip(Context ctx, int bg, int fg) {
            TextView tv = new TextView(ctx);
            tv.setTextColor(fg);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setPadding(dp(10), dp(4), dp(10), dp(4));
            tv.setSingleLine(true);
            tv.setBackground(rounded(bg, 100f, false));
            return tv;
        }

        private View.OnTouchListener createDragDismissListener() {
            final float slop = ViewConfiguration.get(activity).getScaledTouchSlop();
            return new View.OnTouchListener() {
                float startY;
                float lastDy;
                boolean dragging;
                VelocityTracker vt;

                @Override
                public boolean onTouch(View v, MotionEvent ev) {
                    if (dismissing) return true;
                    switch (ev.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            startY = ev.getRawY();
                            lastDy = 0f;
                            dragging = false;
                            if (vt != null) vt.recycle();
                            vt = VelocityTracker.obtain();
                            vt.addMovement(ev);
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            if (vt != null) vt.addMovement(ev);
                            float dy = ev.getRawY() - startY;
                            if (!dragging && Math.abs(dy) > slop) {
                                dragging = true;
                            }
                            if (dragging) {
                                if (dy >= 0f) {
                                    lastDy = dy;
                                    sheet.setTranslationY(dy);
                                    float prog = Math.min(1f, dy / dpf(140f));
                                    setHandleExpansion(prog);
                                } else {
                                    lastDy = 0f;
                                    sheet.setTranslationY(dy * 0.14f);
                                    setHandleExpansion(0f);
                                }
                            }
                            return true;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            float vy = 0f;
                            if (vt != null) {
                                vt.computeCurrentVelocity(1000);
                                vy = vt.getYVelocity();
                                vt.recycle();
                                vt = null;
                            }
                            setHandleExpansion(0f);
                            boolean flingDown = ev.getActionMasked() == MotionEvent.ACTION_UP
                                    && vy > dpf(850f) && lastDy > dpf(24f);
                            if (dragging && (lastDy > dpf(110f) || flingDown)) {
                                dismissAnimated();
                            } else if (dragging) {
                                sheet.animate()
                                        .translationY(0f)
                                        .setDuration(280L)
                                        .setInterpolator(SPRING_SPATIAL)
                                        .start();
                            }
                            dragging = false;
                            return true;
                        default:
                            return false;
                    }
                }
            };
        }

        private void setHandleExpansion(float prog) {
            if (dragHandle == null) return;
            ViewGroup.LayoutParams lp = dragHandle.getLayoutParams();
            if (lp != null) {
                float baseW = ExpressiveSheetsBridge.getDragHandleWidthDp();
                lp.width = dp(baseW + 16f * prog);
                dragHandle.setLayoutParams(lp);
            }
        }

        private void dismissAnimated() {
            if (dismissing || !dialog.isShowing()) return;
            dismissing = true;
            if (isReducedMotion(activity)) {
                try {
                    dialog.dismiss();
                } catch (Throwable ignored) {
                }
                return;
            }
            float targetY = sheet != null && sheet.getHeight() > 0 ? sheet.getHeight() * 0.95f : dpf(520f);
            sheet.animate().cancel();
            sheet.animate()
                    .translationY(targetY)
                    .alpha(0.35f)
                    .setDuration(210L)
                    .setInterpolator(DISMISS_ACCEL)
                    .withEndAction(() -> {
                        try {
                            dialog.dismiss();
                        } catch (Throwable ignored) {
                        }
                    })
                    .start();
        }

        @Override
        public void onJamStateChanged(JamSessionState state) {
            if (!dialog.isShowing() || dismissing) return;
            int newMode = JamSessionManager.getMode();
            if (newMode != renderedMode) {
                if (newMode == JamModels.MODE_IDLE) {
                    JamSessionManager.startNearbyScan(this);
                } else {
                    JamSessionManager.stopNearbyScan();
                }
            }
            render(false);
        }

        @Override
        public void onJamsUpdated(List<DiscoveredJam> jams) {
            MAIN.post(() -> {
                if (!dialog.isShowing() || dismissing || JamSessionManager.getMode() != JamModels.MODE_IDLE) return;
                nearbyJams = jams != null ? jams : new ArrayList<>();
                if (nearbyContainer != null && renderedMode == JamModels.MODE_IDLE) {
                    populateNearbyJamsInto(dialog.getContext(), nearbyContainer, nearbyJams);
                } else {
                    render(true);
                }
            });
        }

        private void render(boolean force) {
            int mode = JamSessionManager.getMode();
            JamSessionState st = JamSessionManager.getCurrentState();
            long rev = st != null ? st.revision : 0L;
            if (!force && mode == renderedMode && rev == renderedRev && guestTab == renderedGuestTab) {
                return;
            }

            boolean canPatchHostInPlace = !force
                    && mode == JamModels.MODE_HOST
                    && renderedMode == JamModels.MODE_HOST
                    && st != null
                    && qrView != null
                    && participantsContainer != null;

            boolean canPatchGuestSearchInPlace = !force
                    && mode == JamModels.MODE_GUEST
                    && renderedMode == JamModels.MODE_GUEST
                    && guestTab == 1
                    && renderedGuestTab == 1
                    && st != null
                    && guestNpTitle != null;

            renderedMode = mode;
            renderedRev = rev;
            renderedGuestTab = guestTab;

            Context ctx = dialog.getContext();

            if (mode == JamModels.MODE_HOST && st != null) {
                clearRetainedIdleRefs();
                clearRetainedGuestRefs();
                updateHostHeader(st);
                if (canPatchHostInPlace) {
                    patchHostViewInPlace(ctx, st);
                } else {
                    clearRetainedHostRefs();
                    content.removeAllViews();
                    resetScrollHeight();
                    buildHostView(ctx, st);
                }
            } else if (mode == JamModels.MODE_GUEST && st != null) {
                clearRetainedIdleRefs();
                clearRetainedHostRefs();
                updateGuestHeader(st);
                if (canPatchGuestSearchInPlace) {
                    patchGuestNowPlayingInPlace(st);
                } else {
                    clearRetainedGuestRefs();
                    content.removeAllViews();
                    resetScrollHeight();
                    buildGuestView(ctx, st);
                }
            } else {
                clearRetainedHostRefs();
                clearRetainedGuestRefs();
                clearRetainedIdleRefs();
                content.removeAllViews();
                resetScrollHeight();
                headerTitle.setText("Jam Session");
                headerSub.setVisibility(View.VISIBLE);
                hostHeaderPills.setVisibility(View.GONE);
                headerSub.setText(de
                        ? "Gemeinsam hören im WLAN oder per Code"
                        : "Listen together on Wi-Fi or with a code");
                buildIdleView(ctx);
            }
        }

        private void resetScrollHeight() {
            if (scrollView != null && scrollView.getLayoutParams() != null) {
                scrollView.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            }
        }

        private void clearRetainedIdleRefs() {
            nearbySectionLabel = null;
            nearbyContainer = null;
            lastNearbySig = "";
            idleStartBtnWrap = null;
            idleStartBtnLabel = null;
            idleStartSpinner = null;
            codeInputView = null;
            inlineCodeErrorView = null;
            inlineCodeErrorText = null;
            idleJoinCodeBtnWrap = null;
            idleJoinCodeBtnLabel = null;
            idleJoinCodeSpinner = null;
            advancedBody = null;
            advancedChevron = null;
            linkInputView = null;
            inlineLinkErrorView = null;
            inlineLinkErrorText = null;
            idleJoinLinkBtnWrap = null;
            idleJoinLinkBtnLabel = null;
            idleJoinLinkSpinner = null;
            nameInputView = null;
        }

        private void clearRetainedHostRefs() {
            qrView = null;
            hostOfflineBanner = null;
            roomCodeText = null;
            roomCodeCopyIcon = null;
            copyBtnWrap = null;
            copyBtnIcon = null;
            copyBtnLabel = null;
            swPlayback = null;
            swPlayNext = null;
            swQueueEdit = null;
            for (int i = 0; i < 3; i++) {
                permIconBadges[i] = null;
                permIconDrawables[i] = null;
            }
            participantsSectionLabel = null;
            participantsContainer = null;
            lastParticipantsSig = "";
        }

        private void clearRetainedGuestRefs() {
            guestNpCover = null;
            guestNpTitle = null;
            guestNpArtist = null;
            guestNpAddedByPill = null;
            guestNpPlayIcon = null;
            guestNpControls = null;
            lastParticipantsSig = "";
        }

        private void updateHostHeader(JamSessionState st) {
            headerTitle.setText(st.hostName);
            headerSub.setVisibility(View.GONE);
            hostHeaderPills.setVisibility(View.VISIBLE);

            if (hostHeaderCodePill != null) {
                hostHeaderCodePill.setText("Code " + st.sessionCode);
            }
            if (hostHeaderCountPill != null) {
                int count = st.participants != null ? st.participants.size() : 1;
                hostHeaderCountPill.setText(count + (de
                        ? (count == 1 ? " Person" : " Personen")
                        : (count == 1 ? " listener" : " listeners")));
            }
            if (hostHeaderRelayPill != null) {
                boolean hasRelay = st.relayRoomUrl != null && !st.relayRoomUrl.isEmpty();
                hostHeaderRelayPill.setVisibility(hasRelay ? View.VISIBLE : View.GONE);
                if (hasRelay) {
                    boolean rc = JamSessionManager.isRelayConnected();
                    hostHeaderRelayPill.setText((rc ? "\u25CF " : "\u25CB ")
                            + (rc ? (de ? "Relay aktiv" : "Relay live") : (de ? "Relay…" : "Relay…")));
                    hostHeaderRelayPill.setBackground(rounded(
                            rc ? pal.primaryContainer : pal.surfaceHigh, 100f, false));
                    hostHeaderRelayPill.setTextColor(rc ? pal.onPrimaryContainer : pal.onSurfaceVar);
                }
            }
        }

        private void updateGuestHeader(JamSessionState st) {
            headerTitle.setText(st.hostName);
            hostHeaderPills.setVisibility(View.GONE);
            headerSub.setVisibility(View.VISIBLE);
            int count = st.participants != null ? st.participants.size() : 0;
            headerSub.setText("Code " + st.sessionCode + " · " + count
                    + (de ? " Teilnehmer" : (count == 1 ? " listener" : " listeners")));
        }

        private void patchHostViewInPlace(Context ctx, JamSessionState st) {
            String shareUrl = (st.lanUrl != null && !st.lanUrl.isEmpty()) ? st.lanUrl : st.relayRoomUrl;
            boolean hasShareUrl = shareUrl != null && !shareUrl.isEmpty();
            if (hostOfflineBanner != null) {
                hostOfflineBanner.setVisibility(hasShareUrl ? View.GONE : View.VISIBLE);
            }
            if (qrView != null) {
                qrView.setVisibility(hasShareUrl ? View.VISIBLE : View.GONE);
            }
            if (hasShareUrl && !shareUrl.equals(qrCachedUrl)) {
                qrCachedUrl = shareUrl;
                try {
                    qrCachedMatrix = JamQrCodeGenerator.encode(shareUrl);
                } catch (Throwable t) {
                    qrCachedMatrix = null;
                }
                if (qrView != null && qrCachedMatrix != null) {
                    qrView.setMatrix(qrCachedMatrix, true);
                }
            } else if (!hasShareUrl) {
                qrCachedUrl = "";
                qrCachedMatrix = null;
            }
            if (roomCodeText != null) {
                roomCodeText.setText(st.sessionCode);
            }
            if (swPlayback != null && st.permissions != null) {
                swPlayback.setChecked(st.permissions.allowGuestPlaybackControl, true);
                updatePermissionBadgeVisual(0, st.permissions.allowGuestPlaybackControl);
            }
            if (swPlayNext != null && st.permissions != null) {
                swPlayNext.setChecked(st.permissions.allowGuestPlayNext, true);
                updatePermissionBadgeVisual(1, st.permissions.allowGuestPlayNext);
            }
            if (swQueueEdit != null && st.permissions != null) {
                swQueueEdit.setChecked(st.permissions.allowGuestQueueEdit, true);
                updatePermissionBadgeVisual(2, st.permissions.allowGuestQueueEdit);
            }
            populateParticipantsInto(ctx, participantsContainer, st.participants, true);
        }

        private void updatePermissionBadgeVisual(int index, boolean enabled) {
            FrameLayout badge = permIconBadges[index];
            PatchSettingsIcons.SettingsVectorDrawable dr = permIconDrawables[index];
            if (badge != null) {
                badge.setBackground(rounded(enabled ? pal.primaryContainer : pal.surfaceHigh, 12f, false));
            }
            if (dr != null) {
                dr.setTintColor(enabled ? pal.onPrimaryContainer : pal.onSurfaceVar);
            }
        }

        // ---- IDLE VIEW ----

        private void buildIdleView(Context ctx) {
            // 1. Expressive Start Jam Hero Card
            LinearLayout hero = card(ctx, pal.primaryContainer, 28f, 18f);

            LinearLayout heroTop = new LinearLayout(ctx);
            heroTop.setOrientation(LinearLayout.HORIZONTAL);
            heroTop.setGravity(Gravity.CENTER_VERTICAL);

            ExpressiveShapeBadgeView badge = new ExpressiveShapeBadgeView(
                    ctx,
                    ExpressiveCoverShapes.SHAPE_COOKIE_8,
                    withAlpha(pal.primary, 0x26),
                    PatchSettingsIcons.create(PatchSettingsIcons.ICON_JAM, dp(24), pal.onPrimaryContainer),
                    dp(24)
            );
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(50), dp(50));
            bLp.setMarginEnd(dp(14));
            heroTop.addView(badge, bLp);

            LinearLayout heroMeta = new LinearLayout(ctx);
            heroMeta.setOrientation(LinearLayout.VERTICAL);
            TextView ht = new TextView(ctx);
            ht.setText(de ? "Eigene Jam starten" : "Start a Jam");
            ht.setTextColor(pal.onPrimaryContainer);
            ht.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            ht.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            ht.setLetterSpacing(-0.01f);
            heroMeta.addView(ht);

            TextView hd = new TextView(ctx);
            hd.setText(de
                    ? "QR-Code teilen oder Freunde per Code einladen."
                    : "Share a QR code or invite friends with a code.");
            hd.setTextColor(withAlpha(pal.onPrimaryContainer, 0xD0));
            hd.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.8f);
            hd.setSingleLine(true);
            hd.setEllipsize(TextUtils.TruncateAt.END);
            heroMeta.addView(hd);
            heroTop.addView(heroMeta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            hero.addView(heroTop);

            idleStartBtnWrap = new LinearLayout(ctx);
            idleStartBtnWrap.setOrientation(LinearLayout.HORIZONTAL);
            idleStartBtnWrap.setGravity(Gravity.CENTER);
            idleStartBtnWrap.setMinimumHeight(dp(56));
            idleStartBtnWrap.setClickable(true);
            idleStartBtnWrap.setFocusable(true);
            idleStartBtnWrap.setPadding(dp(20), dp(12), dp(20), dp(12));
            idleStartBtnWrap.setBackground(ripple(rounded(pal.primary, 100f, false), pal.onPrimary));
            ExpressiveMediaStyleKit.attachSpringPressEffect(idleStartBtnWrap);

            idleStartSpinner = createLoadingView(ctx, 22, false, pal.onPrimary, 0);
            LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(22), dp(22));
            spLp.setMarginEnd(dp(10));
            idleStartBtnWrap.addView(idleStartSpinner, spLp);

            idleStartBtnLabel = new TextView(ctx);
            idleStartBtnLabel.setTextColor(pal.onPrimary);
            idleStartBtnLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            idleStartBtnLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            idleStartBtnWrap.addView(idleStartBtnLabel);

            idleStartBtnWrap.setOnClickListener(v -> {
                if (busy) return;
                v.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                setBusy(true, BUSY_START);
                JamSessionManager.startHosting(new JamSessionManager.Callback() {
                    @Override
                    public void onSuccess() {
                        setBusy(false, BUSY_NONE);
                        render(true);
                    }

                    @Override
                    public void onError(String message) {
                        setBusy(false, BUSY_NONE);
                        toast(message);
                    }
                });
            });
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sbLp.topMargin = dp(16);
            hero.addView(idleStartBtnWrap, sbLp);
            addWithGap(hero, 14);

            // 2. Nearby Wi-Fi Jams (in-place container so discovery beacons never wipe typing)
            nearbySectionLabel = addSectionLabel(ctx, de ? "In der Nähe (WLAN)" : "Nearby (Wi-Fi)");
            nearbyContainer = new LinearLayout(ctx);
            nearbyContainer.setOrientation(LinearLayout.VERTICAL);
            addWithGap(nearbyContainer, 14);
            populateNearbyJamsInto(ctx, nearbyContainer, nearbyJams);

            // 3. Primary Join Card: Join with 6-character Code
            LinearLayout codeCard = card(ctx, pal.cardBg, 26f, 16f);

            LinearLayout codeHdr = new LinearLayout(ctx);
            codeHdr.setOrientation(LinearLayout.HORIZONTAL);
            codeHdr.setGravity(Gravity.CENTER_VERTICAL);

            TextView codeTitle = new TextView(ctx);
            codeTitle.setText(de ? "Mit Code beitreten" : "Join with code");
            codeTitle.setTextColor(pal.onSurface);
            codeTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
            codeTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            codeHdr.addView(codeTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            // Tonal Paste chip
            LinearLayout pasteChip = new LinearLayout(ctx);
            pasteChip.setOrientation(LinearLayout.HORIZONTAL);
            pasteChip.setGravity(Gravity.CENTER);
            pasteChip.setClickable(true);
            pasteChip.setFocusable(true);
            pasteChip.setPadding(dp(11), dp(6), dp(12), dp(6));
            pasteChip.setBackground(ripple(rounded(pal.surfaceHigh, 100f, false), pal.primary));
            pasteChip.setContentDescription(de ? "Aus Zwischenablage einfügen" : "Paste from clipboard");
            ExpressiveMediaStyleKit.attachSpringPressEffect(pasteChip);
            ImageView pasteIv = new ImageView(ctx);
            pasteIv.setImageDrawable(new TinyGlyphDrawable(TinyGlyphDrawable.PASTE, pal.onSurfaceVar));
            LinearLayout.LayoutParams pIvLp = new LinearLayout.LayoutParams(dp(15), dp(15));
            pIvLp.setMarginEnd(dp(5));
            pasteChip.addView(pasteIv, pIvLp);
            TextView pasteTv = new TextView(ctx);
            pasteTv.setText(de ? "Einfügen" : "Paste");
            pasteTv.setTextColor(pal.onSurface);
            pasteTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
            pasteTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            pasteChip.addView(pasteTv);
            pasteChip.setOnClickListener(v -> handlePasteIntoJam(v));
            codeHdr.addView(pasteChip);

            codeCard.addView(codeHdr);

            TextView codeHint = new TextView(ctx);
            codeHint.setText(de
                    ? "6-stelliger Raumcode vom Host-Gerät"
                    : "6-character room code from the host");
            codeHint.setTextColor(pal.onSurfaceVar);
            codeHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            codeHint.setPadding(0, dp(2), 0, dp(12));
            codeCard.addView(codeHint);

            codeInputView = new ExpressiveCodeInputView(ctx);
            codeInputView.setContentDescriptionText(de ? "6-stelliger Jam-Code" : "6-character Jam code");
            codeInputView.applyColors(
                    pal.surfaceHigh,
                    pal.surfaceHighest,
                    pal.primary,
                    pal.primaryContainer,
                    pal.onPrimaryContainer,
                    pal.onSurface,
                    pal.outlineVar,
                    pal.error,
                    pal.errorContainer
            );
            codeInputView.setCode(draftCode);
            if (!inlineJoinError.isEmpty()) {
                codeInputView.setErrorState(true, false);
            }
            codeInputView.setListener(new ExpressiveCodeInputView.Listener() {
                @Override
                public void onCodeChanged(String rawDigits, boolean complete) {
                    draftCode = rawDigits;
                    if (!inlineJoinError.isEmpty()) {
                        inlineJoinError = "";
                        updateInlineErrors();
                    }
                    updateIdleBusyAndCodeCta();
                }

                @Override
                public void onSubmit(String formattedCode) {
                    submitCodeJoin();
                }

                @Override
                public void onLinkPasted(String rawLink) {
                    routeLinkToAdvanced(rawLink);
                }
            });
            codeCard.addView(codeInputView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Inline error banner for Join with Code
            inlineCodeErrorView = buildInlineErrorBanner(ctx);
            inlineCodeErrorText = (TextView) inlineCodeErrorView.getChildAt(0);
            LinearLayout.LayoutParams errLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            errLp.topMargin = dp(10);
            codeCard.addView(inlineCodeErrorView, errLp);

            // Full-width 50dp Join CTA that upgrades visually when 6/6 digits entered
            idleJoinCodeBtnWrap = new LinearLayout(ctx);
            idleJoinCodeBtnWrap.setOrientation(LinearLayout.HORIZONTAL);
            idleJoinCodeBtnWrap.setGravity(Gravity.CENTER);
            idleJoinCodeBtnWrap.setMinimumHeight(dp(50));
            idleJoinCodeBtnWrap.setClickable(true);
            idleJoinCodeBtnWrap.setFocusable(true);
            idleJoinCodeBtnWrap.setPadding(dp(18), dp(10), dp(18), dp(10));
            ExpressiveMediaStyleKit.attachSpringPressEffect(idleJoinCodeBtnWrap);

            idleJoinCodeSpinner = createLoadingView(ctx, 20, false, pal.onPrimary, 0);
            LinearLayout.LayoutParams cSpLp = new LinearLayout.LayoutParams(dp(20), dp(20));
            cSpLp.setMarginEnd(dp(8));
            idleJoinCodeBtnWrap.addView(idleJoinCodeSpinner, cSpLp);

            idleJoinCodeBtnLabel = new TextView(ctx);
            idleJoinCodeBtnLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            idleJoinCodeBtnLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            idleJoinCodeBtnWrap.addView(idleJoinCodeBtnLabel);

            idleJoinCodeBtnWrap.setOnClickListener(v -> submitCodeJoin());
            LinearLayout.LayoutParams jbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            jbLp.topMargin = dp(14);
            codeCard.addView(idleJoinCodeBtnWrap, jbLp);

            addWithGap(codeCard, 12);

            // 4. Collapsible Advanced Accordion (Join via Link + optional Display Name)
            LinearLayout advCard = card(ctx, pal.cardBg, 22f, 0f);
            LinearLayout advHeader = new LinearLayout(ctx);
            advHeader.setOrientation(LinearLayout.HORIZONTAL);
            advHeader.setGravity(Gravity.CENTER_VERTICAL);
            advHeader.setClickable(true);
            advHeader.setFocusable(true);
            advHeader.setPadding(dp(14), dp(12), dp(14), dp(12));
            advHeader.setBackground(ripple(rounded(pal.cardBg, 22f, false), pal.primary));
            advHeader.setContentDescription(de
                    ? "Erweitert: Per Link, IP-Port oder eigenem Namen beitreten"
                    : "Advanced: Join via link, IP:Port, or custom name");

            FrameLayout advIconBox = new FrameLayout(ctx);
            advIconBox.setBackground(rounded(pal.surfaceHigh, 12f, false));
            ImageView advIcon = new ImageView(ctx);
            advIcon.setImageDrawable(PatchSettingsIcons.create(
                    PatchSettingsIcons.ICON_NETWORK, dp(20), pal.onSurfaceVar));
            advIconBox.addView(advIcon, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
            LinearLayout.LayoutParams aiLp = new LinearLayout.LayoutParams(dp(36), dp(36));
            aiLp.setMarginEnd(dp(12));
            advHeader.addView(advIconBox, aiLp);

            LinearLayout advMeta = new LinearLayout(ctx);
            advMeta.setOrientation(LinearLayout.VERTICAL);
            TextView advTitle = new TextView(ctx);
            advTitle.setText(de ? "Erweitert" : "Advanced");
            advTitle.setTextColor(pal.onSurface);
            advTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            advTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            advMeta.addView(advTitle);

            TextView advSub = new TextView(ctx);
            advSub.setText(de
                    ? "Per Link, IP:Port oder eigenem Namen"
                    : "Join via link, IP:Port, or custom name");
            advSub.setTextColor(pal.onSurfaceVar);
            advSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
            advSub.setSingleLine(true);
            advSub.setEllipsize(TextUtils.TruncateAt.END);
            advMeta.addView(advSub);
            advHeader.addView(advMeta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            advancedChevron = new ImageView(ctx);
            advancedChevron.setImageDrawable(new TinyGlyphDrawable(TinyGlyphDrawable.CHEVRON_DOWN, pal.onSurfaceVar));
            advancedChevron.setRotation(advancedExpanded ? 180f : 0f);
            LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(dp(22), dp(22));
            chLp.setMarginStart(dp(8));
            advHeader.addView(advancedChevron, chLp);

            advCard.addView(advHeader, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            advancedBody = new LinearLayout(ctx);
            advancedBody.setOrientation(LinearLayout.VERTICAL);
            advancedBody.setPadding(dp(16), dp(2), dp(16), dp(16));
            advancedBody.setVisibility(advancedExpanded ? View.VISIBLE : View.GONE);

            // Persistent label + Link input
            TextView linkLabel = fieldLabel(ctx, de ? "Jam-Link oder Adresse" : "Jam link or address");
            advancedBody.addView(linkLabel);

            linkInputView = styledInput(ctx, "http://..., IP:Port, wss://..., materialtidal://...");
            linkInputView.setText(draftLink);
            linkInputView.setSelection(draftLink.length());
            linkInputView.setImeOptions(EditorInfo.IME_ACTION_GO);
            linkInputView.setOnEditorActionListener((v, actionId, event) -> {
                boolean isGo = actionId == EditorInfo.IME_ACTION_GO
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN);
                if (isGo) {
                    submitLinkJoin();
                    return true;
                }
                return false;
            });
            linkInputView.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    draftLink = s != null ? s.toString() : "";
                    if (!inlineLinkError.isEmpty()) {
                        inlineLinkError = "";
                        updateInlineErrors();
                    }
                }
            });
            LinearLayout.LayoutParams liLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
            liLp.topMargin = dp(5);
            advancedBody.addView(linkInputView, liLp);

            inlineLinkErrorView = buildInlineErrorBanner(ctx);
            inlineLinkErrorText = (TextView) inlineLinkErrorView.getChildAt(0);
            LinearLayout.LayoutParams lErrLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lErrLp.topMargin = dp(8);
            advancedBody.addView(inlineLinkErrorView, lErrLp);

            idleJoinLinkBtnWrap = new LinearLayout(ctx);
            idleJoinLinkBtnWrap.setOrientation(LinearLayout.HORIZONTAL);
            idleJoinLinkBtnWrap.setGravity(Gravity.CENTER);
            idleJoinLinkBtnWrap.setMinimumHeight(dp(48));
            idleJoinLinkBtnWrap.setClickable(true);
            idleJoinLinkBtnWrap.setFocusable(true);
            idleJoinLinkBtnWrap.setPadding(dp(16), dp(10), dp(16), dp(10));
            idleJoinLinkBtnWrap.setBackground(ripple(rounded(pal.secondaryContainer, 100f, false), pal.onSecondaryContainer));
            ExpressiveMediaStyleKit.attachSpringPressEffect(idleJoinLinkBtnWrap);

            idleJoinLinkSpinner = createLoadingView(ctx, 18, false, pal.onSecondaryContainer, 0);
            LinearLayout.LayoutParams lSpLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            lSpLp.setMarginEnd(dp(8));
            idleJoinLinkBtnWrap.addView(idleJoinLinkSpinner, lSpLp);

            idleJoinLinkBtnLabel = new TextView(ctx);
            idleJoinLinkBtnLabel.setTextColor(pal.onSecondaryContainer);
            idleJoinLinkBtnLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            idleJoinLinkBtnLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            idleJoinLinkBtnWrap.addView(idleJoinLinkBtnLabel);

            idleJoinLinkBtnWrap.setOnClickListener(v -> submitLinkJoin());
            LinearLayout.LayoutParams ljLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ljLp.topMargin = dp(10);
            advancedBody.addView(idleJoinLinkBtnWrap, ljLp);

            // Optional Display Name
            String effectiveName = JamSessionManager.getEffectiveDisplayName();
            TextView nameLabel = fieldLabel(ctx, de ? "Anzeigename (optional)" : "Display name (optional)");
            LinearLayout.LayoutParams nlLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlLp.topMargin = dp(16);
            advancedBody.addView(nameLabel, nlLp);

            nameInputView = styledInput(ctx, effectiveName);
            if (!draftName.isEmpty()) {
                nameInputView.setText(draftName);
                nameInputView.setSelection(draftName.length());
            }
            nameInputView.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    draftName = s != null ? s.toString() : "";
                }
            });
            LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
            nLp.topMargin = dp(5);
            advancedBody.addView(nameInputView, nLp);

            advCard.addView(advancedBody);

            advHeader.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                setAdvancedExpanded(!advancedExpanded, true, false);
            });

            addWithGap(advCard, 6);

            updateInlineErrors();
            updateIdleBusyAndCodeCta();
        }

        private LinearLayout buildInlineErrorBanner(Context ctx) {
            LinearLayout box = new LinearLayout(ctx);
            box.setOrientation(LinearLayout.HORIZONTAL);
            box.setGravity(Gravity.CENTER_VERTICAL);
            box.setPadding(dp(12), dp(8), dp(12), dp(8));
            box.setBackground(rounded(pal.errorContainer, 14f, false));
            box.setVisibility(View.GONE);
            TextView tv = new TextView(ctx);
            tv.setTextColor(pal.onErrorContainer);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            box.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            return box;
        }

        private TextView fieldLabel(Context ctx, String text) {
            TextView tv = new TextView(ctx);
            tv.setText(text);
            tv.setTextColor(pal.onSurfaceVar);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setPadding(dp(4), 0, dp(4), 0);
            return tv;
        }

        private void populateNearbyJamsInto(Context ctx, LinearLayout container, List<DiscoveredJam> jams) {
            if (container == null) return;
            StringBuilder sig = new StringBuilder();
            if (jams != null) {
                for (DiscoveredJam j : jams) {
                    sig.append(j.sessionId).append(':').append(j.sessionCode).append(':')
                            .append(j.hostName).append(':').append(j.participantCount).append(':')
                            .append(j.currentTrackTitle).append(',');
                }
            }
            String s = sig.toString();
            if (s.equals(lastNearbySig) && container.getChildCount() > 0) {
                return;
            }
            lastNearbySig = s;
            container.removeAllViews();

            if (jams == null || jams.isEmpty()) {
                LinearLayout strip = new LinearLayout(ctx);
                strip.setOrientation(LinearLayout.HORIZONTAL);
                strip.setGravity(Gravity.CENTER_VERTICAL);
                strip.setPadding(dp(14), dp(11), dp(14), dp(11));
                strip.setBackground(rounded(pal.cardBg, 20f, false));

                ImageView loader = createLoadingView(ctx, 22, false, pal.primary, 0);
                LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(dp(22), dp(22));
                lLp.setMarginEnd(dp(10));
                strip.addView(loader, lLp);

                TextView et = new TextView(ctx);
                et.setText(de ? "Suche nach Jams im WLAN…" : "Scanning Wi-Fi for Jams…");
                et.setTextColor(pal.onSurfaceVar);
                et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.2f);
                strip.addView(et, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                container.addView(strip);
                return;
            }

            int count = jams.size();
            for (int i = 0; i < count; i++) {
                DiscoveredJam j = jams.get(i);
                LinearLayout row = groupedRow(ctx, i, count, pal.cardBg, 22f, 6f);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(11), dp(12), dp(11));

                JamAvatarCache.AddedByAvatarBadgeDrawable avDr =
                        new JamAvatarCache.AddedByAvatarBadgeDrawable(density, 0f);
                ImageView avatarIv = new ImageView(ctx);
                avatarIv.setImageDrawable(avDr);
                avDr.update(
                        j.hostName,
                        "",
                        Color.TRANSPARENT,
                        JamAvatarCache.resolveFallbackBg(j.hostName, pal.primaryContainer),
                        JamAvatarCache.resolveFallbackFg(j.hostName, pal.onPrimaryContainer),
                        avatarIv
                );
                LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(38), dp(38));
                avLp.setMarginEnd(dp(11));
                row.addView(avatarIv, avLp);

                LinearLayout meta = new LinearLayout(ctx);
                meta.setOrientation(LinearLayout.VERTICAL);
                TextView name = new TextView(ctx);
                name.setText(j.hostName);
                name.setTextColor(pal.onSurface);
                name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                name.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                name.setSingleLine(true);
                name.setEllipsize(TextUtils.TruncateAt.END);
                meta.addView(name);

                String sub = (j.currentTrackTitle != null && !j.currentTrackTitle.isEmpty())
                        ? (j.currentTrackTitle + (j.currentTrackArtist != null && !j.currentTrackArtist.isEmpty() ? " — " + j.currentTrackArtist : ""))
                        : (j.sessionCode + " · " + j.participantCount + (de ? " Teilnehmer" : " listening"));
                TextView stv = new TextView(ctx);
                stv.setText(sub);
                stv.setTextColor(pal.onSurfaceVar);
                stv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                stv.setSingleLine(true);
                stv.setEllipsize(TextUtils.TruncateAt.END);
                meta.addView(stv);
                row.addView(meta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView joinBtn = pillButton(ctx, de ? "Beitreten" : "Join",
                        pal.primaryContainer, pal.onPrimaryContainer, 38f);
                joinBtn.setPadding(dp(16), dp(6), dp(16), dp(6));
                joinBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                joinBtn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    persistDraftNameIfChanged();
                    joinTarget(j.fullJoinUrl(), draftName.trim(), BUSY_NEARBY);
                });
                LinearLayout.LayoutParams jLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                jLp.setMarginStart(dp(10));
                row.addView(joinBtn, jLp);

                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rLp.bottomMargin = (i == count - 1) ? 0 : dp(3);
                container.addView(row, rLp);
            }
        }

        private void handlePasteIntoJam(View anchor) {
            anchor.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            String clip = readClipboardText();
            if (clip == null || clip.trim().isEmpty()) {
                toast(de ? "Zwischenablage ist leer" : "Clipboard is empty");
                return;
            }
            String trimmed = clip.trim();
            if (JamModels.looksLikeJoinLink(trimmed)) {
                routeLinkToAdvanced(trimmed);
                return;
            }
            String digits = JamModels.sanitizeCodeDigits(trimmed);
            if (!digits.isEmpty()) {
                draftCode = digits;
                inlineJoinError = "";
                if (codeInputView != null) {
                    codeInputView.setCode(digits);
                }
                updateInlineErrors();
                updateIdleBusyAndCodeCta();
            } else {
                toast(de ? "Kein gültiger Jam-Code gefunden" : "No valid Jam code found");
            }
        }

        private void routeLinkToAdvanced(String rawLink) {
            draftLink = rawLink != null ? rawLink.trim() : "";
            inlineLinkError = "";
            if (linkInputView != null) {
                linkInputView.setText(draftLink);
                linkInputView.setSelection(draftLink.length());
            }
            setAdvancedExpanded(true, true, true);
            updateInlineErrors();
            toast(de ? "Link unter „Erweitert“ eingefügt" : "Link moved to Advanced");
        }

        private void setAdvancedExpanded(boolean expanded, boolean animate, boolean focusLink) {
            this.advancedExpanded = expanded;
            if (advancedChevron != null) {
                advancedChevron.animate().cancel();
                float targetRot = expanded ? 180f : 0f;
                if (animate && !isReducedMotion(activity)) {
                    advancedChevron.animate()
                            .rotation(targetRot)
                            .setDuration(220L)
                            .setInterpolator(EASE_STANDARD)
                            .start();
                } else {
                    advancedChevron.setRotation(targetRot);
                }
            }
            if (advancedBody == null) return;
            advancedBody.animate().cancel();
            if (expanded) {
                advancedBody.setVisibility(View.VISIBLE);
                if (animate && !isReducedMotion(activity)) {
                    advancedBody.setAlpha(0f);
                    advancedBody.setTranslationY(-dpf(8f));
                    advancedBody.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setDuration(220L)
                            .setInterpolator(EASE_STANDARD)
                            .withEndAction(() -> {
                                if (focusLink && linkInputView != null) {
                                    focusAndShowKeyboard(linkInputView);
                                }
                                scrollToBottomSoft();
                            })
                            .start();
                } else {
                    advancedBody.setAlpha(1f);
                    advancedBody.setTranslationY(0f);
                    if (focusLink && linkInputView != null) {
                        focusAndShowKeyboard(linkInputView);
                    }
                    scrollToBottomSoft();
                }
            } else {
                if (animate && !isReducedMotion(activity)) {
                    advancedBody.animate()
                            .alpha(0f)
                            .translationY(-dpf(6f))
                            .setDuration(150L)
                            .setInterpolator(EASE_STANDARD)
                            .withEndAction(() -> {
                                if (!advancedExpanded && advancedBody != null) {
                                    advancedBody.setVisibility(View.GONE);
                                }
                            })
                            .start();
                } else {
                    advancedBody.setVisibility(View.GONE);
                }
            }
        }

        private void scrollToBottomSoft() {
            if (scrollView == null) return;
            scrollView.post(() -> {
                if (scrollView != null && content != null) {
                    scrollView.smoothScrollTo(0, content.getBottom());
                }
            });
        }

        private void focusAndShowKeyboard(EditText et) {
            et.requestFocus();
            Editable ed = et.getText();
            if (ed != null) et.setSelection(ed.length());
            et.post(() -> {
                try {
                    InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.showSoftInput(et, InputMethodManager.SHOW_IMPLICIT);
                } catch (Throwable ignored) {
                }
            });
        }

        private void submitCodeJoin() {
            if (busy) return;
            String digits = codeInputView != null ? codeInputView.getRawDigits() : JamModels.sanitizeCodeDigits(draftCode);
            draftCode = digits;
            if (digits.length() < 6) {
                inlineJoinError = de
                        ? "Bitte alle 6 Zeichen des Raumcodes eingeben."
                        : "Enter all 6 characters of the room code.";
                if (codeInputView != null) {
                    codeInputView.setErrorState(true, true);
                }
                updateInlineErrors();
                return;
            }
            inlineJoinError = "";
            if (codeInputView != null) {
                codeInputView.setErrorState(false, false);
            }
            updateInlineErrors();
            persistDraftNameIfChanged();
            String formatted = JamModels.normalizeSessionCode(digits);
            joinTarget(formatted, draftName.trim(), BUSY_CODE);
        }

        private void submitLinkJoin() {
            if (busy) return;
            String raw = (linkInputView != null && linkInputView.getText() != null)
                    ? linkInputView.getText().toString().trim()
                    : draftLink.trim();
            draftLink = raw;
            if (raw.isEmpty()) {
                inlineLinkError = de
                        ? "Bitte einen Jam-Link oder IP:Port eingeben."
                        : "Enter a Jam link or IP:Port address.";
                updateInlineErrors();
                return;
            }
            inlineLinkError = "";
            updateInlineErrors();
            persistDraftNameIfChanged();
            joinTarget(raw, draftName.trim(), BUSY_LINK);
        }

        private void persistDraftNameIfChanged() {
            String dn = (nameInputView != null && nameInputView.getText() != null)
                    ? nameInputView.getText().toString().trim()
                    : draftName.trim();
            draftName = dn;
            String currentOverride = JamConfig.getHostDisplayName();
            if (!dn.isEmpty() && !dn.equals(currentOverride)) {
                JamConfig.setHostDisplayName(dn);
            }
        }

        private void setBusy(boolean isBusy, int source) {
            this.busy = isBusy;
            this.busySource = isBusy ? source : BUSY_NONE;
            updateIdleBusyAndCodeCta();
        }

        private void updateInlineErrors() {
            if (inlineCodeErrorView != null && inlineCodeErrorText != null) {
                boolean show = !inlineJoinError.isEmpty();
                inlineCodeErrorView.setVisibility(show ? View.VISIBLE : View.GONE);
                if (show) inlineCodeErrorText.setText(inlineJoinError);
            }
            if (inlineLinkErrorView != null && inlineLinkErrorText != null) {
                boolean show = !inlineLinkError.isEmpty();
                inlineLinkErrorView.setVisibility(show ? View.VISIBLE : View.GONE);
                if (show) inlineLinkErrorText.setText(inlineLinkError);
            }
        }

        private void updateIdleBusyAndCodeCta() {
            boolean startBusy = busy && busySource == BUSY_START;
            if (idleStartBtnWrap != null && idleStartBtnLabel != null && idleStartSpinner != null) {
                idleStartBtnWrap.setEnabled(!busy);
                idleStartBtnWrap.setAlpha((busy && !startBusy) ? 0.62f : 1f);
                setSpinnerVisible(idleStartSpinner, startBusy);
                idleStartBtnLabel.setText(startBusy
                        ? (de ? "Startet…" : "Starting…")
                        : (de ? "Jam jetzt starten" : "Start Jam now"));
            }

            boolean codeComplete = draftCode.length() == 6;
            boolean codeBusy = busy && busySource == BUSY_CODE;
            if (idleJoinCodeBtnWrap != null && idleJoinCodeBtnLabel != null && idleJoinCodeSpinner != null) {
                idleJoinCodeBtnWrap.setEnabled(!busy);
                idleJoinCodeBtnWrap.setAlpha((busy && !codeBusy) ? 0.62f : 1f);
                int bg = codeComplete ? pal.primary : pal.surfaceHighest;
                int fg = codeComplete ? pal.onPrimary : pal.onSurfaceVar;
                idleJoinCodeBtnWrap.setBackground(ripple(rounded(bg, 100f, false), fg));
                idleJoinCodeBtnLabel.setTextColor(fg);
                Drawable d = idleJoinCodeSpinner.getDrawable();
                if (d instanceof ExpressiveLoadingIndicatorDrawable) {
                    ((ExpressiveLoadingIndicatorDrawable) d).setColors(fg, 0);
                }
                setSpinnerVisible(idleJoinCodeSpinner, codeBusy);
                idleJoinCodeBtnLabel.setText(codeBusy
                        ? (de ? "Verbinde…" : "Joining…")
                        : (de ? "Mit Code beitreten" : "Join with code"));
            }

            boolean linkBusy = busy && busySource == BUSY_LINK;
            if (idleJoinLinkBtnWrap != null && idleJoinLinkBtnLabel != null && idleJoinLinkSpinner != null) {
                idleJoinLinkBtnWrap.setEnabled(!busy);
                idleJoinLinkBtnWrap.setAlpha((busy && !linkBusy) ? 0.62f : 1f);
                setSpinnerVisible(idleJoinLinkSpinner, linkBusy);
                idleJoinLinkBtnLabel.setText(linkBusy
                        ? (de ? "Verbinde…" : "Joining…")
                        : (de ? "Per Link beitreten" : "Join via link"));
            }
        }

        private void joinTarget(String raw, String explicitName, int source) {
            setBusy(true, source);
            String nameToUse = (explicitName != null && !explicitName.isEmpty())
                    ? explicitName
                    : JamSessionManager.getEffectiveDisplayName();
            JamSessionManager.joinFromInput(raw, nameToUse, new JamSessionManager.Callback() {
                @Override
                public void onSuccess() {
                    inlineJoinError = "";
                    inlineLinkError = "";
                    setBusy(false, BUSY_NONE);
                    JamSessionState st = JamSessionManager.getCurrentState();
                    String host = (st != null && st.hostName != null && !st.hostName.isEmpty())
                            ? st.hostName : "Jam";
                    toast(de ? ("Verbunden mit " + host + "s Jam") : ("Joined " + host + "'s Jam"));
                    dismissAnimated();
                }

                @Override
                public void onError(String message) {
                    String err = (message != null && !message.isEmpty())
                            ? message
                            : (de ? "Beitritt fehlgeschlagen" : "Could not join Jam");
                    setBusy(false, BUSY_NONE);
                    if (source == BUSY_CODE) {
                        inlineJoinError = err;
                        if (codeInputView != null) {
                            codeInputView.setErrorState(true, true);
                        }
                        updateInlineErrors();
                    } else if (source == BUSY_LINK) {
                        inlineLinkError = err;
                        if (!advancedExpanded) {
                            setAdvancedExpanded(true, true, false);
                        }
                        updateInlineErrors();
                    } else {
                        toast(err);
                    }
                }
            });
        }

        // ---- HOST VIEW (NO Queue List!) ----

        private void buildHostView(Context ctx, JamSessionState st) {
            // 1. Expressive QR Hero Card
            LinearLayout qrCard = card(ctx, pal.cardBg, 28f, 16f);
            qrCard.setGravity(Gravity.CENTER_HORIZONTAL);

            String shareUrl = (st.lanUrl != null && !st.lanUrl.isEmpty()) ? st.lanUrl : st.relayRoomUrl;
            boolean hasShareUrl = shareUrl != null && !shareUrl.isEmpty();
            qrView = new ExpressiveQrCodeView(ctx);
            int qrSize = dp(256);
            LinearLayout.LayoutParams qLp = new LinearLayout.LayoutParams(qrSize, qrSize);
            qLp.topMargin = dp(2);
            qLp.bottomMargin = dp(10);
            qrView.setVisibility(hasShareUrl ? View.VISIBLE : View.GONE);
            qrCard.addView(qrView, qLp);

            hostOfflineBanner = new LinearLayout(ctx);
            hostOfflineBanner.setOrientation(LinearLayout.VERTICAL);
            hostOfflineBanner.setGravity(Gravity.CENTER);
            hostOfflineBanner.setPadding(dp(16), dp(14), dp(16), dp(14));
            hostOfflineBanner.setBackground(rounded(pal.errorContainer, 18f, false));
            TextView offTv = new TextView(ctx);
            offTv.setText(de
                    ? "Kein WLAN erkannt — verbinde dich mit einem WLAN oder hinterlege ein Internet-Relay in den Einstellungen."
                    : "No Wi-Fi detected — connect to Wi-Fi or configure an Internet relay in Settings.");
            offTv.setTextColor(pal.onErrorContainer);
            offTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.8f);
            offTv.setGravity(Gravity.CENTER);
            hostOfflineBanner.addView(offTv);
            hostOfflineBanner.setVisibility(hasShareUrl ? View.GONE : View.VISIBLE);
            LinearLayout.LayoutParams offLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            offLp.topMargin = dp(4);
            offLp.bottomMargin = dp(12);
            qrCard.addView(hostOfflineBanner, offLp);

            if (hasShareUrl) {
                if (!shareUrl.equals(qrCachedUrl) || qrCachedMatrix == null) {
                    qrCachedUrl = shareUrl;
                    try {
                        qrCachedMatrix = JamQrCodeGenerator.encode(shareUrl);
                    } catch (Throwable t) {
                        qrCachedMatrix = null;
                    }
                }
                if (qrCachedMatrix != null) {
                    qrView.setMatrix(qrCachedMatrix, true);
                }
            } else {
                qrCachedUrl = "";
                qrCachedMatrix = null;
            }

            // Tap-to-copy room code chip with trailing Copy -> Check confirmation
            LinearLayout codeChip = new LinearLayout(ctx);
            codeChip.setOrientation(LinearLayout.HORIZONTAL);
            codeChip.setGravity(Gravity.CENTER_VERTICAL);
            codeChip.setClickable(true);
            codeChip.setFocusable(true);
            codeChip.setPadding(dp(18), dp(9), dp(14), dp(9));
            codeChip.setBackground(ripple(rounded(pal.surfaceHighest, 100f, false), pal.primary));
            codeChip.setContentDescription(de ? "Raumcode kopieren" : "Copy room code");
            ExpressiveMediaStyleKit.attachSpringPressEffect(codeChip);

            roomCodeText = new TextView(ctx);
            roomCodeText.setText(st.sessionCode);
            roomCodeText.setTextColor(pal.onSurface);
            roomCodeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
            roomCodeText.setLetterSpacing(0.14f);
            roomCodeText.setTypeface(Typeface.create("monospace", Typeface.BOLD));
            codeChip.addView(roomCodeText);

            roomCodeCopyIcon = new ImageView(ctx);
            roomCodeCopyIcon.setImageDrawable(new TinyGlyphDrawable(TinyGlyphDrawable.COPY, pal.onSurfaceVar));
            LinearLayout.LayoutParams rciLp = new LinearLayout.LayoutParams(dp(17), dp(17));
            rciLp.setMarginStart(dp(10));
            codeChip.addView(roomCodeCopyIcon, rciLp);

            codeChip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                JamSessionState cur = JamSessionManager.getCurrentState();
                copyText(cur != null ? cur.sessionCode : st.sessionCode);
                flashCodeCopied();
                toast(de ? "Code kopiert" : "Code copied");
            });
            LinearLayout.LayoutParams rcLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rcLp.bottomMargin = dp(12);
            qrCard.addView(codeChip, rcLp);

            // M3 Expressive Connected Button Pair: [Copy link | Share]
            LinearLayout btnRow = new LinearLayout(ctx);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            float outerR = 24f * density;
            float innerR = 6f * density;
            float[] leftRadii = new float[]{outerR, outerR, innerR, innerR, innerR, innerR, outerR, outerR};
            float[] rightRadii = new float[]{innerR, innerR, outerR, outerR, outerR, outerR, innerR, innerR};

            copyBtnIcon = new ImageView(ctx);
            copyBtnIcon.setImageDrawable(new TinyGlyphDrawable(TinyGlyphDrawable.COPY, pal.onSecondaryContainer));
            copyBtnLabel = new TextView(ctx);
            copyBtnLabel.setText(de ? "Link kopieren" : "Copy link");
            copyBtnLabel.setTextColor(pal.onSecondaryContainer);
            copyBtnLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.8f);
            copyBtnLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            copyBtnLabel.setSingleLine(true);

            copyBtnWrap = new LinearLayout(ctx);
            copyBtnWrap.setOrientation(LinearLayout.HORIZONTAL);
            copyBtnWrap.setGravity(Gravity.CENTER);
            copyBtnWrap.setClickable(true);
            copyBtnWrap.setFocusable(true);
            copyBtnWrap.setBackground(rippleRadii(roundedRadii(pal.secondaryContainer, leftRadii), pal.onSecondaryContainer, leftRadii));
            ExpressiveMediaStyleKit.attachSpringPressEffect(copyBtnWrap);
            LinearLayout.LayoutParams ciLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            ciLp.setMarginEnd(dp(8));
            copyBtnWrap.addView(copyBtnIcon, ciLp);
            copyBtnWrap.addView(copyBtnLabel);
            copyBtnWrap.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                String url = getCurrentShareUrl();
                if (url == null || url.isEmpty()) {
                    toast(de ? "Kein WLAN- oder Relay-Link verfügbar" : "No Wi-Fi or relay link available");
                    return;
                }
                copyText(url);
                flashLinkCopied();
                toast(de ? "Jam-Link kopiert" : "Jam link copied");
            });
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
            cLp.setMarginEnd(dp(3));
            btnRow.addView(copyBtnWrap, cLp);

            LinearLayout shareWrap = iconPillButton(
                    ctx,
                    new TinyGlyphDrawable(TinyGlyphDrawable.SHARE, pal.onPrimary),
                    de ? "Teilen" : "Share",
                    pal.primary,
                    pal.onPrimary,
                    rightRadii
            );
            shareWrap.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                JamSessionState cur = JamSessionManager.getCurrentState();
                String code = cur != null ? cur.sessionCode : st.sessionCode;
                String url = getCurrentShareUrl();
                if (url == null || url.isEmpty()) {
                    shareText((de ? "Tritt meiner TIDAL Jam bei (Code " : "Join my TIDAL Jam (Code ") + code + ")");
                    return;
                }
                shareText((de ? "Tritt meiner TIDAL Jam bei (Code " : "Join my TIDAL Jam (Code ")
                        + code + "):\n" + url);
            });
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
            sLp.setMarginStart(dp(3));
            btnRow.addView(shareWrap, sLp);

            qrCard.addView(btnRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            addWithGap(qrCard, 16);

            // 2. Guest Permissions (Grouped M3 Expressive rows with morphing squircle icon badges)
            addSectionLabel(ctx, de ? "Gäste-Berechtigungen" : "Guest Permissions");
            boolean allowCtrl = st.permissions != null ? st.permissions.allowGuestPlaybackControl : JamConfig.isAllowGuestPlaybackControl();
            boolean allowNext = st.permissions != null ? st.permissions.allowGuestPlayNext : JamConfig.isAllowGuestPlayNext();
            boolean allowEdit = st.permissions != null ? st.permissions.allowGuestQueueEdit : JamConfig.isAllowGuestQueueEdit();

            ExpressiveSwitchView[] swHolder = new ExpressiveSwitchView[3];
            LinearLayout permRow0 = permissionRow(ctx, 0, 3, PatchSettingsIcons.ICON_PLAYER,
                    de ? "Wiedergabe steuern" : "Control playback",
                    de ? "Play, Pause, Skip & Titel starten" : "Play, pause, skip & jump to tracks",
                    allowCtrl, swHolder, 0, val -> {
                        JamConfig.setAllowGuestPlaybackControl(val);
                        updatePermissionBadgeVisual(0, val);
                        JamSessionManager.updateHostPermissions();
                    });
            LinearLayout permRow1 = permissionRow(ctx, 1, 3, PatchSettingsIcons.ICON_QUEUE,
                    de ? "„Als Nächstes“ erlauben" : "Allow Play Next",
                    de ? "Gäste setzen Songs direkt nach vorn" : "Insert tracks right after current",
                    allowNext, swHolder, 1, val -> {
                        JamConfig.setAllowGuestPlayNext(val);
                        updatePermissionBadgeVisual(1, val);
                        JamSessionManager.updateHostPermissions();
                    });
            LinearLayout permRow2 = permissionRow(ctx, 2, 3, PatchSettingsIcons.ICON_SLIDER,
                    de ? "Alle Songs entfernen" : "Edit any queue item",
                    de ? "Sonst nur eigene hinzugefügte Songs" : "Otherwise only remove own tracks",
                    allowEdit, swHolder, 2, val -> {
                        JamConfig.setAllowGuestQueueEdit(val);
                        updatePermissionBadgeVisual(2, val);
                        JamSessionManager.updateHostPermissions();
                    });
            swPlayback = swHolder[0];
            swPlayNext = swHolder[1];
            swQueueEdit = swHolder[2];

            addGroupedRow(permRow0, 3);
            addGroupedRow(permRow1, 3);
            addGroupedRow(permRow2, 16);

            // 3. Participants (TIDAL avatars & names + tonal role pills, updated in-place)
            participantsSectionLabel = addSectionLabel(ctx,
                    (de ? "Teilnehmer (" : "Participants (") + st.participants.size() + ")");
            participantsContainer = new LinearLayout(ctx);
            participantsContainer.setOrientation(LinearLayout.VERTICAL);
            addWithGap(participantsContainer, 16);
            populateParticipantsInto(ctx, participantsContainer, st.participants, true);

            // 4. Optional battery-optimization tip card for multi-hour Deep Doze / sleep survival
            try {
                PowerManager pm = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
                if (pm != null && !pm.isIgnoringBatteryOptimizations(activity.getPackageName())) {
                    LinearLayout batCard = new LinearLayout(ctx);
                    batCard.setOrientation(LinearLayout.HORIZONTAL);
                    batCard.setGravity(Gravity.CENTER_VERTICAL);
                    batCard.setClickable(true);
                    batCard.setFocusable(true);
                    batCard.setPadding(dp(14), dp(11), dp(14), dp(11));
                    batCard.setBackground(ripple(rounded(pal.surfaceHigh, 18f, false), pal.primary));
                    ExpressiveMediaStyleKit.attachSpringPressEffect(batCard);

                    TextView batText = new TextView(ctx);
                    batText.setText(de
                            ? "Im Standby stabil halten: Akku für TIDAL auf „Uneingeschränkt“ stellen"
                            : "Keep active while sleeping: Set TIDAL battery usage to Unrestricted");
                    batText.setTextColor(pal.onSurfaceVar);
                    batText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
                    batCard.addView(batText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    TextView batCta = new TextView(ctx);
                    batCta.setText(de ? "Öffnen" : "Open");
                    batCta.setTextColor(pal.primary);
                    batCta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    batCta.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    LinearLayout.LayoutParams bcLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    bcLp.setMarginStart(dp(10));
                    batCard.addView(batCta, bcLp);

                    batCard.setOnClickListener(v -> {
                        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        try {
                            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:" + activity.getPackageName()));
                            activity.startActivity(i);
                        } catch (Throwable ignored) {
                        }
                    });
                    addWithGap(batCard, 12);
                }
            } catch (Throwable ignored) {
            }

            // 5. End Jam button (full-width 52dp tonal destructive pill with icon)
            LinearLayout endBtn = iconPillButtonFull(
                    ctx,
                    PatchSettingsIcons.create(PatchSettingsIcons.ICON_POWER, dp(19), pal.onErrorContainer),
                    de ? "Jam beenden" : "End Jam",
                    pal.errorContainer,
                    pal.onErrorContainer,
                    52f
            );
            endBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.REJECT);
                JamSessionManager.stopSession();
            });
            addWithGap(endBtn, 4);
        }

        private void flashCodeCopied() {
            if (roomCodeCopyIcon == null) return;
            if (pendingCodeReset != null) MAIN.removeCallbacks(pendingCodeReset);
            roomCodeCopyIcon.setImageDrawable(new TinyGlyphDrawable(TinyGlyphDrawable.CHECK, pal.primary));
            pendingCodeReset = () -> {
                if (roomCodeCopyIcon != null) {
                    roomCodeCopyIcon.setImageDrawable(new TinyGlyphDrawable(TinyGlyphDrawable.COPY, pal.onSurfaceVar));
                }
            };
            MAIN.postDelayed(pendingCodeReset, 1400L);
        }

        private void flashLinkCopied() {
            if (copyBtnIcon == null || copyBtnLabel == null || copyBtnWrap == null) return;
            if (pendingCopyReset != null) MAIN.removeCallbacks(pendingCopyReset);
            float outerR = 24f * density;
            float innerR = 6f * density;
            float[] leftRadii = new float[]{outerR, outerR, innerR, innerR, innerR, innerR, outerR, outerR};
            copyBtnIcon.setImageDrawable(new TinyGlyphDrawable(TinyGlyphDrawable.CHECK, pal.onPrimaryContainer));
            copyBtnLabel.setText(de ? "Kopiert" : "Copied");
            copyBtnLabel.setTextColor(pal.onPrimaryContainer);
            copyBtnWrap.setBackground(rippleRadii(roundedRadii(pal.primaryContainer, leftRadii), pal.primary, leftRadii));
            pendingCopyReset = () -> {
                if (copyBtnIcon != null && copyBtnLabel != null && copyBtnWrap != null) {
                    copyBtnIcon.setImageDrawable(new TinyGlyphDrawable(TinyGlyphDrawable.COPY, pal.onSecondaryContainer));
                    copyBtnLabel.setText(de ? "Link kopieren" : "Copy link");
                    copyBtnLabel.setTextColor(pal.onSecondaryContainer);
                    copyBtnWrap.setBackground(rippleRadii(roundedRadii(pal.secondaryContainer, leftRadii), pal.onSecondaryContainer, leftRadii));
                }
            };
            MAIN.postDelayed(pendingCopyReset, 1400L);
        }

        private String getCurrentShareUrl() {
            JamSessionState cur = JamSessionManager.getCurrentState();
            if (cur == null) return qrCachedUrl;
            return (cur.lanUrl != null && !cur.lanUrl.isEmpty()) ? cur.lanUrl : cur.relayRoomUrl;
        }

        // ---- GUEST VIEW (Variant B) ----

        private void buildGuestView(Context ctx, JamSessionState st) {
            // Host Now Playing hero card (28dp radius, 64dp cover + bottom-right avatar badge)
            LinearLayout np = card(ctx, pal.cardBg, 28f, 15f);

            LinearLayout npRow = new LinearLayout(ctx);
            npRow.setOrientation(LinearLayout.HORIZONTAL);
            npRow.setGravity(Gravity.CENTER_VERTICAL);

            guestNpCover = new ImageView(ctx);
            guestNpCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
            guestNpCover.setBackground(rounded(pal.surfaceHigh, 16f, false));
            guestNpCover.setClipToOutline(true);
            guestNpCover.setOutlineProvider(roundRectProvider(16f * density));
            LinearLayout.LayoutParams cvLp = new LinearLayout.LayoutParams(dp(64), dp(64));
            cvLp.setMarginEnd(dp(13));
            npRow.addView(guestNpCover, cvLp);

            LinearLayout meta = new LinearLayout(ctx);
            meta.setOrientation(LinearLayout.VERTICAL);
            guestNpTitle = new TextView(ctx);
            guestNpTitle.setTextColor(pal.onSurface);
            guestNpTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
            guestNpTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            guestNpTitle.setSingleLine(true);
            guestNpTitle.setEllipsize(TextUtils.TruncateAt.END);
            meta.addView(guestNpTitle);

            guestNpArtist = new TextView(ctx);
            guestNpArtist.setTextColor(pal.onSurfaceVar);
            guestNpArtist.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            guestNpArtist.setSingleLine(true);
            guestNpArtist.setEllipsize(TextUtils.TruncateAt.END);
            meta.addView(guestNpArtist);

            guestNpAddedByPill = new TextView(ctx);
            guestNpAddedByPill.setTextColor(pal.onPrimaryContainer);
            guestNpAddedByPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            guestNpAddedByPill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            guestNpAddedByPill.setPadding(dp(9), dp(3), dp(9), dp(3));
            guestNpAddedByPill.setSingleLine(true);
            guestNpAddedByPill.setEllipsize(TextUtils.TruncateAt.END);
            guestNpAddedByPill.setBackground(rounded(pal.primaryContainer, 100f, false));
            LinearLayout.LayoutParams byLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            byLp.topMargin = dp(5);
            meta.addView(guestNpAddedByPill, byLp);

            npRow.addView(meta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            np.addView(npRow);

            // Playback controls (46dp Prev/Next + 76x50dp Play/Pause)
            guestNpControls = new LinearLayout(ctx);
            guestNpControls.setOrientation(LinearLayout.HORIZONTAL);
            guestNpControls.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.topMargin = dp(13);

            FrameLayout prev = circleGlyphButton(ctx,
                    new TinyGlyphDrawable(TinyGlyphDrawable.PREV, pal.onSurface),
                    pal.surfaceHigh, 46f, pal.primary);
            prev.setContentDescription(de ? "Vorheriger Titel" : "Previous track");
            prev.setOnClickListener(v -> sendPlayback("previous"));

            guestNpPlayIcon = new ImageView(ctx);
            FrameLayout play = new FrameLayout(ctx);
            play.setClickable(true);
            play.setFocusable(true);
            play.setBackground(ripple(rounded(pal.primary, 100f, false), pal.onPrimary));
            play.setContentDescription(de ? "Wiedergabe umschalten" : "Toggle playback");
            ExpressiveMediaStyleKit.attachSpringPressEffect(play);
            play.addView(guestNpPlayIcon, new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));
            play.setOnClickListener(v -> sendPlayback("toggle"));
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(76), dp(50));
            pLp.setMarginStart(dp(12));
            pLp.setMarginEnd(dp(12));

            FrameLayout next = circleGlyphButton(ctx,
                    new TinyGlyphDrawable(TinyGlyphDrawable.NEXT, pal.onSurface),
                    pal.surfaceHigh, 46f, pal.primary);
            next.setContentDescription(de ? "Nächster Titel" : "Next track");
            next.setOnClickListener(v -> sendPlayback("next"));

            guestNpControls.addView(prev, new LinearLayout.LayoutParams(dp(46), dp(46)));
            guestNpControls.addView(play, pLp);
            guestNpControls.addView(next, new LinearLayout.LayoutParams(dp(46), dp(46)));
            np.addView(guestNpControls, cLp);

            patchGuestNowPlayingInPlace(st);
            addWithGap(np, 12);

            // Connected M3 Expressive segmented toggle with leading icons: Queue | Search & Add
            LinearLayout tabs = new LinearLayout(ctx);
            tabs.setOrientation(LinearLayout.HORIZONTAL);
            float outerR = 24f * density;
            float innerR = 6f * density;
            float[] leftRadii = guestTab == 0
                    ? new float[]{outerR, outerR, outerR, outerR, outerR, outerR, outerR, outerR}
                    : new float[]{outerR, outerR, innerR, innerR, innerR, innerR, outerR, outerR};
            float[] rightRadii = guestTab == 1
                    ? new float[]{outerR, outerR, outerR, outerR, outerR, outerR, outerR, outerR}
                    : new float[]{innerR, innerR, outerR, outerR, outerR, outerR, innerR, innerR};

            LinearLayout tQ = iconPillButton(
                    ctx,
                    PatchSettingsIcons.create(PatchSettingsIcons.ICON_QUEUE, dp(18),
                            guestTab == 0 ? pal.onPrimary : pal.onSurfaceVar),
                    de ? "Warteschlange" : "Queue",
                    guestTab == 0 ? pal.primary : pal.cardBg,
                    guestTab == 0 ? pal.onPrimary : pal.onSurfaceVar,
                    leftRadii
            );
            tQ.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                guestTab = 0;
                render(true);
            });
            LinearLayout.LayoutParams tQLp = new LinearLayout.LayoutParams(0, dp(46), 1f);
            tQLp.setMarginEnd(dp(3));

            LinearLayout tS = iconPillButton(
                    ctx,
                    PatchSettingsIcons.create(PatchSettingsIcons.ICON_SEARCH, dp(18),
                            guestTab == 1 ? pal.onPrimary : pal.onSurfaceVar),
                    de ? "Suchen" : "Search & Add",
                    guestTab == 1 ? pal.primary : pal.cardBg,
                    guestTab == 1 ? pal.onPrimary : pal.onSurfaceVar,
                    rightRadii
            );
            tS.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                guestTab = 1;
                render(true);
            });
            LinearLayout.LayoutParams tSLp = new LinearLayout.LayoutParams(0, dp(46), 1f);
            tSLp.setMarginStart(dp(3));

            tabs.addView(tQ, tQLp);
            tabs.addView(tS, tSLp);
            addWithGap(tabs, 12);

            if (guestTab == 0) {
                buildGuestQueueList(ctx, st);
                addSectionLabel(ctx, (de ? "Teilnehmer (" : "Participants (") + st.participants.size() + ")");
                LinearLayout pBox = new LinearLayout(ctx);
                pBox.setOrientation(LinearLayout.VERTICAL);
                populateParticipantsInto(ctx, pBox, st.participants, false);
                addWithGap(pBox, 10);
            } else {
                buildGuestSearchPane(ctx, st);
            }

            TextView tip = new TextView(ctx);
            tip.setText(de
                    ? "Tipp: Wische Songs in TIDAL oder tippe \u22EE \u2192 „Zu Jam-Warteschlange hinzufügen“."
                    : "Tip: Swipe any track in TIDAL or tap \u22EE \u2192 Add to Jam queue.");
            tip.setTextColor(pal.onSurfaceVar);
            tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            tip.setGravity(Gravity.CENTER);
            tip.setPadding(dp(8), dp(2), dp(8), dp(12));
            content.addView(tip);

            LinearLayout leaveBtn = iconPillButtonFull(
                    ctx,
                    PatchSettingsIcons.create(PatchSettingsIcons.ICON_POWER, dp(19), pal.onErrorContainer),
                    de ? "Jam verlassen" : "Leave Jam",
                    pal.errorContainer,
                    pal.onErrorContainer,
                    52f
            );
            leaveBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.REJECT);
                JamSessionManager.stopSession();
            });
            addWithGap(leaveBtn, 4);
        }

        private void patchGuestNowPlayingInPlace(JamSessionState st) {
            if (guestNpTitle == null || st == null) return;
            JamTrack cur = st.currentTrack;
            if (guestNpCover != null) {
                loadCoverInto(guestNpCover, cur != null ? cur.coverUuid : "");
            }
            guestNpTitle.setText(cur != null && !cur.title.isEmpty()
                    ? cur.title
                    : (de ? "Gerade läuft nichts" : "Nothing playing"));
            if (guestNpArtist != null) {
                boolean hasArtist = cur != null && !cur.artist.isEmpty();
                guestNpArtist.setVisibility(hasArtist ? View.VISIBLE : View.GONE);
                if (hasArtist) guestNpArtist.setText(cur.artist);
            }
            if (guestNpAddedByPill != null) {
                boolean hasBy = cur != null && cur.addedBy != null && !cur.addedBy.isEmpty();
                guestNpAddedByPill.setVisibility(hasBy ? View.VISIBLE : View.GONE);
                if (hasBy) guestNpAddedByPill.setText((de ? "Von " : "by ") + cur.addedBy);
            }
            boolean allowCtrl = st.permissions != null && st.permissions.allowGuestPlaybackControl;
            if (guestNpControls != null) {
                guestNpControls.setVisibility(allowCtrl ? View.VISIBLE : View.GONE);
            }
            if (guestNpPlayIcon != null) {
                guestNpPlayIcon.setImageDrawable(new TinyGlyphDrawable(
                        st.isPlaying ? TinyGlyphDrawable.PAUSE : TinyGlyphDrawable.PLAY, pal.onPrimary));
            }
        }

        private void buildGuestQueueList(Context ctx, JamSessionState st) {
            List<JamTrack> upcoming = new ArrayList<>();
            if (st.queue != null) {
                for (JamTrack t : st.queue) {
                    if (!t.isCurrent) upcoming.add(t);
                }
            }
            if (upcoming.isEmpty()) {
                LinearLayout em = card(ctx, pal.cardBg, 24f, 18f);
                em.setGravity(Gravity.CENTER_HORIZONTAL);
                ExpressiveShapeBadgeView badge = new ExpressiveShapeBadgeView(
                        ctx,
                        ExpressiveCoverShapes.SHAPE_CLOVER_4,
                        pal.surfaceHigh,
                        PatchSettingsIcons.create(PatchSettingsIcons.ICON_QUEUE, dp(22), pal.onSurfaceVar),
                        dp(22)
                );
                em.addView(badge, new LinearLayout.LayoutParams(dp(46), dp(46)));

                TextView tv = new TextView(ctx);
                tv.setText(de ? "Noch keine weiteren Songs in der Warteschlange." : "No upcoming tracks in queue yet.");
                tv.setTextColor(pal.onSurfaceVar);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                tv.setGravity(Gravity.CENTER);
                tv.setPadding(0, dp(10), 0, dp(12));
                em.addView(tv);

                TextView searchCta = pillButton(ctx, de ? "Song suchen" : "Search tracks",
                        pal.primaryContainer, pal.onPrimaryContainer, 40f);
                searchCta.setPadding(dp(18), dp(8), dp(18), dp(8));
                searchCta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                searchCta.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    guestTab = 1;
                    render(true);
                });
                em.addView(searchCta, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                addWithGap(em, 14);
                return;
            }
            String myPid = JamSessionManager.getGuestParticipantId();
            boolean allowEdit = st.permissions != null && st.permissions.allowGuestQueueEdit;
            boolean allowCtrl = st.permissions != null && st.permissions.allowGuestPlaybackControl;
            int shown = Math.min(25, upcoming.size());

            for (int i = 0; i < shown; i++) {
                JamTrack t = upcoming.get(i);
                LinearLayout row = groupedRow(ctx, i, shown, pal.cardBg, 22f, 6f);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(10), dp(10), dp(10));

                FrameLayout coverWrap = new FrameLayout(ctx);
                ImageView cover = new ImageView(ctx);
                cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
                cover.setBackground(rounded(pal.surfaceHigh, 11f, false));
                cover.setOutlineProvider(roundRectProvider(11f * density));
                cover.setClipToOutline(true);
                loadCoverInto(cover, t.coverUuid);
                coverWrap.addView(cover, new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.CENTER));

                if (t.addedBy != null && !t.addedBy.isEmpty()) {
                    JamAvatarCache.AddedByAvatarBadgeDrawable badgeDr =
                            new JamAvatarCache.AddedByAvatarBadgeDrawable(density, 1.5f);
                    ImageView badgeView = new ImageView(ctx);
                    badgeView.setImageDrawable(badgeDr);
                    badgeDr.update(
                            t.addedBy,
                            t.addedByAvatarUrl,
                            pal.cardBg,
                            JamAvatarCache.resolveFallbackBg(t.addedBy, pal.primaryContainer),
                            JamAvatarCache.resolveFallbackFg(t.addedBy, pal.onPrimaryContainer),
                            badgeView
                    );
                    FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(
                            dp(19), dp(19), Gravity.BOTTOM | Gravity.END);
                    coverWrap.addView(badgeView, bLp);
                }

                LinearLayout.LayoutParams cwLp = new LinearLayout.LayoutParams(dp(48), dp(48));
                cwLp.setMarginEnd(dp(10));
                row.addView(coverWrap, cwLp);

                LinearLayout meta = new LinearLayout(ctx);
                meta.setOrientation(LinearLayout.VERTICAL);
                TextView title = new TextView(ctx);
                title.setText(t.title);
                title.setTextColor(pal.onSurface);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                title.setSingleLine(true);
                title.setEllipsize(TextUtils.TruncateAt.END);
                meta.addView(title);

                String by = (t.addedBy != null && !t.addedBy.isEmpty()) ? (" · " + t.addedBy) : "";
                TextView sub = new TextView(ctx);
                sub.setText(t.artist + by);
                sub.setTextColor(pal.onSurfaceVar);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
                sub.setSingleLine(true);
                sub.setEllipsize(TextUtils.TruncateAt.END);
                meta.addView(sub);
                row.addView(meta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (allowCtrl) {
                    FrameLayout play = circleGlyphButton(ctx,
                            new TinyGlyphDrawable(TinyGlyphDrawable.PLAY, pal.onSurface),
                            pal.surfaceHigh, 34f, pal.primary);
                    play.setContentDescription(de ? "Titel abspielen" : "Play track");
                    play.setOnClickListener(v -> JamSessionManager.guestPlayQueueIndex(t.queueIndex, null));
                    LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(34), dp(34));
                    pLp.setMarginStart(dp(6));
                    row.addView(play, pLp);
                }
                boolean canDel = allowEdit || (!myPid.isEmpty() && myPid.equals(t.addedById));
                if (canDel) {
                    FrameLayout del = circleGlyphButton(ctx,
                            new TinyGlyphDrawable(TinyGlyphDrawable.CLOSE, pal.onErrorContainer),
                            pal.errorContainer, 34f, pal.error);
                    del.setContentDescription(de ? "Entfernen" : "Remove");
                    del.setOnClickListener(v -> JamSessionManager.guestRemoveTrack(t.queueIndex, t.queueUid, new JamSessionManager.Callback() {
                        @Override
                        public void onSuccess() {
                        }

                        @Override
                        public void onError(String message) {
                            toast(message);
                        }
                    }));
                    LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(34), dp(34));
                    dLp.setMarginStart(dp(6));
                    row.addView(del, dLp);
                }
                addGroupedRow(row, i == shown - 1 ? 14 : 3);
            }
        }

        private void buildGuestSearchPane(Context ctx, JamSessionState st) {
            // Pill search bar (50dp height, 26dp radius) with leading search icon + trailing clear button
            LinearLayout searchWrap = new LinearLayout(ctx);
            searchWrap.setOrientation(LinearLayout.HORIZONTAL);
            searchWrap.setGravity(Gravity.CENTER_VERTICAL);
            searchWrap.setPadding(dp(16), 0, dp(8), 0);
            searchWrap.setBackground(rounded(pal.surfaceHigh, 26f, false));

            ImageView sIcon = new ImageView(ctx);
            sIcon.setImageDrawable(PatchSettingsIcons.create(
                    PatchSettingsIcons.ICON_SEARCH, dp(20), pal.onSurfaceVar));
            LinearLayout.LayoutParams siLp = new LinearLayout.LayoutParams(dp(20), dp(20));
            siLp.setMarginEnd(dp(10));
            searchWrap.addView(sIcon, siLp);

            EditText search = new EditText(ctx);
            search.setHint(de ? "Songs auf TIDAL suchen…" : "Search TIDAL songs…");
            search.setSingleLine(true);
            search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            search.setTextColor(pal.onSurface);
            search.setHintTextColor(withAlpha(pal.onSurfaceVar, 0x99));
            search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            search.setBackground(null);
            search.setPadding(0, dp(10), 0, dp(10));
            search.setText(lastSearchQuery);
            search.setSelection(lastSearchQuery.length());
            searchWrap.addView(search, new LinearLayout.LayoutParams(0, dp(50), 1f));

            FrameLayout clearBtn = circleGlyphButton(ctx,
                    new TinyGlyphDrawable(TinyGlyphDrawable.CLOSE, pal.onSurfaceVar),
                    Color.TRANSPARENT, 34f, pal.primary);
            clearBtn.setContentDescription(de ? "Suche leeren" : "Clear search");
            clearBtn.setVisibility(lastSearchQuery.isEmpty() ? View.GONE : View.VISIBLE);
            clearBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                search.setText("");
            });
            searchWrap.addView(clearBtn, new LinearLayout.LayoutParams(dp(34), dp(34)));

            LinearLayout resultsBox = new LinearLayout(ctx);
            resultsBox.setOrientation(LinearLayout.VERTICAL);

            Runnable renderResults = () -> {
                resultsBox.removeAllViews();
                if (searching) {
                    LinearLayout box = card(ctx, pal.cardBg, 22f, 20f);
                    box.setGravity(Gravity.CENTER_HORIZONTAL);
                    ImageView loader = createLoadingView(ctx, 40, true, pal.onPrimaryContainer, pal.primaryContainer);
                    box.addView(loader, new LinearLayout.LayoutParams(dp(40), dp(40)));
                    TextView tv = new TextView(ctx);
                    tv.setText(de ? "Suche läuft…" : "Searching…");
                    tv.setTextColor(pal.onSurfaceVar);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    tv.setPadding(0, dp(10), 0, 0);
                    box.addView(tv);
                    resultsBox.addView(box);
                    return;
                }
                if (searchResults.isEmpty()) {
                    LinearLayout em = card(ctx, pal.cardBg, 22f, 18f);
                    TextView tv = new TextView(ctx);
                    tv.setText(lastSearchQuery.isEmpty()
                            ? (de ? "Tippe einen Song oder Artist ein." : "Type a song or artist to search.")
                            : (de ? "Keine Ergebnisse gefunden." : "No tracks found."));
                    tv.setTextColor(pal.onSurfaceVar);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                    tv.setGravity(Gravity.CENTER);
                    em.addView(tv);
                    resultsBox.addView(em);
                    return;
                }
                boolean allowNext = st.permissions != null && st.permissions.allowGuestPlayNext;
                int count = searchResults.size();
                for (int i = 0; i < count; i++) {
                    JamTrack track = searchResults.get(i);
                    LinearLayout row = groupedRow(ctx, i, count, pal.cardBg, 22f, 6f);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(12), dp(10), dp(10), dp(10));

                    ImageView cover = new ImageView(ctx);
                    cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    cover.setBackground(rounded(pal.surfaceHigh, 10f, false));
                    cover.setOutlineProvider(roundRectProvider(10f * density));
                    cover.setClipToOutline(true);
                    loadCoverInto(cover, track.coverUuid);
                    LinearLayout.LayoutParams cvLp = new LinearLayout.LayoutParams(dp(42), dp(42));
                    cvLp.setMarginEnd(dp(10));
                    row.addView(cover, cvLp);

                    LinearLayout meta = new LinearLayout(ctx);
                    meta.setOrientation(LinearLayout.VERTICAL);
                    TextView t = new TextView(ctx);
                    t.setText(track.displayTitle());
                    t.setTextColor(pal.onSurface);
                    t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                    t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    t.setSingleLine(true);
                    t.setEllipsize(TextUtils.TruncateAt.END);
                    meta.addView(t);

                    TextView a = new TextView(ctx);
                    a.setText(track.artist + (track.durationSec > 0 ? " · " + formatSec(track.durationSec) : ""));
                    a.setTextColor(pal.onSurfaceVar);
                    a.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    a.setSingleLine(true);
                    a.setEllipsize(TextUtils.TruncateAt.END);
                    meta.addView(a);
                    row.addView(meta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    if (allowNext) {
                        TinyGlyphDrawable nextDr = new TinyGlyphDrawable(TinyGlyphDrawable.PLAY_NEXT, pal.onSurface);
                        FrameLayout nb = circleGlyphButton(ctx, nextDr, pal.surfaceHigh, 36f, pal.primary);
                        nb.setContentDescription(de ? "Als Nächstes abspielen" : "Play next");
                        nb.setOnClickListener(v -> addTrackFromSearch(track, true, nb, nextDr, TinyGlyphDrawable.PLAY_NEXT));
                        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(dp(36), dp(36));
                        nLp.setMarginStart(dp(6));
                        row.addView(nb, nLp);
                    }
                    TinyGlyphDrawable addDr = new TinyGlyphDrawable(TinyGlyphDrawable.PLUS, pal.onPrimaryContainer);
                    FrameLayout ab = circleGlyphButton(ctx, addDr, pal.primaryContainer, 36f, pal.primary);
                    ab.setContentDescription(de ? "Zur Warteschlange hinzufügen" : "Add to queue");
                    ab.setOnClickListener(v -> addTrackFromSearch(track, false, ab, addDr, TinyGlyphDrawable.PLUS));
                    LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(dp(36), dp(36));
                    aLp.setMarginStart(dp(6));
                    row.addView(ab, aLp);

                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rLp.bottomMargin = (i == count - 1) ? 0 : dp(3);
                    resultsBox.addView(row, rLp);
                }
            };

            search.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    String q = s != null ? s.toString().trim() : "";
                    lastSearchQuery = q;
                    clearBtn.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
                    if (pendingSearch != null) MAIN.removeCallbacks(pendingSearch);
                    if (q.isEmpty()) {
                        searching = false;
                        searchResults = new ArrayList<>();
                        renderResults.run();
                        return;
                    }
                    pendingSearch = () -> {
                        searching = true;
                        renderResults.run();
                        JamSessionManager.guestSearch(q, 20, new JamSessionManager.SearchCallback() {
                            @Override
                            public void onResults(List<JamTrack> tracks) {
                                if (!dialog.isShowing()) return;
                                searching = false;
                                searchResults = tracks != null ? tracks : new ArrayList<>();
                                renderResults.run();
                            }

                            @Override
                            public void onError(String message) {
                                if (!dialog.isShowing()) return;
                                searching = false;
                                toast(message);
                                renderResults.run();
                            }
                        });
                    };
                    MAIN.postDelayed(pendingSearch, 300);
                }
            });

            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
            sLp.bottomMargin = dp(10);
            content.addView(searchWrap, sLp);
            addWithGap(resultsBox, 10);
            renderResults.run();
        }

        private void addTrackFromSearch(JamTrack track, boolean playNext, FrameLayout btn, TinyGlyphDrawable icon, int origKind) {
            btn.setEnabled(false);
            JamSessionManager.guestAddTrack(track, playNext, new JamSessionManager.Callback() {
                @Override
                public void onSuccess() {
                    ImageView iv = (ImageView) btn.getChildAt(0);
                    iv.setImageDrawable(new TinyGlyphDrawable(TinyGlyphDrawable.CHECK, pal.onPrimary));
                    btn.setBackground(ripple(rounded(pal.primary, 100f, false), pal.onPrimary));
                    toast(de
                            ? (playNext ? "Als Nächstes eingereiht" : "Zur Jam-Warteschlange hinzugefügt")
                            : (playNext ? "Queued to play next" : "Added to Jam queue"));
                    MAIN.postDelayed(() -> {
                        iv.setImageDrawable(icon);
                        btn.setBackground(ripple(rounded(
                                origKind == TinyGlyphDrawable.PLUS ? pal.primaryContainer : pal.surfaceHigh, 100f, false), pal.primary));
                        btn.setEnabled(true);
                    }, 1200);
                }

                @Override
                public void onError(String message) {
                    btn.setEnabled(true);
                    toast(message);
                }
            });
        }

        private void sendPlayback(String action) {
            JamSessionManager.guestPlaybackControl(action, 0, new JamSessionManager.Callback() {
                @Override
                public void onSuccess() {
                }

                @Override
                public void onError(String message) {
                    toast(message);
                }
            });
        }

        // ---- Shared Builders ----

        private void populateParticipantsInto(
                Context ctx,
                LinearLayout container,
                List<JamParticipant> list,
                boolean canKick
        ) {
            if (container == null || list == null) return;
            StringBuilder sig = new StringBuilder();
            sig.append(canKick ? '1' : '0').append('|');
            for (JamParticipant p : list) {
                sig.append(p.id).append(':').append(p.name).append(':').append(p.role)
                        .append(':').append(p.clientType).append(':').append(p.avatarUrl).append(',');
            }
            String s = sig.toString();
            if (s.equals(lastParticipantsSig) && container.getChildCount() > 0) {
                return;
            }
            lastParticipantsSig = s;

            if (participantsSectionLabel != null) {
                participantsSectionLabel.setText((de ? "Teilnehmer (" : "Participants (") + list.size() + ")");
            }
            container.removeAllViews();
            int count = list.size();
            for (int i = 0; i < count; i++) {
                JamParticipant p = list.get(i);
                LinearLayout row = groupedRow(ctx, i, count, pal.cardBg, 22f, 6f);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(10), dp(12), dp(10));

                JamAvatarCache.AddedByAvatarBadgeDrawable avDr =
                        new JamAvatarCache.AddedByAvatarBadgeDrawable(density, 0f);
                ImageView avatarIv = new ImageView(ctx);
                avatarIv.setImageDrawable(avDr);
                avDr.update(
                        p.name,
                        p.avatarUrl,
                        Color.TRANSPARENT,
                        JamAvatarCache.resolveFallbackBg(p.name, pal.primaryContainer),
                        JamAvatarCache.resolveFallbackFg(p.name, pal.onPrimaryContainer),
                        avatarIv
                );
                LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(38), dp(38));
                avLp.setMarginEnd(dp(12));
                row.addView(avatarIv, avLp);

                LinearLayout meta = new LinearLayout(ctx);
                meta.setOrientation(LinearLayout.VERTICAL);
                TextView nameTv = new TextView(ctx);
                nameTv.setText(p.name);
                nameTv.setTextColor(pal.onSurface);
                nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                nameTv.setTypeface(Typeface.create("sans-serif-medium", "host".equals(p.role) ? Typeface.BOLD : Typeface.NORMAL));
                nameTv.setSingleLine(true);
                nameTv.setEllipsize(TextUtils.TruncateAt.END);
                meta.addView(nameTv);

                // Tonal role pill
                boolean isHost = "host".equals(p.role);
                String roleStr = isHost
                        ? "Host"
                        : ("app".equals(p.clientType) ? "MaterialTidal" : (de ? "Browser" : "Web"));
                TextView rolePill = new TextView(ctx);
                rolePill.setText(roleStr);
                rolePill.setTextColor(isHost ? pal.onPrimaryContainer : pal.onSurfaceVar);
                rolePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.8f);
                rolePill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                rolePill.setPadding(dp(8), dp(2), dp(8), dp(2));
                rolePill.setBackground(rounded(isHost ? pal.primaryContainer : pal.surfaceHigh, 100f, false));
                LinearLayout.LayoutParams rpLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rpLp.topMargin = dp(3);
                meta.addView(rolePill, rpLp);

                row.addView(meta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (canKick && !isHost) {
                    FrameLayout kick = circleGlyphButton(ctx,
                            new TinyGlyphDrawable(TinyGlyphDrawable.CLOSE, pal.onErrorContainer),
                            pal.errorContainer, 34f, pal.error);
                    kick.setContentDescription(de ? "Teilnehmer entfernen" : "Remove participant");
                    kick.setOnClickListener(v -> {
                        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        JamSessionManager.kickParticipant(p.id);
                    });
                    row.addView(kick, new LinearLayout.LayoutParams(dp(34), dp(34)));
                }

                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rLp.bottomMargin = (i == count - 1) ? 0 : dp(3);
                container.addView(row, rLp);
            }
        }

        private interface BoolConsumer {
            void accept(boolean value);
        }

        private LinearLayout permissionRow(
                Context ctx,
                int index,
                int total,
                int iconId,
                String title,
                String subtitle,
                boolean checked,
                ExpressiveSwitchView[] swHolder,
                int swIndex,
                BoolConsumer onChange
        ) {
            LinearLayout row = groupedRow(ctx, index, total, pal.cardBg, 22f, 6f);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setClickable(true);
            row.setFocusable(true);
            row.setPadding(dp(14), dp(12), dp(14), dp(12));

            FrameLayout badge = new FrameLayout(ctx);
            badge.setBackground(rounded(checked ? pal.primaryContainer : pal.surfaceHigh, 12f, false));
            PatchSettingsIcons.SettingsVectorDrawable dr = PatchSettingsIcons.create(
                    iconId, dp(20), checked ? pal.onPrimaryContainer : pal.onSurfaceVar);
            ImageView iv = new ImageView(ctx);
            iv.setImageDrawable(dr);
            badge.addView(iv, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
            permIconBadges[swIndex] = badge;
            permIconDrawables[swIndex] = dr;
            LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(36), dp(36));
            iLp.setMarginEnd(dp(12));
            row.addView(badge, iLp);

            LinearLayout col = new LinearLayout(ctx);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView t = new TextView(ctx);
            t.setText(title);
            t.setTextColor(pal.onSurface);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.8f);
            t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            col.addView(t);

            TextView s = new TextView(ctx);
            s.setText(subtitle);
            s.setTextColor(pal.onSurfaceVar);
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            col.addView(s);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final boolean[] state = new boolean[]{checked};
            final ExpressiveSwitchView sw = new ExpressiveSwitchView(ctx, pal.widgetPalette, density, checked);
            sw.setClickable(false);
            swHolder[swIndex] = sw;
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(52), dp(32));
            swLp.setMarginStart(dp(8));
            row.addView(sw, swLp);

            row.setOnTouchListener((v, ev) -> {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        sw.setPressedVisual(true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        sw.setPressedVisual(false);
                        break;
                }
                return false;
            });
            row.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                state[0] = !state[0];
                sw.setChecked(state[0], true);
                onChange.accept(state[0]);
            });
            return row;
        }

        private ImageView createLoadingView(Context ctx, int sizeDp, boolean contained, int shapeColor, int containerColor) {
            ImageView iv = new ImageView(ctx);
            ExpressiveLoadingIndicatorDrawable dr =
                    new ExpressiveLoadingIndicatorDrawable(ctx, contained, shapeColor, containerColor);
            iv.setImageDrawable(dr);
            iv.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    if (v.getVisibility() == View.VISIBLE) {
                        dr.start();
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    dr.stop();
                }
            });
            return iv;
        }

        private void setSpinnerVisible(ImageView spinner, boolean visible) {
            if (spinner == null) return;
            spinner.setVisibility(visible ? View.VISIBLE : View.GONE);
            Drawable d = spinner.getDrawable();
            if (d instanceof ExpressiveLoadingIndicatorDrawable) {
                ExpressiveLoadingIndicatorDrawable dr = (ExpressiveLoadingIndicatorDrawable) d;
                if (visible && spinner.isAttachedToWindow()) {
                    dr.start();
                } else {
                    dr.stop();
                }
            }
        }

        private LinearLayout groupedRow(Context ctx, int index, int total, int color, float outerDp, float innerDp) {
            LinearLayout box = new LinearLayout(ctx);
            float o = outerDp * density;
            float n = innerDp * density;
            float top = (total <= 1 || index == 0) ? o : n;
            float bot = (total <= 1 || index == total - 1) ? o : n;
            float[] radii = new float[]{top, top, top, top, bot, bot, bot, bot};
            box.setBackground(rippleRadii(roundedRadii(color, radii), pal.primary, radii));
            return box;
        }

        private LinearLayout card(Context ctx, int color, float radiusDp, float padDp) {
            LinearLayout box = new LinearLayout(ctx);
            box.setOrientation(LinearLayout.VERTICAL);
            int p = dp(padDp);
            box.setPadding(p, p, p, p);
            box.setBackground(rounded(color, radiusDp, false));
            return box;
        }

        private EditText styledInput(Context ctx, String hint) {
            EditText et = new EditText(ctx);
            et.setHint(hint);
            et.setSingleLine(true);
            et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            et.setTextColor(pal.onSurface);
            et.setHintTextColor(withAlpha(pal.onSurfaceVar, 0x99));
            et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            et.setPadding(dp(16), dp(10), dp(16), dp(10));
            et.setBackground(rounded(pal.surfaceHigh, 16f, false));
            return et;
        }

        private TextView pillButton(Context ctx, String label, int bgColor, int fgColor, float heightDp) {
            TextView tv = new TextView(ctx);
            tv.setText(label);
            tv.setGravity(Gravity.CENTER);
            tv.setMinHeight(dp(heightDp));
            tv.setTextColor(fgColor);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setPadding(dp(18), dp(10), dp(18), dp(10));
            tv.setBackground(ripple(rounded(bgColor, 100f, false), fgColor));
            ExpressiveMediaStyleKit.attachSpringPressEffect(tv);
            return tv;
        }

        private LinearLayout iconPillButton(
                Context ctx,
                Drawable icon,
                String label,
                int bgColor,
                int fgColor,
                float[] radii
        ) {
            LinearLayout wrap = new LinearLayout(ctx);
            wrap.setOrientation(LinearLayout.HORIZONTAL);
            wrap.setGravity(Gravity.CENTER);
            wrap.setClickable(true);
            wrap.setFocusable(true);
            wrap.setBackground(rippleRadii(roundedRadii(bgColor, radii), fgColor, radii));
            ExpressiveMediaStyleKit.attachSpringPressEffect(wrap);

            ImageView iv = new ImageView(ctx);
            iv.setImageDrawable(icon);
            LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            iLp.setMarginEnd(dp(7));
            wrap.addView(iv, iLp);

            TextView tv = new TextView(ctx);
            tv.setText(label);
            tv.setTextColor(fgColor);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.6f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            wrap.addView(tv);
            return wrap;
        }

        private LinearLayout iconPillButtonFull(
                Context ctx,
                Drawable icon,
                String label,
                int bgColor,
                int fgColor,
                float heightDp
        ) {
            LinearLayout wrap = new LinearLayout(ctx);
            wrap.setOrientation(LinearLayout.HORIZONTAL);
            wrap.setGravity(Gravity.CENTER);
            wrap.setMinimumHeight(dp(heightDp));
            wrap.setClickable(true);
            wrap.setFocusable(true);
            wrap.setPadding(dp(18), dp(10), dp(18), dp(10));
            wrap.setBackground(ripple(rounded(bgColor, 100f, false), fgColor));
            ExpressiveMediaStyleKit.attachSpringPressEffect(wrap);

            ImageView iv = new ImageView(ctx);
            iv.setImageDrawable(icon);
            LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(19), dp(19));
            iLp.setMarginEnd(dp(8));
            wrap.addView(iv, iLp);

            TextView tv = new TextView(ctx);
            tv.setText(label);
            tv.setTextColor(fgColor);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.2f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setSingleLine(true);
            wrap.addView(tv);
            return wrap;
        }

        private FrameLayout circleGlyphButton(Context ctx, Drawable icon, int bgColor, float sizeDp, int rippleColor) {
            FrameLayout box = new FrameLayout(ctx);
            box.setClickable(true);
            box.setFocusable(true);
            box.setBackground(ripple(rounded(bgColor, 100f, false), rippleColor));
            ExpressiveMediaStyleKit.attachSpringPressEffect(box);
            ImageView iv = new ImageView(ctx);
            iv.setImageDrawable(icon);
            int iconSize = Math.round(sizeDp * 0.50f * density);
            box.addView(iv, new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER));
            return box;
        }

        private TextView addSectionLabel(Context ctx, String text) {
            TextView tv = new TextView(ctx);
            tv.setText(text);
            tv.setTextColor(pal.onSurfaceVar);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setLetterSpacing(0.02f);
            tv.setPadding(dp(8), dp(2), dp(8), dp(7));
            content.addView(tv);
            return tv;
        }

        private void addGroupedRow(View v, float bottomGapDp) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(bottomGapDp);
            content.addView(v, lp);
        }

        private void addWithGap(View v, float bottomGapDp) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(bottomGapDp);
            content.addView(v, lp);
        }

        private GradientDrawable roundedTop(int color, float radiusPx) {
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setColor(color);
            gd.setCornerRadii(new float[]{radiusPx, radiusPx, radiusPx, radiusPx, 0f, 0f, 0f, 0f});
            return gd;
        }

        private GradientDrawable rounded(int color, float radiusDp, boolean topOnly) {
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setColor(color);
            float r = radiusDp * density;
            if (topOnly) {
                gd.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
            } else {
                gd.setCornerRadius(r);
            }
            return gd;
        }

        private GradientDrawable roundedRadii(int color, float[] radii) {
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setColor(color);
            gd.setCornerRadii(radii);
            return gd;
        }

        private RippleDrawable ripple(GradientDrawable content, int tint) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setColor(0xFFFFFFFF);
            mask.setCornerRadius(content.getCornerRadius() > 0 ? content.getCornerRadius() : 100f * density);
            return new RippleDrawable(ColorStateList.valueOf(withAlpha(tint, 0x2E)), content, mask);
        }

        private RippleDrawable rippleRadii(GradientDrawable content, int tint, float[] radii) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setColor(0xFFFFFFFF);
            mask.setCornerRadii(radii);
            return new RippleDrawable(ColorStateList.valueOf(withAlpha(tint, 0x2E)), content, mask);
        }

        private ViewOutlineProvider roundRectProvider(float rPx) {
            return new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), rPx);
                }
            };
        }

        private int dp(float v) {
            return Math.round(v * density);
        }

        private float dpf(float v) {
            return v * density;
        }

        private String readClipboardText() {
            try {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip()) {
                    ClipData clip = cm.getPrimaryClip();
                    if (clip != null && clip.getItemCount() > 0) {
                        CharSequence cs = clip.getItemAt(0).coerceToText(activity);
                        return cs != null ? cs.toString() : null;
                    }
                }
            } catch (Throwable ignored) {
            }
            return null;
        }

        private void copyText(String text) {
            if (text == null || text.isEmpty()) return;
            try {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("TIDAL Jam", text));
                }
            } catch (Throwable ignored) {
            }
        }

        private void shareText(String text) {
            try {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, text);
                activity.startActivity(Intent.createChooser(i, de ? "Jam teilen" : "Share Jam"));
            } catch (Throwable ignored) {
            }
        }

        private void toast(String msg) {
            if (msg == null || msg.isEmpty()) return;
            MAIN.post(() -> {
                try {
                    Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            });
        }
    }

    private static boolean isReducedMotion(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ValueAnimator.areAnimatorsEnabled()) {
            return true;
        }
        if (ctx != null) {
            try {
                float scale = Settings.Global.getFloat(
                        ctx.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
                return scale <= 0.01f;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static String formatSec(int totalSec) {
        int s = Math.max(0, totalSec);
        int m = s / 60;
        int r = s % 60;
        return m + ":" + (r < 10 ? "0" : "") + r;
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }
}
