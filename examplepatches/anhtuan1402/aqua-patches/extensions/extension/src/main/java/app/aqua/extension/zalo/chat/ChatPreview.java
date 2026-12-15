package app.aqua.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/**
 * iPhone-style Peek & Pop chat preview on long press in Zalo's conversation list
 * (both Messages tab and Stranger Messages).
 *
 * Hosts Zalo's native ChatView inside the rounded Peek card for authentic media, stickers,
 * files, voice, themes, and scrolling, while strictly blocking all read-receipt/unread
 * mutations (falls back to the local SQLite/RAM bubble renderer if native hosting fails).
 */
@SuppressWarnings("unused")
public final class ChatPreview {
    private static final String TAG = "AquaZaloPreview";
    private static final int PREVIEW_CARD_TAG = 0x7E5A7401;
    private static final int BLUR_OVERLAY_TAG = 0x7E5A7402;
    private static final int PREVIEW_CHAT_CONTAINER_ID = 0x7E5A7410;
    private static final int INITIAL_MESSAGES = 50;
    private static final int PAGE_STEP = 50;
    private static final int MAX_MESSAGES = 250;

    private static final WeakHashMap<Object, List<WeakReference<View>>> BLURRED_VIEWS =
        new WeakHashMap<>();
    private static final WeakHashMap<Object, WeakReference<View>> PREVIEW_CARDS =
        new WeakHashMap<>();
    private static final WeakHashMap<Object, WeakReference<View>> BLUR_OVERLAYS =
        new WeakHashMap<>();
    private static final Map<Object, PreviewSession> PREVIEW_CHATS =
        Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<Object, WeakReference<PreviewSession>> PREVIEW_HOST_VIEW_MANAGERS =
        Collections.synchronizedMap(new IdentityHashMap<>());
    private static final WeakHashMap<Object, WeakReference<PreviewSession>> MENU_SESSIONS =
        new WeakHashMap<>();

