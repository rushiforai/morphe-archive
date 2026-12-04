import java.lang.reflect.Method;
public class Policy256Test {
 public static void main(String[] args)throws Exception{
  if(args.length!=1)throw new AssertionError("Expected ABI outcome");
  boolean expected=Boolean.parseBoolean(args[0]);
  Class<?> p=Class.forName("app.nicoid.patches.LegacyOkHttpPrune262");
  Method method=p.getDeclaredMethod("supportedModernPatcher",String.class);method.setAccessible(true);
  for(String version:new String[]{"2.7.0","2.8.1","2.8.2","2.8.99","2.9.0","3.0.0","2.9.0-dev.1",null}){
   if(!Boolean.valueOf(expected).equals(method.invoke(null,(Object)version)))throw new AssertionError("Unexpected ABI decision for "+version+" expected "+expected);
  }
  System.out.println("PASS actual ABI policy, all version strings, expected="+expected);
 }
}
