// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import java.lang.reflect.*;
import java.util.*;

/** Model-only metadata, bounded by video ID. Does not scan Views or retain GraphQL objects. */
final class Metadata {
  static final class Item {
    final String id, title, author, artUrl;
    final boolean weakTitle;
    final long artArea;
    final int artGetter;

    Item(String i, String t, String a, boolean weak, String u, long area, int getter) {
      id = i;
      title = t;
      author = a;
      weakTitle = weak;
      artUrl = u;
      artArea = area;
      artGetter = getter;
    }
  }

  final LinkedHashMap<String, Item> cache =
      new LinkedHashMap<String, Item>(64, 0.75f, true) {
        protected boolean removeEldestEntry(Map.Entry<String, Item> e) {
          return size() > 64;
        }
      };
  final ThreadLocal<Boolean> reading = new ThreadLocal<>();
  final FacebookModule mod;
  final Class<?> media;
  final Method text, title, owner, description, content, contentMedia, extra, number;
  final Method[] variants, images;
  final Method story, storyMedia, storyTitle, storyMessage, storyActors;
  String lastId;
  long lastRead;

  Metadata(FacebookModule mod, Reflect r) throws Exception {
    this.mod = mod;
    content = r.method("metaContent");
    contentMedia = r.method("metaContentMedia");
    extra = r.plan.containsKey("metaExtra") ? r.method("metaExtra") : null;
    variants = new Method[Integer.parseInt(r.plan.getProperty("metaVariants", "0"))];
    for (int i = 0; i < variants.length; i++) variants[i] = r.method("metaVariant" + i);
    boolean hasStory =
        r.plan.containsKey("metaStory")
            && r.plan.containsKey("metaStoryMedia")
            && r.plan.containsKey("storyTitle")
            && r.plan.containsKey("storyMessage")
            && r.plan.containsKey("storyActors");
    story = hasStory ? r.method("metaStory") : null;
    storyMedia = hasStory ? r.method("metaStoryMedia") : null;
    storyTitle = hasStory ? r.method("storyTitle") : null;
    storyMessage = hasStory ? r.method("storyMessage") : null;
    storyActors = hasStory ? r.method("storyActors") : null;
    media = r.type(FacebookModule.desc(FacebookModule.MEDIA));
    text = r.method("metaString");
    title = r.method("metaTitle");
    owner = r.method("metaOwner");
    description = r.method("metaDescription");
    // Stable schema positions: 0 is image, 2 and 6 are two other GraphQLImage
    // getters. Do not inspect the remaining GraphQLImage fields for this test.
    images = new Method[7];
    if (r.plan.containsKey("metaImage")) images[0] = r.method("metaImage");
    for (int index : new int[] {2, 6})
      if (r.plan.containsKey("metaImageGetter" + index))
        images[index] = r.method("metaImageGetter" + index);
    Method size = null;
    try {
      size = r.type(FacebookModule.desc(FacebookModule.BASE)).getDeclaredMethod("getCachedInt", int.class);
      size.setAccessible(true);
    } catch (Exception ignored) {
    }
    number = size;
    if (storyMedia != null)
      mod.hookSafe(
          storyMedia,
          c -> {
            Object value = c.arg(0), result = c.proceed();
            if (!Boolean.TRUE.equals(reading.get())) {
              record(result);
              captureStory(value, result);
            }
            return result;
          });
    for (Method getter : new Method[] {title, owner, description})
      mod.hookSafe(
          getter,
          c -> {
            Object model = c.receiver();
            Object result = c.proceed();
            if (!Boolean.TRUE.equals(reading.get())) record(model);
            return result;
          });
  }

