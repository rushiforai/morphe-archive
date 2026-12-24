package android.os;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
/** Host copy of the native Parcel rules the codec depends on: short reads give 0 and don't advance. */
public final class Parcel {
 /** Words before the interface name: 1 up to Android 9, 2 on Android 10, 3 since Android 11. */
 public static int tokenWords=3;
 private byte[] data=new byte[0];private int size,position;
 private Parcel(){}
 public static Parcel obtain(){return new Parcel();}
 public void recycle(){data=new byte[0];size=position=0;}
 public int dataSize(){return size;}
 public int dataPosition(){return position;}
 public void setDataPosition(int p){if(p<0)throw new IllegalArgumentException("negative position");position=p;}
 public byte[] marshall(){return Arrays.copyOf(data,size);}
 public void unmarshall(byte[] b,int offset,int length){data=Arrays.copyOfRange(b,offset,offset+length);size=position=length;}
 private ByteBuffer put(int length){
  int padded=length+3&~3,end=position+padded;
  if(end>data.length)data=Arrays.copyOf(data,Math.max(end,data.length*2));
  ByteBuffer b=ByteBuffer.wrap(data,position,padded).order(ByteOrder.LITTLE_ENDIAN);
  position=end;size=Math.max(size,end);return b;
 }
 private ByteBuffer take(int length){
  int padded=length+3&~3;if(length<0||padded>size-position)return null;
  ByteBuffer b=ByteBuffer.wrap(data,position,length).order(ByteOrder.LITTLE_ENDIAN);position+=padded;return b;
 }
 public void writeInt(int v){put(4).putInt(v);}
 public int readInt(){ByteBuffer b=take(4);return b==null?0:b.getInt();}
 public void writeLong(long v){put(8).putLong(v);}
 public long readLong(){ByteBuffer b=take(8);return b==null?0:b.getLong();}
 public void writeString(String s){
  if(s==null){writeInt(-1);return;}
  writeInt(s.length());put(s.length()*2+2).put(s.getBytes(StandardCharsets.UTF_16LE));
 }
 public String readString(){
  int length=readInt();if(length<0)return null;
  ByteBuffer b=take(length*2+2);if(b==null)return null;
  byte[] chars=new byte[length*2];b.get(chars);return new String(chars,StandardCharsets.UTF_16LE);
 }
 public void writeInterfaceToken(String name){for(int i=0;i<tokenWords;i++)writeInt(0x53595354);writeString(name);}
 public void writeNoException(){writeInt(0);}
 public void readException(){int code=readInt();if(code!=0)throw new SecurityException("remote exception "+code);}
 // Used by Google's own classes in FiltersTest.
 public void writeIntArray(int[] v){writeInt(v==null?-1:v.length);if(v!=null)for(int i:v)writeInt(i);}
 public <T> ArrayList<T> createTypedArrayList(Parcelable.Creator<T> c){
  int count=readInt();if(count<0)return null;
  ArrayList<T> list=new ArrayList<>();for(int i=0;i<count;i++)list.add(readInt()==0?null:c.createFromParcel(this));return list;
 }
 public void writeStrongBinder(IBinder b){writeInt(b==null?0:1);}
 public void writeBundle(Bundle b){writeInt(b==null?-1:0);}
 public Bundle readBundle(){return readInt()<0?null:new Bundle();}
}
