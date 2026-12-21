package android.graphics;
public class Paint {
    public static final int ANTI_ALIAS_FLAG = 1;
    public enum Style { FILL, STROKE }
    public enum Cap { ROUND }
    java.awt.Paint color;
    PorterDuff.Mode blend;
    Style style = Style.FILL;
    float width = 1;
    public Paint(int flags) {}
    public void setColor(int argb) { color = new java.awt.Color(argb,true); }
    public void setShader(Shader shader) { color = shader.paint; }
    public void setStyle(Style style) { this.style = style; }
    public void setStrokeWidth(float width) { this.width = width; }
    public void setStrokeCap(Cap cap) {}
    public void setXfermode(PorterDuffXfermode mode) { blend = mode.mode; }
}
