package fixture;

import app.morphe.patcher.patch.*;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import java.io.InputStream;
import java.lang.reflect.*;
import java.util.*;
import kotlin.Unit;

/** Java 8 bytecode; intentionally no symbolic reference to optional new APIs. */
public final class Probe {
    static String mode() { return System.getProperty("fixture.mode", "normal"); }
    static final String A = "Lfixture/A;", B = "Lfixture/B;", C = "Lfixture/C;";
    static boolean marker(ClassDef c, String name) {
        if (c != null) for (com.android.tools.smali.dexlib2.iface.Field f : c.getFields())
            if (f.getName().equals(name)) return true;
        return false;
    }
    static void check(boolean pass, String text) {
        if (!pass) throw new IllegalStateException("fixture: "+text);
    }
    static Method capability() {
        try {
            Method m=Class.forName("app.morphe.patcher.patch.PatchFunctionsKt", false,
                BytecodePatchContext.class.getClassLoader()).getMethod("removeClasses", Collection.class);
            check(Modifier.isStatic(m.getModifiers()) && m.getReturnType()==int.class,"public API signature");
            return m;
        } catch(ClassNotFoundException | NoSuchMethodException absent){return null;}
    }
    static int remove(Method m,String key) {
        try {return (Integer)m.invoke(null, Collections.singletonList(key));}
        catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
    }
    static int stage;
    private static final BytecodePatch predecessor = PatchKt.bytecodePatch(null,null,false, b -> {
        b.execute(ctx -> {
            check(stage==0,"predecessor repeated");
            check(marker(ctx.classDefByOrNull(A),"oldMarker"),"source identity");
            check(ctx.classDefByOrNull(B)!=null,"unrelated survivor missing");
            check(ctx.classDefByOrNull(C)==null,"planned extension collision");
            if (mode().equals("preflight")) throw new IllegalStateException("preflight-veto");
            Method m=capability();
            if(m!=null && !mode().equals("merge-order")){
                check(remove(m,"Lfixture/Absent;")==0,"absent removal");
                check(remove(m,A)==1,"remove count");
                check(ctx.classDefByOrNull(A)==null,"post mutation lookup");
                if(mode().equals("fail-after-remove"))throw new IllegalStateException("post-remove-veto");
            }
            stage=1;return Unit.INSTANCE;
        }); return Unit.INSTANCE;
    });
    private static final BytecodePatch extension = PatchKt.bytecodePatch(null,null,false, b -> {
        b.dependsOn(predecessor);
        b.extendWith(() -> {
            check(stage==1,"provider before predecessor or repeated");
            String file=capability()==null && !mode().equals("merge-order") ? "addition.dex" : "replacement.dex";
            InputStream stream=Probe.class.getClassLoader().getResourceAsStream(file);
            check(stream!=null,"missing resource");stage=2;return stream;
        });
        b.execute(ctx -> {
            check(stage==2 && marker(ctx.classDefByOrNull(C),"addedMarker"),"standard extension did not precede execute");
            ClassDef active=ctx.classDefByOrNull(A); // never reuse captured pre-removal reference
            if(mode().equals("merge-order")){
                System.out.println("fixture collision old="+marker(active,"oldMarker")+" added="+marker(active,"newMarker"));
                check(marker(active,"oldMarker"),"unremoved collision lost source");
                throw new IllegalStateException("proved-default-merge-not-replacement");
            }
            check(marker(active,capability()==null?"oldMarker":"newMarker"),"replacement missing");
            check(!marker(active,capability()==null?"newMarker":"oldMarker"),"unexpected merge");
            stage=3;return Unit.INSTANCE;
        });return Unit.INSTANCE;
    });
    public static final BytecodePatch entrypoint = PatchKt.bytecodePatch("Fixture","Test",false, b -> {
        b.dependsOn(extension);
        b.execute(ctx -> {
            check(stage==3,"public patch before hidden chain");
            if(mode().equals("final-veto"))throw new IllegalStateException("final-veto");
            System.out.println("fixture route="+(capability()==null?"legacy-add":"public-remove-extend")+" stages=3");return Unit.INSTANCE;
        });return Unit.INSTANCE;
    });
}
