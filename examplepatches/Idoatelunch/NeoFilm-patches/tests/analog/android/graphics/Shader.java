package android.graphics;
public class Shader {
    public enum TileMode { CLAMP }
    java.awt.Paint paint;
    static java.awt.Color[] colors(int[] argb) {
        return java.util.Arrays.stream(argb).mapToObj(c -> new java.awt.Color(c, true)).toArray(java.awt.Color[]::new);
    }
}
