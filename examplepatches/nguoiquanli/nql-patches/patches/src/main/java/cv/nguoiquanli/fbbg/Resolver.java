// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import java.io.*;
import java.util.*;

/** Resolves bytecode semantics on the installed APK. No version-name or obfuscated-name table. */
public final class Resolver {
  public static final String REV = "fbbg-seek-step-v6";
  static final String VPP = "com.facebook.video.engine.api.VideoPlayerParams";
  static final String MEDIA = "com.facebook.graphql.model.GraphQLMedia";
  static final String BASE = "com.facebook.graphql.modelutil.BaseModelWithTree";
  static final String SERVICE =
      "com.facebook.video.bgplayback.notification.service.PlaybackNotificationService";

  static String desc(String n) {
    return "L" + n.replace('.', '/') + ";";
  }

  static boolean inst(DexIndex.Method m) {
    return (m.access & 8) == 0 && !m.name.startsWith("<");
  }

  static <T> T only(Collection<T> c, String label) {
    Set<T> s = new LinkedHashSet<>(c);
    if (s.size() != 1) throw new IllegalStateException(label + ": " + s.size() + " candidates");
    return s.iterator().next();
  }

  static String key(DexIndex.MethodRef m) {
    return m.owner + "|" + m.name + "|" + m.descriptor;
  }

  static String key(DexIndex.Field f) {
    return f.owner + "|" + f.name;
  }

  static List<DexIndex.Method> local(DexIndex d, String n) {
    DexIndex.Clazz c = d.clazz(n);
    return c == null ? Collections.emptyList() : c.methods;
  }

  static DexIndex.Method anchor(DexIndex d, String s, String ret, int count) {
    List<DexIndex.Method> a = new ArrayList<>();
    for (DexIndex.Method m : d.findString(s))
      if (m.returns.equals(ret) && m.params.size() == count) a.add(m);
    return only(a, s);
  }

  static void put(Properties p, String k, DexIndex.MethodRef m) {
    p.setProperty(k, key(m));
  }

  static void put(Properties p, String k, DexIndex.Field f) {
    p.setProperty(k, key(f));
  }

  static Set<String> initial() {
    return new HashSet<>(
        Arrays.asList(VPP, MEDIA, BASE, SERVICE, "com.facebook.graphql.model.GraphQLStory"));
  }

  static final String[] ANCHORS = {
    "FbShortsVideoControlComponent",
    "FbGrootPlayer.pause",
    "FbGrootPlayer.play",
    "FbGrootPlayer.attachPlayerViewInternal",
    "HeroServicePlayer.setCustomQualityInternal",
    "video_data_saver_enabled",
    "HeroManager.onDataSaverChanged",
    "user_selected_quality_label_key_new",
    "The currentResolution is not present in the list of qualities",
    "SurfaceManager_receiveAdditional"
  };

  public static Properties resolve(String... paths) throws Exception {
    Set<String> wanted = initial();
    String prefOwner = null, prefName = null, surfaceOwner = null;
    // Follow native service calls and field types through wrapper methods.
    for (int pass = 0; pass < 4; pass++)
      try (DexIndex d = new DexIndex(paths, wanted, prefOwner, prefName, surfaceOwner, ANCHORS)) {
        try {
          DexIndex.Field key = saverKey(d);
          prefOwner = key.owner;
          prefName = key.name;
        } catch (RuntimeException ignored) {
        }
        try {
          surfaceOwner =
              only(d.findString("SurfaceManager_receiveAdditional"), "surface manager").owner;
        } catch (RuntimeException ignored) {
        }
        Set<String> next = new HashSet<>(wanted);
        for (DexIndex.Method m : d.findString("SurfaceManager_receiveAdditional"))
          next.add(m.owner);
        Set<DexIndex.Method> qualityMarkers =
            new HashSet<>(d.findString("HeroServicePlayer.setCustomQualityInternal"));
        for (DexIndex.Clazz c : d.classes) {
          next.add(c.name);
          for (DexIndex.Field f : c.fields)
            if (f.type.startsWith("L") || f.type.startsWith("[L"))
              next.add(DexIndex.typeName(f.type.startsWith("[") ? f.type.substring(1) : f.type));
          for (DexIndex.Method m : c.methods) {
            if (c.name.equals(MEDIA) || c.name.equals(VPP) || c.name.equals(BASE)) continue;
            if (m.params.size() == 1 && m.returns.equals("V") && m.params.get(0).startsWith("LX/"))
              next.add(DexIndex.typeName(m.params.get(0)));
            if (m.returns.equals(desc(VPP)))
              for (DexIndex.Field f : d.code(m).fieldReads)
                if (f.type.equals(desc(VPP))) next.add(f.owner);
            for (DexIndex.MethodRef ref : d.code(m).calls)
              if (ref.returns.equals(desc(MEDIA)) && ref.params.equals(Arrays.asList(desc(c.name))))
                next.add(ref.owner);
            if (qualityMarkers.contains(m)
                || qualityMarkers.stream().anyMatch(q -> q.owner.equals(c.name))) {
              for (DexIndex.MethodRef r : d.code(m).calls)
                if (r.owner.startsWith("X.")) next.add(r.owner);
              if (m.returns.startsWith("LX/")) next.add(DexIndex.typeName(m.returns));
            }
          }
        }
        wanted = next;
      }
    try (DexIndex d = new DexIndex(paths, wanted, prefOwner, prefName, surfaceOwner, ANCHORS)) {
      return resolve(d);
    }
  }

  static DexIndex.Field saverKey(DexIndex d) {
    List<DexIndex.Field> keys = new ArrayList<>();
    for (DexIndex.Method m : d.findString("video_data_saver_enabled"))
      if (m.name.equals("<clinit>")) {
        DexIndex.Code c = d.code(m);
        for (DexIndex.Field f : c.fieldWrites)
          if (f.owner.equals(m.owner)
              && f.type.startsWith("L")
              && c.calls.stream()
                  .anyMatch(
                      call ->
                          call.returns.equals(f.type)
                              && call.params.contains("Ljava/lang/String;"))) keys.add(f);
      }
    return only(keys, "Data Saver preference key");
  }

