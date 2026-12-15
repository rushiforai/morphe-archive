import org.jf.dexlib2.DexFileFactory;
import org.jf.dexlib2.dexbacked.DexBackedDexFile;
import org.jf.dexlib2.iface.ClassDef;
import org.jf.dexlib2.iface.DexFile;
import org.jf.dexlib2.iface.Method;
import org.jf.dexlib2.iface.MultiDexContainer;
import org.jf.dexlib2.iface.instruction.Instruction;
import org.jf.dexlib2.iface.instruction.ReferenceInstruction;
import org.jf.dexlib2.iface.reference.MethodReference;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Prints every method in an APK matching a shape, so a fingerprint can be checked
 * against a new app release before the patch is trusted.
 *
 * Usage: java AnchorCheck app.apk returnType param1[,param2...]
 *
 * Example:
 *   java AnchorCheck squid.apk Z \
 *     'Ljava/lang/String;,[Lcom/steadfastinnovation/android/projectpapyrus/billing/PurchaseLibrary$Store;'
 */
public class AnchorCheck {

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("usage: AnchorCheck app.apk returnType param1[,param2...]");
            System.exit(2);
        }

        File apk = new File(args[0]);
        String returnType = args[1];
        List<String> params = Arrays.asList(args[2].split(","));

        MultiDexContainer<? extends DexBackedDexFile> container =
                DexFileFactory.loadDexContainer(apk, null);

        int matched = 0;
        for (String entry : container.getDexEntryNames()) {
            DexFile dex = container.getEntry(entry).getDexFile();

            for (ClassDef type : dex.getClasses()) {
                for (Method method : type.getMethods()) {
                    if (!method.getReturnType().equals(returnType)) {
                        continue;
                    }
                    if (method.getParameterTypes().size() != params.size()) {
                        continue;
                    }
                    boolean sameShape = true;
                    for (int i = 0; i < params.size(); i++) {
                        if (!method.getParameterTypes().get(i).toString().equals(params.get(i))) {
                            sameShape = false;
                        }
                    }
                    if (!sameShape) {
                        continue;
                    }

                    Set<String> calls = new TreeSet<>();
                    if (method.getImplementation() != null) {
                        for (Instruction instruction : method.getImplementation().getInstructions()) {
                            if (!(instruction instanceof ReferenceInstruction)) {
                                continue;
                            }
                            Object reference = ((ReferenceInstruction) instruction).getReference();
                            if (reference instanceof MethodReference) {
                                MethodReference call = (MethodReference) reference;
                                calls.add(call.getDefiningClass() + "->" + call.getName());
                            }
                        }
                    }

                    System.out.println(type.getType() + " -> " + method.getName() + " " + calls);
                    matched++;
                }
            }
        }
        System.out.println("matched=" + matched);
    }
}
