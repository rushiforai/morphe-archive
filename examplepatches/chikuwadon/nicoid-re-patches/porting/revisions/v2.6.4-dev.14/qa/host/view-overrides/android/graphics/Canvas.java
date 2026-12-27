package android.graphics;
public class Canvas{
 public int depth,shapes;public float rotate,radius,left,top,right,bottom;public Paint.Style style;
 public int save(){return ++depth;}
 public void restoreToCount(int saved){depth=saved-1;if(depth<0)throw new AssertionError("restore");}
 public void rotate(float angle,float cx,float cy){rotate=angle;}
 public void drawRoundRect(float l,float t,float r,float b,float x,float y,Paint p){if(!Float.isFinite(l+t+r+b+x+y)||r<l||b<t||x<0||x*2>Math.min(r-l,b-t)+.01)throw new AssertionError("shape bounds");shapes++;radius=x;left=l;top=t;right=r;bottom=b;style=p.style;}
}
