package android.graphics;
public class LinearGradient extends Shader {
    public LinearGradient(float x,float y,float endX,float endY,int[] colors,float[] stops,TileMode mode) {
        paint = new java.awt.LinearGradientPaint(x,y,endX,endY,stops,colors(colors));
    }
}
