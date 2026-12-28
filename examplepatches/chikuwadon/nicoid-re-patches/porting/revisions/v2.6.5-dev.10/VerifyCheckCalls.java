import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import java.io.BufferedInputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.zip.ZipFile;

public final class VerifyCheckCalls {
    public static void main(String[] args) throws Exception {
        var definitions=new HashSet<String>();
        var calls=new HashMap<String,Integer>();
        var refs=new HashSet<String>();
        final String factory="Le/e/a/ExpressiveControl264;->check(Landroid/content/Context;)Landroid/widget/CheckBox;";
        final String official="Le/e/a/RankingMaterialCheck44;->create(Landroid/content/Context;)Landroid/widget/CheckBox;";
        final String material="Lnicoid/re/materialcheckbox/isolated/com/google/android/material/checkbox/MaterialCheckBox;";
        final String reflection="Le/e/a/RankingMaterialCheck44$Api;";
        boolean materialName=false, reflectionCall=false, ctorCall=false;
        try(var zip=new ZipFile(args[0])) {
            for(var e:java.util.Collections.list(zip.entries())) {
                if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
                try(var in=new BufferedInputStream(zip.getInputStream(e))) {
                    var dex=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),in);
                    for(var c:dex.getClasses()) {
                        for(var m:c.getMethods()) {
                            definitions.add(m.toString());
                            if(m.getImplementation()==null)continue;
                            for(var i:m.getImplementation().getInstructions()) {
                                if(!(i instanceof ReferenceInstruction r))continue;
                                if(c.getType().equals(reflection) && r.getReference() instanceof StringReference str &&
                                   str.getString().equals("nicoid.re.materialcheckbox.isolated.com.google.android.material.checkbox.MaterialCheckBox")) materialName=true;
                                if(!(r.getReference() instanceof MethodReference ref))continue;
                                String target=ref.toString();
                                if(target.equals(factory))calls.merge(c.getType(),1,Integer::sum);
                                if(m.toString().equals(factory)&&target.equals(official))refs.add(target);
                                if(c.getType().equals(reflection)&&target.equals("Ljava/lang/Class;->getConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;")) reflectionCall=true;
                                if(m.toString().equals(official)&&target.equals("Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;")) ctorCall=true;
                            }
                        }
                    }
                }
            }
        }
        if(calls.getOrDefault("Le/e/a/CreatorPage;",0)!=2||
           calls.getOrDefault("Le/e/a/VideoDetails$SeriesPage;",0)!=2||
           calls.getOrDefault("Le/e/a/AmbientSettings$Editor;",0)<1||
           !materialName||!reflectionCall||!ctorCall||!definitions.contains(material+"-><init>(Landroid/content/Context;)V")||!definitions.contains(factory)||!definitions.containsAll(refs))
            throw new IllegalStateException("unresolved Material checkbox entry "+calls+" "+refs+" "+materialName+"/"+reflectionCall+"/"+ctorCall);
        System.out.println("PASS: four new applied call sites, prior ambient caller, Material reflective constructor definition and call wiring: "+calls);
    }
}
