/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.Locale;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * In-call record button and "REC mm:ss" label, added next to the minimise button at the top of
 * ZmInCallActivity (1-1) or GroupCallActivity (group). Rebuilt every time the activity rebuilds that
 * button, then driven by {@link CallRecorder}'s (1-1) or {@link GroupCallRecorder}'s (group) state so
 * it always reflects reality.
 */
public final class CallRecordingUi {
    private CallRecordingUi() { }

    private static final String TAG_BUTTON = "zaxor-rec-button";
    private static final String TAG_LABEL = "zaxor-rec-label";

    /**
     * Called with the freshly added minimise button: at the end of ZmInCallActivity.j0(), and in
     * GroupCallActivity.onCreate right after the chevron (R1) is added to the root.
     */
    public static void attach(View minimize) {
        try {
            Activity activity = minimize == null ? null : ZaloEnv.activityOf(minimize.getContext());
            if (activity == null || minimize == null || !(minimize.getParent() instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) minimize.getParent();
            CallScreen.onAttach(activity);
            purge(activity, root);
            View existingCluster = cluster(activity, root);
            if (existingCluster instanceof ViewGroup) purge(activity, (ViewGroup) existingCluster);
            final int generation = ++installGeneration;
            if (!ZaxorPrefs.bool(activity, ZaxorPrefs.CALL_RECORDING, true)) return;
            // GroupCallActivity only exists during group calls; its button drives the group recorder.
            final boolean group = CallScreen.isGroupCallScreen(activity);

            FrameLayout.LayoutParams reference = (FrameLayout.LayoutParams) minimize.getLayoutParams();
            int size = reference.width > 0 ? reference.width : dp(activity, 36);
            int edge = Math.max(reference.leftMargin, dp(activity, 8));

            RecordIconDrawable icon = new RecordIconDrawable();
            ImageView button = new ImageView(activity);
            button.setTag(TAG_BUTTON);
            button.setImageDrawable(icon);
            int pad = dp(activity, 7);
            button.setPadding(pad, pad, pad, pad);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(0x33000000);
            button.setBackground(circle);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, activity);
            button.setContentDescription(vietnamese ? "Ghi âm cuộc gọi" : "Record call");
            FrameLayout.LayoutParams fallbackButton = new FrameLayout.LayoutParams(size, size,
                Gravity.TOP | Gravity.END);
            fallbackButton.topMargin = reference.topMargin;
            fallbackButton.rightMargin = edge;
            fallbackButton.setMarginEnd(edge);

            TextView label = new TextView(activity);
            label.setTag(TAG_LABEL);
            label.setTextColor(0xFFFF3B30);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            label.setTypeface(label.getTypeface(), android.graphics.Typeface.BOLD);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            label.setId(View.generateViewId());
            label.setVisibility(View.GONE);
            FrameLayout.LayoutParams fallbackLabel = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, size, Gravity.TOP | Gravity.END);
            fallbackLabel.topMargin = reference.topMargin;
            fallbackLabel.setMarginEnd(edge + size + dp(activity, 8));
            fallbackLabel.rightMargin = fallbackLabel.getMarginEnd();
            if (group) {
                installGroup(activity, root, minimize, button, label, reference, size);
            } else {
                install(activity, root, button, label, fallbackButton, fallbackLabel, size, generation, 0);
            }

            Runnable[] tick = new Runnable[1];
            tick[0] = () -> {
                try {
                    boolean recording = group ? GroupCallRecorder.isRecording() : CallRecorder.isRecording();
                    boolean paused = recording && (group ? GroupCallRecorder.isPaused() : CallRecorder.isPaused());
                    icon.setState(recording, paused);
                    int visibility = minimize.getVisibility() == View.VISIBLE ? View.VISIBLE : View.INVISIBLE;
                    button.setVisibility(visibility);
                    button.setEnabled(visibility == View.VISIBLE);
                    label.setVisibility(recording ? View.VISIBLE : View.GONE);
                    if (!group) placeLabel(activity, label);   // group: synced by installGroup
                    if (recording) {
                        long seconds = (group ? GroupCallRecorder.elapsedMs() : CallRecorder.elapsedMs()) / 1000;
                        label.setTextColor(paused ? RecordIconDrawable.PAUSED_COLOR : 0xFFFF3B30);
                        label.setText(String.format(Locale.US,
                            paused ? (vietnamese ? "❚❚ TẠM DỪNG %02d:%02d" : "❚❚ PAUSED %02d:%02d")
                                : (vietnamese ? "● GHI %02d:%02d" : "● REC %02d:%02d"),
                            seconds / 60, seconds % 60));
                    }
                } catch (RuntimeException failure) {
                    ZaxorLog.w(Patch.CALL_RECORDING, "CallRecordingUi", "ui tick failed", failure);
                }
                if (button.isAttachedToWindow()) button.postDelayed(tick[0], 500);
            };
            button.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) {
                    view.removeCallbacks(tick[0]);
                    view.post(tick[0]);
                }

