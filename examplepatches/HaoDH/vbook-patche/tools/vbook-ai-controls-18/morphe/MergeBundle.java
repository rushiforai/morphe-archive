package vbook.ai139;
import java.io.*;import java.nio.file.*;import java.util.*;import java.util.zip.*;
import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.dexbacked.*;
public class MergeBundle {
 static void add(Map<String,ClassDef> classes,ClassDef c)throws Exception{
  ClassDef previous=classes.get(c.getType());
  if(previous!=null){
   // D8 emits the same annotation into each independently compiled patch DEX.
   if(c.getType().equals("Lcom/android/tools/r8/annotations/LambdaMethod;")&&Arrays.equals(DexSupport.dex(Collections.singleton(previous)),DexSupport.dex(Collections.singleton(c))))return;
   throw new AssertionError("Patch DEX collision "+c.getType());
  }
  classes.put(c.getType(),c);
 }
 public static void main(String[]a)throws Exception{
  Map<String,ClassDef> classes=new TreeMap<>();
  for(int n=0;n<2;n++)try(ZipFile z=new ZipFile(a[n]);InputStream i=z.getInputStream(z.getEntry("classes.dex"))){for(ClassDef c:DexBackedDexFile.fromInputStream(null,new BufferedInputStream(i)).getClasses())add(classes,c);}
  Files.write(Paths.get(a[2]),DexSupport.dex(classes.values()));System.out.println("Merged "+classes.size()+" Manager patch DEX classes");
 }
}
