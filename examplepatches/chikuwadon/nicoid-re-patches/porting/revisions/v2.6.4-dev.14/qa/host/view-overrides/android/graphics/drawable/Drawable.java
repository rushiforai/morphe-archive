package android.graphics.drawable;import android.graphics.*;
public abstract class Drawable{
 public interface Callback{}
 private Callback callback;private boolean visible=true;public int invalidations;private Rect bounds=new Rect();
 public Callback getCallback(){return callback;}public void setCallback(Callback c){callback=c;}
 public boolean isVisible(){return visible;}public boolean setVisible(boolean v,boolean restart){boolean changed=v!=visible;visible=v;return changed;}
 public Rect getBounds(){return bounds;}public void setBounds(int l,int t,int r,int b){bounds.set(l,t,r,b);}public void invalidateSelf(){invalidations++;}
 public abstract void draw(Canvas c);
 public abstract void setAlpha(int alpha);public abstract void setColorFilter(ColorFilter f);public abstract int getOpacity();
 public int getIntrinsicWidth(){return -1;}public int getIntrinsicHeight(){return -1;}
}