  public static Properties resolve(DexIndex d) {
    Properties p = new Properties();
    p.setProperty("revision", REV);
    DexIndex.Method pause = anchor(d, "FbGrootPlayer.pause", "V", 1),
        play = anchor(d, "FbGrootPlayer.play", "V", 1);
    if (!pause.owner.equals(play.owner)
        || !pause.params.equals(play.params)
        || !inst(pause)
        || !inst(play)) throw new IllegalStateException("player ABI mismatch");
    put(p, "pause", pause);
    put(p, "play", play);
    p.setProperty("player", pause.owner);
    String reasonType = DexIndex.typeName(pause.params.get(0));
    DexIndex.Clazz reasonClass = d.clazz(reasonType);
    DexIndex.Method enumInit = d.defined(reasonType, "<clinit>", "()V");
    if (reasonClass == null
        || !"java.lang.Enum".equals(reasonClass.superName)
        || enumInit == null
        || !d.code(enumInit).strings.contains("BY_USER"))
      throw new IllegalStateException("BY_USER reason enum not proven");
    p.setProperty("reason", "BY_USER");
    List<DexIndex.Method> bind = new ArrayList<>();
    for (DexIndex.Method m : d.findString("FbGrootPlayer.attachPlayerViewInternal"))
      if (m.owner.equals(pause.owner)
          && (m.access & 8) != 0
          && m.params.size() == 7
          && m.params.get(0).equals("Landroid/view/ViewGroup;")
          && m.params.get(2).equals(desc(pause.owner))) bind.add(m);
    put(p, "bind", only(bind, "visible player binding"));
    List<DexIndex.Method> params = new ArrayList<>(), releases = new ArrayList<>();
    for (DexIndex.Method m : local(d, pause.owner)) {
      if (inst(m) && m.params.isEmpty() && m.returns.equals(desc(VPP))) params.add(m);
      if (inst(m)
          && m.params.size() == 2
          && m.params.get(1).equals("Ljava/lang/String;")
          && d.code(m).strings.contains("FbGrootPlayer.releaseInternal")) releases.add(m);
      if (m.name.equals("isPlaying") && m.descriptor.equals("()Z")) put(p, "playing", m);
    }
    put(p, "params", only(params, "player params"));
    put(p, "release", only(releases, "release"));
    if (!p.containsKey("playing")) throw new IllegalStateException("no verified isPlaying ABI");
    put(p, "videoId", semanticField(d, VPP, "videoId", "Ljava/lang/String;"));
    put(p, "durationField", semanticField(d, VPP, "videoDurationMs", "I"));
    optional(p, "controls", () -> controls(d, p, pause));
    optional(p, "seekStep", () -> seekStep(d, p));
    optional(p, "origin", () -> origin(d, p, pause));
    optional(p, "metadata", () -> metadata(d, p));
    optional(p, "quality", () -> quality(d, p));
    optional(p, "saver", () -> saver(d, p));
    optional(p, "reelsSurface", () -> reelsSurface(d, p));
    return p;
  }

  /** Match the same paused surface flag and its inverse renderer, not obfuscated class names. */
  static void reelsSurface(DexIndex d, Properties p) {
    DexIndex.Method marker =
        only(d.findString("SurfaceManager_receiveAdditional"), "surface receive anchor");
    String type = desc(marker.owner);
    class Step {
      DexIndex.Method run;
      DexIndex.Field held, flag;
      int value;
      boolean renders;

      Step(DexIndex.Method m, DexIndex.Field h, DexIndex.Field f, int v, boolean r) {
        run = m;
        held = h;
        flag = f;
        value = v;
        renders = r;
      }
    }
    List<Step> steps = new ArrayList<>();
    for (DexIndex.Clazz clazz : d.classes) {
      List<DexIndex.Field> own =
          clazz.fields.stream()
              .filter(f -> (f.access & 8) == 0)
              .collect(java.util.stream.Collectors.toList());
      if (own.size() != 1 || !own.get(0).type.equals(type)) continue;
      for (DexIndex.Method run : clazz.methods) {
        if (!run.name.equals("run") || !run.descriptor.equals("()V")) continue;
        DexIndex.Code code = d.code(run);
        List<Step> inRun = new ArrayList<>();
        for (int i = 1; i < code.ops.size(); i++) {
          DexIndex.Op op = code.ops.get(i), before = code.ops.get(i - 1);
          if (op.opcode != 0x5c
              || op.field == null
              || !op.field.owner.equals(marker.owner)
              || before.opcode != 0x12) continue;
          int valueRegister = op.a & 15, constantRegister = before.a & 15;
          if (valueRegister != constantRegister) continue;
          boolean renders =
              code.calls.stream()
                  .anyMatch(
                      call ->
                          call.owner.equals("java.lang.Runnable")
                              && call.name.equals("run")
                              && call.descriptor.equals("()V"));
          inRun.add(new Step(run, own.get(0), op.field, before.literal, renders));
        }
        if (inRun.size() == 1) steps.add(inRun.get(0));
      }
    }
    List<Step> pauses = new ArrayList<>(), resumes = new ArrayList<>();
    for (Step a : steps)
      for (Step b : steps)
        if (a.flag.equals(b.flag) && a.value == 0 && !a.renders && b.value == 1 && b.renders) {
          pauses.add(a);
          resumes.add(b);
        }
    Step pause = only(pauses, "surface pause"), resume = only(resumes, "surface resume");
    List<DexIndex.Method> constructors =
        local(d, resume.run.owner).stream()
            .filter(m -> m.name.equals("<init>") && m.params.equals(Arrays.asList(type)))
            .collect(java.util.stream.Collectors.toList());
    DexIndex.Method ctor = only(constructors, "surface resumer constructor");
    put(p, "reelsSurfacePause", pause.run);
    put(p, "reelsSurfaceHeld", pause.held);
    put(p, "reelsSurfaceResume", ctor);
  }

  interface Attempt {
    void run() throws Exception;
  }

