package android.content;
import java.io.*;import android.net.Uri;import java.util.*;
public class ContentResolver{
 public String condition="ok";public final List<String> modes=new ArrayList<>();public byte[] bytes=new byte[0];public int readCalls,deletes;public boolean closed;
 public OutputStream openOutputStream(Uri u,String mode)throws FileNotFoundException{
  modes.add(mode);
  if(mode.equals("wt")&&condition.equals("modeFile"))throw new FileNotFoundException("SYNTH_PRIVATE_URI");
  if(mode.equals("wt")&&condition.equals("modeArg"))throw new IllegalArgumentException("SYNTH_PRIVATE_URI");
  if(mode.equals("wt")&&condition.equals("modeNull"))return null;
  if(condition.equals("permission"))throw new SecurityException("SYNTH_PRIVATE_URI");
  if(condition.equals("bothNull"))return null;
  return new OutputStream(){
   ByteArrayOutputStream buf=new ByteArrayOutputStream();
   public void write(int b)throws IOException{buf.write(b);}
   public void write(byte[] b)throws IOException{
    if(condition.equals("writeFail")){buf.write(b,0,Math.min(1,b.length));throw new IOException("SYNTH_PRIVATE_URI");}
    buf.write(b,0,b.length);
   }
   public void flush()throws IOException{if(condition.equals("flushFail"))throw new IOException("SYNTH_PRIVATE_URI");}
   public void close()throws IOException{closed=true;bytes=buf.toByteArray();if(condition.equals("closeFail"))throw new IOException("SYNTH_PRIVATE_URI");}
  };
 }
 public InputStream openInputStream(Uri u)throws FileNotFoundException{
  readCalls++;
  if(condition.equals("readDenied"))throw new SecurityException("SYNTH_PRIVATE_URI");
  if(condition.equals("readNull"))return null;
  if(condition.equals("readMismatch")){byte[] b=bytes.clone();if(b.length>0)b[0]^=1;return new ByteArrayInputStream(b);}
  if(condition.equals("readShort"))return new ByteArrayInputStream(Arrays.copyOf(bytes,Math.max(0,bytes.length-1)));
  if(condition.equals("extraByte"))return new ByteArrayInputStream(Arrays.copyOf(bytes,bytes.length+1));
  return new ByteArrayInputStream(bytes);
 }
 public int delete(Uri u,String q,String[] a){deletes++;return 1;}
}
