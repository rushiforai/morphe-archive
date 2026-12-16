package android.widget;

import android.content.Context;
import android.text.Editable;

public class EditText extends TextView {
    public EditText(Context context) { throw new RuntimeException(); }

    @Override
    public Editable getText() { throw new RuntimeException(); }

    public void setHint(CharSequence hint) { throw new RuntimeException(); }
    public void addTextChangedListener(android.text.TextWatcher watcher) {}
}
