// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import java.util.zip.*;

/**
 * Read-only, lazy code index. Names come from DEX, never JADX aliases. Discard after resolution.
 */
public final class DexIndex implements AutoCloseable {
  public static final class Field {
    public String owner, name, type;
    public int access;

    public String key() {
      return owner + "->" + name + ":" + type;
    }

    @Override
    public boolean equals(Object o) {
      return o instanceof Field
          && owner.equals(((Field) o).owner)
          && name.equals(((Field) o).name)
          && type.equals(((Field) o).type);
    }

    @Override
    public int hashCode() {
      return ((owner.hashCode() * 31) + name.hashCode()) * 31 + type.hashCode();
    }
  }

  public static class MethodRef {
    public String owner, name, descriptor, returns;
    public List<String> params;

    public String key() {
      return owner + "->" + name + descriptor;
    }

    @Override
    public boolean equals(Object o) {
      return o instanceof MethodRef
          && owner.equals(((MethodRef) o).owner)
          && name.equals(((MethodRef) o).name)
          && descriptor.equals(((MethodRef) o).descriptor);
    }

    @Override
    public int hashCode() {
      return ((owner.hashCode() * 31) + name.hashCode()) * 31 + descriptor.hashCode();
    }
  }

  public static final class Method extends MethodRef {
    public int access;
    private Unit unit;
    private int codeOffset;
  }

  public static final class Clazz {
    public String name, superName;
    public int access;
    public final List<Field> fields = new ArrayList<>();
    public final List<Method> methods = new ArrayList<>();
  }

  public static final class Code {
    public final List<MethodRef> calls = new ArrayList<>();
    public final List<Field> fieldReads = new ArrayList<>(), fieldWrites = new ArrayList<>();
    public final Set<String> strings = new LinkedHashSet<>(), newTypes = new LinkedHashSet<>();
    public final Set<Integer> integers = new LinkedHashSet<>();
    public final List<Op> ops = new ArrayList<>();
  }

  public static final class Op {
    public int opcode, offset, a, b, c, literal;
    public String string;
    public Field field;
    public MethodRef method;
  }

  private static final class Unit {
    ByteBuffer data;
    String[] strings, types, names;
    String[] protos, returns;
    List<String>[] params;
    Field[] fields;
    MethodRef[] methods;

    int u16(int o) {
      check(o, 2);
      return Short.toUnsignedInt(data.getShort(o));
    }

    int i32(int o) {
      check(o, 4);
      return data.getInt(o);
    }

    void check(int o, int n) {
      if (o < 0 || n < 0 || o > data.limit() - n) throw bad("DEX range");
    }

    int leb(int[] pos) {
      int r = 0;
      for (int s = 0; s < 35; s += 7) {
        check(pos[0], 1);
        int b = data.get(pos[0]++) & 255;
        r |= (b & 127) << s;
        if ((b & 128) == 0) return r;
      }
      throw bad("DEX LEB128");
    }

    String string(int off) {
      int[] p = {off};
      int chars = leb(p);
      if (chars < 0 || chars > data.limit()) throw bad("DEX string size");
      StringBuilder b = new StringBuilder(Math.min(chars, 2048));
      for (int i = 0; i < chars; i++) {
        check(p[0], 1);
        int x = data.get(p[0]++) & 255;
        if ((x & 128) == 0) b.append((char) x);
        else if ((x & 224) == 192) {
          check(p[0], 1);
          b.append((char) (((x & 31) << 6) | (data.get(p[0]++) & 63)));
        } else if ((x & 240) == 224) {
          check(p[0], 2);
          b.append(
              (char) (((x & 15) << 12) | ((data.get(p[0]++) & 63) << 6) | (data.get(p[0]++) & 63)));
        } else throw bad("DEX modified UTF8");
      }
      return b.toString();
    }
  }

