import java.lang.reflect.*;
public class NativeGetterTest { public static void main(String[] args)throws Exception {
 Method call=haodh.NativeAiQueue.class.getDeclaredMethod("call",Object.class,String.class,Object[].class);call.setAccessible(true);
 ldi layout=new ldi();
 if(!call.invoke(null,layout,"c",new Object[0]).equals(layout.d))throw new AssertionError("native content field");
 if(!call.invoke(null,layout,"g",new Object[0]).equals(Boolean.FALSE))throw new AssertionError("native loading field");
 if(!call.invoke(null,layout,"toString",new Object[0]).equals(layout.toString()))throw new AssertionError("ordinary reflection fallback");
 System.out.println("PASS removed native getters use existing fields; ordinary reflection preserved");
 }}
