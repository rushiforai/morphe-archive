// Exported MPP, not fixture classes. Loading is NOT a stock APK apply.
import app.morphe.patcher.patch.*;
import java.io.File;
import java.util.Collections;

public final class LoadMPP {
    public static void main(String[] args) throws Exception {
        PatchLoader.Jar patches = PatchKt.loadPatchesFromJar(Collections.singleton(new File(args[0])));
        if (patches.size() != 1) throw new IllegalStateException("expected one app patch");
        for (Patch p : patches) {
            PatchBundleInfo info = p.getBundle$morphe_patcher();
            if (info == null || !args[1].equals(info.getVersion()) ||
                    !args[2].equals(info.getPatcherVersion())) throw new IllegalStateException("wrong bundle metadata");
        }
    }
}
