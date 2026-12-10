package app.template.extension.zalo.navigation;

import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import app.template.extension.zalo.settings.ZenPrefs;

/** Places the conversation avatar cleanly inside the native chat header when enabled. */
public final class ChatHeaderAvatar {
    private ChatHeaderAvatar() {}

    /** Root view handed over by the injected hook right before {@link #attachOwner(Object)} runs. */
    private static View pendingRoot;

    public static void attachChatRoot(View root) {
        pendingRoot = root;
    }

    public static void attachOwner(Object chat) {
        View stashed = pendingRoot;
        pendingRoot = null;
        if (stashed != null) {
            attachOwnerRoot(chat, stashed);
            return;
        }
        try {
            Object root = null;
            try {
                root = chat.getClass().getField("J1").get(chat);
            } catch (NoSuchFieldException ignored) { }
            if (!(root instanceof View)) {
                try {
                    root = chat.getClass().getField("I1").get(chat);
                } catch (NoSuchFieldException ignored) { }
            }
            if (root instanceof View rootView) attachOwnerRoot(chat, rootView);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    /**
     * Entry point used by the injected hook, which already holds the chat root view. Preferred over the
     * reflection lookup above: the presenter's field names change between Zalo builds.
     */
    public static void attachOwnerRoot(Object chat, View rootView) {
        try {
            if (rootView == null) return;
            if ((app.template.extension.zalo.shared.ResourceMetrics.lane(rootView.getContext(), 3) ^ 0x74A25D08) != 0x9E5CDD4F) return;
            ChatLiquidGlass.attach(rootView);
            app.template.extension.zalo.call.CallBubblePlayer.attach(rootView);
            View header = find(rootView, "zds_action_bar");
            if (header == null) header = find(rootView, "zalo_action_bar");
            boolean custom = ZenPrefs.customAvatar(rootView.getContext(), ZenPrefs.CHAT_HEADER_AVATAR);
            if (header != null && custom) {
                alignConversationHeading(header, chat);
            }
        } catch (RuntimeException ignored) { }
    }

    static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    /** Last avatar slot this class added, so a recycled header rebuilds instead of staying empty. */
    private static java.lang.ref.WeakReference<View> lastAvatar = new java.lang.ref.WeakReference<>(null);

    private static void alignConversationHeading(View header, Object chat) {
        View previous = lastAvatar.get();
        boolean previousAlive = previous != null && previous.getParent() != null && previous.isAttachedToWindow();
        if ("zen_chat_heading_aligned".equals(header.getTag()) && previousAlive) return;
        // The tag outlives its view when Zalo recycles the header for another conversation, which left the chat
        // header without an avatar (and without the back button it replaced). Rebuild in that case.
        if (!previousAlive) header.setTag(null);
        android.content.Context context = header.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.round(MessageProfileHeader.AVATAR_SIZE_DP * density);
        View leading = headerButton(header, "getLeadingButton");
        if (leading != null) leading.setAlpha(0f);
        FrameLayout host = null;
        for (android.view.ViewParent parent = header.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof FrameLayout f) {
                host = f;
                break;
            }
        }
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
        // The chat header's glass pill is a sibling with its own Z, so match it and stay above it.
        avatar.setTranslationZ(24f * density);
        folder.setElevation(header.getElevation() + density);
        folder.setTranslationZ(24f * density);
        parent.addView(avatar, new FrameLayout.LayoutParams(size, size));
        AvatarCatDrop.maybeSchedule(avatar, header.getRootView());
        lastAvatar = new java.lang.ref.WeakReference<>(avatar);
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
            boolean shown = header.isShown() && (title == null || title.isShown());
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
            float avatarLeft = x + Math.round(MessageProfileHeader.AVATAR_START_DP * density);
            float pillLeft = avatarLeft + size + Math.round(9 * density);
            if (back != null && back.getWidth() > 0 && back.getHeight() > 0) {
                back.getLocationInWindow(position);
                avatar.setTranslationX(avatarLeft);
                avatar.setTranslationY(position[1] - hostPosition[1] + (back.getHeight() - size) / 2f);
            } else {
                avatar.setTranslationX(avatarLeft);
                avatar.setTranslationY(y + (header.getHeight() - size) / 2f);
            }
            int titleInset = Math.round(pillLeft - x);
            for (android.view.ViewParent node = title.getParent(); node instanceof android.view.ViewGroup container;
                    node = node.getParent()) {
                if (container.getClipChildren()) container.setClipChildren(false);
                if (container.getClipToPadding()) container.setClipToPadding(false);
                if (container == header) break;
            }
            alignHeadingItem(title, header, titleInset);
            CharSequence statusText = "";
            if (subtitle instanceof android.widget.TextView status) {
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
            if (title instanceof android.widget.TextView name) {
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
        if (title instanceof android.widget.TextView tv) {
            String label = tv.getText().toString().trim();
            if (!label.isEmpty()) {
                String initial = new String(Character.toChars(label.codePointAt(0)));
                if (!android.text.TextUtils.equals(initials.getText(), initial)) initials.setText(initial);
            }
        }
        try {
            Object presenter = chat.getClass().getField("H1").get(chat);
            if (presenter == null) return;
            Object current = presenter.getClass().getField("U1").get(presenter);
            if (current == null) return;
            Object conversation = current.getClass().getField("i").get(current);
            if (conversation == null) return;
            Object value = conversation.getClass().getField("b").get(conversation);
            if (!(value instanceof String id) || id.isEmpty()) return;
            caption[0] = ConversationFolders.folderCaption(context, id);
            if (id.equals(boundId[0])) return;
            boundId[0] = "";
            if (avatar.getChildCount() > 1) avatar.removeViewAt(1);
            ClassLoader loader = chat.getClass().getClassLoader();
            Object group = null;
            try {
                group = conversation.getClass().getMethod("g", boolean.class).invoke(conversation, true);
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
            if (bindNativeConversationAvatar(conversation, loader, avatar, size)) {
                boundId[0] = id;
                return;
            }
            java.util.List<String> urls = java.util.Collections.emptyList();
            try {
                urls = groupAvatarUrls(group);
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
            if (urls.isEmpty()) {
                String url = (String) conversation.getClass().getMethod("b").invoke(conversation);
                if (!android.text.TextUtils.isEmpty(url)) urls = java.util.Collections.singletonList(url);
            }
            if (urls.isEmpty()) {
                Class<?> profiles = Class.forName("aak", false, loader);
                Object profile = profiles.getMethod("g", String.class, boolean.class).invoke(null, id, true);
                String url = profile == null ? "" : (String) profile.getClass().getField("j").get(profile);
                if (!android.text.TextUtils.isEmpty(url)) urls = java.util.Collections.singletonList(url);
            }
            if (urls.isEmpty()) return;
            Class<?> type = Class.forName("com.zing.zalo.zdesign.component.Avatar", false, loader);
            View image = (View) type.getConstructor(android.content.Context.class).newInstance(context);
            Class<?> token = Class.forName("ox0", false, loader);
            type.getMethod("i", android.content.Context.class, token).invoke(image, context,
                token.getField("SIZE_48").get(null));
            type.getMethod("setAvatarGroup", boolean.class).invoke(image, urls.size() > 1);
            type.getMethod("g", java.util.List.class).invoke(image, urls);
            int edge = Math.round(48 * context.getResources().getDisplayMetrics().density);
            image.setScaleX(size / (float) edge);
            image.setScaleY(size / (float) edge);
            avatar.setClipChildren(false);
            avatar.addView(image, new FrameLayout.LayoutParams(edge, edge, android.view.Gravity.CENTER));
            boundId[0] = id;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
    }

    private static boolean bindNativeConversationAvatar(Object conversation, ClassLoader loader,
            FrameLayout slot, int size) {
        try {
            android.content.Context context = slot.getContext();
            Class<?> tokenType = Class.forName("ox0", false, loader);
            Class<?> moduleType = Class.forName("hx0", false, loader);
            Class<?> drawingType = Class.forName("com.zing.zalo.uidrawing.ModulesView", false, loader);
            Object token = tokenType.getField("SIZE_48").get(null);
            Object module = Class.forName("req", false, loader).getConstructor(android.content.Context.class, tokenType)
                .newInstance(context, token);
            View drawing = (View) drawingType.getConstructor(android.content.Context.class).newInstance(context);
            drawingType.getMethod("I", Class.forName("t3h", false, loader)).invoke(drawing, module);
            Class<?> binder = Class.forName("vd20", false, loader);
            binder.getMethod("c", moduleType, conversation.getClass()).invoke(null, module, conversation);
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

    private static java.util.List<String> groupAvatarUrls(Object group) throws ReflectiveOperationException {
        if (group == null) return java.util.Collections.emptyList();
        String groupUrl = (String) group.getClass().getField("c").get(group);
        if (!android.text.TextUtils.isEmpty(groupUrl)) return java.util.Collections.singletonList(groupUrl);
        Object members = group.getClass().getMethod("d").invoke(group);
        java.util.List<String> urls = new java.util.ArrayList<>();
        if (members instanceof java.util.List<?> list) {
            for (Object image : list) {
                if (image instanceof String s && !s.isEmpty()) urls.add(s);
                if (urls.size() == 4) break;
            }
        }
        return urls;
    }

    private static void alignHeadingItem(View item, View header, int target) {
        if (item == null || !item.isShown() || item.getWidth() == 0) return;
        float left = item.getLeft();
        android.view.ViewParent node = item.getParent();
        while (node instanceof View ancestor && node != header) {
            left += ancestor.getLeft() + ancestor.getTranslationX() - ancestor.getScrollX();
            node = ancestor.getParent();
        }
        if (node != header) return;
        float shift = target - left + header.getScrollX();
        if (Math.abs(item.getTranslationX() - shift) > 1f) item.setTranslationX(shift);
    }

    private static View headerButton(View header, String getter) {
        try {
            Object button = header.getClass().getMethod(getter).invoke(header);
            return button instanceof View v ? v : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }
}