  public final List<Clazz> classes = new ArrayList<>();
  public final List<Method> methods = new ArrayList<>();
  private final List<Unit> units = new ArrayList<>();
  private final Map<String, Clazz> classMap = new HashMap<>();
  private final Map<MethodRef, Method> methodMap = new HashMap<>();
  private final Map<MethodRef, Code> codes =
      new LinkedHashMap<MethodRef, Code>(256, 0.75f, true) {
        protected boolean removeEldestEntry(Map.Entry<MethodRef, Code> e) {
          return size() > 256;
        }
      };
  private static final int[] WIDTH = {
    1, 1, 2, 3, 1, 2, 3, 1, 2, 3, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 3, 2, 2, 3, 5, 2, 2, 3, 2, 1, 1, 2,
    2, 1, 2, 2, 3, 3, 3, 1, 1, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 0, 0,
    0, 0, 0, 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
    2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 0, 3, 3, 3, 3, 3, 0, 0, 1, 1, 1, 1, 1,
    1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
    2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
    1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
    2, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 4, 3, 3, 2, 2
  };
  private Set<String> wanted;
  private String[] anchors;
  private String surfaceOwner;
  private String prefKeyOwner, prefKeyName;

  public DexIndex(String[] paths, Set<String> wanted, String... anchors) throws IOException {
    this(paths, wanted, null, null, anchors);
  }

  public DexIndex(
      String[] paths, Set<String> wanted, String prefOwner, String prefName, String... anchors)
      throws IOException {
    this(paths, wanted, prefOwner, prefName, null, anchors);
  }

  public DexIndex(
      String[] paths,
      Set<String> wanted,
      String prefOwner,
      String prefName,
      String surfaceOwner,
      String... anchors)
      throws IOException {
    this.wanted = wanted;
    this.anchors = anchors;
    this.prefKeyOwner = prefOwner;
    this.prefKeyName = prefName;
    this.surfaceOwner = surfaceOwner;
    try {
      for (String path : paths) if (path != null) read(path);
      if (classes.isEmpty()) throw bad("No matching DEX classes");
    } catch (Throwable t) {
      close();
      if (t instanceof IOException) throw (IOException) t;
      throw t;
    }
  }

  public DexIndex(String... paths) throws IOException {
    try {
      for (String path : paths) if (path != null) read(path);
      if (classes.isEmpty()) throw bad("No DEX classes");
    } catch (Throwable t) {
      close();
      if (t instanceof IOException) throw (IOException) t;
      throw t;
    }
  }

  private static IllegalArgumentException bad(String message) {
    return new IllegalArgumentException(message);
  }

  private void read(String path) throws IOException {
    try (ZipFile z = new ZipFile(path)) {
      ArrayList<? extends ZipEntry> entries = Collections.list(z.entries());
      entries.sort(Comparator.comparing(ZipEntry::getName));
      for (ZipEntry e : entries) {
        if (!e.getName().matches("classes(?:[2-9][0-9]*|1[0-9]+)?\\.dex")) continue;
        if (e.getSize() > 256L * 1024 * 1024) throw bad("DEX exceeds memory budget");
        if (e.getSize() < 112 || e.getSize() > Integer.MAX_VALUE) throw bad("DEX size");
        try (InputStream in = z.getInputStream(e)) {
          Unit u = new Unit();
          u.data = ByteBuffer.allocateDirect((int) e.getSize()).order(ByteOrder.LITTLE_ENDIAN);
          byte[] block = new byte[65536];
          int n;
          while ((n = in.read(block)) != -1) {
            if (n > u.data.remaining()) throw bad("DEX size mismatch");
            u.data.put(block, 0, n);
          }
          if (u.data.hasRemaining()) throw bad("DEX truncated");
          ((java.nio.Buffer) u.data).flip();
          parse(u);
          units.add(u);
          if (wanted != null) prune(u);
        }
      }
    }
  }

