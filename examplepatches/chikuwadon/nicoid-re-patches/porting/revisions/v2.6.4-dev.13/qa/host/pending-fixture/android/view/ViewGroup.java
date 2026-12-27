package android.view;
import android.content.Context; import java.util.*;
public class ViewGroup extends View{
 public ViewGroupOverlay overlay=new ViewGroupOverlay(this);public ViewGroupOverlay getOverlay(){return overlay;}
 public ArrayList<View> children=new ArrayList<>();
 public boolean failAdd,failRemove,addBeforeFailure;
 public ViewGroup(Context c){super(c);}
 public static class LayoutParams{public int width,height; public LayoutParams(int w,int h){width=w;height=h;}}
 public int indexOfChild(View child){return children.indexOf(child);}
 public void addView(View child,LayoutParams p){addView(child,children.size(),p);}
 public void addView(View child,int index,LayoutParams p){if(failAdd&&!addBeforeFailure)throw new IllegalStateException();children.add(index,child);child.parent=this;child.layout=p;child.attached=true;if(failAdd)throw new IllegalStateException();}
 public void removeView(View v){if(failRemove)throw new IllegalStateException();children.remove(v);v.parent=null;v.detach();}
 public View getChildAt(int i){return children.get(i);}public int getChildCount(){return children.size();}
}
