package santodan.patches;

import app.morphe.patcher.patch.BytecodePatchContext;
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import kotlin.Unit;

/**
 * Applies the Reddit filter and home-flair hooks to whatever build {@link RedditResolver} recognized.
 * All hooks are first applied to copies, so an unexpected method shape stops the patch before the
 * application is changed.
 */
final class RedditAnyVersion {
    static final String NATIVE_NAMES = "Lsoftware/santodan/extension/redditfilter/NativeNames;";
    private static final String OBJECT = "Ljava/lang/Object;";

    private RedditAnyVersion() {}

    static void patchHomeFlairs(BytecodePatchContext context) {
        requirePackage(context);
        List<ClassDef> classes = classes(context);
        RedditNames names = RedditResolver.resolveHomeFlairs(classes);
        apply(context, target -> applyHomeFlairs(names, target));
    }

    /** Runs after the home-flair patch it depends on. */
    static void patchContentFilters(BytecodePatchContext context) {
        requirePackage(context);
        List<ClassDef> classes = classes(context);
        RedditNames names = RedditResolver.resolveAll(classes);
        apply(context, target -> applyContentFilters(names, target));
    }

    private static void requirePackage(BytecodePatchContext context) {
        if (!RedditContentFilterPatch.PACKAGE.equals(context.getPackageMetadata().getPackageName()))
            throw new RedditResolver.UnresolvedException("package " + RedditContentFilterPatch.PACKAGE);
    }

    private static List<ClassDef> classes(BytecodePatchContext context) {
        List<ClassDef> result = new ArrayList<>();
        context.classDefForEach(type -> { result.add(type); return Unit.INSTANCE; });
        return result;
    }

    private static void apply(BytecodePatchContext context, Consumer<Function<String, MutableClass>> hooks) {
        rehearse(context::classDefByOrNull, hooks);
        hooks.accept(context::mutableClassDefByOrNull);
    }

    /** Applies the hooks to private copies of the classes. */
    static Map<String, MutableClass> rehearse(Function<String, ClassDef> input, Consumer<Function<String, MutableClass>> hooks) {
        Map<String, MutableClass> copies = new LinkedHashMap<>();
        try {
            hooks.accept(type -> copies.computeIfAbsent(type, key -> {
                ClassDef original = input.apply(key);
                return original == null ? null : new MutableClass(original);
            }));
        } catch (RedditResolver.UnresolvedException error) {
            throw error;
        } catch (RuntimeException error) {
            if (String.valueOf(error.getMessage()).contains("not both")) throw error;
            String reason = String.valueOf(error.getMessage()).replace("Unsupported Reddit bytecode: ", "").split("\\. No fallback")[0];
            throw new RedditResolver.UnresolvedException("a safe hook position (" + reason + ")");
        }
        return copies;
    }

    static void applyHomeFlairs(RedditNames names, Function<String, MutableClass> classes) {
        requireUnhooked(classes.apply(RedditContentFilterPatch.LINK));
        registerInstance(hook(names, classes, RedditResolver.LINK_CONSTRUCTOR), "rememberLink");
        registerInstance(hook(names, classes, RedditResolver.POST_SOURCE), "rememberPostByIdSource");
        registerInstance(hook(names, classes, RedditResolver.LINK_SOURCE), "rememberPostByIdSource");
        registerInstance(hook(names, classes, RedditResolver.REPOSITORY), "rememberLinkRepository");
        for (MutableMethod mapper : hooks(names, classes, RedditResolver.FEED_LINK_MAPPERS))
            RedditContentFilterPatch.hookFeedLinkMapper(mapper);
        RedditContentFilterPatch.hookFeedElementProcessor(hook(names, classes, RedditResolver.FEED_ELEMENTS));

        MutableClass settings = classes.apply(RedditShowHomeFlairsPatch.FEED);
        if (settings == null) settings = classes.apply(RedditShowHomeFlairsPatch.LAYOUT);
        requireMorphe(settings, "Feed or Layout category");
        RedditShowHomeFlairsPatch.hookSettings(settings);
        RedditShowHomeFlairsPatch.hookFeedSections(hook(names, classes, RedditResolver.FEED_SECTIONS),
            names.type(RedditContentFilterPatch.FEED_POST_SECTION));
        writeNames(names, classes);
    }

