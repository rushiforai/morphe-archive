/*
 * Derived from Liquid-Glass-Android (https://github.com/QWEA0/Liquid-Glass-Android): ported from
 * Kotlin to Java and reduced to the GPU path for the Zalo liquid glass navigation bar.
 *
 * MIT License
 *
 * Copyright (c) 2025-2026 pandadog
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package app.template.extension.zalo.navigation.liquidglass;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.RenderNode;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.ArrayList;

/**
 * Draws the backdrop source into a canvas while leaving the glass out.
 *
 * <p>Calling {@code source.draw(canvas)} directly is only safe when the glass is not inside the
 * source. When the source is an ancestor, every container on the path to the glass would be
 * re-recorded while it is already recording (crash) or reference the glass's own node (cycle). So
 * each level is drawn with the public {@link View#draw(Canvas)}, the branch holding the glass is
 * hidden with {@code setTransitionVisibility} and drawn again on its own, positioned by the
 * on-screen offset. Only one level of nested sampling is allowed: inside another glass's capture
 * the other glass views directly under the host are hidden too.
 *
 * <p>Dropped from the original: the WebView hardware-layer cache (Zalo's main tabs host no
 * WebView under the navigation bar).
 */
final class BackdropCapture {
    /** Captures in progress (main thread only); above 0 means this draw is inside some glass's capture. */
    private static int depth;

    private final int[] hostLocation = new int[2];
    private final int[] childLocation = new int[2];
    private final ArrayList<View> nestedHidden = new ArrayList<>();

    /** Draws {@code source} into {@code canvas} (origin at the source's top-left), skipping {@code glass}. */
    // Only the Android 12+ blur and Android 13+ lens renderers call this.
    @TargetApi(Build.VERSION_CODES.S)
    void draw(Canvas canvas, View source, View glass) {
        drawLevel(canvas, source, glass);
    }

    @TargetApi(Build.VERSION_CODES.S)
    private void drawLevel(Canvas canvas, View host, View glass) {
        View branch = childOnPathTo(host, glass);
        drawContent(canvas, host, branch != null ? branch : glass);
        if (branch == null || branch == glass) return;

        host.getLocationOnScreen(hostLocation);
        branch.getLocationOnScreen(childLocation);
        float dx = childLocation[0] - hostLocation[0];
        float dy = childLocation[1] - hostLocation[1];
        boolean clip = !(host instanceof ViewGroup) || ((ViewGroup) host).getClipChildren();

        int save = canvas.save();
        if (clip) canvas.clipRect(0f, 0f, host.getWidth(), host.getHeight());
        canvas.translate(dx, dy);
        if (clip) canvas.clipRect(0f, 0f, branch.getWidth(), branch.getHeight());
        drawLevel(canvas, branch, glass);
        canvas.restoreToCount(save);
    }

    /** Draws {@code host} itself while {@code hidden} is INVISIBLE, so dispatchDraw skips it. */
    @TargetApi(Build.VERSION_CODES.S)
    private void drawContent(Canvas canvas, View host, View hidden) {
        int save = canvas.save();
        // setTransitionVisibility only flips the flag; it does not invalidate.
        hidden.setTransitionVisibility(View.INVISIBLE);
        boolean nested = depth > 0;
        if (nested) hideOtherGlass(host, hidden);
        depth++;
        try {
            drawHost(canvas, host);
        } finally {
            depth--;
            if (nested) {
                for (View view : nestedHidden) view.setTransitionVisibility(View.VISIBLE);
                nestedHidden.clear();
            }
            hidden.setTransitionVisibility(View.VISIBLE);
            canvas.restoreToCount(save);
        }
    }

    /**
     * Runs {@code host.draw} inside a throwaway RenderNode.
     *
     * <p>On API 31+ an overscrolled host (the main ViewPager pulled past its first or last page)
     * draws a stretch EdgeEffect, which does not paint pixels but calls {@code stretch()} on the
     * RenderNode that owns the recording canvas. Recorded straight into the glass's own long-lived
     * node, that stretch distorts the pill and drop lens and is never cleared (the framework only
     * clears it on nodes that views own), so it lingers until the effect animates back to zero. A
     * fresh node per draw takes the stretch for this frame only, matching the stretched content on
     * screen.
     */
    private static void drawHost(Canvas canvas, View host) {
        int width = host.getWidth();
        int height = host.getHeight();
        // The public View.draw(Canvas) does not apply the scroll offset (the framework adds it in
        // updateDisplayListIfDirty); without it a scrolled source such as a ViewPager is misplaced.
        float dx = -host.getScrollX();
        float dy = -host.getScrollY();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canvas.isHardwareAccelerated()
                || width <= 0 || height <= 0) {
            canvas.translate(dx, dy);
            host.draw(canvas);
            return;
        }
        RenderNode scratch = new RenderNode("LiquidGlassCapture");
        scratch.setPosition(0, 0, width, height);
        // Same reach as drawing straight into the canvas: callers clip where the view would.
        scratch.setClipToBounds(false);
        Canvas recording = scratch.beginRecording(width, height);
        try {
            recording.translate(dx, dy);
            host.draw(recording);
        } finally {
            scratch.endRecording();
        }
        canvas.drawRenderNode(scratch);
    }

    /** Hides the other glass views directly under {@code host}; does not descend into containers. */
    @TargetApi(Build.VERSION_CODES.S)
    private void hideOtherGlass(View host, View except) {
        if (!(host instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) host;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child == except || !(child instanceof LiquidGlassView)) continue;
            if (child.getVisibility() == View.VISIBLE) {
                child.setTransitionVisibility(View.INVISIBLE);
                nestedHidden.add(child);
            }
        }
    }

    /** The direct child of {@code host} on the path to {@code descendant}, or null when host is not an ancestor. */
    private static View childOnPathTo(View host, View descendant) {
        View child = descendant;
        ViewParent parent = descendant.getParent();
        while (parent instanceof View) {
            if (parent == host) return child;
            child = (View) parent;
            parent = parent.getParent();
        }
        return null;
    }
}
