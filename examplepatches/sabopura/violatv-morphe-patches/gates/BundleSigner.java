import app.morphe.patcher.patch.PatchBundleSignature;

import java.io.File;

/**
 * Prints the key a patches file is signed with, checked the way Morphe Manager checks it, or "none" for an
 * unsigned file. A signature that doesn't match the file's content prints the error and exits 1.
 * usage: java -cp morphe-desktop-all.jar gates/BundleSigner.java <file.mpp>
 */
public class BundleSigner {
    public static void main(String[] args) {
        try {
            String signer = PatchBundleSignature.INSTANCE.verify(new File(args[0]));
            System.out.println(signer == null ? "none" : signer);
        } catch (SecurityException broken) {
            System.out.println(broken.getMessage());
            System.exit(1);
        }
    }
}
