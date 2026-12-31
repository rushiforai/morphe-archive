package io.github.sabopura.violatv.appearance;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.playback.LiveCaptions;
import io.github.sabopura.violatv.playback.Tools;

/** Hide only explicit exclusions. New tools default to visible, and pins remain independent. */
public final class MenuVisibility extends LinearLayout {
    private static final int KEY = Features.LIST_INTERFACE_CLEAR_STAGE_HIDDEN;

    static boolean includes(String tool) {
        for (String hidden : Settings.words(KEY)) if (tool.equals(hidden)) return false;
        return true;
    }

    public static boolean shown(String tool) {
        int required = Tools.prerequisite(tool);
        return includes(tool) && (required < 0 || Settings.switched(required));
    }

    static void change(Context context, String tool, boolean show) {
        Set<String> hidden = new LinkedHashSet<>(Arrays.asList(Settings.words(KEY)));
        int required = Tools.prerequisite(tool);
        int enable = show && required >= 0 && !Settings.switched(required) ? required : -1;
        // Mute/Lock and Speed/Catch up share switches. Don't turn on their sibling's menu entry.
        if (enable >= 0) {
            for (String other : Tools.ALL) if (Tools.prerequisite(other) == enable) hidden.add(other);
        }
        if (show) hidden.remove(tool);
        else hidden.add(tool);
        Settings.keep(context, KEY, String.join("\n", hidden), enable);
        if (enable == Features.PLAYBACK_LIVE_CAPTIONS) LiveCaptions.resumeFromSettings(context);
    }

    public MenuVisibility(Context context) {
        this(context, null);
    }

    public MenuVisibility(Context context, Runnable onChanged) {
        super(context);
        setOrientation(VERTICAL);
        StageColors colors = new StageColors(context);
        float d = context.getResources().getDisplayMetrics().density;
        int pad = Math.round(15 * d);
        setPadding(pad, Math.round(8 * d), pad, Math.round(8 * d));
        setBackground(PlayerStyle.face(colors.face, StageColors.mix(colors.face, colors.text, .15f), 18 * d, d));
        TextView hint = new TextView(context);
        hint.setText(colors.text(Features.LIST_HINT_EN[KEY], Features.LIST_HINT_JA[KEY]));
        hint.setTextColor(colors.text2);
        hint.setTextSize(13);
        hint.setPadding(0, pad / 2, 0, pad / 2);
        addView(hint);
        for (String tool : Tools.ALL) {
            Switch row = new Switch(context);
            boolean supported = Tools.supported(tool);
            row.setEnabled(supported);
            row.setAlpha(supported ? 1 : .55f);
            String detail = supported ? condition(colors, tool)
                    : colors.text("Unavailable in this setup", "現在の構成では使えません");
            SpannableStringBuilder text = new SpannableStringBuilder(Tools.title(tool));
            if (detail != null) {
                text.append('\n');
                int start = text.length();
                text.append(detail);
                text.setSpan(new RelativeSizeSpan(.82f), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                text.setSpan(new ForegroundColorSpan(colors.text2), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            row.setText(text);
            row.setPadding(0, pad / 2, 0, pad / 2);
            row.setSwitchPadding(pad);
            row.setTextColor(colors.text);
            row.setTypeface(colors.semibold);
            row.setTextSize(15);
            row.setMinimumHeight(Math.round(50 * d));
            StageIcon glyph = new StageIcon(tool, colors.text2);
            glyph.setBounds(0, 0, Math.round(20 * d), Math.round(20 * d));
            row.setCompoundDrawablesRelative(glyph, null, null, null);
            row.setCompoundDrawablePadding(Math.round(10 * d));
            row.setChecked(supported && shown(tool));
            row.setOnCheckedChangeListener((button, checked) -> {
                try {
                    change(context, tool, checked);
                    if (onChanged != null) onChanged.run();
                } catch (Throwable error) {
                    row.setChecked(!checked);
                    Guard.failed(Features.INTERFACE_CLEAR_STAGE, error);
                }
            });
            addView(row);
        }
    }

    private static String condition(StageColors c, String tool) {
        switch (tool) {
            case Tools.RELOAD: return c.text("Live streams only", "ライブ配信のみ");
            case Tools.CAPTIONS: return c.text("Uses your speech recognition settings", "設定中の音声認識を使用");
            case Tools.MUTE: return c.text("Players with a speaker button", "スピーカーボタンがあるとき");
            case Tools.LOCK: return c.text("Hold the lock to unlock", "解除は鍵ボタンを長押し");
            case Tools.CHAPTERS: return c.text("Videos with chapters only", "チャプターのある動画のみ");
            case Tools.CATCH_UP: return c.text("Live at 1×, 3 s or more behind target", "等速のライブで目標より3秒以上遅れたとき");
            case Tools.AUDIO_ONLY: return c.text("Streams with audio-only playback", "音声のみで再生できる配信");
            default: return null;
        }
    }
}
