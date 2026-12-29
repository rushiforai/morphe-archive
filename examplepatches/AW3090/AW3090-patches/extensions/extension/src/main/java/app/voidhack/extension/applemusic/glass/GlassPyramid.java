package app.voidhack.extension.applemusic.glass;

import android.graphics.Paint;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;

/** A live, cropped RenderNode backdrop with separately rasterized QuartzCore mip levels. */
final class GlassPyramid {
    private final GlassPyramidLayout layout = new GlassPyramidLayout();
    private final RenderNode source;
    private final RenderNode capture = new RenderNode("Glass backdrop capture");
    private final RuntimeShader downsample = new RuntimeShader(GlassShaders.DOWNSAMPLE);
    private final RenderNode levels = new RenderNode("Glass backdrop mip atlas");
    private final RuntimeShader[] mipShaders = new RuntimeShader[GlassPyramidLayout.LEVELS - 1];
    private RenderNode rowData;
    private Paint dataPaint;
    private long lastGeometry;
    private int background;
    private float sourceX;
    private float sourceY;
    private float sourceScale;

    GlassPyramid(RenderNode source) {
        this.source = source;
        // Catch backwards-projected ripples (e.g. unbounded Material TabLayout ripples) inside
        // each offscreen backdrop node so HWUI never bubbles scaled copies onto the window.
        capture.setProjectionReceiver(true);
        levels.setProjectionReceiver(true);
        for (int level = 0; level < mipShaders.length; level++) {
            mipShaders[level] = new RuntimeShader(GlassShaders.MIP);
        }
    }

    boolean record(RenderNode atlas, int captureWidth, int captureHeight, float x, float y, float scale, int color,
                   float maxRadius, boolean crossWindow, CompactBarLayout row) {
        boolean resize = layout.update(captureWidth, captureHeight, maxRadius) || !atlas.hasDisplayList();
        float targetBottom = row != null && !row.animating() ? y + source.getHeight() : layout.height;
        boolean recrop = layout.crop(x, y, row == null ? 0 : source.getWidth(), targetBottom);
        if (row != null && row.animating()) {
            if (rowData == null) {
                rowData = new RenderNode("Glass row geometry");
                dataPaint = new Paint();
                resize = true;
            }
            recordGeometry(row.geometry());
        }
        // A different window's renderer can consume source damage before the popup draws.
        // Recording the crop again marks its filtered output dirty even at a fixed position.
        if (!crossWindow && !resize && !recrop && sourceX == x && sourceY == y && sourceScale == scale && background == color) {
            return false;
        }
        sourceX = x;
        sourceY = y;
        sourceScale = scale;
        background = color;
        capture.setPosition(-layout.tileLeft, -layout.tileTop,
                layout.inputWidth() - layout.tileLeft, layout.inputHeight - layout.tileTop);
        if (resize || recrop) {
            downsample.setFloatUniform("tile", layout.tileLeft, layout.tileTop, layout.tiles[2], layout.tiles[3]);
            downsample.setFloatUniform("crop", (float) layout.trim, (float) layout.inputHeight);
            capture.setRenderEffect(RenderEffect.createRuntimeShaderEffect(downsample, "scene"));
        }
        recordCapture();
        if (resize) recordLevels(atlas);
        return resize;
    }

    void refreshCapture() {
        // A child's dirty rectangle cannot describe all the atlas tiles sampled by the glass.
        if (capture.hasDisplayList()) recordCapture();
    }

    private void recordCapture() {
        RecordingCanvas canvas = capture.beginRecording();
        canvas.drawColor(background);
        canvas.translate(sourceX - layout.trim, sourceY);
        canvas.scale(sourceScale, sourceScale);
        canvas.drawRenderNode(source);
        capture.endRecording();
    }

    private void recordGeometry(long geometry) {
        if (geometry == lastGeometry && rowData.hasDisplayList()) return;
        lastGeometry = geometry;
        RecordingCanvas data = rowData.beginRecording(8, 1);
        for (int index = 0; index < 8; index++) {
            dataPaint.setAlpha((int) (geometry >>> (index * 8)) & 255);
            data.drawRect(index, 0, index + 1, 1, dataPaint);
        }
        rowData.endRecording();
    }

    private void recordLevels(RenderNode atlas) {
        float[] tiles = layout.tiles;
        RenderEffect chain = null;
        for (int level = 0; level < layout.count - 1; level++) {
            int tile = level * 4;
            RuntimeShader mipShader = mipShaders[level];
            mipShader.setFloatUniform("inputTile", tiles[tile], tiles[tile + 1], tiles[tile + 2], tiles[tile + 3]);
            mipShader.setFloatUniform("outputOrigin", tiles[tile + 4], tiles[tile + 5]);
            RenderEffect pass = RenderEffect.createRuntimeShaderEffect(mipShader, "scene");
            chain = chain == null ? pass : RenderEffect.createChainEffect(pass, chain);
        }
        levels.setRenderEffect(chain);
        levels.setPosition(0, 0, layout.atlasWidth(), layout.atlasHeight());
        RecordingCanvas mipCanvas = levels.beginRecording();
        mipCanvas.drawRenderNode(capture);
        levels.endRecording();
        atlas.setPosition(0, 0, layout.width, layout.height);
        RecordingCanvas atlasCanvas = atlas.beginRecording();
        atlasCanvas.drawRenderNode(levels);
        if (rowData != null) {
            rowData.setPosition(0, layout.atlasHeight(), 8, layout.atlasHeight() + 1);
            atlasCanvas.drawRenderNode(rowData);
        }
        atlas.endRecording();
    }

    void setUniforms(RuntimeShader shader) {
        shader.setFloatUniform("levels", layout.tiles);
        shader.setFloatUniform("lastLevel", (float) (layout.count - 1));
        shader.setFloatUniform("captureSize", (float) layout.width, (float) layout.height);
    }

    void release() {
        capture.discardDisplayList();
        if (rowData != null) rowData.discardDisplayList();
        levels.discardDisplayList();
    }
}
