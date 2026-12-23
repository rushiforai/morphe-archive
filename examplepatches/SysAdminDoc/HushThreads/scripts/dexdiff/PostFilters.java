package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static dexdiff.Comments.*;
import static dexdiff.FeedPage.*;
import static dexdiff.Names.*;
import static dexdiff.Registers.*;
import static dexdiff.SaveMedia.*;
import static dexdiff.ShareLinks.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Reposts and AI-labeled posts. */
final class PostFilters {
    /** Hide reposts' two reads of a feed post, as the extension declares them. */
    static final String REPOSTED_POST = ADS + "repostedPost(Ljava/lang/Object;)Ljava/lang/Object;";
    static final String POST_AUTHOR = ADS + "postAuthor(Ljava/lang/Object;)Ljava/lang/String;";

    /**
     * Hide reposts rides the feed filter Hide ads hooks, and its two reads answer Threads' own: the
     * post's reposted post, through the field of the post's data it answers "text_post_app_info"
     * with, that info's share info getter and the share info's reposted post getter, both called on
     * interfaces and each checked for null; and the post's author's username, as the post link hook
     * reads it.
     */
    static void featureReposts(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureFeedPage(clean, patched);
        TreeModel post = featurePost();
        featureRepostedPost(clean, patched, post);
        FeaturePostReads reads = featurePostReads();
        List<Instruction> author = instructions(featureMethod(patched, POST_AUTHOR));
        int at = featureCommentsRead(author, POST_AUTHOR, post, reads.author());
        int held = registerA(author.get(at - 1));
        requireFeature(at + 2 < author.size() && featureReadsInto(author, at, held, held, reads.user().reads(reads.username()))
                && author.get(at + 2).getOpcode() == Opcode.RETURN_OBJECT && registerA(author.get(at + 2)) == held,
                POST_AUTHOR + " doesn't read " + reads.user().reads(reads.username()) + " off the post's author");
    }

    /** The read of a post's reposted post, which Hide reposts, Hide AI-labeled posts and Filter feed posts share. */
    static void featureRepostedPost(Map<String, List<Method>> clean, Map<String, List<Method>> patched, TreeModel post) {
        FieldReference info = featureModelField(post, "text_post_app_info", null);
        List<Instruction> reposted = instructions(featureMethod(patched, REPOSTED_POST));
        int at = featureCommentsRead(reposted, REPOSTED_POST, post, info);
        requireFeature(at + 6 < reposted.size() && reposted.get(at).getOpcode() == Opcode.INVOKE_INTERFACE
                && reposted.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && reposted.get(at + 2).getOpcode() == Opcode.IF_EQZ
                && reposted.get(at + 3).getOpcode() == Opcode.INVOKE_INTERFACE && reposted.get(at + 4).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                && reposted.get(at + 5).getOpcode() == Opcode.RETURN_OBJECT, REPOSTED_POST + " doesn't read the share info, then its reposted post");
        MethodReference shareInfo = (MethodReference) ((ReferenceInstruction) reposted.get(at)).getReference();
        MethodReference original = (MethodReference) ((ReferenceInstruction) reposted.get(at + 3)).getReference();
        requireFeature(shareInfo.getDefiningClass().equals(info.getType()) && shareInfo.getParameterTypes().isEmpty()
                && original.getDefiningClass().equals(shareInfo.getReturnType()) && original.getParameterTypes().isEmpty()
                && original.getReturnType().equals(post.type()), REPOSTED_POST + " calls " + shareInfo + " then " + original
                + ", not the share info of " + info.getType() + " then a post");
        for (MethodReference getter : List.of(shareInfo, original)) {
            ClassDef owner = featureSaveClass(CLEAN_CLASSES, getter.getDefiningClass());
            requireFeature(AccessFlags.INTERFACE.isSet(owner.getAccessFlags()) && clean.containsKey(featureSig(getter)),
                    getter + ", which " + REPOSTED_POST + " calls, isn't an interface method of the app");
        }
    }

    /** Hide AI-labeled posts' two reads of a post, as the extension declares them, and the label's key they're found by. */
    static final String AI_LABEL_TEXT = ADS + "aiLabelText(Ljava/lang/Object;)Ljava/lang/String;";
    static final String AI_DETECTION = ADS + "aiDetectionMethod(Ljava/lang/Object;)Ljava/lang/String;";
    static final String AI_LABEL_SHOWS = "should_read_attribution_label";

