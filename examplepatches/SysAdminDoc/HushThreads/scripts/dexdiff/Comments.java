package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.FeedPage.*;
import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.PostFilters.*;
import static dexdiff.Registers.*;
import static dexdiff.SaveMedia.*;
import static dexdiff.ShareLinks.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Filter comments and the text rules shared with posts. */
final class Comments {
    /**
     * Left out, Filter comments leaves the opened post's reply parser as Threads wrote it: the
     * host calls nothing of the extension.
     */
    static void featureOmittedComments(Map<String, List<Method>> patched) {
        featureHostCalls(patched, COMMENTS + "filter(Ljava/util/List;)Ljava/util/List;", Map.of());
        featureHostCalls(patched, CAPTURE_REPLIES, Map.of());
        featureHostCalls(patched, LEGACY_CAPTURE_REPLIES, Map.of());
    }

    /**
     * The opened post's reply parser: the one static method taking the answer and a function, in any
     * order, that logs as BarcelonaRepliesParser and answers an object.
     */
    static Method featureRepliesParser(Map<String, List<Method>> clean) {
        return featureTarget(clean, m -> AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().startsWith("L")
                && m.getParameterTypes().stream().map(Object::toString).sorted().toList().equals(List.of(REPLIES_RESPONSE, REPLIES_SOURCE))
                && holds(m, "BarcelonaRepliesParser"), "opened post's reply parser");
    }

    /**
     * The loader an answer came to, as the extension reads it off the function the parser is handed:
     * the public object the one class marked NO_RECEIVER, Kotlin's for every function reference, was
     * made on, and only when that's a [PERMALINK_SCREEN].
     */
    static void featureRepliesLoader(Map<String, List<Method>> patched) {
        List<ClassDef> bases = new ArrayList<>();
        for (List<ClassDef> definitions : CLEAN_CLASSES.values()) for (ClassDef c : definitions) {
            for (Field f : c.getStaticFields()) if (f.getName().equals("NO_RECEIVER")) bases.add(c);
        }
        ClassDef base = featureOne(bases, "Kotlin's class for a function reference,");
        String receiver = base.getType() + "->receiver:Ljava/lang/Object;";
        boolean open = false;
        for (Field f : base.getInstanceFields()) if (f.toString().equals(receiver)) open = AccessFlags.PUBLIC.isSet(f.getAccessFlags());
        requireFeature(open && AccessFlags.PUBLIC.isSet(base.getAccessFlags()), receiver + " isn't there for the extension to read");
        String stub = COMMENTS + "repliesLoader(Ljava/lang/Object;)Ljava/lang/Object;";
        List<Instruction> body = instructions(featureMethod(patched, stub));
        List<String> read = body.stream().map(Support::reference).filter(r -> !r.isEmpty()).toList();
        requireFeature(read.equals(List.of(base.getType(), base.getType(), receiver, PERMALINK_SCREEN))
                && body.stream().filter(i -> i.getOpcode() == Opcode.INSTANCE_OF).count() == 2, stub + " reads " + read);
    }

