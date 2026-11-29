import dalvik.system.DexFile;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.json.JSONObject;

/**
 * The obfuscated names the patches matched in a patched APK, from its assets/lurk/locators.json (keys like
 * twitch.match.chat_restriction, values like Lyn6; or Lyn6;->b(...)Lz; or Lyn6;->c:Lz;), and structural lookups for
 * the classes no patch names: by supertype, constructor, field types or a constant, among the APK's classes.
 *
 * Nothing here falls back to a name written into a probe. An APK without the file, a missing key and a lookup that
 * finds no class or more than one all end the probe with a message that says which.
 */
final class ProbeLocators {
    private static JSONObject locators;
    private static String source;
    private static List<Class<?>> classes;

    private ProbeLocators() { }

    /** Reads the APK's locators. */
    static void load(String apk) {
        source = apk;
        try (ZipFile zip = new ZipFile(apk)) {
            ZipEntry entry = zip.getEntry("assets/lurk/locators.json");
            if (entry == null) throw new IllegalStateException(apk + " has no assets/lurk/locators.json: not a Lurk build with its settings patch");
            try (InputStream input = zip.getInputStream(entry); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                for (int count; (count = input.read(buffer)) != -1; ) output.write(buffer, 0, count);
                locators = new JSONObject(output.toString("UTF-8"));
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Unreadable locators in " + apk, e);
        }
    }

    /** Whether the APK has the locator [key]: for a probe that skips a patch the APK was built without. */
    static boolean has(String key) {
        return loaded().has(key);
    }

    private static JSONObject loaded() {
        if (locators == null) throw new IllegalStateException("ProbeLocators.load(apk) was not called");
        return locators;
    }

    private static String value(String key) {
        String value = loaded().optString(key, null);
        if (value == null) {
            throw new IllegalStateException("No locator " + key + " in " + source
                + ": the APK lacks the patch that records it, or the patch no longer does");
        }
        return value;
    }

    private static String member(String key, char separator) {
        String value = value(key);
        int arrow = value.indexOf("->");
        if (arrow < 0 || value.indexOf(separator, arrow) < 0) {
            throw new IllegalStateException("Locator " + key + " is " + value + ", not a " + (separator == '(' ? "method" : "field"));
        }
        return value;
    }

    private static String javaName(String descriptor, String key) {
        if (!descriptor.startsWith("L") || !descriptor.endsWith(";")) {
            throw new IllegalStateException("Locator " + key + " names " + descriptor + ", not a class");
        }
        return descriptor.substring(1, descriptor.length() - 1).replace('/', '.');
    }

    /** The class of [key] (a type, or a member's defining class) as a Java name. */
    static String type(String key) {
        String value = value(key);
        return javaName(value.contains("->") ? value.substring(0, value.indexOf("->")) : value, key);
    }

    /** The class of [key], loaded without initialising it. */
    static Class<?> typeClass(String key) {
        return load(type(key), key);
    }

    /** The method name of the method locator [key]. */
    static String method(String key) {
        String value = member(key, '(');
        return value.substring(value.indexOf("->") + 2, value.indexOf('('));
    }

    /** The Java names of the parameter types of the method locator [key]; primitives and arrays as descriptors. */
    static List<String> parameters(String key) {
        String value = member(key, '(');
        String list = value.substring(value.indexOf('(') + 1, value.indexOf(')'));
        List<String> names = new ArrayList<>();
        for (int at = 0; at < list.length(); ) {
            int end = at;
            while (list.charAt(end) == '[') end++;
            end = list.charAt(end) == 'L' ? list.indexOf(';', end) + 1 : end + 1;
            String descriptor = list.substring(at, end);
            names.add(descriptor.startsWith("L") ? javaName(descriptor, key) : descriptor);
            at = end;
        }
        return names;
    }

    /** Parameter [index] of the method locator [key], which must be a class, loaded. */
    static Class<?> parameterClass(String key, int index) {
        List<String> names = parameters(key);
        if (index >= names.size()) throw new IllegalStateException("Locator " + key + " has " + names.size() + " parameters");
        return load(names.get(index), key);
    }

    /** The Java name of the return type of the method locator [key], which must be a class. */
    static String returnType(String key) {
        String value = member(key, '(');
        return javaName(value.substring(value.indexOf(')') + 1), key);
    }

    /** The Java name of the type of the field locator [key] (Lx;->name:Ltype;). */
    static String fieldType(String key) {
        String value = member(key, ':');
        return javaName(value.substring(value.indexOf(':') + 1), key);
    }

    /** The field name of the field locator [key] (Lx;->name:Ltype;). */
    static String field(String key) {
        String value = member(key, ':');
        return value.substring(value.indexOf("->") + 2, value.indexOf(':'));
    }

    /** The declared field the field locator [key] names, accessible. */
    static Field fieldOf(String key) {
        try {
            Field field = typeClass(key).getDeclaredField(field(key));
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("Locator " + key + " names a field the class doesn't have: " + value(key), e);
        }
    }

    private static Class<?> load(String name, String key) {
        try {
            return Class.forName(name, false, ProbeLocators.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Locator " + key + " names " + name + ", which the APK doesn't have", e);
        }
    }

    /**
     * The APK's classes that R8 renamed into the default package, loaded without initialising: where a probe looks
     * for a class by what it is rather than by a name. A few tenths of a second, once per probe.
     */
    static List<Class<?>> obfuscated() {
        if (classes != null) return classes;
        if (source == null) throw new IllegalStateException("ProbeLocators.load(apk) was not called");
        List<Class<?>> found = new ArrayList<>();
        try {
            @SuppressWarnings("deprecation") DexFile dex = new DexFile(source);
            for (Enumeration<String> names = dex.entries(); names.hasMoreElements(); ) {
                String name = names.nextElement();
                if (name.indexOf('.') >= 0) continue;
                try {
                    found.add(Class.forName(name, false, ProbeLocators.class.getClassLoader()));
                } catch (Throwable unloadable) {
                    // A class whose supertype isn't in the APK (an optional dependency): never what a probe wants.
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Unreadable classes in " + source, e);
        }
        if (found.size() < 1000) throw new IllegalStateException("Only " + found.size() + " renamed classes in " + source);
        classes = found;
        return found;
    }

    /** The APK's classes whose names start with [prefix] (a package R8 kept, like io.reactivex.), loaded without initialising. */
    static List<Class<?>> inPackage(String prefix) {
        if (source == null) throw new IllegalStateException("ProbeLocators.load(apk) was not called");
        List<Class<?>> found = new ArrayList<>();
        try {
            @SuppressWarnings("deprecation") DexFile dex = new DexFile(source);
            for (Enumeration<String> names = dex.entries(); names.hasMoreElements(); ) {
                String name = names.nextElement();
                if (!name.startsWith(prefix)) continue;
                try {
                    found.add(Class.forName(name, false, ProbeLocators.class.getClassLoader()));
                } catch (Throwable unloadable) {
                    // As in obfuscated().
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Unreadable classes in " + source, e);
        }
        return found;
    }

    /** The one renamed class that [test] accepts; [what] says what was looked for. */
    static Class<?> find(String what, Predicate<Class<?>> test) {
        List<Class<?>> found = all(test);
        if (found.size() != 1) throw new IllegalStateException("Expected one " + what + ", found " + found.size() + ": " + names(found));
        return found.get(0);
    }

    /** Every renamed class that [test] accepts. A class that can't be inspected is not accepted. */
    static List<Class<?>> all(Predicate<Class<?>> test) {
        List<Class<?>> found = new ArrayList<>();
        for (Class<?> type : obfuscated()) {
            try {
                if (test.test(type)) found.add(type);
            } catch (Throwable uninspectable) {
                // getDeclaredFields and the like fail on a class that refers to a missing one.
            }
        }
        return found;
    }

    /** The one concrete subtype of [base] that [test] accepts. */
    static Class<?> subtype(String what, Class<?> base, Predicate<Class<?>> test) {
        return find(what, type -> type != base && base.isAssignableFrom(type) && !Modifier.isAbstract(type.getModifiers()) && test.test(type));
    }

    /** Whether [type] declares a constructor with exactly these parameter types. */
    static boolean constructs(Class<?> type, Class<?>... parameters) {
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (Arrays.equals(constructor.getParameterTypes(), parameters)) return true;
        }
        return false;
    }

    /** An instance of [type] that no constructor ran on: every field null, false or zero. */
    static Object allocate(Class<?> type) {
        try {
            Field theUnsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            return unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, type);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No empty " + type.getName(), e);
        }
    }

    interface Call { Object run() throws Exception; }

    private static final java.util.regex.Pattern NULL_MEMBER = java.util.regex.Pattern.compile(
        "Attempt to (?:read from field|write to field|invoke (?:virtual|interface|direct) method) '\\S+ ([\\w.$]+)\\.[\\w$<>]+[('].*on a null object reference.*",
        java.util.regex.Pattern.DOTALL);

    /**
     * Runs [call], which uses [owner], an empty instance of a class whose dependencies the probe doesn't name (R8
     * merges classes and leaves their fields untyped). Each time the call fails on a null, ART's message names the
     * class whose member was used; an empty instance of that class (a do-nothing proxy for an interface) goes into
     * the empty field, of [owner] or of a dependency already filled in, that gets the call further. Returns the
     * call's result; any other failure is the call's. The call succeeds once, but fails several times first: keep
     * the filled [owner] for calls whose side effects count.
     */
    static Object fillDependencies(Object owner, Call call) throws Exception {
        List<Object> holders = new ArrayList<>();
        holders.add(owner);
        String last = null;
        for (int round = 0; round < 16; round++) {
            String message;
            try {
                return call.run();
            } catch (java.lang.reflect.InvocationTargetException failure) {
                if (!(failure.getCause() instanceof NullPointerException)) throw failure;
                message = String.valueOf(failure.getCause().getMessage());
            }
            java.util.regex.Matcher wanted = NULL_MEMBER.matcher(message);
            if (!wanted.matches()) throw new IllegalStateException("A null the probe can't place: " + message);
            Class<?> type = Class.forName(wanted.group(1), false, ProbeLocators.class.getClassLoader());
            Object value = type.isInterface()
                ? java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, values) -> null)
                : allocate(type);
            boolean placed = false;
            for (Object holder : new ArrayList<>(holders)) {
                for (Field slot : holder.getClass().getDeclaredFields()) {
                    if (placed || Modifier.isStatic(slot.getModifiers()) || !slot.getType().isAssignableFrom(type)) continue;
                    slot.setAccessible(true);
                    if (slot.get(holder) != null) continue;
                    slot.set(holder, value);
                    String next;
                    try {
                        // The call runs once more than it fails: a success here is the result.
                        return call.run();
                    } catch (java.lang.reflect.InvocationTargetException failure) {
                        if (!(failure.getCause() instanceof NullPointerException)) throw failure;
                        next = String.valueOf(failure.getCause().getMessage());
                    }
                    if (message.equals(next)) slot.set(holder, null);
                    else placed = true;
                }
            }
            if (!placed) throw new IllegalStateException("No empty field takes a " + type.getName() + " (" + message + ")");
            if (!type.isInterface()) holders.add(value);
            last = message;
        }
        throw new IllegalStateException("Dependencies still missing after " + holders.size() + " were filled in: " + last);
    }

    /** Whether [type] itself declares a method with this name and exactly these parameter types. */
    static boolean declares(Class<?> type, String name, Class<?>... parameters) {
        try {
            type.getDeclaredMethod(name, parameters);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    /** The one declared instance field of [owner] whose type is exactly [type], accessible. */
    static Field fieldOfType(Class<?> owner, Class<?> type) {
        List<Field> found = fieldsOfType(owner, type);
        if (found.size() != 1) {
            throw new IllegalStateException("Expected one " + type.getName() + " field in " + owner.getName() + ", found " + found.size());
        }
        return found.get(0);
    }

    /** The declared instance fields of [owner] whose type is exactly [type], in declaration order, accessible. */
    static List<Field> fieldsOfType(Class<?> owner, Class<?> type) {
        List<Field> found = new ArrayList<>();
        for (Field field : owner.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != type) continue;
            field.setAccessible(true);
            found.add(field);
        }
        return found;
    }

    /** The one declared method of [owner] with this return type and exactly these parameter types, accessible. */
    static Method methodOf(Class<?> owner, Class<?> returns, Class<?>... parameters) {
        List<Method> found = new ArrayList<>();
        for (Method method : owner.getDeclaredMethods()) {
            if (method.isSynthetic() || method.getReturnType() != returns || !Arrays.equals(method.getParameterTypes(), parameters)) continue;
            method.setAccessible(true);
            found.add(method);
        }
        if (found.size() != 1) {
            throw new IllegalStateException("Expected one " + returns.getName() + " method(" + names(Arrays.asList(parameters)) + ") in "
                + owner.getName() + ", found " + found.size());
        }
        return found.get(0);
    }

    /**
     * [type]'s instance if it is a Kotlin object without state (final, one static field of its own type, no instance
     * fields), else null. Reading it initialises the class, which for such an object only constructs it.
     */
    static Object singleton(Class<?> type) {
        if (!Modifier.isFinal(type.getModifiers()) || type.isEnum() || type.isInterface()) return null;
        Field instance = null;
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) return null;
            if (field.getType() == type) {
                if (instance != null) return null;
                instance = field;
            }
        }
        if (instance == null) return null;
        try {
            instance.setAccessible(true);
            return instance.get(null);
        } catch (Throwable uninitialisable) {
            return null;
        }
    }

    /** The stateless Kotlin objects among the renamed classes that are [base]s (see [singleton]), by class name. */
    static List<Object> singletons(Class<?> base) {
        List<Object> found = new ArrayList<>();
        for (Class<?> type : all(type -> base.isAssignableFrom(type) && type != base)) {
            Object instance = singleton(type);
            if (instance != null) found.add(instance);
        }
        found.sort((a, b) -> a.getClass().getName().compareTo(b.getClass().getName()));
        return found;
    }

    /** The names of [type]'s enum constants (in the order of its fields, not of their ordinals), without initialising it. */
    static List<String> enumNames(Class<?> type) {
        List<String> found = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) if (field.isEnumConstant()) found.add(field.getName());
        return found;
    }

    private static String names(List<Class<?>> types) {
        StringBuilder text = new StringBuilder();
        for (Class<?> type : types.subList(0, Math.min(types.size(), 12))) text.append(text.length() == 0 ? "" : ", ").append(type.getName());
        return types.size() > 12 ? text + ", ..." : text.toString();
    }
}
