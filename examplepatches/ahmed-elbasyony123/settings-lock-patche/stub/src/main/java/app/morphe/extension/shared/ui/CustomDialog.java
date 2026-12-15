package app.morphe.extension.shared.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ShapeDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.function.Consumer;

public final class CustomDialog {
    public static final class Builder {
        public Builder(Context context) {
        }

        public Builder setTitle(@Nullable CharSequence title) {
            return this;
        }

        public Builder setMessage(@Nullable CharSequence message) {
            return this;
        }

        public Builder addContent(View view) {
            return this;
        }

        public Builder addContent(View view, @Nullable LinearLayout.LayoutParams params) {
            return this;
        }

        public Builder addScrollableContent(View view) {
            return this;
        }

        public Builder setEditText(@Nullable EditText editText) {
            return this;
        }

        public Builder setOkButton(@Nullable Runnable onClick) {
            return this;
        }

        public Builder setOkButton(@Nullable CharSequence text, @Nullable Runnable onClick) {
            return this;
        }

        public Builder setCancelButton() {
            return this;
        }

        public Builder setCancelButton(@Nullable Runnable onClick) {
            return this;
        }

        public Builder setCancelButton(@Nullable CharSequence text, @Nullable Runnable onClick) {
            return this;
        }

        public Builder setNeutralButton(@Nullable CharSequence text, @Nullable Runnable onClick) {
            return this;
        }

        public Builder keepOpenOnNeutralClick() {
            return this;
        }

        public CustomDialog build() {
            return new CustomDialog();
        }

        public CustomDialog show() {
            return new CustomDialog();
        }
    }

    public Dialog getDialog() {
        return null;
    }

    public void show() {
    }

    public void dismiss() {
    }

    public void showFullHeight(boolean keyboardHidden) {
    }

    public Button getOkButton() {
        return null;
    }

    public Button getCancelButton() {
        return null;
    }

    public Button getNeutralButton() {
        return null;
    }

    public static EditText createEditText(Context context) {
        return null;
    }

    public static EditText createSearchBar(Context context, String hint, Consumer<String> onQueryChanged) {
        return null;
    }

    public static TextView createText(Context context, CharSequence text, float sizeSp) {
        return null;
    }

    public static TextView createSecondaryText(Context context, CharSequence text, float sizeSp) {
        return null;
    }

    public static TextView createEmptyText(Context context, CharSequence text) {
        return null;
    }

    public static CheckBox createCheckBox(Context context, CharSequence text, boolean checked) {
        return null;
    }

    public static void setEnabled(View view, boolean enabled) {
    }

    public static ShapeDrawable createRoundedBackground(int radiusDp, int color) {
        return null;
    }

    public static ShapeDrawable createCardBackground() {
        return null;
    }
}