                @Override public void onViewDetachedFromWindow(View view) {
                    view.removeCallbacks(tick[0]);
                }
            });
            button.setOnClickListener(view -> {
                if (group) GroupCallRecorder.toggle(activity);
                else CallRecorder.toggle(activity);
                button.removeCallbacks(tick[0]);
                tick[0].run();
            });
            tick[0].run();
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, "CallRecordingUi", "attach failed", failure);
        }
    }

    private static int installGeneration;

    private static View cluster(Activity activity, FrameLayout root) {
        int id = activity.getResources().getIdentifier("call_groupMiniButton", "id", activity.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    /** Put the views into Zalo's top-right button cluster (retrying while it is built); else float them. */
    private static void install(Activity activity, FrameLayout root, View button, View label,
            FrameLayout.LayoutParams fallbackButton, FrameLayout.LayoutParams fallbackLabel,
            int size, int generation, int attempt) {
        root.post(() -> {
            try {
                if (generation != installGeneration) return;
                View found = cluster(activity, root);
                if (found instanceof android.widget.LinearLayout) {
                    android.widget.LinearLayout group = (android.widget.LinearLayout) found;
                    android.widget.LinearLayout.LayoutParams labelParams = new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, size);
                    labelParams.gravity = Gravity.CENTER_VERTICAL;
                    labelParams.rightMargin = dp(activity, 5);
                    android.widget.LinearLayout.LayoutParams buttonParams = new android.widget.LinearLayout.LayoutParams(size, size);
                    buttonParams.gravity = Gravity.CENTER_VERTICAL;
                    buttonParams.rightMargin = dp(activity, 5);
                    group.addView(button, 0, buttonParams);
                    // Fallback home until placeLabel finds a call timer to sit under.
                    if (label.getParent() == null) group.addView(label, 0, labelParams);
                } else if (attempt < 10) {
                    root.postDelayed(() -> install(activity, root, button, label, fallbackButton,
                        fallbackLabel, size, generation, attempt + 1), 100);
                } else {
                    ZaxorLog.w(Patch.CALL_RECORDING, "CallRecordingUi", "cluster not found, using floating placement");
                    root.addView(button, fallbackButton);
                    if (label.getParent() == null) root.addView(label, fallbackLabel);
                }
            } catch (RuntimeException failure) {
                ZaxorLog.e(Patch.CALL_RECORDING, "CallRecordingUi", "install failed", failure);
            }
        });
    }

    /**
     * Group call screen: there is no button cluster as on the 1-1 screen, only the flip-camera button
     * in the top-right corner. To match the 1-1 layout the record button sits right before it, on the
     * same row, and the REC label sits centred under the "Zalo" watermark + call timer block.
     *
     * <p>Zalo moves its top controls after onCreate (insets) and shows/hides them with a slide + fade,
     * so on every frame the views copy the anchor's layout position (without translation), and the
     * translation and alpha accumulated from the anchor up to the root. The label is never put inside
     * Zalo's timer block: a wider child there would push the watermark and timer off centre.
     */
    private static void installGroup(Activity activity, FrameLayout root, View minimize, View button, View label,
            FrameLayout.LayoutParams reference, int size) {
        FrameLayout.LayoutParams buttonParams = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.START);
        buttonParams.topMargin = reference.topMargin;
        FrameLayout.LayoutParams labelParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        labelParams.topMargin = reference.topMargin + size + dp(activity, 4);
        // Right above the chevron, so later full-screen layers of the call screen stay on top as they do for it.
        int index = root.indexOfChild(minimize);
        root.addView(button, index < 0 ? -1 : index + 1, buttonParams);
        root.addView(label, index < 0 ? -1 : index + 2, labelParams);

        int gap = dp(activity, 5);   // same spacing as the 1-1 cluster
        int labelGap = dp(activity, 2);
        android.graphics.Rect rect = new android.graphics.Rect();
        ViewTreeObserver.OnPreDrawListener sync = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                try {
                    if (button.getParent() != root) {
                        root.getViewTreeObserver().removeOnPreDrawListener(this);
                        return true;
                    }
                    boolean moved = false;
                    View flip = byName(activity, "call_miniFlipCamBtn");
                    boolean useFlip = flip != null && flip.getVisibility() == View.VISIBLE && flip.getWidth() > 0
                        && isUnder(flip, root);
                    View anchor = useFlip ? flip : minimize;
                    if (anchor.getWidth() > 0 && layoutRect(root, anchor, rect)) {
                        int top = rect.top + (anchor.getHeight() - size) / 2;
                        int left = useFlip ? rect.left - gap - size : rect.right + gap;
                        moved = move(button, top, left);
                        mirror(button, anchor, root);
                    }
                    if (label.getParent() == root) {
                        View info = byName(activity, "call_vidInfoLayout");
                        if (info != null && info.isShown() && info.getWidth() > 0 && layoutRect(root, info, rect)) {
                            int left = rect.centerX() - label.getWidth() / 2;
                            moved |= move(label, rect.bottom + labelGap, left);
                            mirror(label, info, root);
                        } else {
                            ViewGroup.LayoutParams bp = button.getLayoutParams();
                            if (bp instanceof FrameLayout.LayoutParams) {
                                FrameLayout.LayoutParams b = (FrameLayout.LayoutParams) bp;
                                moved |= move(label, b.topMargin + size + dp(activity, 4), b.leftMargin);
                            }
                            label.setTranslationX(button.getTranslationX());
                            label.setTranslationY(button.getTranslationY());
                            label.setAlpha(button.getAlpha());
                        }
                    }
                    return !moved;   // a moved view re-lays out; skip this one stale frame
                } catch (RuntimeException failure) {
                    ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, "CallRecordingUi", "group button sync failed", failure);
                    return true;
                }
            }
        };
        root.getViewTreeObserver().addOnPreDrawListener(sync);
    }

    private static boolean isUnder(View view, View root) {
        for (android.view.ViewParent p = view.getParent(); p instanceof View; p = p.getParent()) {
            if (p == root) return true;
        }
        return false;
    }

    /** The view's laid-out bounds in root coordinates, ignoring running translations. */
    private static boolean layoutRect(ViewGroup root, View view, android.graphics.Rect out) {
        if (!isUnder(view, root)) return false;
        out.set(0, 0, view.getWidth(), view.getHeight());
        root.offsetDescendantRectToMyCoords(view, out);
        return true;
    }

    /** Copies the translation and alpha that the anchor and its parents (below root) currently have. */
    private static void mirror(View target, View anchor, View root) {
        float tx = 0, ty = 0, alpha = 1f;
        for (View v = anchor; v != null && v != root; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            tx += v.getTranslationX();
            ty += v.getTranslationY();
            alpha *= v.getAlpha();
        }
        if (target.getTranslationX() != tx) target.setTranslationX(tx);
        if (target.getTranslationY() != ty) target.setTranslationY(ty);
        if (target.getAlpha() != alpha) target.setAlpha(alpha);
    }

    /** Sets top/left margins of a TOP|START child, only when they changed (avoids a layout loop). */
    private static boolean move(View view, int top, int left) {
        if (!(view.getLayoutParams() instanceof FrameLayout.LayoutParams)) return false;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
        if (params.topMargin == top && params.leftMargin == left) return false;
        params.gravity = Gravity.TOP | Gravity.START;
        params.topMargin = top;
        params.leftMargin = left;
        params.setMarginStart(left);
        view.setLayoutParams(params);
        return true;
    }

    private static View byName(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id == 0 ? null : activity.findViewById(id);
    }

    /** Remove any tagged views below group, undoing the RelativeLayout re-pointing for labels. */
    private static void purge(Activity activity, ViewGroup group) {
        for (int index = group.getChildCount() - 1; index >= 0; index--) {
            View child = group.getChildAt(index);
            Object tag = child.getTag();
            if (TAG_BUTTON.equals(tag)) {
                group.removeViewAt(index);
            } else if (TAG_LABEL.equals(tag)) {
                release(activity, child);
            } else if (child instanceof ViewGroup) {
                purge(activity, (ViewGroup) child);
            }
        }
    }

    /** Detach the label from its parent; siblings that were anchored below it go back to the timer. */
    private static void release(Activity activity, View label) {
        ViewGroup parent = label.getParent() instanceof ViewGroup ? (ViewGroup) label.getParent() : null;
        if (parent == null) return;
        if (parent instanceof RelativeLayout) {
            View switcher = byName(activity, "call_switcherInCallStatus");
            if (switcher != null) repoint((RelativeLayout) parent, label.getId(), switcher.getId(), label);
        }
        parent.removeView(label);
    }

    private static void repoint(RelativeLayout parent, int from, int to, View except) {
        for (int index = 0; index < parent.getChildCount(); index++) {
            View child = parent.getChildAt(index);
            if (child == except || !(child.getLayoutParams() instanceof RelativeLayout.LayoutParams)) continue;
            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) child.getLayoutParams();
            if (params.getRule(RelativeLayout.BELOW) == from) {
                params.addRule(RelativeLayout.BELOW, to);
                child.setLayoutParams(params);
            }
        }
    }

    /** Keep the REC label directly under whichever call timer (video or audio) is currently shown. */
    private static void placeLabel(Activity activity, TextView label) {
        View video = byName(activity, "call_vidElapsedTime");
        View audio = byName(activity, "call_audio_elapsed_time");
        View timer = video != null && video.isShown() ? video : audio != null && audio.isShown() ? audio : null;
        if (timer == null) return; // keep current (fallback) placement
        int gap = dp(activity, 2);
        if (timer == video && video.getParent() instanceof LinearLayout) {
            LinearLayout parent = (LinearLayout) video.getParent();
            int wanted = parent.indexOfChild(video) + 1;
            if (label.getParent() == parent && parent.indexOfChild(label) == wanted) return;
            release(activity, label);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.gravity = Gravity.CENTER_HORIZONTAL;
            params.topMargin = gap;
            parent.addView(label, Math.min(wanted, parent.getChildCount()), params);
            return;
        }
        View switcher = byName(activity, "call_switcherInCallStatus");
        if (timer == audio && switcher != null && switcher.getParent() instanceof RelativeLayout) {
            RelativeLayout parent = (RelativeLayout) switcher.getParent();
            if (label.getParent() != parent) {
                release(activity, label);
                RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                params.addRule(RelativeLayout.CENTER_HORIZONTAL);
                params.addRule(RelativeLayout.BELOW, switcher.getId());
                params.topMargin = gap;
                parent.addView(label, params);
            }
            // Idempotent; also catches siblings Zalo rebuilt with a BELOW(switcher) rule.
            repoint(parent, switcher.getId(), label.getId(), label);
        }
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
