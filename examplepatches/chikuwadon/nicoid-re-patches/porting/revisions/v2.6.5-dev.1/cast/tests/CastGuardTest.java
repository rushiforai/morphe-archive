package app.nicoid.patches;

import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import java.io.BufferedInputStream;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.zip.ZipFile;

/** Executable regression for the sole optional reflective observer, using the actual shipped helper. */
public final class CastGuardTest {
    static <T> T replace(Class<T> api,T target,String name,Object result){
        return api.cast(Proxy.newProxyInstance(api.getClassLoader(),new Class<?>[]{api},(obj,m,args)->
            m.getName().equals(name)?result:m.invoke(target,args)));
    }
    private static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
    public static int testStatic(String s){return s.length();}
    public int testInstance(String s){return s.length();}
    public static void main(String[] args)throws Exception{
        if(args.length==1 && args[0].startsWith("--route=")){
            boolean want=Boolean.parseBoolean(args[0].substring(8));
            check(CastRoute265.publicRoute()==want,"wrong route "+want);
            System.out.println("Cast native route "+want);return;
        }
        try(ZipFile z=new ZipFile(args[0]);BufferedInputStream in=new BufferedInputStream(z.getInputStream(z.getEntry("nicoid/helpers.mpe")))){
            DexBackedDexFile d=DexBackedDexFile.fromInputStream(Opcodes.getDefault(),in);
            Method target=null;
            for(ClassDef c:d.getClasses())if(c.getType().equals("Le/e/a/CastDiagnostics;"))
                for(Method m:c.getMethods())if(m.getName().equals("sent"))target=m;
            check(target!=null,"missing authentic observer");
            check(CastObserver265.guarded(target).size()==3,"real guarded literals");
            check(CastObserver265.guarded(replace(Method.class,target,"getName","send")).isEmpty(),"near-miss name");
            check(CastObserver265.guarded(replace(Method.class,target,"getDefiningClass","Lexample/Caller;")).isEmpty(),"near-miss owner");
            MethodImplementation noCatch=replace(MethodImplementation.class,target.getImplementation(),"getTryBlocks",Collections.emptyList());
            check(CastObserver265.guarded(replace(Method.class,target,"getImplementation",noCatch)).isEmpty(),"missing catch");
            check(CastObserver265.guarded(replace(Method.class,target,"getReturnType","Ljava/lang/Object;")).isEmpty(),"wrong descriptor");
        }
        java.lang.reflect.Method s=CastGuardTest.class.getMethod("testStatic",String.class), i=CastGuardTest.class.getMethod("testInstance",String.class);
        check(CastRoute265.shape(s,int.class,true)&&!CastRoute265.shape(s,void.class,true),"wrong return capability");
        check(!CastRoute265.shape(i,int.class,true)&&!CastRoute265.shape(s,int.class,false),"wrong receiver capability");
        System.out.println("Cast observer scope and negative API shapes passed");
    }
}
