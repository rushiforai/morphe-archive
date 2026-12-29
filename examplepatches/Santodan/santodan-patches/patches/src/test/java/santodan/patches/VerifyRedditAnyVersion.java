package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.immutable.instruction.*;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference;
import com.android.tools.smali.dexlib2.rewriter.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Checks the any-version Reddit patches against several real releases, renamed copies of them, and
 * damaged copies. Arguments: repository root, then "version=directory of classes*.dex".
 */
public final class VerifyRedditAnyVersion {
    private static final String LAYOUT_ONLY = "zy50 az50 bz50 ut50", OPTIONAL = "knl z2k ve70 boq";

    /** Names reviewed by hand for the exact-version patches of earlier commits, in canonical=actual form. */
    private static final Map<String, String> TRUTH = Map.of(
        "2026.47.0", "wa1=f71 hf=dm1 d3k=w1k ukp=akp amc=ulc w350=qs40 svj=xtj m79=k39 a89=y39 n89=l49 sxb0=wkb0 maz=gwy "
            + "mmc=gmc nc9=m89 skk=rjk pkk=ojk rkk=qjk a28=jw7 gvj=mtj dck0=hzj0 bck0=fzj0 gao0=l0o0 q4q=b3q r7d=o7d h9p=j8p "
            + "jd7=h87 mc20=xz10 xsm=zrm wsm=yrm usm=wrm vsm=xrm tsm=vrm nv50=kk50 k550=mu40 h750=pw40 i750=qw40 aa50=sy40 "
            + "m3k=f2k tg60=k560 bkm0=d8m0 knl=fml z2k=q1k ve70=x270 boq=dmq eck0=izj0 s830=xv20 c28=oe5 kwo=qkr "
            + "SubredditFeedScreen.I5=r5 d.G=G g.d=d q4q.r0=l0 a89.q=q a89.t=t nv50.h=h nv50.@flairs=q nv50.z=G "
            + "S.K=vcf.y0 S.Y=vcf.N0 flairChip=oe5.w feedLinkMappers=qkr.M",
        "2026.45.0", "wa1=ya1 hf=yh1 d3k=euj ukp=lad amc=jgc w350=wa40 svj=jmj m79=cy8 a89=qy8 n89=dz8 sxb0=zra0 maz=wiy "
            + "mmc=vgc nc9=l39 skk=wbk pkk=tbk rkk=vbk a28=ar7 dck0=r4j0 bck0=p4j0 gao0=w5n0 q4q=hsp r7d=c2d h9p=txo xsm=ajm "
            + "k550=sc40 h750=ue40 i750=ve40 aa50=xg40 m3k=nuj tg60=yi50 knl=ndl ve70=of60 c28=q95 kwo=f6r "
            + "SubredditFeedScreen.I5=n5 d.G=G g.d=d a89.q=q a89.t=t nv50.h=h nv50.@flairs=p nv50.z=E",
        "2026.37.0", "wa1=ca1 hf=a71 d3k=lsi ukp=cex w350=oc20 svj=lki m79=et8 n89=yt8 sxb0=qf80 nc9=cy8 skk=d8j rkk=c8j "
            + "a28=qm7 dck0=aog0 bck0=yng0 gao0=xmk0 q4q=ki6 r7d=fmc h9p=pon xsm=kbl k550=je20 h750=lg20 i750=mg20 aa50=ni20 "
            + "m3k=usi tg60=aj30 knl=s8k ve70=kf40 c28=sm7 kwo=xdh "
            + "SubredditFeedScreen.I5=n5 d.G=E g.d=c a89.q=p a89.t=s nv50.h=h nv50.@flairs=n nv50.z=B");

    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]);
        String runtimeSource = Files.readString(root.resolve("extensions/reddit-filter/src/main/java/software/santodan/"
            + "extension/redditfilter/RedditContentFilter.java"));
        ClassDef nameTable = null;
        for (ClassDef type : readDex(root.resolve("patches/build/resources/main/extensions/reddit-filter.mpe")))
            if (type.getType().equals(RedditAnyVersion.NATIVE_NAMES)) nameTable = type;
        require(nameTable != null, "The bundled extension has no name table");

        for (int i = 1; i < args.length; i++) {
            String version = args[i].substring(0, args[i].indexOf('='));
            List<ClassDef> classes = new ArrayList<>();
            try (Stream<Path> files = Files.list(Path.of(args[i].substring(version.length() + 1)))) {
                for (Path file : files.filter(path -> path.getFileName().toString().matches("classes\\d*\\.dex")).sorted().collect(Collectors.toList()))
                    classes.addAll(readDex(file));
            }
            RedditNames names = RedditResolver.resolveAll(classes), home = RedditResolver.resolveHomeFlairs(classes);
            String evidence = compareTruth(version, names);
            requireSubset(home, names);
            requireMembers(names, classes);
            requireRuntimeNames(names, runtimeSource);
            Map<String, MutableClass> hooked = hook(names, home, classes, nameTable);
            if (version.equals(RedditContentFilterPatch.VERSION)) comparePinned(hooked, classes);
            renamed(names, classes, nameTable);
            String damaged = i <= 2 ? damaged(names, classes) : "";
            System.out.println("PASS: Reddit " + version + ": " + evidence + ", " + names.types().size() + " types, "
                + names.members().size() + " members, hooks, renamed copy" + damaged);
        }
        runtime();
        System.out.println("PASS: Reddit runtime name table and home flairs in both preview designs");
    }

    private static List<ClassDef> readDex(Path path) throws IOException {
        try (InputStream input = new BufferedInputStream(Files.newInputStream(path))) {
            return new ArrayList<>(DexBackedDexFile.fromInputStream(null, input).getClasses());
        }
    }

    // ---- Names

    private static String compareTruth(String version, RedditNames names) {
        if (version.equals(RedditContentFilterPatch.VERSION)) {
            names.types().forEach((canonical, actual) -> require(canonical.equals(actual), canonical + " resolved to " + actual));
            names.members().forEach((canonical, actual) -> require(canonical.endsWith("->" + actual), canonical + " resolved to " + actual));
            names.helpers().forEach((canonical, actual) -> require(canonical.equals(actual), canonical + " resolved to " + actual));
            require(names.lists().toString().equals("{previewChildren=k,@layout,m,n,o,p,q,r,s}"), "Preview children changed");
            return "identity";
        }
        String truth = TRUTH.get(version);
        if (truth == null) return "no reviewed names to compare";
        Map<String, String> found = new HashMap<>();
        names.types().forEach((canonical, actual) -> found.put(simple(canonical), simple(actual)));
        names.members().forEach((canonical, actual) -> found.put(simple(canonical.split("->")[0]) + "." + canonical.split("->")[1], actual));
        names.helpers().forEach((canonical, actual) -> found.put("S." + canonical.split("->")[1],
            simple(actual.split("->")[0]) + "." + actual.split("->")[1]));
        for (String role : Arrays.asList(RedditResolver.FLAIR_CHIP, RedditResolver.FEED_LINK_MAPPERS)) {
            List<String> keys = names.hooks(role);
            String key = keys.get(keys.size() - 1);
            found.put(role, simple(key.substring(0, key.indexOf("->"))) + "." + key.substring(key.indexOf("->") + 2, key.indexOf('(')));
        }
        String[] pairs = truth.split(" ");
        for (String pair : pairs) {
            String[] parts = pair.split("=");
            require(parts[1].equals(found.get(parts[0])), version + " " + parts[0] + " is " + parts[1] + ", resolved " + found.get(parts[0]));
        }
        return pairs.length + " reviewed names equal";
    }

    private static String simple(String descriptor) {
        return descriptor.substring(Math.max(descriptor.lastIndexOf('/') + 1, 1), descriptor.length() - 1);
    }

    private static void requireSubset(RedditNames home, RedditNames all) {
        require(all.types().entrySet().containsAll(home.types().entrySet())
            && all.members().entrySet().containsAll(home.members().entrySet())
            && all.hooks().entrySet().containsAll(home.hooks().entrySet())
            && all.helpers().equals(home.helpers()) && all.lists().equals(home.lists()), "Home-flair names differ from the full set");
    }

    private static void requireMembers(RedditNames names, List<ClassDef> classes) {
        Map<String, ClassDef> all = index(classes);
        names.members().forEach((canonical, actual) -> {
            ClassDef owner = all.get(names.type(canonical.split("->")[0]));
            require(owner != null && hasMember(owner, actual), "Missing " + canonical + " as " + actual);
        });
        names.helpers().values().forEach(actual ->
            require(hasMember(all.get(actual.split("->")[0]), actual.split("->")[1]), "Missing helper " + actual));
        for (String child : names.lists().get("previewChildren").split(","))
            require(child.equals(RedditResolver.LAYOUT_CHILDREN) || hasMember(all.get(names.type("Lnv50;")), child), "Missing child " + child);
    }

    private static boolean hasMember(ClassDef owner, String name) {
        for (Field field : owner.getFields()) if (field.getName().equals(name)) return true;
        for (Method method : owner.getMethods()) if (method.getName().equals(name)) return true;
        return false;
    }

    /** Every literal name the extension looks up must be in the table, or be one the table may omit. */
    private static void requireRuntimeNames(RedditNames names, String source) {
        boolean nested = names.lists().get("previewChildren").contains(RedditResolver.LAYOUT_CHILDREN);
        Set<String> omitted = new HashSet<>(Arrays.asList(OPTIONAL.split(" ")));
        if (!nested) omitted.addAll(Arrays.asList(LAYOUT_ONLY.split(" ")));
        int checked = 0;
        Matcher types = Pattern.compile("NativeNames\\s*\\.(?:is|type|find)\\((?:\\w+, )?\"([^\"]+)\"").matcher(source);
        while (types.find()) {
            checked++;
            require(omitted.contains(types.group(1)) || names.types().containsKey("L" + types.group(1).replace('.', '/') + ";"),
                "The runtime uses unmapped type " + types.group(1));
        }
        Matcher members = Pattern.compile("NativeNames\\s*\\.(member|owner)\\(\"([^\"]+)\", \"([^\"]+)\"").matcher(source);
        while (members.find()) {
            checked++;
            String key = "L" + members.group(2).replace('.', '/') + ";->" + members.group(3);
            require(omitted.contains(members.group(2)) || names.members().containsKey(key) || names.helpers().containsKey(key),
                "The runtime uses unmapped member " + key);
        }
        require(checked > 40, "Runtime name lookups were not recognized");
        require(!Pattern.compile("Class\\.forName\\(\"[a-z0-9]{2,6}\"").matcher(source).find(), "The runtime bypasses the name table");
        // Fields read through helpers with a canonical field name.
        for (String field : ("skk.a a28.e c28 bck0.a bck0.b bck0.c rbl0.a tsm.a wsm.b usm.a vsm.c vsm.d vsm.f a89.e a89.k a89.q a89.t gvj.a gvj.b "
                + "nv50.h nv50.z d3k.a d3k.b d3k.c d3k.d h750.i i750.a m3k.a pg60.i tg60.b bkm0.b dxw.m dxw.s dxw.t " + (nested ? "nv50.l zy50.a zy50.b zy50.c az50.a" : "nv50.@flairs"))
                .split(" ")) if (field.contains(".")) names.member("L" + field.split("\\.")[0] + ";", field.split("\\.")[1]);
        for (String field : ("com/reddit/feeds/impl/ui/composables/a.a com/reddit/screens/listing/compose/d.a com/reddit/flair/impl/data/source/remote/a.c "
                + "com/reddit/data/remote/e.j com/reddit/frontpage/presentation/subreddit/header/SubredditHeaderPresentationModel.b").split(" "))
            names.member("L" + field.split("\\.")[0] + ";", field.split("\\.")[1]);
    }

    // ---- Hooks

    private static Map<String, ClassDef> index(Iterable<? extends ClassDef> classes) {
        Map<String, ClassDef> result = new HashMap<>();
        for (ClassDef type : classes) result.put(type.getType(), type);
        return result;
    }

    /** The two Morphe settings classes the official patches add, reduced to what the hooks need. */
    private static List<ClassDef> settings(ClassDef nameTable) {
        String feed = RedditShowHomeFlairsPatch.FEED, screen = RedditContentFilterPatch.SETTINGS;
        Method status = method(feed, "getSettingsStatus", Collections.emptyList(), "Z", 2,
            new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN, 0));
        Method preferences = method(feed, "addPreferences", Collections.singletonList("Landroid/content/Context;"), "V", 3,
            new ImmutableInstruction10x(Opcode.RETURN_VOID));
        Method initialize = method(screen, "initialize", Collections.emptyList(), "V", 4,
            new ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, new ImmutableMethodReference("Landroid/preference/PreferenceManager;",
                "createPreferenceScreen", Collections.singletonList("Landroid/content/Context;"), "Landroid/preference/PreferenceScreen;")),
            new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
            new ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 3, 2, 0, 0, 0, new ImmutableMethodReference("Landroid/preference/PreferenceFragment;",
                "setPreferenceScreen", Collections.singletonList("Landroid/preference/PreferenceScreen;"), "V")),
            new ImmutableInstruction10x(Opcode.RETURN_VOID));
        return Arrays.asList(type(feed, status, preferences), type(screen, initialize), nameTable);
    }

    private static Method method(String owner, String name, List<String> parameters, String result, int registers, ImmutableInstruction... code) {
        List<ImmutableMethodParameter> types = parameters.stream().map(type -> new ImmutableMethodParameter(type, null, null)).collect(Collectors.toList());
        return new ImmutableMethod(owner, name, types, result, AccessFlags.PUBLIC.getValue(), null, null,
            new ImmutableMethodImplementation(registers, Arrays.asList(code), null, null));
    }

    private static ClassDef type(String name, Method... methods) {
        return new ImmutableClassDef(name, AccessFlags.PUBLIC.getValue(), "Ljava/lang/Object;", null, null, null, null, Arrays.asList(methods));
    }

    /** Applies both patches to copies in patch order and checks what they left behind. */
    private static Map<String, MutableClass> hook(RedditNames names, RedditNames home, List<ClassDef> classes, ClassDef nameTable) {
        Map<String, ClassDef> all = index(classes);
        for (ClassDef type : settings(nameTable)) all.put(type.getType(), type);
        Map<String, MutableClass> first = RedditAnyVersion.rehearse(all::get, target -> RedditAnyVersion.applyHomeFlairs(home, target));
        require(tableOf(first).equals(home.runtimeData()), "Home-flair name table");
        Function<String, ClassDef> afterHome = type -> first.containsKey(type) ? first.get(type) : all.get(type);
        requireStableAfterHooks(names, classes, first);
        try {
            RedditAnyVersion.rehearse(afterHome, target -> RedditAnyVersion.applyHomeFlairs(home, target));
            throw new AssertionError("Selecting both variants must be rejected");
        } catch (IllegalStateException expected) {
            require(expected.getMessage().contains("not both"), "Wrong error for both variants: " + expected.getMessage());
        }
        Map<String, MutableClass> result = new HashMap<>(first);
        result.putAll(RedditAnyVersion.rehearse(afterHome, target -> RedditAnyVersion.applyContentFilters(names, target)));
        require(tableOf(result).equals(names.runtimeData()), "Full name table");
        require(names.runtimeData().getBytes(StandardCharsets.UTF_8).length < 65535, "Name table is too long for one string");

        Set<String> helpers = new TreeSet<>();
        int hooks = 0;
        for (MutableClass type : result.values()) for (Method method : type.getMethods())
            for (Instruction instruction : RedditDexModel.instructions(method)) {
                MethodReference call = RedditDexModel.call(instruction);
                if (call != null && call.getDefiningClass().equals(RedditContentFilterPatch.EXTENSION)) { helpers.add(call.getName()); hooks++; }
            }
        require(helpers.containsAll(Arrays.asList("rememberLink", "rememberPostByIdSource", "rememberLinkRepository", "rememberFeedLink",
            "inspectFeedSource", "showHomePostFlair", "filterFeedSection", "filterListing", "rememberSubreddit", "rememberFlairSource",
            "rememberSubredditSource", "prepareSubredditFlairs", "rememberSubredditScreen", "traceFeedPostCell", "rememberClassicPost",
            "addHomeFlairSetting")), "Missing hooks: " + helpers);
        require(hooks >= 25, "Expected all hooks, found " + hooks);
        return result;
    }

    private static String tableOf(Map<String, MutableClass> classes) {
        MutableMethod data = RedditContentFilterPatch.uniqueMethod(classes.get(RedditAnyVersion.NATIVE_NAMES), "data", "Ljava/lang/String;");
        return RedditDexModel.string(RedditContentFilterPatch.instructions(data).get(0));
    }

    /** The filter patch resolves again after the home-flair hooks; the result must not depend on them. */
    private static void requireStableAfterHooks(RedditNames names, List<ClassDef> classes, Map<String, MutableClass> hooked) {
        Map<String, ClassDef> all = index(classes);
        all.putAll(hooked);
        require(same(names, RedditResolver.resolveAll(all.values())), "Names changed after hooking");
    }

    private static boolean same(RedditNames first, RedditNames second) {
        return first.runtimeData().equals(second.runtimeData()) && first.hooks().equals(second.hooks());
    }

    /** On the reviewed release both variants must produce the same code. */
    private static void comparePinned(Map<String, MutableClass> any, List<ClassDef> classes) {
        Map<String, ClassDef> all = index(classes);
        Map<String, MutableClass> pinned = new HashMap<>();
        Function<String, MutableClass> type = name -> pinned.computeIfAbsent(name, key -> new MutableClass(all.get(key)));
        RedditContentFilterPatch.hookLinkRegistration(RedditContentFilterPatch.findLinkConstructor(type.apply(RedditContentFilterPatch.LINK)));
        RedditContentFilterPatch.hookPostByIdSource(type.apply(RedditContentFilterPatch.POST_BY_ID_SOURCE));
        RedditContentFilterPatch.hookLinkSource(type.apply(RedditContentFilterPatch.LINK_SOURCE));
        RedditContentFilterPatch.hookLinkRepository(type.apply(RedditContentFilterPatch.LINK_REPOSITORY));
        RedditContentFilterPatch.hookFeedLinkMapper(RedditContentFilterPatch.findFeedLinkMapper(type.apply(RedditContentFilterPatch.FEED_LINK_MAPPER), "a"));
        RedditContentFilterPatch.hookFeedLinkMapper(RedditContentFilterPatch.findFeedLinkMapper(
            type.apply(RedditContentFilterPatch.FEED_LINK_ALTERNATE_MAPPER), RedditContentFilterPatch.FEED_LINK_ALTERNATE_MAPPER_METHOD));
        RedditContentFilterPatch.hookFeedElementProcessor(RedditContentFilterPatch.findFeedElementProcessor(type.apply(RedditContentFilterPatch.FEED_ELEMENT_PROCESSOR)));
        MutableMethod sections = RedditContentFilterPatch.findFeedSectionMapper(type.apply(RedditContentFilterPatch.FEED_SECTION_MAPPER));
        RedditShowHomeFlairsPatch.hookFeedSections(sections, RedditContentFilterPatch.FEED_POST_SECTION);
        RedditContentFilterPatch.hookChildrenGetter(RedditContentFilterPatch.findChildrenGetter(type.apply(RedditContentFilterPatch.LISTING)));
        RedditContentFilterPatch.hookSubredditRegistration(RedditContentFilterPatch.findSubredditConstructor(type.apply(RedditContentFilterPatch.SUBREDDIT)));
        RedditContentFilterPatch.hookFlairSource(RedditContentFilterPatch.findFlairSourceConstructor(type.apply(RedditContentFilterPatch.FLAIR_SOURCE)));
        RedditContentFilterPatch.hookSubredditSource(RedditContentFilterPatch.findSubredditSourceConstructor(type.apply(RedditContentFilterPatch.SUBREDDIT_SOURCE)));
        RedditContentFilterPatch.hookSubredditHeader(RedditContentFilterPatch.findSubredditHeader(type.apply(RedditContentFilterPatch.SUBREDDIT_HEADER_VIEW)));
        RedditContentFilterPatch.hookSubredditFeedLambda(RedditContentFilterPatch.findObjectLambda(
            type.apply(RedditContentFilterPatch.SUBREDDIT_FEED_LAMBDA), "subreddit feed composable"));
        RedditContentFilterPatch.hookFlairRow(RedditContentFilterPatch.findFlairRow(type.apply(RedditContentFilterPatch.FLAIR_ROW)));
        RedditContentFilterPatch.hookFlairChip(RedditContentFilterPatch.findFlairChip(type.apply(RedditContentFilterPatch.FLAIR_CHIP)));
        RedditContentFilterPatch.hookFilterChipLambda(RedditContentFilterPatch.findFilterChipLambda(type.apply(RedditContentFilterPatch.FILTER_CHIP_LAMBDA)));
        RedditContentFilterPatch.hookFeedSectionFilter(sections);
        RedditContentFilterPatch.hookFeedPostCell(RedditContentFilterPatch.findFeedPostCellConstructor(type.apply(RedditContentFilterPatch.FEED_POST_CELL)));
        RedditContentFilterPatch.hookHomePostMapper(RedditContentFilterPatch.findHomePostMapper(type.apply(RedditContentFilterPatch.HOME_POST_MAPPER)));
        RedditContentFilterPatch.hookClassicPostMapper(RedditContentFilterPatch.findClassicPostMapper(type.apply(RedditContentFilterPatch.CLASSIC_POST_MAPPER)));
        for (MutableMethod renderer : RedditContentFilterPatch.findClassicPostComposables(type.apply(RedditContentFilterPatch.CLASSIC_POST_COMPOSABLE)))
            RedditContentFilterPatch.hookClassicPostComposable(renderer);

        for (Map.Entry<String, MutableClass> entry : pinned.entrySet()) {
            MutableClass other = any.get(entry.getKey());
            require(other != null, "The any-version patch does not hook " + entry.getKey());
            Map<String, List<String>> expected = code(entry.getValue()), actual = code(other);
            for (String key : expected.keySet()) if (!expected.get(key).equals(actual.get(key))) {
                List<String> left = expected.get(key), right = actual.get(key);
                int at = 0;
                while (at < Math.min(left.size(), right.size()) && left.get(at).equals(right.get(at))) at++;
                throw new AssertionError("Different hooks in " + key + " at " + at + ": pinned "
                    + left.subList(Math.max(0, at - 1), Math.min(left.size(), at + 3)) + ", any-version "
                    + right.subList(Math.max(0, at - 1), Math.min(right.size(), at + 3)));
            }
        }
        Set<String> extra = new HashSet<>(any.keySet());
        extra.removeAll(pinned.keySet());
        extra.removeAll(Arrays.asList(RedditShowHomeFlairsPatch.FEED, RedditContentFilterPatch.SETTINGS, RedditAnyVersion.NATIVE_NAMES));
        require(extra.isEmpty(), "Additional hooked classes " + extra);
    }

    /** Readable code; a two-register and a range call with the same arguments read the same. */
    private static Map<String, List<String>> code(ClassDef owner) {
        Map<String, List<String>> result = new TreeMap<>();
        for (Method method : owner.getMethods()) {
            List<String> lines = new ArrayList<>();
            for (Instruction instruction : RedditDexModel.instructions(method)) {
                StringBuilder line = new StringBuilder(instruction.getOpcode().name.replace("/range", ""));
                if (instruction instanceof RegisterRangeInstruction) {
                    RegisterRangeInstruction range = (RegisterRangeInstruction) instruction;
                    for (int i = 0; i < range.getRegisterCount(); i++) line.append(" v").append(range.getStartRegister() + i);
                } else if (instruction instanceof FiveRegisterInstruction) {
                    FiveRegisterInstruction five = (FiveRegisterInstruction) instruction;
                    int[] registers = { five.getRegisterC(), five.getRegisterD(), five.getRegisterE(), five.getRegisterF(), five.getRegisterG() };
                    for (int i = 0; i < five.getRegisterCount(); i++) line.append(" v").append(registers[i]);
                } else {
                    if (instruction instanceof OneRegisterInstruction) line.append(" v").append(((OneRegisterInstruction) instruction).getRegisterA());
                    if (instruction instanceof TwoRegisterInstruction) line.append(" v").append(((TwoRegisterInstruction) instruction).getRegisterB());
                    if (instruction instanceof ThreeRegisterInstruction) line.append(" v").append(((ThreeRegisterInstruction) instruction).getRegisterC());
                }
                if (instruction instanceof WideLiteralInstruction) line.append(" #").append(((WideLiteralInstruction) instruction).getWideLiteral());
                if (instruction instanceof OffsetInstruction) line.append(" +").append(((OffsetInstruction) instruction).getCodeOffset());
                if (instruction instanceof ReferenceInstruction) line.append(' ').append(((ReferenceInstruction) instruction).getReference());
                lines.add(line.toString());
            }
            result.put(RedditDexModel.key(method), lines);
        }
        return result;
    }

    // ---- Renamed and damaged input

    /** Obfuscated names are one to five characters; everything R8 keeps is longer. */
    private static String renameMember(String owner, String name) {
        return owner.matches("L(java|javax|android|androidx|kotlin|kotlinx)/.*") || !name.matches("[A-Za-z][A-Za-z0-9]?") ? name : "z" + reverse(name) + "9";
    }

    private static String renameType(String type) {
        int start = type.lastIndexOf('[') + 1;
        if (start == type.length() || type.charAt(start) != 'L') return type;
        int name = Math.max(type.lastIndexOf('/') + 1, start + 1);
        String simple = type.substring(name, type.length() - 1);
        boolean obfuscated = type.startsWith("com/reddit/", start + 1) ? simple.matches("[a-z][a-z0-9]?")
            : name == start + 1 && simple.matches("[a-z][a-z0-9]{1,4}");
        return obfuscated ? type.substring(0, name) + "z" + reverse(simple) + "x;" : type;
    }

    private static String reverse(String text) { return new StringBuilder(text).reverse().toString(); }

    /** Another build differs in every obfuscated name and in class order, so neither may matter. */
    private static void renamed(RedditNames names, List<ClassDef> classes, ClassDef nameTable) {
        DexRewriter rewriter = new DexRewriter(new RewriterModule() {
            @Override public Rewriter<String> getTypeRewriter(Rewriters rewriters) {
                return new TypeRewriter() { @Override protected String rewriteUnwrappedType(String value) { return renameType(value); } };
            }
            @Override public Rewriter<Field> getFieldRewriter(Rewriters rewriters) {
                return new FieldRewriter(rewriters) {
                    @Override public Field rewrite(Field value) {
                        return new RewrittenField(value) { @Override public String getName() { return renameMember(value.getDefiningClass(), value.getName()); } };
                    }
                };
            }
            @Override public Rewriter<Method> getMethodRewriter(Rewriters rewriters) {
                return new MethodRewriter(rewriters) {
                    @Override public Method rewrite(Method value) {
                        return new RewrittenMethod(value) { @Override public String getName() { return renameMember(value.getDefiningClass(), value.getName()); } };
                    }
                };
            }
            @Override public Rewriter<FieldReference> getFieldReferenceRewriter(Rewriters rewriters) {
                return new FieldReferenceRewriter(rewriters) {
                    @Override public FieldReference rewrite(FieldReference value) {
                        return new RewrittenFieldReference(value) { @Override public String getName() { return renameMember(value.getDefiningClass(), value.getName()); } };
                    }
                };
            }
            @Override public Rewriter<MethodReference> getMethodReferenceRewriter(Rewriters rewriters) {
                return new MethodReferenceRewriter(rewriters) {
                    @Override public MethodReference rewrite(MethodReference value) {
                        return new RewrittenMethodReference(value) { @Override public String getName() { return renameMember(value.getDefiningClass(), value.getName()); } };
                    }
                };
            }
        });
        List<ClassDef> copy = new ArrayList<>();
        for (ClassDef type : classes) copy.add(rewriter.getClassDefRewriter().rewrite(type));
        Collections.shuffle(copy, new Random(1));
        RedditNames found = RedditResolver.resolveAll(copy);
        names.types().forEach((canonical, actual) -> require(renameType(actual).equals(found.type(canonical)),
            "Renamed " + canonical + " resolved to " + found.type(canonical)));
        require(names.types().size() == found.types().size() && names.members().keySet().equals(found.members().keySet()), "Renamed contracts");
        names.members().forEach((canonical, actual) -> {
            String owner = names.type(canonical.split("->")[0]);
            require(renameMember(owner, actual).equals(found.members().get(canonical)), "Renamed member " + canonical);
        });
        hook(found, RedditResolver.resolveHomeFlairs(copy), copy, nameTable);
    }

    /** Removes or duplicates each contract in turn. The resolver must refuse, or be unaffected. */
    private static String damaged(RedditNames names, List<ClassDef> classes) {
        Set<String> optional = Arrays.stream(OPTIONAL.split(" ")).map(type -> "L" + type + ";").collect(Collectors.toSet());
        List<Runnable> checks = new ArrayList<>();
        AtomicInteger refused = new AtomicInteger(), ignored = new AtomicInteger();
        List<String> accepted = Collections.synchronizedList(new ArrayList<>());
        names.types().forEach((canonical, actual) -> {
            if (optional.contains(canonical)) return;
            checks.add(() -> expect(names, replace(classes, actual, null), true, "without " + canonical, refused, ignored, accepted));
            checks.add(() -> {
                List<ClassDef> twice = new ArrayList<>(classes);
                twice.add(copyAs(find(classes, actual), "Lzcopy;"));
                expect(names, twice, false, "with a second " + canonical, refused, ignored, accepted);
            });
        });
        names.members().forEach((canonical, actual) -> {
            String owner = names.type(canonical.split("->")[0]);
            checks.add(() -> expect(names, replace(classes, owner, withoutMember(find(classes, owner), actual)), true,
                "without " + canonical, refused, ignored, accepted));
        });
        names.hooks().forEach((role, keys) -> {
            // These may leave a complete smaller set: another renderer, or the mapper the removed wrapper called.
            if (role.equals(RedditResolver.CLASSIC_COMPOSABLES) || role.equals(RedditResolver.HOME_MAPPER)) return;
            for (String key : keys) {
                String owner = key.substring(0, key.indexOf("->"));
                checks.add(() -> expect(names, replace(classes, owner, withoutMethod(find(classes, owner), key)), true,
                    "without the " + role + " method", refused, ignored, accepted));
            }
        });
        checks.parallelStream().forEach(Runnable::run);
        require(accepted.isEmpty(), "Damaged input was accepted: " + accepted);
        return ", " + refused + " damaged copies refused, " + ignored + " harmless copies resolved identically";
    }

    private static void expect(RedditNames names, List<ClassDef> classes, boolean mustRefuse, String change,
                               AtomicInteger refused, AtomicInteger ignored, List<String> accepted) {
        try {
            RedditNames found = RedditResolver.resolveAll(classes);
            if (mustRefuse || !same(names, found)) accepted.add(change);
            else ignored.incrementAndGet();
        } catch (RedditResolver.UnresolvedException error) { refused.incrementAndGet(); }
    }

    private static ClassDef find(List<ClassDef> classes, String type) {
        for (ClassDef candidate : classes) if (candidate.getType().equals(type)) return candidate;
        throw new AssertionError(type);
    }

    private static List<ClassDef> replace(List<ClassDef> classes, String type, ClassDef replacement) {
        List<ClassDef> result = new ArrayList<>();
        for (ClassDef candidate : classes) if (!candidate.getType().equals(type)) result.add(candidate); else if (replacement != null) result.add(replacement);
        return result;
    }

    private static ClassDef withoutMember(ClassDef owner, String name) {
        List<Field> fields = new ArrayList<>();
        for (Field field : owner.getFields()) if (!field.getName().equals(name)) fields.add(field);
        List<Method> methods = new ArrayList<>();
        for (Method method : owner.getMethods()) if (!method.getName().equals(name)) methods.add(method);
        return rebuilt(owner, fields, methods);
    }

    private static ClassDef withoutMethod(ClassDef owner, String key) {
        List<Field> fields = new ArrayList<>();
        for (Field field : owner.getFields()) fields.add(field);
        List<Method> methods = new ArrayList<>();
        for (Method method : owner.getMethods()) if (!RedditDexModel.key(method).equals(key)) methods.add(method);
        return rebuilt(owner, fields, methods);
    }

    private static ClassDef rebuilt(ClassDef owner, List<Field> fields, List<Method> methods) {
        return new ImmutableClassDef(owner.getType(), owner.getAccessFlags(), owner.getSuperclass(), owner.getInterfaces(),
            owner.getSourceFile(), null, fields, methods);
    }

    private static ClassDef copyAs(ClassDef original, String name) {
        return new DexRewriter(new RewriterModule() {
            @Override public Rewriter<String> getTypeRewriter(Rewriters rewriters) {
                return new TypeRewriter() {
                    @Override protected String rewriteUnwrappedType(String value) { return value.equals(original.getType()) ? name : value; }
                };
            }
        }).getClassDefRewriter().rewrite(original);
    }

    // ---- Runtime

    /** Stand-ins for the native classes, deliberately with other names than the reviewed release. */
    public static class Identifier {}
    public static class ImmutableItems extends ArrayList<Object> { ImmutableItems(Collection<?> items) { super(items); } }
    public static class Lists {
        public static ImmutableItems of(Object[] items) { return new ImmutableItems(Arrays.asList(items)); }
        public static ImmutableItems copy(Iterable<?> items) {
            List<Object> all = new ArrayList<>();
            for (Object item : items) all.add(item);
            return new ImmutableItems(all);
        }
    }
    public static class Badge {
        final String text, color, textColor;
        public Badge(String text, String richText, String id, String community, String communityId, String textColor, String color, String apiText, String tooltip) {
            this.text = text; this.color = color; this.textColor = textColor;
        }
    }
    public static class Flairs {
        final String link, unique; final Identifier identifier; final ImmutableItems items;
        public Flairs(String link, String unique, boolean promoted, Identifier identifier, ImmutableItems items) {
            this.link = link; this.unique = unique; this.identifier = identifier; this.items = items;
        }
    }
    public static class Element { final String x1 = "t3_post", x2 = "unique"; }
    public static class DirectPreview extends Element {
        final Identifier id = new Identifier(); final Object first = "header", last = "footer", empty = null; Flairs flairs; ImmutableItems all;
    }
    public static class HeaderElement {}
    public static class Body {}
    public interface Layout { List<Object> parts(); }
    public static class Card implements Layout {
        final HeaderElement header; final Flairs flairs; final Body body;
        public Card(HeaderElement header, Flairs flairs, Body body) { this.header = header; this.flairs = flairs; this.body = body; }
        public List<Object> parts() { return Stream.of(header, flairs, body).filter(Objects::nonNull).collect(Collectors.toList()); }
    }
    public static class LayoutPreview extends Element {
        final Identifier id = new Identifier(); final Object first = "context", last = "footer";
        Layout layout = new Card(new HeaderElement(), null, new Body()); ImmutableItems all;
    }

    private static void runtime() throws Exception {
        Class<?> table = Class.forName("software.santodan.extension.redditfilter.NativeNames");
        java.lang.reflect.Method load = open(table.getDeclaredMethod("load", String.class)),
            type = open(table.getDeclaredMethod("type", String.class)), field = open(table.getDeclaredMethod("field", Class.class, String.class));
        require(type.invoke(null, "nv50").equals("nv50") && field.invoke(null, Element.class, "a").equals("a"), "Without a table names stay as written");

        String shared = "C aa50 " + name(Identifier.class) + "\nC wrq " + name(ImmutableItems.class) + "\nC k550 " + name(Badge.class)
            + "\nC h750 " + name(Flairs.class) + "\nM gvj " + name(Element.class) + " b x2\nS dxo K " + name(Lists.class) + " of\nS dxo Y "
            + name(Lists.class) + " copy\n";
        load.invoke(null, shared + preview(DirectPreview.class) + "M nv50 " + name(DirectPreview.class) + " @flairs flairs\nL previewChildren first,flairs,empty,last\n");
        require(type.invoke(null, "missing").equals("unresolved.missing"), "An unmapped type must not exist");
        try { field.invoke(null, Element.class, "a"); throw new AssertionError("An unmapped field must fail"); }
        catch (java.lang.reflect.InvocationTargetException error) { require(error.getCause() instanceof NoSuchFieldException, "Unmapped field error"); }
        DirectPreview direct = new DirectPreview();
        addFlair(direct);
        requireFlair(direct.flairs, direct.id);
        require(direct.all.equals(Arrays.asList("header", direct.flairs, "footer")), "Direct preview content " + direct.all);

        for (String map : Arrays.asList("TYPES", "MEMBERS", "FIELDS", "LISTS")) {
            java.lang.reflect.Field values = table.getDeclaredField(map);
            values.setAccessible(true);
            ((Map<?, ?>) values.get(null)).clear();
        }
        load.invoke(null, shared + preview(LayoutPreview.class) + "M nv50 " + name(LayoutPreview.class) + " l layout\nC zy50 " + name(Card.class)
            + "\nC dxw " + name(HeaderElement.class) + "\nC ut50 " + name(Body.class) + "\nM zy50 " + name(Card.class) + " a header\nM zy50 " + name(Card.class)
            + " b flairs\nM zy50 " + name(Card.class) + " c body\nC bz50 " + name(Layout.class) + "\nM bz50 " + name(Layout.class) + " b parts\nL previewChildren first,@layout,last\n");
        LayoutPreview nested = new LayoutPreview();
        Card before = (Card) nested.layout;
        addFlair(nested);
        Card card = (Card) nested.layout;
        requireFlair(card.flairs, nested.id);
        require(card.header == before.header && card.body == before.body, "Card content must be kept");
        require(nested.all.equals(Arrays.asList("context", card.header, card.flairs, card.body, "footer")), "Layout preview content " + nested.all);
    }

    private static String name(Class<?> type) { return type.getName(); }

    private static String preview(Class<?> type) {
        return "C nv50 " + name(type) + "\nM nv50 " + name(type) + " h id\nM nv50 " + name(type) + " z all\n";
    }

    private static java.lang.reflect.Method open(java.lang.reflect.Method method) { method.setAccessible(true); return method; }

    private static void addFlair(Object element) throws Exception {
        Class<?> runtime = Class.forName("software.santodan.extension.redditfilter.RedditContentFilter"),
            post = Class.forName(runtime.getName() + "$PostInfo");
        java.lang.reflect.Constructor<?> constructor = post.getDeclaredConstructor(String.class, String.class, String.class, String.class,
            String.class, String.class, String.class);
        constructor.setAccessible(true);
        Object info = constructor.newInstance("Title", "", "", "example", "News", "#112233", "DARK");
        open(runtime.getDeclaredMethod("addFlairToFeedElement", Object.class, String.class, post)).invoke(null, element, "t3_post", info);
        java.lang.reflect.Field status = runtime.getDeclaredField("lastHomeFlairDisplay");
        status.setAccessible(true);
        require(String.valueOf(status.get(null)).contains("displayed"), "Runtime result: " + status.get(null));
    }

    private static void requireFlair(Flairs flairs, Identifier identifier) {
        require(flairs != null && flairs.link.equals("t3_post") && flairs.unique.equals("unique") && flairs.identifier == identifier,
            "Native flair element");
        Badge badge = (Badge) flairs.items.get(0);
        require(flairs.items.size() == 1 && badge.text.equals("News") && badge.color.equals("#112233") && badge.textColor.equals("DARK"), "Native flair badge");
    }
}
