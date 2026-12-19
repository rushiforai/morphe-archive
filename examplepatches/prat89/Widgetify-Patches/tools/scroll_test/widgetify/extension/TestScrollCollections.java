package widgetify.extension;
import android.appwidget.AppWidgetManager; import android.content.*; import android.os.Build; import android.widget.RemoteViews; import g2.z4;
public class TestScrollCollections {
 static int n; static void check(boolean ok){n++;if(!ok)throw new AssertionError("check "+n);}
 static final int SCROLL=0x7f0a01bb;
 public static void main(String[] args){
  Context c=new Context(); Intent i=new Intent(9946); AppWidgetManager m=new AppWidgetManager();
  for(int sdk:new int[]{23,31,35}){Build.VERSION.SDK_INT=sdk;RemoteViews r=new RemoteViews();ScrollCollections.setAdapter(r,SCROLL,i,c,40);check(r.legacy==1&&r.direct==0&&r.intent==i);int before=m.notices;ScrollCollections.notifyScroll(m,40,SCROLL);check(m.notices==before+1);check(ScrollCollections.collectionOnly(true,true));}
  for(int sdk:new int[]{36,37}){Build.VERSION.SDK_INT=sdk;RemoteViews r=new RemoteViews();ScrollCollections.setAdapter(r,SCROLL,i,c,40);check(r.legacy==0&&r.direct==1);check(r.items.row==z4.row&&r.items.stable&&r.items.types==1&&r.items.id==0);check(z4.source==9946&&!z4.lastFlag);check(!ScrollCollections.collectionOnly(true,true));check(ScrollCollections.collectionOnly(true,false));check(!ScrollCollections.collectionOnly(false,true));int before=m.notices;ScrollCollections.notifyScroll(m,40,SCROLL);check(m.notices==before);ScrollCollections.notifyScroll(m,41,SCROLL);check(m.notices==before+1);}
  RemoteViews r=new RemoteViews();z4.fail=true;ScrollCollections.setAdapter(r,SCROLL,i,c,40);check(r.legacy==1&&r.direct==0);int before=m.notices;ScrollCollections.notifyScroll(m,40,SCROLL);check(m.notices==before+1);z4.fail=false;
  r=new RemoteViews();r.fail=true;ScrollCollections.setAdapter(r,SCROLL,i,c,40);check(r.legacy==1&&r.direct==0);before=m.notices;ScrollCollections.notifyScroll(m,40,SCROLL);check(m.notices==before+1);
  r=new RemoteViews();ScrollCollections.setAdapter(r,SCROLL,new Intent(0),c,40);check(r.legacy==1&&r.direct==0);
  r=new RemoteViews();ScrollCollections.setAdapter(r,123,i,c,40);check(r.legacy==1&&r.direct==0);
  r=new RemoteViews();ScrollCollections.setAdapter(r,SCROLL,i,c,40);before=m.notices;ScrollCollections.notifyScroll(m,41,SCROLL);check(m.notices==before+1);ScrollCollections.notifyScroll(m,40,SCROLL);check(m.notices==before+1);
  System.out.println("PASS "+n+" ScrollCollections checks (JVM API doubles, no Android runtime)");
 }
}
