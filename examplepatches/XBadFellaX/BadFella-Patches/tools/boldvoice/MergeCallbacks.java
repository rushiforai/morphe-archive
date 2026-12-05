import java.io.File;
import java.util.ArrayList;
import java.util.List;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;

/** Merge the reviewed receiver method into the existing callback restoration resource. */
class MergeCallbacks {
    public static void main(String[] args) throws Exception {
        var previous = DexFileFactory.loadDexFile(new File(args[0]), null);
        var restored = DexFileFactory.loadDexFile(new File(args[1]), null);
        var classes = new ArrayList<ClassDef>();
        for (var cls : previous.getClasses())
            if (!cls.getType().equals("Lmlc;")) classes.add(cls);
        int baseCount = classes.size();
        for (var cls : restored.getClasses()) if (cls.getType().equals("Lmlc;")) {
            var method = new ArrayList<com.android.tools.smali.dexlib2.iface.Method>();
            for (var m : cls.getMethods()) if (m.getName().equals("onReceive")) method.add(m);
            if (method.size() != 1) throw new AssertionError("Expected one receiver method");
            classes.add(new ImmutableClassDef(cls.getType(), cls.getAccessFlags(), cls.getSuperclass(),
                cls.getInterfaces(), cls.getSourceFile(), cls.getAnnotations(), List.of(), method));
        }
        if (classes.size() != baseCount + 1) throw new AssertionError("Receiver missing");
        DexFileFactory.writeDexFile(args[2], new ImmutableDexFile(previous.getOpcodes(), classes));
    }
}
