package app.template.extension.zalo.navigation;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.ui.ZaloUi;

public final class ChatScreenGlass {
    private ChatScreenGlass() {}

    public static void attachOwner(Object chat) {
        try {
            Object root = chat.getClass().getField("I1").get(chat);
            if (root instanceof View) attach((View) root, chat, chat.getClass().getField("v4"));
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void attach(View root, Object chat, java.lang.reflect.Field drawerField) {
        if (root == null || !NezumiPrefs.glassEnabled(root.getContext(), NezumiPrefs.LIQUID_GLASS_CHAT)) return;
        View backdrop = find(root, "chatlinelist");
        View header = find(root, "zds_action_bar");
        View composer = find(root, "chat_input_bar_container");
        if (backdrop == null || header == null || !(header.getParent() instanceof FrameLayout)
                || !(composer instanceof FrameLayout)) return;
        View emoji = find(composer, "new_chat_input_btn_chat_emoji");
        View gallery = find(composer, "new_chat_input_btn_show_gallery");
        View send = find(composer, "new_chat_input_btn_chat_send");
        View editor = find(composer, "chatinput_text");
        if (emoji == null || gallery == null || send == null || editor == null) return;

        FrameLayout headerHost = (FrameLayout) header.getParent();
        FrameLayout composerHost = (FrameLayout) composer;
        if (headerHost.findViewWithTag("zen_chat_header_glass") != null) return;
        GlassStrip top = new GlassStrip(headerHost, backdrop, "zen_chat_header_glass");
        GlassStrip bottom = new GlassStrip(composerHost, backdrop, "zen_chat_composer_glass");
        backdrop.setOverScrollMode(View.OVER_SCROLL_NEVER);
        if (editor instanceof android.widget.TextView) {
            ((android.widget.TextView) editor).setCursorVisible(true);
            int inset = Math.round(9 * editor.getResources().getDisplayMetrics().density) + 8;
            editor.setPaddingRelative(editor.getPaddingStart() + inset,
                editor.getPaddingTop(), editor.getPaddingEnd(), editor.getPaddingBottom());
        }
        View more = find(composer, "new_chat_input_btn_attach");
        View voice = find(composer, "new_chat_input_btn_show_voice");
        View back = headerButton(header, "getLeadingButton");
        View title = headerButton(header, "getMiddleTitleItem");
        float density = composer.getResources().getDisplayMetrics().density;
        View subtitle = headerButton(header, "getMiddleSubTitleItem");
        int textInset = Math.round(4 * density) + 16;
        if (title != null) title.setTranslationX(title.getTranslationX() + textInset);
        if (subtitle != null) subtitle.setTranslationX(subtitle.getTranslationX() + textInset);
        java.util.WeakHashMap<View, Boolean> tintedActions = new java.util.WeakHashMap<>();
        int[] menuLocation = new int[2];
        int[] actionLocation = new int[2];
        ViewTreeObserver.OnPreDrawListener layout = () -> {
            View drawer = null;
            try {
                Object value = drawerField.get(chat);
                if (value instanceof View) drawer = (View) value;
            } catch (IllegalAccessException ignored) { }
            if (header.isShown() && header.getWidth() > 0 && header.getHeight() > 0) {
                View currentTitle = title != null && title.isShown() ? title : headerButton(header, "getMiddleTitleItem");
                View currentSubtitle = subtitle != null && subtitle.isShown() ? subtitle : headerButton(header, "getMiddleSubTitleItem");
                top.header(back, currentTitle, drawer);
                clearBackground(header);
                clearBackground(headerHost);
                if (root.hasWindowFocus()) LiquidGlassNav.applySearchStatusBar(header);
                if (!ZaloUi.isDarkMode(root.getContext())) {
                    makeHeaderTextReadable(currentTitle, density);
                    makeHeaderTextReadable(currentSubtitle, density);
                    LiquidGlassNav.ensureDarkSearchIcons(header);
                    if (back != null && !tintedActions.containsKey(back)) {
                        SearchScreenGlass.tintButton(back, android.graphics.Color.BLACK);
                        tintedActions.put(back, true);
                    }
                    if (drawer != null && drawer.getParent() instanceof android.view.ViewGroup) {
                        android.view.ViewGroup actions = (android.view.ViewGroup) drawer.getParent();
                        for (int index = 0; index < actions.getChildCount(); index++) {
                            View action = actions.getChildAt(index);
                            if (!tintedActions.containsKey(action) && tintChatIcon(action)) tintedActions.put(action, true);
                        }
                    }
                }
            } else {
                top.hide();
            }
            if (editor.isShown() && emoji.isShown() && editor.getHeight() > 0) {
                View end = send.isShown() && send.getWidth() > 0 ? send : gallery;
                if (end.isShown() && end.getWidth() > 0) {
                    compactActions(more, composer.findViewWithTag("nezumi_rich_text_aa"), voice, gallery, send);
                    restoreMicrophone(voice, Math.round(24 * density));
                    float shift = Math.round(4 * density);
                    if (drawer != null && drawer.isShown() && drawer.getWidth() > 0) {
                        drawer.getLocationInWindow(menuLocation);
                        end.getLocationInWindow(actionLocation);
                        int menuCenter = menuLocation[0] + drawer.getWidth() / 2;
                        int actionCenter = actionLocation[0] + end.getWidth() / 2 - Math.round(end.getTranslationX());
                        shift = menuCenter - actionCenter;
                    }
                    if (end.getTranslationX() != shift) end.setTranslationX(shift);
                    bottom.composer(emoji, editor, end);
                    clearBackground(composerHost);
                    clearComposerSeparator(composerHost);
                    if (!ZaloUi.isDarkMode(root.getContext())) {
                        LiquidGlassNav.ensureDarkSearchIcons(composerHost);
                        if (editor instanceof android.widget.TextView) {
                            android.widget.TextView text = (android.widget.TextView) editor;
                            if (text.getCurrentTextColor() != android.graphics.Color.BLACK) text.setTextColor(android.graphics.Color.BLACK);
                            if (text.getCurrentHintTextColor() != android.graphics.Color.BLACK) text.setHintTextColor(android.graphics.Color.BLACK);
                        }
                    }
                    if (composerHost.getParent() instanceof FrameLayout) {
                        FrameLayout wrapper = (FrameLayout) composerHost.getParent();
                        if (wrapper.getChildCount() == 1) clearBackground(wrapper);
                    }
                    for (View node = editor; node != composerHost && node != null;
                            node = node.getParent() instanceof View ? (View) node.getParent() : null) {
                        clearBackground(node);
                    }
                } else {
                    bottom.hide();
                }
            } else {
                bottom.hide();
            }
            return true;
        };
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(layout);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(layout);
            }
        });
        if (root.isAttachedToWindow()) root.getViewTreeObserver().addOnPreDrawListener(layout);
    }

    static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    static void clearBackground(View view) {
        Drawable background = view.getBackground();
        if (background != null) {
            int left = view.getPaddingLeft(), top = view.getPaddingTop();
            int right = view.getPaddingRight(), bottom = view.getPaddingBottom();
            view.setBackground(null);
            view.setPadding(left, top, right, bottom);
        }
    }

    private static void makeHeaderTextReadable(View view, float density) {
        if (!(view instanceof android.widget.TextView)) return;
        android.widget.TextView label = (android.widget.TextView) view;
        if (label.getCurrentTextColor() != android.graphics.Color.BLACK) {
            label.setTextColor(android.graphics.Color.BLACK);
        }
        float outline = Math.max(1f, density);
        if (label.getShadowRadius() != outline || label.getShadowColor() != 0xEEFFFFFF
                || label.getShadowDx() != 0f || label.getShadowDy() != 0f) {
            label.setShadowLayer(outline, 0f, 0f, 0xEEFFFFFF);
        }
    }

    private static boolean tintChatIcon(View button) {
        if (!button.getClass().getName().equals("com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton")) return false;
        try {
            java.lang.reflect.Method getIcon = button.getClass().getDeclaredMethod("getIcon");
            getIcon.setAccessible(true);
            Object icon = getIcon.invoke(button);
            if (!(icon instanceof Drawable)) return false;
            ((Drawable) icon).setTint(android.graphics.Color.BLACK);
            button.invalidate();
            return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static View headerButton(View header, String getter) {
        try {
            Object button = header.getClass().getMethod(getter).invoke(header);
            return button instanceof View ? (View) button : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static void clearComposerSeparator(FrameLayout composer) {
        for (int index = 0; index < composer.getChildCount(); index++) {
            View child = composer.getChildAt(index);
            android.view.ViewGroup.LayoutParams params = child.getLayoutParams();
            // ChatInputBar creates two plain one-pixel views using the ChatSeparator theme color.
            if (child.getClass() == View.class && params != null
                    && params.width == android.view.ViewGroup.LayoutParams.MATCH_PARENT && params.height == 1) clearBackground(child);
        }
    }

    private static void restoreMicrophone(View voice, int size) {
        if (!(voice instanceof android.widget.ImageView) || voice.getWidth() <= 0 || voice.getHeight() <= 0) return;
        android.widget.ImageView icon = (android.widget.ImageView) voice;
        int horizontal = Math.max(0, (icon.getWidth() - size) / 2);
        int vertical = Math.max(0, (icon.getHeight() - size) / 2);
        if (icon.getScaleType() != android.widget.ImageView.ScaleType.FIT_CENTER) {
            icon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        }
        if (icon.getPaddingLeft() != horizontal || icon.getPaddingRight() != horizontal
                || icon.getPaddingTop() != vertical || icon.getPaddingBottom() != vertical) {
            icon.setPadding(horizontal, vertical, horizontal, vertical);
        }
    }

    private static void compactActions(View... actions) {
        for (View action : actions) {
            if (action == null || !(action.getLayoutParams() instanceof android.widget.LinearLayout.LayoutParams)) continue;
            android.widget.LinearLayout.LayoutParams params =
                (android.widget.LinearLayout.LayoutParams) action.getLayoutParams();
            int width = Math.round(40 * action.getResources().getDisplayMetrics().density);
            if (params.width == width && params.getMarginStart() == 0 && params.getMarginEnd() == 0) continue;
            params.width = width;
            params.setMarginStart(0);
            params.setMarginEnd(0);
            action.setLayoutParams(params);
        }
    }

    static final class GlassStrip extends FrameLayout {
        private final LiquidGlassView[] pieces = new LiquidGlassView[3];
        private final int[] origin = new int[2];
        private final int[] position = new int[2];

        GlassStrip(android.view.ViewGroup host, View backdrop, String tag) {
            super(host.getContext());
            setTag(tag);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            for (int index = 0; index < pieces.length; index++) {
                LiquidGlassView glass = new LiquidGlassView(getContext());
                glass.setBackdropSource(backdrop);
                glass.setSampleNearestSourceEdge(true);
                glass.setDynamicBackground(true);
                glass.setCornerRadius(dp(24));
                glass.setVisibility(INVISIBLE);
                pieces[index] = glass;
                addView(glass, new LayoutParams(0, 0));
                LiquidGlassNav.registerHeader(glass);
                boolean dark = ZaloUi.isDarkMode(getContext());
                LiquidGlassNav.applyThemeEdge(glass, dark);
                if (!dark || (index == 1 && "zen_search_page_glass".equals(tag))) {
                    android.graphics.drawable.GradientDrawable rim = new android.graphics.drawable.GradientDrawable();
                    rim.setColor(android.graphics.Color.TRANSPARENT);
                    rim.setCornerRadius(dp(18));
                    rim.setStroke(Math.max(1, dp(1)), dark ? 0x66FFFFFF : 0x59000000);
                    glass.setForeground(rim);
                }
            }
            android.view.ViewGroup.LayoutParams placement = host instanceof android.widget.RelativeLayout
                ? new android.widget.RelativeLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
                : new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
            host.addView(this, 0, placement);
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            // The native controls supply the bounds after their normal layout.
        }

        void header(View back, View title, View drawer) {
            getLocationInWindow(origin);
            int height = dp(36);
            circle(0, back, height);
            circle(2, drawer, height);
            if (title == null || !title.isShown() || drawer == null || !drawer.isShown()
                    || !(drawer.getParent() instanceof android.view.ViewGroup)) {
                place(1, 0, 0, 0, 0);
                return;
            }

            title.getLocationInWindow(position);
            int left = position[0] - origin[0] - dp(6);
            drawer.getLocationInWindow(position);
            int drawerLeft = position[0] - origin[0];
            int centerY = position[1] - origin[1] + drawer.getHeight() / 2;
            int gap = dp(4);
            int right = pieces[2].getLeft() - gap;
            if (back != null && back.isShown()) {
                left = pieces[0].getRight() + gap;
            }

            android.view.ViewGroup buttons = (android.view.ViewGroup) drawer.getParent();
            for (int index = 0; index < buttons.getChildCount(); index++) {
                View action = buttons.getChildAt(index);
                if (action == drawer || !action.isShown() || action.getWidth() == 0) continue;
                action.getLocationInWindow(position);
                int center = position[0] - origin[0] + action.getWidth() / 2;
                if (center >= left && center < drawerLeft) {
                    centerY = position[1] - origin[1] + action.getHeight() / 2;
                    break;
                }
            }
            int titleHeight = Math.round(height * 1.3f);
            place(1, left, centerY - titleHeight / 2, right - left, titleHeight);
        }

        void composer(View first, View editor, View last) {
            getLocationInWindow(origin);
            first.getLocationInWindow(position);
            int left = position[0] - origin[0] + first.getWidth() / 2;
            int firstY = position[1] - origin[1] + first.getHeight() / 2;
            last.getLocationInWindow(position);
            int right = position[0] - origin[0] + last.getWidth() / 2;
            int lastY = position[1] - origin[1] + last.getHeight() / 2;
            int diameter = Math.min(dp(36), Math.min(first.getWidth(), last.getWidth()));
            int middleHeight = dp(36);
            if (editor instanceof android.widget.TextView && ((android.widget.TextView) editor).getLineCount() > 1) {
                middleHeight = Math.max(middleHeight, editor.getHeight());
            }
            middleHeight += 4;
            editor.getLocationInWindow(position);
            int middleY = position[1] - origin[1] + (editor.getHeight() - middleHeight) / 2;
            int middleLeft = left + diameter / 2 + dp(4) + 3;
            int middleRight = right - diameter / 2 - dp(4) - 3;
            place(0, left - diameter / 2, firstY - diameter / 2, diameter, diameter);
            place(1, middleLeft, middleY, middleRight - middleLeft, middleHeight);
            place(2, right - diameter / 2, lastY - diameter / 2, diameter, diameter);
        }

        void search(View back, View input, View qr) {
            getLocationInWindow(origin);
            int height = dp(36) + 4;
            input.getLocationInWindow(position);
            int left = position[0] - origin[0];
            int centerY = position[1] - origin[1] + input.getHeight() / 2;
            int width = input.getWidth();
            if (back != null && qr != null && back.isShown() && qr.isShown()
                    && back.getWidth() > 0 && qr.getWidth() > 0) {
                back.getLocationInWindow(position);
                int first = position[0] - origin[0] + back.getWidth() / 2;
                int firstY = position[1] - origin[1] + back.getHeight() / 2;
                qr.getLocationInWindow(position);
                int last = position[0] - origin[0] + qr.getWidth() / 2;
                int lastY = position[1] - origin[1] + qr.getHeight() / 2;
                int gap = dp(5);
                int available = last - first - height - 2 * gap;
                if (available > 0) {
                    width = Math.min(width, available);
                    int desiredLeft = (first + last - width) / 2;
                    int desiredY = (firstY + lastY) / 2;
                    float tx = desiredLeft - (left - Math.round(input.getTranslationX()));
                    float ty = desiredY - (centerY - Math.round(input.getTranslationY()));
                    if (input.getTranslationX() != tx) input.setTranslationX(tx);
                    if (input.getTranslationY() != ty) input.setTranslationY(ty);
                    left = desiredLeft;
                    centerY = desiredY;
                }
            }
            place(1, left, centerY - height / 2, width, height);
            circle(0, back, height);
            circle(2, qr, height);
        }

        private void circle(int index, View button, int size) {
            if (button == null || !button.isShown() || button.getWidth() == 0) {
                place(index, 0, 0, 0, 0);
                return;
            }
            button.getLocationInWindow(position);
            place(index, position[0] - origin[0] + (button.getWidth() - size) / 2,
                position[1] - origin[1] + (button.getHeight() - size) / 2, size, size);
        }

        void hide() {
            for (LiquidGlassView piece : pieces) if (piece.getVisibility() != INVISIBLE) piece.setVisibility(INVISIBLE);
        }

        private void place(int index, int x, int y, int width, int height) {
            LiquidGlassView glass = pieces[index];
            if (width <= 0 || height <= 0) {
                if (glass.getVisibility() != INVISIBLE) glass.setVisibility(INVISIBLE);
                return;
            }
            if (glass.getVisibility() != VISIBLE) glass.setVisibility(VISIBLE);
            if (glass.getLeft() == x && glass.getTop() == y
                    && glass.getWidth() == width && glass.getHeight() == height
                    && glass.getMeasuredWidth() == width && glass.getMeasuredHeight() == height) return;
            glass.setCornerRadius(height / 2f);
            if (glass.getForeground() instanceof android.graphics.drawable.GradientDrawable) {
                ((android.graphics.drawable.GradientDrawable) glass.getForeground()).setCornerRadius(height / 2f);
            }
            glass.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            glass.layout(x, y, x + width, y + height);
        }

        private int dp(int value) {
            return Math.round(value * getResources().getDisplayMetrics().density);
        }
    }
}
