package santodan.patches;

import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import java.io.*;
import java.net.URI;
import java.util.*;
import java.util.logging.Logger;
import java.util.zip.*;
import kotlin.Unit;

/** Fills comments Reddit shows as deleted with their logged-out view, marked as from a user who blocked you. */
public final class RedditBlockedCommentsPatch {
    public static final String NAME = "Reddit - Show comments from users who blocked you";
    static final String PACKAGE = "com.reddit.frontpage";
    static final String VERSION = "2026.52.0";
    static final String MAPPER = "Lcom/reddit/data/model/graphql/GqlCommentToCommentDomainModelMapper;";
    static final String COMMENT = "Lcom/reddit/domain/model/Comment;";
    static final Set<String> METHODS = Set.of("mapToDomainModels", "mapToDomainModelsWithPostInfo");
    static final String EXTENSION = "Lsoftware/santodan/extension/redditblocked/RedditBlockedComments;";
    static final String LINK_HANDLER = "Lcom/reddit/comments/events/handler/y;";
    static final String LINK_CLICK = "Lvt10;";
    private static final Logger LOG = Logger.getLogger("app.morphe.patches.santodan");

    private RedditBlockedCommentsPatch() {}

    private static BytecodePatch patch;

    public static synchronized BytecodePatch getRedditBlockedCommentsPatch() {
        if (patch != null) return patch;
        patch = PatchKt.bytecodePatch(NAME,
            "Experimental. When a comment looks deleted, it is looked up again as a logged-out visitor. If it is still there, "
                + "its author and text are shown with a \"Blocked you\" label, "
                + "either right away or after tapping a button (a setting). You still cannot reply to that user. "
                + "Loads them from reddit.com without your login, using the public embed page or a hidden browser. "
                + "Controlled by Morphe > Feed (Layout before Morphe Patches 2.6.0).",
            false, builder -> {
                builder.compatibleWith(new Compatibility(PACKAGE, "Reddit", null, ApkFileType.APK, null, null,
                    List.of(new AppTarget(VERSION, null, false, null, null)), app.morphe.patcher.patch.FormFactor.MOBILE, false));
                builder.extendWith(RedditBlockedCommentsPatch::extensionStream);
                builder.execute(context -> {
                    if (!PACKAGE.equals(context.getPackageMetadata().getPackageName())
                        || !VERSION.equals(context.getPackageMetadata().getVersionName()))
                        throw unsupported("Expected " + PACKAGE + " " + VERSION);
                    MutableClass category = context.mutableClassDefByOrNull(RedditHiddenActivityPatch.FEED_SETTINGS);
                    if (category == null)
                        category = context.mutableClassDefByOrNull(RedditHiddenActivityPatch.LAYOUT_SETTINGS);
                    if (category == null) throw unsupported("Morphe settings are missing; include the official Reddit patches");
                    MutableMethod status =
                        RedditHiddenActivityPatch.settingsMethod(category, "getSettingsStatus", "", "Z");
                    MutableMethod preferences = RedditHiddenActivityPatch.settingsMethod(category, "addPreferences",
                        "Landroid/content/Context;", "V");
                    // Both are validated before either is changed.
                    Runnable taps = hookTaps(context.mutableClassDefBy(LINK_HANDLER));
                    hook(context.mutableClassDefBy(MAPPER));
                    taps.run();
                    RedditHiddenActivityPatch.addSetting(status, preferences, EXTENSION);
                    LOG.info("SantoDan: Reddit comments hidden by a block are now looked up logged out.");
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
        return patch;
    }

    static void hook(MutableClass owner) {
        // Validate every mapper before changing any.
        Map<MutableMethod, List<int[]>> targets = new LinkedHashMap<>();
        Set<String> names = new HashSet<>();
        MutableMethod deleted = null;
        List<int[]> deletedReturns = null;
        for (MutableMethod method : owner.getMethods()) {
            boolean isDeleted = "mapDeletedFragment".equals(method.getName());
            if (!isDeleted && !METHODS.contains(method.getName())) continue;
            if (!(isDeleted ? COMMENT : "Ljava/util/List;").equals(method.getReturnType()) || method.getImplementation() == null
                || !names.add(method.getName())) throw unsupported("Comment list mapper changed: " + method.getName());
            List<int[]> returns = new ArrayList<>();
            int index = 0;
            for (Instruction instruction : method.getImplementation().getInstructions()) {
                Object reference = instruction instanceof ReferenceInstruction
                    ? ((ReferenceInstruction) instruction).getReference() : null;
                if (reference != null && reference.toString().startsWith(EXTENSION))
                    throw unsupported("Already applied");
                if (instruction.getOpcode() == Opcode.RETURN_OBJECT)
                    returns.add(new int[] {index, ((OneRegisterInstruction) instruction).getRegisterA()});
                index++;
            }
            if (returns.isEmpty()) throw unsupported("No return in " + method.getName());
            if (!isDeleted) targets.put(method, returns);
            else {
                deleted = method;
                deletedReturns = returns;
            }
        }
        if (targets.size() != METHODS.size() || deleted == null) throw unsupported("Comment mappers not found");

        ImmutableMethodReference reveal =
            new ImmutableMethodReference(EXTENSION, "reveal", List.of("Ljava/util/List;"), "V");
        targets.forEach((method, returns) -> beforeReturns(method, returns, reveal));
        beforeReturns(deleted, deletedReturns,
            new ImmutableMethodReference(EXTENSION, "placeholder", List.of("Ljava/lang/Object;"), "V"));
    }

    /**
     * Lets the extension take a tap on its own button before Reddit opens it as a link. Returns the change, so
     * the caller can validate everything first.
     */
    static Runnable hookTaps(MutableClass owner) {
        MutableMethod handler = null;
        for (MutableMethod method : owner.getMethods())
            if ("a".equals(method.getName()) && method.getParameterTypes().toString()
                .equals("[Lx3a;, Lkotlin/jvm/functions/Function1;, Lr7d;]") && method.getImplementation() != null)
                handler = method;
        if (handler == null) throw unsupported("Comment link handler not found");

        List<Instruction> instructions = new ArrayList<>();
        handler.getImplementation().getInstructions().forEach(instructions::add);
        // Here v0 is the event and v4 the context, just after the context was found to be present.
        int at = -1;
        boolean context = false;
        for (int i = 0; i < instructions.size() && at < 0; i++) {
            Instruction instruction = instructions.get(i);
            String reference = instruction instanceof ReferenceInstruction
                ? ((ReferenceInstruction) instruction).getReference().toString() : "";
            if (reference.startsWith(EXTENSION)) throw unsupported("Already applied");
            if (instruction.getOpcode() == Opcode.CHECK_CAST && "Landroid/content/Context;".equals(reference)
                && ((OneRegisterInstruction) instruction).getRegisterA() == 4) context = true;
            if (instruction.getOpcode() == Opcode.INSTANCE_OF && LINK_CLICK.equals(reference)) {
                TwoRegisterInstruction test = (TwoRegisterInstruction) instruction;
                if (!context || test.getRegisterA() != 2 || test.getRegisterB() != 0) break;
                at = i;
            }
        }
        if (at < 0) throw unsupported("Comment link handler changed");

        int index = at;
        ReferenceInstruction test = (ReferenceInstruction) instructions.get(at);
        TypeReference type = (TypeReference) test.getReference();
        MutableMethod method = handler;
        return () -> {
            MutableMethodImplementation code = method.getImplementation();
            // Replace and re-add, because the test is a jump target.
            code.replaceInstruction(index, new BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 4, 0, 0, 0,
                new ImmutableMethodReference(EXTENSION, "open",
                    List.of("Ljava/lang/Object;", "Ljava/lang/Object;"), "Z")));
            code.addInstruction(index + 1, new BuilderInstruction11x(Opcode.MOVE_RESULT, 2));
            code.addInstruction(index + 2, new BuilderInstruction10x(Opcode.NOP));
            code.addInstruction(index + 3, new BuilderInstruction21c(Opcode.SGET_OBJECT, 0,
                new ImmutableFieldReference("Lkotlin/Unit;", "a", "Lkotlin/Unit;")));
            code.addInstruction(index + 4, new BuilderInstruction11x(Opcode.RETURN_OBJECT, 0));
            code.addInstruction(index + 5, new BuilderInstruction22c(Opcode.INSTANCE_OF, 2, 0, type));
            code.replaceInstruction(index + 2,
                new BuilderInstruction21t(Opcode.IF_EQZ, 2, code.newLabelForIndex(index + 5)));
        };
    }

    /** Passes the returned value to the extension. */
    private static void beforeReturns(MutableMethod method, List<int[]> returns, ImmutableMethodReference call) {
        for (int i = returns.size() - 1; i >= 0; i--) {
            int index = returns.get(i)[0], register = returns.get(i)[1];
            // Replace the return and re-add it, so a jump to the return also runs the call.
            method.getImplementation().replaceInstruction(index,
                new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, register, 1, call));
            method.getImplementation().addInstruction(index + 1,
                new BuilderInstruction11x(Opcode.RETURN_OBJECT, register));
        }
    }
    private static IllegalStateException unsupported(String reason) {
        return new IllegalStateException("Unsupported Reddit bytecode: " + reason + ". Nothing was changed. Use Reddit " + VERSION + ".");
    }

    static InputStream extensionStream() {
        String path = "extensions/reddit-blocked.mpe";
        InputStream resource = RedditBlockedCommentsPatch.class.getClassLoader().getResourceAsStream(path);
        if (resource != null) return resource;
        try {
            URI source = RedditBlockedCommentsPatch.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            try (ZipFile zip = new ZipFile(new File(source))) {
                ZipEntry entry = zip.getEntry(path);
                if (entry == null) throw new FileNotFoundException(path);
                try (InputStream input = zip.getInputStream(entry)) {
                    // readAllBytes is missing when the patcher runs on older Android.
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    for (int count; (count = input.read(buffer)) >= 0; ) output.write(buffer, 0, count);
                    return new ByteArrayInputStream(output.toByteArray());
                }
            }
        } catch (Exception error) {
            throw new IllegalStateException("Cannot load bundled Reddit blocked-comments extension", error);
        }
    }
}
