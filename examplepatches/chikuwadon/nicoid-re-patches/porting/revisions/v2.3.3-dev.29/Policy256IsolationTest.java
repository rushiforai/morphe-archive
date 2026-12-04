import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;

public class Policy256IsolationTest {
    private static final String POLICY="app.nicoid.patches.LegacyOkHttpPrune262";
    private static final String MISSING="app.morphe.patcher.dex.MemoryDexFile";
    private static final class Fixture extends URLClassLoader {
        final boolean blocked;
        int hits;
        Fixture(URL[] urls, boolean blocked) {
            super(urls,ClassLoader.getPlatformClassLoader());
            this.blocked=blocked;
        }
        @Override protected Class<?> loadClass(String name,boolean resolve)throws ClassNotFoundException {
            if(blocked && MISSING.equals(name)){
                hits++;
                throw new ClassNotFoundException("Intentional ABI fixture: "+name);
            }
            return super.loadClass(name,resolve);
        }
    }
    private static void check(URL[] urls,boolean expected)throws Exception {
        try(Fixture loader=new Fixture(urls,!expected)){
            Class<?> policy=Class.forName(POLICY,true,loader);
            if(policy.getClassLoader()!=loader)throw new AssertionError("Unexpected donor class loader");
            Method method=policy.getDeclaredMethod("supportedModernPatcher",String.class);
            method.setAccessible(true);
            for(String version:new String[]{"2.8.2","2.8.99","3.0.0",null}){
                if(!Boolean.valueOf(expected).equals(method.invoke(null,(Object)version)))
                    throw new AssertionError("Unexpected isolated ABI result "+version);
            }
            if(!expected&&loader.hits==0)throw new AssertionError("Missing-class fixture was not reached");
            System.out.println("PASS isolated donor ABI expected="+expected+" blocked lookups="+loader.hits);
        }
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=2)throw new IllegalArgumentException("donor directory and pinned runtime required");
        URL[] urls={Path.of(args[0]).toUri().toURL(),Path.of(args[1]).toUri().toURL()};
        check(urls,true);
        check(urls,false);
    }
}