  static void origin(DexIndex d, Properties p, DexIndex.Method pause) {
    String type = "com.facebook.video.common.playerorigin.PlayerOrigin";
    List<DexIndex.Method> setters = new ArrayList<>();
    for (DexIndex.Method m : local(d, pause.owner))
      if (inst(m)
          && m.returns.equals("V")
          && m.params.equals(Arrays.asList(desc(type)))
          && d.code(m).strings.contains("player_origin")
          && d.code(m).strings.contains("player_sub_origin")) setters.add(m);
    if (setters.isEmpty()) {
      // Some builds move the analytics strings into a static helper. The setter
      // still takes PlayerOrigin and forwards it to that helper while storing it.
      for (DexIndex.Method m : local(d, pause.owner)) {
        if (!inst(m) || !m.returns.equals("V") || !m.params.equals(Arrays.asList(desc(type))))
          continue;
        DexIndex.Code code = d.code(m);
        boolean forwards = false, stores = false;
        for (DexIndex.MethodRef call : code.calls) {
          DexIndex.Method body = d.defined(call);
          if (body != null
              && body.owner.equals(pause.owner)
              && body.params.contains(desc(type))
              && body.params.contains(desc(pause.owner))
              && d.code(body).strings.contains("player_origin")
              && d.code(body).strings.contains("player_sub_origin")) forwards = true;
        }
        for (DexIndex.Field field : code.fieldWrites)
          if (field.type.equals(desc(type))) stores = true;
        if (forwards && stores) setters.add(m);
      }
    }
    put(p, "originSetter", only(setters, "player origin setter"));
    DexIndex.Clazz origin = d.clazz(type);
    if (origin == null) throw new IllegalStateException("PlayerOrigin absent");
    DexIndex.Method ctor = d.defined(type, "<init>", "(Ljava/lang/String;Ljava/lang/String;)V");
    if (ctor == null) throw new IllegalStateException("origin constructor absent");
    List<DexIndex.Field> names = new ArrayList<>();
    for (DexIndex.Field f : d.code(ctor).fieldWrites)
      if (f.owner.equals(type) && f.type.equals("Ljava/lang/String;")) names.add(f);
    boolean fieldsProven =
        names.size() == 2 && d.code(setters.get(0)).fieldReads.containsAll(names);
    if (!fieldsProven && names.size() == 2)
      for (DexIndex.MethodRef call : d.code(setters.get(0)).calls) {
        DexIndex.Method body = d.defined(call);
        if (body != null
            && body.owner.equals(pause.owner)
            && d.code(body).strings.contains("player_origin")
            && d.code(body).strings.contains("player_sub_origin")
            && d.code(body).fieldReads.containsAll(names)) fieldsProven = true;
      }
    if (!fieldsProven) throw new IllegalStateException("origin surface fields unproven");
    // The second constructor argument is the specific surface; the first is its family.
    put(p, "originFamily", names.get(0));
    put(p, "originName", names.get(1));
  }

  static void optional(Properties p, String name, Attempt a) {
    Properties old = new Properties();
    old.putAll(p);
    try {
      a.run();
      p.setProperty(name + ".status", "resolved");
    } catch (Exception e) {
      p.clear();
      p.putAll(old);
      p.setProperty(name + ".status", "unsupported: " + e.getMessage());
    }
  }

  static DexIndex.Field semanticField(DexIndex d, String owner, String label, String type) {
    Set<DexIndex.Field> found = new LinkedHashSet<>();
    for (DexIndex.Method m : local(d, owner)) {
      List<DexIndex.Op> ops = d.code(m).ops;
      for (int i = 0; i < ops.size(); i++)
        if (label.equals(ops.get(i).string)) {
          // String fields may be loaded immediately after the label; primitives are converted
          // first.
          if (i + 1 < ops.size()) {
            DexIndex.Field next = ops.get(i + 1).field;
            if (next != null && next.owner.equals(owner) && next.type.equals(type)) {
              found.add(next);
              continue;
            }
          }
          for (int j = i - 1; j >= Math.max(0, i - 5); j--) {
            DexIndex.Field f = ops.get(j).field;
            if (f != null && f.owner.equals(owner) && f.type.equals(type)) {
              found.add(f);
              break;
            }
          }
        }
    }
    return only(found, owner + "." + label);
  }

  static void controls(DexIndex d, Properties p, DexIndex.Method pause) {
    List<DexIndex.Method> ms = local(d, pause.owner),
        pos = new ArrayList<>(),
        seek = new ArrayList<>();
    Set<DexIndex.MethodRef> clockCalls = new HashSet<>();
    for (DexIndex.Method m : ms)
      if (m.params.isEmpty() && m.returns.equals("I")) {
        DexIndex.Code c = d.code(m);
        boolean list = false, timing = false;
        for (DexIndex.MethodRef r : c.calls) {
          if (r.params.contains("Ljava/util/List;")
              && r.params.contains("I")
              && r.returns.equals("I")) list = true;
          if (r.params.isEmpty() && r.returns.equals("J")) timing = true;
        }
        if (list && timing)
          for (DexIndex.MethodRef r : c.calls)
            if (!r.owner.equals(m.owner) && r.params.isEmpty() && r.returns.equals("I"))
              clockCalls.add(r);
      }
    for (DexIndex.Method m : ms)
      if (inst(m) && m.params.isEmpty() && m.returns.equals("I")) {
        DexIndex.Code c = d.code(m);
        boolean match = false, list = false;
        for (DexIndex.MethodRef r : c.calls) {
          if (clockCalls.contains(r)) match = true;
          if (r.params.contains("Ljava/util/List;")) list = true;
        }
        if (match && !list) pos.add(m);
      }
    put(p, "position", only(pos, "position delegate"));
    for (DexIndex.Method m : ms)
      if (inst(m)
          && m.returns.equals("V")
          && m.params.equals(Arrays.asList(pause.params.get(0), "I"))) seek.add(m);
    put(p, "seek", only(seek, "seek reason/int ABI"));
    Set<DexIndex.MethodRef> speeds = new HashSet<>();
    for (DexIndex.Method m : local(d, SERVICE))
      for (DexIndex.MethodRef ref : d.code(m).calls)
        if (ref.owner.equals(pause.owner) && ref.descriptor.equals("()F")) speeds.add(ref);
    if (speeds.size() == 1) {
      DexIndex.MethodRef rate = speeds.iterator().next();
      put(p, "speed", rate);
      Set<String> delegates = new HashSet<>();
      for (DexIndex.MethodRef call : d.code(d.defined(rate)).calls)
        if (call.descriptor.equals("()F")) delegates.add(call.owner);
      List<DexIndex.Method> candidates = new ArrayList<>();
      for (DexIndex.Method m : ms)
        if (inst(m)
            && m.descriptor.equals("(F)V")
            && d.code(m).calls.stream()
                .anyMatch(c -> delegates.contains(c.owner) && c.descriptor.equals("(F)V")))
          candidates.add(m);
      if (candidates.size() == 1) put(p, "speedSetter", candidates.get(0));
    }
  }

