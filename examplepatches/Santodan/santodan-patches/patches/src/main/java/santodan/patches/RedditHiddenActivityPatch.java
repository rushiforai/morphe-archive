package santodan.patches;

import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.Label;
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import java.io.*;
import java.net.URI;
import java.util.*;
import java.util.logging.Logger;
import java.util.zip.*;
import kotlin.Unit;

/** Fills a profile's hidden Posts and Comments tabs from Reddit's own author search. */
public final class RedditHiddenActivityPatch {
    public static final String NAME = "Reddit - Show hidden profile activity (Experimental)";
    static final String PACKAGE = "com.reddit.frontpage";
    static final String VERSION = "2026.52.0";
    static final String EXTENSION = "Lsoftware/santodan/extension/redditactivity/RedditHiddenActivity;";
    static final String POSTS = "Lcom/reddit/profile/submittedpostsfeed/data/b;";
    static final String COMMENTS = "Lcom/reddit/profile/submittedcommentsfeed/data/a;";
    /** Creates both tab loaders. */
    static final String FACTORY = "Lx26;";
    /** The dependency component, and its lazy link mapper and search data source. */
    static final String COMPONENT = "Ll36;";
    static final String LAZY = "Lf8h;";
    static final String MAPPER_FIELD = "Ps";
    static final String SEARCH_FIELD = "al";
    /** Morphe's settings category, under its current and former names. */
    static final String FEED_SETTINGS =
        "Lapp/morphe/extension/reddit/settings/preference/categories/FeedPreferenceCategory;";
    static final String LAYOUT_SETTINGS =
        "Lapp/morphe/extension/reddit/settings/preference/categories/LayoutPreferenceCategory;";
    private static final Logger LOG = Logger.getLogger("app.morphe.patches.santodan");

    private RedditHiddenActivityPatch() {}

    private static BytecodePatch patch;

