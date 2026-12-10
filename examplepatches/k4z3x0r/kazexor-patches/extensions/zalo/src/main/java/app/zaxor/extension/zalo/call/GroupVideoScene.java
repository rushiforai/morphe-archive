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
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;

/**
 * Video picture of a group call recording: what the group call screen shows of the participant tiles.
 *
 * <p>GroupCallActivity lays the participants out as tiles in a RecyclerView ({@code call_RecyclerRenderLayout});
 * each tile holds a TextureViewRenderer ({@code renderer}) and the participant's name ({@code bigName}).
 * The frame clock ({@link CallVideoCapture}, main thread) copies every tile that is on screen at its
 * on-screen place, scaled to fit the encoder canvas: a tile whose renderer got a frame within the last
 * second is drawn as video, any other tile as a dark box with the name. Live TextureViews outside the
 * tile list (a floating self view) are drawn on top at their place.
 *
 * <p>Frame source: the TextureViewRenderer.renderFrame hook ({@link CallVideoCapture#onRender}) calls
 * {@link #onFrame} for every frame while a group call is going on (one synchronized map write).
 */
final class GroupVideoScene implements CallVideoCapture.Scene {
    private static final String TAG = "GroupVideoScene";
    /** A renderer without a new frame for this long shows no video (camera off or tile scrolled away). */
    private static final long STALE_NS = 1_000_000_000L;
    private static final int TILE_COLOR = 0xFF2C2C2E;

    // ---- renderer tracking (render hook threads) ----

    private static final Map<TextureView, Long> LAST_FRAME = new WeakHashMap<>();
    private static volatile boolean listening;
    /** Called (on a render thread) with each frame while listening; set by GroupCallRecorder. */
    private static volatile Runnable frameListener;

    static void setListening(boolean value) {
        listening = value;
        if (!value) {
            synchronized (LAST_FRAME) {
                LAST_FRAME.clear();
            }
        }
    }

    static boolean isListening() {
        return listening;
    }

    static void setFrameListener(Runnable listener) {
        frameListener = listener;
    }

    /** Render hook: {@code view} got a frame (any TextureViewRenderer of the app). */
    static void onFrame(TextureView view) {
        if (!listening || view == null) return;
        synchronized (LAST_FRAME) {
            LAST_FRAME.put(view, System.nanoTime());
        }
        Runnable listener = frameListener;
        if (listener != null) listener.run();
    }

    private static boolean fresh(TextureView view, long now) {
        Long last;
        synchronized (LAST_FRAME) {
            last = LAST_FRAME.get(view);
        }
        return last != null && now - last < STALE_NS;
    }

    /** True when a camera (own or remote) currently shows on the group call screen. Main thread. */
    static boolean anyCameraOn() {
        Activity activity = CallScreen.currentActivity();
        if (!CallScreen.isGroupCallScreen(activity)) return false;
        long now = System.nanoTime();
        ArrayList<TextureView> views;
        synchronized (LAST_FRAME) {
            views = new ArrayList<>(LAST_FRAME.keySet());
        }
        for (TextureView view : views) {
            if (view != null && fresh(view, now) && view.isAttachedToWindow() && view.isShown()
                    && view.getContext() == activity) {
                return true;
            }
        }
        return false;
    }

    // ---- composition ----

    /** One tile of the current frame. Main thread writes it while the render thread is idle. */
    private static final class Tile {
        final RectF rect = new RectF();
        Bitmap bitmap;     // reused per slot; drawn only when video is true
        boolean video;
        String name = "";
    }

    private final ArrayList<Tile> tiles = new ArrayList<>();
    private int count;

    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint namePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final int[] rootLocation = new int[2];
    private final int[] location = new int[2];
    private final Rect area = new Rect();
    private final Rect viewRect = new Rect();
    private final ArrayList<TextureView> drawn = new ArrayList<>();

    GroupVideoScene() {
        tilePaint.setColor(TILE_COLOR);
        namePaint.setColor(Color.WHITE);
        namePaint.setTextAlign(Paint.Align.CENTER);
        namePaint.setFakeBoldText(true);
    }

