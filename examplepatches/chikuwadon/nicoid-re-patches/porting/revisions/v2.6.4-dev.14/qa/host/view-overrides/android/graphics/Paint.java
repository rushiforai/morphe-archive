package android.graphics;public class Paint {
 public static final int ANTI_ALIAS_FLAG=1;public enum Style{FILL,STROKE}public Style style;
 public int alpha=255,color;public Paint(int f){}
 public void setStyle(Style x){style=x;}public void setColor(int c){color=c;alpha=c>>>24;}
 public void setAlpha(int a){alpha=a;}public ColorFilter setColorFilter(ColorFilter f){return f;}
}
