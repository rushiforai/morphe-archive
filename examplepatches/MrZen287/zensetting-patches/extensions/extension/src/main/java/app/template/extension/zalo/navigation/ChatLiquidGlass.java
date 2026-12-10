package app.template.extension.zalo.navigation;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.messages.FoldMessages;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Extends Liquid Glass across the Chat screen (header pill, pinned message card, floating composer
 * pill, and transparent status bar with scroll-behind message list) on both Cover and Fold screens.
 *
 * <p>Uses synchronized sibling {@link LiquidGlassView} layers directly underneath native bars so
 * FoldChrome, ChatHeaderAvatar, RichTextToolbar, and Zalo's own RelativeLayout/ConstraintLayout
 * rules continue working untouched.
 */
public final class ChatLiquidGlass {
    private static final String TAG = "ChatLiquidGlass";
    private static final int ATTACHED_TAG = 0x7e0f0521;
    private static final int TINT_COLOR_TAG = 0x7e0f0522;

    private ChatLiquidGlass() { }

    public static void attach(View chatRoot) {
        if (chatRoot == null || !ZenLiquidGlass.isChatGlassActive(chatRoot.getContext())) return;
        if (Boolean.TRUE.equals(chatRoot.getTag(ATTACHED_TAG))) return;
        chatRoot.setTag(ATTACHED_TAG, Boolean.TRUE);
        chatRoot.post(() -> {
            try {
                if (chatRoot.isAttachedToWindow()) {
                    new Controller(chatRoot).install();
                } else {
                    chatRoot.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                        @Override public void onViewAttachedToWindow(View v) {
                            v.removeOnAttachStateChangeListener(this);
                            try {
                                new Controller(v).install();
                            } catch (RuntimeException | LinkageError failure) {
                                ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "chat glass attach failed", failure);
                            }
                        }

                        @Override public void onViewDetachedFromWindow(View v) { }
                    });
                }
            } catch (RuntimeException | LinkageError failure) {
                ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "chat glass init failed", failure);
            }
        });
    }

    private static final class Controller implements ViewTreeObserver.OnPreDrawListener {
        private final View root;
        private final Context context;
        private final int[] rootLoc = new int[2];
        private final int[] targetLoc = new int[2];

        private View messageList;
        private View headerView;
        private View composerView;
        private View pinBannerView;
        private View myDocsTabView;
        private float appliedComposerLift = 0f;
        /** True while Zalo's photo picker sheet is open over the composer. */
        private boolean photoPickerOpen;
    private boolean pickerComposerHidden;
    private View pickerDrawer;
    private int pickerHideStreak;
    private int composerVisibilityBeforePicker = View.VISIBLE;
        private View quoteBannerView;
        private View mentionOverlayView;
        private View stickerSuggestView;

        private View topGradient;
        private View onlineDot;
        private LiquidGlassView headerGlass;
        private LiquidGlassView menuGlass;
        private LiquidGlassView emojiGlass;
        private LiquidGlassView composerGlass;
        private LiquidGlassView sendGlass;
        private LiquidGlassView pinGlass;
        private LiquidGlassView pinExpandGlass;
        private LiquidGlassView myDocsTabGlass;
        private LiquidGlassView quoteGlass;
        private LiquidGlassView quoteCloseGlass;
        private static final float SEND_ICON_SCALE = 1.0f;
        private boolean darkMode;
        private boolean composerSwapped;
        private Boolean lastSendVisible;
        private boolean animatingRightMorph;
        private boolean onlineDotVisible;
        private int targetComposerH = -1;
        private int currentComposerH = -1;
        private float currentComposerRadius = -1f;
        private android.animation.ValueAnimator composerHeightAnim;
        private int targetPinH = -1;
        private int currentPinH = -1;
        private float currentPinRadius = -1f;
        private android.animation.ValueAnimator pinHeightAnim;
        private long lastTintMs;
        private long lastDiscoveryMs;
        private long lastBubbleMs;
        private Boolean lastBubbleGlassActive;
        private ViewTreeObserver observer;

        Controller(View root) {
            this.root = root;
            this.context = root.getContext();
            this.darkMode = ZaloUi.isDarkMode(context);
        }

        void install() {
            messageList = find(root, "chatlinelist");
            headerView = find(root, "zds_action_bar");
            composerView = find(root, "chat_input_bar_container");
            if (composerView == null) composerView = find(root, "chat_input_bar");
            pinBannerView = findPinBanner(root);

            // Always sample sibling messageList (never an ancestor) so LiquidGlassView never loops at 120 FPS.
            View backdrop = messageList != null ? messageList : root;
            if (headerView != null) {
                if (!FoldMessages.isFoldWidth(root)) topGradient = mountGradientBehind(headerView);
                headerGlass = mountBehind(headerView, backdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
                menuGlass = mountBehind(headerView, backdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
                onlineDot = mountOnlineDot(headerView);
                clearBackgroundChain(headerView, 2);
                ChatHeaderSearch.install(headerView, root);
            }
            if (composerView != null) {
                emojiGlass = mountBehind(composerView, backdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                composerGlass = mountBehind(composerView, backdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                sendGlass = mountBehind(composerView, backdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                clearBackgroundChain(composerView, 5);
                bindComposerFullTapArea();
            }
            if (pinBannerView != null) {
                pinGlass = mountBehind(pinBannerView, backdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
                pinExpandGlass = mountBehind(pinBannerView, backdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
                clearBackgroundChain(pinBannerView, 4);
            }
            myDocsTabView = findMyDocsTabBar(root, headerView, composerView, messageList, pinBannerView);
            if (myDocsTabView != null) {
                myDocsTabGlass = mountBehind(myDocsTabView, backdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                clearBackgroundChain(myDocsTabView, 3);
            }

            if (root.isAttachedToWindow()) {
                observer = root.getViewTreeObserver();
                observer.addOnPreDrawListener(this);
            }
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    ViewTreeObserver current = v.getViewTreeObserver();
                    if (observer != current && current.isAlive()) {
                        current.addOnPreDrawListener(Controller.this);
                        observer = current;
                    }
                }

                @Override public void onViewDetachedFromWindow(View v) {
                    if (observer != null && observer.isAlive()) {
                        observer.removeOnPreDrawListener(Controller.this);
                    }
                    observer = null;
                }
            });
            sync();
            animateEntrance(headerGlass, menuGlass, pinGlass, pinExpandGlass, myDocsTabGlass, emojiGlass, composerGlass, sendGlass);
        }

        private static void animateEntrance(View... views) {
            if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
            for (View v : views) {
                if (v == null || v.getVisibility() != View.VISIBLE) continue;
                v.animate().cancel();
                v.setAlpha(0f);
                v.animate()
                    .alpha(1f)
                    .setDuration(180L)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f))
                    .start();
            }
        }

        private static final int COMPOSER_WATCHER_TAG = 0x7e0f0524;

        @Override
        public boolean onPreDraw() {
            if (app.template.extension.zalo.messages.ThanosEffect.isDissolving()) return true;
            try {
                sync();
            } catch (RuntimeException | LinkageError failure) {
                ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "chat glass sync failed", failure);
            }
            return true;
        }

        private void sync() {
            if (!ZenLiquidGlass.isChatGlassActive(context) || FoldMessages.hasFullScreenPhotoEditor(root)) {
                if (composerView != null && appliedComposerLift != 0f) {
                    if (Math.abs(composerView.getTranslationY() - appliedComposerLift) <= 1.5f) {
                        composerView.setTranslationY(0f);
                    }
                    appliedComposerLift = 0f;
                }
                hide(topGradient);
                hide(onlineDot);
                hide(headerGlass);
                hide(menuGlass);
                hide(emojiGlass);
                hide(composerGlass);
                hide(sendGlass);
                hide(pinGlass);
                hide(pinExpandGlass);
                hide(myDocsTabGlass);
                hide(quoteGlass);
                hide(quoteCloseGlass);
                if (!ZenLiquidGlass.isChatGlassActive(context) && headerView != null) clearHeaderTint(headerView);
                return;
            }
            boolean currentDark = ZaloUi.isDarkMode(context);
            boolean darkChanged = darkMode != currentDark;
            if (darkChanged) {
                darkMode = currentDark;
                lastTintMs = 0L;
                lastDiscoveryMs = 0L;
                lastBubbleMs = 0L;
                ZenLiquidGlass.updateTopBlueGradient(topGradient, currentDark);
                ZenLiquidGlass.applyLook(headerGlass, context);
                ZenLiquidGlass.applyLook(menuGlass, context);
                ZenLiquidGlass.applyLook(emojiGlass, context);
                ZenLiquidGlass.applyLook(composerGlass, context);
                ZenLiquidGlass.applyLook(sendGlass, context);
                ZenLiquidGlass.applyLook(pinGlass, context);
                ZenLiquidGlass.applyLook(pinExpandGlass, context);
                ZenLiquidGlass.applyLook(myDocsTabGlass, context);
                ZenLiquidGlass.applyLook(quoteGlass, context);
                ZenLiquidGlass.applyLook(quoteCloseGlass, context);
                if (composerView != null) {
                    View vb = find(composerView, "new_chat_input_btn_show_voice");
                    if (vb instanceof ImageView iv && iv.getDrawable() instanceof CleanMicDrawable mic) {
                        mic.setColor(currentDark ? 0xFFD0D7E2 : 0xFF5F6B7A);
                    }
                    View sb = find(composerView, "new_chat_input_btn_chat_send");
                    if (sb instanceof ImageView iv && iv.getDrawable() instanceof CleanSendDrawable sendIcon) {
                        sendIcon.setColor(currentDark ? 0xFF4DA3FF : 0xFF0068FF);
                    }
                }
            }

            long now = android.os.SystemClock.uptimeMillis();
            boolean runPeriodic = (now - lastTintMs) >= 250L;
            if (runPeriodic) lastTintMs = now;
            boolean runDiscovery = (now - lastDiscoveryMs) >= 150L;
            if (runDiscovery) lastDiscoveryMs = now;

            if (runPeriodic || darkChanged) {
                ZenLiquidGlass.applyTransparentSystemBars(ZaloEnv.activityOf(context), currentDark);
            }

            if (messageList == null) messageList = find(root, "chatlinelist");
            View sharedBackdrop = messageList != null ? messageList : root;
            if (headerView == null) {
                headerView = find(root, "zds_action_bar");
                if (headerView != null) {
                    if (!FoldMessages.isFoldWidth(root)) topGradient = mountGradientBehind(headerView);
                    headerGlass = mountBehind(headerView, sharedBackdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
                    menuGlass = mountBehind(headerView, sharedBackdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
                    onlineDot = mountOnlineDot(headerView);
                }
            }
            if (composerView == null) {
                composerView = find(root, "chat_input_bar_container");
                if (composerView == null) composerView = find(root, "chat_input_bar");
                if (composerView != null) {
                    emojiGlass = mountBehind(composerView, sharedBackdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                    composerGlass = mountBehind(composerView, sharedBackdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                    sendGlass = mountBehind(composerView, sharedBackdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                    bindComposerFullTapArea();
                }
            }
            if (runDiscovery && (pinBannerView == null || !pinBannerView.isAttachedToWindow())) {
                View foundPin = findPinBanner(root);
                if (foundPin != null && foundPin != pinBannerView) {
                    pinBannerView = foundPin;
                    if (pinGlass != null && pinGlass.getParent() instanceof ViewGroup oldParent) {
                        oldParent.removeView(pinGlass);
                    }
                    if (pinExpandGlass != null && pinExpandGlass.getParent() instanceof ViewGroup oldParent) {
                        oldParent.removeView(pinExpandGlass);
                    }
                    pinGlass = mountBehind(pinBannerView, sharedBackdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
                    pinExpandGlass = mountBehind(pinBannerView, sharedBackdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
                }
            }
            if (runDiscovery && (myDocsTabView == null || !myDocsTabView.isAttachedToWindow())) {
                View foundTabs = findMyDocsTabBar(root, headerView, composerView, messageList, pinBannerView);
                if (foundTabs != null && foundTabs != myDocsTabView) {
                    myDocsTabView = foundTabs;
                    if (myDocsTabGlass != null && myDocsTabGlass.getParent() instanceof ViewGroup oldParent) {
                        oldParent.removeView(myDocsTabGlass);
                    }
                    myDocsTabGlass = mountBehind(myDocsTabView, sharedBackdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                }
            }

            int insetH = ZenLiquidGlass.dp(context, 10);
            dumpPickerCandidates(root);
            int pillH = ZenLiquidGlass.dp(context, MessageProfileHeader.AVATAR_SIZE_DP);

            if (headerView != null && headerGlass != null) {
                if (runPeriodic) {
                    clearBackgroundChain(headerView, 2);
                    if (headerView.getParent() instanceof View parentView && parentView != root) {
                        ZenLiquidGlass.clearOpaqueBackground(parentView);
                    }
                    compactHeaderActions(headerView);
                    tintHeaderReadability(headerView, currentDark);
                }
                syncHeaderPill(headerGlass, headerView, insetH, pillH);
                syncOnlineDot(headerView);
            }
            if (pinBannerView != null && pinGlass != null) {
                if (runPeriodic) {
                    clearBackgroundChain(pinBannerView, 4);
                    if (pinBannerView.getParent() instanceof View parentView && parentView != root) {
                        ZenLiquidGlass.clearOpaqueBackground(parentView);
                    }
                }
                syncSplitPinBanner(pinBannerView, insetH, pillH);
            }
            if (myDocsTabView != null && myDocsTabGlass != null) {
                if (runPeriodic) {
                    clearBackgroundChain(myDocsTabView, 3);
                    if (myDocsTabView.getParent() instanceof View parentView && parentView != root) {
                        ZenLiquidGlass.clearOpaqueBackground(parentView);
                    }
                }
                syncMyDocsTabPill(myDocsTabView, insetH);
            }
            if (composerView != null && composerGlass != null) {
                clearComposerOpaqueContainers(composerView);
                if (runPeriodic) {
                    android.widget.EditText composerEdit = findEditText(composerView);
                    if (composerEdit != null) {
                        if (composerEdit.getBackground() != null) composerEdit.setBackground(null);
                        attachComposerClearWatcher(composerEdit, composerView);
                    }
                }
                swapVoiceAndEmoji(composerView);
                // The photo picker sheet has no resource id, but it always shows the "Chụp ảnh" camera tile.
                // While it is open the composer must disappear instead of staying pinned over the sheet.
                if (runPeriodic) photoPickerOpen = hasShownText(root, "chụp ảnh", 0);
                // The picker lives in the chat's right drawer, which is INVISIBLE while closed. Its visibility
                // covers both the sheet and the expanded, full-screen gallery where the camera tile is gone.
                if (pickerDrawer == null || !pickerDrawer.isAttachedToWindow()) {
                    pickerDrawer = find(root, "chat_right_drawer_layout");
                }
                boolean drawerShown = pickerDrawer != null && pickerDrawer.isShown();
                // The full-screen gallery is a separate screen, so the chat loses window focus while it is up;
                // without this the composer keeps floating over the photo grid.
                boolean pickerOnTop = photoPickerOpen || drawerShown || !root.hasWindowFocus();
                float wantAlpha = pickerOnTop ? 0f : 1f;
                if (composerView.getAlpha() != wantAlpha) composerView.setAlpha(wantAlpha);
                // The pill, the mic/gallery circles and the send lens are Zen's own glass layers, so they have
                // to fade with the composer, otherwise empty white shapes stay pinned over the picker sheet.
                for (LiquidGlassView layer : new LiquidGlassView[] { composerGlass, emojiGlass, sendGlass }) {
                    if (layer != null && layer.getAlpha() != wantAlpha) layer.setAlpha(wantAlpha);
                }
                if (pickerOnTop) {
                    // Fading the composer to alpha 0 left its row empty, and the root's pale background showed
                    // through as a band above the picker sheet. Collapse the row instead so the message list
                    // reaches the sheet. Wait for two syncs so the sheet's slide-in does not make it flash.
                    if (!pickerComposerHidden) {
                        pickerHideStreak++;
                        if (pickerHideStreak >= 2) {
                            pickerComposerHidden = true;
                            composerVisibilityBeforePicker = composerView.getVisibility();
                            composerView.setVisibility(View.GONE);
                            for (LiquidGlassView layer : new LiquidGlassView[] { composerGlass, emojiGlass, sendGlass }) {
                                if (layer != null) layer.setVisibility(View.GONE);
                            }
                        }
                    }
                    if (appliedComposerLift != 0f) {
                        composerView.setTranslationY(0f);
                        appliedComposerLift = 0f;
                    }
                    return;
                }
                pickerHideStreak = 0;
                if (pickerComposerHidden) {
                    pickerComposerHidden = false;
                    composerView.setVisibility(composerVisibilityBeforePicker == View.GONE
                        ? View.VISIBLE : composerVisibilityBeforePicker);
                    for (LiquidGlassView layer : new LiquidGlassView[] { composerGlass, emojiGlass, sendGlass }) {
                        if (layer != null && layer.getVisibility() != View.VISIBLE) layer.setVisibility(View.VISIBLE);
                    }
                }
                // Only float the composer upward when resting at the bottom of the screen,
                // and never overwrite Zalo's own translationY when a photo picker/drawer is animating.
                root.getLocationInWindow(rootLoc);
                composerView.getLocationInWindow(targetLoc);
                int baseBottomInRoot = (targetLoc[1] - rootLoc[1])
                    - Math.round(composerView.getTranslationY()) + composerView.getHeight();
                boolean restingAtBottom = root.getHeight() > 0
                    && (root.getHeight() - baseBottomInRoot) <= ZenLiquidGlass.dp(context, 24);
                // Lift the whole composer row (pill plus the mic/gallery circles) well clear of the bottom edge
                // so the group reads as a floating island instead of sitting flush on the screen border.
                float desiredLift = restingAtBottom
                    ? -ZenLiquidGlass.dp(context, FoldMessages.isFoldWidth(root) ? 18 : 22)
                    : 0f;
                if (Math.abs(appliedComposerLift - desiredLift) > 0.5f) {
                    float current = composerView.getTranslationY();
                    float delta = desiredLift - appliedComposerLift;
                    if (Math.abs(current - appliedComposerLift) <= 1.5f) {
                        composerView.setTranslationY(desiredLift);
                    } else {
                        // Zalo is animating the composer itself for the IME. Move only our own
                        // contribution, otherwise the floating offset stays stuck after the
                        // keyboard is dismissed and the bar never drops back down.
                        composerView.setTranslationY(current + delta);
                    }
                    appliedComposerLift = desiredLift;
                }
                syncSplitComposer(composerView, insetH, pillH);
                syncQuoteReplyBanner(sharedBackdrop, insetH, pillH, runPeriodic, runDiscovery);
                syncMentionOverlay(root, composerView, runDiscovery);
                syncStickerSuggestOverlay(root, composerView, runDiscovery);
            }
            if (messageList != null) {
                extendMessageListBehindBars(messageList, headerView, composerView);
                if (messageList instanceof ViewGroup vg) {
                    if (vg.getClipToPadding()) vg.setClipToPadding(false);
                    boolean bubbleGlass = ZenLiquidGlass.isChatBubbleGlassActive(context);
                    if (bubbleGlass) {
                        lastBubbleGlassActive = Boolean.TRUE;
                        if ((now - lastBubbleMs) >= 240L) {
                            ChatBubbleGlass.apply(vg, currentDark);
                            lastBubbleMs = now;
                        }
                    } else if (Boolean.TRUE.equals(lastBubbleGlassActive)) {
                        lastBubbleGlassActive = Boolean.FALSE;
                        ChatBubbleGlass.restore(vg);
                    }
                }
            }
        }

        private void extendMessageListBehindBars(View list, View header, View composer) {
            ViewGroup.LayoutParams lp = list.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams mlp) {
                boolean changed = false;
                if (mlp instanceof android.widget.RelativeLayout.LayoutParams rlp) {
                    int[] rules = rlp.getRules();
                    if (rules[android.widget.RelativeLayout.BELOW] != 0) {
                        rlp.removeRule(android.widget.RelativeLayout.BELOW);
                        changed = true;
                    }
                    if (rules[android.widget.RelativeLayout.ABOVE] != 0) {
                        rlp.removeRule(android.widget.RelativeLayout.ABOVE);
                        changed = true;
                    }
                    if (rules[android.widget.RelativeLayout.ALIGN_PARENT_TOP] == 0) {
                        rlp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_TOP);
                        changed = true;
                    }
                    if (rules[android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM] == 0) {
                        rlp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM);
                        changed = true;
                    }
                }
                if (mlp.height != ViewGroup.LayoutParams.MATCH_PARENT || mlp.topMargin != 0 || mlp.bottomMargin != 0) {
                    mlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                    mlp.topMargin = 0;
                    mlp.bottomMargin = 0;
                    changed = true;
                }
                if (changed) list.setLayoutParams(mlp);
            }
            if (list.getParent() instanceof ViewGroup parent && parent.getHeight() > 0 && parent.getWidth() > 0) {
                if (list.getTop() != 0 || list.getBottom() != parent.getHeight()) {
                    list.measure(
                        View.MeasureSpec.makeMeasureSpec(parent.getWidth(), View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(parent.getHeight(), View.MeasureSpec.EXACTLY));
                    list.layout(0, 0, parent.getWidth(), parent.getHeight());
                }
            }
            int pinExtra = pinBannerView != null && pinBannerView.isShown() && pinBannerView.getHeight() > 0
                ? pinBannerView.getHeight() : 0;
            int docsExtra = myDocsTabView != null && myDocsTabView.isShown() && myDocsTabView.getHeight() > 0
                ? myDocsTabView.getHeight() : 0;
            int minTop = header != null && header.getHeight() > 0
                ? header.getHeight() + pinExtra + docsExtra + ZenLiquidGlass.dp(context, 4) : list.getPaddingTop();
            // Keep bottom padding rock-solid constant (single-line composer height) so pressing Send
            // never re-pads chatlinelist and never bounces/jolts messages upward.
            int stableBottom = ZenLiquidGlass.dp(context, MessageProfileHeader.AVATAR_SIZE_DP + 18);
            int desiredTop = Math.max(list.getPaddingTop(), minTop);
            if (list.getPaddingTop() != desiredTop || list.getPaddingBottom() != stableBottom) {
                list.setPadding(
                    list.getPaddingLeft(),
                    desiredTop,
                    list.getPaddingRight(),
                    stableBottom);
            }
        }

        private View mountGradientBehind(View target) {
            if (!(target.getParent() instanceof ViewGroup parent)) return null;
            ViewGroup host = findOverlayParent(target);
            if (host == null) return null;
            View grad = ZenLiquidGlass.createTopBlueGradient(context);
            int index = host == parent ? Math.max(0, parent.indexOfChild(target)) : 0;
            if (host instanceof FrameLayout) {
                host.addView(grad, index, new FrameLayout.LayoutParams(0, 0));
            } else {
                host.addView(grad, index, new ViewGroup.LayoutParams(0, 0));
            }
            return grad;
        }

        private LiquidGlassView mountBehind(View target, View backdrop, float cornerDp, boolean allowPress) {
            if (!(target.getParent() instanceof ViewGroup parent)) return null;
            // Only mount directly inside a FrameLayout/RelativeLayout/overlay parent where sibling overlap works.
            ViewGroup host = findOverlayParent(target);
            if (host == null) return null;
            LiquidGlassView glass = ZenLiquidGlass.createSurface(context, backdrop, cornerDp, allowPress);
            glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            int index = host == parent ? Math.max(0, parent.indexOfChild(target)) : 0;
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(0, 0);
            if (host instanceof FrameLayout) {
                host.addView(glass, index, params);
            } else {
                host.addView(glass, index, new ViewGroup.LayoutParams(0, 0));
            }
            return glass;
        }

        private ViewGroup findOverlayParent(View target) {
            for (android.view.ViewParent p = target.getParent(); p instanceof ViewGroup vg; p = p.getParent()) {
                if (vg instanceof FrameLayout || vg instanceof android.widget.RelativeLayout) {
                    return vg;
                }
                if (vg == root) return vg;
            }
            return root instanceof ViewGroup vg ? vg : null;
        }

        private View mountOnlineDot(View header) {
            if (!(header.getParent() instanceof ViewGroup)) return null;
            ViewGroup host = findOverlayParent(header);
            if (host == null) return null;
            int size = ZenLiquidGlass.dp(context, 14);
            View dot = new View(context) {
                private final android.graphics.Paint haloPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                private final android.graphics.Paint corePaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

                @Override
                protected void onDraw(android.graphics.Canvas canvas) {
                    float cx = getWidth() * 0.5f;
                    float cy = getHeight() * 0.5f;
                    float r = Math.min(cx, cy);
                    if (r <= 0.5f) return;
                    haloPaint.setShader(new android.graphics.RadialGradient(
                        cx, cy, r,
                        new int[] { 0x9934F57A, 0x3322E568, 0x0022E568 },
                        new float[] { 0.35f, 0.72f, 1f },
                        android.graphics.Shader.TileMode.CLAMP));
                    canvas.drawCircle(cx, cy, r, haloPaint);
                    corePaint.setColor(0xFF28E86E);
                    canvas.drawCircle(cx, cy, r * 0.48f, corePaint);
                }
            };
            dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            dot.setClickable(false);
            dot.setVisibility(View.GONE);
            if (host instanceof FrameLayout) {
                host.addView(dot, new FrameLayout.LayoutParams(size, size));
            } else {
                host.addView(dot, new ViewGroup.LayoutParams(size, size));
            }
            return dot;
        }

        /** One-shot dump of chat view ids related to the photo picker, to find the drawer that must hide the composer. */
        private static boolean pickerDumped;

        private static void dumpPickerCandidates(View root) {
            if (pickerDumped || root == null) return;
            pickerDumped = true;
            StringBuilder out = new StringBuilder();
            collectPickerIds(root, out, 0);
            android.util.Log.i("ZenPicker", out.toString());
        }

        private static void collectPickerIds(View view, StringBuilder out, int depth) {
            if (view == null || depth > 14) return;
            int id = view.getId();
            if (id != View.NO_ID) {
                String name;
                try {
                    name = view.getResources().getResourceEntryName(id);
                } catch (RuntimeException failure) {
                    name = "";
                }
                String lower = name.toLowerCase(java.util.Locale.ROOT);
                if (lower.contains("picker") || lower.contains("gallery") || lower.contains("photo")
                        || lower.contains("attach") || lower.contains("drawer") || lower.contains("panel")) {
                    out.append(name).append('=').append(view.getClass().getSimpleName())
                        .append(":h").append(view.getHeight())
                        .append(":vis").append(view.getVisibility())
                        .append(" | ");
                }
            }
            if (view instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) collectPickerIds(group.getChildAt(i), out, depth + 1);
            }
        }

        private static boolean hasShownText(View view, String needle, int depth) {
            if (view == null || depth > 16 || !view.isShown()) return false;
            if (view instanceof android.widget.TextView text && text.getText() != null
                    && text.getText().toString().toLowerCase(java.util.Locale.ROOT).contains(needle)) {
                return true;
            }
            if (view instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (hasShownText(group.getChildAt(i), needle, depth + 1)) return true;
                }
            }
            return false;
        }

        private void syncOnlineDot(View header) {
            if (onlineDot == null || !(onlineDot.getParent() instanceof ViewGroup host)) return;
            View subView = find(header, "actionbar_txtSubTitle");
            boolean showDot = false;
            if (subView instanceof TextView tv) {
                CharSequence raw = tv.getText();
                String text = raw == null ? "" : raw.toString().trim().toLowerCase(java.util.Locale.ROOT);
                if (!text.isEmpty() && (text.contains("truy cập") || text.contains("hoạt động") || text.contains("online"))) {
                    if (tv.getVisibility() != View.GONE) tv.setVisibility(View.GONE);
                    showDot = true;
                }
            }
            if (!showDot || !header.isShown()) {
                if (onlineDotVisible) {
                    onlineDotVisible = false;
                    onlineDot.animate().cancel();
                    if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
                        onlineDot.animate()
                            .alpha(0f)
                            .scaleX(0.35f)
                            .scaleY(0.35f)
                            .setDuration(150L)
                            .withEndAction(() -> hide(onlineDot))
                            .start();
                    } else {
                        hide(onlineDot);
                    }
                } else {
                    hide(onlineDot);
                }
                return;
            }
            View avatar = findAvatarAnchor(header);
            if (avatar == null || !avatar.isShown() || avatar.getWidth() <= 0 || avatar.getHeight() <= 0) {
                onlineDotVisible = false;
                hide(onlineDot);
                return;
            }
            host.getLocationInWindow(rootLoc);
            avatar.getLocationInWindow(targetLoc);
            int size = ZenLiquidGlass.dp(context, 14);
            int avatarRight = (targetLoc[0] - rootLoc[0]) + avatar.getWidth();
            int avatarTop = targetLoc[1] - rootLoc[1];
            int dotX = avatarRight - size + ZenLiquidGlass.dp(context, 1);
            int dotY = avatarTop - ZenLiquidGlass.dp(context, 2);
            placeRaw(onlineDot, dotX, dotY, size, size);
            float z = Math.max(header.getElevation() + 4f, ZenLiquidGlass.dpf(context, 8f));
            if (onlineDot.getElevation() < z) onlineDot.setElevation(z);
            if (!onlineDotVisible) {
                onlineDotVisible = true;
                onlineDot.animate().cancel();
                if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
                    onlineDot.setAlpha(0f);
                    onlineDot.setScaleX(0.35f);
                    onlineDot.setScaleY(0.35f);
                    onlineDot.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(220L)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(1.6f))
                        .start();
                } else {
                    onlineDot.setAlpha(1f);
                    onlineDot.setScaleX(1f);
                    onlineDot.setScaleY(1f);
                }
            }
        }

        private View findAvatarAnchor(View header) {
            View avatar = findAvatarByClass(header);
            if (avatar != null && avatar.isShown() && avatar.getWidth() > 0) return avatar;
            return find(header, "actionbar_btn_leading");
        }

        private static View findAvatarByClass(View view) {
            if (view == null) return null;
            String cls = view.getClass().getSimpleName();
            if (cls.contains("Avatar") && view.isShown() && view.getWidth() > 0) return view;
            if (view instanceof ViewGroup vg) {
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View found = findAvatarByClass(vg.getChildAt(i));
                    if (found != null) return found;
                }
            }
            return null;
        }

        private void syncSplitPinBanner(View pin, int insetH, int pillH) {
            if (pinGlass == null || !(pinGlass.getParent() instanceof ViewGroup host)) return;
            if (!pin.isShown() || pin.getWidth() <= 0 || pin.getHeight() <= 0) {
                hide(pinGlass);
                hide(pinExpandGlass);
                hide(myDocsTabGlass);
                hide(quoteGlass);
                hide(quoteCloseGlass);
                return;
            }
            host.getLocationInWindow(rootLoc);
            pin.getLocationInWindow(targetLoc);
            int pinLeft = targetLoc[0] - rootLoc[0];
            int pinTop = targetLoc[1] - rootLoc[1];
            int left = pinLeft + insetH;
            int rightEdge = pinLeft + pin.getWidth() - insetH;

            boolean expanded = pin.getHeight() > ZenLiquidGlass.dp(context, 72);
            int barH = expanded ? Math.max(pillH, pin.getHeight() - ZenLiquidGlass.dp(context, 6)) : pillH;
            int barTop = expanded
                ? pinTop + ZenLiquidGlass.dp(context, 3)
                : pinTop + (pin.getHeight() - pillH) / 2;

            View expandBtn = findPinRightControl(pin);
            int expandW = pillH;
            if (expandBtn != null && expandBtn.isShown() && expandBtn.getWidth() > 0) {
                if (expandBtn.getBackground() != null) expandBtn.setBackground(null);
                if (expandBtn instanceof ViewGroup evg) {
                    for (int i = 0; i < evg.getChildCount(); i++) {
                        View c = evg.getChildAt(i);
                        if (c.getBackground() != null) c.setBackground(null);
                    }
                }
                expandW = Math.max(pillH, expandBtn.getWidth() + ZenLiquidGlass.dp(context, 12));
            }
            int expandX = rightEdge - expandW;
            int mainRight = rightEdge;
            if (pinExpandGlass != null) {
                placeGlass(pinExpandGlass, expandX, barTop, expandW, pillH, pin);
                if (expandBtn != null && expandBtn.isShown() && expandBtn.getWidth() > 0) {
                    expandBtn.getLocationInWindow(targetLoc);
                    float baseCx = (targetLoc[0] - rootLoc[0]) - expandBtn.getTranslationX() + expandBtn.getWidth() / 2f;
                    float shiftX = (expandX + expandW / 2f) - baseCx;
                    if (Math.abs(expandBtn.getTranslationX() - shiftX) > 0.5f) {
                        expandBtn.setTranslationX(shiftX);
                    }
                }
                mainRight = expandX - ZenLiquidGlass.dp(context, 6);
            }

            View leadingIcon = findPinEdgeIcon(pin, true);
            if (leadingIcon != null && leadingIcon != expandBtn) {
                float shift = ZenLiquidGlass.dp(context, 13);
                if (Math.abs(leadingIcon.getTranslationX() - shift) > 0.5f) {
                    leadingIcon.setTranslationX(shift);
                }
            }

            float targetRadius = ZenLiquidGlass.dpf(context, expanded ? 22f : ZenLiquidGlass.CAPSULE_RADIUS_DP);
            int pinW = Math.max(0, mainRight - left);
            if (targetPinH < 0 || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
                targetPinH = barH;
                currentPinH = barH;
                currentPinRadius = targetRadius;
            } else if (Math.abs(targetPinH - barH) > 2) {
                int startH = currentPinH > 0 ? currentPinH : barH;
                float startR = currentPinRadius > 0f ? currentPinRadius : targetRadius;
                targetPinH = barH;
                if (pinHeightAnim != null) pinHeightAnim.cancel();
                final int animLeft = left;
                final int animTop = barTop;
                final int animW = pinW;
                final View animPin = pin;
                pinHeightAnim = android.animation.ValueAnimator.ofFloat(0f, 1f);
                pinHeightAnim.setDuration(210L);
                pinHeightAnim.setInterpolator(new android.view.animation.DecelerateInterpolator(2.2f));
                pinHeightAnim.addUpdateListener(va -> {
                    float f = (float) va.getAnimatedValue();
                    currentPinH = Math.round(startH + (barH - startH) * f);
                    currentPinRadius = startR + (targetRadius - startR) * f;
                    pinGlass.setCornerRadius(currentPinRadius);
                    placeGlass(pinGlass, animLeft, animTop, animW, currentPinH, animPin);
                });
                pinHeightAnim.start();
            }
            int drawH = (pinHeightAnim != null && pinHeightAnim.isRunning() && currentPinH > 0) ? currentPinH : barH;
            float drawR = (pinHeightAnim != null && pinHeightAnim.isRunning() && currentPinRadius > 0f) ? currentPinRadius : targetRadius;
            pinGlass.setCornerRadius(drawR);
            placeGlass(pinGlass, left, barTop, pinW, drawH, pin);
        }

        private void syncMyDocsTabPill(View tabBar, int insetH) {
            if (myDocsTabGlass == null || !(myDocsTabGlass.getParent() instanceof ViewGroup host)) return;
            if (!tabBar.isShown() || tabBar.getWidth() <= 0 || tabBar.getHeight() <= 0) {
                hide(myDocsTabGlass);
                return;
            }
            host.getLocationInWindow(rootLoc);
            tabBar.getLocationInWindow(targetLoc);
            int barLeft = (targetLoc[0] - rootLoc[0]) + insetH;
            int barW = Math.max(0, tabBar.getWidth() - 2 * insetH);
            int pillH = Math.min(ZenLiquidGlass.dp(context, 40), Math.max(ZenLiquidGlass.dp(context, 34), tabBar.getHeight() - ZenLiquidGlass.dp(context, 4)));
            int barTop = (targetLoc[1] - rootLoc[1]) + (tabBar.getHeight() - pillH) / 2;
            placeGlass(myDocsTabGlass, barLeft, barTop, barW, pillH, tabBar);
            styleMyDocsTabs(tabBar, darkMode);
        }

        private void styleMyDocsTabs(View tabBar, boolean dark) {
            int maxUnderlineH = ZenLiquidGlass.dp(context, 4);
            int minUnderlineW = ZenLiquidGlass.dp(context, 12);
            int activeTextColor = dark ? 0xFF5CB3FF : 0xFF0068FF;
            int inactiveTextColor = ZaloUi.secondaryText(dark);
            java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
            queue.add(tabBar);
            while (!queue.isEmpty()) {
                View v = queue.poll();
                if (v == null || v instanceof LiquidGlassView) continue;
                // Hide Zalo's native bottom underline indicator.
                if (v != tabBar && !(v instanceof TextView) && !(v instanceof ImageView)
                        && v.getHeight() > 0 && v.getHeight() <= maxUnderlineH
                        && v.getWidth() >= minUnderlineW) {
                    if (v.getVisibility() == View.VISIBLE) v.setVisibility(View.INVISIBLE);
                    continue;
                }
                if (v instanceof TextView tv) {
                    CharSequence cs = tv.getText();
                    if (cs != null) {
                        String trimmed = cs.toString().trim();
                        if ("bộ sưu tập".equalsIgnoreCase(trimmed)) {
                            tv.setText("BST");
                        }
                    }
                    boolean selected = tv.isSelected()
                        || (tv.getParent() instanceof View p && p != tabBar && p.isSelected());
                    View pillHost = (tv.getParent() instanceof ViewGroup p && p != tabBar && p.getChildCount() <= 2)
                        ? p : tv;
                    if (selected) {
                        if (!(pillHost.getBackground() instanceof android.graphics.drawable.GradientDrawable gd
                                && Integer.valueOf(dark ? 1 : 0).equals(pillHost.getTag(0x7e0f0565)))) {
                            android.graphics.drawable.GradientDrawable glow = new android.graphics.drawable.GradientDrawable();
                            glow.setColor(dark ? 0x423D8BFF : 0x2A0068FF);
                            glow.setCornerRadius(ZenLiquidGlass.dpf(context, ZenLiquidGlass.CAPSULE_RADIUS_DP));
                            glow.setStroke(Math.max(1, ZenLiquidGlass.dp(context, 1)),
                                dark ? 0x5560B5FF : 0x420068FF);
                            pillHost.setBackground(glow);
                            pillHost.setTag(0x7e0f0565, dark ? 1 : 0);
                        }
                        if (tv.getCurrentTextColor() != activeTextColor) tv.setTextColor(activeTextColor);
                    } else {
                        if (pillHost.getTag(0x7e0f0565) != null) {
                            pillHost.setBackground(null);
                            pillHost.setTag(0x7e0f0565, null);
                        }
                        if (tv.getCurrentTextColor() != inactiveTextColor) tv.setTextColor(inactiveTextColor);
                    }
                    continue;
                }
                if (v instanceof ViewGroup vg) {
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        queue.add(vg.getChildAt(i));
                    }
                }
            }
        }

        private View findMyDocsTabBar(View rootView, View header, View composer, View list, View pin) {
            if (rootView == null || rootView.getWidth() <= 0) return null;
            int minW = Math.round(rootView.getWidth() * 0.55f);
            int minH = ZenLiquidGlass.dp(context, 28);
            int maxH = ZenLiquidGlass.dp(context, 68);
            java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
            queue.add(rootView);
            while (!queue.isEmpty()) {
                View v = queue.poll();
                if (v == null || v == header || v == composer || v == list || v == pin
                        || v instanceof LiquidGlassView || !v.isShown()) {
                    continue;
                }
                if (v instanceof ViewGroup vg && v != rootView) {
                    int w = v.getWidth();
                    int h = v.getHeight();
                    if (w >= minW && h >= minH && h <= maxH && countMyDocsFilterLabels(vg) >= 2) {
                        return v;
                    }
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        queue.add(vg.getChildAt(i));
                    }
                } else if (v instanceof ViewGroup vg) {
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        queue.add(vg.getChildAt(i));
                    }
                }
            }
            return null;
        }

        private static int countMyDocsFilterLabels(ViewGroup group) {
            int matches = 0;
            java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
            queue.add(group);
            while (!queue.isEmpty()) {
                View v = queue.poll();
                if (v == null || !v.isShown()) continue;
                if (v instanceof TextView tv) {
                    CharSequence cs = tv.getText();
                    if (cs != null) {
                        String t = cs.toString().trim().toLowerCase(java.util.Locale.ROOT);
                        if (t.equals("tất cả") || t.equals("ảnh") || t.equals("file")
                                || t.equals("link") || t.equals("video") || t.equals("văn bản")
                                || t.equals("tệp") || t.equals("all") || t.equals("photos")
                                || t.equals("files") || t.equals("links")) {
                            matches++;
                            if (matches >= 2) return matches;
                        }
                    }
                } else if (v instanceof ViewGroup vg) {
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        queue.add(vg.getChildAt(i));
                    }
                }
            }
            return matches;
        }

        private View findPinEdgeIcon(View pin, boolean leftSide) {
            int maxW = ZenLiquidGlass.dp(context, 64);
            int[] loc = new int[2];
            View best = null;
            int bestEdge = leftSide ? Integer.MAX_VALUE : Integer.MIN_VALUE;
            java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
            queue.add(pin);
            while (!queue.isEmpty()) {
                View v = queue.poll();
                if (!v.isShown()) continue;
                boolean isIcon = (v instanceof ImageView || v.getClass().getSimpleName().contains("Button"))
                    && v.getWidth() > 0 && v.getWidth() <= maxW && v.getHeight() > 0 && v.getHeight() <= maxW;
                if (isIcon) {
                    v.getLocationInWindow(loc);
                    int x = loc[0];
                    if (leftSide ? (x < bestEdge) : (x > bestEdge)) {
                        bestEdge = x;
                        best = v;
                    }
                    continue;
                }
                if (v instanceof ViewGroup vg) {
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        queue.add(vg.getChildAt(i));
                    }
                }
            }
            return best;
        }

        /** Finds the rightmost expand/count control (dropdown chevron or "+1/+2" chip) inside PinTopicBanner. */
        private View findPinRightControl(View pin) {
            View icon = findPinEdgeIcon(pin, false);
            if (icon != null && icon.getParent() instanceof ViewGroup parent && parent != pin
                    && parent.getWidth() > 0 && parent.getWidth() <= ZenLiquidGlass.dp(context, 104)) {
                return parent;
            }
            return icon;
        }

        private void swapVoiceAndEmoji(View composer) {
            if (composerSwapped) return;
            View emojiBtn = find(composer, "new_chat_input_btn_chat_emoji");
            View voiceBtn = find(composer, "new_chat_input_btn_show_voice");
            if (emojiBtn == null || voiceBtn == null) return;
            if (!(emojiBtn.getParent() instanceof ViewGroup leftSlot)) return;
            if (!(voiceBtn.getParent() instanceof ViewGroup rightSlot)) return;
            if (leftSlot == rightSlot) {
                composerSwapped = true;
                return;
            }
            View inputRow = (composer instanceof ViewGroup cg && cg.getChildCount() > 0) ? cg.getChildAt(0) : null;
            if (!(inputRow instanceof ViewGroup rowGroup)) return;

            int emojiIndex = leftSlot.indexOfChild(emojiBtn);
            ViewGroup.LayoutParams emojiLp = emojiBtn.getLayoutParams();
            rightSlot.removeView(voiceBtn);
            leftSlot.removeView(emojiBtn);

            if (emojiLp != null) {
                leftSlot.addView(voiceBtn, Math.max(0, emojiIndex), emojiLp);
            } else {
                leftSlot.addView(voiceBtn, Math.max(0, emojiIndex));
            }
            voiceBtn.setVisibility(View.VISIBLE);
            voiceBtn.setPadding(0, 0, 0, 0);
            voiceBtn.setScaleX(1f);
            voiceBtn.setScaleY(1f);
            if (voiceBtn instanceof ImageView iv) {
                iv.setScaleType(ImageView.ScaleType.CENTER);
                iv.setImageTintList(null);
                iv.clearColorFilter();
                int micColor = darkMode ? 0xFFD0D7E2 : 0xFF5F6B7A;
                iv.setImageDrawable(new CleanMicDrawable(context, micColor));
            }

            int btnSize = ZenLiquidGlass.dp(context, 38);
            FrameLayout.LayoutParams insideLp = new FrameLayout.LayoutParams(
                btnSize, btnSize, android.view.Gravity.BOTTOM | android.view.Gravity.START);
            if (rowGroup instanceof FrameLayout) {
                rowGroup.addView(emojiBtn, insideLp);
            } else {
                rowGroup.addView(emojiBtn, new ViewGroup.LayoutParams(btnSize, btnSize));
            }
            emojiBtn.setVisibility(View.VISIBLE);

            android.widget.EditText edit = findEditText(rowGroup);
            if (edit != null) {
                int minPadStart = ZenLiquidGlass.dp(context, 42);
                if (edit.getPaddingStart() < minPadStart) {
                    edit.setPaddingRelative(minPadStart, edit.getPaddingTop(), edit.getPaddingEnd(), edit.getPaddingBottom());
                }
            }
            composerSwapped = true;
        }

        private void tintHeaderReadability(View header, boolean dark) {
            int fg = ZaloUi.primaryText(context, dark);
            int sub = ZaloUi.secondaryText(dark);
            int iconGray = dark ? 0xFFD0D7E2 : 0xFF5F6B7A;
            tintHeaderChildren(header, fg, sub, iconGray);
        }

        private void syncHeaderPill(LiquidGlassView glass, View target, int insetH, int pillH) {
            if (!(glass.getParent() instanceof ViewGroup host)) return;
            if (!target.isShown() || target.getWidth() <= 0 || target.getHeight() <= 0) {
                hide(glass);
                hide(menuGlass);
                hide(topGradient);
                return;
            }
            host.getLocationInWindow(rootLoc);
            target.getLocationInWindow(targetLoc);
            int padTop = target.getPaddingTop();
            int contentCenterY = (targetLoc[1] - rootLoc[1]) + padTop + Math.max(0, target.getHeight() - padTop) / 2;
            int targetLeft = targetLoc[0] - rootLoc[0];
            int left = targetLeft + insetH;
            View avatar = findAvatarAnchor(target);
            if (avatar != null && avatar.isShown() && avatar.getWidth() > 0) {
                avatar.getLocationInWindow(targetLoc);
                int avatarLeft = targetLoc[0] - rootLoc[0];
                left = Math.max(targetLeft + ZenLiquidGlass.dp(context, 4), avatarLeft);
            }
            int rightEdge = targetLeft + target.getWidth() - insetH;
            int pillTop = contentCenterY - pillH / 2;

            View outerMenuBtn = findOutermostHeaderButton(target);
            int mainRight = rightEdge;
            if (outerMenuBtn != null && menuGlass != null) {
                int circleSize = pillH;
                int menuX = rightEdge - circleSize;
                placeGlass(menuGlass, menuX, pillTop, circleSize, circleSize, target);
                outerMenuBtn.getLocationInWindow(targetLoc);
                float baseCx = (targetLoc[0] - rootLoc[0]) - outerMenuBtn.getTranslationX() + outerMenuBtn.getWidth() / 2f;
                float shiftX = (menuX + circleSize / 2f) - baseCx;
                if (Math.abs(outerMenuBtn.getTranslationX() - shiftX) > 0.5f) {
                    outerMenuBtn.setTranslationX(shiftX);
                }
                mainRight = menuX - ZenLiquidGlass.dp(context, 6);
            } else {
                hide(menuGlass);
            }

            placeGlassStable(glass, left, pillTop, Math.max(0, mainRight - left), pillH, target);
            if (topGradient != null) {
                placeRaw(topGradient, targetLeft, 0, target.getWidth(), Math.max(0, pillTop + pillH));
            }
        }

        private void placeGlassStable(LiquidGlassView glass, int left, int top, int width, int height, View target) {
            if (glass == null) return;
            if (width <= 0 || height <= 0) {
                hide(glass);
                return;
            }
            if (glass.getVisibility() != View.VISIBLE) glass.setVisibility(View.VISIBLE);
            ViewGroup.LayoutParams lp = glass.getLayoutParams();
            if (Math.abs(lp.width - width) >= 2 || Math.abs(lp.height - height) >= 2) {
                lp.width = width;
                lp.height = height;
                glass.setLayoutParams(lp);
            }
            if (Math.abs(glass.getX() - left) >= 1f) glass.setX(left);
            if (Math.abs(glass.getY() - top) >= 1f) glass.setY(top);
            float minZ = glass.getElevation() + 1f;
            if (target != null && target.getElevation() < minZ) target.setElevation(minZ);
        }

        private View findOutermostHeaderButton(View header) {
            View trailing = find(header, "actionbar_trailing_container");
            if (trailing instanceof ViewGroup vg) {
                for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                    View child = vg.getChildAt(i);
                    if (child.isShown() && child.getWidth() > 0) return child;
                }
            }
            return null;
        }

        private void placeRaw(View view, int left, int top, int width, int height) {
            if (view == null || width <= 0 || height <= 0) {
                hide(view);
                return;
            }
            if (view.getVisibility() != View.VISIBLE) view.setVisibility(View.VISIBLE);
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp.width != width || lp.height != height) {
                lp.width = width;
                lp.height = height;
                view.setLayoutParams(lp);
            }
            if (view.getX() != left) view.setX(left);
            if (view.getY() != top) view.setY(top);
        }

        private void compactHeaderActions(View header) {
            View trailing = find(header, "actionbar_trailing_container");
            if (trailing instanceof ViewGroup vg) {
                int btnW = ZenLiquidGlass.dp(context, 34);
                int btnPad = ZenLiquidGlass.dp(context, 2);
                int lastVisible = -1;
                for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                    if (vg.getChildAt(i).isShown()) {
                        lastVisible = i;
                        break;
                    }
                }
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View item = vg.getChildAt(i);
                    if (!item.isShown()) continue;
                    ViewGroup.LayoutParams lp = item.getLayoutParams();
                    int desiredW = i == lastVisible ? ZenLiquidGlass.dp(context, 42) : btnW;
                    if (lp != null && lp.width != desiredW) {
                        lp.width = desiredW;
                        item.setLayoutParams(lp);
                    }
                    if (item.getPaddingLeft() > btnPad || item.getPaddingRight() > btnPad) {
                        item.setPadding(btnPad, item.getPaddingTop(), btnPad, item.getPaddingBottom());
                    }
                }
                int gapShift = -ZenLiquidGlass.dp(context, 8);
                for (int i = 0; i < lastVisible; i++) {
                    View item = vg.getChildAt(i);
                    if (item.isShown() && item.getTranslationX() != gapShift) {
                        item.setTranslationX(gapShift);
                    }
                }
            }
        }

        /** Lines that actually hold characters; empty reserved lines are ignored. */
        private static int usedTextLines(android.widget.EditText edit) {
            if (edit == null) return 1;
            android.text.Layout layout = edit.getLayout();
            if (layout == null) return Math.max(1, edit.getLineCount());
            int used = 0;
            for (int i = 0; i < layout.getLineCount(); i++) {
                if (layout.getLineEnd(i) > layout.getLineStart(i)) used++;
            }
            return Math.max(1, used);
        }

        private void syncSplitComposer(View composer, int insetH, int pillH) {
            if (!(composerGlass.getParent() instanceof ViewGroup host)) return;
            if (!composer.isShown() || composer.getWidth() <= 0 || composer.getHeight() <= 0) {
                hide(emojiGlass);
                hide(composerGlass);
                hide(sendGlass);
                return;
            }
            if (composer instanceof ViewGroup cg) {
                for (int i = 0; i < cg.getChildCount(); i++) {
                    View ch = cg.getChildAt(i);
                    if (!(ch instanceof ViewGroup) && ch.getHeight() > 0 && ch.getHeight() <= ZenLiquidGlass.dp(context, 2)) {
                        if (ch.getVisibility() == View.VISIBLE) ch.setVisibility(View.INVISIBLE);
                    }
                }
            }

            host.getLocationInWindow(rootLoc);
            View inputRow = (composer instanceof ViewGroup cg && cg.getChildCount() > 0 && cg.getChildAt(0).isShown())
                ? cg.getChildAt(0) : composer;
            inputRow.getLocationInWindow(targetLoc);
            int rowLeft = targetLoc[0] - rootLoc[0];
            int rowTop = targetLoc[1] - rootLoc[1];
            int rowRight = rowLeft + inputRow.getWidth();
            int rowBottom = rowTop + inputRow.getHeight();

            View leftBtn = find(composer, "new_chat_input_btn_show_voice");
            if (leftBtn == null || !leftBtn.isShown()) {
                leftBtn = find(composer, "new_chat_input_btn_chat_emoji");
            }
            if (leftBtn == null || !leftBtn.isShown()) {
                android.widget.EditText edit = findEditText(inputRow);
                leftBtn = edit != null ? findEdgeButton(inputRow, edit, true) : null;
            }
            View sendBtn = find(composer, "new_chat_input_btn_chat_send");
            if (sendBtn instanceof ImageView siv && !(siv.getDrawable() instanceof CleanSendDrawable)) {
                siv.setPadding(0, 0, 0, 0);
                siv.setScaleType(ImageView.ScaleType.CENTER);
                siv.setImageTintList(null);
                siv.clearColorFilter();
                siv.setImageDrawable(new CleanSendDrawable(context, darkMode ? 0xFF4DA3FF : 0xFF0068FF));
                siv.setOnTouchListener((v, ev) -> {
                    if (ev.getActionMasked() == android.view.MotionEvent.ACTION_UP
                            && ev.getX() >= 0 && ev.getX() <= v.getWidth()
                            && ev.getY() >= 0 && ev.getY() <= v.getHeight()) {
                        triggerSendSparkle(host);
                    }
                    return false;
                });
            }
            View galleryBtn = find(composer, "new_chat_input_btn_show_gallery");
            boolean sendVisible = sendBtn != null && sendBtn.isShown();
            View rightBtn = sendVisible ? sendBtn : (galleryBtn != null && galleryBtn.isShown() ? galleryBtn : null);
            if (rightBtn == null) {
                android.widget.EditText edit = findEditText(inputRow);
                rightBtn = edit != null ? findEdgeButton(inputRow, edit, false) : null;
            }

            int gap = ZenLiquidGlass.dp(context, 6);
            int anchorBottom = rowBottom - ZenLiquidGlass.dp(context, 2);
            int anchorCenterY = anchorBottom - pillH / 2;
            if (leftBtn != null && leftBtn.isShown() && leftBtn.getHeight() > 0) {
                leftBtn.getLocationInWindow(targetLoc);
                anchorCenterY = (targetLoc[1] - rootLoc[1]) + leftBtn.getHeight() / 2;
                anchorBottom = anchorCenterY + pillH / 2;
            }
            int circleTop = anchorCenterY - pillH / 2;

            // Lock all 3 composer regions to fixed horizontal bounds so typing never stretches the center pill.
            int leftCircleX = rowLeft + insetH;
            int rightCircleX = rowRight - insetH - pillH;
            int centerLeft = leftCircleX + pillH + gap;
            int centerRight = rightCircleX - gap;

            if (leftBtn != null && leftBtn.isShown() && leftBtn.getWidth() > 0) {
                placeGlass(emojiGlass, leftCircleX, circleTop, pillH, pillH, composer);
                centerButtonInCircle(leftBtn, leftCircleX, pillH);
            } else {
                hide(emojiGlass);
                centerLeft = rowLeft + insetH;
            }

            placeGlass(sendGlass, rightCircleX, circleTop, pillH, pillH, composer);
            if (rightBtn != null && rightBtn.isShown() && rightBtn.getWidth() > 0) {
                centerButtonInCircle(rightBtn, rightCircleX, pillH);
            }

            if (lastSendVisible == null) {
                lastSendVisible = sendVisible;
                if (sendVisible && sendBtn != null) {
                    sendBtn.setScaleX(SEND_ICON_SCALE);
                    sendBtn.setScaleY(SEND_ICON_SCALE);
                }
            } else if (lastSendVisible != sendVisible) {
                lastSendVisible = sendVisible;
                // Immediately clear any bottom bar background Zalo reveals when typing starts on Fold.
                clearBackgroundChain(composer, 5);
                if (composer.getBackground() != null) composer.setBackground(null);
                if (composer.getParent() instanceof ViewGroup p && p != root) {
                    ZenLiquidGlass.clearOpaqueBackground(p);
                }
                animateRightMorph(sendVisible ? sendBtn : galleryBtn, sendVisible);
            } else if (sendVisible && sendBtn != null && !animatingRightMorph) {
                if (Math.abs(sendBtn.getScaleX() - SEND_ICON_SCALE) > 0.01f) {
                    sendBtn.setScaleX(SEND_ICON_SCALE);
                    sendBtn.setScaleY(SEND_ICON_SCALE);
                }
            }

            android.widget.EditText edit = findEditText(inputRow);
            if (edit != null && edit.getMaxLines() != 9) {
                edit.setMaxLines(9);
                int lh = Math.max(ZenLiquidGlass.dp(context, 20), edit.getLineHeight());
                edit.setMaxHeight(lh * 9 + edit.getPaddingTop() + edit.getPaddingBottom() + ZenLiquidGlass.dp(context, 4));
            }
            int editH = edit != null && edit.getHeight() > 0 ? edit.getHeight() : inputRow.getHeight();
            // Count only lines that actually hold characters: Zalo's composer EditText reserves a
            // second (empty) line, and the old getLineCount() check then forced the pill to two
            // lines with the text pushed to the top even for a one-line message.
            int lineCount = usedTextLines(edit);
            boolean singleLine = lineCount <= 1;
            int maxGlassH = Math.max(pillH, ZenLiquidGlass.dp(context, 220));
            if (edit != null && edit.getLineHeight() > 0) {
                maxGlassH = Math.max(pillH, edit.getLineHeight() * 9 + ZenLiquidGlass.dp(context, 18));
            }
            int centerH = singleLine ? pillH : Math.min(maxGlassH, Math.max(pillH, editH + ZenLiquidGlass.dp(context, 4)));
            float targetRadius = ZenLiquidGlass.dpf(context, singleLine ? ZenLiquidGlass.CAPSULE_RADIUS_DP : 22f);
            int centerW = Math.max(0, centerRight - centerLeft);

            if (edit != null) {
                int desiredGravity = singleLine
                    ? (android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START)
                    : (android.view.Gravity.TOP | android.view.Gravity.START);
                if (edit.getGravity() != desiredGravity) edit.setGravity(desiredGravity);
            }

            // Lock bottom edge strictly to circleTop + pillH so multi-line expansion ONLY grows upward without jitter.
            final int fixedBottom = circleTop + pillH;

            if (targetComposerH < 0 || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
                targetComposerH = centerH;
                currentComposerH = centerH;
                currentComposerRadius = targetRadius;
            } else if (Math.abs(targetComposerH - centerH) > 2) {
                int startH = currentComposerH > 0 ? currentComposerH : centerH;
                float startR = currentComposerRadius > 0f ? currentComposerRadius : targetRadius;
                targetComposerH = centerH;
                if (composerHeightAnim != null) composerHeightAnim.cancel();
                final int animLeft = centerLeft;
                final int animBottom = fixedBottom;
                final int animW = centerW;
                final View animComposer = composer;
                composerHeightAnim = android.animation.ValueAnimator.ofFloat(0f, 1f);
                composerHeightAnim.setDuration(160L);
                composerHeightAnim.setInterpolator(new android.view.animation.DecelerateInterpolator(2.0f));
                composerHeightAnim.addUpdateListener(va -> {
                    float f = (float) va.getAnimatedValue();
                    currentComposerH = Math.round(startH + (centerH - startH) * f);
                    currentComposerRadius = startR + (targetRadius - startR) * f;
                    composerGlass.setCornerRadius(currentComposerRadius);
                    placeGlass(composerGlass, animLeft, animBottom - currentComposerH, animW, currentComposerH, animComposer);
                });
                composerHeightAnim.start();
            }

            int drawH = (composerHeightAnim != null && composerHeightAnim.isRunning() && currentComposerH > 0) ? currentComposerH : centerH;
            float drawR = (composerHeightAnim != null && composerHeightAnim.isRunning() && currentComposerRadius > 0f) ? currentComposerRadius : targetRadius;
            int centerTop = fixedBottom - drawH;

            composerGlass.setCornerRadius(drawR);
            placeGlass(composerGlass, centerLeft, centerTop, centerW, drawH, composer);

            // Compact & push (...) and (Aa) snugly to the right inside composerGlass to maximize text space.
            int rightIconsReserved = ZenLiquidGlass.dp(context, 10);
            if (!sendVisible) {
                View attachBtn = find(composer, "new_chat_input_btn_attach");
                if (attachBtn != null && attachBtn.getParent() instanceof ViewGroup rightActions && rightActions.isShown()) {
                    int iconW = ZenLiquidGlass.dp(context, 32);
                    int cursorRightInHost = centerRight - ZenLiquidGlass.dp(context, 6);
                    int countInside = 0;
                    for (int i = rightActions.getChildCount() - 1; i >= 0; i--) {
                        View item = rightActions.getChildAt(i);
                        if (!item.isShown() || item == galleryBtn || item == sendBtn) continue;
                        ViewGroup.LayoutParams ilp = item.getLayoutParams();
                        if (ilp != null && ilp.width != iconW) {
                            ilp.width = iconW;
                            item.setLayoutParams(ilp);
                        }
                        item.getLocationInWindow(targetLoc);
                        float baseCx = (targetLoc[0] - rootLoc[0]) - item.getTranslationX() + item.getWidth() / 2f;
                        float targetCx = cursorRightInHost - iconW / 2f;
                        float sx = targetCx - baseCx;
                        if (Math.abs(item.getTranslationX() - sx) > 0.5f) item.setTranslationX(sx);
                        float baseCy = (targetLoc[1] - rootLoc[1]) - item.getTranslationY() + item.getHeight() / 2f;
                        float sy = anchorCenterY - baseCy;
                        if (Math.abs(item.getTranslationY() - sy) > 0.5f) item.setTranslationY(sy);
                        cursorRightInHost -= iconW + ZenLiquidGlass.dp(context, 2);
                        countInside++;
                    }
                    if (countInside > 0) {
                        rightIconsReserved = countInside * (iconW + ZenLiquidGlass.dp(context, 2)) + ZenLiquidGlass.dp(context, 10);
                    }
                }
            }

            if (composerSwapped) {
                View emojiBtn = find(composer, "new_chat_input_btn_chat_emoji");
                if (emojiBtn != null && emojiBtn.getParent() == inputRow && emojiBtn.getWidth() > 0) {
                    float targetX = (centerLeft - rowLeft) + ZenLiquidGlass.dp(context, 4);
                    float targetCenterY = singleLine ? (centerTop + drawH / 2f) : anchorCenterY;
                    float targetY = (targetCenterY - rowTop) - emojiBtn.getHeight() / 2f;
                    if (Math.abs(emojiBtn.getX() - targetX) > 0.5f) emojiBtn.setX(targetX);
                    if (Math.abs(emojiBtn.getY() - targetY) > 0.5f) emojiBtn.setY(targetY);
                    if (edit != null) {
                        int emojiRightInRow = Math.round(targetX) + emojiBtn.getWidth() + ZenLiquidGlass.dp(context, 6);
                        int neededPadStart = Math.max(ZenLiquidGlass.dp(context, 44), emojiRightInRow - edit.getLeft());
                        int allowedRightInRow = (centerRight - rowLeft) - rightIconsReserved;
                        int neededPadEnd = Math.max(ZenLiquidGlass.dp(context, 10), edit.getRight() - allowedRightInRow);
                        if (edit.getPaddingStart() != neededPadStart || edit.getPaddingEnd() != neededPadEnd) {
                            edit.setPaddingRelative(neededPadStart, edit.getPaddingTop(), neededPadEnd, edit.getPaddingBottom());
                        }
                    }
                }
            } else if (edit != null) {
                int allowedRightInRow = (centerRight - rowLeft) - rightIconsReserved;
                int neededPadEnd = Math.max(ZenLiquidGlass.dp(context, 10), edit.getRight() - allowedRightInRow);
                if (edit.getPaddingEnd() != neededPadEnd) {
                    edit.setPaddingRelative(edit.getPaddingStart(), edit.getPaddingTop(), neededPadEnd, edit.getPaddingBottom());
                }
            }
        }

        private void centerButtonInCircle(View button, int circleLeft, int circleSize) {
            button.getLocationInWindow(targetLoc);
            float baseCx = (targetLoc[0] - rootLoc[0]) - button.getTranslationX() + button.getWidth() / 2f;
            float shiftX = (circleLeft + circleSize / 2f) - baseCx;
            if (Math.abs(button.getTranslationX() - shiftX) > 0.5f) {
                button.setTranslationX(shiftX);
            }
        }

        private void triggerSendSparkle(ViewGroup host) {
            if (host == null || sendGlass == null || !android.animation.ValueAnimator.areAnimatorsEnabled()) return;
            float cx = sendGlass.getX() + sendGlass.getWidth() * 0.5f;
            float cy = sendGlass.getY() + sendGlass.getHeight() * 0.5f;
            float d = context.getResources().getDisplayMetrics().density;
            int half = Math.round(46f * d);
            SendSparkleDrawable fx = new SendSparkleDrawable(d, darkMode);
            fx.setBounds(Math.round(cx) - half, Math.round(cy) - half, Math.round(cx) + half, Math.round(cy) + half);
            host.getOverlay().add(fx);
            android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(420L);
            anim.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
            anim.addUpdateListener(va -> {
                fx.setProgress((float) va.getAnimatedValue());
                host.invalidate();
            });
            anim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator animation) {
                    host.getOverlay().remove(fx);
                }

                @Override public void onAnimationCancel(android.animation.Animator animation) {
                    host.getOverlay().remove(fx);
                }
            });
            anim.start();
        }

        private void bindComposerFullTapArea() {
            if (composerGlass == null) return;
            composerGlass.setClickable(true);
            composerGlass.setOnClickListener(v -> {
                if (composerView == null) return;
                android.widget.EditText edit = findEditText(composerView);
                if (edit != null) {
                    edit.requestFocus();
                    android.view.inputmethod.InputMethodManager imm =
                        (android.view.inputmethod.InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.showSoftInput(edit, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                }
            });
        }

        private void animateRightMorph(View incoming, boolean toSend) {
            float targetScale = toSend ? SEND_ICON_SCALE : 1f;
            if (incoming != null) {
                incoming.animate().cancel();
                animatingRightMorph = true;
                incoming.setAlpha(0f);
                incoming.setScaleX(toSend ? 0.65f : 0.70f);
                incoming.setScaleY(toSend ? 0.65f : 0.70f);
                incoming.setRotation(toSend ? -14f : 12f);
                incoming.animate()
                    .alpha(1f)
                    .scaleX(targetScale)
                    .scaleY(targetScale)
                    .rotation(0f)
                    .setDuration(320L)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(2.4f))
                    .withEndAction(() -> animatingRightMorph = false)
                    .start();
            }
            if (!toSend && composerView != null) {
                View attach = find(composerView, "new_chat_input_btn_attach");
                if (attach != null && attach.getParent() instanceof ViewGroup rightActions && rightActions.isShown()) {
                    rightActions.animate().cancel();
                    rightActions.setAlpha(0f);
                    rightActions.setTranslationX(ZenLiquidGlass.dp(context, 10));
                    rightActions.animate()
                        .alpha(1f)
                        .translationX(0f)
                        .setDuration(320L)
                        .setInterpolator(new android.view.animation.DecelerateInterpolator(2.4f))
                        .start();
                }
            }
            if (sendGlass != null && sendGlass.getVisibility() == View.VISIBLE) {
                sendGlass.animate().cancel();
                sendGlass.setScaleX(0.93f);
                sendGlass.setScaleY(0.93f);
                sendGlass.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(320L)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(2.0f))
                    .start();
            }
        }

        private void placeGlass(LiquidGlassView glass, int left, int top, int width, int height, View target) {
            if (glass == null) return;
            if (width <= 0 || height <= 0) {
                hide(glass);
                return;
            }
            if (glass.getVisibility() != View.VISIBLE) glass.setVisibility(View.VISIBLE);
            ViewGroup.LayoutParams lp = glass.getLayoutParams();
            if (lp.width != width || lp.height != height) {
                lp.width = width;
                lp.height = height;
                glass.setLayoutParams(lp);
            }
            if (glass.getX() != left) glass.setX(left);
            if (glass.getY() != top) glass.setY(top);
            if (target != null && glass.getParent() instanceof ViewGroup host) {
                View directChildInHost = directChildAncestor(host, target);
                float minZ = glass.getElevation() + 2f;
                if (directChildInHost != null && directChildInHost.getElevation() < minZ) {
                    directChildInHost.setElevation(minZ);
                }
                if (target.getElevation() < minZ) target.setElevation(minZ);
            }
        }

        private static View directChildAncestor(ViewGroup host, View desc) {
            for (View cur = desc; cur != null && cur != host; ) {
                android.view.ViewParent p = cur.getParent();
                if (p == host) return cur;
                cur = p instanceof View pv ? pv : null;
            }
            return null;
        }

        private static android.widget.EditText findEditText(View view) {
            if (view instanceof android.widget.EditText et && et.isShown()) return et;
            if (view instanceof ViewGroup vg) {
                for (int i = 0; i < vg.getChildCount(); i++) {
                    android.widget.EditText found = findEditText(vg.getChildAt(i));
                    if (found != null) return found;
                }
            }
            return null;
        }

        private View findEdgeButton(View rootView, View edit, boolean leftSide) {
            int[] editLoc = new int[2];
            int[] candLoc = new int[2];
            edit.getLocationInWindow(editLoc);
            int editLeft = editLoc[0];
            int editRight = editLeft + edit.getWidth();
            int maxW = ZenLiquidGlass.dp(context, 60);
            View best = null;
            int bestEdge = leftSide ? Integer.MAX_VALUE : Integer.MIN_VALUE;
            java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
            queue.add(rootView);
            while (!queue.isEmpty()) {
                View v = queue.poll();
                if (!v.isShown() || v == edit) continue;
                if (v instanceof ImageView && v.getWidth() > 0 && v.getWidth() <= maxW) {
                    v.getLocationInWindow(candLoc);
                    int x = candLoc[0];
                    if (leftSide && x + v.getWidth() <= editLeft + ZenLiquidGlass.dp(context, 8)) {
                        if (x < bestEdge) {
                            bestEdge = x;
                            best = v;
                        }
                    } else if (!leftSide && x >= editRight - ZenLiquidGlass.dp(context, 8)) {
                        if (x > bestEdge) {
                            bestEdge = x;
                            best = v;
                        }
                    }
                    continue;
                }
                if (v instanceof ViewGroup vg) {
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        queue.add(vg.getChildAt(i));
                    }
                }
            }
            return best;
        }

        private void tintHeaderChildren(View view, int fg, int sub, int iconColor) {
            if (view == null) return;
            String cls = view.getClass().getSimpleName();
            if (cls.contains("Avatar")) return;
            if (cls.contains("ChatViewActionBarButton") || cls.equals("Button")) {
                tintDrawableFields(view, iconColor);
            }
            if (view instanceof TextView tv) {
                int id = view.getId();
                String entry = id != View.NO_ID ? safeEntryName(view, id) : "";
                int target = entry.contains("subtitle") || entry.contains("status") ? sub : fg;
                if (tv.getCurrentTextColor() != target) tv.setTextColor(target);
                for (android.graphics.drawable.Drawable d : tv.getCompoundDrawablesRelative()) {
                    tintDrawable(d, iconColor);
                }
                for (android.graphics.drawable.Drawable d : tv.getCompoundDrawables()) {
                    tintDrawable(d, iconColor);
                }
            } else if (view instanceof ImageView iv) {
                if (!Integer.valueOf(iconColor).equals(iv.getTag(TINT_COLOR_TAG))) {
                    iv.setTag(TINT_COLOR_TAG, iconColor);
                    iv.setImageTintList(android.content.res.ColorStateList.valueOf(iconColor));
                    iv.setColorFilter(iconColor, PorterDuff.Mode.SRC_IN);
                    tintDrawable(iv.getDrawable(), iconColor);
                }
            } else if (view instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    tintHeaderChildren(group.getChildAt(i), fg, sub, iconColor);
                }
            }
        }

        private static void tintDrawable(android.graphics.drawable.Drawable d, int color) {
            if (d == null) return;
            d.mutate();
            d.setTint(color);
            d.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        }

        private static void tintDrawableFields(View view, int color) {
            if (Integer.valueOf(color).equals(view.getTag(TINT_COLOR_TAG))) return;
            boolean tinted = false;
            for (Class<?> c = view.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (!android.graphics.drawable.Drawable.class.isAssignableFrom(f.getType())) continue;
                    try {
                        f.setAccessible(true);
                        android.graphics.drawable.Drawable d = (android.graphics.drawable.Drawable) f.get(view);
                        if (d != null && d != view.getBackground()) {
                            tintDrawable(d, color);
                            tinted = true;
                        }
                    } catch (Throwable ignored) { }
                }
            }
            if (tinted) {
                view.setTag(TINT_COLOR_TAG, color);
                view.invalidate();
            }
        }

        private void attachComposerClearWatcher(android.widget.EditText edit, View composer) {
            if (Boolean.TRUE.equals(edit.getTag(COMPOSER_WATCHER_TAG))) return;
            edit.setTag(COMPOSER_WATCHER_TAG, Boolean.TRUE);
            // Zalo repaints an opaque background behind the composer as soon as it takes focus (tap, not just
            // typing), which killed the glass look. Clear it on focus change and while focused as well.
            edit.setOnFocusChangeListener((v, hasFocus) -> clearComposerOpaqueContainers(composer));
            edit.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    clearComposerOpaqueContainers(composer);
                }
                @Override public void afterTextChanged(android.text.Editable s) {
                    clearComposerOpaqueContainers(composer);
                    // Zalo re-applies its opaque composer background on the next layout passes once typing
                    // starts, after our synchronous clear, so clear again on the following frames.
                    composer.postDelayed(() -> clearComposerOpaqueContainers(composer), 90L);
                    composer.postDelayed(() -> clearComposerOpaqueContainers(composer), 320L);
                }
            });
        }

        private void clearComposerOpaqueContainers(View composer) {
            if (composer == null) return;
            clearBackgroundChain(composer, 7);
            if (composer.getBackground() != null) composer.setBackground(null);
            for (android.view.ViewParent p = composer.getParent(); p instanceof View pv && pv != root; p = p.getParent()) {
                if (pv instanceof LiquidGlassView) continue;
                if (pv.getBackground() != null) pv.setBackground(null);
            }
        }

        private static void clearHeaderTint(View view) {
            if (view == null) return;
            if (view instanceof ImageView iv && iv.getTag(TINT_COLOR_TAG) != null) {
                iv.setTag(TINT_COLOR_TAG, null);
                iv.setImageTintList(null);
                iv.clearColorFilter();
                if (iv.getDrawable() != null) iv.getDrawable().clearColorFilter();
            } else if (view instanceof ViewGroup vg) {
                if (view.getTag(TINT_COLOR_TAG) != null) {
                    view.setTag(TINT_COLOR_TAG, null);
                    for (Class<?> c = view.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
                        for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                            if (!android.graphics.drawable.Drawable.class.isAssignableFrom(f.getType())) continue;
                            try {
                                f.setAccessible(true);
                                android.graphics.drawable.Drawable d = (android.graphics.drawable.Drawable) f.get(view);
                                if (d != null && d != view.getBackground()) {
                                    d.setTintList(null);
                                    d.clearColorFilter();
                                }
                            } catch (Throwable ignored) { }
                        }
                    }
                }
                for (int i = 0; i < vg.getChildCount(); i++) {
                    clearHeaderTint(vg.getChildAt(i));
                }
            }
        }

        private static String safeEntryName(View view, int id) {
            try {
                return view.getResources().getResourceEntryName(id);
            } catch (RuntimeException ignored) {
                return "";
            }
        }

        private void syncQuoteReplyBanner(View sharedBackdrop, int insetH, int pillH,
                boolean runPeriodic, boolean runDiscovery) {
            if (runDiscovery && (quoteBannerView == null || !quoteBannerView.isAttachedToWindow() || !quoteBannerView.isShown())) {
                View foundQuote = findQuoteReplyView(root, headerView, messageList, pinBannerView, myDocsTabView);
                if (foundQuote != null && foundQuote != quoteBannerView) {
                    quoteBannerView = foundQuote;
                    if (quoteGlass != null && quoteGlass.getParent() instanceof ViewGroup oldParent) {
                        oldParent.removeView(quoteGlass);
                    }
                    if (quoteCloseGlass != null && quoteCloseGlass.getParent() instanceof ViewGroup oldParent) {
                        oldParent.removeView(quoteCloseGlass);
                    }
                    quoteGlass = mountBehind(quoteBannerView, sharedBackdrop, 22f, false);
                    quoteCloseGlass = mountBehind(quoteBannerView, sharedBackdrop, ZenLiquidGlass.CAPSULE_RADIUS_DP, true);
                }
            }
            if (quoteBannerView == null || quoteGlass == null || !(quoteGlass.getParent() instanceof ViewGroup host)) {
                hide(quoteGlass);
                hide(quoteCloseGlass);
                return;
            }
            if (!quoteBannerView.isShown() || quoteBannerView.getWidth() <= 0 || quoteBannerView.getHeight() <= 0) {
                hide(quoteGlass);
                hide(quoteCloseGlass);
                return;
            }
            if (runPeriodic) {
                clearBackgroundChain(quoteBannerView, 3);
                if (quoteBannerView.getBackground() != null) quoteBannerView.setBackground(null);
            }

            host.getLocationInWindow(rootLoc);
            // Position quote banner cleanly above composerGlass with a 6dp breathing gap.
            if (composerGlass != null && composerGlass.getVisibility() == View.VISIBLE && composerGlass.getParent() == host) {
                float desiredBottomInHost = composerGlass.getY() - ZenLiquidGlass.dp(context, 6);
                quoteBannerView.getLocationInWindow(targetLoc);
                float baseBottomInHost = (targetLoc[1] - rootLoc[1]) - quoteBannerView.getTranslationY() + quoteBannerView.getHeight();
                float shiftY = desiredBottomInHost - baseBottomInHost;
                if (Math.abs(quoteBannerView.getTranslationY() - shiftY) > 0.5f) {
                    quoteBannerView.setTranslationY(shiftY);
                }
            }

            quoteBannerView.getLocationInWindow(targetLoc);
            int qLeft = targetLoc[0] - rootLoc[0];
            int qTop = targetLoc[1] - rootLoc[1];
            int qW = quoteBannerView.getWidth();
            int qH = quoteBannerView.getHeight();

            // Match exact left & right horizontal alignment with the composer bar & right Gallery/Send circle button.
            int gap = ZenLiquidGlass.dp(context, 6);
            int left = qLeft + insetH;
            int rightEdge = qLeft + qW - insetH;
            if (composerView != null && composerView.isShown() && composerView.getWidth() > 0) {
                composerView.getLocationInWindow(targetLoc);
                int cLeft = targetLoc[0] - rootLoc[0];
                left = cLeft + insetH;
                rightEdge = cLeft + composerView.getWidth() - insetH;
            }

            int barH = Math.max(pillH, qH - ZenLiquidGlass.dp(context, 4));
            int barTop = qTop + (qH - barH) / 2;
            int circleSize = pillH;
            int closeX = rightEdge - circleSize;
            int closeY = barTop + (barH - circleSize) / 2;

            // Keep quote glass layers at 0dp elevation/translationZ & behind the host's direct child
            // containing quoteBannerView so quoted avatar & text ALWAYS render cleanly ON TOP.
            quoteGlass.setElevation(0f);
            quoteGlass.setTranslationZ(0f);
            if (quoteCloseGlass != null) {
                quoteCloseGlass.setElevation(0f);
                quoteCloseGlass.setTranslationZ(0f);
            }
            for (View cur = quoteBannerView; cur != null && cur != host; ) {
                if (cur instanceof ViewGroup vg) {
                    if (vg.getClipChildren()) vg.setClipChildren(false);
                    if (vg.getClipToPadding()) vg.setClipToPadding(false);
                }
                android.view.ViewParent p = cur.getParent();
                cur = p instanceof View pv ? pv : null;
            }
            View quoteDirectChild = directChildAncestor(host, quoteBannerView);
            float contentZ = ZenLiquidGlass.dpf(context, 8f);
            if (quoteDirectChild != null) {
                if (quoteDirectChild.getElevation() < contentZ) quoteDirectChild.setElevation(contentZ);
                if (quoteDirectChild.getTranslationZ() < contentZ) quoteDirectChild.setTranslationZ(contentZ);
                if (host.indexOfChild(quoteDirectChild) < host.indexOfChild(quoteGlass)) {
                    quoteDirectChild.bringToFront();
                }
            }
            if (quoteBannerView.getElevation() < contentZ) quoteBannerView.setElevation(contentZ);
            if (quoteBannerView.getTranslationZ() < contentZ) quoteBannerView.setTranslationZ(contentZ);

            View closeBtn = findPinEdgeIcon(quoteBannerView, false);
            int mainRight = rightEdge;
            if (quoteCloseGlass != null) {
                boolean wasHidden = quoteCloseGlass.getVisibility() != View.VISIBLE;
                placeGlass(quoteCloseGlass, closeX, closeY, circleSize, circleSize, quoteBannerView);
                if (wasHidden) animateEntrance(quoteCloseGlass);
                if (closeBtn != null && closeBtn.isShown() && closeBtn.getWidth() > 0) {
                    if (closeBtn.getBackground() != null) closeBtn.setBackground(null);
                    closeBtn.getLocationInWindow(targetLoc);
                    float baseCx = (targetLoc[0] - rootLoc[0]) - closeBtn.getTranslationX() + closeBtn.getWidth() / 2f;
                    float shiftX = (closeX + circleSize / 2f) - baseCx;
                    if (Math.abs(closeBtn.getTranslationX() - shiftX) > 0.5f) {
                        closeBtn.setTranslationX(shiftX);
                    }
                    float baseCy = (targetLoc[1] - rootLoc[1]) - closeBtn.getTranslationY() + closeBtn.getHeight() / 2f;
                    float shiftY = (closeY + circleSize / 2f) - baseCy;
                    if (Math.abs(closeBtn.getTranslationY() - shiftY) > 0.5f) {
                        closeBtn.setTranslationY(shiftY);
                    }
                }
                mainRight = closeX - gap;
            }

            // Pad quoteBannerView inward so left edge (avatar) & text align cleanly inside quoteGlass [left .. mainRight].
            int padLeftInQuote = Math.max(0, (left - qLeft) + ZenLiquidGlass.dp(context, 10));
            int padRightInQuote = Math.max(0, (qLeft + qW - mainRight) + ZenLiquidGlass.dp(context, 10));
            if (quoteBannerView.getPaddingLeft() != padLeftInQuote || quoteBannerView.getPaddingRight() != padRightInQuote) {
                quoteBannerView.setPadding(padLeftInQuote, quoteBannerView.getPaddingTop(),
                    padRightInQuote, quoteBannerView.getPaddingBottom());
            }

            boolean wasHidden = quoteGlass.getVisibility() != View.VISIBLE;
            float radiusDp = barH <= ZenLiquidGlass.dp(context, 52) ? ZenLiquidGlass.CAPSULE_RADIUS_DP : 22f;
            quoteGlass.setCornerRadius(ZenLiquidGlass.dpf(context, radiusDp));
            placeGlass(quoteGlass, left, barTop, Math.max(0, mainRight - left), barH, quoteBannerView);
            if (wasHidden) animateEntrance(quoteGlass);
        }

        private View findQuoteReplyView(View rootView, View header, View list, View pin, View myDocs) {
            if (rootView == null) return null;
            String[] knownIds = {
                "chat_input_quote_container", "layout_quote_message", "quote_banner",
                "chat_quote_banner", "reply_message_container", "quote_message_container",
                "input_quote_layout", "new_chat_input_quote_layout"
            };
            for (String n : knownIds) {
                View v = find(rootView, n);
                if (v != null && v.isShown()) return v;
            }
            int minW = Math.round(rootView.getWidth() * 0.55f);
            int minH = ZenLiquidGlass.dp(context, 32);
            int maxH = ZenLiquidGlass.dp(context, 110);
            java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
            queue.add(rootView);
            while (!queue.isEmpty()) {
                View v = queue.poll();
                if (v == null || v == header || v == list || v == pin || v == myDocs
                        || v instanceof LiquidGlassView || !v.isShown()) {
                    continue;
                }
                String cls = v.getClass().getName().toLowerCase(java.util.Locale.ROOT);
                int id = v.getId();
                String entry = id != View.NO_ID ? safeEntryName(v, id).toLowerCase(java.util.Locale.ROOT) : "";
                boolean isQuote = cls.contains("quote") || entry.contains("quote")
                    || (entry.contains("reply") && (entry.contains("banner") || entry.contains("layout") || entry.contains("container")));
                if (isQuote && v.getWidth() >= minW && v.getHeight() >= minH && v.getHeight() <= maxH) {
                    return v;
                }
                if (v instanceof ViewGroup vg) {
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        queue.add(vg.getChildAt(i));
                    }
                }
            }
            return null;
        }

        private void syncMentionOverlay(View rootView, View composer, boolean runDiscovery) {
            if (rootView == null || composer == null) return;
            if (mentionOverlayView == null || !mentionOverlayView.isAttachedToWindow() || !mentionOverlayView.isShown()) {
                if (!runDiscovery) return;
                mentionOverlayView = findMentionOverlay(rootView);
            }
            View mention = mentionOverlayView;
            if (mention == null || !mention.isShown()) return;
            float minZ = Math.max(composer.getElevation() + 2f, ZenLiquidGlass.dpf(context, 10f));
            if (mention.getElevation() < minZ) mention.setElevation(minZ);
            float lift = composer.getTranslationY();
            if (Math.abs(mention.getTranslationY() - lift) > 0.5f) {
                mention.setTranslationY(lift);
            }
            if (mention.getBackground() == null) {
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
                bg.setColor(darkMode ? 0xEC1B2230 : 0xF5FFFFFF);
                bg.setCornerRadius(ZenLiquidGlass.dpf(context, 18f));
                bg.setStroke(Math.max(1, ZenLiquidGlass.dp(context, 1)), darkMode ? 0x38FFFFFF : 0x22000000);
                mention.setBackground(bg);
            }
        }

        private static View findMentionOverlay(View rootView) {
            java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
            queue.add(rootView);
            while (!queue.isEmpty()) {
                View v = queue.poll();
                if (v == null || v instanceof LiquidGlassView) continue;
                String cls = v.getClass().getName().toLowerCase(java.util.Locale.ROOT);
                int id = v.getId();
                String entry = id != View.NO_ID ? safeEntryName(v, id).toLowerCase(java.util.Locale.ROOT) : "";
                if (v.isShown() && (cls.contains("mention") || entry.contains("mention")
                        || (entry.contains("suggest") && entry.contains("chat")))) {
                    return v;
                }
                if (v instanceof ViewGroup vg) {
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        queue.add(vg.getChildAt(i));
                    }
                }
            }
            return null;
        }

        private void syncStickerSuggestOverlay(View rootView, View composer, boolean runDiscovery) {
            if (rootView == null || composer == null) return;
            if (stickerSuggestView == null || !stickerSuggestView.isAttachedToWindow() || !stickerSuggestView.isShown()) {
                if (!runDiscovery) return;
                stickerSuggestView = findStickerSuggestOverlay(rootView);
            }
            View suggest = stickerSuggestView;
            if (suggest == null || !suggest.isShown()) return;
            float minZ = Math.max(composer.getElevation() + 2f, ZenLiquidGlass.dpf(context, 10f));
            if (suggest.getElevation() < minZ) suggest.setElevation(minZ);
            float lift = composer.getTranslationY();
            if (Math.abs(suggest.getTranslationY() - lift) > 0.5f) {
                suggest.setTranslationY(lift);
            }
            // Strip opaque white/dark box backgrounds and draw a horizontal ground contact shadow
            // along the bottom edge so animated stickers look like they are standing on the ground.
            clearStickerSuggestBoxes(suggest, 0);
            if (!Integer.valueOf(darkMode ? 1 : 0).equals(suggest.getTag(0x7e0f0551))) {
                suggest.setTag(0x7e0f0551, darkMode ? 1 : 0);
                final boolean darkShadow = darkMode;
                final float shadowH = ZenLiquidGlass.dpf(context, 10f);
                final float padH = ZenLiquidGlass.dpf(context, 14f);
                suggest.setBackground(new android.graphics.drawable.Drawable() {
                    private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                    private int lastW = -1;

                    @Override
                    public void draw(android.graphics.Canvas canvas) {
                        android.graphics.Rect b = getBounds();
                        float w = b.width() - 2f * padH;
                        float h = b.height();
                        if (w <= 4f || h <= 4f) return;
                        float cx = b.exactCenterX();
                        float cy = b.bottom - shadowH * 0.55f;
                        float rx = w * 0.5f;
                        float ry = shadowH * 0.5f;
                        if (b.width() != lastW) {
                            lastW = b.width();
                            int core = darkShadow ? 0x6A000000 : 0x3E000000;
                            int mid = darkShadow ? 0x2A000000 : 0x18000000;
                            p.setShader(new android.graphics.RadialGradient(
                                0f, 0f, rx,
                                new int[] { core, mid, 0x00000000 },
                                new float[] { 0f, 0.58f, 1f },
                                android.graphics.Shader.TileMode.CLAMP));
                        }
                        canvas.save();
                        canvas.translate(cx, cy);
                        canvas.scale(1f, ry / rx);
                        canvas.drawCircle(0f, 0f, rx, p);
                        canvas.restore();
                    }

                    @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
                    @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
                    @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
                });
            }
        }

        private static void clearStickerSuggestBoxes(View view, int depth) {
            if (view == null || depth > 3) return;
            if (depth > 0 && view.getBackground() != null && !(view instanceof ImageView)) {
                view.setBackground(null);
            }
            if (view instanceof ViewGroup vg) {
                for (int i = 0; i < vg.getChildCount(); i++) {
                    clearStickerSuggestBoxes(vg.getChildAt(i), depth + 1);
                }
            }
        }

        private static View findStickerSuggestOverlay(View rootView) {
            java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
            queue.add(rootView);
            while (!queue.isEmpty()) {
                View v = queue.poll();
                if (v == null || v instanceof LiquidGlassView) continue;
                String cls = v.getClass().getName().toLowerCase(java.util.Locale.ROOT);
                int id = v.getId();
                String entry = id != View.NO_ID ? safeEntryName(v, id).toLowerCase(java.util.Locale.ROOT) : "";
                boolean isStickerSuggest = (cls.contains("sticker") && (cls.contains("suggest") || cls.contains("recommend")))
                    || (entry.contains("sticker") && (entry.contains("suggest") || entry.contains("recommend")));
                if (v.isShown() && isStickerSuggest) {
                    return v;
                }
                if (v instanceof ViewGroup vg) {
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        queue.add(vg.getChildAt(i));
                    }
                }
            }
            return null;
        }

        private static void clearBackgroundChain(View view, int depth) {
            if (view == null || depth < 0) return;
            if (view instanceof LiquidGlassView) return;
            String cls = view.getClass().getName();
            if (cls.contains("Button") || cls.contains("Avatar")
                    || cls.contains("Mention") || cls.contains("Suggest")) return;
            int id = view.getId();
            if (id != View.NO_ID) {
                String entry = safeEntryName(view, id).toLowerCase(java.util.Locale.ROOT);
                if (entry.contains("mention") || entry.contains("suggest")) return;
            }
            if (view.getBackground() != null && (view instanceof ViewGroup || view instanceof android.widget.EditText)) {
                view.setBackground(null);
            }
            if (depth > 0 && view instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    clearBackgroundChain(group.getChildAt(i), depth - 1);
                }
            }
        }

        private static void hide(View view) {
            if (view != null && view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
            }
        }

        private static View findPinBanner(View root) {
            View byClass = findByClassName(root, "com.zing.zalo.pinboard.PinTopicBanner");
            if (byClass != null) return byClass;
            String[] names = {
                "pin_msg_container", "layout_pin_message", "pinned_message_container",
                "chat_pin_message_bar", "chat_banner_container"
            };
            for (String n : names) {
                View v = find(root, n);
                if (v != null) return v;
            }
            return null;
        }

        private static View findByClassName(View view, String className) {
            if (view == null) return null;
            String actual = view.getClass().getName();
            if (className.equals(actual) || actual.contains("PinTopicBanner")) return view;
            if (view instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    View found = findByClassName(group.getChildAt(i), className);
                    if (found != null) return found;
                }
            }
            return null;
        }

        private static View find(View root, String name) {
            int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
            return id == 0 ? null : root.findViewById(id);
        }
    }

    /** Crisp 22dp Lucide-style vector microphone drawable that always fits the circular glass button cleanly. */
    private static final class CleanMicDrawable extends android.graphics.drawable.Drawable {
        private final int sizePx;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.RectF capsule = new android.graphics.RectF();
        private final android.graphics.RectF arc = new android.graphics.RectF();

        CleanMicDrawable(Context context, int color) {
            this.sizePx = ZenLiquidGlass.dp(context, 22);
            paint.setColor(color);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
        }

        void setColor(int color) {
            if (paint.getColor() == color) return;
            paint.setColor(color);
            invalidateSelf();
        }

        @Override public int getIntrinsicWidth() { return sizePx; }
        @Override public int getIntrinsicHeight() { return sizePx; }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float w = b.width() > 0 ? b.width() : sizePx;
            float h = b.height() > 0 ? b.height() : sizePx;
            float s = Math.min(w, h) / 24f;
            float ox = b.left + (w - 24f * s) * 0.5f;
            float oy = b.top + (h - 24f * s) * 0.5f;
            paint.setStrokeWidth(1.9f * s);
            canvas.save();
            canvas.translate(ox, oy);
            capsule.set(9f * s, 2.5f * s, 15f * s, 13.5f * s);
            canvas.drawRoundRect(capsule, 3f * s, 3f * s, paint);
            arc.set(5.5f * s, 5.5f * s, 18.5f * s, 17.5f * s);
            canvas.drawArc(arc, 0f, 180f, false, paint);
            canvas.drawLine(12f * s, 17.5f * s, 12f * s, 21.5f * s, paint);
            canvas.drawLine(8.5f * s, 21.5f * s, 15.5f * s, 21.5f * s, paint);
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter colorFilter) { paint.setColorFilter(colorFilter); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    /** Crisp 22dp centered Zalo-blue vector send arrow that never drifts off-center inside sendGlass. */
    private static final class CleanSendDrawable extends android.graphics.drawable.Drawable {
        private final int sizePx;
        private final android.graphics.Paint fillPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();

        CleanSendDrawable(Context context, int color) {
            this.sizePx = ZenLiquidGlass.dp(context, 22);
            fillPaint.setColor(color);
            fillPaint.setStyle(android.graphics.Paint.Style.FILL);
        }

        void setColor(int color) {
            if (fillPaint.getColor() == color) return;
            fillPaint.setColor(color);
            invalidateSelf();
        }

        @Override public int getIntrinsicWidth() { return sizePx; }
        @Override public int getIntrinsicHeight() { return sizePx; }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float w = b.width() > 0 ? b.width() : sizePx;
            float h = b.height() > 0 ? b.height() : sizePx;
            float s = Math.min(w, h) / 24f;
            float ox = b.left + (w - 24f * s) * 0.5f;
            float oy = b.top + (h - 24f * s) * 0.5f;
            canvas.save();
            canvas.translate(ox, oy);
            path.reset();
            path.moveTo(3.2f * s, 3.6f * s);
            path.lineTo(21.4f * s, 12.0f * s);
            path.lineTo(3.2f * s, 20.4f * s);
            path.lineTo(6.2f * s, 13.4f * s);
            path.lineTo(14.8f * s, 12.0f * s);
            path.lineTo(6.2f * s, 10.6f * s);
            path.close();
            canvas.drawPath(path, fillPaint);
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter colorFilter) { fillPaint.setColorFilter(colorFilter); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    /** Delicate 4-point star & glowing mote sparkle burst emitted around the Send button on tap. */
    private static final class SendSparkleDrawable extends android.graphics.drawable.Drawable {
        private static final float[] ANGLES = { -150f, -110f, -68f, -22f, 28f, 145f, 195f };
        private static final float[] DIST_MUL = { 1.00f, 0.86f, 1.08f, 0.82f, 0.94f, 0.78f, 0.90f };
        private static final float[] SIZE_DP = { 5.2f, 3.8f, 5.8f, 3.4f, 4.4f, 3.2f, 4.0f };

        private final float density;
        private final boolean dark;
        private final android.graphics.Paint starPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint ringPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path starPath = new android.graphics.Path();
        private float progress;

        SendSparkleDrawable(float density, boolean dark) {
            this.density = density;
            this.dark = dark;
            starPaint.setStyle(android.graphics.Paint.Style.FILL);
            ringPaint.setStyle(android.graphics.Paint.Style.STROKE);
            ringPaint.setStrokeWidth(1.2f * density);
        }

        void setProgress(float p) {
            this.progress = p;
            invalidateSelf();
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float fade = 1f - progress;
            if (fade <= 0.01f) return;

            // Soft expanding glass halo ring
            float ringR = (16f + 22f * progress) * density;
            int ringAlpha = Math.round(95f * fade * fade);
            ringPaint.setColor((ringAlpha << 24) | (dark ? 0x80C8FF : 0x3B9EFF));
            canvas.drawCircle(cx, cy, ringR, ringPaint);

            // Delicate radiating 4-point sparkles
            float scaleWave = progress < 0.28f ? (progress / 0.28f) : Math.max(0f, (1f - progress) / 0.72f);
            for (int i = 0; i < ANGLES.length; i++) {
                double rad = Math.toRadians(ANGLES[i]);
                float dist = (15f + 24f * DIST_MUL[i] * progress) * density;
                float px = cx + (float) Math.cos(rad) * dist;
                float py = cy + (float) Math.sin(rad) * dist;
                float r = SIZE_DP[i] * density * scaleWave;
                if (r < 0.6f) continue;

                int rgb = (i % 3 == 0) ? 0xFFFFFF : (i % 3 == 1 ? 0x6EC4FF : 0x007AFF);
                int alpha = Math.round((i % 3 == 0 ? 235f : 205f) * fade);
                starPaint.setColor((alpha << 24) | rgb);
                drawFourPointStar(canvas, px, py, r);
            }
        }

        private void drawFourPointStar(android.graphics.Canvas canvas, float cx, float cy, float r) {
            float inner = r * 0.26f;
            starPath.reset();
            starPath.moveTo(cx, cy - r);
            starPath.quadTo(cx, cy, cx + r, cy);
            starPath.quadTo(cx, cy, cx, cy + r);
            starPath.quadTo(cx, cy, cx - r, cy);
            starPath.quadTo(cx, cy, cx, cy - r);
            starPath.close();
            canvas.drawPath(starPath, starPaint);
            // Soft bright center core
            canvas.drawCircle(cx, cy, inner, starPaint);
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(android.graphics.ColorFilter colorFilter) { }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }
}
