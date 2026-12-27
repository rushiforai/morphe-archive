package android.widget;import android.view.ViewGroup;import android.content.Context;
public class RelativeLayout extends ViewGroup{
 public RelativeLayout(Context c){super(c);}
 public static class LayoutParams extends ViewGroup.LayoutParams {public LayoutParams(int w,int h){super(w,h);}}
}
