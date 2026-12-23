package dexdiff;

import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.DexFile;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MultiDexContainer;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static dexdiff.Dex.*;

/**
 * Compiled contracts use the clean target, never a hook's own presence, to locate callers.
 *
 * <p>The index holds the classes*.dex at the APK's root alone, the app's own code and all the
 * patcher reads. 14.43.0 added Facebook's Audience Network as assets/audience_network/classes.dex,
 * which its SDK loads for itself at run time: 13 Intent.putExtra and one ClipData.newPlainText
 * call there read as link tracking boundaries the patch had skipped. Every entry still counts in
 * the body comparison, so a change to that dex is caught there.
 */
final class FeatureIndex {
    final Map<String, ClassDef> classes = new LinkedHashMap<>();
    final Map<String, Method> methods = new LinkedHashMap<>();
    final Set<String> duplicates = new HashSet<>();
    final Map<String, Set<String>> texts = new HashMap<>();
    final Map<String, Set<String>> classTexts = new HashMap<>();
    final Map<String, List<FeatureSite>> ownCalls = new LinkedHashMap<>();

    FeatureIndex(File apk) throws Exception {
        MultiDexContainer<? extends DexFile> container = DexFileFactory.loadDexContainer(apk, null);
        for (String entry : container.getDexEntryNames()) if (entry.matches("classes\\d*\\.dex")) for (ClassDef cd : container.getEntry(entry).getDexFile().getClasses()) {
            if (classes.putIfAbsent(cd.getType(), cd) != null) duplicates.add(cd.getType());
            for (Method m : cd.getMethods()) {
                String key = m.toString();
                if (methods.putIfAbsent(key, m) != null) duplicates.add(key);
                Set<String> strings = new HashSet<>();
                if (m.getImplementation() != null) {
                    int at = 0;
                    for (Instruction i : m.getImplementation().getInstructions()) {
                        Reference r = reference(i);
                        if (r instanceof StringReference) strings.add(((StringReference) r).getString());
                        if (!cd.getType().startsWith(OWN) && r instanceof MethodReference && r.toString().startsWith(OWN)) {
                            ownCalls.computeIfAbsent(r.toString(), k -> new ArrayList<>()).add(new FeatureSite(m, at));
                        }
                        at++;
                    }
                }
                texts.put(key, strings);
                classTexts.computeIfAbsent(cd.getType(), k -> new HashSet<>()).addAll(strings);
            }
        }
    }

    List<Method> holding(String text) {
        List<Method> out = new ArrayList<>();
        for (Method m : methods.values()) if (!m.getDefiningClass().startsWith(OWN)
                && texts.get(m.toString()).contains(text)) out.add(m);
        return out;
    }

    List<ClassDef> classesHolding(String text) {
        List<ClassDef> out = new ArrayList<>();
        for (ClassDef cd : classes.values()) if (!cd.getType().startsWith(OWN)
                && classTexts.getOrDefault(cd.getType(), Set.of()).contains(text)) out.add(cd);
        return out;
    }
}
