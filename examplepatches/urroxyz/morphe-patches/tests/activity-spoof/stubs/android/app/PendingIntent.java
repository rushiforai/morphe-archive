package android.app;
import android.os.*;
public final class PendingIntent implements Parcelable {
 public final int id;public PendingIntent(int id){this.id=id;}
 public int describeContents(){return 0;}
 public void writeToParcel(Parcel p,int flags){p.writeInt(id);}
 /** Android returns null when the parcel holds no binder. */
 public static final Creator<PendingIntent> CREATOR=new Creator<PendingIntent>(){
  public PendingIntent createFromParcel(Parcel p){int id=p.readInt();return id==0?null:new PendingIntent(id);}
  public PendingIntent[] newArray(int size){return new PendingIntent[size];}
 };
}
