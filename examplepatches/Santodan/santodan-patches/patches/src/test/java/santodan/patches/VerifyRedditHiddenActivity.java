package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x;
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import java.io.*;
import java.util.*;

/** Applies the hidden activity hooks to Reddit's real classes and checks that they still write as DEX. */
public final class VerifyRedditHiddenActivity {
    public static void main(String[] args) throws Exception {
        Map<String, ClassDef> classes = new HashMap<>();
        for (String path : args) try (InputStream input = new BufferedInputStream(new FileInputStream(path))) {
            for (ClassDef candidate : DexBackedDexFile.fromInputStream(null, input).getClasses())
                if (RedditHiddenActivityPatch.required().contains(candidate.getType()))
                    classes.put(candidate.getType(), candidate);
        }
        RedditHiddenActivityPatch.requireContracts(classes);
        MutableClass posts = new MutableClass(classes.get(RedditHiddenActivityPatch.POSTS));
        MutableClass comments = new MutableClass(classes.get(RedditHiddenActivityPatch.COMMENTS));
        MutableClass factory = new MutableClass(classes.get(RedditHiddenActivityPatch.FACTORY));
        int before = count(posts) + count(comments) + count(factory);
        RedditHiddenActivityPatch.apply(posts, comments, factory);
        int after = count(posts) + count(comments) + count(factory);
        // Four instructions per tab loader and four per place a tab is built.
        if (after != before + 16) throw new AssertionError("Expected 16 new instructions, got " + (after - before));
        try {
            RedditHiddenActivityPatch.apply(posts, comments, factory);
            throw new AssertionError("A second application was accepted");
        } catch (IllegalStateException expected) {
            if (count(posts) + count(comments) + count(factory) != after) throw new AssertionError("Partial second patch");
        }
        DexPool.writeTo(new MemoryDataStore(),
            new ImmutableDexFile(Opcodes.getDefault(), Arrays.asList(posts, comments, factory)));
        verifySettings();
        System.out.println("PASS: Reddit " + RedditHiddenActivityPatch.VERSION + " hidden profile activity hooks");
    }

    /** The category comes from the official patches, so a stand-in with its two methods is used. */
    private static void verifySettings() throws IOException {
        String type = RedditHiddenActivityPatch.FEED_SETTINGS;
        MutableClass category = new MutableClass(new ImmutableClassDef(type, 1, "Ljava/lang/Object;", null, null,
            null, null, Arrays.asList(
                standIn(type, "getSettingsStatus", Collections.emptyList(), "Z", 2, Opcode.RETURN),
                standIn(type, "addPreferences", Collections.singletonList(
                    new ImmutableMethodParameter("Landroid/content/Context;", null, null)), "V", 3,
                    Opcode.RETURN_VOID))));
        var status = RedditHiddenActivityPatch.settingsMethod(category, "getSettingsStatus", "", "Z");
        var preferences = RedditHiddenActivityPatch.settingsMethod(category, "addPreferences",
            "Landroid/content/Context;", "V");
        RedditHiddenActivityPatch.addSetting(status, preferences);
        if (count(category) != 5) throw new AssertionError("Settings switch was not added");
        DexPool.writeTo(new MemoryDataStore(),
            new ImmutableDexFile(Opcodes.getDefault(), Collections.singletonList(category)));
    }

    private static ImmutableMethod standIn(String owner, String name, List<ImmutableMethodParameter> parameters,
                                           String returns, int registers, Opcode end) {
        ImmutableInstruction instruction = end == Opcode.RETURN
            ? new ImmutableInstruction11x(end, 0) : new ImmutableInstruction10x(end);
        return new ImmutableMethod(owner, name, parameters, returns, 1, null, null,
            new ImmutableMethodImplementation(registers, Collections.singletonList(instruction), null, null));
    }

    private static int count(MutableClass owner) {
        int count = 0;
        for (var method : owner.getMethods())
            if (method.getImplementation() != null) count += RedditContentFilterPatch.instructions(method).size();
        return count;
    }
}