    /**
     * Filter comments hands the reply list the opened post's parser reads to its own filter, once,
     * and the reads it writes into the extension answer Threads' own: the reply's posts, a post
     * inside a reply, the post's text, its caption and, where the extension carries it, the address
     * of its link preview. 458 drops the post's getters, so the last three read the post's data.
     */
    static void featureComments(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        requireFeature(featureConstant(patched, "filterComments", "Z") == 1, "filter comments switch isn't on");
        Method parser = featureRepliesParser(clean);
        featureHostCalls(patched, COMMENTS + "filter(Ljava/util/List;)Ljava/util/List;", Map.of(featureSig(parser), 1));
        // The reads are checked where this build's extension carries them; an older one has none.
        if (patched.containsKey(COMMENTS + "threadItems(Ljava/lang/Object;)Ljava/util/List;")) {
            featureStubCalls(patched, COMMENTS + "threadItems(Ljava/lang/Object;)Ljava/util/List;", THREAD);
            featureStubCalls(patched, COMMENTS + "itemMedia(Ljava/lang/Object;)Ljava/lang/Object;", THREAD_ITEM);
            featureTextStub(patched);
            featureCaptionStub(patched);
            if (patched.containsKey(COMMENTS + "mediaLink(Ljava/lang/Object;)Ljava/lang/String;")) featureLinkStub(patched);
        }
        if (patched.containsKey(CAPTURE_REPLIES)) {
            featureRepliesCapture(patched, parser, CAPTURE_REPLIES);
            featureHostCalls(patched, LEGACY_CAPTURE_REPLIES, Map.of());
        } else if (patched.containsKey(LEGACY_CAPTURE_REPLIES)) {
            featureRepliesCapture(patched, parser, LEGACY_CAPTURE_REPLIES);
        }
    }

    /**
     * Filter feed posts rides the feed filter Hide ads hooks, and matches a feed post through the
     * three reads Filter comments writes: the post's text, its caption and its link preview's
     * address, each answering Threads' own. A repost matches by the post it carries, through Hide
     * reposts' read of it.
     */
    static void featureFeedPosts(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureFeedPage(clean, patched);
        featureRepostedPost(clean, patched, featurePost());
        featureTextStub(patched);
        featureCaptionStub(patched);
        featureLinkStub(patched);
    }

    /**
     * The answer and the loader's function arrive at parser entry; nothing branches back into their
     * capture. The two reads return a thread's kept getId(), and the answer's thread then getId().
     */
    static void featureRepliesCapture(Map<String, List<Method>> patched, Method parser, String capture) {
        featureHostCalls(patched, capture, Map.of(featureSig(parser), 1));
        Method hooked = featureMethod(patched, featureSig(parser));
        FeatureFlow flow = new FeatureFlow(hooked);
        List<Instruction> body = flow.layout.instructions;
        List<String> types = featureParams(hooked);
        int answer = featureParameterRegister(hooked, types.indexOf(REPLIES_RESPONSE));
        int prefix;
        if (capture.equals(CAPTURE_REPLIES)) {
            requireFeature(hooked.getImplementation().getRegisterCount() == parser.getImplementation().getRegisterCount(),
                    "the reply parser's register count changed");
            int source = featureParameterRegister(hooked, types.indexOf(REPLIES_SOURCE));
            prefix = featureObjectPair(capture, body, 0, answer, source, new FeatureFlow(parser), 0);
            featureRepliesLoader(patched);
        } else {
            requireFeature(!body.isEmpty() && body.get(0).getOpcode() == Opcode.INVOKE_STATIC_RANGE && reference(body.get(0)).equals(capture)
                    && Arrays.equals(invokeRegisters(body.get(0)), new int[]{answer}),
                    capture + " isn't the parser's first instruction on the answer's register v" + answer);
            prefix = 1;
        }
        for (int from = 0; from < body.size(); from++) {
            for (int to : flow.normal.get(from)) requireFeature(to >= prefix || to == from + 1,
                    "a branch in " + featureSig(parser) + " lands inside the reply capture");
            for (int to : flow.guarded.get(from)) requireFeature(to >= prefix,
                    "a handler in " + featureSig(parser) + " lands inside the reply capture");
        }
        String threadId = THREAD + "->getId()Ljava/lang/String;";
        boolean hasId = false;
        for (Method m : featureSaveClass(CLEAN_CLASSES, THREAD).getMethods()) {
            if (featureSig(m).equals(threadId)) hasId = true;
        }
        requireFeature(hasId, THREAD + " has no getId()");
        List<String> answerThreads = new ArrayList<>();
        for (Method m : featureSaveClass(CLEAN_CLASSES, REPLIES_RESPONSE).getMethods()) {
            if (m.getParameterTypes().isEmpty() && m.getReturnType().equals(THREAD)) answerThreads.add(featureSig(m));
        }
        requireFeature(answerThreads.size() == 1, "expected one thread getter on " + REPLIES_RESPONSE + ", found " + answerThreads);
        featureStubReads(patched, COMMENTS + "threadId(Ljava/lang/Object;)Ljava/lang/String;", THREAD, List.of(threadId));
        featureStubReads(patched, COMMENTS + "repliesRootId(Ljava/lang/Object;)Ljava/lang/String;", REPLIES_RESPONSE,
                List.of(answerThreads.get(0), threadId));
    }

