import java.io.*;
import java.nio.file.*;
import java.util.*;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;

/** CI only. Canonicalize non-app definitions so reindexed DEX references compare by value. */
public final class AppOnlyProjection {
    static void project(Path in, Path out) throws Exception {
        Opcodes op=Opcodes.forApi(28);
        Map<String,ClassDef> sorted=new TreeMap<>();
        int app=0;
        try(InputStream s=new BufferedInputStream(Files.newInputStream(in))) {
            for(ClassDef c:DexBackedDexFile.fromInputStream(op,s).getClasses()) {
                if(sorted.put(c.getType(),c)!=null)throw new IOException("duplicate descriptor");
                if(c.getType().startsWith("Le/e/a/")) app++;
            }
        }
        if(app==0)throw new IOException("unknown helper layout");
        sorted.keySet().removeIf(n->n.startsWith("Le/e/a/"));
        final Set<ClassDef> keep=new LinkedHashSet<>(sorted.values());
        DexPool.writeTo(out.toString(),new DexFile(){
            public Set<? extends ClassDef> getClasses(){return keep;}
            public Opcodes getOpcodes(){return op;}
        });
    }
    public static void main(String[] args)throws Exception {
        Path dir=Path.of(args[0]), a=dir.resolve("old.proj"),b=dir.resolve("new.proj");
        project(dir.resolve("old.dex"),a);project(dir.resolve("new.dex"),b);
        if(Files.mismatch(a,b)!=-1)throw new IOException("protected helper definitions changed");
    }
}
