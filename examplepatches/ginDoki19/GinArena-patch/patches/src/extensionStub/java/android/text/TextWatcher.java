package android.text;

/**
 * Platform-exact: TextWatcher extends CharSequence (it does on Android).
 * Only the three change callbacks plus the CharSequence surface are needed.
 */
public interface TextWatcher extends CharSequence {
    void beforeTextChanged(CharSequence s, int start, int count, int after);
    void onTextChanged(CharSequence s, int start, int before, int count);
    void afterTextChanged(Editable s);
}
