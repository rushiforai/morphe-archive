package app.aqua.extension.messenger.chat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

import app.aqua.extension.messenger.settings.MessengerPrefs;
import app.aqua.extension.messenger.shared.MessengerEnv;
import app.aqua.extension.messenger.shared.MessengerUi;

/**
 * Controls Messenger long-press chat preview unlocking (including E2EE and Message Requests),
 * refined iPhone proportions, authentic iOS Peek &amp; Pop spring/gesture physics, live GPU
 * backdrop blur, and a scrollable iOS UIContextMenu with hairline dividers and no thread-name row.
 */
@SuppressWarnings("unused")
public final class MessengerChatPreview {
    private static final String TAG = "AquaMsgPreview";
    private static final String TAP_OVERLAY_TAG = "InboxThreadPreviewDialogFragment.preview_tap";
    private static final int BLUR_OVERLAY_TAG = 0x7E5A7301;
    private static final int IOS_SETUP_TAG = 0x7E5A7310;
    private static final int IOS_MENU_BUILT_TAG = 0x7E5A7311;
    private static final float MAX_BLUR_RADIUS_DP = 14f;

    /** Physically modeled iOS CASpringAnimation curves (mass=1, stiffness~320, damping~23). */
    private static final Interpolator IOS_SPRING_CARD = new SpringInterpolator(0.76f, 16.5f);
    private static final Interpolator IOS_SPRING_MENU = new SpringInterpolator(0.80f, 17.5f);
    private static final Interpolator IOS_SPRING_SNAP = new SpringInterpolator(0.74f, 18.0f);
    private static final Interpolator IOS_DISMISS_EASE = new PathInterpolator(0.32f, 0.0f, 0.67f, 0.0f);
    private static final Interpolator DECEL = new DecelerateInterpolator(2.0f);

    private static final WeakHashMap<Object, WeakReference<View>> ROOT_VIEWS = new WeakHashMap<>();
    private static WeakReference<View> activeBlurTarget = new WeakReference<>(null);
    private static ValueAnimator activeBlurAnimator;
    private static float currentBlurRadiusPx;

    private MessengerChatPreview() { }

    // --- Baked field names (replaced at patch time by MessengerPreviewChatOnLongPressPatch) ---
    private static String menuListFieldName() { return ""; }
    private static String itemTitleFieldName() { return ""; }
    private static String itemSubtitleFieldName() { return ""; }
    private static String itemTitleResFieldName() { return ""; }
    private static String itemIconResFieldName() { return ""; }
    private static String itemActionFieldName() { return ""; }

    public static boolean previewOnLongPressEnabled() {
        return MessengerPrefs.bool(
            MessengerPrefs.PREVIEW_CHAT_ON_LONG_PRESS,
            MessengerPrefs.DEFAULT_PREVIEW_CHAT_ON_LONG_PRESS
        );
    }

    public static boolean biggerPreviewEnabled() {
        return MessengerPrefs.bool(
            MessengerPrefs.BIGGER_CHAT_PREVIEW,
            MessengerPrefs.DEFAULT_BIGGER_CHAT_PREVIEW
        );
    }

    /** Forces MobileConfig chat-preview gates on when the feature is enabled. */
    public static boolean overridePreviewGate(boolean original) {
        if (previewOnLongPressEnabled()) return true;
        return original;
    }

    /** Forces MobileConfig cold-start block gates off when the feature is enabled. */
    public static boolean overridePreviewBlockGate(boolean original) {
        if (previewOnLongPressEnabled()) return false;
        return original;
    }

    /**
     * Overrides Messenger's preview eligibility check (which returns null when allowed, or a
     * non-null disallow reason enum when blocked). Unlocks Message Requests ("tin nhắn chờ"),
     * Spam, Restricted, Disappearing, and AI threads so long-press preview works everywhere.
     */
    public static Object overrideDisallowedReason(Object reason) {
        if (reason == null || !previewOnLongPressEnabled()) return reason;
        try {
            String name = (reason instanceof Enum<?>)
                ? ((Enum<?>) reason).name().toUpperCase(Locale.US)
                : String.valueOf(reason).toUpperCase(Locale.US);
            if ("MESSAGE_REQUEST_OR_SPAM".equals(name)
                || "RESTRICTED".equals(name)
                || "DISAPPEARING_MESSAGES".equals(name)
                || "AI_THREAD".equals(name)
                || "UNSUPPORTED_THREAD_TYPE".equals(name)) {
                return null;
            }
        } catch (Throwable ignored) {
            // Preserve original decision on unexpected objects.
        }
        return reason;
    }

    /** Balanced iPhone Peek card width (slightly more compact for cleaner floating proportions). */
    public static int adjustWidth(Context context, int originalWidth) {
        if (context == null) return originalWidth;
        try {
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            if (biggerPreviewEnabled()) {
                int sideMarginsTotal = Math.round(44f * dm.density); // 22dp each side
                int target = dm.widthPixels - sideMarginsTotal;
                return Math.max(Math.round(dm.widthPixels * 0.80f), target);
            }
            if (previewOnLongPressEnabled()) {
                return Math.round(dm.widthPixels * 0.85f);
            }
            return originalWidth;
        } catch (Throwable ignored) {
            return originalWidth;
        }
    }

