package app.template.extension.zalo.navigation;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.ui.ZaloUi;

public final class ChatScreenGlass {
    private ChatScreenGlass() {}

    public static void attachOwner(Object chat) {
        try {
            Object root = chat.getClass().getField("I1").get(chat);
            if (root instanceof View) attach((View) root, chat, chat.getClass().getField("v4"));
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void alignConversationHeading(View header, Object chat) {
        if ("zen_chat_heading_aligned".equals(header.getTag())) return;
        android.content.Context context = header.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.round(44 * density);
        View leading = headerButton(header, "getLeadingButton");
        if (leading != null) leading.setAlpha(0f);
        FrameLayout host = null;
        for (android.view.ViewParent parent = header.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof FrameLayout) {
                host = (FrameLayout) parent;
                break;
            }
        }
        if (host == null) return;
        FrameLayout parent = host;
        FrameLayout avatar = new FrameLayout(context);
        avatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        android.widget.TextView initials = new android.widget.TextView(context);
        initials.setGravity(android.view.Gravity.CENTER);
        initials.setTextColor(0xFFFFFFFF);
        android.graphics.drawable.GradientDrawable disk = new android.graphics.drawable.GradientDrawable();
        disk.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        disk.setColor(0xFF2869A6);
        initials.setBackground(disk);
        avatar.addView(initials, new FrameLayout.LayoutParams(-1, -1));
        android.widget.TextView folder = new android.widget.TextView(context);
        folder.setTextSize(11);
        folder.setSingleLine();
        folder.setEllipsize(android.text.TextUtils.TruncateAt.END);
        folder.setVisibility(View.GONE);
        avatar.setElevation(header.getElevation() + density);
        folder.setElevation(header.getElevation() + density);
        parent.addView(avatar, new FrameLayout.LayoutParams(size, size));
        parent.addView(folder, new FrameLayout.LayoutParams(Math.round(140 * density), -2));
        int[] origin = new int[2], position = new int[2], hostPosition = new int[2];
        String[] boundId = {""};
        CharSequence[] caption = {""};
        long[] nextLookup = {0};
        int[] retryBudget = {12};
        ViewTreeObserver.OnPreDrawListener align = () -> {
            if (header.getHeight() == 0) return true;
            View back = headerButton(header, "getLeadingButton");
            if (back != null) {
                if (back.getAlpha() != 0f) back.setAlpha(0f);
                if (back.isClickable()) back.setClickable(false);
                back.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
            View title = headerButton(header, "getMiddleTitleItem");
            View subtitle = headerButton(header, "getMiddleSubTitleItem");
            boolean shown = header.isShown() && title != null && title.isShown();
            avatar.setVisibility(shown ? View.VISIBLE : View.INVISIBLE);
            if (!shown && folder.getVisibility() != View.GONE) folder.setVisibility(View.GONE);
            if (!shown) return true;

            long now = android.os.SystemClock.uptimeMillis();
            if (now >= nextLookup[0]) {
                nextLookup[0] = now + 500;
                bindConversationIdentity(chat, context, title, initials, avatar, caption, size, boundId);
                if (boundId[0].isEmpty() && retryBudget[0]-- > 0) header.postInvalidateDelayed(500);
            }
            header.getLocationInWindow(origin);
            parent.getLocationInWindow(hostPosition);
            int x = origin[0] - hostPosition[0];
            int y = origin[1] - hostPosition[1];
            if (back != null && back.getWidth() > 0 && back.getHeight() > 0) {
                back.getLocationInWindow(position);
                avatar.setTranslationX(x + Math.round(MessageProfileHeader.AVATAR_START_DP * density));
                avatar.setTranslationY(position[1] - hostPosition[1] + (back.getHeight() - size) / 2f);
            } else {
                avatar.setVisibility(View.INVISIBLE);
            }
            int titleInset = Math.round((MessageProfileHeader.AVATAR_START_DP + 9) * density) + size;
            for (android.view.ViewParent node = title.getParent(); node instanceof android.view.ViewGroup;
                    node = node.getParent()) {
                android.view.ViewGroup container = (android.view.ViewGroup) node;
                if (container.getClipChildren()) container.setClipChildren(false);
                if (container.getClipToPadding()) container.setClipToPadding(false);
                if (container == header) break;
            }
            alignHeadingItem(title, header, titleInset);
            CharSequence statusText = "";
            if (subtitle instanceof android.widget.TextView) {
                android.widget.TextView status = (android.widget.TextView) subtitle;
                if (status.getAlpha() != 0f) status.setAlpha(0f);
                if (folder.getTypeface() != status.getTypeface()) folder.setTypeface(status.getTypeface());
                if (folder.getTextSize() != status.getTextSize()) {
                    folder.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, status.getTextSize());
                }
                if (folder.getCurrentTextColor() != status.getCurrentTextColor()) {
                    folder.setTextColor(status.getCurrentTextColor());
                }
                if (status.getVisibility() == View.VISIBLE) statusText = status.getText();
                String hint = java.text.Normalizer.normalize(statusText, java.text.Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "").toLowerCase(java.util.Locale.ROOT).replace('đ', 'd').trim();
                if (hint.startsWith("bam de xem") || hint.startsWith("nhan de xem") || hint.startsWith("tap to see")) {
                    statusText = "";
                }
            }
            android.text.SpannableStringBuilder line = new android.text.SpannableStringBuilder(caption[0]);
            if (!android.text.TextUtils.isEmpty(statusText)) {
                if (line.length() > 0) line.append("  ·  ");
                line.append(statusText);
            }
            boolean twoLines = line.length() > 0;
            if (!android.text.TextUtils.equals(folder.getText(), line)) folder.setText(line);
            int folderVisibility = twoLines ? View.VISIBLE : View.GONE;
            if (folder.getVisibility() != folderVisibility) folder.setVisibility(folderVisibility);
            float centerY = avatar.isShown() ? avatar.getY() + size / 2f : y + header.getHeight() / 2f;
            if (title instanceof android.widget.TextView) {
                android.widget.TextView name = (android.widget.TextView) title;
                android.graphics.Paint.FontMetrics nameFont = name.getPaint().getFontMetrics();
                android.graphics.Paint.FontMetrics statusFont = folder.getPaint().getFontMetrics();
                float nameHeight = nameFont.descent - nameFont.ascent;
                float statusHeight = statusFont.descent - statusFont.ascent;
                float spacing = twoLines ? 2 * density : 0;
                float textTop = centerY - (nameHeight + spacing + (twoLines ? statusHeight : 0)) / 2f;
                name.getLocationInWindow(position);
                float titleBaseY = position[1] - hostPosition[1] - name.getTranslationY();
                name.setTranslationY(textTop - nameFont.ascent - name.getBaseline() - titleBaseY);
                if (twoLines) {
                    int available = Math.max(0, name.getWidth() - name.getPaddingRight());
                    if (available > 0 && folder.getLayoutParams().width != available) {
                        folder.getLayoutParams().width = available;
                        folder.requestLayout();
                    }
                    folder.setTranslationX(x + titleInset);
                    folder.setY(textTop + nameHeight + spacing - statusFont.ascent - folder.getBaseline());
                }
            }
            return true;
        };
        header.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(align);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                view.getViewTreeObserver().removeOnPreDrawListener(align);
            }
        });
        if (header.isAttachedToWindow()) header.getViewTreeObserver().addOnPreDrawListener(align);
        header.setTag("zen_chat_heading_aligned");
    }

    private static void bindConversationIdentity(Object chat, android.content.Context context, View title,
            android.widget.TextView initials, FrameLayout avatar, CharSequence[] caption, int size, String[] boundId) {
        if (title instanceof android.widget.TextView) {
            String label = ((android.widget.TextView) title).getText().toString().trim();
            if (!label.isEmpty()) {
                String initial = new String(Character.toChars(label.codePointAt(0)));
                if (!android.text.TextUtils.equals(initials.getText(), initial)) initials.setText(initial);
            }
        }
        try {
            Object presenter = chat.getClass().getField("H1").get(chat);
            if (presenter == null) return;
            Object value = presenter.getClass().getMethod("e2").invoke(presenter);
            if (!(value instanceof String) || ((String) value).isEmpty()) return;
            String id = (String) value;
            caption[0] = ConversationFolders.folderCaption(context, id);
            if (id.equals(boundId[0])) return;
            if (avatar.getChildCount() > 1) avatar.removeViewAt(1);
            ClassLoader loader = chat.getClass().getClassLoader();
            if (bindNativeGroupAvatar(presenter, loader, id, avatar, size)) {
                boundId[0] = id;
                return;
            }
            java.util.List<String> urls = activeGroupAvatarUrls(presenter, loader, id);
            if (urls.isEmpty()) {
                Class<?> profiles = Class.forName("huj", false, loader);
                Object profile = profiles.getMethod("g", String.class, boolean.class).invoke(null, id, true);
                String url = profile == null ? "" : (String) profile.getClass().getField("g").get(profile);
                urls = android.text.TextUtils.isEmpty(url)
                    ? conversationAvatarUrls(loader, id) : java.util.Collections.singletonList(url);
            }
            if (urls.isEmpty()) return;
            Class<?> type = Class.forName("com.zing.zalo.zdesign.component.Avatar", false, loader);
            View image = (View) type.getConstructor(android.content.Context.class).newInstance(context);
            type.getMethod("setSizeAvatar", int.class).invoke(image, size);
            type.getMethod("g", java.util.List.class).invoke(image, urls);
            avatar.addView(image, new FrameLayout.LayoutParams(-1, -1));
            boundId[0] = id;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
    }

    private static boolean bindNativeGroupAvatar(Object presenter, ClassLoader loader, String id,
            FrameLayout slot, int size) {
        try {
            Class<?> groupType = Class.forName("jrb", false, loader);
            Object group = Class.forName("fwb", false, loader).getMethod("f", String.class).invoke(null, id);
            if (!groupType.isInstance(group)) group = presenter.getClass().getField("E4").get(presenter);
            if (!groupType.isInstance(group)) return false;

            android.content.Context context = slot.getContext();
            Class<?> tokenType = Class.forName("wu0", false, loader);
            Class<?> moduleType = Class.forName("pu0", false, loader);
            Class<?> drawingType = Class.forName("com.zing.zalo.uidrawing.ModulesView", false, loader);
            Object token = tokenType.getField("SIZE_48").get(null);
            Object module = Class.forName("jup", false, loader).getConstructor(android.content.Context.class, tokenType)
                .newInstance(context, token);
            View drawing = (View) drawingType.getConstructor(android.content.Context.class).newInstance(context);
            drawingType.getMethod("I", Class.forName("fog", false, loader)).invoke(drawing, module);
            java.lang.reflect.Method bindGroup = Class.forName("do10", false, loader)
                .getDeclaredMethod("c", moduleType, groupType);
            bindGroup.setAccessible(true);
            bindGroup.invoke(null, module, group);
            int nativeSize = Math.round(48 * context.getResources().getDisplayMetrics().density);
            drawing.setScaleX(size / (float) nativeSize);
            drawing.setScaleY(size / (float) nativeSize);
            slot.setClipChildren(false);
            slot.addView(drawing, new FrameLayout.LayoutParams(nativeSize, nativeSize, android.view.Gravity.CENTER));
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static java.util.List<String> activeGroupAvatarUrls(Object presenter, ClassLoader loader, String id) {
        try {
            Object group = presenter.getClass().getField("E4").get(presenter);
            java.util.List<String> urls = groupAvatarUrls(group);
            if (!urls.isEmpty()) return urls;
            group = Class.forName("fwb", false, loader).getMethod("f", String.class).invoke(null, id);
            return groupAvatarUrls(group);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return java.util.Collections.emptyList();
        }
    }

    private static java.util.List<String> groupAvatarUrls(Object group) throws ReflectiveOperationException {
        if (group == null) return java.util.Collections.emptyList();
        String groupUrl = (String) group.getClass().getField("e").get(group);
        if (!android.text.TextUtils.isEmpty(groupUrl)) return java.util.Collections.singletonList(groupUrl);
        Object members = group.getClass().getMethod("d").invoke(group);
        java.util.List<String> urls = new java.util.ArrayList<>();
        if (members instanceof java.util.List<?>) {
            for (Object image : (java.util.List<?>) members) {
                if (image instanceof String && !((String) image).isEmpty()) urls.add((String) image);
                if (urls.size() == 4) break;
            }
        }
        return urls;
    }

    private static java.util.List<String> conversationAvatarUrls(ClassLoader loader, String id)
            throws ReflectiveOperationException {
        Object manager = Class.forName("s76", false, loader).getMethod("a").invoke(null);
        Object rows = manager.getClass().getMethod("m").invoke(manager);
        if (!(rows instanceof java.util.List<?>)) return java.util.Collections.emptyList();
        for (Object row : (java.util.List<?>) rows) {
            if (row == null || !"r24".equals(row.getClass().getName())) continue;
            String profileId = (String) row.getClass().getMethod("e").invoke(row);
            Object conversation = row.getClass().getField("f").get(row);
            if (conversation == null) continue;
            String conversationId = (String) conversation.getClass().getField("b").get(conversation);
            if (!id.equals(profileId) && !id.equals(conversationId)) continue;
            Object group = conversation.getClass().getMethod("f", boolean.class).invoke(conversation, false);
            return groupAvatarUrls(group);
        }
        return java.util.Collections.emptyList();
    }

    private static void alignHeadingItem(View item, View header, int target) {
        if (item == null || !item.isShown() || item.getWidth() == 0) return;
        float left = item.getLeft();
        android.view.ViewParent node = item.getParent();
        while (node instanceof View && node != header) {
            View ancestor = (View) node;
            left += ancestor.getLeft() + ancestor.getTranslationX() - ancestor.getScrollX();
            node = ancestor.getParent();
        }
        if (node != header) return;
        float shift = target - left + header.getScrollX();
        if (Math.abs(item.getTranslationX() - shift) > 1f) item.setTranslationX(shift);
    }

    private static void attach(View root, Object chat, java.lang.reflect.Field drawerField) {
        if (root == null) return;
        View header = find(root, "zds_action_bar");
        boolean customHeading = ZenPrefs.customAvatar(root.getContext(), ZenPrefs.CHAT_HEADER_AVATAR);
        if (header != null && customHeading) alignConversationHeading(header, chat);
        if (!ZenPrefs.glassEnabled(root.getContext(), ZenPrefs.LIQUID_GLASS_CHAT)) return;
        View backdrop = find(root, "chatlinelist");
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
        java.util.WeakHashMap<View, Boolean> tintedActions = new java.util.WeakHashMap<>();
        int[] menuLocation = new int[2];
        int[] actionLocation = new int[2];
        ViewTreeObserver.OnPreDrawListener layout = () -> {
            View drawer = null;
            try {
                Object value = drawerField.get(chat);
                if (value instanceof View) drawer = (View) value;
            } catch (IllegalAccessException ignored) { }
            if (!FoldChrome.hasFoldHeaderBackground(header)
                    && header.isShown() && header.getWidth() > 0 && header.getHeight() > 0) {
                View currentTitle = title != null && title.isShown() ? title : headerButton(header, "getMiddleTitleItem");
                View currentSubtitle = subtitle != null && subtitle.isShown() ? subtitle : headerButton(header, "getMiddleSubTitleItem");
                top.header(customHeading ? null : back, currentTitle, drawer);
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
                    compactActions(more, composer.findViewWithTag("zen_rich_text_aa"), voice, gallery, send);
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
