package dev.instatube.spike.bar;

/**
 * Conta toques seguidos no mesmo botão.
 *
 * Retorna true no toque que completa a sequência (por padrão o 3º),
 * desde que todos caibam na janela de tempo. Não atrasa nada: cada toque
 * continua fazendo a ação normal na hora; só o 3º, além disso, alterna o modo.
 */
public final class TripleTapDetector {

    private final int tapsNeeded;
    private final long windowMs;

    private long firstTapAt;
    private int count;

    public TripleTapDetector(int tapsNeeded, long windowMs) {
        this.tapsNeeded = tapsNeeded;
        this.windowMs = windowMs;
    }

    public TripleTapDetector() {
        this(3, 600);
    }

    /** @param nowMs use SystemClock.uptimeMillis() */
    public boolean onTap(long nowMs) {
        if (count == 0 || nowMs - firstTapAt > windowMs) {
            firstTapAt = nowMs;
            count = 1;
        } else {
            count++;
        }
        if (count >= tapsNeeded) {
            count = 0;
            return true;
        }
        return false;
    }

    public void reset() {
        count = 0;
    }
}
