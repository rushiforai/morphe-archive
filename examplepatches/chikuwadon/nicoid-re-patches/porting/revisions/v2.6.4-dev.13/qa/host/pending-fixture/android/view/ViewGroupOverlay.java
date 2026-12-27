package android.view;
import java.util.*; public class ViewGroupOverlay {
 public final ViewGroup owner; public final List<View> items=new ArrayList<>(); public boolean rejectAdd,rejectRemove,partialAdd;
 public ViewGroupOverlay(ViewGroup o){owner=o;}
 public void add(View v){if(rejectAdd&&!partialAdd)throw new IllegalStateException("overlay add");if(v.getParent() instanceof ViewGroup)((ViewGroup)v.getParent()).removeView(v);items.add(v);v.parent=null;v.attached=owner.attached;if(rejectAdd)throw new IllegalStateException("partial overlay add");}
 public void remove(View v){if(rejectRemove)throw new IllegalStateException("overlay remove");items.remove(v);v.parent=null;v.detach();}
 public void clear(){for(View v:List.copyOf(items))remove(v);}
}
