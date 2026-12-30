package app.template.extension.hevalcontrols.ui;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** The rounded search field of Home and the list pickers, with a clear button while it has text. */
final class SearchBox {
    interface Listener {
        void changed(String text);
    }

    final LinearLayout view;
    final EditText field;

    SearchBox(final HevalControlsActivity activity, Views views, Palette palette, String hint, final Listener listener) {
        view = views.row();
        view.setMinimumHeight(views.dp(56));
        view.setPaddingRelative(views.dp(16), 0, views.dp(4), 0);
        view.setBackground(views.shape(palette.surface, 0, 28));
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(Icons.of(Icons.SEARCH, palette.secondary, views.dp(22)));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        view.addView(icon, new LinearLayout.LayoutParams(views.dp(22), views.dp(22)));
        field = new EditText(activity);
        field.setSingleLine(true);
        field.setHint(hint);
        field.setTextSize(16);
        field.setTextColor(palette.text);
        field.setHintTextColor(palette.secondary);
        field.setBackground(null);
        field.setMinHeight(views.dp(48));
        field.setPaddingRelative(views.dp(12), views.dp(8), views.dp(8), views.dp(8));
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        field.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        field.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        field.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        view.addView(field, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final ImageView clear = activity.iconButton(Icons.CLOSE, "Clear search", palette.secondary);
        clear.setVisibility(View.GONE);
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View button) {
                field.setText("");
                field.requestFocus();
            }
        });
        view.addView(clear, new LinearLayout.LayoutParams(views.dp(48), views.dp(48)));
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable text) {
                clear.setVisibility(text.length() == 0 ? View.GONE : View.VISIBLE);
                listener.changed(text.toString());
            }
        });
        field.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView view, int action, android.view.KeyEvent event) {
                activity.hideKeyboard();
                return true;
            }
        });
    }
}
