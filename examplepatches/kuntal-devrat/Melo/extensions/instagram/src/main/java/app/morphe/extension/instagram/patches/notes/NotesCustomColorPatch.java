/*
 * Copyright (C) 2026 Melo
 *
 * Based on Notes custom color work by ViictorNunes (crimera/piko#2088),
 * rewritten without obfuscated hardcodes and extended with inline design-icon
 * access, live Notes preview, curated swatches, and preset coexistence for Melo.
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.notes;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ImageSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

import app.morphe.extension.instagram.settings.preference.widgets.InstagramPreferenceStyle;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

import static app.morphe.extension.instagram.utils.IgStr.str;

@SuppressWarnings("unused")
public final class NotesCustomColorPatch {

    private static final int TAG_BUTTON_ATTACHED = 0x5E104E01;
    private static final int TAG_NO_IG_PRESET_CLEAR = 0x5E104E02;
    private static final int TAG_NO_IG_PRESET_APPLY = 0x5E104E03;
    private static final float DISABLED_BUTTON_ALPHA = 0.6f;
    static final int SENTINEL_TEXT_COLOR = 0x014D4501;
    static final int SENTINEL_BUBBLE_COLOR = 0x014D4502;
    private static final int COMPOSE_TILE_DP = 31;
    private static final String SYNC_PLAYBACK_COLOR_HELPER = "$meloSyncPlaybackColor";

    private static final int[] CURATED_SWATCHES = {
            0xFFFFFFFF, // Crisp White
            0xFF1C1E21, // Charcoal
            0xFFFF4081, // Vibrant Pink
            0xFFFF6D00, // Sunset Orange
            0xFFFFD54F, // Warm Gold
            0xFF00E676, // Mint Green
            0xFF29B6F6, // Sky Blue
            0xFF536DFE, // Indigo
            0xFFAB47BC, // Electric Violet
            0xFFEC407A  // Rose
    };

    private static final Map<View, Integer> NOTE_BUBBLE_PRIMARY_COLORS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, PresetState> BUBBLE_PRESET_STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile WeakReference<View> activeCreationBubbleRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> activeCreationFragmentRef = new WeakReference<>(null);
    private static volatile WeakReference<View> activeComposeViewRef = new WeakReference<>(null);
    private static volatile Method syncPlaybackColorMethod;
    private static volatile Class<?> syncPlaybackColorOwnerClass;
    private static volatile NoteSymbolTileDrawable cachedTextTileDrawable;
    private static volatile NoteSymbolTileDrawable cachedBubbleTileDrawable;

    private static final class PresetState {
        boolean initialized;
        int lastPresetSignature;
    }

    private NotesCustomColorPatch() {
    }

    // -------------------------------------------------------------------------
    // Hook entry points invoked from bytecode patches
    // -------------------------------------------------------------------------

    public static boolean hasActiveCustomColor() {
        return Pref.notesCustomTextColorEnabled() || Pref.notesCustomBubbleColorEnabled();
    }

    public static String overrideTextColorHex(String originalHex) {
        if (!Pref.notesCustomTextColorEnabled()) {
            return originalHex;
        }
        String normalized = normalizeHexColor(Pref.notesCustomTextColorHex());
        return normalized != null ? normalized : originalHex;
    }

    public static String overrideBubbleColorHex(String originalHex) {
        if (!Pref.notesCustomBubbleColorEnabled()) {
            return originalHex;
        }
        String normalized = normalizeHexColor(Pref.notesCustomBubbleColorHex());
        return normalized != null ? normalized : originalHex;
    }

    public static Integer overrideTextColorArgb(Integer originalArgb) {
        if (!Pref.notesCustomTextColorEnabled()) {
            return originalArgb;
        }
        Integer parsed = parseColorOrNull(Pref.notesCustomTextColorHex());
        return parsed != null ? parsed : originalArgb;
    }

    public static Integer overrideBubbleColorArgb(Integer originalArgb) {
        if (!Pref.notesCustomBubbleColorEnabled()) {
            return originalArgb;
        }
        Integer parsed = parseColorOrNull(Pref.notesCustomBubbleColorHex());
        return parsed != null ? parsed : originalArgb;
    }

    public static void recordActiveCreationFragment(Object fragment) {
        if (fragment != null) {
            activeCreationFragmentRef = new WeakReference<>(fragment);
        }
    }

    public static int overridePrimaryTextColor(int originalArgb) {
        if (!Pref.notesCustomTextColorEnabled()) {
            return originalArgb;
        }
        Integer parsed = parseColorOrNull(Pref.notesCustomTextColorHex());
        return parsed != null ? parsed : originalArgb;
    }

    public static void onBeforeCreationBubbleApplyColors(
            View bubbleView,
            Object themePack,
            Integer bubbleArgb,
            Integer primaryArgb,
            Integer secondaryArgb
    ) {
        if (bubbleView == null) {
            return;
        }
        activeCreationBubbleRef = new WeakReference<>(bubbleView);
        int signature = computePresetSignature(themePack, bubbleArgb, primaryArgb, secondaryArgb);
        PresetState state = BUBBLE_PRESET_STATES.get(bubbleView);
        if (state == null) {
            state = new PresetState();
            BUBBLE_PRESET_STATES.put(bubbleView, state);
        }

        // If the user actively picked an Instagram built-in preset (different from what was
        // previously bound on this composer view), yield custom overrides to Instagram's preset.
        if (signature != 0 && signature != state.lastPresetSignature) {
            Pref.setNotesCustomTextColorEnabled(false);
            Pref.setNotesCustomBubbleColorEnabled(false);
            refreshBubbleEditorTiles();
        }
        state.initialized = true;
        state.lastPresetSignature = signature;
    }

    public static void onAfterDefaultCreationBubbleBind(View bubbleView) {
        if (bubbleView == null) {
            return;
        }
        activeCreationBubbleRef = new WeakReference<>(bubbleView);
        PresetState state = BUBBLE_PRESET_STATES.get(bubbleView);
        if (state == null) {
            state = new PresetState();
            state.initialized = true;
            state.lastPresetSignature = 0;
            BUBBLE_PRESET_STATES.put(bubbleView, state);
        } else if (state.initialized && state.lastPresetSignature != 0) {
            // Switching back from an Instagram preset to "None / Default" clears custom overrides.
            Pref.setNotesCustomTextColorEnabled(false);
            Pref.setNotesCustomBubbleColorEnabled(false);
            state.lastPresetSignature = 0;
            refreshBubbleEditorTiles();
        }

        if (hasActiveCustomColor()) {
            applyCreationBubbleCustomColors(bubbleView);
        }
        syncCreationPlaybackButtonColor();
    }

    public static void onNoteBubbleThemeApplied(View bubbleView, Integer parsedPrimaryColor) {
        if (bubbleView == null) {
            return;
        }
        if (parsedPrimaryColor != null) {
            NOTE_BUBBLE_PRIMARY_COLORS.put(bubbleView, parsedPrimaryColor);
        } else {
            NOTE_BUBBLE_PRIMARY_COLORS.remove(bubbleView);
        }
        reapplyNoteBubbleColors(bubbleView);
    }

    public static void reapplyNoteBubbleColors(View bubbleView) {
        if (bubbleView == null) {
            return;
        }
        Integer primary = NOTE_BUBBLE_PRIMARY_COLORS.get(bubbleView);
        if (primary == null) {
            return;
        }
        applyDescendantTextColor(bubbleView, primary, false);
    }

    /**
     * Prepends the Text &amp; Bubble custom appearance sentinels before Instagram's Bubble Editor colors
     * so they occupy the first 2 slots of Page 1 and shift the last 2 Instagram colors onto a new
     * trailing section automatically.
     */
    public static ArrayList<Integer> prependBubbleEditorSentinels(List<Integer> originalColors) {
        int baseSize = originalColors != null ? originalColors.size() : 0;
        if (!Pref.enableNotesCustomTextColor()) {
            return originalColors != null ? new ArrayList<>(originalColors) : new ArrayList<>(0);
        }
        ArrayList<Integer> out = new ArrayList<>(baseSize + 2);
        out.add(SENTINEL_TEXT_COLOR);
        out.add(SENTINEL_BUBBLE_COLOR);
        if (originalColors != null) {
            out.addAll(originalColors);
        }
        return out;
    }

    /**
     * Returns the vector tile drawable for our two custom Bubble Editor slots, or {@code null}
     * for normal Instagram color swatches.
     */
    public static Drawable getSentinelTileDrawableOrNull(long packedColor) {
        if (!Pref.enableNotesCustomTextColor()) {
            return null;
        }
        int argb = (int) (packedColor >>> 32);
        if (argb != SENTINEL_TEXT_COLOR && argb != SENTINEL_BUBBLE_COLOR) {
            return null;
        }
        Context ctx = resolveDialogContext(null);
        if (ctx == null) {
            return null;
        }
        boolean isText = argb == SENTINEL_TEXT_COLOR;
        if (isText) {
            NoteSymbolTileDrawable cached = cachedTextTileDrawable;
            if (cached == null) {
                cached = new NoteSymbolTileDrawable(ctx, true);
                cachedTextTileDrawable = cached;
            }
            return cached;
        } else {
            NoteSymbolTileDrawable cached = cachedBubbleTileDrawable;
            if (cached == null) {
                cached = new NoteSymbolTileDrawable(ctx, false);
                cachedBubbleTileDrawable = cached;
            }
            return cached;
        }
    }

    /**
     * Intercepts taps inside Bubble Editor's swatch pager: opens our picker when one of our two
     * sentinel slots was clicked (returning {@code true} so Instagram ignores it as a preset), or
     * clears custom overrides when the user selects any genuine Instagram swatch.
     */
    public static boolean onBubbleEditorSwatchClick(Context context, int colorInt) {
        if (!Pref.enableNotesCustomTextColor()) {
            return false;
        }
        if (colorInt == SENTINEL_TEXT_COLOR || colorInt == SENTINEL_BUBBLE_COLOR) {
            Context dialogCtx = resolveDialogContext(context);
            if (dialogCtx != null) {
                showColorDialog(dialogCtx, colorInt == SENTINEL_TEXT_COLOR);
            }
            return true;
        }
        if (hasActiveCustomColor()) {
            Pref.setNotesCustomTextColorEnabled(false);
            Pref.setNotesCustomBubbleColorEnabled(false);
            syncCreationPlaybackButtonColor();
            refreshBubbleEditorTiles();
            syncBubbleEditorButtonsAfterToggle();
        }
        return false;
    }

    public static void attachBubbleEditorColorPicker(View composeView) {
        if (!Pref.enableNotesCustomTextColor() || composeView == null) {
            return;
        }
        activeComposeViewRef = new WeakReference<>(composeView);
        if (Boolean.TRUE.equals(composeView.getTag(TAG_BUTTON_ATTACHED))) {
            if (hasActiveCustomColor()) {
                syncBubbleEditorButtonsAfterToggle();
            }
            return;
        }
        composeView.setTag(TAG_BUTTON_ATTACHED, Boolean.TRUE);
        if (composeView.getParent() instanceof ViewGroup) {
            hookBubbleEditorClearButton((ViewGroup) composeView.getParent());
            syncBubbleEditorButtonsAfterToggle();
            return;
        }
        composeView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                if (v.getParent() instanceof ViewGroup) {
                    hookBubbleEditorClearButton((ViewGroup) v.getParent());
                }
                syncBubbleEditorButtonsAfterToggle();
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
            }
        });
    }

    private static Context resolveDialogContext(Context preferred) {
        if (preferred != null) {
            return preferred;
        }
        View composeView = activeComposeViewRef.get();
        if (composeView != null && composeView.getContext() != null) {
            return composeView.getContext();
        }
        View bubbleView = activeCreationBubbleRef.get();
        if (bubbleView != null && bubbleView.getContext() != null) {
            return bubbleView.getContext();
        }
        return Utils.getContext();
    }

    private static void hookBubbleEditorClearButton(ViewGroup container) {
        int clearId = ResourceUtils.getIdentifier(ResourceType.ID, "bubble_editor_clear_button");
        if (clearId == 0) {
            return;
        }
        View clearBtn = container.findViewById(clearId);
        if (clearBtn == null) {
            return;
        }
        clearBtn.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                float x = event.getX();
                float y = event.getY();
                if (x >= 0 && x <= v.getWidth() && y >= 0 && y <= v.getHeight()) {
                    Pref.setNotesCustomTextColorEnabled(false);
                    Pref.setNotesCustomBubbleColorEnabled(false);
                    resetAndReapplyCreationBubble(activeCreationBubbleRef.get(), true, true);
                    refreshBubbleEditorTiles();
                    v.post(NotesCustomColorPatch::syncBubbleEditorButtonsAfterToggle);
                }
            }
            return false;
        });
    }

    /**
     * Runs at the end of Bubble Editor's StateFlow {@code emit} so custom Note colors keep
     * {@code bubble_editor_apply_button} and {@code bubble_editor_clear_button} enabled even when
     * no built-in Instagram preset is selected.
     */
    public static void syncBubbleEditorButtonsFromEmit() {
        if (!Pref.enableNotesCustomTextColor()) {
            return;
        }
        View anchor = resolveEditorAnchorView();
        if (anchor == null) {
            return;
        }
        syncBubbleEditorButtons(anchor, true);
    }

    static void syncBubbleEditorButtonsAfterToggle() {
        View anchor = resolveEditorAnchorView();
        if (anchor == null) {
            return;
        }
        syncBubbleEditorButtons(anchor, false);
    }

    private static View resolveEditorAnchorView() {
        View composeView = activeComposeViewRef.get();
        if (composeView != null) {
            return composeView;
        }
        return activeCreationBubbleRef.get();
    }

    private static View findBubbleEditorView(View anchor, String idName) {
        int id = ResourceUtils.getIdentifier(ResourceType.ID, idName);
        if (id == 0) {
            return null;
        }
        for (View cur = anchor; cur != null;
             cur = (cur.getParent() instanceof View) ? (View) cur.getParent() : null) {
            View found = cur.findViewById(id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static void syncBubbleEditorButtons(View anchor, boolean fromEmit) {
        View applyBtn = findBubbleEditorView(anchor, "bubble_editor_apply_button");
        View clearBtn = findBubbleEditorView(anchor, "bubble_editor_clear_button");
        syncBubbleEditorButtons(applyBtn, clearBtn, fromEmit);
    }

    static void syncBubbleEditorButtons(View applyBtn, View clearBtn, boolean fromEmit) {
        if (applyBtn != null && (fromEmit || applyBtn.getTag(TAG_NO_IG_PRESET_APPLY) == null)) {
            applyBtn.setTag(TAG_NO_IG_PRESET_APPLY, !applyBtn.isEnabled());
        }
        if (clearBtn != null && (fromEmit || clearBtn.getTag(TAG_NO_IG_PRESET_CLEAR) == null)) {
            clearBtn.setTag(TAG_NO_IG_PRESET_CLEAR, !clearBtn.isEnabled());
        }
        if (hasActiveCustomColor()) {
            enableBubbleEditorButton(applyBtn);
            enableBubbleEditorButton(clearBtn);
        } else if (!fromEmit) {
            restoreBubbleEditorButton(applyBtn, TAG_NO_IG_PRESET_APPLY, true);
            restoreBubbleEditorButton(clearBtn, TAG_NO_IG_PRESET_CLEAR, false);
        }
    }

    private static void enableBubbleEditorButton(View button) {
        if (button == null) {
            return;
        }
        if (button.getVisibility() != View.VISIBLE) {
            button.setVisibility(View.VISIBLE);
        }
        button.setEnabled(true);
        button.setAlpha(1f);
    }

    private static void restoreBubbleEditorButton(View button, int tagKey, boolean dimWhenDisabled) {
        if (button != null && Boolean.TRUE.equals(button.getTag(tagKey))) {
            button.setEnabled(false);
            if (dimWhenDisabled) {
                button.setAlpha(DISABLED_BUTTON_ALPHA);
            }
        }
    }

    private static void refreshBubbleEditorTiles() {
        NoteSymbolTileDrawable t = cachedTextTileDrawable;
        if (t != null) {
            t.invalidateSelf();
        }
        NoteSymbolTileDrawable b = cachedBubbleTileDrawable;
        if (b != null) {
            b.invalidateSelf();
        }
        View composeView = activeComposeViewRef.get();
        if (composeView != null) {
            composeView.invalidate();
        }
    }

    public static void attachThemeButton(View themeButton) {
        // Legacy entry point kept as a safe no-op; customization tiles now live directly inside Bubble Editor.
    }

    // -------------------------------------------------------------------------
    // Creation bubble live preview helpers
    // -------------------------------------------------------------------------

    private static void applyCreationBubbleCustomColors(View bubbleView) {
        if (bubbleView == null) {
            return;
        }
        if (Pref.notesCustomBubbleColorEnabled()) {
            Integer bubbleArgb = parseColorOrNull(Pref.notesCustomBubbleColorHex());
            if (bubbleArgb != null) {
                setCreationBubblePaintAndBackground(bubbleView, bubbleArgb);
            }
        }
        if (Pref.notesCustomTextColorEnabled()) {
            Integer textArgb = parseColorOrNull(Pref.notesCustomTextColorHex());
            if (textArgb != null) {
                applyDescendantTextColor(bubbleView, textArgb, true);
            }
        }
        bubbleView.invalidate();
    }

    private static void resetAndReapplyCreationBubble(View bubbleView, boolean resetText, boolean resetBubble) {
        if (bubbleView == null) {
            return;
        }
        boolean night = isNightMode(bubbleView.getContext());
        if (resetBubble) {
            int defaultBg = night ? 0xFF262626 : 0xFFFFFFFF;
            clearSinglePaintField(bubbleView);
            invokeSetBubbleBackgroundColor(bubbleView, defaultBg);
        }
        if (resetText) {
            int defaultText = night ? 0xFFFFFFFF : 0xFF000000;
            applyDescendantTextColor(bubbleView, defaultText, true);
        }
        applyCreationBubbleCustomColors(bubbleView);
    }

    private static void setCreationBubblePaintAndBackground(View bubbleView, int argb) {
        Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(argb);
        setSinglePaintField(bubbleView, dotPaint);
        invokeSetBubbleBackgroundColor(bubbleView, argb);
    }

    private static void invokeSetBubbleBackgroundColor(View bubbleView, int argb) {
        try {
            Method m = bubbleView.getClass().getMethod("setBubbleBackgroundColor", int.class);
            m.invoke(bubbleView, argb);
        } catch (Throwable ignored) {
        }
    }

    private static void setSinglePaintField(View view, Paint paint) {
        try {
            for (Field field : view.getClass().getDeclaredFields()) {
                if (field.getType() == Paint.class) {
                    field.setAccessible(true);
                    field.set(view, paint);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void clearSinglePaintField(View view) {
        setSinglePaintField(view, null);
    }

    private static void applyDescendantTextColor(View root, int textColor, boolean applyHint) {
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            tv.setTextColor(textColor);
            if (applyHint) {
                tv.setHintTextColor(hintColorFor(textColor));
                tintTextViewDrawables(tv, textColor);
            }
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyDescendantTextColor(group.getChildAt(i), textColor, applyHint);
            }
        }
    }

    private static void tintTextViewDrawables(TextView tv, int textColor) {
        tintDrawableArray(tv.getCompoundDrawablesRelative(), textColor);
        tintDrawableArray(tv.getCompoundDrawables(), textColor);
        CharSequence text = tv.getText();
        if (text instanceof Spanned) {
            Spanned spanned = (Spanned) text;
            ImageSpan[] spans = spanned.getSpans(0, spanned.length(), ImageSpan.class);
            if (spans != null) {
                for (ImageSpan span : spans) {
                    if (span == null) {
                        continue;
                    }
                    Drawable d = span.getDrawable();
                    if (d != null) {
                        d.mutate().setColorFilter(textColor, PorterDuff.Mode.SRC_IN);
                    }
                }
            }
        }
    }

    private static void tintDrawableArray(Drawable[] drawables, int textColor) {
        if (drawables == null) {
            return;
        }
        for (Drawable drawable : drawables) {
            if (drawable != null) {
                drawable.mutate().setColorFilter(textColor, PorterDuff.Mode.SRC_IN);
            }
        }
    }

    static void syncCreationPlaybackButtonColor() {
        Object fragment = activeCreationFragmentRef.get();
        if (fragment == null) {
            return;
        }
        try {
            Class<?> ownerClass = fragment.getClass();
            Method helper = syncPlaybackColorMethod;
            if (helper == null || syncPlaybackColorOwnerClass != ownerClass) {
                helper = ownerClass.getDeclaredMethod(SYNC_PLAYBACK_COLOR_HELPER, Object.class);
                helper.setAccessible(true);
                syncPlaybackColorMethod = helper;
                syncPlaybackColorOwnerClass = ownerClass;
            }
            helper.invoke(null, fragment);
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Color Picker Dialog
    // -------------------------------------------------------------------------

    public static void showColorDialog(Context context, boolean isTextColor) {
        Context dialogCtx = InstagramPreferenceStyle.dialogContext(context);
        boolean night = isNightMode(dialogCtx);

        int fallbackColor = isTextColor
                ? (night ? 0xFFFFFFFF : 0xFF1C1E21)
                : 0xFFFF4081;
        String storedHex = isTextColor ? Pref.notesCustomTextColorHex() : Pref.notesCustomBubbleColorHex();
        Integer parsedStored = parseColorOrNull(storedHex);
        final int[] currentColor = {parsedStored != null ? parsedStored : fallbackColor};

        final int otherTextColor = Pref.notesCustomTextColorEnabled()
                ? orFallback(parseColorOrNull(Pref.notesCustomTextColorHex()), night ? 0xFFFFFFFF : 0xFF1C1E21)
                : (night ? 0xFFFFFFFF : 0xFF1C1E21);
        final int otherBubbleColor = Pref.notesCustomBubbleColorEnabled()
                ? orFallback(parseColorOrNull(Pref.notesCustomBubbleColorHex()), night ? 0xFF262626 : 0xFFFFFFFF)
                : (night ? 0xFF262626 : 0xFFFFFFFF);

        float[] hsv = new float[3];
        Color.colorToHSV(currentColor[0], hsv);

        int pad = dp(dialogCtx, 16);
        LinearLayout content = new LinearLayout(dialogCtx);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(pad, dp(dialogCtx, 12), pad, dp(dialogCtx, 8));

        // 1. Live preview pill showing text + bubble colors together
        LinearLayout previewContainer = new LinearLayout(dialogCtx);
        previewContainer.setGravity(Gravity.CENTER);
        previewContainer.setPadding(0, dp(dialogCtx, 4), 0, dp(dialogCtx, 14));

        TextView previewPill = new TextView(dialogCtx);
        previewPill.setText(str("piko_notes_preview_sample"));
        previewPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        previewPill.setTypeface(Typeface.DEFAULT_BOLD);
        previewPill.setPadding(dp(dialogCtx, 18), dp(dialogCtx, 10), dp(dialogCtx, 18), dp(dialogCtx, 10));
        GradientDrawable previewBg = new GradientDrawable();
        previewBg.setCornerRadius(dp(dialogCtx, 20));
        previewBg.setStroke(dp(dialogCtx, 1), night ? 0x33FFFFFF : 0x1F000000);
        previewPill.setBackground(previewBg);
        previewContainer.addView(previewPill);
        content.addView(previewContainer);

        // 2. SV square + Hue bar + Swatches + HEX editor
        SatValPickerView svPicker = new SatValPickerView(dialogCtx);
        svPicker.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(dialogCtx, 175)));
        content.addView(svPicker);

        HueSliderView hueSlider = new HueSliderView(dialogCtx);
        LinearLayout.LayoutParams hueLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(dialogCtx, 26));
        hueLp.topMargin = dp(dialogCtx, 12);
        content.addView(hueSlider, hueLp);

        LinearLayout swatchRow = new LinearLayout(dialogCtx);
        swatchRow.setOrientation(LinearLayout.HORIZONTAL);
        swatchRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams swatchRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swatchRowLp.topMargin = dp(dialogCtx, 14);
        content.addView(swatchRow, swatchRowLp);

        LinearLayout hexRow = new LinearLayout(dialogCtx);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hexRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hexRowLp.topMargin = dp(dialogCtx, 14);

        ColorDotView activeDot = new ColorDotView(dialogCtx);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(dialogCtx, 34), dp(dialogCtx, 34));
        dotLp.setMarginEnd(dp(dialogCtx, 12));
        hexRow.addView(activeDot, dotLp);

        EditText hexInput = new EditText(dialogCtx);
        hexInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        hexInput.setSingleLine(true);
        hexInput.setTextColor(night ? 0xFFFFFFFF : 0xFF111111);
        hexInput.setHint("#FFFFFF");
        hexInput.setHintTextColor(night ? 0x66FFFFFF : 0x66000000);
        hexInput.setTypeface(Typeface.MONOSPACE);
        hexInput.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hexRow.addView(hexInput);
        content.addView(hexRow, hexRowLp);

        final boolean[] internalUpdate = {false};

        Runnable syncUiFromColor = () -> {
            internalUpdate[0] = true;
            try {
                int color = currentColor[0];
                activeDot.setColor(color);
                previewBg.setColor(isTextColor ? otherBubbleColor : color);
                previewPill.setTextColor(isTextColor ? color : otherTextColor);

                String formatted = formatHex(color);
                if (!formatted.equalsIgnoreCase(hexInput.getText().toString().trim())) {
                    hexInput.setText(formatted);
                    hexInput.setSelection(formatted.length());
                }
            } finally {
                internalUpdate[0] = false;
            }
        };

        svPicker.setHue(hsv[0]);
        svPicker.setSatVal(hsv[1], hsv[2]);
        hueSlider.setHue(hsv[0]);
        syncUiFromColor.run();

        svPicker.setListener((sat, val) -> {
            hsv[1] = sat;
            hsv[2] = val;
            currentColor[0] = Color.HSVToColor(hsv);
            syncUiFromColor.run();
        });

        hueSlider.setListener(hue -> {
            hsv[0] = hue;
            svPicker.setHue(hue);
            currentColor[0] = Color.HSVToColor(hsv);
            syncUiFromColor.run();
        });

        for (int swatchColor : CURATED_SWATCHES) {
            ColorDotView dot = new ColorDotView(dialogCtx);
            dot.setColor(swatchColor);
            int size = dp(dialogCtx, 24);
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(size, size);
            sLp.setMargins(dp(dialogCtx, 3), 0, dp(dialogCtx, 3), 0);
            dot.setOnClickListener(v -> {
                currentColor[0] = swatchColor;
                Color.colorToHSV(swatchColor, hsv);
                hueSlider.setHue(hsv[0]);
                svPicker.setHue(hsv[0]);
                svPicker.setSatVal(hsv[1], hsv[2]);
                syncUiFromColor.run();
            });
            swatchRow.addView(dot, sLp);
        }

        hexInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (internalUpdate[0]) {
                    return;
                }
                Integer parsed = parseColorOrNull(s.toString());
                if (parsed == null) {
                    return;
                }
                currentColor[0] = parsed;
                Color.colorToHSV(parsed, hsv);
                hueSlider.setHue(hsv[0]);
                svPicker.setHue(hsv[0]);
                svPicker.setSatVal(hsv[1], hsv[2]);
                activeDot.setColor(parsed);
                previewBg.setColor(isTextColor ? otherBubbleColor : parsed);
                previewPill.setTextColor(isTextColor ? parsed : otherTextColor);
            }
        });

        ScrollView scroll = new ScrollView(dialogCtx);
        scroll.addView(content);

        AlertDialog pickerDialog = new AlertDialog.Builder(dialogCtx)
                .setTitle(str(isTextColor ? "piko_notes_text_color_title" : "piko_notes_bubble_color_title"))
                .setView(scroll)
                .setPositiveButton(str("piko_ok"), (dialog, which) -> {
                    String finalHex = formatHex(currentColor[0]);
                    if (isTextColor) {
                        Pref.setNotesCustomTextColorEnabled(true);
                        Pref.setNotesCustomTextColorHex(finalHex);
                    } else {
                        Pref.setNotesCustomBubbleColorEnabled(true);
                        Pref.setNotesCustomBubbleColorHex(finalHex);
                    }
                    applyCreationBubbleCustomColors(activeCreationBubbleRef.get());
                    syncCreationPlaybackButtonColor();
                    refreshBubbleEditorTiles();
                    syncBubbleEditorButtonsAfterToggle();
                })
                .setNeutralButton(str("piko_reset"), (dialog, which) -> {
                    if (isTextColor) {
                        Pref.setNotesCustomTextColorEnabled(false);
                    } else {
                        Pref.setNotesCustomBubbleColorEnabled(false);
                    }
                    resetAndReapplyCreationBubble(activeCreationBubbleRef.get(), isTextColor, !isTextColor);
                    syncCreationPlaybackButtonColor();
                    refreshBubbleEditorTiles();
                    syncBubbleEditorButtonsAfterToggle();
                })
                .setNegativeButton(str("piko_cancel"), null)
                .create();
        app.morphe.extension.instagram.patches.navigation.GlassNavigationBar.applyDialogGlass(pickerDialog);
        pickerDialog.show();
    }

    // -------------------------------------------------------------------------
    // Pure color & preset state helpers (package-private for unit tests)
    // -------------------------------------------------------------------------

    static int computePresetSignature(
            Object themePack,
            Integer bubbleArgb,
            Integer primaryArgb,
            Integer secondaryArgb
    ) {
        if (themePack == null && bubbleArgb == null && primaryArgb == null && secondaryArgb == null) {
            return 0;
        }
        int id = themePack != null ? System.identityHashCode(themePack) : 0;
        int hash = Objects.hash(id, bubbleArgb, primaryArgb, secondaryArgb);
        return hash == 0 ? 1 : hash;
    }

    static String normalizeHexColor(String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.charAt(0) != '#') {
            trimmed = "#" + trimmed;
        }
        if (trimmed.length() != 7) {
            return null;
        }
        for (int i = 1; i < 7; i++) {
            char c = trimmed.charAt(i);
            boolean hex = (c >= '0' && c <= '9')
                    || (c >= 'a' && c <= 'f')
                    || (c >= 'A' && c <= 'F');
            if (!hex) {
                return null;
            }
        }
        return trimmed.toUpperCase(Locale.US);
    }

    static Integer parseColorOrNull(String hex) {
        String normalized = normalizeHexColor(hex);
        if (normalized == null) {
            return null;
        }
        try {
            return Color.parseColor(normalized);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    static int hintColorFor(int textColor) {
        return (textColor & 0x00FFFFFF) | 0x99000000;
    }

    private static String formatHex(int color) {
        return String.format(Locale.US, "#%06X", color & 0x00FFFFFF);
    }

    private static int orFallback(Integer value, int fallback) {
        return value != null ? value : fallback;
    }

    private static boolean isNightMode(Context ctx) {
        int mask = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, int dpValue) {
        return Math.round(dpValue * ctx.getResources().getDisplayMetrics().density);
    }

    // -------------------------------------------------------------------------
    // Custom Picker Controls
    // -------------------------------------------------------------------------

    private static final class ColorDotView extends View {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        ColorDotView(Context context) {
            super(context);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(Color.WHITE);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(Math.max(2f, context.getResources().getDisplayMetrics().density * 1.4f));
            borderPaint.setColor(0x99FFFFFF);
        }

        void setColor(int color) {
            fillPaint.setColor(color);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = Math.min(cx, cy) - borderPaint.getStrokeWidth();
            canvas.drawCircle(cx, cy, radius, fillPaint);
            canvas.drawCircle(cx, cy, radius, borderPaint);
        }
    }

    private static final class SatValPickerView extends View {
        interface OnChangeListener {
            void onChange(float sat, float val);
        }

        private final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float hue = 0f;
        private float sat = 1f;
        private float val = 1f;
        private OnChangeListener listener;

        SatValPickerView(Context context) {
            super(context);
            outerRingPaint.setStyle(Paint.Style.STROKE);
            outerRingPaint.setStrokeWidth(dp(context, 3));
            outerRingPaint.setColor(Color.WHITE);
            innerRingPaint.setStyle(Paint.Style.STROKE);
            innerRingPaint.setStrokeWidth(dp(context, 1));
            innerRingPaint.setColor(0x88000000);
        }

        void setHue(float hue) {
            this.hue = hue;
            updateShader();
            invalidate();
        }

        void setSatVal(float sat, float val) {
            this.sat = Math.max(0f, Math.min(1f, sat));
            this.val = Math.max(0f, Math.min(1f, val));
            invalidate();
        }

        void setListener(OnChangeListener listener) {
            this.listener = listener;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            updateShader();
        }

        private void updateShader() {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            int pureHue = Color.HSVToColor(new float[]{hue, 1f, 1f});
            Shader valShader = new LinearGradient(0, 0, 0, h, Color.WHITE, Color.BLACK, Shader.TileMode.CLAMP);
            Shader satShader = new LinearGradient(0, 0, w, 0, Color.WHITE, pureHue, Shader.TileMode.CLAMP);
            shaderPaint.setShader(new ComposeShader(valShader, satShader, PorterDuff.Mode.MULTIPLY));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float r = dp(getContext(), 10);
            canvas.drawRoundRect(0, 0, getWidth(), getHeight(), r, r, shaderPaint);
            float cx = sat * getWidth();
            float cy = (1f - val) * getHeight();
            float indicatorR = dp(getContext(), 9);
            canvas.drawCircle(cx, cy, indicatorR, outerRingPaint);
            canvas.drawCircle(cx, cy, indicatorR + dp(getContext(), 1), innerRingPaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (getWidth() <= 0 || getHeight() <= 0) {
                return false;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
            sat = Math.max(0f, Math.min(1f, event.getX() / getWidth()));
            val = Math.max(0f, Math.min(1f, 1f - (event.getY() / getHeight())));
            invalidate();
            if (listener != null) {
                listener.onChange(sat, val);
            }
            return true;
        }
    }

    private static final class HueSliderView extends View {
        interface OnChangeListener {
            void onChange(float hue);
        }

        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float hue = 0f;
        private OnChangeListener listener;

        HueSliderView(Context context) {
            super(context);
            thumbPaint.setStyle(Paint.Style.STROKE);
            thumbPaint.setStrokeWidth(dp(context, 3));
            thumbPaint.setColor(Color.WHITE);
        }

        void setHue(float hue) {
            this.hue = Math.max(0f, Math.min(360f, hue));
            invalidate();
        }

        void setListener(OnChangeListener listener) {
            this.listener = listener;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w <= 0) {
                return;
            }
            int[] hues = {
                    0xFFFF0000, 0xFFFFFF00, 0xFF00FF00,
                    0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000
            };
            barPaint.setShader(new LinearGradient(0, 0, w, 0, hues, null, Shader.TileMode.CLAMP));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float r = getHeight() / 2f;
            canvas.drawRoundRect(0, 0, getWidth(), getHeight(), r, r, barPaint);
            float thumbX = (hue / 360f) * getWidth();
            canvas.drawCircle(thumbX, getHeight() / 2f, Math.max(4f, r - dp(getContext(), 2)), thumbPaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (getWidth() <= 0) {
                return false;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
            hue = Math.max(0f, Math.min(360f, (event.getX() / getWidth()) * 360f));
            invalidate();
            if (listener != null) {
                listener.onChange(hue);
            }
            return true;
        }
    }

    /**
     * Compact rounded-square swatch tile matching Instagram Bubble Editor tiles:
     * - Text color mode: clean "Aa" symbol with active color bar underneath.
     * - Bubble color mode: clean thought-bubble glyph (pill + trailing dots) tinted by active bubble color.
     */
    private static final class NoteSymbolTileDrawable extends Drawable {
        private final boolean isTextColor;
        private final float density;
        private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint symbolPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cardRect = new RectF();
        private final RectF barRect = new RectF();
        private final RectF bubbleRect = new RectF();

        NoteSymbolTileDrawable(Context ctx, boolean isTextColor) {
            this.isTextColor = isTextColor;
            this.density = ctx.getResources().getDisplayMetrics().density;

            cardPaint.setStyle(Paint.Style.FILL);
            cardPaint.setColor(0xFF1E2128);

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(1.3f * density);

            symbolPaint.setTextAlign(Paint.Align.CENTER);
            symbolPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

            accentPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.round(COMPOSE_TILE_DP * density);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(COMPOSE_TILE_DP * density);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;

            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float radius = Math.min(b.width(), b.height()) / 2f - 0.75f * density;
            if (radius <= 0f) return;

            canvas.drawCircle(cx, cy, radius, cardPaint);

            boolean active = isTextColor
                    ? Pref.notesCustomTextColorEnabled()
                    : Pref.notesCustomBubbleColorEnabled();
            Integer activeColor = isTextColor
                    ? (active ? parseColorOrNull(Pref.notesCustomTextColorHex()) : null)
                    : (active ? parseColorOrNull(Pref.notesCustomBubbleColorHex()) : null);

            borderPaint.setColor(active && activeColor != null ? activeColor : 0xFF565C68);
            borderPaint.setStrokeWidth((active ? 1.8f : 1.25f) * density);
            canvas.drawCircle(cx, cy, radius, borderPaint);

            if (isTextColor) {
                symbolPaint.setStyle(Paint.Style.FILL);
                symbolPaint.setColor(0xFFF4F6F9);
                symbolPaint.setTextSize(13.0f * density);
                Paint.FontMetrics fm = symbolPaint.getFontMetrics();
                float textY = cy - (fm.ascent + fm.descent) / 2f - 2.0f * density;
                canvas.drawText("Aa", cx, textY, symbolPaint);

                float barW = 13f * density;
                float barH = 2.8f * density;
                float barTop = cy + 6.0f * density;
                barRect.set(cx - barW / 2f, barTop, cx + barW / 2f, barTop + barH);
                accentPaint.setStyle(Paint.Style.FILL);
                accentPaint.setColor(activeColor != null ? activeColor : 0xFF98A1B0);
                canvas.drawRoundRect(barRect, barH / 2f, barH / 2f, accentPaint);
            } else {
                float bw = 16.5f * density;
                float bh = 11.0f * density;
                float left = cx - bw / 2f;
                float top = cy - bh / 2f - 1.5f * density;
                bubbleRect.set(left, top, left + bw, top + bh);
                float br = bh / 2f;

                if (activeColor != null) {
                    accentPaint.setStyle(Paint.Style.FILL);
                    accentPaint.setColor(activeColor);
                    canvas.drawRoundRect(bubbleRect, br, br, accentPaint);
                }
                symbolPaint.setStyle(Paint.Style.STROKE);
                symbolPaint.setStrokeWidth(1.5f * density);
                symbolPaint.setColor(0xFFF4F6F9);
                canvas.drawRoundRect(bubbleRect, br, br, symbolPaint);

                float dot1X = left + 4.0f * density;
                float dot1Y = bubbleRect.bottom + 2.2f * density;
                float dot2X = left + 1.8f * density;
                float dot2Y = bubbleRect.bottom + 4.4f * density;
                accentPaint.setStyle(Paint.Style.FILL);
                accentPaint.setColor(activeColor != null ? activeColor : 0xFFF4F6F9);
                canvas.drawCircle(dot1X, dot1Y, 1.8f * density, accentPaint);
                canvas.drawCircle(dot2X, dot2Y, 1.1f * density, accentPaint);
                if (activeColor != null) {
                    symbolPaint.setStrokeWidth(0.9f * density);
                    canvas.drawCircle(dot1X, dot1Y, 1.8f * density, symbolPaint);
                }
            }
        }

        @Override
        public void setAlpha(int alpha) {
            cardPaint.setAlpha(alpha);
            borderPaint.setAlpha(alpha);
            symbolPaint.setAlpha(alpha);
            accentPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            cardPaint.setColorFilter(colorFilter);
            borderPaint.setColorFilter(colorFilter);
            symbolPaint.setColorFilter(colorFilter);
            accentPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
