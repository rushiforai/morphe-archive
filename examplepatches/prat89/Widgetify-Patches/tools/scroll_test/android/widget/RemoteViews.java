package android.widget;
import android.content.Intent;
public class RemoteViews {
 public int legacy, direct, view; public Intent intent; public RemoteCollectionItems items; public boolean fail;
 public void setRemoteAdapter(int v, Intent i){legacy++;view=v;intent=i;}
 public void setRemoteAdapter(int v, RemoteCollectionItems i){if(fail)throw new IllegalStateException(); direct++;view=v;items=i;}
 public static class RemoteCollectionItems {
  public RemoteViews row; public long id; public boolean stable; public int types;
  public static class Builder { private final RemoteCollectionItems x=new RemoteCollectionItems();
   public Builder setHasStableIds(boolean b){x.stable=b;return this;}
   public Builder setViewTypeCount(int n){x.types=n;return this;}
   public Builder addItem(long id,RemoteViews r){x.id=id;x.row=r;return this;}
   public RemoteCollectionItems build(){return x;}
  }
 }
}