    private static final ExecutorService MEDIA_EXECUTOR = Executors.newFixedThreadPool(3);
    private static final LruCache<String, Bitmap> MEDIA_BITMAP_CACHE =
        new LruCache<String, Bitmap>(8 * 1024 * 1024) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount();
            }
        };

    private ChatPreview() { }

    // ---- Baked obfuscated symbol names (populated at patch time by PreviewChatOnLongPressPatch) ----

    private static String popoverFieldName() { return ""; }
    private static String highlightFieldName() { return ""; }
    private static String rootFieldName() { return ""; }
    private static String bindingFieldName() { return ""; }
    private static String scrimFieldName() { return ""; }
    private static String itemFieldName() { return ""; }
    private static String itemIdMethodName() { return ""; }
    private static String itemProfileFieldName() { return ""; }
    private static String childManagerMethodName() { return ""; }
    private static String childManagerFieldName() { return ""; }
    private static String viewManagerShowMethodName() { return ""; }
    private static String viewManagerDestroyChildrenMethodName() { return ""; }
    private static String activityViewManagerFieldName() { return ""; }
    private static String viewManagerTagFieldName() { return ""; }
    private static String viewManagerShowClassMethodName() { return ""; }
    private static String avatarSlotsFieldName() { return ""; }
    private static String z2dBitmapFieldName() { return ""; }
    private static String z2dDrawableFieldName() { return ""; }
    private static String avatarDefaultDrawableFieldName() { return ""; }
    private static String avatarSlotCountFieldName() { return ""; }
    private static String convTitleFieldName() { return ""; }
    private static String convAvatarFieldName() { return ""; }
    private static String profileAvatarFieldName() { return ""; }
    private static String convGroupMethodName() { return ""; }
    private static String groupAvatarFieldName() { return ""; }
    private static String chatViewClassName() { return ""; }
    private static String chatBundleClassName() { return ""; }
    private static String chatBundleBuildMethodName() { return ""; }
    private static String chatBundleSetProfileMethodName() { return ""; }
    private static String chatActionBarFieldName() { return ""; }
    private static String chatInputBarFieldName() { return ""; }
    private static String chatComposePanelFieldName() { return ""; }
    private static String chatEditTextFieldName() { return ""; }
    private static String chatViewPresenterFieldName() { return ""; }
    private static String chatHolderFieldName() { return ""; }
    private static String holderDrawerFieldName() { return ""; }
    private static String holderRightDrawerFieldName() { return ""; }
    private static String holderFrameFieldName() { return ""; }
    private static String holderListFieldName() { return ""; }
    private static String frameActionBarFieldName() { return ""; }
    private static String frameInputBarFieldName() { return ""; }
    private static String setEnableSwipeMethodName() { return ""; }
    private static String setMultiSelectMethodName() { return ""; }
    private static String swipeListenerChatFieldName() { return ""; }
    private static String presenterViewFieldName() { return ""; }
    private static String presenterConvHolderFieldName() { return ""; }
    private static String convHolderActiveFieldName() { return ""; }
    private static String presenterDecryptE2eeMethodName() { return ""; }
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
    private static String msgTypeFieldName() { return ""; }
    private static String msgAttachFieldName() { return ""; }
    private static String msgAttachTitleFieldName() { return ""; }
    private static String msgLocalPathFieldName() { return ""; }
    private static String msgThumbFieldName() { return ""; }
    private static String msgHrefFieldName() { return ""; }
    private static String msgAttachThumbFieldName() { return ""; }
    private static String msgAttachHrefFieldName() { return ""; }
    private static String msgAttachDescFieldName() { return ""; }
    private static String msgAttachActionFieldName() { return ""; }
    private static String msgAttachParamsFieldName() { return ""; }
    private static String msgThumbPathMethodName() { return ""; }
    private static String msgAltThumbMethodName() { return ""; }
    private static String msgRichThumbMethodName() { return ""; }
    private static String msgRichHrefMethodName() { return ""; }
    private static String msgMediaSizeMethodName() { return ""; }

    // ---- Native ChatView Preview Guards & Lifecycle Hooks ----

    public static boolean isPreviewChat(Object chatView) {
        return chatView != null && PREVIEW_CHATS.containsKey(chatView);
    }

    public static boolean hasActivePreview() {
        synchronized (PREVIEW_CHATS) {
            return !PREVIEW_CHATS.isEmpty();
        }
    }

    public static boolean isPreviewPresenter(Object presenter) {
        if (presenter == null) return false;
        String fieldName = presenterViewFieldName();
        if (fieldName.isEmpty()) return false;
        return isPreviewChat(readField(presenter, fieldName));
    }

    public static boolean isPreviewSwipeListener(Object listener) {
        if (listener == null) return false;
        String fieldName = swipeListenerChatFieldName();
        if (fieldName.isEmpty()) return false;
        return isPreviewChat(readField(listener, fieldName));
    }

    public static boolean isInsidePreviewHost(View view) {
        if (view instanceof PreviewChatHostLayout) return true;
        ViewParent cur = view != null ? view.getParent() : null;
        while (cur != null) {
            if (cur instanceof PreviewChatHostLayout) return true;
            cur = cur.getParent();
        }
        return false;
    }

    public static void onPreviewChatViewCreated(Object chatView, View root) {
        if (!isPreviewChat(chatView)) return;
        clearConvActiveFlag(chatView);
        hideChatChrome(chatView, root);
        if (root != null) {
            root.post(() -> {
                if (isPreviewChat(chatView)) {
                    clearConvActiveFlag(chatView);
                    hideChatChrome(chatView, root);
                }
            });
        }
    }

    public static void onPreviewChatResumed(Object chatView) {
        PreviewSession session = chatView != null ? PREVIEW_CHATS.get(chatView) : null;
        if (session == null || session.destroyed) return;
        clearConvActiveFlag(chatView);
        hideChatChrome(chatView, null);
        String decryptMethod = presenterDecryptE2eeMethodName();
        String presenterField = chatViewPresenterFieldName();
        if (!decryptMethod.isEmpty() && !presenterField.isEmpty() && !TextUtils.isEmpty(session.ownerId)) {
            Object presenter = readField(chatView, presenterField);
            if (presenter != null) {
                invokeStringMethod(presenter, decryptMethod, session.ownerId);
            }
        }
        PreviewChatHostLayout host = session.hostRef.get();
        if (host != null) {
            host.post(() -> {
                if (isPreviewChat(chatView)) {
                    hideChatChrome(chatView, null);
                }
            });
        }
    }

    public static void onPreviewChatDestroyed(Object chatView) {
        if (chatView == null) return;
        PreviewSession session = PREVIEW_CHATS.remove(chatView);
        if (session != null) {
            session.destroyed = true;
            if (session.childManager != null) {
                PREVIEW_HOST_VIEW_MANAGERS.remove(session.childManager);
            }
        }
        clearConvActiveFlag(chatView);
    }

    public static Object unwrapNonPreviewChat(Object chatView) {
        return isPreviewChat(chatView) ? null : chatView;
    }

    public static boolean isPreviewHostViewManager(Object viewManager) {
        if (viewManager == null) return false;
        WeakReference<PreviewSession> ref = PREVIEW_HOST_VIEW_MANAGERS.get(viewManager);
        PreviewSession session = ref != null ? ref.get() : null;
        return session != null && !session.destroyed && isPreviewChat(session.chatView);
    }

    public static void pushOnActivityViewManager(
        Object chatView,
        int reqCode,
        int animType,
        Bundle args,
        Class<?> cls
    ) {
        PreviewSession session = chatView != null ? PREVIEW_CHATS.get(chatView) : null;
        redirectClassPush(session, chatView, cls, args, reqCode, null, animType, true);
    }

    public static void redirectViewManagerPush(
        Object viewManager,
        Class<?> cls,
        Bundle args,
        int reqCode,
        String tag,
        int animType,
        boolean addToBackStack
    ) {
        WeakReference<PreviewSession> ref = viewManager != null
            ? PREVIEW_HOST_VIEW_MANAGERS.get(viewManager)
            : null;
        PreviewSession session = ref != null ? ref.get() : null;
        redirectClassPush(session, null, cls, args, reqCode, tag, animType, addToBackStack);
    }

    public static void redirectViewManagerPushSimple(
        Object viewManager,
        Class<?> cls,
        Bundle args,
        int animType,
        boolean addToBackStack
    ) {
        WeakReference<PreviewSession> ref = viewManager != null
            ? PREVIEW_HOST_VIEW_MANAGERS.get(viewManager)
            : null;
        PreviewSession session = ref != null ? ref.get() : null;
        redirectClassPush(session, null, cls, args, 0, null, animType, addToBackStack);
    }

    private static void redirectClassPush(
        PreviewSession session,
        Object chatView,
        Class<?> cls,
        Bundle args,
        int reqCode,
        String tag,
        int animType,
        boolean addToBackStack
    ) {
        if (cls == null) return;
        try {
            Activity activity = null;
            PreviewChatHostLayout host = session != null ? session.hostRef.get() : null;
            if (host != null) {
                activity = ZaloEnv.activityOf(host.getContext());
            }
            if (activity == null && chatView != null) {
                Object ctx = invokeNoArgObject(chatView, "getContext");
                if (ctx instanceof Context) activity = ZaloEnv.activityOf((Context) ctx);
            }
            if (activity == null && session != null && session.menuView != null) {
                Object ctx = invokeNoArgObject(session.menuView, "getContext");
                if (ctx instanceof Context) activity = ZaloEnv.activityOf((Context) ctx);
            }
            if (activity == null) return;

            String actMgrField = activityViewManagerFieldName();
            String showClassMethod = viewManagerShowClassMethodName();
            if (actMgrField.isEmpty() || showClassMethod.isEmpty()) return;

            Object actMgr = readField(activity, actMgrField);
            if (actMgr == null) return;

            String tagField = viewManagerTagFieldName();
            if (!tagField.isEmpty()) {
                clearObjectField(actMgr, tagField);
            }
            Method showFn = findMethodByNameAndArity(actMgr.getClass(), showClassMethod, 6);
            if (showFn != null) {
                showFn.invoke(actMgr, cls, args, reqCode, tag, animType, addToBackStack);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to redirect preview viewer push", t);
        }
    }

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

            // Clean up any stale preview from a previous invocation on this instance.
            destroyChildChatViews(menuView);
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
            int verticalPad = dp(context, 10);
            int cardMenuGap = dp(context, 10);
            int contentW = Math.max(dp(context, 240), screenW - padL - padR);
            int cardWidth = Math.max(dp(context, 240), contentW - sideMargin * 2);

            int safeTop = Math.max(topInset, padT) + verticalPad;
            int safeBottom = screenH - Math.max(bottomInset, padB) - verticalPad;
            int safeHeight = Math.max(dp(context, 320), safeBottom - safeTop);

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
            if (popoverH <= 0) popoverH = dp(context, 210);

            int minCardH = dp(context, 200);
            int maxPopH = Math.max(dp(context, 140), safeHeight - minCardH - cardMenuGap);
            int effectivePopH = Math.min(popoverH, maxPopH);
            int maxCardH = Math.max(minCardH, safeHeight - effectivePopH - cardMenuGap);
            int desiredCardH = Math.round(screenH * 0.58f);
            int cardHeight = Math.max(minCardH, Math.min(desiredCardH, maxCardH));

            int totalBlockH = cardHeight + cardMenuGap + effectivePopH;
            int blockTop = safeTop + Math.max(0, (safeHeight - totalBlockH) / 2);
            int cardTopMargin = Math.max(0, blockTop - padT);

            // Build and attach the 24dp rounded iPhone Peek card FIRST so rootGroup.findViewById
            // resolves PREVIEW_CHAT_CONTAINER_ID when hosting Zalo's native ChatView.
            FrameLayout chatArea = new FrameLayout(context);
            LinearLayout previewCard = buildPreviewCardShell(
                context, highlightView, item, ownerId, rowInfo, dark, vi, chatArea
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

            PreviewChatHostLayout nativeHost = new PreviewChatHostLayout(context);
            nativeHost.setId(PREVIEW_CHAT_CONTAINER_ID);
            chatArea.addView(nativeHost, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));

            final boolean[] fallbackApplied = new boolean[1];
            Runnable activateFallback = () -> {
                if (fallbackApplied[0] || !chatArea.isAttachedToWindow()) return;
                fallbackApplied[0] = true;
                destroyChildChatViews(menuView);
                chatArea.removeView(nativeHost);
                List<PreviewMessage> messages = loadCachedMessages(ownerId, vi);
                populateFallbackChatArea(
                    context, chatArea, ownerId, rowInfo, messages, dark, vi, cardWidth
                );
            };

            boolean nativeHosted = tryHostNativeChatView(menuView, ownerId, item, nativeHost);
            if (!nativeHosted) {
                fallbackApplied[0] = true;
                chatArea.removeView(nativeHost);
                List<PreviewMessage> messages = loadCachedMessages(ownerId, vi);
                populateFallbackChatArea(
                    context, chatArea, ownerId, rowInfo, messages, dark, vi, cardWidth
                );
            } else {
                // Safety net: if Zalo's view manager silently skips attaching ChatView, fall back cleanly.
                nativeHost.postDelayed(() -> {
                    if (!fallbackApplied[0]
                        && nativeHost.isAttachedToWindow()
                        && nativeHost.getChildCount() == 0) {
                        Log.w(TAG, "Native ChatView did not attach in time; using fallback preview");
                        activateFallback.run();
                    }
                }, 320L);
            }

            // Position & style Zalo's native action popover directly beneath the preview card.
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
            destroyChildChatViews(menuView);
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
            card.postDelayed(() -> destroyChildChatViews(menuView), 170L);
        } else {
            destroyChildChatViews(menuView);
        }
    }

    /** Called in ConversationContextMenuView destroy to guarantee blur & ChatView cleanup. */
    public static void onDestroyPreview(Object menuView) {
        if (menuView == null) return;
        clearBlur(menuView);
        PREVIEW_CARDS.remove(menuView);
        destroyChildChatViews(menuView);
    }

    // ---- Native ChatView Hosting & Chrome Suppression ----

    private static boolean tryHostNativeChatView(
        Object menuView,
        String ownerId,
        Object item,
        PreviewChatHostLayout host
    ) {
        if (menuView == null || TextUtils.isEmpty(ownerId)) return false;
        String childMgrMethod = childManagerMethodName();
        String showMethod = viewManagerShowMethodName();
        String chatClsName = chatViewClassName();
        String bundleClsName = chatBundleClassName();
        String bundleBuildMethod = chatBundleBuildMethodName();
        if (childMgrMethod.isEmpty() || showMethod.isEmpty() || chatClsName.isEmpty()
            || bundleClsName.isEmpty() || bundleBuildMethod.isEmpty()) {
            return false;
        }

        Object chatView = null;
        try {
            Method getChildMgr = findNoArgMethod(menuView.getClass(), childMgrMethod);
            if (getChildMgr == null) return false;
            Object childMgr = getChildMgr.invoke(menuView);
            if (childMgr == null) return false;

            Method showFn = findMethodByNameAndArity(childMgr.getClass(), showMethod, 7);
            if (showFn == null) return false;

            Class<?> bundleCls = Class.forName(bundleClsName);
            Constructor<?> bundleCtor = bundleCls.getConstructor(String.class);
            Object bundleBuilder = bundleCtor.newInstance(ownerId);

            Object profile = !itemProfileFieldName().isEmpty()
                ? readField(item, itemProfileFieldName())
                : null;
            if (profile == null) {
                profile = findProfileObject(item, 0);
            }
            String setProfileMethod = chatBundleSetProfileMethodName();
            if (profile != null && !setProfileMethod.isEmpty()) {
                Method sp = findMethodByNameAndArity(bundleCls, setProfileMethod, 1);
                if (sp != null) sp.invoke(bundleBuilder, profile);
            }

            Method buildFn = findNoArgMethod(bundleCls, bundleBuildMethod);
            if (buildFn == null) return false;
            Object argsObj = buildFn.invoke(bundleBuilder);
            if (!(argsObj instanceof Bundle)) return false;
            Bundle args = (Bundle) argsObj;
            args.putBoolean("EXTRA_OPEN_KEYBOARD", false);
            args.putBoolean("aqua_preview_mode", true);

            Class<?> chatViewCls = Class.forName(chatClsName);
            Constructor<?> chatCtor = chatViewCls.getDeclaredConstructor();
            chatCtor.setAccessible(true);
            chatView = chatCtor.newInstance();

            PreviewSession session = new PreviewSession(menuView, chatView, childMgr, ownerId, host);
            PREVIEW_CHATS.put(chatView, session);
            PREVIEW_HOST_VIEW_MANAGERS.put(childMgr, new WeakReference<>(session));
            MENU_SESSIONS.put(menuView, new WeakReference<>(session));

            showFn.invoke(
                childMgr,
                PREVIEW_CHAT_CONTAINER_ID,
                chatView,
                args,
                0,
                "AQUA_PREVIEW_CHAT",
                0,
                false
            );
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to host native ChatView; falling back", t);
            if (chatView != null) {
                PreviewSession failed = PREVIEW_CHATS.remove(chatView);
                if (failed != null && failed.childManager != null) {
                    PREVIEW_HOST_VIEW_MANAGERS.remove(failed.childManager);
                }
            }
            MENU_SESSIONS.remove(menuView);
            return false;
        }
    }

    private static void destroyChildChatViews(Object menuView) {
        if (menuView == null) return;
        WeakReference<PreviewSession> ref = MENU_SESSIONS.remove(menuView);
        PreviewSession session = ref != null ? ref.get() : null;
        if (session != null) {
            session.destroyed = true;
            PREVIEW_CHATS.remove(session.chatView);
            if (session.childManager != null) {
                PREVIEW_HOST_VIEW_MANAGERS.remove(session.childManager);
            }
            clearConvActiveFlag(session.chatView);
        }
        String mgrField = childManagerFieldName();
        String destroyFn = viewManagerDestroyChildrenMethodName();
        if (mgrField.isEmpty() || destroyFn.isEmpty()) return;
        try {
            Object childMgr = readField(menuView, mgrField);
            if (childMgr != null) {
                Method m = findMethodByNameAndArity(childMgr.getClass(), destroyFn, 2);
                if (m != null) {
                    m.invoke(childMgr, 0, false);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Error destroying preview child ChatView", t);
        }
    }

    private static void clearConvActiveFlag(Object chatView) {
        if (chatView == null) return;
        String presenterField = chatViewPresenterFieldName();
        String holderField = presenterConvHolderFieldName();
        String activeField = convHolderActiveFieldName();
        if (presenterField.isEmpty() || holderField.isEmpty() || activeField.isEmpty()) return;
        try {
            Object presenter = readField(chatView, presenterField);
            if (presenter == null) return;
            Object convHolder = readField(presenter, holderField);
            if (convHolder == null) return;
            writeBooleanField(convHolder, activeField, false);
        } catch (Throwable ignored) { }
    }

    private static void hideChatChrome(Object chatView, View root) {
        if (chatView == null) return;
        try {
            hideViewGone(asView(readField(chatView, chatActionBarFieldName())));
            hideViewGone(asView(readField(chatView, chatInputBarFieldName())));
            hideViewGone(asView(readField(chatView, chatComposePanelFieldName())));

            View editText = asView(readField(chatView, chatEditTextFieldName()));
            if (editText != null) {
                editText.setVisibility(View.GONE);
                editText.setEnabled(false);
                editText.setFocusable(false);
                editText.setFocusableInTouchMode(false);
                editText.clearFocus();
            }

            Object holder = readField(chatView, chatHolderFieldName());
            if (holder != null) {
                hideViewGone(asView(readField(holder, holderRightDrawerFieldName())));

                View drawer = asView(readField(holder, holderDrawerFieldName()));
                if (drawer != null) {
                    Method lock = findMethodByNameAndArity(drawer.getClass(), "setDrawerLockMode", 1);
                    if (lock != null && lock.getParameterTypes()[0] == int.class) {
                        try {
                            lock.invoke(drawer, 1);
                        } catch (Throwable ignored) { }
                    }
                }

                View frame = asView(readField(holder, holderFrameFieldName()));
                if (frame != null) {
                    hideViewGone(asView(readField(frame, frameActionBarFieldName())));
                    hideViewGone(asView(readField(frame, frameInputBarFieldName())));
                    frame.setPadding(frame.getPaddingLeft(), 0, frame.getPaddingRight(), 0);
                }

                View listView = asView(readField(holder, holderListFieldName()));
                if (listView != null) {
                    invokeBooleanMethod(listView, setEnableSwipeMethodName(), false);
                    invokeBooleanMethod(listView, setMultiSelectMethodName(), false);
                    listView.setVerticalScrollBarEnabled(true);
                    listView.setScrollbarFadingEnabled(true);
                    if (listView.getPaddingTop() != 0 || listView.getPaddingBottom() != 0) {
                        listView.setPadding(
                            listView.getPaddingLeft(), 0, listView.getPaddingRight(), 0
                        );
                    }
                    if (listView instanceof ViewGroup) {
                        ((ViewGroup) listView).setClipToPadding(true);
                    }
                    if (!Boolean.TRUE.equals(listView.getTag(PREVIEW_CHAT_CONTAINER_ID))) {
                        listView.setTag(PREVIEW_CHAT_CONTAINER_ID, Boolean.TRUE);
                        listView.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                            if (v.getPaddingTop() != 0 || v.getPaddingBottom() != 0) {
                                v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), 0);
                            }
                            if (isPreviewChat(chatView)) {
                                hideViewGone(asView(readField(chatView, chatActionBarFieldName())));
                                hideViewGone(asView(readField(chatView, chatInputBarFieldName())));
                                hideViewGone(asView(readField(chatView, chatComposePanelFieldName())));
                            }
                        });
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "hideChatChrome partial failure", t);
        }
    }

    private static void hideViewGone(View v) {
        if (v == null) return;
        if (v.getVisibility() != View.GONE) {
            v.setVisibility(View.GONE);
        }
        v.setAlpha(0f);
    }

    // ---- Preview Card Construction ----

    private static LinearLayout buildPreviewCardShell(
        Context context,
        View highlightView,
        Object item,
        String ownerId,
        RowInfo rowInfo,
        boolean dark,
        boolean vi,
        FrameLayout chatArea
    ) {
        int cardBg = dark ? 0xFF1C1E22 : 0xFFF7F9FC;
        int headerBg = dark ? 0xFF23262C : 0xFFFFFFFF;
        int chatBg = dark ? 0xFF141619 : 0xFFE9EFF6;
        int dividerColor = dark ? 0x22FFFFFF : 0x18000000;
        int borderColor = dark ? 0x30FFFFFF : 0x22000000;
        int titleColor = dark ? 0xFFF2F4F8 : 0xFF14171A;
        int badgeColor = dark ? 0xFF5BA4FF : 0xFF0068FF;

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
        header.setPadding(dp(context, 14), dp(context, 9), dp(context, 14), dp(context, 9));

        TextView titleTv = new TextView(context);
        titleTv.setText(!TextUtils.isEmpty(rowInfo.title) ? rowInfo.title : (vi ? "Đoạn chat" : "Conversation"));
        titleTv.setTextColor(titleColor);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);

        View avatarView = buildAvatarView(
            context, highlightView, item, ownerId, rowInfo, dark, titleTv, vi
        );
        LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(
            dp(context, 36), dp(context, 36)
        );
        avatarLp.setMarginEnd(dp(context, 10));
        header.addView(avatarView, avatarLp);

        LinearLayout titleCol = new LinearLayout(context);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams titleColLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        titleCol.addView(titleTv, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView subtitleTv = new TextView(context);
        subtitleTv.setText(vi ? "Xem trước • Không gửi Đã xem" : "Preview • Read-only");
        subtitleTv.setTextColor(badgeColor);
        subtitleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        subtitleTv.setSingleLine(true);
        subtitleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(subtitleTv, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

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

        chatArea.setBackgroundColor(chatBg);
        card.addView(chatArea, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ));
        return card;
    }

    private static void populateFallbackChatArea(
        Context context,
        FrameLayout chatArea,
        String ownerId,
        RowInfo rowInfo,
        List<PreviewMessage> messages,
        boolean dark,
        boolean vi,
        int cardWidth
    ) {
        PreviewScrollView scrollView = new PreviewScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(true);
        scrollView.setScrollbarFadingEnabled(true);
        scrollView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        scrollView.setNestedScrollingEnabled(true);
        scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

        LinearLayout msgContainer = new LinearLayout(context);
        msgContainer.setOrientation(LinearLayout.VERTICAL);
        msgContainer.setGravity(Gravity.BOTTOM);
        msgContainer.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));

        int maxBubbleW = Math.round(cardWidth * 0.78f);

        TextView jumpBottomBtn = new TextView(context);
        jumpBottomBtn.setText("↓");
        jumpBottomBtn.setGravity(Gravity.CENTER);
        jumpBottomBtn.setTextColor(dark ? 0xFFF2F4F8 : 0xFF14171A);
        jumpBottomBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        jumpBottomBtn.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable jumpBg = new GradientDrawable();
        jumpBg.setShape(GradientDrawable.OVAL);
        jumpBg.setColor(dark ? 0xDD2B303A : 0xEEFFFFFF);
        jumpBg.setStroke(Math.max(1, dp(context, 1) / 2), dark ? 0x33FFFFFF : 0x22000000);
        jumpBottomBtn.setBackground(jumpBg);
        jumpBottomBtn.setElevation(dp(context, 6));
        jumpBottomBtn.setVisibility(View.GONE);
        jumpBottomBtn.setAlpha(0f);

        ScrollSession session = new ScrollSession(
            ownerId, rowInfo, messages, dark, vi, maxBubbleW, INITIAL_MESSAGES
        );

        populateBubbles(
            context, msgContainer, rowInfo, messages, dark, vi, maxBubbleW,
            !TextUtils.isEmpty(ownerId) && messages.size() >= INITIAL_MESSAGES,
            false
        );

        scrollView.addView(msgContainer, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        chatArea.addView(scrollView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        int btnSize = dp(context, 32);
        FrameLayout.LayoutParams btnLp = new FrameLayout.LayoutParams(
            btnSize, btnSize, Gravity.BOTTOM | Gravity.END
        );
        btnLp.setMargins(dp(context, 10), dp(context, 10), dp(context, 10), dp(context, 10));
        chatArea.addView(jumpBottomBtn, btnLp);

        jumpBottomBtn.setOnClickListener(v -> {
            int maxScroll = Math.max(0, msgContainer.getHeight() - scrollView.getHeight());
            scrollView.smoothScrollTo(0, maxScroll);
        });

        scrollView.setScrollListener((sv, scrollY) -> {
            updateJumpToBottomButton(context, sv, msgContainer, jumpBottomBtn);
            if (scrollY <= dp(context, 48)
                && !TextUtils.isEmpty(session.ownerId)
                && session.hasMore
                && !session.loading
                && session.currentLimit < MAX_MESSAGES
                && session.currentMessages.size() >= session.currentLimit) {
                int nextLimit = Math.min(MAX_MESSAGES, session.currentLimit + PAGE_STEP);
                loadHistoryBatchAsync(context, sv, msgContainer, jumpBottomBtn, session, nextLimit, false);
            }
        });

        scrollToBottomBeforeDraw(scrollView, msgContainer, jumpBottomBtn, context);

        // Always query Zalo's local SQLite cache off the main thread whenever RAM cache has fewer
        // than INITIAL_MESSAGES (unopened threads typically only have 1-2 snippet messages in RAM).
        if (!TextUtils.isEmpty(ownerId) && messages.size() < INITIAL_MESSAGES) {
            loadHistoryBatchAsync(
                context, scrollView, msgContainer, jumpBottomBtn, session, INITIAL_MESSAGES, true
            );
        }
    }

    private static void loadHistoryBatchAsync(
        Context context,
        PreviewScrollView scrollView,
        LinearLayout msgContainer,
        TextView jumpBottomBtn,
        ScrollSession session,
        int requestedLimit,
        boolean isInitialLoad
    ) {
        if (session.loading) return;
        session.loading = true;
        WeakReference<PreviewScrollView> scrollRef = new WeakReference<>(scrollView);
        WeakReference<LinearLayout> containerRef = new WeakReference<>(msgContainer);
        WeakReference<TextView> jumpRef = new WeakReference<>(jumpBottomBtn);

        new Thread(() -> {
            boolean[] dbHasMore = new boolean[1];
            List<PreviewMessage> loaded = loadLocalDbMessages(
                session.ownerId, session.vi, requestedLimit, dbHasMore
            );
            List<PreviewMessage> merged = loaded.isEmpty()
                ? session.currentMessages
                : mergeMessages(loaded, session.ramMessages, requestedLimit);

            PreviewScrollView sv = scrollRef.get();
            LinearLayout mc = containerRef.get();
            TextView jb = jumpRef.get();
            if (sv == null || mc == null) return;

            sv.post(() -> {
                session.loading = false;
                if (!sv.isAttachedToWindow()) return;

                if (loaded.isEmpty() || merged.size() <= session.currentMessages.size()) {
                    if (!isInitialLoad || !loaded.isEmpty()) {
                        session.hasMore = false;
                    }
                    // Refresh header hint if we just discovered there are no older messages.
                    if (!session.hasMore && session.currentMessages.size() > 12) {
                        int oldScrollY = sv.getScrollY();
                        int oldContentH = mc.getHeight();
                        mc.removeAllViews();
                        populateBubbles(
                            context, mc, session.rowInfo, session.currentMessages,
                            session.dark, session.vi, session.maxBubbleW, false, true
                        );
                        preserveScrollAfterPrepend(sv, mc, jb, context, oldScrollY, oldContentH);
                    }
                    return;
                }

                int oldScrollY = sv.getScrollY();
                int oldContentH = mc.getHeight();
                session.currentLimit = requestedLimit;
                session.currentMessages = merged;
                session.hasMore = dbHasMore[0] && requestedLimit < MAX_MESSAGES;

                mc.removeAllViews();
                populateBubbles(
                    context, mc, session.rowInfo, merged,
                    session.dark, session.vi, session.maxBubbleW,
                    session.hasMore && merged.size() >= requestedLimit,
                    !session.hasMore && merged.size() > 12
                );

                if (isInitialLoad && !sv.hasUserInteracted()) {
                    scrollToBottomBeforeDraw(sv, mc, jb, context);
                } else {
                    preserveScrollAfterPrepend(sv, mc, jb, context, oldScrollY, oldContentH);
                }
            });
        }, "aqua-zalo-preview").start();
    }

    private static void scrollToBottomBeforeDraw(
        PreviewScrollView sv,
        LinearLayout mc,
        TextView jumpBottomBtn,
        Context context
    ) {
        final ViewTreeObserver vto = sv.getViewTreeObserver();
        vto.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private boolean done;

            @Override
            public boolean onPreDraw() {
                if (done) return true;
                done = true;
                ViewTreeObserver cur = sv.getViewTreeObserver();
                if (cur.isAlive()) cur.removeOnPreDrawListener(this);
                int maxScroll = Math.max(0, mc.getHeight() - sv.getHeight());
                sv.scrollTo(0, maxScroll);
                if (maxScroll > 0) {
                    sv.post(() -> {
                        if (sv.isAttachedToWindow()) sv.flashScrollBars();
                    });
                }
                updateJumpToBottomButton(context, sv, mc, jumpBottomBtn);
                return true;
            }
        });
    }

    private static void preserveScrollAfterPrepend(
        PreviewScrollView sv,
        LinearLayout mc,
        TextView jumpBottomBtn,
        Context context,
        int oldScrollY,
        int oldContentH
    ) {
        final ViewTreeObserver vto = sv.getViewTreeObserver();
        vto.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private boolean done;

            @Override
            public boolean onPreDraw() {
                if (done) return true;
                done = true;
                ViewTreeObserver cur = sv.getViewTreeObserver();
                if (cur.isAlive()) cur.removeOnPreDrawListener(this);
                int newContentH = mc.getHeight();
                int delta = newContentH - oldContentH;
                if (delta > 0) {
                    sv.scrollTo(0, oldScrollY + delta);
                }
                updateJumpToBottomButton(context, sv, mc, jumpBottomBtn);
                return true;
            }
        });
    }

    private static void updateJumpToBottomButton(
        Context context,
        ScrollView sv,
        LinearLayout mc,
        TextView jumpBtn
    ) {
        if (jumpBtn == null) return;
        int maxScroll = Math.max(0, mc.getHeight() - sv.getHeight());
        boolean show = maxScroll > dp(context, 24) && (maxScroll - sv.getScrollY()) > dp(context, 72);
        if (show) {
            if (jumpBtn.getVisibility() != View.VISIBLE) {
                jumpBtn.setVisibility(View.VISIBLE);
                jumpBtn.animate().cancel();
                jumpBtn.animate().alpha(1f).setDuration(150L).start();
            }
        } else if (jumpBtn.getVisibility() == View.VISIBLE) {
            jumpBtn.animate().cancel();
            jumpBtn.animate().alpha(0f).setDuration(130L).withEndAction(() -> {
                if (jumpBtn.getAlpha() <= 0.05f) {
                    jumpBtn.setVisibility(View.GONE);
                }
            }).start();
        }
    }

    private static List<PreviewMessage> mergeMessages(
        List<PreviewMessage> primary,
        List<PreviewMessage> secondary,
        int limit
    ) {
        List<PreviewMessage> out = new ArrayList<>(primary.size() + secondary.size());
        out.addAll(primary);
        for (PreviewMessage m : secondary) {
            boolean dup = false;
            for (PreviewMessage p : primary) {
                if (p.timestamp > 0 && p.timestamp == m.timestamp && TextUtils.equals(p.text, m.text)) {
                    dup = true;
                    break;
                }
            }
            if (!dup) out.add(m);
        }
        Collections.sort(out, (a, b) -> Long.compare(a.timestamp, b.timestamp));
        if (out.size() > limit) {
            return new ArrayList<>(out.subList(out.size() - limit, out.size()));
        }
        return out;
    }

    private static void populateBubbles(
        Context context,
        LinearLayout msgContainer,
        RowInfo rowInfo,
        List<PreviewMessage> messages,
        boolean dark,
        boolean vi,
        int maxBubbleW,
        boolean showScrollUpHint,
        boolean showStartMarker
    ) {
        if (showScrollUpHint || showStartMarker) {
            TextView hintTv = new TextView(context);
            hintTv.setText(showScrollUpHint
                ? (vi ? "↑ Kéo lên để xem tin nhắn cũ hơn" : "↑ Scroll up for older messages")
                : (vi ? "Đầu lịch sử tin nhắn cục bộ" : "Beginning of local history"));
            hintTv.setTextColor(dark ? 0x88AAB4C2 : 0x885A6778);
            hintTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            hintTv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            hintLp.bottomMargin = dp(context, 8);
            msgContainer.addView(hintTv, hintLp);
        }
        if (!messages.isEmpty()) {
            for (int i = 0; i < messages.size(); i++) {
                PreviewMessage msg = messages.get(i);
                View bubbleRow = buildMessageBubble(context, msg, dark, vi, maxBubbleW);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                rowLp.topMargin = i == 0 ? 0 : dp(context, 5);
                msgContainer.addView(bubbleRow, rowLp);
            }
        } else {
            String fallbackText = !TextUtils.isEmpty(rowInfo.snippet)
                ? rowInfo.snippet
                : (vi ? "Chưa có tin nhắn" : "No messages yet");
            PreviewMessage fallback = PreviewMessage.text(fallbackText, false, rowInfo.timeText, 0L);
            msgContainer.addView(buildMessageBubble(context, fallback, dark, vi, maxBubbleW),
                new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ));
        }
    }

    private static View buildAvatarView(
        Context context,
        View highlightView,
        Object item,
        String ownerId,
        RowInfo rowInfo,
        boolean dark,
        TextView titleTv,
        boolean vi
    ) {
        int avatarSizePx = dp(context, 48);
        FrameLayout container = new FrameLayout(context);
        container.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        container.setClipToOutline(true);

        TextView initial = new TextView(context);
        String letter = "?";
        if (!TextUtils.isEmpty(rowInfo.title)) {
            letter = rowInfo.title.trim().substring(0, 1).toUpperCase(Locale.getDefault());
        }
        initial.setText(letter);
        initial.setGravity(Gravity.CENTER);
        initial.setTextColor(Color.WHITE);
        initial.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        initial.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(dark ? 0xFF2B6CB0 : 0xFF0068FF);
        initial.setBackground(circle);
        container.addView(initial, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        ImageView iv = new ImageView(context);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setAlpha(0f);
        container.addView(iv, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        String cacheKey = !TextUtils.isEmpty(ownerId) ? ("avt:" + ownerId) : null;
        int[] bestSlotCount = new int[1];
        boolean[] hasModuleBitmap = new boolean[1];

        Bitmap immediate = rowInfo.avatarBitmap;
        if (immediate != null && !immediate.isRecycled()) {
            iv.setImageBitmap(immediate);
            iv.setAlpha(1f);
            bestSlotCount[0] = 1;
            hasModuleBitmap[0] = true;
            if (cacheKey != null) MEDIA_BITMAP_CACHE.put(cacheKey, immediate);
        } else if (cacheKey != null) {
            Bitmap cached = MEDIA_BITMAP_CACHE.get(cacheKey);
            if (cached != null && !cached.isRecycled()) {
                iv.setImageBitmap(cached);
                iv.setAlpha(1f);
            }
        }

        // ConversationContextMenuView.I5() binds highlightView (Q6 -> Lvd20.c -> async Ldu5)
        // AFTER e7() -> onShowPreview(). Poll briefly so the real avatar (or group collage)
        // fades in as soon as Zalo binds the cloned row and decodes member avatars.
        if (highlightView != null) {
            long[] delays = { 40L, 140L, 320L, 700L, 1400L };
            WeakReference<ImageView> ivRef = new WeakReference<>(iv);
            WeakReference<TextView> initRef = new WeakReference<>(initial);
            WeakReference<TextView> titleRef = new WeakReference<>(titleTv);
            WeakReference<View> hlRef = new WeakReference<>(highlightView);
            for (long delay : delays) {
                iv.postDelayed(() -> {
                    ImageView target = ivRef.get();
                    View hl = hlRef.get();
                    if (target == null || hl == null || !target.isAttachedToWindow()) return;

                    if (TextUtils.isEmpty(rowInfo.title)) {
                        RowInfo refreshed = new RowInfo();
                        extractFromModuleView(target.getContext(), hl, refreshed, null, null);
                        if (!TextUtils.isEmpty(refreshed.title)) {
                            rowInfo.title = refreshed.title;
                            TextView ttv = titleRef.get();
                            if (ttv != null) ttv.setText(refreshed.title);
                            TextView itv = initRef.get();
                            if (itv != null) {
                                itv.setText(refreshed.title.trim().substring(0, 1).toUpperCase(Locale.getDefault()));
                            }
                        }
                    }

                    int[] loadedCount = new int[1];
                    int[] expectedCount = new int[] { 1 };
                    RowInfo pollInfo = new RowInfo();
                    extractFromModuleView(target.getContext(), hl, pollInfo, loadedCount, expectedCount);
                    Bitmap bmp = pollInfo.avatarBitmap;
                    if (bmp != null && !bmp.isRecycled()) {
                        int count = Math.max(1, loadedCount[0]);
                        if (!hasModuleBitmap[0] || count > bestSlotCount[0]) {
                            boolean firstShow = target.getDrawable() == null || target.getAlpha() < 0.05f;
                            bestSlotCount[0] = count;
                            hasModuleBitmap[0] = true;
                            target.setImageBitmap(bmp);
                            if (firstShow) {
                                target.animate().alpha(1f).setDuration(140L).start();
                            } else {
                                target.setAlpha(1f);
                            }
                            if (cacheKey != null) MEDIA_BITMAP_CACHE.put(cacheKey, bmp);
                        }
                    }
                }, delay);
            }
        }

        // Parallel fallback: if highlightView hasn't produced a bitmap yet, fetch avatar URL from item.
        if (!hasModuleBitmap[0] && item != null) {
            List<String> urls = extractAvatarUrlsFromItem(item);
            if (!urls.isEmpty()) {
                WeakReference<ImageView> ivRef = new WeakReference<>(iv);
                MEDIA_EXECUTOR.execute(() -> {
                    for (String url : urls) {
                        Bitmap downloaded = downloadBitmap(url, avatarSizePx, avatarSizePx);
                        if (downloaded == null || downloaded.isRecycled()) continue;
                        if (cacheKey != null) MEDIA_BITMAP_CACHE.put(cacheKey, downloaded);
                        ImageView target = ivRef.get();
                        if (target == null) return;
                        target.post(() -> {
                            if (!target.isAttachedToWindow() || hasModuleBitmap[0]) return;
                            boolean firstShow = target.getDrawable() == null || target.getAlpha() < 0.05f;
                            target.setImageBitmap(downloaded);
                            if (firstShow) {
                                target.animate().alpha(1f).setDuration(140L).start();
                            } else {
                                target.setAlpha(1f);
                            }
                        });
                        return;
                    }
                });
            }
        }

        return container;
    }

    private static View buildMessageBubble(
        Context context,
        PreviewMessage msg,
        boolean dark,
        boolean vi,
        int maxBubbleWidth
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(msg.outgoing ? Gravity.END : Gravity.START);

        boolean stickerOnly = msg.mediaKind == MediaKind.STICKER_GIF && msg.hasVisualMedia();

        LinearLayout bubble = new LinearLayout(context);
        bubble.setOrientation(LinearLayout.VERTICAL);
        if (stickerOnly) {
            bubble.setPadding(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 4));
        } else {
            bubble.setPadding(dp(context, 10), dp(context, 7), dp(context, 10), dp(context, 6));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(context, 15));
            if (msg.outgoing) {
                bg.setColor(dark ? 0xFF1B4D7A : 0xFFD5F1FF);
                bg.setStroke(Math.max(1, dp(context, 1) / 2), dark ? 0x33FFFFFF : 0x1A0068FF);
            } else {
                bg.setColor(dark ? 0xFF25282E : 0xFFFFFFFF);
                bg.setStroke(Math.max(1, dp(context, 1) / 2), dark ? 0x22FFFFFF : 0x14000000);
            }
            bubble.setBackground(bg);
        }

        int contentMaxW = Math.max(dp(context, 140), maxBubbleWidth - dp(context, 22));
        int primaryTextColor = dark ? 0xFFF1F4F8 : 0xFF16191D;
        int secondaryTextColor = dark ? 0xFFB0BAC8 : 0xFF5A6778;

        // Render visual/rich attachment content when present.
        if (msg.mediaKind == MediaKind.PHOTO || msg.mediaKind == MediaKind.VIDEO) {
            View mediaFrame = buildPhotoOrVideoView(context, msg, dark, vi, contentMaxW);
            bubble.addView(mediaFrame);
        } else if (msg.mediaKind == MediaKind.STICKER_GIF) {
            if (msg.hasVisualMedia()) {
                View stickerFrame = buildStickerOrGifView(context, msg, dark);
                bubble.addView(stickerFrame);
            }
        } else if (msg.mediaKind == MediaKind.FILE) {
            View fileCard = buildFileCardView(context, msg, dark, vi, contentMaxW, primaryTextColor, secondaryTextColor);
            bubble.addView(fileCard);
        } else if (msg.mediaKind == MediaKind.VOICE) {
            View voiceRow = buildVoiceRowView(context, msg, dark, vi, primaryTextColor);
            bubble.addView(voiceRow);
        } else if (msg.mediaKind == MediaKind.LINK) {
            View linkCard = buildLinkCardView(context, msg, dark, contentMaxW, primaryTextColor, secondaryTextColor);
            bubble.addView(linkCard);
        }

        // Show message text or caption below media (skip redundant placeholder text when rich card already shows it).
        boolean showText = !TextUtils.isEmpty(msg.text)
            && msg.mediaKind != MediaKind.FILE
            && msg.mediaKind != MediaKind.VOICE
            && msg.mediaKind != MediaKind.LINK
            && !(msg.mediaKind == MediaKind.STICKER_GIF && msg.hasVisualMedia());
        if (showText) {
            TextView bodyTv = new TextView(context);
            bodyTv.setText(msg.text);
            bodyTv.setTextColor(primaryTextColor);
            bodyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            bodyTv.setMaxWidth(contentMaxW);
            bodyTv.setLineSpacing(dp(context, 1), 1f);
            // Must use WRAP_CONTENT explicitly: vertical LinearLayout defaults to MATCH_PARENT,
            // which causes AOSP LinearLayout.measureVertical() to exclude bodyTv from
            // alternativeMaxWidth when mixed with WRAP_CONTENT timeTv, collapsing the entire
            // bubble to timeTv's width (~28dp, only 2-3 characters per line).
            LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            if (msg.mediaKind == MediaKind.PHOTO || msg.mediaKind == MediaKind.VIDEO) {
                bodyLp.topMargin = dp(context, 6);
            }
            bubble.addView(bodyTv, bodyLp);
        }

        if (!TextUtils.isEmpty(msg.timeLabel)) {
            TextView timeTv = new TextView(context);
            timeTv.setText(msg.timeLabel);
            timeTv.setTextColor(dark ? 0x99CBD4E0 : 0x88526070);
            timeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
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

    private static View buildPhotoOrVideoView(
        Context context,
        PreviewMessage msg,
        boolean dark,
        boolean vi,
        int contentMaxW
    ) {
        int mediaW = Math.min(contentMaxW, dp(context, 224));
        int mediaH;
        if (msg.mediaWidth > 0 && msg.mediaHeight > 0) {
            float ratio = (float) msg.mediaHeight / (float) msg.mediaWidth;
            mediaH = Math.round(mediaW * ratio);
            mediaH = Math.max(dp(context, 96), Math.min(dp(context, 196), mediaH));
        } else {
            mediaH = dp(context, 146);
        }

        FrameLayout frame = new FrameLayout(context);
        float radius = dp(context, 12);
        GradientDrawable placeholderBg = new GradientDrawable();
        placeholderBg.setColor(dark ? 0xFF2D3139 : 0xFFD9E2EC);
        placeholderBg.setCornerRadius(radius);
        frame.setBackground(placeholderBg);
        frame.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        frame.setClipToOutline(true);

        // Subtle placeholder label visible until the thumbnail bitmap finishes loading.
        TextView placeholderLabel = new TextView(context);
        placeholderLabel.setText(
            msg.mediaKind == MediaKind.VIDEO
                ? "Video"
                : (vi ? "Hình ảnh" : "Photo")
        );
        placeholderLabel.setTextColor(dark ? 0xAAAEB7C4 : 0xAA5A6878);
        placeholderLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        placeholderLabel.setTypeface(Typeface.DEFAULT_BOLD);
        placeholderLabel.setGravity(Gravity.CENTER);
        frame.addView(placeholderLabel, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        ImageView imageView = new ImageView(context);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(imageView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        if (msg.mediaKind == MediaKind.VIDEO) {
            View playBadge = buildPlayBadgeView(context, dp(context, 38));
            FrameLayout.LayoutParams playLp = new FrameLayout.LayoutParams(
                dp(context, 38), dp(context, 38), Gravity.CENTER
            );
            frame.addView(playBadge, playLp);

            if (!TextUtils.isEmpty(msg.durationLabel)) {
                TextView durTv = new TextView(context);
                durTv.setText(msg.durationLabel);
                durTv.setTextColor(Color.WHITE);
                durTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                durTv.setTypeface(Typeface.DEFAULT_BOLD);
                durTv.setPadding(dp(context, 6), dp(context, 2), dp(context, 6), dp(context, 2));
                GradientDrawable pill = new GradientDrawable();
                pill.setColor(0x99000000);
                pill.setCornerRadius(dp(context, 8));
                durTv.setBackground(pill);
                FrameLayout.LayoutParams durLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.END
                );
                durLp.setMargins(dp(context, 6), dp(context, 6), dp(context, 6), dp(context, 6));
                frame.addView(durTv, durLp);
            }
        }

        loadMediaBitmapAsync(imageView, placeholderLabel, msg, mediaW, mediaH);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(mediaW, mediaH);
        frame.setLayoutParams(lp);
        return frame;
    }

    private static View buildStickerOrGifView(
        Context context,
        PreviewMessage msg,
        boolean dark
    ) {
        int size = dp(context, 112);
        FrameLayout frame = new FrameLayout(context);
        float radius = dp(context, 12);
        frame.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        frame.setClipToOutline(true);

        TextView placeholder = new TextView(context);
        placeholder.setText(msg.isGif ? "GIF" : "Sticker");
        placeholder.setTextColor(dark ? 0xAAAEB7C4 : 0xAA5A6878);
        placeholder.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        placeholder.setTypeface(Typeface.DEFAULT_BOLD);
        placeholder.setGravity(Gravity.CENTER);
        GradientDrawable phBg = new GradientDrawable();
        phBg.setColor(dark ? 0x552D3139 : 0x55D9E2EC);
        phBg.setCornerRadius(radius);
        placeholder.setBackground(phBg);
        frame.addView(placeholder, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        ImageView imageView = new ImageView(context);
        imageView.setScaleType(msg.isGif ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
        frame.addView(imageView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        if (msg.isGif) {
            TextView gifBadge = new TextView(context);
            gifBadge.setText("GIF");
            gifBadge.setTextColor(Color.WHITE);
            gifBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            gifBadge.setTypeface(Typeface.DEFAULT_BOLD);
            gifBadge.setPadding(dp(context, 5), dp(context, 1), dp(context, 5), dp(context, 1));
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(0x99000000);
            pill.setCornerRadius(dp(context, 6));
            gifBadge.setBackground(pill);
            FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END
            );
            bLp.setMargins(dp(context, 5), dp(context, 5), dp(context, 5), dp(context, 5));
            frame.addView(gifBadge, bLp);
        }

        loadMediaBitmapAsync(imageView, placeholder, msg, size, size);
        frame.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        return frame;
    }

    private static View buildFileCardView(
        Context context,
        PreviewMessage msg,
        boolean dark,
        boolean vi,
        int contentMaxW,
        int primaryTextColor,
        int secondaryTextColor
    ) {
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        container.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        String ext = !TextUtils.isEmpty(msg.fileExt) ? msg.fileExt.toUpperCase(Locale.ROOT) : "FILE";
        if (ext.length() > 4) ext = ext.substring(0, 4);

        TextView badge = new TextView(context);
        badge.setText(ext);
        badge.setGravity(Gravity.CENTER);
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, ext.length() >= 4 ? 9.5f : 11f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(context, 10));
        badgeBg.setColor(colorForFileExt(ext));
        badge.setBackground(badgeBg);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(dp(context, 38), dp(context, 38));
        badgeLp.setMarginEnd(dp(context, 10));
        container.addView(badge, badgeLp);

        LinearLayout infoCol = new LinearLayout(context);
        infoCol.setOrientation(LinearLayout.VERTICAL);
        infoCol.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        int textMaxW = Math.max(dp(context, 100), contentMaxW - dp(context, 52));

        TextView nameTv = new TextView(context);
        nameTv.setText(!TextUtils.isEmpty(msg.text) ? msg.text : (vi ? "Tệp đính kèm" : "Attachment"));
        nameTv.setTextColor(primaryTextColor);
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        nameTv.setTypeface(Typeface.DEFAULT_BOLD);
        nameTv.setMaxLines(2);
        nameTv.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        nameTv.setMaxWidth(textMaxW);
        infoCol.addView(nameTv, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        if (!TextUtils.isEmpty(msg.subLabel)) {
            TextView subTv = new TextView(context);
            subTv.setText(msg.subLabel);
            subTv.setTextColor(secondaryTextColor);
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            subTv.setSingleLine(true);
            subTv.setMaxWidth(textMaxW);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = dp(context, 2);
            infoCol.addView(subTv, subLp);
        }

        container.addView(infoCol);
        return container;
    }

    private static View buildVoiceRowView(
        Context context,
        PreviewMessage msg,
        boolean dark,
        boolean vi,
        int primaryTextColor
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        View playBtn = buildPlayBadgeView(context, dp(context, 26));
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(context, 26), dp(context, 26));
        pLp.setMarginEnd(dp(context, 8));
        row.addView(playBtn, pLp);

        View waveView = new View(context);
        waveView.setBackground(new WaveformDrawable(dark ? 0xFF8EC5FF : 0xFF0068FF));
        LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(dp(context, 86), dp(context, 22));
        wLp.setMarginEnd(dp(context, 8));
        row.addView(waveView, wLp);

        TextView durTv = new TextView(context);
        durTv.setText(!TextUtils.isEmpty(msg.durationLabel)
            ? msg.durationLabel
            : (vi ? "Thoại" : "Voice"));
        durTv.setTextColor(primaryTextColor);
        durTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        durTv.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(durTv, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return row;
    }

    private static View buildLinkCardView(
        Context context,
        PreviewMessage msg,
        boolean dark,
        int contentMaxW,
        int primaryTextColor,
        int secondaryTextColor
    ) {
        LinearLayout col = new LinearLayout(context);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        if (msg.hasVisualMedia()) {
            int imgW = Math.min(contentMaxW, dp(context, 210));
            int imgH = dp(context, 108);
            FrameLayout imgFrame = new FrameLayout(context);
            float radius = dp(context, 10);
            GradientDrawable phBg = new GradientDrawable();
            phBg.setColor(dark ? 0xFF2D3139 : 0xFFD9E2EC);
            phBg.setCornerRadius(radius);
            imgFrame.setBackground(phBg);
            imgFrame.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });
            imgFrame.setClipToOutline(true);

            ImageView iv = new ImageView(context);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imgFrame.addView(iv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));
            loadMediaBitmapAsync(iv, null, msg, imgW, imgH);

            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(imgW, imgH);
            imgLp.bottomMargin = dp(context, 6);
            col.addView(imgFrame, imgLp);
        }

        if (!TextUtils.isEmpty(msg.text)) {
            TextView titleTv = new TextView(context);
            titleTv.setText(msg.text);
            titleTv.setTextColor(primaryTextColor);
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            titleTv.setTypeface(Typeface.DEFAULT_BOLD);
            titleTv.setMaxLines(2);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            titleTv.setMaxWidth(contentMaxW);
            col.addView(titleTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        }

        if (!TextUtils.isEmpty(msg.subLabel)) {
            TextView urlTv = new TextView(context);
            urlTv.setText(msg.subLabel);
            urlTv.setTextColor(dark ? 0xFF7CB7FF : 0xFF0068FF);
            urlTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            urlTv.setMaxLines(2);
            urlTv.setEllipsize(TextUtils.TruncateAt.END);
            urlTv.setMaxWidth(contentMaxW);
            LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            uLp.topMargin = dp(context, 2);
            col.addView(urlTv, uLp);
        }
        return col;
    }

    private static View buildPlayBadgeView(Context context, int sizePx) {
        View v = new View(context);
        v.setBackground(new PlayIconDrawable());
        return v;
    }

    private static int colorForFileExt(String ext) {
        if ("PDF".equals(ext)) return 0xFFE53935;
        if ("DOC".equals(ext) || "DOCX".equals(ext)) return 0xFF1E88E5;
        if ("XLS".equals(ext) || "XLSX".equals(ext) || "CSV".equals(ext)) return 0xFF43A047;
        if ("PPT".equals(ext) || "PPTX".equals(ext)) return 0xFFF4511E;
        if ("ZIP".equals(ext) || "RAR".equals(ext) || "7Z".equals(ext)) return 0xFFFB8C00;
        if ("APK".equals(ext)) return 0xFF00897B;
        if ("MP3".equals(ext) || "M4A".equals(ext) || "WAV".equals(ext)) return 0xFF8E24AA;
        return 0xFF0068FF;
    }

    // ---- Async Media Bitmap Loading (Local Files, Zalo Disk Cache, Remote Thumbnails) ----

    private static void loadMediaBitmapAsync(
        ImageView targetView,
        View placeholderView,
        PreviewMessage msg,
        int reqW,
        int reqH
    ) {
        String cacheKey = msg.mediaCacheKey();
        if (TextUtils.isEmpty(cacheKey)) return;

        Bitmap cached = MEDIA_BITMAP_CACHE.get(cacheKey);
        if (cached != null && !cached.isRecycled()) {
            targetView.setImageBitmap(cached);
            if (placeholderView != null) placeholderView.setVisibility(View.GONE);
            return;
        }

        targetView.setTag(cacheKey);
        targetView.setAlpha(0f);
        Context appContext = targetView.getContext().getApplicationContext();
        WeakReference<ImageView> ivRef = new WeakReference<>(targetView);
        WeakReference<View> phRef = new WeakReference<>(placeholderView);

        MEDIA_EXECUTOR.execute(() -> {
            Bitmap bmp = resolveMediaBitmap(appContext, msg, reqW, reqH);
            if (bmp == null || bmp.isRecycled()) return;
            MEDIA_BITMAP_CACHE.put(cacheKey, bmp);

            ImageView iv = ivRef.get();
            if (iv == null) return;
            iv.post(() -> {
                if (!iv.isAttachedToWindow() || !cacheKey.equals(iv.getTag())) return;
                iv.setImageBitmap(bmp);
                iv.animate().alpha(1f).setDuration(140L).start();
                View ph = phRef.get();
                if (ph != null) ph.setVisibility(View.GONE);
            });
        });
    }

    private static Bitmap resolveMediaBitmap(Context context, PreviewMessage msg, int reqW, int reqH) {
        // 1. Check already-resolved local file paths & content:// URIs first.
        for (String path : msg.localCandidates) {
            Bitmap bmp = decodeLocalBitmap(context, path, reqW, reqH);
            if (bmp != null) return bmp;
        }

        // 2. Ask Zalo's Y0() / c2() off the main thread (queries /zalo/img_manager/temporary/ cache).
        if (msg.rawMsgObj != null) {
            String y0 = invokeNoArgString(msg.rawMsgObj, msgThumbPathMethodName());
            Bitmap bmp = decodeLocalBitmap(context, y0, reqW, reqH);
            if (bmp != null) return bmp;

            String c2 = invokeNoArgString(msg.rawMsgObj, msgAltThumbMethodName());
            if (!TextUtils.isEmpty(c2)) {
                if (c2.startsWith("http://") || c2.startsWith("https://")) {
                    Bitmap net = downloadBitmap(c2, reqW, reqH);
                    if (net != null) return net;
                } else {
                    Bitmap loc = decodeLocalBitmap(context, c2, reqW, reqH);
                    if (loc != null) return loc;
                }
            }
        }

        // 3. Fetch remote thumbnail/image URLs over HTTPS if not yet cached locally.
        for (String url : msg.urlCandidates) {
            Bitmap net = downloadBitmap(url, reqW, reqH);
            if (net != null) return net;
        }
        return null;
    }

    private static Bitmap decodeLocalBitmap(Context context, String path, int reqW, int reqH) {
        if (TextUtils.isEmpty(path)) return null;
        try {
            if (path.startsWith("content://") && context != null) {
                Uri uri = Uri.parse(path);
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inJustDecodeBounds = true;
                try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                    if (is == null) return null;
                    BitmapFactory.decodeStream(is, null, opts);
                }
                if (opts.outWidth <= 0 || opts.outHeight <= 0) return null;
                opts.inSampleSize = computeSampleSize(opts.outWidth, opts.outHeight, reqW, reqH);
                opts.inJustDecodeBounds = false;
                opts.inPreferredConfig = Bitmap.Config.RGB_565;
                try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                    if (is == null) return null;
                    return BitmapFactory.decodeStream(is, null, opts);
                }
            }

            String cleanPath = path.startsWith("file://") ? path.substring(7) : path;
            File f = new File(cleanPath);
            if (!f.exists() || !f.isFile() || f.length() <= 0) return null;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(cleanPath, opts);
            if (opts.outWidth <= 0 || opts.outHeight <= 0) return null;

            opts.inSampleSize = computeSampleSize(opts.outWidth, opts.outHeight, reqW, reqH);
            opts.inJustDecodeBounds = false;
            opts.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeFile(cleanPath, opts);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Bitmap downloadBitmap(String urlStr, int reqW, int reqH) {
        if (TextUtils.isEmpty(urlStr) || (!urlStr.startsWith("http://") && !urlStr.startsWith("https://"))) {
            return null;
        }
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(5000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "Zalo/26.12.01 (Android)");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 400) return null;

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (InputStream is = conn.getInputStream()) {
                byte[] buf = new byte[8192];
                int n;
                int total = 0;
                while ((n = is.read(buf)) != -1) {
                    total += n;
                    if (total > 4 * 1024 * 1024) return null; // Cap thumbnail decode at 4 MB
                    baos.write(buf, 0, n);
                }
            }
            byte[] data = baos.toByteArray();
            if (data.length == 0) return null;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, opts);
            if (opts.outWidth <= 0 || opts.outHeight <= 0) return null;

            opts.inSampleSize = computeSampleSize(opts.outWidth, opts.outHeight, reqW, reqH);
            opts.inJustDecodeBounds = false;
            return BitmapFactory.decodeByteArray(data, 0, data.length, opts);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static int computeSampleSize(int w, int h, int reqW, int reqH) {
        int targetW = Math.max(200, reqW * 2);
        int targetH = Math.max(200, reqH * 2);
        int inSample = 1;
        while ((w / (inSample * 2)) >= targetW && (h / (inSample * 2)) >= targetH) {
            inSample *= 2;
        }
        return inSample;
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
        final int minCardH = dp(context, 180);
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
                int start = Math.max(0, rawList.size() - INITIAL_MESSAGES);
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

    private static List<PreviewMessage> loadLocalDbMessages(
        String ownerId,
        boolean vi,
        int limit,
        boolean[] outHasMore
    ) {
        List<PreviewMessage> result = new ArrayList<>();
        if (TextUtils.isEmpty(ownerId)) return result;

        String recentMethod = repoLoadRecentMethodName();
        if (recentMethod.isEmpty() || msgTextFieldName().isEmpty()) return result;

        try {
            Object repo = getRepoSingleton();
            if (repo == null) return result;
            Method loadRecent = repo.getClass().getMethod(recentMethod, int.class, String.class);
            Object listObj = loadRecent.invoke(repo, limit, ownerId);
            if (!(listObj instanceof List<?>)) return result;
            List<?> rawList = (List<?>) listObj;
            if (outHasMore != null && outHasMore.length > 0) {
                outHasMore[0] = rawList.size() >= limit;
            }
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
                    Collections.reverse(snapshot);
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
            String sender = !senderField.isEmpty() ? asString(readField(msgObj, senderField)) : null;
            boolean outgoing = selfUid != null && !selfUid.isEmpty() && selfUid.equals(sender);

            long ts = !timeField.isEmpty() ? readLongField(msgObj, timeField) : 0L;
            String timeLabel = ts > 0L ? timeFmt.format(new Date(ts)) : "";

            PreviewMessage pm = buildPreviewMessage(msgObj, textField, outgoing, timeLabel, ts, vi);
            if (pm != null) out.add(pm);
        }
    }

    private static PreviewMessage buildPreviewMessage(
        Object msgObj,
        String textField,
        boolean outgoing,
        String timeLabel,
        long timestamp,
        boolean vi
    ) {
        int msgType = readIntField(msgObj, msgTypeFieldName());
        Object attach = readField(msgObj, msgAttachFieldName());

        String attachTitle = trimOrNull(asString(readField(attach, msgAttachTitleFieldName())));
        String attachThumb = trimOrNull(asString(readField(attach, msgAttachThumbFieldName())));
        String attachHref = trimOrNull(asString(readField(attach, msgAttachHrefFieldName())));
        String attachDesc = trimOrNull(asString(readField(attach, msgAttachDescFieldName())));
        String attachAction = trimOrNull(asString(readField(attach, msgAttachActionFieldName())));
        String attachParams = trimOrNull(asString(readField(attach, msgAttachParamsFieldName())));

        String msgLocalPath = trimOrNull(asString(readField(msgObj, msgLocalPathFieldName())));
        String msgThumb = trimOrNull(asString(readField(msgObj, msgThumbFieldName())));
        String msgHref = trimOrNull(asString(readField(msgObj, msgHrefFieldName())));

        String richThumb = trimOrNull(invokeNoArgString(msgObj, msgRichThumbMethodName()));
        String richHref = trimOrNull(invokeNoArgString(msgObj, msgRichHrefMethodName()));
        long mediaSize = invokeNoArgLong(msgObj, msgMediaSizeMethodName());

        JSONObject paramsJson = parseJsonObject(attachParams);
        if (paramsJson == null) {
            String rawMsg = trimOrNull(asString(readField(msgObj, textField)));
            if (looksLikeJson(rawMsg)) paramsJson = parseJsonObject(rawMsg);
        }

        // Recalled or undecrypted E2EE messages take precedence over attachment rendering.
        if (msgType == 33 || msgType == 36) {
            return PreviewMessage.text(
                vi ? "[Tin nhắn đã thu hồi]" : "[Message recalled]", outgoing, timeLabel, timestamp
            );
        }
        if (msgType == 51 || msgType == 52) {
            String raw = trimOrNull(asString(readField(msgObj, textField)));
            String txt = (!TextUtils.isEmpty(raw) && !isNumericSentinel(raw))
                ? raw
                : (vi ? "[Tin nhắn mã hóa đầu cuối]" : "[Encrypted message]");
            return PreviewMessage.text(txt, outgoing, timeLabel, timestamp);
        }

        // Parse JSON properties shared across photo, video, file, voice, and sticker payloads.
        String jsonThumbLocal = paramsJson != null ? trimOrNull(paramsJson.optString("thumbLocalPath")) : null;
        if (TextUtils.isEmpty(jsonThumbLocal) && paramsJson != null) {
            jsonThumbLocal = trimOrNull(paramsJson.optString("video_thumb_local_path"));
        }
        String jsonSrcUri = paramsJson != null ? trimOrNull(paramsJson.optString("srcUri")) : null;
        String jsonHd = paramsJson != null ? trimOrNull(paramsJson.optString("hd")) : null;
        String jsonSmall = paramsJson != null ? trimOrNull(paramsJson.optString("small")) : null;
        String jsonFileExt = paramsJson != null ? trimOrNull(paramsJson.optString("fileExt")) : null;
        long jsonFileSize = paramsJson != null ? paramsJson.optLong("fileSize", 0L) : 0L;
        if (jsonFileSize <= 0 && paramsJson != null) jsonFileSize = paramsJson.optLong("total", 0L);
        long effectiveFileSize = mediaSize > 0 ? mediaSize : jsonFileSize;

        long rawDuration = paramsJson != null ? paramsJson.optLong("duration", 0L) : 0L;
        if (rawDuration <= 0 && paramsJson != null) rawDuration = paramsJson.optLong("duration_raw", 0L);
        String durationLabel = formatDuration(rawDuration);

        int w = paramsJson != null ? paramsJson.optInt("width", 0) : 0;
        if (w <= 0 && paramsJson != null) w = paramsJson.optInt("video_width", 0);
        if (w <= 0 && paramsJson != null) w = paramsJson.optInt("tWidth", 0);
        int h = paramsJson != null ? paramsJson.optInt("height", 0) : 0;
        if (h <= 0 && paramsJson != null) h = paramsJson.optInt("video_height", 0);
        if (h <= 0 && paramsJson != null) h = paramsJson.optInt("tHeight", 0);

        // Identify media kind using Zalo's ChatContent type codes (p) + attachment hints:
        //   2=Doodle, 3/4=Photo, 6=Voice, 10/31=Sticker, 12=Link/Rich, 18/32=Location,
        //   19=Video, 22=File/Folder, 23=GIF.
        boolean isVoice = msgType == 6 || (paramsJson != null && paramsJson.has("m4a"));
        boolean isVideo = msgType == 19
            || (paramsJson != null && (paramsJson.has("video_width") || paramsJson.has("video_thumb_local_path")));
        boolean isFile = msgType == 22
            || (!isVideo && (!TextUtils.isEmpty(jsonFileExt)
                || (paramsJson != null && (paramsJson.has("fileSize") && !paramsJson.has("m4a") && !paramsJson.has("width")))));
        boolean isGif = msgType == 23;
        boolean isSticker = msgType == 10 || msgType == 31
            || (paramsJson != null && (paramsJson.has("stickerId") || paramsJson.has("catId")));
        boolean isPhoto = msgType == 3 || msgType == 4 || msgType == 2;
        boolean isLink = msgType == 12 && "recommened.link".equals(attachAction);

        if (isVoice) {
            PreviewMessage pm = new PreviewMessage(MediaKind.VOICE, msgObj);
            pm.outgoing = outgoing;
            pm.timeLabel = timeLabel;
            pm.timestamp = timestamp;
            pm.durationLabel = durationLabel;
            pm.text = vi ? "Tin nhắn thoại" : "Voice message";
            return pm;
        }

        if (isFile) {
            PreviewMessage pm = new PreviewMessage(MediaKind.FILE, msgObj);
            pm.outgoing = outgoing;
            pm.timeLabel = timeLabel;
            pm.timestamp = timestamp;
            String fileName = !TextUtils.isEmpty(attachTitle) ? attachTitle
                : (paramsJson != null ? trimOrNull(paramsJson.optString("fileName")) : null);
            pm.text = !TextUtils.isEmpty(fileName) ? fileName : (vi ? "Tệp đính kèm" : "Attachment");
            String ext = !TextUtils.isEmpty(jsonFileExt) ? jsonFileExt : extractExtension(fileName);
            pm.fileExt = ext != null ? ext.toUpperCase(Locale.ROOT) : "FILE";
            String sizeStr = formatFileSize(effectiveFileSize);
            if (!TextUtils.isEmpty(sizeStr) && !TextUtils.isEmpty(pm.fileExt) && !"FILE".equals(pm.fileExt)) {
                pm.subLabel = sizeStr + " • " + pm.fileExt;
            } else if (!TextUtils.isEmpty(sizeStr)) {
                pm.subLabel = sizeStr;
            } else if (!TextUtils.isEmpty(pm.fileExt) && !"FILE".equals(pm.fileExt)) {
                pm.subLabel = pm.fileExt;
            }
            return pm;
        }

        if (isVideo || isPhoto || isGif || isSticker) {
            MediaKind kind = isVideo
                ? MediaKind.VIDEO
                : ((isGif || isSticker) ? MediaKind.STICKER_GIF : MediaKind.PHOTO);
            PreviewMessage pm = new PreviewMessage(kind, msgObj);
            pm.outgoing = outgoing;
            pm.timeLabel = timeLabel;
            pm.timestamp = timestamp;
            pm.mediaWidth = w;
            pm.mediaHeight = h;
            pm.durationLabel = durationLabel;
            pm.isGif = isGif;

            if (isVideo) {
                pm.addLocalCandidate(jsonThumbLocal);
                pm.addLocalCandidate(msgThumb);
                pm.addLocalCandidate(attachThumb);
                pm.addUrlCandidate(richThumb);
                pm.addUrlCandidate(attachThumb);
                pm.addUrlCandidate(msgThumb);
            } else {
                pm.addLocalCandidate(msgLocalPath);
                pm.addLocalCandidate(jsonThumbLocal);
                pm.addLocalCandidate(jsonSrcUri);
                pm.addUrlCandidate(richThumb);
                pm.addUrlCandidate(attachThumb);
                pm.addUrlCandidate(msgThumb);
                pm.addUrlCandidate(jsonSmall);
                pm.addUrlCandidate(jsonHd);
                pm.addUrlCandidate(richHref);
                pm.addUrlCandidate(attachHref);
                pm.addUrlCandidate(msgHref);
            }

            String caption = resolveDisplayCaption(msgObj, textField, attachTitle);
            if (isGif) {
                pm.text = !TextUtils.isEmpty(caption) ? "[GIF] " + caption : "[GIF]";
            } else if (isSticker) {
                pm.text = !TextUtils.isEmpty(caption) ? "[Sticker] " + caption : "[Sticker]";
            } else if (!TextUtils.isEmpty(caption)) {
                pm.text = caption;
            } else if (!pm.hasVisualMedia()) {
                pm.text = isVideo ? "[Video]" : (vi ? "[Hình ảnh]" : "[Photo]");
            }
            return pm;
        }

        if (isLink) {
            PreviewMessage pm = new PreviewMessage(MediaKind.LINK, msgObj);
            pm.outgoing = outgoing;
            pm.timeLabel = timeLabel;
            pm.timestamp = timestamp;
            pm.text = !TextUtils.isEmpty(attachTitle) ? attachTitle : attachDesc;
            String linkUrl = !TextUtils.isEmpty(richHref) ? richHref : (!TextUtils.isEmpty(attachHref) ? attachHref : msgHref);
            pm.subLabel = linkUrl;
            pm.addUrlCandidate(richThumb);
            pm.addUrlCandidate(attachThumb);
            pm.addUrlCandidate(msgThumb);
            if (!TextUtils.isEmpty(pm.text) || !TextUtils.isEmpty(pm.subLabel)) {
                return pm;
            }
        }

        String text = describeMessage(msgObj, textField, msgType, attachTitle, vi);
        if (TextUtils.isEmpty(text)) return null;
        return PreviewMessage.text(text, outgoing, timeLabel, timestamp);
    }

    private static String resolveDisplayCaption(Object msgObj, String textField, String attachTitle) {
        if (!TextUtils.isEmpty(attachTitle) && !looksLikeJson(attachTitle)
            && !isNumericSentinel(attachTitle) && !isUriString(attachTitle)) {
            return attachTitle;
        }
        String display = invokeDisplayMethod(msgObj);
        if (!TextUtils.isEmpty(display) && !looksLikeJson(display)
            && !isNumericSentinel(display) && !isUriString(display)) {
            return display;
        }
        String raw = trimOrNull(asString(readField(msgObj, textField)));
        if (!TextUtils.isEmpty(raw) && !looksLikeJson(raw)
            && !isNumericSentinel(raw) && !isUriString(raw)) {
            return raw;
        }
        return null;
    }

    private static boolean isUriString(String s) {
        return s != null && (s.startsWith("content://") || s.startsWith("file://"));
    }

    private static String invokeDisplayMethod(Object msgObj) {
        String methodName = msgDisplayMethodName();
        if (methodName.isEmpty()) return null;
        try {
            Method m = msgObj.getClass().getDeclaredMethod(methodName, boolean.class);
            m.setAccessible(true);
            Object r = null;
            try {
                r = m.invoke(msgObj, Boolean.TRUE);
            } catch (Throwable ignored) { }
            if (!(r instanceof String) || ((String) r).trim().isEmpty()) {
                r = m.invoke(msgObj, Boolean.FALSE);
            }
            if (r instanceof String) return ((String) r).trim();
        } catch (Throwable ignored) { }
        return null;
    }

    /**
     * Produces human-readable text for a Zalo ChatContent when not rendered as a rich media card.
     */
    private static String describeMessage(
        Object msgObj,
        String textField,
        int msgType,
        String attachCaption,
        boolean vi
    ) {
        String display = invokeDisplayMethod(msgObj);
        if (!TextUtils.isEmpty(display) && !looksLikeJson(display) && !isUriString(display)) return display;

        String raw = trimOrNull(asString(readField(msgObj, textField)));
        String json = looksLikeJson(display) ? display : (looksLikeJson(raw) ? raw : null);
        if (json != null) {
            String fromJson = describeJson(json, vi);
            if (!TextUtils.isEmpty(fromJson)) return fromJson;
        }
        if (!TextUtils.isEmpty(attachCaption) && !looksLikeJson(attachCaption) && !isUriString(attachCaption)) {
            String prefix = typePrefixForCaption(msgType, vi);
            return prefix != null ? prefix + attachCaption : attachCaption;
        }
        if (!TextUtils.isEmpty(raw) && !isUriString(raw) && (msgType <= 0 || !isNumericSentinel(raw))) {
            return raw;
        }
        if (!TextUtils.isEmpty(display) && !isUriString(display)) return display;
        return fallbackLabelForType(msgType, vi);
    }

    private static boolean isNumericSentinel(String s) {
        if (s == null || s.isEmpty() || s.length() > 6) return false;
        int i = s.charAt(0) == '-' ? 1 : 0;
        if (i >= s.length()) return false;
        for (; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch < '0' || ch > '9') return false;
        }
        return true;
    }

    private static String typePrefixForCaption(int msgType, boolean vi) {
        if (msgType == 3 || msgType == 4) return vi ? "[Hình ảnh] " : "[Photo] ";
        if (msgType == 19) return "[Video] ";
        if (msgType == 22) return vi ? "[Tệp] " : "[File] ";
        if (msgType == 12) return vi ? "[Liên kết] " : "[Link] ";
        if (msgType == 18 || msgType == 32) return vi ? "[Vị trí] " : "[Location] ";
        return null;
    }

    private static String fallbackLabelForType(int msgType, boolean vi) {
        if (msgType == 2) return vi ? "[Hình vẽ]" : "[Doodle]";
        if (msgType == 3 || msgType == 4) return vi ? "[Hình ảnh]" : "[Photo]";
        if (msgType == 6) return vi ? "[Tin nhắn thoại]" : "[Voice message]";
        if (msgType == 10 || msgType == 31) return "[Sticker]";
        if (msgType == 12) return vi ? "[Liên kết]" : "[Link]";
        if (msgType == 18 || msgType == 32) return vi ? "[Vị trí]" : "[Location]";
        if (msgType == 19) return "[Video]";
        if (msgType == 22) return vi ? "[Tệp]" : "[File]";
        if (msgType == 23) return "[GIF]";
        if (msgType == 29) return "[eCard]";
        if (msgType == 33 || msgType == 36) {
            return vi ? "[Tin nhắn đã thu hồi]" : "[Message recalled]";
        }
        return vi ? "[Tin nhắn phương tiện / đính kèm]" : "[Media / Attachment]";
    }

    private static String formatDuration(long raw) {
        if (raw <= 0) return "";
        long secs = raw >= 1000 ? Math.round(raw / 1000.0) : raw;
        if (secs <= 0) secs = 1;
        long mins = secs / 60;
        long rem = secs % 60;
        return String.format(Locale.getDefault(), "%d:%02d", mins, rem);
    }

    private static String formatFileSize(long bytes) {
        if (bytes <= 0) return "";
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.getDefault(), "%.0f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) {
            return String.format(Locale.getDefault(), "%.1f MB", bytes / (1024.0 * 1024.0));
        }
        return String.format(Locale.getDefault(), "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    private static String extractExtension(String name) {
        if (TextUtils.isEmpty(name)) return null;
        int dot = name.lastIndexOf('.');
        if (dot > 0 && dot < name.length() - 1) {
            String ext = name.substring(dot + 1).trim();
            if (!ext.isEmpty() && ext.length() <= 6) return ext;
        }
        return null;
    }

    private static JSONObject parseJsonObject(String s) {
        if (!looksLikeJson(s) || s.charAt(0) != '{') return null;
        try {
            return new JSONObject(s);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int readIntField(Object obj, String fieldName) {
        Object val = readField(obj, fieldName);
        return val instanceof Number ? ((Number) val).intValue() : -1;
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
            JSONObject o = new JSONObject(json);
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
                return "[Sticker]";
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
        if (item != null) {
            info.title = extractTitleFromItem(item);
        }
        if (highlightView != null) {
            List<TextView> textViews = new ArrayList<>();
            List<ImageView> imageViews = new ArrayList<>();
            collectViews(highlightView, textViews, imageViews);

            int minAvatarPx = dp(context, 28);
            for (ImageView iv : imageViews) {
                if (iv.getVisibility() != View.VISIBLE) continue;
                Drawable d = iv.getDrawable();
                if (!isRealAvatarDrawable(d, null)) continue;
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
                } else if (info.snippet == null && !s.equals(info.title)) {
                    info.snippet = s;
                }
            }

            // Zalo's main conversation rows (TabMsgCommonItemModuleView / NormalMsgModuleView)
            // draw text & avatar via custom canvas ModulesView rather than child TextViews/ImageViews.
            extractFromModuleView(context, highlightView, info, null, null);
        }
        return info;
    }

    private static void extractFromModuleView(
        Context context,
        View highlightView,
        RowInfo info,
        int[] outLoadedCount,
        int[] outExpectedCount
    ) {
        try {
            if (info.avatarBitmap == null) {
                Method getAvatar = findNoArgMethod(highlightView.getClass(), "getMAvatar");
                if (getAvatar != null) {
                    Object avatarMod = getAvatar.invoke(highlightView);
                    if (avatarMod != null) {
                        info.avatarBitmap = extractBitmapFromModule(
                            avatarMod, dp(context, 48), outLoadedCount, outExpectedCount
                        );
                    }
                }
            }
            Class<?> textModClass = null;
            Method getTime = findNoArgMethod(highlightView.getClass(), "getMTime");
            if (getTime != null) {
                Object timeMod = getTime.invoke(highlightView);
                if (timeMod != null) {
                    textModClass = timeMod.getClass();
                    if (info.timeText == null) {
                        String t = extractCharSeqFromModule(timeMod);
                        if (!TextUtils.isEmpty(t)) info.timeText = t;
                    }
                }
            }
            if (info.title == null || info.snippet == null) {
                Method getListMod = findNoArgMethod(highlightView.getClass(), "getMListItemModule");
                if (getListMod != null) {
                    Object listMod = getListMod.invoke(highlightView);
                    if (listMod != null) {
                        List<String> texts = new ArrayList<>();
                        for (Field f : listMod.getClass().getDeclaredFields()) {
                            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                            if (textModClass != null && f.getType() != textModClass) continue;
                            f.setAccessible(true);
                            Object sub = f.get(listMod);
                            if (sub == null) continue;
                            String txt = extractCharSeqFromModule(sub);
                            if (!TextUtils.isEmpty(txt)) texts.add(txt);
                        }
                        for (String txt : texts) {
                            if (info.title == null) {
                                info.title = txt;
                            } else if (info.snippet == null && !txt.equals(info.title)) {
                                info.snippet = txt;
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) { }
    }

    private static String extractCharSeqFromModule(Object mod) {
        if (mod == null) return null;
        Class<?> cls = mod.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                if (CharSequence.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(mod);
                        if (v instanceof CharSequence) {
                            String s = v.toString().trim();
                            if (!s.isEmpty()) return s;
                        }
                    } catch (Throwable ignored) { }
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static Bitmap extractBitmapFromModule(
        Object mod,
        int targetSizePx,
        int[] outLoadedCount,
        int[] outExpectedCount
    ) {
        Drawable defaultDrawable = asDrawable(readField(mod, avatarDefaultDrawableFieldName()));
        String slotsField = avatarSlotsFieldName();
        String bmpField = z2dBitmapFieldName();
        String drwField = z2dDrawableFieldName();
        String countField = avatarSlotCountFieldName();

        if (!slotsField.isEmpty()) {
            Object slotsObj = readField(mod, slotsField);
            if (slotsObj instanceof Object[]) {
                Object[] slots = (Object[]) slotsObj;
                int activeCount = readIntField(mod, countField);
                if (activeCount <= 0 || activeCount > slots.length) {
                    activeCount = slots.length;
                }
                if (outExpectedCount != null && outExpectedCount.length > 0) {
                    outExpectedCount[0] = activeCount;
                }
                List<Bitmap> bitmaps = new ArrayList<>(activeCount);
                for (int i = 0; i < activeCount; i++) {
                    Object slot = slots[i];
                    if (slot == null) continue;
                    Bitmap bmp = asValidBitmap(readField(slot, bmpField));
                    if (bmp == null && !drwField.isEmpty()) {
                        Drawable d = asDrawable(readField(slot, drwField));
                        if (isRealAvatarDrawable(d, defaultDrawable)) {
                            bmp = drawableToBitmap(d, targetSizePx);
                        }
                    }
                    if (bmp != null && !bmp.isRecycled()) {
                        bitmaps.add(bmp);
                    }
                }
                if (outLoadedCount != null && outLoadedCount.length > 0) {
                    outLoadedCount[0] = bitmaps.size();
                }
                if (bitmaps.size() == 1) return bitmaps.get(0);
                if (bitmaps.size() >= 2) return composeGroupAvatarBitmap(bitmaps, targetSizePx);
                return null;
            }
        }

        Class<?> cls = mod.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (Bitmap.class.isAssignableFrom(ft)) {
                    try {
                        f.setAccessible(true);
                        Bitmap bmp = asValidBitmap(f.get(mod));
                        if (bmp != null) return bmp;
                    } catch (Throwable ignored) { }
                } else if (Drawable.class.isAssignableFrom(ft)) {
                    try {
                        f.setAccessible(true);
                        Drawable d = asDrawable(f.get(mod));
                        if (isRealAvatarDrawable(d, defaultDrawable)) {
                            Bitmap bmp = drawableToBitmap(d, targetSizePx);
                            if (bmp != null) return bmp;
                        }
                    } catch (Throwable ignored) { }
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static boolean isRealAvatarDrawable(Drawable d, Drawable defaultDrawable) {
        if (d == null || d == defaultDrawable) return false;
        if (d instanceof ShapeDrawable) return false;
        if (d instanceof BitmapDrawable) {
            Bitmap b = ((BitmapDrawable) d).getBitmap();
            return b != null && !b.isRecycled() && b.getWidth() > 0 && b.getHeight() > 0;
        }
        return d.getIntrinsicWidth() > 0 && d.getIntrinsicHeight() > 0;
    }

    private static Bitmap asValidBitmap(Object obj) {
        if (obj instanceof Bitmap) {
            Bitmap b = (Bitmap) obj;
            if (!b.isRecycled() && b.getWidth() > 0 && b.getHeight() > 0) return b;
        }
        return null;
    }

    private static Drawable asDrawable(Object obj) {
        return obj instanceof Drawable ? (Drawable) obj : null;
    }

    private static Bitmap composeGroupAvatarBitmap(List<Bitmap> bitmaps, int sizePx) {
        int count = Math.min(4, bitmaps.size());
        if (count <= 0) return null;
        if (count == 1) return bitmaps.get(0);

        int size = Math.max(64, sizePx);
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setColor(0xFFFFFFFF);
        borderPaint.setStrokeWidth(Math.max(1.5f, size * 0.03f));

        if (count == 2) {
            float r = size * 0.30f;
            drawCircleBitmap(canvas, bitmaps.get(0), size * 0.34f, size * 0.36f, r, paint, borderPaint);
            drawCircleBitmap(canvas, bitmaps.get(1), size * 0.66f, size * 0.64f, r, paint, borderPaint);
        } else if (count == 3) {
            float r = size * 0.25f;
            drawCircleBitmap(canvas, bitmaps.get(0), size * 0.50f, size * 0.29f, r, paint, borderPaint);
            drawCircleBitmap(canvas, bitmaps.get(1), size * 0.28f, size * 0.68f, r, paint, borderPaint);
            drawCircleBitmap(canvas, bitmaps.get(2), size * 0.72f, size * 0.68f, r, paint, borderPaint);
        } else {
            float r = size * 0.23f;
            drawCircleBitmap(canvas, bitmaps.get(0), size * 0.28f, size * 0.28f, r, paint, borderPaint);
            drawCircleBitmap(canvas, bitmaps.get(1), size * 0.72f, size * 0.28f, r, paint, borderPaint);
            drawCircleBitmap(canvas, bitmaps.get(2), size * 0.28f, size * 0.72f, r, paint, borderPaint);
            drawCircleBitmap(canvas, bitmaps.get(3), size * 0.72f, size * 0.72f, r, paint, borderPaint);
        }
        return out;
    }

    private static void drawCircleBitmap(
        Canvas canvas,
        Bitmap src,
        float cx,
        float cy,
        float radius,
        Paint paint,
        Paint borderPaint
    ) {
        if (src == null || src.isRecycled()) return;
        int sw = src.getWidth();
        int sh = src.getHeight();
        if (sw <= 0 || sh <= 0) return;

        BitmapShader shader = new BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix matrix = new Matrix();
        float scale = Math.max((radius * 2f) / sw, (radius * 2f) / sh);
        float dx = cx - sw * scale * 0.5f;
        float dy = cy - sh * scale * 0.5f;
        matrix.setScale(scale, scale);
        matrix.postTranslate(dx, dy);
        shader.setLocalMatrix(matrix);
        paint.setShader(shader);

        canvas.drawCircle(cx, cy, radius, paint);
        canvas.drawCircle(cx, cy, radius, borderPaint);
        paint.setShader(null);
    }

    private static String extractTitleFromItem(Object item) {
        try {
            Object conv = findConversationObject(item);
            if (conv != null && !convTitleFieldName().isEmpty()) {
                String title = trimOrNull(asString(readField(conv, convTitleFieldName())));
                if (!TextUtils.isEmpty(title)) return title;
            }
            Object profile = findProfileObject(item, 0);
            if (profile != null) {
                // ContactProfile.toString() has a stable format: "ContactProfile{uid='...', dpn='...'}"
                String ts = String.valueOf(profile);
                int idx = ts.indexOf("dpn='");
                if (idx >= 0) {
                    int start = idx + 5;
                    int end = ts.indexOf("'}", start);
                    if (end < 0) end = ts.indexOf('\'', start);
                    if (end > start) {
                        String dpn = ts.substring(start, end).trim();
                        if (!dpn.isEmpty()) return dpn;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static List<String> extractAvatarUrlsFromItem(Object item) {
        List<String> urls = new ArrayList<>();
        if (item == null) return urls;
        try {
            Object conv = findConversationObject(item);
            if (conv != null) {
                String convAvt = trimOrNull(asString(readField(conv, convAvatarFieldName())));
                if (isHttpUrl(convAvt) && !urls.contains(convAvt)) urls.add(convAvt);

                String groupMethod = convGroupMethodName();
                String groupField = groupAvatarFieldName();
                if (!groupMethod.isEmpty() && !groupField.isEmpty()) {
                    Object groupInfo = invokeNoArgObject(conv, groupMethod);
                    String groupAvt = trimOrNull(asString(readField(groupInfo, groupField)));
                    if (isHttpUrl(groupAvt) && !urls.contains(groupAvt)) urls.add(groupAvt);
                }
            }
            Object profile = findProfileObject(item, 0);
            if (profile != null && !profileAvatarFieldName().isEmpty()) {
                String profAvt = trimOrNull(asString(readField(profile, profileAvatarFieldName())));
                if (isHttpUrl(profAvt) && !urls.contains(profAvt)) urls.add(profAvt);
            }
        } catch (Throwable ignored) { }
        return urls;
    }

    private static boolean isHttpUrl(String s) {
        return !TextUtils.isEmpty(s) && (s.startsWith("http://") || s.startsWith("https://"));
    }

    private static Object findConversationObject(Object obj) {
        if (obj == null) return null;
        if ("com.zing.zalo.data.chat.model.tabmessage.Conversation".equals(obj.getClass().getName())) {
            return obj;
        }
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                String tn = f.getType().getName();
                if (tn.endsWith(".Conversation")) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v != null) return v;
                    } catch (Throwable ignored) { }
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static Object findProfileObject(Object obj, int depth) {
        if (obj == null || depth > 2) return null;
        if ("com.zing.zalo.control.ContactProfile".equals(obj.getClass().getName())) return obj;
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                String tn = f.getType().getName();
                if ("com.zing.zalo.control.ContactProfile".equals(tn)) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v != null) return v;
                    } catch (Throwable ignored) { }
                } else if (depth < 2 && tn.endsWith(".Conversation")) {
                    try {
                        f.setAccessible(true);
                        Object conv = f.get(obj);
                        Object nested = findProfileObject(conv, depth + 1);
                        if (nested != null) return nested;
                    } catch (Throwable ignored) { }
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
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
                    if (child != null && child != branch && child.getVisibility() == View.VISIBLE
                        && !child.getClass().getName().contains("AnimationLayout")) {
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

    // ---- Custom Drawables for Play Icon & Voice Waveform ----

    private static final class PlayIconDrawable extends Drawable {
        private final Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint triPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path triPath = new Path();

        PlayIconDrawable() {
            circlePaint.setColor(0xAA000000);
            triPaint.setColor(Color.WHITE);
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float r = Math.min(b.width(), b.height()) * 0.5f;
            canvas.drawCircle(cx, cy, r, circlePaint);

            float size = r * 0.48f;
            float offsetX = size * 0.16f;
            triPath.reset();
            triPath.moveTo(cx - size * 0.55f + offsetX, cy - size * 0.85f);
            triPath.lineTo(cx + size * 0.95f + offsetX, cy);
            triPath.lineTo(cx - size * 0.55f + offsetX, cy + size * 0.85f);
            triPath.close();
            canvas.drawPath(triPath, triPaint);
        }

        @Override public void setAlpha(int alpha) {
            circlePaint.setAlpha(alpha);
            triPaint.setAlpha(alpha);
        }
        @Override public void setColorFilter(ColorFilter colorFilter) {
            circlePaint.setColorFilter(colorFilter);
            triPaint.setColorFilter(colorFilter);
        }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class WaveformDrawable extends Drawable {
        private static final float[] BARS = {
            0.35f, 0.65f, 0.90f, 0.50f, 0.80f, 1.00f, 0.60f,
            0.40f, 0.85f, 0.70f, 0.95f, 0.45f, 0.65f, 0.35f
        };
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        WaveformDrawable(int color) {
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            int n = BARS.length;
            float totalW = b.width();
            float totalH = b.height();
            if (totalW <= 0 || totalH <= 0) return;
            float step = totalW / n;
            float barW = Math.max(2f, step * 0.48f);
            float radius = barW * 0.5f;
            float cy = b.exactCenterY();
            for (int i = 0; i < n; i++) {
                float bh = Math.max(barW, totalH * BARS[i] * 0.88f);
                float left = b.left + i * step + (step - barW) * 0.5f;
                canvas.drawRoundRect(left, cy - bh * 0.5f, left + barW, cy + bh * 0.5f, radius, radius, paint);
            }
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) { paint.setColorFilter(colorFilter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // ---- Utilities ----

    private static boolean detectDarkMode(Context context, View highlightView, View popoverView) {
        View[] candidates = new View[] { highlightView, popoverView };
        for (View root : candidates) {
            if (root == null) continue;
            List<TextView> tvs = new ArrayList<>();
            collectViews(root, tvs, new ArrayList<>());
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

    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static String invokeNoArgString(Object target, String methodName) {
        if (target == null || methodName == null || methodName.isEmpty()) return null;
        try {
            Method m = findNoArgMethod(target.getClass(), methodName);
            if (m != null) {
                Object val = m.invoke(target);
                return val instanceof String ? ((String) val).trim() : null;
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static long invokeNoArgLong(Object target, String methodName) {
        if (target == null || methodName == null || methodName.isEmpty()) return 0L;
        try {
            Method m = findNoArgMethod(target.getClass(), methodName);
            if (m != null) {
                Object val = m.invoke(target);
                return val instanceof Number ? ((Number) val).longValue() : 0L;
            }
        } catch (Throwable ignored) { }
        return 0L;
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

    private static Method findMethodByNameAndArity(Class<?> cls, String name, int paramCount) {
        if (cls == null || name == null || name.isEmpty()) return null;
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == paramCount) {
                    m.setAccessible(true);
                    return m;
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static void invokeBooleanMethod(Object target, String name, boolean value) {
        if (target == null || name == null || name.isEmpty()) return;
        Class<?> cur = target.getClass();
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name, boolean.class);
                m.setAccessible(true);
                m.invoke(target, value);
                return;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            } catch (Throwable ignored) {
                return;
            }
        }
    }

    private static void invokeStringMethod(Object target, String name, String value) {
        if (target == null || name == null || name.isEmpty()) return;
        Class<?> cur = target.getClass();
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name, String.class);
                m.setAccessible(true);
                m.invoke(target, value);
                return;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            } catch (Throwable ignored) {
                return;
            }
        }
    }

    private static void writeBooleanField(Object target, String name, boolean value) {
        if (target == null || name == null || name.isEmpty()) return;
        Class<?> cur = target.getClass();
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                f.setBoolean(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            } catch (Throwable ignored) {
                return;
            }
        }
    }

    private static Object invokeNoArgObject(Object target, String methodName) {
        if (target == null || methodName == null || methodName.isEmpty()) return null;
        try {
            Method m = findNoArgMethod(target.getClass(), methodName);
            if (m != null) return m.invoke(target);
        } catch (Throwable ignored) { }
        return null;
    }

    private static void clearObjectField(Object target, String name) {
        if (target == null || name == null || name.isEmpty()) return;
        Class<?> cur = target.getClass();
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                f.set(target, null);
                return;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            } catch (Throwable ignored) {
                return;
            }
        }
    }

    private static final class PreviewSession {
        final Object menuView;
        final Object chatView;
        final Object childManager;
        final String ownerId;
        final WeakReference<PreviewChatHostLayout> hostRef;
        volatile boolean destroyed;

        PreviewSession(
            Object menuView,
            Object chatView,
            Object childManager,
            String ownerId,
            PreviewChatHostLayout host
        ) {
            this.menuView = menuView;
            this.chatView = chatView;
            this.childManager = childManager;
            this.ownerId = ownerId;
            this.hostRef = new WeakReference<>(host);
        }
    }

    /**
     * Container hosting Zalo's native ChatView inside the Peek card.
     * Consumes window insets so ChatFrameLayout doesn't add Activity status/nav bar padding,
     * and passes all touch gestures (vertical/horizontal scroll, taps on media/files/links,
     * long-press message menus, reactions) straight through to ChatView while catching
     * unhandled taps on empty regions so they don't dismiss the backdrop scrim.
     */
    private static final class PreviewChatHostLayout extends FrameLayout {
        PreviewChatHostLayout(Context context) {
            super(context);
            setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        }

        @Override
        public WindowInsets dispatchApplyWindowInsets(WindowInsets insets) {
            return insets;
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                ViewParent p = getParent();
                if (p != null) p.requestDisallowInterceptTouchEvent(true);
            }
            return false;
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (ev.getActionMasked() == MotionEvent.ACTION_UP) {
                performClick();
            }
            return true;
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }
    }

    private enum MediaKind {
        NONE, PHOTO, VIDEO, STICKER_GIF, FILE, VOICE, LINK
    }

    private static final class RowInfo {
        Bitmap avatarBitmap;
        String title;
        String snippet;
        String timeText;
    }

    private static final class PreviewMessage {
        final MediaKind mediaKind;
        final Object rawMsgObj;
        final List<String> localCandidates = new ArrayList<>();
        final List<String> urlCandidates = new ArrayList<>();
        String text;
        String subLabel;
        String durationLabel;
        String fileExt;
        boolean outgoing;
        String timeLabel;
        long timestamp;
        int mediaWidth;
        int mediaHeight;
        boolean isGif;

        PreviewMessage(MediaKind mediaKind, Object rawMsgObj) {
            this.mediaKind = mediaKind;
            this.rawMsgObj = rawMsgObj;
        }

        static PreviewMessage text(String text, boolean outgoing, String timeLabel, long timestamp) {
            PreviewMessage pm = new PreviewMessage(MediaKind.NONE, null);
            pm.text = text;
            pm.outgoing = outgoing;
            pm.timeLabel = timeLabel;
            pm.timestamp = timestamp;
            return pm;
        }

        void addLocalCandidate(String path) {
            if (!TextUtils.isEmpty(path) && !path.startsWith("http") && !localCandidates.contains(path)) {
                localCandidates.add(path);
            }
        }

        void addUrlCandidate(String url) {
            if (!TextUtils.isEmpty(url) && (url.startsWith("http://") || url.startsWith("https://"))
                && !urlCandidates.contains(url)) {
                urlCandidates.add(url);
            }
        }

        boolean hasVisualMedia() {
            return !localCandidates.isEmpty() || !urlCandidates.isEmpty();
        }

        String mediaCacheKey() {
            if (!localCandidates.isEmpty()) return "loc:" + localCandidates.get(0);
            if (!urlCandidates.isEmpty()) return "url:" + urlCandidates.get(0);
            return null;
        }
    }

    private static final class ScrollSession {
        final String ownerId;
        final RowInfo rowInfo;
        final List<PreviewMessage> ramMessages;
        final boolean dark;
        final boolean vi;
        final int maxBubbleW;
        int currentLimit;
        List<PreviewMessage> currentMessages;
        boolean loading;
        boolean hasMore;

        ScrollSession(
            String ownerId,
            RowInfo rowInfo,
            List<PreviewMessage> initialMessages,
            boolean dark,
            boolean vi,
            int maxBubbleW,
            int currentLimit
        ) {
            this.ownerId = ownerId;
            this.rowInfo = rowInfo;
            this.ramMessages = initialMessages;
            this.currentMessages = initialMessages;
            this.dark = dark;
            this.vi = vi;
            this.maxBubbleW = maxBubbleW;
            this.currentLimit = currentLimit;
            this.hasMore = !TextUtils.isEmpty(ownerId);
        }
    }

    private interface ScrollListener {
        void onScrolled(PreviewScrollView sv, int scrollY);
    }

    /**
     * ScrollView tailored for the floating Peek card: disallows ancestor intercept so Zalo's
     * swipe-back / tab pager / overlay dismiss gestures never steal vertical scrolling.
     */
    private static final class PreviewScrollView extends ScrollView {
        private final int touchSlop;
        private float downY;
        private boolean userInteracted;
        private ScrollListener scrollListener;

        PreviewScrollView(Context context) {
            super(context);
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        }

        void setScrollListener(ScrollListener listener) {
            this.scrollListener = listener;
        }

        boolean hasUserInteracted() {
            return userInteracted;
        }

        void flashScrollBars() {
            awakenScrollBars();
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                downY = ev.getY();
                ViewParent p = getParent();
                if (p != null) p.requestDisallowInterceptTouchEvent(true);
            } else if (ev.getActionMasked() == MotionEvent.ACTION_MOVE) {
                if (Math.abs(ev.getY() - downY) > touchSlop) {
                    userInteracted = true;
                }
                ViewParent p = getParent();
                if (p != null) p.requestDisallowInterceptTouchEvent(true);
            }
            return super.onInterceptTouchEvent(ev);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                downY = ev.getY();
                ViewParent p = getParent();
                if (p != null) p.requestDisallowInterceptTouchEvent(true);
            } else if (ev.getActionMasked() == MotionEvent.ACTION_MOVE) {
                if (Math.abs(ev.getY() - downY) > touchSlop) {
                    userInteracted = true;
                }
                ViewParent p = getParent();
                if (p != null) p.requestDisallowInterceptTouchEvent(true);
            } else if (ev.getActionMasked() == MotionEvent.ACTION_UP
                && Math.abs(ev.getY() - downY) <= touchSlop) {
                performClick();
            }
            return super.onTouchEvent(ev);
        }

        @Override
        protected void onScrollChanged(int l, int t, int oldl, int oldt) {
            super.onScrollChanged(l, t, oldl, oldt);
            if (scrollListener != null) {
                scrollListener.onScrolled(this, t);
            }
        }
    }
}
