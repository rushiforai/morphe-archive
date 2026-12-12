import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/**
 * Generates the Android 10 compatibility layer for Google Maps Automotive from members.tsv (see members.py).
 *
 *  - Api.java: one static shim per Android 11/12 member of a class that exists on Android 10. Each shim uses the
 *    member on the Android version that has it and an Android 10 fallback below (FALLBACKS, or a neutral default).
 *  - Stand-in classes (android/...): classes that Android 10 lacks completely, with the members Maps uses.
 *
 * Run with android.jar (API 37) on the classpath: java -cp android.jar:. Gen members.tsv outDir
 */
public class Gen {
    static final Map<String, String> FALLBACKS = new LinkedHashMap<>();
    static final Map<String, String> STUB_BODIES = new LinkedHashMap<>();
    static final Set<String> SKIP = new HashSet<>(Arrays.asList(
            "android.app.ApplicationExitInfo.getAnrInfo"));

    static {
        // key: "Owner.name" (Owner with '.' for nested) -> Java statements run below the member's API level.
        // Parameters are self (instance members) and a0, a1, ...
        FALLBACKS.put("android.content.Context.getDisplay", "return Fallbacks.display(self);");
        FALLBACKS.put("android.content.Context.bindServiceAsUser", "return self.bindService(a0, a1, a2);");
        FALLBACKS.put("android.content.Context.isUiContext", "return Fallbacks.isUiContext(self);");
        FALLBACKS.put("android.content.pm.PackageManager.getInstallSourceInfo", "return Fallbacks.installSource(self, a0);");
        FALLBACKS.put("android.content.pm.ShortcutManager.pushDynamicShortcut", "Fallbacks.pushShortcut(self, a0);");
        FALLBACKS.put("android.graphics.Bitmap.asShared", "return self;");
        FALLBACKS.put("android.graphics.Canvas.drawPatch(Landroid/graphics/NinePatch;Landroid/graphics/Rect;Landroid/graphics/Paint;)V", "a0.draw(self, a1, a2);");
        FALLBACKS.put("android.graphics.Canvas.drawPatch(Landroid/graphics/NinePatch;Landroid/graphics/RectF;Landroid/graphics/Paint;)V", "android.graphics.Rect r = new android.graphics.Rect(); a1.round(r); a0.draw(self, r, a2);");
        FALLBACKS.put("android.graphics.Canvas.quickReject(FFFF)Z", "return self.quickReject(a0, a1, a2, a3, android.graphics.Canvas.EdgeType.AA);");
        FALLBACKS.put("android.graphics.Canvas.quickReject(Landroid/graphics/Path;)Z", "return self.quickReject(a0, android.graphics.Canvas.EdgeType.AA);");
        FALLBACKS.put("android.graphics.Canvas.quickReject(Landroid/graphics/RectF;)Z", "return self.quickReject(a0, android.graphics.Canvas.EdgeType.AA);");
        FALLBACKS.put("android.graphics.Outline.setPath", "Fallbacks.setPath(self, a0);");
        FALLBACKS.put("android.graphics.drawable.Icon.createWithAdaptiveBitmapContentUri", "return android.graphics.drawable.Icon.createWithContentUri(a0);");
        FALLBACKS.put("android.app.Notification.Action.Builder.setAuthenticationRequired", "return self;");
        FALLBACKS.put("android.app.Notification.BigPictureStyle.bigPicture", "return self;");
        FALLBACKS.put("android.app.Notification.BigPictureStyle.setContentDescription", "return self;");
        FALLBACKS.put("android.app.Notification.BigPictureStyle.showBigPictureWhenCollapsed", "return self;");
        FALLBACKS.put("android.app.job.JobInfo.Builder.setExpedited", "return self;");
        FALLBACKS.put("android.app.ActivityManager.getHistoricalProcessExitReasons", "return java.util.Collections.emptyList();");
        FALLBACKS.put("android.os.StrictMode.VmPolicy.Builder.permitUnsafeIntentLaunch", "return self;");
        FALLBACKS.put("android.os.UserManager.isUserForeground", "return true;");
        FALLBACKS.put("android.location.Location.isMock", "return self.isFromMockProvider();");
        FALLBACKS.put("android.net.NetworkRequest.canBeSatisfiedBy", "return Fallbacks.canBeSatisfiedBy(self, a0);");
        FALLBACKS.put("android.net.NetworkRequest.getCapabilities", "return Fallbacks.capabilities(self);");
        FALLBACKS.put("android.net.NetworkRequest.getTransportTypes", "return Fallbacks.transportTypes(self);");
        FALLBACKS.put("android.system.Os.memfd_create", "throw new android.system.ErrnoException(\"memfd_create\", android.system.OsConstants.ENOSYS);");
        FALLBACKS.put("android.view.DisplayCutout.getWaterfallInsets", "return android.graphics.Insets.NONE;");
        FALLBACKS.put("android.view.SoundEffectConstants.getConstantForFocusDirection", "return android.view.SoundEffectConstants.getContantForFocusDirection(a0);");
        FALLBACKS.put("android.view.Window.setDecorFitsSystemWindows", "Fallbacks.setDecorFitsSystemWindows(self, a0);");
        FALLBACKS.put("android.view.WindowInsets.Type.statusBars", "return 1;");
        FALLBACKS.put("android.view.WindowInsets.Type.navigationBars", "return 1 << 1;");
        FALLBACKS.put("android.view.WindowInsets.Type.captionBar", "return 1 << 2;");
        FALLBACKS.put("android.view.WindowInsets.Type.ime", "return 1 << 3;");
        FALLBACKS.put("android.view.WindowInsets.Type.systemGestures", "return 1 << 4;");
        FALLBACKS.put("android.view.WindowInsets.Type.mandatorySystemGestures", "return 1 << 5;");
        FALLBACKS.put("android.view.WindowInsets.Type.tappableElement", "return 1 << 6;");
        FALLBACKS.put("android.view.WindowInsets.Type.displayCutout", "return 1 << 7;");
        FALLBACKS.put("android.view.WindowInsets.Type.systemBars", "return 1 | 1 << 1 | 1 << 2;");
        FALLBACKS.put("android.view.WindowInsets.getInsets", "return Fallbacks.insets(self, a0, false);");
        FALLBACKS.put("android.view.WindowInsets.getInsetsIgnoringVisibility", "return Fallbacks.insets(self, a0, true);");
        FALLBACKS.put("android.view.WindowInsets.isVisible", "return Fallbacks.isVisible(self, a0);");
        FALLBACKS.put("android.view.WindowManager.getCurrentWindowMetrics", "return Fallbacks.windowMetrics(self);");
        FALLBACKS.put("android.widget.EdgeEffect.onPullDistance", "self.onPull(a0, a1); return a0;");
        FALLBACKS.put("android.icu.number.NumberFormatter.withLocale", "return Fallbacks.Percent.withLocale(a0);");
        FALLBACKS.put("android.icu.number.LocalizedNumberFormatter.unit", "return Fallbacks.Percent.unit(self, a0);");
        FALLBACKS.put("android.icu.number.LocalizedNumberFormatter.format", "return Fallbacks.Percent.format(self, a0);");
        FALLBACKS.put("android.icu.number.FormattedNumber.toString", "return Fallbacks.Percent.text(self);");
        // Fields (getters): Owner.get_NAME
        FALLBACKS.put("android.view.WindowInsets.get_CONSUMED", "return Fallbacks.consumedInsets();");
        FALLBACKS.put("android.content.res.Configuration.get_fontWeightAdjustment", "return Integer.MAX_VALUE;");
        FALLBACKS.put("android.icu.util.MeasureUnit.get_PERCENT", "return Fallbacks.Percent.UNIT;");
        // Constructors (factories): Owner.new
        FALLBACKS.put("android.view.accessibility.AccessibilityEvent.new", "return android.view.accessibility.AccessibilityEvent.obtain(a0);");
        FALLBACKS.put("android.widget.EdgeEffect.new", "return new android.widget.EdgeEffect(a0);");

        // Stand-in members with real behaviour. key: "Class.name" -> body.
        STUB_BODIES.put("android.view.WindowMetrics.getBounds", "return new android.graphics.Rect(bounds);");
        STUB_BODIES.put("android.view.WindowMetrics.getWindowInsets", "return insets;");
        STUB_BODIES.put("android.view.WindowMetrics.getDensity", "return android.content.res.Resources.getSystem().getDisplayMetrics().density;");
        STUB_BODIES.put("android.content.pm.InstallSourceInfo.getInstallingPackageName", "return installer;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.<init>", "this.typeMask = a0; this.interpolator = a1; this.duration = a2;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.getTypeMask", "return typeMask;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.getDurationMillis", "return duration;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.getFraction", "return fraction;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.setFraction", "this.fraction = a0;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.getInterpolatedFraction", "return interpolator == null ? fraction : interpolator.getInterpolation(fraction);");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.getAlpha", "return alpha;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.Bounds.<init>", "this.lower = a0; this.upper = a1;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.Bounds.getLowerBound", "return lower;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.Bounds.getUpperBound", "return upper;");
        STUB_BODIES.put("android.view.WindowInsetsAnimation.Callback.<init>", "this.mode = a0;");
        STUB_BODIES.put("android.media.MediaRouter2.getInstance", "return new MediaRouter2();");
        STUB_BODIES.put("android.media.RouteDiscoveryPreference.Builder.build", "return new RouteDiscoveryPreference();");
        STUB_BODIES.put("android.view.translation.ViewTranslationRequest.Builder.build", "return new ViewTranslationRequest();");
        // Maps calls getClass() on the result (a null check), then reads the glyphs: no glyphs instead of null.
        STUB_BODIES.put("android.graphics.text.TextRunShaper.shapeTextRun", "return new PositionedGlyphs();");
        STUB_BODIES.put("android.content.res.loader.ResourcesProvider.loadFromTable", "throw new java.io.IOException(\"Not on Android 10\");");
    }
    /** Hand-written shims appended to Api.java (see there). */
    static final String EXTRA = String.join("\n",
            "",
            "    // ---- Hand-written (Gen.EXTRA): older members that Maps calls with values only newer Android knows ----",
            "",
            "    /**",
            "     * android.net.NetworkRequest.Builder.addCapability with a capability newer than this Android (such as",
            "     * NOT_VCN_MANAGED, 28, from Android 12), which throws IllegalArgumentException there: it is left out.",
            "     */",
            "    public static android.net.NetworkRequest.Builder NetworkRequest_Builder_addCapability(android.net.NetworkRequest.Builder self, int a0) {",
            "        try {",
            "            return self.addCapability(a0);",
            "        } catch (IllegalArgumentException unknownHere) {",
            "            return self;",
            "        }",
            "    }",
            "",
            "    /** android.net.NetworkRequest.Builder.removeCapability, the same way: a capability this Android lacks is never there. */",
            "    public static android.net.NetworkRequest.Builder NetworkRequest_Builder_removeCapability(android.net.NetworkRequest.Builder self, int a0) {",
            "        try {",
            "            return self.removeCapability(a0);",
            "        } catch (IllegalArgumentException unknownHere) {",
            "            return self;",
            "        }",
            "    }",
            "");

