package app.template.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.extras.ZenExtras;
import app.template.extension.zalo.navigation.AnchoredPopover;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

// [Antigravity 2026-12-06] Ported from kazexor-patches ChatQuickRename, using AnchoredPopover (phễu lọc popup)
public final class ChatQuickRename {
    private ChatQuickRename() { }

    private static final String TAG = "ChatQuickRename";
    private static final int ATTACHED_TAG_KEY = 0x7E4E5A71;
    private static final int REQUEST_NICKNAME = 0x41b;
    public static final int MAX_NICKNAME_LENGTH = 64;

    public static String bakedPresenterField() { return ""; }
    public static String bakedIsGroupMethod() { return ""; }
    public static String bakedOpenAliasMethod() { return ""; }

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

    public static void attach(Object chatView, View root) {
        try {
            if (chatView == null || root == null) return;
            if (!ZenExtras.isQuickRenameInChatHeaderEnabled()) return;
            Context context = root.getContext();
            if (context == null) return;
            View header = findHeaderView(chatView, root, context);
            if (header == null || Boolean.TRUE.equals(header.getTag(ATTACHED_TAG_KEY))) return;
            header.setTag(ATTACHED_TAG_KEY, Boolean.TRUE);
            WeakReference<Object> chatRef = new WeakReference<>(chatView);
            header.setLongClickable(true);
            header.setOnLongClickListener(v -> {
                if (!ZenExtras.isQuickRenameInChatHeaderEnabled()) return false;
                if (!v.isAttachedToWindow()) return false;
                Object target = chatRef.get();
                if (target == null) return false;
                Activity activity = ZaloEnv.activityOf(v.getContext());
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
                showRenamePopover(activity, target, v);
                return true;
            });
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.QUICK_RENAME_IN_CHAT_HEADER, TAG, "attach failed", failure);
        }
    }

    private static void showRenamePopover(Activity activity, Object chatView, View anchor) {
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.QUICK_RENAME_IN_CHAT_HEADER, activity);
        if (isGroupChat(chatView)) {
            Toast.makeText(activity,
                vietnamese ? "Chỉ hỗ trợ đổi tên gợi nhớ trong chat 1-1"
                    : "Quick rename is only supported in 1:1 chats",
                Toast.LENGTH_SHORT).show();
            return;
        }
        if (!anchor.isShown()) return;

        boolean dark = ZaloUi.isDarkMode(activity, anchor);
        int inset = dp(anchor, 12);
        int gap = dp(anchor, 8);
        int primary = ZaloUi.primaryText(activity, dark);
        int secondary = ZaloUi.secondaryText(dark);

        AnchoredPopover popup = new AnchoredPopover(anchor);
        popup.enableKeyboardInput();

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(inset, inset, inset, dp(anchor, 10));

        TextView title = new TextView(activity);
        title.setText(vietnamese ? "Đổi tên gợi nhớ" : "Quick rename");
        title.setTextSize(13);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(secondary);
        title.setPadding(dp(anchor, 2), 0, dp(anchor, 2), dp(anchor, 6));
        container.addView(title, new LinearLayout.LayoutParams(-1, -2));

        CharSequence current = firstLabel(anchor);
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setFilters(new InputFilter[] {new InputFilter.LengthFilter(MAX_NICKNAME_LENGTH)});
        input.setText(current);
        input.setHint(vietnamese ? "Tên gợi nhớ" : "Nickname");
        input.setSelectAllOnFocus(true);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setTextSize(15);
        input.setTextColor(primary);
        input.setHintTextColor(secondary);
        input.setPadding(inset, dp(anchor, 10), inset, dp(anchor, 10));
        input.setBackground(rounded(ZaloUi.section(activity, dark), dp(anchor, 8)));
        container.addView(input, new LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        actions.setPadding(0, gap, 0, 0);

        Button cancel = new Button(activity, null, android.R.attr.borderlessButtonStyle);
        cancel.setText(vietnamese ? "Hủy" : "Cancel");
        cancel.setAllCaps(false);
        cancel.setTextColor(secondary);
        cancel.setOnClickListener(v -> popup.dismiss());

        Button save = new Button(activity, null, android.R.attr.borderlessButtonStyle);
        save.setText(vietnamese ? "Lưu" : "Save");
        save.setAllCaps(false);
        save.setTypeface(null, android.graphics.Typeface.BOLD);
        save.setTextColor(dark ? 0xFF3D8BFF : 0xFF0068FF);

        Runnable commit = () -> {
            String nickname = sanitizeNickname(input.getText().toString());
            popup.dismiss();
            if (!nickname.contentEquals(current == null ? "" : current)) {
                if (!saveNicknameDirect(chatView, nickname)) {
                    openNativeAliasSheet(activity, chatView);
                }
            }
        };

        save.setOnClickListener(v -> commit.run());
        input.setOnEditorActionListener((field, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) return false;
            commit.run();
            return true;
        });

        actions.addView(cancel, new LinearLayout.LayoutParams(-2, dp(anchor, 38)));
        actions.addView(save, new LinearLayout.LayoutParams(-2, dp(anchor, 38)));
        container.addView(actions, new LinearLayout.LayoutParams(-1, -2));

        popup.addContentView(container);
        popup.show(280);
        input.requestFocus();
        input.post(() -> {
            InputMethodManager keyboard = activity.getSystemService(InputMethodManager.class);
            if (keyboard != null) {
                keyboard.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    private static boolean saveNicknameDirect(Object chatView, String nickname) {
        try {
            Intent result = new Intent().putExtra("nickname", nickname);
            Method onResult = chatView.getClass().getMethod("onActivityResult", int.class, int.class, Intent.class);
            onResult.invoke(chatView, REQUEST_NICKNAME, Activity.RESULT_OK, result);
            ZenLog.i(Patch.QUICK_RENAME_IN_CHAT_HEADER, TAG, "saved nickname via AnchoredPopover");
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZenLog.w(Patch.QUICK_RENAME_IN_CHAT_HEADER, TAG,
                "direct nickname save failed (" + failure.getClass().getSimpleName() + "), falling back");
            return false;
        }
    }

    private static boolean isGroupChat(Object chatView) {
        try {
            String presenterField = bakedPresenterField();
            String isGroupName = bakedIsGroupMethod();
            if (presenterField.isEmpty() || isGroupName.isEmpty()) return false;
            Field f = findField(chatView.getClass(), presenterField);
            if (f == null) return false;
            f.setAccessible(true);
            Object presenter = f.get(chatView);
            if (presenter == null) return false;
            Method isGroupMethod = findNoArgMethod(presenter.getClass(), isGroupName);
            if (isGroupMethod == null) return false;
            isGroupMethod.setAccessible(true);
            return Boolean.TRUE.equals(isGroupMethod.invoke(presenter));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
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
            String openAliasName = bakedOpenAliasMethod();
            if (presenterField.isEmpty() || openAliasName.isEmpty()) {
                return;
            }
            Field f = findField(chatView.getClass(), presenterField);
            if (f == null) return;
            f.setAccessible(true);
            Object presenter = f.get(chatView);
            if (presenter == null) return;
            Method openMethod = findNoArgMethod(presenter.getClass(), openAliasName);
            if (openMethod == null) return;
            openMethod.setAccessible(true);
            openMethod.invoke(presenter);
            ZenLog.i(Patch.QUICK_RENAME_IN_CHAT_HEADER, TAG, "opened native 1:1 alias sheet");
        } catch (Throwable failure) {
            ZenLog.w(Patch.QUICK_RENAME_IN_CHAT_HEADER, TAG,
                "quick rename unavailable (" + failure.getClass().getSimpleName() + ")");
            Toast.makeText(activity,
                vietnamese ? "Không thể mở đổi tên gợi nhớ ở hội thoại này"
                    : "Cannot open nickname editor for this chat",
                Toast.LENGTH_SHORT).show();
        }
    }

    private static CharSequence firstLabel(View view) {
        if (view instanceof TextView text && text.isShown() && text.length() != 0) return text.getText();
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                CharSequence label = firstLabel(group.getChildAt(i));
                if (label.length() != 0) return label;
            }
        }
        return "";
    }

    private static GradientDrawable rounded(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius);
        return background;
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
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