  static void seekStep(DexIndex d, Properties p) {
    List<DexIndex.Method> builders = new ArrayList<>();
    for (DexIndex.Method m : d.findString("FbShortsVideoControlComponent"))
      if ((m.access & 8) != 0 && m.params.size() == 8
          && m.descriptor.startsWith("(Landroid/graphics/drawable/Drawable;")
          && m.descriptor.contains(";IZZZ)")
          && d.code(m).integers.containsAll(Arrays.asList(5000, 30000))) builders.add(m);
    DexIndex.Method builder = only(builders, "seek controls");
    List<DexIndex.Method> layouts = new ArrayList<>();
    for (DexIndex.Method m : local(d, builder.owner))
      if (inst(m) && m.params.size() == 1 && m.returns.equals(builder.returns)
          && d.code(m).calls.contains(builder)
          && d.code(m).integers.containsAll(Arrays.asList(5000, 10000, 30000))) layouts.add(m);
    DexIndex.Method layout = only(layouts, "seek layout");
    Set<DexIndex.MethodRef> getters = new HashSet<>();
    for (DexIndex.Op op : d.code(layout).ops) {
      DexIndex.MethodRef m = op.method;
      if ((op.opcode == 0x71 || op.opcode == 0x77) && m != null
          && m.returns.equals("Ljava/lang/Integer;") && m.params.size() == 1
          && m.params.get(0).startsWith("LX/")) getters.add(m);
    }
    DexIndex.MethodRef getter = only(new ArrayList<>(getters), "seek duration");
    Set<DexIndex.Field> models = new HashSet<>();
    for (DexIndex.Field f : d.code(layout).fieldReads)
      if (f.owner.equals(layout.owner) && f.type.equals(getter.params.get(0))) models.add(f);
    put(p, "seekModel", only(new ArrayList<>(models), "seek model"));
    put(p, "seekDuration", getter);
    put(p, "seekLayout", layout);
    put(p, "seekBuilder", builder);
  }

  static void metadata(DexIndex d, Properties p) {
    Map<String, Integer> hashes = new LinkedHashMap<>();
    hashes.put("metaTitle", 110371416);
    hashes.put("metaOwner", 106164915);
    hashes.put("metaDescription", 954925063);
    for (Map.Entry<String, Integer> e : hashes.entrySet()) {
      List<DexIndex.Method> out = new ArrayList<>();
      for (DexIndex.Method m : local(d, MEDIA))
        if (inst(m) && m.params.isEmpty() && d.code(m).integers.contains(e.getValue())) {
          for (DexIndex.MethodRef r : d.code(m).calls)
            if (r.owner.equals(BASE) && r.name.equals("getCachedModel")) {
              out.add(m);
              break;
            }
        }
      put(p, e.getKey(), only(out, e.getKey()));
    }
    DexIndex.Method string = d.defined(BASE, "getCachedString", "(I)Ljava/lang/String;");
    if (string == null) throw new IllegalStateException("GraphQL cached string ABI");
    put(p, "metaString", string);
    // Resolve the active request from the same AtomicReference as VideoPlayerParams.
    String player = p.getProperty("player");
    DexIndex.Method pm = null;
    for (DexIndex.Method m : local(d, player)) if (key(m).equals(p.getProperty("params"))) pm = m;
    if (pm == null) throw new IllegalStateException("metadata params absent");
    Set<String> bundles = new LinkedHashSet<>();
    Set<DexIndex.Field> refs = new LinkedHashSet<>();
    for (DexIndex.Field f : d.code(pm).fieldReads) {
      if (f.type.equals(desc(VPP))) bundles.add(f.owner);
      if (f.type.equals("Ljava/util/concurrent/atomic/AtomicReference;")) refs.add(f);
    }
    String bundle = only(bundles, "active content bundle");
    DexIndex.Field reference = only(refs, "active content reference");
    List<DexIndex.Method> getters = new ArrayList<>();
    for (DexIndex.Method m : local(d, player))
      if (inst(m)
          && m.params.isEmpty()
          && m.returns.equals(desc(bundle))
          && d.code(m).fieldReads.contains(reference)) getters.add(m);
    put(p, "metaContent", only(getters, "active content getter"));
    Set<DexIndex.MethodRef> readers = new LinkedHashSet<>();
    for (DexIndex.Method m : local(d, bundle))
      for (DexIndex.MethodRef r : d.code(m).calls)
        if (r.returns.equals(desc(MEDIA)) && r.params.equals(Arrays.asList(desc(bundle)))) {
          DexIndex.Method body = d.defined(r);
          if (body != null
              && (body.access & 8) != 0
              && d.code(body).strings.contains("GraphQLMedia")) readers.add(r);
        }
    DexIndex.MethodRef primary = only(readers, "native content to GraphQLMedia");
    put(p, "metaContentMedia", primary);
    Set<DexIndex.MethodRef> extras = new LinkedHashSet<>();
    for (DexIndex.MethodRef r : d.code(d.defined(primary)).calls)
      if (r.owner.equals(bundle) && r.descriptor.equals("(Ljava/lang/String;)Ljava/lang/Object;"))
        extras.add(r);
    // The typed content reader can be inlined or delegated differently by
    // Facebook. Keep the proven GraphQLMedia and Story readers available.
    if (extras.size() == 1) put(p, "metaExtra", extras.iterator().next());
    int variant = 0;
    for (DexIndex.Method m : local(d, primary.owner))
      if (!key(m).equals(key(primary))
          && (m.access & 8) != 0
          && m.params.equals(primary.params)
          && m.returns.equals(primary.returns)
          && d.code(m).strings.contains("GraphQLMedia")
          && d.code(m).fieldWrites.isEmpty()) put(p, "metaVariant" + (variant++), m);
    if (variant > 4) throw new IllegalStateException("too many content variants");
    p.setProperty("metaVariants", String.valueOf(variant));
    // Story schema varies independently of GraphQLMedia. An absent Story
    // route must not disable the media getter and native content routes.
    Properties beforeStory = new Properties();
    beforeStory.putAll(p);
    try {
      storyMetadata(d, p, primary);
    } catch (RuntimeException e) {
      p.clear();
      p.putAll(beforeStory);
    }
    // GraphQLMedia.image is a schema field, not an obfuscated method name.
    // This remains optional: lack of artwork must never disable metadata or playback.
    List<DexIndex.Method> images = new ArrayList<>();
    for (DexIndex.Method m : local(d, MEDIA))
      if (inst(m)
          && m.params.isEmpty()
          && m.returns.startsWith("L")
          && m.returns.endsWith(";")
          && d.code(m).integers.contains(100313435))
        for (DexIndex.MethodRef call : d.code(m).calls)
          if (call.owner.equals(BASE) && call.name.equals("getCachedModel")) {
            images.add(m);
            break;
          }
    if (images.size() == 1) {
      DexIndex.Method primaryImage = images.get(0);
      put(p, "metaImage", primaryImage);
      // "image" is frequently empty for videos. Other fields of the same
      // GraphQLImage model can contain the actual poster or thumbnail.
      int count = 0;
      for (DexIndex.Method m : local(d, MEDIA)) {
        if (m == primaryImage
            || !inst(m)
            || !m.params.isEmpty()
            || !m.returns.equals(primaryImage.returns)
            || !d.code(m).integers.contains(-1101815724)) continue;
        boolean cached = false;
        for (DexIndex.MethodRef call : d.code(m).calls)
          if (call.owner.equals(BASE) && call.name.equals("getCachedModel")) {
            cached = true;
            break;
          }
        if (cached) {
          count++;
          if (count == 2) put(p, "metaImageGetter2", m);
          else if (count == 6) put(p, "metaImageGetter6", m);
        }
      }
      p.setProperty("metaImageAlternates", String.valueOf(count));
    }
    p.setProperty("meta.id", "3355");
    p.setProperty("meta.name", "3373707");
    p.setProperty("meta.text", "3556653");
  }

