package app.glassworks.extension.tidal.artist;

import android.graphics.Canvas;

import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.AndroidCanvas_androidKt;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.node.DelegatableNodeKt;
import androidx.compose.ui.node.DelegatableNode_androidKt;
import androidx.compose.ui.node.DrawModifierNode;

import app.glassworks.extension.tidal.pill.GlassPainter;

/**
 * Draws a glass capsule (a circle when square) behind the content it modifies, with the same painter and settings as the
 * navigation bar's pills (glass style, tint color and strength, edge), so the artist page's
 * buttons match the bar, but tinted with the page's color (see {@link #tintRgb}). The buttons sit on the artist photo inside the page being drawn, so there
 * is no blurred backdrop: the glass is drawn over the photo (see {@link GlassPainter#drawOverlay}).
 */
final class GlassCircleNode extends Modifier.Node implements DrawModifierNode {

    private final GlassPainter.Shape[] shapes = {new GlassPainter.Shape()};
    private GlassPainter painter;

    @Override
    public void onAttach() {
        float density = DelegatableNode_androidKt.requireView(this).getResources().getDisplayMetrics().density;
        painter = new GlassPainter(density);
    }

    /** How much of the page color the glass keeps: a little darker than the page, in its hue. */
    private static final float PAGE_TINT_SHADE = 0.8f;

    /**
     * The glass tint: the artist page's background color, slightly darker, so the glass takes the
     * color behind it instead of the bar's tint (graphite by default) turning it grey. Pages
     * without a color of their own or from the photo use the bar's tint.
     */
    private static int tintRgb() {
        Integer page = ArtistColors.pageBackground();
        if (page == null) {
            return GlassPainter.currentTintRgb();
        }
        int r = Math.round(((page >> 16) & 0xFF) * PAGE_TINT_SHADE);
        int g = Math.round(((page >> 8) & 0xFF) * PAGE_TINT_SHADE);
        int b = Math.round((page & 0xFF) * PAGE_TINT_SHADE);
        return (r << 16) | (g << 8) | b;
    }

    @Override
    public void draw(ContentDrawScope scope) {
        LayoutCoordinates coordinates = DelegatableNodeKt.requireLayoutCoordinates(this);
        Rect bounds = coordinates.localBoundingBoxOf(coordinates, false);
        float width = bounds.getWidth();
        float height = bounds.getHeight();
        if (painter != null && width > 0f && height > 0f) {
            Canvas canvas = AndroidCanvas_androidKt.getNativeCanvas(scope.getDrawContext().getCanvas());
            // A capsule over the whole bounds: a circle for the round buttons, a pill for the tabs.
            shapes[0].set(0f, 0f, width, height, Math.min(width, height) / 2f);
            painter.drawOverlay(canvas, shapes, 1, tintRgb());
        }
        scope.drawContent();
    }
}