  private void prune(Unit unit) {
    Set<String> keep = new HashSet<>(wanted);
    for (Method m : methods) if (m.unit != unit) keep.add(m.owner);
    Set<Integer> ids = new HashSet<>();
    for (int i = 0; i < unit.strings.length; i++)
      for (String a : anchors)
        if (unit.strings[i].contains(a)) {
          ids.add(i);
          break;
        }
    for (Method m : methods)
      if (m.unit == unit && !keep.contains(m.owner) && !ids.isEmpty() && scan(m, null, ids))
        keep.add(m.owner);
    if (prefKeyOwner != null) {
      Set<Integer> keyFields = new HashSet<>();
      for (int i = 0; i < unit.fields.length; i++) {
        Field f = unit.fields[i];
        if (f.owner.equals(prefKeyOwner) && f.name.equals(prefKeyName)) keyFields.add(i);
      }
      if (!keyFields.isEmpty())
        for (Method m : methods)
          if (m.unit == unit
              && !keep.contains(m.owner)
              && m.returns.equals("Z")
              && m.params.isEmpty()
              && scan(m, null, null, keyFields)) keep.add(m.owner);
    }
    Set<Integer> qualityKeyIds = new HashSet<>();
    for (int i = 0; i < unit.strings.length; i++)
      if ("user_selected_quality_label_key_new".equals(unit.strings[i])) qualityKeyIds.add(i);
    if (!qualityKeyIds.isEmpty()) {
      Set<String> owners = new HashSet<>();
      for (Method m : methods)
        if (m.unit == unit && scan(m, null, qualityKeyIds)) owners.add(m.owner);
      Set<Integer> fields = new HashSet<>();
      for (int i = 0; i < unit.fields.length; i++)
        if (owners.contains(unit.fields[i].owner)) fields.add(i);
      for (Method m : methods)
        if (m.unit == unit && !keep.contains(m.owner) && scan(m, null, null, fields))
          keep.add(m.owner);
    }
    // Keep only surface runnables holding the manager found by the semantic marker.
    // The small wrappers are not referenced by the manager's field types, so the
    // ordinary transitive index would otherwise discard their run() bytecode.
    if (surfaceOwner != null) {
      String descriptor = "L" + surfaceOwner.replace('.', '/') + ";";
      for (Clazz c : classes) {
        long count = c.fields.stream().filter(f -> (f.access & 8) == 0).count();
        if (count == 1
            && c.fields.stream().anyMatch(f -> (f.access & 8) == 0 && descriptor.equals(f.type))
            && c.methods.stream().anyMatch(m -> m.name.equals("run") && m.descriptor.equals("()V")))
          keep.add(c.name);
      }
    }
    classes.removeIf(
        c -> {
          if (keep.contains(c.name)) return false;
          classMap.remove(c.name);
          return true;
        });
    methods.removeIf(
        m -> {
          if (keep.contains(m.owner)) return false;
          methodMap.remove(m);
          return true;
        });
    boolean retained = false;
    for (Method m : methods)
      if (m.unit == unit) {
        retained = true;
        break;
      }
    if (!retained) units.remove(unit);
    else compact(unit);
  }

  private void compact(Unit u) {
    Set<MethodRef> refs = new HashSet<>();
    Set<Field> fields = new HashSet<>();
    Set<Integer> strings = new HashSet<>(), types = new HashSet<>();
    List<Method> kept = new ArrayList<>();
    long bytes = 16;
    for (Method m : methods)
      if (m.unit == u) {
        kept.add(m);
        refs.add(m);
        if (m.codeOffset != 0) bytes += 16L + 2L * u.i32(m.codeOffset + 12);
        Code code = new Code();
        scan(m, code, null);
        refs.addAll(code.calls);
        fields.addAll(code.fieldReads);
        fields.addAll(code.fieldWrites);
        for (Op op : code.ops) {
          if (op.opcode == 0x1a) strings.add(op.b);
          else if (op.opcode == 0x1b) strings.add(op.b | (op.c << 16));
          if (op.opcode >= 0x22 && op.opcode <= 0x25) types.add(op.b);
        }
      }
    if (bytes > Integer.MAX_VALUE) throw bad("Selected DEX code budget");
    ByteBuffer trimmed = ByteBuffer.allocateDirect((int) bytes).order(ByteOrder.LITTLE_ENDIAN);
    ((java.nio.Buffer) trimmed).position(16);
    byte[] block = new byte[65536];
    for (Method m : kept)
      if (m.codeOffset != 0) {
        int n = 16 + 2 * u.i32(m.codeOffset + 12), old = m.codeOffset;
        m.codeOffset = trimmed.position();
        ByteBuffer source = u.data.duplicate();
        ((java.nio.Buffer) source).position(old);
        ((java.nio.Buffer) source).limit(old + n);
        while (source.hasRemaining()) {
          int count = Math.min(block.length, source.remaining());
          source.get(block, 0, count);
          trimmed.put(block, 0, count);
        }
      }
    ((java.nio.Buffer) trimmed).flip();
    u.data = trimmed;
    for (int i = 0; i < u.methods.length; i++)
      if (!refs.contains(u.methods[i])) u.methods[i] = null;
    for (int i = 0; i < u.fields.length; i++) if (!fields.contains(u.fields[i])) u.fields[i] = null;
    for (int i = 0; i < u.strings.length; i++) if (!strings.contains(i)) u.strings[i] = null;
    for (int i = 0; i < u.types.length; i++)
      if (!types.contains(i)) {
        u.types[i] = null;
        u.names[i] = null;
      }
    u.protos = null;
    u.returns = null;
    u.params = null;
  }

