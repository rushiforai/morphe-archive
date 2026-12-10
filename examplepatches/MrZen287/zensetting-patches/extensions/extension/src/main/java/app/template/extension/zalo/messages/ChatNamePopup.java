package app.template.extension.zalo.messages;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/** Uses the same result callback as Zalo's built-in nickname editor. */
public final class ChatNamePopup {
    private static final int REQUEST_NICKNAME = 0x41b;

    private ChatNamePopup() {}

    static void bind(Object chat, View root, String conversation) {
        // Native contact IDs are decimal. Leave group headers and other special chats alone.
        if (!conversation.matches("[0-9]+")) return;
        int titleId = root.getResources().getIdentifier("title_container", "id", root.getContext().getPackageName());
        if (titleId == 0) return;
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            private View boundTitle;

            @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                View title = root.findViewById(titleId);
                if (title == null || title == boundTitle) return;
                boundTitle = title;
                title.setOnLongClickListener(anchor -> show(chat, anchor));
                bindTitleLabels(title, chat);
            }
        });
    }

    private static void bindTitleLabels(View view, Object chat) {
        if (view instanceof TextView label && label.isShown() && label.length() != 0) {
            label.setOnLongClickListener(anchor -> show(chat, anchor));
        } else if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) bindTitleLabels(group.getChildAt(i), chat);
        }
    }

    private static final String HEADER_ALIAS = "zen_message_header_alias";

    public static CharSequence headerName(android.content.Context context, String original) {
        return app.template.extension.zalo.settings.ZenPrefs.of(context).getString(HEADER_ALIAS, original);
    }

    public static boolean renameHeader(TextView label, String original) {
        return showEditor(label, label.getText(), nickname -> {
            var edit = app.template.extension.zalo.settings.ZenPrefs.of(label.getContext()).edit();
            if (nickname.isEmpty()) edit.remove(HEADER_ALIAS);
            else edit.putString(HEADER_ALIAS, nickname);
            edit.apply();
            label.setText(headerName(label.getContext(), original));
            return true;
        });
    }
    private static boolean show(Object chat, View anchor) {
        return showEditor(anchor, firstLabel(anchor), nickname -> save(chat, anchor, nickname));
    }

    private static boolean showEditor(View anchor, CharSequence current,
            java.util.function.Predicate<String> apply) {
        Activity activity = ZaloEnv.activityOf(anchor.getContext());
        if (activity == null || activity.isFinishing() || !anchor.isShown()) return false;
        boolean dark = ZaloUi.isDarkMode(activity, anchor);
        int inset = dp(anchor, 16);
        int text = ZaloUi.primaryText(activity, dark);
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(inset, dp(anchor, 8), inset, dp(anchor, 8));
        panel.setBackground(rounded(ZaloUi.surface(activity, dark), dp(anchor, 12)));

        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setText(current);
        input.setHint("Tên hiển thị");
        input.setSelectAllOnFocus(true);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setTextSize(16);
        input.setTextColor(text);
        input.setHintTextColor(ZaloUi.secondaryText(dark));
        input.setPadding(inset, 0, inset, 0);
        input.setBackground(rounded(ZaloUi.section(activity, dark), dp(anchor, 8)));

        panel.addView(input, new LinearLayout.LayoutParams(-1, dp(anchor, 48)));

        int width = Math.min(dp(anchor, 300), anchor.getRootView().getWidth() - 2 * inset);
        if (width <= 0) return false;
        PopupWindow popup = new PopupWindow(panel, width, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setElevation(dp(anchor, 8));
        popup.setOutsideTouchable(true);
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);
        popup.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        popup.setOnDismissListener(() -> {
            String nickname = input.getText().toString().trim();
            if (!nickname.contentEquals(current == null ? "" : current)) apply.test(nickname);
        });
        input.setOnEditorActionListener((field, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            popup.dismiss();
            return true;
        });
        popup.showAsDropDown(anchor, 0, dp(anchor, 4), Gravity.START);
        input.requestFocus();
        input.post(() -> {
            if (!popup.isShowing()) return;
            var keyboard = activity.getSystemService(android.view.inputmethod.InputMethodManager.class);
            if (keyboard != null) keyboard.showSoftInput(input,
                android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        });
        return true;
    }

    private static boolean save(Object chat, View anchor, String nickname) {
        if (!anchor.isShown()) return false;
        try {
            Intent result = new Intent().putExtra("nickname", nickname);
            chat.getClass().getMethod("onActivityResult", int.class, int.class, Intent.class)
                .invoke(chat, REQUEST_NICKNAME, Activity.RESULT_OK, result);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            android.util.Log.w("ZenFoldMessages", "Could not save the conversation nickname", failure);
            android.widget.Toast.makeText(anchor.getContext(), "Không lưu được tên", android.widget.Toast.LENGTH_SHORT).show();
            return false;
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
}
