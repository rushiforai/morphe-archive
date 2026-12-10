/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.extras.ZaxorExtras;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Long-pressing the conversation title header in a 1:1 chat directly opens Zalo's own native
 * {@code ChangeAliasBottomSheetView} via the chat presenter's alias launcher, strictly gating
 * against group chats so group names are never accidentally edited.
 */
public final class ChatQuickRename {
    private ChatQuickRename() { }

    private static final String TAG = "ChatQuickRename";
    private static final int ATTACHED_TAG_KEY = 0x7E4E5A71;
    public static final int MAX_NICKNAME_LENGTH = 64;

    // Baked at patch time by QuickRenameInChatHeaderPatch from DEX analysis of ChatView & presenter.
    public static String bakedPresenterField() { return ""; }
    public static String bakedIsGroupMethod() { return ""; }
    public static String bakedOpenAliasMethod() { return ""; }

    /**
     * Pure sanitizer for unit tests: strips ISO control chars and Unicode FORMAT/Bidi overrides,
     * collapses whitespace controls, trims, and caps cleanly at 64 UTF-16 code units without
     * bisecting surrogate pairs.
     */
    public static String sanitizeNickname(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\n' || c == '\r' || c == '\t') {
                sb.append(' ');
            } else if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) {
                continue;
            } else {
                sb.append(c);
            }
        }
        String trimmed = sb.toString().trim();
        if (trimmed.length() <= MAX_NICKNAME_LENGTH) return trimmed;
        int end = MAX_NICKNAME_LENGTH;
        if (Character.isHighSurrogate(trimmed.charAt(end - 1))) {
            end--;
        }
        return trimmed.substring(0, end);
    }

    /** Hooked in {@code ChatView.onViewCreated(View, Bundle)}. */
    public static void attach(Object chatView, View root) {
        try {
            if (chatView == null || root == null) return;
            if (!ZaxorExtras.isQuickRenameInChatHeaderEnabled()) return;
            Context context = root.getContext();
            if (context == null) return;
            View header = findHeaderView(chatView, root, context);
            if (header == null || Boolean.TRUE.equals(header.getTag(ATTACHED_TAG_KEY))) return;
            header.setTag(ATTACHED_TAG_KEY, Boolean.TRUE);
            WeakReference<Object> chatRef = new WeakReference<>(chatView);
            header.setLongClickable(true);
            header.setOnLongClickListener(v -> {
                if (!ZaxorExtras.isQuickRenameInChatHeaderEnabled()) return false;
                if (!v.isAttachedToWindow()) return false;
                Object target = chatRef.get();
                if (target == null) return false;
                Activity activity = ZaloEnv.activityOf(v.getContext());
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
                openNativeAliasSheet(activity, target);
                return true;
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.QUICK_RENAME_IN_CHAT_HEADER, TAG, "attach failed", failure);
        }
    }

    private static View findHeaderView(Object chatView, View root, Context context) {
        String pkg = context.getPackageName();
        int titleId = context.getResources().getIdentifier("title_container", "id", pkg);
        if (titleId != 0) {
            View found = root.findViewById(titleId);
            if (found != null) return found;
        }
        View actionBar = resolveActionBar(chatView);
        if (actionBar != null) {
            if (titleId != 0) {
                View found = actionBar.findViewById(titleId);
                if (found != null) return found;
            }
            return actionBar;
        }
        int barId = context.getResources().getIdentifier("zalo_action_bar", "id", pkg);
        return barId == 0 ? null : root.findViewById(barId);
    }

    private static View resolveActionBar(Object chatView) {
        try {
            for (Class<?> cls = chatView.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
                for (Method m : cls.getDeclaredMethods()) {
                    if (m.getParameterTypes().length == 0
                            && "com.zing.zalo.zview.actionbar.ActionBar".equals(m.getReturnType().getName())) {
                        m.setAccessible(true);
                        Object bar = m.invoke(chatView);
                        if (bar instanceof View) return (View) bar;
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return null;
    }

    private static void openNativeAliasSheet(Activity activity, Object chatView) {
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.QUICK_RENAME_IN_CHAT_HEADER, activity);
        try {
            String presenterField = bakedPresenterField();
            String isGroupName = bakedIsGroupMethod();
            String openAliasName = bakedOpenAliasMethod();
            if (presenterField.isEmpty() || isGroupName.isEmpty() || openAliasName.isEmpty()) {
                return;
            }
            Field f = findField(chatView.getClass(), presenterField);
            if (f == null) return;
            f.setAccessible(true);
            Object presenter = f.get(chatView);
            if (presenter == null) return;

            Method isGroupMethod = findNoArgMethod(presenter.getClass(), isGroupName);
            if (isGroupMethod != null) {
                isGroupMethod.setAccessible(true);
                Object result = isGroupMethod.invoke(presenter);
                if (Boolean.TRUE.equals(result)) {
                    Toast.makeText(activity,
                        vietnamese ? "Chỉ hỗ trợ đổi tên gợi nhớ trong chat 1-1"
                            : "Quick rename is only supported in 1:1 chats",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            Method openMethod = findNoArgMethod(presenter.getClass(), openAliasName);
            if (openMethod == null) return;
            openMethod.setAccessible(true);
            openMethod.invoke(presenter);
            ZaxorLog.i(Patch.QUICK_RENAME_IN_CHAT_HEADER, TAG, "opened native 1:1 alias sheet");
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.QUICK_RENAME_IN_CHAT_HEADER, TAG,
                "quick rename unavailable (" + failure.getClass().getSimpleName() + ")");
            Toast.makeText(activity,
                vietnamese ? "Không thể mở đổi tên gợi nhớ ở hội thoại này"
                    : "Cannot open nickname editor for this chat",
                Toast.LENGTH_SHORT).show();
        }
    }

    private static Field findField(Class<?> cls, String name) {
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> cls, String name) {
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                return cur.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) { }
        }
        return null;
    }
}