    public static synchronized BytecodePatch getRedditHiddenActivityPatch() {
        if (patch == null) patch = PatchKt.bytecodePatch(NAME,
            "Shows the posts and comments of users who hid them, inside the profile's own Posts and Comments tabs, "
                + "using Reddit's search with your account. Removed and some mature content may be missing. "
                + "Controlled by Morphe > Feed (Layout before Morphe Patches 2.6.0).",
            false, builder -> {
                builder.compatibleWith(new Compatibility(PACKAGE, "Reddit", null, ApkFileType.APK, null, null,
                    Collections.singletonList(new AppTarget(VERSION, null, false, null, null)),
                    app.morphe.patcher.patch.FormFactor.MOBILE, false));
                builder.extendWith(RedditHiddenActivityPatch::extensionStream);
                builder.execute(context -> {
                    if (!PACKAGE.equals(context.getPackageMetadata().getPackageName())
                        || !VERSION.equals(context.getPackageMetadata().getVersionName()))
                        throw unsupported("Expected " + PACKAGE + " " + VERSION);
                    Map<String, ClassDef> found = new HashMap<>();
                    context.classDefForEach(c -> {
                        if (required().contains(c.getType())) found.put(c.getType(), c);
                        return Unit.INSTANCE;
                    });
                    requireContracts(found);
                    // Morphe Patches 2.6.0 renamed the Layout settings category to Feed.
                    MutableClass category = context.mutableClassDefByOrNull(FEED_SETTINGS);
                    if (category == null) category = context.mutableClassDefByOrNull(LAYOUT_SETTINGS);
                    if (category == null) throw unsupported("Morphe settings are missing; include the official Reddit patches");
                    MutableMethod status = settingsMethod(category, "getSettingsStatus", "", "Z");
                    MutableMethod preferences = settingsMethod(category, "addPreferences", "Landroid/content/Context;", "V");
                    apply(context.mutableClassDefBy(POSTS), context.mutableClassDefBy(COMMENTS),
                        context.mutableClassDefBy(FACTORY));
                    addSetting(status, preferences);
                    LOG.info("SantoDan: Reddit profile tabs now show hidden activity.");
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
        return patch;
    }

    static Set<String> required() {
        return new HashSet<>(Arrays.asList(POSTS, COMMENTS, FACTORY, COMPONENT, "Lcm20;", "Lhg80;", "Lm280;", "Llaa;",
            "Larf0;", "Ltlf0;", "Lrlf0;", "Lrbl0;", "Lr7d;", "Lcom/reddit/search/remote/a;",
            "Lcom/reddit/feeds/impl/data/mapper/link/b;"));
    }

    static void requireContracts(Map<String, ClassDef> classes) {
        for (String type : required()) if (!classes.containsKey(type)) throw unsupported("Missing " + type);
        int fields = 0;
        for (com.android.tools.smali.dexlib2.iface.Field field : classes.get(COMPONENT).getFields())
            if (LAZY.equals(field.getType())
                && (MAPPER_FIELD.equals(field.getName()) || SEARCH_FIELD.equals(field.getName()))) fields++;
        if (fields != 2) throw unsupported("Dependency component changed");
        requireMethod(classes.get("Lcm20;"), "<init>", 6);
        requireMethod(classes.get("Lm280;"), "<init>", 10);
        requireMethod(classes.get("Llaa;"), "<init>", 3);
        requireMethod(classes.get("Lcom/reddit/search/remote/a;"), "o", 6);
        requireMethod(classes.get("Lcom/reddit/search/remote/a;"), "m", 5);
        requireMethod(classes.get("Lcom/reddit/feeds/impl/data/mapper/link/b;"), "a", 3);
    }

    private static void requireMethod(ClassDef owner, String name, int parameters) {
        for (Method method : owner.getMethods())
            if (name.equals(method.getName()) && method.getParameterTypes().size() == parameters) return;
        throw unsupported(owner.getType() + name + " changed");
    }

    /** Locates every insertion point before changing anything. */
    static void apply(MutableClass posts, MutableClass comments, MutableClass factory) {
        MutableMethod loadPosts = loader(posts);
        MutableMethod loadComments = loader(comments);
        Site postsSite = site(factory, POSTS);
        Site commentsSite = site(factory, COMMENTS);
        if (postsSite.method == commentsSite.method) throw unsupported("Profile tab factory changed");
        share(postsSite);
        share(commentsSite);
        intercept(loadPosts);
        intercept(loadComments);
    }

    static MutableMethod settingsMethod(MutableClass category, String name, String parameters, String returns) {
        for (MutableMethod method : category.getMethods())
            if (name.equals(method.getName()) && returns.equals(method.getReturnType())
                && parameters.equals(String.join("", method.getParameterTypes()))
                && method.getImplementation() != null) return method;
        throw unsupported("Morphe settings category changed: " + name);
    }

    /** Makes Morphe show the category, and adds the switch to it. */
    static void addSetting(MutableMethod status, MutableMethod preferences) {
        addSetting(status, preferences, EXTENSION);
    }

    static void addSetting(MutableMethod status, MutableMethod preferences, String extension) {
        status.getImplementation().addInstruction(0, new BuilderInstruction11n(Opcode.CONST_4, 0, 1));
        status.getImplementation().addInstruction(1, new BuilderInstruction11x(Opcode.RETURN, 0));
        preferences.getImplementation().addInstruction(0, new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
            preferences.getImplementation().getRegisterCount() - 2, 2,
            new ImmutableMethodReference(extension, "addSetting",
                Arrays.asList("Ljava/lang/Object;", "Landroid/content/Context;"), "V")));
    }

    private static MutableMethod loader(MutableClass owner) {
        for (MutableMethod method : owner.getMethods()) {
            if (!"j".equals(method.getName()) || !"Lx1k;Lr7d;".equals(String.join("", method.getParameterTypes()))
                || !"Ljava/lang/Object;".equals(method.getReturnType()) || method.getImplementation() == null) continue;
            if (method.getImplementation().getRegisterCount() < 4) break;
            for (Instruction instruction : RedditContentFilterPatch.instructions(method))
                if (refersTo(instruction, EXTENSION)) throw unsupported("Already patched");
            return method;
        }
        throw unsupported("Profile tab loader changed: " + owner.getType());
    }

    /** Returns early with the extension's value unless it asks for the native code to run. */
    private static void intercept(MutableMethod method) {
        MutableMethodImplementation code = method.getImplementation();
        int first = code.getRegisterCount() - 3; // this, parameters, continuation
        Label original = code.newLabelForIndex(0);
        code.addInstruction(0, new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, first, 3,
            new ImmutableMethodReference(EXTENSION, "intercept",
                Arrays.asList("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"), "Ljava/lang/Object;")));
        code.addInstruction(1, new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0));
        code.addInstruction(2, new BuilderInstruction21t(Opcode.IF_EQZ, 0, original));
        code.addInstruction(3, new BuilderInstruction11x(Opcode.RETURN_OBJECT, 0));
    }

    private static final class Site {
        MutableMethod method;
        int index, target, component;
    }

    /**
     * The last component read into a different register before the tab loader is constructed: there
     * the component is still at hand and the destination register is free.
     */
    private static Site site(MutableClass factory, String constructed) {
        Site result = null;
        for (MutableMethod method : factory.getMethods()) {
            if (method.getImplementation() == null) continue;
            List<Instruction> code = RedditContentFilterPatch.instructions(method);
            for (int i = 0; i < code.size(); i++) {
                if (!constructs(code.get(i), constructed)) continue;
                if (result != null) throw unsupported("Profile tab is built twice: " + constructed);
                for (int j = i - 1; j >= 0 && result == null; j--) {
                    Instruction read = code.get(j);
                    if (read.getOpcode() != Opcode.IGET_OBJECT || !COMPONENT.equals(((FieldReference)
                        ((ReferenceInstruction) read).getReference()).getDefiningClass())) continue;
                    TwoRegisterInstruction registers = (TwoRegisterInstruction) read;
                    if (registers.getRegisterA() == registers.getRegisterB()) continue;
                    result = new Site();
                    result.method = method;
                    result.index = j;
                    result.target = registers.getRegisterA();
                    result.component = registers.getRegisterB();
                }
                if (result == null) throw unsupported("Dependencies are not at hand: " + constructed);
            }
        }
        if (result == null) throw unsupported("Profile tab factory changed: " + constructed);
        return result;
    }

    private static void share(Site site) {
        MutableMethodImplementation code = site.method.getImplementation();
        String[][] shared = {{MAPPER_FIELD, "mapper"}, {SEARCH_FIELD, "search"}};
        int index = site.index;
        for (String[] pair : shared) {
            code.addInstruction(index++, new BuilderInstruction22c(Opcode.IGET_OBJECT, site.target, site.component,
                new ImmutableFieldReference(COMPONENT, pair[0], LAZY)));
            code.addInstruction(index++, new BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, site.target, 0, 0, 0, 0,
                new ImmutableMethodReference(EXTENSION, pair[1], Collections.singletonList("Ljava/lang/Object;"), "V")));
        }
    }

