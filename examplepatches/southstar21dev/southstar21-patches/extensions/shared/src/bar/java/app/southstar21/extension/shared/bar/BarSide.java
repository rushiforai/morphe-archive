package app.southstar21.extension.shared.bar;

/**
 * What the round button beside the bar shows ({@link FloatingBar#setSide}). Its colors are the bar's, whatever
 * style that has. Doesn't change: hand over a new one.
 */
public final class BarSide {
    final BarIcon icon;

    public BarSide(BarIcon icon) {
        this.icon = icon;
    }
}
