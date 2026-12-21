package android.graphics;
public class RadialGradient extends Shader {
    public RadialGradient(float x,float y,float radius,int[] colors,float[] stops,TileMode mode) {
        paint = new java.awt.RadialGradientPaint(x,y,radius,stops,colors(colors));
    }
}
