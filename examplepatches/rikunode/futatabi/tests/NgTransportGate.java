import java.io.*;
import java.util.*;
import java.nio.*;
public class NgTransportGate {
 public static void main(String[] args)throws Exception {
  String path=args[0]; System.load(path); long base=-1;
  try(BufferedReader r=new BufferedReader(new FileReader("/proc/self/maps"))){String line;while((line=r.readLine())!=null){if(line.endsWith(path)){String[] f=line.trim().split("\\s+");if(f[2].equals("00000000")){base=Long.parseLong(f[0].split("-")[0],16);break;}}}}
  if(base<0)throw new IOException("loaded mapping not found");long at=base+0xac0000L; boolean writable=false;
  try(BufferedReader r=new BufferedReader(new FileReader("/proc/self/maps"))){String line;while((line=r.readLine())!=null){String[] f=line.trim().split("\\s+");String[] range=f[0].split("-");long a=Long.parseLong(range[0],16),b=Long.parseLong(range[1],16);if(a<=at && at+49152<=b && f[1].startsWith("rw-"))writable=true;}}
  if(!writable)throw new IOException("reserved range is not RW/nonexec");
  byte[] expected=new byte[49152], actual=new byte[49152];for(int i=0;i<expected.length;i++)expected[i]=(byte)(i*17+3);
  try(RandomAccessFile m=new RandomAccessFile("/proc/self/mem","rw")){m.seek(at);m.readFully(actual);for(byte x:actual)if(x!=0)throw new IOException("nonzero reserved region");m.seek(at);m.write(expected);m.seek(at);m.readFully(actual);if(!Arrays.equals(actual,expected))throw new IOException("write mismatch");m.seek(at);m.write(new byte[actual.length]);m.seek(at);m.readFully(actual);for(byte x:actual)if(x!=0)throw new IOException("clear failed");}
  System.out.println("PASS real Android ELF loader reserved RW/NX region; Java self-memory write/read/clear 49152 bytes");
 }
}
