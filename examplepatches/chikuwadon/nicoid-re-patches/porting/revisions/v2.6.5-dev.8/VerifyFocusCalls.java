import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.BufferedInputStream;
import java.util.zip.ZipFile;

public final class VerifyFocusCalls {
    static String signature(MethodReference m) {
        return m.getName()+"("+String.join("",m.getParameterTypes())+")"+m.getReturnType();
    }
    public static void main(String[] args) throws Exception {
        // Verify the actual applied APK, including stock, not only helper donors.
        String owner="Le/e/a/InfoSplitGlass265;";
        String signature="segmentRipple(Landroid/view/View;ZZ"+("candidate".equals(args[1])?"I":"")+")Landroid/graphics/drawable/RippleDrawable;";
        int definitions=0,calls=0,stroke=0;
        try (var zip=new ZipFile(args[0])) {
            for (var e:java.util.Collections.list(zip.entries())) {
                if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
                try(var in=new BufferedInputStream(zip.getInputStream(e))) {
                    var dex=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),in);
                    for(ClassDef c:dex.getClasses())for(Method m:c.getMethods()) {
                        if(c.getType().equals(owner)&&m.getName().equals("segmentRipple")) {
                            if(!signature(m).equals(signature))throw new IllegalStateException("unexpected overload");
                            definitions++;
                        }
                        if(m.getImplementation()==null)continue;
                        for(var i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction r&&r.getReference() instanceof MethodReference target) {
                            if(target.getDefiningClass().equals(owner)&&target.getName().equals("segmentRipple")) {
                                if(!signature(target).equals(signature)||!c.getType().equals("Le/e/a/InfoActions262;"))throw new IllegalStateException("unreviewed caller "+c.getType());
                                calls++;
                            }
                            if(c.getType().equals(owner)&&m.getName().equals("segmentRipple")&&target.getDefiningClass().equals("Landroid/graphics/drawable/GradientDrawable;")&&signature(target).equals("setStroke(ILandroid/content/res/ColorStateList;)V"))stroke++;
                        }
                    }
                }
            }
        }
        if(definitions!=1||calls!=1||stroke!=("candidate".equals(args[1])?1:0))throw new IllegalStateException("split call count "+definitions+"/"+calls+"/"+stroke);
        System.out.println("PASS: applied APK, exact split definition/call and focus stroke: "+definitions+"/"+calls+"/"+stroke);
    }
}
