package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Test double matching Rambler Enhancements v1.3.8's waveform runtime ABI. */
public final class RamblerWaveformRuntime {
    public static volatile int lastLevel = -1;
    public static volatile int drawCalls;

    private RamblerWaveformRuntime() {
    }

    public static void onSpeechLevel(int level, Drawable drawable, View view) {
        lastLevel = level;
    }

    public static boolean maybeDraw(Drawable drawable, Canvas canvas) {
        drawCalls++;
        return true;
    }
}