  @SuppressWarnings("unchecked")
  private void parse(Unit u) {
    u.check(0, 112);
    if (u.data.get(0) != 'd'
        || u.data.get(1) != 'e'
        || u.data.get(2) != 'x'
        || u.data.get(3) != '\n'
        || u.i32(40) != 0x12345678) throw bad("Unsupported DEX format");
    String version =
        new String(
            new byte[] {u.data.get(4), u.data.get(5), u.data.get(6)},
            java.nio.charset.StandardCharsets.US_ASCII);
    if (!Arrays.asList("035", "037", "038", "039", "040").contains(version))
      throw bad("Unsupported DEX version " + version);
    int count = u.i32(56), off = u.i32(60);
    u.check(off, Math.multiplyExact(count, 4));
    u.strings = new String[count];
    for (int i = 0; i < count; i++) u.strings[i] = u.string(u.i32(off + 4 * i));
    count = u.i32(64);
    off = u.i32(68);
    u.check(off, Math.multiplyExact(count, 4));
    u.types = new String[count];
    u.names = new String[count];
    for (int i = 0; i < count; i++) {
      u.types[i] = u.strings[u.i32(off + 4 * i)];
      u.names[i] = typeName(u.types[i]);
    }
    count = u.i32(72);
    off = u.i32(76);
    u.check(off, Math.multiplyExact(count, 12));
    u.protos = new String[count];
    u.returns = new String[count];
    u.params = (List<String>[]) new List<?>[count];
    for (int i = 0; i < count; i++) {
      int b = off + 12 * i, po = u.i32(b + 8);
      StringBuilder s = new StringBuilder("(");
      ArrayList<String> pars = new ArrayList<>();
      if (po != 0) {
        int n = u.i32(po);
        u.check(po + 4, Math.multiplyExact(n, 2));
        for (int j = 0; j < n; j++) {
          String type = u.types[u.u16(po + 4 + 2 * j)];
          s.append(type);
          pars.add(type);
        }
      }
      u.returns[i] = u.types[u.i32(b + 4)];
      u.params[i] = Collections.unmodifiableList(pars);
      u.protos[i] = s.append(')').append(u.returns[i]).toString();
    }
    count = u.i32(80);
    off = u.i32(84);
    u.check(off, Math.multiplyExact(count, 8));
    u.fields = new Field[count];
    for (int i = 0; i < count; i++) {
      Field f = new Field();
      int b = off + i * 8;
      f.owner = u.names[u.u16(b)];
      f.type = u.types[u.u16(b + 2)];
      f.name = u.strings[u.i32(b + 4)];
      u.fields[i] = f;
    }
    count = u.i32(88);
    off = u.i32(92);
    u.check(off, Math.multiplyExact(count, 8));
    u.methods = new MethodRef[count];
    for (int i = 0; i < count; i++) {
      int b = off + 8 * i;
      MethodRef m = new MethodRef();
      m.owner = u.names[u.u16(b)];
      m.name = u.strings[u.i32(b + 4)];
      int proto = u.u16(b + 2);
      m.descriptor = u.protos[proto];
      m.returns = u.returns[proto];
      m.params = u.params[proto];
      u.methods[i] = m;
    }
    count = u.i32(96);
    off = u.i32(100);
    u.check(off, Math.multiplyExact(count, 32));
    for (int i = 0; i < count; i++) {
      int b = off + 32 * i;
      Clazz c = new Clazz();
      c.name = u.names[u.i32(b)];
      c.access = u.i32(b + 4);
      int sup = u.i32(b + 8);
      c.superName = sup == -1 ? null : u.names[sup];
      if (classMap.put(c.name, c) != null) throw bad("Duplicate DEX class " + c.name);
      classes.add(c);
      int data = u.i32(b + 24);
      if (data == 0) continue;
      int[] pos = {data};
      int sf = u.leb(pos), nf = u.leb(pos), dm = u.leb(pos), vm = u.leb(pos);
      for (int group = 0; group < 2; group++) {
        int idx = 0;
        for (int j = 0; j < (group == 0 ? sf : nf); j++) {
          idx += u.leb(pos);
          Field f = u.fields[idx];
          f.access = u.leb(pos);
          c.fields.add(f);
        }
      }
      for (int group = 0; group < 2; group++) {
        int idx = 0;
        for (int j = 0; j < (group == 0 ? dm : vm); j++) {
          idx += u.leb(pos);
          MethodRef ref = u.methods[idx];
          Method m = new Method();
          m.owner = ref.owner;
          m.name = ref.name;
          m.descriptor = ref.descriptor;
          m.params = ref.params;
          m.returns = ref.returns;
          m.access = u.leb(pos);
          m.codeOffset = u.leb(pos);
          m.unit = u;
          u.methods[idx] = m;
          c.methods.add(m);
          methods.add(m);
          if (methodMap.put(m, m) != null) throw bad("Duplicate DEX method");
        }
      }
    }
  }