    /** Compact iPhone Peek preview height leaving ample room for the scrollable context menu. */
    public static int adjustPreviewHeight(Context context, int originalHeight) {
        if (context == null) return originalHeight;
        try {
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            if (biggerPreviewEnabled()) {
                return Math.round(dm.heightPixels * 0.49f);
            }
            if (previewOnLongPressEnabled()) {
                return Math.round(dm.heightPixels * 0.43f);
            }
            return originalHeight;
        } catch (Throwable ignored) {
            return originalHeight;
        }
    }

    /** Max container height so preview card + scrollable context menu fit comfortably on screen. */
    public static int adjustMaxHeight(Context context, int originalMaxHeight) {
        if (context == null) return originalMaxHeight;
        try {
            if (!biggerPreviewEnabled() && !previewOnLongPressEnabled()) return originalMaxHeight;
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            int target = Math.round(dm.heightPixels * 0.90f);
            return Math.max(originalMaxHeight, target);
        } catch (Throwable ignored) {
            return originalMaxHeight;
        }
    }

    /**
     * Called right before InboxThreadPreviewDialogFragment.onCreateView returns its root view.
     * Prepares the preview card silhouette and initial pre-spring hidden transform.
     */
    public static void onPreviewViewCreated(Object fragment, View rootView) {
        if (fragment == null || !(rootView instanceof ViewGroup)) return;
        try {
            ROOT_VIEWS.put(fragment, new WeakReference<>(rootView));
            ViewGroup root = (ViewGroup) rootView;
            Context ctx = root.getContext();
            boolean dark = MessengerEnv.isDarkMode(ctx, root);

            View scrim = root.getChildCount() >= 1 ? root.getChildAt(0) : null;
            if (scrim != null) {
                scrim.setBackgroundColor(dark ? 0xFF060910 : 0xFF0A1220);
                scrim.setAlpha(0f);
            }

            ViewGroup container = findPreviewContainer(root);
            if (container != null) {
                container.setClipChildren(false);
                container.setClipToPadding(false);

                if (container.getChildCount() >= 1) {
                    View previewCard = container.getChildAt(0);
                    stylePreviewCard(previewCard, ctx, dark);
                    previewCard.setScaleX(0.72f);
                    previewCard.setScaleY(0.72f);
                    previewCard.setAlpha(0f);
                }
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Unable to prepare iPhone preview views", failure);
        }
    }

    /**
     * Hooked at the end of InboxThreadPreviewDialogFragment.A0H after Messenger attaches its
     * Litho action menu to containerView (LX/YrR). Replaces the Litho menu with an authentic
     * scrollable iOS UIContextMenu: no thread-name header row, crisp hairline dividers between
     * every option, thicker section separator before destructive items, and right-aligned icons.
     */
    public static void installIosContextMenu(Object fragment, View containerView) {
        if (fragment == null || !(containerView instanceof ViewGroup) || !previewOnLongPressEnabled()) {
            return;
        }
        try {
            ViewGroup container = (ViewGroup) containerView;
            if (container.getChildCount() < 2) return;
            View menuChild = container.getChildAt(1);
            if (!(menuChild instanceof ViewGroup)) return;
            ViewGroup menuHost = (ViewGroup) menuChild;

            String listFieldName = menuListFieldName();
            if (listFieldName == null || listFieldName.isEmpty()) return;

            Object rawList = readField(fragment, listFieldName);
            if (!(rawList instanceof List<?>)) return;

            Context ctx = container.getContext();
            List<MenuAction> actions = extractMenuActions(ctx, (List<?>) rawList);
            if (actions.isEmpty()) return;

            boolean dark = MessengerEnv.isDarkMode(ctx, container);
            buildIosContextMenuView(ctx, menuHost, actions, dark);
            menuHost.setTag(IOS_MENU_BUILT_TAG, Boolean.TRUE);

            // If preview card is already revealed (menu finished loading asynchronously), animate in now.
            View previewCard = container.getChildAt(0);
            if (previewCard != null && previewCard.getAlpha() > 0.5f) {
                animateActionMenuIn(ctx, menuHost, 0L);
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Unable to install iOS context menu", failure);
        }
    }

    /**
     * Called when InboxThreadPreviewDialogFragment reveals the preview (A0J).
     * Runs authentic iPhone Peek &amp; Pop spring zoom-in, live GPU backdrop blur, haptic feedback,
     * and installs interactive Peek &amp; Pop touch physics (press-compress, pull-down shrink to
     * dismiss, push-up or tap Pop expand into full chat).
     */
    public static void onPreviewReveal(Object fragment) {
        if (fragment == null) return;
        try {
            WeakReference<View> ref = ROOT_VIEWS.get(fragment);
            View rootView = ref != null ? ref.get() : null;
            if (!(rootView instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) rootView;
            Context ctx = root.getContext();
            boolean dark = MessengerEnv.isDarkMode(ctx, root);

            // 1. Tactile iOS Peek haptic feedback.
            try {
                root.performHapticFeedback(
                    HapticFeedbackConstants.LONG_PRESS,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
                );
            } catch (Throwable ignored) { }

            ViewGroup container = findPreviewContainer(root);
            if (container == null) return;

            View previewCard = container.getChildCount() >= 1 ? container.getChildAt(0) : null;
            View actionMenu = container.getChildCount() >= 2 ? container.getChildAt(1) : null;
            View scrim = findScrimView(root, container);

            // 2. Live animated GPU backdrop blur (API 31+) or blurred snapshot fallback (API <31).
            float maxBlurPx = Math.max(12f, MAX_BLUR_RADIUS_DP * ctx.getResources().getDisplayMetrics().density);
            float targetScrimAlpha = dark ? 0.50f : 0.30f;
            View blurTarget = resolveUnderlyingActivityDecor(ctx, root);
            if (blurTarget != null) {
                animateActivityBlur(blurTarget, 0f, maxBlurPx, 240L);
            } else {
                applyLegacyBackdropBlur(root, ctx);
            }

            if (scrim != null) {
                scrim.setBackgroundColor(dark ? 0xFF060910 : 0xFF0A1220);
                scrim.animate().cancel();
                scrim.animate()
                    .alpha(targetScrimAlpha)
                    .setDuration(230L)
                    .setInterpolator(DECEL)
                    .start();
            }

            // 3. Underdamped iOS spring zoom-in ("to nhỏ") for preview card and context menu.
            if (previewCard != null) {
                stylePreviewCard(previewCard, ctx, dark);
                animatePreviewCardIn(ctx, previewCard);
            }
            if (actionMenu != null) {
                if (!Boolean.TRUE.equals(actionMenu.getTag(IOS_MENU_BUILT_TAG))) {
                    styleFallbackActionMenu(ctx, actionMenu, dark);
                }
                animateActionMenuIn(ctx, actionMenu, 55L);
            }

            // 4. Interactive iOS Peek & Pop touch physics (press-compress, pull-down shrink, push-up Pop).
            if (previewCard != null) {
                installInteractivePhysics(
                    ctx,
                    root,
                    scrim,
                    container,
                    previewCard,
                    blurTarget,
                    maxBlurPx,
                    targetScrimAlpha
                );
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Unable to run iPhone Peek & Pop reveal", failure);
        }
    }

    /**
     * Called from InboxThreadPreviewDialogFragment.onDismiss and onDestroyView.
     * Guarantees the underlying Inbox window never remains blurred.
     */
    public static void onPreviewDismissed(Object fragment) {
        if (fragment == null) return;
        try {
            clearActivityBlurImmediate();
            ROOT_VIEWS.remove(fragment);
        } catch (Throwable ignored) { }
    }

    // --- Scrollable iOS UIContextMenu builder ---

    private static List<MenuAction> extractMenuActions(Context ctx, List<?> rawList) {
        List<MenuAction> actions = new ArrayList<>();
        String titleField = itemTitleFieldName();
        String subtitleField = itemSubtitleFieldName();
        String titleResField = itemTitleResFieldName();
        String iconResField = itemIconResFieldName();
        String actionField = itemActionFieldName();

        for (Object item : rawList) {
            if (item == null) continue;
            Object actionObj = (actionField != null && !actionField.isEmpty())
                ? readField(item, actionField)
                : null;
            if (actionObj == null) continue; // Skip any non-action header entry.

            String title = asNonEmptyString(titleField != null && !titleField.isEmpty()
                ? readField(item, titleField)
                : null);
            if (title == null && titleResField != null && !titleResField.isEmpty()) {
                Object resObj = readField(item, titleResField);
                if (resObj instanceof Integer && (Integer) resObj != 0) {
                    try {
                        title = asNonEmptyString(ctx.getString((Integer) resObj));
                    } catch (Throwable ignored) { }
                }
            }
            if (title == null) continue;

            String subtitle = asNonEmptyString(subtitleField != null && !subtitleField.isEmpty()
                ? readField(item, subtitleField)
                : null);

            int iconRes = 0;
            if (iconResField != null && !iconResField.isEmpty()) {
                Object resObj = readField(item, iconResField);
                if (resObj instanceof Integer) {
                    iconRes = (Integer) resObj;
                }
            }

            boolean destructive = isDestructiveLabel(title);
            actions.add(new MenuAction(title, subtitle, iconRes, actionObj, destructive));
        }
        return actions;
    }

    private static void buildIosContextMenuView(
        Context ctx,
        ViewGroup menuHost,
        List<MenuAction> actions,
        boolean dark
    ) {
        menuHost.removeAllViews();
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();

        // Compact iOS Context Menu width aligned cleanly under the preview card.
        int menuWidth = Math.min(MessengerUi.dp(ctx, 276), Math.round(dm.widthPixels * 0.74f));
        ViewGroup.LayoutParams rawLp = menuHost.getLayoutParams();
        LinearLayout.LayoutParams hostLp;
        if (rawLp instanceof LinearLayout.LayoutParams) {
            hostLp = (LinearLayout.LayoutParams) rawLp;
        } else {
            hostLp = new LinearLayout.LayoutParams(menuWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        hostLp.width = menuWidth;
        hostLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        hostLp.topMargin = MessengerUi.dp(ctx, 10);
        hostLp.gravity = Gravity.START;
        menuHost.setLayoutParams(hostLp);

        final float cornerRadius = MessengerUi.dp(ctx, 15);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(cornerRadius);
        bg.setColor(dark ? 0xEE22242A : 0xF5FCFDFF);
        bg.setStroke(
            Math.max(1, MessengerUi.dp(ctx, 0.6f)),
            dark ? 0x26FFFFFF : 0x16000000
        );
        menuHost.setBackground(bg);
        menuHost.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                int w = view.getWidth();
                int h = view.getHeight();
                if (w > 0 && h > 0) {
                    outline.setRoundRect(0, 0, w, h, cornerRadius);
                }
            }
        });
        menuHost.setClipToOutline(true);
        menuHost.setElevation(MessengerUi.dp(ctx, 18));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            menuHost.setOutlineAmbientShadowColor(dark ? 0xA6000000 : 0x24001A38);
            menuHost.setOutlineSpotShadowColor(dark ? 0xCC000000 : 0x3A001A38);
        }

        int maxScrollHeight = Math.min(
            Math.round(dm.heightPixels * 0.34f),
            MessengerUi.dp(ctx, 296)
        );
        MaxHeightScrollView scrollView = new MaxHeightScrollView(ctx, maxScrollHeight);
        scrollView.setVerticalScrollBarEnabled(true);
        scrollView.setScrollbarFadingEnabled(true);
        scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scrollView.setFillViewport(false);

        LinearLayout listLayout = new LinearLayout(ctx);
        listLayout.setOrientation(LinearLayout.VERTICAL);

        int hairlineColor = dark ? 0x28FFFFFF : 0x1B000000;
        int sectionSepColor = dark ? 0x45000000 : 0x12000000;
        int hairlinePx = Math.max(1, Math.round(0.6f * dm.density));
        int sectionSepPx = MessengerUi.dp(ctx, 6);
        int textPrimary = dark ? 0xFFF5F7FA : 0xFF111418;
        int textSecondary = dark ? 0x99EBEBF5 : 0x993C3C43;
        int destructiveColor = dark ? 0xFFFF453A : 0xFFFF3B30;
        int rippleColor = dark ? 0x22FFFFFF : 0x14000000;

        boolean prevDestructive = false;
        for (int i = 0; i < actions.size(); i++) {
            MenuAction act = actions.get(i);
            if (i > 0) {
                View divider = new View(ctx);
                boolean isSectionBreak = act.destructive && !prevDestructive;
                divider.setBackgroundColor(isSectionBreak ? sectionSepColor : hairlineColor);
                listLayout.addView(divider, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    isSectionBreak ? sectionSepPx : hairlinePx
                ));
            }
            prevDestructive = act.destructive;

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(MessengerUi.dp(ctx, 46));
            row.setPadding(
                MessengerUi.dp(ctx, 16),
                MessengerUi.dp(ctx, 11),
                MessengerUi.dp(ctx, 15),
                MessengerUi.dp(ctx, 11)
            );
            row.setClickable(true);
            row.setFocusable(true);
            row.setBackground(new RippleDrawable(
                ColorStateList.valueOf(rippleColor),
                null,
                new ColorDrawable(0xFFFFFFFF)
            ));

            int itemTint = act.destructive ? destructiveColor : textPrimary;

            LinearLayout textCol = new LinearLayout(ctx);
            textCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textColLp = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            );

            TextView titleTv = new TextView(ctx);
            titleTv.setText(act.title);
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            titleTv.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            titleTv.setTextColor(itemTint);
            titleTv.setMaxLines(1);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(titleTv);

            if (act.subtitle != null && !act.subtitle.isEmpty()) {
                TextView subTv = new TextView(ctx);
                subTv.setText(act.subtitle);
                subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                subTv.setTextColor(textSecondary);
                subTv.setMaxLines(1);
                subTv.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                );
                subLp.topMargin = MessengerUi.dp(ctx, 1.5f);
                textCol.addView(subTv, subLp);
            }
            row.addView(textCol, textColLp);

            if (act.iconRes != 0) {
                Drawable icon = loadTintedDrawable(ctx, act.iconRes, itemTint);
                if (icon != null) {
                    ImageView iconView = new ImageView(ctx);
                    iconView.setImageDrawable(icon);
                    iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    int iconSize = MessengerUi.dp(ctx, 20);
                    LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
                    iconLp.leftMargin = MessengerUi.dp(ctx, 14);
                    row.addView(iconView, iconLp);
                }
            }

            final Object actionCallback = act.action;
            row.setOnClickListener(v -> {
                try {
                    v.performHapticFeedback(
                        HapticFeedbackConstants.VIRTUAL_KEY,
                        HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
                    );
                } catch (Throwable ignored) { }
                clearActivityBlurImmediate();
                invokeFunction0(actionCallback);
            });

            listLayout.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        }

