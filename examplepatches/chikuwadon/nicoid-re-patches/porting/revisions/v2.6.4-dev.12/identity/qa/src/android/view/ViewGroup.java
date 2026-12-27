package android.view;
import android.content.Context;
import java.util.ArrayList;
public class ViewGroup extends View {
    public final ArrayList<View> children=new ArrayList<>();
    public boolean failAdd,failRemove;
    public ViewGroup(Context c){super(c);}
    public void addView(View v,int index,LayoutParams p){
        if(failAdd)throw new IllegalStateException("add");
        if (v.parent!=null)throw new IllegalStateException("parent");
        children.add(index,v);v.parent=this;v.lp=p;v.token=token;v.attached=true;
        v.x=x;v.y=y;v.w=p.width;v.h=p.height;
    }
    public void removeView(View v){
        if(failRemove)throw new IllegalStateException("remove");
        if(children.remove(v)){v.parent=null;v.attached=false;}
    }
    public int indexOfChild(View v){return children.indexOf(v);}
    public static class LayoutParams{public int width,height;public LayoutParams(int w,int h){width=w;height=h;}}
    public static class MarginLayoutParams extends LayoutParams{public int leftMargin,topMargin; public MarginLayoutParams(int w,int h){super(w,h);}}
}