  static void storyMetadata(DexIndex d, Properties p, DexIndex.MethodRef primary) {
    String story = "com.facebook.graphql.model.GraphQLStory";
    List<DexIndex.MethodRef> sr = new ArrayList<>(), sm = new ArrayList<>();
    for (DexIndex.MethodRef ref : d.code(d.defined(primary)).calls) {
      if (ref.returns.equals(desc(story)) && ref.params.equals(primary.params)) sr.add(ref);
      if (ref.returns.equals(desc(MEDIA)) && ref.params.equals(Arrays.asList(desc(story))))
        sm.add(ref);
    }
    put(p, "metaStory", only(sr, "content story reader"));
    put(p, "metaStoryMedia", only(sm, "story media reader"));
    put(p, "storyTitle", schemaGetter(d, story, 110371416));
    put(p, "storyMessage", schemaGetter(d, story, 954925063));
    List<DexIndex.Method> actors = new ArrayList<>();
    for (DexIndex.Method m : local(d, story))
      if (inst(m)
          && m.params.isEmpty()
          && m.returns.equals("Lcom/google/common/collect/ImmutableList;")
          && d.code(m).integers.contains(-1422944994)) actors.add(m);
    put(p, "storyActors", only(actors, "story actors"));
  }

  static DexIndex.Method schemaGetter(DexIndex d, String owner, int hash) {
    List<DexIndex.Method> found = new ArrayList<>();
    for (DexIndex.Method m : local(d, owner))
      if (inst(m)
          && m.params.isEmpty()
          && m.returns.equals("Lcom/facebook/graphql/model/GraphQLTextWithEntities;")
          && d.code(m).integers.contains(hash)) found.add(m);
    return only(found, "story schema " + hash);
  }