    /** Both variants install the same hooks, so running them together would process everything twice. */
    static void requireUnhooked(ClassDef link) {
        for (Method method : link.getMethods()) for (Instruction instruction : RedditDexModel.instructions(method)) {
            MethodReference call = RedditDexModel.call(instruction);
            if (call != null && RedditContentFilterPatch.EXTENSION.equals(call.getDefiningClass()))
                throw new IllegalStateException("The Reddit home flairs are already installed. Select either the "
                    + "version-specific or the any-version Reddit patches, not both.");
        }
    }

    static void applyContentFilters(RedditNames names, Function<String, MutableClass> classes) {
        RedditContentFilterPatch.hookChildrenGetter(hook(names, classes, RedditResolver.LISTING_GETTER));
        registerInstance(hook(names, classes, RedditResolver.SUBREDDIT_CONSTRUCTOR), "rememberSubreddit");
        registerInstance(hook(names, classes, RedditResolver.FLAIR_SOURCE), "rememberFlairSource");
        registerInstance(hook(names, classes, RedditResolver.SUBREDDIT_SOURCE), "rememberSubredditSource");
        MutableMethod header = hook(names, classes, RedditResolver.HEADER);
        header.getImplementation().addInstruction(0, helper("prepareSubredditFlairs", firstRegister(header), 2, "V"));
        MutableMethod screen = hook(names, classes, RedditResolver.SCREEN);
        // The exact-version hook assumes the parameter is out of reach of a short instruction.
        if (firstRegister(screen) > 15) RedditContentFilterPatch.hookSubredditFeedLambda(screen);
        else screen.getImplementation().addInstruction(0, helper("rememberSubredditScreen", firstRegister(screen), 1, "V"));
        RedditContentFilterPatch.hookFlairRow(hook(names, classes, RedditResolver.FLAIR_ROW));
        RedditContentFilterPatch.hookFlairChip(hook(names, classes, RedditResolver.FLAIR_CHIP),
            names.type("Lpkk;") + "->" + names.member("Lpkk;", "l") + ":" + names.type("Lpkk;"),
            names.type(RedditContentFilterPatch.CHIP_CLICK), names.type(RedditContentFilterPatch.CHIP_PALETTE));
        RedditContentFilterPatch.hookFilterChipLambda(hook(names, classes, RedditResolver.CHIP_LAMBDA),
            names.type(RedditContentFilterPatch.CLICKABLE) + "->" + names.member(RedditContentFilterPatch.CLICKABLE, "a") + "(",
            names.type(RedditContentFilterPatch.MODIFIER));
        RedditContentFilterPatch.hookFeedSectionFilter(hook(names, classes, RedditResolver.FEED_SECTIONS));
        registerInstance(hook(names, classes, RedditResolver.POST_CELL), "traceFeedPostCell");
        MutableMethod home = hook(names, classes, RedditResolver.HOME_MAPPER);
        requireLocal(home);
        RedditContentFilterPatch.hookHomePostMapper(home);
        RedditContentFilterPatch.hookClassicPostMapper(hook(names, classes, RedditResolver.CLASSIC_MAPPER));
        for (MutableMethod renderer : hooks(names, classes, RedditResolver.CLASSIC_COMPOSABLES)) {
            requireLocal(renderer);
            RedditContentFilterPatch.hookClassicPostComposable(renderer);
        }
        MutableClass settings = classes.apply(RedditContentFilterPatch.SETTINGS);
        requireMorphe(settings, "settings screen");
        RedditContentFilterPatch.hookSettings(RedditContentFilterPatch.uniqueMethod(settings, "initialize", "V"));
        writeNames(names, classes);
    }

    private static void requireMorphe(MutableClass settings, String part) {
        if (settings == null) throw new RedditResolver.UnresolvedException("Morphe's Reddit " + part
            + "; also enable an official Reddit patch that adds the Morphe settings menu");
    }