  void refresh(Object player, String expected) {
    if (player == null || expected == null) return;
    long now = android.os.SystemClock.elapsedRealtime();
    if (!expected.equals(lastId)) {
      lastId = expected;
      lastRead = 0;
    }
    Item prior = get(expected);
    boolean complete =
        prior != null
            && prior.title != null
            && prior.author != null
            && (images.length == 0 || prior.artUrl != null);
    // A News Feed preview can expose only the soft, small image first. Keep
    // re-reading the active GraphQLMedia until a larger viewer image arrives.
    boolean lowArtwork = prior != null && prior.artUrl != null && prior.artGetter != 6;
    if (now - lastRead < (complete && !lowArtwork ? 15000 : 1000)) return;
    lastRead = now;
    try {
      Object bundle = content.invoke(player);
      if (bundle != null) {
        if (extra != null) accept(extra.invoke(bundle, "GraphQLMedia"), expected);
        if (!complete || lowArtwork) accept(contentMedia.invoke(null, bundle), expected);
        for (Method variant : variants)
          if (!complete || lowArtwork)
            try {
              accept(variant.invoke(null, bundle), expected);
            } catch (ReflectiveOperationException ignored) {
            }
        if (story != null && !complete(expected))
          try {
            Object value = story.invoke(null, bundle);
            Object model = value == null ? null : storyMedia.invoke(null, value);
            if (accept(model, expected)) captureStory(value, model);
          } catch (ReflectiveOperationException ignored) {
          }
      }
    } catch (ReflectiveOperationException | RuntimeException e) {
      mod.failureOnce("metadata_read", "Metadata: " + FacebookModule.reason(e));
    }
  }

  boolean complete(String id) {
    Item item = get(id);
    return item != null && item.title != null && item.author != null;
  }

  boolean accept(Object model, String expected) throws ReflectiveOperationException {
    if (model == null || !media.isInstance(model) || !expected.equals(text.invoke(model, 3355)))
      return false;
    capture(model, expected);
    return true;
  }

  void record(Object model) {
    if (model == null || !media.isInstance(model) || Boolean.TRUE.equals(reading.get())) return;
    try {
      String id = Reflect.string(text.invoke(model, 3355));
      if (id != null && mod.playback != null && id.equals(mod.playback.id) && !complete(id)) {
        capture(model, id);
      }
    } catch (ReflectiveOperationException ignored) {
    }
  }

  void captureStory(Object value, Object model) {
    if (value == null || model == null || Boolean.TRUE.equals(reading.get())) return;
    reading.set(true);
    try {
      String id = Reflect.string(text.invoke(model, 3355));
      if (id == null || id.isEmpty()) return;
      Object node = storyTitle.invoke(value);
      String caption = node == null ? null : Reflect.string(text.invoke(node, 3556653));
      if (caption == null || caption.isEmpty()) {
        node = storyMessage.invoke(value);
        caption = node == null ? null : Reflect.string(text.invoke(node, 3556653));
      }
      Object actors = storyActors.invoke(value);
      String author = null;
      if (actors instanceof java.util.List && !((java.util.List<?>) actors).isEmpty()) {
        Object first = ((java.util.List<?>) actors).get(0);
        if (first != null) author = Reflect.string(text.invoke(first, 3373707));
      }
      String storyTitleValue = clean(caption, 512), storyAuthorValue = clean(author, 160);
      if (same(storyTitleValue, storyAuthorValue)) storyTitleValue = null;
      if (storyTitleValue != null || storyAuthorValue != null)
        synchronized (cache) {
          Item old = cache.get(id);
          String previous = old == null ? null : old.title;
          String knownAuthor = old == null ? null : old.author;
          if (same(storyTitleValue, knownAuthor)) storyTitleValue = null;
          boolean invalid = same(previous, knownAuthor) || same(previous, storyAuthorValue);
          boolean replace =
              invalid || previous == null || (old.weakTitle && storyTitleValue != null);
          cache.put(
              id,
              new Item(
                  id,
                  replace ? storyTitleValue : previous,
                  knownAuthor != null ? knownAuthor : storyAuthorValue,
                  replace ? false : old.weakTitle,
                  old == null ? null : old.artUrl,
                  old == null ? -1 : old.artArea,
                  old == null ? -1 : old.artGetter));
        }
    } catch (ReflectiveOperationException | RuntimeException ignored) {
    } finally {
      reading.remove();
    }
  }

