package e.e.a;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
public final class Page280Test {
    static void ok(boolean b){if(!b)throw new AssertionError();}
    static void put(File f)throws Exception{Files.write(f.toPath(),new byte[]{1,2,3});}
    public static void main(String[] args)throws Exception{
        File root=Files.createTempDirectory("page280-test").toFile();
        File active=new File(root,"nicoid-public-search251");
        String name=TabMotion241.pageName251("old page");
        ok(active.mkdir());put(new File(active,name));put(new File(active,"page251-test.tmp"));
        File retired=new File(root,"nicoid-public-search251.stale-123");ok(retired.mkdir());put(new File(retired,name));
        ok(TabMotion241.rotatePageDirectory280(active));
        ok(!active.exists()); // The original path must never expose retired data.
        ok(active.mkdir());File fresh=new File(active,name);put(fresh);
        File unrelated=new File(root,"unrelated");ok(unrelated.mkdir());File keep=new File(unrelated,name);put(keep);
        TabMotion241.sweepPageDirectories280(root);
        ok(!retired.exists()&&fresh.exists()&&keep.exists());
        ok(Arrays.equals(Files.readAllBytes(fresh.toPath()),new byte[]{1,2,3}));
        File fallback=new File(root,"nicoid-public-search251"){
            @Override public boolean renameTo(File to){return false;}
        };
        ok(TabMotion241.rotatePageDirectory280(fallback)&&!fresh.exists());
        ok(TabMotion241.rotatePageDirectory280(active));
        TabMotion241.sweepPageDirectories280(root);
        ok(keep.exists());
        keep.delete();unrelated.delete();TabMotion241.sweepPageDirectories280(root);root.delete();
        System.out.println("PASS page directory rotation, old-path invalidation, fresh/unrelated isolation, rename failure fallback");
    }
}
