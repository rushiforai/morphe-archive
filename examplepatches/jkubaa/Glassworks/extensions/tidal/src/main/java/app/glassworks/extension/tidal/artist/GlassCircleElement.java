package app.glassworks.extension.tidal.artist;

import androidx.compose.ui.node.ModifierNodeElement;

/** Stateless element for {@link GlassCircleNode}; all instances are equal, so Compose reuses the node. */
final class GlassCircleElement extends ModifierNodeElement<GlassCircleNode> {

    static final GlassCircleElement INSTANCE = new GlassCircleElement();

    private GlassCircleElement() {
    }

    @Override
    public GlassCircleNode create() {
        return new GlassCircleNode();
    }

    @Override
    public void update(GlassCircleNode node) {
        // Nothing to update.
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof GlassCircleElement;
    }

    @Override
    public int hashCode() {
        return 0x6C_A55;
    }
}