    static final Map<String, String> STUB_FIELDS = new LinkedHashMap<>();
    static {
        STUB_FIELDS.put("android.view.WindowMetrics", "private android.graphics.Rect bounds = new android.graphics.Rect(); private android.view.WindowInsets insets;\n    public WindowMetrics(android.graphics.Rect a0, android.view.WindowInsets a1) { bounds = a0; insets = a1; }");
        STUB_FIELDS.put("android.content.pm.InstallSourceInfo", "private String installer;\n    /** Android 10 only: made by the compatibility layer from PackageManager.getInstallerPackageName. */\n    public InstallSourceInfo(String installer) { this.installer = installer; }");
        STUB_FIELDS.put("android.view.WindowInsetsAnimation", "private int typeMask; private android.view.animation.Interpolator interpolator; private long duration; private float fraction; private float alpha = 1f;");
        STUB_FIELDS.put("android.view.WindowInsetsAnimation.Bounds", "private android.graphics.Insets lower = android.graphics.Insets.NONE, upper = android.graphics.Insets.NONE;");
        STUB_FIELDS.put("android.view.WindowInsetsAnimation.Callback", "public static final int DISPATCH_MODE_STOP = 0; public static final int DISPATCH_MODE_CONTINUE_ON_SUBTREE = 1; private int mode;\n    public final int getDispatchMode() { return mode; }");
    }
    static {
        STUB_FIELDS.put("android.content.res.loader.ResourcesProvider", "public void close() {}");
    }
    static final Set<String> INTERFACES = new HashSet<>(Arrays.asList(
            "android.content.res.loader.AssetsProvider", "android.view.ScrollCaptureCallback",
            "android.view.translation.ViewTranslationCallback"));
    static final Set<String> ABSTRACT = new HashSet<>(Arrays.asList(
            "android.media.MediaRouter2.RouteCallback", "android.media.MediaRouter2.TransferCallback",
            "android.media.MediaRouter2.ControllerCallback", "android.view.WindowInsetsAnimation.Callback",
            "android.app.ServiceStartNotAllowedException"));

