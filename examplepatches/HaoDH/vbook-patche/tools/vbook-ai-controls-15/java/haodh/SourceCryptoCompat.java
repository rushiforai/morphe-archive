package haodh;
/** Compatibility reads use the authenticated/legacy format decoder shipped in official vBook1.3.2. */
public final class SourceCryptoCompat {
 public static byte[] v1(String name,String key,byte[] payload){return read("v1Decrypt",name,key,payload);}
 public static byte[] v2(String name,String key,byte[] payload){return read("v2Decrypt",name,key,payload);}
 private static byte[] read(String method,String name,String key,byte[] payload){
  if(name==null||key==null||payload==null)return null;
  try {
   Class<?> type=Class.forName("com.reader.crypto.SourceCryptoNative");
   return (byte[])type.getMethod(method,String.class,String.class,byte[].class)
    .invoke(type.getConstructor().newInstance(),name,key,payload);
  } catch(ReflectiveOperationException|LinkageError error){return null;}
 }
}