    private static MutableMethod hook(RedditNames names, Function<String, MutableClass> classes, String role) {
        List<MutableMethod> result = hooks(names, classes, role);
        if (result.size() != 1) throw new RedditResolver.UnresolvedException("one " + role + " hook");
        return result.get(0);
    }

    private static List<MutableMethod> hooks(RedditNames names, Function<String, MutableClass> classes, String role) {
        List<MutableMethod> result = new ArrayList<>();
        for (String key : names.hooks(role)) {
            MutableClass owner = classes.apply(key.substring(0, key.indexOf("->")));
            MutableMethod match = null;
            if (owner != null) for (MutableMethod method : owner.getMethods())
                if (RedditDexModel.key(method).equals(key)) match = method;
            if (match == null || match.getImplementation() == null) throw new RedditResolver.UnresolvedException(role + " method");
            result.add(match);
        }
        return result;
    }

    /** Register of the receiver, or of the first parameter of a static method. */
    static int firstRegister(Method method) {
        return method.getImplementation().getRegisterCount() - RedditDexModel.words(RedditDexModel.parameters(method))
            - (RedditDexModel.isStatic(method) ? 0 : 1);
    }

    private static void requireLocal(MutableMethod method) {
        // These hooks use v0 for their decision before any original instruction runs.
        if (firstRegister(method) < 1) throw new RedditResolver.UnresolvedException("a free register in " + method.getName());
    }

    /** Passes the finished object to the extension on every normal constructor exit. */
    static void registerInstance(MutableMethod constructor, String helper) {
        int instance = firstRegister(constructor);
        List<Instruction> code = RedditContentFilterPatch.instructions(constructor);
        List<Integer> returns = new ArrayList<>();
        for (int i = 0; i < code.size(); i++) {
            Instruction instruction = code.get(i);
            if (instruction.getOpcode() == Opcode.RETURN_VOID) returns.add(i);
            if (instruction.getOpcode().setsRegister() && instruction instanceof OneRegisterInstruction) {
                int written = ((OneRegisterInstruction) instruction).getRegisterA();
                if (written == instance || instruction.getOpcode().setsWideRegister() && written + 1 == instance)
                    throw new RedditResolver.UnresolvedException("the new object in the " + constructor.getDefiningClass() + " constructor");
            }
        }
        if (returns.isEmpty()) throw new RedditResolver.UnresolvedException("the " + constructor.getDefiningClass() + " constructor exit");
        for (int n = returns.size() - 1; n >= 0; n--) {
            // Replacing the return keeps branches to it running through the hook.
            constructor.getImplementation().replaceInstruction(returns.get(n), helper(helper, instance, 1, "V"));
            constructor.getImplementation().addInstruction(returns.get(n) + 1, new BuilderInstruction10x(Opcode.RETURN_VOID));
        }
    }

    private static BuilderInstruction3rc helper(String name, int register, int count, String result) {
        return new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, register, count,
            new ImmutableMethodReference(RedditContentFilterPatch.EXTENSION, name, Collections.nCopies(count, OBJECT), result));
    }

    private static void writeNames(RedditNames names, Function<String, MutableClass> classes) {
        MutableClass owner = classes.apply(NATIVE_NAMES);
        if (owner == null) throw new RedditResolver.UnresolvedException("the bundled name table");
        MutableMethod data = RedditContentFilterPatch.uniqueMethod(owner, "data", "Ljava/lang/String;");
        List<Instruction> code = RedditContentFilterPatch.instructions(data);
        if (code.size() != 2 || RedditDexModel.string(code.get(0)) == null || code.get(1).getOpcode() != Opcode.RETURN_OBJECT)
            throw new RedditResolver.UnresolvedException("the bundled name table format");
        data.getImplementation().replaceInstruction(0, new BuilderInstruction31c(Opcode.CONST_STRING_JUMBO,
            ((OneRegisterInstruction) code.get(0)).getRegisterA(), new ImmutableStringReference(names.runtimeData())));
    }
}
