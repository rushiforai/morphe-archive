import com.android.tools.smali.baksmali.Adaptors.ClassDefinition;
import com.android.tools.smali.baksmali.BaksmaliOptions;
import com.android.tools.smali.baksmali.formatter.BaksmaliWriter;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;

/** Independent canonical parity, preserving code, registers, labels, annotations and debug info.
 * Applied DEX partition count may legitimately differ among official Patcher engines.
 */
final class ReleaseParity265 {
    static String normalizeApplied(String text) {
        return text.replaceAll("(?m)^([ \\t]+const-string)/jumbo(?= [vp][0-9]+, )", "$1");
    }
    static void probe() {
        var low="    const-string p1, \"version\"\n    return-void";
        var high=low.replace("const-string ", "const-string/jumbo ");
        if(!normalizeApplied(high).equals(low) ||
           normalizeApplied(high.replace("version", "other")).equals(low) ||
           normalizeApplied(high.replace("p1", "p0")).equals(low) ||
           normalizeApplied(high.replace("return-void", "nop")).equals(low))
            throw new IllegalStateException("unsafe literal normalization");
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=2 || !Set.of("helper","apk").contains(args[1]))throw new IllegalArgumentException("file helper|apk");
        boolean apk=args[1].equals("apk");if(apk)probe();
        var opt=new BaksmaliOptions(); opt.debugInfo=true;opt.accessorComments=false;opt.sequentialLabels=true;
        var result=new TreeMap<String,String>();var digest=MessageDigest.getInstance("SHA-256");
        int files=0;
        try(var zip=new ZipFile(args[0])) {
            for(var e:Collections.list(zip.entries())) {
                var n=e.getName();
                if(!(apk?n.matches("classes(?:[2-9]|[1-9][0-9]+)?\\.dex"):n.equals("nicoid/helpers.mpe")))continue;
                var d=new DexBackedDexFile(null,zip.getInputStream(e).readAllBytes());
                var strings=new HashMap<String,Integer>();var refs=d.getStringReferences();
                for(int i=0;i<refs.size();i++)strings.put(refs.get(i).getString(),i);
                for(ClassDef c:d.getClasses()) {
                    var text=new StringWriter();var def=new ClassDefinition(opt,c);def.writeTo(new BaksmaliWriter(text));
                    if(def.hadValidationErrors())throw new IllegalStateException("invalid class structure");
                    String canonical=apk?normalizeApplied(text.toString()):text.toString();
                    var hash=HexFormat.of().formatHex(digest.digest(canonical.getBytes(StandardCharsets.UTF_8)));
                    if(result.put(c.getType(),hash)!=null)throw new IllegalStateException("duplicate class descriptor");
                    for(var method:c.getMethods()) {
                        var body=method.getImplementation();if(body==null)continue;
                        for(var ins:body.getInstructions()) {
                            if(ins.getOpcode()!=Opcode.CONST_STRING)continue;
                            var value=((StringReference)((ReferenceInstruction)ins).getReference()).getString();
                            if(!strings.containsKey(value)||strings.get(value)>65535)
                                throw new IllegalStateException("invalid const-string index");
                        }
                    }
                }
                files++;
            }
        }
        if(apk?files<1:files!=1)throw new IllegalStateException("missing DEX");
        for(var row:result.entrySet())System.out.println(row.getKey()+"\t"+row.getValue());
    }
}
