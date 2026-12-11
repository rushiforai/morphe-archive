/** Minimal ABI fixture for a proto-lite repeated field (c = isModifiable). */
public final class aaxu extends java.util.ArrayList<Object> {
    private final boolean modifiable;

    public aaxu(boolean modifiable) {
        this.modifiable = modifiable;
    }

    public boolean c() {
        return modifiable;
    }
}