    /**
     * Hide AI-labeled posts rides the feed filter Hide ads hooks, asks for the reposted post the way
     * Hide reposts does, and its two reads answer Threads' own. The label's text comes off the field
     * the post answers "ai_label_info" with, only once the label's Boolean says it shows: the getter
     * Threads' own writer of the label calls last before it names that Boolean, and the text is the
     * getter the writer calls first. The detection comes off the field for "gen_ai_detection_method",
     * whose class has one String to answer.
     */
    static void featureAiLabels(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureFeedPage(clean, patched);
        TreeModel post = featurePost();
        featureRepostedPost(clean, patched, post);
        FieldReference label = featureModelField(post, "ai_label_info", null);
        List<Method> writers = new ArrayList<>();
        for (Method m : featureHolders(clean, AI_LABEL_SHOWS)) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals("V") && featureParams(m).size() == 2
                    && Collections.frequency(featureParams(m), label.getType()) == 1) writers.add(m);
        }
        List<Instruction> writer = instructions(featureOne(writers, "writer of a post's AI label " + label.getType()));
        List<MethodReference> before = new ArrayList<>();
        for (Instruction i : writer) {
            if (AI_LABEL_SHOWS.equals(reference(i))) break;
            if (i.getOpcode() != Opcode.INVOKE_INTERFACE) continue;
            MethodReference called = (MethodReference) ((ReferenceInstruction) i).getReference();
            if (called.getDefiningClass().equals(label.getType()) && called.getParameterTypes().isEmpty()) before.add(called);
        }
        requireFeature(before.size() > 1 && before.get(0).getReturnType().equals("Ljava/lang/String;")
                && before.get(before.size() - 1).getReturnType().equals("Ljava/lang/Boolean;"),
                "the writer of a post's AI label reads " + before + " before " + AI_LABEL_SHOWS);
        String text = before.get(0).toString(), shows = before.get(before.size() - 1).toString();

        List<Instruction> body = instructions(featureMethod(patched, AI_LABEL_TEXT));
        int at = featureCommentsRead(body, AI_LABEL_TEXT, post, label);
        int held = registerA(body.get(at - 1));
        featureCommentsCall(body, at, AI_LABEL_TEXT, Opcode.INVOKE_INTERFACE, shows);
        requireFeature(at + 8 < body.size() && body.get(at + 2).getOpcode() == Opcode.IF_EQZ
                && registerA(body.get(at + 1)) != held && registerA(body.get(at + 2)) == registerA(body.get(at + 1))
                && body.get(at + 3).getOpcode() == Opcode.INVOKE_VIRTUAL
                && reference(body.get(at + 3)).equals("Ljava/lang/Boolean;->booleanValue()Z")
                && Arrays.equals(invokeRegisters(body.get(at + 3)), new int[]{registerA(body.get(at + 1))})
                && body.get(at + 4).getOpcode() == Opcode.MOVE_RESULT && body.get(at + 5).getOpcode() == Opcode.IF_EQZ
                && registerA(body.get(at + 5)) == registerA(body.get(at + 4)) && registerA(body.get(at + 4)) != held,
                AI_LABEL_TEXT + " doesn't ask whether the label shows first");
        requireFeature(at + 8 < body.size() && body.get(at + 6).getOpcode() == Opcode.INVOKE_INTERFACE
                && reference(body.get(at + 6)).equals(text) && Arrays.equals(invokeRegisters(body.get(at + 6)), new int[]{held})
                && body.get(at + 7).getOpcode() == Opcode.MOVE_RESULT_OBJECT && body.get(at + 8).getOpcode() == Opcode.RETURN_OBJECT
                && registerA(body.get(at + 7)) == registerA(body.get(at + 8)), AI_LABEL_TEXT + " doesn't answer " + text);

        FieldReference detection = featureModelField(post, "gen_ai_detection_method", null);
        List<Method> names = new ArrayList<>();
        for (Method m : featureSaveClass(CLEAN_CLASSES, detection.getType()).getMethods()) {
            if (m.getReturnType().equals("Ljava/lang/String;") && featureParams(m).isEmpty()) names.add(m);
        }
        Method name = featureOne(names, "String of a post's AI detection " + detection.getType());
        List<Instruction> found = instructions(featureMethod(patched, AI_DETECTION));
        at = featureCommentsRead(found, AI_DETECTION, post, detection);
        featureCommentsCall(found, at, AI_DETECTION, Opcode.INVOKE_INTERFACE, featureSig(name));
        requireFeature(at + 2 < found.size() && found.get(at + 2).getOpcode() == Opcode.RETURN_OBJECT
                && registerA(found.get(at + 2)) == registerA(found.get(at + 1)), AI_DETECTION + " doesn't answer the name it read");
    }
}
