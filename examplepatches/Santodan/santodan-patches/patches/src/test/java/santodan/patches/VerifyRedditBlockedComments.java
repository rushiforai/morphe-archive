package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import java.io.*;
import java.util.*;

/** Applies the blocked comment hooks to Reddit's real classes and checks what the extension reaches by name. */
public final class VerifyRedditBlockedComments {
    private static final String RICH_TEXT = "Lcom/reddit/domain/model/RichTextResponse;";

    public static void main(String[] args) throws Exception {
        Set<String> wanted = new HashSet<>(Arrays.asList(RedditBlockedCommentsPatch.MAPPER,
            RedditBlockedCommentsPatch.LINK_HANDLER, RedditBlockedCommentsPatch.LINK_CLICK,
            RedditBlockedCommentsPatch.COMMENT, RICH_TEXT, "Lltd0;"));
        Map<String, ClassDef> classes = new HashMap<>();
        for (String path : args) try (InputStream input = new BufferedInputStream(new FileInputStream(path))) {
            for (ClassDef candidate : DexBackedDexFile.fromInputStream(null, input).getClasses())
                if (wanted.contains(candidate.getType())) classes.put(candidate.getType(), candidate);
        }
        if (!classes.keySet().equals(wanted)) throw new AssertionError("Missing classes, found " + classes.keySet());

        requireFields(classes.get(RedditBlockedCommentsPatch.COMMENT), "kindWithId", "parentKindWithId",
            "linkKindWithId", "createdUtc", "author", "authorRedditHandle", "authorFlairText", "authorFlairRichText",
            "deletedAccount", "body", "bodyPreview", "rtjson", "commentTombstone", "richEntityAnnotations",
            "removedByCategory", "isDeletedByRedditor", "collapsed");
        requireFields(classes.get(RedditBlockedCommentsPatch.LINK_CLICK), "a");
        requireFields(classes.get("Lltd0;"), "b");
        boolean constructor = false;
        for (var method : classes.get(RICH_TEXT).getMethods())
            constructor |= "<init>".equals(method.getName())
                && method.getParameterTypes().toString().equals("[Ljava/lang/String;]");
        if (!constructor) throw new AssertionError("RichTextResponse(String) is missing");

        MutableClass mapper = new MutableClass(classes.get(RedditBlockedCommentsPatch.MAPPER));
        MutableClass handler = new MutableClass(classes.get(RedditBlockedCommentsPatch.LINK_HANDLER));
        int before = count(mapper) + count(handler);
        RedditBlockedCommentsPatch.hookTaps(handler).run();
        RedditBlockedCommentsPatch.hook(mapper);
        int after = count(mapper) + count(handler);
        // Five for the tap and one per mapper return.
        if (after < before + 8) throw new AssertionError("Expected at least 8 new instructions, got " + (after - before));
        try {
            RedditBlockedCommentsPatch.hook(mapper);
            throw new AssertionError("A second application was accepted");
        } catch (IllegalStateException expected) {
            if (count(mapper) + count(handler) != after) throw new AssertionError("Partial second patch");
        }
        try {
            RedditBlockedCommentsPatch.hookTaps(handler);
            throw new AssertionError("A second tap hook was accepted");
        } catch (IllegalStateException expected) {
            // Nothing is changed until the returned action runs.
        }
        DexPool.writeTo(new MemoryDataStore(),
            new ImmutableDexFile(Opcodes.getDefault(), Arrays.asList(mapper, handler)));
        System.out.println("PASS: Reddit " + RedditBlockedCommentsPatch.VERSION + " blocked comment hooks, "
            + (after - before) + " new instructions");
    }

    private static void requireFields(ClassDef owner, String... names) {
        Set<String> present = new HashSet<>();
        for (var field : owner.getFields()) present.add(field.getName());
        for (String name : names)
            if (!present.contains(name)) throw new AssertionError(owner.getType() + " has no field " + name);
    }

    private static int count(MutableClass owner) {
        int count = 0;
        for (var method : owner.getMethods())
            if (method.getImplementation() != null) count += RedditContentFilterPatch.instructions(method).size();
        return count;
    }
}