  static void saver(DexIndex d, Properties p) {
    Set<String> owners = new HashSet<>();
    for (DexIndex.Method m : d.findString("video_data_saver_enabled"))
      if (m.name.equals("<clinit>")) owners.add(m.owner);
    List<DexIndex.Method> out = new ArrayList<>();
    for (String owner : owners)
      for (DexIndex.Method m : local(d, owner))
        if (inst(m)
            && m.returns.equals("Z")
            && (m.params.isEmpty()
                || m.params.equals(
                    Arrays.asList("Lcom/facebook/prefs/shared/FbSharedPreferences;")))) out.add(m);
    if (out.isEmpty()) {
      DexIndex.Field key = saverKey(d);
      for (DexIndex.Method m : d.findFieldRead(key))
        if (inst(m) && m.returns.equals("Z") && m.params.isEmpty()) {
          boolean readsPreference = false;
          for (DexIndex.MethodRef call : d.code(m).calls)
            if (call.owner.equals("com.facebook.prefs.shared.FbSharedPreferences")
                && call.params.equals(Arrays.asList(key.type))
                && (call.returns.equals("Lcom/facebook/common/util/TriState;")
                    || call.returns.equals("Z"))) readsPreference = true;
          if (readsPreference) out.add(m);
        }
    }
    put(p, "saverGetter", only(out, "Data Saver preference reader"));
    DexIndex.Method changed = anchor(d, "HeroManager.onDataSaverChanged", "V", 1);
    List<DexIndex.Field> writes = new ArrayList<>();
    for (DexIndex.Field f : d.code(changed).fieldWrites) if (f.type.equals("Z")) writes.add(f);
    DexIndex.Field flag = only(writes, "native data saver cache flag");
    put(p, "saverFlag", flag);
    put(p, "saverChanged", changed);
    List<DexIndex.Field> ownersFields = new ArrayList<>();
    for (DexIndex.Field f : d.code(changed).fieldReads)
      if (f.type.equals(desc(flag.owner))) ownersFields.add(f);
    put(p, "saverHolder", only(ownersFields, "manager data saver cache"));
    DexIndex.Method marker = anchor(d, "HeroServicePlayer.setCustomQualityInternal", "V", 1);
    Set<String> evaluators = new LinkedHashSet<>();
    for (DexIndex.Method m : local(d, marker.owner))
      if (inst(m) && m.params.isEmpty() && m.returns.startsWith("LX/")) {
        DexIndex.Clazz type = d.clazz(DexIndex.typeName(m.returns));
        if (type != null)
          for (DexIndex.Field f : type.fields)
            if (f.type.equals(desc(flag.owner))) evaluators.add(type.name);
      }
    String evaluator = only(evaluators, "Data Saver evaluator containing native cache");
    List<DexIndex.Field> links = new ArrayList<>();
    for (DexIndex.Field f : d.clazz(evaluator).fields)
      if (f.type.equals(desc(flag.owner))) links.add(f);
    put(p, "saverEvaluatorHolder", only(links, "evaluator data saver cache"));
    List<DexIndex.Method> getters = new ArrayList<>();
    for (DexIndex.Method m : local(d, marker.owner))
      if (inst(m) && m.params.isEmpty() && m.returns.equals(desc(evaluator))) getters.add(m);
    put(p, "saverEvaluatorGetter", only(getters, "Data Saver evaluator getter"));
    DexIndex.Method nativeMessage =
        d.defined(marker.owner, "handleMessage", "(Landroid/os/Message;)Z");
    if (nativeMessage != null) put(p, "saverServiceMessage", nativeMessage);
    List<DexIndex.Field> threads = new ArrayList<>();
    for (DexIndex.Field f : d.clazz(marker.owner).fields)
      if (f.type.equals("Landroid/os/HandlerThread;")) threads.add(f);
    put(p, "saverThread", only(threads, "Data Saver native playback thread"));
  }

  static boolean selectsTrack(DexIndex d, DexIndex.Method m) {
    if (!inst(m) || !m.descriptor.equals("(Ljava/lang/String;)V")) return false;
    DexIndex.Code code = d.code(m);
    Set<String> owners = new LinkedHashSet<>();
    for (DexIndex.Field f : code.fieldReads) if (f.type.startsWith("[L")) owners.add(f.owner);
    boolean write = false, compare = false, label = false;
    for (DexIndex.Field f : code.fieldWrites)
      if (owners.contains(f.owner) && f.type.equals("Ljava/lang/String;")) write = true;
    for (DexIndex.MethodRef ref : code.calls) {
      if (ref.owner.equals("java.lang.String") && ref.name.equals("equals")) compare = true;
      for (DexIndex.Field f : code.fieldReads)
        if (f.type.startsWith("[L")
            && ref.params.equals(Arrays.asList(f.type.substring(1)))
            && ref.returns.startsWith("L")) label = true;
    }
    return owners.size() == 1 && write && compare && label;
  }

  static DexIndex.MethodRef qualitySetter(DexIndex d, DexIndex.Method marker) {
    // Follow the anchored native request and its first wrapper. The loop may
    // live in the service (586), evaluator (573–583), or a short delegate.
    Set<DexIndex.Method> seen = new LinkedHashSet<>(), front = new LinkedHashSet<>();
    front.add(marker);
    for (int depth = 0; depth < 3 && !front.isEmpty(); depth++) {
      Set<DexIndex.Method> next = new LinkedHashSet<>();
      for (DexIndex.Method m : front)
        if (seen.add(m))
          for (DexIndex.MethodRef ref : d.code(m).calls) {
            DexIndex.Method body = d.defined(ref);
            if (body != null && ref.owner.startsWith("X.")) next.add(body);
          }
      front = next;
    }
    Set<DexIndex.Method> candidates = new LinkedHashSet<>();
    for (DexIndex.Method m : seen) if (selectsTrack(d, m)) candidates.add(m);
    if (candidates.size() != 1) {
      Set<String> calls = new LinkedHashSet<>();
      for (DexIndex.MethodRef ref : d.code(marker).calls)
        if (ref.owner.startsWith("X.")) calls.add(key(ref));
      throw new IllegalStateException(
          "quality track loop: "
              + candidates.size()
              + " candidates; reachable="
              + seen.size()
              + "; markerCalls="
              + calls);
    }
    return candidates.iterator().next();
  }

