import com.android.tools.smali.dexlib2.MethodHandleType;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.value.EncodedValue;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import com.android.tools.smali.dexlib2.immutable.value.*;
import java.lang.reflect.*;
import java.util.*;
/** Host regression battery on the actual staged method, field, proto, dynamic reference and encoded-value scanner.
 * No Android input or patcher context required; not bundled in either MPP entrypoint. */
public final class CommonsCases265 {
 static final String D="Lorg/apache/commons/lang3/Removed;", OK="Lfixture/OK;";
 static int n;
 static void check(boolean reject,Method m,Object...params)throws Exception {
  try {m.invoke(null,params);if(reject)throw new AssertionError("unsafe non-rejection "+params[0]);}
  catch(InvocationTargetException e){Throwable c=e.getCause();
   if(!reject || !(c instanceof IllegalStateException) || !c.getMessage().startsWith("external legacy Commons reference"))
      throw new AssertionError("unexpected result for "+params[0],c);}
  n++;
 }
 static ImmutableMethodReference method(String owner,String arg,String res){
  return new ImmutableMethodReference(owner,"called",Collections.singletonList(arg),res);}
 public static void main(String[]args)throws Exception{
  Class<?> c=Class.forName("app.nicoid.patches.LegacyCommonsClosure8");
  Method ref=c.getDeclaredMethod("reference",Reference.class,String.class,com.android.tools.smali.dexlib2.iface.Method.class,String.class,Set.class);
  Method val=c.getDeclaredMethod("checkEncoded",EncodedValue.class,String.class);ref.setAccessible(true);val.setAccessible(true);
  ImmutableMethodHandleReference mh=new ImmutableMethodHandleReference(MethodHandleType.INVOKE_STATIC,method(OK,OK,OK));
  ImmutableMethodHandleReference bad=new ImmutableMethodHandleReference(MethodHandleType.INVOKE_STATIC,method(D,OK,OK));
  ImmutableMethodProtoReference proto=new ImmutableMethodProtoReference(Collections.singletonList(OK),"V");
  ImmutableMethodProtoReference badProto=new ImmutableMethodProtoReference(Collections.singletonList(D),"V");
  String alias="org.apache.commons.lang3.Removed";Object[][] cases={
   {true,method(D,OK,"V")},{true,method(OK,D,"V")},{true,method(OK,OK,D)},{false,method(OK,OK,"V")},
   {true,new ImmutableFieldReference(D,"field",OK)},{true,new ImmutableFieldReference(OK,"field",D)},
   {false,new ImmutableFieldReference(OK,"field",OK)},{true,new ImmutableStringReference(alias)},
   {false,new ImmutableStringReference("example.Clazz")},{true,new ImmutableTypeReference("["+D)},
   {false,mh},{true,bad},{false,proto},{true,badProto},
   {true,new ImmutableCallSiteReference("site",mh,"callback",proto,Collections.singletonList(new ImmutableStringEncodedValue(alias)))},
   {true,new ImmutableCallSiteReference("site",mh,"callback",badProto,Collections.emptyList())},
   {true,new ImmutableCallSiteReference("site",bad,"callback",proto,Collections.emptyList())},
   {false,new ImmutableCallSiteReference("site",mh,"callback",proto,Collections.emptyList())}
  };
  for(Object[] k:cases)check((Boolean)k[0],ref,k[1],"Lfixture/Who;",null,"const",new HashSet<String>());
  check(true,val,new ImmutableMethodHandleEncodedValue(bad),OK);
  check(false,val,new ImmutableMethodHandleEncodedValue(mh),OK);
  check(true,val,new ImmutableMethodTypeEncodedValue(badProto),OK);
  check(false,val,new ImmutableMethodTypeEncodedValue(proto),OK);
  check(true,val,new ImmutableArrayEncodedValue(Collections.singletonList(new ImmutableMethodHandleEncodedValue(bad))),OK);
  System.out.println("Commons dynamic/encoded/reference cases: "+n+" passed");
 }
}