  private static void signature(MethodRef m, String d) {
    m.descriptor = d;
    int end = d.indexOf(')');
    m.returns = d.substring(end + 1);
    ArrayList<String> p = new ArrayList<>();
    for (int i = 1; i < end; ) {
      int st = i;
      while (d.charAt(i) == '[') i++;
      if (d.charAt(i) == 'L') i = d.indexOf(';', i) + 1;
      else i++;
      if (i <= 0 || i > end) throw bad("DEX descriptor");
      p.add(d.substring(st, i));
    }
    m.params = Collections.unmodifiableList(p);
  }

  public static String typeName(String descriptor) {
    return descriptor.startsWith("L") && descriptor.endsWith(";")
        ? descriptor.substring(1, descriptor.length() - 1).replace('/', '.')
        : descriptor;
  }

  public Clazz clazz(String name) {
    return classMap.get(name);
  }

  public Method defined(MethodRef ref) {
    return methodMap.get(ref);
  }

  public Method defined(String owner, String name, String descriptor) {
    MethodRef ref = new MethodRef();
    ref.owner = owner;
    ref.name = name;
    ref.descriptor = descriptor;
    return methodMap.get(ref);
  }

  public Code code(Method m) {
    Code found = codes.get(m);
    if (found != null) return found;
    Code c = new Code();
    scan(m, c, null);
    codes.put(m, c);
    return c;
  }

  public List<Method> findString(String exact) {
    return findStrings(exact, false);
  }

  public List<Method> findStringContains(String fragment) {
    return findStrings(fragment, true);
  }

  public List<Method> findFieldRead(Field target) {
    IdentityHashMap<Unit, Set<Integer>> ids = new IdentityHashMap<>();
    for (Unit u : units) {
      HashSet<Integer> s = new HashSet<>();
      for (int i = 0; i < u.fields.length; i++) if (target.equals(u.fields[i])) s.add(i);
      if (!s.isEmpty()) ids.put(u, s);
    }
    ArrayList<Method> out = new ArrayList<>();
    for (Method m : methods) {
      Set<Integer> wanted = ids.get(m.unit);
      if (wanted != null && scan(m, null, null, wanted)) out.add(m);
    }
    return out;
  }

  private List<Method> findStrings(String value, boolean contains) {
    IdentityHashMap<Unit, Set<Integer>> ids = new IdentityHashMap<>();
    for (Unit u : units) {
      HashSet<Integer> s = new HashSet<>();
      for (int i = 0; i < u.strings.length; i++)
        if (u.strings[i] != null
            && (contains ? u.strings[i].contains(value) : u.strings[i].equals(value))) s.add(i);
      if (!s.isEmpty()) ids.put(u, s);
    }
    ArrayList<Method> out = new ArrayList<>();
    for (Method m : methods) {
      Set<Integer> wanted = ids.get(m.unit);
      if (wanted != null && scan(m, null, wanted)) out.add(m);
    }
    return out;
  }

