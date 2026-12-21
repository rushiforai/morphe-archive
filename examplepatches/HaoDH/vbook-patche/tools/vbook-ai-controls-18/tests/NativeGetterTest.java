import java.lang.reflect.*;
public class NativeGetterTest { public static void main(String[] args)throws Exception {
 Method call=haodh.NativeAiQueue.class.getDeclaredMethod("call",Object.class,String.class,Object[].class);call.setAccessible(true);
 d1k layout=new d1k();
 if(!call.invoke(null,layout,"c",new Object[0]).equals(layout.d))throw new AssertionError("native content field");
 if(!call.invoke(null,layout,"g",new Object[0]).equals(Boolean.FALSE))throw new AssertionError("native loading field");
 if(!call.invoke(null,layout,"toString",new Object[0]).equals(layout.toString()))throw new AssertionError("ordinary reflection fallback");
 cfl translated=new cfl("edited",null);
 if(!call.invoke(null,translated,"c",new Object[0]).equals("edited"))throw new AssertionError("translated content field must be saved");
 if(!cfl.class.getConstructor(String.class,java.util.ArrayList.class).newInstance("new",null).a.equals("new"))throw new AssertionError("new result ABI");
 try{cfl.class.getConstructor(String.class);throw new AssertionError("obsolete result constructor accepted");}catch(NoSuchMethodException expected){}
 System.out.println("PASS removed native getters use existing fields; ordinary reflection preserved");
 }}
