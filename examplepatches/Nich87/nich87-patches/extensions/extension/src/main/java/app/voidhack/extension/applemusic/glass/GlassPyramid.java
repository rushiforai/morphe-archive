package app.voidhack.extension.applemusic.glass;

import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;

/** A live, cropped RenderNode backdrop with separately rasterized QuartzCore mip levels. */
final class GlassPyramid {
    private static final int MAX_LEVELS = 6;
    static final int BASE_SCALE = 2;
    private static final int ALIGN = BASE_SCALE << (MAX_LEVELS - 1);
    private final RenderNode source;
    private final RenderNode capture = new RenderNode("Glass backdrop capture");
    private final RenderNode[] levels = new RenderNode[MAX_LEVELS - 1];
    private final RuntimeShader[] mipShaders = new RuntimeShader[MAX_LEVELS - 1];
    // Each entry describes the origin and size of one tile in the atlas input of REGULAR.
    private final float[] tiles = new float[MAX_LEVELS * 4];
    private int width;
    private int height;
    private int count;
    private int background;
    private float sourceX;
    private float sourceY;

    GlassPyramid(RenderNode source) {
        this.source = source;
        // Catch backwards-projected ripples (e.g. unbounded Material TabLayout ripples) inside
        // each offscreen backdrop node so HWUI never bubbles scaled copies onto the window.
        capture.setProjectionReceiver(true);
        capture.setRenderEffect(RenderEffect.createRuntimeShaderEffect(
                new RuntimeShader(GlassShaders.DOWNSAMPLE), "scene"));
        for (int i = 0; i < levels.length; i++) {
            levels[i] = new RenderNode("Glass backdrop mip " + i);
            levels[i].setProjectionReceiver(true);
            mipShaders[i] = new RuntimeShader(GlassShaders.MIP);
        }
    }

    boolean record(RenderNode atlas, int captureWidth, int captureHeight, float x, float y, int color,
                   float maxRadius, boolean crossWindow) {
        int alignedWidth = (captureWidth + ALIGN - 1) / ALIGN * ALIGN;
        int alignedHeight = (captureHeight + ALIGN - 1) / ALIGN * ALIGN;
        double lod = Math.log(maxRadius < 2f ? 1f + 0.5f * maxRadius : maxRadius) / Math.log(2);
        int needed = Math.max(2, Math.min(MAX_LEVELS, (int) Math.ceil(lod) + 1));
        boolean resize = width != alignedWidth || height != alignedHeight || count != needed
                || !atlas.hasDisplayList();
        // A different window's renderer can consume source damage before the popup draws.
        // Recording the crop again marks its filtered output dirty even at a fixed position.
        if (!crossWindow && !resize && sourceX == x && sourceY == y && background == color) {
            return false;
        }
        count = needed;
        width = alignedWidth;
        height = alignedHeight;
        sourceX = x;
        sourceY = y;
        background = color;
        capture.setPosition(0, 0, width, height);
        RecordingCanvas canvas = capture.beginRecording();
        canvas.drawColor(color);
        canvas.translate(x, y);
        canvas.drawRenderNode(source);
        capture.endRecording();
        if (resize) recordLevels(atlas);
        return resize;
    }

    private void recordLevels(RenderNode atlas) {
        // Pack levels 0..5 across the top half of atlas: w/2 + w/4 + ... + w/64 = 63/64 * width.
        RenderNode previous = capture;
        int w = width / BASE_SCALE;
        int h = height / BASE_SCALE;
        int tileX = 0;
        int tileY = 0;
        atlas.setPosition(0, 0, width, height);
        RecordingCanvas atlasCanvas = atlas.beginRecording();
        for (int i = 0; i < count; i++) {
            float scale = i == 0 ? 1f / BASE_SCALE : 0.5f;
            int save = atlasCanvas.save();
            atlasCanvas.translate(tileX, tileY);
            atlasCanvas.clipRect(0, 0, w, h);
            atlasCanvas.scale(scale, scale);
            atlasCanvas.drawRenderNode(previous);
            atlasCanvas.restoreToCount(save);
            int tile = i * 4;
            tiles[tile] = tileX;
            tiles[tile + 1] = tileY;
            tiles[tile + 2] = w;
            tiles[tile + 3] = h;
            tileX += w;
            if (i + 1 < count) {
                RenderNode mip = levels[i];
                RuntimeShader mipShader = mipShaders[i];
                mipShader.setFloatUniform("inputSize", (float) w, (float) h);
                mip.setRenderEffect(RenderEffect.createRuntimeShaderEffect(mipShader, "scene"));
                mip.setPosition(0, 0, w, h);
                RecordingCanvas mipCanvas = mip.beginRecording();
                mipCanvas.scale(scale, scale);
                mipCanvas.drawRenderNode(previous);
                mip.endRecording();
                previous = mip;
                w = Math.max(1, w / 2);
                h = Math.max(1, h / 2);
            }
        }
        atlas.endRecording();
    }

    void setUniforms(RuntimeShader shader) {
        shader.setFloatUniform("levels", tiles);
        shader.setFloatUniform("lastLevel", (float) (count - 1));
        shader.setFloatUniform("captureSize", (float) width, (float) height);
    }

    void release() {
        capture.discardDisplayList();
        for (RenderNode level : levels) level.discardDisplayList();
    }
}