    /** A post's text: the field of the post's data holding it, and the text's String getter. */
    record PostTextRead(Field field, Method body) {}

    /**
     * The post's text as Filter comments and Save read it: the one public field of the post's data
     * holding a [TEXT_WITH_ENTITIES], then that interface's one no-argument String getter.
     */
    static PostTextRead featurePostTextRead(Map<String, List<ClassDef>> classes) {
        TreeModel post = featurePost();
        List<Field> fields = new ArrayList<>();
        for (Field f : featureSaveClass(classes, post.holder()).getInstanceFields()) {
            if (f.getType().equals(TEXT_WITH_ENTITIES) && AccessFlags.PUBLIC.isSet(f.getAccessFlags())) fields.add(f);
        }
        Field text = featureOne(fields, "the post's text field in " + post.holder() + ",");
        List<Method> bodies = new ArrayList<>();
        for (Method m : featureSaveClass(classes, TEXT_WITH_ENTITIES).getMethods()) {
            if (m.getParameterTypes().isEmpty() && m.getReturnType().equals("Ljava/lang/String;")) bodies.add(m);
        }
        return new PostTextRead(text, featureOne(bodies, "the text's no-argument String getter in " + TEXT_WITH_ENTITIES + ","));
    }

    /** A post's caption: the field of the post's data holding it, and the caption's text getter as a signature. */
    record CaptionTextRead(FieldReference field, String getter) {}

    /**
     * The post's caption as Filter comments and Save read it. 456 had a helper in MediaExtKt doing
     * it, 457 copied it into every caller, and 458 drops the post's getters: the field of the
     * post's data the post answers "caption" with, an interface, then the String getter its Pando
     * models all answer by reading "text".
     */
    static CaptionTextRead featureCaptionTextRead(Map<String, List<ClassDef>> classes) {
        FieldReference field = featureModelField(featurePost(), "caption", null);
        ClassDef caption = featureSaveClass(classes, field.getType());
        requireFeature(AccessFlags.INTERFACE.isSet(caption.getAccessFlags()), "the post holds its caption as " + field.getType() + ", not a caption interface");
        Set<String> getters = new HashSet<>();
        for (Method m : caption.getMethods()) if (m.getParameterTypes().isEmpty() && m.getReturnType().equals("Ljava/lang/String;")) getters.add(m.getName());
        Set<String> texts = new TreeSet<>();
        for (List<ClassDef> found : classes.values()) for (ClassDef cd : found) {
            if (!cd.getInterfaces().contains(caption.getType())) continue;
            for (Method m : cd.getMethods()) if (getters.contains(m.getName()) && featureReadsPandoString(m, "text")) texts.add(m.getName());
        }
        requireFeature(texts.size() == 1, "expected one \"text\" getter on " + caption.getType() + "'s Pando models, found " + texts);
        return new CaptionTextRead(field, caption.getType() + "->" + texts.iterator().next() + "()Ljava/lang/String;");
    }

    /** The caption read the patch writes in, as [featureCaptionTextRead] finds it. */
    static void featureCaptionStub(Map<String, List<Method>> patched) {
        String signature = COMMENTS + "mediaCaption(Ljava/lang/Object;)Ljava/lang/String;";
        CaptionTextRead caption = featureCaptionTextRead(CLEAN_CLASSES);
        List<Instruction> stub = instructions(featureMethod(patched, signature));
        int at = featureCommentsRead(stub, signature, featurePost(), caption.field());
        featureCommentsCall(stub, at, signature, Opcode.INVOKE_INTERFACE, caption.getter());
    }