        scrollView.addView(listLayout, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        menuHost.addView(scrollView, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        menuHost.invalidateOutline();
    }

    private static Drawable loadTintedDrawable(Context ctx, int resId, int tint) {
        try {
            Drawable d = ctx.getDrawable(resId);
            if (d == null) return null;
            Drawable copy = d.mutate();
            copy.setTint(tint);
            return copy;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void invokeFunction0(Object fn) {
        if (fn == null) return;
        try {
            Method invoke = fn.getClass().getMethod("invoke");
            invoke.setAccessible(true);
            invoke.invoke(fn);
        } catch (Throwable failure) {
            Log.w(TAG, "Unable to invoke context menu action", failure);
        }
    }

    private static boolean isDestructiveLabel(String label) {
        String lower = label.toLowerCase(Locale.ROOT);
        return lower.contains("delete")
            || lower.contains("xóa")
            || lower.contains("xoá")
            || lower.contains("block")
            || lower.contains("chặn")
            || lower.contains("report")
            || lower.contains("báo cáo")
            || lower.contains("leave")
            || lower.contains("rời khỏi");
    }

    // --- iOS Peek & Pop Animations & Interactive Touch Physics ---

    private static void stylePreviewCard(View card, Context ctx, boolean dark) {
        if (card == null) return;
        final float radius = MessengerUi.dp(ctx, 22);
        card.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                int w = view.getWidth();
                int h = view.getHeight();
                if (w > 0 && h > 0) {
                    outline.setRoundRect(0, 0, w, h, radius);
                }
            }
        });
        card.setClipToOutline(true);
        card.setElevation(MessengerUi.dp(ctx, 22));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            card.setOutlineAmbientShadowColor(dark ? 0xB3000000 : 0x33001A40);
            card.setOutlineSpotShadowColor(dark ? 0xD9000000 : 0x52001A40);
        }
        card.invalidateOutline();
    }

    private static void styleFallbackActionMenu(Context ctx, View menu, boolean dark) {
        final float radiusPx = MessengerUi.dp(ctx, 16);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(radiusPx);
        bg.setColor(dark ? 0xEE22242A : 0xF5FCFDFF);
        bg.setStroke(
            Math.max(1, MessengerUi.dp(ctx, 0.7f)),
            dark ? 0x26FFFFFF : 0x16000000
        );
        menu.setBackground(bg);
        menu.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                int w = view.getWidth();
                int h = view.getHeight();
                if (w > 0 && h > 0) {
                    outline.setRoundRect(0, 0, w, h, radiusPx);
                }
            }
        });
        menu.setClipToOutline(true);
        menu.setElevation(MessengerUi.dp(ctx, 16));
        ViewGroup.LayoutParams rawLp = menu.getLayoutParams();
        if (rawLp instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) rawLp;
            int targetTop = MessengerUi.dp(ctx, 10);
            if (lp.topMargin != targetTop) {
                lp.topMargin = targetTop;
                menu.setLayoutParams(lp);
            }
        }
        menu.invalidateOutline();
    }

    private static void animatePreviewCardIn(Context ctx, View card) {
        card.animate().cancel();
        float startOffsetY = MessengerUi.dp(ctx, 24);
        card.setAlpha(0f);
        card.setScaleX(0.72f);
        card.setScaleY(0.72f);
        card.setTranslationY(startOffsetY);

        Runnable startAnim = () -> {
            if (card.getWidth() > 0 && card.getHeight() > 0) {
                card.setPivotX(card.getWidth() * 0.5f);
                card.setPivotY(card.getHeight() * 0.55f);
            }
            card.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(380L)
                .setInterpolator(IOS_SPRING_CARD)
                .start();
        };
        if (card.getWidth() > 0) {
            startAnim.run();
        } else {
            card.post(startAnim);
        }
    }

    private static void animateActionMenuIn(Context ctx, View menu, long delayMs) {
        menu.animate().cancel();
        float startOffsetY = -MessengerUi.dp(ctx, 14);
        menu.setAlpha(0f);
        menu.setScaleX(0.76f);
        menu.setScaleY(0.70f);
        menu.setTranslationY(startOffsetY);

        Runnable startAnim = () -> {
            if (menu.getWidth() > 0) {
                menu.setPivotX(menu.getWidth() * 0.25f);
                menu.setPivotY(0f);
            }
            menu.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setStartDelay(delayMs)
                .setDuration(330L)
                .setInterpolator(IOS_SPRING_MENU)
                .start();
        };
        if (menu.getWidth() > 0) {
            startAnim.run();
        } else {
            menu.post(startAnim);
        }
    }

    private static void installInteractivePhysics(
        Context ctx,
        ViewGroup root,
        View scrim,
        ViewGroup container,
        View previewCard,
        View blurTarget,
        float maxBlurPx,
        float targetScrimAlpha
    ) {
        if (Boolean.TRUE.equals(container.getTag(IOS_SETUP_TAG))) return;
        container.setTag(IOS_SETUP_TAG, Boolean.TRUE);

        final boolean[] dismissing = { false };
        final int touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        final float dismissThresholdPx = MessengerUi.dp(ctx, 74);
        final float popThresholdPx = MessengerUi.dp(ctx, 58);

        Runnable animateOutAndDismiss = () -> {
            if (dismissing[0]) return;
            dismissing[0] = true;
            View menu = container.getChildCount() > 1 ? container.getChildAt(1) : null;

            previewCard.animate().cancel();
            previewCard.animate()
                .scaleX(0.76f)
                .scaleY(0.76f)
                .alpha(0f)
                .translationY(MessengerUi.dp(ctx, 20))
                .setDuration(180L)
                .setInterpolator(IOS_DISMISS_EASE)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        clearActivityBlurImmediate();
                        if (root != null) {
                            root.performClick();
                        }
                    }
                })
                .start();

            if (menu != null) {
                menu.animate().cancel();
                menu.animate()
                    .scaleX(0.76f)
                    .scaleY(0.72f)
                    .alpha(0f)
                    .translationY(-MessengerUi.dp(ctx, 12))
                    .setDuration(145L)
                    .setInterpolator(IOS_DISMISS_EASE)
                    .start();
            }
            if (scrim != null) {
                scrim.animate().cancel();
                scrim.animate()
                    .alpha(0f)
                    .setDuration(175L)
                    .setInterpolator(IOS_DISMISS_EASE)
                    .start();
            }
            animateActivityBlur(blurTarget, currentBlurRadiusPx, 0f, 175L);
        };

        // Smooth reverse zoom-out when tapping the blurred backdrop outside preview & menu.
        if (root != null) {
            final float[] rootDown = new float[2];
            final boolean[] rootOutside = { false };
            root.setOnTouchListener((v, event) -> {
                if (dismissing[0]) return true;
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        rootDown[0] = event.getRawX();
                        rootDown[1] = event.getRawY();
                        rootOutside[0] = !isPointInsideView(previewCard, event.getRawX(), event.getRawY())
                            && (container.getChildCount() <= 1
                                || !isPointInsideView(container.getChildAt(1), event.getRawX(), event.getRawY()));
                        return rootOutside[0];
                    case MotionEvent.ACTION_UP:
                        if (rootOutside[0]) {
                            float dx = event.getRawX() - rootDown[0];
                            float dy = event.getRawY() - rootDown[1];
                            if (Math.hypot(dx, dy) < touchSlop * 2.5f) {
                                animateOutAndDismiss.run();
                            }
                            rootOutside[0] = false;
                            return true;
                        }
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        rootOutside[0] = false;
                        break;
                    default:
                        break;
                }
                return false;
            });
        }

        // Interactive iOS Peek & Pop touch physics on the preview card tap overlay.
        View tapOverlay = findPreviewTapOverlay(previewCard);
        if (tapOverlay != null) {
            final float[] downXY = new float[2];
            final boolean[] dragging = { false };
            final float[] lastDy = { 0f };

            tapOverlay.setOnTouchListener((v, event) -> {
                if (dismissing[0]) return true;
                View menu = container.getChildCount() > 1 ? container.getChildAt(1) : null;

                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downXY[0] = event.getRawX();
                        downXY[1] = event.getRawY();
                        dragging[0] = false;
                        lastDy[0] = 0f;

                        previewCard.animate().cancel();
                        previewCard.animate()
                            .scaleX(0.962f)
                            .scaleY(0.962f)
                            .setDuration(105L)
                            .setInterpolator(DECEL)
                            .start();
                        if (menu != null) {
                            menu.animate().cancel();
                            menu.animate()
                                .scaleX(0.982f)
                                .scaleY(0.982f)
                                .alpha(0.90f)
                                .setDuration(105L)
                                .setInterpolator(DECEL)
                                .start();
                        }
                        return true;

                    case MotionEvent.ACTION_MOVE: {
                        float rawDx = event.getRawX() - downXY[0];
                        float rawDy = event.getRawY() - downXY[1];
                        if (!dragging[0] && Math.hypot(rawDx, rawDy) > touchSlop) {
                            dragging[0] = true;
                            previewCard.animate().cancel();
                            if (menu != null) menu.animate().cancel();
                        }
                        if (dragging[0]) {
                            lastDy[0] = rawDy;
                            float tx = rawDx * 0.14f;
                            float ty = rawDy * 0.42f;
                            previewCard.setTranslationX(tx);
                            previewCard.setTranslationY(ty);

                            float scale;
                            if (rawDy >= 0f) {
                                // Pull down shrinks card ("thu nhỏ dần") and clears blur to dismiss.
                                float p = Math.min(1f, rawDy / (dismissThresholdPx * 2.4f));
                                scale = 0.962f - p * 0.18f;
                                if (menu != null) {
                                    menu.setAlpha(Math.max(0f, 0.90f - p * 1.45f));
                                    menu.setScaleX(Math.max(0.84f, 0.982f - p * 0.14f));
                                    menu.setScaleY(Math.max(0.84f, 0.982f - p * 0.14f));
                                    menu.setTranslationY(-p * MessengerUi.dp(ctx, 10));
                                }
                                if (scrim != null) {
                                    scrim.setAlpha(targetScrimAlpha * (1f - p * 0.55f));
                                }
                                applyBlurRadius(blurTarget, maxBlurPx * (1f - p * 0.55f));
                            } else {
                                // Push up expands card ("phóng to") like iOS Pop into full chat.
                                float p = Math.min(1f, -rawDy / (popThresholdPx * 2.1f));
                                scale = 0.962f + p * 0.092f;
                                if (menu != null) {
                                    menu.setAlpha(Math.max(0.15f, 0.90f - p * 0.75f));
                                    menu.setScaleX(0.982f - p * 0.06f);
                                    menu.setScaleY(0.982f - p * 0.06f);
                                }
                            }
                            previewCard.setScaleX(scale);
                            previewCard.setScaleY(scale);
                        }
                        return true;
                    }

                    case MotionEvent.ACTION_UP: {
                        boolean isTap = !dragging[0];
                        boolean pushedUpToPop = dragging[0] && lastDy[0] < -popThresholdPx;
                        boolean pulledDownToDismiss = dragging[0] && lastDy[0] > dismissThresholdPx;

                        if (pulledDownToDismiss) {
                            animateOutAndDismiss.run();
                        } else if (isTap || pushedUpToPop) {
                            dismissing[0] = true;
                            try {
                                previewCard.performHapticFeedback(
                                    HapticFeedbackConstants.VIRTUAL_KEY,
                                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
                                );
                            } catch (Throwable ignored) { }
                            if (menu != null) {
                                menu.animate().cancel();
                                menu.animate()
                                    .alpha(0f)
                                    .scaleX(0.90f)
                                    .scaleY(0.90f)
                                    .setDuration(105L)
                                    .start();
                            }
                            previewCard.animate().cancel();
                            previewCard.animate()
                                .scaleX(1.048f)
                                .scaleY(1.048f)
                                .translationX(0f)
                                .translationY(0f)
                                .setDuration(105L)
                                .setInterpolator(DECEL)
                                .setListener(new AnimatorListenerAdapter() {
                                    @Override
                                    public void onAnimationEnd(Animator animation) {
                                        clearActivityBlurImmediate();
                                        v.performClick();
                                    }
                                })
                                .start();
                        } else {
                            snapBack(previewCard, menu, scrim, blurTarget, maxBlurPx, targetScrimAlpha);
                        }
                        dragging[0] = false;
                        return true;
                    }

                    case MotionEvent.ACTION_CANCEL:
                        dragging[0] = false;
                        snapBack(previewCard, menu, scrim, blurTarget, maxBlurPx, targetScrimAlpha);
                        return true;

                    default:
                        return false;
                }
            });
        }
    }

    private static void snapBack(
        View previewCard,
        View menu,
        View scrim,
        View blurTarget,
        float maxBlurPx,
        float targetScrimAlpha
    ) {
        previewCard.animate().cancel();
        previewCard.animate()
            .scaleX(1f)
            .scaleY(1f)
            .translationX(0f)
            .translationY(0f)
            .setDuration(300L)
            .setInterpolator(IOS_SPRING_SNAP)
            .start();
        if (menu != null) {
            menu.animate().cancel();
            menu.animate()
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .alpha(1f)
                .setDuration(280L)
                .setInterpolator(IOS_SPRING_SNAP)
                .start();
        }
        if (scrim != null) {
            scrim.animate().cancel();
            scrim.animate()
                .alpha(targetScrimAlpha)
                .setDuration(220L)
                .start();
        }
        animateActivityBlur(blurTarget, currentBlurRadiusPx, maxBlurPx, 220L);
    }

    private static View findPreviewTapOverlay(View previewCard) {
        if (previewCard == null) return null;
        View tagged = previewCard.findViewWithTag(TAP_OVERLAY_TAG);
        if (tagged != null) return tagged;
        if (previewCard instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) previewCard;
            for (int i = vg.getChildCount() - 1; i >= 1; i--) {
                View child = vg.getChildAt(i);
                if (child != null && !(child instanceof ViewGroup)) {
                    return child;
                }
            }
        }
        return null;
    }

    private static ViewGroup findPreviewContainer(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof LinearLayout) {
                return (ViewGroup) child;
            }
        }
        return null;
    }

    private static View findScrimView(ViewGroup root, View container) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child != null && child != container && child.getTag(BLUR_OVERLAY_TAG) == null) {
                return child;
            }
        }
        return null;
    }

    private static boolean isPointInsideView(View view, float rawX, float rawY) {
        if (view == null || view.getVisibility() != View.VISIBLE) return false;
        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        return rawX >= loc[0]
            && rawX <= loc[0] + view.getWidth()
            && rawY >= loc[1]
            && rawY <= loc[1] + view.getHeight();
    }

    // --- Backdrop Blur (API 31+ animated RenderEffect + API <31 snapshot fallback) ---

    private static View resolveUnderlyingActivityDecor(Context ctx, View dialogRoot) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null;
        Activity act = MessengerEnv.activityOf(ctx);
        if (act == null) act = MessengerEnv.currentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return null;
        Window window = act.getWindow();
        if (window == null) return null;
        View decor = window.getDecorView();
        if (decor == null || (dialogRoot != null && decor == dialogRoot.getRootView())) {
            return null;
        }
        View content = decor.findViewById(android.R.id.content);
        return content != null ? content : decor;
    }

    private static void animateActivityBlur(View target, float fromPx, float toPx, long durationMs) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || target == null) return;
        cancelBlurAnimator();
        activeBlurTarget = new WeakReference<>(target);
        ValueAnimator anim = ValueAnimator.ofFloat(fromPx, toPx);
        anim.setDuration(durationMs);
        anim.setInterpolator(DECEL);
        anim.addUpdateListener(a -> applyBlurRadius(target, (Float) a.getAnimatedValue()));
        anim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (toPx <= 0.5f) {
                    applyBlurRadius(target, 0f);
                }
            }
        });
        activeBlurAnimator = anim;
        anim.start();
    }

    private static void applyBlurRadius(View target, float radiusPx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || target == null) return;
        try {
            currentBlurRadiusPx = Math.max(0f, radiusPx);
            Api31Blur.apply(target, currentBlurRadiusPx);
        } catch (Throwable ignored) { }
    }

    private static void cancelBlurAnimator() {
        ValueAnimator anim = activeBlurAnimator;
        if (anim != null) {
            activeBlurAnimator = null;
            try {
                anim.cancel();
            } catch (Throwable ignored) { }
        }
    }

    private static void clearActivityBlurImmediate() {
        cancelBlurAnimator();
        currentBlurRadiusPx = 0f;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        View target = activeBlurTarget.get();
        activeBlurTarget = new WeakReference<>(null);
        if (target != null) {
            try {
                Api31Blur.clear(target);
            } catch (Throwable ignored) { }
        }
    }

    private static void applyLegacyBackdropBlur(ViewGroup root, Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return;
        try {
            if (root.findViewWithTag(BLUR_OVERLAY_TAG) != null) return;
            Activity host = MessengerEnv.activityOf(ctx);
            if (host == null) host = MessengerEnv.currentActivity();
            if (host == null || host.getWindow() == null) return;
            View hostContent = host.getWindow().getDecorView().findViewById(android.R.id.content);
            if (hostContent == null) hostContent = host.getWindow().getDecorView();

            int w = hostContent.getWidth();
            int h = hostContent.getHeight();
            if (w <= 0 || h <= 0) return;

            int bw = Math.max(24, w / 10);
            int bh = Math.max(24, h / 10);
            Bitmap bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            c.scale((float) bw / w, (float) bh / h);
            hostContent.draw(c);
            fastBoxBlur(bmp, bw, bh, 4);

            ImageView blurBg = new ImageView(ctx);
            blurBg.setTag(BLUR_OVERLAY_TAG);
            blurBg.setScaleType(ImageView.ScaleType.CENTER_CROP);
            blurBg.setImageBitmap(bmp);
            blurBg.setAlpha(0f);
            root.addView(blurBg, 0, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ));
            blurBg.animate()
                .alpha(1f)
                .setDuration(200L)
                .setInterpolator(DECEL)
                .start();
        } catch (Throwable ignored) { }
    }

    private static void fastBoxBlur(Bitmap bmp, int w, int h, int radius) {
        int[] px = new int[w * h];
        int[] tmp = new int[w * h];
        bmp.getPixels(px, 0, w, 0, 0, w, h);
        int div = radius * 2 + 1;
        for (int pass = 0; pass < 2; pass++) {
            for (int y = 0; y < h; y++) {
                int row = y * w;
                int r = 0, g = 0, b = 0;
                for (int i = -radius; i <= radius; i++) {
                    int c = px[row + clamp(i, 0, w - 1)];
                    r += (c >> 16) & 0xFF;
                    g += (c >> 8) & 0xFF;
                    b += c & 0xFF;
                }
                for (int x = 0; x < w; x++) {
                    tmp[row + x] = 0xFF000000 | ((r / div) << 16) | ((g / div) << 8) | (b / div);
                    int outC = px[row + clamp(x - radius, 0, w - 1)];
                    int inC = px[row + clamp(x + radius + 1, 0, w - 1)];
                    r += ((inC >> 16) & 0xFF) - ((outC >> 16) & 0xFF);
                    g += ((inC >> 8) & 0xFF) - ((outC >> 8) & 0xFF);
                    b += (inC & 0xFF) - (outC & 0xFF);
                }
            }
            for (int x = 0; x < w; x++) {
                int r = 0, g = 0, b = 0;
                for (int i = -radius; i <= radius; i++) {
                    int c = tmp[clamp(i, 0, h - 1) * w + x];
                    r += (c >> 16) & 0xFF;
                    g += (c >> 8) & 0xFF;
                    b += c & 0xFF;
                }
                for (int y = 0; y < h; y++) {
                    px[y * w + x] = 0xFF000000 | ((r / div) << 16) | ((g / div) << 8) | (b / div);
                    int outC = tmp[clamp(y - radius, 0, h - 1) * w + x];
                    int inC = tmp[clamp(y + radius + 1, 0, h - 1) * w + x];
                    r += ((inC >> 16) & 0xFF) - ((outC >> 16) & 0xFF);
                    g += ((inC >> 8) & 0xFF) - ((outC >> 8) & 0xFF);
                    b += (inC & 0xFF) - (outC & 0xFF);
                }
            }
        }
        bmp.setPixels(px, 0, w, 0, 0, w, h);
    }

    private static int clamp(int v, int min, int max) {
        return v < min ? min : Math.min(v, max);
    }

    private static Object readField(Object obj, String fieldName) {
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static String asNonEmptyString(Object obj) {
        if (!(obj instanceof String)) return null;
        String s = ((String) obj).trim();
        return s.isEmpty() ? null : s;
    }

    private static final class MenuAction {
        final String title;
        final String subtitle;
        final int iconRes;
        final Object action;
        final boolean destructive;

        MenuAction(String title, String subtitle, int iconRes, Object action, boolean destructive) {
            this.title = title;
            this.subtitle = subtitle;
            this.iconRes = iconRes;
            this.action = action;
            this.destructive = destructive;
        }
    }

    private static final class MaxHeightScrollView extends ScrollView {
        private final int maxHeightPx;

        MaxHeightScrollView(Context context, int maxHeightPx) {
            super(context);
            this.maxHeightPx = maxHeightPx;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int cappedHeightSpec = MeasureSpec.makeMeasureSpec(maxHeightPx, MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, cappedHeightSpec);
        }
    }

    /** Isolated API 31+ RenderEffect helper so older ART verifiers and Android Lint stay clean. */
    @TargetApi(Build.VERSION_CODES.S)
    private static final class Api31Blur {
        static void apply(View target, float radiusPx) {
            if (radiusPx < 0.6f) {
                target.setRenderEffect(null);
            } else {
                target.setRenderEffect(
                    RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
                );
            }
        }

        static void clear(View target) {
            target.setRenderEffect(null);
        }
    }

    /**
     * Analytically solved underdamped harmonic spring interpolator matching iOS UIKit spring
     * curves: crisp initial launch, subtle tactile overshoot (~3%), and smooth settle to 1.0.
     */
    private static final class SpringInterpolator implements Interpolator {
        private final float dampingRatio;
        private final float angularFreq;
        private final float dampedFreq;

        SpringInterpolator(float dampingRatio, float angularFreq) {
            this.dampingRatio = dampingRatio;
            this.angularFreq = angularFreq;
            this.dampedFreq = angularFreq
                * (float) Math.sqrt(Math.max(0.01f, 1f - dampingRatio * dampingRatio));
        }

        @Override
        public float getInterpolation(float t) {
            if (t <= 0f) return 0f;
            if (t >= 1f) return 1f;
            double decay = Math.exp(-dampingRatio * angularFreq * t);
            double cos = Math.cos(dampedFreq * t);
            double sin = Math.sin(dampedFreq * t);
            double value = 1.0 - decay * (cos + (dampingRatio * angularFreq / dampedFreq) * sin);
            return (float) value;
        }
    }
}
