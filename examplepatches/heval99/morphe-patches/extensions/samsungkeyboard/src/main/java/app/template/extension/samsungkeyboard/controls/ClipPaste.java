package app.template.extension.samsungkeyboard.controls;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Paste several clips": a paste button next to the number of ticked items in the clipboard (hold an item to tick). It
 * writes their texts, each on a new line, in the order they were ticked, and ends the selection as Samsung's own pin
 * button does. Hooks and the bridges to the keyboard's classes: samsungkeyboard/features/ClipPastePatch.kt.
 */
@SuppressWarnings("unused")
public final class ClipPaste {
    static final String FEATURE = "samsungkeyboard.paste_several";

    /** The clipboard's mode with pin and delete, opened by holding an item. */
    private static final int SELECTING = 3;
    private static final int WIDTH_DP = 40;
    private static final float DISABLED = 0.4f;

    /** Our button and the ticked clips in the order they were ticked. */
    @SuppressWarnings("AppCompatCustomView")
    private static final class PasteButton extends ImageView {
        List<Object> ticked = new ArrayList<>();

        PasteButton(Context context) {
            super(context);
        }
    }

    /** Patched in where the bar over the clipboard shows its buttons and where it counts the ticked items. */
    public static void update(Object header) {
        try {
            TextView count = counter(header);
            if (count == null) return;
            FrameLayout bar = bar(count);
            PasteButton button = find(bar);
            if (mode(header) != SELECTING || !HevalSettings.isEnabled(FEATURE)) {
                if (button != null) {
                    button.setVisibility(View.GONE);
                    button.ticked = new ArrayList<>();
                }
                return;
            }
            if (bar == null) {
                Log.w("Morphe-SamsungKeyboard", "Paste several clips: no place for the button");
                return;
            }
            if (button == null) button = add(bar, count, header);
            button.ticked = merge(button.ticked, checked(header));
            boolean text = !join(texts(button.ticked)).isEmpty();
            button.setEnabled(text);
            button.setAlpha(text ? 1f : DISABLED);
            button.setVisibility(View.VISIBLE);
            place(button, count);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    /** The clips of [now], those already in [before] first and in that order. The same clip is the same object. */
    static List<Object> merge(List<?> before, List<?> now) {
        List<Object> merged = new ArrayList<>();
        for (Object clip : before) if (holds(now, clip)) merged.add(clip);
        for (Object clip : now) if (!holds(merged, clip)) merged.add(clip);
        return merged;
    }

    private static boolean holds(List<?> clips, Object clip) {
        for (Object other : clips) if (other == clip) return true;
        return false;
    }

    /** The texts below each other; a clip without text (a picture) is left out. */
    static String join(List<String> texts) {
        StringBuilder joined = new StringBuilder();
        for (String text : texts) {
            if (text == null || text.isEmpty()) continue;
            if (joined.length() > 0) joined.append('\n');
            joined.append(text);
        }
        return joined.toString();
    }

    private static List<String> texts(List<Object> clips) {
        List<String> texts = new ArrayList<>();
        for (Object clip : clips) texts.add(text(clip));
        return texts;
    }

    private static void paste(Object header, PasteButton button) {
        try {
            String joined = join(texts(button.ticked));
            if (joined.isEmpty()) return;
            commit(header, joined);
            for (Object clip : button.ticked) untick(clip);
            for (Object clip : clips(header)) untick(clip);
            leave(header);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    /** The frame around the whole bar: a child of it changes nothing for the bar's own views. */
    private static FrameLayout bar(TextView count) {
        if (!(count.getParent() instanceof View)) return null;
        Object frame = ((View) count.getParent()).getParent();
        return frame instanceof FrameLayout ? (FrameLayout) frame : null;
    }

    private static PasteButton find(ViewGroup bar) {
        if (bar == null) return null;
        for (int i = 0; i < bar.getChildCount(); i++) {
            if (bar.getChildAt(i) instanceof PasteButton) return (PasteButton) bar.getChildAt(i);
        }
        return null;
    }

    private static PasteButton add(FrameLayout bar, TextView count, Object header) {
        Context context = count.getContext();
        int ink = count.getCurrentTextColor();
        int width = Math.round(WIDTH_DP * context.getResources().getDisplayMetrics().density);
        int icon = Math.round(EditGlyph.SIZE_DP * context.getResources().getDisplayMetrics().density);
        boolean rightToLeft = count.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        String label = EditButton.PASTE.label(context);

        PasteButton button = new PasteButton(context);
        button.setImageDrawable(new EditGlyph(EditGlyph.PASTE, ink, icon, rightToLeft));
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(ink & 0x00FFFFFF | 0x33000000), null, new ColorDrawable(Color.WHITE)));
        button.setContentDescription(label);
        button.setTooltipText(label);
        button.setSoundEffectsEnabled(false);
        // TalkBack reads the icon as a button, and its name once.
        button.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
                info.setTooltipText(null);
            }
        });
        button.setOnClickListener(view -> paste(header, button));
        bar.addView(button, new FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.MATCH_PARENT));
        // The number gets wider with its digits, and the bar with the keyboard.
        count.addOnLayoutChangeListener((view, l, t, r, b, ol, ot, or, ob) -> place(button, count));
        button.addOnLayoutChangeListener((view, l, t, r, b, ol, ot, or, ob) -> place(button, count));
        return button;
    }

    /** Right before the number, in reading direction. */
    private static void place(View button, TextView count) {
        View row = (View) count.getParent();
        if (row == null || count.getWidth() == 0) return;
        boolean rightToLeft = count.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        button.setX(row.getLeft() + (rightToLeft ? count.getRight() : count.getLeft() - button.getLayoutParams().width));
    }

    /** Replaced by the patch: the number of ticked items in the bar. */
    private static TextView counter(Object header) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: what the clipboard is being used for, 0 for pasting. */
    private static int mode(Object header) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: the ticked clips, as they are in the list. */
    private static List<?> checked(Object header) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: every clip in the list. */
    private static List<?> clips(Object header) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: the clip's text, the one a tap pastes without formatting. */
    private static String text(Object clip) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: writes a text as a tap on a clip does, with its sound or vibration. */
    private static void commit(Object header, String text) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch. */
    private static void untick(Object clip) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Replaced by the patch: back to the usual clipboard, as after pinning. */
    private static void leave(Object header) {
        throw new IllegalStateException("not finished by the patch");
    }

    private ClipPaste() { }
}
