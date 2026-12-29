package santodan.patches;

import com.android.tools.smali.dexlib2.iface.ClassDef;
import java.util.List;

final class Pillo627Progress {
    static void apply(Pillo627.Source source, List<ClassDef> classes) {
        Pillo627Contracts.progress(classes);
        Pillo627.redirect(Pillo627.method(source, Pillo627.PROGRESS_SCREEN, Pillo627.PROGRESS_CONTENT),
            "Lz0/l;", "c", Pillo627.PROGRESS, "progress");
    }
}