    /**
     * The link preview read the patch writes in: the field of the post's data the post answers
     * "text_post_app_info" with, its one no-argument link preview getter, then the preview's kept
     * getUrl().
     */
    static void featureLinkStub(Map<String, List<Method>> patched) {
        String signature = COMMENTS + "mediaLink(Ljava/lang/Object;)Ljava/lang/String;";
        TreeModel post = featurePost();
        FieldReference info = featureModelField(post, "text_post_app_info", null);
        ClassDef infoClass = featureSaveClass(CLEAN_CLASSES, info.getType());
        List<Method> previews = new ArrayList<>();
        for (Method m : infoClass.getMethods()) if (m.getParameterTypes().isEmpty() && m.getReturnType().equals(LINK_PREVIEW)
                && !AccessFlags.STATIC.isSet(m.getAccessFlags())) previews.add(m);
        Method preview = featureOne(previews, "the info's no-argument link preview getter in " + info.getType() + ",");
        Opcode invoke = AccessFlags.INTERFACE.isSet(infoClass.getAccessFlags()) ? Opcode.INVOKE_INTERFACE : Opcode.INVOKE_VIRTUAL;
        List<Instruction> stub = instructions(featureMethod(patched, signature));
        int at = featureCommentsRead(stub, signature, post, info);
        featureCommentsCall(stub, at, signature, invoke, featureSig(preview));
        requireFeature(at + 3 < stub.size() && stub.get(at + 2).getOpcode() == Opcode.IF_EQZ
                && registerA(stub.get(at + 2)) == registerA(stub.get(at + 1)), signature + " doesn't check the link preview it read");
        featureCommentsCall(stub, at + 3, signature, Opcode.INVOKE_INTERFACE, LINK_PREVIEW + "->getUrl()Ljava/lang/String;");
    }

    /**
     * Where [stub] has read [field] off a post, as the patch writes it: the argument cast to the
     * post's model, the model's data off it, then [field] off the data into the same register, which
     * a null check guards. Answers the index after that check.
     */
    static int featureCommentsRead(List<Instruction> stub, String signature, TreeModel post, FieldReference field) {
        for (int n = 0; n + 3 < stub.size(); n++) {
            Instruction cast = stub.get(n), data = stub.get(n + 1), read = stub.get(n + 2), check = stub.get(n + 3);
            if (cast.getOpcode() != Opcode.CHECK_CAST || !reference(cast).equals(post.type())) continue;
            if (data.getOpcode() != Opcode.IGET_OBJECT || !reference(data).equals(post.data().toString())
                    || ((TwoRegisterInstruction) data).getRegisterB() != registerA(cast)) continue;
            if (read.getOpcode() != Opcode.IGET_OBJECT || !reference(read).equals(field.toString())
                    || ((TwoRegisterInstruction) read).getRegisterB() != registerA(data)) continue;
            if (check.getOpcode() == Opcode.IF_EQZ && registerA(check) == registerA(read)) return n + 4;
        }
        throw new IllegalArgumentException(signature + " doesn't read " + post.data() + " then " + field + " off its post");
    }

    /** Whether [stub] calls [called] with [opcode] at [at], on the register the read before it left, and keeps the answer. */
    static void featureCommentsCall(List<Instruction> stub, int at, String signature, Opcode opcode, String called) {
        int held = at >= 2 ? registerA(stub.get(at - 1)) : -1;
        requireFeature(at + 1 < stub.size() && stub.get(at).getOpcode() == opcode && reference(stub.get(at)).equals(called)
                && Arrays.equals(invokeRegisters(stub.get(at)), new int[]{held}) && stub.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT,
                signature + " doesn't call " + called + " on what it read");
    }
}
