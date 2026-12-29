package dev.materialtidal.extension.tidal.jam;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Material 3 Expressive 6-character segmented room-code input ({@code [A][B][C] — [D][E][F]}).
 * <p>
 * Backed by a transparent native {@link EditText} overlay so soft keyboard input, clipboard paste,
 * backspace, IME Go, and TalkBack work reliably without custom {@code InputConnection} pitfalls.
 * If the user pastes a Jam link ({@link JamModels#looksLikeJoinLink(String)}), the previous valid
 * digits are preserved and {@link Listener#onLinkPasted(String)} is fired so the host sheet can
 * automatically reveal and populate the Advanced link field.
 */
public final class ExpressiveCodeInputView extends FrameLayout {

    public interface Listener {
        void onCodeChanged(String rawDigits, boolean complete);

        void onSubmit(String formattedCode);

        void onLinkPasted(String rawLink);
    }

    private static final int CODE_LEN = 6;
    private static final Interpolator SPRING_POP = new PathInterpolator(0.26f, 1.32f, 0.42f, 1.0f);

    private final float density;
    private final LinearLayout cellsRow;
    private final FrameLayout[] cellBoxes = new FrameLayout[CODE_LEN];
    private final TextView[] cellChars = new TextView[CODE_LEN];
    private final View dashView;
    private final EditText hiddenInput;

    private int colorSurfaceHigh = 0xFF282B36;
    private int colorSurfaceHighest = 0xFF333745;
    private int colorPrimary = 0xFF8BE9FD;
    private int colorPrimaryContainer = 0xFF1E3E48;
    private int colorOnPrimaryContainer = 0xFFD4F8FF;
    private int colorOnSurface = 0xFFF2F3F8;
    private int colorOutlineVar = 0xFF4A4E5C;
    private int colorError = 0xFFFFB4AB;
    private int colorErrorContainer = 0xFF690005;

    private String lastValidDigits = "";
    private boolean errorState;
    private boolean internalEdit;
    private Listener listener;

    public ExpressiveCodeInputView(Context context) {
        super(context);
        this.density = context.getResources().getDisplayMetrics().density;

        cellsRow = new LinearLayout(context);
        cellsRow.setOrientation(LinearLayout.HORIZONTAL);
        cellsRow.setGravity(Gravity.CENTER_VERTICAL);
        cellsRow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        View dash = null;
        for (int i = 0; i < CODE_LEN; i++) {
            FrameLayout box = new FrameLayout(context);
            box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

            TextView tv = new TextView(context);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            tv.setTypeface(Typeface.create("monospace", Typeface.BOLD));
            tv.setIncludeFontPadding(false);
            tv.setSingleLine(true);
            tv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            box.addView(tv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));

            cellBoxes[i] = box;
            cellChars[i] = tv;

            LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(0, dp(54), 1f);
            if (i == 1 || i == 2 || i == 4 || i == 5) {
                boxLp.setMarginStart(dp(5));
            }
            cellsRow.addView(box, boxLp);

            if (i == 2) {
                dash = new View(context);
                dash.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(10), dp(3));
                dLp.setMarginStart(dp(8));
                dLp.setMarginEnd(dp(3));
                cellsRow.addView(dash, dLp);
            }
        }
        this.dashView = dash;
        addView(cellsRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL));

        hiddenInput = new EditText(context);
        hiddenInput.setBackground(null);
        hiddenInput.setTextColor(Color.TRANSPARENT);
        hiddenInput.setHintTextColor(Color.TRANSPARENT);
        hiddenInput.setHighlightColor(Color.TRANSPARENT);
        hiddenInput.setCursorVisible(false);
        hiddenInput.setSingleLine(true);
        hiddenInput.setLongClickable(true);
        hiddenInput.setPadding(0, 0, 0, 0);
        hiddenInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        hiddenInput.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                        | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        );
        hiddenInput.setImeOptions(EditorInfo.IME_ACTION_GO | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        hiddenInput.setSelectAllOnFocus(false);
        hiddenInput.setContentDescription("Jam room code, 6 characters");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            hiddenInput.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        }

        hiddenInput.setOnFocusChangeListener((v, hasFocus) -> updateCells(-1));
        hiddenInput.setOnClickListener(v -> {
            Editable ed = hiddenInput.getText();
            if (ed != null) {
                hiddenInput.setSelection(ed.length());
            }
        });
        hiddenInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean isGo = actionId == EditorInfo.IME_ACTION_GO
                    || actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN);
            if (isGo) {
                if (listener != null) {
                    listener.onSubmit(getFormattedCode());
                }
                return true;
            }
            return false;
        });

        hiddenInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (internalEdit) {
                    return;
                }
                String raw = s != null ? s.toString() : "";
                if (JamModels.looksLikeJoinLink(raw)) {
                    String trimmed = raw.trim();
                    internalEdit = true;
                    hiddenInput.setText(lastValidDigits);
                    hiddenInput.setSelection(lastValidDigits.length());
                    internalEdit = false;
                    if (listener != null) {
                        listener.onLinkPasted(trimmed);
                    }
                    return;
                }

                String sanitized = JamModels.sanitizeCodeDigits(raw);
                if (!sanitized.equals(raw)) {
                    internalEdit = true;
                    hiddenInput.setText(sanitized);
                    hiddenInput.setSelection(sanitized.length());
                    internalEdit = false;
                }

                int popIndex = -1;
                if (sanitized.length() > lastValidDigits.length()) {
                    popIndex = sanitized.length() - 1;
                }
                boolean changed = !sanitized.equals(lastValidDigits);
                lastValidDigits = sanitized;
                if (changed && errorState) {
                    errorState = false;
                }
                updateCells(popIndex);
                if (changed && listener != null) {
                    listener.onCodeChanged(lastValidDigits, lastValidDigits.length() == CODE_LEN);
                }
            }
        });

        addView(hiddenInput, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54), Gravity.CENTER_VERTICAL));

        updateCells(-1);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setContentDescriptionText(String description) {
        if (description != null && !description.isEmpty()) {
            hiddenInput.setContentDescription(description);
        }
    }

    public void applyColors(
            int surfaceHigh,
            int surfaceHighest,
            int primary,
            int primaryContainer,
            int onPrimaryContainer,
            int onSurface,
            int outlineVar,
            int error,
            int errorContainer
    ) {
        this.colorSurfaceHigh = surfaceHigh;
        this.colorSurfaceHighest = surfaceHighest;
        this.colorPrimary = primary;
        this.colorPrimaryContainer = primaryContainer;
        this.colorOnPrimaryContainer = onPrimaryContainer;
        this.colorOnSurface = onSurface;
        this.colorOutlineVar = outlineVar;
        this.colorError = error;
        this.colorErrorContainer = errorContainer;
        updateCells(-1);
    }

    public void setCode(String raw) {
        String sanitized = JamModels.sanitizeCodeDigits(raw);
        boolean changed = !sanitized.equals(lastValidDigits);
        lastValidDigits = sanitized;
        errorState = false;
        internalEdit = true;
        hiddenInput.setText(sanitized);
        hiddenInput.setSelection(sanitized.length());
        internalEdit = false;
        updateCells(-1);
        if (changed && listener != null) {
            listener.onCodeChanged(lastValidDigits, lastValidDigits.length() == CODE_LEN);
        }
    }

    public String getRawDigits() {
        return lastValidDigits;
    }

    public String getFormattedCode() {
        return JamModels.normalizeSessionCode(lastValidDigits);
    }

    public boolean isComplete() {
        return lastValidDigits.length() == CODE_LEN;
    }

    public void setErrorState(boolean error, boolean shake) {
        this.errorState = error;
        updateCells(-1);
        if (error && shake && !isReducedMotion(getContext())) {
            playShake();
        }
    }

    public void focusInput() {
        hiddenInput.requestFocus();
        Editable ed = hiddenInput.getText();
        if (ed != null) {
            hiddenInput.setSelection(ed.length());
        }
        post(() -> {
            try {
                InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(hiddenInput, InputMethodManager.SHOW_IMPLICIT);
                }
            } catch (Throwable ignored) {
            }
        });
    }

    private void updateCells(int popIndex) {
        int len = lastValidDigits.length();
        boolean complete = (len == CODE_LEN);
        boolean focused = hiddenInput.hasFocus();
        int activeIdx = (focused && !complete) ? len : -1;

        float radius = 16f * density;
        for (int i = 0; i < CODE_LEN; i++) {
            FrameLayout box = cellBoxes[i];
            TextView tv = cellChars[i];
            boolean filled = i < len;

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(radius);

            if (errorState) {
                bg.setColor(colorErrorContainer);
                bg.setStroke(dp(1.5f), colorError);
                tv.setTextColor(colorError);
            } else if (complete) {
                bg.setColor(colorPrimaryContainer);
                bg.setStroke(dp(1.5f), withAlpha(colorPrimary, 0xB8));
                tv.setTextColor(colorOnPrimaryContainer);
            } else if (i == activeIdx) {
                bg.setColor(withAlpha(colorPrimaryContainer, 0xAA));
                bg.setStroke(dp(2f), colorPrimary);
                tv.setTextColor(colorOnPrimaryContainer);
            } else if (filled) {
                bg.setColor(colorSurfaceHighest);
                tv.setTextColor(colorOnSurface);
            } else {
                bg.setColor(colorSurfaceHigh);
                tv.setTextColor(colorOnSurface);
            }
            box.setBackground(bg);

            tv.setText(filled ? String.valueOf(lastValidDigits.charAt(i)) : "");

            if (i == popIndex && filled && !isReducedMotion(getContext())) {
                box.animate().cancel();
                box.setScaleX(0.88f);
                box.setScaleY(0.88f);
                box.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(180L)
                        .setInterpolator(SPRING_POP)
                        .start();
            }
        }

        if (dashView != null) {
            GradientDrawable dg = new GradientDrawable();
            dg.setShape(GradientDrawable.RECTANGLE);
            dg.setCornerRadius(100f * density);
            dg.setColor(errorState ? withAlpha(colorError, 0xAA) : (complete ? colorPrimary : colorOutlineVar));
            dashView.setBackground(dg);
        }
    }

    private void playShake() {
        float amp = 6f * density;
        ValueAnimator anim = ValueAnimator.ofFloat(0f, -1f, 1f, -0.6f, 0.6f, 0f);
        anim.setDuration(300L);
        anim.addUpdateListener(a -> cellsRow.setTranslationX(((Float) a.getAnimatedValue()) * amp));
        anim.start();
    }

    private int dp(float v) {
        return Math.round(v * density);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private static boolean isReducedMotion(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ValueAnimator.areAnimatorsEnabled()) {
            return true;
        }
        if (ctx != null) {
            try {
                float scale = Settings.Global.getFloat(
                        ctx.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
                return scale <= 0.01f;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }
}
