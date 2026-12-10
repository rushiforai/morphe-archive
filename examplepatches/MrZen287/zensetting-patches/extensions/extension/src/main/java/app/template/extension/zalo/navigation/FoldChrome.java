package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import app.template.extension.zalo.messages.FoldMessages;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;
import java.util.Map;
import java.util.WeakHashMap;

final class FoldChrome {
    private static final int HEADER_HEIGHT_DP = 64;
    private final ViewGroup frame;
    private final View pager;
    private final View actionBar;
    private final Map<View, Float> translations = new WeakHashMap<>();
    private final Map<View, android.widget.LinearLayout.LayoutParams> headerActionSizes = new WeakHashMap<>();
    private final Map<View, Float> headerActionOffsets = new WeakHashMap<>();
    private final Map<android.widget.LinearLayout, Integer> headerActionGravity = new WeakHashMap<>();
    private final int[] location = new int[2];
    private View listColumn;
    private int actionBarWidth;
    private int actionBarHeight;
    private Drawable actionBarBackground;
    private View chatHeader;
    private Drawable chatHeaderBackground;
    private HeaderBackdrop chatHeaderBackdrop;
    private View pickerHeader;
    private Drawable pickerHeaderBackground;
    private int pickerHeaderHeight;
    private Integer nativePickerBarHeight;
    private boolean nativePickerOccupiesStatus;
    private int pickerHeaderPaddingTop;
    private HeaderBackdrop pickerHeaderBackdrop;
    private View visiblePickerHeader;
    private android.graphics.RenderNode pickerTitleFrame;
    private CharSequence pickerTitleText;
    private Drawable pickerTitleOverlay;
    private android.animation.ValueAnimator pickerTitleFade;
    private final Map<android.widget.TextView, android.content.res.ColorStateList> pickerHeaderText = new java.util.IdentityHashMap<>();
    private HeaderBackdrop chatHeaderGap;
    private ViewGroup chatHeaderGapHost;
    private final Map<ViewGroup, Boolean> headerClipToPadding = new WeakHashMap<>();
    private View alignedPhotoPanel;
    private View attachmentGrid;
    private View attachmentHost;
    private float attachmentHostTranslation;
    private int attachmentGridHeight;
    private Object emojiLayoutManager;
    private int originalEmojiColumns;
    private float attachmentGridTranslation;
    private final android.graphics.Rect attachmentVisibleBounds = new android.graphics.Rect();
    private float photoPanelOffset;
    private View pickerDragHost;
    private View stickerGapHost;
    private final android.graphics.drawable.ColorDrawable stickerGap = new android.graphics.drawable.ColorDrawable();
    private float pickerRestPosition;
    private int pickerLayoutOffset;
    /** Composer currently faded out because the photo picker was dragged up over it. */
    private View fadedComposer;
    private final View.OnLayoutChangeListener pickerHostLayout = (view, left, top, right, bottom,
            oldLeft, oldTop, oldRight, oldBottom) -> {
        // A new native layout resets the host bounds. Reapply the Fold offset only once.
        if (top != oldTop && pickerLayoutOffset != 0) view.offsetTopAndBottom(pickerLayoutOffset);
    };
    private final Map<View, int[]> pickerCellSizes = new WeakHashMap<>();
    private int chatHeaderHeight;
    private int chatHeaderTopMargin;
    private int chatHeaderPaddingTop;
    private float chatHeaderTranslationY;
    private SelectionChrome selectionChrome;
    private View searchBar;
    private View leftPaneHeader;
    private Drawable originalLeftPaneHeaderBackground;
    private HeaderBackdrop leftPaneHeaderBackdrop;
    private View infoTitle;
    private Drawable infoTitleBackground;
    private int infoTitleHeight;
    private int infoTitlePadding;
    private int infoTitleMargin;
    private float infoTitleTranslation;
    private java.lang.reflect.Field infoNativeHeight;
    private java.lang.reflect.Field infoNativeInset;
    private int originalInfoNativeHeight;
    private boolean originalInfoNativeInset;
    private View messageList;
    private int messageListEndPadding;
    private int searchBarHeight;
    private int searchBarTopPadding;
    private float searchBarTranslationY;
    private java.lang.reflect.Field nativeHeaderHeight;
    private java.lang.reflect.Field nativeHeaderUsesInset;
    private java.lang.reflect.Field nativeHeaderTopInset;
    private int originalNativeHeaderHeight;
    private int originalNativeHeaderTopInset;
    private boolean originalNativeHeaderUsesInset;
    private int extraHeight;
    private int cachedStatusBarTop;
    private float pagerTranslation;
    private Window window;
    private ViewGroup decor;
    private HeaderBackdrop status;
    private final android.graphics.drawable.GradientDrawable upperColumnShadow =
        new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            new int[] {0x26000000, 0x00000000}) {
            @Override public void draw(Canvas canvas) {
                if (app.template.extension.zalo.settings.ZenPrefs.bool(frame.getContext(),
                        app.template.extension.zalo.settings.ZenPrefs.FOLD_COLUMN_SHADOW, true)) {
                    super.draw(canvas);
                }
            }
        };
    private android.animation.ValueAnimator statusFade;
    private int statusTargetAlpha = 255;
    private int statusColor;
    private int statusAppearance;
    private boolean statusContrastEnforced;
    private HeaderBackdrop photoHeaderGap;
    private float photoHeaderOffset;
    private View infoPanel;
    private Drawable infoPanelBackground;
    private android.graphics.drawable.ColorDrawable infoPanelSurface;

    FoldChrome(ViewGroup frame, View pager, View actionBar) {
        this.frame = frame;
        this.pager = pager;
        this.actionBar = actionBar;
    }

    int pagerExtraHeight() {
        return extraHeight;
    }

    void update(View column, View dock) {
        if (listColumn != null && listColumn != column) reset();
        if (column == null || actionBar == null || actionBar.getHeight() <= 0) return;
        clearPhotoHeaderOffset();
        if (listColumn != null && isFullWindowImmersive()) {
            updateStatus(column, true);
            return;
        }
        if (listColumn == null) {
            listColumn = column;
            actionBarWidth = actionBar.getLayoutParams().width;
            actionBarHeight = actionBar.getLayoutParams().height;
            actionBarBackground = actionBar.getBackground();
            if (!ZenLiquidGlass.isActive(frame.getContext())) {
                setHeaderBackground(actionBar, new HeaderBackdrop(column));
            } else {
                setHeaderBackground(actionBar, new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            }
            pagerTranslation = pager.getTranslationY();
        }
        int header = dp(HEADER_HEIGHT_DP);
        actionBar.getLocationInWindow(location);
        int avatarBottom = location[1] + actionBar.getHeight();
        FoldMessages.setLeftPaneHeaderHeight(column, Math.max(header, avatarBottom - statusSafeTop(location[1])));
        updateLeftPaneHeader(FoldMessages.leftPaneHeader(column));
        // Cover the one-pixel divider under the shared header.
        setActionBarSize(column.getWidth() + 1, header);
        FoldMessages.updateConversationHeaderAnchors(column, actionBar.findViewWithTag("zen_message_header_avatar"),
            actionBar.findViewWithTag("zen_message_header_name"));
        if (extraHeight == 0) {
            extraHeight = header;
            pager.setTranslationY(pagerTranslation - header);
            frame.requestLayout();
        }
        ViewGroup chat = FoldMessages.chatColumnFor(column, extraHeight);
        if (chat != null) {
            actionBar.getLocationInWindow(location);
            int headerTop = statusSafeTop(location[1]);
            chat.getLocationInWindow(location);
            int currentOffset = extraHeight - header;
            int gap = Math.max(1 - header, Math.min(header, location[1] - headerTop + currentOffset));
            if (gap != currentOffset) {
                extraHeight = header + gap;
                pager.setTranslationY(pagerTranslation - extraHeight);
                FoldMessages.chatColumnFor(column, extraHeight);
                frame.requestLayout();
            }
        }
        View info = chat == null ? null : find(chat, "chat_right_drawer_layout");
        updateInfoPanel(visible(info));
        View expandedHeader = chat == null ? null : FoldMessages.expandedPickerHeader(chat);
        boolean pickerChanged = expandedHeader != visiblePickerHeader;
        if (expandedHeader != null || (pickerHeader != null && !containsView(chat, pickerHeader))) {
            updatePickerHeader(expandedHeader);
        }
        if (chat == null) {
            clearPickerTitleOverlay();
            visiblePickerHeader = null;
            pickerTitleFrame = null;
            return;
        }
        View messages = find(chat, "chatlinelist");
        insetMessageList(messages);
        View mediaPane = FoldMessages.sharedMediaPane(chat);
        View title = mediaPane != null ? find(mediaPane, "zalo_action_bar") : find(chat, "zds_action_bar");
        boolean personalTool = FoldMessages.isPersonalToolDetail(chat);
        if (mediaPane != null) {
            if (mediaPane.getPaddingTop() != 0) {
                mediaPane.setPadding(mediaPane.getPaddingLeft(), 0,
                    mediaPane.getPaddingRight(), mediaPane.getPaddingBottom());
            }
            View mediaContainer = find(mediaPane, "header_container");
            if (mediaContainer != null && mediaContainer.getPaddingTop() != 0) {
                mediaContainer.setPadding(mediaContainer.getPaddingLeft(), 0,
                    mediaContainer.getPaddingRight(), mediaContainer.getPaddingBottom());
            }
            if (title != null) tintMediaActionBarWhite(title);
        } else if (personalTool) {
            View dockHeader = chat.findViewWithTag("zen_fold_dock_detail_header");
            if (dockHeader != null) title = dockHeader;
            else if (title == null) title = findPersonalToolHeader(chat);
        }
        View infoHeader = info == null ? null : find(info, "zds_action_bar");
        actionBar.getLocationInWindow(location);
        int leftHeaderBottom = location[1] + actionBar.getHeight();
        int rightHeaderHeight = Math.max(header, leftHeaderBottom - statusSafeTop(location[1]));
        View conversationHeader = title == infoHeader ? null : title;
        boolean settings = FoldMessages.isSettingsDetail(chat) || personalTool;
        updateChatHeader(chat, conversationHeader, settings ? column : messages, rightHeaderHeight);
        updateSelectionChrome(visible(find(chat, "toolbar_multi_selection")),
            visible(find(chat, "layout_multi_selection_actions")), rightHeaderHeight);
        if (pickerChanged) {
            android.graphics.RenderNode outgoing = expandedHeader == null
                ? pickerTitleFrame : capturePickerTitle(conversationHeader);
            View incoming = expandedHeader == null ? conversationHeader : expandedHeader;
            transitionPickerTitle(chat, incoming, outgoing, rightHeaderHeight);
            visiblePickerHeader = expandedHeader;
            pickerTitleFrame = null;
            pickerTitleText = null;
        }
        if (expandedHeader != null && !expandedHeader.isLayoutRequested()) {
            View label = find(expandedHeader, "action_bar_title");
            CharSequence titleText = label instanceof android.widget.TextView
                ? ((android.widget.TextView) label).getText() : "";
            if (pickerTitleFrame == null || !android.text.TextUtils.equals(titleText, pickerTitleText)
                    || pickerTitleFrame.getWidth() != expandedHeader.getWidth()
                    || pickerTitleFrame.getHeight() != expandedHeader.getHeight()) {
                pickerTitleFrame = capturePickerTitle(expandedHeader);
                pickerTitleText = titleText.toString();
            }
        }
        alignInfoTitle(infoHeader, rightHeaderHeight);
        alignSearchBar(visible(find(chat, "chat_search_toolbar")), chatHeader);
        View composer = find(chat, "chat_input_bar_container");
        View grid = visible(find(chat, "recycler_chat_plus_functions"));
        View photoPicker = visible(find(chat, "media_picker_layout"));
        View voice = visible(find(chat, "chat_push_to_talk_control"));
        View icons = visible(find(chat, "parentview_sticker_panel"));
        if (icons == null) icons = visible(find(chat, "sticker_panel"));
        if (icons == null) icons = visible(find(chat, "emoji_picker_container"));
        int pickerWidth = chat.getWidth();
        int iconWidth = Math.max(1, pickerWidth - dp(6));
        int menuWidth = availableIconWidth(chat, grid, iconWidth);
        fitPickerViewport(grid, menuWidth);
        fitPickerCells(grid, menuWidth, nativeGridColumns(grid, 4), false);
        View emojiList = visible(find(chat, "emoticon_selector_grid"));
        if (emojiList == null) emojiList = visible(find(chat, "emoji_list"));
        updateEmojiColumns(emojiList);
        fitEmojiCells(emojiList, availableIconWidth(chat, emojiList, iconWidth));
        if (icons != null) {
            fitPickerViewport(find(icons, "sticker_panel_container"), pickerWidth);
            fitPickerViewport(find(icons, "main_root"), pickerWidth);
            View pager = find(icons, "sticker_panel_pager");
            fitPickerViewport(pager, pickerWidth);
            fitStickerGrids(chat, icons, emojiList, iconWidth);
        }
        if (photoPicker != null) {
            View photos = find(photoPicker, "recycler_view");
            fitPickerViewport(photos, pickerWidth);
            fitPickerCells(photos, pickerWidth, 3, true);
        }
        WindowInsets insets = frame.getRootWindowInsets();
        boolean keyboard = Build.VERSION.SDK_INT >= 30 && insets != null && insets.isVisible(WindowInsets.Type.ime());
        boolean editing = keyboard || photoPicker != null || grid != null || voice != null || icons != null;
        if (composer != null) {
            editing |= app.template.extension.zalo.chat.richtext.RichTextToolbar.isToolbarShowing(composer);
            alignComposer(composer, chat, dock, editing);
        }
        View panel = photoPicker == null ? (grid != null ? grid : voice != null ? voice : icons)
            : find(chat, "update_status_draggable_layout");
        View panelTop = photoPicker == null ? panel : find(photoPicker, "recycler_view");
        if (panel != null && panel == icons) {
            View stickerSurface = visible(find(icons, "main_root"));
            View categories = visible(find(icons, "sticker_list_indicator"));
            if (categories != null) panelTop = categories;
            else if (stickerSurface != null) panelTop = stickerSurface;
        }
        if (panel == voice && voice != null) {
            View voiceSurface = visible(find(voice, "voice_board_background"));
            if (voiceSurface != null) panelTop = voiceSurface;
        }
        View inputBar = composerInputBar(composer);
        if (photoPicker != null && panel != null && !keyboard) {
            if (expandedHeader == null) alignPhotoPicker(inputBar, panel, panelTop);
        } else {
            restorePickerHostPosition();
            alignInputPanel(inputBar, keyboard || panel == grid ? null : panel, panelTop, panel == icons);
        }
        updateStickerGap(chat, inputBar, !keyboard && panel != null && panel == icons ? panelTop : null);
        expandAttachmentGrid(keyboard || panel != grid ? null : grid, inputBar, chat);
        boolean previewOpen = isPhotoPreviewOpen();
        updateStatus(column, previewOpen);
        updatePhotoHeaderOffset(column, previewOpen);
    }

    private static android.graphics.RenderNode capturePickerTitle(View header) {
        if (Build.VERSION.SDK_INT < 29 || header == null || !header.isHardwareAccelerated()
                || header.getWidth() <= 0 || header.getHeight() <= 0
                || !android.animation.ValueAnimator.areAnimatorsEnabled()) return null;
        android.graphics.RenderNode snapshot = new android.graphics.RenderNode("Fold picker title");
        snapshot.setPosition(0, 0, header.getWidth(), header.getHeight());
        android.graphics.RecordingCanvas canvas = snapshot.beginRecording();
        try {
            header.draw(canvas);
        } catch (RuntimeException unavailable) {
            return null;
        } finally {
            snapshot.endRecording();
        }
        return snapshot;
    }

    private void transitionPickerTitle(View chat, View incoming, android.graphics.RenderNode outgoing, int height) {
        clearPickerTitleOverlay();
        if (incoming == null || outgoing == null || height <= 0 || chat.getWidth() <= 0) return;
        actionBar.getLocationInWindow(location);
        int titleTop = statusSafeTop(location[1]);
        chat.getLocationInWindow(location);
        int chatLeft = location[0];
        frame.getLocationInWindow(location);
        int left = chatLeft - location[0];
        int top = titleTop - location[1];
        Drawable overlay = new Drawable() {
            @Override public void draw(Canvas canvas) {
                if (!canvas.isHardwareAccelerated()) return;
                int save = canvas.save();
                canvas.clipRect(getBounds());
                canvas.translate(getBounds().left, getBounds().top);
                canvas.scale(getBounds().width() / (float) outgoing.getWidth(),
                    getBounds().height() / (float) outgoing.getHeight());
                canvas.drawRenderNode(outgoing);
                canvas.restoreToCount(save);
            }
            @Override public void setAlpha(int alpha) {
                outgoing.setAlpha(alpha / 255f);
                invalidateSelf();
            }
            @Override public void setColorFilter(ColorFilter filter) {}
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
        overlay.setBounds(left, top, left + chat.getWidth(), top + height);
        pickerTitleOverlay = overlay;
        frame.getOverlay().add(overlay);
        pickerTitleFade = android.animation.ValueAnimator.ofInt(255, 0);
        pickerTitleFade.setDuration(155);
        pickerTitleFade.setInterpolator(new android.view.animation.DecelerateInterpolator());
        pickerTitleFade.addUpdateListener(animator -> overlay.setAlpha((Integer) animator.getAnimatedValue()));
        pickerTitleFade.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animator) {
                if (pickerTitleOverlay != overlay) return;
                frame.getOverlay().remove(overlay);
                pickerTitleOverlay = null;
                pickerTitleFade = null;
            }
        });
        android.animation.ValueAnimator fade = pickerTitleFade;
        if (incoming.isShown() && !incoming.isLayoutRequested() && incoming.getHeight() == height) {
            fade.start();
        } else {
            frame.postOnAnimation(() -> {
                if (pickerTitleOverlay == overlay) fade.start();
            });
        }
    }

    private void clearPickerTitleOverlay() {
        if (pickerTitleFade != null) pickerTitleFade.cancel();
        if (pickerTitleOverlay != null) frame.getOverlay().remove(pickerTitleOverlay);
        pickerTitleOverlay = null;
        pickerTitleFade = null;
    }

    private void updatePickerHeader(View header) {
        if (pickerHeader != header) {
            if (pickerHeader != null) {
                if (nativePickerBarHeight != null) {
                    setPickerNativeHeight(pickerHeader, nativePickerBarHeight, nativePickerOccupiesStatus);
                    nativePickerBarHeight = null;
                }
                setHeaderBackground(pickerHeader, pickerHeaderBackground);
                pickerHeader.setPaddingRelative(pickerHeader.getPaddingStart(), pickerHeaderPaddingTop,
                    pickerHeader.getPaddingEnd(), pickerHeader.getPaddingBottom());
                ViewGroup.LayoutParams original = pickerHeader.getLayoutParams();
                if (original != null) {
                    original.height = pickerHeaderHeight;
                    pickerHeader.setLayoutParams(original);
                }
                pickerHeaderText.forEach(android.widget.TextView::setTextColor);
                pickerHeaderText.clear();
            }
            pickerHeader = header;
            if (header != null && header.getLayoutParams() != null) {
                pickerHeaderBackground = header.getBackground();
                pickerHeaderHeight = header.getLayoutParams().height;
                pickerHeaderPaddingTop = header.getPaddingTop();
                pickerHeaderBackdrop = new HeaderBackdrop(listColumn);
            }
        }
        if (header == null || header.getLayoutParams() == null || actionBar == null) return;
        actionBar.getLocationInWindow(location);
        int avatarBottom = location[1] + actionBar.getHeight();
        int height = avatarBottom - statusSafeTop(location[1]);
        if (height <= dp(32)) return;
        try {
            if (nativePickerBarHeight == null) {
                nativePickerBarHeight = header.getClass().getField("k").getInt(header);
                nativePickerOccupiesStatus = header.getClass().getField("g").getBoolean(header);
            }
            setPickerNativeHeight(header, height, false);
        } catch (ReflectiveOperationException ignored) {
            // Fall back to the host layout dimensions.
        }
        ViewGroup.LayoutParams params = header.getLayoutParams();
        if (params.height != height) {
            params.height = height;
            header.setLayoutParams(params);
        }
        if (header.getBackground() != pickerHeaderBackdrop) {
            setHeaderBackground(header, pickerHeaderBackdrop);
        }
        if (header.getPaddingTop() != 0) {
            header.setPaddingRelative(header.getPaddingStart(), 0, header.getPaddingEnd(), header.getPaddingBottom());
        }
        for (String name : new String[] {"action_bar_title", "action_bar_subtitle"}) {
            View label = find(header, name);
            if (!(label instanceof android.widget.TextView)) continue;
            android.widget.TextView text = (android.widget.TextView) label;
            int color = name.equals("action_bar_title") ? 0xFFFFFFFF : 0xDDFFFFFF;
            if (text.getCurrentTextColor() != color) {
                pickerHeaderText.putIfAbsent(text, text.getTextColors());
                text.setTextColor(color);
            }
        }
    }

    private static void setPickerNativeHeight(View header, int height, boolean occupiesStatus) {
        try {
            java.lang.reflect.Field nativeHeight = header.getClass().getField("k");
            java.lang.reflect.Field statusInset = header.getClass().getField("g");
            if (nativeHeight.getInt(header) == height && statusInset.getBoolean(header) == occupiesStatus) return;
            nativeHeight.setInt(header, height);
            statusInset.setBoolean(header, occupiesStatus);
            header.requestLayout();
        } catch (ReflectiveOperationException ignored) {
            // The original ActionBar remains usable.
        }
    }

    private int statusSafeTop(int headerTop) {
        WindowInsets insets = frame.getRootWindowInsets();
        if (insets == null) return Math.max(headerTop, cachedStatusBarTop);
        int top = Build.VERSION.SDK_INT >= 30 ? insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top
            : insets.getStableInsetTop();
        if (top > 0) cachedStatusBarTop = top;
        else if (cachedStatusBarTop > 0) top = cachedStatusBarTop;
        frame.getRootView().getLocationInWindow(location);
        return Math.max(headerTop, location[1] + top);
    }

    private boolean isFullWindowImmersive() {
        if (cachedStatusBarTop <= 0) return false;
        Activity activity = ZaloEnv.activityOf(frame.getContext());
        if (activity != null && (activity.getWindow().getAttributes().flags
                & android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN) != 0) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets insets = frame.getRootWindowInsets();
            if (insets != null && !insets.isVisible(WindowInsets.Type.statusBars())) return true;
        }
        return isPhotoPreviewOpen();
    }

    private static void tintMediaActionBarWhite(View bar) {
        if (bar instanceof android.widget.TextView tv) {
            if (tv.getCurrentTextColor() != Color.WHITE) tv.setTextColor(Color.WHITE);
        } else if (bar instanceof android.widget.ImageView iv) {
            iv.setImageTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        } else if (bar instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                tintMediaActionBarWhite(group.getChildAt(i));
            }
        }
    }

    private void updateLeftPaneHeader(View header) {
        if (leftPaneHeader != header) {
            if (leftPaneHeader != null && leftPaneHeader.getBackground() == leftPaneHeaderBackdrop) {
                setHeaderBackground(leftPaneHeader, originalLeftPaneHeaderBackground);
            }
            leftPaneHeader = header;
            originalLeftPaneHeaderBackground = null;
            leftPaneHeaderBackdrop = header == null ? null : new HeaderBackdrop(header);
        }
        if (header != null && header.getBackground() != leftPaneHeaderBackdrop) {
            if (originalLeftPaneHeaderBackground == null) originalLeftPaneHeaderBackground = header.getBackground();
            setHeaderBackground(header, leftPaneHeaderBackdrop);
        }
        if (header == null) return;
        View field = find(header, "searchEditTxt");
        if (field == null || !(field.getParent() instanceof View)) return;
        View input = (View) field.getParent();
        if (input == header || input.getHeight() == 0 || header.getHeight() == 0) return;
        header.getLocationInWindow(location);
        int centeredTop = location[1] + (header.getHeight() - input.getHeight()) / 2;
        input.getLocationInWindow(location);
        int nativeTop = location[1] - Math.round(input.getTranslationY());
        float offset = centeredTop - nativeTop;
        if (input.getTranslationY() != offset) input.setTranslationY(offset);
    }

    private void insetMessageList(View view) {
        if (messageList != view) {
            if (messageList != null) {
                messageList.setPaddingRelative(messageList.getPaddingStart(), messageList.getPaddingTop(),
                    messageListEndPadding, messageList.getPaddingBottom());
            }
            messageList = view;
            if (view == null) return;
            messageListEndPadding = view.getPaddingEnd();
        }
        if (view == null) return;
        int inset = messageListEndPadding + dp(16);
        if (view.getPaddingEnd() != inset) {
            view.setPaddingRelative(view.getPaddingStart(), view.getPaddingTop(), inset, view.getPaddingBottom());
        }
    }

    private void alignSearchBar(View search, View title) {
        if (searchBar != search) {
            if (searchBar != null) {
                ViewGroup.LayoutParams original = searchBar.getLayoutParams();
                if (original != null && original.height != searchBarHeight) {
                    original.height = searchBarHeight;
                    searchBar.setLayoutParams(original);
                }
                if (searchBar.getPaddingTop() != searchBarTopPadding) {
                    searchBar.setPaddingRelative(searchBar.getPaddingStart(), searchBarTopPadding,
                        searchBar.getPaddingEnd(), searchBar.getPaddingBottom());
                }
                searchBar.setTranslationY(searchBarTranslationY);
            }
            searchBar = search;
            if (search == null || search.getLayoutParams() == null) return;
            searchBarHeight = search.getLayoutParams().height;
            searchBarTopPadding = search.getPaddingTop();
            searchBarTranslationY = search.getTranslationY();
        }
        if (search == null || search.getLayoutParams() == null) return;
        View tabs = visible(find(listColumn, "text_msg_tab_container"));
        int height = tabs != null && tabs.getHeight() > 0 ? tabs.getHeight() : dp(48);
        ViewGroup.LayoutParams params = search.getLayoutParams();
        if (params.height != height) {
            params.height = height;
            search.setLayoutParams(params);
        }
        if (search.getPaddingTop() > dp(8)) {
            search.setPaddingRelative(search.getPaddingStart(), dp(8),
                search.getPaddingEnd(), search.getPaddingBottom());
        }
        actionBar.getLocationInWindow(location);
        int top = location[1] + actionBar.getHeight();
        if (visible(title) != null && title.getHeight() > 0) {
            title.getLocationInWindow(location);
            top = location[1] + title.getHeight();
        }
        search.getLocationInWindow(location);
        float offset = top - location[1] + Math.round(search.getTranslationY());
        if (search.getTranslationY() != offset) search.setTranslationY(offset);
    }

    private void alignInfoTitle(View title, int height) {
        if (infoTitle != title) {
            if (infoTitle != null) {
                setChatHeaderSize(infoTitle, infoTitleHeight, infoTitleMargin, infoTitlePadding);
                setHeaderBackground(infoTitle, infoTitleBackground);
                infoTitle.setTranslationY(infoTitleTranslation);
                try {
                    if (infoNativeHeight != null) {
                        infoNativeHeight.setInt(infoTitle, originalInfoNativeHeight);
                        infoNativeInset.setBoolean(infoTitle, originalInfoNativeInset);
                    }
                } catch (IllegalAccessException failure) {
                    android.util.Log.w("ZenFoldMessages", "Could not restore information header", failure);
                }
            }
            infoNativeHeight = null;
            infoNativeInset = null;
            infoTitle = title;
            if (title == null) return;
            ViewGroup.LayoutParams params = title.getLayoutParams();
            infoTitleHeight = params.height;
            infoTitleMargin = params instanceof ViewGroup.MarginLayoutParams
                ? ((ViewGroup.MarginLayoutParams) params).topMargin : 0;
            infoTitlePadding = title.getPaddingTop();
            infoTitleTranslation = title.getTranslationY();
            infoTitleBackground = title.getBackground();
            setHeaderBackground(title, new HeaderBackdrop(title));
            try {
                Class<?> type = Class.forName("com.zing.zalo.zdesign.component.header.ZdsActionBar",
                    false, title.getClass().getClassLoader());
                java.lang.reflect.Field size = type.getDeclaredField("D");
                java.lang.reflect.Field inset = type.getDeclaredField("C");
                size.setAccessible(true);
                inset.setAccessible(true);
                originalInfoNativeHeight = size.getInt(title);
                originalInfoNativeInset = inset.getBoolean(title);
                infoNativeHeight = size;
                infoNativeInset = inset;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                android.util.Log.w("ZenFoldMessages", "Could not read information header dimensions", failure);
            }
        }
        if (title == null) return;
        try {
            if (infoNativeHeight != null && (infoNativeHeight.getInt(title) != height
                    || infoNativeInset.getBoolean(title))) {
                infoNativeHeight.setInt(title, height);
                infoNativeInset.setBoolean(title, false);
                title.requestLayout();
            }
        } catch (IllegalAccessException failure) {
            android.util.Log.w("ZenFoldMessages", "Could not size information header", failure);
        }
        setChatHeaderSize(title, height, 0, 0);
    }

    private void alignComposer(View composer, View chat, View dock, boolean editing) {
        float original = translations.computeIfAbsent(composer, View::getTranslationY);
        float target = original;
        if (composer.getHeight() <= 0) return;
        composer.getLocationOnScreen(location);
        float composerTop = location[1] - composer.getTranslationY();
        if (!editing && dock != null && dock.isShown() && dock.getHeight() > 0
                && ZenLiquidGlass.isActive(composer.getContext())) {
            dock.getLocationOnScreen(location);
            float dockCenterY = location[1] + dock.getHeight() / 2f;
            target = dockCenterY - composer.getHeight() / 2f - composerTop;
        } else {
            chat.getLocationOnScreen(location);
            int bottom = location[1] + chat.getHeight();
            target = Math.min(target, bottom - composerTop - composer.getHeight());
        }
        if (composer.getTranslationY() != target) composer.setTranslationY(target);
    }

    private void alignPhotoPicker(View composer, View dragHost, View grid) {
        if (pickerDragHost != dragHost) {
            restorePickerHostPosition();
            restorePhotoPanelPosition();
            pickerDragHost = dragHost;
            pickerRestPosition = dragHost.getTranslationY();
            dragHost.addOnLayoutChangeListener(pickerHostLayout);
        }
        float nativePosition = dragHost.getTranslationY();
        // The host translation belongs to the native drag. Move its layout bounds instead.
        if (nativePosition > pickerRestPosition + 1f) return;
        pickerRestPosition = Math.min(pickerRestPosition, nativePosition);
        if (composer == null || grid == null || !containsView(dragHost, grid) || !composer.isShown()
                || composer.getHeight() <= 0 || grid.getHeight() <= 0) return;
        composer.getLocationInWindow(location);
        int composerBottom = location[1] + composer.getHeight();
        int composerTop = location[1];
        grid.getLocationInWindow(location);
        // Once the picker is pulled up far enough that its grid starts above the composer, fade the composer
        // away instead of letting the grid slide underneath it.
        setComposerFaded(composer, location[1] - pickerLayoutOffset < composerTop);
        int offset = Math.min(0, composerBottom - (location[1] - pickerLayoutOffset));
        if (offset != pickerLayoutOffset) {
            dragHost.offsetTopAndBottom(offset - pickerLayoutOffset);
            pickerLayoutOffset = offset;
        }
    }

    private void restorePickerHostPosition() {
        if (pickerDragHost == null) return;
        pickerDragHost.removeOnLayoutChangeListener(pickerHostLayout);
        if (pickerLayoutOffset != 0) pickerDragHost.offsetTopAndBottom(-pickerLayoutOffset);
        pickerLayoutOffset = 0;
        pickerDragHost = null;
    }

    private void updateStickerGap(View chat, View input, View panelTop) {
        if (stickerGapHost != null && (stickerGapHost != chat || panelTop == null)) {
            stickerGapHost.getOverlay().remove(stickerGap);
            stickerGapHost = null;
        }
        if (chat == null || input == null || panelTop == null) return;
        input.getLocationInWindow(location);
        int top = location[1] + input.getHeight();
        panelTop.getLocationInWindow(location);
        int bottom = location[1];
        chat.getLocationInWindow(location);
        top -= location[1];
        bottom -= location[1];
        stickerGap.setBounds(0, top, chat.getWidth(), Math.max(top, bottom));
        Drawable background = panelTop.getBackground();
        int color = background instanceof android.graphics.drawable.ColorDrawable
            ? ((android.graphics.drawable.ColorDrawable) background).getColor() : 0;
        if (android.graphics.Color.alpha(color) != 255) {
            color = ZaloUi.isDarkMode(chat.getContext()) ? 0xFF202020 : 0xFFFFFFFF;
        }
        if (stickerGap.getColor() != color) stickerGap.setColor(color);
        if (stickerGapHost == null) {
            chat.getOverlay().add(stickerGap);
            stickerGapHost = chat;
        }
    }

    private void alignInputPanel(View composer, View panel, View panelTop, boolean stickerPanel) {
        if (alignedPhotoPanel != panel) {
            restorePhotoPanelPosition();
            alignedPhotoPanel = panel;
        }
        if (panel == null || composer == null || !composer.isShown()) return;
        if (visible(panelTop) == null || panelTop.getHeight() <= 0) return;
        composer.getLocationOnScreen(location);
        int composerBottom = location[1] + composer.getHeight();
        panelTop.getLocationOnScreen(location);
        float gap = location[1] - photoPanelOffset - composerBottom;
        float offset = gap > 0 && (stickerPanel || gap <= dp(120)) ? -gap : 0f;
        if (Math.abs(photoPanelOffset - offset) >= 1f) {
            panel.setTranslationY(panel.getTranslationY() - photoPanelOffset + offset);
            photoPanelOffset = offset;
        }
    }

    /**
     * Fades the composer while the photo picker is expanded over it, and restores it when the picker drops back
     * (or closes). Alpha only: Zalo keeps laying the composer out underneath, so reopening is instant.
     */
    private void setComposerFaded(View composer, boolean faded) {
        if (composer == null) return;
        if (faded) {
            if (fadedComposer != null && fadedComposer != composer) fadedComposer.setAlpha(1f);
            fadedComposer = composer;
            if (composer.getAlpha() != 0f) composer.setAlpha(0f);
        } else if (fadedComposer == composer) {
            fadedComposer = null;
            if (composer.getAlpha() != 1f) composer.setAlpha(1f);
        }
    }

    private void restorePhotoPanelPosition() {
        if (fadedComposer != null) {
            fadedComposer.setAlpha(1f);
            fadedComposer = null;
        }
        if (alignedPhotoPanel != null && photoPanelOffset != 0f) {
            alignedPhotoPanel.setTranslationY(alignedPhotoPanel.getTranslationY() - photoPanelOffset);
        }
        alignedPhotoPanel = null;
        photoPanelOffset = 0f;
    }

    private void expandAttachmentGrid(View grid, View composer, ViewGroup chat) {
        if (attachmentGrid != grid) {
            if (attachmentGrid != null) {
                setAttachmentHeight(attachmentGrid, attachmentGridHeight);
                attachmentGrid.setTranslationY(attachmentGridTranslation);
                if (attachmentHost != null) attachmentHost.setTranslationY(attachmentHostTranslation);
            }
            if (grid != null && grid.getLayoutParams() == null) grid = null;
            attachmentGrid = grid;
            attachmentHost = null;
            if (grid == null) return;
            attachmentGridHeight = grid.getLayoutParams().height;
            attachmentGridTranslation = grid.getTranslationY();
        }
        if (grid == null || composer == null || !composer.isShown()
                || !chat.getLocalVisibleRect(attachmentVisibleBounds)) return;
        chat.getLocationInWindow(location);
        int bottom = location[1] + attachmentVisibleBounds.bottom;
        WindowInsets insets = frame.getRootWindowInsets();
        if (insets != null && Build.VERSION.SDK_INT >= 30) {
            View root = frame.getRootView();
            root.getLocationInWindow(location);
            bottom = Math.min(bottom, location[1] + root.getHeight()
                - insets.getInsets(WindowInsets.Type.navigationBars()).bottom);
        }
        composer.getLocationInWindow(location);
        int composerBottom = location[1] + composer.getHeight();
        if (bottom <= composerBottom) return;
        if (attachmentHost == null) {
            View host = grid;
            while (host.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) host.getParent();
                if (parent.getClipChildren()) parent.setClipChildren(false);
                if (parent.getClipToPadding()) parent.setClipToPadding(false);
                if (parent == chat || containsView(parent, composer)) break;
                parent.getLocationInWindow(location);
                if (location[1] < composerBottom - dp(2)) break;
                host = parent;
            }
            if (host instanceof ViewGroup hostGroup) {
                if (hostGroup.getClipChildren()) hostGroup.setClipChildren(false);
                if (hostGroup.getClipToPadding()) hostGroup.setClipToPadding(false);
            }
            if (grid instanceof ViewGroup gridGroup) {
                if (gridGroup.getClipChildren()) gridGroup.setClipChildren(false);
                if (gridGroup.getClipToPadding()) gridGroup.setClipToPadding(false);
            }
            attachmentHost = host;
            attachmentHostTranslation = host.getTranslationY();
        }
        grid.getLocationInWindow(location);
        float appliedOffset = attachmentHost.getTranslationY() - attachmentHostTranslation;
        int nativeTop = location[1] - Math.round(appliedOffset);
        float target = attachmentHostTranslation + composerBottom - nativeTop;
        if (attachmentHost.getTranslationY() != target) attachmentHost.setTranslationY(target);
        setAttachmentHeight(grid, bottom - composerBottom);
    }

    private static boolean containsView(View ancestor, View child) {
        for (android.view.ViewParent parent = child == null ? null : child.getParent(); parent instanceof View;
                parent = parent.getParent()) {
            if (parent == ancestor) return true;
        }
        return false;
    }

    private static View composerInputBar(View composer) {
        if (composer == null) return null;
        View input = find(composer, "msg_field");
        for (View child = input; child != null && child != composer;
                child = child.getParent() instanceof View ? (View) child.getParent() : null) {
            if (child.getClass().getName().equals("com.zing.zalo.ui.chat.widget.inputbar.ChatInputBar")) {
                return child;
            }
        }
        return composer;
    }

    private static void setAttachmentHeight(View view, int height) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params != null && params.height != height) {
            params.height = height;
            view.setLayoutParams(params);
        }
    }

    private int availableIconWidth(View chat, View icons, int width) {
        if (icons == null || icons.getWidth() <= 0) return width;
        chat.getLocationInWindow(location);
        int right = location[0] + width - chat.getPaddingRight();
        icons.getLocationInWindow(location);
        int available = right - location[0];
        return available > 0 ? Math.min(width, available) : width;
    }

    private void fitPickerCells(View list, int columnWidth, int columns, boolean square) {
        if (!(list instanceof ViewGroup) || !list.isShown() || list.getWidth() <= 0 || columnWidth <= 0) return;
        ViewGroup grid = (ViewGroup) list;
        int available = Math.min(list.getWidth(), columnWidth) - list.getPaddingLeft() - list.getPaddingRight();
        if (available < columns) return;
        int cell = available / columns;
        for (int i = 0; i < grid.getChildCount(); i++) {
            View child = grid.getChildAt(i);
            ViewGroup.LayoutParams params = child.getLayoutParams();
            if (params == null) continue;
            int limit = cell;
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
                limit -= margins.leftMargin + margins.rightMargin;
            }
            if (limit <= 0) continue;
            int[] original = pickerCellSizes.get(child);
            int width = original == null ? params.width : original[0];
            int height = original == null ? params.height : original[1];
            int nextWidth = width > limit ? limit : width;
            int nextHeight = square && height > limit ? limit : height;
            if (params.width == nextWidth && params.height == nextHeight) continue;
            if (original == null) pickerCellSizes.put(child, new int[] {width, height});
            params.width = nextWidth;
            params.height = nextHeight;
            child.setLayoutParams(params);
        }
    }

    private void fitPickerViewport(View view, int columnWidth) {
        if (view == null || columnWidth <= 0) return;
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null) return;
        int width = columnWidth;
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            width -= margins.leftMargin + margins.rightMargin;
        }
        if (width <= 0 || params.width == width) return;
        pickerCellSizes.putIfAbsent(view, new int[] {params.width, params.height});
        params.width = width;
        view.setLayoutParams(params);
    }

    private void fitEmojiCells(View list, int columnWidth) {
        if (!(list instanceof ViewGroup) || columnWidth <= 0) return;
        fitPickerViewport(list, columnWidth);
        ViewGroup grid = (ViewGroup) list;
        int available = Math.min(grid.getWidth(), columnWidth) - grid.getPaddingLeft() - grid.getPaddingRight();
        if (available < 7) return;
        boolean legacy = list instanceof android.widget.AbsListView;
        for (int i = 0; i < grid.getChildCount(); i++) {
            View child = grid.getChildAt(i);
            if (legacy) {
                if (!(child instanceof ViewGroup) || ((ViewGroup) child).getChildCount() != 7) continue;
                ViewGroup row = (ViewGroup) child;
                int rowWidth = available - row.getPaddingLeft() - row.getPaddingRight();
                for (int slot = 0; slot < 7; slot++) {
                    sizeEmojiCell(row.getChildAt(slot), rowWidth / 7 + (slot < rowWidth % 7 ? 1 : 0));
                }
            } else {
                ViewGroup.LayoutParams params = child.getLayoutParams();
                if (params == null) continue;
                try {
                    java.lang.reflect.Field span = params.getClass().getDeclaredField("f");
                    span.setAccessible(true);
                    if (span.getInt(params) != 1) continue;
                } catch (ReflectiveOperationException ignored) {
                    continue;
                }
                sizeEmojiCell(child, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        }
    }

    private void sizeEmojiCell(View child, int width) {
        ViewGroup.LayoutParams params = child.getLayoutParams();
        if (params == null || width == 0) return;
        if (width > 0 && params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            width = Math.max(1, width - margins.leftMargin - margins.rightMargin);
        }
        if (params.width == width) return;
        pickerCellSizes.putIfAbsent(child, new int[] {params.width, params.height});
        params.width = width;
        child.setLayoutParams(params);
    }

    private void fitStickerGrids(View chat, View view, View emojiList, int columnWidth) {
        if (!(view instanceof ViewGroup) || !view.isShown()) return;
        int columns = nativeGridColumns(view, 0);
        if (view == emojiList) return;
        if (columns > 0) {
            int width = availableIconWidth(chat, view, columnWidth);
            fitPickerViewport(view, width);
            fitPickerCells(view, width, columns, false);
            return;
        }
        ViewGroup parent = (ViewGroup) view;
        for (int i = 0; i < parent.getChildCount(); i++) {
            fitStickerGrids(chat, parent.getChildAt(i), emojiList, columnWidth);
        }
    }

    private static int nativeGridColumns(View view, int fallback) {
        if (view instanceof android.widget.GridView) {
            return Math.max(1, ((android.widget.GridView) view).getNumColumns());
        }
        if (view == null) return fallback;
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (!type.getName().equals("androidx.recyclerview.widget.RecyclerView")) continue;
            try {
                Object manager = type.getMethod("getLayoutManager").invoke(view);
                if (manager == null) return fallback;
                Class<?> grid = Class.forName("androidx.recyclerview.widget.GridLayoutManager",
                    false, manager.getClass().getClassLoader());
                if (grid.isInstance(manager)) return Math.max(1, grid.getField("G").getInt(manager));
                Class<?> staggered = Class.forName("androidx.recyclerview.widget.StaggeredGridLayoutManager",
                    false, manager.getClass().getClassLoader());
                return staggered.isInstance(manager) ? Math.max(1, staggered.getField("p").getInt(manager)) : fallback;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    private void updateEmojiColumns(View list) {
        try {
            Class<?> recycler = list == null ? null : Class.forName("androidx.recyclerview.widget.RecyclerView",
                false, list.getClass().getClassLoader());
            Object manager = recycler != null && recycler.isInstance(list)
                ? recycler.getMethod("getLayoutManager").invoke(list) : null;
            if (manager == emojiLayoutManager) {
                if (manager != null && manager.getClass().getField("G").getInt(manager) != 7) {
                    manager.getClass().getMethod("H1", int.class).invoke(manager, 7);
                }
                return;
            }
            if (emojiLayoutManager != null) {
                emojiLayoutManager.getClass().getMethod("H1", int.class)
                    .invoke(emojiLayoutManager, originalEmojiColumns);
                emojiLayoutManager = null;
            }
            if (manager == null) return;
            Class<?> grid = Class.forName("androidx.recyclerview.widget.GridLayoutManager",
                false, manager.getClass().getClassLoader());
            if (!grid.isInstance(manager)) return;
            java.lang.reflect.Field span = grid.getDeclaredField("G");
            span.setAccessible(true);
            originalEmojiColumns = span.getInt(manager);
            grid.getMethod("H1", int.class).invoke(manager, 7);
            emojiLayoutManager = manager;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("ZenFoldMessages", "Could not resize the emoji grid", failure);
        }
    }

    private void restorePickerCells() {
        pickerCellSizes.forEach((child, size) -> {
            ViewGroup.LayoutParams params = child.getLayoutParams();
            if (params == null) return;
            params.width = size[0];
            params.height = size[1];
            child.setLayoutParams(params);
        });
        pickerCellSizes.clear();
    }

    private void updateStatus(View column, boolean previewOpen) {
        if (Build.VERSION.SDK_INT < 30) return;
        Activity activity = ZaloEnv.activityOf(frame.getContext());
        if (activity == null) return;
        if (ZenLiquidGlass.isActive(frame.getContext())) {
            Window w = activity.getWindow();
            if (w != null && Build.VERSION.SDK_INT >= 30) {
                w.setDecorFitsSystemWindows(false);
            }
            if (status != null && decor != null) {
                decor.getOverlay().remove(status);
                status = null;
            }
            if (upperColumnShadow.getAlpha() != 0) upperColumnShadow.setAlpha(0);
            if (leftPaneHeader != null && leftPaneHeader.getBackground() != null) {
                leftPaneHeader.setBackgroundColor(Color.TRANSPARENT);
            }
            if (leftPaneHeader != null) {
                for (android.view.ViewParent p = leftPaneHeader.getParent(); p instanceof View pv && pv != frame; p = pv.getParent()) {
                    if (pv.getBackground() != null) pv.setBackgroundColor(Color.TRANSPARENT);
                }
            }
            if (frame.getPaddingTop() != 0) {
                frame.setPadding(frame.getPaddingLeft(), 0, frame.getPaddingRight(), frame.getPaddingBottom());
            }
            if (frame.getBackground() != null) frame.setBackgroundColor(Color.TRANSPARENT);
            ZenLiquidGlass.applyTransparentSystemBars(activity, ZaloUi.isDarkMode(frame.getContext()));
            return;
        }
        WindowInsets insets = frame.getRootWindowInsets();
        if (insets == null
                || !(activity.getWindow().getDecorView() instanceof ViewGroup)) return;
        int top = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top;
        if (top <= 0) return;
        if (status == null) {
            if (previewOpen) return;
            window = activity.getWindow();
            decor = (ViewGroup) window.getDecorView();
            statusColor = window.getStatusBarColor();
            statusContrastEnforced = window.isStatusBarContrastEnforced();
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) statusAppearance = controller.getSystemBarsAppearance();
            status = new HeaderBackdrop(column);
            decor.getOverlay().add(status);
            decor.getOverlay().add(upperColumnShadow);
            decor.getViewTreeObserver().addOnPreDrawListener(hideStatusBeforePhotoFrame);
            upperColumnShadow.setAlpha(255);
            window.setStatusBarColor(android.graphics.Color.TRANSPARENT);
        }
        if (status.getBounds().width() != decor.getWidth() || status.getBounds().height() != top) {
            status.setBounds(0, 0, decor.getWidth(), top);
        }
        column.getLocationInWindow(location);
        int edge = location[0] + column.getWidth() + 1;
        int listTop = location[1];
        decor.getLocationInWindow(location);
        edge -= location[0];
        int decorLeft = location[0];
        int decorTop = location[1];
        FoldMessages.EmptyArtwork artwork = FoldMessages.emptyArtworkForStatus(column);
        int artworkTop = 0;
        if (artwork != null) {
            artwork.getLocationInWindow(location);
            artworkTop = Math.max(top, location[1] - decorTop);
            artwork.setTopExtension(artworkTop);
        }
        status.setArtwork(artwork, artwork == null ? 0 : location[0] - decorLeft, artworkTop);
        FoldMessages.setStatusArtworkInvalidator(column, this::invalidateSlidingHeader);
        boolean enforceContrast = !previewOpen && artwork == null && statusContrastEnforced;
        if (window.isStatusBarContrastEnforced() != enforceContrast) {
            window.setStatusBarContrastEnforced(enforceContrast);
        }
        if (window.getStatusBarColor() != Color.TRANSPARENT) {
            window.setStatusBarColor(Color.TRANSPARENT);
        }
        if (ZenLiquidGlass.isActive(frame.getContext())) {
            upperColumnShadow.setAlpha(0);
            if (window.getStatusBarColor() != Color.TRANSPARENT) {
                window.setStatusBarColor(Color.TRANSPARENT);
            }
            ZenLiquidGlass.applyTransparentSystemBars(activity, ZaloUi.isDarkMode(frame.getContext()));
            return;
        }
        upperColumnShadow.setBounds(edge, 0, Math.min(edge + dp(5), decor.getWidth()),
            Math.max(top, listTop - decorTop));
        WindowInsetsController controller = window.getInsetsController();
        int flag = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
        if (controller != null && !previewOpen && (controller.getSystemBarsAppearance() & flag) != 0) {
            controller.setSystemBarsAppearance(0, flag);
        }
        if (previewOpen) {
            hidePhotoStatus();
            return;
        }
        int alpha = 255;
        if (statusTargetAlpha == alpha) return;
        statusTargetAlpha = alpha;
        if (statusFade != null) statusFade.cancel();
        HeaderBackdrop backdrop = status;
        statusFade = android.animation.ValueAnimator.ofInt(backdrop.getAlpha(), alpha);
        statusFade.setDuration(160);
        statusFade.addUpdateListener(animation -> {
            int opacity = (Integer) animation.getAnimatedValue();
            backdrop.setAlpha(opacity);
            upperColumnShadow.setAlpha(opacity);
        });
        statusFade.start();
    }

    private final android.view.ViewTreeObserver.OnPreDrawListener hideStatusBeforePhotoFrame = () -> {
        if (status != null && isPhotoPreviewOpen()) hidePhotoStatus();
        return true;
    };

    private void hidePhotoStatus() {
        if (statusFade != null) {
            statusFade.cancel();
            statusFade = null;
        }
        statusTargetAlpha = 0;
        status.setAlpha(0);
        upperColumnShadow.setAlpha(0);
        if (window.getStatusBarColor() != Color.TRANSPARENT) window.setStatusBarColor(Color.TRANSPARENT);
        if (window.isStatusBarContrastEnforced()) window.setStatusBarContrastEnforced(false);
    }

    void fadeStatusForPhotoEditor() {
        if (status != null && listColumn != null) updateStatus(listColumn, true);
    }

    private boolean isPhotoPreviewOpen() {
        View preview = find(frame.getRootView(), "media_view_pager");
        return preview != null && preview.isShown() && preview.getParent() instanceof View
            && find((View) preview.getParent(), "photo_gallery_background") != null;
    }

    private void updatePhotoHeaderOffset(View column, boolean previewOpen) {
        if (!previewOpen || chatHeader == null || !chatHeader.isShown()) {
            removePhotoHeaderGap();
            return;
        }
        chatHeader.getLocationInWindow(location);
        int rightHeaderTop = location[1];
        actionBar.getLocationInWindow(location);
        photoHeaderOffset = Math.max(0, rightHeaderTop - location[1]);
        if (photoHeaderOffset > 0f) actionBar.setTranslationY(actionBar.getTranslationY() + photoHeaderOffset);
        frame.getLocationInWindow(location);
        int gapBottom = rightHeaderTop - location[1];
        if (gapBottom <= 0) {
            removePhotoHeaderGap();
            return;
        }
        if (photoHeaderGap == null) {
            photoHeaderGap = new HeaderBackdrop(column);
            frame.getOverlay().add(photoHeaderGap);
        }
        photoHeaderGap.setBounds(0, 0, frame.getWidth(), gapBottom);
    }

    private void clearPhotoHeaderOffset() {
        if (photoHeaderOffset == 0f) return;
        actionBar.setTranslationY(actionBar.getTranslationY() - photoHeaderOffset);
        photoHeaderOffset = 0f;
    }

    private void removePhotoHeaderGap() {
        if (photoHeaderGap != null) frame.getOverlay().remove(photoHeaderGap);
        photoHeaderGap = null;
    }

    private void updateInfoPanel(View panel) {
        if (infoPanel != panel) {
            if (infoPanel != null) {
                if (infoPanel.getBackground() == infoPanelSurface) {
                    setHeaderBackground(infoPanel, infoPanelBackground);
                }
            }
            infoPanel = panel;
            infoPanelBackground = panel == null ? null : panel.getBackground();
            infoPanelSurface = panel == null ? null : new android.graphics.drawable.ColorDrawable();
        }
        if (panel == null || !panel.isShown()) return;
        int color = ZaloUi.isDarkMode(panel.getContext()) ? 0xFF191919 : 0xFFFFFFFF;
        if (infoPanelSurface.getColor() != color) infoPanelSurface.setColor(color);
        if (panel.getBackground() != infoPanelSurface) {
            infoPanelBackground = panel.getBackground();
            setHeaderBackground(panel, infoPanelSurface);
        }
    }

    void reset() {
        clearPickerTitleOverlay();
        visiblePickerHeader = null;
        pickerTitleFrame = null;
        pickerTitleText = null;
        updateSelectionChrome(null, null, 0);
        updateStickerGap(null, null, null);
        updatePickerHeader(null);
        restorePickerHostPosition();
        if (fadedComposer != null) {
            fadedComposer.setAlpha(1f);
            fadedComposer = null;
        }
        if (listColumn != null) {
            FoldMessages.chatColumnFor(listColumn, 0);
            listColumn = null;
            setActionBarSize(actionBarWidth, actionBarHeight);
            setHeaderBackground(actionBar, actionBarBackground);
            actionBarBackground = null;
            pager.setTranslationY(pagerTranslation);
            extraHeight = 0;
            frame.requestLayout();
        }
        updateChatHeader(null, null, null, 0);
        alignSearchBar(null, null);
        updateLeftPaneHeader(null);
        alignInfoTitle(null, 0);
        insetMessageList(null);
        updateInfoPanel(null);
        restorePhotoPanelPosition();
        expandAttachmentGrid(null, null, null);
        updateEmojiColumns(null);
        restorePickerCells();
        translations.forEach(View::setTranslationY);
        translations.clear();
        clearPhotoHeaderOffset();
        removePhotoHeaderGap();
        restoreStatus();
    }

    void restoreStatus() {
        if (statusFade != null) {
            statusFade.cancel();
            statusFade = null;
        }
        statusTargetAlpha = 255;
        if (status != null) {
            FoldMessages.setStatusArtworkInvalidator(status.source, null);
            if (decor.getViewTreeObserver().isAlive()) {
                decor.getViewTreeObserver().removeOnPreDrawListener(hideStatusBeforePhotoFrame);
            }
            decor.getOverlay().remove(upperColumnShadow);
            decor.getOverlay().remove(status);
            window.setStatusBarColor(statusColor);
            window.setStatusBarContrastEnforced(statusContrastEnforced);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) controller.setSystemBarsAppearance(statusAppearance,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            status = null;
            decor = null;
            window = null;
        }
    }

    private int dp(int value) {
        return Math.round(value * frame.getResources().getDisplayMetrics().density);
    }

    private static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static View visible(View view) {
        return view != null && view.isShown() ? view : null;
    }

    private void updateSelectionChrome(View toolbar, View actions, int height) {
        if (toolbar == null) actions = null;
        if (selectionChrome != null && (selectionChrome.toolbar != toolbar || selectionChrome.actions != actions)) {
            selectionChrome.restore();
            selectionChrome = null;
        }
        if (toolbar == null || !(toolbar.getParent() instanceof View) || toolbar.getLayoutParams() == null) return;
        if (selectionChrome == null) selectionChrome = new SelectionChrome(toolbar, actions);
        selectionChrome.apply(height, dp(8));
    }

    private static final class SelectionChrome {
        private final View toolbar, host, actions;
        private final Drawable originalBackground;
        private final HeaderBackdrop backdrop;
        private final int toolbarHeight, hostTop, actionsStart, actionsEnd;
        private final android.widget.TextView count;
        private final android.content.res.ColorStateList countColors;
        private final android.widget.ImageView close;
        private final ColorFilter closeFilter;

        SelectionChrome(View toolbar, View actions) {
            this.toolbar = toolbar;
            this.actions = actions;
            host = (View) toolbar.getParent();
            originalBackground = host.getBackground();
            backdrop = new HeaderBackdrop(toolbar);
            toolbarHeight = toolbar.getLayoutParams().height;
            hostTop = host.getPaddingTop();
            actionsStart = actions == null ? 0 : actions.getPaddingStart();
            actionsEnd = actions == null ? 0 : actions.getPaddingEnd();
            View label = find(toolbar, "tv_selection_count");
            count = label instanceof android.widget.TextView ? (android.widget.TextView) label : null;
            countColors = count == null ? null : count.getTextColors();
            View button = find(toolbar, "btn_back");
            close = button instanceof android.widget.ImageView ? (android.widget.ImageView) button : null;
            closeFilter = close == null ? null : close.getColorFilter();
            if (count != null) count.setTextColor(Color.WHITE);
            if (close != null) close.setColorFilter(Color.WHITE);
        }

        void apply(int height, int inset) {
            if (host.getBackground() != backdrop) setHeaderBackground(host, backdrop);
            if (host.getPaddingTop() != 0) setHostTop(0);
            setToolbarHeight(height);
            if (actions != null) setActionInsets(Math.max(actionsStart, inset), Math.max(actionsEnd, inset));
        }

        void restore() {
            if (host.getBackground() == backdrop) setHeaderBackground(host, originalBackground);
            setHostTop(hostTop);
            setToolbarHeight(toolbarHeight);
            if (actions != null) setActionInsets(actionsStart, actionsEnd);
            if (count != null) count.setTextColor(countColors);
            if (close != null) close.setColorFilter(closeFilter);
        }

        private void setHostTop(int top) {
            host.setPaddingRelative(host.getPaddingStart(), top, host.getPaddingEnd(), host.getPaddingBottom());
        }

        private void setToolbarHeight(int height) {
            ViewGroup.LayoutParams params = toolbar.getLayoutParams();
            if (params == null || params.height == height) return;
            params.height = height;
            toolbar.setLayoutParams(params);
        }

        private void setActionInsets(int start, int end) {
            if (actions.getPaddingStart() != start || actions.getPaddingEnd() != end) {
                actions.setPaddingRelative(start, actions.getPaddingTop(), end, actions.getPaddingBottom());
            }
        }
    }

    private void setActionBarSize(int width, int height) {
        ViewGroup.LayoutParams params = actionBar.getLayoutParams();
        if (params == null || (params.width == width && params.height == height)) return;
        params.width = width;
        params.height = height;
        actionBar.setLayoutParams(params);
    }

    private void updateChatHeader(ViewGroup column, View header, View source, int height) {
        if (source == null) header = null;
        if (chatHeader != header) {
            clearChatHeaderGap();
            headerClipToPadding.forEach(ViewGroup::setClipToPadding);
            headerClipToPadding.clear();
            if (chatHeader != null) {
                headerActionSizes.forEach(View::setLayoutParams);
                headerActionSizes.clear();
                headerActionOffsets.forEach(View::setTranslationX);
                headerActionOffsets.clear();
                headerActionGravity.forEach(android.widget.LinearLayout::setGravity);
                headerActionGravity.clear();
                if (chatHeader.getBackground() == chatHeaderBackdrop) {
                    setHeaderBackground(chatHeader, chatHeaderBackground);
                }
                setChatHeaderSize(chatHeader, chatHeaderHeight, chatHeaderTopMargin, chatHeaderPaddingTop);
                restoreNativeHeaderSize(chatHeader);
                chatHeader.setTranslationY(chatHeaderTranslationY);
            }
            chatHeader = header;
            chatHeaderBackground = header == null ? null : header.getBackground();
            chatHeaderBackdrop = header == null ? null : new HeaderBackdrop(source);
            if (header != null) {
                ViewGroup.LayoutParams params = header.getLayoutParams();
                chatHeaderHeight = params.height;
                chatHeaderTopMargin = params instanceof ViewGroup.MarginLayoutParams
                    ? ((ViewGroup.MarginLayoutParams) params).topMargin : 0;
                chatHeaderPaddingTop = header.getPaddingTop();
                chatHeaderTranslationY = header.getTranslationY();
                setHeaderBackground(header, chatHeaderBackdrop);
                applyNativeHeaderSize(header, height);
            }
        }
        if (header == null) return;
        if (header.getBackground() != chatHeaderBackdrop) {
            chatHeaderBackground = header.getBackground();
            setHeaderBackground(header, chatHeaderBackdrop);
        }
        boolean timeline = FoldMessages.isTimelineDetail(column)
            && "zen_fold_dock_detail_header".equals(header.getTag());
        enforceNativeHeaderSize(header, height);
        centerHeaderContent(find(header, "actionbar_leading_container"));
        centerHeaderContent(find(header, "title_container"));
        if (!FoldMessages.isSettingsDetail(column) && !FoldMessages.isPersonalToolDetail(column)
                && FoldMessages.sharedMediaPane(column) == null) {
            compactChatActions(column, header);
        }
        if (!timeline) setChatHeaderSize(header, height, 0, 0);
        if (!header.isShown() || header.getHeight() <= 0) return;
        actionBar.getLocationInWindow(location);
        int desiredTop = statusSafeTop(location[1]);
        header.getLocationInWindow(location);
        int nativeTop = location[1] - Math.round(header.getTranslationY());
        column.getLocationInWindow(location);
        int columnTop = location[1];
        int visibleTop = Math.max(desiredTop, columnTop);
        for (android.view.ViewParent node = header.getParent(); node instanceof ViewGroup && node != column;
                node = node.getParent()) {
            ViewGroup parent = (ViewGroup) node;
            parent.getLocationInWindow(location);
            int parentTop = location[1];
            if (parent.getClipToPadding() && visibleTop < parentTop + parent.getPaddingTop()) {
                headerClipToPadding.putIfAbsent(parent, true);
                parent.setClipToPadding(false);
            }
            visibleTop = Math.max(visibleTop, parentTop);
        }
        if (timeline) {
            View avatarHeader = FoldMessages.leftPaneHeader(listColumn);
            if (avatarHeader == null || !avatarHeader.isShown() || avatarHeader.getHeight() <= 0) {
                avatarHeader = actionBar;
            }
            avatarHeader.getLocationInWindow(location);
            int avatarBottom = location[1] + avatarHeader.getHeight();
            setChatHeaderSize(header, Math.max(1, avatarBottom - visibleTop), 0, 0);
        }
        float shift = visibleTop - nativeTop;
        if (header.getTranslationY() != shift) header.setTranslationY(shift);
        if (visibleTop > desiredTop) {
            column.getLocationInWindow(location);
            int columnLeft = location[0];
            frame.getLocationInWindow(location);
            int left = columnLeft - location[0];
            int top = Math.max(0, desiredTop - location[1]);
            if (chatHeaderGap == null) {
                chatHeaderGap = new HeaderBackdrop(source);
                chatHeaderGap.slideColumn = listColumn;
                chatHeaderGapHost = frame;
                frame.getOverlay().add(chatHeaderGap);
            }
            chatHeaderGap.setBounds(left, top, left + column.getWidth(), visibleTop - location[1]);
        } else {
            clearChatHeaderGap();
        }
    }

    private void invalidateSlidingHeader() {
        if (status != null) status.invalidateSelf();
        if (chatHeaderGap != null) chatHeaderGap.invalidateSelf();
    }

    private void clearChatHeaderGap() {
        if (chatHeaderGapHost != null) {
            chatHeaderGapHost.getOverlay().remove(chatHeaderGap);
            chatHeaderGapHost = null;
            chatHeaderGap = null;
        }
    }

    private void compactChatActions(View column, View header) {
        View drawer = FoldMessages.chatDrawerButton(column);
        View trailing = drawer != null && drawer.getParent() instanceof android.widget.LinearLayout row
            ? row : find(header, "actionbar_trailing_container");
        if (!(trailing instanceof android.widget.LinearLayout)) {
            try {
                Object nativeTrailing = header.getClass().getMethod("getTrailingContainer").invoke(header);
                if (nativeTrailing instanceof View view) trailing = view;
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        if (!(trailing instanceof android.widget.LinearLayout row)) return;
        int desired = android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL;
        if (row.getGravity() != desired) {
            headerActionGravity.putIfAbsent(row, row.getGravity());
            row.setGravity(desired);
        }
        row.setMinimumWidth(0);
        if (row.getPaddingStart() != 0 || row.getPaddingEnd() != 0) {
            row.setPaddingRelative(0, row.getPaddingTop(), 0, row.getPaddingBottom());
        }
        ViewGroup.LayoutParams rowLp = row.getLayoutParams();
        if (rowLp != null && rowLp.width != ViewGroup.LayoutParams.WRAP_CONTENT) {
            headerActionSizes.putIfAbsent(row, rowLp instanceof android.widget.LinearLayout.LayoutParams llp
                ? new android.widget.LinearLayout.LayoutParams(llp)
                : new android.widget.LinearLayout.LayoutParams(rowLp.width, rowLp.height));
            rowLp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            row.setLayoutParams(rowLp);
        }
        compactActionRow(row);
        if (row.isLayoutRequested()) return;

        // Locate leftmost and rightmost visible action buttons (call, video, recording list, drawer)
        int firstActionLeft = Integer.MAX_VALUE;
        int lastActionRight = Integer.MIN_VALUE;
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || child.getWidth() <= 0 || child instanceof android.widget.Space) continue;
            child.getLocationInWindow(location);
            if (location[0] < firstActionLeft) firstActionLeft = location[0];
            if (location[0] + child.getWidth() > lastActionRight) lastActionRight = location[0] + child.getWidth();
        }
        if (drawer != null && drawer.getVisibility() == View.VISIBLE && drawer.getWidth() > 0) {
            drawer.getLocationInWindow(location);
            if (location[0] + drawer.getWidth() > lastActionRight) lastActionRight = location[0] + drawer.getWidth();
            if (location[0] < firstActionLeft) firstActionLeft = location[0];
        }
        if (lastActionRight == Integer.MIN_VALUE) return;

        // Pack all action icons flush against the right edge of the chat header
        header.getLocationInWindow(location);
        int rightEdge = location[0] + header.getWidth() - dp(3);
        float shiftDelta = rightEdge - lastActionRight;
        float offset = row.getTranslationX() + shiftDelta;
        if (Math.abs(row.getTranslationX() - offset) >= 1f) {
            headerActionOffsets.putIfAbsent(row, row.getTranslationX());
            row.setTranslationX(offset);
            firstActionLeft += Math.round(shiftDelta);
        }

        // Expand title container and inner title/subtitle TextViews to claim all freed width
        View titleContainer = find(header, "title_container");
        if (titleContainer != null && titleContainer.getLayoutParams() != null && firstActionLeft < Integer.MAX_VALUE) {
            titleContainer.getLocationInWindow(location);
            int avail = firstActionLeft - dp(6) - location[0];
            ViewGroup.LayoutParams tlp = titleContainer.getLayoutParams();
            if (avail > dp(60) && Math.abs(titleContainer.getWidth() - avail) > dp(2) && tlp.width != avail) {
                headerActionSizes.putIfAbsent(titleContainer,
                    new android.widget.LinearLayout.LayoutParams(tlp.width, tlp.height));
                tlp.width = avail;
                titleContainer.setLayoutParams(tlp);
            }
            unlockTitleTextWidth(titleContainer, avail);
        }
    }

    private static void unlockTitleTextWidth(View view, int maxWidth) {
        if (view instanceof android.widget.TextView tv) {
            if (maxWidth > 0 && tv.getMaxWidth() < maxWidth) tv.setMaxWidth(Integer.MAX_VALUE);
        } else if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                unlockTitleTextWidth(group.getChildAt(i), maxWidth);
            }
        }
    }

    private void centerHeaderContent(View content) {
        if (!(content instanceof android.widget.LinearLayout)) return;
        android.widget.LinearLayout row = (android.widget.LinearLayout) content;
        int gravity = row.getGravity();
        if ((gravity & android.view.Gravity.VERTICAL_GRAVITY_MASK) == android.view.Gravity.CENTER_VERTICAL) return;
        headerActionGravity.putIfAbsent(row, gravity);
        row.setVerticalGravity(android.view.Gravity.CENTER_VERTICAL);
    }

    private void compactActionRow(android.widget.LinearLayout row) {
        if (row.getOrientation() != android.widget.LinearLayout.HORIZONTAL) return;
        row.setMinimumWidth(0);
        for (int i = 0; i < row.getChildCount(); i++) {
            View action = row.getChildAt(i);
            if (action.getVisibility() != View.VISIBLE
                    || !(action.getLayoutParams() instanceof android.widget.LinearLayout.LayoutParams)) continue;
            android.widget.LinearLayout.LayoutParams params =
                (android.widget.LinearLayout.LayoutParams) action.getLayoutParams();
            action.setMinimumWidth(0);
            int width = dp(30);
            if (action instanceof android.widget.LinearLayout) {
                compactActionRow((android.widget.LinearLayout) action);
                width = ViewGroup.LayoutParams.WRAP_CONTENT;
            } else if (action instanceof android.widget.Space) {
                width = 0;
            } else if (!action.isClickable() && !(action instanceof android.widget.ImageView)
                    && !(action instanceof ViewGroup)
                    && !action.getClass().getSimpleName().equals("ChatViewActionBarButton")) {
                continue;
            } else {
                if (action.getPaddingStart() > dp(2) || action.getPaddingEnd() > dp(2)) {
                    action.setPaddingRelative(dp(2), action.getPaddingTop(), dp(2), action.getPaddingBottom());
                }
                if (action instanceof ViewGroup vg) {
                    for (int c = 0; c < vg.getChildCount(); c++) {
                        View inner = vg.getChildAt(c);
                        inner.setMinimumWidth(0);
                        if (inner.getPaddingStart() > dp(2) || inner.getPaddingEnd() > dp(2)) {
                            inner.setPaddingRelative(dp(2), inner.getPaddingTop(), dp(2), inner.getPaddingBottom());
                        }
                    }
                }
            }
            if (params.width == width && params.weight == 0f
                    && params.getMarginStart() == 0 && params.getMarginEnd() == 0) continue;
            headerActionSizes.putIfAbsent(action, new android.widget.LinearLayout.LayoutParams(params));
            params.width = width;
            params.weight = 0f;
            params.setMarginStart(0);
            params.setMarginEnd(0);
            action.setLayoutParams(params);
        }
    }

    private void applyNativeHeaderSize(View header, int height) {
        try {
            if (isClassicActionBar(header)) {
                nativeHeaderHeight = header.getClass().getField("k");
                nativeHeaderUsesInset = header.getClass().getField("g");
                originalNativeHeaderHeight = nativeHeaderHeight.getInt(header);
                originalNativeHeaderUsesInset = nativeHeaderUsesInset.getBoolean(header);
                enforceNativeHeaderSize(header, height);
                return;
            }
            ClassLoader loader = header.getClass().getClassLoader();
            if (loader == null) loader = header.getContext().getClassLoader();
            if (loader == null) loader = FoldChrome.class.getClassLoader();
            Class<?> type = Class.forName("com.zing.zalo.zdesign.component.header.ZdsActionBar",
                false, loader);
            if (!type.isInstance(header)) return;
            java.lang.reflect.Field size = type.getDeclaredField("D");
            java.lang.reflect.Field inset = type.getDeclaredField("C");
            java.lang.reflect.Field topInset = type.getDeclaredField("E");
            size.setAccessible(true);
            inset.setAccessible(true);
            topInset.setAccessible(true);
            originalNativeHeaderHeight = size.getInt(header);
            originalNativeHeaderUsesInset = inset.getBoolean(header);
            originalNativeHeaderTopInset = topInset.getInt(header);
            nativeHeaderHeight = size;
            nativeHeaderUsesInset = inset;
            nativeHeaderTopInset = topInset;
            enforceNativeHeaderSize(header, height);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("ZenFoldMessages", "Could not adjust Zalo chat header measurement", failure);
        }
    }

    private void enforceNativeHeaderSize(View header, int height) {
        if (nativeHeaderHeight == null || nativeHeaderUsesInset == null) return;
        try {
            if (nativeHeaderHeight.getInt(header) != height || nativeHeaderUsesInset.getBoolean(header)
                    || (nativeHeaderTopInset != null && nativeHeaderTopInset.getInt(header) != 0)) {
                nativeHeaderHeight.setInt(header, height);
                nativeHeaderUsesInset.setBoolean(header, false);
                if (nativeHeaderTopInset != null) nativeHeaderTopInset.setInt(header, 0);
                header.requestLayout();
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("ZenFoldMessages", "Could not retain the chat header size", failure);
        }
    }

    private void restoreNativeHeaderSize(View header) {
        if (nativeHeaderHeight == null || nativeHeaderUsesInset == null) return;
        try {
            nativeHeaderHeight.setInt(header, originalNativeHeaderHeight);
            nativeHeaderUsesInset.setBoolean(header, originalNativeHeaderUsesInset);
            if (nativeHeaderTopInset != null) nativeHeaderTopInset.setInt(header, originalNativeHeaderTopInset);
            header.requestLayout();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("ZenFoldMessages", "Could not restore Zalo chat header measurement", failure);
        } finally {
            nativeHeaderHeight = null;
            nativeHeaderUsesInset = null;
            nativeHeaderTopInset = null;
        }
    }

    private static View findPersonalToolHeader(View view) {
        if (isClassicActionBar(view) && view.isShown()) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!child.isShown()) continue;
            View header = findPersonalToolHeader(child);
            if (header != null) return header;
        }
        return null;
    }

    private static boolean isClassicActionBar(View view) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("com.zing.zalo.zview.actionbar.ActionBar")) return true;
        }
        return false;
    }

    private static void setChatHeaderSize(View header, int height, int margin, int padding) {
        ViewGroup.LayoutParams params = header.getLayoutParams();
        boolean changed = params.height != height;
        params.height = height;
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            changed |= margins.topMargin != margin;
            margins.topMargin = margin;
        }
        if (changed) header.setLayoutParams(params);
        if (header.getPaddingTop() != padding) {
            header.setPaddingRelative(header.getPaddingStart(), padding,
                header.getPaddingEnd(), header.getPaddingBottom());
        }
    }

    static boolean hasFoldHeaderBackground(View header) {
        return header.getBackground() instanceof HeaderBackdrop;
    }

    static void setHeaderBackground(View view, Drawable background) {
        int start = view.getPaddingStart(), end = view.getPaddingEnd();
        int top = view.getPaddingTop(), bottom = view.getPaddingBottom();
        view.setBackground(background);
        view.setPaddingRelative(start, top, end, bottom);
    }

    static final class HeaderBackdrop extends Drawable {
        private final View source;
        private final int lightColor;
        private final int darkColor;
        private final Paint tint = new Paint();
        private int alpha = 255;
        private FoldMessages.EmptyArtwork artwork;
        private View slideColumn;
        private int artworkLeft;
        private int artworkTop;
        HeaderBackdrop(View source) {
            this.source = source;
            lightColor = ZaloUi.foldHeaderColor(source.getContext(), false);
            darkColor = ZaloUi.foldHeaderColor(source.getContext(), true);
        }

        void setArtwork(FoldMessages.EmptyArtwork artwork, int left, int top) {
            if (this.artwork == artwork && artworkLeft == left && artworkTop == top) return;
            this.artwork = artwork;
            artworkLeft = left;
            artworkTop = top;
            invalidateSelf();
        }

        @Override public void draw(Canvas canvas) {
            if (ZenLiquidGlass.isActive(source.getContext())) return;
            boolean dark = ZaloUi.isDarkMode(source.getContext());
            tint.setColor(dark ? darkColor : lightColor);
            tint.setAlpha(alpha);
            int exposed = artwork == null ? 0 : FoldMessages.exposedStatusArtworkWidth(source);
            if (exposed <= 0) {
                int offset = slideColumn == null ? 0 : FoldMessages.rightContentSlideOffset(slideColumn);
                canvas.drawRect(Math.min(getBounds().right, getBounds().left + offset), getBounds().top,
                    getBounds().right, getBounds().bottom, tint);
                return;
            }
            int right = artworkLeft + exposed;
            canvas.drawRect(getBounds().left, getBounds().top, artworkLeft, getBounds().bottom, tint);
            canvas.drawRect(right, getBounds().top, getBounds().right, getBounds().bottom, tint);
            int save = canvas.save();
            canvas.clipRect(artworkLeft, getBounds().top, right, getBounds().bottom);
            artwork.drawAboveView(canvas, artworkLeft, artworkTop, alpha);
            canvas.restoreToCount(save);
        }

        @Override public int getAlpha() { return alpha; }
        @Override public void setAlpha(int value) {
            if (alpha == value) return;
            alpha = value;
            invalidateSelf();
        }
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() {
            return alpha == 255 && artwork == null ? PixelFormat.OPAQUE : PixelFormat.TRANSLUCENT;
        }
    }

}
