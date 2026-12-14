package app.aqua.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/**
 * iPhone-style Peek & Pop chat preview on long press in Zalo's conversation list
 * (both Messages tab and Stranger Messages).
 *
 * Completely read-only: reads only from Zalo's in-memory message cache without opening
 * the conversation or triggering any seen/read/typing network events.
 */
@SuppressWarnings("unused")
public final class ChatPreview {
    private static final String TAG = "AquaZaloPreview";
    private static final int PREVIEW_CARD_TAG = 0x7E5A7401;
    private static final int BLUR_OVERLAY_TAG = 0x7E5A7402;
    private static final int MAX_MESSAGES = 20;

    private static final WeakHashMap<Object, List<WeakReference<View>>> BLURRED_VIEWS =
        new WeakHashMap<>();
    private static final WeakHashMap<Object, WeakReference<View>> PREVIEW_CARDS =
        new WeakHashMap<>();
    private static final WeakHashMap<Object, WeakReference<View>> BLUR_OVERLAYS =
        new WeakHashMap<>();

    private ChatPreview() { }

    // ---- Baked obfuscated symbol names (populated at patch time by PreviewChatOnLongPressPatch) ----

    private static String popoverFieldName() { return ""; }
    private static String highlightFieldName() { return ""; }
    private static String rootFieldName() { return ""; }
    private static String bindingFieldName() { return ""; }
    private static String scrimFieldName() { return ""; }
    private static String itemFieldName() { return ""; }
    private static String itemIdMethodName() { return ""; }
    private static String repoClassName() { return ""; }
    private static String repoCompanionFieldName() { return ""; }
    private static String repoGetterMethodName() { return ""; }
    private static String cacheLookupMethodName() { return ""; }
    private static String repoLoadRecentMethodName() { return ""; }
    private static String cacheListFieldName() { return ""; }
    private static String msgTextFieldName() { return ""; }
    private static String msgSenderFieldName() { return ""; }
    private static String msgTimeFieldName() { return ""; }
    private static String msgDisplayMethodName() { return ""; }

    // ---- Lifecycle hooks invoked from ConversationContextMenuView ----