    /** Stand-ins whose outer class exists on Android 10 are top-level classes named Outer$Inner. */
    static final Set<String> DOLLAR = new HashSet<>();
    static final Set<String> DOLLAR_NAMES = new HashSet<>();

    static class Member {
        String kind, owner, name, desc, how; int since; boolean missing;
    }

    public static void main(String[] args) throws Exception {
        List<Member> members = new ArrayList<>();
        Map<String, String[]> classes = new TreeMap<>();
        for (String line : Files.readAllLines(Paths.get(args[0]))) {
            String[] f = line.trim().split(" ");
            if (f[0].equals("C")) {
                classes.put(javaName(f[1]), Arrays.copyOfRange(f, 2, f.length));
                DOLLAR.add(f[1]);
                continue;
            }
            Member m = new Member();
            m.kind = f[0]; m.owner = f[1]; m.name = f[2]; m.desc = f[3]; m.since = Integer.parseInt(f[4]);
            m.missing = f[5].equals("1"); m.how = f[6];
            members.add(m);
        }
        for (String d : DOLLAR) {
            String c = javaName(d);
            int dot = c.lastIndexOf('.');
            if (dot > 0 && d.contains("$") && !classes.containsKey(javaNameDot(d).substring(0, javaNameDot(d).lastIndexOf('.')))) DOLLAR_NAMES.add(d);
        }
        Map<String, String[]> rekeyed = new TreeMap<>();
        for (String d : DOLLAR) rekeyed.put(javaName(d), classes.get(javaNameDot(d)));
        classes = rekeyed;
        Path out = Paths.get(args[1]);
        writeApi(members, out);
        writeStubs(members, classes, out);
    }

