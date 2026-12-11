/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation.liquidglass;

import android.graphics.Canvas;
import android.graphics.RenderNode;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.ArrayList;
import java.util.List;

/**
 * Iterative, cycle-safe backdrop scene sampler for KazeXor's Zalo Prism Glass compositor.
 *
 * <p>Materializes the explicit view chain from the target glass surface up to the backdrop root
 * into a flat traversal list, then replays each layer iteratively in root-to-leaf order while
 * masking the active branch and peer {@link LiquidGlassView} surfaces during nested captures.
 */
final class PrismBackdropSampler {

    private static int activeCaptureDepth;

    private final int[] screenCoordsA = new int[2];
    private final int[] screenCoordsB = new int[2];
    private final ArrayList<View> ancestorChain = new ArrayList<>(12);
    private final ArrayList<View> maskedPeers = new ArrayList<>(8);

    void captureScene(Canvas targetCanvas, View backdropRoot, View excludedGlass) {
        if (targetCanvas == null || backdropRoot == null || excludedGlass == null) {
            return;
        }
        ancestorChain.clear();
        buildChainFromRootToGlass(backdropRoot, excludedGlass, ancestorChain);

        if (ancestorChain.isEmpty()) {
            paintLayerGuarded(targetCanvas, backdropRoot, excludedGlass);
            return;
        }

        int savedRoot = targetCanvas.save();
        try {
            int lastHostIndex = ancestorChain.size() - 2;
            for (int idx = 0; idx <= lastHostIndex; idx++) {
                View host = ancestorChain.get(idx);
                View maskedChild = ancestorChain.get(idx + 1);
                paintLayerGuarded(targetCanvas, host, maskedChild);

                if (idx == lastHostIndex) {
                    break;
                }
                host.getLocationOnScreen(screenCoordsA);
                maskedChild.getLocationOnScreen(screenCoordsB);
                float deltaX = screenCoordsB[0] - screenCoordsA[0];
                float deltaY = screenCoordsB[1] - screenCoordsA[1];
                boolean clipChildren = !(host instanceof ViewGroup) || ((ViewGroup) host).getClipChildren();
                if (clipChildren) {
                    targetCanvas.clipRect(0f, 0f, host.getWidth(), host.getHeight());
                }
                targetCanvas.translate(deltaX, deltaY);
                if (clipChildren) {
                    targetCanvas.clipRect(0f, 0f, maskedChild.getWidth(), maskedChild.getHeight());
                }
            }
        } finally {
            targetCanvas.restoreToCount(savedRoot);
            ancestorChain.clear();
        }
    }

    static void buildChainFromRootToGlass(View backdropRoot, View excludedGlass, List<View> out) {
        ArrayList<View> reversed = new ArrayList<>(12);
        View cursor = excludedGlass;
        while (cursor != null) {
            reversed.add(cursor);
            if (cursor == backdropRoot) {
                for (int i = reversed.size() - 1; i >= 0; i--) {
                    out.add(reversed.get(i));
                }
                return;
            }
            ViewParent parent = cursor.getParent();
            cursor = parent instanceof View ? (View) parent : null;
        }
    }

    private void paintLayerGuarded(Canvas canvas, View host, View maskedBranch) {
        int saved = canvas.save();
        int priorMaskedCount = maskedPeers.size();
        boolean isNestedPass = activeCaptureDepth > 0;
        maskedBranch.setTransitionVisibility(View.INVISIBLE);
        if (isNestedPass) {
            maskPeerGlassViews(host, maskedBranch);
        }
        activeCaptureDepth++;
        try {
            recordHostLayer(canvas, host);
        } finally {
            activeCaptureDepth--;
            for (int i = maskedPeers.size() - 1; i >= priorMaskedCount; i--) {
                maskedPeers.remove(i).setTransitionVisibility(View.VISIBLE);
            }
            maskedBranch.setTransitionVisibility(View.VISIBLE);
            canvas.restoreToCount(saved);
        }
    }

    private void maskPeerGlassViews(View container, View alreadyMasked) {
        if (!(container instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) container;
        int childCount = group.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = group.getChildAt(i);
            if (child == alreadyMasked || !(child instanceof LiquidGlassView)) {
                continue;
            }
            if (child.getVisibility() == View.VISIBLE) {
                child.setTransitionVisibility(View.INVISIBLE);
                maskedPeers.add(child);
            }
        }
    }

    private static void recordHostLayer(Canvas canvas, View host) {
        int w = host.getWidth();
        int h = host.getHeight();
        float scrollOffsetX = -host.getScrollX();
        float scrollOffsetY = -host.getScrollY();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canvas.isHardwareAccelerated() || w <= 0 || h <= 0) {
            canvas.translate(scrollOffsetX, scrollOffsetY);
            host.draw(canvas);
            return;
        }
        RenderNode isolated = new RenderNode("KazeXorPrismSample");
        isolated.setPosition(0, 0, w, h);
        isolated.setClipToBounds(false);
        Canvas rec = isolated.beginRecording(w, h);
        try {
            rec.translate(scrollOffsetX, scrollOffsetY);
            host.draw(rec);
        } finally {
            isolated.endRecording();
        }
        canvas.drawRenderNode(isolated);
    }
}