    @Override
    public boolean grab(int width, int height) {
        count = 0;
        drawn.clear();
        Activity activity = CallScreen.currentActivity();
        if (!CallScreen.isGroupCallScreen(activity)) return true; // black frame
        View root = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (root == null || root.getWidth() <= 0 || root.getHeight() <= 0) return true;
        root.getLocationInWindow(rootLocation);
        View found = byName(activity, "call_RecyclerRenderLayout");
        ViewGroup list = found instanceof ViewGroup ? (ViewGroup) found : null;

        // The part of the screen that is recorded: the tile list, else the whole window.
        if (list != null && list.isShown() && list.getWidth() > 0 && list.getHeight() > 0) {
            windowRect(list, area);
            if (!area.intersect(0, 0, root.getWidth(), root.getHeight())) area.set(0, 0, root.getWidth(), root.getHeight());
        } else {
            area.set(0, 0, root.getWidth(), root.getHeight());
        }
        float scale = Math.min(width / (float) area.width(), height / (float) area.height());
        float offsetX = (width - area.width() * scale) / 2f;
        float offsetY = (height - area.height() * scale) / 2f;
        long now = System.nanoTime();
        String pkg = activity.getPackageName();
        int nameId = activity.getResources().getIdentifier("bigName", "id", pkg);

        if (list != null) {
            for (int index = 0; index < list.getChildCount(); index++) {
                View item = list.getChildAt(index);
                if (item == null || item.getVisibility() != View.VISIBLE || item.getWidth() <= 0) continue;
                windowRect(item, viewRect);
                if (!Rect.intersects(viewRect, area)) continue;
                TextureView renderer = findTexture(item);
                View nameView = nameId == 0 ? null : item.findViewById(nameId);
                String name = nameView instanceof TextView && ((TextView) nameView).getText() != null
                    ? ((TextView) nameView).getText().toString() : "";
                addTile(viewRect, renderer, name, now, scale, offsetX, offsetY);
            }
        }
        // Live videos outside the tile list (a floating self view), on top.
        ArrayList<TextureView> views;
        synchronized (LAST_FRAME) {
            views = new ArrayList<>(LAST_FRAME.keySet());
        }
        for (TextureView view : views) {
            if (view == null || drawn.contains(view) || !view.isAttachedToWindow() || !view.isShown()
                    || view.getContext() != activity || !fresh(view, now) || view.getWidth() <= 0) continue;
            windowRect(view, viewRect);
            if (!Rect.intersects(viewRect, area)) continue;
            addTile(viewRect, view, "", now, scale, offsetX, offsetY);
        }
        return true;
    }

    private void addTile(Rect screen, TextureView renderer, String name, long now, float scale,
            float offsetX, float offsetY) {
        Tile tile;
        if (count < tiles.size()) {
            tile = tiles.get(count);
        } else {
            tile = new Tile();
            tiles.add(tile);
        }
        tile.rect.set(offsetX + (screen.left - area.left) * scale, offsetY + (screen.top - area.top) * scale,
            offsetX + (screen.right - area.left) * scale, offsetY + (screen.bottom - area.top) * scale);
        tile.name = name == null ? "" : name;
        tile.video = false;
        if (renderer != null) {
            drawn.add(renderer);
            if (fresh(renderer, now) && renderer.isAvailable() && renderer.isShown()) {
                tile.video = copy(renderer, tile);
            }
        }
        count++;
    }

    private static boolean copy(TextureView view, Tile tile) {
        int bitmapWidth = Math.max(1, Math.round(tile.rect.width()));
        int bitmapHeight = Math.max(1, Math.round(tile.rect.height()));
        Bitmap bitmap = tile.bitmap;
        if (bitmap == null || bitmap.getWidth() != bitmapWidth || bitmap.getHeight() != bitmapHeight) {
            bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
            tile.bitmap = bitmap;
        }
        try {
            return view.getBitmap(bitmap) != null;
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "tile copy failed", failure);
            return false;
        }
    }

    @Override
    public void draw(Canvas canvas, int width, int height) {
        float gap = Math.max(1f, width / 360f);
        float radius = width * 0.025f;
        namePaint.setTextSize(width * 0.04f);
        for (int index = 0; index < count; index++) {
            Tile tile = tiles.get(index);
            RectF rect = tile.rect;
            if (tile.video && tile.bitmap != null) {
                canvas.drawBitmap(tile.bitmap, null, rect, bitmapPaint);
                continue;
            }
            canvas.drawRoundRect(rect.left + gap, rect.top + gap, rect.right - gap, rect.bottom - gap,
                radius, radius, tilePaint);
            if (!tile.name.isEmpty()) {
                CharSequence text = TextUtils.ellipsize(tile.name, namePaint, rect.width() * 0.85f,
                    TextUtils.TruncateAt.END);
                float baseline = rect.centerY() - (namePaint.descent() + namePaint.ascent()) / 2f;
                canvas.drawText(text, 0, text.length(), rect.centerX(), baseline, namePaint);
            }
        }
    }

    // ---- views ----

    private void windowRect(View view, Rect out) {
        view.getLocationInWindow(location);
        int left = location[0] - rootLocation[0];
        int top = location[1] - rootLocation[1];
        out.set(left, top, left + view.getWidth(), top + view.getHeight());
    }

    private static TextureView findTexture(View view) {
        if (view instanceof TextureView) return (TextureView) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            TextureView found = findTexture(group.getChildAt(index));
            if (found != null) return found;
        }
        return null;
    }

    private static View byName(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id == 0 ? null : activity.findViewById(id);
    }
}