    // ---- Api.java ----

    static void writeApi(List<Member> members, Path out) throws Exception {
        StringBuilder s = new StringBuilder();
        s.append("package app.mapsvoice.mapscompat;\n\n")
                .append("import android.os.Build;\n\n")
                .append("/**\n")
                .append(" * Android 11 and 12 members that Google Maps uses without checking the Android version, for Android 10.\n")
                .append(" * The \"Android 10 support\" patch points every such call in Maps at the shim here with the same name\n")
                .append(" * (Owner_member; fields Owner_get_FIELD; constructors Owner_new), which uses the member where Android has it and an\n")
                .append(" * Android 10 fallback below its API level. Generated by tools/mapscompat (members.py, Gen.java); fallbacks in\n")
                .append(" * Fallbacks.java.\n")
                .append(" */\n")
                .append("@SuppressWarnings({\"deprecation\", \"unused\", \"NewApi\"})\n")
                .append("public final class Api {\n    private Api() {}\n");
        TreeMap<String, String> shims = new TreeMap<>();
        for (Member m : members) {
            if (m.missing) continue;
            String code = shim(m);
            if (code != null) shims.put(shimName(m) + m.desc + m.how, code);
        }
        for (String code : shims.values()) s.append('\n').append(code);
        s.append(EXTRA);
        s.append("}\n");
        write(out.resolve("app/mapsvoice/mapscompat/Api.java"), s.toString());
    }