  void capture(Object model, String id) {
    if (id == null
        || id.isEmpty()
        || Boolean.TRUE.equals(reading.get())
        || (mod.playback != null && mod.playback.foregroundGesture())) return;

    reading.set(true);
    try {
      Object t = title.invoke(model);
      String value = t == null ? null : Reflect.string(text.invoke(t, 3556653));
      boolean weak = value == null || value.trim().isEmpty();
      if (weak) {
        t = description.invoke(model);
        value = t == null ? null : Reflect.string(text.invoke(t, 3556653));
      }
      Object a = owner.invoke(model);
      String name = a == null ? null : Reflect.string(text.invoke(a, 3373707));
      String nextTitle = clean(value, 512), nextAuthor = clean(name, 160), nextArt = null;
      long best = -1;
      int bestIndex = -1;
      if (mod.playback != null && id.equals(mod.playback.id))
        for (int currentIndex : new int[] {6, 0, 2}) {
          Method image = images[currentIndex];
          if (image == null) continue;
          try {
            Object picture = image.invoke(model);
            if (picture == null) continue;
            String url = Reflect.string(text.invoke(picture, 116079));
            if (url == null) url = Reflect.string(text.invoke(picture, 116076));
            if (url != null && url.length() < 2048 && url.startsWith("https://")) {
              long area = 0;
              if (number != null)
                try {
                  Object w = number.invoke(picture, 113126854),
                      h = number.invoke(picture, -1221029593);
                  if (w instanceof Integer && h instanceof Integer)
                    area = Math.max(0L, (long) (Integer) w * (Integer) h);
                } catch (ReflectiveOperationException ignored) {
                }
              if (bestIndex < 0
                  || artRank(currentIndex) > artRank(bestIndex)
                  || currentIndex == bestIndex && area > best) {
                best = area;
                nextArt = url;
                bestIndex = currentIndex;
              }
            }
          } catch (ReflectiveOperationException | RuntimeException ignored) {
          }
        }
      if (same(nextTitle, nextAuthor)) nextTitle = null;
      if (nextTitle != null || nextAuthor != null || nextArt != null)
        synchronized (cache) {
          Item old = cache.get(id);
          boolean upgrade =
              nextArt != null
                  && (old == null
                      || old.artUrl == null
                      || artRank(bestIndex) > artRank(old.artGetter)
                      || artRank(bestIndex) == artRank(old.artGetter) && best > old.artArea);
          String author = nextAuthor != null ? nextAuthor : old == null ? null : old.author;
          String current = old == null ? null : old.title;
          boolean currentWeak = old != null && old.weakTitle;
          if (nextTitle != null && (!weak || current == null || currentWeak)) {
            current = nextTitle;
            currentWeak = weak;
          }
          if (same(current, author)) {
            current = null;
            currentWeak = false;
          }
          cache.put(
              id,
              new Item(
                  id,
                  current,
                  author,
                  currentWeak,
                  upgrade ? nextArt : old == null ? null : old.artUrl,
                  upgrade ? best : old == null ? -1 : old.artArea,
                  upgrade ? bestIndex : old == null ? -1 : old.artGetter));
        }
    } catch (ReflectiveOperationException | RuntimeException e) {
      mod.failureOnce("metadata_capture", "Metadata: " + FacebookModule.reason(e));
    } finally {
      reading.remove();
    }
  }

  static int artRank(int getter) {
    return getter == 6 ? 3 : getter == 0 ? 2 : getter == 2 ? 1 : -1;
  }

  static String clean(String s, int max) {
    if (s == null) return null;
    s = s.trim();
    if (s.isEmpty()) return null;
    return s.substring(0, Math.min(s.length(), max));
  }

  static boolean same(String a, String b) {
    return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
  }

  Item get(String id) {
    synchronized (cache) {
      return cache.get(id);
    }
  }
}