    private static boolean constructs(Instruction instruction, String type) {
        return refersTo(instruction, type) && "<init>".equals(
            ((MethodReference) ((ReferenceInstruction) instruction).getReference()).getName());
    }

    private static boolean refersTo(Instruction instruction, String type) {
        if (!(instruction instanceof ReferenceInstruction)) return false;
        Reference reference = ((ReferenceInstruction) instruction).getReference();
        return reference instanceof MethodReference && type.equals(((MethodReference) reference).getDefiningClass());
    }

    static IllegalStateException unsupported(String reason) {
        return new IllegalStateException("Unsupported Reddit profile bytecode: " + reason
            + ". Nothing was changed. Use Reddit " + VERSION + ".");
    }

    static InputStream extensionStream() {
        String path = "extensions/reddit-hidden-activity.mpe";
        InputStream resource = RedditHiddenActivityPatch.class.getClassLoader().getResourceAsStream(path);
        if (resource != null) return resource;
        try {
            URI source = RedditHiddenActivityPatch.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            try (ZipFile zip = new ZipFile(new File(source))) {
                ZipEntry entry = zip.getEntry(path);
                if (entry == null) throw new FileNotFoundException(path);
                try (InputStream input = zip.getInputStream(entry)) {
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192]; int count;
                    while ((count = input.read(buffer)) >= 0) output.write(buffer, 0, count);
                    return new ByteArrayInputStream(output.toByteArray());
                }
            }
        } catch (Exception error) {
            throw new IllegalStateException("Cannot load bundled Reddit hidden activity extension", error);
        }
    }
}