    static String shimName(Member m) {
        String simple = m.owner.substring(m.owner.lastIndexOf('/') + 1, m.owner.length() - 1).replace('$', '_');
        if (m.kind.equals("F")) return simple + "_get_" + m.name;
        if (m.name.equals("<init>")) return simple + "_new";
        return simple + "_" + m.name;
    }

    static String shim(Member m) throws Exception {
        String owner = javaName(m.owner);
        String key = owner + "." + (m.kind.equals("F") ? "get_" + m.name : m.name.equals("<init>") ? "new" : m.name);
        String fallback = FALLBACKS.containsKey(key + m.desc) ? FALLBACKS.get(key + m.desc) : FALLBACKS.get(key);
        StringBuilder s = new StringBuilder();
        if (m.kind.equals("F")) {
            String type = javaType(m.desc);
            boolean isStatic = m.how.contains("sget");
            if (m.how.contains("put")) return null;
            s.append("    /** ").append(owner).append('.').append(m.name).append(", API ").append(m.since).append(". */\n");
            s.append("    public static ").append(type).append(' ').append(shimName(m)).append('(')
                    .append(isStatic ? "" : owner + " self").append(") {\n");
            s.append("        if (Build.VERSION.SDK_INT >= ").append(m.since).append(") return ")
                    .append(isStatic ? owner : "self").append('.').append(m.name).append(";\n");
            s.append("        ").append(fallback != null ? fallback : "return " + defaultValue(type) + ";").append('\n');
            s.append("    }\n");
            return s.toString();
        }
        List<String> params = paramTypes(m.desc);
        String ret = javaType(m.desc.substring(m.desc.indexOf(')') + 1));
        boolean isStatic = m.how.contains("static");
        boolean ctor = m.name.equals("<init>");
        Class<?> c = Class.forName(owner.contains(".") ? binaryName(m.owner) : owner, false, Gen.class.getClassLoader());
        Class<?>[] pc = new Class<?>[params.size()];
        for (int i = 0; i < pc.length; i++) pc[i] = classOf(paramDescs(m.desc).get(i));
        Class<?>[] exceptions;
        if (ctor) exceptions = c.getConstructor(pc).getExceptionTypes();
        else exceptions = findMethod(c, m.name, pc).getExceptionTypes();
        StringBuilder sig = new StringBuilder(), call = new StringBuilder();
        if (!isStatic && !ctor) sig.append(owner).append(" self");
        for (int i = 0; i < params.size(); i++) {
            if (sig.length() > 0) sig.append(", ");
            sig.append(params.get(i)).append(" a").append(i);
            if (i > 0) call.append(", ");
            call.append('a').append(i);
        }
        String retType = ctor ? owner : ret;
        s.append("    /** ").append(owner).append(ctor ? "(...)" : "." + m.name).append(", API ").append(m.since).append(". */\n");
        s.append("    public static ").append(retType).append(' ').append(shimName(m)).append('(').append(sig).append(')');
        List<String> checked = new ArrayList<>();
        for (Class<?> e : exceptions) {
            if (!RuntimeException.class.isAssignableFrom(e) && !Error.class.isAssignableFrom(e)) checked.add(e.getName().replace('$', '.'));
        }
        if (!checked.isEmpty()) s.append(" throws ").append(String.join(", ", checked));
        s.append(" {\n");
        String target = ctor ? "new " + owner + "(" + call + ")" : (isStatic ? owner : "self") + "." + m.name + "(" + call + ")";
        boolean isVoid = retType.equals("void");
        s.append("        if (Build.VERSION.SDK_INT >= ").append(m.since).append(") ");
        if (isVoid) s.append("{\n            ").append(target).append(";\n            return;\n        }\n");
        else s.append("return ").append(target).append(";\n");
        if (fallback != null) s.append("        ").append(fallback).append('\n');
        else if (!isVoid) s.append("        return ").append(defaultValue(retType)).append(";\n");
        s.append("    }\n");
        return s.toString();
    }

