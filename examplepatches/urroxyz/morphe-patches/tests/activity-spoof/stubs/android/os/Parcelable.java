package android.os;
public interface Parcelable {
 int describeContents();
 void writeToParcel(Parcel p,int flags);
 interface Creator<T>{T createFromParcel(Parcel p);T[] newArray(int size);}
}
