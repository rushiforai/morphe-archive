package android.widget;
import java.util.*;
public class RemoteViews {
 public final Map<String,Object> actions=new LinkedHashMap<>();
 public final List<String> order=new ArrayList<>();
 private void put(int id,String method,Object x){String k=id+":"+method;actions.put(k,x);order.add(k);}
 public Object get(int id,String method){return actions.get(id+":"+method);}
 public void setViewVisibility(int id,int v){put(id,"visibility",v);}
 public void setBoolean(int id,String method,boolean v){put(id,method,v);}
 public void setViewOutlinePreferredRadius(int id,float r,int unit){put(id,"radius",r);put(id,"radiusUnit",unit);}
 public void setInt(int id,String method,int v){put(id,method,v);}
 public void setTextViewText(int id,CharSequence t){put(id,"text",t);}
 public void setTextViewTextSize(int id,int unit,float size){put(id,"size",size);put(id,"sizeUnit",unit);}
 public void setViewLayoutWidth(int id,float width,int unit){put(id,"width",width);put(id,"widthUnit",unit);}
}