    static Method findMethod(Class<?> c, String name, Class<?>[] pc) throws Exception {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try { return k.getDeclaredMethod(name, pc); } catch (NoSuchMethodException ignored) { }
        }
        for (Class<?> i : c.getInterfaces()) {
            try { return i.getMethod(name, pc); } catch (NoSuchMethodException ignored) { }
        }
        return c.getMethod(name, pc);
    }

    // ---- stand-in classes ----

    static void writeStubs(List<Member> members, Map<String, String[]> classes, Path out) throws Exception {
        // Top-level stand-ins (and nested ones whose outer class is missing too, which go inside it).
        Map<String, List<Member>> byClass = new TreeMap<>();
        for (String c : classes.keySet()) byClass.put(c, new ArrayList<>());
        for (Member m : members) {
            if (m.missing && byClass.containsKey(javaName(m.owner))) byClass.get(javaName(m.owner)).add(m);
        }
        Map<String, String> binary = new HashMap<>();
        for (String[] ignored : classes.values()) { }
        for (Member m : members) binary.put(javaName(m.owner), m.owner);
        for (String c : classes.keySet()) {
            String outer = outerOf(c, classes);
            if (outer != null) continue;   // written inside its outer class
            String pkg = c.substring(0, c.lastIndexOf('.', c.indexOf('$') < 0 ? c.length() : c.length()));
            String bin = binaryOf(c, classes);
            String pkgName = bin.substring(0, bin.lastIndexOf('.'));
            String fileName = bin.substring(bin.lastIndexOf('.') + 1);   // e.g. Notification$CallStyle
            StringBuilder s = new StringBuilder();
            s.append("package ").append(pkgName).append(";\n\n");
            s.append("/**\n * Android 10 stand-in for ").append(c).append(" (API ").append(classes.get(c)[0])
                    .append("), which Android 10 lacks. Generated by tools/mapscompat;\n * newer Android ignores it and uses its own.\n */\n");
            s.append("@SuppressWarnings({\"unused\", \"deprecation\"})\n");
            appendClass(s, c, fileName, classes, byClass, "");
            write(out.resolve(pkgName.replace('.', '/') + "/" + fileName + ".java"), s.toString());
        }
    }

    static String outerOf(String c, Map<String, String[]> classes) {
        // c is a Java name like android.media.MediaRouter2.RouteCallback; its outer is missing if it is a stand-in.
        int dot = c.lastIndexOf('.');
        String outer = c.substring(0, dot);
        return classes.containsKey(outer) ? outer : null;
    }

    static String binaryOf(String c, Map<String, String[]> classes) {
        // android.app.Notification.CallStyle -> android.app.Notification$CallStyle (the outer exists on Android 10)
        try {
            Class<?> k = Class.forName(c, false, Gen.class.getClassLoader());
            return k.getName();
        } catch (ClassNotFoundException e) {
            int dot = c.lastIndexOf('.');
            return binaryOf(c.substring(0, dot), classes) + "$" + c.substring(dot + 1);
        }
    }

    static Class<?> real(String c) {
        try {
            return Class.forName(binaryOfQuiet(c), false, Gen.class.getClassLoader());
        } catch (Exception e) { return null; }
    }

    static String binaryOfQuiet(String c) {
        for (int i = 0; i < 4; i++) {
            try { Class.forName(c, false, Gen.class.getClassLoader()); return c; } catch (Throwable ignored) { }
            int dot = c.lastIndexOf('.');
            if (dot < 0) break;
            c = c.substring(0, dot) + "$" + c.substring(dot + 1);
        }
        return c;
    }

    static void appendClass(StringBuilder s, String c, String simpleName, Map<String, String[]> classes,
                            Map<String, List<Member>> byClass, String indent) throws Exception {
        String[] info = classes.get(c);
        String sup = info.length > 1 ? javaName(info[1]) : "java.lang.Object";
        boolean isInterface = INTERFACES.contains(c);
        boolean isNested = !indent.isEmpty();
        s.append(indent).append("public ").append(isNested ? "static " : "")
                .append(isInterface ? "interface " : ABSTRACT.contains(c) ? "abstract class " : "class ").append(simpleName);
        if (!isInterface && !sup.equals("java.lang.Object")) s.append(" extends ").append(sup);
        List<String> ifaces = new ArrayList<>();
        for (int i = 2; i < info.length; i++) {
            String n = javaName(info[i]);
            if (n.equals("android.os.Parcelable") || n.equals("android.icu.text.FormattedValue")) continue;   // not needed
            ifaces.add(n);
        }
        if (!ifaces.isEmpty()) s.append(isInterface ? " extends " : " implements ").append(String.join(", ", ifaces));
        s.append(" {\n");
        String in = indent + "    ";
        if (STUB_FIELDS.containsKey(c)) s.append(in).append(STUB_FIELDS.get(c)).append('\n');
        boolean hasNoArg = false;
        Set<String> written = new HashSet<>();
        Class<?> realClass = real(c);
        for (Member m : byClass.get(c)) {
            if (m.kind.equals("F")) continue;   // fields of a stand-in are Maps' own (subclass), never framework ones
            if (SKIP.contains(c + "." + m.name)) continue;
            if (!written.add(m.name + m.desc)) continue;
            List<String> params = paramTypes(m.desc);
            StringBuilder sig = new StringBuilder();
            for (int i = 0; i < params.size(); i++) {
                if (i > 0) sig.append(", ");
                sig.append(params.get(i)).append(" a").append(i);
            }
            String body = STUB_BODIES.get(c + "." + m.name);
            String throwsClause = "";
            if (realClass != null && !m.name.equals("<init>")) {
                try {
                    Class<?>[] pc = new Class<?>[params.size()];
                    for (int i = 0; i < pc.length; i++) pc[i] = classOf(paramDescs(m.desc).get(i));
                    Method rm = findMethod(realClass, m.name, pc);
                    List<String> checked = new ArrayList<>();
                    for (Class<?> e : rm.getExceptionTypes()) {
                        if (!RuntimeException.class.isAssignableFrom(e) && !Error.class.isAssignableFrom(e)) checked.add(e.getName());
                    }
                    if (!checked.isEmpty()) throwsClause = " throws " + String.join(", ", checked);
                } catch (Throwable ignored) { }
            }
            if (m.name.equals("<init>")) {
                if (params.isEmpty()) hasNoArg = true;
                s.append(in).append("public ").append(simpleName).append('(').append(sig).append(") {")
                        .append(body != null ? " " + body + " " : "").append("}\n");
                continue;
            }
            String ret = javaType(m.desc.substring(m.desc.indexOf(')') + 1));
            boolean isStatic = m.how.contains("static");
            if (isInterface) {
                s.append(in).append(ret).append(' ').append(m.name).append('(').append(sig).append(')').append(throwsClause).append(";\n");
                continue;
            }
            s.append(in).append("public ").append(isStatic ? "static " : "").append(ret).append(' ').append(m.name)
                    .append('(').append(sig).append(')').append(throwsClause).append(" { ");
            if (body != null) s.append(body);
            else if (!ret.equals("void")) s.append("return ").append(defaultValue(ret)).append(';');
            s.append(" }\n");
        }
        if (!isInterface && !hasNoArg) s.append(in).append("public ").append(simpleName).append("() {}\n");
        // Nested stand-ins whose outer class is this one.
        for (String n : classes.keySet()) {
            if (n.startsWith(c + ".") && n.lastIndexOf('.') == c.length()) {
                s.append('\n');
                appendClass(s, n, n.substring(c.length() + 1), classes, byClass, in);
            }
        }
        s.append(indent).append("}\n");
    }

    // ---- types ----

    static String javaName(String desc) {
        if (DOLLAR_NAMES.contains(desc)) return desc.substring(1, desc.length() - 1).replace('/', '.');
        return desc.substring(1, desc.length() - 1).replace('/', '.').replace('$', '.');
    }

    static String javaNameDot(String desc) {
        return desc.substring(1, desc.length() - 1).replace('/', '.').replace('$', '.');
    }

    static String binaryName(String desc) {
        return desc.substring(1, desc.length() - 1).replace('/', '.');
    }

    static List<String> paramDescs(String desc) {
        List<String> out = new ArrayList<>();
        String p = desc.substring(1, desc.indexOf(')'));
        int i = 0;
        while (i < p.length()) {
            int start = i;
            while (p.charAt(i) == '[') i++;
            if (p.charAt(i) == 'L') i = p.indexOf(';', i);
            i++;
            out.add(p.substring(start, i));
        }
        return out;
    }

    static List<String> paramTypes(String desc) {
        List<String> out = new ArrayList<>();
        for (String d : paramDescs(desc)) out.add(javaType(d));
        return out;
    }

    static String javaType(String d) {
        switch (d.charAt(0)) {
            case 'V': return "void";
            case 'Z': return "boolean";
            case 'B': return "byte";
            case 'S': return "short";
            case 'C': return "char";
            case 'I': return "int";
            case 'J': return "long";
            case 'F': return "float";
            case 'D': return "double";
            case '[': return javaType(d.substring(1)) + "[]";
            default: return javaName(d);
        }
    }

    static Class<?> classOf(String d) throws Exception {
        switch (d.charAt(0)) {
            case 'Z': return boolean.class;
            case 'B': return byte.class;
            case 'S': return short.class;
            case 'C': return char.class;
            case 'I': return int.class;
            case 'J': return long.class;
            case 'F': return float.class;
            case 'D': return double.class;
            case '[': return Class.forName(d.replace('/', '.'), false, Gen.class.getClassLoader());
            default: return Class.forName(binaryName(d), false, Gen.class.getClassLoader());
        }
    }

    static String defaultValue(String type) {
        switch (type) {
            case "boolean": return "false";
            case "byte": case "short": case "char": case "int": return "0";
            case "long": return "0L";
            case "float": return "0f";
            case "double": return "0d";
            case "java.util.List": return "java.util.Collections.emptyList()";
            case "java.util.Set": return "java.util.Collections.emptySet()";
            case "java.util.Map": return "java.util.Collections.emptyMap()";
            default:
                if (type.endsWith("[]")) return "new " + type.substring(0, type.length() - 2) + "[0]";
                return "null";
        }
    }

    static void write(Path p, String s) throws IOException {
        Files.createDirectories(p.getParent());
        Files.write(p, s.getBytes("UTF-8"));
    }
}