  static void quality(DexIndex d, Properties p) {
    DexIndex.Method marker = anchor(d, "HeroServicePlayer.setCustomQualityInternal", "V", 1);
    put(p, "qualityMarker", marker);
    List<DexIndex.Field> thread = new ArrayList<>();
    for (DexIndex.Field f : d.clazz(marker.owner).fields)
      if (f.type.equals("Landroid/os/HandlerThread;")) thread.add(f);
    put(p, "qualityThread", only(thread, "native playback thread"));
    DexIndex.Method message = d.defined(marker.owner, "handleMessage", "(Landroid/os/Message;)Z");
    if (message != null) put(p, "qualityMessage", message);
    List<DexIndex.Method> observe = new ArrayList<>();
    for (DexIndex.Method m : d.findString("HeroServicePlayer.prepareInternal"))
      if (m.owner.equals(marker.owner) && inst(m)) observe.add(m);
    if (observe.size() == 1) put(p, "qualityPrepare", observe.get(0));
    observe.clear();
    for (DexIndex.Method m : d.findString("HeroServicePlayer.onDownstreamFormatChange"))
      if (m.owner.equals(marker.owner) && inst(m)) observe.add(m);
    if (observe.size() == 1) put(p, "qualityFormat", observe.get(0));

    DexIndex.MethodRef setter = qualitySetter(d, marker);
    put(p, "qualitySetter", setter);
    boolean serviceSetter = key(setter).equals(key(marker));
    p.setProperty("qualitySetterOnService", String.valueOf(serviceSetter));
    DexIndex.Method body = d.defined(setter);
    if (body == null) throw new IllegalStateException("missing evaluator");
    List<DexIndex.Field> arrays = new ArrayList<>(), selected = new ArrayList<>();
    for (DexIndex.Field f : d.code(body).fieldReads)
      if ((!serviceSetter || !f.owner.equals(marker.owner)) && f.type.startsWith("[L"))
        arrays.add(f);
    DexIndex.Field tracks = only(arrays, "track array");
    put(p, "tracks", tracks);
    String track = DexIndex.typeName(tracks.type.substring(1));
    String evaluator = tracks.owner;
    if (!serviceSetter && !setter.owner.equals(evaluator))
      throw new IllegalStateException(
          "quality setter receiver not proven: " + setter.owner + " -> " + evaluator);
    for (DexIndex.Field f : d.code(body).fieldWrites)
      if (f.owner.equals(evaluator) && f.type.equals("Ljava/lang/String;")) selected.add(f);
    put(p, "selected", only(selected, "selected track ID"));
    List<DexIndex.Field> ids = new ArrayList<>();
    for (DexIndex.Field f : d.code(body).fieldReads)
      if (f.owner.equals(track) && f.type.equals("Ljava/lang/String;")) ids.add(f);
    put(p, "trackId", only(ids, "track ID"));
    List<DexIndex.MethodRef> helpers = new ArrayList<>();
    for (DexIndex.MethodRef r : d.code(body).calls)
      if (r.params.equals(Arrays.asList(desc(track))) && r.returns.startsWith("L")) helpers.add(r);
    DexIndex.MethodRef label = only(helpers, "label helper");
    put(p, "labelHelper", label);
    boolean directLabel = label.returns.equals("Ljava/lang/String;");
    p.setProperty("qualityLabelDirect", String.valueOf(directLabel));
    if (!directLabel) {
      List<DexIndex.Field> labels = new ArrayList<>();
      for (DexIndex.Field f : d.code(body).fieldReads)
        if (f.owner.equals(DexIndex.typeName(label.returns)) && f.type.equals("Ljava/lang/String;"))
          labels.add(f);
      put(p, "label", only(labels, "track label"));
    }
    List<DexIndex.Method> getters = new ArrayList<>();
    for (DexIndex.Method m : local(d, marker.owner))
      if (inst(m)
          && m.params.isEmpty()
          && m.returns.equals(desc(evaluator))
          && (!serviceSetter || d.code(marker).calls.contains(m))) getters.add(m);
    put(p, "evaluatorGetter", only(getters, "service evaluator getter"));
    // Prove the service -> request -> video source -> video_id field path from diagnostics.
    Set<String> identities = new LinkedHashSet<>();
    for (DexIndex.Method m : local(d, marker.owner)) {
      List<DexIndex.Op> ops = d.code(m).ops;
      for (int i = 0; i < ops.size(); i++)
        if ("video_id".equals(ops.get(i).string)) {
          for (int j = i - 1; j >= Math.max(0, i - 4); j--) {
            DexIndex.Op last = ops.get(j);
            if (last.opcode != 0x54 || !last.field.type.equals("Ljava/lang/String;")) continue;
            List<DexIndex.Field> path = new ArrayList<>();
            path.add(last.field);
            int reg = last.a >>> 4;
            for (int k = j - 1; k >= Math.max(0, j - 100); k--) {
              DexIndex.Op op = ops.get(k);
              if (op.opcode == 0x07 && (op.a & 15) == reg) reg = op.a >>> 4;
              else if (op.opcode == 0x08 && op.a == reg) reg = op.b;
              else if (op.opcode == 0x09 && op.b == reg) reg = op.c;
              else if (op.opcode == 0x54 && (op.a & 15) == reg) {
                if (!DexIndex.typeName(op.field.type).equals(path.get(0).owner)) break;
                path.add(0, op.field);
                reg = op.a >>> 4;
                if (op.field.owner.equals(marker.owner)) break;
              } else if ((op.opcode == 0x0c || op.opcode == 0x62 || op.opcode == 0x22)
                  && op.a == reg) break;
            }
            if (path.get(0).owner.equals(marker.owner)) {
              StringJoiner join = new StringJoiner(";");
              for (DexIndex.Field f : path) join.add(key(f));
              identities.add(join.toString());
            }
            break;
          }
        }
    }
    p.setProperty("serviceIdPath", only(identities, "service diagnostic video identity data flow"));
    // Evaluator callback is the native thread synchronization point; never write ABR fields from
    // UI.
    List<DexIndex.Method> ticks = new ArrayList<>();
    for (DexIndex.Method m : local(d, evaluator))
      if (inst(m)
          && m.returns.equals("V")
          && m.params.contains("Ljava/util/Map;")
          && m.params.contains(tracks.type)
          && m.params.contains("F")
          && Collections.frequency(m.params, "J") >= 3) ticks.add(m);
    if (ticks.size() == 1) put(p, "evaluate", ticks.get(0));
    optional(p, "qualityPref", () -> qualityPreference(d, p));
  }

