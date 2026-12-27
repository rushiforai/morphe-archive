package android.widget;
import android.content.Context;import android.view.*;
public class FrameLayout extends ViewGroup {
 public FrameLayout(Context c){super(c);}
 public static class LayoutParams extends ViewGroup.LayoutParams{
  public int gravity,leftMargin,topMargin;
  public LayoutParams(int w,int h,int g){super(w,h);gravity=g;}
 }
}
