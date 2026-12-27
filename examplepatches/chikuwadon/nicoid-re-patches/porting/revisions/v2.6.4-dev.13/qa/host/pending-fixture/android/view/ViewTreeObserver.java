package android.view;import java.util.*;
public class ViewTreeObserver {
 public List<OnPreDrawListener> listeners=new ArrayList<>();public boolean alive=true;
 public interface OnPreDrawListener{boolean onPreDraw();}
 public boolean isAlive(){return alive;}
 public void addOnPreDrawListener(OnPreDrawListener l){listeners.add(l);}
 public void removeOnPreDrawListener(OnPreDrawListener l){listeners.remove(l);}
 public boolean fire(){boolean ok=true;for(var o:List.copyOf(listeners))ok &= o.onPreDraw();return ok;}
}
