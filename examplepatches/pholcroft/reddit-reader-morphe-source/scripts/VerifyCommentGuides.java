import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.File;
import java.util.HashSet;
import java.util.Set;

/** Check actual call sites in the final APK, including the palette bridge injected by Morphe. */
class VerifyCommentGuides {
    public static void main(String[] args) throws Exception {
        String reader = "Lnet/holcroft/reader/Reader;";
        String palette = "Lapp/morphe/extension/reddit/patches/ColorizeCommentIndentLinesPatch;";
        Set<String> missing = new HashSet<>(Set.of(
                "Ldba;->a guideDepth", "Ldba;->a guideBase",
                "Lcba;->invoke guidePosition", "Lcba;->invoke guideAlpha",
                "Lcba;->invoke getLineColor", "Lbba;->invoke guidePosition",
                "Lek6;->z guideInset", "Lfjm0;->e commentMargin",
                "Lcom/reddit/comments/elements/usercomment/composables/b;->invoke commentMargin",
                reader + "->guideColor getLineColor", "Lnet/holcroft/reader/ReaderView;->comment guideColor"
        ));
        var apk = DexFileFactory.loadDexContainer(new File(args[0]), null);
        Set<String> owners = new HashSet<>();
        for (String call : missing) owners.add(call.split("->")[0]);
        for (var name : apk.getDexEntryNames()) {
            for (var cls : apk.getEntry(name).getDexFile().getClasses()) {
                if (!owners.contains(cls.getType())) continue;
                for (var method : cls.getMethods()) {
                    var code = method.getImplementation();
                    if (code == null) continue;
                    for (var ins : code.getInstructions()) {
                        if (ins instanceof ReferenceInstruction ref && ref.getReference() instanceof MethodReference target
                                && target.getDefiningClass().equals(target.getName().equals("getLineColor") ? palette : reader)) {
                            missing.remove(cls.getType() + "->" + method.getName() + " " + target.getName());
                        }
                    }
                }
            }
        }
        if (!missing.isEmpty()) throw new AssertionError("Missing guide hooks " + missing);
        System.out.println("Verified native and RIF guide hooks in the patched APK.");
    }
}