    /**
     * Intercepts ConversationContextMenuView's enter animation.
     * Returns true when the Peek & Pop preview was rendered and animated (caller should return-void),
     * or false to fall through to Zalo's default long-press menu animation.
     */
    public static boolean onShowPreview(Object menuView, boolean isAbove) {
        if (menuView == null) return false;
        try {
            View rootView = asView(readField(menuView, rootFieldName()));
            View highlightView = asView(readField(menuView, highlightFieldName()));
            View popoverView = asView(readField(menuView, popoverFieldName()));
            if (!(rootView instanceof ViewGroup) || popoverView == null) return false;

            Context context = rootView.getContext();
            if (context == null) return false;
            if (!AquaPrefs.bool(context, AquaPrefs.PREVIEW_CHAT_ON_LONG_PRESS,
                AquaPrefs.DEFAULT_PREVIEW_CHAT_ON_LONG_PRESS)) {
                return false;
            }

            ViewGroup rootGroup = (ViewGroup) rootView;
            Object binding = readField(menuView, bindingFieldName());
            View scrimView = binding != null ? asView(readField(binding, scrimFieldName())) : null;
            Object item = readField(menuView, itemFieldName());

            boolean dark = detectDarkMode(context, highlightView, popoverView);
            boolean vi = ZaloEnv.isVietnamese(context);

            // Extract display metadata from the already-bound cloned conversation row.
            RowInfo rowInfo = extractRowInfo(context, highlightView, item);
            String ownerId = extractOwnerId(item);
            List<PreviewMessage> messages = loadCachedMessages(ownerId, vi);

            // Clean up any stale preview from a previous invocation on this instance.
            removeExistingCard(rootGroup);
            clearBlur(menuView);

            // Hide Zalo's cloned conversation row; our iOS Peek card replaces it.
            if (highlightView != null) {
                highlightView.setAlpha(0f);
                highlightView.setVisibility(View.INVISIBLE);
            }

            // Apply live backdrop blur behind the context menu overlay.
            applyBackdropBlur(menuView, rootGroup, scrimView, dark);

            // Compute iPhone Peek & Pop layout geometry in rootGroup's true coordinate space.
            // Note: ConversationContextMenuView keeps status/cutout insets as padding on rootGroup,
            // and FrameLayout offsets child margins by that padding. Subtract padT when converting
            // visual Y coordinates to topMargin so we never double-count the status bar height.
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            int screenW = rootGroup.getWidth() > 0 ? rootGroup.getWidth() : dm.widthPixels;
            int screenH = rootGroup.getHeight() > 0 ? rootGroup.getHeight() : dm.heightPixels;
            int padL = rootGroup.getPaddingLeft();
            int padT = rootGroup.getPaddingTop();
            int padR = rootGroup.getPaddingRight();
            int padB = rootGroup.getPaddingBottom();
            int topInset = getTopInset(rootGroup, context);
            int bottomInset = getBottomInset(rootGroup, context);

            int sideMargin = dp(context, 16);
            int verticalPad = dp(context, 12);
            int cardMenuGap = dp(context, 12);
            int contentW = Math.max(dp(context, 240), screenW - padL - padR);
            int cardWidth = Math.max(dp(context, 240), contentW - sideMargin * 2);

            int safeTop = Math.max(topInset, padT) + verticalPad;
            int safeBottom = screenH - Math.max(bottomInset, padB) - verticalPad;
            int safeHeight = Math.max(dp(context, 300), safeBottom - safeTop);

            // Reset any row-relative Y translation or clipped height Zalo's e7() set before calling us,
            // then measure the popover at its natural size.
            popoverView.animate().cancel();
            popoverView.setTranslationX(0f);
            popoverView.setTranslationY(0f);
            popoverView.setScaleX(1f);
            popoverView.setScaleY(1f);
            FrameLayout.LayoutParams popLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            popLp.gravity = Gravity.TOP | Gravity.START;
            popoverView.setLayoutParams(popLp);
            popoverView.measure(
                View.MeasureSpec.makeMeasureSpec(cardWidth, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(safeHeight, View.MeasureSpec.AT_MOST)
            );
            int popoverW = popoverView.getMeasuredWidth();
            int popoverH = popoverView.getMeasuredHeight();
            if (popoverH <= 0) popoverH = dp(context, 220);

            int minCardH = dp(context, 180);
            int maxPopH = Math.max(dp(context, 140), safeHeight - minCardH - cardMenuGap);
            int effectivePopH = Math.min(popoverH, maxPopH);
            int maxCardH = Math.max(minCardH, safeHeight - effectivePopH - cardMenuGap);
            int desiredCardH = Math.round(screenH * 0.48f);
            int cardHeight = Math.max(minCardH, Math.min(desiredCardH, maxCardH));

            int totalBlockH = cardHeight + cardMenuGap + effectivePopH;
            int blockTop = safeTop + Math.max(0, (safeHeight - totalBlockH) / 2);
            int cardTopMargin = Math.max(0, blockTop - padT);

            // Build and attach the 24dp rounded iPhone Peek card.
            LinearLayout previewCard = buildPreviewCard(
                context, ownerId, rowInfo, messages, dark, vi, cardWidth, cardHeight
            );
            previewCard.setTag(PREVIEW_CARD_TAG);
            FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(cardWidth, cardHeight);
            cardLp.gravity = Gravity.TOP | Gravity.START;
            cardLp.leftMargin = sideMargin;
            cardLp.rightMargin = sideMargin;
            cardLp.topMargin = cardTopMargin;

            // Insert card directly below popoverView so menu tooltips/shadows stay on top.
            int popoverIndex = rootGroup.indexOfChild(popoverView);
            if (popoverIndex >= 0) {
                rootGroup.addView(previewCard, popoverIndex, cardLp);
            } else {
                rootGroup.addView(previewCard, cardLp);
            }
            PREVIEW_CARDS.put(menuView, new WeakReference<>(previewCard));

            // Position & style Zalo's native action popover directly beneath the preview card
            // using the exact same FrameLayout margins (no fragile window-coordinate translation).
            styleAndPositionPopover(
                context, popoverView, previewCard, popLp, sideMargin,
                cardTopMargin, cardHeight, cardMenuGap, popoverH, maxPopH, safeBottom
            );

            // Haptic feedback like iOS 3D Touch / Haptic Touch Peek.
            try {
                rootGroup.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            } catch (Throwable ignored) { }

            // Animate scrim, Peek card, and staggered action menu.
            if (scrimView != null) {
                scrimView.setVisibility(View.VISIBLE);
                scrimView.setBackgroundColor(dark ? 0x66000000 : 0x48000000);
                scrimView.setAlpha(0f);
                scrimView.animate()
                    .alpha(1f)
                    .setDuration(220L)
                    .setInterpolator(new DecelerateInterpolator(1.6f))
                    .start();
            }

            previewCard.setPivotX(cardWidth * 0.5f);
            previewCard.setPivotY(cardHeight * 0.5f);
            previewCard.setAlpha(0f);
            previewCard.setScaleX(0.86f);
            previewCard.setScaleY(0.86f);
            previewCard.setTranslationY(dp(context, 20));
            previewCard.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(300L)
                .setInterpolator(new OvershootInterpolator(0.8f))
                .start();

            popoverView.setVisibility(View.VISIBLE);
            popoverView.setPivotX(popoverW > 0 ? popoverW * 0.25f : dp(context, 48));
            popoverView.setPivotY(0f);
            popoverView.setAlpha(0f);
            popoverView.setScaleX(0.88f);
            popoverView.setScaleY(0.88f);
            popoverView.setTranslationX(0f);
            popoverView.setTranslationY(-dp(context, 10));
            popoverView.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationX(0f)
                .translationY(0f)
                .setStartDelay(55L)
                .setDuration(250L)
                .setInterpolator(new OvershootInterpolator(0.75f))
                .start();

            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to render chat preview; falling back to default menu", t);
            clearBlur(menuView);
            return false;
        }
    }

    /** Called at the start of ConversationContextMenuView's exit animation. */
    public static void onDismissPreview(Object menuView) {
        if (menuView == null) return;
        clearBlur(menuView);
        WeakReference<View> cardRef = PREVIEW_CARDS.remove(menuView);
        View card = cardRef != null ? cardRef.get() : null;
        if (card != null) {
            card.animate().cancel();
            card.animate()
                .alpha(0f)
                .scaleX(0.90f)
                .scaleY(0.90f)
                .setDuration(160L)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .start();
        }
    }

    /** Called in ConversationContextMenuView destroy to guarantee blur cleanup. */
    public static void onDestroyPreview(Object menuView) {
        if (menuView == null) return;
        clearBlur(menuView);
        PREVIEW_CARDS.remove(menuView);
    }

    // ---- Preview Card Construction ----

    private static LinearLayout buildPreviewCard(
        Context context,
        String ownerId,
        RowInfo rowInfo,
        List<PreviewMessage> messages,
        boolean dark,
        boolean vi,
        int cardWidth,
        int cardHeight
    ) {
        int cardBg = dark ? 0xFF1C1E22 : 0xFFF7F9FC;
        int headerBg = dark ? 0xFF23262C : 0xFFFFFFFF;
        int chatBg = dark ? 0xFF141619 : 0xFFE9EFF6;
        int dividerColor = dark ? 0x22FFFFFF : 0x18000000;
        int borderColor = dark ? 0x30FFFFFF : 0x22000000;
        int titleColor = dark ? 0xFFF2F4F8 : 0xFF14171A;
        int badgeColor = dark ? 0xFF5BA4FF : 0xFF0068FF;
        int mutedColor = dark ? 0xFF8E95A0 : 0xFF6B7685;

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setFocusable(true);

        GradientDrawable cardBgDrawable = new GradientDrawable();
        cardBgDrawable.setColor(cardBg);
        float cornerRadius = dp(context, 24);
        cardBgDrawable.setCornerRadius(cornerRadius);
        cardBgDrawable.setStroke(dp(context, 1), borderColor);
        card.setBackground(cardBgDrawable);
        card.setElevation(dp(context, 18));
        card.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadius);
            }
        });
        card.setClipToOutline(true);

        // Header bar
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(headerBg);
        header.setPadding(dp(context, 14), dp(context, 10), dp(context, 14), dp(context, 10));

        View avatarView = buildAvatarView(context, rowInfo, dark);
        LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(
            dp(context, 38), dp(context, 38)
        );
        avatarLp.setMarginEnd(dp(context, 10));
        header.addView(avatarView, avatarLp);

        LinearLayout titleCol = new LinearLayout(context);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams titleColLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );

        TextView titleTv = new TextView(context);
        titleTv.setText(!TextUtils.isEmpty(rowInfo.title) ? rowInfo.title : (vi ? "Đoạn chat" : "Conversation"));
        titleTv.setTextColor(titleColor);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(titleTv);

        TextView subtitleTv = new TextView(context);
        subtitleTv.setText(vi ? "Xem trước • Không gửi Đã xem" : "Preview • Read-only");
        subtitleTv.setTextColor(badgeColor);
        subtitleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        subtitleTv.setSingleLine(true);
        subtitleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(subtitleTv);

        header.addView(titleCol, titleColLp);
        card.addView(header, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Hairline divider
        View divider = new View(context);
        divider.setBackgroundColor(dividerColor);
        card.addView(divider, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1) / 2)
        ));

        // Scrollable chat transcript viewport
        ScrollView scrollView = new ScrollView(context);
        scrollView.setBackgroundColor(chatBg);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

        LinearLayout msgContainer = new LinearLayout(context);
        msgContainer.setOrientation(LinearLayout.VERTICAL);
        msgContainer.setGravity(Gravity.BOTTOM);
        msgContainer.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 12));

        int maxBubbleW = Math.round(cardWidth * 0.78f);

        populateBubbles(context, msgContainer, rowInfo, messages, dark, vi, maxBubbleW, mutedColor);

        scrollView.addView(msgContainer, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        card.addView(scrollView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ));

        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));

        // If the thread wasn't in RAM cache, query Zalo's local SQLite cache off the main thread
        // (100% local read-only; no network request or read receipt).
        if (messages.isEmpty() && !TextUtils.isEmpty(ownerId)) {
            WeakReference<LinearLayout> containerRef = new WeakReference<>(msgContainer);
            WeakReference<ScrollView> scrollRef = new WeakReference<>(scrollView);
            new Thread(() -> {
                List<PreviewMessage> loaded = loadLocalDbMessages(ownerId, vi);
                if (loaded.isEmpty()) return;
                ScrollView sv = scrollRef.get();
                LinearLayout mc = containerRef.get();
                if (sv == null || mc == null) return;
                sv.post(() -> {
                    if (!sv.isAttachedToWindow()) return;
                    mc.removeAllViews();
                    populateBubbles(context, mc, rowInfo, loaded, dark, vi, maxBubbleW, mutedColor);
                    sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
                });
            }, "aqua-zalo-preview").start();
        }
        return card;
    }

    private static void populateBubbles(
        Context context,
        LinearLayout msgContainer,
        RowInfo rowInfo,
        List<PreviewMessage> messages,
        boolean dark,
        boolean vi,
        int maxBubbleW,
        int mutedColor
    ) {
        if (!messages.isEmpty()) {
            for (int i = 0; i < messages.size(); i++) {
                PreviewMessage msg = messages.get(i);
                View bubbleRow = buildMessageBubble(context, msg, dark, maxBubbleW);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                rowLp.topMargin = i == 0 ? 0 : dp(context, 6);
                msgContainer.addView(bubbleRow, rowLp);
            }
        } else {
            String fallbackText = !TextUtils.isEmpty(rowInfo.snippet)
                ? rowInfo.snippet
                : (vi ? "Chưa có tin nhắn" : "No messages yet");
            PreviewMessage fallback = new PreviewMessage(fallbackText, false, rowInfo.timeText);
            msgContainer.addView(buildMessageBubble(context, fallback, dark, maxBubbleW),
                new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ));
        }
    }

    private static View buildAvatarView(Context context, RowInfo rowInfo, boolean dark) {
        if (rowInfo.avatarBitmap != null) {
            ImageView iv = new ImageView(context);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageBitmap(rowInfo.avatarBitmap);
            iv.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            iv.setClipToOutline(true);
            return iv;
        }
        TextView initial = new TextView(context);
        String letter = "?";
        if (!TextUtils.isEmpty(rowInfo.title)) {
            letter = rowInfo.title.trim().substring(0, 1).toUpperCase(Locale.getDefault());
        }
        initial.setText(letter);
        initial.setGravity(Gravity.CENTER);
        initial.setTextColor(Color.WHITE);
        initial.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        initial.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(dark ? 0xFF2B6CB0 : 0xFF0068FF);
        initial.setBackground(circle);
        return initial;
    }

    private static View buildMessageBubble(
        Context context,
        PreviewMessage msg,
        boolean dark,
        int maxBubbleWidth
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(msg.outgoing ? Gravity.END : Gravity.START);

        LinearLayout bubble = new LinearLayout(context);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 7));

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 16));
        if (msg.outgoing) {
            bg.setColor(dark ? 0xFF1B4D7A : 0xFFD5F1FF);
            bg.setStroke(dp(context, 1) / 2, dark ? 0x33FFFFFF : 0x1A0068FF);
        } else {
            bg.setColor(dark ? 0xFF25282E : 0xFFFFFFFF);
            bg.setStroke(dp(context, 1) / 2, dark ? 0x22FFFFFF : 0x14000000);
        }
        bubble.setBackground(bg);

        TextView bodyTv = new TextView(context);
        bodyTv.setText(msg.text);
        bodyTv.setTextColor(dark ? 0xFFF1F4F8 : 0xFF16191D);
        bodyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        bodyTv.setMaxWidth(maxBubbleWidth);
        bodyTv.setLineSpacing(dp(context, 2), 1f);
        bubble.addView(bodyTv);

        if (!TextUtils.isEmpty(msg.timeLabel)) {
            TextView timeTv = new TextView(context);
            timeTv.setText(msg.timeLabel);
            timeTv.setTextColor(dark ? 0x99CBD4E0 : 0x88526070);
            timeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            timeLp.gravity = Gravity.END;
            timeLp.topMargin = dp(context, 3);
            bubble.addView(timeTv, timeLp);
        }

        row.addView(bubble, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return row;
    }

    private static void styleAndPositionPopover(
        Context context,
        View popoverView,
        View previewCard,
        FrameLayout.LayoutParams popLp,
        int sideMargin,
        int cardTopMargin,
        int cardHeight,
        int cardMenuGap,
        int measuredPopH,
        int maxPopH,
        int safeBottom
    ) {
        popLp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        popLp.height = measuredPopH > maxPopH ? maxPopH : ViewGroup.LayoutParams.WRAP_CONTENT;
        popLp.gravity = Gravity.TOP | Gravity.START;
        popLp.leftMargin = sideMargin;
        popLp.rightMargin = sideMargin;
        popLp.topMargin = cardTopMargin + cardHeight + cardMenuGap;
        popLp.bottomMargin = 0;
        popoverView.setLayoutParams(popLp);
        popoverView.setTranslationX(0f);
        popoverView.setTranslationY(0f);

        // If the RecyclerView inside PopoverView finishes laying out taller than initially measured
        // and would overflow safeBottom, trim previewCard height slightly and keep the exact gap.
        final int minCardH = dp(context, 160);
        popoverView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (previewCard.getParent() == null) {
                    v.removeOnLayoutChangeListener(this);
                    return;
                }
                int overflow = b - safeBottom;
                if (overflow <= dp(context, 2)) return;
                v.post(() -> {
                    if (previewCard.getParent() == null) return;
                    ViewGroup.LayoutParams clp = previewCard.getLayoutParams();
                    ViewGroup.LayoutParams plp = v.getLayoutParams();
                    if (!(clp instanceof FrameLayout.LayoutParams) || !(plp instanceof FrameLayout.LayoutParams)) {
                        return;
                    }
                    FrameLayout.LayoutParams cflp = (FrameLayout.LayoutParams) clp;
                    FrameLayout.LayoutParams pflp = (FrameLayout.LayoutParams) plp;
                    int shrink = Math.min(overflow, Math.max(0, cflp.height - minCardH));
                    int remain = overflow - shrink;
                    if (shrink > 0) {
                        cflp.height -= shrink;
                        pflp.topMargin = cflp.topMargin + cflp.height + cardMenuGap;
                        previewCard.setLayoutParams(cflp);
                    }
                    if (remain > 0) {
                        int actualH = b - t;
                        int cappedH = Math.max(dp(context, 120), actualH - remain);
                        if (pflp.height != cappedH) {
                            pflp.height = cappedH;
                        }
                    }
                    if (shrink > 0 || remain > 0) {
                        v.setLayoutParams(pflp);
                    }
                });
            }
        });

        popoverView.setElevation(dp(context, 16));
        float menuRadius = dp(context, 20);
        popoverView.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), menuRadius);
            }
        });
        popoverView.setClipToOutline(true);
    }

    // ---- Read-Only In-Memory & Local DB Message Reader ----

    private static Object getRepoSingleton() throws Exception {
        String repoClass = repoClassName();
        String companionField = repoCompanionFieldName();
        String getterMethod = repoGetterMethodName();
        if (repoClass.isEmpty() || companionField.isEmpty() || getterMethod.isEmpty()) return null;
        Class<?> repoClazz = Class.forName(repoClass);
        Object companion = repoClazz.getField(companionField).get(null);
        if (companion == null) return null;
        Method getter = findNoArgMethod(companion.getClass(), getterMethod);
        return getter != null ? getter.invoke(companion) : null;
    }

    private static List<PreviewMessage> loadCachedMessages(String ownerId, boolean vi) {
        List<PreviewMessage> result = new ArrayList<>();
        if (TextUtils.isEmpty(ownerId)) return result;

        String lookupMethod = cacheLookupMethodName();
        String listField = cacheListFieldName();
        if (lookupMethod.isEmpty() || listField.isEmpty() || msgTextFieldName().isEmpty()) {
            return result;
        }

        try {
            Object repo = getRepoSingleton();
            if (repo == null) return result;
            Method lookup = repo.getClass().getMethod(lookupMethod, String.class);
            Object threadCache = lookup.invoke(repo, ownerId);
            if (threadCache == null) return result;

            List<Object> snapshot;
            synchronized (threadCache) {
                Object listObj = readField(threadCache, listField);
                if (!(listObj instanceof List<?>)) return result;
                List<?> rawList = (List<?>) listObj;
                if (rawList.isEmpty()) return result;
                int start = Math.max(0, rawList.size() - MAX_MESSAGES);
                snapshot = new ArrayList<>(rawList.size() - start);
                for (int i = start; i < rawList.size(); i++) {
                    Object item = rawList.get(i);
                    if (item != null) snapshot.add(item);
                }
            }
            convertMessages(snapshot, result, vi);
        } catch (Throwable t) {
            Log.w(TAG, "Read-only RAM cache lookup skipped", t);
        }
        return result;
    }

    private static List<PreviewMessage> loadLocalDbMessages(String ownerId, boolean vi) {
        List<PreviewMessage> result = new ArrayList<>();
        if (TextUtils.isEmpty(ownerId)) return result;

        String recentMethod = repoLoadRecentMethodName();
        if (recentMethod.isEmpty() || msgTextFieldName().isEmpty()) return result;

        try {
            Object repo = getRepoSingleton();
            if (repo == null) return result;
            Method loadRecent = repo.getClass().getMethod(recentMethod, int.class, String.class);
            Object listObj = loadRecent.invoke(repo, MAX_MESSAGES, ownerId);
            if (!(listObj instanceof List<?>)) return result;
            List<?> rawList = (List<?>) listObj;
            if (rawList.isEmpty()) return result;

            List<Object> snapshot = new ArrayList<>(rawList.size());
            for (Object item : rawList) {
                if (item != null) snapshot.add(item);
            }
            // Sort chronologically oldest -> newest if DB returned newest-first.
            String timeField = msgTimeFieldName();
            if (!timeField.isEmpty() && snapshot.size() >= 2) {
                long firstTs = readLongField(snapshot.get(0), timeField);
                long lastTs = readLongField(snapshot.get(snapshot.size() - 1), timeField);
                if (firstTs > lastTs) {
                    java.util.Collections.reverse(snapshot);
                }
            }
            convertMessages(snapshot, result, vi);
        } catch (Throwable t) {
            Log.w(TAG, "Read-only local DB lookup skipped", t);
        }
        return result;
    }

    private static void convertMessages(
        List<Object> rawItems,
        List<PreviewMessage> out,
        boolean vi
    ) {
        String textField = msgTextFieldName();
        String senderField = msgSenderFieldName();
        String timeField = msgTimeFieldName();
        String selfUid = ZaloEnv.currentAccount();
        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
        for (Object msgObj : rawItems) {
            String text = describeMessage(msgObj, textField, vi);
            if (TextUtils.isEmpty(text)) continue;
            String sender = !senderField.isEmpty() ? asString(readField(msgObj, senderField)) : null;
            boolean outgoing = selfUid != null && !selfUid.isEmpty() && selfUid.equals(sender);

            String timeLabel = "";
            if (!timeField.isEmpty()) {
                long ts = readLongField(msgObj, timeField);
                if (ts > 0L) {
                    timeLabel = timeFmt.format(new Date(ts));
                }
            }
            out.add(new PreviewMessage(text, outgoing, timeLabel));
        }
    }

    /**
     * Produces human-readable text for a Zalo ChatContent. Text messages use Zalo's own display getter;
     * rich messages (stickers, photos, files, links) store raw JSON in the msg field, so those are
     * decoded into a short label or their title/caption.
     */
    private static String describeMessage(Object msgObj, String textField, boolean vi) {
        String display = null;
        String methodName = msgDisplayMethodName();
        if (!methodName.isEmpty()) {
            try {
                Method m = msgObj.getClass().getDeclaredMethod(methodName, boolean.class);
                m.setAccessible(true);
                Object r = m.invoke(msgObj, Boolean.FALSE);
                if (r instanceof String) display = ((String) r).trim();
            } catch (Throwable ignored) { }
        }
        if (!TextUtils.isEmpty(display) && !looksLikeJson(display)) return display;

        String raw = asString(readField(msgObj, textField));
        if (raw != null) raw = raw.trim();
        String json = looksLikeJson(display) ? display : (looksLikeJson(raw) ? raw : null);
        if (json != null) {
            String fromJson = describeJson(json, vi);
            if (!TextUtils.isEmpty(fromJson)) return fromJson;
        }
        if (!TextUtils.isEmpty(raw)) return raw;
        if (!TextUtils.isEmpty(display)) return display;
        return vi ? "[Tin nhắn phương tiện / đính kèm]" : "[Media / Attachment]";
    }

    private static boolean looksLikeJson(String s) {
        if (s == null || s.length() < 2) return false;
        char c = s.charAt(0);
        char e = s.charAt(s.length() - 1);
        return (c == '{' && e == '}') || (c == '[' && e == ']');
    }

    private static String describeJson(String json, boolean vi) {
        try {
            if (json.charAt(0) == '[') return vi ? "[Tin nhắn nhiều phần]" : "[Multi-part message]";
            org.json.JSONObject o = new org.json.JSONObject(json);
            String[] textKeys = {"msg", "text", "content", "caption", "title", "description"};
            for (String k : textKeys) {
                String v = o.optString(k, "").trim();
                if (!v.isEmpty() && !looksLikeJson(v) && !v.startsWith("http")) {
                    boolean isFileOrImg = o.has("href") || o.has("thumb") || o.has("fileName");
                    if (o.has("fileName")) return (vi ? "[Tệp] " : "[File] ") + v;
                    return isFileOrImg ? (vi ? "[Hình ảnh] " : "[Photo] ") + v : v;
                }
            }
            if (o.has("fileName")) {
                String n = o.optString("fileName", "");
                return (vi ? "[Tệp] " : "[File] ") + n;
            }
            if (o.has("catId") || o.has("stickerId") || (o.has("id") && o.has("type"))) {
                return vi ? "[Sticker]" : "[Sticker]";
            }
            if (o.has("duration")) return vi ? "[Tin nhắn thoại / video]" : "[Voice / video message]";
            if (o.has("lat") || o.has("lng") || o.has("latitude")) return vi ? "[Vị trí]" : "[Location]";
            if (o.has("href") || o.has("thumb")) {
                String href = o.optString("href", "");
                boolean link = href.startsWith("http") && !o.has("thumb");
                return link ? href : (vi ? "[Hình ảnh]" : "[Photo]");
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static long readLongField(Object obj, String fieldName) {
        Object val = readField(obj, fieldName);
        return val instanceof Number ? ((Number) val).longValue() : 0L;
    }

    // ---- Row Metadata Extraction ----

    private static RowInfo extractRowInfo(Context context, View highlightView, Object item) {
        RowInfo info = new RowInfo();
        if (highlightView != null) {
            List<TextView> textViews = new ArrayList<>();
            List<ImageView> imageViews = new ArrayList<>();
            collectViews(highlightView, textViews, imageViews);

            int minAvatarPx = dp(context, 28);
            for (ImageView iv : imageViews) {
                if (iv.getVisibility() != View.VISIBLE) continue;
                Drawable d = iv.getDrawable();
                if (d == null) continue;
                int w = iv.getWidth() > 0 ? iv.getWidth() : d.getIntrinsicWidth();
                int h = iv.getHeight() > 0 ? iv.getHeight() : d.getIntrinsicHeight();
                if (w >= minAvatarPx && h >= minAvatarPx) {
                    info.avatarBitmap = drawableToBitmap(d, dp(context, 48));
                    if (info.avatarBitmap != null) break;
                }
            }

            for (TextView tv : textViews) {
                if (tv.getVisibility() != View.VISIBLE) continue;
                CharSequence cs = tv.getText();
                if (cs == null) continue;
                String s = cs.toString().trim();
                if (s.isEmpty()) continue;
                if (info.title == null) {
                    info.title = s;
                } else if (info.timeText == null && isLikelyTimestamp(s)) {
                    info.timeText = s;
                } else if (info.snippet == null) {
                    info.snippet = s;
                }
            }
        }
        return info;
    }

    private static boolean isLikelyTimestamp(String s) {
        if (s.length() > 14) return false;
        String lower = s.toLowerCase(Locale.ROOT);
        return s.contains(":")
            || lower.endsWith("phút") || lower.endsWith("giờ") || lower.endsWith("ngày")
            || lower.endsWith("min") || lower.endsWith("hr") || lower.endsWith("h")
            || lower.endsWith("m") || lower.equals("vừa xong") || lower.equals("just now")
            || lower.equals("hôm qua") || lower.equals("yesterday")
            || s.matches("\\d{1,2}/\\d{1,2}(/\\d{2,4})?");
    }

    private static String extractOwnerId(Object item) {
        if (item == null) return null;
        String methodName = itemIdMethodName();
        if (methodName.isEmpty()) return null;
        try {
            Method m = findNoArgMethod(item.getClass(), methodName);
            if (m != null) {
                Object val = m.invoke(item);
                return val instanceof String ? (String) val : null;
            }
        } catch (Throwable ignored) { }
        return null;
    }

    // ---- Backdrop Blur (API 31+ RenderEffect on sibling layers; API 26-30 blurred snapshot) ----

    private static void applyBackdropBlur(
        Object menuView,
        ViewGroup rootGroup,
        View scrimView,
        boolean dark
    ) {
        Activity activity = ZaloEnv.activityOf(rootGroup.getContext());
        if (activity == null || activity.getWindow() == null) return;
        View contentView = activity.findViewById(android.R.id.content);
        if (!(contentView instanceof ViewGroup)) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Find the ancestor of rootGroup that is a direct child of contentView, then blur
            // only the sibling layers underneath so the preview card & popover stay crisp.
            View branch = rootGroup;
            ViewParent parent = branch.getParent();
            while (parent instanceof View && parent != contentView) {
                branch = (View) parent;
                parent = branch.getParent();
            }
            if (parent == contentView) {
                ViewGroup contentGroup = (ViewGroup) contentView;
                List<WeakReference<View>> blurred = new ArrayList<>();
                RenderEffect effect = RenderEffect.createBlurEffect(22f, 22f, Shader.TileMode.CLAMP);
                for (int i = 0; i < contentGroup.getChildCount(); i++) {
                    View child = contentGroup.getChildAt(i);
                    if (child != null && child != branch && child.getVisibility() == View.VISIBLE) {
                        child.setRenderEffect(effect);
                        blurred.add(new WeakReference<>(child));
                    }
                }
                if (!blurred.isEmpty()) {
                    BLURRED_VIEWS.put(menuView, blurred);
                    return;
                }
            }
        }

        // Fallback for API 26-30 (or single-child hierarchy): downsampled box-blurred snapshot.
        try {
            int w = contentView.getWidth();
            int h = contentView.getHeight();
            if (w <= 0 || h <= 0) return;
            int scale = 10;
            int bw = Math.max(16, w / scale);
            int bh = Math.max(16, h / scale);
            Bitmap bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            canvas.scale(1f / scale, 1f / scale);
            int prevVis = rootGroup.getVisibility();
            rootGroup.setVisibility(View.INVISIBLE);
            try {
                contentView.draw(canvas);
            } finally {
                rootGroup.setVisibility(prevVis);
            }
            fastBoxBlur(bmp, 4);
            ImageView overlay = new ImageView(rootGroup.getContext());
            overlay.setTag(BLUR_OVERLAY_TAG);
            overlay.setScaleType(ImageView.ScaleType.CENTER_CROP);
            overlay.setImageBitmap(bmp);
            overlay.setAlpha(0f);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            );
            rootGroup.addView(overlay, 0, lp);
            overlay.animate().alpha(1f).setDuration(200L).start();
            BLUR_OVERLAYS.put(menuView, new WeakReference<>(overlay));
        } catch (Throwable ignored) { }
    }

    private static void clearBlur(Object menuView) {
        List<WeakReference<View>> blurred = BLURRED_VIEWS.remove(menuView);
        if (blurred != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            for (WeakReference<View> ref : blurred) {
                View v = ref.get();
                if (v != null) {
                    try {
                        v.setRenderEffect(null);
                    } catch (Throwable ignored) { }
                }
            }
        }
        WeakReference<View> overlayRef = BLUR_OVERLAYS.remove(menuView);
        View overlay = overlayRef != null ? overlayRef.get() : null;
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private static void fastBoxBlur(Bitmap bitmap, int radius) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int[] pix = new int[w * h];
        int[] tmp = new int[w * h];
        bitmap.getPixels(pix, 0, w, 0, 0, w, h);
        for (int pass = 0; pass < 2; pass++) {
            for (int y = 0; y < h; y++) {
                int rSum = 0, gSum = 0, bSum = 0, count = 0;
                for (int x = -radius; x <= radius; x++) {
                    int cx = Math.max(0, Math.min(w - 1, x));
                    int p = pix[y * w + cx];
                    rSum += (p >> 16) & 0xFF;
                    gSum += (p >> 8) & 0xFF;
                    bSum += p & 0xFF;
                    count++;
                }
                for (int x = 0; x < w; x++) {
                    tmp[y * w + x] = 0xFF000000
                        | ((rSum / count) << 16)
                        | ((gSum / count) << 8)
                        | (bSum / count);
                    int outX = Math.max(0, Math.min(w - 1, x - radius));
                    int inX = Math.max(0, Math.min(w - 1, x + radius + 1));
                    int pOut = pix[y * w + outX];
                    int pIn = pix[y * w + inX];
                    rSum += ((pIn >> 16) & 0xFF) - ((pOut >> 16) & 0xFF);
                    gSum += ((pIn >> 8) & 0xFF) - ((pOut >> 8) & 0xFF);
                    bSum += (pIn & 0xFF) - (pOut & 0xFF);
                }
            }
            for (int x = 0; x < w; x++) {
                int rSum = 0, gSum = 0, bSum = 0, count = 0;
                for (int y = -radius; y <= radius; y++) {
                    int cy = Math.max(0, Math.min(h - 1, y));
                    int p = tmp[cy * w + x];
                    rSum += (p >> 16) & 0xFF;
                    gSum += (p >> 8) & 0xFF;
                    bSum += p & 0xFF;
                    count++;
                }
                for (int y = 0; y < h; y++) {
                    pix[y * w + x] = 0xFF000000
                        | ((rSum / count) << 16)
                        | ((gSum / count) << 8)
                        | (bSum / count);
                    int outY = Math.max(0, Math.min(h - 1, y - radius));
                    int inY = Math.max(0, Math.min(h - 1, y + radius + 1));
                    int pOut = tmp[outY * w + x];
                    int pIn = tmp[inY * w + x];
                    rSum += ((pIn >> 16) & 0xFF) - ((pOut >> 16) & 0xFF);
                    gSum += ((pIn >> 8) & 0xFF) - ((pOut >> 8) & 0xFF);
                    bSum += (pIn & 0xFF) - (pOut & 0xFF);
                }
            }
        }
        bitmap.setPixels(pix, 0, w, 0, 0, w, h);
    }

    // ---- Utilities ----

    private static boolean detectDarkMode(Context context, View highlightView, View popoverView) {
        // Check Zalo's in-app theme via primary text luminance on the bound row first.
        if (highlightView != null) {
            List<TextView> tvs = new ArrayList<>();
            collectViews(highlightView, tvs, new ArrayList<>());
            for (TextView tv : tvs) {
                if (tv.getVisibility() == View.VISIBLE && !TextUtils.isEmpty(tv.getText())) {
                    int c = tv.getCurrentTextColor();
                    int r = Color.red(c), g = Color.green(c), b = Color.blue(c);
                    double lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                    return lum > 0.55;
                }
            }
        }
        int uiMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static void removeExistingCard(ViewGroup rootGroup) {
        for (int i = rootGroup.getChildCount() - 1; i >= 0; i--) {
            View child = rootGroup.getChildAt(i);
            Object tag = child.getTag();
            if (Integer.valueOf(PREVIEW_CARD_TAG).equals(tag)
                || Integer.valueOf(BLUR_OVERLAY_TAG).equals(tag)) {
                rootGroup.removeViewAt(i);
            }
        }
    }

    private static void collectViews(View view, List<TextView> texts, List<ImageView> images) {
        if (view instanceof TextView) {
            texts.add((TextView) view);
        } else if (view instanceof ImageView) {
            images.add((ImageView) view);
        } else if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectViews(vg.getChildAt(i), texts, images);
            }
        }
    }

    private static Bitmap drawableToBitmap(Drawable drawable, int targetSizePx) {
        try {
            if (drawable instanceof BitmapDrawable) {
                Bitmap src = ((BitmapDrawable) drawable).getBitmap();
                if (src != null && !src.isRecycled()) return src;
            }
            int size = Math.max(targetSizePx, 64);
            Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            Drawable copy = drawable.getConstantState() != null
                ? drawable.getConstantState().newDrawable().mutate()
                : drawable;
            copy.setBounds(0, 0, size, size);
            copy.draw(canvas);
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int getTopInset(View view, Context context) {
        try {
            WindowInsets insets = view.getRootWindowInsets();
            if (insets != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    return insets.getInsets(WindowInsets.Type.statusBars()).top;
                }
                return insets.getSystemWindowInsetTop();
            }
        } catch (Throwable ignored) { }
        return dp(context, 28);
    }

    private static int getBottomInset(View view, Context context) {
        try {
            WindowInsets insets = view.getRootWindowInsets();
            if (insets != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    return insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                }
                return insets.getSystemWindowInsetBottom();
            }
        } catch (Throwable ignored) { }
        return dp(context, 20);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static View asView(Object obj) {
        return obj instanceof View ? (View) obj : null;
    }

    private static String asString(Object obj) {
        return obj instanceof String ? (String) obj : null;
    }

    private static Object readField(Object target, String name) {
        if (target == null || name == null || name.isEmpty()) return null;
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static final class RowInfo {
        Bitmap avatarBitmap;
        String title;
        String snippet;
        String timeText;
    }

    private static final class PreviewMessage {
        final String text;
        final boolean outgoing;
        final String timeLabel;

        PreviewMessage(String text, boolean outgoing, String timeLabel) {
            this.text = text;
            this.outgoing = outgoing;
            this.timeLabel = timeLabel;
        }
    }
}
