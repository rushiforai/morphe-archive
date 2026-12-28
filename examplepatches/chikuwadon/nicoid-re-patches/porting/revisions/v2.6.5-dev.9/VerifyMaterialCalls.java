import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import java.io.BufferedInputStream;
import java.util.HashSet;
import java.util.zip.ZipFile;

public final class VerifyMaterialCalls {
    public static void main(String[] args) throws Exception {
        var definitions=new HashSet<String>();
        var targets=new HashSet<String>();
        int groupCalls=0;
        try(var zip=new ZipFile(args[0])) {
            for(var e:java.util.Collections.list(zip.entries())) {
                if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
                try(var in=new BufferedInputStream(zip.getInputStream(e))) {
                    var dex=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),in);
                    for(var c:dex.getClasses()) {
                        for(var f:c.getFields()) definitions.add(f.toString());
                        for(var m:c.getMethods()) {
                            definitions.add(m.toString());
                            if(m.getImplementation()==null)continue;
                            for(var i:m.getImplementation().getInstructions()) {
                                if(!(i instanceof ReferenceInstruction r))continue;
                                var ref=r.getReference();
                                if(ref instanceof MethodReference x &&
                                   x.getDefiningClass().equals("Le/e/a/ExpressiveControl264;") &&
                                   x.getName().equals("groupChoice")) {
                                    if(!c.getType().equals("Le/e/a/InfoSplitGlass265;")||!m.getName().equals("choose"))
                                        throw new IllegalStateException("unexpected grouped caller");
                                    groupCalls++;
                                }
                                if(c.getType().equals("Le/e/a/ExpressiveControl264;")&&m.getName().equals("groupChoice")) {
                                    if(ref instanceof MethodReference a && a.getDefiningClass().startsWith("Lcom/google/android/material/"))
                                        targets.add(a.toString());
                                    if(ref instanceof FieldReference a && a.getDefiningClass().startsWith("Lcom/google/android/material/"))
                                        targets.add(a.toString());
                                }
                            }
                        }
                    }
                }
            }
        }
        if(groupCalls!=1||targets.size()!=9)throw new IllegalStateException("unexpected material call census "+groupCalls+" / "+targets);
        if(!definitions.containsAll(targets)) {targets.removeAll(definitions);throw new IllegalStateException("unresolved definitions "+targets);}
        System.out.println("PASS: one correct grouped caller, all nine Material method/field references resolve in applied APK");
    }
}
