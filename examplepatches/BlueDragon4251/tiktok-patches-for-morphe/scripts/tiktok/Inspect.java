// Read-only inspection of Android method signatures for the BlueIT port.
// Run with java -cp morphe-desktop.jar scripts/tiktok/Inspect.java candidate.apk '/ChatListBaseVH;' 'y6'
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.util.*;
import java.util.zip.*;
import java.io.*;
import java.util.regex.*;

class Inspect {
    static Pattern owners, methods;
    static final Map<String,ClassDef> classes = new TreeMap<>();
    static void dump(Method m) {
        var impl = m.getImplementation();
        System.out.println("M "+m+" registers="+(impl==null?0:impl.getRegisterCount())+" flags="+m.getAccessFlags());
        if (impl==null) return;
        int n=0;
        for(var i:impl.getInstructions()){
            if(i instanceof ReferenceInstruction ref && !(ref.getReference() instanceof StringReference)){
                var reg = i instanceof FiveRegisterInstruction a ? "v"+a.getRegisterC()+",v"+a.getRegisterD() :
                    i instanceof OneRegisterInstruction a ? "v"+a.getRegisterA() : "";
                System.out.println("  "+n+" "+i.getOpcode()+" "+reg+" "+ref.getReference());
            }
            n++;
        }
    }
    static void info(ClassDef c) {
        if(c==null)return;
        System.out.println("C "+c.getType()+" extends "+c.getSuperclass()+" "+c.getInterfaces());
        for(var f:c.getFields())System.out.println("F "+f);
        for(var m:c.getMethods())System.out.println("S "+m);
    }
    public static void main(String[] args) throws Exception {
        try(var z=new ZipFile(args[0])){
            for(var e:Collections.list(z.entries())){
                if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
                try(var in=new BufferedInputStream(z.getInputStream(e))){
                    for(var c:DexBackedDexFile.fromInputStream(null,in).getClasses())classes.put(c.getType(),c);
                }
            }
        }
        System.out.println("Classes: "+classes.size());
        if (args.length < 2) throw new IllegalArgumentException("Expected APK, owner pattern and optional method pattern");
        owners=Pattern.compile(args[1]);
        methods=Pattern.compile(args.length>2?args[2]:"^$");
        for(var c:classes.values())if(owners.matcher(c.getType()).find()){
            info(c);
            for(var m:c.getMethods())if(methods.matcher(m.getName()).find())dump(m);
        }
    }
}
