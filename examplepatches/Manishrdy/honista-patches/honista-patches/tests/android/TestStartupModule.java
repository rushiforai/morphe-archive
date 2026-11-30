import android.app.Application;
import android.content.res.AssetManager;
import dalvik.system.PathClassLoader;
import java.lang.reflect.*;
public class TestStartupModule {
 static class App extends Application {
  final AssetManager assets; final ClassLoader loader;
  App(String apk,ClassLoader loader)throws Exception {
   this.loader=loader; assets=AssetManager.class.getDeclaredConstructor().newInstance();
   AssetManager.class.getMethod("addAssetPath",String.class).invoke(assets,apk);
  }
  public AssetManager getAssets(){return assets;}
  public ClassLoader getClassLoader(){return loader;}
 }
 public static void main(String[] args)throws Exception {
  System.out.println("probe start"); ClassLoader loader=new PathClassLoader(args[0]+":"+args[1],TestStartupModule.class.getClassLoader());
  System.out.println("loader ready"); Class<?> cache=loader.loadClass("X.iλ丑Λ主丟丂цچч丒τ中бФص主丵ض丏七乡丐Н");
  System.out.println("cache resolved"); Method install=loader.loadClass("X.LocalStartupModule").getMethod("install",Application.class,Class.class);
  System.out.println("helper resolved"); App app=new App(args[0],loader);System.out.println("installing"); install.invoke(null,app,cache);
  Field slot=cache.getDeclaredField("a");slot.setAccessible(true);Object first=slot.get(null);
  if(!(first instanceof ClassLoader))throw new AssertionError("Cache not populated");
  ClassLoader module=(ClassLoader)first;
  if(!Boolean.TRUE.equals(module.loadClass("X.ilvkq3r3ff2").getMethod("m").invoke(null)))throw new AssertionError("Not ready");

  System.out.println("installing"); install.invoke(null,app,cache);
  if(slot.get(null)!=first)throw new AssertionError("Not idempotent");
  System.out.println("PASS: ART module load, readiness, cache binding and idempotence");
  System.exit(0);
 }
}