  private boolean scan(Method m, Code c, Set<Integer> wanted) {
    return scan(m, c, wanted, null);
  }

  private boolean scan(Method m, Code c, Set<Integer> wanted, Set<Integer> wantedFields) {
    if (m.codeOffset == 0) return false;
    Unit u = m.unit;
    int start = m.codeOffset + 16, n = u.i32(m.codeOffset + 12);
    u.check(start, Math.multiplyExact(n, 2));
    for (int i = 0; i < n; ) {
      int at = start + 2 * i, word = u.u16(at), op = word & 255, width = WIDTH[op];
      if (op == 0 && word != 0) {
        int sz = u.u16(at + 2);
        if (word == 0x100) width = 4 + sz * 2;
        else if (word == 0x200) width = 2 + sz * 4;
        else if (word == 0x300) {
          long length = Integer.toUnsignedLong(u.i32(at + 4));
          long bytes = (long) sz * length;
          long total = 4 + (bytes + 1) / 2;
          if (total > Integer.MAX_VALUE) throw bad("DEX payload");
          width = (int) total;
        } else throw bad("DEX payload kind");
        if (width <= 0 || i > n - width) throw bad("DEX payload range");
        if (c != null && word == 0x100) {
          int key = u.i32(at + 4);
          for (int j = 0; j < sz; j++) c.integers.add(key + j);
        } else if (c != null && word == 0x200)
          for (int j = 0; j < sz; j++) c.integers.add(u.i32(at + 4 + j * 4));
        i += width;
        continue;
      }
      if (width <= 0 || i > n - width) throw bad("DEX instruction width");
      int index = -1;
      if (op == 0x1a) index = u.u16(at + 2);
      else if (op == 0x1b) index = u.i32(at + 2);
      if (wanted != null && index >= 0 && wanted.contains(index)) return true;
      if (wantedFields != null
          && ((op >= 0x52 && op <= 0x58) || (op >= 0x60 && op <= 0x66))
          && wantedFields.contains(u.u16(at + 2))) return true;
      if (c != null) {
        Op item = new Op();
        item.opcode = op;
        item.offset = i * 2;
        item.a = word >>> 8;
        item.b = width > 1 ? u.u16(at + 2) : 0;
        item.c = width > 2 ? u.u16(at + 4) : 0;
        if (index >= 0) {
          item.string = u.strings[index];
          c.strings.add(item.string);
        }
        if ((op >= 0x6e && op <= 0x72) || (op >= 0x74 && op <= 0x78) || op == 0xfa || op == 0xfb) {
          item.method = u.methods[u.u16(at + 2)];
          c.calls.add(item.method);
        }
        if (op >= 0x52 && op <= 0x6d) {
          item.field = u.fields[u.u16(at + 2)];
          boolean read = (op <= 0x58) || (op >= 0x60 && op <= 0x66);
          (read ? c.fieldReads : c.fieldWrites).add(item.field);
        }
        if (op == 0x22 || op == 0x23 || op == 0x24 || op == 0x25)
          c.newTypes.add(typeName(u.types[u.u16(at + 2)]));
        Integer k = null;
        if (op == 0x12) k = (word >> 12) >= 8 ? (word >> 12) - 16 : word >> 12;
        else if (op == 0x13 || op == 0x16) k = (int) (short) u.u16(at + 2);
        else if (op == 0x14 || op == 0x17) k = u.i32(at + 2);
        else if (op == 0x15) k = u.u16(at + 2) << 16;
        else if (op >= 0xd0 && op <= 0xd7) k = (int) (short) u.u16(at + 2);
        else if (op >= 0xd8 && op <= 0xe2) k = (int) (byte) (u.u16(at + 2) >>> 8);
        if (k != null) {
          item.literal = k;
          c.integers.add(k);
        }
        c.ops.add(item);
      }
      i += width;
    }
    return false;
  }

  public void close() {
    classes.clear();
    methods.clear();
    classMap.clear();
    methodMap.clear();
    codes.clear();
    units.clear();
  }
}