  static void qualityPreference(DexIndex d, Properties p) {
    String prefs = "Lcom/facebook/prefs/shared/FbSharedPreferences;";
    List<DexIndex.Method> screens = new ArrayList<>();
    for (DexIndex.Method m :
        d.findString("The currentResolution is not present in the list of qualities"))
      if (m.name.equals("onClick") && m.params.equals(Arrays.asList("Landroid/view/View;")))
        screens.add(m);
    if (screens.isEmpty()) {
      qualityPreferenceLegacy(d, p);
      return;
    }
    DexIndex.Method screen = only(screens, "quality selector UI");
    DexIndex.Code ui = d.code(screen);
    List<DexIndex.MethodRef> reads = new ArrayList<>();
    for (DexIndex.MethodRef r : ui.calls)
      if (r.owner.equals("com.facebook.prefs.shared.FbSharedPreferences")
          && r.returns.equals("Ljava/lang/String;")
          && r.params.size() == 1) reads.add(r);
    DexIndex.MethodRef read = only(reads, "saved quality label reader");
    List<DexIndex.MethodRef> factories = new ArrayList<>();
    for (DexIndex.MethodRef r : ui.calls)
      if (r.returns.equals(prefs) && r.params.size() == 1) factories.add(r);
    DexIndex.MethodRef factory = only(factories, "quality prefs provider");
    List<DexIndex.MethodRef> providers = new ArrayList<>();
    for (DexIndex.MethodRef r : ui.calls)
      if (r.returns.equals(factory.params.get(0)) && r.params.size() == 1) providers.add(r);
    List<DexIndex.Method> holders = new ArrayList<>();
    List<DexIndex.Field> keys = new ArrayList<>();
    for (DexIndex.Method m : d.findString("user_selected_quality_label_key_new"))
      if (m.name.equals("<init>") && m.params.isEmpty()) {
        List<DexIndex.Op> ops = d.code(m).ops;
        for (int i = 0; i < ops.size(); i++)
          if ("user_selected_quality_label_key_new".equals(ops.get(i).string)) {
            for (int j = i + 1; j < Math.min(i + 12, ops.size()); j++) {
              DexIndex.Field f = ops.get(j).field;
              if (f != null
                  && f.owner.equals(m.owner)
                  && f.type.equals(read.params.get(0))
                  && ops.get(j).opcode == 0x5b) {
                holders.add(m);
                keys.add(f);
                break;
              }
            }
          }
      }
    DexIndex.Method holder = only(holders, "quality preference key constructor");
    DexIndex.Field key = only(keys, "quality preference key");
    DexIndex.MethodRef provider = providers.size() == 1 ? providers.get(0) : null;
    List<DexIndex.Field> scopes = new ArrayList<>(), direct = new ArrayList<>();
    if (provider != null) {
      for (DexIndex.Field f : d.clazz(holder.owner).fields)
        if (f.type.equals(provider.params.get(0))) scopes.add(f);
    } else if (providers.isEmpty()) {
      for (DexIndex.Field f : d.clazz(holder.owner).fields)
        if (ui.fieldReads.contains(f))
          for (DexIndex.Field nested : ui.fieldReads)
            if (nested.owner.equals(DexIndex.typeName(f.type))
                && nested.type.equals(factory.params.get(0))) {
              scopes.add(f);
              direct.add(nested);
            }
    }
    DexIndex.Field scope = only(scopes, "quality preference scope");
    boolean factoryStatic = false, providerStatic = provider == null;
    for (DexIndex.Op op : ui.ops) {
      if (factory.equals(op.method) && (op.opcode == 0x71 || op.opcode == 0x77))
        factoryStatic = true;
      if (provider != null
          && provider.equals(op.method)
          && (op.opcode == 0x71 || op.opcode == 0x77)) providerStatic = true;
    }
    if (!factoryStatic || !providerStatic)
      throw new IllegalStateException("quality preference provider not static");
    p.setProperty("qualityPrefHolder", holder.owner);
    put(p, "qualityPrefKey", key);
    put(p, "qualityPrefScope", scope);
    if (provider != null) put(p, "qualityPrefProvider", provider);
    else put(p, "qualityPrefProviderField", only(direct, "quality preference provider field"));
    put(p, "qualityPrefFactory", factory);
    put(p, "qualityPrefRead", read);
  }

  static void qualityPreferenceLegacy(DexIndex d, Properties p) {
    List<DexIndex.Method> holders = new ArrayList<>();
    List<DexIndex.Field> keys = new ArrayList<>();
    for (DexIndex.Method m : d.findString("user_selected_quality_label_key_new"))
      if (m.name.equals("<init>") && m.params.isEmpty()) {
        List<DexIndex.Op> ops = d.code(m).ops;
        for (int i = 0; i < ops.size(); i++)
          if ("user_selected_quality_label_key_new".equals(ops.get(i).string))
            for (int j = i + 1; j < Math.min(i + 12, ops.size()); j++) {
              DexIndex.Op op = ops.get(j);
              if (op.opcode == 0x5b && op.field != null && op.field.owner.equals(m.owner)) {
                holders.add(m);
                keys.add(op.field);
                break;
              }
            }
      }
    DexIndex.Method holder = only(holders, "legacy quality key constructor");
    DexIndex.Field key = only(keys, "legacy quality key");
    List<DexIndex.Method> readers = new ArrayList<>();
    List<DexIndex.MethodRef> reads = new ArrayList<>();
    for (DexIndex.Method m : d.findFieldRead(key)) {
      List<DexIndex.MethodRef> calls = new ArrayList<>();
      for (DexIndex.MethodRef r : d.code(m).calls)
        if (r.owner.equals("com.facebook.prefs.shared.FbSharedPreferences")
            && r.params.equals(Arrays.asList(key.type))
            && r.returns.equals("Ljava/lang/String;")) calls.add(r);
      if (calls.size() == 1) {
        readers.add(m);
        reads.add(calls.get(0));
      }
    }
    DexIndex.Method getter = only(readers, "legacy quality preference reader");
    DexIndex.MethodRef read = only(reads, "legacy preference String getter");
    DexIndex.Code code = d.code(getter);
    List<DexIndex.Field> scopes = new ArrayList<>();
    for (DexIndex.Field f : code.fieldReads)
      if (f.owner.equals(holder.owner)
          && !f.equals(key)
          && !f.type.equals(key.type)
          && d.code(holder).fieldWrites.contains(f)) scopes.add(f);
    DexIndex.Field scope = only(scopes, "legacy preference scope");
    List<DexIndex.Field> nested = new ArrayList<>();
    for (DexIndex.Field f : code.fieldReads)
      if (f.owner.equals(DexIndex.typeName(scope.type))) nested.add(f);
    DexIndex.Field source = only(nested, "legacy preference provider token");
    List<DexIndex.MethodRef> providers = new ArrayList<>();
    for (DexIndex.Op op : code.ops)
      if ((op.opcode == 0x71 || op.opcode == 0x77)
          && op.method != null
          && op.method.params.equals(Arrays.asList(source.type))
          && op.method.returns.equals("Ljava/lang/Object;")) providers.add(op.method);
    p.setProperty("qualityPrefHolder", holder.owner);
    put(p, "qualityPrefKey", key);
    put(p, "qualityPrefScope", scope);
    put(p, "qualityPrefProviderField", source);
    put(p, "qualityPrefProvider", only(providers, "legacy preference provider"));
    put(p, "qualityPrefRead", read);
  }
}
